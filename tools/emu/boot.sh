#!/usr/bin/env bash
# Create the API 36 AVD if missing and boot it. `--headless` for no window (needs /dev/kvm either way).
set -euo pipefail
. "$(dirname "$0")/env.sh"
cd "$(dirname "$0")/../.."

if [ ! -f "$ANDROID_AVD_HOME/$AVD_NAME.ini" ]; then
  mkdir -p "$ANDROID_AVD_HOME" "$ANDROID_USER_HOME"
  echo no | devenv shell -- "${in_devenv[@]}" avdmanager create avd -n "$AVD_NAME" \
    -k "system-images;android-36;google_apis_playstore;x86_64" -d pixel_6
  # a hardware keyboard blocks the on-screen one, so typing into the window does nothing
  cfg="$ANDROID_AVD_HOME/$AVD_NAME.avd/config.ini"
  if grep -Eq '^hw.keyboard *=' "$cfg"; then sed -i -E 's/^hw.keyboard *=.*/hw.keyboard = no/' "$cfg"; else echo 'hw.keyboard = no' >>"$cfg"; fi
fi

window=(); [ "${1:-}" = "--headless" ] && window=(-no-window)
QT_QPA_PLATFORM=xcb DISPLAY=${DISPLAY:-:0} nohup devenv shell -- "${in_devenv[@]}" emulator -avd "$AVD_NAME" "${window[@]}" \
  -no-audio -no-snapshot -gpu swangle_indirect -cores 4 -memory 3072 >/tmp/avd/emulator.log 2>&1 &

# sys.boot_completed comes before the package service; installs fail until `pm path android` works
until adb shell pm path android >/dev/null 2>&1; do sleep 3; done
echo "emulator ready"
