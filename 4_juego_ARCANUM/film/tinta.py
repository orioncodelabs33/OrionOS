"""Dibujo a pluma sobre pergamino. Cada pixel guarda color, momento en que llega la tinta y si es pan de oro.
   salida: A = RGBA (tinta sobre aguada), B = (tiempo, oro, borrado, 255)"""
import numpy as np, math, cv2, cairocffi as ca
from shapely.geometry import Polygon,LineString,Point,MultiLineString,box
from shapely.ops import unary_union
from shapely import affinity
F='/orion/juego/fuentes/'
SEPIA=(.13,.065,.035); NEGRO=(.035,.022,.022); ROJO=(.45,.05,.04); AZUL=(.07,.13,.30); OCRE=(.55,.33,.10)
_R=np.random.default_rng(1); _N={}
def ruido(H,W,f,sem=0,oct=4):
    k=(H,W,f,sem,oct)
    if k in _N: return _N[k]
    g=np.random.default_rng(sem+int(f*7)); o=np.zeros((H,W),np.float32); a=1.;s=0
    for i in range(oct): h,w=max(3,int(H/f*2**i)+2),max(3,int(W/f*2**i)+2); o+=a*cv2.resize(g.random((h,w),np.float32),(W,H),interpolation=cv2.INTER_CUBIC); s+=a; a*=.55
    o/=s; o=(o-o.min())/(o.max()-o.min()); _N[k]=o; return o
def suave(P,n=None,cer=False):
    """catmull-rom"""
    P=np.asarray(P,float); 
    if len(P)<3: return P if n is None else P[0]+(P[-1]-P[0])*np.linspace(0,1,n)[:,None]
    Q=np.concatenate([P[-1:],P,P[:2]]) if cer else np.concatenate([2*P[:1]-P[1:2],P,2*P[-1:]-P[-2:-1]]); m=len(Q)-3; k=max(3,int(np.ceil((n or m*12)/m))); t=np.linspace(0,1,k,endpoint=False)[:,None]; o=[]
    for i in range(m): a,b,c,d=Q[i:i+4]; o.append(.5*((2*b)+(-a+c)*t+(2*a-5*b+4*c-d)*t**2+(-a+3*b-3*c+d)*t**3))
    o.append(Q[-2:-1]); return np.concatenate(o)
def densa(P,paso=5.):
    P=np.asarray(P,float); d=np.linalg.norm(np.diff(P,axis=0),axis=1); s=np.concatenate([[0],np.cumsum(d)]); n=max(2,int(s[-1]/paso)+1); q=np.linspace(0,s[-1],n); return np.stack([np.interp(q,s,P[:,0]),np.interp(q,s,P[:,1])],1)
class Hoja:
    def __init__(s,W=2560,H=1440,sem=0):
        s.W,s.H=W,H; s.g=np.random.default_rng(sem); s.st=ca.ImageSurface(ca.FORMAT_ARGB32,W,H); s.sm=ca.ImageSurface(ca.FORMAT_RGB24,W,H); s.so=ca.ImageSurface(ca.FORMAT_A8,W,H); s.c=ca.Context(s.st); s.m=ca.Context(s.sm); s.o=ca.Context(s.so); s.m.set_source_rgb(1,1,1); s.m.paint(); s.m.set_antialias(ca.ANTIALIAS_NONE); s.m.set_operator(ca.OPERATOR_DARKEN)
        for c in(s.c,s.m,s.o): c.set_line_cap(ca.LINE_CAP_ROUND); c.set_line_join(ca.LINE_JOIN_ROUND)
        s.A=np.zeros((H,W,4),np.float32); s.T=np.ones((H,W),np.float32); s.surco=np.zeros((H,W),np.float32); s.guia=[]
    # ---- trazos
    def trazo(s,P,w=5.,t=(0.,1.),col=SEPIA,al=.94,oro=False,tem=1.6,pl=True,fino=(.25,.25),dens=5.,recto=False,guia=False):
        P=densa(P,dens); n=len(P)
        if n<2: return
        if tem: k=max(2,int(n*dens/90)+2); q=s.g.standard_normal((k,2))*tem; u=np.linspace(0,k-1,n); P=P+np.stack([np.interp(u,np.arange(k),q[:,0]),np.interp(u,np.arange(k),q[:,1])],1)*(0 if recto else 1)
        d=np.gradient(P,axis=0); an=np.arctan2(d[:,1],d[:,0]); u=np.linspace(0,1,n); W=np.full(n,float(w)) if np.isscalar(w) else np.interp(u,np.linspace(0,1,len(w)),w)
        if pl: W=W*(.52+.70*np.abs(np.sin(an+math.radians(38))))
        f0,f1=fino; W=W*np.clip(f0+(1-f0)*u*n*dens/38,0,1)*np.clip(f1+(1-f1)*(1-u)*n*dens/38,0,1)*(1+.10*np.interp(u*(n*dens/26+2),np.arange(int(n*dens/26)+4),s.g.standard_normal(int(n*dens/26)+4)))
        tt=t[0]+(t[1]-t[0])*u
        if guia: s.guia.append(np.stack([tt,P[:,0]/s.W,P[:,1]/s.H],1))
        for i in range(n-1):
            x0,y0,x1,y1=*P[i],*P[i+1]; wi=max(.7,(W[i]+W[i+1])/2)
            if oro: s.o.set_source_rgba(1,1,1,1); s.o.set_line_width(wi); s.o.move_to(x0,y0); s.o.line_to(x1,y1); s.o.stroke()
            else: s.c.set_source_rgba(*col,al); s.c.set_line_width(wi); s.c.move_to(x0,y0); s.c.line_to(x1,y1); s.c.stroke()
            v=(tt[i]+tt[i+1])/2; s.m.set_source_rgb(v,v,v); s.m.set_line_width(wi+3); s.m.move_to(x0,y0); s.m.line_to(x1,y1); s.m.stroke()
    def _via(s,c,g):
        for p in (g.geoms if hasattr(g,'geoms') else [g]):
            if p.is_empty or p.geom_type!='Polygon': continue
            for r in [p.exterior,*p.interiors]:
                C=np.asarray(r.coords); c.move_to(*C[0]); [c.line_to(*q) for q in C[1:]]; c.close_path()
    def lleno(s,g,t=.0,col=NEGRO,al=.95,oro=False):
        """mancha solida de tinta (o de oro)"""
        c=s.o if oro else s.c; c.set_source_rgba(*( (1,1,1) if oro else col),1 if oro else al); c.set_fill_rule(ca.FILL_RULE_EVEN_ODD); s._via(c,g); c.fill()
        if np.isscalar(t): s.m.set_source_rgb(t,t,t); s._via(s.m,g.buffer(1.5)); s.m.fill()
        elif len(t)>2 and t[2]=='r':
            cx,cy=t[3]; x0,y0,x1,y1=g.bounds; R=max(math.hypot(x-cx,y-cy) for x in(x0,x1) for y in(y0,y1)); h=g.buffer(1.5)
            for k in range(26,0,-1): f=k/26; tk=t[0]+(t[1]-t[0])*f; s.m.set_source_rgb(tk,tk,tk); s._via(s.m,h.intersection(Point(cx,cy).buffer(R*f**1.3,24))); s.m.fill()
        else: # (t0,t1,'x')
            x0,y0,x1,y1=g.bounds
            for k in range(24): f=(k+.5)/24; tk=t[0]+(t[1]-t[0])*f; q=box(x0+(x1-x0)*k/24-1,y0-2,x0+(x1-x0)*(k+1)/24+1,y1+2); h=g.buffer(1.5).intersection(q); s.m.set_source_rgb(tk,tk,tk); s._via(s.m,h); s.m.fill()
    def rayado(s,g,ang=45,sep=9,w=1.8,t=(0,1),col=SEPIA,al=.8,cruz=False,tem=.8,corta=.0):
        x0,y0,x1,y1=g.bounds; cx,cy=(x0+x1)/2,(y0+y1)/2; R=math.hypot(x1-x0,y1-y0)/2+2; n=int(2*R/sep); L=[]
        for k in range(n): d=-R+sep*(k+.5+.25*s.g.uniform(-1,1)); L.append(affinity.translate(affinity.rotate(LineString([(-R,d),(R,d)]),ang,origin=(0,0)),cx,cy))
        S=[]
        for l in L:
            h=l.intersection(g)
            for q in (h.geoms if hasattr(h,'geoms') else [h]):
                if q.geom_type=='LineString' and q.length>3: S.append(np.asarray(q.coords))
        m=len(S)
        for k,q in enumerate(S):
            if corta: a=s.g.uniform(0,corta); b=1-s.g.uniform(0,corta); q=np.array([q[0]+(q[-1]-q[0])*a,q[0]+(q[-1]-q[0])*b])
            f=k/max(1,m); s.trazo(q,w,(t[0]+(t[1]-t[0])*f,t[0]+(t[1]-t[0])*min(1,f+1.5/max(1,m))),col,al,tem=tem,dens=9)
        if cruz: s.rayado(g,ang+62,sep*1.2,w*.8,t,col,al*.8,False,tem,corta)
    # ---- aguada (acuarela)
    def aguada(s,g,col,al=.5,t=(0.,.5),cen=None,borde=.35,gran=.35,difu=2.5,sem=3):
        x0,y0,x1,y1=[int(v) for v in g.bounds]; p=30; x0,y0,x1,y1=max(0,x0-p),max(0,y0-p),min(s.W,x1+p),min(s.H,y1+p)
        if x1<=x0 or y1<=y0: return
        w,h=x1-x0,y1-y0; S=ca.ImageSurface(ca.FORMAT_A8,w,h); c=ca.Context(S); c.translate(-x0,-y0); c.set_source_rgba(1,1,1,1); c.set_fill_rule(ca.FILL_RULE_EVEN_ODD); s._via(c,g); c.fill(); M=np.frombuffer(S.get_data(),np.uint8).reshape(h,S.get_stride())[:,:w].astype(np.float32)/255
        n1=ruido(s.H,s.W,190,sem)[y0:y1,x0:x1]; n2=ruido(s.H,s.W,17,sem+5,3)[y0:y1,x0:x1]; dx=(n2-.5)*26; dy=(ruido(s.H,s.W,21,sem+9,3)[y0:y1,x0:x1]-.5)*26; yy,xx=np.mgrid[0:h,0:w].astype(np.float32); M=cv2.remap(M,xx+dx.astype(np.float32),yy+dy.astype(np.float32),cv2.INTER_LINEAR); M=cv2.GaussianBlur(M,(0,0),difu); B=np.clip(M-cv2.GaussianBlur(M,(0,0),11),0,1)*1.9
        a=np.clip(M*(1-borde+B*borde*2.2)*(1-gran+gran*2*n2)*(.55+.9*n1),0,1)*al; A=s.A[y0:y1,x0:x1]; q=a[...,None]; oa=A[...,3:]; na=q+oa*(1-q); A[...,:3]=np.where(na>1e-4,(np.asarray(col,np.float32)*q+A[...,:3]*oa*(1-q))/np.maximum(na,1e-4),A[...,:3]); A[...,3:]=na
        if cen is None: cen=((x0+x1)/2,(y0+y1)/2)
        D=np.hypot(xx+x0-cen[0],yy+y0-cen[1]); D/=D.max()+1e-6; tt=t[0]+(t[1]-t[0])*np.clip(D*.8+.35*(n1-.3),0,1); T=s.T[y0:y1,x0:x1]; T[:]=np.where(a>.012,np.minimum(T,tt),T)
    # ---- letras
    def texto(s,x,y,t,tam=60,fu='IMFeENrm28P.ttf',col=NEGRO,ti=(0,1),oro=False,anc='c',al=.95,esp=0,contorno=0):
        from matplotlib.textpath import TextPath; from matplotlib.font_manager import FontProperties; fp=FontProperties(fname=F+fu); X=0; L=[]
        for ch in t:
            if ch==' ': X+=tam*.28+esp; continue
            tp=TextPath((0,0),ch,size=tam,prop=fp); P=[Polygon(a).buffer(0) for a in tp.to_polygons(closed_only=True) if len(a)>3]; 
            if not P: continue
            g=P[0]
            for p in P[1:]: g=g.symmetric_difference(p)
            b=TextPath((0,0),ch+'.',size=tam,prop=fp).get_extents(); bp=TextPath((0,0),'.',size=tam,prop=fp).get_extents(); adv=b.x1-(bp.x1-bp.x0)-tam*.035; L.append((X,g)); X+=adv+esp
        ox={'c':x-X/2,'i':x,'d':x-X}[anc]; n=len(L)
        for k,(dx,g) in enumerate(L):
            q=affinity.translate(affinity.scale(g,1,-1,origin=(0,0)),ox+dx,y); a=ti[0]+(ti[1]-ti[0])*k/n; b=ti[0]+(ti[1]-ti[0])*(k+1)/n; s.lleno(q,(a,b),col,al,oro)
            if contorno: s.trazo(np.asarray(max(q.geoms,key=lambda v:v.area).exterior.coords if hasattr(q,'geoms') else q.exterior.coords),contorno,(a,b),NEGRO,.9,tem=0,dens=3)
        return X
    def fuera(s,ruta):
        a=np.frombuffer(s.st.get_data(),np.uint8).reshape(s.H,s.W,4).astype(np.float32)/255; ia=a[...,3:]; ic=a[...,2::-1]/np.maximum(ia,1e-4); m=np.frombuffer(s.sm.get_data(),np.uint8).reshape(s.H,s.W,4)[...,0].astype(np.float32)/255; o=np.frombuffer(s.so.get_data(),np.uint8).reshape(s.H,s.so.get_stride())[:,:s.W]
        n=ruido(s.H,s.W,7,2,2)[...,None]; ia=ia*(.80+.28*n); ia=np.clip(ia,0,1); W=s.A; na=ia+W[...,3:]*(1-ia); C=np.where(na>1e-4,(ic*ia+W[...,:3]*W[...,3:]*(1-ia))/np.maximum(na,1e-4),0)
        T=np.where((ia[...,0]>.22)|(o>60),m,s.T); T=np.clip(T,0,1); A=np.dstack([np.clip(C,0,1)*255,np.clip(na,0,1)*255]).astype(np.uint8); B=np.dstack([T*255,o,s.surco*255,np.full(o.shape,255)]).astype(np.uint8); g=np.concatenate(s.guia) if s.guia else np.zeros((0,3)); g=g[np.argsort(g[:,0],kind='stable')]; np.savez(ruta,A=A,B=B,G=g); return A,B
def previa(A,B,av=1.):
    """vista plana para revisar"""
    p=np.array([.80,.64,.40])**.5; a=A[...,3:]/255.*(B[...,:1]/255.<=av); o=B[...,1:2]/255.*(B[...,:1]/255.<=av); im=p*(1-a)+A[...,:3]/255.*a; im=im*(1-o)+np.array([.95,.72,.25])*o; return (np.clip(im,0,1)*255).astype(np.uint8)
