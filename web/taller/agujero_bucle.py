"""agujero_bucle.py [prueba] : el agujero negro del viaje espacial, con la camara casi quieta y sin fin, para el mosaico del inicio"""
import sys,os,math,subprocess,time
os.chdir('/orion/viaje'); sys.path.insert(0,'/orion/viaje'); import motor; motor.W=960; motor.H=864
import numpy as np
from motor import *
W,H=960,864; T=8.; FPS=30; X=1.
def cuadro(t,u):
    q=2*math.pi*u/T; a=-.10+.055*math.sin(q); r=19.5+.7*math.sin(q+.8); y=2.5+.42*math.sin(q+2.1); p=(r*math.sin(a),y,-r*math.cos(a)); c=cam(p,(0,-.35,0),1.02,.13+.02*math.sin(q+1.),t=3+t*1.15,w=W,h=H); o=lienzo(W,H); run('agujero','agujero',o,c,nor((.05,1,.05)),13.,1.05,170); return o
if len(sys.argv)>1:
    a=time.time(); motor.revelar.__globals__['W']=W; motor.revelar.__globals__['H']=H; im=revelar(cuadro(1.,1.),expo=1.); print(round(time.time()-a,2)); import cv2; cv2.imwrite('/tmp/ag.jpg',im[:,:,::-1],[1,90]); sys.exit()
N=int(T*FPS); K=int(X*FPS); ff=subprocess.Popen(['ffmpeg','-v','error','-y','-f','rawvideo','-pix_fmt','rgb24','-s','%dx%d'%(W,H),'-r',str(FPS),'-i','-','-an','-c:v','libx264','-preset','slow','-crf','14','-pix_fmt','yuv420p','/orion/web/r4/agujero.mp4'],stdin=subprocess.PIPE); a=time.time()
for i in range(N):
    t=i/FPS; o=cuadro(t+T if i<K else t,t)
    if i<K: k=i/K; k=k*k*(3-2*k); o=o*(1-k)+cuadro(t,t)*k    # el final se funde con el principio
    ff.stdin.write(revelar(o.astype(np.float32),expo=1.,vin=.62,sem=i).tobytes())
    if i%40==0: print(i,round(time.time()-a),flush=True)
ff.stdin.close(); ff.wait(); print('LISTO',round(time.time()-a))
