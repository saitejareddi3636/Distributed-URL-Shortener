#!/bin/sh

set -e

BASE_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
WRAPPER_PROPERTIES="$BASE_DIR/.mvn/wrapper/maven-wrapper.properties"

if [ ! -f "$WRAPPER_PROPERTIES" ]; then
  echo "Missing wrapper properties: $WRAPPER_PROPERTIES"
  exit 1
fi

DISTRIBUTION_URL=$(awk -F= '/^distributionUrl=/{print $2}' "$WRAPPER_PROPERTIES")
if [ -z "$DISTRIBUTION_URL" ]; then
  echo "distributionUrl is missing in $WRAPPER_PROPERTIES"
  exit 1
fi

WRAPPER_CACHE_DIR="$HOME/.m2/wrapper/dists"
ARCHIVE_NAME=$(basename "$DISTRIBUTION_URL")
ARCHIVE_PATH="$WRAPPER_CACHE_DIR/$ARCHIVE_NAME"
MAVEN_DIR_NAME=$(echo "$ARCHIVE_NAME" | sed 's/-bin\.zip$//')
MAVEN_HOME="$WRAPPER_CACHE_DIR/$MAVEN_DIR_NAME"

mkdir -p "$WRAPPER_CACHE_DIR"

if [ ! -x "$MAVEN_HOME/bin/mvn" ]; then
  if [ ! -f "$ARCHIVE_PATH" ]; then
    echo "Downloading Maven distribution..."
    curl -fsSL "$DISTRIBUTION_URL" -o "$ARCHIVE_PATH"
  fi

  echo "Extracting Maven distribution..."
  unzip -oq "$ARCHIVE_PATH" -d "$WRAPPER_CACHE_DIR"
fi

exec "$MAVEN_HOME/bin/mvn" "$@"
