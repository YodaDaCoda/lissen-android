#!/usr/bin/env bash
# List on-screen text with the centre of each element, as "text x y" (pixels, for `adb shell input tap x y`).
set -euo pipefail
. "$(dirname "$0")/env.sh"
adb shell uiautomator dump /sdcard/u.xml >/dev/null
adb shell cat /sdcard/u.xml | python3 -I -c '
import re, sys
for m in re.finditer(r"(?:text|content-desc)=\"([^\"]+)\"[^>]*bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", sys.stdin.read()):
    t, a, b, c, d = m.group(1), *map(int, m.groups()[1:])
    print(t, (a + c) // 2, (b + d) // 2)
'
