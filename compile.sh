#!/usr/bin/env bash
# Compiles every .java file under src/ into out/.
set -e

FX=lib/javafx-sdk-17.0.6/lib
H2=lib/h2-2.2.224.jar

rm -rf out
mkdir -p out

javac --module-path "$FX" --add-modules javafx.controls \
-cp "$H2" \
-d out \
$(find src -name "*.java")

echo "Compiled into out/"
