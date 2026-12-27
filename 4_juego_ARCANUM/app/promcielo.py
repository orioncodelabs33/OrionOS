"""color medio del cielo bajo de cada arena, sacado de lo horneado (aNN.bin): fondo del reflejo de los magos en los charcos -> datos/cielos.bin. Correr despues de hornear."""
import sys,struct,numpy as np,cv2; sys.argv=['x']
src=open('/orion/juego/app/charcos.py').read().split('NA,NQ=')[0].replace('range(4)','range(10)'); exec(src); B=[]
for n in range(12):
    ca,pul,r=texs('datos/a%02d.bin'%n)
    for k in(0,1):
        w,h,b,q=r[8+k]; im=dec(w,h,b,q[0])[...,:3]/255.; el=(np.arange(h)+.5)/h*70-10; a=(np.arange(w)+.5)/w*2*np.pi; m=((el>4)&(el<34))[:,None]&(np.sin(a)<-.25)[None]; c=im[m].mean(0); B.append(c); print(n,'AB'[k],(c*255).round())
open('datos/cielos.bin','wb').write(np.array(B,'<f4').tobytes())
