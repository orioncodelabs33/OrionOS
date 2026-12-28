/* La profundidad: al inclinar el celular o mover el mouse se corren la luz y las capas. Un solo reloj para toda la página, que se duerme cuando no hay nada a la vista. Nada depende de deslizar. */
var Hondo = (function () {
  var x = 0, y = 0, tx = 0, ty = 0, uso = -9999, l = [], raf = 0, ult = 0, T = 0, b0 = null, g0 = 0, bu = 0, gu = 0, apuro = 0;
  function lim(v) { return v < -1 ? -1 : v > 1 ? 1 : v; }
  function cuadro(t) {
    raf = 0; var ya = performance.now(), solo = ya - uso > 2400; if (solo && ya > apuro && t - ult < 30) { raf = requestAnimationFrame(cuadro); return; } // quieto, alcanza con la mitad de los cuadros
    var dt = Math.min(.05, Math.max(.001, (t - ult) / 1000)), n = 0; ult = t; T += dt; yo.quieto = solo;
    // si nadie mueve nada, la cámara respira sola, apenas
    var ax = solo ? Math.sin(T * .43) * .5 : tx, ay = solo ? Math.sin(T * .31 + 1.1) * .45 : ty, k = 1 - Math.exp(-dt * (solo ? 1.2 : 6.5)); x += (ax - x) * k; y += (ay - y) * k;
    for (var i = 0; i < l.length; i++) if (l[i].ve) { n++; l[i].f(x, y, T, dt); } if (n && !document.hidden) raf = requestAnimationFrame(cuadro);
  }
  function anda() { if (!raf && !CALMA && !document.hidden) { ult = performance.now(); raf = requestAnimationFrame(cuadro); } }
  function empieza() {
    if (CALMA) return; addEventListener('pointermove', function (e) { if (e.pointerType !== 'mouse') return; tx = lim(e.clientX / innerWidth * 2 - 1); ty = lim(e.clientY / innerHeight * 2 - 1); uso = performance.now(); }, { passive: true });
    document.addEventListener('visibilitychange', anda); var DO = window.DeviceOrientationEvent; if (!DO || typeof DO.requestPermission === 'function') return; // donde hay que pedir permiso, no se pide: respira sola y listo
    addEventListener('deviceorientation', function (e) {
      if (e.beta == null || e.gamma == null) return; var an = (screen.orientation && screen.orientation.angle) || 0, b = an === 90 ? -e.gamma : an === 270 ? e.gamma : e.beta, g = an === 90 ? e.beta : an === 270 ? -e.beta : e.gamma;
      if (b0 === null || Math.abs(b - b0) > 60 || Math.abs(g - g0) > 60) { b0 = b; g0 = g; } b0 += (b - b0) * .006; g0 += (g - g0) * .006; // el centro es como cada uno lo tiene agarrado
      tx = lim((g - g0) / 15); ty = lim((b - b0) / 15); if (Math.abs(b - bu) + Math.abs(g - gu) > .35) { bu = b; gu = g; uso = performance.now(); }
    }, { passive: true });
  }
  var yo = {
    /** f(x, y, segundos, paso) en cada cuadro, mientras el se ve */
    en: function (el, f) { var o = { f: f, ve: false }; l.push(o); if (el) visto(el, function (si) { o.ve = si; if (si) anda(); }, { rootMargin: '70px' }); return { ve: function (si) { o.ve = si; if (si) anda(); } }; },
    /** por estos milisegundos, todos los cuadros */
    apura: function (ms) { apuro = performance.now() + ms; },
    /** le cuenta a cada pieza de el hacia dónde se inclina: --px y --py, de -1 a 1. Van derecho a la pieza que se mueve, nunca a todo lo de adentro: así el celular no recalcula nada más.
        El canto de luz (--pe) se redibuja, y por eso cambia de a pasos que no se notan. */
    capas: function (el) {
      var u = 9, v = 9, w = 9, i, q = (el.matches('.esc3') ? qs('.bri i', el) : qs('.hu3,.fd,.tt,.cel,.bur,.mira,.aba,.sis,.fil,.lo,.mar,.foil em', el).filter(function (e) { return !e.closest('.tve'); })), c = el.matches('.tz,.app') ? [el] : el.matches('.tres3') ? qs('li', el) : []; if (el.matches('.esc3,.gran')) q.push(el);
      yo.en(el, function (a, b) {
        if (Math.abs(a - u) + Math.abs(b - v) >= .004) { u = a; v = b; var A = a.toFixed(3), B = b.toFixed(3); for (i = 0; i < q.length; i++) { q[i].style.setProperty('--px', A); q[i].style.setProperty('--py', B); } }
        if (c.length && Math.abs(a - w) > .06) { w = a; for (i = 0; i < c.length; i++) c[i].style.setProperty('--pe', a.toFixed(2)); }
      });
    }
  };
  setTimeout(empieza, 0); return yo;
})();

/* Polvo de estrellas detrás de toda la página, a distintas distancias. Cada tanto pasa una fugaz. */
(function () {
  if (CALMA || document.querySelector('main.dia')) return; var c = document.createElement('canvas'), g = c.getContext('2d'), W = 0, H = 0, D = 1, E = [], hal = [], ac = 0, fu = null, pr = 6 + Math.random() * 6, R = Math.random; if (!g) return; c.className = 'polvo'; c.setAttribute('aria-hidden', 'true'); document.body.appendChild(c);
  ['#ffffff', '#a9c8ff', '#ffc792'].forEach(function (t) { var k = document.createElement('canvas'), n = 40; k.width = k.height = n; var q = k.getContext('2d'), r = q.createRadialGradient(n / 2, n / 2, 0, n / 2, n / 2, n / 2); r.addColorStop(0, '#fff'); r.addColorStop(.12, t); r.addColorStop(.36, t + '3a'); r.addColorStop(1, t + '00'); q.fillStyle = r; q.fillRect(0, 0, n, n); hal.push(k); });
  function mide() { D = Math.min(devicePixelRatio || 1, 1.6); W = innerWidth; H = innerHeight; c.width = W * D; c.height = H * D; var n = Math.round(Math.min(230, Math.max(90, W * H / 5200))); while (E.length < n) E.push({ x: R(), y: R(), z: .15 + .85 * R() * R(), f: R() * 6.3, v: .5 + R() * 1.4, c: R() < .62 ? 0 : R() < .7 ? 1 : 2, b: Math.pow(R(), 3) }); E.length = n; }
  var an = 0; mide(); addEventListener('resize', function () { if (innerWidth !== an) { an = innerWidth; mide(); } });
  (Hondo.polvo = Hondo.en(null, function (x, y, T, dt) {
    ac += dt; if (ac < (fu ? .015 : Hondo.quieto ? .06 : .031)) return; var p = ac; ac = 0; g.setTransform(D, 0, 0, D, 0, 0); g.clearRect(0, 0, W, H);
    for (var i = 0; i < E.length; i++) { var s = E[i]; s.x -= p * .0022 * s.z; if (s.x < -.04) s.x += 1.08; var X = s.x * W - x * 34 * s.z, Y = s.y * H - y * 26 * s.z, a = (.28 + .72 * Math.abs(Math.sin(T * s.v * .5 + s.f))) * (.25 + .75 * s.z), t = s.b > .42 ? 5 + 13 * s.b * s.z : 0; g.globalAlpha = a; if (t) g.drawImage(hal[s.c], X - t / 2, Y - t / 2, t, t); else { t = .7 + 1.1 * s.z; g.fillStyle = s.c === 2 ? '#ffd9b4' : '#dfe9ff'; g.fillRect(X, Y, t, t); } }
    pr -= p; if (pr < 0 && !fu) { fu = { x: W * (.25 + R() * .7), y: H * R() * .45, t: 0, a: 2.55 + R() * .35, l: 90 + R() * 110 }; pr = 10 + R() * 12; }
    if (fu) { fu.t += p * 1.5; var q = fu.t, d = q * fu.l * 2.6, cx = Math.cos(fu.a), sy = Math.sin(fu.a), x1 = fu.x + cx * d, y1 = fu.y + sy * d, L = fu.l * Math.sin(Math.min(1, q) * 3.1416), w = g.createLinearGradient(x1, y1, x1 - cx * L, y1 - sy * L); w.addColorStop(0, 'rgba(255,255,255,.95)'); w.addColorStop(.2, 'rgba(190,212,255,.5)'); w.addColorStop(1, 'rgba(150,185,255,0)'); g.globalAlpha = Math.sin(Math.min(1, q) * 3.1416); g.strokeStyle = w; g.lineWidth = 1.7; g.lineCap = 'round'; g.beginPath(); g.moveTo(x1, y1); g.lineTo(x1 - cx * L, y1 - sy * L); g.stroke(); if (q >= 1) fu = null; }
    g.globalAlpha = 1;
  })).ve(true);
})();

/* Los cuadros y las cartas: capas a distinta altura y, con el mouse, se inclinan hacia donde se apunta. */
(function () {
  qs('.esc3,.tz,.app,.tres3,.gran,.hud,.sol3').forEach(Hondo.capas); if (CALMA || !(window.matchMedia && matchMedia('(hover:hover) and (pointer:fine)').matches)) return;
  qs('.mos .tz,.app').forEach(function (e) {
    e.addEventListener('pointermove', function (v) { var r = e.getBoundingClientRect(), a = (v.clientX - r.left) / r.width, b = (v.clientY - r.top) / r.height, m = Math.min(1, 460 / r.width); e.style.setProperty('--ry', ((a - .5) * 9 * m).toFixed(2) + 'deg'); e.style.setProperty('--rx', ((.5 - b) * 7).toFixed(2) + 'deg'); e.style.setProperty('--gx', (a * 100).toFixed(1) + '%'); e.style.setProperty('--gy', (b * 100).toFixed(1) + '%'); });
    e.addEventListener('pointerleave', function () { e.style.setProperty('--ry', '0deg'); e.style.setProperty('--rx', '0deg'); });
  });
})();

/* Videos que son parte del dibujo: mudos, sin fin, y andan solo mientras se ven. */
qs('video[data-vivo]').forEach(function (v) { visto(v, function (si) { if (si && !CALMA) { if (!v.src) v.src = BASE + 'v/' + (v.getAttribute(innerWidth < 1024 ? 'data-vivo' : 'data-vivog') || v.getAttribute('data-vivo')); var q = v.play(); if (q && q.catch) q.catch(function () {}); } else if (!v.paused) v.pause(); }, { rootMargin: '120px' }); });
