"""El plato de la pelicula: mesa, pergamino, velas, tintero, pluma y luz de vela."""
import sys,os; sys.path[:0]=['/orion/juego/motor','/orion/juego/film','/orion/juego/logo']
from magos3d import *
from tiempos import *
from shapely.geometry import Polygon,Point,LineString,box
from shapely import affinity
D_='/orion/juego/film/tex/'; HW,HH=3.2,1.8
def ru(t,f=1.,s=0): # ruido suave 1D entre -1 y 1
    x=t*f+s*17.3; i=math.floor(x); u=x-i; u=u*u*(3-2*u); h=lambda k:(math.sin(k*127.1+s*311.7)*43758.5453)%1*2-1; return h(i)*(1-u)+h(i+1)*u
def llama(t,s=0): return 1+.10*ru(t,7.,s)+.07*ru(t,13.,s+3)+.05*ru(t,2.2,s+7)
def mundo(W=1920,H=1080):
    w=Mundo(W,H); materiales(w); texturas_fx(w); m=w.mats
    m.pon('mesa','madera',capa=.4); m.pon('tintaP','pbr',rug=.22,capa=.6); m.pon('negro','luz',emi=0.); m.pon('hoja','pbr',rug=.5,wrap=.4,doble=1); m.pon('plumaB','tela',su=120,sv=9,doble=1,pel=.5); m.pon('ceraV','cera',emi=.10); m.pon('lacre','cera',emi=.05); m.pon('llamaL','luz',emi=9.); m.pon('oroL','pbr',met=1.,rug=.21,frec=9,vrug=.22,bache=.010,vcol=.12); m.pon('papel','pergamino',ta=-1,su=HW,sv=HH,doble=1); m.pon('lomo','pbr',rug=.5,frec=12,bache=.10,vcol=.7,capa=.25)
    w.pos.update(expo=1.05,brillo=.42,vin=.42,grano=.022,sat=1.04,con=.20,aber=1.0,som=(.004,.002,.0),luc=(.01,.004,-.004)); w.LN=2048; w.oc=.6; return w
def carga(w,n,**k):
    """sube un dibujo y crea su material"""
    z=np.load(D_+n+'.npz'); H,W=z['A'].shape[:2]; ta=w.tex.pon(z['A']); tb=w.tex.pon(z['B']); w.mats.pon('p_'+n,'pergamino',ta=ta,tb=tb,a=0.,b=.012,c=0.,su=k.pop('su',HW),sv=k.pop('sv',HH),doble=1,**k); g=z['G'] if 'G' in z.files else None; return g
def par(w,n,**k): i=w.mats.n[n]; [w.mats.A[i].__setitem__(Mats.P[q],v) for q,v in k.items()]
def hoja(mat='papel',t=0.,des=1.,W=HW,H=HH,y=.012,n=130,m=76,r0=.075,onda=1.,rizo=1.,K=(1,1,1,0),frente=0.,ener=None,cx=0.,cz=0.,desde=-1):
    """pergamino apoyado: ondula, sus bordes se levantan y se desenrolla con des (0..1)"""
    s=np.linspace(0,1,n); q=np.linspace(0,1,m); S_,Q=np.meshgrid(s,q,indexing='ij'); X=(S_-.5)*W; Z=(Q-.5)*H; dx=np.minimum(S_,1-S_)*W; dz=np.minimum(Q,1-Q)*H
    X=X-np.sign(S_-.5)*np.exp(-dx/.03)*(.010+.012*np.sin(Q*37)+.008*np.sin(Q*91+1)); Z=Z-np.sign(Q-.5)*np.exp(-dz/.03)*(.010+.012*np.sin(S_*61)+.008*np.sin(S_*143+2))
    Y=y+onda*(.007*np.sin(X*3.1+1)*np.cos(Z*2.7)+.004*np.sin(X*7.3-Z*4.1)+.004)+rizo*(.085*np.exp(-dx/.10)*(.6+.4*np.sin(Q*5+1))+.030*np.exp(-dz/.06)*(.5+.5*np.sin(S_*9)))
    if frente: u=np.clip((Q-.45)/.55,0,1); an=frente*u*1.0; Lz=u*.55*H; Y=Y+np.where(u>0,Lz*np.sin(an*.9),0); Z=np.where(u>0,(.45-.5)*H+Lz*np.cos(an*.9),Z)
    if des<1:
        L_=W; s0=des*L_; d=np.maximum((S_ if desde<0 else 1-S_)*L_-s0,0); r=r0*np.sqrt(np.maximum(.25,1-des*.8)); th=d/r; r2=r*(1-.018*th); xx=s0+r2*np.sin(th); yy=r-r2*np.cos(th); fl=d>0; bx=xx-L_/2; X=np.where(fl,bx if desde<0 else -bx,X); Y=np.where(fl,y+yy,Y*np.clip((s0-(S_ if desde<0 else 1-S_)*L_)/.12,0,1)+y*(1-np.clip((s0-(S_ if desde<0 else 1-S_)*L_)/.12,0,1)))
    G=np.stack([X+cx,Y,Z+cz],2); uv=np.stack([S_,Q],2).reshape(-1,2); M_=lamina(G,K,mat,uv=uv,energia=ener(X,Z) if ener else None); return M_
def a3(u,v,y=.02,W=HW,H=HH): return np.array([(u-.5)*W,y,(v-.5)*H])
def vela(w,p,alto=.42,r=.075,t=0.,s=0,enc=1.):
    """vela con gotas de cera, mecha y llama. devuelve mallas, efectos, luz"""
    p=np.asarray(p,float); g=np.random.default_rng(40+s); K=(.86,.78,.60); o=[torno([(.001,alto-.02),(r*.55,alto-.022),(r*.82,alto+.004),(r*.98,alto-.008),(r*1.02,alto*.6),(r*1.05,.02),(r*1.35,.0)],40,(*K,.25),'ceraV',onda=lambda u,a:1+.03*np.sin(a*5+u*3)+.02*np.sin(a*9),energia=lambda u:np.clip(1.-u*1.5,0,1)**1.3)]
    for k in range(11): a=g.uniform(0,TAU); L_=alto*g.uniform(.25,.95); x=np.array([math.cos(a),0,math.sin(a)]); o.append(tubo([x*r*.93+[0,alto,0],x*r*1.05+[0,alto-L_*.4,0],x*r*1.08+[0,alto-L_,0]],[.010,.012,.017],n=12,m=8,K=(*K,.15),mat='ceraV'))
    o.append(torno([(r*2.6,.0),(r*2.7,.012),(r*2.3,.018),(r*1.2,.010),(r*1.1,.0)][::-1],40,(*hexa('#8a6a3a'),0),'bronce')); lx=.012*ru(t,3.,s); y0=alto-.01; o.append(tubo([(0,y0-.01,0),(.002,y0+.022,0),(.008,y0+.040,0)],[.0045,.004,.003],n=6,m=6,K=(.02,.015,.01,0),mat='mate')); fx=[]
    if enc>0:
        e=enc*llama(t,s); P=[(.001,0),(.014,.012),(.021,.036),(.019,.064),(.011,.100),(.0006,.142)]; F_=torno([(a_*1.1*(.6+.4*e),b_*e) for a_,b_ in P][::-1],18,(1,.62,.22,0),'llamaL'); V=F_.V.copy(); u=V[:,1]/(.142*e); V[:,0]+=lx*u**2*3; c=np.stack([mix(.25,1.,np.clip(u*4,0,1)),mix(.30,.60,np.clip(u*4,0,1))+.16*np.clip(1-abs(u-.35)*3,0,1),mix(1.,.16,np.clip(u*4.5,0,1))+.20*np.clip(1-abs(u-.35)*3,0,1)],1)*(.35+1.1*np.clip(u*3,0,1))[:,None]; F_=Malla(V,F_.I,F_.N,None,None,np.concatenate([c,0*c[:,:1]],1),'llamaL'); o.append(F_.mover(p=(.006,y0+.012,0))); c0=p+[.006+lx,y0+.07,0]; fx=[lambda w_,R,c,Z:(w_.chispa(R,c,Z,[c0],.62,np.array([1.,.46,.13])*.30*e),w_.chispa(R,c,Z,[c0],.16,np.array([1.,.55,.20])*1.1*e))]
        return [m.mover(p=p) for m in o],fx,(p+[lx,y0+.10,0],e)
    return [m.mover(p=p) for m in o],fx,(p+[0,y0+.1,0],0.)
def tintero(p,K=(.05,.07,.11)):
    p=np.asarray(p,float); o=[torno([(.0,.105),(.052,.104),(.058,.120),(.066,.120),(.068,.108),(.062,.098),(.105,.070),(.118,.040),(.112,.006),(.09,.0)],40,(*K,0),'laca'),torno([(.0,.100),(.052,.100)][::-1],30,(.003,.003,.006,0),'tintaP'),torno([(.060,.112),(.071,.114),(.071,.122),(.058,.124)],36,(1,.70,.32,0),'oro')]; return [m.mover(p=p) for m in o]
def pluma3d(punta,d=(.35,.86,.30),L_=.95,giro=0.,K=(.80,.79,.77),fil=None,brillo=0.):
    """pluma de ave con plumin de oro; punta = donde escribe, d = hacia donde sube"""
    P=np.asarray(punta,float); o=[]; n=70; u=np.linspace(0,1,n); cur=lambda x:np.stack([.10*np.sin(x*1.5)*x*L_,x*L_,0*x],1); C_=cur(u); o.append(tubo(cur(np.linspace(.055,1,30)),lambda x:.0085*(1-x)**.8+.0012,n=30,m=8,K=(.72,.66,.52,0),mat='hueso')); o.append(tubo(cur(np.linspace(0,.075,8)),[.0012,.0075,.0092],n=8,m=10,K=(1,.70,.30,0),mat='oroL'))
    m_=16; t=np.clip((u-.20)/.80,0,1); an=.105*L_*np.sin(np.pi*np.clip(t,.0,1)**.72)**.75*(t>0)
    for l,f in((1,1.),(-1,.62)):
        g=np.random.default_rng(3 if l>0 else 4); cor=np.ones(n)
        for c in g.uniform(.25,.95,5): cor*=1-.42*np.exp(-((u-c)/.012)**2)
        v=np.linspace(0,1,m_)[None]; W_=(an*f*cor)[:,None]; X=C_[:,0:1]+l*v*W_; Y=C_[:,1:2]+v*W_*.75; Z=.030*np.sin(v*2.2)*W_/.1*.8+0*u[:,None]; ba=.80+.20*np.sin(u[:,None]*430-v*9); kk=np.asarray(K)[None,None]*(ba*(.78+.3*v))[...,None]; M_=lamina(np.stack([X,Y,Z],2),(1,1,1,0),'hoja'); M_.K=np.ascontiguousarray(np.concatenate([kk.reshape(-1,3),np.zeros((n*m_,1))],1),f4); o.append(M_)
    R=hacia(d,(math.sin(giro),.0,math.cos(giro))); return [m.mover(R=R,p=P) for m in o]
def libro(p,a=0.,e=(.62,.12,.46),K='#4a1f18',s=0):
    K=hexa(K); o=[caja((e[0],.016,e[2]),(0,y,0),.006,(*K,0),'lomo') for y in(.008,e[1]-.008)]+[caja((e[0]-.05,e[1]-.034,e[2]-.03),(.012,e[1]/2,0),.004,(*hexa('#b89a68')*.8,0),'mate'),caja((.022,e[1],e[2]),(-e[0]/2+.006,e[1]/2,0),.010,(*K,0),'lomo')]+[caja((.030,.012,e[2]+.004),(-e[0]/2+.004,e[1]/2,0),.004,(*K*.6,0),'lomo').mover(R=rot('y',0),p=(0,y,0)) for y in(-.03,.03)]+[aro(.10,.0035,K=(1,.70,.32,0),mat='oro',n=30).mover(p=(.03,e[1]+.001,0))]; R=rot('y',a); return [m.mover(R=R,p=p) for m in o]
def mesa(w,L_=12.): V=np.array([[-L_,0,-L_],[L_,0,-L_],[L_,0,L_],[-L_,0,L_]],float); n=81; g=np.sign(np.linspace(-1,1,n))*np.abs(np.linspace(-1,1,n))**1.25*L_; X,Z=np.meshgrid(g,g,indexing='ij'); return Malla(np.stack([X,0*X,Z],2).reshape(-1,3),rejilla(n,n),np.tile([0,1,0],(n*n,1)),None,None,(1,1,1,0),'mesa',doble=True)
ATR=[]
def atrezo(w):
    """cosas quietas de la mesa"""
    if ATR: return ATR
    o=tintero((1.92,0,-.42))+libro((2.55,0,-1.30),.35)+libro((2.50,.12,-1.32),.12,(.56,.10,.42),'#1f3040')+libro((2.58,.22,-1.28),.52,(.50,.08,.38),'#5a4420')+libro((-3.3,0,-2.2),-.5,(.66,.14,.48),'#2c3a24'); g=np.random.default_rng(6)
    for k in range(9): a=g.uniform(0,TAU); o.append(torno([(.0,.009),(.036,.009),(.040,.0045),(.036,.0)],22,(1,.70,.32,0),'oro').mover(p=(2.05+.10*g.standard_normal(),.0+.009*(k%3),.35+.10*g.standard_normal())))
    o.append(tubo([(-2.05,.03,.62),(-1.72,.03,.90)],.028,n=6,m=14,K=(*hexa('#7a0c14'),0),mat='lacre')); ATR.extend(o); return ATR
def luz_vela(w,t,A=1.,p1=(-2.02,0,-.72),p2=(2.35,0,.72),mira=(0,0,0),e1=1.,e2=1.,luna=1.):
    """dos velas (la primera hace sombra) y un poco de luna"""
    m1,f1,(q1,b1)=vela(w,p1,.46,t=t,s=1,enc=e1); m2,f2,(q2,b2)=vela(w,p2,.30,.085,t=t,s=2,enc=e2)
    w.luz_foco(q1+[-.45,.95,-.40],np.asarray(mira,float)+[.35,0,.25],np.array([1.,.62,.30])*17*b1*A,64,.50,.030,.010); w.puntos=[(q1,4.4,np.array([1.,.52,.20])*.62*b1*A),(q2,4.2,np.array([1.,.52,.20])*1.0*b2*A),((0,1.9,1.2),4.5,np.array([1.,.66,.38])*.16*A)]
    w.contra((-.3,.55,-1.),np.array([.10,.15,.34])*luna,(.9,.35,-.5),np.array([.12,.09,.10])*luna); w.cielo((.010,.012,.022),(.018,.014,.014),(.010,.006,.004)); w.E.ambs=.9; w.cajas=[((-.55,.45,-.7),10,np.array([1.1,.62,.28])*b1*A),((.8,.35,.3),14,np.array([.7,.36,.15])*b2*A),((0,.8,-.6),7,np.array([.05,.07,.14])*luna)]
    w.fondo[:]=0; w.fondo[3:6]=(.006,.0045,.004); w.fondo[6:9]=(.002,.0015,.0015); w.niebla_=(.010*A,.0,14.); w.E.nc[:]=[.006*A,.004*A,.003*A]; w.E.nd=.0; w.E.nh=.4; w.E.ny0=0.; return m1+m2,f1+f2
POL=np.random.default_rng(12).random((260,5))
def polvo(w,t,A=1.,cen=(0,.7,0),ex=(3.6,1.6,2.6)):
    p=POL; P=np.stack([cen[0]+(((p[:,0]+.010*t*(p[:,3]-.3))%1)-.5)*ex[0],cen[1]+(((p[:,1]+.006*t)%1)-.5)*ex[1],cen[2]+(((p[:,2]+.008*t*p[:,4])%1)-.5)*ex[2]],1); k=(.5+.5*np.sin(t*(1+p[:,3]*2)+p[:,4]*40))
    return lambda w_,R,c,Z:w_.chispa(R,c,Z,P,.0016+.0024*p[:,3]**2,np.array([1.,.66,.34])[None]*(k*1.0*A)[:,None])
def camino(t,ks,p=3.):
    """camara: lista de (t, pos, mira, fov); interpola suave (hermite)"""
    T_=[k[0] for k in ks]; V=np.array([[*k[1],*k[2],k[3]] for k in ks],float)
    if t<=T_[0]: v=V[0]
    elif t>=T_[-1]: v=V[-1]
    else:
        i=max(j for j in range(len(T_)) if T_[j]<=t); i=min(i,len(T_)-2); h=T_[i+1]-T_[i]; u=(t-T_[i])/h; tg=lambda j:np.zeros(7) if j in(0,len(T_)-1) else (V[j+1]-V[j-1])/(T_[j+1]-T_[j-1]); a,b=tg(i)*h,tg(i+1)*h; v=(2*u**3-3*u*u+1)*V[i]+(u**3-2*u*u+u)*a+(-2*u**3+3*u*u)*V[i+1]+(u**3-u*u)*b
    d=.004; v=v+np.array([d*ru(t,.55,1),d*ru(t,.5,2),d*ru(t,.45,3),d*ru(t,.6,4)*1.5,d*ru(t,.5,5)*1.5,d*ru(t,.4,6)*1.5,0]); return Cam(v[:3],v[3:6],v[6]),float(np.linalg.norm(v[:3]-v[3:6]))
