#!/bin/bash
cd "$(dirname "$0")"
echo "Iniciando Sistema Escolar Pro 3.5.0..."
exec java -Djava.awt.headless=false -Xms64m -Xmx512m -jar "dist/SistemaEscolarPro.jar"
