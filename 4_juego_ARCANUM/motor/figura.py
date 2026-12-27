"""Cuerpo articulado, poses, telas y objetos. Mira hacia +Z, izquierda = +X, alto ~1.96"""
import numpy as np,math,cv2
from motor import *; from formas import *
OSC=(.022,.019,.028)
def ik(a,c,l1,l2,pol):
    a=np.asarray(a,float); c=np.asarray(c,float); v=c-a; d=np.linalg.norm(v); dm=l1+l2-.004
    if d>dm: c=a+v*dm/d; d=dm; v=c-a
    d=max(d,abs(l1-l2)+.01); u=v/d; x=(l1*l1-l2*l2+d*d)/(2*d); h=math.sqrt(max(l1*l1-x*x,1e-6)); p=np.asarray(pol,float); p=nor(p-u*(p@u)); return a+u*x+p*h,c
class Fig:
    BR=(.305,.285); PI_=(.47,.465)
    def __init__(s,w,M,t=0.,sem=0): s.w=w; s.M=M; s.t=t; s.ms=[]; s.fx=[]; s.luces=[]; s.n=M['n']; s.col=hexa(M['col']); s.col2=hexa(M['col2']); s.g=np.random.default_rng(M['n']*7+sem); s.masa=1.; s.R=np.eye(3); s.p=np.zeros(3); s.e=1.; s.piernas=[]
    def mat(s,n,tipo,esp=None,**k): return s.w.mats.pon(f'{n}{s.n}',tipo,esp,**k)
    # ---------- pose ----------
    def pose(s,**k): k.update(getattr(s,'POSE',None) or {}); return s._pose(**k)
    def _pose(s,pel=(0,.93,0),inc=(0,0),mi=(.34,1.02,.16),md=(-.34,1.02,.16),pi=(.17,.05,.03),pd=(-.17,.05,-.02),gi=0.,gc=0.,cab=(0,0),ci=(.5,-.3,-1),cd=(-.5,-.3,-1),ri=(.42,0,1),rd=(-.42,0,1),hom=1.,resp=1.,cuello=0.):
        t=s.t; b=.007*math.sin(t*1.9)*resp; m=s.masa; pel=np.array(pel,float); C=pel+np.array([inc[0],.45+b,inc[1]]); cue=C+np.array([inc[0]*.35,.17+b*.5,inc[1]*.35]); ca=cue+np.array([math.sin(cab[0])*.03,.222+cuello,.030+.02*math.cos(cab[0])]); Rt=rot('y',gi); hw=.185*(1+(m-1)*.62)*hom; hi=C+Rt@np.array([hw,.085,0]); hd=C+Rt@np.array([-hw,.085,0]); Rp=rot('y',gc); cx=.088*(1+(m-1)*.5); ai=pel+Rp@np.array([cx,-.03,0]); ad=pel+Rp@np.array([-cx,-.03,0]); f=np.array([0,b*1.6,0])
        a,bb=s.BR; mi=np.array(mi,float)+f; md=np.array(md,float)+f; ei,mi=ik(hi,mi,a,bb,ci); a2,b2=getattr(s,'BR2',(a,bb)); ed,md=ik(hd,md,a2,b2,cd); l1,l2=s.PI_; ki,pi=ik(ai,np.array(pi,float)+[0,.03,0],l1,l2,ri); kd,pd=ik(ad,np.array(pd,float)+[0,.03,0],l1,l2,rd)
        s.j=dict(pel=pel,C=C,cue=cue,cab=ca,hi=hi,hd=hd,ei=ei,ed=ed,mi=mi,md=md,ai=ai,ad=ad,ki=ki,kd=kd,pi=pi,pd=pd); s.Rc=rot('y',cab[0])@rot('x',cab[1]); s.Rt=Rt; s.Rp=Rp; s.eje=nor(cue-pel); return s
    def marco(s,q):
        j=s.j
        if q=='cab': return s.Rc,j['cab']
        if q=='pec': y=nor(j['cue']-j['pel']); z=s.Rt@np.array([0,0,1.]); x=nor(np.cross(y,z)); return np.stack([x,y,np.cross(x,y)],1),j['C']
        if q=='pel': return s.Rp,j['pel']
        if q in('mi','md'): e=j['e'+q[1]]; y=nor(j[q]-e); return hacia(y,(0,0,1) if abs(y[2])<.8 else (0,1,0)),j[q]+y*.05
        if q in('bi','bd'): e=j['e'+q[1]]; return hacia(nor(j['m'+q[1]]-e),(0,0,1)),e
        if q in('hi','hd'): return s.marco('pec')[0],j[q]
    def pon(s,m,q=None,p=(0,0,0),R=None,e=None):
        """agrega una pieza, en el marco q si se da"""
        if isinstance(m,(list,tuple)): [s.pon(x,q,p,R,e) for x in m]; return
        if q: Rq,pq=s.marco(q); R2=Rq if R is None else Rq@R; p2=pq+Rq@np.asarray(p,float)
        else: R2=R; p2=np.asarray(p,float)
        s.ms.append(m.mover(R=R2,p=p2,e=e))
    # ---------- cuerpo ----------
    def cuerpo(s,K=OSC,mat=None,en=1.,manos=(.25,.25),ojos=True,ojo=None,cabeza=True,pies=True,cint=.066,venas=2.6):
        m=s.masa; j=s.j; M_=mat or s.mat('cu','cuerpo',s.M['col'],rug=.36,emi=venas,capa=.30,a=.16); q=lambda *P:[j[x] for x in P]; g=m
        cen=(j['pel']+j['C'])/2-np.array([0,0,.006]); S=lambda P,r,k=22,mm=14,**kw:s.ms.append(tubo(P,r,n=k,m=mm,K=(*K,0),mat=M_,**kw))
        S([j['pel']-[0,.03,0],cen,j['C'],j['C']+(j['cue']-j['C'])*.62],[.088*g,cint*g+.004,.108*g,.094*g,.050],26,20,ovalo=.70,energia=lambda x:en*np.exp(-((x-.72)/.30)**2)); S([j['C']+(j['cue']-j['C'])*.45,j['cue'],j['cab']-s.Rc@np.array([0,.09,.01])],[.052*g**.5,.041*g**.5,.039*g**.5],10,12,energia=en*.5 if False else (lambda x:en*.45))
        s.ms.append(esfera(r=.092*g,n=14,m=20,K=(*K,en*.2),mat=M_,e=(1.12,.92,.84)).mover(R=s.Rp,p=j['pel']+[0,-.028,-.004]))
        S([j['hi']+[0,-.004,0],j['C']+[.05*g,.128,-.012],j['C']+[-.05*g,.128,-.012],j['hd']+[0,-.004,0]],[.050*g,.056*g,.056*g,.050*g],16,12,energia=lambda x:en*.55)
        for l in 'id':
            S([j['h'+l],j['h'+l]*.55+j['e'+l]*.45,j['e'+l],j['e'+l]*.45+j['m'+l]*.55,j['m'+l]],[.052*g,.046*g,.036*g,.039*g,.026*g**.6],24,12,energia=[en*.5,en*.35,en*.45,en*.75,en*.95]); S([j['a'+l],j['a'+l]*.6+j['k'+l]*.4,j['k'+l],j['k'+l]*.6+j['p'+l]*.4,j['p'+l]],[.072*g,.067*g,.047*g,.052*g,.031*g**.6],26,14,energia=[en*.45,en*.25,en*.16,en*.10,en*.05]); s.piernas.append((s.ms[-1],l))
        if pies:
            for l in 'id': s.pie(l,K,M_)
        for l,ab in zip('id',manos):
            if ab is not None: s.mano(l,ab,K,M_,en)
        if cabeza: s.ms.append(esfera(r=.168,n=30,m=40,K=(*K,en*.5),mat=M_,e=(.95,1.07,1.0)).mover(R=s.Rc,p=j['cab']))
        if ojos: s.ojos(ojo)
        s.luces.append((j['C']+s.Rt@np.array([0,.05,.17]),1.3,s.col*.055*en)); s.nucleo(en); return M_
    def nucleo(s,en=1.,r=.030):
        if en<=0: return
        p=s.j['C']+s.marco('pec')[0]@np.array([0,.045,.064*s.masa+.012]); m=s.mat('nu','luz',emi=9.); s.ms.append(esfera(r=r,n=12,m=14,K=(*mix(s.col,s.col2,.55),0),mat=m,e=(1,1,.5)).mover(R=s.marco('pec')[0],p=p)); s.fx.append(lambda w,R,c,Z:w.chispa(R,c,Z,s.mundo([p+[0,0,.03]]),.13*s.e,s.col*.75*en))
    def ojos(s,col=None,sep=.40,alto=.012,tam=1.,tri=False,fuerza=5.):
        c=mix(s.col2,(1,1,1),.35) if col is None else (hexa(col) if isinstance(col,str) else col); m=s.mat('oj','luz',emi=fuerza)
        for l in(1,-1):
            a=l*sep; d=np.array([math.sin(a)*.93,.09+alto,math.cos(a)]); R=s.Rc@rot('y',a)@rot('z',-l*.30); s.ms.append(esfera(r=.040*tam,n=10,m=14,K=(*c,0),mat=m,e=(1.0,.50,.28)).mover(R=R,p=s.j['cab']+s.Rc@(d*.1645)))
        if tri: s.ms.append(esfera(r=.034,n=10,m=14,K=(*c,0),mat=m,e=(.5,1.,.28)).mover(R=s.Rc,p=s.j['cab']+s.Rc@np.array([0,.105,.138])))
    def pie(s,l,K,M_):
        p=s.j['p'+l]; g=s.masa**.7; dx=(.20 if l=='i' else -.20)+(p[0]*.25); d=nor([dx*.55,0,1]); y0=.0; b=np.array([p[0],max(p[1]-.03,.0),p[2]]); T=b+[0,.030,0]; s.ms.append(tubo([T-d*.050+[0,.010,0],T+d*.045+[0,.012,0],T+d*.165-[0,.004,0]],[.040*g,.046*g,.029*g],n=12,m=12,K=(*K,0),mat=M_,ovalo=1.0)); s.ms.append(esfera(r=.041*g,n=10,m=12,K=(*K,0),mat=M_,e=(1,1.2,1)).mover(p=p+[0,.0,0]))
    def mano(s,l,ab,K,M_,en=1.):
        """ab: 0 puño, 1 abierta"""
        R,_=s.marco('m'+l); p=s.j['m'+l]; sg=1 if l=='i' else -1; g=s.masa**.55; y=R[:,1]; v=s.j['C']-p; pal=nor(v-y*(v@y)); x=np.cross(y,pal); s.ms.append(esfera(r=.036*g,n=10,m=12,K=(*K,en),mat=M_,e=(1.0,1.25,.62)).mover(R=np.stack([x,y,pal],1),p=p+y*.036*g))
        for k,u in enumerate((-1.05,-.35,.35,1.05)):
            b=p+y*.066*g+x*u*.021*g; ln=(.050,.058,.055,.044)[k]*g*(.75+.35*ab); cu=1-ab; a1=.25+1.35*cu; a2=a1+1.5*cu+.25; sp=x*u*.22*ab; q1=b+(y*math.cos(a1)+pal*math.sin(a1)+sp)*ln*.62; q2=q1+(y*math.cos(a2)+pal*math.sin(a2)+sp*.6)*ln*.62; s.ms.append(tubo([b,q1,q2],[.0125*g,.0108*g,.0078*g],n=7,m=7,K=(*K,en),mat=M_))
        th=x*(-1.0*sg if True else 1); q=p+y*.028*g+th*.026*g; q1=q+(th*.6+y*.65+pal*(.35+.5*(1-ab)))*.030*g; s.ms.append(tubo([q,q1,q1+(y*.8+pal*(.3+.6*(1-ab))+th*.2)*.030*g],[.0135*g,.012*g,.009*g],n=7,m=7,K=(*K,en),mat=M_))
    # ---------- telas ----------
    def capa(s,largo=1.15,a0=.17,a1=.42,K=(.2,.02,.05),mat=None,sop=.35,jir=.0,emi=0.,atras=.10,onda=.05,n=(26,30),sube=.02,en=None,abre=0.):
        t=s.t; nu,nv=n; u=np.linspace(0,1,nu)[:,None]; v=np.linspace(-1,1,nv)[None]; R,C=s.marco('pec'); g=s.masa; jr=1-jir*(.5+.5*np.sin(v*17+s.n*3)*np.sin(v*7.3+1.7))*1.0; L_=largo*u*jr; w=(a0*g+(a1-a0*g)*u**.8); X=v*w; Y=.145+sube-L_-.055*np.abs(v)**3*(1-u); Z=-(atras*.62*g+.02)-atras*u-sop*u**1.7-abre*u*(1-v*v)*0+onda*np.sin(v*8.5+u*2.2-t*2.1)*u**.7+onda*.55*np.sin(v*15-t*1.3+2)*u+.075*(v*v)*(1-u)*g; Y=Y+sop*.42*u**2.2+.015*np.sin(t*2.6+v*3)*u; X=X+.02*np.sin(t*1.7+u*4)*u; G=np.stack([X+0*u,Y+0*v,Z+0*v],2); m=mat or s.mat('ca','tela',s.M['col'],emi=emi,pel=.8,su=70,sv=60,doble=1); s.ms.append(lamina(np.einsum('ij,abj->abi',R,G)+C,K,m,energia=(np.repeat(u**3,nv,1) if en is None else en(u,v))))
    def cinta(s,q,p,dirs,ancho=.07,K=(.1,.3,.4),mat=None,n=34,onda=.05,frec=2.4,grav=.1,emi=0.,punta=.25,fase=0.):
        """bufanda o cinta que sale de un punto y ondea siguiendo la lista de direcciones"""
        R,o=s.marco(q) if q else (np.eye(3),np.zeros(3)); P=[np.asarray(p,float)]; [P.append(P[-1]+np.asarray(d,float)) for d in dirs]; C=curva(P,n); u=np.linspace(0,1,n); C[:,1]+=onda*np.sin(u*8*frec/2.4-s.t*3.0+fase)*u-grav*u*u*.4; C[:,0]+=onda*.7*np.sin(u*6-s.t*2.3+1+fase)*u; T,_,_=marco(C); up=np.array([0,1,0.]); l=np.stack([nor(up-tt*(up@tt)) for tt in T]); tw=.55*np.sin(u*5+s.t*1.6+fase); b=np.cross(T,l); l=l*np.cos(tw)[:,None]+b*np.sin(tw)[:,None]; w=ancho*(.7+.5*np.sin(np.pi*np.clip(u*1.15,0,1)))*np.where(u>1-punta,np.sqrt(np.clip((1-u)/punta,0,1))*.9+.1,1); v=np.linspace(-.5,.5,6); G=C[:,None]+l[:,None]*(w[:,None]*v[None])[...,None]+b[:,None]*(.012*np.sin(v*9+u[:,None]*12))[...,None]; m=mat or s.mat('ci','tela',s.M['col'],emi=emi,su=40,sv=8,doble=1); s.ms.append(lamina(np.einsum('ij,abj->abi',R,G)+o,K,m,energia=np.repeat((u**2)[:,None],6,1)))
    def tunica(s,y0=1.02,y1=.10,r0=.105,r1=.34,K=(.1,.1,.12),mat=None,pl=11,am=.10,n=22,m=66,emi=0.,q='pel',jir=0.,ov=.82,med=.0,vuela=0.):
        t=np.linspace(0,1,n); P=np.stack([r0*s.masa+(r1-r0)*(t**.85)+med*np.sin(np.pi*t),(y0-(y0-y1)*t)-.93],1); f=lambda u,a:1+am*u**.8*np.sin(a*pl+2*np.sin(a*2+s.n)+s.t*.8)+.04*u*np.sin(a*3-s.t*1.6); mm=torno(P,m,(*K,0),mat or s.mat('tu','tela',s.M['col'],emi=emi,su=30,sv=90,doble=1),onda=f,energia=lambda x:x**4)
        if jir: V=mm.V.copy(); a=np.arctan2(V[:,2],V[:,0]); u=(V[:,1]-P[0,1])/(P[-1,1]-P[0,1]); V[:,1]+=jir*u**2*(np.sin(a*13+s.n)*.5+.5*np.sin(a*29))*.5; mm=Malla(V,mm.I,None,mm.O,mm.UV,mm.K,mm.mat)
        V=mm.V.copy(); u=np.clip((P[0,1]-V[:,1])/(P[0,1]-P[-1,1]),0,1); V[:,2]=V[:,2]*ov-vuela*u**2; mm.V=np.ascontiguousarray(V,f4); mm.doble=True; Rq,pq=s.marco(q); n_,m_=n,m+1; G=(V@Rq.T+pq).reshape(n_,m_,3); G=s._cubre(G) if getattr(s,'cubre',True) else G; s._afina(float(np.median(G[-1,:,1]))+abs(jir)*.55+.02,float(G[0,:,1].mean())) if getattr(s,'cubre',True) else None; s.ms.append(Malla(G.reshape(-1,3),mm.I,None,mm.O,mm.UV,mm.K,mm.mat,doble=True))
    def _cubre(s,G,mar=.020):
        j=s.j; g=s.masa; n,m=G.shape[:2]; c=j['pel']; H_=G-c; H_=H_.copy(); H_[...,1]=0; ra=np.linalg.norm(H_,axis=2); rd=H_/np.maximum(ra,1e-6)[...,None]; S=[]
        for a,b,r1,r2 in((j['ai'],j['ki'],.074,.052),(j['ad'],j['kd'],.074,.052),(j['ki'],j['pi'],.054,.038),(j['kd'],j['pd'],.054,.038)):
            for u in np.linspace(0,1,16): S.append((*(a+(b-a)*u),(r1+(r2-r1)*u)*g+mar))
        S=np.array(S); v=S[:,:3]-c; dy=G[...,1][...,None]-S[None,None,:,1]; al=rd[...,0:1]*v[:,0]+rd[...,2:3]*v[:,2]; pe=v[:,0]**2+v[:,2]**2-al**2; q=S[:,3]**2*1.15-pe-dy**2; ne=np.where((q>0)&(al>0),al+np.sqrt(np.maximum(q,0)),0).max(2); r1=np.maximum(ra,ne)
        for i in range(1,n): r1[i]=np.maximum(r1[i],r1[i-1]-.30*np.abs(G[i-1,:,1]-G[i,:,1]))
        d=r1-ra; d=cv2.GaussianBlur(np.concatenate([d[:,-9:-1],d,d[:,1:9]],1),(0,0),1.6)[:,8:-8]; r1=np.maximum(ra+d,np.where(ne>0,ne-.006,0)); r1[:,-1]=r1[:,0]; o=c+rd*r1[...,None]; o[...,1]=G[...,1]; return o
    def _afina(s,bajo,alto):
        j=s.j # la pierna que queda tapada por la tela se afina para que no la atraviese
        for m,l in s.piernas:
            V=m.V; A,B,C_=j['a'+l],j['k'+l],j['p'+l]; best=None
            for P,Q in((A,B),(B,C_)): d=Q-P; u=np.clip(((V-P)@d)/(d@d),0,1); c=P+u[:,None]*d; q=np.linalg.norm(V-c,axis=1); best=(c,q) if best is None else (np.where((q<best[1])[:,None],c,best[0]),np.minimum(q,best[1]))
            k=np.clip((V[:,1]-bajo)/.07,0,1); k=k*k*(3-2*k)*np.clip((alto+.02-V[:,1])/.05,0,1); m.V=np.ascontiguousarray(best[0]+(V-best[0])*(1-.62*k)[:,None],f4)
    def _fuera(s,V,eje=None,mar=.018):
        j=s.j; g=s.masa; V=np.array(V,float); c=j['pel'] if eje is None else np.asarray(eje,float); rd=V-c; rd[:,1]=0; rd/=np.maximum(np.linalg.norm(rd,axis=1,keepdims=True),1e-6)
        for _ in range(26):
            mal=np.zeros(len(V),bool)
            for a,b,r1,r2 in((j['ai'],j['ki'],.074,.050),(j['ad'],j['kd'],.074,.050),(j['ki'],j['pi'],.052,.036),(j['kd'],j['pd'],.052,.036)):
                ab=b-a; u=np.clip(((V-a)@ab)/(ab@ab),0,1); d=np.linalg.norm(V-(a+u[:,None]*ab),axis=1); mal|=d<(r1+(r2-r1)*u)*g+mar
            if not mal.any(): break
            V[mal]+=rd[mal]*.016
        return V
    def capucha(s,K=(.05,.05,.07),mat=None,r=.200,ab=.95,pico=.12,cae=.16):
        """capucha con la cara al descubierto"""
        n,m=20,34; a=np.linspace(.02,2.25,n)[:,None]; b=np.linspace(ab,TAU-ab,m)[None]; ab2=np.clip((a-.25)/.5,0,1); b=np.pi+(b-np.pi)*(.0+1.0*ab2+(1-ab2)*np.pi/(np.pi-ab)); rr=r*(1+.05*np.sin(b*5)*np.sin(a)); X=np.sin(b)*np.sin(a)*rr*.96; Y=np.cos(a)*rr*1.12+.012-cae*np.clip((a-1.75)/.5,0,1)**2; Z=np.cos(b)*np.sin(a)*rr*1.06-.018; pk=np.exp(-((a-.55)/.55)**2)*np.exp(-((b-np.pi)/1.3)**2); Z-=pico*pk; Y+=pico*.38*pk; X=X*(1+.30*np.clip((a-1.7)/.5,0,1)); G=np.stack([X,Y+0*b,Z],2); s.pon(lamina(G,K,mat or s.mat('cp','tela',s.M['col'],su=40,sv=40,doble=1)),'cab'); s.pon(aro(.098*s.masa**.5,.040,K=(*K,0),mat=mat or f'cp{s.n}',n=30,m=10).mover(e=(1.25,1.0,1.05)),'pec',(0,.165,-.004))
    # ---------- piezas ----------
    def brazal(s,l='id',a=.30,b=.96,r=(.050,.040),K=(.7,.6,.3),mat='oro',aros=2):
        for x in l:
            A,B=s.j['e'+x],s.j['m'+x]; g=s.masa; s.ms.append(tubo([mix(A,B,a),mix(A,B,b)],[r[0]*g,r[1]*g**.7],n=8,m=16,K=(*K,0),mat=mat,tapas=False))
            for k in range(aros): u=a+(b-a)*(k/(aros-1) if aros>1 else .5); s.ms.append(aro(mix(r[0]*g,r[1]*g**.7,k/max(aros-1,1))+.003,.008,K=(*K,0),mat=mat,n=22,m=8).mover(R=hacia(B-A),p=mix(A,B,u)))
    def greba(s,l='id',a=.12,b=.86,r=(.066,.042),K=(.7,.6,.3),mat='oro'):
        for x in l: A,B=s.j['k'+x],s.j['p'+x]; g=s.masa; s.ms.append(tubo([mix(A,B,a),mix(A,B,.5),mix(A,B,b)],[r[0]*g,r[0]*g*.92,r[1]*g],n=9,m=16,K=(*K,0),mat=mat,tapas=False)); s.piernas.append((s.ms[-1],x)); s.ms.append(esfera(r=.050*g,n=10,m=14,K=(*K,0),mat=mat,e=(1,1.1,.8)).mover(p=A+np.array([0,0,.022]))); s.piernas.append((s.ms[-1],x))
    def hombrera(s,l='id',r=.085,K=(.7,.6,.3),mat='oro',capas=2,e=(1.12,.80,1.05),ang=.35):
        for x in l:
            sg=1 if x=='i' else -1
            for k in range(capas): h=r*(1-.13*k); s.pon(torno([(h*math.sin(a),h*math.cos(a)) for a in np.linspace(.02,1.42,9)],22,(*K,0),mat),'h'+x,(sg*(.018+.020*k),.012-.034*k,0),rot('z',-sg*(ang+.22*k)),e)
    def cinto(s,K=(.12,.07,.04),mat='cuero',r=.094,y=.02,h=.024,hebilla='oro'):
        g=s.masa; s.pon(aro(r*g,h,K=(*K,0),mat=mat,n=36,m=8).mover(e=(1,1.05,.80)),'pel',(0,y,0)); 
        if hebilla: s.pon(caja((.055,.05,.018),b=.008,K=(1,.72,.3,0),mat=hebilla),'pel',(0,y,r*g*.80+.018))
    def peto(s,K=(.7,.6,.3),mat='oro',r=1.0,y=(.17,-.27)):
        R,C=s.marco('pec'); g=s.masa*r; y=(y[0],-.375) if y[1]<=-.2 else y; a=np.linspace(-1.75,1.75,22)[None]; u=np.linspace(0,1,14)[:,None]; w=(.090+.040*np.sin(np.pi*np.clip(u*.95+.12,0,1)))*g; X=np.sin(a)*w*1.10; Z=np.cos(a)*w*.80+.004+.012*np.exp(-(a/.25)**2)*np.sin(np.pi*u); Y=mix(y[0],y[1],u)-.05*np.abs(a/1.75)**2*(1-u)+0*a; s.pon(lamina(np.stack([X,Y,Z],2),K,mat),'pec')
    def tira(s,A,B,ra=.018,K=(.12,.07,.04),mat='cuero'): s.ms.append(tubo([A,B],ra,n=6,m=8,K=(*K,0),mat=mat))
    # ---------- luces y polvo ----------
    def mundo(s,P): return (np.asarray(P,float).reshape(-1,3)*s.e)@s.R.T+s.p
    def brasas(s,n=90,col=None,alto=2.1,radio=.55,r=(.004,.011),vel=.35,centro=(0,.2,0),fuerza=3.,gira=.4,baja=False,sem=1):
        g=np.random.default_rng(s.n*13+sem); f=g.random((n,6)); c=s.col if col is None else np.asarray(col,float); u=(f[:,0]+s.t*vel*(.6+.8*f[:,1]))%1; h=(1-u if baja else u); a=f[:,2]*TAU+u*gira*TAU+.6*np.sin(s.t+f[:,3]*9); q=radio*(.35+.75*f[:,3]**.6)*(1-.25*u); P=np.stack([np.cos(a)*q,h*alto,np.sin(a)*q],1)+centro; k=np.sin(np.pi*np.clip(u*1.04,0,1))**.7*(.55+.45*np.sin(s.t*9*(.5+f[:,4])+f[:,5]*9)); rr=mix(r[0],r[1],f[:,4]**2); s.fx.append(lambda w,R,cc,Z:w.chispa(R,cc,Z,s.mundo(P),rr*s.e,c*fuerza*k[:,None]))
    def rayo(s,A,B,sem=0,am=.13,n=5,ancho=.012,fuerza=6.,col=None,cada=11.,ramas=3):
        g=np.random.default_rng(int(s.t*cada)*31+sem*7+s.n); c=s.col if col is None else np.asarray(col,float); L_=[(np.array([A,B],float),1.,n)]
        def quiebra(P,n):
            for _ in range(n): d=np.linalg.norm(np.diff(P,axis=0),axis=1,keepdims=True); mid=(P[1:]+P[:-1])/2+g.standard_normal((len(P)-1,3))*d*am; Q=np.empty((len(P)*2-1,3)); Q[::2]=P; Q[1::2]=mid; P=Q
            return P
        P0=quiebra(L_[0][0],n); todo=[(P0,1.)]; lar=np.linalg.norm(P0[-1]-P0[0])
        for k in range(ramas): i=int(g.integers(3,len(P0)-3)); d=nor(P0[-1]-P0[0]+g.standard_normal(3)*lar*.9); todo.append((quiebra(np.array([P0[i],P0[i]+d*lar*g.uniform(.14,.34)]),max(2,n-2)),.42))
        k=.6+.4*g.random()
        def f(w,R,cc,Z):
            for P,q in todo: m=len(P); u=np.linspace(0,1,m); an=ancho*q*(.45+.9*np.interp(u,np.linspace(0,1,9),g.random(9)))*(1 if q==1 else (1-u*.85)); W=s.mundo(P); w.cinta(R,cc,Z,W,an*7*s.e,c*fuerza*.055*k*q); w.cinta(R,cc,Z,W,an*2.4*s.e,c*fuerza*.38*k*q); w.cinta(R,cc,Z,W,an*.8*s.e,mix(c,(1,1,1),.75)*fuerza*1.5*k)
        s.fx.append(f)
    def fuego(s,P,r=.3,fuerza=2.2,col=(1,1,1),fase=None,tapa=.35,giro=0.,vel=26):
        P=np.asarray(P,float).reshape(-1,3); n=len(P); f=np.arange(n)*17 if fase is None else np.asarray(fase); r=np.broadcast_to(np.asarray(r,float),(n,)); q=P+np.stack([0*r,r*.62,0*r],1); s.fx.append(lambda w,R,c,Z:w.lamina(R,c,Z,s.mundo(q),r*s.e,giro,np.asarray(col)*fuerza,(int(s.t*vel)+f)%64,tapa,w.t_fuego if tuple(col)==(1,1,1) else w.t_flama,8,8))
    def humo(s,P,r=.4,K=(.10,.10,.12),tapa=.7,vel=14,fase=None,giro=None,tx='t_nube'):
        P=np.asarray(P,float).reshape(-1,3); n=len(P); f=np.arange(n)*23 if fase is None else np.asarray(fase); gg=np.arange(n)*1.7 if giro is None else giro; s.fx.append(lambda w,R,c,Z:w.lamina(R,c,Z,s.mundo(P),np.asarray(r)*s.e,gg,np.asarray(K)*np.asarray(tapa).reshape(-1,1) if np.ndim(tapa) else np.asarray(K)*tapa,(int(s.t*vel)+f)%64,tapa,getattr(w,tx),8,8))
    def halo(s,p,r,col,duro=0.): s.fx.append(lambda w,R,c,Z:w.chispa(R,c,Z,s.mundo([p]),r*s.e,col,duro))
    def luz(s,p,r,col): s.luces.append((np.asarray(p,float),r,np.asarray(col,float)))
    def arco(s,P,ancho,col): P=np.asarray(P,float); s.fx.append(lambda w,R,c,Z:w.cinta(R,c,Z,s.mundo(P),np.asarray(ancho)*s.e,col))
    # ---------- salida ----------
    def listo(s,p=(0,0,0),giro=0.,e=1.):
        s.R=rot('y',giro); s.p=np.asarray(p,float); s.e=e; ms=[m.mover(R=s.R,e=e,p=s.p) for m in s.ms]; return ms,s.fx,[(s.mundo([q])[0],r*e,c*e*e) for q,r,c in s.luces]
def materiales(w):
    m=w.mats; m.pon('oro','metal',rug=.26); m.pon('hierro','metal',rug=.42,su=.25); m.pon('acero','metal',rug=.30); m.pon('bronce','metal',rug=.36,su=.18); m.pon('cobre','metal',rug=.33,su=.3); m.pon('viejo','metal',rug=.5,su=.7); m.pon('cuero','pbr',rug=.62,frec=16,bache=.10,vcol=.6,vrug=.2,capa=.15); m.pon('hueso','pbr',rug=.55,frec=7,bache=.10,vcol=.55,wrap=.25); m.pon('piedra','piedra','#5f8a3a',rug=.85,su=0.); m.pon('musgo','piedra','#33501c',rug=.9,su=.85); m.pon('basalto','piedra',rug=.8); m.pon('hielo','cristal','#9fe4ff',emi=.5,plano=1); m.pon('cristal','cristal','#ffffff',emi=.8,plano=1); m.pon('madera','corteza','#5a8a3a',su=0.); m.pon('corteza','corteza','#5fa040',su=.9); m.pon('paño','tela',su=50,sv=50,doble=1,pel=.7); m.pon('vidrio','cristal','#ffffff',emi=.2); m.pon('luz','luz',emi=7); m.pon('luz2','luz',emi=2.5); m.pon('pelo','pelo',doble=1); m.pon('laca','pbr',rug=.22,capa=1.); m.pon('mate','pbr',rug=.8,frec=9,vcol=.4,bache=.05); m.pon('porcelana','pbr',rug=.18,capa=.9,wrap=.2); m.pon('cera','cera',emi=.1)
def texturas_fx(w,d='/orion/juego/fx/'):
    rd=lambda n:cv2.cvtColor(cv2.imread(d+n,cv2.IMREAD_UNCHANGED),cv2.COLOR_BGRA2RGBA); w.t_fuego=w.tex.pon(rd('fuego.png')); w.t_humo=w.tex.pon(rd('humo.png')); w.t_nube=w.tex.pon(rd('nube.png')); f=rd('fuego.png'); l=np.clip(f[...,:3].astype(f4)@np.array([.40,.42,.18],f4)*1.25,0,255).astype(np.uint8); f[...,0]=f[...,1]=f[...,2]=l; w.t_flama=w.tex.pon(f)
