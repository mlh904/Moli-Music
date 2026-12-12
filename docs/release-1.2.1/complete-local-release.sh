#!/usr/bin/env bash
# Run in a terminal allowed to build locally and write the main .git directory.
set -euo pipefail
repo=$(git rev-parse --show-toplevel)
cd -- "$repo"
base=490e165958dee2d561f340fbd2000405c1f4bc77
evidence="$repo/.codex-work/release-1.2.1"
if [[ $(git rev-parse HEAD) != "$base" ]]; then
    echo 'Expected the round25 base; no build or import performed.' >&2
    exit 1
fi
[[ -f "$evidence/reference-debug-1.2.0.apk" ]]
[[ -f "$evidence/release.bundle" ]]
[[ -f "$evidence/prepared-commit.json" ]]

# Re-execute the existing tasks so no previous test result or APK is accepted.
export GRADLE_USER_HOME="$repo/.codex-work/cache/gradle-user"
export PYTHONDONTWRITEBYTECODE=1
./gradlew :app:testOptimizedUnitTest :app:assembleOptimized --offline --no-daemon --rerun-tasks \
    > "$evidence/completion-gradle.log" 2>&1 || {
        echo 'Offline Gradle failed; see the local completion-gradle.log. Commit not imported.' >&2
        exit 1
    }
python3 - <<'PY'
from pathlib import Path
import json
import xml.etree.ElementTree as ET

reports = sorted(Path('app/build/test-results/testOptimizedUnitTest').glob('TEST-*.xml'))
if not reports:
    raise SystemExit('No optimized unit test results; commit not imported.')
counts = dict(tests=0, failures=0, errors=0, skipped=0)
for path in reports:
    suite = ET.parse(path).getroot()
    for name in counts:
        counts[name] += int(suite.attrib.get(name, 0))
print(json.dumps(counts))
Path('.codex-work/release-1.2.1/completion-tests.json').write_text(json.dumps(counts, indent=2) + '\n')
if counts['tests'] != 227 or any(counts[name] for name in ('failures', 'errors', 'skipped')):
    raise SystemExit('Expected all 227 existing tests to pass without skips; commit not imported.')
PY
python3 tools/verify_optimized_apk.py \
    --reference-apk "$evidence/reference-debug-1.2.0.apk" \
    --gradle-user-home "$GRADLE_USER_HOME" \
    > "$evidence/completion-apk.json"

# Check the source snapshot, import that single child commit, and retain history.
bash docs/release-1.2.1/import-local-commit.sh --prepared
git diff --quiet HEAD --
git diff --cached --quiet HEAD --
[[ -z $(git ls-files --others --exclude-standard) ]]
git log -1 --format='%H %s'
git rev-list --count moli-v1.2.0..HEAD
git log --format='%h %s' moli-v1.2.0..HEAD > "$evidence/completion-pending-commits.txt"
echo 'Local completion passed. No push, tag or Release was performed.'
