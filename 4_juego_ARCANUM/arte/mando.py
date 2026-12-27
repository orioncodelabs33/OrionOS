import re,sys
L=sys.argv[1]
def ic(n,s,c='#fff',w=1.7):
    t=open(f'{L}/{n}.svg').read(); t=re.sub(r'<!--.*?-->','',t,flags=re.S); t=re.sub(r'width="24"',f'width="{s}"',t,1); t=re.sub(r'height="24"',f'height="{s}"',t,1); return t.replace('currentColor',c).replace('stroke-width="2"',f'stroke-width="{w}"')
est='radial-gradient(1px 1px at 12% 22%,#fff9,transparent),radial-gradient(1px 1px at 31% 71%,#fff8,transparent),radial-gradient(1.5px 1.5px at 58% 18%,#fff9,transparent),radial-gradient(1px 1px at 72% 62%,#fff7,transparent),radial-gradient(1px 1px at 88% 30%,#fff8,transparent),radial-gradient(1px 1px at 44% 40%,#fff6,transparent),radial-gradient(1.5px 1.5px at 22% 88%,#fff6,transparent)'
def b(x,y,d,ico,t,sub,fill,brd,big=False):
    return f'<div class=b style="left:{x-d/2}px;top:{y-d/2}px;width:{d}px;height:{d}px;background:{fill};border-color:{brd}">{ic(ico,int(d*.3))}<b style="font-size:{int(d*.135)}px">{t}</b></div>'
V='#7a4dff'
A=f'''<div class=tel><div class=pan style="background:{est},radial-gradient(900px 500px at 18% 60%,#3a1f8a66,transparent),radial-gradient(900px 500px at 88% 50%,#2a1a6a66,transparent),#080512">
<div class=aro style="left:150px;top:215px;width:330px;height:330px"></div><div class=aro2 style="left:215px;top:280px;width:200px;height:200px"></div><div class=pal style="left:285px;top:300px"></div>
<div class=pildora style="left:560px;top:56px;opacity:.38">{ic('flame',30)}<span>Forma</span></div><div class="pildora on" style="left:750px;top:56px">{ic('zap',30)}<span>Ruptura</span></div>
<div class=quien><i></i>Nadir</div>
{b(1090,470,178,'sword','Golpe','', 'linear-gradient(160deg,#8d63ff,#5426d9)','#b79bffcc')}
{b(1292,372,164,'sparkles','Magia','','rgba(122,77,255,.28)','#a98bff99')}
{b(1106,268,150,'chevrons-up','Salto','','rgba(255,255,255,.07)','#ffffff3a')}
{b(1290,572,140,'shield','Guardia','','rgba(255,255,255,.07)','#ffffff3a')}
</div></div>'''
# sello: espiral que cae hacia un punto
import math
pts=[];N=120
for i in range(N+1):
    t=i/N; a=-1.9+t*math.pi*3.1; r=236*(1-t)**.9+10; pts.append((700+math.cos(a)*r*1.45,352+math.sin(a)*r))
def path(p): return 'M'+' L'.join(f'{x:.1f} {y:.1f}' for x,y in p)
k=int(N*.64); fx,fy=pts[k]
B=f'''<div class=tel><div class=pan style="background:{est},radial-gradient(640px 420px at 50% 50%,#4a22c477,transparent),#06040f"><svg width=1400 height=704 style="position:absolute;inset:0"><defs><filter id=g x=-50% y=-50% width=200% height=200%><feGaussianBlur stdDeviation=13 /></filter><filter id=g2 x=-200% y=-200% width=500% height=500%><feGaussianBlur stdDeviation=26 /></filter></defs>
<path d="{path(pts)}" fill=none stroke="#ffffff30" stroke-width=26 stroke-linecap=round stroke-linejoin=round /><path d="{path(pts)}" fill=none stroke="#ffffff66" stroke-width=2.5 stroke-dasharray="2 14" stroke-linecap=round />
<path d="{path(pts[:k+1])}" fill=none stroke="#8a55ff" stroke-width=34 stroke-linecap=round stroke-linejoin=round filter=url(#g) /><path d="{path(pts[:k+1])}" fill=none stroke="#cdb4ff" stroke-width=15 stroke-linecap=round stroke-linejoin=round /><path d="{path(pts[:k+1])}" fill=none stroke="#fff" stroke-width=5 stroke-linecap=round stroke-linejoin=round />
<circle cx=700 cy=352 r=17 fill=#0b0616 stroke="#cdb4ff" stroke-width=4 /><circle cx={fx} cy={fy} r=52 fill="#b08cff" filter=url(#g2) /><circle cx={fx} cy={fy} r=34 fill="#ffffff22" stroke=#fff stroke-width=3 /></svg>
<div class=sello><b>Punto Cero</b><span>Seguí el trazo</span></div><div class=tiempo><i style="width:38%"></i></div><div class=prec><b>94</b><span>precisión</span></div></div></div>'''
open('mando.html','w').write(f'''<!DOCTYPE html><meta charset=utf8><style>@font-face{{font-family:JB;src:url(Jakarta-Bold.ttf)}}@font-face{{font-family:JM;src:url(Jakarta-Medium.ttf)}}@font-face{{font-family:JL;src:url(Jakarta-Light.ttf)}}*{{box-sizing:border-box}}body{{margin:0;width:1600px;height:1700px;background:radial-gradient(1200px 900px at 50% 25%,#efe6fb,#d9cdef);font-family:JM;color:#fff;-webkit-font-smoothing:antialiased}}
.tel{{position:absolute;left:78px;width:1444px;height:748px;border-radius:92px;background:linear-gradient(150deg,#3b3650,#100d1a 30%,#1d1930);padding:22px;box-shadow:0 40px 70px -20px #2b155f88,inset 0 0 0 2px #ffffff26}}.tel:nth-of-type(1){{top:66px}}.tel:nth-of-type(2){{top:886px}}.pan{{position:relative;width:1400px;height:704px;border-radius:72px;overflow:hidden}}
.b{{position:absolute;border-radius:50%;border:2.5px solid;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:6px}}.b b{{font-family:JB;font-weight:400}}
.aro{{position:absolute;border-radius:50%;border:2.5px solid #ffffff22;background:#ffffff08}}.aro2{{position:absolute;border-radius:50%;border:2px dashed #ffffff1f}}.pal{{position:absolute;width:142px;height:142px;border-radius:50%;background:radial-gradient(circle at 38% 32%,#c4acff,#6a3df0 60%,#4a22c4);box-shadow:0 14px 40px #7a4dff88,inset 0 0 0 3px #ffffff44}}
.pildora{{position:absolute;height:74px;padding:0 28px 0 22px;border-radius:40px;border:2.5px solid #ffffff44;display:flex;align-items:center;gap:12px;font:28px JB}}.on{{background:linear-gradient(120deg,#ff9a3d,#e0562b);border-color:#ffd3a0;box-shadow:0 0 46px #ff8a3d99}}
.quien{{position:absolute;left:92px;top:66px;font:32px JB;display:flex;align-items:center;gap:14px}}.quien i{{width:20px;height:20px;border-radius:50%;background:#a678ff;box-shadow:0 0 18px #a678ff}}
.sello{{position:absolute;left:88px;top:70px}}.sello b{{display:block;font:44px JB}}.sello span{{font-size:26px;opacity:.7}}.tiempo{{position:absolute;left:88px;bottom:70px;width:1224px;height:12px;border-radius:9px;background:#ffffff1f}}.tiempo i{{display:block;height:100%;border-radius:9px;background:linear-gradient(90deg,#8a55ff,#e6d6ff)}}.prec{{position:absolute;right:88px;top:56px;text-align:right}}.prec b{{display:block;font:82px/1 JL;font-weight:400}}.prec span{{font-size:24px;opacity:.7}}</style>{A}{B}<script>document.fonts.ready.then(()=>document.title='LISTO')</script>''')
