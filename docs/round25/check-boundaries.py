#!/usr/bin/env python3
"""Read-only comparison with round24; does not build or verify a new APK."""
from pathlib import Path
import hashlib
import json
import subprocess

root = Path(__file__).resolve().parents[2]
base = 'e82735b'
entries = subprocess.check_output(['git', 'ls-tree', '-r', '-z', base], cwd=root).split(b'\0')
protected = {}
for entry in filter(None, entries):
    meta, name = entry.split(b'\t', 1)
    path = name.decode()
    is_license = (Path(path).name.startswith(('LICENSE', 'NOTICE')) or '/licenses/' in path)
    is_build = path in ('app/build.gradle.kts', 'build.gradle.kts', 'settings.gradle.kts', 'gradle.properties',
                        'app/proguard-rules.pro', 'app/src/main/AndroidManifest.xml')
    is_boundary = any(part in path for part in ('/main/profiles/', '/ui/motion/', '/visual/', '/components/chrome/'))
    is_log = '/diagnostics/' in path or path.endswith('OperationLogSettingsCard.kt')
    if is_license or is_build or is_boundary or is_log:
        data = (root / path).read_bytes()
        actual = hashlib.sha1(b'blob ' + str(len(data)).encode() + b'\0' + data).hexdigest()
        expected = meta.split()[2].decode()
        if actual != expected:
            raise SystemExit('Protected boundary changed: ' + path)
        protected[path] = {'gitBlob': actual, 'sha256': hashlib.sha256(data).hexdigest()}
config = (root / 'app/build.gradle.kts').read_text()
optimized = config.split('create("optimized") {', 1)[1].split('\n        }', 1)[0]
for token in ('initWith(getByName("release"))', 'isDebuggable = false', 'signingConfig = signingConfigs.getByName("debug")'):
    assert token in optimized, token
for token in ('applicationId = "com.songguomusic.app"', 'versionCode = 29', 'versionName = "1.2.0"',
              'baselineProfiles.setSrcDirs(listOf("src/main/profiles"))'):
    assert token in config, token
report = {'base': base, 'status': 'pass', 'protectedFileCount': len(protected), 'files': protected,
          'limitations': 'Source boundary comparison only; no new APK, device or frame-rate verification.'}
target = root / 'docs/round25/boundaries.json'
target.write_text(json.dumps(report, indent=2, ensure_ascii=False) + '\n')
print('PASS:', len(protected), 'protected build/profile/license/motion/visual/log files unchanged')
