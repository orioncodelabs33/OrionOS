/* El inicio: la tele que gira y cuenta, el mapa del cielo, la huella y los celulares. */
(function () {
  var S = $('inicio'), E = $('esc'); if (!S || !E) return; var tx = $('htx'), d3 = $('dosd'), g = qs('.gir', d3)[0], fr = qs('.fras p', E), bu = qs('.burs p', E), so = $('soni'), tv = $('tv1'), baj = qs('.baj', E)[0], W = 0, H = 0, wc = 0, m = {}, cur = -1, son = false, q = 0, qq = 0, mx = 0, my = 0, ax = 0, ay = 0, vivo = true, base = '', t2 = [];
  tv.insertAdjacentHTML('beforeend', '<i class="can"></i><i class="cab1"></i><i class="bri"></i>');
  function lim(v, a, b) { return v < a ? a : v > b ? b : v; } function sua(k) { return k * k * (3 - 2 * k); } function mz(a, b, k) { return a + (b - a) * k; }
  function mide() {
    W = document.documentElement.clientWidth; H = E.clientHeight; var movil = W <= 900; wc = movil ? Math.min(W * .955, H * .6 * 16 / 9) : Math.min(W * .8, H * .6 * 16 / 9); d3.style.width = wc + 'px'; var hc = wc * 9 / 16; tx.style.transform = ''; var b = tx.offsetTop + tx.offsetHeight;
    if (movil) { var wh = Math.min(W * 1.02, (H - b - 30) * 16 / 9 * .8); wh = Math.max(wh, W * .72); m = { w0: wh, x0: W * .465, y0: b + (H - b) * .5 - 4, y1: H * .475, ry: -23, rx: 4 }; }
    else m = { w0: Math.min(W * .485, H * .84), x0: W * .7, y0: H * .57, y1: H * .43, ry: -26, rx: 4 }; pinta();
  }
  function pinta() {
    var k = sua(lim(q / .82, 0, 1)), s = mz(m.w0 / wc, 1, k), x = mz(m.x0, W / 2, k), y = mz(m.y0, m.y1, k); d3.style.transform = 'translate3d(' + (x - wc / 2).toFixed(1) + 'px,' + (y - wc * 9 / 32).toFixed(1) + 'px,0) scale(' + s.toFixed(4) + ')';
    g.style.transform = 'rotateY(' + (mz(m.ry, 0, k) + ax * 5 * (1 - k * .55)).toFixed(2) + 'deg) rotateX(' + (mz(m.rx, 0, k) - ay * 3.4 * (1 - k * .55)).toFixed(2) + 'deg)'; g.style.setProperty('--fo', lim(1 - k * 1.7, 0, 1).toFixed(3)); g.style.setProperty('--fl', (Math.sin(performance.now() * .0011) * 7 + k * 70).toFixed(1) + 'px'); g.style.setProperty('--bri', (1 - k * .65).toFixed(2));
    var o = lim(1 - q / .5, 0, 1); tx.style.opacity = o; tx.style.transform = 'translate3d(0,' + (-q * H * .24).toFixed(1) + 'px,0)'; tx.style.visibility = o < .02 ? 'hidden' : ''; if (baj) baj.style.opacity = q < .06 ? 1 : 0; Cielo.mueve0 && Cielo.mueve0(-q * H * .24);
    var c = q < .8 ? -1 : q < 1.42 ? 0 : q < 2 ? 1 : 2; if (c !== cur) toma(c);
  }
  /** lo que pasa en la tele en cada parte */
  function toma(c) {
    cur = c; t2.forEach(clearTimeout); t2 = []; fr.forEach(function (p, i) { p.classList.toggle('on', i === c); }); bu.forEach(function (p) { p.classList.remove('on'); }); so.classList.toggle('ve', c === 0 || c === 1); $('pf').classList.toggle('on', c === 1); var T = TV1; if (!T) return; var mio = document.documentElement.getAttribute('data-tema') || 'orion'; if (base && c !== 1) { T.tema(mio); base = ''; }
    if (c === 0) T.video(son ? 'encendido.mp4' : 'encendido_s.mp4', { son: son, fin: function () { T.video(null); } }); else if (c === 2) T.video('viaje_s.mp4', { loop: true }); else T.video(null);
    if (c === 1) { base = mio; t2.push(setTimeout(function () { bu[0].classList.add('on'); }, 260), setTimeout(function () { T.tema('bosque'); bu[1].classList.add('on'); if (son) { var a = toma.a || (toma.a = new Audio(BASE + 'v/o_fondo_listo.mp3')); a.currentTime = 0; Sonidos.solo(a); a.play().catch(function () {}); } }, 1500)); }
  }
  so.onclick = function () { son = !son; so.setAttribute('aria-pressed', son); so.innerHTML = ic(son ? 'f-speaker-high' : 'f-speaker-slash') + '<span>' + (son ? 'Sin sonido' : 'Con sonido') + '</span>'; var c = cur; cur = -9; toma(c); if (!son && toma.a) toma.a.pause(); };
  function paso() { if (!vivo) return; requestAnimationFrame(paso); var y = lim(pageYOffset / H, 0, 9), r = S.offsetHeight / H; if (y > r) return; var n = q + (y - q) * .16; if (Math.abs(y - n) < .0006) n = y; var bx = ax + (mx - ax) * .07, by = ay + (my - ay) * .07, mov = n !== q || Math.abs(bx - ax) + Math.abs(by - ay) > .0008 || q < .5; q = n; ax = bx; ay = by; if (mov) pinta(); }
  if (matchMedia('(hover:hover)').matches && !CALMA) addEventListener('pointermove', function (e) { mx = e.clientX / innerWidth - .5; my = e.clientY / innerHeight - .5; }, { passive: true });
  mide(); var re = 0, w0 = W; addEventListener('resize', function () { clearTimeout(re); re = setTimeout(function () { if (document.documentElement.clientWidth !== w0 || Math.abs(E.clientHeight - H) > 90) { w0 = document.documentElement.clientWidth; mide(); } }, 120); }); addEventListener('load', mide); if (document.fonts && document.fonts.ready) document.fonts.ready.then(mide);
  document.addEventListener('visibilitychange', function () { var si = !document.hidden; if (si && !vivo) { vivo = true; paso(); } else if (!si) vivo = false; }); if (CALMA) { q = 0; pinta(); } else requestAnimationFrame(paso);
})();

/* ---- los videos cortos corren solo cuando se ven ---- */
qs('video[data-v]').forEach(function (v) { visto(v, function (si) { if (si) { if (!v.src) v.src = BASE + 'v/' + v.getAttribute('data-v'); var p = v.play(); if (p && p.catch) p.catch(function () {}); } else v.pause(); }, { threshold: .35 }); });
qs('.dact').forEach(function (e) { visto(e, function (si) { if (si) e.classList.add('ve'); }, { threshold: .3 }); });

/* ---- el mapa del cielo: cada estrella abre una vista ---- */
(function () {
  var M = $('cielo2'), V = $('visor'); if (!M) return; var st = qs('.st', M), k = -1, solo = true, tm = 0, tt = null, ti = 0, n = 0, ve = false;
  function img(u) { return '<span class="im" style="background-image:url(' + BASE + 'i/' + u + '.webp)"></span>'; }
  var X = { orion: ['Orión', 'Pídale algo y lo hace en la tele.', '<span class="im" style="background-image:url(' + BASE + 'i/espacio.webp);opacity:.5"></span><span class="im gi" style="background-image:url(' + BASE + 'i/ojo.webp)"></span>'], temas: ['Temas', 'Diez listos, o el que usted invente.', ''], funciones: ['Lo que hace', 'Siete poderes, contados en video.', '<span class="im" style="background-image:url(' + BASE + 'i/p_todo.webp);background-position:50% 27%"></span>'], teles: ['¿Anda en su tele?', 'Elija la que más se parece.', ''], control: ['El control', 'Flechas, cursor, teclado y voz.', ['r_control', 'r_orion', 'r_tele'].map(function (r) { return '<img class="ab1x" alt="" src="' + BASE + 'i/' + r + '.webp">'; }).join('')], arcanum: ['ARCANUM', '33 magos, y el celular de mando.', img('arcanum')], manual: ['El manual', 'Todo, paso a paso.', img('m_centro')] };
  function va(i, y) {
    if (i === k) return; k = i; var b = st[i], id = b.getAttribute('data-s'), x = X[id]; st.forEach(function (s, j) { s.classList.toggle('on', j === i); s.setAttribute('aria-pressed', j === i); }); clearInterval(ti); if (tt) { tt.tira(); tt = null; }
    var a = document.createElement('a'); a.className = 'ce1'; a.href = BASE + b.getAttribute('data-h'); a.innerHTML = '<span class="vv1">' + x[2] + '</span><span class="tx1"><span><b>' + x[0] + '</b><small>' + x[1] + '</small></span><span class="fle">' + ic('b-arrow-right') + '</span></span>'; V.appendChild(a); var h = a.firstChild;
    if (id === 'temas') { n = 0; var pone = function () { n = n % 5 + 1; var s = document.createElement('span'); s.className = 'im'; s.style.cssText = 'background-image:url(' + BASE + 'i/m_tema' + n + '.webp);background-position:0 0;opacity:0;transition:opacity .6s'; h.appendChild(s); void s.offsetWidth; s.style.opacity = 1; if (h.children.length > 2) h.removeChild(h.firstChild); }; pone(); ti = setInterval(pone, 1300); }
    if (id === 'teles' && typeof tele === 'function') { var d = document.createElement('div'); h.appendChild(d); tt = tele(d, ['google', 'fire', 'box', 'android'][Math.random() * 4 | 0], 0, {}); tt.anda(true); setTimeout(function () { if (tt) tt.mide(); }, 60); }
    void a.offsetWidth; a.classList.add('on'); var v = V.querySelectorAll('.ce1'); if (v.length > 1) { var o = v[v.length - 2]; o.classList.remove('on'); setTimeout(function () { if (o.parentNode) o.parentNode.removeChild(o); }, 620); }
    if (y) { solo = false; clearTimeout(tm); if (innerWidth < 860) { var r = V.getBoundingClientRect(); if (r.bottom > innerHeight - 10) scrollBy({ top: Math.min(r.bottom - innerHeight + 24, 420), behavior: CALMA ? 'auto' : 'smooth' }); } }
  }
  function sigue() { clearTimeout(tm); if (!solo || !ve) return; tm = setTimeout(function () { va((k + 1) % st.length); sigue(); }, 3400); }
  st.forEach(function (b, i) { b.onclick = function () { if (i === k && !solo) { location.href = BASE + b.getAttribute('data-h'); return; } va(i, true); }; }); va(0); visto(M, function (si) { ve = si; if (si && !CALMA) sigue(); else clearTimeout(tm); }, { threshold: .3 });
})();
