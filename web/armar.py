#!/usr/bin/env python3
"""armar.py : junta la web de src/ en publicada/. Las imagenes, los videos y las voces ya armados estan en la rama gh-pages: copielos ahi antes"""
import re,json,os,subprocess,shutil,html,sys
AQ=os.path.dirname(os.path.abspath(__file__))+'/'; RA=os.path.dirname(os.path.dirname(AQ))+'/'; S=AQ+'src/'; O=AQ+'publicada/'; PH=RA+'herramientas/iconos/'
ESTRICTO='borrador' not in sys.argv
WEB='https://orioncodelabs33.github.io/OrionOS/'; GH='https://github.com/orioncodelabs33/OrionOS'
V=json.load(open(AQ+'versiones.json'))
L=lambda f:open(S+f,encoding='utf-8').read()
APK=GH+'/releases/latest/download/OrionOS-Instalador.apk'
def qr(t):
    import qrcode
    q=qrcode.QRCode(error_correction=qrcode.constants.ERROR_CORRECT_M,border=0); q.add_data(t); q.make(fit=True); m=q.get_matrix(); n=len(m)
    return '<svg viewBox="0 0 %d %d" shape-rendering="crispEdges" aria-hidden="true"><path fill="#0b0d18" d="%s"/></svg>'%(n,n,''.join('M%d %dh1v1h-1z'%(x,y) for y in range(n) for x in range(n) if m[y][x]))
# ---- datos que salen de las propias aplicaciones
node='''const fs=require('fs');const A='''+json.dumps(RA+'3_instalador/web/')+''';global.I=(n,c)=>'';global.FLE='';global.FOCOS={};global.P={};global.bot=()=>'';
const v=require('vm');const x=v.createContext({I:()=>'',FLE:'',FOCOS:{},P:{},document:{},window:{},N:{},E:{},ca:l=>l.join(', '),console});
function corre(f,fin){let s=fs.readFileSync(A+f,'utf8');if(fin)s=s.slice(0,s.indexOf(fin));v.runInContext(s,x);}
v.runInContext("function chips(l){return '<span class=\\"chs\\">'+l.map(function(x){return '<i>'+x+'</i>';}).join('')+'</span>';}",x);
corre('7_hace.js','/** una pantalla con el video a la vista');corre('4_manual.js','/** lugar de cada parte en la pantalla real');corre('8_llaves.js','/** modo:');
let f=fs.readFileSync(A+'2_flujo.js','utf8');v.runInContext(f.slice(f.indexOf('var PER = '),f.indexOf('];',f.indexOf('var PER = '))+2),x);
console.log(JSON.stringify({hace:x.HACE,cap:x.CAP,lla:x.LLA,ayl:x.AYL,per:x.PER}));'''
D=json.loads(subprocess.run(['node','-e',node],capture_output=True,text=True,check=True).stdout)
temas=json.load(open(RA+'1_launcher/assets/ia/temas.json')); ori=json.load(open(AQ+'orion.json')); cielo=dict(stars=[dict(x=s['x'],y=s['y'],m=s['m'],c=s['c']) for s in ori['stars']],lines=ori['lines'])
def per(l): return ''.join('<div><dt>%s</dt><dd>%s</dd></div>'%(a,b) for a,b in l)
PERT=per([(p[1],p[2]) for p in D['per']])
PERI=per([('Red y Wi-Fi','Para encontrar su tele en la casa y hablar con ella.'),('Vibrar','Para avisarle cuando un paso terminó.'),('Seguir andando en segundo plano','Para no cortar la copia si usted mira otra aplicación.')])
PERR=per([('Red y Wi-Fi','Para encontrar la tele y mandarle lo que usted toca.'),('Micrófono','Para hablarle a Orión. Se usa solo mientras usted lo mantiene prendido.'),('Mostrarse sobre otras aplicaciones','Solo si prende la esfera flotante, Orión a mano.'),('Notificaciones','Para la barra fija de Orión a mano, si la prende.'),('Vibrar','Para sentir cada tecla.')])
ES='<svg class="es" viewBox="0 0 34 34" fill="currentColor" aria-hidden="true"><path d="M17 1Q19 15 33 17 19 19 17 33 15 19 1 17 15 15 17 1Z"/></svg>'
def usted(t): return t
for h in D['hace']: h['s']=h['s'].replace('Un inicio sin publicidad y un DNS que filtra','Su pantalla sin publicidad, y un DNS que filtra')
PARTES=''.join('<div class="parte" data-s="%s" style="--pc:%s"><button aria-expanded="false">%s<span><b>%s</b><small>%s</small></span><span class="ir">{{i:b-play}}</span></button><div class="barra"><i></i></div><div class="det"><div><ul>%s</ul></div></div></div>'%(h['de'],h['c'],ES,h['t'],h['s'],''.join('<li>%s</li>'%x for x in h['d'])) for h in D['hace'])
def fondo(t):
    e=t['e']
    if not e: return 'url({{B}}i/espacio.webp) center/220%%'.replace('%%','%'),'#78A6FF'
    return ('linear-gradient(%ddeg,%s,%s)'%(e.get('angulo',180),e['c1'],e.get('c2',e['c1'])) if e['fondo']!='liso' else e['c1']),e['acento']
TEMASB=''.join('<button data-t="%s"><i style="background:%s;--m:%s"></i>%s</button>'%(t['id'],*fondo(t),t['n']) for t in temas)
PASOS=''.join('<li%s><button><b>%s</b><span></span><p>%s</p></button></li>'%(' class="on"' if i==0 else '',a,b) for i,(a,b) in enumerate([('El mismo Wi-Fi','La tele y el celular tienen que estar en la misma red.'),('Configuración','En la pantalla principal de la tele, suba con las flechas hasta el engranaje.'),('El menú oculto','Entre en Sistema, después en Acerca de, y toque siete veces en Compilación.'),('El permiso','Vuelva a Sistema y entre en el menú nuevo: Opciones para desarrolladores.'),('El código','La tele muestra seis números. Escríbalos en el celular, y ya se conocen.'),('Le toca a Orión','Revisa que su tele sea compatible, guarda cómo estaba y copia OrionOS.'),('El botón Inicio','Apriete la casita del control. Si en 60 segundos no confirma, vuelve todo atrás solo.')])).replace('<span></span><p>','<p>').replace('<button><b>','<button><span><b>').replace('</p></button>','</p></span></button>')
HUELLAS=''.join('<li><b>%s %s</b> <span>%s</span><code>%s</code><button data-copia="%s">Copiar</button></li>'%(a['n'],a['v'],a['p'],a['h'],a['h']) for a in V['apks'])
def acor(l): return ''.join('<details><summary>%s{{i:b-plus}}</summary><div>%s</div></details>'%(q,''.join('<p>%s</p>'%x for x in r)) for q,r in l)
PRE=[
 ('¿Qué es Orión?',['Una inteligencia artificial hecha para la tele. Usted le habla desde el celular y él lo hace: abre aplicaciones, cambia el volumen, la imagen o la entrada, muestra quién usa el Wi‑Fi, mira la pantalla, busca, dibuja y se acuerda. Y le contesta con su propia voz.','Las órdenes de todos los días andan apenas se instala. Para conversar, mirar la pantalla y crear, usa una llave gratis que se saca una sola vez. <a class="enl" href="{{B}}orion/#llaves">Cómo se saca</a>']),
 ('¿Es gratis?',['Sí. No tiene versión paga, cuenta ni publicidad. Las llaves de Orión también son gratis: cada una tiene un tope por día, que se renueva solo.']),
 ('¿Pierdo mis aplicaciones?',['No. Siguen todas, con sus cuentas abiertas. Su inicio original tampoco se borra: queda atrás, esperando.']),
 ('¿Cómo lo saco?',['En el instalador toque «Mi tele ya lo tiene» y después «Volver al inicio original». En unos segundos la tele queda como estaba.','También puede hacerlo sin el celular, en la tele: Configuración, Aplicaciones, OrionOS, Desinstalar.']),
 ('¿Me escucha o me mira todo el tiempo?',['No. La tele no escucha nunca. El micrófono es el del celular, y se prende solo cuando usted lo toca. La pantalla la mira únicamente si su pedido lo necesita.']),
 ('¿Necesito una computadora?',['No. Alcanza con un celular con Android 8 o más nuevo, en el mismo Wi-Fi que la tele.']),
 ('¿Por qué pesa %s MB?'%V['mb'],['Porque lleva todo adentro y después no baja nada más: OrionOS con su viaje espacial, el juego ARCANUM y las animaciones de la guía.']),
 ('Tengo iPhone, ¿puedo?',['El instalador es solo para Android: pida un celular prestado diez minutos. Una vez que OrionOS está en la tele, el control también se abre en el navegador, escaneando el código de App móvil. En iPhone todavía no lo probamos.']),
 ('¿Quién lo hace?',['OrionCodeLabs33, la empresa de software que también hace ARCANUM. El código y la documentación están <a class="enl" href="%s">en GitHub</a>.'%GH])]
FAQ=acor(PRE); FAQ4=acor(PRE[:5])
FALLA=acor(json.load(open(S+'falla.json',encoding='utf-8')))
VERS=''.join('<li><b>%s</b><span>%s</span><p>%s</p></li>'%tuple(x) for x in V['novedades'])
import datetime
# ---- la constelacion del menu: las siete estrellas de Orion, cada una con su seccion. El cinturon va un poco abierto, para que cada una se toque comoda
EST=[('orion','orion/','Orión','Maneja su tele',15,10.5,'','#FFB36B',34),('temas','temas/','Temas','A su gusto',67,14.5,'','#BFD6FF',27),('funciones','funciones/','Funciones','Todo lo que hace',61,38,'','#C9DAFF',25),('teles','teles/','¿Anda en su tele?','Compruébelo',47.5,48.5,'','#C9DAFF',25),('confianza','confianza/','Confianza','Qué puede comprobar',34,59,'','#C9DAFF',25),('ayuda','ayuda/','Ayuda','Preguntas y manual',23,86,'ab','#BFD6FF',27),('descargar','descargar/','Descargas','Las dos apps',80,81,'ab','#9CC0FF',36)]
PX={e[0]:(e[4]*7.4,e[5]*10) for e in EST}; PX['cabeza']=(43*7.4,-2.5*10)
LIN=[('orion','cabeza'),('cabeza','temas'),('orion','confianza'),('temas','funciones'),('funciones','teles'),('teles','confianza'),('confianza','ayuda'),('funciones','descargar')]
def corta(a,b): # la linea que baja a Descargas se interrumpe donde van los nombres, como en una carta del cielo
    (x,y),(u,v)=PX[a],PX[b]
    if (a,b)==('funciones','descargar'): x,y=x+(u-x)*.6,y+(v-y)*.6
    return x,y,u,v
MAPA='<svg class="li" viewBox="0 0 740 1000" preserveAspectRatio="none" aria-hidden="true">'+''.join('<path pathLength="1" data-a="%s" data-b="%s" data-c="%s" style="--k:%d" d="M%.1f %.1fL%.1f %.1f"/>'%(a,b,'.6' if (a,b)==('funciones','descargar') else '0',k,*corta(a,b)) for k,(a,b) in enumerate(LIN))+'<circle class="cbz" cx="318" cy="-25" r="4.5"/><g class="esp"><circle cx="374" cy="622" r="3.4"/><circle cx="381" cy="655" r="4.4"/><circle cx="388" cy="690" r="3"/></g></svg>'
MAPA+=''.join('<a class="ast %s" data-s="%s" href="{{B}}%s" style="--x:%s%%;--y:%s%%;--c:%s;--t:%dpx;--k:%d"><span class="gl"><svg viewBox="0 0 34 34" fill="currentColor" aria-hidden="true"><path d="M17 1Q19 15 33 17 19 19 17 33 15 19 1 17 15 15 17 1Z"/></svg></span><span class="tx"><b>%s</b><small>%s</small></span></a>'%(cl,k_,h,x,y,c,t,n,ti,su) for n,(k_,h,ti,su,x,y,cl,c,t) in enumerate(EST))
MAG=json.load(open(S+'magos.json',encoding='utf-8')); MAGOS=''.join('<button data-n="%s" data-t="%s" data-m="%s" style="--mc:%s" class="%s"><img src="{{B}}i/mg/%02d.webp" alt="" loading="lazy" width="440" height="528">%s</button>'%(m['n'],m['t'],m['m'],m['c'],'on' if i==3 else '',i,m['n']) for i,m in enumerate(MAG))
CP=json.load(open(S+'e_cel.json')); CELPOS='--l:%s%%;--t:%s%%;--w:%s%%;--h:%s%%;--ox:%.2f%%;--oy:%.2f%%'%(CP['l'],CP['t'],CP['w'],CP['h'],(50-CP['l'])/CP['w']*100,(50-CP['t'])/CP['h']*100); CELW,CELH,CELM=str(CP.get('px',327)),str(CP.get('py',644)),str(CP.get('pm',210))
def sky(m): return '<div class="sky" aria-hidden="true"><picture><source media="(min-width:1024px)" srcset="{{B}}i/c_%s.webp"><img src="{{B}}i/c_%s_m.webp" alt="" fetchpriority="high"></picture></div>'%(m.group(1),m.group(1))
def pes(m): l=[x.split('=') for x in m.group(1).split('|')]; return '<div class="pes"><div class="env"><div class="fila" role="tablist" aria-label="Partes de esta página">'+''.join('<a role="tab" id="t-%s" href="#%s" aria-controls="%s" aria-selected="%s">%s</a>'%(a,a,a,'true' if i==0 else 'false',b) for i,(a,b) in enumerate(l))+'</div></div></div>'
# ---- la huella del instalador, dibujada con las 64 letras de su SHA-256: cada cuatro letras deciden donde se corta una linea
def huella(h):
    import math
    d=[int(x,16) for x in h] if re.fullmatch('[0-9a-f]{64}',h) else [i%16 for i in range(64)]; o=''
    for i in range(16):
        a,b,c_,e=d[i*4:i*4+4]; rx=5+i*5.7; ry=7.5+i*7.5; cor=sorted([(a*22.5+i*7)%360,(c_*22.5+i*19+90)%360]); an=[9+b*1.25,9+e*1.25]; tr=[(cor[0]+an[0]/2,cor[1]-an[1]/2),(cor[1]+an[1]/2,cor[0]+360-an[0]/2)]
        for x,y in tr:
            if y-x<8: continue
            P=[]
            for k in range(int((y-x)/5)+2):
                t=math.radians(min(y,x+k*5)); u=1+.03*math.sin(3*t+i*.55)+.018*math.sin(5*t-i*.8+a); q=max(0,math.sin(t)); P.append('%.1f %.1f'%(math.cos(t)*rx*u*(1+.2*q*i/16),8-i*.5+math.sin(t)*ry*u*(1+.05*q*i/16)))
            o+='<path pathLength="1" d="M%s"/>'%'L'.join(P)
    return '<svg viewBox="-92 -122 184 244" stroke-width="3.1" role="img" aria-label="Dibujo de la huella del archivo"><defs><clipPath id="ov"><ellipse rx="82" ry="116"/></clipPath></defs><g clip-path="url(#ov)">'+o+'</g></svg>'
HUELLA=huella(V['apks'][0]['h'])
# en relieve, si la foto 3D es la de este archivo (huella3d.py). Si no, queda la dibujada: nunca una que no corresponde
if os.path.exists(S+'huella.json') and json.load(open(S+'huella.json'))['h']==V['apks'][0]['h']: HUELLA='<img class="hu3" src="{{B}}i/o/huella.webp" alt="La huella del archivo, en relieve" width="470" height="685" loading="lazy" decoding="async">'
# ---- manual
def limpia(t): return re.sub(r'<button.*?</button>','',t or '',flags=re.S).replace('En la app del celular','En OriónOS Remote').replace('la app del celular','OriónOS Remote')
C=D['cap']; MIM=dict(orion='m_inicio',inicio='m_inicio',celular='m_app2',personal='m_tema5',modos='m_centro',jugar='m_viaje'); MAL=dict(orion='La pantalla de inicio con la esfera de Orión arriba a la derecha',inicio='La pantalla de inicio de OrionOS',celular='La sección App móvil, con los códigos para bajar el control',personal='La pantalla de inicio con el tema Bosque',modos='El Centro de control',jugar='El viaje espacial pasando cerca de la Tierra')
def cap(k):
    c=C[k]; h='<section id="%s"><h2>%s</h2><p>%s.</p>'%(k,c['t'],c['s'].rstrip('.'))
    if k in MIM: h+='<figure><img src="{{B}}i/%s.webp" alt="%s" loading="lazy" width="1120" height="630"></figure>'%(MIM[k],MAL[k])
    if c.get('texto'): h+='<p>%s</p>'%c['texto']
    if c.get('hacer'): h+='<ol class="pa">%s</ol>'%''.join('<li>%s</li>'%limpia(x) for x in c['hacer'])
    if c.get('mas'): h+=''.join('<h3>%s</h3>%s'%(a,(limpia(b) if '<span class="chs">' in b else '<p>%s</p>'%limpia(b))) for a,b in c['mas'])
    if c.get('per'): h+='<p><a class="enl" href="{{B}}privacidad/#permisos">Ver cada permiso</a></p>'
    return h+'</section>'
def llaves():
    h='<section id="llaves"><h2>Las llaves de Orión</h2><p>De dónde se sacan y cómo se pegan. Son dos, gratis, y se crean una sola vez.</p><div class="bts" style="margin:20px 0 6px"><button class="bt pri" data-film="llaves.mp4">{{i:f-play}}Verlo con la voz de Orión</button></div>'
    for i,x in enumerate(D['lla']):
        h+='<h3>%s</h3><ul class="pu">%s</ul>'%(x['t'],''.join('<li>%s</li>'%limpia(t) for t in x['d'])); 
        if i==0: h+='<p style="margin-top:12px"><a class="enl" href="https://aistudio.google.com/apikey" rel="noopener">Abrir Google AI Studio</a></p>'
        if i==3: h+='<p style="margin-top:12px"><a class="enl" href="https://console.groq.com/keys" rel="noopener">Abrir Groq</a></p>'
    h+='<h3>Si algo no sale</h3>'+''.join('<details><summary>%s{{i:b-plus}}</summary><div><p>%s</p></div></details>'%(a,b) for a,b in D['ayl']); return h+'</section>'
ORD=['orion','llaves','inicio','celular','personal','modos','jugar','volver','permisos']; NOM=dict(orion='Orión IA',llaves='Las llaves de Orión',**{k:C[k]['t'] for k in ORD if k in C and k!='orion'})
MANUAL='<main id="contenido"><section class="tit">{{SKY:saiph}}<div class="env"><h1>El manual</h1><p class="gui">Es el mismo que trae el instalador, donde además se lo cuenta Orión.</p></div></section><section class="docs"><div class="env doc"><nav class="ind" aria-label="En esta página">%s</nav><article>%s</article></div></section></main>'%(''.join('<a href="#%s">%s</a>'%(k,NOM[k]) for k in ORD),''.join(llaves() if k=='llaves' else cap(k) for k in ORD))
ICM=dict(orion='microphone',llaves='key',inicio='house-simple',celular='device-mobile',personal='paint-brush-broad',modos='moon-stars',jugar='rocket-launch',volver='arrow-counter-clockwise',permisos='shield-check'); SUB=dict(llaves='De dónde se sacan y cómo se pegan',permisos='Qué pide cada aplicación y para qué')
MANI=''.join('<a href="{{B}}manual/#%s">{{o:%s}}<span><b>%s</b><small>%s</small></span><svg class="ic ir" aria-hidden="true"><use href="#b-caret-right"/></svg></a>'%(k,ICM[k],NOM[k],SUB.get(k) or C[k]['s'].rstrip('.')) for k in ORD)
# ---- programas y estilo
def js(f): return L(f)
teles=open(RA+'3_instalador/web/6_teles.js',encoding='utf-8').read().replace('url(m/','url({{BASEI}}').replace("function horaEs()","function horaEs()"); teles=teles.replace("url({{BASEI}}h_' + n","url(' + BASE + 'i/h_' + n").replace("url({{BASEI}}","url(' + BASE + 'i/")
base=js('tele.js').replace('{{TEMAS}}',json.dumps(temas,ensure_ascii=False)).replace('{{CIELO}}',json.dumps(cielo)); puente="var D = document, I = ic;\n"
orbe=open(RA+'2_control/web6/orbe_web.js',encoding='utf-8').read()
# la esfera es la misma de la app. Acá solo mide su lugar cuando cambia, y no en cada cuadro, para que el celular trabaje menos
a="w = Math.round(cv.clientWidth * D), h = Math.round(cv.clientHeight * D);"; assert orbe.count(a)==1; orbe=orbe.replace(a,"w, h; if (!MD || t - MD.t > 1500) MD = { t: t, w: cv.clientWidth, h: cv.clientHeight }; w = Math.round(MD.w * D); h = Math.round(MD.h * D);"); a="var tirada = false;"; assert orbe.count(a)==1; orbe=orbe.replace(a,"var tirada = false, MD = null; if (window.ResizeObserver) new ResizeObserver(function () { MD = null; }).observe(cv);")
av=js('avisos.js').replace('{{MB}}',str(V['mb'])); pag=js('pagina.js')
for f in ('css','js','f','i','v','descargas','remote','manual','privacidad','descargar','funciones','orion','temas','teles','confianza','ayuda'): os.makedirs(O+f,exist_ok=True)
# el orden importa: la pagina usa Sonidos y los avisos la buscan recien al tocar
todo=js('palabra.js')+'\n'+base+'\n'+puente+teles+'\n'+orbe+'\n'+js('escenas.js')+'\n'+pag+'\n'+js('hondo.js')+'\n'+js('menu.js')+'\n'+av
def mini(s): # saca comentarios de bloque que arrancan linea y espacios de mas; el codigo original esta en main/web
    return '\n'.join(x.strip() for x in re.sub(r'(?m)^\s*/\*.*?\*/\s*$','',s,flags=re.S).split('\n') if x.strip() and not x.strip().startswith('//'))
open(O+'js/orion.js','w',encoding='utf-8').write(mini(todo))
tc=open(RA+'3_instalador/web/teles.css',encoding='utf-8').read().replace('url(m/','url(../i/')
sc=lambda t:re.sub(r'(?m)^/\*.*?\*/\s*\n','',t); open(O+'css/orion.css','w',encoding='utf-8').write(sc(L('base.css'))+sc(L('heredado.css'))+sc(L('escenas.css'))+sc(L('piezas.css'))+tc+sc(L('paginas.css'))+sc(L('hondo.css')))
# ---- iconos usados
W={'b':'bold','f':'fill','r':'regular','d':'duotone'}
def sprite(h,js_):
    u=sorted(set(re.findall(r"'([bfrd]-[a-z][a-z0-9-]+)'",js_))|set(re.findall(r'\{\{i:([a-z0-9-]+)\}\}',h))|set(re.findall(r'href="#([bfrd]-[a-z][a-z0-9-]+)"',h))); o='' ; mal=[]
    for n in u:
        w=W[n[0]]; p=PH+w+'/'+n[2:]+('' if w=='regular' else '-'+w)+'.svg'
        if not os.path.exists(p): mal.append(n); continue
        o+='<symbol id="%s" viewBox="0 0 256 256">%s</symbol>'%(n,re.search(r'<svg[^>]*>(.*)</svg>',open(p).read(),re.S).group(1))
    if mal: print('faltan iconos',mal)
    return '<svg width="0" height="0" style="position:absolute" aria-hidden="true">'+o+'</svg>'
KB=round(os.path.getsize(O+'descargas/OrionRemote.apk')/1e6,1) if os.path.exists(O+'descargas/OrionRemote.apk') else 5.6
def objeto(m): # un icono en 3D: lo saca iconos3d.py con el mismo dibujo
    n=m.group(1); assert os.path.exists(O+'i/o/%s.webp'%n) or not ESTRICTO,'falta el objeto '+n; return '<img class="o3" src="{{B}}i/o/%s.webp" alt="" width="240" height="240" loading="lazy" decoding="async">'%n
def pagina(cuerpo,ruta,titulo,desc,js_=True,extra=''):
    B='../' if ruta and ruta!='404' else './'
    if ruta=='404': B='/OrionOS/'
    cb=L('cab.html').replace('<a href="{{B}}%s/">'%ruta,'<a class="aca" aria-current="page" href="{{B}}%s/">'%ruta,1) if ruta else L('cab.html'); h=cb+re.sub(r'\{\{PES:([^}]+)\}\}',pes,re.sub(r'\{\{SKY:([a-z]+)\}\}',sky,cuerpo)).replace('{{APPS}}',L('apps.html'))+L('pie.html')
    for a,b in dict(MAPA=MAPA,MAGOS=MAGOS,CELPOS=CELPOS,CELW=CELW,CELH=CELH,CELM=CELM,FAQ=FAQ,FAQ4=FAQ4,FALLA=FALLA,MANI=MANI).items(): h=h.replace('{{%s}}'%a,b)
    h=re.sub(r'\{\{o:([a-z0-9-]+)\}\}',objeto,h); h=sprite(h,todo)+h
    for a,b in dict(PARTES=PARTES,TEMASB=TEMASB,PASOS=PASOS,HUELLAS=HUELLAS,VERS=VERS,HUELLA=HUELLA,PERT=PERT,PERI=PERI,PERR=PERR,QRREM=qr(WEB+'remote/'),QRWEB=qr(WEB),SALUDO='Buenas. ¿Qué vemos hoy?').items(): h=h.replace('{{%s}}'%a,b)
    h=re.sub(r'\{\{i:([a-z0-9-]+)\}\}',r'<svg class="ic" aria-hidden="true"><use href="#\1"/></svg>',h)
    for a,b in dict(B=B,GH=GH,APK=APK,REM=B+'descargas/OrionRemote.apk',MB=str(V['mb']),MBR=str(KB).replace('.',','),VI=V['vi'],VR=V['vr'],BASEI='').items(): h=h.replace('{{%s}}'%a,b)
    assert '{{' not in h,h[h.index('{{')-60:h.index('{{')+60]
    url=WEB+(ruta+'/' if ruta and ruta!='404' else ''); ver=V['cambio']
    cab='<!doctype html><html lang="es"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover"><title>%s</title><meta name="description" content="%s">'%(titulo,desc)+('<meta name="robots" content="noindex">' if ruta=='404' else '<link rel="canonical" href="%s">'%url)
    cab+='<meta name="theme-color" content="#04050d"><meta property="og:type" content="website"><meta property="og:site_name" content="OrionOS"><meta property="og:locale" content="es_AR"><meta property="og:title" content="%s"><meta property="og:description" content="%s"><meta property="og:url" content="%s"><meta property="og:image" content="%stapa.jpg"><meta property="og:image:width" content="1200"><meta property="og:image:height" content="630"><meta name="twitter:card" content="summary_large_image">'%(titulo,desc,url,WEB)
    cab+='<link rel="icon" href="{0}favicon.ico" sizes="32x32"><link rel="icon" href="{0}favicon.svg" type="image/svg+xml"><link rel="apple-touch-icon" href="{0}apple-touch-icon.png"><link rel="manifest" href="{0}site.webmanifest"><link rel="preload" href="{0}f/orion-var.woff2" as="font" type="font/woff2" crossorigin><link rel="stylesheet" href="{0}css/orion.css?{1}">'.format(B,ver)+extra+'<script>document.documentElement.className="js"</script></head><body data-p="%s">'%ruta
    d=O+(ruta+'/index.html' if ruta and ruta!='404' else '404.html' if ruta=='404' else 'index.html'); open(d,'w',encoding='utf-8').write(cab+h+'<script>var BASE="%s"</script><script src="%sjs/orion.js?%s"></script></body></html>'%(B,B,ver)); return os.path.getsize(d)
ld='<script type="application/ld+json">'+json.dumps({"@context":"https://schema.org","@type":"SoftwareApplication","name":"OrionOS","applicationCategory":"UtilitiesApplication","operatingSystem":"Android TV, Google TV, Fire TV","softwareVersion":V['vo'],"description":"Orión, una inteligencia artificial para la tele que habla, ve la pantalla y maneja aplicaciones, volumen, imagen, entradas y Wi-Fi. Para Android TV, Google TV y Fire TV.","url":WEB,"offers":{"@type":"Offer","price":"0","priceCurrency":"USD"},"author":{"@type":"Organization","name":"OrionCodeLabs33","url":"https://github.com/orioncodelabs33"}},ensure_ascii=False)+'</script>'
t=[pagina(L('inicio.html'),'','OrionOS | El futuro de la televisión se llama Orión','Orión es una inteligencia artificial para su tele: habla, ve la pantalla y maneja todo, las aplicaciones, el sonido, la imagen, el Wi-Fi y los dispositivos. Gratis y con el código a la vista.',extra=ld),
 pagina(L('descargar.html'),'descargar','Descargas | OrionOS Instalador y OriónOS Remote','Las dos aplicaciones de OrionOS, dónde tocar si el celular pregunta antes de instalar y las siete pantallas de la guía.'),
 pagina(L('funciones.html'),'funciones','Funciones | Todo lo que hace Orión en su tele','Todo lo que hace Orión: en video, contado por él, en una lista ordenada, y ARCANUM, su juego de 33 magos.'),
 pagina(L('orion.html'),'orion','Orión | La inteligencia artificial de su tele','Escucha, piensa, mira la pantalla y actúa. Hable con Orión, vea cómo trabaja y todo lo que se le puede pedir.'),
 pagina(L('temas.html'),'temas','Temas de OrionOS | Hágala suya','Diez temas para OrionOS: elija uno y mire cómo cambia la tele. Reloj, íconos, fondos y colores a su gusto.'),
 pagina(L('teles.html'),'teles','¿Anda en su tele? | Compatibilidad de OrionOS','En qué teles anda OrionOS: Google TV, Android TV, Fire TV, TV Box, Samsung, LG y Roku.'),
 pagina(L('confianza.html'),'confianza','Confianza | Qué puede comprobar de OrionOS','Por qué todavía no está en Google Play, qué toca y qué no, para qué es cada permiso y la huella de cada archivo.'),
 pagina(L('ayuda.html'),'ayuda','Ayuda de OrionOS | Preguntas, soluciones y manual','Las preguntas más comunes sobre OrionOS, qué hacer si algo no sale y el manual por tema.'),
 pagina(MANUAL,'manual','Manual de OrionOS | Cómo se usa, paso a paso','El manual completo de OrionOS: el inicio, el celular como control, los temas, los modos, Orión y sus llaves, y cómo volver atrás.'),
 pagina(L('privacidad.html'),'privacidad','Privacidad y permisos | OrionOS','Qué queda en su casa, qué sale a internet y para qué es cada permiso de OrionOS, el instalador y el control.'),
 pagina(L('404.html'),'404','No encontramos esa página | OrionOS','La página que buscaba no existe.')]
# el codigo de la tele y el de las aplicaciones apuntan a /remote/: lleva derecho al control, que esta junto con el instalador
open(O+'remote/index.html','w',encoding='utf-8').write('<!doctype html><html lang="es"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>OriónOS Remote | El control de OrionOS en su celular</title><meta name="description" content="Baje OriónOS Remote, el control de OrionOS para Android."><link rel="canonical" href="%sdescargar/"><meta http-equiv="refresh" content="0;url=../descargar/#control"><style>html{background:#04050d;color:#eaf0ff;font:18px/1.6 system-ui,sans-serif}body{margin:0;min-height:100vh;display:grid;place-items:center;text-align:center}a{color:#9db8ff}</style></head><body><p><a href="../descargar/#control">Ir a la descarga de OriónOS Remote</a></p><script>location.replace("../descargar/#control")</script></body></html>'%WEB)
open(O+'site.webmanifest','w').write(json.dumps({"name":"OrionOS","short_name":"OrionOS","lang":"es","start_url":"./","scope":"./","display":"minimal-ui","background_color":"#04050d","theme_color":"#04050d","icons":[{"src":"icon-192.png","sizes":"192x192","type":"image/png"},{"src":"icon-512.png","sizes":"512x512","type":"image/png"}]},ensure_ascii=False))
hoy=datetime.date.today().isoformat(); open(O+'sitemap.xml','w').write('<?xml version="1.0" encoding="UTF-8"?><urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">'+''.join('<url><loc>%s</loc><lastmod>%s</lastmod></url>'%(WEB+p,hoy) for p in ('','descargar/','funciones/','orion/','temas/','teles/','confianza/','ayuda/','manual/','privacidad/'))+'</urlset>'); open(O+'robots.txt','w').write('User-agent: *\nAllow: /\nSitemap: %ssitemap.xml\n'%WEB); open(O+'.nojekyll','w').write('')
print('paginas',[x>>10 for x in t],'KB; js',os.path.getsize(O+'js/orion.js')>>10,'css',os.path.getsize(O+'css/orion.css')>>10)
