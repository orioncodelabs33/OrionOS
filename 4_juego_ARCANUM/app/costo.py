#!/usr/bin/env python3
"""estima lo que tarda el chip Mali-G31 de la TV en cada cuadro: instrucciones reales (compilador libre de Mesa) x fragmentos y vertices contados en la PC.
uso: costo.py arenas(coma) calidad [detalle]"""
import subprocess,sys,re,os,glob
A='/orion/juego/app'; os.chdir(A)
def sh(c,**k): return subprocess.run(c,shell=True,capture_output=True,text=True,**k).stdout
sh('rm -rf /tmp/sh; ./prueba.sh pc.Banco volcar')
ns=sorted(x[:-5] for x in glob.glob('/tmp/sh/*.frag')); o=subprocess.run(['/tmp/cuenta.sh']+ns,capture_output=True,text=True,cwd='/tmp/sh').stdout
T={}; n=''
for l in o.split('\n'):
    if l.startswith('@@'): n=re.sub(r'^\d+_','',os.path.basename(l[3:].strip())); T.setdefault(n,{})
    elif 'SHADER-DB' in l:
        k=re.search(r'MESA_SHADER_(\w+)',l).group(1); T[n][k]=(int(re.search(r'(\d+) tuples',l).group(1)),float(re.search(r'([\d.]+) texture',l).group(1))*2,float(re.search(r'([\d.]+) ldst',l).group(1)))
    elif 'ERR' in l or 'LINK' in l: print(l)
if len(sys.argv)>3 and sys.argv[3]=='tabla' or sys.argv[1]=='tabla':
    for n,v in T.items(): print('%-30s'%n,' '.join('%s %d/%g/%g'%(k[:4],*x) for k,x in v.items()))
    if sys.argv[1]=='tabla': sys.exit()
def clave(s):
    v,_,r=s.partition('+'); f,_,d=r.partition(' '); f=f.replace('.fs',''); d=d.strip(); return f+('_'+d.replace(' ','_') if d else '')
V=5.2e6 # tuplas x carril por ms (2 nucleos x 4 carriles x 650 MHz), ajustado con lo medido en la TV
tot={}
for ar in sys.argv[1].split(','):
    o=sh(f'CUENTA=1 LIN=80 ./prueba.sh pc.Banco cuenta {ar} {sys.argv[2]} {os.environ.get("CUADROS","6 50")} {os.environ.get("PANT","")}'); filas=[]
    for l in o.split('\n'):
        q=l.split(';')
        if len(q)<6: continue
        k=clave(q[0]); t=T.get(k) or T.get(k+'_') or {}
        if not t: t=next((v for n,v in T.items() if n.startswith(k.split('_')[0])),{})
        fr,ve=float(q[2]),float(q[3]); ft=t.get('FRAGMENT',(0,0,0)); po=t.get('POSITION') or t.get('VERTEX') or (0,0,0); va=t.get('VARYING',(0,0,0))
        mf=fr*max(ft[0],4*max(ft[1],1))/V; mv=ve*(po[0]+.6*va[0])/V; filas.append((mf+mv,k,int(q[1]),fr,ft[0],ft[1],mf,ve,po[0],va[0],mv,float(q[5])))
    s=sum(x[0] for x in filas); tot[ar]=s
    if len(sys.argv)>3: 
        print('== arena',ar,'%.1f ms'%s)
        for x in sorted(filas,reverse=True)[:int(sys.argv[4]) if len(sys.argv)>4 else 14]: print('  %5.2f ms %-26s dest %d  frag %7.0f x %3d (%g tex) = %5.2f   vert %6.0f x %d+%d = %4.2f  dib %.1f'%x)
print(' '.join('a%s:%.1f'%(k,v) for k,v in tot.items()))
