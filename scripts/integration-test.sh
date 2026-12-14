#!/bin/bash
# Runs the HTTP tests against a disposable stack with its own database and ports.
# Usage: scripts/integration-test.sh [--keep] [extra Maven arguments, e.g. -Dtest=FifaTest]
set -euo pipefail
cd "$(dirname "$0")/.."

keep=false
if [ "${1:-}" = "--keep" ]; then keep=true; shift; fi

source scripts/it-env.sh
$keep || trap 'compose down -v --remove-orphans > /dev/null 2>&1' EXIT

mvn -q -B -f servers/pom.xml package
compose up -d --build --wait --quiet-pull fifa-api banco-api ticketpremium-api 2>&1 | tail -15

mvn -B -f servers/pom.xml -pl integration-tests test -DskipTests=false "$@"
