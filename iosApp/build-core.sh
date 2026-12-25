#!/bin/sh
# Build phase of the Xcode project: builds the shared Kotlin core (../shared) as the framework MonoCore.
# Needs a JDK (17 or newer), e.g. Temurin 21; the first run downloads Gradle and the Kotlin compiler (a few minutes).
set -e
if [ -z "$JAVA_HOME" ]; then
  JAVA_HOME=$(/usr/libexec/java_home -v 17+ 2>/dev/null || true)
  for d in /opt/homebrew/opt/openjdk@21 /opt/homebrew/opt/openjdk "/Applications/Android Studio.app/Contents/jbr/Contents/Home"; do
    [ -z "$JAVA_HOME" ] && [ -x "$d/bin/java" ] && JAVA_HOME=$d
  done
fi
if [ ! -x "$JAVA_HOME/bin/java" ]; then
  echo "error: No JDK found. Install Temurin 21 from https://adoptium.net and build again."
  exit 1
fi
export JAVA_HOME
cd "$SRCROOT/.."
./gradlew -Pmono.android=false :shared:embedAndSignAppleFrameworkForXcode
