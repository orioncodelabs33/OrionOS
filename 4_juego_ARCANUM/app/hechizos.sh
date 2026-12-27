#!/bin/bash
# hechizos.sh arena n1 n2 n3 n4 : 9 fotos de cada mago
cd /orion/juego/app; rm -f /tmp/h_*.ppm; A=$1; shift; k=1; for n in "$@"; do ./prueba.sh pc.Banco d hechizo $n $A ${MO:--4,5,16} | grep -v "error 0"; for i in 1 2 3 4 5 6 7 8 9; do mv /tmp/l$i.ppm /tmp/h_$k.ppm 2>/dev/null; k=$((k+1)); done; done
python3 - <<'P'
import cv2,numpy as np,glob
o=[]
for i in range(1,100):
    try: im=cv2.imread(f'/tmp/h_{i}.ppm'); o.append(cv2.resize(im,(320,180),interpolation=cv2.INTER_AREA))
    except Exception: break
while len(o)%6: o.append(o[0]*0)
cv2.imwrite('/tmp/lam.jpg',np.concatenate([np.concatenate(o[i:i+6],1) for i in range(0,len(o),6)],0),[1,88])
P
