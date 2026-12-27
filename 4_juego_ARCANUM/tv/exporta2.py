"""Agrega a la escena: luces, cubo de reflejos, estrellas, grieta y la textura de piedra."""
exec(open('exporta.py').read().split("VP=cam.M(")[0])
import cv2
noche(w); E=w.E; f3=lambda a:np.array(list(a)[:3],float)
def amb(d,rug): # igual que ambiente() del motor
    y=d[...,1:2]; h,ci,su=f3(E.hor),f3(E.cie),f3(E.sue); c=np.where(y>0,h+(ci-h)*np.abs(y)**.55,h+(su-h)*np.sqrt(np.abs(y))); m=(h+ci+su)/3; c=c+(m-c)*rug*rug*.55; r2=rug*rug
    for dd,k,co in w.cajas+[((.0,.9,.2),5,np.array([.30,.36,.62]))]: dd=np.array(dd,float); dd/=np.linalg.norm(dd); ke=k/(1+k*r2*1.15+.02*k); c=c+np.array(co)*(np.exp(ke*((d*dd).sum(-1,keepdims=True)-1))*ke/k)
    return c
cubo=[]
for lv,(n,r) in enumerate(((64,.05),(32,.25),(16,.5),(8,.75),(4,1.))):
    a=(np.arange(n)+.5)/n*2-1; X,Y=np.meshgrid(a,a); u=np.ones_like(X)
    for D in((u,-Y,-X),(-u,-Y,X),(X,u,Y),(X,-u,-Y),(X,-Y,u),(-X,-Y,-u)): d=np.stack(D,-1); d/=np.linalg.norm(d,axis=-1,keepdims=True); cubo.append(amb(d,r).astype(f4))
V,I=M_[2]; T_=V[I.ravel()].copy(); P_=T_['p'].reshape(-1,3,3); gn=np.cross(P_[:,1]-P_[:,0],P_[:,2]-P_[:,0]); gn/=np.maximum(np.linalg.norm(gn,axis=1,keepdims=True),1e-9); sn=T_['n'][:,:3].reshape(-1,3,3)/127.; sg=np.sign((gn[:,None]*sn).sum(-1).sum(1)); gn*=np.where(sg==0,1,sg)[:,None]; du=((gn[:,None]*sn).sum(-1)<.82)[...,None]; sn=np.where(du,gn[:,None],sn); T_['n'][:,:3]=np.clip(sn.reshape(-1,3)*127,-127,127); pi_=(np.abs(np.repeat(gn[:,1],3))>.9)&(T_['p'][:,1]<.3); T_['n'][pi_,:3]=(0,127,0); k_=(T_['c'][:,:3]/255.)**2; k_[pi_]=np.minimum(k_[pi_]*2.6,.115); T_['c'][:,:3]=np.sqrt(np.clip(k_,0,1))*255; print('piso',pi_.sum(),k_[pi_].mean(0).round(3)); M_[2]=(T_,np.arange(len(T_)).reshape(-1,3))
FX2=dict(sp=len(FX['sp'])); FX.update(tv2=1); est0=len(FX['sp']); fxs=cielo_fx(w,1.,cam); 
o_e,o_c,o_l=w.estela,w.chispa,w.lamina
def est_(R,cc,Z,V,I,col): FX['tv'].append(np.asarray(V,f4)); FX['tc'].append(np.asarray(col,f4)); FX['ti'].append(np.asarray(I)+nb[0]); nb[0]+=len(V)
def chi_(R,cc,Z,P,r,col,duro=0.,px=False): 
    P=np.asarray(P,float).reshape(-1,3); r=np.broadcast_to(np.asarray(r,float),(len(P),)); col=np.broadcast_to(np.asarray(col,float),(len(P),3)); r=r*(.09 if px else 1.)*(1.25 if duro>.5 else 1); FX['sp'].append(np.concatenate([P,r[:,None],np.clip(col*(2.2 if duro>.5 else 1),-1,8)],1))
w.estela,w.chispa,w.lamina=est_,chi_,lambda *a,**k:None
n0_=len(FX['tc'])
fxs(w,None,cam,None) if callable(fxs) else [g(w,None,cam,None) for g in fxs]
w.estela,w.chispa,w.lamina=o_e,o_c,o_l
for i in range(n0_,len(FX['tc'])): FX['tc'][i]=FX['tc'][i]*.45
sp=np.concatenate(FX['sp']).astype(f4); tv=np.concatenate(FX['tv']); tc=np.concatenate(FX['tc']); ti=np.concatenate(FX['ti']).astype(np.uint32)
# textura de piedra repetible: losas, juntas, grietas y grano  (normal xy, altura, brillo)
N=1024; g=np.random.default_rng(5)
def rv(n,o,s,an=2.):
    r=np.random.default_rng(s); fx=np.fft.fftfreq(n)*n; k=np.hypot(*np.meshgrid(fx,fx)); a=np.where((k>=o[0])&(k<o[1]),1/np.maximum(k,1)**(an/2+.5),0); z=np.real(np.fft.ifft2(np.fft.fft2(r.normal(size=(n,n)))*a)); return (z-z.mean())/z.std()
y,x=np.mgrid[0:N,0:N]/N; fil=6; yy=y*fil; fr=np.floor(yy); d=np.full((N,N),9.); tono=np.zeros((N,N))
for f in range(fil):
    r=np.random.default_rng(f+3); co=np.sort((np.arange(5)+r.uniform(-.28,.28,5))/5+r.uniform(0,.2))%1; co=np.sort(co); M=fr==f; xx=x[M]; dd=np.min([np.minimum(np.abs(xx-c),1-np.abs(xx-c)) for c in co],0)*fil*.999; dy=np.minimum(yy[M]-f,f+1-yy[M]); q=np.minimum(dd,dy); d[M]=q; id_=np.searchsorted(co,xx)%5; tono[M]=r.uniform(-1,1,5)[id_]
al=np.clip((d+rv(N,(4,60),1)*.012)/.055,0,1); al=al*al*(3-2*al); cr=np.abs(rv(N,(2,40),7)); gr=np.clip(1-cr/.055,0,1)*(rv(N,(1,6),8)>.55); H_=al*.9+tono*.10+rv(N,(3,50),2)*.055+rv(N,(40,300),3)*.030-gr*.35
gx=(np.roll(H_,-1,1)-np.roll(H_,1,1)); gy=(np.roll(H_,-1,0)-np.roll(H_,1,0)); nx=np.clip(-gx*4.,-1,1); ny=np.clip(-gy*4.,-1,1); alt=np.clip(.25+.50*al+.10*tono+rv(N,(2,30),4)*.05+rv(N,(60,400),6)*.04-gr*.30,0,1); br=np.clip(.45+.3*al+rv(N,(3,60),9)*.15,0,1); Q=(np.stack([nx*.5+.5,ny*.5+.5,alt,br],-1)*255).astype(np.uint8)
n=256; e01=lambda z:np.clip(z*.17+.5,0,1); R_=(np.stack([e01(rv(n,(2,60),11)),np.clip(1-np.abs(rv(n,(2,40),12))*.75,0,1),e01(rv(n,(30,128),13,1.)),e01(rv(n,(1,14),14,2.6))],-1)*255).astype(np.uint8)
with open('escena.bin','wb') as f:
    f.write(struct.pack('<5i',len(M_),len(L_),len(sp),len(tv),len(ti.ravel())))
    for V,I in M_: f.write(struct.pack('<2i',len(V),I.size)); f.write(V.tobytes()); f.write(I.astype(np.uint32).tobytes())
    for p,r,c in L_: f.write(struct.pack('<7f',*p,r,*c))
    f.write(sp.tobytes()); f.write(np.concatenate([tv,tc],1).astype(f4).tobytes()); f.write(ti.tobytes())
    f.write(np.concatenate([cam.p,np.array([0,1.12,-.2]),[36],f3(E.ld),f3(E.lc),f3(E.r1d),f3(E.r1c),f3(E.r2d),f3(E.r2c),f3(E.nc),[E.nd,E.nh],w.fondo[3:6],w.fondo[6:9]]).astype('<f4').tobytes())
    for c in cubo: f.write(c.tobytes())
    f.write(Q.tobytes()); f.write(R_.tobytes())
print('ld',list(E.ld)[:3],'lc',list(E.lc)[:3],'luces',[(np.round(p,2).tolist(),round(float(r),2),np.round(c,2).tolist()) for p,r,c in L_],'chispas',len(sp),'cintas',len(tv),'%.1f MB'%(__import__('os').path.getsize('escena.bin')/1e6)); cv2.imwrite('/tmp/q.png',np.concatenate([Q[:512,:512,:3],Q[:512,:512,2:3].repeat(3,2)],1))
