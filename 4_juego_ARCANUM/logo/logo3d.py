"""Logo y emblema en 3D con el motor propio."""
import sys,math; sys.path[:0]=['/orion/juego/motor','/orion/juego/logo']
from ficha import *
import letras as LT,cv2
from shapely import affinity
from shapely.ops import unary_union
OR=(1.,.70,.30)
def mats_logo(w):
    m=w.mats; m.pon('oroL','pbr',met=1.,rug=.21,frec=9,vrug=.22,bache=.010,vcol=.12); m.pon('tintaL','pbr',rug=.20,capa=.7,frec=8,bache=.03); m.pon('luzG','luz',emi=5.); m.pon('luzA','luz',emi=9.); m.pon('luzS','luz',emi=2.6)
def piezas(h=.13,mat='oroL',K=OR):
    """lista de (malla centrada en 0, centro, arriba?) de cada pedazo de letra"""
    sup,inf,L,G=LT.partida(); out=[]
    for grupo,ar in((sup,1),(inf,0)):
        for k,g in enumerate(grupo):
            for p in LT.polis(g): c=np.array(p.centroid.coords[0]); q=affinity.translate(p,-c[0],-c[1]); out.append((cincel(q,h,.95,.082,(*K,0),mat),np.array([c[0]-3.885,c[1]-.5,0]),ar,k))
    return out,L,G.intersection(unary_union(LT.palabra()).buffer(.045))
def malla_grieta(G,h=.03,mat='luzG',K=(1,.80,.50)): return [extruir(affinity.translate(p.simplify(.001),-3.885,-.5),h,0,K,mat) for p in LT.polis(G)]
def mallas_emblema(h=.12,mat='oroL',K=OR):
    E=LT.emblema(); o={}
    o['marcas']=[(cincel(m,h*.6,1.,.05,(*(K if k else (.70,.88,1.)),0),mat if k else 'luzA'),k) for k,m in enumerate(E['marcas'])]
    o['aro']=[torno([(.945,-h/2),(1.0,-h/2),(1.012,0),(1.0,h/2),(.945,h/2),(.935,0),(.945,-h/2)],128,(*K,0),mat).mover(R=rot('x',math.pi/2)),torno([(.888,-h*.3),(.905,-h*.3),(.905,h*.3),(.888,h*.3),(.888,-h*.3)],128,(*K,0),mat).mover(R=rot('x',math.pi/2))]
    o['pluma']=[cincel(p,h,.75,.10,(*K,0),mat,niv=8) for p in LT.polis(E['pluma'])]; o['grieta']=[extruir(p.simplify(.001),h*.5,0,(1,.80,.50),'luzG') for p in LT.polis(E['grieta'])]; o['ojo']=[cincel(LT.polis(E['ojo'])[0],h,.9,.2,(.55,.80,1.,0),'luzA')]; return o
def luces_logo(w,k=1.,g=1.):
    w.luz_dir((-.35,.75,.95),np.array([2.5,2.2,1.85])*k,centro=(0,0,0),ext=4.6,prof=8.,tam=.012,sesgo=.0016); w.contra((-.9,.35,-.6),np.array([.35,.55,1.3])*k,(.9,-.2,-.55),np.array([1.6,.62,.20])*k); w.cielo((.028,.026,.040),(.050,.040,.036),(.030,.018,.012)); w.cajas=[((.12,.30,.95),5,(1.75*k,1.46*k,1.10*k)),((-.45,-.35,.82),9,(.55*k,.34*k,.16*k)),((0,.75,.62),9,(2.4*k,2.15*k,1.8*k)),((-.9,.1,.42),14,(.7*k,.9*k,1.6*k)),((.9,-.1,.40),12,(1.7*k,.75*k,.30*k)),((0,-.85,.5),10,(.65*k,.30*k,.12*k))]
    w.fondo[:]=0; w.fondo[3:6]=(.010,.008,.013); w.fondo[6:9]=(.002,.0018,.003); w.niebla_=(.006,.0,12.); w.E.ambs=.55; w.E.nc[:]=[.012*g,.008*g,.008*g]; w.E.nd=.02; w.E.nh=.2; w.E.ny0=-2.

def texto3d(t,alto=.2,fuente='/orion/juego/fuentes/MarcellusSC-Regular.ttf',esp=.30,h=.03,mat='oroL',K=OR,cinc=True):
    """texto centrado en x=0, base en y=0, con separacion entre letras"""
    from matplotlib.textpath import TextPath; from matplotlib.font_manager import FontProperties; from shapely.geometry import Polygon; fp=FontProperties(fname=fuente); x=0; gs=[]
    for ch in t:
        if ch==' ': x+=.55; continue
        tp=TextPath((0,0),ch,size=1.,prop=fp); ps=[Polygon(a) for a in tp.to_polygons(closed_only=True) if len(a)>3]; g=ps[0].buffer(0)
        for p in ps[1:]: g=g.symmetric_difference(p.buffer(0))
        b=g.bounds; gs.append(affinity.translate(g,x-b[0],0)); x+=b[2]-b[0]+esp
    G=unary_union(gs); G=affinity.translate(affinity.scale(G,alto/.7,alto/.7,origin=(0,0)),-(x-esp)/2*alto/.7,0); return [cincel(p,h,.9,.03,(*K,0),mat,simp=.0006,niv=4) for p in LT.polis(G)]
def bloque(emb=.86,ye=1.42,yp=-.62,ys=-1.62,sub='LOS 33 TRAZOS'):
    P,L,G=piezas(); ms=[m.mover(p=c+[0,yp,0]) for m,c,_,_ in P]+[m.mover(p=(0,yp,-.05)) for m in malla_grieta(G)]; o=mallas_emblema(); E=[m for m,_ in o['marcas']]+o['aro']+o['pluma']+o['grieta']+o['ojo']; ms+=[m.mover(e=emb,p=(0,ye,0)) for m in E]
    if sub: ms+=[m.mover(p=(0,ys,0)) for m in texto3d(sub,.21)]+[caja((1.15,.012,.02),(x,ys+.105,0),.003,(*OR,0),'oroL') for x in(-2.62,2.62)]+[cincel(LT.rombo(x,ys+.105,.05),.03,.9,.04,(*OR,0),'oroL') for x in(-1.95,1.95)]
    X=L-[3.885,.5]+[0,yp]; return ms,X
def brillos(w,X,k=1.,emb=.86,ye=1.42):
    n=len(X[2:-2]); w.puntos=[((x,y,.30),.75,np.array([1.,.60,.26])*.42*k) for x,y in X[4:-3:5]]+[((0,ye+.1*emb,.35),.8,np.array([.5,.75,1.])*.7*k),((0,ye-.4*emb,.3),.6,np.array([1.,.6,.25])*.5*k),((0,ye+1.25*emb,.3),.5,np.array([.6,.85,1.])*.6*k)]
    def fx(w_,R,c,Z): w_.chispa(R,c,Z,np.stack([X[2:-2,0],X[2:-2,1],np.full(n,-.12)],1),.30,np.array([1.,.50,.20])*.15*k); w_.chispa(R,c,Z,[(0,ye+.1*emb,.14),(0,ye+1.25*emb,.12),(0,ye,-.3)],np.array([.40,.42,1.35]),np.array([[.35,.6,1.1],[.40,.68,1.25],[.045,.035,.05]])*k)
    return fx
def alfa(w,im):
    """png con transparencia: cubre donde hay geometria o luz"""
    Z=cv2.resize((w.Z.reshape(im.shape[0]*2,-1)>0).astype(np.float32),(im.shape[1],im.shape[0]),interpolation=cv2.INTER_AREA); a=im.max(2).astype(np.float32)/255; 
    if Z is not None: a=np.maximum(np.clip((a**.8-.05)/.95,0,1),Z)
    c=np.clip(im/np.maximum(a,1e-3)[...,None],0,255); return np.dstack([c,a*255]).astype(np.uint8)
if __name__=='__main__':
    D='/orion/juego/logo/salida/'; b=lambda im:cv2.cvtColor(im,cv2.COLOR_RGBA2BGRA if im.shape[2]==4 else cv2.COLOR_RGB2BGR)
    def nuevo(W,H_): w=estudio(W,H_); mats_logo(w); w.piso=[]; w.reflejo=None; luces_logo(w); return w
    w=nuevo(2400,1350); ms,X=bloque(); im=w.render(ms,Cam((.0,.60,11.2),(0,.62,0),30.),brillos(w,X)); cv2.imwrite(D+'logo-fondo-oscuro.png',b(im))
    w.fondo[:]=0; w.niebla_=(0.,0.,12.); w.pos.update(vin=0.,grano=0.); im=w.render(ms,Cam((.0,.60,11.2),(0,.62,0),30.),brillos(w,X)); cv2.imwrite(D+'logo-transparente.png',b(alfa(w,im)))
    w=nuevo(1024,1024); w.fondo[3:6]=(.030,.020,.034); o=mallas_emblema(); ms=[m for m,_ in o['marcas']]+o['aro']+o['pluma']+o['grieta']+o['ojo']; w.puntos=[((0,.10,.35),.9,np.array([.5,.75,1.])*.8),((0,-.4,.3),.7,np.array([1.,.6,.25])*.6),((0,1.25,.3),.6,np.array([.6,.85,1.])*.6)]
    fx=lambda w_,R,c,Z:w_.chispa(R,c,Z,[(0,.1,.14),(0,1.25,.12),(0,.0,-.4)],np.array([.46,.50,1.9]),np.array([[.35,.6,1.1],[.40,.68,1.25],[.085,.050,.075]])); cm=Cam((0,0,6.1),(0,-.02,0),32.); im=w.render(ms,cm,fx); cv2.imwrite(D+'icono-1024.png',b(im)); w.fondo[:]=0; w.niebla_=(0.,0.,12.); w.pos.update(vin=0.,grano=0.); im=w.render(ms,cm,fx); cv2.imwrite(D+'emblema-transparente.png',b(alfa(w,im)))
    # vectores
    s,i,L,G=LT.partida(); E=LT.emblema(); 
    for nom,c1,c2,fo in(('logo-oro','#e2b765','#8fd0ff',''),('logo-blanco','#ffffff','#ffffff','')):
        e=130; ox=600-3.885*e; oy=760; f=lambda g,e,x,y:f'<path fill-rule="evenodd" d="{LT.d_svg(g,e,x,y)}"/>'
        from matplotlib.textpath import TextPath; from matplotlib.font_manager import FontProperties
        fp=FontProperties(fname='/orion/juego/fuentes/MarcellusSC-Regular.ttf'); x=0; ds=[]
        for ch in 'LOS 33 TRAZOS':
            if ch==' ': x+=16; continue
            tp=TextPath((0,0),ch,size=34,prop=fp); bb=tp.get_extents(); P=tp.to_polygons(closed_only=True); ds.append((x-bb.x0,P)); x+=bb.width+10
        tx=''.join('<path fill-rule="evenodd" d="'+''.join('M'+'L'.join('%.1f %.1f'%(600-(x-10)/2+q[0]+dx,842-q[1]) for q in p[:-1])+'Z' for p in P)+'"/>' for dx,P in ds)
        open(D+nom+'.svg','w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1200 900"><title>ARCANUM, los 33 trazos</title><g fill="{c1}">'+''.join(f(g,e,ox,oy) for g in s+i)+''.join(f(g,165,600,290) for g in E['marcas'][1:]+[E['aro'],E['aro2'],E['pluma']])+tx+f'<path d="M250 829h180v2h-180zM770 829h180v2h-180z"/></g><g fill="{c2}">'+f(E['marcas'][0],165,600,290)+f(E['ojo'],165,600,290)+'</g></svg>')
