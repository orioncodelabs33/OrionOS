"""Los 33 magos: cada uno con su cuerpo, su ropa, su arma y su magia."""
import sys; sys.path.insert(0,'/orion/juego/datos'); sys.path.insert(0,'/orion/juego/motor')
from figura import *; from magos import M as DATOS
import shapely; from shapely.geometry import Polygon,LineString,Point
from shapely.ops import unary_union
H=hexa; NEG=(.02,.018,.026)
def puntos_en(n,f): return np.array([f(i/(n-1)) for i in range(n)])
def d1(s): # NADIR gravedad
    t=s.t; s.pose(pel=(0,.88,0),inc=(.0,.03),md=(-.30,1.50,.50),mi=(.52,1.02,.02),pi=(.30,.05,.10),pd=(-.31,.05,-.06),gi=-.12,cab=(-.18,.02),cd=(-.9,-.7,-.2),ci=(.8,-.2,-.8)); s.cuerpo(manos=(.7,1.))
    s.capa(1.28,.18,.62,H('#2c1466'),jir=.24,emi=.8,sop=.50,onda=.07); s.hombrera('id',.082,H('#8d86a8'),'hierro'); s.brazal('id',K=H('#7d74a0'),mat='hierro'); s.cinto(K=H('#1a1030'))
    hv=s.mat('ha','luz',emi=3.2)
    for a,b in((.25,1.75),(2.15,3.5),(3.9,5.75)): s.pon(aro(.27,.012,a,b,40,8,(*s.col2,0),hv),'cab',(0,.10,-.06),rot('x',-.55)@rot('z',.12+.05*math.sin(t)))
    q=s.j['md']+np.array([-.03,.21,.17]); s.ms.append(esfera(r=.105,n=22,m=28,K=(0,0,0,0),mat='negro').mover(p=q)); s.halo(q,.27,s.col*1.0); s.luz(q,2.0,s.col*.75)
    for k in range(5):
        a=np.linspace(0,4.6,46)+k*1.3+t*(2.2+k*.2); r=np.linspace(.125,.30+.03*k,46); P=np.stack([np.cos(a)*r,np.sin(a)*r*.42,np.sin(a)*r*.86],1)@rot('z',.35+k*.1).T+q; s.arco(P,.010*(1-np.linspace(0,1,46))+.002,(mix(s.col2,(1,1,1),.3)*3.4)[None]*(1-np.linspace(0,1,46))[:,None]**1.4)
    for k in range(9): a=k/9*TAU+t*.7; r=.62+.10*math.sin(k*2.3); s.ms.append(roca(.045+.035*(k*37%5)/5,k,2,K=H('#6d6680'),mat='basalto').mover(R=rot('y',a+k)@rot('x',t+k),p=(math.cos(a)*r,.98+.12*math.sin(a+.6)+.05*math.sin(t*1.5+k),math.sin(a)*r)))
    s.brasas(70,alto=2.0,radio=.75,fuerza=1.7)
def d2(s): # DOLMEN piedra
    s.enc=(5.3,1.12)
    t=s.t; s.masa=1.75; k=H('#8a8468'); s.pose(pel=(0,.90,0),inc=(0,.02),mi=(.50,.80,.26),md=(-.50,.80,.26),pi=(.30,.05,.06),pd=(-.30,.05,-.04),cab=(0,.06),ci=(1,-.1,-.4),cd=(-1,-.1,-.4),hom=1.05); s.cuerpo(K=k*.8,mat='musgo',manos=(None,None),cabeza=False,ojos=False,en=.0)
    s.pon(roca(.185,5,3,.34,(1,1.05,1.),k,'musgo'),'cab',(0,-.03,0)); m=s.mat('ru','luz',emi=5)
    for x in(-.062,.062): s.pon(caja((.055,.020,.03),b=.004,K=(*s.col2,0),mat=m),'cab',(x,.0,.158),rot('z',-x*3))
    for l in(1,-1): s.pon(roca(.5,11+l,3,.5,(.36,.78,.42),k*1.05,'musgo'),'pec',(l*.40,.36,-.10),rot('z',-l*.05)); s.pon(roca(.24,21+l,3,.4,(1.05,.9,1.1),k*.9,'musgo'),'mi' if l>0 else 'md',(0,.07,0)); s.pon(roca(.20,31+l,2,.4,(1.1,.6,1.4),k*.8,'musgo'),None,(l*.31,.08,.10 if l>0 else .0)); s.pon(roca(.15,41+l,2,.4,(1,1.2,1),k*.95,'musgo'),'ki' if False else None,s.j['ki' if l>0 else 'kd']+[0,0,.02])
    s.pon(roca(.62,7,3,.55,(1.05,.27,.50),k*1.1,'musgo'),'pec',(0,.80,-.10),rot('z',.03)); s.pon(roca(.30,8,3,.4,(1.05,.95,.72),k*.95,'musgo'),'pec',(0,.02,.02))
    a=np.linspace(0,TAU*1.5,40); r=np.linspace(.012,.085,40); s.pon(tubo(np.stack([np.cos(a)*r,np.sin(a)*r,0*a],1),.008,n=40,m=7,K=(*s.col2,0),mat=m),'pec',(0,.05,.235)); s.luz(s.j['C']+[0,.05,.5],1.5,s.col2*.5); s.brasas(36,s.col2,2.2,.9,(.004,.010),.16,fuerza=1.6)
    for k2 in range(6): a=k2/6*TAU; s.ms.append(roca(.05+.03*(k2%3),k2+50,2,K=k*.8,mat='musgo').mover(p=(math.cos(a)*.62,.04,math.sin(a)*.62)))
def d3(s): # DUNA arena
    t=s.t; K1=H('#d9a860'); K2=H('#7a3f1c'); s.pose(pel=(0,.91,0),inc=(.03,.0),md=(-.60,1.34,.12),mi=(.30,1.10,.30),pi=(.20,.05,.16),pd=(-.20,.05,-.14),gi=.25,cab=(-.3,.02),cd=(-.4,-.8,-.4)); s.cuerpo(K=(.05,.03,.022),manos=(.5,.1),ojo='#ffe9a0')
    for k,(y,r0,r1,ax,az) in enumerate(((.035,.170,.036,-.16,.10),(.070,.160,.038,-.10,-.16),(.108,.138,.040,-.05,.14),(.142,.102,.040,-.12,-.10),(.165,.052,.042,.0,.0))): s.pon(aro(r0,r1,K=(*K1*(.95-.06*(k%2)),0),mat='paño',n=44,m=12).mover(e=(.97,1,1.03)),'cab',(0,y,-.012),rot('x',ax)@rot('z',az))
    s.pon(esfera(r=.150,n=14,m=20,K=(*K1*.8,0),mat='paño',e=(1,.8,1)),'cab',(0,.075,-.02)); s.pon(esfera(r=.026,n=10,m=14,K=(1,.7,.28,0),mat='oro',e=(1,1.2,.5)),'cab',(0,.092,.190)); s.pon(aro(.13,.042,K=(*K2,0),mat='paño',n=34,m=10).mover(e=(1.15,.9,1.05)),'pec',(0,.165,.0))
    u=np.linspace(0,1,12)[:,None]; a=np.linspace(-1.15,1.15,20)[None]; s.pon(lamina(np.stack([np.sin(a*(1-.42*u))*(.177+.012*u+.006*np.sin(a*8)*u),-.026-u*(.17+.10*np.cos(a*1.1)),np.cos(a*(1-.42*u))*(.181+.012*u+.008*np.sin(a*8)*u)],2),K2,'paño'),'cab')
    s.tunica(1.03,.42,.10,.30,K1*.85,pl=9,am=.13,jir=.10); s.cinto(K=K2,mat='paño',h=.040,hebilla=None); s.cinta('cab',(-.05,-.17,-.12),[(-.10,-.05,-.22),(-.28,.06,-.18),(-.30,-.05,-.16),(-.34,.08,-.05)],.15,K1,onda=.06); s.brazal('id',K=(1,.72,.32),mat='oro',a=.62,b=.94); s.peto(K2*.8,'paño',1.03,(.15,-.24))
    for y,r in((.028,.03),(-.028,.03)): s.pon(torno([(.004,0),(r,.026*np.sign(y)),(r,.030*np.sign(y)),(.0,.032*np.sign(y))],14,(1,.85,.5,0),'vidrio'),'pec',(0,.06,.115))
    p=s.j['md']; n=70; v=np.linspace(0,1,n); P=np.stack([-.60-.55*v**.8*np.cos(v*2.6+t*.4),1.38+.55*np.sin(v*5.4-t*2.2)*v+.10*v,.12+.55*np.sin(v*3.9+t*1.4)*v],1); P[0]=p; s.pon(tubo([p-[.03,.10,0],p+[.0,.10,.02]],.016,n=5,m=8,K=(1,.7,.3,0),mat='oro')); g=np.random.default_rng(5); Q=np.repeat(P,16,0)+g.standard_normal((n*16,3))*.012*(1+3*np.repeat(v,16))[:,None]; s.fx.append(lambda w,R,c,Z:w.chispa(R,c,Z,s.mundo(Q),.0062,H('#ffcf80')*np.repeat(1-v*.6,16)[:,None]*1.1,.6)); s.arco(P,.022*(1-v*.6),H('#ffb860')[None]*(.55*(1-v))[:,None])
    s.brasas(240,H('#ffd28a'),1.5,1.0,(.0025,.006),.30,(0,.02,0),1.3,1.1); s.brasas(60,H('#ffd28a'),.35,.9,(.004,.010),.25,(0,.0,0),1.1,1.4,sem=2)
def d4(s): # ZYRA rayo
    t=s.t; s.pose(pel=(0,1.02,0),inc=(.02,.10),md=(-.50,1.60,.34),mi=(.50,1.12,.34),pi=(.24,.32,-.34),pd=(-.12,.10,.10),gi=.2,cab=(-.1,.05),rd=(-.1,0,1),ri=(.3,0,1)); s.cuerpo(manos=(.9,1.),venas=4.2)
    g=np.random.default_rng(4); K=mix(H('#0e3a4a'),(0,0,0),.3)
    for k in range(17): a=g.uniform(-1.9,1.9); e=g.uniform(.1,1.25); d=nor([math.sin(a)*math.cos(e),math.sin(e)*1.15,-math.cos(a)*math.cos(e)*.8-.1]); L_=g.uniform(.14,.27); s.pon(tubo([d*.135,d*(.135+L_*.5)+[0,.03,-.02],d*(.14+L_)+[0,.055+.02*math.sin(t*5+k),-.07]],[.062,.040,.004],n=10,m=10,K=(*K,0),mat=s.mat('pe','cuerpo',s.M['col'],rug=.3,emi=2.2,capa=.6,a=.8),energia=lambda x:x),'cab')
    s.brazal('id',K=H('#9fc4d0'),mat='acero',a=.25); s.greba('id',K=H('#9fc4d0'),mat='acero'); s.tunica(1.03,.68,.10,.19,H('#0c2c3c'),pl=7,am=.10,jir=.10); s.cinto(K=H('#112233'),mat='cuero'); s.peto(H('#1b4a5c'),'cuero',1.02)
    for q,f,k in(((.05,-.16,-.10),0,1.),((-.05,-.17,-.10),1.8,.75)): s.cinta('cab',q,[(.14*k,.02,-.22),(.26*k,.12,-.20),(.30,-.04,-.16),(.30,.14,-.12),(.22,.04,-.08)],.105,H('#1387a8')*k,onda=.075,emi=1.2,fase=f)
    a,b=s.j['md'],s.j['mi']; pa,pb=a+[-.02,.10,.06],b+[.03,.09,.06]
    for k in range(3): s.rayo(pa,pb,k,.15,6,.0042,4.6)
    s.rayo(pa,pa+[-.35,.45,-.1],7,.2,5,.0048,5); s.rayo(pb,(.62,.02,.35),8,.17,6,.0055,5); s.rayo(s.j['pd'],(-.42,.01,-.2),9,.2,5,.0035,4)
    for q in(pa,pb): s.halo(q,.14,s.col*1.5); s.luz(q,1.8,s.col*.7)
    s.brasas(90,mix(s.col,(1,1,1),.4),2.1,.8,(.002,.006),.9,fuerza=4)
def d5(s): # SIROCO viento
    s.cubre=False
    t=s.t; y=.10+.03*math.sin(t*1.4); s.pose(pel=(0,.86+y,0),inc=(0,.02),mi=(.40,1.02+y,.30),md=(-.36,1.30+y,.32),pi=(-.17,.74+y,.34),pd=(.17,.78+y,.36),ri=(1,.1,.35),rd=(-1,.1,.35),cab=(0,.14),ci=(.9,-.5,0),cd=(-.9,-.6,0)); K=H('#cfd9c8'); s.cuerpo(K=(.05,.06,.055),manos=(.8,.6),pies=True)
    s.pon(torno([(.002,.215),(.05,.19),(.30,.045),(.335,.018),(.330,.010),(.29,.030),(.05,.165),(.002,.19)],48,(*H('#c49a55'),0),'paño'),'cab',(0,.045,-.01),rot('x',-.10)); 
    for k in range(5): s.pon(aro(.09+.055*k,.0035,K=(*H('#7a5a2a'),0),mat='paño',n=40,m=6),'cab',(0,.045+.183-.034*k-.006,-.01),rot('x',-.10))
    s.tunica(1.0,.66,.11,.37,K*.8,pl=8,am=.12,ov=1.0); s.peto(K*.8,'paño',1.06,(.16,-.24)); s.cinto(K=H('#2f7a66'),mat='paño',h=.036,hebilla=None)
    for l in(1,-1): A,B=s.j['h'+'i' if l>0 else 'hd'],s.j['e'+'i' if l>0 else 'ed']; C_=s.j['mi' if l>0 else 'md']; s.pon(tubo([A,mix(A,B,.6),B,mix(B,C_,.55),mix(B,C_,.80)],[.062,.060,.066,.088,.112],n=16,m=18,K=(*K*.8,0),mat='paño',tapas=False)); s.ms[-1].doble=True
    b=s.j['mi']; s.pon(tubo([b+[.04,-.85,-.05],b+[-.01,.95,.02]],[.014,.016,.014],n=10,m=9,K=(*H('#6a4a2c'),0),mat='madera')); s.pon(aro(.085,.010,K=(*H('#b98a4a'),0),mat='bronce',n=30,m=8,plano='xy'),None,b+[-.01,1.03,.02])
    s.cinta('cab',(0,-.17,-.09),[(.1,.0,-.25),(.32,.12,-.22),(.36,-.05,-.12),(.40,.16,.06),(.30,.1,.2)],.13,H('#3aa58a'),onda=.09,emi=.3); s.cinta(None,b+[.0,1.0,.0],[(.12,-.06,-.05),(.2,.05,.0),(.22,-.06,.05)],.045,H('#3aa58a'),onda=.05)
    for k in range(6):
        a=np.linspace(0,3.6,54)+k*1.05+t*(1.9+.2*k); r=.55+.12*k%.35+.08*np.sin(a*2); P=np.stack([np.cos(a)*r,.35+k*.27+.16*np.sin(a*1.3+k)+0*a,np.sin(a)*r],1); w=np.sin(np.pi*np.linspace(0,1,54))**1.5; s.arco(P,.032*w+.002,(H('#bff5e4')*.55)[None]*w[:,None])
    s.brasas(80,H('#c8fff0'),1.9,.9,(.002,.005),.35,fuerza=1.4,gira=1.6); s.sombra_r=.4
    g=np.random.default_rng(2)
    for k in range(9): a=k*.7+t*1.3; r=.55+.35*g.random(); s.ms.append(hojita(.055,H('#8fae5a')*g.uniform(.6,1.2)).mover(R=rot('y',a*2)@rot('x',a*3+k),p=(math.cos(a)*r,.4+1.2*((k*.13+t*.1)%1),math.sin(a)*r)))
def hojita(r=.05,K=(.2,.5,.1),mat='hoja'):
    u=np.linspace(0,1,8)[:,None]; v=np.linspace(-1,1,5)[None]; w=np.sin(np.pi*u**.8)*.38; return lamina(np.stack([v*w*r,(u-.5)*r*2+0*v,(.18*(v*w)**2*4+.25*(u-.5)**2)*r],2),K,mat)
def d6(s): # ECO sonido
    t=s.t; K=H('#c43d80'); s.pose(pel=(0,.91,0),inc=(.02,.0),md=(-.50,1.14,.30),mi=(.58,1.36,.26),pi=(.15,.05,.12),pd=(-.17,.05,-.08),gi=-.1,cab=(.22,-.02),ci=(.9,-.5,0)); s.cuerpo(manos=(.9,.05),ojos=False)
    s.pon(aro(.151,.030,K=(*H('#f4e6ee'),0),mat='paño',n=44,m=10).mover(e=(.97,1,1.03)),'cab',(0,.022,0),rot('x',.05)); s.cinta('cab',(.03,.02,-.155),[(.05,-.08,-.12),(.12,-.10,-.10),(.13,.02,-.06),(.12,-.08,.0)],.055,H('#f4e6ee'),fase=1); s.cinta('cab',(-.03,.02,-.155),[(-.02,-.10,-.12),(-.10,-.12,-.08),(-.10,.0,-.05)],.05,H('#f4e6ee'),fase=2)
    s.pon(esfera(r=.085,n=14,m=18,K=(*H('#2a1020'),0),mat='pelo'),'cab',(0,.15,-.09)); s.pon(esfera(r=.155,n=18,m=26,K=(*H('#2a1020'),0),mat='pelo',e=(.98,1.02,.95)),'cab',(0,.030,-.022))
    s.pon(torno([(.0,.03),(.10,.045),(.12,.02),(.40,.012),(.46,.02),(.485,-.03),(.46,-.045),(.0,-.02)],64,(*H('#c98f3c'),0),'bronce'),'pec',(0,.20,-.24),rot('x',math.pi/2)); s.pon(aro(.49,.022,K=(*H('#5a3416'),0),mat='madera',n=64,m=10,plano='xy'),'pec',(0,.20,-.25))
    s.tunica(1.04,.46,.10,.33,K*.75,pl=12,am=.10,emi=.4); s.peto(K*.6,'paño',1.03); s.cinto(K=H('#f0c060'),mat='oro',h=.018,hebilla=None); s.brazal('id',K=(1,.72,.35),mat='oro',a=.70,b=.94)
    b=s.j['md']; R,_=s.marco('md'); s.pon(tubo([b+[.05,-.12,-.08],b+[-.10,.32,.10]],.013,n=6,m=8,K=(*H('#6a3b20'),0),mat='madera')); s.pon(esfera(r=.062,n=14,m=18,K=(*H('#f2dcc8'),0),mat='paño',e=(1,.9,1)),None,b+[-.115,.36,.115])
    c=s.j['mi']+np.array([0,.10,.10]); m=s.mat('an','luz',emi=2.4)
    for k in range(5): f=(k/5+t*.45)%1; r=.07+.36*f; s.fx.append((lambda r,f:lambda w,R,cc,Z:w.cinta(R,cc,Z,s.mundo(np.stack([np.cos(q:=np.linspace(0,TAU,90))*r,np.sin(q)*r,q*0+.22*f+.018*np.sin(q*14+t*20)*(1-f)],1)@rot('x',-.25).T@rot('y',.25).T+c),.010+.016*(1-f),mix(s.col,(1,1,1),.35)*4.2*(1-f)**1.6*min(1,f*8)))(r,f))
    s.halo(c,.13,s.col*1.4); s.luz(c,1.8,s.col*.7); s.brasas(60,s.col2,1.9,.8,fuerza=1.8)
def d7(s): # ASCUA fuego
    t=s.t; s.pose(pel=(0,.91,0),inc=(.0,.03),md=(-.42,1.12,.22),mi=(.42,1.30,.40),pi=(.18,.05,.12),pd=(-.19,.05,-.10),gi=.15,cab=(.1,.03)); s.cuerpo(K=(.035,.018,.014),manos=(1.,.05),venas=3.6)
    s.capa(1.22,.17,.52,H('#3a0d06'),emi=5.,jir=.20,sop=.35); s.tunica(1.03,.40,.10,.27,H('#5a1a0a'),pl=9,am=.12,emi=3.,jir=.12); s.cinto(K=H('#2a120a')); s.hombrera('id',.070,H('#a85a2a'),'cobre'); s.brazal('id',K=H('#b0622c'),mat='cobre'); s.peto(H('#6a2410'),'cuero',1.03)
    c=s.j['cab']; P=[c+[x,y,z] for x,y,z in((0,.06,-.03),(-.075,.03,-.06),(.075,.03,-.06),(0,.02,-.12),(-.04,.09,.03),(.04,.09,.03))]; s.fuego(P,[.30,.22,.22,.24,.18,.18],2.6,tapa=.25); s.luz(c+[0,.3,0],2.6,H('#ff8a30')*1.4)
    b=s.j['md']; s.pon(tubo([b+[.03,-.98,-.04],b+[-.02,.62,.03]],[.014,.017,.015],n=10,m=9,K=(*H('#3a2214'),0),mat='madera')); T=b+np.array([-.02,.62,.03])
    for k in range(4): a=k*math.pi/2; s.pon(tubo([T+[math.cos(a)*.02,-.02,math.sin(a)*.02],T+[math.cos(a)*.10,.08,math.sin(a)*.10],T+[math.cos(a)*.085,.20,math.sin(a)*.085]],[.010,.010,.004],n=9,m=7,K=(*H('#b0622c'),0),mat='cobre'))
    s.fuego([T+[0,.02,0],T+[.02,.04,.03]],[.24,.17],3.0,tapa=.2); s.luz(T+[0,.18,0],2.8,H('#ff8a30')*1.5); h=s.j['mi']+np.array([.02,.10,.06]); s.fuego([h],[.15],3.,tapa=.2); s.luz(h+[0,.1,0],1.8,H('#ff8a30')*.8)
    for k in range(5): a=k*1.25+.4; q=np.array([math.cos(a)*.62,.0,math.sin(a)*.55]); s.ms.append(roca(.045,k,2,K=(.05,.03,.025),mat='basalto').mover(p=q+[0,.02,0])); s.fuego([q],[.11+.03*(k%2)],2.4,tapa=.2,fase=[k*13])
    s.brasas(150,H('#ff9a3a'),2.3,.75,(.003,.009),.5,fuerza=5)
def d8(s): # CALDERA lava
    t=s.t; s.masa=1.62; lv=s.mat('la','lava',emi=2.3,frec=6.5,a=.05,b=.12); s.pose(pel=(0,.89,0),inc=(0,.04),mi=(.56,.98,.34),md=(-.56,.98,.34),pi=(.28,.05,.08),pd=(-.28,.05,-.05),cab=(0,.05),ci=(1,-.2,-.3),cd=(-1,-.2,-.3)); s.cuerpo(K=(1,1,1),mat=lv,manos=(None,None),ojo='#fff0a0',cint=.088)
    lc=s.mat('lc','lava',emi=3.2,frec=2.2,a=.08,b=.2)
    for l in'id': s.pon(roca(.215,3 if l=='i' else 4,3,.30,(1.05,.95,1.1),(1,1,1),lc),'m'+l,(0,.10,0)); s.pon(roca(.17,8 if l=='i' else 9,3,.34,(1.15,.85,1.05),(1,1,1),'basalto').color(H('#3a3230')),'h'+l,(.04 if l=='i' else -.04,.03,0))
    s.pon(roca(.12,12,2,.3,(1.1,1,1.),H('#2c2523'),'basalto'),'cab',(0,.17,-.05))
    for k in range(7): a=k/7*TAU; s.pon(roca(.055,k+20,2,K=H('#2c2523'),mat='basalto'),'cab',(math.cos(a)*.13,.085,math.sin(a)*.13-.02))
    s.tunica(1.02,.46,.17,.36,H('#4a1e10'),mat=s.mat('de','cuero' if False else 'tela','#ff4a10',emi=4.,su=30,sv=60,doble=1),pl=8,am=.08,jir=.12); s.cinto(K=H('#1c1210'),h=.05,r=.098)
    s.fuego([s.j['cab']+[0,.14,-.05]],[.17],2.4,tapa=.2); s.humo([s.j['hi']+[.05,.22,-.10],s.j['hd']+[-.05,.22,-.10],s.j['cab']+[0,.42,-.12]],[.22,.22,.30],(.16,.12,.11),.42)
    for l in'id': s.luz(s.j['m'+l]+[0,0,.22],2.2,H('#ff5a18')*1.3)
    g=np.random.default_rng(8)
    for k in range(5): a=k*1.31+.5; r=.62+.1*(k%2); s.ms.append(torno([(.11+.05*g.random(),.004),(.06,.016),(.0,.018)][::-1],18,(1,1,1,0),lc).mover(p=(math.cos(a)*r,.004,math.sin(a)*r)))
    s.luz((0,.15,.6),2.,H('#ff5a18')*.9); s.brasas(130,H('#ff7a2a'),2.2,.9,(.003,.010),.42,fuerza=5.5)
def d9(s): # HOLLIN humo
    t=s.t; s.pose(pel=(0,.74,-.02),inc=(0,.13),mi=(.40,.86,.36),md=(-.36,1.10,.42),pi=(.26,.05,.24),pd=(-.26,.05,-.26),gi=.35,cab=(-.05,-.04),ci=(1,.2,-.4),cd=(-1,.1,-.4)); s.cuerpo(K=(.028,.026,.030),manos=(.0,.0),ojo='#ffb45a')
    K=H('#2a2830'); s.capucha(K,r=.200,pico=.10,cae=.13); s.cinta('cab',(0,-.13,-.12),[(.12,.0,-.20),(.22,.12,-.16),(.26,-.02,-.10),(.24,.12,-.02)],.12,H('#7a3a1a'),onda=.07)
    u=np.linspace(0,1,8)[:,None]; a=np.linspace(-1.5,1.5,20)[None]; s.pon(lamina(np.stack(np.broadcast_arrays(np.sin(a)*.178,-.035-u*.13,np.cos(a)*.182),2),H('#5a2a14'),'paño'),'cab')
    for x in(1,-1): s.pon(torno([(.052,-.012),(.058,.0),(.052,.014),(.040,.016)],20,(*H('#b98a4a'),0),'bronce'),'cab',(x*.056,.088,.128),rot('x',1.15)@rot('z',-x*.3)); s.pon(esfera(r=.040,n=8,m=14,K=(.25,.12,.05,0),mat='vidrio',e=(1,.3,1)),'cab',(x*.056,.090,.132),rot('x',1.15))
    s.pon(aro(.158,.010,K=(*H('#2a1a10'),0),mat='cuero',n=36),'cab',(0,.082,-.004),rot('x',-.12)); s.capa(.66,.17,.38,K*.8,jir=.35,sop=.42,onda=.06); s.tunica(1.0,.62,.10,.18,K,pl=6,am=.08,jir=.1); s.cinto(K=H('#3a2010')); s.brazal('id',K=H('#3a2415'),mat='cuero',a=.2,aros=3)
    hoja=Polygon([(-.018,0),(.020,0),(.030,.16),(.012,.30),(-.012,.20)])
    for l,sg in(('i',1),('d',-1)): b=s.j['m'+l]; R=hacia((sg*.75,.10,.55 if l=='d' else -.2)); s.pon(extruir(hoja,.012,.004,H('#b8bcc8'),'acero'),None,b+R[:,1]*.06,R); s.pon(tubo([[0,-.07,0],[0,.06,0]],.014,n=4,m=8,K=(*H('#2a1810'),0),mat='cuero'),None,b,R)
    P=[(math.cos(a)*r,.12+.05*(k%3),math.sin(a)*r) for k,(a,r) in enumerate(((.3,.5),(1.5,.45),(2.7,.55),(3.8,.5),(5.0,.5),(5.8,.6)))]; s.humo(P,[.36,.34,.40,.36,.38,.34],(.060,.056,.066),.80,12); s.humo([(-.35,.95,-.35),(.4,1.25,-.4),(.0,1.7,-.45)],[.42,.44,.36],(.05,.047,.055),.55,10); s.brasas(60,H('#ff8a3a'),1.8,.6,(.002,.006),.5,fuerza=4.)
    s.fx.insert(0,lambda w,R,c,Z:w.chispa(R,c,Z,s.mundo([(0,1.2,-1.0)]),1.35,np.array([.16,.105,.085]))); s.luz((-.9,1.9,-.9),2.4,(1.5,.8,.5)); s.luz((.9,1.7,-.9),2.2,(1.1,.65,.45))
def d10(s): # ESCAR hielo
    t=s.t; K=H('#3f5f78'); s.pose(pel=(0,.92,0),inc=(0,.05),md=(-.44,1.10,.24),mi=(.36,1.00,.30),pi=(.19,.05,.16),pd=(-.20,.05,-.12),gi=.2,cab=(-.1,.08)); s.cuerpo(K=(.022,.038,.055),manos=(.5,.0),venas=2.4)
    s.tunica(1.05,.20,.115,.33,K*.7,pl=8,am=.07,jir=.10); s.peto(K*.75,'paño',1.07); s.cinto(K=H('#1a2630')); s.brazal('id',K=H('#c8e4f0'),mat='acero'); s.pon(aro(.10,.055,K=(*H('#dfe9ee'),0),mat='pelo',n=34,m=12).mover(e=(1.3,.9,1.1)),'pec',(0,.165,-.01))
    for k,(x,y,z,r,h,a) in enumerate(((.20,.13,-.02,.045,.34,-.5),(.25,.10,-.06,.035,.24,-.85),(.17,.14,-.09,.035,.27,-.25),(-.20,.13,-.02,.045,.30,.5),(-.25,.10,-.06,.035,.22,.85))): s.pon(cristal(r,h,6,.4,k,H('#bfe9ff')),'pec',(x,y,z),rot('z',a)@rot('x',-.2))
    for k,(a,e_) in enumerate(((-.9,.9),(-.4,1.15),(.1,1.3),(.55,1.1),(1.0,.85))): d=nor([math.sin(a),e_,-.35]); s.pon(cristal(.030,.17+.05*(k%2),5,.6,k+9,H('#e8f8ff')),'cab',d*.125,hacia(d))
    B=caja((.44,.84,.30),b=.05,K=H('#a8dcf4'),mat=s.mat('bl','cristal','#8fdcff',emi=.28,plano=1)); s.pon(B,'pec',(0,.02,-.34),rot('x',.06)); m=s.mat('ma','luz',emi=.55); 
    for A in(tubo([(0,-.32,0),(0,.05,0),(0,.16,0)],[.05,.075,.04],n=8,m=10,K=(.35,.6,.85,0),mat=m),esfera((0,.27,0),.075,12,14,(.35,.6,.85,0),m)): s.pon(A,'pec',(0,.02,-.176),None,(1,1,.10))
    for y,z in((.20,.0),(-.22,.0)): s.pon(cadena(puntos_en(26,lambda u:(.27*math.cos(u*TAU*.5-math.pi*0)*1.0,.0,-.50*math.sin(u*math.pi)))+np.array([0,y,.0]),.020,H('#8a98a6'),'hierro'),'pec',(0,0,-.03))
    b=s.j['md']; R=hacia((-.10,1,.10)); s.pon(cristal(.040,.52,6,.75,3,H('#d8f4ff')),None,b+R[:,1]*.62,R); s.pon(cristal(.026,.22,5,.8,5,H('#d8f4ff')),None,b+R[:,1]*.62,R@rot('z',1.0)); s.pon(cristal(.026,.22,5,.8,6,H('#d8f4ff')),None,b+R[:,1]*.62,R@rot('z',-1.0)); s.pon(tubo([b-R[:,1]*.95,b+R[:,1]*.64],.017,n=8,m=9,K=(*H('#9fd0e6'),0),mat='hielo')); s.halo(b+R[:,1]*.85,.17,s.col*.42); s.luz(b+R[:,1]*.85,1.6,s.col*.4)
    for k in range(9): a=k/9*TAU+.3; s.ms.append(cristal(.030+.02*(k%3),.10+.10*(k%4),5,.6,k+30,H('#cdefff')).mover(R=rot('z',-math.cos(a)*.5)@rot('x',math.sin(a)*.5),p=(math.cos(a)*.60,0,math.sin(a)*.60)))
    s.brasas(150,H('#dff6ff'),2.2,1.0,(.002,.0055),.16,fuerza=1.9,baja=True); s.humo([(.3,.10,.35),(-.4,.10,.1),(0,.10,-.4)],[.34,.36,.38],(.16,.22,.28),.30,7)
def cadena(P,r=.02,K=(.4,.4,.45),mat='hierro',paso=None):
    P=np.asarray(P,float); L_=np.concatenate([[0],np.cumsum(np.linalg.norm(np.diff(P,axis=0),axis=1))]); paso=paso or r*2.5; n=max(2,int(L_[-1]/paso)); u=np.linspace(0,L_[-1],n); C=np.stack([np.interp(u,L_,P[:,i]) for i in range(3)],1); T=np.gradient(C,axis=0); b=aro(r,r*.27,n=14,m=6,K=(*K,0),mat=mat,plano='xy').mover(e=(.72,1.25,1)); o=[]
    for i in range(n): o.append(b.mover(R=hacia(T[i],(0,0,1))@rot('y',math.pi/2*(i%2)),p=C[i]))
    return o
def d11(s): # ABISAL buzo
    t=s.t; s.masa=1.36; K=H('#6a6246'); lona=s.mat('lo','tela','#0f7f8c',su=50,sv=50,pel=.5); s.pose(pel=(0,.90,0),inc=(0,.02),md=(-.56,1.16,.24),mi=(.46,.98,.34),pi=(.24,.05,.10),pd=(-.24,.05,-.08),gi=.1,cab=(.05,.02),cd=(-.8,-.8,.1)); s.cuerpo(K=K*.55,mat=lona,manos=(None,None),cabeza=False,ojos=False,cint=.088,en=0.)
    br='bronce'; kb=H('#c08a3c'); s.pon(esfera(r=.215,n=26,m=36,K=(*kb,0),mat=br,e=(1,1.02,1)),'cab',(0,.0,0)); s.pon(torno([(.24,-.10),(.255,-.05),(.21,.02),(.15,.05)],36,(*kb*.9,0),br),'pec',(0,.17,0),None,(1.05,1,1.)); vi=s.mat('vi','luz',emi=2.6)
    for a,e_,r in((0,0,.105),(1.35,0,.070),(-1.35,0,.070),(0,1.0,.058)):
        d=np.array([math.sin(a)*math.cos(e_),math.sin(e_),math.cos(a)*math.cos(e_)]); R=hacia(d,(0,0,1) if e_>.5 else (0,1,0)); s.pon(aro(r,.018,K=(*kb*.8,0),mat=br,n=34,m=10),'cab',d*.205,R); s.pon(esfera(r=r*.95,n=10,m=20,K=(*H('#ffd65a')*(1. if a==0 and e_==0 else .55),0),mat=vi,e=(1,.32,1)),'cab',d*.196,R)
        for k in range(6 if r>.08 else 4): q=k/(6 if r>.08 else 4)*TAU; s.pon(esfera(r=.011,n=6,m=8,K=(*kb,0),mat=br),'cab',d*.205+R@np.array([math.cos(q)*(r+.002),.014,math.sin(q)*(r+.002)]))
    for k in(-1,1): s.pon(caja((.012,.20,.012),b=.003,K=(*kb*.7,0),mat=br),'cab',(k*.034,0,.222))
    s.halo(s.j['cab']+s.Rc@np.array([0,0,.24]),.34,H('#ffce5a')*1.1); s.luz(s.j['cab']+s.Rc@np.array([0,0,.40]),2.2,H('#ffce5a')*.9)
    s.pon(tubo([s.j['cab']+[.12,.10,-.16],s.j['cab']+[.30,.0,-.30],s.j['C']+[.25,-.10,-.26],s.j['C']+[.05,-.05,-.22]],.024,n=22,m=10,K=(*H('#2a2f30'),0),mat='cuero')); s.pon(caja((.30,.36,.16),b=.04,K=kb*.55,mat=br),'pec',(0,.0,-.20))
    for l in'id': s.pon(tubo([s.j['k'+l]*.35+s.j['p'+l]*.65,s.j['p'+l]+[0,.02,0]],[.085,.080],n=6,m=16,K=(*kb*.6,0),mat=br)); s.pon(caja((.17,.10,.34),b=.035,K=kb*.55,mat=br),None,s.j['p'+l]+[0,.00,.05]); s.pon(roca(.095,3,3,.12,(1,1.15,.9),K*.5,'cuero',False),'m'+l,(0,.05,0)); s.pon(aro(.075,.018,K=(*kb*.8,0),mat=br,n=24),'m'+l,(0,-.05,0))
    s.cinto(K=H('#2a1a10'),h=.045,r=.098,hebilla='bronce'); b=s.j['md']; R=hacia((-.10,-1,.06)); O=b-R[:,1]*.10; f=lambda P:[O+R@np.asarray(p,float) for p in P]; ki=H('#5a6468')
    s.pon(tubo(f([(0,-.10,0),(0,.98,0)]),[.030,.036],n=8,m=12,K=(*ki,0),mat='viejo')); s.pon(tubo(f([(math.sin(q)*.40,.60+.40*math.cos(q),0) for q in np.linspace(-1.65,1.65,28)]),lambda x:.046-.016*abs(2*x-1),n=28,m=12,K=(*ki,0),mat='viejo'))
    for q in(-1.65,1.65): s.pon(extruir(Polygon([(-.085,-.05),(.085,-.05),(0,.15)]),.06,.014,ki,'viejo'),None,O+R@np.array([math.sin(q)*.40,.60+.40*math.cos(q),0]),R@rot('z',math.pi+(.32 if q>0 else -.32)))
    s.pon(tubo(f([(-.22,.06,0),(.22,.06,0)]),.022,n=5,m=10,K=(*ki,0),mat='viejo')); [s.pon(esfera(r=.034,n=8,m=10,K=(*ki,0),mat='viejo'),None,O+R@np.array([x,.06,0])) for x in(-.22,.22)]; s.pon(aro(.058,.014,K=(*ki,0),mat='viejo',n=22,plano='xy'),None,O-R[:,1]*.16,R); s.pon(cadena([O-R[:,1]*.21,O+[.10,-.16,.16],s.j['C']+[-.10,-.62,.36],s.j['mi']+[-.12,-.26,.06],s.j['mi']+[0,.02,.0],s.j['mi']+[.04,-.30,.05],s.j['mi']+[.06,-.62,.08]],.022,ki,'viejo'))
    g=np.random.default_rng(3); n=46; f_=g.random((n,4)); u=(f_[:,0]+t*.16*(.6+f_[:,1]))%1; P=np.stack([np.cos(f_[:,2]*TAU)*(.3+.6*f_[:,3])+.04*np.sin(t*2+f_[:,1]*20),u*2.2,np.sin(f_[:,2]*TAU)*(.3+.6*f_[:,3])],1)
    for p,q in zip(P,f_[:,1]): s.ms.append(esfera(r=.010+.022*q**2,n=8,m=10,K=(.7,.95,1.),mat='vidrio').mover(p=p))
    s.humo([(.35,.10,.35),(-.4,.08,.1),(0,.10,-.4)],[.42,.44,.46],H('#0a5a66')*.55,.35,8)
def d12(s): # BRUMA niebla
    t=s.t; K=H('#c9c4e0'); y=.05+.02*math.sin(t*1.2); s.pose(pel=(0,.94+y,0),inc=(.02,.0),md=(-.36,1.22,.34),mi=(.44,1.34,.20),pi=(.06,.20,.0),pd=(-.06,.18,-.02),gi=-.15,cab=(.18,.10),ci=(.9,-.7,0),cd=(-.8,-.8,0)); s.cuerpo(K=H('#6a6684')*.5,manos=(.9,.9),pies=False,ojo='#ffffff',venas=1.2,en=.6)
    s.tunica(1.10,.10,.10,.40,K*.42,pl=14,am=.10,n=26,emi=.25,jir=.25,vuela=.10); s.peto(K*.45,'paño',1.04,(.17,-.22)); s.pon(torno([(.002,.10),(.10,.095),(.135,.02),(.17,.0),(.37,-.045),(.36,-.055),(.15,-.018),(.10,.0)],56,(*K*.40,0),'paño',onda=lambda u,a:1+.05*u*np.sin(a*3+t)),'cab',(0,.085,-.01),rot('x',-.12)); s.pon(aro(.132,.014,K=(*H('#5a5480'),0),mat='paño',n=36),'cab',(0,.115,-.01),rot('x',-.12))
    u=np.linspace(0,1,22)[:,None]; a=np.linspace(-2.7,2.7,40)[None]; r=.345+.05*np.sin(u*2)-.03*u; s.pon(lamina(np.stack([np.sin(a)*r*(1+.03*np.sin(a*9+t)),.02-u*.95+0*a,-np.cos(a)*r*.96*(1+.03*np.sin(a*7-t))-.12*u],2)[:,8:-8],K*.7,s.mat('ve','tela','#ffffff',emi=.10,pel=1.2,su=60,sv=90,doble=1)),'cab',(0,.05,-.02)) if False else None
    for q,f in(((.10,-.02,-.10),0),((-.10,-.02,-.10),2.)): s.cinta('cab',q,[(q[0]*1.0,-.22,-.10),(q[0]*1.2,-.26,-.10),(q[0]*2,-.22,-.16),(q[0]*2,-.10,-.22)],.17,K*.55,onda=.04,fase=f)
    P=[(math.cos(a)*r,h,math.sin(a)*r) for a,r,h in((0,.45,.14),(1.05,.5,.18),(2.1,.45,.14),(3.14,.5,.18),(4.2,.5,.15),(5.2,.45,.17),(.6,.6,.45),(2.6,.62,.5),(4.7,.6,.55))]; s.humo(P,[.42]*6+[.38]*3,H('#cfc8ee')*.50,.55,8); s.humo([s.j['md']+[-.05,.10,.10],s.j['mi']+[.05,.10,.06]],[.20,.20],H('#e6e2ff')*.7,.5,12); s.halo(s.j['mi']+[.05,.1,.06],.25,s.col*.6); s.brasas(70,H('#e9e6ff'),2.0,.9,(.003,.007),.13,fuerza=1.3); s.luz((0,.35,.55),2.,H('#b9b4e6')*.55)
def d13(s): # CEIBA plantas
    t=s.t; s.masa=1.30; K=H('#7a5a38'); V=H('#5f9a3a'); s.enc=(5.0,1.14); s.pose(pel=(0,.92,0),inc=(0,.02),md=(-.52,1.26,.34),mi=(.54,1.06,.24),pi=(.24,.05,.08),pd=(-.24,.05,-.06),cab=(-.08,.03),ci=(1,-.2,-.4),cd=(-1,-.4,-.2)); s.cuerpo(K=K*.55,mat='corteza',manos=(.9,.9),ojo='#e6ff9a',en=.7)
    g=np.random.default_rng(13); R,c=s.marco('cab'); hojas=[]
    def rama(P,d,L_,r,niv):
        d=nor(d); Q=P+d*L_; m=(P+Q)/2+g.standard_normal(3)*L_*.10; s.pon(tubo([P,m,Q],[r,r*.8,r*.52],n=8,m=8,K=(*K*.5,0),mat='corteza'))
        if niv==0:
            for _ in range(10): hojas.append((Q+g.standard_normal(3)*.075,g.uniform(.040,.066)))
            return
        for _ in range(3 if niv>1 else 2): rama(Q,d+g.standard_normal(3)*.62+[0,.25,0],L_*g.uniform(.62,.85),r*.55,niv-1)
    for a,e_ in((-.95,.75),(-.35,1.1),(.30,1.15),(.95,.8),(0,.95)): d=np.array([math.sin(a)*1.1,e_,-.18 if a else -.5]); rama(c+d/np.linalg.norm(d)*.13,d,.21,.034,2)
    lj=[hojita(1.,V*q) for q in(.55,.85,1.2)]
    for k,(p,r) in enumerate(hojas): s.ms.append(lj[k%3].mover(R=rot('y',g.uniform(0,6.3))@rot('x',g.uniform(-1.6,1.6))@rot('z',.15*math.sin(t*1.5+k)),e=r,p=p))
    for l,sg in(('i',1),('d',-1)):
        p=s.j['p'+l]; 
        for k in range(6): a=k/6*TAU+.3; q=np.array([math.cos(a),0,math.sin(a)]); s.pon(tubo([p+[0,.16,0],p+q*.07+[0,.05,0],p+q*.17+[0,.018,0],p+q*(.27+.05*(k%2))+[0,.0,0]],[.046,.044,.028,.006],n=12,m=9,K=(*K*.5,0),mat='corteza'))
        s.pon(roca(.115,6,2,.3,(1.1,.8,1.),K*.55,'corteza'),'h'+l,(sg*.03,.02,0))
        A,B=s.j['e'+l],s.j['m'+l]; a=np.linspace(0,TAU*2.3,40); u=np.linspace(0,1,40)[:,None]; Q=hacia(B-A); s.pon(tubo(A+(B-A)*u+(np.stack([np.cos(a),0*a,np.sin(a)],1)*.060)@Q.T,.010,n=40,m=7,K=(*V*.6,0),mat='hoja'))
        for k in range(5): s.ms.append(lj[k%3].mover(R=rot('y',k*2.)@rot('x',.8),e=.045,p=A+(B-A)*(k+.5)/5+Q@np.array([math.cos(k*3)*.075,0,math.sin(k*3)*.075])))
    q=s.j['md']+np.array([-.02,.12,.08]); s.halo(q,.14,s.col2*.7); s.luz(q,1.8,s.col2*.5)
    for k in range(3): a=np.linspace(0,1,24); s.pon(tubo(np.stack([-.62+.16*k+.05*np.sin(a*7+k+t),a*(.55+.12*k),.35-.28*k+.06*np.cos(a*6+t+k)],1),lambda x:.020*(1-x)+.004,n=24,m=8,K=(*V*.5,0),mat='hoja'))
    for k in range(12): a=k*2.4+t*.35; r=.5+.45*g.random(); s.ms.append(lj[k%3].mover(R=rot('y',a*2)@rot('x',a*3),e=.045,p=(math.cos(a)*r,2.1*((k*.083-t*.06)%1),math.sin(a)*r)))
    s.brasas(70,s.col2,2.2,.9,(.003,.008),.14,fuerza=2.2)
def seta(r=.1,h=.12,K=(.6,.2,.6),K2=(.8,.8,.7),sem=0,luz='luz2'):
    g=np.random.default_rng(sem); o=[tubo([(0,0,0),(.01*g.uniform(-1,1),h*.6,0),(0,h,0)],[r*.26,r*.18,r*.20],n=9,m=10,K=(*K2,0),mat='mate'),torno([(.001,h+r*.62),(r*.40,h+r*.55),(r*.78,h+r*.30),(r,h-.01*r),(r*.93,h-r*.08),(r*.5,h+r*.04),(r*.2,h)],26,(*K,0),'laca')]
    for k in range(9): a=g.uniform(0,TAU); e=g.uniform(.25,1.2); o.append(esfera(r=r*g.uniform(.06,.12),n=7,m=9,K=(1.,1.,.8),mat=luz,e=(1,.5,1)).mover(R=hacia((math.cos(a)*math.cos(e),math.sin(e)*1.4,math.sin(a)*math.cos(e))),p=(math.cos(a)*math.cos(e)*r*.93,h+math.sin(e)*r*.60,math.sin(a)*math.cos(e)*r*.93)))
    return o
def d14(s): # MICELIA hongos
    t=s.t; s.enc=(4.1,.98); C1=H('#7a2a8a'); s.pose(pel=(0,.86,0),inc=(.02,.02),md=(-.40,1.10,.26),mi=(.52,1.10,.22),pi=(.13,.05,.08),pd=(-.14,.05,-.05),gi=.1,cab=(-.12,.06),ci=(.9,-.7,0)); s.BR=(.27,.255); s.cuerpo(K=(.05,.045,.055),manos=(.9,.1),ojo='#f0ffb0',venas=3.)
    lz=s.mat('ls','luz',emi=3.0); cab=torno([(.002,.215),(.14,.195),(.27,.125),(.345,.020),(.335,-.012),(.24,.012),(.12,.045),(.002,.05)],56,(*C1,0),'laca',onda=lambda u,a:1+.03*np.sin(a*5+1)*u); s.pon(cab,'cab',(0,.075,-.01),rot('x',-.10)@rot('z',.06))
    g=np.random.default_rng(14)
    for k in range(26): a=k*2.39996; q=math.sqrt((k+.5)/26); r=.31*q; y=.215-.17*q**2.2; s.pon(esfera(r=.014+.018*g.random(),n=8,m=10,K=(*mix(s.col,(1,1,.8),.3),0),mat=lz,e=(1,.45,1)),'cab',(r*math.cos(a),.075+y+.004,-.01+r*math.sin(a)),rot('x',-.10)@rot('z',.06)@rot('z',-math.cos(a)*q*.7)@rot('x',math.sin(a)*q*.7))
    for k in range(40): a=k/40*TAU; s.pon(tubo([(math.cos(a)*.10,.05,math.sin(a)*.10),(math.cos(a)*.31,.012,math.sin(a)*.31)],.004,n=3,m=5,K=(*H('#d8c0b0'),0),mat='mate',tapas=False),'cab',(0,.068,-.01),rot('x',-.10)@rot('z',.06))
    s.tunica(1.02,.34,.10,.30,C1*.55,pl=12,am=.12,emi=.8,jir=.08); s.peto(C1*.5,'paño',1.03); s.capa(.62,.16,.34,H('#d6c4a8')*.5,sop=.12,jir=.2); s.cinto(K=H('#4a5a1a'),mat='cuero',hebilla=None)
    b=s.j['mi']; s.pon(tubo([b+[.05,-1.15,-.04],b+[-.02,-.4,.03],b+[.03,.1,-.02],b+[-.02,.42,.02]],[.018,.015,.017,.013],n=18,m=9,K=(*H('#5a4630'),0),mat='corteza')); s.pon(seta(.11,.02,H('#a8d83a'),sem=3,luz=lz),None,b+[-.02,.42,.02]); s.pon(seta(.06,.05,H('#7a2a8a'),sem=5,luz=lz),None,b+[.0,.24,.03],rot('z',-.9)); s.pon(seta(.045,.05,H('#a8d83a'),sem=6,luz=lz),None,b+[.0,.30,.0],rot('z',.9)); s.luz(b+[0,.55,.1],2.2,s.col*.8); s.halo(b+[-.02,.52,.06],.26,s.col*.5)
    for k in range(11): a=k*2.4+.5; r=.48+.36*g.random(); q=.05+.07*g.random(); s.pon(seta(q,q*1.7,(H('#a8d83a'),H('#7a2a8a'),H('#c46ad0'))[k%3]*.8,sem=k+20,luz=lz),None,(math.cos(a)*r,0,math.sin(a)*r),rot('z',g.uniform(-.25,.25)))
    s.brasas(150,mix(s.col,s.col2,.3),1.9,.95,(.003,.010),.13,fuerza=2.0,gira=.9); s.luz((0,.2,.55),1.8,s.col*.5)
def loba(t,K=(.02,.018,.022),mat='pelo',ojo=(1,.8,.5),oj='luz',e=1.,paso=0.,boca=.25,alza=.0):
    """loba de tinta mirando a +Z"""
    o=[]; T=lambda P,r,k=12,m=11,KK=K,mm=mat,**q:o.append(tubo(P,r,n=k,m=m,K=(*KK,0),mat=mm,**q)); b=.012*math.sin(t*3)
    T([(0,.60+b,-.42),(0,.63+b,-.15),(0,.64+b,.15),(0,.70+b,.36)],[.115,.135,.165,.13],18,14,ovalo=1.12); T([(0,.70+b,.34),(0,.84+alza,.50),(0,.93+alza,.58)],[.135,.115,.085],10,12); h=np.array([0,.96+alza,.63]); o.append(esfera(r=.100,n=14,m=18,K=(*K,0),mat=mat,e=(.95,.90,1.05)).mover(p=h)); T([h+[0,-.015,.06],h+[0,-.032,.16],h+[0,-.040,.235]],[.064,.045,.028],9,10); T([h+[0,-.055,.05],h+[0,-.070-boca*.16,.13],h+[0,-.074-boca*.30,.195]],[.045,.030,.018],8,9)
    for l in(1,-1):
        o.append(tubo([h+[l*.052,.06,-.02],h+[l*.070,.135,-.035],h+[l*.076,.195,-.045]],[.036,.028,.003],n=8,m=8,K=(*K,0),mat=mat)); o.append(esfera(r=.017,n=8,m=9,K=(*ojo,0),mat=oj,e=(1.2,.6,.7)).mover(R=rot('z',l*.35),p=h+[l*.043,.022,.078]))
        for z,fa,z2 in((.26,0,.0),(-.34,math.pi,-.05)):
            q=paso*math.sin(t*5+fa+(math.pi if l<0 else 0)); T([(l*.085,.56,z),(l*.095,.36,z+(.06 if z<0 else -.02)+q*.10),(l*.09,.18,z+z2+q*.18-(.05 if z<0 else 0)),(l*.09,.035,z+q*.24+z2)],[.075 if z<0 else .062,.045,.026,.028],13,10); o.append(esfera(r=.037,n=8,m=10,K=(*K,0),mat=mat,e=(1,.6,1.4)).mover(p=(l*.09,.024,z+q*.24+z2+.03)))
        for k in range(3): o.append(cono(.006,.045,6,(.9,.85,.75,0),'hueso',0,4).mover(R=rot('x',math.pi*.98),p=h+[l*.018,-.052,.13+.032*k]))
    T([(0,.64+b,-.46),(.02*math.sin(t*2),.60,-.62),(.05*math.sin(t*2),.46,-.78),(.07*math.sin(t*2),.38,-.90)],[.05,.075,.065,.006],14,11)
    g=np.random.default_rng(3)
    for k in range(70): u=g.random(); a=g.uniform(-2.0,2.0); z=mix(-.40,.42,u); p=np.array([math.sin(a)*.135,.66+math.cos(a)*.13+(.09 if z>.2 else 0),z]); o.append(cono(.022,g.uniform(.07,.12),6,(*K,0),mat,0,4).mover(R=hacia((math.sin(a)*.42,math.cos(a)*.22,-1.2)),p=p))
    return [m.mover(e=e) for m in o]
def d15(s): # JAURIA bestias
    t=s.t; s.enc=(4.9,1.0); K=H('#7a3a28'); s.pose(pel=(-.16,.80,.0),inc=(.0,.12),md=(-.62,1.00,.34),mi=(.26,1.02,.30),pi=(.10,.05,.26),pd=(-.42,.05,-.18),gi=.25,cab=(-.05,-.02),cd=(-1,.2,-.4)); s.cuerpo(K=(.05,.03,.024),manos=(.65,.7),ojo='#ffd890',venas=2.2)
    pe='pelo'; g=np.random.default_rng(15)
    s.capucha(K*.5,mat=pe,r=.205,pico=.02,cae=.12)
    for l in(1,-1): s.pon(tubo([(l*.10,.15,-.03),(l*.135,.25,-.05),(l*.145,.325,-.06)],[.050,.038,.004],n=9,m=9,K=(*K*.5,0),mat=pe),'cab')
    s.pon(tubo([(0,.155,.10),(0,.150,.19),(0,.125,.275)],[.066,.050,.030],n=9,m=11,K=(*K*.5,0),mat=pe),'cab'); s.pon(esfera(r=.022,n=8,m=10,K=(.01,.01,.01),mat='laca'),'cab',(0,.130,.302))
    for l in(1,-1): s.pon(esfera(r=.014,n=8,m=9,K=(1,.75,.3),mat='luz2',e=(1.2,.6,.7)),'cab',(l*.055,.185,.150)); [s.pon(cono(.008,.055,6,(.9,.86,.74,0),'hueso',0,4),'cab',(l*(.030+.004*k),.115,.215-.035*k),rot('x',math.pi)) for k in range(3)]
    for k in range(46): a=g.uniform(-2.7,2.7); r=.165; p=np.array([math.sin(a)*r*1.25,.145+g.uniform(-.03,.03),math.cos(a)*r*.85-.02]); s.pon(cono(.026,g.uniform(.10,.17),6,(*K*g.uniform(.35,.65),0),pe,0,4),'pec',p,hacia((math.sin(a)*1.0,-.55,math.cos(a)*.9)))
    s.capa(.72,.19,.40,K*.42,mat=pe,jir=.35,sop=.24); s.tunica(1.0,.62,.10,.20,K*.55,mat='cuero',pl=6,am=.08,jir=.16); s.cinto(K=H('#2a1610')); s.peto(K*.45,'cuero',1.03); s.brazal('id',K=K*.6,mat='cuero',aros=3); s.greba('id',K=K*.5,mat='cuero')
    for l in'id':
        for k in range(3): s.pon(cono(.010,.15,8,(*H('#f4e4c8'),0),'hueso',.9,8),'m'+l,((k-1)*.028,.085,.0),rot('x',.15))
    s.pon([m_.mover(R=rot('y',-.35),p=(.50,0,.05)) for m_ in loba(t,(.022,.018,.022),e=.98,paso=.10,ojo=(1,.55,.2),boca=.3)]); s.luz((.5,1.0,.9),1.2,H('#ff9a4a')*.25)
    for a,b_ in(((-.80,1.22,.42),(-.52,.70,.62)),((-.74,1.28,.45),(-.44,.76,.65)),((-.86,1.16,.39),(-.60,.64,.59))): u=np.linspace(0,1,22)[:,None]; P=np.asarray(a)*(1-u)+np.asarray(b_)*u+np.array([-.10,0,.10])*np.sin(u*np.pi); s.arco(P,.012*np.sin(np.pi*u[:,0]),(H('#ffb089')*2.2)[None]*np.sin(np.pi*u))
    s.brasas(60,H('#ff9a70'),1.8,.9,(.002,.006),.4,fuerza=1.8)
def d16(s): # OMBRA sombra
    t=s.t; mb=s.mat('so','sombra','#8a5cff',emi=1.5); s.pose(pel=(0,.90,0),inc=(-.02,.08),md=(-.50,1.02,.34),mi=(.46,1.30,.34),pi=(.20,.05,.16),pd=(-.22,.05,-.16),gi=.2,cab=(-.12,.10),cd=(-1,.1,-.3)); s.cuerpo(K=(.002,.002,.004),mat=mb,manos=(1.,1.),ojo='#d8ccff',en=0.)
    g=np.random.default_rng(16); s.capucha((.004,.003,.008),mat=s.mat('sc','sombra','#7a4cf5',emi=1.1,doble=1),r=.205,pico=.15,cae=.18)
    s.capa(1.30,.18,.66,(.004,.003,.008),mat=f'sc{s.n}',jir=.42,sop=.42,onda=.09,n=(30,44))
    for k in range(15): a=k/15*TAU+.2; r0=.10+.06*g.random(); h=.35+.55*g.random(); ph=g.uniform(0,6); u=np.linspace(0,1,16); s.pon(tubo(np.stack([np.cos(a)*(r0+.42*u+.05*np.sin(u*7-t*2+ph)),.02+h*u**1.4,np.sin(a)*(r0+.36*u+.05*np.cos(u*6-t*2.2+ph))-.06],1),lambda x:.052*(1-x)**.8+.002,n=16,m=8,K=(.002,.002,.004,0),mat=mb))
    for l in(1,-1): # manos de sombra que salen del piso
        for q in range(2): b=np.array([l*(.62+.10*q),0,-.35+.45*q]); u=np.linspace(0,1,14)[:,None]; P=b+np.concatenate([-l*.10*np.sin(u*3+t+q),(.55+.35*q)*u,.05*np.cos(u*4+t)],1); s.pon(tubo(P,[.05,.034,.030],n=14,m=9,K=(.002,.002,.004,0),mat=mb)); e_=P[-1]; [s.pon(tubo([e_,e_+[-l*.02+.032*(k-1.5),.07,.02],e_+[-l*.06+.045*(k-1.5),.13,.07+.02*math.sin(t*2+k)]],[.018,.013,.002],n=7,m=7,K=(.002,.002,.004,0),mat=mb)) for k in range(4)]
    s.humo([(math.cos(a)*.42,.10,math.sin(a)*.42) for a in np.arange(6)*1.05],[.40]*6,(.018,.012,.045),.88,9); s.humo([(0,.9,-.55),(.3,1.4,-.6),(-.3,1.3,-.6)],[.62,.52,.52],(.030,.020,.085),.50,7); s.brasas(80,H('#8a6cff'),2.1,.8,(.002,.006),.22,fuerza=2.4)
    s.fx.insert(0,lambda w,R,c,Z:w.chispa(R,c,Z,s.mundo([(0,1.25,-1.0),(0,.4,-1.0)]),np.array([1.25,1.1]),np.array([[.13,.075,.36],[.06,.035,.17]]))); s.luz((0,1.6,-1.1),2.6,(.55,.32,1.5))
def oveja(t,fase=0.):
    y=.10*abs(math.sin(t*3+fase)); o=[]; g=np.random.default_rng(4)
    for k in range(16): d=nor(g.standard_normal(3)); o.append(esfera(r=.050,n=8,m=10,K=(1.,.93,.75),mat='luzov').mover(p=d*[.062,.045,.085]+[0,.15+y,0]))
    o.append(esfera(r=.042,n=10,m=12,K=(.05,.05,.12),mat='mate',e=(.85,1,1.2)).mover(p=(0,.185+y,.125)))
    for l in(1,-1): o.append(esfera(r=.008,n=6,m=8,K=(1,1,1),mat='luz').mover(p=(l*.020,.195+y,.170))); [o.append(tubo([(l*.04,.10+y,z),(l*.045,.02+y*.8,z+.02*math.sin(t*6+z*20))],.011,n=4,m=7,K=(.05,.05,.12,0),mat='mate')) for z in(.05,-.05)]
    return o
def d17(s): # VIGILIA sueños
    t=s.t; K=H('#34408f'); s.w.mats.pon('luzov','luz',emi=1.5); s.pose(pel=(0,.94,0),inc=(.0,.0),md=(-.50,1.16,.26),mi=(.40,1.40,.30),pi=(.10,.05,.05),pd=(-.12,.05,-.03),gi=.0,cab=(.10,.12),ci=(.9,-.6,0),cd=(-.9,-.5,0)); s.cuerpo(K=(.03,.032,.07),manos=(.9,.15),ojos=False,venas=2.)
    lo=s.mat('lu','luz',emi=3.2)
    for l in(1,-1): a=np.linspace(-1.,1.,12); s.pon(tubo(np.stack([l*.062+a*.034,-.004-.012*np.cos(a*1.5),np.sqrt(np.maximum(.171**2-(l*.062+a*.034)**2,0))+.002],1),.0055,n=12,m=7,K=(*H('#dfe4ff'),0),mat=lo),'cab')
    s.pon(esfera(r=.032,n=12,m=16,K=(*H('#ffe9a8'),0),mat=lo,e=(.62,1.1,.35)),'cab',(0,.088,.148),rot('x',-.45)); s.pon(aro(.046,.006,K=(1,.78,.36,0),mat='oro',n=26,plano='xy').mover(e=(.8,1.2,1)),'cab',(0,.088,.146),rot('x',-.45))
    M_=Point(0,0).buffer(.20,64).difference(Point(.0,.085).buffer(.178,64)); s.pon(extruir(M_,.026,.007,(1,.78,.36),'oro'),'cab',(0,.375,-.03),rot('x',-.10)); s.pon(tubo([(0,.15,-.03),(0,.20,-.03)],.010,n=4,m=8,K=(1,.78,.36,0),mat='oro'),'cab'); s.pon(esfera(r=.026,n=8,m=10,K=(1,.95,.7),mat=lo),'cab',(0,.42+.01*math.sin(t*2),-.01))
    s.pon(esfera(r=.182,n=18,m=26,K=(*H('#1a1f52')*.8,0),mat='pelo',e=(1.,1.03,.98)),'cab',(0,.022,-.028)); 
    for x,f in((.10,0),(-.10,1.6),(.03,.8),(-.03,2.4)): s.cinta('cab',(x,.02,-.15),[(x*.4,-.22,-.05),(x*.3,-.26,-.04),(x*.4,-.24,-.07),(x*.4,-.12,-.05)],.085,H('#1a1f52')*.9,mat='pelo',onda=.035,fase=f)
    s.tunica(1.12,.06,.105,.36,K*.55,pl=13,am=.10,n=26,emi=.5); s.peto(K*.55,'paño',1.04,(.17,-.20)); s.cinto(K=(1,.78,.36),mat='oro',h=.012,hebilla=None); s.capa(1.22,.17,.40,H('#12163f'),jir=.0,sop=.12,atras=.12,emi=.0)
    for l in'id': A,B,C_=s.j['h'+l],s.j['e'+l],s.j['m'+l]; s.pon(tubo([A,B,mix(B,C_,.5),mix(B,C_,.86)],[.058,.066,.092,.135],n=16,m=20,K=(*K*.55,0),mat='paño',tapas=False)); s.ms[-1].doble=True
    g=np.random.default_rng(17); st=g.random((60,3)); 
    P=np.stack([(st[:,0]-.5)*.62,.15+st[:,1]*1.0,.33-0*st[:,2]],1); b=s.j['mi']; q=b+np.array([.02,-.34,.06]); s.pon(cadena([b+[.01,.02,.04],b+[.02,-.12,.05],q+[0,.12,0]],.009,(1,.78,.36),'oro')); s.pon(torno([(.02,.12),(.05,.10),(.055,.085)],20,(1,.78,.36,0),'oro'),None,q); s.pon(torno([(.055,-.085),(.05,-.10),(.015,-.12)],20,(1,.78,.36,0),'oro'),None,q); [s.pon(tubo([q+[math.cos(a)*.052,-.085,math.sin(a)*.052],q+[math.cos(a)*.066,0,math.sin(a)*.066],q+[math.cos(a)*.052,.085,math.sin(a)*.052]],.005,n=8,m=6,K=(1,.78,.36,0),mat='oro')) for a in np.arange(6)*TAU/6]; s.pon(esfera(r=.042,n=12,m=16,K=(1,.94,.72),mat=s.mat('ln','luz',emi=6.)),None,q); s.halo(q,.24,H('#ffe2a0')*.9); s.luz(q+[0,0,.1],2.2,H('#ffdc98')*.9)
    for k,(a,r) in enumerate(((.9,.78),(-.55,.80),(2.3,.70))): s.pon([m_.mover(R=rot('y',a*.8+.6),p=(math.sin(a)*r,.0,math.cos(a)*r),e=1.05) for m_ in oveja(t,k*1.3)]); s.luz((math.sin(a)*r,.22,math.cos(a)*r),.9,H('#ffe2a0')*.25)
    s.brasas(110,H('#ffeec0'),2.3,.95,(.002,.0065),.07,fuerza=2.6)

def careta(K=(.9,.88,.84),K2=(.8,.6,.2),ojo=(.01,.01,.01),mat='porcelana',emi=None,rasgo=0,e=1.):
    """mascara de teatro: cascara de la cara con ojos y un dibujo"""
    a=np.linspace(-1.35,1.35,26)[None]; b=np.linspace(-1.25,1.05,24)[:,None]; r=.183*e; X=np.sin(a)*np.cos(b)*r*.95; Y=np.sin(b)*r*1.12+0*a; Z=np.cos(a)*np.cos(b)*r*1.0+.028*np.exp(-((a/.20)**2+((b+.05)/.30)**2)); o=[lamina(np.stack([X,Y,Z],2),K,mat)]
    for l in(1,-1): a_=l*.40; o.append(esfera(r=.047*e,n=10,m=16,K=(*ojo,0),mat='luz' if max(ojo)>.3 else 'mate',e=(1,.5,.22)).mover(R=rot('y',a_)@rot('z',-l*.32),p=(math.sin(a_)*r*.99,.030*e,math.cos(a_)*r*1.0)))
    if rasgo>=0:
        for l in(1,-1): t=np.linspace(0,1,16); aa=l*(.40+.10*np.sin(t*3)); bb=mix(-.02,-.75,t); o.append(tubo(np.stack([np.sin(aa)*np.cos(bb)*r*.98,np.sin(bb)*r*1.12,np.cos(aa)*np.cos(bb)*r*1.02+.004],1),.0045*e,n=16,m=6,K=(*K2,0),mat='oro'))
        t=np.linspace(-1,1,18); aa=t*.42; bb=-.62-.10*(1-t*t)*(1 if rasgo%2 else -1); o.append(tubo(np.stack([np.sin(aa)*np.cos(bb)*r*.98,np.sin(bb)*r*1.12,np.cos(aa)*np.cos(bb)*r*1.02+.004],1),.0055*e,n=18,m=6,K=(*(K2 if rasgo!=1 else (.5,.02,.05)),0),mat='oro' if rasgo!=1 else 'laca'))
    return o
def d18(s): # ANTIFAZ copia
    t=s.t; K=H('#7a1024'); s.pose(pel=(0,.92,0),inc=(.03,.03),md=(-.56,1.22,.24),mi=(.22,1.10,.32),pi=(.15,.05,.18),pd=(-.18,.05,-.12),gi=.15,cab=(-.12,.04),cd=(-.8,-.8,0)); s.cuerpo(manos=(.7,1.),ojos=False,venas=1.6)
    s.pon(careta(H('#efe6d6')*.9,(1,.74,.32),rasgo=1),'cab',(0,.0,.004)); s.pon(esfera(r=.176,n=18,m=26,K=(.012,.008,.010),mat='pelo',e=(.98,1.05,.98)),'cab',(0,.018,-.024)); s.pon(torno([(.001,.44),(.128,.435),(.136,.42),(.118,.18),(.120,.16),(.215,.150),(.222,.140),(.118,.135)],44,(.014,.010,.012,0),'paño'),'cab',(0,-.02,-.02),rot('x',-.10)@rot('z',.12)); s.pon(aro(.123,.017,K=(*K,0),mat='paño',n=34),'cab',(-.020,.158,-.035),rot('x',-.10)@rot('z',.12))
    s.tunica(1.0,.50,.11,.26,K*.8,pl=5,am=.06,jir=.02,vuela=.12); s.peto(K*.8,'paño',1.07,(.17,-.27)); 
    for l in(1,-1): s.capa(1.0,.14,.24,K*.62,jir=.0,sop=.26,onda=.03) if l>0 else None; u=np.linspace(0,1,8)[:,None]; v=np.linspace(0,1,5)[None]; s.pon(lamina(np.stack(np.broadcast_arrays(l*(.028+.052*v*(1-.4*u)),.165-.27*u-.02*v,.105+.010*np.sin(v*3)-.018*v),2),(.03,.02,.02),'laca'),'pec'); s.pon(esfera(r=.011,n=7,m=9,K=(1,.74,.32,0),mat='oro'),'pec',(l*.040,-.12,.098))
    s.pon(torno([(.050,0),(.062,.05),(.085,.115)],30,(*K*.7,0),'paño',onda=lambda u,a:1+.10*u*np.sin(a*2)),'pec',(0,.17,-.01)); s.ms[-1].doble=True
    for l in'id': A,B=s.j['e'+l],s.j['m'+l]; s.pon(tubo([s.j['h'+l],A,mix(A,B,.82)],[.058,.050,.044],n=14,m=16,K=(*K*.8,0),mat='paño',tapas=False)); s.pon(torno([(.032,0),(.058,.03),(.050,.045),(.066,.07)],26,(.8,.76,.7,0),'paño',onda=lambda u,a:1+.10*np.sin(a*8)*u),None,mix(A,B,.80),hacia(B-A)); s.ms[-1].doble=True
    b=s.j['mi']; s.pon(tubo([b+[.02,.16,.02],b+[-.04,-1.02,.16]],[.013,.011],n=6,m=10,K=(.012,.01,.012,0),mat='laca')); s.pon(esfera(r=.034,n=10,m=14,K=(1,.74,.32,0),mat='oro'),None,b+[.02,.17,.02])
    for k,(x,y,z,kk,ko) in enumerate(((-.66,1.62,.22,H('#3a1a80'),(.75,.5,1.)),(-.90,1.20,.06,H('#8a2408'),(1.,.62,.15)),(-.62,.84,.34,H('#2c7ea0'),(.7,1.,1.)))):
        y+=.03*math.sin(t*1.7+k*2); s.pon([m_.mover(R=rot('y',-.25+.2*math.sin(t+k))@rot('z',.12*math.sin(t*1.3+k)),p=(x,y,z)) for m_ in careta(kk,(1,.74,.32),ko,'laca',rasgo=(k+1)%3 if k!=0 else 2,e=.86)]); s.halo((x,y,z-.05),.20,np.array(ko)*.45); s.luz((x,y,z+.25),1.1,np.array(ko)*.22)
        a=np.linspace(0,1,24); P=np.array(s.j['md'])[None]*(1-a)[:,None]+np.array([x,y,z])[None]*a[:,None]+np.stack([0*a,.10*np.sin(a*np.pi),.06*np.sin(a*np.pi)],1); s.arco(P,.007*np.sin(np.pi*a)+.001,(np.array(ko)*1.6)[None]*np.sin(np.pi*a)[:,None])
    s.brasas(60,(1,.72,.34),2.0,.85,(.002,.006),.12,fuerza=2.)
def d19(s): # CENIT sol
    t=s.t; Ko=(1,.74,.32); Kb=H('#efe8d8'); s.enc=(4.8,1.10); s.pose(pel=(0,.95,0),inc=(0,-.01),md=(-.40,1.26,.22),mi=(.46,1.06,.16),pi=(.14,.05,.10),pd=(-.15,.05,-.04),gi=.05,cab=(-.06,-.03),cd=(-.8,-.8,-.1)); s.cuerpo(K=(.045,.030,.016),manos=(.6,.0),ojo='#fffbe8',venas=3.2)
    s.peto(Ko,'oro',1.10,(.17,-.24)); s.hombrera('id',.100,Ko,'oro',3); s.brazal('id',K=Ko,mat='oro',a=.15); s.greba('id',K=Ko,mat='oro'); s.tunica(1.05,.30,.115,.28,Kb*.55,pl=9,am=.10,vuela=.08); s.capa(1.36,.19,.56,Kb*.60,jir=.0,sop=.34,emi=.0); s.cinto(K=Ko,mat='oro',h=.028)
    for k in range(5): a=(k-2)*.50; s.pon(extruir(Polygon([(-.055,0),(.055,0),(.045,.22),(0,.30),(-.045,.22)]),.012,.004,Ko,'oro'),'pel',(math.sin(a)*.125,.02,math.cos(a)*.105),rot('y',a)@rot('x',math.pi+.18))
    s.pon(torno([(.150,.0),(.176,.02),(.180,.075),(.165,.13),(.110,.175),(.02,.20)],40,(*Ko,0),'oro'),'cab',(0,.045,-.012),None,(.98,1,1.03)); s.pon(extruir(Polygon([(-.025,-.10),(.025,-.10),(.040,.08),(0,.18),(-.040,.08)]),.03,.008,Ko,'oro'),'cab',(0,.09,.168),rot('x',-.20))
    lu=s.mat('ha','luz',emi=2.6); c=(0,.06,-.20); s.pon(aro(.36,.013,K=(1,.86,.52,0),mat=lu,n=90,m=8,plano='xy'),'cab',c); s.pon(aro(.31,.007,K=(*Ko,0),mat='oro',n=80,m=8,plano='xy'),'cab',c)
    for k in range(33): a=k/33*TAU+t*.12; L_=.17 if k%3==0 else .09; s.pon(extruir(Polygon([(-.013,0),(.013,0),(0,L_)]),.010,.003,(1,.84,.48),'oro' if k%3 else lu),'cab',(c[0]+math.sin(a)*.38,c[1]+math.cos(a)*.38,c[2]),rot('z',-a))
    s.halo(s.j['cab']+s.Rc@np.array(c),.62,H('#ffb93a')*.50); b=s.j['md']; R=hacia((-.05,1,.06)); s.pon(tubo([b-R[:,1]*1.18,b+R[:,1]*.62],.017,n=8,m=10,K=(*Ko,0),mat='oro')); s.pon(extruir(Polygon([(-.03,0),(-.085,.12),(-.03,.17),(0,.52),(.03,.17),(.085,.12),(.03,0)]),.030,.010,(1,.92,.66),lu),None,b+R[:,1]*.62,R); s.pon(aro(.055,.012,K=(*Ko,0),mat='oro',n=24),None,b+R[:,1]*.62,R); s.halo(b+R[:,1]*.90,.26,H('#ffd87a')*.8); s.luz(b+R[:,1]*.9,2.4,H('#ffd080')*1.0); s.luz((0,2.0,-.5),2.2,H('#ffc050')*.8)
    s.brasas(90,H('#ffe08a'),2.4,.9,(.002,.007),.16,fuerza=3.)
def d20(s): # PRISMA color
    t=s.t; cols=[H(x) for x in('#ff3a6a','#ff9a2a','#ffe83a','#3aff8a','#2ad0ff','#6a5cff','#e05cff')]; mc=s.mat('cu','cristal','#ff9ae0',emi=.35,plano=0); s.pose(pel=(0,.94,0),inc=(.02,.0),md=(-.52,1.34,.24),mi=(.52,1.16,.24),pi=(.13,.05,.14),pd=(-.15,.05,-.10),gi=-.08,cab=(.08,.0),cd=(-.8,-.8,0),ci=(.9,-.4,0)); s.cuerpo(K=(.50,.42,.62),mat=mc,manos=(.9,.9),ojo='#ffffff',venas=0,en=.9)
    for m_ in s.ms:
        if m_.mat==mc: V=m_.V; h=np.clip(V[:,1]/1.95+.10*np.sin(V[:,0]*5),0,.999)*6; i=h.astype(int); f=(h-i)[:,None]; C_=np.array(cols); k=C_[i]*(1-f)+C_[np.minimum(i+1,6)]*f; m_.K=np.ascontiguousarray(np.concatenate([k*.62+.10,m_.K[:,3:]],1),f4)
    g=np.random.default_rng(20)
    for k in range(16): a=g.uniform(-2.2,2.2); e_=g.uniform(.15,1.3); d=nor([math.sin(a)*math.cos(e_),math.sin(e_)*1.1,-math.cos(a)*math.cos(e_)*.8-.05]); s.pon(cristal(.030+.012*g.random(),g.uniform(.14,.30),5,.45,k,cols[k%7]*.75+.12,'cristal'),'cab',d*.135,hacia(d))
    for l,sg in(('i',1),('d',-1)): [s.pon(cristal(.035,.20-.04*k,5,.5,k+30,cols[(k*2+(sg>0))%7]*.75+.12,'cristal'),'h'+l,(sg*(.02+.03*k),.02,-.02*k),rot('z',-sg*(.45+.35*k))) for k in range(3)]
    for k in range(18): a=k/18*TAU; s.pon(cristal(.030,.30+.10*(k%3),5,.35,k+50,cols[k%7]*.75+.12,'cristal'),'pel',(math.cos(a)*.105,.05,math.sin(a)*.085),rot('y',-a+math.pi/2)@rot('x',math.pi-.45))
    for k in range(7): a=k/7*TAU+t*.8; r=.70; y=1.10+.22*math.sin(a*2+t*.4); p=(math.cos(a)*r,y,math.sin(a)*r); s.ms.append(cristal(.045,.17,6,.4,k+70,cols[k]*.8+.12,'cristal').mover(R=rot('z',.4*math.sin(t+k))@rot('y',t+k),p=p)); s.halo((p[0],p[1]+.08,p[2]),.11,cols[k]*.7)
    q=s.j['md']+np.array([-.02,.14,.10]); s.ms.append(extruir(Polygon([(-.075,-.05),(.075,-.05),(0,.085)]),.11,.006,(.9,.95,1.),'cristal').mover(R=rot('y',.5+t*.5),p=q)); u=np.linspace(0,1,18); s.arco(np.array([-1.25,1.95,.05])[None]*(1-u)[:,None]+q[None]*u[:,None],.010,(np.array([1,1,1.])*3.2)[None]*(.35+.65*u)[:,None])
    for k in range(7): d=nor([1.,-.30+.115*k-.16,.30-.01*k]); P=q[None]+d[None]*(u*1.55)[:,None]; s.arco(P,.006+.024*u,(cols[k]*2.3)[None]*((1-u)**.8)[:,None])
    s.halo(q,.16,(.9,.9,1.)); s.luz(q,2.,np.array([1.,.8,1.])*.6); s.brasas(110,None,2.1,.85,(.002,.006),.2,fuerza=0.01); f=g.random((90,4)); P=np.stack([(f[:,0]-.5)*1.7,((f[:,1]+t*.07)%1)*2.1,(f[:,2]-.5)*1.5],1); s.fx.append(lambda w,R,c,Z:w.chispa(R,c,Z,s.mundo(P),.003+.004*f[:,3],np.array(cols)[np.arange(90)%7]*3.))
def d21(s): # FARO luz
    t=s.t; K=H('#20365e'); s.masa=1.18; s.enc=(4.9,1.12); s.pose(pel=(0,.92,0),inc=(0,.05),md=(-.48,1.12,.28),mi=(.38,1.00,.30),pi=(.19,.05,.10),pd=(-.20,.05,-.06),gi=.1,cab=(-.30,.02)); s.cuerpo(K=(.03,.034,.045),manos=(.3,.0),cabeza=False,ojos=False,venas=1.2,en=.4)
    kb=(1,.74,.34); hr=H('#3a4450'); q='cab'; s.pon(torno([(.0,-.135),(.150,-.130),(.165,-.110),(.150,-.090),(.0,-.085)],36,(*hr,0),'hierro'),q); s.pon(torno([(.0,.34),(.014,.335),(.018,.27),(.05,.235),(.185,.155),(.190,.140),(.0,.135)],36,(*H('#8a2a1c'),0),'viejo'),q); s.pon(esfera(r=.026,n=8,m=12,K=(*kb,0),mat='bronce'),q,(0,.345,0))
    for k in range(8): a=k/8*TAU; s.pon(tubo([(math.cos(a)*.148,-.10,math.sin(a)*.148),(math.cos(a)*.148,.145,math.sin(a)*.148)],.0075,n=4,m=7,K=(*hr,0),mat='hierro'),q)
    s.pon(aro(.150,.006,K=(*hr,0),mat='hierro',n=40),q,(0,.02,0)); L1=s.mat('lz','luz',emi=11.); s.pon(esfera(r=.062,n=14,m=18,K=(1,.90,.62),mat=L1,e=(1,1.35,1)),q,(0,.02,0)); c=s.j['cab']+[0,.02,0]; s.halo(c,.36,H('#ffdf9a')*1.5); s.luz(c,3.2,H('#ffd890')*1.6)
    d=s.Rc@np.array([0,-.02,1.]); d2=-d
    for dd,f in((d,1.),(d2,.55)): u=np.linspace(0,1,24); P=c[None]+dd[None]*(u*3.4)[:,None]; [s.arco(P,.055*w_+u*.62*w_,(H('#ffe3a4')*g_*f)[None]*((1-u)**1.7)[:,None]) for w_,g_ in((1.,.30),(.55,.42),(.22,.7))]
    s.tunica(1.08,.22,.115,.33,K,pl=6,am=.05,jir=.0,mat=s.mat('im','pbr',rug=.38,capa=.5,frec=9,vcol=.4,bache=.06,doble=1)); s.peto(K,f'im{s.n}',1.10,(.17,-.24)); s.capa(.46,.20,.36,K*1.1,mat=f'im{s.n}',sop=.05,atras=.06,onda=.015); s.pon(aro(.115,.050,K=(*K,0),mat=f'im{s.n}',n=34,m=12).mover(e=(1.2,.9,1.08)),'pec',(0,.175,-.005))
    for l in'id': A,B=s.j['e'+l],s.j['m'+l]; s.pon(tubo([s.j['h'+l],A,mix(A,B,.86)],[.070,.062,.058],n=14,m=16,K=(*K,0),mat=f'im{s.n}',tapas=False))
    for k in range(4): s.pon(torno([(.017,-.004),(.018,.004),(.004,.006)],14,(*kb,0),'bronce'),'pec',(.035,.10-.12*k,.112-.004*k),rot('x',math.pi/2))
    b=s.j['md']; R=hacia((-.04,1,.10)); s.pon(tubo([b-R[:,1]*1.08,b+R[:,1]*.72],.019,n=8,m=10,K=(*H('#5a3c22'),0),mat='madera')); s.pon(tubo([b+R[:,1]*.70+R@np.array([0,0,0]),b+R@np.array([.0,.84,.0]),b+R@np.array([.10,.90,0]),b+R@np.array([.12,.80,0]),b+R@np.array([.07,.75,0])],[.014,.014,.011,.008,.003],n=20,m=9,K=(*H('#8a949c'),0),mat='viejo'))
    s.pon(aro(.13,.030,K=(*H('#c9b48a'),0),mat='paño',n=36,m=10,plano='xy'),'pec',(.21,-.12,-.05),rot('y',.9)); s.brasas(60,H('#ffeac0'),2.4,1.0,(.002,.006),.06,fuerza=2.)
def d22(s): # AYER tiempo
    t=s.t; K=H('#4a3a2c'); T_=H('#7ff0e0'); Ko=(1,.70,.34); s.pose(pel=(0,.94,0),inc=(.0,.02),md=(-.30,1.32,.38),mi=(.36,.98,.12),pi=(.14,.05,.12),pd=(-.16,.05,-.06),gi=-.1,cab=(-.25,.22),cd=(-.9,-.6,.1)); s.cuerpo(manos=(.1,.35),ojo='#aef8ec',venas=2.6)
    s.tunica(1.04,.34,.112,.27,K*.6,pl=5,am=.05,vuela=.12); s.peto(K*.6,'paño',1.07,(.17,-.26)); s.capa(1.02,.15,.27,K*.55,sop=.16,onda=.02)
    for l in(1,-1): u=np.linspace(0,1,8)[:,None]; v=np.linspace(0,1,5)[None]; s.pon(lamina(np.stack(np.broadcast_arrays(l*(.022+.060*v*(1-.5*u)),.165-.30*u-.02*v,.108+.012*np.sin(v*3)-.018*v),2),H('#7a5a34')*.6,'paño'),'pec'); [s.pon(esfera(r=.010,n=7,m=9,K=(*Ko,0),mat='oro'),'pec',(l*.036,-.10-.06*k,.100)) for k in range(3)]
    for l in'id': A,B=s.j['e'+l],s.j['m'+l]; s.pon(tubo([s.j['h'+l],A,mix(A,B,.84)],[.058,.050,.046],n=14,m=16,K=(*K*.6,0),mat='paño',tapas=False)); s.pon(aro(.047,.010,K=(*Ko,0),mat='oro',n=22),None,mix(A,B,.82),hacia(B-A))
    c=np.array([0,.22,-.30]); lu=s.mat('ag','luz',emi=2.6); s.pon(aro(.52,.020,K=(*Ko,0),mat='bronce',n=96,m=10,plano='xy'),'pec',c); s.pon(aro(.44,.007,K=(*Ko,0),mat='bronce',n=80,m=8,plano='xy'),'pec',c)
    for k in range(12): a=k/12*TAU; s.pon(caja((.020 if k%3 else .034,.062,.014),(0,.48,0),.004,(*T_,0) if k%3==0 else (*Ko,0),lu if k%3==0 else 'bronce'),'pec',c,rot('z',-a))
    for k in range(60): 
        if k%5: a=k/60*TAU; s.pon(caja((.005,.022,.008),(0,.505,0),.001,(*Ko,0),'bronce'),'pec',c,rot('z',-a))
    for a,L_,w_ in((-t*.35-1.05,.30,.030),(t*.9+.7,.42,.020)): s.pon(extruir(Polygon([(-w_*.5,-.07),(w_*.5,-.07),(w_,L_*.62),(0,L_),(-w_,L_*.62)]),.014,.004,T_,lu),'pec',c+[0,0,.022],rot('z',a))
    s.pon(engr(.17,16,Ko,.022),'pec',c+[-.16,-.14,-.02],rot('z',t*.8)); s.pon(engr(.11,11,Ko,.022),'pec',c+[.10,-.20,-.02],rot('z',-t*1.2+.2)); s.halo(s.j['C']+s.marco('pec')[0]@c,.52,T_*.25); s.luz(s.j['C']+[0,.25,-.55],1.8,T_*.5)
    q=s.j['md']+np.array([.02,.09,.05]); R=rot('x',-.7)@rot('z',.1); s.pon(torno([(.0,-.012),(.050,-.012),(.058,0),(.050,.012),(.0,.012)],30,(*Ko,0),'oro'),None,q,R@rot('x',math.pi/2)); s.pon(esfera(r=.045,n=8,m=20,K=(*T_,0),mat=lu,e=(1,1,.10)),None,q+R@np.array([0,0,.012]),R); s.pon(cadena([q+[0,-.05,0],q+[.10,-.26,-.02],s.j['C']+[.03,-.16,.12]],.0085,Ko,'oro')); s.halo(q,.15,T_*.7); s.luz(q+[0,.05,.12],1.5,T_*.5)
    for k in range(3): r=.34+.16*k; a=np.linspace(0,TAU*.8,60)-t*(1.2-.3*k)+k*2; s.arco(np.stack([np.cos(a)*r,.05+.02*k+0*a,np.sin(a)*r],1),.006,(T_*1.5)[None]*np.linspace(0,1,60)[:,None]**2)
    s.brasas(90,T_,2.1,.8,(.002,.006),.12,fuerza=2.2,baja=True)
def engr(r=.1,n=12,K=(1,.7,.34),h=.02,mat='bronce',hueco=.34):
    a=np.arange(n*4)/(n*4)*TAU; q=np.where((np.arange(n*4)%4)<2,r,r*.84); P=Polygon(np.stack([np.cos(a)*q,np.sin(a)*q],1)); P=P.difference(Point(0,0).buffer(r*.62,24).difference(unary_union([LineString([(-r*math.cos(b),-r*math.sin(b)),(r*math.cos(b),r*math.sin(b))]).buffer(r*.09) for b in(0,1.05,2.09)]).union(Point(0,0).buffer(r*.26)))).difference(Point(0,0).buffer(r*.11)); return extruir(P,h,.004,K,mat)
def d23(s): # SUTURA hilos
    t=s.t; K=H('#6a7090'); s.enc=(4.3,.98); s.pose(pel=(0,.86,-.03),inc=(.0,.16),md=(-.46,1.16,.34),mi=(.42,1.16,.42),pi=(.12,.05,.10),pd=(-.14,.05,-.06),gi=.0,cab=(-.05,.10),ci=(.9,-.5,0),cd=(-.9,-.4,0)); s.cuerpo(K=(.05,.05,.062),manos=(.95,.1),ojo='#ffffff',venas=1.4,en=.6)
    s.tunica(1.0,.08,.115,.36,K*.55,pl=10,am=.09,n=24); s.peto(K*.5,'paño',1.06); s.cinto(K=H('#d8c8b0'),mat='paño',h=.03,hebilla=None); g=np.random.default_rng(23)
    for k in range(9): a=(k-4)*.42; y=.78-.13*(k%4); r=mix(.16,.30,(.92-y)/.8)+.012; p=np.array([math.sin(a)*r,y,math.cos(a)*r*.84-.02]); Kp=(H('#8a5a6a'),H('#5a7a70'),H('#a08a5a'),H('#46507a'))[k%4]*.7; R=rot('y',a)@rot('x',-.22)@rot('z',g.uniform(-.3,.3)); s.pon(caja((.12,.10,.006),b=.002,K=(*Kp,0),mat='paño'),None,p,R); [s.pon(tubo([(x-.010,y2-.008,.006),(x+.010,y2+.008,.006)],.0028,n=3,m=5,K=(.9,.92,1.,0),mat='luz2'),None,p,R) for x,y2 in [(q,.05) for q in(-.045,-.015,.015,.045)]+[(q,-.05) for q in(-.045,-.015,.015,.045)]]
    s.pon(esfera(r=.176,n=18,m=26,K=(*H('#c8ccd8')*.8,0),mat='pelo',e=(.99,1.03,.97)),'cab',(0,.022,-.024)); s.pon(esfera(r=.080,n=14,m=18,K=(*H('#c8ccd8')*.8,0),mat='pelo'),'cab',(0,.165,-.10)); [s.pon(tubo([(x,.12+y,-.18),(x*1.5,.24+y,-.03)],.006,n=4,m=7,K=(.8,.85,.95,0),mat='acero'),'cab') for x,y in((.05,.0),(-.05,.01),(.0,.03))]
    for l in(1,-1): s.pon(aro(.044,.0055,K=(1,.74,.36,0),mat='oro',n=26,plano='xy'),'cab',(l*.064,.016,.170),rot('y',l*.36))
    s.pon(aro(.13,.040,K=(*H('#7a6a8a')*.6,0),mat='paño',n=34,m=10).mover(e=(1.25,.95,1.1)),'pec',(0,.150,.0)); 
    s.pon(tubo([(-.17,0,0),(.17,0,0)],.105,n=8,m=24,K=(*H('#e8ecf5')*.75,0),mat='paño'),'pec',(0,-.02,-.22)); [s.pon(torno([(.0,-.014),(.135,-.014),(.135,.014),(.0,.014)],30,(*H('#7a5232'),0),'madera'),'pec',(x,-.02,-.22),rot('z',math.pi/2)) for x in(-.185,.185)]; [s.pon(aro(.106,.0045,K=(.95,.97,1.,0),mat='paño',n=24,m=5,plano='yz'),'pec',(x,-.02,-.22)) for x in np.linspace(-.15,.15,17)]
    b=s.j['md']; R=hacia((-.16,1,.14)); s.pon(tubo([b-R[:,1]*1.0,b+R[:,1]*.45,b+R[:,1]*.98],[.017,.015,.0015],n=16,m=10,K=(.86,.90,1.,0),mat='acero')); s.pon(aro(.050,.012,K=(.86,.90,1.,0),mat='acero',n=26,plano='xy').mover(e=(.55,1.5,1)),None,b-R[:,1]*1.0,R)
    h=s.j['mi']; 
    for k in range(9):
        f_=h+np.array([.015*(k%4-1.5),.13,.03]); e_=[(-.46,1.95,.20),(.80,1.75,-.10),(.88,1.05,.35),(.62,.30,.62),(-.20,.06,.72),(.95,1.45,.1),(-.75,1.75,.0),(-.35,1.15,.36),(.30,2.05,-.2)][k]; u=np.linspace(0,1,34)[:,None]; P=f_*(1-u)+np.asarray(e_)*u+np.stack([.05*np.sin(u[:,0]*9+t*1.2+k),-.16*np.sin(u[:,0]*np.pi)+.03*np.sin(u[:,0]*14+t*2+k),.05*np.cos(u[:,0]*8+k)],1)*np.sin(u*np.pi)**.5; s.pon(tubo(P,.0026,n=34,m=5,K=(.92,.95,1.,0),mat='luz2'))
    s.pon(tubo([b-R[:,1]*1.0,b-R[:,1]*.86+[.12,-.06,.2],h+[-.1,-.2,.1],h+[0,.12,.03]],.0026,n=30,m=5,K=(.92,.95,1.,0),mat='luz2')); a=np.linspace(-.9,.9,30); s.arco(np.stack([.62+.05*np.sin(a*9),1.45+a*.42,-.42+0*a],1),.030*np.cos(a*1.6)**2+.004,(H('#9a7cff')*2.4)[None]*np.cos(a*1.6)[:,None]**2)
    for k in range(9): y=1.45+(k-4)*.09; s.pon(tubo([(.55+.01*math.sin(k),y-.02,-.41),(.69,y+.03,-.41)],.0045,n=4,m=6,K=(.92,.95,1.,0),mat='luz2'))
    s.brasas(60,(.9,.94,1.),2.,.8,(.0015,.004),.10,fuerza=2.)

def d24(s): # AZAR suerte
    t=s.t; K=H('#0f6a48'); Ko=(1,.74,.32); s.pose(pel=(0,.92,0),inc=(.03,.02),md=(-.46,1.36,.34),mi=(.44,1.14,.36),pi=(.18,.05,.12),pd=(-.16,.05,-.10),gi=.1,cab=(.05,.02),cd=(-.9,-.6,0),ci=(.9,-.4,0)); s.cuerpo(manos=(.75,.8),venas=1.6,ojo='#ffe27a')
    s.pon(torno([(.001,.300),(.135,.295),(.146,.275),(.126,.10),(.128,.085),(.235,.070),(.243,.058),(.126,.050)],46,(*K*.55,0),'paño'),'cab',(0,.062,-.02),rot('x',-.12)@rot('z',-.14)); s.pon(aro(.130,.020,K=(*Ko,0),mat='paño',n=34),'cab',(.018,.165,-.032),rot('x',-.12)@rot('z',-.14)); s.pon(caja((.085,.115,.004),b=.001,K=(.9,.87,.78,0),mat='mate'),'cab',(.105,.235,.085),rot('y',.6)@rot('z',-.35))
    s.tunica(1.0,.38,.112,.27,K*.55,pl=5,am=.05,vuela=.14); s.peto(K*.55,'paño',1.07,(.17,-.26)); s.peto(H('#c9a24a')*.55,'paño',1.085,(.10,-.20)) if False else None
    for l in(1,-1): u=np.linspace(0,1,8)[:,None]; v=np.linspace(0,1,5)[None]; s.pon(lamina(np.stack(np.broadcast_arrays(l*(.024+.060*v*(1-.4*u)),.165-.28*u-.02*v,.106+.012*np.sin(v*3)-.018*v),2),H('#d8b24a')*.6,'paño'),'pec'); [s.pon(esfera(r=.011,n=7,m=9,K=(*Ko,0),mat='oro'),'pec',(l*.036,-.09-.06*k,.100)) for k in range(3)]
    s.pon([esfera(r=.030,n=9,m=12,K=(*H('#c21f3a'),0),mat='paño',e=(1.5,.9,.6)).mover(R=rot('z',l*.4),p=(l*.034,0,0)) for l in(1,-1)],'pec',(0,.158,.080))
    for l in'id': A,B=s.j['e'+l],s.j['m'+l]; s.pon(tubo([s.j['h'+l],A,mix(A,B,.84)],[.058,.050,.047],n=14,m=16,K=(*K*.55,0),mat='paño',tapas=False)); s.pon(aro(.048,.011,K=(.85,.82,.75,0),mat='paño',n=22),None,mix(A,B,.86),hacia(B-A))
    h=s.j['mi']+np.array([.0,.06,.04])
    for k in range(5): a=(k-2)*.24; R=rot('y',-.45)@rot('z',-a); c=h+R@np.array([0,.17,.004*k]); s.pon(caja((.125,.185,.004),b=.0015,K=(.90,.87,.78,0),mat='mate'),None,c,R); cc=(H('#c21f3a') if k%2 else (.02,.02,.025)); s.pon(extruir([Polygon([(0,.05),(.032,0),(0,-.05),(-.032,0)]),Point(0,-.005).buffer(.030).union(Point(.026,-.02).buffer(.024)).union(Point(-.026,-.02).buffer(.024)).union(Polygon([(-.03,0),(.03,0),(0,.05)]))][k%2],.002,0,cc,'laca'),None,c+R@np.array([0,0,.0035]),R)
    def dado(e): o=[caja((e,e,e),b=e*.14,K=(.95,.92,.85,0),mat='porcelana')]; P={(0,0,1):[(0,0)],(0,0,-1):[(-1,-1),(-1,0),(-1,1),(1,-1),(1,0),(1,1)],(1,0,0):[(-1,-1),(1,1)],(-1,0,0):[(-1,-1),(-1,1),(1,-1),(1,1),(0,0)],(0,1,0):[(-1,-1),(0,0),(1,1)],(0,-1,0):[(-1,-1),(-1,1),(1,-1),(1,1)]}; [o.append(esfera(r=e*.095,n=7,m=9,K=(.75,.02,.05) if len(q)==1 else (.015,.015,.02),mat='laca',e=(1,.35,1)).mover(R=hacia(d),p=np.array(d)*e*.495+hacia(d)@np.array([x*e*.25,0,z*e*.25]))) for d,q in P.items() for x,z in q]; return o
    for k,(p,e,a) in enumerate((((-.52,1.66,.30),.150,.6),((-.78,1.34,.18),.115,1.9),((-.30,1.92,.05),.095,3.1))): y=.04*math.sin(t*1.8+k*2); R=rot('y',a+t*.9)@rot('x',a*.7+t*.6); s.pon([m_.mover(R=R,p=np.array(p)+[0,y,0]) for m_ in dado(e)]); s.halo(np.array(p)+[0,y,-.08],.19,s.col*.55)
    for k in range(9): a=k/9*TAU+t*.9; r=.62; p=np.array([math.cos(a)*r,.72+.16*math.sin(a*2+t),math.sin(a)*r]); s.pon(torno([(.0,-.006),(.040,-.006),(.043,0),(.040,.006),(.0,.006)],22,(*Ko,0),'oro'),None,p,rot('y',k+t*3)@rot('x',1.2))
    s.luz(s.j['md']+[0,.25,.15],2.,s.col*.6); s.brasas(80,mix(s.col,(1,.8,.3),.5),2.1,.85,(.002,.006),.2,fuerza=2.4)
def hueso_(A,B,r=.02,K=(.80,.76,.62)):
    A=np.asarray(A,float); B=np.asarray(B,float); d=nor(B-A); R=hacia(d); o=[tubo([A,(A+B)/2,B],[r*1.05,r*.68,r*1.05],n=10,m=10,K=(*K,0),mat='hueso')]
    for P,sg in((A,-1),(B,1)):
        for x in(1,-1): o.append(esfera(r=r*1.35,n=9,m=11,K=(*K,0),mat='hueso').mover(p=P+R@np.array([x*r*1.0,sg*r*.4,0])))
    return o
def craneo(K=(.80,.76,.62),ojo=None,m='hueso'):
    o=[esfera((0,.035,-.012),.172,22,30,(*K,0),m,(.94,1.0,1.04)),tubo([(0,-.045,.105),(0,-.125,.125)],[.080,.062],n=8,m=16,K=(*K,0),mat=m,ovalo=.72)]
    for l in(1,-1): o.append(esfera(r=.050,n=12,m=16,K=(.008,.007,.006),mat='mate',e=(1.05,.95,.5)).mover(R=rot('y',l*.36),p=(l*.066,.018,.146))); o.append(esfera(r=.044,n=10,m=12,K=(*K,0),mat=m,e=(1.1,.7,.8)).mover(p=(l*.098,-.052,.098)))
    o.append(esfera(r=.022,n=8,m=9,K=(.008,.007,.006),mat='mate',e=(.75,1.3,.5)).mover(p=(0,-.048,.175)))
    for k in range(8): x=(k-3.5)*.0165; o.append(caja((.013,.026,.012),(x,-.108,.186-abs(x)*.42),.003,(*K,0),m)); o.append(caja((.012,.022,.012),(x*.95,-.142,.178-abs(x)*.42),.003,(*K,0),m))
    o.append(tubo([(-.105,-.055,.02),(-.085,-.145,.09),(0,-.178,.145),(.085,-.145,.09),(.105,-.055,.02)],[.016,.024,.026,.024,.016],n=22,m=10,K=(*K,0),mat=m)); return o
def d25(s): # OSARIO huesos
    t=s.t; K=np.array([.80,.76,.62]); s.masa=1.05; s.pose(pel=(.02,.92,0),inc=(-.05,.02),md=(-.52,1.16,.30),mi=(.50,1.46,.20),pi=(.24,.05,.14),pd=(-.17,.05,-.06),gi=.15,gc=-.12,cab=(-.08,.03),cd=(-1,-.3,-.2),ci=(1,-.5,0)); s.cuerpo(K=(.018,.022,.018),manos=(1.,.0),ojos=False,cabeza=True,venas=1.8)
    s.pon(craneo(K),'cab',(0,-.005,.004)); lo=s.mat('lo','luz',emi=5.); [s.pon(esfera(r=.017,n=8,m=9,K=(*s.col2,0),mat=lo),'cab',(l*.066,.016,.166)) for l in(1,-1)]
    fl=s.mat('fl','tela','#ff8a1a',emi=.35,su=30,sv=30,doble=1)
    for k in range(9): a=(k-4)*.33; p=np.array([math.sin(a)*.150,.165-.022*abs(k-4)*.6,math.cos(a)*.085-.0]); R=hacia((math.sin(a)*.6,.8,math.cos(a)*.5)); [s.pon(torno([(.004,.0),(r_*.6,.012),(r_,.030+.008*j)],22,(*(H('#ff7a12') if k%2 else H('#ffb01a'))*(1-.18*j),0),fl,onda=lambda u,b:1+.16*np.sin(b*8+j)*u),'cab',p,R) for j,r_ in enumerate((.052,.038,.022))]
    s.pon(tubo([(0,.12,-.075),(0,.0,-.085),(0,-.20,-.070),(0,-.40,-.05)],.020,n=14,m=10,K=(*K,0),mat='hueso'),'pec'); s.pon(tubo([(0,.10,.112),(0,-.09,.118)],[.022,.015],n=8,m=10,K=(*K,0),mat='hueso',ovalo=.6),'pec')
    for k in range(6):
        y=.085-.047*k; w=.128+.016*math.sin(k*.6+.5)-.004*k; [s.pon(tubo([(0,y+.030,-.085),(l*w*.80,y+.020,-.062),(l*w*1.06,y,.010),(l*w*.72,y-.022,.092),(l*.018,y-.012+.004*k,.118)],[.012,.013,.013,.012,.010],n=20,m=8,K=(*K*(1-.03*k),0),mat='hueso'),'pec') for l in(1,-1)]
    for l,sg in(('i',1),('d',-1)): s.pon([m_.mover(e=.62) for m_ in craneo(K*.92)],'h'+l,(sg*.045,.035,.0),rot('y',sg*.9)@rot('z',-sg*.25)); s.pon(hueso_(mix(s.j['e'+l],s.j['m'+l],.12)+[0,0,.030],mix(s.j['e'+l],s.j['m'+l],.92)+[0,0,.030],.016,K)); s.pon(hueso_(mix(s.j['k'+l],s.j['p'+l],.10)+[0,0,.036],mix(s.j['k'+l],s.j['p'+l],.86)+[0,0,.030],.019,K)); s.pon(esfera(r=.044,n=10,m=14,K=(*K,0),mat='hueso',e=(1,1,.6)),None,s.j['k'+l]+[0,0,.040])
    s.tunica(1.0,.50,.10,.22,H('#23402c')*.7,pl=7,am=.09,jir=.14,emi=.6); s.capa(.95,.17,.42,H('#2c1c3a')*.7,jir=.20,sop=.36); s.cinto(K=H('#2a1a10'))
    b=s.j['md']; P=curva([b,b+[-.10,-.30,.12],b+[-.02,-.62,.32],b+[.28,-.92,.48],b+[.62,-1.0,.52],b+[.92,-.84,.40],b+[1.05,-.58,.22]],30); P[:,1]+=.03*np.sin(np.arange(30)*.5-t*3); T_=np.gradient(P,axis=0)
    for k in range(30): e_=1-.55*k/29; R=hacia(T_[k],(0,1,.2)); s.pon(caja((.050,.036,.040),b=.008,K=(*K,0),mat='hueso'),None,P[k],R,e_); s.pon(cono(.011,.055,7,(*K,0),'hueso',0,4),None,P[k],R@rot('x',-1.35),e_); [s.pon(cono(.009,.040,6,(*K,0),'hueso',0,4),None,P[k],R@rot('z',l*1.4),e_) for l in(1,-1)]
    q=s.j['mi']+np.array([.02,.14,.06]); s.pon([m_.mover(e=.42,R=rot('y',t*.8+.3),p=q) for m_ in craneo(K)]); s.halo(q,.18,s.col2*.6); s.luz(q,1.8,s.col2*.55); s.brasas(80,s.col2,2.1,.85,(.002,.007),.2,fuerza=2.4)
    g=np.random.default_rng(25)
    for k in range(16): a=k*2.4+t*.3; r=.4+.5*g.random(); s.pon(hojita(.026,H('#ff8a1a'),fl),None,(math.cos(a)*r,2.*((k*.0625-t*.07)%1),math.sin(a)*r),rot('y',a*2)@rot('x',a*3))
def d26(s): # REQUIEM almas
    t=s.t; K=H('#16343c'); s.enc=(4.95,1.12); s.pose(pel=(0,.99,0),inc=(.0,.05),md=(-.46,1.26,.30),mi=(.40,1.34,.30),pi=(.10,.05,.05),pd=(-.12,.05,-.05),gi=.0,cab=(-.05,.12),cuello=.02); s.cuerpo(K=(.012,.018,.022),manos=(.4,.1),venas=1.4,ojo='#d8ffff',en=.6)
    s.capucha(K*.55,r=.225,pico=.22,cae=.24,ab=.72); s.tunica(1.14,.04,.12,.38,K*.45,pl=12,am=.10,n=26,emi=.5,jir=.10); s.peto(K*.45,'paño',1.10,(.17,-.18)); s.capa(1.42,.20,.62,K*.42,jir=.22,sop=.30,emi=.7,n=(28,40))
    for l in'id': A,B,C_=s.j['h'+l],s.j['e'+l],s.j['m'+l]; s.pon(tubo([A,B,mix(B,C_,.5),mix(B,C_,.90)],[.066,.074,.100,.150],n=16,m=22,K=(*K*.45,0),mat='paño',tapas=False)); s.ms[-1].doble=True
    b=s.j['md']; sw=.10*math.sin(t*1.8); c=b+np.array([-.02+sw*.5,-.62,.08]); Rb=rot('z',sw); kb=H('#8a7a52'); s.pon(cadena([b+[0,.02,.03],b+[sw*.2,-.14,.05],c+[0,.30,0]],.020,H('#6a7478'),'viejo')); s.pon(torno([(.0,.27),(.050,.265),(.085,.235),(.110,.17),(.125,.06),(.150,-.06),(.205,-.150),(.215,-.175),(.195,-.170),(.140,-.06),(.112,.06),(.0,.20)],56,(*kb,0),'bronce'),None,c,Rb); s.pon(aro(.045,.014,K=(*kb,0),mat='bronce',n=22,plano='xy'),None,c+Rb@np.array([0,.305,0]),Rb); [s.pon(aro(r_,.0055,K=(*kb*1.15,0),mat='bronce',n=44,m=7),None,c+Rb@np.array([0,y,0]),Rb) for r_,y in((.122,.09),(.128,.05),(.172,-.10))]; s.pon(esfera(r=.045,n=10,m=14,K=(*kb*.8,0),mat='viejo'),None,c+rot('z',-sw*1.6)@np.array([0,-.195,0])); s.halo(c+[0,-.16,0],.24,s.col*.5); s.luz(c+[0,-.24,.1],1.6,s.col*.55)
    h=s.j['mi']+np.array([.02,.12,.08]); lu=s.mat('al','luz',emi=3.4); alma=[]
    for k in range(6):
        a=k/6*TAU+t*.55; r=.60+.12*math.sin(k*1.7); y=1.05+.55*math.sin(k*2.1+t*.5); u=np.linspace(0,1,26); P=np.stack([np.cos(a-u*.95)*r*(1-.10*u),y-.16*u+.05*np.sin(u*9-t*4+k),np.sin(a-u*.95)*r*(1-.10*u)],1); alma.append(P[0]); s.pon(esfera(r=.040,n=10,m=14,K=(*mix(s.col,(1,1,1),.6),0),mat=lu,e=(1,1.15,1)),None,P[0]); [s.pon(esfera(r=.010,n=6,m=8,K=(.0,.02,.03),mat='negro'),None,P[0]+rot('y',-a)@np.array([0,.008,0])+np.array([math.cos(a)*.0+l*.014*math.sin(a) ,0,.036])) for l in(1,-1)]; s.arco(P,.040*(1-u)**1.1+.002,(mix(s.col,(1,1,1),.25)*1.5)[None]*((1-u)**1.4)[:,None]); s.halo(P[0],.13,s.col*.8)
    s.fuego([h],[.21],2.6,col=(.16,.85,1.0),tapa=.10); s.halo(h+[0,.05,0],.16,s.col*.7); s.luz(h+[0,.1,0],2.0,s.col*.75); s.humo([(math.cos(a)*.45,.10,math.sin(a)*.45) for a in np.arange(5)*1.26],[.40]*5,H('#4aa0b0')*.30,.45,7); s.brasas(80,mix(s.col,(1,1,1),.4),2.4,.9,(.002,.007),.14,fuerza=2.2)
def d27(s): # CARMIN tinta roja
    t=s.t; K=H('#a00a26'); s.pose(pel=(0,.96,0),inc=(.03,-.01),md=(-.56,1.30,.22),mi=(.42,1.10,.24),pi=(.05,.05,.20),pd=(-.11,.05,-.06),gi=.18,gc=.10,cab=(-.20,-.04),cd=(-.7,-.8,0),ci=(.9,-.3,-.2)); s.cuerpo(K=(.030,.010,.014),manos=(.9,.8),venas=3.4,ojo='#ffd0da',cint=.056)
    s.tunica(1.12,.02,.085,.46,K*.50,pl=11,am=.12,n=28,m=80,emi=1.3,vuela=.22); s.peto(K*.50,'paño',1.03,(.13,-.24)); s.cinto(K=(.02,.012,.014),mat='laca',r=.080,h=.030,hebilla=None)
    u=np.linspace(0,1,9)[:,None]; a=np.linspace(.75,TAU-.75,34)[None]; s.pon(lamina(np.stack(np.broadcast_arrays(np.sin(a)*(.080+.15*u**1.2),.12+.26*u*(1-.35*np.cos(a*.5)**2)+.012*np.sin(a*11)*u,np.cos(a)*(.070+.12*u**1.2)-.03),2),K*.55,'paño'),'pec')
    s.pon(esfera(r=.177,n=18,m=26,K=(.012,.006,.008),mat='pelo',e=(.99,1.04,.98)),'cab',(0,.024,-.026)); [s.pon(esfera(r=r_,n=12,m=16,K=(.012,.006,.008),mat='pelo'),'cab',p) for r_,p in((.092,(0,.165,-.09)),(.060,(0,.245,-.11)))]; [s.pon(tubo([(x*.3,.13,-.10),(x*1.5,.30+y,-.05)],[.0045,.006],n=5,m=7,K=(*H('#ff2a4a'),0),mat='laca'),'cab') or s.pon(esfera(r=.014,n=8,m=10,K=(*H('#ff2a4a'),0),mat='laca'),'cab',(x*1.5,.30+y,-.05)) for x,y in((.10,.02),(-.10,.03),(.05,.07))]
    ro=s.mat('ro','cera',emi=.9); g=np.random.default_rng(27)
    for l,sg in(('d',-1),('i',1)): A,B=s.j['e'+l],s.j['m'+l]; s.pon(tubo([mix(A,B,-.55),A,mix(A,B,.55),B],[.050,.043,.040,.030],n=14,m=14,K=(.012,.006,.008,0),mat='laca',tapas=False))
    q=s.j['md']+np.array([-.02,.08,.06])
    for k in range(5): a0=k*.42-.5+.15*math.sin(t+k); u=np.linspace(0,1,30); L_=.62+.10*k%.3; P=q+np.stack([-np.sin(a0)*L_*u-.16*np.sin(u*np.pi),np.cos(a0)*L_*u,.30*np.sin(u*np.pi)*(1 if k%2 else -1)*.6],1); s.pon(tubo(P,lambda x:.020*math.sin(math.pi*min(1,x*.9+.12))**.8*(1-x*.6)+.001,n=30,m=9,K=(*K,0),mat=ro,ovalo=2.4))
    a=np.linspace(0,TAU*1.35,90)+t*1.1; r=.62+.10*np.sin(a*1.5); u=np.linspace(0,1,90); P=np.stack([np.cos(a)*r,.35+1.15*u+.06*np.sin(a*3),np.sin(a)*r],1); s.pon(tubo(P,lambda x:.022*math.sin(math.pi*x)**.7+.001,n=90,m=9,K=(*K,0),mat=ro,ovalo=1.8))
    for k in range(34): a=k*2.4+t*.6; r=.45+.5*g.random(); y=.25+1.75*((k*.03+g.random()*.4+t*.05)%1); s.pon(esfera(r=.008+.020*g.random()**2,n=8,m=10,K=(*K,0),mat=ro),None,(math.cos(a)*r,y,math.sin(a)*r))
    for k in range(5): a=k*1.3+.4; r=.45+.1*(k%2); s.pon(torno([(.0,.012),(.06+.05*g.random(),.008),(.09+.05*g.random(),.001)],20,(*K*.7,0),'laca'),None,(math.cos(a)*r,.0,math.sin(a)*r))
    s.luz(q+[0,.25,.2],2.,H('#ff2a4a')*.6); s.brasas(50,H('#ff4a6a'),2.,.8,(.002,.006),.2,fuerza=2.4)
def d28(s): # YUNQUE metal
    t=s.t; s.masa=1.62; ac=H('#8a949e'); s.enc=(5.1,1.10); s.pose(pel=(0,.90,0),inc=(0,.05),md=(-.56,1.20,.32),mi=(.52,.96,.34),pi=(.29,.05,.10),pd=(-.29,.05,-.05),gi=.1,cab=(-.05,.06),cd=(-1,-.5,0),ci=(1,-.2,-.3)); s.cuerpo(K=(.045,.040,.040),manos=(.0,.0),venas=.9,ojo='#ffc27a',cint=.088,en=.4)
    ca=s.mat('ca2','metal',rug=.40,emi=5.,su=.2)
    for l,sg in(('i',1),('d',-1)): A,B=s.j['e'+l],s.j['m'+l]; s.pon(tubo([mix(A,B,.05),mix(A,B,.5),mix(A,B,.98)],[.072,.078,.062],n=10,m=18,K=(*ac*.6,0),mat=ca,tapas=False,energia=lambda x:.15+.85*x)); [s.pon(aro(.082-.008*k,.012,K=(*ac,0),mat='hierro',n=26),None,mix(A,B,.12+.34*k),hacia(B-A)) for k in range(3)]; s.pon(extruir(Polygon([(-.13,-.05),(.13,-.05),(.20,.05),(.12,.09),(-.12,.09),(-.17,.05)]),.20,.02,ac*.7,'hierro'),'h'+l,(sg*.075,.055,0),rot('z',-sg*.22)@(np.eye(3) if sg>0 else np.diag([-1,1,-1.])))
    u=np.linspace(0,1,16)[:,None]; v=np.linspace(-1,1,16)[None]; g=s.masa; s.pon(lamina(np.stack(np.broadcast_arrays(v*(.12+.10*u),.98-.62*u+.01*np.sin(v*6)-.93+.0*v,.150+.05*u-.055*v*v),2),H('#3a2214'),'cuero'),'pel',(0,.02,0)); s.pon(lamina(np.stack(np.broadcast_arrays(v*(.115+.02*u),.10-.42*u,.178-.05*v*v),2),H('#3a2214'),'cuero'),'pec'); s.cinto(K=H('#22130a'),r=.100,h=.05,hebilla='hierro'); [s.tira(s.j['C']+[l*.12,-.02,.17],s.j['C']+[l*.10,.20,-.02],.014) for l in(1,-1)]
    gg=np.random.default_rng(28)
    for k in range(44): a=gg.uniform(-1.25,1.25); L_=gg.uniform(.16,.34)*(1-.25*abs(a)); p=np.array([math.sin(a)*.150,-.055-.05*math.cos(a)*gg.random(),math.cos(a)*.150]); u=np.linspace(0,1,9); P=p+np.stack([math.sin(a)*.05*u+.018*np.sin(u*9+k),-L_*u,math.cos(a)*.07*u+.014*np.cos(u*8+k)],1); s.pon(tubo(P,[.0085,.008,.004],n=9,m=6,K=(*ac*gg.uniform(.5,1.),0),mat='acero'),'cab')
    s.pon(aro(.172,.024,K=(*H('#3a2214'),0),mat='cuero',n=36,m=10).mover(e=(.96,1,1.02)),'cab',(0,.085,-.01),rot('x',-.1)); b=s.j['md']; R=hacia((-.10,1,.02)); s.pon(tubo([b-R[:,1]*.92,b+R[:,1]*.62],.026,n=8,m=12,K=(*H('#4a2c18'),0),mat='madera')); [s.pon(aro(.028,.008,K=(*ac,0),mat='hierro',n=20),None,b+R[:,1]*y,R) for y in(-.9,-.3,.34)]
    hm=caja((.56,.30,.30),b=.035,K=(*ac*.55,0),mat=ca); hm.K[:,3]=np.clip(np.abs(hm.V[:,0])/.28-.30,0,1)*1.05; s.pon(hm,None,b+R[:,1]*.70,R); [s.pon(caja((.05,.33,.33),(x,0,0),.012,(*ac,0),'hierro'),None,b+R[:,1]*.70,R) for x in(-.13,.13)]; s.halo(b+R@np.array([-.27,.70,.05]),.30,H('#ff7a2a')*.7); s.halo(b+R@np.array([.27,.70,.05]),.30,H('#ff7a2a')*.7); s.luz(b+R@np.array([.1,.70,.32]),2.6,H('#ff7a2a')*1.0)
    f=gg.random((70,5)); u=(f[:,0]+t*.9)%1; q=b+R[:,1]*.62; P=q+np.stack([(f[:,1]-.5)*1.5*u,.15*u-1.5*u*u*(.6+.5*f[:,2]),(f[:,3]-.3)*1.1*u],1); s.fx.append(lambda w,R_,c,Z:w.chispa(R_,c,Z,s.mundo(P),.003+.005*f[:,4],H('#ffa04a')*(7*(1-u))[:,None])); s.brasas(60,H('#ff8a3a'),2.2,.9,(.002,.006),.3,fuerza=3.4)
def d29(s): # TUERCA maquinas
    t=s.t; K=H('#e08a14'); C_=H('#2f8f88'); s.enc=(4.25,1.0); s.BR=(.26,.245); s.pose(pel=(0,.86,0),inc=(.02,.03),md=(-.48,1.02,.30),mi=(.30,1.34,.34),pi=(.18,.05,.14),pd=(-.18,.05,-.10),gi=.1,cab=(-.08,-.02),ci=(.9,-.6,0)); s.cuerpo(K=(.045,.035,.030),manos=(.8,.0),ojo='#fff2c0',venas=1.4)
    s.tunica(1.0,.62,.105,.155,K*.55,pl=4,am=.03); s.peto(K*.55,'paño',1.06,(.06,-.28)); [s.tira(s.j['C']+[l*.085,.05,.105],s.j['C']+[l*.080,.165,-.03],.014,K*.6,'paño') for l in(1,-1)]; [s.pon(torno([(.0,.006),(.016,.004),(.017,-.004)],14,(1,.74,.34,0),'bronce'),'pec',(l*.075,.055,.112),rot('x',math.pi/2)) for l in(1,-1)]
    for l in'id': A,B=s.j['a'+l],s.j['k'+l]; C2=s.j['p'+l]; s.pon(tubo([A+[0,-.05,0],B,mix(B,C2,.55)],[.085,.064,.062],n=14,m=16,K=(*K*.55,0),mat='paño',tapas=False)); s.pon(tubo([mix(B,C2,.45),C2+[0,.03,0]],[.058,.054],n=6,m=16,K=(*H('#3a2a20'),0),mat='cuero')); s.pon(aro(.060,.010,K=(*H('#8a949c'),0),mat='acero',n=24),None,mix(B,C2,.48),hacia(C2-B))
    s.cinto(K=H('#3a2414'),h=.032); s.brazal('id',K=H('#6a4a2c'),mat='cuero',a=.45,b=.98); s.pon(esfera(r=.177,n=18,m=26,K=(*H('#8a3a14')*.6,0),mat='pelo',e=(.99,1.03,.98)),'cab',(0,.024,-.026)); [s.pon(tubo([(l*.12,.10,-.10),(l*.20,.13,-.14),(l*.25,.02,-.15),(l*.24,-.09+.02*math.sin(t*3),-.13)],[.050,.060,.050,.006],n=14,m=12,K=(*H('#8a3a14')*.6,0),mat='pelo'),'cab') for l in(1,-1)]
    s.pon(aro(.176,.015,K=(*H('#3a2414'),0),mat='cuero',n=36),'cab',(0,.095,-.012),rot('x',-.18)); [s.pon(torno([(.060,-.018),(.068,.0),(.060,.018),(.046,.020)],22,(1,.74,.34,0),'bronce'),'cab',(x*.064,.122,.132),rot('x',1.05)@rot('z',-x*.3)) or s.pon(esfera(r=.046,n=8,m=16,K=(*C_*1.3,0),mat='vidrio',e=(1,.35,1)),'cab',(x*.064,.126,.138),rot('x',1.05)) for x in(1,-1)]
    s.pon(caja((.26,.32,.15),b=.03,K=(*H('#5a646c'),0),mat='viejo'),'pec',(0,.0,-.185)); lz=s.mat('lz','luz',emi=3.5); s.pon(esfera(r=.050,n=12,m=16,K=(*C_*1.6,0),mat=lz),'pec',(0,.04,-.27)); s.pon(engr(.085,12,(1,.74,.34),.022),'pec',(.09,-.11,-.27),rot('z',t*1.5))
    R0,p0=s.marco('pec'); 
    for l,(a1,a2,a3) in((1,((.30,.36,-.22),(.66,.42,-.02),(.74,.18+.03*math.sin(t*2),.26))),(-1,((-.30,.40,-.22),(-.62,.60,.0),(-.62,.62+.04*math.sin(t*2.3),.34)))):
        P=[np.array([l*.10,.12,-.20]),np.array(a1),np.array(a2),np.array(a3)]; [s.pon(tubo([P[k],P[k+1]],[.026-.004*k,.022-.004*k],n=6,m=10,K=(*H('#8a949c'),0),mat='acero'),'pec') for k in range(3)]; [s.pon(esfera(r=.040-.005*k,n=10,m=14,K=(1,.74,.34,0),mat='bronce'),'pec',P[k]) for k in range(1,4)]; d=nor(P[3]-P[2]); R=hacia(d); [s.pon(tubo([P[3]+R@np.array([math.cos(a)*.02,.02,math.sin(a)*.02]),P[3]+R@np.array([math.cos(a)*.062,.075,math.sin(a)*.062]),P[3]+R@np.array([math.cos(a)*.024,.135,math.sin(a)*.024])],[.013,.012,.004],n=9,m=8,K=(*H('#8a949c'),0),mat='acero'),'pec') for a in np.arange(3)*TAU/3+.4]
        if l<0: q=p0+R0@(P[3]+d*.15); s.halo(q,.12,C_*1.6); s.rayo(q,q+R0@np.array([.10,-.06,.10]),3,.2,4,.004,3.5,C_*1.8); s.luz(q,1.4,C_*.8)
    b=s.j['md']; R=hacia((-.16,-1,.20)); ll=Polygon([(-.022,0),(.022,0),(.030,.60),(.095,.68),(.105,.80),(.060,.86),(.048,.76),(-.048,.76),(-.060,.86),(-.105,.80),(-.095,.68),(-.030,.60)]); s.pon(extruir(ll,.038,.010,H('#9aa4ac'),'acero'),None,b-R[:,1]*.12,R)
    dr=np.array([.62,1.72+.03*math.sin(t*3),.30]); s.pon(esfera(r=.075,n=14,m=20,K=(*K,0),mat='laca',e=(1,.82,1)),None,dr); s.pon(esfera(r=.034,n=10,m=14,K=(*C_*1.8,0),mat=lz),None,dr+[-.02,0,.055]); [s.pon(caja((.15,.004,.018),b=.001,K=(.6,.65,.7,0),mat='acero'),None,dr+[l*.10,.055,0],rot('y',t*30+l)) or s.pon(tubo([dr+[l*.05,.02,0],dr+[l*.10,.055,0]],.006,n=3,m=6,K=(.5,.5,.55,0),mat='acero')) for l in(1,-1)]
    h=s.j['mi']+np.array([0,.12,.06]); s.pon(engr(.062,10,(1,.74,.34),.020),None,h,rot('y',.4)@rot('z',t*2)); s.halo(h,.12,H('#ffd080')*.5); s.brasas(50,H('#ffc060'),1.9,.8,(.002,.005),.3,fuerza=2.4)
def lineas(P,r=.006,K=(1,.8,.4),mat='luz2'): return [tubo(np.asarray(p,float),r,n=max(4,len(p)*4) if len(p)>2 else 3,m=6,K=(*K,0),mat=mat) for p in P]
def d30(s): # KAELUM creacion
    t=s.t; K=(.020,.016,.022); Ko=(1,.70,.28); s.enc=(4.85,1.10); s.pose(pel=(0,.97,0),inc=(.0,.02),md=(-.50,1.36,.36),mi=(.44,1.06,.30),pi=(.10,.05,.06),pd=(-.12,.05,-.05),gi=-.05,cab=(-.12,.10),cd=(-.9,-.7,0)); s.cuerpo(K=(.018,.015,.018),manos=(.85,.45),venas=3.2,ojo='#fff0c8')
    oi=s.mat('oi','luz',emi=2.4); s.tunica(1.14,.02,.115,.40,K,pl=10,am=.09,n=28,m=80,emi=1.2,vuela=.06); s.peto(K,'paño',1.08,(.17,-.20)); s.capa(1.46,.20,.66,np.array(K)*1.2,jir=.0,sop=.26,emi=1.6,n=(28,40))
    for l in'id': A,B,C_=s.j['h'+l],s.j['e'+l],s.j['m'+l]; s.pon(tubo([A,B,mix(B,C_,.5),mix(B,C_,.88)],[.062,.072,.100,.150],n=16,m=22,K=(*K,0),mat=s.mat('mg','tela',s.M['col'],emi=1.6,su=40,sv=40,doble=1),tapas=False,energia=lambda x:x**5)); s.ms[-1].doble=True
    for k in range(7): a=(k-3)*.42; u=np.linspace(0,1,22); r=.120+.26*u**.85; P=np.stack([np.sin(a+.16*np.sin(u*6+k))*r,1.10-1.04*u,np.cos(a+.16*np.sin(u*6+k))*r*.84+.012+.0*u],1); P=s._fuera(P,mar=.03); s.pon(tubo(P,.0040,n=22,m=5,K=(*Ko,0),mat=oi))
    g=np.random.default_rng(30)
    for k in range(52): a=g.uniform(-1.05,1.05); L_=g.uniform(.24,.50)*(1-.35*abs(a)); p=np.array([math.sin(a)*.150,-.060-.045*math.cos(a)*g.random(),math.cos(a)*.150]); u=np.linspace(0,1,10); P=p+np.stack([math.sin(a)*.02*u+.012*np.sin(u*6+k),-L_*u,math.cos(a)*(.06*u-.03*u*u)+.010*np.cos(u*7+k)],1); s.pon(tubo(P,[.012,.011,.003],n=10,m=7,K=(*np.array([.62,.60,.58])*g.uniform(.6,1.),0),mat='pelo'),'cab')
    s.pon(esfera(r=.177,n=18,m=26,K=(.50,.48,.46),mat='pelo',e=(.99,1.03,.97)),'cab',(0,.026,-.028)); [s.cinta('cab',(x,.02,-.15),[(x*.3,-.20,-.05),(x*.3,-.24,-.03),(x*.3,-.18,-.05)],.09,(.50,.48,.46),mat='pelo',onda=.03,fase=x*9) for x in(.10,-.10,0)]
    c=(0,.02,-.19); s.pon(aro(.34,.006,K=(*Ko,0),mat='oro',n=90,m=8,plano='xy'),'cab',c)
    for k in range(33): a=k/33*TAU; [s.pon(tubo([(0,.355,0),(.006*math.sin(k*3),.395+.02*(k%3),0)],[.008,.002],n=5,m=6,K=(*Ko,0),mat=oi if k else 'hierro'),'cab',c,rot('z',-a))]
    s.halo(s.j['cab']+[0,.02,-.2],.40,H('#ffb84a')*.22); s.luz(s.j['cab']+[0,.2,-.4],1.6,H('#ffb84a')*.5)
    q=s.j['md']; [s.pon(esfera(r=.010+.006*(k%2),n=8,m=9,K=(.004,.004,.006),mat='laca',e=(1,1.5,1)),None,q+[.02*(k-1),-.05-.13*((k*.31+t*.8)%1)*3,.04]) for k in range(4)]
    esp=[[(0,0,0),(0,.16,0)],[(-.10,.16,0),(.10,.16,0)],[(-.040,.17,0),(-.040,.66,0),(0,.80,0),(.040,.66,0),(.040,.17,0)],[(0,.20,0),(0,.62,0)]]; s.pon(lineas(esp,.0055,Ko,oi),None,(-.80,1.02+.02*math.sin(t*1.5),.22),rot('y',.35)@rot('z',.30)); lla=[[(math.cos(a)*.07,.30+math.sin(a)*.07,0) for a in np.linspace(0,TAU,14)],[(0,.23,0),(0,-.10,0)],[(0,-.02,0),(.07,-.02,0)],[(0,-.08,0),(.055,-.08,0)]]; s.pon(lineas(lla,.005,Ko,oi),None,(.72,1.50+.02*math.sin(t*1.3+1),.15),rot('y',-.3)@rot('z',-.35)); al=.10*math.sin(t*5); av=[[(-.24,.10+al,0),(-.10,.05+al*.4,0),(0,0,0),(.10,.05+al*.4,0),(.24,.10+al,0)],[(0,0,.0),(0,-.03,.09)],[(0,0,0),(-.03,-.03,-.10)],[(0,0,0),(.03,-.03,-.10)]]; s.pon(lineas(av,.005,Ko,oi),None,(.60,.92,.42),rot('y',-.5)); tor=[[(-.07,0,0),(-.07,.30,0),(.07,.30,0),(.07,0,0)],[(-.09,.30,0),(0,.44,0),(.09,.30,0)],[(-.022,.0,0),(-.022,.09,0),(.022,.09,0),(.022,0,0)],[(-.02,.18,0),(.02,.18,0)]]; s.pon(lineas(tor,.005,Ko,oi),None,(-.62,.20,.46),rot('y',.4))
    u=np.linspace(0,1,40); P=q+np.stack([-.10*np.sin(u*5)*(1-u*.2)-.18*u,.10+.42*u,.10*np.cos(u*5)-.05*u],1); s.pon(tubo(P,lambda x:.010*math.sin(math.pi*min(1,x+.12))+.001,n=40,m=7,K=(*Ko,0),mat=oi)); s.luz(q+[-.1,.2,.12],1.8,H('#ffb84a')*.6); s.brasas(80,H('#ffcf7a'),2.3,.9,(.002,.006),.12,fuerza=2.4)
def garra(K=(.016,.014,.018),mat='hierro',ab=.6,e=1.):
    """mano enorme de hierro negro; palma hacia +Z, dedos hacia +Y"""
    o=[roca(.20,3,3,.20,(1.05,1.15,.55),K,mat,False).mover(p=(0,.10,0))]
    for k,x in enumerate((-.165,-.055,.055,.165)):
        L_=(.20,.24,.23,.18)[k]; a=.25+1.0*(1-ab); P=[np.array([x,.25,0])]; an=0
        for j in range(3): an+=a*(.55 if j==0 else 1.); P.append(P[-1]+np.array([x*.35*ab,math.cos(an)*L_*(1-.18*j),math.sin(an)*L_*(1-.18*j)]))
        for j in range(3): o.append(tubo([P[j],P[j+1]],[.052-.010*j,.040-.010*j],n=6,m=10,K=(*K,0),mat=mat)); o.append(esfera(r=.056-.010*j,n=9,m=12,K=(*K,0),mat=mat).mover(p=P[j]))
        d=nor(P[3]-P[2]+[0,0,.05]); o.append(cono(.026,.15,9,(.05,.02,.02,0),'laca',0,6).mover(R=hacia(d),p=P[3]-d*.02))
    P=[np.array([-.17,.05,.02]),np.array([-.30,.15,.10]),np.array([-.30,.29,.20])]; [o.append(tubo([P[j],P[j+1]],[.056-.01*j,.044-.01*j],n=6,m=10,K=(*K,0),mat=mat)) for j in range(2)]; o.append(cono(.026,.14,9,(.05,.02,.02,0),'laca',0,6).mover(R=hacia(P[2]-P[1]),p=P[2])); o.append(tubo([(0,.02,0),(0,-.25,-.05),(0,-.60,-.18)],[.10,.085,.11],n=12,m=14,K=(*K,0),mat=mat)); return [m_.mover(e=e) for m_ in o]
def atremexus(s,t,p=(0,2.45,-.62),e=1.,fuerza=1.):
    """el demonio de la Mesa: calavera de hierro sin mandibula, corona de seis cuernos en anillo, cuatro ojos y boca vertical"""
    K=(.052,.042,.048); o=[]; R=rot('x',.22)@rot('y',.06*math.sin(t*.7)); P=np.array(p)+[0,.03*math.sin(t*1.1),0]; oj=s.mat('od','luz',emi=6.*fuerza); lr=s.mat('lr','luz',emi=2.2*fuerza)
    o.append(esfera((0,.05,-.03),.34,26,34,(*K,0),'hierro',(.92,1.02,1.0))); o.append(tubo([(0,-.02,.18),(0,-.22,.26),(0,-.46,.25)],[.215,.165,.065],n=14,m=22,K=(*K,0),mat='hierro',ovalo=.75)); o.append(tubo([(-.27,.12,.16),(-.12,.155,.295),(0,.115,.335),(.12,.155,.295),(.27,.12,.16)],[.030,.050,.045,.050,.030],n=22,m=10,K=(*K,0),mat='hierro'))
    for l in(1,-1):
        for (x,y,r_,q) in((.125,.045,.062,.30),(.205,-.045,.036,.55)): o.append(esfera(r=r_,n=10,m=16,K=(1,.10,.09,0),mat=oj,e=(1.15,.42,.5)).mover(R=rot('y',l*q)@rot('z',l*.42),p=(l*x,y,.30-.30*x)))
        o.append(tubo([(l*.24,-.02,.12),(l*.25,-.20,.17),(l*.13,-.40,.25)],[.05,.055,.022],n=12,m=10,K=(*K,0),mat='hierro'))
    for k in range(6): y=-.10-.062*k; w=.040*(1-.10*k); [o.append(cono(.013,.055,7,(.70,.62,.52,0),'hueso',0,4).mover(R=rot('z',l*-1.45),p=(l*(w+.006),y,.335-.012*k))) for l in(1,-1)]
    o.append(tubo([(0,-.06,.330),(0,-.26,.345),(0,-.43,.285)],[.006,.024,.006],n=12,m=9,K=(1,.12,.06,0),mat=lr))
    for k in range(6): a=(k-2.5)*.50; d=np.array([math.sin(a),math.cos(a)*.95,-.18]); b=d*.30+[0,.05,-.05]; q=np.array([-math.cos(a),math.sin(a),0])*(.30 if a>0 else -.30); L_=.52-.05*abs(k-2.5); C_=curva([b,b+d*L_*.45,b+d*L_*.85+q*.18*L_*2,b+d*L_*1.02+q*.62*L_*1.6],16); o.append(tubo(C_,lambda x:.062*(1-x)**.8+.004,n=16,m=12,K=(*K,0),mat='hierro')); [o.append(aro(.060*(1-x)**.8+.006,.006,K=(.10,.02,.02,0),mat='hierro',n=16,m=6).mover(R=hacia(C_[min(15,int(x*15)+1)]-C_[int(x*15)]),p=C_[int(x*15)])) for x in(.12,.26,.40)]
    s.pon([m_.mover(R=R,p=P,e=e) for m_ in o]); [s.halo(P+R@np.array([l*.13,.045,.34])*e,.15*e,(1.2*fuerza,.10*fuerza,.08*fuerza)) for l in(1,-1)]; s.luz(P+R@np.array([0,-.1,.75])*e,2.2,(1.0*fuerza,.10*fuerza,.08*fuerza)); return P
def espada_enmienda(s,L_=1.95,W_=.43):
    """hoja enorme sin filo: una columna de vertebras de hierro y una raya roja que la tacha"""
    K=np.array([.135,.130,.150]); o=[]; bl=Polygon([(-W_*.40,.0),(W_*.40,.0),(W_*.52,.16),(W_*.50,.52),(W_*.44,.56),(W_*.51,.61),(W_*.50,1.02),(W_*.41,1.07),(W_*.49,1.13),(W_*.47,L_*.90),(W_*.10,L_*1.03),(-W_*.30,L_*.93),(-W_*.50,L_*.72),(-W_*.50,.80),(-W_*.42,.75),(-W_*.51,.70),(-W_*.52,.16)]); o.append(extruir(bl,.052,.018,K,'hierro')); inn=Polygon([(-W_*.24,.12),(W_*.24,.12),(W_*.25,L_*.80),(0,L_*.90),(-W_*.25,L_*.66)]); 
    for z in(1,-1): o.append(extruir(inn,.012,.005,K*.45,'hierro').mover(p=(0,0,z*.027)))
    for k in range(11): y=.16+k*(L_*.72/10); [o.append(caja((.070-.002*k,.062,.030),(0,y,z*.040),.010,(*K*1.7,0),'viejo')) or o.append(cono(.012,.062,6,(*K*1.7,0),'viejo',0,4).mover(R=rot('x',z*1.2),p=(0,y,z*.046))) for z in(1,-1)]
    lr=s.mat('ly','luz',emi=5.); [o.append(tubo([(-W_*.50,.30,z*.036),(W_*.50,L_*.80,z*.036)],[.010,.007],n=8,m=7,K=(1,.09,.09,0),mat=lr)) for z in(1,-1)]
    o.append(tubo([(0,-.44,0),(0,.02,0)],[.021,.024],n=9,m=12,K=(*H('#6a5a50')*.6,0),mat='paño')); [o.append(aro(.0245,.005,K=(*H('#8a7a6a')*.6,0),mat='paño',n=16,m=6).mover(R=rot('z',.3),p=(0,-.40+.045*k,0))) for k in range(9)]; o.append(roca(.046,3,2,K=K,mat='hierro').mover(p=(0,-.46,0)))
    for x in(-.13,-.045,.045,.13): [o.append(tubo([(x*.75,-.02,z*.02),(x,.07,z*.062),(x*1.05,.17,z*.050)],[.024,.022,.006],n=9,m=8,K=(*K*.6,0),mat='hierro')) for z in(1,-1)]
    o.append(tubo([(-.17,-.02,0),(0,-.045,0),(.17,-.02,0)],[.030,.036,.030],n=9,m=10,K=(*K*.6,0),mat='hierro')); return o
def d31(s): # YERMO antimagia
    t=s.t; s.enc=(6.35,1.46); s.masa=1.12; mb=s.mat('ye','pbr',rug=.66,frec=11,bache=.12,vcol=1.0,vrug=.25,capa=.04); s.pose(pel=(0,.93,0),inc=(.02,.06),md=(-.50,1.06,.30),mi=(.40,.94,.26),pi=(.25,.05,.16),pd=(-.25,.05,-.12),gi=.15,cab=(-.05,.10),cd=(-1,-.1,-.4),ci=(1,.0,-.5)); s.cuerpo(K=(.050,.046,.050),mat=mb,manos=(.0,.0),ojos=False,en=0.)
    lr=s.mat('lr','luz',emi=2.2); e1=s.mat('e1','luz',emi=4.); e2=s.mat('e2','luz',emi=7.)
    for l,c,m_ in((1,(1,1,1),e1),(-1,(1,.08,.08),e2)): a=l*.40; s.pon(esfera(r=.040,n=10,m=14,K=(*c,0),mat=m_,e=(1.0,.46,.28)),'cab',np.array([math.sin(a)*.93,.10,math.cos(a)])*.1645,rot('y',a)@rot('z',-l*.38))
    s.pon(tubo([np.array(p)*.169 for p in((-.42,.16,.90),(-.36,.42,.84),(-.48,.62,.68),(-.38,.86,.46))],[.004,.007,.006,.002],n=14,m=6,K=(1,.08,.08,0),mat=lr),'cab'); s.pon(tubo([np.array(p)*.169 for p in((-.44,.0,.90),(-.36,-.26,.90),(-.46,-.50,.75))],[.005,.006,.002],n=10,m=6,K=(1,.08,.08,0),mat=lr),'cab')
    s.pon(tubo([(.012,.14,.088),(-.010,.06,.112),(.012,-.04,.108),(-.008,-.14,.090)],[.004,.013,.011,.003],n=16,m=8,K=(.005,.004,.005,0),mat='mate'),'pec'); s.pon(tubo([(.012,.12,.094),(-.010,.06,.119),(.012,-.04,.114),(-.006,-.12,.096)],[.001,.0035,.003,.001],n=16,m=6,K=(1,.08,.08,0),mat=lr),'pec')
    # bozal de hierro con ranura y cuerno partido
    a=np.linspace(-1.75,1.75,26)[None]; u=np.linspace(0,1,12)[:,None]; bb=mix(-.16,-1.15,u)+.10*np.abs(a/1.75)**2*(1-u); s.pon(lamina(np.stack(np.broadcast_arrays(np.sin(a)*np.cos(bb)*.95*.176,np.sin(bb)*1.07*.176+0*a,np.cos(a)*np.cos(bb)*.176+.012*np.exp(-(a/.5)**2)*np.sin(np.pi*u)),2),(.060,.056,.064),'hierro'),'cab')
    for k in range(5): q=(k-2)*.20; s.pon(tubo([np.array([math.sin(q)*math.cos(b_)*.95,math.sin(b_)*1.07,math.cos(q)*math.cos(b_)+.05])*.1775 for b_ in(-.42,-.62,-.82)],.0052,n=8,m=6,K=(1,.07,.06,0),mat=lr),'cab')
    for l_ in(1,-1): [s.pon(esfera(r=.011,n=7,m=9,K=(.10,.09,.10,0),mat='viejo'),'cab',np.array([math.sin(l_*q)*math.cos(b_)*.95,math.sin(b_)*1.07,math.cos(l_*q)*math.cos(b_)])*.180) for q,b_ in((1.05,-.28),(1.45,-.20),(.95,-.72),(1.35,-.66))]
    s.pon(tubo([np.array(p)*.168 for p in((-.52,.70,.42),(-.78,1.10,.50),(-.86,1.52,.42),(-.74,1.86,.22))],[.036,.031,.022,.004],n=18,m=12,K=(.020,.014,.018,0),mat='laca'),'cab'); s.pon(tubo([np.array(p)*.168 for p in((.52,.70,.42),(.70,.98,.48),(.76,1.16,.47))],[.036,.033,.027],n=9,m=12,K=(.020,.014,.018,0),mat='laca'),'cab'); s.pon(esfera(r=.021,n=8,m=10,K=(1,.12,.06,0),mat=lr,e=(1,.35,1)),'cab',np.array([.765,1.18,.47])*.168)
    Kr=H('#5a0e18'); s.pon(aro(.115,.052,K=(*Kr*.7,0),mat='paño',n=36,m=12).mover(e=(1.2,.95,1.08)),'pec',(0,.165,-.005)); s.cinta('pec',(.06,.15,-.11),[(.14,.02,-.20),(.20,-.10,-.16),(.20,.04,-.12),(.14,-.10,-.06)],.17,Kr*.7,onda=.07); s.cinta('pec',(-.02,.15,-.12),[(.10,-.12,-.18),(.12,-.16,-.12),(.12,-.06,-.12)],.14,Kr*.55,onda=.06,fase=2)
    s.tunica(1.0,.34,.112,.21,H('#1c1a20'),pl=7,am=.09,jir=.26); s.cinto(K=H('#2a1c14'),mat='cuero',h=.034,hebilla='hierro'); s.hombrera('i',.095,(.05,.048,.055),'hierro',3); 
    for l in'id': A,B=s.j['e'+l],s.j['m'+l]; [s.pon(aro(.053-.0024*k,.0105,K=(*H('#b0a48e')*.55,0),mat='paño',n=20,m=7),None,mix(A,B,.10+.105*k),hacia(B-A)@rot('z',.22*(-1)**k)) for k in range(9)]; A,B=s.j['k'+l],s.j['p'+l]; [s.pon(aro(.064-.0035*k,.011,K=(*H('#b0a48e')*.45,0),mat='paño',n=20,m=7),None,mix(A,B,.36+.105*k),hacia(B-A)@rot('z',.2*(-1)**k)) for k in range(6)]
    b=s.j['md']; R=hacia((-.10,.98,.12),(0,0,1))@rot('y',.16); s.pon(espada_enmienda(s),None,b+R[:,1]*.16,R); s.luz(b+R@np.array([.0,.9,.40]),1.7,(1.3,.35,.32)); s.luz(b+R@np.array([-.5,1.2,-.3]),1.6,(2.6,.25,.2))
    s.pon(cadena([s.j['ei'],s.j['mi']+[.05,.0,.02],s.j['mi']+[.12,-.24,.10],s.j['mi']+[.28,-.30,-.10],(.92,1.05,-.42)],.024,(.05,.048,.055),'viejo')); A,B=s.j['ei'],s.j['mi']; a=np.linspace(0,TAU*3,60); u=np.linspace(.1,.95,60)[:,None]; Q=hacia(B-A); s.pon(cadena(A+(B-A)*u+(np.stack([np.cos(a),0*a,np.sin(a)],1)*.070)@Q.T,.018,(.06,.058,.066),'viejo'))
    P=atremexus(s,t,(0.02,2.50,-.66),1.04); fl=.05*math.sin(t*1.1)
    s.pon([m_.mover(R=rot('y',-.35)@rot('z',-.38)@rot('x',.35),p=(.98,1.36+fl,-.22)) for m_ in garra((.050,.040,.046),ab=.50,e=1.08)]); s.pon([m_.mover(R=(rot('y',.35)@rot('z',.38)@rot('x',.35))@np.diag([-1,1,1.]),p=(-1.12,1.62-fl,-.36)) for m_ in garra((.050,.040,.046),ab=.62,e=1.08)])
    s.humo([(0,1.95,-.80),(.42,2.05,-.85),(-.42,2.05,-.85),(0,2.5,-1.0),(.72,1.55,-.75),(-.80,1.60,-.8),(.35,1.4,-.75),(-.35,1.4,-.75),(.0,1.0,-.7)],[.85,.75,.75,.9,.70,.70,.7,.7,.75],(.045,.010,.014),.60,8); s.humo([(math.cos(a)*.62,.12,math.sin(a)*.62) for a in np.arange(7)*.9],[.46]*7,(.022,.008,.010),.80,8); s.luz((0,2.3,-1.35),2.6,(1.6,.10,.10)); [s.luz(q_,r_,np.array(c_)) for q_,r_,c_ in(((1.55,3.35,-1.15),3.0,(5.2,.55,.42)),((-1.55,3.35,-1.15),3.0,(5.2,.55,.42)),((0,2.0,1.5),2.6,(.95,.34,.32)),((1.45,1.6,-.95),1.7,(3.2,.30,.25)),((-1.65,1.9,-1.05),1.7,(3.2,.30,.25)),((.9,1.5,.9),1.5,(.55,.22,.20)),((-1.2,1.7,.8),1.5,(.55,.22,.20)))]; s.brasas(130,(1.,.10,.10),3.2,1.25,(.003,.009),.22,(0,.1,-.2),3.6); s.brasas(70,(.02,.0,.0),3.0,1.0,(.004,.010),.3,sem=5)
def d32(s): # EL BORRADOR vacio
    t=s.t; mb=s.mat('bo','borrado',emi=1.1,a=.10); s.enc=(4.75,1.05); s.BR2=(.375,.42); q8=math.floor(t*8); s.pose(pel=(.03,.90,0),inc=(-.07,.07),md=(-.62,.66,.34),mi=(.30,1.12,.24),pi=(.21,.05,.12),pd=(-.23,.05,-.12),gi=.22,cab=(-.22,.10),cd=(-1,-.1,-.2),ci=(1,-.4,-.2)); s.cuerpo(K=(1,1,1),mat=mb,manos=(.8,.85),ojos=False,en=0.)
    g=np.random.default_rng(320+q8); neg=(.010,.008,.012); f=lambda P,r=.0085,q=None:s.pon(tubo(np.asarray(P,float)+g.standard_normal((len(P),3))*.004,lambda x:r*(.65+.5*math.sin(x*17+q8)),n=len(P)*4,m=6,K=(*neg,0),mat='mate'),q)
    E=lambda a,b,k=1.05:np.array([math.sin(a)*math.cos(b)*.95,math.sin(b)*1.07,math.cos(a)*math.cos(b)])*.168*k
    f([E(-.75+.10*u,.62-1.25*u) if True else 0 for u in np.linspace(0,1,7)],.0095,'cab'); f([E(-.75+1.5*u,.58-1.18*u) for u in np.linspace(0,1,8)],.012,'cab'); f([E(.75-1.5*u,.60-1.20*u) for u in np.linspace(0,1,8)],.012,'cab'); f([E(-.70+.115*k,(.42 if k%2 else -.10)+.05*math.sin(k)) for k in range(13)],.0085,'cab')
    ro=s.mat('ro','luz',emi=3.4); s.pon(esfera(r=.030,n=9,m=12,K=(1,.16,.14,0),mat=ro,e=(1,.7,.4)),'cab',E(-.36,.12,1.03),rot('y',-.36)); s.pon(esfera(r=.016,n=8,m=10,K=(1,.16,.14,0),mat=ro,e=(1,1,.4)),'cab',E(.42,.05,1.03),rot('y',.42))
    f([(-.13,.17,.10),(-.04,.06,.125),(.05,-.05,.12),(.13,-.18,.085)],.012,'pec'); f([(.13,.16,.10),(.04,.05,.125),(-.05,-.06,.12),(-.12,-.19,.085)],.012,'pec'); f([((-.12 if k%2 else .12)*(1-.05*k),.14-.030*k,.108) for k in range(10)],.007,'pec')
    A,B,C_=s.j['hd'],s.j['ed'],s.j['md']; [f(mix(P0,P1,u)+np.array([math.cos(u*34)*.052,0,math.sin(u*34)*.052]) for u in np.linspace(0,1,22)) if False else None for P0,P1 in((A,B),(B,C_))]
    for P0,P1,n_ in((A,B,9),(B,C_,12)): Q=hacia(P1-P0); u=np.linspace(.08,.92,n_*2); a=u*TAU*n_*.16+np.sin(u*23+q8); f(P0+(P1-P0)*u[:,None]+(np.stack([np.cos(a),0*a,np.sin(a)],1)*.047)@Q.T,.0042)
    for k in range(13): a=k/13*TAU+q8*.37; r0=.34+.10*g.random(); P=[(math.cos(a+j*.13)*r0*(1+.22*(j%2)),.35+.095*j+.9*((k*.37)%1),math.sin(a+j*.13)*r0*(1+.22*(j%2))) for j in range(7)]; f(P,.0055)
    gg=np.random.default_rng(33)
    for k in range(60): a=k*2.4; r=.25+.70*gg.random(); y=((gg.random()-t*.10)%1)*1.7; s.pon(tubo([(-.012,0,0),(.0,.004,0),(.012,-.002,.003)],.0048,n=5,m=6,K=(.62,.50,.50,0),mat='mate'),None,(math.cos(a)*r,y,math.sin(a)*r),rot('y',k)@rot('x',k*1.7+t))
    for k in range(26): a=k*2.4+1; r=.2+.62*gg.random(); s.pon(tubo([(-.016,0,0),(.0,.004,0),(.016,-.002,.003)],.0062,n=5,m=6,K=(.62,.50,.50,0),mat='mate'),None,(math.cos(a)*r,.006,math.sin(a)*r),rot('y',k))
    q=s.j['md']; s.halo(q+[0,-.05,.05],.24,(.75,.74,.72)); s.luz(q+[0,0,.2],1.8,(.7,.69,.66)); s.luz((0,1.3,-.8),2.,(.6,.58,.56)); s.brasas(90,(1.,.98,.94),2.2,.9,(.002,.007),.15,fuerza=1.9,baja=True)
OR=dict(bet=(.42,1.62),bel=(-.36,1.66),mei=(.02,1.98),c1=(.13,1.02),c2=(0,1.06),c3=(-.13,1.10),sai=(.34,.30),rig=(-.40,.36),e1=(-.72,1.52),e2=(-.80,1.80),e3=(-.78,1.24),e4=(-.66,2.05),m1=(.62,1.90),m2=(.58,2.20),m3=(.72,2.28))
OR={k:(-x,y) for k,(x,y) in OR.items()} # como se ve en el cielo: Betelgeuse arriba a la izquierda, Rigel abajo a la derecha
OL=[('bet','bel'),('bet','mei'),('bel','mei'),('bet','c1'),('bel','c3'),('c1','c2'),('c2','c3'),('c1','sai'),('c3','rig'),('sai','rig'),('bel','e1'),('e1','e2'),('e1','e3'),('e2','e4'),('bet','m1'),('m1','m2'),('m1','m3')]
def d33(s): # ORION estrellas
    t=s.t; mb=s.mat('es','estrellas','#5a9cff',emi=2.4,a=.85,b=1.5); y=.05+.03*math.sin(t*1.3); s.enc=(5.0,1.22); s.pose(pel=(0,.94+y,0),inc=(.0,.02),md=(-.44,1.24,.36),mi=(.42,1.02,.22),pi=(.10,.14,.06),pd=(-.12,.10,-.08),gi=-.1,cab=(-.18,.12),cd=(-.9,-.6,0)); s.cuerpo(K=(1,1,1),mat=mb,manos=(1.,.6),ojos=False,en=0.)
    s.ojos('#ffffff',sep=.37,tam=1.18,fuerza=5.5); lb=s.mat('be','luz',emi=9.)
    for k,x in enumerate((-.055,0,.055)): s.pon(esfera(r=.021,n=10,m=12,K=(.85,.93,1.),mat=lb),'pel',(x,.075+.016*x/.055*.4,.092-abs(x)*.22)); s.halo(s.j['pel']+[x,.078,.11],.10,(.7,.85,1.2))
    zc=-.52; e_=1.0; g=np.random.default_rng(33)
    for a,b_ in OL: A=np.array([*OR[a],zc]); B=np.array([*OR[b_],zc]); u=np.linspace(0,1,14); s.arco(A[None]*(1-u)[:,None]+B[None]*u[:,None]+[0,y,0],.0065,(H('#7ab0ff')*1.25)[None]*(.65+.35*np.sin(u*9-t*3))[:,None])
    for k,(n_,(x,y2)) in enumerate(OR.items()): c=H('#ffb07a') if n_=='bet' else (H('#9ac4ff') if n_=='rig' else np.array([.85,.92,1.])); r_=.034 if n_ in('bet','rig') else .023 if n_[0] in'cbs' else .015; q=np.array([x,y2+y,zc]); tw=.8+.2*math.sin(t*4+k*1.7); s.halo(q,r_*1.0,c*9*tw); s.halo(q,r_*4.6,c*.55*tw); s.arco([q-[r_*5,0,0],q-[r_,0,0],q,q+[r_,0,0],q+[r_*5,0,0]],[0.0005,.002,.0035,.002,.0005],np.array([c*0,c*2,c*5,c*2,c*0])); s.arco([q-[0,r_*5,0],q-[0,r_,0],q,q+[0,r_,0],q+[0,r_*5,0]],[0.0005,.002,.0035,.002,.0005],np.array([c*0,c*2,c*5,c*2,c*0]))
    s.fx.append(lambda w,R,c,Z:None); q=s.j['md']+np.array([-.02,.17,.10]); s.halo(q,.050,(6.,7.,9.)); s.halo(q,.24,(.55,.75,1.25)); s.luz(q,2.,H('#7ab0ff')*1.0); [s.arco([q-d*.26,q-d*.05,q,q+d*.05,q+d*.26],[.0006,.004,.007,.004,.0006],np.array([[0,0,0],[2,2.4,3.4],[6,7,9.],[2,2.4,3.4],[0,0,0]])) for d in(np.array([1.,0,0]),np.array([0,1.,0]))]
    f=g.random((420,5)); a=f[:,0]*TAU*2+t*.22; r=.15+1.05*f[:,1]**.6; P=np.stack([np.cos(a)*r,1.05+(f[:,2]-.5)*2.0*(1-.45*f[:,1])+.10*np.sin(a*2+t),np.sin(a)*r*.6-.32],1); K_=mix(H('#5a8cff')[None],H('#c08aff')[None],f[:,3][:,None]); s.fx.append(lambda w,R,c,Z:w.chispa(R,c,Z,s.mundo(P),.002+.005*f[:,4]**3,K_*(.6+2.2*f[:,4]**2)[:,None]))
    s.fx.insert(0,lambda w,R,c,Z:w.chispa(R,c,Z,s.mundo([(0,1.1,-.9),(.4,1.5,-1.),(-.4,.8,-1.)]),np.array([1.1,.7,.7]),np.array([[.020,.034,.12],[.045,.018,.10],[.012,.040,.11]]))); s.luz((0,1.2,-.9),2.4,H('#4a7aff')*.8)
