#!/usr/bin/env bash
# Cross-mod FE check: loads Chevron with Powah 6.2.10 (and its two required libraries)
# for Minecraft 1.21.1 on NeoForge in run/mods, runs the headless self-test, and checks
# that a Chevron generator pushed FE into a real Powah energy cell. The downloaded jars
# are removed again afterwards.
set -u
cd "$(dirname "$0")/.."

JAVA_HOME="${JAVA_HOME:-/tmp/tools/jdk21}"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"

mkdir -p run/mods
download() {
  name="$1"; url="$2"
  if [ ! -f "run/mods/$name" ]; then
    echo "Downloading $name ..."
    curl -sL -m 180 -o "run/mods/$name" "$url" || { echo "Download of $name failed"; exit 1; }
  fi
}
download "Powah-6.2.10.jar" "https://cdn.modrinth.com/data/KZO4S4DO/versions/1prWLuga/Powah-6.2.10.jar"
download "cloth-config-15.0.166-neoforge.jar" "https://cdn.modrinth.com/data/9s6osm5g/versions/hKRoaPL6/cloth-config-15.0.166-neoforge.jar"
download "guideme-21.1.22.jar" "https://cdn.modrinth.com/data/Ck4E7v7R/versions/QeYKsstN/guideme-21.1.22.jar"

bash tools/run_fe_selftest.sh
STATUS=$?
rm -f run/mods/Powah-6.2.10.jar run/mods/cloth-config-15.0.166-neoforge.jar run/mods/guideme-21.1.22.jar

if [ "$STATUS" -ne 0 ]; then
  exit "$STATUS"
fi
if grep -q '^PASS cross_mod_fe_transfer.*reverse transfer ok=true' build/chevron-selftest.txt; then
  echo "Cross-mod FE check PASSED (both directions)."
  grep '^PASS cross_mod_fe_transfer' build/chevron-selftest.txt
  exit 0
fi
echo "Cross-mod FE check did not run or failed:"
grep -E 'cross_mod|SUMMARY' build/chevron-selftest.txt || true
exit 1
