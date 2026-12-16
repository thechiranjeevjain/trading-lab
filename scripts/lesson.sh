#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."
if [[ $# != 1 || ! "$1" =~ ^([0-3][0-9]|4[0-5])$ || "$1" == 00 ]]; then
  printf 'Usage: %s 01..45\n' "$0" >&2
  exit 2
fi
exec ./mvnw -q -Pexercises "-Dtest=Day${1}ExerciseTest" test
