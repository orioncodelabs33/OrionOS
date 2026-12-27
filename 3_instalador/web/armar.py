"""junta la web en assets/web: una pagina, un estilo, un programa y solo los dibujos que se usan"""
import re,json,os,shutil,glob
A=os.path.dirname(os.path.abspath(__file__))+'/'; Q=os.path.dirname(os.path.dirname(A))+'/'; O=Q+'assets/web/'; P=os.path.dirname(os.path.dirname(Q))+'/herramientas/iconos/'; IM=A+'i/'
for d in ('','i','f','m'): os.makedirs(O+d,exist_ok=True)
js=''.join(open(A+f).read()+'\n' for f in [f for f in ('0_marca.js','1_base.js','6_teles.js','2_flujo.js','3_escenas.js','4_manual.js','7_hace.js','8_llaves.js','5_fin.js') if os.path.exists(A+f)]); orbe=open(A+'orbe.js').read()
usa=sorted(set(re.findall(r"'([bdf]-[a-z][a-z0-9-]+)'",js))); W={'b':'bold','d':'duotone','f':'fill'}; sp=''; mal=[]
for n in usa:
    w=W[n[0]]; q=f'{P}{w}/{n[2:]}-{w}.svg'
    if not os.path.exists(q): mal.append(n); continue
    s=open(q).read(); sp+=f'<symbol id="{n}" viewBox="0 0 256 256">'+re.search(r'<svg[^>]*>(.*)</svg>',s,re.S).group(1)+'</symbol>'
if mal: print('NO EXISTEN:',mal)
foc=open(A+'focos.json').read() if os.path.exists(A+'focos.json') else '{}'
open(O+'app.js','w').write(orbe+'\nvar TIEMPOS='+open(A+'tiempos.json').read()+',FOCOS='+foc+';\n'+js); open(O+'estilo.css','w').write(''.join(open(A+f).read()+'\n' for f in ('estilo.css','teles.css','hace.css') if os.path.exists(A+f)))
open(O+'index.html','w').write('''<!doctype html><html lang="es"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no,viewport-fit=cover"><title>OrionOS</title><link rel="stylesheet" href="estilo.css"></head><body><svg width="0" height="0" style="position:absolute" aria-hidden="true">'''+sp+'''</svg><div id="fondo" class=""><i></i><i></i></div><main id="v"></main><div id="velo"></div><div id="hoja" role="dialog" aria-modal="true"></div><div id="aviso" role="status" aria-live="polite"></div><script src="app.js"></script></body></html>''')
for f in ('c_rigel.webp','b_rigel.webp','mark.png','arcanum.jpg','tv_cielo.webp'): shutil.copy(IM+f,O+'i/'+f)
shutil.copy(A+'letra.woff2',O+'f/orion-var.woff2')
for f in glob.glob(A+'m/*.webp'): shutil.copy(f,O+'m/')
print(len(usa),'iconos ·',sum(os.path.getsize(x) for x in glob.glob(O+'**/*',recursive=True) if os.path.isfile(x))>>10,'KB')
