#!/bin/bash
# sellos.sh arena n... : 4 fotos por sello
cd /orion/juego/app; rm -f /tmp/h_*.ppm; A=$1; shift; k=1; for n in "$@"; do ./prueba.sh pc.Banco d sello $n $A 45,70,90 | grep -v "error 0"; for i in 2 3 4; do mv /tmp/l$i.ppm /tmp/h_$k.ppm 2>/dev/null; k=$((k+1)); done; done
python3 - <<'P'
import cv2,numpy as np
o=[]
import os
for i in range(1,120):
    if not os.path.exists(f'/tmp/h_{i}.ppm'): continue
    o.append(cv2.resize(cv2.imread(f'/tmp/h_{i}.ppm'),(320,180),interpolation=cv2.INTER_AREA))
while len(o)%6: o.append(o[0]*0)
cv2.imwrite('/tmp/lam.jpg',np.concatenate([np.concatenate(o[i:i+6],1) for i in range(0,len(o),6)],0),[1,88])
P
