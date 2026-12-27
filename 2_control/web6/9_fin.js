// ---------- volver ----------
window.orionBack = function () { // true: habia algo para cerrar adentro. false: la app pasa a segundo plano, sin cerrarse
  if ($('hoja').classList.contains('on')) { if (HO.volver) HO.volver(); else closeSheet(); return true; } if (S.gate) return false; if (escribe()) { document.activeElement.blur(); return true; } if (ES.on) { esCierra(); return true; } if (IA.oye) { dejar(true); return true; } if (S.view !== 'control') { show('control'); return true; }
  if (Date.now() - (S.saleT || 0) < 2600) { S.saleT = 0; islaFuera(); return false; } S.saleT = Date.now(); buzz('roce'); toast('Otra vez para salir', 'b-caret-left'); return true;
};
window.orionIr = function (v) { if (v === 'llaves') { show('orion'); setTimeout(claves, 260); return; } if (ORDEN.indexOf(v) >= 0) show(v); };
/** el teclado abierto: se guarda el menu y lo que se esta escribiendo queda siempre a la vista */
window.orionTeclado = function (alto) {
  var on = alto > 60, cambia = on !== TEC.on; TEC.on = on; TEC.alto = alto; document.body.classList.toggle('tec', on); if (cambia && !on) requestAnimationFrame(menuMide); franjas(); if (ES.on) requestAnimationFrame(esMide);
  if (on) [60, 280].forEach(function (ms) { setTimeout(function () { var a = document.activeElement; if (S.view === 'orion' && !ES.on) $('msgs').scrollTop = 1e6; if (escribe() && a.id !== 'iaTxt' && a.id !== 'pairCode') { var r = a.getBoundingClientRect(); if (r.bottom > innerHeight - 14 || r.top < 70) a.scrollIntoView({ block: 'center', behavior: 'auto' }); } }, ms); });
  else if (cambia && escribe() && nat('teclado')) document.activeElement.blur(); // si se guarda el teclado, el campo deja de estar activo: al tocarlo de nuevo se vuelve a abrir
};
window.orionBordes = function (t, b, l, r) { var k = t + '|' + b; if (orionBordes.k === k) return; orionBordes.k = k; RAIZ.style.setProperty('--st', t + 'px'); RAIZ.style.setProperty('--sb', b + 'px'); menuMide(); };
// tocar un campo siempre abre el teclado, aunque ya tuviera el foco
document.addEventListener('click', function (e) { var a = e.target; if (nat('teclado') && a && a === document.activeElement && escribe() && !TEC.on) try { NATIVE.teclado(true); } catch (x) {} });
if (!nat('manoEstado') && window.visualViewport) visualViewport.addEventListener('resize', function () { orionTeclado(innerHeight - visualViewport.height); });

/** al volver a la app: si la conexion se corto mientras el celular dormia, se arma de nuevo sin esperar */
function despierta() { if (S.demo || !S.host || S.gate === 'find') return; if (S.connected) { S.late = false; late(1800); } else { S.retry = 0; if (!S.ws || S.ws.readyState > 1) connect(); } }

// ---------- entrada ----------
function splash(done) {
  var sp = $('splash'); if (Q.get('nosplash') === '1') { sp.style.display = 'none'; $('app').classList.add('on'); done(); return; }
  var v = $('spV'), tv, lim2, end = function () {
    if (sp.classList.contains('out')) return; sp.classList.add('out'); clearTimeout(tv); clearTimeout(lim2); $('app').classList.add('on'); var m = $('menu'); if (m.animate && !calma()) m.animate([{ transform: 'translateY(120%)' }, { transform: 'none' }], { duration: 900, easing: getComputedStyle(RAIZ).getPropertyValue('--sua') || 'ease-out' });
    if (v) { var k = v.volume, f = setInterval(function () { k -= 0.12; if (k <= 0) { clearInterval(f); try { v.pause(); } catch (e) {} } else v.volume = k; }, 50); } setTimeout(function () { sp.style.display = 'none'; if (v) { v.removeAttribute('src'); v.load(); } }, 700); done();
  };
  sp.addEventListener('click', end); if (!S.isApp || !on('intro') || Q.get('rapido') === '1' || !v || v.canPlayType && !v.canPlayType('video/mp4')) { sp.classList.add('simple'); setTimeout(end, S.isApp ? 700 : 1300); return; }
  // la entrada: del hiperespacio al cinturon de Orion, que se vuelve el logo. Orion saluda con una frase distinta cada vez
  var arranco = false; v.src = 'intro.mp4'; v.volume = on('sfx') ? 0.9 : 0; v.muted = !on('sfx');
  v.addEventListener('playing', function () { if (arranco) return; arranco = true; sp.classList.add('va'); tv = setTimeout(function () { var n = 1 + (+pget('hola', '0') % 4); pset('hola', n); snd('v_hola' + n, 1); }, 2750); }); v.addEventListener('ended', end); v.addEventListener('error', function () { sp.classList.add('simple'); setTimeout(end, 900); });
  var p = v.play(); if (p && p.catch) p.catch(function () { v.muted = true; v.play().catch(function () { sp.classList.add('simple'); setTimeout(end, 900); }); }); lim2 = setTimeout(end, 7500); setTimeout(function () { if (!arranco) { sp.classList.add('simple'); setTimeout(end, 700); } }, 2200); // si el video no arranca, no se queda en negro
}

// ---------- modo demostracion (para capturas) ----------
{{DEMO}}

// ---------- arranque ----------
IA.modo = pget('iaModo', 'orden'); S.mode = pget('mode', 'dpad'); if (S.mode === 'cursor') S.mode = 'touch'; movimiento(); tema(pget('tema', 'rigel')); applyMode(); alto(); atajos(); renderVol(); dial(); if (nat('manoEstado')) $('iaMano').classList.remove('oculto');
var SIGUE = Q.get('sigue') === '1' ? pget('vista', '') : ''; show(ORDEN.indexOf(Q.get('view')) >= 0 ? Q.get('view') : ORDEN.indexOf(SIGUE) >= 0 ? SIGUE : 'control', true); menuMide(); MN.mini = nuevaOrbe($('mini'), { dpr: 2.5, calidad: .13, esc: 2.6, fps: 40 }); S.listo = true; if (nat('manoEstado')) { manoTrae(); manoGuarda(); }
if (S.demo) S.host = 'demo'; else if (location.protocol.indexOf('http') === 0 && location.host) S.host = location.host; else S.host = pget('host', '') || null;
splash(function () { connect(); if (Q.get('sigue') === '1' && pget('est', '')) { var c = pget('est', ''); conTv(9000).then(function () { estudio(c); }, function () {}); } });
document.addEventListener('visibilitychange', function () { if (document.hidden) { if (MN.mini) MN.mini.parar(); if (IA.orbe) IA.orbe.parar(); } else { ORB.slice().forEach(function (o) { o.revisa(); }); if (MN.mini) MN.mini.seguir(); if (IA.orbe && S.view === 'orion') IA.orbe.seguir(); despierta(); } });
if (S.isApp && window.orionVuelve) orionVuelve();
})();
