"""datos/magos.py + textos2.py -> app/datos/magos.txt (19 campos por mago)"""
import sys; sys.path.insert(0,'/orion/juego/datos'); from magos import M
o=[]
for q in M:
    f=[q['nombre'],q['titulo'],q['magia'],q['h1'][0],q['h2'][0],q['h3'][0],q['sello'][0],q['forma'][0],q['lore'],q['desea'],q['pasiva'][0],q['pasiva'][1],q['h1'][1],q['h2'][1],q['h3'][1],q['sello'][1],q['forma'][1],q['uno'][0],q['uno'][1]]
    assert not any('|' in x or '\n' in x for x in f); o.append('|'.join(f))
open('/orion/juego/app/datos/magos.txt','w').write('\n'.join(o)+'\n'); print(len(o),'magos',sum(map(len,o)))
