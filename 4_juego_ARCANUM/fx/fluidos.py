"""Fuego, humo y tinta: simulacion de fluidos en 2D (adveccion, presion, vorticidad). Salen hojas de 8x8 cuadros en bucle."""
import numpy as np,cv2,sys
from numba import njit,prange
@njit(fastmath=True,cache=True)
def adv(q,u,v,dt,o):
    n,m=q.shape
    for j in range(n):
        for i in range(m):
            x=i-dt*u[j,i]; y=j-dt*v[j,i]; x=min(max(x,0.),m-1.001); y=min(max(y,0.),n-1.001); a=int(x); b=int(y); f=x-a; g=y-b; o[j,i]=(q[b,a]*(1-f)+q[b,a+1]*f)*(1-g)+(q[b+1,a]*(1-f)+q[b+1,a+1]*f)*g
@njit(fastmath=True,cache=True)
def presion(u,v,p,it):
    n,m=u.shape; d=np.zeros((n,m),np.float32)
    for j in range(1,n-1):
        for i in range(1,m-1): d[j,i]=-.5*(u[j,i+1]-u[j,i-1]+v[j+1,i]-v[j-1,i])
    for k in range(it):
        for c in range(2):
            for j in range(1,n-1):
                for i in range(1+(j+c)%2,m-1,2): p[j,i]+=1.75*((d[j,i]+p[j,i-1]+p[j,i+1]+p[j-1,i]+p[j+1,i])*.25-p[j,i])
    for j in range(1,n-1):
        for i in range(1,m-1): u[j,i]-=.5*(p[j,i+1]-p[j,i-1]); v[j,i]-=.5*(p[j+1,i]-p[j-1,i])
@njit(fastmath=True,cache=True)
def vort(u,v,e,dt):
    n,m=u.shape; w=np.zeros((n,m),np.float32)
    for j in range(1,n-1):
        for i in range(1,m-1): w[j,i]=.5*(v[j,i+1]-v[j,i-1]-u[j+1,i]+u[j-1,i])
    for j in range(2,n-2):
        for i in range(2,m-2):
            a=.5*(abs(w[j,i+1])-abs(w[j,i-1])); b=.5*(abs(w[j+1,i])-abs(w[j-1,i])); l=(a*a+b*b)**.5+1e-5; u[j,i]+=dt*e*(b/l)*w[j,i]; v[j,i]-=dt*e*(a/l)*w[j,i]
def simula(tipo,N=192,cuadros=64,sem=1):
    g=np.random.default_rng(sem); H=int(N*1.0); S=2 if tipo!='fuego' else 2; n,m=H*S//2*2,N*S//2*2; n,m=N,N; u=np.zeros((n,m),np.float32); v=u.copy(); T=u.copy(); D=u.copy(); p=u.copy(); a=u.copy(); b=u.copy(); Y,X=np.mgrid[0:n,0:m].astype(np.float32); X=(X/m-.5)*2; Y=Y/n; F=[]; pre=70; mezc=16
    for k in range(pre+cuadros+mezc):
        for sub in range(3):
            t=(k*3+sub)*.33
            if tipo=='fuego':
                f=np.exp(-(((X-.07*np.sin(t*.9)-.04*np.sin(t*2.3+1))/.27)**2+((Y-.13)/.075)**2)**1.3); r=cv2.resize(g.standard_normal((7,9)).astype(np.float32),(m,n),interpolation=cv2.INTER_CUBIC); T=np.maximum(T,f*(1+.55*r)); T*=.9585; T-=.0065; np.maximum(T,0,out=T); v+=.62*T*.55; u+=f*r*.65; e=.42
            elif tipo=='humo':
                f=np.exp(-((X-.09*np.sin(t*.6))/.20)**2)*np.exp(-((Y-.08)/.05)**2); r=cv2.resize(g.standard_normal((6,8)).astype(np.float32),(m,n),interpolation=cv2.INTER_CUBIC); D=np.minimum(D+f*.20*(1+.8*r),1.4); D*=.9915; T=np.maximum(T,f); T*=.985; v+=.26*T; u+=f*r*.55; e=.34
            vort(u,v,e,1.); presion(u,v,p,14); p*=.6; adv(u,u,v,1.,a); adv(v,u,v,1.,b); u,a=a,u; v,b=b,v; u*=.996; v*=.996; adv(T,u,v,1.,a); T,a=a,T; adv(D,u,v,1.,a); D,a=a,D; u[:,:2]=u[:,-2:]=0; v[:2]=np.maximum(v[:2],0)
        if k>=pre: F.append((T.copy(),D.copy()))
    for k in range(mezc): w=(k+1)/(mezc+1); F[k]=tuple(F[k][q]*w+F[cuadros+k][q]*(1-w) for q in(0,1))
    return F[:cuadros],X,Y
def hoja(tipo,N=192,out=None,sem=1):
    F,X,Y=simula(tipo,N,64,sem); A=np.zeros((N*8,N*8,4),np.uint8); bor=np.clip((1-np.abs(X))*4,0,1)*np.clip((1-Y)*3.2,0,1)**1.4*np.clip(Y*11,0,1)**1.5
    for k,(T,D) in enumerate(F):
        if tipo=='fuego':
            t=np.clip(T*1.25,0,1.6)*bor; c=np.stack([np.clip(t*1.9,0,1),np.clip(t*1.35-.22,0,1)**1.35,np.clip(t*1.1-.62,0,1)**1.5],2); al=np.clip(t*1.5-.08,0,1); im=np.dstack([c,al*.55])
        else:
            d=(np.clip(D,0,1.3)*bor).astype(np.float32); gx=cv2.Sobel(d,cv2.CV_32F,1,0,ksize=5)/40; gy=cv2.Sobel(d,cv2.CV_32F,0,1,ksize=5)/40; l=np.clip(.52-gx*.9+gy*1.1+.18*d,.12,1); al=1-np.exp(-d*2.5); im=np.dstack([l*al,l*al,l*al,al])
        im=np.flipud(np.clip(im,0,1)); y,x=divmod(k,8); im[...,:3]=np.where(im[...,:3]<=.0031308,im[...,:3]*12.92,1.055*im[...,:3]**(1/2.4)-.055); A[y*N:(y+1)*N,x*N:(x+1)*N]=(im*255+.5).astype(np.uint8)
    if out: cv2.imwrite(out,cv2.cvtColor(A,cv2.COLOR_RGBA2BGRA))
    return A
def bocanada(A,N=192):
    y,x=np.mgrid[0:N,0:N]; r=np.hypot((x-N/2+.5)/(N/2),(y-N/2+.5)/(N/2)); m=np.clip(1.02-r,0,1)**1.35*1.35; B=np.zeros_like(A)
    for k in range(64):
        j,i=divmod(k,8); c=A[j*N:(j+1)*N,i*N:(i+1)*N].astype(np.float32); z=cv2.resize(c[int(N*.30):int(N*.98),int(N*.20):int(N*.80)],(N,N),interpolation=cv2.INTER_LINEAR); z2=cv2.resize(c[int(N*.35):int(N*.95),int(N*.22):int(N*.78)][:,::-1],(N,N)); w=np.clip(z[...,3:]/255.,0,1); al=np.clip(1-(1-w)*(1-np.clip(z2[...,3:]/255.,0,1)*.7),0,1)*m[...,None]; col=np.clip(z[...,:3]*.7+z2[...,:3]*.3,0,255); B[j*N:(j+1)*N,i*N:(i+1)*N]=np.dstack([col*m[...,None]**.45,al*255]).clip(0,255)
    return B
if __name__=='__main__':
    import time; t=time.time(); a=hoja('fuego',192,'fuego.png',3); b=hoja('humo',192,'humo.png',5); c0=bocanada(b); cv2.imwrite('nube.png',cv2.cvtColor(c0,cv2.COLOR_RGBA2BGRA)); print('%.0f s'%(time.time()-t)); b=c0; q=np.zeros((384,384*4,3),np.uint8)
    for k in range(4): 
        for j,s in enumerate((a,b)): y,x=divmod(k*9,8); c=s[y*192:(y+1)*192,x*192:(x+1)*192]; q[j*192:(j+1)*192,k*192:(k+1)*192]=(c[...,:3]*1.0+(25*(1-c[...,3:]/255.))).clip(0,255)
    cv2.imwrite('/tmp/fx.jpg',q[:,:768,::-1])
