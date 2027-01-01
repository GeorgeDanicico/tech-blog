#!/usr/bin/env bash
# Builds each module into its own JAR, then runs the same app with different classpaths.
set -euo pipefail
cd "$(dirname "$0")"
rm -rf out
mkdir -p out

javac -d out/api exporter-api/demo/api/*.java
# The app and the providers compile against the API only, never against each other.
javac -cp out/api -d out/app app/demo/app/*.java
javac -cp out/api -d out/csv exporter-csv/demo/csv/*.java
javac -cp out/api -d out/json exporter-json/demo/json/*.java

jar --create --file out/api.jar -C out/api .
jar --create --file out/app.jar -C out/app .
jar --create --file out/csv.jar -C out/csv . -C exporter-csv META-INF/services
jar --create --file out/json.jar -C out/json . -C exporter-json META-INF/services
# Same CSV class, but without its META-INF/services file.
jar --create --file out/csv-unregistered.jar -C out/csv .

run() {
  echo
  echo "=== $1"
  java -cp "$2" demo.app.Main
}

base=out/app.jar:out/api.jar
run "1. no providers" "$base"
run "2. csv" "$base:out/csv.jar"
run "3. csv + json" "$base:out/csv.jar:out/json.jar"
run "4. csv without its registration file" "$base:out/csv-unregistered.jar"
