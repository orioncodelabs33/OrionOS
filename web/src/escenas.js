/* Orión trabajando en la tele: mira la pantalla y elige, muestra quién usa el Wi-Fi, rediseña todo o cambia de entrada. Lo usan la portada y la página de Orión. */
/** lo que se le pide, lo que contesta (cada parte con su segundo) y cuándo lo dice */
var PEDIDOS = {
  ver: { q: 'Poné la del planeta con anillos', v: 'w_ver', de: 2050, t: [[0, 'La encontré en la pantalla.'], [1.58, 'Ahí va.']] },
  red: { q: '¿Quién está usando mi Wi-Fi?', v: 'w_red', de: 700, t: [[0, 'Estos son los equipos conectados.'], [2.1, 'Al que no conozco, se lo marco.']] },
  estilo: { q: 'Diseñá mi tele estilo neón', v: 'w_estilo', de: 1700, t: [[0, 'Le rediseñé la tele.']] },
  hdmi: { q: 'Pasá a HDMI 2', v: 'hdmi2', de: 250, t: [[0, 'Cambiando a HDMI dos.']] }
};
var SALUDO1 = { v: 'w_hola', t: [[0, 'Buenas. Soy Orión:'], [1.7, 'la inteligencia artificial'], [3.1, 'que maneja su tele.'], [4.36, 'Hablo, pienso, y hago.'], [6.5, 'Mire.']] }, CIERRE = { v: 'w_fin', t: [[0, 'El futuro de la televisión ya habla.'], [2.6, 'Dígame qué quiere.']] };

/** la voz de Orión: trae la frase, la dice y cuenta cuánto suena, para que la esfera se mueva con ella */
var Habla = (function () {
  var A = null, an = null, da = null, bu = {}, src = null, raf = 0, vez = 0, corte = null;
  function para() { vez++; cancelAnimationFrame(raf); if (src) { try { src.onended = null; src.stop(); } catch (e) {} src = null; } var c = corte; corte = null; if (c) c(); }
  var YO = { pause: para }; // siempre el mismo: si fuera uno nuevo cada vez, el pedido anterior cortaría a este
  function trae(n) { if (bu[n]) return Promise.resolve(bu[n]); return fetch(BASE + 'v/o_' + n + '.mp3').then(function (r) { if (!r.ok) throw 0; return r.arrayBuffer(); }).then(function (b) { return new Promise(function (s, m) { A.decodeAudioData(b, s, m); }); }).then(function (b) { bu[n] = b; return b; }); }
  return {
    /** hay que llamarla adentro de un toque: recién ahí el navegador deja sonar */
    prende: function () { if (!A) { var C = window.AudioContext || window.webkitAudioContext; if (!C) return false; A = new C(); an = A.createAnalyser(); an.fftSize = 512; da = new Uint8Array(512); an.connect(A.destination); } if (A.state === 'suspended') A.resume(); Sonidos.solo(YO); return true; },
    trae: function (n) { return A ? trae(n) : Promise.reject(); }, para: para,
    /** oye(nivel) mientras suena; alCortar, si otro sonido la interrumpe. Promete true si llegó al final */
    di: function (n, oye, alCortar) {
      para(); var mio = vez; corte = alCortar || null; if (!A) return Promise.resolve(false);
      return trae(n).then(function (b) { return new Promise(function (s) {
        if (mio !== vez) { s(false); return; } src = A.createBufferSource(); src.buffer = b; src.connect(an); src.onended = function () { if (mio !== vez) return; src = null; corte = null; cancelAnimationFrame(raf); if (oye) oye(-1); s(true); }; src.start();
        (function mide() { if (mio !== vez || !src) return; raf = requestAnimationFrame(mide); an.getByteTimeDomainData(da); for (var q = 0, i = 0; i < da.length; i += 2) { var d = (da[i] - 128) / 128; q += d * d; } if (oye) oye(Math.min(1, Math.sqrt(q / (da.length / 2)) * 4.6)); })();
      }); });
    }
  };
})();

/** las escenas, adentro de una tele viva (el: su .tvm, R: lo que devuelve TeleViva) */
var LUZ = { orion: '92,132,255', ver: '116,96,214', planeta: '152,104,236', red: '44,122,255', inicio: '150,64,140', neon: '196,44,232', hdmi: '116,142,255', prende: '122,136,232', nada: '0,0,0' };
function Escenas(el, R) {
  var fo = el.parentNode, luz = function (k) { fo.style.setProperty('--luz', LUZ[k]); }, c = D.createElement('div'), vez = 0, tm = [], act = null, PE = [['h_ciudad', 'Ciudad violeta'], ['h_planeta', 'El último anillo'], ['h_mar', 'Marea alta'], ['h_ocaso', 'Dunas'], ['h_selva', 'Selva de noche'], ['h_sol', 'La estrella madre']];
  var CX = 540, CY = 270, NO = [['f-television-simple', 'Tele', 540, 84, '.20'], ['f-device-mobile', 'Celular', 800, 182, '.21'], ['f-laptop', 'Notebook', 832, 366, '.24'], ['b-question-mark', 'Nuevo', 540, 426, '.52'], ['f-game-controller', 'Consola', 248, 366, '.35'], ['f-speaker-hifi', 'Parlante', 280, 182, '.41']];
  c.className = 'u1120 tve'; el.querySelector('.sc').insertBefore(c, el.querySelector('.vi')); R.mide();
  function im(n) { return '<img src="' + BASE + 'i/' + n + '.webp" alt="">'; }
  function luego(ms, f) { var v = vez; tm.push(setTimeout(function () { if (v === vez) f(); }, ms)); }
  var H = {
    ver: function () { return '<div class="es ver"><b class="ca">Películas</b><i class="ca" style="left:262px">Estrenos</i><i class="ca" style="left:398px">Series</i><i class="ca" style="left:508px">Mi lista</i>' + ic('b-magnifying-glass', 'lu') + PE.map(function (p, i) { return '<div class="pe" style="left:' + (89 + i % 3 * 322) + 'px;top:' + (116 + (i / 3 | 0) * 190) + 'px;--k:' + (i % 3 * .34 + (i / 3 | 0) * .1) + 's">' + im(p[0]) + '<em>' + p[1] + '</em><u>' + (i + 1) + '</u><s></s></div>'; }).join('') + '<i class="haz"></i><div class="rep">' + im('h_planeta') + '<b>El último anillo</b><span class="ba"><i></i></span></div></div>'; },
    red: function () { return '<div class="es red"><b class="ti">Red</b><i class="su">6 equipos en su Wi-Fi</i><i class="rad"></i><svg class="li" viewBox="0 0 1120 630">' + NO.map(function (n, i) { return '<path pathLength="1" style="--k:' + i + '" d="M' + CX + ' ' + CY + 'L' + n[2] + ' ' + n[3] + '"/><circle r="5" style="--k:' + i + ';--x:' + (n[2] - CX) + 'px;--y:' + (n[3] - CY) + 'px" cx="' + CX + '" cy="' + CY + '"/>'; }).join('') + '</svg><span class="eq ce" style="left:' + CX + 'px;top:' + CY + 'px"><i>' + ic('f-wifi-high') + '</i></span>' + NO.map(function (n, i) { return '<span class="eq' + (n[1] === 'Nuevo' ? ' nue' : '') + '" style="left:' + n[2] + 'px;top:' + n[3] + 'px;--k:' + i + '"><i>' + ic(n[0]) + '</i><b>' + n[1] + '</b><small>192.168.1' + n[4] + '</small></span>'; }).join('') + '</div>'; },
    estilo: function () { return '<div class="es sty"><i class="ola"></i></div>'; },
    hdmi: function () { return '<div class="es hdm"><div class="pz">' + im('h_duelo') + '<span class="vid1"><i style="width:82%"></i></span><span class="vid1 de"><i style="width:47%"></i></span></div><div class="en">' + ic('f-game-controller') + '<b>HDMI 2</b><small>Consola</small></div></div>'; }
  }, DU = { ver: 5600, red: 5000, estilo: 4600, hdmi: 4200 }, SEC = { red: 1, estilo: 0 };
  return {
    dura: DU, luz: luz,
    /** las imágenes, traídas antes para que la escena salga entera */
    prepara: function () { PE.map(function (p) { return p[0]; }).concat('h_duelo').forEach(function (n) { new Image().src = BASE + 'i/' + n + '.webp'; }); },
    pon: function (k) {
      this.quita(true); act = k; c.innerHTML = H[k](); var e = c.firstChild; if (k in SEC) R.sec(SEC[k]);
      luz(k === 'estilo' ? 'inicio' : k); if (k === 'ver') { luego(2150, function () { e.classList.add('eli'); }); luego(3250, function () { e.classList.add('va'); luz('planeta'); }); }
      if (k === 'red') luego(2700, function () { e.classList.add('ma'); });
      if (k === 'estilo') luego(1250, function () { R.tema('neon'); luz('neon'); });
      return DU[k];
    },
    quita: function (ya) {
      vez++; tm.forEach(clearTimeout); tm = []; if (!act) return; if (act === 'estilo') R.tema(D.documentElement.getAttribute('data-tema') || 'orion'); act = null; var e = c.firstChild; if (!e) return;
      if (ya) { c.innerHTML = ''; return; } e.classList.add('chau'); luego(420, function () { c.innerHTML = ''; });
    }
  };
}

/** la portada: Orión adentro de la tele. Hace los cuatro pedidos solo, en silencio, y con su voz si se lo piden */
function OrionEnTele(el, R) {
  var c = D.createElement('div'), es = Escenas(el, R), vez = 0, tm = [], o = null, ve = false, voz = false, suelto = false, ORD = ['ver', 'red', 'estilo', 'hdmi'], n = 0, RG = ['Escucho', 'Entiendo', 'Miro la pantalla', 'Lo hago'];
  c.className = 'u1120 tvo c'; c.innerHTML = '<div class="ose"><i class="ci"></i><svg class="an" viewBox="0 0 640 640"><circle cx="320" cy="320" r="238"/><circle class="ti" cx="320" cy="320" r="262"/></svg><span class="an g1"><svg viewBox="0 0 640 640"><path d="M320 34A286 286 0 0 1 567.700 177"/><path d="M320 606A286 286 0 0 1 72.300 463"/></svg></span><span class="an g2"><svg viewBox="0 0 640 640"><path d="M12 320A308 308 0 0 1 102.200 102.200"/><circle class="pu" cx="102.200" cy="102.200" r="5"/></svg></span><b class="no1">Orión</b><span class="ln"><i></i>En línea</span><small class="co">Consulta</small><p class="cq"></p><ol class="rg">' + RG.map(function (x) { return '<li><i></i>' + x + '</li>'; }).join('') + '</ol></div><div class="bo"><canvas></canvas></div><div class="di"><p></p></div>';
  el.querySelector('.sc').insertBefore(c, el.querySelector('.vi')); R.mide(); R.sec(5);
  var bo = c.querySelector('.bo'), di = c.querySelector('.di'), tx = di.firstChild, cq = c.querySelector('.cq'), li = c.querySelectorAll('.rg li');
  function luego(ms, f) { var v = vez; tm.push(setTimeout(function () { if (v === vez) f(); }, ms)); } function limpio() { vez++; tm.forEach(clearTimeout); tm = []; }
  function esfera() { if (o || bo.firstChild.tagName !== 'CANVAS') return; try { o = window.orbe ? orbe(bo.firstChild, { dpr: R.k() * Math.min(devicePixelRatio || 1, 2.6), calidad: innerWidth < 700 ? .5 : .85, fps: CALMA ? 8 : innerWidth < 1024 ? 30 : 60, cae: foto }) : null; } catch (e) { o = null; } if (!o) foto(); }
  function foto() { if (bo.firstChild.tagName !== 'CANVAS') return; var i = new Image(); i.src = BASE + 'i/ojo.webp'; i.alt = ''; bo.replaceChild(i, bo.firstChild); }
  function est(x) { if (o) { o.estado(x); if (x !== 'hablando') o.nivel(-1); } }
  function registro(k) { for (var i = 0; i < li.length; i++) li[i].className = i < k ? 'si' : i === k ? 'si ya' : ''; }
  function dice(t, cl) { if (tx.textContent === t && di.className === 'di ' + (cl || '')) return; tx.textContent = t; di.className = 'di ' + (cl || ''); tx.classList.remove('sa'); void tx.offsetWidth; tx.classList.add('sa'); }
  function lugar(r) { c.classList.toggle('r', r); c.classList.toggle('c', !r); if (!r) { R.sec(5); es.luz('orion'); } }
  function suena(q) { if (o) o.nivel(q); el.parentNode.style.setProperty('--voz', q > 0 ? q.toFixed(2) : 0); }
  /** dice una frase, con voz o solo escrita, y sigue cuando termina */
  function frase(x, cl, f) {
    est('hablando'); var v = vez, i0 = tm.length; x.t.forEach(function (p) { if (!p[0]) dice(p[1], cl); else luego(p[0] * 1000, function () { dice(p[1], cl); }); });
    var u = x.t[x.t.length - 1], ms = (u[0] + .9 + u[1].length * .055) * 1000; if (!voz) { luego(ms, f); return; }
    Habla.di(x.v, suena, function () { if (v === vez) corta(); }).then(function (si) { if (v === vez && si) f(); }, function () { if (v === vez) luego(ms, f); });
  }
  /** un pedido entero: lo escucha, lo piensa, lo hace y contesta */
  function pedido(k, f) {
    var P = PEDIDOS[k], i = 0, q = P.q; lugar(false); est('escuchando'); registro(0); cq.textContent = q; if (voz) Habla.trae(P.v).catch(function () {});
    (function letra() { i = Math.min(q.length, i + 1); dice1(q.slice(0, i), i === q.length); if (i < q.length) { luego(34, letra); return; } luego(520, function () { est('pensando'); registro(1); }); luego(1250, function () {
      if (k === 'ver') registro(2); else registro(3); lugar(true); var d = es.pon(k), a = false, b = false; function sigue() { if (a && b) { lugar(false); registro(-1); cq.textContent = '—'; di.className = 'di'; tx.textContent = ''; luego(470, function () { es.quita(true); }); f(); } }
      luego(P.de, function () { registro(3); frase(P, '', function () { est('reposo'); a = true; sigue(); }); }); luego(d, function () { b = true; sigue(); });
    }); })();
  }
  function dice1(t, fin) { tx.textContent = t; tx.classList.remove('sa'); di.className = 'di ped' + (fin ? ' ent' : ''); }
  function reposo(t) { lugar(false); registro(-1); cq.textContent = '—'; est('reposo'); dice(t || 'Lo escucho.'); }
  function vuelta() { if (!ve || CALMA && !voz) return; pedido(ORD[n % ORD.length], function () { n++; if (voz && n >= ORD.length) { lugar(false); registro(-1); luego(500, function () { frase(CIERRE, '', function () { corta(); }); }); return; } if (n % ORD.length) luego(420, vuelta); else { luego(420, function () { reposo(); luego(3200, vuelta); }); } }); }
  function anda() { limpio(); es.quita(true); if (suelto) return; esfera(); if (o) o.seguir(); reposo(); if (!CALMA) { luego(900, es.prepara); luego(2600, vuelta); } }
  function corta() { var eso = voz; voz = false; limpio(); suena(-1); if (eso) { Habla.para(); if (YO.alCortar) YO.alCortar(); } es.quita(); if (ve && !suelto) { reposo('Dígame qué quiere.'); if (!CALMA) { n = 0; luego(5200, vuelta); } } else reposo(); }
  var YO = {
    alCortar: null, conVoz: function () { return voz; },
    /** la presentación con voz, de punta a punta */
    presenta: function () { if (!Habla.prende()) return false; limpio(); es.quita(true); voz = true; suelto = false; n = 0; ve = true; c.classList.remove('nada'); esfera(); if (o) o.seguir(); es.prepara(); lugar(false); registro(-1); cq.textContent = '—'; ORD.forEach(function (k) { Habla.trae(PEDIDOS[k].v).catch(function () {}); }); frase(SALUDO1, '', function () { luego(260, vuelta); }); return true; },
    corta: corta,
    /** se corre para dejar ver otra cosa en la tele, y vuelve */
    sale: function () { if (voz) corta(); suelto = true; limpio(); es.quita(true); c.classList.add('nada'); R.sec(0); es.luz('nada'); if (o) o.parar(); }, luz: es.luz, vuelve: function () { suelto = false; c.classList.remove('nada'); n = 0; if (ve) anda(); else reposo(); }
  };
  reposo('Buenas. Soy Orión.');
  visto(el, function (si) { if (si === ve) return; ve = si; c.classList.toggle('duerme', !si); if (si) { if (!voz) anda(); } else { if (voz) corta(); limpio(); es.quita(true); if (o) o.parar(); } }, { rootMargin: '40px' });
  D.addEventListener('visibilitychange', function () { if (D.hidden) { if (voz) corta(); limpio(); es.quita(true); if (o) o.parar(); } else if (ve && !suelto) anda(); });
  return YO;
}
