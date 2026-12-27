import sys; sys.path.insert(0,'/orion/juego/film'); import numpy as np, soundfile as sf; from tiempos import *
x,sr=sf.read('/orion/juego/voz/nar_gemini.wav'); x=x if x.ndim==1 else x[:,0]; out=np.zeros(int(sr*DUR)+sr)
for k,(a,b) in enumerate(ORI):
    p0,p1=.05,.10; i0=max(0,int((a-p0)*sr)); i1=min(len(x),int((b+p1)*sr)); s=x[i0:i1].copy(); f=int(.012*sr); s[:f]*=np.linspace(0,1,f); g=int(.05*sr); s[-g:]*=np.linspace(1,0,g)**1.5; j=int((TV[NOM[k]][0]-(a-i0/sr))*sr); out[j:j+len(s)]+=s
sf.write('/orion/juego/film/voz_film.wav',out[:int(sr*DUR)],sr)
