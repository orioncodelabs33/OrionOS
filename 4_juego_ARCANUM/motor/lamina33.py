"""los 33 en paralelo (2 procesos): guarda cada retrato en /tmp/r33/NN.png"""
import sys,os; sys.path.insert(0,'/orion/juego/motor')
from ficha import *
from multiprocessing import Pool
W,H_=int(os.environ.get('RW',480)),int(os.environ.get('RH',640)); D=os.environ.get('DIR','/tmp/r33'); os.makedirs(D,exist_ok=True)
def tarea(ns):
    w=estudio(W,H_)
    for n in ns: im=retrato(w,n,t=float(os.environ.get('T',1.3))); cv2.imwrite(f'{D}/{n:02d}.png',cv2.cvtColor(im,cv2.COLOR_RGB2BGR))
if __name__=='__main__':
    ns=[int(x) for x in sys.argv[1:]] or list(range(1,34))
    with Pool(2) as p: p.map(tarea,[ns[::2],ns[1::2]],chunksize=1)
