#!/usr/bin/env python3
"""Offline fix4 verifier/config checks. ZIP fixtures are never delivery APKs."""
from pathlib import Path
import runpy
import subprocess
import sys
import tempfile
from unittest.mock import patch
import zipfile

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / 'tools'))
import verify_optimized_apk as verifier
from compact_debug_apk import recompress, inventory

runpy.run_path(str(ROOT / 'docs/round24/fix2/check-verifier.py'))
config = (ROOT / 'app/build.gradle.kts').read_text()
assert 'useLegacyPackaging' not in config
assert 'useEmbeddedDex' not in (ROOT / 'app/src/main/AndroidManifest.xml').read_text()
# Besides comments and explicit Debug-parity overrides, Gradle returns to fix2.
base = subprocess.check_output(['git', 'show', '2123b61:app/build.gradle.kts'], cwd=ROOT, text=True)
def settings(text):
    return [line.strip() for line in text.splitlines()
            if line.strip() and not line.strip().startswith('//')
            and line.strip() not in ('isShrinkResources = false',
                                     'proguardFile("proguard-optimized.pro")')]
assert settings(config) == settings(base)
print('PASS: only effective resource shrinking/R8 optimization differs from fix2; no DEX override.', flush=True)

with tempfile.TemporaryDirectory(prefix='moli-fix4-') as directory:
    work = Path(directory)
    apk, reference = work / 'fixture.zip', work / 'reference.zip'
    reference.write_bytes(b'mocked identity reference')
    mapping = work / 'mapping'
    mapping.mkdir()
    (mapping / 'mapping.txt').write_text('# fixture')
    def fixture(method, with_dex=True):
        def write(padding):
            with zipfile.ZipFile(apk, 'w') as archive:
                for name, magic in [('baseline.prof', b'pro\0'), ('baseline.profm', b'prm\0')]:
                    archive.writestr('assets/dexopt/' + name, magic + b'015\0fixture')
                if with_dex:
                    archive.writestr('classes.dex', b'dex\n035\0fixture', compress_type=zipfile.ZIP_DEFLATED)
                    archive.writestr('classes2.dex', b'dex\n035\0fixture2', compress_type=method)
                archive.writestr('fixture-padding', b'\0' * padding)
        write(0)
        write(17_000_000 - apk.stat().st_size)
    identity = lambda path, tools, debuggable: {
        'package': {'name': 'com.songguomusic.app', 'versionName': '1.2.0', 'versionCode': '29'},
        'certificateSha256': verifier.DEBUG_CERT, 'signatureSchemes': ['v2'], 'debuggable': debuggable}
    with patch.object(verifier, 'sdk_tools', return_value={'aapt2': 'mock'}), \
         patch.object(verifier, 'identity', side_effect=identity), \
         patch.object(verifier, 'assert_alignment'), \
         patch.object(verifier.subprocess, 'check_output', return_value=(
             'androidx.profileinstaller.ProfileInstallerInitializer '
             'androidx.profileinstaller.ProfileInstallReceiver')):
        fixture(zipfile.ZIP_DEFLATED)
        report = verifier.verify(apk, work, mapping, reference)
        assert set(report['dexEntries']) == {'classes.dex', 'classes2.dex'}
        compact = work / 'compact.zip'
        recompress(apk, compact)
        assert inventory(apk)[0] == inventory(compact)[0]
        for method, with_dex, message in [(zipfile.ZIP_STORED, True, 'ZIP_DEFLATED'),
                                          (zipfile.ZIP_STORED, False, 'no classes DEX')]:
            fixture(method, with_dex)
            try:
                verifier.verify(apk, work, mapping, reference)
            except RuntimeError as error:
                assert message in str(error), str(error)
            else:
                raise AssertionError('Verifier accepted invalid DEX packaging')
    print('PASS: verifier accepts DEFLATE multi-DEX, rejects stored secondary/missing DEX; '
          'compaction preserves entry bytes and methods', flush=True)

# Exercise actual identity enforcement without signed APK fixtures or secrets.
from compact_debug_apk import identity, PACKAGE
badging = "package: name='com.songguomusic.app' versionCode='29' versionName='1.2.0'\n"
signature = ('Signer #1 certificate SHA-256 digest: ' + verifier.DEBUG_CERT + '\n'
             'Verified using v2 scheme (APK Signature Scheme v2): true\n')
def rejected(action):
    try:
        action()
    except RuntimeError:
        return
    raise AssertionError('Expected identity rejection')
with patch('compact_debug_apk.run', side_effect=[badging, signature]):
    assert identity(Path('fixture'), {'aapt2': 'mock', 'apksigner': 'mock'}, debuggable=False)['package'] == PACKAGE
for content, cert in [(badging + 'application-debuggable\n', signature),
                      (badging.replace("'29'", "'30'"), signature),
                      (badging, signature.replace(verifier.DEBUG_CERT, '0' * 64))]:
    with patch('compact_debug_apk.run', side_effect=[content, cert]):
        rejected(lambda: identity(Path('fixture'), {'aapt2': 'mock', 'apksigner': 'mock'}, debuggable=False))
print('PASS: actual identity helper rejects debuggable optimized, wrong version and wrong certificate.', flush=True)

# Read historical artifacts; these are not fix4 builds. No credentials are opened.
for variant in ('debug', 'optimized'):
    apk = ROOT / f'app/build/outputs/apk/{variant}/app-{variant}.apk'
    if not apk.is_file():
        continue
    with zipfile.ZipFile(apk) as archive:
        entries = archive.infolist()
        dex = [e for e in entries if verifier.re.fullmatch(r'classes\d*\.dex', e.filename)]
        print(f'Historical {variant}: file={apk.stat().st_size}, '
              f'compress_sum={sum(e.compress_size for e in entries)}, '
              f'raw_sum={sum(e.file_size for e in entries)}, '
              f'dex_compress_sum={sum(e.compress_size for e in dex)}, '
              f'dex_raw_sum={sum(e.file_size for e in dex)}, '
              f'dex_methods={sorted({e.compress_type for e in dex})}', flush=True)
        if variant == 'optimized':
            try:
                verifier.verify(apk, ROOT, ROOT, apk)
            except RuntimeError as error:
                assert 'outside' in str(error), str(error)
                print('PASS: historical undersized optimized rejected by size gate.', flush=True)
            else:
                raise AssertionError('Historical undersized optimized was accepted')
