import bpy,sys,time,math,json
sys.path.insert(0,'/orion/guia/b3d'); import modelos as mo
from mathutils import Matrix,Vector,Euler
d=math.radians; QUE=sys.argv[1]; ANCHO=int(sys.argv[2]); MU=int(sys.argv[3])
mo.nuevo(); S=bpy.context.scene
def nodos(m): return m.node_tree.nodes,m.node_tree.links
def pantalla(n,img,e,brillo=.10):
    """pantalla prendida: la imagen emite luz y ademas refleja apenas, como un vidrio"""
    m=bpy.data.materials.new(n); m.use_nodes=True; N,L=nodos(m); N.clear(); o=N.new('ShaderNodeOutputMaterial'); em=N.new('ShaderNodeEmission'); t=N.new('ShaderNodeTexImage'); t.image=bpy.data.images.load(img); t.extension='EXTEND'; em.inputs[1].default_value=e; L.new(t.outputs[0],em.inputs[0])
    g=N.new('ShaderNodeBsdfGlossy'); g.inputs['Roughness'].default_value=.05; ad=N.new('ShaderNodeMixShader'); fr=N.new('ShaderNodeFresnel'); fr.inputs[0].default_value=1.45; mu=N.new('ShaderNodeMath'); mu.operation='MULTIPLY'; mu.inputs[1].default_value=brillo*6; L.new(fr.outputs[0],mu.inputs[0]); L.new(mu.outputs[0],ad.inputs[0]); L.new(em.outputs[0],ad.inputs[1]); L.new(g.outputs[0],ad.inputs[2]); L.new(ad.outputs[0],o.inputs[0]); return m
def grupo(objs,pos,rot,esc):
    e=bpy.data.objects.new('g',None); S.collection.objects.link(e)
    for o in objs: o.parent=e
    e.matrix_world=mo.M@(Matrix.Translation(pos)@Euler(rot,'XYZ').to_matrix().to_4x4()@Matrix.Scale(esc,4))@mo.M.inverted(); return e
def luz(pos,mira,w,h,col,e,ver=True):
    l=bpy.data.lights.new('a','AREA'); l.shape='RECTANGLE'; l.size=w; l.size_y=h; l.color=col; l.energy=e; o=bpy.data.objects.new('a',l); S.collection.objects.link(o)
    P=(mo.M@Vector((*pos,1))).to_3d(); T=(mo.M@Vector((*mira,1))).to_3d(); o.location=P; o.rotation_euler=(T-P).to_track_quat('-Z','Y').to_euler(); return o
def tinte(n,c,ro,me=1.):
    m=bpy.data.materials.get(n); b=next(x for x in m.node_tree.nodes if x.type=='BSDF_PRINCIPLED'); b.inputs['Base Color'].default_value=(*c,1); b.inputs['Roughness'].default_value=ro; b.inputs['Metallic'].default_value=me
def tele(img,e=1.15):
    t=mo.tele(); tinte('tv_cuerpo',(.42,.47,.62),.26); tinte('tv_marco',(.20,.23,.33),.22); tinte('tv_pata',(.50,.56,.72),.24); p=next(o for o in t if o.name.startswith('tv_pantalla')); mo.uvplano(p,3.2,1.8); p.data.materials.clear(); p.data.materials.append(pantalla('tvp',img,e,.02)); return t
def celu(img,e=1.0):
    c=mo.celular(); tinte('ce_marco',(.62,.68,.84),.20); tinte('ce_tecla',(.62,.68,.84),.24); P=mo.contorno(mo.PW-.040,mo.PH-.040,.104,2.5,26); q=mo.prisma('ce_pant',P,.0392,.0402,pantalla('cep',img,e,.10)); mo.uvplano(q,mo.PW-.040,mo.PH-.040); c.append(q)
    return c
def piso(y,r0=.55,r1=1.0,cx=0,cz=.35,rx=2.3,rz=1.75):
    """vidrio negro que refleja y se desvanece hacia los bordes"""
    bpy.ops.mesh.primitive_plane_add(size=14); f=bpy.context.object; f.matrix_world=mo.M@Matrix.Translation((0,y,0))@Euler((d(-90),0,0)).to_matrix().to_4x4(); m=bpy.data.materials.new('piso'); m.use_nodes=True; N,L=nodos(m); b=next(x for x in N if x.type=='BSDF_PRINCIPLED'); o=next(x for x in N if x.type=='OUTPUT_MATERIAL')
    b.inputs['Base Color'].default_value=(.004,.006,.018,1); b.inputs['Roughness'].default_value=.16; b.inputs['IOR'].default_value=1.9; b.inputs['Coat Weight'].default_value=1.; b.inputs['Coat IOR'].default_value=1.7; b.inputs['Coat Roughness'].default_value=.035
    g=N.new('ShaderNodeNewGeometry'); s=N.new('ShaderNodeSeparateXYZ'); L.new(g.outputs['Position'],s.inputs[0])
    def ma(op,a,bb):
        k=N.new('ShaderNodeMath'); k.operation=op
        for i,v in enumerate((a,bb)):
            if v is None: continue
            if isinstance(v,(int,float)): k.inputs[i].default_value=v
            else: L.new(v,k.inputs[i])
        return k.outputs[0]
    X=ma('DIVIDE',ma('SUBTRACT',s.outputs[0],cx),rx); Z=ma('DIVIDE',ma('ADD',s.outputs[1],cz),rz); r=ma('SQRT',ma('ADD',ma('MULTIPLY',X,X),ma('MULTIPLY',Z,Z)),None)
    k=N.new('ShaderNodeMapRange'); k.interpolation_type='SMOOTHERSTEP'; k.inputs['From Min'].default_value=r0; k.inputs['From Max'].default_value=r1; k.inputs['To Min'].default_value=1; k.inputs['To Max'].default_value=0; L.new(r,k.inputs['Value'])
    t=N.new('ShaderNodeBsdfTransparent'); mi=N.new('ShaderNodeMixShader'); L.new(k.outputs[0],mi.inputs[0]); L.new(t.outputs[0],mi.inputs[1]); L.new(b.outputs[0],mi.inputs[2]); L.new(mi.outputs[0],o.inputs[0]); f.data.materials.append(m); return f
def camara(pos,ancho,dist,alto_px,ancho_px,shy=0,shx=0):
    c=bpy.data.cameras.new('c'); o=bpy.data.objects.new('c',c); S.collection.objects.link(o); S.camera=o; c.sensor_fit='HORIZONTAL'; c.sensor_width=36; c.lens=36*dist/ancho; c.shift_y=shy; c.shift_x=shx; o.location=(mo.M@Vector((*pos,1))).to_3d(); o.rotation_euler=(d(90),0,0); return o
w=bpy.data.worlds.new('w'); S.world=w; w.use_nodes=True; bg=next(n for n in w.node_tree.nodes if n.type=='BACKGROUND'); bg.inputs[0].default_value=(.010,.018,.050,1); bg.inputs[1].default_value=.9
S.render.engine='CYCLES'; S.cycles.samples=MU; S.cycles.use_denoising=True; S.cycles.use_adaptive_sampling=True; S.cycles.adaptive_threshold=.02; S.cycles.max_bounces=6; S.cycles.transparent_max_bounces=6; S.render.film_transparent=True; S.view_settings.view_transform='Standard'; S.render.use_persistent_data=True; S.render.image_settings.file_format='PNG'; S.render.image_settings.color_mode='RGBA'; S.render.image_settings.color_depth='8'
def saca(n,wpx,hpx):
    S.render.resolution_x=wpx; S.render.resolution_y=hpx; S.render.filepath='/orion/web/r3/'+n+'.png'; a=time.time(); bpy.ops.render.render(write_still=True); print('RENDER',n,wpx,hpx,round(time.time()-a,1),flush=True)
R='/orion/web/r3/'; C='/orion/web/cap/'
def proy(x,y,z):
    from bpy_extras.object_utils import world_to_camera_view as wv
    v=wv(S,S.camera,(mo.M@Vector((x,y,z,1))).to_3d()); return [round(v.x*100,3),round((1-v.y)*100,3)]
if QUE in('base','luz','ref'):
    # la portada en capas: la tele apagada, la luz que tira su pantalla y el reflejo del celular. En la web cada una va a su profundidad
    from PIL import Image as PI; import numpy as np
    H=int(ANCHO*.70); an=3.86; di=9.; Y=-.9-.24
    if QUE=='base':
        t=tele(R+'negra.png',0.); grupo(t,(0,0,0),(0,0,0),1); f=piso(Y,.50,1.0,0,.45,2.25,1.55)
        luz((-2.6,3.0,3.4),(0,-.4,.4),2.4,1.6,(.84,.91,1),62); luz((3.6,1.0,.2),(1.2,-.4,.5),.5,2.6,(.36,.55,1),58); luz((-3.8,.4,1.2),(-.8,-.8,1),.5,2.4,(1,.66,.42),26); luz((0,3.1,-1.1),(0,.9,0),4.6,.6,(.62,.76,1),95); luz((3.3,.6,-1.2),(1.6,0,0),.4,2.6,(.42,.6,1),40); luz((-3.3,.6,-1.2),(-1.6,0,0),.4,2.6,(.42,.6,1),40)
    if QUE=='luz':
        y,x=np.mgrid[0:180,0:320]; q=1-.42*np.clip(np.hypot((x-160)/190,(y-84)/120),0,1)**1.6; PI.fromarray((np.dstack([q]*3)*255).astype('uint8')).save(R+'nuevo/blanca.png')
        t=tele(R+'nuevo/blanca.png',1.25); grupo(t,(0,0,0),(0,0,0),1); f=piso(Y,.50,1.0,0,.45,2.25,1.55); bg.inputs[1].default_value=0
    if QUE=='ref':
        ce=celu(C+'orion.png',1.0); e=grupo(ce,(1.37,Y+.635,.66),(d(-7),d(-20),d(-1.5)),.765); bpy.context.view_layer.update()
        E=mo.M@Matrix.Translation((0,2*Y,0))@Matrix.Diagonal((1,-1,1,1))@mo.M.inverted(); e.matrix_world=E@e.matrix_world
        for p,m,w_,h_,co,en in (((-2.6,3.0,3.4),(0,-.4,.4),2.4,1.6,(.84,.91,1),62),((3.6,1.0,.2),(1.2,-.4,.5),.5,2.6,(.36,.55,1),58),((0,3.1,-1.1),(0,.9,0),4.6,.6,(.62,.76,1),95)): luz((p[0],2*Y-p[1],p[2]),(m[0],2*Y-m[1],m[2]),w_,h_,co,en)
    camara((0,.34,di),an,di,H,ANCHO,shy=(-.34-.36)/an); S.render.resolution_x=ANCHO; S.render.resolution_y=H; bpy.context.view_layer.update(); saca('nuevo/h_'+QUE,ANCHO,H)

if QUE=='sola':
    from PIL import Image as PI, ImageFilter
    im=PI.open(R+'tv_inicio.png').convert('RGB').resize((192,108)).filter(ImageFilter.GaussianBlur(22)); im=PI.blend(im,PI.new('RGB',im.size,(26,40,92)),.62); im.save(R+'neutra.png')
    t=tele(R+'neutra.png',1.3); grupo(t,(0,0,0),(0,0,0),1); Y=-.9-.24; f=piso(Y,.45,1.0,0,.35,2.15,1.25)
    luz((-2.6,3.0,3.4),(0,-.4,.4),2.4,1.6,(.84,.91,1),55); luz((0,3.1,-1.1),(0,.9,0),4.6,.6,(.62,.76,1),95); luz((3.3,.6,-1.2),(1.6,0,0),.4,2.6,(.42,.6,1),40); luz((-3.3,.6,-1.2),(-1.6,0,0),.4,2.6,(.42,.6,1),40)
    H=int(ANCHO*.655); an=3.5; di=9.; camara((0,.34,di),an,di,H,ANCHO,shy=(-.34-.215)/an); S.render.resolution_x=ANCHO; S.render.resolution_y=H; bpy.context.view_layer.update(); print('PANT',json.dumps([proy(-1.6,.9,.0125),proy(1.6,-.9,.0125)])); saca('sola',ANCHO,H)
def luces_cel(s=1):
    luz((-2.2*s,2.4,3.0),(0,0,0),1.2,2.4,(.88,.93,1),46); luz((2.6*s,.4,.4),(0,0,0),.35,3.0,(.40,.58,1),66); luz((-2.5*s,-.3,-.2),(0,0,0),.3,2.6,(1,.70,.46),30); luz((0,2.6,-1.0),(0,.5,0),2.2,.4,(.60,.74,1),46)
if QUE in('ctrl','inst','ori','jue'):
    im,ry,rz,rx={'ctrl':(C+'control.png',26,-7,-9),'inst':(R+'inst.png',-26,7,-9),'ori':(C+'orion.png',-22,5,-8),'jue':(C+'juegos.png',24,-6,-8)}[QUE]
    ce=celu(im,1.0); grupo(ce,(0,0,0),(d(rx),d(ry),d(rz)),1); luces_cel(1 if ry>0 else -1); di=7.; an=1.24; H=int(ANCHO*1.5); camara((0,0,di),an,di,H,ANCHO); saca('cel_'+QUE,ANCHO,H)
if QUE=='marco':
    from PIL import Image as PI; PI.new('RGB',(64,128),(4,5,13)).save(R+'negra.png'); ce=celu(R+'negra.png',1.0); grupo(ce,(0,0,0),(0,0,0),1); luces_cel(); di=9.; an=mo.PW+.05; H=int(ANCHO*(mo.PH+.05)/an); camara((0,0,di),an,di,H,ANCHO); S.render.resolution_x=ANCHO; S.render.resolution_y=H; bpy.context.view_layer.update(); w2,h2=(mo.PW-.040)/2,(mo.PH-.040)/2; print('PANT',json.dumps([proy(-w2,h2,.0402),proy(w2,-h2,.0402)])); saca('marco_cel',ANCHO,H)
