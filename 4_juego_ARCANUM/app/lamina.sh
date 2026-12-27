#!/bin/bash
# lamina.sh arena modo de ha columnas ancho -> /tmp/lam.jpg (cada mago recortado)
cd /orion/juego/app; rm -f /tmp/l*.ppm; LIN=6 ./prueba.sh pc.Banco lamina $1 $2 $3 $4; python3 - $3 $4 $5 $6 <<'P'
import cv2,sys,numpy as np
de,ha,c,w=map(int,sys.argv[1:5]); o=[]
for n in range(de,ha+1):
    a=cv2.imread('/tmp/l%d.ppm'%n)[:,350:910]; a=cv2.resize(a,(w,w*720//560),interpolation=cv2.INTER_AREA); cv2.putText(a,str(n),(5,20),0,.6,(0,255,255),2); o.append(a)
while len(o)%c: o.append(o[0]*0)
cv2.imwrite('/tmp/lam.jpg',np.concatenate([np.concatenate(o[i:i+c],1) for i in range(0,len(o),c)],0),[1,90])
P
