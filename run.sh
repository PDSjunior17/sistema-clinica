#!/usr/bin/env bash
# Compila e executa o sistema
set -e
cd "$(dirname "$0")"
./build.sh
java --enable-native-access=ALL-UNNAMED -Djava.io.tmpdir="${TMPDIR:-/tmp}" -cp "out:lib/*" clinica.Main
