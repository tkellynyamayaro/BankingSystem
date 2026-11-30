#!/usr/bin/env bash
# Starts the application. Open the desktop on port 6080 first.
set -e

export DISPLAY=${DISPLAY:-:1}

FX=lib/javafx-sdk-17.0.6/lib
H2=lib/h2-2.2.224.jar

java --module-path "$FX" --add-modules javafx.controls \
-cp "out:$H2" \
view.MainApp
