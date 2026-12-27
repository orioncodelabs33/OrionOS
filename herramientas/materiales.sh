#!/bin/bash
# materiales.sh : si solo tenes el zip liviano, repone los materiales pesados sacandolos de las apps terminadas (una APK es un zip).
# Antes: dejar en apk/ las que esten en apk/HUELLAS.txt. No pisa nada que ya exista.
set -e; cd "$(dirname "$0")/.."
# del instalador publicado salen tambien OrionOS y ARCANUM
I=apk/OrionOS-Instalador-1.3.apk; [ -f "$I" ] || { [ -f apk/OrionOS-Instalador.apk ] && cp apk/OrionOS-Instalador.apk "$I"; } || true; [ -f apk/OrionRemote-8.3.apk ] || { [ -f apk/OrionRemote.apk ] && cp apk/OrionRemote.apk apk/OrionRemote-8.3.apk; } || true
if [ -f "$I" ]; then for x in orion:OrionOS-8.6 arcanum:ARCANUM-2.0.5; do [ -f "apk/${x#*:}.apk" ] || unzip -q -p "$I" "assets/apk/${x%%:*}.apk" > "apk/${x#*:}.apk"; done; fi
saca() { # app, que, a donde
  [ -f "apk/$1" ] || { echo "falta apk/$1"; return 0; }; unzip -q -n "apk/$1" "$2" -d "$3" && echo "$1: $2 -> $3"; }
saca OrionOS-8.6.apk 'res/raw/*' 1_launcher; saca OrionOS-8.6.apk 'assets/OrionRemote.apk' 1_launcher
saca OrionRemote-8.3.apk 'assets/web/intro.mp4' 2_control
saca OrionOS-Instalador-1.3.apk 'assets/guia/*' 3_instalador; saca OrionOS-Instalador-1.3.apk 'assets/voz/*' 3_instalador
[ -f 3_instalador/libs/conscrypt-android-2.10.0.aar ] || { mkdir -p 3_instalador/libs; curl -fsSL -o 3_instalador/libs/conscrypt-android-2.10.0.aar https://repo1.maven.org/maven2/org/conscrypt/conscrypt-android/2.10.0/conscrypt-android-2.10.0.aar && echo "conscrypt bajado"; }
[ -f herramientas/paquetes/phosphor-icons-core-2.1.1.tgz ] || { mkdir -p herramientas/paquetes; curl -fsSL -o herramientas/paquetes/phosphor-icons-core-2.1.1.tgz https://registry.npmjs.org/@phosphor-icons/core/-/core-2.1.1.tgz && echo "iconos bajados"; }
