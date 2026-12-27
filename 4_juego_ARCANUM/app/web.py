"""mete los datos de los 33 magos y sus sellos en la pagina del mando; arma la hoja de dibujos (la misma que usa la TV)"""
import json,re,sys; sys.path.insert(0,'/orion/juego/datos'); from magos import M; import cv2,numpy as np
D='/orion/juego/app/'; d=json.load(open(D+'crudo/mando.json',encoding='utf8')); t=open(D+'mando.html',encoding='utf8').read(); assert '/*DATOS*/null' in t
s=open(D+'src/arcanum/Marcador.java',encoding='utf8').read(); IH=json.loads(re.search(r'int\[\]\[\] IH=(\{.*?\}\});',s).group(1).replace('{','[').replace('}',']'))
for q in M:
    e=d['m'][q['n']-1]; assert e['n']==q['nombre']; e['h']=[q['h1'][0],q['h2'][0],q['h3'][0]]; e['k']=IH[q['n']]; e['u']=q['uno'][0]; e.pop('t',None); e.pop('i',None)
open(D+'datos/mando.html','w',encoding='utf8').write(t.replace('/*DATOS*/null',json.dumps(d,ensure_ascii=False,separators=(',',':'))))
a=cv2.imread('/tmp/formas.png')
if a is not None:
    g=cv2.resize(a.max(2),(640,640),interpolation=cv2.INTER_AREA); cv2.imwrite(D+'datos/i.webp',np.dstack([np.full_like(g,255)]*3+[g]),[cv2.IMWRITE_WEBP_QUALITY,88])
print('mando.html listo')
