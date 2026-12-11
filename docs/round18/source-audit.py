#!/usr/bin/env python3
"""Rebuild the round-18 source inventory; does not compile or produce APKs."""
from pathlib import Path
import hashlib
import json
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
BASE = "2b49e5a"
UPSTREAM = "ac051fc"


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT, stderr=subprocess.DEVNULL)


def old_bytes(revision, path):
    try:
        return git("show", f"{revision}:{path}")
    except subprocess.CalledProcessError:
        return None


def digest(value):
    return hashlib.sha256(value).hexdigest() if value is not None else None


base_files = git("ls-tree", "-r", "--name-only", BASE).decode().splitlines()
files = sorted(set(base_files + git("ls-files").decode().splitlines()
                   + git("ls-files", "--others", "--exclude-standard").decode().splitlines()))
comparison = []
inventory = []
test_changes = []
for path in files:
    current = (ROOT / path).read_bytes() if (ROOT / path).is_file() else None
    before = old_bytes(BASE, path)
    if path.startswith(("app/src/", "tools/")) and before != current:
        inventory.append({"file": path, "change": "A" if before is None else "D" if current is None else "M",
                          "baseSha256": digest(before), "currentSha256": digest(current)})
    if path.startswith(("app/src/main/java/com/songguomusic/app/ui/",
                        "app/src/main/java/com/songguomusic/app/visual/")) or path.endswith("/WindowRefreshRateController.kt"):
        upstream = old_bytes(UPSTREAM, path)
        if current is not None:
            comparison.append({"file": path, "baseSha256": digest(before), "upstreamSha256": digest(upstream),
                               "currentSha256": digest(current), "changedFromBase": before != current,
                               "matchesUpstream": current == upstream,
                               "matchesExceptTrailingWhitespace": upstream is not None and current.rstrip() == upstream.rstrip()})
    if path.startswith("app/src/test/") and path.endswith(".kt"):
        count_before = len(re.findall(rb"@Test\b", before or b""))
        count_now = len(re.findall(rb"@Test\b", current or b""))
        if count_before != count_now:
            test_changes.append({"file": path, "baseTests": count_before, "currentTests": count_now,
                                 "difference": count_now - count_before, "deletedWholeFile": current is None})

critical = [
    "app/build.gradle.kts", "gradle.properties", "app/src/main/AndroidManifest.xml",
    "app/src/main/java/com/songguomusic/app/ui/theme/Theme.kt",
    "app/src/main/java/com/songguomusic/app/ui/components/MusicSourceArtwork.kt",
    "app/src/main/java/com/songguomusic/app/diagnostics/AppCrashDiagnostics.kt",
    "app/src/main/java/com/songguomusic/app/diagnostics/CrashReportFormatter.kt",
    "app/src/main/java/com/songguomusic/app/diagnostics/LocalCrashExceptionHandler.kt",
    "app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt",
    "app/src/main/java/com/songguomusic/app/ui/glass/GlassTuningViewModel.kt",
]
retired = [
    "FramePerformanceDiagnostics", "FramePerformanceOverlay", "frame_performance_diagnostics_v1",
    "settings_frame_performance_diagnostics", "FrameDiagnosticsSection", "FrostedBackdropPlan",
    "FrostedGlassMaterial", "frostedGlass", "RetainedGlassMapping", "SharedFrostedBackdrop",
    "PersonalizationGlassAppearance", "RootNavigationGlassAppearance", "RootPagerPagePreparation",
    "rememberRootPagerVisualWorkAllowed", "rootPagerArtworkGate", "PagerArtworkInterceptor",
    "RootPagerForeground", "RootPagerWorkPolicy", "RootPagerTransition", "ArtworkMotionGate",
    "RenderAblation", "SourceListPresentation", "MosaicPresentation", "NavidromeBrowser",
    "musicFolderId", "getMusicFolders", "player_menu_material_mode_v1",
    "image_cache_capacity_mb_v1", "image_request_concurrency_v1", "dataWorkActive", "sourceUpdatesAllowed",
]
hits = []
broad_hits = []
broad = re.compile(r"framePerformance|FrameDiagnostics|frame_performance|frosted|毛玻璃|降帧", re.I)
for path in files:
    if not path.startswith(("app/src/", "tools/")) or not (ROOT / path).is_file():
        continue
    if not path.endswith((".kt", ".java", ".xml", ".py", ".sh")):
        continue
    contents = (ROOT / path).read_text()
    for token in retired:
        if token in contents:
            hits.append({"file": path, "token": token})
    for number, line in enumerate(contents.splitlines(), 1):
        if broad.search(line):
            upstream = old_bytes(UPSTREAM, path)
            broad_hits.append({"file": path, "line": number, "text": line.strip(),
                               "sameLineExistsUpstream": upstream is not None and line in upstream.decode().splitlines()})

report = {
    "base": git("rev-parse", BASE).decode().strip(),
    "upstream": git("rev-parse", UPSTREAM).decode().strip(),
    "visualFileComparison": comparison,
    "sourceChangeInventory": inventory,
    "jvmTestCountChanges": test_changes,
    "removedJvmTestCount": -sum(min(0, entry["difference"]) for entry in test_changes),
    "addedJvmTestCount": sum(max(0, entry["difference"]) for entry in test_changes),
    "preservedCriticalFiles": [{"file": path, "matchesBase": (ROOT / path).read_bytes() == old_bytes(BASE, path),
                                "currentSha256": digest((ROOT / path).read_bytes())} for path in critical],
    "retiredImplementationSearch": {"tokens": retired, "hits": hits},
    "broadKeywordScan": broad_hits,
    "deletedProductionFiles": [entry["file"] for entry in inventory
                               if entry["change"] == "D" and entry["file"].startswith("app/src/main/")],
    "deviceFrameData": "未测得", "apkBytes": "外层待编／未测得", "apkSha256": "未测得",
}
(ROOT / "docs/round18/source-audit.json").write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n")
print(json.dumps({"visualFiles": len(comparison), "matchesUpstream": sum(entry["matchesUpstream"] for entry in comparison),
                  "changedFilesNowMatchingUpstream": sum(entry["matchesUpstream"] and entry["changedFromBase"] for entry in comparison),
                  "retiredSearchHits": hits, "removedJvmTests": report["removedJvmTestCount"],
                  "addedJvmTests": report["addedJvmTestCount"],
                  "criticalFilesAllPreserved": all(entry["matchesBase"] for entry in report["preservedCriticalFiles"])},
                 ensure_ascii=False, indent=2))
