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
base = subprocess.check_output(['git', 'show', 'HEAD:app/build.gradle.kts'], cwd=ROOT, text=True)
block = lambda s: s.split('        create("optimized") {', 1)[1].split('\n        }', 1)[0]
settings = [s.strip() for s in block(config).splitlines() if s.strip() and not s.strip().startswith('//')]
assert settings == ['initWith(getByName("debug"))', 'isDebuggable = false',
                    'isMinifyEnabled = true', 'proguardFile("proguard-optimized.pro")',
                    'isShrinkResources = false', 'matchingFallbacks += "debug"']
for variant, next_variant in [('debug', 'release'), ('release', 'create("benchmark")'),
                               ('create("benchmark")', 'create("optimized")')]:
    extract = lambda s: s.split('        ' + variant + ' {', 1)[1].split('        ' + next_variant + ' {', 1)[0]
    assert extract(config) == extract(base)
for path in ('app/src/main/profiles/baseline-prof.txt', 'app/src/main/profiles/startup-prof.txt',
             'app/proguard-rules.pro'):
    assert (ROOT / path).read_bytes() == subprocess.check_output(['git', 'show', 'HEAD:' + path], cwd=ROOT)
assert [x for x in (ROOT / 'app/proguard-optimized.pro').read_text().splitlines()
        if x and not x.startswith('#')] == ['-dontoptimize']
assert 'selector().withBuildType("optimized")' in config
assert config.count('useLegacyPackaging') == 1
assert 'variant.packaging.dex.useLegacyPackaging.set(false)' in config
assert 'if (variant == "debug")' not in config
print('PASS: minify=true, -dontoptimize, resource shrink=false, optimized-only stored DEX; '
      'Debug/release/benchmark/shared rules/HRF unchanged; compaction requires R8 mapping.', flush=True)

CACHE = ROOT / '.codex-work/cache/gradle-user'
MODULES = CACHE / 'caches/modules-2/files-2.1'
cp = os.pathsep.join(str(p) for p in sorted(MODULES.rglob('*.jar')) + sorted((CACHE / 'wrapper/dists').rglob('*.jar')))
agp = next((MODULES / 'com.android.tools.build/gradle/9.3.2').glob('*/*.jar'))
def run(args):
    result = subprocess.run(args, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
    if result.returncode:
        raise RuntimeError(result.stdout)
    return result.stdout

builder = next(MODULES.glob('com.android.tools.build/builder/9.3.2/*/*.jar'))
with tempfile.TemporaryDirectory(prefix='moli-fix7-') as directory:
    work = Path(directory)
    kotlin = work / 'OptimizedConfig.kt'
    kotlin.write_text('import com.android.build.api.dsl.ApplicationBuildType\n'
                      'import org.gradle.api.NamedDomainObjectContainer\n'
                      'fun configure(buildTypes: NamedDomainObjectContainer<ApplicationBuildType>) {\n'
                      'buildTypes.apply { create("optimized").apply {' + block(config) + '\n} }\n}\n')
    run(['java', '-Xmx768m', '-cp', cp, 'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler',
         '-no-stdlib', '-no-reflect', '-jvm-target', '17', '-classpath', cp,
         '-d', str(work / 'kotlin'), str(kotlin)])
    print('PASS: exact optimized build type compiles against cached AGP 9.3.2 DSL.', flush=True)
    callback = config.split('androidComponents {', 1)[1].split('// Fast DEFLATE', 1)[0].rstrip()
    kotlin.write_text('import com.android.build.api.variant.ApplicationAndroidComponentsExtension\n'
                      'fun configure(androidComponents: ApplicationAndroidComponentsExtension) {\n'
                      'androidComponents.apply {' + callback + '\n}\n')
    run(['java', '-Xmx768m', '-cp', cp, 'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler',
         '-no-stdlib', '-no-reflect', '-jvm-target', '17', '-classpath', cp,
         '-d', str(work / 'variant'), str(kotlin)])
    java = work / 'DexPolicyProbe.java'
    java.write_text('''import com.android.builder.packaging.*;
public class DexPolicyProbe {
 public static void main(String[] args) {
  if (PackagingUtils.getDexPackagingMode(null, false) != DexPackagingMode.UNCOMPRESSED ||
      PackagingUtils.getDexPackagingMode(null, true) != DexPackagingMode.COMPRESSED)
   throw new AssertionError("AGP packaging semantics changed");
  System.out.println("PASS: actual AGP 9.3.2: legacy=false -> stored; true -> compressed; exact variant callback compiles.");
 }
}''')
    run(['javac', '-proc:none', '-cp', cp, '-d', str(work), str(java)])
    print(run(['java', '-cp', str(work) + os.pathsep + cp, 'DexPolicyProbe']).strip(), flush=True)

    # Actual R8 DEX fixture with renamed startup classes/methods, not a delivery APK.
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
         '--pg-conf', str(ROOT / 'app/proguard-optimized.pro'), '--pg-map-output', str(mapping),
         '--output', str(dexzip), str(jar)])
    assert '-dontoptimize' in effective.read_text()
    assert 'com.songguomusic.app.Unused ->' not in mapping.read_text()
    assert 'com.songguomusic.app.MainActivity -> com.songguomusic.app.MainActivity:' not in mapping.read_text()
    print('PASS: real R8 accepts production -dontoptimize, still shrinks and obfuscates startup DEX fixture.', flush=True)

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
                    out.writestr(info.filename, data, compress_type=zipfile.ZIP_STORED)
            for name in ('baseline.prof', 'baseline.profm'):
                out.writestr('assets/dexopt/' + name, (work / name).read_bytes())
    write_fixture()
    print(check_profiles(fixture, ROOT, mapping=mapping), flush=True)
    def rejected(action, expected):
        try: action()
        except RuntimeError as error:
            assert expected in str(error), str(error)
        else: raise AssertionError('Invalid profile accepted')
    rejected(lambda: check_profiles(fixture, ROOT), 'HRF matches no DEX rules')
    print('PASS: renamed DEX rejects empty/wrong mapping.', flush=True)
    write_fixture(corrupt=True)
    rejected(lambda: check_profiles(fixture, ROOT, mapping=mapping), 'checksum mismatch')
    print('PASS: real profgen rejects Profile/DEX checksum mismatch.', flush=True)
    combined.write_text('Lcom/songguomusic/app/MainActivity;\n')
    generate()
    write_fixture()
    rejected(lambda: check_profiles(fixture, ROOT, mapping=mapping), 'Source rule/flags missing')
    print('PASS: real profgen rejects valid binary Profile missing production rules/flags.', flush=True)
