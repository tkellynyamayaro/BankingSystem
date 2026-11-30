#!/usr/bin/env bash
# Downloads the two libraries the project needs into lib/.
set -e

FX_VERSION=17.0.6
H2_VERSION=2.2.224

mkdir -p lib
cd lib

if [ ! -d "javafx-sdk-$FX_VERSION" ]; then
echo "Downloading JavaFX $FX_VERSION ..."
curl -fLO "https://download2.gluonhq.com/openjfx/$FX_VERSION/openjfx-${FX_VERSION}_linux-x64_bin-sdk.zip"
unzip -q "openjfx-${FX_VERSION}_linux-x64_bin-sdk.zip"
rm "openjfx-${FX_VERSION}_linux-x64_bin-sdk.zip"
fi

if [ ! -f "h2-$H2_VERSION.jar" ]; then
echo "Downloading H2 $H2_VERSION ..."
curl -fLO "https://repo1.maven.org/maven2/com/h2database/h2/$H2_VERSION/h2-$H2_VERSION.jar"
fi

echo
echo "lib/ now holds:"
ls -1
