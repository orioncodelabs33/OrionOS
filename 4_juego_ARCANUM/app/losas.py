"""Texturas repetibles de piso y pared (1024, 4,5 m). Canales: normal x, normal y, altura (tono), brillo."""
import numpy as np,sys
N=1024; y,x=np.mgrid[0:N,0:N]/N
def rv(o,s,an=2.,sx=1.,sy=1.):
    r=np.random.default_rng(s); fx=np.fft.fftfreq(N)*N; k=np.hypot(fx[None]*sx,fx[:,None]*sy); a=np.where((k>=o[0])&(k<o[1]),1/np.maximum(k,1)**(an/2+.5),0); z=np.real(np.fft.ifft2(np.fft.fft2(r.normal(size=(N,N)))*a)); return (z-z.mean())/z.std()
sua=lambda a,b,v:(lambda t:t*t*(3-2*t))(np.clip((v-a)/(b-a),0,1))
def hace(H,alt,br,k=4.):
    gx=np.roll(H,-1,1)-np.roll(H,1,1); gy=np.roll(H,-1,0)-np.roll(H,1,0); return (np.clip(np.stack([np.clip(-gx*k,-1,1)*.5+.5,np.clip(-gy*k,-1,1)*.5+.5,alt,br],-1),0,1)*255).astype(np.uint8)
def voro(n,s,jit=.8):
    g=np.random.default_rng(s); P=[]
    for i in range(n):
        for j in range(n): P.append(((j+.5+jit*(g.random()-.5))/n,(i+.5+jit*(g.random()-.5))/n))
    from scipy.spatial import cKDTree
    P=np.array(P); Q=np.concatenate([P+[a,b] for a in(-1,0,1) for b in(-1,0,1)]); d,i=cKDTree(Q).query(np.stack([x.ravel(),y.ravel()],1),k=2); return d[:,0].reshape(N,N)*n,d[:,1].reshape(N,N)*n,(i[:,0]%len(P)).reshape(N,N)
def losa(fil=6,col=5,s=3,desg=1.):
    yy=y*fil; fr=np.floor(yy); d=np.full((N,N),9.); tono=np.zeros((N,N))
    for f in range(fil):
        r=np.random.default_rng(f+s); co=np.sort(((np.arange(col)+r.uniform(-.28,.28,col))/col+r.uniform(0,.2))%1); M=fr==f; xx=x[M]; dd=np.min([np.minimum(np.abs(xx-c),1-np.abs(xx-c)) for c in co],0)*fil; dy=np.minimum(yy[M]-f,f+1-yy[M]); d[M]=np.minimum(dd,dy); tono[M]=r.uniform(-1,1,col)[np.searchsorted(co,xx)%col]
    al=sua(0,.055,d+rv((4,60),1)*.012*desg); gr=np.clip(1-np.abs(rv((2,40),7))/.055,0,1)*(rv((1,6),8)>.55)*desg; H=al*.9+tono*.10+rv((3,50),2)*.055*desg+rv((40,300),3)*.030*desg-gr*.35
    return hace(H,.25+.50*al+.10*tono+rv((2,30),4)*.05+rv((60,400),6)*.04-gr*.30,.45+.3*al+rv((3,60),9)*.15)
def tabla():
    n=9; yy=y*n; f=np.floor(yy).astype(int); d=np.minimum(yy-f,f+1-yy); r=np.random.default_rng(4); of=r.random(n); tn=np.zeros((N,N)); dx=np.full((N,N),9.)
    for k in range(n): M=f==k; xx=(x[M]*2+of[k]*2)%2; dx[M]=np.minimum(xx%1,1-xx%1)*4.5; tn[M]=r.uniform(-1,1,4)[(xx).astype(int)+2*(k%2)]
    v=rv((2,220),5,1.4,.10,1.); al=sua(0,.05,np.minimum(d,dx)); cl=sua(.030,.012,np.hypot((np.minimum(dx,9)-.10),(d-.5)*.9)); H=al*.7+v*.06+rv((60,400),3)*.015-cl*.4; return hace(H,.32+.38*al+.12*tn+v*.075-cl*.25,.55+.2*al+v*.08)
def metal():
    n=4; fx,fy=x*n%1,y*n%1; ix,iy=(x*n).astype(int),(y*n).astype(int); d=np.minimum(np.minimum(fx,1-fx),np.minimum(fy,1-fy)); r=np.random.default_rng(7).random((n,n)); al=sua(0,.022,d); rem=sum(np.exp(-(((fx-a)**2+(fy-b)**2)/.00045)) for a in(.08,.5,.92) for b in(.08,.92)); rom=np.where((ix+iy)%2==0,np.maximum(0,np.sin((fx+fy)*TAU*7)*np.sin((fx-fy)*TAU*7))**2,0)*sua(.10,.16,d); H=al*.6+rem*.5+rom*.35+rv((3,60),2)*.03+rv((60,400),3)*.02; ox=sua(.3,1.8,rv((2,40),9)+.5*(1-al)); return hace(H,.42+.22*al+.10*(r[iy,ix]-.5)+rom*.16+rem*.12-ox*.22,.75*al-ox*.5+.1)
TAU=2*np.pi
def lava():
    a,b,i=voro(6,3,.9); e=b-a+rv((6,80),2)*.05; al=sua(.02,.16,e); a2,b2,_=voro(17,5,.9); e2=sua(.0,.10,b2-a2); tn=np.random.default_rng(1).uniform(-1,1,36)[i]; H=al*1.2+.16*e2*al+tn*.12+rv((20,300),4)*.05; return hace(H,.10+.34*al+.10*tn+.10*e2+rv((8,200),6)*.05,sua(.10,.0,e))   # brillo = grieta encendida
def arena():
    o=.5+.5*np.sin(TAU*(y*13+.35*rv((1,5),3)*.55+.18*rv((2,12),5)*.4)); o=o**1.4; H=o*.36+rv((60,420),2)*.05+rv((2,20),4)*.10; return hace(H,.42+.25*o+rv((80,420),6)*.07+rv((2,12),7)*.07,.15+.1*o)
def barro():
    a,b,i=voro(7,11,.85); e=b-a+rv((5,60),2)*.04; al=sua(.015,.10,e); tn=np.random.default_rng(2).uniform(-1,1,49)[i]; H=al*.8+a*.18*al+tn*.06+rv((40,400),4)*.035; return hace(H,.22+.42*al+.08*tn+rv((60,400),6)*.05+rv((2,20),8)*.05,.2+.35*(1-al)+rv((2,30),9)*.08)
def bosque():
    g=np.random.default_rng(5); H=rv((2,60),2)*.12+rv((60,420),3)*.06; T=.34+rv((2,30),4)*.07+rv((60,400),6)*.06
    for k in range(620): # hojas caidas
        cx,cy,an,L=g.random(),g.random(),g.uniform(0,TAU),g.uniform(.010,.022); q=int(L*N*1.4); X,Y=np.meshgrid(np.arange(-q,q+1),np.arange(-q,q+1)); u=(X*np.cos(an)+Y*np.sin(an))/(L*N); v=(-X*np.sin(an)+Y*np.cos(an))/(L*N); m=np.abs(v)<.38*np.sqrt(np.maximum(1-u*u,0))*(1-.25*u); iy,ix=(int(cy*N)+Y)%N,(int(cx*N)+X)%N; h=.30+.10*(1-np.abs(v)*2.4)-.05*np.abs(u); H[iy[m],ix[m]]=np.maximum(H[iy[m],ix[m]]*.3+h[m],H[iy[m],ix[m]]); T[iy[m],ix[m]]=g.uniform(.38,.85)-.10*np.exp(-(v[m]/.05)**2)
    ra=sum(np.exp(-((((x*np.cos(a)*3+y*np.sin(a)*3)+p+rv((1,8),k+20)*.05)%1-.5)/.012)**2) for k,(a,p) in enumerate(((0,.2),(np.pi/2,.6)))); return hace(H+ra*.0,T,.18+rv((2,30),9)*.08)
def marmol():
    n=3; fx,fy=x*n%1,y*n%1; d=np.minimum(np.minimum(fx,1-fx),np.minimum(fy,1-fy)); al=sua(0,.012,d); ix,iy=(x*n).astype(int),(y*n).astype(int); v1=np.exp(-np.abs(rv((1,24),3)+.25*rv((8,80),4))/.055); v2=np.exp(-np.abs(rv((2,40),6)+.3*rv((10,100),7))/.03); r=np.random.default_rng(3).random((n,n)); H=al*.4+rv((80,420),2)*.004; return hace(H,.62*al+.22+.06*(r[iy,ix]-.5)-v1*.26-v2*.12,.92*al+.05-v1*.1)
def laton():
    r=np.hypot((x-.5),(y-.5)); fi=rv((40,460),5,.6,.10,1.); n=4; fx,fy=x*n%1,y*n%1; d=np.minimum(np.minimum(fx,1-fx),np.minimum(fy,1-fy)); al=sua(0,.018,d); H=al*.4+fi*.018+rv((2,40),2)*.02; ox=sua(.6,2.,rv((2,40),9)+.5*(1-al)); return hace(H,.52+.18*al+fi*.05-ox*.20+rv((2,20),4)*.03,.85*al-ox*.6+.05)
def tierra():
    a,b,i=voro(9,21,.95); p=np.random.default_rng(4).random(81)[i]<.33; q=np.random.default_rng(6).uniform(.45,.9,81)[i]; pi=sua(.42,.20,a/q)*p; H=rv((2,60),2)*.10+rv((50,420),3)*.07+pi*.6; T=.30+rv((2,40),4)*.06+rv((60,400),6)*.06+pi*.30
    g=np.random.default_rng(8)
    for k in range(260): cx,cy,L=g.random(),g.random(),g.uniform(.006,.012); q_=int(L*N*1.2); X,Y=np.meshgrid(np.arange(-q_,q_+1),np.arange(-q_,q_+1)); m=np.hypot(X,Y*1.3)<L*N; iy,ix=(int(cy*N)+Y)%N,(int(cx*N)+X)%N; H[iy[m],ix[m]]+=.18; T[iy[m],ix[m]]=1.
    return hace(H,T,.15+pi*.2)
def papel(k=1.):
    f=rv((30,420),2,.8,.25,1.)+rv((30,420),3,.8,1.,.25); do=np.exp(-np.abs(((x*2+.02*rv((1,6),4))%1)-.5)/.006)+np.exp(-np.abs(((y*2+.02*rv((1,6),5))%1)-.5)/.006); H=f*.030+rv((2,20),6)*.10-do*.20; return hace(H,.72+f*.020*k+rv((1,14),7)*.045*k-do*.10,.12+rv((2,40),8)*.03)
LOSAS=dict(losa=losa,tabla=tabla,metal=metal,lava=lava,arena=arena,barro=barro,bosque=bosque,marmol=marmol,laton=laton,tierra=tierra,papel=papel)
if __name__=='__main__':
    import cv2; o=[]
    for n,f in LOSAS.items(): q=f(); np.save('crudo/t_%s.npy'%n,q); l=np.clip((q[...,0]/127.5-1)*-.5+(q[...,1]/127.5-1)*-.35+.75,0,1.4)[...,None]*q[...,2:3]; o.append(cv2.resize(np.clip(l,0,255).astype(np.uint8),(384,384),interpolation=3))
    while len(o)%6: o.append(o[0]*0)
    cv2.imwrite('/tmp/losas.png',np.concatenate([np.concatenate(o[i:i+6],1) for i in range(0,len(o),6)],0)); print(len(LOSAS))
