/* Lo que se mueve en la página: cabecera, video con partes, Orión, temas, teles, pasos, descargas. */
function $(i) { return document.getElementById(i); } function qs(s, r) { return [].slice.call((r || document).querySelectorAll(s)); }
function guarda(k, v) { try { localStorage.setItem('orion_' + k, v); } catch (e) {} } function lee(k) { try { return localStorage.getItem('orion_' + k); } catch (e) { return null; } }
var CALMA = window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches, ANDROID = /Android/i.test(navigator.userAgent), GRANDE = innerWidth >= 900 && !ANDROID;
/** un solo sonido a la vez en toda la página */
var Sonidos = { ult: null, solo: function (m) { if (Sonidos.ult && Sonidos.ult !== m) { try { Sonidos.ult.pause(); } catch (e) {} } Sonidos.ult = m; } };
function visto(e, f, o) { if (!e) return; if (!window.IntersectionObserver) { f(true); return; } new IntersectionObserver(function (l) { f(l[l.length - 1].isIntersecting); }, o || {}).observe(e); }
/** en el celular, el video queda arriba de la lista: al tocar una parte se vuelve a el */
var LIBRE = 0; function alVideo(v) { if (innerWidth > 820) return; LIBRE = Date.now() + 1600; var r = v.getBoundingClientRect(); scrollTo({ top: pageYOffset + r.top - 92, behavior: CALMA ? 'auto' : 'smooth' }); }
function tos(t, ms) { var e = $('tos'); e.textContent = t; e.classList.add('si'); clearTimeout(tos.t); tos.t = setTimeout(function () { e.classList.remove('si'); }, ms || 4200); }
function abreD(d) { if (d.showModal) d.showModal(); else d.setAttribute('open', ''); } function cierraD(d) { if (d.close) d.close(); else d.removeAttribute('open'); }
qs('dialog').forEach(function (d) { d.addEventListener('click', function (e) { if (e.target === d || e.target.closest('[data-cierra]')) cierraD(d); }); });

/* ---- cabecera: el anillo del logo se completa a medida que se baja ---- */
(function () {
  var c = $('cab'), a = qs('.logo .aro', c)[0], n = qs('nav a', c), se = n.map(function (x) { return document.getElementById((x.getAttribute('href').split('#')[1] || '')); }), pe = false, m = $('menu');
  function mira() { pe = false; var y = pageYOffset, t = document.documentElement.scrollHeight - innerHeight; c.classList.toggle('baja', y > 24); if (a) a.style.strokeDashoffset = 100 - 100 * Math.min(1, Math.max(.06, y / Math.max(1, t))); var k = -1; se.forEach(function (s, i) { if (s && s.getBoundingClientRect().top < innerHeight * .42) k = i; }); if (k >= 0) n.forEach(function (x, i) { x.classList.toggle('aca', i === k); }); }
  addEventListener('scroll', function () { if (!pe) { pe = true; requestAnimationFrame(mira); } }, { passive: true }); mira();
  function abre(si) { m.classList.toggle('si', si); $('abre').setAttribute('aria-expanded', si); document.documentElement.style.overflow = si ? 'hidden' : ''; if (si) qs('a', m)[0].focus({ preventScroll: true }); }
  $('abre').onclick = function () { abre(true); }; $('cierra').onclick = function () { abre(false); $('abre').focus(); }; qs('a', m).forEach(function (x) { x.addEventListener('click', function () { abre(false); }); }); addEventListener('keydown', function (e) { if (e.key === 'Escape' && m.classList.contains('si')) abre(false); });
})();

/* ---- el tema elegido viste la página entera ---- */
var TV1 = null, TV2 = null, TV3 = null;
function viste(id, sin) {
  var t = TEMAS.filter(function (x) { return x.id === id; })[0] || TEMAS[0], a = t.e.acento || '#78A6FF', b = t.e.acento2 || '#9DB8FF', r = document.documentElement.style; if (t.id === 'carbon') { a = '#C9D1E4'; b = '#E8EAF0'; }
  r.setProperty('--ac', a); r.setProperty('--acr', rgb(a)); r.setProperty('--ac2', b); r.setProperty('--ac2r', rgb(b)); Cielo.tinte(a, t.id === 'atardecer' ? '#FF7A8A' : '#FFB36B'); if (TV1) TV1.tema(id); if (TV2) TV2.tema(id); if (TV3) TV3.tema(id); if (!sin) guarda('tema', id); return t;
}

/* ---- portada ---- */
(function () {
  var e = $('tv1'); if (!e) return; TV1 = TeleViva(e, {}); var b = $('prende'), en = false; if (!b) return;
  function fin() { en = false; TV1.video(null); b.innerHTML = ic('f-power') + 'Ver cómo se prende'; }
  b.onclick = function () { if (en) { fin(); return; } en = true; TV1.apaga(true); b.innerHTML = ic('b-skip-forward') + 'Saltar'; setTimeout(function () { if (!en) { TV1.apaga(false); return; } TV1.apaga(false); var v = TV1.video('encendido.mp4', { son: true, fin: fin }); Sonidos.solo(v); }, 520); if (innerWidth < 900) { var r = e.getBoundingClientRect(); if (r.bottom > innerHeight - 20 || r.top < 70) scrollTo({ top: pageYOffset + r.top - Math.max(80, (innerHeight - r.height) / 2 - 30), behavior: CALMA ? 'auto' : 'smooth' }); } };
})();

/* ---- qué hace: el video y sus partes ---- */
(function () {
  var v = $('vtodo'); if (!v) return; var p = $('ptodo'), l = qs('.parte'), S = l.map(function (x) { return +x.getAttribute('data-s'); }), DU = 166.9, k = -2;
  function carga() { if (!v.src) v.src = BASE + 'v/todo.mp4'; } function va(s) { carga(); Sonidos.solo(v); if (s != null) { if (v.readyState) v.currentTime = s; else v.addEventListener('loadedmetadata', function f() { v.removeEventListener('loadedmetadata', f); v.currentTime = s; }); } var q = v.play(); if (q && q.catch) q.catch(function () {}); }
  function pon(i) { if (i === k) return; k = i; l.forEach(function (x, j) { x.classList.toggle('on', j === i); x.firstElementChild.setAttribute('aria-expanded', j === i); }); }
  l.forEach(function (x, i) { x.firstElementChild.onclick = function () { if (k === i && v.paused && !v.currentTime) { pon(-1); return; } pon(i); va(S[i] + .05); alVideo(v); }; }); pon(0);
  p.onclick = function () { if (v.paused) va(v.ended ? 0 : null); else v.pause(); }; ['play', 'pause', 'ended'].forEach(function (n) { v.addEventListener(n, function () { p.classList.toggle('va', !v.paused); p.setAttribute('aria-label', v.paused ? 'Ver el video' : 'Pausar el video'); }); });
  v.addEventListener('timeupdate', function () { var t = v.currentTime, i = -1; S.forEach(function (s, j) { if (t >= s - .06) i = j; }); if (i >= 0) pon(i); if (i >= 0) { var h = S[i + 1] || DU; qs('.barra i', l[i])[0].style.width = Math.min(100, (t - S[i]) / (h - S[i]) * 100) + '%'; } });
  visto(v, function (si) { if (!si && !v.paused && Date.now() > LIBRE) v.pause(); });
})();

/* ---- Orión: sus respuestas grabadas, y la tele que hace caso ---- */
(function () {
  var cv = $('esfera'); if (!cv) return; TV2 = TeleViva($('tv2'), {}); var o = null, A = null, an = null, bu = {}, src = null, no = 0, di = $('dice'), datos = null, raf = 0, viejo = null, SA = null;
  var P = { quien: ['¿Quién sos?', 'quien_soy', 'Soy Orión, la inteligencia artificial de Orion Code Labs 33.'], noche: ['Poné el modo noche', 'v_noche', 'Modo noche activado.', function () { TV2.noche(true); TV2.aviso('f-moon-stars', 'Modo noche', 'Menos brillo y menos azul'); }], fondo: ['Cambiame el fondo', 'fondo_listo', 'El nuevo fondo ya está aplicado.', function () { var l = TEMAS.filter(function (t) { return t.id !== viejo && t.id !== 'orion' && t.id !== 'carbon'; }), t = l[Math.random() * l.length | 0]; viejo = t.id; TV2.tema(t.id); }], viaje: ['Poné el viaje espacial', 'viaje', 'Iniciando el viaje. Del universo al átomo.', function () { TV2.video('viaje.mp4', { loop: true }); }], musica: ['Poné algo de música', 'otro_tema_4', 'Este le va a gustar.', function () { TV2.aviso('f-music-notes', 'Noche de verano', 'Rock nacional', 5200); }], anuncio: ['Omití el anuncio', 'anuncio_3', 'Listo. Sin anuncios.', function () { TV2.imagen('h_anillos.webp'); TV2.aviso('b-check', 'Anuncio omitido', 'Sigue su video'); }, function () { TV2.imagen('h_sol.webp'); TV2.aviso('f-megaphone-simple', 'Anuncio', 'Puede omitirlo en un segundo', 6000); }], apaga: ['Apagá la tele', 'apagar_tv_2', 'Buenas noches, señor. Apagando.', null, null, function () { TV2.apaga(true); }] };
  function esfera() { if (o || !window.orbe) return; try { o = orbe(cv, { dpr: Math.min(devicePixelRatio || 1, 2), calidad: innerWidth < 700 ? .8 : 1, forma: 'orion' }); } catch (e) { o = null; } if (!o) { cv.style.display = 'none'; var i = new Image(); i.src = BASE + 'i/ojo.webp'; i.alt = ''; i.style.width = '100%'; cv.parentNode.appendChild(i); } }
  function est(x) { if (o) o.estado(x); }
  function nivel() { if (!src || !an) { if (o) o.nivel(-1); return; } raf = requestAnimationFrame(nivel); an.getByteTimeDomainData(datos); var s = 0; for (var i = 0; i < datos.length; i += 2) { var d = (datos[i] - 128) / 128; s += d * d; } if (o) o.nivel(Math.min(1, Math.sqrt(s / (datos.length / 2)) * 4.6)); }
  function calla() { no++; if (src) { try { src.onended = null; src.stop(); } catch (e) {} src = null; } cancelAnimationFrame(raf); if (o) o.nivel(-1); }
  function trae(n) { if (bu[n]) return Promise.resolve(bu[n]); return fetch(BASE + 'v/o_' + n + '.mp3').then(function (r) { if (!r.ok) throw 0; return r.arrayBuffer(); }).then(function (b) { return new Promise(function (s, m) { A.decodeAudioData(b, s, m); }); }).then(function (b) { bu[n] = b; return b; }); }
  function pide(k, b) {
    var x = P[k]; if (!x) return; calla(); var mio = no; esfera(); if (!A) { var C = window.AudioContext || window.webkitAudioContext; if (C) { A = new C(); an = A.createAnalyser(); an.fftSize = 512; datos = new Uint8Array(512); an.connect(A.destination); } } if (A && A.state === 'suspended') A.resume(); Sonidos.solo({ pause: calla });
    qs('#pide button').forEach(function (q) { q.classList.toggle('on', q === b); }); TV2.limpia(); if (SA) { TV2.imagen(null); TV2.tema(SA); } SA = (document.documentElement.getAttribute('data-tema') || 'orion'); if (x[4]) x[4]();
    di.innerHTML = '<small>Usted</small>'; di.appendChild(document.createTextNode(x[0])); est('escucha'); var ap = A ? trae(x[1]) : Promise.reject();
    setTimeout(function () { if (mio === no) est('piensa'); }, 620);
    setTimeout(function () { if (mio !== no) return; ap.then(function (bf) { if (mio !== no) return; dice(x); src = A.createBufferSource(); src.buffer = bf; src.connect(an); src.onended = function () { if (mio !== no) return; src = null; est('reposo'); if (x[5]) x[5](); }; src.start(); nivel(); }, function () { if (mio !== no) return; dice(x); setTimeout(function () { if (mio === no) { est('reposo'); if (x[5]) x[5](); } }, 1900); }); }, 1250);
  }
  function dice(x) { est('habla'); di.innerHTML = '<small>Orión</small>'; di.appendChild(document.createTextNode(x[2])); if (x[3]) x[3](); }
  qs('#pide button').forEach(function (b) { b.onclick = function () { pide(b.getAttribute('data-p'), b); }; }); cv.onclick = function () { pide('quien', qs('#pide button')[0]); };
  visto(cv, function (si) { if (si) { esfera(); if (o) o.seguir(); } else if (o) o.parar(); }, { rootMargin: '120px' });
})();

/* ---- personalizar ---- */
(function () {
  var e = $('tv3'), ini = lee('tema'); if (e) TV3 = TeleViva(e, {}); var bs = qs('#temas button');
  function pone(id, sin) { var t = viste(id, sin); document.documentElement.setAttribute('data-tema', t.id); bs.forEach(function (b) { var si = b.getAttribute('data-t') === t.id; b.classList.toggle('on', si); b.setAttribute('aria-pressed', si); }); if (TV3) { seg('sreloj', TV3.r); seg('sforma', TV3.f); } }
  function seg(i, v) { qs('#' + i + ' button').forEach(function (b) { var si = b.getAttribute('data-v') === v; b.classList.toggle('on', si); b.setAttribute('aria-pressed', si); }); }
  bs.forEach(function (b) { b.onclick = function () { pone(b.getAttribute('data-t')); }; });
  qs('#sreloj button').forEach(function (b) { b.onclick = function () { var v = b.getAttribute('data-v'), t = TEMAS.filter(function (x) { return x.id === document.documentElement.getAttribute('data-tema'); })[0]; [TV3, TV1].forEach(function (q) { if (q) q.reloj(v, t && t.e.reloj_color === 'degrade'); }); seg('sreloj', v); }; }); qs('#sforma button').forEach(function (b) { b.onclick = function () { var v = b.getAttribute('data-v'); [TV3, TV1].forEach(function (q) { if (q) q.forma(v); }); seg('sforma', v); }; });
  var n = $('nom'); if (n) { n.addEventListener('input', function () { var v = n.value.trim().slice(0, 18); [TV3, TV1, TV2].forEach(function (q) { if (q) q.nombre(v); }); }); }
  pone(ini && TEMAS.some(function (t) { return t.id === ini; }) ? ini : 'orion', true);
})();

/* ---- ¿anda en su tele? ---- */
(function () {
  var e = $('tvf'); if (!e || typeof tele !== 'function') return; var T = null, D = {
    google: ['Sí, anda', 'La casita del control abre OrionOS. Google TV y Android TV, de Android 7.1 en adelante.'], android: ['Sí, anda', 'Desde Android 7.1. En las más viejas se instala igual, con los mismos siete pasos.'], fire: ['Sí, con un detalle', 'Al apretar la casita puede asomar primero la pantalla de Amazon. En los más viejos, con Fire OS 6, entra como una aplicación más. Los que traen Vega OS no lo permiten. Todavía no lo probamos en uno de verdad.'],
    box: ['Sí, anda', 'Las cajitas y los sticks con Android son de las que mejor se llevan con OrionOS.'], samsung: ['Con un stick, sí', 'Samsung y LG usan un sistema propio que no deja cambiar el inicio. Con un stick con Google TV enchufado atrás, la tele queda como nueva.'], roku: ['Con un stick, sí', 'Roku tampoco deja cambiar el inicio. Se resuelve igual: un stick con Google TV en el HDMI.'] };
  function pone(k) { if (T) T.tira(); e.innerHTML = ''; e.className = ''; T = tele(e, k, 0, {}); var x = TL[k]; $('vere').textContent = D[k][0]; $('verp').textContent = D[k][1]; $('verl').innerHTML = '<li>' + ic('f-television-simple') + '<span>' + x.marcas + '</span></li>' + x.ver.map(function (v) { return '<li>' + ic(v[0]) + '<span>' + v[1] + '</span></li>'; }).join(''); qs('#fams button').forEach(function (b) { var si = b.getAttribute('data-f') === k; b.classList.toggle('on', si); b.setAttribute('aria-pressed', si); }); T.anda(vis); }
  var vis = false; qs('#fams button').forEach(function (b) { b.onclick = function () { pone(b.getAttribute('data-f')); }; }); pone('google'); addEventListener('resize', function () { if (T) T.mide(); }); visto(e, function (si) { vis = si; if (T) { T.mide(); T.anda(si); } }, { rootMargin: '60px' });
})();

/* ---- los siete pasos ---- */
(function () {
  var v = $('vpaso'); if (!v) return; var l = qs('#pasos7 li'), p = $('ppaso'), k = 0, sigue = true;
  function pone(i, y) { k = i; l.forEach(function (x, j) { x.classList.toggle('on', j === i); }); v.poster = BASE + 'i/g_' + 'abcdefg'[i] + '.webp'; v.src = BASE + 'v/guia_' + 'abcdefg'[i] + '.mp4'; if (y) { Sonidos.solo(v); var q = v.play(); if (q && q.catch) q.catch(function () {}); } }
  l.forEach(function (x, i) { x.firstElementChild.onclick = function () { pone(i, true); alVideo(v); }; }); p.onclick = function () { if (!v.getAttribute('src')) { pone(k, true); return; } if (v.paused) { Sonidos.solo(v); v.play(); } else v.pause(); };
  ['play', 'pause', 'ended'].forEach(function (n) { v.addEventListener(n, function () { p.classList.toggle('va', !v.paused); p.setAttribute('aria-label', v.paused ? 'Ver el paso' : 'Pausar'); }); }); v.addEventListener('ended', function () { if (k < 6 && sigue) pone(k + 1, true); }); visto(v, function (si) { sigue = si; if (!si && !v.paused && Date.now() > LIBRE) v.pause(); });
})();

/* ---- videos en ventana ---- */
qs('[data-film]').forEach(function (b) { b.onclick = function () { var d = $('film'), v = qs('video', d)[0]; v.src = BASE + 'v/' + b.getAttribute('data-film'); abreD(d); Sonidos.solo(v); var q = v.play(); if (q && q.catch) q.catch(function () {}); d.onclose = function () { v.pause(); v.removeAttribute('src'); v.load(); }; }; });

/* ---- descargas ---- */
(function () {
  var hay = null; if (window.fetch && qs('[data-baja="instalador"]').length) fetch('https://api.github.com/repos/orioncodelabs33/OrionOS/releases/latest').then(function (r) { if (r.status === 404) { hay = false; return null; } return r.ok ? r.json() : null; }).then(function (j) { if (j) hay = (j.assets || []).some(function (a) { return a.name === 'OrionOS-Instalador.apk'; }); }).catch(function () {});
  qs('[data-baja]').forEach(function (a) { a.addEventListener('click', function (e) {
    var q = a.getAttribute('data-baja'); if (q === 'instalador' && hay === false) { e.preventDefault(); abreD($('dfalta')); return; }
    if (GRANDE && !a.hasAttribute('data-directo')) { e.preventDefault(); abreD($(q === 'control' ? 'dqrc' : 'dqr')); return; }
    if (q === 'instalador') { tos('Se está bajando. Mientras tanto, mire dónde tocar si el celular pregunta.', 6500); var s = $('avisos'); setTimeout(function () { if (s) s.scrollIntoView({ behavior: CALMA ? 'auto' : 'smooth' }); }, 700); } else tos('Se está bajando OriónOS Remote.');
  }); });
  qs('[data-copia]').forEach(function (b) { b.onclick = function () { var t = b.getAttribute('data-copia'); function ok() { tos('Huella copiada.'); } if (navigator.clipboard) navigator.clipboard.writeText(t).then(ok, function () { tos('Mantenga apretada la huella para copiarla.'); }); else tos('Mantenga apretada la huella para copiarla.'); }; });
})();
/* ---- indice de las paginas de adentro ---- */
(function () { var l = qs('.ind a'); if (!l.length || !window.IntersectionObserver) return; var s = l.map(function (a) { return $(a.getAttribute('href').slice(1)); }); addEventListener('scroll', function () { var k = 0; s.forEach(function (e, i) { if (e && e.getBoundingClientRect().top < innerHeight * .35) k = i; }); l.forEach(function (a, i) { a.classList.toggle('aca', i === k); }); }, { passive: true }); })();
