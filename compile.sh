#!/usr/bin/env bash
set -e
ROOT="$(cd "$(dirname "$0")" && pwd)"
echo "📦 Compilando Conversor de Notación..."
mkdir -p "$ROOT/out"
SOURCES=$(find "$ROOT/src" -name "*.java")
javac -d "$ROOT/out" -sourcepath "$ROOT/src" $SOURCES
echo "✅ Compilación exitosa → $ROOT/out"
