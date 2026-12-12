#!/usr/bin/env python3
"""Read-only source/old APK audit. Never builds or signs an APK; outputs no URLs."""
from pathlib import Path
import hashlib
import json
import subprocess
import sys
import zipfile

root = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(root / 'tools'))
from compact_debug_apk import identity, sdk_tools

original = 'ac051fc'
base = '57f7a3f'
def blob(ref, path):
    return subprocess.check_output(['git', 'show', f'{ref}:{path}'], cwd=root)
def digest(data):
    return hashlib.sha256(data).hexdigest()
paths = [
 'app/src/main/baseline-prof.txt',
 'app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt',
 'app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt',
 'app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt',
]
comparisons = {}
for path in paths:
    try: a, b = blob(original, path), blob(base, path)
    except subprocess.CalledProcessError: continue
    current_path = ('app/src/main/profiles/baseline-prof.txt'
                    if path == 'app/src/main/baseline-prof.txt' else path)
    current = (root / current_path).read_bytes()
    comparisons[path] = {'originalSha256': digest(a), 'round23Sha256': digest(b),
                         'currentSha256': digest(current), 'originalExactEqual': a == current,
                         'originalEqualIgnoringTrailingWhitespace': a.rstrip() == current.rstrip(),
                         'round23ExactEqual': b == current}
# These functions isolate rendering from source-specific recommendation wiring.
source = 'app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt'
function_comparisons = {}
for name, end in [('RecommendationCoverMosaic', '\n@Composable\nprivate fun RecommendationCoverTiles'),
                  ('RecommendationCoverTiles', '\ninternal fun recommendationMosaicColumnCount')]:
    def extract(data):
        text = data.decode()
        start = text.index('private fun ' + name + '(')
        return text[start:text.index(end, start)].rstrip().encode()
    a, b, c = map(extract, [blob(original, source), blob(base, source), (root/source).read_bytes()])
    function_comparisons[name] = {'originalSha256': digest(a), 'round23Sha256': digest(b),
                                 'currentSha256': digest(c), 'originalEqual': a == c, 'round23Equal': b == c}
report = {'originalCommit': subprocess.check_output(['git','rev-parse',original],text=True).strip(),
          'baseCommit': subprocess.check_output(['git','rev-parse',base],text=True).strip(),
          'files': comparisons, 'functions': function_comparisons,
          'scope': 'Static source and historical workspace artifact, not on-screen/runtime measurements'}
apk = root / 'app/build/outputs/apk/debug/app-debug.apk'
if apk.is_file():
    historical = identity(apk, sdk_tools(Path('/data/workspace/android-sdk')))
    historical.update({'historicalOnly': True, 'bytes': apk.stat().st_size, 'sha256': digest(apk.read_bytes())})
    groups = {}
    with zipfile.ZipFile(apk) as z:
        historical['dexoptEntries'] = [i.filename for i in z.infolist() if i.filename.startswith('assets/dexopt/')]
        for i in z.infolist():
            g = ('dex' if i.filename.endswith('.dex') else 'resources' if i.filename.startswith('res/') or i.filename == 'resources.arsc'
                 else 'assets' if i.filename.startswith('assets/') else 'native' if i.filename.startswith('lib/') else 'other')
            row = groups.setdefault(g, {'entries':0, 'zipPayloadBytes':0, 'decodedBytes':0})
            row['entries'] += 1; row['zipPayloadBytes'] += i.compress_size; row['decodedBytes'] += i.file_size
    historical['composition'] = groups
    historical['zipOverheadBytes'] = apk.stat().st_size - sum(i['zipPayloadBytes'] for i in groups.values())
    report['historicalDebugApk'] = historical
(root / 'docs/round24/audit.json').write_text(json.dumps(report, ensure_ascii=False, indent=2)+'\n')
print(json.dumps(report, ensure_ascii=False, indent=2))
