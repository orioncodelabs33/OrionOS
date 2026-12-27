"""Saca la escena de prueba para la TV: dos magos, el coliseo y sus luces, en un solo archivo binario."""
import sys,struct; sys.path[:0]=['/orion/juego/film','/orion/juego/motor']
from escenas2 import *
w=mundo(1280,720); mats3(w); mats11(w); T=2.1
TIPO=dict(cuerpo=1,tela=2,luz=3,piedra=4,lava=3,metal=0,pbr=0,cristal=0,sombra=1,pelo=2,cera=0,corteza=4,estrellas=1,pergamino=5,piso=5,borrado=0,textura=0,madera=4); inv={v:k for k,v in Mats.T.items()}
def nombre_mat(m): return {v:k for k,v in w.mats.n.items()}
def junta_m(ms,suelo_=False):
    V=[];I=[];b=0
    for m in ms:
        if m is None or not len(m.I): continue
        a=w.mats.A[w.mats.n[m.mat]]; tp=inv[int(a[0])]; t=TIPO[tp]; rug=float(a[1]); met=float(a[2]) if tp=='pbr' else 1. if tp=='metal' else 0.; emi=float(a[3]) if t==3 else 0.; esp=a[12:15]; n=len(m.V); K=np.clip(m.K[:,:3],0,1); en=np.clip(m.K[:,3],0,1)
        if t==1: K=K*0+np.array([.030,.028,.036]); 
        if tp=='piedra' and m.mat!='piedraT': rug=.85
        N=m.N/np.maximum(np.linalg.norm(m.N,axis=1,keepdims=True),1e-6); q=np.zeros(n,np.dtype([('p','<f4',3),('n','i1',4),('c','u1',4),('m','u1',4),('e','u1',4)])); q['p']=m.V; q['n'][:,:3]=np.clip(N*127,-127,127); q['c'][:,:3]=np.sqrt(K)*255; q['c'][:,3]=en*255; q['m']=(int(rug*255),int(met*255),int(min(1,emi/12)*255),t*32); q['e'][:,:3]=np.sqrt(np.clip(esp,0,1))*255; q['e'][:,3]=255 if (m.doble or a[24]>0) else 0; V.append(q)
        i=m.I.astype(np.uint32)+b; I.append(i); 
        if m.doble or a[24]>0: pass
        b+=n
    return np.concatenate(V),np.concatenate(I)
FX=dict(tv=[],tc=[],ti=[],sp=[]); nb=[0]
class Cap: # captura los efectos en vez de dibujarlos
    pass
def captura(fx,c):
    o_e,o_c,o_l=w.estela,w.chispa,w.lamina
    def est(R,cc,Z,V,I,col): FX['tv'].append(np.asarray(V,f4)); FX['tc'].append(np.asarray(col,f4)); FX['ti'].append(np.asarray(I)+nb[0]); nb[0]+=len(V)
    def chi(R,cc,Z,P,r,col,duro=0.,px=False): P=np.asarray(P,float).reshape(-1,3); r=np.broadcast_to(np.asarray(r,float),(len(P),)); col=np.broadcast_to(np.asarray(col,float),(len(P),3)); FX['sp'].append(np.concatenate([P,r[:,None],np.clip(col,0,8)],1)) if not px else None
    w.estela,w.chispa,w.lamina=est,chi,lambda *a,**k:None
    for f in fx: f(w,None,c,None)
    w.estela,w.chispa,w.lamina=o_e,o_c,o_l
cam=Cam((.15,1.30,5.6),(0,1.12,-.2),36); L_=[]; M_=[]
for n,x,g in((1,-1.35,.62),(4,1.35,-.95)):
    s,(ms,fx,l)=armar(w,n,T,(x,0,0),g,1.); V,I=junta_m(ms); M_.append((V,I)); captura(fx,cam); L_+=[(p,r,c) for p,r,c in l]
A_=arena3d()+[suelo(w,'p_ciudad' if False else 'estr',24.,0,0,40,.0,K=(.34,.32,.38,0)).mover(p=(0,.0015,0))]; V,I=junta_m([m for m in A_]); M_.append((V,I))
sp=np.concatenate(FX['sp']).astype(f4); tv=np.concatenate(FX['tv']); tc=np.concatenate(FX['tc']); ti=np.concatenate(FX['ti']).astype(np.uint32); L_.sort(key=lambda z:-float(np.sum(z[2]))*z[1]); L_=L_[:8]
VP=cam.M(1280/720)
with open('escena.bin','wb') as f:
    f.write(struct.pack('<4i',len(M_),len(L_),len(sp),len(tv)))
    for V,I in M_: f.write(struct.pack('<2i',len(V),len(I)*3)); f.write(V.tobytes()); f.write(I.tobytes())
    for p,r,c in L_: f.write(struct.pack('<7f',*p,r,*c))
    f.write(sp.tobytes()); f.write(np.concatenate([tv,tc],1).astype(f4).tobytes()); f.write(struct.pack('<i',ti.size)); f.write(ti.tobytes()); f.write(np.asarray(VP,f4).tobytes()); f.write(np.asarray(cam.p,f4).tobytes())
print('mallas',[(len(V),len(I)) for V,I in M_],'luces',len(L_),'chispas',len(sp),'cintas',len(tv),'%.1f MB'%(__import__('os').path.getsize('escena.bin')/1e6)); print(VP.round(3))
