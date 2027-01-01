#!/usr/bin/env bash
# Headless automated check for the Chevron FE integration.
# Runs the dedicated server with -PchevronSelfTest. The mod writes PASS/FAIL lines to
# build/chevron-selftest.txt and stops the server when the checks finish.
set -u
cd "$(dirname "$0")/.."

JAVA_HOME="${JAVA_HOME:-/tmp/tools/jdk21}"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"

OUT="build/chevron-selftest.txt"
LOG="build/chevron-selftest-server.log"
rm -f "$OUT"
mkdir -p build
if [ ! -f run/eula.txt ]; then
  mkdir -p run
  echo "eula=true" > run/eula.txt
fi

./gradlew runServer -PchevronSelfTest --console=plain > "$LOG" 2>&1
GRADLE_EXIT=$?

PASS_COUNT=0
FAIL_COUNT=0
if [ -f "$OUT" ]; then
  PASS_COUNT=$(grep -c '^PASS ' "$OUT" || true)
  FAIL_COUNT=$(grep -c '^FAIL ' "$OUT" || true)
fi

echo "FE self-test results:"
if [ -f "$OUT" ]; then
  cat "$OUT"
else
  echo "  (no result file written)"
fi

if [ "$GRADLE_EXIT" -eq 0 ] && [ "$PASS_COUNT" -ge 22 ] && [ "$FAIL_COUNT" -eq 0 ] && grep -q '^SUMMARY PASS' "$OUT"; then
  echo "FE self-test PASSED ($PASS_COUNT checks)."
  exit 0
fi

echo "FE self-test FAILED (gradle exit $GRADLE_EXIT, passes $PASS_COUNT, failures $FAIL_COUNT). Last log lines:"
tail -n 25 "$LOG"
exit 1
