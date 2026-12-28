/* Lo que se mueve en la página: cabecera, video con partes, Orión, temas, teles, pasos, descargas. */
function $(i) { return document.getElementById(i); } function qs(s, r) { return [].slice.call((r || document).querySelectorAll(s)); }
function guarda(k, v) { try { localStorage.setItem('orion_' + k, v); } catch (e) {} } function lee(k) { try { return localStorage.getItem('orion_' + k); } catch (e) { return null; } }
var CALMA = window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches, ANDROID = /Android/i.test(navigator.userAgent), GRANDE = innerWidth >= 900 && !ANDROID;
/** un solo sonido a la vez en toda la página */
var Sonidos = { ult: null, solo: function (m) { if (Sonidos.ult && Sonidos.ult !== m) { try { Sonidos.ult.pause(); } catch (e) {} } Sonidos.ult = m; } };
/** avisa cuando e aparece o se va de la pantalla. Con el menú abierto todo lo de atrás descansa: nadie lo ve */
function visto(e, f, o) { if (!e) return; var s = { f: f, si: false }; visto.l.push(s); if (!window.IntersectionObserver) { s.si = true; f(true); return; } new IntersectionObserver(function (l) { s.si = l[l.length - 1].isIntersecting; if (!visto.tapado) f(s.si); }, o || {}).observe(e); }
visto.l = []; visto.tapado = false; visto.tapa = function (si) { if (si === visto.tapado) return; visto.tapado = si; visto.l.forEach(function (s) { if (s.si) s.f(!si); }); };
/** en el celular, el video queda arriba de la lista: al tocar una parte se vuelve a el */
var LIBRE = 0; function alVideo(v) { if (innerWidth > 859) return; LIBRE = Date.now() + 1600; var r = v.getBoundingClientRect(); scrollTo({ top: pageYOffset + r.top - 84, behavior: CALMA ? 'auto' : 'smooth' }); }
function tos(t, ms) { var e = $('tos'); e.textContent = t; e.classList.add('si'); clearTimeout(tos.t); tos.t = setTimeout(function () { e.classList.remove('si'); }, ms || 4200); }
function abreD(d) { if (d.showModal) d.showModal(); else d.setAttribute('open', ''); } function cierraD(d) { if (d.close) d.close(); else d.removeAttribute('open'); }
qs('dialog').forEach(function (d) { d.addEventListener('click', function (e) { if (e.target === d || e.target.closest('[data-cierra]')) cierraD(d); }); });

/* ---- el tema elegido viste la página entera ---- */
var TV1 = null, TV2 = null, TV3 = null;
function viste(id, sin) {
  var t = TEMAS.filter(function (x) { return x.id === id; })[0] || TEMAS[0], a = t.e.acento || '#78A6FF', b = t.e.acento2 || '#9DB8FF', r = document.documentElement.style; if (t.id === 'carbon') { a = '#C9D1E4'; b = '#E8EAF0'; }
  r.setProperty('--ac', a); r.setProperty('--acr', rgb(a)); r.setProperty('--ac2', b); r.setProperty('--ac2r', rgb(b)); Palabras.tinte(a, t.id === 'atardecer' ? '#FF7A8A' : '#FFB36B'); if (TV1) TV1.tema(id); if (TV2) TV2.tema(id); if (TV3) TV3.tema(id); if (!sin) guarda('tema', id); return t;
}

/* ---- portada: Orión trabaja en la tele, y se lo puede escuchar ---- */
(function () {
  var e = $('tv1'); if (!e) return; TV1 = TeleViva(e, {}); var b = $('prende'), oy = $('oye'), en = false, ori = OrionEnTele(e, TV1);
  function centra() { if (innerWidth > 1023) return; var r = e.getBoundingClientRect(); if (r.bottom > innerHeight - 100 || r.top < 10) scrollTo({ top: pageYOffset + r.top - Math.max(30, (innerHeight - 86 - r.height) / 2 - 10), behavior: CALMA ? 'auto' : 'smooth' }); }
  function fin() { en = false; TV1.apaga(false); TV1.video(null); b.innerHTML = ic('f-power') + 'Encendido'; ori.vuelve(); }
  function pinta(si) { oy.innerHTML = si ? ic('f-stop') + 'Cortar la voz' : ic('f-speaker-high') + 'Escuchar a Orión'; } ori.alCortar = function () { pinta(false); };
  oy.onclick = function () { if (ori.conVoz()) { ori.corta(); return; } if (en) fin(); if (ori.presenta()) { pinta(true); centra(); } };
  b.onclick = function () { if (en) { fin(); return; } ori.sale(); en = true; TV1.apaga(true); b.innerHTML = ic('b-skip-forward') + 'Saltar'; setTimeout(function () { if (!en) return; TV1.apaga(false); ori.luz('prende'); var v = TV1.video('encendido.mp4', { son: true, fin: fin }); Sonidos.solo(v); }, 520); centra(); };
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

/* ---- Orión: se le pide algo, contesta con su voz y la tele lo hace ---- */
(function () {
  var cv = $('esfera'); if (!cv) return; TV2 = TeleViva($('tv2'), {}); var es = Escenas($('tv2'), TV2), o = null, vez = 0, di = $('dice'), SA = null, bs = qs('#pide button');
  /* q: lo que se le pide. v y t: con qué frase contesta. pre: cómo está la tele antes. al: lo que pasa cuando contesta. fin: cuando termina */
  var P = {
    quien: { q: '¿Quién sos?', v: SALUDO1.v, t: SALUDO1.t.slice(0, 4) }, ver: PEDIDOS.ver, red: PEDIDOS.red, estilo: PEDIDOS.estilo, hdmi: PEDIDOS.hdmi,
    noche: { q: 'Poné el modo noche', v: 'v_noche', t: [[0, 'Modo noche activado.']], al: function () { TV2.noche(true); TV2.aviso('f-moon-stars', 'Modo noche', 'Menos brillo y menos azul'); } },
    viaje: { q: 'Poné el viaje espacial', v: 'viaje', t: [[0, 'Iniciando el viaje. Del universo al átomo.']], al: function () { TV2.video('viaje.mp4', { loop: true }); } },
    musica: { q: 'Poné algo de música', v: 'otro_tema_4', t: [[0, 'Este le va a gustar.']], al: function () { TV2.aviso('f-music-notes', 'Noche de verano', 'Rock nacional', 5200); } },
    anuncio: { q: 'Omití el anuncio', v: 'anuncio_3', t: [[0, 'Listo. Sin anuncios.']], pre: function () { TV2.imagen('h_sol.webp'); TV2.aviso('f-megaphone-simple', 'Anuncio', 'Puede omitirlo en un segundo', 6000); }, al: function () { TV2.imagen('h_anillos.webp'); TV2.aviso('b-check', 'Anuncio omitido', 'Sigue su video'); } },
    apaga: { q: 'Apagá la tele', v: 'apagar_tv_2', t: [[0, 'Buenas noches, señor. Apagando.']], fin: function () { TV2.apaga(true); } }
  };
  function esfera() { if (o || !window.orbe) return; try { o = orbe(cv, { dpr: Math.min(devicePixelRatio || 1, 2), calidad: innerWidth < 700 ? .8 : 1, forma: 'orion' }); } catch (e) { o = null; } if (!o) { cv.style.display = 'none'; var i = new Image(); i.src = BASE + 'i/ojo.webp'; i.alt = ''; i.style.width = '100%'; cv.parentNode.appendChild(i); } }
  function est(x) { if (o) { o.estado(x); if (x !== 'hablando') o.nivel(-1); } }
  function dice(quien, t) { di.innerHTML = '<small>' + quien + '</small>'; di.appendChild(D.createTextNode(t)); }
  function pide(k, b) {
    var x = P[k]; if (!x) return; Habla.prende(); Habla.para(); var mio = ++vez; esfera(); bs.forEach(function (q) { q.classList.toggle('on', q === b); });
    function si(ms, f) { setTimeout(function () { if (mio === vez) f(); }, ms); }
    if (innerWidth < 1024) { var z = di.parentNode.getBoundingClientRect().top; if (z < 56) scrollTo({ top: pageYOffset + z - 66, behavior: CALMA ? 'auto' : 'smooth' }); } // que se vea lo que contesta y la tele, con los pedidos abajo
    TV2.limpia(); es.quita(true); if (SA) { TV2.imagen(null); TV2.tema(SA); } SA = D.documentElement.getAttribute('data-tema') || 'orion'; TV2.sec(0); if (x.pre) x.pre();
    dice('Usted', x.q); est('escuchando'); Habla.trae(x.v).catch(function () {}); si(620, function () { est('pensando'); });
    si(1250, function () { if (k in PEDIDOS) es.pon(k); si(x.de || 0, habla); });
    function habla() {
      est('hablando'); x.t.forEach(function (p) { if (p[0]) si(p[0] * 1000, function () { dice('Orión', p[1]); }); else dice('Orión', p[1]); }); if (x.al) x.al();
      function fin() { if (mio !== vez) return; est('reposo'); if (x.fin) x.fin(); }
      Habla.di(x.v, function (n) { if (o) o.nivel(n); }, function () { if (mio === vez) est('reposo'); }).then(function (bien) { if (bien) fin(); else if (mio === vez) si(1900, fin); }, function () { si(1900, fin); });
    }
  }
  bs.forEach(function (b) { b.onclick = function () { pide(b.getAttribute('data-p'), b); }; }); cv.onclick = function () { pide('quien', bs[0]); };
  visto(cv, function (si) { if (si) { esfera(); if (o) o.seguir(); } else if (o) o.parar(); }, { rootMargin: '120px' }); addEventListener('load', es.prepara);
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
  function pone(k) { if (T) T.tira(); e.innerHTML = ''; e.className = ''; T = tele(e, k, 0, {}); var x = TL[k]; $('vere').textContent = D[k][0]; $('verp').textContent = D[k][1]; $('vere').className = 'vere'; $('verl').innerHTML = '<li>' + ic('f-television-simple') + '<span>' + x.marcas + '</span></li>' + x.ver.map(function (v) { return '<li>' + ic(v[0]) + '<span>' + v[1] + '</span></li>'; }).join(''); qs('#fams button').forEach(function (b) { var si = b.getAttribute('data-f') === k; b.classList.toggle('on', si); b.setAttribute('aria-pressed', si); }); T.anda(vis); }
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
qs('[data-film]').forEach(function (b) { b.onclick = function () { var d = $('film'), v = qs('video', d)[0]; d.classList.toggle('an', b.hasAttribute('data-ancho')); v.src = BASE + 'v/' + b.getAttribute('data-film'); abreD(d); Sonidos.solo(v); var q = v.play(); if (q && q.catch) q.catch(function () {}); d.onclose = function () { v.pause(); v.removeAttribute('src'); v.load(); }; }; });

/* ---- descargas ---- */
(function () {
  qs('[data-baja]').forEach(function (a) { a.addEventListener('click', function (e) {
    var q = a.getAttribute('data-baja');
    if (GRANDE && !a.hasAttribute('data-directo')) { e.preventDefault(); abreD($(q === 'control' ? 'dqrc' : 'dqr')); return; }
    if (q === 'instalador') { tos('Se está bajando. Mientras tanto, mire dónde tocar si el celular pregunta.', 6500); setTimeout(function () { if (window.Pestanas) Pestanas('avisos'); else { var s = qs('.trab')[0]; if (s) s.scrollIntoView({ block: 'center', behavior: CALMA ? 'auto' : 'smooth' }); } }, 900); } else tos('Se está bajando OriónOS Remote.');
  }); });
  qs('[data-copia]').forEach(function (b) { b.onclick = function () { var t = b.getAttribute('data-copia'); function ok() { tos('Huella copiada.'); } if (navigator.clipboard) navigator.clipboard.writeText(t).then(ok, function () { tos('Mantenga apretada la huella para copiarla.'); }); else tos('Mantenga apretada la huella para copiarla.'); }; });
})();
/* ---- indice de las paginas de adentro ---- */
(function () { var l = qs('.ind a'), u = -1; if (!l.length) return; var s = l.map(function (a) { return $(a.getAttribute('href').slice(1)); }); addEventListener('scroll', function () { var k = 0; s.forEach(function (e, i) { if (e && e.getBoundingClientRect().top < innerHeight * .35) k = i; }); if (k === u) return; u = k; l.forEach(function (a, i) { a.classList.toggle('aca', i === k); }); var n = l[k].parentNode; if (n.scrollWidth > n.clientWidth) n.scrollTo({ left: l[k].offsetLeft - 60, behavior: CALMA ? 'auto' : 'smooth' }); }, { passive: true }); })();
