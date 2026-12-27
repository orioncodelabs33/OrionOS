// ---------- Orion IA ----------
var IA = { modo: 'orden', orbe: null, cb: {}, n: 0, oye: false, pide: false, est: 'reposo', hist: { orden: pjson('ordenes', []), charla: pjson('charla', []) }, hablar: false, rap: false, nv: -1 };
var IDEAS = {
  orden: ['Abrí YouTube y poné De Música Ligera', 'Andá al minuto 1:40', 'Dibujá una ciudad futurista de noche', 'Omití el anuncio', 'Apagá la tele en 30 minutos', '¿Qué hay en pantalla?', 'Escribí OPERADOR 33 en cromo', 'Poné el volumen en 20', 'Creá una rutina para la noche', 'Cambiá el fondo por una galaxia', 'Viaje espacial', 'Poné algo tranquilo para dormir'],
  charla: ['¿Qué película de ciencia ficción me recomendás?', 'Explicame qué es un agujero negro', 'Ideas para una cena rápida', '¿Cómo aprendo inglés más rápido?', 'Contame algo curioso del espacio', 'Ayudame a organizar el día', '¿Qué puedo cocinar con huevo y arroz?', 'Recomendame una serie corta']
};
function pide(f, args) { return new Promise(function (res, rej) { var id = ++IA.n; IA.cb[id] = { res: res, rej: rej }; setTimeout(function () { if (!IA.cb[id]) return; delete IA.cb[id]; rej(new Error('Tardé demasiado en contestar. Probá de nuevo.')); }, 100000); NATIVE[f].apply(NATIVE, [id].concat(args)); }); } // pedido lento al lado nativo; responde por orionIa(id, json)
window.orionIa = function (id, ok, d) { var c = IA.cb[id]; if (!c) return; delete IA.cb[id]; if (ok) c.res(d); else c.rej(new Error(String(d))); };
function orbEst(e) {
  IA.est = e; if (IA.orbe) IA.orbe.estado(e); if (MN.mini) MN.mini.estado(e);
  var t = { reposo: IA.modo === 'orden' && !S.connected ? 'La TV no está conectada' : '', escuchando: 'Te escucho', pensando: 'Pensando', hablando: 'Hablando' }[e] || ''; $('orbEst').textContent = t; $('orbEst').style.opacity = t ? 1 : 0;
}
function iaVer(on, de) {
  if (on) {
    if (!IA.orbe) IA.orbe = nuevaOrbe($('orbe'), { dpr: 2.25, calidad: 1 }); else IA.orbe.seguir(); var o = $('orbe').parentNode; if (de && o.animate && !calma()) o.animate([{ transform: 'translateY(46vh) scale(.14)', opacity: 0 }, { opacity: 1, offset: .3 }, { transform: 'none', opacity: 1 }], { duration: 760, easing: getComputedStyle(RAIZ).getPropertyValue('--sua') || 'ease-out' }); // Orion sube desde el horizonte
    if (!S.connected && nat('charla') && IA.modo === 'orden' && !S.everConnected) IA.modo = 'charla'; iaModo(IA.modo, true); pintaTemp(); if (S.connected) call('ia.estado').then(function (o) { S.iaTv = o; pintaTemp(); }).catch(function () {});
  } else { if (IA.orbe) IA.orbe.parar(); if (IA.oye && !IA.rap) dejar(true); }
}
function mezcla(l, n) { l = l.slice(); for (var i = l.length - 1; i > 0; i--) { var j = Math.random() * (i + 1) | 0, x = l[i]; l[i] = l[j]; l[j] = x; } return l.slice(0, n); }
function iaModo(m, quieto) {
  IA.modo = m; pset('iaModo', m); segPone($('iaSeg'), m === 'orden' ? 0 : 1); $('iaTxt').placeholder = m === 'orden' ? 'Pedile algo a la TV' : 'Preguntale lo que quieras'; $('hoT').textContent = m === 'orden' ? 'A la orden, señor' : 'Charlemos'; $('hoS').textContent = m === 'orden' ? 'Lo que pidas acá pasa en la TV.' : 'Preguntas y dudas. No toca la TV.';
  var l = mezcla(IDEAS[m], 4), md0 = S.state.media || {}; if (m === 'orden' && md0.titulo) l[0] = md0.play ? 'Pausá lo que está sonando' : 'Seguí reproduciendo'; $('frases').innerHTML = l.map(function (s) { return '<button>' + esc(s) + '</button>'; }).join(''); qs('button', $('frases')).forEach(function (b) { b.onclick = function () { mandar(b.textContent, false); }; }); pintar(); orbEst(IA.est === 'escuchando' ? 'escuchando' : 'reposo');
}
qs('#iaSeg button').forEach(function (b) { b.addEventListener('click', function () { if (IA.modo === b.getAttribute('data-ia')) return; buzz('roce'); snd('tap'); iaModo(b.getAttribute('data-ia')); }); });
function guardaCharla() { pset('charla', JSON.stringify(IA.hist.charla.slice(-40).filter(function (m) { return !m.esp; }))); pset('ordenes', JSON.stringify(IA.hist.orden.slice(-30).filter(function (m) { return !m.esp; }).map(function (m) { return Object.assign({}, m, { conf: false }); }))); }
function nuevaCharla() { buzz(); IA.hist[IA.modo] = []; guardaCharla(); callar(); iaModo(IA.modo); }
$('iaTemp').addEventListener('click', function () { claves(); }); $('iaMano').addEventListener('click', function () { buzz(); manoHoja(); });
$('iaMas').addEventListener('click', function () {
  buzz('roce'); hoja('<h1>Orión</h1><div class="lista" style="margin-top:12px"><button class="ren" id="mN">' + ic('d-note-pencil') + '<div><b>Empezar de nuevo</b><small>Borra esta conversación</small></div></button>' + (nat('manoEstado') ? '<button class="ren" id="mF">' + ic('d-picture-in-picture') + '<div><b>Orión a mano</b><small>Hablale desde cualquier app o juego</small></div></button>' : '') + '<button class="ren" id="mE">' + ic('d-planet') + '<div><b>Forma de la esfera</b><small>' + FORMAS[pget('forma', 'orion')] + '</small></div></button><button class="ren" id="mC">' + ic('d-key') + '<div><b>Llaves de Orión</b><small>Hasta tres, y cuánto les queda por hoy</small></div></button></div>');
  $('mN').onclick = function () { closeSheet(); nuevaCharla(); }; if ($('mF')) $('mF').onclick = function () { manoHoja(); }; $('mE').onclick = function () { personal('esfera'); }; $('mC').onclick = function () { claves(); };
});
function md(t) {
  var pre = []; t = esc(t).replace(/```\w*\n?([\s\S]*?)```/g, function (_, c) { pre.push(c); return '\u0001' + (pre.length - 1) + '\u0001'; });
  t = t.replace(/`([^`\n]+)`/g, '<code>$1</code>').replace(/\*\*([^*\n]+)\*\*/g, '<b>$1</b>').replace(/(^|[\s(])\*([^*\n]+)\*(?=[\s).,;:!?]|$)/g, '$1<i>$2</i>').replace(/^#{1,4}\s*(.+)$/gm, '<b>$1</b>'); var out = '', li = false;
  t.split('\n').forEach(function (l) { var m = l.match(/^\s*(?:[-*•]|\d+[.)])\s+(.*)/); if (m) { if (!li) { out += '<ul>'; li = true; } out += '<li>' + m[1] + '</li>'; } else { if (li) { out += '</ul>'; li = false; } if (l.trim()) out += '<p>' + l + '</p>'; } }); if (li) out += '</ul>'; return out.replace(/\u0001(\d+)\u0001/g, function (_, i) { return '<pre>' + pre[+i] + '</pre>'; });
}
/** la respuesta nueva se enciende palabra por palabra */
function revela(el) { if (calma()) return; var w = document.createTreeWalker(el, NodeFilter.SHOW_TEXT), l = [], n, i = 0; while ((n = w.nextNode())) if (n.nodeValue.trim() && !n.parentNode.closest('pre,code')) l.push(n); l.forEach(function (n) { var f = document.createDocumentFragment(); n.nodeValue.split(/(\s+)/).forEach(function (p) { if (!p) return; if (/^\s+$/.test(p)) { f.appendChild(document.createTextNode(p)); return; } var s = document.createElement('span'); s.className = 'w'; s.style.animationDelay = Math.min(1500, i++ * 24) + 'ms'; s.textContent = p; f.appendChild(s); }); n.parentNode.replaceChild(f, n); }); }
var VIA = { local: 'Al instante', groq: '', gemini: '' };
function pintar(nuevo) {
  var h = IA.hist[IA.modo], u = h.length - 1; $('vIa').classList.toggle('conv', h.length > 0); if (IA.orbe && h.length) IA.orbe.vivo();
  $('msgs').innerHTML = h.map(function (m, i) {
    if (m.yo) return '<div class="m yo' + (nuevo && i >= u - 1 ? ' nv' : '') + '">' + esc(m.t) + '</div>'; if (m.esp) return '<div class="m el"><span class="cinto"><i></i><i></i><i></i></span></div>'; var pie = '';
    if (i === u) pie = '<div class="pie">' + (nat('hablar') && !m.mal ? '<button data-lee="' + i + '" aria-label="Escuchar">' + ic('b-speaker-high') + '</button>' : '') + (!m.mal ? '<button data-cop="' + i + '" aria-label="Copiar">' + ic('b-copy') + '</button>' : '') + '<button data-rep="' + i + '" aria-label="Repetir">' + ic('b-arrow-clockwise') + '</button>' + (m.clave ? '<button data-clave="1">Cargar una llave</button>' : '') + (VIA[m.via] ? '<span>' + VIA[m.via] + '</span>' : '') + '</div>';
    return '<div class="m el' + (m.mal ? ' mal' : '') + '" data-m="' + i + '">' + md(m.t || '') + '</div>' + (m.conf ? '<div class="sino"><button class="bt pri chi" data-si="1">Sí, hacelo</button><button class="bt chi" data-si="0">No</button></div>' : pie);
  }).join('');
  if (nuevo && u >= 0 && !h[u].yo && !h[u].esp) { var e = $('msgs').querySelector('[data-m="' + u + '"]'); if (e) revela(e); }
  qs('[data-lee]').forEach(function (b) { b.onclick = function () { buzz(); if (IA.hablar) callar(); else decir(h[+b.getAttribute('data-lee')].t); }; }); qs('[data-cop]').forEach(function (b) { b.onclick = function () { buzz(); copiar(h[+b.getAttribute('data-cop')].t); }; }); qs('[data-rep]').forEach(function (b) { b.onclick = function () { for (var k = +b.getAttribute('data-rep'); k >= 0; k--) if (h[k].yo) { mandar(h[k].t, false); return; } }; });
  qs('[data-si]').forEach(function (b) { b.onclick = function () { h.forEach(function (m) { m.conf = false; }); mandar(b.getAttribute('data-si') === '1' ? 'sí' : 'no', false); }; }); qs('[data-clave]').forEach(function (b) { b.onclick = claves; }); var g = $('msgs'); g.scrollTop = 1e6;
}
function copiar(t) { try { if (nat('copiar')) NATIVE.copiar(t); else navigator.clipboard.writeText(t); toast('Copiado', 'b-copy'); } catch (e) { toast('No se pudo copiar', 'x'); } }
function anotaOrden(t, r) { var h = IA.hist.orden; h.forEach(function (m) { m.conf = false; }); h.push({ yo: 1, t: t }); h.push({ t: r.texto || 'Listo.', via: r.prov, mal: r.ok === false }); guardaCharla(); if (S.view === 'orion' && IA.modo === 'orden') pintar(true); }
function mandar(t, porVoz) {
  t = String(t || '').trim(); var m = IA.modo, h = IA.hist[m]; if (!t || m === 'charla' && IA.pide) return; buzz('toque'); callar(); h.forEach(function (x) { x.conf = false; }); var yo = { yo: 1, t: t }, el = { esp: 1 }; h.push(yo); h.push(el); $('iaTxt').value = ''; alto(); IA.pide = (IA.pide || 0) + 1; pintar(true); orbEst('pensando'); var p;
  if (m === 'orden') p = conTv(5000).then(function () { return call('ia.orden', { texto: t }, 110000); }).then(function (r) { return { t: r.texto || (r.cortada ? 'Seguí con lo que me pediste después.' : 'Listo.'), via: r.prov, conf: r.confirma, mal: r.ok === false }; });
  else { var ms = h.filter(function (x) { return x.t && !x.mal; }).slice(-14).map(function (x) { return { rol: x.yo ? 'user' : 'assistant', texto: x.t }; }); p = (nat('charla') && NATIVE.iaLista() ? pide('charla', [JSON.stringify(ms)]) : S.connected ? call('ia.charla', { msgs: ms }, 75000) : Promise.reject(new Error('Falta cargar una llave de Orión IA.'))).then(function (r) { return r && r.texto ? { t: r.texto, via: r.prov } : { t: 'No me llegó la respuesta. Probá de nuevo.', mal: 1 }; }); }
  p.catch(function (e) { return { t: e.message, mal: 1, clave: /clave|llave/i.test(e.message) }; }).then(function (r) {
    IA.pide = Math.max(0, IA.pide - 1); var k = h.indexOf(el), ult = k === h.length - 1; if (k >= 0) h[k] = r; else return; guardaCharla(); if (IA.modo === m) pintar(ult); if (r.mal) { snd('error', 0.4); buzz('fuerte'); } else { snd('ok', 0.3); buzz('doble'); } if (S.connected) call('ia.estado').then(function (o) { S.iaTv = o; pintaTemp(); }).catch(function () {}); else pintaTemp(); if (IA.pide) return;
    if (m === 'charla' && porVoz && !r.mal) decir(r.t); else orbEst(m === 'orden' && !r.mal ? 'hablando' : 'reposo'); if (m === 'orden') setTimeout(function () { if (IA.est === 'hablando' && !IA.hablar) orbEst('reposo'); }, 2600);
  });
}
function decir(t) { t = String(t || ''); if (!t || !nat('hablar')) return; IA.hablar = true; orbEst('hablando'); NATIVE.hablar(t.replace(/```[\s\S]*?```/g, ' código ').replace(/[*_#`]/g, '')); }
function callar() { IA.hablar = false; if (nat('callar')) NATIVE.callar(); if (IA.est === 'hablando') orbEst('reposo'); }
window.orionHablo = function () { IA.hablar = false; if (IA.est === 'hablando') orbEst('reposo'); };

// ---------- microfono: graba, corta solo y lo entiende Orion IA ----------
var ON1 = onda($('onda')), ON2 = null, islaOrb = window.islaOrb = { o: null, cv: null };
function botonMic() { var hay = $('iaTxt').value.trim().length > 0 && !IA.oye, n = hay || IA.oye ? 'b-arrow-up' : 'f-microphone', b = $('iaMic'); if (b.getAttribute('data-n') !== n) { b.setAttribute('data-n', n); b.innerHTML = ic(n); b.classList.remove('pop'); void b.offsetWidth; b.classList.add('pop'); b.setAttribute('aria-label', hay || IA.oye ? 'Enviar' : 'Hablar'); } $('compo').classList.toggle('oye', IA.oye && !IA.rap); }
function alto() { var x = $('iaTxt'); x.style.height = '58px'; x.style.height = Math.max(58, Math.min(138, x.scrollHeight)) + 'px'; botonMic(); }
$('iaTxt').addEventListener('input', alto); $('iaTxt').addEventListener('keydown', function (e) { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); mandar($('iaTxt').value, false); } });
$('iaMic').addEventListener('click', function () { if (IA.oye) { dejar(); return; } if ($('iaTxt').value.trim()) { mandar($('iaTxt').value, false); return; } if (IA.pide && IA.modo === 'charla') return; if (!nat('escuchar')) { toast('El micrófono funciona en la app de Android', 'b-microphone', 'Acá podés usar el del teclado'); $('iaTxt').focus(); return; } callar(); buzz('fuerte'); IA.rap = false; NATIVE.escuchar(); });
$('iaNo').addEventListener('click', function () { buzz(); dejar(true); });
function dejar(cancela) { if (cancela && nat('cancelarEscucha')) { IA.oye = false; NATIVE.cancelarEscucha(); avisaTv(false); orbEst('reposo'); finOnda(); if (IA.rap) { IA.rap = false; islaFuera(); } botonMic(); } else if (nat('dejarEscuchar')) NATIVE.dejarEscuchar(); } // tocar de nuevo manda lo que ya dijiste
function finOnda() { ON1.para(); if (ON2) ON2.para(); if (IA.orbe) IA.orbe.nivel(-1); if (MN.mini) MN.mini.nivel(-1); }
function avisaTv(on) { if ((IA.rap || IA.modo === 'orden') && S.connected) call('ia.escucha', { on: on }).catch(function () {}); }
/** mantener a Orion en el menu, o las dos teclas de volumen: se le habla desde cualquier seccion */
function vozRapida() { if (IA.oye || IA.pide && IA.modo === 'charla' && S.view === 'orion') return; if (!nat('escuchar')) { toast('El micrófono funciona en la app de Android', 'b-microphone'); return; } if (S.view === 'orion') { callar(); IA.rap = false; NATIVE.escuchar(); return; } callar(); IA.rap = true; NATIVE.escuchar(); }
window.orionVozRapida = vozRapida;
function islaVoz(t, sub, onda1) {
  if (!ISL.voz || !$('isV')) { isla('<span id="isO"></span><div class="tx" id="isV"></div><canvas class="on2" id="isW"></canvas><button class="eq" id="isX" aria-label="Cancelar">' + ic('b-x') + '</button>', '', 0); ISL.voz = true; $('isla').firstElementChild.className = 'cu voz'; if (!islaOrb.cv) { islaOrb.cv = document.createElement('canvas'); } $('isO').replaceWith(islaOrb.cv); if (!islaOrb.o) islaOrb.o = nuevaOrbe(islaOrb.cv, { dpr: 2.5, calidad: .10, esc: 3.0, tam: 1.12 }); else islaOrb.o.seguir(); ON2 = onda($('isW')); $('isX').onclick = function (e) { e.stopPropagation(); buzz(); if (IA.oye) dejar(true); else { IA.rap = false; islaFuera(); } }; }
  $('isV').innerHTML = esc(t) + (sub ? '<small>' + esc(sub) + '</small>' : ''); $('isW').style.display = onda1 ? '' : 'none'; if (onda1) ON2.va(); else ON2.para();
}
window.orionVoz = function (tipo, v) {
  var r = IA.rap;
  if (tipo === 'empieza') { IA.oye = true; snd('tap'); orbEst('escuchando'); if (r) { islaVoz('Te escucho', '', true); islaOrb.o && islaOrb.o.estado('escuchando'); } else ON1.va(); botonMic(); avisaTv(true); }
  else if (tipo === 'nivel') { v = lim(v, 0, 1); if (r) { if (ON2) ON2.nivel(v); if (islaOrb.o) islaOrb.o.nivel(v); } else ON1.nivel(v); if (IA.orbe) IA.orbe.nivel(v); if (MN.mini) MN.mini.nivel(v); var n = Date.now(); if ((r || IA.modo === 'orden') && S.connected && S.ws && !S.demo && n - (IA.nvT || 0) > 90) { IA.nvT = n; try { S.ws.send(JSON.stringify({ t: 'ia.nivel', v: v })); } catch (e) {} } }
  else if (tipo === 'entendiendo') { IA.oye = false; finOnda(); botonMic(); orbEst('pensando'); if (r) { islaVoz('Entendiendo'); if (islaOrb.o) { islaOrb.o.nivel(-1); islaOrb.o.estado('pensando'); } } }
  else if (tipo === 'parcial') { if (r) islaVoz(v, '', true); else { $('iaTxt').value = v; alto(); } }
  else if (tipo === 'final') {
    IA.oye = false; finOnda(); botonMic(); if (!v) { avisaTv(false); orbEst('reposo'); if (r) { IA.rap = false; islaFuera(); } return; } if (!r) { mandar(v, true); return; }
    IA.rap = false; islaVoz(v, 'Haciéndolo'); if (islaOrb.o) { islaOrb.o.nivel(-1); islaOrb.o.estado('pensando'); } IA.pide = (IA.pide || 0) + 1; var mia = IA.vez = (IA.vez || 0) + 1;
    conTv(5000).then(function () { return call('ia.orden', { texto: v }, 110000); }).then(function (x) { if (x.cortada || mia !== IA.vez) return; anotaOrden(v, x); if (x.confirma) { preguntaIsla(x.texto); return; } if (islaOrb.o) islaOrb.o.estado('hablando'); islaVoz(x.texto || 'Listo', x.ok === false ? '' : v); snd(x.ok === false ? 'error' : 'ok', 0.4); buzz(x.ok === false ? 'fuerte' : 'doble'); ISL.t = setTimeout(islaFuera, lim(2200 + (x.texto || '').length * 30, 2600, 6000)); }).catch(function (e) { toast(e.message, 'x'); snd('error', 0.4); }).then(function () { IA.pide = Math.max(0, IA.pide - 1); if (!IA.pide) orbEst('reposo'); });
  }
  else if (tipo === 'corta') { if (!IA.oye) return; IA.oye = false; finOnda(); avisaTv(false); orbEst('reposo'); botonMic(); if (IA.rap) { IA.rap = false; islaFuera(); } } // la app quedo atras: deja de escuchar sin quedarse trabada
  else if (tipo === 'mudo') { orbEst('reposo'); if (!IA.mudo) { IA.mudo = true; toast('Por hoy no me queda voz: te lo dejo escrito', 'b-speaker-slash'); } }
  else if (tipo === 'error') { IA.oye = false; IA.rap = false; finOnda(); avisaTv(false); orbEst('reposo'); botonMic(); toast(v, 'b-microphone'); }
};

// ---------- llaves y temperatura ----------
/* hasta tres llaves de cualquier servicio, en orden. Una tele con la version anterior solo conoce dos */
function llaves(b) { if (!b) return []; if (b.llaves) return b.llaves; return ['groq', 'gemini'].filter(function (p) { return b[p] && b[p].tiene; }).sort(function (x) { return x === b.principal ? -1 : 1; }).map(function (p) { return Object.assign({ prov: p, marca: p === 'groq' ? 'Groq' : 'Google AI Studio' }, b[p]); }); }
function provs(a, b) { var l = []; llaves(a).concat(llaves(b)).forEach(function (x) { if (l.indexOf(x.prov) < 0) l.push(x.prov); }); return l; }
var NIV = ['óptima', 'estable', 'caliente', 'crítica', 'al límite'];
function deTemp(q, d, o) { var c = d > 0 ? Math.max(0, Math.min(1, 1 - q / d)) : 0; return Object.assign({}, o, { quedan: Math.round(q), de: Math.round(d), pct: Math.round(c * 100), grados: Math.round(18 + 77 * c), nivel: NIV[c < 0.25 ? 0 : c < 0.55 ? 1 : c < 0.8 ? 2 : c < 0.97 ? 3 : 4] }); }
/* la TV y el celular gastan de la misma cuenta. El primer nodo ya informa lo que queda de verdad: vale la medida mas baja. El segundo no lo informa: se suma lo que gasto cada equipo */
function juntaTemp(p, a, b) { if (!a || !a.de) return b; if (!b || !b.de) return a; if (p === 'groq') return a.quedan <= b.quedan ? a : b; var d = Math.max(a.de, b.de), r = deTemp(Math.max(0, d - (a.de - a.quedan) - (b.de - b.quedan)), d, b); if (a.voz_de && b.voz_de) r.voz_quedan = Math.max(0, b.voz_de - (a.voz_de - a.voz_quedan) - (b.voz_de - b.voz_quedan)); return r; }
function tempNodo(p, cel, tv) { var a = cel && cel[p] || {}, b = tv && tv[p] || {}; if (a.tiene && b.tiene && a.huella && a.huella === b.huella) return juntaTemp(p, a.temp, b.temp); return b.tiene ? b.temp : a.tiene ? a.temp : null; }
function tempTotal(cel, tv) { var q = 0, d = 0, n = 0; provs(cel, tv).forEach(function (p) { var t = tempNodo(p, cel, tv); if (p !== 'elevenlabs' && t && t.de) { q += t.quedan; d += t.de; n++; } }); return n ? deTemp(q, d, {}) : null; }
function tCol(p) { return p < 25 ? '#38bdf8' : p < 55 ? '#22d3aa' : p < 80 ? '#facc15' : p < 97 ? '#fb923c' : '#ef4444'; }
function tTxt(t) { var s = (t.pausa > 0 ? 'Descansa ' + t.pausa + ' s. Quedan unas ' : 'Quedan unas ') + t.quedan + ' de ' + t.de + ' consultas'; if (t.voz_de) s += ', y ' + t.voz_quedan + ' de ' + t.voz_de + ' con voz'; if (t.enfria > 0 && t.pct > 60) s += '. Se enfría en ' + (t.enfria >= 90 ? Math.round(t.enfria / 60) + ' h' : Math.max(1, t.enfria) + ' min'); return s; }
function termo(t) { if (!t || t.nivel === 'sin clave') return ''; var p = Math.max(4, t.pct || 0); return '<div class="termo"><div class="l"><span>Temperatura</span><b style="color:' + tCol(t.pct) + '">' + t.grados + '° ' + esc(t.nivel) + '</b></div><div class="barra"><i style="width:' + p + '%"></i><u style="left:' + p + '%;background:' + tCol(t.pct) + '"></u></div><small>' + esc(tTxt(t)) + '</small></div>'; }
function pintaTemp() { var c = nat('iaEstado') ? JSON.parse(NATIVE.iaEstado()) : null, v = S.connected && S.iaTv ? S.iaTv.claves : null, t = tempTotal(c, v), e = $('iaTemp'); if (!t) { e.classList.add('oculto'); return; } e.classList.remove('oculto'); e.innerHTML = ic('f-thermometer-simple', 'style="color:' + tCol(t.pct) + '"') + '<span class="num">' + t.grados + '°</span>'; }
var avisoK = {};
function claves(volver) { buzz(); if (!nat('iaEstado') && !S.connected) { toast('Conectate a la TV primero', 'b-key'); return; } claves.v = typeof volver === 'function' ? volver : null; if (S.connected) call('ia.estado').then(function (o) { S.iaTv = o; hojaClaves(); }).catch(function () { hojaClaves(); }); else hojaClaves(); }
var dudosa = '', opciones = null, SITIOS = [['Google AI Studio', 'Gratis. Piensa, escucha, ve y habla', 'https://aistudio.google.com/apikey'], ['Groq', 'Gratis. La que más rápido responde', 'https://console.groq.com/keys'], ['ElevenLabs', 'Para que siempre hable con su voz propia', 'https://elevenlabs.io/app/settings/api-keys']];
function hojaClaves() {
  var cel = nat('iaEstado') ? JSON.parse(NATIVE.iaEstado()) : null, tv = S.connected && S.iaTv ? S.iaTv.claves : null, b = cel || tv || {}, l = llaves(b), max = b.max || 2, carga = cel && l.length < max;
  hoja('<h1>Llaves de Orión</h1><p class="sub" style="margin-bottom:0">' + (cel ? 'Pegá cualquier llave de inteligencia artificial y Orión reconoce de quién es. Entran hasta ' + (max === 3 ? 'tres' : 'dos') + '. Se guardan en este celular y se copian solas, cifradas, a tu TV.' : 'Desde el navegador podés ver y probar. Para cargarlas usá la app o la TV.') + '</p>' +
    (carga && !opciones ? '<div class="nodo"><input class="campo" type="password" id="kNueva" placeholder="Pegar una llave" autocomplete="off" autocapitalize="off" spellcheck="false" style="margin-top:0"><div class="cata" style="margin-top:12px">' + (nat('pega') ? '<button class="bt pri chi" id="kPega">Pegar</button><button class="bt chi" id="kCarga">Cargar</button>' : '<button class="bt pri chi" id="kCarga">Cargar</button>') + '</div>' + (avisoK.nueva ? '<div class="av">' + esc(avisoK.nueva) + '</div>' : '') + '</div>' : '') +
    (opciones ? '<div class="nodo"><div class="t">¿De qué servicio es?</div><small>' + esc(avisoK.nueva || '') + '</small><div class="cata" style="margin-top:12px;flex-wrap:wrap">' + opciones.map(function (o) { return '<button class="bt chi" data-ks="' + o.id + '">' + esc(o.nombre) + '</button>'; }).join('') + '<button class="bt chi" id="kNada">Cancelar</button></div></div>' : '') +
    l.map(function (o, i) { var p = o.prov, t = tv && (tv[p] || {}), e = o.estado, est = e === 'ok' ? ['Activa', 'var(--ok)'] : e === 'clave' ? ['Rechazada', 'var(--mal)'] : e === 'cupo' ? ['Enfriándose', 'var(--av)'] : ['Sin probar', 'var(--t2)'];
      return '<div class="nodo"><div class="t">' + esc(o.marca) + (!i && l.length > 1 ? '<span class="eti">Primera</span>' : '') + '<em style="color:' + est[1] + '">' + est[0] + '</em></div><small>' + (o.hace ? esc(o.hace.charAt(0).toUpperCase() + o.hace.slice(1)) + '. ' : '') + esc(o.clave || '') + (tv && cel ? (t.huella === o.huella ? ', igual en la TV' : ', copiándose a la TV') : '') + '</small>' + termo(tempNodo(p, cel, tv)) + (avisoK[p] ? '<div class="av">' + esc(avisoK[p]) + '</div>' : '') + '<div class="cata" style="margin-top:12px"><button class="bt chi" data-kp="' + p + '">Probar</button>' + (i ? '<button class="bt chi" data-kh="' + p + '">Poner primera</button>' : '') + (cel ? '<button class="bt chi" data-kq="' + p + '">Quitar</button>' : '') + '</div></div>'; }).join('') +
    (carga ? '<p class="sub" style="margin-top:18px">' + (l.length ? 'Para sumar otra' : '¿No tenés ninguna? Se consiguen acá') + '</p><div class="lista">' + SITIOS.filter(function (x) { return !l.some(function (o) { return o.marca === x[0]; }); }).map(function (x) { return '<a class="ren" href="' + x[2] + '" target="_blank" rel="noopener">' + ic('d-key') + '<div><b>' + x[0] + '</b><small>' + x[1] + '</small></div></a>'; }).join('') + '</div><p class="sub" style="margin-top:10px">También sirven OpenAI, Claude, OpenRouter, Mistral, DeepSeek, Grok, Cerebras y más.</p>' : cel ? '<p class="sub" style="margin-top:14px">Ya están los ' + l.length + ' lugares. Para cargar otra, quitá una.</p>' : ''), { volver: claves.v });
  var de = function (a, f) { qs('[' + a + ']', $('hojaC')).forEach(function (x) { x.onclick = function () { buzz(); f(x.getAttribute(a), x); }; }); };
  var carga2 = function (k, prov) { var d = JSON.parse(NATIVE.iaAgregar(k, prov || '', -1)); if (d.elegir) { dudosa = k; opciones = d.elegir; avisoK.nueva = d.msg; hojaClaves(); return; } opciones = null; dudosa = ''; if (!d.ok) { avisoK.nueva = d.msg || 'No pude cargarla'; hojaClaves(); return; } var p = d.prov; avisoK.nueva = ''; avisoK[p] = 'Probando'; hojaClaves(); pide('iaProbar', [p]).then(function (r) { avisoK[p] = r.msg; return subir(p); }).catch(function (e) { avisoK[p] = e.message; }).then(function () { hojaClaves(); pintaTemp(); }); };
  /* un solo toque: toma lo que se copio en el sitio y lo carga. Se lee nada mas que al tocar el boton */
  if ($('kPega')) $('kPega').onclick = function () { buzz(); var k = (NATIVE.pega() || '').trim(); if (!k) { toast('Todavía no copiaste nada', 'b-key'); return; } if (k.length < 16 || /\s/.test(k)) { toast('Lo que copiaste no es una llave. Copiala de nuevo', 'b-key'); return; } carga2(k, ''); };
  if ($('kCarga')) $('kCarga').onclick = function () { buzz(); var k = $('kNueva').value.trim(); if (k.length < 16) { toast('Pegá la llave completa', 'b-key'); return; } $('kNueva').value = ''; carga2(k, ''); }; if ($('kNada')) $('kNada').onclick = function () { opciones = null; dudosa = ''; avisoK.nueva = ''; hojaClaves(); };
  de('data-ks', function (p) { carga2(dudosa, p); });
  de('data-kp', function (p) { avisoK[p] = 'Probando'; hojaClaves(); (cel ? pide('iaProbar', [p]) : call('ia.probar', { prov: p })).then(function (d) { avisoK[p] = d.msg; if (d.estado) S.iaTv = d.estado; }).catch(function (e) { avisoK[p] = e.message; }).then(hojaClaves); });
  de('data-kh', function (p) { if (cel) NATIVE.iaPrincipal(p); var f = function () { claves(claves.v); }; if (S.connected) call('ia.principal', { prov: p }).then(f, f); else f(); });
  de('data-kq', function (p) { NATIVE.iaClave(p, ''); avisoK = {}; var f = function () { toast('Llave borrada' + (S.connected ? ' del celular y de la TV' : ' de este celular'), 'b-key'); claves(claves.v); }; if (S.connected) subir(p).then(f, f); else f(); });
}
function subir(p) { if (!S.connected || !S.token) return Promise.resolve(); var o = JSON.parse(NATIVE.iaEstado())[p] || {}; return call('ia.clave', { prov: p, ts: o.ts || 0, cifrada: NATIVE.iaCerrar(S.token, p) }, 40000).then(function (d) { S.iaTv = d.estado; }); }
// las claves son una sola para todos: al conectar, el equipo que tenga la mas nueva (o el borrado mas nuevo) se la pasa al otro
function sincroniza() {
  if (!nat('iaFecha') || !S.connected || !S.token) return Promise.resolve();
  return call('ia.estado').then(function (o) {
    S.iaTv = o; if (nat('iaPista')) NATIVE.iaPista(o.pista || '', o.voz || ''); var c = JSON.parse(NATIVE.iaEstado()), t = o.claves, sube = [], baja = [];
    var mira = provs(c, t); ['groq', 'gemini'].forEach(function (p) { if (mira.indexOf(p) < 0) mira.push(p); }); if (!t.max) mira = mira.filter(function (p) { return p === 'groq' || p === 'gemini'; }); /* una tele sin actualizar no conoce las demas: no se tocan */ var q = mira.map(function (p) { var a = c[p] || {}, b = t[p] || {}, ta = a.ts || 0, tb = b.ts || 0, cel = !b.tiene && !tb ? true : !a.tiene && !ta ? false : ta >= tb; return { p: p, a: a, b: b, cel: cel, hay: cel ? a.tiene : b.tiene, ts: Math.max(ta, tb) }; });
    var viven = q.filter(function (x) { return x.hay; }).sort(function (x, y) { return y.ts - x.ts; }).slice(0, t.max || 9); // si entre los dos hay mas de las que entran, quedan las ultimas cargadas
    q.forEach(function (x) { if (viven.indexOf(x) < 0) { if (x.a.tiene) { NATIVE.iaClave(x.p, ''); } if (x.b.tiene) sube.push(x.p); } else if ((x.a.huella || '') !== (x.b.huella || '')) (x.cel ? sube : baja).push(x.p); });
    var x = Promise.resolve(); sube.forEach(function (p) { x = x.then(function () { return subir(p); }); }); if (baja.length) x = x.then(function () { return call('ia.copiar'); }).then(function (j) { NATIVE.iaAbrir(S.token, JSON.stringify(j), baja.join(',')); });
    return x.then(function () { if (sube.length || baja.length) { toast('Orión IA sincronizado', 'b-key'); if (S.view === 'orion') pintar(); } });
  }).catch(function () {});
}
