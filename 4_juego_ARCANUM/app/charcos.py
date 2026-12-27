"""que triangulos del piso pueden tener agua: el resto se dibuja con un sombreado sin reflejo, igual a la vista y mucho mas barato -> datos/charcos.bin (12 arenas x 280 bytes, un bit por triangulo)"""
import sys,struct,numpy as np,cv2; sys.path.insert(0,'/orion/juego/horno')
import astc_encoder as ae
def texs(f):
    d=open(f,'rb').read(); o=4; n,cl,lo,nc=struct.unpack_from('<4i',d,o); o+=16+4*nc; ca=struct.unpack_from('<8f',d,o); o+=32; c=(3+3+3+2+3+3+3+3+3+4+18); A=struct.unpack_from('<%df'%c,d,o); B=struct.unpack_from('<%df'%c,d,o+4*c); o+=2*c*4
    k=struct.unpack_from('<i',d,o)[0]; o+=4+k*36; e=struct.unpack_from('<i',d,o)[0]; o+=4+e*16; m=struct.unpack_from('<i',d,o)[0]; o+=4+m*32; nv,ni,nr=struct.unpack_from('<3i',d,o); o+=12+nv*32+ni*2+(ni%2)*2+nr*12+2048+16; r=[]
    for t in range(4):
        w,h,b,nm=struct.unpack_from('<4i',d,o); o+=16; q=[]
        for i in range(nm): s=struct.unpack_from('<i',d,o)[0]; q.append(d[o+4:o+4+s]); o+=4+s+(-s%4)
        r.append((w,h,b,q))
    return ca,max(A[26],B[26]),r
def dec(w,h,b,e): c=ae.ASTCContext(ae.ASTCConfig(ae.ASTCProfile.LDR,b,b,1,60)); z=ae.ASTCImage(ae.ASTCType.U8,w,h,1); x=c.decompress(e,z,ae.ASTCSwizzle.from_str('RGBA')); return np.frombuffer(x.data if hasattr(x,'data') else z.data,np.uint8).reshape(h,w,4)
NA,NQ=64,18; sal=b''
for n in range(12):
    ca,pul,r=texs('datos/a%02d.bin'%n); rp=ca[0]; mo=np.zeros(2240,bool)
    if pul>.05: mo[:]=True
    elif ca[2]>0:
        w,h,b,q=r[2]; al=dec(w,h,b,q[0])[...,3]; ag=cv2.dilate((al>54).astype(np.uint8),np.ones((13,13),np.uint8)); P=[(0,0)]+[(rp*(i+1)/NQ*np.cos(a*2*np.pi/NA),rp*(i+1)/NQ*np.sin(a*2*np.pi/NA)) for i in range(NQ) for a in range(NA+1)]; T=[(0,a+2,a+1) for a in range(NA)]
        for i in range(NQ-1):
            for a in range(NA): e=1+i*(NA+1)+a; f=e+NA+1; T+=[(e,f+1,f),(e,e+1,f+1)]
        for t,tr in enumerate(T): p=np.array([[(P[k][0]/24+.5)*w,(P[k][1]/24+.5)*h] for k in tr]); m=np.zeros((h,w),np.uint8) if 0 else None; x0,y0=np.floor(p.min(0)).astype(int); x1,y1=np.ceil(p.max(0)).astype(int)+1; z=np.zeros((y1-y0+1,x1-x0+1),np.uint8); cv2.fillConvexPoly(z,np.round(p-[x0,y0]).astype(np.int32),1); s=ag[max(y0,0):y1+1,max(x0,0):x1+1]; z=z[:s.shape[0],:s.shape[1]]; mo[t]=bool((s&z).any())
    ar=np.array([ (1/NQ)**2 /NA]*NA+[ (((i+2)/NQ)**2-((i+1)/NQ)**2)/NA/2 for i in range(NQ-1) for a in range(NA) for _ in(0,1)]); print(n,'charco %.2f pul %.2f'%(ca[2],pul),'mojado %.0f%% del piso'%(100*(ar*mo).sum()/ar.sum())); sal+=np.packbits(mo,bitorder='little').tobytes()
open('datos/charcos.bin','wb').write(sal)
