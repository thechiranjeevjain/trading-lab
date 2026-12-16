#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."
java -version
git --version
./mvnw -v
./mvnw -B clean verify
java -jar target/trading-lab.jar smoke
