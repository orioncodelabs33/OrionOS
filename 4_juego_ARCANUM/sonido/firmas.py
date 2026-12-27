"""Los 33 sonidos de magia y los golpes basicos de la pelea."""
from sfx import *; import soundfile as sf, os
import sys; sys.path.insert(0,'/orion/juego/datos'); from magos import M
D='/orion/juego/sonido/salida/'; os.makedirs(D,exist_ok=True)
def junta(*l,d=None):
    L=max(int(t*SR)+len(x) for x,t,_ in l); o=np.zeros((L if d is None else max(L,int(d*SR)),2))
    for x,t,g in l: i=int(t*SR); o[i:i+len(x)]+=st(x)*g
    return o
def R(x,m=.25,d=2.0,b=5600,s=9): return espacio(x,m,d,b,s)
def fin(x,d,pico=.89): x=x[:int(d*SR)].copy(); n=int(.18*SR); x[-n:]*=np.linspace(1,0,n)[:,None]**1.3; x=hp(x,28); b,a=ss_.butter(2,1500,'high',fs=SR); y=x+.58*ss_.lfilter(b,a,x,axis=0); y=hp(y,60); e=np.sqrt((y**2).mean(1)); r=np.sqrt((e[e>.1*e.max()]**2).mean()); x=x*(.17/max(r,1e-6)); return np.tanh(x/pico)*pico
C=campana; P=pan
F={
1:lambda:R(junta((gravedad(1.3,False,1),0,1.),(sub(1.6,110,26,1.),.62,.9),(tambor(40,1.6,1.2),.64,.8),(rocas(.7,.5,2),.7,.5)),.3,2.6),
2:lambda:R(junta((rocas(.6,.7,3),0,.7),(tambor(50,1.5,1.3,0,.9),.38,1.),(granos(.9,80,180,1400,9,(.004,.02),4,[1,.4,.1]),.38,.9),(sub(1.2,70,34),.38,.6)),.25,1.8),
3:lambda:R(junta((lp(arena(.9,5),8500),0,1.),(arena(.7,6),.45,.8),(granos(.8,300,2600,9000,4,(.0006,.002),7,[1,.3,.05]),.55,.5),(C(hz('A5'),1.4,.2,.1,'e'),.5,.16)),.2,1.6),
4:lambda:R(junta((lp(chispazo(.22,8,140),7000),0,.6),(trueno(1.5,1.2,9),.16,1.5),(lp(chispazo(.5,10,110),6500),.18,.6),(C(hz('E7'),.8,0,1.,'v'),.17,.18)),.3,2.4),
5:lambda:R(junta((nube(1.1,420,2100,1.,11,[0,1,.4,.1]),0,1.),(nube(.9,1900,500,.8,12,[0,1,.2]),.42,.8),(C(hz('B5'),1.8,-.3,.1,'v'),.3,.16),(C(hz('E6'),1.6,.3,.1,'v'),.42,.12)),.4,3.),
6:lambda:R(junta((yunque(.30,2.4),0,.6),(C(hz('D3'),2.6,0,1.),0,.9),(C(hz('A3'),2.2,.4,.6),.22,.5),(C(hz('D4'),2.,-.4,.5),.44,.38),(sub(1.,72,48,.6),0,.6)),.45,3.6),
7:lambda:R(junta((fuego(1.3,1.2,13),0,1.),(fuego(.8,1.,14),.30,.8),(tambor(70,.7,.7),.30,.45),(granos(1.1,90,1500,7000,5,(.001,.004),15,[.2,1,.4,.1]),.1,.4)),.2,1.7),
8:lambda:R(junta((burbujas(.7,34,90,420,16),0,1.),(fuego(1.3,1.3,17),.30,.9),(sub(1.5,90,30),.34,.9),(rocas(.9,.8,18),.36,.7)),.25,2.),
9:lambda:R(junta((nube(.5,2600,300,1.,19,[0,1,.2]),0,.8),(fuego(.5,.5,20),.1,.4),(yunque(2.2,.6,.3),.34,.35),(yunque(2.5,.5,-.3),.44,.32),(nube(.7,400,1600,.7,21,[0,1,.1]),.42,.6)),.2,1.5),
10:lambda:R(junta((hielo(1.0,22),.12,1.),(hielo(.6,23),.42,.8),(granos(.25,120,2500,9000,20,(.002,.008),24,[1,.2]),.40,.8),(tambor(90,.5,.6,0,1.),.40,.4)),.35,2.6),
11:lambda:R(junta((sub(1.8,54,26,1.),0,.7),(burbujas(1.1,60,140,900,25),.05,.9),(agua(1.1,.9,26),.35,.7),(cadena(.7,27),.10,.6),(zumbido(1.5,[(0,92),(.7,61),(1.5,55)],2,3),.2,.16)),.45,3.4),
12:lambda:R(junta((susurro(1.2,28),0,1.),(viento_(1.6,300,900,29,1.),0,1.2),(C(hz('F#5'),2.2,.2,.05,'v'),.4,.16),(coro([hz('F#4')],.8,a=.4,r=.5,voc='u',seed=3),.2,.5)),.55,3.6),
13:lambda:R(junta((madera_cruje(.9,30,190),0,3.2),(hojas(1.0,31),.2,.8),(madera_cruje(.6,32,330),.4,2.2),(tambor(60,.8,.7,0,.3),.52,.5),(arpa(hz('D4'),1.6,.3),.5,.35)),.25,1.9),
14:lambda:R(junta((gota(300,.5),0,.6),(gota(420,.3),.14,.5),(gota(560,.3),.26,.5),(granos(1.0,60,1200,4200,20,(.003,.01),33,[.2,1,.4]),.3,.5),(C(hz('G5'),1.6,.3,.1,'e'),.36,.22),(C(hz('Db6'),1.6,-.3,.1,'e'),.44,.18)),.35,2.4),
15:lambda:R(junta((grunido(.75,92,34,.9),0,.9),(zumbido(1.15,[(0,330),(.25,520),(.7,560),(1.15,390)],5,2,(1,.5,.35,.2)),.42,.30),(zumbido(1.0,[(0,340),(.25,640),(.7,680),(1.0,470)],5,2,(1,.4,.2)),.62,.18)),.45,3.2),
16:lambda:R(junta((al_reves(susurro(1.0,35)),0,1.),(al_reves(tambor(48,.9,.9)),.0,.6),(sub(1.3,60,24),.88,.7),(susurro(.7,36),.8,.7)),.4,2.8),
17:lambda:R(junta(*[(C(hz(n),2.2,.5*(-1)**k,.1,'e'),.17*k,.5) for k,n in enumerate(('A5','F5','D5','Bb4'))],(coro([hz('D4'),hz('F4')],1.0,a=.5,r=.7,voc='u',seed=4),.2,.6),(gravedad(1.0,False,37),.6,.12)),.55,3.8),
18:lambda:R(junta((nube(.35,700,3000,1.,38,[0,1,.1]),0,.6),(tambor(140,.3,.5,-.3,1.),.22,.5),(chispazo(.18,39,120),.24,.5),(fuego(.4,.9,40),.42,.7),(hielo(.4,41),.62,.7),(solista([(0,'D5',.16),(.16,'C#5',.12),(.28,'D5',.4)],5000,5),.80,.4)),.25,1.8),
19:lambda:R(junta((metales(acorde('D3 A3 D4 F#4'),.9,a=.05,r=.7,fuerza=1.05,seed=2),0,.8),(coro(acorde('D4 F#4 A4'),.9,a=.08,r=.8,seed=5),0,.9),(C(hz('D6'),2.,0,.2,'e'),.05,.3),(tambor(48,1.4,1.),0,.6)),.45,3.2),
20:lambda:R(junta(*[(cristal_magico(hz(n),1.8,-.6+.2*k),.055*k,.42) for k,n in enumerate(('D5','E5','F#5','A5','B5','D6','F#6'))],(nube(.6,1500,8000,.5,42,[0,1,.1]),0,.4)),.4,2.8),
21:lambda:R(junta((metales([hz('D2'),hz('A2')],1.1,a=.10,r=.5,fuerza=.7,seed=3),0,1.),(C(hz('D4'),2.2,.3,.6),.55,.35),(viento_(1.6,200,700,43,1.),0,.8)),.5,3.6),
22:lambda:R(junta((tictac(.75,.125,44),0,1.),(al_reves(C(hz('E5'),.8,0,.3)),.1,.6),(C(hz('E4'),2.4,0,.8),.88,.7),(gravedad(.7,True,45),.2,.18)),.35,2.6),
23:lambda:R(junta((nube(.16,900,4500,1.,46,[0,1,.1]),0,.6),(puntada(),.16,.9),(puntada(),.30,.9),(puntada(),.44,.9),(hilo_salta('A3'),.62,.9),(hilo_salta('E4'),.68,.7),(C(hz('A6'),.9,.3,.5,'v'),.02,.22)),.25,1.8),
24:lambda:R(junta(*[(hueso(1500-90*k,.5*(-1)**k),.07*k+.012*k*k*.3,.7) for k in range(6)],(C(hz('D6'),1.2,-.3,.3,'e'),.62,.45),(C(hz('F#6'),1.2,.3,.3,'e'),.72,.45),(C(hz('A6'),1.6,0,.3,'e'),.82,.5)),.25,1.8),
25:lambda:R(junta((huesos(.7,26,47),0,.9),*[(hueso(f,p),.62+.085*k,.95) for k,(f,p) in enumerate(((620,-.4),(780,.4),(930,-.2),(1240,.2),(1560,0.)))],(tambor(66,.8,.8),.62,.5)),.3,2.),
26:lambda:R(junta((C(hz('D2'),4.,0,1.),0,1.2),(C(hz('Ab2'),3.4,.2,.5),.02,.5),(coro([hz('D3'),hz('A3')],1.2,a=.5,r=.8,voc='o',seed=6),.15,.8),(sub(1.8,60,36,.7),0,.6)),.55,4.2),
27:lambda:R(junta((nube(.28,1200,6500,1.,48,[0,1,.05]),0,.7),(yunque(3.1,.7,.2),.18,.30),(agua(.6,.7,49),.24,.8),(burbujas(.5,40,200,900,50),.3,.6),(cuerdas([hz('D5'),hz('Eb5')],.35,a=.02,r=.35,brillo=6000,trem=14,seed=7),.2,.35)),.3,2.2),
28:lambda:R(junta((yunque(.95,2.4),0,1.1),(yunque(.95,1.8,.2),.50,.8),(tambor(62,1.,1.,0,.9),0,.6),(granos(.8,140,2600,9000,7,(.001,.004),51,[1,.5,.1]),.02,.5)),.3,2.4),
29:lambda:R(junta((tictac(.45,.056,52),0,.9),(nube(.4,500,2600,1.,53,[0,1,.2]),.36,.5),(yunque(1.7,.5,-.2),.42,.4),(zumbido(.7,[(0,180),(.5,520),(.7,560)],9,6,(1,.6,.5,.4,.3)),.40,.18),(tambor(110,.4,.8,0,1.),.42,.6)),.2,1.5),
30:lambda:R(junta((pluma(.55,11,1.,54),0,1.),(cristal_magico(hz('D5'),1.8,-.3),.48,.45),(cristal_magico(hz('A5'),1.8,.3),.56,.40),(arpa(hz('D4'),1.8,.6),.48,.5),(arpa(hz('A4'),1.8,.6),.54,.4),(coro(acorde('D4 A4'),.6,a=.1,r=.7,seed=8),.46,.5)),.4,2.8),
31:lambda:R(junta((al_reves(tambor(46,.55,1.)),0,.7),(yunque(.55,1.8),.52,.8),(nube(.4,5200,240,1.2,55,[1,.4,0]),.50,.9),(grunido(1.3,38,56),.50,1.1),(sub(1.6,96,24,1.),.52,1.),(cadena(.6,57),.8,.5)),.3,2.6),
32:lambda:R(junta((borrar(.9,3.4,58),0,1.2),(nube(.9,800,5600,.8,59,[0,.5,1.]),.3,.6),(st(np.zeros(int(.12*SR))),1.1,0),(sub(1.,50,22,.8),1.24,.8),(al_reves(susurro(.6,60)),.55,.6)),.15,1.2),
33:lambda:R(junta((nube(.7,5200,900,.9,61,[0,.4,1.]),0,.5),(cristal_magico(hz('D6'),2.6),.62,.55),(cristal_magico(hz('A6'),2.4,.4),.68,.38),(cristal_magico(hz('F#6'),2.4,-.4),.74,.38),(sub(1.5,100,34),.62,.6),(coro(acorde('D4 A4 E5'),.8,a=.2,r=.9,voc='a',seed=9),.6,.5)),.5,3.6)}
B={'golpe-1':lambda:junta((tambor(120,.25,.9,0,1.3),0,1.),(nube(.12,2600,500,1.,71,[1,.2]),0,.5)),'golpe-2':lambda:junta((tambor(105,.28,1.,0,1.3),0,1.),(nube(.12,2200,420,1.,72,[1,.2]),0,.5)),'golpe-fuerte':lambda:R(junta((tambor(66,.8,1.3,0,1.2),0,1.),(sub(.7,90,36),0,.7),(granos(.3,120,300,2200,6,(.002,.008),73,[1,.2]),0,.6)),.2,1.4),'guardia':lambda:R(junta((yunque(1.3,.5),0,.5),(tambor(150,.2,.8,0,1.4),0,.8)),.15,1.),'guardia-perfecta':lambda:R(junta((yunque(1.8,1.2),0,.6),(C(hz('A6'),1.4,0,.6,'v'),0,.5),(tambor(130,.25,.9,0,1.),0,.6)),.35,2.2),'esquive':lambda:nube(.34,520,2600,1.,74,[0,1,.1]),'agarre':lambda:junta((papel(.22,1.,75),0,.7),(tambor(95,.3,.8,0,.9),.10,.8)),'caida':lambda:R(junta((tambor(54,.8,1.1,0,.8),0,1.),(papel(.35,.7,76),.03,.4),(arena(.4,77),.04,.3)),.2,1.4),'choque-de-magias':lambda:R(junta((sub(1.4,130,30),0,.9),(trueno(1.4,1.,78),0,.7),(chispazo(.4,79,130),0,.6),(yunque(.6,1.4),0,.35)),.35,2.6),'ruptura':lambda:R(junta((rasgar(1.1,1.2,80),0,1.),(sub(2.6,110,24,1.1),.35,1.),(tambor(38,2.4,1.3),.35,1.),(coro(acorde('D3 A3 D4 F4'),.9,a=.05,r=1.,seed=11),.35,.7)),.4,3.4),'sello-listo':lambda:R(junta(*[(C(hz(n),1.6,0,.2,'e'),.05*k,.5) for k,n in enumerate(('D5','A5','D6'))]),.4,2.6),'trazo-del-sello':lambda:junta((pluma(1.3,3,1.,81),0,1.),(C(hz('D5'),1.6,0,.05,'v'),.0,.15)),'forma-plena':lambda:R(junta((gravedad(1.2,True,82),0,.6),(tambor(40,2.4,1.3),1.05,1.),(metales(acorde('D2 A2 D3 F3'),.8,a=.02,r=.8,fuerza=1.1,seed=12),1.05,.7),(coro(acorde('D3 A3 D4 F4 A4'),.8,a=.04,r=1.,seed=13),1.05,.8),(riser(1.05,120,2400),0,.3)),.4,3.4),'victoria':lambda:R(junta((metales(acorde('D3 A3 D4 F#4'),.35,a=.02,r=.2,fuerza=.95,seed=14),0,.8),(metales(acorde('G3 B3 D4 G4'),.35,a=.02,r=.2,fuerza=1.,seed=15),.42,.8),(metales(acorde('D3 A3 D4 F#4 A4'),1.2,a=.02,r=1.,fuerza=1.1,seed=16),.84,.9),(coro(acorde('D4 F#4 A4 D5'),1.2,a=.05,r=1.1,seed=17),.84,.9),(tambor(44,2.,1.1),.84,.8)),.4,3.2),'ko':lambda:R(junta((tambor(42,2.,1.3),0,1.),(sub(2.4,96,22),0,1.),(C(hz('D2'),3.4,0,.8),.05,.6)),.45,3.6),'cuenta':lambda:R(junta((tambor(60,.8,1.,0,.9),0,1.),(yunque(.5,.8),0,.2)),.3,2.2)}
DU=dict(zip(range(1,34),(2.3,1.9,1.7,2.0,2.1,2.8,1.7,2.1,1.6,1.8,2.4,2.4,1.8,1.9,2.4,2.0,2.6,1.7,2.3,2.0,2.4,2.4,1.6,1.9,1.8,3.0,1.8,2.2,1.4,2.2,2.3,2.0,2.8)))
if __name__=='__main__':
    os.makedirs(D+'magias',exist_ok=True); os.makedirs(D+'pelea',exist_ok=True); quita=str.maketrans('áéíóúñ ','aeioun-'); tot=[]; 
    for m in M: x=fin(F[m['n']](),DU[m['n']]); sf.write(D+'magias/%02d-%s.wav'%(m['n'],m['nombre'].lower().translate(quita)),x,SR,subtype='PCM_16'); tot.append(x); tot.append(np.zeros((int(.35*SR),2)))
    np.save('/tmp/firmas.npy',np.concatenate(tot).astype(np.float32)); 
    for n,f in B.items(): x=f(); y=np.sqrt((x**2).mean(1)); k=np.nonzero(y>.004*y.max())[0]; sf.write(D+'pelea/'+n+'.wav',fin(x,min(3.,(k[-1]+1)/SR+.05)),SR,subtype='PCM_16')
    print(len(F),'magias',len(B),'golpes', '%.0f s'%(sum(len(x) for x in tot)/SR))
    import scipy.signal as S; bad=[]
    for m,x in zip(M,tot[::2]): f,P_=S.welch(x.mean(1),SR,nperseg=4096); c=(f*P_).sum()/P_.sum(); print('%s %.1fs %.0fHz rms%.0f'%(m['nombre'],len(x)/SR,c,20*np.log10(np.sqrt((x**2).mean()))),end=' | ')
