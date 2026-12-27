import cv2,numpy as np,sys
de,ha,cols=int(sys.argv[1]),int(sys.argv[2]),int(sys.argv[3]); w=int(sys.argv[4]) if len(sys.argv)>4 else 300; o=[]
for n in range(de,ha+1): im=cv2.imread(f'/tmp/l{n}.ppm')[:,290:990]; im=cv2.resize(im,(w,int(w*720/700)),interpolation=cv2.INTER_AREA); cv2.putText(im,str(n),(6,22),0,.6,(255,255,255),1,cv2.LINE_AA); o.append(im)
while len(o)%cols: o.append(o[0]*0)
cv2.imwrite('/tmp/lam.jpg',np.concatenate([np.concatenate(o[i:i+cols],1) for i in range(0,len(o),cols)],0),[1,88])
