// ---------- teclas ----------
function key(k, seco) { buzz(k === 'ok' ? 'fuerte' : 'toque'); if (!seco) snd('tap'); if (S.demo) return; call('key', { k: k }).catch(function (e) { toast(e.message, 'x'); }); }
var PAD = { g: 0, h: 0 }, DIR = { up: [0, 0, 1, 50, 8, -1], right: [90, 1, 0, 92, 50, 1], down: [180, 0, -1, 50, 92, 1], left: [270, -1, 0, 8, 50, -1] };
function empuja(k) { // el disco se inclina hacia donde apretas y el aro gira un punto
  var d = $('dpad'), v = DIR[k]; if (!v) { var o = document.createElement('div'); o.className = 'onda'; d.appendChild(o); setTimeout(function () { o.remove(); }, 720); return; }
  d.style.setProperty('--d', v[0] + 'deg'); d.style.setProperty('--ry', (v[1] * 11) + 'deg'); d.style.setProperty('--rx', (v[2] * 11) + 'deg'); d.style.setProperty('--fx', v[3] + '%'); d.style.setProperty('--fy', v[4] + '%'); d.classList.add('ap'); PAD.g += v[5] * 6; d.querySelector('.aro').style.transform = 'rotate(' + PAD.g + 'deg)';
}
function sueltaPad() { var d = $('dpad'); d.classList.remove('ap'); d.style.setProperty('--rx', '0deg'); d.style.setProperty('--ry', '0deg'); }
qs('#dpad [data-k]').forEach(function (el) {
  var k = el.getAttribute('data-k'), t1, t2, baja = false; var stop = function () { if (!baja) return; baja = false; clearTimeout(t1); clearInterval(t2); el.classList.remove('act'); setTimeout(sueltaPad, 70); };
  el.addEventListener('pointerdown', function (e) { e.preventDefault(); try { el.setPointerCapture(e.pointerId); } catch (x) {} baja = true; el.classList.add('act'); empuja(k); key(k); if (k !== 'ok') t1 = setTimeout(function () { t2 = setInterval(function () { empuja(k); key(k); }, 115); }, 420); });
  ['pointerup', 'pointercancel', 'lostpointercapture'].forEach(function (ev) { el.addEventListener(ev, stop); }); document.addEventListener('visibilitychange', stop); addEventListener('blur', stop);
});
qs('.tk[data-k], .bb[data-k]').forEach(function (el) { el.addEventListener('click', function () { var k = el.getAttribute('data-k'); if (k === 'settings') { buzz(); send('key', { k: k }, 'Ajustes abiertos en la TV', 'b-gear-six'); } else key(k); }); });
qs('[data-media]').forEach(function (el) { el.addEventListener('click', function () { medio(el.getAttribute('data-media')); }); });
function medio(c) { buzz(); snd('tap'); if (c === 'toggle') { var m = S.state.media || {}; if (m.titulo || m.app) { m.play = !m.play; sonando(); } else { key('playpause', true); return; } } send('media', { cmd: c }); }

// ---------- volumen: barra que se arrastra ----------
var VO = { n: null, dr: false, t: 0, ult: 0 };
function audio(a) { if (a && a.volumen !== undefined) { S.state.audio = a; if (!VO.dr) renderVol(); } }
function renderVol() {
  var a = S.state.audio || {}, v = VO.dr ? VO.n : a.volumen; if (v === undefined || v === null) v = 0; var e = $('vol'); e.style.setProperty('--n1', v); e.classList.toggle('mudo', !!a.mute);
  qs('.riel em').forEach(function (x) { x.style.fontStyle = 'normal'; txt(x, a.mute ? 'Silencio' : 'Volumen'); }); qs('.riel b').forEach(function (x) { txt(x, Math.round(v)); }); pon('muteIc', '<use href="#b-speaker-' + (a.mute || !v ? 'slash' : v < 40 ? 'low' : 'high') + '"/>');
}
function vol(d) { buzz(d ? 'roce' : 'toque'); snd('tap'); if (S.demo) { var a = S.state.audio = S.state.audio || { volumen: 0 }; a.volumen = lim(a.volumen + d * 4, 0, 100); if (!d) a.mute = !a.mute; else a.mute = false; renderVol(); return; } call('volume', { dir: d }).then(audio).catch(function (e) { toast(e.message, 'x'); }); }
qs('[data-vol]').forEach(function (el) { var d = +el.getAttribute('data-vol'), t1, t2, h = false; el.addEventListener('pointerdown', function () { h = false; if (d) t1 = setTimeout(function () { h = true; t2 = setInterval(function () { vol(d); }, 130); }, 420); }); var fin = function () { clearTimeout(t1); clearInterval(t2); }; ['pointerup', 'pointercancel', 'pointerleave'].forEach(function (x) { el.addEventListener(x, fin); }); document.addEventListener('visibilitychange', fin); addEventListener('blur', fin); el.addEventListener('click', function () { if (!h) vol(d); }); });
(function () {
  var r = $('riel'), x0, n0, id = null, mov = false; function pide(fin) { var n = Date.now(); clearTimeout(VO.t); if (fin || n - VO.ult > 110) { VO.ult = n; if (!S.demo) call('volume', { nivel: Math.round(VO.n) }).then(audio).catch(function () {}); else { S.state.audio.volumen = Math.round(VO.n); S.state.audio.mute = false; } } else VO.t = setTimeout(function () { pide(true); }, 120); }
  r.addEventListener('pointerdown', function (e) { id = e.pointerId; x0 = e.clientX; n0 = (S.state.audio || {}).volumen || 0; mov = false; try { r.setPointerCapture(id); } catch (x) {} });
  r.addEventListener('pointermove', function (e) { if (e.pointerId !== id) return; var dx = e.clientX - x0; if (!mov && Math.abs(dx) < 7) return; if (!mov) { mov = true; VO.dr = true; $('vol').classList.add('dr'); } var v = lim(n0 + dx / r.clientWidth * 100, 0, 100); if (Math.floor(v / 5) !== Math.floor((VO.n === null ? n0 : VO.n) / 5)) buzz('roce'); VO.n = v; if (S.state.audio) S.state.audio.mute = false; renderVol(); pide(); });
  function fin(e) { if (e.pointerId !== id) return; id = null; if (mov) { pide(true); if (S.state.audio) S.state.audio.volumen = Math.round(VO.n); } $('vol').classList.remove('dr'); VO.dr = false; VO.n = null; renderVol(); } r.addEventListener('pointerup', fin); r.addEventListener('pointercancel', fin);
})();
window.orionHwVolume = function (d) { if (!S.connected) return false; call('volume', { dir: d }).then(function (a) { audio(a); if (S.view !== 'control') isla('<span class="bo">' + ic('b-speaker-high') + '</span><div class="tx num">Volumen ' + (a.mute ? 'en silencio' : a.volumen) + '</div>', '', 1300); }).catch(function () {}); buzz('roce'); return true; };

// ---------- cruceta, tactil y cursor ----------
var MODOS = ['dpad', 'touch', 'cursor'];
function segPone(el, i) { el.style.setProperty('--i', i); qs('button', el).forEach(function (b, j) { b.classList.toggle('on', j === Math.round(i)); }); }
function applyMode() {
  var m = S.mode; segPone($('modeSeg'), MODOS.indexOf(m)); $('dpad').classList.toggle('oculto', m !== 'dpad'); $('touch').classList.toggle('oculto', m === 'dpad'); $('dpad').className = 'orbita f-' + pget('pad', 'orbita') + (m !== 'dpad' ? ' oculto' : '');
  $('touchHint').textContent = m === 'cursor' ? 'Deslizá para mover el cursor. Tocá para hacer clic. Con dos dedos desplazás la página.' : 'Deslizá para moverte. Tocá para elegir. Mantené para volver atrás.'; if (m !== 'cursor') cursorHide();
}
function cursorHide() { if (S.connected && !S.demo) call('cursor', { act: 'hide' }).catch(function () {}); }
qs('#modeSeg button').forEach(function (b) { b.addEventListener('click', function () { S.mode = b.getAttribute('data-mode'); pset('mode', S.mode); buzz('roce'); snd('tap'); applyMode(); if (S.mode === 'cursor') cur('show', 0, 0); }); });
var curErr = 0; function cur(act, dx, dy) { if (S.demo || !S.ws || S.ws.readyState !== 1) return; call('cursor', { act: act, dx: Math.round(dx * 10) / 10, dy: Math.round(dy * 10) / 10 }).catch(function (e) { if (Date.now() - curErr > 4000) { curErr = Date.now(); toast(e.message, 'x'); } }); }
(function touchpad() {
  var el = $('touch'), P = {}, n = 0, sx, sy, moved, hold, lastX, lastY, dot, STEP = 46, held = false, accX = 0, accY = 0, tmr = null, scY = 0, scX = 0, scrolled = false;
  function pos(e) { var r = el.getBoundingClientRect(); return [e.clientX - r.left, e.clientY - r.top]; } function flush() { tmr = null; if (accX || accY) { cur('move', accX, accY); accX = accY = 0; } } function foco(p) { el.style.setProperty('--mx', p[0] + 'px'); el.style.setProperty('--my', p[1] + 'px'); }
  function gota(p) { var r = document.createElement('div'); r.className = 'gota'; r.style.left = p[0] + 'px'; r.style.top = p[1] + 'px'; el.appendChild(r); setTimeout(function () { r.remove(); }, 570); }
  el.addEventListener('pointerdown', function (e) {
    e.preventDefault(); try { el.setPointerCapture(e.pointerId); } catch (x) {} var p = pos(e); P[e.pointerId] = p; n = Object.keys(P).length; el.classList.add('en'); foco(p);
    if (n === 1) { sx = lastX = p[0]; sy = lastY = p[1]; moved = false; held = false; scrolled = false; if (dot) dot.remove(); dot = document.createElement('div'); dot.className = 'rast'; dot.style.left = p[0] + 'px'; dot.style.top = p[1] + 'px'; el.appendChild(dot); hold = setTimeout(function () { if (!moved) { held = true; if (S.mode === 'cursor') { cur('long', 0, 0); buzz('fuerte'); } else key('back'); gota(p); } }, 600); }
    else { clearTimeout(hold); scrolled = true; scY = scX = 0; }
  });
  el.addEventListener('pointermove', function (e) {
    if (!P[e.pointerId]) return; var p = pos(e), o = P[e.pointerId], dx = p[0] - o[0], dy = p[1] - o[1]; P[e.pointerId] = p; if (n < 2) foco(p);
    if (S.mode === 'cursor') {
      if (n >= 2) { scX += dx; scY += dy; if (Math.abs(scX) > 24 || Math.abs(scY) > 24) { cur('scroll', scX * 4, scY * 4); scX = scY = 0; } return; }
      if (Math.abs(p[0] - sx) + Math.abs(p[1] - sy) > 6) { moved = true; clearTimeout(hold); } if (dot) { dot.style.left = p[0] + 'px'; dot.style.top = p[1] + 'px'; }
      var sp = Math.hypot(dx, dy), g = 2.6 + Math.min(3.4, sp / 6); accX += dx * g; accY += dy * g; if (!tmr) tmr = setTimeout(flush, 33); return; // lento = preciso, rapido = alcanza toda la pantalla
    }
    if (n >= 2) return; if (dot) { dot.style.left = p[0] + 'px'; dot.style.top = p[1] + 'px'; } var ddx = p[0] - lastX, ddy = p[1] - lastY;
    if (Math.abs(ddx) >= STEP || Math.abs(ddy) >= STEP) { moved = true; clearTimeout(hold); if (Math.abs(ddx) > Math.abs(ddy)) key(ddx > 0 ? 'right' : 'left'); else key(ddy > 0 ? 'down' : 'up'); lastX = p[0]; lastY = p[1]; }
  });
  function up(e) { var p = P[e.pointerId]; if (!p) return; delete P[e.pointerId]; var left = Object.keys(P).length; if (left === 0) { clearTimeout(hold); flush(); if (!moved && !held && !scrolled && Math.hypot(p[0] - sx, p[1] - sy) < 12) { if (S.mode === 'cursor') { cur('click', 0, 0); buzz('fuerte'); snd('tap'); } else key('ok'); gota(p); } if (dot) { dot.remove(); dot = null; } } n = left; }
  el.addEventListener('pointerup', up); el.addEventListener('pointercancel', up);
})();

// ---------- escribir en la TV ----------
function teclado() {
  buzz(); var c = hoja('<h1>Escribir en la TV</h1><p class="sub">Primero elegí un campo de texto en la TV, por ejemplo la búsqueda. Lo que escribas acá aparece allá.</p><input class="campo" id="kbTxt" placeholder="Escribí acá" autocomplete="off" autocapitalize="off" enterkeyhint="search"><div class="par" style="margin-top:12px"><button class="bt" id="kbClear">' + ic('b-backspace') + 'Borrar</button><button class="bt pri" id="kbEnter">' + ic('b-magnifying-glass') + 'Buscar</button></div>'), inp = $('kbTxt'), h;
  setTimeout(function () { inp.focus(); }, 320); inp.addEventListener('input', function () { clearTimeout(h); h = setTimeout(function () { call('text', { texto: inp.value }).catch(function (e) { toast(e.message, 'x'); }); }, 260); }); var ir = function () { buzz('fuerte'); clearTimeout(h); send('text', { texto: inp.value, enter: true }, 'Enviado a la TV'); closeSheet(); };
  inp.addEventListener('keydown', function (e) { if (e.key === 'Enter') ir(); }); $('kbClear').onclick = function () { inp.value = ''; call('text', { texto: '' }).catch(function () {}); buzz(); }; $('kbEnter').onclick = ir; return c;
}
$('btnKeyboard').addEventListener('click', teclado);

// ---------- lo que suena ----------
function caraDe(m, grande) { var p = S.state.primer_plano, a = (S.apps || []).filter(function (x) { return m.app && x.nombre === m.app || !m.app && x.paquete === p; })[0], x = a && HD[a.paquete]; return x ? '<img src="' + x.i + '" alt="">' : a && a.icono && !grande ? '<img src="' + srcDe(a) + '" alt="" style="object-fit:contain;padding:5%">' : ic(m.titulo ? 'd-music-notes' : 'd-television-simple'); }
function sonando() {
  var m = S.state.media || {}, a = nomApp(S.state.primer_plano); if (!S.connected && $('stDot').classList.contains('ok')) return; txt('npT', m.titulo || m.app || (S.connected ? a || 'Nada sonando' : 'TV sin conexión')); txt('npS', m.titulo ? (m.artista ? m.artista + ', ' : '') + (m.app || '') : m.disponible === false ? 'Falta un permiso en la TV' : S.connected ? 'Tocá para ver los controles' : 'Tocá arriba para reconectar');
  pon('npC', caraDe(m)); pon('npP', '<use href="#f-' + (m.play ? 'pause' : 'play') + '"/>'); if ($('snP')) sonHoja();
}
function sonHoja() {
  var m = S.state.media || {}; txt('snT', m.titulo || m.app || nomApp(S.state.primer_plano) || 'Nada sonando'); txt('snA', m.artista || (m.titulo ? m.app || '' : 'Los controles funcionan igual con cualquier app')); pon('snC', caraDe(m, true)); pon('snP', ic('f-' + (m.play ? 'pause' : 'play')));
}
$('sonaAb').addEventListener('click', function () {
  buzz('roce'); hoja('<div class="son"><div class="tapa" id="snC"></div><h1 id="snT"></h1><p class="sub" id="snA"></p><div class="trans"><button data-m="prev" aria-label="Anterior">' + ic('f-skip-back') + '</button><button data-t="rew" aria-label="Retroceder">' + ic('f-rewind') + '</button><button class="g" data-m="toggle" id="snP" aria-label="Reproducir o pausar"></button><button data-t="ff" aria-label="Adelantar">' + ic('f-fast-forward') + '</button><button data-m="next" aria-label="Siguiente">' + ic('f-skip-forward') + '</button></div></div><div class="llaves"><button class="llave" id="snO"><span class="cu">' + ic('d-megaphone-simple') + '</span><span><b>Omitir anuncio</b><small>Apenas se pueda</small></span></button><button class="llave" id="snM"><span class="cu">' + ic('d-crosshair-simple') + '</span><span><b>Ir a un minuto</b><small>Escribí a cuál</small></span></button></div>'); sonHoja();
  qs('[data-m]', $('hojaC')).forEach(function (b) { b.onclick = function () { medio(b.getAttribute('data-m')); }; }); qs('[data-t]', $('hojaC')).forEach(function (b) { b.onclick = function () { key(b.getAttribute('data-t')); }; }); $('snO').onclick = function () { ACTOS.omitir.f(); };
  $('snM').onclick = function () { buzz(); hoja('<h1>Ir a un minuto</h1><p class="sub">Escribilo como en el reproductor.</p><input class="campo num" id="miT" placeholder="1:40" inputmode="numeric" autocomplete="off" style="font-size:1.6rem;text-align:center;font-weight:680"><button class="bt pri lleno" id="miG" style="margin-top:12px">Ir</button>', { volver: function () { $('sonaAb').click(); } }); var i = $('miT'); setTimeout(function () { i.focus(); }, 300); i.addEventListener('input', function () { var n = i.value.replace(/\D/g, '').slice(0, 6); i.value = n.length > 4 ? n.slice(0, -4) + ':' + n.slice(-4, -2) + ':' + n.slice(-2) : n.length > 2 ? n.slice(0, -2) + ':' + n.slice(-2) : n; }); var ir = function () { var t = i.value.trim(); if (!t) return; if (!/:/.test(t)) t = 'minuto ' + t; closeSheet(); ordena('andá al ' + (/minuto/.test(t) ? t : 'minuto ' + t), 'Yendo al ' + (/minuto/.test(t) ? t : 'minuto ' + t)); }; $('miG').onclick = ir; i.addEventListener('keydown', function (e) { if (e.key === 'Enter') ir(); }); };
});
/** una orden para Orion desde cualquier boton: contesta en la isla */
function ordena(t, mientras) { if (!S.connected) { toast('La TV no está conectada', 'x'); return; } buzz(); isla('<span class="bo"><span class="cinto" style="gap:4px;transform:scale(.62)"><i></i><i></i><i></i></span></span><div class="tx">' + esc(mientras || t) + '</div>', '', 0); call('ia.orden', { texto: t }, 110000).then(function (r) { anotaOrden(t, r); if (r.confirma) preguntaIsla(r.texto); else toast(r.texto || 'Listo', r.ok === false ? 'x' : 'b-check'); snd(r.ok === false ? 'error' : 'ok', 0.4); }).catch(function (e) { toast(e.message, 'x'); snd('error', 0.4); }); }
function preguntaIsla(t) { isla('<div class="tx" style="padding-left:10px">' + esc(t) + '<div class="par" style="margin:8px 0 4px"><button class="bt chi" id="isN">No</button><button class="bt pri chi" id="isS">Sí</button></div></div>', '', 0); ISL.voz = true; $('isS').onclick = function (e) { e.stopPropagation(); ordena('sí', 'Haciéndolo'); }; $('isN').onclick = function (e) { e.stopPropagation(); islaFuera(); call('ia.orden', { texto: 'no' }).catch(function () {}); }; }

// ---------- botones propios ----------
var ACTOS = {
  omitir: { n: 'Omitir anuncio', i: 'megaphone-simple', f: function () { buzz('fuerte'); snd('tap'); call('skip').then(function () { toast('Buscando el botón del anuncio', 'b-megaphone-simple'); }).catch(function (e) { toast(e.message, 'x'); }); } },
  pc: { n: 'Mi PC', i: 'desktop', f: function () { acto('pc'); } }, encender: { n: 'Encender', i: 'power', f: function () { buzz(); encender(); } }, mudo: { n: 'Silenciar', i: 'speaker-slash', f: function () { vol(0); } },
  cine: { n: 'Modo cine', i: 'film-slate', f: function () { modo('cine_auto'); } }, noche: { n: 'Modo noche', i: 'moon-stars', f: function () { modo('noche'); } }, viaje: { n: 'Viaje espacial', i: 'rocket-launch', f: function () { acto('viaje'); } }, hdmi1: { n: 'HDMI 1', i: 'plugs-connected', f: function () { acto('hdmi1'); } },
  centro: { n: 'Centro de control', i: 'faders', f: function () { acto('control'); } }, reposo: { n: 'Reposo', i: 'moon', f: function () { send('power', { accion: 'sleep' }, 'TV en reposo', 'b-moon'); } }, t30: { n: 'Apagar en 30 min', i: 'timer', f: function () { buzz(); send('sleep', { min: 30 }, 'Se apaga en 30 min', 'b-timer'); } }, arcanum: { n: 'ARCANUM', i: 'magic-wand', f: function () { jugar(); } }, escribir: { n: 'Escribir', i: 'keyboard', f: function () { teclado(); } }, bienvenida: { n: 'Bienvenida', i: 'star-four', f: function () { acto('anim-intro'); } }
};
var BOT0 = [{ t: 'acto', v: 'omitir' }, { t: 'acto', v: 'pc' }, { t: 'acto', v: 'cine' }, { t: 'acto', v: 'encender' }];
function botones() { var b = pjson('botones', BOT0); return Array.isArray(b) ? b.filter(function (x) { return x.t !== 'acto' || ACTOS[x.v]; }) : BOT0; }
function botN(b) { return b.t === 'acto' ? ACTOS[b.v].n : b.n; } function botI(b) { return b.t === 'acto' ? ACTOS[b.v].i : b.i || (b.t === 'app' ? 'app-window' : 'star-four'); }
function fotoDe(p) { return HD[p] ? '<img class="ic foti" src="' + HD[p].i + '" alt="">' : ic('d-app-window'); } function botD(b) { return b.t === 'app' ? fotoDe(b.v) : ic('d-' + botI(b)); }
function botVa(b) { if (b.t === 'acto') ACTOS[b.v].f(); else if (b.t === 'app') abrirApp(b.v, b.n); else ordena(b.v); }
function atajos() {
  var l = botones(); if (!pon('atajos', l.map(function (b, i) { return '<button class="at luzt" data-b="' + i + '">' + botD(b) + esc(botN(b)) + '</button>'; }).join('') + '<button class="at mas" id="atMas" aria-label="Editar botones">' + ic('b-plus') + '</button>')) return;
  qs('[data-b]', $('atajos')).forEach(function (e) { e.onclick = function () { botVa(l[+e.getAttribute('data-b')]); }; }); $('atMas').onclick = function () { buzz('roce'); editaBotones(); };
}
function guardaBotones(l) { pset('botones', JSON.stringify(l)); atajos(); }
function editaBotones(volver) {
  var l = botones().slice(), c = hoja('<h1>Tus botones</h1><p class="sub">Salen en Control, debajo de lo que suena. Arrastrá para ordenar.</p><div id="boL"></div><h2>Agregar</h2><div class="cata" id="boC"></div><h2>Orden para Orión</h2><p class="sub" style="margin-bottom:12px">Un botón que le dice algo a Orión por vos.</p><input class="campo" id="boF" placeholder="Poné lofi en YouTube" autocomplete="off"><input class="campo" id="boN" placeholder="Nombre del botón" maxlength="22" autocomplete="off" style="margin-top:8px"><div class="icos" id="boI"></div><button class="bt pri lleno" id="boA">' + ic('b-plus') + 'Crear botón</button>', { volver: volver });
  var ICO = ['star-four', 'music-notes', 'film-slate', 'television-simple', 'moon-stars', 'sun', 'game-controller', 'rocket-launch', 'planet', 'heart', 'lightning', 'coffee', 'soccer-ball', 'newspaper', 'microphone-stage', 'paint-brush-broad'], el = 0;
  function lista() {
    $('boL').innerHTML = l.length ? l.map(function (b, i) { return '<div class="orden" data-i="' + i + '">' + botD(b) + '<b>' + esc(botN(b)) + '</b><button class="fu" aria-label="Quitar">' + ic('b-x') + '</button><span class="ma">' + ic('b-dots-six-vertical') + '</span></div>'; }).join('') : '<p class="sub">No hay botones. Agregá uno de abajo.</p>';
    qs('.orden', $('boL')).forEach(function (e) {
      var i = +e.getAttribute('data-i'); e.querySelector('.fu').onclick = function () { buzz(); l.splice(i, 1); guardaBotones(l); lista(); cata(); }; var m = e.querySelector('.ma'), y0, d = 0, H = 66;
      m.addEventListener('pointerdown', function (v) { v.preventDefault(); m.setPointerCapture(v.pointerId); y0 = v.clientY; d = 0; e.classList.add('mv'); buzz('roce'); }); m.addEventListener('pointermove', function (v) { if (y0 === undefined) return; var dy = v.clientY - y0, n = lim(Math.round(dy / H), -i, l.length - 1 - i); e.style.transform = 'translateY(' + dy + 'px)'; if (n !== d) { d = n; buzz('roce'); } qs('.orden', $('boL')).forEach(function (o, j) { if (o !== e) { o.style.transition = 'transform .25s'; o.style.transform = d > 0 && j > i && j <= i + d ? 'translateY(-' + H + 'px)' : d < 0 && j < i && j >= i + d ? 'translateY(' + H + 'px)' : ''; } }); });
      var fin = function () { if (y0 === undefined) return; y0 = undefined; if (d) { var x = l.splice(i, 1)[0]; l.splice(i + d, 0, x); guardaBotones(l); } lista(); }; m.addEventListener('pointerup', fin); m.addEventListener('pointercancel', fin);
    });
  }
  function cata() {
    var h = Object.keys(ACTOS).filter(function (k) { return !l.some(function (b) { return b.t === 'acto' && b.v === k; }); }).map(function (k) { return '<button class="at" data-ca="' + k + '">' + ic('d-' + ACTOS[k].i) + ACTOS[k].n + '</button>'; }).join(''); (S.apps || []).forEach(function (a) { if (!l.some(function (b) { return b.t === 'app' && b.v === a.paquete; })) h += '<button class="at" data-cp="' + esc(a.paquete) + '" data-cn="' + esc(a.nombre) + '">' + fotoDe(a.paquete) + esc(a.nombre) + '</button>'; }); $('boC').innerHTML = h;
    var mas = function (b) { if (l.length >= 12) { toast('Entran hasta 12 botones', 'x'); return; } buzz(); snd('tap'); l.push(b); guardaBotones(l); lista(); cata(); }; qs('[data-ca]', c).forEach(function (b) { b.onclick = function () { mas({ t: 'acto', v: b.getAttribute('data-ca') }); }; }); qs('[data-cp]', c).forEach(function (b) { b.onclick = function () { mas({ t: 'app', v: b.getAttribute('data-cp'), n: b.getAttribute('data-cn') }); }; });
  }
  function icos() { $('boI').innerHTML = ICO.map(function (n, i) { return '<button class="' + (i === el ? 'on' : '') + '" data-ic="' + i + '" aria-label="Ícono ' + (i + 1) + '">' + ic('d-' + n) + '</button>'; }).join(''); qs('[data-ic]', c).forEach(function (b) { b.onclick = function () { el = +b.getAttribute('data-ic'); buzz('roce'); icos(); }; }); }
  lista(); cata(); icos(); $('boA').onclick = function () { var f = $('boF').value.trim(), n = $('boN').value.trim() || f; if (!f) { toast('Escribí qué tiene que hacer Orión', 'b-star-four'); return; } if (l.length >= 12) { toast('Entran hasta 12 botones', 'x'); return; } buzz('fuerte'); l.push({ t: 'orden', v: f, n: n.length > 22 ? n.slice(0, 21) + '…' : n, i: ICO[el] }); guardaBotones(l); $('boF').value = $('boN').value = ''; lista(); toast('Botón creado'); $('hojaC').scrollTo({ top: 0, behavior: 'smooth' }); };
}
