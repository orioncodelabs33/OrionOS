package arcanum;
import android.opengl.GLES30; import java.util.*;
/** juega los 33 capitulos solo (un cerebro hace de persona) y saca una foto en el medio de cada uno */
public class PruebaHistoria { public static void corre(Plata p,int fbo,String[] a) throws Exception { Juego g=new Juego(p); g.prepara(); g.arranca(); g.va(Juego.MENU); for(int i=0;i<40;i++)g.paso(); int de=Integer.parseInt(a[1]),ha=Integer.parseInt(a[2]); int niv=a.length>3?Integer.parseInt(a[3]):2; int im=1;
    for(int n=de;n<=ha;n++){ g.modo=Juego.HISTORIA; g.hechas=33; g.luego=null; g.abreCap(n); for(int i=0;i<40;i++)g.paso(); if(g.est==Juego.COPIA){ g.finCopia(); for(int i=0;i<40;i++)g.paso(); } g.tecla(0,5); for(int i=0;i<40;i++)g.paso(); String r=""; int t=0; boolean foto=false; long z=System.nanoTime(); g.bot=new Cerebro(0,g.mg[0],Cerebro.P[niv],n*77); int rd=0;
        while(g.est!=Juego.RESULTADO&&t<60*400){ if(g.ronda!=rd){rd=g.ronda; g.bot=new Cerebro(0,g.mg[0],Cerebro.P[niv],n*77+rd);} g.paso(); t++; if(n==1&&g.hi.cuenta==3&&t%60==0)g.lb[0]=0; if(!foto&&g.est==Juego.PELEA&&g.fase==1&&g.faT>420+n*7&&g.d.cine==0){ foto=true; g.cuadro(1/60f,fbo); GLES30.glFinish(); GLES30.foto("/tmp/l"+(im++)+".ppm",1280,720); } }
        if(!foto){ g.cuadro(1/60f,fbo); GLES30.glFinish(); GLES30.foto("/tmp/l"+(im++)+".ppm",1280,720); }
        System.out.printf("cap %2d  %-34s %s en %5.1f s, ronda %d, fin %d, pantalla %d, %.2f ms%n",n,g.hi.c[n].titulo,g.est==Juego.RESULTADO?(g.ganador==0?"gana  ":"pierde"):"NO TERMINA",t/60f,g.ronda,g.hi.fin,g.est,(System.nanoTime()-z)/1e6/Math.max(1,t)); }
    System.out.println("error "+GLES30.glGetError()); } }
