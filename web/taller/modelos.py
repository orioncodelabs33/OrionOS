"""Modelos de la guia: tele, control y celular. Coordenadas propias: x derecha, y arriba, z hacia el que mira."""
import bpy, bmesh, math, os, sys
from mathutils import Matrix, Vector
OUT='/orion/guia/b3d/'
M=Matrix(((1,0,0,0),(0,0,-1,0),(0,1,0,0),(0,0,0,1)))   # (x,y,z) mio -> Blender (x,-z,y)
def nuevo():
    bpy.ops.wm.read_factory_settings(use_empty=True)
def mat(n,c,ro=.5,me=0.,co=0.,cr=.05,em=None,ei=0.,ior=1.5):
    m=bpy.data.materials.new(n); m.use_nodes=True; b=next(x for x in m.node_tree.nodes if x.type=='BSDF_PRINCIPLED')
    b.inputs['Base Color'].default_value=(*[((v/255)/12.92 if v/255<=.04045 else ((v/255+.055)/1.055)**2.4) for v in c],1); b.inputs['Roughness'].default_value=ro; b.inputs['Metallic'].default_value=me; b.inputs['Coat Weight'].default_value=co; b.inputs['Coat Roughness'].default_value=cr; b.inputs['IOR'].default_value=ior
    if em: b.inputs['Emission Color'].default_value=(*em,1); b.inputs['Emission Strength'].default_value=ei
    return m
def contorno(w,h,r,k=2.0,n=18):
    """rectangulo de esquinas redondas; k>2 = superelipse (esquina continua)"""
    P=[]; r=min(r,w/2,h/2)
    for cx,cy,a0 in((w/2-r,h/2-r,0),(-w/2+r,h/2-r,90),(-w/2+r,-h/2+r,180),(w/2-r,-h/2+r,270)):
        for i in range(n+1):
            a=math.radians(a0+90*i/n); c,s=math.cos(a),math.sin(a); P.append((cx+r*math.copysign(abs(c)**(2/k),c),cy+r*math.copysign(abs(s)**(2/k),s)))
    Q=[]
    for p in P:
        if not Q or (p[0]-Q[-1][0])**2+(p[1]-Q[-1][1])**2>1e-10: Q.append(p)
    if (Q[0][0]-Q[-1][0])**2+(Q[0][1]-Q[-1][1])**2<1e-10: Q.pop()
    return Q
def prisma(n,P,z0,z1,m,bf=0.,bt=0.,seg=6,col=None,agujero=None):
    """prisma con borde redondeado adelante (bf) y atras (bt), armado por anillos: normales limpias"""
    bm=bmesh.new(); cx=sum(p[0] for p in P)/len(P); cy=sum(p[1] for p in P)/len(P); N=len(P)
    nor=[]
    for i in range(N):
        a=P[i-1]; b=P[(i+1)%N]; t=(b[0]-a[0],b[1]-a[1]); l=math.hypot(*t) or 1; nor.append((t[1]/l,-t[0]/l))
    def anillo(d,z): return [bm.verts.new((P[i][0]-nor[i][0]*d,P[i][1]-nor[i][1]*d,z)) for i in range(N)]
    R=[]
    if bt>0:
        for j in range(seg+1): a=math.pi/2*j/seg; R.append(anillo(bt*(1-math.sin(a)),z0+bt*(1-math.cos(a))))
    else: R.append(anillo(0,z0))
    if bf>0:
        for j in range(seg+1): a=math.pi/2*j/seg; R.append(anillo(bf*(1-math.cos(a)),z1-bf*(1-math.sin(a))))
    else: R.append(anillo(0,z1))
    for a,b in zip(R,R[1:]):
        for i in range(N): bm.faces.new((a[i],a[(i+1)%N],b[(i+1)%N],b[i]))
    bm.faces.new(R[-1]); bm.faces.new(R[0][::-1]); bmesh.ops.recalc_face_normals(bm,faces=bm.faces)
    return cierra(n,bm,m,col)
def torno(n,perfil,m,x=0,y=0,z=0,seg=96,col=None):
    """solido de revolucion alrededor de z; perfil [(radio,z)...]"""
    bm=bmesh.new(); R=[]
    for r,h in perfil:
        if r<1e-6: R.append([bm.verts.new((x,y,z+h))])
        else: R.append([bm.verts.new((x+r*math.cos(2*math.pi*i/seg),y+r*math.sin(2*math.pi*i/seg),z+h)) for i in range(seg)])
    for a,b in zip(R,R[1:]):
        for i in range(seg):
            j=(i+1)%seg
            if len(a)==1 and len(b)==1: continue
            if len(a)==1: bm.faces.new((a[0],b[i],b[j]))
            elif len(b)==1: bm.faces.new((a[i],a[j],b[0]))
            else: bm.faces.new((a[i],a[j],b[j],b[i]))
    bmesh.ops.recalc_face_normals(bm,faces=bm.faces); return cierra(n,bm,m,col)
def cierra(n,bm,m,col):
    me=bpy.data.meshes.new(n); bm.to_mesh(me); bm.free()
    for p in me.polygons: p.use_smooth=True
    me.materials.append(m); o=bpy.data.objects.new(n,me); (col or bpy.context.scene.collection).objects.link(o)
    # normales duras solo en las caras grandes
    for md in ('w',):
        w=o.modifiers.new('n','WEIGHTED_NORMAL'); w.keep_sharp=False; w.weight=100; w.mode='FACE_AREA'
    o.matrix_world=M@o.matrix_world; return o
def uvplano(o,w,h):
    """uv plana de frente: todo el objeto proyectado en su caja (sirve para la sombra de contacto y los dibujos)"""
    me=o.data; uv=me.uv_layers.new(name='uv')
    for l in me.loops: v=me.vertices[l.vertex_index].co; uv.data[l.index].uv=(v.x/w+.5,v.y/h+.5)
def boton(r,al,b=.03,hueco=0.,seg=8):
    """perfil de boton redondo: canto suave y centro apenas hundido"""
    P=[(r,-.05),(r,al-b)]
    for j in range(1,seg+1): a=math.pi/2*j/seg; P.append((r-b*(1-math.cos(a)),al-b*(1-math.sin(a))))
    for j in range(1,9): q=1-j/8; P.append(((r-b)*q,al-hueco*(1-q*q)))
    return P
def aro(r1,r2,al,b=.04,seg=8):
    P=[(r1,-.05),(r1,al-b)]
    for j in range(1,seg+1): a=math.pi/2*j/seg; P.append((r1+b*(1-math.cos(a)),al-b*(1-math.sin(a))))
    for j in range(1,seg+1): a=math.pi/2*(1-j/seg); P.append((r2-b*(1-math.cos(a)),al-b*(1-math.sin(a))))
    P.append((r2,-.05)); return P

def tele():
    W,H=3.2,1.8; c=[]; bz=.016
    cu=mat('tv_cuerpo',(20,22,28),.34,.92); ma=mat('tv_marco',(9,10,13),.28,.6,.4); vi=mat('tv_vidrio',(3,4,7),.07,0,1.,.02); pa=mat('tv_pata',(58,63,74),.26,1.)
    c.append(prisma('tv_cuerpo',contorno(W+2*bz,H+2*bz+.02,.03,2.2,8),-.055,.0,cu,.006,.012))
    c.append(prisma('tv_marco',contorno(W+2*bz-.004,H+2*bz+.016,.028,2.2,8),-.004,.012,ma,.005,0))
    c.append(prisma('tv_pantalla',contorno(W,H,.012,2.2,6),.006,.0125,vi,.001,0,2))
    c.append(prisma('tv_lomo',contorno(W*.62,H*.52,.12,2.4,10),-.16,-.05,cu,0,.05)); 
    for o in c: pass
    for s in(-1,1):   # patas finas en V
        for q in(-1,1):
            P=[(-.017,0),(.017,0),(.017,.40),(-.017,.40)]; bm=bmesh.new(); vs=[]
            A=Vector((s*W*.36,-H/2-.005,-.03)); B=Vector((s*W*.36+s*.05,-H/2-.235,q*.27+(-.03)))
            t=.017; an=.045
            for p,g in((A,an),(B,an*.8)): vs.append([bm.verts.new((p.x+dx*t,p.y,p.z+dz*g*.5)) for dx,dz in((-1,-1),(1,-1),(1,1),(-1,1))])
            for i in range(4): bm.faces.new((vs[0][i],vs[0][(i+1)%4],vs[1][(i+1)%4],vs[1][i]))
            bm.faces.new(vs[0][::-1]); bm.faces.new(vs[1]); bmesh.ops.recalc_face_normals(bm,faces=bm.faces)
            bmesh.ops.bevel(bm,geom=list(bm.edges),offset=.005,segments=3,profile=.5,affect='EDGES'); c.append(cierra('tv_pata',bm,pa,None))
    return c
RW,RH=.46,1.86   # control
def control():
    c=[]; cp=mat('ct_cuerpo',(222,227,238),.40,0,.25,.25); gr=mat('ct_hueco',(70,78,98),.6); an=mat('ct_aro',(238,242,250),.30,0,.5,.12); ok=mat('ct_ok',(238,242,250),.26,0,.6,.1); bo=mat('ct_boton',(36,42,60),.34,0,.55,.12); bl=mat('ct_inicio',(36,42,60),.34,0,.55,.12); di=mat('ct_dibujo',(255,255,255),.5)
    c.append(prisma('ct_cuerpo',contorno(RW,RH,RW/2,2.25,40),-.085,.075,cp,.055,.07,12))
    z=.075; Y=RH/2-.27
    c.append(torno('ct_hueco',[(.172,-.02),(.172,.0012),(0,.0012)],gr,0,Y,z)); c.append(torno('ct_aro',aro(.082,.166,.016,.010),an,0,Y,z)); c.append(torno('ct_ok',boton(.076,.013,.008,.004),ok,0,Y,z))
    for i,(n,x,y,r) in enumerate([('b_atras',-.098,Y-.30,.056),('b_inicio',.098,Y-.30,.056),('b_voz',0,Y-.44,.056),('b_mudo',-.098,Y-.58,.056),('b_apps',.098,Y-.58,.056)]):
        c.append(torno('ct_hueco_'+n,[(r+.007,-.02),(r+.007,.001),(0,.001)],gr,x,y,z)); c.append(torno('ct_'+n,boton(r,.013,.009,.003),bl if n=='b_inicio' else bo,x,y,z))
    for n,y in(('p_a',Y-.78),('p_b',Y-.90)):
        P=[(px,py+y) for px,py in contorno(.25,.082,.041,2,14)]; c.append(prisma('ct_'+n,P,z-.03,z+.012,bo,.009,0,6))
    P=[(px,py+Y+.215) for px,py in contorno(.052,.052,.026,2,14)]; c.append(prisma('ct_prender',P,z-.03,z+.009,bo,.006,0,6))
    return c
PW,PH=.76,1.62   # celular
def celular():
    c=[]; me=mat('ce_marco',(92,104,140),.24,1.); vi=mat('ce_vidrio',(3,4,8),.06,0,1.,.02); at=mat('ce_atras',(34,44,82),.32,.1,.7,.08); bt=mat('ce_tecla',(92,104,140),.28,1.); le=mat('ce_camara',(8,10,18),.1,.3,1.)
    c.append(prisma('ce_marco',contorno(PW,PH,.125,2.5,26),-.041,.036,me,.013,.013,7))
    c.append(prisma('ce_vidrio',contorno(PW-.012,PH-.012,.119,2.5,26),.028,.0395,vi,.004,0,4))
    c.append(prisma('ce_atras',contorno(PW-.014,PH-.014,.118,2.5,26),-.0445,-.03,at,0,.004,4))
    for y,h in((.36,.22),(.10,.13)): 
        P=[(px,py) for px,py in contorno(.018,h,.008,2,6)]; o=prisma('ce_tecla',P,-.012,.012,bt,.004,.004,3); o.matrix_world=Matrix.Translation((PW/2+.002,0,y))@o.matrix_world; c.append(o)
    c.append(prisma('ce_modulo',[(x-.20,y+.60) for x,y in contorno(.24,.24,.06,2.4,12)],-.062,-.04,at,0,.01,5))
    for x,y in((-.25,.65),(-.15,.55)): c.append(torno('ce_lente',[(.045,.0),(.045,-.008),(.036,-.010),(.034,-.004),(0,-.002)],le,x,y,-.062,48))
    return c
def glb(objs,n):
    bpy.ops.object.select_all(action='DESELECT')
    for o in objs: o.select_set(True)
    bpy.ops.export_scene.gltf(filepath=OUT+n+'.glb',use_selection=True,export_apply=True,export_yup=True,export_format='GLB',export_texcoords=True,export_normals=True)
if __name__=='__main__':
    nuevo(); t=tele(); r=control(); p=celular()
    for o,(w,h) in [(o,(RW,RH)) for o in r]+[(o,(PW,PH)) for o in p]+[(o,(3.2,1.8)) for o in t]: uvplano(o,w,h)
    for l,n in((t,'tele'),(r,'control'),(p,'celular')): glb(l,n)
    bpy.ops.wm.save_as_mainfile(filepath=OUT+'modelos.blend'); print('ok',[len(x) for x in(t,r,p)])
