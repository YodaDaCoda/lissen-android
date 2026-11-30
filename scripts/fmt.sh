#!/usr/bin/env bash
# Format Kotlin with ktlint. `--check` only reports. Extra args go to ktlint.
set -euo pipefail
cd "$(dirname "$0")/.."

mode=--format
if [ "${1:-}" = "--check" ]; then mode=; shift; fi

exec devenv shell -- ktlint --relative $mode "$@" 'app/src/**/*.kt'
