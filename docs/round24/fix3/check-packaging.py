#!/usr/bin/env python3
"""Offline API/behavior checks against cached AGP 9.3.2; never builds an APK."""
from pathlib import Path
import hashlib
import os
import runpy
import subprocess
import sys
import tempfile
from unittest.mock import patch
import zipfile

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[3]
CACHE = ROOT / '.codex-work/cache/gradle-user'
MODULES = CACHE / 'caches/modules-2/files-2.1'
sys.path.insert(0, str(ROOT / 'tools'))
import verify_optimized_apk as verifier
from compact_debug_apk import recompress, inventory

# Retain all existing inclusive size/identity/profile regression checks.
runpy.run_path(str(ROOT / 'docs/round24/fix2/check-verifier.py'))
jars = sorted(MODULES.rglob('*.jar')) + sorted((CACHE / 'wrapper/dists').rglob('gradle-9.7.1/lib/*.jar'))
classpath = os.pathsep.join(map(str, jars))
api = next(MODULES.glob('com.android.tools.build/gradle-api/9.3.2/*/*.jar'))
builder = next(MODULES.glob('com.android.tools.build/builder/9.3.2/*/*.jar'))
print('AGP API SHA256:', hashlib.sha256(api.read_bytes()).hexdigest(), flush=True)
print('AGP builder SHA256:', hashlib.sha256(builder.read_bytes()).hexdigest(), flush=True)
with tempfile.TemporaryDirectory(prefix='moli-fix3-') as directory:
    work = Path(directory)
    java = work / 'DexPolicyProbe.java'
    java.write_text('''import com.android.builder.packaging.PackagingUtils;
import com.android.builder.packaging.DexPackagingMode;
public class DexPolicyProbe {
  public static void main(String[] args) {
    if (PackagingUtils.getDexPackagingMode(null, true) != DexPackagingMode.COMPRESSED)
      throw new AssertionError("legacy=true must compress DEX");
    if (PackagingUtils.getDexPackagingMode(null, false) != DexPackagingMode.UNCOMPRESSED)
      throw new AssertionError("legacy=false must store DEX");
    System.out.println("PASS: actual AGP 9.3.2: legacy=true -> COMPRESSED; false -> UNCOMPRESSED");
  }
}
''')
    subprocess.run(['javac', '-proc:none', '-cp', classpath, '-d', str(work), str(java)], check=True)
    subprocess.run(['java', '-cp', str(work) + os.pathsep + classpath, 'DexPolicyProbe'], check=True)
    # Compile the exact production callback with the real AGP/Gradle Kotlin APIs.
    config = (ROOT / 'app/build.gradle.kts').read_text()
    callback = config.split('androidComponents {', 1)[1].split('// Fast DEFLATE', 1)[0].rstrip()
    source = work / 'VariantApiProbe.kt'
    source.write_text('import com.android.build.api.variant.ApplicationAndroidComponentsExtension\n'
                      'fun configure(androidComponents: ApplicationAndroidComponentsExtension) {\n'
                      'androidComponents.apply {' + callback + '\n}\n')
    subprocess.run(['java', '-Xmx768m', '-cp', classpath,
                    'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler', '-no-stdlib', '-no-reflect',
                    '-classpath', classpath, '-d', str(work / 'classes'), str(source)], check=True)
    print('PASS: exact optimized variant callback compiles against cached AGP 9.3.2 APIs', flush=True)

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
                    archive.writestr('classes.dex', b'dex\n035\0fixture')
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
        fixture(zipfile.ZIP_STORED)
        report = verifier.verify(apk, work, mapping, reference)
        assert set(report['dexEntries']) == {'classes.dex', 'classes2.dex'}
        compact = work / 'compact.zip'
        recompress(apk, compact)
        assert inventory(apk)[0] == inventory(compact)[0]
        for method, with_dex, message in [(zipfile.ZIP_DEFLATED, True, 'ZIP_STORED'),
                                          (zipfile.ZIP_STORED, False, 'no classes DEX')]:
            fixture(method, with_dex)
            try:
                verifier.verify(apk, work, mapping, reference)
            except RuntimeError as error:
                assert message in str(error), str(error)
            else:
                raise AssertionError('Verifier accepted invalid DEX packaging')
    print('PASS: verifier accepts stored multi-DEX, rejects compressed secondary/missing DEX; '
          'compaction preserves entry bytes and methods', flush=True)

# Inspect existing artifacts only; no APK or private credentials are changed.
for variant in ('debug', 'optimized'):
    apk = ROOT / f'app/build/outputs/apk/{variant}/app-{variant}.apk'
    if not apk.is_file():
        continue
    with zipfile.ZipFile(apk) as archive:
        dex = [e for e in archive.infolist() if verifier.re.fullmatch(r'classes\d*\.dex', e.filename)]
        print(f'Historical {variant}: {apk.stat().st_size} bytes; SHA256 {verifier.sha256(apk)}; '
              f'DEX methods {sorted({e.compress_type for e in dex})}; '
              f'DEX compressed/decoded bytes {sum(e.compress_size for e in dex)}/{sum(e.file_size for e in dex)}', flush=True)
    if variant == 'optimized':
        try:
            verifier.verify(apk, ROOT, ROOT, apk)
        except RuntimeError as error:
            assert 'outside' in str(error), str(error)
            print('PASS: actual 8,882,170-byte fix2 artifact rejected by retained size gate', flush=True)
        else:
            raise AssertionError('Historical undersized APK accepted')
