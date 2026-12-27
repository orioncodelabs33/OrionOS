"""Junta los retratos en un atlas de 6x6 con transparencia."""
import sys; sys.argv=['x']; import cv2,numpy as np; from hornea import astc,SAL
C=160; A=np.zeros((C*6,C*6,4),np.uint8)
for n in range(1,35):
    a=cv2.imread(f'/tmp/r{n}_0.ppm').astype(np.float32); b=cv2.imread(f'/tmp/r{n}_1.ppm').astype(np.float32); al=np.clip(1-(b-a).mean(-1)/255,0,1); a,al=a[:,280:1000],al[:,280:1000]; a=cv2.resize(a,(C,C),interpolation=cv2.INTER_AREA); al=cv2.resize(al,(C,C),interpolation=cv2.INTER_AREA); rgb=np.clip(a/np.maximum(al[...,None],.05),0,255); i,j=(n-1)//6,(n-1)%6; A[i*C:i*C+C,j*C:j*C+C]=np.dstack([rgb[...,::-1],al*255]).astype(np.uint8)
open(SAL+'t_retratos.bin','wb').write(astc(A,5,True)); f=A[...,:3]*(A[...,3:]/255.)+np.array([60,40,70])*(1-A[...,3:]/255.); cv2.imwrite('/tmp/x.jpg',f[...,::-1]); cv2.imwrite('crudo/retratos.png',A[...,[2,1,0,3]])
