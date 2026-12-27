#!/bin/bash
# zoom.sh "3 6 7" columnas ancho : recorte a buena resolucion de la ultima lamina -> /tmp/z.jpg
python3 - "$1" $2 $3 <<'P'
import cv2,sys,numpy as np
o=[]; c=int(sys.argv[2]); w=int(sys.argv[3])
for n in map(int,sys.argv[1].split()):
    a=cv2.imread('/tmp/l%d.ppm'%n)[60:640,400:860]; a=cv2.resize(a,(w,w*58//46),interpolation=cv2.INTER_AREA if w<460 else cv2.INTER_CUBIC); cv2.putText(a,str(n),(5,20),0,.6,(0,255,255),2); o.append(a)
while len(o)%c: o.append(o[0]*0)
cv2.imwrite('/tmp/z.jpg',np.concatenate([np.concatenate(o[i:i+c],1) for i in range(0,len(o),c)],0),[1,90])
P
