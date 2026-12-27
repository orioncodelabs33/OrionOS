"""logo del menu (ASTC), icono y banner de la app"""
import sys; sys.argv=['x']; import cv2,numpy as np,os; from hornea import astc,SAL
L='/orion/juego/logo/salida/'; a=cv2.imread(L+'logo-transparente.png',-1); m=a[...,3]>6; ys=np.nonzero(m[700:].any(1))[0]+700; y0,y1=max(ys[0],760),ys[-1]+8; xs=np.nonzero(m[y0:y1].any(0))[0]; x0,x1=xs[0],xs[-1]; print(y0,y1,x0,x1)
c=a[y0:y1,x0:x1].astype(np.float32); al=c[...,3:]/255; W=640; H=int(round((y1-y0)*W/(x1-x0)/4)*4); p=cv2.resize(c[...,:3]*al,(W,H),interpolation=cv2.INTER_AREA); q=cv2.resize(al,(W,H),interpolation=cv2.INTER_AREA); r=np.zeros((H,W,4),np.uint8); r[...,:3]=np.clip(p/np.maximum(q[...,None],1/255),0,255)[...,::-1]; r[...,3]=(q*255).astype(np.uint8); open(SAL+'t_logo.bin','wb').write(astc(r,4,False)); print('logo',W,H,os.path.getsize(SAL+'t_logo.bin'))
R='/orion/juego/app/android/res/'; os.makedirs(R+'mipmap-xhdpi',exist_ok=True); os.makedirs(R+'drawable-nodpi',exist_ok=True)
i=cv2.imread(L+'icono-1024.png'); cv2.imwrite(R+'mipmap-xhdpi/ic.png',cv2.resize(i,(256,256),interpolation=cv2.INTER_AREA))
b=cv2.imread(L+'logo-fondo-oscuro.png'); h,w=b.shape[:2]; k=.80; cw,ch=int(w*k),int(h*k); y=int(h*.115); x=(w-cw)//2; cv2.imwrite(R+'drawable-nodpi/banner.png',cv2.resize(b[y:y+ch,x:x+cw],(640,360),interpolation=cv2.INTER_AREA)); print([ (f,os.path.getsize(R+f)) for f in('mipmap-xhdpi/ic.png','drawable-nodpi/banner.png')])
