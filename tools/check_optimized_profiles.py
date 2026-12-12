#!/usr/bin/env python3
"""Compile the checker with cached build jars; never start Gradle or read credentials."""
from pathlib import Path
import os
import subprocess
import tempfile


def check_profiles(apk, root, gradle_home=None, mapping=None, retrace_mapping=None):
    cache = gradle_home or Path(os.environ.get('GRADLE_USER_HOME', root / '.codex-work/cache/gradle-user'))
    modules = cache / 'caches/modules-2/files-2.1'
    agp = list((modules / 'com.android.tools.build/gradle/9.3.2').glob('*/*.jar'))
    if len(agp) != 1:
        raise RuntimeError('Cached AGP 9.3.2 required for Profile/DEX verification; set --gradle-user-home')
    jars = sorted(modules.rglob('*.jar')) + sorted((cache / 'wrapper/dists').rglob('*.jar'))
    classpath = os.pathsep.join(str(p.resolve()) for p in jars)
    with tempfile.TemporaryDirectory(prefix='moli-profile-check-') as directory:
        def run(command):
            result = subprocess.run(command, capture_output=True, text=True)
            if result.returncode:
                raise RuntimeError('Profile/DEX verification failed:\n' + result.stdout + result.stderr)
            return result.stdout.strip()
        run(['javac', '-proc:none', '-cp', classpath, '-d', directory,
             str(root / 'tools/CheckOptimizedProfiles.java')])
        return run(['java', '-Xmx1536m', '-cp', directory + os.pathsep + classpath,
                    'CheckOptimizedProfiles', str(apk.resolve()),
                    str(root / 'app/src/main/profiles/baseline-prof.txt'),
                    str(root / 'app/src/main/profiles/startup-prof.txt')]
                   + ([str(mapping.resolve())] if mapping else [])
                   + ([str(retrace_mapping.resolve())] if retrace_mapping else []))
