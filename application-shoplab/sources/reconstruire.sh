#!/bin/sh
# Reconstruit shoplab.jar à partir des sources (facultatif : le jar est déjà fourni). JDK 17+ requis.
set -e
cd "$(dirname "$0")"
rm -rf build && mkdir -p build/shoplab
javac --release 17 -encoding UTF-8 -d build java/fr/formation/shoplab/ShopLabServer.java
cp -r web/* build/shoplab/
jar --create --file ../shoplab.jar --main-class fr.formation.shoplab.ShopLabServer -C build .
rm -rf build
echo "shoplab.jar reconstruit"
