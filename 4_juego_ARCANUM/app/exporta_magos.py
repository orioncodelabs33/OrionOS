"""Pasa los 33 magos (y sus variantes) al formato del juego: malla liviana con huesos, copia chica para sombra y reflejo, pose propia y emisores."""
import sys,struct,os,time,json; sys.path[:0]=['/orion/juego/film','/orion/juego/motor','/orion/juego/datos']
import numpy as np,math
from ficha import *; import magos3d as M3; import adornos as AD; from scipy.optimize import nnls; from scipy.spatial import cKDTree; import fast_simplification as fs
f4=np.float32; SAL='/orion/juego/app/datos/'
w=estudio(640,360); inv={v:k for k,v in Mats.T.items()}
TIPO=dict(cuerpo=1,tela=2,luz=3,piedra=4,lava=6,metal=0,pbr=0,cristal=5,sombra=1,pelo=2,cera=0,corteza=4,estrellas=1,pergamino=4,piso=4,borrado=2,textura=0,madera=4)
class FigX(M3.Fig):
    """igual que Fig pero anota la pose y los emisores en vez de dibujarlos"""
    def __init__(s,*a,**k): super().__init__(*a,**k); s.em=[]; s.partes=[]; s.kp=None
    REL=None
    def pose(s,**k):
        s.kp=dict(k); super().pose(**k); q={**DEF,**k,**(s.POSE or {})}; j=s.j; s.nor={}
        for l,pa,pp in(('i','ci','ri'),('d','cd','rd')):
            u=nor(j['m'+l]-j['h'+l]); s.nor['b'+l]=nor(np.cross(u,np.asarray(q[pa],float))); u=nor(j['p'+l]-j['a'+l]); s.nor['p'+l]=nor(np.cross(u,np.asarray(q[pp],float)))
        s.rel=dict(FigX.REL or {}); return s
    def ikm(s,a,b,n): y=nor(s.j[b]-s.j[a]); x=nor(n-y*(n@y)); return np.stack([x,y,np.cross(x,y)],1)
    def marco(s,q):
        if q in('mi','md','bi','bd'):
            l=q[1]; F=s.ikm('e'+l,'m'+l,s.nor['b'+l]); R0,p0=super().marco(q)
            if q not in s.rel: s.rel[q]=F.T@R0
            return F@s.rel[q],p0
        return super().marco(q)
    def mano(s,l,ab,K,M_,en=1.):
        F=s.ikm('e'+l,'m'+l,s.nor['b'+l]); c=s.j['C']; k='pal'+l
        if k not in s.rel: y=F[:,1]; v=c-s.j['m'+l]; s.rel[k]=F.T@nor(v-y*(v@y))
        s.j['C']=s.j['m'+l]+F@s.rel[k]; super().mano(l,ab,K,M_,en); s.j['C']=c
    def brasas(s,n=90,col=None,alto=2.1,radio=.55,r=(.004,.011),vel=.35,centro=(0,.2,0),fuerza=3.,gira=.4,baja=False,sem=1): s.em.append(('B',np.array([centro],float),dict(n=n,col=s.col if col is None else col,alto=alto,radio=radio,r=r,vel=vel,f=fuerza,gira=gira,baja=baja)))
    def rayo(s,A,B,sem=0,am=.13,n=5,ancho=.012,fuerza=6.,col=None,cada=11.,ramas=3): s.em.append(('R',np.array([A,B],float),dict(am=am,ancho=ancho,f=fuerza,col=s.col if col is None else col)))
    def fuego(s,P,r=.3,fuerza=2.2,col=(1,1,1),fase=None,tapa=.35,giro=0.,vel=26):
        P=np.asarray(P,float).reshape(-1,3); r=np.broadcast_to(np.asarray(r,float),(len(P),)); [s.em.append(('F',P[i:i+1],dict(r=float(r[i]),f=fuerza,col=col))) for i in range(len(P))]
    def humo(s,P,r=.4,K=(.10,.10,.12),tapa=.7,vel=14,fase=None,giro=None,tx='t_nube'):
        P=np.asarray(P,float).reshape(-1,3); r=np.broadcast_to(np.asarray(r,float),(len(P),)); [s.em.append(('H',P[i:i+1],dict(r=float(r[i]),col=K,tapa=float(np.mean(tapa))))) for i in range(len(P))]
    def halo(s,p,r,col,duro=0.): s.em.append(('A',np.array([p],float).reshape(1,3),dict(r=r,col=col)))
    def luz(s,p,r,col): s.em.append(('L',np.array([p],float).reshape(1,3),dict(r=r,col=col)))
    def arco(s,P,ancho,col): P=np.asarray(P,float); s.em.append(('C',P,dict(w=np.broadcast_to(np.asarray(ancho,float),(len(P),)).copy(),col=np.broadcast_to(np.asarray(col,float),(len(P),3)).copy())))
    # marca el largo de cada tela para que el viento la mueva
    def _marca(s,k,v): [s.partes.append((len(s.ms)-1,k,v))]
    def capa(s,*a,**k): super().capa(*a,**k); v=k.get('sop',.35); s._marca('capa',v); n=k.get('n',(26,30)); s._orla(n,'capa',v,.095)
    def cinta(s,*a,**k): super().cinta(*a,**k); s._marca('cinta',1.)
    def tunica(s,*a,**k): super().tunica(*a,**k); s._tun=(len(s.ms)-1,k.get('n',22),k.get('m',66)+1); s._marca('tunica',.35); s._orla((k.get('n',22),k.get('m',66)+1),'tunica',.35,.090)
    def _orla(s,n,tp,v,al,fu=None):
        """franja bordada en el ruedo: sigue a la tela, 5 mm por afuera"""
        if s.n in SIN_ORLA: return
        m=s.ms[-1]; nu,nv=n
        if len(m.V)!=nu*nv: return
        G=m.V.reshape(nu,nv,3).astype(float); N=m.N.reshape(nu,nv,3).astype(float); N/=np.maximum(np.linalg.norm(N,axis=2,keepdims=True),1e-9); D=np.linalg.norm(np.diff(G,axis=0),axis=2).mean(1); c=np.cumsum(D[::-1]); f=int(np.searchsorted(c,al))+1; f=max(1,min(f,nu-2)); u0=nu-1-f; ce=s.j['pel']; ra=G-ce; ra[...,1]=0
        if fu is not None: ra=np.broadcast_to(np.asarray(fu,float),G.shape); tp='tunica'
        elif tp=='capa': ra=np.broadcast_to(np.array([0,0,-1.])@s.marco('pec')[0].T,G.shape)
        N=N*np.where((N*ra).sum(2)<0,-1,1)[...,None]; B=G[u0:]+N[u0:]*.0055; h=np.concatenate([[0],np.cumsum(np.linalg.norm(np.diff(B,axis=0),axis=2).mean(1))]); la=np.linalg.norm(np.diff(B[-1],axis=0),axis=1).sum(); rep=max(1,round(la/(h[-1]*2.1))); uv=np.stack([np.broadcast_to(np.linspace(0,1,nv)*rep,(f+1,nv)),np.broadcast_to((h/h[-1])[:,None],(f+1,nv))],2).reshape(-1,2)
        K=np.clip(m.K[:,:3].reshape(nu,nv,3)[u0:].reshape(-1,3)*.42,0,1); o=lam(B,(0,0,0),m.mat,uv=m.UV.reshape(nu,nv,2)[u0:].reshape(-1,2)); o.K=np.ascontiguousarray(np.c_[K,np.zeros(len(K))],o.K.dtype); o.orla=uv; s.ms.append(o); s._marca(tp,v)
SIN_ORLA=(2,13,15,20,25,32); from formas import lamina as lam
I3=np.eye(3); NH=17
def fr(d): return hacia(d,(0,0,1))
def marcos(s):
    j=s.j; z=np.zeros(3); o=[(I3,z),(s.Rp,j['pel']),s.marco('pec'),(s.Rc,j['cab'])]
    for l in'id': f=s.ikm('e'+l,'m'+l,s.nor['b'+l]); o+=[(s.ikm('h'+l,'e'+l,s.nor['b'+l]),j['h'+l]),(f,j['e'+l]),(f,j['m'+l])]
    for l in'id': p=j['p'+l]; dx=(.20 if l=='i' else -.20)+p[0]*.25; a=math.atan2(dx*.55,1); o+=[(s.ikm('a'+l,'k'+l,s.nor['p'+l]),j['a'+l]),(s.ikm('k'+l,'p'+l,s.nor['p'+l]),j['k'+l]),(rot('y',a),p)]
    o.append((I3,z)); return o
SEU=[(6,'mi'),(9,'md'),(3,'cab'),(2,'C'),(1,'pel'),(12,'pi'),(15,'pd'),(5,'ei'),(8,'ed'),(11,'ki'),(14,'kd')]
def corre(n,P=None,t=1.3,fn=None):
    s=FigX(w,DATOS[n-1],t,0); s.POSE={'resp':0.,**(P or {})}; (fn or getattr(M3,f'd{n}'))(s); fn is None and getattr(AD,f'e{n}',lambda q:0)(s); return s
DEF=dict(pel=(0,.93,0),inc=(0,0),mi=(.34,1.02,.16),md=(-.34,1.02,.16),pi=(.17,.05,.03),pd=(-.17,.05,-.02),gi=0.,gc=0.,cab=(0,0),ci=(.5,-.3,-1),cd=(-.5,-.3,-1),ri=(.42,0,1),rd=(-.42,0,1),hom=1.,cuello=0.)
def muestras(n,base,K=13,fn=None,sem=1):
    g=np.random.default_rng(n*101+sem); kp={**DEF,**base.kp}; o=[]; tries=0
    while len(o)<K and tries<80:
        tries+=1; a=lambda k,s:tuple(np.asarray(kp[k],float)+g.uniform(-1,1,len(kp[k]))*np.asarray(s)); P=dict(pel=a('pel',(.10,.10,.10)),inc=a('inc',(.14,.20)),mi=a('mi',(.30,.40,.28)),md=a('md',(.30,.40,.28)),pi=a('pi',(.16,.10,.26)),pd=a('pd',(.16,.10,.26)),gi=kp['gi']+g.uniform(-.45,.45),gc=kp['gc']+g.uniform(-.4,.4),cab=a('cab',(.5,.35)),ri=a('ri',(.3,.1,.1)),rd=a('rd',(.3,.1,.1)))
        FigX.REL=base.rel; s=corre(n,P,fn=fn); FigX.REL=None; o.append(s)
    return o
def ajusta_punto(X,mb,F): # X: (K,3) trayectoria; devuelve (hueso, residuo)
    best=(0,1e9)
    for h in range(16):
        R0,p0=mb[h]; q=R0.T@(X[0]-p0); r=math.sqrt(np.mean([np.sum((f[h][0]@q+f[h][1]-x)**2) for f,x in zip(F,X[1:])]))
        if r<best[1]-1e-4*(h==0): best=(h,r)
    return best
def pesos(X0,XK,mb,F,tol=.004):
    """X0 (n,3) en la pose propia, XK (K,n,3) en las otras. Devuelve idx(n,4), w(n,4)"""
    n=len(X0); K=len(XK); H=[h for h in range(16)]; A=np.empty((n,K,3,16)); 
    for h in H:
        R0,p0=mb[h]; q=(X0-p0)@R0
        for k in range(K): R,p=F[k][h]; A[:,k,:,h]=q@R.T+p
    res=np.sqrt(((A-XK.transpose(1,0,2)[...,None])**2).sum(2).mean(1)); idx=np.zeros((n,4),int); wt=np.zeros((n,4)); b=res.argmin(1); ok=res[np.arange(n),b]<tol; idx[ok,0]=b[ok]; wt[ok,0]=1
    for i in np.where(~ok)[0]:
        a=A[i].reshape(-1,16); y=XK[:,i].reshape(-1); aa=np.vstack([a,np.ones(16)*4]); yy=np.append(y,4.); x,_=nnls(aa,yy); t=np.argsort(-x)[:4]; x,_=nnls(aa[:,t],yy); x/=max(x.sum(),1e-9); idx[i]=t; wt[i]=x
    return idx,wt
VT0=np.dtype([('p','<i2',3),('f','<i2'),('n','i1',4),('c','u1',4),('m','u1',4),('e','u1',4),('b','u1',4),('w','u1',4)]); ESC=4.
VT=np.dtype(VT0.descr+[('uv','<f4',2),('la','u1'),('mp','u1'),('gl','u1')])
# superficie de cada material (capas de t_piel.bin) y, por mago, la de su tela, su cuerpo y lo que cambie
SUP={'paño':1,'cuero':3,'oro':4,'hierro':4,'acero':4,'bronce':5,'cobre':5,'viejo':5,'madera':6,'corteza':7,'musgo':8,'piedra':8,'basalto':8,'hueso':9,'pelo':10,'hielo':15,'cristal':15,'vidrio':0,'laca':0,'porcelana':0,'mate':0,'cera':0,'hoja':0}
POR={1:dict(tela=14,cuerpo=11),2:dict(cuerpo=8),3:dict(tela=1),4:dict(cuerpo=23,tela=1),5:dict(tela=1),6:dict(tela=2),7:dict(cuerpo=16,tela=1),8:dict(cuerpo=16,tela=3),9:dict(tela=3),10:dict(cuerpo=15,tela=2),11:dict(cuerpo=3,tela=13),12:dict(tela=1),13:dict(cuerpo=7),14:dict(cuerpo=17,tela=1),15:dict(cuerpo=10,tela=10),16:dict(tela=1),17:dict(tela=14),18:dict(tela=18),19:dict(tela=1),20:dict(cuerpo=15,tela=20),21:dict(tela=2),22:dict(tela=1,cuerpo=19),23:dict(tela=21,cuerpo=21),24:dict(tela=18),25:dict(cuerpo=9,tela=21),26:dict(tela=1),27:dict(tela=13),28:dict(cuerpo=5,tela=3),29:dict(tela=3,cuerpo=19),30:dict(tela=22,cuerpo=22),31:dict(tela=21,cuerpo=21),32:dict(cuerpo=22,tela=22),33:dict(cuerpo=14,tela=14)}
BRI={11:.62,12:.78,14:1.0,16:1.0,19:.85,23:.95,15:.22} # cuanto enciende la mascara
def superficie(n,m,t,tp):
    nm=m.mat; k=SUP.get(nm); q=POR.get(n,{})
    if hasattr(m,'orla'): return 12
    if t==3 or nm in('negro','luz','luz2'): return 0
    if t==1 or t==6: return q.get('cuerpo',11)
    if k is None: k=q.get('tela',1) if t==2 and tp!='pelo' else 10 if tp=='pelo' else 4 if tp=='metal' else 15 if tp=='cristal' else 8 if tp=='piedra' else 7 if tp=='corteza' else 22 if tp in('pergamino','borrado') else 0
    elif k==1: k=q.get('tela',1)
    return k
def atributos(m,flex,nm_=0,s=None,parte=None):
    a=w.mats.A[w.mats.n[m.mat if m.mat in w.mats.n else ('oro' if m.mat.startswith('oro') else 'mate')]]; tp=inv[int(a[0])]; t=TIPO[tp]; rug=float(a[1]); met=float(a[2]) if tp=='pbr' else 1. if tp=='metal' else 0.; emi=float(a[3]); esp=np.array(a[12:15],float); n=len(m.V); K=np.clip(m.K[:,:3],0,1).astype(float); en=np.clip(m.K[:,3],0,1)
    if t==1: K=K*0+np.array([.030,.028,.036]) if tp!='sombra' else K*0+.004; esp=esp*(1.6 if tp=='estrellas' else 1.)
    if t==6: K=K*0+np.array([.050,.034,.030]); esp=np.array([1.,.30,.05]); t=1; rug=.8
    if t==5: rug=.12; esp=K.mean(0)*.35; t=0
    if t==2 and emi>0: esp=esp*min(1,emi*.35)          # orillas encendidas de la tela
    elif t in(0,2,4): esp=esp*0 if tp!='cristal' else esp
    if tp=='piedra': rug=.85
    if tp=='borrado': K=K*0+np.array([.82,.80,.78]); rug=.7; esp=esp*0
    N=m.N/np.maximum(np.linalg.norm(m.N,axis=1,keepdims=True),1e-6); q=np.zeros(n,VT); q['n'][:,:3]=np.clip(N*127,-127,127); q['n'][:,3]=127 if (m.doble or a[24]>0) else 0; q['c'][:,:3]=np.sqrt(np.clip(K,0,1))*255; q['c'][:,3]=en*255; q['m']=(int(np.clip(rug,0,1)*255),int(met*255),int(min(1,(emi if t==3 else 0)/12)*255),t*32); q['e'][:,:3]=np.sqrt(np.clip(esp,0,1))*255; q['f']=np.clip(flex,0,1)*32767
    la=superficie(nm_,m,t,tp); q['la']=la; q['gl']=int(BRI.get(la,0)*255*(1 if t!=0 or la==12 else .5)); q['mp']=0
    if la==12: q['uv']=m.orla; q['mp']=3; q['e'][:,:3]=0
    elif parte=='tunica': q['mp']=1
    elif parte=='capa': q['mp']=2
    elif parte=='cinta': q['mp']=3; q['uv']=m.UV[:,::-1]*[.25,1.6]
    return q
def flexion(s,i,m):
    for j,k,v in s.partes:
        if j==i:
            u=m.UV[:,0]; return {'capa':u**1.6*min(1.,.55+v*.6),'cinta':u**1.2,'tunica':u**2*.45}[k]
    return np.zeros(len(m.V))
def simp(V,I,P,meta):
    """V atributos, P posiciones; reduce a ~meta triangulos por grupos de material/color"""
    key=V['m'].astype(np.int64)@np.array([1,256,65536,1<<24])*17+(V['c'].astype(np.int64)//28)@np.array([1,16,256,0])+V['b'][:,0].astype(np.int64)*(1<<40)+V['la'].astype(np.int64)*(1<<46); r=meta/len(I); kt=key[I[:,0]]; Vs=[];Ps=[];Is=[];b=0
    for k in np.unique(kt):
        t=I[kt==k]; u,iv=np.unique(t.ravel(),return_inverse=True); p=P[u].astype(f4); f=iv.reshape(-1,3); Pu,iu=np.unique(p.round(5),axis=0,return_inverse=True); f2=iu.ravel()[f]; f2=f2[(f2[:,0]!=f2[:,1])&(f2[:,1]!=f2[:,2])&(f2[:,0]!=f2[:,2])]
        if not len(f2): continue
        ar=np.linalg.norm(np.cross(Pu[f2[:,1]]-Pu[f2[:,0]],Pu[f2[:,2]]-Pu[f2[:,0]]),axis=1).sum()/2
        if meta<4000 and ar<.0035: continue            # la copia de sombra no lleva piezas chiquitas
        orl=V['la'][u[0]]==12
        if orl and meta<4000: continue
        rr=r*(.55 if ar<.01 else 1.12) if not orl else .8
        if len(f2)>40 and rr<.98: q,g_=fs.simplify(Pu.astype(f4),f2.astype(np.int32),target_reduction=float(np.clip(1-rr,0,.97)),agg=4)
        else: q,g_=Pu,f2
        if not len(g_): continue
        q=np.asarray(q); g_=np.asarray(g_); W=V[u][cKDTree(p).query(q)[1]].copy(); fn=np.cross(q[g_[:,1]]-q[g_[:,0]],q[g_[:,2]]-q[g_[:,0]]); nn=np.zeros((len(q),3)); [np.add.at(nn,g_[:,j],fn) for j in range(3)]; nn/=np.maximum(np.linalg.norm(nn,axis=1,keepdims=True),1e-12); o=W['n'][:,:3]/127.; sg=np.where((nn*o).sum(1)<0,-1,1)[:,None]; mz=nn*sg*.35+o*.65; mz/=np.maximum(np.linalg.norm(mz,axis=1,keepdims=True),1e-9); W['n'][:,:3]=mz*127; Vs.append(W); Ps.append(q); Is.append(g_+b); b+=len(q)
    V2=np.concatenate(Vs); V2['p']=np.clip(np.concatenate(Ps)/ESC*32767,-32767,32767); return V2,np.concatenate(Is)
def orden(I): # agrupa triangulos vecinos para la cache de vertices
    n=I.max()+1; _,first=np.unique(I.ravel(),return_index=True); rk=np.empty(n,int); rk[I.ravel()[np.sort(first)]]=np.arange(len(first)); return rk
def procesa(n,fn=None,nom=None,meta=(10500,2300),K=13):
    t0=time.time(); base=corre(n,fn=fn); ms=base.ms; SK=muestras(n,base,K,fn); mb=marcos(base); F=[marcos(s) for s in SK]; Vs=[];Ps=[];Is=[];b=0; info=dict(rig=0,mez=0,piso=0,orb=0)
    seu=[[(I3,s.j[q]) for _,q in SEU] for s in[base]+SK]
    for i,m in enumerate(ms):
        if not len(m.I): continue
        ig=all(len(s.ms)>i and len(s.ms[i].V)==len(m.V) for s in SK); X0=m.V.astype(float); st=max(1,len(X0)//60); ids=np.arange(0,len(X0),st); hb=None; idx=None
        if ig:
            Xk=np.stack([s.ms[i].V[ids] for s in SK]).astype(float); best=(None,1e9)
            for h in range(16): R0,p0=mb[h]; q=(X0[ids]-p0)@R0; r=math.sqrt(np.mean([((q@f[h][0].T+f[h][1]-x)**2).sum(1).mean() for f,x in zip(F,Xk)])); best=(h,r) if r<best[1]-1e-5 else best
            for c,(hr,_) in enumerate(SEU): q=X0[ids]-seu[0][c][1]; r=math.sqrt(np.mean([((q+seu[k+1][c][1]-x)**2).sum(1).mean() for k,x in enumerate(Xk)])); best=(hr,r) if r<best[1]-.001 else best
            if best[1]<.006: hb=best[0]
            else: # aros y tubos que giran sobre si mismos: alcanza con el centro
                c0=X0[ids].mean(0); ck=Xk.mean(1); tam=np.abs(X0-X0.mean(0)).max()
                if tam<.30:
                    b2=(None,1e9)
                    for h in range(16): R0,p0=mb[h]; q=(c0-p0)@R0; r=math.sqrt(np.mean([((f[h][0]@q+f[h][1]-x)**2).sum() for f,x in zip(F,ck)])); b2=(h,r) if r<b2[1]-1e-5 else b2
                    for c,(hr,_) in enumerate(SEU): q=c0-seu[0][c][1]; r=math.sqrt(np.mean([((q+seu[k+1][c][1]-x)**2).sum() for k,x in enumerate(ck)])); b2=(hr,r) if r<b2[1]-.001 else b2
                    if b2[1]<.006: hb=b2[0]
        if hb==0:
            c=X0.mean(0); y0,y1=X0[:,1].min(),X0[:,1].max(); rr=np.hypot(X0[:,0],X0[:,2])
            if n in(16,23) or y1<.50 or (y0<.06 and rr.mean()>.30) or np.abs(X0).max()>3.6: info['piso']+=1; continue
            hb=16; info['orb']+=1
        fl=flexion(base,i,m); q=atributos(m,fl,n,base,next((k_ for j_,k_,v_ in base.partes if j_==i),None))
        if hb is not None: q['b'][:,0]=hb; q['w'][:,0]=255; info['rig']+=1
        else:
            if ig: # pesos en una muestra de vertices y despues se reparten al vecino
                if len(X0)>500: st=np.unique(np.concatenate([np.arange(0,len(X0),max(1,len(X0)//500))])); 
                else: st=np.arange(len(X0))
                Xk=np.stack([s.ms[i].V[st] for s in SK]).astype(float); ix,wt=pesos(X0[st],Xk,mb,F); d,nn=cKDTree(X0[st]).query(X0,k=min(3,len(st))); nn=nn.reshape(len(X0),-1); d=d.reshape(len(X0),-1); ac=np.zeros((len(X0),16)); ww=1/(d+1e-4)**2; ww/=ww.sum(1,keepdims=True)
                for j in range(nn.shape[1]):
                    for c in range(4): np.add.at(ac,(np.arange(len(X0)),ix[nn[:,j],c]),wt[nn[:,j],c]*ww[:,j])
            else: # cambia la cantidad de vertices: por cercania a los huesos
                j=base.j; seg=[(1,j['pel'],j['pel']+[0,.1,0]),(2,j['pel']+[0,.2,0],j['cue']),(3,j['cue'],j['cab']+[0,.1,0])]+[(4+3*k,j['h'+l],j['e'+l]) for k,l in enumerate('id')]+[(5+3*k,j['e'+l],j['m'+l]) for k,l in enumerate('id')]+[(6+3*k,j['m'+l],j['m'+l]+nor(j['m'+l]-j['e'+l])*.12) for k,l in enumerate('id')]; ac=np.zeros((len(X0),16))
                for h,a_,b_ in seg: ab=b_-a_; u=np.clip(((X0-a_)@ab)/(ab@ab),0,1); ac[:,h]+=1/(np.linalg.norm(X0-(a_+u[:,None]*ab),axis=1)+.02)**4
            t=np.argsort(-ac,1)[:,:4]; v=np.take_along_axis(ac,t,1); v/=np.maximum(v.sum(1,keepdims=True),1e-9); wi=np.round(v*255).astype(int); wi[:,0]+=255-wi.sum(1); q['b']=t; q['w']=np.clip(wi,0,255); info['mez']+=1
        Vs.append(q); Ps.append(X0); Is.append(m.I.astype(int)+b); b+=len(q)
    V=np.concatenate(Vs); P=np.concatenate(Ps); I=np.concatenate(Is); L=[]
    for mt in meta: v,i=simp(V,I,P,mt); rk=orden(i); v2=np.empty_like(v); v2[rk]=v; L.append((v2,rk[i].astype(np.uint16)))
    # emisores
    E=[]
    for k,(tp,X,d) in enumerate(base.em):
        if tp=='L': continue
        ig=all(len(s.em)>k and s.em[k][0]==tp and len(s.em[k][1])==len(X) for s in SK); hs=[]
        for c in((0,len(X)-1) if tp=='R' else (0,len(X)//2) if tp=='C' else (0,)):
            h,r=ajusta_punto(np.stack([X[c]]+[s.em[k][1][c] for s in SK]),mb,F) if ig else (0,0); hs.append(h if r<.03 else 0)
        E.append((tp,hs,X,d))
    kp={**DEF,**base.kp}; pose=[*kp['pel'],*kp['inc'],*kp['mi'],*kp['md'],*kp['pi'],*kp['pd'],kp['gi'],kp['gc'],*kp['cab'],*kp['ci'],*kp['cd'],*kp['ri'],*kp['rd']]; a2=getattr(base,'BR2',base.BR); enc=getattr(base,'enc',(4.55,1.02)); cons=[base.masa,kp['hom'],kp['cuello'],*base.BR,*a2,*base.PI_,*enc,*base.col,*base.col2]
    nm=nom or 'm%02d'%n
    with open(SAL+nm+'.bin','wb') as f:
        f.write(b'MAG1'); f.write(struct.pack('<%df'%len(cons),*map(float,cons))); f.write(struct.pack('<%df'%len(pose),*map(float,pose)))
        os.makedirs('/tmp/piel',exist_ok=True); np.savez('/tmp/piel/%s.npz'%nm,uv=L[0][0]['uv'],la=L[0][0]['la'],mp=L[0][0]['mp'],gl=L[0][0]['gl'],mR=np.stack([a_ for a_,_ in mb]),mp0=np.stack([p_ for _,p_ in mb]))
        for v,i in L:
            v0=np.zeros(len(v),VT0)
            for c_ in VT0.names: v0[c_]=v[c_]
            v=v0; f.write(struct.pack('<2i',len(v),i.size)); f.write(v.tobytes()); f.write(i.tobytes()); f.write(b'\0'*((-i.size*2)%4))
        f.write(struct.pack('<i',len(E)))
        for tp,hs,X,d in E:
            c=np.asarray(d.get('col',(1,1,1)),float)
            if tp=='B': f.write(struct.pack('<4i',0,16 if hs[0]==0 else hs[0],int(d['n']),int(d['baja']))); f.write(struct.pack('<14f',*X[0],*np.clip(c,0,4),d['alto'],d['radio'],*d['r'],d['vel'],d['f'],d['gira'],0))
            elif tp=='R': f.write(struct.pack('<4i',1,hs[0],hs[1],0)); f.write(struct.pack('<12f',*X[0],*X[1],*np.clip(c,0,4),d['am'],d['ancho'],d['f']))
            elif tp in'FHA': f.write(struct.pack('<4i',{'F':2,'H':3,'A':4}[tp],hs[0],0,0)); f.write(struct.pack('<8f',*X[0],float(np.mean(d['r'])),*np.clip(c,0,9),d.get('f',d.get('tapa',1.))))
            elif tp=='C':
                q=np.linspace(0,len(X)-1,min(len(X),16)).round().astype(int); f.write(struct.pack('<4i',5,hs[0],hs[1],len(q)))
                for z in q: f.write(struct.pack('<7f',*X[z],float(d['w'][z]),*np.clip(d['col'][z],0,9)))
    print('%2d %-11s'%(n,nm if nom else DATOS[n-1]['nombre']),'tri',[len(i) for _,i in L],'ver',[len(v) for v,_ in L],info,'emis',len(E),'%d KB'%(os.path.getsize(SAL+nm+'.bin')/1024),'%.1f s'%(time.time()-t0),flush=True)
def quita(*nombres):
    g={k:getattr(M3,k) for k in nombres}; [setattr(M3,k,lambda *a,**kw:[]) for k in nombres]; return g
if __name__=='__main__':
    from multiprocessing import Pool
    ns=[int(x) for x in sys.argv[1:]] or list(range(1,34)); quita('loba','oveja','atremexus','garra')
    if len(ns)>1:
        with Pool(2) as p: list(p.imap_unordered(procesa,ns))
    else: procesa(ns[0])
