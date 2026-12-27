"""Cielos pintados por codigo. 1024x512: x = vuelta completa, y = de -30 grados (abajo) a 90 (arriba). Devuelve luz lineal."""
import numpy as np,math,cv2
W,H=1024,512; x_=(np.arange(W)+.5)/W; el=np.radians(-30+120*(np.arange(H)+.5)/H); AZ,EL=np.meshgrid(x_*2*np.pi,el); DX,DY,DZ=np.cos(AZ)*np.cos(EL),np.sin(EL),np.sin(AZ)*np.cos(EL)
def rv(o,s,an=2.,sx=1.,sy=1.):
    r=np.random.default_rng(s); fx=np.fft.fftfreq(W)*W; fy=np.fft.fftfreq(H)*H*2; k=np.hypot(fx[None]*sx,fy[:,None]*sy); a=np.where((k>=o[0])&(k<o[1]),1/np.maximum(k,1)**(an/2+.5),0); z=np.real(np.fft.ifft2(np.fft.fft2(r.normal(size=(H,W)))*a)); return (z-z.mean())/z.std()
S=lambda a,b,v:(lambda t:t*t*(3-2*t))(np.clip((v-a)/(b-a),0,1)); A=np.asarray
def grad(cen,hor,sue,p=.5): h=np.clip(DY,0,1)[...,None]**p; c=A(hor)*(1-h)+A(cen)*h; b=S(0,-.35,DY)[...,None]; return c*(1-b)+A(sue)*b
def lobo(d,k): d=A(d,float); d/=np.linalg.norm(d); return np.exp((DX*d[0]+DY*d[1]+DZ*d[2]-1)*k)
def nubes(sem,o=(2,120),an=2.2,sx=.5,sy=1.6): w=rv((1,20),sem+50)*10; n=rv(o,sem,an,sy,sx); ix=(np.arange(W)[None]+w).astype(int)%W; return n[np.arange(H)[:,None],ix]
def estrellas(n,sem,k=1.):
    g=np.random.default_rng(sem); o=np.zeros((H,W,3),np.float32); y=(H*(30+90*np.arcsin(g.random(n)**.8)/(math.pi/2))/120).astype(int).clip(0,H-1); x=g.integers(0,W,n); b=g.random(n)**6*2.5+.12; t=g.random(n)[:,None]; o[y,x]=b[:,None]*(A([.75,.85,1.2])*(1-t)+A([1.2,.95,.75])*t)*k; big=b>1.; f=np.zeros_like(o); f[y[big],x[big]]=o[y[big],x[big]]; return o+cv2.GaussianBlur(f,(0,0),1.6)*5
def alto(sem,base,am,rug=1.,n=9,pico=1.): # perfil de silueta en grados segun azimut
    g=np.random.default_rng(sem); a=x_*2*np.pi; f=sum(g.uniform(.4,1)/i**(1.1/rug)*np.sin(i*a+g.uniform(0,6.3)) for i in range(1,n*4)); f=(f-f.min())/(f.max()-f.min()); return base+am*f**pico
def silueta(c,h,col,bl=.25): m=S(bl,-bl,np.degrees(EL)-h[None])[...,None]; return c*(1-m)+A(col)*m
def torres(sem,n,base,am,an=(.6,2.2)):
    g=np.random.default_rng(sem); h=np.full(W,-40.)
    for i in range(n): c=g.uniform(0,W); w=g.uniform(*an)/360*W; t=base+am*g.random()**1.6; d=np.abs((np.arange(W)-c+W/2)%W-W/2); h=np.maximum(h,np.where(d<w,t,np.where(d<w*1.5,t+w*.0,-40))); h=np.maximum(h,np.where(d<w*1.35,t+(1-d/(w*1.35))*g.uniform(2,7),-40)) if g.random()<.75 else h
    return h
def grieta(c,az,e0,e1,ab,col,sem=4,L=1.1): # la Rasgadura: una herida de luz
    g=np.random.default_rng(sem); n=90; t=np.linspace(0,1,n); X=((az/360+(t-.5)*L*.36)%1)*W; e=e0+(e1-e0)*(.5+.5*np.sin(t*3+.4))+np.cumsum(g.normal(0,.55,n)); Yp=(e+30)/120*H; im=np.zeros((H,W*2),np.float32); xs=(az/360+(t-.5)*L*.36)*W; xs-=np.floor(xs.min()/W)*W; wd=ab*np.sin(np.pi*t)**1.2*g.uniform(.5,1.4,n)+.3
    for i in range(n-1): cv2.line(im,(int(xs[i]*16),int(Yp[i]*16)),(int(xs[i+1]*16),int(Yp[i+1]*16)),1.,max(1,int(wd[i]*2)),cv2.LINE_AA,4)
    for i in range(6,n-6,7): dx,dy=g.normal(0,16),g.normal(0,16); cv2.line(im,(int(xs[i]*16),int(Yp[i]*16)),(int((xs[i]+dx)*16),int((Yp[i]+dy)*16)),.6,1,cv2.LINE_AA,4)
    im=np.maximum(im[:,:W],im[:,W:]); LIN.append((np.stack([xs/W*2*np.pi,np.radians(Yp/H*120-30)],1),wd,A(col)*0+A([1.,.80,.55]))); b1=cv2.GaussianBlur(im,(0,0),3+ab); b2=cv2.GaussianBlur(im,(0,0),22+ab*3); return c+A(col)*(b1*2.2+b2*3.)[...,None]
def disco(c,d,r,col,halo,k=300,hk=14,crat=0):
    d=A(d,float); d/=np.linalg.norm(d); q=np.degrees(np.arccos(np.clip(DX*d[0]+DY*d[1]+DZ*d[2],-1,1))); m=S(r*1.04,r*.96,q); t=1-.28*S(.2,1.4,rv((8,60),7)) if crat else 1.; return c+A(col)*(m*t)[...,None]+A(halo)*(np.exp(-q/hk))[...,None]
def cielo(n,cara,s):
    b=cara=='B'; q=s.B if b else s.A; cen,hor,sue=q['cie']; c=grad(cen,hor,sue); sol=q['sol']
    if n==0:
        nu=nubes(3); c+=A((.050,.055,.095) if not b else (.42,.15,.045))*(S(.1,1.8,nu)*(1.05-DY))[...,None]; c=disco(c,(-.66,.42,-.62),.1,(0,0,0),(.12,.16,.30)) if not b else c; c=grieta(c,285,38,58,1.6 if not b else 9,(1.,.45,.16),5,1.25 if not b else 1.7)
        c=silueta(c,torres(4,34,5,11),A(hor)*.55); c=silueta(c,alto(9,3,9,1.2,9,1.5),A(hor)*.30); c=silueta(c,torres(8,26,1,9,(.8,2.6)),A(hor)*.14); 
        g=np.random.default_rng(6); m=(np.degrees(EL)<8)&(np.degrees(EL)>1)&(np.random.default_rng(6).random((H,W))<.004); c[m]=A([1.6,.9,.35])
    if n==1:
        nu=nubes(11,(1,150),2.0,.45,1.9); nu2=nubes(12,(2,200),1.8,.5,1.6)
        if not b: c=c*(.55+.45*S(-1.6,1.6,nu)[...,None])+A([.10,.13,.19])*(S(.3,2.2,nu+.35*nu2)*(1-.55*np.abs(DY)))[...,None]; c+=A([.35,.50,.95])*(lobo((.7,.35,-.6),10)*S(-.5,1.5,nu)*.7)[...,None]
        else: c=grad((.06,.13,.42),(1.05,.62,.34),(.55,.34,.26)); c+=A([1.6,.85,.35])*lobo(sol,7)[...,None]+A([6,4.4,2.6])*lobo(sol,900)[...,None]; m=S(.02,-.16,DY+.045*nu*.6)*(.55+.45*S(-1.5,1.5,nu2)); c=c*(1-m[...,None])+(A([1.25,.72,.46])*(.35+.65*S(-1.2,1.6,nu2))[...,None]+A([1.2,.6,.2])*lobo((sol[0],-.05,sol[2]),5)[...,None])*m[...,None]; c+=A([.8,.36,.22])*(S(.7,2.2,nu)*S(.7,.1,DY)*S(0,.15,DY)*.5)[...,None]
    if n==2:
        nu=nubes(21,(1,120),2.1,.5,1.5); c=c*(.55+.6*S(-1.5,1.5,nu)[...,None])+A([.62,.17,.045])*(S(.2,2.,nu)*S(.9,0,DY)*(1.+1.4*b))[...,None]; h=alto(22,6,10,1.1,8,1.3); az0=.72*W; d=np.abs((np.arange(W)-az0+W/2)%W-W/2)/W*360; h=np.maximum(h,34-d*.62+1.4*np.sin(np.arange(W)*.21)); h=np.where((d<8.5),np.minimum(h,30.5+.35*np.sin(np.arange(W)*.7)),h); c+=A([2.4,.75,.16])*(np.exp(-(((AZ-az0/W*2*np.pi)/.24)**2+((EL-.62)/.30)**2))*(.9+.8*b))[...,None]; c=silueta(c,h,A([.040,.020,.016])*(1+b)); 
        g=np.random.default_rng(3); im=np.zeros((H,W),np.float32)
        for k in range(7+5*b): x=az0+g.uniform(-22,22); y=(28+30)/120*H; [cv2.line(im,(int(x),int(y-j*5)),(int(x:=x+g.normal(np.sign(x-az0)*1.7,2.4)),int(y-j*5-5)),1.,2 if g.random()<.5+.3*b else 1,cv2.LINE_AA) for j in range(int(g.uniform(9,22)))]
        c+=A([1.4,.30,.04])*cv2.GaussianBlur(im,(0,0),7)[...,None]*1.3
    if n==3:
        nu=nubes(31,(1,90),2.3,.4,1.8)
        if not b: c+=A([.35,.33,.24])*(S(-.4,2.,nu)*S(1.,.05,DY)*.5)[...,None]+A([1.0,.92,.66])*lobo(sol,6)[...,None]*.6+A([2.5,2.3,1.7])*lobo(sol,220)[...,None]; c=silueta(c,alto(32,2,8,1.,7,1.4),A(hor)*.82,.6); c=silueta(c,alto(33,0,6,1.3,9,1.3),A(hor)*.62,.4)
        else: c=grad((.10,.52,.66),(.015,.14,.22),(.01,.05,.08),.9); r=np.arctan2(DX-.1,DZ-.1); c+=A([.10,.42,.48])*(S(.35,1.,DY)*(.5+.5*np.sin(r*23+3*np.sin(r*7)))*(.6+.4*np.sin(r*51)))[...,None]+A([.5,1.2,1.2])*(S(.86,1.,DY)*S(-.3,1.4,rv((10,90),5)))[...,None]; c=silueta(c,alto(33,2,9,1.2,9,1.3),(.010,.075,.115),1.2)
    if n==4:
        nu=nubes(41,(1,60),2.4,.4,1.6); c+=A(hor)*(S(-.2,2,nu)*S(.8,0,DY)*.6)[...,None]; c=disco(c,sol,.1,(0,0,0),A(hor)*3.0,hk=16) if not b else c+A([.10,.5,.22])*lobo((0,1,0),2.2)[...,None]*.5
        for i,(k,al,an,te) in enumerate(((70,55,(.35,.8),.62),(52,75,(.6,1.3),.38),(34,95,(1.0,2.2),.20))): h=np.full(W,-40.); g=np.random.default_rng(i+44); im=np.zeros((H,W),np.float32); [cv2.line(im,(int((x0:=g.uniform(0,W))*16),0),(int((x0+g.normal(0,14))*16),int((30+al*g.uniform(.6,1))/120*H*16)),1.,int(g.uniform(*an)/360*W)+1,cv2.LINE_AA,4) for _ in range(k)]; [cv2.line(im,(int((x1:=g.uniform(0,W))),int((30+g.uniform(18,al*.8))/120*H)),(int(x1+g.normal(0,26)),int((30+g.uniform(28,al))/120*H)),1.,1+i,cv2.LINE_AA) for _ in range(k*3)]; c=c*(1-im[...,None])+A(hor)*te*im[...,None]
    if n==5: c=grad(cen,hor,sue); c+=A(hor)*(S(-.5,2,nubes(51,(2,60)))*.3)[...,None]
    if n==6:
        nu=nubes(61,(2,170),2.0,.35,2.2); m=S(.35,1.9,nu)*S(.02,.18,DY)*S(.98,.35,DY)
        if not b: c=c*(1-m[...,None]*.75)+A([1.45,1.42,1.40])*(m*.75)[...,None]+A([2.2,1.9,1.4])*lobo(sol,18)[...,None]*.45+A([8,7,5])*lobo(sol,1400)[...,None]
        else: c+=A([2.0,.85,.30])*lobo(sol,6)[...,None]*.8+A([9,5.4,2.4])*lobo(sol,900)[...,None]; c=c*(1-m[...,None]*.6)+A([1.5,.62,.42])*(m*.6)[...,None]; c=c
        nn=nubes(62,(2,200),1.9,.45,2.4); mm=S(.03,-.05,DY+.022*nn)[...,None]; d2=(.62+.38*S(-1.4,1.6,nn+DY*3))[...,None]; c=c*(1-mm)+(A([1.12,1.14,1.20]) if not b else A([1.15,.62,.50]))*d2*mm; c=silueta(c,torres(66,9,3,9,(.8,2.4)),A(hor)*(.80 if not b else .45),.5)
    if n==7:
        nu=nubes(71,(1,80),2.2,.5,1.); c+=A([.055,.035,.13] if not b else [.03,.22,.36])*(S(-.2,2.,nu)*S(-.1,.5,DY))[...,None]+A([.02,.05,.13])*(S(.2,2.2,rv((2,90),75)))[...,None]; g=np.random.default_rng(73); im=np.zeros((H,W),np.float32)
        for k in range(9): # constelaciones
            cx,cy=g.uniform(0,W),g.uniform(190,400); P=[(cx,cy)]; [P.append((P[-1][0]+g.normal(0,26),P[-1][1]+g.normal(0,20))) for _ in range(g.integers(3,6))]; [cv2.line(im,(int(a[0]*16),int(a[1]*16)),(int(b_[0]*16),int(b_[1]*16)),.35,1,cv2.LINE_AA,4) for a,b_ in zip(P,P[1:])]; [cv2.circle(im,(int(a[0]*16),int(a[1]*16)),26,2.2,-1,cv2.LINE_AA,4) for a in P]
        c+=A([.35,.5,.9])*(cv2.GaussianBlur(im,(0,0),6)*.9)[...,None]; q_=np.degrees(np.arccos(np.clip(DY,-1,1))); [c.__iadd__(A([.75,.50,.20])*np.exp(-((q_-r)/.35)**2)[...,None]*.6) for r in(24,38,41)]
    if n==8:
        nu=nubes(81,(1,110),2.1,.45,1.7); c+=A(hor)*(S(-.1,2.,nu)*S(1.,.05,DY)*.8)[...,None]; c=disco(c,(-.70,.40,-.50),.1,(0,0,0),A(hor)*2.8,hk=15); c*=(.62+.38*S(1.8,-.6,nubes(82,(2,130),2.,.4,1.9)*S(.75,.2,DY)))[...,None]; c=silueta(c,alto(84,1,7,1.,7,1.2),A(hor)*.55,.6); c=silueta(c,torres(85,40,0,7,(.12,.5)),A(hor)*.30)
    if n==9: c=grad(cen,hor,sue)
    if n==10:
        fi=rv((20,240),101,.9,.25,1.)+rv((20,240),102,.9,1.,.25); ma=rv((1,14),103)
        if not b: c*=(1+.035*fi+.10*ma)[...,None]; c+=A([1.0,.85,.6])*lobo(sol,4)[...,None]*.35; h=alto(104,6,16,1.,7,1.4); m=S(6,-6,np.degrees(EL)-h[None])[...,None]*.35; c=c*(1-m)+c*A([.55,.52,.52])*m; g=np.random.default_rng(5); im=np.zeros((H,W),np.float32); [cv2.ellipse(im,(int(g.uniform(0,W)),int(g.uniform(180,420))),(int(g.uniform(6,46)),int(g.uniform(5,30))),g.uniform(0,180),0,360,g.uniform(.15,.5),-1,cv2.LINE_AA) for _ in range(12)]; c*=(1-cv2.GaussianBlur(im,(0,0),3)*.5)[...,None]
        else:
            v=np.sin(EL*70+6*np.sin(AZ*2+.5)*np.exp(-EL**2*2)+2.2*ma+.35*fi)*.5+.5; vet=.35+.65*v; c=A([.30,.145,.062])[None,None]*vet[...,None]*(1+.10*fi[...,None]); 
            for a0,e0,ra in((95,20,6),(200,34,5)): # nudos: el grande mira
                dx=((np.degrees(AZ)-a0+180)%360-180)*np.cos(np.radians(e0)); dy=np.degrees(EL)-e0; r=np.hypot(dx/1.55,dy); an=np.sin(r*2.2+.6*np.sin(np.arctan2(dy,dx)*3))*.5+.5; m=S(ra*1.35,ra*.9,r)[...,None]; c=c*(1-m)+A([.21,.085,.035])*(.35+.8*an[...,None])*m; p_=np.hypot(dx,dy); par=S(ra*.62,ra*.52,np.hypot(dx/1.5,dy*(1.15+.02*dx*dx/ra)))[...,None]
                if ra>10: ir=S(ra*.44,ra*.38,p_)[...,None]; rad=(.55+.45*np.sin(np.arctan2(dy,dx)*41+np.sin(p_*2)))[...,None]; pu=S(ra*.17,ra*.14,p_)[...,None]; ojo=A([.62,.50,.36])*(1-ir)+A([1.7,.85,.20])*rad*ir; ojo=ojo*(1-pu); ojo=ojo+A([3,2.6,2.])*S(1.5,.9,np.hypot(dx+2.6,dy-2.8))[...,None]; c=c*(1-par)+ojo*par
    if n==11: c=grad(cen,hor,sue)*(1+.012*rv((10,200),111,1.)+.03*rv((1,8),112))[...,None]; g=np.random.default_rng(4); im=np.zeros((H,W),np.float32); [cv2.line(im,(int(g.uniform(0,W)),int(g.uniform(130,480))),(int(g.uniform(0,W)),int(g.uniform(130,480))),.35,1,cv2.LINE_AA) for _ in range(9)]; [cv2.circle(im,(int(g.uniform(0,W)),int(g.uniform(200,400))),int(g.uniform(30,110)),.4,1,cv2.LINE_AA) for _ in range(6)]; c*=(1-im*(.30 if not b else .5))[...,None]
    f=A(q['nieb'][0]); h=np.exp(-np.clip(np.sin(EL),0,1)*{5:4,9:3,11:3}.get(n,14))*.85; h[EL<0]=.92 if n not in(1,6) else .25; 
    if n in(1,6): h*=.35
    c=c*(1-h[...,None])+f*1.4*h[...,None]; return np.maximum(c,0).astype(np.float32)
LIN=[]
ton=lambda x:np.sqrt(np.maximum(x,0)*1.12/(np.maximum(x,0)+.62))
def dsol(n,ca,d):
    """direccion del sol o la luna: la del cielo nuevo, si lo tiene"""
    import sys; sys.path.append('/orion/juego/horno'); import cielo2; q=cielo2.CI.get((n,'AB'[ca])); d=A(q[:3] if q else d,float); return d/np.linalg.norm(d)
def lineas(n,s):
    """lo nitido del cielo como geometria: grietas, lava, estrellas (cintas) y luna, sol, ojo (cuadros)"""
    import struct; RAD=82.; o=[]; as_=[]
    def dirs(az,el): return np.stack([np.cos(az)*np.cos(el),np.sin(el),np.sin(az)*np.cos(el)],-1)
    for ca in(0,1):
        V=[];b=ca==1
        def cinta(P,w,col,f):
            P=A(P,float)*RAD; w=np.broadcast_to(A(w,float),(len(P),)); t=np.gradient(P,axis=0); n_=np.cross(t,P); n_/=np.maximum(np.linalg.norm(n_,axis=1,keepdims=True),1e-9); a=min(1.,math.sqrt(f/4)*.5); k=[int(255*min(1,math.sqrt(c_))) for c_ in col]+[int(a*255)]
            for i in range(len(P)-1):
                q=[(P[i]-n_[i]*w[i],0),(P[i]+n_[i]*w[i],255),(P[i+1]-n_[i+1]*w[i+1],0),(P[i+1]+n_[i+1]*w[i+1],255)]; [V.append(struct.pack('<3f8B',*q[j][0],*k,128,q[j][1],0,0)) for j in(0,1,2,2,1,3)]
        def estre(m,sem,emin,k=1.,col=(.8,.9,1.)):
            g=np.random.default_rng(sem)
            for i in range(m): e=math.asin(g.uniform(math.sin(math.radians(emin)),.97)); d=dirs(g.uniform(0,2*np.pi),e); z=g.random()**7; r=.10+.42*z; f=(.7+3.2*z)*k; u=np.cross(d,[0,1.,0]); u/=np.linalg.norm(u); v=np.cross(u,d); c_=A(col)*(1-.0)+(A([1.,.75,.5])-A(col))*(g.random()<.25); [cinta([d-x*r*1.6/RAD,d,d+x*r*1.6/RAD],[.01,r*.34,.01],c_,f) for x in(u,v)]
        g=np.random.default_rng(n+40)
        if n in(0,2): 
            LIN.clear(); cielo(n,'B' if b else 'A',s)
        if n==0:
            for P,w,col in LIN: d=dirs(P[:,0],P[:,1]); cinta(d,w*.20*(1 if not b else 1.),(1.,.62,.30),2.2); cinta(d,w*.085,(1.,.93,.82),9.); [cinta([d[i],d[i]+dirs(P[i,0]+g.normal(0,.05),P[i,1]+g.normal(0,.05))*0+(g.normal(0,.045,3))],[.16,.02],(1.,.7,.4),4.) for i in range(4,86,5)]
            estre(420 if not b else 130,3,8); (as_.append((0,*dirs(math.atan2(-.62,-.66),math.asin(.42/np.linalg.norm([.66,.42,.62]))),3.6,57,0,1.5,1.48,1.36,1.)) if not b else None)
        if n==2:
            az0=.5945*2*np.pi
            for k in range(6+4*b):
                x=az0+g.uniform(-.16,.16); y=math.radians(25.); P=[]; w=g.uniform(.14,.42)
                for j in range(int(g.uniform(9,20))): P.append(dirs(x,y)); x+=g.normal(np.sign(x-az0)*.012,.012); y-=.030
                cinta(P,np.linspace(w,.04,len(P)),(1.,.34,.05),6.); cinta(P,np.linspace(w*.4,.01,len(P)),(1.,.75,.35),8.)
        if n==4 and not b: d=dsol(4,0,s.A['sol']); as_.append((0,*d,3.2,57,0,1.5,1.6,1.7,.9))
        if n==6:
            q=s.B if b else s.A; d=dsol(6,ca,q['sol']); as_.append((ca,*d,5.2 if b else 4.0,58,1,3.5,2.6 if b else 3.1,1.5 if b else 2.6,1.)); (estre(170,9,24,.8) if b else None)
        if n==1 and b: as_.append((1,*dsol(1,1,s.B['sol']),5.5,58,1,3.6,2.4,1.3,1.))
        if n==3 and not b: as_.append((0,*dsol(3,0,s.A['sol']),4.6,58,1,2.2,2.1,1.7,.8))
        if n==7:
            estre(620,5,2,1.1)
            for k in range(11): a,e=g.uniform(0,2*np.pi),g.uniform(.15,.95); P=[(a,e)]; [P.append((P[-1][0]+g.normal(0,.13),max(.06,P[-1][1]+g.normal(0,.10)))) for _ in range(g.integers(3,6))]; d=[dirs(*p) for p in P]; [cinta([p,q_],.055,(.5,.7,1.),1.2) for p,q_ in zip(d,d[1:])]; [[cinta([p-x*.010,p,p+x*.010],[.01,.20,.01],(.75,.88,1.),6.) for x in(np.cross(p,[0,1,0]),np.cross(np.cross(p,[0,1,0]),p))] for p in d]
        if n==8: as_.append((ca,*dirs(math.atan2(-.50,-.70),math.asin(.40/np.linalg.norm([.70,.40,.50]))),4.6,57,0,*((1.3,1.5,1.4) if not b else (1.7,.8,2.3)),1.))
        if n==10 and b: as_.append((1,*dirs(math.radians(272),math.radians(27)),15.,-1,0,1.,1.,1.,1.)); as_.append((1,*dirs(math.radians(75),math.radians(24)),8.,-1,0,.9,.9,.9,1.))
        o.append(struct.pack('<i',len(V))+b''.join(V))
    return b''.join(o)+struct.pack('<i',len(as_))+b''.join(struct.pack('<11f',*q) for q in as_)
if __name__=='__main__':
    import sys; sys.argv=['x']; from arenas import ARENAS; o=[]
    for i,f in enumerate(ARENAS): s=f(); o.append(np.concatenate([cv2.resize((np.clip(ton(cielo(i,k,s)*1.1),0,1)[::-1,:,::-1]*255).astype(np.uint8),(640,320),interpolation=cv2.INTER_AREA) for k in'AB'],1))
    cv2.imwrite('/tmp/cielos.png',np.concatenate([np.concatenate(o[i::2],0) for i in(0,1)],1)[::1]); print('ok')
