"""Marcas grandes para el piso: 4x4 celdas de 256 en alta. Blanco con transparencia; el color lo pone cada magia."""
import sys; sys.argv=['x']; sys.path[:0]=['/orion/juego/datos']; import numpy as np,cv2,math; import cairocffi as cairo; from hornea import astc,SAL,premul
C=256; TAU=2*math.pi; g=np.random.default_rng(12); y,x=np.mgrid[0:C,0:C]; X=(x+.5)/C*2-1; Y=(y+.5)/C*2-1; R=np.hypot(X,Y); AN=np.arctan2(Y,X); S=lambda a,b,v:(lambda t:t*t*(3-2*t))(np.clip((v-a)/(b-a),0,1))
def rv(o,s,an=1.6): r=np.random.default_rng(s); fx=np.fft.fftfreq(C)*C; k=np.hypot(fx[None],fx[:,None]); a=np.where((k>=o[0])&(k<o[1]),1/np.maximum(k,1)**an,0); z=np.real(np.fft.ifft2(np.fft.fft2(r.normal(size=(C,C)))*a)); return (z-z.mean())/z.std()
def dib(fn,q=3):
    s=cairo.ImageSurface(cairo.FORMAT_ARGB32,C*q,C*q); c=cairo.Context(s); c.scale(C*q/2,C*q/2); c.translate(1,1); c.set_source_rgb(1,1,1); c.set_line_cap(cairo.LINE_CAP_ROUND); c.set_line_join(cairo.LINE_JOIN_ROUND); fn(c); a=np.frombuffer(bytes(s.get_data()),np.uint8).reshape(C*q,C*q,4)[...,3]; return cv2.resize(a,(C,C),interpolation=cv2.INTER_AREA).astype(np.float32)/255
L=[]
def pon(al,to=None): L.append((np.ones((C,C)) if to is None else np.clip(to,0,1),np.clip(al,0,1)))
def vor(n,s,warp=.0):
    r=np.random.default_rng(s); P=r.uniform(-1.2,1.2,(n,2)); wx,wy=rv((2,20),s+1)*warp,rv((2,20),s+2)*warp; D=np.sort(np.stack([np.hypot(X+wx-p[0],Y+wy-p[1]) for p in P]),0); return D[1]-D[0],D[0]
def rama(c,p,a,l,w,k,ab=.45,pr=.6,ac=.84):
    if k==0 or l<.018 or w<.0015: return
    n=3; q=p
    for i in range(n): a2=a+g.normal(0,.22); r=(q[0]+math.cos(a2)*l/n,q[1]+math.sin(a2)*l/n); c.set_line_width(w*(1-.1*i)); c.move_to(*q); c.line_to(*r); c.stroke(); q=r
    rama(c,q,a+g.normal(0,ab*.5),l*ac,w*.74,k-1,ab,pr,ac)
    if g.random()<pr: rama(c,q,a+g.choice((-1,1))*g.uniform(.45,1.1),l*.66,w*.55,k-1,ab,pr,ac)
n1=rv((2,30),1); n2=rv((6,90),2,1.2)
# 0 crater de grietas
gr=dib(lambda c:[rama(c,(math.cos(a)*.05,math.sin(a)*.05),a,.20,.050,7) for a in np.linspace(0,TAU,12)[:-1]+g.uniform(-.2,.2,11)]); ce=S(.34,.10,R+n1*.05)*(.65+.25*n2.clip(-1,1)); pon(np.maximum(gr*S(1.0,.82,R),ce*.9)+.22*S(.62,.2,R+n1*.06)*S(-.5,1,n2))
# 1 quemadura
st=rv((1,60),5,1.0); ang=np.interp(AN,np.linspace(-math.pi,math.pi,361),np.convolve(np.r_[g.normal(size=360),0],np.ones(3)/3,'same')); pon(np.clip(S(.95,.30,R+n1*.09+ang*.12)*(.88+.14*n2)+S(1.0,.55,R+ang*.22)*.25,0,1))
# 2 hielo
v,d=vor(46,7,.02); v2,_=vor(150,8,.01); bor=S(.93,.80,R+n1*.07+.05*np.abs(np.sin(AN*9))); pon(bor*(.55+.30*S(.05,.0,v)+.18*S(.03,.0,v2)+.10*n2.clip(-1,1)),.72+.28*S(.05,.0,v)+.1*n1.clip(-1,1))
# 3 charco
bo=S(.92,.86,R+n1*.10); on=sum(np.exp(-((R-r)/.012)**2)*(1-r) for r in(.18,.33,.50,.68)); pon(bo*(.62+.5*on+.25*S(.12,.0,np.abs(R+n1*.10-.83))),.7+.5*on)
# 4 arena
du=.5+.5*np.sin((Y*15+n1*1.6+X*2)); pon(S(.98,.45,R+n1*.08)*(.55+.45*du)*(.85+.2*n2),.62+.38*du)
# 5 raices
def rai(c): [rama(c,(0,0),a,.24,.075,8,.6,.75,.86) for a in np.linspace(0,TAU,9)[:-1]+g.uniform(-.25,.25,8)]
r_=dib(rai)*S(1.02,.9,R); mu=S(.75,.25,R+n1*.10)*S(-.4,1.2,n2)*.75; pon(np.maximum(r_,mu),np.where(r_>.3,.95,.6))
# 6 tinta
def gotas(c):
    for _ in range(46): a=g.uniform(0,TAU); r=g.uniform(.45,.98); w=g.uniform(.006,.05)*(1.3-r); c.save(); c.translate(math.cos(a)*r,math.sin(a)*r); c.rotate(a); c.scale(1.9,1); c.arc(0,0,w,0,TAU); c.restore(); c.fill()
sp=np.interp(AN,np.linspace(-math.pi,math.pi,73),np.r_[(q:=np.abs(g.normal(0,.13,72))),q[0]]); pon(np.maximum(S(.50,.46,R-sp+n1*.05),dib(gotas)))
# 7 lava (para sumar luz)
v,d=vor(30,17,.05); v3,_=vor(90,18,.04); pon(S(.98,.55,R+n1*.06)*(S(.075,.0,v)+.45*S(.03,.0,v3)*S(.6,.2,R)+.10*S(.6,.0,R)))
# 8 salpicadura
def sal(c):
    for _ in range(90): a=g.normal(0,.55)+g.choice((0,math.pi))*.0; r=g.uniform(.05,.97); w=g.uniform(.008,.06)*(1.15-r); c.save(); c.translate(math.cos(a)*r*1.0-.1,math.sin(a)*r); c.rotate(a); c.scale(2.6,1); c.arc(0,0,w,0,TAU); c.restore(); c.fill()
pon(np.maximum(dib(sal),S(.32,.26,np.hypot(X*.8+.10,Y)+n1*.05)))
# 9 circulo magico de runas
def poli(c,n,r,k=1,a0=-math.pi/2): P=[(r*math.cos(a0+i*k*TAU/n),r*math.sin(a0+i*k*TAU/n)) for i in range(n)]; c.move_to(*P[0]); [c.line_to(*p) for p in P[1:]]; c.close_path(); c.stroke()
def runa(c,t,s):
    r=np.random.default_rng(s); c.set_line_width(t*.17); P=[(0,-t),(0,t),(-t*.5,-t*.5),(t*.5,-t*.5),(-t*.5,.0),(t*.5,.1),(-t*.5,t*.55),(t*.5,t*.5)]
    for _ in range(4): i,j=r.choice(8,2,False); c.move_to(*P[i]); c.line_to(*P[j]); c.stroke()
def cirA(c):
    for r,w in((.965,.014),(.935,.006),(.76,.012),(.735,.005),(.30,.010),(.265,.004)): c.set_line_width(w); c.arc(0,0,r,0,TAU); c.stroke()
    for k in range(28): a=k*TAU/28; c.save(); c.rotate(a); c.translate(0,-.85); runa(c,.055,k+3); c.restore()
    c.set_line_width(.008); poli(c,7,.735,3); c.set_line_width(.005); poli(c,7,.735,2); c.set_line_width(.012); poli(c,7,.42)
    for k in range(7): a=-math.pi/2+k*TAU/7; c.arc(.735*math.cos(a),.735*math.sin(a),.045,0,TAU); c.fill()
    c.save(); runa(c,.15,99); c.restore()
pon(dib(cirA,4))
# 10 circulo solar
def cirB(c):
    for r,w in((.97,.010),(.90,.022),(.62,.008),(.585,.014),(.22,.016)): c.set_line_width(w); c.arc(0,0,r,0,TAU); c.stroke()
    for k in range(24): a=k*TAU/24; c.save(); c.rotate(a); c.move_to(0,-.89); c.line_to(.045 if k%2 else .07,-.64); c.line_to(-.045 if k%2 else -.07,-.64); c.close_path(); c.set_line_width(.007); (c.fill() if k%2==0 else c.stroke()); c.restore()
    c.set_line_width(.008); [poli(c,4,.58,1,a) for a in(0,TAU/12,TAU/6)]; 
    for k in range(12): a=k*TAU/12; c.move_to(.24*math.cos(a),.24*math.sin(a)); c.line_to(.40*math.cos(a),.40*math.sin(a)); c.set_line_width(.010); c.stroke()
pon(dib(cirB,4))
# 11 onda de choque con detalle
ra=np.interp(AN,np.linspace(-math.pi,math.pi,721),np.convolve(np.r_[g.normal(size=720),0],np.ones(2)/2,'same')); pon(np.exp(-((R-.86-.02*ra)/.035)**2)+S(.30,.86,R)*S(.90,.84,R)*(.22+.30*S(.2,1.6,ra))+.25*np.exp(-((R-.95)/.012)**2))
# 12 descarga electrica
def lic(c): [rama(c,(0,0),a,.26,.030,10,.75,.9,.85) for a in np.linspace(0,TAU,7)[:-1]+g.uniform(-.3,.3,6)]
pon(np.maximum(dib(lic,4)*S(1.0,.85,R),np.exp(-R*R*60)))
# 13 agujero
pon(S(.90,.84,R+n1*.035),.0+1.*S(.70,.90,R+n1*.035))
# 14 tejido
def tej(c):
    c.set_line_width(.012); A=np.linspace(0,TAU,17)[:-1]; [(c.move_to(0,0),c.line_to(.97*math.cos(a),.97*math.sin(a)),c.stroke()) for a in A]; c.set_line_width(.008)
    for r in np.linspace(.12,.95,11):
        for a in A: b=a+TAU/16; m=(a+b)/2; c.move_to(r*math.cos(a),r*math.sin(a)); c.curve_to(r*.88*math.cos(m),r*.88*math.sin(m),r*.88*math.cos(m),r*.88*math.sin(m),r*math.cos(b),r*math.sin(b)); c.stroke()
pon(dib(tej,4))
# 15 estrella
def est(c):
    for r,w in((.96,.012),(.60,.006),(.18,.010)): c.set_line_width(w); c.arc(0,0,r,0,TAU); c.stroke()
    c.set_line_width(.010); poli(c,8,.94,3); c.set_line_width(.005); poli(c,8,.94,2); poli(c,16,.60,5)
    for k in range(8): a=-math.pi/2+k*TAU/8; c.save(); c.translate(.94*math.cos(a),.94*math.sin(a)); c.rotate(a); c.move_to(.06,0); c.line_to(0,.018); c.line_to(-.09,0); c.line_to(0,-.018); c.close_path(); c.fill(); c.restore()
q=np.maximum(0,1-np.abs(X*Y)*160)*np.maximum(1-R*1.6,0)**1.6; pon(np.maximum(dib(est,4),q))
A=np.zeros((C*4,C*4,4),np.float32)
for k,(to,al) in enumerate(L): i,j=k//4,k%4; m=S(1.0,.975,np.maximum(np.abs(X),np.abs(Y))); A[i*C:i*C+C,j*C:j*C+C]=np.dstack([to,to,to,al*m])
A8=(np.clip(A,0,1)*255).astype(np.uint8); b=astc(premul(A8),6,True); open(SAL+'t_marcas.bin','wb').write(b); cv2.imwrite('/tmp/marcas.jpg',(A8[...,3:4]*(A8[...,:3]/255.)).astype(np.uint8)); print(len(L),len(b))
