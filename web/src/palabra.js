/* OrionOS escrito con estrellas: arriba en el inicio y en el pie de todas las páginas. Cada palabra vive en su lienzo, se arma una vez y se mueve solo mientras se ve. */
var Palabras = (function () {
  var quieto = window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches, tin = ['#eaf1ff', '#78a6ff', '#ffb36b'], hal = [], todas = [], tapada = false, MX = 16, MY = 34;
  function lim(v, a, b) { return v < a ? a : v > b ? b : v; } function sua(k) { return k * k * (3 - 2 * k); }
  function halos() { hal = tin.map(function (t) { var k = document.createElement('canvas'), n = 48; k.width = k.height = n; var x = k.getContext('2d'), g = x.createRadialGradient(n / 2, n / 2, 0, n / 2, n / 2, n / 2); g.addColorStop(0, '#fff'); g.addColorStop(.1, t); g.addColorStop(.34, t + '44'); g.addColorStop(1, t + '00'); x.fillStyle = g; x.fillRect(0, 0, n, n); return k; }); }
  /** los puntos de la palabra, repartidos parejo adentro de las letras y ordenados de izquierda a derecha */
  function letras(w, h, n) {
    var k = document.createElement('canvas'), e = w > 700 ? 1 : 2; k.width = Math.ceil(w * e); k.height = Math.ceil(h * e); var x = k.getContext('2d', { willReadFrequently: true }), a = '520 ', b = '800 ', f = 'px Orion, system-ui, sans-serif', t = 100;
    x.font = a + t + f; var s1 = x.measureText('Orion').width; x.font = b + t + f; var s2 = x.measureText('OS').width, em = -2.6, tot = s1 + s2 + em * 6; t = Math.min(k.width * .985 / tot * 100, k.height * 1.2); var u = t / 100, an = tot * u;
    x.fillStyle = '#fff'; x.textBaseline = 'alphabetic'; var px = k.width / e > an / e + 40 && h < 150 ? 4 * e : (k.width - an) / 2, py = k.height / 2 + t * .355;
    function pone(s, p) { x.font = p + t + f; for (var i = 0; i < s.length; i++) { x.fillText(s[i], px, py); px += x.measureText(s[i]).width + em * u; } } pone('Orion', a); pone('OS', b);
    var d = x.getImageData(0, 0, k.width, k.height).data, ar = 0, i, j; for (i = 3; i < d.length; i += 4) if (d[i] > 120) ar++; if (!ar) return null;
    var paso = Math.max(1, Math.sqrt(ar / n) * .985), q = [], fila = 0; for (j = paso / 2; j < k.height; j += paso) { fila++; for (i = (fila % 2 ? .25 : .75) * paso; i < k.width; i += paso) { var ii = i + (Math.random() - .5) * paso * .7, jj = j + (Math.random() - .5) * paso * .7; if (d[((jj | 0) * k.width + (ii | 0)) * 4 + 3] > 120) q.push([ii / e, jj / e]); } }
    while (q.length > n) q.splice(Math.random() * q.length | 0, 1); var base = q.length, falta = n - base; for (i = 0; i < falta && base; i++) { var o = q[Math.random() * base | 0]; q.push([o[0] + (Math.random() - .5) * 1.4, o[1] + (Math.random() - .5) * 1.4]); }
    q.sort(function (a, b) { return a[0] - b[0]; }); return q;
  }
  function Una(caja, umbral) {
    var cv = caja.querySelector('canvas'), c = cv && cv.getContext('2d'); if (!c) return; var W = 0, H = 0, w = 0, h = 0, l = [], ve = false, u0 = 0, t0 = 0, na = 0, raf = 0, ult = 0, mx = -999, my = -999, mf = 0, mueve = false;
    function arma() {
      var a = caja.clientWidth, b = caja.clientHeight; if (!a || (a === w && b === h)) return; w = a; h = b; W = w + MX * 2; H = h + MY * 2; var D = Math.min(window.devicePixelRatio || 1, W > 900 ? 1.5 : 2.4); cv.width = W * D; cv.height = H * D; c.setTransform(D, 0, 0, D, 0, 0);
      var n = Math.round(lim(w * 3, 950, 3200)), q = letras(w, h, n); if (!q) return; var k = w > 900 ? 1.72 : w > 460 ? 1.5 : 1.26;
      l = q.map(function (p, i) { var r = Math.random(); return { x: p[0] + MX, y: p[1] + MY, a: Math.random() * W, b: Math.random() * H, s: (.55 + Math.random() * .62 + (Math.random() < .05 ? .7 : 0)) * k, f: Math.random() * 6.283, d: i / n * .45 + Math.random() * .3, c: r < .035 ? 2 : r < .32 ? 1 : 0, g: Math.random() < .04, ox: 0, oy: 0, vx: 0, vy: 0 }; }); l.sort(function (a, b) { return a.c - b.c; }); if (raf === 0) pinta(performance.now());
    }
    function pinta(t) {
      c.clearRect(0, 0, W, H); if (ve && !t0) t0 = t; na = quieto ? 1 : t0 ? lim((t - t0) / 1700, 0, 1) : 0; if (!na) return; var luz = ((t * .00019) % 1.9 - .4) * w, cerca = Date.now() - mf < 2400, rad = W > 700 ? 104 : 62, col = -1; mueve = na < 1;
      for (var i = 0; i < l.length; i++) {
        var p = l[i], a = sua(lim(na * 1.75 - p.d, 0, 1)); if (!a) continue; if (p.c !== col) { col = p.c; c.fillStyle = tin[col]; } var x = p.x, y = p.y; if (a < 1) { x = p.a + (p.x - p.a) * a; y = p.b + (p.y - p.b) * a; }
        if (cerca) { var dx = x + p.ox - mx, dy = y + p.oy - my, dd = dx * dx + dy * dy; if (dd < rad * rad) { var q = Math.sqrt(dd) || 1, u = (1 - q / rad) * 2.1; p.vx += dx / q * u; p.vy += dy / q * u; } }
        if (p.ox || p.vx || p.oy || p.vy) { mueve = true; p.vx = (p.vx - p.ox * .045) * .87; p.vy = (p.vy - p.oy * .045) * .87; p.ox += p.vx; p.oy += p.vy; if (Math.abs(p.ox) + Math.abs(p.oy) + Math.abs(p.vx) + Math.abs(p.vy) < .04) p.ox = p.oy = p.vx = p.vy = 0; x += p.ox; y += p.oy; }
        var tw = .5 + .5 * Math.sin(t * .0011 + p.f * 7), al = (.76 + .24 * tw) * a, s = p.s, o = (x - MX - luz) / (w * .085); if (o > -2 && o < 2) { var br = Math.exp(-o * o); al = Math.min(1, al + br * .5); s *= 1 + br * .5; }
        c.globalAlpha = al; if (p.g) { var z = s * 7.6; c.drawImage(hal[col], x - z / 2, y - z / 2, z, z); } else c.fillRect(x - s / 2, y - s / 2, s, s);
      } c.globalAlpha = 1;
    }
    function cuadro(t) { raf = 0; if (!ve || tapada || document.hidden) return; if (!mueve && t - ult < 38) { raf = requestAnimationFrame(cuadro); return; } ult = t; pinta(quieto ? 4000 : t); if (!quieto) raf = requestAnimationFrame(cuadro); }
    function anda() { if (!raf && ve) raf = requestAnimationFrame(cuadro); }
    function toca(e, golpe) { var r = caja.getBoundingClientRect(); mx = e.clientX - r.left + MX; my = e.clientY - r.top + MY; mf = Date.now(); if (golpe && !quieto) l.forEach(function (p) { var dx = p.x - mx, dy = p.y - my, q = Math.sqrt(dx * dx + dy * dy) || 1, u = Math.max(0, 1 - q / (w * .55)) * (13 + Math.random() * 15); p.vx += dx / q * u; p.vy += dy / q * u; }); mueve = true; anda(); }
    caja.addEventListener('pointermove', toca, { passive: true }); caja.addEventListener('click', function (e) { toca(e, true); });
    if (window.IntersectionObserver) new IntersectionObserver(function (q) { ve = q[q.length - 1].isIntersecting; anda(); }, { threshold: umbral || 0 }).observe(caja); else ve = true;
    if (window.ResizeObserver) new ResizeObserver(function () { clearTimeout(u0); u0 = setTimeout(arma, w ? 130 : 0); }).observe(caja); document.addEventListener('visibilitychange', anda); arma(); anda(); return { pinta: function () { if (!raf) anda(); } };
  }
  halos(); var li = document.fonts && document.fonts.load ? Promise.all([document.fonts.load('520 100px Orion', 'Orion'), document.fonts.load('800 100px Orion', 'OS')]) : Promise.resolve(), ya = false;
  function va() { if (ya) return; ya = true; [['pal1', 0], ['pal2', .35]].forEach(function (x) { var e = document.getElementById(x[0]); if (e) todas.push(Una(e, x[1])); }); } li.then(va, va); setTimeout(va, 2500);
  return { tapa: function (si) { tapada = si; if (!si) todas.forEach(function (u) { if (u) u.pinta(); }); }, tinte: function (a, b) { tin = [tin[0], a, b || tin[2]]; halos(); } };
})();
