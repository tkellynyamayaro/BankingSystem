#!/usr/bin/env bash
# Runs the integration test. Compile first with ./compile.sh
set -e

H2=lib/h2-2.2.224.jar

java -cp "out:$H2" IntegrationTest
