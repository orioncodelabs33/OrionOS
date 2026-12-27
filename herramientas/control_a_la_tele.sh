#!/bin/bash
# control_a_la_tele.sh <version del control> : deja adentro de OrionOS (1_launcher) la pagina del control y la app que se baja con el codigo de la tele.
# Se usa cada vez que se arma una version nueva del control, antes de armar OrionOS. Ejemplo: herramientas/control_a_la_tele.sh 8.3
set -e; cd "$(dirname "$0")/.."; V=${1:?falta la version, por ejemplo 8.3}; C=2_control
A=apk/OrionRemote-$V.apk; [ -f "$A" ] || A=$C/OrionRemote-$V.apk; [ -f "$A" ] || { echo "no encuentro OrionRemote-$V.apk"; exit 1; }
[ -f "$C/assets/web/index.html" ] || python3 $C/web6/armar.py
rm -rf 1_launcher/assets/web; cp -r $C/assets/web 1_launcher/assets/web; rm -f 1_launcher/assets/web/intro.mp4   # el video de entrada queda solo en la app
cp "$A" 1_launcher/assets/OrionRemote.apk; du -sh 1_launcher/assets/web; ls -la 1_launcher/assets/OrionRemote.apk
