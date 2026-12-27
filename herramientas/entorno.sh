# Lo que comparten los armados de las tres apps. Se usa asi:  . ../herramientas/entorno.sh
HE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"; RAIZ="$(dirname "$HE")"
unset JAVA_TOOL_OPTIONS
BT="$HE/sdk/build-tools"; AJ34="$HE/sdk/android-34.jar"; AJ36="$HE/sdk/android-36.jar"
for x in "$BT/aapt2" "$AJ34" "$AJ36" "$HE/iconos/regular"; do [ -e "$x" ] || { echo "Falta $x. Primero corre: herramientas/preparar.sh"; exit 1; }; done
for x in java javac keytool zip unzip python3; do command -v $x > /dev/null || { echo "Falta el programa $x (en Debian o Ubuntu: apt install openjdk-21-jdk-headless zip unzip python3)"; exit 1; }; done
# La firma original no esta en este repositorio, ni va a estar.
# Para una version que se instale ENCIMA de la que ya tiene la gente: FIRMA=ruta/orion.keystore CLAVE=ruta/keypass.txt ./build.sh ...
FIRMA="${FIRMA:-$HE/firma/orion.keystore}"; CLAVE="${CLAVE:-$HE/firma/keypass.txt}"
if [ ! -f "$FIRMA" ]; then
  FIRMA="$HE/firma/solo_para_probar.keystore"; CLAVE="$HE/firma/solo_para_probar.txt"; mkdir -p "$HE/firma"
  [ -f "$FIRMA" ] || { echo prueba33 > "$CLAVE"; keytool -genkeypair -keystore "$FIRMA" -storepass:file "$CLAVE" -alias prueba -keyalg RSA -keysize 2048 -validity 9000 -dname "CN=Solo para probar" 2> /dev/null; }
  echo "AVISO: no esta la firma original. Esta copia sirve para probar, pero no se instala encima de la oficial."
fi
firma() { java -jar "$BT/lib/apksigner.jar" sign --ks "$FIRMA" --ks-pass "file:$CLAVE" "$@" 2>&1 | grep -v "Picked up" || true; }
