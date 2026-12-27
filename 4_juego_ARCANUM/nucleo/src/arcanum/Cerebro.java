package arcanum;
import static arcanum.Datos.*; import static arcanum.Pelea.*;
/** La cabeza del rival. Reglas de juego limpio: pega lo mismo que vos, gasta la misma Tinta y nunca lee tus botones.
 *  Ve la pelea con retraso, se equivoca, tiene caracter segun el mago y, desde Dificil, aprende tus costumbres. */
public final class Cerebro {
    public static final int FACIL=0,MEDIO=1,DIFICIL=2,MAESTRO=3; public static final String[] NIVEL={"Facil","Medio","Dificil","Maestro"};
    /** reaccion en cuadros, error, defensa, sigue combo, trazo minimo, trazo maximo, piensa cada, aprende, castiga, azar al decidir */
    public static final float[][] P={{27,.36f,.20f,.30f,.50f,.68f,30,0,.05f,5.0f},{18,.18f,.46f,.62f,.72f,.86f,19,.25f,.35f,2.6f},{12,.07f,.70f,.88f,.86f,.95f,12,.8f,.75f,1.2f},{8,.03f,.86f,.97f,.94f,1f,8,1f,.95f,.6f}};
    /** modelos de persona para medir la dificultad: quien recien agarra el mando, quien juega seguido y quien juega muy bien */
    public static final float[][] PERSONA={{24,.30f,.26f,.36f,.45f,.75f,26,.1f,.10f,4.2f},{18,.16f,.50f,.64f,.62f,.88f,18,.4f,.40f,2.4f},{14,.08f,.68f,.85f,.75f,.95f,13,.7f,.68f,1.4f}};
    static final float[] IDEAL={1.4f,1.9f,5.4f,4.4f,2.8f}; static final int N=64;
    final float[] p; final int yo,car; long s; int tick,pensar,resp,respT,lado=1,ladoT; int plan,planT; final float[] hx=new float[N],hz=new float[N],hv=new float[N]; final int[] he=new int[N],ht=new int[N],hm=new int[N],hid=new int[N]; final float[] am=new float[N],ax=new float[N],az=new float[N]; int idNow,estAnt=-1,tAnt; float fGua=.2f,fMag=.4f,fGol=.4f,fEsq=.1f; int amVisto; boolean amDec; int uId=-1; boolean uOk; int respId=-1,castId=-1; boolean castOk; int segT;
    public Cerebro(int yo,int n,float[] param,long semilla){this.yo=yo;p=param;s=semilla*0x9E3779B97F4A7C15L^0x1234567L;if(s==0)s=5;for(int i=0;i<5;i++)azar();car=CARACTER[n];for(int i=0;i<N;i++){hx[i]=yo==0?3:-3;am[i]=999;hv[i]=100;}}
    float azar(){s^=s<<13;s^=s>>>7;s^=s<<17;return (s>>>40)/16777216f;} private static float raiz(float x){return (float)Math.sqrt(x);}
    void mira(Pelea q){ // foto del rival en este cuadro; la decision usa la de hace "reaccion" cuadros
        Mago v=q.m[1-yo],g=q.m[yo]; int k=tick%N; if(v.est!=estAnt||v.t<tAnt){idNow++;float a=.06f;if(v.est==GUARDIA)fGua+=a*(1-fGua);else if(v.est>=GOLPE&&v.est<=ESQUIVE)fGua*=1-a;if(v.est==MAGIA)fMag+=a*(1-fMag);else if(v.est==GOLPE||v.est==FUERTE)fMag*=1-a;if(v.est==ESQUIVE)fEsq+=a*(1-fEsq);} estAnt=v.est;tAnt=v.t;
        boolean oculto=v.oculto>0||v.niebla>0||g.ciega>0&&azar()<.5f; hx[k]=oculto?hx[(k+N-1)%N]:v.x;hz[k]=oculto?hz[(k+N-1)%N]:v.z; for(Cosa o:q.c)if(oculto&&o.viva&&o.de!=yo&&(o.id==31||o.id==121)){hx[k]=o.x;hz[k]=o.z;} he[k]=v.est;ht[k]=v.t;hm[k]=v.mag;hid[k]=idNow;hv[k]=v.vida;
        float menor=999,sx=0,sz=0; for(Cosa o:q.c)if(o.viva&&o.de!=yo){ float ex=g.x-o.x,ez=g.z-o.z,e=raiz(ex*ex+ez*ez),ta=999; if((o.tipo==PROY||o.tipo==AGARRA)&&o.t>=0){float ac=(o.vx*ex+o.vz*ez)/(e+.01f); if(ac>1){float per=Math.abs(o.vx*ez-o.vz*ex)/(raiz(o.vx*o.vx+o.vz*o.vz)+.01f);if(per<o.ra+.7f||(o.ex&X_SIGUE)!=0)ta=(e-o.ra-.4f)/ac*60;}} else if((o.tipo==PISO||o.tipo==Pelea.PELIGRO)&&e<o.ra+.5f)ta=o.dur-o.t; else if(o.tipo==BUFF&&o.est==2&&o.id%10==8&&Pelea.aRecta(g.x,g.z,o.x,o.z,o.f1,o.f2)<o.ra+.5f)ta=o.dur-o.t; else if(o.id==42&&o.espera<16&&(o.f1-g.x)*(o.f1-g.x)+(o.f2-g.z)*(o.f2-g.z)<2.4f)ta=o.espera; if(ta<menor){menor=ta;sx=ex/(e+.01f);sz=ez/(e+.01f);} } am[k]=menor;ax[k]=sx;az[k]=sz;
    }
    static int cuenta(Pelea q,int yo,int tipo){int n=0;for(Cosa o:q.c)if(o.viva&&o.de==yo&&o.tipo==tipo)n++;return n;}
    float valor(Pelea q,Mago g,int h,float d,int ve,int vt){ // cuanto conviene cada hechizo ahora
        if(!q.puede(yo,h)||g.seg[h]>0)return -99; float[] z=g.hz[h]; int tp=(int)z[0],ex=g.xx[h],ef=(int)z[10],id=g.ids[h]; Mago v=q.m[1-yo]; float da=z[1]*z[9]*(z[9]>1?.62f:1),al=z[5],av=z[3],u; boolean quieto=ve==TRABADO||ve==HERIDO||ve==AIRE,piso=ve==TUMBADO; float gasto=z[2]*.10f*(g.tinta>78?.9f:.6f); float bono=ef==E_ATA||ef==E_HIELO||ef==E_ATURDE||ef==E_ALZA?2.6f:ef==E_TUMBA?2f:ef==E_SELLA?2.4f:ef!=0?1.1f:0; float riesgo=d<2.3f&&!quieto?av*.22f:0; if((ex&X_ARMADURA)!=0)riesgo*=.35f;
        switch(tp){
            case PROY: case CARTA: u=d<al*1.05f?da*.62f+bono+(d>3?1.2f:0):-3; if(quieto)u+=3; break;
            case ORBITA: case MURO: u=g.escudo>0||Artes.cuenta(q,yo,12,0)>0?-9:4.6f+(ve==MAGIA?2:0); break;
            case LINEA: case ARMA: u=d<al*.92f?da*.70f+bono:-6; if((ex&X_CANAL)!=0)u=d<al*.85f?6.6f+(quieto?4:0)-(d<2&&!quieto?1.5f:0):-6; else if((ex&X_CORTA)!=0&&am[(tick+N-1)%N]<30)u+=6; if(quieto)u+=3.0f; break;
            case PISO: u=d<al+.6f?da*.60f+bono:-4; if(quieto)u+=ve==AIRE?1f:4.0f; else if(ve==MAGIA)u+=2; break;
            case EMBISTE: u=d<al+.7f?da*.70f+bono:-6; if(quieto)u+=3.5f; if(ve==MAGIA&&d>2)u+=2; break;
            case ONDA: u=d<al*.92f?da*.72f+bono+1:-7; if(quieto)u+=2; break;
            case ZONA: u=da<.1f?4.2f:d<al+2?da*2.6f+bono+.6f:-2; if(Artes.cuenta(q,yo,id,-1)>0)u-=6; if(ef==E_SELLA)u=d<al?4.4f+fMag*4:-3; break;
            case TRAMPA:{int n=Artes.cuenta(q,yo,id,-1);u=n<z[9]?(d>2.2f?5.4f-n*.8f:1.2f):.4f;if(piso)u+=2.5f;break;}
            case TELE: u=(ve==MAGIA||ve==FUERTE)&&d<6?5.6f:d>2.2f?3.2f:1.4f; if(car!=C_AGRESOR&&d<2)u+=1.6f; if((ex&X_LIMPIA)!=0&&(g.lento>20||g.quema>20||g.sella>0||g.veneno>20||g.gris>12))u+=4; break;
            case ESCUDO: u=g.escudo>0?-9:(ve==MAGIA?5.4f:1.4f)+fMag*2.2f; if((ex&X_CONTRA)!=0)u=d<3.4f?4.6f+fGol*3+(ve==GOLPE||ve==FUERTE?2:0):-2; if((ex&X_FURIA)!=0&&ve==MAGIA)u+=3; if((ex&X_UNA)!=0)u=Math.max(u,3.4f); break;
            case CURA: u=g.vida<82||g.gris>12?(d>3.2f||piso?7:1.5f)+(100-g.vida)*.03f+g.gris*.15f:-5; break;
            case REBOBINA:{float a=g.hv[(g.hi+1)%120]-g.vida;u=a>12?a*.55f:-6;break;}
            case AGARRA: u=d<al*.9f&&d>1.2f?da*.62f+bono+1.6f:-5; if(quieto)u+=2.0f; break;
            case INVOCA: u=Artes.cuenta(q,yo,id,-1)>0?-6:d>2.6f?7.0f:2.6f; break;
            case BUFF: u=2f; break;
            case TIRON: u=g.hilos>=3?g.hilos*2.1f:-6; break;
            default: u=-9; }
        switch(id){ // lo propio de cada una
            case 10: if(d>6.5f)u-=4; break; case 31: u=(ve==MAGIA||ve==FUERTE?6.4f:d<6.5f?4.8f:2f); break; case 221: break; case 11: if(Artes.cuenta(q,yo,10,1)>0)u+=4; break; case 21: for(Cosa o:q.c)if(o.viva&&o.de==yo&&o.id==20&&o.est==1&&Artes.lejos(o,g)<3)u+=1.2f; break; case 40: u=d<al*.95f?4.6f+(quieto?3:0)+g.cadena*.5f:-5; break; case 41: if(g.carga==1)u+=2.2f; break; case 60: case 61: if(Artes.aTiempo(q))u+=1.6f; else u-=1.2f; break;
            case 72:{ int n=0; for(Cosa o:q.c)if(o.viva&&o.de==yo&&o.id==70&&Artes.lejos(o,v)<2)n++; u=n>0?5.5f+3*n:d<2.4f?4.2f:-5; break; } case 81: u+=g.temp*.03f; break; case 82: u=g.escudo>0?-9:d<4f?(ve==GOLPE||ve==MAGIA||ve==FUERTE?8.4f:5.0f):-2; break; case 90: u=Artes.cuenta(q,yo,90,-1)>1||g.oculto>0?-5:4.4f; break; case 91: u=(g.cd[(h+1)%3]>40?1.4f:0)+(d<7?4.2f:-4)+(ve==MAGIA?2.4f:0)+(quieto?1.5f:0); break; case 92:{ u=d<2.2f?4.6f:-6; for(Cosa o:q.c)if(o.viva&&o.de==yo&&(o.id==90||o.id==91)&&Artes.lejos(o,v)<o.ra+.3f)u=Math.max(u,3)+4; break; }
            case 101: u=d<7?4.4f+Artes.cuenta(q,yo,100,1)*.9f:-4; if(quieto)u+=2; break; case 112: if(quieto)u-=3; break; case 121: u=Artes.cuenta(q,yo,121,-1)>0?-6:6.4f; break; case 122: u=d<3?(ve==GOLPE||ve==MAGIA||ve==FUERTE?6.4f:2.8f):.5f; break; case 132: u=g.corteza>0?-9:(g.vida<85?5.4f:2.8f)+(d>3?1.5f:0); break; case 142: u=Artes.cuenta(q,yo,140,-1)>0?5.2f:2.2f; break; case 151: if(quieto)u+=3; break; case 152: u=Artes.cuenta(q,yo,152,-1)>0?-6:d<5?7.2f:5; break;
            case 161: u=g.hundida>0?-9:(ve==MAGIA||ve==FUERTE?6.4f:4.4f); break; case 162: u=q.oscuro>0?-9:4.2f+(ve==MAGIA?1.6f:0); break; case 190: u+=g.soles>0?2.2f:0; break; case 191: u=d<11?6.2f+(quieto?2:0):-3; break; case 192: u=d<4.4f?7.4f:-5; break; case 32: u=Artes.cuenta(q,yo,32,-1)>0?-6:d<5?6.4f:4.0f; break; case 200:{ boolean c=false; for(Cosa o:q.c)if(o.viva&&o.de==yo&&o.id==201&&Pelea.aRecta(o.x,o.z,g.x,g.z,v.x,v.z)<.9f)c=true; if(c)u+=4; break; } case 201: u=Artes.cuenta(q,yo,201,-1)>=2?-3:4.8f; break; case 202: u=g.color==2&&g.vida>60?3.6f:2.6f+(d<2?1.5f:0); break;
            case 212: if(v.marca>0)u+=1; break; case 222: u=d<4?6.4f+(ve==MAGIA?2:0)+(g.tinta>50?1.5f:0):-7; break; case 230: if(d<al)u+=1.2f; break; case 241: u=g.carta==0?(d<8.5f?7:-4):g.carta==1?(g.escudo>0?-9:4.4f):g.carta==2?(g.vida<88?6.4f:-3):(d<8?7.4f:-4); break; case 242: u=g.buff>0?-9:d<3?3.2f:1.8f; break; case 250: if(g.seg[h]>0)u=-9; break; case 252: if(quieto)u+=1; break; case 261: u+=Artes.cuenta(q,yo,260,-1)*.6f; break; case 271: u+=v.agujas*.9f+(g.vida<70?1.5f:0); break;
            case 282: u=g.placas<3?(d>3||piso?5.2f:2.4f):d<9?6.2f:-2; break; case 290:{ Cosa o=Artes.busca(q,yo,290,-1); u=o==null?7.6f:o.val<3?4.6f:o.t>380?4:-5; break; } case 292: if(Artes.cuenta(q,yo,290,-1)>0&&d<8)u=Math.max(u,2)+2.4f; break; case 300: u=g.forja==0?(d<2.8f?7:-5):g.forja==1?(d<8?6.4f:-5):(d<7.4f?7.4f:-4); if(quieto)u+=2.5f; break; case 301: u=Artes.cuenta(q,yo,301,-1)>0?-5:6; break; case 311: u=g.escudo>0?-9:am[(tick+N-1)%N]<40||ve==MAGIA?8:.6f; break; case 321: if(quieto)u+=1.5f; break;
            case 331:{ int n=Artes.cuenta(q,yo,331,0); u=d<9.5f?n<2?4.2f:4.6f+n*1.1f:-3; if(quieto)u+=2; break; } case 332:{ int n=Artes.cuenta(q,yo,331,0); u=d<8.5f?4.2f+Math.min(2,n)*1.3f+(ve==MAGIA?2:0)+(quieto?2:0):1; break; } default: }
        return u-gasto-riesgo+(piso&&tp!=TRAMPA&&tp!=INVOCA&&tp!=CURA&&tp!=BUFF&&tp!=ESCUDO?-3.5f:0);
    }
    /** lugar del hechizo que conviene apretar otra vez, o -1 */
    private int segunda(Pelea q,Mago g,Mago v,float d){ for(int h=0;h<3;h++)if(g.seg[h]>0){ float r=azar(); switch(g.ids[h]){
            case 12: if(d<8&&(v.est==TRABADO||v.est==HERIDO||v.est==AIRE||r<.012f)&&Artes.cuenta(q,yo,12,0)>1)return h; break; case 22: if(d<5.5f&&r<.03f&&g.escudo<190)return h; break; case 82: if(d<3f&&(g.esc>12||g.escudo<26))return h; break; case 121:{ Cosa o=Artes.busca(q,yo,121,-1); if(o!=null&&Artes.lejos(o,v)<2.6f&&d>4&&r<.02f)return h; break; }
            case 220:{ Cosa o=Artes.busca(q,yo,220,-1); if(o!=null&&o.est==1&&r<.06f&&Pelea.aRecta(v.x,v.z,o.x,o.z,g.x,g.z)<1)return h; break; } case 250: for(Cosa o:q.c)if(o.viva&&o.de==yo&&o.id==250&&o.est==1&&Pelea.aRecta(v.x,v.z,o.x,o.z,g.x,g.z)<.8f&&r<.12f)return h; if(g.seg[h]<60&&r<.05f)return h; break; case 291:{ Cosa o=Artes.busca(q,yo,291,-1); if(o!=null&&Artes.lejos(o,v)<1.5f&&o.pego&&r<.5f)return h; break; } case 311: if(g.esc>3&&d<9&&(g.escudo<24||r<.06f))return h; break; default: } } return -1; }
    /** decide los botones de este cuadro */
    public void decide(Pelea q,Mando o){
        o.limpia(); Mago g=q.m[yo]; mira(q); tick++; int R=(int)p[0]+(int)(azar()*3)-1; int k=((tick-1-Math.min(R,N-2))%N+N)%N; float vx=hx[k],vz=hz[k]; int ve=he[k],vt=ht[k]+R,vm=hm[k],id=hid[k]; float dx=vx-g.x,dz=vz-g.z,d=raiz(dx*dx+dz*dz)+1e-3f; dx/=d;dz/=d; Mago riv=q.m[1-yo]; float real=riv.oculto>0?d:dist(g,riv); o.trazo=p[4]+(p[5]-p[4])*azar(); if(g.est==KO)return;
        float[][] B=BAS[g.bas]; float al=B[0][3]; boolean tira=B[0][5]==1; float alcance=tira?al:al+.55f;
        if(g.est==UNICO){ if(g.uf==0){ float al_=(real-5.0f)/5.6f*U_LLENA+3; if(g.t<Math.max(U_MIN+1,Math.min(U_LLENA,al_))||real>9.4f&&g.t<U_LLENA)o.b=B_UNICO; } return; }
        // el rival carga su OneShot: hay que esquivar justo cuando llega, o cortarlo de cerca
        if(riv.est==UNICO&&!g.sufre()&&ve==UNICO&&(g.libre()||g.est==ESQUIVE)){ if(uId!=id){uId=id;uOk=azar()<(p[2]*.92f)*(g.ciega>0?.6f:1);} if(uOk&&g.libre()){ if(riv.uf==1){ float lle=Math.max(0,U_AVISO-riv.t)+(real-.9f)/.36f; if(lle<9&&g.cdEsq==0){o.b=B_ESQUIVE;o.x=-dz*lado;o.z=dx*lado;return;} o.x=-dz*lado*.6f;o.z=dx*lado*.6f;return; } if(real<alcance&&azar()<.10f+p[8]*.25f){o.b=B_GOLPE;return;} if(riv.uf==0&&g.cdEsq>12){o.x=-dx;o.z=-dz;return;} } }
        if(g.hundida>0){ o.x=dx;o.z=dz; if(real<1.5f&&azar()<.25f+p[8]*.5f)o.b=B_GOLPE; return; }
        if(segT>0)segT--; if(segT==0&&!g.sufre()){ int h=segunda(q,g,riv,real); if(h>=0&&azar()<.35f+p[3]*.6f){o.b=B_H1<<h;segT=10;return;} }
        // sigue la cadena de golpes y la remata con magia
        if(g.est==GOLPE){ int ul=B.length-2; float[] b=B[Math.min(g.combo,ul)]; if(g.t>b[0]+3){ if(g.combo>=ul||(!g.pego&&azar()<.5f)){ if(g.pego&&p[3]>.55f&&azar()<p[3]*.5f){int w=mejor(q,g,Math.min(real,1.6f),HERIDO);if(w>=0)o.b=B_H1<<w;if(g.anillo>=33&&azar()<p[8])o.b=B_SELLO;} } else if(azar()<p[3]*.35f)o.b=riv.est==GUARDIA&&azar()<p[8]*.4f?B_FUERTE:B_GOLPE; } return; }
        if(g.est==FUERTE){ if(g.pego&&g.t>B[B.length-1][0]+6&&azar()<p[3]*.25f){int w=mejor(q,g,Math.min(real,2f),AIRE);if(w>=0)o.b=B_H1<<w;} return; }
        if(g.est==MAGIA&&(g.xx[Math.max(0,g.mag)]&X_MUEVE)!=0){ mueve(o,g,d,dx,dz,q); o.b=0; return; }
        if(!g.libre())return;
        if(resp>0){ // respuesta en curso
            if(--respT<=0){resp=0;} else { if(resp==1){o.b=B_GUARDIA;return;} if(resp==2){o.b=B_ESQUIVE;o.x=-dz*lado;o.z=dx*lado;resp=0;return;} if(resp==3){o.b=B_GOLPE;resp=0;return;} if(resp==4){o.x=-dz*lado;o.z=dx*lado;return;} } }
        // reflejos: una sola tirada por cada accion que ve empezar
        if(id!=respId&&(ve==GOLPE||ve==FUERTE||ve==MAGIA||ve==SELLO)){ respId=id; float pr=p[2]*(1+.25f*p[7]*(ve==MAGIA?fMag:fGol)); if(g.ciega>0)pr*=.6f; if(riv.bas>0&&BAS[riv.bas][0][5]==1&&ve==GOLPE)pr*=d<5?.75f:.2f; float ra=BAS[riv.bas][0][3]+1.1f; if(azar()<pr){
                if(ve==GOLPE&&d<ra){resp=1;respT=22+(int)(azar()*10);} else if(ve==FUERTE&&d<ra+.4f){resp=azar()<.80f?2:4;respT=16;} else if(ve==SELLO){resp=1;respT=Math.max(8,46-vt);}
                else if(ve==MAGIA&&vm>=0){float[] z=riv.hz[vm];int tp=(int)z[0];float falta=z[3]-vt; if(real<1.75f&&falta>8&&(riv.xx[vm]&X_ARMADURA)==0&&azar()<p[8]){resp=3;respT=4;} else if((tp==LINEA||tp==ARMA||tp==ONDA||tp==EMBISTE)&&d<z[5]+1.4f){ boolean ro=(riv.xx[vm]&X_ROMPE)!=0; if(falta<9){resp=azar()<(ro?.95f:.6f)?2:1;respT=18;} else {resp=ro?4:1;respT=(int)falta+12;} } } if(resp>0){lado=azar()<.5f?1:-1;decideResp(o,dx,dz);return;} } }
        float ta=am[k]-R; if(am[k]<990&&ta>-6&&ta<15){ if(!amDec){amDec=true;amVisto=azar()<p[2]*1.05f?1:0;} if(amVisto==1){ if(ta<9&&g.cdEsq==0&&azar()<.62f){resp=0;o.b=B_ESQUIVE;float sx=ax[k],sz=az[k];if(sx*sx+sz*sz<.05f||azar()<.4f){sx=-dz*lado;sz=dx*lado;}o.x=sx;o.z=sz;amVisto=0;return;} if(ta>=9){o.x=ax[k];o.z=az[k];return;} resp=1;respT=12;decideResp(o,dx,dz);amVisto=0;return;} } else amDec=false;
        // castigo: el rival quedo descubierto
        boolean desc=(ve==FUERTE&&vt>28)||(ve==MAGIA&&vm>=0&&vt>riv.hz[vm][3]+3)||(ve==GOLPE&&vt>13)||(ve==ESQUIVE&&vt>18)||riv.frena>8; if(id!=castId){castId=id;castOk=azar()<p[8];}
        if((desc||ve==TRABADO||ve==AIRE&&riv.y>.2f)&&castOk){ if(g.anillo>=33&&g.sella==0&&(ve==TRABADO||d<6)&&q.dom==0){o.b=B_SELLO;return;} if(g.unico>=100&&g.sella==0&&real<6.5f&&(ve==TRABADO&&riv.dur-riv.t>34||ve!=TRABADO&&azar()<.45f)){o.b=B_UNICO;return;} if(real<al-.1f&&!tira){o.b=ve==TRABADO&&azar()<.35f?B_FUERTE:B_GOLPE;return;} int b=mejor(q,g,d,ve==TRABADO?TRABADO:ve==AIRE?AIRE:HERIDO); if(b>=0){o.b=B_H1<<b;return;} if(tira&&real<al){o.b=B_GOLPE;return;} o.x=dx;o.z=dz; return; }
        if(g.vida<35&&!g.formaUsada&&azar()<.02f+p[8]*.2f){o.b=B_FORMA;return;} if(q.rasga>=100&&q.rota==0&&azar()<.004f+p[8]*.03f){o.b=B_RASGA;return;}
        if(--pensar>0){mueve(o,g,d,dx,dz,q);return;}
        pensar=(int)(p[6]*(.7f+.6f*azar())); if(ladoT--<=0){lado=azar()<.5f?1:-1;ladoT=2+(int)(azar()*4);}
        if(azar()<p[1]){ plan=azar()<.5f?0:1+(int)(azar()*3); planT=pensar; mueve(o,g,d,dx,dz,q); if(azar()<.35f)o.b=azar()<.5f?B_GOLPE:B_H1<<(int)(azar()*3); return; } // se equivoca
        float te=p[9],mv=-1e9f; int op=0; float obj=tira?Math.max(3.2f,Math.min(IDEAL[car],al-.5f)):IDEAL[car]; if(g.tinta<18&&g.n!=31&&!tira)obj=Math.min(obj,1.4f); if(g.n==31)obj=1.6f; boolean piso=ve==TUMBADO; boolean mudo=g.sella>0;
        float[] u={ // 0 nada, 1 golpe, 2 cargado, 3 nada, 4..6 magia, 7 sello, 8 guardia
            1.4f+(car==C_GUARDIA?.6f:0), real<alcance&&!piso?(tira?4.6f:6.0f)-(ve==GUARDIA?3.4f:0)+(car==C_AGRESOR?1:0)+(mudo?2:0):-9, real<B[B.length-1][3]+.4f&&!piso?2.6f+(ve==GUARDIA?4.6f:0)+p[7]*fGua*5+(g.temp>40&&g.n==28?2:0):-9, g.unico>=100&&g.sella==0&&!piso&&ve!=UNICO?(d>1.8f&&d<9?6.2f:2.5f)+(ve==GUARDIA?3.5f:0)+(ve==MAGIA?1.5f:0):-99, valor(q,g,0,d,ve,vt),valor(q,g,1,d,ve,vt),valor(q,g,2,d,ve,vt), g.anillo>=33&&g.sella==0&&!piso&&(q.dom==0||q.domI!=yo)?(ve==GUARDIA?4.5f:9.5f)+(riv.vida<30?4:0)+(q.dom>0?6:0):-99, real<2.6f?(car==C_GUARDIA?3.4f:1.8f)+p[7]*fGol*2.2f:-3};
        for(int i=0;i<u.length;i++){float v=u[i]+(azar()+azar()-1)*te;if(v>mv){mv=v;op=i;}}
        plan=d>obj+.5f?1:d<obj-.8f?2:3; if(azar()<.18f)plan=3; if(tira&&azar()<.3f)plan=3; planT=pensar;
        switch(op){case 1:o.b=B_GOLPE;break;case 2:o.b=B_FUERTE;break;case 3:o.b=B_UNICO;break;case 4:case 5:case 6:o.b=B_H1<<(op-4);break;case 7:o.b=B_SELLO;break;case 8:resp=1;respT=10+(int)(azar()*16);o.b=B_GUARDIA;break;default:mueve(o,g,d,dx,dz,q);}
    }
    void decideResp(Mando o,float dx,float dz){ if(resp==1)o.b=B_GUARDIA; else if(resp==2){o.b=B_ESQUIVE;o.x=-dz*lado;o.z=dx*lado;resp=0;} else if(resp==3){o.b=B_GOLPE;resp=0;} else if(resp==4){o.x=-dz*lado;o.z=dx*lado;} }
    int mejor(Pelea q,Mago g,float d,int ve){int b=-1;float v=1.5f;for(int h=0;h<3;h++){float w=valor(q,g,h,d,ve,0)+(azar()-.5f)*p[9];if(w>v){v=w;b=h;}}return b;}
    void mueve(Mando o,Mago g,float d,float dx,float dz,Pelea q){ float a=plan==1?1:plan==2?-1:0,l=plan==3?.9f:plan==2?.55f:.22f; o.x=dx*a-dz*lado*l;o.z=dz*a+dx*lado*l; float r=raiz(g.x*g.x+g.z*g.z); if(r>RADIO-1.2f&&plan!=1){o.x-=g.x/r*.9f;o.z-=g.z/r*.9f;} // sale del borde
        for(Cosa c:q.c)if(c.viva&&c.de!=yo&&c.t>p[0]&&(c.tipo==ZONA||c.tipo==TRAMPA||c.tipo==MURO)&&c.id!=201){float x=g.x+o.x*.5f-c.x,z=g.z+o.z*.5f-c.z,e=raiz(x*x+z*z);if(e<c.ra+.5f&&azar()<.4f+p[8]*.6f){o.x+=x/(e+.01f)*1.3f;o.z+=z/(e+.01f)*1.3f;}} }
}
