#!/bin/sh
# Compila todo el proyecto en ./out (requiere JDK 17 o superior)
set -e
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
echo "Compilación lista."
