/* El cielo: las mismas estrellas forman OrionOS arriba, se sueltan cuando uno baja, corren con el dedo y vuelven a formarlo al final. */
var Cielo = (function () {
  var cv = document.getElementById('cielo'); if (!cv || !cv.getContext) return { tinte: function () {}, estalla: function () {} };
  var c = cv.getContext('2d'), W = 0, H = 0, D = 1, N = 0, NP = 0, sy = 0, sv = 0, va = 0, nace = 0, vivo = true, sucio = true, m0 = null;
  var quieto = window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches, mx = -9999, my = -9999, mfu = 0;
  var X, Y, Z, T, F, OX, OY, VX, VY, L, R, G, P = [null, null], caja = [null, null], tin = ['#eaf1ff', '#78a6ff', '#ffb36b'], hal = [];
  var pal = [document.getElementById('pal1'), document.getElementById('pal2')];
  function lim(v, a, b) { return v < a ? a : v > b ? b : v; }
  function sua(k) { return k * k * (3 - 2 * k); }
  /** un brillo por color, dibujado una sola vez */
  function halos() {
    hal = tin.map(function (t) { var k = document.createElement('canvas'), n = 48; k.width = k.height = n; var x = k.getContext('2d'), g = x.createRadialGradient(n / 2, n / 2, 0, n / 2, n / 2, n / 2); g.addColorStop(0, '#fff'); g.addColorStop(.1, t); g.addColorStop(.34, t + '44'); g.addColorStop(1, t + '00'); x.fillStyle = g; x.fillRect(0, 0, n, n); return k; });
  }
  /** los puntos de la palabra, repartidos parejo adentro de las letras y ordenados de izquierda a derecha */
  function letras(w, h, n) {
    var k = document.createElement('canvas'), e = w > 700 ? 1 : 2; k.width = Math.ceil(w * e); k.height = Math.ceil(h * e); var x = k.getContext('2d', { willReadFrequently: true }), a = '520 ', b = '800 ', f = 'px Orion, system-ui, sans-serif', t = 100;
    x.font = a + t + f; var s1 = x.measureText('Orion').width; x.font = b + t + f; var s2 = x.measureText('OS').width, em = -2.6, tot = s1 + s2 + em * 6; t = Math.min(k.width * .985 / tot * 100, k.height * 1.16); var u = t / 100;
    x.fillStyle = '#fff'; x.textBaseline = 'alphabetic'; var px = (k.width - tot * u) / 2, py = k.height / 2 + t * .355;
    function pone(s, p) { x.font = p + t + f; for (var i = 0; i < s.length; i++) { x.fillText(s[i], px, py); px += x.measureText(s[i]).width + em * u; } } pone('Orion', a); pone('OS', b);
    var d = x.getImageData(0, 0, k.width, k.height).data, ar = 0, i, j; for (i = 3; i < d.length; i += 4) if (d[i] > 120) ar++; if (!ar) return null;
    var paso = Math.max(1, Math.sqrt(ar / n) * .985), q = [], fila = 0; for (j = paso / 2; j < k.height; j += paso) { fila++; for (i = (fila % 2 ? .25 : .75) * paso; i < k.width; i += paso) { var ii = i + (Math.random() - .5) * paso * .7, jj = j + (Math.random() - .5) * paso * .7; if (d[((jj | 0) * k.width + (ii | 0)) * 4 + 3] > 120) q.push([ii / e, jj / e]); } }
    while (q.length > n) q.splice(Math.random() * q.length | 0, 1); var falta = n - q.length, base = q.length; for (i = 0; i < falta && base; i++) { var o = q[Math.random() * base | 0]; q.push([o[0] + (Math.random() - .5) * 1.4, o[1] + (Math.random() - .5) * 1.4]); }
    q.sort(function (a, b) { return a[0] - b[0]; }); var r = new Float32Array(n * 2); for (i = 0; i < n; i++) { r[i * 2] = q[i][0]; r[i * 2 + 1] = q[i][1]; } return r;
  }
  function arma() {
    var w = document.documentElement.clientWidth, h = cv.clientHeight || innerHeight; if (w === W && Math.abs(h - H) < 130 && N) { mide(); return; }
    W = w; H = h; D = Math.min(window.devicePixelRatio || 1, W > 900 ? 1.5 : 2); cv.width = W * D; cv.height = H * D; c.setTransform(D, 0, 0, D, 0, 0);
    NP = Math.round(lim(W * 2.9, 1150, 3400)); N = NP + Math.round(lim(W * H / 5200, 110, 330)); X = new Float32Array(N); Y = new Float32Array(N); Z = new Float32Array(N); T = new Float32Array(N); F = new Float32Array(N); L = new Float32Array(N); OX = new Float32Array(N); OY = new Float32Array(N); VX = new Float32Array(N); VY = new Float32Array(N); R = new Uint8Array(N); G = new Uint8Array(N);
    var xs = []; for (var i = 0; i < NP; i++) xs.push(Math.random()); xs.sort(function (a, b) { return a - b; });
    for (i = 0; i < N; i++) { X[i] = i < NP ? lim(xs[i] + (Math.random() - .5) * .16, 0, 1) : Math.random(); Y[i] = Math.random(); Z[i] = .18 + Math.pow(Math.random(), 2.2) * .82; T[i] = .55 + Math.random() * .62 + (Math.random() < .05 ? .7 : 0); F[i] = Math.random() * 6.283; L[i] = (i < NP ? i / NP * .5 : 0) + Math.random() * .5; var r = Math.random(); R[i] = r < .035 ? 2 : r < .32 ? 1 : 0; G[i] = Math.random() < (i < NP ? .035 : .12) ? 1 : 0; }
    P = [null, null]; mide(); sucio = true;
  }
  function mide() {
    pal.forEach(function (e, k) { if (!e) return; var r = e.getBoundingClientRect(), y = window.pageYOffset; var w = Math.round(r.width), h = Math.round(r.height); if (!P[k] || !caja[k] || caja[k].w !== w || caja[k].h !== h) P[k] = letras(w, h, NP); caja[k] = { x: r.left, y: r.top + (k === 0 && m0 !== null ? -m0 : y), w: w, h: h }; });
  }
  /** cuanto esta formada cada palabra: 1 formada, 0 suelta */
  function forma(k) {
    var b = caja[k]; if (!b || !P[k]) return 0; if (k === 0) return lim(1 - (sy - b.y * .1) / (H * .5), 0, 1) * nace; return lim((sy + H - b.y - b.h * .34) / (H * .4), 0, 1);
  }
  /** cuanto se corrio la palabra: la de arriba va dentro de una escena que se queda quieta */
  function corre(k) { return k === 0 && m0 !== null ? m0 : -sy; }
  function pinta(t) {
    var f0 = forma(0), f1 = forma(1), k = f1 > f0 ? 1 : 0, f = Math.max(f0, f1), b = caja[k], p = P[k], i, a, x, y, s, est = lim(Math.abs(va) * .5, 0, 46), luz = b ? ((t * .00021) % 1.9 - .4) * b.w : 0, cerca = Date.now() - mfu < 2600, co = corre(k), rad = W > 700 ? 104 : 66, tam = W > 900 ? 1.72 : 1.32;
    c.clearRect(0, 0, W, H);
    for (var col = 0; col < 3; col++) {
      c.fillStyle = tin[col];
      for (i = 0; i < N; i++) {
        if (R[i] !== col) continue; a = 0; if (f > 0 && i < NP && p) { a = sua(lim((f * 1.5 - L[i] * .5), 0, 1)); }
        var ly = Y[i] * (H + 60) - (sy * Z[i] * .34) % (H + 60); if (ly < -30) ly += H + 60; x = X[i] * W + Math.sin(t * .00009 + F[i]) * 9 * Z[i]; y = ly - 30;
        if (a > 0) {
          var tx = b.x + p[i * 2], ty = b.y + co + p[i * 2 + 1], g = a * (1 - a) * 4; x += (tx - x) * a + Math.sin(F[i] * 3 + a * 5) * 34 * g; y += (ty - y) * a + Math.cos(F[i] * 2 + a * 4) * 26 * g;
          if (cerca) { var dx = x + OX[i] - mx, dy = y + OY[i] - my, dd = dx * dx + dy * dy; if (dd < rad * rad) { var q = Math.sqrt(dd) || 1, u = (1 - q / rad) * 2.1; VX[i] += dx / q * u; VY[i] += dy / q * u; } }
          if (OX[i] || VX[i] || OY[i] || VY[i]) { VX[i] = (VX[i] - OX[i] * .045) * .87; VY[i] = (VY[i] - OY[i] * .045) * .87; OX[i] += VX[i]; OY[i] += VY[i]; if (Math.abs(OX[i]) + Math.abs(OY[i]) + Math.abs(VX[i]) + Math.abs(VY[i]) < .04) OX[i] = OY[i] = VX[i] = VY[i] = 0; x += OX[i]; y += OY[i]; }
        }
        if (y < -40 || y > H + 40) continue;
        s = T[i] * (a > .5 ? tam : .62 + Z[i] * .75); var tw = .5 + .5 * Math.sin(t * .0011 * (.6 + Z[i]) + F[i] * 7), al = a > 0 ? .74 + .26 * tw : 0; al = al * a + (1 - a) * (.2 + .62 * Z[i] * (.45 + .55 * tw)); if (i < NP && a < .5) al *= .34 + Z[i] * .62;
        if (a > .6) { var o = (x - b.x - luz) / (b.w * .085); if (o > -2 && o < 2) { var br = Math.exp(-o * o); al = Math.min(1, al + br * .6); s *= 1 + br * .55; } }
        c.globalAlpha = al; if (G[i]) { var hh = s * (a > .5 ? 7.6 : 8.4); c.drawImage(hal[col], x - hh / 2, y - hh / 2, hh, hh); }
        else if (est > 1.4 && a < .7) c.fillRect(x - s / 2, y - est * Z[i] / 2, s * .9, s + est * Z[i]); else c.fillRect(x - s / 2, y - s / 2, s, s);
      }
    }
    c.globalAlpha = 1;
  }
  var t0 = 0, ult = 0;
  function cuadro(t) {
    if (!vivo) return; requestAnimationFrame(cuadro); var y = window.pageYOffset; sv = y - sy; sy = y; va += (sv - va) * .22; if (!t0) t0 = t; if (nace < 1) nace = quieto ? 1 : sua(lim((t - t0 - 120) / 1900, 0, 1));
    var movido = Math.abs(va) > .3 || nace < 1 || forma(0) > 0 || forma(1) > 0; if (!movido && t - ult < 40) return; if (quieto && !sucio && Math.abs(sv) < .5) return; ult = t; sucio = false; pinta(quieto ? 4000 : t);
  }
  function mueve(x, y) { mx = x; my = y; mfu = Date.now(); }
  addEventListener('pointermove', function (e) { mueve(e.clientX, e.clientY); }, { passive: true }); addEventListener('touchmove', function (e) { var q = e.touches[0]; if (q) mueve(q.clientX, q.clientY); }, { passive: true });
  function estalla(x, y) { if (quieto) return; var f1 = forma(1), k = f1 > forma(0) ? 1 : 0, b = caja[k], p = P[k]; if (!p) return; for (var i = 0; i < NP; i++) { var dx = b.x + p[i * 2] - x, dy = b.y + corre(k) + p[i * 2 + 1] - y, q = Math.sqrt(dx * dx + dy * dy) || 1, u = Math.max(0, 1 - q / (b.w * .62)) * (15 + Math.random() * 17); VX[i] += dx / q * u; VY[i] += dy / q * u; } }
  pal.forEach(function (e) { if (e) e.addEventListener('click', function (v) { estalla(v.clientX, v.clientY); }); });
  document.addEventListener('visibilitychange', function () { var si = !document.hidden; if (si && !vivo) { vivo = true; requestAnimationFrame(cuadro); } else if (!si) vivo = false; });
  var re = 0; addEventListener('resize', function () { clearTimeout(re); re = setTimeout(arma, 140); }); addEventListener('load', function () { setTimeout(mide, 300); });
  if (window.ResizeObserver) new ResizeObserver(function () { clearTimeout(re); re = setTimeout(mide, 120); }).observe(document.body);
  halos(); var li = document.fonts && document.fonts.load ? Promise.all([document.fonts.load('520 100px Orion', 'Orion'), document.fonts.load('800 100px Orion', 'OS')]) : Promise.resolve(); var ya = false; function va1() { if (ya) return; ya = true; arma(); requestAnimationFrame(cuadro); } li.then(va1, va1); setTimeout(va1, 2500);
  return { tinte: function (a, b) { tin = [tin[0], a, b || tin[2]]; halos(); sucio = true; }, estalla: estalla, mide: mide, mueve0: function (y) { m0 = y; } };
})();
