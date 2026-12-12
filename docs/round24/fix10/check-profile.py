#!/usr/bin/env python3
"""Real APK Profile regressions. Mutated ZIPs are unsigned test fixtures, never delivery APKs."""
from pathlib import Path
import argparse
import hashlib
import os
import subprocess
import sys
import tempfile
import zipfile

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / 'tools'))
from verify_optimized_apk import profile_mapping

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--apk', type=Path, default=ROOT / 'app/build/outputs/apk/optimized/app-optimized.apk')
parser.add_argument('--mapping-dir', type=Path, default=ROOT / 'app/build/outputs/mapping/optimized')
parser.add_argument('--gradle-user-home', type=Path, default=ROOT / '.codex-work/cache/gradle-user')
args = parser.parse_args()
cache = args.gradle_user_home
cp = os.pathsep.join(str(p.resolve()) for p in sorted((cache / 'caches/modules-2/files-2.1').rglob('*.jar'))
                     + sorted((cache / 'wrapper/dists').rglob('*.jar')))

def run(command, expected=None):
    result = subprocess.run(command, capture_output=True, text=True)
    if expected is None:
        assert result.returncode == 0, result.stdout + result.stderr
    else:
        assert result.returncode != 0 and expected in result.stderr, result.stdout + result.stderr
    return result.stdout.strip()

before = hashlib.sha256(args.apk.read_bytes()).hexdigest()
print('Input APK SHA-256: ' + before, flush=True)
with tempfile.TemporaryDirectory(prefix='moli-fix10-regressions-') as directory, profile_mapping(args.mapping_dir) as mapping:
    work = Path(directory)
    run(['javac', '-proc:none', '-cp', cp, '-d', str(work),
         str(ROOT / 'tools/CheckOptimizedProfiles.java'), str(Path(__file__).with_name('ProfileMutations.java'))])
    java = ['java', '-Xmx1536m', '-cp', str(work) + os.pathsep + cp]
    baseline = ROOT / 'app/src/main/profiles/baseline-prof.txt'
    startup = ROOT / 'app/src/main/profiles/startup-prof.txt'
    original_map = args.mapping_dir / ('mapping.txt' if (args.mapping_dir / 'mapping.txt').is_file() else 'mapping.prt')

    def check(apk=args.apk, source=baseline, retrace=original_map, expected=None):
        return run(java + ['CheckOptimizedProfiles', str(apk), str(source), str(startup), str(mapping), str(retrace)], expected)

    print(check(), flush=True)
    # Exercise the full text mapping path with its original R8 version header too.
    text_map = ROOT / 'app/build/intermediates/mapping/optimized/minifyOptimizedWithR8/mapping.txt'
    if text_map.is_file():
        text_pass = check(retrace=text_map)
        assert text_pass.splitlines()[-1] == check().splitlines()[-1]
        print('PASS: original mapping.txt and mapping.prt metadata give the same result.', flush=True)
    print(run(java + ['ProfileMutations', 'guards', str(baseline)]), flush=True)
    app = 'Lcom/songguomusic/app/SongguoMusicApp;'
    # The obfuscated loader descriptor is discovered from the R8 output, not hardcoded.
    residual = ROOT / 'app/build/intermediates/r8_art_profile/optimized/minifyOptimizedWithR8/baseline-prof.txt'
    loader = next(line[3:] for line in residual.read_text().splitlines()
                  if line.startswith('HSP' + app + '->') and '(Landroid/content/Context;)L' in line)
    for mode, target, label in [('remove', app + '->onCreate()V', 'startup onCreate missing'),
                                 ('flags', app + '->onCreate()V', 'startup S/P flags missing'),
                                 ('remove', loader, 'valid obfuscated Baseline method missing')]:
        fixture = work / 'mutated.zip'
        run(java + ['ProfileMutations', str(args.apk), str(fixture), mode, target])
        check(fixture, expected='Source rule/flags missing')
        print('PASS: rejects ' + label + '.', flush=True)
    for extra, label in [('HSP' + app + '->c()Ljava/lang/Object;\n', 'explicit residual rule'),
                          ('HSPLcom/songguomusic/app/Hilt_SongguoMusicApp;->generatedComponent()Ljava/lang/Object;\n',
                           'generated original now covered by source HRF')]:
        source = work / 'baseline-prof.txt'
        source.write_text(baseline.read_text() + '\n' + extra)
        check(source=source, expected='Source rule/flags missing')
        print('PASS: rejects missing ' + label + '; exemption is not a name allowlist.', flush=True)
    fixture = work / 'checksum.zip'
    with zipfile.ZipFile(args.apk) as original, zipfile.ZipFile(fixture, 'w') as output:
        for entry in original.infolist():
            data = bytearray(original.read(entry))
            if entry.filename == 'classes.dex': data[8] ^= 1
            output.writestr(entry.filename, data)
    check(fixture, expected='checksum mismatch')
    print('PASS: rejects Profile/DEX checksum mismatch.', flush=True)
assert hashlib.sha256(args.apk.read_bytes()).hexdigest() == before
print('PASS: input APK unchanged; no signing, installation or build performed.', flush=True)
