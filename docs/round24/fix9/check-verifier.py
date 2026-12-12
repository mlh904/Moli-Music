#!/usr/bin/env python3
"""Fix9 verifier regression checks; ZIP identity/profile compilation mocked, no delivery APKs."""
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
from compact_debug_apk import DEBUG_CERT, PACKAGE, recompress, inventory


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
    with zipfile.ZipFile(reference, 'w') as archive:
        archive.writestr('classes.dex', b'fixture', compress_type=zipfile.ZIP_DEFLATED)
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
         patch.object(verifier, 'check_contents', return_value={'fixture': True}), \
         patch.object(verifier, 'check_profiles', return_value='mock Profile/DEX check'), \
         patch.object(verifier.subprocess, 'check_output', return_value=manifest):
        verify = lambda: verifier.verify(apk, work, mapping, reference)
        report = verify()
        assert report['bytes'] == 17_000_000
        assert len(report['baselineProfiles']) == 2
        assert report['referenceDebugApk']['samePackageVersionSigner']
        assert report['referenceDebugApk']['dexDeflateMatchesOptimized']
        assert 'sizeRangeBytes' not in report
        assert 'non-debuggable' in report['sizeExplanation']
        for size in (8_681_466, 15_999_999, 16_000_000, 18_000_000, 18_000_001):
            fixture(size)
            assert verify()['bytes'] == size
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
        with zipfile.ZipFile(mapping / 'mapping.prt', 'w') as out:
            out.writestr('METADATA', b'ignored')
            out.writestr('fixture', b'fixture.Original -> a:\n')
        assert verify()['profileVerificationUsesR8Mapping']
        assert set(verify()['r8MappingSha256']) == {'mapping.prt'}
        (mapping / 'mapping.txt').write_text('# fixture map\n')
        assert verify()['buildPolicy']['minifyEnabled'] is True
        with patch.object(verifier, 'check_profiles', side_effect=RuntimeError('Profile/DEX mismatch')):
            rejected(verify, 'Profile/DEX mismatch')
    print('PASS: records actual size including 8,681,466 bytes without size gate; '
          'reference identity, profiles, manifest, Profile/DEX errors, required text/partition mapping.')

with tempfile.TemporaryDirectory(prefix='moli-fix9-dex-') as directory:
    work = Path(directory)
    apk, reference = work / 'fixture.zip', work / 'reference.zip'
    with zipfile.ZipFile(reference, 'w') as archive:
        archive.writestr('classes.dex', b'fixture', compress_type=zipfile.ZIP_STORED)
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
         patch.object(verifier, 'check_contents', return_value={'fixture': True}), \
         patch.object(verifier, 'check_profiles', return_value='mock Profile/DEX check'), \
         patch.object(verifier.subprocess, 'check_output', return_value=(
             'androidx.profileinstaller.ProfileInstallerInitializer '
             'androidx.profileinstaller.ProfileInstallReceiver')):
        fixture(zipfile.ZIP_DEFLATED)
        report = verifier.verify(apk, work, mapping, reference)
        assert set(report['dexEntries']) == {'classes.dex', 'classes2.dex'}
        assert not report['referenceDebugApk']['dexDeflateMatchesOptimized']
        compact = work / 'compact.zip'
        recompress(apk, compact)
        assert inventory(apk)[0] == inventory(compact)[0]
        for method, with_dex, message in [(zipfile.ZIP_STORED, True, 'ZIP_DEFLATED'),
                                          (zipfile.ZIP_DEFLATED, False, 'no classes DEX')]:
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

# Real ZIP/resource inventory checks, independent of identity/profile mocks above.
with tempfile.TemporaryDirectory(prefix='moli-fix9-contents-') as directory:
    work = Path(directory)
    apk, reference = work / 'current.zip', work / 'debug.zip'
    def write(path, *, missing=None, native=b'elf', asset=b'data', extra=False):
        with zipfile.ZipFile(path, 'w') as archive:
            for name, data in {'resources.arsc': b'arsc', 'res/icon.png': b'icon',
                               'lib/arm64-v8a/libfixture.so': native,
                               'assets/plugin.js': asset, 'data/dictionary/test.txt': b'dict'}.items():
                if name != missing:
                    archive.writestr(name, data)
            if extra:
                archive.writestr('unused-library-entry', b'fixture')
    write(reference, extra=True)
    dump = ('resource 0x7f010000 mipmap/ic_launcher\n  () (file) res/icon.png type=PNG\n'
            'resource 0x7f020000 xml/network_security_config\n')
    write(apk)
    with patch.object(verifier.subprocess, 'check_output', return_value=dump):
        check = lambda: verifier.check_contents(apk, reference, {'aapt2': 'mock'})
        report = check()
        assert report['entryCountDelta'] == -1  # shrinking may legitimately reduce count
        assert report['nativeLibrariesByteIdentical'] and report['assetsAndDataByteIdentical']
        for kwargs, message in [({'native': b'changed'}, 'native libraries'),
                                 ({'missing': 'lib/arm64-v8a/libfixture.so'}, 'native libraries'),
                                 ({'asset': b'changed'}, 'assets/data'),
                                 ({'missing': 'assets/plugin.js'}, 'assets/data'),
                                 ({'missing': 'res/icon.png'}, 'references missing'),
                                 ({'missing': 'resources.arsc'}, 'Missing/empty Android resources')]:
            write(apk, **kwargs)
            try:
                check()
            except RuntimeError as error:
                assert message in str(error), str(error)
            else:
                raise AssertionError('Incomplete contents accepted: ' + message)
        write(apk)
        with patch.object(verifier.subprocess, 'check_output', side_effect=[
            dump.replace('mipmap/ic_launcher', 'drawable/library'), dump]):
            try:
                check()
            except RuntimeError as error:
                assert 'Required app resources missing' in str(error)
            else:
                raise AssertionError('Missing launcher resource accepted')
    print('PASS: actual ZIP counts/CRC/native ABI/hash/assets/data inventory; '
          'resource table file references and required resource names; missing/changed content rejected.')
