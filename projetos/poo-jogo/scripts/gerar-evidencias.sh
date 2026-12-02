#!/bin/sh
# Roda os testes com o Maven e copia as evidências para docs/evidencias
# (log, relatórios do Surefire e cobertura do JaCoCo). Uso, na pasta projetos/poo-jogo:
#   sh scripts/gerar-evidencias.sh
set -e
destino=docs/evidencias
mkdir -p "$destino"
mvn -B clean test 2>&1 | tee "$destino/mvn-test.log"
rm -rf "$destino/surefire" "$destino/jacoco"
cp -r target/surefire-reports "$destino/surefire"
cp -r target/site/jacoco "$destino/jacoco"
echo "Evidências em $destino (cobertura: $destino/jacoco/index.html)"
