# ARCANUM, el juego: plan maestro

22 de diciembre de 2026 · OrionCodeLabs33

ARCANUM es un juego de peleas de magia para tu TV, todo en 3D, con el celular como mando. Trae 33 magos, una historia de 33 capítulos y un rival que aprende cómo jugás. El arte, la historia, las reglas y la prueba técnica ya están hechos; lo que sigue es programar el juego.

![Logo de ARCANUM](img/logo.jpg)

## Qué ya está hecho

| Pieza | Qué es |
|---|---|
| Historia | El mundo, sus secretos y los 33 capítulos. Está en la pestaña Historia |
| Magos | 33 modelos en 3D con 99 hechizos, 33 Sellos y 33 transformaciones, sin repetir. Pestaña Los 33 |
| Reglas y rival | Programados y probados con miles de peleas simuladas. Pestaña Pelea y modos |
| Logo | En oro 3D, en vectores y como ícono |
| Película de apertura | 1 minuto 58, narrada, sobre pergaminos |
| Animación de inicio | 9,4 segundos, con sonido |
| Sonido | 33 magias, 16 golpes y la música de la película y del inicio |
| Gráficos | Una arena de noche con dos magos, medida en tu TV |

## El juego en una página

- Todo es 3D: los magos, las arenas y los menús. El mundo plano queda en la película, porque así era Nexaria antes de romperse.
- Dos magos pelean en una arena redonda, al mejor de tres rondas de 60 segundos.
- El celular es el mando. El ataque definitivo, el Sello, se dibuja con el dedo.
- Se juega contra la TV en cuatro niveles, o de a dos con dos celulares en la misma red Wi-Fi.
- Funciona sin internet y con la PC apagada. Se abre desde OrionOS, pero es una app aparte: al salir devuelve toda la memoria.

## Así se ve en tu TV

![Imagen dibujada por el chip de la TV](img/tv.jpg)

Esta imagen no es un boceto: la dibujó el chip de tu tele, a 1280 × 720. Tardó 15,3 milésimas de segundo por cuadro, que son 65 cuadros por segundo. Tiene dos magos de 8.800 triángulos, sombras, charcos que reflejan, rayos y resplandor.

| La misma escena en tu TV | Tiempo por cuadro | Cuadros por segundo |
|---|---|---|
| Con toda la luz calculada en vivo | 167 ms | 6 |
| Con la luz horneada | 15,3 ms | 65 |

La diferencia está en hornear la luz. Lo que no cambia, como la luna sobre las paredes, se calcula una sola vez antes de instalar y queda guardado en las texturas. La TV solo resuelve lo que se mueve: la sombra de los magos, los reflejos y el color de la magia sobre el piso.

La medición de la versión rápida es corta: 60 cuadros, una sola vez. La prueba larga, con la pelea entera, es lo primero de la etapa 1.

## Los 33, juntos

![Los 33 magos](img/los33.jpg)

## La película de apertura

![Nueve momentos de la película](img/pelicula.jpg)

El narrador cuenta el mundo mientras una pluma lo dibuja sobre pergaminos. Cuando la Hoja se parte, la película pasa a 3D, igual que el mundo. Quién es el que narra se descubre en el capítulo 32.

## Con qué está hecho

- **Imagen.** Todo sale de código: un motor 3D propio que calcula cada cuadro. No hay un modo especial que genere el video solo.
- **Voz.** El narrador es una voz de Gemini. Falta la del presentador que dice los nombres, porque hoy se terminó el cupo gratis del día.
- **Música y efectos.** Los hace un sintetizador propio. La música de Gemini es paga desde la API, y no tiene un generador de efectos sueltos.

## Presupuesto de memoria

El juego tiene un tope de 120 MB. La TV tiene 932 MB en total y entre 230 y 290 libres.

| Parte | Tope |
|---|---|
| Programa y reglas | 40 MB |
| Una arena con su luz horneada | 25 MB |
| Dos magos | 8 MB |
| Efectos y letras | 12 MB |
| Imágenes de pantalla | 20 MB |
| Sonido y voces | 15 MB |

En espacio apunta a menos de 80 MB instalado, sin contar la película; quedan 1,6 GB libres.

## Etapas

Cada etapa termina con una versión instalada en la TV y jugable. No se pasa a la siguiente sin cumplir la última columna.

| Etapa | Qué se puede jugar al final | Se aprueba si |
|---|---|---|
| 1. Primer choque | Nadir contra Zyra en el Anfiteatro, con tu celular. Rival en sus cuatro niveles | Mantiene 60 cuadros durante 20 minutos y hay menos de 100 ms entre el dedo y la pantalla |
| 2. La pelea completa | Sello con el dedo, Forma, Ruptura, sonido, menús, película y animación de inicio | La Ruptura no congela la imagen y no se pasa de 120 MB |
| 3. De a dos | Uno contra uno con dos celulares, y Entrenamiento | El segundo jugador entra con un código QR, sin instalar nada raro ni escribir direcciones |
| 4. Los 33 | Tres tandas de once magos, con sus arenas | Ningún mago gana más del 55 % en las peleas simuladas |
| 5. La historia | Los 33 capítulos y el final | Se termina de punta a punta sin trabas |
| 6. Torneo y creación | Torneo, Crear mago y Espectáculo | Un mago nuevo se carga sin tocar código |

## Riesgos y plan B

| Riesgo | Qué se hace |
|---|---|
| La TV se queda sin memoria. Pasó en una prueba de hoy: Android cerró la entrada HDMI para hacer lugar | El juego se mide a sí mismo y, si falta memoria, Android lo cierra a él antes que a lo demás |
| Demasiados efectos juntos bajan el ritmo | La resolución baja sola, hasta 540p, y vuelve cuando se calma |
| El Wi-Fi tuvo picos de 31 ms y un golpe puede llegar tarde | El celular manda el estado de los botones 60 veces por segundo, así un dato perdido no se nota. Plan B: un joystick Bluetooth |
| La TV se calienta y baja el ritmo | La etapa 1 mide 20 minutos seguidos |
| Son 33 magos y no se termina | Van por tandas. Después de cada una hay un juego completo |
| El nombre ARCANUM | En casa no hay problema. Para publicarlo, sí: existe un juego de 2001 con ese nombre, declarado marca registrada. Conviene otro nombre y consultar a un abogado |

## Decisiones que faltan

Si no cambiás nada, se usa la opción recomendada.

- **Yermo.** Pediste antimagia, demonio y espada gigante, y esa idea recuerda a Asta, de Black Clover. Recomendado: dejarlo como está, con su propio aspecto y su propia historia. Si algún día lo publicás, conviene revisarlo.
- **Magos desbloqueados.** Recomendado: los 33 disponibles desde el primer día, para que cualquiera pueda elegir. La historia regala trajes y arenas, no magos.
- **Dónde se va a jugar.** Recomendado: primero solo en tu casa. Si querés publicarlo, el nombre se elige antes de grabar al presentador.
