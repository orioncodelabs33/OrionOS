/* El menú: abajo, el horizonte de la app; y la constelación, con una sección en cada estrella. */
(function () {
  var pag = document.body.getAttribute('data-p') || '', DON = { '': 0, funciones: 1, descargar: 3, ayuda: 4, manual: 4 }, act = pag in DON ? DON[pag] : 2, h = $('hor'), hz = $('hz'), luc = $('luc'), m = $('mapa'), abre = qs('[data-mapa]'), w = 0, R = 0, abierto = false, desde = null;
  if (pag === '404') act = -1; qs('.lug').forEach(function (b) { if (+b.getAttribute('data-i') === act) { b.classList.add('aca'); if (act !== 2) b.setAttribute('aria-current', 'page'); } });
  var de = { manual: 'ayuda', privacidad: 'confianza' }[pag] || pag; qs('.ast').forEach(function (e) { if (e.getAttribute('data-s') === de) { e.classList.add('aca'); e.setAttribute('aria-current', 'page'); } });
  function arcY(x) { var d = x - w / 2; return 13 + R - Math.sqrt(Math.max(0, R * R - d * d)); }
  /** el mismo dibujo de la app: el borde del planeta, iluminado donde está la estrella */
  function dibuja(i) {
    if (!h.clientWidth) return; w = h.clientWidth; var sag = innerHeight <= 480 ? 9 : Math.min(26, 13 + w * .02), an = Math.min(w, 620), a0 = (w - an) / 2, O = 34, al = h.clientHeight; R = w * w / (8 * sag) + sag / 2;
    qs('.lug', h).forEach(function (b) { var x = a0 + an * (+b.getAttribute('data-i') + .5) / 5; b.style.left = x + 'px'; b.style.width = an / 5 + 'px'; b.style.marginLeft = -an / 10 + 'px'; b.style.top = (arcY(x) - 13) + 'px'; });
    var k = i < 0 ? 2 : i, x = a0 + an * (k + .5) / 5, y = arcY(x) + O, arco = 'M0 ' + (arcY(0) + O) + 'A' + R + ' ' + R + ' 0 0 1 ' + w + ' ' + (arcY(w) + O), area = arco + 'V' + (al + O + 40) + 'H0Z', st = function (o, c, a) { return '<stop offset="' + o + '" style="stop-color:rgb(var(' + c + '));stop-opacity:' + a + '"/>'; };
    hz.innerHTML = '<defs><linearGradient id="mf" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#111b4a" stop-opacity=".985"/><stop offset=".55" stop-color="#070b1e"/></linearGradient><radialGradient id="ml" gradientUnits="userSpaceOnUse" cx="' + x + '" cy="' + y + '" r="' + Math.max(170, w * .46) + '"><stop offset="0" stop-color="#fff"/>' + st(.1, '--ac2r', .95) + st(.36, '--acr', .62) + st(1, '--acr', .16) + '</radialGradient><radialGradient id="mi" gradientUnits="userSpaceOnUse" cx="' + x + '" cy="' + y + '" r="' + Math.max(120, w * .32) + '">' + st(0, '--acr', .44) + st(.45, '--acr', .12) + st(1, '--acr', 0) + '</radialGradient></defs><path d="' + area + '" fill="url(#mf)"/><path d="' + area + '" fill="url(#mi)"/>' + [[38, .026], [31, .034], [24, .042], [18, .052], [12.5, .072], [8, .11], [4.4, .24], [1.7, 1]].map(function (z) { return '<path d="' + arco + '" fill="none" stroke="url(#ml)" stroke-width="' + z[0] + '" opacity="' + z[1] + '"/>'; }).join('');
    luc.style.left = x + 'px'; luc.style.top = (y - O) + 'px'; luc.style.display = i < 0 || i === 2 ? 'none' : '';
  }
  dibuja(act); addEventListener('resize', function () { dibuja(abierto ? 2 : act); });
  /* la esfera del medio es la misma de la app: polvo de estrellas en la GPU */
  var mi = $('mini'), o = null; function bola() { if (o || !h.clientWidth || !mi) return; try { o = window.orbe ? orbe(mi, { dpr: 2.5, calidad: .13, esc: 2.6, fps: CALMA ? 8 : 34, cae: foto }) : null; } catch (e) { o = null; } if (!o) foto(); else if (o.seguir) o.seguir(); }
  function foto() { if (!mi.parentNode) return; var i = new Image(); i.src = BASE + 'i/ojo_a.webp'; i.alt = ''; mi.parentNode.replaceChild(i, mi); } bola(); addEventListener('resize', bola);
  document.addEventListener('visibilitychange', function () { if (!o) return; if (document.hidden) o.parar(); else o.seguir(); });
  /* la constelación */
  function pon(si, sin) {
    if (si === abierto) return; abierto = si; var f = qs('.fdo', m)[0]; if (si && !f.src) f.src = f.getAttribute('data-src') + (innerWidth < 1024 ? '_m' : '') + '.webp'; m.classList.toggle('si', si); h.classList.toggle('abre', si); $('menut').textContent = si ? 'Cerrar' : 'Menú'; abre.forEach(function (b) { b.setAttribute('aria-expanded', si); }); document.documentElement.style.overflow = si ? 'hidden' : ''; ['cab', 'contenido', 'pie'].forEach(function (i) { var e = $(i); if (e) e.inert = si; });
    dibuja(si ? 2 : act); qs('.lug', h).forEach(function (b) { var i = +b.getAttribute('data-i'); b.classList.toggle('aca', si ? i === 2 : i === act); }); if (o && o.estado) o.estado(si ? 'escuchando' : 'reposo');
    if (si) { desde = document.activeElement; if (!sin) setTimeout(function () { qs('.cie', m)[0].focus({ preventScroll: true }); }, 60); try { history.pushState({ mapa: 1 }, ''); } catch (e) {} } else { if (desde && desde.focus) desde.focus({ preventScroll: true }); if (!sin && history.state && history.state.mapa) history.back(); }
  }
  abre.forEach(function (b) { b.addEventListener('click', function () { pon(!abierto); }); }); qs('[data-cierramapa]').forEach(function (b) { b.onclick = function () { pon(false); }; });
  addEventListener('keydown', function (e) { if (e.key === 'Escape' && abierto) pon(false); }); addEventListener('popstate', function () { if (abierto) pon(false, true); }); addEventListener('pageshow', function (e) { if (e.persisted && abierto) pon(false, true); });
  qs('.ast', m).forEach(function (e) { e.addEventListener('click', function (v) { if (v.metaKey || v.ctrlKey || v.shiftKey) return; v.preventDefault(); e.classList.add('toca'); var u = e.href; setTimeout(function () { if (e.classList.contains('aca')) { e.classList.remove('toca'); pon(false); return; } location.replace(u); }, CALMA ? 0 : 190); }); });
  m.addEventListener('click', function (e) { if (e.target === m || e.target.classList.contains('cons')) pon(false); });
  qs('.lug[data-i="' + act + '"]').forEach(function (b) { if (act !== 2) b.addEventListener('click', function (e) { if (location.hash || location.search) return; e.preventDefault(); if (abierto) pon(false); scrollTo({ top: 0, behavior: CALMA ? 'auto' : 'smooth' }); }); });
  var c = $('cab'), pe = false; function mira() { pe = false; c.classList.toggle('baja', pageYOffset > 20); } addEventListener('scroll', function () { if (!pe) { pe = true; requestAnimationFrame(mira); } }, { passive: true }); mira();
})();

/* Pestañas: una parte a la vez, y cada una con su dirección propia (#avisos, #control...). */
(function () {
  var p = qs('.pes')[0]; if (!p) return; var ta = qs('a', p), pa = ta.map(function (a) { return $(a.getAttribute('href').slice(1)); }), k = 0;
  function ve(i, y) {
    k = i; ta.forEach(function (a, j) { a.setAttribute('aria-selected', j === i); a.tabIndex = j === i ? 0 : -1; }); pa.forEach(function (s, j) { if (j !== i) qs('video', s).forEach(function (v) { if (!v.paused) v.pause(); }); s.classList.toggle('on', j === i); });
    if (y) { var t = p.getBoundingClientRect().top + pageYOffset - (innerWidth < 1024 ? 10 : 88); if (pageYOffset > t) scrollTo(0, t); }
  }
  function donde(id) { var e = id && $(id); if (!e) return -1; for (var i = 0; i < pa.length; i++) if (pa[i] === e || pa[i].contains(e)) return i; return -1; }
  function lleva(de) { var id = decodeURIComponent(location.hash.slice(1)), i = donde(id); if (i < 0) return; ve(i); var e = $(id); if (e !== pa[i]) requestAnimationFrame(function () { e.scrollIntoView({ block: 'start' }); }); else if (de) ve(i, true); else scrollTo(0, 0); }
  ta.forEach(function (a, i) { a.addEventListener('click', function (e) { e.preventDefault(); try { history.replaceState(history.state, '', a.getAttribute('href')); } catch (x) {} ve(i, true); }); a.addEventListener('keydown', function (e) { var d = e.key === 'ArrowRight' ? 1 : e.key === 'ArrowLeft' ? -1 : 0; if (!d) return; e.preventDefault(); var n = (i + d + ta.length) % ta.length; ta[n].focus(); ta[n].click(); }); });
  window.Pestanas = function (id) { var i = donde(id); if (i >= 0) { try { history.replaceState(history.state, '', '#' + id); } catch (x) {} ve(i, true); } };
  var vj = { descargar: { huellas: 'confianza/#huellas', preguntas: 'ayuda/', instalar: 'descargar/#guia' } }[document.body.getAttribute('data-p')], q0 = vj && vj[location.hash.slice(1)]; if (q0) { location.replace(BASE + q0); if (q0.indexOf('descargar') === 0) setTimeout(lleva, 30); }
  ve(0); if (location.hash) lleva(); addEventListener('hashchange', function () { lleva(true); }); addEventListener('load', function () { if (location.hash && donde(decodeURIComponent(location.hash.slice(1))) >= 0 && $(decodeURIComponent(location.hash.slice(1))) !== pa[k]) lleva(); });
})();

/* Antes y después: la línea sigue al dedo. */
(function () { var c = $('cmp'); if (!c) return; var r = qs('input', c)[0]; function p() { c.style.setProperty('--x', r.value + '%'); } r.addEventListener('input', p); p(); })();

/* Los videos mudos de los tres pasos se cargan y andan solo mientras se ven. */
qs('video[data-v]').forEach(function (v) { visto(v, function (si) { if (si && !CALMA) { if (!v.src) v.src = BASE + 'v/' + v.getAttribute('data-v'); var q = v.play(); if (q && q.catch) q.catch(function () {}); } else if (!v.paused) v.pause(); }, { threshold: .4 }); });

/* Los 33 magos. */
(function () { var g = $('gran'); if (!g) return; var im = qs('img', g)[0], b = qs('b', g)[0], s = qs('span', g)[0], i = qs('i', g)[0]; qs('#magos button').forEach(function (x) { x.onclick = function () { im.src = qs('img', x)[0].src; b.textContent = x.getAttribute('data-n'); s.textContent = x.getAttribute('data-t'); i.textContent = x.getAttribute('data-m'); qs('#magos button').forEach(function (y) { y.classList.toggle('on', y === x); y.setAttribute('aria-pressed', y === x); }); var r = g.getBoundingClientRect(); if (r.top < 0 || r.bottom > innerHeight) scrollTo({ top: pageYOffset + r.top - 84, behavior: CALMA ? 'auto' : 'smooth' }); }; }); })();
