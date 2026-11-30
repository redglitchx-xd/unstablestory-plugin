#!/usr/bin/env bash
#
# Reproducible toolchain bootstrap for restricted sandboxes (no Maven Central / SpigotMC access).
# Re-downloads a JRE 21 (PyPI jdk4py), the Eclipse batch compiler (ECJ), and a Spigot API jar
# (from a public GitHub Maven mirror) into .toolchain/ (git-ignored). Safe to re-run.
#
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p .toolchain

if [ ! -x .toolchain/pylibs/jdk4py/java-runtime/bin/java ]; then
  echo "== JRE 21 (jdk4py) =="
  pip3 install --quiet --target .toolchain/pylibs jdk4py==21.0.8.2
fi

if [ ! -s .toolchain/ecj.jar ]; then
  echo "== ECJ 3.36 =="
  gh api "repos/sarnobat/vim_distros/git/blobs/bc108819dc69718353b23fc0cea1150dce885acf" \
    --jq '.content' | base64 -d > .toolchain/ecj.jar
fi

if [ ! -s .toolchain/spigot-api.jar ]; then
  echo "== Spigot API (shaded) =="
  gh api "repos/FullIdle/maven-repository/git/blobs/4ac1c10116f838eef89033aff583603d4f704510" \
    --jq '.content' | base64 -d > .toolchain/spigot-api.jar
fi

echo "== verify =="
.toolchain/pylibs/jdk4py/java-runtime/bin/java -version
ls -la .toolchain/ecj.jar .toolchain/spigot-api.jar
echo "Toolchain ready."
