#!/usr/bin/env python3
"""用缓存 AGP 内置 R8 验证插件清单及四类 JS 桥；不生成 DEX/APK。

仅 23 个缓存 class 作为 program，其余类只作 library。通过本探针不能
证明全应用 R8、资源压缩、Android 运行或设备功能通过。
"""
from pathlib import Path
import hashlib
import json
import os
import re
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / '.codex-work/round17-r8-probe'
OUT.mkdir(parents=True, exist_ok=True)
CACHE = ROOT / '.codex-work/cache/gradle-user'
worker = max((CACHE / '.tmp').glob('gradle-worker-classpath*txt'), key=lambda p: p.stat().st_mtime)
removed = ('material-icons-extended', 'ui-tooling-runtime', '/ui-tooling/',
           'ui-tooling-data', 'ui-tooling-preview')
deps = [p for p in worker.read_text().splitlines()[1].split(':')
        if Path(p).is_file() and p.endswith('.jar')
        and '/runtime_app_classes_jar/' not in p
        and '/transformDebugUnitTestClassesWithAsm/' not in p
        and '/java_res/' not in p and not any(t in p for t in removed)]
app = ROOT / 'app/build/intermediates/runtime_app_classes_jar/debug/bundleDebugClassesToRuntimeJar/classes.jar'
bases = ['com/songguomusic/app/data/plugins/' + name for name in (
    'PluginManifest', 'PluginPermissions', 'PluginSetting', 'PluginNavigation', 'InstalledMusicPlugin')]
bridges = {
    'com/songguomusic/app/data/plugins/MusicPluginRuntime$Bridge': ('config', 'sync', 'post'),
    'com/songguomusic/app/ui/screens/home/DailyCdSceneView$Bridge': ('onReady', 'onPresented', 'onError'),
    'com/songguomusic/app/visual/emily/EmilySceneView$Bridge': (
        'benchmarkSetLayerPolicy', 'benchmarkSetDiagnostics', 'benchmarkRequestSnapshot',
        'benchmarkSnapshot', 'ownsParkedDrawingBuffer', 'onReady', 'onState',
        'onPresentationReady', 'lifecycleState', 'onError', 'drainPcm', 'useTextPcm',
        'pcmWireState', 'monotonicMs', 'mediaReadState', 'visualDiagnostics'),
    'com/songguomusic/app/data/remote/QishuiPassportWebRuntime$bridge$1': ('onResult', 'onError'),
}
selected = []
with zipfile.ZipFile(app) as source, zipfile.ZipFile(OUT / 'input.jar', 'w') as program, \
        zipfile.ZipFile(OUT / 'app-library.jar', 'w') as library:
    for entry in source.infolist():
        if not entry.filename.endswith('.class'):
            continue
        active = any(entry.filename == base + '.class' or entry.filename.startswith(base + '$')
                     for base in [*bases, *bridges])
        (program if active else library).writestr(entry.filename, source.read(entry.filename))
        if active:
            selected.append(entry.filename)
# 模拟四个桥由 WebView 所在可达调用点构造；仅构造函数是探针额外根。
(OUT / 'roots.pro').write_text('\n'.join(
    '-keep,allowoptimization,allowobfuscation class ' + n.replace('/', '.') + ' { <init>(...); }'
    for n in bridges) + '\n')
r8 = next((CACHE / 'caches/modules-2/files-2.1/com.android.tools.build/builder/9.3.2').rglob('*.jar'))
version_output = subprocess.check_output(['java', '-cp', str(r8), 'com.android.tools.r8.R8', '--version'], text=True)
version = next(line for line in version_output.splitlines() if line.startswith('R8 '))
command = ['java', '-Xmx1800m', '-cp', str(r8), 'com.android.tools.r8.R8', '--classfile', '--release',
           '--output', str(OUT / 'shrunk.jar'), '--pg-conf', str(ROOT / 'app/proguard-rules.pro'),
           '--pg-conf', str(OUT / 'roots.pro'), '--pg-map-output', str(OUT / 'mapping.txt'),
           '--lib', '/data/workspace/android-sdk/platforms/android-37.0/android.jar',
           '--lib', str(Path(os.path.realpath('/usr/bin/java')).parents[1]),
           '--lib', str(OUT / 'app-library.jar')]
for dep in deps:
    command += ['--lib', dep]
command += [str(OUT / 'input.jar')]
with (OUT / 'r8.log').open('w') as log:
    subprocess.run(command, cwd=ROOT, stdout=log, stderr=subprocess.STDOUT, check=True)
mapping = dict(re.findall(r'^(\S+) -> (\S+):$', (OUT / 'mapping.txt').read_text(), re.M))
bridge_results = []
for original, methods in bridges.items():
    before_name = original.replace('/', '.')
    after_name = mapping[before_name]
    before = subprocess.check_output(['javap', '-p', '-v', '-classpath', str(OUT / 'input.jar'), before_name], text=True)
    after = subprocess.check_output(['javap', '-p', '-v', '-classpath', str(OUT / 'shrunk.jar'), after_name], text=True)
    for method in methods:
        assert re.search(r'\b' + method + r'\(', before), (before_name, method)
        assert re.search(r'\b' + method + r'\(', after), (after_name, method)
    assert before.count('android.webkit.JavascriptInterface') == after.count('android.webkit.JavascriptInterface')
    bridge_results.append(dict(originalClass=before_name, shrunkClass=after_name,
                               jsMethodsPreserved=list(methods),
                               javascriptInterfaceAnnotationCountPreserved=True))
runtime_cp = ':'.join([str(OUT / 'shrunk.jar'), *deps])
source = ROOT / 'docs/round17/ShrunkPluginProbe.java'
subprocess.run(['javac', '-cp', runtime_cp, '-d', str(OUT), str(source)], check=True)
probe = subprocess.check_output(['java', '-cp', str(OUT) + ':' + runtime_cp, 'ShrunkPluginProbe'], text=True)
report = dict(r8=version, cachedAppClassesSha256=hashlib.file_digest(app.open('rb'), 'sha256').hexdigest(),
              programClassCount=len(selected), selectedClasses=selected,
              bridgeResults=bridge_results, serializedPluginRoundTrip=probe.strip(),
              proguardRulesChanged=False, fullApplicationR8Verified=False,
              resourceShrinkingVerified=False, apkBuilt=False, deviceValidation='未测得',
              limitations='仅缓存的插件模型/四类桥 classfile 独立探针；未重新运行 AGP、KSP 或全应用 R8，不是实际压缩后 APK 功能验收。')
data = json.dumps(report, ensure_ascii=False, indent=2) + '\n'
(OUT / 'result.json').write_text(data)
print(data, end='')
