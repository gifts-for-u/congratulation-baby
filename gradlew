#!/usr/bin/env sh

set -e

DIR="$(cd "$(dirname "$0")" && pwd)"
GRADLE_WRAPPER_DIR="$DIR/gradle/wrapper"
JAR="$GRADLE_WRAPPER_DIR/gradle-wrapper.jar"

if [ ! -f "$JAR" ]; then
  echo "gradle-wrapper.jar not found. Please generate the Gradle wrapper before running this script." >&2
  exit 1
fi

JAVA_OPTS="${JAVA_OPTS:-}" \
"${JAVA_HOME:-}/bin/java" \
  $JAVA_OPTS \
  -jar "$JAR" \
  "$@"
