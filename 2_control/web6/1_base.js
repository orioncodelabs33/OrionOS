(function () {
'use strict';
var $ = function (id) { return document.getElementById(id); };
var qs = function (s, r) { return (r || document).querySelectorAll(s); };
var Q = new URLSearchParams(location.search);
var NATIVE = window.OrionApp || null, RAIZ = document.documentElement, VERSION = '8.3';
var S = {
  ws: null, rid: 0, pend: {}, host: null, token: null, connected: false, everConnected: false, lostSaid: false,
  state: {}, info: null, apps: null, view: '', mode: 'dpad', retry: 0, retryT: null, gate: null, col: {},
  demo: Q.get('demo') === '1', isApp: !!NATIVE || Q.get('app') === '1'
};
function nat(f) { return NATIVE && typeof NATIVE[f] === 'function'; }

// ---------- preferencias ----------
function pget(k, d) { if (/^(host$|token\.|mac\.)/.test(k) && nat('getPref')) try { var n = NATIVE.getPref(k); if (n) return n; } catch (e) {} try { var v = localStorage.getItem('orion.' + k); return v === null ? d : v; } catch (e) { return d; } }
function pset(k, v) { try { localStorage.setItem('orion.' + k, v); } catch (e) {} if (nat('setPref')) try { NATIVE.setPref(k, String(v)); } catch (e) {} }
function on(k) { return pget(k, '1') === '1'; }
function pjson(k, d) { try { var v = JSON.parse(pget(k, 'null')); return v === null ? d : v; } catch (e) { return d; } }
function esc(s) { return String(s === undefined || s === null ? '' : s).replace(/[&<>"']/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]; }); }
function ic(n, x) { return '<svg class="ic"' + (x ? ' ' + x : '') + '><use href="#' + n + '"/></svg>'; }
function lim(v, a, b) { return v < a ? a : v > b ? b : v; }
function calma() { return pget('movi', 'todo') === 'calma'; }
/** cambia el contenido solo si de verdad cambio: rehacer lo mismo hacia parpadear la pantalla */
function pon(e, h) { e = typeof e === 'string' ? $(e) : e; if (!e || e._h === h) return false; e._h = h; e.innerHTML = h; return true; }
function txt(e, t) { e = typeof e === 'string' ? $(e) : e; t = String(t === undefined || t === null ? '' : t); if (e && e.textContent !== t) e.textContent = t; }
function vari(e, k, v) { var m = e._v = e._v || {}; if (m[k] === v) return false; m[k] = v; e.style.setProperty(k, v); return true; }
/** se esta escribiendo en un campo de adentro */
function escribe(caja) { var a = document.activeElement; return !!(a && a !== document.body && (!caja || caja.contains(a)) && (a.tagName === 'TEXTAREA' || a.tagName === 'INPUT' && !/range|file|checkbox|radio|button/.test(a.type))); }
var FALLO = 0; addEventListener('error', function (e) { if (e && e.message && FALLO++ < 4 && nat('falla')) try { NATIVE.falla(e.message + ' (' + (e.lineno || 0) + ':' + (e.colno || 0) + ')' + (e.error && e.error.stack ? '\n' + String(e.error.stack).split('\n').slice(0, 5).join('\n') : '')); } catch (x) {} });
addEventListener('unhandledrejection', function (e) { var m = e && e.reason; if (m && FALLO++ < 4 && nat('falla')) try { NATIVE.falla('promesa: ' + (m.stack ? String(m.stack).split('\n').slice(0, 5).join('\n') : m.message || m)); } catch (x) {} });

// ---------- sonido y vibracion ----------
var SND = {}; // en la app los sonidos los toca el celular, cargados una sola vez; en el navegador, un reproductor por sonido y hasta tres a la vez
function snd(n, vol) {
  var voice = n.indexOf('v_') === 0;
  if (voice ? !on('voice') : !on('sfx')) return;
  vol = vol === undefined ? (n === 'tap' ? 0.35 : 0.8) : vol; if (nat('suena')) { try { NATIVE.suena(n, vol); return; } catch (e) {} }
  try { var l = SND[n] = SND[n] || [], a = l.filter(function (x) { return x.paused || x.ended; })[0]; if (!a) { if (l.length >= 3) a = l[0]; else { a = new Audio('sfx/' + n + '.mp3'); l.push(a); } } try { a.currentTime = 0; } catch (e) {} a.volume = vol; var p = a.play(); if (p && p.catch) p.catch(function () {}); } catch (e) {}
}
/* roce: pasar por encima · toque: boton · fuerte: confirmar · doble: listo */
function buzz(t) {
  if (!on('haptic')) return; t = typeof t === 'number' ? (t < 10 ? 'roce' : t < 17 ? 'toque' : 'fuerte') : t || 'toque';
  try { if (nat('toque')) NATIVE.toque(t); else { var ms = { roce: 6, toque: 12, fuerte: 22, doble: 16 }[t]; if (nat('vibrate')) NATIVE.vibrate(ms); else if (navigator.vibrate) navigator.vibrate(ms); } } catch (e) {}
}

// ---------- isla: los avisos salen de arriba, como Orion flotante fuera de la app ----------
var ISL = { t: 0, voz: false };
function isla(html, clase, ms) {
  var e = $('isla'); clearTimeout(ISL.t); ISL.voz = false; e.className = (clase || '') + (e.classList.contains('on') ? ' on' : ''); e.innerHTML = '<div class="cu">' + html + '</div>'; void e.offsetWidth; e.classList.add('on');
  if (ms !== 0) ISL.t = setTimeout(islaFuera, ms || 2300);
}
function islaFuera() { clearTimeout(ISL.t); $('isla').classList.remove('on'); ISL.voz = false; if (window.islaOrb && islaOrb.o) setTimeout(function () { if (!ISL.voz) islaOrb.o.parar(); }, 500); }
function toast(txt, icon, sub) { var mal = icon === 'x'; isla('<span class="bo">' + ic(mal ? 'b-warning' : icon || 'b-check') + '</span><div class="tx">' + esc(txt) + (sub ? '<small>' + esc(sub) + '</small>' : '') + '</div>', mal ? 'mal' : '', lim(1500 + String(txt).length * 32, 2100, 4600)); }
$('isla').addEventListener('click', function (e) { if (!ISL.voz) islaFuera(); });

// ---------- hojas: suben de abajo y se cierran arrastrando ----------
var HO = { volver: null, cierra: null };
function hoja(html, o) {
  o = o || {}; var h = $('hoja'), c = $('hojaC'), era = h.classList.contains('on'), antes = HO.cierra; HO.cierra = null; if (antes) antes(); HO.volver = o.volver || null; HO.cierra = o.cierra || null;
  h.className = (era ? 'on' : '') + (o.media ? ' media' : ''); $('panel').style.setProperty('--dy', '0px');
  c.innerHTML = (o.volver ? '<button class="bt chi" id="hoV" style="margin:0 0 12px -4px;padding:0 16px 0 10px">' + ic('b-caret-left', 'style="width:17px;height:17px"') + 'Volver</button>' : '') + html; c.scrollTop = 0;
  if (o.volver) $('hoV').onclick = function () { buzz('roce'); o.volver(); };
  if (!era) { void h.offsetWidth; h.classList.add('on'); snd('swoosh', 0.3); } $('app').classList.toggle('atras', !o.media && !calma()); fondoLiso(); return c;
}
function closeSheet() { var h = $('hoja'); if (!h.classList.contains('on')) return; h.classList.remove('on', 'dr'); $('app').classList.remove('atras'); if (document.activeElement) document.activeElement.blur(); var f = HO.cierra; HO.cierra = HO.volver = null; h.style.visibility = 'visible'; setTimeout(function () { if (!h.classList.contains('on')) $('hojaC').innerHTML = ''; h.style.visibility = ''; }, 420); fondoLiso(); if (f) f(); }
$('velo').addEventListener('click', closeSheet);
(function () { // arrastrar desde la manija, o desde el contenido cuando esta arriba de todo
  var p = $('panel'), y0 = 0, dy = 0, t0 = 0, va = false;
  function ini(e) { y0 = e.clientY; dy = 0; t0 = e.timeStamp; va = true; try { $('asa').setPointerCapture(e.pointerId); } catch (x) {} $('hoja').classList.add('dr'); }
  function mue(e) { if (!va) return; dy = Math.max(-14, e.clientY - y0); p.style.setProperty('--dy', dy + 'px'); $('velo').style.setProperty('--ve', String(lim(1 - dy / (p.offsetHeight || 500), 0, 1))); }
  function fin(e) { if (!va) return; va = false; $('hoja').classList.remove('dr'); $('velo').style.removeProperty('--ve'); var v = dy / Math.max(1, e.timeStamp - t0); if (dy > p.offsetHeight * 0.32 || (v > 0.55 && dy > 30)) { closeSheet(); setTimeout(function () { p.style.setProperty('--dy', '0px'); }, 430); } else p.style.setProperty('--dy', '0px'); }
  $('asa').addEventListener('pointerdown', ini); $('asa').addEventListener('pointermove', mue); $('asa').addEventListener('pointerup', fin); $('asa').addEventListener('pointercancel', fin);
})();
function confirmSheet(t, s, ok, fn, icono) {
  hoja('<h1>' + esc(t) + '</h1><p class="sub">' + esc(s) + '</p><div class="par"><button class="bt" id="cNo">Cancelar</button><button class="bt pri" id="cYes">' + (icono ? ic(icono) : '') + esc(ok) + '</button></div>');
  $('cNo').onclick = closeSheet; $('cYes').onclick = function () { closeSheet(); fn(); };
}

// ---------- la luz sale de donde tocas ----------
document.addEventListener('pointerdown', function (e) {
  var b = e.target.closest && e.target.closest('.luzt,.llave'); if (!b) return; var r = b.getBoundingClientRect(); b.style.setProperty('--x', (e.clientX - r.left) + 'px'); b.style.setProperty('--y', (e.clientY - r.top) + 'px');
  if (b.classList.contains('luzt')) { b.classList.add('ap'); var s = function () { b.classList.remove('ap'); removeEventListener('pointerup', s); removeEventListener('pointercancel', s); }; addEventListener('pointerup', s); addEventListener('pointercancel', s); }
}, true);

// ---------- temas: cada uno es una estrella de Orion ----------
var TEMAS = {
  rigel: { n: 'Rigel', a: [120, 166, 255], c: [207, 222, 255], t: [7, 19, 44], p: [5, 8, 19], s: [20, 29, 56], o: [[.42, .58, 1], [.30, .86, 1], [.72, .52, 1], [1, .74, .42]] },
  betelgeuse: { n: 'Betelgeuse', a: [255, 146, 88], c: [255, 217, 190], t: [42, 13, 2], p: [14, 6, 5], s: [52, 25, 20], o: [[1, .56, .30], [1, .80, .42], [1, .34, .26], [1, .88, .66]] },
  nebulosa: { n: 'Nebulosa', a: [241, 132, 204], c: [255, 212, 239], t: [44, 6, 32], p: [12, 6, 17], s: [47, 24, 52], o: [[.95, .45, .80], [.42, .92, .88], [.74, .44, 1], [1, .80, .62]] },
  bellatrix: { n: 'Bellatrix', a: [88, 218, 224], c: [198, 247, 248], t: [1, 34, 38], p: [3, 10, 13], s: [15, 41, 49], o: [[.32, .84, .90], [.52, 1, .84], [.38, .62, 1], [1, .90, .62]] },
  saiph: { n: 'Saiph', a: [166, 150, 255], c: [221, 214, 255], t: [18, 10, 52], p: [8, 7, 22], s: [32, 27, 66], o: [[.60, .52, 1], [.42, .80, 1], [.95, .50, .92], [1, .80, .55]] },
  eclipse: { n: 'Eclipse', a: [232, 235, 244], c: [255, 255, 255], t: [12, 13, 18], p: [0, 0, 0], s: [30, 31, 37], o: [[.84, .89, 1], [1, 1, 1], [.60, .70, .92], [1, .92, .78]] }
};
function mez(a, b, k) { return a.map(function (v, i) { return Math.round(v + (b[i] - v) * k); }); }
function tema(k) {
  var t = TEMAS[k] || TEMAS.rigel, st = RAIZ.style; S.tema = TEMAS[k] ? k : 'rigel'; S.col = t;
  st.setProperty('--a', t.a.join(' ')); st.setProperty('--c', t.c.join(' ')); st.setProperty('--n', t.t.join(' ')); st.setProperty('--p', t.p.join(' ')); st.setProperty('--s', t.s.join(' ')); st.setProperty('--ho', mez(t.p, t.s, .62).join(' '));
  st.setProperty('--t2', 'rgb(' + mez([188, 196, 220], t.c, .28).join(',') + ')'); st.setProperty('--t3', 'rgb(' + mez([142, 152, 182], t.c, .10).join(',') + ')');
  document.querySelector('meta[name=theme-color]').content = 'rgb(' + t.p.join(',') + ')'; fondo();
  ORB.forEach(function (o) { o.tintes(t.o); }); if (typeof manoGuarda === 'function' && S.listo) manoGuarda();
}
var ORB = []; // esferas vivas: cambian de color y de forma con el tema
/** una esfera que se cuida sola: si el celular le saca la memoria grafica se esconde (nunca queda un cuadro blanco), se ve su foto y se arma de nuevo en un lienzo limpio */
function nuevaOrbe(cv, o) {
  o = Object.assign({}, o); var x = null, fin = false, anda = true, est = 'reposo', niv = -1, veces = 0, ult = 0, falta = false, mira = null;
  function foto(si) { var p = cv.parentNode; cv.classList.toggle('apagada', si); if (p && p.classList) { p.classList.toggle('foto', si); if (si) p.style.setProperty('--foto', 'url(img/f_' + (FORMAS[pget('forma', 'orion')] ? pget('forma', 'orion') : 'orion') + '.webp)'); } }
  function arma() { o.tintes = S.col.o; o.forma = pget('forma', 'orion'); o.cae = cae; x = null; try { x = orbe(cv, o); } catch (e) {} if (!x) { foto(true); return false; } foto(false); x.estado(est); x.nivel(niv); if (!anda) x.parar(); return true; }
  function cae() { if (fin) return; foto(true); var t = performance.now(); if (t - ult > 45000) veces = 0; ult = t; if (++veces > 5) return; if (document.hidden) falta = true; else { clearTimeout(mira); mira = setTimeout(rehace, 160 * veces); } }
  function rehace() { falta = false; if (fin || !cv.parentNode) return; var n = cv.cloneNode(false); if (x) x.tirar(); n.style.visibility = ''; cv.replaceWith(n); cv = X.cv = n; arma(); }
  var X = {
    cv: cv, estado: function (e) { est = e; if (x) x.estado(e); }, nivel: function (v) { niv = v; if (x) x.nivel(v); }, tintes: function (t) { if (x) x.tintes(t); }, forma: function (f) { if (x) x.forma(f); }, visto: function () { if (x) x.visto(); }, vivo: function () { return !!x && x.vivo(); },
    parar: function () { anda = false; if (x) x.parar(); }, seguir: function () { anda = true; if (falta) rehace(); else if (x) x.seguir(); },
    revisa: function () { if (falta) rehace(); },
    tirar: function () { fin = true; clearTimeout(mira); if (x) x.tirar(); var i = ORB.indexOf(X); if (i >= 0) ORB.splice(i, 1); }
  };
  if (!arma()) return null; ORB.push(X); return X;
}
function fondo() {
  var f = pget('fondo', 'auto'), foto = f === 'foto' && pget('foto', ''), k = f === 'auto' || (f === 'foto' && !foto) || !TEMAS[f] && f !== 'foto' ? S.tema : f, c = $('cielo');
  c.querySelector('.c1').style.backgroundImage = foto ? 'url(' + foto + ')' : 'url(img/c_' + k + '.webp)'; c.querySelector('.c2').style.backgroundImage = foto ? 'url(' + (pget('fotoB', '') || foto) + ')' : 'url(img/b_' + k + '.webp)'; document.body.classList.toggle('nafoto', !!foto);
  RAIZ.style.setProperty('--neb', String(lim(1 - (+pget('brillo', '58')) / 100, 0.04, 0.94))); RAIZ.style.setProperty('--v', String(lim(+pget('vidrio', '74') / 100, .3, 1)));
}
function fondoLiso() { $('cielo').classList.toggle('liso', S.view === 'apps' || S.view === 'tele' || S.view === 'juegos'); }
(function () { var h = ''; for (var i = 0; i < 13; i++) h += '<i style="left:' + (Math.random() * 100).toFixed(1) + '%;top:' + (Math.random() * 66).toFixed(1) + '%;animation-delay:-' + (Math.random() * 5).toFixed(2) + 's;animation-duration:' + (3 + Math.random() * 4).toFixed(2) + 's' + (i % 3 ? ';width:2px;height:2px' : '') + '"></i>'; $('tit').innerHTML = h; })();
function movimiento() { document.body.classList.toggle('calma', calma()); RAIZ.style.setProperty('--tx', { chico: '.93', normal: '1', grande: '1.12' }[pget('texto', 'normal')] || '1'); }

// ---------- onda de voz: columnas de polvo ----------
function onda(cv) {
  var x = cv.getContext('2d'), H = [], raf = 0, niv = 0, act = false, t0 = 0;
  function dib(t) {
    raf = act ? requestAnimationFrame(dib) : 0; var d = Math.min(2, window.devicePixelRatio || 1), w = cv.clientWidth, h = cv.clientHeight, W = Math.round(w * d); if (cv.width !== W || cv.height !== Math.round(h * d)) { cv.width = W; cv.height = Math.round(h * d); }
    x.setTransform(d, 0, 0, d, 0, 0); x.clearRect(0, 0, w, h); var p = 5.4, n = Math.ceil(w / p) + 2; if (!t0) t0 = t; while (t - t0 > 36) { t0 += 36; H.push(niv * (.62 + .38 * Math.random())); if (H.length > n) H.shift(); }
    var fr = (t - t0) / 36; x.fillStyle = 'rgb(' + S.col.c.join(',') + ')';
    for (var i = 0; i < n; i++) { var l = H[H.length - 1 - i]; if (l === undefined) l = 0; var px = w - 3 - (i + fr) * p, am = 1.5 + l * h * .37, g = 1 + Math.round(l * 4); x.globalAlpha = lim(Math.min(px / 34, 1), 0, 1) * (.42 + .58 * Math.min(1, l * 2.2)); for (var j = 0; j <= g; j++) { var y = am * j / g, r = 1.5 - .16 * j; x.beginPath(); x.arc(px, h / 2 - y, r, 0, 6.3); if (j) x.arc(px, h / 2 + y, r, 0, 6.3); x.fill(); } }
  }
  return { nivel: function (v) { niv = v; }, va: function () { H = []; niv = 0; t0 = 0; if (!act) { act = true; raf = requestAnimationFrame(dib); } }, para: function () { act = false; if (raf) cancelAnimationFrame(raf); raf = 0; } };
}
