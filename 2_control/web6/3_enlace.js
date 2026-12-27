// ---------- conexion con la TV ----------
function tokenKey() { return 'token.' + S.host; }
function call(t, p, max) {
  p = p || {}; if (S.demo) return new Promise(function (r) { setTimeout(function () { r(demoCall(t, p)); }, t === 'ia.orden' || t === 'ia.charla' ? 1500 : 30); });
  return new Promise(function (res, rej) {
    if (!S.ws || S.ws.readyState !== 1) { rej(new Error('Sin conexión con la TV')); return; }
    var id = ++S.rid; p.t = t; p.id = id;
    S.pend[id] = { res: res, rej: rej, h: setTimeout(function () { delete S.pend[id]; rej(new Error('La TV no respondió')); }, max || 30000) };
    S.ws.send(JSON.stringify(p));
  });
}
function send(t, p, okMsg, icono) { return call(t, p).then(function (d) { if (okMsg) { toast(okMsg, icono || 'b-check'); snd('ok', 0.45); } return d; }).catch(function (e) { toast(e.message || 'No se pudo', 'x'); snd('error', 0.5); }); }
/** el nombre se escribe con tilde, venga como venga desde la TV */
function marca(t) { return String(t || 'OriónOS').replace(/Orion ?OS/gi, 'OriónOS').replace(' · ', ' '); }
function setStatus(kind, nom, sub) {
  clearTimeout(S.stT); if (kind !== 'ok' && S.everConnected && !S.gate && $('stDot').classList.contains('ok') && !setStatus.ya) { S.stT = setTimeout(function () { setStatus.ya = true; setStatus(kind, nom, sub); setStatus.ya = false; }, 1500); return; } // un corte de un segundo se arregla solo: no hace falta mostrarlo
  $('stDot').className = 'lg ' + kind; if (nom) S.nomTv = marca(nom); txt('stName', S.nomTv || 'OriónOS'); S.sub = sub || ''; if (kind === 'bad') renderState(); else subTv();
  if (nat('setConnected')) try { NATIVE.setConnected(kind === 'ok'); } catch (e) {}
}
function subTv() { var m = S.connected && S.state.media || {}, a = S.connected ? nomApp(S.state.primer_plano) : ''; if (!S.connected && $('stDot').classList.contains('ok')) return; txt('stSub', S.connected ? (m.titulo && (!a || !m.app || a === m.app) ? (m.app || a) + ': ' + m.titulo : a || 'Conectada') : S.sub || 'Sin conexión'); }
var APPS_N = { 'com.orioncodelabs.boot': 'En el inicio', 'com.google.android.youtube.tv': 'YouTube', 'com.netflix.ninja': 'Netflix', 'com.spotify.tv.android': 'Spotify', 'com.cine.reel': 'CineReel', 'com.orioncodelabs.arcanum': 'ARCANUM', 'com.android.tv.settings': 'Ajustes', 'com.google.android.apps.tv.launcherx': 'Google TV', 'com.android.vending': 'Play Store' };
function nomApp(p) { if (!p) return ''; if (APPS_N[p]) return APPS_N[p]; var a = (S.apps || []).filter(function (x) { return x.paquete === p; })[0]; return a ? a.nombre : /tvinput|tvcenter|live|wwtv/i.test(p) ? 'Entrada HDMI o TV en vivo' : /\./.test(p) ? '' : p; }
function connect() {
  clearTimeout(S.retryT); if (S.demo) { onConnected({ nombre: 'Tele del living' }); return; } if (!S.host) { gateFind(); return; }
  S.token = pget(tokenKey(), ''); setStatus('wait', null, 'Conectando'); if (!S.everConnected) gateConnecting(); var ws, viejo = S.ws; S.ws = null; if (viejo) try { viejo.close(); } catch (e) {}
  try { ws = new WebSocket('ws://' + S.host + '/ws'); } catch (e) { scheduleRetry(); return; } S.ws = ws; var opened = false; setTimeout(function () { if (S.ws === ws && !opened) sigue(); }, 1300); setTimeout(function () { if (S.ws === ws && !opened) { cae(ws); } }, 6000);
  ws.onopen = function () { if (S.ws !== ws) { try { ws.close(); } catch (e) {} return; } opened = true; S.retry = 0; S.oyo = Date.now(); ws.send(JSON.stringify({ t: 'hello', token: S.token, nombre: deviceName(), id: ++S.rid })); };
  ws.onmessage = function (e) { if (S.ws !== ws) return; S.oyo = Date.now(); var m; try { m = JSON.parse(e.data); } catch (x) { return; } onMsg(m); };
  ws.onclose = function () {
    if (S.ws !== ws) return; var was = S.connected; S.connected = false; S.ws = null; S.serie = 0;
    Object.keys(S.pend).forEach(function (k) { clearTimeout(S.pend[k].h); S.pend[k].rej(new Error('Se cortó la conexión')); }); S.pend = {}; setStatus('bad', null, 'Sin conexión');
    if (was && !document.hidden) { clearTimeout(S.lostT); S.lostT = setTimeout(function () { if (S.connected || S.lostSaid || document.hidden) return; S.lostSaid = true; snd('error', 0.6); setTimeout(function () { if (!S.connected) snd('v_perdida'); }, 500); }, 2600); } if (!opened) sigue();
    if (!opened && !S.everConnected && S.retry >= 2) { gateOffline(); return; } scheduleRetry();
  };
}
function scheduleRetry() { S.retry++; clearTimeout(S.retryT); S.retryT = setTimeout(connect, S.retry === 1 ? 250 : Math.min(8000, 600 * S.retry)); }
/** da por cortada una conexion que no contesta y arma otra */
function cae(ws) { if (!ws || S.ws !== ws) return; var f = ws.onclose; ws.onopen = ws.onmessage = ws.onclose = null; try { ws.close(); } catch (e) {} if (f) f(); }
/** con el celular dormido la conexion puede quedar cortada sin que nadie avise: se le pregunta a la TV y, si no contesta, se arma de nuevo */
function late(ms) { var ws = S.ws; if (S.demo || !ws || ws.readyState !== 1 || !S.connected || S.late) return; S.late = true; call('state', {}, ms || 4000).then(function (st) { S.late = false; if (st && st.t === 'state') onMsg(Object.assign({}, st, { rid: 0 })); }, function () { S.late = false; if (S.ws === ws && Date.now() - S.oyo > (ms || 4000) - 200) cae(ws); }); }
setInterval(function () { if (!document.hidden && S.connected && Date.now() - S.oyo > 14000) late(4000); }, 5000);
/** espera la conexion un momento: sirve para lo que se pide apenas se abre la app */
function conTv(ms) { if (S.connected || S.demo) return Promise.resolve(); if (!S.host) return Promise.reject(new Error('Elegí tu TV primero')); if (!S.ws) { S.retry = 0; connect(); } return new Promise(function (ok, mal) { var t0 = Date.now(), t = setInterval(function () { if (S.connected) { clearInterval(t); ok(); } else if (Date.now() - t0 > (ms || 5000)) { clearInterval(t); mal(new Error('La TV no está conectada. Fijate que esté prendida y en el mismo Wi-Fi.')); } }, 120); }); }
// si la TV cambio de direccion (por ejemplo, un Wi-Fi nuevo), la app la sigue sola con la misma vinculacion
function sigue() { if (!nat('discover') || S.gate === 'find' || (S.sigoT && Date.now() - S.sigoT < 7000)) return; S.sigoT = Date.now(); S.sigo = true; try { NATIVE.discover(); } catch (e) {} }
function hallada(list) {
  if (!S.sigo || S.connected || !S.host) return false; var u = {}; (list || []).forEach(function (t) { if (/^\d+\.\d+\.\d+\.\d+$/.test(t.ip || '')) u[t.ip + ':' + (t.puerto || 33333)] = 1; });
  var k = Object.keys(u), viejo = S.host; if (k.length !== 1 || k[0] === viejo) return false; S.sigo = false; ['token.', 'mac.'].forEach(function (c) { var v = pget(c + viejo, ''); if (v && !pget(c + k[0], '')) pset(c + k[0], v); });
  toast('La TV cambió de dirección: ya la encontré', 'b-check'); useHost(k[0]); return true;
}
function onMsg(m) {
  if (m.rid && S.pend[m.rid]) { var p = S.pend[m.rid]; clearTimeout(p.h); delete S.pend[m.rid]; if (m.t === 'error') p.rej(new Error(m.msg || 'Error')); else p.res(m.data !== undefined ? m.data : m); }
  switch (m.t) {
    case 'need_pair': gatePair(); break;
    case 'pair_shown': if ($('pairMsg')) $('pairMsg').textContent = 'Escribí los 4 números que muestra la TV.'; if ($('pairCode')) $('pairCode').focus(); break;
    case 'paired': pset(tokenKey(), m.token); S.token = m.token; snd('connect'); buzz('doble'); setTimeout(function () { snd('v_vinculado'); }, 700); onConnected(m.tv); break;
    case 'welcome': onConnected(m.tv); break;
    case 'state': if (m.n && S.serie && m.n < S.serie) break; if (m.n) S.serie = m.n; delete m.rid; S.state = m; renderState(); if (S.view === 'tele' && TE.i === 1) txt('sFg', nomApp(m.primer_plano) || '—'); break; // un aviso atrasado no pisa a uno mas nuevo
    case 'ia': if (S.view === 'orion' && IA.modo === 'orden' && !IA.oye) orbEst(m.estado); break;
    case 'ia_estado': S.iaTv = m.data; break;
    case 'error': if (!m.rid) { toast(m.msg || 'Error', 'x'); snd('error', 0.5); } break;
  }
}
function onConnected(tv) {
  var first = !S.everConnected; clearTimeout(S.lostT); S.connected = true; S.everConnected = true; S.lostSaid = false; S.sigo = false; S.okT = Date.now(); setStatus('ok', tv && tv.nombre || 'OriónOS'); closeGate();
  if (first && !S.demo) { snd('connect', 0.6); buzz('doble'); setTimeout(function () { snd('v_conectado'); }, 650); }
  call('state').then(function (st) { if (st && st.t === 'state') onMsg(Object.assign({}, st, { rid: 0 })); }).catch(function () {});
  refreshInfo(); if (S.view === 'orion') orbEst('reposo'); if (ES.on) esTrae(true); else { ES.d = null; if (S.view === 'tele') esTapaTrae(); } sincroniza(); setTimeout(function () { loadApps(!S.demo && first); }, 500); if (first && Q.get('sigue') !== '1') setTimeout(novedades, 1500);
}
function deviceName() {
  var ua = navigator.userAgent, m = ua.match(/Android [\d.]+; ([^;)]+)/), base = m ? m[1].replace(/Build.*/, '').trim() : /iPhone/.test(ua) ? 'iPhone' : /iPad/.test(ua) ? 'iPad' : /Windows/.test(ua) ? 'PC Windows' : /Mac/.test(ua) ? 'Mac' : 'Navegador';
  return (nat('equipo') ? NATIVE.equipo() : base) + (S.isApp ? ' (app)' : ' (web)');
}

// ---------- puerta: buscar, conectar y vincular ----------
function gate(html) { $('puertaC').innerHTML = html; $('puerta').classList.remove('oculto'); document.body.classList.add('conp'); }
function closeGate() { document.body.classList.remove('conp'); $('puerta').classList.add('oculto'); $('puertaC').innerHTML = ''; S.gate = null; }
var SONAR = '<div class="sonar"><i></i><i></i><i></i><img src="img/mark.png" alt=""></div>';
function soloChat() { return nat('charla') ? '<button class="bt lleno" id="gSolo">' + ic('b-chat-circle-dots') + 'Solo quiero charlar con Orión</button>' : ''; }
function atarSolo() { var b = $('gSolo'); if (b) b.onclick = function () { S.solo = true; closeGate(); IA.modo = 'charla'; if (S.view === 'orion') iaModo('charla'); else show('orion'); }; }
function otraTv() { S.host = null; pset('host', ''); if (S.ws) { var w = S.ws; S.ws = null; try { w.close(); } catch (e) {} } S.connected = false; S.everConnected = false; setStatus('wait', 'OriónOS', 'Buscando la TV'); gateFind(); }
function gateConnecting() {
  if (S.solo) return; S.gate = 'conn'; gate(SONAR + '<h1>Conectando</h1><p class="sub">Buscando tu TV en el Wi-Fi</p>' + (S.isApp ? '<button class="bt lleno" id="gChange">Elegir otra TV</button>' : '') + soloChat()); atarSolo(); if ($('gChange')) $('gChange').onclick = otraTv;
}
function gateOffline() {
  S.gate = 'off'; setStatus('bad', null, 'Sin conexión'); if (S.solo) { scheduleRetry(); return; } var mac = wakeMac();
  gate(SONAR.replace('sonar"', 'sonar qui"') + '<h1>No encuentro la TV</h1><p class="sub">Fijate que esté prendida y que el celular esté en el mismo Wi-Fi.</p><button class="bt pri lleno" id="gRetry">Reintentar</button>' + (mac && nat('wake') ? '<button class="bt lleno" id="gWake">' + ic('b-power') + 'Encender la TV</button>' : '') + (S.isApp ? '<button class="bt lleno" id="gChange">Elegir otra TV</button>' : '') + soloChat()); atarSolo();
  $('gRetry').onclick = function () { S.retry = 0; S.sigoT = 0; connect(); }; if ($('gChange')) $('gChange').onclick = otraTv; if ($('gWake')) $('gWake').onclick = function () { wakeSend(mac); S.retry = 0; S.retryT = setTimeout(connect, 6000); }; sigue();
}
function gateFind() {
  S.gate = 'find'; gate(SONAR + '<h1>Buscando tu TV</h1><p class="sub">El celular tiene que estar en el mismo Wi-Fi que la TV.</p><div id="foundList"></div><div class="par"><input class="campo" id="manualIp" placeholder="O escribí su IP" inputmode="decimal" autocomplete="off"><button class="bt pri" id="manualGo" style="flex:0 0 auto">Conectar</button></div><button class="bt lleno" id="findAgain" style="margin-top:10px">' + ic('b-arrows-clockwise') + 'Buscar de nuevo</button>' + soloChat()); atarSolo();
  $('manualGo').onclick = function () { var v = $('manualIp').value.trim(); if (v) useHost(v.indexOf(':') > 0 ? v : v + ':33333'); }; $('findAgain').onclick = discover; discover();
}
function discover() { var fl = $('foundList'); if (fl) fl.innerHTML = ''; if (nat('discover')) { try { NATIVE.discover(); } catch (e) {} } else if (fl) fl.innerHTML = '<p class="sub">Escribí la IP que aparece en la sección App móvil de OriónOS.</p>'; }
window.orionDiscovered = function (list) {
  if (hallada(list)) return; var fl = $('foundList'); if (!fl) return; if (!list || !list.length) { fl.innerHTML = '<p class="sub">No apareció ninguna TV. Probá escribir la IP.</p>'; return; }
  fl.innerHTML = '<div class="lista">' + list.map(function (t, i) { return '<button class="ren" data-i="' + i + '">' + ic('d-television-simple') + '<div><b>' + esc(marca(t.nombre)) + '</b><small>' + esc(t.ip) + '</small></div>' + ic('b-caret-right', 'style="width:18px;height:18px"') + '</button>'; }).join('') + '</div>';
  qs('[data-i]', fl).forEach(function (b) { b.onclick = function () { var t = list[+b.getAttribute('data-i')]; buzz(); useHost(t.ip + ':' + (t.puerto || 33333)); }; }); if (list.length === 1 && !pget('host', '')) useHost(list[0].ip + ':' + (list[0].puerto || 33333));
};
function useHost(h) { S.host = h; pset('host', h); S.retry = 0; S.everConnected = false; if (S.ws) { var w = S.ws; S.ws = null; try { w.close(); } catch (e) {} } connect(); }
/** quien escanea el codigo de la TV llega al navegador: primero se le ofrece la app */
function gateApp() {
  S.gate = 'app'; S.connected = false; setStatus('wait', null, 'Sin vincular');
  gate(SONAR + '<h1>Tu celular, tu control</h1><p class="sub">Con la app manejás la TV, escribís con el teclado del celular y le hablás a Orión.</p><a class="bt pri lleno" id="gBaja" href="/OrionRemote.apk" download style="text-decoration:none">' + ic('b-download-simple') + 'Descargar la app</a><p class="sub oculto" id="gPasos">Cuando termine, abrí el archivo y tocá Instalar. Si Android pregunta, permití instalar apps desde tu navegador. Después abrí la app: encuentra la TV sola.</p><button class="bt lleno" id="gAca" style="margin-top:10px">Usar acá, sin instalar</button>');
  $('gBaja').onclick = function () { buzz(); $('gPasos').classList.remove('oculto'); }; $('gAca').onclick = function () { buzz(); S.acaNomas = true; gatePair(); };
}
function gatePair() {
  if (!S.isApp && /Android/i.test(navigator.userAgent) && !S.acaNomas && !S.demo) { gateApp(); return; }
  S.gate = 'pair'; S.connected = false; setStatus('wait', null, 'Sin vincular');
  gate(SONAR + '<h1>Vincular el celular</h1><p class="sub" id="pairMsg">Tocá el botón y la TV te muestra un código.</p><button class="bt pri lleno" id="pairAsk">' + ic('b-television-simple') + 'Mostrar el código en la TV</button><div class="cods" id="cods"><span></span><span></span><span></span><span></span><input id="pairCode" maxlength="4" inputmode="numeric" autocomplete="one-time-code" aria-label="Código de 4 números"></div>');
  $('pairAsk').onclick = function () { buzz(); snd('tap'); call('pair_request', { nombre: deviceName() }).catch(function (e) { toast(e.message, 'x'); }); }; var c = $('pairCode'), pinta = function () { qs('#cods span').forEach(function (s, i) { var n = c.value.charAt(i); if (n && !s.textContent) { s.animate && s.animate([{ transform: 'scale(.8)' }, { transform: 'none' }], { duration: 260, easing: 'ease-out' }); buzz('roce'); } s.textContent = n; s.className = n ? 'ya' : i === c.value.length && document.activeElement === c ? 'act' : ''; }); };
  c.addEventListener('focus', pinta); c.addEventListener('blur', pinta); c.addEventListener('input', function () { c.value = c.value.replace(/\D/g, '').slice(0, 4); pinta(); if (c.value.length === 4) call('pair', { code: c.value }).catch(function (e) { toast(e.message, 'x'); snd('error'); buzz('fuerte'); $('cods').classList.remove('mal'); void $('cods').offsetWidth; $('cods').classList.add('mal'); c.value = ''; pinta(); }); });
}

// ---------- encender ----------
function wakeMac() { return pget('mac.' + S.host, '') || (S.info && S.info.mac) || ''; }
function wakeSend(mac) { if (nat('wake')) { try { NATIVE.wake(mac); } catch (e) {} toast('Encendiendo la TV', 'b-power'); snd('ok', 0.45); } else toast('Para encender la TV usá la app de Android', 'b-power'); }
function encender() {
  if (S.connected && !S.demo) { toast('La TV ya está prendida', 'b-check'); return; } var m = wakeMac(); if (m) { wakeSend(m); return; }
  hoja('<h1>Encender la TV</h1><p class="sub">Escribí la dirección MAC de la TV. Está en sus Ajustes, en la parte de Red. Queda guardada.</p><input class="campo" id="macIn" placeholder="AA:BB:CC:DD:EE:FF" autocapitalize="characters" autocomplete="off"><button class="bt pri lleno" style="margin-top:12px" id="macGo">Guardar y encender</button>');
  $('macGo').onclick = function () { var v = $('macIn').value.trim().toUpperCase().replace(/-/g, ':'); if (!/^([0-9A-F]{2}:){5}[0-9A-F]{2}$/.test(v)) { toast('Esa dirección no es válida', 'x'); return; } pset('mac.' + S.host, v); closeSheet(); wakeSend(v); };
}
$('btnPower').addEventListener('click', function () {
  buzz(); if (!S.connected) { encender(); return; }
  hoja('<h1>Energía de la TV</h1><div class="lista" style="margin-top:12px"><button class="ren" id="eR">' + ic('d-moon') + '<div><b>Poner en reposo</b><small>Apaga la pantalla</small></div></button><button class="ren" id="eM">' + ic('d-arrow-clockwise') + '<div><b>Reiniciar o apagar</b><small>Abre el menú de energía en la TV</small></div></button><button class="ren" id="eT">' + ic('d-timer') + '<div><b>Apagado automático</b><small>Elegí en cuánto tiempo</small></div></button></div>', {});
  $('eR').onclick = function () { closeSheet(); buzz('fuerte'); send('power', { accion: 'sleep' }, 'TV en reposo', 'b-moon'); }; $('eM').onclick = function () { closeSheet(); acto('power-menu'); }; $('eT').onclick = function () { closeSheet(); show('tele'); setTimeout(function () { irPagina(0); $('dial').scrollIntoView({ block: 'center', behavior: 'smooth' }); }, 450); };
});
$('status').addEventListener('click', function () { buzz('roce'); if (!S.connected && S.solo) { S.solo = false; if (S.host) { S.retry = 0; connect(); } else gateFind(); } else if (!S.connected) { S.retry = 0; if (S.host) connect(); else gateFind(); } else { show('tele'); setTimeout(function () { irPagina(1); }, 60); } });
