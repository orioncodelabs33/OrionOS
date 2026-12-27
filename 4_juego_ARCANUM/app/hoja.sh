#!/bin/bash
# hoja.sh modo "lista" arena cuadros ancho cols [rival] : corre un modo de PruebaDuelo por mago y arma una lamina
cd /orion/juego/app; rm -f /tmp/l*.ppm /tmp/hj_*.jpg; m=$1; L=$2; ar=$3; cu=$4; w=$5; c=$6
for n in ${L//,/ }; do rm -f /tmp/l*.ppm; LIN=6 ./prueba.sh pc.Banco d $m $n $ar $cu $7 | grep -v "error 0"; python3 - $n $w <<'P'
import cv2,glob,sys,numpy as np
n,w=int(sys.argv[1]),int(sys.argv[2]); F=sorted(glob.glob('/tmp/l*.ppm'),key=lambda f:int(f[6:-4])); o=[cv2.resize(cv2.imread(f),(w,w*9//16),interpolation=cv2.INTER_AREA) for f in F]
cv2.putText(o[0],str(n),(6,24),0,.8,(0,255,255),2); cv2.imwrite('/tmp/hj_%02d.jpg'%n,np.concatenate(o,1),[1,92])
P
done; python3 - $c <<'P'
import cv2,glob,sys,numpy as np
c=int(sys.argv[1]); o=[cv2.imread(f) for f in sorted(glob.glob('/tmp/hj_*.jpg'))]
while len(o)%c: o.append(o[0]*0)
cv2.imwrite('/tmp/lam.jpg',np.concatenate([np.concatenate(o[i:i+c],1) for i in range(0,len(o),c)],0),[1,86])
P
