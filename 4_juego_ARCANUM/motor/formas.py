"""Piezas de geometria. Eje Y arriba. Todas devuelven Malla."""
import numpy as np,math
from motor import Malla,nor,rot,hacia,f4,i4,mix
TAU=2*math.pi
def rejilla(nu,nv,cu=False):
    """triangulos de una grilla nu x nv de vertices (indice i*nv+j); normal hacia u x v"""
    i,j=np.meshgrid(np.arange(nu-1),np.arange(nv-1),indexing='ij'); a=(i*nv+j).ravel(); return np.concatenate([np.stack([a,a+nv,a+1],1),np.stack([a+1,a+nv,a+nv+1],1)]).astype(i4)
def curva(P,n):
    """spline centripeta suave por los puntos"""
    P=np.asarray(P,float); 
    if len(P)==2: return P[0]+(P[1]-P[0])*np.linspace(0,1,n)[:,None]
    Q=np.concatenate([[2*P[0]-P[1]],P,[2*P[-1]-P[-2]]]); s=np.linspace(0,len(P)-1-1e-9,n); k=s.astype(int); t=(s-k)[:,None]; a,b,c,d=Q[k],Q[k+1],Q[k+2],Q[k+3]; return .5*(2*b+(c-a)*t+(2*a-5*b+4*c-d)*t*t+(3*b-a-3*c+d)*t**3)
def marco(C):
    t=np.gradient(C,axis=0); t/=np.maximum(np.linalg.norm(t,axis=1,keepdims=True),1e-9); a=np.array([0,0,1.]) if abs(t[0][2])<.9 else np.array([1.,0,0]); n=np.empty_like(C); q=nor(a-t[0]*(a@t[0])); n[0]=q
    for i in range(1,len(C)): q=q-t[i]*(q@t[i]); q/=np.linalg.norm(q)+1e-9; n[i]=q
    return t,n,np.cross(t,n)
def tubo(P,r,n=28,m=14,K=(1,1,1,0),mat='base',tapas=True,ovalo=None,energia=None,liso=True):
    """tubo por una curva. r: numero, lista o funcion de t. ovalo: factor en el eje n (funcion o numero)"""
    C=curva(P,n) if len(P)<n else np.asarray(P,float); n=len(C); t=np.linspace(0,1,n); R=np.array([r(x) for x in t]) if callable(r) else (np.interp(t,np.linspace(0,1,len(r)),r) if np.ndim(r) else np.full(n,float(r))); ov=np.ones(n) if ovalo is None else (np.array([ovalo(x) for x in t]) if callable(ovalo) else np.full(n,float(ovalo)))
    T,N,B=marco(C); a=np.linspace(0,TAU,m+1); ca,sa=np.cos(a),np.sin(a); s=np.concatenate([[0],np.cumsum(np.linalg.norm(np.diff(C,axis=0),axis=1))])
    if tapas: # medias esferas en las puntas
        k=4; e=np.sin(np.linspace(0,math.pi/2,k+1))[:-1]; q=1-np.cos(np.linspace(0,math.pi/2,k+1))[::-1]; h=np.cos(np.linspace(0,math.pi/2,k+1))[:-1]
        C=np.concatenate([C[0]-T[0]*(R[0]*h)[:,None],C,C[-1]+T[-1]*(R[-1]*h[::-1])[:,None]]); T,N,B=[np.concatenate([np.repeat(x[:1],k,0),x,np.repeat(x[-1:],k,0)]) for x in(T,N,B)]; s=np.concatenate([s[0]-R[0]*h,s,s[-1]+R[-1]*h[::-1]]); R=np.concatenate([R[0]*np.maximum(e,1e-3),R,R[-1]*np.maximum(e[::-1],1e-3)]); ov=np.concatenate([np.full(k,ov[0]),ov,np.full(k,ov[-1])]); t=np.concatenate([np.zeros(k),t,np.ones(k)]); n=len(C)
    V=C[:,None]+N[:,None]*(R*ov)[:,None,None]*ca[None,:,None]+B[:,None]*R[:,None,None]*sa[None,:,None]; dr=np.gradient(R)/np.maximum(np.gradient(s),1e-6); Nn=N[:,None]*ca[None,:,None]+B[:,None]*ov[:,None,None]*sa[None,:,None]-T[:,None]*np.clip(dr,-6,6)[:,None,None]; Nn/=np.maximum(np.linalg.norm(Nn,axis=2,keepdims=True),1e-9)
    O=np.stack([R[:,None]*ca[None],np.repeat(s[:,None],m+1,1),R[:,None]*sa[None]],2); K=np.asarray(K,float); K=np.concatenate([K,[0]]) if len(K)==3 else K; Kv=np.broadcast_to(K,(n,m+1,4)).copy()
    if energia is not None: Kv[:,:,3]=(np.array([energia(x) for x in t]) if callable(energia) else np.interp(t,np.linspace(0,1,len(energia)),energia))[:,None]
    UV=np.stack(np.meshgrid(t,a/TAU,indexing='ij'),2); I=rejilla(n,m+1)[:,[0,2,1]]; return Malla(V.reshape(-1,3),I,Nn.reshape(-1,3),O.reshape(-1,3),UV.reshape(-1,2),Kv.reshape(-1,4),mat)
def esfera(c=(0,0,0),r=1.,n=24,m=32,K=(1,1,1,0),mat='base',e=(1,1,1)):
    a=np.linspace(0,math.pi,n); b=np.linspace(0,TAU,m+1); N=np.stack([np.sin(a)[:,None]*np.cos(b)[None],np.repeat(np.cos(a)[:,None],m+1,1),np.sin(a)[:,None]*np.sin(b)[None]],2); V=N*r*np.asarray(e); Nn=N/np.asarray(e); Nn/=np.linalg.norm(Nn,axis=2,keepdims=True); UV=np.stack(np.meshgrid(a/math.pi,b/TAU,indexing='ij'),2); return Malla((V+np.asarray(c)).reshape(-1,3),rejilla(n,m+1)[:,[0,2,1]],Nn.reshape(-1,3),V.reshape(-1,3),UV.reshape(-1,2),K,mat)
def torno(P,m=40,K=(1,1,1,0),mat='base',onda=None,liso=True,vuelta=TAU,energia=None):
    """perfil (radio,altura) girado sobre Y. onda(t,a)->factor de radio para pliegues"""
    P=np.asarray(P,float); n=len(P); a=np.linspace(0,vuelta,m+1); t=np.linspace(0,1,n); f=np.ones((n,m+1)) if onda is None else onda(t[:,None],a[None]); V=np.stack([P[:,0][:,None]*f*np.cos(a)[None],np.repeat(P[:,1][:,None],m+1,1),P[:,0][:,None]*f*np.sin(a)[None]],2); UV=np.stack(np.meshgrid(t,a/TAU,indexing='ij'),2); K=np.asarray(K,float); K=np.concatenate([K,[0]]) if len(K)==3 else K; Kv=np.broadcast_to(K,(n,m+1,4)).copy()
    if energia is not None: Kv[:,:,3]=np.array([energia(x) for x in t])[:,None]
    I=rejilla(n,m+1); mm=Malla(V.reshape(-1,3),I,None,None,UV.reshape(-1,2),Kv.reshape(-1,4),mat); N=mm.N.reshape(n,m+1,3)
    if abs(vuelta-TAU)<1e-6: q=N[:,0]+N[:,-1]; q/=np.maximum(np.linalg.norm(q,axis=1,keepdims=True),1e-9); N[:,0]=N[:,-1]=q
    return mm
def caja(e=(1,1,1),c=(0,0,0),b=.03,K=(1,1,1,0),mat='base'):
    """caja con cantos biselados"""
    e=np.asarray(e,float)/2; b=min(b,min(e)*.9); V=[];I=[];N=[]
    for ax in range(3):
        for s in(-1,1):
            u,v=(ax+1)%3,(ax+2)%3; k=len(V); n=np.zeros(3); n[ax]=s
            for p,q in((-1,-1),(1,-1),(1,1),(-1,1)): x=np.zeros(3); x[ax]=s*e[ax]; x[u]=p*(e[u]-b); x[v]=q*(e[v]-b); V.append(x); N.append(n)
            I+=[[k,k+1,k+2],[k,k+2,k+3]] if s>0 else [[k,k+2,k+1],[k,k+3,k+2]]
    def quad(a,b_,c_,d,n): k=len(V); V.extend([a,b_,c_,d]); N.extend([n]*4); w=np.cross(b_-a,c_-a); I.extend([[k,k+1,k+2],[k,k+2,k+3]] if w@n>0 else [[k,k+2,k+1],[k,k+3,k+2]])
    for ax in range(3):
        u,v=(ax+1)%3,(ax+2)%3
        for p in(-1,1):
            for q in(-1,1):
                A=[]; n=np.zeros(3); n[u]=p; n[v]=q; n/=math.sqrt(2)
                for s in(-1,1): x=np.zeros(3); x[ax]=s*(e[ax]-b); x[u]=p*e[u]; x[v]=q*(e[v]-b); y=x.copy(); y[u]=p*(e[u]-b); y[v]=q*e[v]; A+= [x,y]
                quad(A[0],A[1],A[3],A[2],n)
    for p in(-1,1):
        for q in(-1,1):
            for s in(-1,1): n=np.array([p,q,s])/math.sqrt(3); a=np.array([p*e[0],q*(e[1]-b),s*(e[2]-b)]); b_=np.array([p*(e[0]-b),q*e[1],s*(e[2]-b)]); c_=np.array([p*(e[0]-b),q*(e[1]-b),s*e[2]]); k=len(V); V.extend([a,b_,c_]); N.extend([n]*3); I.append([k,k+1,k+2] if np.cross(b_-a,c_-a)@n>0 else [k,k+2,k+1])
    V=np.array(V); return Malla(V+np.asarray(c),np.array(I),np.array(N),V,None,K,mat)
_ico=None
def ico(n=2):
    f=(1+5**.5)/2; V=np.array([[-1,f,0],[1,f,0],[-1,-f,0],[1,-f,0],[0,-1,f],[0,1,f],[0,-1,-f],[0,1,-f],[f,0,-1],[f,0,1],[-f,0,-1],[-f,0,1]],float); V/=np.linalg.norm(V[0]); F=np.array([[0,11,5],[0,5,1],[0,1,7],[0,7,10],[0,10,11],[1,5,9],[5,11,4],[11,10,2],[10,7,6],[7,1,8],[3,9,4],[3,4,2],[3,2,6],[3,6,8],[3,8,9],[4,9,5],[2,4,11],[6,2,10],[8,6,7],[9,8,1]])
    for _ in range(n):
        E={};V=list(V);G=[]
        def md(a,b):
            k=(min(a,b),max(a,b))
            if k not in E: q=V[a]+V[b]; E[k]=len(V); V.append(q/np.linalg.norm(q))
            return E[k]
        for a,b,c in F: x,y,z=md(a,b),md(b,c),md(c,a); G+=[[a,x,z],[b,y,x],[c,z,y],[x,y,z]]
        V=np.array(V);F=np.array(G)
    return V,F
_ic={}
def _rv(p,s): 
    # ruido suave barato para deformar
    q=p*np.array([1.7,2.3,1.9])+s; return np.sin(q[:,0]+1.3*np.sin(q[:,1]*1.1+s))*np.cos(q[:,1]*1.2+.7*np.sin(q[:,2]*1.4))+.5*np.sin(q[:,2]*2.3+q[:,0]*1.9+s*2)
def roca(r=1.,sem=0,n=2,dur=.28,e=(1,1,1),K=(1,1,1,0),mat='piedra',plano=True):
    """roca: esfera rota por planos al azar"""
    if n not in _ic: _ic[n]=ico(n)
    V,F=_ic[n]; g=np.random.default_rng(sem); V=V.copy()
    for _ in range(int(9*dur/.28)): d=nor(g.standard_normal(3)); h=g.uniform(.62,.92); q=V@d; V-=np.maximum(q-h,0)[:,None]*d
    V=V*(1+.10*dur/.28*_rv(V*1.4,sem)[:,None])*np.asarray(e)*r
    if plano: V2=V[F].reshape(-1,3); I=np.arange(len(V2)).reshape(-1,3); nn=np.cross(V2[1::3]-V2[0::3],V2[2::3]-V2[0::3]); nn/=np.maximum(np.linalg.norm(nn,axis=1,keepdims=True),1e-12); m=Malla(V,F); s=m.N[F].reshape(-1,3)*.35+np.repeat(nn,3,0)*.65; s/=np.linalg.norm(s,axis=1,keepdims=True); return Malla(V2,I,s,V2/r,None,K,mat)
    return Malla(V,F,None,V/r,None,K,mat)
def cristal(r=.1,h=1.,lados=6,punta=.35,sem=0,K=(1,1,1,0),mat='hielo',torc=.12):
    g=np.random.default_rng(sem); a=np.arange(lados)/lados*TAU+g.uniform(-.2,.2,lados); q=r*g.uniform(.8,1.15,lados); B=np.stack([q*np.cos(a),np.zeros(lados),q*np.sin(a)],1); T_=B*g.uniform(.72,.95)+np.array([g.uniform(-torc,torc)*r,h*(1-punta),g.uniform(-torc,torc)*r]); T_[:,1]+=g.uniform(-.06,.06,lados)*h; P=np.array([g.uniform(-.3,.3)*r,h,g.uniform(-.3,.3)*r]); V=[]
    for i in range(lados): j=(i+1)%lados; V+=[B[i],T_[j],B[j],B[i],T_[i],T_[j],T_[i],P,T_[j]]
    V=np.array(V); I=np.arange(len(V)).reshape(-1,3); return Malla(V,I,None,V,None,K,mat)
def cono(r=.1,h=.5,m=14,K=(1,1,1,0),mat='base',curva_=0.,n=10,punta=.004):
    """cuerno: cono con curva hacia +Z"""
    t=np.linspace(0,1,n); return tubo(np.stack([t*0,h*np.sin(t*max(curva_,1e-3))/max(curva_,1e-3) if curva_ else h*t,h*(1-np.cos(t*curva_))/max(curva_,1e-3) if curva_ else t*0],1),lambda x:mix(r,punta,x**1.15),n=n,m=m,K=K,mat=mat)
def aro(R=1.,r=.05,a0=0.,a1=TAU,n=64,m=10,K=(1,1,1,0),mat='base',plano='xz',tapas=False):
    a=np.linspace(a0,a1,n); c,s=np.cos(a)*R,np.sin(a)*R; z=a*0; P=np.stack([c,z,s] if plano=='xz' else ([c,s,z] if plano=='xy' else [z,c,s]),1); return tubo(P,r,n=n,m=m,K=K,mat=mat,tapas=tapas or abs(a1-a0)<TAU-.01)
def lamina(G,K=(1,1,1,0),mat='tela',grosor=0.,energia=None,uv=None):
    """superficie por una grilla (nu,nv,3); doble cara"""
    G=np.asarray(G,float); nu,nv=G.shape[:2]; UV=np.stack(np.meshgrid(np.linspace(0,1,nu),np.linspace(0,1,nv),indexing='ij'),2).reshape(-1,2) if uv is None else uv; K=np.asarray(K,float); K=np.concatenate([K,[0]]) if len(K)==3 else K; Kv=np.broadcast_to(K,(nu*nv,4)).copy()
    if energia is not None: Kv[:,3]=np.asarray(energia).reshape(-1)
    s=np.concatenate([np.zeros((1,nv)),np.cumsum(np.linalg.norm(np.diff(G,axis=0),axis=2),0)]); w=np.concatenate([np.zeros((nu,1)),np.cumsum(np.linalg.norm(np.diff(G,axis=1),axis=2),1)],1); O=np.stack([w,s,s*0],2).reshape(-1,3); return Malla(G.reshape(-1,3),rejilla(nu,nv),None,O,UV,Kv,mat,doble=True)
def extruir(poly,h=.1,bis=.02,K=(1,1,1,0),mat='base'):
    """poligono de shapely (o lista) extruido en Z con bisel"""
    import mapbox_earcut as ec,shapely
    from shapely.geometry import Polygon,MultiPolygon
    ps=list(poly.geoms) if hasattr(poly,'geoms') else [poly]; Vs=[];Ns=[];Is=[];k=0
    def anillo(c): c=np.asarray(c,float)[:-1]; return c
    for p in ps:
        if p.is_empty or p.area<1e-7: continue
        q=p.buffer(-bis,join_style=2,mitre_limit=3) if bis>0 else p
        # cara del frente y de atras, un poco mas chicas por el bisel
        for g in (list(q.geoms) if hasattr(q,'geoms') else [q]):
            if g.is_empty: continue
            rs=[anillo(g.exterior.coords)]+[anillo(i.coords) for i in g.interiors]; P=np.concatenate(rs); fin=np.cumsum([len(r) for r in rs]).astype(np.uint32); t=ec.triangulate_float64(P,fin).reshape(-1,3).astype(int); ar=np.cross(P[t[:,1]]-P[t[:,0]],P[t[:,2]]-P[t[:,0]]) if False else (P[t[:,1],0]-P[t[:,0],0])*(P[t[:,2],1]-P[t[:,0],1])-(P[t[:,2],0]-P[t[:,0],0])*(P[t[:,1],1]-P[t[:,0],1]); t[ar<0]=t[ar<0][:,[0,2,1]]
            for z,s in((h/2,1),(-h/2,-1)): Vs.append(np.concatenate([P,np.full((len(P),1),z)],1)); Ns.append(np.tile([0,0,s],(len(P),1))); Is.append((t if s>0 else t[:,[0,2,1]])+k); k+=len(P)
        for r,hueco in [(p.exterior,False)]+[(i,True) for i in p.interiors]:
            c=anillo(r.coords); 
            if (shapely.geometry.LinearRing(c).is_ccw)==hueco: c=c[::-1]
            n=len(c); a=np.roll(c,-1,0)-c; l=np.linalg.norm(a,axis=1,keepdims=True); a=a/np.maximum(l,1e-9); nn=np.stack([a[:,1],-a[:,0]],1); mv=nn+np.roll(nn,1,0); mv/=np.maximum(np.linalg.norm(mv,axis=1,keepdims=True),1e-9); co=np.maximum((mv*nn).sum(1,keepdims=True),.35); inn=c-mv*bis/co
            for i in range(n):
                j=(i+1)%n; N3=np.array([nn[i,0],nn[i,1],0]); 
                for z0,z1,A,B,nz in((-h/2+bis,h/2-bis,c,c,0),(h/2-bis,h/2,c,inn,1),(-h/2,-h/2+bis,inn,c,-1)):
                    if bis<=0 and nz: continue
                    v=np.array([[*A[i],z0],[*A[j],z0],[*B[j],z1],[*B[i],z1]]); m=nor(N3+np.array([0,0,nz])); Vs.append(v); Ns.append(np.tile(m,(4,1))); Is.append(np.array([[0,1,2],[0,2,3]])+k); k+=4
    V=np.concatenate(Vs); return Malla(V,np.concatenate(Is),np.concatenate(Ns),V,V[:,:2],K,mat)

def cincel(poly,h=.12,pend=1.0,dmax=.085,K=(1,1,1,0),mat='base',simp=.0014,niv=7):
    """letra tallada a cincel: las caras suben desde el borde hasta un filo central. frente en +Z (borde en z=0)"""
    import mapbox_earcut as ec,shapely
    V=[];N=[]
    for p in (list(poly.geoms) if hasattr(poly,'geoms') else [poly]):
        p=p.simplify(simp)
        if p.is_empty or p.area<1e-6: continue
        B=p.boundary; ds=np.linspace(0,dmax,niv); q=[p]+[p.buffer(-d,join_style=2,mitre_limit=4) for d in ds[1:]]
        for k in range(niv):
            g=q[k].difference(q[k+1]) if k<niv-1 else q[k]
            for r in (list(g.geoms) if hasattr(g,'geoms') else [g]):
                if r.is_empty or r.geom_type!='Polygon' or r.area<1e-9: continue
                rs=[np.asarray(c.coords,float)[:-1,:2] for c in [r.exterior,*r.interiors]]; P=np.concatenate(rs); t=ec.triangulate_float64(P,np.cumsum([len(c) for c in rs]).astype(np.uint32)).reshape(-1,3).astype(int)
                if not len(t): continue
                T=P[t]; ar=(T[:,1,0]-T[:,0,0])*(T[:,2,1]-T[:,0,1])-(T[:,2,0]-T[:,0,0])*(T[:,1,1]-T[:,0,1]); T[ar<0]=T[ar<0][:,[0,2,1]]; c=T.mean(1,keepdims=True); X=(T*.96+c*.04).reshape(-1,2); T=T.reshape(-1,2); d=np.minimum(shapely.distance(shapely.points(T),B),dmax)
                if k<niv-1: b=shapely.get_coordinates(shapely.line_interpolate_point(B,shapely.line_locate_point(B,shapely.points(X)))); n=b-X; n/=np.maximum(np.linalg.norm(n,axis=1,keepdims=True),1e-9); nn=np.concatenate([n*pend,np.ones((len(n),1))],1)
                else: nn=np.tile([0,0,1.],(len(T),1))
                V.append(np.concatenate([T,(d*pend)[:,None]],1)); N.append(nn/np.linalg.norm(nn,axis=1,keepdims=True))
        for c in [p.exterior,*p.interiors]:
            C=np.asarray(c.coords,float)[:,:2]; C=C if shapely.geometry.LinearRing(C).is_ccw==(c is p.exterior) else C[::-1]; a,b=C[:-1],C[1:]; n=np.stack([b[:,1]-a[:,1],a[:,0]-b[:,0]],1); n/=np.maximum(np.linalg.norm(n,axis=1,keepdims=True),1e-9); z0,z1=np.zeros((len(a),1)),np.full((len(a),1),-h); A0=np.concatenate([a,z0],1);A1=np.concatenate([a,z1],1);B0=np.concatenate([b,z0],1);B1=np.concatenate([b,z1],1); V.append(np.stack([A1,B1,B0,A1,B0,A0],1).reshape(-1,3)); N.append(np.repeat(np.concatenate([n,0*z0],1),6,0))
    V=np.concatenate(V); N=np.concatenate(N); return Malla(V,np.arange(len(V)).reshape(-1,3),N,V.copy(),None,K,mat)
