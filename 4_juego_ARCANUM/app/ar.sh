#!/bin/bash
# ar.sh "arenas" "camaras" ancho cols : las dos caras de cada arena desde cada camara (0,1 o grados) -> /tmp/lam.jpg
cd /orion/juego/app; rm -f /tmp/ax_*.jpg; for c in ${2//,/ }; do rm -f /tmp/l*.ppm; LIN=6 ./prueba.sh pc.Banco arenas $c $1 | grep -v "^$"; python3 - $c $1 $3 <<'P'
import cv2,sys
c,A,w=sys.argv[1],sys.argv[2].split(','),int(sys.argv[3])
for i,a in enumerate(A):
    for f in (0,1): im=cv2.resize(cv2.imread('/tmp/l%d.ppm'%(i*2+f+1)),(w,w*9//16),interpolation=cv2.INTER_AREA); cv2.putText(im,'%s%s %s'%(a,'AB'[f],c),(6,20),0,.6,(0,255,255),2); cv2.imwrite('/tmp/ax_%02d_%s_%s.jpg'%(int(a),f,c.zfill(3)),im,[1,93])
P
done; python3 - $4 <<'P'
import cv2,sys,glob,numpy as np
c=int(sys.argv[1]); o=[cv2.imread(f) for f in sorted(glob.glob('/tmp/ax_*.jpg'))]
while len(o)%c: o.append(o[0]*0)
cv2.imwrite('/tmp/lam.jpg',np.concatenate([np.concatenate(o[i:i+c],1) for i in range(0,len(o),c)],0),[1,88])
P
