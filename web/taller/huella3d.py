"""huella3d.py alto muestras : la huella del instalador en relieve. Sale de las 64 letras de su SHA-256: si cambia el archivo, cambia el dibujo"""
import sys,json; sys.path.insert(0,'/orion/web/r4'); from taller3d import *
H=int(sys.argv[1]); MU=int(sys.argv[2]); h=json.load(open('/orion/web/versiones.json'))['apks'][0]['h']; me=metal(); vi=degrade(mat('ph','#2f55ff',.10,0,.55,alfa=.93),'#4377ff','#3310c4',.20)
q=[int(x,16) for x in h]; K=1/118; g=[]
for i in range(16): # la misma cuenta que huella() en armar.py
    a,b,c_,e=q[i*4:i*4+4]; rx=5+i*5.7; ry=7.5+i*7.5; cor=sorted([(a*22.5+i*7)%360,(c_*22.5+i*19+90)%360]); an=[9+b*1.25,9+e*1.25]
    for x,y in [(cor[0]+an[0]/2,cor[1]-an[1]/2),(cor[1]+an[1]/2,cor[0]+360-an[0]/2)]:
        if y-x<8: continue
        P=[]
        for k in range(int((y-x)/2)+2):
            t=math.radians(min(y,x+k*2)); u=1+.03*math.sin(3*t+i*.55)+.018*math.sin(5*t-i*.8+a); s=max(0,math.sin(t)); X=math.cos(t)*rx*u*(1+.2*s*i/16); Y=8-i*.5+math.sin(t)*ry*u*(1+.05*s*i/16)
            if (X/80)**2+(Y/113)**2<=1: P.append((X,-Y))
            elif P: g.append(P); P=[]
        if len(P)>1: g.append(P)
def alto(x,y): return .17*(1-(x/90)**2-(y/126)**2)   # la yema del dedo, apenas curva
c=bpy.data.curves.new('h','CURVE'); c.dimensions='3D'; c.bevel_depth=1.72*K; c.bevel_resolution=6; c.materials.append(me); ob=[bpy.data.objects.new('h',c)]; S.collection.objects.link(ob[0])
for P in g:
    s=c.splines.new('POLY'); s.points.add(len(P)-1)
    for p,(x,y) in zip(s.points,P): p.co=(x*K,y*K,alto(x,y)+.062,1)
    for x,y in (P[0],P[-1]): bpy.ops.mesh.primitive_uv_sphere_add(radius=1.72*K,location=(x*K,y*K,alto(x,y)+.062),segments=20,ring_count=12); o=bpy.context.object; o.data.materials.append(me); [setattr(p,'use_smooth',True) for p in o.data.polygons]; ob.append(o)
bpy.ops.mesh.primitive_uv_sphere_add(radius=1,segments=160,ring_count=80); o=bpy.context.object; o.scale=(89*K,125*K,.17); o.data.materials.append(vi); [setattr(p,'use_smooth',True) for p in o.data.polygons]; ob.append(o)
bo=bpy.data.curves.new('b','CURVE'); bo.dimensions='3D'; bo.bevel_depth=3.4*K; bo.bevel_resolution=8; bo.materials.append(me); s=bo.splines.new('POLY'); s.points.add(239); s.use_cyclic_u=True
for k,p in enumerate(s.points): t=2*math.pi*k/240; p.co=(math.cos(t)*90*K,math.sin(t)*126*K,0,1)
ob.append(bpy.data.objects.new('b',bo)); S.collection.objects.link(ob[-1])
grupo(ob,Euler((d(90-13),0,d(-24)),'XYZ').to_matrix().to_4x4()); mundo(); luces(.82); camara((0,-6.6,0),(0,0,0),88,int(H*.74),H,MU); saca('huella'); open(R+'huella.json','w').write(json.dumps(dict(h=h)))
