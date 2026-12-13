#!/usr/bin/env sh
# Lightweight Gradle bootstrap launcher. Reads the pinned Gradle version from
# gradle/wrapper/gradle-wrapper.properties and downloads the distribution once.
set -eu

PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
PROPERTIES="$PROJECT_DIR/gradle/wrapper/gradle-wrapper.properties"
if [ ! -f "$PROPERTIES" ]; then
  echo "Gradle configuration not found: $PROPERTIES" >&2
  exit 1
fi

RAW_URL=$(sed -n 's/^distributionUrl=//p' "$PROPERTIES" | head -n 1)
URL=$(printf '%s' "$RAW_URL" | sed 's/\\:/:/g')
VERSION=$(printf '%s' "$URL" | sed -nE 's#^.*/gradle-([0-9][0-9.]*)-bin\.zip$#\1#p')
if [ -z "$VERSION" ]; then
  echo "Could not determine Gradle version from $PROPERTIES" >&2
  exit 1
fi

GRADLE_USER_HOME=${GRADLE_USER_HOME:-"$HOME/.gradle"}
BASE="$GRADLE_USER_HOME/manual"
GRADLE_HOME="$BASE/gradle-$VERSION"

if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
  mkdir -p "$BASE"
  ZIP="$BASE/gradle-$VERSION-bin.zip"
  echo "Gradle $VERSION is not installed; downloading it now..."
  if command -v curl >/dev/null 2>&1; then
    curl --fail --location --retry 2 --connect-timeout 20 "$URL" --output "$ZIP"
  elif command -v wget >/dev/null 2>&1; then
    wget --tries=3 --timeout=20 "$URL" --output-document="$ZIP"
  else
    echo "Install curl or wget to download Gradle $VERSION." >&2
    exit 1
  fi

  if command -v unzip >/dev/null 2>&1; then
    unzip -q -o "$ZIP" -d "$BASE"
  elif command -v jar >/dev/null 2>&1; then
    TEMP="$BASE/.extract-gradle-$VERSION"
    rm -rf "$TEMP"
    mkdir -p "$TEMP"
    (cd "$TEMP" && jar xf "$ZIP")
    mv "$TEMP/gradle-$VERSION" "$GRADLE_HOME"
    rm -rf "$TEMP"
  else
    echo "Neither unzip nor the JDK jar command is available to extract Gradle." >&2
    exit 1
  fi
fi

if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
  echo "Gradle distribution was not extracted correctly: $GRADLE_HOME" >&2
  exit 1
fi

exec "$GRADLE_HOME/bin/gradle" --project-dir "$PROJECT_DIR" "$@"
