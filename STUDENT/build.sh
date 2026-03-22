#!/bin/bash
# ============================================================
#  Student Financial Aid Manager — Build & Run Script
#  Requirements: JDK 11+, MySQL Connector/J JAR in ./lib/
# ============================================================

SRC="src/main/java"
OUT="out"
LIB="lib/mysql-connector-j-8.x.x.jar"
MAIN="com.university.aid.Main"

echo ""
echo "============================================================"
echo "  Building Student Financial Aid Manager..."
echo "============================================================"

mkdir -p "$OUT"

# Find and compile all .java files
find "$SRC" -name "*.java" > sources.txt
javac -cp "$LIB" -d "$OUT" @sources.txt

if [ $? -ne 0 ]; then
    echo "[ERROR] Compilation failed."
    rm sources.txt
    exit 1
fi

rm sources.txt
echo "[OK] Compilation successful."
echo ""
echo "============================================================"
echo "  Launching application..."
echo "============================================================"
echo ""

java -cp "$OUT:$LIB" $MAIN
