/* OrionOS Instalador: base. Todo lo que ve la persona sale de aca; el trabajo con la tele lo hace la parte nativa (App). */
var N = window.App, D = document, V = D.getElementById('v'), FO = D.getElementById('fondo'), HO = D.getElementById('hoja'), VE = D.getElementById('velo'), AV = D.getElementById('aviso');
var E = { fam: '', vieja: false, son: true, T: {}, ip: '', rev: null, arc: true, red: {}, pila: [], modo: 'nuevo', clip: '' };
function $(i) { return D.getElementById(i); } function qs(s, r) { return Array.prototype.slice.call((r || D).querySelectorAll(s)); }
function I(n, c) { return '<svg class="ic ' + (c || '') + '" aria-hidden="true"><use href="#' + n + '"/></svg>'; }
function esc(s) { return String(s == null ? '' : s).replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; }); }
function lim(v, a, b) { return Math.max(a, Math.min(b, v)); }
function toca(t) { N.toca(t || ''); }
function aviso(t, ms) { AV.textContent = t; AV.classList.add('si'); clearTimeout(aviso.t); aviso.t = setTimeout(function () { AV.classList.remove('si'); }, ms || 3200); }
var estado = JSON.parse(N.estado()); E.red = estado; E.son = N.lee('sonido') !== 'no'; N.sonido(E.son);
var BO = { t: 28, b: 0, l: 0, r: 0, k: 0 };
window.bordes = function (t, b, l, r, k) { BO = { t: t, b: b, l: l, r: r, k: k }; var s = D.documentElement.style; s.setProperty('--t', t + 'px'); s.setProperty('--b', Math.max(k, b) + 'px'); s.setProperty('--l', l + 'px'); s.setProperty('--r', r + 'px'); if (E.acomoda) E.acomoda(); };
window.addEventListener('resize', function () { if (E.acomoda) E.acomoda(); });
/* si la pantalla cambio sola, el toque que iba al boton de la anterior no cae en el de la nueva */
var tocado = 0; D.addEventListener('pointerdown', function () { tocado = Date.now(); }, true);
D.addEventListener('click', function (e) { if (e.isTrusted && ir.sola && Date.now() - ir.cuando < 650) { e.stopPropagation(); e.preventDefault(); } }, true);

// ---------- pantallas ----------
var P = {}, oye = {}, sale = null, actual = '', dato = null;
/** cambia de pantalla; h = 'atr' si vuelve. Cada pantalla devuelve {html, entra, sale} */
function ir(n, d, h) {
  if (!P[n]) return; ir.cuando = Date.now(); ir.sola = ir.cuando - tocado > 700; cierraHoja(); var vieja = V.lastElementChild; if (sale) { try { sale(); } catch (e) {} } sale = null; oye = {}; E.acomoda = null; E.atras = null; clearInterval(ir.t);
  if (h !== 'atr' && actual && !NOPILA[actual]) E.pila.push([actual, dato]); if (h === 'nuevo') E.pila = []; actual = n; dato = d;
  var p = P[n](d) || {}, x = D.createElement('div'); x.className = 'p ' + (p.c || '') + ' entra' + (h === 'atr' ? ' atr' : ''); x.innerHTML = p.html; if (vieja) { qs('[id]', vieja).forEach(function (e) { e.removeAttribute('id'); }); vieja.classList.remove('entra'); vieja.classList.toggle('atr', h === 'atr'); vieja.classList.add('sale'); setTimeout(function () { if (vieja.parentNode) vieja.parentNode.removeChild(vieja); }, 230); } V.appendChild(x);
  FO.className = p.fondo || ''; if (!p.clip) saca(); qs('[data-sitio]', x).forEach(function (b) { b.onclick = function () { toca('fuerte'); if (!N.sitio(b.getAttribute('data-sitio'))) aviso('No encontré un navegador.'); }; }); qs('[data-ir]', x).forEach(function (b) { b.onclick = function () { toca(); ir(b.getAttribute('data-ir')); }; }); var a = x.querySelector('.atrasb'); if (a) a.onclick = function () { toca('roce'); atras(); }; var s = x.querySelector('.sonb'); if (s) s.onclick = function () { E.son = !E.son; N.sonido(E.son); N.guarda('sonido', E.son ? 'si' : 'no'); s.innerHTML = I(E.son ? 'f-speaker-high' : 'f-speaker-slash'); s.setAttribute('aria-label', E.son ? 'Silenciar la voz' : 'Escuchar la voz'); toca('roce'); };
  oye = p.oye || {}; sale = p.sale || null; if (p.entra) p.entra(x);
}
var NOPILA = { conectando: 1, instalando: 1, prueba: 1, revision: 1, intro: 1, cierre: 1, deshaciendo: 1 };
/** el boton de volver del celular: devuelve false cuando no hay a donde y la app se minimiza */
function atras() {
  if (HO.classList.contains('si')) { cierraHoja(); return true; } if (E.atras && E.atras()) return true; if (FIJA[actual]) { FIJA[actual](); return true; } if (!E.pila.length) { if (actual === 'hola') return false; ir('hola', null, 'atr'); E.pila = []; return true; }
  var q = E.pila.pop(); ir(q[0], q[1], 'atr'); return true;
}
/** pantallas de las que no se sale sin querer */
var FIJA = { instalando: function () { aviso('Estoy copiando. Ya falta poco.'); }, prueba: function () { aviso('Conteste si se ve OrionOS, o espere y vuelve sola.'); }, deshaciendo: function () { aviso('Un momento, estoy dejando todo como estaba.'); } };
window.app = function (t, d) { if (t === 'red') { E.red = d; } if (t === 'tele' || t === 'perdida') teles(t, d); if (oye[t]) try { oye[t](d); } catch (e) { console.error(t, e); } if (t === 'falla' && !oye.falla) aviso('Se cortó la conexión con la tele.'); };
window.vuelve = function () { estado = JSON.parse(N.estado()); if (E.busca) N.busca(); if (oye.vuelve) oye.vuelve(); };

function cab(t, paso) {
  var m = paso ? '<div class="est" role="img" aria-label="Paso ' + paso + ' de 7"><u></u>' + [1, 2, 3, 4, 5, 6, 7].map(function (k) { return '<i class="' + (k < paso ? 'si' : k === paso ? 'hoy' : '') + '"></i>'; }).join('') + '</div>' : '<b>' + (t || '') + '</b>';
  if (paso) setTimeout(function () { var p = V.lastElementChild, u = p && p.querySelector('.est u'); if (u) u.style.width = 'calc(' + ((paso - 1) / 6 * 100) + '% - ' + (12 * (paso - 1) / 6) + 'px)'; }, 60);
  return '<div class="cab"><button class="rd atrasb" aria-label="Volver">' + I('b-caret-left') + '</button><div class="me">' + m + '</div><button class="rd sonb" aria-label="' + (E.son ? 'Silenciar la voz' : 'Escuchar la voz') + '">' + I(E.son ? 'f-speaker-high' : 'f-speaker-slash') + '</button></div>';
}
function fila(i, t, s, x) { x = x || {}; var g = x.b ? 'button' : 'div'; return '<' + g + ' class="fila ' + (x.c || '') + '"' + (x.id ? ' id="' + x.id + '"' : '') + (x.a || '') + '>' + (x.pre != null ? x.pre : i ? I(i) : '') + '<div><b>' + t + '</b>' + (s ? '<small>' + s + '</small>' : '') + '</div>' + (x.fin || '') + '</' + g + '>'; }
var OK = '<span class="ok">' + I('b-check') + '</span>', MAL = '<span class="mal">' + I('b-x') + '</span>', VA = '<span class="va"></span>', NADA = '<span class="va nada"></span>', FLE = I('b-caret-right', 'fl');
function hoja(h, x) { HO.innerHTML = h; HO.scrollTop = 0; HO.classList.add('si'); VE.classList.add('si'); hoja.c = x && x.cierra; qs('.marca>button', HO).forEach(function (b) { b.onclick = function () { toca('roce'); b.parentNode.classList.toggle('si'); }; }); qs('[data-cierra]', HO).forEach(function (b) { b.onclick = function () { toca(); cierraHoja(); }; }); }
function cierraHoja() { if (!HO.classList.contains('si')) return; if (HO.contains(D.activeElement)) D.activeElement.blur(); HO.classList.remove('si'); VE.classList.remove('si'); var c = hoja.c; hoja.c = null; if (c) c(); } VE.onclick = cierraHoja;

// ---------- la esfera de Orion ----------
var ORB = [];
function esfera(cv, px, o) { o = o || {}; cv.width = cv.height = Math.round(px * Math.min(2, window.devicePixelRatio || 1)); cv.style.width = cv.style.height = px + 'px'; var x = null; try { x = orbe(cv, { dpr: Math.min(2, window.devicePixelRatio || 1), calidad: o.calidad || .8, forma: o.forma || 'orion' }); } catch (e) {} if (x) { ORB.push(x); var q = x.estado; x.estado = function (e) { q({ habla: 'hablando', piensa: 'pensando', escucha: 'escuchando' }[e] || e); }; if (o.estado) x.estado(o.estado); } else cv.outerHTML = '<div class="bola" style="width:' + px + 'px;height:' + px + 'px;margin:0 auto"></div>'; return x; }
function sinEsferas() { ORB.forEach(function (x) { try { (x.tirar || x.parar).call(x); } catch (e) {} }); ORB = []; }
D.addEventListener('visibilitychange', function () { ORB.forEach(function (x) { try { D.hidden ? x.parar() : x.seguir(); } catch (e) {} }); });

// ---------- las animaciones de la guia ----------
/** acomoda el video entre la cabecera y los botones, y funde los bordes con el fondo */
function clip(n, x) {
  E.clip = n; var hu = x.querySelector('.hueco'), pie = x.querySelector('.pie'), puesto = '';
  E.acomoda = function () {
    var W = window.innerWidth, H = window.innerHeight, c = x.querySelector('.cab').getBoundingClientRect(), y0 = c.bottom + 4, y1 = pie.getBoundingClientRect().top, w = Math.min(W, 560), a = w * 16 / 9, util = .915; if (y0 + a * util > y1) { a = (y1 - y0) / util; w = a * 9 / 16; } var y = y0 + Math.max(0, (y1 - y0 - a * util) / 2), l = (W - w) / 2, k = [l, y, w, a].map(function (v) { return Math.round(v * 10) / 10; }), q = k.join();
    if (q !== puesto) { N.clip(puesto ? '' : n, k[0], k[1], k[2], k[3]); puesto = q; } var px = { left: x.offsetLeft }, r = { left: px.left + hu.offsetLeft, top: hu.getBoundingClientRect().top }; hu.innerHTML = '<div class="bo ar" style="left:' + (-px.left - 40) + 'px;right:-40px;top:' + (y - r.top - 2) + 'px"></div><div class="bo ab" style="left:-40px;right:-40px;top:' + (y + a * .911 - r.top) + 'px;height:' + (a * .089 + 3) + 'px"></div>' + (l > 2 ? '<div class="bo iz" style="top:' + (y - r.top) + 'px;height:' + a + 'px;bottom:auto;left:' + (l - r.left - 1) + 'px"></div><div class="bo de" style="top:' + (y - r.top) + 'px;height:' + a + 'px;bottom:auto;left:' + (l + w - r.left - 25) + 'px"></div>' : '') + '<button class="toq" aria-label="Pausar o seguir" style="top:' + (y - r.top + 60) + 'px;height:' + Math.max(80, y1 - y - 80) + 'px"><span></span></button>';
    var b = hu.querySelector('.toq'); b.onclick = function () { if (E.fin) { E.fin = false; b.classList.remove('pa'); N.clip(n, k[0], k[1], k[2], k[3]); if (E.repite) E.repite(); return; } E.pa = !E.pa; b.classList.toggle('pa', E.pa); b.firstChild.innerHTML = I('f-play'); if (E.pa) N.clipPausa(); else N.clipSigue(); toca('roce'); };
  }; E.fin = E.pa = false; setTimeout(function () { if (E.acomoda) E.acomoda(); }, 30);
}
function finClip() { E.fin = true; var b = V.lastElementChild.querySelector('.toq'); if (b) { b.classList.add('pa'); b.firstChild.innerHTML = I('b-arrow-counter-clockwise'); b.setAttribute('aria-label', 'Ver de nuevo'); } }
function saca() { if (E.clip) { N.clipSaca(); E.clip = ''; } }

// ---------- teles que aparecen en el Wi-Fi ----------
function buscar(si) { if (si && !E.busca) E.b1 = Date.now(); if (!si && E.busca) E.bt = buscado(); E.busca = si; if (si) N.busca(); else N.para(); }
/** cuanto hace que mira el Wi-Fi: recien despues de un rato vale decir que una tele no esta */
function buscado() { return (E.bt || 0) + (E.busca ? Date.now() - E.b1 : 0); }
function teles(t, d) {
  if (t === 'perdida') { Object.keys(E.T).forEach(function (k) { var x = E.T[k]; if (x[d.tipo] && (d.tipo === 'vincular' || d.tipo === 'conectar')) delete x[d.tipo]; }); return; }
  var x = E.T[d.ip] || (E.T[d.ip] = { ip: d.ip, nombre: '', modelo: '' }); x[d.tipo] = d.puerto; if (d.nombre && (!x.nombre || d.tipo === 'cast')) x.nombre = d.nombre; if (d.modelo) x.modelo = d.modelo; x.hora = Date.now();
}
/** un parlante o un celular tambien se anuncian: solo vale lo que se comporta como tele */
function lasTeles() { return Object.keys(E.T).map(function (k) { return E.T[k]; }).filter(function (x) { if ((x.samsung || x.lg || x.roku) && !x.conectar && !x.vincular && !x.vieja && !x.tv) return false; return x.vincular || x.conectar || x.vieja || x.tv || x.fire || /tv|chromecast|stick|box|bravia|shield/i.test(x.modelo); }); }
function nombreDe(x) { return esc(x.nombre || x.modelo || 'Tele en ' + x.ip); }
