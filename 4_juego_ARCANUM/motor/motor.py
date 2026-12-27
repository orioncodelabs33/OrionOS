import ctypes as C,numpy as np,math,os,cv2
D=os.path.dirname(os.path.abspath(__file__)); _l=C.CDLL(D+'/nucleo.so')
f4=np.float32; i4=np.int32
class Escena(C.Structure):
    _fields_=[('cam',C.c_float*3),('der',C.c_float*3),('arr',C.c_float*3),('ade',C.c_float*3),('tx',C.c_float),('ty',C.c_float),('SW',C.c_int),('SH',C.c_int),('ltipo',C.c_int),('lp',C.c_float*3),('ld',C.c_float*3),('lc',C.c_float*3),('ltam',C.c_float),('lsesgo',C.c_float),('lc0',C.c_float),('lc1',C.c_float),('LM',C.c_float*16),('LN',C.c_int),
     ('r1d',C.c_float*3),('r1c',C.c_float*3),('r2d',C.c_float*3),('r2c',C.c_float*3),('cie',C.c_float*3),('hor',C.c_float*3),('sue',C.c_float*3),('nb',C.c_int),('bx',C.c_float*64),('np',C.c_int),('pl',C.c_float*160),('nc',C.c_float*3),('nd',C.c_float),('nh',C.c_float),('ny0',C.c_float),('t',C.c_float),('nmat',C.c_int),('ambs',C.c_float),('rw',C.c_int),('rh',C.c_int),('refl',C.c_float),('fl',C.c_int)]
def _a(x):
    if isinstance(x,np.ndarray): return x.ctypes.data_as(C.c_void_p)
    if isinstance(x,C.Structure): return C.byref(x)
    if isinstance(x,(float,np.floating)): return C.c_float(x)
    if x is None: return C.c_void_p(0)
    return C.c_int(int(x))
def L(fn,*a): return getattr(_l,fn)(*[_a(x) for x in a])
def nor(a): a=np.asarray(a,float); return a/(np.linalg.norm(a)+1e-12)
def hexa(h,g=1.0): h=h.lstrip('#'); c=np.array([int(h[i:i+2],16)/255 for i in(0,2,4)]); return np.where(c<=.04045,c/12.92,((c+.055)/1.055)**2.4)*g
mix=lambda a,b,t:a+(b-a)*t
def cl(x,a=0.,b=1.): return max(a,min(b,x))
def ss(a,b,x): x=cl((x-a)/(b-a)); return x*x*(3-2*x)
def sua(a,b,x,p=3.): x=cl((x-a)/(b-a)); return x**p*2**(p-1) if x<.5 else 1-(1-x)**p*2**(p-1)
def sal(a,b,x,p=3.): return 1-(1-cl((x-a)/(b-a)))**p
def ent(a,b,x,p=3.): return cl((x-a)/(b-a))**p
class Malla:
    """V posicion, N normal, O coordenada propia (para la textura), UV, K color rgb + energia, I triangulos, mat material, tex recorte"""
    __slots__=('V','N','O','UV','K','I','mat','tex','doble','orla','tg')
    def __init__(s,V,I,N=None,O=None,UV=None,K=(1,1,1,0),mat='base',tex=-1,doble=False):
        s.V=np.ascontiguousarray(V,f4); s.I=np.ascontiguousarray(I,i4); n=len(s.V)
        if N is None: N=np.empty((n,3),f4); L('normales',s.V,n,s.I,len(s.I),N)
        s.N=np.ascontiguousarray(N,f4); s.O=np.ascontiguousarray(s.V if O is None else O,f4); s.UV=np.zeros((n,2),f4) if UV is None else np.ascontiguousarray(UV,f4)
        K=np.asarray(K,f4); K=np.broadcast_to(K,(n,K.shape[-1])); s.K=np.ascontiguousarray(np.concatenate([K,np.zeros((n,1),f4)],1) if K.shape[1]==3 else K,f4); s.mat=mat; s.tex=tex; s.doble=doble
    def mover(s,M=None,p=None,e=None,R=None):
        """copia transformada: M 4x4, o R 3x3 / e escala / p posicion"""
        if M is not None: R=np.asarray(M)[:3,:3]; p=np.asarray(M)[:3,3]
        V=s.V; N=s.N
        if e is not None: V=V*np.asarray(e,f4); N=N/np.asarray(e,f4) if np.ndim(e) else N
        if R is not None: R=np.asarray(R,f4); V=V@R.T; N=N@np.linalg.inv(R).astype(f4) if abs(abs(np.linalg.det(R))-1)>1e-3 else N@R.T
        if p is not None: V=V+np.asarray(p,f4)
        N=N/np.maximum(np.linalg.norm(N,axis=1,keepdims=True),1e-9); m=object.__new__(Malla); m.V=np.ascontiguousarray(V,f4); m.N=np.ascontiguousarray(N,f4); m.O=s.O; m.UV=s.UV; m.K=s.K; m.I=s.I; m.mat=s.mat; m.tex=s.tex; m.doble=s.doble
        if hasattr(s,'tg'): m.tg=s.tg
        return m
    def color(s,K,mat=None):
        m=object.__new__(Malla); 
        for k in Malla.__slots__:
            if hasattr(s,k): setattr(m,k,getattr(s,k))
        K=np.asarray(K,f4); m.K=np.ascontiguousarray(np.broadcast_to(np.concatenate([K,[0]]) if len(K)==3 else K,(len(s.V),4)),f4)
        if mat: m.mat=mat
        return m
def rot(eje,a):
    c,s=math.cos(a),math.sin(a)
    if eje=='x': return np.array([[1,0,0],[0,c,-s],[0,s,c]])
    if eje=='y': return np.array([[c,0,s],[0,1,0],[-s,0,c]])
    if eje=='z': return np.array([[c,-s,0],[s,c,0],[0,0,1]])
    k=nor(eje); K=np.array([[0,-k[2],k[1]],[k[2],0,-k[0]],[-k[1],k[0],0]]); return np.eye(3)+s*K+(1-c)*(K@K)
def hacia(d,arriba=(0,1,0)):
    """matriz cuyo eje Y apunta a d"""
    y=nor(d); a=np.asarray(arriba,float); 
    if abs(y@nor(a))>.97: a=np.array([0,0,1.]) if abs(y[2])<.9 else np.array([1.,0,0])
    x=nor(np.cross(a,y)); z=np.cross(x,y); return np.stack([x,y,z],1)
class Mats:
    """biblioteca de materiales; cada uno son 32 numeros"""
    T=dict(pbr=0,cuerpo=1,pergamino=2,madera=3,piedra=4,luz=5,cristal=6,lava=7,corteza=8,metal=9,tela=10,estrellas=11,borrado=12,piso=13,textura=14,cera=15,sombra=16,pelo=17)
    P=dict(rug=1,met=2,emi=3,capa=4,pel=5,frec=6,bache=7,vrug=8,vcol=9,wrap=10,plano=11,ta=15,tb=16,a=17,b=18,c=19,su=20,sv=21,d=22,espec=23,doble=24)
    def __init__(s): s.n={}; s.A=np.zeros((256,32),f4); s.pon('base','pbr',rug=.6)
    def pon(s,n,tipo,esp=None,**k):
        i=s.n.setdefault(n,len(s.n)); a=s.A[i]; a[:]=0; a[0]=s.T[tipo]; a[1]=.5; a[6]=4; a[15]=-1
        for q,v in k.items(): a[s.P[q]]=v
        if esp is not None: a[12:15]=hexa(esp) if isinstance(esp,str) else esp
        return n
class Texturas:
    def __init__(s): s.tam=0; s.p=[]; s.m=[]; s.TX=None; s.sucio=True
    def pon(s,im,i=None):
        """im RGBA uint8; devuelve indice. Con i reemplaza (mismo tamaño)"""
        im=np.ascontiguousarray(im,np.uint8); h,w=im.shape[:2]; nv=[im]; 
        while min(nv[-1].shape[:2])>4 and len(nv)<11: a=nv[-1]; nv.append(cv2.resize(a,(max(1,a.shape[1]>>1),max(1,a.shape[0]>>1)),interpolation=cv2.INTER_AREA))
        pl=np.concatenate([x.reshape(-1,4) for x in nv]).view(np.uint32).ravel()
        if i is None: s.m.append((s.tam,w,h,len(nv))); s.p.append(pl); s.tam+=len(pl); s.sucio=True; return len(s.m)-1
        o=s.m[i][0]; s.p[i]=pl
        if not s.sucio: s.TX[o:o+len(pl)]=pl
        return i
    def listo(s):
        if s.sucio: s.TX=np.concatenate(s.p) if s.p else np.zeros(4,np.uint32); s.sucio=False; s.TM=np.array(s.m if s.m else [(0,1,1,1)],i4).ravel()
        return s.TX,s.TM
class Cam:
    def __init__(s,pos,mira,fov=35,rol=0,arriba=(0,1,0)): s.p=np.asarray(pos,float); f=nor(np.asarray(mira,float)-s.p); r=nor(np.cross(f,arriba)); u=np.cross(r,f); c,q=math.cos(rol),math.sin(rol); s.r,s.u,s.f=r*c+u*q,u*c-r*q,f; s.ty=math.tan(math.radians(fov)/2)
    def M(s,asp):
        A=np.eye(4); A[0,:3]=s.r/(s.ty*asp); A[0,3]=-s.r@s.p/(s.ty*asp); A[1,:3]=s.u/s.ty; A[1,3]=-s.u@s.p/s.ty; A[2,:3]=s.f; A[2,3]=-s.f@s.p; A[3,:3]=s.f; A[3,3]=-s.f@s.p; return A.astype(f4)
    def proy(s,P,W,H): P=np.asarray(P,float)-s.p; z=P@s.f; iz=np.where(z>.03,1/np.maximum(z,.03),-1); return ((P@s.r)*iz/(s.ty*W/H)*.5+.5)*W,(.5-(P@s.u)*iz/s.ty*.5)*H,iz
class Mundo:
    def __init__(s,W=1920,H=1080):
        s.W,s.H=W,H; s.mats=Mats(); s.tex=Texturas(); s.E=Escena(); s.buf={}; s.luz_dir((.4,.8,.45),(3,2.7,2.3)); s.E.ambs=1; s.cielo((.02,.02,.04),(.03,.03,.05),(.01,.01,.015)); s.fondo=np.zeros(24,f4); s.fondo[3:6]=(.012,.012,.02); s.fondo[6:9]=(.002,.002,.004); s.niebla_=(0,0,30.); s.puntos=[]; s.cajas=[]; s.lente=None; s.LN=2048; s.pos=dict(expo=1.,brillo=.55,vin=.32,grano=.02,sat=1.05,con=.15,som=(0,0,0),luc=(0,0,0),aber=1.4,fundido=1.); s.contra((0,0,1),(0,0,0),(0,0,1),(0,0,0)); s.E.nd=0; s.reflejo=None; s.oc=.55
    def b(s,n,sh,t=f4):
        k=(n,t); x=s.buf.get(k); m=int(np.prod(sh))
        if x is None or x.size<m: x=s.buf[k]=np.empty(int(m*1.15)+16,t)
        return x[:m].reshape(sh)
    def cielo(s,cie,hor,sue): s.E.cie[:]=cie; s.E.hor[:]=hor; s.E.sue[:]=sue
    def contra(s,d1,c1,d2,c2): s.E.r1d[:]=nor(d1); s.E.r1c[:]=c1; s.E.r2d[:]=nor(d2); s.E.r2c[:]=c2
    def luz_dir(s,d,c,centro=(0,1,0),ext=6.,prof=14.,tam=.012,sesgo=.0012):
        """luz tipo sol; d apunta hacia la luz"""
        E=s.E; d=nor(d); E.ltipo=0; E.ld[:]=d; E.lc[:]=c; E.ltam=tam; E.lsesgo=sesgo; r=nor(np.cross((0,1,0) if abs(d[1])<.98 else (1,0,0),d)); u=np.cross(d,r); A=np.zeros((4,4)); ce=np.asarray(centro,float)
        A[0,:3]=r/ext; A[0,3]=-r@ce/ext; A[1,:3]=u/ext; A[1,3]=-u@ce/ext; A[2,:3]=-d/(2*prof); A[2,3]=.5+d@ce/(2*prof); A[3,3]=1; s.LMn=A.astype(f4); E.LM[:]=s.LMn.ravel().tolist()
    def luz_foco(s,p,mira,c,ang=38,suave=.35,tam=.02,sesgo=.012):
        E=s.E; p=np.asarray(p,float); f=nor(np.asarray(mira,float)-p); E.ltipo=1; E.lp[:]=p; E.ld[:]=f; E.lc[:]=c; E.ltam=tam; E.lsesgo=sesgo; E.lc1=math.cos(math.radians(ang)); E.lc0=math.cos(math.radians(ang*(1-suave))); s.LMn=Cam(p,mira,min(170,2*ang+4)).M(1.) ; E.LM[:]=s.LMn.ravel().tolist()
    def juntar(s,ms):
        ms=[m for m in ms if m is not None and len(m.I)]; ms.sort(key=lambda m:m.tex>=0); nv=sum(len(m.V) for m in ms); nt=sum(len(m.I) for m in ms); V,N,O,UV,K=s.b('V',(nv,3)),s.b('N',(nv,3)),s.b('O',(nv,3)),s.b('UV',(nv,2)),s.b('K',(nv,4)); I,MT,TT,DB=s.b('I',(nt,3),i4),s.b('MT',(nt,),i4),s.b('TT',(nt,),i4),s.b('DB',(nt,),np.uint8); a=b=0; s.na=nt
        for m in ms:
            n,t=len(m.V),len(m.I); V[a:a+n]=m.V; N[a:a+n]=m.N; O[a:a+n]=m.O; UV[a:a+n]=m.UV; K[a:a+n]=m.K; I[b:b+t]=m.I+a; mi=s.mats.n[m.mat]; MT[b:b+t]=mi; TT[b:b+t]=m.tex; DB[b:b+t]=1 if m.doble or s.mats.A[mi,24]>0 else 0
            if m.tex>=0 and b<s.na: s.na=b
            a+=n; b+=t
        s.nv,s.nt=nv,nt; s.g=(V,N,O,UV,K,I,MT,TT,DB)
    def _vis(s,c,SW,SH,suf=''):
        V,N,O,UV,K,I,MT,TT,DB=s.g; SX,SY,IW=s.b('SX'+suf,(s.nv,)),s.b('SY'+suf,(s.nv,)),s.b('IW'+suf,(s.nv,)); L('proyectar',V,s.nv,c.M(SW/SH),float(SW/2),float(SH/2),SX,SY,IW,0); Z=s.b('Z'+suf,(SH*SW,)); Z[:]=0; ID=s.b('ID'+suf,(SH*SW,),i4); ID[:]=-1; L('visib',SX,SY,IW,I,DB,s.na,SW,SH,Z,ID,1)
        if s.na<s.nt: TX,TM=s.tex.listo(); L('visib_alfa',SX,SY,IW,UV,I,TT,s.na,s.nt,TX,TM,.5,SW,SH,Z,ID,1)
        return SX,SY,IW,Z,ID
    def _camE(s,c,W,H):
        E=s.E; E.cam[:]=c.p; E.der[:]=c.r; E.arr[:]=c.u; E.ade[:]=c.f; E.ty=c.ty; E.tx=c.ty*W/H
    def render(s,mallas,c,fx=None,sem=0,crudo=False):
        W,H=s.W,s.H; SW,SH=2*W,2*H; E=s.E; s.juntar(mallas); V,N,O,UV,K,I,MT,TT,DB=s.g; TX,TM=s.tex.listo(); E.np=min(20,len(s.puntos)); E.nb=min(8,len(s.cajas))
        for i,(p,r,col) in enumerate(s.puntos[:20]): E.pl[8*i:8*i+7]=[*p,r,*col]
        for i,(d,k,col) in enumerate(s.cajas[:8]): E.bx[8*i:8*i+7]=[*nor(d),k,*col]
        E.LN=s.LN
        if s.LN: # sombra
            sx,sy,iw=s.b('sx',(s.nv,)),s.b('sy',(s.nv,)),s.b('iw',(s.nv,)); L('proyectar',V,s.nv,s.LMn,float(s.LN/2),float(s.LN/2),sx,sy,iw,1 if E.ltipo==0 else 0); SM=s.b('SM',(s.LN*s.LN,)); SM[:]=0; d1=s.b('d1',(s.nt,),np.uint8); d1[:]=1; em=(s.mats.A[MT[:s.na],0]==5)|(s.mats.A[MT[:s.na],0]==2.5); I2=I[:s.na]; I2=I2[~em] if em.any() else I2; L('visib',sx,sy,iw,np.ascontiguousarray(I2),d1,len(I2),s.LN,s.LN,SM,SM.view(i4),0)
            if s.na<s.nt: L('visib_alfa',sx,sy,iw,UV,I,TT,s.na,s.nt,TX,TM,.5,s.LN,s.LN,SM,SM.view(i4),0)
        else: SM=np.zeros(4,f4)
        FN=s.b('FN',(s.nt,3)); L('caras',V,I,s.nt,FN); RF=np.zeros(4,f4); E.rw=0
        if s.reflejo is not None: RF=s._reflejo(c,SM,FN,TX,TM)
        s._camE(c,W,H); SX,SY,IW,Z,ID=s._vis(c,SW,SH); aw,ah=W//2,H//2; A,B=s.b('A',(ah*aw,)),s.b('B',(ah*aw,)); L('oclusion',Z,SW,4,aw,ah,float(E.tx),float(E.ty),float(s.oc),A); L('suavizar_oc',A,Z,SW,4,aw,ah,B)
        Ls=s.b('Ls',(SW*SH,),i4); Kp=s.b('Kp',(W*H,),i4); n=L('clasificar',ID,Z,MT,FN,W,H,Ls,Kp); s.nm=n; E.SW,E.SH=SW,SH; Q=s.b('Q',(n+4,3)); L('sombrear',n,Ls,ID,I,V,N,O,UV,K,SX,SY,IW,MT,s.mats.A,FN,E,SM,B,aw,4,TX,TM,RF,Q)
        FO=s.b('FO',(H,W,3)); L('fondo',E,W,H,s.fondo,FO)
        if callable(getattr(s,'tras_fondo',None)): s.tras_fondo(FO,c)
        R=s.b('R',(H,W,3)); L('resolver',Kp,Q,W*H,FO,R); s.Z=Z
        if fx: fx(s,R,c,Z)
        d,hz,lj=s.niebla_
        if d>0 or hz>0: nw,nh=W//4,H//4; NB=s.b('NB',(nh,nw,3)); L('niebla',E,SM,Z,SW,8,nw,nh,float(d),float(hz),float(lj),NB); NB2=cv2.GaussianBlur(NB,(0,0),1.6); L('sumar',R,np.ascontiguousarray(NB2,f4),W,H,nw,nh)
        if s.lente: # (distancia de foco, apertura, maximo)
            fo,ap,mx=s.lente; lw,lh=W//2,H//2; h2=np.ascontiguousarray(cv2.resize(R,(lw,lh),interpolation=cv2.INTER_AREA),f4); LO,CO=s.b('LO',(lh,lw,3)),s.b('CO',(lh,lw)); L('lente',h2,Z,SW,4,lw,lh,float(fo),float(ap*W/1920),float(mx*W/1920),LO,CO); LO2=np.ascontiguousarray(cv2.GaussianBlur(LO,(0,0),.8),f4); CO2=np.ascontiguousarray(cv2.GaussianBlur(CO,(0,0),1.6*W/1920),f4); L('juntar_lente',R,LO2,CO2,W,H,lw,lh)
        if crudo: return R
        return s.revelado(R,sem)
    def _reflejo(s,c,SM,FN,TX,TM):
        """vuelve a ver la escena desde abajo del piso, a media resolucion"""
        y0=s.reflejo; W,H=s.W//2,s.H//2; V,N,O,UV,K,I,MT,TT,DB=s.g; E=s.E; m=object.__new__(Cam); f=np.array([1,-1,1.]); m.p=c.p*f+np.array([0,2*y0,0]); m.r,m.u,m.f=c.r*f,c.u*f,c.f*f; m.ty=c.ty; s._camE(m,W,H)
        SX,SY,IW=s.b('SXr',(s.nv,)),s.b('SYr',(s.nv,)),s.b('IWr',(s.nv,)); L('proyectar',V,s.nv,m.M(W/H),float(W),float(H),SX,SY,IW,0); IW[V[:,1]<y0+.002]=-1; Z=s.b('Zr',(4*H*W,)); Z[:]=0; ID=s.b('IDr',(4*H*W,),i4); ID[:]=-1; d1=s.b('d1',(s.nt,),np.uint8); d1[:]=1; L('visib',SX,SY,IW,I,d1,s.na,2*W,2*H,Z,ID,1)
        if s.na<s.nt: L('visib_alfa',SX,SY,IW,UV,I,TT,s.na,s.nt,TX,TM,.5,2*W,2*H,Z,ID,1)
        idc=np.ascontiguousarray(ID.reshape(2*H,2*W)[::2,::2]); q=np.nonzero(idc.ravel()>=0)[0]; Ls=((q//W)*2*(2*W)+(q%W)*2).astype(i4); E.SW,E.SH=2*W,2*H; Q=s.b('Qr',(len(q)+4,3)); AO=np.ones((H//2)*(W//2)+W,f4); L('sombrear',len(q),Ls,ID,I,V,N,O,UV,K,SX,SY,IW,MT,s.mats.A,FN,E,SM,AO,W//2,4,TX,TM,np.zeros(4,f4),Q); FO=s.b('FOr',(H,W,3)); L('fondo',E,W,H,s.fondo,FO); Rr=FO.reshape(-1,3); Rr[q]=Q[:len(q)]; Rr=np.minimum(Rr,30).reshape(H,W,3)
        if getattr(s,'fx_ref',None): s.fx_ref(s,Rr,m,Z)
        g=cv2.GaussianBlur(Rr,(0,0),W/420); E.rw,E.rh=W,H; return np.ascontiguousarray(g,f4)
    def revelado(s,R,sem=0):
        W,H=s.W,s.H; p=s.pos; np.nan_to_num(R,copy=False,nan=0,posinf=60,neginf=0); q=np.minimum(cv2.resize(R,(W//2,H//2),interpolation=cv2.INTER_AREA),24); acc=None; nv=[]; 
        for k in range(5): q=cv2.resize(q,(max(2,q.shape[1]//2),max(2,q.shape[0]//2)),interpolation=cv2.INTER_AREA); nv.append(cv2.GaussianBlur(q,(0,0),1.5))
        for k in range(4,-1,-1): acc=nv[k]*(.30,.26,.20,.14,.10)[k] if acc is None else cv2.resize(acc,(nv[k].shape[1],nv[k].shape[0]),interpolation=cv2.INTER_CUBIC)+nv[k]*(.30,.26,.20,.14,.10)[k]
        B=np.ascontiguousarray(np.maximum(cv2.resize(acc,(W,H),interpolation=cv2.INTER_LINEAR),0),f4); P=np.array([p['expo'],p['brillo'],p['vin'],p['grano'],p['sat'],p['con'],*p['som'],*p['luc'],p['aber']*W/1920,p['fundido']],f4); out=np.empty((H,W,3),np.uint8); L('revelar',R,B,W,H,P,int(sem),out); return out
    # efectos
    def chispa(s,R,c,Z,P,r,col,duro=0.,px=False):
        """P puntos del mundo; r radio en metros (o pixeles); col color hdr"""
        P=np.asarray(P,float).reshape(-1,3); X,Y,iw=c.proy(P,s.W,s.H); r=np.broadcast_to(np.asarray(r,float),(len(P),)); rp=r if px else r*iw/c.ty*s.H/2; col=np.broadcast_to(np.asarray(col,float),(len(P),3))
        if s.lente: fo,ap,mx=s.lente; coc=np.minimum(np.abs(np.clip(iw*fo-1,-1,4))*ap,mx)*2*s.W/1920; r2=np.sqrt(rp**2+coc**2); col=col*(np.maximum(rp,.7)**2/np.maximum(r2,.7)**2)[:,None]; duro=max(duro,.55 if ap>2 and np.median(rp)<np.median(coc)*.8 else 0); rp=r2
        L('chispas',len(P),X.astype(f4),Y.astype(f4),iw.astype(f4),rp.astype(f4),np.ascontiguousarray(col,f4),float(duro),Z,2*s.W,s.W,s.H,R)
    def lamina(s,R,c,Z,P,r,giro,col,cuadro,tapa,tx,nx,ny):
        P=np.asarray(P,float).reshape(-1,3); n=len(P); X,Y,iw=c.proy(P,s.W,s.H); o=np.argsort(iw); b=lambda x,k=():np.broadcast_to(np.asarray(x,float),(n,)+k)[o]; TX,TM=s.tex.listo(); L('laminas',n,X[o].astype(f4),Y[o].astype(f4),iw[o].astype(f4),(b(r)*iw[o]/c.ty*s.H/2).astype(f4),b(giro).astype(f4),np.ascontiguousarray(b(col,(3,)),f4),np.ascontiguousarray(np.broadcast_to(np.asarray(cuadro,i4),(n,))[o],i4),b(tapa).astype(f4),TX,TM,tx,nx,ny,Z,2*s.W,s.W,s.H,R)
    def estela(s,R,c,Z,V,I,col):
        V=np.ascontiguousarray(V,f4); I=np.ascontiguousarray(I,i4); SX,SY,IW=[np.empty(len(V),f4) for _ in range(3)]; L('proyectar',V,len(V),c.M(s.W/s.H),float(s.W),float(s.H),SX,SY,IW,0); L('estelas',SX,SY,IW,np.ascontiguousarray(col,f4),I,len(I),Z,2*s.W,s.W,s.H,R)
    def cinta(s,R,c,Z,P,ancho,col):
        """cinta de luz mirando a la camara. P (n,3); ancho y col por punto"""
        P=np.asarray(P,float); n=len(P); t=np.gradient(P,axis=0); v=c.p-P; l=np.cross(t,v); l/=np.maximum(np.linalg.norm(l,axis=1,keepdims=True),1e-9); w=np.broadcast_to(np.asarray(ancho,float),(n,))[:,None]; col=np.broadcast_to(np.asarray(col,float),(n,3)); V=np.concatenate([P-l*w,P,P+l*w]); K=np.concatenate([col*0,col,col*0]); i=np.arange(n-1); I=np.concatenate([np.stack([i,i+1,i+n],1),np.stack([i+1,i+n+1,i+n],1),np.stack([i+n,i+n+1,i+2*n],1),np.stack([i+n+1,i+2*n+1,i+2*n],1)]); s.estela(R,c,Z,V,I,K)
def guarda(n,im,q=92): cv2.imwrite(n,im[:,:,::-1],[cv2.IMWRITE_JPEG_QUALITY,q])
