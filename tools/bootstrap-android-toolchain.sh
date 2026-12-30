#!/usr/bin/env bash
# Installs the project-local Android toolchain under .build-tools/ (ignored by Git).
# Supported host: Linux x86_64. JDK 17 and Android SDK 34 / build-tools 34.0.0.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TOOLS="$ROOT/.build-tools"
JDK_HOME="$TOOLS/jdk-17"
SDK_ROOT="$TOOLS/android-sdk"
WORK="$TOOLS/downloads"
mkdir -p "$TOOLS" "$WORK" "$SDK_ROOT"

for bin in curl tar unzip python3; do
  command -v "$bin" >/dev/null 2>&1 || { echo "Missing required host utility: $bin" >&2; exit 2; }
done
if [[ "$(uname -s)" != Linux || "$(uname -m)" != x86_64 ]]; then
  echo 'This bootstrap currently supports Linux x86_64 only.' >&2
  exit 2
fi

if [[ ! -x "$JDK_HOME/bin/java" || ! -x "$JDK_HOME/bin/javac" ]]; then
  echo 'Fetching Temurin JDK 17 into .build-tools/jdk-17 ...'
  ASSET_URL="$(python3 - <<'PY'
import json, urllib.request
url = 'https://api.github.com/repos/adoptium/temurin17-binaries/releases/latest'
req = urllib.request.Request(url, headers={'User-Agent': 'RabieTV2-build-bootstrap'})
with urllib.request.urlopen(req, timeout=30) as r:
    release = json.load(r)
assets = [a for a in release.get('assets', [])
          if 'OpenJDK17U-jdk_x64_linux_hotspot' in a['name'] and a['name'].endswith('.tar.gz')]
if not assets:
    raise SystemExit('No Linux x64 Temurin JDK 17 archive was found.')
print(assets[0]['browser_download_url'])
PY
)"
  ARCHIVE="$WORK/temurin17.tar.gz"
  curl --fail --location --retry 3 "$ASSET_URL" -o "$ARCHIVE"
  mkdir -p "$JDK_HOME"
  tar -xzf "$ARCHIVE" -C "$JDK_HOME" --strip-components=1
fi

"$JDK_HOME/bin/java" -version
"$JDK_HOME/bin/javac" -version

SDKMANAGER="$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager"
if [[ ! -x "$SDKMANAGER" ]]; then
  echo 'Fetching Android command-line tools into .build-tools/android-sdk ...'
  ARCHIVE="$WORK/android-commandlinetools.zip"
  curl --fail --location --retry 3 \
    'https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip' \
    -o "$ARCHIVE"
  TEMP="$WORK/cmdline-tools-unpacked"
  rm -rf "$TEMP"
  mkdir -p "$TEMP" "$SDK_ROOT/cmdline-tools"
  unzip -q "$ARCHIVE" -d "$TEMP"
  rm -rf "$SDK_ROOT/cmdline-tools/latest"
  mv "$TEMP/cmdline-tools" "$SDK_ROOT/cmdline-tools/latest"
fi

export JAVA_HOME="$JDK_HOME"
export ANDROID_HOME="$SDK_ROOT"
export ANDROID_SDK_ROOT="$SDK_ROOT"
export PATH="$JDK_HOME/bin:$PATH"
SDKMANAGER="$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager"
export PATH="$(dirname "$SDKMANAGER"):$SDK_ROOT/platform-tools:$PATH"

yes | "$SDKMANAGER" --sdk_root="$SDK_ROOT" --licenses >/dev/null
"$SDKMANAGER" --sdk_root="$SDK_ROOT" \
  'platform-tools' 'platforms;android-34' 'build-tools;34.0.0'

# Keep existing developer properties (TMDB_API_KEY, etc.) intact while setting sdk.dir.
python3 - "$ROOT/local.properties" "$SDK_ROOT" <<'PY'
from pathlib import Path
import sys
path = Path(sys.argv[1])
sdk = sys.argv[2].replace('\\', '\\\\').replace(':', '\\:')
lines = path.read_text().splitlines() if path.exists() else []
lines = [line for line in lines if not line.startswith('sdk.dir=')]
lines.append(f'sdk.dir={sdk}')
path.write_text('\n'.join(lines) + '\n')
PY

cat > "$TOOLS/toolchain.env" <<EOF
export JAVA_HOME="$JDK_HOME"
export ANDROID_HOME="$SDK_ROOT"
export ANDROID_SDK_ROOT="$SDK_ROOT"
export GRADLE_USER_HOME="$TOOLS/gradle-home"
export PATH="$JDK_HOME/bin:$SDK_ROOT/cmdline-tools/latest/bin:$SDK_ROOT/platform-tools:\$PATH"
EOF
mkdir -p "$TOOLS/gradle-home"
echo "Project-local toolchain installed under: $TOOLS"
echo 'Next: run tools/build-final-debug-apk.sh'
