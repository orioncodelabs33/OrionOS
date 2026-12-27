"""arma todos los iconos del instalador desde el mismo dibujo (marca.py)"""
import asyncio,sys; import os; Q=os.path.dirname(os.path.abspath(__file__))+'/'; R=os.path.dirname(os.path.dirname(Q))+'/'; sys.path.insert(0,R+'4_taller/inst/logo'); import marca as K
from playwright.async_api import async_playwright
def svg(t,d,c,vb='0 0 512 512'): return f'<svg xmlns="http://www.w3.org/2000/svg" width="{t}" height="{t}" viewBox="{vb}"><defs>{d}</defs>{c}</svg>'
AD='-128 -128 768 768'   # el icono adaptable: el cuadrado visible es el 66 % del medio
FON='<rect x="-128" y="-128" width="768" height="768" fill="#04050d"/><rect x="-128" y="-128" width="768" height="768" fill="url(#bA)"/><rect x="-128" y="-128" width="768" height="768" fill="url(#hA)"/>'
DA='<linearGradient id="bA" gradientUnits="userSpaceOnUse" x1="0" y1="0" x2="307" y2="512"><stop offset="0" stop-color="#141c44"/><stop offset=".55" stop-color="#090d24"/><stop offset="1" stop-color="#04050d"/></linearGradient><radialGradient id="hA" gradientUnits="userSpaceOnUse" cx="256" cy="236" r="282"><stop offset="0" stop-color="#3b5bff" stop-opacity=".42"/><stop offset="1" stop-color="#3b5bff" stop-opacity="0"/></radialGradient>'
CASA='<rect width="512" height="512" rx="116" fill="url(#bg)"/><rect width="512" height="512" rx="116" fill="url(#ha)"/>'; O=Q; W3=Q+'web/'
L=[(O+'res/drawable-nodpi/ic_bg.png',432,svg(432,DA,FON,AD),0),(O+'res/drawable-nodpi/ic_fg.png',432,svg(432,K.DEF,K.FIG,AD),1),(O+'res/drawable-nodpi/ic_mono.png',432,svg(432,K.DEF,K.MONO,AD),1),(O+'res/mipmap-xxxhdpi/ic_launcher.png',192,svg(192,K.BG+K.DEF,CASA+K.FIG),1),(O+'icono_512.png',512,svg(512,K.BG+K.DEF,CASA+K.FIG),1),('/tmp/logo_instalador_1024.png',1024,svg(1024,K.BG+K.DEF,CASA+K.FIG),1),(O+'res/drawable-nodpi/aviso.png',96,svg(96,K.DEF,K.MONO,'50 60 412 412'),1)]
async def main():
    async with async_playwright() as p:
        b=await p.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox'])
        for n,t,s,o in L:
            g=await b.new_page(viewport={'width':t,'height':t}); await g.set_content(f'<style>body{{margin:0;background:transparent}}svg{{display:block}}</style>{s}'); await g.screenshot(path=n,omit_background=bool(o)); await g.close()
        await b.close()
asyncio.run(main()); open(R+'4_taller/inst/logo/OrionOS-Instalador_logo.svg','w').write(svg(512,K.BG+K.DEF,CASA+K.FIG))
from PIL import Image,ImageDraw
a=Image.open(L[0][0]).convert('RGBA'); f=Image.open(L[1][0]); z=Image.alpha_composite(a,f); o=Image.new('RGB',(1500,470),(24,26,34)); r=Image.open(R+'2_control/res/mipmap-xxxhdpi/ic_launcher.png').convert('RGBA')
def pone(i,t,x,y): q=i.resize((t,t),Image.LANCZOS); o.paste(q,(x,y),q)
def forma(k):
    c=z.crop((72,72,360,360)).resize((768,768),Image.LANCZOS); m=Image.new('L',(768,768),0); d=ImageDraw.Draw(m); d.ellipse((0,0,767,767),fill=255) if k else d.rounded_rectangle((0,0,767,767),176,fill=255); c.putalpha(m); return c
pone(Image.open('/tmp/logo_instalador_1024.png'),400,20,30); pone(r,200,450,40); pone(Image.open(L[3][0]),200,670,40); pone(forma(0),200,890,40); pone(forma(1),200,1110,40); x=450
for t in (96,64,48,32): pone(r,t,x,290); pone(forma(1),t,x+t+14,290); x+=t*2+50
q=Image.open(L[6][0]); o.paste((60,64,80),(1330,60,1460,190)); pone(q,96,1347,77); m=Image.open(L[2][0]); o.paste((200,215,255),(1330,220,1460,350)); k=Image.new('RGBA',m.size,(40,50,110,255)); k.putalpha(m.getchannel('A')); pone(k,170,1310,200); o.save('/tmp/v11_iconos.jpg',quality=93)
