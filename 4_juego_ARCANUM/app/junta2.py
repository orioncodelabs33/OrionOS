import cv2,numpy as np,sys
de,ha,cols,w=[int(x) for x in sys.argv[1:5]]; o=[cv2.resize(cv2.imread(f'/tmp/l{n}.ppm'),(w,w*9//16),interpolation=cv2.INTER_AREA) for n in range(de,ha+1)]
while len(o)%cols: o.append(o[0]*0)
cv2.imwrite('/tmp/lam.jpg',np.concatenate([np.concatenate(o[i:i+cols],1) for i in range(0,len(o),cols)],0),[1,88])
