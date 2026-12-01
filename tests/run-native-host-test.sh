#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
jdk=$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")
g++ -std=c++17 -Wall -Wextra -shared -fPIC -I"$jdk/include" -I"$jdk/include/linux" app/src/main/cpp/engine.cpp -o "$tmp/libdsrecovery.so"
javac -d "$tmp" app/src/main/java/com/ds/recovery/NativeScanner.java tests/NativeIndexTest.java
java -Djava.library.path="$tmp" -cp "$tmp" com.ds.recovery.NativeIndexTest
