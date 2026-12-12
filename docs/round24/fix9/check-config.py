#!/usr/bin/env python3
"""Offline DSL, AGP wiring and real profgen tests; fixture ZIPs are not APK builds."""
from pathlib import Path
import os
import runpy
import subprocess
import sys
import tempfile
import zipfile

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / 'tools'))
from check_optimized_profiles import check_profiles

runpy.run_path(str(Path(__file__).with_name('check-verifier.py')))
config = (ROOT / 'app/build.gradle.kts').read_text()
base = subprocess.check_output(['git', 'show', '6e8c804:app/build.gradle.kts'], cwd=ROOT, text=True)
block = lambda s: s.split('        create("optimized") {', 1)[1].split('\n        }', 1)[0]
settings = [s.strip() for s in block(config).splitlines() if s.strip() and not s.strip().startswith('//')]
assert settings == ['initWith(getByName("release"))', 'isDebuggable = false',
                    'signingConfig = signingConfigs.getByName("debug")', 'matchingFallbacks += "release"']
for variant, next_variant in [('debug', 'release'), ('release', 'create("benchmark")'),
                               ('create("benchmark")', 'create("optimized")')]:
    extract = lambda s: s.split('        ' + variant + ' {', 1)[1].split('        ' + next_variant + ' {', 1)[0]
    assert extract(config) == extract(base)
for path in ('app/src/main/profiles/baseline-prof.txt', 'app/src/main/profiles/startup-prof.txt',
             'app/proguard-rules.pro'):
    assert (ROOT / path).read_bytes() == subprocess.check_output(['git', 'show', '6e8c804:' + path], cwd=ROOT)
assert not (ROOT / 'app/proguard-optimized.pro').exists()
assert 'useLegacyPackaging' not in config and 'useEmbeddedDex' not in config
assert 'packageOptimized' not in config
assert 'mapOf("debug" to "packageDebug")' in config
# Every runtime source, resource, dependency catalog and shared rule is unchanged.
paths = subprocess.check_output(['git', 'ls-tree', '-r', '--name-only', '6e8c804',
                                 'app/src', 'gradle', 'app/proguard-rules.pro'], cwd=ROOT, text=True).splitlines()
for path in paths:
    assert (ROOT / path).read_bytes() == subprocess.check_output(['git', 'show', '6e8c804:' + path], cwd=ROOT), path
assert config.split('dependencies {', 1)[1] == base.split('dependencies {', 1)[1]
print('PASS: release inheritance, Debug signer only, no optimized R8/DEX/ZIP overrides; '
      'Debug/release/benchmark, runtime/UI/Navidrome, dependencies, shared rules and HRF unchanged.', flush=True)

CACHE = ROOT / '.codex-work/cache/gradle-user'
MODULES = CACHE / 'caches/modules-2/files-2.1'
cp = os.pathsep.join(str(p) for p in sorted(MODULES.rglob('*.jar')) + sorted((CACHE / 'wrapper/dists').rglob('*.jar')))
def run(args):
    result = subprocess.run(args, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
    if result.returncode:
        raise RuntimeError(result.stdout)
    return result.stdout

builder = next(MODULES.glob('com.android.tools.build/builder/9.3.2/*/*.jar'))
with tempfile.TemporaryDirectory(prefix='moli-fix9-') as directory:
    work = Path(directory)
    kotlin = work / 'OptimizedConfig.kt'
    kotlin.write_text('import com.android.build.api.dsl.ApplicationExtension\n'
                      'fun configure(android: ApplicationExtension) { with(android) {\n'
                      'buildTypes.apply { create("optimized").apply {' + block(config) + '\n} }\n} }\n')
    run(['java', '-Xmx768m', '-cp', cp, 'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler',
         '-no-stdlib', '-no-reflect', '-jvm-target', '17', '-classpath', cp,
         '-d', str(work / 'kotlin'), str(kotlin)])
    print('PASS: exact optimized build type compiles against cached AGP 9.3.2 DSL.', flush=True)
    # Actual release-mode R8 fixture; startup entry points remain reachable, other code may shrink.
    sources = {
        'Bundle.java': 'package android.os; public class Bundle {}',
        'MainActivity.java': 'package com.songguomusic.app; public class MainActivity { public void onCreate(android.os.Bundle b) { System.out.println("activity"); } }',
        'SongguoMusicApp.java': 'package com.songguomusic.app; public class SongguoMusicApp { public void onCreate() { System.out.println("application"); } }',
        'Unused.java': 'package com.songguomusic.app; public class Unused {}',
    }
    for name, content in sources.items(): (work / name).write_text(content)
    run(['javac', '--release', '17', '-d', str(work / 'input')]
        + [str(work / name) for name in sources])
    jar = work / 'input.jar'
    with zipfile.ZipFile(jar, 'w') as archive:
        for path in (work / 'input').rglob('*.class'):
            archive.write(path, path.relative_to(work / 'input'))
    mapping = work / 'mapping.txt'
    effective = work / 'effective.pro'
    fixture_rules = work / 'fixture.pro'
    fixture_rules.write_text('-keep,allowobfuscation class com.songguomusic.app.MainActivity { public void onCreate(android.os.Bundle); }\n'
                             '-keep,allowobfuscation class com.songguomusic.app.SongguoMusicApp { public void onCreate(); }\n'
                             f'-printconfiguration {effective}\n')
    java_home = Path(run(['java', '-XshowSettings:properties', '-version']).split('java.home = ', 1)[1].splitlines()[0].strip())
    dexzip = work / 'dex.zip'
    run(['java', '-Xmx768m', '-cp', str(builder), 'com.android.tools.r8.R8', '--release',
         '--min-api', '26', '--lib', str(java_home), '--pg-conf', str(fixture_rules),
         '--pg-map-output', str(mapping),
         '--output', str(dexzip), str(jar)])
    for directive in ('-dontshrink', '-dontobfuscate', '-dontoptimize'):
        assert directive not in effective.read_text()
    assert 'com.songguomusic.app.Unused ->' not in mapping.read_text()
    assert 'com.songguomusic.app.MainActivity -> com.songguomusic.app.MainActivity:' not in mapping.read_text()
    print('PASS: real release-mode R8 shrinks unused class and obfuscates startup fixture; optimization enabled.', flush=True)

    java = work / 'GenerateProfileFixture.java'
    java.write_text('''import com.android.tools.profgen.*;
import java.io.*;
public class GenerateProfileFixture {
 public static void main(String[] args) throws Exception {
  var apk = DexDataKt.Apk(new File(args[0]), "");
  var hrf = HumanReadableProfileKt.HumanReadableProfile(new File(args[1]),
    message -> { throw new IllegalArgumentException(message); });
  var map = ObfuscationMapKt.ObfuscationMap(new File(args[2]));
  var profile = ArtProfileKt.ArtProfile(hrf, map, apk);
  try (var baseline = new FileOutputStream(args[3]); var meta = new FileOutputStream(args[4])) {
   profile.save(baseline, ArtProfileSerializer.V0_1_0_P);
   profile.save(meta, ArtProfileSerializer.METADATA_0_0_2);
  }
 }
}''')
    run(['javac', '-proc:none', '-cp', cp, '-d', str(work), str(java)])
    combined = work / 'combined.txt'
    combined.write_text('\n'.join((ROOT / 'app/src/main/profiles' / n).read_text()
                                   for n in ('baseline-prof.txt', 'startup-prof.txt')))
    def generate():
        run(['java', '-Xmx768m', '-cp', str(work) + os.pathsep + cp, 'GenerateProfileFixture',
             str(dexzip), str(combined), str(mapping), str(work / 'baseline.prof'), str(work / 'baseline.profm')])
    generate()
    fixture = work / 'fixture.zip'
    def write_fixture(corrupt=False):
        with zipfile.ZipFile(dexzip) as old, zipfile.ZipFile(fixture, 'w') as out:
            for info in old.infolist():
                if info.filename.endswith('.dex'):
                    data = bytearray(old.read(info))
                    if corrupt: data[8] ^= 1
                    out.writestr(info.filename, data, compress_type=zipfile.ZIP_DEFLATED)
            for name in ('baseline.prof', 'baseline.profm'):
                out.writestr('assets/dexopt/' + name, (work / name).read_bytes())
    write_fixture()
    # Exercise the production mapping.prt -> profgen conversion against an obfuscated DEX.
    from verify_optimized_apk import profile_mapping
    with zipfile.ZipFile(work / 'mapping.prt', 'w') as out:
        out.writestr('METADATA', b'fixture metadata')
        out.writestr('partition', mapping.read_bytes())
    mapping.unlink()
    def check():
        with profile_mapping(work) as text_mapping:
            return check_profiles(fixture, ROOT, mapping=text_mapping)
    print(check(), flush=True)
    def rejected(action, expected):
        try: action()
        except RuntimeError as error:
            assert expected in str(error), str(error)
        else: raise AssertionError('Invalid profile accepted')
    write_fixture(corrupt=True)
    rejected(check, 'checksum mismatch')
    print('PASS: real profgen rejects Profile/DEX checksum mismatch.', flush=True)
    with zipfile.ZipFile(work / 'mapping.prt') as archive:
        mapping.write_bytes(archive.read('partition'))
    combined.write_text('Lcom/songguomusic/app/MainActivity;\n')
    generate()
    write_fixture()
    rejected(check, 'Source rule/flags missing')
    print('PASS: real profgen rejects valid binary Profile missing production rules/flags.', flush=True)
