"""Escenas 9 a 14: la hoja se parte y el mundo gana volumen."""
from escenas import *
from ficha import armar
import ficha as FI, logo3d as L3, letras as LT, cv2
def noche(w,luna=1.,niebla=.020,ld=(-.45,.62,.55),cen=(0,1,0),ext=9.,col=(.55,.72,1.25),hz=.0,fondo=((.010,.016,.040),(.0035,.0045,.012))):
    w.luz_dir(ld,np.array(col)*2.0*luna,centro=cen,ext=ext,prof=ext*2.6,tam=.010,sesgo=.0022*ext/9); w.contra((.7,.35,-.75),np.array([.50,.40,.95])*luna,(-.8,.2,-.6),np.array([.95,.45,.18])*.55*luna); w.cielo(np.array([.020,.028,.060])*luna,np.array([.024,.026,.044])*luna,np.array([.012,.011,.016])*luna); w.E.ambs=.9; w.cajas=[((-.4,.7,.5),9,np.array([.55,.75,1.3])*luna),((.8,.15,-.4),14,np.array([1.2,.62,.28])*.6*luna)]; w.fondo[:]=0; w.fondo[3:6]=np.array(fondo[0])*luna; w.fondo[6:9]=np.array(fondo[1])*luna; w.niebla_=(niebla,hz,60.); w.E.nc[:]=(np.array([.016,.022,.050])*luna).tolist(); w.E.nd=.015; w.E.nh=.16; w.E.ny0=0.; w.puntos=[]
EST=np.random.default_rng(77).random((700,5))
def cielo_fx(w,t,c,grieta=1.,luna=(-26,24,-60),k=1.,ly=30.,gx=(-34,46),abre=1.):
    """estrellas, luna y la rasgadura encendida en el cielo"""
    a=EST[:,0]*TAU; e=.05+EST[:,1]**1.2*1.3; D=np.stack([np.cos(a)*np.cos(e),np.sin(e),np.sin(a)*np.cos(e)],1); P=c.p+D*90; tw=.6+.4*np.sin(t*(1+3*EST[:,3])+EST[:,4]*40); g=np.random.default_rng(31); x=np.linspace(gx[0],gx[1],64); y=ly+7*np.sin(x*.06+.5)+np.cumsum(g.normal(0,.85,64))*.9+np.where(np.arange(64)%2,1,-1)*g.uniform(.0,.75,64); G=np.stack([x,y,-70+0*x],1); wd=abre*(1.7*np.sin(np.pi*np.linspace(0,1,64))**1.2*g.uniform(.5,1.3,64)+.03)
    def fx(w_,R,cc,Z):
        w_.chispa(R,cc,Z,P,(.55+1.5*EST[:,2]**4),np.stack([.75+.25*EST[:,3],.8+0*a,1.05-.2*EST[:,3]],1)*(k*tw*(.35+2.2*EST[:,2]**5))[:,None],px=True)
        L_=np.asarray(luna,float)+c.p*[1,0,1]; w_.chispa(R,cc,Z,[L_],22.,np.array([.40,.55,1.])*.14*k); w_.chispa(R,cc,Z,[L_],4.6,np.array([1.,.97,.88])*2.4*k,duro=.97); w_.chispa(R,cc,Z,[L_+[1.5,.8,.1],L_+[-1.3,-1.1,.1],L_+[.3,1.9,.1]],np.array([1.5,1.2,.8]),np.array([-.40,-.36,-.26])*k,duro=.6)
        if grieta>0:
            q=G+c.p*[1,0,1]; w_.cinta(R,cc,Z,q,wd*3.2,np.array([1.,.52,.22])*.30*grieta); w_.cinta(R,cc,Z,q,wd*1.0,np.array([1.,.72,.42])*3.2*grieta); w_.cinta(R,cc,Z,q,wd*.45,np.array([1.,.92,.8])*7*grieta); w_.chispa(R,cc,Z,q[8:-8:4],9.,np.array([1.,.50,.22])*.07*grieta)
    return fx
def polvo2(w,t,cen,ex,n=200,col=(.6,.75,1.2),A=1.,r=(.004,.012),cae=.05,sem=3):
    g=np.random.default_rng(sem); p=g.random((n,5)); P=np.stack([cen[0]+(((p[:,0]+.02*t*(p[:,3]-.5))%1)-.5)*ex[0],cen[1]+(((p[:,1]-cae*t*(.5+p[:,4]))%1)-.5)*ex[1],cen[2]+(((p[:,2]+.015*t*p[:,4])%1)-.5)*ex[2]],1); k=.45+.55*np.sin(t*(1+p[:,3]*2)+p[:,4]*40)**2; return lambda w_,R,c,Z:w_.chispa(R,c,Z,P,r[0]+(r[1]-r[0])*p[:,3]**2,np.asarray(col)[None]*(k*A)[:,None])
def golpe(p,u,col=(.7,.8,1.1),R=3.,n=70,sem=2):
    """anillo de polvo y piedritas de un impacto; u segundos"""
    g=np.random.default_rng(sem); q=g.random((n,5)); a=q[:,0]*TAU; p=np.asarray(p,float); r=.15+R*(1-np.exp(-u*2.6))*(.55+.45*q[:,1]); return a,r,p,q
# ---------------------------------------------------------------- 9 la noche en que se partio
def e9(w,t):
    E_T[0]=t; usa(w,'mapa'); par(w,'p_mapa',a=1.,c=.2,d=2.2); tb=76.16; sopl=ss(tb-.05,tb+.25,t); pre=ss(75.10,76.1,t); A=.62*(1-.93*sopl)*(1-.55*ss(74.7,75.1,t)); ms,fx=luz_vela(w,t,max(A,.03),e1=1-sopl,e2=1-sopl,luna=1.5); vac=t>76.40; ms+=[] if vac else [mesa(w)]+atrezo(w); X0,Z0=.46,.10; pu=[]; k1=ss(71.2,73.9,t)*(1-ss(74.70,74.82,t)); f0=math.exp(-(t-74.62)*7) if t>=74.62 else 0
    u=max(0,t-tb); sep=.9*u**1.5; ab=.10*pre+.9*sal(tb,tb+1.6,t,1.7)*(t>tb); ap=lambda x:.085*ab*(.35+.65*np.exp(-((x-.46)/(.35+3*ss(tb,tb+.5,t)))**2))*(.6+.4*np.abs(np.sin(x*13+1)))+.0
    if ab>0: ms+=hoja_r('p_mapa',t,ap,1.3+1.6*sopl,sep=sep,giro=(.55*sal(tb,tb+1.7,t,2.),0)); lm,lf,_,_=luz_grieta(w,lambda x:ap(x)+sep*.9,mix(np.array([1.,.55,.26]),np.array([.42,.50,1.]),sopl),f=ab*(1-.75*sopl)); w.mats.A[w.mats.n['luzR'],3]=2.6*(1-sopl)+.20*sopl; ms+=[] if vac else lm; fx+=[] if vac else [lf]; pu+=[((x,.22,float(zr(x))),1.5,np.array([.75,.62,1.1])*(.30*pre*(1-sopl)+.30*sopl)) for x in(-.7,-.1,.46,1.0,1.4)]
    else: ms.append(hoja('p_mapa',t))
    D=.62-.17*ss(73.6,74.6,t)+.10*ss(74.65,74.9,t); av=1-ss(tb+.1,tb+.7,t); c1,c2=hexa('#8a4dff'),hexa('#35c8ff')
    m1,p1=monigote((X0-D,Z0+.16-sep*.0),.46*max(av,.02),'lucha',0.,t,0.,mira=1,col=c1); m2,p2=monigote((X0+D,Z0+.16),.46*max(av,.02),'lucha',2.,t,0.,mira=-1,col=c2)
    if av>.05: ms+=m1+m2
    q1=p1['mano']+[.03,.10,-.02]; q2=p2['mano']+[-.03,.10,-.02]; m0=np.array([X0,.17,Z0-.06]); s=Fig(w,DATOS[3],t); g=np.random.default_rng(int(t*24)); g0=np.random.default_rng(3)
    if k1>.01:
        a=np.linspace(0,TAU*1.35,70); u_=np.linspace(0,1,70)
        def h(w_,R,c,Z):
            for j in range(3): b=a+j*TAU/3-t*5.2; r=.20*(1-u_)+.012; P=q1+np.stack([np.cos(b)*r*.55,np.sin(b)*r,np.sin(b)*r*.4],1); w_.cinta(R,c,Z,P,.007*(1-.6*u_)+.001,(mix(c1,(1,1,1),.30)*2.6*k1)[None]*(.15+.85*u_)[:,None])
            w_.chispa(R,c,Z,[q1],.26,c1*1.0*k1); w_.chispa(R,c,Z,[q2],.24,c2*1.0*k1); w_.chispa(R,c,Z,[q2],.06,np.ones(3)*2.5*k1); u2=np.linspace(0,1,26)
            for j in range(3): P=q1+(m0-q1)*u2[:,None]+np.stack([0*u2,.05*np.sin(u2*np.pi)*math.sin(j*2+t*3)+.012*np.sin(u2*22-t*16+j*2),.05*np.sin(u2*np.pi)*math.cos(j*2+t*3)],1); w_.cinta(R,c,Z,P,.010,(c1*2.2*k1)[None])
            B=k1*(.7+.3*math.sin(t*31))*(.4+1.3*ss(73,74.6,t)); w_.chispa(R,c,Z,[m0],.34,(c1+c2)*.9*B); w_.chispa(R,c,Z,[m0],.09,np.ones(3)*6*B)
        fx.append(h); [s.rayo(q2,m0+[0,.02*(j-1),0],j,.12,5,.0042,5*k1,c2,24,2) for j in range(3)]; s.rayo(q2,q2+[.18,.35,-.1],9,.18,5,.003,4*k1,c2,24,2); fx+=s.fx
        for i in range(14): b=i*2.4+t*.8; r=.10+.24*g0.random(); ms.append(roca(.010+.016*g0.random(),i,1,.3,K=(.40,.33,.27),mat='piedra').mover(R=rot('y',t*2+i)@rot('x',t+i),p=q1+np.array([math.cos(b)*r,-.05+.22*g0.random()*k1+.02*math.sin(t*2+i),math.sin(b)*r*.7])))
        pu+=[(q1+[0,.05,0],.9,c1*.62*k1),(q2+[0,.05,0],.9,c2*.50*k1),(m0+[0,.10,0],1.2,(c1+c2)*.45*k1*(.75+.25*math.sin(t*31)))]
    if f0>.01: fx.append(lambda w_,R,c,Z:(w_.chispa(R,c,Z,[m0],.9,np.array([.8,.8,1.2])*1.5*f0),w_.chispa(R,c,Z,[m0],.2,np.ones(3)*10*f0))); pu.append((m0+[0,.2,0],1.8,np.array([.8,.8,1.2])*1.6*f0))
    if t>tb: # estallido
        q=g0.random((160,5)); v=t-tb; P=np.stack([X0+(q[:,0]-.5)*2.6,.05+(1.2+2.6*q[:,1])*v-1.0*v*v,Z0+(q[:,2]-.5)*(.3+3.2*v)],1); fx.append(lambda w_,R,c,Z:w_.chispa(R,c,Z,P,.004+.006*q[:,3],np.array([.9,.8,1.3])[None]*(6*q[:,4]*math.exp(-v*.9))[:,None]))
        for i in range(44): b=q[i]; v_=v*(.7+.6*b[3]); ms.append(caja((.030+.05*b[1],.0015,.022+.04*b[2]),(0,0,0),.0004,(.62,.46,.26,0),'mate').mover(R=rot('y',i+v*4*b[0])@rot('x',i*2+v*7*b[1])@rot('z',v*5*b[4]),p=(X0+(b[0]-.5)*2.4*(1+v*.5),.04+(1.0+2.2*b[1])*v_-1.1*v_*v_,Z0+(b[2]-.5)*(.4+3.0*v_))))
    if vac:
        hh=ss(76.40,76.75,t); w.fondo[3:6]=np.array([.020,.030,.085])*hh; w.fondo[6:9]=np.array([.006,.008,.026])*hh; q_=np.random.default_rng(8).random((420,4)); Pn=np.stack([X0+(q_[:,0]-.5)*7,-.4-4.5*q_[:,1],(q_[:,2]-.5)*7],1); fx.insert(0,lambda w_,R,c,Z:(w_.chispa(R,c,Z,Pn,.007+.020*q_[:,3]**4,np.array([.75,.85,1.4])[None]*(2.2*hh*(.3+q_[:,3]))[:,None]),w_.chispa(R,c,Z,[(X0,-2.6,-.03)],2.6,np.array([.60,.68,1.4])*(.22+2.6*ent(76.6,78.1,t,2.2))*hh),w_.chispa(R,c,Z,[(X0,-2.6,-.03)],.7,np.array([1.,.95,1.2])*(.5+9*ent(76.6,78.1,t,2.4))*hh)))
    w.puntos=w.puntos[:3]+pu[:17]; sh=tiembla(t,74.62,.020,5.)+tiembla(t,tb,.045,2.2)+.004*pre*(1-sopl)*np.array([ru(t,22,1),ru(t,25,2),ru(t,21,3)])
    c,d=camino(t,[(70.6,(-.35,.52,1.62),(.30,.13,.02),38),(72.6,(.02,.40,1.42),(.42,.15,.02),38),(74.5,(.40,.36,1.24),(.46,.15,.02),36),(75.2,(.44,.40,1.26),(.46,.10,.0),37),(76.2,(.46,.50,1.14),(.46,.03,.0),38),(77.2,(.46,.72,.72),(.46,-.10,-.02),44),(78.2,(.46,.24,.22),(.46,-.4,-.03),58)]); c=Cam(c.p+sh,c.p+sh+c.f*d,math.degrees(2*math.atan(c.ty))); w.lente=(d,3.2,14); w.pos['expo']=1.05+9*ent(77.25,78.15,t,2.0); return ms,c,junta(fx,polvo(w,t,max(A,.2)))
# ---------------------------------------------------------------- 10 el mundo gana volumen
def torre3d(r,h,techo='cono',sem=0,K=(.50,.42,.36),vent=True):
    g=np.random.default_rng(sem); o=[torno([(r*1.10,0),(r*1.02,h*.05),(r*.94,h*.5),(r*.92,h*.93),(r*1.08,h*.96),(r*1.10,h),(.001,h)][::-1],20,(*K,0),'piedraT')]
    for y in(.33,.64): o.append(torno([(r*.94,h*y-.06*r),(r*1.03,h*y-.04*r),(r*1.03,h*y+.04*r),(r*.94,h*y+.06*r)][::-1],20,(*np.array(K)*.8,0),'piedraT'))
    if techo=='cono': o.append(torno([(.001,h+r*2.6),(r*.45,h+r*1.35),(r*.95,h+r*.35),(r*1.36,h-.02*r),(r*1.30,h-.06*r),(.001,h-.05*r)],20,(.23,.055,.045,0),'tejaT')); o.append(tubo([(0,h+r*2.5,0),(0,h+r*3.2,0)],r*.03,n=3,m=6,K=(1,.70,.32,0),mat='oro'))
    else: o+=[caja((r*.42,r*.40,r*.24),(0,h+r*.20,r*1.0),.03,(*K,0),'piedraT').mover(R=rot('y',k/8*TAU)) for k in range(8)]
    if vent:
        for k in range(int(5+h*.8)):
            a=g.uniform(0,TAU); y=h*g.uniform(.15,.88); e_=g.random()<.72; o.append(caja((r*.17,r*.34,r*.10),(0,y,r*.945),.01,((1.,.62,.26,0) if e_ else (.02,.02,.03,0)),'ventT' if e_ else 'mate').mover(R=rot('y',a)))
    return o
CIU=[]
def ciudad():
    if CIU: return CIU
    g=np.random.default_rng(14); P=[]
    for (x,z,r,h,te) in((0,-9,2.3,17,'cono'),(-4.6,-6.5,1.35,11,'cono'),(4.4,-7.2,1.5,13,'cono'),(-8.2,-10,1.7,12,'alm'),(8.6,-10.5,1.8,15,'cono'),(-3.0,-14,1.6,19,'cono'),(3.6,-15,1.7,16,'alm'),(-12,-15,2.0,14,'cono'),(12.5,-16,1.9,18,'cono'),(-7.0,-2.6,1.1,7,'cono'),(6.8,-2.9,1.15,8,'cono'),(-10.8,-4.5,1.2,8.5,'cono'),(10.6,-5.2,1.25,9,'alm'),(0.8,-21,2.4,24,'cono'),(-8,-21,1.8,17,'cono'),(8.5,-22,1.8,19,'cono'),(-16,-9,1.6,10,'cono'),(16,-9.5,1.6,11,'cono'),(-4.6,-1.2,.85,4.6,'cono'),(4.5,-1.4,.9,5.0,'cono')): P.append((x,z,r,h,torre3d(r,h,te,len(P)+3,np.array([.50,.42,.36])*g.uniform(.8,1.15))))
    CIU.extend(P); return CIU
def plano_ciudad():
    """el dibujo del suelo: la planta de cada torre, calles y plaza"""
    from tinta import Hoja,NEGRO,SEPIA
    f='tex/ciudad.npz'
    if os.path.exists('/orion/juego/film/'+f): return
    h=Hoja(2048,2048,8); K=2048/44; X=lambda x:1024+x*K; Z=lambda z:1024+(z+8)*K; el_=lambda cx,cy,r,n=70:np.stack([cx+r*np.cos(np.linspace(0,TAU,n)),cy+r*np.sin(np.linspace(0,TAU,n))],1)
    for x,z,r,hh,_ in ciudad(): h.trazo(el_(X(x),Z(z),r*K*1.12),7,(0,.1)); h.trazo(el_(X(x),Z(z),r*K*.80),3,(0,.1)); h.rayado(Point(X(x),Z(z)).buffer(r*K*.80),45,9,2,(0,.1)); [h.trazo(np.array([[X(x)+r*K*1.2*math.cos(a),Z(z)+r*K*1.2*math.sin(a)],[X(x)+r*K*1.45*math.cos(a),Z(z)+r*K*1.45*math.sin(a)]]),3,(0,.1),tem=0) for a in np.arange(8)*TAU/8]
    for r in(2.2,2.6,3.4): h.trazo(el_(X(0),Z(2.2),r*K),5,(0,.1))
    for k in range(33): a=k/33*TAU; h.trazo(np.array([[X(0)+2.7*K*math.cos(a),Z(2.2)+2.7*K*math.sin(a)],[X(0)+3.3*K*math.cos(a),Z(2.2)+3.3*K*math.sin(a)]]),6,(0,.1),oro=True,tem=0)
    for P in([(-22,3),(-12,1),(-4,2),(-3.4,2.2)],[(3.4,2.2),(9,1.2),(22,2)],[(0,-1.2),(1.4,-6),(3,-11),(2,-19),(4,-28)],[(-1.6,-1),(-6,-8),(-10,-12),(-14,-22)],[(0,5.6),(1,9),(-1,14)]): L_=suave_(P); n=np.gradient(L_,axis=0); n=np.stack([-n[:,1],n[:,0]],1)/np.linalg.norm(n,axis=1,keepdims=True); [h.trazo(np.stack([X(L_[:,0]+n[:,0]*s_*.55),Z(L_[:,1]+n[:,1]*s_*.55)],1),4,(0,.1)) for s_ in(1,-1)]
    h.fuera('/orion/juego/film/tex/ciudad')
def suave_(P): from tinta import suave; return suave(np.array(P,float),80)
def suelo(w,mat,L_,cx=0.,cz=0.,n=70,al=.12,sem=0,K=(.30,.32,.42,0)):
    x=np.linspace(-.5,.5,n)*L_; X,Z=np.meshgrid(x,x,indexing='ij'); Y=al*(np.sin(X*.9+Z*.3)*np.cos(Z*.7-X*.2)+.5*np.sin(X*1.9+1)*np.sin(Z*1.7)); uv=np.stack([X/L_+.5,Z/L_+.5],2).reshape(-1,2); return lamina(np.stack([X+cx,Y,Z+cz],2),K,mat,uv=uv)
def mats3(w):
    if 'piedraT' in w.mats.n: return
    m=w.mats; m.pon('piedraT','piedra',rug=.85,su=0.); m.pon('tejaT','pbr',rug=.42,frec=6,bache=.16,vcol=.6,capa=.3); m.pon('ventT','luz',emi=3.4); m.pon('negro','luz',emi=0.); m.pon('hoja','pbr',rug=.5,wrap=.4,doble=1); m.pon('estr','pergamino',ta=-1,su=6.,sv=3.,doble=1); m.pon('luzS2','luz',emi=5.)
def e10(w,t):
    mats3(w); w.pos['expo']=1.10+4.0*(1-ss(78.15,79.1,t)); w.pos['fundido']=1.
    if t<83.42: return e10a(w,t)
    if t<85.42: return e10b(w,t)
    return e10c(w,t)
def e10a(w,t):
    plano_ciudad(); usa(w,'ciudad',su=9.,sv=9.); par(w,'p_ciudad',a=1.,c=.12); noche(w,1.35,.011,cen=(0,4,-8),ext=22.); ms=[suelo(w,'p_ciudad',44.,0,-8,60,.0)]; fx=[]; pu=[]
    for i,(x,z,r,h,T_) in enumerate(ciudad()):
        t0=81.62+.030*i; u=.045*sua(78.9,81.2,t)+.955*sua(t0-.25,t0+1.45,t,2.6); y=-h*1.22*(1-u); 
        if u>0: ms+=[m_.mover(p=(x+.03*ru(t,24,i)*(0<u<.98),y,z+.03*ru(t,21,i+40)*(0<u<.98))) for m_ in T_]
        v=t-t0
        if v>-.15 and v<2.4: s=ef(w,t,2,(x,0,z)); a=np.arange(7)*.9+i; q=max(0,v+.15); s.humo(np.stack([np.cos(a)*r*(1.25+.5*q),.2+.5*q+0*a,np.sin(a)*r*(1.25+.5*q)],1),r*(.55+.42*q),(.13,.13,.17),.55*math.exp(-q*1.1),12); fx+=s.fx
    for (x,z,h) in((-1.5,-.5,5),(1.6,-.6,5),(-5.5,-3,4),(5.4,-4,4),(0,-4,6),(-9,-7,5),(9,-7.5,5)): pu.append(((x,1.2+1.5*ss(81.6,83,t),z),h,np.array([1.,.55,.22])*.42*ss(82.,83.2,t)))
    w.puntos=pu; c,d=camino(t,[(78.1,(.6,9.5,8.5),(0,0,-4),50),(79.6,(.5,5.6,8.2),(0,.4,-5),50),(81.3,(.2,2.3,7.4),(0,1.0,-6),52),(82.3,(-.5,1.35,6.8),(0,4.6,-7),56),(83.6,(-1.1,1.15,6.2),(.2,7.2,-8),58)]); w.lente=(9.,1.2,8); sh=.018*ss(81.4,82.,t)*(1-ss(82.9,83.5,t)); c=Cam(c.p+sh*np.array([ru(t,19,1),ru(t,23,2),ru(t,20,3)]),c.p+c.f*10,math.degrees(2*math.atan(c.ty)))
    return ms,c,junta(cielo_fx(w,t,c,1.,ly=20.),fx,polvo2(w,t,(0,3,2),(16,7,12),160,A=.8))
def e10b(w,t):
    """los cuerpos, peso"""
    usa(w,'ciudad',su=9.,sv=9.); par(w,'p_ciudad',a=1.,c=.1); ti=84.62; u=t-ti; noche(w,1.05,.020,ld=(-.55,.55,.62),cen=(0,1.5,0),ext=6.); y=0. if u>=0 else 4.6*(1-(1+u/.72)**2) if u>-.72 else 6.; y=max(0,4.6*(-u/.72)**1.0*(2-(-u/.72)) if -.72<u<0 else (0 if u>=0 else 7.)); ap_=math.exp(-max(0,u)*3.0); ay=.10*ap_*math.cos(max(0,u)*11)
    po=dict(pel=(0,.62-ay+.26*ss(.55,1.0,u),.0),inc=(.02,.34-.30*ss(.5,1.1,u)),pi=(.30,.05,.26),pd=(-.34,.05,-.30),md=(-.46,.20+.55*ss(.55,1.1,u),.46),mi=(.58,.98,-.20),cab=(-.05,.42-.55*ss(.45,1.0,u))) if u>-.1 else dict(pel=(0,.96,0),inc=(.02,.18),pi=(.20,.30,.24),pd=(-.22,.22,-.30),md=(-.62,1.35,.10),mi=(.62,1.5,-.10),cab=(0,.3))
    s,(ms,fx,L_)=armar(w,1,t,(0,y,0),-.30,1.,pose=po); ms+=[suelo(w,'p_ciudad',44.,3.,-6.,60,.0)]; fx=list(fx); pu=list(L_)
    for i,(x,z,r,h,T_) in enumerate(ciudad()[:14]): ms+=[m_.mover(p=(x*1.1+1.5,0,z-6)) for m_ in T_]
    if u>=0:
        q=ef(w,t,2,(0,0,0)); g=np.random.default_rng(5); a=np.arange(20)/20*TAU; r=.35+3.0*(1-math.exp(-u*2.2)); q.humo(np.stack([np.cos(a)*r,.14+.22*u+.05*np.sin(a*5),np.sin(a)*r],1),.42+.55*min(1,u),(.17,.16,.22),.75*math.exp(-u*1.5),14); q.humo([(math.cos(b)*r*.5,.12,math.sin(b)*r*.5) for b in np.arange(9)*.7],[.5]*9,(.14,.13,.20),.55*math.exp(-u*1.8),12)
        for i in range(46): b=g.random(5); v=(1.8+3.6*b[0]); yy=v*u*.9-4.9*u*u; rr=.3+(1.2+2.4*b[1])*u; ms.append(roca(.025+.07*b[2]**2,i,1,.3,K=(.46,.38,.30),mat='piedraT').mover(R=rot('x',u*9*b[3])@rot('y',i),p=(math.cos(i*2.4)*rr,yy,math.sin(i*2.4)*rr))) if yy>0 else None
        # grietas que se abren en el suelo dibujado
        gl=sal(0,.22,u); 
        for i in range(11): b=np.random.default_rng(i+60); an=i/11*TAU+b.uniform(-.2,.2); L__=b.uniform(.9,2.2)*gl; n=12; r_=np.linspace(.12,L__,n); P=np.stack([np.cos(an+np.cumsum(b.normal(0,.09,n)))*r_,np.full(n,.012),np.sin(an+np.cumsum(b.normal(0,.09,n)))*r_],1); ms.append(tubo(P,lambda x:.030*(1-x)+.003,n=n,m=6,K=(.01,.008,.012,0),mat='negro').mover(e=(1,.3,1),p=(0,.006,0))); fx.append(lambda w_,R,c,Z,P=P:w_.cinta(R,c,Z,P+[0,.02,0],.035,(hexa('#8a4dff')*(.35+3.2*math.exp(-u*4)))[None]*np.linspace(1,.05,n)[:,None]))
        fl=math.exp(-u*6); fx.append(lambda w_,R,c,Z:w_.chispa(R,c,Z,[(0,.25,0)],2.2,hexa('#a070ff')*1.4*fl)); pu.append(((0,.5,.5),3.,hexa('#8a5cff')*2.0*fl)); an=np.linspace(0,TAU,80); rr=.3+6.*u; fx.append(lambda w_,R,c,Z:w_.cinta(R,c,Z,np.stack([np.cos(an)*rr,0*an+.05,np.sin(an)*rr],1),.10*(1-min(1,u))+.004,(hexa('#b79aff')*1.3*math.exp(-u*3.2))[None])); fx+=q.fx
    w.puntos=pu[:14]+[((2.5,1.6,-3.),6.,np.array([1.,.55,.22])*.40),((-3,1.6,-4),6.,np.array([1.,.55,.22])*.35)]; sh=tiembla(t,ti,.085,4.2); c,d=camino(t,[(83.4,(1.25,.42,3.6),(.0,2.2,0),46),(84.35,(1.10,.40,3.35),(0,1.35,0),46),(84.7,(1.05,.42,3.25),(0,.72,0),45),(85.6,(.85,.52,2.75),(0,.86,0),43)]); c=Cam(c.p+sh,c.p+sh*.6+c.f*d,math.degrees(2*math.atan(c.ty))); w.lente=(3.2,3.2,14); return ms,c,junta(cielo_fx(w,t,c,1.,luna=(-20,20,-60),ly=26.),fx,polvo2(w,t,(0,1.6,.5),(6,3.5,5),140,A=.8))
EST_=[]
def estratos():
    """paredes del abismo: capas de papel roto, cada vez mas oscuras"""
    if EST_: return EST_
    for s_ in(-1,1):
        for k in range(30):
            g=np.random.default_rng(500+k*2+(s_>0)); n=64; x=np.linspace(-17,17,n); y=-.02-.40*k-.020*k**1.55; b=3.5-.088*k+.42*np.sin(x*.55+k*.35+s_)+.34*np.interp(np.linspace(0,30,n),np.arange(32),g.uniform(-1,1,32))+(-1)**np.arange(n)*g.uniform(0,.13,n); z0=s_*np.abs(b); m=7; v=np.linspace(0,1,m)[None]**1.6; Z=z0[:,None]+s_*v*9; Y=y+0*Z-.10*np.exp(-np.abs(Z-z0[:,None])/.25)*(1+.6*np.sin(x*3+k))[:,None]; G=np.stack([np.repeat(x[:,None],m,1),Y,Z],2); f=.42*.88**k; EST_.append(lamina(G if s_<0 else G[:,::-1],(.92*f+.006,.95*f+.007,1.2*f+.012,0),'estr'))
    return EST_
def e10c(w,t):
    """y el miedo, profundidad"""
    noche(w,1.35,.030,ld=(-.25,.85,.42),cen=(0,-2,0),ext=11.,fondo=((.004,.005,.012),(.002,.002,.005))); w.E.ny0=-9.; w.E.nd=.0; ms=list(estratos()); fx=[]; ab=ss(86.72,87.15,t)*(1-.95*math.exp(-((t-87.45)/.06)**2)); 
    po=dict(pel=(0,.90,0),inc=(.0,.26),pi=(.13,.05,.10),pd=(-.15,.05,-.10),mi=(.46,1.02,.20),md=(-.46,1.05,.20),cab=(.0,.62)); s,(m_,f_,L_)=armar(w,4,t,(-.75,.03,-4.05),.06,1.,pose=po); ms+=m_; fx+=[f_[k] for k in range(len(f_))]; pr=np.array([.35,-14.5,.35])
    def h(w_,R,c,Z):
        for l in(1,-1): w_.chispa(R,c,Z,[pr+[l*.95,0,0]],np.array([1.5]),np.array([.85,.86,.95])*.9*ab); w_.chispa(R,c,Z,[pr+[l*.95,0,0]],np.array([.42]),np.array([1.,.98,.95])*7*ab,duro=.5)
        w_.chispa(R,c,Z,[pr],7.,np.array([.30,.32,.42])*.20*ab)
    w.puntos=L_[:8]+[((0,-13.,0),8.,np.array([.5,.52,.62])*.8*ab)]; g=np.random.default_rng(9); q=g.random((26,4))
    for i in range(26): v=(t-85.4)*(.5+q[i,0]*.6); ms.append(caja((.05+.06*q[i,1],.002,.04+.05*q[i,2]),(0,0,0),.0005,(.75,.66,.52,0),'mate').mover(R=rot('y',i+t*2)@rot('x',i+t*3*q[i,3]),p=((q[i,0]-.5)*5,-.5-7*((q[i,1]+v*.16)%1),(q[i,2]-.5)*4.5)))
    if t<86.60: c,d=camino(t,[(85.4,(1.25,1.80,-6.5),(-.45,.70,-3.2),44),(86.7,(1.05,2.15,-6.1),(-.35,.15,-2.8),46)])
    else: c,d=camino(t,[(86.55,(.85,5.2,-2.9),(.22,-6.,.05),56),(87.5,(.60,4.1,-2.1),(.30,-9.,.25),55),(88.4,(.42,1.6,-1.0),(.34,-13.,.32),54)])
    w.lente=(2.9 if t<86.6 else 14.,1.8,9); w.pos['fundido']=1-ss(88.0,88.4,t); return ms,c,junta(fx,h,polvo2(w,t,(0,-2.5,0),(9,8,4),180,A=.6))

# ---------------------------------------------------------------- 11 kaelum cuenta
MAR=[]
def marcas3d():
    """los 32 trazos de oro y el 33 de luz, de pie en un circulo"""
    if not MAR:
        E=LT.emblema()
        for k,m in enumerate(E['marcas']): a=-k/33*TAU; q=affinity.rotate(m,math.degrees(k/33*TAU),origin=(0,0)); c=1.22 if k else 1.25; MAR.append((cincel(affinity.translate(q,0,-c),.05,1.,.05,(1,.70,.30,0),'oroL'),k,a,c))
    return MAR
def anillo33(w,t,cen,R,enc,z=0.,giro=0.):
    """enc: funcion k -> encendido 0..1 (k=0 es el 33)"""
    ms=[];F_=[]; e=R/1.22
    for m,k,a,c in marcas3d():
        q=enc(k); p=np.asarray(cen,float)+np.array([math.sin(-a+giro)*R,math.cos(-a+giro)*R,z]); 
        if k==0 and q<=.001: continue
        mm=m.mover(R=rot('z',a-giro),e=e*(1+.05*q),p=p); mm.mat='oroL' if k else 'luzA'; mm.K=np.broadcast_to(np.array([.70,.88,1.,0] if k==0 else [1,.70,.30,0],f4),mm.K.shape).copy(); ms.append(mm); F_.append((p,q,k))
        if k and q>.02: b=m.mover(R=rot('z',a-giro),e=e*(.80,1.,.6) if False else np.array([.55,.90,1.])*e,p=p+np.array([0,0,.055*e])); b.mat='trz%d'%min(9,int(q*9.99)); ms.append(b)
    return ms,F_
def mats11(w):
    if 'trz0' in w.mats.n: return
    [w.mats.pon('trz%d'%i,'luz',(1.,.62,.24),emi=.25+3.2*(i/9)**1.6) for i in range(10)]; w.mats.pon('luzA','luz',emi=9.); w.mats.pon('luzG','luz',emi=5.)
def e11(w,t):
    mats3(w); mats11(w); noche(w,.55,.012,ld=(-.45,.75,.65),cen=(0,1,0),ext=4.,col=(1.0,.80,.55),fondo=((.010,.008,.010),(.003,.0025,.004))); w.pos['fundido']=ss(88.05,88.5,t); w.pos['expo']=1.05
    azul=ss(95.02,95.14,t); f33=math.exp(-(t-95.05)*3.2) if t>=95.05 else 0; ap=ss(93.35,93.7,t)*(1-ss(95.02,95.10,t)); pul=math.exp(-((t-92.35)/.28)**2)
    def enc(k):
        if k==0: return azul*(.9+.1*math.sin(t*9)) if t>95.0 else 0
        tk=88.62+1.98*(k-1)/31; u=t-tk; return 0 if u<0 else float((.42+.58*math.exp(-u*3.)+.5*pul)*(1-.86*ap))*(1-.35*azul)
    cen=np.array([0,1.52,-1.15]); s,(ms,fx,L_)=armar(w,30,t,(0,0,0),.10*math.sin((t-88)*.5)-.05,1.); fx=list(fx); m2,F_=anillo33(w,t,cen,1.62,enc); ms=ms+m2+[suelo(w,'estr',16.,0,0,40,.01,K=(.10,.085,.075,0))]
    def h(w_,R,c,Z):
        P=np.array([p for p,q,k in F_]); q=np.array([q for _,q,_ in F_]); k=np.array([k for _,_,k in F_]); w_.chispa(R,c,Z,P,np.where(k==0,.75,.26),np.where((k==0)[:,None],np.array([.40,.68,1.25])*1.0,np.array([1.,.55,.18])*.42)*q[:,None])
        if f33>.01: w_.chispa(R,c,Z,[cen+[0,1.64,.05]],2.4,np.array([.45,.70,1.3])*1.6*f33); a=np.linspace(0,TAU,90); r_=.2+3.4*(t-95.05); w_.cinta(R,c,Z,cen+[0,1.64,.05]+np.stack([np.cos(a)*r_,np.sin(a)*r_,0*a],1),.05,(np.array([.5,.8,1.4])*1.3*f33)[None])
    pu=[(p+[0,0,.25],1.1,np.array([1.,.58,.22])*.30*q) for p,q,k in F_ if k%4==1]+[((0,3.1,.2),4.2,np.array([.42,.66,1.2])*(1.1*azul+2.6*f33)),((-1.2,2.4,1.6),3.4,np.array([1.,.66,.36])*.30*(1-.7*ap)),((0,1.6,1.7),2.6,np.array([1.,.7,.42])*.16)]; w.puntos=L_[:6]+pu[:14]
    c,d=camino(t,[(88.0,(1.55,1.25,3.9),(0,1.42,-.5),42),(90.7,(.65,1.38,4.1),(0,1.50,-.5),43),(93.2,(.10,1.50,3.7),(0,1.56,-.4),41),(94.6,(-.12,1.56,2.45),(0,1.66,-.2),38),(95.3,(-.16,1.50,3.4),(0,1.90,-.6),44),(96.6,(-.18,1.46,3.75),(0,1.95,-.7),45)]); sh=tiembla(t,95.05,.02,5.); c=Cam(c.p+sh,c.p+sh+c.f*d,math.degrees(2*math.atan(c.ty))); w.lente=(d-.2,2.2,12); return ms,c,junta(fx,h,polvo2(w,t,(0,1.7,.3),(5,3.6,3.5),170,(1.,.72,.38) if azul<.5 else (.6,.8,1.3),.9))
# ---------------------------------------------------------------- 12 lo que entro y lo que borra
def e12(w,t):
    mats3(w); mats11(w); w.pos['expo']=1.1; w.pos['fundido']=1.
    if t<99.42: return e12a(w,t)
    return e12b(w,t)
def e12a(w,t):
    usa(w,'ciudad',su=9.,sv=9.); par(w,'p_ciudad',a=1.,c=.1); noche(w,.95,.012,cen=(0,2,-4),ext=14.); ms=[suelo(w,'p_ciudad',44.,0,-8,60,.0)]; fx=[]; ti=98.06; u=t-ti; tq=np.array([.55,0,1.1])
    for i,(x,z,r,h,T_) in enumerate(ciudad()): ms+=[m_.mover(e=.62,p=(x*1.75+(4.5 if x>0 else -4.5),0,z*1.1-9)) for m_ in T_]
    v=cl((t-96.62)/(ti-96.62)); A_=np.array([-3.,24.,-60.]); C_=mix(A_,tq,v**2.1)+np.array([0,2.4*math.sin(v*math.pi)*(1-v),0]); L_=[]
    if u<0:
        uu=np.linspace(0,1,40); vv=np.clip(v-.16*uu,0,1); P=np.array([mix(A_,tq,q**2.1)+np.array([0,2.4*math.sin(q*math.pi)*(1-q),0]) for q in vv]); fx.append(lambda w_,R,c,Z:(w_.cinta(R,c,Z,P,(.05+.24*v)*(1-uu)+.005,(np.array([.45,.70,1.35])*2.6)[None]*((1-uu)**1.5)[:,None]),w_.cinta(R,c,Z,P,(.02+.07*v)*(1-uu)+.002,(np.array([1.,1.1,1.3])*7)[None]*((1-uu)**1.2)[:,None]),w_.chispa(R,c,Z,[C_],.5+1.6*v,np.array([.45,.70,1.4])*1.4),w_.chispa(R,c,Z,[C_],.12+.24*v,np.ones(3)*9))); L_=[(C_+[0,.3,0],9.,np.array([.45,.70,1.35])*(.4+2.2*v**2))]
    else:
        s,(m_,f_,l_)=armar(w,33,t,tq,-.16,1.); ap=ss(.10,.75,u); fl=math.exp(-u*3.6); 
        for m in m_: V=m.V.copy(); V[:,1]*=.25+.75*ap; m.V=V
        ms+=m_; fx+=f_; L_=[(p,r,c*ap) for p,r,c in l_][:8]+[(tq+[0,.9,.6],5.,np.array([.45,.70,1.35])*2.4*fl)]
        q=ef(w,t,2,tq); a=np.arange(18)/18*TAU; r=.3+2.6*(1-math.exp(-u*2.4)); q.humo(np.stack([np.cos(a)*r,.12+.2*u+0*a,np.sin(a)*r],1),.36+.5*min(1,u),(.10,.13,.24),.6*math.exp(-u*1.7),14); fx+=q.fx; fx.append(lambda w_,R,c,Z:(w_.chispa(R,c,Z,[tq+[0,.7,0]],3.4,np.array([.45,.70,1.4])*1.9*fl),w_.cinta(R,c,Z,tq+np.stack([np.cos(np.linspace(0,TAU,80))*(.2+7*u),np.full(80,.05),np.sin(np.linspace(0,TAU,80))*(.2+7*u)],1),.09*max(0,1-u)+.004,(np.array([.6,.85,1.5])*1.4*fl)[None])))
    w.puntos=L_+[((-2.5,1.4,-3.),5.,np.array([1.,.55,.22])*.35),((3.5,1.4,-4),5.,np.array([1.,.55,.22])*.35)]; sh=tiembla(t,ti,.06,4.5); c,d=camino(t,[(96.4,(.9,.62,6.6),(-.6,7.6,-14),56),(97.45,(.85,.62,6.2),(-.2,5.4,-12),54),(98.12,(.65,.70,5.4),(.42,1.3,0),47),(99.5,(.25,.80,4.7),(.42,1.08,.6),42)]); c=Cam(c.p+sh,c.p+sh+c.f*d,math.degrees(2*math.atan(c.ty))); w.lente=(mix(12.,4.0,ss(97.6,98.3,t)),2.2,11); return ms,c,junta(cielo_fx(w,t,c,1.15,luna=(24,15,-60),ly=25.,gx=(-30,30)),fx,polvo2(w,t,(0,2,1),(9,5,7),150,A=.8))
def e12b(w,t):
    """el borrador: agachado sobre el dibujo del mundo, lo va borrando"""
    usa(w,'mapa'); u=t-99.42; bo=1.02*sua(101.35,103.4,t,1.9)+.16*ss(100.6,101.3,t); L_=9.; noche(w,.62,.030,ld=(.35,.80,-.35),cen=(0,1,0),ext=5.,col=(.85,.88,1.),fondo=((.006,.006,.008),(.002,.002,.003))); mu=(.60,.52); par(w,'p_mapa',a=1.,c=.0,d=0.,bache=max(.0001,bo),pel=mu[0],frec=mu[1]); px,pz=(mu[0]-.5)*L_,(mu[1]-.5)*L_*HH/HW
    lev=ss(102.3,103.0,t); barr=.34*math.sin(t*5.2)*ss(100.9,101.4,t)*(1-lev); po=dict(pel=(0,.60+.16*lev,-.05),inc=(.03,.30-.17*lev),pi=(.30,.05,.24),pd=(-.32,.05,-.22),md=(-.44+barr,.045+.30*lev,.62),mi=(.40,.50+.10*lev,.36),cab=(-.10+.10*lev,.62-.72*lev)); s,(ms,fx,l_)=armar(w,32,t,(px+.42,0,pz-.60),-.10,1.,pose=po); fx=list(fx)
    x=np.linspace(-.5,.5,90); X,Z=np.meshgrid(x*L_,x*L_*HH/HW,indexing='ij'); uv=np.stack([X/L_+.5,Z/(L_*HH/HW)+.5],2).reshape(-1,2); ms.append(lamina(np.stack([X,.012*np.sin(X*2)*np.cos(Z*2.3)-.012,Z],2),(.27,.27,.31,0),'p_mapa',uv=uv)); g=np.random.default_rng(12); q=g.random((130,5)); R_=bo*L_/HW*.98
    if bo>.02:
        a=q[:,0]*TAU; v=(q[:,1]+t*.55)%1; P=np.stack([px+np.cos(a)*(R_+.10*v),.03+.75*v*(.4+q[:,2]),pz+np.sin(a)*(R_+.10*v)],1); fx.append(lambda w_,R,c,Z_:w_.chispa(R,c,Z_,P,.006+.011*q[:,3],np.array([.95,.93,.90])[None]*(1.5*(1-v)*min(1,bo*6))[:,None]))
        for i in range(60): b=q[i]; rr=(R_-.10-.5*b[1]*R_); an=b[0]*TAU; ms.append(tubo([(-.030,0,0),(0,.008,0),(.030,-.003,.006)],.0085,n=5,m=6,K=(.66,.60,.58,0),mat='mate').mover(R=rot('y',i*1.),p=(px+math.cos(an)*rr,.012,pz+math.sin(an)*rr)))
    w.puntos=l_[:6]+[((px,.7,pz+.4),2.6,np.array([.85,.87,.95])*(.26+.16*min(1,bo))),((px+1.6,1.2,pz-1.6),3.,np.array([.9,.30,.25])*.18)]; c,d=camino(t,[(99.4,(px+1.9,2.2,pz+3.5),(px+.30,.45,pz-.35),40),(101.3,(px+.75,1.45,pz+3.5),(px+.30,.62,pz-.35),39),(102.9,(px-.15,1.12,pz+3.3),(px+.30,.86,pz-.45),38),(103.8,(px-.22,1.10,pz+2.7),(px+.32,1.06,pz-.50),36)]); w.lente=(d,3.0,13); w.pos['fundido']=ss(99.42,99.8,t)*(1-.9*ss(103.55,103.75,t)); return ms,c,junta(fx,polvo2(w,t,(px,1.,pz),(5,2.6,5),150,(.9,.9,.95),.7,cae=-.04))

# ---------------------------------------------------------------- 13 los treinta y tres
ARE=[]
def arena3d():
    global ARE
    if ARE: return ARE
    P=[(9.4,-.4),(9.4,.55),(10.4,.55),(10.4,1.25),(11.4,1.25),(11.4,1.95),(12.4,1.95),(12.4,2.65),(13.4,2.65),(13.4,3.35),(14.4,3.35),(14.4,4.5),(14.9,4.5),(14.9,4.8),(14.1,4.8),(14.1,3.5)]; t=torno(P,120,(.40,.34,.30,0),'piedraT',liso=False); t.doble=True; ARE.append(t)
    for k in range(33):
        a=k/33*TAU+.05; R=rot('y',a); ARE+=[caja((.42,1.5,.42),(0,4.0,14.35),.04,(.44,.38,.33,0),'piedraT').mover(R=R)]
        if k%3==0: ARE.append(torno([(.0,.02),(.16,.0),(.24,.18),(.22,.20),(.0,.10)],16,(.10,.08,.07,0),'hierro').mover(p=R@np.array([0,4.82,14.5])))
    n=128; rr=np.concatenate([np.linspace(0,14,16),np.linspace(14.6,17.4,9)]); a=np.linspace(0,TAU,n+1); g=np.random.default_rng(8); ra=1+.045*np.sin(a*5)+.03*np.sin(a*11+1)+.022*np.sin(a*23+2); ra[-1]=ra[0]; G=np.stack([np.stack([r*(1+(ra-1)*ss(14,17.4,r))*np.cos(a),0*a-.02-.05*ss(14.5,17.4,r)*np.sin(a*9),r*(1+(ra-1)*ss(14,17.4,r))*np.sin(a)],1) for r in rr]); uv=np.stack([G[...,0]/36+.5,G[...,2]/36+.5],2).reshape(-1,2); m=lamina(G[:,::-1],(.34,.32,.36,0),'estr',uv=uv.reshape(len(rr),n+1,2)[:,::-1].reshape(-1,2)); ARE.append(m)
    an=lambda R,q:torno([(R-q,.004),(R-q,.018),(R+q,.018),(R+q,.004)][::-1],120,(1,.66,.28,0),'oroL'); ARE.extend([an(2.3,.05),an(2.9,.03),an(8.6,.05)]); ARE.extend([caja((.07,.02,.42),(0,.010,2.6),.004,(1,.66,.28,0),'oroL').mover(R=rot('y',k/33*TAU)) for k in range(33)])
    ARE.extend([torno([(4.6+1.45*k,-.05),(4.6+1.45*k,.34+.36*(k-1)) if k else (4.6,.0),(6.2+1.45*k,.34+.36*(k-1)) if k else (6.2,.0)],96,(.36,.31,.30,0),'piedraT') for k in(1,2)]); [setattr(m,'doble',True) for m in ARE[-2:]]; return ARE
FILA=[[1,4,7,31,19,33,18,22,30,27,24],[2,5,10,11,14,16,20,21,25,28,3],[6,8,9,12,13,15,17,23,26,29,32]]
def sitio(f,i): a=(i-5)*(.205 if f==0 else .185 if f==1 else .170); R=(5.3,6.75,8.2)[f]; return np.array([math.sin(a)*R,(0,.34,.70)[f],-math.cos(a)*R+2.2]),-a
_C33={}
def los33(w,t,vivo=True):
    ms=[];fx=[];L_=[]
    for f in range(3):
        for i,n in enumerate(FILA[f]): p,g=sitio(f,i); s,(m,x,l)=armar(w,n,t+n*.37,p,g*.8,1.0 if n not in(31,) else 1.); ms+=m; fx+=x; L_+=[(np.asarray(q)*1.,r,c) for q,r,c in l[:3]]
    return ms,fx,L_
def e13(w,t):
    mats3(w); mats11(w); w.pos['expo']=1.12; w.pos['fundido']=ss(103.72,104.0,t)*(1-ss(110.15,110.5,t)); noche(w,.80,.010,ld=(-.35,.72,.62),cen=(0,1.5,-3),ext=10.5,fondo=((.012,.018,.044),(.004,.005,.013))); ms,fx,L_=los33(w,t); ms+=arena3d(); pp=np.array([0,2.75+.08*math.sin(t*1.4),.4]); pl=pluma3d(pp-[0,.95,0],nor((.16,1,.05)),2.15,giro=.45*math.sin(t*.8+.4),K=(1.25,1.20,1.10)); ms+=pl; bo=ss(107.3,109.6,t)
    q=EST; an=np.arange(11)/33*3*TAU+.05; a_=an+math.pi/2; tor=np.array([rot('y',k/33*TAU+.05)@np.array([0,4.95,14.5]) for k in range(0,33,3)]); s=ef(w,t,7,(0,0,0)); s.fuego(tor,.55,2.4,tapa=.25); fx=fx+s.fx
    def h(w_,R,c,Z):
        w_.chispa(R,c,Z,[pp+[0,.15,0]],1.5,np.array([1.,.72,.34])*.75); w_.chispa(R,c,Z,[pp-[0,.92,0]],.30,np.array([1.,.80,.45])*2.6); u=np.linspace(0,1,16); w_.cinta(R,c,Z,np.stack([0*u,-0.02+9.5*u,0*u+.4],1),.55+.9*u,(np.array([1.,.74,.40])*.20)[None]*((1-u)**.8*np.clip(u*6,0,1))[:,None]); w_.chispa(R,c,Z,tor+[0,.3,0],1.6,np.array([1.,.46,.14])*.30)
        n=700; v=(q[:,0]+t*(.05+.05*q[:,3]))%1; aa=q[:,1]*TAU; r_=16.6+1.4*np.sin(aa*5)*.5+2.6*v; P=np.stack([np.cos(aa)*r_,-.4+9.5*v**1.2*(.3+q[:,2]),np.sin(aa)*r_],1); w_.chispa(R,c,Z,P,.05+.10*q[:,4],np.array([1.,.97,.92])[None]*(3.4*bo*(1-v)*np.minimum(1,v*8))[:,None])
    if t>106.8:
        q2=np.random.default_rng(41).random((260,6)); k_=ss(106.9,109.2,t)
        for i in range(260): b=q2[i]; v=(b[0]+t*(.10+.10*b[1]))%1; an_=b[2]*TAU; rr=15.6+1.6*b[3]+2.5*v; e_=.16+.42*b[4]; ms.append(caja((e_*k_+1e-3,.006,e_*.8*k_+1e-3),(0,0,0),.001,(.62,.58,.52,0),'mate').mover(R=rot('y',i+t*b[5]*2)@rot('x',t*(1+2*b[1])*min(1,v*5)+i*min(1,v*5)),p=(math.cos(an_)*rr,-.02+8.5*v**1.4*(.25+b[4]),math.sin(an_)*rr)))
    cc=[(103.7,(-3.6,1.05,1.15),(-2.4,1.05,-3.2),42),(105.6,(1.9,1.15,1.55),(1.5,1.10,-3.4),44),(106.4,(1.15,2.0,4.1),(.0,2.35,.2),42),(107.3,(.55,2.3,5.6),(0,2.1,-.6),46),(108.2,(.7,7.6,11.2),(0,1.0,-1.6),50),(109.3,(1.0,17.,21.),(0,-.2,-1.),50),(110.6,(1.3,26.,31.),(0,-1.,0),50)]; c,d=camino(t,cc); L_=L_+[(pp+[0,-.2,.5],6.,np.array([1.,.74,.40])*.85),((0,3.2,4.),7.,np.array([1.,.72,.45])*.30)]; L_.sort(key=lambda z:float(np.linalg.norm(np.asarray(z[0])-c.p-c.f*d*.8))-1.2*float(np.sum(z[2]))); w.puntos=L_[:20]; w.puntos=[(p_,7.5,np.array([1.,.48,.18])*.75) for p_ in tor-[0,-.4,0]]+[(np.array(p_)*[.55,1,.55]+[0,-1.5,0],8.,np.array([1.,.62,.36])*.30) for p_ in tor[::3]]+w.puntos[:5] if t>107.9 else w.puntos; w.lente=(d,2.0 if t<106.3 else 1.2,9); return ms,c,junta(cielo_fx(w,t,c,1.,luna=(-26,22,-60),ly=26.),fx,h,polvo2(w,t,(0,2.5,-1),(14,6,10),200,(1.,.8,.55),.8))
# ---------------------------------------------------------------- 14 elige tu trazo
from sellos import SELLOS
LOGO={}
def e14(w,t):
    mats11(w); w.lente=None; w.niebla_=(.006,0,14.); T0=112.32
    if 'oroL2' not in w.mats.n: L3.mats_logo(w); w.mats.pon('oroL2','luz',emi=1.)
    L3.luces_logo(w,1.); w.pos['expo']=1.05; w.LN=2048
    if t<T0:
        u=ss(110.35,111.1,t); col=ent(111.98,T0,t,2.6); cam=Cam((0,.0,7.4-.7*ss(110.3,112.2,t)),(0,0,0),38); w.puntos=[]; w.pos['fundido']=ss(110.35,110.8,t); g=np.random.default_rng(2)
        def h(w_,R,c,Z):
            for k in range(33):
                a=(k+1)/33*TAU+(t-110.4)*.16+col*2.2; n=k+1; rad=2.15*(1-col)+.02; p=np.array([math.sin(a)*rad,math.cos(a)*rad,0]); cc=COLS[n-1]; tk=110.45+.030*k; q=ss(tk,tk+.3,t); hi=math.exp(-((((t-110.75)*33/1.15-k)%33)/1.6)**2)*(1-ss(111.75,111.95,t)); e_=.165*(1-.7*col); I=q*(.62+2.6*hi+1.3*ss(111.75,112.0,t))
                for P in SELLOS[n]:
                    X=np.stack([p[0]+P[:,0]*e_,p[1]+P[:,1]*e_,0*P[:,0]],1); w_.cinta(R,c,Z,X,.034,(cc*.75*I)[None]); w_.cinta(R,c,Z,X,.0075,(mix(cc,(1,1,1),.45)*3.2*I)[None])
                w_.chispa(R,c,Z,[p],.34,cc*.22*I)
            w_.chispa(R,c,Z,[(0,0,0)],.5+1.2*col,np.array([1.,.75,.45])*(.05+4*col**2))
        return [],cam,h
    u=t-T0; f=math.exp(-u*3.4)
    if 'b' not in LOGO: LOGO['b']=L3.bloque()
    ms,X=LOGO['b']; br=L3.brillos(w,X,1.+2.2*f); w.puntos=list(w.puntos)+[((0,.6,2.6),7.,np.array([1.,.72,.42])*3.*f)]; z=11.2*(1-.16*math.exp(-u*4.2))-.09*u; sh=tiembla(t,T0,.05,5.); cam=Cam((.25*math.sin(u*.35)+sh[0],.60+sh[1],z),(sh[0]*.6,.62+sh[1]*.6,0),30); q=EST[:260]; w.pos['fundido']=1-ss(117.15,117.95,t)
    def h(w_,R,c,Z):
        br(w_,R,c,Z); v=u; a=q[:,0]*TAU; r_=(.4+5.2*q[:,1])*(1-np.exp(-v*2.2))+.12*v; P=np.stack([np.cos(a)*r_*1.35,.55+np.sin(a)*r_*.62+.10*v*(q[:,2]-.3),(q[:,3]-.4)*2.6*(1-np.exp(-v*2))],1); w_.chispa(R,c,Z,P,.008+.014*q[:,4],np.stack([1+0*a,.55+.2*q[:,3],.20+.3*q[:,2]],1)*(6*np.exp(-v*(.35+.7*q[:,2]))*(.5+.5*np.sin(t*(3+4*q[:,3])+a*9)))[:,None])
        if f>.01: w_.chispa(R,c,Z,[(0,.6,.3)],5.,np.array([1.,.66,.34])*1.3*f); b=np.linspace(0,TAU,100); rr=.5+9*u; w_.cinta(R,c,Z,np.stack([np.cos(b)*rr,.6+np.sin(b)*rr*.6,0*b-.3],1),.07*(1-min(1,u))+.004,(np.array([1.,.72,.42])*.7*f)[None])
    return ms,cam,h
