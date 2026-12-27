"""Escenas 1 a 8: la era plana, sobre la mesa."""
from plato import *
def prog(t,L): return float(np.interp(t,[a for a,_ in L],[b for _,b in L]))
def junta(*F):
    def f(w,R,c,Z):
        for g in F:
            if g is None: continue
            for q in (g if isinstance(g,(list,tuple)) else [g]): q(w,R,c,Z)
    return f
G_={}
def usa(w,n,**k):
    if n not in G_: G_[n]=carga(w,n,**k)
    return G_[n]
def guia(n,a):
    g=G_[n]; i=np.searchsorted(g[:,0],a); i=min(max(i,0),len(g)-1); return g[i,1:]
def pluma_en(p,t,alza=0.,d=(.42,.80,.36),L_=1.05): return pluma3d(np.asarray(p,float)+[0,.006+alza,0],nor(np.array(d)+[.05*ru(t,2.1,4),0,.05*ru(t,1.7,5)]),L_)
BX,BZ=(1650/2560-.5)*HW,(740/1440-.5)*HH
# ---------------------------------------------------------------- 1 hoja en blanco
def e1(w,t):
    usa(w,'mapa'); enc=ss(.75,1.15,t)*(1+1.6*math.exp(-((t-1.12)/.12)**2)); e2=ss(1.5,2.4,t); A=.10+.90*ss(.8,1.7,t); ms,fx=luz_vela(w,t,A,e1=enc,e2=e2,luna=.8+.2*A); des=.055+.945*sua(1.9,5.5,t,2.2)
    par(w,'p_mapa',a=prog(t,[(9.30,0),(9.36,.012),(9.75,.040),(10.4,.046)]),c=0.); ms+=[mesa(w),hoja('p_mapa' if t>9.2 else 'papel',t,des=des if des<.9995 else 1.,rizo=ss(5.0,5.8,t))]+atrezo(w)
    # pluma que baja y gota
    if t>6.2:
        u=sua(6.15,8.05,t,2.4); q=np.array([BX,0,BZ])+np.array([.95,.55,.25])*(1-u)+np.array([0,.40,0]); q+=np.array([.02*ru(t,1.1,8),.012*ru(t,1.3,9),.02*ru(t,.9,10)]); q[1]+=.10*ss(9.32,10.2,t); ms+=pluma3d(q,nor((.45,.78,.34)),1.12)
        tf=8.86; hq=q[1]-.012; y=hq-.5*6.6*max(0,t-tf)**2; s_=.0165*ss(8.0,8.75,t)
        if t<9.30 and s_>0 and y>.012: v=max(0,t-tf)*2.; ms.append(esfera(r=s_,n=14,m=16,K=(.006,.005,.008,0),mat='tintaP',e=(1-.10*v,1+.35*v+.5*(1-ss(8.70,8.90,t)),1-.10*v)).mover(p=(q[0],y if t>tf else hq-s_*1.1,q[2])))
        if 9.30<=t<9.75: # corona de salpicadura
            v=t-9.30; g=np.random.default_rng(4)
            for k in range(16): a=k/16*TAU+g.uniform(-.2,.2); s0=g.uniform(.5,1.1); r=.02+.32*s0*v; yy=.012+.85*s0*v-4.9*v*v
            for k in range(22):
                a=k/22*TAU+g.uniform(-.2,.2); s0=g.uniform(.5,1.1); r=.02+.34*s0*v; yy=.014+.95*s0*v-4.9*v*v
                if yy>.012: ms.append(esfera(r=.0052*g.uniform(.5,1.2),n=6,m=8,K=(.006,.005,.008,0),mat='tintaP').mover(p=(BX+math.cos(a)*r,yy,BZ+math.sin(a)*r)))
    fr=-1.6+3.2*des
    c,d=camino(t,[(0,(-2.55,.62,.55),(-2.0,.50,-.75),30),(1.9,(-2.35,.60,1.20),(-1.75,.30,-.35),34),(4.0,(-.95,.66,1.85),(-.25,.05,-.12),38),(6.4,(.10,.92,2.05),(.30,.10,-.05),36),(8.5,(.22,.60,1.42),(BX+.02,.25,BZ),31),(9.15,(.26,.56,1.28),(BX+.01,.17,BZ),31),(10.8,(.42,.44,.76),(BX,.02,BZ+.01),30)]); fo=prog(t,[(0,1.35),(1.9,1.75),(4,2.1),(6.4,2.1),(8.5,d),(10.8,d)]) if t<8.5 else d
    w.lente=(fo,5.0,18); w.pos['fundido']=ss(.15,.9,t); return ms,c,junta(fx,polvo(w,t,A))
# ---------------------------------------------------------------- 2 kaelum y el mapa
def e2(w,t):
    usa(w,'mapa'); a=prog(t,[(10.4,.046),(10.7,.052),(12.55,.29),(13.45,.300),(16.05,.90),(17.25,.99),(17.6,1.)]); par(w,'p_mapa',a=a,c=.10+.55*ss(16.1,17.2,t)); ms,fx=luz_vela(w,t); ms+=[mesa(w),hoja('p_mapa',t)]+atrezo(w); q=guia('mapa',a); al=.0 if (.05<a<.288 or .30<a<.90) else .25; al=.30*(ss(12.5,12.9,t)-ss(13.3,13.6,t))+.4*ss(16.0,16.5,t); p=a3(q[0],q[1],.022)
    k=getattr(e2,'p',p); ms+=pluma_en(p,t,al,(.50,.74,.44),.95)
    c,d=camino(t,[(10.5,(-1.02,.95,.92),(-1.06,.02,-.06),34),(12.5,(-.92,1.12,1.02),(-.98,.02,-.06),36),(13.9,(.05,1.62,1.45),(.18,.0,-.02),40),(15.9,(.52,1.70,1.22),(.45,0,-.03),41),(17.2,(.46,1.05,.42),(.46,0,-.50),38),(18.2,(.46,.94,.28),(.46,0,-.56),37)]); w.lente=(d,2.6,12); w.pos['fundido']=1.
    g=[lambda w_,R,cc,Z:w_.chispa(R,cc,Z,[a3(1650/2560,150/1440,.05)],.55,np.array([1.,.62,.20])*.16*ss(16.2,17.2,t))]; return ms,c,junta(fx,polvo(w,t),g)
# ---------------------------------------------------------------- 3 los 32 trazos
COLS=[hexa(M_['col']) for M_ in DATOS]; COLS[30]=hexa('#ff3b5c')
def e3(w,t):
    usa(w,'trazos'); a=prog(t,[(17.95,.10),(18.15,.16),(20.75,.56),(21.15,.60),(22.55,.985),(23,1.)]); par(w,'p_trazos',a=a,c=.35+.35*ss(20.6,21.3,t)); ms,fx=luz_vela(w,t,1-.45*ss(21.1,22.2,t)); ms+=[mesa(w),hoja('p_trazos',t)]+atrezo(w); pu=[]; F_=[]
    for k in range(32):
        q=k/32*TAU-math.pi/2+math.pi/32; tk=21.15+1.40*k/32; p=np.array([math.cos(q)*560/800,.03,math.sin(q)*560/800]); u=t-tk
        if u>0: c_=COLS[k]; e_=min(1,u*4); h_=.24*sal(0,.7,u)+.015*math.sin(t*3+k); F_.append((p,c_,e_,h_)); pu.append((p+[0,h_*.7,0],.50,c_*.17*e_*(1+3*math.exp(-u*5)),u))
    pu.sort(key=lambda z:z[3]); w.puntos=w.puntos[:3]+[z[:3] for z in pu[:16]]
    def f(w_,R,c,Z):
        for k,(p,c_,e_,h_) in enumerate(F_):
            u=np.linspace(0,1,14); P=p+np.stack([.018*np.sin(u*6+t*4+k)*u,u*h_,.018*np.cos(u*5+t*3+k)*u],1); w_.cinta(R,c,Z,P,.026*(1-u)**.8+.002,c_[None]*(2.2*e_*(1-u))[:,None]); w_.cinta(R,c,Z,P,.009*(1-u)**.8+.001,mix(c_,(1,1,1),.6)[None]*(3.5*e_*(1-u))[:,None]); w_.chispa(R,c,Z,[p+[0,.01,0]],.13,c_*.8*e_)
        n=len(F_)
        if n: g=np.random.default_rng(3); r=g.random((n*9,4)); I=np.arange(n*9)%n; P=np.array([F_[i][0] for i in I]); v=(r[:,0]+t*.55)%1; Q=P+np.stack([(r[:,1]-.5)*.10,v*.55,(r[:,2]-.5)*.10],1); w_.chispa(R,c,Z,Q,.003+.004*r[:,3],np.array([F_[i][1]*F_[i][2] for i in I])*(4*(1-v))[:,None])
    c,d=camino(t,[(17.9,(.0,1.45,.62),(0,0,-.02),42),(19.6,(.25,1.72,.85),(0,0,.0),42),(21.2,(.42,1.35,1.35),(0,.0,.02),40),(23.4,(.30,.62,1.62),(.0,.06,.0),38)]); w.lente=(d,3.2,14); rol=0; return ms,c,junta(fx,polvo(w,t),f)

# ---------------------------------------------------------------- 4 las diez casas
CW=9.905; CH=1.2381; XK=[(512+k*796)/8192*CW-CW/2 for k in range(10)]; ZK=(478/1024-.5)*CH
TK=[23.42,24.50,25.38,26.20,27.02,28.10,29.16,30.02,30.86,31.80]
def ef(w,t,n,p,e=1.): s=Fig(w,DATOS[n-1],t); s.p0=np.asarray(p,float); s.e0=e; return s
def cierra(s): return s.listo(s.p0,0.,s.e0)
def casa_fx(w,t,k,u,p,e=1.):
    """magia de cada casa saliendo del papel. u = segundos desde que nace"""
    if u<=0: return [],[],[]
    N_=(1,4,7,11,13,16,19,22,25,28)[k]; s=ef(w,t,N_,p,e); g=np.random.default_rng(100+k); c=hexa(CASAS_[k][1]); A=min(1,u*2.2)
    if k==0:
        for i in range(9): a=i*2.4; r=.06+.23*g.random(); h_=(.10+.34*g.random())*sal(0,.9,u-.05*i)+.012*math.sin(t*1.6+i); s.ms.append(roca(.026+.036*g.random(),i,2,.32,K=(.42,.34,.26),mat='musgo').mover(R=rot('y',t*.7+i)@rot('x',t*.5+i*2),p=(math.cos(a)*r,h_,math.sin(a)*r)))
        s.humo([(math.cos(a)*.22,.05,math.sin(a)*.22) for a in np.arange(6)*1.05],[.10+.16*min(1,u)]*6,(.30,.22,.15),.40*max(0,1-u*.5),10); s.luz((0,.3,.1),.9,c*.25*A); s.brasas(30,(1,.7,.4),.6,.35,(.002,.004),.3,(0,.02,0),1.5)
    elif k==1:
        f=0
        for i,t0 in enumerate((.02,.34,.62,1.05,1.5)):
            v=u-t0
            if 0<=v<.24: s.rayo((.10*math.sin(i*3),1.25,-.10),(.10*math.cos(i*5),.01,.06*math.sin(i*4)),i,.11,6,.0075,9.*(1-v/.24),hexa('#8fdcff'),24,4); f=max(f,1-v/.24)
        s.humo([(math.cos(a)*.16,.60+.03*math.sin(a*3),math.sin(a)*.10) for a in np.arange(7)*.9],[.24]*7,np.array([.05,.07,.12])*(1+7*f),.75*A,8); s.luz((0,.35,.05),1.5,np.array([.45,.80,1.2])*(.18+2.6*f)); s.halo((0,.02,0),.35,np.array([.4,.75,1.2])*(.1+1.2*f))
    elif k==2:
        a=np.arange(7)*.9; s.fuego(np.stack([np.cos(a)*.15,0*a+.0,np.sin(a)*.12],1),.13*A,2.0,tapa=.2); s.fuego([(0,.0,.02)],.34*sal(0,.6,u),2.4,tapa=.25); s.luz((0,.30,.12),1.7,np.array([1.,.42,.10])*1.15*A); s.halo((0,.16,0),.5,np.array([1.,.38,.08])*.35*A); s.brasas(60,(1,.45,.12),1.0,.3,(.002,.005),.7,(0,.05,0),4.)
    elif k==3:
        if 'aguaP' not in w.mats.n: w.mats.pon('aguaP','pbr',rug=.07,capa=1.,frec=22,bache=.07,emi=.55); w.mats.pon('gotaP','pbr',rug=.05,capa=1.)
        R_=.315*sal(0,.55,u); rr=np.linspace(0,1,46)[:,None]; aa=np.linspace(0,TAU,97)[None]; q=rr*R_; bo=np.clip((1-rr)/.16,0,1); bo=bo*bo*(3-2*bo); H_=bo*(.030+.034*np.cos(q*44-t*10)*np.exp(-q*5.5)+.011*np.sin(aa*5+t*3.2+q*26)+.007*np.sin(aa*9-t*4+q*40)+.17*np.exp(-(q/.040)**2)*abs(math.sin(t*3.4))+.055*np.exp(-((q-.13-.09*math.sin(t*1.9))/.030)**2)*(.55+.45*np.sin(aa*3+t*2)))*A+.002
        G=np.stack(np.broadcast_arrays(np.cos(aa)*q,H_,np.sin(aa)*q),2); e_=np.clip((H_-.045)/.09,0,1); K_=np.stack([.012+.40*e_**1.6,.13+.48*e_**1.3,.21+.52*e_**1.2,0*e_],2)*np.ones_like(G[...,:1]); M_=lamina(G,(1,1,1,0),'aguaP'); M_.K=np.ascontiguousarray(K_.reshape(-1,4),f4); V=M_.I; s.ms.append(M_)
        for i in range(54): a_=g.uniform(0,TAU); v0=g.uniform(.8,2.0); tt=(t*.95+g.random())%1.0; y=v0*tt-2.3*tt*tt; d0=g.uniform(.02,.16); s.ms.append(esfera(r=.0035+.0095*g.random()**2,n=6,m=8,K=(.10,.36,.48,0),mat='gotaP',e=(1,1.25,1)).mover(p=(math.cos(a_)*(d0+.22*tt),y,math.sin(a_)*(d0+.22*tt)))) if y>.02 else None
        s.humo([(math.cos(a_)*.10,.10+.02*math.sin(a_*2),math.sin(a_)*.10) for a_ in np.arange(5)*1.26],[.15]*5,(.20,.33,.40),.34*A,12); s.luz((0,.30,.16),1.4,np.array([.16,.52,1.])*.75*A); s.luz((-.2,.35,-.2),1.,np.array([.3,.6,1.])*.5*A); s.halo((0,.10,0),.42,np.array([.10,.40,.85])*.16*A)
    elif k==4:
        for i in range(9):
            a=i*2.4+.4; L_=(.26+.30*g.random())*sal(0,1.1,u-.04*i); r=.05+.14*g.random(); uu=np.linspace(0,1,18); P=np.stack([np.cos(a)*(r+.12*uu**2)+.03*np.sin(uu*7+i),uu*L_,np.sin(a)*(r+.12*uu**2)+.03*np.cos(uu*6+i)],1); s.ms.append(tubo(P,lambda x:.0095*(1-x)+.0015,n=18,m=7,K=(.10,.30,.06,0),mat='hoja')) if L_>.02 else None
            if L_>.05:
                for q in range(5): j=4+q*3; s.ms.append(hojita(.040*min(1,L_*4),(.12,.42,.07)).mover(R=rot('y',a+q*2.2)@rot('x',.9),p=P[min(j,17)]))
                if i%2==0: s.ms.append(esfera(r=.014,n=8,m=10,K=(1,.75,.35),mat='luz2').mover(p=P[-1])); s.halo(P[-1],.05,(1.,.7,.3))
        s.luz((0,.30,.12),1.2,np.array([.35,.9,.25])*.55*A); s.brasas(40,(.6,1.,.4),.7,.3,(.002,.004),.2,(0,.05,0),2.)
    elif k==5:
        mb='sombraF' if 'sombraF' in w.mats.n else (w.mats.pon('sombraF','sombra','#8a5cff',emi=1.1) or 'sombraF')
        for i in range(11): a=i/11*TAU+.3; uu=np.linspace(0,1,16); L_=(.24+.26*g.random())*sal(0,.8,u-.03*i); s.ms.append(tubo(np.stack([np.cos(a)*(.05+.17*uu)+.03*np.sin(uu*8+t*3+i),L_*uu**1.2,np.sin(a)*(.05+.17*uu)+.03*np.cos(uu*7+t*3+i)],1),lambda x:.028*(1-x)**.8+.001,n=16,m=8,K=(.003,.002,.006,0),mat=mb))
        s.humo([(0,.10,0),(.12,.18,-.05),(-.12,.18,-.05),(0,.32,-.06)],[.30,.26,.26,.28],(.020,.012,.045),.85*A,8); [s.halo((l*.045,.30,.06),.035,np.array([.8,.7,1.4])*3*A) for l in(1,-1)]; s.luz((0,.35,.2),1.,np.array([.40,.25,1.])*.7*A)
    elif k==6:
        for i in range(16): a=i/16*TAU+t*.15; L_=(.75 if i%2 else .55)*sal(0,.5,u); uu=np.linspace(0,1,10); d=np.array([math.cos(a)*.42,.90,math.sin(a)*.42]); P=np.array([math.cos(a)*.10,.02,math.sin(a)*.10])+d[None]*(uu*L_)[:,None]; s.arco(P,.012+.045*uu,(np.array([1.,.72,.28])*.55)[None]*((1-uu)**1.2)[:,None])
        s.halo((0,.05,0),.75,np.array([1.,.70,.26])*.55*A); s.halo((0,.08,0),.18,np.array([1.,.85,.5])*3.*A); s.luz((0,.40,.05),2.2,np.array([1.,.72,.34])*1.7*A)
    elif k==7:
        lu='luzT' if 'luzT' in w.mats.n else (w.mats.pon('luzT','luz',emi=2.4) or 'luzT'); T_=hexa('#7ff0e0'); y=.20*sal(0,.6,u); s.ms.append(aro(.27,.006,K=(*T_,0),mat=lu,n=70,m=7).mover(p=(0,y,0))); s.ms.append(aro(.23,.003,K=(*T_,0),mat=lu,n=70,m=6).mover(p=(0,y,0)))
        for i in range(12): a=i/12*TAU; s.ms.append(caja((.010 if i%3 else .018,.004,.034),(0,0,.25),.001,(*T_,0),lu).mover(R=rot('y',a),p=(0,y,0)))
        for sp,L_,wd in((2.6,.17,.016),(-9.,.23,.009)): s.ms.append(caja((wd,.005,L_),(0,0,L_/2-.02),.001,(*T_,0),lu).mover(R=rot('y',t*sp),p=(0,y+.004,0)))
        s.ms.append(engr(.10,14,(1,.70,.34),.016).mover(R=rot('x',math.pi/2)@rot('z',t*1.3),p=(.10,y*.5,.06))); s.ms.append(engr(.07,10,(1,.70,.34),.016).mover(R=rot('x',math.pi/2)@rot('z',-t*1.8),p=(-.10,y*.55,-.04))); s.halo((0,y,0),.45,T_*.22*A); s.luz((0,y+.15,.05),1.2,T_*.7*A)
    elif k==8:
        y=.24*sal(0,.7,u)+.012*math.sin(t*2); s.ms+=[m_.mover(e=.88,R=rot('y',.35*math.sin(t*1.2)-.2)@rot('x',-.25),p=(0,y,0)) for m_ in craneo()]; [s.ms.append(esfera(r=.013,n=8,m=9,K=(.4,1.,.6),mat='luz').mover(p=rot('y',.35*math.sin(t*1.2)-.2)@rot('x',-.25)@np.array([l*.058,.016,.146])+[0,y,0])) for l in(1,-1)]; s.halo((0,y,.10),.34,np.array([.25,.9,.45])*.30*A); s.luz((.1,y+.05,.36),1.1,np.array([.45,1.,.6])*.65*A); s.humo([(math.cos(a)*.2,.05,math.sin(a)*.16) for a in np.arange(5)*1.26],[.18]*5,(.05,.10,.07),.55*A,9)
    elif k==9:
        ca='metalC' if 'metalC' in w.mats.n else (w.mats.pon('metalC','metal',rug=.4,emi=5.,su=.2) or 'metalC'); cic=.62; v=(u%cic)/cic; an=1.15*(1-v**3) if v<.55 else 1.15*(ss(.62,1.,v)); an=.85*(1-ss(.0,.42,v)**2.2) if v<.42 else .85*ss(.55,1.,v); fl=math.exp(-((v-.42)/.10)**2) if v>.40 else 0; R=rot('z',an*.9)
        s.ms.append(caja((.24,.05,.10),(0,.06,0),.012,(.42,.45,.5,1.),ca)); H_=[caja((.13,.085,.085),(0,.0,0),.012,(.40,.42,.46,.15),ca),tubo([(0,0,0),(.42,.03,0)],.013,n=4,m=8,K=(.18,.09,.05,0),mat='madera')]; pv=np.array([.42,.16,0]); s.ms+=[m_.mover(R=R.T,p=pv+R.T@np.array([-.42,-.025,0])) for m_ in H_]
        f=g.random((80,4)); q=(v-.42)/.58
        if q>0: P=np.stack([(f[:,0]-.5)*1.1*q,.09+(.9*f[:,1]+.2)*q-1.1*q*q,(f[:,2]-.5)*1.1*q],1); s.fx.append(lambda w_,R_,c_,Z:w_.chispa(R_,c_,Z,s.mundo(P),.0025+.004*f[:,3],np.array([1.,.50,.14])*7*(1-q)))
        s.luz((0,.25,.12),1.4,np.array([1.,.45,.13])*(.55+2.6*fl)*A); s.halo((0,.09,0),.30,np.array([1.,.40,.10])*(.25+1.3*fl)*A)
    return cierra(s)
from magos import CASAS as CASAS_
def e4(w,t):
    usa(w,'casas',su=CW,sv=CH); a=0.
    for k in range(10): a=max(a,.1*k+.098*cl((t-(TK[k]-.62))/.95)) if t>TK[k]-.62 else a
    par(w,'p_casas',a=a,c=.18); X=[(23.1,XK[0]-.10),(TK[0]+.25,XK[0]),(TK[1]+.25,XK[1]),(TK[2]+.25,XK[2]),(TK[3]+.25,XK[3]),(TK[4]+.30,XK[4]),(TK[5]+.32,XK[5]),(TK[6]+.28,XK[6]),(TK[7]+.28,XK[7]),(TK[8]+.30,XK[8]),(TK[9]+.35,XK[9]-.02),(33.3,XK[9]+.10)]
    ks=[(q,(x-.40+.10*math.sin(i*1.3),.74+.05*math.sin(i*2.1),1.16),(x+.03,.055,ZK+.10),43) for i,(q,x) in enumerate(X)]; c,d=camino(t,ks); cx=c.p[0]+.42
    ms,fx=luz_vela(w,t,.85,p1=(cx-1.9,0,-.95),p2=(cx+2.2,0,.85),mira=(cx,0,0),e1=1.,e2=1.); ms=[]; fx=[]; q0=[]
    for i in range(9): p=(-5.4+1.35*i,0,-.92-.10*(i%2)); m1,f1,_=vela(w,p,.20+.10*((i*7)%3),.055,t,s=20+i); ms+=m1; fx+=f1
    m_=hoja('p_casas',t,W=CW,H=CH,n=300,m=60,rizo=.6); ms+=[mesa(w),m_]; pu=[]
    for k in range(10):
        if abs(XK[k]-cx)>1.9: continue
        o,f,l=casa_fx(w,t,k,t-TK[k],(XK[k],.014,ZK),1.05); ms+=o; fx+=f; pu+=l
    pu.sort(key=lambda z:abs(z[0][0]-cx)); w.puntos=w.puntos[:3]+pu[:16]; w.lente=(d,4.2,15); return ms,c,junta(fx,polvo(w,t,cen=(cx,.6,0)))

# ---------------------------------------------------------------- gente de tinta (vive en el plano de la hoja)
def monigote(p,s=.16,modo='anda',fase=0.,t=0.,giro=0.,K=(.012,.009,.010),mira=1,col=None,y=.016,arma=None):
    """figura plana: p=(x,z) de los pies en la hoja; s = altura en metros"""
    f=t*5.2+fase; H_=s; L=lambda *q:np.array(q,float); hip=L(0,.47+.012*abs(math.sin(f))); in_=.0
    if modo=='anda': a1,a2=.50*math.sin(f),-.50*math.sin(f); k1,k2=.55*max(0,math.sin(f+1.2)),.55*max(0,math.sin(f+1.2+math.pi)); b1,b2=-.55*math.sin(f),.55*math.sin(f); c1=c2=.35
    elif modo=='flota': a1,a2=.35+.12*math.sin(f*.4),-.25+.10*math.sin(f*.4+1); k1,k2=.35,.55; b1,b2=1.9+.2*math.sin(f*.5),-2.0+.2*math.sin(f*.5+2); c1=c2=.25
    elif modo=='quieto': a1,a2=.10,-.10; k1=k2=0; b1,b2=.25,-.25; c1=c2=.15
    elif modo=='saluda': a1,a2=.10,-.10; k1=k2=0; b1,b2=2.5+.25*math.sin(f*1.4),-.25; c1,c2=.35*math.sin(f*1.4),.15
    elif modo=='trepa': a1,a2=.45+.25*math.sin(f*.7),.45-.25*math.sin(f*.7); k1,k2=.9,.9; b1,b2=2.3+.35*math.sin(f*.7),2.3-.35*math.sin(f*.7); c1=c2=.3
    elif modo=='lucha': a1,a2=.62+.05*math.sin(f),-.55; k1,k2=.75,.15; b1,b2=1.50+.10*math.sin(f*1.7),-1.0+.12*math.sin(f*1.3); c1,c2=.05,.9; in_=.16
    elif modo=='corre': a1,a2=.85*math.sin(f*1.7),-.85*math.sin(f*1.7); k1,k2=1.1*max(0,math.sin(f*1.7+1.2)),1.1*max(0,math.sin(f*1.7+1.2+math.pi)); b1,b2=-1.0*math.sin(f*1.7),1.0*math.sin(f*1.7); c1=c2=1.1; in_=.22
    m=mira; R2=lambda a:L(math.sin(a),-math.cos(a)); cue=hip+L(m*math.sin(in_)*.33,.33); cab=cue+L(m*(.02+in_*.25),.125); seg=[]
    for a,k in((a1,k1),(a2,k2)): r=hip+.235*R2(m*a); q=r+.235*R2(m*(a-k)); seg.append([hip,r,q,q+L(m*.05,.0)])
    for a,k in((b1,c1),(b2,c2)): h_=cue-L(0,.035); r=h_+.165*R2(m*a); q=r+.165*R2(m*(a+k)); seg.append([h_,r,q])
    seg.append([hip,cue]); seg.append([cue,cab]); cg,sg=math.cos(giro),math.sin(giro); o=[]; X=lambda P:np.stack([p[0]+(cg*P[:,0]-sg*P[:,1])*H_,np.full(len(P),y),p[1]-(sg*P[:,0]+cg*P[:,1])*H_],1)
    for q in seg: o.append(tubo(X(np.array(q)),np.array([.030]*len(q))*H_,n=max(4,len(q)*5),m=7,K=(*K,0),mat='tintaP',liso=True).mover(e=(1,.35,1),p=(0,-y*.35+.004,0)))
    o.append(esfera(r=.092*H_,n=10,m=18,K=(*K,0),mat='tintaP',e=(1,.28,1.06)).mover(p=X(cab[None])[0]+[0,.004-y,0]))
    pts=dict(mano=X(np.array(seg[2])[-1:])[0],cab=X(cab[None])[0],pie=X(np.array(seg[0])[-1:])[0],pecho=X(((hip+cue)/2)[None])[0])
    for l in(1,-1):
        if modo in('lucha','flota','quieto','saluda','anda'): e_=cab+L(m*.022+l*.034,.008); o.append(esfera(r=.017*H_,n=6,m=8,K=(*(col if col is not None else (.85,.72,.50)),0),mat='luz2' if col is not None else 'mate',e=(1,.3,.62)).mover(p=X(e_[None])[0]+[0,.030*H_+.004-y,0]))
    for m_ in o: V=m_.V.copy(); V[:,1]+=alto_hoja(V[:,0],V[:,2]); m_.V=V
    for q in pts.values(): q[1]=alto_hoja(q[0],q[2])+.01
    return o,pts
def alto_hoja(x,z,rizo=1.):
    dx=HW/2-np.abs(x); dz=HH/2-np.abs(z); Q=z/HH+.5; S_=x/HW+.5; return .012+(.007*np.sin(x*3.1+1)*np.cos(z*2.7)+.004*np.sin(x*7.3-z*4.1)+.004)+rizo*(.085*np.exp(-np.maximum(dx,0)/.10)*(.6+.4*np.sin(Q*5+1))+.030*np.exp(-np.maximum(dz,0)/.06)*(.5+.5*np.sin(S_*9)))
SX=lambda x:(x/2560-.5)*HW
SZ=lambda y:(y/1440-.5)*HH
def suelo_y(x): return np.interp(x,[60,420,800,1180,1560,1980,2500],[1010,985,1030,1000,1045,1000,1030])
def techo_y(x): return np.interp(x,[980,1300,1640,1960],[420,380,430,395])
def e5(w,t):
    usa(w,'vida'); par(w,'p_vida',a=prog(t,[(32.6,.0),(33.1,.35),(34.9,1.)]),c=.2); ms,fx=luz_vela(w,t); ms+=[mesa(w),hoja('p_vida',t)]+atrezo(w); G=[]; A=lambda i,a:ss(33.2+.12*i,33.6+.12*i,t)
    for i,(x0,v,s,m) in enumerate(((330,38,.150,1),(700,-34,.140,-1),(1340,44,.155,1),(1840,-40,.145,-1),(2380,-30,.140,-1))): x=x0+v*(t-33); G.append(monigote((SX(x),SZ(suelo_y(x)-4)),1.3*s*A(i,0)+1e-3,'anda',i*1.7,t,mira=m)[0])
    G.append(monigote((SX(1130+18*((t-33)*.35)),SZ(900-62*((t-33)*.55))),.19,'trepa',0,t,-.17,mira=1)[0])
    x=1420-46*(t-33); G.append(monigote((SX(x),SZ(techo_y(x)+38)),.185,'anda',2.,t,math.pi,mira=1)[0]) # camina cabeza abajo
    G.append(monigote((SX(640+30*math.sin(t*.5)),SZ(560-14*(t-33))),.205,'flota',1.,t,.5*(t-33)*.55,mira=1)[0]); G.append(monigote((SX(2060+26*math.sin(t*.6)),SZ(640-12*(t-33))),.195,'flota',3.,t,-.45*(t-33)*.5+1.,mira=-1)[0])
    # el que sale caminando del borde y no cae
    x=1640+96*(t-34.2); yb=techo_y(min(x,1955))-4; G.append(monigote((SX(x),SZ(yb-(8*math.sin(t*2.2)+10)*ss(1950,2010,x))),.215,'anda' if x<2060 else 'saluda',.6,t,.10*math.sin(t*1.6)*ss(1950,2050,x),mira=1)[0])
    for g in G: ms+=g
    c,d=camino(t,[(33.0,(-.55,1.30,1.30),(-.50,0,.10),40),(35.2,(-.10,1.22,1.12),(-.05,0,-.05),40),(37.2,(.42,1.02,.62),(.52,0,-.24),38),(39.8,(.72,.86,.28),(.86,0,-.36),36)]); w.lente=(d,3.0,13); return ms,c,junta(fx,polvo(w,t))
# ---------------------------------------------------------------- 6 los dos errores
def tiembla(t,t0,a=.012,k=7.): u=t-t0; return a*math.exp(-u*k)*np.array([math.sin(u*71),math.sin(u*93+1),math.sin(u*83+2)]) if u>0 else np.zeros(3)
def e6(w,t):
    usa(w,'errores',vrug=0.); a=prog(t,[(39.9,0),(40.3,.004),(42.35,.25),(42.86,.299),(43.62,.505),(44.02,.51),(44.2,.62),(45.62,.905),(46.2,1.)]); par(w,'p_errores',a=a,vrug=3.4,c=0.,b=.006); fr=1.05*sua(46.0,49.0,t,2.2); A=1-.30*ss(46.2,49.2,t); ms,fx=luz_vela(w,t,A,luna=1.); X=.66; Zo=.62
    ab=ss(49.0,49.55,t)*(1-.85*math.exp(-((t-50.05)/.07)**2)); ab=max(ab,.055*ss(47.0,48.2,t)*(1+.5*math.sin(t*4))); par(w,'mesa',a=X,b=Zo,c=ab,emi=.42*max(ab,.30*ss(47.,48.,t))+.001); ms+=[mesa(w),hoja('p_errores',t,frente=fr)]+atrezo(w)
    if t<46.3:
        q=guia('errores',a); esc=(40.25<t<42.4) or (42.84<t<43.66) or (44.18<t<45.65); al=0 if esc else .22; al=max(.0,.24*(ss(42.35,42.55,t)-ss(42.7,42.86,t))+.30*(ss(43.62,43.8,t)-ss(43.95,44.2,t))+.5*ss(45.6,46.1,t)); d_=(.42,.80,.36) if t<43.8 else (.30,.86,.40); ms+=pluma_en(a3(q[0],q[1],.024),t,al,d_)
    c,d=camino(t,[(39.8,(-.62,1.05,.98),(-.60,0,-.02),37),(42.4,(-.50,.86,.86),(-.57,0,-.02),36),(43.7,(-.42,.72,.80),(-.56,0,0),35),(44.7,(.36,.62,.95),(.62,0,-.02),36),(46.0,(.62,.50,1.05),(.68,.0,.02),36),(48.2,(.58,.26,1.52),(.68,.12,.35),36),(49.4,(.62,.36,1.42),(.665,.035,.58),33),(51.2,(.65,.40,1.20),(.662,.02,.60),30)])
    c=Cam(c.p+tiembla(t,42.9,.010,1.5)*(t<43.7)+tiembla(t,49.05,.006),c.p+c.f*d,math.degrees(2*math.atan(c.ty))); w.lente=(d,4.0,15); w.puntos=w.puntos[:3]+[((X,.10,Zo+.02),1.5,np.array([1.,.07,.05])*(.95*ab+.10*ss(47.,48.2,t))),((X,.35,Zo+.3),1.3,np.array([1.,.10,.06])*.25*ab)]
    def f(w_,R,cc,Z): w_.chispa(R,cc,Z,[(X,.02,Zo)],.42,np.array([1.,.06,.05])*.35*ab)
    return ms,c,junta(fx,polvo(w,t,A),f)

# ---------------------------------------------------------------- hoja que se rasga
_g=np.random.default_rng(21); _xs=np.linspace(-1.62,1.62,54); _zs=-.10+.16*_xs/1.6+.07*np.sin(_xs*4.1+.6)+np.where(np.arange(54)%2,1,-1)*_g.uniform(.008,.050,54); _zs+=np.where(abs(_xs-.46)<1.2,0,0)
def zr(x): return np.interp(x,_xs,_zs)+.004*np.sin(x*97)+.003*np.sin(x*211+1)
def hoja_r(mat,t,ap,rz=1.1,sep=0.,cae=0.,m=44,n=190,giro=(0.,0.),bajo=0.):
    """dos mitades separadas por la grieta. ap: funcion x -> media abertura (m). sep: cuanto se alejan las mitades"""
    o=[]; x=np.linspace(-HW/2,HW/2,n); zl=zr(x); a=ap(x)
    for s_ in(-1,1):
        v=np.linspace(0,1,m)**.72; Z0=zl[:,None]+(s_*HH/2-zl[:,None])*(1-v[None]); X0=np.repeat(x[:,None],m,1); d=np.abs(Z0-zl[:,None]); dx=np.minimum(X0+HW/2,HW/2-X0); q=np.minimum(1,a*9)[:,None]
        Z=Z0+s_*a[:,None]*np.exp(-d/.16); Y=alto_hoja(X0,Z0)+rz*a[:,None]*np.exp(-d/.085)*(.75+.35*np.sin(X0*23+s_))+.006*q*np.exp(-d/.03)*np.sin(X0*61); X=X0-np.sign(X0)*np.exp(-dx/.03)*(.012+.012*np.sin(Z0*21)); Z=Z+s_*sep*(1+.10*X0)
        if giro[0]: an=giro[0]*s_; Zc=s_*(HH/2+sep); dz=Z-Zc; Y=Y+np.sin(abs(giro[0]))*np.abs(dz)*.9; Z=Zc+dz*math.cos(giro[0])
        Y=Y-bajo; uv=np.stack([X0/HW+.5,Z0/HH+.5],2).reshape(-1,2); en=np.exp(-d/.028)*q; G=np.stack([X,Y,Z],2); G=G if s_<0 else G[:,::-1]; uv=uv if s_<0 else uv.reshape(n,m,2)[:,::-1].reshape(-1,2); en=en if s_<0 else en[:,::-1]; o.append(lamina(G,(1,1,1,0),mat,uv=uv,energia=en))
    return o
def luz_grieta(w,ap,c,y=.004,f=1.,n=150):
    """tira de luz bajo la grieta + haces que suben"""
    x=np.linspace(-HW/2+.02,HW/2-.02,n); a=ap(x); z=zr(x); ok=a>.0015; G=np.stack([np.stack([x,0*x+y,z-a*1.25],1),np.stack([x,0*x+y,z],1),np.stack([x,0*x+y,z+a*1.25],1)],1); M_=lamina(G,(*c,0),'luz2'); M_.mat='luzR'
    if 'luzR' not in w.mats.n: w.mats.pon('luzR','luz',emi=2.6)
    P=np.stack([x,0*x+.03,z],1)[::6]; A_=a[::6]
    def fx(w_,R,cc,Z): 
        w_.chispa(R,cc,Z,P,np.maximum(.02,A_*4+.05),np.asarray(c)[None]*(.16*f*np.minimum(1,A_*30))[:,None])
        for k in range(len(P)):
            if A_[k]>.006: h_=min(1.1,A_[k]*14)*(.6+.4*math.sin(k*2.3+E_T[0]*2.1)); u=np.linspace(0,1,8); w_.cinta(R,cc,Z,P[k]+np.stack([0*u+.03*math.sin(k)*u,u*h_,0*u],1),.02+.07*u,(np.asarray(c)*.075*f)[None]*((1-u)**1.5)[:,None])
    return ([M_] if ok.any() else []),fx,P,A_
E_T=[0.]
ICO=[(1265,480),(1640,345),(2050,360),(1010,1150),(1275,975),(2125,690),(1650,1050),(1500,650),(2040,1000),(1850,880)]
def cielo_mapa(k): x,y=ICO[k]; return np.array([SX(x),.016,SZ(y)])
PEL=[(1650,900,.0,4,1),(1330,640,.62,2,5),(2060,860,1.22,8,10),(1650,900,1.80,4,1),(1420,1120,.35,13,7)]
def pelea(w,t,x,y,t0,n1,n2,s=.25,cada=None):
    """dos magos de tinta que chocan en t0"""
    ms=[];fx=[];pu=[]; u=t-t0; c1,c2=[COLS[n-1] for n in(n1,n2)]; X,Z=SX(x),SZ(y); d=.21*s/.25*(1-.52*ss(-.45,-.02,u)+.62*ss(.0,.35,u)*(1 if u>0 else 0)); 
    m1,p1=monigote((X-d,Z),s,'lucha',0.,t,-.12*ss(0,.2,u)*(u>0),mira=1,col=c1); m2,p2=monigote((X+d,Z),s,'lucha',2.,t,.12*ss(0,.2,u)*(u>0),mira=-1,col=c2); ms+=m1+m2; q=np.array([X,.05,Z-.27*s])
    ca=.35+.65*ss(-1.2,-.1,u); fx.append(lambda w_,R,c,Z_:w_.chispa(R,c,Z_,[p1['mano'],p2['mano']],.085*s/.25,np.stack([c1,c2])*1.5*ca)); f=math.exp(-u*5.5) if u>=0 else 0
    if u>=0 and f>.01:
        g=np.random.default_rng(int(t0*100)); a=g.uniform(0,TAU,46); r=(.05+1.1*u*g.uniform(.3,1,46)); P=q+np.stack([np.cos(a)*r,.02+.5*u*g.random(46)-.6*u*u,np.sin(a)*r],1); K=np.where((g.random(46)<.5)[:,None],c1,c2); an=np.linspace(0,TAU,60); rr=.06+1.3*u
        def h(w_,R,c,Z_): w_.chispa(R,c,Z_,[q],.30,(c1+c2)*1.3*f); w_.chispa(R,c,Z_,[q],.11,np.ones(3)*9*f); w_.chispa(R,c,Z_,P,.006,K*9*f); w_.cinta(R,c,Z_,q+np.stack([np.cos(an)*rr,0*an,np.sin(an)*rr],1),.030*(1-min(1,u*1.2))+.002,((c1+c2)*.9*f)[None])
        fx.append(h)
    pu=[(p1['mano']+[0,.08,0],.45,c1*.35*ca),(p2['mano']+[0,.08,0],.45,c2*.35*ca),(q+[0,.18,0],1.0,(c1+c2)*.50*f)]; return ms,fx,pu
def e7(w,t):
    E_T[0]=t; usa(w,'mapa'); par(w,'p_mapa',a=1.,c=.25,d=0.); A=1-.35*ss(51.4,53.,t); ms,fx=luz_vela(w,t,A); ms+=[mesa(w)]+atrezo(w); pu=[]
    ab=.55*ss(57.72,58.35,t)+.45*ss(58.9,59.7,t); ce=ss(60.6,61.55,t)*.62; ro=ss(61.72,62.25,t); k_=ab*(1-ce*(1-ro))*(1+.75*ro); an=.35+.55*ab+.35*ro; ap=lambda x:.082*k_*np.exp(-((x-.46)/an)**2)*(.55+.45*np.abs(np.sin(x*13+1)))
    if ab>0: ms+=hoja_r('p_mapa',t,ap,1.2); par(w,'p_mapa',d=2.2); lm,lf,_,_=luz_grieta(w,ap,(1.,.50,.20),f=k_); ms+=lm; fx.append(lf); pu+=[((x,.10,float(zr(x))),.9,np.array([1.,.46,.18])*.26*k_*math.exp(-((x-.46)/an)**2)) for x in(-.2,.15,.46,.8,1.1)]
    else: ms.append(hoja('p_mapa',t))
    # la magia crece mas que el papel
    for k in range(10):
        u=t-(51.35+.24*k); fin=1-ss(55.0,55.5,t); e_=(.42+.42*ss(0,3.6,u))*fin
        if u>0 and fin>.02: o,f,l=casa_fx(w,t,k,u,cielo_mapa(k),e_); ms+=o; fx+=f; pu+=[(p_,r_,c_*.8*fin) for p_,r_,c_ in l]
    for x,y,dt,n1,n2 in PEL:
        t0=55.62+dt
        if t>54.9 and abs(t-t0)<1.3 and t<58.6 and not(dt==0 and t>56.6) and not(dt==1.8 and t<56.6): o,f,l=pelea(w,t,x,y,t0,n1,n2,.27); ms+=o; fx+=f; pu+=l
    # puntadas
    if t>60.4:
        for i in range(10):
            x=.02+.098*i; u=t-(60.5+.10*i); v=t-(61.70+.045*abs(i-4.5))
            if u<0: continue
            z=float(zr(x)); a=float(ap(np.array([x]))[0]); A_=np.array([x-.012,alto_hoja(x,z-.07)+.004,z-.060-a]); B_=np.array([x+.026,alto_hoja(x,z+.07)+.004,z+.060+a]); q=cl(u/.10); uu=np.linspace(0,1,12)[:,None]
            if v<0: P=A_+(B_-A_)*uu*q+np.array([0,1,0])*(.018+a*.7)*np.sin(uu*np.pi); ms.append(tubo(P,.0042,n=12,m=6,K=(.80,.76,.70,0),mat='paño'))
            else:
                for (Q,s_) in((A_,1),(B_,-1)): P=Q+(B_-A_)*s_*uu*.42*(1-.5*min(1,v*3))+np.stack([.02*np.sin(uu[:,0]*9+v*20+i),uu[:,0]*(.16*math.exp(-v*3)*abs(math.cos(v*16))+.02),0*uu[:,0]],1); ms.append(tubo(P,.0040,n=12,m=6,K=(.80,.76,.70,0),mat='paño'))
        i=int(cl((t-60.5)/.10,0,9)); x=.02+.098*i; f_=(t-60.5)/.10%1; z=float(zr(x)); al=ss(61.5,61.8,t); q=np.array([x+.03,.05+.10*abs(math.sin(f_*math.pi))+1.2*al,z+.06-.12*f_]); d=nor([.25,.62,.74]); ms.append(tubo([q,q+d*.20,q+d*.36],[.0008,.0062,.0070],n=10,m=8,K=(.86,.90,1.,0),mat='acero')); ms.append(aro(.013,.0035,K=(.86,.90,1.,0),mat='acero',n=18,plano='xy').mover(e=(.6,1.4,1),R=hacia(d),p=q+d*.375))
    pu.sort(key=lambda z:-float(np.sum(z[2]))); w.puntos=w.puntos[:3]+pu[:17]; sh=sum(tiembla(t,55.62+dt,.012,7) for _,_,dt,_,_ in PEL)+tiembla(t,57.75,.018,3.)+tiembla(t,61.78,.014,4.)
    c,d=camino(t,[(51.2,(1.35,1.25,1.95),(.36,.06,.0),40),(53.2,(.72,1.02,1.80),(.40,.10,-.04),41),(55.1,(.30,.84,1.55),(.42,.05,.02),39),(56.4,(.36,.80,1.30),(.40,.02,.08),38),(57.8,(.62,.78,1.18),(.46,.02,.05),38),(59.8,(.10,.60,1.02),(.50,.0,-.03),38),(61.2,(.12,.46,.78),(.46,.02,-.03),36),(62.6,(.26,.62,.92),(.48,.0,-.03),38)]); c=Cam(c.p+sh,c.p+sh+c.f*d,math.degrees(2*math.atan(c.ty))); w.lente=(d,3.2,14); return ms,c,junta(fx,polvo(w,t,A))
# ---------------------------------------------------------------- 8 el decreto y el lacre
def e8(w,t):
    EMB(w)
    usa(w,'decreto'); a=prog(t,[(62.5,.0),(62.75,.05),(67.3,.595),(67.9,.70),(69.02,.79),(69.12,.80),(70.1,.975),(70.4,1.)]); par(w,'p_decreto',a=a,c=.15+.55*ss(69.2,70.,t)); ms,fx=luz_vela(w,t,.95,p1=(-2.05,0,-.55)); ms+=[mesa(w),hoja('p_decreto',t)]+atrezo(w); X,Z=SX(2010),SZ(1190); y0=float(alto_hoja(X,Z))
    ta=69.16
    if t<67.95: # la pluma recorre los renglones
        ren=[(520,330,.10,.17,1010),(520,455,.17,.255,1010)]+[(230,455+118*k,.17+.085*k,.255+.085*k,1240) for k in range(1,5)]+[(1560,985,.60,.70,420)]; q=None
        for x0,y,a0,a1,L_ in ren:
            if a<a1 or (x0==1560): u=cl((a-a0)/(a1-a0)); q=(x0+L_*u,y-18+16*math.sin(u*150)); break
        if a<.10: q=(350,330)
        al=.018 if .06<a<.70 else .15; p=a3(q[0]/2560,q[1]/1440,.0); p[1]=float(alto_hoja(p[0],p[2])); k=e8.__dict__.setdefault('p',[None,0]); ms+=pluma_en(p,t,al*.4+.35*ss(67.75,68.0,t),(.36,.80,.44),1.0)
    ra=.158*sal(67.55,68.85,t,2.2)
    if ra>.004:
        W_=torno([(.0,.020),(.080,.021),(.118,.024),(.140,.022),(.158,.010),(.160,.0)],72,(.36,.012,.018,0),'lacreR',onda=lambda u,a:1+.075*u*np.sin(a*3+1)+.05*u*np.sin(a*7+2)+.03*u*np.sin(a*13)); e_=ra/.158; pr=ss(ta-.02,ta+.05,t); ms.append(W_.mover(e=(e_*(1+.06*pr),(.75+.6*(1-e_))*(1-.18*pr),e_*(1+.06*pr)),p=(X,y0,Z)))
        for i in range(5): t0=67.45+.24*i; v=t-t0; y=1.1-4.9*v*v; ms.append(esfera(r=.017,n=10,m=12,K=(.36,.012,.018,0),mat='lacreR',e=(.85,1.35,.85)).mover(p=(X+.01*math.sin(i*4),y,Z+.01*math.cos(i*3)))) if v>0 and y>.03 else None
        if t>ta: ms+=[m_.mover(e=(.092,.092,.10),R=rot('x',-math.pi/2)@rot('z',.10),p=(X,y0+.0225,Z)) for m_ in EMB(w)]
    y=y0+.030+.85*(1-ent(68.55,ta,t,2.6))+.95*sua(ta+.42,ta+1.25,t,2.) if t<ta+2 else 9
    if t>68.4 and y<2.:
        R=rot('z',.05*(y>.1))@rot('y',.4); se=[torno([(.0,0),(.118,.0),(.122,.012),(.118,.045),(.060,.062),(.034,.085),(.030,.12)],48,(1,.70,.32,0),'oroL'),torno([(.030,.115),(.044,.15),(.050,.24),(.040,.31),(.026,.335),(.042,.37),(.036,.41),(.0,.42)],36,(*hexa('#5a2414'),0),'lomo'),aro(.040,.008,K=(1,.70,.32,0),mat='oroL',n=30).mover(p=(0,.135,0))]; ms+=[m_.mover(R=R,p=(X+.25*ss(ta+.5,ta+1.3,t),y,Z)) for m_ in se]
    f=math.exp(-(t-ta)*4.5) if t>=ta else 0; w.puntos+= [((X,.22,Z+.12),.8,np.array([1.,.62,.30])*(.45*ss(ta+.4,ta+.9,t)+1.2*f)),((SX(870),.35,SZ(1200)),1.4,np.array([1.,.68,.30])*(.55*ss(ta,ta+.5,t)))]
    def h(w_,R,cc,Zb):
        if f>.02: g=np.random.default_rng(5); q=g.random((40,3)); r_=.13+(t-ta)*1.1*q[:,0]; an=q[:,1]*TAU; w_.chispa(R,cc,Zb,np.stack([X+np.cos(an)*r_,y0+.02+.5*(t-ta)*q[:,2]-.8*(t-ta)**2,Z+np.sin(an)*r_],1),.0045,np.array([1.,.6,.25])*7*f)
        x_=np.linspace(SX(270),SX(1480),12); k_=ss(ta,ta+.35,t); w_.chispa(R,cc,Zb,np.stack([x_,0*x_+.05,0*x_+SZ(1215)],1),.20,np.array([1.,.62,.20])*.10*k_*(1+4*f))
    sh=tiembla(t,ta,.022,6.); c,d=camino(t,[(62.5,(-.95,.78,.30),(-.88,0,-.42),38),(64.8,(-.30,.86,.52),(-.40,0,-.24),40),(67.2,(.30,.92,.85),(.20,0,.05),41),(68.3,(.34,1.02,1.88),(.10,.03,.34),44),(69.3,(.12,1.06,2.12),(-.09,.03,.36),46),(70.9,(.02,.93,2.0),(-.11,.0,.40),46)]); c=Cam(c.p+sh,c.p+sh+c.f*d,math.degrees(2*math.atan(c.ty))); w.lente=(d,2.8,13); return ms,c,junta(fx,polvo(w,t),h)
_EMB=[]
def EMB(w):
    if 'lacreR' not in w.mats.n: w.mats.pon('lacreR','pbr',rug=.26,capa=.8,frec=6,bache=.03,wrap=.25)
    if not _EMB: import logo3d as L3; o=L3.mallas_emblema(h=.10,mat='lacreR',K=(.62,.045,.045)); ms=[m for m,_ in o['marcas']]+o['aro']+o['pluma']+o['ojo']; [setattr(m,'mat','lacreR') for m in ms]; _EMB.extend(ms)
    return _EMB
