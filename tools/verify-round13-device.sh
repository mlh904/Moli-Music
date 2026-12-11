#!/usr/bin/env bash
# External mlh terminal only. Requires the matching app + androidTest APKs already installed
# on a prepared real device: onboarding complete, two signed-in account rows, real cached data.
# Does not install, build, clear data/logcat, add accounts, or log out accounts.
set -euo pipefail
project_root=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
adb_bin=${ADB:-adb}
output=${1:-/tmp/moli-round13-device-$(date -u +%Y%m%dT%H%M%SZ)}
mkdir -p -- "$output"
"$adb_bin" get-state
if [[ $("$adb_bin" shell getprop ro.kernel.qemu | tr -d '\r') == 1 ]]; then
  printf '%s\n' 'This acceptance requires a real device; detected emulator.' >&2
  exit 1
fi
ADB="$adb_bin" bash "$project_root/tools/collect-round9-device.sh" "$output/before"
capture_after() {
  local result=$?
  ADB="$adb_bin" bash "$project_root/tools/collect-round9-device.sh" "$output/after" || true
  printf 'Saved device evidence: %s\n' "$output"
  return "$result"
}
trap capture_after EXIT

run_instrumentation() {
  local log_file=$1
  local expected_tests=$2
  shift 2
  "$adb_bin" shell am instrument -w "$@" \
    com.songguomusic.app.test/androidx.test.runner.AndroidJUnitRunner | tee "$log_file"
  python3 - "$log_file" "$expected_tests" <<'PY'
import re
import sys
from pathlib import Path
text = Path(sys.argv[1]).read_text()
counts = re.findall(r'OK \((\d+) tests?\)', text)
if (counts != [sys.argv[2]] or re.search(r'INSTRUMENTATION_STATUS_CODE:\s*-[34]\b', text)
        or re.search(r'FAILURES!!!|INSTRUMENTATION_FAILED|Process crashed|AssumptionViolatedException', text)):
    raise SystemExit('Device test failed, was skipped, or did not complete; inspect the saved instrumentation log')
PY
}

run_instrumentation "$output/glass-and-pager-instrumentation.txt" 2 -e class \
  'com.songguomusic.app.PersonalizationGlassDeviceTest,com.songguomusic.app.Round12PagerPropertiesTest'

run_instrumentation "$output/drawer-instrumentation.txt" 6 -e class \
  'com.songguomusic.app.MusicSourceArtworkDeviceTest,com.songguomusic.app.Round9DevicePropertiesTest#round13CompleteAccountSourceLocalAvatarFoldAndSwipeSequenceDoesNotCrash,com.songguomusic.app.Round9DevicePropertiesTest#round11RepeatedFoldAfterFullListScrollKeepsDrawerAliveAndResetsItsViewport'

# The preparation window is for closing overlays and selecting the prepared cache/account.
# Test completion uses exact-settled Pager semantics, never this timer or a fixed sleep.
run_instrumentation "$output/root-tabs-instrumentation.txt" 1 \
  -e class 'com.songguomusic.app.Round9DevicePropertiesTest#round13MeasureRealRootTabTransitions' \
  -e measureRootTabs true -e prepareSeconds "${MOLI_PREPARE_SECONDS:-15}" -e cycles "${MOLI_TAB_CYCLES:-3}"
"$adb_bin" exec-out run-as com.songguomusic.app \
  cat /sdcard/Android/data/com.songguomusic.app/files/round13-root-tabs.json > "$output/root-tabs.json"
python3 -m json.tool "$output/root-tabs.json"
printf '%s\n' 'Pager timing is observed positioning only. Full visual stability still needs video/Perfetto review.'
