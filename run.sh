#!/usr/bin/env bash
set -e

if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVA="$JAVA_HOME/bin/java"
elif command -v java >/dev/null 2>&1 && java -version >/dev/null 2>&1; then
    JAVA="java"
else
    JDK_HOME=$(ls -d /Library/Java/JavaVirtualMachines/*.jdk/Contents/Home 2>/dev/null | tail -n 1)
    if [ -n "$JDK_HOME" ] && [ -x "$JDK_HOME/bin/java" ]; then
        JAVA="$JDK_HOME/bin/java"
    else
        echo "Error: Java Runtime tidak ditemukan."
        exit 1
    fi
fi

if [ ! -d "out" ] || [ ! -f "out/com/klinik/Main.class" ]; then
    bash build.sh
fi

echo "Menjalankan Aplikasi Klinik Sehat..."
"$JAVA" -cp "out:lib/*" com.klinik.Main
