"""Hornea la luz de cada arena (trazado de rayos con Embree) y escribe datos/aNN.bin. Uso: python3 hornea.py [numeros]"""
import sys,struct,time,os; args=[int(a) for a in sys.argv[1:]]; sys.argv=['x']
import numpy as np,math,cv2,astc_encoder as ae; from arenas import *; import cielos; from embreex import rtcore_scene as rtcs; from embreex.mesh_construction import TriangleMesh
from scipy.spatial import Voronoi; from cielos import ton
SAL='/orion/juego/app/datos/'; NP=384; EXT=12.; MR=96; IDL=['losa','tabla','metal','lava','arena','barro','bosque','marmol','laton','tierra','papel']
def premul(im):
    """color ya curvado y multiplicado por la transparencia: el chip solo multiplica por el tinte"""
    t=im[...,:3].astype(np.float32)/255; a=im[...,3:].astype(np.float32)/255; return np.dstack([(t*(1.75-.75*t)*a*255+.5).astype(np.uint8),im[...,3]])
def astc(im,b,mips=False,q=ae.ASTCQualityPreset.THOROUGH if hasattr(ae,'ASTCQualityPreset') else 98):
    """imagen uint8 RGBA -> bloque ASTC b x b, con o sin copias chicas"""
    out=[]; k=im
    while True:
        h,w=k.shape[:2]; c=ae.ASTCContext(ae.ASTCConfig(ae.ASTCProfile.LDR,b,b,1,60)); e=c.compress(ae.ASTCImage(ae.ASTCType.U8,w,h,1,np.ascontiguousarray(k).tobytes()),ae.ASTCSwizzle.from_str('RGBA')); out.append((w,h,e))
        if not mips or min(w,h)<=4: break
        k=cv2.resize(k,(max(1,w//2),max(1,h//2)),interpolation=cv2.INTER_AREA)
    return struct.pack('<4i',im.shape[1],im.shape[0],b,len(out))+b''.join(struct.pack('<i',len(e))+e+b'\0'*(-len(e)%4) for w,h,e in out)
def parte(V,N,K,I,L):
    """divide triangulos grandes para que la luz por vertice alcance"""
    for _ in range(7):
        E=np.stack([np.linalg.norm(V[I[:,i]]-V[I[:,(i+1)%3]],axis=1) for i in range(3)],1); c=V[I].mean(1); r=np.hypot(c[:,0],c[:,2]); m=E.max(1)>np.where(r<17,L,np.where(r<24,L*2.5,1e9))
        if not m.any(): break
        a=E[m].argmax(1); T=I[m]; i0=T[np.arange(len(T)),a]; i1=T[np.arange(len(T)),(a+1)%3]; i2=T[np.arange(len(T)),(a+2)%3]; k=np.stack([np.minimum(i0,i1),np.maximum(i0,i1)],1); u,iv=np.unique(k,axis=0,return_inverse=True); iv=iv.ravel(); b=len(V); V=np.concatenate([V,(V[u[:,0]]+V[u[:,1]])/2]); n=N[u[:,0]]+N[u[:,1]]; N=np.concatenate([N,n/np.maximum(np.linalg.norm(n,axis=1,keepdims=True),1e-9)]); K=np.concatenate([K,(K[u[:,0]]+K[u[:,1]])/2]); mm=b+iv; I=np.concatenate([I[~m],np.stack([i0,mm,i2],1),np.stack([mm,i1,i2],1)])
    return V,N,K,I
def _lado(t,vo):
    """corrige los casos en que mirar el aire engaña: solidos cerrados, paredes y cupulas que encierran la arena, campo alrededor"""
    V=t.reshape(-1,3); fn=np.cross(t[:,1]-t[:,0],t[:,2]-t[:,0]); c=t.mean(1); _,w=np.unique(np.round(V*2000).astype(np.int64),axis=0,return_inverse=True); q=w.ravel().reshape(-1,3); ok=(q[:,0]!=q[:,1])&(q[:,1]!=q[:,2])&(q[:,0]!=q[:,2]); q=q[ok]
    if len(q)<4: return vo
    M=int(q.max())+1; e=np.concatenate([q[:,[0,1]],q[:,[1,2]],q[:,[2,0]]]).astype(np.int64); ce=np.isin(e[:,0]*M+e[:,1],e[:,1]*M+e[:,0]).mean(); c0=V.mean(0); vol=(((t[:,0]-c0)*np.cross(t[:,1]-c0,t[:,2]-c0)).sum()/6)/max((np.linalg.norm(fn,axis=1).sum()/2)**1.5,1e-9); lo,hi=V.min(0),V.max(0); env=lo[0]<-8 and hi[0]>8 and lo[2]<-8 and hi[2]>8; r=np.hypot(V[:,0],V[:,2])
    if ce>.98: return vol
    if env and hi[1]<=.5 and hi[1]-lo[1]<1.6 and r.max()>13: return fn[:,1].sum() # campo: mira para arriba
    if env and lo[1]>-1 and hi[1]>1.5: v=((A_([0,1.5,0])-c)*fn).sum()/max(np.abs((A_([0,1.5,0])-c)*fn).sum(),1e-9); return v if abs(v)>.5 else vo # pared o cupula: mira para adentro
    if lo[1]>8 and hi[1]-lo[1]<2 and r.max()<8: return -fn[:,1].sum() # claraboya
    return vol if ce>.6 and abs(vol)>.004 else vo
def orienta(s):
    """da vuelta las piezas cuya cara de atras esta mas al aire que la de adelante"""
    T=[];rg=np.random.default_rng(5)
    for m,*r in s.g: R,p=movil(s,r[2]) if r[2]>=2 else (np.eye(3),np.zeros(3)); T.append((m.V@R.T+p)[m.I])
    sc=rtcs.EmbreeScene(); TriangleMesh(sc,np.concatenate(T+[A_([[[-60,-.001,-60],[60,-.001,60],[60,-.001,-60]],[[-60,-.001,-60],[-60,-.001,60],[60,-.001,60]]])]).astype(f4)); dv=0
    for i,(q,t) in enumerate(zip(s.g,T)):
        m=q[0]; fn=np.cross(t[:,1]-t[:,0],t[:,2]-t[:,0]); ar=np.linalg.norm(fn,axis=1); ok=ar>1e-7; c=t[ok].mean(1); fn=fn[ok]/ar[ok][:,None]; ar=ar[ok]
        if not len(c): continue
        if m.doble: v=((A_([0,1.5,0])-c)*fn).sum(1); vo=(v*ar).sum()
        else:
            K=10; c2=np.repeat(c,K,0); f2=np.repeat(fn,K,0); d=rg.normal(size=c2.shape); d/=np.linalg.norm(d,axis=1,keepdims=True); d=d+f2*1.02; d/=np.linalg.norm(d,axis=1,keepdims=True); far=lambda sg:np.minimum(np.where((h:=sc.run((c2+f2*sg*.012).astype(f4),(d-2*(d*f2).sum(1,keepdims=True)*f2*(sg<0)).astype(f4),query='INTERSECT',output=1))['primID']>=0,h['tfar'],6.),6.).reshape(-1,K).mean(1); vo=((far(1)-far(-1))*ar).sum()
        if not m.doble: vo=_lado(t,vo)
        nn=(np.cross(m.V[m.I[:,1]]-m.V[m.I[:,0]],m.V[m.I[:,2]]-m.V[m.I[:,0]])*m.N[m.I].sum(1)).sum(); 
        if vo<0: I=m.I[:,[0,2,1]]; N=m.N if nn<0 else -m.N; dv+=1
        else: I=m.I; N=m.N if nn>=0 else -m.N
        k=Malla(m.V,I.copy(),N.copy(),None,None,m.K,m.mat,doble=m.doble); s.g[i]=(k,)+q[1:]
    return dv
def movil(s,g,t=0.):
    for q in getattr(s,'mov',[]):
        if q[0]==g: _,tp,p,pr=q; return (np.eye(3) if tp==0 else Y(pr[2]) if tp==1 else np.eye(3)),A_(p,float)
    return np.eye(3),np.zeros(3)
def grietas(s,cara='B'):
    """red de grietas como tiras finas, con ancho irregular"""
    n,w_,col=s.grieta; g=np.random.default_rng(s.n+5); P=[pol(math.sqrt(g.random())*s.rp,g.uniform(0,TAU))[[0,2]] for _ in range(n*7)]; vo=Voronoi(np.array(P)); V=[];I=[];sg=[]
    for a,b in vo.ridge_vertices:
        if a<0 or b<0: continue
        A,B=vo.vertices[a],vo.vertices[b]; L=np.linalg.norm(B-A)
        if L<.05 or min(np.hypot(*A),np.hypot(*B))>s.rp-.6 or np.hypot(*A)>s.rp+2 or np.hypot(*B)>s.rp+2: continue
        k=max(3,int(L/.16)); t=np.linspace(0,1,k+1); d=(B-A)/L; nn=A_([-d[1],d[0]]); e=np.cumsum(g.normal(0,.030,k+1)); e-=t*e[-1]; C=A+(B-A)*t[:,None]+nn*(e+.0)[:,None]; an=w_*g.uniform(.35,1.5,k+1)*(.55+.45*np.sin(np.pi*t)); an[0]=an[-1]=w_*.8; ok=np.hypot(C[:,0],C[:,1])<s.rp-.15
        for i in range(k):
            if ok[i] and ok[i+1]: b0=len(V); V+=[C[i]-nn*an[i],C[i]+nn*an[i],C[i+1]-nn*an[i+1],C[i+1]+nn*an[i+1]]; I+=[[b0,b0+1,b0+2],[b0+1,b0+3,b0+2]]; sg.append((C[i],C[i+1],an[i]))
    V=np.array(V); return np.stack([V[:,0],V[:,0]*0+.007,V[:,1]],1),np.array(I),sg
def hornea(n):
    t0=time.time(); s=ajusta(ARENAS[n]()); dv=orienta(s); W=dict(V=[],N=[],K=[],I=[],det=[],met=[],eA=[],eB=[],g=[],loc=[],dob=[]); b=0
    for m,det,met,g,em,emB in s.g:
        V,N,K,I=parte(m.V.astype(float),m.N.astype(float),m.K[:,:3].astype(float),m.I.astype(int),1.5 if em is None else 99); W['V'].append(V); W['N'].append(N); W['K'].append(K); W['I'].append(I+b); q=len(V); b+=q
        W['det'].append(np.full(q,det)); W['met'].append(np.full(q,met)); W['eA'].append(np.broadcast_to(A_(em if em is not None else (0,0,0),float),(q,3))); W['eB'].append(np.broadcast_to(A_(emB if emB is not None else (0,0,0),float),(q,3))); W['g'].append(np.full(len(I),g)); W['dob'].append(np.full(q,m.doble)); W['loc'].append(np.full(q,g))
    V=np.concatenate(W['V']); N=np.concatenate(W['N']); K=np.concatenate(W['K']); I=np.concatenate(W['I']); G=np.concatenate(W['g']); det,met,eA,eB,gv,dob=[np.concatenate(W[k]) for k in('det','met','eA','eB','loc','dob')]; esem=(eA.sum(1)+eB.sum(1))>0; nv=len(V)
    Vw=V.copy(); Nw=N.copy()
    for g in np.unique(gv):
        if g>=2: R,p=movil(s,g); m=gv==g; Vw[m]=V[m]@R.T+p; Nw[m]=N[m]@R.T
    TR=Vw[I].astype(f4); pis=A_([[[-60,0,-60],[60,0,60],[60,0,-60]],[[-60,0,-60],[-60,0,60],[60,0,60]]],f4) # piso grande solo para rebote
    rg=np.random.default_rng(7); caras=[s.A,s.B]
    # piso: textura de arriba
    c=(np.arange(NP)+.5)/NP*2*EXT-EXT; X,Z=np.meshgrid(c,c); rr=np.hypot(X,Z); dentro=rr<s.rp+.25; pp=np.stack([X[dentro],np.full(dentro.sum(),.03),Z[dentro]],1); PN=np.zeros_like(pp); PN[:,1]=1; nf=len(pp); idx=np.full((NP,NP),-1); idx[dentro]=np.arange(nf)
    P=np.concatenate([Vw+Nw*.015,pp]); Q=np.concatenate([Nw,PN]); PK=np.concatenate([K,np.broadcast_to(s.Kp*.8,(nf,3))]); nt=len(P)
    # al romperse aparecen piezas: la cara A no las ve
    sinR=G!=1; hayR=(~sinR).any(); esc={}
    def escena(cara):
        k='A' if cara==0 or not hayR else 'B'
        if k not in esc: T=TR[sinR] if k=='A' else TR; sc=rtcs.EmbreeScene(); TriangleMesh(sc,np.concatenate([T,pis if s.n not in(1,6) else pis*A_([s.rp/60*.7,1,s.rp/60*.7],f4)])); esc[k]=(sc,np.where(sinR)[0] if k=='A' else np.arange(len(TR)))
        return esc[k]
    def vis(o,d,L,ca): sc,_=escena(ca); return (sc.run(o.astype(f4),d.astype(f4),dists=np.full(len(o),L,f4) if np.isscalar(L) else L.astype(f4),query='OCCLUDED')!=0)
    def cie(d,ca): h=d[:,1:2]; q=caras[ca]['cie']; return np.where(h>0,q[1]*(1-np.sqrt(np.maximum(h,0)))+q[0]*np.sqrt(np.maximum(h,0)),q[2])
    segs=None
    if s.grieta: gV,gI,segs=grietas(s); gcol=A_(s.grieta[2],float); gm=np.zeros((NP,NP),np.float32); [cv2.line(gm,(int((a[0]+EXT)/(2*EXT)*NP*16),int((a[1]+EXT)/(2*EXT)*NP*16)),(int((b_[0]+EXT)/(2*EXT)*NP*16),int((b_[1]+EXT)/(2*EXT)*NP*16)),float(min(1,w_*2/(2*EXT/NP))),1,cv2.LINE_AA,4) for a,b_,w_ in segs]
    res=[]
    for ca in(0,1):
        F=caras[ca]; D=F['sol']; f=np.maximum(Q@D,0); f[:nv]=np.where(dob,np.abs(Q[:nv]@D),f[:nv]); v=np.zeros(nt); nr=10
        for i in range(nr): d=D+rg.normal(0,.018 if s.n not in(4,8,10) else .03,(nt,3)); v+=vis(P,d/np.linalg.norm(d,axis=1,keepdims=True),200.,ca)
        v/=nr; Ld=np.zeros((nt,3))
        for p,r,col,kb,tit in s.L:
            for i in range(3):
                q=p+rg.normal(0,.10,(nt,3))-P; d2=(q*q).sum(1); m=d2<r*r*1.9; d_=np.sqrt(d2[m]); u=q[m]/d_[:,None]; nl=np.maximum((Q[m]*u).sum(1),0); at=np.maximum(1-d2[m]/(r*r*1.9),0)**2/(1+7*d2[m]/(r*r)); ok=vis(P[m],u,d_-.18,ca); Ld[m]+=col[None]*(at*nl*ok/3*1.15*(kb if ca else 1)*F['kl'])[:,None]
        res.append([v,f,Ld])
    # rayos del hemisferio
    ind=[np.zeros((nt,3)),np.zeros((nt,3))]; 
    def base(n): a=np.where(np.abs(n[:,1:2])<.95,A_([0,1.,0]),A_([1.,0,0])); t=np.cross(a,n); t/=np.linalg.norm(t,axis=1,keepdims=True); return t,np.cross(n,t)
    tx,bx=base(Q); lados=[0] if not hayR else [0,1]; guard={0:[],1:[]}
    fi=(np.arange(MR)*.7548776662)%1; se=(np.arange(MR)+.5)/MR; o1,o2=rg.random(nt),rg.random(nt)
    PO=P.astype(f4)
    for ca in lados:
        sc,mapa=escena(ca); nm=len(mapa)
        for j in range(MR):
            r2=(se[j]+o1)%1; ph=2*np.pi*((fi[j]+o2)%1); r=np.sqrt(r2); d=(tx*(r*np.cos(ph))[:,None]+bx*(r*np.sin(ph))[:,None]+Q*np.sqrt(1-r2)[:,None]).astype(f4); h=sc.run(PO,d,query='INTERSECT',output=1); pr=h['primID']; guard[ca].append((d,pr.astype(np.int32),h['u'].astype(np.float16),h['v'].astype(np.float16),h['tfar'].astype(f4)))
    emi=[eA,eB]
    for ca in(0,1):
        sc,mapa=escena(ca); nm=len(mapa); v,f,Ld=res[ca]; F=caras[ca]; gu=guard[ca if ca in lados else 0]; dirc=F['lc'][None]*(v*f)[:,None]+Ld
        for pas in(0,1):
            tot=dirc+ind[ca]; ac=np.zeros((nt,3)); tp=tot[nv:]
            for d,pr,u,vv,tf in gu:
                L=cie(d,ca); mh=(pr>=0)&(pr<nm); ii=I[mapa[pr[mh]]]; uu,ww=u[mh].astype(f4)[:,None],vv[mh].astype(f4)[:,None]; r_=(tot[ii[:,0]]*(1-uu-ww)+tot[ii[:,1]]*uu+tot[ii[:,2]]*ww)*K[ii[:,0]]; e_=emi[ca][ii[:,0]]; L[mh]=np.where(esem[ii[:,0]][:,None],np.minimum(e_,3.2),r_)
                mp=pr>=nm; h=PO[mp]+d[mp]*tf[mp][:,None]; ix=((h[:,0]+EXT)/(2*EXT)*NP).astype(int); iz=((h[:,2]+EXT)/(2*EXT)*NP).astype(int); ok=(ix>=0)&(ix<NP)&(iz>=0)&(iz<NP); q=np.full(len(h),-1); q[ok]=idx[iz[ok],ix[ok]]; lp=np.broadcast_to(F['cie'][2],(len(h),3)).copy(); lp[q>=0]=tp[q[q>=0]]*s.Kp*.85
                if ca and s.grieta: lp[ok]+=gm[iz[ok],ix[ok]][:,None]*gcol*.75
                L[mp]=lp; ac+=np.minimum(L,3.5)
            ind[ca]=ac/MR
    out=[]; ESC=4.
    for ca in(0,1): v,f,Ld=res[ca]; E=ind[ca]+Ld; out.append((E,v))
    # luz ambiente del centro en 6 direcciones, para los magos, y esferas de reflejo
    ne=(64,128); el=(np.arange(ne[0])+.5)/ne[0]*np.pi; az=(np.arange(ne[1])+.5)/ne[1]*2*np.pi; EL,AZ=np.meshgrid(el,az,indexing='ij'); Dv=np.stack([np.sin(EL)*np.cos(AZ),np.cos(EL),np.sin(EL)*np.sin(AZ)],-1).reshape(-1,3); wa=np.sin(EL).ravel(); amb6=[]; mats=[]
    for ca in(0,1):
        sc,mapa=escena(ca); nm=len(mapa); o=np.tile(A_([[0,1.25,0]],f4),(len(Dv),1)); h=sc.run(o,Dv.astype(f4),query='INTERSECT',output=1); pr=h['primID']; L=cie(Dv,ca); F=caras[ca]; v,f,Ld=res[ca]; tot=F['lc'][None]*(v*f)[:,None]+Ld+ind[ca]; mh=(pr>=0)&(pr<nm); ii=I[mapa[pr[mh]]][:,0]; L[mh]=np.where(esem[ii][:,None],emi[ca][ii],tot[ii]*K[ii]); mp=pr>=nm; h3=o[mp]+Dv[mp]*h['tfar'][mp][:,None]; ix=((h3[:,0]+EXT)/(2*EXT)*NP).astype(int).clip(0,NP-1); iz=((h3[:,2]+EXT)/(2*EXT)*NP).astype(int).clip(0,NP-1); q=idx[iz,ix]; L[mp]=np.where(q[:,None]>=0,tot[nv:][q.clip(0)]*s.Kp*.8,F['cie'][2])
        for p,r,col,kb,tit in s.L: dd=p-A_([0,1.25,0]); dl=np.linalg.norm(dd); L+=col*(np.exp((Dv@(dd/dl)-1)*180)*.8*(kb if ca else 1)*F['kl'])[:,None]
        amb6.append(np.array([(L*(np.maximum(Dv@A_(a,float),0)*wa)[:,None]).sum(0)/(np.maximum(Dv@A_(a,float),0)*wa).sum() for a in((1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1))])*F['amb'])
        nn=128; a=(np.arange(nn)+.5)/nn*2-1; Xm,Ym=np.meshgrid(a,a); r2=np.clip(Xm*Xm+Ym*Ym,0,.97); NN=np.stack([Xm,Ym,np.sqrt(1-r2)],-1).reshape(-1,3); vw=A_([0,.10,1.]); vw/=np.linalg.norm(vw); rf=2*(NN@vw)[:,None]*NN-vw; nvw=np.clip(NN@vw,.03,1)[:,None]; 
        # ejes de camara: mira a -z; se usa la pared de enfrente y sus costados
        def esfera_(ru,met):
            al=max(ru*ru,.02); k=2/(al*al)-1 if al>.05 else 800; k=min(k,800)*.5; o=np.zeros((nn*nn,3)); 
            for i in range(0,nn*nn,2048): c_=rf[i:i+2048]@Dv.T; w_=np.exp((np.minimum(c_,1)-1)*k)*wa; o[i:i+2048]=(w_@np.minimum(L,14.))/w_.sum(1,keepdims=True)
            c0=ru*A_([-1,-.0275,-.572,.022])+A_([1,.0425,1.04,-.04]); a4=np.minimum(c0[0]**2,2**(-9.28*nvw))*c0[0]+c0[1]; EA=-1.04*a4+c0[2]; EB=1.04*a4+c0[3]; F0=.75 if met else .045; x=o*(F0*EA+EB)*1.3; fr=(1-nvw)**5
            for L3,C3,kk in((F['sol'],F['lc'],.8),(nor(F['r1'][0]),A_(F['r1'][1]),.9),(nor(F['r2'][0]),A_(F['r2'][1]),.9)):
                Lr=A_([L3[0],L3[1],L3[2]]); Hh=Lr+vw; Hh/=np.linalg.norm(Hh); nh=np.clip(NN@Hh,0,1)[:,None]; nl=np.clip(NN@Lr,0,1)[:,None]; de=nh*nh*(al*al-1)+1; x=x+C3*kk*nl*np.minimum(al*al/(np.pi*de*de),50)*.25/(nvw*.6+.4)*(F0+(1-F0)*.1)+C3*kk*nl*fr*.35
            return x.reshape(nn,nn,3)
        at=np.concatenate([np.concatenate([esfera_(.14,0),esfera_(.42,0)],1),np.concatenate([esfera_(.80,0),esfera_(.30,1)],1)],0); mc=np.clip(np.sqrt(np.clip(at,0,4)/4)*255,0,255).astype(np.uint8); mats.append(np.dstack([mc,np.full(mc.shape[:2],255,np.uint8)]))
    # escribe
    cod=lambda L,e=4.:(np.sqrt(np.clip(L/e,0,1))*255+.5).astype(np.uint8)
    lm=[]; lmf=[]
    for ca in(0,1):
        E,v=out[ca]; im=np.zeros((NP,NP,4),np.float32); im[dentro]=np.concatenate([E[nv:],v[nv:,None]],1); w=dentro.astype(np.float32)
        if ca and s.grieta: g1=cv2.GaussianBlur(gm,(0,0),1.6)[...,None]*gcol*.55+cv2.GaussianBlur(gm,(0,0),6)[...,None]*gcol*.85; im[...,:3]+=g1*w[...,None]
        b_=cv2.GaussianBlur(im*w[...,None],(0,0),1.1)/np.maximum(cv2.GaussianBlur(w,(0,0),1.1),1e-4)[...,None]; bb=cv2.GaussianBlur(im*w[...,None],(0,0),9)/np.maximum(cv2.GaussianBlur(w,(0,0),9),1e-4)[...,None]; im=np.where(w[...,None]>0,b_,bb); lmf.append(im.copy()); lm.append(np.dstack([cod(im[...,:3]),np.clip(im[...,3]*255,0,255).astype(np.uint8)]))
    # tinte y charcos
    ch=getattr(s,'charco',1.); r=np.random.default_rng(n+3)
    def ru(o,sm,M=256): q=np.random.default_rng(sm); fx=np.fft.fftfreq(M)*M; k=np.hypot(fx[None],fx[:,None]); a=np.where((k>=o[0])&(k<o[1]),1/np.maximum(k,1)**1.6,0); z=np.real(np.fft.ifft2(np.fft.fft2(q.normal(size=(M,M)))*a)); return (z-z.mean())/z.std()
    c=(np.arange(256)+.5)/256*2*EXT-EXT; X2,Z2=np.meshgrid(c,c); R2=np.hypot(X2,Z2); ti=np.ones((256,256,3))*(1+.13*ru((1,30),n*5+1))[...,None]; pu=np.clip(.5+.24*ru((2,24),n*5+2)+(ch-1)*.42,0,1) if ch>0 else np.zeros((256,256)); pu*=np.clip((s.rp-R2)/1.5,0,1)
    if s.dec is not None: ti=s.dec(X2,Z2,R2,ti)
    ti=np.clip(ti*.62,0,1); tin=np.dstack([(np.sqrt(ti)*255).astype(np.uint8),(pu*255).astype(np.uint8)])
    # vertices
    tri=I; fn=np.cross(V[tri[:,1]]-V[tri[:,0]],V[tri[:,2]]-V[tri[:,0]]); ax=np.abs(fn).argmax(1); 
    key=np.stack([tri.ravel(),np.repeat(ax,3)],1); u,iv=np.unique(key,axis=0,return_inverse=True); iv=iv.reshape(-1,3); vi=u[:,0]; ea=u[:,1]; pv=V[vi]; uv=np.where((ea==1)[:,None],pv[:,[0,2]],np.where((ea==0)[:,None],pv[:,[2,1]],pv[:,[0,1]]))*s.tile; nV=len(vi)
    dt=np.dtype([('p','<f4',3),('uv','<i2',2),('n','i1',4),('c','u1',4),('a','u1',4),('b','u1',4)]); O=np.zeros(nV,dt); O['p']=pv; uv-=np.round(uv.mean(0)); O['uv']=np.clip(uv*256,-32767,32767).round(); O['n'][:,:3]=(N[vi]*127).round(); O['n'][:,3]=np.where(esem[vi],np.where(det[vi]>.5,-90,-127),np.clip(det[vi]*127,0,127)); O['c'][:,:3]=np.where(esem[vi][:,None],255,cod(K[vi],1.)); O['c'][:,3]=np.clip(met[vi]*255,0,255)
    for ca,k in((0,'a'),(1,'b')): E,v=out[ca]; O[k][:,:3]=np.where(esem[vi][:,None],cod(emi[ca][vi],16.),cod(E[vi])); O[k][:,3]=np.where(esem[vi],0,v[vi]*255)
    # grupos: 0 repartido en 8 sectores
    ce=Vw[tri].mean(1); sec=((np.arctan2(ce[:,2],ce[:,0])/(2*np.pi)+1)%1*8).astype(int); gr=np.where(G==0,np.where(np.hypot(ce[:,0],ce[:,2])<9.3,8,sec),10+G); od=np.argsort(gr,kind='stable'); iv=iv[od]; gr=gr[od]; rang=[(int(g),int(np.where(gr==g)[0][0]*3),int((gr==g).sum()*3)) for g in np.unique(gr)]
    if s.grieta: b=len(O); X_=np.zeros(len(gV),dt); X_['p']=gV; X_['n'][:,1]=127; X_['n'][:,3]=-127; X_['c'][:,:3]=255; X_['b'][:,:3]=cod(gcol,16.); O=np.concatenate([O,X_]); rang.append((90,iv.size,gI.size)); iv=np.concatenate([iv,gI+b])
    assert len(O)<65536,len(O)
    B=[b'ARE2',struct.pack('<4i',n,s.clima,IDL.index(s.losa),IDL.index(s.pared)),struct.pack('<8f',s.rp,s.tile,ch,*s.Kp,getattr(s,'foco',0),getattr(s,'agua',0))]
    for ca in(0,1):
        F=caras[ca]; B.append(np.concatenate([F['sol'],F['lc'],A_(F['nieb'][0],float),[F['nieb'][1],F['nieb'][2]],nor(F['r1'][0]),F['r1'][1],nor(F['r2'][0]),F['r2'][1],F['char'],[F['pul'],F['esc'],F['kl'],F['amb']],amb6[ca].ravel()]).astype('<f4').tobytes())
    B.append(struct.pack('<i',len(s.L))); [B.append(np.concatenate([p,[r],col,[kb,tit]]).astype('<f4').tobytes()) for p,r,col,kb,tit in s.L]
    B.append(struct.pack('<i',len(s.fx))); [B.append(np.concatenate([p,[f]]).astype('<f4').tobytes()) for p,f in s.fx]
    mv=getattr(s,'mov',[]); B.append(struct.pack('<i',len(mv))); [B.append(struct.pack('<2i6f',g+10,tp,*p,*(list(pr)+[0,0,0])[:3])) for g,tp,p,pr in mv]
    iv=iv.astype('<u2').ravel(); B.append(struct.pack('<3i',len(O),iv.size,len(rang))); B.append(O.tobytes()); B.append(iv.tobytes()+b'\0\0'*(iv.size%2)); [B.append(struct.pack('<3i',*r_)) for r_ in rang]
    ll=[]
    for ca in(0,1): g=cv2.resize(lm[ca][...,:3].astype(np.float32),(32,32),interpolation=cv2.INTER_AREA); l=((g/255)**2*4)@A_([.3,.5,.2])+(cv2.resize(lm[ca][...,3].astype(np.float32),(32,32),interpolation=cv2.INTER_AREA)/255)*(caras[ca]['lc']@A_([.3,.5,.2]))*max(caras[ca]['sol'][1],0); c0=l[12:20,12:20].mean(); ll.append((np.clip(l/max(c0,1e-4)/3,0,1)*255).astype(np.uint8))
    # piso ya resuelto: raiz(tinte * luz total), con el charco en el alfa. Asi el chip lee una sola textura por punto
    TLN=512; tls=[]; NN_=[]; tg=cv2.resize(ti.astype(np.float32),(TLN,TLN),interpolation=cv2.INTER_CUBIC).clip(0,1); pg=cv2.resize(pu.astype(np.float32),(TLN,TLN),interpolation=cv2.INTER_CUBIC).clip(0,1)
    for ca in(0,1):
        F=caras[ca]; q=lmf[ca]; li=q[...,:3]*F['esc']+F['lc'][None,None]*(q[...,3:]*max(F['sol'][1],0)); x=tg*cv2.resize(li.astype(np.float32),(TLN,TLN),interpolation=cv2.INTER_CUBIC).clip(0,None); Rn=np.hypot(*np.meshgrid((np.arange(TLN)+.5)/TLN*2*EXT-EXT,(np.arange(TLN)+.5)/TLN*2*EXT-EXT)); gm_=np.minimum(np.sqrt(x*A_(s.Kp)*1.6),2.2); y_=gm_*(1.4686+gm_*(.1444*gm_-.7778)); nn_=min(max(float(np.percentile(y_[Rn<s.rp],99.8)),.05),1.); NN_.append(nn_); tls.append(np.dstack([(np.clip(y_/nn_,0,1)*255+.5).astype(np.uint8),(pg*255).astype(np.uint8)]))
    B.append(ll[0].tobytes()+ll[1].tobytes()); B.append(struct.pack('<2f',*NN_)); B.append(astc(lm[0],5)); B.append(astc(lm[1],5)); B.append(astc(tls[0],5)); B.append(astc(tls[1],5))
    for k in'AB': sk=(np.clip(ton(cielos.cielo(n,k,s)*1.1),0,1)*255).astype(np.uint8); B.append(astc(np.dstack([sk,np.full(sk.shape[:2],255,np.uint8)]),6))
    [B.append(astc(m,4)) for m in mats]; B.append(cielos.lineas(n,s)); open(SAL+'a%02d.bin'%n,'wb').write(b''.join(B)); print(n,s.nom,'dadas vuelta',dv,'de',len(s.g),'tri',len(iv)//3,'vert',len(O),'%.2f MB'%(sum(map(len,B))/1e6),'%.0f s'%(time.time()-t0),'amb',amb6[0][2].round(2),flush=True)
if __name__=='__main__': [hornea(n) for n in (args or range(12))]
