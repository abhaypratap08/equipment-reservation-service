#!/usr/bin/env bash
# Convenience launcher for the Equipment Reservation Service CLI.
# Builds the dependency classpath automatically (requires Maven and JDK 17+).
set -euo pipefail
cd "$(dirname "$0")"
mvn -q dependency:build-classpath -Dmdep.outputFile=target/cp.txt
java -cp "target/classes:$(cat target/cp.txt)" com.abhay.reservation.Main "$@"
