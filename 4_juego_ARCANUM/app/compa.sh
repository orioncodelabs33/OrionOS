#!/bin/bash
# compa.sh arena "PRU_A PRU_B .." magos(coma) ancho : cada mago con cada variante, lado a lado -> /tmp/lam.jpg
cd /orion/juego/app; k=0; rm -f /tmp/cq_*.jpg; for P in $2; do for n in ${3//,/ }; do rm -f /tmp/l$n.ppm; PRU=$P LIN=3 ./prueba.sh pc.Banco lamina $1 ${MODO:-1} $n $n | grep -v "^error 0"; python3 -c "
import cv2; a=cv2.imread('/tmp/l$n.ppm')[:,350:910]; a=cv2.resize(a,($4,$4*720//560),interpolation=cv2.INTER_AREA); cv2.putText(a,'$n v$P',(5,20),0,.6,(0,255,255),2); cv2.imwrite('/tmp/cq_%02d_$k.jpg'%$n,a,[1,95])"; done; k=$((k+1)); done; python3 -c "
import cv2,glob,numpy as np
o=[cv2.imread(f) for f in sorted(glob.glob('/tmp/cq_*.jpg'))]; c=int('${5:-4}')
while len(o)%c: o.append(o[0]*0)
cv2.imwrite('/tmp/lam.jpg',np.concatenate([np.concatenate(o[i:i+c],1) for i in range(0,len(o),c)],0),[1,90])"
