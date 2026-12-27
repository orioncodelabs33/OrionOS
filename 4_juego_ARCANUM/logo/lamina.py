"""Lamina de los 33: una fila por casa. Vertical para el celular y apaisada para la PC."""
import sys,cv2,numpy as np,cairocffi as ca,ctypes; sys.path.insert(0,'/orion/juego/datos')
from PIL import Image,ImageDraw,ImageFont
from magos import M,CASAS
F='/orion/juego/fuentes/'; ft=lambda n,t:ImageFont.truetype(F+n,t)
D=sys.argv[1]; SAL='/orion/juego/logo/salida/'
def hx(c): c=c.lstrip('#'); return tuple(int(c[i:i+2],16) for i in(0,2,4))
def claro(c,k=.45): return tuple(int(v+(255-v)*k) for v in hx(c))
def celda(m,W,H):
    im=cv2.cvtColor(cv2.imread(f"{D}/{m['n']:02d}.png"),cv2.COLOR_BGR2RGB); im=cv2.resize(im,(W,H),interpolation=cv2.INTER_AREA).astype(np.float32); y=np.linspace(0,1,H)[:,None,None]; im*=1-.88*np.clip((y-.72)/.28,0,1)**1.1; p=Image.fromarray(im.astype(np.uint8)); d=ImageDraw.Draw(p); k=W/480; cx=W/2
    d.text((cx,H-92*k),m['nombre'].upper(),font=ft('MarcellusSC-Regular.ttf',int(40*k)),fill=(248,240,224),anchor='mm'); d.text((cx,H-54*k),m['titulo'],font=ft('IMFeENit28P.ttf',int(23*k)),fill=(206,196,178),anchor='mm'); d.text((cx,H-24*k),m['magia'].upper(),font=ft('Marcellus-Regular.ttf',int(17*k)),fill=claro(m['col'] if sum(hx(m['col']))>220 else m['col2']),anchor='mm'); d.text((22*k,30*k),f"{m['n']:02d}",font=ft('Marcellus-Regular.ttf',int(20*k)),fill=claro(m['col'] if sum(hx(m['col']))>220 else m['col2'],.3),anchor='lm'); return np.asarray(p)
def lamina(cols,W,H,cab,nom,q=90):
    logo=Image.open(SAL+'logo-transparente.png'); G=8; fil=[M[i:i+3] for i in range(0,33,3)]
    if cols==3:
        fr=int(W*.13); TW=3*W+4*G; TH=cab+11*(H+fr+G)+60; T=Image.new('RGB',(TW,TH),(9,8,12)); d=ImageDraw.Draw(T); lw=int(TW*.86); L=logo.resize((lw,int(lw*logo.height/logo.width)),Image.LANCZOS); T.paste(L,((TW-lw)//2,(cab-L.height)//2+6),L); y=cab
        for f in fil:
            c=claro(f[0]['col'],.35); ca_=CASAS[f[0]['casa']][0]; nm=(f"CASA DE {('LA ' if ca_ not in('Alba','Hueso') else 'EL ')}{ca_.upper()}".replace('DE EL','DEL') if ca_!='Sin Tinta' else 'SIN TINTA'); fo=ft('MarcellusSC-Regular.ttf',int(fr*.42)); w=d.textlength(nm,font=fo); d.text((TW/2,y+fr*.52),nm,font=fo,fill=(226,190,120),anchor='mm'); [d.line([(TW/2+s*(w/2+24),y+fr*.52),(TW/2+s*(TW/2-24),y+fr*.52)],fill=(96,78,50),width=2) for s in(-1,1)]; y+=fr
            for i,m in enumerate(f): T.paste(Image.fromarray(celda(m,W,H)),(G+i*(W+G),y))
            y+=H+G
    else:
        TW=11*W+12*G; TH=cab+3*(H+G)+G; T=Image.new('RGB',(TW,TH),(9,8,12)); lh=int(cab*1.15); L=logo.resize((int(lh*logo.width/logo.height),lh),Image.LANCZOS); T.paste(L,((TW-L.width)//2,(cab-lh)//2),L)
        for i,m in enumerate(M): T.paste(Image.fromarray(celda(m,W,H)),(G+(i//3)*(W+G),cab+(i%3)*(H+G)))
    T.save(nom,quality=q,subsampling=0); print(nom,T.size)
if __name__=='__main__':
    lamina(3,480,640,730,SAL+'los-33-magos.jpg',88); lamina(11,420,560,520,SAL+'los-33-magos-apaisado.jpg',90)
