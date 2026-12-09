#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
rm -rf build/classes
mkdir -p build/classes dist
find src/main/java -name '*.java' -print > build/sources.txt
javac --release 17 -encoding UTF-8 -d build/classes @build/sources.txt
if [[ -d "src/main/resources" ]]; then cp -R src/main/resources/. build/classes/; fi
jar --create --file dist/SistemaEscolarPro.jar --main-class mx.sistemaescolarpro.Main -C build/classes .
echo "Compilación correcta: dist/SistemaEscolarPro.jar"
