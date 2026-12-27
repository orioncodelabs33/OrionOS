"""Orquesta sintetizada: cuerdas, coro, metales, arpa, campanas, piano, tambores. Todo a codigo, 48 kHz estereo."""
import sys; sys.path.insert(0,'/orion/sonido')
import numpy as np, scipy.signal as ss_, math
from syn import *
import syn
NOTAS={'C':0,'D':2,'E':4,'F':5,'G':7,'A':9,'B':11}
def mi(n):
    """'Bb3' -> midi"""
    k=NOTAS[n[0]]; i=1
    while n[i] in '#b': k+=1 if n[i]=='#' else -1; i+=1
    return k+12*(int(n[i:])+1)
def hz(n): return 440*2**(((mi(n) if isinstance(n,str) else n)-69)/12)
def acorde(s): return [hz(x) for x in s.split()]
def _saw(ph,dt):
    """diente de sierra limpio (polyBLEP)"""
    p=ph%1; y=2*p-1; m=p<dt; q=p[m]/dt[m]; y[m]-=q+q-q*q-1; m=p>1-dt; q=(p[m]-1)/dt[m]; y[m]-=q*q+q+q+1; return y
def forma(n,a,r,s=1.,sw=None):
    """envolvente de arco: sube, sostiene (con posible regulador) y baja"""
    t=np.linspace(0,1,n); e=np.ones(n); na=min(n,int(a*SR)); nr=min(n,int(r*SR)); e[:na]*=np.sin(np.linspace(0,np.pi/2,na))**1.5; e[n-nr:]*=np.cos(np.linspace(0,np.pi/2,nr))**1.6
    if sw is not None: e*=np.interp(t,np.linspace(0,1,len(sw)),sw)
    return e
def bp(x,f,q): b,a=ss_.iirpeak(min(f,SR*.45),q,fs=SR); return ss_.lfilter(b,a,x,axis=0)
def lp(x,f,o=2): return ss_.sosfilt(ss_.butter(o,min(f,SR*.46),'low',fs=SR,output='sos'),x,axis=0)
def hp(x,f,o=2): return ss_.sosfilt(ss_.butter(o,f,'high',fs=SR,output='sos'),x,axis=0)
_G=np.random.default_rng(2033)
def cuerdas(fs,d,a=.6,r=.9,brillo=2600,voces=6,sw=None,trem=0.,vib=.0045,seed=None,ancho=.85,ruido_=.05):
    """seccion de cuerdas; fs lista de frecuencias"""
    g=np.random.default_rng(seed) if seed is not None else _G; n=int((d+r)*SR); t=np.arange(n)/SR; o=np.zeros((n,2)); 
    for f in fs:
        for v in range(voces):
            dv=g.normal(0,.0028); fr=5.0+g.uniform(-.5,.9); va=vib*np.clip(t/.9,0,1)*(.7+.3*np.sin(2*np.pi*.23*t+g.uniform(0,6))); fi=f*(1+dv)*(1+va*np.sin(2*np.pi*fr*t+g.uniform(0,6.28))+.0012*np.interp(t,np.arange(0,t[-1]+.3,.12),g.standard_normal(len(np.arange(0,t[-1]+.3,.12))))); dt=fi/SR; y=_saw(np.cumsum(dt)+g.random(),dt); k=(v/(voces-1)-.5)*2*ancho if voces>1 else 0; k=np.clip(k+(.25 if f<150 else 0)*0,-1,1); o[:,0]+=y*math.cos((k+1)*math.pi/4); o[:,1]+=y*math.sin((k+1)*math.pi/4)
    o/=math.sqrt(len(fs)*voces); o=o+noise(n,2)*ruido_*.6*(1+.5*np.sin(2*np.pi*9*t))[:,None]
    y=o*.42+bp(o,290,1.6)*.9+bp(o,480,2.0)*.55+bp(o,1150,1.8)*.42+bp(o,2500,1.3)*.22; y=lp(y,brillo,2); y=hp(y,55 if min(fs)<90 else 90,2); e=forma(n,a,r,sw=sw)
    if trem: e=e*(1-.55*(.5+.5*np.sin(2*np.pi*trem*t+.8*np.sin(2*np.pi*3.1*t)))**1.5)
    return y*e[:,None]*.5
VOC=dict(a=((730,9,1.),(1090,10,.55),(2440,12,.28),(3400,12,.16)),o=((500,9,1.),(860,10,.50),(2400,12,.10),(3000,12,.05)),u=((320,8,1.),(800,10,.22),(2240,12,.05),(2900,12,.02)),e=((480,9,1.),(1780,12,.35),(2500,12,.25),(3400,12,.10)))
def coro(fs,d,voc='a',a=.7,r=1.2,voces=7,sw=None,hasta=None,seed=None,aire=.07):
    """coro: pulso de garganta por formantes; puede ir de una vocal a otra"""
    g=np.random.default_rng(seed) if seed is not None else _G; n=int((d+r)*SR); t=np.arange(n)/SR; o=np.zeros((n,2))
    for f in fs:
        for v in range(voces):
            fr=5.3+g.uniform(-.6,.8); at=g.uniform(0,.10); fi=f*(1+g.normal(0,.0045))*(1+.0075*np.clip((t-.4)/1.2,0,1)*np.sin(2*np.pi*fr*t+g.uniform(0,6.28))+.0022*np.interp(t,np.arange(0,t[-1]+.3,.09),g.standard_normal(len(np.arange(0,t[-1]+.3,.09))))-.02*np.exp(-t/.09)); dt=fi/SR; ph=np.cumsum(dt)+g.random(); y=_saw(ph,dt); y=y*np.clip((t-at)/.15,0,1); k=g.uniform(-.95,.95); o[:,0]+=y*math.cos((k+1)*math.pi/4); o[:,1]+=y*math.sin((k+1)*math.pi/4)
    o/=math.sqrt(len(fs)*voces); o=lp(o,2600,1)+noise(n,2)*aire; F=lambda q:sum(bp(o,f_,qq)*gg for f_,qq,gg in VOC[q]); y=F(voc)
    if hasta: m=np.linspace(0,1,n)[:,None]; y=y*(1-m)+F(hasta)*m
    return hp(y,110)*forma(n,a,r,sw=sw)[:,None]*1.1
def metales(fs,d,a=.12,r=.6,fuerza=1.,sw=None,seed=None,voces=3):
    """cornos y trombones: cuanto mas fuerte, mas brillante"""
    g=np.random.default_rng(seed) if seed is not None else _G; n=int((d+r)*SR); t=np.arange(n)/SR; e=forma(n,a,r,sw=sw); o=np.zeros((n,2))
    for f in fs:
        for v in range(voces): fi=f*(1+g.normal(0,.0022))*(1+.003*np.clip((t-.5)/1,0,1)*np.sin(2*np.pi*(4.7+g.uniform(-.3,.5))*t+g.uniform(0,6))-.018*np.exp(-t/.035)); dt=fi/SR; y=_saw(np.cumsum(dt)+g.random(),dt); k=(v-(voces-1)/2)*.45+g.uniform(-.2,.2); o[:,0]+=y*math.cos((k+1)*math.pi/4); o[:,1]+=y*math.sin((k+1)*math.pi/4)
    o/=math.sqrt(len(fs)*voces); b=np.stack([lp(o,q,2) for q in(420,1100,2800,6000)],0); m=np.clip(e*fuerza,0,1.2); w0=1; w1=np.clip(m*2.2-.25,0,1); w2=np.clip(m*2-.8,0,1); w3=np.clip(m*2-1.35,0,.8); y=b[0]*(1-w1)[:,None]+b[1]*(w1*(1-w2))[:,None]+b[2]*(w2*(1-w3))[:,None]+b[3]*w3[:,None]; y=np.tanh(y*(1.2+1.6*fuerza))/1.3; return hp(y,40)*e[:,None]*.55
def arpa(f,d=2.6,brillo=.55,p=0.,pos=.28,seed=None):
    """cuerda pulsada (Karplus-Strong)"""
    g=np.random.default_rng(seed) if seed is not None else _G; n=int(d*SR); N=SR/f; Ni=int(N); fr=N-Ni; x=np.zeros(n); b=g.uniform(-1,1,Ni+2); b=lp(b,900+9000*brillo,1); k=max(1,int(Ni*pos)); b=b-np.roll(b,k); x[:len(b)]=b[:n]*np.hanning(len(b)+2)[1:-1][:n] if False else b[:n]; dec=10**(-3/(f*max(.6,min(7,900/f)*1.15))); c=.5+.42*brillo; a=np.zeros(Ni+3); a[0]=1; g_=dec; h0,h1=c,1-c; a[Ni]-=g_*h0*(1-fr); a[Ni+1]-=g_*(h0*fr+h1*(1-fr)); a[Ni+2]-=g_*h1*fr; y=ss_.lfilter([1.],a,x); y/=max(1e-6,abs(y).max()); y*=np.exp(-np.arange(n)/SR*1.1/ max(.8,d*.45)); y[-int(.05*SR):]*=np.linspace(1,0,int(.05*SR)); return pan(y,p)*.7
def pizz(f,p=0.,d=.55): y=arpa(f,d,.25,p,.35); e=np.exp(-np.arange(len(y))/SR*7); return (lp(y,2600)*1.1+0)*e[:,None]
def campana(f,d=5.,p=0.,duro=1.,tipo='c'):
    """campana, celesta o copa segun los parciales"""
    n=int(d*SR); t=np.arange(n)/SR; P=dict(c=((.5,.55,1.0),(1.,1.,.8),(1.19,.55,.55),(1.5,.35,.5),(2.,.75,.42),(2.51,.30,.30),(2.66,.28,.28),(3.01,.25,.22),(4.1,.16,.15),(5.43,.10,.10),(6.8,.07,.07)),e=((1.,1.,.55),(2.0,.12,.4),(3.0,.10,.25),(4.03,.36,.16),(9.2,.10,.05)),v=((1.,1.,1.),(2.32,.42,.7),(4.25,.20,.45),(6.63,.10,.3),(9.38,.05,.2)))[tipo]; y=np.zeros(n); g=_G
    for k,a,q in P: 
        if f*k<SR*.45: y+=a*np.exp(-t/(q*d*.42))*np.sin(2*np.pi*f*k*(1+g.normal(0,.0008))*t+g.uniform(0,.5))
    y+=duro*.25*np.exp(-t*90)*ss_.lfilter([1,-1],[1],g.standard_normal(n)); y*=np.clip(t/.0018,0,1); y/=abs(y).max(); y[-int(.2*SR):]*=np.linspace(1,0,int(.2*SR)); a=pan(y,p); b=np.roll(a[:,::-1],int(.011*SR),0)*.35; b[:600]=0; return (a+b)*.55
def piano(f,d=4.,fza=.5,p=0.):
    n=int(d*SR); t=np.arange(n)/SR; y=np.zeros(n); B=.00035*(f/220)**.9; g=_G
    for k in range(1,18):
        fk=f*k*math.sqrt(1+B*k*k)
        if fk>SR*.42: break
        a=(1/k**(1.25-.35*fza))*(.55+.45*abs(math.sin(k*math.pi*.12)))*math.exp(-k*(.16-.10*fza)); q=max(.25,3.6*(220/f)**.45/(1+.22*k)); y+=a*(.75*np.exp(-t/q)+.25*np.exp(-t/(q*2.6)))*np.sin(2*np.pi*fk*(1+g.normal(0,.0004))*t+g.uniform(0,6))
    y+=.10*fza*np.exp(-t*55)*lp(g.standard_normal(n),1800); y*=np.clip(t/.004,0,1); y/=abs(y).max(); y[-int(.3*SR):]*=np.linspace(1,0,int(.3*SR)); a=pan(y,p); return a*.6
def tambor(f=52,d=2.2,fza=1.,p=0.,parche=.5):
    """tambor grande: golpe, caida de tono y cuerpo"""
    n=int(d*SR); t=np.arange(n)/SR; g=_G; y=np.sin(2*np.pi*np.cumsum(f*(1+1.5*np.exp(-t/.018)+.18*np.exp(-t/.12)))/SR)*np.exp(-t/(.42*d*.55)); y+=.45*np.sin(2*np.pi*np.cumsum(f*1.59*(1+.8*np.exp(-t/.014)))/SR)*np.exp(-t/.16)+.28*np.sin(2*np.pi*f*2.14*t)*np.exp(-t/.10); z=g.standard_normal(n); y+=parche*(bp(z,420,1.2)*np.exp(-t/.030)*2.2+bp(z,2600,.9)*np.exp(-t/.009)*2.4); y*=np.clip(t/.0012,0,1); y=np.tanh(y*(1.1+.9*fza)); return pan(y,p)*.8*fza
def sub(d,f0=70,f1=28,p=1.): n=int(d*SR); t=np.arange(n)/SR; f=f1+(f0-f1)*np.exp(-t*3.2); y=np.sin(2*np.pi*np.cumsum(f)/SR)*np.exp(-t*2.6/d)*np.clip(t/.006,0,1); y=np.tanh(y*1.6); y[-int(.1*SR):]*=np.linspace(1,0,int(.1*SR)); return st(y)*.8*p
def solista(mel,brillo=2400,seed=4,vib=.0065,p=0.):
    """violonchelo o violin solo con ligado. mel: (tiempo, nota, duracion)"""
    t1=max(a+c for a,_,c in mel)+.7; n=int(t1*SR); t=np.arange(n)/SR; g=np.random.default_rng(seed); lf=np.full(n,np.log(hz(mel[0][1]))); amp=np.zeros(n)
    for a,nt,c in mel: i0,i1=int(a*SR),min(n,int((a+c)*SR)); lf[i0:]=np.log(hz(nt)); e=np.sin(np.linspace(0,np.pi,max(2,i1-i0)))**.35; amp[i0:i1]=np.maximum(amp[i0:i1],e)
    k=int(.045*SR); lf=ss_.lfilter(np.ones(k)/k,[1],np.concatenate([np.full(k,lf[0]),lf]))[k:]; amp=ss_.lfilter(np.ones(k)/k,[1],amp); f=np.exp(lf)*(1+vib*np.sin(2*np.pi*(5.2+.5*np.sin(t*.9))*t)*np.clip(amp,0,1)); dt=f/SR; y=_saw(np.cumsum(dt),dt)+.05*g.standard_normal(n); z=y*.30+bp(y,250,2.2)*.8+bp(y,430,2.5)*.7+bp(y,1000,2.5)*.45+bp(y,2300,1.6)*.30; z=lp(z,brillo)*amp; return pan(z,p)*.55
def nube(d,f0,f1,dens=1.,seed=1,forma_=None):
    """viento/ruido coloreado que barre entre dos frecuencias"""
    n=int(d*SR); x=pink(n); u=np.linspace(0,1,n); f=f0*(f1/f0)**u; y=svf(x,f,.8,'bp'); e=np.interp(u,np.linspace(0,1,len(forma_)),forma_) if forma_ is not None else np.sin(u*np.pi)**1.3; return y*e[:,None]*dens
_SALA={}
def espacio(x,mez=.3,d=3.2,bri=5200,sem=1,pre=.02,os=.55):
    k=(d,bri,sem,pre,os)
    if k not in _SALA: h=sala(d,bri,pre,sem,os); _SALA[k]=h/np.sqrt((h**2).sum(0,keepdims=True))
    h=_SALA[k]; x=st(x); L=len(x)+len(h); y=np.stack([ss_.fftconvolve(x[:,c],h[:,c]) for c in(0,1)],1); y=np.concatenate([y,np.zeros((1,2))])[:L]; o=np.zeros((L,2)); o[:len(x)]+=x*(1-mez*.45); o+=y*mez*.55; return o
def al_reves(x): return x[::-1].copy()
def norma(x,pico=.9): return x*(pico/max(1e-9,abs(x).max()))
