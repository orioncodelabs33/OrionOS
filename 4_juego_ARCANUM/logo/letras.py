"""ARCANUM: letras dibujadas con pluma de punta ancha (barrido real de la punta) y partidas por la rasgadura."""
import numpy as np, math
from shapely.geometry import Polygon, MultiPolygon, LineString, Point, MultiPoint, box
from shapely.ops import unary_union
from shapely import affinity
AN=math.radians(33); NW=.182; NT=.040
def punta(p,w=1.,an=AN):
    c,s=math.cos(an),math.sin(an); a=np.array([[-NW*w/2,-NT/2],[NW*w/2,-NT/2],[NW*w/2,NT/2],[-NW*w/2,NT/2]]); return a@np.array([[c,s],[-s,c]])+np.asarray(p,float)
def bez(P,n=26):
    P=np.asarray(P,float); t=np.linspace(0,1,n)[:,None]
    if len(P)==2: return P[0]*(1-t)+P[1]*t
    if len(P)==3: return P[0]*(1-t)**2+2*P[1]*t*(1-t)+P[2]*t**2
    return P[0]*(1-t)**3+3*P[1]*t*(1-t)**2+3*P[2]*t**2*(1-t)+P[3]*t**3
def trazo(tramos,w=(1.,1.),an=(AN,AN),n=26):
    Q=np.concatenate([bez(t,n)[(1 if k else 0):] for k,t in enumerate(tramos)]); m=len(Q); W=np.interp(np.linspace(0,1,m),np.linspace(0,1,len(w)),w); A=np.interp(np.linspace(0,1,m),np.linspace(0,1,len(an)),an); N=[punta(q,a,b) for q,a,b in zip(Q,W,A)]
    return unary_union([MultiPoint(np.concatenate([N[i],N[i+1]])).convex_hull for i in range(m-1)])
def pulir(g,r=.006): return g.buffer(r,16).buffer(-2*r,16).buffer(r,16)
def rombo(x,y,r): return Polygon([(x-r*.72,y),(x,y-r),(x+r*.72,y),(x,y+r)])
def gota(x,y,r): t=np.linspace(0,2*math.pi,60); return Polygon(np.stack([x+r*.62*np.sin(t)*np.sin(t/2)**1.3*1.15,y+r*np.cos(t)],1)).buffer(0)
R_=math.radians
def A(cola=False):
    g=[trazo([[(-.06,.035),(.02,-.005),(.10,.10)],[(.10,.10),(.30,.62),(.485,1.03)]],(.35,.62,.80,.95),(R_(12),R_(40),R_(38))),trazo([[(.44,1.03),(.60,.60),(.80,.10)],[(.80,.10),(.835,-.005),(.955,.05)]],(1.10,1.15,1.05,.45),(AN,AN,AN,R_(14)))]
    if cola: g.append(trazo([[(.44,1.03),(.40,1.13),(.27,1.10)]],(1.,.35),(AN,R_(60))))
    return g+[rombo(.445,.335,.078)]
def RR(): return [trazo([[(.02,.94),(.10,1.02),(.15,.92)],[(.15,.92),(.15,.12)],[(.15,.12),(.15,-.005),(.27,.045)]],(.40,1.,1.,1.,.40),(R_(14),AN,AN,AN,R_(14))),trazo([[(.13,.93),(.34,1.10),(.60,1.02),(.60,.78)],[(.60,.78),(.60,.55),(.38,.49),(.20,.50)]],(.75,1.05,1.,.55)),trazo([[(.33,.52),(.46,.36),(.60,.10)],[(.60,.10),(.70,-.09),(.90,-.10)]],(.8,1.18,.9,.22),(AN,AN,R_(20)))]
def C(): return [trazo([[(.77,.86),(.68,1.03),(.42,1.05),(.22,.86)],[(.22,.86),(-.02,.62),(.02,.22),(.27,.06)],[(.27,.06),(.45,-.05),(.68,.0),(.80,.19)]],(.85,1.,1.1,1.05,.9,.30),(R_(52),AN,AN,AN,AN,R_(40)))]
def N(): return [trazo([[(.10,1.0),(.115,.60),(.10,.10)],[(.10,.10),(.09,-.03),(-.03,-.01)]],(.62,.60,.58,.30),(R_(52),R_(52),R_(50),R_(20))),trazo([[(-.02,.98),(.08,1.06),(.16,.94)],[(.16,.94),(.42,.50),(.74,.02)]],(.40,1.05,1.18,1.05),(R_(16),AN,AN,AN)),trazo([[(.755,.02),(.745,.50),(.755,.90)],[(.755,.90),(.76,1.05),(.89,1.03)]],(.55,.58,.60,.28),(R_(52),R_(52),R_(52),R_(20)))]
def U(): return [trazo([[(-.02,.95),(.06,1.03),(.11,.92)],[(.11,.92),(.10,.62),(.10,.40)],[(.10,.40),(.10,.10),(.26,-.02),(.44,.03)],[(.44,.03),(.58,.07),(.66,.22),(.68,.36)]],(.40,1.,1.05,1.05,1.,.75,.6),(R_(14),AN,AN,AN,AN,R_(40),R_(46))),trazo([[(.58,.96),(.66,1.03),(.70,.92)],[(.70,.92),(.70,.40),(.70,.12)],[(.70,.12),(.70,-.005),(.82,.045)]],(.40,1.,1.,1.,.40),(R_(14),AN,AN,AN,R_(14)))]
def M(): return [trazo([[(-.05,.03),(.03,-.005),(.085,.10)],[(.085,.10),(.17,.60),(.235,.98)]],(.35,.60,.62,.80),(R_(12),R_(48),R_(48))),trazo([[(.205,1.02),(.36,.60),(.545,.10)]],(1.05,1.12,.95)),trazo([[(.545,.10),(.70,.58),(.865,1.0)]],(.62,.66,.85),(R_(40),R_(40),R_(38))),trazo([[(.835,1.02),(.91,.60),(.975,.12)],[(.975,.12),(.99,-.005),(1.11,.05)]],(1.05,1.12,1.05,.42),(AN,AN,AN,R_(14)))]
GLIFOS=[('A',A(True),0),('R',RR(),1.10),('C',C(),2.06),('A',A(),3.10),('N',N(),4.24),('U',U(),5.30),('M',M(),6.34)]
def palabra(): return [pulir(affinity.translate(unary_union(g),x,0)) for _,g,x in GLIFOS]
def grieta(x0=-.35,x1=7.85,sem=5,y0=.27,y1=.80,am=.090,ancho=.034):
    """linea quebrada que cruza la palabra; ancho variable, con ramas cortas"""
    g=np.random.default_rng(sem); n=46; x=np.linspace(x0,x1,n)+g.uniform(-.045,.045,n); u=(x-x0)/(x1-x0); y=y0+(y1-y0)*u+np.where(np.arange(n)%2,1,-1)*g.uniform(.25,1,n)*am+.05*np.sin(u*9); L=np.stack([x,y],1); w=ancho*(.35+.65*np.sin(np.pi*np.clip(u,.02,.98)))*g.uniform(.55,1.35,n); a=np.gradient(L,axis=0); nn=np.stack([-a[:,1],a[:,0]],1); nn/=np.linalg.norm(nn,axis=1,keepdims=True); P=Polygon(np.concatenate([L+nn*w[:,None],(L-nn*w[:,None])[::-1]])).buffer(0); R=[P]
    for i in range(4,n-4,3): s=1 if g.random()<.5 else -1; d=nn[i]*s+a[i]/np.linalg.norm(a[i])*g.uniform(-.8,.8); l=g.uniform(.07,.20); q=L[i]; m=q+d*l*.55+g.uniform(-.02,.02,2); R.append(Polygon([q-a[i]/np.linalg.norm(a[i])*w[i]*.8,m-[.006,0],q+d*l,m+[.006,0],q+a[i]/np.linalg.norm(a[i])*w[i]*.8]).buffer(0))
    return L,unary_union(R)
def partida(corr=(.030,.016)):
    """letras partidas: lo de arriba se corre a un lado y lo de abajo al otro"""
    L,G=grieta(); arriba=Polygon(np.concatenate([[(-3,L[0,1])],L,[(12,L[-1,1]),(12,4),(-3,4)]])).buffer(0); sup=[];inf=[]
    for g in palabra(): h=g.difference(G); a=h.intersection(arriba); b=h.difference(arriba); sup.append(affinity.translate(a,corr[0],corr[1])); inf.append(affinity.translate(b,-corr[0],-corr[1]))
    lim=lambda g:unary_union([p for p in (g.geoms if hasattr(g,'geoms') else [g]) if p.area>2.2e-4]) if not g.is_empty else g
    return [lim(g) for g in sup],[lim(g) for g in inf],L,G
def polis(g): return [] if g.is_empty else [p for p in (g.geoms if hasattr(g,'geoms') else [g]) if p.geom_type=='Polygon']
def d_svg(g,e=100,ox=0,oy=0):
    f=lambda r:'M'+'L'.join('%.1f %.1f'%(ox+x*e,oy-y*e) for x,y in list(r.coords)[:-1])+'Z'; return ''.join(f(p.exterior)+''.join(f(i) for i in p.interiors) for p in polis(g))
# emblema: 33 marcas, plumin en forma de A, rasgadura
def plumin():
    u=np.linspace(0,1,34)[:,None]; tr=[bez([(-.010,.90),(-.07,.52),(-.30,.22),(-.415,-.06)],30),bez([(-.415,-.06),(-.47,-.20),(-.44,-.36),(-.315,-.44)],16),bez([(-.315,-.44),(-.265,-.48),(-.262,-.55),(-.262,-.84)],10)]; P=np.concatenate(tr); Q=P[::-1]*[-1,1]; c=Polygon(np.concatenate([P,Q])).buffer(0)
    for l in(1,-1): m=Polygon(np.concatenate([bez([(l*.300,-.06),(l*.20,-.10),(l*.185,-.26),(l*.255,-.37)],16),bez([(l*.255,-.37),(l*.345,-.32),(l*.372,-.18),(l*.300,-.06)],16)])).buffer(0); c=c.difference(m)
    return pulir(c,.008)
def emblema():
    marcas=[]
    for k in range(33):
        a=k/33*2*math.pi; r0,r1=(1.10,1.34) if k else (1.06,1.44); w=.026 if k else .040; q=Polygon([(-w*.6,r0),(w*.6,r0),(w,r0+(r1-r0)*.7),(0,r1),(-w,r0+(r1-r0)*.7)]); marcas.append(affinity.rotate(q,-math.degrees(a),origin=(0,0)))
    aro=Point(0,0).buffer(1.0,128).difference(Point(0,0).buffer(.945,128)); aro2=Point(0,0).buffer(.905,128).difference(Point(0,0).buffer(.888,128))
    pl=plumin(); g=np.random.default_rng(8); ys=np.linspace(.90,-.86,17); xs=np.where(np.arange(17)%2,1,-1)*g.uniform(.010,.050,17)*np.linspace(.15,1.6,17); L=np.stack([xs,ys],1); w=np.linspace(.004,.030,17); gr=Polygon(np.concatenate([L+np.stack([w,0*w],1),(L-np.stack([w,0*w],1))[::-1]])).buffer(0); ojo=rombo(0,.10,.125)
    alma=pl.difference(gr).difference(ojo.buffer(.028)); hombro=Polygon([(-.40,-.545),(.40,-.545),(.40,-.505),(-.40,-.505)]); alma=alma.difference(hombro); return dict(marcas=marcas,aro=aro,aro2=aro2,pluma=alma,grieta=gr.intersection(pl.buffer(.02)),ojo=ojo,entera=pl)
if __name__=='__main__':
    s,i,L,G=partida(); e=130; ox,oy=120,330
    E_=emblema(); ex,ey,ee=600,760,190
    svg=f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1200 1080"><rect width="1200" height="1080" fill="#0b0a10"/><g fill="#e9c27a">'+''.join(f'<path d="{d_svg(g,e,ox,oy)}"/>' for g in s+i)+'</g><g fill="#e9c27a">'+''.join(f'<path d="{d_svg(g,ee,ex,ey)}"/>' for g in E_['marcas']+[E_['aro'],E_['aro2'],E_['pluma']])+f'</g><path d="{d_svg(E_["ojo"],ee,ex,ey)}" fill="#8fd0ff"/></svg>'
    open('/tmp/logo.svg','w').write(svg)
    import cairocffi as ca
    S=ca.ImageSurface(ca.FORMAT_RGB24,1200,1080); c=ca.Context(S); c.set_source_rgb(.043,.04,.06); c.paint()
    def pin(g,e,ox,oy,col):
        c.set_source_rgb(*col); c.set_fill_rule(ca.FILL_RULE_EVEN_ODD)
        for p in polis(g):
            for r in [p.exterior,*p.interiors]:
                for k,(x,y) in enumerate(r.coords): (c.line_to if k else c.move_to)(ox+x*e,oy-y*e)
                c.close_path()
            c.fill()
    for g in s+i: pin(g,e,ox,oy,(.91,.76,.48))
    for g in E_['marcas']+[E_['aro'],E_['aro2'],E_['pluma']]: pin(g,ee,ex,ey,(.91,.76,.48))
    pin(E_['ojo'],ee,ex,ey,(.55,.82,1)); S.write_to_png('/tmp/logo.png'); print(sum(len(p.exterior.coords) for g in s+i for p in polis(g)),'puntos')
