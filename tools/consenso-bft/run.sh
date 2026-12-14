#!/usr/bin/env bash
# Consenso y fallas bizantinas sobre el KDS ya desplegado.
set -euo pipefail
cd "$(dirname "$0")"

export KDS_BASE_URL="${KDS_BASE_URL:-http://localhost:8080}"
export KDS_DIR_RESULTADOS="${KDS_DIR_RESULTADOS:-resultados}"

mvn -q test exec:java
