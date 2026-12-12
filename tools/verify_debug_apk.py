#!/usr/bin/env python3
"""Verify the local APK without rebuilding, signing, installing or publishing it."""
from pathlib import Path
import hashlib
import json
import re
import subprocess
import sys
from compact_debug_apk import PACKAGE

root = Path(__file__).resolve().parents[1]
apk = root / 'app/build/outputs/apk/debug/app-debug.apk'
sdk = Path(sys.argv[1]) if len(sys.argv) > 1 else Path('/data/workspace/android-sdk')
versions = sorted((sdk / 'build-tools').iterdir(), reverse=True)
build_tools = next(p for p in versions if (p / 'aapt').is_file() and (p / 'apksigner').is_file())
badging = subprocess.check_output([str(build_tools / 'aapt'), 'dump', 'badging', str(apk)], text=True)
signature = subprocess.check_output([str(build_tools / 'apksigner'), 'verify', '--verbose', '--print-certs', str(apk)], text=True)
fields = re.search(r"package: name='([^']+)' versionCode='([^']+)' versionName='([^']+)'", badging)
if not fields or fields.groups() != (PACKAGE['name'], PACKAGE['versionCode'], PACKAGE['versionName']):
    raise SystemExit('Package/version verification failed')
if 'application-debuggable' not in badging:
    raise SystemExit('Expected Debug APK')
if apk.stat().st_size <= 1_000_000:
    raise SystemExit('Unexpected APK size')
report = {
    'commit': subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=root, text=True).strip(),
    'apk': str(apk), 'bytes': apk.stat().st_size,
    'MiB': round(apk.stat().st_size / 1024 / 1024, 3),
    'sha256': hashlib.sha256(apk.read_bytes()).hexdigest(),
    'package': fields[1], 'versionCode': int(fields[2]), 'versionName': fields[3],
    'debuggable': True, 'signatureVerified': True,
    'signatureDetails': signature.strip().splitlines(),
    'deviceValidation': '未测得',
}
output = apk.with_name('round9-verification.json')
output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n')
apk.with_name('round9-badging.txt').write_text(badging)
print(json.dumps(report, ensure_ascii=False, indent=2))
