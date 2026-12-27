/* arranque: si habia algo a medio hacer, sigue de ahi */
(function () {
  var u = estado.ultimo; if (u && estado.conectada) { if (u.t === 'avance') { ir('instalando', 'sigue'); return N.lista(); } if (u.t === 'instalado') { ir('paso7'); return N.lista(); } if (u.t === 'inicio') { ir('prueba'); return N.lista(); } if (u.t === 'volvio') { ir('volvio'); return N.lista(); } } N.olvida(); var k = N.lee('paso').split('|'); if (k[0] === 'llaves' && Date.now() - k[2] < 7200000) { E.vio = 1; E.llega7 = k[3]; ir('llaves', k[1] || undefined); return N.lista(); } ir('hola'); N.lista();
})();
