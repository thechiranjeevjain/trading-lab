#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."
case "${1:-baseline}" in
  baseline)
    ./mvnw -q package
    java -jar target/trading-lab.jar smoke
    ;;
  reference)
    ./mvnw -q -f reference/pom.xml package
    mkdir -p .lab-state
    [[ ! -L .lab-state ]]
    session=$(mktemp -d .lab-state/capstone.XXXXXXXX)
    printf 'Lab files: %s\n' "$session"
    java -jar reference/target/trading-lab.jar capstone "$session"
    ;;
  *)
    printf 'Usage: %s baseline|reference\n' "$0" >&2
    exit 2
    ;;
esac
