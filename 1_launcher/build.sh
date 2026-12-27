#!/bin/bash
# build.sh <numero> <version> : arma OrionOS, la app de la tele. Ejemplo: ./build.sh 85 8.7
set -e; cd "$(dirname "$0")"; . ../herramientas/entorno.sh; AJ=$AJ34
VC=${1:-84}; VN=${2:-8.6}
rm -rf gen classes compiled.zip base.apk aligned.apk classes.dex
$BT/aapt2 compile --dir res -o compiled.zip
$BT/aapt2 link -I $AJ --manifest AndroidManifest.xml -A assets -o base.apk compiled.zip --java gen --min-sdk-version 25 --target-sdk-version 34 --version-code $VC --version-name $VN -0 mp4 -0 ttf -0 png
mkdir -p classes
javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath $AJ -d classes $(find gen src compartido -name '*.java') > javac.log 2>&1 || { grep -v "Picked up\|warning: \[options\]" javac.log | head -40; echo "NO COMPILA"; exit 1; }
java -cp $BT/lib/d8.jar com.android.tools.r8.D8 --lib $AJ --min-api 25 --release --output . $(find classes -name '*.class') 2>&1 | grep -v "Picked up" || true
zip -q -j base.apk classes.dex; $BT/zipalign -p -f 4 base.apk aligned.apk
firma --out OrionOS-$VN.apk aligned.apk
rm -rf gen classes compiled.zip base.apk aligned.apk classes.dex javac.log *.idsig; ls -la OrionOS-$VN.apk; sha256sum OrionOS-$VN.apk
