#!/usr/bin/env bash
# Install the dev APK and start the app. Usage: tools/emu/install.sh [apk]
set -euo pipefail
. "$(dirname "$0")/env.sh"
apk=${1:-$(dirname "$0")/../../app/build/outputs/apk/dev/app-dev.apk}
adb install -r "$apk"
adb shell am start -n org.grakovne.lissen.dev/org.grakovne.lissen.ui.activity.AppActivity
