#!/usr/bin/env python3
"""Verify a built optimized APK against preserved Debug identity (no APK writes).

Optimized inherits release R8/resource shrinking, with Debug signing.
Record actual size; require debuggable=false, valid Profiles and DEFLATE DEX.
Compare package/Debug signing and versionCode upgrade against the preserved reference APK.
"""
from pathlib import Path
from contextlib import contextmanager
import argparse
import hashlib
import json
import re
import subprocess
import tempfile
import zipfile

from compact_debug_apk import DEBUG_CERT, identity, sdk_tools, assert_alignment
from check_optimized_profiles import check_profiles

SIZE_EXPLANATION = (
    'Compared with Debug, non-debuggable release mode enables R8 code shrinking, '
    'optimization/obfuscation and resource shrinking. Size reduction alone is not '
    'evidence of missing content; integrity checks are reported separately.')


@contextmanager
def profile_mapping(mapping_dir):
    """AGP 9 may emit partitioned R8 mapping only; profgen expects text."""
    if mapping_dir and (mapping_dir / 'mapping.txt').is_file():
        yield mapping_dir / 'mapping.txt'
    elif mapping_dir and (mapping_dir / 'mapping.prt').is_file():
        with tempfile.TemporaryDirectory(prefix='moli-r8-map-') as directory:
            path = Path(directory) / 'mapping.txt'
            with zipfile.ZipFile(mapping_dir / 'mapping.prt') as archive, path.open('wb') as out:
                for entry in archive.infolist():
                    if entry.filename == 'METADATA' or entry.is_dir():
                        continue
                    out.write(archive.read(entry) + b'\n')
            yield path
    else:
        raise RuntimeError('R8 mapping missing for optimized variant')


def content_inventory(apk):
    records = {}
    with zipfile.ZipFile(apk) as archive:
        for entry in archive.infolist():
            if entry.filename in records or entry.flag_bits & 1:
                raise RuntimeError('Duplicate or encrypted ZIP entry')
            data = archive.read(entry)  # Checks CRC for every entry.
            records[entry.filename] = {'bytes': len(data),
                                      'sha256': hashlib.sha256(data).hexdigest()}
    return records


def resource_inventory(apk, tools, records):
    dump = subprocess.check_output([str(tools['aapt2']), 'dump', 'resources', str(apk)], text=True)
    names = set(re.findall(r'^\s*resource 0x[0-9a-fA-F]+ (\S+)', dump, re.M))
    files = set(re.findall(r'\(file\) (res/\S+)', dump))
    if 'resources.arsc' not in records or not names or not files:
        raise RuntimeError('Missing/empty Android resources')
    missing = sorted(files - records.keys())
    if missing:
        raise RuntimeError('Resource table references missing ZIP files: ' + ', '.join(missing))
    return names, files


def check_contents(apk, reference, tools):
    current, previous = content_inventory(apk), content_inventory(reference)
    for label, select in (
        ('native libraries', lambda n: n.startswith('lib/') and n.endswith('.so')),
        ('assets/data', lambda n: (n.startswith(('assets/', 'data/', 'nlp/'))
                                  and not n.startswith('assets/dexopt/') and not n.endswith('/'))),
    ):
        before = {n: v for n, v in previous.items() if select(n)}
        after = {n: v for n, v in current.items() if select(n)}
        if (label == 'native libraries' and not before) or before != after:
            raise RuntimeError('Missing/changed ' + label + ' compared with reference Debug')
    names, files = resource_inventory(apk, tools, current)
    old_names, old_files = resource_inventory(reference, tools, previous)
    required = {n for n in old_names if n.startswith((
        'mipmap/', 'xml/', 'style/Theme.SongguoMusic', 'drawable/soft_liquid_',
        'drawable/netease', 'drawable/qq_', 'drawable/kugou', 'drawable/qishui',
        'drawable/local_music', 'drawable/ic_notification'))}
    if not required or not required <= names:
        raise RuntimeError('Required app resources missing: ' + ', '.join(sorted(required - names)))
    natives = {n: v for n, v in current.items() if n.startswith('lib/') and n.endswith('.so')}
    return {
        'allEntriesReadAndCrcVerified': True,
        'entryCount': len(current), 'referenceEntryCount': len(previous),
        'entryCountDelta': len(current) - len(previous),
        'nativeLibrariesByteIdentical': True, 'nativeLibraries': natives,
        'nativeAbis': sorted({n.split('/')[1] for n in natives}),
        'assetsAndDataByteIdentical': True,
        'resources': {'namedCount': len(names), 'referenceNamedCount': len(old_names),
                      'fileCount': len(files), 'referenceFileCount': len(old_files),
                      'allFileReferencesPresent': True, 'requiredNames': sorted(required),
                      'removedNames': sorted(old_names - names),
                      'addedNames': sorted(names - old_names)},
        'note': 'Entry/resource counts may decrease with R8/resource shrinking; '
                'required app resources, all resource file references, assets/data and native libraries are checked.'}

def sha256(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def verify(apk, sdk, mapping_dir, reference, gradle_home=None):
    size = apk.stat().st_size
    tools = sdk_tools(sdk)
    result = identity(apk, tools, debuggable=False)
    previous = identity(reference, tools, debuggable=True, check_version=False)
    if any(result[key] != previous[key] for key in
           ('certificateSha256', 'signatureSchemes')) or result['package']['name'] != previous['package']['name']:
        raise RuntimeError('Optimized/reference package or signing identity mismatch')
    if int(result['package']['versionCode']) <= int(previous['package']['versionCode']):
        raise RuntimeError('Optimized versionCode must be higher than the preserved reference APK')
    if previous['certificateSha256'] != DEBUG_CERT:
        raise RuntimeError('Reference certificate mismatch')
    assert_alignment(apk)
    manifest = subprocess.check_output([
        str(tools['aapt2']), 'dump', 'xmltree', str(apk), '--file', 'AndroidManifest.xml'
    ], text=True)
    if 'androidx.profileinstaller.ProfileInstallerInitializer' not in manifest:
        raise RuntimeError('ProfileInstaller initializer missing from final manifest')
    if 'androidx.profileinstaller.ProfileInstallReceiver' not in manifest:
        raise RuntimeError('ProfileInstaller receiver missing from final manifest')
    profiles, composition, dex_entries = {}, {}, {}
    with zipfile.ZipFile(apk) as archive:
        for name, magic in [('assets/dexopt/baseline.prof', b'pro\x00'),
                            ('assets/dexopt/baseline.profm', b'prm\x00')]:
            data = archive.read(name)
            if len(data) <= 8 or data[:4] != magic:
                raise RuntimeError('Missing/invalid compiled Baseline Profile: ' + name)
            profiles[name] = {'bytes': len(data), 'formatVersion': data[4:8].hex(),
                              'sha256': hashlib.sha256(data).hexdigest()}
        for entry in archive.infolist():
            name = entry.filename
            if re.fullmatch(r'classes\d*\.dex', name):
                if entry.compress_type != zipfile.ZIP_DEFLATED:
                    raise RuntimeError('Optimized DEX must be ZIP_DEFLATED: ' + name)
                dex_entries[name] = {'method': 'DEFLATE', 'bytes': entry.file_size,
                                     'zipPayloadBytes': entry.compress_size}
            group = ('dex' if re.fullmatch(r'classes\d*\.dex', name) else
                     'baselineProfile' if name.startswith('assets/dexopt/') else
                     'native' if name.startswith('lib/') else
                     'assets' if name.startswith('assets/') else
                     'resources' if name.startswith('res/') or name == 'resources.arsc' else 'other')
            row = composition.setdefault(group, {'entries': 0, 'zipPayloadBytes': 0, 'decodedBytes': 0})
            row['entries'] += 1
            row['zipPayloadBytes'] += entry.compress_size
            row['decodedBytes'] += entry.file_size
        if 'assets/private-playback-accounts.json' in archive.namelist():
            raise RuntimeError('Unexpected embedded private playback accounts')
    if not dex_entries:
        raise RuntimeError('Optimized APK has no classes DEX entries')
    mapping_hashes = {name: sha256(path) for name in ('mapping.txt', 'mapping.prt')
                      if mapping_dir and (path := mapping_dir / name).is_file()}
    with profile_mapping(mapping_dir) as mapping:
        # Retrace consumes the original partition metadata; profgen uses converted text.
        retrace_mapping = (mapping_dir / 'mapping.txt' if (mapping_dir / 'mapping.txt').is_file()
                           else mapping_dir / 'mapping.prt')
        profile_check = check_profiles(apk, Path(__file__).resolve().parents[1], gradle_home, mapping,
                                       retrace_mapping)
    integrity = check_contents(apk, reference, tools)
    result.update({'apk': str(apk.resolve()), 'bytes': size,
                   'sizePolicy': 'Record actual size; no artificial 16–18 MB limit',
                   'sizeExplanation': SIZE_EXPLANATION, 'contentIntegrity': integrity,
                   'decimalMB': round(size / 1_000_000, 3),
                   'MiB': round(size / 1024**2, 3), 'sha256': sha256(apk),
                   'baselineProfiles': profiles, 'profileInstallerInManifest': True,
                   'composition': composition, 'dexEntries': dex_entries,
                   'buildPolicy': {'base': 'release', 'minifyEnabled': True, 'shrinkResources': True,
                                   'r8Optimize': True, 'releaseDifference': 'Debug signing only'},
                   'r8MappingSha256': mapping_hashes, 'profileVerificationUsesR8Mapping': True,
                   'profileDexCheck': profile_check,
                   'zipOverheadBytes': size - sum(v['zipPayloadBytes'] for v in composition.values()),
                   'deviceDexopt': 'Not measured; APK profile presence does not prove device AOT compilation',
                   'deviceValidation': '待真机细日志验证'})
    with zipfile.ZipFile(reference) as archive:
        reference_dex = {e.filename: e.compress_type for e in archive.infolist()
                         if re.fullmatch(r'classes\d*\.dex', e.filename)}
    result['referenceDebugApk'] = {'path': str(reference.resolve()), 'sha256': sha256(reference),
                                   'bytes': reference.stat().st_size, 'samePackageSigner': True,
                                   'package': previous['package'],
                                   'versionCodeIncreased': int(result['package']['versionCode']) > int(previous['package']['versionCode']),
                                   'sizeDeltaBytes': size - reference.stat().st_size,
                                   'dexZipMethods': reference_dex,
                                   'dexDeflateMatchesOptimized': bool(reference_dex) and all(
                                       method == zipfile.ZIP_DEFLATED for method in reference_dex.values())}
    return result


def main():
    root = Path(__file__).resolve().parents[1]
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apk', type=Path, default=root / 'app/build/outputs/apk/optimized/app-optimized.apk')
    parser.add_argument('--mapping-dir', type=Path, default=root / 'app/build/outputs/mapping/optimized',
                        help='Required matching R8 mapping.txt or mapping.prt from the same optimized build')
    parser.add_argument('--sdk', type=Path, default=Path('/data/workspace/android-sdk'))
    parser.add_argument('--gradle-user-home', type=Path,
                        help='Gradle cache containing the build AGP 9.3.2 jars (no Gradle invocation)')
    parser.add_argument('--reference-apk', type=Path, required=True,
                        help='Preserved round23 Debug APK for package/version/signer comparison')
    args = parser.parse_args()
    report = verify(args.apk, args.sdk, args.mapping_dir, args.reference_apk, args.gradle_user_home)
    report['commit'] = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=root, text=True).strip()
    output = args.apk.with_suffix('.apk.verification.json')
    output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n')
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == '__main__':
    main()
