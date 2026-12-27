# Cómo hablan el celular y la tele (OrionLink)

Todo pasa dentro del Wi-Fi de la casa, sin servidores de afuera. El código está en `1_launcher/src/…/LinkServer.java` (tele), `2_control_8.x/web6/3_enlace.js` (app) y `2_control_8.x/src/…/Enlace.java` (cuando la app no está en pantalla).

## Puertas

| Puerta | Para qué |
|---|---|
| TCP 33333 | Página web del control (`/`), la app para bajar (`/OrionRemote.apk`), los datos de la tele (`/info`) y el WebSocket con los mensajes |
| UDP 33334 | Buscar la tele: se manda `ORION_DISCOVER` y contesta con su nombre, dirección, puerta y versión |
| mDNS `_orionos._tcp` | Otra forma de encontrarla, por si el router tapa la anterior |
| TCP 8733 | ARCANUM: el mando del juego (lo abre el juego, no OrionOS) |

## Vincular

1. El celular manda `{"t":"hello","nombre":"…","token":"…"}`. Si el token vale, contesta `welcome` y el `state`.
2. Si no vale: `need_pair`. El celular manda `pair_request` y la tele muestra cuatro números durante dos minutos.
3. El celular manda `{"t":"pair","code":"1234"}`. Si coincide, recibe `paired` con un `token` que guarda para siempre.
4. `unpair` borra ese token de la tele.

Sin vincular no se acepta ningún otro mensaje. La tele guarda los tokens en la preferencia `link_tokens`.

## Forma de los mensajes

- Cada pedido lleva `t` (qué es) e `id` (un número). La respuesta trae `rid` con ese número: `{"t":"ok","rid":7,"data":…}` o `{"t":"error","rid":7,"msg":"…"}`.
- La tele manda sola `state` cuando algo cambia, y saluda cada 20 segundos. Si en 75 segundos no le llega nada, corta.
- Un mensaje no puede pasar de 64 KB: por eso las imágenes viajan en pedazos (`estilo.subir`).

## Control

| `t` | Datos | Qué hace |
|---|---|---|
| `state` | | Estado completo: notas, portapapeles, rutinas, lo que suena, modos, memoria, temperatura, audio y app abierta |
| `key` | `k` | Aprieta una tecla: `up` `down` `left` `right` `ok` `back` `home` `settings` `mute` `playpause` `rew` `ff` `notifications` `power_menu` `sleep` |
| `cursor` | `act`, `dx`, `dy` | Puntero en pantalla: `show`, `move`, `scroll`, `hide`. Cualquier otro valor toca donde está |
| `text` | `texto`, `enter` | Escribe en el campo que esté elegido en la tele |
| `volume` | `nivel` o `dir` | Pone el volumen en un porcentaje, o lo sube o baja un punto |
| `media` | `cmd` | `toggle`, `play`, `pause`, `next`, `prev` |
| `skip` | | Omite el anuncio de YouTube, o espera el botón hasta un minuto |
| `open` | `paquete` | Abre una app |
| `apps` | `iconos` | Lista de apps instaladas |
| `input` | `entrada` | Cambia de entrada: `hdmi1`, `hdmi2`… o la dirección completa |
| `pc` | | «Arrancar sistema»: animación y pasa a la entrada de la PC |
| `home` | | Vuelve al inicio de OrionOS |
| `desk` | `n` o `control` | Abre una sección (1 Inicio, 2 Red, 3 Sistema, 4 Apps, 5 App móvil, 6 Orión) o el Centro de control |
| `anim` | `cual` | Reproduce una animación: `intro`, `boot` o `arrancar` |
| `viaje` | | Abre o cierra el viaje espacial |
| `power` | `accion` | `menu` (menú de apagado) o `sleep` (reposo) |
| `mode` | `modo`, `on` o `valor` | `noche` (auto, on, off), `cine_auto`, `autoskip`, `voz`, `sonidos`, `animaciones`, `dev`, `invitado` |
| `sleep` | `min` | Apagado automático (0 lo cancela) |
| `limpiar` | | Limpia la caché de la tele |
| `info` | | Datos de Tele: hora, clima, memoria, espacio, Wi-Fi, tiempo encendida |
| `lan` | | Equipos de la red |
| `logs` | | Las últimas 40 líneas del registro |
| `macros`, `macro.run` | `id` | Rutinas de `launcher.json` |
| `notes`, `note.add`, `note.del`, `note.toggle` | `texto`, `tipo`, `id` | Notas y pendientes |
| `clip.set`, `clip.get` | `texto` | Portapapeles compartido |

En modo invitado se rechazan las órdenes a Orión, los cambios de diseño y la limpieza.

## Orión

| `t` | Datos | Qué hace |
|---|---|---|
| `ia.orden` | `texto` | Le da una orden. Contesta con lo que dijo, las acciones que hizo y si salió bien |
| `ia.charla` | `msgs` | Conversa sin tocar la tele |
| `ia.escucha` | `on` | Avisa que la persona está hablando: la esfera escucha y la tele baja el volumen |
| `ia.nivel` | `v` (0 a 1) | Volumen del micrófono, varias veces por segundo, para mover la esfera. No tiene respuesta |
| `ia.callar` | | Corta la voz |
| `ia.hist`, `ia.estado`, `ia.voz` | | Historial de la charla, estado de los nodos y voz en uso |
| `ia.clave` | `prov`, `cifrada`, `ts` | Carga o borra una llave. Viaja cifrada |
| `ia.agregar` | `cifrada`, `prov`, `lugar` | Carga una llave y se fija sola de qué servicio es; si duda, contesta `elegir` |
| `ia.copiar` | | Entrega las llaves cifradas, para que el celular y la tele tengan las mismas |
| `ia.probar`, `ia.modelo`, `ia.principal` | `prov`, `modelo` | Prueba una llave, elige modelo y elige cuál va primero |
| `ia.quitar` | `nombre` | Borra un dibujo |

Las llaves se cifran con AES‑GCM. La clave del cifrado es el SHA‑256 de `orion-claves|` más el token de vinculación (`Cifra.java`), así que solo ese celular y esa tele las pueden leer.

## Personalizar

| `t` | Datos | Qué hace |
|---|---|---|
| `estilo` | | El diseño completo y lo que hace falta para la vista previa |
| `estilo.poner` | `c` | Cambia valores sueltos; `null` vuelve al de fábrica |
| `estilo.barra` | `l` | La barra de apps, en orden (1 a 24) |
| `estilo.inicio` | `k`, `v` | Nombre, reloj grande, saludo, fecha y datos chicos |
| `estilo.subir` | `sid`, `i`, `n`, `d`, `uso` | Manda una imagen en pedazos (tope 6 MB). `uso`: `fondo`, `marco` o `icono:<paquete>` |
| `estilo.foto`, `estilo.foto.borrar` | `f` | Ve o borra una foto guardada |
| `estilo.app` | `p`, `c` | Nombre, ícono o esconder una app |
| `estilo.tema`, `estilo.guardar`, `estilo.borrar` | `n`, `e` | Pone, guarda o borra un tema |
| `estilo.crear` | `pedido` | Le pide un tema a Orión |
| `estilo.fabrica` | | Vuelve al diseño original |

## Desde una computadora, por ADB

`IaReceiver` acepta órdenes que solo puede mandar ADB (piden el permiso DUMP):

```
adb shell am broadcast -n com.orioncodelabs.boot/.IaReceiver -a com.orioncodelabs.boot.IA_ORDEN --es texto "poné música"
```

| Acción | Para qué |
|---|---|
| `IA_ORDEN` | Una orden escrita |
| `IA_ESTADO`, `IA_REGISTRO` | Estado de los nodos y registro completo |
| `IA_VER` | Qué está viendo Orión en la pantalla |
| `IA_VIAJE` | Abre el viaje espacial (`--ez cerrar true` lo cierra) |
| `IA_VOLUMEN` | `--ei nivel 10` |
| `IA_ORBE` | `--ez medir true` mide la esfera |
| `IA_FICHA` | Crea un celular de mentira para probar el control desde la PC |
| `IA_CLAVE`, `IA_PRINCIPAL`, `IA_VOZ`, `IA_OIR`, `IA_GRABAR` | Cargar una llave, elegir el nodo principal, y probar voz y oído |
| `RESET_PIN` (receptor `.ResetReceiver`) | Borra el PIN y sale del modo invitado |
