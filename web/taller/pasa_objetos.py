"""pasa_objetos.py : lleva los objetos 3D terminados a la web, recortados y al mismo tamaño visual"""
from PIL import Image,ImageFilter
import glob,os,json,shutil
R='/orion/web/r4/'; O='/orion/orionos-web/i/'; os.makedirs(O+'o',exist_ok=True); t=0; n=0
def caja(im,u=5): return im.getchannel('A').point(lambda v:255 if v>u else 0).getbbox()
for f in sorted(glob.glob(R+'o/*.png')):
    k=os.path.basename(f)[:-4]
    if k in ('laptop','game-controller','speaker-hifi','question'): continue # solo se usan adentro de la escena del Wi-Fi
    im=Image.open(f).convert('RGBA'); im=im.crop(caja(im)); T=240; m=T-10; e=min(m/im.width,m/im.height); im=im.resize((round(im.width*e),round(im.height*e)),Image.LANCZOS); q=Image.new('RGBA',(T,T),(0,0,0,0)); q.paste(im,((T-im.width)//2,(T-im.height)//2)); q.save(O+'o/%s.webp'%k,quality=84,alpha_quality=88,method=6); t+=os.path.getsize(O+'o/%s.webp'%k); n+=1
print(n,'objetos',t>>10,'KB')
def g(im,k,w=None,q=84,**a):
    if w: im=im.resize((w,round(im.height*w/im.width)),Image.LANCZOS)
    im.save(O+k+'.webp',quality=q,method=6,**a); print(k,im.size,os.path.getsize(O+k+'.webp')>>10,'KB'); return im.size
if os.path.exists(R+'wifi.png') and Image.open(R+'wifi.png').width>=900: im=Image.open(R+'wifi.png').convert('RGBA'); som=Image.new('RGBA',im.size,(8,3,30,0)); som.putalpha(im.getchannel('A').filter(ImageFilter.GaussianBlur(26)).point(lambda v:int(v*.62))); base=Image.new('RGBA',im.size,(8,3,30,0)); base.paste(som,(0,40)); base.alpha_composite(im); g(base,'o/wifi',940,84,alpha_quality=86)
if os.path.exists(R+'huella.png') and Image.open(R+'huella.png').height>=800: im=Image.open(R+'huella.png').convert('RGBA'); b=caja(im); im=im.crop(b); print('huella',g(im,'o/huella',min(620,im.width),84,alpha_quality=88)); shutil.copy(R+'huella.json','/orion/web/src/huella.json')
P='/orion/web/r3/nuevo/'
if all(os.path.exists(P+x) for x in ('h_base.png','h_luz.png','h_ref.png')):
    import numpy as np
    a=Image.open(P+'h_base.png').convert('RGBA'); g(a,'p3_tele',1800,82,alpha_quality=84); g(a,'p3_tele_m',1100,80,alpha_quality=82)
    l=np.asarray(Image.open(P+'h_luz.png').convert('RGBA')).astype(float)/255; v=(l[...,:3]@np.array([.27,.6,.13]))*l[...,3]; v=np.clip(v*2.1,0,1)**.86; H,W=v.shape; x0,y0,x1,y1=[int(z) for z in (.0849*W,.0334*H,.9151*W,.7005*H)]; v[y0+3:y1-3,x0+3:x1-3]=0; q=np.zeros((H,W,4),np.uint8); q[...,:3]=255; q[...,3]=(v*255).astype(np.uint8); g(Image.fromarray(q),'p3_luz',900,70,alpha_quality=80)
    # el celular con su reflejo exacto, que se pierde hacia abajo
    b=Image.open(P+'portada_b.png').convert('RGBA'); r=Image.open(P+'h_ref.png').convert('RGBA'); w,h=b.size; bb=caja(b); ra=np.asarray(r).astype(float); yy=np.arange(h)[:,None]; pie=bb[3]; k=np.clip(1-(yy-pie+18)/150.,0,1)**1.6*.34; ra[...,3]*=k; from PIL import ImageFilter; rr=Image.fromarray(ra.astype(np.uint8)).filter(ImageFilter.GaussianBlur(1.6)); c=Image.new('RGBA',(w,h),(0,0,0,0)); c.alpha_composite(rr); c.alpha_composite(b); x=caja(c,3); x=(x[0]-2,x[1]-2,x[2]+2,min(h,x[3]+2)); c=c.crop(x); s=g(c,'p3_cel',None,86,alpha_quality=88); g(c,'p3_cel_m',216,86,alpha_quality=88); json.dump(dict(l=round(x[0]/w*100,3),t=round(x[1]/h*100,3),w=round((x[2]-x[0])/w*100,3),h=round((x[3]-x[1])/h*100,3),px=s[0],py=s[1],pm=216),open('/orion/web/src/e_cel.json','w')); print(open('/orion/web/src/e_cel.json').read())
