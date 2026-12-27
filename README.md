<p align="center"><img src="web/tapa.jpg" alt="OrionOS: un inicio nuevo para la tele que ya tiene" width="100%"></p>

# OrionOS

Un inicio nuevo para Android TV, Google TV, Fire TV y TV Box. Sin publicidad, con el celular como control y con Orión, un asistente al que se le habla como a una persona.

**Web oficial: [orioncodelabs33.github.io/OrionOS](https://orioncodelabs33.github.io/OrionOS/)**

| Descarga | Para qué | |
|---|---|---|
| [OrionOS Instalador](https://github.com/orioncodelabs33/OrionOS/releases/latest/download/OrionOS-Instalador.apk) | Va en el celular. Instala OrionOS en la tele por Wi‑Fi, con la guía hablada | Android 8 o más nuevo |
| [OriónOS Remote](https://orioncodelabs33.github.io/OrionOS/remote/) | El control, en el celular | Android 9 o más nuevo |
| [Todas las versiones](https://github.com/orioncodelabs33/OrionOS/releases) | Cada archivo publicado, con su huella | |

## Qué es

- **OrionOS** (`1_launcher`): la pantalla de inicio de la tele. Reloj, clima, notas, red, aplicaciones, temas, modos, PIN, YouTube por voz, el viaje espacial de protector y el servidor que habla con el celular.
- **OriónOS Remote** (`2_control`): flechas, cursor, teclado, volumen, aplicaciones, personalización y Orión.
- **OrionOS Instalador** (`3_instalador`): encuentra la tele, la vincula, copia OrionOS, prueba 60 segundos y sabe volver todo atrás.
- **Orión IA** (`compartido`, dentro de las dos primeras): entiende lo que se le pide y lo convierte en acciones de una lista cerrada. Nunca ejecuta comandos ni programas.
- **ARCANUM** (`4_juego_ARCANUM`): el juego de peleas de magia. El celular es el mando.

Todo está escrito en Java y JavaScript, sin bibliotecas grandes ni servicios propios: no hay ningún servidor nuestro en el medio.

## Qué puede comprobar

- **No toca el sistema.** Sin root, sin cambiar el arranque y sin borrar aplicaciones de fábrica. El inicio original queda atrás, esperando.
- **Se deshace.** El instalador anota cómo estaba cada ajuste y lo restaura con un botón.
- **No junta datos.** No hay cuentas, publicidad ni estadísticas. El detalle está en [Privacidad y permisos](https://orioncodelabs33.github.io/OrionOS/privacidad/).
- **El archivo es el original.** Cada versión publica su huella SHA‑256. Para comprobarla en una computadora:

```
sha256sum OrionOS-Instalador.apk        # Linux
certutil -hashfile OrionOS-Instalador.apk SHA256     # Windows
```

El certificado con el que se firman todas las aplicaciones es siempre el mismo:

```
5e5781aa6d9a8c4a98c61a983e075c965ce3792c10797c6833d89bc7469f1105
```

## Documentación

| | |
|---|---|
| [Cómo está armado](docs/0_como_esta_armado.md) | Las partes, cómo se hablan y por qué se hizo así |
| [Clases](docs/1_clases.md) | Qué hace cada archivo |
| [Acciones de Orión](docs/2_acciones_de_orion.md) | Todo lo que puede hacer, y lo que nunca |
| [Protocolo](docs/3_protocolo.md) | Los mensajes entre el celular y la tele |
| [Frases grabadas](docs/4_frases_grabadas.md) | La voz de Orión, frase por frase |
| [Versiones](docs/5_versiones.md) | Qué trajo cada una |
| [Manual](https://orioncodelabs33.github.io/OrionOS/manual/) | Cómo se usa, para cualquiera |

## Compilar

En Linux, con Java 21, Python 3, `zip` y `unzip`. No usa Gradle.

```
herramientas/preparar.sh                       # una sola vez: baja lo necesario para compilar
cd 1_launcher && ./build.sh 85 8.7             # número y versión
cd ../2_control && ./build.sh 21 8.4
cd ../3_instalador && ./build.sh 18 1.4
```

Los videos y las voces pesan mucho para un repositorio. Se reponen desde las aplicaciones terminadas: deje las APK en `apk/` y corra `herramientas/materiales.sh`.

La firma original no está acá, ni va a estar. Lo que usted compile sirve para probar, y no se instala encima de la versión oficial.

## Si algo no anda

[Cuéntenos acá](https://github.com/orioncodelabs33/OrionOS/issues/new/choose): qué tele tiene, qué versión de Android y qué pasó. No pegue llaves, contraseñas ni la dirección de su red.

## Licencia y créditos

El código se publica para que cualquiera pueda leerlo y revisarlo. Los derechos son de OrionCodeLabs33: vea [LICENCIA](LICENCIA.md). Lo que hicieron otros está en [Créditos](CREDITOS.md).

OrionOS no tiene relación con Google, Amazon, Samsung, LG ni Roku.
