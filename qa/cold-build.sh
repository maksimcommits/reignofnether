#!/usr/bin/env bash
# Build the committed tree with no Gradle user home, project cache or generated files.
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"
: "${JAVA_HOME:?Set JAVA_HOME to JDK 17}"
"$JAVA_HOME/bin/javac" -version | grep -E '^javac 17([.]|$)'
base=$(mktemp -d "${TMPDIR:-/tmp}/ron-build.XXXXXXXX")
printf 'Source: %s\nBuild directory: %s\n' "$(git rev-parse HEAD)" "$base"
mkdir "$base/source"
git archive HEAD | tar -xf - -C "$base/source"
export GRADLE_USER_HOME="$base/gradle"
cd "$base/source"
# ForgeGradle prepares build/fg_cache during configuration, before the clean task.
./gradlew --no-daemon --max-workers=2 build
sha256sum build/libs/*.jar
