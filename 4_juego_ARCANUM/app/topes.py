"""hasta donde puede ir la camara en cada arena sin quedar atras de una columna: decimetros por cada 10 grados -> clase Topes"""
import struct,numpy as np
R=[]
for n in range(12):
    d=open('datos/a%02d.bin'%n,'rb').read(); o=4; nn,cl,lo,nc=struct.unpack_from('<4i',d,o); o+=16+4*nc; rp=struct.unpack_from('<f',d,o)[0]; o+=32+2*(3+3+3+2+3*5+4+18)*4; k=struct.unpack_from('<i',d,o)[0]; o+=4+k*36; k=struct.unpack_from('<i',d,o)[0]; o+=4+k*16; k=struct.unpack_from('<i',d,o)[0]; o+=4+k*32
    nv,ni,nr=struct.unpack_from('<3i',d,o); o+=12; V=np.frombuffer(np.frombuffer(d,np.uint8,nv*32,o).reshape(nv,32)[:,:12].tobytes(),'<f4').reshape(-1,3); G=np.frombuffer(d,np.uint8,nv*32,o).reshape(nv,32); I=np.frombuffer(d,'<u2',ni,o+nv*32).reshape(-1,3)
    T=V[I]; u=np.random.default_rng(1).random((len(T),30,2)); u=np.where(u.sum(2,keepdims=True)>1,1-u,u); S=(T[:,None,0]+(T[:,None,1]-T[:,None,0])*u[...,:1]+(T[:,None,2]-T[:,None,0])*u[...,1:]).reshape(-1,3)
    r=np.hypot(S[:,0],S[:,2]); q=(S[:,1]>.9)&(S[:,1]<3.2)&(r>7.5); a=((np.degrees(np.arctan2(S[:,2],S[:,0]))+360)%360).astype(int)//10
    m=np.full(36,16.); np.minimum.at(m,a[q],r[q]); c=np.bincount(a[q&(r<m[a]+.4)],minlength=36); R.append(np.minimum(m,16)); print(nn,'rp %.1f'%rp,'%.1f..%.1f'%(m.min(),m.max()),'cerca<7.5:',int(((r<=7.5)&(S[:,1]>.9)&(S[:,1]<3.2)).sum()))
R=np.array(R); R=np.minimum(R,np.minimum(np.roll(R,1,1),np.roll(R,-1,1)))
open('src/arcanum/Topes.java','w').write('package arcanum;\n/** Generado por topes.py: hasta que radio puede ir la camara, en decimetros, cada 10 grados. */\nfinal class Topes { static final short[][] R={'+','.join('{'+','.join(str(int(x*10)) for x in l)+'}' for l in R)+'};\n    static float de(int n,float x,float z){ if(n<0||n>=R.length)return 14; float a=(float)Math.toDegrees(Math.atan2(z,x)); if(a<0)a+=360; a=a/10-.5f; int i=(int)Math.floor(a); float t=a-i; short[] q=R[n]; return ((q[(i%36+36)%36])*(1-t)+q[((i+1)%36+36)%36]*t)/10f; } }\n'); print(R.min(1))
