# Sourced by the other tools/emu scripts. Keeps the AVD in a fixed place outside the repo and
# outside any session scratch folder (those get wiped); /tmp is cleared on reboot, boot.sh recreates it.
export ANDROID_AVD_HOME=/tmp/avd/avd
export ANDROID_USER_HOME=/tmp/avd/user
AVD_NAME=lissen36
# devenv's android module re-points these at the repo's .android/ inside `devenv shell`, overriding
# anything exported outside, so tools that need them run as `devenv shell -- "${in_devenv[@]}" cmd`.
in_devenv=(env "ANDROID_AVD_HOME=$ANDROID_AVD_HOME" "ANDROID_USER_HOME=$ANDROID_USER_HOME")
# devenv prints its banner on stdout, which corrupts binary output (screencap), so run adb through
# this and strip anything before real output where it matters (see shot.sh).
adb() { (cd "$(dirname "${BASH_SOURCE[0]}")/../.." && devenv shell -- adb "$@"); }
