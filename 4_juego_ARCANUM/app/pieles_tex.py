"""24 telas y superficies (256x256, se repiten) para vestir a los magos: normal xy, brillo (0,5 = igual) y mascara (reflejo o luz propia). Una sola textura en capas para los 33."""
import sys; sys.argv=['x']; import numpy as np,cv2,math,struct; import cairocffi as cairo; from scipy.spatial import cKDTree; from scipy.ndimage import gaussian_filter; from hornea import SAL; import astc_encoder as ae
M=512; Y,X=np.mgrid[0:M,0:M]; U=(X+.5)/M; V=(Y+.5)/M; P2=2*np.pi
def ru(a,b,s,ay=1.,be=1.2,n=M):
    r=np.random.default_rng(s); f=np.fft.fftfreq(n)*n; k=np.hypot(f[None],f[:,None]/ay); m=np.where((k>=a)&(k<b),1/np.maximum(k,1)**be,0); z=np.real(np.fft.ifft2(np.fft.fft2(r.normal(size=(n,n)))*m)); return (z-z.mean())/z.std()
def vor(n,s,ex=1.,ey=1.,reg=0.):
    r=np.random.default_rng(s); p=r.random((n,2)); 
    for _ in range(3 if reg else 0):
        g=np.stack([U,V],-1).reshape(-1,2)[::37]; T=np.concatenate([p+[i,j] for i in(-1,0,1) for j in(-1,0,1)]); i=cKDTree(T).query(g)[1]%n; d=(g-p[i]+.5)%1-.5; c=np.zeros((n,2)); k=np.bincount(i,minlength=n)[:,None]; np.add.at(c,i,d); p=(p+c/np.maximum(k,1))%1
    T=np.concatenate([p+[i,j] for i in(-1,0,1) for j in(-1,0,1)]); q=np.stack([U,V],-1).reshape(-1,2)*[ex,ey]; d,i=cKDTree(T*[ex,ey]).query(q,k=2); i=i%n; return d[:,0].reshape(M,M),d[:,1].reshape(M,M),i[:,0].reshape(M,M),p
def sm(a,b,x): t=np.clip((x-a)/(b-a),0,1); return t*t*(3-2*t)
def dib(f,ss=2):
    n=M*ss; s=cairo.ImageSurface(cairo.FORMAT_A8,n,n); c=cairo.Context(s); c.scale(n,n); c.set_line_cap(cairo.LINE_CAP_ROUND); c.set_line_join(cairo.LINE_JOIN_ROUND)
    for i in(-1,0,1):
        for j in(-1,0,1): c.save(); c.translate(i,j); f(c); c.restore()
    s.flush(); a=np.frombuffer(s.get_data(),np.uint8).reshape(n,s.get_stride())[:,:n]; return cv2.resize(a,(M,M),interpolation=cv2.INTER_AREA).astype(float)/255
L=[]
def pon(h,b,w,k=1.): # h alto, k fuerza del relieve
    gx=(np.roll(h,-1,1)-np.roll(h,1,1))*k*7; gy=(np.roll(h,-1,0)-np.roll(h,1,0))*k*7; l=np.sqrt(gx*gx+gy*gy+1); o=np.stack([-gx/l*.5+.5,-gy/l*.5+.5,np.clip(b*.5,0,1),np.clip(w,0,1)],-1); o=cv2.resize(o.astype(np.float32),(256,256),interpolation=cv2.INTER_AREA); L.append((o*255+.5).astype(np.uint8))
def plie(s,a=.55): # pliegues de tela: ondas largas a lo alto
    z=ru(1,7,s,.20,.9); return np.tanh(z*.9)*a
trama=lambda n:(np.sin(P2*n*U)*np.sin(P2*n*V))
# 0 liso
pon(.05*ru(6,30,1),1+.05*ru(2,14,2),.55+.12*ru(3,30,3))
# 1 paño: pliegues, trama y un pespunte
f=plie(11); w=trama(40); cos_=np.exp(-((V*2%1-.5)/.012)**2)*(np.sin(P2*18*U)>-.2); pon(1.6*f+.045*w+.10*cos_,.97+.22*f+.05*w+.03*ru(3,20,12)+.10*cos_,.18+.10*f)
# 2 lana gruesa: punto espigado
a=np.abs((U*14%1)-.5); t=np.sin(P2*(V*16+a*1.1)); f=plie(21,.35); pon(.12*t*sm(.02,.12,a)+1.6*f,.92+.16*t*sm(.02,.12,a)+.12*f,.10+0*U)
# 3 cuero: grano, arrugas y rayas
d1,d2,_,_=vor(900,31); g=sm(.0,.016,d2-d1); r=np.exp(-np.abs(ru(2,10,32,.8,1.0))*14); pon(.10*g-.30*r+.25*ru(2,8,33),.74+.26*g-.22*r+.10*ru(2,10,34),.55*g-.3*r+.15)
# 4 metal rayado
g=np.random.default_rng(4); ra=dib(lambda c:[(c.set_source_rgba(1,1,1,.25+.7*(k%5==0)),c.set_line_width(.0012+.0016*((k*7)%5==0)),c.move_to(*(p:=np.random.default_rng(k).random(2))),c.line_to(p[0]+math.cos(q:=np.random.default_rng(k+999).uniform(-.5,.5)+(1.57 if k%4==0 else 0))*.16,p[1]+math.sin(q)*.16),c.stroke()) for k in range(150)]); z=ru(3,14,41); pon(-.55*ra+.16*z,.98+.07*z+.30*ra,.62+.12*z+.35*ra)
# 5 metal martillado
d1,d2,_,_=vor(95,51,reg=1); b=sm(.0,.055,d1); e=sm(0,.014,d2-d1); pon(-.0+.85*(d1/.06)**2*.35-.0,.90+.16*b+.10*(1-e),.72+.25*(1-e))
# 6 madera
z=ru(1,6,61,.35); a=np.sin(P2*(U*9+z*.55+.06*ru(8,40,62,.15))); v=ru(30,130,63,.06,.5); pon(.16*a+.05*v,.90+.20*a+.07*v,.22+.10*a)
# 7 corteza
z=ru(3,24,71,.20,1.0); c=np.exp(-np.abs(z)*4.2); pon(-.8*c+.08*ru(12,50,72),.98-.60*c+.14*ru(6,40,73),.10*(1-c))
# 8 piedra
d1,d2,i,_=vor(22,81); c=np.exp(-((d2-d1)/.012)**2); z=ru(4,60,82); pt=np.clip(-ru(18,70,83)-1.5,0,1); pon(-.6*c+.13*z-.35*pt,1.0-.50*c+.13*z-.30*pt+(.12*np.random.default_rng(3).random(22)[i]-.06),.10+.05*z)
# 9 hueso
z=ru(3,20,91,.35); c=np.exp(-np.abs(ru(3,16,92,.25))*22); pt=np.clip(ru(30,90,93)-1.7,0,1); pon(.25*z-.35*c-.25*pt,1.0+.08*z-.36*c-.35*pt,.35+.08*z-.3*c)
# 10 pelo: mechones a lo largo
z=ru(8,60,101,.05,.45); z2=ru(3,12,102,.08); pon(.09*z+.5*z2,.90+.24*z+.18*z2,np.clip(.20+.28*z+.15*z2,0,1))
# 11 cuerpo: fibra suave y venas de luz finitas
z=ru(2,10,111,.5); q=ru(2,9,112,.6,1.); ve=np.exp(-np.abs(q)*17)*sm(-.3,.6,ru(1,4,113)); pon(.10*np.sin(P2*(U*6+V*10+z*.35))+.20*z-.12*ve,1.0+.10*z,ve)
# 12 orla: franja bordada a lo largo de U; V va de 0 (arriba) a 1 (ruedo)
def orla(c):
    c.set_source_rgba(1,1,1,1)
    for y,g_ in((.06,.030),(.145,.012),(.855,.012),(.94,.030)): c.set_line_width(g_); c.move_to(-.1,y); c.line_to(1.1,y); c.stroke()
    for k in range(4):
        x=(k+.5)/4; c.set_line_width(.016); r=.105
        if k%2==0:
            c.arc(x,.5,r,0,P2); c.stroke(); c.arc(x,.5,r*.42,0,P2); c.fill()
            for e in range(8): q=e*P2/8; c.move_to(x+math.cos(q)*r*1.28,.5+math.sin(q)*r*1.28*2); c.line_to(x+math.cos(q)*r*1.75,.5+math.sin(q)*r*1.75*1.7); c.stroke()
        else:
            c.move_to(x,.24); c.line_to(x+.085,.5); c.line_to(x,.76); c.line_to(x-.085,.5); c.close_path(); c.stroke(); c.move_to(x,.36); c.line_to(x,.64); c.stroke(); c.move_to(x-.05,.44); c.line_to(x+.05,.56); c.stroke()
        c.arc(x+.125,.27,.012,0,P2); c.fill(); c.arc(x+.125,.73,.012,0,P2); c.fill()
o=dib(orla); og=gaussian_filter(o,3,mode='wrap'); pon(.9*og+.05*trama(40),.62+1.0*o,o)
# 13 escamas
nx,ny=8,10; yy=V*ny; fi=np.floor(yy); xx=U*nx+.5*(fi%2); dx=(xx%1)-.5; dy=yy%1; h1=1-np.hypot(dx*1.9,(dy)*.95); r0=np.hypot(dx*1.05,(dy-.0)*.62); e=sm(.50,.56,r0); h=np.where(r0<.53,1-dy*.9,0.); pon(.55*h,.72+.38*(1-dy)*(1-e)+.10*sm(.36,.5,r0)*(1-e)-.22*e,.65*(1-e))
# 14 estrellas y nebulosa
g=np.random.default_rng(14); st=np.zeros((M,M)); 
for k in range(230):
    x,y=g.random(2)*M; r=.8+3.4*g.random()**7; a_=.35+.65*g.random(); dx=(X-x+M/2)%M-M/2; dy=(Y-y+M/2)%M-M/2; m=(np.abs(dx)<26)&(np.abs(dy)<26); st[m]=np.maximum(st[m],a_*np.exp(-(dx[m]**2+dy[m]**2)/(r*r))+(.55*a_*np.exp(-np.abs(dx[m])/(.5+r*.2))*np.exp(-np.abs(dy[m])/(r*2.4))+.55*a_*np.exp(-np.abs(dy[m])/(.5+r*.2))*np.exp(-np.abs(dx[m])/(r*2.4)) if r>1.9 else 0))
ne=np.clip(ru(1,30,141,1,1.6)*.35+.45,0,1); pon(.08*ru(3,12,142),.35+1.5*ne**1.6,np.clip(st+.22*ne**2.5,0,1))
# 15 cristal: facetas
d1,d2,i,p=vor(26,151); g=np.random.default_rng(15); n_=g.uniform(-1,1,(26,2)); dx=(U-p[i,0]+.5)%1-.5; dy=(V-p[i,1]+.5)%1-.5; h=(dx*n_[i,0]+dy*n_[i,1])*3.0; e=np.exp(-((d2-d1)/.010)**2); pon(h*.6,.95+.30*(g.random(26)[i]-.5)+.45*e,.35+.6*e)
# 16 lava: placas y grietas encendidas
d1,d2,i,_=vor(34,161); q=(d2-d1)+.010*ru(6,40,162); c=np.exp(-(np.maximum(q,0)/.016)**2); z=ru(6,50,163); pon(.5*sm(.0,.05,q)+.07*z,.85+.16*z-.25*c,c)
# 17 hongo: lunares
d1,d2,i,p=vor(30,171,reg=1); r=np.random.default_rng(17).uniform(.030,.066,30)[i]; s_=1-sm(r*.86,r,d1); pon(1.3*s_*np.sqrt(np.clip(1-(d1/r)**2,0,1))+.06*ru(5,24,172),.84+.85*s_+.05*ru(4,20,173),.15+.75*s_)
# 18 rombos cosidos
a=(U*5+V*3.5)%1; b_=(U*5-V*3.5)%1; q=((a<.5)^(b_<.5)); ed=np.minimum(np.abs((a*2%1)-.0),1-np.abs(a*2%1)); eb=np.minimum(b_*2%1,1-b_*2%1); co=np.exp(-(np.minimum(ed,eb)/.035)**2); f=plie(181,.4); pon(1.4*f-.25*co,np.where(q,1.30,.66)+.14*f+.35*co*(np.sin(P2*60*(U+V))>0),.20+.5*co)
# 19 circuito
def circ(c):
    g=np.random.default_rng(19); c.set_source_rgba(1,1,1,1)
    for k in range(26):
        x,y=np.round(g.random(2)*16)/16; c.set_line_width(.007); c.move_to(x,y); c.arc(x,y,.011,0,P2); c.fill(); c.move_to(x,y)
        for e in range(g.integers(2,5)): 
            l_=g.integers(1,4)/16; q=g.integers(0,8)*math.pi/4; x+=round(math.cos(q))*l_; y+=round(math.sin(q))*l_; c.line_to(x,y)
        c.stroke(); c.arc(x,y,.014,0,P2); c.fill()
o=dib(circ); pl=np.maximum(np.exp(-((U*4%1-.0)/.02)**2),np.exp(-((V*4%1)/.02)**2)); pon(.35*gaussian_filter(o,2,mode='wrap')-.5*pl,.92+.25*o-.30*pl+.05*ru(3,14,191),np.clip(o,0,1))
# 20 hojas / plumas
nx,ny=5,6; yy=V*ny; fi=np.floor(yy); xx=U*nx+.5*(fi%2); dx=(xx%1)-.5; dy=yy%1; an=.50*np.sqrt(np.clip(1-dy**1.7,0,1)); de=np.abs(dx)<an; ner=np.exp(-(dx/.03)**2)+.5*np.exp(-(((dy*6+np.abs(dx)*7)%1-.5)/.12)**2)*de; pon(.55*np.where(de,1-dy,0)-.18*ner,np.where(de,.80+.35*(1-dy),.55)+.14*ner+.07*ru(3,14,201),np.where(de,.35,.05))
# 21 vendas
yy=(V+.05*np.sin(P2*U))*7; dy=yy%1; k=np.floor(yy).astype(int)%7; pon(.55*(1-dy)+.06*trama(44),(.80+.30*(1-dy))*(1+.10*(np.random.default_rng(21).random(7)[k]-.5))-.35*np.exp(-(dy/.05)**2)+.04*trama(44),.08+0*U)
# 22 papel con trazos
def tra(c):
    g=np.random.default_rng(22); c.set_source_rgba(1,1,1,1)
    for k in range(9):
        x,y=g.random(2); c.set_line_width(.004+.006*g.random()); c.move_to(x,y)
        for e in range(16): x+=.05*math.cos(e*1.9+k)+.012; y+=.05*math.sin(e*1.9+k); c.line_to(x,y)
        c.stroke()
o=dib(tra); z=ru(10,90,221); pon(.05*z-.15*o,1.02+.05*z-.85*o,.12+0*U)
# 23 rayos
q=ru(2,26,231,1.,1.25); a=np.exp(-np.abs(q)*15); q2=ru(4,30,232,1.,1.2); b_=np.exp(-np.abs(q2)*22)*.6; o=np.clip(a*sm(-.8,.4,ru(1,4,233))+b_*sm(-.3,.8,ru(1,4,234)),0,1); pon(.10*ru(3,18,235),.95+.10*ru(2,10,236)+.3*o,o)
A=np.stack(L); print(A.shape,'b medio',A[...,2].mean((1,2)).round(0))
def mips(a): 
    o=[a]
    while o[-1].shape[0]>4: o.append(cv2.resize(o[-1],(o[-1].shape[1]//2,)*2,interpolation=cv2.INTER_AREA))
    return o
B=5; N=[mips(a) for a in L]; out=struct.pack('<5i',256,256,len(L),B,len(N[0]))
for k in range(len(N[0])):
    s=b''
    for a in N:
        i=a[k]; c=ae.ASTCContext(ae.ASTCConfig(ae.ASTCProfile.LDR,B,B,1,80)); s+=c.compress(ae.ASTCImage(ae.ASTCType.U8,i.shape[1],i.shape[0],1,np.ascontiguousarray(i).tobytes()),ae.ASTCSwizzle.from_str('RGBA'))
    out+=struct.pack('<i',len(s))+s+b'\0'*(-len(s)%4)
open(SAL+'t_piel.bin','wb').write(out); print(len(out)//1024,'KB')
v=[]
for a in L:
    n=a[...,:2]/127.5-1; l=np.clip(.55+(n*[-.6,-.75]).sum(-1)*1.2,0,2); c=np.clip(a[...,2]/127.5*150*l,0,255); g_=np.stack([c*.8,c*.85,c],-1); g_+=a[...,3:4]/255.*np.array([40,120,160]); v.append(np.clip(g_,0,255).astype(np.uint8))
cv2.imwrite('/tmp/piel.jpg',np.concatenate([np.concatenate(v[i:i+8],1) for i in(0,8,16)],0),[1,90])
