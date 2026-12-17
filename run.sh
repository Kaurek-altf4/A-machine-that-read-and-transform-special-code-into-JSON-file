#!/bin/bash

set -e

mkdir -p build

echo "1. Компиляция исходников..."
javac -d build src/*.java
echo "   Успешно скомпилировано!"

echo "2. Запуск..."

java -cp build ConfigTool "$@"
