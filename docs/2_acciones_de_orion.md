# Las 87 acciones que Orión puede hacer

Salen de `1_launcher/assets/ia/diccionario.json`, que es la única lista válida: si una acción no está ahí, Orión no la puede hacer. El código que la cumple está en `Cerebro.hacer()`.

Para sumar una: agregarla en ese archivo (id, qué hace, parámetros, ejemplos y, si se quiere sin internet, sus patrones) y escribir su `case` en `Cerebro.hacer()`.

## Pantalla

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `pantalla.negro` | Pone la pantalla en negro sin apagar la TV: el sonido y Orión siguen | — | «apagá la pantalla»; «poné la pantalla en negro» |
| `pantalla.prender` | Vuelve a mostrar la pantalla | — | «prendé la pantalla»; «encendé la pantalla» |
| `pantalla.brillo` | Brillo: nivel de 15 a 100 (mitad = 50), o dir | `dir`, `nivel` | «bajá el brillo»; «subí el brillo» |
| `tv.apagar` (pide confirmar) | Apaga la TV (reposo). Para volver hace falta el control o Encender | — | «apagá la tele»; «apagá el televisor» |
| `tv.apagar_en` | Programa el apagado | `minutos` | «apagate en una hora»; «apagá la tele en 30 minutos» |
| `tv.cancelar_apagado` | Cancela el apagado programado | — | «cancelá el apagado» |

## Volumen

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `volumen.subir` | Sube el volumen | — | «subí el volumen»; «más fuerte» |
| `volumen.bajar` | Baja el volumen | — | «bajá el volumen»; «más bajo» |
| `volumen.poner` | Pone el volumen en un valor de 0 a 100 | `nivel` | «volumen al 30»; «poné el volumen en 15» |
| `volumen.silenciar` | Silencia o devuelve el sonido | — | «silencio»; «silenciá la tele» |

## Medios

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `medios.pausa` | Pausa | — | «pausa»; «pausá la película» |
| `medios.play` | Sigue reproduciendo | — | «play»; «dale play» |
| `medios.siguiente` | Pasa al siguiente | — | «siguiente»; «pasá la canción» |
| `medios.anterior` | Vuelve al anterior | — | «anterior»; «el tema anterior» |
| `medios.adelantar` | Adelanta | — | «adelantá»; «adelantá un poco» |
| `medios.retroceder` | Retrocede | — | «retrocedé»; «volvé un poco» |
| `medios.omitir_anuncio` | Omite el anuncio de YouTube o de la app: espera el botón y lo toca | — | «omití el anuncio»; «saltá la publicidad» |
| `medios.repetir` | Vuelve a poner desde el principio lo que está sonando (de nuevo, otra vez, repetilo) | — | «poné de nuevo el tema»; «otra vez» |
| `medios.ir` | Va a un momento exacto de lo que suena. tiempo: "1:40", "0:30", "mitad" o "final" | `tiempo` | «andá al minuto 1:40»; «andá a la mitad» |

## Apps

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `youtube.poner` | Busca en YouTube y reproduce el primer resultado (canción, video o tráiler NUEVO) | `busqueda` | «poné música de Soda Stereo»; «abrí YouTube y poné De Música Ligera» |
| `app.buscar` | Abre una app y busca adentro (Netflix, CineReel, Spotify…) | `app`, `texto` | «buscá Matrix en CineReel»; «buscá Dark en Netflix» |
| `app.abrir` | Abre una app instalada | `app` | «abrí CineReel»; «abrime Netflix» |
| `app.inicio` | Vuelve al inicio de OrionOS | — | «volvé al inicio»; «inicio» |
| `app.atras` | Botón atrás | — | «atrás»; «volvé» |
| `entrada.pc` | Arranca el sistema: pasa a la computadora | — | «poné la compu»; «arrancá sistema» |
| `entrada.hdmi` | Cambia de entrada HDMI | `numero` | «poné HDMI 1»; «cambiá a hdmi 2» |

## Control

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `tecla` | Mueve el foco o acepta | `dir`, `veces` | «arriba»; «derecha» |
| `texto.escribir` | Escribe en el campo abierto | `texto`, `enviar` | «escribí Volver al Futuro» |

## Modos

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `modo.cine` | Modo cine | `activo` | «activá modo cine»; «sacá el modo cine» |
| `modo.noche` | Filtro nocturno | `activo` | «modo noche»; «sacá el filtro nocturno» |
| `modo.invitado` | Modo invitado | `activo` | «modo invitado»; «desactivá el modo invitado» |

## Tiempo

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `timer.crear` | Temporizador grande en pantalla. duracion en palabras: "90 segundos", "20 minutos" | `duracion`, `nombre` | «temporizador de 10 minutos»; «poné un timer de 30 segundos» |
| `timer.cancelar` | Cancela el temporizador | — | «cancelá el temporizador» |
| `recordatorio.crear` | Recordatorio a una hora | `hora`, `texto` | «recordame a las 9 sacar la basura» |
| `hora.decir` | Dice la hora o la fecha | `que` | «qué hora es»; «qué día es hoy» |

## Notas

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `nota.agregar` | Guarda una nota | `texto` | «anotá comprar pan»; «nota: llamar a Juan» |
| `nota.leer` | Lee las notas | — | «leé mis notas» |
| `nota.borrar` (pide confirmar) | Borra una nota | `texto` | «borrá la nota del pan» |

## Launcher

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `fondo.cambiar` | Cambia a un fondo guardado | `nombre` | «cambiá el fondo»; «poné el fondo de Orión» |
| `fondo.crear` | La IA diseña un fondo animado nuevo | `descripcion` | «creá un fondo de aurora boreal»; «hacé un fondo con lluvia de estrellas» |
| `fondo.anterior` | Vuelve al fondo anterior | — | «volvé al fondo anterior» |
| `tema.color` | Cambia el color del launcher | `color` | «poné el tema en violeta»; «cambiá el color a verde» |
| `estilo.crear` | Rediseña toda la pantalla de inicio según un estilo: colores, fondo, efecto, reloj e íconos. También pone un tema por su nombre (Orión, Aurora, Neón, Carbón, Atardecer, Océano, Invierno, Bosque, Dorado, Cereza) | `pedido` | «diseñá la tele estilo cyberpunk rojo»; «poné el tema Neón» |
| `estilo.fabrica` (pide confirmar) | Vuelve toda la personalización de la pantalla a como vino | — | «volvé el diseño a como estaba de fábrica» |
| `inicio.reloj` | Muestra u oculta el reloj grande | `activo` | «mostrá el reloj»; «sacá el reloj» |
| `inicio.fijar_app` | Agrega o quita UNA app de la barra del inicio, sin tocar las demás | `app`, `activo` | «agregá CineReel al inicio»; «poné Play Store en la barra» |
| `vistos.abrir` | Abre Continuar viendo: el historial de lo que se vio en esta TV | — | «continuar viendo»; «mostrame el historial» |
| `vistos.seguir` | Sigue un video, una serie o una app donde quedó. Sin que = lo último | `que` | «seguí con lo que estaba viendo»; «seguí viendo La casa de papel» |
| `vistos.quitar` | Saca una sola cosa de Continuar viendo, por su nombre | `que` | «borrá Persiana Americana del historial» |
| `vistos.borrar` (pide confirmar) | Borra el historial de lo que se vio en esta TV | — | «borrá el historial» |

## Crear

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `crear.dibujo` | La IA dibuja lo que sea a pantalla completa: escenas, objetos, varios a la vez, animado | `descripcion`, `lugar` | «quiero un pulpito en la pantalla»; «dibujá un gato astronauta» |
| `crear.texto` | Escribe un nombre, frase o cartel gigante con efectos. estilo: neon, cromo, oro, fuego, hielo, holo, glitch, tres_d, graffiti, deportivo, galaxia, elegante, pixel | `texto`, `estilo`, `color`, `lugar` | «dibujá LAUTARO 33»; «escribí feliz cumple en fuego» |
| `crear.widget` | La IA arma un panel con datos de la TV | `descripcion` | «creá un widget con la hora y la memoria» |
| `crear.cambiar` | Modifica lo último creado | `cambio` | «hacelo más grande»; «cambiale el color a rojo» |
| `crear.guardar` | Deja fijo lo dibujado: sin esto se borra solo a los 5 minutos | `nombre` | «guardá el pulpito»; «dejá fijo el dibujo» |
| `crear.quitar` | Saca un dibujo o panel creado por Orión (nombre vacío = todos) | `nombre` | «sacá el pulpito»; «limpiá la pantalla» |
| `crear.volver` | Vuelve a poner un dibujo que se borró solo. Sin nombre = el último | `nombre` | «volvé a poner el dibujo» |

## Rutinas

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `rutina.crear` | Guarda varios pasos con un nombre | `nombre`, `pasos` | «cuando diga noche de peli, poné modo cine, volumen al 30 y abrí CineReel» |
| `rutina.ejecutar` | Ejecuta una rutina | `nombre` | «ejecutá noche de peli» |
| `rutina.borrar` (pide confirmar) | Borra una rutina | `nombre` | «borrá la rutina noche de peli» |

## Charla

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `charla` | Conversa o responde una pregunta | `texto` | «¿cuántas lunas tiene Júpiter?»; «contame un chiste» |
| `memoria.guardar` | Recuerda un dato en la TV | `dato` | «acordate que mi equipo es Boca» |

## Sistema

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `sistema.estado` | Dice memoria, red y temperatura | — | «cómo está el sistema»; «revisá el sistema» |
| `pedido.anotar` | Cuando no existe la acción: lo dice y lo anota para la próxima versión | `texto` | «conectate al microondas» |
| `tv.ajuste` | Cambia un ajuste de la TV. clave: protector (si/no), protector_minutos, subtitulos (si/no), animaciones_tv (rapidas/normales/no), tamano_texto (chico/normal/grande), omitir_anuncios (si/no: los salta solo), sonidos (si/no), deshacer | `clave`, `valor` | «omití siempre los anuncios»; «poné las letras más grandes» |
| `tv.info` | Datos de la TV: modelo, Android, imagen, memoria, espacio, Wi-Fi | — | «qué TV es esta»; «cuánto espacio queda» |
| `tv.limpiar` | Limpia la caché de las apps y libera memoria para que la TV ande más rápido. No borra datos ni cuentas | — | «limpiá la caché»; «liberá memoria» |
| `ia.temperatura` | Temperatura y consultas que le quedan a cada nodo de Orión IA | — | «qué temperatura tenés»; «cuántas consultas quedan» |
| `viaje.ver` | Inicia el viaje espacial (animación del universo al átomo; también es el protector de pantalla) | — | «viaje espacial»; «poné el protector de pantalla» |

## Ia

| Acción | Qué hace | Datos que lleva | Ejemplo |
|---|---|---|---|
| `pantalla.ver` | Lee los botones y textos de la app abierta y te los devuelve numerados | — | — |
| `pantalla.tocar` | Elige un elemento de pantalla.ver por número o por su texto | `numero`, `texto` | — |
| `pantalla.mirar` | Saca una captura y la mira: sirve para saber qué se ve o en apps que no dejan leer | `pregunta` | — |
| `pantalla.desplazar` | Baja o sube la lista | `dir` | — |
| `esperar` | Espera a que cargue algo | `segundos` | — |
| `seccion.abrir` | Abre una sección de OrionOS | `nombre` | — |
| `ajustes.abrir` | Abre un ajuste de la TV | `cual` | — |
| `app.cerrar` | Cierra una app y libera memoria | `app` | — |
| `app.instalar` | Busca una app en la tienda para instalarla | `nombre` | — |
| `medios.saltar` | Adelanta o atrasa esa cantidad de segundos (negativo = atrás) | `segundos` | — |
| `medios.info` | Dice qué está sonando | — | — |
| `clima.decir` | Clima actual y pronóstico de 4 días | `ciudad` | — |
| `noticias.leer` | Titulares de hoy | `tema` | — |
| `info.buscar` | Busca en Wikipedia | `tema` | — |
| `recordatorio.listar` | Dice los recordatorios | — | — |
| `launcher.cambiar` | Muestra, saca o cambia algo del inicio. clave: nombre, saludo, reloj, fecha, chips, widget_sistema, widget_musica, widget_notas, widget_red, esfera, marca, dock (chico/normal/grande), dock_apps (qué apps van primero en la barra; las demás quedan. Para dejar únicamente algunas: "solo: a, b"), ciudad, noche_desde, noche_hasta, voz (si/no), voz_volumen, tono_voz (Algieba, Charon, Orus, Alnilam, Iapetus), animaciones, intro, sonidos, autolimpieza (borra dibujos y charla a los 5 min), viaje_sonido, cine_auto, omitir_anuncios. valor: si/no, texto o número | `clave`, `valor` | — |
| `launcher.restaurar` | Deja el inicio como de fábrica | — | — |
| `animacion.ver` | Muestra una animación | `cual` | — |
