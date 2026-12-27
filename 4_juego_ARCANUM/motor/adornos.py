"""Version 2.0: lo que se suma al traje de cada mago (hombreras, faldones, botas, collares, cadenas, emblemas...). eN(s) corre despues de dN(s)."""
from magos3d import *; from formas import lamina as lam
ORO_=(1,.72,.30); L2='id'
import formas as _F
def cristal(r=.1,h=1.,lados=6,punta=.35,sem=0,K=(1,1,1,0),mat='hielo',torc=.12): return _F.cristal(r,h,lados,punta,int(sem)%97+3,K,mat,torc)
def roca(r=1.,sem=0,n=2,dur=.28,e=(1,1,1),K=(1,1,1,0),mat='piedra',plano=True): return _F.roca(r,int(sem)%97+3,n,dur,e,K,mat,plano)
def _g(s): return s.masa
def luzm(s,k='ge',e=2.6): return s.mat('z'+k,'luz',emi=e)
def gema(s,q,p,r=.022,col=None,d=(0,0,1),mat='oro',K=ORO_,e=2.6):
    R=hacia(d,(0,1,0) if abs(d[1])<.9 else (0,0,1)); c=s.col2 if col is None else np.array(col,float); s.pon(esfera(r=r,n=8,m=12,K=(*c,0),mat=luzm(s,'ge',e),e=(1,.5,1)),q,p,R); s.pon(aro(r*1.22,r*.26,K=(*K,0),mat=mat,n=18,m=6),q,p,R)
def collar(s,K=ORO_,mat='oro',p=(0,.02,.128),g=True,r=.086):
    m=s.masa**.6; s.pon(aro(r*m,.0105,K=(*K,0),mat=mat,n=26,m=7),'pec',(0,.150,-.004),rot('x',.12),(1.15,1,1.02))
    if g:
        for l in(1,-1): s.pon(tubo([(l*.078*m,.142,.045),(l*.045*m,.085,.105*m),(p[0],p[1]+.02,p[2]*m)],.0048,n=8,m=6,K=(*K,0),mat=mat),'pec')
        gema(s,'pec',(p[0],p[1],p[2]*m),.022)
def bolsas(s,K=(.14,.075,.035),xs=(.105,-.095),z=.066,mat='cuero'):
    for x in xs: s.pon(caja((.062,.072,.040),b=.010,K=(*K,0),mat=mat),'pel',(x,-.040,z),rot('y',x*4)); s.pon(caja((.066,.030,.046),b=.008,K=(*(np.array(K)*.62),0),mat=mat),'pel',(x,-.012,z),rot('y',x*4)); s.pon(esfera(r=.0085,n=6,m=8,K=(*ORO_,0),mat='oro'),'pel',(x*1.18,-.026,z+.026))
def botas(s,K=(.10,.06,.035),mat='cuero',K2=ORO_,m2='oro',a=.40):
    g=s.masa**.7
    for l in L2:
        A,B=s.j['k'+l],s.j['p'+l]; q=s.j['p'+l]; dx=(.20 if l=='i' else -.20)+q[0]*.25; an=math.atan2(dx*.55,1); d=np.array([math.sin(an),0,math.cos(an)])
        s.pon(tubo([mix(A,B,a),mix(A,B,.72),B+[0,.015,0]],[.066*g,.055*g,.055*g],n=8,m=14,K=(*K,0),mat=mat,tapas=False)); s.pon(aro(.068*g,.0125*g,K=(*K2,0),mat=m2,n=20,m=7).mover(R=hacia(B-A),p=mix(A,B,a))); s.pon(aro(.058*g,.0075*g,K=(*K2,0),mat=m2,n=18,m=6).mover(R=hacia(B-A),p=mix(A,B,.86)))
        s.pon(esfera(r=1,n=9,m=14,K=(*K,0),mat=mat,e=(.054*g,.047*g,.108*g)).mover(R=rot('y',an),p=(q[0]+d[0]*.055,max(.040,q[1]+.004),q[2]+d[2]*.055))); s.pon(esfera(r=1,n=7,m=12,K=(*K2,0),mat=m2,e=(.040*g,.030*g,.045*g)).mover(R=rot('y',an),p=(q[0]+d[0]*.128,max(.036,q[1]-.002),q[2]+d[2]*.128)))
def faldon(s,K,L_=.56,w=.085,adelante=True,atras=False,mat='paño',ab=.35,z0=.100):
    """panel de tela al frente (o atras); si hay tunica se corta de la tunica misma y va por encima, asi nunca se cruzan"""
    lados=(1,) if adelante and not atras else (1,-1) if adelante else (-1,); tu=getattr(s,'_tun',None)
    if tu:
        m=s.ms[tu[0]]; nu,nv=tu[1:]
        if len(m.V)==nu*nv:
            R,p=s.marco('pel'); G=m.V.reshape(nu,nv,3)[:,:-1].astype(float); N=m.N.reshape(nu,nv,3)[:,:-1].astype(float); N/=np.maximum(np.linalg.norm(N,axis=2,keepdims=True),1e-9); ra=G-p; ra=ra-(ra@R[:,1])[...,None]*R[:,1]; N=N*np.where((N*ra).sum(2)<0,-1,1)[...,None]; q=(G[nu//3]-p)@R; an=np.arctan2(q[:,0],q[:,2])
            for sg in lados:
                da=(an-(0 if sg>0 else math.pi)+math.pi)%TAU-math.pi; c=int(np.argmin(np.abs(da))); W_=w*5.2; h=max(3,int(round(W_/TAU*(nv-1)))); ix=[(c+k)%(nv-1) for k in range(-h,h+1)]; u1=max(6,min(nu,int(round(nu*min(1.,L_/.66*.97))))); g=G[:u1][:,ix]+N[:u1][:,ix]*(.013+.004*np.linspace(0,1,u1)[:,None,None]); g[:,0]-=0; s.ms.append(lam(g,K,mat)); hasattr(s,'_marca') and (s._marca('tunica',.35),s._orla((u1,2*h+1),'tunica',.35,.085))
            return
    for sg in lados:
        nu,nv=13,7; u=np.linspace(0,1,nu)[:,None]; v=np.linspace(-1,1,nv)[None]; X=v*w*(1+ab*u)*s.masa**.5; Y=.012-L_*u+0*v; Z=sg*((z0*s.masa if sg>0 else .088*s.masa)+.17*u**1.25-.022*v*v+.012*np.sin(v*5+u*7+s.t*1.4)*u); R,p=s.marco('pel'); G=np.stack([X+0*u,Y,Z],2).reshape(-1,3)@R.T+p; G=s._fuera(G,mar=.030).reshape(nu,nv,3); s.ms.append(lam(G,K,mat))
        if hasattr(s,'_marca'): s._marca('tunica',.35); s._orla((nu,nv),'dir',.35,.085,R@np.array([0,0,float(sg)]))
def tasetas(s,K,mat='hierro',an=(1.05,1.95,-1.05,-1.95),h=.15,w=.105,K2=ORO_):
    g=s.masa
    for a in an:
        R=rot('y',a)@rot('x',-.30); s.pon(caja((w,h,.014),b=.010,K=(*K,0),mat=mat),'pel',(math.sin(a)*.118*g,-.078,math.cos(a)*.100*g),R); s.pon(caja((w+.008,.016,.020),b=.005,K=(*K2,0),mat='oro'),'pel',(math.sin(a)*.140*g,-.148,math.cos(a)*.122*g),R)
def picos(s,K,mat='hierro',n=3,r=.020,h=.085,l=L2):
    for x in l:
        sg=1 if x=='i' else -1
        for k in range(n): s.pon(cono(r,h*(1-.18*k),10,(*K,0),mat,n=4),'h'+x,(sg*(.035+.030*k),.052-.022*k,-.004),rot('z',-sg*(.35+.42*k)))
def cadena(s,q,A,B,n=9,cae=.06,K=(.55,.55,.6),mat='acero',r=.0125):
    A,B=np.array(A,float),np.array(B,float); d=nor(B-A)
    for k in range(n): t=(k+.5)/n; p=A+(B-A)*t; p[1]-=cae*4*t*(1-t); s.pon(aro(r,r*.27,K=(*K,0),mat=mat,n=10,m=5,plano='xy' if k%2 else 'yz').mover(e=(1,1.35,1)),q,p,hacia(d,(0,0,1)) if abs(d[2])<.9 else None)
def runas(s,q,pts,col=None,e=3.2,w=.010):
    m=luzm(s,'rn',e); c=s.col2 if col is None else np.array(col,float)
    for p,L_,g in pts: s.pon(caja((w,L_,.008),b=.0025,K=(*c,0),mat=m),q,p,rot('z',g))
def boton(s,q,ps,r=.011,K=ORO_,mat='oro'):
    for p in ps: s.pon(esfera(r=r,n=6,m=10,K=(*K,0),mat=mat,e=(1,1,.6)),q,p)
def solapa(s,K,mat='paño',K2=None):
    for l in(1,-1): P=Polygon([(0,0),(.060,.012),(.082,-.10),(.030,-.20),(.0,-.24)]) if l>0 else Polygon([(0,0),(-.060,.012),(-.082,-.10),(-.030,-.20),(0,-.24)]); s.pon(extruir(P,.010,.003,(*K,0),mat),'pec',(l*.030,.130,.098),rot('x',-.10)@rot('y',l*.28))
def espada(s,q,p,R,L_=.42,K=(.75,.8,.9),mat='acero',K2=ORO_):
    s.pon([caja((.030,L_,.007),(0,-L_/2-.03,0),b=.0032,K=(*K,0),mat=mat),caja((.095,.014,.020),(0,-.022,0),b=.005,K=(*K2,0),mat='oro'),tubo([(0,-.02,0),(0,.085,0)],.0095,n=4,m=8,K=(.12,.06,.04,0),mat='cuero'),esfera((0,.095,0),.015,8,10,(*K2,0),'oro')],q,p,R)
def peludo(s,q,c,R,n=26,L_=.11,K=(.6,.5,.4),abre=.9,cae=.35,r=.024):
    g=np.random.default_rng(s.n)
    for k in range(n):
        a=k/n*TAU+g.uniform(-.1,.1); d=np.array([math.sin(a),-cae+g.uniform(-.25,.25),math.cos(a)*.9]); b=np.array(c,float)+[math.sin(a)*R,g.uniform(-.015,.02),math.cos(a)*R*.88]; l=L_*g.uniform(.7,1.2); s.pon(tubo([b,b+d*l*.5*abre+[0,.012,0],b+d*l*abre+[0,-l*.45,0]],[r,r*.72,.002],n=5,m=6,K=(*(np.array(K)*g.uniform(.65,1.15)),0),mat='pelo'),q)
H=hexa
def e1(s):
    collar(s,(.62,.58,.85),'hierro'); tasetas(s,H('#4a4468'),'hierro',K2=(.80,.70,1.)); faldon(s,H('#24104e'),.60); botas(s,H('#1c1433'),'cuero',(.55,.50,.75),'hierro'); picos(s,H('#8d86a8'),'hierro',3)
    for l in(1,-1): s.pon(cristal(.030,.17,5,.4,l,(*s.col2*.6,0),'cristal'),'pec',(l*.20,.34,-.17),rot('z',-l*.45)); s.pon(cristal(.022,.12,5,.4,l+4,(*s.col2*.6,0),'cristal'),'pec',(l*.30,.27,-.20),rot('z',-l*.8))
def e2(s):
    k=H('#8a8468'); a=np.linspace(0,TAU,13)[:-1]; [s.pon(roca(.075+.02*(i%3),i+70,2,.3,(1,.8,.8),k*(.8+.1*(i%3)),'musgo'),'pel',(math.sin(x)*.23,.0,math.cos(x)*.19)) for i,x in enumerate(a)]
    for l in L2:
        sg=1 if l=='i' else -1; runas(s,'b'+l,[((sg*.0,.08+.05*i,.125),.030,.6*(-1)**i) for i in range(4)],e=3.5,w=.012); s.pon(cristal(.045,.22,6,.35,sg,(*H('#7fd06a')*.6,0),'cristal'),'h'+l,(sg*.12,.24,-.06),rot('z',-sg*.4)); s.pon(cristal(.032,.15,6,.35,sg+3,(*H('#7fd06a')*.6,0),'cristal'),'h'+l,(sg*.20,.18,-.02),rot('z',-sg*.8))
    for i in range(16): a=i*2.4; s.pon(hojita(.05,H('#5f8a3a')*(.7+.05*(i%5))),'pec',(math.cos(a)*.28,.93+.02*(i%3),-.10+math.sin(a)*.12),rot('y',a)@rot('x',-.9))
def e3(s):
    s.cinto(K=H('#4a2410'),mat='cuero',r=0.112,h=0.034,hebilla='oro')
    K1,K2=H('#d9a860'),H('#7a3f1c'); botas(s,K2*.8,'cuero'); bolsas(s,H('#6b3a1a'),(.11,-.10)); faldon(s,K2,.62,.075); collar(s,ORO_,'oro',(0,-.06,.135)); s.pon(tubo([(.155,.10,.03),(.03,-.05,.128),(-.11,-.22,.070)],.013,n=10,m=8,K=(*H('#4a2410'),0),mat='cuero'),'pec')
    for i in range(4): t=.2+.2*i; p=np.array([.155,.10,.03])*(1-t)+np.array([-.11,-.22,.070])*t; s.pon([torno([(.001,-.024),(.012,-.022),(.013,.008),(.007,.016),(.007,.024),(.001,.025)],10,(1,.72,.30,0),'oro')],'pec',(p[0]+.01,p[1]+.02,.142-.02*abs(i-1.5)),rot('z',.6))
    for l in(1,-1): s.pon(aro(.022,.004,K=(*ORO_,0),mat='oro',n=16,m=6,plano='yz'),'cab',(l*.176,-.075,.02))
    s.hombrera('id',.075,K1*.9,'paño',2)
def e4(s):
    s.cinto(K=H('#0c2c3c'),mat='cuero',r=0.112,h=0.034,hebilla='acero')
    Kc=H('#9fc4d0'); s.hombrera('id',.082,Kc,'acero',2); picos(s,Kc,'acero',3,.017,.11); botas(s,H('#0c2c3c'),'cuero',Kc,'acero'); P=Polygon([(.02,.13),(-.055,.0),(-.008,.006),(-.026,-.12),(.058,.026),(.010,.018)]); s.pon(extruir(P,.012,.003,(*s.col2,0),luzm(s,'ry',5.5)),'pec',(0,-.015,.118)); faldon(s,H('#0e3a4e'),.40,.070); collar(s,Kc,'acero',g=False)
    for l in L2:
        for i in range(4): A,B=s.j['h'+l],s.j['e'+l]; s.pon(aro(.050,.006,K=(*H('#c98a4a'),0),mat='cobre',n=18,m=6).mover(R=hacia(B-A),p=mix(A,B,.35+.14*i)))
def e5(s):
    K=H('#cfd9c8'); [s.pon(esfera(r=.0165,n=7,m=9,K=(*H('#6a3a1c'),0),mat='madera'),'pec',(math.sin(a)*.098,.115-.10*(1-math.cos(a))*.5-(.12 if abs(a)<.1 else 0),.028+.10*max(0,math.cos(a)))) for a in np.linspace(-2.2,2.2,17)]; bolsas(s,H('#7a5a3a'),(-.13,)); s.hombrera('id',.070,H('#2f7a66'),'paño',2)
    for l in L2:
        A,B=s.j['k'+l],s.j['p'+l]; [s.pon(aro(.046-.003*i,.007,K=(*K*.8,0),mat='paño',n=16,m=6).mover(R=hacia(B-A)@rot('x',.25*(-1)**i),p=mix(A,B,.45+.11*i))) for i in range(5)]
    for i in range(3): s.pon(pluma_(.16-.02*i,H('#3aa58a')*(1-.15*i)),'cab',(.12,.16,-.12),rot('z',-.6-.25*i)@rot('x',-.6))
def pluma_(L_=.15,K=(.2,.6,.5)): u=np.linspace(0,1,8)[:,None]; v=np.linspace(-1,1,5)[None]; w=.026*np.sin(np.pi*np.clip(u*.92+.06,0,1))**.7; return lam(np.stack([v*w,u*L_+0*v,.03*u*u-.006*np.abs(v)+0*v],2),K,'hoja')
def e6(s):
    s.cinto(K=H('#ffb03a'),mat='oro',r=0.114,h=0.028,hebilla=None)
    collar(s,ORO_,'oro'); faldon(s,H('#8a1a5e'),.62,.080); s.hombrera('id',.074,H('#ffb03a'),'oro',2); botas(s,H('#5a1440'),'cuero')
    for l in(1,-1):
        for i in range(3): s.pon(torno([(.001,.026),(.009,.020),(.012,.0),(.020,-.016),(.017,-.018),(.001,-.010)],12,(1,.72,.30,0),'oro'),'pel',(l*(.075+.035*i),-.050-.012*i,.090-.022*i))
        s.cinta('pel',(l*.04,.0,-.10),[(l*.06,-.10,-.10),(l*.05,-.22,-.05),(l*.02,-.24,.0)],.060,H('#ff8fc4'),onda=.05,fase=l); s.pon(torno([(.001,.018),(.010,.012),(.016,-.010),(.001,-.008)],10,(1,.72,.30,0),'oro'),'cab',(l*.178,-.09,.02))
def e7(s):
    s.cinto(K=H('#2a100a'),mat='cuero',r=0.114,h=0.036,hebilla='oro')
    K=H('#3a1410'); 
    for l in L2: sg=1 if l=='i' else -1; s.pon([roca(.085,5+sg,2,.3,(1.15,.7,1),(.06,.04,.035),'basalto')],'h'+l,(sg*.030,.030,0)); s.pon(aro(.085,.010,K=(*ORO_,0),mat='bronce',n=22,m=6),'h'+l,(sg*.026,.0,0),rot('z',-sg*.4)); 
    m=luzm(s,'fl',3.0)
    for i in range(7): a=(i-3)*.42; s.pon(cono(.020,.085+.045*math.cos(a*1.1),8,(1.,.42+.06*(3-abs(i-3)),.10,0),m,.03,6),'cab',(math.sin(a)*.150,.110+.03*math.cos(a),.02-.02*abs(i-3)*.3),rot('z',-a*.75))
    s.pon(aro(.158,.0115,K=(*ORO_,0),mat='oro',n=34,m=7),'cab',(0,.095,0),rot('x',-.12)); collar(s,ORO_,'oro'); botas(s,K,'cuero',ORO_,'bronce'); faldon(s,H('#6a1a10'),.58); bolsas(s,(.12,.05,.03),(-.10,))
def e8(s):
    for i in range(6): a=(i-2.5)*.55; s.pon(cristal(.034,.17+.05*math.cos(a),5,.45,i,(.05,.04,.045,0),'basalto'),'pec',(math.sin(a)*.18,.22,-.15),rot('z',-a*.8)@rot('x',-.5))
    for l in(1,-1): s.pon(cono(.036,.20,10,(.10,.07,.06,0),'basalto',.10,8),'cab',(l*.115,.12,.0),rot('z',-l*.7))
    cadena(s,'pel',(-.17,.0,.11),(.17,.0,.11),12,.05,(.5,.42,.36),'viejo',.017); tasetas(s,(.10,.07,.06),'basalto',(.9,-.9,2.0,-2.0),.17,.12,(1.,.42,.12)); botas(s,(.07,.05,.045),'basalto',(.9,.45,.2),'bronce')
def e9(s):
    s.pon(tubo([(-.150,.10,.035),(-.02,-.05,.126),(.115,-.22,.070)],.014,n=10,m=8,K=(.10,.05,.03,0),mat='cuero'),'pec'); [s.pon([esfera(r=.021,n=8,m=10,K=(.05,.045,.05,0),mat='hierro'),tubo([(0,.018,0),(.006,.034,0)],.004,n=3,m=5,K=(1.,.5,.2,0),mat=luzm(s,'me',3))],'pec',(-.105+.062*i,.055-.075*i,.128-.012*abs(i-1))) for i in range(4)]
    for l in(1,-1): espada(s,'pel',(l*.13,-.02,-.02),rot('z',l*.35)@rot('x',.4),.20,(.55,.55,.6))
    s.hombrera('id',.074,H('#2c2a30'),'cuero',3); botas(s,H('#1c1a1e'),'cuero',(.45,.40,.38),'viejo'); bolsas(s,H('#3a2418'),(.10,)); collar(s,(.45,.42,.42),'viejo',g=False)
def e10(s):
    for l in L2:
        sg=1 if l=='i' else -1
        for i in range(4): s.pon(cristal(.026-.003*i,.17-.025*i,6,.4,i+sg*7,(*H('#bfeeff')*.8,0),'hielo'),'h'+l,(sg*(.02+.035*i),.03-.012*i,-.02+.02*(i%2)),rot('z',-sg*(.15+.38*i)))
    peludo(s,'pec',(0,.150,-.004),.082,24,.10,(.86,.92,.98),.8,.25,.026); collar(s,(.80,.90,1.),'acero',(0,.0,.132)); faldon(s,H('#2a5a86'),.66); s.cinto(K=(.80,.90,1.),mat='acero',h=.020,hebilla=None); gema(s,'pel',(0,.02,.095),.026); botas(s,H('#1c3a58'),'cuero',(.80,.90,1.),'acero')
def e11(s):
    b=(.80,.52,.22); 
    for l in L2: sg=1 if l=='i' else -1; s.pon(torno([(.012,.060),(.062,.044),(.100,.006),(.104,-.016),(.094,-.018)],22,(*b,0),'bronce'),'h'+l,(sg*.030,.012,0),rot('z',-sg*.45)); [s.pon(esfera(r=.0085,n=5,m=8,K=(*ORO_,0),mat='oro'),'h'+l,(sg*(.03+math.cos(a)*.085),.005+sg*0-.02*math.cos(a)*1.0,math.sin(a)*.092),None) for a in np.linspace(0,TAU,9)[:-1]]
    for l in(1,-1): s.pon(tubo([(l*.10,.33,-.10),(l*.20,.26,-.24),(l*.17,.02,-.24),(l*.09,-.06,-.16)],.019,n=18,m=9,K=(.10,.10,.11,0),mat='cuero'),'pec'); s.pon(torno([(.001,.17),(.060,.15),(.066,.12),(.066,-.12),(.060,-.15),(.001,-.17)],18,(*b,0),'cobre'),'pec',(l*.072,-.05,-.185))
    [s.pon(caja((.050,.062,.034),b=.008,K=(.30,.31,.34,0),mat='hierro'),'pel',(math.sin(a)*.125,.0,math.cos(a)*.105),rot('y',a)) for a in(-.55,0,.55,1.2,-1.2)]; s.pon([aro(.036,.007,K=(*ORO_,0),mat='oro',n=22,m=6,plano='xy'),torno([(.001,.004),(.032,.002),(.032,-.004)],18,(1.,.85,.45,0),luzm(s,'di',1.6)).mover(R=rot('x',math.pi/2))],'pec',(.0,.045,.140)); botas(s,(.16,.13,.10),'cuero',b,'bronce')
def e12(s):
    K=H('#cfc8e6'); [s.pon(esfera(r=.0115,n=6,m=8,K=(.95,.93,1.,0),mat='porcelana'),'pec',(math.sin(a)*.094,.120-.07*(1+math.cos(a))*.5,.024+.095*max(0,math.cos(a)))) for a in np.linspace(-1.9,1.9,17)]; faldon(s,H('#6a6488'),.68,.080); s.hombrera('id',.070,K*.8,'paño',3); s.cinto(K=H('#6a6488'),mat='paño',h=.034,hebilla=None); gema(s,'pel',(0,.02,.092),.022,(.8,.75,1.))
    for l in(1,-1):
        for i in range(2): s.pon([caja((.036,.110,.003),b=.001,K=(.93,.90,.80,0),mat='hoja'),caja((.010,.060,.005),b=.001,K=(.75,.10,.12,0),mat='mate')],'cab',(l*(.205+.012*i),-.03-.03*i,.10-.12*i),rot('y',l*.5)); s.pon(tubo([(l*(.205+.012*i),.085,.10-.12*i),(l*(.205+.012*i),.028-.03*i,.10-.12*i)],.0022,n=3,m=4,K=(.75,.10,.12,0),mat='cuero'),'cab')
def e13(s):
    rosa=(1.,.42,.55)
    for q,p in(('hi',(.03,.07,.02)),('hd',(-.03,.07,.02)),('hi',(.09,.03,-.03)),('hd',(-.09,.03,-.03)),('pec',(.05,.04,.125)),('cab',(.10,.13,.09))):
        for i in range(5): a=i*TAU/5; s.pon(esfera(r=1,n=6,m=8,K=(*rosa,0),mat='hoja',e=(.017,.006,.026)),q,(p[0]+math.sin(a)*.021,p[1]+.004,p[2]+math.cos(a)*.021),rot('y',a)@rot('x',-.45))
        s.pon(esfera(r=.010,n=6,m=8,K=(1.,.8,.25,0),mat='oro'),q,(p[0],p[1]+.008,p[2]))
    for l in L2:
        A,B=s.j['h'+l],s.j['e'+l]; R=hacia(B-A); a=np.linspace(0,TAU*2.2,26); s.pon(tubo(np.stack([np.cos(a)*.062,np.linspace(0,.26,26),np.sin(a)*.062],1)@R.T+A,.009,n=26,m=6,K=(*H('#3f7a2a'),0),mat='corteza')); [s.pon(hojita(.045,H('#5fa83a')).mover(R=R@rot('y',a[i])@rot('x',-.8),p=np.array([math.cos(a[i])*.075,.26*i/26,math.sin(a[i])*.075])@R.T+A)) for i in range(2,26,4)]
        A,B=s.j['k'+l],s.j['p'+l]; a=np.linspace(0,TAU*1.8,20); R=hacia(B-A); s.pon(tubo(np.stack([np.cos(a)*.060,np.linspace(.04,.32,20),np.sin(a)*.060],1)@R.T+A,.010,n=20,m=6,K=(*H('#5a3a1c'),0),mat='corteza'))
    [s.pon(seta_(.05-.008*i,(.85,.35,.20)),'pec',(-.10+.05*i,.18+.01*i,-.075),rot('x',-.4)) for i in range(3)]
def seta_(r=.05,K=(.7,.2,.6)): return [torno([(.001,r*.95),(r*.55,r*.80),(r*.95,r*.35),(r*1.0,r*.18),(r*.8,r*.22),(.001,r*.40)],14,(*K,0),'laca'),tubo([(0,-r*.7,0),(0,r*.45,0)],r*.24,n=4,m=8,K=(.92,.88,.80,0),mat='mate')]
def e14(s):
    for l in L2:
        sg=1 if l=='i' else -1; [s.pon(seta_(.055-.010*i,(.60,.14,.62) if i%2==0 else (.35,.62,.16)),'h'+l,(sg*(.0+.045*i),.055-.018*i,.012*(-1)**i),rot('z',-sg*(.1+.35*i))) for i in range(3)]
    n=26; a=np.linspace(0,TAU,n+1); u=np.linspace(0,1,5)[:,None]; r=.075+.105*u; s.pon(lam(np.stack([np.sin(a)[None]*r,.155-.045*u**2+.012*np.cos(a*13)[None]*u,np.cos(a)[None]*r*.92],2),(.92,.80,.95),'paño'),'pec'); collar(s,(.55,.80,.30),'laca',(0,-.01,.132)); faldon(s,H('#5c1a66'),.62); botas(s,H('#2f4a1c'),'cuero',(.70,.45,.80),'laca'); bolsas(s,(.20,.13,.08),(.11,)); gema(s,'pel',(0,.02,.095),.022,(.7,1.,.3))
def e15(s):
    s.cinto(K=H('#2a140a'),mat='cuero',r=0.113,h=0.036,hebilla=None)
    peludo(s,'pec',(0,.165,-.012),.088,34,.17,H('#7a3a24'),1.,.45,.034); peludo(s,'pec',(0,.135,-.012),.100,26,.13,H('#d9b48a'),.9,.6,.024)
    a=np.linspace(-1.5,1.5,13); s.pon(tubo(np.stack([np.sin(a)*.125,.045-.10*np.cos(a)+.03,.055+.085*np.cos(a)],1),.0052,n=20,m=5,K=(.12,.06,.03,0),mat='cuero'),'pec'); [s.pon(cono(.0095,.050,8,(.94,.90,.80,0),'hueso',.008,4),'pec',(math.sin(x)*.125,.072-.10*math.cos(x),.062+.088*math.cos(x)),rot('x',math.pi)) for x in a[1:-1]]
    s.pon(tubo([(0,-.02,-.09),(.03,-.06,-.24),(.10,-.02,-.38),(.16,.08,-.44)],[.022,.055,.050,.006],n=14,m=9,K=(*H('#8a4428'),0),mat='pelo'),'pel'); botas(s,H('#3a1c10'),'cuero',(.75,.62,.45),'pelo'); [s.pon(pluma_(.17-.02*i,(.85,.80,.70) if i%2==0 else (.75,.22,.12)),'cab',(-.13,.05,-.09),rot('z',.8+.3*i)@rot('x',-.7)) for i in range(3)]; bolsas(s,(.18,.09,.045),(.11,))
def e16(s):
    for l in L2:
        sg=1 if l=='i' else -1; [s.pon(pluma_(.24-.03*i,(.045,.025,.12)),'h'+l,(sg*(.01+.028*i),.02-.012*i,-.01),rot('z',-sg*(.7+.42*i))@rot('x',-.2)) for i in range(5)]
    for i in range(5): a=(i-2)*.45; s.pon(cristal(.018,.14+.04*math.cos(a),4,.5,i,(.05,.02,.13,0),'basalto'),'cab',(math.sin(a)*.24,.20+.06*math.cos(a),-.14),rot('z',-a)); 
    gema(s,'pec',(0,.10,.112),.028,(.62,.35,1.),e=4); faldon(s,(.040,.022,.10),.66,.080); tasetas(s,(.06,.04,.14),'hierro',(1.2,-1.2),.16,.10,(.45,.32,.80)); botas(s,(.040,.025,.09),'cuero',(.45,.35,.75),'hierro')
def e17(s):
    collar(s,(.95,.88,.62),'oro',(0,-.02,.135)); P=Point(0,0).buffer(.052,24).difference(Point(.020,.012).buffer(.044,24)); s.pon(extruir(P,.012,.003,(1.,.92,.62,0),luzm(s,'lu',2.4)),'pec',(0,-.095,.128)); s.hombrera('id',.078,H('#20245a'),'paño',3); faldon(s,H('#1c2050'),.68,.082); s.cinto(K=(.95,.85,.55),mat='oro',h=.016,hebilla=None); boton(s,'pel',[(math.sin(a)*.10,-.035-.05*math.cos(a)**2,.03+.085*math.cos(a)) for a in np.linspace(-1.1,1.1,7)],.010); botas(s,H('#14183c'),'cuero')
def e18(s):
    s.cinto(K=(.05,.04,.045),mat='laca',r=0.116,h=0.034,hebilla='oro')
    n=40; a=np.linspace(0,TAU,n+1); u=np.linspace(0,1,5)[:,None]
    for j in range(2): r=.080+(.105-.03*j)*u; s.pon(lam(np.stack([np.sin(a)[None]*r,.165+.02*j+.030*np.sin(a*11+j)[None]*u,np.cos(a)[None]*r*.92],2),(.93,.90,.84),'paño'),'pec')
    s.hombrera('id',.084,H('#ffc24a'),'oro',2); [s.pon(tubo([(0,0,0),(sg*.006,-.05,0)],[.0045,.003],n=3,m=5,K=(1,.76,.32,0),mat='oro'),'h'+l,(sg*(.045+.02*math.cos(x)),-.028,math.sin(x)*.075)) for l,sg in(('i',1),('d',-1)) for x in np.linspace(-1.3,1.3,7)]; boton(s,'pec',[(l*.040,.05-.075*i,.122-.004*i) for i in range(4) for l in(1,-1)]); faldon(s,H('#6a0c1c'),.62,.090,False,True); faldon(s,H('#1a1216'),.40,.060); botas(s,(.05,.04,.045),'laca',ORO_,'oro'); solapa(s,H('#1a1216'),'paño')
def e19(s):
    s.peto(ORO_,'oro',1.10,(.15,-.18)); s.hombrera('id',.096,ORO_,'oro',3); m=luzm(s,'so',3.0); s.pon(torno([(.001,.010),(.030,.006),(.034,-.002)],20,(1.,.88,.45,0),m),'pec',(0,.0,.142),rot('x',math.pi/2)); [s.pon(cono(.009,.040,6,(1.,.80,.35,0),m,n=3),'pec',(math.sin(a)*.040,math.cos(a)*.040,.140),rot('z',-a)) for a in np.linspace(0,TAU,11)[:-1]]
    for l in L2: sg=1 if l=='i' else -1; [s.pon(cono(.014,.13-.015*i,8,(*ORO_,0),'oro',n=4),'h'+l,(sg*(.03+.03*i),.055-.02*i,-.01),rot('z',-sg*(.25+.40*i))) for i in range(4)]
    faldon(s,H('#f2e6c4'),.70,.092); tasetas(s,ORO_,'oro',(1.0,-1.0,1.9,-1.9),.16,.105,(1.,.92,.70)); botas(s,H('#c9a860'),'cuero'); s.cinto(K=ORO_,mat='oro',h=.022,hebilla=None); gema(s,'pel',(0,.02,.100),.026,(1.,.85,.4))
def e20(s):
    c=[(1,.15,.25),(1,.55,.10),(1,.9,.2),(.2,1,.4),(.15,.6,1),(.6,.25,1)]
    for l in L2: sg=1 if l=='i' else -1; [s.pon(cristal(.024,.16-.015*i,5,.45,i+sg*5,(*np.array(c[(i+(3 if sg<0 else 0))%6])*.8,0),'cristal'),'h'+l,(sg*(.01+.035*i),.03-.012*i,-.01),rot('z',-sg*(.1+.42*i))) for i in range(4)]
    [s.pon(cristal(.020,.13,5,.45,i+20,(*np.array(c[i%6])*.8,0),'cristal'),'pel',(math.sin(a)*.112,-.03,math.cos(a)*.095),rot('y',a)@rot('x',2.75)) for i,a in enumerate(np.linspace(0,TAU,13)[:-1])]; s.cinto(K=(.95,.95,1.),mat='acero',h=.018,hebilla=None); gema(s,'pel',(0,.02,.095),.026,(1,1,1)); gema(s,'pec',(0,.05,.126),.024,(1,1,1)); collar(s,(.95,.95,1.),'acero',g=False)
def e21(s):
    s.cinto(K=H('#2a180c'),mat='cuero',r=0.118,h=0.036,hebilla='oro')
    K=H('#22345c'); n=20; a=np.linspace(-2.3,2.3,n)[None]; u=np.linspace(0,1,5)[:,None]; r=.088+.050*u; s.pon(lam(np.stack([np.sin(a)*r,.130+.120*u+0*a,-np.cos(a)*r*-.0-(-np.cos(a+math.pi))*r*-1.0],2) if False else np.stack([np.sin(a+math.pi)*r,.130+.120*u+0*a,np.cos(a+math.pi)*r],2),K,'paño'),'pec'); boton(s,'pec',[(l*.045,.07-.075*i,.126-.004*i) for i in range(5) for l in(1,-1)],.012); s.hombrera('id',.082,ORO_,'bronce',2)
    R=[(math.sin(x)*.120,-.012+.004*math.sin(x*9),math.cos(x)*.100) for x in np.linspace(0,TAU,40)]; [s.pon(tubo(np.array(R)+[0,.02*j,0],.0115,n=40,m=7,K=(*H('#b98f5a'),0),mat='pelo'),'pel') for j in range(2)]; s.pon(aro(.030,.0075,K=(.6,.6,.65,0),mat='hierro',n=16,m=6,plano='xy',a0=.6,a1=5.4,tapas=True),'pel',(.13,-.09,.04)); faldon(s,H('#1c2c50'),.66,.085,False,True); botas(s,(.07,.06,.06),'cuero',ORO_,'bronce'); bolsas(s,(.20,.11,.05),(-.12,)); s.pon([aro(.030,.006,K=(*ORO_,0),mat='oro',n=20,m=6,plano='xy'),torno([(.001,.004),(.026,.002),(.026,-.004)],16,(.95,.95,.85,0),'porcelana').mover(R=rot('x',math.pi/2)),caja((.004,.040,.004),(0,0,.006),b=.001,K=(.8,.1,.1,0),mat='laca')],'pel',(-.035,-.055,.115))
def engra(r=.06,h=.014,z=10,K=ORO_,mat='bronce'): P=Point(0,0).buffer(r*.80,24); P=unary_union([P]+[shapely.affinity.rotate(shapely.box(-r*.11,r*.70,r*.11,r),k*360/z,origin=(0,0)) for k in range(z)]).difference(Point(0,0).buffer(r*.34,16)); return extruir(P,h,.003,(*K,0),mat)
def e22(s):
    s.cinto(K=H('#1a0e06'),mat='cuero',r=0.116,h=0.034,hebilla='oro')
    import shapely.affinity
    for l in L2: sg=1 if l=='i' else -1; [s.pon(engra(.085-.024*i,.016,12-2*i,ORO_ if i%2==0 else (.80,.45,.25),'bronce' if i%2==0 else 'cobre'),'h'+l,(sg*(.045+.022*i),.012+.030*i,.0),rot('y',sg*1.57)@rot('z',.3*i)@rot('x',0)) for i in range(3)]
    solapa(s,H('#5a3a1c'),'paño'); boton(s,'pec',[(0,.03-.07*i,.128) for i in range(4)]); cadena(s,'pel',(-.10,.02,.085),(.10,.02,.085),12,.075,ORO_,'oro',.0095)
    for x in(-.075,.055): s.pon([aro(.027,.005,K=(*ORO_,0),mat='oro',n=20,m=6,plano='xy'),torno([(.001,.004),(.024,.002),(.024,-.004)],16,(.97,.95,.88,0),'porcelana').mover(R=rot('x',math.pi/2)),caja((.0035,.020,.003),(0,.008,.006),b=.001,K=(.05,.04,.04,0),mat='laca'),caja((.014,.0035,.003),(.006,0,.006),b=.001,K=(.05,.04,.04,0),mat='laca')],'pel',(x,-.075,.112))
    s.pon(aro(.044,.006,K=(*ORO_,0),mat='oro',n=22,m=6,plano='xy'),'cab',(-.066,.012,.170),rot('y',-.36)); faldon(s,H('#3a2412'),.64,.085); botas(s,H('#2a180c'),'cuero',ORO_,'bronce')
def e23(s):
    s.cinto(K=H('#c4566a'),mat='paño',r=0.116,h=0.040,hebilla=None)
    K=H('#cdd3e6'); s.cinta('pec',(.07,.16,.05),[(.03,-.10,.07),(.02,-.18,.0),(.01,-.18,-.01)],.040,(.95,.80,.25),onda=.02); s.cinta('pec',(-.07,.16,.05),[(-.03,-.10,.07),(-.02,-.14,.0)],.040,(.95,.80,.25),onda=.02,fase=1.)
    for i,c in enumerate(((.85,.15,.2),(.2,.5,.9),(.95,.75,.2))): x=(i-1)*.085; s.pon([torno([(.001,.030),(.020,.030),(.020,.024),(.013,.020),(.013,-.020),(.020,-.024),(.020,-.030),(.001,-.030)],12,(*H('#b98a4a'),0),'madera'),torno([(.0175,.019),(.0185,.0),(.0175,-.019)],12,(*c,0),'pelo')],'pel',(x,-.055,.108-.02*abs(i-1)),rot('z',.15*(i-1)))
    s.pon([aro(.017,.004,K=(.8,.8,.88,0),mat='acero',n=14,m=6,plano='xy').mover(p=(-.017,.07,0)),aro(.017,.004,K=(.8,.8,.88,0),mat='acero',n=14,m=6,plano='xy').mover(p=(.017,.07,0)),caja((.013,.13,.004),(-.010,-.01,0),b=.0015,K=(.85,.85,.92,0),mat='acero').mover(R=rot('z',.16)),caja((.013,.13,.004),(.010,-.01,.003),b=.0015,K=(.85,.85,.92,0),mat='acero').mover(R=rot('z',-.16))],'pel',(.145,-.09,.02),rot('y',1.2)); boton(s,'pec',[(0,.06-.075*i,.126) for i in range(5)],.013,(.30,.33,.48),'laca'); s.hombrera('id',.072,H('#c4566a'),'paño',2); g=np.random.default_rng(3); [s.pon([tubo([(0,0,0),(0,.045,0)],.0016,n=2,m=4,K=(.9,.9,.95,0),mat='acero'),esfera((0,.047,0),.0055,5,7,(*np.array([(1,.2,.3),(.2,.6,1),(1,.85,.2)][i%3]),0),'laca')],'hi',(.02+.05*g.random(),.045,g.uniform(-.04,.04)),rot('z',-g.uniform(0,.9))@rot('x',g.uniform(-.6,.6))) for i in range(7)]; faldon(s,H('#6c7396'),.66,.082); botas(s,H('#3a3e58'),'cuero',(.8,.8,.88),'acero')
def e24(s):
    s.cinto(K=(.05,.045,.04),mat='laca',r=0.116,h=0.034,hebilla='oro')
    solapa(s,H('#0a4a30'),'laca'); boton(s,'pec',[(0,.02-.07*i,.128) for i in range(4)],.012); cadena(s,'pec',(-.085,-.13,.085),(.02,-.10,.120),9,.045,ORO_,'oro',.009); [s.pon(caja((.044,.044,.044),b=.007,K=(.95,.93,.88,0),mat='porcelana'),'pel',(x,-.06,.095),rot('z',x*5)@rot('x',.4)) for x in(.10,-.085)]; [s.pon(esfera(r=.0055,n=5,m=6,K=(.05,.04,.05,0),mat='laca'),'pel',(x+dx,-.06+dy,.119),None) for x in(.10,-.085) for dx,dy in((-.011,.011),(.011,-.011),(0,0))]
    s.pon(caja((.060,.085,.003),b=.0012,K=(.97,.95,.90,0),mat='porcelana'),'cab',(.115,.215,.075),rot('y',.9)@rot('z',-.25)); s.hombrera('id',.076,ORO_,'oro',2); faldon(s,H('#0c5a3a'),.60,.092,False,True); botas(s,(.05,.045,.04),'laca',ORO_,'oro'); [s.pon(torno([(.001,.003),(.017,.003),(.017,-.003),(.001,-.003)],14,(*ORO_,0),'oro'),'pel',(math.sin(a)*.112,-.045,math.cos(a)*.095),rot('y',a)@rot('x',math.pi/2)) for a in np.linspace(-1.4,1.4,8)]
def e25(s):
    h=(.90,.86,.74); [s.pon([torno([(.001,.017),(.020,.012),(.024,0),(.020,-.012),(.001,-.017)],10,(*h,0),'hueso'),cono(.008,.034,6,(*h,0),'hueso',n=3).mover(R=rot('x',-1.2),p=(0,0,-.018))],'pel',(math.sin(a)*.115,.01,math.cos(a)*.095),rot('y',a+math.pi)) for a in np.linspace(0,TAU,15)[:-1]]
    for l in L2: sg=1 if l=='i' else -1; [s.pon(tubo([(0,0,0),(sg*.05,.055,-.01),(sg*.10,.05,.0),(sg*.13,.0,.01)],[.012,.013,.010,.002],n=9,m=7,K=(*h,0),mat='hueso'),'h'+l,(sg*.0,.02,-.05+.045*i),rot('y',(i-1)*.35*sg)) for i in range(3)]; s.pon([torno([(.001,.055),(.013,.050),(.015,.0),(.001,-.002)],10,(.95,.92,.80,0),'cera'),cono(.007,.030,7,(1.,.75,.25,0),luzm(s,'ve',4),n=3).mover(p=(0,.055,0))],'h'+l,(sg*.045,.075,.0))
    faldon(s,H('#1c4a30'),.58,.080); botas(s,(.12,.09,.07),'cuero',h,'hueso'); collar(s,h,'hueso',(0,.02,.135)); cadena(s,'pec',(-.12,-.02,.09),(.12,-.02,.09),11,.10,(.6,.55,.42),'viejo',.0115)
def e26(s):
    cadena(s,'pec',(-.13,.09,.07),(.13,.09,.07),13,.14,(.50,.58,.62),'hierro',.012); [s.pon(torno([(.001,.030),(.010,.026),(.014,.0),(.023,-.020),(.019,-.022),(.001,-.012)],12,(*H('#c98a3a'),0),'bronce'),'pel',(x,-.07-.02*abs(i%2),.105-.03*abs(x)*4)) for i,x in enumerate((-.11,-.04,.04,.11))]
    s.pon([caja((.090,.120,.030),b=.005,K=(.10,.05,.04,0),mat='cuero'),caja((.082,.110,.034),(.006,0,0),b=.003,K=(.90,.85,.70,0),mat='hoja'),caja((.016,.126,.036),(.010,0,0),b=.003,K=(*ORO_,0),mat='oro')],'pel',(-.155,-.09,.0),rot('y',1.3)@rot('z',.12)); s.hombrera('id',.088,H('#1c3038'),'hierro',3); gema(s,'pec',(0,.135,.105),.026,(.5,.95,1.),mat='hierro',K=(.5,.6,.65),e=4); faldon(s,H('#122028'),.70,.090); m=luzm(s,'al',4)
    for l in(1,-1): s.pon([aro(.030,.0045,K=(.45,.5,.55,0),mat='hierro',n=14,m=5).mover(p=(0,.035,0)),aro(.030,.0045,K=(.45,.5,.55,0),mat='hierro',n=14,m=5).mover(p=(0,-.035,0)),esfera(r=.022,n=8,m=10,K=(.5,.95,1.,0),mat=m)]+[tubo([(math.cos(a)*.030,-.035,math.sin(a)*.030),(math.cos(a)*.030,.035,math.sin(a)*.030)],.0035,n=2,m=5,K=(.45,.5,.55,0),mat='hierro') for a in(0,1.57,3.14,4.71)],'pec',(l*.215,.245,-.06)); s.pon(tubo([(l*.17,.10,-.05),(l*.20,.30,-.06),(l*.215,.285,-.06)],.006,n=8,m=6,K=(.45,.5,.55,0),mat='hierro'),'pec')
def rosa_(r=.045,K=(.75,.02,.06)):
    o=[]
    for j,(n,ra,al) in enumerate(((3,.35,.70),(4,.65,.42),(5,1.,.12))):
        for i in range(n): a=i*TAU/n+j*.6; o.append(esfera(r=1,n=6,m=9,K=(*(np.array(K)*(1.15-.2*j)),0),mat='paño',e=(r*.52,r*.16,r*.60)).mover(R=rot('y',a)@rot('x',-(.35+al)),p=(math.sin(a)*r*ra*.55,r*al*.6,math.cos(a)*r*ra*.55)))
    return o
def e27(s):
    s.cinto(K=(.09,.012,.02),mat='laca',r=0.110,h=0.040,hebilla='oro')
    s.pon(rosa_(.050),'pec',(.075,.105,.095),rot('x',1.1)@rot('z',-.4)); s.pon(rosa_(.055),'cab',(-.135,.095,.060),rot('z',.8)@rot('x',.6)); n=36; a=np.linspace(0,TAU,n+1); u=np.linspace(0,1,5)[:,None]; r=.078+.085*u; s.pon(lam(np.stack([np.sin(a)[None]*r,.150+.075*u*(.4+.6*(1-np.cos(a))/2)[None]+.012*np.sin(a*14)[None]*u,np.cos(a)[None]*r*.92],2),(.10,.012,.022),'paño'),'pec'); [s.pon(tubo([(math.sin(x)*.105,.10,.004+math.cos(x)*.088),(math.sin(x)*.122,-.06,.006+math.cos(x)*.098),(math.sin(x)*.090,-.30,.004+math.cos(x)*.076)],.0055,n=9,m=5,K=(*ORO_,0),mat='oro'),'pec') for x in np.linspace(-1.2,1.2,7)]
    for l in L2: A,B=s.j['e'+l],s.j['m'+l]; s.pon(tubo([mix(A,B,-.35),A,mix(A,B,.5),mix(A,B,.98)],[.050,.047,.043,.034],n=10,m=12,K=(.08,.010,.018,0),mat='laca',tapas=False)); s.pon(aro(.052,.007,K=(*ORO_,0),mat='oro',n=18,m=6).mover(R=hacia(B-A),p=mix(A,B,-.35)))
    faldon(s,(.10,.012,.022),.68,.085); gema(s,'pel',(0,.02,.098),.026,(1.,.05,.10)); botas(s,(.09,.012,.02),'laca',ORO_,'oro',.30)
def e28(s):
    K=H('#76828e'); s.hombrera('id',.120,K,'viejo',3,(1.15,.85,1.10)); [s.pon(esfera(r=.0105,n=6,m=8,K=(*ORO_,0),mat='bronce'),'h'+l,(sg*(.02+math.cos(a)*.105),-.012-.035*math.cos(a),math.sin(a)*.118)) for l,sg in(('i',1),('d',-1)) for a in np.linspace(-1.4,1.4,6)]; m=luzm(s,'fr',3.4); s.pon(torno([(.001,.004),(.052,.002),(.052,-.010)],20,(1.,.36,.06,0),m),'pec',(0,-.02,.128),rot('x',math.pi/2)); s.pon(aro(.058,.012,K=(*K,0),mat='viejo',n=26,m=8,plano='xy'),'pec',(0,-.02,.130)); [s.pon(caja((.008,.108,.010),b=.002,K=(*K*.6,0),mat='hierro'),'pec',(x,-.02,.138)) for x in(-.028,0,.028)]
    tasetas(s,K,'viejo',(1.0,-1.0,1.9,-1.9),.18,.13,(1.,.55,.22)); botas(s,(.12,.11,.11),'hierro',(1.,.55,.22),'bronce',.30); bolsas(s,(.16,.08,.04),(.13,)); s.pon([tubo([(-.012,-.13,0),(-.004,0,0),(-.020,.12,0)],.0065,n=8,m=6,K=(.4,.4,.45,0),mat='hierro'),tubo([(.012,-.13,0),(.004,0,0),(.020,.12,0)],.0065,n=8,m=6,K=(.4,.4,.45,0),mat='hierro')],'pel',(-.155,-.07,.02),rot('y',1.3))
def e29(s):
    s.cinto(K=H('#3a1c08'),mat='cuero',r=0.114,h=0.036,hebilla='oro')
    import shapely.affinity
    for l in(1,-1): s.pon([torno([(.040,-.012),(.046,.0),(.042,.022),(.030,.026),(.028,.018)],18,(*H('#c98a3a'),0),'bronce'),torno([(.001,.018),(.030,.016)],16,(.25,1.,.85,0),luzm(s,'le',1.8))],'cab',(l*.060,.110,.142),rot('x',math.pi/2-.55)@rot('z',0)); 
    s.pon(aro(.168,.0135,K=(.16,.08,.04,0),mat='cuero',n=36,m=7),'cab',(0,.082,0),rot('x',-.16)); s.pon([caja((.200,.240,.105),b=.022,K=(.45,.30,.16,0),mat='cobre'),engra(.060,.016,10,ORO_,'bronce').mover(p=(-.035,.04,-.062)),engra(.040,.016,8,(.75,.78,.82),'acero').mover(p=(.050,-.035,-.062))],'pec',(0,-.02,-.165)); 
    for l in(1,-1): s.pon([tubo([(l*.070,.10,0),(l*.085,.26,-.02),(l*.10,.33,-.02)],.021,n=9,m=10,K=(.55,.56,.60,0),mat='acero'),aro(.024,.007,K=(*ORO_,0),mat='bronce',n=16,m=6).mover(p=(l*.10,.33,-.02))],'pec',(0,-.02,-.165)); s.pon(tubo([(l*.060,.10,-.06),(l*.13,.13,.0),(l*.10,.06,.085),(l*.095,-.18,.075)],.012,n=12,m=7,K=(.16,.08,.04,0),mat='cuero'),'pec')
    s.pon(engra(.080,.018,11,(.75,.78,.82),'acero'),'hd',(-.050,.015,0),rot('y',1.57)); bolsas(s,(.22,.12,.05),(.11,-.10)); [s.pon(tubo([(0,-.05,0),(0,.05,0)],.0065,n=2,m=6,K=(*c,0),mat='acero'),'pel',(x,-.045,.106)) for x,c in((.035,(.8,.2,.15)),(.0,(.75,.78,.82)),(-.035,(.2,.6,.8)))]; botas(s,(.18,.09,.04),'cuero',(.75,.78,.82),'acero',.36)
def e30(s):
    s.hombrera('id',.098,ORO_,'oro',3); n=26; a=np.linspace(-2.5,2.5,n)[None]; u=np.linspace(0,1,5)[:,None]; r=.086+.075*u; s.pon(lam(np.stack([np.sin(a+math.pi)*r,.130+.165*u+0*a,np.cos(a+math.pi)*r],2),H('#5a3a14'),'paño'),'pec'); s.pon(tubo(np.stack([np.sin(a[0]+math.pi)*.161,.296+0*a[0],np.cos(a[0]+math.pi)*.161],1),.0085,n=26,m=6,K=(*ORO_,0),mat='oro'),'pec'); collar(s,ORO_,'oro',(0,-.03,.150))
    for i,x in enumerate((.12,-.12)): s.pon([torno([(.001,.085),(.022,.080),(.022,.066),(.018,.062),(.018,-.062),(.022,-.066),(.022,-.080),(.001,-.085)],12,(.95,.88,.70,0),'hoja'),aro(.021,.005,K=(.75,.10,.12,0),mat='laca',n=14,m=5)],'pel',(x,-.08,.055),rot('z',.4*(1 if i==0 else -1))@rot('x',.2)); 
    faldon(s,H('#2e1c10'),.72,.095); [s.pon([aro(.013,.0035,K=(*ORO_,0),mat='oro',n=12,m=5,plano='xy').mover(p=(0,.02,0)),caja((.005,.050,.005),(0,-.018,0),b=.0015,K=(*ORO_,0),mat='oro'),caja((.014,.005,.005),(.007,-.038,0),b=.0015,K=(*ORO_,0),mat='oro')],'pel',(-.045+.02*i,-.060,.118),rot('z',.3*(i-1))) for i in range(3)]; s.cinto(K=ORO_,mat='oro',h=.018,hebilla=None); botas(s,H('#2a180c'),'cuero')
def e31(s):
    s.cinto(K=(.07,.055,.06),mat='cuero',r=0.112,h=0.038,hebilla='hierro')
    K=(.075,.065,.080); r=(.85,.05,.08); 
    for l in L2: sg=1 if l=='i' else -1; n=3 if l=='i' else 2; s.pon(torno([(.10*math.sin(a),.10*math.cos(a)) for a in np.linspace(.02,1.5,9)],20,(*K,0),'hierro'),'h'+l,(sg*.026,-.004,0),rot('z',-sg*.45),(1.2,.9,1.1)); s.pon(aro(.102,.0085,K=(*r,0),mat='laca',n=24,m=6),'h'+l,(sg*.026,-.004,0),rot('z',-sg*.45),(1.2,1,1.1)); [s.pon(cono(.022,.15-.025*i,9,(.12,.10,.11,0),'hierro',.05*sg*0,6),'h'+l,(sg*(.025+.038*i),.070-.026*i,-.01),rot('z',-sg*(.30+.45*i))) for i in range(n)]
    s.peto((.085,.075,.090),'hierro',1.06,(.13,-.16)); m=luzm(s,'rg',4.2); [s.pon(tubo(P,.0055,n=6,m=5,K=(1.,.06,.12,0),mat=m),'pec') for P in([(.0,.10,.134),(.012,.03,.140),(-.010,-.04,.138),(.004,-.12,.118)],[(.012,.03,.140),(.055,.05,.118)],[(-.010,-.04,.138),(-.060,-.02,.114)])]
    s.pon([caja((.085,.110,.032),b=.005,K=(.09,.07,.07,0),mat='cuero'),caja((.078,.100,.036),(.005,0,0),b=.002,K=(.80,.74,.62,0),mat='hoja'),caja((.030,.030,.040),(.0,0,0),b=.004,K=(*r,0),mat='laca')],'pel',(.160,-.085,.0),rot('y',-1.3)); cadena(s,'pel',(-.15,.01,.06),(.12,.01,.09),13,.085,(.42,.40,.44),'hierro',.0145); tasetas(s,K,'hierro',(-1.1,1.7,-2.0),.17,.105,r); botas(s,(.07,.055,.06),'cuero',(.40,.38,.42),'hierro'); faldon(s,(.30,.012,.03),.62,.080); s.cinta('pec',(-.02,.15,-.09),[(-.10,.02,-.20),(-.22,.08,-.20),(-.26,-.10,-.14),(-.28,.06,-.10)],.15,(.62,.02,.05),onda=.09)
def e32(s):
    g=np.random.default_rng(32); m='laca'
    for q,c,R in(('cab',(0,.02,0),.20),('pec',(0,0,0),.17),('pel',(0,-.05,0),.17)):
        for j in range(2): a=np.linspace(0,TAU*2.4,60)+j*2; P=np.stack([np.cos(a)*(R+.02*np.sin(a*3.3+j)),c[1]+.10*np.sin(a*1.7+j*2)+.02*np.sin(a*7),np.sin(a)*(R+.02*np.cos(a*2.7))],1); s.pon(tubo(P,.0030,n=60,m=4,K=(.03,.025,.03,0),mat=m),q)
    s.pon([tubo([(-.20,-.13,0),(.13,.085,0)],.015,n=3,m=6,K=(.95,.70,.15,0),mat='laca'),cono(.015,.045,6,(.85,.70,.50,0),'madera',n=3).mover(R=rot('z',-.995),p=(.13,.085,0)),torno([(.015,-.02),(.016,.0),(.001,.004)],8,(.95,.45,.50,0),'mate').mover(R=rot('z',2.14),p=(-.205,-.133,0))],'pec',(.02,.0,.075),rot('y',-.45)); s.cinta('pec',(.0,.16,-.06),[(.10,.0,-.16),(.20,.05,-.14),(.22,-.10,-.06),(.18,.02,.02)],.050,(.85,.05,.08),onda=.07)
def e33(s):
    s.cubre=True; oro=(1.,.80,.42); m=luzm(s,'es',6.5); ml=luzm(s,'li',2.6); w=np.array([.80,.92,1.]); K=H('#0b1440'); s.pose(**s.kp) if False else None
    s.capa(1.22,.17,.58,K,'paño',jir=.10,sop=.46,onda=.06); s.tunica(1.03,.52,.112,.27,K*.9,'paño',pl=9,am=.12,jir=.06); s.hombrera('id',.092,oro,'oro',3); s.peto(K*1.2,'laca',1.04,(.15,-.20)); collar(s,oro,'oro',(0,.05,.132)); faldon(s,H('#101c58'),.60,.080); s.cinto(K=oro,mat='oro',h=.020,hebilla=None)
    for i,x in enumerate((-.050,0,.050)): s.pon(esfera(r=.0185,n=8,m=12,K=(*w,0),mat=m),'pel',(x,.026-.006*(i-1),.112-.012*abs(i-1)))
    for l in L2:
        sg=1 if l=='i' else -1; [s.pon(cono(.013,.14-.02*i,8,(*oro,0),'oro',n=4),'h'+l,(sg*(.03+.033*i),.055-.02*i,-.012),rot('z',-sg*(.25+.42*i))) for i in range(3)]
        A,B,C_=s.j['h'+l],s.j['e'+l],s.j['m'+l]; pts=[A+[0,.0,.062],mix(A,B,.55)+[0,.0,.052],B+[0,0,.052],mix(B,C_,.6)+[0,0,.046]]; [s.pon(esfera(r=.0125 if i%2 else .0165,n=7,m=9,K=(*w,0),mat=m).mover(p=p)) for i,p in enumerate(pts)]; s.pon(tubo(pts,.0030,n=16,m=4,K=(*s.col2,0),mat=ml))
        A,B,C_=s.j['a'+l],s.j['k'+l],s.j['p'+l]; pts=[mix(A,B,.45)+[0,0,.078],B+[0,0,.064],mix(B,C_,.42)+[0,0,.056]]; [s.pon(esfera(r=.0135,n=7,m=9,K=(*w,0),mat=m).mover(p=p)) for p in pts]; s.pon(tubo(pts,.0030,n=10,m=4,K=(*s.col2,0),mat=ml))
        s.brazal(l,K=oro,mat='oro',a=.45,b=.92)
    botas(s,H('#0e1a4a'),'cuero',oro,'oro'); t=s.t
    s.pon(aro(.300,.0065,K=(*oro,0),mat='oro',n=64,m=6),'cab',(0,.03,-.07),rot('x',1.25)@rot('z',.18)); s.pon(aro(.345,.0040,K=(*s.col2,0),mat=ml,n=64,m=5),'cab',(0,.03,-.07),rot('x',1.05)@rot('z',-.25))
    for i in range(7): a=(i-3)*.48; r=.300 if i%2==0 else .345; s.pon(estrella5(.030 if i==3 else .020),'cab',(math.sin(a)*r,.03+math.cos(a)*r*.96,-.07-.02*math.cos(a)),rot('z',-a)); s.ms[-1].mat=m
    g=np.random.default_rng(33); Kp=np.array([.55,.75,1.])
    for i in range(15): a=g.uniform(-2.1,2.1); e=g.uniform(.25,1.35); d=nor([math.sin(a)*math.cos(e),math.sin(e)*1.05,-math.cos(a)*math.cos(e)*.9-.1]); L_=g.uniform(.12,.24); s.pon(tubo([d*.140,d*(.140+L_*.5)+[0,.05,-.03],d*(.145+L_)+[0,.13,-.06]],[.046,.030,.002],n=8,m=7,K=(*(Kp*g.uniform(.5,1.)),0),mat=s.mat('zho','luz',emi=1.0)),'cab')
    espada(s,'pel',(.135,.0,-.02),rot('z',.55)@rot('x',.35),.40,(.65,.82,1.)); s.brasas(60,mix(s.col2,(1,1,1),.4),2.1,.9,(.003,.007),.3,fuerza=2.4)
def estrella5(r=.03): P=Polygon([(math.sin(k*math.pi/4)*(r if k%2==0 else r*.30),math.cos(k*math.pi/4)*(r if k%2==0 else r*.30)) for k in range(8)]); return extruir(P,.008,.002,(.85,.94,1.,0),'luz')
