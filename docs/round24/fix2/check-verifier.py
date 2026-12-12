#!/usr/bin/env python3
"""Verifier regression checks using unsigned ZIP fixtures, never delivery APKs."""
from pathlib import Path
import copy
import subprocess
import sys
import tempfile
from unittest.mock import patch
import zipfile

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / 'tools'))
import verify_optimized_apk as verifier
from compact_debug_apk import DEBUG_CERT, PACKAGE


def rejected(action, message):
    try:
        action()
    except (RuntimeError, KeyError) as error:
        assert message in str(error), str(error)
    else:
        raise AssertionError('Expected rejection: ' + message)


with tempfile.TemporaryDirectory(prefix='round24-verifier-') as directory:
    work = Path(directory)
    apk, reference = work / 'fixture.zip', work / 'reference.zip'
    reference.write_bytes(b'reference identity is mocked, not a signed APK')
    mapping = work / 'mapping'
    mapping.mkdir()
    (mapping / 'mapping.txt').write_text('# test mapping\n')

    def fixture(size=17_000_000, missing=None, corrupt=False):
        def write(padding):
            with zipfile.ZipFile(apk, 'w') as archive:
                for name, magic in [('baseline.prof', b'pro\0'), ('baseline.profm', b'prm\0')]:
                    if name != missing:
                        archive.writestr('assets/dexopt/' + name,
                                         (b'bad!' if corrupt else magic) + b'015\0payload')
                archive.writestr('classes.dex', b'dex\n035\0fixture',
                                 compress_type=zipfile.ZIP_DEFLATED)
                archive.writestr('fixture-padding', b'\0' * padding)
        write(0)
        write(size - apk.stat().st_size)

    def identity(path, tools, *, debuggable):
        assert debuggable == (path == reference)
        return {'package': dict(PACKAGE), 'debuggable': debuggable,
                'certificateSha256': DEBUG_CERT, 'signatureSchemes': ['v2']}

    manifest = ('androidx.profileinstaller.ProfileInstallerInitializer '
                'androidx.profileinstaller.ProfileInstallReceiver')
    fixture()
    with patch.object(verifier, 'sdk_tools', return_value={'aapt2': 'mock-aapt2'}), \
         patch.object(verifier, 'identity', side_effect=identity) as identities, \
         patch.object(verifier, 'assert_alignment'), \
         patch.object(verifier.subprocess, 'check_output', return_value=manifest):
        verify = lambda: verifier.verify(apk, work, mapping, reference)
        report = verify()
        assert report['bytes'] == 17_000_000
        assert len(report['baselineProfiles']) == 2
        assert report['referenceDebugApk']['samePackageVersionSigner']
        for size in (16_000_000, 18_000_000):
            fixture(size)
            assert verify()['bytes'] == size
        for size in (8_681_466, 15_999_999, 18_000_001):
            fixture(size)
            rejected(verify, 'outside')
        fixture(missing='baseline.profm')
        rejected(verify, 'baseline.profm')
        fixture(corrupt=True)
        rejected(verify, 'Missing/invalid')
        fixture()
        for key, value in [('package', {**PACKAGE, 'versionCode': '30'}),
                           ('package', {**PACKAGE, 'versionName': 'other'}),
                           ('package', {**PACKAGE, 'name': 'other.app'}),
                           ('certificateSha256', 'wrong'), ('signatureSchemes', ['v1'])]:
            def mismatch(path, tools, *, debuggable):
                result = copy.deepcopy(identity(path, tools, debuggable=debuggable))
                if path == reference:
                    result[key] = value
                return result
            identities.side_effect = mismatch
            rejected(verify, 'identity mismatch')
        identities.side_effect = identity
        with patch.object(verifier.subprocess, 'check_output', return_value=''):
            rejected(verify, 'initializer missing')
        (mapping / 'mapping.txt').unlink()
        rejected(verify, 'R8 mapping missing')
    print('PASS: inclusive 16–18 MB limits; 8,681,466-byte regression rejected; '
          'reference debuggability/package/version/signer, profiles, manifest and mapping checks.')

# Confirm the actual historical artifact is rejected before SDK/signing checks.
actual = ROOT / 'app/build/outputs/apk/optimized/app-optimized.apk'
if actual.is_file() and actual.stat().st_size == 8_681_466:
    rejected(lambda: verifier.verify(actual, ROOT, ROOT, reference), 'outside')
    print('PASS: actual previous 8,681,466-byte optimized APK rejected.')

config = (ROOT / 'app/build.gradle.kts').read_text()
base = subprocess.check_output(['git', 'show', '87a5b96:app/build.gradle.kts'], cwd=ROOT, text=True)
debug_block = lambda source: source.split('        debug {', 1)[1].split('        release {', 1)[0]
assert debug_block(config) == debug_block(base)
optimized = config.split('        create("optimized") {', 1)[1].split('\n        }', 1)[0]
settings = [line.strip() for line in optimized.splitlines()
            if line.strip() and not line.strip().startswith('//')]
assert settings == ['initWith(getByName("debug"))', 'isDebuggable = false', 'isShrinkResources = false',
                    'proguardFile("proguard-optimized.pro")',
                    'matchingFallbacks += "debug"']
for profile in ('baseline-prof.txt', 'startup-prof.txt'):
    path = 'app/src/main/profiles/' + profile
    assert (ROOT / path).read_bytes() == subprocess.check_output(['git', 'show', '87a5b96:' + path], cwd=ROOT)
print('PASS: Debug block and both profile inputs unchanged; optimized overrides only '
      'debuggability, effective resource shrinking/R8 optimization and dependency fallback after initWith(debug).')
