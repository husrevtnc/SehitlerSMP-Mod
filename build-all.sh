#!/usr/bin/env bash
#
# Builds the SehitlerSMP client mod for every Minecraft version listed in
# versions.tsv (1.20 through 26.2). The finished jars are written to dist/.
#
# Two independent Gradle builds are used because the Loom plugin id changed:
#   build-legacy/  1.20 - 1.21.11  (fabric-loom 1.13.6, obfuscated jars)
#   build-26/      26.1 - 26.2     (net.fabricmc.fabric-loom 1.17.21, deobfuscated jars)
#
# Usage:
#   ./build-all.sh                 # uses ./gradlew
#   GRADLE_CMD=gradle ./build-all.sh
#   JAVA_HOME=/path/to/jdk25 ./build-all.sh

set -uo pipefail

cd "$(dirname "$0")"

GRADLE_CMD="${GRADLE_CMD:-./gradlew}"
if [[ -z "${JAVA_HOME:-}" && -d /usr/lib/jvm/java-25-temurin ]]; then
    export JAVA_HOME=/usr/lib/jvm/java-25-temurin
fi

mkdir -p dist
failed=()

while IFS=$'\t' read -r mc fapi loader jrel jreq variant range deob; do
    # Skip blank lines and comments.
    if [[ -z "${mc:-}" || "$mc" == \#* ]]; then
        continue
    fi

    if [[ "$deob" == "true" ]]; then
        project="build-26"
    else
        project="build-legacy"
    fi

    echo "============================================================"
    echo "Building SehitlerSMPMod for Minecraft $mc ($variant)"
    echo "============================================================"

    cp "src/variants/$variant/SehitlerModClient.java" \
       "src/main/java/net/watchandsee/sehitlersmpmod/client/SehitlerModClient.java"

    log="dist/build-$mc.log"
    if "$GRADLE_CMD" -p "$project" clean build --console=plain \
        -Pminecraft_version="$mc" \
        -Pfabric_api_version="$fapi" \
        -Ploader_version="$loader" \
        -Pjava_release="$jrel" \
        -Pjava_requirement="$jreq" \
        -Pmod_version="1.0.0-$mc" \
        -Pminecraft_range="$range" >"$log" 2>&1; then
        jar="$project/build/libs/SehitlerSMPMod-1.0.0-$mc.jar"
        if [[ -f "$jar" ]]; then
            cp "$jar" dist/
            echo "OK: dist/SehitlerSMPMod-1.0.0-$mc.jar"
        else
            echo "FAILED: jar missing for $mc (see $log)"
            failed+=("$mc")
        fi
    else
        echo "FAILED: $mc (see $log)"
        failed+=("$mc")
    fi
done < versions.tsv

echo
if (( ${#failed[@]} > 0 )); then
    echo "Failed builds: ${failed[*]}"
    exit 1
fi

echo "All builds succeeded. Jars are in $(pwd)/dist/"
