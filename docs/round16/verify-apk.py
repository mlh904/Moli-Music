#!/usr/bin/env python3
"""build host terminal: inspect a newly built APK; never builds, signs or installs."""
from pathlib import Path
import datetime
import hashlib
import json
import re
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[2]
BASELINE_BYTES = 46_874_750
BASELINE_SHA256 = '5638df7fc7de3b7066bf274e0667117ac0179fa116b0fb1fd8be6b7e91644472'
DEBUG_CERT = '2612029d65f3b3004982f045a709fca6be740d31fa5e4a799c57ad37780213af'
apk = ROOT / 'app/build/outputs/apk/debug/app-debug.apk'
sha256 = hashlib.file_digest(apk.open('rb'), 'sha256').hexdigest()
if sha256 == BASELINE_SHA256:
    raise SystemExit('APK is still the round15 baseline; run assembleDebug in the outer build host terminal first')
sdk = Path(next(line.removeprefix('sdk.dir=') for line in
                (ROOT / 'local.properties').read_text().splitlines() if line.startswith('sdk.dir=')))
build_tools = next(folder for folder in sorted((sdk / 'build-tools').iterdir(), reverse=True)
                   if (folder / 'aapt2').is_file() and (folder / 'apksigner').is_file())
badging = subprocess.check_output([str(build_tools / 'aapt2'), 'dump', 'badging', str(apk)], text=True)
fields = dict(re.findall(r"(\w+)='([^']*)'", next(line for line in badging.splitlines() if line.startswith('package:'))))
if any(fields.get(key) != value for key, value in
       {'name': 'com.songguomusic.app', 'versionName': '1.2.0', 'versionCode': '29'}.items()):
    raise SystemExit('Unexpected package/version')
if 'application-debuggable' not in badging:
    raise SystemExit('Expected a Debug APK')
signature = subprocess.check_output([str(build_tools / 'apksigner'), 'verify', '--verbose', '--print-certs', str(apk)], text=True)
signers = re.findall(r'^Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]+)$', signature, re.M)
if [signer.lower() for signer in signers] != [DEBUG_CERT]:
    raise SystemExit('Signer differs from the verified round15 Android Debug certificate')
size = apk.stat().st_size
with zipfile.ZipFile(apk) as archive:
    abis = sorted({info.filename.split('/')[1] for info in archive.infolist()
                   if info.filename.startswith('lib/') and info.filename.endswith('.so')})
report = {
    'recordedAtUtc': datetime.datetime.now(datetime.timezone.utc).isoformat(),
    'apk': str(apk), 'sizeBytes': size, 'sizeMiB': round(size / 1024**2, 6),
    'sha256': sha256, 'package': fields['name'], 'versionName': fields['versionName'],
    'versionCode': int(fields['versionCode']), 'debuggable': True,
    'signatureVerified': True, 'signerCertificateSha256': signers,
    'signerContinuityWithRound15': True, 'nativeAbis': abis,
    'round15Bytes': BASELINE_BYTES, 'bytesRemoved': BASELINE_BYTES - size,
    'reductionPercent': round(100 * (BASELINE_BYTES - size) / BASELINE_BYTES, 6),
    'halfSizeTargetReached': size <= BASELINE_BYTES / 2,
    'headCommit': subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip(),
    'worktreeStatus': subprocess.check_output(['git', 'status', '--short'], cwd=ROOT, text=True),
    'deviceValidation': '未测得；产物核验不替代设备功能与帧耗时验收',
}
out = ROOT / '.codex-work/round16-apk-verification.json'
out.parent.mkdir(exist_ok=True)
out.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n')
print(json.dumps(report, ensure_ascii=False, indent=2))
print('Saved:', out)
