#!/usr/bin/env python3
"""External terminal: inspect the APK after assembleDebug; never builds/installs."""
from pathlib import Path
import datetime
import hashlib
import json
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
apk = ROOT / 'app/build/outputs/apk/debug/app-debug.apk'
sdk_line = next(line.removeprefix('sdk.dir=') for line in
                (ROOT / 'local.properties').read_text().splitlines() if line.startswith('sdk.dir='))
tools = next(folder for folder in sorted((Path(sdk_line) / 'build-tools').iterdir(), reverse=True)
             if (folder / 'aapt2').is_file() and (folder / 'apksigner').is_file())
baseline_file = ROOT / '.codex-work/round14-validation/baseline-apk.json'
baseline = json.loads(baseline_file.read_text()) if baseline_file.is_file() else None
if baseline and hashlib.file_digest(apk.open('rb'), 'sha256').hexdigest() == baseline['sha256']:
    raise SystemExit('APK still matches round13 baseline; build round14 APK first')
badging = subprocess.check_output([str(tools / 'aapt2'), 'dump', 'badging', str(apk)], text=True)
fields = dict(re.findall(r"(\w+)='([^']*)'", next(line for line in badging.splitlines() if line.startswith('package:'))))
if any(fields.get(k) != v for k, v in {'name': 'com.songguomusic.app', 'versionName': '1.2.0', 'versionCode': '29'}.items()):
    raise SystemExit('Unexpected package/version')
if 'application-debuggable' not in badging:
    raise SystemExit('Expected a Debug APK')
signature = subprocess.check_output([str(tools / 'apksigner'), 'verify', '--verbose', '--print-certs', str(apk)], text=True)
signers = re.findall(r'^Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]+)$', signature, re.M)
if not signers:
    raise SystemExit('Verified APK signer missing')
size = apk.stat().st_size
report = {
    'recordedAtUtc': datetime.datetime.now(datetime.timezone.utc).isoformat(),
    'apk': str(apk), 'sizeBytes': size, 'sizeMiB': round(size / 1024**2, 3),
    'sha256': hashlib.file_digest(apk.open('rb'), 'sha256').hexdigest(),
    'package': fields['name'], 'versionName': fields['versionName'], 'versionCode': int(fields['versionCode']),
    'signatureVerified': True, 'signerCertificateSha256': signers,
    'signerContinuity': '未核验；对照此前可信 APK 或证书指纹后补填',
    'sizeReductionPercentFromRound13': round(100 * (baseline['sizeBytes'] - size) / baseline['sizeBytes'], 6) if baseline else None,
    'headCommit': subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip(),
    'worktreeStatus': subprocess.check_output(['git', 'status', '--short'], cwd=ROOT, text=True),
    'deviceValidation': '未测得；产物检查不代表真机功能或帧耗时通过',
}
out = ROOT / '.codex-work/round14-apk-verification.json'
out.parent.mkdir(exist_ok=True)
out.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n')
print(json.dumps(report, ensure_ascii=False, indent=2))
print('Saved:', out)
