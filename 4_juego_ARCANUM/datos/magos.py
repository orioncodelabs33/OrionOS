# -*- coding: utf-8 -*-
"""Los 33 de ARCANUM. Fuente unica: de aca salen el documento, los modelos 3D, el video de presentacion y, despues, el juego."""
CASAS=[('Tierra','#b08a5a'),('Tormenta','#35c4f0'),('Brasa','#ff6a1f'),('Marea','#2f8fd8'),('Savia','#57b84a'),('Sombra','#7a5cff'),('Alba','#ffc94a'),('Hora','#c9a15a'),('Hueso','#cfd8c0'),('Forja','#e08a3c'),('Sin Tinta','#ff3b5c')]
# stats: daño, velocidad, alcance, defensa, dificultad (1 a 5)
M=[]
def m(n,nombre,titulo,magia,col,col2,st,estilo,lore,desea,pas,h1,h2,h3,sello,forma,deb):
    M.append(dict(n=n,nombre=nombre,titulo=titulo,magia=magia,col=col,col2=col2,st=st,estilo=estilo,lore=lore,desea=desea,pasiva=pas,h1=h1,h2=h2,h3=h3,sello=sello,forma=forma,debil=deb,casa=(n-1)//3))
# ---------------- TIERRA ----------------
m(1,'Nadir','El Ancla','Gravedad','#7a3dff','#cdb4ff',(4,2,3,4,3),'Control',
 'Nació en el borde de la Hoja, donde todo lo que se suelta se pierde. De chico vio caer su casa y aprendió a sostener. Ganó la primera noche de ARCANUM, y con ese golpe partió el mundo. No duerme desde entonces: cree que si afloja, todo termina de caer.',
 'un suelo que no se termine',
 ('Peso Propio','cuanto más cerca está el rival, más lento se mueve'),('Pozo','una esfera negra que arrastra todo lo que pasa cerca'),('Caída','levanta al rival y lo estrella contra el piso'),('Órbita','rocas que giran a su alrededor, frenan un ataque y salen disparadas'),
 ('Punto Cero','comprime la arena entera en un solo punto'),('Horizonte','una silueta negra con un anillo de luz; nada lo hace retroceder'),'En el aire no puede anclarse')
m(2,'Dolmen','El Guardián','Piedra','#9c9a7a','#7fd06a',(5,1,2,5,1),'Muralla',
 'Fue la puerta del Anfiteatro. Estuvo mil años parado en el mismo lugar, hasta que la Rasgadura le dio piernas. Habla una vez por día y elige bien las palabras. Bajo sus pies había una tumba, y nunca dijo de quién era.',
 'una puerta que no haga falta cuidar',
 ('Cantera','cada tres golpes recibidos, el siguiente no le hace nada'),('Menhir','una columna brota debajo del rival'),('Derrumbe','embiste como un alud y rompe la guardia'),('Losa','levanta un muro que puede patear hacia adelante'),
 ('Círculo de Piedra','siete megalitos caen en ronda y se cierran'),('Montaña','duplica su tamaño y no se lo puede derribar'),'Es el más lento de todos')
m(3,'Duna','La Que No Se Queda','Arena','#e6b45c','#fff0c0',(3,4,4,2,3),'Escurridiza',
 'Cruzó el desierto tantas veces que el desierto la siguió. Su pueblo se escurrió por la Rasgadura como arena en un reloj. Ella juntó un puñado antes de que cayera el último grano y lo lleva colgado del cuello. Cada grano tiene un nombre.',
 'un oasis donde su gente pueda quedarse',
 ('Arenas Movedizas','donde se queda quieta, el piso traga los pies del rival'),('Látigo de Arena','un azote largo que atraviesa la guardia baja'),('Espejismo','se deshace en arena y se arma detrás del rival'),('Tolvanera','una nube que corta y tapa la vista'),
 ('Mar de Dunas','una ola de arena cruza la arena de lado a lado'),('Fulgurita','la arena se vuelve vidrio y cada golpe deja astillas'),'El agua la vuelve pesada')
# ---------------- TORMENTA ----------------
m(4,'Zyra','La Supercelda','Rayo','#19b9e6','#d6fbff',(3,5,3,2,3),'Ráfagas',
 'Lleva un rayo adentro desde que nació y nunca pudo abrazar a nadie. Mientras el mundo fue plano, su tormenta era un dibujo; ahora quema. Perdió la primera noche y entrena para una revancha que ya no está segura de querer.',
 'un cielo en calma',
 ('Estática','cada cuarto golpe suelta una descarga extra'),('Chispazo','un rayo corto, casi sin aviso'),('Relámpago','atraviesa al rival y deja la descarga en el camino'),('Ojo de Tormenta','un anillo eléctrico que empuja todo hacia afuera'),
 ('Cielo Roto','tres rayos que persiguen al rival'),('Supercelda','camina adentro de su propia tormenta'),'Se queda sin Tinta enseguida')
m(5,'Siroco','El Caminante','Viento','#9fe8d0','#f2fff8',(2,5,3,2,3),'Aéreo',
 'Nunca durmió dos noches en el mismo lugar. Les enseña a respirar a los que tienen demasiado adentro; Zyra fue su alumna. Dicen que una vez detuvo una guerra soplando una vela. Él aclara que era un candelabro.',
 'un camino que vuelva',
 ('Paso de Aire','salta dos veces y puede quedarse flotando'),('Filo de Aire','un corte curvo que va, dobla y vuelve'),('Ráfaga','empuja al rival hasta el borde'),('Remanso','una burbuja donde los proyectiles se frenan'),
 ('Respiración del Mundo','inhala y lo levanta; exhala y lo lanza'),('Ciclón','no vuelve a tocar el suelo'),'Sus golpes son livianos')
m(6,'Eco','La Campanera Ciega','Sonido','#ff6fb0','#ffe0f0',(3,3,4,2,4),'Ritmo',
 'Nació sin ojos en un mundo dibujado y fue la única a la que no le importó. Escucha el borde de las cosas. La noche de la Rasgadura oyó dos ruidos: el papel al romperse y, muy abajo, una goma que empezaba a frotar.',
 'una canción que no se apague',
 ('Oído Fino','tiene el doble de tiempo para una guardia perfecta'),('Nota','un anillo sonoro que rebota en las paredes'),('Golpe de Gong','una onda corta que tumba'),('Silencio','una zona donde nadie puede lanzar magia'),
 ('Gran Acorde','todo lo que golpeó en la ronda vuelve a sonar junto'),('Resonancia','cada ataque se repite medio segundo después'),'Si le cortan el ritmo, pierde la carga')
# ---------------- BRASA ----------------
m(7,'Ascua','La Guardiana del Fogón','Fuego','#ff7a1f','#ffe08a',(4,3,4,2,3),'Trampas',
 'Cuida el único fuego de su pueblo y no duerme desde entonces. Le enseñaron que si se apagaba, se apagaban todos. Nunca le dijeron que el fuego era ella.',
 'una llama que no necesite guardiana',
 ('Rescoldo','pisar sus brasas quema'),('Semilla de Fuego','planta una brasa en el piso, hasta cuatro'),('Lengua de Fuego','un arco de llamas que barre'),('Fogonazo','estalla la brasa más cercana y la impulsa hacia atrás'),
 ('Último Carbón','enciende todas las brasas a la vez'),('Ceniza Viva','cada paso deja fuego'),'De cerca y sin brasas pega poco')
m(8,'Caldera','La Madre del Volcán','Lava','#ff4a12','#ffb35a',(5,1,3,4,2),'Demoledora',
 'Duerme adentro de un volcán porque afuera tiene frío. Cuando se enoja tiembla la tierra, y cuando se ríe también. Adoptó a todos los que se quedaron sin casa la noche de la Rasgadura. Son ciento doce y les cocina ella.',
 'una mesa donde entren todos',
 ('Sangre Espesa','cuando la golpean, salpica lava'),('Bocanada','una bola de lava que deja un charco'),('Puño Magma','un golpe lento que nadie interrumpe'),('Costra','se cubre de basalto y estalla al romperse'),
 ('Erupción','el piso se raja y sube el volcán'),('Corazón Abierto','lava pura: pega más y se consume'),'El frío la endurece y la frena')
m(9,'Hollín','El Ladrón de Chimeneas','Humo','#6d6a75','#ff9a4a',(3,5,2,1,4),'Emboscada',
 'Creció en los techos, entre chimeneas. Robó de todo menos lo que le encargaron: el estuche de la Pluma estaba vacío. Nadie le cree, y es la única vez en su vida que dice la verdad.',
 'una puerta que se abra sin ganzúa',
 ('Manos Rápidas','cada golpe roba un poco de Tinta'),('Bomba de Hollín','una cortina de humo donde desaparece'),('Por la Chimenea','se hace humo y pasa a través de un ataque'),('Chispero','enciende el humo que quedó en el aire'),
 ('Noche de Tizne','todo se vuelve negro y llegan cinco cortes'),('Sin Cuerpo','uno de cada dos golpes lo atraviesa'),'El viento lo deja a la vista')
# ---------------- MAREA ----------------
m(10,'Escar','El Discípulo','Hielo','#8fdcff','#ffffff',(3,2,3,5,3),'Contraataque',
 'Congeló a su maestro para que no se volviera Hueco. Desde entonces lo lleva a la espalda, en un bloque de hielo, y cada noche le cuenta lo que pasó. A veces se queda esperando la respuesta.',
 'el segundo anterior',
 ('Escarcha','quien golpea su guardia queda más lento'),('Carámbano','una lanza de hielo'),('Pista Helada','congela el piso: él patina, el rival resbala'),('Aguante Glacial','espera el golpe y congela al que lo dio'),
 ('Espejo','un doble de hielo repite todo lo que hace'),('Glaciar','avanza sin que nada lo detenga'),'Los agarres rompen su defensa')
m(11,'Abisal','El Buzo','Agua profunda','#0f7f8c','#ffe27a',(4,2,3,4,3),'Presión',
 'Bajó a buscar el fondo del mar y encontró madera. Subió sin aire y sin palabras. Nunca más se sacó la escafandra: dice que no es para respirar, es para que no le lean la cara.',
 'un fondo',
 ('Presión','en sus charcos, cada segundo duele más'),('Ancla','la lanza, engancha y trae'),('Marejada','una ola que empuja e inunda'),('Burbuja','encierra al rival y lo hace flotar'),
 ('Fosa','la arena se hunde a oscuras y algo enorme pasa por abajo'),('Mil Brazas','abre la escafandra y sale el mar'),'Fuera del agua es lento')
m(12,'Bruma','La Que Tapa','Niebla','#b9b4d6','#ffffff',(2,4,3,2,4),'Engaño',
 'Cubre las rasgaduras con niebla para que nadie se asuste. Lo hizo tantas veces que ya no sabe qué hay debajo de ella misma. Habla bajito y siempre dice que está todo bien.',
 'una mañana clara',
 ('Velo','si se queda quieta, desaparece'),('Aliento Frío','un banco de niebla que frena y esconde'),('Otra Yo','deja una copia que revienta al tocarla'),('Disolverse','durante un segundo nada la toca'),
 ('Día Sin Horizonte','todo se vuelve blanco y hay tres Brumas'),('Banco de Niebla','solo se la ve cuando ataca'),'El fuego y la luz la delatan')
# ---------------- SAVIA ----------------
m(13,'Ceiba','El Árbol Que Camina','Plantas','#57b84a','#d8ff9a',(3,2,4,5,2),'Agarres',
 'Era un árbol del fondo hasta que un día decidió caminar. Kaelum la dibujó para tapar un hueco en el paisaje. Ella lo sabe y no le guarda rencor: igual dio sombra.',
 'raíces para todos',
 ('Fotosíntesis','quieta, se cura de a poco'),('Enredadera','raíces que atrapan los pies a distancia'),('Rama Larga','agarra desde lejos y estrella'),('Corteza','se blinda y recupera algo de vida'),
 ('Raíz Madre','la arena entera se vuelve raíces'),('Bosque','crece y ocupa media arena'),'Le cuesta alcanzar a los rápidos')
m(14,'Micelia','La Red','Hongos','#b6e84a','#e8a0ff',(3,2,4,3,4),'Preparación',
 'Todo lo que cae en el bosque le pasa por debajo, y ella se entera. Cría Huecos: les presta una lucecita y los sienta a tomar té. Dice que no están vacíos, que están esperando.',
 'un bosque donde nada se tire',
 ('Esporas','cada golpe deja una; con cinco, el rival se envenena'),('Seta Saltarina','un hongo que hace rebotar al que lo pisa'),('Nube de Esporas','un gas que se queda flotando'),('Red','viaja por debajo de un hongo a otro'),
 ('Florecer','brotan todas las esporas pegadas al rival'),('Colonia','se divide en tres Micelias chiquitas'),'Necesita tiempo para prepararse')
m(15,'Jauría','La Que Corre Con Ellos','Bestias','#c4553a','#ffe9d0',(4,4,2,2,3),'Asalto',
 'La crió una manada de tinta. Nunca supo cuál de las lobas era su madre y decidió que todas. Huele las mentiras. El olor de Yermo la asustó porque no había nada que oler.',
 'un bosque sin cazadores',
 ('Manada','una loba pelea a su lado y ataca sola'),('¡Busca!','la loba muerde y no suelta'),('Zarpazo','tres garras avanzando'),('Aullido','entra otra loba y corren más rápido'),
 ('Cacería','siete lobas salen de los bordes'),('Loba Mayor','una loba enorme con forma de mujer'),'Si cae la loba, pierde media pelea')
# ---------------- SOMBRA ----------------
m(16,'Ombra','La Sin Contorno','Sombra','#4a35c8','#b8a6ff',(4,4,3,1,5),'Por la espalda',
 'No tiene contorno, y en la Hoja nadie creyó que existiera. La noche de la Rasgadura aparecieron las sombras y, por primera vez, alguien la miró a los ojos. No piensa volver a ser invisible.',
 'su propia línea',
 ('Doblez','desde atrás pega un tercio más'),('Mano Larga','una sombra que repta y agarra los tobillos'),('Hundirse','entra en el piso y sale en otro lado'),('Apagón','apaga la luz y se traga los proyectiles'),
 ('Eclipse','deja la arena a oscuras: solo se ven los ojos'),('Doble Filo','su sombra pelea por su cuenta'),'A plena luz es débil')
m(17,'Vigilia','La Que No Duerme','Sueños','#5a6bd8','#ffe9a8',(2,3,4,2,4),'Hipnosis',
 'Cuida los sueños de los demás para que no se escapen, y por eso no duerme. Desde la Rasgadura todos sueñan lo mismo: una hoja blanca. Y en esa hoja, alguien respira.',
 'una siesta',
 ('Sopor','sus golpes dan sueño; al llenarse, el rival se duerme'),('Contar Ovejas','ovejas de luz que saltan hacia el rival'),('Sonámbula','esquiva sola el próximo ataque'),('Pesadilla','deja una criatura agazapada en el piso'),
 ('Noche Once','la arena se da vuelta y el rival pelea contra su miedo'),('Despierta','abre el tercer ojo y ve un segundo antes'),'Si la apuran, se quiebra')
m(18,'Antifaz','El Ladrón de Caras','Copia','#f0e4d0','#d4143c',(3,3,3,3,5),'A tu medida',
 'Empezó copiando risas. Después caras, después magias. Una noche se sacó todas las máscaras y abajo no había nadie. Mandó a robar el estuche de la Pluma por encargo de alguien que lloraba mientras le pagaba.',
 'una cara para él solo',
 ('Tres Máscaras','antes de pelear elegís tres poderes de los otros 32: cada uno es una máscara'),('Máscara Uno','el primer poder que elegiste'),('Máscara Dos','el segundo poder que elegiste'),('Máscara Tres','el tercer poder que elegiste'),
 ('Baile de Máscaras','lanza los tres poderes juntos y suma uno del rival'),('Cara Prestada','se convierte en su rival, con Sello y todo'),'Las copias pegan un poco menos que el original')
# ---------------- ALBA ----------------
m(19,'Cenit','La Jueza','Sol','#ffc63a','#fff7d8',(5,2,4,3,3),'Sentencias',
 'Es la melliza de Nadir. A ella le tocó donde el sol no se pone y a él, el borde. Juzga con la luz encima, porque al mediodía nadie puede mentir. No le perdona a su hermano haber roto el mundo. Tampoco puede dejar de buscarlo.',
 'un mediodía con sombra para dos',
 ('Mediodía','cada diez segundos su próximo hechizo sale al doble'),('Lanza Solar','una lanza de luz que atraviesa'),('Sentencia','una columna de luz cae donde estaba el rival'),('Corona','un estallido de rayos que encandila'),
 ('Juicio del Mediodía','el sol baja a la arena'),('Cenital','pelea en el aire, sin sombra y sin agarres'),'Levanta tarde la guardia')
m(20,'Prisma','La Que Junta Colores','Color','#ff8ad8','#8af0ff',(3,4,4,2,4),'Cambiante',
 'Kaelum la pintó al final, con lo que quedaba en cada tintero. Por eso es un poco de todos y no se parece a nadie. Cuando el Borrador pasa, lo primero que se lleva es el color, y ella siente que le falta algo adentro.',
 'un color que todavía no exista',
 ('Espectro','cambia entre rojo que pega, amarillo que corre y azul que aguanta'),('Refracción','un rayo que se abre en tres'),('Facetas','cristales que desvían lo que les tiran'),('Salto de Color','cambia de color y se desliza'),
 ('Luz Blanca','junta todos los colores en un solo rayo'),('Caleidoscopio','se separa en tres: roja, amarilla y azul'),'Cada color deja un flanco abierto')
m(21,'Faro','El Viejo de la Luz','Luz guía','#fff0b8','#2f4a78',(4,1,5,3,2),'Francotirador',
 'Prendió la misma luz cuarenta años para barcos que nunca llegaron. La noche de la Rasgadura vio llegar uno: venía de arriba, y adentro había alguien. No se lo contó a nadie porque nadie le preguntó.',
 'un barco',
 ('Haz','el rival iluminado no puede esconderse'),('Destello','un fogonazo que ciega'),('Haz Largo','un rayo sostenido que se puede mover'),('Boya','deja una luz que dispara sola'),
 ('Luz del Fin del Mundo','el haz da una vuelta completa a la arena'),('Faro Encendido','se planta: no camina, pero llega a todos lados'),'De cerca está perdido')
# ---------------- HORA ----------------
m(22,'Ayer','El Que Ya Lo Vio','Tiempo','#d8b06a','#7ff0e0',(3,3,3,2,5),'Correcciones',
 'Vio terminar este torneo treinta y dos veces, siempre igual: en blanco. Esta es la número treinta y tres. No lo cuenta para no asustar, pero llega temprano a todos lados.',
 'un mañana que no conozca',
 ('Déjà Vu','el mismo ataque nunca lo lastima dos veces igual'),('Segundero','una aguja que va y vuelve'),('Dos Segundos','vuelve a donde estaba, con la vida que tenía'),('Pausa','congela un instante lo que haya cerca'),
 ('Mañana','sus últimos golpes vuelven a caer'),('Reloj Roto','el rival vive en cámara lenta'),'Sin rebobinar es frágil')
m(23,'Sutura','La Costurera','Hilos','#e8ecf5','#9aa8c8',(3,3,4,2,4),'Enlaces',
 'Cose las rasgaduras con un hilo que saca de su propio contorno. Cada puntada la deja un poco más borrosa. Si le preguntan por qué sigue, contesta que alguien tiene que hacerlo y que además ya enhebró la aguja.',
 'un ovillo que no se acabe',
 ('Puntada','cada golpe deja un hilo atado al rival'),('Aguja','la lanza y queda cosida al rival'),('Tirón','tira de todos los hilos a la vez'),('Remiendo','se cose lo que perdió en los últimos segundos'),
 ('Dobladillo','dobla la arena como tela y cose al rival adentro'),('Deshilachada','se desarma en una red que cubre la arena'),'Cada hechizo le cuesta un poco de vida')
m(24,'Azar','El Jugador','Suerte','#17b978','#ffd94a',(3,3,3,3,2),'Apuestas',
 'Le apostó su nombre a un desconocido y lo perdió. El que usa ahora se lo ganó a otro. No cree en el destino: cree en las probabilidades, que son peores. Es el único al que Ayer nunca pudo adivinar.',
 'una apuesta que valga la pena perder',
 ('Racha','cada golpe seguido sube la suerte del próximo'),('Dado','el número que sale es la fuerza del golpe'),('Carta Marcada','una de cuatro: lanza, escudo, cura o bomba'),('Doble o Nada','el próximo golpe vale el doble o cero'),
 ('La Casa Siempre Gana','gira la ruleta y cae uno de seis premios'),('Racha Ganadora','solo salen cincos y seis'),'A veces sale uno')
# ---------------- HUESO ----------------
m(25,'Osario','El Que Recuerda','Huesos','#e6e0c8','#7fe0a0',(3,3,3,4,2),'Armadura',
 'Escribe en huesos el nombre de cada uno que el Borrador se llevó. Tiene cuatro mil y los sabe de memoria. No es siniestro: es el único que les hace lugar a los que faltan. En las fiestas baila mejor que nadie.',
 'una lista vacía',
 ('Armazón','cada ocho segundos, los huesos frenan un golpe'),('Fémur','gira, se clava y lo puede llamar de vuelta'),('Espinazo','una columna que usa de látigo y gancho'),('Caja Torácica','costillas que encierran al rival'),
 ('Danza de los Nombres','los que faltan bailan en ronda y golpean'),('Coloso de Hueso','dos brazos gigantes pelean por él'),'Los golpes pesados lo desarman')
m(26,'Réquiem','El Campanero','Almas','#7fd8e8','#eaffff',(4,2,3,3,3),'Castigo',
 'Acompaña a los que se van hasta la orilla de la hoja. Nunca llevó a nadie antes de hora y nunca llegó tarde. Para los Huecos su campana no suena: no están muertos. Alguien los guarda.',
 'una despedida sin apuro',
 ('Última Campanada','una vez por pelea, cae y se levanta por cuatro segundos'),('Fuego Fatuo','tres almas que persiguen'),('Badajo','un campanazo que aturde'),('Procesión','una fila de almas cruza y corta el paso'),
 ('Doce Campanadas','doce golpes, cada uno más fuerte'),('La Orilla','media arena se vuelve orilla y llama al rival'),'Sus ataques avisan')
m(27,'Carmín','La Sedienta','Tinta roja','#d4143c','#ffb0c0',(4,4,2,1,4),'Riesgo',
 'Se destiñe desde que nació y se mantiene con tinta ajena. Pide permiso siempre; casi nadie se lo da. Tiene un cuaderno con todo lo que debe y piensa pagarlo.',
 'un rojo que no se vaya',
 ('Deuda','parte del daño que hace vuelve como vida'),('Alfileres','tres agujas de tinta en abanico'),('Sorbo','agarra a media distancia y bebe Tinta'),('Salpicadura','gasta vida y lanza un filo rojo'),
 ('Vals Rojo','una danza de cuchillas que la cura'),('Rojo Vivo','ataca sin parar mientras se consume'),'Empieza cada ronda con menos vida')
# ---------------- FORJA ----------------
m(28,'Yunque','El Herrero','Metal','#9fb0c0','#ff8a2a',(5,2,2,5,1),'Pesado',
 'Forja columnas para sostener el cielo. Ya puso noventa y el cielo sigue bajando. Quiso forjar otra Pluma y le salió una espada. Se la dio a un chico que la necesitaba más que él.',
 'un cielo que se sostenga solo',
 ('Temple','cada golpe que frena calienta el martillo'),('Martillazo','una grieta que corre por el piso'),('Lluvia de Clavos','clavos que caen y fijan al rival'),('Coraza','se pone una pieza de armadura, hasta tres'),
 ('Obra Maestra','forja un arma colosal y la deja caer'),('Metal Vivo','acero fundido con forma de hombre'),'Conduce la electricidad')
m(29,'Tuerca','La Inventora','Máquinas','#ffb02e','#3fd0c0',(3,3,4,2,3),'Construcción',
 'Tiene trece inventos que explotan y uno que no; todavía no sabe cuál es cuál. Encontró a Orión escondido en su taller, comiéndose las galletas, y en vez de gritar le arregló la nave.',
 'una máquina que arregle lo que no es máquina',
 ('Chatarra','lo que le rompen lo vuelve a usar'),('Torreta','arma una torre que dispara'),('Puño Cohete','sale volando y vuelve'),('Imán','junta el metal suelto y lo lanza'),
 ('Proyecto 14','se sube a un robot durante seis segundos'),('Sobrecarga','los cuatro brazos trabajan a la vez'),'Sin tiempo para construir, sufre')
m(30,'Kaelum','El Creador','Creación','#e0b04a','#fff2c8',(4,3,4,3,4),'Versátil',
 'Dibujó todo lo que existe y sabe exactamente qué hizo mal. Tachó a uno. A otro lo dejó sin tinta. Perdió la Pluma y pagó para que robaran el estuche vacío, así nadie se enteraba. Pelea en su propio torneo porque es la única forma que se le ocurrió de pedir perdón.',
 'una disculpa',
 ('Boceto','sus hechizos aparecen primero en líneas: puede amagar'),('Dibujar Arma','traza una espada, una lanza o un martillo'),('Mancha','un charco de tinta del que salen dibujos'),('Borrón y Cuenta Nueva','se limpia todo lo malo y cambia de lugar'),
 ('Firma','escribe su nombre a través de la arena'),('Primer Trazo','puro contorno de luz'),'Dibujar lleva tiempo: se lo puede cortar')
# ---------------- SIN TINTA ----------------
m(31,'Yermo','El Trazo Seco','Antimagia','#1a1418','#ff2f4a',(5,3,2,4,4),'Anula magia',
 'A Kaelum se le secó la pluma en un solo trazo. Quedó un surco sin color, y de ese surco nació un chico sin magia en un mundo hecho de magia. El surco casi atravesaba la hoja, y por ahí entró Atremexus, un demonio de la Mesa, más viejo que el papel, que se alimenta de tinta. Quiso comérselo y no encontró nada. Se quedó por curiosidad.',
 'un trazo propio, aunque salga torcido',
 ('Aura Muda','la magia pierde la mitad de su fuerza cerca de él. No usa Tinta: usa Furia, y la junta anulando hechizos'),('Cortahechizos','un tajo de Enmienda, su espada gigante, que parte cualquier hechizo; a tiempo, devuelve la mitad'),('Escudo de Atremexus','clava la espada y una mano negra traga toda la magia'),('Grilletes','cadenas que traen al rival y le sellan la magia tres segundos'),
 ('Enmienda','una sola raya que tacha la arena: borra toda la magia y vacía la Tinta del rival'),('Pacto de Atremexus','corona de cuernos, cuatro brazos y dos espadas. Cada golpe quema Tinta y le cuesta vida'),'Contra puños sin magia no tiene ventaja, y no ataca de lejos')
m(32,'El Borrador','El Primer Dibujo','Vacío','#f4f1ea','#ff5a5a',(4,3,4,2,5),'Anula la arena',
 'Fue lo primero que Kaelum dibujó. Tenía un brazo más largo que el otro. Lo tachó y dio vuelta la hoja. Del otro lado, a oscuras, aprendió a hacer lo que le hicieron: borrar. No odia el mundo. Quiere una hoja en blanco, porque en una hoja en blanco nadie salió mal.',
 'las líneas que le faltan',
 ('Goma','lo que pierde el rival tarda en poder recuperarse'),('Tachón','un garabato que avanza y raspa'),('Borrar','elimina un pedazo del piso o un proyectil'),('Página en Blanco','se borra y se vuelve a dibujar en otro lado'),
 ('Empezar de Nuevo','borra las barras y los botones durante cinco segundos'),('Hoja en Blanco','desaparece la arena: solo quedan los dos'),'Está sin terminar: aguanta poco')
m(33,'Orión','El Que No Estaba','Estrellas','#3f7dff','#eaf4ff',(3,4,5,2,4),'Constelaciones',
 'No lo dibujó nadie. Cayó por la Rasgadura desde afuera, donde hay otras hojas. Traía un mensaje y lo olvidó con el golpe: solo recuerda que era para quien sostiene la Pluma. Aprende las palabras de a una y a veces las usa mal a propósito.',
 'un recuerdo',
 ('Cinturón','tres estrellas lo acompañan y cada hechizo usa una'),('Fugaz','una estrella que cae en curva'),('Constelación','deja estrellas; al cerrarlas, golpean por las líneas'),('Años Luz','salta a cualquiera de sus estrellas'),
 ('El Cazador','la constelación entera se levanta y dispara'),('Nebulosa','polvo de estrellas: los golpes lo dispersan y se vuelve a armar'),'Necesita espacio y tiempo')
assert len(M)==33 and [x['n'] for x in M]==list(range(1,34))
_n=[a[0] for x in M for a in (x['pasiva'],x['h1'],x['h2'],x['h3'],x['sello'],x['forma'])]
_r={a for a in _n if _n.count(a)>1}; assert not _r,_r
if __name__=='__main__':
    print(len(_n),'ataques y poderes con nombre propio, ninguno repetido'); print('palabras de historia:',sum(len(x['lore'].split()) for x in M))
# version 2.0: nombres y explicaciones de lo que hace cada cosa hoy (textos2.py)
from textos2 import T as _T2
for _q in M:
    for _k,_v in zip(('pasiva','h1','h2','h3','sello','forma','uno'),_T2[_q['n']]): _q[_k]=_v
