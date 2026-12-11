#!/usr/bin/env python3
"""Read-only retirement / R8 entry audit; never builds or rewrites an APK."""
import hashlib
import json
from pathlib import Path
import re
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[2]
TOKENS = [
    "FramePerformanceDiagnostics", "FramePerformanceSnapshot", "FramePerformanceOverlay",
    "framePerformanceDiagnosticsEnabled", "setFramePerformanceDiagnosticsEnabled",
    "frame_performance_diagnostics_v1", "settings_frame_performance_diagnostics",
    "frame_performance_overlay", "frame_performance_snapshot", "frame-performance",
    "FrameDiagnosticsSection", "frameExceedsRefreshBudget", "moli-frame-diagnostics",
    "FrostedBackdropPlan", "FrostedBufferPlan", "FrostedGlassMaterial", "FrostedGlassOptics",
    "frostedGlass", "staticFrostedGlass", "frostedTintOnly", "frostedBufferPlan",
    "SharedFrostedBackdrop", "SharedFrostedRasterScale", "canShareFrostedBlur",
    "RetainedGlassMapping", "PersonalizationGlassAppearance", "RootNavigationGlassAppearance",
    "LocalChromeFrostedSource", "settings_glass_appearance", "glass-appearance",
    "player_menu_material_mode_v1", "RenderAblation", "renderAblation",
    "FRAME_PERFORMANCE_DIAGNOSTICS", "显示刷新率与帧耗时", "帧诊断", "界面材质", "毛玻璃", "降帧",
]
SCOPES = ["app/src/main", "app/src/test", "app/src/androidTest", "tools"]
CONFIGS = ["app/build.gradle.kts", "app/proguard-rules.pro", "build.gradle.kts",
           "settings.gradle.kts", "gradle.properties", "gradle/libs.versions.toml"]
paths = sorted({p for scope in SCOPES for p in (ROOT / scope).rglob("*") if p.is_file()}
               | {ROOT / name for name in CONFIGS})
hits = []
broad = []
text_count = 0
reflection = []
reflection_re = re.compile(r"Class\.forName|loadClass\(|getDeclared\w*\(|\.getMethod\(|"
                           r"\.getField\(|ServiceLoader|\.getIdentifier\(|loadLibrary\(|external\s+fun")
for path in paths:
    name = str(path.relative_to(ROOT))
    try:
        content = path.read_text()
    except (UnicodeDecodeError, OSError):
        continue
    text_count += 1
    for number, line in enumerate(content.splitlines(), 1):
        for token in TOKENS:
            if token in line:
                hits.append(dict(file=name, line=number, token=token))
        # Generic original material comments are accounted separately from retired symbols.
        if re.search(r"frosted|毛玻璃|降帧|framePerformance|FrameDiagnostics|frame_performance", line, re.I):
            old = subprocess.run(["git", "show", f"ac051fc:{name}"], cwd=ROOT,
                                 stdout=subprocess.PIPE, stderr=subprocess.DEVNULL)
            broad.append(dict(file=name, line=number, text=line.strip(),
                              sameLineExistsInOriginal=old.returncode == 0 and
                              line in old.stdout.decode().splitlines()))
        if name.startswith("app/src/main/") and path.suffix in (".kt", ".java") and reflection_re.search(line):
            reflection.append(dict(file=name, line=number, text=line.strip()))

cache = ROOT / ".codex-work/cache/gradle-user/caches/modules-2/files-2.1"
consumers = []
patterns = ["com.squareup.retrofit2/retrofit/3.0.0/*/*.jar",
            "androidx.media3/media3-exoplayer/1.11.1/*/*.aar",
            "androidx.room/room-runtime-android/2.8.5/*/*.aar",
            "org.jetbrains.kotlinx/kotlinx-serialization-core-jvm/1.12.0/*/*.jar",
            "com.google.dagger/hilt-android/2.60.1/*/*.aar",
            "androidx.graphics/graphics-path/1.0.1/*/*.aar",
            "androidx.datastore/datastore-core-android/1.3.0/*/*.aar"]
for pattern in patterns:
    for artifact in sorted(cache.glob(pattern)):
        with zipfile.ZipFile(artifact) as archive:
            for member in archive.namelist():
                if member.endswith((".pro", "proguard.txt")):
                    data = archive.read(member)
                    consumers.append(dict(artifact=str(artifact.relative_to(cache)), entry=member,
                                          sha256=hashlib.sha256(data).hexdigest(),
                                          rules=data.decode()))

tracked = subprocess.check_output(["git", "ls-files"], cwd=ROOT, text=True).splitlines()
backup_tracked = [p for p in tracked if re.search(r"(?:removed-backup|source-2b49e5a|retired-features.*\.tar)", p)]
report = dict(scopes=SCOPES, configurationFiles=CONFIGS, scannedFiles=len(paths),
              scannedTextFiles=text_count, retiredTokens=TOKENS, retiredReferenceCount=len(hits),
              retiredReferences=hits, broadOriginalMaterialComments=broad,
              broadCommentsAllVerifiedOriginal=all(item["sameLineExistsInOriginal"] for item in broad),
              projectReflectionOrJniEntries=reflection, dependencyConsumerRules=consumers,
              trackedBackupFiles=backup_tracked,
              deviceFrameData="未测得", apkSize="外层待编／未测得", apkSha256="外层待编／未测得")
(ROOT / "docs/round19/retirement-r8-audit.json").write_text(
    json.dumps(report, ensure_ascii=False, indent=2) + "\n")
print(json.dumps(dict(scannedFiles=len(paths), scannedTextFiles=text_count,
                      retiredReferenceCount=len(hits), broadComments=len(broad),
                      broadCommentsAllVerifiedOriginal=report["broadCommentsAllVerifiedOriginal"],
                      projectReflectionOrJniEntries=reflection,
                      consumerRuleFiles=len(consumers), trackedBackupFiles=backup_tracked),
                 ensure_ascii=False, indent=2))
if hits or backup_tracked or not report["broadCommentsAllVerifiedOriginal"]:
    raise SystemExit(1)
