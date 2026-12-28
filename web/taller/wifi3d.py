"""wifi3d.py ancho muestras : el Wi-Fi como un sistema solar. En el centro la señal, los equipos en sus órbitas y el que no se conoce, en ámbar"""
import sys; sys.path.insert(0,'/orion/web/r4'); from taller3d import *
W=int(sys.argv[1]); MU=int(sys.argv[2]); me=metal(True); vi=vidrio(True); am=ambar(True); osc=mat('osc','#1b2a78',.16,.55,1.); linea=brillo('li','#9cc0ff',1.5); lin2=brillo('l2','#ffb36b',2.6); aro_=brillo('ar','#7fb0ff',2.2)
E0=d(33)   # cuánto se mira desde arriba
def toro(r,g,m,z=0,x=0,y=0):
    bpy.ops.mesh.primitive_torus_add(major_radius=r,minor_radius=g,major_segments=220,minor_segments=10,location=(x,y,z)); o=bpy.context.object; o.data.materials.append(m); [setattr(p,'use_smooth',True) for p in o.data.polygons]; return o
def base(x,y,r,borde,z=-.10):
    bpy.ops.mesh.primitive_cylinder_add(radius=r,depth=.10,vertices=128,location=(x,y,z)); o=bpy.context.object; b=o.modifiers.new('b','BEVEL'); b.width=.035; b.segments=5; b.limit_method='ANGLE'; [setattr(p,'use_smooth',True) for p in o.data.polygons]; o.data.materials.append(osc); toro(r*.86,.016,borde,z+.052,x,y)
def parado(n,x,y,e,pl,z=0.,gira=0): # el icono de pie, mirando a la cámara
    m=Matrix.Translation((x,y,z+e*.86))@Euler((d(90)-E0*.62,0,d(gira)),'XYZ').to_matrix().to_4x4()@Matrix.Scale(e,4); grupo(icono(n,pl,me),m)
for r in (1.62,2.52): toro(r,.014,linea)
base(0,0,.92,aro_); toro(1.12,.02,aro_,-.10); parado('wifi-high',0,-.05,1.02,vi,.02,-10)
for n,r,a,e in (('device-mobile',1.62,210,.60),('laptop',1.62,-20,.64),('television-simple',2.52,130,.72),('speaker-hifi',2.52,180,.60),('game-controller',2.52,42,.66)):
    x,y=r*math.cos(d(a)),r*math.sin(d(a)); base(x,y,e*.92,aro_); parado(n,x,y,e,vi,0,-14 if x<0 else -18)
x,y=2.52*math.cos(d(-64)),2.52*math.sin(d(-64)); base(x,y,.60,lin2); toro(.78,.02,lin2,-.12,x,y); parado('question',x,y,.68,am,0,-14)
c=bpy.data.curves.new('r','CURVE'); c.dimensions='3D'; c.bevel_depth=.022; s=c.splines.new('POLY'); s.points.add(1); k=1.12/2.52; s.points[0].co=(x*k,y*k,-.08,1); k=1-.78/2.52; s.points[1].co=(x*k,y*k,-.08,1); c.materials.append(lin2); S.collection.objects.link(bpy.data.objects.new('r',c))
for r,a in ((1.62,60),(1.62,120),(2.52,88),(2.52,-8),(2.52,-112),(1.62,-95)): # los datos que van y vienen
    bpy.ops.mesh.primitive_uv_sphere_add(radius=.045,location=(r*math.cos(d(a)),r*math.sin(d(a)),0),segments=24,ring_count=12); bpy.context.object.data.materials.append(brillo('p','#eaf2ff',5))
mundo(2.4); luz((-4.5,-6,7),(0,0,0),5,3,'#ffffff',1100); luz((6,-2,2),(0,0,0),1.2,6,'#8a5bff',900); luz((-6,-1.5,1.),(0,0,0),1,5,'#ff9a4a',420); luz((0,6,5),(0,0,0),7,1.6,'#6fb4ff',900)
D=15.5; camara((0,-D*math.cos(E0),D*math.sin(E0)+.25),(0,-.05,.30),80,W,int(W*.80),MU); saca('wifi')
