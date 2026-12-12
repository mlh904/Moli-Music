#!/usr/bin/env python3
"""Outer terminal: verify an already-built optimized APK, without modifying it."""
from pathlib import Path
import argparse
import hashlib
import json
import re
import subprocess
import zipfile

from compact_debug_apk import DEBUG_CERT, identity, sdk_tools, assert_alignment


def sha256(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def verify(apk, sdk, mapping_dir, reference=None):
    tools = sdk_tools(sdk)
    result = identity(apk, tools, debuggable=False)
    assert_alignment(apk)
    manifest = subprocess.check_output([
        str(tools['aapt2']), 'dump', 'xmltree', str(apk), '--file', 'AndroidManifest.xml'
    ], text=True)
    if 'androidx.profileinstaller.ProfileInstallerInitializer' not in manifest:
        raise RuntimeError('ProfileInstaller initializer missing from final manifest')
    if 'androidx.profileinstaller.ProfileInstallReceiver' not in manifest:
        raise RuntimeError('ProfileInstaller receiver missing from final manifest')
    profiles, composition = {}, {}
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
    mappings = {p.name: sha256(p) for name in ('mapping.txt', 'mapping.prt')
                if (p := mapping_dir / name).is_file()}
    if not mappings:
        raise RuntimeError('R8 mapping missing for optimized variant')
    result.update({'apk': str(apk.resolve()), 'bytes': apk.stat().st_size,
                   'decimalMB': round(apk.stat().st_size / 1_000_000, 3),
                   'MiB': round(apk.stat().st_size / 1024**2, 3), 'sha256': sha256(apk),
                   'baselineProfiles': profiles, 'profileInstallerInManifest': True,
                   'composition': composition, 'r8MappingSha256': mappings,
                   'zipOverheadBytes': apk.stat().st_size - sum(v['zipPayloadBytes'] for v in composition.values()),
                   'deviceDexopt': 'Not measured; APK profile presence does not prove device AOT compilation',
                   'deviceValidation': '待真机细日志验证'})
    if reference is not None:
        previous = identity(reference, tools, debuggable=True)
        if previous['certificateSha256'] != DEBUG_CERT:
            raise RuntimeError('Reference certificate mismatch')
        result['referenceDebugApk'] = {'path': str(reference.resolve()), 'sha256': sha256(reference),
                                       'bytes': reference.stat().st_size, 'samePackageVersionSigner': True}
    return result


def main():
    root = Path(__file__).resolve().parents[1]
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apk', type=Path, default=root / 'app/build/outputs/apk/optimized/app-optimized.apk')
    parser.add_argument('--sdk', type=Path, default=Path('/data/workspace/android-sdk'))
    parser.add_argument('--mapping-dir', type=Path, default=root / 'app/build/outputs/mapping/optimized')
    parser.add_argument('--reference-apk', type=Path)
    args = parser.parse_args()
    report = verify(args.apk, args.sdk, args.mapping_dir, args.reference_apk)
    report['commit'] = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=root, text=True).strip()
    output = args.apk.with_suffix('.apk.verification.json')
    output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n')
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == '__main__':
    main()
