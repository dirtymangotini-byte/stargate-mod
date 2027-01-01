#!/usr/bin/env bash
# Headless client check for Chevron.
# 1. Builds a clean test world with the server and generates the Abydos target gate.
# 2. Starts the real game client on the display in DISPLAY and runs ClientSelfTest.
# 3. Saves screenshots and reads build/chevron-clienttest.txt.
# Needs Java 21 and an X display with working software or hardware OpenGL 3.3+.
set -u
cd "$(dirname "$0")/.."

JAVA_HOME="${JAVA_HOME:-/tmp/tools/jdk21}"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"
export LIBGL_ALWAYS_SOFTWARE="${LIBGL_ALWAYS_SOFTWARE:-1}"
export GALLIUM_DRIVER="${GALLIUM_DRIVER:-llvmpipe}"

if [ -z "${DISPLAY:-}" ]; then
  echo "DISPLAY is not set. Run this on an X display with OpenGL, for example a dummy Xorg display on a build machine." >&2
  exit 2
fi

OUT="build/chevron-clienttest.txt"
LOG="build/chevron-clienttest-client.log"
PREP_LOG="build/chevron-clienttest-server.log"
SHOTS="build/chevron-client-shots"
SAVE="run/saves/chevron-clienttest"
mkdir -p build run/saves
rm -f "$OUT"
rm -rf "$SHOTS" "$SAVE" run/world

echo "Preparing the test world ..."
./gradlew runServer -PchevronPrepareWorld --console=plain > "$PREP_LOG" 2>&1
PREP_EXIT=$?
if [ "$PREP_EXIT" -ne 0 ] || [ ! -d run/world ]; then
  echo "World preparation failed (gradle exit $PREP_EXIT). Last log lines:"
  tail -n 25 "$PREP_LOG"
  exit 1
fi
cp -a run/world "$SAVE"

echo "Starting the game client ..."
./gradlew runClient -PchevronClientTest --console=plain > "$LOG" 2>&1 &
GRADLE_PID=$!

DEADLINE=$((SECONDS + 600))
while [ ! -f "$OUT" ] && [ "$SECONDS" -lt "$DEADLINE" ]; do
  if ! kill -0 "$GRADLE_PID" 2>/dev/null; then
    break
  fi
  sleep 2
done

# The client stops itself shortly after writing the result. Give it time, then clean up if needed.
if [ -f "$OUT" ]; then
  for _ in $(seq 1 25); do
    kill -0 "$GRADLE_PID" 2>/dev/null || break
    sleep 1
  done
fi
if kill -0 "$GRADLE_PID" 2>/dev/null; then
  echo "Stopping the still-running client ..."
  ps -eo pid,args | grep -- '-Dchevron.clienttest=true' | grep -v grep | awk '{print $1}' | xargs -r kill 2>/dev/null || true
  sleep 2
  kill "$GRADLE_PID" 2>/dev/null || true
fi
wait "$GRADLE_PID" 2>/dev/null
GRADLE_EXIT=$?

echo "Headless client test results:"
if [ -f "$OUT" ]; then
  cat "$OUT"
else
  echo "  (no result file written)"
fi
echo "Screenshots: $SHOTS/screenshots"
if [ -d "$SHOTS/screenshots" ]; then
  ls -1 "$SHOTS/screenshots"
fi

if [ -f "$OUT" ] && grep -q '^SUMMARY PASS' "$OUT" && ! grep -q '^FAIL ' "$OUT"; then
  echo "Headless client test PASSED."
  exit 0
fi

echo "Headless client test FAILED (gradle exit $GRADLE_EXIT)."
if [ ! -f "$OUT" ]; then
  echo "Last client log lines:"
  tail -n 30 "$LOG"
fi
exit 1
