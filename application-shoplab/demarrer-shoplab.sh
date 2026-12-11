#!/bin/sh
# Démarre ShopLab sur http://localhost:8765 (autre port : ./demarrer-shoplab.sh 9000)
cd "$(dirname "$0")"
exec java -jar shoplab.jar "$@"
