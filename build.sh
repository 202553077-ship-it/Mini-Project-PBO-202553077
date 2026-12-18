#!/usr/bin/env bash
set -e

# Deteksi JDK (fallback ke /Library/Java/JavaVirtualMachines jika JAVA_HOME belum diset)
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
    JAVAC="$JAVA_HOME/bin/javac"
elif command -v javac >/dev/null 2>&1 && javac -version >/dev/null 2>&1; then
    JAVAC="javac"
else
    JDK_HOME=$(ls -d /Library/Java/JavaVirtualMachines/*.jdk/Contents/Home 2>/dev/null | tail -n 1)
    if [ -n "$JDK_HOME" ] && [ -x "$JDK_HOME/bin/javac" ]; then
        JAVAC="$JDK_HOME/bin/javac"
    else
        echo "Error: JDK (javac) tidak ditemukan. Pastikan JDK terpasang."
        exit 1
    fi
fi

mkdir -p out
echo "Mengompilasi source Java..."
find src -name "*.java" > out/sources.txt
"$JAVAC" -encoding UTF-8 -cp "lib/*" -d out @out/sources.txt
rm -f out/sources.txt
echo "Kompilasi selesai! Output berada di folder out/"
