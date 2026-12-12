#!/usr/bin/env python3
"""Compile current main/test Kotlin against resolved cache. Never assembles APKs.

This bypasses Gradle orchestration only, not compilation: all current main Kotlin
is compiled, with no old app Kotlin classes on the compile/run classpath. Cached
generated Java, R and Room generated sources are used; KSP/AGP are not rerun.
"""
from pathlib import Path
import hashlib
import json
import os
import shutil
import subprocess
import sys
import zipfile

root = Path(__file__).resolve().parents[2]
evidence = root / '.codex-work/round25-validation'
evidence.mkdir(parents=True, exist_ok=True)
output = root / '.codex-work/round25-check'
output.mkdir(exist_ok=True)
cache = root / '.codex-work/cache/gradle-user'
modules = cache / 'caches/modules-2/files-2.1'
worker = max((cache / '.tmp').glob('gradle-worker-classpath*txt'), key=lambda p: p.stat().st_mtime)
runtime = [p for p in worker.read_text().splitlines()[1].split(':') if Path(p).exists()]
deps = [p for p in runtime if '/runtime_app_classes_jar/' not in p and
        '/transformDebugUnitTestClassesWithAsm/' not in p and '/java_res/' not in p]
# Reuse resolved dependencies, but never let removed production artifacts mask
# missing imports. Both runtime jars and AAR classes.jar paths are filtered.
removed_artifacts = ('material-icons-extended', 'ui-tooling-runtime',
                     '/ui-tooling/', 'ui-tooling-data', 'ui-tooling-preview')
excluded_deps = [p for p in deps if any(token in p for token in removed_artifacts)]
deps = [p for p in deps if p not in excluded_deps]
compiler = next(modules.glob('org.jetbrains.kotlin/kotlin-compiler-embeddable/2.4.10/*/*.jar'))
compose = next(modules.glob('org.jetbrains.kotlin/kotlin-compose-compiler-plugin-embeddable/2.4.10/*/*.jar'))
serialization = next(modules.glob('org.jetbrains.kotlin/kotlin-serialization-compiler-plugin-embeddable/2.4.10/*/*.jar'))
compiler_cp = [str(compiler), *[str(p) for p in modules.rglob('*.jar') if p != compiler]]
platform = '/data/workspace/android-sdk/platforms/android-37.0/android.jar'
javac = root / 'app/build/intermediates/javac/debug/compileDebugJavaWithJavac/classes'
main = sorted((root / 'app/src/main/java').rglob('*.kt'))
generated = sorted((root / 'app/build/generated/ksp/debug/kotlin').rglob('*.kt'))
tests = sorted((root / 'app/src/test/java').rglob('*.kt'))
android = sorted((root / 'app/src/androidTest/java').rglob('*.kt'))
sources = main + generated + tests
for folder in ('classes', 'android-classes'):
    target = output / folder
    if target.exists(): shutil.rmtree(target)
    target.mkdir()
print('Fresh compilation output:', output, flush=True)
cp = [str(output / 'classes'), str(javac), platform, *deps]
base = ['java', '-Xmx2300m', '-cp', ':'.join(compiler_cp),
        'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler', '-no-stdlib', '-no-reflect',
        '-jvm-target', '17', '-Xplugin=' + str(compose), '-Xplugin=' + str(serialization),
        '-Xno-param-assertions', '-Xno-call-assertions', '-Xno-receiver-assertions',
        '-P', 'plugin:androidx.compose.compiler.plugins.kotlin:stabilityConfigurationPath='
        + str(root / 'app/compose_compiler_config.conf')]
manifest = {
    'mainSources': len(main), 'cachedGeneratedRoomKotlinSources': len(generated),
    'jvmTestSources': len(tests), 'androidTestSources': len(android),
    'oldAppKotlinClassesUsed': False,
    'removedDependencyClasspathEntriesExcluded': excluded_deps,
    'sourceSha256': {str(p.relative_to(root)): hashlib.sha256(p.read_bytes()).hexdigest()
                     for p in sources + android},
    'limitations': 'Not Gradle/AGP/KSP build. Uses cached generated Java/R/Room code and resolved dependencies. No APK. Android tests compiled only.',
}
(evidence / 'compilation.json').write_text(json.dumps(manifest, indent=2) + '\n')
args = output / 'kotlin-sources.args'
args.write_text('\n'.join(str(p) for p in sources) + '\n')
def run(command, filename):
    with (evidence / filename).open('w') as log:
        result = subprocess.run(command, cwd=root, stdout=log, stderr=subprocess.STDOUT)
    print(filename, 'exit', result.returncode, flush=True)
    if result.returncode:
        print((evidence / filename).read_text()[-20000:], flush=True)
    return result.returncode

def record():
    (evidence / 'compilation.json').write_text(json.dumps(manifest, indent=2) + '\n')

code = run([*base, '-classpath', ':'.join(cp), '-d', str(output / 'classes'), '@' + str(args)], 'compile.log')
manifest['mainAndJvmCompileExitCode'] = code
record()
if code: sys.exit(code)
extra = []
for group in ('androidx.test', 'androidx.test.ext', 'androidx.test.services', 'io.coil-kt'):
    for aar in modules.glob(group + '/**/*.aar'):
        with zipfile.ZipFile(aar) as archive:
            if 'classes.jar' in archive.namelist():
                target = output / (aar.stem + '-' + aar.parent.name + '.jar')
                target.write_bytes(archive.read('classes.jar'))
                extra.append(str(target))
android_code = run([*base, '-Xfriend-paths=' + str(output / 'classes'),
                    '-classpath', ':'.join([*cp, *extra]), '-d', str(output / 'android-classes'),
                    *map(str, android)], 'android-compile.log')
manifest['androidTestCompileExitCode'] = android_code
record()
if android_code: sys.exit(android_code)
run_cp = [str(output / 'classes'), str(javac), str(root / 'app/src/test/resources'), *deps]
targets = [str(p.relative_to(root / 'app/src/test/java')).removesuffix('.kt').replace('/', '.') for p in tests]
if os.environ.get('MOLI_TEST_CLASS'):
    targets = [os.environ['MOLI_TEST_CLASS']]
runner = evidence / 'Round25JUnitRunner.java'
if not runner.exists():
    shutil.copyfile(root / 'docs/round25/Round25JUnitRunner.java', runner)
subprocess.run(['javac', '-cp', ':'.join(run_cp), '-d', str(output), str(runner)], check=True)
code = run(['java', '-Djava.awt.headless=true', '-cp', ':'.join([str(output), *run_cp]),
            'Round25JUnitRunner', *targets], 'tests.log')
print((evidence / 'tests.log').read_text()[-7000:], flush=True)
manifest['junitExitCode'] = code
changed = [name for name, digest in manifest['sourceSha256'].items()
           if hashlib.sha256((root / name).read_bytes()).hexdigest() != digest]
manifest['sourcesChangedDuringValidation'] = changed
record()
if changed:
    print('Validation source snapshot changed:', changed, flush=True)
    sys.exit(1)
sys.exit(code)
