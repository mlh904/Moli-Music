#!/usr/bin/env bash
# Run from build host's normal terminal. Do not run this APK build through Codex's sandbox.
# Optional: MOLI_TRUSTED_APK=/path/to/prior-trusted.apk or MOLI_EXPECTED_CERT_SHA256=<fingerprint>.
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.."
git merge-base --is-ancestor 4f2b832 HEAD
./gradlew testDebugUnitTest compileDebugAndroidTestKotlin
./gradlew assembleDebug
python3 - <<'PY'
import hashlib
import json
import os
import re
import shutil
import subprocess
from pathlib import Path

root = Path.cwd()
apk = root / 'app/build/outputs/apk/debug/app-debug.apk'
if not apk.is_file():
    raise SystemExit('Debug APK not found after assembleDebug')
sdk_candidates = [Path(os.environ[name]) for name in ('ANDROID_SDK_ROOT', 'ANDROID_HOME') if os.environ.get(name)]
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

def signature_record(path):
    details = subprocess.check_output(
        [sdk_tool('apksigner'), 'verify', '--verbose', '--print-certs', str(path)], text=True)
    fingerprints = re.findall(r'^Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]+)$', details, re.MULTILINE)
    if not fingerprints:
        raise SystemExit(f'No verified signer certificate found in {path}')
    return details, sorted(value.lower() for value in fingerprints)

signature, certificates = signature_record(apk)
signer_match = '未核验；未提供此前可信 APK 或证书指纹'
trusted = os.environ.get('MOLI_TRUSTED_APK')
expected_cert = os.environ.get('MOLI_EXPECTED_CERT_SHA256')
if trusted:
    _, trusted_certificates = signature_record(Path(trusted).expanduser().resolve(strict=True))
    if certificates != trusted_certificates:
        raise SystemExit('Signing certificate does not match MOLI_TRUSTED_APK')
    signer_match = '已核验：与此前可信 APK 的签名证书一致'
if expected_cert:
    normalized = expected_cert.replace(':', '').replace(' ', '').lower()
    if not re.fullmatch(r'[0-9a-f]{64}', normalized):
        raise SystemExit('MOLI_EXPECTED_CERT_SHA256 must be a SHA-256 certificate fingerprint')
    if certificates != [normalized]:
        raise SystemExit('Signing certificate does not match MOLI_EXPECTED_CERT_SHA256')
    signer_match = '已核验：与指定可信 SHA-256 证书指纹一致'
with apk.open('rb') as stream:
    digest = hashlib.file_digest(stream, 'sha256').hexdigest()
result = {
    'sourceCommit': subprocess.check_output(['git', 'rev-parse', 'HEAD'], text=True).strip(),
    'sourceWorktreeStatus': subprocess.check_output(['git', 'status', '--short'], text=True),
    'apk': str(apk),
    'bytes': apk.stat().st_size,
    'sizeMiB': round(apk.stat().st_size / 1024**2, 3),
    'sha256': digest,
    'package': fields['name'],
    'versionName': fields['versionName'],
    'versionCode': int(fields['versionCode']),
    'signatureVerification': signature,
    'signerCertificateSha256': certificates,
    'signerMatchToPriorInstalledBuild': signer_match,
    'deviceDrawerSequence': '未测得；APK 核验不代表真机抽屉验收',
    'deviceTabClickToSettledMillis': '未测得',
    'deviceAverageFrameMillis': '未测得',
    'deviceMaximumFrameMillis': '未测得',
}
output = root / '.codex-work/round13-apk-verification.json'
output.parent.mkdir(exist_ok=True)
output.write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n')
print(json.dumps(result, ensure_ascii=False, indent=2))
print('Verification record:', output)
PY
