#!/usr/bin/env python3
"""Round 21 reproducible source evidence. Never compiles APKs or measures device frames."""
from pathlib import Path
import difflib
import hashlib
import json
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
BASE = "0a7f6640cc02606813a53fd466c5b0ade7533fa9"
ORIGINAL = "ac051fc9d06412c5238e444256f8c22f0ab0aefd"
PREFIX = "app/src/main/java/com/songguomusic/app/"
OUT = ROOT / "docs/round21/source-audit.json"


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT).decode()


def read(path, ref=None):
    if ref is None:
        file = ROOT / path
        return file.read_bytes() if file.is_file() else None
    result = subprocess.run(["git", "show", f"{ref}:{path}"], cwd=ROOT,
                            stdout=subprocess.PIPE, stderr=subprocess.DEVNULL)
    return result.stdout if result.returncode == 0 else None


def sha(value):
    return hashlib.sha256(value).hexdigest() if value is not None else None


def compare(before, after):
    if before == after:
        return {"status": "identical" if before is not None else "absent", "addedLines": 0, "removedLines": 0}
    if before is None:
        return {"status": "added"}
    if after is None:
        return {"status": "removed"}
    old, new = before.decode(), after.decode()
    diff = list(difflib.unified_diff(old.splitlines(), new.splitlines(), n=0))
    return {
        "status": "whitespace_only" if re.sub(r"\s", "", old) == re.sub(r"\s", "", new) else "modified",
        "addedLines": sum(line.startswith("+") and not line.startswith("+++") for line in diff),
        "removedLines": sum(line.startswith("-") and not line.startswith("---") for line in diff),
    }


changed = git("diff", "--name-only", BASE).splitlines()
changed += git("ls-files", "--others", "--exclude-standard").splitlines()
changed = sorted(set(changed))
round21_files = [path for path in changed if path.endswith((".kt", ".kts", ".pro", ".xml", ".toml"))]
hot_paths = [PREFIX + name for name in (
    "ui/screens/home/HomeScreen.kt", "ui/screens/home/HomeViewModel.kt",
    "ui/screens/home/RecommendationMosaicCache.kt", "ui/screens/home/NavidromeHomeRecommendation.kt",
    "ui/screens/settings/SettingsCacheSection.kt", "util/ArtworkAndCacheUtils.kt",
    "util/ArtworkImageLoader.kt", "ui/components/Artwork.kt", "ui/components/HomeFlowBackground.kt",
    "data/sources/NavidromeRepository.kt")]
all_paths = set(git("ls-tree", "-r", "--name-only", ORIGINAL).splitlines())
all_paths.update(git("ls-tree", "-r", "--name-only", BASE).splitlines())
all_paths.update(str(path.relative_to(ROOT)) for path in (ROOT / "app/src/main").rglob("*") if path.is_file())
groups = {
    "round21_changed_main": [path for path in round21_files if path.startswith(PREFIX)],
    "motion": sorted(path for path in all_paths if path.startswith(PREFIX + "ui/motion/") and path.endswith(".kt")),
    "glass_and_sampling": sorted(path for path in all_paths if path.startswith(PREFIX) and (
        path.startswith(PREFIX + "ui/glass/") or
        (path.startswith(PREFIX + "ui/components/") and any(token in Path(path).name for token in
            ("Glass", "Backdrop")))) and path.endswith((".kt", ".java"))),
    "home_flow_and_walls": [PREFIX + name for name in (
        "ui/components/HomeFlowBackground.kt", "ui/screens/home/RecommendationMosaicCache.kt",
        "ui/screens/playlist/PlaylistWallArtwork.kt", "ui/screens/playlist/PlaylistWallPreparation.kt")],
    "navidrome_identity_and_loading": [PREFIX + name for name in (
        "data/sources/NavidromeRepository.kt", "data/sources/NavidromeRecommendations.kt",
        "ui/screens/home/HomeViewModel.kt", "ui/screens/home/HomeScreen.kt")],
}


def evidence(path):
    values = {"round20": read(path, BASE), "original": read(path, ORIGINAL), "current": read(path)}
    return {"file": path, "sha256": {name: sha(value) for name, value in values.items()},
            "round20VsOriginal": compare(values["original"], values["round20"]),
            "currentVsRound20": compare(values["round20"], values["current"]),
            "currentVsOriginal": compare(values["original"], values["current"])}


files = {path: evidence(path) for group in groups.values() for path in group}


def check(name, path, pattern, expected=True):
    data = read(path)
    text = data.decode() if data is not None else ""
    matches = list(re.finditer(pattern, text, re.MULTILINE | re.DOTALL))
    return {"name": name, "file": path, "pattern": pattern,
            "matches": [{"line": text.count("\n", 0, match.start()) + 1, "text": match.group(0)}
                        for match in matches],
            "expectedCurrentMatch": expected, "passed": bool(matches) == expected}


checks = [
    check("Navidrome receives the original mosaic identity", PREFIX + "ui/screens/home/HomeScreen.kt",
          r"mosaicIdentity = mosaic\?\.identity"),
    check("Navidrome does not force a null mosaic identity", PREFIX + "ui/screens/home/HomeScreen.kt",
          r"mosaicIdentity = null", False),
    check("Navidrome stays out of the initial artwork gate", PREFIX + "ui/screens/home/HomeScreen.kt",
          r"val initialArtwork = remember\([^)]*navidromeRecommendations", False),
    check("Original per-card raster cache remains", PREFIX + "ui/screens/home/HomeScreen.kt",
          r"\.cacheHomeCardRaster\(\)"),
    check("Subsonic auth is excluded from the durable mosaic key",
          PREFIX + "ui/screens/home/RecommendationMosaicCache.kt", r"subsonicArtworkIdentity\(uri\) \?: uri"),
    check("Cache size polling is removed", PREFIX + "ui/screens/settings/SettingsCacheSection.kt",
          r"while \(true\)|delay\(2_000L\)", False),
    check("Cache size refresh is lifecycle bounded", PREFIX + "ui/screens/settings/SettingsCacheSection.kt",
          r"repeatOnLifecycle\(Lifecycle.State.RESUMED\)"),
    check("Subsonic cover buckets are present", PREFIX + "util/ArtworkAndCacheUtils.kt",
          r'url\.queryParameter\("size"\) != "300"|pixels <= 160 -> 160|pixels <= 300 -> 300|pixels <= 600 -> 600'),
    check("Subsonic original disk cache lookup uses its stable key", PREFIX + "util/ArtworkImageLoader.kt",
          r"val resourceKey = subsonicResourceCacheKey\(url\)\s+val cacheIdentity = resourceKey \?: url"),
]

build = (ROOT / "app/build.gradle.kts").read_text()
identity = {key: (match.group(1) if (match := re.search(pattern, build)) else None) for key, pattern in {
    "applicationId": r'applicationId\s*=\s*"([^"]+)"', "namespace": r'namespace\s*=\s*"([^"]+)"',
    "versionName": r'versionName\s*=\s*"([^"]+)"', "versionCode": r"versionCode\s*=\s*(\d+)"}.items()}
expected_identity = {"applicationId": "com.songguomusic.app", "namespace": "com.songguomusic.app",
                     "versionName": "1.2.0", "versionCode": "29"}
retired_tokens = ("frosted", "毛玻璃", "降帧", "framePerformance", "FrameDiagnostics", "frame_performance")
retired = []
for path in sorted(ROOT.glob("app/src/**/*")):
    if not path.is_file() or path.suffix not in (".kt", ".xml", ".java"):
        continue
    text = path.read_text(errors="replace")
    for number, line in enumerate(text.splitlines(), 1):
        if any(token in line for token in retired_tokens):
            retired.append({"file": str(path.relative_to(ROOT)), "line": number, "text": line.strip()})

report = {
    "baselineCommit": BASE, "originalCommit": ORIGINAL,
    "method": "Git/source comparison only; no APK, device frame time, GPU trace or visual measurement.",
    "changedFiles": changed, "groups": groups, "files": files, "checks": checks,
    "requiredChecksPassed": all(item["passed"] for item in checks),
    "package": {"identity": identity, "expectedIdentity": expected_identity,
                "identityMatches": identity == expected_identity,
                "debugR8ResourceShrink": bool(re.search(r"debug\s*\{\s*isMinifyEnabled = true\s*isShrinkResources = true", build)),
                "buildCatalogAndRulesMatchRound20": all(
                    compare(read(path, BASE), read(path))["status"] in ("identical", "whitespace_only")
                    for path in ("app/build.gradle.kts", "gradle/libs.versions.toml", "app/proguard-rules.pro")),
                "apkSizeBytes": None, "apkSha256": None, "status": "待外层 build host 终端编后核对"},
    "retiredFeatureReferences": retired,
    "limits": ["Source identity does not prove 11.1ms or no >50ms transitions.",
               "First Navidrome entry still follows original tile-then-cache behavior.",
               "HTTP bind tests may be blocked by the sandbox; results are recorded separately."],
}
OUT.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n")
print(json.dumps({"output": str(OUT), "requiredChecksPassed": report["requiredChecksPassed"],
                  "changedFiles": len(changed), "retiredReferences": len(retired)}, ensure_ascii=False))
if not report["requiredChecksPassed"]:
    raise SystemExit(1)
