#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
export GIT_TERMINAL_PROMPT=0
if [[ $(git branch --show-current) != dev ]]; then
  echo "Switch to dev before syncing." >&2
  exit 1
fi
git pull --ff-only --no-recurse-submodules origin dev
git submodule sync --recursive
git submodule update --init --recursive

ANDROID_HOME=$(sed -n 's/^sdk.dir=//p' local.properties)
export ANDROID_HOME
for jdk in "$HOME"/.jdks/jbr-21*; do
  if [[ -x "$jdk/bin/java" ]]; then
    export JAVA_HOME="$jdk"
    break
  fi
done
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmake/3.22.1/bin:$PATH"

./gradlew :app:assembleDebug --console=plain

serial=$(adb devices -l | awk '$2 == "device" && / usb:/ && !found {print $1; found=1}')
if [[ -z "$serial" ]]; then
  echo "Connect a USB phone and authorize USB debugging." >&2
  exit 1
fi

echo "Installing on $serial..."
adb -s "$serial" install -r app/build/outputs/apk/debug/app-debug.apk
package=org.oxycblt.auxio.debug
result=$(adb -s "$serial" shell am start -W -S -n "$package/org.oxycblt.auxio.MainActivity")
echo "$result"
grep -q '^Status: ok' <<< "$result"
sleep 2
adb -s "$serial" shell pidof "$package"
