"""magos_vivos.py : los magos de ARCANUM en una vuelta sin fin, para la web. Van y vuelven con suavidad, sin corte ni negro.
Sale de los clips de 'juego/reel/partes'. Los primeros 7 cuadros y los últimos 30 de cada clip son el fundido: no se usan."""
import cv2,numpy as np,subprocess,sys,os,math
A='/orion/juego/reel/partes/'; S='/orion/orionos-web/v/'; os.makedirs(S+'mg',exist_ok=True); T=150; I0,I1=8,57
CX={'07':337,'04':300,'20':300,'19':316,'33':330,'14':310,'27':370}
def lee(k,x,w,W,H):
    c=cv2.VideoCapture(A+k+'.mp4'); c.set(cv2.CAP_PROP_POS_FRAMES,0); F=[]
    for n in range(I1+2):
        r,f=c.read()
        if n>=I0: F.append(cv2.resize(f[0:1080,x:x+w],(W,H),interpolation=cv2.INTER_AREA))
    return F
def toma(F,n,fase=0.):
    p=(len(F)-2)*(1-math.cos(2*math.pi*(n/T+fase)))/2; i=int(p); d=p-i
    return cv2.addWeighted(F[i],1-d,F[i+1],d,0) if d>.02 else F[i]
def sale(ruta,W,H,cuadros,crf,pre='slow'):
    p=subprocess.Popen(['ffmpeg','-nostdin','-v','error','-y','-f','rawvideo','-pix_fmt','bgr24','-s','%dx%d'%(W,H),'-r','30','-i','-','-an','-vf','scale=out_color_matrix=bt709:out_range=tv','-colorspace','bt709','-color_primaries','bt709','-color_trc','bt709','-c:v','libx264','-preset',pre,'-crf',str(crf),'-pix_fmt','yuv420p','-movflags','+faststart',ruta],stdin=subprocess.PIPE)
    for q in cuadros: p.stdin.write(q.tobytes())
    p.stdin.close(); assert p.wait()==0; print(os.path.basename(ruta),os.path.getsize(ruta)>>10,'KB',flush=True)
def franjas(ks,W,H,ruta,crf):
    L=[lee(k,CX[k],422,W,H) for k in ks]; z=len(ks)
    sale(ruta,W*z,H,(np.hstack([toma(F,n,.5+j*.37) for j,F in enumerate(L)]) for n in range(T)),crf)
    cv2.imwrite('/tmp/poster.png',np.hstack([toma(F,0,.5+j*.37) for j,F in enumerate(L)]))
q=sys.argv[1:]
if not q or 'tres' in q:
    from PIL import Image
    franjas(['07','04','20'],270,692,S+'arc3.mp4',28); im=Image.open('/tmp/poster.png').convert('RGB'); im.save('/orion/orionos-web/i/arc3.webp',quality=80,method=6)
    franjas(['07','04','20','19','33','14','27'],222,568,S+'arc7.mp4',28)
if not q or 'uno' in q:
    for k in range(1,34):
        k='%02d'%k; F=lee(k,70,900,520,624); sale(S+'mg/%s.mp4'%k,520,624,(toma(F,n,.0) for n in range(T)),29,'medium')
print('FIN-MAGOS')
