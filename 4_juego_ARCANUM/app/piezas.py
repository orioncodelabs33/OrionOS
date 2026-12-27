"""Separa cada mago en piezas para el modo Crear mago: C cuerpo, D cabeza propia, K lo que lleva en la cabeza, R ropa, A lo que lleva en las manos, O lo que le da vueltas. Guarda una marca por vertice en datos/piezas.bin (detalle fino y liviano)."""
import sys; sys.argv=['x']; from exporta_magos import *; import struct
from scipy.sparse import coo_matrix; from scipy.sparse.csgraph import connected_components as cc
SEN=[]
class FigP(FigX):
    def __init__(s,*a,**k): super().__init__(*a,**k); s.propio=[]
    def _m(s,f,a,k): i=len(s.ms); r=f(*a,**k); s.propio+=list(range(i,len(s.ms))); return r
    def cuerpo(s,*a,**k): return s._m(super().cuerpo,a,k)
    def ojos(s,*a,**k): return s._m(super().ojos,a,k)
    def nucleo(s,*a,**k): return s._m(super().nucleo,a,k)
def corre2(n,t=1.3): s=FigP(w,DATOS[n-1],t,0); s.POSE={'resp':0.}; getattr(M3,f'd{n}')(s); getattr(AD,f'e{n}',lambda q:0)(s); return s
quita('loba','oveja','atremexus','garra')
V32=np.dtype([('p','<i2',(3,)),('p_','<i2'),('n','i1',(4,)),('c','u1',(4,)),('m','u1',(4,)),('e','u1',(4,)),('b','u1',(4,)),('w','u1',(4,))]); assert V32.itemsize==32
def lee(n):
    d=open(SAL+'m%02d.bin'%n,'rb').read(); o=4+9*4+8+12+12+33*4; L=[]
    for k in range(2):
        nv,ni=struct.unpack_from('<2i',d,o); o+=8; st=40 if k==0 and d[:4]==b'MAG2' else 32; V=np.frombuffer(np.frombuffer(d,np.uint8,nv*st,o).reshape(nv,st)[:,:32].tobytes(),V32); o+=nv*st; I=np.frombuffer(d,'<u2',ni,o).astype(int); o+=ni*2+(ni%2)*2; L.append((V,I.reshape(-1,3)))
    return L
def rasgos(V,P): return np.concatenate([P,V['n'][:,:3]/127*.015,V['c'][:,:3]/255*.05,V['m']/255*.05,V['e'][:,:3]/255*.03],1)
TODO=[]; RES={}
for n in range(1,34):
    s=corre2(n); X=[];kd=[]; tela={j for j,_,_ in s.partes}
    for i,m in enumerate(s.ms):
        if not len(m.I): continue
        q=atributos(m,np.zeros(len(m.V))); X.append(rasgos(q,m.V.astype(float))); kd.append(np.full(len(m.V),0 if i in set(s.propio) else 1 if i in tela else 2))
    X=np.concatenate(X); kd=np.concatenate(kd); T=cKDTree(X); cu=[]
    for V,I in lee(n):
        P=V['p']/32767.*4; k=kd[T.query(rasgos(V,P))[1]]; wo=np.argmax(V['w'],1); b=V['b'][np.arange(len(V)),wo].astype(int)
        _,sol=np.unique(np.round(P*8000).astype(np.int64),axis=0,return_inverse=True); sol=sol.ravel(); t=sol[I]; nn=sol.max()+1; g=coo_matrix((np.ones(len(t)*2),(np.r_[t[:,0],t[:,1]],np.r_[t[:,1],t[:,2]])),(nn,nn)); nc,co=cc(g,False); cv=co[sol]
        e=np.zeros(len(V),np.uint8)
        for c in range(nc):
            i=np.where(cv==c)[0]
            if not len(i): continue
            kk=np.bincount(k[i],minlength=3).argmax(); bb=np.bincount(b[i],weights=None,minlength=17).argmax()
            tt=np.bincount(V['m'][i,3]>>5,minlength=8).argmax(); e[i]=(1 if bb==3 else 0) if kk==0 else 3 if kk==1 else 2 if bb==3 else (3 if tt==2 and n in(5,17,18,21,22,24,26,30) else 4) if bb in(6,9) else 5 if bb==16 else 3
        cu.append((e,I))
    TODO.append([e.tobytes() for e,_ in cu]); RES[n]=[np.bincount(e[I[:,0]],minlength=6).tolist() for e,I in cu]; print('%2d %-11s'%(n,DATOS[n-1]['nombre']),'cuerpo %5d cabeza %4d | gorro %4d ropa %4d manos %4d alrededor %4d'%tuple(RES[n][0]),'| liviano',RES[n][1],flush=True)
with open(SAL+'piezas.bin','wb') as f:
    for a,b in TODO: f.write(struct.pack('<2i',len(a),len(b))+a+b'\0'*(-len(a)%4)+b+b'\0'*(-len(b)%4))
print(os.path.getsize(SAL+'piezas.bin')/1024,'KB')
