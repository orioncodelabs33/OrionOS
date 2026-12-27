#!/bin/bash
# vej.sh "guion" ancho cols : corre el juego con guion y junta las fotos -> /tmp/lam.jpg
cd /orion/juego/app; rm -f /tmp/l*.ppm; LIN=6 ./prueba.sh pc.Banco j "$1"; python3 - $2 $3 <<'P'
import cv2,glob,sys,numpy as np
w,c=int(sys.argv[1]),int(sys.argv[2]); F=sorted(glob.glob('/tmp/l*.ppm'),key=lambda f:int(f[6:-4])); o=[cv2.resize(cv2.imread(f),(w,w*9//16),interpolation=cv2.INTER_AREA) for f in F]
while len(o)%c: o.append(o[0]*0)
cv2.imwrite('/tmp/lam.jpg',np.concatenate([np.concatenate(o[i:i+c],1) for i in range(0,len(o),c)],0),[1,90])
P
