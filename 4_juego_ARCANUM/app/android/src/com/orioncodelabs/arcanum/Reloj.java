package com.orioncodelabs.arcanum;
import android.opengl.GLES30; import arcanum.Ritmo;
/** El reloj del propio chip grafico: cuantos milisegundos trabajo en la escena de cada cuadro, asi la definicion baja solo en el momento justo y vuelve enseguida.
 *  Se mide hasta antes de pasar a la ventana: esa ultima pasada espera al televisor y no dice nada del esfuerzo.
 *  Si el chip no lo tiene, o contesta cosas raras, no hace nada y el juego se acomoda contando cuadros perdidos, como antes. */
final class Reloj {
    static final int T=0x88BF,CORTE=0x8FBB,N=8; private final int[] q=new int[N],x=new int[1]; private final float[] e=new float[N]; private int w,r,raro; private boolean abierto; boolean va; float suma,peor; int n;
    void abre(boolean quiere,Ritmo m){ String s=GLES30.glGetString(GLES30.GL_EXTENSIONS); boolean hay=s!=null&&s.contains("GL_EXT_disjoint_timer_query"); va=quiere&&hay; if(va){ while(GLES30.glGetError()!=0); GLES30.glGenQueries(N,q,0); GLES30.glGetIntegerv(CORTE,x,0); if(GLES30.glGetError()!=0)va=false; } m.modo(2.2f,.86f); android.util.Log.i("ARCANUM","reloj del chip: "+(va?"si":hay?"apagado":"no tiene")); }
    void empieza(float esc){ if(!va||w-r>=N-1)return; GLES30.glBeginQuery(T,q[w%N]); e[w%N]=esc; abierto=true; }
    void termina(){ if(!abierto)return; GLES30.glEndQuery(T); w++; abierto=false; }
    void lee(Ritmo m){ if(!va||r==w)return; GLES30.glGetIntegerv(CORTE,x,0); boolean corte=x[0]!=0;
        while(r<w){ int k=r%N; GLES30.glGetQueryObjectuiv(q[k],GLES30.GL_QUERY_RESULT_AVAILABLE,x,0); if(x[0]==0)break; GLES30.glGetQueryObjectuiv(q[k],GLES30.GL_QUERY_RESULT,x,0); r++; if(corte)continue; float ms=(x[0]&0xffffffffL)/1e6f;
            if(ms<.3f||ms>150){ if(++raro>400){ va=false; m.reloj=false; android.util.Log.i("ARCANUM","reloj del chip: no sirve ("+ms+" ms)"); return; } continue; } if(raro>0)raro--; suma+=ms; n++; if(ms>peor)peor=ms; m.mide(ms,e[k]); } }
    String dice(){ if(!va)return ""; String s=String.format(java.util.Locale.US," chip %.1f max %.1f",n>0?suma/n:0,peor); suma=peor=0; n=0; return s; }
}
