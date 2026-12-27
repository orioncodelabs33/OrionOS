package arcanum;
import static arcanum.Datos.*;
/** Reglas de la pelea 2.0, sin dibujar nada. 60 pasos por segundo; con las mismas entradas da siempre el mismo resultado.
 *  Lo comun esta aca (golpes, guardia, esquive, aire, vida gris, choques); lo propio de cada hechizo, en Artes. */
public final class Pelea {
    public static final int LIBRE=0,GOLPE=1,FUERTE=2,MAGIA=3,GUARDIA=4,ESQUIVE=5,AIRE=6,HERIDO=7,TUMBADO=8,TRABADO=9,SELLO=10,KO=11,UNICO=12;
    public static final int B_GOLPE=1,B_FUERTE=2,B_GUARDIA=4,B_ESQUIVE=8,B_UNICO=16,B_H1=32,B_H2=64,B_H3=128,B_SELLO=256,B_FORMA=512,B_RASGA=1024; public static final int PELIGRO=20;
    public static final float RADIO=9f, PASO=1f/60f; public static final int RONDA=60*75,FORMA_T=840,MUNDO_T=540; /** ritmo de la pelea: cuanto quita cada golpe */ public static float RITMO=.60f,SELLO_K=.90f;
    static final int D_GOLPE=0,D_MAGIA=1,D_SELLO=3,D_EXTRA=4;
    /** lo que paso en este paso, para que la vista lo muestre: tipo, mago, x, z, cuanto */
    public static final int V_CHOCA=1,V_PERFECTA=2,V_ESTRELLA=3,V_SOLA=4,V_ATRAPA=5,V_SEGUNDA=6,V_MUNDO=7,V_MUNDOFIN=8,V_SUELTA=9,V_ROMPE=10,V_ESTALLA=11,V_ECO=12,V_FRENA=13,V_CRITICO=14,V_HIELO=15,V_GUARDA=16,V_REVIVE=17,V_CAE=18,V_PEGA=19,V_CURA=20,V_PULSO=21,V_DADO=22,V_TRAGA=23,V_FALLA=24,V_UNICO=25; /** OneShot: cuadros de carga minima y llena, y daño */ public static final int U_MIN=20,U_LLENA=52,U_AVISO=9; public static float U_D=19;
    public final int[] evT=new int[48],evI=new int[48],evD=new int[48]; public final float[] evX=new float[48],evZ=new float[48],evK=new float[48]; public int nev;
    void ev(int tipo,int i,int id,float x,float z,float k){ if(nev<48){evT[nev]=tipo;evI[nev]=i;evD[nev]=id;evX[nev]=x;evZ[nev]=z;evK[nev++]=k;} }
    public static final class Mando { public float x,z,trazo=.7f; public int b; /** GOLPE sostenido: hace el combo entero y lo cierra con el fuerte */ public boolean auto; public void limpia(){x=z=0;b=0;auto=false;} }
    public static final class Mago {
        public int n,est,t,dur,combo,mag=-1,inm,forma,combEnc; public float x,y,z,vy,ix,iz,dx,dz,vida,gris,tinta; public boolean pego,formaUsada,revivio,perf,choco,estrella; /** ajuste de los magos propios */ public float kd=1,kv=1;
        /** cd: espera de cada hechizo. seg: pasos que quedan para apretarlo de nuevo. ids: de quien es (mago*10+lugar) */
        public final int[] cd=new int[3],seg=new int[3],ids=new int[3],xx=new int[3]; public int[] copia; public final float[][] hz=new float[3][]; public int bas,bAnt; public float px,pz;
        /** OneShot: cuanto lleno (0 a 100), fase (0 carga, 1 se desliza, 2 fallo) y direccion */ public float unico,uk,uvx,uvz,ual; public int uf,usoU,toqueU;
        // lo que le pasa
        public int lento,quema,ciega,sella,veneno,niebla,armadura,oculto,visto,tapado,invertido,frena,para,mojado,marca,corteza,prisa,escudo,escId=-1,escH,buff,bono,burbuja,hundida,grisT,sinGris,cdEsq,cdGua,quieto,revT,duraCae=26,efT; public float anillo,guarda,esc,vxE,vzE;
        // lo propio de cada magia
        public int hilos,esporas,recib,dados,racha,color,carta,forja,huesos=3,huesoT,lobaT,ultTipo=-1,estrellas=3,estT,placas,frio,frioT,agujas,soles=1,solT,nivel=1,carga,cargaT,cadena,cadenaT,solaT,tn; public float temp,sueno,x0,z0,x1,z1; public final float[] tx=new float[5],tz=new float[5];
        final float[] hv=new float[120],hx=new float[120],hzz=new float[120]; int hi;
        // cuentas para medir
        public int golpes,magias,sellos,paradas,esquivas,perfectas,choques,alzadas; public float hizo; public final int[] usos=new int[4]; public final float[] hizoH=new float[7];
        public boolean libre(){return est==LIBRE||est==GUARDIA;}
        public boolean ocupado(){return est==GOLPE||est==FUERTE||est==MAGIA||est==SELLO;}
        public boolean sufre(){return est==HERIDO||est==TUMBADO||est==TRABADO||est==AIRE;}
    }
    /** algo suelto en la arena. id = hechizo que lo hizo; est y val dependen de el */
    public static final class Cosa { public boolean viva; public int tipo,de,h,id,t,dur,ef,efd,ex,espera,est,val,vida,t1; public float x,y,z,vx,vz,dano,ra,f1,f2,f3; public boolean pego; }
    public static final int NC=80; public final Mago[] m={new Mago(),new Mago()}; public final Cosa[] c=new Cosa[NC]; public int t,gano=-1,rota,rompio=-1; public float rasga,radio=RADIO; public boolean sinPeligroMortal=true; long s;
    /** mundo propio: de que mago, quien lo abrio, pasos desde que empezo y cuanto dura */ public int dom,domI,domT,domD,domV; int domC; public int oscuro,oscuroDe,agua; final float[] ecoD=new float[12]; final int[] ecoT=new int[12],ecoDe=new int[12]; int cual=-1;
    public Pelea(){for(int i=0;i<c.length;i++)c[i]=new Cosa();}
    float azar(){ s^=s<<13; s^=s>>>7; s^=s<<17; return (s>>>40)/16777216f; }
    public void empieza(int a,int b,long semilla,int[] ca,int[] cb){
        s=semilla*0x9E3779B97F4A7C15L^0x5DEECE66DL; if(s==0)s=77; for(int i=0;i<4;i++)azar(); t=0; gano=-1; rasga=0; rota=0; rompio=-1; radio=RADIO; dom=domT=domD=domC=oscuro=agua=nev=0; for(Cosa q:c)q.viva=false; for(int i=0;i<12;i++)ecoT[i]=0; int[] n={a,b}; int[][] cc={ca,cb};
        for(int i=0;i<2;i++){ Mago g=m[i]=new Mago(); g.n=g.bas=n[i]; g.x=i==0?-3f:3f; g.dx=i==0?1:-1; g.vida=100; g.unico=30; g.tinta=n[i]==31?25:40; g.copia=cc[i]; g.carta=(int)(azar()*4); for(int k=0;k<3;k++){ int w=cc[i]!=null?cc[i][k]:(n[i]-1)*3+k,q=w/3+1; g.hz[k]=H[q][w%3]; g.xx[k]=X[q][w%3]; g.ids[k]=q*10+w%3; } for(int k=0;k<120;k++){g.hv[k]=g.vida;g.hx[k]=g.x;} }
    }
    public static float dist(Mago a,Mago b){float x=a.x-b.x,z=a.z-b.z;return (float)Math.sqrt(x*x+z*z);}
    static float raiz(float x){return (float)Math.sqrt(x);}
    float kD(Mago g){ float k=(.86f+.047f*ST[g.n][0])*AJ_D[g.n]*g.kd; if(g.n==18)k*=.96f; if(g.forma>0){int f=FORMA[g.n]; if(f==F_FILO)k*=1.28f; if(f==F_FUEGO)k*=1.16f; if(f==F_DOBLE)k*=1.22f; if(f==F_ANCLA)k*=1.08f;} if(g.n==20&&g.color==0)k*=1.12f; if(g.n==8||g.n==28)k*=1+g.temp*.0028f; if(g.revT>0)k*=1.3f; if(oscuro>0&&m[oscuroDe]==g)k*=1.16f; if(dom>0&&m[domI]==g)k*=Artes.fuerzaMundo(dom); return k; }
    float kR(Mago g){ float k=(1.10f-.034f*ST[g.n][3])/(AJ_V[g.n]*g.kv); k*=1-.10f*g.placas; if(g.corteza>0)k*=.62f; if(g.forma>0&&FORMA[g.n]==F_ANCLA)k*=.72f; if(g.n==20&&g.color==2)k*=.86f; if(g.mojado>0&&m[g==m[0]?1:0].n==11)k*=1.12f; return k; }
    boolean armado(Mago v){ return v.armadura>0||(v.est==UNICO&&v.uf==1)||(v.forma>0&&FORMA[v.n]==F_ANCLA)||(v.est==MAGIA&&v.mag>=0&&(v.xx[v.mag]&X_ARMADURA)!=0); }
    boolean vuela(Mago v){ return v.forma>0&&(v.n==19||v.n==5)||dom==33; }
    // ---- a donde va lo que lanza: si el rival esta escondido, va a donde mira
    float ux,uz,ud; void apunta(int i){ Mago g=m[i],v=m[1-i]; float d=dist(g,v); if(v.oculto>0&&d>1.7f){ float a=(azar()-.5f)*.7f,cs=(float)Math.cos(a),sn=(float)Math.sin(a); ux=g.dx*cs-g.dz*sn;uz=g.dx*sn+g.dz*cs;ud=2.5f+azar()*4; } else { ux=(v.x-g.x)/(d+1e-4f);uz=(v.z-g.z)/(d+1e-4f);ud=d; if(d<.01f){ux=g.dx;uz=g.dz;} } }
    void perfecta(int i){ Mago v=m[i],a=m[1-i]; if(v.perf||v.t>12)return; v.perf=true; v.perfectas++; v.tinta=Math.min(100,v.tinta+14); v.bono=90; a.frena=Math.max(a.frena,42); rasga=Math.min(100,rasga+6); ev(V_PERFECTA,i,0,v.x,v.z,1); }
    /** devuelve true si el golpe entro */
    boolean pega(int ia,float dano,int tipo,int ef,int efd,int ex,float px,float pz){
        Mago a=m[ia],v=m[1-ia]; int iv=1-ia; if(v.est==KO||gano>=0)return false; if(v.inm>0&&tipo!=D_EXTRA){ if(v.est==ESQUIVE)perfecta(iv); return false; }
        if(tipo!=D_SELLO&&tipo!=D_EXTRA){ if(v.niebla>0)return false; if(tipo==D_MAGIA&&(v.tapado>0&&azar()<.45f||v.oculto>0&&azar()<.40f)){ev(V_FALLA,iv,0,v.x,v.z,1);return false;} if(v.forma>0&&FORMA[v.n]==F_ETEREO&&azar()<.36f||dom==12&&domI==iv&&azar()<.45f){ev(V_FALLA,iv,0,v.x,v.z,1);return false;} }
        dano*=kD(a); boolean magia=tipo==D_MAGIA; if(magia&&v.n==31&&dist(a,v)<3.2f){v.tinta=Math.min(100,v.tinta+dano*.9f);dano*=.58f;}
        if(v.para>0&&tipo!=D_SELLO){ v.combEnc++; dano*=Math.max(.35f,1-.09f*(v.combEnc-1)); v.guarda+=dano; if(tipo==D_GOLPE)a.tinta=Math.min(100,a.tinta+5); ev(V_GUARDA,iv,0,v.x,v.z,dano); return true; }
        if(tipo!=D_SELLO){ dano=Artes.protege(this,ia,dano,tipo,ex); if(dano<=0)return false; }
        boolean arm=armado(v); if(v.est==UNICO&&v.uf==0&&!arm&&(ex&X_LEVE)==0)v.unico=58;
        if(v.est==GUARDIA){ if((ex&X_ROMPE)!=0){ v.est=HERIDO;v.t=0;v.dur=34;v.cdGua=0;dano*=.85f;ev(V_ROMPE,iv,0,v.x,v.z,1); }
            else { int ven=v.n==6?12:7; if(v.t<=ven&&tipo!=D_SELLO){ v.paradas++; v.tinta=Math.min(100,v.tinta+12); if(tipo==D_GOLPE){a.est=HERIDO;a.t=0;a.dur=30;} v.bono=60; rasga=Math.min(100,rasga+5); return false; }
                if(tipo==D_GOLPE){dano*=.13f; if(v.n==10)a.lento=Math.max(a.lento,60);} else dano*=tipo==D_SELLO?.60f:(ex&X_BAJO)!=0?.62f:.32f; if(v.n==28){v.temp=Math.min(100,v.temp+16);} dana(ia,iv,dano,tipo); v.cdGua+=tipo==D_GOLPE?6:12; if(v.cdGua>74&&gano<0){v.est=HERIDO;v.t=0;v.dur=36;v.cdGua=0;ev(V_ROMPE,iv,0,v.x,v.z,1);} return false; } }
        // pasivas del que recibe
        if(tipo!=D_SELLO&&tipo!=D_EXTRA){ if(v.n==2&&++v.recib>=4){v.recib=0;ev(V_FRENA,iv,2,v.x,v.z,1);return false;} if(v.n==22){ if(v.ultTipo==tipo)dano*=.88f; v.ultTipo=tipo; } }
        if(a.bono>0&&tipo!=D_EXTRA){dano*=1.30f;a.bono=0;ev(V_CRITICO,iv,0,v.x,v.z,dano);} if(a.oculto>0&&tipo!=D_EXTRA)dano*=1.26f;
        dano=Artes.pasivas(this,ia,dano,tipo); if(dano<=0||gano>=0)return false;
        if(v.est==TUMBADO)dano*=.45f; v.combEnc++; dano*=Math.max(.35f,1-.085f*(v.combEnc-1)); if(v.burbuja>0){v.burbuja=0;dano+=4;ef=E_ALZA;v.est=HERIDO;} dana(ia,iv,dano,tipo); if(tipo==D_GOLPE)a.golpes++; else if(magia)a.magias++; v.tinta=Math.min(100,v.tinta+2.5f); ev(V_PEGA,iv,cual,v.x,v.z,dano);
        if(a.forma>0&&FORMA[a.n]==F_ECO&&tipo!=D_EXTRA)eco(ia,dano*.34f,26); Artes.ecoMundo(this,ia,dano,tipo); if(v.est==KO)return true;
        if(ef!=0)estado(ia,ef,efd); if(arm&&tipo!=D_SELLO)return true; boolean fin=v.combEnc>=11; float fu=1;
        if(v.est==AIRE){ if(ef==E_TUMBA||fin||tipo==D_SELLO){v.vy=-13;v.estrella=true;v.duraCae=fin?44:34;} else {v.vy=Math.max(v.vy,ef==E_ALZA?4.6f:3.0f-.12f*v.combEnc);v.t=0;} if(ef==E_EMPUJA)empuja(v,a,efd/10f); return true; }
        if(tipo==D_EXTRA&&ef==0)return true;
        if(ef==E_ALZA&&!fin)alza(v,5.6f); else if(ef==E_TUMBA||fin||tipo==D_SELLO)cae(v,fin?44:Math.max(34,efd)); else if(ef==E_HIELO||ef==E_ATA||ef==E_ATURDE)traba(v,efd,ef); else if((ex&X_LEVE)==0&&(v.est!=TUMBADO&&v.est!=TRABADO||ef==0&&v.est==TRABADO)){v.est=HERIDO;v.t=0;v.dur=tipo==D_GOLPE?17:20;v.mag=-1;v.hundida=0;}
        if(ef==E_EMPUJA){ empuja(v,a,Math.max(2.4f,efd/10f)); if(v.est==HERIDO)v.dur=24; } if(ef==E_ATRAE)empuja(v,a,-Math.min(4.6f,Math.max(0,dist(a,v)-1.3f))); if(ef==E_ATRAS){ float d=dist(a,v),x=(v.x-a.x)/(d+1e-3f),z=(v.z-a.z)/(d+1e-3f); a.x=v.x+x*.95f;a.z=v.z+z*.95f;borde(a);a.dx=-x;a.dz=-z; } return true;
    }
    /** lo que deja un golpe ademas del daño */
    void estado(int ia,int ef,int efd){ Mago a=m[ia],v=m[1-ia]; switch(ef){ case E_LENTO:v.lento=Math.max(v.lento,Math.max(40,efd));break; case E_QUEMA:v.quema=Math.max(v.quema,Math.max(70,efd));break; case E_CIEGA:v.ciega=Math.max(v.ciega,Math.max(50,efd));break; case E_SELLA:v.sella=Math.max(v.sella,efd);break; case E_VENENO:v.veneno=Math.max(v.veneno,efd);break; case E_ROBA:{float q=Math.min(efd,v.tinta);v.tinta-=q;a.tinta=Math.min(100,a.tinta+q);break;} case E_HILO:a.hilos=Math.min(6,a.hilos+1);break; case E_FRIO:enfria(ia,1);break; case E_ESPORA:v.esporas++;if(v.esporas>=5){v.esporas=0;v.veneno=Math.max(v.veneno,220);}break; case E_SUENO:duerme(ia,efd>1?efd:14);break; case E_COLOR:color(ia);break; case E_ECO:eco(ia,2.4f*kD(a),15);break; default: } }
    void color(int ia){ Mago a=m[ia],v=m[1-ia]; if(a.color==0)v.quema=Math.max(v.quema,80); else if(a.color==1)a.tinta=Math.min(100,a.tinta+4); else v.lento=Math.max(v.lento,50); }
    void enfria(int ia,int k){ Mago v=m[1-ia]; if(v.est==TRABADO||v.inm>0)return; v.frio+=k; v.frioT=0; if(v.frio>=5){v.frio=0;traba(v,58,E_HIELO);ev(V_HIELO,1-ia,0,v.x,v.z,1);} }
    void duerme(int ia,float k){ Mago v=m[1-ia]; v.sueno+=k; if(v.sueno>=100){v.sueno=0;if(v.est!=AIRE)traba(v,66,E_SUENO);} }
    void eco(int ia,float d,int en){ if(d<=.05f)return; for(int k=0;k<12;k++)if(ecoT[k]<=0){ecoT[k]=en;ecoD[k]=d;ecoDe[k]=ia;return;} }
    void dana(int ia,int iv,float d,int tipo){ Mago a=m[ia],v=m[iv]; if(d<=0||v.est==KO)return; d*=kR(v)*(tipo==D_SELLO?SELLO_K:RITMO); float cu=Math.min(a.gris,d*.30f); if(cu>0&&tipo!=D_EXTRA){a.vida=Math.min(100,a.vida+cu);a.gris-=cu;}
        v.vida-=d; v.grisT=0; if(tipo!=D_SELLO&&a.n!=32&&v.sinGris==0)v.gris=Math.min(100-Math.max(0,v.vida),v.gris+d*.42f); a.hizo+=d; a.hizoH[cual<0?cual==-2?4:cual==-3?5:3:Math.min(2,cual)]+=d; if(cual!=-3){a.unico=Math.min(100,a.unico+d*.95f);v.unico=Math.min(100,v.unico+d*.55f);} if(tipo!=D_SELLO&&dom==0){ a.anillo=Math.min(33,a.anillo+d*.36f); v.anillo=Math.min(33,v.anillo+d*.26f); } if(a.n==27&&tipo!=D_EXTRA)a.vida=Math.min(100,a.vida+d*.16f); if(v.n==15&&d>5)v.lobaT=-200; if(v.n==8)v.temp=Math.min(100,v.temp+d*1.2f);
        if(v.vida<=0){ if(v.n==26&&!v.revivio){v.revivio=true;v.vida=1;v.revT=240;v.inm=30;ev(V_REVIVE,iv,0,v.x,v.z,1);return;} if(v.revT>0){v.vida=1;return;} v.vida=0;v.gris=0;v.est=KO;v.t=0; gano=ia; } }
    void cae(Mago v,int d){ if(v.est==TUMBADO||v.est==KO)return; if(v.y>.35f){v.est=AIRE;v.vy=Math.min(v.vy,-6);v.duraCae=d;v.mag=-1;v.escudo=0;return;} v.est=TUMBADO;v.t=0;v.dur=d;v.mag=-1;v.escudo=0;v.hundida=0;v.burbuja=0; }
    void alza(Mago v,float vy){ if(armado(v)||v.est==KO||v.est==TUMBADO)return; v.est=AIRE;v.t=0;v.dur=999;v.mag=-1;v.escudo=0;v.hundida=0;v.burbuja=0;v.vy=Math.max(2.4f,vy*(1-.05f*v.combEnc));if(v.y<.05f)v.y=.05f;v.duraCae=24;v.estrella=false; }
    void traba(Mago v,int d,int ef){ if(armado(v)||v.est==TUMBADO||v.est==AIRE||v.est==KO||v.inm>0)return; if(v.est==TRABADO&&v.combEnc>4){cae(v,34);return;} v.est=TRABADO;v.t=0;v.dur=d;v.mag=-1;v.escudo=0;v.efT=ef;v.hundida=0;v.burbuja=0; }
    /** empujon: corre al que lo recibe esa distancia, en unos cuadros. Negativo = atrae */
    void empuja(Mago v,Mago a,float d){ float x=v.x-a.x,z=v.z-a.z,l=raiz(x*x+z*z)+1e-4f; tira(v,x/l,z/l,d); }
    void tira(Mago v,float x,float z,float d){ if(v.forma>0&&FORMA[v.n]==F_ANCLA)d*=.3f; v.ix=x*d*.13f; v.iz=z*d*.13f; }
    void choca(int i,float sp){ Mago g=m[i]; if(g.choco)return; g.choco=true; m[1-i].choques++; int c0=cual; cual=-1; dana(1-i,i,5.6f*kD(m[1-i]),D_EXTRA); cual=c0; if(gano>=0)return; if(g.est!=AIRE&&g.est!=TUMBADO){g.est=HERIDO;g.t=0;g.dur=34;} else if(g.est==AIRE)g.vy=Math.max(g.vy,2.5f); ev(V_CHOCA,i,0,g.x,g.z,sp); rasga=Math.min(100,rasga+5); }
    void borde(Mago g){ float r=raiz(g.x*g.x+g.z*g.z); if(r>radio){g.x*=radio/r;g.z*=radio/r;} }
    /** nace algo del hechizo h del mago i */
    Cosa pon(int tipo,int i,int h,float x,float z,float vx,float vz){ Mago g=m[i]; Cosa k=libre(); if(k==null)return basura; k.viva=true;k.tipo=tipo;k.de=i;k.h=h;k.x=x;k.y=0;k.z=z;k.vx=vx;k.vz=vz;k.t=0;k.t1=0;k.est=0;k.val=0;k.vida=0;k.espera=0;k.f1=k.f2=k.f3=0;k.pego=false; if(h>=0){float[] q=g.hz[h];k.id=g.ids[h];k.dano=q[1];k.ra=q[6];k.dur=(int)q[8];k.ef=(int)q[10];k.efd=(int)q[11];k.ex=g.xx[h];} else {k.id=g.bas*10+9;k.dano=5;k.ra=.36f;k.dur=20;k.ef=0;k.efd=0;k.ex=0;} return k; }
    private final Cosa basura=new Cosa(); private Cosa libre(){ for(Cosa k:c)if(!k.viva)return k; return null; }
    /** algo de la arena que cae en un lugar y no es de nadie; h dice que dibujar */
    public Cosa peligro(int h,float x,float z,float ra,float dano,int dur,int ef,int efd){ Cosa k=libre(); if(k==null)return null; k.viva=true;k.tipo=PELIGRO;k.de=2;k.h=h;k.id=0;k.t=0;k.x=x;k.y=0;k.z=z;k.vx=k.vz=0;k.dano=dano;k.ra=ra;k.dur=dur;k.ef=ef;k.efd=efd;k.ex=0;k.espera=0;k.est=0;k.pego=false;return k; }
    public boolean puede(int i,int h){ Mago g=m[i]; if(g.cd[h]>0||g.sella>0||g.hundida>0||g.hz[h][0]==COPIA)return false; return g.tinta>=costo(g,h); }
    public boolean segunda(int i,int h){ return m[i].seg[h]>0; }
    public float costo(Mago g,int h){ float k=g.hz[h][2]; if(g.n==33&&g.estrellas>0)k-=5; if(g.forma>0&&(FORMA[g.n]==F_TIRADOR||g.n==18||g.n==30))k*=.55f; if(dom>0&&m[domI]==g)k*=.7f; return k; }
    public int aviso(Mago g,int h){ return (int)(g.hz[h][3]*(g.n==30?.9f:1)*(g.forma>0&&FORMA[g.n]==F_VELOZ?.75f:1)); }
    int dura(Mago g,int h){ return aviso(g,h)+(int)(g.hz[h][4]*(g.forma>0&&FORMA[g.n]==F_VELOZ&&(g.xx[h]&X_CANAL)==0?.75f:1)); }
    /** termina el aviso: sale el hechizo */
    void lanza(int i){ Mago g=m[i],v=m[1-i]; int h=g.mag; cual=h; g.usos[h]++; if(g.oculto>0&&g.hz[h][0]!=ZONA&&g.hz[h][0]!=TELE)g.visto=26; if(g.n==18)g.bas=g.ids[h]/10; apunta(i); if(Artes.lanza(this,i,h))return; float[] q=g.hz[h]; int tp=(int)q[0],ex=g.xx[h],ef=(int)q[10],efd=(int)q[11]; float d=ud,ux=this.ux,uz=this.uz,da=q[1];
        switch(tp){
            case PROY: case AGARRA:{ int n=(int)q[9]; for(int k=0;k<n;k++){ float a=n==1?0:(k-(n-1)*.5f)*((ex&X_ABANICO)!=0?.16f:.42f),cs=(float)Math.cos(a),sn=(float)Math.sin(a); pon(tp,i,h,g.x+ux*.7f,g.z+uz*.7f,(ux*cs-uz*sn)*q[7],(ux*sn+uz*cs)*q[7]); } break; }
            case LINEA: if(enLinea(g,v,g.dx,g.dz,q[5],q[6]))pega(i,da,D_MAGIA,ef,efd,ex,g.x,g.z); break;
            case PISO: pon(PISO,i,h,d<=q[5]?g.x+ux*d:g.x+ux*q[5],d<=q[5]?g.z+uz*d:g.z+uz*q[5],0,0); break;
            case EMBISTE: g.pego=false; break;
            case ONDA: if(dist(g,v)<q[6]+.4f)pega(i,da,D_MAGIA,ef,efd,ex,g.x,g.z); break;
            case ZONA:{ float k=Math.min(d,q[5]); pon(ZONA,i,h,g.x+ux*k,g.z+uz*k,0,0); break; }
            case TRAMPA: trampa(i,h,Math.min(Math.max(0,d-1.2f),q[5])); break;
            case TELE: g.inm=Math.max(g.inm,12); if((ex&X_ATRAS)!=0&&d<11){g.x=v.x+ux*1.25f;g.z=v.z+uz*1.25f;} else {float s_=azar()<.5f?1:-1;g.x+=-uz*q[5]*s_;g.z+=ux*q[5]*s_;} borde(g); break;
            case CURA: g.vida=Math.min(100,g.vida+da); ev(V_CURA,i,0,g.x,g.z,da); break;
            case REBOBINA:{ int k=(g.hi+1)%120; float a=g.hv[k]; g.vida=Math.max(g.vida,Math.min(100,a)); g.x=g.hx[k]; g.z=g.hzz[k]; g.lento=g.quema=g.veneno=g.frio=0; g.inm=14; break; }
            default: } }
    /** deja una trampa a k metros; si ya hay demasiadas, se va la mas vieja */
    Cosa trampa(int i,int h,float k){ Mago g=m[i]; int id=g.ids[h],n=0,tope=(int)g.hz[h][9]; Cosa vieja=null; for(Cosa o:c)if(o.viva&&o.de==i&&o.id==id&&(o.tipo==TRAMPA||o.tipo==MURO)){n++;if(vieja==null||o.t>vieja.t)vieja=o;} if(n>=tope&&vieja!=null)vieja.viva=false; return pon(TRAMPA,i,h,g.x+ux*k,g.z+uz*k,0,0); }
    static boolean enLinea(Mago g,Mago v,float dx,float dz,float al,float ra){ float px=v.x-g.x,pz=v.z-g.z,ay=px*dx+pz*dz,la=Math.abs(px*dz-pz*dx); return ay>-.3f&&ay<al+.35f&&la<ra+.42f; }
    /** distancia de un punto a un segmento */
    static float aRecta(float px,float pz,float ax,float az,float bx,float bz){ float dx=bx-ax,dz=bz-az,l=dx*dx+dz*dz+1e-5f,k=((px-ax)*dx+(pz-az)*dz)/l; if(k<0)k=0;if(k>1)k=1; float x=ax+dx*k-px,z=az+dz*k-pz; return raiz(x*x+z*z); }
    /** un sesentavo de segundo */
    public void paso(Mando a,Mando b){
        nev=0; if(gano>=0)return; t++; if(rota>0)rota--; if(oscuro>0)oscuro--; if(agua>0)agua--; if((t&1)==0){accion(0,a);if(gano<0)accion(1,b);}else{accion(1,b);if(gano<0)accion(0,a);} if(gano>=0)return;
        for(int k=0;k<12;k++)if(ecoT[k]>0&&--ecoT[k]==0){ int e=ecoDe[k]; Mago v=m[1-e]; cual=-1; dana(e,1-e,ecoD[k],D_EXTRA); ev(V_ECO,1-e,0,v.x,v.z,ecoD[k]); if(gano>=0)return; }
        cosas(); if(gano>=0)return; if(dom>0){ domT++; cual=-2; Artes.mundo(this); if(gano>=0)return; if(domT>=domD){ev(V_MUNDOFIN,domI,dom,0,0,1);dom=0;} } cual=-1; separa();
        if(t>=RONDA&&dom==0){ float d=m[0].vida-m[1].vida; gano=Math.abs(d)<.01f?(azar()<.5f?0:1):d>0?0:1; }
    }
    /** abre el mundo propio de un mago: la pelea sigue adentro unos segundos, con su regla */
    void abre(int i,int n){ dom=n; domI=i; domT=0; domD=n==33?620:MUNDO_T; for(Cosa o:c)if(o.viva&&(o.tipo==PELIGRO||o.de==1-i&&o.tipo!=INVOCA))o.viva=false; ev(V_MUNDO,i,n,0,0,1); Artes.entra(this,i,n); }
    void separa(){ Mago a=m[0],b=m[1]; float d=dist(a,b); if(d<.8f&&a.est!=ESQUIVE&&b.est!=ESQUIVE&&a.hundida==0&&b.hundida==0&&a.niebla==0&&b.niebla==0&&Math.abs(a.y-b.y)<1.2f){float x=(b.x-a.x)/(d+1e-3f),z=(b.z-a.z)/(d+1e-3f);if(d<1e-3f){x=1;z=0;}float k=(.8f-d)*.5f;a.x-=x*k;a.z-=z*k;b.x+=x*k;b.z+=z*k;borde(a);borde(b);}
        for(Cosa o:c)if(o.viva&&o.tipo==MURO)for(int i=0;i<2;i++){ Mago g=m[i]; if(g.y>1.2f||g.hundida>0||g.niebla>0)continue; float x=g.x-o.x,z=g.z-o.z,e=raiz(x*x+z*z),r=o.ra+.38f; if(e<r){ if(e<.01f){x=1;z=0;e=1;} float sp=raiz(g.ix*g.ix+g.iz*g.iz); if(sp>.075f&&g.sufre()&&o.t>6){choca(i,sp);o.viva=false;ev(V_ESTALLA,o.de,o.id,o.x,o.z,1);if(gano>=0)return;} else {g.x=o.x+x/e*r;g.z=o.z+z/e*r;borde(g);} } } }
    private void relojes(int i){ Mago g=m[i],v=m[1-i]; int f=g.forma>0?FORMA[g.n]:-1;
        if(g.lento>0)g.lento--; if(g.ciega>0)g.ciega--; if(g.sella>0)g.sella--; if(g.inm>0)g.inm--; if(g.niebla>0)g.niebla--; if(g.armadura>0)g.armadura--; if(g.buff>0)g.buff--; if(g.bono>0)g.bono--; if(g.oculto>0)g.oculto--; if(g.visto>0){g.visto--;g.oculto=0;} if(g.tapado>0)g.tapado--; if(g.invertido>0)g.invertido--; if(g.mojado>0)g.mojado--; if(g.marca>0)g.marca--; if(g.corteza>0)g.corteza--; if(g.prisa>0)g.prisa--; if(g.sinGris>0)g.sinGris--; if(g.cdEsq>0)g.cdEsq--; if(g.cdGua>0&&t%4==0)g.cdGua--;
        for(int k=0;k<3;k++){ if(g.cd[k]>0)g.cd[k]-=f==F_TIRADOR||g.forma>0&&g.n==18?2:1; if(g.seg[k]>0)g.seg[k]--; } if(g.forma>0)g.forma--; if(g.escudo>0&&--g.escudo==0)Artes.finEscudo(this,i); if(gano>=0)return; g.sueno=Math.max(0,g.sueno-.07f); if(g.frio>0&&++g.frioT>170){g.frioT=0;g.frio--;}
        if(++g.grisT>150&&g.gris>0&&g.quema==0&&g.veneno==0){ float k=Math.min(g.gris,4.2f*PASO); g.gris-=k; g.vida=Math.min(100,g.vida+k); }
        if(g.revT>0&&--g.revT==0){g.vida=0;g.est=KO;g.t=0;gano=1-i;return;}
        g.hi=(g.hi+1)%120; g.hv[g.hi]=g.vida; g.hx[g.hi]=g.x; g.hzz[g.hi]=g.z; g.unico=Math.min(100,g.unico+(g.est==UNICO?0:3.6f)*PASO); g.tinta=Math.min(100,g.tinta+(g.n==31?3.2f:7.4f)*PASO*(dom>0&&domI==i?2:1));
        if(g.quema>0){g.quema--;if(t%30==0){cual=-1;dana(1-i,i,1.05f,D_EXTRA);}} if(g.veneno>0){g.veneno--;if(t%30==0){cual=-1;dana(1-i,i,.95f,D_EXTRA);}} if(gano>=0)return; Artes.reloj(this,i); }
    void accion(int i,Mando q){
        Mago g=m[i],v=m[1-i]; int pres=q.b&~g.bAnt; g.bAnt=q.b; if(g.est==KO)return; if(g.para>0){ if(--g.para==0)suelta(i); return; } if(g.frena>0){ g.frena--; if(t%3!=0)return; }
        relojes(i); if(gano>=0||g.est==KO)return; int f=g.forma>0?FORMA[g.n]:-1; float qx=q.x,qz=q.z; if(g.invertido>0){qx=-qx;qz=-qz;} g.px=qx;g.pz=qz;
        // empujones: resbala, y si llega rapido al borde, choca contra el campo de la arena
        if(g.ix!=0||g.iz!=0){ g.x+=g.ix;g.z+=g.iz; float sp=raiz(g.ix*g.ix+g.iz*g.iz),r=raiz(g.x*g.x+g.z*g.z); if(r>radio){borde(g);if(sp>.095f&&g.sufre())choca(i,sp);if(gano>=0)return;g.ix*=-.18f;g.iz*=-.18f;} g.ix*=.87f;g.iz*=.87f; if(sp<.006f)g.ix=g.iz=0; }
        float d=dist(g,v); boolean ve=v.oculto==0||d<1.6f; if((g.est==LIBRE||g.est==GUARDIA||(g.est==MAGIA&&g.t<aviso(g,g.mag)-2)||g.est==SELLO||g.est==UNICO&&g.uf==0)&&ve){g.dx=(v.x-g.x)/(d+1e-4f);g.dz=(v.z-g.z)/(d+1e-4f);}
        g.t++; float vel=3.15f+.42f*ST[g.n][1]; if(g.lento>0)vel*=.58f; if(v.n==1&&d<3.6f&&v.est!=KO)vel*=.76f; if(f==F_VELOZ)vel*=1.32f; if(g.n==20&&g.color==1)vel*=1.16f; if(g.prisa>0)vel*=1.24f; if(g.niebla>0)vel*=1.3f; if(g.hundida>0)vel*=1.75f; if(g.escudo>0&&(g.escId==22||g.escId==82))vel*=.66f; if(dom==11&&domI!=i)vel*=.72f; if(dom==33)vel*=1.25f;
        if(pres!=0&&!g.sufre()&&g.est!=SELLO)for(int h=0;h<3;h++)if((pres&(B_H1<<h))!=0&&g.seg[h]>0){ cual=h; Artes.segunda(this,i,h); if(gano>=0)return; ev(V_SEGUNDA,i,g.ids[h],g.x,g.z,1); return; }
        if(g.hundida>0){ g.inm=Math.max(g.inm,2); g.oculto=2; if(--g.hundida==0||pres!=0&&(pres&~B_GUARDIA)!=0){ g.hundida=0; Artes.sale(this,i); return; } camina(g,qx,qz,vel); return; }
        switch(g.est){
            case LIBRE: case GUARDIA:{
                if(g.est==LIBRE&&g.t>14){g.combEnc=0;g.choco=false;} int bt=q.b;
                if((bt&B_FORMA)!=0&&!g.formaUsada&&g.vida<35){g.formaUsada=true;g.forma=FORMA_T;g.inm=36;g.est=LIBRE;g.gris=Math.min(100-g.vida,g.gris+12);g.lento=g.quema=g.ciega=g.sella=g.veneno=g.invertido=g.frio=0;if(d<4.5f&&v.inm==0&&!armado(v)&&v.est!=TUMBADO&&v.est!=KO){v.est=HERIDO;v.t=0;v.dur=30;v.mag=-1;empuja(v,g,4.2f);}Artes.transforma(this,i);return;}
                if((bt&B_RASGA)!=0&&rasga>=100&&rota==0){rasga=0;rota=1200;rompio=i;g.inm=30;g.tinta=Math.min(100,g.tinta+30);if(d<4f&&v.inm==0&&v.est!=TUMBADO&&v.est!=KO){v.est=HERIDO;v.t=0;v.dur=30;v.mag=-1;empuja(v,g,3f);}return;}
                if((bt&B_SELLO)!=0&&g.anillo>=33&&g.sella==0){pasa(g,SELLO,40);g.anillo=0;g.sellos++;g.inm=8;return;}
                if((bt&B_UNICO)!=0&&g.unico>=100&&g.sella==0){ pasa(g,UNICO,999); g.uf=0; g.toqueU=0; return; }
                if((bt&B_ESQUIVE)!=0&&g.cdEsq==0){ esquiva(g,qx,qz); return; }
                if((bt&B_FUERTE)!=0){float[] b=ultimo(g);pasa(g,FUERTE,(int)(b[0]+b[1])+4);g.pego=false;return;} if((bt&B_GOLPE)!=0){g.combo=0;float[] b=BAS[g.bas][0];pasa(g,GOLPE,(int)(b[0]+b[1])+3);g.pego=false;return;}
                for(int h=0;h<3;h++)if((bt&(B_H1<<h))!=0&&puede(i,h)){ g.tinta-=costo(g,h); if(g.n==33&&g.estrellas>0)g.estrellas--; g.mag=h; pasa(g,MAGIA,dura(g,h)); g.mag=h; g.cd[h]=(int)(g.hz[h][12]*(dom>0&&domI==i?.6f:1)); g.pego=false; g.quieto=0; return; }
                if((bt&B_GUARDIA)!=0){ if(g.est!=GUARDIA)pasa(g,GUARDIA,999); vel*=.32f; } else if(g.est==GUARDIA)pasa(g,LIBRE,0);
                camina(g,qx,qz,vel); break; }
            case GOLPE:{ float[][] B=BAS[g.bas]; if(g.combo==0&&!g.pego&&g.t<=9&&(pres&(B_H1|B_H2|B_H3|B_FUERTE|B_ESQUIVE))!=0&&(q.b&B_GOLPE)==0){g.est=LIBRE;g.t=0;break;} /* cambia de idea a tiempo: del golpe al hechizo sin perder nada */ if(g.combo>B.length-2)g.combo=0; float[] b=B[g.combo]; int av=(int)b[0]; if(g.t<av-1&&ve){g.dx=(v.x-g.x)/(d+1e-4f);g.dz=(v.z-g.z)/(d+1e-4f);} avanza(g,d,b,av); if(g.t>av&&g.t<=av+3&&!g.pego){basico(i,b,false);if(g.est!=GOLPE||gano>=0)return;}
                boolean ya=g.t>av+3; if(ya&&g.combo<B.length-2&&(q.b&B_GOLPE)!=0){g.combo++;b=B[g.combo];g.t=0;g.dur=(int)(b[0]+b[1])+3;g.pego=false;} else if(ya&&g.pego&&(q.b&(B_H1|B_H2|B_H3|B_SELLO|B_FUERTE))!=0){g.est=LIBRE;g.t=0;} else if(ya&&g.pego&&q.auto&&g.combo==B.length-2){float[] u=ultimo(g);pasa(g,FUERTE,(int)(u[0]+u[1])+4);g.pego=false;} else if(ya&&g.pego&&(q.b&B_ESQUIVE)!=0&&g.cdEsq==0)esquiva(g,qx,qz); else if(g.t>=g.dur)pasa(g,LIBRE,0); break; }
            case FUERTE:{ float[] b=ultimo(g); int av=(int)b[0]; if(g.t<av-2&&ve){g.dx=(v.x-g.x)/(d+1e-4f);g.dz=(v.z-g.z)/(d+1e-4f);} avanza(g,d,b,av); if(g.t>av&&g.t<=av+4&&!g.pego){basico(i,b,true);if(g.est!=FUERTE||gano>=0)return;} if(g.t>av+6&&g.pego&&(q.b&(B_H1|B_H2|B_H3|B_SELLO))!=0){g.est=LIBRE;g.t=0;} else if(g.t>=g.dur)pasa(g,LIBRE,0); break; }
            case ESQUIVE: if(g.t<=16){float k=(6.9f+.35f*ST[g.n][1])*PASO;g.x+=g.vxE*k;g.z+=g.vzE*k;borde(g);} if(g.t>=g.dur)pasa(g,LIBRE,0); break;
            case MAGIA:{ if(g.mag<0){pasa(g,LIBRE,0);break;} int h=g.mag; float[] z=g.hz[h]; int av=aviso(g,h); if((g.xx[h]&X_MUEVE)!=0)camina(g,qx,qz,vel*.62f); if(g.t==av)lanza(i); if(gano>=0||g.est!=MAGIA||g.mag!=h)return; if(g.t>av){ cual=h; if(!Artes.sostiene(this,i,h,g.t-av)&&(int)z[0]==EMBISTE&&g.t<=av+12&&!g.pego){ float k=z[5]/12f; if(d>.9f){g.x+=g.dx*k;g.z+=g.dz*k;borde(g);} if(dist(g,v)<z[6]+.45f){g.pego=true;pega(i,z[1],D_MAGIA,(int)z[10],(int)z[11],g.xx[h],g.x,g.z);} } if(gano>=0||g.est!=MAGIA)return; } if(g.t>=g.dur){g.mag=-1;pasa(g,LIBRE,0);} break; }
            case UNICO: unico(i,q,pres); if(gano>=0)return; break;
            case SELLO: if(g.t==34){ boolean esq=v.est==ESQUIVE&&v.t<14; float da=16+9*q.trazo; if(esq)da*=.5f; cual=-2; if(v.para>0){v.para=0;suelta(1-i);} if(gano<0)pega(i,da,D_SELLO,0,0,0,g.x,g.z); if(gano<0)abre(i,g.n); } if(g.t>=g.dur)pasa(g,LIBRE,0); break;
            case HERIDO: if(g.y>0)g.y=Math.max(0,g.y-.06f); if(g.t>=g.dur)pasa(g,LIBRE,0); break;
            case AIRE:{ g.vy-=(dom==1||dom==33?9f:15f)*PASO; g.y+=g.vy*PASO; if(g.y>4){g.y=4;g.vy=Math.min(0,g.vy);} if(g.y<=0){ boolean es=g.estrella; g.y=0;g.vy=0;g.estrella=false;g.est=TUMBADO;g.t=0;g.dur=g.duraCae;g.duraCae=26;g.mag=-1; ev(es?V_ESTRELLA:V_CAE,i,0,g.x,g.z,1); } break; }
            case TRABADO: if(g.burbuja>0){g.burbuja--;g.y+=(1.0f-g.y)*.05f;} else if(g.y>0)g.y=Math.max(0,g.y-.08f); if(g.t>=g.dur){pasa(g,LIBRE,0);g.inm=12;g.burbuja=0;} break;
            case TUMBADO: g.y=Math.max(0,g.y-.1f); if(g.t>=g.dur){pasa(g,LIBRE,0);g.inm=22;g.combEnc=0;g.choco=false;} break;
            default: }
        if(g.est!=AIRE&&g.est!=TRABADO&&g.y>0)g.y=Math.max(0,g.y-.08f);
    }
    static float[] ultimo(Mago g){ float[][] b=BAS[g.bas]; return b[b.length-1]; }
    private void camina(Mago g,float x,float z,float vel){ float l=raiz(x*x+z*z); if(l>.15f){float k=vel*PASO/Math.max(1,l);g.x+=x*k;g.z+=z*k;borde(g);g.quieto=0;} else g.quieto++; }
    // ---- OneShot: se carga, se desliza hacia el rival y, si lo toca, hace su remate propio. La guardia no lo para: hay que esquivarlo
    private void unico(int i,Mando q,int pres){ Mago g=m[i],v=m[1-i]; float d=dist(g,v);
        if(g.uf==0){ if((pres&B_ESQUIVE)!=0&&g.cdEsq==0){g.unico=70;esquiva(g,g.px,g.pz);return;} boolean suelto=(q.b&B_UNICO)==0; if(g.t>=U_LLENA||suelto&&g.t>=U_MIN){ g.uk=Math.min(1,g.t/(float)U_LLENA); g.uf=1; g.t=0; g.unico=0; g.usoU++; g.uvx=g.dx;g.uvz=g.dz; g.ual=4.2f+5.6f*g.uk; ev(V_UNICO,i,1,g.x,g.z,g.uk); } return; }
        if(g.uf==1){ float sp=.36f; if(g.t<=U_AVISO){ float dd=d+1e-4f; if(v.oculto==0){g.uvx=g.dx=(v.x-g.x)/dd;g.uvz=g.dz=(v.z-g.z)/dd;} return; } if(d>1.2f&&v.oculto==0){ float tx=(v.x-g.x)/d,tz=(v.z-g.z)/d,k=.045f; g.uvx+=(tx-g.uvx)*k;g.uvz+=(tz-g.uvz)*k; float l=raiz(g.uvx*g.uvx+g.uvz*g.uvz)+1e-4f;g.uvx/=l;g.uvz/=l; } g.dx=g.uvx;g.dz=g.uvz; g.x+=g.uvx*sp;g.z+=g.uvz*sp;g.ual-=sp; float px=v.x-g.x,pz=v.z-g.z,ay=px*g.uvx+pz*g.uvz,la=Math.abs(px*g.uvz-pz*g.uvx);
            if(g.toqueU==0&&ay>-.5f&&ay<.95f&&la<.92f&&v.y<2.8f&&v.est!=TUMBADO&&v.est!=KO){ if(v.inm>0||v.niebla>0||v.hundida>0){ g.toqueU=1; if(v.est==ESQUIVE)perfecta(1-i); ev(V_FALLA,1-i,0,v.x,v.z,1); } else if(v.escudo>0&&(v.escId==102||v.escId==82&&v.escudo>90)){ v.escudo=0; g.uf=2;g.t=0;g.dur=44; empuja(g,v,3f); ev(V_ROMPE,1-i,1,v.x,v.z,1); return; } else { conecta(i); return; } }
            float r=raiz(g.x*g.x+g.z*g.z); if(r>radio){borde(g);g.ual=0;} if(g.ual<=0){g.uf=2;g.t=0;g.dur=30;} return; }
        if(g.t>=g.dur)pasa(g,LIBRE,0); }
    /** lo toco: el remate propio de cada mago. La vista muestra la escena; aca solo queda el resultado */
    private void conecta(int i){ Mago g=m[i],v=m[1-i]; g.toqueU=2; if(v.para>0){v.para=0;suelta(1-i);if(gano>=0)return;} v.escudo=0;v.burbuja=0;v.hundida=0;v.corteza=0;v.placas=0; float ux=g.uvx,uz=g.uvz; float d0=v.vida; cual=-3; ev(V_UNICO,i,2,v.x,v.z,g.uk); dana(i,1-i,(U_D*(.78f+.22f*g.uk))*kD(g)*(v.combEnc>5?.8f:1),D_SELLO); g.x=v.x-ux*2.1f;g.z=v.z-uz*2.1f;borde(g); g.dx=ux;g.dz=uz; pasa(g,LIBRE,0); g.inm=30; if(v.est!=KO){v.y=0;v.est=TUMBADO;v.t=0;v.dur=48;v.mag=-1;v.combEnc=6;v.vy=0;v.ix=v.iz=0;} }
    private void esquiva(Mago g,float x,float z){ pasa(g,ESQUIVE,25); g.inm=17; g.perf=false; g.cdEsq=g.n==5?(g.forma>0?24:34):50; g.esquivas++; if(g.n==5)g.nivel=Math.min(4,g.nivel+1); float l=raiz(x*x+z*z); if(l<.1f){g.vxE=-g.dx;g.vzE=-g.dz;}else{g.vxE=x/l;g.vzE=z/l;} }
    /** se tira hacia el rival mientras prepara el golpe, si esta cerca de alcanzarlo */
    private void avanza(Mago g,float d,float[] b,int av){ if(b[5]==1)return; if(g.t>av-6&&g.t<=av&&d>1.1f&&d<b[3]+2.0f){ float k=Math.min(.14f,(d-1.05f)*.22f); g.x+=g.dx*k;g.z+=g.dz*k;borde(g);} }
    private void basico(int i,float[] b,boolean fu){ Mago g=m[i],v=m[1-i]; cual=-1; int cl=(int)b[5],ef=(int)b[4]; float d=dist(g,v),al=b[3]*(g.forma>0&&(g.n==25||g.n==13||g.n==2)?1.3f:1);
        if(ef==E_CORTA||g.bas==31)Artes.corta(this,i,al+.3f,g.t==(int)b[0]+1); if(g.oculto>0&&(d<al||cl==1||g.t==(int)b[0]+3))g.visto=30; if(cl==1){ g.pego=true; Cosa o=pon(PROY,i,-1,g.x+g.dx*.6f,g.z+g.dz*.6f,g.dx*17,g.dz*17); o.dano=b[2]; o.dur=(int)(al/17*60)+1; o.ef=ef; o.val=g.combo; return; }
        Artes.golpeaCosas(this,i,al); if(d<al&&v.y<2.6f){ g.pego=true; float da=b[2]; if(ef==E_AZAR)da*=.55f+azar()*1.15f; pega(i,da,D_GOLPE,ef==E_AZAR||ef==E_CORTA?0:ef,fu?ef==E_EMPUJA?46:36:ef==E_EMPUJA?28:ef==E_ATA?24:ef==E_ATURDE?18:0,fu?X_ROMPE:0,g.x,g.z); if(fu&&gano<0&&g.est==FUERTE)Artes.cargado(this,i); } }
    /** termina la pausa: cae junto todo lo que le pegaron mientras estaba quieto */
    private void suelta(int i){ Mago g=m[i]; float q=Math.min(30,g.guarda); g.guarda=0; if(q<=.1f){g.est=LIBRE;g.t=0;return;} int c0=cual; cual=0; dana(1-i,i,q*1.12f,D_MAGIA); cual=c0; ev(V_SUELTA,i,0,g.x,g.z,q); if(gano>=0)return; if(q>9){g.est=LIBRE;alza(g,5.6f);empuja(g,m[1-i],2.4f);} else {g.est=HERIDO;g.t=0;g.dur=24;} }
    void pasa(Mago g,int e,int d){g.est=e;g.t=0;g.dur=d;if(e!=MAGIA)g.mag=-1;}
    void borde2(Cosa o){ float r=raiz(o.x*o.x+o.z*o.z),l=radio-.2f; if(r>l){o.x*=l/r;o.z*=l/r;} }
    boolean fuera(Cosa o,float mas){ return o.x*o.x+o.z*o.z>(radio+mas)*(radio+mas); }
    void cosas(){
        for(int k=0;k<c.length;k++){ Cosa o=c[k]; if(!o.viva)continue; if(o.de<2&&m[o.de].para>0&&(o.tipo==PROY||o.tipo==AGARRA||o.tipo==INVOCA))continue; o.t++;
            if(o.tipo==PELIGRO){ if(o.t==o.dur-1)for(int j=0;j<2;j++){ Mago g=m[j]; float x=g.x-o.x,z=g.z-o.z; if(x*x+z*z<o.ra*o.ra&&g.inm==0&&g.est!=TUMBADO&&g.est!=KO&&g.niebla==0&&dom==0){ float q=o.dano*(g.est==GUARDIA?.3f:1); g.vida=Math.max(sinPeligroMortal?1:0,g.vida-q); g.gris=Math.min(100-g.vida,g.gris+q*.4f); g.grisT=0; g.anillo=Math.min(33,g.anillo+q*.3f); if(g.est!=GUARDIA){ if(o.ef==E_TUMBA)alza(g,4.6f); else if(o.ef==E_LENTO)g.lento=Math.max(g.lento,o.efd); else if(o.ef==E_SELLA)g.sella=Math.max(g.sella,o.efd); else if(o.ef==E_QUEMA)g.quema=Math.max(g.quema,o.efd); else if(o.ef!=0)traba(g,o.efd,o.ef); } } else if(x*x+z*z<o.ra*o.ra&&g.est==ESQUIVE)perfecta(j); } if(o.t>=o.dur)o.viva=false; continue; }
            cual=o.h<0?o.h:Math.min(2,o.h); Mago g=m[o.de],v=m[1-o.de]; float ex=v.x-o.x,ez=v.z-o.z,e=raiz(ex*ex+ez*ez); if(Artes.vive(this,o,k,ex,ez,e)){ if(gano>=0)return; continue; } if(!o.viva)continue; if(o.t>=o.dur){o.viva=false;Artes.termina(this,o);if(gano>=0)return;continue;}
            switch(o.tipo){
                case PROY: case AGARRA: vuela(o,k,g,v); break;
                case PISO: if(o.t==o.dur-1&&e<o.ra+.4f&&v.y<2)pega(o.de,o.dano,D_MAGIA,o.ef,o.efd,o.ex,o.x,o.z); break;
                case ZONA: if(e<o.ra&&!vuela(v)&&o.t%24==0){ if(o.dano>0&&v.inm==0&&v.est!=TUMBADO)dana(o.de,1-o.de,o.dano*kD(g),D_EXTRA); if(gano>=0)return; if(v.inm==0)estado(o.de,o.ef,o.efd); } break;
                case TRAMPA: if(o.t>18&&e<o.ra&&v.inm==0&&v.est!=TUMBADO&&v.y<.5f&&!vuela(v)){o.viva=false;pega(o.de,o.dano,D_MAGIA,o.ef,o.efd,o.ex,o.x,o.z);Artes.termina(this,o);} break;
                default: }
            if(gano>=0)return; }
    }
    /** vuelo comun de un proyectil: persigue, vuelve, rebota, choca con otros y pega */
    void vuela(Cosa o,int k,Mago g,Mago v){ if(o.t<0){o.x=g.x;o.z=g.z;return;} float sp=raiz(o.vx*o.vx+o.vz*o.vz)+1e-4f,ex=v.x-o.x,ez=v.z-o.z,e=raiz(ex*ex+ez*ez); if((o.ex&X_SIGUE)!=0&&v.niebla==0&&v.oculto==0){float w=(o.ex&X_PISO)!=0?.05f:.058f;float nx=o.vx/sp+(ex/(e+.01f))*w,nz=o.vz/sp+(ez/(e+.01f))*w,l=raiz(nx*nx+nz*nz);o.vx=nx/l*sp;o.vz=nz/l*sp;}
        if((o.ex&X_VUELVE)!=0&&o.t>=o.dur*.45f){ float x=g.x-o.x,z=g.z-o.z,l=raiz(x*x+z*z)+.01f; if(o.est==0){o.est=1;o.pego=false;} o.vx=x/l*sp;o.vz=z/l*sp; if(l<.8f){o.viva=false;Artes.atrapa(this,o);return;} }
        o.x+=o.vx*PASO;o.z+=o.vz*PASO; if(fuera(o,.5f)){ if((o.ex&X_REBOTA)!=0&&o.val<5){float r=raiz(o.x*o.x+o.z*o.z),nx=o.x/r,nz=o.z/r,dn=o.vx*nx+o.vz*nz;o.vx-=2*dn*nx;o.vz-=2*dn*nz;o.x=nx*radio;o.z=nz*radio;o.val++;o.pego=false;Artes.rebota(this,o);} else {o.viva=false;Artes.termina(this,o);return;} }
        boolean piso=(o.ex&X_PISO)!=0; if(!piso)for(Cosa w:c)if(w.viva&&w.tipo==MURO&&w.t>4&&(w.id!=o.id)){ float x=w.x-o.x,z=w.z-o.z; if(x*x+z*z<(w.ra+o.ra*.6f)*(w.ra+o.ra*.6f)){ o.viva=false; if(w.de!=o.de&&--w.vida<=0){w.viva=false;ev(V_ESTALLA,w.de,w.id,w.x,w.z,1);} Artes.termina(this,o); return; } }
        if(o.tipo==PROY&&!piso)for(int j=k+1;j<c.length;j++){Cosa p=c[j];if(p.viva&&p.tipo==PROY&&p.de!=o.de&&p.t>=0&&(p.ex&(X_PISO|X_OLA))==0){float x=p.x-o.x,z=p.z-o.z,rr=o.ra+p.ra;if(x*x+z*z<rr*rr){rasga=Math.min(100,rasga+(o.h<0||p.h<0?4:11));float a=o.dano,b=p.dano;ev(V_ESTALLA,2,0,(o.x+p.x)/2,(o.z+p.z)/2,Math.min(a,b));if(a>=b*1.4f){p.viva=false;o.dano-=b*.6f;}else if(b>=a*1.4f){o.viva=false;p.dano-=a*.6f;}else o.viva=p.viva=false;break;}}} if(!o.viva)return;
        ex=v.x-o.x;ez=v.z-o.z;e=raiz(ex*ex+ez*ez); if(!o.pego&&e<o.ra+.42f&&v.y<2.4f&&!(piso&&vuela(v))){ if(v.inm>0||v.niebla>0){if(v.est==ESQUIVE)perfecta(1-o.de);return;} o.pego=true; if((o.ex&X_VUELVE)==0)o.viva=false; float da=o.dano; if(o.ef==E_AZAR)da*=.55f+azar()*1.15f; boolean en=pega(o.de,da,o.h==-1?D_GOLPE:D_MAGIA,o.ef==E_AZAR?0:o.ef,o.efd,o.ex,o.x,o.z); if(gano>=0)return; Artes.toca(this,o,en); if((o.ex&X_VUELVE)==0&&gano<0)Artes.termina(this,o); } }
}
