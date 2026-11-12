#!/usr/bin/env bash
# Screenshot to a PNG. Usage: tools/emu/shot.sh out.png
set -euo pipefail
. "$(dirname "$0")/env.sh"
adb exec-out screencap -p | python3 -I -c 'import sys; d = sys.stdin.buffer.read(); sys.stdout.buffer.write(d[d.find(b"\x89PNG"):])' >"$1"
