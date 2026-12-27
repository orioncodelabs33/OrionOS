"""Banda del desfile de los 33: base a 124 pulsos y la firma de cada mago en su entrada."""
from sfx import *; import soundfile as sf; import sys; sys.path.insert(0,'/orion/juego/datos'); from magos import M
NF=87; TR_=NF/30; PRE=0.0; TOT=33*TR_+4.2; b=np.zeros((int((TOT+4)*SR),2)); l=b.copy(); f=b.copy(); bt=TR_/6
def S(x,t,g=1.,o=b): i=int(t*SR); x=st(x); n=min(len(x),len(o)-i); o[i:i+n]+=x[:n]*g
AC=['D2 A2 D3 F3 A3','D2 A2 D3 F3 A3','Bb1 F2 D3 F3 Bb3','C2 G2 E3 G3 C4','D2 A2 D3 F3 A3','F2 C3 F3 A3 C4','G2 D3 G3 Bb3 D4','A1 E2 A2 C#3 E3']
for k in range(33):
    t=k*TR_; a=AC[k%8]; z=min(1,.45+.55*k/22); q=a.split(); S(cuerdas(acorde(' '.join(q[1:])),TR_-.1,a=.25,r=.5,brillo=1700+1500*z,voces=5,seed=k),t,.17*z)
    if k>=8: S(metales([hz(q[0])*2,hz(q[1])*2],TR_*.9,a=.12,r=.4,fuerza=.5+.35*z,seed=k),t,.13*z)
    if k>=16: S(coro(acorde(' '.join(q[2:]))+[hz(q[2])*2],TR_-.1,voc='o' if k<24 else 'a',a=.4,r=.6,voces=5,seed=k),t,.40*z,l)
    for j in range(12):
        n=(q[1],q[2],q[3],q[2])[j%4]; x=cuerdas([hz(n),hz(n)*2],.075,a=.008,r=.07,brillo=1500+1600*z,voces=3,vib=0,seed=k*20+j); S(x,t+j*bt/2,.13*z)
    for j in range(6): S(tambor(52 if j%3==0 else 74,.7,1. if j%3==0 else .55,.15*(-1)**j),t+j*bt,(.42 if j%3==0 else .20)*z)
    S(nube(.42,500,4200,1.,k,[0,.3,1.]),t-.40,.13) if k else None
F_=sorted(__import__('glob').glob('/orion/juego/sonido/salida/magias/*.wav'))
for k,p in enumerate(F_): x,_=sf.read(p); r=np.sqrt((hp(x,120)**2).mean())+1e-6; S(x,k*TR_+.10,min(1.,.085/r)*.95,f)
t=33*TR_; S(tambor(38,3.6,1.3),t,1.1,l); S(sub(3.6,110,26,1.1),t,.8,l); S(cuerdas(acorde('D2 A2 D3 A3 D4 F4 A4'),2.,a=.02,r=1.6,brillo=5200,seed=90,sw=[1,.7,.5]),t,.42,l); S(coro(acorde('D3 A3 D4 F4 A4'),2.,a=.04,r=1.6,seed=91,sw=[1,.7,.5]),t,.7,l); S(metales(acorde('D2 A2 D3 F3'),1.6,a=.02,r=1.4,fuerza=1.05,seed=92,sw=[1,.6,.5]),t,.42,l); S(campana(hz('D3'),4.),t,.5,l)
e=np.sqrt(lp((f**2).mean(1),5,1).clip(0)); d=1-.55*np.clip(e/.09,0,1); mu=(espacio(b,.24,2.6,5200,3)[:len(b)]+espacio(l,.42,3.6,5200,1)[:len(b)]*.9)*d[:,None]; X=mu*.78+f; X=np.tanh(X*.95)/.95; X=X[:int(TOT*SR)]; n=int(1.2*SR); X[-n:]*=np.cos(np.linspace(0,np.pi/2,n))[:,None]**1.3; X=master(hp(X,28),-15.,.89); sf.write('/orion/juego/reel/reel.wav',X,SR,subtype='PCM_24'); print('listo %.1f s'%TOT)
