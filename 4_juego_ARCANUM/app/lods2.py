"""Detalle de pelea de cada mago (LODL): unos 3400 triangulos, para que cada uno ocupe varios pixeles en la tele. Va al final de mXX.bin (MAG2)."""
import struct,sys,glob,os,numpy as np,meshoptimizer as mo
import ctypes as C; from meshoptimizer._loader import lib; U,F=C.POINTER(C.c_uint),C.POINTER(C.c_float); Z=C.c_size_t; lib.meshopt_simplifyWithAttributes.argtypes=[U,U,Z,F,Z,Z,F,Z,F,Z,C.POINTER(C.c_ubyte),Z,C.c_float,C.c_uint,F]; lib.meshopt_simplifyWithAttributes.restype=Z
from scipy.sparse import coo_matrix; from scipy.sparse.csgraph import connected_components as cc
TOPE=int(os.environ.get('TOPE','3400')); ERR=float(os.environ.get('ERR','.0085'))
for f in ['datos/%s.bin'%a for a in sys.argv[1:]] or sorted(glob.glob('datos/m[0-9][0-9].bin')):
    d=open(f,'rb').read(); assert d[:4]==b'MAG2',f; i=d.rfind(b'LODL'); d=d[:i] if i>0 else d
    o=4+9*4+8+12+12+33*4; nv,ni=struct.unpack_from('<2i',d,o); o+=8; V=np.frombuffer(d,np.uint8,nv*40,o).reshape(nv,40); m=d.rfind(b'LODM'); q=struct.unpack_from('<i',d,m+4)[0]; J=np.frombuffer(d,'<u2',q,m+8).astype(np.uint32); fin=(m+8+q*2+3)&~3; c0,c2=struct.unpack_from('<2i',d,fin); assert fin+8==len(d),(fin,len(d))
    pos=(np.frombuffer(V[:,:6].tobytes(),'<i2').reshape(nv,3)/32767.*4).astype(np.float32).copy(); nor=np.frombuffer(V[:,8:11].tobytes(),'i1').reshape(nv,3)/127.; col=V[:,12:15]/255.; mat=V[:,16:20]/255.; emi=V[:,20:23]/255.; uv=np.frombuffer(V[:,32:36].tobytes(),'<i2').reshape(nv,2)/512.; hue=np.zeros((nv,17)); [np.add.at(hue,(np.arange(nv),np.minimum(V[:,24+k],16)),V[:,28+k]/255.) for k in range(4)]
    A=np.concatenate([nor,col,mat,emi,uv,hue],1).astype(np.float32).copy(); W=np.array([.016]*3+[.012]*3+[.008]*4+[.012]*3+[.010]*2+[.006]*17,np.float32)
    _,sol=np.unique(np.round(pos*8000).astype(np.int64),axis=0,return_inverse=True); sol=sol.ravel(); cab=hue[:,3]>.5
    for mul in (1.,1.25,1.6,2.):
        G=[]
        for a,b in ((0,c2),(c2,len(J))):
            T=J[a:b].reshape(-1,3); L=[]
            if len(T):
                t=sol[T]; nn=sol.max()+1; g=coo_matrix((np.ones(len(t)*2),(np.r_[t[:,0],t[:,1]],np.r_[t[:,1],t[:,2]])),(nn,nn)); nc,co=cc(g,False); ct=co[t[:,0]]
                for c in np.unique(ct):
                    J0=T[ct==c].ravel().astype(np.uint32).copy(); x=pos[J0]; ta=float(np.linalg.norm(x.max(0)-x.min(0))); e=min(ERR*mul,ta*.10*mul)
                    if cab[J0].mean()>.8: e=min(e,.0030*mul)
                    if (V[J0,11].astype(np.int8)<=63).mean()>.5: y=x.reshape(-1,3,3)-x.mean(0); cr=np.cross(y[:,1]-y[:,0],y[:,2]-y[:,0]); gr=4*abs((y[:,0]*cr).sum()/6)/max(np.linalg.norm(cr,axis=1).sum()/2,1e-9); e=min(e,max(.0008,.34*gr))
                    out=np.zeros(len(J0),np.uint32); n=mo.simplify_with_attributes(out,J0,pos,A,W,target_index_count=3*max(4,int(len(J0)/3*.12)),target_error=e,options=mo.SIMPLIFY_ERROR_ABSOLUTE)
                    if ta<.016: n=0 # mas chico que 2 pixeles
                    L.append(out[:n].copy())
            G.append(np.concatenate(L) if L else np.zeros(0,np.uint32))
        if sum(map(len,G))/3<=TOPE*1.12: break
    o_=[]
    for k in G:
        if len(k): a=np.zeros(len(k),np.uint32); mo.optimize_vertex_cache(a,k.astype(np.uint32),vertex_count=nv); b=np.zeros(len(k),np.uint32); mo.optimize_overdraw(b,a,pos,threshold=1.08); o_.append(b)
        else: o_.append(k)
    K=np.concatenate(o_); x=d+b'LODL'+struct.pack('<2i',len(K),len(o_[0]))+K.astype('<u2').tobytes(); x+=b'\0'*(-len(x)%4); open(f,'wb').write(x); print(os.path.basename(f),'fino',ni//3,'medio',q//3,'(%d puntos)'%len(np.unique(J)),'pelea',len(K)//3,'(%d puntos)'%len(np.unique(K)),'error %.1f mm'%(ERR*mul*1000),flush=True)
