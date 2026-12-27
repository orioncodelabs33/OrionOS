"""Humo: 4 bocanadas de 16 cuadros, volumen con luz de arriba (8x8 celdas de 128)."""
import sys; sys.argv=['x']; import numpy as np,cv2; from hornea import astc,SAL,premul; from scipy.ndimage import map_coordinates
N=80; q=(np.arange(N)+.5)/N*2-1; Z,Y,X=np.meshgrid(q,q,q,indexing='ij'); M=64
def ruido(s,an=2.6): r=np.random.default_rng(s); f=np.fft.fftfreq(M)*M; k=np.sqrt(f[:,None,None]**2+f[None,:,None]**2+f[None,None]**2); a=np.where((k>=1)&(k<26),1/np.maximum(k,1)**an,0); z=np.real(np.fft.ifftn(np.fft.fftn(r.normal(size=(M,M,M)))*a)); return ((z-z.mean())/z.std()).astype(np.float32)
S=lambda a,b,v:(lambda t:t*t*(3-2*t))(np.clip((v-a)/(b-a),0,1)); at=np.zeros((1024,1024,4),np.float32)
for v in range(4):
    n1,n2=ruido(v*2+1,2.3),ruido(v*2+2,1.9)
    for f in range(16):
        t=f/15; R=np.sqrt(X*X+Y*Y+Z*Z); sw=.9*t; cx=X*np.cos(sw*Y)-Z*np.sin(sw*Y); cz=X*np.sin(sw*Y)+Z*np.cos(sw*Y); e=1.05-.25*t
        def m(n,k,o): return map_coordinates(n,[(cz*k*e+o)*M/4%M,(Y*k*e-t*.55+o)*M/4%M,(cx*k*e+o)*M/4%M],order=1,mode='wrap')
        d=S(.0,.34,(.62+.20*t)-R+.17*m(n1,1.15,v)+.075*m(n2,2.4,v+.4)-.05*t); d*=(1-.55*t)*S(.98,.76,R); sh=np.exp(-np.cumsum(d,axis=1)*.16); sh2=np.exp(-np.cumsum(d,axis=2)*.10); L=.16+.62*sh+.30*sh2; T=np.cumprod(1-np.clip(d*.20,0,1),axis=0); Tp=np.concatenate([np.ones((1,N,N)),T[:-1]]); w=Tp-T; al=1-T[-1]; to=(w*L).sum(0)/np.maximum(al,1e-3); k=v*16+f; i,j=k//8,k%8; im=cv2.resize(np.dstack([to,al]).astype(np.float32),(128,128),interpolation=cv2.INTER_CUBIC); at[i*128:i*128+128,j*128:j*128+128]=np.dstack([im[...,0]]*3+[im[...,1]])
at=(np.clip(at*[1,1,1,1.05],0,1)*255).astype(np.uint8); open(SAL+'t_nube.bin','wb').write(astc(premul(at),6,True)); cv2.imwrite('/tmp/x.png',cv2.resize((at[...,:3]*(at[...,3:]/255.)).astype(np.uint8),(768,768),interpolation=cv2.INTER_AREA))
