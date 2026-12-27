"""Las laminas de la pelicula, dibujadas a pluma."""
import sys; sys.path[:0]=['/orion/juego/film','/orion/juego/datos','/orion/juego/logo']
from tinta import *
from magos import M,CASAS
from sellos import SELLOS
D_='/orion/juego/film/tex/'
pt=lambda *p:np.array(p,float)
def el(cx,cy,rx,ry=None,a0=0,a1=360,n=60): a=np.radians(np.linspace(a0,a1,n)); return np.stack([cx+rx*np.cos(a),cy+(ry or rx)*np.sin(a)],1)
def hexa_(c): c=c.lstrip('#'); return tuple(int(c[i:i+2],16)/255 for i in(0,2,4))
def monte(h,x,y,s,t,g,nieve=True):
    a,b=t; dx=g.uniform(-.1,.1)*s; L=suave(pt((x-s*.95,y),(x-s*.55,y-s*.42),(x-s*.28,y-s*.70),(x+dx,y-s*1.25)),30); R=suave(pt((x+dx,y-s*1.25),(x+s*.22,y-s*.80),(x+s*.50,y-s*.50),(x+s*.98,y)),30); h.trazo(np.concatenate([L,R[1:]]),s*.050,(a,mix_(a,b,.5)),guia=True); som=Polygon(np.concatenate([R,pt((x+s*.35,y),(x+s*.05,y-s*.30),(x+s*.12,y-s*.62),(x-s*.02,y-s*.80))])).buffer(0); h.rayado(som,62,s*.075,s*.020,(mix_(a,b,.5),b),tem=.5); h.aguada(Polygon(np.concatenate([L,R])).buffer(0),(.42,.30,.20),.30,(mix_(a,b,.4),b)); h.aguada(som,(.22,.15,.14),.40,(mix_(a,b,.5),b))
def mix_(a,b,u): return a+(b-a)*u
def arbol(h,x,y,s,t,g,col=(.20,.30,.10)):
    C=suave(el(x,y-s*.75,s*.46,s*.52,0,340,9)+g.standard_normal((9,2))*s*.06,40,True); h.trazo(pt((x-s*.05,y),(x-s*.04,y-s*.35)),s*.06,(t[0],mix_(*t,.2))); h.trazo(pt((x+s*.06,y),(x+s*.05,y-s*.35)),s*.06,(t[0],mix_(*t,.2))); h.trazo(C,s*.050,(mix_(*t,.2),mix_(*t,.7))); p=Polygon(C).buffer(0); h.aguada(p,col,.55,(mix_(*t,.3),t[1])); h.rayado(p.intersection(affinity.translate(p,s*.20,s*.14)),35,s*.10,s*.022,(mix_(*t,.6),t[1]),tem=.4)
def torre(h,x,y,w,al,t,techo='cono',vent=2,col=(.46,.34,.22),oro=False):
    a,b=t; m=lambda u:mix_(a,b,u); r=box(x-w/2,y-al,x+w/2,y); h.trazo(pt((x-w/2,y),(x-w/2,y-al)),w*.10,(a,m(.3)),guia=True); h.trazo(pt((x+w/2,y-al),(x+w/2,y)),w*.12,(m(.2),m(.5))); h.trazo(pt((x-w*.62,y-al),(x+w*.62,y-al)),w*.09,(m(.3),m(.5))); h.aguada(r,col,.35,(m(.3),b)); h.rayado(box(x+w*.05,y-al,x+w/2,y),80,w*.16,w*.035,(m(.5),b),tem=.3)
    if techo=='cono': T=Polygon([(x-w*.72,y-al),(x+w*.72,y-al),(x,y-al-w*1.35)]); h.trazo(pt((x-w*.72,y-al),(x,y-al-w*1.35),(x+w*.72,y-al)),w*.10,(m(.4),m(.7)),guia=True); h.aguada(T,(.42,.10,.07),.60,(m(.5),b)); h.rayado(Polygon([(x,y-al),(x+w*.72,y-al),(x,y-al-w*1.35)]),60,w*.15,w*.035,(m(.6),b),tem=.3)
    elif techo=='alm':
        for k in range(4): q=x-w*.62+w*1.24*(k+.5)/4; h.trazo(pt((q-w*.10,y-al),(q-w*.10,y-al-w*.22),(q+w*.10,y-al-w*.22),(q+w*.10,y-al)),w*.07,(m(.5),m(.7)))
    for k in range(vent): q=y-al*(.30+.42*k); h.lleno(Polygon(np.concatenate([el(x,q,w*.09,w*.11,180,360,12),pt((x+w*.09,q+w*.18),(x-w*.09,q+w*.18))])),m(.8),NEGRO,.9)
def ola(h,x,y,s,t): h.trazo(suave(pt((x-s,y),(x-s*.5,y-s*.35),(x,y),(x+s*.5,y-s*.35),(x+s,y)),18),s*.10,t,(.10,.17,.26),.75,tem=.5)
def rosa(h,x,y,r,t):
    a,b=t; m=lambda u:mix_(a,b,u); h.trazo(el(x,y,r*.98),r*.022,(a,m(.4))); h.trazo(el(x,y,r*.88),r*.012,(m(.1),m(.4)))
    for k in range(8):
        q=k*math.pi/4; L=r*(1.12 if k%2==0 else .70); d=np.array([math.sin(q),-math.cos(q)]); n=np.array([-d[1],d[0]]); c=np.array([x,y]); p1=Polygon([c,c+d*L*.26+n*r*.10,c+d*L]).buffer(0); p2=Polygon([c,c+d*L*.26-n*r*.10,c+d*L]).buffer(0); T=m(.4+.05*k); h.lleno(p1,T,NEGRO,.92); (h.lleno(p2,T,oro=True) if k%2==0 else None); h.trazo(np.array([c,c+d*L*.26-n*r*.10,c+d*L,c+d*L*.26+n*r*.10,c]),r*.018,(T,T+.03),tem=0)
def marco_(h,x0,y0,x1,y1,t,paso=36):
    a,b=t; q=lambda k:pt((x0+k,y0+k),(x1-k,y0+k),(x1-k,y1-k),(x0+k,y1-k),(x0+k,y0+k)); h.trazo(q(0),5,(a,b),tem=1.2); h.trazo(q(20),2.4,(a,b),tem=1.)
    per=[(x,y0,x,y0+20) for x in np.arange(x0+20,x1-20,paso)]+[(x1-20,y,x1,y) for y in np.arange(y0+20,y1-20,paso)]+[(x,y1-20,x,y1) for x in np.arange(x1-20,x0+20,-paso)]+[(x0,y,x0+20,y) for y in np.arange(y1-20,y0+20,-paso)]
    for k,(p,q_,r,s_) in enumerate(per):
        T=mix_(a,b,k/len(per)); h.trazo(pt((p,q_),(r,s_)),2.2,(T,T+.01),tem=0)
        if k%2: w_=(paso,20) if (p==r) else (20,paso); h.lleno(box(min(p,r),min(q_,s_),min(p,r)+(paso if p==r else 20),min(q_,s_)+(20 if p==r else paso)).intersection(box(x0,y0,x1,y1)),T,SEPIA,.75)
def mancha(cx,cy,r,g,n=70):
    a=np.linspace(0,2*math.pi,n,endpoint=False); q=1+.10*np.sin(a*3+1)+.07*np.sin(a*7+2); 
    for k in range(15): c=g.uniform(0,2*math.pi); d=np.angle(np.exp(1j*(a-c))); q+=g.uniform(.10,.75)*np.exp(-(d/.055)**2)
    P=[Polygon(np.stack([cx+r*q*np.cos(a),cy+r*q*np.sin(a)],1)).buffer(0).buffer(4).buffer(-4)]
    for k in range(34): c=g.uniform(0,2*math.pi); d=r*g.uniform(1.35,3.1); s=r*g.uniform(.02,.10); P.append(affinity.rotate(affinity.scale(Point(cx+d*math.cos(c),cy+d*math.sin(c)).buffer(s),1.7,1),math.degrees(c)))
    return unary_union(P)
def kaelum(h,x,y,s,t):
    """retrato: tunica negra, barba, halo de 32 marcas, pluma en la mano"""
    a,b=t; m=lambda u:mix_(a,b,u); tun=Polygon(np.concatenate([suave(pt((x-.10*s,y-.33*s),(x-.24*s,y-.20*s),(x-.30*s,y+.15*s),(x-.40*s,y+.62*s)),30),suave(pt((x-.40*s,y+.62*s),(x-.1*s,y+.67*s),(x+.15*s,y+.65*s),(x+.40*s,y+.61*s)),20),suave(pt((x+.40*s,y+.61*s),(x+.30*s,y+.15*s),(x+.24*s,y-.20*s),(x+.10*s,y-.33*s)),30)])).buffer(0)
    # manga con la mano que escribe
    man=Polygon(np.concatenate([suave(pt((x+.14*s,y-.24*s),(x+.36*s,y-.10*s),(x+.60*s,y-.13*s)),20),suave(pt((x+.66*s,y+.10*s),(x+.42*s,y+.13*s),(x+.18*s,y+.08*s)),20)])).buffer(0)
    h.trazo(np.asarray(tun.exterior.coords),6,(a,m(.35)),guia=True); h.trazo(np.asarray(man.exterior.coords),5,(m(.25),m(.42)),guia=True)
    U=unary_union([tun,man]); h.lleno(tun,(m(.18),m(.62),'x'),NEGRO,.93); h.lleno(man,(m(.40),m(.66),'x'),NEGRO,.95)
    for k in range(9): u=(k-4)/4; P=suave(pt((x+u*.07*s,y-.20*s),(x+u*.16*s,y+.10*s),(x+u*.24*s+.02*s*math.sin(k*2),y+.36*s),(x+u*.33*s,y+.60*s)),30); h.trazo(P,3.6,(m(.55+.02*k),m(.75+.02*k)),oro=True,tem=2)
    for k in range(4): P=suave(pt((x+(.24+.05*k)*s,y-(.13-.05*k)*s),(x+(.42+.02*k)*s,y-(.03-.04*k)*s),(x+.62*s,y-(.08-.055*k)*s)),20); h.trazo(P,3.,(m(.70),m(.82)),oro=True)
    ca=Point(x,y-.46*s).buffer(.150*s,40); h.trazo(np.asarray(ca.exterior.coords),5,(m(.30),m(.45)),guia=True); oj=[affinity.rotate(affinity.scale(Point(x+l*.060*s,y-.475*s).buffer(.033*s,20),1,.50),l*-14) for l in(1,-1)]; h.lleno(ca.difference(unary_union(oj)),(m(.42),m(.58),'x'),NEGRO,.95)
    g=np.random.default_rng(3); B=Polygon(np.concatenate([suave(pt((x-.125*s,y-.42*s),(x-.15*s,y-.24*s),(x-.08*s,y-.02*s),(x+.01*s,y+.12*s)),24),suave(pt((x+.01*s,y+.12*s),(x+.10*s,y-.04*s),(x+.15*s,y-.24*s),(x+.125*s,y-.42*s)),24),suave(pt((x+.125*s,y-.42*s),(x,y-.375*s),(x-.125*s,y-.42*s)),12)])).buffer(0); h.lleno(B,(m(.5),m(.66),'x'),(.80,.70,.52),1.)
    for k in range(38): u=g.uniform(-1,1); P=suave(pt((x+u*.12*s,y-.40*s+.03*s*abs(u)),(x+u*.125*s+g.normal()*.01*s,y-.25*s),(x+u*.07*s+g.normal()*.01*s,y-.10*s*(1+abs(u))),(x+u*.03*s,y+.10*s*(1-1.5*abs(u)))),22); h.trazo(P,2.6,(m(.62),m(.80)),SEPIA,.75,tem=.8)
    for k in range(32): q=(k+.5)/32*2*math.pi-math.pi/2; r0,r1=.225*s,(.262+.018*(k%2))*s; T=m(.62+.36*k/32); h.trazo(pt((x+r0*math.cos(q),y-.46*s+r0*math.sin(q)),(x+r1*math.cos(q),y-.46*s+r1*math.sin(q))),6.,(T,T+.008),oro=True,tem=0,pl=False)
    h.trazo(el(x,y-.46*s,.205*s,None,-90,270),3.4,(m(.60),m(.95)),oro=True,tem=.6)
    c=np.array([x+.665*s,y-.02*s]); h.lleno(Point(*c).buffer(.040*s),m(.62),NEGRO,.95); [h.trazo(pt(c,c+[.055*s*math.cos(q),.055*s*math.sin(q)]),7,(m(.62),m(.66)),NEGRO,tem=.5) for q in(-.5,.1,.7,1.3)]
    p0=c+[.045*s,.10*s]; p1=c+[-.04*s,-.42*s]; ej=suave(pt(p0,c+[0,-.05*s],p1),24); h.trazo(ej,4,(m(.66),m(.78)),NEGRO,guia=True)
    n=np.array([1,.10]); PL=[]; 
    for l,w_ in((1,.075),(-1,.052)): u=np.linspace(.42,1,20); e_=np.stack([np.interp(u,np.linspace(0,1,len(ej)),ej[:,i]) for i in(0,1)],1); o=e_+l*n*(w_*s*np.sin(np.pi*np.clip((u-.42)/.58,0,1)**.7))[:,None]; h.trazo(o,3.4,(m(.74),m(.86)),NEGRO); [h.trazo(pt(e_[i],o[min(19,i+2)]),1.8,(m(.78),m(.90)),SEPIA,.8,tem=.4) for i in range(1,19)]
def costa(cx,cy,rx,ry,sem=4,n=220):
    g=np.random.default_rng(sem); a=np.linspace(0,2*math.pi,n,endpoint=False); q=np.ones(n)
    for f,am in((2,.07),(3,.09),(5,.06),(8,.040),(13,.026),(21,.017),(34,.010)): q+=am*np.sin(a*f+g.uniform(0,6.3))
    return np.stack([cx+rx*q*np.cos(a),cy+ry*q*np.sin(a)],1)
def h1():
    h=Hoja(2560,1440,1); g=np.random.default_rng(2); cx,cy=1650,740
    h.lleno(mancha(cx,cy,42,g),(.0,.04,'r',(cx,cy)),NEGRO,.96)
    kaelum(h,430,760,820,(.05,.29)); h.texto(430,1352,'KAELUM',58,'IMFeDPsc28P.ttf',NEGRO,(.25,.29),esp=9)
    C=costa(1650,742,655,470); T0=.30; h.trazo(np.concatenate([C,C[:3]]),6.5,(T0,.52),guia=True); isla=Polygon(C).buffer(0); 
    for k,d in enumerate((13,26,41)): r=isla.buffer(d); h.trazo(np.asarray(max(r.geoms,key=lambda v:v.area).exterior.coords if hasattr(r,'geoms') else r.exterior.coords),2.6-.5*k,(T0+.05,.56),(.10,.17,.26),.62-.12*k)
    ma=box(850,60,2500,1392); h.aguada(ma.difference(isla),(.14,.30,.36),.40,(.42,.72),(1650,740),borde=.15,difu=6); h.aguada(isla.buffer(46).difference(isla.buffer(-4)),(.07,.20,.28),.45,(.40,.62)); h.aguada(isla,(.60,.46,.22),.22,(.42,.62),(1650,740)); marco_(h,850,60,2500,1392,(.50,.80))
    for i in((1015,330,62),(2310,560,54),(1050,820,40),(2330,960,60)): P=Polygon(costa(i[0],i[1],i[2],i[2]*.62,int(i[0]))).buffer(0); h.trazo(np.asarray(P.exterior.coords),4.5,(.50,.56)); h.aguada(P.buffer(14).difference(P),(.07,.20,.28),.4,(.5,.6)); h.aguada(P,(.60,.46,.22),.3,(.5,.6))
    for k in range(64):
        x,y=g.uniform(890,2460),g.uniform(100,1350)
        if isla.buffer(62).contains(Point(x,y)): continue
        ola(h,x,y,g.uniform(12,20),(mix_(.50,.80,g.random()),)*2)
    # rio y caminos
    R=suave(pt((1300,520),(1350,590),(1330,650),(1400,760),(1370,850),(1430,930),(1410,1030),(1450,1130),(1440,1215)),90); h.trazo(R,[3,5,8,11],(.55,.68),(.10,.20,.30),.85); h.trazo(R+[9,3],[2,4,6,9],(.55,.68),(.10,.20,.30),.6)
    for Q in(((1650,740),(1520,640),(1400,560)),((1650,740),(1800,640),(2010,520)),((1650,740),(1660,900),(1650,1060)),((1650,740),(1850,790),(2060,760)),((1650,740),(1500,830),(1330,930)),((1650,740),(1840,900),(2030,1000))): L=densa(suave(np.array(Q,float),60),17); [h.trazo(L[i:i+2],3.6,(mix_(.62,.80,i/len(L)),)*2,(.30,.12,.06),.8,tem=.5) for i in range(1,len(L)-1,2)]
    # Tierra
    for k,(x,y,s) in enumerate(((1165,470,62),(1265,430,84),(1370,455,70),(1215,540,74),(1320,535,60),(1110,555,50),(1420,520,46))): monte(h,x,y,s,(.52+.012*k,.60+.012*k),g)
    # Tormenta: nube y rayo
    N=unary_union([Point(1640+dx,318+dy).buffer(r) for dx,dy,r in((-62,6,34),(-22,-16,44),(30,-10,46),(74,8,32),(4,14,40))]); h.trazo(np.asarray(N.exterior.coords),5,(.58,.64),guia=True); h.aguada(N,(.12,.14,.24),.62,(.60,.68)); h.rayado(N.intersection(affinity.translate(N,14,22)),20,9,2,(.62,.68),tem=.5); Z=Polygon([(1650,358),(1618,420),(1642,420),(1622,478),(1684,402),(1658,402),(1680,358)]); h.lleno(Z,.68,oro=True); h.trazo(np.asarray(Z.exterior.coords),3,(.66,.68),tem=0); [h.trazo(pt((x,365),(x-10,408)),2.6,(.68,.70),(.10,.17,.30),.8,tem=0) for x in(1575,1590,1712,1728)]
    # Brasa: volcan
    V=pt((1925,520),(1985,420),(2022,335),(2050,352),(2075,330),(2110,418),(2180,520)); h.trazo(suave(V,60),6,(.60,.67),guia=True); vp=Polygon(V).buffer(0); h.aguada(vp,(.36,.12,.08),.5,(.62,.70)); h.rayado(Polygon([(2055,350),(2075,330),(2110,418),(2180,520),(2070,520)]),64,10,2.4,(.64,.71),tem=.5); [h.trazo(suave(pt((2040+dx,350),(2030+dx*1.4,400),(2045+dx*2.2,450),(2030+dx*3,505)),20),7,(.68,.74),(.75,.16,.03),.95) for dx in(-6,10)]; [h.trazo(suave(el(2050+dx,300-dy,r,None,150,430,12),20),3.4,(.68,.75),SEPIA,.75) for dx,dy,r in((0,0,24),(26,34,30),(-6,66,34),(34,98,26))]; h.lleno(Polygon([(2032,345),(2050,300),(2058,326),(2070,296),(2078,338),(2052,352)]),.73,(.80,.22,.04),.95)
    # Savia: bosque
    for k,(x,y) in enumerate(((1175,900),(1235,880),(1300,905),(1150,970),(1215,965),(1345,975),(1190,1040),(1255,1050),(1320,1050),(1385,1030))): arbol(h,x,y,56,(.60+.010*k,.68+.010*k),g)
    arbol(h,1275,985,118,(.70,.78),g,(.16,.34,.10))
    # Sombra: castillo oscuro
    for x,w_,al in((2085,34,118),(2125,42,160),(2168,34,126)): torre(h,x,745,w_,al,(.66,.76),'cono',2,(.10,.08,.16))
    h.aguada(box(2060,585,2195,750),(.10,.06,.20),.55,(.68,.78)); h.trazo(el(2205,560,24,None,40,320,24),5,(.74,.77))
    # Alba: templo
    T=pt((1560,1125),(1740,1125)); [h.trazo(T+[0,k*11],4,(.68,.74)) for k in(0,1)]; [h.trazo(pt((x,1122),(x,1050)),9,(.70,.76),SEPIA,.8,tem=.4) for x in np.linspace(1580,1720,6)]; h.trazo(pt((1560,1048),(1650,992),(1740,1048),(1560,1048)),5,(.72,.77),guia=True); h.aguada(Polygon([(1560,1048),(1650,992),(1740,1048)]),(.70,.45,.12),.5,(.74,.80)); h.lleno(Point(1650,958).buffer(20),.79,oro=True); [h.trazo(pt((1650+27*math.cos(q),958+27*math.sin(q)),(1650+42*math.cos(q),958+42*math.sin(q))),4.5,(.79,.81),oro=True,tem=0) for q in np.linspace(math.pi,2*math.pi,9)]
    # Hora: torre del reloj
    torre(h,1500,715,46,150,(.66,.76),'cono',0); h.lleno(Point(1500,602).buffer(19),.77,oro=True); h.trazo(el(1500,602,20),3,(.76,.78),tem=0); h.trazo(pt((1500,588),(1500,602),(1509,607)),3,(.78,.79),NEGRO,tem=0)
    # Hueso: costillar gigante
    for k in range(6): x=1955+27*k; r=52-6*abs(k-2.2); h.trazo(el(x,1012,16,r,185,372,24),7,(.70+.01*k,.76+.01*k),guia=(k%2==0)); h.trazo(el(x+4,1012,12,r-9,190,365,24),2.6,(.72+.01*k,.78+.01*k))
    h.trazo(suave(pt((1930,1012),(2010,1022),(2120,1010)),30),6,(.74,.80)); h.trazo(el(1912,1000,20,17),5,(.76,.80)); h.lleno(Point(1906,998).buffer(5),.8); h.lleno(Point(1919,998).buffer(5),.8)
    # Forja: fabrica
    h.trazo(pt((1800,905),(1800,860),(1835,836),(1835,860),(1870,836),(1870,860),(1905,836),(1905,905),(1800,905)),5,(.70,.77),guia=True); h.aguada(box(1800,850,1905,905),(.36,.20,.12),.5,(.74,.80)); [h.trazo(pt((x,850),(x+2,780),(x+18,780),(x+20,850)),4,(.74,.79)) for x in(1812,1848)]; [h.trazo(suave(el(x+10+12*k,756-24*k,12+4*k,None,160,440,10),16),3,(.78,.84),SEPIA,.7) for x in(1812,1848) for k in range(3)]; [h.lleno(box(x,878,x+13,893),.82,(.80,.30,.05),.95) for x in(1814,1842,1870)]
    # Coliseo en el centro (sobre la mancha)
    for r,w_ in((104,5),(78,3.4),(54,3.4)): h.trazo(el(1650,742,r,r*.46),w_,(.78,.86),oro=(r==78)); 
    h.trazo(el(1650,776,104,48,0,180),5,(.80,.87)); [h.trazo(pt((x,742+48*math.sqrt(max(0,1-((x-1650)/104)**2))),(x,776+48*math.sqrt(max(0,1-((x-1650)/104)**2)))),3,(.82,.88),tem=0) for x in np.linspace(1552,1748,17)]
    # barco, serpiente, rosa y titulo
    x,y=985,1165; h.trazo(suave(pt((x-62,y),(x-38,y+30),(x+34,y+30),(x+66,y-6)),24),5.5,(.76,.82),guia=True); h.trazo(pt((x-62,y),(x+66,y-6)),4,(.78,.82)); h.trazo(pt((x,y),(x,y-104)),5,(.78,.83)); [h.trazo(suave(pt((x-4,y-96+q),(x+46,y-74+q),(x-2,y-46+q)),18),4,(.80,.85)) for q in(0,40)]; h.aguada(Polygon([(x,y-96),(x+42,y-72),(x,y-10)]),(.55,.10,.07),.45,(.82,.86))
    x,y=2290,330; [h.trazo(el(x+66*k,y,30,34-6*k,180,360,20),8-1.5*k,(.78+.015*k,.83+.015*k),(.08,.20,.16),.9) for k in range(4)]; h.trazo(suave(pt((x-30,y),(x-52,y-46),(x-40,y-82),(x-78,y-84),(x-88,y-70)),24),9,(.78,.84),(.08,.20,.16),.9); h.lleno(Point(x-60,y-80).buffer(4),.84)
    rosa(h,2345,1235,92,(.80,.90))
    # cartela del nombre
    ci=Polygon(np.concatenate([suave(pt((1290,128),(1650,96),(2010,128)),40),suave(pt((2010,220),(1650,190),(1290,220)),40)])).buffer(0); h.lleno(ci,(.86,.89,'x'),(.82,.70,.48),1.); h.trazo(np.asarray(ci.exterior.coords),5,(.86,.90),guia=True); [h.trazo(suave(pt((1650+l*360,132),(1650+l*418,150),(1650+l*398,186),(1650+l*430,232),(1650+l*360,222)),24),5,(.87,.90)) for l in(1,-1)]
    h.texto(1650,186,'NEXARIA',104,'IMFeDPsc28P.ttf',ti=(.90,.985),oro=True,esp=30,contorno=2.6)
    return h.fuera(D_+'mapa')

def sello(h,n,x,y,r,t,w=6,col=None,oro=False,al=.95):
    q=SELLOS[n]; L=[len(p) for p in q]; S=sum(L); a=0
    for p in q: b=a+len(p)/S; h.trazo(np.stack([x+p[:,0]*r,y-p[:,1]*r],1),w,(mix_(t[0],t[1],a),mix_(t[0],t[1],b)),col or NEGRO,al,oro=oro,tem=.8,dens=4,guia=False); a=b
def osc(c,k=.55): return tuple(v*k for v in hexa_(c))
def h2():
    import letras as LT
    h=Hoja(2560,1440,2); cx,cy=1280,720; E=LT.emblema(); tr=lambda g,e:affinity.translate(affinity.scale(g,e,-e,origin=(0,0)),cx,cy)
    h.lleno(tr(E['pluma'],232),(.0,.10,'x'),NEGRO,.94); h.lleno(tr(E['ojo'],232),.10,oro=True); [h.trazo(np.asarray(p.exterior.coords),3.5,(.06,.14),oro=True,tem=.5) for p in LT.polis(tr(E['entera'],244))]
    h.trazo(el(cx,cy,292,None,-90,270,200),7,(.02,.14),guia=True); h.trazo(el(cx,cy,303,None,-90,270,200),2.6,(.04,.16)); g=np.random.default_rng(5)
    for k in range(32):
        q=k/32*2*math.pi-math.pi/2+math.pi/32; c,s_=math.cos(q),math.sin(q); n=np.array([-s_,c]); d=np.array([c,s_]); T=.16+.40*k/32; b=g.uniform(-1,1)*16; P=suave(np.array([cx,cy])+np.array([d*325+n*b*.5,d*365-n*b,d*405+n*b*.7,d*442]),30); h.trazo(P,[9,24,20,5],(T,T+.014),oro=True,tem=1.,fino=(.6,.15)); h.trazo(P+n*2,[2,4,3,1],(T,T+.014),SEPIA,.55,tem=.5)
        m=M[k]; sello(h,k+1,cx+d[0]*560,cy+d[1]*560,46,(.60+.36*k/32,.63+.36*k/32),7.,osc(m['col'],.60) if k!=30 else NEGRO); h.aguada(Point(cx+d[0]*560,cy+d[1]*560).buffer(60),osc(m['col'],.75) if k!=30 else (.3,.04,.05),.42,(.61+.36*k/32,.64+.36*k/32),borde=.2)
    for r in(486,640): h.trazo(el(cx,cy,r,None,-90,270,260),2.6,(.56,.98)); 
    for lx in(1,-1):
        for ly in(1,-1): # esquinas
            X,Y=cx+lx*1130,cy+ly*590; h.trazo(suave(pt((X,Y-ly*230),(X-lx*10,Y-ly*90),(X-lx*100,Y-ly*10),(X-lx*300,Y)),40),6,(.02,.16)); [h.trazo(np.stack([X-lx*(70+46*k)-lx*esp_[:,0]*26,Y-ly*(70+0*k)-ly*esp_[:,1]*26],1),4,(.06,.16)) for k,esp_ in enumerate([el(0,0,1,None,0,300,20)*np.linspace(1,.2,20)[:,None]]*3)]
    return h.fuera(D_+'trazos')
FX_=[512+k*796 for k in range(10)]
def h3():
    h=Hoja(8192,1024,3); g=np.random.default_rng(7); cy=478
    h.trazo(pt((60,70),(8132,70)),5,(0,.98)); h.trazo(pt((60,90),(8132,90)),2.4,(0,.98)); h.trazo(pt((60,954),(8132,954)),5,(0,.98)); h.trazo(pt((60,934),(8132,934)),2.4,(0,.98))
    for k,x in enumerate(np.arange(80,8130,42)): T=k/192*.97; h.lleno(Polygon([(x,80),(x+7,73),(x+14,80),(x+7,87)]),T,SEPIA,.8); h.lleno(Polygon([(x,944),(x+7,937),(x+14,944),(x+7,951)]),T,SEPIA,.8)
    for k,cx in enumerate(FX_):
        a=.1*k; m=lambda u:a+.092*u; nom,col=CASAS[k]; R=322; c_=hexa_(col); os_=osc(col,.6); di=Point(cx,cy).buffer(R-26,60)
        h.trazo(el(cx,cy,R,None,-90,270,160),11,(m(.0),m(.35)),oro=True,tem=.6); h.trazo(el(cx,cy,R+15,None,-90,270,160),4,(m(.0),m(.35)),guia=True); h.trazo(el(cx,cy,R-16,None,90,450,160),4,(m(.05),m(.4)))
        for j in range(33): q=j/33*2*math.pi-math.pi/2; h.trazo(pt((cx+(R+20)*math.cos(q),cy+(R+20)*math.sin(q)),(cx+(R+36)*math.cos(q),cy+(R+36)*math.sin(q))),4.5,(m(.2+.2*j/33),)*2,oro=True,tem=0)
        h.aguada(di,os_,.40,(m(.2),m(.6)),(cx,cy+100),borde=.25)
        if k==0:
            for q,(dx,dy,s) in enumerate(((-120,150,120),(110,150,140),(-10,165,170))): monte(h,cx+dx,cy+dy,s,(m(.15+.1*q),m(.5+.1*q)),g)
            for q,(dx,dy,s) in enumerate(((-150,-130,38),(-50,-190,52),(80,-160,44),(170,-90,30))): P=Polygon(np.array([cx+dx,cy+dy])+np.array([(s*g.uniform(.7,1.2)*math.cos(v),s*.8*g.uniform(.7,1.2)*math.sin(v)) for v in np.linspace(0,2*math.pi,8)[:-1]])); h.trazo(np.asarray(P.exterior.coords),6,(m(.5+.08*q),m(.7+.08*q))); h.rayado(P.intersection(affinity.translate(P,s*.4,s*.3)),50,9,2.4,(m(.6),m(.9)),tem=.4); h.aguada(P,(.35,.25,.16),.5,(m(.6),m(.9)))
        elif k==1:
            N=unary_union([Point(cx+dx,cy-95+dy).buffer(r) for dx,dy,r in((-140,20,70),(-60,-30,95),(50,-20,100),(150,25,68),(0,40,80))]); h.trazo(np.asarray(N.exterior.coords),8,(m(.1),m(.5)),guia=True); h.aguada(N,(.08,.12,.25),.7,(m(.3),m(.7))); h.rayado(N.intersection(affinity.translate(N,26,40)),18,14,3,(m(.4),m(.7)),tem=.5); Z=Polygon(np.array([cx+10,cy+110])+np.array([(20,-120),(-70,20),(-10,20),(-60,170),(90,-20),(25,-20),(75,-120)])); h.lleno(Z,m(.78),oro=True); h.trazo(np.asarray(Z.exterior.coords),4.5,(m(.7),m(.78)),tem=0)
            for sx in(-1,1): h.trazo(np.stack([cx+sx*(150+0*esp_[:,0])+esp_[:,0],cy+130+esp_[:,1]],1),6,(m(.6),m(.9))) if False else h.trazo(np.array([[cx+sx*(165+math.cos(v)*(6+8*v)),cy+120+math.sin(v)*(6+8*v)] for v in np.linspace(0,9,50)]),6,(m(.6),m(.9)))
        elif k==2:
            for e_,cc,o in((1.,(.70,.16,.03),0),(.62,(.95,.50,.08),1)): F1=Polygon(np.concatenate([suave(np.array([cx,cy+180])+e_*pt((0,0),(-150,-60),(-150,-190),(-70,-260),(-80,-330),(-20,-400)),40),suave(np.array([cx,cy+180])+e_*pt((-20,-400),(40,-300),(60,-250),(90,-300),(150,-190),(130,-60),(0,0)),40)])).buffer(0); h.aguada(F1,cc,.85,(m(.2+.2*o),m(.6+.2*o)),(cx,cy+180),borde=.3); h.trazo(np.asarray(F1.exterior.coords),8-3*o,(m(.1+.2*o),m(.5+.2*o)),guia=not o)
            for j in range(9): q=g.uniform(-1,1); h.trazo(suave(pt((cx+q*200,cy+40),(cx+q*215,cy-20),(cx+q*195,cy-60)),12),5,(m(.6),m(.9)),(.6,.14,.03))
        elif k==3:
            W_=suave(pt((cx-290,cy+110),(cx-190,cy+30),(cx-110,cy-110),(cx+20,cy-185),(cx+140,cy-140),(cx+165,cy-50),(cx+110,cy-20),(cx+70,cy-60),(cx+90,cy-90)),90); h.trazo(W_,10,(m(.1),m(.5)),(.05,.12,.2),guia=True); h.aguada(Polygon(np.concatenate([W_,pt((cx+30,cy+30),(cx+120,cy+130),(cx+285,cy+120),(cx+200,cy+215),(cx-200,cy+215))])).buffer(0).intersection(di),(.04,.22,.36),.75,(m(.3),m(.7)))
            for j in range(7): h.trazo(suave(pt((cx-250+j*14,cy+130+j*4),(cx-150+j*16,cy+50+j*6),(cx-70+j*16,cy-70+j*14),(cx+30+j*10,cy-140+j*18)),40),4,(m(.4),m(.8)),(.05,.14,.24),.8)
            for j in range(5): ola(h,cx-170+j*88,cy+190-10*(j%2),44,(m(.6),m(.8)))
            h.lleno(Point(cx-120,cy-190).buffer(40).difference(Point(cx-100,cy-200).buffer(36)),m(.85),oro=True)
        elif k==4:
            arbol(h,cx,cy+90,330,(m(.1),m(.8)),g,(.10,.30,.08)); [h.trazo(suave(pt((cx+dx*.12,cy+85),(cx+dx*.5,cy+130),(cx+dx,cy+190+abs(dx)*.1)),24),[12,7,3],(m(.3),m(.7))) for dx in(-190,-120,-50,40,110,185)]
            for j in range(16): q=j*2.4; h.lleno(affinity.rotate(affinity.scale(Point(cx+math.cos(q)*(110+7*j),cy-150+math.sin(q)*(60+4*j)).buffer(13),1.5,.7),math.degrees(q)),m(.7+.015*j),oro=True)
        elif k==5:
            h.lleno(Point(cx,cy-10).buffer(128),(m(.2),m(.6),'x'),(.012,.010,.03),.98); [h.trazo(np.stack([cx+math.cos(q)*(128+np.linspace(0,1,30)*L_)+math.sin(q)*22*np.sin(np.linspace(0,1,30)*7+j),cy-10+math.sin(q)*(128+np.linspace(0,1,30)*L_)-math.cos(q)*22*np.sin(np.linspace(0,1,30)*7+j)],1),[26,14,2],(m(.4),m(.85)),(.012,.010,.03)) for j,(q,L_) in enumerate((v,g.uniform(90,160)) for v in np.linspace(0,2*math.pi,18)[:-1])]; [h.lleno(affinity.rotate(affinity.scale(Point(cx+l*45,cy-20).buffer(22),1,.42),l*-15),m(.9),oro=True) for l in(1,-1)]
        elif k==6:
            h.trazo(el(cx,cy,112,None,-90,270,90),8,(m(.1),m(.4)),guia=True); h.aguada(Point(cx,cy).buffer(112),(.85,.52,.08),.7,(m(.2),m(.5)))
            for j in range(16): q=j/16*2*math.pi; c,s_=math.cos(q),math.sin(q); L_=235 if j%2==0 else 200; P=Polygon([(cx+122*math.cos(q-.13),cy+122*math.sin(q-.13)),(cx+L_*c,cy+L_*s_),(cx+122*math.cos(q+.13),cy+122*math.sin(q+.13))]); h.lleno(P,m(.45+.02*j),oro=True); h.trazo(np.asarray(P.exterior.coords),4,(m(.45+.02*j),m(.5+.02*j)),tem=.3)
            [h.trazo(suave(pt((cx+l*62,cy-22),(cx+l*40,cy-34),(cx+l*20,cy-22)),12),7,(m(.6),m(.7))) for l in(1,-1)]; h.trazo(suave(pt((cx-40,cy+42),(cx,cy+58),(cx+40,cy+42)),14),7,(m(.7),m(.8))); h.trazo(pt((cx,cy-15),(cx-8,cy+22),(cx+6,cy+24)),5,(m(.65),m(.75)))
        elif k==7:
            h.trazo(el(cx,cy,205,None,-90,270,120),9,(m(.1),m(.4)),guia=True); h.trazo(el(cx,cy,180,None,-90,270,120),3.4,(m(.15),m(.45)))
            for j in range(12): q=j/12*2*math.pi; r0=140 if j%3==0 else 155; h.trazo(pt((cx+r0*math.sin(q),cy-r0*math.cos(q)),(cx+174*math.sin(q),cy-174*math.cos(q))),11 if j%3==0 else 6,(m(.3+.02*j),)*2,oro=(j%3==0),tem=0)
            for q,L_,w_ in((.95,95,14),(-.55,135,9)): h.trazo(pt((cx-18*math.sin(q),cy+18*math.cos(q)),(cx+L_*math.sin(q),cy-L_*math.cos(q))),[w_,w_,2],(m(.6),m(.8)),NEGRO,tem=0)
            h.lleno(Point(cx,cy).buffer(13),m(.8),oro=True); 
            for (gx,gy,gr) in((cx-70,cy+70,52),(cx+66,cy+82,36)): h.trazo(np.array([(gx+(gr if (j//2)%2 else gr*.78)*math.cos(j/40*2*math.pi),gy+(gr if (j//2)%2 else gr*.78)*math.sin(j/40*2*math.pi)) for j in range(41)]),4.5,(m(.4),m(.8)),tem=0); h.trazo(el(gx,gy,gr*.35),4,(m(.6),m(.8)))
        elif k==8:
            cr=Polygon(np.concatenate([suave(pt((cx-95,cy+45),(cx-160,cy-10),(cx-150,cy-150),(cx,cy-215),(cx+150,cy-150),(cx+160,cy-10),(cx+95,cy+45)),60),suave(pt((cx+95,cy+45),(cx+80,cy+100),(cx+70,cy+150),(cx,cy+165),(cx-70,cy+150),(cx-80,cy+100),(cx-95,cy+45)),40)])).buffer(0); h.trazo(np.asarray(cr.exterior.coords),9,(m(.1),m(.5)),guia=True); h.aguada(cr,(.78,.70,.52),.85,(m(.2),m(.5)),borde=.2); h.rayado(cr.intersection(affinity.translate(cr,70,40)),55,14,3,(m(.5),m(.8)),tem=.5)
            for l in(1,-1): h.lleno(affinity.rotate(affinity.scale(Point(cx+l*66,cy-30).buffer(43),1,1.1),l*12),m(.6),NEGRO,.95); h.lleno(Point(cx+l*62,cy-24).buffer(9),m(.95),oro=True)
            h.lleno(Polygon([(cx,cy+22),(cx-18,cy+62),(cx+18,cy+62)]),m(.65),NEGRO,.95); [h.trazo(pt((cx+x_,cy+98),(cx+x_*.96,cy+152)),5,(m(.7),m(.8)),tem=.4) for x_ in range(-60,61,20)]; h.trazo(pt((cx-72,cy+122),(cx+72,cy+122)),4,(m(.72),m(.8)))
        elif k==9:
            Y=Polygon(np.array([cx,cy+60])+pt((-190,-40),(-60,-48),(150,-48),(150,0),(60,14),(48,60),(100,120),(-100,120),(-48,60),(-60,14),(-150,-4))); h.trazo(np.asarray(Y.exterior.coords),9,(m(.1),m(.5)),guia=True); h.aguada(Y,(.16,.15,.17),.75,(m(.3),m(.6))); h.rayado(Y.intersection(affinity.translate(Y,40,30)),60,13,3,(m(.5),m(.75)),tem=.4)
            Q=affinity.rotate(unary_union([box(cx-12,cy-150,cx+12,cy+60),box(cx-85,cy-215,cx+85,cy-140)]),38,origin=(cx,cy-20)); h.trazo(np.asarray(Q.exterior.coords),8,(m(.3),m(.65))); h.aguada(Q,(.42,.22,.10),.6,(m(.5),m(.75))); [h.trazo(pt((cx-60+50*math.cos(q),cy+4+50*math.sin(q)),(cx-60+L_*math.cos(q),cy+4+L_*math.sin(q))),[6,2],(m(.8),m(.92)),oro=True,tem=0) for q,L_ in((v,g.uniform(90,150)) for v in np.linspace(math.pi*1.02,math.pi*1.95,11))]
        h.texto(cx,cy+R+88,nom.upper(),62,'IMFeDPsc28P.ttf',NEGRO,(m(.45),m(.95)),esp=10)
        if k<9: x=cx+398; [h.trazo(np.array([[x+s_*math.sin(v)*(34-3*v),cy+u*46+math.cos(v)*(34-3*v)*u] for v in np.linspace(0,8,40)]),4.4,(m(.9),m(1.))) for s_ in(1,-1) for u in(1,-1)]; h.lleno(Polygon([(x,cy-20),(x+13,cy),(x,cy+20),(x-13,cy)]),m(1.),oro=True)
    return h.fuera(D_+'casas')
def h4():
    """la vida plana: suelo, casas, arboles y caminos de tinta. la gente se anima aparte"""
    h=Hoja(2560,1440,4); g=np.random.default_rng(9); m=lambda u:u*.9
    S=suave(pt((60,1010),(420,985),(800,1030),(1180,1000),(1560,1045),(1980,1000),(2500,1030)),120); h.trazo(S,8,(0,.35),guia=True); h.rayado(Polygon(np.concatenate([S,(S+[0,46])[::-1]])).buffer(0),28,16,3,(.05,.45),tem=.6)
    for x,al,w_,te in((250,210,110,'cono'),(420,300,84,'cono'),(560,180,130,'cono'),(1990,340,96,'cono'),(2160,230,140,'cono'),(2320,290,80,'alm')): torre(h,x,1000+12*math.sin(x),w_,al,(m(.15+x/2560*.4),m(.45+x/2560*.4)),te,2,(.52,.36,.20))
    for x,s in((760,150),(900,120),(1750,170),(2440,110)): arbol(h,x,1018,s,(m(.2+x/2560*.4),m(.5+x/2560*.4)),g,(.16,.32,.10))
    # escalera que sube al reves y camino flotante
    F_=suave(pt((980,420),(1300,380),(1640,430),(1960,395)),80); h.trazo(F_,7,(.45,.7),guia=True); h.rayado(Polygon(np.concatenate([F_,(F_+[0,34])[::-1]])).buffer(0),28,15,3,(.5,.75),tem=.6); torre(h,1500,404,80,200,(.6,.85),'cono',2,(.40,.28,.34)); torre(h,1800,412,60,150,(.62,.85),'cono',1,(.40,.28,.34))
    for k in range(9): q=1080+k*13; h.trazo(pt((q,985-k*62),(q+62,985-k*62)),5,(.6+.02*k,.62+.02*k))
    h.trazo(pt((1076,1000),(1190,430)),5,(.58,.8)); h.trazo(pt((1142,1000),(1256,430)),5,(.58,.8))
    h.lleno(Point(2150,300).buffer(70),.7,oro=True); [h.trazo(pt((2150+86*math.cos(q),300+86*math.sin(q)),(2150+(140 if k%2 else 118)*math.cos(q),300+(140 if k%2 else 118)*math.sin(q))),[9,3],(.7,.8),oro=True,tem=0) for k,q in enumerate(np.linspace(0,2*math.pi,17)[:-1])]
    for x,y,s in((420,360,1.),(700,250,.7),(1180,190,.8)): N=unary_union([Point(x+dx*s,y+dy*s).buffer(r*s) for dx,dy,r in((-70,8,38),(-20,-18,52),(40,-8,48),(92,12,34))]); h.trazo(np.asarray(N.exterior.coords),5,(.5,.75)); h.aguada(N,(.30,.36,.46),.35,(.55,.8))
    for x,y in((300,560),(360,520),(430,550),(1330,250),(1390,225)): h.trazo(suave(pt((x-26,y-10),(x-10,y-18),(x,y),(x+12,y-18),(x+28,y-8)),16),5,(.7,.8))
    return h.fuera(D_+'vida')
def garabato(cx,cy,rx,ry,n,g,ang=.6): 
    P=[]; 
    for k in range(n): s=1 if k%2 else -1; u=(k/(n-1)-.5)*2; P.append((cx+s*rx*g.uniform(.75,1.1)+u*rx*.35,cy+u*ry+s*ry*.22*g.uniform(.6,1.3)))
    return suave(np.array(P),n*9)
def h5():
    """izquierda: el primer dibujo, torcido, y sus tachones. derecha: el trazo seco"""
    h=Hoja(2560,1440,5); g=np.random.default_rng(11); x,y=820,700; Z=NEGRO
    kw=dict(tem=5.,guia=True); h.trazo(suave(el(x-26,y-330,104,118,-60,318,16)+g.standard_normal((16,2))*5,70),13,(.0,.06),Z,**kw); h.trazo(suave(pt((x-10,y-212),(x+22,y-90),(x+4,y+70)),30),14,(.06,.09),Z,**kw); h.trazo(suave(pt((x+8,y-150),(x-110,y-60),(x-150,y+40)),26),12,(.09,.12),Z,**kw); h.trazo(suave(pt((x+10,y-150),(x+150,y-70),(x+210,y+60),(x+262,y+230)),36),12,(.12,.155),Z,**kw); h.trazo(suave(pt((x+4,y+70),(x-70,y+210),(x-60,y+360)),26),13,(.155,.185),Z,**kw); h.trazo(suave(pt((x+4,y+70),(x+90,y+190),(x+60,y+290),(x+120,y+372)),30),13,(.185,.215),Z,**kw)
    h.trazo(el(x-66,y-342,17,20),8,(.215,.23),Z,tem=2); h.trazo(el(x+22,y-326,11,14),8,(.23,.24),Z,tem=2); h.trazo(suave(pt((x-72,y-272),(x-30,y-262),(x+12,y-280)),14),7,(.24,.25),Z,tem=3)
    # tachones: a=.30...50
    Q=[(x-30,y-320,190,150,9),(x+10,y-40,210,170,9),(x+20,y+190,220,200,9)]
    for k,(a,b,r1,r2,n) in enumerate(Q): h.trazo(garabato(a,b,r1,r2,n,g),19,(.30+.055*k,.352+.055*k),(.02,.012,.014),.97,tem=6,guia=True)
    h.trazo(pt((x-330,y-430),(x+350,y+400)),[16,30,26,8],(.47,.485),(.02,.012,.014),.98,tem=5,guia=True); h.trazo(pt((x+330,y-450),(x-340,y+390)),[16,30,26,8],(.49,.505),(.02,.012,.014),.98,tem=5,guia=True); h.lleno(mancha(x+230,y+300,20,g),.50,(.02,.012,.014),.97); h.lleno(mancha(x-260,y-300,13,g),.505,(.02,.012,.014),.97)
    # surco: figura firme, sin tinta. se dibuja en el canal de relieve
    X,Y=1810,690; S=ca.ImageSurface(ca.FORMAT_A8,2560,1440); c=ca.Context(S); c.set_line_cap(1); c.set_line_join(1); Tm=np.full((1440,2560),1.,np.float32); tr=[el(X,Y-330,96,104,-90,270,60),pt((X,Y-226),(X,Y+70)),suave(pt((X,Y-160),(X-120,Y-40),(X-150,Y+110)),30),suave(pt((X,Y-160),(X+118,Y-60),(X+170,Y-190)),30),suave(pt((X,Y+70),(X-86,Y+220),(X-110,Y+380)),30),suave(pt((X,Y+70),(X+86,Y+220),(X+110,Y+380)),30),pt((X+100,Y-90),(X+250,Y-330)),pt((X+66,Y-150),(X+214,Y-108))]
    for k,P in enumerate(tr):
        P=densa(P,4); n=len(P)
        for i in range(n-1): c.set_source_rgba(1,1,1,1); c.set_line_width(21); c.move_to(*P[i]); c.line_to(*P[i+1]); c.stroke(); v=.62+.036*(k+i/n); cv2.line(Tm,tuple(int(q) for q in P[i]),tuple(int(q) for q in P[i+1]),float(v),44)
        h.guia.append(np.stack([.62+.036*(k+np.linspace(0,1,n)),P[:,0]/2560,P[:,1]/1440],1))
    a=np.frombuffer(S.get_data(),np.uint8).reshape(1440,S.get_stride())[:,:2560].astype(np.float32)/255; b=cv2.GaussianBlur(a,(0,0),5.); h.surco=np.clip(b*1.15,0,1); h.T=np.minimum(h.T,Tm)
    return h.fuera(D_+'errores')
def h7():
    h=Hoja(2560,1440,7); m=lambda u:u; import letras as LT
    marco_(h,90,70,2470,1370,(.0,.25),40)
    T=["los treinta y dos trazos vengan","de las diez casas de Nexaria","al anfiteatro del centro de la hoja.","Quien quede en pie recibirá la Pluma","y con ella la tarea de coser el mundo."]
    # capitular
    h.lleno(box(230,210,470,450),(.02,.08,'x'),(.36,.05,.06),.9); h.trazo(pt((230,210),(470,210),(470,450),(230,450),(230,210)),8,(.02,.08),oro=True,tem=.5); h.texto(350,414,'Q',235,'IMFeDPsc28P.ttf',ti=(.06,.10),oro=True,contorno=3)
    h.texto(520,330,'ue todo mago dibujado,',104,ti=(.10,.17),anc='i'); 
    for k,l in enumerate(T): h.texto(520 if k<1 else 230,455+k*118,l,96,ti=(.17+.085*k,.255+.085*k),anc='i')
    # firma, nombre del torneo y lugar del lacre
    h.texto(1560,985,'Kaelum',118,'IMFeENit28P.ttf',(.10,.05,.05),(.60,.67),anc='i'); h.trazo(suave(pt((1540,1014),(1700,1030),(1880,1004),(1780,1036),(1990,1022)),60),6,(.66,.70))
    P=LT.palabra(); n=len(P)
    for k,gl in enumerate(P): q=affinity.translate(affinity.scale(gl,178,-178,origin=(0,0)),250,1282); h.lleno(q,(.80+.02*k,.80+.02*k+.03,'x'),oro=True); [h.trazo(np.asarray(p.exterior.coords),3.6,(.80+.02*k,.83+.02*k),NEGRO,.9,tem=0,dens=4) for p in LT.polis(q)]
    h.aguada(Point(2010,1190).buffer(140),(.3,.05,.05),.22,(.60,.74)); return h.fuera(D_+'decreto')
if __name__=='__main__':
    import time; t=time.time(); n=sys.argv[1]; A,B=globals()[n](); im=previa(A,B); cv2.imwrite('/tmp/dib.jpg',cv2.resize(im,None,fx=float(sys.argv[2]) if len(sys.argv)>2 else .5,fy=float(sys.argv[2]) if len(sys.argv)>2 else .5,interpolation=cv2.INTER_AREA)[:,:,::-1],[cv2.IMWRITE_JPEG_QUALITY,86]); print(n,A.shape,'%.1f s'%(time.time()-t))
