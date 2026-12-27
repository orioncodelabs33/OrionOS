#!/bin/bash
# preparar.sh : baja una sola vez lo necesario para compilar (unos 190 MB) y lo deja en herramientas/sdk. Se corre en Linux.
set -e; cd "$(dirname "$0")"; mkdir -p sdk _baja
baja() { # direccion, nombre, huella
  [ -f "_baja/$2" ] || { echo "bajando $2"; curl -fsSL --retry 3 -o "_baja/$2.n" "$1"; mv "_baja/$2.n" "_baja/$2"; }
  echo "$3  _baja/$2" | sha256sum -c --quiet - || { echo "$2 no es el archivo esperado: borralo de _baja y proba de nuevo"; exit 1; }
}
G=https://dl.google.com/android/repository
baja $G/build-tools_r37_linux.zip bt.zip 01af179347cbcd9c208b7f8171f7b21f6dd1d2f85bcd15e88caa51d5d7b86060
baja $G/platform-34-ext12_r01.zip p34.zip b8349ff89d0bc40d26c712dcc5eb36ee60f40e203d7589bd4599b9237e98329a
baja $G/platform-36_r02.zip p36.zip 37607369a28c5b640b3a7998868d45898ebcb777565a0e85f9acf36f29631d2e
[ -x sdk/build-tools/aapt2 ] || { rm -rf _baja/bt; unzip -q -o _baja/bt.zip -d _baja/bt; rm -rf sdk/build-tools; mv _baja/bt/*/ sdk/build-tools; rmdir _baja/bt; }
[ -f sdk/android-34.jar ] || unzip -q -p _baja/p34.zip '*/android.jar' > sdk/android-34.jar
[ -f sdk/android-36.jar ] || unzip -q -p _baja/p36.zip '*/android.jar' > sdk/android-36.jar
[ -d iconos/regular ] || { mkdir -p iconos; tar -xzf paquetes/phosphor-icons-core-2.1.1.tgz -C iconos --strip-components=2 package/assets; }
sdk/build-tools/aapt2 version 2>&1 | head -1; echo "listo: ya se puede compilar"
