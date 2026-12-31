#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
docker compose up -d --wait
exec sh gradlew bootRun --args=--spring.profiles.active=local
