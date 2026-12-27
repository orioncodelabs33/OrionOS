#!/bin/bash
# duelos.sh de ha cuadros_desde paso n ancho : peleas de la maquina entre magos vecinos, fotos al azar -> /tmp/lam.jpg
cd /orion/juego/app; rm -f /tmp/hj_*.jpg
for x in $(seq $1 $2); do y=$(( (x+15)%33+1 )); rm -f /tmp/l*.ppm; LIN=6 ./prueba.sh pc.Banco d duelo $x $y $(( (x-1)/3 )) $((x*7)) $5 $4 $3 | grep -v "error 0"; python3 - $x $6 <<'P'
import cv2,glob,sys,numpy as np
n,w=int(sys.argv[1]),int(sys.argv[2]); F=sorted(glob.glob('/tmp/l*.ppm'),key=lambda f:int(f[6:-4])); o=[cv2.resize(cv2.imread(f),(w,w*9//16),interpolation=cv2.INTER_AREA) for f in F]
cv2.putText(o[0],str(n),(6,24),0,.8,(0,255,255),2); cv2.imwrite('/tmp/hj_%02d.jpg'%n,np.concatenate(o,1),[1,92])
P
done; python3 - ${7:-1} <<'P'
import cv2,glob,sys,numpy as np
c=int(sys.argv[1]); o=[cv2.imread(f) for f in sorted(glob.glob('/tmp/hj_*.jpg'))]; m=max(x.shape[1] for x in o); o=[np.pad(x,((0,0),(0,m-x.shape[1]),(0,0))) for x in o]
while len(o)%c: o.append(o[0]*0)
cv2.imwrite('/tmp/lam.jpg',np.concatenate([np.concatenate(o[i:i+c],1) for i in range(0,len(o),c)],0),[1,86])
P
