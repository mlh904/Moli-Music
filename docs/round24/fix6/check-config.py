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
base = subprocess.check_output(['git', 'show', '5ded722:app/build.gradle.kts'], cwd=ROOT, text=True)
block = lambda s: s.split('        create("optimized") {', 1)[1].split('\n        }', 1)[0]
settings = [s.strip() for s in block(config).splitlines() if s.strip() and not s.strip().startswith('//')]
assert settings == ['initWith(getByName("debug"))', 'isDebuggable = false',
                    'isMinifyEnabled = false', 'isShrinkResources = false', 'matchingFallbacks += "debug"']
for variant, next_variant in [('debug', 'release'), ('release', 'create("benchmark")'),
                               ('create("benchmark")', 'create("optimized")')]:
    extract = lambda s: s.split('        ' + variant + ' {', 1)[1].split('        ' + next_variant + ' {', 1)[0]
    assert extract(config) == extract(base)
for profile in ('baseline-prof.txt', 'startup-prof.txt'):
    path = 'app/src/main/profiles/' + profile
    assert (ROOT / path).read_bytes() == subprocess.check_output(['git', 'show', '5ded722:' + path], cwd=ROOT)
assert not (ROOT / 'app/proguard-optimized.pro').exists()
assert 'useLegacyPackaging' not in config
assert 'if (variant == "debug") {\n                        args("--shrink-enabled"' in config
print('PASS: optimized disables minify/resource shrinking; Debug/release/benchmark and HRF unchanged; '
      'no DEX override; optimized compaction requires no R8 mapping.', flush=True)

CACHE = ROOT / '.codex-work/cache/gradle-user'
MODULES = CACHE / 'caches/modules-2/files-2.1'
cp = os.pathsep.join(str(p) for p in sorted(MODULES.rglob('*.jar')) + sorted((CACHE / 'wrapper/dists').rglob('*.jar')))
agp = next((MODULES / 'com.android.tools.build/gradle/9.3.2').glob('*/*.jar'))
def run(args):
    result = subprocess.run(args, capture_output=True, text=True)
    if result.returncode:
        raise RuntimeError(result.stdout + result.stderr)
    return result.stdout

evidence = []
for cls, needles in [
    ('com.android.build.gradle.internal.tasks.CompileArtProfileTask$CreationAction',
     ['getMinifiedEnabled', 'MERGED_ART_PROFILE', 'BINARY_ART_PROFILE', 'BINARY_ART_PROFILE_METADATA']),
    ('com.android.build.gradle.internal.tasks.CompileArtProfileTask$CompileArtProfileWorkAction',
     ['getObfuscationMappingFile', 'getEmpty', 'ArtProfile$default']),
    ('com.android.build.gradle.internal.tasks.DexMergingTask$CreationAction',
     ['getInputProfileForDexStartupOptimization', 'MERGED_STARTUP_PROFILE']),
    ('com.android.build.gradle.internal.tasks.ApplicationTaskManager',
     ['CompileArtProfileTask$CreationAction', 'MergeStartupProfileTask$CreationAction'])]:
    output = run(['javap', '-c', '-p', '-classpath', str(agp), cls])
    assert all(needle in output for needle in needles), cls
    evidence.append(cls + ': ' + ', '.join(needles))
Path(__file__).with_name('agp-evidence.txt').write_text('\n'.join(evidence) + '\n')
print('PASS: cached AGP supports MERGED_ART_PROFILE + empty obfuscation map with minify=false, '
      'binary profile outputs and D8 startup layout input.', flush=True)

with tempfile.TemporaryDirectory(prefix='moli-fix6-') as directory:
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
    # Compile actual production HRF against preserved Debug DEX, with no mapping.
    # Only temporary ZIP fixtures are produced; this does not run assemble.
    java = work / 'GenerateProfileFixture.java'
    java.write_text('''import com.android.tools.profgen.*;
import java.io.*;
public class GenerateProfileFixture {
 public static void main(String[] args) throws Exception {
  var apk = DexDataKt.Apk(new File(args[0]), "");
  var hrf = HumanReadableProfileKt.HumanReadableProfile(new File(args[1]),
    message -> { throw new IllegalArgumentException(message); });
  var profile = ArtProfileKt.ArtProfile(hrf, ObfuscationMap.Companion.getEmpty(), apk);
  try (var baseline = new FileOutputStream(args[2]); var meta = new FileOutputStream(args[3])) {
   profile.save(baseline, ArtProfileSerializer.V0_1_0_P);
   profile.save(meta, ArtProfileSerializer.METADATA_0_0_2);
  }
 }
}''')
    run(['javac', '-proc:none', '-cp', cp, '-d', str(work), str(java)])
    combined = work / 'combined.txt'
    combined.write_text('\n'.join((ROOT / 'app/src/main/profiles' / n).read_text()
                                   for n in ('baseline-prof.txt', 'startup-prof.txt')))
    reference = ROOT / 'app/build/outputs/apk/debug/app-debug.apk'
    run(['java', '-Xmx1536m', '-cp', str(work) + os.pathsep + cp, 'GenerateProfileFixture',
         str(reference), str(combined), str(work / 'baseline.prof'), str(work / 'baseline.profm')])
    fixture = work / 'fixture.zip'
    def write_fixture(corrupt=False):
        with zipfile.ZipFile(reference) as old, zipfile.ZipFile(fixture, 'w') as out:
            for info in old.infolist():
                if info.filename.endswith('.dex'):
                    data = bytearray(old.read(info))
                    if corrupt:
                        data[8] ^= 1  # DEX checksum, detectable against unchanged profile
                    out.writestr(info.filename, data, compress_type=zipfile.ZIP_DEFLATED)
            for name in ('baseline.prof', 'baseline.profm'):
                out.writestr('assets/dexopt/' + name, (work / name).read_bytes())
    write_fixture()
    print(check_profiles(fixture, ROOT), flush=True)
    write_fixture(corrupt=True)
    try:
        check_profiles(fixture, ROOT)
    except RuntimeError as error:
        assert 'checksum mismatch' in str(error), str(error)
    else:
        raise AssertionError('Profile with mismatched DEX accepted')
    print('PASS: real profgen verification rejects Profile/DEX checksum mismatch.', flush=True)
    combined.write_text('Lcom/songguomusic/app/MainActivity;\n')
    run(['java', '-Xmx1536m', '-cp', str(work) + os.pathsep + cp, 'GenerateProfileFixture',
         str(reference), str(combined), str(work / 'baseline.prof'), str(work / 'baseline.profm')])
    write_fixture()
    try:
        check_profiles(fixture, ROOT)
    except RuntimeError as error:
        assert 'Source rule/flags missing' in str(error), str(error)
    else:
        raise AssertionError('Incomplete compiled profile accepted')
    print('PASS: real profgen verification rejects valid binary Profile missing production rules.', flush=True)
