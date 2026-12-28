"""taller3d.py : lo comun de los objetos 3D de la web. Vidrio azul y violeta, borde de metal, y de reflejo el cielo de Orion"""
import bpy,sys,re,math,time,os
from mathutils import Matrix,Vector,Euler
PH='/orion/ico/x_phosphor-icons-core-2.1.1/package/assets/duotone/'; R='/orion/web/r4/'; d=math.radians
bpy.ops.wm.read_factory_settings(use_empty=True); S=bpy.context.scene
import addon_utils; addon_utils.enable('io_curve_svg')
def lin(h): return tuple(((v/12.92) if v<=.04045 else ((v+.055)/1.055)**2.4) for v in (int(h[i:i+2],16)/255 for i in (1,3,5)))
def mat(n,c,ro,me,coat=0,em=None,ei=0,alfa=1,irid=0):
    m=bpy.data.materials.new(n); m.use_nodes=True; q=next(x for x in m.node_tree.nodes if x.type=='BSDF_PRINCIPLED').inputs
    q['Base Color'].default_value=(*lin(c),1); q['Roughness'].default_value=ro; q['Metallic'].default_value=me; q['Coat Weight'].default_value=coat; q['Coat Roughness'].default_value=.04; q['Alpha'].default_value=alfa
    if em: q['Emission Color'].default_value=(*lin(em),1); q['Emission Strength'].default_value=ei
    if irid: q['Thin Film Thickness'].default_value=irid; q['Thin Film IOR'].default_value=1.6
    return m
def degrade(m,c1,c2,em=0,obj=False):
    """color que cambia de arriba a abajo. obj: en el espacio de cada objeto"""
    N,K=m.node_tree.nodes,m.node_tree.links; b=next(x for x in N if x.type=='BSDF_PRINCIPLED'); g=N.new('ShaderNodeTexCoord' if obj else 'ShaderNodeNewGeometry'); s=N.new('ShaderNodeSeparateXYZ'); mr=N.new('ShaderNodeMapRange'); r=N.new('ShaderNodeValToRGB'); mr.inputs['From Min'].default_value=0 if obj else -1; mr.inputs['From Max'].default_value=1; r.color_ramp.elements[0].color=(*lin(c2),1); r.color_ramp.elements[1].color=(*lin(c1),1); K.new(g.outputs['Generated' if obj else 'Position'],s.inputs[0]); K.new(s.outputs[1 if obj else 2],mr.inputs['Value']); K.new(mr.outputs[0],r.inputs[0]); K.new(r.outputs[0],b.inputs['Base Color'])
    if em: K.new(r.outputs[0],b.inputs['Emission Color']); b.inputs['Emission Strength'].default_value=em
    return m
def brillo(n,c,e):
    m=bpy.data.materials.new(n); m.use_nodes=True; N,K=m.node_tree.nodes,m.node_tree.links; N.clear(); o=N.new('ShaderNodeOutputMaterial'); x=N.new('ShaderNodeEmission'); x.inputs[0].default_value=(*lin(c),1); x.inputs[1].default_value=e; K.new(x.outputs[0],o.inputs[0]); return m
def metal(obj=False): return degrade(mat('tr','#ffffff',.13,.86,1.,irid=390),'#ffffff','#b9ccff',.05,obj)
def vidrio(obj=False): return degrade(mat('pl','#3a63ff',.06,0,1.,alfa=.82),'#6d9dff','#5226ef',.34,obj)
def ambar(obj=False): return degrade(mat('amb','#ffb36b',.06,0,1.,alfa=.86),'#ffc98a','#e0621c',.42,obj)
ESC=2/(256*0.000282222)
def icono(n,placa,traza,peso='duotone'):
    """el dibujo de la web hecho objeto: la mancha es la placa de vidrio y las lineas son el borde de metal. Mide 2 x 2, mirando a +Z"""
    s=open(PH.replace('duotone',peso)+n+'-%s.svg'%peso).read(); ca=re.search(r'(<svg[^>]*>)',s).group(1); ps=re.findall(r'<path[^>]*/>',s); pl=[p for p in ps if 'opacity' in p]; tr=[p for p in ps if 'opacity' not in p]; ob=[]
    for k,(q,mt,z,al,bi) in enumerate(((pl,placa,-.10,.034,.026),(tr,traza,.03,.085,.034))):
        if not q: continue
        f=R+'svg/%s_%d.svg'%(n,k); open(f,'w').write(ca.replace('fill="currentColor"','')+''.join(re.sub(r'opacity="[^"]*"','',x) for x in q)+'</svg>'); a=set(bpy.data.objects); bpy.ops.import_curve.svg(filepath=f)
        for o in [o for o in bpy.data.objects if o not in a]:
            c=o.data; c.dimensions='2D'; c.fill_mode='BOTH'; c.extrude=al/ESC; c.bevel_depth=bi/ESC; c.offset=-bi/ESC*.9; c.bevel_resolution=5; c.resolution_u=20; c.materials.clear(); c.materials.append(mt); o.matrix_world=Matrix.Translation((-1.,-1.,z))@Matrix.Scale(ESC,4)@o.matrix_world; ob.append(o)
    return ob
def grupo(ob,m):
    g=bpy.data.objects.new('g',None); S.collection.objects.link(g)
    for o in ob: o.parent=g
    g.matrix_world=m; return g
def mundo(f=2.6):
    w=bpy.data.worlds.new('w'); S.world=w; w.use_nodes=True; N,K=w.node_tree.nodes,w.node_tree.links; bg=next(n for n in N if n.type=='BACKGROUND'); e=N.new('ShaderNodeTexEnvironment'); e.image=bpy.data.images.load(R+'cielo_env.png'); K.new(e.outputs[0],bg.inputs[0]); bg.inputs[1].default_value=f
def luz(p,m,a,b,c,en):
    l=bpy.data.lights.new('l','AREA'); l.shape='RECTANGLE'; l.size=a; l.size_y=b; l.color=lin(c); l.energy=en; o=bpy.data.objects.new('l',l); S.collection.objects.link(o); o.location=p; o.rotation_euler=(Vector(m)-Vector(p)).to_track_quat('-Z','Y').to_euler(); return o
def luces(k=1):
    luz((-3.0,-4.4,4.4),(0,0,0),3.4,2.2,'#ffffff',400*k); luz((4.2,-1.6,.8),(0,0,0),.9,4.4,'#8a5bff',420*k); luz((-4.0,-1.0,-2.2),(0,0,0),.7,3.2,'#ff9a4a',260*k); luz((.6,2.4,3.6),(0,0,0),4.2,1.0,'#6fb4ff',300*k); luz((2.2,-5.2,-3.4),(0,0,0),2.4,1.2,'#5f8dff',120*k)
def camara(p,m,lente,w,h,mu):
    c=bpy.data.cameras.new('c'); o=bpy.data.objects.new('c',c); S.collection.objects.link(o); S.camera=o; c.lens=lente; c.sensor_width=36; o.location=p; o.rotation_euler=(Vector(m)-Vector(p)).to_track_quat('-Z','Y').to_euler()
    S.render.engine='CYCLES'; S.cycles.samples=mu; S.cycles.use_denoising=True; S.cycles.use_adaptive_sampling=True; S.cycles.adaptive_threshold=.02; S.cycles.max_bounces=6; S.cycles.transparent_max_bounces=10; S.render.film_transparent=True; S.view_settings.view_transform='Standard'; S.render.resolution_x=w; S.render.resolution_y=h; S.render.image_settings.file_format='PNG'; S.render.image_settings.color_mode='RGBA'; return o
def saca(n):
    S.render.filepath=R+n+'.png'; a=time.time(); bpy.ops.render.render(write_still=True); print('RENDER',n,round(time.time()-a,1),flush=True)
