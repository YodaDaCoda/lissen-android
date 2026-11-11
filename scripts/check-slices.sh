#!/usr/bin/env bash
# Unit-test every commit between BASE and HEAD, each in a temporary worktree, so a slice that
# only passes because a later slice supplies something it needs shows up as a FAIL.
# Usage: scripts/check-slices.sh [BASE=upstream/main]
# Slow (one Gradle test run per commit): only run it when asked. Commits made before devenv.nix
# existed are skipped, since there is no toolchain to test them with.
set -uo pipefail
cd "$(dirname "$0")/.."

base=${1:-upstream/main}
wt=$(mktemp -d)
trap 'git worktree remove --force "$wt" 2>/dev/null; rm -rf "$wt"' EXIT
git worktree add -q --detach "$wt" HEAD || exit 1

fail=0
for c in $(git rev-list --reverse --no-merges "$base"..HEAD); do
  subject=$(git log -1 --no-show-signature --format='%h %s' "$c")
  git -C "$wt" checkout -q --detach "$c"
  if [ ! -f "$wt/devenv.nix" ]; then
    echo "SKIP  $subject (no devenv yet)"
  elif (cd "$wt" && devenv shell -- ./gradlew testDebugUnitTest --console=plain -q >"$wt/../check-slices-${c:0:8}.log" 2>&1); then
    echo "PASS  $subject"
  else
    echo "FAIL  $subject (log: $(dirname "$wt")/check-slices-${c:0:8}.log)"
    fail=1
  fi
done
exit $fail
