"""Los 16 materiales que se repiten: relieve en metros, tono, brillo y color. 1024 x 1024, sin costura."""
import numpy as np,cv2,sys,os
from scipy.spatial import cKDTree
N=1024; y,x=np.mgrid[0:N,0:N]/N; TAU=2*np.pi
_c={}
def rv(o,s,an=2.,sx=1.,sy=1.):
    k_=(o,s,an,sx,sy)
    if k_ in _c: return _c[k_]
    r=np.random.default_rng(s); fx=np.fft.fftfreq(N)*N; k=np.hypot(fx[None]*sx,fx[:,None]*sy); a=np.where((k>=o[0])&(k<o[1]),1/np.maximum(k,1)**(an/2+.5),0); z=np.real(np.fft.ifft2(np.fft.fft2(r.normal(size=(N,N)))*a)); z=((z-z.mean())/z.std()).astype(np.float32); _c[k_]=z; return z
sua=lambda a,b,v:(lambda t:t*t*(3-2*t))(np.clip((v-a)/(b-a),0,1)); cl=lambda v,a=0.,b=1.:np.clip(v,a,b)
def tuerce(z,dx,dy):
    """corre la imagen (en fraccion) sin perder la repeticion"""
    mx=((x+dx)*N%N).astype(np.float32); my=((y+dy)*N%N).astype(np.float32); z2=np.pad(z,((0,2),(0,2)),mode='wrap').astype(np.float32); return cv2.remap(z2,mx,my,cv2.INTER_LINEAR)
def voro(nx,ny,s,jit=.85,ax=1.,ay=1.,k=2,dx=0.,dy=0.):
    """celdas: f1, f2, indice, vector al centro. ax, ay estiran la distancia"""
    g=np.random.default_rng(s); jx,iy=np.meshgrid(np.arange(nx),np.arange(ny)); P=np.stack([((jx+.5+(iy%2)*.5+jit*(g.random((ny,nx))-.5))/nx)%1,((iy+.5+jit*(g.random((ny,nx))-.5))/ny)%1],-1).reshape(-1,2); Q=np.concatenate([P+[a,b] for a in(-1,0,1) for b in(-1,0,1)]); X=(x+dx).ravel(); Y=(y+dy).ravel(); d,i=cKDTree(Q*[ax,ay]).query(np.stack([X*ax,Y*ay],1),k=k); q=Q[i[:,0]]; return d[:,0].reshape(N,N),d[:,1].reshape(N,N),(i[:,0]%len(P)).reshape(N,N),(X-q[:,0]).reshape(N,N),(Y-q[:,1]).reshape(N,N)
def cre(o,s,w=.06,sx=1.,sy=1.): return np.exp(-np.abs(rv(o,s,2.2,sx,sy))/w)
def sale(H,T,B,C=None,S=4.,k=1.):
    """H en metros, T tono (1 = igual), B brillo 0-1, C color relativo"""
    d=S/N; gx=(np.roll(H,-1,1)-np.roll(H,1,1))/(2*d)*k; gy=(np.roll(H,-1,0)-np.roll(H,1,0))/(2*d)*k; return dict(H=H.astype(np.float32),nx=(-gx).astype(np.float32),ny=(-gy).astype(np.float32),T=np.broadcast_to(T,(N,N)).astype(np.float32),B=np.broadcast_to(B,(N,N)).astype(np.float32),C=(np.ones((N,N,3)) if C is None else C).astype(np.float32),S=S)
def grano(S,a=1.):
    """piel de la piedra: ondas, poros, picado de cincel, pelos de grieta"""
    q=N/S; h=.0045*rv((2,30),11)+.0018*rv((30,160),12)+.0007*rv((160,480),13); f1,f2,i,_,_=voro(int(S*22),int(S*22),14,1.,); r=np.random.default_rng(3).random(i.max()+1)[i]; po=sua(.55,.12,f1*S*22)*(r>.72); ci=sua(.2,1.6,rv((60,300),15,1.,3.,1.)); gr=cl(cre((3,60),16,.030)*sua(.2,.9,rv((1,8),17))+.7*cre((6,120),18,.030)*sua(.5,1.3,rv((1,10),19))); return a*h-.0045*po*a-.0010*ci-.006*gr*a,po,gr
def hiladas(fil,S,s,b0,b1,ju,bi,col=6):
    """hiladas de piezas con largos distintos: distancia al borde (m), numero de pieza, coordenadas locales"""
    yy=y*fil+.0; wy=.010*rv((2,14),s+1); wx=.010*rv((2,14),s+2); yy=(yy+wy*.6)%fil; fr=np.floor(yy).astype(int)%fil; D=np.full((N,N),9.); id_=np.zeros((N,N),int); U=np.zeros((N,N)); Vv=np.zeros((N,N)); h=S/fil; xx=(x+wx*.25/S)%1
    for f in range(fil):
        g=np.random.default_rng(f*7+s); w=g.uniform(b0,b1,col); w/=w.sum(); co=np.concatenate([[0],np.cumsum(w)]); of=g.random(); M=fr==f; u=(xx[M]+of)%1; k=np.clip(np.searchsorted(co,u,side='right')-1,0,col-1); a=(u-co[k])*S; c=(co[k+1]-u)*S; dy0=(yy[M]-f)*h; dy1=(f+1-yy[M])*h; dx=np.minimum(a,c); dy=np.minimum(dy0,dy1); ro=h*.10; cc=ro-np.hypot(np.maximum(ro-dx,0),np.maximum(ro-dy,0)); D[M]=np.where((dx<ro)&(dy<ro),cc,np.minimum(dx,dy)); id_[M]=f*col+k; U[M]=(a-c)/2; Vv[M]=(dy0-dy1)/2
    return D,id_,U,Vv
def azar(id_,s): return np.random.default_rng(s).random(id_.max()+1)[id_]
def sillar():
    S=4.; D,i,U,V=hiladas(8,S,5,.7,1.35,0,0,5); d=D+.006*rv((6,60),31)+.004*rv((40,200),32); chip=sua(.35,1.5,rv((8,70),33))*sua(.10,.0,D); d=d-.030*chip; ju=sua(.016,.007,d); bi=sua(.006,.055,d); g,po,gr=grano(S); T0=azar(i,1); H=.030*bi+.010*(azar(i,2)-.5)*bi+(U*(azar(i,3)-.5)*.030+V*(azar(i,4)-.5)*.05)*bi+g*bi*1.1-.012*ju+ju*.004*rv((40,300),34); ro=(azar(i,5)>.93)*bi; H-=ro*(.030+.012*rv((4,60),35))
    T=(.80+.42*T0)*(1+.07*rv((2,20),36)+.05*rv((60,400),37))*(1-.42*ju)*(1-.45*gr*(1-ju))*(1-.30*po)*(.82+.18*bi)+.10*chip*(1-ju); C=np.stack([1+.035*(azar(i,6)-.5)*2,np.ones_like(D),1-.05*(azar(i,6)-.5)*2],-1); return sale(H,T,.22+.10*bi-.1*ju,C,S)
def ladrillo():
    S=2.4; fil=20; n=8; yy=y*fil; fr=np.floor(yy).astype(int); xx=(x*n+.5*(fr%2)+.0)%n; k=np.floor(xx).astype(int); i=fr*n+k; w=S/n; h=S/fil; a=(xx-k)*w; b=(yy-fr)*h; g=np.random.default_rng(4); a=a+(g.random(n*fil)[i]-.5)*.010; dx=np.minimum(a,w-a); dy=np.minimum(b,h-b); ro=.012; cc=ro-np.hypot(np.maximum(ro-dx,0),np.maximum(ro-dy,0)); D=np.where((dx<ro)&(dy<ro),cc,np.minimum(dx,dy)); d=D+.0030*rv((10,90),41)+.0016*rv((90,400),42); chip=sua(.5,1.7,rv((14,90),43))*sua(.05,0,D); d-=.016*chip; ju=sua(.0085,.0040,d); bi=sua(.004,.016,d)
    T0=azar(i,7); qu=(azar(i,8)>.86); H=.0085*bi+.004*(T0-.5)*bi+(a-w/2)*(azar(i,9)-.5)*.03*bi+.0011*rv((40,400),44)*bi+.0018*rv((60,480),45)*ju-.004*sua(1.2,2.2,rv((30,200),46))*bi; T=(.72+.50*T0)*(1-.45*qu)*(1+.06*rv((3,40),47)+.05*rv((60,480),48)); T=T*(1-ju)+ju*(.92+.10*rv((60,480),49)); C=np.stack([1.06-.10*T0,.98+.03*T0,.95+.12*T0],-1); C=C*(1-ju[...,None])+ju[...,None]*np.array([.90,1.02,1.12]); return sale(H,T,.15+.1*bi,C,S)
def piedra():
    S=2.5; g,po,gr=grano(S,1.15); ci=np.maximum(0,np.sin((x*3+y*31+.06*rv((2,20),51))*TAU))**6*sua(-.3,1.,rv((2,9),52)); H=g-.0012*ci; T=1+.10*rv((1,14),53)+.06*rv((14,120),54)+.05*rv((120,480),55)-.40*gr-.34*po-.10*ci; return sale(H,T,.25-.1*po,None,S)
def roca():
    S=4.; H=np.zeros((N,N)); T=np.ones((N,N)); ju=np.zeros((N,N))
    for o,(n,am) in enumerate(((5,.16),(12,.055),(30,.016))):
        w=.018/(o+1); f1,f2,i,dx,dy=voro(n,n,60+o,.95,dx=w*rv((2,24),64+o),dy=w*rv((2,24),67+o)); g=np.random.default_rng(70+o); m=n*n; ang=g.uniform(0,TAU,m); pe=g.uniform(.2,1.,m); H+=am*(n*1.3*(dx*np.cos(ang)[i]+dy*np.sin(ang)[i])*pe[i]+.5*(g.random(m)[i]-.5)); e=(f2-f1)*n; c=sua(.11,.0,e)*(.4+.6*(g.random(m)[i]>.4)); H-=am*.30*c; ju=np.maximum(ju,c*(1,.7,.4)[o]); T*=1+(.18,.12,.08)[o]*(g.random(m)[i]-.5)*2
    H+=.010*rv((4,60),71)+.0035*rv((60,460),72); return sale(H,T*(1+.08*rv((2,30),73)+.06*rv((100,480),74))*(1-.45*ju),.2,None,S,.8)
def _fibra(s,S,nud=0):
    """veta con anillos alargados y nudos"""
    w=.026*rv((1,8),s,2.2,2.5,1.)+.0045*rv((4,40),s+1,2.,5.,1.); yy=y+w; f=np.zeros((N,N)); kn=np.zeros((N,N)); g=np.random.default_rng(s+2)
    for k in range(nud): cx,cy=g.random(),g.random(); r=g.uniform(.008,.018); dx=((x-cx+.5)%1-.5); dy=((y-cy+.5)%1-.5); q=np.hypot(dx*.42,dy); yy=yy+np.sign(dy)*.022*np.exp(-(q/.030)**2)*(r/.014); kn=np.maximum(kn,sua(r*1.15,r*.75,np.hypot(dx*.8,dy)))
    an=.5+.5*np.sin(TAU*(yy*26+.55*rv((1,10),s+3,2.,3.,1.))); fi=rv((20,500),s+4,1.0,18.,1.); po=sua(1.2,2.3,rv((40,500),s+5,.8,14.,1.)); return an,fi,po,kn
def tablas():
    S=2.4; n=10; yy=y*n; fr=np.floor(yy).astype(int)%n; g=np.random.default_rng(81); of=g.random(n); nl=g.integers(1,3,n); xx=(x+of[fr])%1*nl[fr]; k=np.floor(xx).astype(int); i=fr*2+k; dx=np.minimum(xx-k,k+1-xx)/nl[fr]*S; b=(yy-fr)*S/n; dy=np.minimum(b,S/n-b); D=np.minimum(dx,dy)+.0010*rv((10,200),82,1.5,5.,1.); ju=sua(.0060,.0025,D); bi=sua(.002,.011,D); an,fi,po,kn=_fibra(83,S,9); sh=g.random(40)[i]; cla=np.zeros((N,N))
    for q in(.055,): cla=np.maximum(cla,sua(.0085,.005,np.hypot(dx-q,(np.minimum(np.abs(b-.055),np.abs(b-(S/n-.055))))))) 
    al=(b/(S/n)-.5); H=.010*bi-.012*(al**2)*bi*(1 if 1 else 0)+.006*(sh-.5)*bi+.0010*fi+.0009*an-.0025*po-.004*cla+.002*kn-.012*ju; T=(.74+.50*sh)*(1+.10*(an-.5)+.085*fi-.24*po-.38*kn)*(1-.62*ju)*(1-.55*cla); C=np.stack([1+.04*(sh-.5),np.ones_like(H),1-.10*(sh-.5)],-1); return sale(H,T,.34+.10*bi+.05*fi-.25*ju,C,S)
def veta():
    S=2.; an,fi,po,kn=_fibra(93,S,5); H=.0011*fi+.0011*an-.0030*po+.003*kn; return sale(H,1+.13*(an-.5)+.10*fi-.26*po-.40*kn+.05*rv((1,12),97),.30+.05*fi,None,S)
def _raya(s,k=1.): return sua(1.5,2.6,rv((60,500),s,.7,30.,1.))*sua(-.2,.8,rv((1,9),s+1))+k*sua(1.6,2.7,rv((60,500),s+2,.7,1.,25.))*sua(0,.9,rv((1,9),s+3))
def chapa():
    S=4.; n=3; fx,fy=x*n%1,y*n%1; ix,iy=(x*n).astype(int),(y*n).astype(int); w=S/n; a=np.minimum(fx,1-fx)*w; b=np.minimum(fy,1-fy)*w; D=np.minimum(a,b); g=np.random.default_rng(5); tn=g.random((n,n))[iy,ix]; ab=.0035*rv((1,9),101); ju=sua(.0085,.004,D); bo=sua(.10,.096,D); pa=w/8; ra=np.where(a<b,fy*w,fx*w); pr=np.abs((ra/pa+.5)%1-.5)*pa; rem=np.hypot(pr,D-.050); rb=np.sqrt(np.maximum(1-(rem/.017)**2,0)); som=sua(.032,.016,rem)*(rem>.0165); ry=_raya(102); ox=sua(.6,2.1,rv((2,60),106)+.9*ju+.7*som+.5*sua(1.,2.4,rv((3,120),107,1.6,1.,9.))); H=ab+.006*bo-.010*ju+.011*rb-.0012*ry+ox*.0016*rv((60,480),108)
    T=(.90+.22*tn)*(1+.05*rv((2,40),109))*(1-.5*ju)*(1-.38*som)*(1-.42*ox)+.20*ry*(1-ox)+.14*(rb>.2)*(1-ox); C=np.ones((N,N,3)); C=C*(1-ox[...,None])+ox[...,None]*np.array([1.75,.88,.50]); return sale(H,T,.72-.62*ox+.1*ry-.3*ju,C,S)
def hierro():
    S=2.; f1,f2,i,_,_=voro(26,26,111,.9,dx=.004*rv((3,30),112)); ma=sua(0,.9,(f2-f1)*26); ry=_raya(113,.6); ox=sua(.9,2.3,rv((3,90),117)+.4*(1-ma)); H=.0026*ma+.0016*rv((3,30),118)+.0006*rv((60,460),119)-.0010*ry+ox*.0014*rv((80,480),120); T=(.92+.10*ma)*(1+.06*rv((2,30),121))*(1-.40*ox)+.22*ry*(1-ox); C=np.ones((N,N,3)); C=C*(1-ox[...,None])+ox[...,None]*np.array([1.7,.9,.52]); return sale(H,T,.62-.5*ox+.1*ry,C,S)
def corteza():
    S=2.; f1,f2,i,dx,dy=voro(13,5,131,.95,1.,.30,dx=.010*rv((2,30),132,2.,1.,2.),dy=.02*rv((2,20),133)); e=(f2-f1)*13; pl=sua(.02,.42,e+.06*rv((10,160),134,1.6,1.,4.)); fi=rv((20,480),135,1.1,1.,9.); H=.040*pl+.012*(np.random.default_rng(3).random(65)[i]-.5)*pl+.0045*fi+.004*rv((8,90),136); T=(.34+.80*pl)*(1+.16*fi*.6)*(.86+.28*np.random.default_rng(6).random(65)[i])*(1+.05*rv((60,460),137)); return sale(H,T,.12,None,S)
def tela():
    S=1.; n=110; a=np.sin(x*TAU*n)*.5+.5; b=np.sin(y*TAU*n)*.5+.5; c=((np.floor(x*n)+np.floor(y*n))%2); H=.0007*(a*c+b*(1-c))+.0012*rv((2,30),141,2.,1.,4.); return sale(H,.86+.20*(a*c+b*(1-c))+.06*rv((20,400),142,1.3,1.,5.)+.05*rv((2,14),143,2.,1.,4.),.08,None,S,.6)
def marmol():
    S=4.; w=.05*rv((1,6),151); v=np.exp(-np.abs(tuerce(rv((1,22),152),w,.04*rv((1,6),153))+.18*rv((10,100),154))/.060); v3=np.exp(-np.abs(tuerce(rv((1,10),164),w*.8,-w))/.16); v2=np.exp(-np.abs(tuerce(rv((2,44),155),.02*rv((1,9),156),w*.5)+.22*rv((12,140),157))/.028)*sua(-.2,.9,rv((1,7),158)); nu=rv((1,18),159); H=.0006*rv((3,60),160)-.0012*v2-.0009*sua(1.9,2.8,rv((60,480),161)); T=1+.05*nu-.42*v*sua(-1.2,.4,rv((1,7),162))-.22*v2-.13*v3+.012*rv((100,480),163); C=np.stack([1-.05*v,1-.02*v,1+.03*v],-1); return sale(H,T,.88-.18*v2,C,S)
def lava():
    S=5.; f1,f2,i,dx,dy=voro(7,7,171,.95,dx=.03*rv((1,16),172),dy=.03*rv((1,16),173)); e=(f2-f1)*7+.05*rv((10,120),174); g1,g2,j,_,_=voro(22,22,175,.95,dx=.01*rv((2,30),176)); e2=(g2-g1)*22; co=sua(.015,.17,e); c2=sua(.0,.10,e2); H=.075*co+.012*c2*co+.012*rv((3,50),177)*co+.003*rv((60,460),178); fl=rv((3,60),180,2.,1.,3.2); T=.62+.30*fl-.34*co*c2+1.25*(1-co)**1.3+.50*(1-c2)*(1-sua(.05,.60,e))+.07*rv((8,200),179)*co; return sale(H,cl(T,.16,2),.1,None,S,.7)
def porosa():
    S=1.; H=.0016*rv((3,40),181); T=1+.07*rv((2,30),182)
    for n,r,s in((16,.36,183),(34,.38,184),(70,.40,185)): f1,f2,i,_,_=voro(n,n,s,1.); q=np.random.default_rng(s).random(n*n)[i]; p=sua(r,r*.45,f1*n)*(q>.45); H-=p*.10*r/n; T-=.32*p
    return sale(H+.0004*rv((80,480),186),T,.3,None,S)
def tejas():
    S=2.4; fil=8; n=9; yy=y*fil; fr=np.floor(yy).astype(int); b=yy-fr; xx=(x*n+.5*(fr%2)+.03*rv((2,20),191))%n; k=np.floor(xx).astype(int)%n; i=fr*n+k; g=np.random.default_rng(6); q=g.random(n*fil)[i]; bb=b+.10*(g.random(n*fil)[i]-.5)+.010*rv((8,70),192); a=np.minimum(xx-np.floor(xx),1-(xx-np.floor(xx)))*S/n; ju=sua(.006,.002,a); so=sua(.13,.0,bb%1); H=.026*(1-(bb%1))+.005*(q-.5)-.010*ju+.0016*rv((6,90),193)+.0010*rv((60,460),194); T=(.68+.62*q)*(1-.50*ju)*(1-.55*so)*(1+.08*rv((3,60),195)); C=np.stack([1+.05*(q-.5),np.ones((N,N)),1+.12*(.5-q)],-1); return sale(H,T,.42-.2*ju,C,S)
def grava():
    S=4.; H=.016*rv((2,30),201)+.0045*rv((30,300),202); T=.92+.10*rv((2,24),203)+.07*rv((40,460),204)
    for n,s,am in((18,205,.045),(40,206,.022),(84,207,.010)): f1,f2,i,dx,dy=voro(n,n,s,1.); g=np.random.default_rng(s); r=g.uniform(.22,.46,n*n)[i]; p=(g.random(n*n)[i]>.62)*np.sqrt(np.maximum(1-(f1*n/r)**2,0)); H=np.maximum(H,H*.4+am*p*(p>0)+(p<=0)*-9); T=np.where(p>.05,(.62+.75*g.random(n*n)[i])*(.70+.36*p),T*(1-.28*sua(1.35,1.,f1*n/r)*(g.random(n*n)[i]*0+1)*(g.random(n*n)[i]>2)))
    return sale(H,T,.15,None,S,.8)
def estrias():
    S=2.; n=8; a=(x*n)%1; f=np.sqrt(np.maximum(1-((a-.5)/.44)**2,0)); m=marmol(); g=.0010*rv((3,70),211); chip=sua(.9,2.,rv((6,60),212))*sua(.18,.02,np.minimum(a,1-a)); j=np.exp(-((np.minimum((y*2)%1,1-(y*2)%1))/.006)**2); H=-.030*f+g-.012*chip-.008*j; T=(1-.20*f**2)*(1+.03*rv((2,40),213))*(1-.30*j)*(.6+.4*m['T']); return sale(H,T,.62-.3*j,None,S,.55)
CAPAS=[sillar,ladrillo,piedra,roca,tablas,veta,chapa,hierro,corteza,tela,marmol,lava,porosa,tejas,grava,estrias]
NOM=[f.__name__ for f in CAPAS]
def todas(re=False):
    f='/orion/juego/horno/mater.npz'
    if re or not os.path.exists(f): D=[q() for q in CAPAS]; np.savez(f,S=np.array([d['S'] for d in D],np.float32),M=np.stack([np.dstack([d['nx'],d['ny'],d['T'],d['B'],d['C']]) for d in D]).astype(np.float16),H=np.stack([d['H'] for d in D]).astype(np.float16))
    z=np.load(f); return z['S'],z['M'].astype(np.float32),z['H'].astype(np.float32)
if __name__=='__main__':
    import time; t=time.time(); S,M,H=todas(True); o=[]; Lz=np.array([-.45,-.55,.70])
    for k in range(16): q=M[k]; nn=1/np.sqrt(1+q[...,0]**2+q[...,1]**2); l=np.maximum((q[...,0]*Lz[0]+q[...,1]*Lz[1]+Lz[2])*nn,0)/.70; c=q[...,4:7]*(q[...,2]*(.35+.65*l))[...,None]*(.30 if k!=11 else .5); im=(np.clip(c,0,1)**(1/2.2)*255).astype(np.uint8)[...,::-1]; im=cv2.resize(im,(480,480),interpolation=cv2.INTER_AREA); cv2.putText(im,NOM[k],(8,24),0,.7,(0,255,255),2); o.append(im)
    cv2.imwrite('/tmp/lam.jpg',np.concatenate([np.concatenate(o[i:i+4],1) for i in range(0,16,4)],0),[1,90]); print('%.0f s'%(time.time()-t))
