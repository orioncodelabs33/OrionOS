#!/bin/bash
# build.sh <numero> <version> [prueba] : arma el instalador. Ejemplo: ./build.sh 18 1.4 Los APK de la tele y las animaciones van sin comprimir, para mandarlos directo.
set -e; cd "$(dirname "$0")"; . ../herramientas/entorno.sh; AJ=$AJ36; VC=${1:-17}; VN=${2:-1.3}; AS=assets; MO=; python3 web/armar.py
# lo que instala en la tele sale de la carpeta apk/. Para llevar otra version: cambiar estos dos nombres, y Motor.version() en src
mkdir -p assets/apk; cp -u ../apk/OrionOS-8.6.apk assets/apk/orion.apk; cp -u ../apk/ARCANUM-2.0.5.apk assets/apk/arcanum.apk
if [ "$3" = prueba ]; then AS=/tmp/assets_p; MO=--debug-mode; rm -rf $AS; cp -rl assets $AS; rm -f $AS/apk/arcanum.apk; [ -f /tmp/t_chico.mp4 ] && { rm -f $AS/guia/t.mp4; cp /tmp/t_chico.mp4 $AS/guia/t.mp4; }; [ -d /tmp/chicos ] && for c in /tmp/chicos/*.mp4; do rm -f $AS/guia/$(basename $c); cp $c $AS/guia/; done; VN=$VN-prueba; fi
rm -rf gen classes compiled.zip base.apk aligned.apk classes*.dex jni; mkdir -p classes jni libs/x
[ -f libs/x/classes.jar ] || unzip -q -o libs/conscrypt-android-2.10.0.aar -d libs/x
$BT/aapt2 compile --dir res -o compiled.zip
$BT/aapt2 link -I $AJ $MO --manifest AndroidManifest.xml -A $AS -o base.apk compiled.zip --java gen --min-sdk-version 26 --target-sdk-version 36 --version-code $VC --version-name $VN -0 mp4 -0 mp3 -0 apk -0 png -0 webp -0 jpg -0 woff2
javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath $AJ -cp libs/x/classes.jar -d classes $(find gen src -name '*.java') > javac.log 2>&1 || { grep -v "warning: \[options\]" javac.log | head -40; echo "JAVAC FALLO"; exit 1; }
java -cp $BT/lib/d8.jar com.android.tools.r8.D8 --lib $AJ --min-api 26 --release --output . $(find classes -name '*.class') libs/x/classes.jar > d8.log 2>&1 || { grep -v "^Info\|Missing class" d8.log | head -30; echo "D8 FALLO"; exit 1; }
# los celulares usan ARM; las de PC (x86) van solo en la version de prueba, para los celulares virtuales
AB="arm64-v8a armeabi-v7a"; [ "$3" = prueba ] && AB="$AB x86 x86_64"
for a in $AB; do mkdir -p jni/lib/$a; cp libs/x/jni/$a/libconscrypt_jni.so jni/lib/$a/; done
zip -q -j base.apk classes*.dex; (cd jni && zip -q -0 -r ../base.apk lib); $BT/zipalign -P 16 -f 4 base.apk aligned.apk
firma --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled true --out OrionOS-Instalador-$VN.apk aligned.apk; rm -rf base.apk aligned.apk compiled.zip classes*.dex classes gen jni *.idsig javac.log d8.log; ls -la OrionOS-Instalador-$VN.apk
