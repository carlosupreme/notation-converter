#!/usr/bin/env bash
set -e
ROOT="$(cd "$(dirname "$0")" && pwd)"
[ ! -d "$ROOT/out" ] && bash "$ROOT/compile.sh"
echo "🚀 Ejecutando Conversor de Notación..."
java -cp "$ROOT/out" com.converter.App
