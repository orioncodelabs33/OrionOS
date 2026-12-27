package arcanum;
import static arcanum.G.*;
/** Lo que se ve de un mago en este cuadro: pose, lugar, luces y efectos sobre el cuerpo. */
public final class Luchador {
    Cuerpo c; int n; final float[] P=new float[Cuerpo.NP],F=new float[Cuerpo.NH*12],H=new float[Cuerpo.NH*12],R=new float[12]; float x,y,z,giro,cab,lad,e=1; /** cabeceo y rolido de todo el cuerpo */ float vx,vy,vz,t; final float[] vi=new float[4],ti=new float[4]; float osc=1; float dis; final float[] dic={1,.7f,.4f}; boolean ver=true,fantasma,sombra=true; float respira; final float[] pt=new float[3];
    Anim an=new Anim(); /** como agarra lo que lleva: 0 puños, 1 pesada, 2 larga, 3 baston en la izquierda */ int estilo; float ks=1,kr=1,ke=1; // luz de ambiente, contraluz y brillo
    void pon(Cuerpo q,int n){c=q;this.n=n;estilo=Anim.ESTILO[n];System.arraycopy(q.pose,0,P,0,Cuerpo.NP);}
    /** calcula huesos y piel; dt para el retraso de las telas */
    void arma(float dt,float px,float py,float pz){ t+=dt; respira=.007f*sin(t*1.9f+n); c.huesos(P,respira,F); float cg=cos(giro),sg=sin(giro),cc=cos(cab),sc=sin(cab),cl=cos(lad),sl=sin(lad); // giro (Y) * cabeceo (X) * rolido (Z), girando a la altura de la cadera
        float a00=cg*cl+sg*sc*sl,a01=-cg*sl+sg*sc*cl,a02=sg*cc,a10=cc*sl,a11=cc*cl,a12=-sc,a20=-sg*cl+cg*sc*sl,a21=sg*sl+cg*sc*cl,a22=cg*cc; float hy=.93f; R[0]=a00*e;R[1]=a01*e;R[2]=a02*e;R[4]=a10*e;R[5]=a11*e;R[6]=a12*e;R[8]=a20*e;R[9]=a21*e;R[10]=a22*e; R[3]=x-R[1]*hy;R[7]=y+hy*e-R[5]*hy;R[11]=z-R[9]*hy; c.piel(F,R,H);
        if(dt>0){ float k=lim(dt*9,0,1),vx_=(x-px)/dt,vy_=(y-py)/dt,vz_=(z-pz)/dt; vx+=(lim(vx_,-9,9)-vx)*k;vy+=(lim(vy_,-9,9)-vy)*k;vz+=(lim(vz_,-9,9)-vz)*k; } vi[0]=-vx*.075f;vi[1]=-vy*.05f;vi[2]=-vz*.075f;vi[3]=t; }
    /** punto del cuerpo en el mundo, dado en la pose propia */ float[] punto(int b,float px,float py,float pz){ Cuerpo.punto(H,b,px,py,pz,pt,0); return pt; }
    /** centro de un hueso en el mundo */ float[] hueso(int b){ int o=b*12; float a=F[o+3],q=F[o+7],r=F[o+11]; pt[0]=R[0]*a+R[1]*q+R[2]*r+R[3];pt[1]=R[4]*a+R[5]*q+R[6]*r+R[7];pt[2]=R[8]*a+R[9]*q+R[10]*r+R[11]; return pt; }
    /** derecho y quieto: al volver de una pelea no queda acostado ni teñido */ void parado(){ cab=lad=0; vx=vy=vz=0; dis=0; tinte(0,0,0,0); }
    void tinte(float r,float g,float b,float a){ti[0]=r;ti[1]=g;ti[2]=b;ti[3]=a;}
}
