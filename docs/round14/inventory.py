#!/usr/bin/env python3
"""Compare b19c1e0 with tracked paths as they exist in the working tree.

No git index mutations. New, nonignored files are reported separately because
the external terminal will stage them. Binary files count as files/bytes only.
"""
from pathlib import Path
import argparse
import collections
import datetime
import json
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
BASE = "b19c1e0"
BUILD_CONFIG = {
    "app/build.gradle.kts", "app/compose_compiler_config.conf",
    "app/proguard-rules.pro", "build.gradle.kts", "settings.gradle.kts",
    "gradle.properties", "gradlew", "gradlew.bat",
}


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT)


def excluded(path):
    return any(p in {".git", "build", ".gradle", ".kotlin", ".codex-work"}
               for p in Path(path).parts)


def app_scope(path):
    return (path.startswith(("app/src/main/", "app/src/benchmark/", "gradle/"))
            or path in BUILD_CONFIG)


def counts(files):
    result = dict(files=0, textFiles=0, binaryFiles=0, physicalLines=0,
                  nonblankLines=0, bytes=0)
    for data in files.values():
        result["files"] += 1
        result["bytes"] += len(data)
        try:
            if b"\0" in data:
                raise ValueError("binary")
            text = data.decode("utf-8-sig")
        except (UnicodeDecodeError, ValueError):
            result["binaryFiles"] += 1
            continue
        result["textFiles"] += 1
        lines = text.splitlines()
        result["physicalLines"] += len(lines)
        result["nonblankLines"] += sum(bool(line.strip()) for line in lines)
    return result


def summarize(files):
    return {
        "appSourceResourcesBuildConfig": counts({p: b for p, b in files.items() if app_scope(p)}),
        "wholeRepository": counts(files),
        "appMainKotlin": counts({p: b for p, b in files.items()
                                if p.startswith("app/src/main/") and p.endswith(".kt")}),
        "tests": counts({p: b for p, b in files.items()
                         if p.startswith(("app/src/test/", "app/src/androidTest/"))}),
    }


def dependencies(data):
    # Declaration counts, not resolved/transitive artifacts. Includes the BOM,
    # KSP processors, debug/test dependencies and the conditional tracing entry.
    body = data.decode().split("dependencies {", 1)[1]
    counter = collections.Counter(re.findall(
        r'^\s*(implementation|debugImplementation|ksp|testImplementation|'
        r'testRuntimeOnly|androidTestImplementation)\(', body, re.M))
    counter.update(re.findall(r'add\("(benchmarkImplementation)"', body))
    return {"byConfiguration": dict(sorted(counter.items())),
            "declarationsIncludingConditional": sum(counter.values()),
            "resolvedTransitiveArtifacts": "未测得；未将缓存目录中的 jar 数当作依赖图"}


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    paths = [p.decode() for p in git("ls-tree", "-rz", "--name-only", BASE).split(b"\0")
             if p and not excluded(p.decode())]
    before = {p: git("show", f"{BASE}:{p}") for p in paths}
    tracked = [p.decode() for p in git("ls-files", "-z").split(b"\0")
               if p and not excluded(p.decode())]
    after = {p: (ROOT / p).read_bytes() for p in tracked if (ROOT / p).is_file()}
    additions = {p.decode(): (ROOT / p.decode()).read_bytes()
                 for p in git("ls-files", "--others", "--exclude-standard", "-z").split(b"\0")
                 if p and not excluded(p.decode()) and (ROOT / p.decode()).is_file()}
    # Output lives under ignored evidence; never count the generated inventory.
    report = {
        "baseCommit": git("rev-parse", BASE).decode().strip(),
        "recordedAtUtc": datetime.datetime.now(datetime.timezone.utc).isoformat(),
        "definition": "UTF-8(-BOM), no NUL: splitlines physical lines including blanks/comments; binaries count files/bytes only. No generated paths. app = main + benchmark sources/resources/assets (licenses kept), app/root build config + gradle wrapper; tests and Room schemas excluded from app scope, included in whole repository. Same path rules before/after.",
        "before": summarize(before),
        "afterTrackedPathsPresent": summarize(after),
        "newNotYetTracked": summarize(additions),
        "newNotYetTrackedPaths": sorted(additions),
        "projectedAfterStagingAllNonignoredFiles": summarize({**after, **additions}),
        "deletedPaths": sorted(before.keys() - after.keys()),
        "dependenciesBefore": dependencies(before["app/build.gradle.kts"]),
        "dependenciesAfter": dependencies(after["app/build.gradle.kts"]),
    }
    report["appNetPhysicalLinesRemoved"] = (
        report["before"]["appSourceResourcesBuildConfig"]["physicalLines"]
        - report["projectedAfterStagingAllNonignoredFiles"]["appSourceResourcesBuildConfig"]["physicalLines"])
    report["appNetPhysicalLinesRemovedPercent"] = round(
        100 * report["appNetPhysicalLinesRemoved"]
        / report["before"]["appSourceResourcesBuildConfig"]["physicalLines"], 6)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n")
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
