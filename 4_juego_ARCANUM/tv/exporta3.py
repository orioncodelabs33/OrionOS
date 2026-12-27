"""Version optimizada para la TV: mallas livianas, uv horneadas, esferas de reflejo (matcap)."""
src=open('exporta2.py').read().split("with open('escena.bin','wb')")[0]; exec(src)
import fast_simplification as fs; from scipy.spatial import cKDTree
def livianas(V,I,meta):
    """reduce por grupos de color/material y copia atributos del vertice original mas cercano"""
    key=V['m'].astype(np.int64)@np.array([1,256,65536,1<<24])*17+(V['c'].astype(np.int64)//24)@np.array([1,16,256,0]); T=I.reshape(-1,3); r=meta/len(T); kt=key[T[:,0]]; Vs=[];Is=[];b=0
    for k in np.unique(kt):
        t=T[kt==k]; u,inv_=np.unique(t.ravel(),return_inverse=True); P=V['p'][u].astype(np.float32); f=inv_.reshape(-1,3); Pu,iu=np.unique(P.round(5),axis=0,return_inverse=True); f2=iu.ravel()[f]; f2=f2[(f2[:,0]!=f2[:,1])&(f2[:,1]!=f2[:,2])&(f2[:,0]!=f2[:,2])]
        if len(f2)>60: q,g_=fs.simplify(Pu.astype(np.float32),f2.astype(np.int32),target_reduction=float(np.clip(1-r,0,.97)),agg=4)
        else: q,g_=Pu,f2
        if not len(g_): continue
        q=np.asarray(q); g_=np.asarray(g_); W_=np.zeros(len(q),V.dtype); W_[:]=V[u][cKDTree(P).query(q)[1]]; W_['p']=q
        fn=np.cross(q[g_[:,1]]-q[g_[:,0]],q[g_[:,2]]-q[g_[:,0]]); nn=np.zeros((len(q),3)); [np.add.at(nn,g_[:,j],fn) for j in range(3)]; nn/=np.maximum(np.linalg.norm(nn,axis=1,keepdims=True),1e-12); o=W_['n'][:,:3]/127.; sg=np.where((nn*o).sum(1)<0,-1,1)[:,None]; mz=nn*sg*.35+o*.65; mz/=np.maximum(np.linalg.norm(mz,axis=1,keepdims=True),1e-9); W_['n'][:,:3]=mz*127; Vs.append(W_); Is.append(g_+b); b+=len(q)
    return np.concatenate(Vs),np.concatenate(Is)
LOD=[[livianas(V,I.reshape(-1,3),m) for V,I in M_[:2]] for m in(9000,2600)]
print('magos',[(len(v),len(i)) for l in LOD for v,i in l])
# arena: uv de la losa, uv del horneado
T_,_=M_[2]; p=T_['p'].astype(float).reshape(-1,3,3); n=T_['n'][:,:3].reshape(-1,3,3)/127.; c=T_['c'].reshape(-1,3,4); pl=np.abs(n[:,:,1]).mean(1)>.7; pis=pl&(p[:,:,1].max(1)<.3)
an=np.arctan2(p[:,:,2],p[:,:,0]); an=an[:,:1]+(an-an[:,:1]+np.pi)%(2*np.pi)-np.pi; EXT=12.; uv=np.where(pl[:,None,None],p[:,:,[0,2]],np.stack([an*9,p[:,:,1]],-1))*.22; u2=np.where(pl[:,None,None],(p[:,:,[0,2]]/EXT*.5+.5)*[.5,1],np.stack([.5+.5*((an/(2*np.pi)+.5)%1 if False else an/(2*np.pi)+.5),np.clip(p[:,:,1]/7,0,1)],-1))
dt=np.dtype([('p','<f4',3),('uv','<f4',2),('u2','<f4',2),('n','i1',4),('c','u1',4)])
def arma_a(m): A=np.zeros((int(m.sum()),3),dt); A['p']=p[m]; A['uv']=uv[m]; A['u2']=u2[m]; A['n'][...,:3]=n[m]*127; A['c']=c[m]; A['n'][...,3]=0; return A.reshape(-1)
r_=np.hypot(p[:,:,0],p[:,:,2]).mean(1); area=np.linalg.norm(np.cross(p[:,1]-p[:,0],p[:,2]-p[:,0]),axis=1)
print('piso tri',pis.sum(),'y',np.unique(p[pis][:,:,1].round(3))[:12],'radio pared',r_[~pl].min().round(2),r_[~pl].max().round(2),'grandes',(area[pis]>1).sum())
ino=pis&(p[:,:,1].min(1)>.0016); par_=~pis   # incrustaciones doradas por un lado, paredes por otro
g_r=np.concatenate([np.linspace(0,8.6,26),[11.5]]); ns_=72; th=np.linspace(0,2*np.pi,ns_+1); G=np.stack([np.outer(g_r,np.cos(th)),np.zeros((27,ns_+1)),np.outer(g_r,np.sin(th))],-1); q=np.stack([G[:-1,:-1],G[1:,:-1],G[1:,1:],G[:-1,:-1],G[1:,1:],G[:-1,1:]],2).reshape(-1,3); D_=np.zeros(len(q),dt); D_['p']=q; D_['uv']=q[:,[0,2]]*.22; D_['u2']=(q[:,[0,2]]/EXT*.5+.5)*[.5,1]; D_['n'][:,1]=127; D_['c'][:,:3]=(np.sqrt([.105,.105,.115])*255).astype(int)
def une(A): u,i=np.unique(A.view(np.dtype((np.void,A.dtype.itemsize))),return_inverse=True); return u.view(A.dtype).reshape(-1),i.reshape(-1).astype(np.uint32)
AR=[une(D_),une(arma_a(ino)),une(arma_a(par_))]; print('arena',[(len(a),len(i)//3) for a,i in AR])
# esferas de reflejo: 4 rugosidades en un atlas de 2x2
n_=128; a=(np.arange(n_)+.5)/n_*2-1; X,Y=np.meshgrid(a,a); r2=np.clip(X*X+Y*Y,0,.985); N_=np.stack([X,Y,np.sqrt(1-r2)],-1); N_/=np.linalg.norm(N_,axis=-1,keepdims=True); f=np.array([0,1.12,-.2])-cam.p; f/=np.linalg.norm(f); R3=np.cross(f,[0,1,0]); R3/=np.linalg.norm(R3); U3=np.cross(R3,f); Nw=N_[...,:1]*R3+N_[...,1:2]*U3-N_[...,2:]*f; Vw=-f; nv=np.clip((Nw*Vw).sum(-1,keepdims=True),.03,1); rf=2*nv*Nw-Vw
def esf(ru,met):
    A=max(ru*ru,.012); c0=ru*np.array([-1,-.0275,-.572,.022])+np.array([1,.0425,1.04,-.04]); a4=np.minimum(c0[0]**2,2**(-9.28*nv))*c0[0]+c0[1]; EA=-1.04*a4+c0[2]; EB=1.04*a4+c0[3]; F0=.75 if met else .045; x=amb(rf,ru)*(F0*EA+EB)*1.3*np.clip(.55+.45*Nw[...,1:2]+.2,.3,1); fr=(1-nv)**5
    for L3,C3,k in((f3(E.ld),f3(E.lc),1.),(f3(E.r1d),f3(E.r1c),.8),(f3(E.r2d),f3(E.r2c),.8)):
        L3=L3/np.linalg.norm(L3); H=L3+Vw; H/=np.linalg.norm(H); nh=np.clip((Nw*H).sum(-1,keepdims=True),0,1); nl=np.clip((Nw*L3).sum(-1,keepdims=True),0,1); d=nh*nh*(A*A-1)+1; x=x+C3*k*nl*np.minimum(A*A/(np.pi*d*d),60)*.25/(nv*.6+.4)*(F0+(1-F0)*.1)+C3*k*nl*fr*.35
    return x+(0 if met else .0)
at=np.concatenate([np.concatenate([esf(.14,0),esf(.42,0)],1),np.concatenate([esf(.80,0),esf(.30,1)],1)],0); MC=np.clip(np.sqrt(np.clip(at,0,4)/4)*255,0,255).astype(np.uint8); MC=np.dstack([MC,np.full(MC.shape[:2],255,np.uint8)]); cv2.imwrite('/tmp/mc.png',cv2.resize(MC[:,:,2::-1],(512,512)))
with open('escena2.bin','wb') as f_:
    f_.write(struct.pack('<4i',len(L_),len(sp),len(tv),len(ti.ravel())))
    for l in LOD:
        for V,I in l: f_.write(struct.pack('<2i',len(V),I.size)); f_.write(V.tobytes()); f_.write(np.asarray(I).astype(np.uint32).tobytes())
    for V,I in AR: f_.write(struct.pack('<2i',len(V),I.size)); f_.write(V.tobytes()); f_.write(I.tobytes())
    for p_,r,c_ in L_: f_.write(struct.pack('<7f',*p_,r,*c_))
    f_.write(sp.tobytes()); f_.write(np.concatenate([tv,tc],1).astype(f4).tobytes()); f_.write(ti.tobytes())
    f_.write(np.concatenate([cam.p,np.array([0,1.12,-.2]),[36],f3(E.ld),f3(E.lc),f3(E.r1d),f3(E.r1c),f3(E.r2d),f3(E.r2c),f3(E.nc),[E.nd,E.nh],w.fondo[3:6],w.fondo[6:9],amb(np.array([[0,1.,0]]),1.)[0],amb(np.array([[0,-1.,0]]),1.)[0]]).astype('<f4').tobytes()); f_.write(MC.tobytes()); f_.write(Q.tobytes()); f_.write(R_.tobytes())
print('%.1f MB'%(__import__('os').path.getsize('escena2.bin')/1e6)); cv2.imwrite('/tmp/q.png',Q[:512,:512,:3])
