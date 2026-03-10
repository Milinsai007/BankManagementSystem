#!/usr/bin/env bash
# ── compile_and_run.sh ─────────────────────────────────────────────────────
# Usage:  bash compile_and_run.sh
# Requires Java 17+ (uses pattern matching instanceof)

set -e

SRC_DIR="src"
OUT_DIR="out"

echo "========================================"
echo "  Compiling Banking Management System  "
echo "========================================"

mkdir -p "$OUT_DIR"

# Collect all .java files
SOURCES=$(find "$SRC_DIR" -name "*.java")

javac -d "$OUT_DIR" -sourcepath "$SRC_DIR" $SOURCES
echo "  ✔  Compilation successful!"
echo ""
echo "  Starting application..."
echo ""

java -cp "$OUT_DIR" Main
