#!/bin/bash
# build.sh codigo version
set -e; cd "$(dirname "$0")"; . ../../../herramientas/entorno.sh; AJ=$AJ34; P0=../../../apk/ARCANUM-2.0.5.apk
# los datos ya fabricados (magos, arenas, sonidos y peliculas) salen de la app terminada, que es un zip
[ -d assets ] || unzip -q $P0 'assets/*' -d .; [ -d lib ] || unzip -q $P0 'lib/*' -d .
VC=${1:-1}; VN=${2:-1.0}; PR=$3; MA=AndroidManifest.xml; RE=
# con "prueba" sale una app aparte, sin icono, para medir en la TV sin tocar la instalada
if [ "$PR" = prueba ]; then sed "s/<category[^>]*LAUNCHER[^>]*>//g;s/android:label=\"ARCANUM\"/android:label=\"ARCANUM prueba\"/" AndroidManifest.xml > /tmp/AndroidManifest.xml; MA=/tmp/AndroidManifest.xml; RE="--rename-manifest-package com.orioncodelabs.arcanum.prueba"; fi
rm -rf gen classes compiled.zip base.apk aligned.apk classes.dex; mkdir -p classes
$BT/aapt2 compile --dir res -o compiled.zip
$BT/aapt2 link -I $AJ --manifest $MA $RE -A assets -o base.apk compiled.zip --java gen --min-sdk-version 28 --target-sdk-version 34 --version-code $VC --version-name $VN -0 mp4 -0 ogg
F=$(find gen src ../src/arcanum ../../nucleo/src/arcanum/{Datos,Pelea,Artes,Cerebro}.java -name '*.java' ! -name 'Prueba*')
if ! javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath $AJ:$BT/core-lambda-stubs.jar -d classes $F > javac.log 2>&1; then grep -v "Picked up\|warning: \[options\]" javac.log | head -40; echo "JAVAC FALLO"; exit 1; fi
java -cp $BT/lib/d8.jar com.android.tools.r8.D8 --lib $AJ --min-api 28 --release --output . $(find classes -name '*.class') 2>&1 | grep -v Picked || true
zip -q -9 -j base.apk classes.dex; zip -q -9 -r base.apk lib
$BT/zipalign -p -f 4 base.apk aligned.apk
firma --out ARCANUM-$VN.apk aligned.apk
rm -rf gen classes compiled.zip classes.dex base.apk aligned.apk ARCANUM-$VN.apk.idsig javac.log; ls -la ARCANUM-$VN.apk | awk '{print $5,$9}'; sha256sum ARCANUM-$VN.apk
