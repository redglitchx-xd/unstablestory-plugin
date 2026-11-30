#!/usr/bin/env bash
#
# Offline build + smoke test for restricted environments (no Maven Central / SpigotMC access).
# Uses a JRE + the Eclipse batch compiler (ECJ) + a local Spigot API jar.
#
# In a normal environment, prefer:  mvn clean verify   (see pom.xml and .github/workflows/ci.yml)
#
# Toolchain paths are overridable via environment variables:
#   JAVA           path to a java launcher (JRE 21+)
#   ECJ_JAR        path to org.eclipse.jdt.core.compiler.batch (ECJ) jar
#   SPIGOT_API_JAR path to a Spigot/Paper API jar used for compilation
#
set -euo pipefail
cd "$(dirname "$0")/.."

JAVA="${JAVA:-.toolchain/pylibs/jdk4py/java-runtime/bin/java}"
ECJ_JAR="${ECJ_JAR:-.toolchain/ecj.jar}"
SPIGOT_API_JAR="${SPIGOT_API_JAR:-.toolchain/spigot-api.jar}"

BUILD_DIR="build"
CLASSES="$BUILD_DIR/classes"
TEST_CLASSES="$BUILD_DIR/test-classes"
VERSION="0.1.0-SNAPSHOT"
JAR="$BUILD_DIR/unstablestory-plugin-$VERSION.jar"

echo "== Toolchain =="
echo "JAVA=$JAVA"
"$JAVA" -version
echo "ECJ_JAR=$ECJ_JAR"
echo "SPIGOT_API_JAR=$SPIGOT_API_JAR"

rm -rf "$CLASSES" "$TEST_CLASSES"
mkdir -p "$CLASSES" "$TEST_CLASSES"

echo "== Compile main sources (ECJ, --release 21) =="
mapfile -t SOURCES < <(find src/main/java -name '*.java')
"$JAVA" -jar "$ECJ_JAR" --release 21 -cp "$SPIGOT_API_JAR" -d "$CLASSES" "${SOURCES[@]}"

echo "== Compile smoke test (separate output, not shipped in the plugin jar) =="
"$JAVA" -jar "$ECJ_JAR" --release 21 -cp "$CLASSES:$SPIGOT_API_JAR" -d "$TEST_CLASSES" tools/LocalSmokeTest.java

echo "== Run smoke test (API jar on classpath provides Gson) =="
"$JAVA" -cp "$TEST_CLASSES:$CLASSES:$SPIGOT_API_JAR" com.redglitchx.unstable.tools.LocalSmokeTest

echo "== Package plugin jar =="
python3 - "$CLASSES" "$JAR" <<'PY'
import os, sys, zipfile
classes, jar = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(jar, "w", zipfile.ZIP_DEFLATED) as z:
    z.writestr("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\n")
    for root, _, files in os.walk(classes):
        for f in files:
            if f.endswith(".class"):
                full = os.path.join(root, f)
                z.write(full, os.path.relpath(full, classes))
    for root, _, files in os.walk("src/main/resources"):
        for f in files:
            full = os.path.join(root, f)
            z.write(full, os.path.relpath(full, "src/main/resources"))
print("wrote", jar)
PY

echo "== Done =="
ls -la "$JAR"
