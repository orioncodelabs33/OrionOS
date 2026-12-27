"""Los 33 sellos: el gesto que se dibuja en el celular para lanzar el ataque final. Coordenadas -1..1, y hacia arriba.
Cada sello es una lista de trazos (1 a 3); el primero es el que el juego compara con el dedo."""
import numpy as np, math
P=np.array; T=2*math.pi
def arco(cx,cy,r,a0,a1,n=40,ry=None): a=np.linspace(math.radians(a0),math.radians(a1),n); return np.stack([cx+r*np.cos(a),cy+(ry or r)*np.sin(a)],1)
def esp(r0,r1,a0,vueltas,n=90,cx=0,cy=0): t=np.linspace(0,1,n); a=math.radians(a0)+t*vueltas*T; r=r0+(r1-r0)*t; return np.stack([cx+r*np.cos(a),cy+r*np.sin(a)],1)
def pol(*p): return P(p,float)
def J(*l): return np.concatenate(l)
def onda(y,am,n,x0=-.85,x1=.85,m=60): x=np.linspace(x0,x1,m); return np.stack([x,y+am*np.sin((x-x0)/(x1-x0)*T*n)],1)
SELLOS={
1:[J(arco(0,.15,.62,60,-240),pol((0,.77),(0,-.95))),pol((-.28,-.62),(0,-.95),(.28,-.62))],                        # Nadir: ancla que cae
2:[pol((-.55,-.85),(-.55,.45),(-.85,.45),(-.80,.80),(.80,.80),(.85,.45),(.55,.45),(.55,-.85))],                       # Dolmen
3:[J(onda(.35,.22,1.5),onda(-.30,.22,1.5)[::-1])],                                                                     # Duna
4:[pol((.35,.95),(-.45,.05),(.10,.05),(-.35,-.95),(.60,.25),(.05,.25),(.35,.95))],                                     # Zyra
5:[J(esp(.05,.62,0,1.75,cx=.05,cy=.15),pol((.05,-.47),(-.9,-.55)))],                                                   # Siroco
6:[arco(-.75,0,.45,-60,60),arco(-.75,0,.90,-55,55),arco(-.75,0,1.35,-48,48)],                                          # Eco
7:[J(arco(-.05,-.35,.55,-90,-215,30),pol((-.35,.25),(-.05,.95),(.15,.35),(.38,.55)),arco(-.02,-.35,.56,35,-90,30))],   # Ascua
8:[pol((-.95,-.75),(-.30,.40),(-.12,.18),(.10,.42),(.30,.40),(.95,-.75),(-.95,-.75)),pol((0,.55),(0,.95))],            # Caldera
9:[J(arco(-.40,-.25,.42,250,70),arco(.02,.18,.45,150,10),arco(.45,-.22,.40,80,-90),pol((.45,-.62),(-.45,-.65)))],      # Hollin
10:[pol((0,.95),(0,-.95)),pol((-.82,.47),(.82,-.47)),pol((-.82,-.47),(.82,.47))],                                       # Escar
11:[J(pol((0,.60),(0,-.80)),arco(0,-.15,.65,-90,-10,24)),arco(0,-.15,.65,-90,-170,24),J(arco(0,.76,.16,-90,270,24))],  # Abisal
12:[onda(.50,.13,1.5),onda(0,.13,1.5,-.65,.95),onda(-.50,.13,1.5)],                                                     # Bruma
13:[J(pol((0,-.95),(0,-.10)),arco(0,.38,.50,-90,270,50)),pol((0,-.45),(.42,-.12)),pol((0,-.60),(-.38,-.32))],          # Ceiba
14:[J(pol((-.16,-.90),(-.16,.05),(-.85,.05)),arco(0,.05,.85,180,0,40,.80),pol((.16,.05),(.16,-.90)))],                 # Micelia
15:[pol((-.70,.90),(-.35,-.85)),pol((-.10,.95),(.12,-.90)),pol((.45,.90),(.62,-.80))],                                  # Jauria
16:[J(arco(0,0,.85,50,310,60),arco(.42,0,.70,240,120,40))],                                                            # Ombra
17:[arco(0,.42,.95,215,325,40),J(pol((-.55,-.32),(-.70,-.62))),J(pol((0,-.55),(0,-.90)),pol((0,-.90),(0,-.90)))],      # Vigilia
18:[J(arco(-.33,0,.60,0,360,60)),arco(.33,0,.60,180,540,60)],                                                          # Antifaz
19:[J(arco(0,0,.48,90,450,50),pol((0,.48),(0,.95))),pol((.48,0),(.95,0)),pol((-.48,0),(-.95,0))],                     # Cenit
20:[pol((-.80,-.62),(0,.82),(.80,-.62),(-.80,-.62)),pol((-1.,.15),(-.25,.02))],                                        # Prisma
21:[pol((-.25,-.95),(-.12,.30),(.12,.30),(.25,-.95),(-.25,-.95)),pol((.12,.48),(.95,.80)),pol((-.12,.48),(-.95,.80))], # Faro
22:[pol((-.60,.90),(.60,.90),(-.60,-.90),(.60,-.90),(-.60,.90))],                                                      # Ayer
23:[J(pol((-.95,-.30),(-.55,.35),(-.40,-.35),(0,.35),(.15,-.35),(.55,.35),(.95,-.30)))],                              # Sutura
24:[pol((-.65,-.65),(-.65,.65),(.65,.65),(.65,-.65),(-.65,-.65)),pol((-.30,-.30),(.30,.30))],                          # Azar
25:[J(arco(-.62,.42,.20,-45,-300,24),arco(-.42,.62,.20,150,-60,24),pol((.42,-.28),(.62,-.42)),arco(.62,-.62,.20,60,-150,24),pol((.28,-.42),(-.62,.42)))], # Osario
26:[J(pol((-.80,-.62),(-.50,-.40)),arco(0,.20,.50,180,0,30,.62),pol((.50,-.40),(.80,-.62),(-.80,-.62))),arco(0,-.66,.17,180,360,16)], # Requiem
27:[J(pol((0,.95),(-.46,.02)),arco(0,-.32,.57,143,397,50),pol((.46,.02),(0,.95)))],                                    # Carmin
28:[pol((-.75,.85),(.75,.85),(.75,.30),(-.75,.30),(-.75,.85)),pol((0,.30),(0,-.95))],                                  # Yunque
29:[P([((.62 if (k//2)%2 else .92)*math.cos(k/24*T),(.62 if (k//2)%2 else .92)*math.sin(k/24*T)) for k in range(25)]),arco(0,0,.28,0,360,30)], # Tuerca
30:[J(pol((0,.95),(-.45,-.10)),arco(0,-.22,.46,165,270,16),pol((0,-.68)),arco(0,-.22,.46,270,375,16),pol((.45,-.10),(0,.95))),pol((0,.95),(0,-.95))], # Kaelum
31:[pol((-.95,-.62),(.95,.62))],                                                                                      # Yermo: una sola raya
32:[pol((-.85,.85),(.85,-.85)),pol((.85,.85),(-.85,-.85))],                                                            # El Borrador
33:[pol((.42,.82),(-.38,.70),(-.16,.02),(-.48,-.85),(.52,-.72),(.16,.10),(.42,.82)),pol((-.16,.02),(.16,.10))],        # Orion
}
if __name__=='__main__':
    import cairocffi as ca,sys; sys.path.insert(0,'/orion/juego/datos'); from magos import M; from PIL import Image,ImageDraw,ImageFont
    C=170; W,H=C*11,(C+34)*3; S=ca.ImageSurface(ca.FORMAT_RGB24,W,H); c=ca.Context(S); c.set_source_rgb(.045,.04,.06); c.paint(); c.set_line_cap(1); c.set_line_join(1)
    for n in range(1,34):
        i,j=(n-1)//3,(n-1)%3; cx,cy=C*(i+.5),(C+34)*j+C*.52; col=M[n-1]['col'] if n!=31 else M[n-1]['col2']; r=[int(col[k:k+2],16)/255 for k in(1,3,5)]
        for w,a in((15,.16),(8,.30),(4,1.)):
            c.set_line_width(w); c.set_source_rgba(*[v+(1-v)*(.35 if a==1 else 0) for v in r],a)
            for t in SELLOS[n]:
                for k,(x,y) in enumerate(t): (c.line_to if k else c.move_to)(cx+x*C*.33,cy-y*C*.33)
                c.stroke()
    a=np.frombuffer(S.get_data(),np.uint8).reshape(H,W,4)[...,2::-1]; im=Image.fromarray(a.copy()); d=ImageDraw.Draw(im); f=ImageFont.truetype('/orion/juego/fuentes/MarcellusSC-Regular.ttf',21)
    for n in range(1,34): i,j=(n-1)//3,(n-1)%3; d.text((C*(i+.5),(C+34)*j+C+8),M[n-1]['nombre'].replace('El Borrador','Borrador'),font=f,fill=(214,204,186),anchor='mm')
    im.save('/orion/juego/logo/salida/sellos.png'); print(im.size)
