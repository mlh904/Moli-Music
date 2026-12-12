#!/usr/bin/env python3
"""Verify a built optimized APK against preserved Debug identity (no APK writes).

Optimized uses R8 with -dontshrink/-dontobfuscate/-dontoptimize and no resource shrinking.
Target: 16–18 decimal MB, debuggable=false, Baseline/Startup Profiles and DEFLATE DEX.
Compare package/version/Debug signing against the preserved reference APK.
"""
from pathlib import Path
import argparse
import hashlib
import json
import re
import subprocess
import zipfile

from compact_debug_apk import DEBUG_CERT, identity, sdk_tools, assert_alignment
from check_optimized_profiles import check_profiles

MIN_APK_BYTES = 16_000_000
MAX_APK_BYTES = 18_000_000


def sha256(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def verify(apk, sdk, mapping_dir, reference, gradle_home=None):
    size = apk.stat().st_size
    if not MIN_APK_BYTES <= size <= MAX_APK_BYTES:
        raise RuntimeError(f'Optimized APK size {size:,} bytes is outside '
                           f'{MIN_APK_BYTES:,}–{MAX_APK_BYTES:,} bytes (16–18 decimal MB)')
    tools = sdk_tools(sdk)
    result = identity(apk, tools, debuggable=False)
    previous = identity(reference, tools, debuggable=True)
    if any(result[key] != previous[key] for key in
           ('package', 'certificateSha256', 'signatureSchemes')):
        raise RuntimeError('Optimized/reference package, version or signing identity mismatch')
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
    # -dontobfuscate keeps source names. Verify HRF against DEX directly, without
    # assuming R8 emits a text map (AGP may emit only partitioned mapping.prt).
    mapping_hashes = {name: sha256(path) for name in ('mapping.txt', 'mapping.prt')
                      if mapping_dir and (path := mapping_dir / name).is_file()}
    profile_check = check_profiles(apk, Path(__file__).resolve().parents[1], gradle_home)
    result.update({'apk': str(apk.resolve()), 'bytes': size,
                   'sizeRangeBytes': {'min': MIN_APK_BYTES, 'max': MAX_APK_BYTES},
                   'decimalMB': round(size / 1_000_000, 3),
                   'MiB': round(size / 1024**2, 3), 'sha256': sha256(apk),
                   'baselineProfiles': profiles, 'profileInstallerInManifest': True,
                   'composition': composition, 'dexEntries': dex_entries,
                   'minifyEnabled': True, 'r8MappingSha256': mapping_hashes,
                   'profileVerificationUsesSourceNames': True,
                   'profileDexCheck': profile_check,
                   'zipOverheadBytes': size - sum(v['zipPayloadBytes'] for v in composition.values()),
                   'deviceDexopt': 'Not measured; APK profile presence does not prove device AOT compilation',
                   'deviceValidation': '待真机细日志验证'})
    with zipfile.ZipFile(reference) as archive:
        reference_dex = {e.filename: e.compress_type for e in archive.infolist()
                         if re.fullmatch(r'classes\d*\.dex', e.filename)}
    result['referenceDebugApk'] = {'path': str(reference.resolve()), 'sha256': sha256(reference),
                                   'bytes': reference.stat().st_size, 'samePackageVersionSigner': True,
                                   'dexZipMethods': reference_dex,
                                   'dexDeflateMatchesOptimized': bool(reference_dex) and all(
                                       method == zipfile.ZIP_DEFLATED for method in reference_dex.values())}
    return result


def main():
    root = Path(__file__).resolve().parents[1]
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apk', type=Path, default=root / 'app/build/outputs/apk/optimized/app-optimized.apk')
    parser.add_argument('--mapping-dir', type=Path, default=root / 'app/build/outputs/mapping/optimized',
                        help='Optional R8 artifact hashes from the same optimized build; source-name Profile verification needs no map')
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
