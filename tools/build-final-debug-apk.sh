#!/usr/bin/env bash
# Build and run the owning-module tests, then place the fresh standalone test APK in deliverables/.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TOOLS="$ROOT/.build-tools"

if [[ ! -f "$TOOLS/toolchain.env" ]]; then
  "$ROOT/tools/bootstrap-android-toolchain.sh"
fi
# shellcheck disable=SC1091
source "$TOOLS/toolchain.env"
mkdir -p "$TOOLS" "$ROOT/deliverables"

KEYSTORE="$TOOLS/rabietv2-ci-debug.keystore"
if [[ ! -f "$KEYSTORE" ]]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -noprompt \
    -keystore "$KEYSTORE" -storepass rabie-local-ci -keypass rabie-local-ci \
    -alias rabie-local-ci -keyalg RSA -keysize 2048 -validity 3650 \
    -dname 'CN=RabieTV2 Local Test, O=RabieTV2, C=DZ'
fi
export RABIE_KEYSTORE="$KEYSTORE"
export RABIE_STORE_PASSWORD=rabie-local-ci
export RABIE_KEY_ALIAS=rabie-local-ci
export RABIE_KEY_PASSWORD=rabie-local-ci

cd "$ROOT"
./gradlew -PciStandalone=true \
  :app:assembleDebug \
  :domain:check \
  :core:testDebugUnitTest \
  :core:network:test \
  :core:lifecycle:testDebugUnitTest \
  :data:check \
  :feature:live:check \
  :feature:movies:check \
  :feature:series:check \
  :feature:home:testDebugUnitTest \
  :feature:login:testDebugUnitTest \
  :feature:updates:check \
  :feature:guide:check \
  :feature:playback:testDebugUnitTest \
  :feature:history:testDebugUnitTest \
  :feature:settings:testDebugUnitTest \
  :feature:dlna:testDebugUnitTest \
  :feature:downloads:testDebugUnitTest \
  :feature:favorites:testDebugUnitTest \
  :feature:search:check \
  :playback:testDebugUnitTest \
  :app:testDebugUnitTest \
  :app:testReleaseUnitTest \
  --no-daemon --stacktrace --console=plain

APK="$ROOT/app/build/outputs/apk/debug/app-debug.apk"
[[ -s "$APK" ]] || { echo "Build completed but APK is missing: $APK" >&2; exit 1; }
OUT="$ROOT/deliverables/RabieTV2-final-ci-debug.apk"
cp "$APK" "$OUT"
echo "Fresh APK: $OUT"
