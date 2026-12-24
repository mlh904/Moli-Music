#!/usr/bin/env python3
"""Compile current main/test Kotlin against the resolved offline cache and run JVM tests.

This bypasses Gradle orchestration only, not compilation: all current main and
test Kotlin is compiled with K2JVMCompiler; old app Kotlin classes are never on
the compile/run classpath. R.java is generated from the real resources with
aapt2; Room/KSP generated Kotlin is not rerun (no DAO changed in this round).
It does not build, sign or install an APK. Results go to
.codex-work/upstream1-validation/{compile.log,tests.log,junit.json}.
"""
from pathlib import Path
import json
import os
import shutil
import subprocess
import sys

root = Path(__file__).resolve().parents[2]
cache = root / '.codex-work/cache/gradle-user'
modules = cache / 'caches/modules-2/files-2.1'
validation = root / '.codex-work/upstream1-validation'
check = root / '.codex-work/upstream1-check'
gen = check / 'gen'
for d in (validation, check, gen):
    d.mkdir(parents=True, exist_ok=True)

platform = '/data/workspace/android-sdk/platforms/android-37.0/android.jar'
aapt2 = '/data/workspace/android-sdk/build-tools/36.0.0/aapt2'
javac = shutil.which('javac')
java = shutil.which('java')

# 1. R.java + BuildConfig.java, generated from the actual manifest/resources.
r_java = gen / 'src/com/songguomusic/app/R.java'
if not (gen / 'classes/com/songguomusic/app/R.class').exists():
    (gen / 'java').mkdir(exist_ok=True)
    subprocess.run([aapt2, 'compile', '--dir', str(root / 'app/src/main/res'), '-o', str(gen / 'res.zip')],
                   check=True, cwd=root)
    manifest = (root / 'app/src/main/AndroidManifest.xml').read_text(encoding='utf-8')
    (gen / 'AndroidManifest.xml').write_text(
        manifest.replace('<manifest ', '<manifest package="com.songguomusic.app" ', 1), encoding='utf-8')
    subprocess.run([aapt2, 'link', '-o', str(gen / 'res.apk'), '--java', str(gen / 'java'),
                    '-I', platform, '--manifest', str(gen / 'AndroidManifest.xml'),
                    '--min-sdk-version', '26', '--target-sdk-version', '34', '--auto-add-overlay',
                    str(gen / 'res.zip')], check=True, cwd=root)
    built = next((gen / 'java').rglob('R.java'))
    r_java.parent.mkdir(parents=True, exist_ok=True)
    r_java.write_text(built.read_text(encoding='utf-8'), encoding='utf-8')
    bc = r_java.parent / 'BuildConfig.java'
    bc.write_text('''package com.songguomusic.app;

public final class BuildConfig {
  public static final boolean DEBUG = true;
  public static final String APPLICATION_ID = "com.songguomusic.app";
  public static final String BUILD_TYPE = "debug";
  public static final String FLAVOR = "";
  public static final int VERSION_CODE = 34;
  public static final String VERSION_NAME = "1.2.5";
  public static final boolean SONG_RENDER_OBSERVATION = false;
  public static final String SPOTIFY_CLIENT_ID = "";
}
''', encoding='utf-8')
    (gen / 'classes').mkdir(exist_ok=True)
    subprocess.run([javac, '-proc:none', '-cp', platform, '-d', str(gen / 'classes'),
                    str(r_java), str(bc)], check=True)

# 1b. The three Java sources in main (glass shape helpers) are part of the app.
java_sources = sorted((root / 'app/src/main/java').rglob('*.java'))
if java_sources:
    subprocess.run([javac, '-proc:none', '-cp', platform, '-d', str(gen / 'classes'),
                    *[str(p) for p in java_sources]], check=True)

# 2. Resolved dependency classpath, never the old app classes or removed libs.
worker = max((cache / '.tmp').glob('gradle-worker-classpath*txt'), key=lambda p: p.stat().st_mtime)
entries = worker.read_text().splitlines()[1].split(':')
excluded = ('/runtime_app_classes_jar/', '/transformOptimizedUnitTestClassesWithAsm/', '/java_res/',
            '/optimizedUnitTestClassesAsm/', 'material-icons-extended', 'ui-tooling-runtime',
            '/ui-tooling/', 'ui-tooling-data', 'ui-tooling-preview')
deps = [p for p in entries if Path(p).exists() and 'files-2.1' in p and not any(t in p for t in excluded)]
extracted = sorted(str(p) for p in (root / '.codex-work/upstream1-deps').glob('*.jar'))
compiler = next(modules.glob('org.jetbrains.kotlin/kotlin-compiler-embeddable/2.4.10/*/*.jar'))
compose = next(modules.glob('org.jetbrains.kotlin/kotlin-compose-compiler-plugin-embeddable/2.4.10/*/*.jar'))
serialization = next(modules.glob('org.jetbrains.kotlin/kotlin-serialization-compiler-plugin-embeddable/2.4.10/*/*.jar'))
compiler_cp = [str(compiler), *[str(p) for p in modules.rglob('*.jar') if p != compiler]]

# 3. Compile every current main + JVM test Kotlin source.
main_sources = sorted((root / 'app/src/main/java').rglob('*.kt'))
test_sources = sorted((root / 'app/src/test/java').rglob('*.kt'))
args_file = check / 'kotlin-sources.args'
args_file.write_text('\n'.join(map(str, main_sources + test_sources)) + '\n')
out = check / 'classes'
if out.exists():
    shutil.rmtree(out)
out.mkdir(parents=True)
compile_cp = [str(out), str(gen / 'classes'), platform, *deps, *extracted]
compile_cmd = ['java', '-Xmx2600m', '-cp', ':'.join(compiler_cp),
               'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler', '-no-stdlib', '-no-reflect',
               '-jvm-target', '17', '-Xplugin=' + str(compose), '-Xplugin=' + str(serialization),
               '-Xno-param-assertions', '-Xno-call-assertions', '-Xno-receiver-assertions',
               '-P', 'plugin:androidx.compose.compiler.plugins.kotlin:stabilityConfigurationPath='
               + str(root / 'app/compose_compiler_config.conf'),
               '-classpath', ':'.join(compile_cp), '-d', str(out), '@' + str(args_file)]
result = subprocess.run(compile_cmd, cwd=root, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
(check / 'compile.log').write_text(result.stdout)
errors = [line for line in result.stdout.splitlines() if ': error:' in line]
compilation = {
    'mainKotlinSources': len(main_sources),
    'jvmTestKotlinSources': len(test_sources),
    'testClasses': len(test_sources),
    'compiler': 'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler (Kotlin 2.4.10)+compose+serialization',
    'exitCode': result.returncode,
    'errors': len(errors),
    'oldAppKotlinClassesUsed': False,
    'roomKspRerun': False,
    'note': 'Offline compiler/JUnit only; not AGP/KSP/assemble and not an APK.',
}
(check / 'compilation.json').write_text(json.dumps(compilation, indent=2) + '\n')
print('compiled', len(main_sources), 'main +', len(test_sources), 'test files; exit', result.returncode, 'errors', len(errors))
if result.returncode != 0:
    print('\n'.join(errors[:40]))
    sys.exit(1)

# 4. Mockable android.jar for JVM-side android.* stubs (generated once).
mockable = validation / 'mockable-android.jar'
if not mockable.exists():
    cp_all = ':'.join(str(p) for p in modules.rglob('*.jar'))
    subprocess.run([javac, '-proc:none', '-cp', cp_all, '-d', str(validation),
                    str(Path(__file__).with_name('MakeMockable.java'))], check=True)
    subprocess.run([java, '-cp', cp_all + ':' + str(validation), 'MakeMockable',
                    platform, str(mockable), 'false'], check=True)

# 5. Compile and run the JUnit runner over every test class.
orgjson = str(next((modules / 'org.json/json').rglob('*.jar')))
run_cp = [str(out), str(gen / 'classes'), str(root / 'app/src/test/resources'), orgjson,
          str(mockable), *deps, *extracted]
subprocess.run([javac, '-cp', ':'.join(run_cp), '-d', str(check),
                str(Path(__file__).with_name('Round1JUnitRunner.java'))], check=True)
targets = [str(p.relative_to(root / 'app/src/test/java')).removesuffix('.kt').replace('/', '.')
           for p in test_sources]
result = subprocess.run(['java', '-Djava.awt.headless=true',
                         '-cp', ':'.join([str(check), *run_cp]),
                         'Round1JUnitRunner', *targets],
                        cwd=root, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
(validation / 'tests.log').write_text(result.stdout)
print('\n'.join(result.stdout.splitlines()[-25:]))
sys.exit(result.returncode)
