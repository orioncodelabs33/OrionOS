"""Pasa los 33 mundos (motor/mundos.py full) a ASTC 6x6 y escribe la tabla de luces datos/mundos.bin"""
import sys; A=sys.argv[1:]; sys.argv=['x']; sys.path[:0]=['/orion/juego/motor']; import numpy as np,struct,multiprocessing as mp; from hornea import astc,SAL; import importlib.util as iu; sp=iu.spec_from_file_location('mund','/orion/juego/motor/mundos.py'); Mu=iu.module_from_spec(sp); sp.loader.exec_module(Mu)
def uno(n):
    o=np.load('/tmp/mu/m%02d.npy'%n).astype(np.float32); r=np.random.default_rng(n); e=np.clip(Mu.ton(o),0,1)*255+r.random(o.shape[:2])[...,None]; im=np.concatenate([e.astype(np.uint8),np.full(o.shape[:2]+(1,),255,np.uint8)],-1); b=astc(im,6,False); open(SAL+'w%02d.bin'%n,'wb').write(b); return n,len(b)
def luz(n):
    o=np.load('/tmp/mu/m%02d.npy'%n).astype(np.float32); H,W=o.shape[:2]; el=-10+70*(np.arange(H)+.5)/H; q=Mu.M[n]; m=lambda a,b:np.minimum(o[(el>=a)&(el<b)],6.).mean((0,1))
    return struct.pack('<18f',*q[:6],*m(18,60),*m(1.5,14),*m(-10,-1),*m(-1.5,2.5))
if __name__=='__main__':
    L=[int(v) for v in A] or list(range(1,34))
    with mp.Pool(2) as p: s=dict(p.map(uno,L,1))
    print(sum(s.values())//1024,'KB'); open(SAL+'mundos.bin','wb').write(b''.join(luz(n) for n in range(1,34)))
