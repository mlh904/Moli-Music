#!/usr/bin/env python3
"""Offline AGP DSL + actual cached R8 checks; fixtures are not delivery APKs."""
from pathlib import Path
import os
import runpy
import subprocess
import sys
import tempfile
import zipfile

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[3]
CACHE = ROOT / '.codex-work/cache/gradle-user'
MODULES = CACHE / 'caches/modules-2/files-2.1'
runpy.run_path(str(ROOT / 'docs/round24/fix4/check-fix.py'))

config = (ROOT / 'app/build.gradle.kts').read_text()
base = subprocess.check_output(['git', 'show', 'd8d3851:app/build.gradle.kts'], cwd=ROOT, text=True)
def settings(source):
    return [line.strip() for line in source.splitlines()
            if line.strip() and not line.strip().startswith('//')
            and line.strip() != 'proguardFile("proguard-optimized.pro")']
assert settings(config) == settings(base)
assert (ROOT / 'app/proguard-rules.pro').read_bytes() == subprocess.check_output(
    ['git', 'show', 'd8d3851:app/proguard-rules.pro'], cwd=ROOT)
rules = ROOT / 'app/proguard-optimized.pro'
assert [line for line in rules.read_text().splitlines()
        if line.strip() and not line.startswith('#')] == ['-dontoptimize']

jars = sorted(MODULES.rglob('*.jar')) + sorted((CACHE / 'wrapper/dists').rglob('*.jar'))
cp = os.pathsep.join(map(str, jars))
builder = next(MODULES.glob('com.android.tools.build/builder/9.3.2/*/*.jar'))
def run(args):
    result = subprocess.run(args, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
    if result.returncode:
        print(result.stdout)
        raise SystemExit(result.returncode)
    return result.stdout

with tempfile.TemporaryDirectory(prefix='moli-fix5-') as directory:
    work = Path(directory)
    block = config.split('        create("optimized") {', 1)[1].split('\n        }', 1)[0]
    kotlin = work / 'OptimizedConfig.kt'
    kotlin.write_text('import com.android.build.api.dsl.ApplicationBuildType\n'
                      'import org.gradle.api.NamedDomainObjectContainer\n'
                      'fun configure(buildTypes: NamedDomainObjectContainer<ApplicationBuildType>) {\n'
                      'buildTypes.apply { create("optimized").apply {' + block + '\n} }\n}\n')
    run(['java', '-Xmx768m', '-cp', cp, 'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler',
         '-no-stdlib', '-no-reflect', '-jvm-target', '17', '-classpath', cp,
         '-d', str(work / 'kotlin'), str(kotlin)])
    print('PASS: exact optimized build type compiles against cached AGP 9.3.2 DSL.', flush=True)

    source = work / 'Probe.java'
    source.write_text('''public class Probe {
      public static void main(String[] args) { System.out.println(Helper.value()); }
    }
    class Helper { static int value() { return 42; } }
    class Unused { static int value() { return -1; } }
    ''')
    classes = work / 'input'
    run(['javac', '--release', '17', '-d', str(classes), str(source)])
    jar = work / 'input.jar'
    with zipfile.ZipFile(jar, 'w') as archive:
        for path in classes.glob('*.class'):
            archive.write(path, path.name)
    effective = work / 'configuration.txt'
    mapping = work / 'mapping.txt'
    fixture_rules = work / 'fixture.pro'
    fixture_rules.write_text('-keep public class Probe { public static void main(java.lang.String[]); }\n'
                             f'-printconfiguration {effective}\n')
    output = work / 'output.jar'
    java_home = Path(run(['java', '-XshowSettings:properties', '-version']).split('java.home = ', 1)[1].splitlines()[0].strip())
    run(['java', '-cp', str(builder), 'com.android.tools.r8.R8', '--release', '--classfile',
         '--lib', str(java_home), '--pg-conf', str(fixture_rules), '--pg-conf', str(rules),
         '--pg-map-output', str(mapping), '--output', str(output), str(jar)])
    effective_rules = effective.read_text().splitlines()
    assert '-dontoptimize' in effective_rules
    assert '-dontshrink' not in effective_rules and '-dontobfuscate' not in effective_rules
    lines = mapping.read_text().splitlines()
    renamed_helper = next(line.split(' -> ', 1)[1][:-1] for line in lines if line.startswith('Helper -> '))
    assert renamed_helper != 'Helper'
    assert not any(line.startswith('Unused -> ') for line in lines)
    with zipfile.ZipFile(output) as archive:
        assert 'Unused.class' not in archive.namelist()
        assert renamed_helper.replace('.', '/') + '.class' in archive.namelist()
    assert run(['java', '-cp', str(output), 'Probe']).strip() == '42'
    print('PASS: cached R8 accepts production -dontoptimize; shrinking/obfuscation remain active; fixture runs.', flush=True)
