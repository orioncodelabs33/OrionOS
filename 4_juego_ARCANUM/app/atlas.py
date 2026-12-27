"""Atlas de formas para particulas y calcos (8x8 celdas de 96), sellos y letras en campo de distancia, retratos."""
import sys; sys.argv=['x']; sys.path[:0]=['/orion/juego/datos']; import numpy as np,cv2,math,struct,json; import cairocffi as cairo; from hornea import astc,SAL,premul
C=96; TAU=2*math.pi; g=np.random.default_rng(3)
y,x=np.mgrid[0:C,0:C]; X=(x+.5)/C*2-1; Y_=(y+.5)/C*2-1; R=np.hypot(X,Y_); AN=np.arctan2(Y_,X); S=lambda a,b,v:(lambda t:t*t*(3-2*t))(np.clip((v-a)/(b-a),0,1))
def rv(o,s,M=C,an=1.6): r=np.random.default_rng(s); fx=np.fft.fftfreq(M)*M; k=np.hypot(fx[None],fx[:,None]); a=np.where((k>=o[0])&(k<o[1]),1/np.maximum(k,1)**an,0); z=np.real(np.fft.ifft2(np.fft.fft2(r.normal(size=(M,M)))*a)); return (z-z.mean())/z.std()
def dib(fn,gros=0):
    s=cairo.ImageSurface(cairo.FORMAT_ARGB32,C*2,C*2); c=cairo.Context(s); c.scale(C,C); c.translate(1,1); c.set_source_rgb(1,1,1); c.set_line_width(.06); c.set_line_cap(cairo.LINE_CAP_ROUND); c.set_line_join(cairo.LINE_JOIN_ROUND); fn(c); a=np.frombuffer(bytes(s.get_data()),np.uint8).reshape(C*2,C*2,4).astype(np.float32)/255; a=cv2.resize(a,(C,C),interpolation=cv2.INTER_AREA); al=a[...,3]; rgb=a[...,2::-1]/np.maximum(al[...,None],1e-3); return rgb.mean(-1),al
L=[]
def pon(al,to=None): L.append((np.ones((C,C)) if to is None else np.clip(to,0,1),np.clip(al,0,1)))
def poli(c,P,f=True): c.move_to(*P[0]); [c.line_to(*p) for p in P[1:]]; c.close_path(); c.fill() if f else c.stroke()
pon(np.maximum(1-R*R,0)**2)                                             #0 punto suave
pon(np.maximum(1-(X/.16)**2-(Y_)**2,0)**1.2)                            #1 raya
pon(np.clip(np.maximum(0,1-np.abs(X*Y_)*90)*np.maximum(1-R,0)**1.5+np.exp(-R*R*30),0,1)) #2 destello de 4 puntas
pon(np.exp(-((R-.90)/.035)**2))                                         #3 anillo fino
pon(np.exp(-((R-.80)/.085)**2)*.8+S(.15,.85,R)*S(1,.86,R)*.35)          #4 anillo de choque
pon(S(.03,.0,np.abs(np.hypot(X,Y_+.55)-1.2)-.10*np.maximum(1-(X/.98)**2,0))*(np.abs(X)<.98)) #5 media luna
P=lambda *a:a
def gota(c,w=.42): c.move_to(0,-.9); c.curve_to(w*1.5,-.1,w*1.3,.8,0,.85); c.curve_to(-w*1.3,.8,-w*1.5,-.1,0,-.9); c.fill()
t_,a_=dib(lambda c:gota(c,.38)); pon(a_*(1-.35*S(.05,.0,np.abs(X))),.75+.25*S(-1,1,Y_)) #6 petalo
def hoja(c): c.move_to(0,-.92); c.curve_to(.62,-.4,.5,.45,0,.92); c.curve_to(-.5,.45,-.62,-.4,0,-.92); c.fill()
t_,a_=dib(hoja); pon(a_,.72+.28*S(.0,.09,np.abs(X))-.12*(np.sin((Y_*9+np.abs(X)*7))>.8)) #7 hoja
def copo(c):
    c.set_line_width(.07)
    for k in range(6): c.save(); c.rotate(k*TAU/6); c.move_to(0,0); c.line_to(0,-.88); c.move_to(0,-.5); c.line_to(.22,-.74); c.move_to(0,-.5); c.line_to(-.22,-.74); c.stroke(); c.restore()
pon(dib(copo)[1])                                                       #8 copo
def ast(c): poli(c,[(-.12,-.92),(.28,-.3),(.18,.75),(-.05,.95),(-.30,.2)])
t_,a_=dib(ast); pon(a_,.6+.4*(X<-.02))                                  #9 astilla
def pie(c): poli(c,[(-.62,-.42),(.05,-.75),(.68,-.30),(.55,.45),(-.08,.72),(-.70,.30)])
t_,a_=dib(pie); pon(a_,.55+.35*(X*.4+Y_*-.8>-.05)+.05*rv((3,20),2))      #10 piedra
def pap(c): poli(c,[(-.72,-.50),(-.1,-.62),(.70,-.38),(.60,.10),(.74,.52),(.1,.60),(-.60,.50),(-.66,.05)])
t_,a_=dib(pap); pon(a_,.86+.10*(X>.1)+.03*rv((8,40),4))                  #11 papel
def plu(c): c.move_to(0,-.95); c.curve_to(.45,-.5,.38,.2,.05,.55); c.line_to(0,.95); c.line_to(-.05,.55); c.curve_to(-.38,.2,-.45,-.5,0,-.95); c.fill()
t_,a_=dib(plu); pon(a_*(1-(np.abs(X)>.03)*(np.sin(Y_*46+np.abs(X)*16)>.90)*(Y_<.5)),.80+.2*S(.03,.0,np.abs(X))) #12 pluma
def car(c): c.rectangle(-.55,-.80,1.1,1.6); c.fill()
t_,a_=dib(car); pon(a_,np.where((np.abs(X)<.42)&(np.abs(Y_)<.66)&~((np.abs(X)<.36)&(np.abs(Y_)<.60)),.35,.95)*np.where(np.abs(X)+np.abs(Y_)*.8<.22,.3,1)) #13 carta
t_,a_=dib(lambda c:gota(c,.34)); pon(a_*(.45+.55*S(.2,.9,np.hypot(X/.42,Y_/.85))),.8+.2*S(.3,.1,np.hypot(X+.12,Y_-.25))) #14 gota
pon(np.exp(-((R-.86)/.05)**2)*.8+.10*(R<.86)+np.exp(-((X+.36)**2+(Y_+.40)**2)/.012)*.9) #15 burbuja
def hue(c): c.set_line_width(.24); c.move_to(0,-.6); c.line_to(0,.6); c.stroke(); [ (c.arc(sx*.17,sy*.68,.2,0,TAU),c.fill()) for sx in(-1,1) for sy in(-1,1)]
pon(dib(hue)[1],.7+.3*(X<.04))                                          #16 hueso
def cal(c): c.arc(0,-.18,.62,0,TAU); c.fill(); c.rectangle(-.34,.25,.68,.45); c.fill(); c.set_operator(cairo.OPERATOR_CLEAR); [(c.arc(s*.25,-.12,.17,0,TAU),c.fill()) for s in(-1,1)]; poli(c,[(0,.10),(.08,.26),(-.08,.26)]); [(c.rectangle(k*.17-.02,.45,.04,.3),c.fill()) for k in(-1,0,1)]
pon(dib(cal)[1],.8+.2*(Y_<0))                                           #17 calavera
def ojo(c): c.move_to(-.92,0); c.curve_to(-.4,-.62,.4,-.62,.92,0); c.curve_to(.4,.62,-.4,.62,-.92,0); c.fill()
t_,a_=dib(ojo); pon(a_,np.where(R<.15,.0,np.where(R<.38,.55+.25*np.sin(AN*18),1.))) #18 ojo
def mas(c): c.move_to(-.62,-.62); c.curve_to(-.2,-.8,.2,-.8,.62,-.62); c.curve_to(.75,.2,.4,.75,0,.92); c.curve_to(-.4,.75,-.75,.2,-.62,-.62); c.fill(); c.set_operator(cairo.OPERATOR_CLEAR); [(c.save(),c.translate(s*.27,-.18),c.scale(.19,.09),c.arc(0,0,1,0,TAU),c.restore(),c.fill()) for s in(-1,1)]; c.set_line_width(.07); c.arc(0,.18,.28,.3,math.pi-.3); c.stroke()
pon(dib(mas)[1],.92-.2*(X>0))                                           #19 mascara
def eng(c): P=[]; [P.extend([((.88 if q in(1,2) else .68)*math.cos((k+q/4)/10*TAU),(.88 if q in(1,2) else .68)*math.sin((k+q/4)/10*TAU))]) for k in range(10) for q in range(4)]; poli(c,P); c.set_operator(cairo.OPERATOR_CLEAR); c.arc(0,0,.28,0,TAU); c.fill()
pon(dib(eng)[1],.75+.25*(X+Y_<0))                                       #20 engranaje
n_=rv((2,24),9); pon(S(.75+.0,.52,R+n_*.13)+sum(np.exp(-((X-.86*math.cos(a)*q)**2+(Y_-.86*math.sin(a)*q)**2)/w) for a,q,w in zip(g.uniform(0,TAU,9),g.uniform(.8,1.,9),g.uniform(.002,.006,9)))) #21 mancha de tinta
pon(sum(S(.05,.0,np.abs(X-dx+.16*Y_*Y_)-.075*np.maximum(1-(Y_/.95)**2,0))*(np.abs(Y_)<.95) for dx in(-.48,.02,.52))) #22 zarpazo
sp=(AN+R*11)%TAU; pon(S(.55,.0,np.abs(sp-math.pi)/math.pi*1.4)*S(1,.8,R)*S(.02,.12,R)) #23 espiral
def rel(c): c.set_line_width(.06); c.arc(0,0,.88,0,TAU); c.stroke(); c.arc(0,0,.76,0,TAU); c.set_line_width(.02); c.stroke(); [ (c.save(),c.rotate(k*TAU/12),c.set_line_width(.07 if k%3==0 else .035),c.move_to(0,-.72),c.line_to(0,-.56 if k%3==0 else -.63),c.stroke(),c.restore()) for k in range(12)]; c.set_line_width(.06); c.move_to(0,.1); c.line_to(0,-.5); c.stroke(); c.move_to(0,0); c.line_to(.32,.18); c.stroke()
pon(dib(rel)[1])                                                        #24 reloj
def rayito(c): poli(c,[(.12,-.95),(-.42,.12),(-.04,.10),(-.20,.95),(.44,-.22),(.06,-.18)])
pon(dib(rayito)[1])                                                     #25 rayito
def ram(c,p,a,L_,w,k):
    if k==0 or L_<.05: return
    q=(p[0]+math.cos(a)*L_,p[1]+math.sin(a)*L_); c.set_line_width(w); c.move_to(*p); c.line_to(*q); c.stroke(); ram(c,q,a+g.normal(0,.5),L_*.82,w*.72,k-1); (ram(c,q,a+g.choice((-1,1))*g.uniform(.5,1.1),L_*.6,w*.6,k-2) if g.random()<.7 else None)
pon(np.maximum(dib(lambda c:[ram(c,(0,0),k*TAU/8+g.uniform(-.2,.2),.26,.075,5) for k in range(8)])[1],np.exp(-R*R*40))) #26 grietas
pon(np.clip(S(.98,.25,R+n_*.10)*(.85+.2*rv((4,30),12)),0,1))             #27 quemado
pon(sum(np.exp(-((R-r)/.028)**2)*(1-r*.55) for r in(.28,.52,.76,.94)))   #28 ondas de agua
q=np.maximum(0,np.cos(AN*12))**8*S(1,.2,R)+np.maximum(0,np.cos(AN*12+math.pi))**20*S(.75,.1,R)*.7; pon(np.clip(q+np.exp(-R*R*14),0,1)) #29 sol de rayos
def hexa(c): P=[(.85*math.cos(k*TAU/6+.52),.85*math.sin(k*TAU/6+.52)) for k in range(6)]; poli(c,P)
t_,a_=dib(hexa); pon(a_,.55+.45*(np.floor((AN/TAU*6+.5)%6)%2)*.6+.2*(R<.4)) #30 faceta
pon(S(.80,.55,R+.06*np.sin(AN*9))*(.55+.45*S(.0,.7,R))+0*X,.7+.3*S(.6,.1,np.hypot(X+.2,Y_+.2))) #31 espora
def hue2(c): c.save(); c.scale(1,.86); c.arc(0,.28,.40,0,TAU); c.restore(); c.fill(); [(c.save(),c.translate(px,py),c.rotate(r),c.scale(.15,.23),c.arc(0,0,1,0,TAU),c.restore(),c.fill()) for px,py,r in((-.58,-.12,-.4),(-.22,-.52,-.12),(.22,-.52,.12),(.58,-.12,.4))]
pon(dib(hue2)[1])                                                       #32 huella
def cruz(c): c.rectangle(-.2,-.75,.4,1.5); c.rectangle(-.75,-.2,1.5,.4); c.fill()
pon(dib(cruz)[1])                                                       #33 cura
def esl(c): c.set_line_width(.20); c.save(); c.scale(.42,.78); c.arc(0,0,1,0,TAU); c.restore(); c.stroke()
pon(dib(esl)[1],.65+.35*(X<0))                                          #34 eslabon
def clv(c): poli(c,[(-.36,-.9),(.36,-.9),(.36,-.70),(.10,-.70),(.05,.55),(0,.95),(-.05,.55),(-.10,-.70),(-.36,-.70)])
pon(dib(clv)[1],.6+.4*(X<-.01))                                         #35 clavo
def cir(c,n=7): 
    c.set_line_width(.028); [ (c.arc(0,0,r,0,TAU),c.stroke()) for r in(.94,.82,.50)]; c.set_line_width(.022); P=[(.82*math.cos(k*TAU/n-1.57),.82*math.sin(k*TAU/n-1.57)) for k in range(n)]; [(c.move_to(*P[k]),c.line_to(*P[(k+3)%n]),c.stroke()) for k in range(n)]; [(c.arc(.88*math.cos(a),.88*math.sin(a),.025,0,TAU),c.fill()) for a in np.linspace(0,TAU,22)[:-1]]
pon(dib(cir)[1])                                                        #36 circulo magico
pon(np.clip(S(.95,.60,R+.05*rv((2,14),21))*.92,0,1))                      #37 charco
def gar(c): [ram(c,(g.uniform(-.7,.7),g.uniform(-.7,.7)),g.uniform(0,TAU),.36,.10,6) for _ in range(7)]
pon(np.clip(dib(gar)[1]*S(1.05,.8,R),0,1))                               #38 garabato
def tel(c): c.set_line_width(.022); [(c.move_to(0,0),c.line_to(.95*math.cos(a),.95*math.sin(a)),c.stroke()) for a in np.linspace(0,TAU,11)[:-1]]; [[(c.move_to(r*math.cos(a),r*math.sin(a)),c.curve_to(r*.88*math.cos(a+.2),r*.88*math.sin(a+.2),r*.88*math.cos(a+.43),r*.88*math.sin(a+.43),r*math.cos(a+TAU/10),r*math.sin(a+TAU/10)),c.stroke()) for a in np.linspace(0,TAU,11)[:-1]] for r in(.25,.47,.70,.92)]
pon(dib(tel)[1])                                                        #39 tela
def dado(k):
    def f(c): c.set_line_width(.1); c.rectangle(-.72,-.72,1.44,1.44); c.fill(); c.set_operator(cairo.OPERATOR_CLEAR); q=.38; D={1:[(0,0)],2:[(-q,-q),(q,q)],3:[(-q,-q),(0,0),(q,q)],4:[(-q,-q),(q,q),(-q,q),(q,-q)],5:[(-q,-q),(q,q),(-q,q),(q,-q),(0,0)],6:[(-q,-q),(q,q),(-q,q),(q,-q),(-q,0),(q,0)]}[k]; [(c.arc(a,b,.13,0,TAU),c.fill()) for a,b in D]
    return f
for k in range(1,7): pon(dib(dado(k))[1])                               #40-45 dados
def nota(c): c.save(); c.translate(-.28,.62); c.rotate(-.35); c.scale(.30,.21); c.arc(0,0,1,0,TAU); c.restore(); c.fill(); c.set_line_width(.09); c.move_to(-.02,.58); c.line_to(-.02,-.80); c.stroke(); c.move_to(-.02,-.80); c.curve_to(.15,-.45,.55,-.45,.42,.05); c.curve_to(.45,-.2,.2,-.3,-.02,-.32); c.fill()
pon(dib(nota)[1])                                                       #46 nota
pon(S(.35,.0,np.abs(Y_+.25*np.sin(X*7))-.12*(1-X*X))*(np.abs(X)<1)*np.maximum(1-X*X,0)**.5) #47 viento
q=S(.10,.0,np.abs(X))*S(1,.1,np.abs(Y_)); pon(np.clip(q+np.exp(-R*R*18)*.8,0,1)) #48 lagrima de luz
al=np.maximum(1-R*R,0)*(.5+.5*S(-1,1.4,rv((2,12),31))); pon(np.clip(al*1.3,0,1)) #49 nube chica
def alma(c): c.move_to(0,.95); c.curve_to(-.55,.4,-.60,-.35,0,-.72); c.curve_to(.60,-.35,.35,.35,0,.95); c.fill()
t_,a_=dib(alma); a_=cv2.GaussianBlur(a_.astype(np.float32),(0,0),3.5); pon(a_*np.where(np.hypot((np.abs(X)-.17)/.09,(Y_+.22)/.13)<1,.12,1)) #50 alma
def cor(c): c.move_to(0,.8); c.curve_to(-1.1,0,-.65,-.85,0,-.35); c.curve_to(.65,-.85,1.1,0,0,.8); c.fill()
pon(dib(cor)[1])                                                        #51 corazon
def flecha(c): poli(c,[(-.6,.1),(0,-.7),(.6,.1),(.25,.1),(.25,.75),(-.25,.75),(-.25,.1)])
pon(dib(flecha)[1])                                                     #52 flecha
def candado(c): c.rectangle(-.5,-.05,1.0,.8); c.fill(); c.set_line_width(.14); c.arc(0,-.08,.34,math.pi,TAU); c.stroke()
pon(dib(candado)[1])                                                    #53 candado
def escudo(c): c.move_to(0,-.85); c.line_to(.7,-.6); c.curve_to(.7,.2,.4,.65,0,.9); c.curve_to(-.4,.65,-.7,.2,-.7,-.6); c.close_path(); c.fill()
pon(dib(escudo)[1],.7+.3*(X<0))                                         #54 escudo
def espada(c): poli(c,[(0,-.95),(.10,-.75),(.08,.35),(-.08,.35),(-.10,-.75)]); c.rectangle(-.34,.35,.68,.10); c.fill(); c.rectangle(-.06,.45,.12,.38); c.fill()
pon(dib(espada)[1],.7+.3*(X<0))                                         #55 espada
def puno(c): 
    [(c.arc(-.36+k*.24,-.28,.15,0,TAU),c.fill()) for k in range(4)]; c.rectangle(-.5,-.28,.95,.62); c.fill(); c.arc(-.42,.12,.17,0,TAU); c.fill(); c.rectangle(-.38,.34,.72,.45); c.fill()
pon(dib(puno)[1],.75+.25*(Y_<-.05))                                     #56 puno
cr=rv((2,30),44); pon(S(.93,.89,R),(.86-.30*S(.3,1.3,cr)+.05*rv((10,40),45)-.12*S(.4,.95,R))*S(1.4,.3,np.hypot(X-.25,Y_-.2)*.6)) #57 luna
pon(S(.20,.17,R)+np.exp(-R*7)*1.1+np.exp(-R*2.6)*.22*S(1,.8,R))          #58 sol
while len(L)<64: pon(np.maximum(1-R*R,0)**2)
A=np.zeros((C*8,C*8,4),np.float32)
for k,(to,al) in enumerate(L[:64]): i,j=k//8,k%8; m=S(1.0,.96,np.maximum(np.abs(X),np.abs(Y_))) ; A[i*C:i*C+C,j*C:j*C+C]=np.dstack([to,to,to,al*m])
A8=(np.clip(A,0,1)*255).astype(np.uint8); open(SAL+'t_formas.bin','wb').write(astc(premul(A8),4,True)); cv2.imwrite('/tmp/formas.png',(A8[...,3:4]*(A8[...,:3]/255.)).astype(np.uint8))
# ---- sellos: campo de distancia
from sellos import SELLOS
def sdf(im,esp): 
    b=(im>127).astype(np.uint8); d=cv2.distanceTransform(b,cv2.DIST_L2,5)-cv2.distanceTransform(1-b,cv2.DIST_L2,5); return np.clip(d/esp*.5+.5,0,1)
print(type(SELLOS),str(SELLOS)[:300])
K_=128; im=np.zeros((K_*6,K_*6),np.uint8)
for n in range(1,34):
    q=np.zeros((K_*4,K_*4),np.uint8)
    for tr in SELLOS[n]: P_=np.stack([(tr[:,0]*.80*.5+.5)*K_*4,(.5-tr[:,1]*.80*.5)*K_*4],1); cv2.polylines(q,[np.round(P_*16).astype(np.int32).reshape(-1,1,2)],False,255,int(K_*4*.045),cv2.LINE_AA,4)
    i,j=(n-1)//6,(n-1)%6; im[i*K_:i*K_+K_,j*K_:j*K_+K_]=(cv2.resize(sdf(q,64).astype(np.float32),(K_,K_),interpolation=cv2.INTER_AREA)*255).astype(np.uint8)
open(SAL+'t_sellos.bin','wb').write(struct.pack('<2i',K_*6,K_*6)+im.tobytes()); cv2.imwrite('/tmp/sellos.png',im)
# trazos para el celular y para dibujar en la TV
json.dump({n:[[[round(float(a),3),round(float(b),3)] for a,b in tr[::max(1,len(tr)//40)]]+[[round(float(tr[-1][0]),3),round(float(tr[-1][1]),3)]] for tr in SELLOS[n]] for n in SELLOS},open('crudo/sellos.json','w'))
# ---- letras
from PIL import Image,ImageDraw,ImageFont
CH=''.join(chr(c) for c in range(32,127))+'áéíóúüñÁÉÍÓÚÜÑ¿¡«»—–…·×°“”‘’•'
def fuente(arch,sal,tam=44,W=1024,ss=4,m=6):
    f=ImageFont.truetype('/orion/juego/fuentes/'+arch,tam*ss); asc,desc=f.getmetrics(); G=[]; X=Y=1; fila=0; at=np.zeros((1024,W),np.uint8)
    for c in CH:
        b=f.getbbox(c,anchor='ls'); av=f.getlength(c)/ss; w,h=b[2]-b[0],b[3]-b[1]
        if w<=0 or h<=0: G.append((ord(c),0,0,0,0,0,0,0,0,av)); continue
        cw,ch=int(math.ceil(w/ss))+m*2,int(math.ceil(h/ss))+m*2; q=Image.new('L',(cw*ss,ch*ss),0); ImageDraw.Draw(q).text((m*ss-b[0],m*ss-b[1]),c,font=f,fill=255,anchor='ls'); s=cv2.resize(sdf(np.array(q),m*2*ss).astype(np.float32),(cw,ch),interpolation=cv2.INTER_AREA)
        if X+cw>W: X=1; Y+=fila+1; fila=0
        at[Y:Y+ch,X:X+cw]=(s*255).astype(np.uint8); G.append((ord(c),X,Y,X+cw,Y+ch,b[0]/ss-m,b[1]/ss-m,cw,ch,av)); X+=cw+1; fila=max(fila,ch)
    H=(Y+fila+4)//4*4; at=at[:H]; B=b'FNT1'+struct.pack('<3i2f',len(G),W,H,tam,asc/ss)+b''.join(struct.pack('<i9f',g[0],g[1]/W,g[2]/H,g[3]/W,g[4]/H,*g[5:]) for g in G)+at.tobytes(); open(SAL+sal,'wb').write(B); print(sal,W,H,len(B))
fuente('Marcellus-Regular.ttf','f_marc.bin'); fuente('IMFeENrm28P.ttf','f_fell.bin')
for n in('fuego',):
    a=cv2.imread(f'/orion/juego/fx/{n}.png',cv2.IMREAD_UNCHANGED).astype(np.float32); a=cv2.resize(a,(1024,1024),interpolation=cv2.INTER_AREA)
    if n=='fuego': rgb=a[...,2::-1]; al=a[...,3:]; lum=rgb.max(-1,keepdims=True); al2=np.clip(np.maximum(al*1.6,lum),1,255); rgb=np.clip(rgb/al2*255,0,255); a=np.dstack([rgb,al2])
    else: al=a[...,3:]; rgb=np.clip(a[...,2::-1]/np.maximum(al,8)*255*.95,0,255); a=np.dstack([rgb,al])
    open(SAL+f't_{n}.bin','wb').write(astc(premul(a.astype(np.uint8)),6,True)); cv2.imwrite(f'/tmp/{n}_.png',np.concatenate([a[:384,:384,2::-1],np.repeat(a[:384,:384,3:],3,2)],1))

# el ojo del nudo
W2,H2=512,384; y2,x2=np.mgrid[0:H2,0:W2]; dx=(x2+.5)/W2*2-1; dy=((y2+.5)/H2*2-1)*.75; r=np.hypot(dx*.86,dy*1.12); an=np.arctan2(dy,dx); q=np.random.default_rng(8); ru_=np.sin(r*46+1.3*np.sin(an*3+.5)+.6*np.sin(an*7))*.5+.5; mad=np.array([.36,.165,.070])*(.40+.75*ru_[...,None]); par=S(.40,.37,np.hypot(dx/1.25,dy*(1.30+1.1*dx*dx))); p_=np.hypot(dx,dy); ir=S(.262,.245,p_); rad=.50+.50*np.sin(an*37+np.sin(p_*30)*1.4)*S(.05,.2,p_); esc=np.array([.74,.66,.52])*(1-.55*S(.2,.52,np.abs(dx)))[...,None]*(1-.25*S(.0,-.3,dy))[...,None]; iri=np.array([1.5,.62,.10])*rad[...,None]*(1.2-1.6*np.abs(p_-.17)[...,None]*2); ojo=esc*(1-ir[...,None])+iri*ir[...,None]; ojo=ojo*(1-S(.112,.100,p_)[...,None]); ojo+=np.array([2.6,2.4,2.])*S(.050,.030,np.hypot(dx+.085,dy+.10))[...,None]; c_=mad*(1-par[...,None])+ojo*par[...,None]; c_*=(1-.75*S(.03,.0,np.abs(np.hypot(dx/1.25,dy*(1.30+1.1*dx*dx))-.385)))[...,None]; al=S(.74,.52,r); ton=lambda v:np.sqrt(np.maximum(v,0)*1.12/(np.maximum(v,0)+.62)); im2=np.dstack([np.clip(ton(c_)*1.05,0,1),al]); open(SAL+'t_ojo.bin','wb').write(astc((im2*255).astype(np.uint8),6,True)); cv2.imwrite('/tmp/ojo.png',(im2[...,2::-1]*im2[...,3:]*255).astype(np.uint8))
