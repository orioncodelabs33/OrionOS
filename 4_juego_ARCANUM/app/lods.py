"""Detalle medio de cada mago: solo un listado de triangulos sobre los mismos puntos del detalle fino. Se agrega al final de mXX.bin (marca LODM)."""
import math,struct,sys,glob,os,numpy as np,meshoptimizer as mo
import ctypes as C; from meshoptimizer._loader import lib; U,F=C.POINTER(C.c_uint),C.POINTER(C.c_float); Z=C.c_size_t; lib.meshopt_simplifyWithAttributes.argtypes=[U,U,Z,F,Z,Z,F,Z,F,Z,C.POINTER(C.c_ubyte),Z,C.c_float,C.c_uint,F]; lib.meshopt_simplifyWithAttributes.restype=Z
P=float(sys.argv[1]) if len(sys.argv)>1 else .25; TOPE=5000; ERR=float(sys.argv[2]) if len(sys.argv)>2 else .0055
for f in (['datos/%s.bin'%a for a in os.environ['SOLO'].split(',')] if os.environ.get('SOLO') else sorted(glob.glob('datos/m[0-9][0-9].bin'))+['datos/atre.bin','datos/hueco.bin']):
    d=open(f,'rb').read(); i=d.rfind(b'LODM'); d=d[:i] if i>0 and i+8+struct.unpack_from('<i',d,i+4)[0]*2+16>=len(d) else d
    o=4+9*4+8+12+12+33*4; nv,ni=struct.unpack_from('<2i',d,o); o+=8; V=np.frombuffer(d,np.uint8,nv*32,o).reshape(nv,32); I=np.frombuffer(d,'<u2',ni,o+nv*32).astype(np.uint32)
    # huesos de mayor a menor peso: el detalle medio usa solo los dos primeros
    V=V.copy(); od=np.argsort(-V[:,28:32].astype(int),1,kind='stable'); V[:,24:28]=np.take_along_axis(V[:,24:28],od,1); V[:,28:32]=np.take_along_axis(V[:,28:32],od,1); d=bytearray(d); d[o:o+nv*32]=V.tobytes(); d=bytes(d); V=np.frombuffer(d,np.uint8,nv*32,o).reshape(nv,32)
    pos=(np.frombuffer(V[:,:6].tobytes(),'<i2').reshape(nv,3)/32767.*4).astype(np.float32).copy(); nor=(np.frombuffer(V[:,8:11].tobytes(),'i1').reshape(nv,3)/127.).astype(np.float32); col=(V[:,12:15]/255.).astype(np.float32); mat=(V[:,16:20]/255.).astype(np.float32); emi=(V[:,20:23]/255.).astype(np.float32)
    hue=np.zeros((nv,17),np.float32); 
    for k in range(4): np.add.at(hue,(np.arange(nv),np.minimum(V[:,24+k],16)),V[:,28+k]/255.)
    # solo se comparan los huesos mas usados (la libreria acepta hasta 32 atributos)
    # la cabeza se deja entera: es una esfera y se nota enseguida si queda con puntas
    cue=struct.unpack_from('<f',d,4+8)[0]; Q=np.frombuffer(d,'<f4',33,4+9*4+8+24); a=Q[19]; ux,uy,uz=Q[0]+Q[3]*1.35,Q[1]+.62,Q[2]+Q[4]*1.35; ce=np.array([ux+math.sin(a)*.03,uy+.222+cue,uz+.030+.02*math.cos(a)]); r=np.linalg.norm(pos-ce,axis=1); cab=(hue[:,3]>.5); h,b=np.histogram(r[cab],np.arange(.10,.30,.004)); R=b[h.argmax()]+.002; fija=(cab&(np.abs(r-R)<.010)).astype(np.uint8)
    A=np.concatenate([nor,col,mat,emi,hue],1).astype(np.float32).copy(); W=np.array([.02]*3+[.012]*3+[.008]*4+[.012]*3+[.006]*17,np.float32); out=np.zeros(ni,np.uint32); err=np.zeros(1,np.float32)
    # cada pieza por separado: el error permitido es chico para las piezas chicas (eslabones, remaches) y nunca mas de ERR metros
    _,sol=np.unique(np.round(pos*8000).astype(np.int64),axis=0,return_inverse=True); sol=sol.ravel(); T=I.reshape(-1,3); from scipy.sparse import coo_matrix; from scipy.sparse.csgraph import connected_components as cc; t=sol[T]; nn=sol.max()+1; g=coo_matrix((np.ones(len(t)*2),(np.r_[t[:,0],t[:,1]],np.r_[t[:,1],t[:,2]])),(nn,nn)); nc,co=cc(g,False); ct=co[t[:,0]]; L=[]; quit=0
    for ERR_ in (ERR,ERR*1.2,ERR*1.45):
        L=[]
        for c in range(nc):
            J0=T[ct==c].ravel().astype(np.uint32)
            if not len(J0): continue
            q=pos[J0]; ta=float(np.linalg.norm(q.max(0)-q.min(0))); out=np.zeros(len(J0),np.uint32); e=min(ERR_,ta*.12*ERR_/ERR)
            if V[J0,11].astype(np.int8).mean()<60: # cosa delgada (hilo, cadena): el error no puede pasar de una parte de su grosor
                x=pos[J0].reshape(-1,3,3)-q.mean(0); cr=np.cross(x[:,1]-x[:,0],x[:,2]-x[:,0]); gr=4*abs((x[:,0]*cr).sum()/6)/max(np.linalg.norm(cr,axis=1).sum()/2,1e-9); e=min(e,max(.0006,.30*gr))
            n=mo.simplify_with_attributes(out,J0,pos,A,W,target_index_count=int(len(J0)*P)//3*3,vertex_lock=fija,target_error=e,options=mo.SIMPLIFY_ERROR_ABSOLUTE)
            L.append(out[:n].copy())
        if sum(map(len,L))/3<=TOPE: break
    J=np.concatenate(L)
    # piezas huecas (sombrero, hongo, campana): la cara de adentro tapaba a la de afuera. Esas van primero y se dibujan sin la cara de atras
    nm=os.path.basename(f)[:3]; HUECAS={'m14':(3,)}.get(nm,()); hu=hue.argmax(1); esh=np.isin(hu,HUECAS)&~((V[:,11].astype(np.int8)>63))
    def orden(J,VV,pp,esh):
        J=J.reshape(-1,3); o=[]; c=0
        for pas in (0,1):
            q=esh[J].all(1); k=J[q if pas==0 else ~q].ravel().astype(np.uint32)
            if pas==0: c=len(k)
            if not len(k): continue
            if pas==0: # cara para afuera segun su normal
                k=k.reshape(-1,3); N_=np.cross(pp[k[:,1]]-pp[k[:,0]],pp[k[:,2]]-pp[k[:,0]]); nn_=(np.frombuffer(VV[:,8:11].tobytes(),'i1').reshape(-1,3).astype(np.float32))[k].sum(1); m=(N_*nn_).sum(1)<0; k[m]=k[m][:,[0,2,1]]; k=k.ravel().copy()
            a=np.zeros(len(k),np.uint32); mo.optimize_vertex_cache(a,k,vertex_count=len(VV)); b=np.zeros(len(k),np.uint32); mo.optimize_overdraw(b,a,pp,threshold=1.08); o.append(b)
        return np.concatenate(o),c
    K,c2=orden(J,V,pos,esh); n=len(K); K0,c0=orden(I,V,pos,esh); d=bytearray(d); d[o+nv*32:o+nv*32+ni*2]=K0.astype('<u2').tobytes()
    o1=o+nv*32+ni*2+(ni%2)*2; nv1,ni1=struct.unpack_from('<2i',d,o1); o1+=8; V1=np.frombuffer(bytes(d),np.uint8,nv1*32,o1).reshape(nv1,32); I1=np.frombuffer(bytes(d),'<u2',ni1,o1+nv1*32).astype(np.uint32); p1=(np.frombuffer(V1[:,:6].tobytes(),'<i2').reshape(nv1,3)/32767.*4).astype(np.float32).copy(); K1,_=orden(I1,V1,p1,np.zeros(nv1,bool)); d[o1+nv1*32:o1+nv1*32+ni1*2]=K1.astype('<u2').tobytes(); d=bytes(d)
    d+=b'\0'*(-len(d)%4)+b'LODM'+struct.pack('<i',n)+K.astype('<u2').tobytes(); d+=b'\0'*(-len(d)%4)+struct.pack('<2i',c0,c2); open(f,'wb').write(d); print(os.path.basename(f),'tri',ni//3,'->',n//3,'puntos',nv,'->',len(np.unique(K)),'huecas',c0//3,c2//3,'error %.1f mm'%(ERR_*1000),'piezas',nc,'cabeza',int(fija.sum()),'de',int(cab.sum()),'radio %.3f'%R,flush=True)
