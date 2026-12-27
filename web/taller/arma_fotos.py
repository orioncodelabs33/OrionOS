"""arma_fotos.py : pasa los renders, los cielos y los cuadros a las imagenes que usa la web"""
from PIL import Image, ImageFilter
import json,os,sys
R='/orion/web/r3/'; O='/orion/orionos-web/i/'; os.makedirs(O+'mg',exist_ok=True)
def g(im,n,q=78,w=None,**k):
    if w and im.width!=w: im=im.resize((w,round(im.height*w/im.width)),Image.LANCZOS)
    im.save(O+n+'.webp',quality=q,method=6,**k); print(n,im.size,os.path.getsize(O+n+'.webp')>>10,'KB')
for q in ('rigel','nebulosa','saiph','bellatrix','eclipse','betelgeuse'):
    for a,b in((R+'s_%s.webp'%q,'c_%s'%q),(R+'v_%s.webp'%q,'c_%s_m'%q)): open(O+b+'.webp','wb').write(open(a,'rb').read())
def rgba(f): return Image.open(R+f).convert('RGBA')
if os.path.exists(R+'portada_b.png') and Image.open(R+'portada_b.png').width==1800:
    a=rgba('portada_a.png'); g(a,'e_tele',80,1800,alpha_quality=80); g(a,'e_tele_m',78,940,alpha_quality=78)
    b=rgba('portada_b.png'); x0,y0,x1,y1=b.getchannel('A').point(lambda v:255 if v>6 else 0).getbbox(); x0-=2;y0-=2;x1+=2;y1+=2; c=b.crop((x0,y0,x1,y1)); g(c,'e_cel',84); W,H=b.size
    json.dump(dict(l=round(x0/W*100,3),t=round(y0/H*100,3),w=round((x1-x0)/W*100,3),h=round((y1-y0)/H*100,3)),open(R+'e_cel.json','w')); print(open(R+'e_cel.json').read())
for n,d,w in(('cel_ctrl','p_ctrl',820),('cel_inst','p_inst',820),('cel_ori','p_ori',820)):
    if os.path.exists(R+n+'.png') and Image.open(R+n+'.png').width==860:
        im=rgba(n+'.png'); im=im.crop(im.getchannel('A').point(lambda v:255 if v>6 else 0).getbbox()); g(im,d,84,min(w,im.width))
if os.path.exists(R+'sola.png') and Image.open(R+'sola.png').width==1600: s=rgba('sola.png'); g(s,'t_sola',78,1600); g(s,'t_sola_m',76,860)
if os.path.exists(R+'marco_cel.png') and Image.open(R+'marco_cel.png').width==700: g(rgba('marco_cel.png'),'p_marco',82,560)
g(Image.open(R+'antes.png').convert('RGB'),'a_antes',76,1400); g(Image.open(R+'tv_inicio.png').convert('RGB'),'a_orion',80,1400)
for i,t in enumerate(('atardecer','aurora','bosque','oceano')): g(Image.open(R+'tv_%s.png'%t).convert('RGB'),'tm_%d'%(i+1),76,840)
g(Image.open(R+'vj_15.3.png').convert('RGB'),'v_agujero',74,1500); n=Image.open(R+'vj_47.6.png').convert('RGB'); g(n,'v_nubes',76,1600); g(Image.open(R+'vj_40.6.png').convert('RGB'),'v_tierra',74,1200)
g(Image.open(R+'logo_arc.png').convert('RGB').crop((330,60,1590,1010)),'arc_logo',80,900)
for i in range(33): Image.open(R+'m/m_%02d.png'%i).convert('RGB').save(O+'mg/%02d.webp'%i,quality=74,method=6)
print('magos',sum(os.path.getsize(O+'mg/%02d.webp'%i) for i in range(33))>>10,'KB')
for a,n in(('/orion/inst/app/res/mipmap-xxxhdpi/ic_launcher.png','ic_inst'),('/orion/remote/res/mipmap-xxxhdpi/ic_launcher.png','ic_ctrl')): g(Image.open(a).convert('RGBA'),n,88)
