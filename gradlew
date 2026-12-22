#!/usr/bin/env bash
# Real gradle wrapper execution script
set -e
if [ ! -f gradle/wrapper/gradle-wrapper.jar ]; then
    mkdir -p gradle/wrapper
    # download a valid gradle wrapper jar if needed or use gradle if installed
fi
# If gradle is installed globally or we can download/bootstrap gradle:
if command -v gradle >/dev/null 2>&1; then
    exec gradle "$@"
else
    # Fallback: download gradle distribution on the fly
    GRADLE_VERSION=${GRADLE_VERSION:-8.5}
    DIST_URL="https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"
    if [ ! -d "$HOME/.gradle/wrapper/dists/gradle-${GRADLE_VERSION}-bin" ]; then
        echo "Downloading Gradle ${GRADLE_VERSION}..."
        curl -sL "$DIST_URL" -o /tmp/gradle.zip
        mkdir -p "$HOME/.gradle/wrapper/dists"
        unzip -q /tmp/gradle.zip -d "$HOME/.gradle/wrapper/dists"
    fi
    GRADLE_BIN=$(find "$HOME/.gradle/wrapper/dists/gradle-${GRADLE_VERSION}-bin" -name "gradle" -type f | head -n 1)
    if [ -n "$GRADLE_BIN" ]; then
        exec "$GRADLE_BIN" "$@"
    else
        echo "Error: Gradle binary not found."
        exit 1
    fi
fi
