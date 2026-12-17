#!/usr/bin/env bash
set -euo pipefail

if timeout 30s ./mvnw --version; then
    exit 0
fi

echo "Retrying the checksum-pinned Maven distribution through the Google Maven Central mirror."
export MVNW_REPOURL=https://maven-central.storage-download.googleapis.com/maven2
timeout 45s ./mvnw --version

# Keep the wrapper on the same cache path for the remaining job steps.
printf 'MVNW_REPOURL=%s\n' "$MVNW_REPOURL" >> "${GITHUB_ENV:?GitHub Actions environment file is required}"
