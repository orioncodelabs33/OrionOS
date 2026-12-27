// ---------- menu de abajo: un horizonte por el que viaja una estrella ----------
var ORDEN = ['control', 'apps', 'orion', 'tele', 'juegos'];
var MN = { x: 0, v: 0, obj: 0, w: 0, raf: 0, pos: [], R: 0, y0: 0, forma: 'horizonte', sc: false, u: 0, mini: null, lado: false, k: [] };
function arcY(x) { if (!MN.R) return MN.y0; var d = x - MN.w / 2; return MN.y0 + MN.R - Math.sqrt(Math.max(0, MN.R * MN.R - d * d)); }
var TEC = { on: false, alto: 0 }; function w0() { return innerWidth + '|' + pget('menu', '') + pget('nombres', '1'); }
function menuMide() { // con el teclado abierto el menu esta guardado: no hay nada que medir
  var m = $('menu'), f = pget('menu', 'horizonte'); if (TEC.on && w0() === MN.wv) return; MN.wv = w0(); MN.lado = innerWidth > innerHeight && innerHeight <= 560; m.classList.toggle('capsula', f === 'capsula'); m.classList.toggle('linea', f === 'linea'); m.classList.toggle('sinnom', pget('nombres', '1') !== '1');
  RAIZ.style.setProperty('--menu', MN.lado ? '0px' : f === 'linea' ? '70px' : pget('nombres', '1') !== '1' && f === 'horizonte' ? '80px' : '92px'); MN.forma = f; var w = MN.w = m.clientWidth, h = m.clientHeight; if (!w) return;
  var sag = Math.min(26, 13 + w * .02), ancho = Math.min(w, 620), g = f === 'capsula' ? 26 : 0; MN.R = f === 'horizonte' ? w * w / (8 * sag) + sag / 2 : 0; MN.y0 = f === 'horizonte' ? 13 : f === 'capsula' ? 6 : 0; if (w > 700 && f === 'capsula') { g = 40; ancho = 560; } $('menu').querySelector('.caja').style.cssText = f === 'capsula' && w > 700 ? 'left:50%;right:auto;width:580px;margin-left:-290px' : '';
  var a0 = (w - ancho) / 2 + g, an = ancho - 2 * g; MN.pos = ORDEN.map(function (_, i) { return a0 + an * (i + .5) / 5; });
  qs('.lug').forEach(function (b, i) { b.style.left = MN.pos[i] + 'px'; b.style.top = (f === 'horizonte' ? arcY(MN.pos[i]) - (i === 2 ? 0 : 1) : 0) + 'px'; });
  var O = 34, area, arco; // el dibujo empieza 34 px mas arriba que el menu
  if (f === 'horizonte') { arco = 'M0 ' + (arcY(0) + O) + 'A' + MN.R + ' ' + MN.R + ' 0 0 1 ' + w + ' ' + (arcY(w) + O); area = arco + 'V' + (h + O + 40) + 'H0Z'; } else { var q = f === 'capsula' ? (w > 700 ? (w - 580) / 2 + 36 : 50) : 0; arco = 'M' + q + ' ' + (MN.y0 + O) + 'H' + (w - q); area = ''; }
  var st = function (o, c, a) { return '<stop offset="' + o + '" style="stop-color:rgb(var(' + c + '));stop-opacity:' + a + '"/>'; };
  $('hz').innerHTML = '<defs><linearGradient id="mf" x1="0" y1="0" x2="0" y2="1">' + st(0, '--s', .985) + st(.5, '--p', 1) + '</linearGradient><radialGradient id="ml" gradientUnits="userSpaceOnUse" r="' + Math.max(170, w * .46) + '"><stop offset="0" stop-color="#fff"/>' + st(.10, '--c', .95) + st(.36, '--a', .62) + st(1, '--a', .16) + '</radialGradient><radialGradient id="mi" gradientUnits="userSpaceOnUse" r="' + (f === 'capsula' ? 46 : Math.max(120, w * .32)) + '">' + st(0, '--a', .44) + st(.45, '--a', .12) + st(1, '--a', 0) + '</radialGradient></defs>' +
    (area ? '<path d="' + area + '" fill="url(#mf)"/><path d="' + area + '" fill="url(#mi)"/>' : f === 'capsula' ? '<rect x="0" y="' + (MN.y0 + O - 48) + '" width="' + w + '" height="96" fill="url(#mi)"/>' : '') + (f === 'capsula' ? [[4, .22], [1.7, 1]] : [[38, .026], [31, .034], [24, .042], [18, .052], [12.5, .072], [8, .11], [4.4, .24], [1.7, 1]]).map(function (z) { return '<path d="' + arco + '" fill="none" stroke="url(#ml)" stroke-width="' + z[0] + '" opacity="' + z[1] + '"/>'; }).join('');
  MN.gl = [$('ml'), $('mi')]; MN.O = O; var i = ORDEN.indexOf(S.view); if (i >= 0) { MN.obj = MN.pos[i]; if (!MN.raf && !MN.sc) { MN.x = MN.obj; MN.v = 0; } } menuLuz();
}
function menuLuz() {
  if (!MN.gl || !MN.gl[0]) return; var x = MN.x, y = arcY(x); MN.gl.forEach(function (g) { g.setAttribute('cx', x.toFixed(1)); g.setAttribute('cy', (y + MN.O).toFixed(1)); }); $('lucero').style.transform = 'translate(' + x.toFixed(1) + 'px,' + y.toFixed(1) + 'px)' + (MN.R ? ' rotate(' + (Math.asin(lim((x - MN.w / 2) / MN.R, -1, 1)) * 57.3).toFixed(1) + 'deg)' : '');
  var d = MN.pos[1] - MN.pos[0]; qs('.lug').forEach(function (b, i) { var k = MN.lado ? (ORDEN[i] === S.view ? 1 : 0) : lim(1 - Math.abs(x - MN.pos[i]) / (d * .82), 0, 1); k = k * k * (3 - 2 * k); if (Math.abs((MN.k[i] || 0) - k) > .004 || k === 0 || k === 1) { MN.k[i] = k; b.style.setProperty('--k', k.toFixed(3)); } if (i === 2 && MN.mini && S.view !== 'orion') MN.mini.nivel(k > .05 ? k * .8 : -1); });
}
function menuPaso(t) {
  var dt = Math.min(.034, (t - MN.u) / 1000 || .016); MN.u = t; var K = MN.sc ? 900 : 175, C = MN.sc ? 56 : 20.5; for (var i = 0; i < 2; i++) { MN.v += ((MN.obj - MN.x) * K - MN.v * C) * dt / 2; MN.x += MN.v * dt / 2; }
  if (calma()) { MN.x = MN.obj; MN.v = 0; } if (!MN.sc && Math.abs(MN.obj - MN.x) < .25 && Math.abs(MN.v) < 4) { MN.x = MN.obj; MN.v = 0; MN.raf = 0; menuLuz(); return; } menuLuz(); MN.raf = requestAnimationFrame(menuPaso);
}
function menuVa(i) { MN.obj = MN.pos[i] || 0; if (!MN.raf) { MN.u = performance.now(); MN.raf = requestAnimationFrame(menuPaso); } }
(function () { // tocar, deslizar el dedo por el horizonte, o mantener a Orion para hablarle
  var m = $('menu'), x0 = 0, id = -1, cerca = -1, largo = 0, fue = false;
  function cual(x) { var b = 0, d = 1e9; MN.pos.forEach(function (p, i) { if (Math.abs(p - x) < d) { d = Math.abs(p - x); b = i; } }); return b; }
  m.addEventListener('pointerdown', function (e) { var l = e.target.closest('.lug'); if (!l) return; id = e.pointerId; x0 = e.clientX; fue = false; MN.sc = false; cerca = ORDEN.indexOf(l.getAttribute('data-tab')); clearTimeout(largo); if (cerca === 2) largo = setTimeout(function () { fue = true; buzz('fuerte'); vozRapida(); }, 430); });
  m.addEventListener('pointermove', function (e) {
    if (e.pointerId !== id || MN.lado) return; if (!MN.sc && Math.abs(e.clientX - x0) > 12 && !fue) { MN.sc = true; clearTimeout(largo); try { m.setPointerCapture(id); } catch (x) {} MN.u = performance.now(); if (!MN.raf) MN.raf = requestAnimationFrame(menuPaso); }
    if (MN.sc) { MN.obj = lim(e.clientX, MN.pos[0], MN.pos[4]); var c = cual(e.clientX); if (c !== cerca) { cerca = c; buzz('roce'); } }
  });
  function fin(e) { if (e.pointerId !== id) return; clearTimeout(largo); id = -1; if (MN.sc) { MN.sc = false; fue = true; var v = ORDEN[cual(e.clientX)]; if (v === S.view) menuVa(ORDEN.indexOf(v)); else show(v); setTimeout(function () { fue = false; }, 60); } }
  m.addEventListener('pointerup', fin); m.addEventListener('pointercancel', fin);
  qs('.lug').forEach(function (b) { b.addEventListener('click', function () { if (fue) { fue = false; return; } show(b.getAttribute('data-tab')); }); b.addEventListener('contextmenu', function (e) { e.preventDefault(); }); });
  addEventListener('resize', function () { menuMide(); });
})();

// ---------- navegacion ----------
function show(v, seco) {
  if (v === S.view) { if (v === 'orion') { if (!seco) { buzz('toque'); $('iaMic').click(); } } else { var e0 = document.querySelector('.vista.on'), sc = e0 && (e0.querySelector('.pags') ? e0.querySelectorAll('.pag')[TE.i] : e0); if (sc && sc.scrollTo) sc.scrollTo({ top: 0, behavior: 'smooth' }); } return; }
  if (escribe()) document.activeElement.blur(); var de = S.view, i = ORDEN.indexOf(v), j = ORDEN.indexOf(de), d = i > j ? 1 : -1, a = document.querySelector('.vista[data-v="' + de + '"]'), b = document.querySelector('.vista[data-v="' + v + '"]'); if (!b) return; S.view = v;
  if (!seco) { snd('swoosh', 0.35); buzz('roce'); } b.classList.add('on'); var anima = a && b.animate && !calma() && !seco;
  if (a) { if (anima) { a.style.visibility = 'visible'; var x = a.animate([{ opacity: 1, transform: 'none' }, { opacity: 0, transform: 'translateX(' + (-38 * d) + 'px)' }], { duration: 190, easing: 'cubic-bezier(.4,0,1,1)' }); a.classList.remove('on'); x.onfinish = x.oncancel = function () { a.style.visibility = ''; }; } else a.classList.remove('on'); }
  if (anima) b.animate([{ opacity: 0, transform: 'translateX(' + (54 * d) + 'px)' }, { opacity: 1, transform: 'none' }], { duration: 460, easing: getComputedStyle(RAIZ).getPropertyValue('--sua') || 'ease-out', fill: 'backwards', delay: 40 });
  menuVa(i); fondoLiso(); if (!calma()) ['.c1', '.c2'].forEach(function (c) { $('cielo').querySelector(c).style.transform = 'translateX(' + ((2 - i) * 9) + 'px)'; });
  iaVer(v === 'orion', de); if (MN.mini) MN.mini.nivel(v === 'orion' ? .35 : -1);
  pset('vista', v); franjas(); if (v === 'apps') loadApps(); if (v === 'tele') { refreshInfo(); renderState(); esTapaTrae(); }
}
/** franjas donde se arrastra de costado: ahi el gesto de volver de Android no se mete. Entran 200 puntos de alto por lado, primero lo de mas abajo */
function franjas() {
  if (!nat('franjas')) return; clearTimeout(franjas.t); franjas.t = setTimeout(function () {
    var c = $('hoja').classList.contains('on') ? $('panel') : ES.on ? $('est') : $('app'), l = [], tot = 0, W = innerWidth, H = innerHeight; if (c === $('app') && !TEC.on) l.push($('menu')); if (c === $('app') && S.view === 'control') l.push($('riel')); l = l.concat([].slice.call(qs('input[type=range], .rec, .ma', c)));
    l = l.map(function (e) { var b = e.getBoundingClientRect(); return [Math.max(0, b.left - 14), Math.max(0, b.top - 4), Math.min(W, b.right + 14), Math.min(H, b.bottom + 4)]; }).filter(function (b) { return b[3] > b[1] + 6 && b[2] > b[0] && (b[0] < 42 || b[2] > W - 42); }).sort(function (a, b) { return b[3] - a[3]; });
    l = l.filter(function (b) { tot += b[3] - b[1]; return tot <= 200; }).map(function (b) { return [b[0] < 42 ? 0 : b[0], b[1], b[2] > W - 42 ? W : b[2], b[3]].map(Math.round); }); var j = JSON.stringify(l); if (j !== franjas.j) { franjas.j = j; try { NATIVE.franjas(j); } catch (e) {} }
  }, 260);
}
addEventListener('scroll', franjas, { capture: true, passive: true });
