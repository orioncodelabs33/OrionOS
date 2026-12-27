# Todas las clases, una por una

La descripción de cada una es la que lleva escrita adentro, en su propio código. Para encontrar algo rápido, buscá la palabra acá y después abrí el archivo.

## Orión IA (la usan el launcher y el control)

Carpeta: `1_launcher/compartido` (5 clases, 883 líneas)

| Clase | Líneas | Qué hace |
|---|---|---|
| `Cifra` | 22 | Cifrado AES-GCM entre el celular vinculado y la TV: las claves de las IA no viajan a la vista por el Wi-Fi. |
| `Dicc` | 118 | Diccionario de ordenes: entiende las frases comunes sin internet y arma el catalogo que se le manda a la IA. |
| `Ia` | 623 | Conexion con las IA. Acepta hasta tres llaves de los servicios que estan en Prov: cada una es un nodo de Orion, en el orden que elija la persona. Si un modelo se queda sin cupo, falla o fue retirado, contesta el siguiente y despues el otro nodo. Las llaves viven en el almacen privado de la app; nunca se escriben en el registro. |
| `Prov` | 44 | Los servicios de IA que Orion sabe usar. Con la forma de la llave alcanza para saber de quien es; si dos servicios usan la misma forma, o no se reconoce, se le pregunta a la persona. Una llave nunca se prueba en un servicio que no sea el suyo. |
| `Timbre` | 76 | Timbre de Orion: acerca la voz en vivo a la voz grabada, para que no se note cual es cual. Recibe y devuelve muestras de 24 kHz. |

## Launcher OrionOS (la tele)

Carpeta: `1_launcher/src` (66 clases, 9489 líneas)

| Clase | Líneas | Qué hace |
|---|---|---|
| `Ajustes` | 49 | Ajustes de la propia TV que Orion puede cambiar. Es una lista cerrada y cada cambio guarda el valor anterior para poder volver. |
| `Anuncio` | 52 | YouTube en la TV no deja leer sus botones, pero siempre dibuja "Saltar anuncio" igual y en el mismo lugar, con el foco puesto. Mira ese pedacito de la pantalla: si esta el boton, pulsa OK. Si no esta, no toca nada (OK pausaria el video). |
| `ArrancarActivity` | 41 | "Arrancar sistema" desde la fila de apps de Google TV: la animacion completa con voz y pasa a la PC. |
| `Backdrop` | 177 | Fondo de OrionOS: cielo profundo HD, la constelacion real de Orion con los colores verdaderos de cada estrella, pulsos de datos por las lineas, estrellas que titilan, estrellas fugaces y la marca. Coincide con el ultimo cuadro de la intro. Todo lo que brilla sale de una sola hoja de figuras y se manda junto a la placa de video: tres pasos por cuadro en vez de doscientos. |
| `BootReceiver` | 18 | Al encender, si el servicio de OrionOS no esta activo: trae el launcher al frente (el launcher reproduce la intro una vez por arranque). |
| `Capa` | 130 | Todo lo que Orion muestra encima de cualquier app: su esfera con el texto, dibujos, temporizadores, pantalla en negro y brillo. |
| `Cerebro` | 533 | El cerebro de Orion en la TV. Una orden pasa por tres caminos: diccionario local (sin internet), IA (primer nodo y, de respaldo, el segundo) y creacion (la IA disena un dibujo, un panel o un fondo). Solo puede hacer las acciones del diccionario. |
| `Cine` | 132 | Reproduce una animacion propia pareja aunque la TV este ocupada prendiendose. El reproductor de Android comparte turno con todo lo demas y perdia uno de cada tres cuadros; aca el video se lee con seis segundos de ventaja, se decodifica en un hilo con prioridad de pantalla y cada cuadro sale con su hora exacta, siguiendo al sonido. |
| `ClavesSheet` | 84 | Las llaves de Orion IA: hasta tres, de cualquier servicio. Se pega la llave y Orion se da cuenta de quien es. Siempre se muestran tapadas. |
| `Comp` | 48 | Lo que cambia entre versiones de Android, en un solo lugar: el mismo OrionOS anda de Android 7.1 en adelante. |
| `Consola` | 139 | Panel de la seccion Orion. Todo lo que se ve es de verdad: se mide, se cuenta o se calcula con lo que paso en esta TV. Lo que el servidor no informa y se estima lleva el signo ≈ adelante. Aca no hay adornos con numeros inventados. |
| `ControlCenter` | 226 | Panel derecho tipo celular: modos, temporizador, PIN, invitado, volumen, vinculacion y atajos. |
| `Desk` | 84 | Base de un escritorio de OrionOS. Solo refresca mientras esta visible (start/stop). |
| `DeskApp` | 78 | Escritorio 5 - App móvil: el código para conectar el celular (siempre con la dirección de esta TV), el juego y lo demás que creamos. |
| `DeskApps` | 116 | Escritorio 4 - todas las apps en tarjetas. Mantener OK = bloquear/desbloquear con PIN. |
| `DeskHome` | 455 | Escritorio 1 - Inicio. A la izquierda: hora, saludo y 4 widgets compactos. A la derecha queda el cielo con Orion y la marca OrionCodeLabs33. Abajo: las apps en una capsula chica estilo dock de Linux. |
| `DeskNet` | 273 | Escritorio 2 - Red: Wi-Fi, trafico, latencia, equipos de la red local y servicios. |
| `DeskOrion` | 77 | Escritorio 6 - Orion: la esfera a pantalla completa en Full HD. No se escribe aca: se le habla o se le escribe desde el celular. |
| `DeskSys` | 214 | Escritorio 3 - Sistema: termico, memoria, almacenamiento, lo conectado a la TV, equipo y consola dev. |
| `DeviceSheet` | 114 | Panel de detalle de un equipo de la red: datos, ping y puertos abiertos. |
| `Escena` | 147 | Dibuja lo que la IA describe: una lista de formas, colores y movimientos (JSON). No ejecuta codigo: solo datos con limites, asi una respuesta rara de la IA nunca puede romper la TV. Sirve para dibujos, mascotas, paneles y fondos. |
| `Estilo` | 221 | Personalizar: como se ve OrionOS. Se maneja desde el celular o hablandole a Orion, y se aplica al instante. Vive en su propio archivo. Las fotos y los iconos se guardan achicados a la medida de una TV, y el fondo se arma una sola vez: uno propio cuesta lo mismo, o menos, que el original. |
| `Flechas` | 26 | Flechas y OK desde el celular en teles con Android anterior al 13, que todavia no los traen de fabrica. |
| `Grabador` | 41 | Orion graba solo las frases que le faltan cuando la voz en vivo tiene cupo de sobra. Cada frase se graba una vez y queda para siempre. |
| `Guardia` | 29 | Red de seguridad: si OrionOS se cierra tres veces en tres minutos, deja de ponerse delante por diez minutos y la TV vuelve a su inicio original. Asi un error nunca deja a nadie sin poder usar su televisor. |
| `Historial` | 167 | Continuar viendo. Junta lo que cada app deja en la lista "Seguir viendo" de Android TV (la misma que lee el inicio de fabrica) con lo que OrionOS vio reproducirse en esta TV. Todo queda solo en la TV: se puede pausar, sacar de a uno o borrar entero, y en modo invitado no se anota nada. |
| `IaReceiver` | 48 | Carga de claves y pruebas desde la PC. Solo lo puede usar ADB (protegido con el permiso DUMP). La clave nunca se escribe en el registro. |
| `Info` | 36 | Datos de hoy para Orion: clima, noticias y enciclopedia. Todo gratis y sin clave. |
| `Item` | 142 | Algo que se puede abrir desde OrionOS: app, PC, entrada HDMI, accion o intent propio. |
| `Lan` | 289 | Descubrimiento de equipos en la red local, sin nube: barrido ICMP/TCP del /24, mDNS (NSD), SSDP/UPnP y nombres NetBIOS de PCs Windows. Android 10+ no deja leer la tabla ARP ni MACs: se identifica por IP y nombre. |
| `LaunchFx` | 125 | Animacion de apertura: tarjeta de la app con un anillo orbital que carga, su nombre y la voz. |
| `LauncherActivity` | 697 | OrionOS 4 - OrionCodeLabs33. Barra lateral (escritorios 1-4 + Centro de control), escritorios con tarjetas de vidrio, fondo vivo, aperturas con voz, intro al encender y paneles laterales. Al perder el foco frena todo; en modo cine libera memoria. |
| `Lienzo` | 196 | Dibujo libre. La IA escribe el dibujo como codigo y se ejecuta en una hoja transparente que, en el inicio, vive adentro de la pantalla: detras de los widgets y delante del cielo. Sobre otra app flota sin fondo. Nunca tapa la pantalla. La hoja esta aislada: sin internet, sin archivos y sin ningun acceso a OrionOS; solo puede dibujar. |
| `Limpieza` | 64 | Limpia los archivos temporales de la TV y la memoria que usa OrionOS. Usa la opcion propia de Android ("Datos almacenados en cache" en Ajustes > Almacenamiento), que borra solo temporales: nunca toca cuentas, sesiones ni datos de las apps. |
| `LinkServer` | 500 | OrionLink: servidor 100 % local en la TV. - TCP 33333: pagina web del control (/) y WebSocket (/ws) con JSON - UDP 33334: descubrimiento ("ORION_DISCOVER" -> datos de la TV) - mDNS: _orionos._tcp Emparejamiento: la TV muestra un codigo de 4 digitos; el celular lo envia y recibe un token que se guarda. |
| `Media` | 94 | "Reproduciendo ahora": lee las sesiones multimedia activas (requiere el acceso a notificaciones de OrionOS). |
| `Net` | 131 | Telemetria de red. Todo se llama desde hilos de fondo. |
| `NotesSheet` | 117 | Panel de notas/misiones del celular (con borrar), portapapeles compartido y atajos rapidos. |
| `Numeros` | 27 | Arma frases con numeros a partir de piezas grabadas, asi la hora, el volumen o un temporizador nunca gastan voz en vivo. |
| `Ojos` | 129 | Los ojos y las manos de Orion: lee los botones y textos que la app muestra (solo cuando se le pide una orden que lo necesita) y puede elegir uno. Si la app no expone sus textos, saca una captura y se la muestra a Gemini. |
| `Orbe` | 121 | La esfera de Orion: miles de particulas de polvo de estrellas dibujadas por la GPU. Mismo shader que la app del celular. |
| `OrbeHD` | 137 | La esfera de Orion en Full HD y a pantalla completa: 50 mil particulas, plasma por dentro, anillos 3D, resplandor y color de cine. Si la TV no llega a dibujarla fluida baja sola la resolucion o la cantidad de polvo, y si sobra vuelve a subir. |
| `OrbitView` | 69 | Widget firma de OrionOS: tres orbitas (RAM, almacenamiento, termico) y un satelite que marca los segundos. Los anillos se dibujan solo cuando cambian; por cuadro se mueve el satelite. |
| `Oreja` | 19 | Mientras la persona le habla al celular, la TV baja el volumen: asi se la escucha bien aunque haya musica. Despues vuelve a donde estaba. |
| `Orion` | 393 | Nucleo de OrionOS: estado compartido entre el launcher, el servicio y OrionLink (mismo proceso). |
| `OrionAccessService` | 650 | Servicio siempre activo de OrionOS (liviano): - Home del control -> OrionOS; si aparece el inicio de Google TV -> OrionOS - Al prender desde reposo -> intro - Modo cine automatico, filtro nocturno, temporizador de apagado, bloqueo por PIN, modo invitado - Avisos flotantes (codigo de vinculacion, notas nuevas) y servidor OrionLink |
| `OrionNotifService` | 9 | Solo existe para que el sistema le de a OrionOS acceso a las sesiones multimedia (Reproduciendo ahora). No lee notificaciones. |
| `PinActivity` | 41 | Pide el PIN antes de abrir una app bloqueada (la abran desde donde la abran). |
| `PinPad` | 89 | Teclado de PIN para el control remoto (flechas + OK, o los numeros del control). |
| `Primeros` | 80 | Primeros pasos: lo que una tele recien instalada necesita para que todo funcione. Cada paso se marca solo cuando ya esta hecho. |
| `Pulso` | 25 | Un solo reloj para todo lo que se mueve en el inicio, atado al refresco de la pantalla: cada dos refrescos sale un cuadro (30 por segundo, parejos). Las esferas se dibujan un refresco antes que el resto, asi todo llega junto y la pantalla se arma una sola vez. |
| `Qr` | 153 | Generador de códigos QR a puro código (modo byte, corrección M, versiones 1–10). Suficiente para una URL local. |
| `Reflejo` | 113 | Ordenes que no admiten dudas ("de nuevo", "anda al minuto 1:40", "omiti el anuncio", "pausa"): se cumplen en el acto, sin gastar consultas y sin que la IA las pueda interpretar de otra manera. |
| `ResetReceiver` | 18 | Restablece el PIN y el modo invitado. Solo lo puede enviar ADB (protegido con el permiso DUMP). |
| `SeguirSheet` | 99 | Continuar viendo: todo lo que se vio en esta TV, con su imagen y el punto donde quedo. OK sigue; mantener OK lo saca de la lista. |
| `Sonidos` | 26 | Sonidos cortos al moverse por OrionOS (propios, hechos para esta TV). |
| `SpacePanel` | 51 | Fondo de los paneles laterales: vidrio oscuro translucido con polvo de estrellas y un borde de luz. |
| `Spark` | 66 | Grafico de linea con relleno degradado; hasta dos series. |
| `Sys` | 182 | Estado del televisor. Lo que el sistema no deja leer vuelve con un fallback claro. |
| `Tele` | 69 | Lo que cambia de una TV a otra: como se llama, que entradas tiene, cual es su inicio de fabrica y en que ciudad esta. Nada de esto va escrito a mano. |
| `Telon` | 135 | Telon: la animacion de entrada por encima de todo. Al prender lo abre la propia pantalla de OrionOS, que es lo primero que Android muestra, y arranca en el instante en que se apaga la animacion de fabrica; desde el reposo lo abre el servicio, tambien completa. Atras se arma OrionOS y, cuando la animacion termina, ya esta listo. Si algo falla dos veces seguidas, OrionOS entra como siempre. |
| `Termo` | 34 | Temperatura de un nodo de Orion IA: fria = queda mucho cupo, caliente = se esta por agotar. |
| `Ui` | 274 | Sistema de diseno de OrionOS 4: colores, tipografia, tarjetas de vidrio, iconos y foco. |
| `Viaje` | 93 | El viaje del universo al atomo: protector de pantalla propio y animacion a pedido (app, voz). Cualquier boton lo cierra. |
| `Voz` | 138 | Voz de Orion: masculina y siempre la misma. Frases listas (o_*.mp3), y para lo demas la genera Gemini en el momento y la guarda, asi la segunda vez suena al instante. Si no hay internet o cupo habla la voz masculina de Google de la TV. La voz del launcher (Myrna) es otra y no pasa por aca. |
| `Yt` | 139 | YouTube: pone lo que se pidio y comprueba que sea eso. Si la app se queda en el medio (pregunta quien mira, muestra los resultados sin reproducir o no contesta), la ayuda a seguir. Un pedido nuevo siempre le gana al anterior, aunque ya haya un tema sonando. |

## Control OriónOS Remote (el celular)

Carpeta: `2_control/src` (13 clases, 1246 líneas)

| Clase | Líneas | Qué hace |
|---|---|---|
| `Arranque` | 12 | Al prender el celular o actualizar la app, deja a Orion listo si estaba encendido. |
| `Azulejo` | 20 | El boton de Orion en los ajustes rapidos. |
| `Enlace` | 82 | La conexion con la TV cuando la app no esta en pantalla: mismo servidor y misma vinculacion que la app. Se abre para una orden y se cierra sola. |
| `Esfera` | 96 | La esfera de Orion en chiquito: el mismo polvo de estrellas de la app, dibujado por la GPU sobre cualquier pantalla. |
| `Falla` | 60 | Si algo falla queda anotado en este celular, para poder arreglarlo. No se manda a ningun lado: se lee en Ajustes, y solo sale de aca si la persona toca «Copiar». Un hilo de fondo que falla (una foto, un sonido) se corta solo y la app sigue abierta. |
| `Fotos` | 119 | Las fotos de las apps en alta calidad. La TV las manda de 96 puntos de ancho y en el celular se ven borrosas, asi que cada una se busca en la ficha publica de Google Play, se arma la tarjeta en 16:9 y queda guardada: con las veces siguientes no se usa internet. |
| `Isla` | 75 | La pastilla que aparece sobre cualquier app: dice que Orion esta escuchando, que entendio y que hizo. |
| `MainActivity` | 299 | OriónOS Remote: la misma interfaz web, en una app. Descubre la TV por UDP + mDNS (todo en la red local). |
| `Mando` | 83 | El mando de ARCANUM: la pagina la sirve el juego desde la TV (puerto 8733). Pantalla completa, acostada y con vibracion. |
| `Mano` | 238 | Orion a mano: vive fuera de la app para hablarle sin salir de un juego. Una esfera flotante, una barra en notificaciones o las teclas de volumen (subir y bajar rapido) abren el microfono; una pastilla muestra que esta escuchando y la orden sale sola hacia la TV. El microfono se usa unicamente mientras la pastilla dice que escucha. |
| `Oido` | 102 | Microfono y voz del celular. Graba solo mientras se toca el boton, corta solo cuando terminas de hablar y lo entienden los nodos de Orion. No usa nada del asistente de Google, ni para escuchar ni para hablar: si un nodo falla prueba con el siguiente, y si no puede ninguno lo dice. |
| `Sonido` | 35 | Los mismos sonidos de siempre, cargados una sola vez. Antes la pagina creaba un reproductor nuevo por cada toque: manteniendo una flecha se juntaban decenas y el celular se quedaba sin aire. |
| `Toque` | 25 | Pantalla invisible que dura un instante: el boton rapido, el gesto del asistente y el acceso directo pasan por aca. Android solo le da el microfono a un servicio si la app esta a la vista cuando arranca, por eso espera a que Orion este listo antes de irse. |

## Instalador (el celular)

Carpeta: `3_instalador/src` (13 clases, 1018 líneas)

| Clase | Líneas | Qué hace |
|---|---|---|
| `Adb` | 95 | Canal con la tele: el mismo idioma que usa la depuracion de Android, hablado directo desde el celular. |
| `Atras` | 9 | el gesto de volver en Android 13 o mas nuevo; aparte para que los viejos no carguen clases que no tienen |
| `Buscador` | 99 | Encuentra la tele en el Wi-Fi de la casa: escucha lo que ella misma anuncia y, si el router tapa esos avisos, prueba puerta por puerta. |
| `Clip` | 62 | Las animaciones de la guia, con la voz de Orion. Van debajo de la pantalla web, que pone los botones encima. |
| `Instalador` | 182 | Todo lo que se le hace a la tele, en orden y con vuelta atras. Nunca borra ni desactiva nada de la tele: OrionOS entra como una app mas y el inicio original queda intacto. |
| `Llave` | 69 | La identidad de este celular frente a la tele. Se crea una sola vez y nunca sale del equipo. |
| `Marcas` | 62 | Reconoce que tele hay en el Wi-Fi de la casa por lo que ella misma cuenta de si: Samsung, LG, Roku y Fire TV. Solo pregunta "que equipo sos", como hace cualquier app de peliculas al buscar donde reproducir: no manda ordenes ni guarda nada. |
| `Motor` | 127 | Lo que pide la pantalla, hecho en orden y de a una cosa por vez. Sigue vivo aunque la pantalla se vuelva a armar. |
| `Obra` | 30 | Mantiene la instalacion viva si la persona cambia de aplicacion o se apaga la pantalla. |
| `Principal` | 145 | Instalador de OrionOS: una sola pantalla. Abajo corren las animaciones con voz; arriba, los textos y los botones. |
| `Reparto` | 41 | Para teles sin depuracion: el celular le ofrece OrionOS por el Wi-Fi de la casa. Entrega ese unico archivo y solo mientras la pantalla esta abierta. |
| `Spake` | 42 | Acuerdo de clave con el codigo de seis numeros (SPAKE2 sobre edwards25519): los dos lados prueban que saben el codigo sin mandarlo. |
| `Vinculo` | 55 | Vincula el celular con la tele usando el codigo de seis numeros que muestra "Vincular dispositivo con código". |

## Interfaz del control

Carpeta: `2_control/web6`

| Archivo | Líneas | Qué hace |
|---|---|---|
| `1_base.js` | 138 | Preferencias, sonidos y vibración, avisos (la isla de arriba), hojas que suben de abajo, temas y esferas |
| `2_menu.js` | 62 | El menú de abajo y la navegación entre secciones |
| `3_enlace.js` | 129 | La conexión con la tele: buscarla, vincular, reconectar, encenderla |
| `4_control.js` | 129 | Teclas, volumen, cruceta, panel táctil, cursor, escribir en la tele, lo que suena y botones propios |
| `5_tele.js` | 112 | Apps con foto, acciones, apagado automático, estado de la tele, notas y juegos |
| `6_orion.js` | 147 | El chat y las órdenes a Orión, el micrófono, las llaves y la temperatura |
| `71_pintor.js` | 71 | Pinta fondos para la tele: cada número de semilla da un cuadro distinto |
| `72_estudio.js` | 146 | El estudio Personalizar: la tele en chiquito, cambios en vivo, deshacer y subir imágenes |
| `73_paneles.js` | 196 | Los paneles del estudio: temas, fondo, colores, reloj, íconos, barra, menú e inicio |
| `7_personal.js` | 67 | Ajustes, informe de fallas y personalizar la propia app |
| `8_mano.js` | 56 | Orión a mano: esfera flotante, barra, teclas de volumen y permisos |
| `9_fin.js` | 46 | Botón volver, teclado abierto, volver a la app y arranque |
| `armar.py` | 40 | Junta todo en un solo index.html, con los íconos que se usan de verdad |
| `demo.js` | 19 | Datos de mentira para ver la app sin una tele (armar.py demo) |
| `estilo.css` | 265 | Todo el estilo |
| `index.tpl.html` | 168 | La página, con lugares marcados que completa armar.py |

## Interfaz del instalador

Carpeta: `3_instalador/web`

| Archivo | Líneas | Qué hace |
|---|---|---|
| `0_marca.js` | 3 | El logo que se arma solo al abrir |
| `1_base.js` | 79 | Cambio de pantallas, volver, hojas, esfera, video de abajo y teles que aparecen en el Wi-Fi |
| `2_flujo.js` | 240 | El recorrido completo: bienvenida, qué tele es, pasos 1 a 7, código, revisión, instalar, prueba de 60 segundos y deshacer |
| `3_escenas.js` | 46 | Teles dibujadas que se mueven con la voz |
| `4_manual.js` | 71 | El manual por capítulos |
| `5_fin.js` | 5 | Arranque: si había algo a medio hacer, sigue de ahí |
| `6_teles.js` | 59 | Las teles animadas de «¿Cuál se parece a la suya?» |
| `7_hace.js` | 52 | Qué hace OrionOS: el video y sus siete partes |
| `8_llaves.js` | 56 | Las llaves de Orión: de dónde salen y cómo se cargan |
| `armar.py` | 19 | Junta todo en assets/web |
| `estilo.css` | 107 | Estilo general |
| `focos.json` | 1 | A qué parte de la imagen acercarse en el manual |
| `hace.css` | 18 | Estilo de las pantallas con video |
| `teles.css` | 42 | Estilo de las teles dibujadas |
| `tiempos.json` | 1 | En qué segundo se dice cada palabra de cada audio |
