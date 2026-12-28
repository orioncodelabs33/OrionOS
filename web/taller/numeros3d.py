"""numeros3d.py tam muestras : 1, 2 y 3 de los tres pasos"""
import sys; sys.path.insert(0,'/orion/web/r4'); from taller3d import *
T=int(sys.argv[1]); MU=int(sys.argv[2]); me=metal(); vi=vidrio(); f=bpy.data.fonts.load(R+'orion700.ttf'); mundo(); luces(); camara((0,-6.6,0),(0,0,0),85,T,T,MU)
for n in '123':
    ob=[]
    for k in (0,1):
        t=bpy.data.curves.new('t','FONT'); t.body=n; t.font=f; t.size=2.35; t.align_x='CENTER'; t.align_y='CENTER'; t.resolution_u=24
        if k: t.fill_mode='NONE'; t.bevel_depth=.062; t.bevel_resolution=8; t.materials.append(me)
        else: t.fill_mode='BOTH'; t.extrude=.05; t.bevel_depth=.02; t.offset=-.02; t.materials.append(vi)
        o=bpy.data.objects.new('t',t); S.collection.objects.link(o); ob.append(o)
    g=grupo(ob,Euler((d(90-14),0,d(-26)),'XYZ').to_matrix().to_4x4()); saca('o/n'+n)
    for o in ob+[g]: bpy.data.objects.remove(o,do_unlink=True)
