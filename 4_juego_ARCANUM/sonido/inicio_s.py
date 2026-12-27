"""Sonido de la animacion de inicio, sobre los tiempos de inicio/inicio.py"""
from sfx import *; import soundfile as sf
D_=9.4; TG,TR,TE,TI=2.72,3.05,5.05,5.72; b=np.zeros((int((D_+4)*SR),2)); l=b.copy()
def S(x,t,g=1.,o=b): i=int(t*SR); x=st(x); n=min(len(x),len(o)-i); o[i:i+n]+=x[:n]*g
G_=acorde
# estrellas de Orion: una nota por estrella
esc=['D5','F5','A5','C6','D6','F6','A5','D6','E6','A6','F6','D6','C6','A5','F6']
for i,n in enumerate(esc): S(campana(hz(n),2.4,.7*math.sin(i*1.3),.1,'e'),.30+.045*i,.17,l)
S(cuerdas(G_('D4 A4 E5'),2.1,a=1.1,r=.5,brillo=4600,seed=1),.15,.16,l); S(coro(G_('D4 A4'),1.7,voc='u',a=.9,r=.6,seed=2),.4,.28,l)
n=int(2.9*SR); S(st(np.sin(2*np.pi*36.7*np.arange(n)/SR)*forma(n,1.4,.3)),.1,.10)
S(al_reves(campana(hz('D5'),1.0,0,.2,'e')),2.0,.36,l); S(nube(.62,4200,500,1.,3,[0,.3,1.]),2.38,.22); S(gota(520,1.2),TR-.01,.75); S(gota(390,1.4),TR,.40,l); S(sub(2.2,96,30,1.),TR,.75,l); S(tambor(44,2.4,.9),TR,.45,l)
# los 33 trazos: salen, giran y se clavan uno por uno
for m in range(33):
    k=(m+1)%33; t0=TR+.02+.018*((k*7)%33); t1=TE-.45+.0135*k; S(pan(nube(.5,500+60*m,2600+70*m,1.,m+5,[0,1,.35,.05])[:,0],.85*math.sin(m*1.7)),t0,.10); nn=62+int([0,3,5,7,10][m%5]+12*(m//11)); S(arpa(hz(nn+12),1.4,.7,.8*math.sin(k/33*6.28)),t1,.17,l); S(campana(hz(nn+24 if nn<74 else nn+12),1.2,-.8*math.sin(k/33*6.28),.2,'e'),t1,.10,l)
S(nube(1.7,220,3600,1.,60,[0,.25,.8,1.,.2]),TR+.25,.30); S(cuerdas(G_('Bb2 F3 D4 A4'),1.8,a=1.2,r=.25,brillo=4200,seed=3,trem=12,sw=[.2,.6,1.]),TR+.15,.24,l); S(coro(G_('Bb3 D4 F4 A4'),1.7,voc='o',hasta='a',a=1.1,r=.3,seed=4,sw=[.2,.6,1.]),TR+.2,.42,l)
S(yunque(.8,1.8),TE+.36,.30,l); S(sub(1.2,84,36),TE+.36,.4); S(chispazo(.25,61,120),TE+.36,.30); S(riser(.62,140,3200),TI-.66,.26); S(nube(.42,700,5200,1.,62,[0,.4,1.]),TI-.42,.45); S(al_reves(tambor(50,.6,1.)),TI-.60,.55)
# choque del nombre
for x,g,o in((tambor(36,4.2,1.4),1.25,l),(tambor(58,2.6,1.1),.6,l),(sub(4.6,120,24,1.2),1.1,l),(yunque(.42,3.6),.34,l),(trueno(2.8,1.,63),.42,l),(rasgar(.45,.9,64),.45,b)): S(x,TI,g,o)
S(granos(2.,70,2800,9800,26,(.005,.03),65,[1,.5,.2,.1]),TI+.02,.32,l); S(cuerdas(G_('D2 A2 D3 A3 D4 F4 A4 D5'),1.9,a=.02,r=1.7,brillo=5600,seed=5,sw=[1,.75,.6]),TI,.46,l); S(coro(G_('D3 A3 D4 F4 A4 D5'),1.9,voc='a',a=.04,r=1.8,seed=6,sw=[1,.8,.6]),TI,.80,l); S(metales(G_('D1 D2 A2 D3 F3 A3'),1.7,a=.02,r=1.4,fuerza=1.12,seed=7,sw=[1,.7,.5]),TI,.50,l); S(campana(hz('D3'),4.5),TI,.55,l)
for k,(n_,t) in enumerate((('D5',6.42),('A5',6.78),('G5',7.14),('F5',7.50),('E5',7.86),('D5',8.30))): S(campana(hz(n_),2.6,.25*(-1)**k,.2,'e'),t,.26,l)
X=espacio(b,.14,1.6,6000,4)[:len(b)]*.8+espacio(l,.40,3.6,5400,1)[:len(b)]*.85; X=np.tanh(X*.9)/.9; X=X[:int(D_*SR)]; n=int(.75*SR); X[-n:]*=np.cos(np.linspace(0,np.pi/2,n))[:,None]**1.3; X=hp(X,26); X=master(X,-15.,.89); sf.write('/orion/juego/inicio/inicio.wav',X,SR,subtype='PCM_24'); print('listo',abs(X).max())
