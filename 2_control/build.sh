#!/bin/bash
# build.sh <numero> <version> : arma OrionOS Remote, la app del celular. Ejemplo: ./build.sh 21 8.4
set -e; cd "$(dirname "$0")"; . ../herramientas/entorno.sh; AJ=$AJ36
VC=${1:-20}; VN=${2:-8.3}
# primero junta la interfaz (web6) en assets/web
python3 web6/armar.py
rm -rf gen classes compiled.zip base.apk aligned.apk classes.dex
$BT/aapt2 compile --dir res -o compiled.zip
$BT/aapt2 link -I $AJ --manifest AndroidManifest.xml -A assets -o base.apk compiled.zip --java gen --min-sdk-version 28 --target-sdk-version 36 --version-code $VC --version-name $VN -0 mp4 -0 ttf -0 png
mkdir -p classes
javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath $AJ -d classes $(find gen src compartido -name '*.java') > javac.log 2>&1 || { grep -v "Picked up\|warning: \[options\]" javac.log | head -40; echo "NO COMPILA"; exit 1; }
java -cp $BT/lib/d8.jar com.android.tools.r8.D8 --lib $AJ --min-api 28 --release --output . $(find classes -name '*.class') 2>&1 | grep -v "Picked up" || true
zip -q -j base.apk classes.dex; $BT/zipalign -p -f 4 base.apk aligned.apk
firma --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true --out OrionRemote-$VN.apk aligned.apk
rm -rf gen classes compiled.zip base.apk aligned.apk classes.dex javac.log *.idsig; ls -la OrionRemote-$VN.apk; sha256sum OrionRemote-$VN.apk
