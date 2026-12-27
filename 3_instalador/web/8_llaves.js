/* Las llaves de Orión: de dónde salen y cómo se cargan, con la animación a la vista y cada sitio a un toque. */
function bot(q, t, i, s) { return '<button class="bt ' + (s || 'pri') + '" data-q="' + q + '">' + (i === 'b-arrow-square-out' ? t + I(i, 'der') : I(i) + t) + '</button>'; }
var LLA = [
  { de: 17.1, t: 'Entrar en Google', c: '#78a6ff', s: 'En aistudio.google.com, el sitio oficial', bot: bot('google', 'Abrir Google AI Studio', 'b-arrow-square-out'), d: ['Se abre el sitio oficial en su navegador. Arriba tiene que decir google.com.', 'Entre con la misma cuenta del celular. No hace falta crear otra.', 'La primera vez muestra las condiciones: marque la casilla y acepte.'] },
  { de: 39.967, t: 'Crear la llave', c: '#b58cff', s: 'Un botón, un nombre, y copiarla', bot: bot('google', 'Abrir Google AI Studio', 'b-arrow-square-out', 'dos7'), d: ['Toque «Create API key», arriba. Si el navegador lo traduce, dice «Crear clave de API».', 'Póngale de nombre Orión. El proyecto ya viene elegido. Toque «Create key».', 'Toque las dos hojitas al lado de su llave: queda copiada.', '¿Ya había una en la lista? Sirve igual: cópiela.'] },
  { de: 65.967, t: 'Pegarla en Orión', c: '#5fe0b0', s: 'Un solo toque', bot: bot('pegar', 'Pegarla en Orión', 'f-clipboard-text'), d: ['Se abren las llaves de Orión en el control de su celular. Ahí toque Pegar.', 'Reconoce de quién es y la prueba. Cuando dice Activa, ya puede pensar.', 'Se guarda cifrada, en su celular y en su tele.', 'El control es otra app, OriónOS Remote. Si no la tiene, se baja de la web o desde su tele, en App móvil.'] },
  { de: 81.733, t: 'La segunda, en Groq', c: '#ffb08f', s: 'En console.groq.com, la de repuesto', bot: bot('groq', 'Abrir Groq', 'b-arrow-square-out') + bot('pegar', 'Pegarla en Orión', 'f-clipboard-text', 'dos7'), d: ['Elija «Continue with Google»: entra con la misma cuenta.', 'Toque «Create API Key». De nombre, Orión. Deje «No expiration» y toque «Submit».', 'Se muestra una sola vez: toque «Copy» antes de cerrar.', 'Vuelva y péguela igual que la otra.'] },
  { de: 112.033, t: 'Orión, despierto', c: '#8fa8ff', s: 'Dos llaves, y son suyas', mas: 'b-check', d: ['No se las pase a nadie. Si pierde una, bórrela en el mismo sitio y cree otra.', 'Son gratis y sin tarjeta. Cada una tiene un tope por día, que se renueva solo.', 'Lo que le dice a Orión viaja a esos servicios para que le conteste. En el plan gratis, Google puede usarlo para mejorar sus productos: no le cuente nada privado.'] }
];
var AYL = [['Está todo en inglés', '«Create API key» es crear la llave, «Copy» es copiar, «Submit» es enviar y «Done» es listo. O toque los tres puntos del navegador y elija Traducir.'],
  ['No veo dónde copiarla', 'En Google, toque la llave de la lista: se abre, y abajo dice «Copy key».'],
  ['El botón está gris', 'Pasa con cuentas del trabajo o de la escuela. Entre con una cuenta personal, de una persona mayor de 18 años.'],
  ['Me pide verificar el proyecto', 'Toque «Verify project» y después «Verify device». Muestra un código para escanear con un celular: si lo está haciendo desde este, abra el sitio en una computadora. O use la llave que ya viene en la lista.'],
  ['Orión dice que no anda', 'Una llave recién creada puede tardar un minuto. Espere y toque Probar. Si sigue igual, cópiela otra vez: tiene que ir entera.'],
  ['Perdí la de Groq', 'No se vuelve a mostrar. Cree otra, y borre la anterior en el mismo sitio.'],
  ['¿Y si no las pongo?', 'Las órdenes comunes andan igual: volumen, abrir aplicaciones, modos y apagar. Con llaves, además, conversa, mira la pantalla y dibuja.']];

/** modo: 'instala' (después de instalar), 'manual' (dentro del manual) o nada (suelta) */
P.llaves = function (modo) {
  var x, ins = modo === 'instala', fue = '', t0 = 0, falta = -1, dicho = false;
  function anota() { N.guarda('paso', ['llaves', modo || '', Date.now(), fue].join('|')); }
  function barra() { var b = $('sg'); if (!b) return; var ya = N.lee('llaves') === 'si'; b.className = 'bt' + (ya ? ' pri' : ''); b.textContent = ya ? 'Seguir' : 'Seguir sin llaves por ahora'; }
  /** deja a la vista la parte que sigue, y hace latir su botón */
  function guia(i, t) { qs('.bo7 .bt', V).forEach(function (b) { b.classList.remove('llama'); }); x.lleva(i); var p = qs('.pa7', V)[i], b = p && p.querySelector('.bt'); if (b) b.classList.add('llama'); if (t) { var r = $('re'); if (r) AV.style.bottom = Math.round(window.innerHeight - r.getBoundingClientRect().bottom + 14) + 'px'; aviso(t, 5200); } }
  function sitio(q) { toca('fuerte'); x.pausa(); fue = q; t0 = Date.now(); dicho = false; anota(); if (!N.sitio(q)) noAbre(q); }
  function noAbre(q) { fue = ''; hoja('<h2>No encontré un navegador</h2><p class="sub">Abra esta dirección en cualquier celular o computadora:</p><p class="dir7">' + (q === 'groq' ? 'console.groq.com/keys' : 'aistudio.google.com/apikey') + '</p><button class="bt pri" data-cierra="1">Entendido</button>'); }
  function abre(q) { fue = 'pegar'; dicho = false; N.guarda('llaves', 'si'); anota(); barra(); N.abreOrion(q); }
  /** el control se baja aparte: si falta, o es viejo, se explica de dónde */
  function pegar() {
    toca('fuerte'); x.pausa(); estado = JSON.parse(N.estado()); if (estado.remoteV >= 19) return abre('llaves'); falta = estado.remoteV || 0;
    var tele = function () { E.vuelve7 = true; E.desvio = 'Volver a las llaves'; ir('capitulo', 'celular'); };
    if (!estado.remote) return dosVias(tele, 'Falta el control en este celular', 'Las llaves se pegan en OriónOS Remote, la app con la que maneja la tele. Bájela, instálela y vuelva acá:');
    dosVias(tele, 'Su control es de una versión anterior', 'Le falta el botón Pegar. Baje la nueva e instálela encima: no se pierde nada.'); $('dv2').insertAdjacentHTML('afterend', '<button class="bt" id="h2">Abrirlo como está</button>'); $('h2').onclick = function () { toca(); cierraHoja(); abre('orion'); };
  }
  /** mientras tanto bajó el control: ya puede pegar */
  function llego() { estado = JSON.parse(N.estado()); if (falta < 0 || !(estado.remoteV > falta)) return false; falta = -1; cierraHoja(); guia(2, 'Ya tiene el control. Toque Pegarla en Orión.'); return true; }
  /** volvio de un sitio o de Orión: le dice qué sigue. copio: si guardó algo en el portapapeles mientras estaba afuera (no se mira qué) */
  function volvio(copio) {
    if (!fue || dicho || !x) return; dicho = true; var q = fue; fue = ''; anota(); estado = JSON.parse(N.estado()); barra();
    if (q === 'pegar') { if (E.groq7) guia(4, '¿Dijo Activa? Entonces Orión ya está despierto.'); else guia(3, '¿Dijo Activa? Falta la segunda, en Groq.'); return; }
    if (q === 'groq') E.groq7 = true; if (copio === false) { if (Date.now() - t0 > 2500) guia(q === 'groq' ? 3 : 1, 'Todavía no copió la llave. Vuelva al sitio y cópiela.'); return; }
    guia(q === 'groq' ? 3 : 2, copio ? 'Ya la copió. Ahora toque Pegarla en Orión.' : '¿Ya la copió? Toque Pegarla en Orión.'); if (q === 'groq') { var b = qs('.pa7', V)[3].querySelectorAll('.bt'); b[0].classList.remove('llama'); b[1].classList.add('llama'); }
  }
  return conVideo({ clip: 'k', lista: LLA, dura: 126.467, tit: 'Las llaves de Orión', ini: ['Para que piense, una llave', 'Es gratis, y se crea una sola vez'], fin: 125500, mini: 'k', alFin: 0, barra: ins ? '<button class="bt" id="sg"></button>' : '',
    pie: fila('d-question', '¿Algo no le sale?', 'El idioma, los botones y lo que puede pasar', { b: 1, id: 'ay7', fin: FLE }) + (modo === 'manual' ? '<button class="bt pri" id="sg" style="margin-top:14px">Seguir: ' + CAP.inicio.t + '</button>' : ''),
    entra: function (k) {
      x = k; if (ins) E.pila = [['listo', null]]; anota(); qs('[data-q]', V).forEach(function (b) { b.onclick = function () { b.classList.remove('llama'); var q = b.getAttribute('data-q'); if (q === 'pegar') pegar(); else sitio(q); }; });
      $('ay7').onclick = function () { toca(); x.pausa(); hoja('<h2>¿Algo no le sale?</h2><div style="height:6px"></div>' + marcas(AYL) + '<button class="bt" data-cierra="1">Volver</button>'); };
      if ($('sg')) $('sg').onclick = function () { toca(); if (ins) ir('listo'); else ir('capitulo', 'inicio'); }; if (ins) barra();
      if (E.llega7) { var q = E.llega7; E.llega7 = ''; fue = q; t0 = 0; x.posa(q === 'groq' ? 3 : q === 'pegar' ? 3 : 2); setTimeout(function () { volvio(); }, 700); }
      else if (E.vuelve7) { estado = JSON.parse(N.estado()); x.posa(2); setTimeout(function () { if (actual === 'llaves') guia(2, estado.remote ? 'Ya tiene el control. Toque Pegarla en Orión.' : ''); }, 700); } E.vuelve7 = false;
    },
    oye: { sitio: function (r) { noAbre(r.q); }, foco: function (r) { if (fue) volvio(r.copia == null ? undefined : r.copia > t0); }, vuelve: function () { if (!llego()) setTimeout(function () { volvio(); }, 2400); } },
    sale: function () { N.guarda('paso', ''); AV.style.bottom = ''; } });
};
