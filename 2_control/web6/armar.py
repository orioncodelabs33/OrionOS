#!/usr/bin/env python3
"""Arma la app (assets/web) desde web6/. Uso: armar.py [demo]. Solo toca la app del celular."""
import re, os, shutil, sys
R=os.path.dirname(os.path.abspath(__file__)); APP=os.path.dirname(R); OUT=os.path.join(APP,'assets/web'); DEMO=len(sys.argv)>1 and sys.argv[1]=='demo'
if DEMO: OUT='/tmp/web6'; os.makedirs(OUT,exist_ok=True); [shutil.copytree(os.path.join(APP,'assets/web',d),os.path.join(OUT,d),dirs_exist_ok=True) for d in ('sfx','fonts','img')]
L=lambda f:open(os.path.join(R,f),encoding='utf-8').read()
tpl=L('index.tpl.html'); css=L('estilo.css'); js=''.join(L(f) for f in ['1_base.js','2_menu.js','3_enlace.js','4_control.js','5_tele.js','6_orion.js','7_personal.js','71_pintor.js','72_estudio.js','73_paneles.js','8_mano.js','9_fin.js'])
js=js.replace('{{DEMO}}', L('demo.js') if DEMO else 'function demoCall() { return true; }')
P=os.path.join(os.path.dirname(APP),'herramientas/iconos/'); W={'r':('regular',''),'f':('fill','-fill'),'d':('duotone','-duotone'),'b':('bold','-bold')}
us=set(re.findall(r"#([rfdb]-[a-z][a-z0-9-]*)",tpl+js))|set(re.findall(r"'([rfdb]-[a-z][a-z0-9-]*)'",js))
for m in re.findall(r"ACTOS = \{(.*?)\n\};",js,re.S): us|={'d-'+i for i in re.findall(r"i: '([a-z0-9-]+)'",m)}
for m in re.findall(r"ICO = \[(.*?)\]",js): us|={'d-'+i for i in re.findall(r"'([a-z0-9-]+)'",m)}
for m in re.findall(r"MOD = \[(.*?)\];",js): us|={'d-'+i for i in re.findall(r"\['\w+', '([a-z0-9-]+)'",m)}
for m in re.findall(r"\$\('irA'\)\.innerHTML = \[(.*?)\]\.map",js): us|={'d-'+i for i in re.findall(r"\['\w+', '([a-z0-9-]+)'",m)}
for m in re.findall(r"\$\('desks'\)\.innerHTML = \[(.*?)\]\.map",js): us|={'d-'+i for i in re.findall(r"\['([a-z0-9-]+)'",m)}
for m in re.findall(r"(?:llavePref|fila)\('\w+', '([a-z0-9-]+)'",js): us.add('d-'+m)
us|={'d-'+i[2:] for i in re.findall(r"\['[^']+', '(r-[a-z-]+)'\]",js)}
us|={'b-speaker-slash','b-speaker-low','b-speaker-high','f-pause','f-play','d-app-window'}; us-={'b-speaker-','f-','d-','b-'}
PRO={'r-mando':'<rect x="80" y="26" width="96" height="204" rx="40" fill="none" stroke="currentColor" stroke-width="16"/><circle cx="128" cy="86" r="21" fill="none" stroke="currentColor" stroke-width="16"/><circle cx="128" cy="146" r="11"/><circle cx="128" cy="184" r="11"/>',
     'f-mando':'<path fill-rule="evenodd" d="M128 18a56 56 0 0 0-56 56v108a56 56 0 0 0 112 0V74a56 56 0 0 0-56-56Zm0 40a28 28 0 1 1 0 56 28 28 0 0 1 0-56Zm0 76a12 12 0 1 1 0 24 12 12 0 0 1 0-24Zm0 38a12 12 0 1 1 0 24 12 12 0 0 1 0-24Z"/>'}
sy=[]; falta=[]
for u in sorted(us):
    if u in PRO: sy.append('<symbol id="%s" viewBox="0 0 256 256">%s</symbol>'%(u,PRO[u])); continue
    d,s=W[u[0]]; f=P+d+'/'+u[2:]+s+'.svg'
    if not os.path.exists(f): falta.append(u); continue
    sy.append('<symbol id="%s" viewBox="0 0 256 256">%s</symbol>'%(u,re.search(r'<svg[^>]*>(.*)</svg>',open(f).read(),re.S).group(1)))
if falta: print('FALTAN ICONOS',falta); sys.exit(1)
sp='<svg width="0" height="0" style="position:absolute" aria-hidden="true">'+''.join(sy)+'</svg>'
a='<svg xmlns=%27http://www.w3.org/2000/svg%27 viewBox=%270 0 24 24%27%3E%3Cpath d=%27M12 1.5c.9 6.300 3.300 9 10.500 10.500-7.200 1.500-9.600 4.200-10.500 10.500-.9-6.300-3.300-9-10.500-10.500C8.700 10.500 11.100 7.800 12 1.500Z%27/%3E%3C/svg%3E'.replace('<','%3C').replace('%27>','%27%3E',1)
css=css.replace(':root{\n',":root{\n  --astro:url(\"data:image/svg+xml,%s\");\n"%a.replace('"','%22'),1)
# un celular con el navegador interno sin actualizar no conoce inset ni dvh: se escriben tambien como antes, y se ve igual
def lados(m): v=re.split(r'\s+(?![^(]*\))',m.group(1).strip()); t=v[0]; d=v[1] if len(v)>1 else t; b=v[2] if len(v)>2 else t; i=v[3] if len(v)>3 else d; return f'top:{t};right:{d};bottom:{b};left:{i}'
css=re.sub(r'(?<![\w-])inset:([^;}]+)',lados,css); css=re.sub(r'(?<![\w-])([a-z][a-z-]*:[^;{}]*dvh[^;{}]*)',lambda m: m.group(1) if 'var(' in m.group(1) else re.sub(r'(?<=\d)dvh','vh',m.group(1))+';'+m.group(1),css)
h=tpl.replace('{{ESTILO}}',css).replace('{{SPRITE}}',sp).replace('{{ORBE}}',open(os.path.join(R,'orbe_web.js'),encoding='utf-8').read()).replace('{{SCRIPT}}',js); assert '{{' not in h
os.makedirs(OUT+'/img',exist_ok=True); [shutil.copy(os.path.join(R,'img',f),os.path.join(OUT,'img',f)) for f in os.listdir(os.path.join(R,'img'))]
shutil.copy(os.path.join(R,'letra.woff2'),OUT+'/fonts/orion-var.woff2')
[shutil.copy(os.path.join(R,'fonts',f),OUT+'/fonts/'+f) for f in os.listdir(os.path.join(R,'fonts'))]
if not DEMO: [os.remove(os.path.join(OUT,'fonts',f)) for f in os.listdir(OUT+'/fonts') if f.startswith('plus-')]; [os.remove(os.path.join(OUT,'img',f)) for f in ('word.png','orion.png') if os.path.exists(os.path.join(OUT,'img',f))]
open(OUT+'/index.html','w',encoding='utf-8').write(h); print('listo',len(h)//1024,'KB',len(us),'iconos')
