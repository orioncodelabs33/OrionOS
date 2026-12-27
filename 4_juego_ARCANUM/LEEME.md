# ARCANUM · código del juego (versión 2.0.5, la última)

Todo el juego: motor 3D, reglas, inteligencia del rival, menús, mando del celular y los programas que fabricaron los magos, las arenas, la música, los sonidos y la película.

| Carpeta | Qué tiene |
|---|---|
| `nucleo/src` | Reglas de la pelea (`Pelea`), rival de la TV (`Cerebro`) y los 99 hechizos (`Datos`) |
| `app/src` | Motor de dibujo, efectos, menús, historia, torneo, Crear mago y servidor del mando |
| `app/mando.html` | El mando que se abre en el celular |
| `app/android` | La parte de Android y `build.sh`, que arma el APK |
| `horno` | El renderizador propio de las arenas: trazado de rayos, materiales y cielos (`horno2.py`, `horno.ispc`, `mater.py`, `cielo2.py`) |
| `app/*.py` | Fabrican los demás datos: magos, pieles, texturas, retratos |
| `sonido`, `voz` | Sintetizador de música y efectos, y armado de las voces |
| `film`, `inicio`, `logo`, `motor` | La película, la animación de inicio y el logo |
| `pc` | Banco de pruebas: el mismo código corriendo en una PC con Linux |
| `doc` | El plan, la historia, los 33 y las reglas |

## Para compilar

1. Una sola vez: `herramientas/preparar.sh` (está en la carpeta principal del proyecto).
2. `cd app/android && ./build.sh 18 2.1` deja la app armada. Los datos ya fabricados (mallas, texturas, sonidos y películas) los saca solo de `apk/ARCANUM-2.0.5.apk`.
3. El número de versión tiene que subir siempre: la 2.0.5 es la 17.


