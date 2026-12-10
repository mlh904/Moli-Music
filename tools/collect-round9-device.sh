#!/usr/bin/env bash
# Read-only capture of crash evidence; does not clear the device logcat buffer or user data.
set -eu
adb_bin=${ADB:-adb}
output=${1:-/tmp/moli-round9-device}
mkdir -p "$output"
"$adb_bin" get-state
"$adb_bin" shell getprop ro.product.model > "$output/model.txt"
"$adb_bin" shell getprop ro.build.version.sdk > "$output/sdk.txt"
"$adb_bin" shell dumpsys package com.songguomusic.app > "$output/package.txt"
"$adb_bin" shell dumpsys display > "$output/display.txt"
"$adb_bin" logcat -b crash -d -v threadtime > "$output/crash.txt"
"$adb_bin" shell dumpsys activity exit-info com.songguomusic.app > "$output/exit-info.txt"
"$adb_bin" shell dumpsys gfxinfo com.songguomusic.app framestats > "$output/framestats.txt"
printf 'Evidence saved in %s\n' "$output"
