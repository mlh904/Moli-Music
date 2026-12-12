#!/usr/bin/env python3
"""Losslessly compact a development-signed APK, preserving its runtime build type.

Called only by outer Gradle packageDebug/packageOptimized tasks. --probe-dir writes
unsigned .zip evidence, never an APK, and requires no signing credentials.
Stored entries stay stored (openFd/native mmap semantics); decoded bytes and
compression methods must match before the original APK can be atomically replaced.
"""
from pathlib import Path
import argparse
import copy
import hashlib
import json
import os
import re
import shutil
import struct
import subprocess
import tempfile
import zipfile

PACKAGE = {'name': 'com.songguomusic.app', 'versionName': '1.2.1', 'versionCode': '30'}
DEBUG_CERT = '2612029d65f3b3004982f045a709fca6be740d31fa5e4a799c57ad37780213af'
SIGNATURE_ENTRY = re.compile(r'META-INF/(?:MANIFEST\.MF|[^/]+\.(?:SF|RSA|DSA|EC))', re.I)


def sha256(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def run(command):
    result = subprocess.run(list(map(str, command)), capture_output=True, text=True)
    if result.returncode:
        # Commands contain only env variable names, never passwords.
        raise RuntimeError(f'{Path(str(command[0])).name} failed ({result.returncode}): '
                           + result.stdout + result.stderr)
    return result.stdout


def sdk_tools(sdk):
    for folder in sorted((sdk / 'build-tools').iterdir(), reverse=True):
        if all((folder / name).is_file() for name in ('zipalign', 'apksigner', 'aapt2')):
            return {name: folder / name for name in ('zipalign', 'apksigner', 'aapt2')}
    raise RuntimeError('SDK build-tools with zipalign/apksigner/aapt2 required')


def identity(apk, tools, *, debuggable=True, check_version=True):
    badging = run([tools['aapt2'], 'dump', 'badging', apk])
    package = dict(re.findall(r"(\w+)='([^']*)'", next(
        line for line in badging.splitlines() if line.startswith('package:'))))
    expected = PACKAGE if check_version else {'name': PACKAGE['name']}
    if (any(package.get(k) != v for k, v in expected.items()) or
            ('application-debuggable' in badging) != debuggable):
        raise RuntimeError(f'Expected {expected} / debuggable={debuggable}')
    signature = run([tools['apksigner'], 'verify', '--verbose', '--print-certs', apk])
    subjects = re.findall(r'^Signer #\d+ certificate DN: (.+)$', signature, re.M)
    if len(subjects) != 1 or not re.search(r'(?:^|,\s*)CN=Android Debug(?:,|$)', subjects[0]):
        raise RuntimeError('Expected an Android Debug certificate subject')
    certificates = re.findall(r'^Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]+)$', signature, re.M)
    if [v.lower() for v in certificates] != [DEBUG_CERT]:
        raise RuntimeError('Expected the original single Debug signing certificate')
    # Current delivery is v2-only. Refuse an unfamiliar signing policy rather
    # than silently dropping a lineage, source stamp or newer signature scheme.
    verified = re.findall(r'^Verified using (v[\d.]+) scheme[^:]*: (true|false)$', signature, re.M)
    if {scheme for scheme, value in verified if value == 'true'} != {'v2'}:
        raise RuntimeError('Only the current v2-only Debug signing policy is supported')
    if 'Verified for SourceStamp: true' in signature:
        raise RuntimeError('Source-stamped APK is outside this Debug-only tool')
    return {'package': {k: package[k] for k in PACKAGE}, 'debuggable': debuggable, 'certificateSha256': DEBUG_CERT,
            'certificateSubject': subjects[0], 'signatureSchemes': ['v2']}


def inventory(path):
    records = {}
    payload_bytes = 0
    with zipfile.ZipFile(path) as archive:
        for entry in archive.infolist():
            if SIGNATURE_ENTRY.fullmatch(entry.filename):
                continue
            if entry.filename in records or entry.flag_bits & 1:
                raise RuntimeError('Duplicate or encrypted ZIP entry')
            if entry.compress_type not in (zipfile.ZIP_STORED, zipfile.ZIP_DEFLATED):
                raise RuntimeError('Unsupported compression method')
            digest = hashlib.sha256()
            with archive.open(entry) as stream:
                for chunk in iter(lambda: stream.read(1024 * 1024), b''):
                    digest.update(chunk)
            records[entry.filename] = {'bytes': entry.file_size, 'sha256': digest.hexdigest(),
                                       'method': entry.compress_type}
            payload_bytes += entry.compress_size
    digest = hashlib.sha256()
    for name, record in sorted(records.items()):
        digest.update(name.encode('utf-8') + b'\0' + str(record['method']).encode() + b'\0'
                      + bytes.fromhex(record['sha256']))
    return records, payload_bytes, digest.hexdigest()


def recompress(source, destination):
    if destination.suffix != '.zip':
        raise RuntimeError('Unsigned working archive must use .zip, never .apk')
    with zipfile.ZipFile(source) as old, zipfile.ZipFile(destination, 'w', allowZip64=False) as new:
        for original in sorted(old.infolist(), key=lambda entry: entry.header_offset):
            if SIGNATURE_ENTRY.fullmatch(original.filename):
                continue
            entry = copy.copy(original)
            # Old local-header alignment belongs to old offsets. zipalign will
            # rebuild correct 4-byte/16-KiB alignment after the compact rewrite.
            entry.extra = b''
            entry.comment = b''
            new.writestr(entry, old.read(original), compress_type=entry.compress_type,
                         compresslevel=9 if entry.compress_type == zipfile.ZIP_DEFLATED else None)


def assert_alignment(path):
    with path.open('rb') as stream, zipfile.ZipFile(path) as archive:
        for entry in archive.infolist():
            if entry.compress_type != zipfile.ZIP_STORED:
                continue
            stream.seek(entry.header_offset + 26)
            name_length, extra_length = struct.unpack('<HH', stream.read(4))
            offset = entry.header_offset + 30 + name_length + extra_length
            alignment = 16384 if entry.filename.endswith('.so') else 4
            if offset % alignment:
                raise RuntimeError(f'Invalid {alignment}-byte alignment: {entry.filename}')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apk', type=Path, required=True)
    parser.add_argument('--sdk', type=Path, required=True)
    parser.add_argument('--keystore', type=Path)
    parser.add_argument('--alias')
    parser.add_argument('--probe-dir', type=Path)
    parser.add_argument('--shrink-enabled', action='store_true')
    parser.add_argument('--mapping-dir', type=Path)
    parser.add_argument('--build-type', choices=('debug', 'optimized'), default='debug')
    args = parser.parse_args()
    apk = args.apk.resolve()
    tools = sdk_tools(args.sdk)
    debuggable = args.build_type == 'debug'
    before_identity = identity(apk, tools, debuggable=debuggable)
    before, before_payload, content_hash = inventory(apk)
    source_size, source_sha = apk.stat().st_size, sha256(apk)
    mapping_hashes = {}
    if args.shrink_enabled:
        if not args.mapping_dir:
            parser.error('--mapping-dir required when --shrink-enabled')
        mapping_hashes = {p.name: sha256(p) for name in ('mapping.txt', 'mapping.prt')
                          if (p := args.mapping_dir / name).is_file()}
        if not mapping_hashes:
            raise RuntimeError('R8 output mapping is missing')
    if args.probe_dir:
        work = args.probe_dir.resolve()
        work.mkdir(parents=True, exist_ok=True)
        manager = None
    else:
        if apk.with_suffix('.apk.idsig').exists():
            raise RuntimeError('v4 .idsig sidecar requires a separate signing policy; original retained')
        if not args.keystore or not args.keystore.is_file() or not args.alias:
            parser.error('--keystore and --alias are required for signed delivery')
        if not all(os.environ.get(k) for k in ('MOLI_APK_STORE_PASSWORD', 'MOLI_APK_KEY_PASSWORD')):
            parser.error('Signing passwords must be supplied in the task environment')
        manager = tempfile.TemporaryDirectory(prefix='.compact-debug-', dir=apk.parent)
        work = Path(manager.name)
    try:
        unsigned, aligned = work / 'compact.zip', work / 'aligned.zip'
        recompress(apk, unsigned)
        run([tools['zipalign'], '-f', '-P', '16', '4', unsigned, aligned])
        run([tools['zipalign'], '-c', '-P', '16', '4', aligned])
        assert_alignment(aligned)
        after, after_payload, after_hash = inventory(aligned)
        if before != after or content_hash != after_hash:
            raise RuntimeError('Decoded entry bytes/names/compression methods changed')
        result = {'source': str(apk), 'sourceBytes': source_size, 'sourceSha256': source_sha,
                  'sourcePayloadBytes': before_payload, 'entryCount': len(before),
                  'decodedContentAndMethodsEqual': True, 'decodedContentAggregateSha256': content_hash,
                  'alignedUnsignedZipBytes': aligned.stat().st_size,
                  'recompressedPayloadBytes': after_payload,
                  'nativeAlignmentBytes': 16384, 'otherStoredAlignmentBytes': 4,
                  'deflateLevel': 9, 'identityBefore': before_identity,
                  'shrinkingEnabledByGradle': args.shrink_enabled,
                  'r8MappingSha256': mapping_hashes,
                  'probeOnly': bool(args.probe_dir), 'deviceValidation': '未测得'}
        if args.probe_dir:
            result['signedApkProduced'] = False
            report = work / 'probe.json'
        else:
            signed = work / 'signed.apk'
            run([tools['apksigner'], 'sign', '--ks', args.keystore, '--ks-key-alias', args.alias,
                 '--ks-pass', 'env:MOLI_APK_STORE_PASSWORD', '--key-pass', 'env:MOLI_APK_KEY_PASSWORD',
                 '--v1-signing-enabled', 'false', '--v2-signing-enabled', 'true',
                 '--v3-signing-enabled', 'false', '--v4-signing-enabled', 'false',
                 '--out', signed, aligned])
            if identity(signed, tools, debuggable=debuggable) != before_identity or inventory(signed)[0] != before:
                raise RuntimeError('Final signed identity or contents changed')
            run([tools['zipalign'], '-c', '-P', '16', '4', signed])
            assert_alignment(signed)
            # Release-style packaging can already be smaller. Keep the verified
            # AGP artifact in that case, rather than failing a valid build.
            use_compacted = signed.stat().st_size < source_size
            final = signed if use_compacted else apk
            result.update({'signedApkProduced': True,
                           'finalSha256': sha256(final), 'signatureAndIdentityVerified': True,
                           'finalBytes': final.stat().st_size,
                           'bytesRemoved': source_size - final.stat().st_size,
                           'compactedArtifactUsed': use_compacted})
            # APK replacement happens only after every content, signer and
            # alignment check. A failure leaves the original AGP output intact.
            if use_compacted:
                shutil.copymode(apk, signed)
                os.replace(signed, apk)
            report = apk.with_suffix('.apk.packaging.json')
        report.write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n')
        print(json.dumps(result, ensure_ascii=False, indent=2))
    finally:
        if manager:
            manager.cleanup()


if __name__ == '__main__':
    main()
