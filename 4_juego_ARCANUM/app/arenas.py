"""Las 12 arenas: geometria, luces y las dos caras (normal y rota). Todo por codigo."""
import sys; sys.path[:0]=['/orion/juego/motor','/orion/juego/film']
import numpy as np,math; from motor import Malla,nor,rot,hacia,hexa,ss,mix; from formas import *
from magos3d import engr,hueso_,craneo,seta
A_=np.asarray; f4=np.float32
import formas as _f; from shapely.geometry import Polygon
_caja=caja
def caja(e=(1,1,1),c=(0,0,0),b=.03,K=(1,1,1,0),mat='p'):
    if b>0: return _caja(e,c,b,K,mat)
    e=A_(e,float)/2; V=[];N=[];I=[]
    for ax in range(3):
        for q in(-1,1):
            u,v=(ax+1)%3,(ax+2)%3; n=np.zeros(3); n[ax]=q; k=len(V)
            for i,j in((-1,-1),(1,-1),(1,1),(-1,1)): x=np.zeros(3); x[ax]=q*e[ax]; x[u]=i*e[u]; x[v]=j*e[v]; V.append(x); N.append(n)
            I+=[[k,k+1,k+2],[k,k+2,k+3]] if q>0 else [[k,k+2,k+1],[k,k+3,k+2]]
    return Malla(A_(V)+A_(c),A_(I),A_(N),None,None,K,mat)
def raya(w,l,y,z,K,mat='o'): return Malla(A_([[-w/2,y,z-l/2],[-w/2,y,z+l/2],[w/2,y,z+l/2],[w/2,y,z-l/2]]),A_([[0,1,2],[0,2,3]]),A_([[0,1.,0]]*4),None,None,K,mat)
def tubo(P,r,n=12,m=6,K=(1,1,1,0),mat='p',tapas=True,ovalo=None):
    """tubo liviano: las puntas se cierran con un solo anillo"""
    C=_f.curva(P,n) if len(P)<n else A_(P,float); n=len(C); t=np.linspace(0,1,n); R=A_([r(x) for x in t]) if callable(r) else (np.interp(t,np.linspace(0,1,len(r)),r) if np.ndim(r) else np.full(n,float(r)))
    if tapas: C=np.concatenate([C[:1]-(C[1:2]-C[:1])*.02,C,C[-1:]+(C[-1:]-C[-2:-1])*.02]); R=np.concatenate([[.001],R,[.001]])
    return _f.tubo(C,list(R),n=len(C),m=m,K=K,mat=mat,tapas=False,ovalo=ovalo)
def extruir(P,h,b,K,mat='p'): return _f.extruir(Polygon(P),h,b,K,mat)
def cono(r=.1,h=.5,m=6,K=(1,1,1,0),mat='p',curva_=0.,n=3,punta=.004): return tubo([(0,0,0),(0,h,0)],[r,punta],n=n,m=m,K=K,mat=mat)
def cara(sol=(-.45,.62,.55),lc=(1.1,1.4,2.4),cie=((.010,.016,.040),(.035,.048,.095),(.012,.011,.016)),nieb=((.010,.014,.030),.012,.16),r1=((.7,.35,-.75),(.50,.40,.95)),r2=((-.8,.2,-.6),(.95,.45,.18)),char=(.03,.04,.075),pul=0.,esc=1.,kl=1.,amb=1.):
    """sol, color del sol, (cenit,horizonte,suelo), niebla (color, densidad, caida), contraluces, color que refleja el charco, pulido, escala de luz, fuerza de las luces fijas, luz de relleno de los magos"""
    return dict(sol=nor(sol),lc=A_(lc,float),cie=[A_(c,float) for c in cie],nieb=nieb,r1=r1,r2=r2,char=A_(char,float),pul=pul,esc=esc,kl=kl,amb=amb)
class Ar:
    def __init__(s,n,nom,losa,pared='losa',rp=11.5,K=(.105,.105,.115),tile=.22,clima=0): s.n=n; s.nom=nom; s.losa=losa; s.pared=pared; s.rp=rp; s.Kp=A_(K,float); s.tile=tile; s.g=[]; s.L=[]; s.fx=[]; s.clima=clima; s.dec=None; s.emB=None; s.ciA=s.ciB=None; s.grieta=None
    def pon(s,m,det=1.,met=0.,g=0,em=None,emB=None,p=None,R=None,e=None,K=None):
        """det: cuanta textura de pared; met: brillo/metal; g: 0 fijo, 1 aparece al romperse, 2+ grupos moviles; em/emB: luz propia en cada cara"""
        if isinstance(m,(list,tuple)): [s.pon(x,det,met,g,em,emB,p,R,e,K) for x in m]; return
        if p is not None or R is not None or e is not None: m=m.mover(R=R,p=p,e=e)
        if K is not None: m=m.color(K)
        s.g.append((m,det,met,g,em,em if emB is None else emB))
    def luz(s,p,r,col,kb=1.,fuego=0.,tit=0.): s.L.append((A_(p,float),float(r),A_(col,float),float(kb),float(tit))); (s.fx.append((A_(p,float),fuego)) if fuego else None)
Y=lambda a:rot('y',a)
def pol(r,a,y=0.): return A_([r*math.cos(a),y,r*math.sin(a)])
def mira(a): return Y(-a-math.pi/2)   # +Z del objeto mira al centro... girado para que su frente (+Z) apunte hacia el origen
def columna(r=.32,h=3.6,K=(.44,.40,.36),m=12,rota=0.,sem=0):
    g=np.random.default_rng(sem); hh=h*(1-rota); P=[(r*1.5,0),(r*1.5,.12),(r*1.22,.17),(r*1.22,.27),(r*1.02,.34),(r*.98,hh*.5),(r*.88,hh-.30 if not rota else hh)]
    if not rota: P+=[(r*1.05,hh-.24),(r*1.35,hh-.12),(r*1.35,hh)]
    P+=[(.001,P[-1][1]+(.0 if not rota else .12))]; return torno(P[::-1],m,(*K,0),'p',liso=False)
def bloque(e,c,sem=0,K=(.40,.35,.31),b=.035): g=np.random.default_rng(sem); return caja(e,(0,0,0),b,(*(A_(K)*g.uniform(.82,1.15)),0),'p').mover(R=rot('y',g.uniform(-.02,.02))@rot('z',g.uniform(-.012,.012)),p=c)
def monte(R0,R1,h0,h1,n=96,k=5,sem=3,K=(.05,.05,.06),pico=1.2):
    """anillo de terreno que sube hacia afuera"""
    g=np.random.default_rng(sem); a=np.linspace(0,TAU,n+1); r=np.linspace(0,1,k); f=np.zeros(n+1); [f.__iadd__(g.uniform(.3,1)/(i**.8)*np.sin(i*a+g.uniform(0,6))) for i in range(2,14)]; f=(f-f.min())/(f.max()-f.min()); f[-1]=f[0]; G=[]
    for t in r: rr=R0+(R1-R0)*t; y=h0+(h1*(.25+.75*f**pico)-h0)*t**1.3+(g.normal(0,.18,n+1)*t*(1-t)*4 if 0<t<1 else 0); y=np.broadcast_to(y,(n+1,)).copy(); y[-1]=y[0]; G.append(np.stack([rr*np.cos(a),y,rr*np.sin(a)],1))
    return lamina(A_(G)[:,::-1],(*K,0),'p')
def pasto(n,r0,r1,sem,K,h=(.12,.35),w=.03):
    g=np.random.default_rng(sem); V=[];I=[]
    for i in range(n): p=pol(math.sqrt(g.uniform(r0*r0,r1*r1)),g.uniform(0,TAU)); a=g.uniform(0,TAU); d=A_([math.cos(a),0,math.sin(a)])*w; hh=g.uniform(*h); q=A_([g.normal(0,.25),1,g.normal(0,.25)])*hh; k=len(V); V+=[p-d,p+d,p+q*.55+d*.7,p+q]; I+=[[k,k+1,k+2],[k,k+2,k+3]]
    return Malla(A_(V),A_(I),None,None,None,(*K,0),'p',doble=True)
def arbol(h=6.,r=.30,sem=0,K=(.075,.075,.085),ram=9,m=7,curv=.5,hojas=0,Kh=(.08,.09,.10)):
    g=np.random.default_rng(sem); P=[A_([0,-.1,0.])]; d=A_([g.normal(0,.08),1,g.normal(0,.08)])
    for i in range(5): d=nor(d+g.normal(0,.10*curv,3)*[1,.2,1]); P.append(P[-1]+d*h/5)
    T=curva(P,12); o=[tubo(T,[r*1.55,r*1.02,r*.85,r*.62,r*.36,r*.12],n=9,m=m,K=(*K,0),mat='p')]
    for k in range(5): a=g.uniform(0,TAU); o.append(tubo([T[0]+[0,.35,0],pol(r*2.1,a,.10),pol(r*g.uniform(3.4,5),a+g.uniform(-.3,.3),-.06)],[r*.55,r*.34,r*.06],n=4,m=5,K=(*K,0),mat='p',tapas=False))
    for k in range(ram):
        t=g.uniform(.38,.98); b=T[int(t*11)]; a=k*2.4+g.uniform(-.4,.4); L=h*g.uniform(.22,.42)*(1.15-t*.6); q=[b]; dd=A_([math.cos(a),g.uniform(.15,.7),math.sin(a)])
        for i in range(3): dd=nor(dd+g.normal(0,.28,3)); q.append(q[-1]+dd*L/3)
        rr=r*(.42-.26*t); o.append(tubo(q,[rr,rr*.55,.012],n=5,m=4,K=(*K,0),mat='p',tapas=False)); e=curva(q,7)
        for j in range(2): dd2=nor(dd+g.normal(0,.6,3)); s0=e[3+j*2]; o.append(tubo([s0,s0+dd2*L*.22,s0+(dd2+g.normal(0,.2,3))*L*.45],[rr*.4,rr*.2,.008],n=3,m=3,K=(*K,0),mat='p',tapas=False))
        if hojas: 
            for j in range(hojas): c=e[-1-(j%4)]+g.normal(0,.35,3)*[1,.5,1]; w=g.uniform(.25,.6); R=rot('y',g.uniform(0,TAU))@rot('x',g.uniform(-.7,.7)); V=A_([[-w,0,-w*.6],[w,0,-w*.5],[w*.8,.05,w*.6],[-w*.7,.05,w*.6]])@R.T+c; o.append(Malla(V,A_([[0,2,1],[0,3,2]]),None,None,None,(*(A_(Kh)*g.uniform(.6,1.3)),0),'h',doble=True))
    return o
def cadena(A,B,cae=.4,n=16,r=.05,K=(.10,.09,.085)):
    A=A_(A,float);B=A_(B,float); t=np.linspace(0,1,n); P=A+(B-A)*t[:,None]; P[:,1]-=cae*4*t*(1-t); o=[]
    for i in range(n-1): d=P[i+1]-P[i]; L=np.linalg.norm(d); R=hacia(d)@rot('y',(i%2)*math.pi/2); o.append(aro(1.,.30,0,TAU,8,4,(*K,0),'p','xy').mover(e=(r,L*.62,r)).mover(R=R,p=(P[i]+P[i+1])/2))
    return o
def cuenco(K=(.10,.08,.07),r=.24,h=.9):
    return [torno([(.001,h+.10),(r*.92,h+.14),(r,h+.20),(r*1.08,h+.20),(r*.75,h),(r*.18,h-.08),(r*.14,h*.35),(r*.22,.10),(r*.75,.03),(r*.8,0)],12,(*K,0),'p')]
# ---------------------------------------------------------------- arenas
def a0():
    s=Ar(0,'Anfiteatro de Piedra','losa',K=(.115,.108,.105)); g=np.random.default_rng(3); Kp=(.36,.31,.275)
    P=[(9.4,-.4),(9.4,.55),(10.4,.55),(10.4,1.25),(11.4,1.25),(11.4,1.95),(12.4,1.95),(12.4,2.65),(13.4,2.65),(13.4,3.35),(14.4,3.35),(14.4,4.5),(15.0,4.5),(15.0,2.)]; s.pon(torno(P,64,(*Kp,0),'p',liso=False),1.)
    for k in range(22):
        a=k/22*TAU+.05; ro=0 if g.random()<.66 else g.uniform(.3,.75); s.pon(columna(.30,3.9,Kp,10,ro,k),.9,p=pol(14.7,a,4.5))
        if not ro and k%2==0: s.pon(caja((1.0,.42,4.35),(0,0,0),.04,(*Kp,0),'p'),1.,p=pol(14.55,a+TAU/44,8.6),R=mira(a+TAU/44)@Y(math.pi/2))
    for k in range(11): a=k/11*TAU+.19; p=pol(9.95,a,.55); s.pon(cuenco(),.3,.5,p=p); s.luz(p+[0,1.05,0]+nor(-p)*.35,7.5,(5.2,2.1,.58),1.3,fuego=.42,tit=1)
    for k in range(4): a=k*TAU/4+.48; R=mira(a); s.pon(caja((2.2,2.9,.5),(0,1.2,0),.05,(*(A_(Kp)*.9),0),'p'),1.,p=pol(9.75,a),R=R); s.pon(caja((1.3,2.2,.3),(0,1.0,.22),.02,(.008,.007,.009,0),'n'),0.,p=pol(9.75,a),R=R); [s.pon(caja((.42,2.9,.36),(x,1.25,.34),.05,(*Kp,0),'p'),1.,p=pol(9.75,a),R=R) for x in(-.86,.86)]; s.pon(caja((2.5,.4,.62),(0,2.75,.2),.05,(*Kp,0),'p'),1.,p=pol(9.75,a),R=R)
    for k in range(26): a=g.uniform(0,TAU); f=g.integers(0,5); s.pon(roca(g.uniform(.10,.32),k,0,.3,(1,.7,1),(*(A_(Kp)*g.uniform(.7,1.1)),0),'p'),.8,p=pol(9.8+f+g.uniform(0,.5),a,.6+.7*f))
    for R0,q in((2.3,.05),(2.9,.025),(8.5,.05)): s.pon(torno([(R0-q,.004),(R0-q,.014),(R0+q,.014),(R0+q,.004)][::-1],72,(.85,.52,.20,0),'o'),0.,.9)
    s.pon([raya(.06,.42,.015,2.6,(.85,.52,.20,0)).mover(R=Y(k/33*TAU)) for k in range(33)],0.,.9)
    for k in range(18): a=k/18*TAU+g.uniform(-.1,.1); r=g.uniform(10.5,17); s.pon(roca(g.uniform(.7,1.7),k+50,1,.34,(1.2,.8,1),(*(A_(Kp)*.8),0),'p'),1.,g=1,p=pol(r,a,g.uniform(5.5,11)))
    s.A=cara(lc=(1.05,1.35,2.3),cie=((.014,.022,.055),(.040,.052,.10),(.02,.018,.02)),nieb=((.010,.014,.032),.012,.12)); s.B=cara(sol=(.2,.7,-.6),lc=(2.6,1.25,.45),cie=((.10,.035,.012),(.35,.13,.04),(.30,.10,.02)),nieb=((.060,.020,.008),.016,.10),r1=((.7,.35,-.75),(1.6,.65,.18)),r2=((-.8,.2,-.6),(.35,.35,.9)),char=(.16,.07,.03)); s.grieta=(5,.05,(3.2,.24,.03)); s.monte=('noche',7); return s
def a1():
    s=Ar(1,'La Aguja','metal','metal',rp=10.6,K=(.085,.095,.11),clima=1); g=np.random.default_rng(5); K=(.17,.19,.23); Ko=(.55,.42,.24)
    s.pon(torno([(10.3,.0),(10.3,.18),(10.62,.18),(10.62,.42),(11.1,.42),(11.1,-1.2),(10.4,-2.2),(9.2,-7),(7.5,-22)],48,(*K,0),'p',liso=False),1.,.35)
    for k in range(24): a=k/24*TAU; s.pon(caja((.95,.62,.34),(0,.70,0),.06,(*K,0),'p'),.8,.3,p=pol(10.86,a),R=mira(a))
    for k in range(6): a=k/6*TAU+.26; p=pol(11.0,a); s.pon([torno([(.42,0),(.42,1.5),(.52,1.6),(.52,1.9),(.34,2.0),(.26,3.4),(.34,3.5),(.05,5.6),(.001,6.4)][::-1],8,(*K,0),'p',liso=False),esfera((0,3.45,0),.36,7,10,(*Ko,0),'o')],.7,.4,p=p); s.pon(esfera((0,1.75,0),.17,6,8,(.25,.6,1,1.),'l'),0,0,em=(1.0,2.4,4.6),emB=(3.6,2.2,.8),p=p+nor(-p)*.48); s.luz(p*.94+[0,1.75,0],6.5,(.40,1.0,2.1),.8)
    for k in range(3): # campanas en sus arcos
        a=k/3*TAU+.95; R=mira(a); o=[tubo([(-1.1,0,0),(-1.1,2.2,0),(-.75,3.1,0),(0,3.45,0),(.75,3.1,0),(1.1,2.2,0),(1.1,0,0)],.13,n=16,m=7,K=(*K,0),mat='p')]; s.pon(o,.6,.4,p=pol(11.9,a,.2),R=R); s.pon(torno([(.0,3.05),(.14,3.03),(.26,2.86),(.32,2.4),(.52,2.02),(.47,2.0),(.0,2.2)],14,(*Ko,0),'o'),.15,.85,p=pol(11.9,a,.2),R=R)
    for k in range(13): # agujas vecinas, mas abajo
        a=k/13*TAU+g.uniform(-.15,.15); r=g.uniform(24,52); h=g.uniform(-9,7); w_=g.uniform(1.3,2.6); s.pon(torno([(w_*1.2,-40),(w_,h-9),(w_*1.35,h-8.6),(w_*1.35,h-7.6),(w_*.8,h-7.2),(w_*.62,h-3),(w_*.8,h-2.7),(.05,h+4),(.001,h+5)][::-1],8,(*(A_(K)*.7),0),'p',liso=False),.6,.2,p=pol(r,a)); [s.pon(caja((.30,.5,.08),(0,h-5+j*1.0,w_*.70),.01,(1,.7,.3,1),'l'),0,0,em=(2.2,1.2,.4),p=pol(r,a),R=mira(a)) for j in range(2)]
    s.pon(torno([(4.4,.004),(4.4,.016),(4.52,.016),(4.52,.004)][::-1],64,(.30,.65,1,1),'l'),0,0,em=(.10,.30,.62),emB=(1.2,.7,.2)); s.pon(torno([(8.9,.004),(8.9,.016),(9.0,.016),(9.0,.004)][::-1],72,(.30,.65,1,1),'l'),0,0,em=(.10,.30,.62),emB=(1.2,.7,.2))
    s.A=cara(sol=(-.35,.75,.55),lc=(.55,.75,1.25),cie=((.030,.042,.075),(.085,.11,.17),(.02,.028,.045)),nieb=((.032,.044,.072),.020,.05),r1=((.7,.35,-.75),(.45,.75,1.5)),r2=((-.8,.2,-.6),(.35,.45,.9)),char=(.075,.10,.16)); s.B=cara(sol=(.62,.30,-.72),lc=(4.2,2.3,1.05),cie=((.10,.16,.38),(.75,.42,.22),(.40,.26,.20)),nieb=((.34,.19,.12),.012,.05),r1=((.62,.3,-.72),(2.6,1.35,.55)),r2=((-.8,.2,-.6),(.35,.5,1.2)),char=(.42,.26,.16)); s.charco=1.; return s
def a2():
    s=Ar(2,'La Cornisa','lava','lava',rp=10.4,K=(.075,.062,.060),clima=2); g=np.random.default_rng(8); K=(.085,.072,.072)
    n=0
    for an in range(3): # columnas de basalto
        for k in range(26+an*6):
            a=k/(26+an*6)*TAU+g.uniform(-.05,.05); 
            if min(abs((a-c+math.pi)%TAU-math.pi) for c in(.9,3.0,5.1))<.17: continue
            r=10.7+an*1.35+g.uniform(-.25,.25); h=(.35+an*1.25)*g.uniform(.6,1.5)+ (g.random()<.2)*1.4; w_=g.uniform(.62,.82); m=torno([(w_*.97,h),(w_,h-.06),(w_*1.02,-3.)],6,(*(A_(K)*g.uniform(.75,1.3)),0),'p',liso=False); t=torno([(.001,h+g.uniform(-.02,.06)),(w_*.97,h)],6,(*(A_(K)*1.15),0),'p',liso=False); s.pon([m,t],1.,.05,p=pol(r,a),R=Y(g.uniform(0,1)))
    for c in(.9,3.0,5.1): # cascadas de lava
        G=[]; 
        for i,t in enumerate(np.linspace(0,1,14)): r=17-6.0*t**.6+(-.7*ss(.8,1,t)); y=8.5*(1-t)**1.6-.55; wd=1.0+.8*t; G.append([pol(r,c+wd*u/r,y+.10*math.sin(5*u+i)) for u in np.linspace(-1,1,6)])
        s.pon(lamina(A_(G),(1,.4,.1,1),'l'),1,0,em=(3.4,.60,.055),emB=(6.0,1.35,.14)); s.luz(pol(11.4,c,1.5),9.,(5.5,1.75,.35),1.7)
        [s.pon(roca(g.uniform(1.1,2.0),k*7+int(c*9),1,.32,(1,1.5,1),(*K,0),'p'),1.,p=pol(14.5-1.2*(k//2),c+(.24+.03*k)*(1 if k%2 else -1),1.2+2.0*(k//2)*-.5+1.2)) for k in range(6)]
    s.pon(torno([(10.2,-.02),(10.5,-.10),(11.4,-.55),(30,-.62)][::-1],48,(1,.35,.08,1),'l'),1,0,em=(2.2,.36,.03),emB=(4.8,1.05,.10))
    s.pon(monte(15.5,34,-1,11,56,5,4,(.050,.040,.040)),1.)
    for k in range(7): a=g.uniform(0,TAU); s.pon(roca(g.uniform(.12,.3),k+90,1,.3,(1,.8,1),(*K,0),'p'),.8,p=pol(g.uniform(9.4,10.1),a,.03))
    s.A=cara(sol=(.62,.55,.56),lc=(1.5,.62,.24),cie=((.045,.018,.012),(.20,.065,.022),(.24,.065,.010)),nieb=((.060,.018,.006),.018,.07),r1=((.7,.25,-.75),(1.9,.62,.16)),r2=((-.8,.2,-.6),(.75,.28,.35)),char=(.2,.07,.02)); s.B=cara(sol=(.3,.45,-.84),lc=(3.8,1.6,.5),cie=((.16,.05,.018),(.60,.20,.05),(.65,.20,.03)),nieb=((.16,.048,.012),.022,.06),r1=((.7,.25,-.75),(3.4,1.2,.28)),r2=((-.8,.2,-.6),(2.0,.7,.2)),char=(.4,.14,.03)); s.brasa=(1.35,(3.2,.80,.10)); s.grieta=(7,.08,(4.6,.24,.02)); return s
def coral(h=1.2,sem=0,K=(.55,.30,.28),r=.09,niv=3):
    g=np.random.default_rng(sem); o=[]
    def rama(p,d,L,r,k):
        q=p+d*L*.5+g.normal(0,.05,3)*L; e=p+d*L; o.append(tubo([p,q,e],[r,r*.85,r*.7],n=3 if k==niv else 2,m=5 if k==niv else 4,tapas=k==0,K=(*(A_(K)*g.uniform(.75,1.2)),0),mat='p'))
        if k: [rama(e,nor(d+g.normal(0,.55,3)+[0,.25,0]),L*g.uniform(.6,.85),r*.68,k-1) for _ in range(2 if k<niv else 3)]
    rama(np.zeros(3),A_([0,1.,0]),h*.42,r,niv); return o
def costillar(n=7,L=5.,R=1.5,K=(.62,.58,.48),r=.10,sem=0):
    o=[tubo([(0,.25+.25*math.sin(math.pi*t),-L/2+L*t) for t in np.linspace(0,1,6)],[r*1.2,r*1.7,r*1.5,r],n=9,m=6,K=(*K,0),mat='p')]
    for k in range(n): z=-L/2+L*(k+.5)/n; q=R*math.sin(math.pi*(.18+.72*(k+.5)/n)); [o.append(tubo([(0,.35,z),(x*q*.85,q*.55,z+.05),(x*q,q*1.25,z+.12),(x*q*.55,q*1.95,z+.2)],[r,r*.9,r*.7,r*.25],n=9,m=5,K=(*K,0),mat='p')) for x in(-1,1)]
    return o
def a3():
    s=Ar(3,'Fondo Seco','barro','barro',K=(.215,.180,.135),clima=3); g=np.random.default_rng(12); Km=(.20,.135,.085)
    # casco hundido
    R=mira(-1.35)@Y(1.1); p0=pol(14.5,-1.35,-.6); L=9.; 
    for k in range(10): z=-L/2+L*k/9; q=2.6*math.sin(math.pi*(.10+.80*k/9))**.6; [s.pon(tubo([(0,-.2,z),(x*q*.8,.35,z),(x*q,1.7,z),(x*q*.92,3.1+.5*abs(k-4.5)/4.5,z)],[.13,.13,.11,.09],n=8,m=5,K=(*Km,0),mat='p'),.8,p=p0,R=R@rot('z',.30)) for x in(-1,1)]
    for j in range(7):
        for x in(-1,1):
            if g.random()<.24: continue
            a0_,a1_=sorted(g.uniform(0,1,2)); a0_,a1_=(0,1) if a1_-a0_<.35 else (a0_,a1_); G=[]
            for y in(0,.36): G.append([(x*2.6*math.sin(math.pi*(.10+.80*t))**.6*(.80+.2*ss(0,2,j*.42+y))*(1 if j else .55),.15+j*.44+y,-L/2+L*t) for t in np.linspace(a0_,a1_,8)])
            s.pon(lamina(A_(G),(*(A_(Km)*g.uniform(.6,1.15)),0),'p'),1.,p=p0,R=R@rot('z',.30))
    s.pon(tubo([(0,0,1),(.5,3.5,1.2),(.9,7.,1.4)],[.24,.18,.10],n=8,m=7,K=(*Km,0),mat='p'),.8,p=p0,R=R@rot('z',.42)); s.pon(tubo([(-1.7,4.7,1.2),(2.6,5.4,1.3)],.09,n=4,m=5,K=(*Km,0),mat='p'),.8,p=p0,R=R@rot('z',.42))
    s.pon(costillar(8,7.5,2.0,(.60,.56,.46),.13),.5,p=pol(13.4,1.25,-.25),R=mira(1.25)@Y(1.35)); s.pon(costillar(5,3.6,1.1,(.60,.56,.46),.09,3),.5,p=pol(12.5,3.55,-.2),R=mira(3.5)@Y(.4))
    for k in range(22): a=k/22*TAU+g.uniform(-.1,.1); r=g.uniform(10.4,16.5); C=((.50,.20,.17),(.46,.32,.13),(.22,.30,.28),(.44,.22,.30))[k%4]; s.pon(coral(g.uniform(.8,2.3),k,C,g.uniform(.07,.13),2),.5,p=pol(r,a,-.05))
    for k in range(34): a=g.uniform(0,TAU); r=g.uniform(9.8,17); e_=g.uniform(.25,1.3)*(1 if r>11 else .45); s.pon(roca(e_,k+20,1,.30,(1.25,.75,1),(*(A_((.26,.22,.17))*g.uniform(.7,1.2)),0),'p'),1.,p=pol(r,a,e_*.12))
    an=[tubo([(0,.2,0),(0,2.6,0)],.13,n=3,m=6,K=(.13,.08,.055,0),mat='p'),aro(.26,.06,0,TAU,14,5,(.13,.08,.055,0),'p','xy').mover(p=(0,2.85,0)),tubo([(-.75,2.2,0),(.75,2.2,0)],.08,n=3,m=5,K=(.13,.08,.055,0),mat='p'),tubo([(-1.05,1.05,0),(-.75,.35,0),(0,0,0),(.75,.35,0),(1.05,1.05,0)],[.03,.13,.17,.13,.03],n=11,m=6,K=(.13,.08,.055,0),mat='p')]; s.pon(an,.6,.25,p=pol(11.4,2.35,.1),R=mira(2.35)@Y(.4)@rot('z',.42)); s.pon(cadena(pol(11.4,2.35,2.6)+[-.9,0,0],pol(13.6,2.0,.1),.9,15,.12,(.13,.08,.055)),.4,.2)
    s.pon(monte(15,40,-.2,8,56,5,9,(.20,.165,.13),1.6),1.); s.pon(monte(s.rp-.25,16.6,-.03,.42,64,4,79,(.20,.165,.13),1.2),1.)
    s.A=cara(sol=(.35,.80,.45),lc=(2.0,1.85,1.35),cie=((.22,.30,.31),(.52,.52,.42),(.16,.13,.09)),nieb=((.30,.31,.26),.030,.05),r1=((.7,.35,-.75),(.75,.85,.75)),r2=((-.8,.2,-.6),(.75,.55,.35)),char=(.36,.40,.36),amb=.75); s.B=cara(sol=(.15,.95,.25),lc=(.55,1.5,1.9),cie=((.05,.28,.40),(.02,.13,.22),(.015,.05,.07)),nieb=((.012,.085,.14),.055,.0),r1=((.7,.35,-.75),(.25,.9,1.3)),r2=((-.8,.2,-.6),(.15,.5,.9)),char=(.03,.16,.22)); s.charco=.35; s.agua=1; return s
def a4():
    s=Ar(4,'Bosque de Grafito','bosque','tabla',K=(.165,.150,.135),clima=4); g=np.random.default_rng(21); K=(.105,.105,.115)
    s.pon(monte(s.rp-.25,48,-.03,1.6,64,5,77,(.120,.112,.100),1.6),1.)
    for k in range(17): a=k/17*TAU+g.uniform(-.12,.12); r=g.uniform(10.4,12.6); s.pon(arbol(g.uniform(7,10),g.uniform(.28,.50),k,A_(K)*g.uniform(.7,1.15),7,6,.9),1.,p=pol(r,a),R=Y(g.uniform(0,6)))
    for k in range(30): a=k/30*TAU+g.uniform(-.1,.1); r=g.uniform(14,24); h=g.uniform(8,13); s.pon(tubo([(0,-.2,0),(g.uniform(-.4,.4),h*.5,g.uniform(-.4,.4)),(g.uniform(-.8,.8),h,g.uniform(-.8,.8))],[.42,.30,.12],n=5,m=6,K=(*(A_(K)*.75),0),mat='p',tapas=False),1.,p=pol(r,a))
    for k in range(15): a=g.uniform(0,TAU); r=g.uniform(9.6,12.); c=(.25,.85,.75) if k%3 else (.75,.45,1.); p=pol(r,a); n_=g.integers(2,5); [s.pon(torno([(.001,h_:=.32*q),(.10*q,.30*q),(.17*q,.22*q),(.15*q,.205*q),(.03*q,.22*q),(.03*q,.0)],9,(*c,1),'l'),0,0,em=A_(c)*.75,emB=A_((.35,1.3,.55))*1.5,p=p+[g.normal(0,.22),0,g.normal(0,.22)]) for q in g.uniform(.7,1.7,n_)]; (s.luz(p+[0,.35,0]-p*.03,2.8,A_(c)*.55,2.) if k%2==0 else None)
    s.pon(pasto(520,9.7,17,5,(.085,.095,.095),(.15,.55),.028),0.)
    for k in range(12): a=g.uniform(0,TAU); s.pon(roca(g.uniform(.2,.7),k,1,.3,(1.2,.7,1),(.10,.10,.105,0),'p'),1.,p=pol(g.uniform(9.8,13),a,.05))
    s.pon(tubo([pol(10.2,2.0,.25),pol(11.0,2.3,.42),pol(12.6,2.65,.30)],[.36,.40,.33],n=8,m=9,K=(*K,0),mat='p'),1.)
    for k in range(14): # al cerrarse: arcos de ramas
        a=k/14*TAU+.1; q=[pol(10.6,a,-.4),pol(10.3,a+.12,2.6),pol(8.6,a+.28,5.2),pol(5.2,a+.42,6.9)]; s.pon(tubo(q,[.34,.26,.17,.03],n=14,m=6,K=(*(A_(K)*.8),0),mat='p',tapas=False),1.,g=1); [s.pon(tubo([q[1]+[0,.4*j,0],q[1]+nor(-q[1])*(1.1+.3*j)+[0,1.1+.5*j,0],q[1]+nor(-q[1])*(1.7+.5*j)+pol(.8,a+1.6)+[0,1.5+.6*j,0]],[.09,.05,.01],n=5,m=4,K=(*(A_(K)*.8),0),mat='p',tapas=False),1.,g=1) for j in(0,2)]
    s.A=cara(sol=(-.40,.80,-.45),lc=(2.3,2.6,3.0),cie=((.040,.052,.072),(.095,.115,.14),(.020,.022,.024)),nieb=((.050,.062,.080),.026,.12),r1=((.7,.35,-.75),(.65,.80,1.15)),r2=((-.8,.2,-.6),(.35,.55,.65)),char=(.05,.06,.08)); s.B=cara(sol=(.3,.9,.3),lc=(.35,.95,.50),cie=((.010,.030,.022),(.030,.085,.050),(.008,.022,.012)),nieb=((.012,.045,.028),.055,.12),r1=((.7,.35,-.75),(.35,1.4,.6)),r2=((-.8,.2,-.6),(.5,.3,.95)),char=(.02,.06,.04),kl=2.2); s.charco=.25; return s
def cortina(a0_,a1_,r,y0,y1,K,n=60,pl=22,am=.16,sem=0):
    g=np.random.default_rng(sem); a=np.linspace(a0_,a1_,n); G=[]
    for t in np.linspace(0,1,7): q=am*(.35+.65*(1-t)); G.append([pol(r+q*math.sin(x*pl*3.1+.5*math.sin(x*7))+.04*math.sin(x*61),x,y1+(y0-y1)*(1-t)) for x in a])
    return lamina(A_(G)[::-1],(*K,0),'t')
def a5():
    s=Ar(5,'Teatro Vacío','tabla','tabla',rp=10.6,K=(.165,.095,.055),clima=5); g=np.random.default_rng(31); Ko=(.70,.47,.19); Kr=(.30,.018,.022)
    s.pon(torno([(10.2,.0),(10.6,.0),(10.6,-1.6)][::-1],64,(.12,.065,.036,0),'p',liso=False),1.)
    # fondo: telon, luna pintada y patas
    for a0_,a1_,r in((-2.55,-1.98,10.7),(-1.16,-.59,10.7),(-3.05,-2.62,12.0),(-.52,-.09,12.0)): s.pon(cortina(a0_,a1_,r,-.05,8.2,Kr,46,17,.17,int(r*3+a0_)),0.)
    s.pon(cortina(-2.62,-.52,13.4,-.05,9.,(.020,.028,.060),50,7,.10,5),0.); s.pon(torno([(.001,.06),(1.55,.05),(1.6,.0)],30,(.95,.86,.62,1),'l').mover(R=rot('x',math.pi/2)),0,0,em=(1.05,.92,.62),emB=(.10,.09,.07),p=(0,4.6,-13.0)); s.pon(cortina(-2.62,-.52,10.4,6.6,8.4,Kr,60,20,.13,9),0.); s.pon(torno([(.001,.0),(.10,.02),(.001,.04)],5,(1,.8,.4,1),'l').mover(R=rot('x',math.pi/2)),0)
    for i in range(16): x,y=g.uniform(-5.5,5.5),g.uniform(2.6,7.6); s.pon(torno([(.001,.03),(.09,.0)],5,(1,.86,.5,1),'l').mover(R=rot('x',math.pi/2)),0,0,em=(1.5,1.2,.55),emB=(.1,.08,.05),p=(x,y,-math.sqrt(max(1,170-x*x))))
    # boca del escenario
    for sx in(-1,1):
        a=-math.pi/2+sx*1.62; s.pon(columna(.42,8.6,(.42,.33,.22),12),.4,.2,p=pol(10.9,a)); s.pon([torno([(.62,0),(.62,.5),(.5,.6),(.5,.62)][::-1],12,(*Ko,0),'o'),torno([(.40,8.0),(.66,8.3),(.66,8.6)][::-1],12,(*Ko,0),'o')],.1,.8,p=pol(10.9,a))
    # platea: butacas y palcos
    for f in range(5):
        r=12.4+f*1.35; n=int(r*1.15); y=-1.35+f*.30; s.pon(torno([(r-.7,y),(r+.65,y),(r+.65,y+.30)][::-1],40,(.085,.020,.022,0),'p',liso=False,vuelta=2.55).mover(R=Y(-.30)),.3)
        for k in range(n): a=.32+(2.50)*(k+.5)/n; s.pon([caja((.58,.62,.12),(0,.62,-.22),.05,(*Kr,0),'t'),caja((.58,.16,.5),(0,.36,.05),.05,(*(A_(Kr)*1.15),0),'t')],0.,p=pol(r,a,y),R=mira(a))
    for y,r in((2.2,18.4),(5.0,18.9)):
        s.pon(torno([(r,y),(r,y+.95),(r+.18,y+1.0),(r+.18,y+.02),(r+2.4,y)][::-1],48,(.33,.20,.115,0),'p',liso=False,vuelta=3.6).mover(R=Y(-.23)),.4); s.pon(torno([(r-.04,y+.92),(r-.06,y+1.05),(r+.22,y+1.05)][::-1],48,(*Ko,0),'o',vuelta=3.6).mover(R=Y(-.23)),0,.8); s.pon(torno([(r+2.4,y),(r+2.5,y+2.7)],24,(.11,.02,.025,0),'p',vuelta=3.6).mover(R=Y(-.23)),.3)
        for k in range(9): a=-.05+3.25*k/8; s.pon(esfera((0,0,0),.12,5,7,(1,.8,.5,1),'l'),0,0,em=(2.6,1.5,.6),emB=(.22,.12,.05),p=pol(r-.18,a,y+.5))
    for k in range(17): a=.10+(math.pi-.2)*k/16; p=pol(10.35,a,.02); s.pon(torno([(.001,.03),(.12,.03),(.17,.12),(.19,.12),(.15,-.02)],8,(*Ko,0),'o'),0,.7,p=p); s.pon(esfera((0,.06,0),.08,5,7,(1,.8,.5,1),'l'),0,0,em=(4.,2.5,1.1),emB=(.25,.15,.06),p=p); (s.luz(p*.97+[0,.35,0],4.6,(2.4,1.45,.60),1.3) if k%2==0 else None)
    s.pon([aro(1.5,.05,0,TAU,24,5,(*Ko,0),'o'),aro(.9,.04,0,TAU,18,5,(*Ko,0),'o').mover(p=(0,.6,0)),tubo([(0,.2,0),(0,4,0)],.03,n=2,m=4,K=(*Ko,0),mat='o')],0,.8,p=(0,8.2,3.5)); [s.pon(esfera((1.5*math.cos(a),.14,1.5*math.sin(a)),.09,5,6,(1,.8,.5,1),'l'),0,0,em=(3.4,2.1,.95),emB=(.15,.1,.05),p=(0,8.2,3.5)) for a in np.linspace(0,TAU,13)[:-1]]; s.luz((0,7.6,3.5),17,(3.0,1.9,.85),1.4)
    s.A=cara(sol=(-.18,.86,.48),lc=(3.1,2.35,1.55),cie=((.012,.008,.008),(.028,.014,.012),(.020,.010,.008)),nieb=((.020,.010,.009),.010,.05),r1=((.7,.35,-.75),(1.3,.55,.35)),r2=((-.8,.2,-.6),(.55,.45,1.1)),char=(.10,.06,.035),pul=.20,amb=1.6); s.B=cara(sol=(0,1,.02),lc=(.18,.16,.20),cie=((.004,.004,.007),(.009,.007,.012),(.004,.003,.004)),nieb=((.004,.003,.006),.012,.05),r1=((.7,.35,-.75),(.55,.50,.75)),r2=((-.8,.2,-.6),(.45,.25,.65)),char=(.02,.02,.03),pul=.22,kl=.05,amb=.9); s.foco=1; return s
def a6():
    s=Ar(6,'Terraza del Mediodía','marmol','marmol',rp=11.4,K=(.62,.585,.53),clima=6); g=np.random.default_rng(41); K=(.70,.665,.60); Ko=(.95,.66,.26)
    s.pon(torno([(11.2,.0),(11.2,.16),(11.75,.16),(11.75,-.9),(12.6,-.9),(12.6,-1.7),(13.6,-1.7),(13.6,-6),(9,-16),(3,-26)],56,(*K,0),'p',liso=False),1.)
    for k in range(18):
        a=k/18*TAU+.09; ro=(k in(5,11,12))*.55; s.pon(columna(.36,5.0,K,12,ro,k),.5,p=pol(11.45,a,.16))
        if not ro and k not in(4,10,17): b=a+TAU/36; s.pon(caja((.8,.55,4.0),(0,0,0),.04,(*K,0),'p'),.6,p=pol(11.4,b,5.4),R=mira(b)@Y(math.pi/2)); s.pon(caja((.95,.14,4.1),(0,.34,0),.03,(*Ko,0),'o'),0,.8,p=pol(11.4,b,5.4),R=mira(b)@Y(math.pi/2))
    for k in range(18): # baranda
        a=k/18*TAU+.09+TAU/36; R=mira(a); s.pon(caja((3.2,.12,.30),(0,.98,0),.03,(*K,0),'p'),.4,p=pol(11.55,a,.16),R=R); [s.pon(torno([(.09,.86),(.05,.7),(.10,.4),(.11,.28),(.05,.12),(.09,.0)],6,(*K,0),'p'),0,p=pol(11.55,a,.18)+R@A_([x,0,0])) for x in np.linspace(-1.3,1.3,6)]
    sol_=[torno([(.001,.10),(1.0,.09),(1.15,.0),(1.0,-.09),(.001,-.10)],28,(*Ko,0),'o').mover(R=rot('x',math.pi/2))]+[Malla(A_([[-.16,1.22,0],[.16,1.22,0],[0,2.0+.35*(k%2),0],[0,1.4,.07],[0,1.4,-.07]]),A_([[0,3,2],[3,1,2],[4,0,2],[1,4,2]]),None,None,None,(*Ko,0),'o',doble=True).mover(R=rot('z',k/16*TAU)) for k in range(16)]; s.pon(sol_,0,.95,em=(.20,.13,.04),emB=(2.6,1.5,.4),p=(0,5.4,-15.2)); s.pon(columna(.5,3.4,K,12),.5,p=(0,-.6,-15.2)); s.pon(torno([(2.4,-.6),(2.4,-1.4),(1.8,-3),(.5,-8)],20,(*K,0),'p',liso=False),1.,p=(0,0,-15.2))
    for k in range(6): a=k/6*TAU+.6; p=pol(10.6,a,.0); s.pon(torno([(.001,.52),(.30,.52),(.36,.60),(.42,.60),(.34,.1),(.24,.0)],10,(.60,.36,.24,0),'p'),.2,p=p); [s.pon(torno([(.001,h1),(w_,h1-(h1-h0)*.75),(w_*.7,h0)],7,(.055,.13,.055,0),'h',onda=lambda t,a:1+.18*np.sin(a*5+t*9)),0,p=p) for h0,h1,w_ in((.5,2.6,.32),(1.1,3.3,.22))]
    for k in range(9): a=k/9*TAU+.2; r=g.uniform(28,60); e_=g.uniform(2,5); y=g.uniform(-9,3); s.pon(roca(e_,k,1,.3,(1.5,.8,1.2),(.42,.39,.35,0),'p'),1.,p=pol(r,a,y)); [s.pon(columna(.5,g.uniform(3,6),K,8,.3,j),.3,p=pol(r,a,y+e_*.62)+[g.uniform(-2,2),0,g.uniform(-2,2)]) for j in range(3)]
    s.pon(torno([(3.2,.003),(3.2,.010),(3.42,.010),(3.42,.003)][::-1],64,(*Ko,0),'o'),0,.9); [s.pon(Malla(A_([[-.18,.008,3.6],[.18,.008,3.6],[0,.008,4.9+.6*(k%2)]]),A_([[0,1,2]]),A_([[0,1,0]]*3),None,None,(*Ko,0),'o',doble=True).mover(R=Y(k/16*TAU)),0,.9) for k in range(16)]
    s.A=cara(sol=(.42,.72,.55),lc=(4.4,3.9,3.0),cie=((.22,.42,.95),(.95,1.0,1.05),(.55,.50,.42)),nieb=((.62,.72,.86),.006,.02),r1=((.7,.35,-.75),(.8,1.0,1.4)),r2=((-.8,.2,-.6),(1.1,.85,.55)),char=(.40,.56,.85),pul=.24,amb=.50); s.B=cara(sol=(.50,.28,-.82),lc=(4.6,2.3,.85),cie=((.13,.09,.34),(1.2,.55,.32),(.50,.26,.26)),nieb=((.55,.27,.20),.007,.03),r1=((.5,.28,-.82),(3.0,1.4,.45)),r2=((-.8,.2,-.6),(.75,.4,1.3)),char=(.55,.32,.40),pul=.75,amb=.7); s.charco=0.; return s
def num_romano(t,h=.9):
    o=[]; x=0; w_=h*.13
    def bar(x0,y0,x1,y1,w=w_): d=nor(A_([x1-x0,y1-y0])); n=A_([-d[1],d[0]])*w/2; P=A_([[x0,y0]+n,[x0,y0]-n,[x1,y1]-n,[x1,y1]+n]) if False else A_([[x0+n[0],y0+n[1]],[x0-n[0],y0-n[1]],[x1-n[0],y1-n[1]],[x1+n[0],y1+n[1]]]); o.append(Malla(np.stack([P[:,0],P[:,0]*0+.012,-P[:,1]],1),A_([[0,1,2],[0,2,3]]),A_([[0,1,0]]*4),None,None,(.02,.018,.018,0),'n',doble=True))
    for c in t:
        if c=='I': bar(x+h*.10,0,x+h*.10,h); bar(x,0,x+h*.2,0,w_*.5); bar(x,h,x+h*.2,h,w_*.5); x+=h*.27
        if c=='V': bar(x,h,x+h*.26,0); bar(x+h*.52,h,x+h*.26,0,w_*.5); x+=h*.58
        if c=='X': bar(x,h,x+h*.5,0); bar(x+h*.5,h,x,0,w_*.5); x+=h*.58
    return [m.mover(p=(-x/2,0,h/2)) for m in o]
def a7():
    s=Ar(7,'La Esfera','laton','metal',rp=10.9,K=(.30,.185,.075),clima=7); g=np.random.default_rng(51); Ko=(.80,.54,.23); Kh=(.10,.085,.085)
    s.pon(torno([(10.4,.0),(10.4,.30),(10.7,.42),(11.2,.42),(11.4,.20),(11.4,-1.5),(10,-4)],64,(*Ko,0),'o',liso=False),.4,.75)
    for k,t in enumerate(('XII','I','II','III','IV','V','VI','VII','VIII','IX','X','XI')): a=k/12*TAU; [s.pon(m,0,0,R=Y(-a),p=Y(-a)@A_([0,0,-8.15])) for m in num_romano(t,1.1)]
    for k in range(60): b=k%5==0; s.pon(raya(.13 if b else .05,.62 if b else .34,.012,-9.6,(.02,.018,.018,0),'n').mover(R=Y(k/60*TAU)),0)
    for R0,q in((9.95,.04),(9.15,.03),(6.9,.03),(3.2,.04),(1.0,.05)): s.pon(torno([(R0-q,.003),(R0-q,.012),(R0+q,.012),(R0+q,.003)][::-1],64,(.02,.018,.018,0),'n'),0)
    # manecillas (grupos moviles 2 y 3), engranajes parados alrededor
    def aguja(L,w_,y): P=A_([[-w_*.5,.9],[w_*.5,.9],[w_*.8,-L*.55],[w_*2.2,-L*.70],[0,-L],[-w_*2.2,-L*.70],[-w_*.8,-L*.55]]); V=np.stack([P[:,0],P[:,0]*0+y,P[:,1]],1); V2=np.concatenate([V,V-[0,.028,0]]); I=[[0,1,2],[0,2,6],[6,2,3],[6,3,4],[6,4,5]]; I+=[q for i in range(7) for q in([i,(i+1)%7+7,(i+1)%7],[i,i+7,(i+1)%7+7])]; return Malla(V2,A_(I),A_([[0,1,0]]*14),None,None,(.030,.045,.10,0),'n',doble=True)
    s.pon([aguja(8.8,.16,.052),torno([(.001,.11),(.30,.10),(.36,.03)],16,(*Ko,0),'o')],0,.6,g=2); s.pon(aguja(5.9,.24,.030),0,.6,g=3)
    s.mov=[(2,0,(0,0,0),(-.045,-.95)),(3,0,(0,0,0),(-.006,.42))]
    for k in range(8):
        a=k/8*TAU+.35; R=g.uniform(1.7,3.2); r=11.9+R*.55; p=pol(r,a,R*.62-.6); nD=int(R*8); Q=mira(a); m=engr(R,nD,Ko if k%2 else (.44,.30,.20),.22,'o',.62); s.pon([m,aro(R*.30,.07*R,0,TAU,18,5,(*Kh,0),'n','xy')]+[tubo([(0,0,0),(R*.8*math.cos(b),R*.8*math.sin(b),0)],[.12*R,.06*R],n=3,m=5,K=(*Ko,0),mat='o') for b in np.linspace(0,TAU,6)[:-1]],.15,.8,g=4+k); s.mov.append((4+k,1,tuple(p),((.16 if k%2 else -.16)*2.4/R,(1.8 if k%2 else -1.8)*2.4/R,-a-math.pi/2)))
    for k in range(6): a=k/6*TAU+.0; p=pol(10.95,a,.42); s.pon(cuenco((.42,.28,.12),.22,1.3),0,.8,p=p); s.pon(esfera((0,1.62,0),.20,7,10,(.3,.7,1,1),'l'),0,0,em=(1.0,1.8,3.2),emB=(1.2,3.4,5.5),p=p); s.luz(p*.97+[0,1.6,0],7,(.75,1.25,2.2),1.8)
    for k in range(12): a=k/12*TAU+.13; s.pon(tubo([pol(11.3,a,-1),pol(12.6,a,6),pol(9.5,a,12.5),pol(3,a,16)],[.13,.12,.10,.07],n=14,m=5,K=(*Ko,0),mat='o'),.1,.8)
    for y,r in((3.6,12.15),(8.6,11.75),(12.6,9.4)): s.pon(aro(r,.09,0,TAU,48,5,(*Ko,0),'o').mover(p=(0,y,0)),.1,.8)
    s.A=cara(sol=(-.40,.78,.48),lc=(1.7,1.5,1.4),cie=((.016,.022,.060),(.060,.065,.12),(.05,.036,.020)),nieb=((.022,.024,.048),.010,.06),r1=((.7,.35,-.75),(.55,.70,1.5)),r2=((-.8,.2,-.6),(1.3,.80,.30)),char=(.10,.09,.12),pul=.30,amb=1.2); s.B=cara(sol=(.4,.7,-.6),lc=(.85,1.8,2.9),cie=((.02,.06,.16),(.06,.20,.38),(.02,.06,.10)),nieb=((.012,.055,.11),.016,.06),r1=((.7,.35,-.75),(.45,1.3,2.4)),r2=((-.8,.2,-.6),(1.6,.95,.35)),char=(.05,.14,.24),pul=.34); s.charco=0.; return s
def lapida(sem,K=(.20,.205,.20)):
    g=np.random.default_rng(sem); w_,h=g.uniform(.55,.85),g.uniform(.8,1.5); t=sem%4
    if t==0: P=[(-w_/2,0),(w_/2,0),(w_/2,h*.7)]+[(w_/2*math.cos(a),h*.7+w_/2*math.sin(a)) for a in np.linspace(0,math.pi,7)[1:-1]]+[(-w_/2,h*.7)]
    elif t==1: P=[(-w_/2,0),(w_/2,0),(w_/2,h*.75),(0,h*1.05),(-w_/2,h*.75)]
    elif t==2: a=w_*.17; P=[(-a,0),(a,0),(a,h*.62),(w_*.5,h*.62),(w_*.5,h*.62+2*a),(a,h*.62+2*a),(a,h*1.1),(-a,h*1.1),(-a,h*.62+2*a),(-w_*.5,h*.62+2*a),(-w_*.5,h*.62),(-a,h*.62)]
    else: P=[(-w_*.42,0),(w_*.42,0),(w_*.30,h*1.25),(0,h*1.5),(-w_*.30,h*1.25)]
    return [extruir(P,.16 if t!=3 else .32,.02,(*(A_(K)*g.uniform(.7,1.2)),0),'p'),caja((w_*1.35,.14,.48),(0,.05,0),0,(*(A_(K)*.8),0),'p')]
def a8():
    s=Ar(8,'Patio de los Nombres','tierra','losa',K=(.120,.112,.098),clima=8); g=np.random.default_rng(61); Kp=(.21,.215,.205); Kh=(.035,.036,.040)
    s.pon(monte(s.rp-.25,48,-.03,1.9,64,5,78,(.100,.098,.085),1.6),1.)
    for f,(r,n) in enumerate(((10.1,19),(12.0,22),(14.2,24))):
        for k in range(n):
            a=(k+.5*(f%2))/n*TAU+g.uniform(-.05,.05)
            if abs((a-4.71+math.pi)%TAU-math.pi)<.36: continue
            s.pon(lapida(k*3+f*31),1.,p=pol(r+g.uniform(-.25,.25),a,-.02),R=mira(a+g.uniform(-.12,.12))@rot('z',g.normal(0,.055))@rot('x',g.normal(0,.05)))
    # campanario
    P=(0,0,-14.6); s.pon([caja((4.4,.5,4.4),(0,.1,0),.08,(*Kp,0),'p'),caja((3.4,6.2,3.4),(0,3.2,0),.08,(*Kp,0),'p'),caja((3.9,.35,3.9),(0,6.4,0),.06,(*Kp,0),'p'),caja((1.2,2.4,.2),(0,1.4,1.68),.04,(.012,.012,.014,0),'n')],1.,p=P); [s.pon(caja((.55,3.0,.55),(x,8.0,z),.05,(*Kp,0),'p'),1.,p=P) for x in(-1.4,1.4) for z in(-1.4,1.4)]; s.pon(caja((3.9,.35,3.9),(0,9.6,0),.06,(*Kp,0),'p'),1.,p=P); s.pon(torno([(.001,14.2),(.25,13.0),(2.75,9.8)],4,(.045,.05,.058,0),'p',liso=False).mover(R=Y(math.pi/4)),1.,p=P); s.pon(torno([(.0,1.05),(.16,1.03),(.42,.84),(.55,.3),(.86,-.14),(.78,-.16),(.0,.1)],16,(.42,.30,.16,0),'o'),.1,.8,g=2,p=(0,0,0)); s.mov=[(2,2,(0,8.1,-14.6),(.10,.55,0))]
    for k in range(44): # reja
        a=k/44*TAU
        if abs((a-4.71+math.pi)%TAU-math.pi)<.22: continue
        s.pon([tubo([(0,-.1,0),(0,2.3,0)],.030,n=2,m=4,K=(*Kh,0),mat='n',tapas=False),cono(.06,.24,4,(*Kh,0),'n',n=2).mover(p=(0,2.28,0))],0,.4,p=pol(16.2,a)); 
    for y in(.35,1.9): s.pon(aro(16.2,.030,0,TAU,60,4,(*Kh,0),'n').mover(p=(0,y,0)),0,.4)
    for k in range(9): a=k/9*TAU+.32; (s.pon(arbol(g.uniform(6,8.5),g.uniform(.22,.36),k+70,(.052,.046,.044),9,6,1.6),.9,p=pol(g.uniform(15,19),a),R=Y(g.uniform(0,6))) if abs((a-4.71+math.pi)%TAU-math.pi)>.3 else None)
    for k in range(12): a=k/12*TAU+.2; p=pol(9.75+g.uniform(-.2,.2),a,.0); [s.pon([tubo([(0,-.02,0),(0,h,0)],.035,n=2,m=5,K=(.62,.56,.42,0),mat='p')],0,p=p+[g.normal(0,.12),0,g.normal(0,.12)]) for h in g.uniform(.12,.34,3)]; s.luz(p+[0,.48,0],3.6,(1.7,.85,.30),1.5,fuego=.11,tit=.6)
    s.pon(pasto(420,9.6,16,9,(.085,.10,.070),(.10,.34),.022),0.)
    for k in range(14): a=g.uniform(0,TAU); r=g.uniform(9.3,11.8); q=pol(r,a,.05); d=pol(.5,g.uniform(0,TAU)); s.pon(hueso_(q,q+d*g.uniform(.5,1),.030,(.52,.48,.38)),.3)
    for k in range(5): a=g.uniform(0,TAU); s.pon(craneo((.52,.48,.38)),.2,p=pol(g.uniform(9.5,11),a,.10),R=mira(a+g.uniform(-1,1)),e=1.05)
    for k in range(12): a=k/12*TAU+.13; o=[pol(10.4,a,-.6),pol(11.2,a,2.6),pol(10.2,a,5.9),pol(7.0,a,8.2),pol(4.2,a,8.9)]; s.pon(tubo(o,[.36,.33,.27,.18,.03],n=18,m=7,K=(.55,.51,.42,0),mat='p',ovalo=.62),.5,g=1)
    s.A=cara(sol=(-.50,.66,.36),lc=(.95,1.20,1.35),cie=((.016,.026,.034),(.055,.075,.080),(.016,.018,.016)),nieb=((.036,.052,.054),.034,.22),r1=((.7,.35,-.75),(.50,.80,.90)),r2=((-.8,.2,-.6),(.80,.45,.20)),char=(.045,.06,.07)); s.B=cara(sol=(.4,.7,-.5),lc=(1.15,.70,1.9),cie=((.032,.016,.060),(.13,.070,.22),(.030,.018,.045)),nieb=((.050,.026,.088),.036,.20),r1=((.7,.35,-.75),(1.1,.6,2.1)),r2=((-.8,.2,-.6),(.35,.9,.8)),char=(.09,.05,.15),kl=1.); s.charco=.55; return s
def a9():
    s=Ar(9,'El Taller','metal','metal',rp=11.6,K=(.125,.112,.105),clima=9); g=np.random.default_rng(71); K=(.17,.135,.115); Kn=(.055,.050,.050); Ko=(.60,.38,.17)
    for k in range(3): # hornos
        a=k/3*TAU+math.pi/6*1.0+.52; R=mira(a); p=pol(13.6,a); s.pon([caja((5.2,6.5,2.6),(0,3.1,-.3),.15,(*(A_(K)*.9),0),'p'),caja((5.8,.5,3.0),(0,6.5,-.2),.08,(*Kn,0),'n'),caja((.5,3.4,.5),(-1.75,1.6,1.15),.08,(*Kn,0),'n'),caja((.5,3.4,.5),(1.75,1.6,1.15),.08,(*Kn,0),'n'),caja((4.1,.55,.6),(0,3.5,1.15),.08,(*Kn,0),'n')],.9,.25,p=p,R=R); th=np.linspace(0,math.pi,9); V=[(-1.35,.25,1.06),(1.35,.25,1.06)]+[(1.35*math.cos(t),1.75+1.2*math.sin(t),1.06) for t in th]; s.pon(Malla(A_(V),A_([[0,1,2]]+[[0,i,i+1] for i in range(2,10)]),A_([[0,0,1.]]*11),None,None,(1,.5,.15,1),'l',doble=True),.6,0,em=(5.2,.80,.05),emB=(8.5,1.7,.12),p=p,R=R); s.pon([caja((.13,2.6,.13),(x,1.5,1.18),.02,(*Kn,0),'n') for x in(-.9,-.45,0,.45,.9)],0,.3,p=p,R=R); s.luz(pol(11.6,a,1.7),12.5,(9.5,2.9,.55),1.7); s.pon(tubo([(0,6.5,-.4),(0,9.5,-.4),(.6,12,-1.2)],.55,n=8,m=9,K=(*K,0),mat='p',tapas=False),.6,.3,p=p,R=R)
    for k in range(3): # martinete / prensa: grupo movil
        a=k/3*TAU+math.pi/6+.52+TAU/6; R=mira(a); p=pol(13.0,a); s.pon([caja((.6,8,.7),(x,3.9,0),.08,(*K,0),'p') for x in(-1.5,1.5)]+[caja((3.8,.8,.9),(0,7.6,0),.08,(*K,0),'p'),caja((2.6,.9,1.8),(0,.35,0),.10,(*Kn,0),'n'),caja((1.6,.35,1.2),(0,.95,0),.06,(*Kn,0),'n')],.8,.35,p=p,R=R); s.pon([caja((2.2,1.6,1.4),(0,.8,0),.10,(*K,0),'p'),tubo([(0,1.5,0),(0,4.4,0)],.22,n=2,m=8,K=(.5,.48,.46,0),mat='n'),caja((1.5,.20,1.2),(0,-.06,0),.04,(.36,.30,.26,0),'n')],.7,.4,g=2+k,R=R); s.mov=getattr(s,'mov',[])+[(2+k,3,(p[0],1.35,p[2]),(1.9,.8 if k%2 else -.8,k*2.1))]
    # pasarelas
    for y,r in((4.3,12.2),): 
        s.pon([torno([(r-.55,y),(r+.65,y),(r+.65,y-.12),(r-.55,y-.12)][::-1],60,(*Kn,0),'n',liso=False),aro(r-.55,.035,0,TAU,60,4,(*Ko,0),'o').mover(p=(0,y+1.0,0)),aro(r-.55,.025,0,TAU,60,4,(*Ko,0),'o').mover(p=(0,y+.5,0))],.6,.4); [s.pon(tubo([pol(r-.55,b,y),pol(r-.55,b,y+1.0)],.03,n=2,m=4,K=(*Ko,0),mat='o',tapas=False),0,.5) for b in np.linspace(0,TAU,33)[:-1]]
    s.pon(torno([(16.2,-.015),(13.6,-.015),(11.35,-.015)],48,(*(A_(K)*.9),0),'n',liso=False),.6,.3)
    for k in range(9): a=k/9*TAU+.12; r=g.uniform(1.0,1.7); s.pon(engr(r,int(r*9),Ko if k%2 else (.34,.27,.22),.22,'o',.5),.2,.7,p=pol(15.1,a,g.uniform(2.,6.5)),R=mira(a))
    for k in range(12): a=k/12*TAU+.05; q=pol(15.6,a); s.pon(caja((1.0,11,.7),(0,5.4,0),.08,(*(A_(K)*.8),0),'p'),1.,.2,p=q,R=mira(a)); (s.pon(cadena(pol(9.5+g.uniform(-1.5,2),a+.2,11),pol(9.5+g.uniform(-1,1.8),a+.24,g.uniform(4.6,7)),0,14,.10),0,.5) if k%2 else None)
    s.pon(torno([(15.9,-.1),(15.9,5.5),(15.9,11)],48,(*(A_(K)*.95),0),'p',liso=False),1.,.1); s.pon(torno([(16,11),(12,13.2),(7.5,14.5),(3.2,15.2)],32,(*(A_(K)*.62),0),'p',liso=False),1.); s.pon(torno([(3.2,15.2),(.001,15.3)],16,(.6,.75,1,1),'l'),0,0,em=(.8,1.05,1.5),emB=(.6,.35,.15))
    for k in range(16): a=g.uniform(0,TAU); r=g.uniform(10.3,11.6); t=k%4; p=pol(r,a); s.pon(torno([(.001,.82),(.30,.82),(.31,.78),(.345,.42),(.31,.04),(.30,.0)],10,(*((.20,.10,.05) if t else (.10,.16,.19)),0),'p') if t<2 else (caja((.8,.55,.6),(0,.28,0),.05,(*K,0),'p') if t==2 else roca(.35,k,1,.3,(1,.7,1),(.04,.036,.036,0),'p')),.5,.2,p=p,R=Y(g.uniform(0,6)))
    s.A=cara(sol=(-.20,.93,.30),lc=(1.7,1.7,2.1),cie=((.045,.050,.062),(.12,.070,.040),(.08,.036,.018)),nieb=((.040,.022,.013),.016,.06),r1=((.7,.35,-.75),(1.8,.75,.25)),r2=((-.8,.2,-.6),(.55,.60,.95)),char=(.09,.06,.045)); s.B=cara(sol=(.4,.6,-.65),lc=(3.2,1.35,.42),cie=((.10,.040,.018),(.42,.16,.055),(.26,.09,.03)),nieb=((.11,.040,.014),.020,.06),r1=((.7,.35,-.75),(3.2,1.25,.32)),r2=((-.8,.2,-.6),(1.5,.6,.2)),char=(.26,.11,.05),kl=1.6); s.charco=.6; return s
def a10():
    s=Ar(10,'El Reverso','papel','tabla',rp=11.8,K=(.50,.425,.31),clima=10); g=np.random.default_rng(81); Kt=(.33,.185,.095); Kp=(.58,.50,.38)
    for k in range(9): # bordes del papel que se enrulan
        a=k/9*TAU+.2; w_=g.uniform(2.4,3.6); H=g.uniform(1.6,3.6); G=[]
        for t in np.linspace(0,1,10): th=t*g.uniform(3.4,3.5); R0=H*.42; x=11.4+R0*math.sin(th)*.9+t*.5; y=R0*(1-math.cos(th)); G.append([pol(x+.25*math.sin(u*5+k),a+w_*u/11.5,y*(.75+.25*math.cos(u*1.3))-.02) for u in np.linspace(-1,1,12)])
        s.pon(lamina(A_(G)[:,::-1],(*(A_(Kp)*g.uniform(.85,1.05)),0),'p'),.35)
    for k,(a,r,L,rr,C) in enumerate(((.55,14.6,9,.62,(.62,.40,.08)),(2.5,15.6,11,.70,(.10,.24,.36)),(4.35,15.0,7,.58,(.46,.07,.05)))): # lapices gigantes
        R=mira(a)@Y(1.25-.5*k)@rot('z',math.pi/2-.10); q=[torno([(rr,-L*.5),(rr,L*.32)][::-1],6,(*C,0),'p',liso=False),torno([(rr,L*.32),(.16,L*.45)][::-1],12,(.58,.40,.22,0),'p'),torno([(.16,L*.45),(.001,L*.5)][::-1],8,(.03,.03,.034,0),'n'),torno([(.001,-L*.5-.7),(rr*.9,-L*.5-.6),(rr*.95,-L*.5)][::-1],12,(.60,.24,.22,0),'p')]; s.pon(q,.35,.15,p=pol(r,a,rr*.9),R=R)
    for k in range(7): a=k/7*TAU+.7; h=g.uniform(2,4.4); C=((.55,.05,.05),(.05,.16,.42),(.55,.42,.06))[k%3]; s.pon([tubo([(0,-.3,0),(.18*h*.3,h,0)],[.02,.055],n=3,m=6,K=(.62,.62,.64,0),mat='n'),esfera((.18*h*.3,h+.22,0),.30,8,12,(*C,0),'n')],0,.75,p=pol(g.uniform(10.6,13),a),R=Y(g.uniform(0,6)))
    for k in range(4): a=k/4*TAU+1.3; r=g.uniform(11.4,13.5); o=[(0,0,0),(1.2,.35,.5),(2.6,.05,-.2),(3.4,.55,.6),(4.6,.04,.1)]; s.pon(tubo(o,.045,n=26,m=5,K=(.55,.06,.07,0),mat='t'),0,p=pol(r,a,.05),R=mira(a))
    V=[] 
    for k in range(60): a=g.uniform(0,TAU); r=g.uniform(9.7,14); s.pon(roca(g.uniform(.05,.20),k,0,.3,(1.6,.7,.8),(.42,.24,.23,0) if k%2 else (.09,.09,.10,0),'p'),0,p=pol(r,a,.05),R=Y(g.uniform(0,6)))
    for k in range(6): # virutas del sacapuntas
        a=k/6*TAU+.1; r=g.uniform(11.8,14.5); G=[]
        for t in np.linspace(0,1,20): b=t*TAU*1.15; G.append([((.25+u*.75+.15*math.sin(b*9)*u)*math.cos(b),.10+t*.9+u*.25,(.25+u*.75)*math.sin(b)) for u in np.linspace(0,1,4)])
        m=lamina(A_(G),(.62,.42,.24,0),'p'); m.K=m.K.copy(); m.K[3::4,:3]=A_(((.55,.30,.06),(.08,.2,.34),(.42,.05,.05))[k%3]); s.pon(m,.3,p=pol(r,a),R=Y(g.uniform(0,6)),e=1.3)
    s.pon(torno([(60,-1.2),(11.5,-.9)],40,(*Kt,0),'p',liso=False),1.)
    s.A=cara(sol=(.30,.86,.40),lc=(1.75,1.50,1.10),cie=((.80,.66,.46),(.62,.46,.28),(.22,.14,.08)),nieb=((.42,.31,.19),.014,.03),r1=((.7,.35,-.75),(1.2,.9,.55)),r2=((-.8,.2,-.6),(.8,.6,.4)),char=(.5,.4,.28),amb=.62); s.B=cara(sol=(.25,.70,-.65),lc=(1.9,.95,.42),cie=((.10,.052,.028),(.26,.13,.060),(.11,.052,.022)),nieb=((.075,.036,.016),.020,.03),r1=((.7,.35,-.75),(1.9,.95,.4)),r2=((-.8,.2,-.6),(.45,.35,.6)),char=(.2,.1,.05)); s.charco=0.; return s
def a11():
    s=Ar(11,'La Hoja en Blanco','papel','papel',rp=11.8,K=(.80,.79,.77),clima=11); g=np.random.default_rng(91); Kl=(.055,.055,.065)
    li=lambda P,r=.016,n=2:s.pon(tubo(P,r,n=n,m=3,K=(*Kl,0),mat='n',tapas=False),0)
    for R0 in(4.,8.5): li([pol(R0,a,.008) for a in np.linspace(0,TAU,60)],.010,60)
    [li([pol(.4,a,.006),pol(26,a,.006)],.006) for a in np.linspace(0,TAU,9)[:-1]]
    # la arena a medio dibujar: columnas y gradas en lineas
    for k in range(14):
        a=k/14*TAU+.1; p=pol(13.2,a); f=g.uniform(.25,1.1); h=5.2*min(1,f); [li([p+pol(.34,b),p+pol(.30,b)+[0,h*g.uniform(.8,1),0]],.014) for b in np.linspace(0,TAU,5)[:-1]]; li([p+pol(.40,b,.05) for b in np.linspace(0,TAU,10)],.013,10); 
        if f>=1: li([p+pol(.42,b,h) for b in np.linspace(0,TAU,10)],.013,10); li([p+[0,h,0],pol(13.2,a+TAU/14,5.2)],.014)
    for j in range(4): r=10.2+j*.8; y=.45*(j+1); a0_,a1_=g.uniform(0,2),g.uniform(3.6,6.2); li([pol(r,a,y) for a in np.linspace(a0_,a1_,50)],.013,50); li([pol(r,a,y-.45) for a in np.linspace(a0_+.4,a1_-.5,50)],.011,50); [li([pol(r,a,y-.45),pol(r,a,y)],.010) for a in np.linspace(a0_+.5,a1_-.6,9)]
    for k in range(5): a=k/5*TAU+.9; c=pol(17,a,g.uniform(2,6)); q=g.uniform(1,2.4); li([c+A_([q*math.cos(b),q*math.sin(b),0]) for b in np.linspace(0,TAU*g.uniform(.6,1),24)],.014,24)
    s.pon(torno([(70,-.03),(11.6,-.02)],40,(.80,.79,.77,0),'p',liso=False),.5)
    s.A=cara(sol=(-.35,.82,.45),lc=(1.15,1.12,1.10),cie=((1.05,1.04,1.06),(1.1,1.09,1.08),(.75,.74,.72)),nieb=((.93,.92,.92),.020,.0),r1=((.7,.35,-.75),(.9,.95,1.1)),r2=((-.8,.2,-.6),(1.0,.9,.8)),char=(.8,.8,.8),amb=.50); s.B=cara(sol=(-.35,.82,.45),lc=(.55,.55,.62),cie=((.42,.42,.45),(.50,.50,.52),(.25,.25,.27)),nieb=((.30,.30,.32),.030,.0),r1=((.7,.35,-.75),(.8,.8,1.)),r2=((-.8,.2,-.6),(.7,.7,.8)),char=(.4,.4,.42),amb=.6); s.charco=0.; return s
import fast_simplification as fs; from scipy.spatial import cKDTree
import meshoptimizer as mo
def aliviana(m,razon,err=0):
    V=m.V.astype(np.float32); Pu,iu=np.unique(V.round(4),axis=0,return_inverse=True); f=iu.ravel()[m.I]; f=f[(f[:,0]!=f[:,1])&(f[:,1]!=f[:,2])&(f[:,0]!=f[:,2])]
    if err<=0: q,g=fs.simplify(Pu.astype(np.float32),f.astype(np.int32),target_reduction=float(1-razon),agg=5); q=A_(q); g=A_(g)
    else: # con error medido: nunca se aparta mas de err metros de la forma original
        f=f.astype(np.uint32).ravel(); o=np.zeros(len(f),np.uint32); Pc=np.ascontiguousarray(Pu,np.float32); k=mo.simplify(o,f,Pc,target_index_count=int(len(f)*razon)//3*3,target_error=err,options=mo.SIMPLIFY_ERROR_ABSOLUTE); g=o[:k].reshape(-1,3).astype(np.int64); q=Pu
    if len(g)<4: return m
    fn=np.cross(q[g[:,1]]-q[g[:,0]],q[g[:,2]]-q[g[:,0]]); T=q[g].reshape(-1,3); fnn=np.repeat(fn/np.maximum(np.linalg.norm(fn,axis=1,keepdims=True),1e-12),3,0); c=T*.92+np.repeat(q[g].mean(1),3,0)*.08; d,i=cKDTree(V).query(c,k=4); o=m.N[i]; k=(o*fnn[:,None]).sum(2).argmax(1); n=o[np.arange(len(o)),k]; n=np.where((n*fnn).sum(1,keepdims=True)<.15,fnn,n); K=m.K[i[:,0]]
    a=np.concatenate([T.round(4),n.round(2),K.round(3)],1); u,j,iv=np.unique(a,axis=0,return_index=True,return_inverse=True); r=Malla(T[j],iv.reshape(-1,3),n[j],None,None,K[j],m.mat,doble=m.doble); return r
_GR={}
def _grueso(m):
    """radio de la parte mas fina de la pieza: un poste o una cadena no se pueden aplastar"""
    if id(m) in _GR: return _GR[id(m)][1]
    from scipy.sparse import coo_matrix; from scipy.sparse.csgraph import connected_components as cc
    _,w=np.unique(np.round(m.V*4000).astype(np.int64),axis=0,return_inverse=True); t=w.ravel()[m.I]; k=int(t.max())+1; nc,co=cc(coo_matrix((np.ones(len(t)*2),(np.r_[t[:,0],t[:,1]],np.r_[t[:,1],t[:,2]])),(k,k)),False); ct=co[t[:,0]]; g=9.
    for c in np.unique(ct):
        T=m.V[m.I[ct==c]]; x=T-T.mean((0,1)); cr=np.cross(x[:,1]-x[:,0],x[:,2]-x[:,0]); ar=np.linalg.norm(cr,axis=1).sum()/2; g=min(g,max(2*abs((x[:,0]*cr).sum()/6)/max(ar,1e-9),.004))
    _GR[id(m)]=(m,g); return g
def ajusta(s,tope=17500):
    T=[len(q[0].I) for q in s.g]; pes=[i for i,q in enumerate(s.g) if T[i]>40 and q[4] is None and not q[0].doble]; g0=list(s.g)
    if sum(T)<=tope or not pes: return s
    for mul in (1.,1.3,1.7,2.2,2.9,3.7,4.6): # de a poco, hasta entrar
        for i in pes:
            q=g0[i]; V=q[0].V; r=np.hypot(V[:,0],V[:,2]).min() if q[3]<2 else 8.; h=max(V[:,1].min(),0); d=max(math.hypot(max(r-7.5,0),max(h-2,0)),1.5); e=mul*min(.0022*d+.0012,.05); e=min(e,.006) if r<7.5 else e; e=min(e,.30*_grueso(q[0])); s.g[i]=(aliviana(q[0],max(.06,24/T[i]),e),)+q[1:]
        if sum(len(q[0].I) for q in s.g)<=tope: break
    return s
ARENAS=[a0,a1,a2,a3,a4,a5,a6,a7,a8,a9,a10,a11]
if __name__=='__main__':
    for f in ARENAS: s=ajusta(f()); print(s.n,s.nom,'piezas',len(s.g),'tri',sum(len(q[0].I) for q in s.g),'rota',sum(len(q[0].I) for q in s.g if q[3]==1),'luces',len(s.L))
