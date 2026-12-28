"""iconos3d.py nombre[,nombre] tam muestras [mat] : los iconos de la web en 3D. Placa de vidrio atras, trazo de metal perlado adelante, y el cielo de Orion como reflejo"""
import bpy,sys,re,math,time,os
from mathutils import Matrix,Vector,Euler
PH='/orion/ico/x_phosphor-icons-core-2.1.1/package/assets/duotone/'; R='/orion/web/r4/'; d=math.radians
L=sys.argv[1].split(','); T=int(sys.argv[2]); MU=int(sys.argv[3]); VAR=sys.argv[4] if len(sys.argv)>4 else 'a'; SAL=sys.argv[5] if len(sys.argv)>5 else 'o'
bpy.ops.wm.read_factory_settings(use_empty=True); S=bpy.context.scene
import addon_utils; addon_utils.enable('io_curve_svg')
def lin(h): return tuple(((v/12.92) if v<=.04045 else ((v+.055)/1.055)**2.4) for v in (int(h[i:i+2],16)/255 for i in (1,3,5)))
def mat(n,c,ro,me,coat=0,em=None,ei=0,alfa=1,tr=0,ior=1.45,irid=0):
    m=bpy.data.materials.new(n); m.use_nodes=True; b=next(x for x in m.node_tree.nodes if x.type=='BSDF_PRINCIPLED'); q=b.inputs
    q['Base Color'].default_value=(*lin(c),1); q['Roughness'].default_value=ro; q['Metallic'].default_value=me; q['Coat Weight'].default_value=coat; q['Coat Roughness'].default_value=.04; q['IOR'].default_value=ior; q['Alpha'].default_value=alfa; q['Transmission Weight'].default_value=tr
    if em: q['Emission Color'].default_value=(*lin(em),1); q['Emission Strength'].default_value=ei
    if irid and 'Thin Film Thickness' in q: q['Thin Film Thickness'].default_value=irid; q['Thin Film IOR'].default_value=1.6
    return m
def degrade(m,c1,c2,em=0):
    """color que cambia de arriba a abajo, en el espacio del icono"""
    N,K=m.node_tree.nodes,m.node_tree.links; b=next(x for x in N if x.type=='BSDF_PRINCIPLED'); g=N.new('ShaderNodeNewGeometry'); s=N.new('ShaderNodeSeparateXYZ'); mr=N.new('ShaderNodeMapRange'); r=N.new('ShaderNodeValToRGB'); mr.inputs['From Min'].default_value=-1; mr.inputs['From Max'].default_value=1; r.color_ramp.elements[0].color=(*lin(c2),1); r.color_ramp.elements[1].color=(*lin(c1),1); K.new(g.outputs['Position'],s.inputs[0]); K.new(s.outputs[2],mr.inputs['Value']); K.new(mr.outputs[0],r.inputs[0]); K.new(r.outputs[0],b.inputs['Base Color'])
    if em: K.new(r.outputs[0],b.inputs['Emission Color']); b.inputs['Emission Strength'].default_value=em
    return m
if VAR=='a': TR=degrade(mat('tr','#dfe9ff',.16,.55,1.),'#f4f8ff','#8fb0ff',.10); PL=mat('pl','#2b56d8',.12,0,1.,'#2f62ff',.35,.62)
elif VAR=='b': TR=degrade(mat('tr','#dfe9ff',.09,1.,.6,irid=420),'#ffffff','#a9c0ff',.04); PL=mat('pl','#3a63ff',.05,0,1.,'#3b6bff',.5,.5)
elif VAR=='c': TR=degrade(mat('tr','#7fa8ff',.2,.15,1.),'#cfe0ff','#5d86ff',.22); PL=mat('pl','#16308f',.1,.2,1.,'#1d46d0',.2,.8)
elif VAR=='d': TR=degrade(mat('tr','#ffffff',.13,.86,1.,irid=390),'#ffffff','#b9ccff',.05); PL=degrade(mat('pl','#3a63ff',.06,0,1.,alfa=.82),'#6d9dff','#5226ef',.34)
else: TR=degrade(mat('tr','#ffffff',.17,.6,1.,irid=440),'#ffffff','#9fbcff',.10); PL=degrade(mat('pl','#3a63ff',.05,0,1.,alfa=.86),'#5f97ff','#4a1fe0',.42)
AMB=degrade(mat('amb','#ffb36b',.06,0,1.,alfa=.86),'#ffc98a','#e0621c',.34) if VAR in 'de' else None
def trae(f,mt,z0,al,bi):
    a=set(bpy.data.objects); bpy.ops.import_curve.svg(filepath=f); n=[o for o in bpy.data.objects if o not in a]
    for o in n:
        c=o.data; c.dimensions='2D'; c.fill_mode='BOTH'; c.extrude=al/ESC; c.bevel_depth=bi/ESC; c.offset=-bi/ESC*.9; c.bevel_resolution=5; c.resolution_u=20; c.materials.clear(); c.materials.append(mt); o.matrix_world=Matrix.Translation((-1.,-1.,z0))@Matrix.Scale(ESC,4)@o.matrix_world
    return n
ESC=2/(256*0.000282222)
w=bpy.data.worlds.new('w'); S.world=w; w.use_nodes=True; N,K=w.node_tree.nodes,w.node_tree.links; bg=next(n for n in N if n.type=='BACKGROUND'); e=N.new('ShaderNodeTexEnvironment'); e.image=bpy.data.images.load(R+'cielo_env.png'); K.new(e.outputs[0],bg.inputs[0]); bg.inputs[1].default_value=1.5 if VAR in 'abc' else 2.6
def luz(p,m,a,b,c,en):
    l=bpy.data.lights.new('l','AREA'); l.shape='RECTANGLE'; l.size=a; l.size_y=b; l.color=lin(c); l.energy=en; o=bpy.data.objects.new('l',l); S.collection.objects.link(o); o.location=p; o.rotation_euler=(Vector(m)-Vector(p)).to_track_quat('-Z','Y').to_euler(); return o
# el icono mira a +Y negativa: x derecha, z arriba
luz((-3.0,-4.4,4.4),(0,0,0),3.4,2.2,'#ffffff',400); luz((4.2,-1.6,.8),(0,0,0),.9,4.4,'#8a5bff',420); luz((-4.0,-1.0,-2.2),(0,0,0),.7,3.2,'#ff9a4a',260); luz((.6,2.4,3.6),(0,0,0),4.2,1.0,'#6fb4ff',300); luz((2.2,-5.2,-3.4),(0,0,0),2.4,1.2,'#5f8dff',120)
c=bpy.data.cameras.new('c'); co=bpy.data.objects.new('c',c); S.collection.objects.link(co); S.camera=co; c.lens=85; co.location=(0,-6.6,0); co.rotation_euler=(d(90),0,0); c.sensor_width=36
S.render.engine='CYCLES'; S.cycles.samples=MU; S.cycles.use_denoising=True; S.cycles.use_adaptive_sampling=True; S.cycles.adaptive_threshold=.02; S.cycles.max_bounces=6; S.cycles.transparent_max_bounces=8; S.render.film_transparent=True; S.view_settings.view_transform='Standard'; S.render.use_persistent_data=True; S.render.resolution_x=S.render.resolution_y=T; S.render.image_settings.file_format='PNG'; S.render.image_settings.color_mode='RGBA'
for n in L:
    s=open(PH+n+'-duotone.svg').read(); ca=re.search(r'(<svg[^>]*>)',s).group(1); ps=re.findall(r'<path[^>]*/>',s); pl=[p for p in ps if 'opacity' in p]; tr=[p for p in ps if 'opacity' not in p]
    ob=[]
    for k,(q,mt,z,al,bi) in enumerate(((pl,AMB if n in ('shield-warning','question') and AMB else PL,-.10,.034,.026 if n!='user-circle' else .004),(tr,TR,.03,.085 if VAR in 'de' else .055,.034))):
        if not q: continue
        f=R+'svg/%s_%d.svg'%(n,k); open(f,'w').write(ca.replace('fill="currentColor"','')+''.join(re.sub(r'opacity="[^"]*"','',x) for x in q)+'</svg>'); ob+=trae(f,mt,z,al,bi)
    g=bpy.data.objects.new('g',None); S.collection.objects.link(g)
    for o in ob: o.parent=g
    g.matrix_world=Euler((d(90-16),0,d(-28)),'XYZ').to_matrix().to_4x4()@Matrix.Scale(1.2,4)
    S.render.filepath=R+SAL+'/%s.png'%n; a=time.time(); bpy.ops.render.render(write_still=True); print('RENDER',n,round(time.time()-a,1),flush=True)
    for o in ob+[g]: bpy.data.objects.remove(o,do_unlink=True)
