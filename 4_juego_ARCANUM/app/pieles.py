"""Ultimo paso de los magos: a cada vertice fino le pone lugar en la tela (uv), tangente, capa de superficie y sombra propia (oclusion). Lee datos/mXX.bin (ya con LODM) y /tmp/piel/mXX.npz; escribe MAG2."""
import sys,struct,numpy as np,glob,os,trimesh; from trimesh.ray.ray_pyembree import RayMeshIntersector as RMI
TAM={0:.30,1:.42,2:.24,3:.30,4:.32,5:.24,6:.34,7:.34,8:.46,9:.34,10:.20,11:.46,12:1.,13:.27,14:.62,15:.36,16:.40,17:.36,18:.44,19:.44,20:.30,21:.27,22:.42,23:.44}
def hemis(k,s): r=np.random.default_rng(s); u=(np.arange(k)+r.random())/k; a=np.arange(k)*2.39996; q=np.sqrt(u); return np.stack([np.cos(a)*q,np.sin(a)*q,np.sqrt(1-u)],1)
def uno(f):
    d=open(f,'rb').read(); nm=os.path.basename(f)[:-4]; z=np.load('/tmp/piel/%s.npz'%nm); assert d[:4]==b'MAG1',f
    o=4+9*4+8+12+12+33*4; ca=d[4:o]; nv,ni=struct.unpack_from('<2i',d,o); o+=8; V=np.frombuffer(d,np.uint8,nv*32,o).reshape(nv,32).copy(); I=np.frombuffer(d,'<u2',ni,o+nv*32).astype(int); o+=nv*32+ni*2+(ni%2)*2; i=d.rfind(b'LODM'); q=struct.unpack_from('<i',d,i+4)[0]; J=np.frombuffer(d,'<u2',q,i+8).astype(int); fin=(i+8+q*2+3)&~3; c0,c2=struct.unpack_from('<2i',d,fin)
    nv1,ni1=struct.unpack_from('<2i',d,o); r1=bytearray(d[o:i]); V1=np.frombuffer(d,np.uint8,nv1*32,o+8).reshape(nv1,32).copy(); V1[:,15]=255; r1[8:8+nv1*32]=V1.tobytes(); r1=bytes(r1).rstrip(b'\0') if False else bytes(r1)
    P=np.frombuffer(V[:,:6].tobytes(),'<i2').reshape(nv,3)/32767.*4; N=np.frombuffer(V[:,8:11].tobytes(),'i1').reshape(nv,3)/127.; N=N/np.maximum(np.linalg.norm(N,axis=1,keepdims=True),1e-6); do=V[:,11].astype(np.int8)>63; la,mp,uv,gl=z['la'],z['mp'],z['uv'],z['gl']; assert len(la)==nv,(len(la),nv)
    b=np.minimum(V[:,24],16); R=z['mR'][b]; p0=z['mp0'][b]; q=np.einsum('nji,nj->ni',R,P-p0); nl=np.einsum('nji,nj->ni',R,N); pel=z['mp0'][1]; tam=np.array([TAM[k] for k in la])
    T3=np.concatenate([I.reshape(-1,3),J.reshape(-1,3)]); dic={}; nue=[]; out=np.empty_like(T3)
    for t,tr in enumerate(T3):
        a=tr[0]; m=mp[a]; L=la[a]; s=TAM[int(L)]
        if m==3 and L==12:
            u=uv[tr].copy()
            if u[:,0].max()-u[:,0].min()>1.6: per=uv[(la==12)][:,0].max(); u[u[:,0]<per*.5,0]+=per
        elif m==3: u=uv[tr].copy()/s*.42
        elif m==1:
            x=P[tr]-pel; an=np.arctan2(x[:,0],-x[:,2]); 
            if an.max()-an.min()>np.pi: an=np.where(an<0,an+2*np.pi,an)
            k=max(1,round(2*np.pi*.22/s)); u=np.stack([an/(2*np.pi)*k,-x[:,1]/s],1)
        elif m==2: x=P[tr]-pel; u=np.stack([x[:,0]/s,-x[:,1]/s],1)
        else:
            c=np.abs(nl[tr].sum(0)); e=0 if c[0]>=c[2] and c[0]>=c[1]*.9 else 2 if c[2]>=c[1]*.9 else 1; x=q[tr]; u=np.stack([x[:,2] if e==0 else x[:,0],-(x[:,1] if e!=1 else x[:,2])],1)/s+[e*.37,e*.21]
        for j in range(3):
            k=(int(tr[j]),int(round(u[j,0]*512)),int(round(u[j,1]*512))); g=dic.get(k)
            if g is None: g=dic[k]=len(nue); nue.append(k)
            out[t,j]=g
    nue=np.array(nue); og=nue[:,0]; uvq=np.stack([nue[:,1],nue[:,2]],1); nt=len(I)//3; assert np.abs(uvq).max()<32767,np.abs(uvq).max(); assert len(nue)<65535
    # tangente: hacia donde crece U
    A=P[og]; U=uvq/512.; ta=np.zeros((len(og),3)); t=out[:nt]; e1=A[t[:,1]]-A[t[:,0]]; e2=A[t[:,2]]-A[t[:,0]]; d1=U[t[:,1]]-U[t[:,0]]; d2=U[t[:,2]]-U[t[:,0]]; de=d1[:,0]*d2[:,1]-d2[:,0]*d1[:,1]; de=np.where(np.abs(de)<1e-9,1e-9,de); tt=(e1*d2[:,1:]-e2*d1[:,1:])/de[:,None]; tt/=np.maximum(np.linalg.norm(tt,axis=1,keepdims=True),1e-9); [np.add.at(ta,t[:,j],tt) for j in range(3)]; Nn=N[og]; ta-=Nn*(ta*Nn).sum(1)[:,None]; l=np.linalg.norm(ta,axis=1); ta=np.where(l[:,None]>1e-6,ta/np.maximum(l,1e-9)[:,None],np.stack([Nn[:,2],0*l,-Nn[:,0]],1)+1e-6); ta/=np.maximum(np.linalg.norm(ta,axis=1,keepdims=True),1e-9)
    # sombra propia: 72 rayos cortos por punto
    tm=trimesh.Trimesh(P,I.reshape(-1,3),process=False); rm=RMI(tm); K=72; h=hemis(K,3); ax=np.where(np.abs(N[:,1:2])<.9,[[0,1,0]],[[1,0,0]]); tx=np.cross(ax,N); tx/=np.maximum(np.linalg.norm(tx,axis=1,keepdims=True),1e-9); bx=np.cross(N,tx); D=(h[None,:,0:1]*tx[:,None]+h[None,:,1:2]*bx[:,None]+h[None,:,2:]*N[:,None]).reshape(-1,3); O=np.repeat(P+N*.006,K,0); loc,ir,_=rm.intersects_location(O,D,multiple_hits=False); dis=np.full(len(O),9.); dis[ir]=np.linalg.norm(loc-O[ir],axis=1); ao=np.clip(dis/.30,0,1)**.7; ao=ao.reshape(nv,K).mean(1); li=V[:,19]//32==3; ao[li]=1; ao=np.clip(.18+.90*ao,0,1)
    W=np.zeros((len(og),40),np.uint8); W[:,:32]=V[og]; W[:,15]=(ao[og]*255).astype(np.uint8); W[:,23]=gl[og]; W[:,32:36]=np.frombuffer(uvq.astype('<i2').tobytes(),np.uint8).reshape(-1,4); W[:,36:39]=np.frombuffer((ta*127).round().astype(np.int8).tobytes(),np.uint8).reshape(-1,3); W[:,39]=la[og]
    I2=out[:nt].ravel().astype('<u2'); J2=out[nt:].ravel().astype('<u2'); x=b'MAG2'+ca+struct.pack('<2i',len(og),len(I2))+W.tobytes()+I2.tobytes()+b'\0'*(len(I2)%2*2)+r1; x+=b'\0'*(-len(x)%4)+b'LODM'+struct.pack('<i',len(J2))+J2.tobytes(); x+=b'\0'*(-len(x)%4)+struct.pack('<2i',c0,c2); open(f,'wb').write(x); return '%s puntos %d->%d tri %d/%d ao %.2f %d KB'%(nm,nv,len(og),len(I2)//3,len(J2)//3,ao.mean(),len(x)//1024)
if __name__=='__main__':
    import multiprocessing as mp; F=['datos/'+a+'.bin' for a in sys.argv[1:]]
    with mp.Pool(2) as p: [print(r,flush=True) for r in p.imap(uno,F)]
