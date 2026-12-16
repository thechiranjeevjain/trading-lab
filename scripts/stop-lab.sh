#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."
if [[ $# != 1 ]]; then
  printf 'Usage: %s app|capstone|kafka|db|mock|metrics\n' "$0" >&2
  exit 2
fi
case "$1" in
  app|capstone|kafka|db|mock|metrics)
    exec docker compose -f infrastructure/compose/compose.yaml --profile "$1" down
    ;;
  *)
    printf 'Unknown lab profile: %s\n' "$1" >&2
    exit 2
    ;;
esac
