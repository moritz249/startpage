#!/usr/bin/env bash
# Baut android/build/Mono.apk nur mit dem Android SDK und Java – ohne Gradle, ohne Downloads.
# Aufruf (Git Bash): bash android/build.sh
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_HOME:-${LOCALAPPDATA:-$HOME/AppData/Local}/Android/Sdk}"
BT="$SDK/build-tools/$(ls "$SDK/build-tools" | sort -V | tail -1)"
JAR="$SDK/platforms/$(ls "$SDK/platforms" | sort -V | tail -1)/android.jar"
KS="$HOME/.android/debug.keystore"

rm -rf build && mkdir -p build/classes build/dex build/gen

echo "1/5 Ressourcen"
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -I "$JAR" --manifest AndroidManifest.xml --java build/gen -o build/unsigned.apk build/res.zip

echo "2/5 Java"
javac --release 11 -nowarn -encoding UTF-8 -classpath "$JAR" -d build/classes $(find build/gen src -name '*.java')

echo "3/5 Dex"
"$BT/d8.bat" --release --min-api 28 --lib "$JAR" --output build/dex $(find build/classes -name '*.class')
jar uf build/unsigned.apk -C build/dex classes.dex

echo "4/5 Ausrichten"
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk

echo "5/5 Signieren"
if [ ! -f "$KS" ]; then
  mkdir -p "$(dirname "$KS")"
  keytool -genkeypair -keystore "$KS" -storepass android -keypass android -alias androiddebugkey \
    -dname "CN=Android Debug,O=Android,C=US" -keyalg RSA -keysize 2048 -validity 10000 >/dev/null
fi
"$BT/apksigner.bat" sign --ks "$KS" --ks-pass pass:android --out build/Mono.apk build/aligned.apk
echo "Fertig: android/build/Mono.apk"
