@echo off
REM Demarre ShopLab sur http://localhost:8765 (autre port : demarrer-shoplab.bat 9000)
cd /d "%~dp0"
title ShopLab - laisser cette fenetre ouverte
java -jar shoplab.jar %*
pause
