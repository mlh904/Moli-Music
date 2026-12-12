#!/usr/bin/env python3
"""Reproducible source evidence only. Does not compile, build or inspect an APK.

Run from any directory: python3 docs/round20/source-audit.py
Only docs/round20/source-audit.json is written. Exact text/hash checks and human
interpretations are separate; neither measures device frame time or visual output.
"""
import ast
from collections import Counter
import difflib
import hashlib
import json
from pathlib import Path
import re
import subprocess


ROOT = Path(__file__).resolve().parents[2]
BASELINE = "1e0f4e1"
ORIGINAL = "ac051fc"
PREFIX = "app/src/main/java/com/songguomusic/app/"


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT).decode()


def source(path, ref=None):
    if ref is None:
        file = ROOT / path
        return file.read_bytes() if file.is_file() else None
    result = subprocess.run(["git", "show", f"{ref}:{path}"], cwd=ROOT,
                            stdout=subprocess.PIPE, stderr=subprocess.DEVNULL)
    return result.stdout if result.returncode == 0 else None


def sha(data):
    return hashlib.sha256(data).hexdigest() if data is not None else None


def txt(data):
    return data.decode() if data is not None else ""


def comparison(before, after):
    if before is None:
        return {"status": "added" if after is not None else "absent"}
    if after is None:
        return {"status": "removed"}
    if before == after:
        return {"status": "identical", "addedLines": 0, "removedLines": 0}
    old, new = txt(before), txt(after)
    diff = list(difflib.unified_diff(old.splitlines(), new.splitlines(), n=0))
    return {
        "status": "whitespace_only" if re.sub(r"\s", "", old) == re.sub(r"\s", "", new) else "modified",
        "addedLines": sum(line.startswith("+") and not line.startswith("+++") for line in diff),
        "removedLines": sum(line.startswith("-") and not line.startswith("---") for line in diff),
    }


def versions(path):
    return {"original": source(path, ORIGINAL), "round19": source(path, BASELINE),
            "current": source(path)}


def file_evidence(path):
    values = versions(path)
    return {"file": path, "sha256": {key: sha(value) for key, value in values.items()},
            "round19VsOriginal": comparison(values["original"], values["round19"]),
            "currentVsRound19": comparison(values["round19"], values["current"]),
            "currentVsOriginal": comparison(values["original"], values["current"])}


def exact_check(name, path, pattern, expected=True, explanation=None):
    values = versions(path)
    evidence = {}
    for key, data in values.items():
        content = txt(data)
        matches = list(re.finditer(pattern, content, re.MULTILINE | re.DOTALL))
        evidence[key] = {"matched": bool(matches), "matches": [
            {"line": content.count("\n", 0, match.start()) + 1, "text": match.group(0)}
            for match in matches]}
    return {"name": name, "method": "exact_regex_source_check", "file": path,
            "pattern": pattern, "expectedCurrentMatch": expected,
            "passed": evidence["current"]["matched"] == expected,
            "evidence": evidence, "limit": explanation or "Text evidence only; runtime behavior is not measured."}


all_paths = set(git("ls-tree", "-r", "--name-only", ORIGINAL).splitlines())
all_paths.update(git("ls-tree", "-r", "--name-only", BASELINE).splitlines())
all_paths.update(str(path.relative_to(ROOT)) for path in (ROOT / "app/src/main").rglob("*") if path.is_file())

groups = {
    "motion": sorted(path for path in all_paths if path.startswith(PREFIX + "ui/motion/") and path.endswith(".kt")),
    "chrome": sorted(path for path in all_paths if path.startswith(PREFIX + "ui/components/chrome/") and path.endswith(".kt")),
    "artwork_decode_and_cache": [PREFIX + name for name in (
        "ui/components/Artwork.kt", "ui/components/PlayerArtworkPrefetch.kt",
        "util/ArtworkAndCacheUtils.kt", "util/ArtworkAndTextUtils.kt", "util/ArtworkImageLoader.kt",
        "util/ArtworkNetworkFetcherFactory.kt", "util/SubsonicResourceCacheKey.kt")],
    "home_flow": [PREFIX + "ui/components/HomeFlowBackground.kt"],
    "wall_and_preparation": sorted(path for path in all_paths if path.startswith(PREFIX) and (
        "/PlaylistWall" in path or "/HomeListeningWall" in path or path.endswith((
            "/HomeRadarArtworkPreparation.kt", "/RecommendationMosaicCache.kt", "/ArchiveCalendarArtwork.kt")))),
    "glass_and_sampling": sorted(path for path in all_paths if path.startswith(PREFIX) and (
        path.startswith(PREFIX + "ui/glass/") or
        (path.startswith(PREFIX + "ui/components/") and any(token in Path(path).name for token in (
            "Glass", "Backdrop")))) and path.endswith((".kt", ".java"))),
    "root_theme_and_refresh": [PREFIX + name for name in (
        "ui/AppRoot.kt", "ui/theme/Theme.kt", "WindowRefreshRateController.kt")],
    "playlist_and_recommendation_surfaces": [PREFIX + name for name in (
        "ui/screens/playlist/PlaylistScreen.kt", "ui/screens/playlist/PlatformPlaylistScreen.kt",
        "ui/screens/playlist/NeteasePlaylistScreen.kt", "ui/screens/home/DailyRecommendationScreen.kt",
        "ui/screens/mine/ModularMineScreen.kt", "ui/screens/mine/LibraryPlaylistProjection.kt")],
    "protocol_cover_projection_and_home_data": [PREFIX + name for name in (
        "data/remote/PlatformAccountRepository.kt", "data/sources/NavidromeRepository.kt",
        "data/sources/NavidromeResponseProjection.kt", "data/sources/NavidromeRecommendations.kt",
        "ui/screens/home/HomeViewModel.kt", "ui/screens/mine/MineViewModel.kt")],
}
audited = {path: file_evidence(path) for path in sorted({p for paths in groups.values() for p in paths})}
group_report = {}
for name, paths in groups.items():
    group_report[name] = {
        "files": paths,
        "currentVsRound19": dict(Counter(audited[path]["currentVsRound19"]["status"] for path in paths)),
        "round19VsOriginal": dict(Counter(audited[path]["round19VsOriginal"]["status"] for path in paths)),
        "currentVsOriginal": dict(Counter(audited[path]["currentVsOriginal"]["status"] for path in paths)),
    }


def section_evidence(name, path, start, end=None):
    selections = {}
    for key, data in versions(path).items():
        text = txt(data)
        begin = text.find(start)
        finish = text.find(end, begin + len(start)) if end and begin >= 0 else len(text)
        selections[key] = text[begin:finish].encode() if begin >= 0 and finish >= 0 else None
    return {"name": name, "file": path, "startMarker": start, "endMarkerExclusive": end,
            "sha256": {key: sha(value) for key, value in selections.items()},
            "round19VsOriginal": comparison(selections["original"], selections["round19"]),
            "currentVsRound19": comparison(selections["round19"], selections["current"]),
            "currentVsOriginal": comparison(selections["original"], selections["current"])}


sections = [
    section_evidence("HomeFlow phase clock (includes original delay; no new frame policy)",
                     PREFIX + "ui/components/HomeFlowBackground.kt",
                     "    LaunchedEffect(scene, running, motion.manualDurationScale)",
                     "    CompositionLocalProvider(LocalHomeFlowScene provides scene)"),
    section_evidence("HomeFlow shader and draw implementation", PREFIX + "ui/components/HomeFlowBackground.kt",
                     "internal const val HomeFlowShader"),
    section_evidence("HomeFlow palette extraction function", PREFIX + "ui/components/HomeFlowBackground.kt",
                     "internal fun homeFlowColorsFromBitmap", "@Composable"),
    section_evidence("Bounded bitmap decode helper", PREFIX + "util/ArtworkAndCacheUtils.kt",
                     "suspend fun loadArtworkBitmap(", "/** One source of truth for artwork hue"),
    section_evidence("AppRoot Pager setup (raw; includes added measurement semantics)", PREFIX + "ui/AppRoot.kt",
                     "                        val pageFling =", "                        ) { page ->"),
]

# Full file comparisons above provide context. These inventories expose exact
# shadow/blur/sampling and cover call-site text without claiming a GPU cost model.
inventories = {}
inventory_specs = {
    "shadow_blur_sampling_lines": (sorted(audited),
        r"shadowElevation|glassOutlineShadow|unifiedPlaybackGlassShadow|\.(?:shadow|dropShadow|innerShadow)\(|Shadow\(|\.blur\(|RenderEffect|drawBackdrop|drawWithCache|createBlurredArtworkBitmap"),
    "artwork_decode_request_lines": (groups["artwork_decode_and_cache"] + groups["home_flow"],
        r"\.size\((?:sampleSize|decodeSidePx|targetSide)|\.precision\(|\.allowHardware\(|Size.ORIGINAL|loadArtworkBitmap\("),
    "playlist_cover_and_mosaic_lines": (groups["playlist_and_recommendation_surfaces"] + groups["wall_and_preparation"],
        r"(?i)mosaic|collage|grid|heroCoverUri|coverUri\s*=|artworkUri\s*=|localArtworkOnly\s*="),
}
for label, (paths, pattern) in inventory_specs.items():
    entries = {}
    for path in sorted(set(paths)):
        selected = {}
        for key, data in versions(path).items():
            selected[key] = [{"line": number, "text": line.strip()}
                             for number, line in enumerate(txt(data).splitlines(), 1) if re.search(pattern, line)]
        if any(selected.values()):
            entries[path] = {"lines": selected,
                "currentTextEqualsRound19": [v["text"] for v in selected["current"]] == [v["text"] for v in selected["round19"]],
                "currentTextEqualsOriginal": [v["text"] for v in selected["current"]] == [v["text"] for v in selected["original"]]}
    inventories[label] = {"method": "matching_source_lines_not_runtime_profile", "pattern": pattern, "files": entries}

checks = []
def check(name, relative, pattern, expected=True, explanation=None):
    checks.append(exact_check(name, PREFIX + relative, pattern, expected, explanation))


check("Operation log starts disabled in memory", "diagnostics/OperationLogHost.kt", r"var enabled by mutableStateOf\(false\)")
check("Disabled log returns before attaching any effects", "diagnostics/OperationLogHost.kt",
      r"internal fun OperationLogHost\([^\n]+\) \{\s+if \(!OperationLogRuntime.enabled\) return")
check("FrameMetrics listener uses a worker HandlerThread", "diagnostics/OperationLogHost.kt",
      r"HandlerThread\(\"moli-operation-log\"\).*?window.addOnFrameMetricsAvailableListener\(listener, Handler\(worker.looper\)\)")
check("Touch observer delegates original event", "diagnostics/OperationLogHost.kt", r"return original.dispatchTouchEvent\(event\)")
check("Frame callback writes primitive bounded arrays", "diagnostics/OperationLog.kt",
      r"@Synchronized fun frame\([^}]+frameTimes\[index\] = vsyncNanos\s+frameDurations\[index\] = totalDurationNanos\s+frameDropped\[index\] = droppedReports.coerceAtLeast\(0\)")
check("Unknown route maps to OTHER", "diagnostics/OperationLog.kt", r"else -> OperationPage.OTHER")
check("Log export stops capture before session export", "ui/screens/settings/OperationLogSettingsCard.kt",
      r"OperationLogRuntime.stop\(\)\s+val session = OperationLogRuntime.session \?: return")
check("Log snapshot/format run on IO", "ui/screens/settings/OperationLogSettingsCard.kt",
      r"withContext\(Dispatchers.IO\) \{ formatOperationLog\(session.snapshot\(\)\) \}")
check("Share grants temporary read URI permission", "ui/screens/settings/OperationLogSettingsCard.kt",
      r"addFlags\(Intent.FLAG_GRANT_READ_URI_PERMISSION\)")
checks.append(exact_check("Operation-log provider is not exported", "app/src/main/AndroidManifest.xml",
                         r'android:name="\.diagnostics.OperationLogFileProvider"\s+android:authorities="\$\{applicationId\}.operation-logs"\s+android:exported="false"'))
checks.append(exact_check("Operation-log provider path is limited to its cache directory", "app/src/main/res/xml/operation_log_paths.xml",
                         r'<cache-path name="operation-logs" path="operation-logs/" />'))
for page, name in ((0, "Home"), (1, "Library")):
    check(f"{name} Navidrome data gate requires visible, current/target/settled and zero offset", "ui/AppRoot.kt",
          rf"navidromeDataActive = isTopLevelRoute && !accountOwnsInput && !playerOwnsInput &&\s+"
          rf"topLevelPagerState.currentPage == {page} && topLevelPagerState.settledPage == {page} &&\s+"
          rf"topLevelPagerState.targetPage == {page} && !topLevelPagerState.isScrollInProgress &&\s+"
          r"topLevelPagerState.currentPageOffsetFraction == 0f")
check("Home lifecycle turns Navidrome gate off on pause/disposal", "ui/screens/home/HomeScreen.kt",
      r"viewModel.setNavidromeHomeActive\(navidromeDataActive\)\s+onPauseOrDispose \{ viewModel.setNavidromeHomeActive\(false\) \}")
check("Library lifecycle turns Navidrome gate off on pause/disposal", "ui/screens/mine/ModularMineScreen.kt",
      r"viewModel.setNavidromeDataActive\(navidromeDataActive\)\s+onPauseOrDispose \{ viewModel.setNavidromeDataActive\(false\) \}")
check("Home collector includes active gate and collectLatest cancellation", "ui/screens/home/HomeViewModel.kt",
      r"combine\(navidromeSource, navidromeRecommendationDate, navidromeReload, navidromeHomeActive\).*?\.collectLatest.*?if \(source == null \|\| !active\) return@collectLatest")
check("Library closes active Navidrome refresh and defers next request", "ui/screens/mine/MineViewModel.kt",
      r"internal fun setNavidromeDataActive\(active: Boolean\).*?if \(!active\) \{\s+platformRefreshJobs\[MusicSource.NAVIDROME\]\?\.cancel\(\)\s+visibilityWork.defer\(AccountWork.NAVIDROME_PLAYLISTS\)")
check("Library rejects Navidrome work while inactive", "ui/screens/mine/MineViewModel.kt",
      r"if \(source == MusicSource.NAVIDROME && !navidromeDataActive\) \{\s+visibilityWork.defer\(AccountWork.NAVIDROME_PLAYLISTS\)\s+return")
check("Theme root background white-flash fix retained", "ui/AppRoot.kt",
      r"Box\(Modifier.fillMaxSize\(\).background\(androidx.compose.material3.MaterialTheme.colorScheme.background\)")
check("Cache directory scan runs on IO", "data/cache/CacheManagementRepository.kt",
      r"suspend fun size\(\): ManagedCacheSize = withContext\(Dispatchers.IO\)")
check("Artwork clearing runs on IO", "data/cache/CacheManagementRepository.kt",
      r"suspend fun clearArtwork\(\): Unit = withContext\(Dispatchers.IO\)")
check("Cache polling only runs while section enabled", "ui/screens/settings/SettingsCacheSection.kt",
      r"if \(enabled\) while \(true\) \{ viewModel.refresh\(\); delay\(2_000L\) \}")

build_path = "app/build.gradle.kts"
builds = {key: txt(value) for key, value in versions(build_path).items()}
identity_patterns = {
    "applicationId": r'applicationId\s*=\s*"([^"]+)"',
    "namespace": r'namespace\s*=\s*"([^"]+)"',
    "versionName": r'versionName\s*=\s*"([^"]+)"',
    "versionCode": r'versionCode\s*=\s*(\d+)',
}
identities = {key: {name: (match.group(1) if (match := re.search(pattern, content)) else None)
                    for name, pattern in identity_patterns.items()} for key, content in builds.items()}
expected_identity = {"applicationId": "com.songguomusic.app", "namespace": "com.songguomusic.app",
                     "versionName": "1.2.0", "versionCode": "29"}
checks.append(exact_check("Debug R8 and resource shrinking are unconditional", build_path,
                         r"debug \{\s+isMinifyEnabled = true\s+isShrinkResources = true"))
checks.append(exact_check("Debug signing retains private development keystore override", build_path,
                         r'val developmentKeystore = rootProject.file\("\.private/signing/debug.keystore"\)\s+if \(developmentKeystore.exists\(\)\) \{\s+getByName\("debug"\).storeFile = developmentKeystore'))
checks.append(exact_check("Compaction re-signs with the Debug signing config", build_path,
                         r'val compactSigning = android.signingConfigs.getByName\("debug"\)'))
package_config = {
    "identity": identities, "expectedIdentity": expected_identity,
    "currentMatchesExpected": identities["current"] == expected_identity,
    "currentIdentityEqualsRound19": identities["current"] == identities["round19"],
    "buildScript": file_evidence(build_path),
    "dependencyCatalog": file_evidence("gradle/libs.versions.toml"),
    "proguardRules": file_evidence("app/proguard-rules.pro"),
    "signingLimit": "Only signing configuration source is checked. No private key is read and no APK certificate is measured.",
    "apkSizeBytes": None, "apkSha256": None, "apkStatus": "待外层 build host 终端编包后核对",
}

# Reuse only literal token/scope definitions; never execute the old script or
# overwrite its historical report.
retirement_tree = ast.parse((ROOT / "docs/round19/retirement-r8-audit.py").read_text())
literals = {node.targets[0].id: ast.literal_eval(node.value)
            for node in retirement_tree.body if isinstance(node, ast.Assign)
            and isinstance(node.targets[0], ast.Name) and node.targets[0].id in ("TOKENS", "SCOPES", "CONFIGS")}
scan_paths = sorted({path for scope in literals["SCOPES"] for path in (ROOT / scope).rglob("*") if path.is_file()}
                    | {ROOT / path for path in literals["CONFIGS"]})
retired_hits, broad, text_count = [], [], 0
for path in scan_paths:
    relative = str(path.relative_to(ROOT))
    try:
        content = path.read_text()
    except (UnicodeDecodeError, OSError):
        continue
    text_count += 1
    for number, line in enumerate(content.splitlines(), 1):
        for token in literals["TOKENS"]:
            if token in line:
                retired_hits.append({"file": relative, "line": number, "token": token})
        if re.search(r"frosted|毛玻璃|降帧|framePerformance|FrameDiagnostics|frame_performance", line, re.I):
            broad.append({"file": relative, "line": number, "text": line.strip(),
                          "sameLineExistsInOriginal": line in txt(source(relative, ORIGINAL)).splitlines()})
retirement = {"definitionsFrom": "docs/round19/retirement-r8-audit.py (AST literal reads only)",
              "scopes": literals["SCOPES"], "configurations": literals["CONFIGS"],
              "tokens": literals["TOKENS"], "scannedFiles": len(scan_paths), "scannedTextFiles": text_count,
              "retiredReferenceCount": len(retired_hits), "retiredReferences": retired_hits,
              "broadMaterialLines": broad, "allBroadMaterialLinesExistInOriginal": all(v["sameLineExistsInOriginal"] for v in broad)}

privacy_paths = [PREFIX + "diagnostics/OperationLog.kt", PREFIX + "diagnostics/OperationLogHost.kt",
                 PREFIX + "ui/screens/settings/OperationLogSettingsCard.kt"]
network_pattern = r"OkHttp|Retrofit|Https?URLConnection|openConnection\(|\.enqueue\(|Socket\(|https?://"
privacy_network_hits = [{"file": path, "line": number, "text": line.strip()}
                        for path in privacy_paths for number, line in enumerate(txt(source(path)).splitlines(), 1)
                        if re.search(network_pattern, line)]

manual = [
    {"subject": "Renderer attribution", "kind": "human_source_interpretation",
     "finding": "Whole-frame TOTAL_DURATION logs establish poor observed frame performance but do not identify a CPU/GPU/bitmap/shader culprit. File and section hashes show which rendering implementations changed; they do not prove a cause for the maximum frame.",
     "evidence": ["hotPathFiles", "hotPathSections", "sourceInventories"],
     "unverified": "No device trace or post-change operation log is available here."},
    {"subject": "Protocol cache identity", "kind": "human_source_interpretation",
     "finding": "Artwork/IO and HomeFlow identity deltas must be reviewed as Navidrome resource-key behavior. The HomeFlow phase clock and drawing sections are independently hashed so key changes cannot be presented as new animation or reduced frame rate.",
     "evidence": ["artwork_decode_and_cache", "home_flow", "hotPathSections"],
     "unverified": "Actual decode counts, bitmap dimensions, shader sampling and GPU time are not measured."},
    {"subject": "Operation-log privacy", "kind": "human_source_review_with_negative_pattern_scan",
     "finding": "Reviewed enum/number formatter, fixed route whitelist, callback inputs and explicit IO export. No credentials, raw route arguments, song text or request URL are passed to the log. Export uses Android user-directed save/share.",
     "negativePattern": network_pattern, "networkPatternHits": privacy_network_hits,
     "limit": "A negative source pattern scan alone does not prove absence of every possible network or sensitive-data path; the finding also relies on manual review. Android SAF/share behavior remains device-unverified."},
    {"subject": "Settled-page Navidrome loading", "kind": "human_source_interpretation",
     "finding": "Exact checks cover AppRoot expressions, lifecycle setters, Home collectLatest and Library cancellation/defer. Source control flow retains round19 settled-page gates and snapshots; this does not measure scheduling overlap on a device.",
     "evidence": [entry["name"] for entry in checks if "Navidrome" in entry["name"] or "collector" in entry["name"]],
     "unverified": "Network cancellation completion and device gesture response require device validation."},
    {"subject": "High refresh request", "kind": "human_source_interpretation",
     "finding": "MotionFrameRate/WindowRefreshRateController are compared with the original. These existing animation-time high-refresh leases are not the retired user-facing frame/low-frame switches.",
     "evidence": [PREFIX + "ui/motion/MotionFrameRate.kt", PREFIX + "WindowRefreshRateController.kt"]},
]

original_checkout = subprocess.run(["git", "-C", "/tmp/Songguo-SONG-latest", "rev-parse", "HEAD"],
                                   stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True)
changed_production_paths = sorted(set(git("diff", "--name-only", BASELINE, "--", "app/src/main",
                                         "app/build.gradle.kts", "app/proguard-rules.pro",
                                         "gradle/libs.versions.toml").splitlines())
                                 | set(git("ls-files", "--others", "--exclude-standard", "--", "app/src/main").splitlines()))
report = {
    "method": "Static source evidence only; exact checks and manual interpretations are distinguished.",
    "command": "python3 docs/round20/source-audit.py",
    "baselineCommit": git("rev-parse", BASELINE).strip(), "originalCommit": git("rev-parse", ORIGINAL).strip(),
    "originalCheckout": {"path": "/tmp/Songguo-SONG-latest", "head": original_checkout.stdout.strip() or None,
                         "sameCommit": original_checkout.stdout.strip() == git("rev-parse", ORIGINAL).strip()},
    "hashInput": "working-tree source bytes; baseline/original bytes are read with git show, without reset or checkout",
    "allProductionChangesVsRound19": [file_evidence(path) for path in changed_production_paths],
    "groups": group_report, "hotPathFiles": list(audited.values()), "hotPathSections": sections,
    "sourceInventories": inventories, "packageConfiguration": package_config,
    "exactChecks": checks, "exactChecksPassed": all(item["passed"] for item in checks),
    "retirementScan": retirement, "manualJudgments": manual,
    "deviceMeasurements": {"postChangeFrameData": None, "averageAtMost11_1ms": "未验证",
                           "noPageFrameOver50ms": "未验证", "glassAndThemeVisuals": "未验证"},
    "limitations": ["No APK compilation, APK size/hash or signing-certificate verification is performed.",
                    "No device rendering performance or visual target is claimed.",
                    "Hashes and regex checks are source evidence, not a replacement for AGP/R8 or device tests."]}
passed = (report["exactChecksPassed"] and package_config["currentMatchesExpected"]
          and package_config["currentIdentityEqualsRound19"] and not retired_hits
          and retirement["allBroadMaterialLinesExistInOriginal"] and not privacy_network_hits
          and package_config["buildScript"]["currentVsRound19"]["status"] == "identical"
          and package_config["dependencyCatalog"]["currentVsRound19"]["status"] == "identical"
          and report["originalCheckout"]["sameCommit"])
report["requiredStaticChecksPassed"] = passed
(ROOT / "docs/round20/source-audit.json").write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n")
print(json.dumps({"auditedHotPathFiles": len(audited), "exactChecks": len(checks),
                  "failedChecks": [item["name"] for item in checks if not item["passed"]],
                  "retiredReferenceCount": len(retired_hits), "requiredStaticChecksPassed": passed,
                  "apk": "外层待编", "deviceFrameTargets": "未验证"}, ensure_ascii=False, indent=2))
if not passed:
    raise SystemExit(1)
