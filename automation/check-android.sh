#!/usr/bin/env bash
set -u

SDK_DIR="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Library/Android/sdk}}"
ADB_BIN="$SDK_DIR/platform-tools/adb"

echo "[project] $(pwd)"
echo "[android-studio] $([ -d '/Applications/Android Studio.app' ] && echo installed || echo missing)"
echo "[sdk] $SDK_DIR"
echo "[java]"
java -version 2>&1 | head -3 || true

if [ -x "$ADB_BIN" ]; then
  echo "[adb] $ADB_BIN"
  "$ADB_BIN" version 2>&1 | head -3
else
  echo "[adb] missing"
fi

if command -v gradle >/dev/null 2>&1; then
  echo "[gradle] $(gradle --version | head -1)"
else
  echo "[gradle] system Gradle missing; Android projects should use the Gradle Wrapper"
fi

echo "[next] create the Android module, then run Gradle sync from Android Studio"
