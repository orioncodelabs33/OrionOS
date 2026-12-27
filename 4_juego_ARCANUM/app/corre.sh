#!/bin/bash
# compila el juego para la PC
cd /orion/juego && mkdir -p pc/bin && javac -nowarn -d pc/bin pc/src/android/opengl/GLES30.java nucleo/src/arcanum/{Datos,Pelea,Artes,Cerebro}.java app/src/arcanum/*.java pc/src/pc/*.java 2>&1 | grep -v "Picked\|^Note"
