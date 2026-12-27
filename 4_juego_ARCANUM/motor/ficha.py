"""Escenario de presentacion: un mago, piso mojado y contraluz de su color."""
import sys,os,time; sys.path.insert(0,'/orion/juego/motor')
from magos3d import *
def estudio(W,H_):
    w=Mundo(W,H_); materiales(w); texturas_fx(w); m=w.mats; m.pon('negro','luz',emi=0.); m.pon('hoja','pbr',rug=.5,wrap=.4,doble=1); m.pon('suelo','piso',rug=.40,a=1.); w.reflejo=0.
    w.piso=[torno([(9.,-.02),(1.55,-.02),(1.50,.0),(.02,.0)],96,(*hexa('#3a3844')*.9,0),'suelo')]; w.piso[0].V[:]=w.piso[0].V; 
    V=rejilla_piso(); an=lambda R,g_:torno([(R-g_,.0008),(R-g_,.004),(R+g_,.004),(R+g_,.0008)][::-1],120,(*hexa('#d9a24a')*.8,0),'oro'); tk=[caja((.012,.006,.085),(0,.002,1.13),.002,(*hexa('#d9a24a')*.8,0),'oro').mover(R=rot('y',k/33*TAU)) for k in range(33)]; w.piso=[V,an(1.03,.006),an(1.24,.004)]+tk; w.LN=2048; w.pos.update(expo=1.0,brillo=.50,vin=.30,grano=.018,sat=1.06,con=.18,aber=.8); return w
def rejilla_piso(R=9.,n=44,m=96,K='#2a2832'):
    r=np.concatenate([np.linspace(0,1.6,14),np.linspace(1.8,R,n-14)]); a=np.linspace(0,TAU,m+1); V=np.stack([r[:,None]*np.cos(a)[None],0*r[:,None]*a[None],r[:,None]*np.sin(a)[None]],2); I=rejilla(n,m+1); return Malla(V.reshape(-1,3),I[:,[0,2,1]],np.tile([0,1,0],(n*(m+1),1)),V.reshape(-1,3),None,(*hexa(K),0),'suelo')
FN={}
def armar(w,n,t,p=(0,0,0),giro=0.,e=1.,sem=0,pose=None):
    s=Fig(w,DATOS[n-1],t,sem); s.POSE=pose; globals()[f'd{n}'](s) if f'd{n}' in globals() else s.pose() and s.cuerpo(); return s,s.listo(p,giro,e)
def luces(w,s,L_):
    c=s.col; c2=s.col2; c=c/max(c.max(),.2); c=c/(.62+.75*float(c@np.array([.2126,.7152,.0722]))); w.luz_dir((.55,.85,.75),np.array([1.75,1.58,1.36]),centro=(0,1,0),ext=2.1,prof=6.,tam=.013,sesgo=.0016); w.contra((-.85,.35,-.75),c*1.55+.10,(.9,.25,-.70),mix(c,np.array([1.,.75,.5]),.55)*.85); w.cielo((.030,.032,.050),(.045,.044,.062),(.016,.015,.020)); w.cajas=[((.5,.6,.7),16,(.45,.43,.40)),((-1.,.25,.1),26,c*.9+.06),((1.,.1,-.1),30,mix(c,(1,.8,.6),.5)*.8)]
    w.puntos=[(p,r,q) for p,r,q in L_]; w.fondo[:]=0; w.fondo[3:6]=c*.034+.006; w.fondo[6:9]=(.0018,.0018,.003); w.niebla_=(.0065,.0,7.); w.E.ambs=.62; w.E.nc[:]=(c*.02+.004).tolist(); w.E.nd=.02; w.E.nh=.2; w.E.ny0=0.
def retrato(w,n,t=1.3,az=.50,alt=1.18,dist=None,mira=None,fov=29.,giro=0.,e=1.,sem=0):
    s,(ms,fx,L_)=armar(w,n,t,giro=giro,e=e); D0,M0=getattr(s,'enc',(4.55,1.02)); dist=dist or D0; mira=mira or M0; luces(w,s,L_); w.E.t=t; c=Cam((math.sin(az)*dist,alt,math.cos(az)*dist),(0,mira,0),fov)
    def f(w_,R,cc,Z): [g(w_,R,cc,Z) for g in fx]
    w.fx_ref=lambda w_,R,cc,Z:None; return w.render(w.piso+ms,c,f,sem=sem)
if __name__=='__main__':
    W,H_=int(os.environ.get('RW',480)),int(os.environ.get('RH',640)); ns=[int(x) for x in sys.argv[2:]]; w=estudio(W,H_); fil=[]; t0=time.time(); nt=0
    for n in ns: fil.append(retrato(w,n)); nt=max(nt,w.nt)
    k=int(os.environ.get('COL',6)); 
    while len(fil)%k: fil.append(np.zeros_like(fil[0]))
    im=np.concatenate([np.concatenate(fil[i:i+k],1) for i in range(0,len(fil),k)],0); guarda(sys.argv[1],im,90); print('%.2f s por mago, max %d triangulos'%((time.time()-t0)/len(ns),nt),im.shape)
