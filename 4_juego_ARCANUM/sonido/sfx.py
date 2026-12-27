"""Efectos: papel, pluma, fuego, trueno, agua, piedra, hierro, sombras. Modelos fisicos simples, sin grabaciones."""
from orq import *
from orq import _saw
G=np.random.default_rng(909)
def _n(d): return int(d*SR)
def granos(d,dens,f0,f1,q=6.,dur=(.002,.012),sem=1,env=None,ab=1.):
    """nube de golpecitos resonantes; dens por segundo (numero o curva)"""
    g=np.random.default_rng(sem); n=_n(d); o=np.zeros((n+_n(.12),2)); D=dens if np.ndim(dens) else [dens]; m=int(np.mean(D)*d); u=g.random(m*3); keep=g.random(m*3)*max(D)<np.interp(u,np.linspace(0,1,len(D)),D); u=np.sort(u[keep])[:max(1,int(m))]
    for k in u:
        i=int(k*n); L=int(g.uniform(*dur)*SR*4)+8; t=np.arange(L)/SR; f=f0*(f1/f0)**g.random(); a=g.random()**1.6*(np.interp(k,np.linspace(0,1,len(env)),env) if env is not None else 1); y=np.sin(2*np.pi*f*t+g.uniform(0,6))*np.exp(-t/(q/f))*a+g.standard_normal(L)*np.exp(-t/.0012)*a*.5; p=(g.random()-.5)*2*ab; o[i:i+L,0]+=y[:len(o)-i]*math.cos((p+1)*math.pi/4); o[i:i+L,1]+=y[:len(o)-i]*math.sin((p+1)*math.pi/4)
    return o
def papel(d=1.5,fza=1.,sem=2,env=None):
    n=_n(d); u=np.linspace(0,1,n); g=np.random.default_rng(sem); m=np.interp(u,np.linspace(0,1,int(d*22)+2),g.random(int(d*22)+2)**2.2); e=np.interp(u,np.linspace(0,1,len(env)),env) if env is not None else np.sin(u*np.pi)**.6; x=noise(n,2); y=bp(x,2100,.8)*.8+bp(x,4800,.7)*.8+bp(x,420,1.2)*.5; o=y*(m*e)[:,None]; k=granos(d,260,900,7500,5,(.001,.004),sem,e[::max(1,n//200)]); o+=k[:n]*.35; return hp(o,160)*.8*fza
def rasgar(d=1.,fza=1.,sem=3):
    """papel que se rompe: miles de fibras que saltan"""
    n=_n(d); u=np.linspace(0,1,n); g=np.random.default_rng(sem); im=(g.random((n,2))<(.012+.05*u[:,None])).astype(float)*g.uniform(-1,1,(n,2)); y=bp(im,1500,1.1)*5+bp(im,3600,1.0)*6+bp(im,7200,.9)*4+bp(im,620,1.4)*4; w=noise(n,2)*(.35+.65*np.abs(np.sin(2*np.pi*np.cumsum(52+70*u)/SR)))[:,None]; y+=(bp(w,2600,.8)+bp(w,5400,.8))*.55; e=np.clip(u/.05,0,1)*np.clip((1-u)/.10,0,1)*(.55+.6*u)*np.interp(u,np.linspace(0,1,int(d*14)+2),.55+.6*g.random(int(d*14)+2)); y=np.tanh(y*e[:,None]*1.5); return hp(y,220)*.75*fza
def pluma(d=1.,vel=7.,fza=1.,sem=5,seca=False):
    """plumin sobre pergamino: trazos con vibracion"""
    n=_n(d); t=np.arange(n)/SR; g=np.random.default_rng(sem); fr=np.interp(t,np.linspace(0,d,int(d*3)+2),vel*(.7+.6*g.random(int(d*3)+2))); ph=np.cumsum(fr)/SR; st_=np.abs(np.sin(np.pi*ph))**.7*np.interp(ph,np.arange(int(ph[-1])+3),.35+.65*g.random(int(ph[-1])+3)); x=noise(n,2); sl=.55+.45*np.sign(np.sin(2*np.pi*np.cumsum(150+90*st_)/SR)); c=(3300,5600,1500) if not seca else (1900,3300,900); y=(bp(x,c[0],1.6)+bp(x,c[1],1.4)*.7+bp(x,c[2],2)*.35)*(st_*sl)[:,None]; y+=granos(d,30,1800,5200,8,(.001,.003),sem+1)[:n]*.10; e=np.clip(t/.03,0,1)*np.clip((d-t)/.05,0,1); return hp(y,700 if not seca else 350)*e[:,None]*.62*fza
def tachar(d=.8,sem=6):
    y=pluma(d,13.,1.7,sem)+pluma(d,13.,1.1,sem+3,True)*.9; n=len(y); 
    for k in range(int(d*13)): i=int(k/13*SR); z=tambor(95,.18,.5,0,.8)*.30; y[i:i+len(z)]+=z[:n-i]
    return y
def llama_enciende(): n=_n(1.6); u=np.linspace(0,1,n); x=pink(n); y=svf(x,200+900*np.exp(-u*7),.8,'bp')*(np.exp(-u*7)*1.6*np.clip(u/.02,0,1))[:,None]+lp(x,420)*(np.exp(-u*4)*.7*np.clip(u/.02,0,1))[:,None]; c=granos(1.6,60,1500,7000,5,(.001,.003),8,[1,.8,.3,.1]); y+=c[:n]*.5; return y
def crepita(d,fza=.3,sem=9): n=_n(d); x=pink(n); m=np.interp(np.arange(n)/SR,np.arange(0,d+.3,.11),.6+.4*np.random.default_rng(sem).random(len(np.arange(0,d+.3,.11)))); y=(lp(x,360)*.35+bp(x,900,.6)*.10)*m[:,None]+granos(d,16,900,6500,6,(.001,.005),sem)[:n]*.5; e=np.minimum(1,np.minimum(np.arange(n),np.arange(n)[::-1])/(.25*SR)); return y*e[:,None]*fza
def gota(f=620,hondo=1.):
    n=_n(1.4); t=np.arange(n)/SR; y=np.sin(2*np.pi*np.cumsum(f*(1+1.6*np.clip((t-.018)/.05,0,1)))/SR)*np.exp(-t/.045)*np.clip(t/.002,0,1); y+=.55*np.sin(2*np.pi*np.cumsum(f*.52*(1+.9*np.clip((t-.06)/.07,0,1)))/SR)*np.exp(-np.maximum(0,t-.055)/.06)*(t>.055); y+=.6*hondo*np.sin(2*np.pi*(74+50*np.exp(-t/.03))*t)*np.exp(-t/.22); return st(y)*.8
def burbujas(d,dens=40,f0=350,f1=2600,sem=11):
    g=np.random.default_rng(sem); n=_n(d); o=np.zeros((n+_n(.1),2))
    for k in range(int(d*dens)): i=int(g.random()*n); L=_n(g.uniform(.015,.06)); t=np.arange(L)/SR; f=f0*(f1/f0)**g.random(); y=np.sin(2*np.pi*np.cumsum(f*(1+g.uniform(.4,1.4)*t/t[-1]))/SR)*np.exp(-t/(L/SR*.32))*np.clip(t/.001,0,1)*g.random()**1.5; p=g.uniform(-1,1); o[i:i+L,0]+=y*math.cos((p+1)*math.pi/4); o[i:i+L,1]+=y*math.sin((p+1)*math.pi/4)
    return o
def agua(d=1.2,fza=1.,sem=12): n=_n(d); u=np.linspace(0,1,n); x=noise(n,2); y=bp(x,1300,.6)*(np.exp(-u*7)*np.clip(u/.015,0,1))[:,None]*1.7+bp(x,3800,.6)*(np.exp(-u*5)*np.clip(u/.03,0,1))[:,None]*1.0+lp(x,300)*(np.exp(-u*9))[:,None]*1.3; b=burbujas(d,75,300,2600,sem); return (y+b[:n]*.9*(1-u)[:,None]**.6)*fza*.8
def trueno(d=3.2,cerca=1.,sem=13):
    n=_n(d); t=np.arange(n)/SR; g=np.random.default_rng(sem); x=noise(n,2); ca=np.zeros(n)
    for k in range(7): a=g.uniform(0,.16)*(k>0); ca+=np.exp(-np.maximum(0,t-a)/.018)*(t>=a)*g.uniform(.4,1)
    y=hp(x,900)*ca[:,None]*.75*cerca; br=lp(np.cumsum(x,0)*.02,150); br/=abs(br).max(); m=np.interp(t,np.arange(0,d+.4,.13),.35+.65*g.random(len(np.arange(0,d+.4,.13)))); y+=br*(np.exp(-t/(d*.36))*np.clip(t/.03,0,1)*m)[:,None]*2.2; y+=bp(x,330,.7)*(np.exp(-t/.35)*m)[:,None]*1.1; return np.tanh(y*1.3)*.85
def chispazo(d=.5,sem=14,f=95): n=_n(d); t=np.arange(n)/SR; g=np.random.default_rng(sem); k=np.interp(t,np.arange(0,d+.05,.012),(g.random(len(np.arange(0,d+.05,.012)))>.35)*g.random(len(np.arange(0,d+.05,.012)))); y=np.sign(np.sin(2*np.pi*f*t+3*np.sin(2*np.pi*37*t)))*.4+g.standard_normal(n)*.9; z=bp(y,2600,.7)+bp(y,6200,.7)*.9+bp(y,900,1.)*.5; return pan(z*k*np.clip((d-t)/.05,0,1),g.uniform(-.3,.3))*.8
def fuego(d=1.4,fza=1.,sem=15): n=_n(d); u=np.linspace(0,1,n); x=pink(n); g=np.random.default_rng(sem); m=np.interp(u,np.linspace(0,1,int(d*14)+2),.5+.5*g.random(int(d*14)+2)); e=np.clip(u/.10,0,1)*(1-u)**.8; y=svf(x,220+520*np.sin(u*np.pi)**.6,.6,'bp')*(e*m)[:,None]*2.+lp(x,170)*(e*m)[:,None]*1.0+bp(x,2400,.6)*(e*m)[:,None]*.30; return (y+granos(d,70,1200,7000,5,(.001,.004),sem,[.4,1,.8,.3])[:n]*.45)*fza*.9
def rocas(d=1.6,fza=1.,sem=16): n=_n(d); u=np.linspace(0,1,n); x=noise(n,2); br=lp(np.cumsum(x,0)*.02,95); br/=abs(br).max(); g=np.random.default_rng(sem); m=np.interp(u,np.linspace(0,1,int(d*18)+2),.4+.6*g.random(int(d*18)+2)); y=br*(np.sin(u*np.pi)**.5*m)[:,None]*1.5; y+=granos(d,34,150,900,9,(.01,.03),sem)[:n]*1.1+granos(d,60,500,2600,6,(.003,.01),sem+1)[:n]*.5; return y*fza*.8
def madera_cruje(d=1.1,sem=17,f=210):
    n=_n(d); t=np.arange(n)/SR; g=np.random.default_rng(sem); r=np.interp(t,np.linspace(0,d,9),g.uniform(14,60,9)); im=(np.diff(np.floor(np.cumsum(r)/SR),prepend=0)>0).astype(float)*np.interp(t,np.linspace(0,d,12),g.random(12)); y=bp(im,f,14)*30+bp(im,f*2.7,12)*22+bp(im,f*4.6,10)*14; return pan(y*np.clip((d-t)/.1,0,1),g.uniform(-.4,.4))*.8
def hojas(d=1.2,sem=18): n=_n(d); u=np.linspace(0,1,n); x=noise(n,2); g=np.random.default_rng(sem); m=np.interp(u,np.linspace(0,1,int(d*26)+2),g.random(int(d*26)+2)**1.7); return hp(bp(x,5200,.6)+bp(x,8500,.7)*.7,2200)*(m*np.sin(u*np.pi)**.7)[:,None]*.6
def susurro(d=1.4,sem=19,rev_=False):
    n=_n(d); t=np.arange(n)/SR; g=np.random.default_rng(sem); x=noise(n,2); T_=np.arange(0,d+.3,.10); y=np.zeros((n,2))
    for f0,f1,q,a in((350,900,6,1.),(900,2300,8,.7),(2500,3600,9,.5)): y+=svf(x,np.interp(t,T_,g.uniform(f0,f1,len(T_))),1.4+q*.2,'bp')*a
    e=np.interp(t,T_,g.random(len(T_))**.8)*np.sin(np.linspace(0,np.pi,n))**.8; y=y*e[:,None]; return (al_reves(y) if rev_ else y)*.7
def tictac(d=1.,cada=.25,sem=20):
    n=_n(d+.2); o=np.zeros((n,2)); 
    for k in range(int(d/cada)): L=_n(.09); t=np.arange(L)/SR; f=(2350,1720)[k%2]; y=(np.sin(2*np.pi*f*t)+.6*np.sin(2*np.pi*f*2.41*t))*np.exp(-t/.010)+G.standard_normal(L)*np.exp(-t/.0014)*.8; i=int(k*cada*SR); o[i:i+L]+=pan(y,(-.35,.35)[k%2])[:n-i]*.7
    return o
def hueso(f=900,p=0.): L=_n(.22); t=np.arange(L)/SR; y=(np.sin(2*np.pi*f*t)+.55*np.sin(2*np.pi*f*2.76*t)*np.exp(-t/.02)+.3*np.sin(2*np.pi*f*5.4*t)*np.exp(-t/.008))*np.exp(-t/.034)+G.standard_normal(L)*np.exp(-t/.0016)*.7; return pan(y,p)*.8
def huesos(d=.9,dens=16,sem=21): g=np.random.default_rng(sem); n=_n(d+.3); o=np.zeros((n,2)); [o.__setitem__(slice(i,i+_n(.22)),o[i:i+_n(.22)]+hueso(g.uniform(520,1700),g.uniform(-.7,.7))[:n-i]*g.uniform(.3,1)) for i in (g.random(int(d*dens))*d*SR).astype(int)]; return o
def yunque(f=1.,d=2.2,p=0.): L=_n(d); t=np.arange(L)/SR; y=np.zeros(L); [y.__iadd__(a*np.exp(-t/q)*np.sin(2*np.pi*k*f*t+a*9)) for k,a,q in((412,.35,.25),(1130,.7,.55),(1985,1.,.85),(2970,.8,.62),(3415,.6,.45),(4890,.5,.30),(6420,.35,.2),(8210,.25,.13))]; y+=G.standard_normal(L)*np.exp(-t/.0022)*1.6; y*=np.clip(t/.0007,0,1); y=y/abs(y).max(); return pan(y,p)*.8+tambor(120,L/SR,.5,p,.9)[:L]*.4
def gravedad(d=1.8,sube=False,sem=22): n=_n(d); u=np.linspace(0,1,n); t=np.arange(n)/SR; f=(62*(.42)**u if not sube else 30*(2.1)**u); y=np.sin(2*np.pi*np.cumsum(f)/SR+1.8*np.sin(2*np.pi*np.cumsum(6+9*u)/SR))+.5*np.sin(2*np.pi*np.cumsum(f*2.01)/SR)+.3*np.sin(2*np.pi*np.cumsum(f*3.02+4*np.sin(2*np.pi*3*t))/SR); y=np.tanh(y*1.6); w=svf(pink(n),(900*(.12)**u if not sube else 110*(9)**u),1.6,'bp')*.9; e=np.sin(u*np.pi)**.6; return (st(y)*.55+w)*e[:,None]*.9
def arena(d=1.2,sem=23): n=_n(d); u=np.linspace(0,1,n); x=noise(n,2); g=np.random.default_rng(sem); m=np.interp(u,np.linspace(0,1,int(d*40)+2),.5+.5*g.random(int(d*40)+2)); return hp(svf(x,2600+3800*np.sin(u*np.pi),.7,'bp'),1200)*(np.sin(u*np.pi)**.8*m)[:,None]*.8+granos(d,320,3000,9500,4,(.0006,.002),sem,[.2,1,.2])[:n]*.4
def hielo(d=1.1,sem=24): o=granos(d,38,1900,7800,34,(.004,.02),sem,[1,.8,.5,.2])*1.1; n=_n(d); c=np.zeros((len(o),2)); [c.__setitem__(slice(i,i+_n(.5)),c[i:i+_n(.5)]+campana(f,.5,p,1.4,'v')[:len(o)-i]*.4) for i,f,p in((0,3100,-.3),(_n(.05),4170,.3),(_n(.12),5230,0.)) if i<len(o)]; return o+c
def cadena(d=1.,sem=25): g=np.random.default_rng(sem); n=_n(d+.5); o=np.zeros((n,2)); [o.__setitem__(slice(i,i+_n(.4)),o[i:i+_n(.4)]+pan(sum(np.exp(-np.arange(_n(.4))/SR/q)*np.sin(2*np.pi*f*k*np.arange(_n(.4))/SR) for k,q in((1,.05),(1.63,.04),(2.4,.03),(3.7,.02))),g.uniform(-.6,.6))[:n-i]*g.uniform(.05,.28)) for i,f in zip((np.sort(g.random(int(d*24)))*d*SR).astype(int),g.uniform(1500,3600,int(d*24)))]; return o
def grunido(d=2.4,f=41,sem=26,abre=1.):
    """la voz de abajo de la mesa: garganta enorme"""
    n=_n(d); t=np.arange(n)/SR; u=t/d; g=np.random.default_rng(sem); fi=f*(1+.10*np.sin(2*np.pi*.7*t)+.06*np.interp(t,np.arange(0,d+.2,.05),g.standard_normal(len(np.arange(0,d+.2,.05)))))*(1.15-.3*u); ph=np.cumsum(fi)/SR; y=_saw(ph,fi/SR)+.7*_saw(ph*.5,fi*.5/SR)+.25*g.standard_normal(n); y*=.7+.3*np.sign(np.sin(2*np.pi*np.cumsum(23+6*np.sin(t*3))/SR)); a=np.sin(u*np.pi)**.7*abre; z=svf(st(y),180+420*a,1.8,'bp')*1.5+svf(st(y),520+900*a,2.2,'bp')*.8+lp(y,90)[:,None]*1.1+bp(st(y),2300,2)*.18*a[:,None]; z=np.tanh(z*1.8); return z*(np.clip(u/.12,0,1)*np.clip((1-u)/.3,0,1))[:,None]*.8
def borrar(d=1.,ritmo=1.66,sem=27):
    n=_n(d); t=np.arange(n)/SR; g=np.random.default_rng(sem); m=np.abs(np.sin(np.pi*ritmo*t))**.8*np.interp(t*ritmo,np.arange(int(d*ritmo)+3),.7+.3*g.random(int(d*ritmo)+3)); x=noise(n,2); y=svf(x,520+620*m,1.2,'bp')*1.3+bp(x,1900,.8)*.35+bp(x,240,1.4)*.6; sq=.75+.25*np.sin(2*np.pi*np.cumsum(70+60*m)/SR); e=np.clip(t/.05,0,1)*np.clip((d-t)/.1,0,1); return y*(m*sq*e)[:,None]*.75
def puntada(): n=_n(.11); u=np.linspace(0,1,n); return svf(noise(n,2),900*(3.4)**u,1.6,'bp')*(np.sin(u*np.pi)**.7)[:,None]*.8
def hilo_salta(f=520): a=arpa(hz(f) if isinstance(f,str) else f,.5,.9,G.uniform(-.5,.5),.12)*.9; L=_n(.012); a[:L]+=noise(L,2)*np.exp(-np.arange(L)/SR/.002)[:,None]*.6; return a
def sello_(): y=tambor(68,1.1,1.,0,.9)*1.1; n=len(y); y[:_n(.5)]+=hp(papel(.5,.6,33),900)*.5; z=yunque(.32,.8)*.35; y[:len(z)]+=z; return y
def cristal_magico(f,d=2.2,p=0.):
    a=campana(f,d,p,.3,'v')*.7; b=campana(f*2.003,d*.7,-p,.1,'e')*.25; a[:len(b)]+=b; return a
def reloj_arena(d): return arena(d,41)*.4
def viento_(d,f0=240,f1=700,sem=43,fza=1.): n=_n(d); t=np.arange(n)/SR; g=np.random.default_rng(sem); K=np.arange(0,d+1,.5); f=np.exp(np.interp(t,K,g.uniform(math.log(f0),math.log(f1),len(K)))); m=np.interp(t,K,.4+.6*g.random(len(K))); y=svf(pink(n),f,1.7,'bp')*1.4+svf(pink(n),f*2.1,2.4,'bp')*.4; e=np.minimum(1,np.minimum(t,d-t)/min(.6,d/3)); return y*(m*e)[:,None]*.9*fza
