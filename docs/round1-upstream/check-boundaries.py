#!/usr/bin/env python3
"""Read-only check that protection items and the optimized build shape did not change.

Compares the working tree against HEAD (the pre-round commit) for the protected
categories listed in the round-1 task, and asserts the optimized build block is
still release-based, non-debuggable, signed, versioned 1.2.5 (34) with Baseline
Profiles. Does not build, sign or install an APK.
"""
from pathlib import Path
import hashlib
import json
import subprocess

root = Path(__file__).resolve().parents[2]
base = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=root, text=True).strip()
entries = subprocess.check_output(['git', 'ls-tree', '-r', '-z', base], cwd=root).split(b'\0')
protected = {}
for entry in filter(None, entries):
    meta, name = entry.split(b'\t', 1)
    path = name.decode()
    is_license = Path(path).name.startswith(('LICENSE', 'NOTICE')) or '/licenses/' in path
    is_build = path in ('app/build.gradle.kts', 'build.gradle.kts', 'settings.gradle.kts', 'gradle.properties',
                        'app/proguard-rules.pro', 'app/proguard-optimized.pro', 'app/src/main/AndroidManifest.xml')
    is_boundary = any(part in path for part in ('/main/profiles/', '/ui/motion/', '/visual/', '/components/chrome/',
                                                '/screens/christmas/', '/data/sources/', '/data/cache/'))
    is_log = '/diagnostics/' in path or 'OperationLog' in path
    is_cache = any(path.endswith(n) for n in ('NeighborAudioCache.kt', 'CachePreferences.kt', 'SettingsCacheSection.kt',
                                              'CacheManagementRepository.kt', 'ResizableAudioCacheEvictor.kt'))
    if is_license or is_build or is_boundary or is_log or is_cache:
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
for token in ('applicationId = "com.songguomusic.app"', 'versionCode = 34', 'versionName = "1.2.5"',
              'baselineProfiles.setSrcDirs(listOf("src/main/profiles"))'):
    assert token in config, token
report = {'base': base, 'status': 'pass', 'protectedFileCount': len(protected), 'files': protected,
          'limitations': 'Source boundary comparison only; no new APK, device or frame-rate verification.'}
target = root / 'docs/round1-upstream/boundaries.json'
target.write_text(json.dumps(report, indent=2, ensure_ascii=False) + '\n')
print('PASS:', len(protected), 'protected build/profile/license/motion/visual/christmas/sources/cache/log files unchanged')
