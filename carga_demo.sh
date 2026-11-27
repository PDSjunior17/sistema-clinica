#!/usr/bin/env bash
# Preenche um banco de TESTE (teste_carga/clinica.db) com dados fictícios e mede tempos.
# Uso: ./carga_demo.sh [pacientes] [medicos] [consultas]   (padrão: 1000 30 3000)
set -e
cd "$(dirname "$0")"
./build.sh
javac -encoding UTF-8 -cp "out:lib/*" -d out tools/CargaDemo.java
mkdir -p teste_carga
cd teste_carga
java --enable-native-access=ALL-UNNAMED -Djava.io.tmpdir="${TMPDIR:-/tmp}" -cp "../out:../lib/*" CargaDemo "$@"
