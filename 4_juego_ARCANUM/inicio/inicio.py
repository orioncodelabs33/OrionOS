"""Animacion de inicio del juego (9,2 s): OrionCodeLabs33 presenta -> gota -> 33 trazos -> emblema -> ARCANUM."""
import sys,os,subprocess; sys.path[:0]=['/orion/juego/film','/orion/juego/motor','/orion/juego/logo','/orion/juego/datos']
from plato import *; from escenas import tiembla; from magos3d import OR as ES,OL; import logo3d as L3, letras as LT; from PIL import Image,ImageDraw,ImageFont; from sellos import SELLOS
FPS=30; DUR=9.4; TG=2.72; TR=3.05; TE=5.05; TI=5.72; CEN=np.array([0,1.42,0])
COL=[hexa(M_['col']) for M_ in DATOS]; COL[30]=hexa('#ff3b5c'); COL[8]=hexa('#9a8f88'); g0=np.random.default_rng(4); Q=g0.random((900,6))
C={}
def prep(w):
    if C: return
    L3.mats_logo(w); C['p'],C['L'],C['G']=L3.piezas(); C['e']=L3.mallas_emblema(); C['sub']=[m.mover(p=(0,-1.62,0)) for m in L3.texto3d('LOS 33 TRAZOS',.21)]+[caja((1.15,.012,.02),(x,-1.62+.105,0),.003,(1.,.70,.30,0),'oroL') for x in(-2.62,2.62)]+[cincel(LT.rombo(x,-1.62+.105,.05),.03,.9,.04,(1.,.70,.30,0),'oroL') for x in(-1.95,1.95)]; w.mats.pon('trL','luz',emi=5.); C['gr']=L3.malla_grieta(C['G'])
def texto_img(W,H,a,b):
    im=Image.new('L',(W,H),0); d=ImageDraw.Draw(im); f=ImageFont.truetype('/orion/juego/arte/Jakarta-Medium.ttf',int(H*.036)); f2=ImageFont.truetype('/orion/juego/fuentes/IMFeENit28P.ttf',int(H*.030)); t='OrionCodeLabs33'; x=0; ws=[]; 
    for ch in t: ws.append(d.textlength(ch,font=f)+H*.0085)
    x=W/2-sum(ws)/2; y=H*.735
    for k,ch in enumerate(t): q=int(255*np.clip(a*2.2-k/len(t)*1.2,0,1)); d.text((x,y),ch,font=f,fill=q); x+=ws[k]
    d.text((W/2,H*.812),'presenta',font=f2,fill=int(190*b),anchor='mm'); return np.asarray(im)
def cuadro(w,t):
    prep(w); W,H=w.W,w.H; ms=[]; w.lente=None; w.reflejo=None; w.puntos=[]; w.LN=2048; L3.luces_logo(w,ss(4.6,5.9,t)*.95+.05); w.niebla_=(.004,0,14.); f=math.exp(-(t-TI)*3.1) if t>=TI else 0; fg=math.exp(-(t-TR)*4.2) if t>=TR else 0; sh=tiembla(t,TI,.055,5.)+tiembla(t,TR,.012,6.); fx=[]; w.pos['expo']=1.05; w.pos['fundido']=ss(0,.35,t)*(1-ss(DUR-.45,DUR-.05,t)); w.fondo[3:6]=(.007,.006,.011); w.fondo[6:9]=(.0016,.0014,.0026)
    u=max(0,t-TI); z=11.2*(1-.15*math.exp(-u*4.0))-.085*u if t>=TI else mix(8.6,9.6,ss(3.,5.6,t)) if t>TR else 8.6; yc=mix(mix(.35,1.12,ss(TR,TR+.9,t)),.62,ss(TE-.35,TI-.05,t)); cam=Cam((.22*math.sin(t*.4)*ss(TR,TE,t)+sh[0],yc+sh[1],z),(sh[0]*.6,yc+sh[1]*.6,0),30)
    # estrellas de fondo
    a=Q[:,0]*TAU; P0=np.stack([(Q[:,0]-.5)*26,(Q[:,1]-.5)*15+.6,-7-8*Q[:,2]],1); tw=(.5+.5*np.sin(t*(1+3*Q[:,3])+Q[:,4]*40)); ke=(1-.65*ss(2.6,3.4,t)); fx.append(lambda w_,R,c,Z:w_.chispa(R,c,Z,P0,.010+.020*Q[:,5]**5,np.stack([.75+.25*Q[:,3],.82+0*a,1.05-.2*Q[:,3]],1)*(ke*tw*(.25+2.*Q[:,5]**4))[:,None]))
    # orion se dibuja
    ko=1-ss(2.30,2.72,t); sc=1.30; org=np.array([0,-.55,0]); cae=ss(2.25,TG,t)
    pos=lambda n:np.array([ES[n][0]*sc,(ES[n][1])*sc,0])+org
    if ko>.001:
        for i,(p,q) in enumerate(OL):
            t0=.45+.060*i; v=ss(t0,t0+.32,t)
            if v>0: A_,B_=pos(p),pos(q); uu=np.linspace(0,1,16)[:,None]; P=A_+(B_-A_)*uu*v; P=mix(P,np.array([0,.75,0]),cae*.9); fx.append(lambda w_,R,c,Z,P=P:w_.cinta(R,c,Z,P,.013,(hexa('#7ab0ff')*1.1*ko)[None]))
        for i,(n,_) in enumerate(ES.items()):
            t0=.30+.045*i; v=ss(t0,t0+.22,t); fl=math.exp(-((t-t0-.12)/.10)**2); c_=hexa('#ffb07a') if n=='bet' else (hexa('#9ac4ff') if n=='rig' else np.array([.85,.92,1.])); r_=.050 if n in('bet','rig') else .036 if n[0] in'cbs' else .024; p=mix(pos(n),np.array([0,.75,0]),cae**1.6); fx.append(lambda w_,R,c,Z,p=p,v=v,fl=fl,c_=c_,r_=r_:(w_.chispa(R,c,Z,[p],r_*1.1,c_*(9+16*fl)*v*ko),w_.chispa(R,c,Z,[p],r_*6,c_*(.45+1.2*fl)*v*ko)))
    # la gota de luz cae y abre el agua negra
    if 2.45<t<TR: v=(t-TG)/(TR-TG); y=.75 if v<0 else mix(.75,-.95,v**2); s_=.055*ss(2.45,TG,t); fx.append(lambda w_,R,c,Z:(w_.chispa(R,c,Z,[(0,y,0)],s_*1.3,np.array([1.,.92,.78])*14),w_.chispa(R,c,Z,[(0,y,0)],s_*7,np.array([1.,.70,.36])*1.1),w_.cinta(R,c,Z,np.array([[0,y,0],[0,y+.5*max(0,v)+.01,0]]),.022,np.array([[1.,.8,.5],[0,0,0]])*2.)))
    if t>=TR and t<TE+.9:
        for k in range(4):
            v=(t-TR-.10*k); 
            if v>0: rr=.12+3.4*v; an=np.linspace(0,TAU,110); fx.append(lambda w_,R,c,Z,rr=rr,v=v,an=an:w_.cinta(R,c,Z,np.stack([np.cos(an)*rr,-.95+0*an,np.sin(an)*rr*.55],1),.028+.01*v,(np.array([1.,.70,.34])*(1.5/(k+1))*math.exp(-v*2.4))[None]))
        fx.append(lambda w_,R,c,Z:w_.chispa(R,c,Z,[(0,-.95,0)],2.2,np.array([1.,.72,.40])*1.2*fg))
    # los 33 trazos salen de la gota, giran y se clavan en el anillo
    for m,k in C['e']['marcas']:
        an=k/33*TAU; n=(k-1)%33; c_=COL[n if k else 32]; t0=TR+.02+.018*((k*7)%33); t1=TE-.45+.0135*k; v=cl((t-t0)/(t1-t0))
        if t<=t0: continue
        e_=.86; R1=1.22*e_
        def en(v):
            q=sua(0,1,v,2.4); r_=mix(.05+2.5*math.sin(min(1,v*1.25)*math.pi*.62)**1.1,R1,q); b=an+(1-q)*(5.2+.9*math.sin(k*2.1)); y0=mix(-.95,CEN[1],sal(0,.55,v,2.2)); return np.array([math.sin(b)*r_,y0+math.cos(b)*r_*mix(.62,1.,q),math.sin(b*1.7+k)*1.5*(1-q)])
        if v<1:
            uu=np.linspace(0,1,22); P=np.array([en(max(0,v-.17*x)) for x in uu]); I=1.; fx.append(lambda w_,R,c,Z,P=P,c_=c_:(w_.cinta(R,c,Z,P,.075*(1-uu)+.006,(c_*1.1)[None]*((1-uu)**1.4)[:,None]),w_.cinta(R,c,Z,P,.020*(1-uu)+.002,(mix(c_,(1,1,1),.55)*6)[None]*((1-uu)**1.1)[:,None]),w_.chispa(R,c,Z,P[:1],.13,c_*1.6)))
            if k%3==0: w.puntos.append((P[0]+[0,0,.3],2.2,c_*.30))
        else:
            ms.append(m.mover(e=e_*(1+.35*math.exp(-(t-t1)*9)),p=CEN)); fl=math.exp(-(t-t1)*5.); p=CEN+np.array([math.sin(an),math.cos(an),0])*R1; 
            if fl>.02: fx.append(lambda w_,R,c,Z,p=p,fl=fl,c_=c_:(w_.chispa(R,c,Z,[p+[0,0,.1]],.30,mix(c_,np.array([1.,.8,.5]),.4)*2.4*fl),))
    ka=ss(TE-.30,TE+.05,t)
    if ka>0: rz=(1-ka)*1.6; ms+=[m.mover(R=rot('y',rz*1.5),e=.86*(1+.5*(1-ka)),p=CEN+[0,0,2.5*(1-ka)]) for m in C['e']['aro']]
    kp=ent(TE-.02,TE+.36,t,2.0)
    if kp>0: ms+=[m.mover(e=.86,p=CEN+[0,2.8*(1-kp),1.4*(1-kp)],R=rot('y',(1-kp)*4.2)) for m in C['e']['pluma']]
    if t>TE+.34: ms+=[m.mover(e=.86,p=CEN) for m in C['e']['grieta']+C['e']['ojo']]; fe=math.exp(-(t-TE-.36)*5); fx.append(lambda w_,R,c,Z:(w_.chispa(R,c,Z,[CEN+[0,.09,.15]],.40+.3*fe,np.array([.35,.6,1.1])*(1+4*fe)),w_.chispa(R,c,Z,[CEN+[0,.09,.15]],1.6,np.array([.6,.75,1.2])*.7*fe)))
    # el nombre: las mitades llegan por lados opuestos y chocan en la rasgadura
    kn=ent(TI-.42,TI,t,2.6)
    if kn>0:
        for m,c_,ar,k in C['p']: s_=1 if ar else -1; ms.append(m.mover(p=c_+[s_*7.5*(1-kn),-.62+s_*.10*(1-kn),.6*(1-kn)]))
        if t<TI: fx.append(lambda w_,R,c,Z:[w_.cinta(R,c,Z,np.array([[s_*(7.5*(1-kn)-3.6),y,.1],[s_*(7.5*(1-kn)+9),y,.1]]),.05,np.array([[1.,.62,.26],[0,0,0]])*1.6*kn) for s_ in(1,-1) for y in(-.62+s_*.22,-.62+s_*.36)])
    if t>=TI:
        ms+=[m.mover(p=(0,-.62,-.05)) for m in C['gr']]; X=C['L']-[3.885,.5]+[0,-.62]; br=L3.brillos(w,X,1.+2.4*f); w.puntos=list(w.puntos)+[((0,.2,2.6),7.,np.array([1.,.72,.42])*3.2*f)]; fx.append(br); q=Q[:300]; a2=q[:,0]*TAU
        def h(w_,R,c,Z):
            r_=(.4+5.4*q[:,1])*(1-np.exp(-u*2.2))+.12*u; P=np.stack([np.cos(a2)*r_*1.4,-.1+np.sin(a2)*r_*.60+.10*u*(q[:,2]-.3),(q[:,3]-.4)*2.8*(1-np.exp(-u*2))],1); w_.chispa(R,c,Z,P,.008+.014*q[:,4],np.stack([1+0*a2,.55+.2*q[:,3],.20+.3*q[:,2]],1)*(6*np.exp(-u*(.35+.7*q[:,2]))*(.5+.5*np.sin(t*(3+4*q[:,3])+a2*9)))[:,None])
            if f>.01: w_.chispa(R,c,Z,[(0,-.1,.3)],5.2,np.array([1.,.66,.34])*1.5*f); b=np.linspace(0,TAU,110); rr=.6+10*u; w_.cinta(R,c,Z,np.stack([np.cos(b)*rr,-.3+np.sin(b)*rr*.5,0*b-.3],1),.07*(1-min(1,u))+.004,(np.array([1.,.72,.42])*.9*f)[None])
        fx.append(h); ks=ss(TI+.55,TI+1.15,t)
        if ks>0: ms+=[m.mover(p=(0,-.10*(1-ks),0),e=(1,1,1)) for m in C['sub']] if ks>.5 else []; fx.append(lambda w_,R,c,Z:w_.chispa(R,c,Z,np.stack([np.linspace(-3,3,24)*ks,np.full(24,-1.52),0*np.linspace(0,1,24)+.1],1),.16,np.array([1.,.66,.32])*.9*math.exp(-((ks-.55)/.25)**2)))
    im=w.render(ms,cam,lambda w_,R,c,Z:[g(w_,R,c,Z) for g in fx],sem=int(t*FPS))
    if t<2.85: a_=ss(.95,1.65,t); b_=ss(1.45,1.9,t); k_=1-ss(2.35,2.75,t); T_=texto_img(W,H,a_,b_).astype(np.float32)/255*k_; gl=cv2.GaussianBlur(T_,(0,0),H*.012)*.55; m_=np.clip(T_+gl,0,1)[...,None]; im=(im*(1-m_)+np.array([205,226,255],np.float32)*m_).astype(np.uint8)
    return im
def filma(sal,W=1920,H=1080,t0=0,t1=DUR):
    w=mundo(W,H); tmp=sal[:-4]+'.tmp.mp4'; p=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r',str(FPS),'-i','-','-c:v','libx264','-preset','veryfast','-crf','14','-pix_fmt','yuv420p','-colorspace','bt709','-color_primaries','bt709','-color_trc','bt709','-threads','2',tmp],stdin=subprocess.PIPE)
    for i in range(int(t0*FPS),int(t1*FPS)): p.stdin.write(cuadro(w,i/FPS).tobytes())
    p.stdin.close(); p.wait(); os.replace(tmp,sal); print('listo',sal)
if __name__=='__main__':
    if sys.argv[1]=='ver':
        w=mundo(960,540); F_=[cuadro(w,float(x)) for x in sys.argv[2:]]; n=3
        while len(F_)%n: F_.append(np.zeros_like(F_[0]))
        guarda('/tmp/ini.jpg',np.concatenate([np.concatenate(F_[i:i+n],1) for i in range(0,len(F_),n)],0),86)
    else: filma(sys.argv[1])
