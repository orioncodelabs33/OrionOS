"""Filma la pelicula: un archivo por escena, dos procesos."""
import sys,os,subprocess,time,traceback; sys.path.insert(0,'/orion/juego/film')
from escenas2 import *
from multiprocessing import Pool
FPS=30; ESC=[('e1',0,10.62),('e2',10.62,17.95),('e3',17.95,23.2),('e4',23.2,33.0),('e5',33.0,39.95),('e6',39.95,51.3),('e7',51.3,62.55),('e8',62.55,70.7),('e9',70.7,78.17),('e10',78.17,88.2),('e11',88.2,96.55),('e12',96.55,103.75),('e13',103.75,110.4),('e14',110.4,118.0)]
W_=None
def una(a):
    global W_
    nom,t0,t1,sal,W,H=a; i0,i1=round(t0*FPS),round(t1*FPS)
    W_=mundo(W,H)   # mundo nuevo por escena: nada se arrastra de la anterior
    w=W_; tmp=sal[:-4]+'.tmp.mp4'; T=time.time(); p=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r',str(FPS),'-i','-','-c:v','libx264','-preset','veryfast','-crf','15','-pix_fmt','yuv420p','-colorspace','bt709','-color_primaries','bt709','-color_trc','bt709','-g','60','-threads','2',tmp],stdin=subprocess.PIPE); mal=0; ult=None
    for i in range(i0,i1):
        t=i/FPS
        try: ms,c,f=globals()[nom](w,t); ult=w.render(ms,c,f,sem=i)
        except Exception as e:
            mal+=1
            if mal<4: print(nom,'%.2f'%t,repr(e)[:160],flush=True)
        p.stdin.write(ult.tobytes())
    p.stdin.close(); p.wait(); os.replace(tmp,sal); print(nom,i1-i0,'cuadros %.0f s'%(time.time()-T),'errores',mal,flush=True); return nom
if __name__=='__main__':
    W,H=[int(x) for x in sys.argv[1].split('x')]; D=sys.argv[2]; os.makedirs(D,exist_ok=True); q=sys.argv[3:]; L_=[(n,a,b,f'{D}/{n}.mp4',W,H) for n,a,b in ESC if not q or n in q]; or_=['e13','e4','e7','e6','e10','e11','e1','e12','e14','e8','e9','e2','e5','e3']; L_.sort(key=lambda z:or_.index(z[0]))
    with Pool(2,maxtasksperchild=1) as P:   # un proceso limpio por escena

        for r in P.imap_unordered(una,L_,chunksize=1): pass
    print('LISTO',flush=True)
