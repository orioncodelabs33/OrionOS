"""Arenas 2.0: cada pared, piedra y metal con su propia textura, iluminada con trazado de rayos (sol, luces, dos rebotes, reflejos). Uso: python3 horno2.py [numeros]"""
import sys,os,time,math,struct,ctypes as C,threading
ARG=[int(a) for a in sys.argv[1:] if a.isdigit()]; OP=[a for a in sys.argv[1:] if not a.isdigit()]; sys.argv=['x']
sys.path[:0]=['/orion/juego/horno','/orion/juego/app','/orion/juego/motor','/orion/juego/film']
import numpy as np,cv2,xatlas; import arenas as A; from motor import Malla,rot; import hornea as H0
f4=np.float32; TAU=2*math.pi; EXT=12.; A_=np.asarray; AQUI='/orion/juego/horno/'
L=C.CDLL(AQUI+'libhorno.so'); R=C.CDLL(AQUI+'rast.so'); L.escena.restype=C.c_void_p; L.mundo.restype=C.c_void_p
P_=lambda a:a.ctypes.data_as(C.c_void_p) if a is not None else None; cont=lambda a,t=f4:np.ascontiguousarray(a,t)
def par(f,n,paso=65536):
    """reparte f(i0,i1) entre los dos nucleos"""
    q=list(range(0,n,paso)); k=[0]; c=threading.Lock()
    def w():
        while True:
            with c:
                if k[0]>=len(q): return
                i=q[k[0]]; k[0]+=1
            f(i,min(n,i+paso))
    T=[threading.Thread(target=w) for _ in range(2)]; [t.start() for t in T]; [t.join() for t in T]
# ---------------------------------------------------------------- que es cada pieza
def _marca(f,t):
    def g(*a,**k):
        r=f(*a,**k); [setattr(m,'tg',t) for m in (r if isinstance(r,(list,tuple)) else [r])]; return r
    return g
for _n in('roca','columna','bloque','monte','pasto','arbol','cadena','cuenco','coral','costillar','hueso_','craneo','cortina','lapida','engr','torno','caja','tubo','lamina','esfera','cono','extruir','seta','aro','raya'):
    if hasattr(A,_n): setattr(A,_n,_marca(getattr(A,_n),_n))
_pon=A.Ar.pon
def pon(s,m,*a,**k):
    if isinstance(m,(list,tuple)): [pon(s,x,*a,**k) for x in m]; return
    if not hasattr(s,'tg'): s.tg=[]
    n0=len(s.g); _pon(s,m,*a,**k); s.tg+=[getattr(m,'tg',None)]*(len(s.g)-n0)
A.Ar.pon=pon
def cerca(K,q,e=.06): return np.abs(A_(K)-A_(q)).max()<e
def tipo(n,tg,q):
    m,det,met,g,em,emB=q; K=m.K[:,:3].mean(0); mat=m.mat; t=np.ptp(m.V,0); T=t.max(); c=m.V.mean(0); r=math.hypot(c[0],c[2])
    if em is not None and mat!='o': return 11 if det>.5 else 15
    if tg=='roca': return 0 if n==10 else 3
    if tg=='monte': return 13
    if tg=='pasto' or mat=='h': return 14
    if mat=='t': return 8
    if tg=='cortina': return 8
    if tg in('costillar','hueso_','craneo'): return 9
    if tg=='coral': return 10
    if tg=='cuenco': return 6
    if tg=='cadena': return 5
    if mat=='o': return 6
    if n==0: return 0 if mat=='n' else 2 if T>15 else 1
    if n==1: return 21 if T>4 and tg=='torno' else 5
    if n==2: return 3
    if n==3: return 5 if cerca(K,(.13,.08,.055),.03) else 4
    if n==4: return 7
    if n==5: return 22 if tg=='columna' else 20 if T>6 else 4
    if n==6: return 1 if cerca(K,(.60,.36,.24),.05) else 22 if tg=='columna' else 18
    if n==7: return 0 if mat=='n' and K.max()<.06 else 5 if mat=='n' else 6
    if n==8:
        if tg=='lapida': return 1
        if mat=='n': return 0 if K.max()<.02 else 5
        if tg=='arbol': return 7
        if tg=='caja': return 19
        if tg=='torno': return 16
        if tg=='tubo': return 9 if K.max()>.5 and T>2 else 0
        return 1
    if n==9:
        if tg=='roca': return 3
        if tg=='torno': return 17 if r<1 and T>20 and t[1]>8 else 21 if T>12 else 5 if K[2]>K[0] else 4
        if tg=='caja': return 17 if t[1]>5.5 and T>5.5 and mat=='p' and K[0]<.16 and t[1]<8 else 4 if T<1.2 and mat=='p' else 21 if T>5 else 5
        return 5
    if n==10: return 20 if T>60 else 4 if cerca(K,(.58,.40,.22),.05) or cerca(K,(.33,.185,.095),.04) or (tg=='lamina' and T<4) else 12 if tg=='lamina' else 0
    if n==11: return 0 if mat=='n' else 12
    return 1
# numero viejo de material -> (clase para el sombreado, capa de la biblioteca)
CLA={0:(0,-1),1:(1,2),2:(1,0),3:(14,3),4:(2,5),20:(2,4),5:(3,7),21:(3,6),6:(4,7),7:(5,8),8:(6,9),9:(7,12),10:(7,12),11:(8,-1),12:(9,-1),13:(10,14),14:(11,14),15:(12,-1),16:(1,13),17:(1,1),18:(13,10),19:(1,0),22:(13,15)}
MUS={0:.75,1:0,2:0,3:.55,4:.95,5:0,6:.18,7:0,8:1.25,9:0,10:0,11:0}; OXI={1:-.02,3:.30,8:.12,9:.03,7:-.1,0:.05}
def mapa(x,Smat):
    """coordenadas de la textura que se repite, en metros, por esquina de triangulo"""
    I=x['I']; P=x['Vw'][I].astype(float); O=None if x['O'] is None else x['O'][I].astype(float); S=Smat[x['ca']]; tg=x['tg']; V=x['Vw']; T=np.ptp(V,0).max(); c=V.mean(0); g=np.random.default_rng(x['se']+5); co=g.uniform(0,S,2)
    fn=np.cross(P[:,1]-P[:,0],P[:,2]-P[:,0]); fn/=np.maximum(np.linalg.norm(fn,axis=1,keepdims=True),1e-12)
    def giro(a): d=a-a[:,:1]; return a[:,:1]+(d+np.pi)%(2*np.pi)-np.pi
    if tg=='torno' and T>12 and math.hypot(c[0],c[2])<1.5: # muros en ronda
        Rm=max(1,round(12.*TAU/S))*S/TAU; a=giro(np.arctan2(P[...,2],P[...,0])); h=np.abs(fn[:,1])>.7; v=np.where(h[:,None],np.hypot(P[...,0],P[...,2]),P[...,1]); return np.stack([a*Rm,v],-1)
    if O is not None and tg in('tubo','arbol','cadena','coral','costillar','hueso_','columna','torno','cuenco','esfera','cono'):
        a=giro(np.arctan2(O[...,2],O[...,0])); r=max(np.median(np.hypot(O[...,0],O[...,2])),.02); 
        if x['ca']==15: k=(3 if r>.33 else 2)*S/TAU
        else: q=TAU*r/S; k=(max(1,round(q)) if q>.6 else max(.25,round(q*4)/4))*S/TAU
        fo=np.cross(O[:,1]-O[:,0],O[:,2]-O[:,0]); fo/=np.maximum(np.linalg.norm(fo,axis=1,keepdims=True),1e-12); tapa=np.abs(fo[:,1])>.85; q=np.stack([a*k,O[...,1]],-1); q[tapa]=O[tapa][...,[0,2]]
        if x['cl']==2: q=q[...,::-1]
        return q+co*(x['ca']!=15)
    if tg=='monte': return P[...,[0,2]]+co
    if O is not None and tg in('lamina','cortina'): q=O[...,:2]; return (q[...,::-1] if x['cl']==2 else q)+co
    if O is not None: # caja y demas: plano segun la cara, en los ejes propios
        fo=np.cross(O[:,1]-O[:,0],O[:,2]-O[:,0]); ax=np.abs(fo).argmax(1); e=np.ptp(x['O'],0); q=np.empty(P.shape[:2]+(2,))
        for k in range(3):
            m=ax==k; a,b=[(2,1),(0,2),(0,1)][k]
            if x['cl']==2 and e[b]>e[a]: a,b=b,a
            q[m]=np.stack([O[m][...,a],O[m][...,b]],-1)
        return q+co
    # sin ejes propios: tangente horizontal y hacia arriba
    h=np.abs(fn[:,1])>.75; t=np.stack([-fn[:,2],0*fn[:,0],fn[:,0]],1); t/=np.maximum(np.linalg.norm(t,axis=1,keepdims=True),1e-9); t[h]=[1,0,0]; b=np.cross(fn,t); b[h]=[0,0,1]; o=P.mean(1,keepdims=True)*0; return np.stack([((P-o)*t[:,None]).sum(-1),((P-o)*b[:,None]).sum(-1)],-1)+co
TOPE={7:18000,8:19000,9:17500,4:18500} # triangulos por arena
def arma(n,W=2048,tope=0,ver=1):
    tope=tope or TOPE.get(n,19000)
    t0=time.time(); s=A.ARENAS[n](); O0=[q[0].O if len(q[0].O)==len(q[0].V) else None for q in s.g]; V0=[q[0] for q in s.g]; s=A.ajusta(s,tope); O0=[o if q[0] is v else None for o,q,v in zip(O0,s.g,V0)]; H0.orienta(s); # los ejes propios solo sirven si la pieza no se alivianó
    assert len(s.tg)==len(s.g),(len(s.tg),len(s.g)); X=[]
    for i,(q,tg) in enumerate(zip(s.g,s.tg)):
        m,det,met,g,em,emB=q; V=m.V.astype(f4); N=m.N.astype(f4); N/=np.maximum(np.linalg.norm(N,axis=1,keepdims=True),1e-9); I=m.I.astype(np.int32); Ro,p=H0.movil(s,g) if g>=2 else (np.eye(3),np.zeros(3)); Vw=(V@Ro.T+p).astype(f4); Nw=(N@Ro.T).astype(f4)
        ti=tipo(n,tg,q); X.append(dict(O=None if O0[i] is None else A_(O0[i],f4),V=V,N=N,I=I,K=m.K[:,:3].astype(f4),Vw=Vw,Nw=Nw,ti=ti,cl=CLA[ti][0],ca=CLA[ti][1],g=g,em=em,emB=emB,det=det,met=met,do=bool(m.doble),se=i,tg=tg,mat=m.mat))
    # escenas: todo junto + piso
    nv=np.cumsum([0]+[len(x['V']) for x in X]); VA=cont(np.concatenate([x['Vw'] for x in X])); IA=cont(np.concatenate([x['I']+nv[i] for i,x in enumerate(X)]),np.int32); GA=np.concatenate([np.full(len(x['I']),x['g']) for x in X]); PA=np.concatenate([np.full(len(x['I']),i) for i,x in enumerate(X)]); DA=np.concatenate([np.full(len(x['I']),x['do']) for x in X]).astype(np.uint8)
    e=s.rp+.04; b_=np.linspace(0,TAU,73)[:-1]; pv=np.concatenate([np.zeros((1,3)),np.stack([e*np.cos(b_),0*b_,e*np.sin(b_)],1)]).astype(f4); # el piso es un disco: lo de afuera se ve aunque este mas bajo
    VB=cont(np.concatenate([VA,pv,np.zeros((2,3),f4)])); nb=len(VA); pI=A_([[nb,nb+1+(k+1)%72,nb+1+k] for k in range(72)],np.int32)
    s.hayB=bool((GA==1).any()); IB=cont(np.concatenate([IA,pI]),np.int32); I0=IB.copy(); I0[:len(IA)][GA==1]=nb # las que aparecen al romperse, aplastadas en un punto
    sB=L.escena(P_(VB),len(VB)-2,P_(IB),len(IB)); s0=L.escena(P_(VB),len(VB)-2,P_(I0),len(I0)) if s.hayB else sB
    g=np.random.default_rng(1); nc=2048; a=g.uniform(0,TAU,nc); r=np.sqrt(g.random(nc))*min(s.rp-.4,10.6); CA=np.stack([r*np.cos(a),.15+5.6*g.random(nc)**1.5,r*np.sin(a)],1); CA=cont(CA); ve=np.ones(len(IA),np.uint8)
    par(lambda i,j:L.vistos(C.c_void_p(s0),P_(VB),P_(IB),i,j,P_(CA),nc,P_(DA),P_(ve)),len(IA),512)
    if s.hayB: v2=ve.copy(); par(lambda i,j:L.vistos(C.c_void_p(sB),P_(VB),P_(IB),i,j,P_(CA),nc,P_(DA),P_(v2)),len(IA),512); ve=np.where(GA==1,v2,ve)
    ve[GA>=2]=1; t1=time.time()
    # reparto de la textura
    at=xatlas.Atlas(); US=[]; area=0
    for i,x in enumerate(X):
        k=ve[PA==i].astype(bool)
        if not k.any(): continue
        I=x['I'][k]; u,iv=np.unique(I.ravel(),return_inverse=True); iv=iv.reshape(-1,3).astype(np.uint32); r=np.hypot(x['Vw'][u,0],x['Vw'][u,2]); d=max(np.median(r),6.); f=float(np.clip(12.5/d,.10,1.25))**.9*(.35 if x['ti']==15 else 1.)*(.6 if x['ti'] in(14,) else 1.)*(.8 if n==11 else 1.); 
        if x['g']>=2 and r.max()<9: f=1.2
        Vp=x['V'][u]*f; at.add_mesh(cont(Vp),cont(iv,np.uint32),cont(x['N'][u])); US.append((i,u)); e1=Vp[iv[:,1]]-Vp[iv[:,0]]; e2=Vp[iv[:,2]]-Vp[iv[:,0]]; area+=np.linalg.norm(np.cross(e1,e2),axis=1).sum()/2
    co=xatlas.ChartOptions(); co.max_iterations=1; co.max_cost=3.5; co.normal_deviation_weight=1.6; co.normal_seam_weight=2.; po=xatlas.PackOptions(); po.padding=3; po.bilinear=True; po.rotate_charts=True; po.create_image=False; po.resolution=0; tp=math.sqrt(.66*W*W/area); 
    for k in range(9):
        po.texels_per_unit=tp; at.generate(co,po); M=max(at.width,at.height)
        if ver: print('  atlas',k,'tpu %.1f'%tp,at.width,at.height,'islas',at.chart_count,'uso %.2f'%np.max(at.utilization),'%.0fs'%(time.time()-t0),flush=True)
        if M<=W and M>W*.965: break
        tp*=W*.985/M if k<6 else min(1.,W*.97/M)
        if M<=W and k>=6: break
    s.IA=IA; s.X=X; s.sc=(s0,sB); s.VB=VB; s.IB=IB; s.I0=I0; s.at=at; s.US=US; s.ve=ve; s.PA=PA; s.GA=GA; s.tp=tp
    if ver: print(n,s.nom,'piezas',len(X),'tri',len(IA),'vistos',int(ve.sum()),'%.0fs vis %.0fs atlas'%(t1-t0,time.time()-t1),flush=True)
    return s
# ---------------------------------------------------------------- hornear
import mater; from astc_encoder import *; import astc_encoder as ae
SM,MM,HM=None,None,None; _tj=[]
def biblioteca():
    global SM,MM,HM
    if SM is not None: return
    SM,MM,HM=mater.todas(); q=MM.copy()
    for l in range(7):
        z=cont(q); _tj.append(z); L.teja(l,P_(z),z.shape[1]); w=z.shape[1]; q=q.reshape(16,w//2,2,w//2,2,7).mean((2,4))
def esc_teja(tp,f): return np.log2(np.maximum(1024/SM/(tp),1e-3))
cielos=H0.cielos; EPO=(0.,1.65,0.)
def rasteriza(U,I,W):
    T=np.empty((W,W),np.int32); B=np.empty((W,W,2),f4); R.rast(P_(cont(U*W)),P_(cont(I,np.int32)),len(I),W,P_(T),P_(B)); return T,B
def hornea(n,W=2048,ver=1):
    t0=time.time(); biblioteca(); s=arma(n,W,ver=0); X=s.X; [F.__setitem__('nieb',(F['nieb'][0],F['nieb'][1]*NIEB.get(n,1.),F['nieb'][2])) for F in(s.A,s.B)]; at=s.at; tp=s.tp; caras=[s.A,s.B]; L.ajustes(n,C.c_float(MUS.get(n,0)),C.c_float(OXI.get(n,0))); aw,ah=at.width,at.height; print(n,s.nom,'atlas %dx%d %.1f/m'%(aw,ah,tp),'islas',at.chart_count,'%.0fs'%(time.time()-t0),flush=True)
    # esquinas de los triangulos visibles, con las dos coordenadas de textura
    Cq={k:[] for k in('Pl','Nl','Pw','Nw','K','A','T','cl','ca','se','ea','eb','do','g','met','fd')}; TU=np.full((len(s.IB),6),-1.,f4)
    for k,(i,u) in enumerate(s.US):
        x=X[i]; vm,ix,uv=at[k]; m=s.ve[s.PA==i].astype(bool); I=x['I'][m]; assert len(ix)==len(I); uv=uv*A_([aw/W,ah/W]) if uv.max()<=1.001 else uv/W; a=uv[ix].astype(f4); y=dict(x); y['I']=I; y['ca']=11 if x['cl']==8 else x['ca']; t=mapa(y,SM)/SM[y['ca']] if y['ca']>=0 else np.zeros((len(I),3,2)); t-=np.round(t.mean((0,1))); nt=len(I)
        TU[np.where(s.PA==i)[0][m]]=a.reshape(nt,6); [Cq[a_].append(b_) for a_,b_ in(('Pl',x['V'][I]),('Nl',x['N'][I]),('Pw',x['Vw'][I]),('Nw',x['Nw'][I]),('K',x['K'][I]),('A',a),('T',t.astype(f4)),('cl',np.full(nt,x['cl'],np.int8)),('ca',np.full(nt,x['ca'],np.int8)),('se',np.full(nt,x['se'],np.int16)),('ea',np.tile(A_(x['em'] if x['em'] is not None else (0,0,0),f4),(nt,1))),('eb',np.tile(A_(x['emB'] if x['emB'] is not None else (0,0,0),f4),(nt,1))),('do',np.full(nt,x['do'],np.uint8)),('g',np.full(nt,x['g'],np.int16)),('met',np.full(nt,x['met'],f4)))]
    Cq={k:np.concatenate(v) for k,v in Cq.items() if v}; nT=len(Cq['cl'])
    # tangentes de la textura en el mundo
    P=Cq['Pw'].astype(float); T=Cq['T'].astype(float)*np.where(Cq['ca']>=0,SM[Cq['ca'].clip(0)],1.)[:,None,None]; e1=P[:,1]-P[:,0]; e2=P[:,2]-P[:,0]; d1=T[:,1]-T[:,0]; d2=T[:,2]-T[:,0]; de=d1[:,0]*d2[:,1]-d2[:,0]*d1[:,1]; ok=np.abs(de)>1e-10; q=np.where(ok,1/np.where(ok,de,1),0)[:,None]; tg=(e1*d2[:,1:]-e2*d1[:,1:])*q; bg=(e2*d1[:,:1]-e1*d2[:,:1])*q; lim_=lambda v:v/np.maximum(np.linalg.norm(v,axis=1,keepdims=True),1e-9)*np.minimum(np.linalg.norm(v,axis=1,keepdims=True),1.3); TB=cont(np.concatenate([lim_(tg),lim_(bg)],1))
    ar3=np.linalg.norm(np.cross(e1,e2),axis=1); aU=Cq['A'].astype(float)*W; arU=np.abs((aU[:,1,0]-aU[:,0,0])*(aU[:,2,1]-aU[:,0,1])-(aU[:,1,1]-aU[:,0,1])*(aU[:,2,0]-aU[:,0,0])); den=np.sqrt(np.maximum(arU,1e-9)/np.maximum(ar3,1e-9)) # texels por metro
    niv=np.where(Cq['ca']>=0,np.log2(np.maximum(1024/SM[Cq['ca'].clip(0)]/np.maximum(den,1.),1.)),0.).astype(f4)
    def puntos(w):
        Tm,B=rasteriza(Cq['A'].reshape(-1,2),np.arange(nT*3).reshape(-1,3),w); ix=np.where(Tm.ravel()>=0)[0]; t=Tm.ravel()[ix]; b=B.reshape(-1,2)[ix]; b=np.stack([1-b[:,0]-b[:,1],b[:,0],b[:,1]],1)[...,None]; f=lambda a:cont((a[t]*b).sum(1)); N=f(Cq['Nw']); N/=np.maximum(np.linalg.norm(N,axis=1,keepdims=True),1e-9); uv=f(Cq['T']); lv=niv[t]+math.log2(W/w); M=np.full(w*w,-1,np.int32); M[ix]=np.arange(len(ix)); return dict(ix=ix,t=cont(t,np.int32),P=f(Cq['Pw']),N=cont(N),K=f(Cq['K']),UV=cont(np.concatenate([uv,lv[:,None]],1)),cl=cont(Cq['cl'][t],np.int8),ca=cont(Cq['ca'][t],np.int8),se=cont(Cq['se'][t],np.int16),do=cont(Cq['do'][t],np.uint8),ea=cont(Cq['ea'][t]),eb=cont(Cq['eb'][t]),g=Cq['g'][t],M=M.reshape(w,w),w=w)
    G1=puntos(W//2); PW=512; c=(np.arange(PW)+.5)/PW*2*EXT-EXT; X1,Z1=np.meshgrid(c,c); def_=np.hypot(X1,Z1)<s.rp+.25
    def suelo(w,h=.004): c=(np.arange(w)+.5)/w*2*EXT-EXT; Xa,Za=np.meshgrid(c,c); m=np.hypot(Xa,Za)<s.rp+.30; ix=np.where(m.ravel())[0]; k=len(ix); P=cont(np.stack([Xa.ravel()[ix],np.full(k,h),Za.ravel()[ix]],1)); N=np.zeros((k,3),f4); N[:,1]=1; z=np.zeros(k,f4); M=np.full(w*w,-1,np.int32); M[ix]=np.arange(k); return dict(ix=ix,t=np.zeros(k,np.int32),P=P,N=N,K=cont(np.tile(A_(s.Kp,f4)*.9,(k,1))),UV=np.zeros((k,3),f4),cl=np.full(k,15,np.int8),ca=np.full(k,-1,np.int8),se=np.zeros(k,np.int16),do=np.zeros(k,np.uint8),ea=np.zeros((k,3),f4),eb=np.zeros((k,3),f4),g=np.zeros(k,int),M=M.reshape(w,w),w=w)
    F1=suelo(PW); LUZ=[]; ci=[]; res=[]
    if s.grieta: gV,gI,segs=H0.grietas(s); gcol=A_(s.grieta[2],float)
    for ca in(0,1):
        F=caras[ca]; LU=cont(np.concatenate([np.concatenate([p,[r],A_(col)*(kb if ca else 1)*F['kl']]) for p,r,col,kb,tit in s.L]).reshape(-1,7) if s.L else np.zeros((1,7))); LUZ.append((LU,len(s.L))); sk=np.minimum(cielo_n(n,'AB'[ca],s,True),3.); ci.append(cont(cv2.resize(sk,(256,128),interpolation=cv2.INTER_AREA)))
    EMA=[cont(np.concatenate([Cq['ea'],Cq['eb']][ca:ca+1]) if 0 else (Cq['ea'] if ca==0 else Cq['eb'])) for ca in(0,1)]; oj=cont(EPO)
    def sombrea(G,ca,modo,E,D,AO,BO,SV,al=False):
        k=len(G['ix']); O=np.empty((k,3),f4); AL=np.empty((k,3),f4) if al else None; em=G['ea'] if ca==0 else G['eb']; F=caras[ca]; LU,nl=LUZ[ca]; S_=cont(F['sol']); LC=cont(F['lc']); par(lambda i,j:L.pinta(C.c_void_p(mu[ca]),modo,i,j,P_(G['P']),P_(G['N']),P_(G['K']),P_(G['UV']),P_(G['t']),P_(TB),P_(G['cl']),P_(G['ca']),P_(G['se']),P_(em),P_(G['do']),P_(E),P_(D),P_(AO),P_(BO),P_(SV),P_(S_),P_(LC),P_(LU),nl,C.c_float(1/tp),P_(oj),P_(O),P_(AL)),k,16384); return (O,AL) if al else O
    def sol_(G,ca,nr): k=len(G['ix']); O=np.empty(k,f4); par(lambda i,j:L.sol(C.c_void_p(s.sc[ca]),i,j,P_(G['P']),P_(G['N']),P_(cont(caras[ca]['sol'])),C.c_float(.020 if n not in(4,8,10) else .035),nr,P_(G['do']),P_(O)),k); return O
    def junta_(G,ca,nr,sem,tope=5.): k=len(G['ix']); E=np.empty((k,3),f4); D=np.empty((k,3),f4); AO=np.empty(k,f4); par(lambda i,j:L.junta(C.c_void_p(mu[ca]),i,j,P_(G['P']),P_(G['N']),nr,sem,P_(E),P_(D),P_(AO),C.c_float(tope)),k,16384); return E,D,AO
    w1=W//2; k1=len(G1['ix']); BO1=np.empty(k1,f4); par(lambda i,j:L.filos(C.c_void_p(s.sc[1]),i,j,P_(G1['P']),P_(G1['N']),20,C.c_float(.11),P_(BO1)),k1); BO1[np.isin(G1['cl'],(5,6,9,10,11,12,8))]=0; kf=len(F1['ix']); cf=np.zeros(kf,f4); mu=[]; RAS=[]
    for ca in(0,1):
        RA=np.zeros((w1*w1,3),f4); RP=np.zeros((PW*PW,3),f4); RAS.append((RA,RP)); su=cont(caras[ca]['cie'][2]); RAS.append(su); mu.append(L.mundo(C.c_void_p(s.sc[ca]),P_(cont(TU)) if 0 else P_(TU),len(s.IA) if hasattr(s,'IA') else int((s.PA>=0).sum()),P_(RA),w1,P_(RP),PW,C.c_float(EXT),C.c_float(s.rp+.2),P_(su),P_(ci[ca]),256,128))
    for ca in(0,1):
        RA,RP=RAS[ca*2]; su=RAS[ca*2+1]; sv=sol_(G1,ca,6); sf=sol_(F1,ca,8); E=np.zeros((k1,3),f4); D=np.zeros((k1,3),f4); D[:]=G1['N']; Ao=np.ones(k1,f4); Ef=np.zeros((kf,3),f4); Df=F1['N'].copy(); Aof=np.ones(kf,f4)
        for pas in range(3):
            O=sombrea(G1,ca,0,E,D,Ao,BO1,sv); RA[G1['ix']]=np.minimum(O,6.); Q=RA.reshape(w1,w1,3); m=(G1['M']>=0).astype(np.uint8); Q2=np.empty_like(Q); m2=np.empty_like(m); R.estira(P_(Q),P_(m),w1,3,2,P_(Q2),P_(m2)); Of=sombrea(F1,ca,0,Ef,Df,Aof,cf,sf); RP[F1['ix']]=np.minimum(Of,6.)
            if pas==0: # las caras que nunca se ven: color medio de su pieza
                me=RA[G1['ix']].mean(0)*.6; mal=np.where(TU[:,0]<0)[0]; z=w1*w1-1; RA[z]=me; TU[mal]=(w1-.5)/w1
            if pas<2: E,D,Ao=junta_(G1,ca,40,pas+1,4.); Ef,Df,Aof=junta_(F1,ca,40,pas+7,4.)
        E,D,Ao=junta_(G1,ca,224,21); res.append((E,D,Ao,sv)); print('   cara','AB'[ca],'luz lista %.0fs'%(time.time()-t0),flush=True)
    s.dat=dict(Cq=Cq,G1=G1,BO1=BO1,res=res,mu=mu,RAS=RAS,puntos=puntos,suelo=suelo,sombrea=sombrea,sol_=sol_,junta_=junta_,TB=TB,niv=niv,den=den,W=W,w1=w1,ci=ci,LUZ=LUZ,TU=TU,PW=PW,t0=t0); return s
def tong(g): g=np.minimum(g,2.2); return g*(1.4686+g*(.1444*g-.7778))
def sube(M1,datos,W):
    """de los puntos a media definicion a una imagen entera, sin huecos"""
    w=M1.shape[0]; ch=datos.shape[1]; q=np.zeros((w,w,ch),f4); m=(M1>=0).astype(np.uint8); q[M1>=0]=datos[M1[M1>=0]]; q2=np.empty_like(q); m2=np.empty_like(m); R.estira(P_(q),P_(m),w,ch,4,P_(q2),P_(m2)); return cv2.resize(q,(W,W),interpolation=cv2.INTER_LINEAR)
def muro(s,ca,w):
    """textura final de las paredes de una cara, en luz lineal"""
    d=s.dat; G1=d['G1']; E,D,Ao,sv=d['res'][ca]; q=np.concatenate([E,D,Ao[:,None],d['BO1'][:,None]],1).astype(f4); o=np.empty_like(q); R.alisa(P_(cont(q)),P_(G1['M']),P_(G1['P']),P_(G1['N']),d['w1'],8,2,C.c_float(2.6/s.tp),P_(o)); im=sube(G1['M'],o,w); G=d['puntos'](w) if w!=d['w1'] else G1; v=im.reshape(-1,8)[G['ix']]; sv=d['sol_'](G,ca,24); O=d['sombrea'](G,ca,1,cont(v[:,:3]),cont(v[:,3:6]),cont(v[:,6]),cont(v[:,7]),sv); r=np.zeros((w,w,3),f4); m=(G['M']>=0).astype(np.uint8); r.reshape(-1,3)[G['ix']]=O; r2=np.empty_like(r); m2=np.empty_like(m); R.estira(P_(r),P_(m),w,3,5,P_(r2),P_(m2)); return r,m
import cielo2; _ck={}
def cielo_n(n,k,s,env=False):
    """cielo de la arena en luz lineal. env: vuelta entera de -30 a 90 grados, chico, para iluminar; si no, de -10 a 60 para mostrar"""
    if (n,k,env) in _ck: return _ck[n,k,env]
    if (n,k) in cielo2.CI:
        if env: o=cielo2.pinta(n,k,512,256,2,-30.,90.)
        else: o=cielo2.pinta(n,k,3072,512,4) if k=='A' else cielo2.pinta(n,k,2048,342,4)
    else:
        o=cielos.cielo(n,k,s)*1.1
        if not env: H=o.shape[0]; y=((np.arange(300)+.5)/300*70-10+30)/120*H-.5; o=cv2.remap(o.astype(f4),np.broadcast_to(np.arange(o.shape[1],dtype=f4),(300,o.shape[1])).copy(),np.broadcast_to(y[:,None].astype(f4),(300,o.shape[1])).copy(),cv2.INTER_LINEAR)
    _ck[n,k,env]=o.astype(f4); return _ck[n,k,env]
EXPO={6:.50,2:1.15,3:.9,9:1.5} # cuanto se expone cada arena
EXPP={6:(.46,.78)} # y ademas el piso, por cara
NIEB={0:.55,1:.45,2:.40,3:.40,4:.62,6:.8,7:.8,8:.50,9:.42,10:.8}
CR={11:11} # la lava se mueve: su dibujo va entero en la textura que se repite
SAL='/orion/juego/app/datos/'; IDL=H0.IDL
def astc(im,b,mips=False,cal=80):
    im=np.ascontiguousarray(im); o=[]; k=im
    while True:
        h,w=k.shape[:2]; k=np.ascontiguousarray(k); c=ae.ASTCContext(ae.ASTCConfig(ae.ASTCProfile.LDR,b,b,1,cal)); q=k.tobytes(); e=c.compress(ae.ASTCImage(ae.ASTCType.U8,w,h,1,q),ae.ASTCSwizzle.from_str('RGBA')); o.append((w,h,e))
        if not mips or min(w,h)<=8: break
        k=cv2.resize(k,(max(1,w//2),max(1,h//2)),interpolation=cv2.INTER_AREA)
    return struct.pack('<4i',im.shape[1],im.shape[0],b,len(o))+b''.join(struct.pack('<i',len(e))+e+b'\0'*(-len(e)%4) for w,h,e in o)
def opaco(x): return np.dstack([x,np.full(x.shape[:2],255,np.uint8)])
def capas_bin():
    """la biblioteca para el juego: lo que le falta a la textura grande (detalle fino)"""
    biblioteca(); o=[]
    for k in (ARG or range(16)):
        q=MM[k]; sg=.55*(1024/SM[k])/42; bl=lambda z:cv2.GaussianBlur(np.tile(z,(3,3))[512:2560,512:2560] if 0 else np.pad(z,128,mode='wrap'),(0,0),sg)[128:-128,128:-128]; nx=q[...,0]-bl(q[...,0]); ny=q[...,1]-bl(q[...,1]); t=q[...,2]*(q[...,4:7]@A_([.3,.59,.11],f4)); r=t/2 if k==11 else .5+.5*np.clip(t/np.maximum(bl(t),.05)-1,-1,1); im=np.dstack([np.clip(.5+.5*nx,0,1),np.clip(.5+.5*ny,0,1),np.clip(r,0,1)]); b=astc(opaco((im*255+.5).astype(np.uint8)),8,True,70); o.append(b); open(SAL+'u%02d.bin'%k,'wb').write(b)
    print('u00-u15 %.2f MB'%(sum(map(len,o))/1e6))
def parte(Q,I,Lm):
    """divide triangulos grandes (la luz de los hechizos se calcula por vertice)"""
    for _ in range(6):
        V=Q[:,:3]; E=np.stack([np.linalg.norm(V[I[:,i]]-V[I[:,(i+1)%3]],axis=1) for i in range(3)],1); c=V[I].mean(1); r=np.hypot(c[:,0],c[:,2]); m=E.max(1)>np.where(r<16.5,Lm,1e9)
        if not m.any(): break
        a=E[m].argmax(1); T=I[m]; k_=np.arange(len(T)); i0=T[k_,a]; i1=T[k_,(a+1)%3]; i2=T[k_,(a+2)%3]; k=np.stack([np.minimum(i0,i1),np.maximum(i0,i1)],1); u,iv=np.unique(k,axis=0,return_inverse=True); iv=iv.ravel(); b=len(Q); Q=np.concatenate([Q,(Q[u[:,0]]+Q[u[:,1]])/2]); n=b+iv; I=np.concatenate([I[~m],np.stack([i0,n,i2],1),np.stack([n,i1,i2],1)])
    return Q,I
def rnd(o,sm,M=1024,an=2.2): q=np.random.default_rng(sm); fx=np.fft.fftfreq(M)*M; k=np.hypot(fx[None],fx[:,None]); a=np.where((k>=o[0])&(k<o[1]),1/np.maximum(k,1)**(an/2+.5),0); z=np.real(np.fft.ifft2(np.fft.fft2(q.normal(size=(M,M)))*a)); return ((z-z.mean())/z.std()).astype(f4)
sua=mater.sua
def tinte(n,s,X,Z,Rr,AO):
    """manchas, tierra, musgo, grietas y charcos del piso, sin repetirse"""
    M=X.shape[0]; ti=np.ones((M,M,3),f4)*(1+.13*rnd((1,30),n*5+1)+.055*rnd((20,160),n*5+7)+.035*rnd((160,512),n*5+8))[...,None]; b=sua(s.rp-4.2,s.rp-.2,Rr)[...,None]; suc=np.clip(b[...,0]*.75+1.1*(.92-AO)+.22*rnd((2,40),n+11)*b[...,0],0,1)[...,None]
    col=dict([(0,(.62,.54,.44)),(1,(.70,.66,.62)),(2,(.55,.45,.42)),(3,(.86,.80,.70)),(4,(.60,.62,.52)),(5,(.62,.52,.44)),(6,(.80,.74,.64)),(7,(.66,.58,.46)),(8,(.60,.58,.46)),(9,(.55,.46,.38)),(10,(.88,.80,.66)),(11,(.97,.97,.97))])[n]; ti=ti*(1-suc)+ti*A_(col,f4)*suc
    if MUS.get(n,0)>0 and n not in(6,): u=sua(.35,1.5,rnd((2,60),n+31)+1.5*b[...,0]-1.0+.9*(1-AO)+(MUS[n]-1)*.6)[...,None]; g=rnd((100,512),n+32)[...,None]; K=np.maximum(A_(s.Kp,f4),.02); ti=ti*(1-u*.8)+u*.8*(A_([.075,.095,.030],f4)*(1+.35*g)/K)
    if n in(0,8,3): e=np.exp(-np.abs(rnd((2,50),n+41))/.030)*sua(.4,1.3,rnd((1,9),n+42)); ti*=(1-.45*e)[...,None]
    if n in(4,8): # hojas y ramitas caidas
        g=np.random.default_rng(n+50); im=np.zeros((M,M),f4)
        for k in range(1500 if n==4 else 700): r=s.rp*math.sqrt(g.random()**.8); a=g.uniform(0,TAU); p=((r*math.cos(a)+EXT)/(2*EXT)*M,(r*math.sin(a)+EXT)/(2*EXT)*M); L_=g.uniform(1.5,3.6); cv2.ellipse(im,(int(p[0]*16),int(p[1]*16)),(int(L_*16),int(L_*16*.45)),g.uniform(0,360),0,360,float(g.uniform(.45,1.)),-1,cv2.LINE_AA,4)
        c=A_([.30,.21,.10] if n==4 else [.24,.17,.08],f4)/np.maximum(A_(s.Kp,f4),.02); m=np.clip(im*1.4,0,1)[...,None]*.85; ti=ti*(1-m)+m*c*(.55+.7*im[...,None])
    if n==9: o=sua(1.0,2.2,rnd((3,50),71)); ti*=(1-.55*o)[...,None]
    if n==5: g=np.exp(-((Rr-3.)/2.5)**2)*.10; ti*=(1+g)[...,None]
    ch={0:.74,1:.78,2:.70}.get(n,getattr(s,'charco',1.)) if n not in(5,) else 0; pu=np.clip(.44+.24*rnd((2,24),n*5+2)+.045*rnd((24,200),n*5+3)+(ch-1)*.42,0,1) if ch>0 else np.zeros((M,M),f4); pu*=np.clip((s.rp-Rr)/1.5,0,1)*sua(.27,.42,pu) # charcos definidos: lo apenas humedo queda seco (y se dibuja mas barato)
    if s.dec is not None: ti=s.dec(X,Z,Rr,ti)
    return np.clip(ti,0,3).astype(f4),pu.astype(f4)
def guarda(n,W=2048):
    s=hornea(n,W); d=s.dat; t0=d['t0']; Cq=d['Cq']; caras=[s.A,s.B]; mu=d['mu']; w1=d['w1']; nT=len(Cq['cl']); cr=np.where(Cq['cl']==8,11,Cq['ca'])
    # paredes de las dos caras
    tex=[]; NM=[]
    for ca,w in((0,W),(1,W//2)):
        r,m=muro(s,ca,w); r=np.nan_to_num(r,nan=0.,posinf=6.,neginf=0.)*EXPO.get(n,1.); y=tong(np.sqrt(np.maximum(r,0)+.0002)); nn=min(max(float(np.percentile(y[m>0],99.85)),.05),1.); NM.append(nn); q=(np.clip(y/nn,0,1)*255+.5).astype(np.uint8); med=q[m>0].mean(0); q[m==0]=0; 
        z=q.astype(f4); k=(m>0).astype(np.uint8)
        for t_ in range(1): z2=np.empty_like(z); k2=np.empty_like(k); R.estira(P_(z),P_(k),w,3,6,P_(z2),P_(k2))
        z[k==0]=med; tex.append(np.clip(z+.5,0,255).astype(np.uint8)); s.im=getattr(s,'im',[])+[tex[-1]]
    print('   paredes %.0fs'%(time.time()-t0),flush=True)
    # cuanto cambia la luz si la superficie se inclina: sirve para el relieve fino
    P=Cq['Pw'].reshape(-1,3).astype(float); N=Cq['Nw'].reshape(-1,3).astype(float); Ac=Cq['A'].reshape(-1,2); tgt=np.repeat(d['TB'],3,0).astype(float); GR=[]
    for ca in(0,1):
        E,D,Ao,sv=d['res'][ca]; F=caras[ca]; im=sube(d['G1']['M'],np.concatenate([E,D,Ao[:,None],sv[:,None]],1).astype(f4),w1).reshape(w1,w1,8); ix=np.clip((Ac[:,0]*w1).astype(int),0,w1-1); iy=np.clip((Ac[:,1]*w1).astype(int),0,w1-1); v=im[iy,ix].astype(float); lu=lambda c:c@A_([.3,.59,.11]); le=lu(v[:,:3]); D_=v[:,3:6]; dn=np.maximum((D_*N).sum(1),1e-4); S=F['sol']; ls=lu(F['lc'])*v[:,7]*((N@S)>0); tot=le+ls*np.maximum(N@S,0); g=(le*.85/dn)[:,None]*np.stack([(D_*tgt[:,:3]).sum(1),(D_*tgt[:,3:]).sum(1)],1)+ls[:,None]*np.stack([tgt[:,:3]@S,tgt[:,3:]@S],1)
        for p,r,col,kb,tit in s.L: q=p-P; d2=(q*q).sum(1); at=np.maximum(1-d2/(r*r*1.9),0)**2/(1+7*d2/(r*r))*1.15*lu(A_(col))*(kb if ca else 1)*F['kl']*v[:,6]; u=q/np.sqrt(d2)[:,None]; nl=(N*u).sum(1); at=at*(nl>0); tot+=at*np.maximum(nl,0); g+=at[:,None]*np.stack([(u*tgt[:,:3]).sum(1),(u*tgt[:,3:]).sum(1)],1)
        GR.append(np.clip(g/np.maximum(tot,.02)[:,None],-1.95,1.95))
    met=np.repeat(np.where(np.isin(Cq['cl'],(3,4)),np.maximum(Cq['met'],.5),Cq['met']*.4),3); Q=np.concatenate([Cq['Pl'].reshape(-1,3),Cq['Nl'].reshape(-1,3),Cq['K'].reshape(-1,3),Cq['T'].reshape(-1,2),Ac,GR[0],GR[1],met[:,None],np.repeat(cr,3)[:,None],np.repeat(Cq['g'],3)[:,None]],1).astype(np.float64)
    luz=np.repeat(Cq['cl']==12,3); Q[luz,6:9]=0
    u,iv=np.unique(np.concatenate([(Q[:,:3]*4096).round(),(Q[:,3:6]*90).round(),(Q[:,6:9]*200).round(),(Q[:,9:11]*1024).round(),(Q[:,11:13]*16384).round(),(Q[:,17:20]).round(2)],1),axis=0,return_inverse=True); iv=iv.ravel(); cn=np.bincount(iv).astype(float)[:,None]; q=np.stack([np.bincount(iv,Q[:,k]) for k in range(Q.shape[1])],1)/cn; Q,I=parte(q,iv.reshape(-1,3),3.2)
    I=I[(I[:,0]!=I[:,1])&(I[:,1]!=I[:,2])&(I[:,0]!=I[:,2])]; nV=len(Q); G=np.rint(Q[I[:,0],19]).astype(int); usa=sorted(set(int(c) for c in np.unique(cr) if c>=0)); re={c:i for i,c in enumerate(usa)}; cl_=np.rint(Q[:,18]).astype(int); 
    dt=np.dtype([('p','<f4',3),('uv','<i2',2),('n','i1',4),('c','u1',4),('u2','<u2',2),('g','i1',4)]); O=np.zeros(nV,dt); O['p']=Q[:,:3]; O['uv']=np.clip(Q[:,9:11]*1024,-32767,32767).round(); nn=Q[:,3:6]/np.maximum(np.linalg.norm(Q[:,3:6],axis=1,keepdims=True),1e-9); O['n'][:,:3]=(nn*127).round(); O['n'][:,3]=[re.get(int(c),127) for c in cl_]; O['c'][:,:3]=(np.sqrt(np.clip(Q[:,6:9],0,1))*255).round(); O['c'][:,3]=np.clip(Q[:,17]*255,0,255); O['u2']=np.clip(Q[:,11:13]*65535,0,65535).round(); O['g']=np.clip(Q[:,13:17]*64,-127,127).round()
    Vw=Q[:,:3].copy()
    for g in np.unique(G):
        if g>=2: Ro,p=H0.movil(s,g); m=np.unique(I[G==g]); Vw[m]=Q[m,:3]@Ro.T+p
    ce=Vw[I].mean(1); sec=((np.arctan2(ce[:,2],ce[:,0])/TAU+1)%1*8).astype(int); gr=np.where(G==0,np.where(np.hypot(ce[:,0],ce[:,2])<9.3,8,sec),10+G); od=np.argsort(gr,kind='stable'); I=I[od]; gr=gr[od]; rang=[(int(g),int(np.where(gr==g)[0][0]*3),int((gr==g).sum()*3)) for g in np.unique(gr)]; I=I.astype(np.int64)
    if s.grieta: # grietas de luz del piso: un bloque de color propio en la textura
        gV,gI,segs=H0.grietas(s); gcol=A_(s.grieta[2],float); 
        for ca in(0,1): w=tex[ca].shape[0]; b_=max(8,w//128); tex[ca][w-b_:,w-b_:]=np.clip(tong(np.sqrt(gcol*(1. if ca else 0)))/NM[ca]*255,0,255); assert at_libre(s,w,b_),'choca el bloque'
        b=len(O); X_=np.zeros(len(gV),dt); X_['p']=gV; X_['n'][:,1]=127; X_['n'][:,3]=re.get(11,127); X_['uv']=(gV[:,[0,2]]/2.5*1024).round(); X_['u2']=int(65535*(1-.5/128)); O=np.concatenate([O,X_]); rang.append((90,I.size,gI.size)); I=np.concatenate([I,gI+b])
    assert len(O)<65536,len(O)
    # piso
    Mp=1024; Fp=d['suelo'](Mp); Fp['K'][:]=1; k=len(Fp['ix']); cf=np.zeros(k,f4); li=[]; svs=[]; c=(np.arange(Mp)+.5)/Mp*2*EXT-EXT; X,Z=np.meshgrid(c,c); Rr=np.hypot(X,Z)
    for ca in(0,1):
        E,D,Ao=d['junta_'](Fp,ca,128,31); sv=d['sol_'](Fp,ca,20); O_=d['sombrea'](Fp,ca,0,E,D,Ao,cf,cf*0); q=np.concatenate([O_,sv[:,None],Ao[:,None]],1).astype(f4); im=np.zeros((Mp,Mp,5),f4); im.reshape(-1,5)[Fp['ix']]=q; w_=(Fp['M']>=0).astype(f4)
        if ca and s.grieta: gm=np.zeros((Mp,Mp),f4); [cv2.line(gm,(int((a[0]+EXT)/(2*EXT)*Mp*16),int((a[1]+EXT)/(2*EXT)*Mp*16)),(int((b_[0]+EXT)/(2*EXT)*Mp*16),int((b_[1]+EXT)/(2*EXT)*Mp*16)),float(min(1,wg*2/(2*EXT/Mp))),1,cv2.LINE_AA,4) for a,b_,wg in segs]; e_=Mp/384; g1=cv2.GaussianBlur(gm,(0,0),1.6*e_)[...,None]*gcol*.55+cv2.GaussianBlur(gm,(0,0),6*e_)[...,None]*gcol*.85; im[...,:3]+=(g1*w_[...,None]).astype(f4)
        b1=cv2.GaussianBlur(im*w_[...,None],(0,0),1.2)/np.maximum(cv2.GaussianBlur(w_,(0,0),1.2),1e-4)[...,None]; bb=cv2.GaussianBlur(im*w_[...,None],(0,0),22)/np.maximum(cv2.GaussianBlur(w_,(0,0),22),1e-4)[...,None]; li.append(np.where(w_[...,None]>0,b1,bb))
    ti,pu=tinte(n,s,X,Z,Rr,li[0][...,4]); cod=lambda v:(np.sqrt(np.clip(v/4,0,1))*255+.5).astype(np.uint8); lm=[]; tls=[]; NN_=[]; ll=[]
    for ca in(0,1):
        F=caras[ca]; q=li[ca]; r=cv2.resize(q[...,:4],(384,384),interpolation=cv2.INTER_AREA); lm.append(np.dstack([cod(r[...,:3]),np.clip(r[...,3]*255,0,255).astype(np.uint8)])); L_=q[...,:3]+A_(F['lc'],f4)*(q[...,3:4]*max(F['sol'][1],0)); x=ti*L_*A_(s.Kp,f4)*(EXPO.get(n,1.)*EXPP.get(n,(1.,1.))[ca]); gm_=np.minimum(np.sqrt(np.maximum(x,0)),2.2); y_=tong(gm_); nn_=min(max(float(np.percentile(y_[Rr<s.rp],99.8)),.05),1.); NN_.append(nn_); im=np.dstack([(np.clip(y_/nn_,0,1)*255+.5).astype(np.uint8),(pu*255).astype(np.uint8)]); tls.append(im if ca==0 else cv2.resize(im,(512,512),interpolation=cv2.INTER_AREA))
        l=cv2.resize(L_,(32,32),interpolation=cv2.INTER_AREA)@A_([.3,.5,.2]); ll.append((np.clip(l/max(l[12:20,12:20].mean(),1e-4)/3,0,1)*255).astype(np.uint8))
    print('   piso %.0fs'%(time.time()-t0),flush=True)
    # reflejos: esferas para los magos y mapa del cielo para los charcos
    ne=(64,128); el=(np.arange(ne[0])+.5)/ne[0]*np.pi; az=(np.arange(ne[1])+.5)/ne[1]*2*np.pi; EL,AZ=np.meshgrid(el,az,indexing='ij'); Dv=np.stack([np.sin(EL)*np.cos(AZ),np.cos(EL),np.sin(EL)*np.sin(AZ)],-1).reshape(-1,3); wa=np.sin(EL).ravel(); amb6=[]; mats=[]; par_=[]
    for ca in(0,1):
        F=caras[ca]; Lr=np.empty((len(Dv),3),f4); Tt=np.empty(len(Dv),f4); L.mira(C.c_void_p(mu[ca]),0,len(Dv),P_(cont([0,1.25,0])),P_(cont(Dv)),P_(Lr),P_(Tt)); Lr=Lr.astype(float)
        for p,r,col,kb,tit in s.L: dd=p-A_([0,1.25,0]); dl=np.linalg.norm(dd); Lr+=col*(np.exp((Dv@(dd/dl)-1)*180)*.8*(kb if ca else 1)*F['kl'])[:,None]
        amb6.append(np.array([(Lr*(np.maximum(Dv@A_(a,float),0)*wa)[:,None]).sum(0)/(np.maximum(Dv@A_(a,float),0)*wa).sum() for a in((1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1))])*F['amb']); mats.append(esferas(Lr,Dv,wa,F))
        m=192; ss=3; a=(np.arange(m*ss)+.5)/(m*ss)*2-1; px,pz=np.meshgrid(a,a); r2=px*px+pz*pz; r2_=np.minimum(r2,1.4); dv=np.stack([2*px,1-r2_,2*pz],-1)/(1+r2_)[...,None]; dv[...,1]=np.maximum(dv[...,1],.03); dv/=np.linalg.norm(dv,axis=-1,keepdims=True); o_=np.empty((m*ss*m*ss,3),f4); T2=np.empty(m*ss*m*ss,f4); q=cont(dv.reshape(-1,3)); par(lambda i,j:L.mira(C.c_void_p(mu[ca]),i,j,P_(cont([0,.55,0])),P_(q),P_(o_),P_(T2)),len(q)); x=cv2.resize(np.minimum(o_,5.).reshape(m*ss,m*ss,3),(m,m),interpolation=cv2.INTER_AREA); par_.append((np.clip(tong(np.sqrt(np.maximum(x,0)*.9)),0,1)*255+.5).astype(np.uint8))
    # escribe
    B=[b'ARE3',struct.pack('<4i',n,s.clima,IDL.index(s.losa),len(usa)),struct.pack('<%di'%len(usa),*usa),struct.pack('<8f',s.rp,s.tile,getattr(s,'charco',1.),*s.Kp,getattr(s,'foco',0),getattr(s,'agua',0))]
    for ca in(0,1): F=caras[ca]; B.append(np.concatenate([F['sol'],F['lc'],A_(F['nieb'][0],float),[F['nieb'][1],F['nieb'][2]],H0.nor(F['r1'][0]),F['r1'][1],H0.nor(F['r2'][0]),F['r2'][1],F['char'],[F['pul'],F['esc'],F['kl'],F['amb']],amb6[ca].ravel()]).astype('<f4').tobytes())
    B.append(struct.pack('<i',len(s.L))); [B.append(np.concatenate([p,[r],col,[kb,tit]]).astype('<f4').tobytes()) for p,r,col,kb,tit in s.L]; B.append(struct.pack('<i',len(s.fx))); [B.append(np.concatenate([p,[f]]).astype('<f4').tobytes()) for p,f in s.fx]
    mv=getattr(s,'mov',[]); B.append(struct.pack('<i',len(mv))); [B.append(struct.pack('<2i6f',g+10,tp_,*p,*(list(pr)+[0,0,0])[:3])) for g,tp_,p,pr in mv]
    iv=I.astype('<u2').ravel(); B.append(struct.pack('<3i',len(O),iv.size,len(rang))); B.append(O.tobytes()); B.append(iv.tobytes()+b'\0\0'*(iv.size%2)); [B.append(struct.pack('<3i',*r_)) for r_ in rang]; B.append(ll[0].tobytes()+ll[1].tobytes()); B.append(struct.pack('<4f',*NN_,*NM)); sz=[len(b''.join(B))]
    if os.environ.get('GUARDA'): np.savez('/tmp/tx_%02d.npz'%n,a=opaco(tex[0]),b=opaco(tex[1]),p=tls[0])
    B+= [astc(lm[0],5),astc(lm[1],5),astc(tls[0],6,True),astc(tls[1],6,True),astc(opaco(tex[0]),8,True),astc(opaco(tex[1]),6,True),astc(opaco(par_[0]),5),astc(opaco(par_[1]),5)]; sz.append(sum(map(len,B[-4:-2]))); 
    for k in'AB': sk=(np.clip(cielos.ton(cielo_n(n,k,s)),0,1)*255+.5).astype(np.uint8); B.append(astc(opaco(sk),6))
    B+= [astc(m,4) for m in mats]; B.append(cielos.lineas(n,s)); open(SAL+'a%02d.bin'%n,'wb').write(b''.join(B)); print(n,s.nom,'tri',len(iv)//3,'vert',len(O),'capas',[mater.NOM[c] for c in usa],'%.2f MB'%(sum(map(len,B))/1e6),'tope',NM,'%.0fs'%(time.time()-t0),flush=True); return s
def at_libre(s,w,b): 
    M=s.dat['G1']['M']; k=max(8,s.dat['w1']//128); return (M[-k:,-k:]<0).all()
def esferas(Lr,Dv,wa,F):
    nn=128; a=(np.arange(nn)+.5)/nn*2-1; Xm,Ym=np.meshgrid(a,a); r2=np.clip(Xm*Xm+Ym*Ym,0,.97); NN=np.stack([Xm,Ym,np.sqrt(1-r2)],-1).reshape(-1,3); vw=A_([0,.10,1.]); vw/=np.linalg.norm(vw); rf=2*(NN@vw)[:,None]*NN-vw; nvw=np.clip(NN@vw,.03,1)[:,None]; nor=H0.nor
    def esfera_(ru,met):
        al=max(ru*ru,.02); k=2/(al*al)-1 if al>.05 else 800; k=min(k,800)*.5; o=np.zeros((nn*nn,3))
        for i in range(0,nn*nn,2048): c_=rf[i:i+2048]@Dv.T; w_=np.exp((np.minimum(c_,1)-1)*k)*wa; o[i:i+2048]=(w_@np.minimum(Lr,14.))/w_.sum(1,keepdims=True)
        c0=ru*A_([-1,-.0275,-.572,.022])+A_([1,.0425,1.04,-.04]); a4=np.minimum(c0[0]**2,2**(-9.28*nvw))*c0[0]+c0[1]; EA=-1.04*a4+c0[2]; EB=1.04*a4+c0[3]; F0=.75 if met else .045; x=o*(F0*EA+EB)*1.3; fr=(1-nvw)**5
        for L3,C3,kk in((F['sol'],F['lc'],.8),(nor(F['r1'][0]),A_(F['r1'][1]),.9),(nor(F['r2'][0]),A_(F['r2'][1]),.9)):
            Lz=A_([L3[0],L3[1],L3[2]]); Hh=Lz+vw; Hh/=np.linalg.norm(Hh); nh=np.clip(NN@Hh,0,1)[:,None]; nl=np.clip(NN@Lz,0,1)[:,None]; de=nh*nh*(al*al-1)+1; x=x+C3*kk*nl*np.minimum(al*al/(np.pi*de*de),50)*.25/(nvw*.6+.4)*(F0+(1-F0)*.1)+C3*kk*nl*fr*.35
        return x.reshape(nn,nn,3)
    at=np.concatenate([np.concatenate([esfera_(.14,0),esfera_(.42,0)],1),np.concatenate([esfera_(.80,0),esfera_(.30,1)],1)],0); mc=np.clip(np.sqrt(np.clip(at,0,4)/4)*255,0,255).astype(np.uint8); return np.dstack([mc,np.full(mc.shape[:2],255,np.uint8)])
if __name__=='__main__':
    if 'ver' in OP:
        for n in ARG: s=hornea(n); r,m=muro(s,0,2048); print('muro',time.time()-s.dat['t0'],np.percentile(r[m>0],[50,90,99,99.9])); np.save('/tmp/muro.npy',r); y=tong(np.sqrt(np.maximum(r,0)+.0002)); cv2.imwrite('/tmp/lam.jpg',(np.clip(cv2.resize(y,(1400,1400),interpolation=cv2.INTER_AREA)/max(np.percentile(y,99.8),.05),0,1)[::1,:,::-1]*255).astype(np.uint8),[1,90])
    if 'capas' in OP: capas_bin()
    if not OP: [guarda(n) for n in (ARG or range(12))]
    if 'arma' in OP: [arma(n) for n in (ARG or range(12))]
