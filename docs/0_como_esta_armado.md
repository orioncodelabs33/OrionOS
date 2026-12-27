# Cómo está armado OrionOS

Las partes, cómo se hablan entre ellas y por qué se hizo así. Los nombres entre paréntesis son archivos del código.

## 1. El launcher: OrionOS 8.6

Java puro, sin Gradle ni bibliotecas: 66 clases en `1_launcher/src/com/orioncodelabs/boot/`, más las 5 de Orión IA en `compartido/`. Todo corre en un solo proceso. La lista completa está en `docs/1_clases.md`.

### 1.1 Cómo se vuelve la pantalla de inicio

Dos caminos a la vez, para que ande en cualquier tele:

1. **Inicio de Android.** `LauncherActivity` se declara como HOME. El instalador lo elige con `cmd package set-home-activity` y, desde Android 10, también con el rol HOME.
2. **Servicio de accesibilidad.** `OrionAccessService` ve la tecla Inicio y, si aparece el inicio de fábrica, pone una cortina y trae OrionOS. Es lo que lo hace andar en teles que no dejan cambiar el inicio.

El inicio de fábrica nunca se desactiva. Si OrionOS falla tres veces en tres minutos, `Guardia` lo pone en pausa diez minutos y la tele vuelve sola a su inicio original. El último error queda en `ultimo_error.txt`, en la carpeta de la app.

### 1.2 Qué pasa al prender

1. Android abre `LauncherActivity` incluso antes de desbloquear los datos (`directBootAware`).
2. `Telon` tapa todo y muestra la animación (`intro.mp4`, con el sonido aparte en `intro_son.wav`). `Cine` la reproduce pareja aunque la tele esté ocupada: lee con seis segundos de ventaja y cada cuadro sale con su hora exacta.
3. Atrás se arma el inicio. Cuando la animación termina, ya está listo.
4. Recién después arranca lo pesado: el servidor del celular, la red, los dibujos guardados.

OK, Atrás o Inicio saltan la animación.

**Al volver del reposo también va completa.** Casi ninguna tele se apaga del todo: el botón la deja en reposo. Por eso, cuando la pantalla se vuelve a encender, `OrionAccessService` llama a `Telon.alDespertar()`, que espera a que el panel esté encendido y 0,9 segundos más, para no perder el principio. Lo mismo pasa si la tele arrancó con la pantalla apagada (después de un corte de luz) o si el servicio se reinició durante el reposo. Hasta la 8.4.1, desde el reposo salía solo la bienvenida (los últimos 11 segundos): hoy eso queda para quien le pide a Orión que saque la animación.

### 1.3 Las secciones

| N.º | Sección | Clase | Qué muestra |
|---|---|---|---|
| 1 | Inicio | `DeskHome` | Hora, saludo, hasta cuatro widgets, la constelación y la barra de apps |
| 2 | Red | `DeskNet` | Wi-Fi, tráfico, latencia y equipos de la casa. OK sobre uno abre su detalle |
| 3 | Sistema | `DeskSys` | Temperatura, memoria, espacio, lo conectado y consola |
| 4 | Apps | `DeskApps` | Todas las apps. Mantener OK bloquea una con PIN |
| 5 | App móvil | `DeskApp` | Los dos códigos para bajar el control (por el Wi-Fi de casa y desde la web), ARCANUM y «También creamos» |
| 6 | Orión | `DeskOrion` | La esfera a pantalla completa y el panel de datos reales |

Los números del control cambian de sección y MENÚ abre el **Centro de control** (`ControlCenter`): volumen, modos, apagado automático, PIN, invitado, vincular celular, limpiar y Primeros pasos.

Otros paneles: Continuar viendo (`SeguirSheet`), notas (`NotesSheet`), llaves (`ClavesSheet`), detalle de un equipo (`DeviceSheet`) y Primeros pasos (`Primeros`), que en una tele nueva se abre solo y marca cada paso cuando ya está hecho.

### 1.4 Lo que hace aparte del inicio

- **Modo cine** (automático): con una app de video, OrionOS se duerme y libera memoria.
- **Modo noche**: filtro cálido por horario (23:30 a 7:00 de fábrica), voz más baja.
- **Invitado y PIN**: solo las apps permitidas. El PIN se guarda con sal y hash, nunca tal cual.
- **Continuar viendo** (`Historial`): junta la lista «Seguir viendo» de Android TV con lo que se reprodujo. Queda solo en la tele.
- **YouTube** (`Yt`): abre lo pedido, comprueba que sea eso y, si la app se traba en el medio, la ayuda a seguir. Si la persona toca otra cosa, lo suelta.
- **Omitir anuncios** (`Anuncio`): mira el pedacito de pantalla donde YouTube dibuja su botón «Saltar». Si está, aprieta OK. Si no está, no toca nada. No bloquea anuncios.
- **Limpiar** (`Limpieza`): usa la opción propia de Android y borra solo temporales. Además, cada cinco minutos se van solos los dibujos, la charla y los audios que nadie pidió guardar.
- **Viaje espacial** (`Viaje`): protector de pantalla a los diez minutos sin uso. El video (108 segundos, 91 MB) va adentro de la app, en `res/raw/viaje.mp4`. Lo deja puesto el instalador; si OrionOS tiene el permiso y nunca se puso, se pone solo una única vez, y después respeta lo que elija la persona. Sin ese permiso, está el paso «Protector de pantalla» en Primeros pasos.
- **Encender la tele** desde el celular, por Wake-on-LAN, si la tele lo permite.
- **Arrancar sistema**: la animación con voz y pasa a la entrada de la PC.

### 1.5 Personalizar

`Estilo` guarda el diseño y `72_estudio.js` lo maneja desde el celular, en vivo. Hay diez temas de fábrica (Orión, Aurora, Neón, Carbón, Atardecer, Océano, Invierno, Bosque, Dorado y Cereza), en `assets/ia/temas.json`. Se cambian el fondo, los colores, el reloj, los íconos, la barra, el menú, los widgets y los textos. También puede haber un tema de día y otro de noche. Un diseño se comparte con un código que empieza con `ORION`: las fotos propias no viajan, los fondos pintados sí, porque se repintan con su número.

### 1.6 Qué guarda y dónde

| Dónde | Qué |
|---|---|
| Preferencias `orion` | Modos, notas, PIN, celulares vinculados, diseño, dibujos fijos, recuerdos y rutinas |
| Preferencias `ia` | Las llaves, el orden de los nodos, los modelos y el consumo. Privadas de la app |
| Preferencias `guardia` y `arranque` | Las fallas y la animación de encendido. Se leen antes de desbloquear |
| `launcher.json` (carpeta externa de la app) | Nombre, colores, clima, barra de apps, apps de cine y de invitado, rutinas. Si no está, vale `res/raw/default_launcher.json` |
| `voz/` | Audios de la voz en vivo ya usados (tope 60 MB) |


### 1.7 Cómo se cuida la memoria

- La esfera y el fondo nunca se dibujan a la vez. `OrbeHD` baja sola la resolución o la cantidad de polvo si la tele no llega.
- `Pulso` es un solo reloj para todo lo que se mueve: 30 cuadros por segundo, parejos.
- Con otra app adelante se frena todo, y al rato se sueltan imágenes y vistas.
- Los dibujos animados usan un navegador entero: por eso se van solos a los cinco minutos.

### 1.8 Que ande en cualquier tele

`Comp` junta lo que cambia entre versiones de Android, `Flechas` hace de cruceta antes de Android 13 y `Tele` averigua el nombre, las entradas HDMI, el inicio de fábrica y la ciudad. Nada de eso va escrito a mano. Hasta la 8.3 el launcher era solo para una TCL de 32 pulgadas: desde la 8.4 hay uno solo para todas.

### 1.9 Permisos y para qué es cada uno

| Permiso | Para qué |
|---|---|
| Accesibilidad | Botón Inicio, flechas y texto desde el celular, leer la pantalla solo cuando una orden lo necesita |
| Acceso a notificaciones | Ver qué música o video suena. No lee notificaciones |
| Mostrarse sobre otras apps | La esfera, los avisos, el filtro nocturno |
| Ubicación, Wi-Fi y Bluetooth | Android los pide para leer el nombre del Wi-Fi y lo conectado |
| `READ_TV_LISTINGS` | Continuar viendo |
| `WRITE_SETTINGS`, `WRITE_SECURE_SETTINGS` | Que Orión cambie brillo, letra o tiempo de apagado, desde una lista cerrada (`Ajustes`) |

---

## 2. Orión IA

El código común está en `compartido/com/orioncodelabs/ia/`: `Ia` (los nodos), `Prov` (los servicios), `Dicc` (el diccionario), `Timbre` (la voz) y `Cifra` (el cifrado). Lo que hace en la tele está en `Cerebro`.

### 2.1 El camino de una orden

1. **Escuchar.** `Oido` (celular) graba solo mientras el micrófono está abierto y corta cuando la persona termina. El audio va del celular al nodo que escucha, y vuelve el texto. Mientras tanto la tele baja el volumen.
2. **Mandar.** El texto viaja a la tele como `ia.orden`.
3. **Entender**, en este orden (`Cerebro.resolver`):
   1. ¿Había algo para confirmar? «Sí» o «no», durante 30 segundos.
   2. ¿Es el nombre de una rutina?
   3. ¿Es una orden que no admite dudas («pausa», «andá al minuto 1:40»)? `Reflejo` la cumple en el acto.
   4. Si hay llaves, piensa un nodo. Recibe quién es Orión, qué hay en pantalla, las apps, y las 87 acciones. Contesta un JSON: `{"di":"…","acciones":[{"id":"…","p":{…}}],"seguir":false}`.
   5. Si no hay llaves, internet o cupo, `Dicc` busca la orden con sus patrones.
4. **Hacer.** `Cerebro.hacer()` cumple cada acción. Lo que no está en el diccionario se descarta. Lo que apaga o borra pide confirmar.
5. **Mirar y seguir.** Si hace falta ver el resultado, vuelve a pensar con él, hasta ocho vueltas o 100 segundos. Así entra en una app, lee la pantalla (`Ojos`) y toca lo que corresponde.
6. **Contestar.** Con una frase grabada si la hay, o con la voz en vivo.

Un pedido nuevo corta al anterior.

### 2.2 Los nodos

Se cargan hasta tres llaves, de cualquiera de estos 16 servicios. `Prov` reconoce de quién es por su forma y, si hay dudas, pregunta. Nunca prueba una llave en un servicio que no es el suyo.

Google AI Studio (`AIza…` o `AQ.…`), Groq (`gsk_…`), ElevenLabs, OpenAI, Claude, OpenRouter, Cerebras, Mistral, DeepSeek, Qwen, Grok, Perplexity, NVIDIA, Hugging Face, Together y Fireworks.

Google y Groq son gratis y alcanzan. Cada uso tiene su fila de modelos, en `Ia.DEF`:

| Uso | Groq | Google |
|---|---|---|
| Órdenes y charla | `qwen/qwen3.8-27b`, `openai/gpt-oss-120b` | `gemini-3.5-flash-lite`, `gemini-3.8-flash` |
| Dibujos y fondos | `openai/gpt-oss-120b`, `qwen/qwen3.8-27b` | `gemini-3.8-flash`, `gemini-3.5-flash-lite` |
| Reserva | `openai/gpt-oss-20b` | `gemini-3.1-flash-lite`, 3.7, 3.6, 3.5 y 2.5 flash |
| Voz a texto | `whisper-large-v3-turbo`, `whisper-large-v3` | el mismo nodo |
| Texto a voz | | `gemini-3.8-flash-tts`, `gemini-3.8-flash-lite-tts` |

Si un modelo falla, tarda, se queda sin cupo o contesta algo que no sirve, descansa un rato (cada vez más) y contesta el siguiente. Para los servicios que no son Google ni Groq, elige modelos de la lista real de la cuenta. **Los servicios cambian de modelos seguido:** si algún día no contesta ninguno, lo primero a revisar es `Ia.DEF`.

La **temperatura** muestra cuánto cupo queda en el día: fría es mucho, caliente es que se acaba. Lo estimado lleva el signo ≈.

### 2.3 La voz

- **Grabada:** 387 audios. Son 299 frases (`docs/4_frases_grabadas.md`) y 88 piezas para armar la hora, la fecha, el volumen y los temporizadores (`Numeros`). No gastan cupo ni necesitan internet.
- **En vivo:** para lo que no está grabado. Con llave de ElevenLabs usa su voz propia; si no, Google con la voz Algieba, que `Timbre` acerca a la grabada.
- **Sin nada de eso:** suena una frase grabada y el texto completo queda en pantalla. Nunca habla la voz de otro asistente.

La voz del launcher (los saludos y «Abriendo Netflix») es otra, femenina, y no pasa por Orión: son los `v_*.mp3` y `saludo_*.mp3`.

### 2.4 Dibujar

`Lienzo` le pide al nodo un dibujo en código y lo corre en una hoja transparente y aislada (`assets/ia/lienzo.html`): sin internet, sin archivos y sin acceso a OrionOS. Si tiene un error, se lo devuelve una vez para que lo corrija. En el inicio queda entre el cielo y los widgets. `Escena` hace lo mismo con una lista de formas, para paneles y fondos. Los carteles y varias figuras (`taller/lienzo/figuras.js`) salen sin inteligencia artificial.

### 2.5 Las llaves y la privacidad

- Se pegan una sola vez, en el celular o en la tele. Al conectar, el equipo que tiene la más nueva se la pasa al otro, cifrada con AES-GCM.
- Viven en el almacén privado de cada app y se excluyen de las copias de seguridad. En pantalla van siempre tapadas y nunca se escriben en el registro.
- Lo que la persona le dice a Orión se procesa en internet, en el servicio de su llave. El instalador se lo cuenta.

---

## 3. Cómo hablan el celular y la tele

`LinkServer` atiende en la puerta TCP 33333: la página del control, la app para bajar y un WebSocket con mensajes JSON. La tele se encuentra por UDP 33334 y por mDNS. Para vincular, la tele muestra cuatro números durante dos minutos y el celular recibe un token que guarda.

Todos los mensajes, uno por uno, están en `docs/3_protocolo.md`.

---

## 4. El control: OriónOS Remote

La interfaz es una página web (`web6/`) dentro de una app Android (`src/`). La misma página la sirve la tele para quien entra con el navegador, así que hay un solo diseño para los dos. `web6/armar.py` junta todo en un `index.html`.

**Secciones:** Control (cruceta, panel táctil y puntero, volumen, teclado, lo que suena, botones propios), Apps (con fotos en alta), Orión (órdenes y charla), Tele (estado, modos, apagado automático, rutinas, notas, portapapeles y Personaliza tu tele) y Juegos.

**La parte Android** (`src/`):

| Clase | Qué hace |
|---|---|
| `MainActivity` | La ventana y el puente `NATIVE` con la página. Busca la tele |
| `Mano` | «Orión a mano»: hablarle sin entrar a la app. Esfera flotante, barra en notificaciones o las dos teclas de volumen |
| `Isla`, `Esfera`, `Toque`, `Azulejo`, `Arranque` | La pastilla que avisa, la esfera chica, el botón rápido, los ajustes rápidos y el encendido |
| `Enlace` | La conexión cuando la app no está en pantalla: se abre para una orden y se cierra |
| `Oido`, `Sonido` | Micrófono, voz y sonidos |
| `Fotos` | Baja la imagen de cada app de su ficha pública de Google Play, una sola vez |
| `Mando` | El mando de ARCANUM, a pantalla completa |
| `Falla` | El informe de fallas. Queda en el celular: solo sale si la persona lo copia |

El micrófono se usa solamente mientras la pastilla dice que escucha.

**Temas de la app:** Rigel, Betelgeuse, Nebulosa, Bellatrix, Saiph y Eclipse. La esfera puede ser constelación, galaxia, planeta o átomo.

**Cuidados al tocar la interfaz:** tiene que andar en navegadores internos viejos. `armar.py` reescribe solo `inset` y `dvh`. Para verla sin una tele: `python3 web6/armar.py demo` y abrir `/tmp/web6/index.html?demo=1`.

---

## 5. El instalador 1.3

Una app para que cualquiera ponga OrionOS en su tele, sin computadora y sin saber de tecnología. La interfaz es web (`web/`), arriba de un video nativo (`Clip`). Lo que le hace a la tele está en `Instalador.java`, y el orden en `Motor.java`.

### 5.1 El recorrido

1. **Bienvenida**, con «Qué hace OrionOS»: el video entero a la vista y sus siete partes.
2. **¿Cuál se parece a la suya?** Teles animadas: Google TV, Android TV, Fire TV, TV Box, Samsung o LG, y Roku. Si en el Wi-Fi ve otra cosa, dice «No, su tele es…» y deja elegida la correcta.
3. **Los siete pasos**, con animación y voz: el mismo Wi-Fi, la configuración, el menú oculto (tocar Compilación siete veces), la depuración inalámbrica, el código de seis números, la instalación y el botón Inicio.
4. **La prueba de 60 segundos** y las llaves de Orión.
5. **Listo**, con el acceso al control y al manual.

Samsung, LG y Roku no dejan cambiar el inicio: ahí explica la salida, un stick con Google TV o Android TV. Para teles sin depuración hay dos caminos más: que la tele baje la app del celular (`Reparto`) o un pendrive.

### 5.2 Cómo se conecta

- `Buscador` escucha los anuncios de la red (`_adb-tls-pairing`, `_adb-tls-connect`, `_adb`, `_androidtvremote2`, `_googlecast`, `_amzn-wplay`) y, si el router los tapa, prueba equipo por equipo.
- `Vinculo` y `Spake` hacen la vinculación con código (SPAKE2 sobre TLS, con Conscrypt). `Llave` es la identidad de ese celular: se crea una vez y no sale de ahí.
- `Adb` es un cliente ADB propio. Si la tele ya tiene la depuración clásica (puerta 5555), no pide código: la tele muestra un cartel y se acepta con el control.

### 5.3 Qué le hace a la tele, en orden

1. Mira versión, memoria, espacio y tipo. Frena si no sirve: menos de Android 7.1, menos de 700 MB de memoria, poco espacio, o no es una tele.
2. Guarda cómo estaba: el inicio y siete ajustes. Una copia queda en el celular y otra en la tele (`Download/OrionOS-respaldo.txt`).
3. Copia la APK a `/data/local/tmp/orion`, la instala con `pm install -r -g` y borra la copia. Si no entra dos veces, o si Android dice que no hay lugar, la manda directo.
4. Da los permisos: `WRITE_SECURE_SETTINGS`, `READ_TV_LISTINGS`, mostrarse arriba, cambiar ajustes, acceso a lo que suena y accesibilidad. Los servicios que ya había se conservan. Deja el viaje espacial como protector de pantalla, a los diez minutos; si ya estaba puesto, no toca los minutos que eligió la persona.
5. Deja un **cuidador** corriendo en la tele, elige OrionOS como inicio y le da 60 segundos a la persona.
6. Si toca «Sí», queda. Si no, el cuidador devuelve todo solo, aunque el celular se apague.

**Deshacer** repone cada dato, saca OrionOS (y ARCANUM si se quiere) y comprueba uno por uno que quedó igual. También puede apagar la depuración al terminar.

**Poner al día o reparar** (en «Mi tele ya lo tiene») copia la última versión y repite los permisos y el protector. Antes anota lo que falte en el respaldo, sin pisar lo que ya estaba.

### 5.4 Las llaves

`8_llaves.js` explica con un video de dónde salen y abre los dos sitios oficiales de un toque: `aistudio.google.com/apikey` y `console.groq.com/keys`. Junto con la página del control en la web oficial, son las únicas direcciones que puede abrir. Detecta que se copió algo por la hora del portapapeles: **nunca lee el contenido**. Después abre el control en sus llaves.

### 5.5 En qué teles anda

| Tele | ¿Anda? | El botón Inicio |
|---|---|---|
| Google TV y Android TV, de Android 9 a 16 | Sí | Abre OrionOS |
| Android TV viejo, 7.1 u 8 | Sí | Igual |
| TV Box y sticks con Android | Sí | Abre OrionOS |
| Fire TV con Fire OS 7 u 8 | Sí, con un límite | Primero puede asomar la pantalla de Amazon |
| Fire TV con Fire OS 6 | Sí, como una app más | Sigue abriendo la de Amazon |
| Samsung, LG, Roku y los Fire TV con Vega | No | Con un stick Google TV, sí |

Es lo esperado según cómo funciona cada sistema. Dónde se probó de verdad está en la [página de confianza](https://orioncodelabs33.github.io/OrionOS/confianza/).

### 5.6 Detalles que conviene saber

- Pesa 418 MB: 160 de OrionOS (91 son el viaje espacial), 118 de ARCANUM, 131 de animaciones y el resto de voz, dibujos y la propia app. 
- La versión final lleva solo las bibliotecas para ARM, que es lo que usan los celulares. Las de PC (x86) van en la de prueba, para los celulares virtuales.
- Si la persona se va en el medio, al volver sigue donde estaba.
- La interfaz tiene que andar en WebView 66: sin `inset`, sin `gap` en flex, sin `aspect-ratio` y sin `min()` en CSS.
- Para que lleve otra versión de OrionOS: cambiar los nombres en `build.sh` y los números en `Motor.version()`.

---

## 6. ARCANUM

Juego 3D de peleas de magia, con 33 magos, historia, torneo, uno contra uno, entrenamiento y taller para crear magos. El celular es el mando: la tele abre la puerta 8733 y el segundo jugador entra escaneando un código, sin instalar nada. Motor propio en Java y OpenGL ES 3.

Todo está contado en `4_juego_ARCANUM/LEEME.md` (cómo está armado), `NOTAS.md` (cada sistema y lo que se midió en la tele) y `doc/` (plan, historia, los 33 y las reglas).

---

## 7. El diseño

- **Tema:** el espacio y la constelación de Orión, con las siete estrellas y sus colores reales (`web/orion.json`). Limpio y moderno. Nada de estética hacker: se descartó.
- **Colores:** azul `#5B8CFF`, celeste `#9DB8FF`, fondo `#04050D`.
- **Letras:** Plus Jakarta Sans y, para textos largos en la tele, Inter.
- **Íconos:** Lucide en la tele, Phosphor en el celular.

---

