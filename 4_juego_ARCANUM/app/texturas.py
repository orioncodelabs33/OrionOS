"""Empaqueta en ASTC: losas, ruido y dibujos de fuego/humo."""
import sys; sys.argv=['x']; import numpy as np,cv2; from hornea import astc,SAL; import losas
N=1024
def brillo(q): q=q.copy(); q[...,3]=(np.sqrt(q[...,3]/255.)*255+.5).astype(np.uint8); return q # el reflejo del piso usa la raiz
for n in losas.LOSAS: open(SAL+f't_{n}.bin','wb').write(astc(brillo(np.load(f'crudo/t_{n}.npy')),5,True))
def rv(o,s,M=256): r=np.random.default_rng(s); fx=np.fft.fftfreq(M)*M; k=np.hypot(fx[None],fx[:,None]); a=np.where((k>=o[0])&(k<o[1]),1/np.maximum(k,1)**1.4,0); z=np.real(np.fft.ifft2(np.fft.fft2(r.normal(size=(M,M)))*a)); z=(z-z.mean())/z.std(); return np.clip(z*.22+.5,0,1)
R=(np.stack([rv((2,20),1),rv((6,90),2),rv((2,8),3),np.ones((256,256))],-1)*255).astype(np.uint8); open(SAL+'t_ruido.bin','wb').write(astc(R,4,True))
for n in('fuego','humo','nube'): im=cv2.imread(f'/orion/juego/fx/{n}.png',cv2.IMREAD_UNCHANGED); print(n,im.shape,im.reshape(-1,im.shape[-1]).max(0),im.reshape(-1,im.shape[-1]).mean(0).round(1))
