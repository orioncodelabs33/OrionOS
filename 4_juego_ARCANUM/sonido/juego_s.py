"""Musica en lazo del juego (5 temas) y sonidos de menu. Todo sintetizado; cada tema da la vuelta sin corte."""
from sfx import *; import soundfile as sf, os, sys, time
D='/orion/juego/sonido/salida/juego/'; os.makedirs(D,exist_ok=True)
class Lazo:
    """cinta circular: lo que se pasa del final vuelve al principio"""
    def __init__(s,d): s.n=int(round(d*SR)); s.b={}
    def __call__(s,c,x,t,g=1.):
        if c not in s.b: s.b[c]=np.zeros((s.n,2))
        x=st(x); i=int(round(t*SR))%s.n; k=0
        while k<len(x): m=min(len(x)-k,s.n-i); s.b[c][i:i+m]+=x[k:k+m]*g; k+=m; i=0
    def sala(s,c,mez,d,bri,sem): x=s.b.get(c); y=espacio(np.concatenate([x,x,x]),mez,d,bri,sem); return y[2*s.n:3*s.n]
A=acorde; _c={}; _n=lambda d:int(d*SR)
def corta(f,seed,d=.10,r=.09,br=3400,voc=5,fz=1.):
    k=(f,seed%3,d,br)
    if k not in _c: _c[k]=cuerdas([hz(f),hz(f)*2] if mi(f)<45 else [hz(f)],d,a=.008,r=r,brillo=br,voces=voc,seed=seed%3+11,vib=.0)
    return _c[k]*fz
def tam(f,d=1.4,fza=1.,p=0.,parche=.5,sem=0):
    k=('t',f,d,round(fza,2),p,parche,sem%2)
    if k not in _c: _c[k]=tambor(f,d,fza,p,parche)
    return _c[k]
def caja(fza=.5,sem=0):  # palillo/parche agudo
    k=('c',round(fza,2),sem%3)
    if k not in _c: n=_n(.18); t=np.arange(n)/SR; z=noise(n,2); _c[k]=(bp(z,1900,.8)*np.exp(-t/.030)[:,None]+bp(z,5200,.7)*.7*np.exp(-t/.018)[:,None]+st(np.sin(2*np.pi*210*t)*np.exp(-t/.04))*.6)*fza*np.clip(t/.001,0,1)[:,None]
    return _c[k]
def saca(L,n,lufs,mz):
    X=sum(L.sala(c,*mz[c][1:])*mz[c][0] for c in L.b); X=hp(np.concatenate([X,X,X]),32)[L.n:2*L.n]; X=np.tanh(X*.9)/.9
    Y=master(np.concatenate([X,X,X]),lufs,.86)[L.n:2*L.n]; sf.write(D+n+'.wav',Y,SR,subtype='PCM_16'); salto=abs(Y[0]-Y[-1]).max(); print('%s %.1f s  pico %.2f  rms %.1f  salto en la vuelta %.4f (tipico %.4f)'%(n,L.n/SR,abs(Y).max(),20*np.log10(np.sqrt((Y**2).mean())),salto,np.abs(np.diff(Y[:SR],axis=0)).mean()*3)); sys.stdout.flush()
# ------------------------------------------------------------ menu: la hoja de noche
def menu():
    b=60/72; B=4*b; L=Lazo(16*B); AC=['D3 A3 F4 E4','Bb2 F3 D4 A4','F2 C3 A3 G4','C3 G3 E4 D4','D3 A3 F4 E4','G2 D3 Bb3 A4','A2 E3 D4 G4','A2 E3 C#4 G4','D3 A3 F4 A4','Bb2 F3 D4 F4','Eb2 Bb2 G3 D4','F2 C3 A3 C5','G2 D3 Bb3 F4','D3 A3 D4 F4','A2 E3 C#4 E4','D3 A3 D4 E4']
    for k,a in enumerate(AC):
        t=k*B; L('cu',cuerdas(A(a),B-.15,a=.9,r=1.3,brillo=1500+900*(k>7),voces=4,seed=k,vib=.003),t,.20+.05*(k>7)); L('cu',st(np.sin(2*np.pi*hz(a.split()[0])*.5*np.arange(int((B+.6)*SR))/SR)*forma(int((B+.6)*SR),.6,.8)),t,.05)
        n=a.split(); P=[n[0],n[1],n[2],n[3],n[2],n[1],n[3],n[2]] if k%2 else [n[0],n[2],n[1],n[3],n[2],n[3],n[1],n[2]]
        for q in range(8): x=P[q]; x=x[:-1]+str(int(x[-1])+(1 if q%2 else 0)); L('ar',arpa(hz(x),2.4,.42,.55*math.sin(k+q*.9),.28,k*8+q),t+q*b/2,(.30 if q else .40)*(.7+.3*(k%4!=3)))
        if k>7: L('co',coro(A(' '.join(n[1:])),B-.3,'u',a=1.1,r=1.4,voces=4,seed=k,hasta='o' if k in(10,11,14) else None),t,.19)
    TE=[(0,0,'D5',2),(0,2,'A5',2),(1,0,'F5',1.5),(1,1.5,'E5',.5),(1,2,'C5',2),(2,0,'D5',3.5),(4,0,'D5',1),(4,1,'E5',1),(4,2,'F5',2),(5,0,'A5',1.5),(5,1.5,'G5',.5),(5,2,'D5',2),(6,0,'E5',3.5),(8,0,'D5',2),(8,2,'A5',2),(9,0,'Bb5',1.5),(9,1.5,'A5',.5),(9,2,'F5',2),(10,0,'G5',2),(10,2,'Eb5',2),(11,0,'F5',2),(11,2,'C6',2),(12,0,'Bb5',1),(12,1,'A5',1),(12,2,'G5',2),(13,0,'F5',2),(13,2,'D5',2),(14,0,'E5',2),(14,2,'C#5',2),(15,0,'D5',4)]
    for c,p,n,d in TE: L('ca',campana(hz(n),2.8,.25*math.sin(c*1.7+p),.15,'e'),c*B+p*b,.21 if c<8 else .15)
    L('so',solista([(c*B+p*b-8*B,n[:-1]+str(int(n[-1])-1),d*b*.96) for c,p,n,d in TE if c>=8],2100,5,.006,-.15),8*B,.20)
    for c in(0,4,8,12): L('pe',tam(48,2.6,.8,0,.25),c*B,.34)
    for c,q in((3,9),(7,11),(13,12)): L('fx',pluma(1.5,6,.5,q),c*B+b,.16)
    L('fx',viento_(16*B-1,160,420,5,.25)*forma(int((16*B-1)*SR),4,4)[:,None],0,.35)
    saca(L,'menu',-20,{'cu':(1.,.38,3.4,4800,1),'ar':(.8,.34,3.0,5600,2),'co':(1.5,.5,4.,5000,3),'ca':(.9,.5,3.8,6000,4),'so':(1.1,.4,3.2,4200,5),'pe':(.8,.35,3.,3600,6),'fx':(.6,.4,3.,5000,7)})
# ------------------------------------------------------------ cuento: vals de los que hablan
def cuento():
    b=60/88; B=3*b; L=Lazo(20*B); AC=['D3 F3 A3','D3 F3 A3','G2 Bb3 D4','G2 Bb3 D4','A2 C#4 E4','A2 G3 C#4','D3 F3 A3','D3 A3 C4','Bb2 D4 F4','Bb2 D4 F4','F2 A3 C4','F2 A3 C4','G2 Bb3 D4','G2 Bb3 Eb4','A2 C#4 E4','A2 G3 C#4','Bb2 F3 D4','G2 Bb3 E4','A2 G3 C#4','D3 F3 A3']
    ME=[(0,0,'A4',2),(0,2,'D5',1),(1,0,'F5',2),(1,2,'E5',1),(2,0,'D5',2),(2,2,'Bb4',1),(3,0,'G4',3),(4,0,'E5',2),(4,2,'F5',1),(5,0,'E5',1),(5,1,'C#5',1),(5,2,'A4',1),(6,0,'D5',3),(8,0,'F5',2),(8,2,'D5',1),(9,0,'Bb5',2),(9,2,'A5',1),(10,0,'C5',2),(10,2,'F5',1),(11,0,'A5',3),(12,0,'G5',2),(12,2,'D5',1),(13,0,'Eb5',2),(13,2,'G5',1),(14,0,'E5',1.5),(14,1.5,'F5',.5),(14,2,'E5',1),(15,0,'C#5',3),(16,0,'D5',2),(16,2,'F5',1),(17,0,'E5',2),(17,2,'D5',1),(18,0,'C#5',1),(18,1,'E5',1),(18,2,'A4',1),(19,0,'D5',2.6)]
    for k,a in enumerate(AC):
        t=k*B; n=a.split(); L('pi',piano(hz(n[0]),2.8,.38,-.15),t,.36); [L('pi',piano(hz(x),1.5,.26,.12*(-1)**q),t+q*b,.20) for q in(1,2) for x in n[1:]]; L('cu',cuerdas(A(a),B-.1,a=.6,r=.9,brillo=1400,voces=4,seed=k+40,vib=.003),t,.11)
        if k%2==1: [L('ar',arpa(hz(x[:-1]+str(int(x[-1])+1)),1.8,.35,.4,.3,k+q),t+(q+3)*b/2,.13) for q,x in enumerate(n)]
    L('so',solista([(c*B+p*b,n[:-1]+str(int(n[-1])-1),d*b*.95) for c,p,n,d in ME if c<8],2300,6,.006,-.1),0,.22)
    for c,p,n,d in ME:
        if c>=8: L('ca',campana(hz(n),2.4,.3*math.sin(c+p),.2,'e'),c*B+p*b,.15); L('pi',piano(hz(n),2.4,.35,.2),c*B+p*b,.20)
    for c,q in((7,31),(15,33)): L('fx',pluma(1.1,6.5,.45,q),c*B+.2,.14)
    saca(L,'cuento',-21.5,{'pi':(1.,.3,2.6,4800,1),'cu':(1.,.38,3.2,4600,2),'ar':(.8,.36,2.8,5200,3),'so':(1.,.36,3.,4200,4),'ca':(.8,.45,3.4,6000,5),'fx':(.6,.4,2.6,5000,6)})
# ------------------------------------------------------------ pelea 1: la arena
def ost(L,pat,n,t,b,g,br=3400,ac=(0,)):
    for q,x in enumerate(pat):
        if x: L('st',corta(x,q+n,br=br),t+q*b/4+.003*math.sin(q*3.1),g*(1.25 if q%4==0 else .85)*(1.15 if q in ac else 1))
def pelea1():
    b=60/138; B=4*b; L=Lazo(24*B); R=['D2','D2','Bb1','C2','D2','D2','G1','A1']; ARM=['D3 A3 D4 F4','D3 A3 D4 F4','Bb2 F3 D4 F4','C3 G3 E4 G4','D3 A3 D4 F4','D3 A3 F4 A4','G2 D3 Bb3 G4','A2 E3 C#4 A4']
    for k in range(24):
        t=k*B; r=R[k%8]; a=ARM[k%8].split(); o=lambda n,q:n[:-1]+str(int(n[-1])+q); f=o(r,1); g5=a[1]; oc=o(r,2); ter=a[3] if k%2 else a[2]
        ost(L,[f,f,oc,f,g5,f,oc,f,f,f,ter,f,g5,oc,f,g5] if k%4!=3 else [f,oc,g5,oc,f,oc,g5,oc,ter,oc,g5,oc,ter,g5,oc,f],k,t,b,.40+.08*(k>7),3000+500*(k>7))
        L('ba',cuerdas([hz(o(r,1)),hz(r)*2],B*.92,a=.03,r=.25,brillo=900,voces=4,seed=k,vib=.0),t,.24)
        for q,(f_,g) in enumerate(((46,1.),(0,0),(0,0),(62,.55),(0,0),(0,0),(46,.8),(0,0),(0,0),(0,0),(52,.9),(0,0),(62,.6),(0,0),(46,.7),(70,.5)) if k%4!=3 else ((46,1.),(0,0),(62,.6),(0,0),(46,.8),(0,0),(62,.6),(70,.5),(46,.9),(62,.6),(70,.6),(62,.6),(46,.9),(62,.8),(56,.9),(50,1.))):
            if g and k>1: L('pe',tam(f_,1.2 if f_<56 else .7,1.,(-.35 if f_>60 else .1),.6,q),t+q*b/4,.62*g)
        if k>3: [L('ca_',caja(.5 if q%8==4 else .22,q),t+q*b/4,.42) for q in range(16) if q%8==4 or (k%2 and q%2 and q>8)]
        if k>7: L('me',metales(A(' '.join(a[:3])),b*(1.4 if k%2 else 3.2),a=.03,r=.35,fuerza=.95,seed=k,voces=2),t,.30)
        if k>15: L('co',coro(A(' '.join(a[1:])),B*.8,'o',a=.10,r=.6,voces=4,seed=k+9,hasta='a'),t,.34)
    ME=[(8,0,'D4',1.5),(8,1.5,'A4',1.5),(8,3,'F4',1),(9,0,'E4',1),(9,1,'C4',1),(9,2,'D4',2),(10,0,'F4',1.5),(10,1.5,'D4',1.5),(10,3,'F4',1),(11,0,'G4',2),(11,2,'E4',2),(12,0,'D4',1.5),(12,1.5,'A4',1.5),(12,3,'C5',1),(13,0,'Bb4',1),(13,1,'A4',3),(14,0,'G4',2),(14,2,'Bb4',2),(15,0,'A4',4)]
    L('me2',solista([(c*B+p*b-8*B,n,d*b*.93) for c,p,n,d in ME],3600,7,.004,.15),8*B,.30); L('me2',solista([(c*B+p*b-8*B,n[:-1]+str(int(n[-1])+1),d*b*.93) for c,p,n,d in ME],5200,8,.005,-.15),16*B,.30); 
    for c,p,n,d in ME: L('me',metales([hz(n)],d*b*.85,a=.03,r=.2,fuerza=.9,seed=c,voces=2),(c+8)*B+p*b,.26)
    for c in(0,8,16): L('pe',tam(38,2.6,1.2,0,.6),c*B,.9); L('fx',yunque(.42,2.4)*.6,c*B,.18)
    L('fx',al_reves(papel(1.2,.7,5)),8*B-1.2,.4); L('fx',al_reves(papel(1.2,.7,6)),16*B-1.2,.4); L('fx',al_reves(papel(1.2,.7,7)),24*B-1.2,.3)
    saca(L,'pelea1',-17.5,{'st':(1.,.20,1.8,5400,1),'ba':(1.,.15,1.6,3000,2),'pe':(.85,.24,2.2,4200,3),'ca_':(.8,.22,1.6,6000,4),'me':(.95,.30,2.4,5200,5),'me2':(1.,.30,2.4,5200,6),'co':(1.3,.40,3.,5000,7),'fx':(.7,.35,2.6,6000,8)})
# ------------------------------------------------------------ pelea 2: el filo (siete octavos)
def pelea2():
    e=60/168/2*1.04; B=7*e*2/2*1; b8=60/336*2*.62; e=.186; B=7*e; L=Lazo(32*B); R=['G2','G2','Eb2','F2','G2','Bb2','C3','D3']; ARM=['G3 Bb3 D4','G3 Bb3 D4','G3 Bb3 Eb4','A3 C4 F4','G3 Bb3 D4','Bb3 D4 F4','G3 C4 Eb4','F#3 A3 D4']; GR=(0,2,4)
    for k in range(32):
        t=k*B; r=R[k//2%8] if k<16 else R[k%8]; a=(ARM[k//2%8] if k<16 else ARM[k%8]).split(); o=lambda n,q:n[:-1]+str(int(n[-1])+q)
        P=[r,o(r,1),a[0],o(r,1),r,a[0],a[1]] if k%2==0 else [r,a[0],o(r,1),a[1],r,a[2],a[1]]
        for q in range(7): L('st',corta(P[q],q+k,.085,.07,3600+400*(k>15)),t+q*e,.46*(1.3 if q in GR else .8))
        if k>7: [L('pz',arpa(hz(o(a[(q*2+k)%3],1)),.9,.7,.5*math.sin(q+k),.2,k+q),t+q*e,.20) for q in range(7)]
        for q,f_,g in((0,46,1.),(2,64,.5),(4,52,.85),(5,72,.4),(6,64,.5)): L('pe',tam(f_,1.1 if f_<56 else .6,1.,.3*(-1)**q*(f_>60),.65,q),t+q*e,.60*g*(1 if k>3 or q in(0,4) else 0))
        if k>3: [L('ca_',caja(g,q),t+q*e,.42) for q,g in((2,.3),(4,.55),(6,.3))]
        if k%4==0 and k>7: L('fx',yunque(1.6,1.2,.3)*.4,t,.16)
        if k>15: L('me',metales(A(' '.join([o(r,1)]+a[:2])),e*(1.6 if k%2 else 3.4),a=.02,r=.22,fuerza=1.,seed=k,voces=2),t,.30); L('ba',cuerdas([hz(r)],B*.9,a=.02,r=.2,brillo=1000,voces=4,seed=k,vib=0.),t,.26)
        if k>23: L('co',coro(A(' '.join(a)),B*.75,'a',a=.06,r=.4,voces=4,seed=k+5),t,.32)
    ME=[(16,0,'D5',4),(16,4,'G5',3),(17,0,'F5',4),(17,4,'D5',3),(18,0,'Eb5',4),(18,4,'Bb4',3),(19,0,'C5',7),(20,0,'D5',4),(20,4,'Bb5',3),(21,0,'A5',4),(21,4,'F5',3),(22,0,'G5',4),(22,4,'Eb5',3),(23,0,'F#5',7)]
    L('me2',solista([((c-16)*B+p*e,n[:-1]+str(int(n[-1])-1),d*e*.94) for c,p,n,d in ME],4200,9,.004,.1),16*B,.28); L('me2',solista([((c-16)*B+p*e,n,d*e*.94) for c,p,n,d in ME],6000,10,.005,-.1),24*B,.26)
    for c in(0,8,16,24): L('pe',tam(38,2.4,1.2,0,.6),c*B,.85)
    for c in(8,16,24,32): L('fx',al_reves(nube(.9,400,4200,.9,c,[0,.2,1.])[::-1]),c*B-.9,.35)
    saca(L,'pelea2',-17.5,{'st':(1.,.18,1.6,5600,1),'pz':(.9,.28,2.,6000,2),'pe':(.85,.22,2.,4400,3),'ca_':(.8,.2,1.5,6200,4),'me':(.95,.28,2.2,5400,5),'ba':(1.,.15,1.6,3000,6),'me2':(1.,.30,2.4,5400,7),'co':(1.25,.38,2.8,5200,8),'fx':(.7,.35,2.4,6000,9)})
# ------------------------------------------------------------ pelea 3: la hoja se rompe (frigio, pesada)
def pelea3():
    b=60/112; B=4*b; L=Lazo(20*B); R=['C2','C2','Db2','C2','Ab1','Bb1','Db2','C2']; ARM=['C3 G3 C4 Eb4','C3 G3 C4 Eb4','Db3 Ab3 Db4 F4','C3 G3 C4 Eb4','Ab2 Eb3 C4 Eb4','Bb2 F3 Db4 F4','Db3 Ab3 Db4 F4','C3 G3 C4 E4']
    for k in range(20):
        t=k*B; r=R[k%8]; a=ARM[k%8].split(); o=lambda n,q:n[:-1]+str(int(n[-1])+q); f=o(r,1)
        P=[f,None,f,f,None,f,f,None,f,None,f,f,a[1],None,f,None]
        ost(L,P,k,t,b,.52,2600+600*(k>7),(0,6,12)); L('ba',cuerdas([hz(f),hz(f)/2*1.0],B*.95,a=.02,r=.3,brillo=700,voces=4,seed=k,vib=0.),t,.30)
        for q,f_,g in((0,40,1.),(3,58,.5),(6,40,.75),(8,48,.9),(11,58,.5),(12,40,.6),(14,66,.55),(15,58,.5)): L('pe',tam(f_,1.8 if f_<50 else .8,1.2,.3*(-1)**q*(f_>50),.7,q),t+q*b/4,.66*g)
        [L('ca_',caja(.6,q),t+q*b/4,.46) for q in(4,12)]
        if k>3: L('me',metales(A(' '.join([o(r,1)]+a[:2])),b*3.,a=.03,r=.5,fuerza=1.08,seed=k,voces=2),t,.32)
        if k>7: L('co',coro(A(' '.join(a[1:])),b*(1.3),'o',a=.04,r=.35,voces=5,seed=k+3),t,.40); L('co',coro(A(' '.join(a[1:])),b*(1.3),'a',a=.04,r=.45,voces=5,seed=k+4),t+2*b,.40)
        if k%2==0: L('fx',campana(hz(o(r,1)),4.5,0,.8),t,.22)
    ME=[(8,0,'C5',3),(8,3,'Db5',1),(9,0,'C5',2),(9,2,'G4',2),(10,0,'Ab4',3),(10,3,'Bb4',1),(11,0,'G4',4),(12,0,'Eb5',3),(12,3,'F5',1),(13,0,'Db5',2),(13,2,'F5',2),(14,0,'Db5',2),(14,2,'Bb4',2),(15,0,'C5',4),(16,0,'G5',3),(16,3,'Ab5',1),(17,0,'G5',2),(17,2,'Eb5',2),(18,0,'F5',2),(18,2,'Db5',2),(19,0,'C5',4)]
    L('me2',solista([((c-8)*B+p*b,n[:-1]+str(int(n[-1])-1),d*b*.95) for c,p,n,d in ME],3800,12,.005,.12),8*B,.32); [L('me',metales([hz(n[:-1]+str(int(n[-1])-1))],d*b*.8,a=.03,r=.25,fuerza=1.,seed=c,voces=2),c*B+p*b,.24) for c,p,n,d in ME if c>11]
    for c in(0,8,16): L('pe',sub(2.4,90,26,1.),c*B,.8); L('fx',rasgar(.5,.6,c+3),c*B,.35); L('fx',trueno(2.4,.8,c+5),c*B,.35)
    saca(L,'pelea3',-17.5,{'st':(1.,.2,1.8,5000,1),'ba':(1.,.15,1.6,3000,2),'pe':(.85,.26,2.4,4200,3),'ca_':(.8,.24,1.8,5800,4),'me':(.95,.32,2.6,5000,5),'me2':(1.,.32,2.6,5000,6),'co':(1.35,.42,3.2,5000,7),'fx':(.7,.40,3.2,5600,8)})
# ------------------------------------------------------------ menu y avisos
def junta(*l):
    o=np.zeros((max(int(t*SR)+len(x) for x,t,_ in l),2)); [o.__setitem__(slice(int(t*SR),int(t*SR)+len(x)),o[int(t*SR):int(t*SR)+len(x)]+st(x)*g) for x,t,g in l]; return o
def pule(x,d,rms,pico=.86):
    x=x[:int(d*SR)].copy(); n=min(len(x)//3,int(.09*SR)); x[-n:]*=np.linspace(1,0,n)[:,None]**1.4; x=hp(x,60); e=np.sqrt((x**2).mean(1)); r=np.sqrt((e[e>.1*e.max()]**2).mean()); return np.tanh(x*(rms/max(r,1e-6))/pico)*pico
def sueltos():
    F={'ui-mover':(lambda:junta((hp(papel(.10,.5,3),1200),0,.5),(arpa(hz('A4'),.35,.35,0,.3,3),.004,.7)),.22,.10),
     'ui-ok':(lambda:espacio(junta((arpa(hz('D5'),.9,.5,-.1,.28,4),0,.8),(arpa(hz('A5'),.9,.5,.15,.28,5),.07,.8),(campana(hz('D6'),1.1,0,.2,'e'),.07,.35),(tambor(70,.3,.5,0,.4),0,.35)),.25,1.2,6000,2),.75,.13),
     'ui-atras':(lambda:espacio(junta((arpa(hz('A4'),.6,.4,.1,.3,6),0,.8),(arpa(hz('D4'),.7,.35,-.1,.3,7),.07,.8),(papel(.18,.5,8),0,.35)),.2,1.,5200,3),.55,.12),
     'aire':(lambda:whoosh(.30,.45,320,1900,420,1.0,-.3,.3,.7,.4),.30,.11),
     'aviso':(lambda:espacio(junta((campana(hz('Eb5'),.8,0,.6,'e'),0,.8),(campana(hz('D5'),.8,0,.6,'e'),.12,.8),(cuerdas([hz('D3'),hz('Eb3')],.35,a=.02,r=.2,brillo=3000,trem=14,seed=4),0,.8)),.25,1.4,5200,4),.8,.13),
     'sello':(lambda:espacio(junta((riser(.5,160,2600),0,.35),(nube(.5,500,5200,1.,7,[0,.4,1.]),0,.5),(tambor(42,2.,1.3),.46,1.),(sub(1.8,110,26,1.),.46,.9),(coro(acorde('D3 A3 D4 F4'),.9,'a',a=.03,r=.8,voces=5,seed=9),.46,.9),(metales(acorde('D2 A2 D3'),.8,a=.02,r=.7,fuerza=1.1,seed=9),.46,.6),(rasgar(.3,.7,9),.44,.5)),.32,2.6,5200,5),2.3,.18),
     'carga0':(lambda:junta((nube(.30,500,2200,1.,11,[0,.5,1.,.2]),0,.7),(arpa(hz('D5'),.5,.6,0,.2,9),.10,.35)),.36,.10),
     'carga1':(lambda:junta((nube(.42,360,2600,1.,12,[0,.4,1.,.2]),0,.8),(cristal_magico(hz('A5'),.7,.1),.12,.30),(sub(.5,60,80,.5),0,.4)),.50,.12),
     'carga2':(lambda:junta((nube(.62,240,3200,1.,13,[0,.3,1.,.3]),0,.9),(riser(.55,110,1400),0,.30),(coro([hz('D4'),hz('A4')],.35,'u',a=.25,r=.2,voces=4,seed=11,hasta='a'),.05,.6),(sub(.7,48,90,.7),0,.6)),.72,.14),
     'forma':(lambda:espacio(junta((al_reves(papel(.5,.8,14)),0,.5),(tambor(40,2.2,1.4),.42,1.),(rasgar(.5,.9,15),.42,.7),(metales(acorde('D2 A2 D3 A3'),1.1,a=.03,r=.9,fuerza=1.15,seed=12),.44,.8),(coro(acorde('D3 A3 D4'),1.1,'o',a=.05,r=1.,voces=5,seed=13,hasta='a'),.44,.9),(sub(2.2,100,24,1.),.42,.9)),.35,3.,5000,6),2.7,.18),
     'aparece':(lambda:espacio(junta((nube(.5,2600,500,1.,16,[0,1.,.3,0]),0,.7),(granos(.6,90,2600,9000,14,(.002,.01),17,[1,.5,.1]),.05,.4),(campana(hz('A4'),1.4,0,.2,'v'),.06,.35)),.35,1.8,5600,7),1.1,.12)}
    for n,(f,d,r) in F.items(): x=pule(f(),d,r); sf.write(D+n+'.wav',x,SR,subtype='PCM_16'); print(n,'%.2f s pico %.2f'%(len(x)/SR,abs(x).max()),end=' | ')
    print()
def nuevos():
    """version 2.0: el mundo que se abre, el One Shot y el golpe en tinta"""
    F={'vidrio':(lambda:espacio(junta((granos(.50,300,2600,11000,22,(.003,.022),51,[1,.7,.35,.12]),0,1.),(hielo(.8,52),0,.6),(tambor(46,1.4,1.2),0,.8),(sub(1.2,90,30,.9),0,.7),(granos(1.3,44,3800,9800,30,(.01,.05),53,[.2,.9,.5,.2,0]),.22,.55)),.32,2.2,6400,51),1.9,.17),
     'mundo':(lambda:espacio(junta((al_reves(nube(.7,300,3800,1.,54,[1.,.5,.2,0])),0,.5),(coro(acorde('D3 A3 D4 F4 A4'),1.5,'o',a=.35,r=1.1,voces=6,seed=55,hasta='a'),.10,1.),(cuerdas(acorde('D2 A2 D3'),1.7,a=.4,r=1.,brillo=2200,seed=56),.10,.7),(tambor(40,2.2,1.2),.62,.8),(sub(2.2,70,26,.9),.62,.8),(granos(1.6,26,3000,9000,34,(.02,.07),57,[0,.6,.9,.4,.1]),.4,.35)),.40,3.2,5200,8),2.9,.13),
     'uno-carga':(lambda:junta((riser(1.0,80,1700),0,.45),(nube(1.0,220,3000,1.,61,[0,.25,.6,1.]),0,.8),(sub(1.0,38,78,.9),0,.8),(coro([hz('D3'),hz('A3')],.75,'u',a=.45,r=.2,voces=4,seed=62,hasta='a'),.12,.6)),1.05,.14),
     'uno-sale':(lambda:espacio(junta((whoosh(.40,.30,260,3600,600,1.3,-.6,.6,.6,.3),0,1.),(chispazo(.18,63,120),0,.35),(sub(.6,130,38,1.),.02,.9),(tambor(70,.6,.9),0,.6)),.18,1.2,6000,9),.75,.16),
     'uno-toca':(lambda:espacio(junta((tambor(36,2.6,1.6),0,1.),(rasgar(.32,.9,71),0,.7),(metales(acorde('D2 A2 Eb3'),.7,a=.01,r=.7,fuerza=1.2,seed=72),0,.75),(sub(2.4,120,22,1.1),0,1.),(yunque(.42,1.4)*.6,0,.6),(arpa(hz('D2'),1.6,.9,0,.3),0,.6)),.30,2.8,5600,10),2.2,.20),
     'uno-listo':(lambda:espacio(junta((campana(hz('A5'),1.0,0,.4,'v'),0,.7),(campana(hz('D6'),1.3,0,.4,'v'),.09,.8),(cristal_magico(hz('D5'),.9,.1),0,.35)),.28,1.6,7000,11),.95,.10),
     'tinta':(lambda:espacio(junta((tambor(54,1.2,1.3),0,1.),(arpa(hz('D3'),.9,1.,-.1,.1),0,.8),(arpa(hz('Eb4'),.7,.9,.1,.1),.012,.6),(rasgar(.16,.7,73),0,.45),(sub(.9,100,34,1.),0,.8)),.22,1.5,5200,12),.95,.17)}
    for n,(f,d,r) in F.items(): x=pule(f(),d,r); sf.write(D+n+'.wav',x,SR,subtype='PCM_16'); print(n,'%.2f s pico %.2f rms %.3f'%(len(x)/SR,abs(x).max(),(x**2).mean()**.5),end=' | ')
    print()
if __name__=='__main__':
    for q in(sys.argv[1:] or ['sueltos','menu','cuento','pelea1','pelea2','pelea3']): t=time.time(); globals()[q](); print('  %.0f s'%(time.time()-t))
