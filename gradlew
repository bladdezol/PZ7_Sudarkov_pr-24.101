#!/usr/bin/env sh
set -eu
VERSION=8.9
GH="${GRADLE_USER_HOME:-$HOME/.gradle}/manual/gradle-$VERSION"
if [ ! -x "$GH/bin/gradle" ]; then
  mkdir -p "$(dirname "$GH")"
  ZIP="$(dirname "$GH")/gradle-$VERSION-bin.zip"
  if command -v curl >/dev/null 2>&1; then curl -fL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ZIP";
  elif command -v wget >/dev/null 2>&1; then wget "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -O "$ZIP";
  else echo "Install curl or wget to download Gradle $VERSION" >&2; exit 1; fi
  unzip -q -o "$ZIP" -d "$(dirname "$GH")"
fi
exec "$GH/bin/gradle" "$@"
