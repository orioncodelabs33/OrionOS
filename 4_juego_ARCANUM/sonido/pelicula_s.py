"""Musica y efectos de la pelicula, sobre el mismo reloj que la imagen (film/tiempos.py)."""
import sys; sys.path[:0]=['/orion/juego/sonido','/orion/juego/film']
from sfx import *; import tiempos as TP, soundfile as sf, time
DUR=TP.DUR; T0=time.time()
class Bus:
    def __init__(s): s.b=np.zeros((int((DUR+6)*SR),2))
    def __call__(s,x,t,g=1.):
        i=int(t*SR); x=st(x)
        if i<0: x=x[-i:]; i=0
        n=min(len(x),len(s.b)-i)
        if n>0: s.b[i:i+n]+=x[:n]*g
MU,CO,PE,FX,FL=Bus(),Bus(),Bus(),Bus(),Bus()   # musica, coro, percusion, efectos secos, efectos con sala grande
A=acorde
def cu(ac,t,d,g=1.,**k): MU(cuerdas(A(ac) if isinstance(ac,str) else ac,d,**k),t,g)
def co(ac,t,d,g=1.,**k): CO(coro(A(ac) if isinstance(ac,str) else ac,d,**k),t,g)
def me(ac,t,d,g=1.,**k): MU(metales(A(ac) if isinstance(ac,str) else ac,d,**k),t,g)
def ar(n,t,g=.5,**k): MU(arpa(hz(n),**k),t,g)
def ca(n,t,g=.4,**k): MU(campana(hz(n) if isinstance(n,str) else n,**k),t,g)
def pi_(n,t,g=.5,**k): MU(piano(hz(n),**k),t,g)
def ta(t,g=1.,f=50,**k): PE(tambor(f,**k),t,g)
# ================= A. hoja en blanco (0-10.7)
FX(llama_enciende(),.86,.75); FX(crepita(8.5,.22,3),1.3,.8); FX(viento_(10.4,140,420,5,.30),.2,.6)
FX(papel(3.7,.55,7,[.2,.9,1,.8,.5,.9,.3]),1.9,.75); FX(nube(1.8,300,900,.10,4),6.2,.8); FX(gota(560,1.),9.29,.75); FL(gota(420,1.4),9.30,.45); FL(sub(2.2,64,34,.6),9.30,.55); FX(gota(980,.2),9.52,.16); FX(gota(1250,.1),9.63,.10)
MU(st(np.sin(2*np.pi*36.7*np.arange(int(10.5*SR))/SR)*forma(int(10.5*SR),3.5,1.5))*.10,1.0,1.)
cu('D5 A5',1.6,8.4,.11,a=3.5,r=2.2,brillo=5200,voces=5,vib=.003); cu('D3 A3',4.2,6.2,.10,a=3.,r=1.8,brillo=900)
for n,t,g in(('D4',2.05,.42),('A4',3.35,.36),('F4',4.60,.32),('E4',5.85,.30),('C4',7.10,.26),('D4',8.35,.22)): pi_(n,t,g,d=4.5,fza=.32)
# ================= B. kaelum y nexaria (10.7-18)
for a,t,d,g in(('D3 A3 D4 F4',10.70,2.1,.17),('Bb2 F3 D4 A4',12.75,1.2,.17),('F2 C3 A3 F4',13.90,1.3,.18),('G2 D3 Bb3 G4',15.05,1.2,.19),('C3 G3 E4 C5',16.15,.1,.0)): cu(a,t,d,g,a=.8,r=1.3,brillo=2400)
cu('F2 C3 A3 C4 F4 A4',16.18,1.6,.24,a=.35,r=1.6,brillo=3800); co('F3 A3 C4 F4',16.18,1.5,.24,a=.5,r=1.7,voc='o',hasta='a'); [ca(n,16.22+.085*k,.20,d=3.2,tipo='e') for k,n in enumerate(('F5','A5','C6','F6','A6','C7'))]
for k in range(24): ar(('D4','F4','A4','D5','E5','A4','F4','D5')[k%8] if k<8 else ('Bb3','D4','F4','A4','D5','F4','A4','F5')[k%8] if k<14 else ('G3','Bb3','D4','G4','Bb4','D5','G4','D5')[k%8],13.62+.103*k,.20+.004*k,d=2.,p=.5*math.sin(k*.9))
FX(pluma(1.75,8,.55,8),10.76,.72); FX(pluma(2.60,9.5,.60,9),13.48,.72); FX(granos(1.3,60,3800,9800,22,(.004,.02),44,[.2,1,.5]),16.12,.28); [FX(nube(.4,900,2600,.10,k),t,.8) for k,t in enumerate((12.55,16.02))]
# ================= C. los 32 trazos y la magia (18-23.3)
ESC32=[]; esc=[0,2,3,5,7,9,10]; 
for k in range(32): o,g=divmod(k,7); ESC32.append(50+12*o*1+esc[g]) if False else ESC32.append(50+int([0,3,5,7,10][k%5]+12*(k//5)))
for k in range(32): n=ESC32[k]; n=n-12*max(0,(n-98)//12+1) if n>98 else n; t=18.16+2.60*k/32; ar(n,t,.30,d=2.4,p=.7*math.sin(k*.55)); ca(hz(n+12 if n<84 else n),t,.085,d=1.8,tipo='e',p=-.7*math.sin(k*.55)); FX(nube(.14,1800,5200,.10,k),t,.55)
cu('G2 D3 Bb3 F4 A4',18.0,2.9,.17,a=1.2,r=.8,brillo=2800); cu('Bb2 F3 D4 F4 C5',21.10,1.9,.24,a=.7,r=.9,brillo=4200,sw=[.6,1.,1.]); co('Bb3 D4 F4 C5',21.12,1.8,.30,a=.8,r=1.1,voc='u',hasta='a',sw=[.5,1.,1.])
for k in range(32): t=21.15+1.40*k/32; FX(nube(.34,300+40*k,1800+90*k,.30,k+50,[0,1,.5,.1,0]),t,.42); ca(hz(ESC32[31-k]%12+72+12*(k%2)),t,.055,d=1.4,tipo='v',p=.8*math.sin(k)) 
FL(sub(1.6,80,40,.5),22.55,.35)
# ================= D. las diez casas (23.4-33)
TK=[23.42,24.50,25.38,26.20,27.02,28.10,29.16,30.02,30.86,31.80]; AC=['D2 D3 A3 D4','C#3 A3 E4 G4','Bb2 F3 D4 Bb4','G2 D3 Bb3 D4','C3 G3 E4 G4','Eb2 Bb2 Gb3 Bb3','F2 C3 A3 F4 C5','D2 A3 C4 F4','G2 D3 Bb3 G4','A2 E3 C#4 A4']
for k,(t,a) in enumerate(zip(TK,AC)):
    d=(TK[k+1] if k<9 else 32.95)-t; cu(a,t-.05,d-.05,.20+.006*k,a=.16,r=.55,brillo=3000,trem=(11.5 if k in(1,5,8) else 0)); ta(t,.52,46,d=1.7,parche=.4); me(a.split()[0]+' '+a.split()[1],t,d*.75,.13,a=.06,r=.4,fuerza=.75)
FX(rocas(1.1,.9,3),23.40,.62); [FX(hueso(260+60*k,(-1)**k*.4),23.6+.11*k,.20) for k in range(5)]
FL(trueno(2.4,1.,5),24.50,.62); [FX(chispazo(.24,k+3,100),24.50+x,.50) for k,x in enumerate((.02,.34,.62))]
FX(fuego(1.4,1.1,6),25.34,.85); FX(agua(1.2,1.,7),26.18,.60); FX(burbujas(1.0,40,300,1900,8),26.3,.30); FX(madera_cruje(.9,9,240),27.0,1.6); FX(hojas(1.0,10),27.05,.34); FX(madera_cruje(.8,12,330),27.3,1.1)
FX(al_reves(susurro(1.1,11)),28.0,.60); FX(susurro(1.0,12),28.2,.55); FL(grunido(1.0,46,3,.5),28.1,.22)
co('F4 A4 C5 F5',29.12,.75,.34,a=.12,r=.9,voc='a'); [ca(n,29.16+.055*k,.16,d=2.4,tipo='e') for k,n in enumerate(('F5','A5','C6','F6','A6'))]
FX(tictac(.9,.122,5),30.0,.36); FX(yunque(1.9,.7,.2),30.05,.10); FX(huesos(.85,20,6),30.84,.42); FL(yunque(.92,2.0,.1),32.06,.46); FL(yunque(.92,1.6,-.1),32.68,.36); FX(granos(.9,130,2600,9000,7,(.001,.004),7,[1,.5,.1]),32.08,.30)
# ================= E. la vida plana (33-40): vals de juguete
bt=.438; ACE=[('F2','A3','C4'),('C3','G3','Bb3'),('D3','F3','A3'),('Bb2','F3','D4'),('F2','A3','C4')]; ME=['A4','C5','F5','E5','D5','C5','D5','Bb4','A4','C5','A4','F4','G4','E4','F4']
for c in range(5):
    t=33.22+c*3*bt; b,x,y=ACE[c]; MU(pizz(hz(b),-.2,.8),t,.62); [MU(pizz(hz(x),.25),t+q*bt,.36) or MU(pizz(hz(y),.35),t+q*bt,.36) for q in(1,2)]
    for q in range(3): n=ME[c*3+q]; ca(n,t+q*bt,.15,d=1.5,tipo='e',p=.3); MU(pizz(hz(n)*2,-.4,.4),t+q*bt+bt/2,.12) if q!=1 else None
MU(solista([(0,'C5',.8),(.876,'A4',.42),(1.314,'Bb4',.85),(2.19,'G4',.42),(2.628,'A4',1.25),(3.94,'D5',.85),(4.82,'C5',.42),(5.26,'A4',1.1)],5200,3,.005,.25),33.22,.20)
for k in range(26): FX(pluma(.05,20,.5,k+60),33.4+k*.235,.16)
cu('F3 C4',38.4,1.2,.07,a=.8,r=.7,brillo=1800); [ca(n,39.35+.12*k,.10,d=2.,tipo='e') for k,n in enumerate(('E5','Eb5'))]
# ================= F. los dos errores (40-51.2)
MU(solista([(0,'D3',1.2),(1.25,'Eb3',.75),(2.05,'C3',.55)],1800,8,.006,-.1),40.25,.42); FX(pluma(2.15,4.5,.75,12),40.26,.72)
FX(tachar(.80,13),42.84,.62); cu([hz('D3'),hz('Eb3'),hz('A3'),hz('Bb3'),hz('E4'),hz('F4')],42.82,.72,.30,a=.02,r=.25,brillo=4200,trem=15); ta(42.9,.7,44); ta(43.60,.95,40)
FX(pluma(1.45,3.4,.80,14,True),44.18,.80); pi_('A2',44.05,.34,d=4.,fza=.3); pi_('Eb3',45.2,.22,d=3.5,fza=.25)
n=int(5.4*SR); MU(st(np.sin(2*np.pi*34*np.arange(n)/SR+.7*np.sin(2*np.pi*.6*np.arange(n)/SR))*forma(n,2.5,.6))*.16,45.8,1.); co([hz('D3'),hz('Eb3'),hz('A3')],46.2,3.1,.20,a=2.3,r=.5,voc='u',hasta='o',sw=[.3,.6,1.]); cu([hz('Ab4'),hz('A4'),hz('Bb4')],47.2,1.8,.10,a=1.5,r=.2,brillo=4800,trem=13,sw=[.2,.6,1.]); FX(madera_cruje(1.6,21,120),46.4,2.0); FX(madera_cruje(1.4,22,95),47.7,2.0); FX(papel(1.6,.35,23),46.1,.6)
FL(sub(3.2,60,25,1.),49.0,.60); ta(49.02,1.,36,d=3.); FL(grunido(2.5,38,24),49.02,.46); me('D1 D2 Eb2',49.02,1.9,.40,a=.03,r=.9,fuerza=1.,sw=[1,.8,.9,.5]); FL(grunido(.7,34,26),50.02,.35)
FX(al_reves(papel(.5,.5,25)),50.85,.5)
# ================= G. la magia crece y la hoja se rasga (51.3-62.5)
ost=[('D3','A3','D4','A3'),('Bb2','F3','D4','F3'),('G2','D3','Bb3','D3'),('A2','E3','C#4','E3')]; st8=.206
for k in range(31):
    t=51.40+k*st8; q=min(3,int((t-51.4)/1.62)); f=hz(ost[q][k%4]); g=.12+.0068*k; x=cuerdas([f,f*2],.11,a=.012,r=.10,brillo=1500+90*k,voces=4,vib=0); MU(x,t,g*1.5); ta(t,.14+.012*k,58,d=.5,parche=.8) if k%2==0 else None
for t,a,d,g in((51.4,'D2 A2 F3',1.6,.10),(53.0,'Bb1 F2 D3',1.6,.13),(54.62,'G2 D3 Bb3',1.0,.16)): me(a,t,d,g,a=.5,r=.3,fuerza=.8,sw=[.5,1.])
for k in range(10): t=51.35+.24*k; FX((rocas(.8,.5,k),trueno(1.4,.6,k)*.8,fuego(1.1,.7,k),agua(.9,.6,k)*.7,madera_cruje(.7,k,260)*1.6,susurro(.9,k)*.8,campana(hz('F6'),1.5,0,.2,'e')*.4,tictac(.8,.12,k)*.5,huesos(.7,16,k)*.6,yunque(1.,1.1)*.45)[k],t,.42)
co('D4 F4 A4 D5',53.4,2.1,.26,a=1.5,r=.2,voc='o',hasta='a',sw=[.3,1.])
for k,(t,g) in enumerate(((55.62,1.),(55.97,.62),(56.24,.70),(56.84,.70),(57.42,1.))): ta(t,.95*g,48,d=1.8); FL(sub(1.2,90,38,.7),t,.55*g); FX(chispazo(.35,k+40,120),t,.42*g); FX(hp(nube(.5,5200,400,1.,k+7,[1,.4,.1,0]),200),t,.42*g); FL(yunque(.7+.13*k,1.2,(-1)**k*.4),t,.16*g); me('D2 A2' if k%2 else 'Eb2 Bb2',t,.30,.24*g,a=.02,r=.25,fuerza=1.1)
FL(rasgar(.85,1.,51),57.70,.72); FL(sub(2.,66,30,.8),57.74,.65); cu([hz('D3'),hz('Eb3'),hz('G#3'),hz('A3'),hz('D4'),hz('Eb4')],57.72,1.5,.26,a=.03,r=1.2,brillo=3600,trem=12,sw=[1,.7,.4]); FL(rasgar(.95,.9,52),58.86,.62); ta(57.74,.9,40,d=2.6)
MU(solista([(0,'A3',.75),(.78,'G3',.50),(1.30,'F3',.55),(1.88,'E3',.80)],2100,9,.007,-.1),60.42,.46); cu('D3 F3 A3',60.3,1.6,.10,a=.7,r=.5,brillo=1500)
for k in range(10): FX(puntada(),60.5+.10*k,.42); FX(hilo_salta(300+45*k),61.70+.045*abs(k-4.5),.36)
FL(rasgar(.75,1.,53),61.72,.62); FL(sub(1.5,70,34,.7),61.76,.55)
# ================= H. el decreto (62.6-70.7)
for a,t,d,g in(('D2 A2 D3 F3 A3',62.70,1.25,.20),('F2 C3 F3 A3 C4',64.05,1.05,.21),('G2 D3 G3 Bb3 D4',65.20,1.05,.22),('Bb2 F3 Bb3 D4 F4',66.35,1.15,.23),('A2 E3 A3 C#4 E4',67.60,1.35,.25)): cu(a,t,d,g,a=.35,r=.7,brillo=2600); me(' '.join(a.split()[1:4]),t,d*.95,.15,a=.18,r=.45,fuerza=.72)
FX(pluma(4.7,8.5,.55,31),62.85,.62); FX(pluma(.7,7,.7,32),67.25,.70); [FX(gota(260+30*k,.6),67.93+.24*k*.9,.16) for k in range(4)]; FX(al_reves(tambor(60,.9,.6)),68.30,.20)
FL(sello_(),69.16,.95); FL(sub(3.,72,27,1.),69.16,.80); ta(69.16,1.15,42,d=3.2); cu('D2 A2 D3 F#3 A3 D4 F#4 A4',69.14,1.25,.40,a=.03,r=1.4,brillo=5200); co('D3 A3 D4 F#4 A4 D5',69.16,1.2,.55,a=.06,r=1.6,voc='a'); me('D2 A2 D3 F#3 A3',69.16,1.1,.42,a=.03,r=.8,fuerza=1.05,sw=[1,.75,.8]); ca('D3',69.16,.42,d=5.5); [ca(n,69.22+.06*k,.13,d=2.8,tipo='e') for k,n in enumerate(('D5','F#5','A5','D6','F#6','A6'))]
# ================= I. gravedad contra tormenta (70.9-78.2)
FX(gravedad(2.0,False,61),70.95,.62); FX(gravedad(2.1,True,62),72.6,.70); [FX(chispazo(.42,70+k,90+9*k),71.25+.40*k,.30+.018*k) for k in range(9)]; FX(rocas(2.6,.5,63),71.8,.42)
for k in range(28): t=70.95+k*.1315; g=.16+.018*k; f=hz(('D3','F3','A3','D4')[k%4] if k<14 else ('D3','Ab3','B3','F4')[k%4]); MU(cuerdas([f,f*2],.075,a=.01,r=.07,brillo=2000+110*k,voces=4,vib=0),t,g*1.3); ta(t,(.62 if k%4==0 else .24)*(.45+.022*k),54,d=.7,parche=.8)
me('D2 A2 D3',72.9,1.7,.30,a=1.3,r=.05,fuerza=1.05,sw=[.2,.5,1.]); co('D4 F4 Ab4 D5',73.0,1.6,.40,a=1.3,r=.05,voc='o',hasta='a',sw=[.2,.5,1.]); FX(riser(1.6,120,2600),73.02,.30)
FL(tambor(44,3.,1.2),74.62,1.); FL(sub(2.6,96,28,1.),74.62,.95); FL(trueno(2.6,1.,64),74.62,.70); FL(yunque(.5,2.4),74.62,.26); FX(chispazo(.6,65,130),74.62,.55)
FX(madera_cruje(1.0,66,300),75.12,1.3); FX(granos(1.1,40,700,4200,10,(.001,.006),67,[.2,.5,1.]),75.05,.50); cu([hz('D5'),hz('Eb5'),hz('A5')],75.1,1.0,.10,a=.8,r=.02,brillo=6500,trem=14,sw=[.1,.5,1.])
FL(rasgar(2.0,1.25,68),76.14,1.); FL(sub(4.,110,24,1.1),76.16,1.05); FL(tambor(38,3.6,1.3),76.16,1.15); FL(trueno(3.4,1.,69),76.18,.75); cu('D2 D3 A3 E4 F4 A4 D5',76.15,1.8,.46,a=.02,r=.5,brillo=6000,sw=[1,.7,1.]); co('D3 A3 D4 E4 F4 A4 D5',76.16,1.85,.70,a=.04,r=.5,voc='a',sw=[1,.8,1.]); me('D1 D2 A2 D3 F3',76.16,1.7,.50,a=.02,r=.5,fuerza=1.15,sw=[1,.7,1.]); FX(papel(1.8,.8,70,[1,.6,.4]),76.3,.55); FX(riser(1.35,200,5200),76.78,.42); FX(nube(1.4,300,7000,.8,71,[0,.4,1.]),76.76,.42)
# ================= J. las torres (78.2-83.4)
cu('Bb3 F4 C5 E5',78.2,3.1,.17,a=1.2,r=1.2,brillo=5600,voces=6); co('Bb3 F4 A4 E5',78.4,2.9,.28,a=1.3,r=1.1,voc='u'); [ca(n,78.5+.62*k,.14,d=3.6,tipo='e') for k,n in enumerate(('E6','C6','F6','A5','E6'))]
FL(rocas(2.9,1.1,72),81.25,.72); FL(rocas(2.2,.9,73),82.0,.62); n=int(2.6*SR); PE(st(np.sin(2*np.pi*31*np.arange(n)/SR+.5*np.sin(2*np.pi*7*np.arange(n)/SR)))*forma(n,.8,.7)[:,None]*.36,81.2,1.)
for k,(a,t) in enumerate((('Bb1 F2 Bb2 D3',81.62),('C2 G2 C3 E3',82.05),('D2 A2 D3 F3',82.48),('F2 C3 F3 A3 C4',82.90))): me(a,t,.55 if k<3 else .9,.36+.05*k,a=.05,r=.4,fuerza=.95+.05*k); ta(t,.75+.08*k,46,d=1.8); cu(' '.join(x[:-1]+str(int(x[-1])+1) for x in a.split()),t,.5 if k<3 else .9,.24+.03*k,a=.05,r=.5,brillo=4600)
co('F3 A3 C4 F4 A4',82.88,.75,.50,a=.10,r=.9,voc='a')
# ================= K. los cuerpos, peso
FX(nube(.95,2600,260,.7,74,[0,.3,1.]),83.70,.62); FX(gravedad(1.0,False,75),83.66,.40); FL(tambor(34,4.,1.35),84.62,1.25); FL(sub(4.2,120,22,1.2),84.62,1.10); FL(rocas(1.9,1.2,76),84.62,.80); FX(granos(1.3,90,300,2600,7,(.003,.012),77,[1,.4,.1]),84.64,.62); me('D1 A1 D2',84.62,.9,.40,a=.01,r=.8,fuerza=1.1,sw=[1,.5,.3])
# ================= L. el miedo, profundidad
FL(viento_(3.3,120,420,78,1.),85.35,1.05); n=int(3.*SR); MU(st(np.sin(2*np.pi*27.5*np.arange(n)/SR)*forma(n,1.2,1.))*.26,85.6,1.); co([hz('D3'),hz('Eb3'),hz('E3')],85.7,2.0,.17,a=1.2,r=.8,voc='u'); cu([hz('D6'),hz('Eb6')],85.7,2.2,.055,a=1.4,r=.5,brillo=7000,trem=9); FL(grunido(1.7,31,79,.5),86.66,.30); FL(sub(2.4,58,23,.8),86.76,.70); FX(al_reves(susurro(1.2,80)),86.5,.42); [pi_(n_,t,.26,d=4.,fza=.3) for n_,t in(('D2',85.62),('Ab1',86.78))]
# ================= M. kaelum cuenta (88.3-96.5)
for k in range(1,33): n=ESC32[k-1]; n=n-12*max(0,(n-98)//12+1) if n>98 else n; t=88.62+1.98*(k-1)/31; ca(hz(n+12 if n<84 else n),t,.17,d=2.2,tipo='e',p=.75*math.sin(k/33*6.28)); ar(n,t,.20,d=2.2,p=-.5*math.sin(k/33*6.28))
cu('D3 A3 F4',88.3,2.5,.12,a=1.2,r=.8,brillo=1900); cu('Bb2 F3 D4 A4',91.0,2.0,.19,a=.7,r=.6,brillo=3000,sw=[.5,1.,.7]); co('Bb3 D4 F4 A4',91.3,1.8,.26,a=.9,r=.6,voc='o',sw=[.4,1.,.5]); ca('D3',92.35,.34,d=4.)
FX(al_reves(campana(hz('D4'),1.4,0,.2)),93.0,.30); n=int(1.9*SR); MU(st(np.sin(2*np.pi*36.7*np.arange(n)/SR)*forma(n,.6,.2))*.12,93.3,1.); [FX(hueso(180,0)*.5,t,.5) for t in(93.62,94.30)]
FL(cristal_magico(hz('A6'),6.),95.05,.46); FL(cristal_magico(hz('E7'),5.,.3),95.07,.30); FL(cristal_magico(hz('D6'),5.,-.3),95.09,.34); FL(sub(3.4,84,30,1.),95.05,.55); ta(95.05,.85,40,d=3.); cu('D3 A3 E4 F#4 A4 D5',95.05,1.5,.26,a=.10,r=1.6,brillo=6000); co('D4 F#4 A4 E5',95.05,1.5,.46,a=.10,r=1.8,voc='a'); FX(granos(1.8,55,3200,9800,30,(.006,.03),81,[1,.6,.3,.1]),95.06,.30)
# ================= N. la estrella que entro
FL(nube(1.5,5200,700,1.,82,[0,.25,1.]),96.62,.72); FX(zumbido(1.45,[(0,1900),(1.45,320)]),96.62,.07); FX(granos(1.5,70,3000,9000,26,(.004,.02),83,[.2,.5,1.]),96.6,.34); cu('D4 A4 D5',96.6,1.4,.14,a=1.2,r=.05,brillo=5200,trem=12,sw=[.2,1.])
FL(tambor(46,3.,1.1),98.06,.95); FL(sub(3.,100,30,1.),98.06,.85); FL(hielo(1.4,84),98.06,.55); FL(cristal_magico(hz('D5'),4.5),98.07,.42); FL(cristal_magico(hz('F#5'),4.5,.3),98.12,.30); FL(cristal_magico(hz('A5'),4.5,-.3),98.17,.30); cu('D3 A3 D4 F#4 E5',98.06,1.0,.26,a=.05,r=.8,brillo=5200); co('D4 F#4 A4 D5',98.06,.9,.36,a=.06,r=.8,voc='a')
# ================= O. lo que borra
n=int(4.4*SR); MU(st(np.sin(2*np.pi*31*np.arange(n)/SR+.8*np.sin(2*np.pi*.4*np.arange(n)/SR))*forma(n,1.4,.5))*.20,99.45,1.); FX(borrar(1.6,1.66,85),100.75,1.10); FX(borrar(1.5,2.6,86),102.0,.85); FL(nube(2.6,700,5200,.55,87,[.1,.4,1.,.3]),101.2,.52); co([hz('C#3'),hz('D3'),hz('G#3')],99.7,3.3,.18,a=1.4,r=.4,voc='o',hasta='u'); cu([hz('B5'),hz('C6')],100.6,2.7,.055,a=1.5,r=.1,brillo=7500,trem=8,sw=[.3,1.,.6]); FX(al_reves(susurro(1.3,88)),101.9,.45); FL(sub(1.8,54,26,.8),103.0,.55); FX(al_reves(tambor(52,1.0,.7)),102.78,.34)
# ================= P. los treinta y tres (103.75-110.4)
for k,(a,t,d,m_) in enumerate((('D2 A2 D3 F3 A3 D4',103.78,.98,'F4 A4 D5'),('Bb1 F2 Bb2 D3 F3 Bb3',104.80,1.02,'D4 F4 Bb4'),('F2 C3 F3 A3 C4 F4',105.86,.80,'C4 F4 A4'),('C2 G2 C3 E3 G3 C4',106.70,.78,'E4 G4 C5'),('Bb1 F2 Bb2 D3 G3 Bb3',107.52,1.05,'D4 G4 Bb4'),('A1 E2 A2 D3 E3 A3',108.62,1.5,'D4 E4 A4'))):
    g=(1.,1.,.55,.60,.85,.62)[k]; cu(a,t,d,.40*g,a=.05,r=.6,brillo=5000); me(' '.join(a.split()[:4]),t,d*.95,.34*g,a=.04,r=.4,fuerza=1.02*g+.1); co(m_,t,d,.46*g,a=.10,r=.8,voc='a'); ta(t,1.05*g,42,d=2.4); PE(sub(1.4,76,34,.8),t,.55*g)
    for q in range(1,int(d/.17)): ta(t+q*.17,(.20+.12*(q%2==0))*g,58,d=.5,parche=.9) if k in(0,1,4) else None
MU(solista([(0,'D4',.52),(.52,'A4',.50),(1.02,'G4',.52),(1.54,'F4',.50),(2.08,'A4',.84),(2.92,'C5',.80),(3.74,'D5',.56),(4.30,'Bb4',.50),(4.84,'A4',1.5)],4200,12,.006,.0),103.78,.40); me('D4',103.78,.5,.22,fuerza=.9); me('A4',104.30,.48,.22,fuerza=.9); me('G4',104.80,.5,.22,fuerza=.9); me('F4',105.32,.5,.22,fuerza=.9)
[ca(n,105.94+.07*k,.20,d=3.4,tipo='e') for k,n in enumerate(('F5','A5','C6','E6','A6','C7'))]; FL(cristal_magico(hz('C6'),4.),105.92,.24); FX(fuego(1.6,.4,89),103.8,.30); FL(viento_(3.4,260,900,90,1.),107.2,.90); FX(papel(3.2,.55,91,[.1,.5,1.,.8,.2]),107.2,.55)
# ================= Q. elige tu trazo y logo
for k in range(33): n=ESC32[min(k,31)]+(2 if k==32 else 0); n=n-12*max(0,(n-98)//12+1) if n>98 else n; t=110.50+.030*k*1.02; ca(hz(n+12 if n<84 else n),t,.13,d=1.6,tipo='e',p=.8*math.sin(k/33*6.28))
n=int(1.9*SR); MU(st(np.sin(2*np.pi*36.7*np.arange(n)/SR)*forma(n,.9,.05))*.16,110.4,1.); FX(al_reves(campana(hz('D4'),1.2,0,.3)),111.12,.55); FX(al_reves(tambor(50,1.1,1.)),111.22,.55); FX(nube(1.0,260,6000,1.,92,[0,.2,1.]),111.34,.60)
L_=112.32; FL(tambor(36,4.5,1.4),L_,1.30); FL(tambor(58,3.,1.1),L_,.60); FL(sub(5.,118,24,1.2),L_,1.10); FL(yunque(.42,4.),L_,.30); FL(trueno(3.2,1.,93),L_,.42); FX(granos(2.2,70,2800,9800,26,(.005,.03),94,[1,.5,.2,.1]),L_+.02,.34)
cu('D2 A2 D3 A3 D4 F4 A4 D5',L_,3.0,.46,a=.02,r=2.6,brillo=5600,sw=[1,.75,.6,.5]); co('D3 A3 D4 F4 A4 D5',L_,2.9,.66,a=.04,r=2.6,voc='a',sw=[1,.8,.6]); me('D1 D2 A2 D3 F3 A3',L_,2.4,.52,a=.02,r=2.,fuerza=1.12,sw=[1,.7,.5]); ca('D3',L_,.60,d=6.); ca('D2',L_,.40,d=6.)
for k,(n,t) in enumerate((('D5',113.35),('A5',113.80),('G5',114.25),('F5',114.70),('E5',115.15),('D5',115.75))): ca(n,t,.24,d=3.6,tipo='e',p=.2*(-1)**k); pi_(n[:-1]+'4',t,.24,d=3.5,fza=.35)
cu('D3 A3 D4',115.2,1.6,.12,a=.9,r=1.4,brillo=2200)
print('instrumentos %.0f s'%(time.time()-T0))
np.save('/tmp/tallos.npy',np.stack([x.b[:int((DUR+6)*SR)].astype(np.float32) for x in(MU,CO,PE,FX,FL)]))
