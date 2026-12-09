#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if ! command -v java >/dev/null 2>&1; then
  echo "No se encontro Java. Instala Java 17 o posterior."
  echo "Ubuntu/Debian: sudo apt update && sudo apt install openjdk-17-jre"
  exit 1
fi
JAVA_MAJOR="$(java -XshowSettings:properties -version 2>&1 | awk -F'= ' '/java.specification.version/ {print $2; exit}')"
if [[ -z "$JAVA_MAJOR" ]]; then
  JAVA_MAJOR="$(java -version 2>&1 | sed -n '1s/.*version "\([0-9]*\).*/\1/p')"
fi
if [[ -z "$JAVA_MAJOR" || "$JAVA_MAJOR" -lt 17 ]]; then
  echo "Se requiere Java 17 o posterior. Version detectada: ${JAVA_MAJOR:-desconocida}"
  exit 1
fi
if [[ ! -f "dist/SistemaEscolarPro.jar" ]]; then
  echo "No se encontro dist/SistemaEscolarPro.jar. Ejecuta ./BUILD_UNIX.sh."
  exit 1
fi
echo "Iniciando Sistema Escolar Pro 3.5.0 con Java $JAVA_MAJOR..."
exec java -Djava.awt.headless=false -Dsun.java2d.opengl=false -Xms64m -Xmx512m -jar "dist/SistemaEscolarPro.jar"
