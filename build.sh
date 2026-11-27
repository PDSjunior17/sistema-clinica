#!/usr/bin/env bash
# Compila o projeto em out/
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name '*.java')
echo "Compilado em out/"
