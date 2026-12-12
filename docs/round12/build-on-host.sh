#!/usr/bin/env bash
# Run only in build host's normal terminal, never through the Codex restricted sandbox.
set -euo pipefail
cd /data/workspace/Moli-Music
./gradlew testDebugUnitTest compileDebugAndroidTestKotlin
./gradlew assembleDebug
python3 - <<'PY'
import hashlib, json, os, re, shutil, subprocess
from pathlib import Path

root = Path.cwd()
apk = root / 'app/build/outputs/apk/debug/app-debug.apk'
if not apk.is_file():
    raise SystemExit('Debug APK not found after assembleDebug')
sdk_candidates = [Path(os.environ[name]) for name in ['ANDROID_SDK_ROOT', 'ANDROID_HOME'] if os.environ.get(name)]
local = root / 'local.properties'
if local.is_file():
    for line in local.read_text().splitlines():
        if line.startswith('sdk.dir='):
            sdk_candidates.append(Path(line.removeprefix('sdk.dir=').replace('\\:', ':').replace('\\\\', '\\')))
sdk_candidates.append(Path('/data/workspace/android-sdk'))
def sdk_tool(name):
    found = shutil.which(name)
    if found:
        return found
    for sdk in sdk_candidates:
        for folder in sorted((sdk / 'build-tools').glob('*'), reverse=True):
            candidate = folder / name
            if candidate.is_file():
                return str(candidate)
    raise SystemExit(f'Missing Android build tool: {name}')

badging = subprocess.check_output([sdk_tool('aapt2'), 'dump', 'badging', str(apk)], text=True)
package_line = next(line for line in badging.splitlines() if line.startswith('package:'))
fields = dict(re.findall(r"(\w+)='([^']*)'", package_line))
expected = {'name': 'com.songguomusic.app', 'versionName': '1.2.0', 'versionCode': '29'}
for name, value in expected.items():
    if fields.get(name) != value:
        raise SystemExit(f'Unexpected {name}: {fields.get(name)!r}, expected {value!r}')
signature = subprocess.check_output([sdk_tool('apksigner'), 'verify', '--verbose', '--print-certs', str(apk)], text=True)
digest = hashlib.file_digest(apk.open('rb'), 'sha256').hexdigest()
result = {'apk': str(apk), 'bytes': apk.stat().st_size, 'sha256': digest,
          'package': fields['name'], 'versionName': fields['versionName'], 'versionCode': int(fields['versionCode']),
          'signatureVerification': signature, 'signerMatchToPriorInstalledBuild': '未核验；需与此前可信签名指纹对比'}
output = root / '.codex-work/round12-apk-verification.json'
output.parent.mkdir(exist_ok=True)
output.write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n')
print(json.dumps(result, ensure_ascii=False, indent=2))
print('Verification record:', output)
PY

git status --short
git log --oneline -3
