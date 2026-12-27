"""Mezcla de la pelicula: voz al frente, musica que le hace lugar."""
import sys; sys.path[:0]=['/orion/juego/sonido','/orion/juego/film']
from sfx import *; import tiempos as TP, soundfile as sf, time
DUR=TP.DUR; T0=time.time(); MU,CO,PE,FX,FL=[x.astype(np.float64) for x in np.load('/tmp/tallos.npy')]
# ================= mezcla
v,sr=sf.read('/orion/juego/film/voz_film.wav'); v=ss_.resample_poly(v,2,1); V=np.zeros(len(MU)); V[:len(v)]=v[:len(V)]
V=hp(V,78,2); V=V+.34*bp(V,175,1.1)+.12*bp(V,2900,.9); V=V-.52*hp(V,6200,2)*1.0; si=np.sqrt(lp(hp(V,5200,2)**2,40,1).clip(0)); V=V-hp(V,5200,2)*np.clip((si-.018)/.05,0,.75); e=np.sqrt(lp(V**2,14,1).clip(0)); th=.085; gan=(np.maximum(e,th)/th)**(-.42); V=V*gan; V=V*(.30/np.sqrt((V[e>.02]**2).mean()))
env_=np.clip(lp((e>.022).astype(float),3.2,1)*1.15,0,1); VO=espacio(pan(V,0.),.16,2.4,4200,7,.028)[:len(V)]*1.0
duck=(1-.30*env_)[:,None]; duf=(1-.16*env_)[:,None]
FL=hp(FL,31,2)-.42*lp(FL,72,1); FX=hp(FX,42,2); PE=hp(PE,30,2)-.25*lp(PE,65,1)
mus=espacio(MU,.34,3.6,5600,1)[:len(V)]*1.02; cor=espacio(CO,.52,4.2,5200,2)[:len(V)]*2.1; per=espacio(PE,.26,3.0,4200,3)[:len(V)]*.80; fxs=espacio(FX,.16,1.6,6000,4)[:len(V)]*.72; fxl=espacio(FL,.40,3.8,4800,5)[:len(V)]*.74
R=lambda x:float(20*np.log10(np.sqrt((x**2).mean())+1e-9)); print('dB musica %.1f coro %.1f perc %.1f fx %.1f sala %.1f voz %.1f'%tuple(R(x[:int(DUR*SR)]) for x in(mus,cor,per,fxs,fxl,VO)))
X=(mus+cor)*duck+per*duf+(fxs+fxl)*duf; X=np.tanh(X*.9)/.9*.80; VO=VO*.96
# la voz siempre se entiende: el fondo baja justo lo necesario mientras habla
def kp(x): b,a=ss_.butter(2,1500,'high',fs=SR); y=x+.58*ss_.lfilter(b,a,x,axis=0); b,a=ss_.butter(2,90,'high',fs=SR); return ss_.lfilter(b,a,y,axis=0)
H=480; nb=len(X)//H; E_=lambda x:np.sqrt((kp(x)[:nb*H].reshape(nb,-1)**2).mean(1)); ev,er=E_(VO),E_(X); w=np.ones(15)/15; ev=np.convolve(ev,w,'same'); er=np.convolve(er,np.ones(5)/5,'same'); ac=np.interp(np.arange(nb)*H,np.arange(len(env_)),env_)>.28; act=np.convolve(ac.astype(float),np.ones(5),'same')>0; ev2=np.array([ev[max(0,k-18):k+19].max() for k in range(nb)]); g=np.where(act,np.clip(ev2*10**(-9.5/20)/np.maximum(er,1e-6),.10,1.),1.); g=np.array([g[max(0,k-3):k+5].min() for k in range(nb)]); q=np.empty(nb); c=1.
for k in range(nb): c=c+(g[k]-c)*(.45 if g[k]<c else .045); q[k]=c
GA=np.interp(np.arange(len(X)),np.arange(nb)*H+H/2,q)[:,None]; print('baja como maximo %.1f dB'%(20*np.log10(q.min()))); X=X*GA; np.save('/tmp/capas.npy',np.stack([x[:int(DUR*SR)].astype(np.float32) for x in(X,VO)]))
Y=(X+VO)[:int(DUR*SR)]; n=int(1.3*SR); Y[-n:]*=np.cos(np.linspace(0,np.pi/2,n))[:,None]**1.4; Y=hp(Y,24)
Y=master(Y,-15.5,.89); sf.write('/orion/juego/film/banda.wav',Y,SR,subtype='PCM_24'); sf.write('/orion/juego/film/solo_musica.wav',norma(X[:int(DUR*SR)],.9),SR,subtype='PCM_16'); print('listo %.0f s, pico %.2f'%(time.time()-T0,abs(Y).max()))
