package arcanum;
/** La definicion se acomoda sola: 1 = 1280x720, .75 = 960x540.
 *  Cada medio segundo cuenta cuantos cuadros se perdieron (sin contar el peor: un tiron suelto no es falta de fuerza).
 *  Si se pierden, baja lo justo; si sobra, sube de a poquito; y si al subir se pasa, espera cada vez mas antes de volver a probar.
 *  Si el chip tiene reloj propio, ademas se sabe cuanto trabajo en cada cuadro: baja antes de perder cuadros y vuelve a la imagen entera apenas pasa el esfuerzo. */
public final class Ritmo {
    static final int N=30; static final float PISO=.75f;
    public float ms=1000/60f, defi=1; public boolean corto; float techo=1; private float suma,peor; private int n,feo,limpio,aguarda,tiro,gracia,piso;
    double sumD; int nD;
    void empieza(float d){ defi=Math.max(PISO,Math.min(1,d)); techo=1; suma=peor=0; n=feo=limpio=aguarda=piso=0; tiro=6; gracia=45; peso=0; quieto=0; racha=0; descanso=0; reloj=false; corto=false; sumD=0; nD=0; }
    // ---- con el reloj del chip
    private float base=4.2f/16.667f; /** fijo: milisegundos del cuadro que no dependen de la definicion */ public void modo(float fijo,float t){base=fijo/16.667f;tope=t;} /** cuanto del cuadro se deja usar; se aprende solo y queda para la proxima pelea */ float tope=.9f; private float peso,quieto,suG; private int nG; private int racha,prueba=5,descanso; public boolean hubo; public boolean reloj;
    /** gpu: milisegundos que trabajo el chip en un cuadro que se dibujo con la definicion e */
    public void mide(float gpu,float e){ if(gpu<=0||gpu>200)return; reloj=hubo=true; suG+=gpu/ms; nG++; float a=Math.max(.05f,gpu/ms-base)/(e*e); /* sube enseguida; afloja en medio segundo */ peso=a>peso?peso+(a-peso)*.6f:peso+(a-peso)*.045f; }
    private void conReloj(){ if(peso<=0)return; float q=G.raiz(Math.max(.01f,(tope-base)/peso)); q=Math.max(PISO,Math.min(1,q)); if(q<defi-.006f){defi=Math.max(q,defi-.05f);quieto=.25f;} else if(quieto>0)quieto-=ms/1000; else if(q>defi+.012f)defi=Math.min(q,defi+.012f); }
    /** cada medio segundo: si igual se pierden cuadros, deja usar menos; si va perfecto y no llega a la imagen entera, deja usar un poco mas */
    private void aprende(boolean mal,boolean limpia){ if(mal){ racha=0; if(defi<PISO+.02f&&tope<.8f)return; tope=Math.max(.74f,tope-.07f); if(descanso==0)prueba=Math.min(40,prueba*2); descanso=prueba; }
        else if(limpia){ if(descanso>0){descanso--;return;} if(++racha>=4&&defi<.995f&&tope<1.12f)tope+=.015f; if(racha>50)prueba=5; } else racha=0; }
    public float tope(){return reloj?tope:0;}
    float media(){ return nD<300?-1:(float)(sumD/nD); }
    /** dt en segundos; devuelve la definicion que toca */
    float paso(float dt){ if(gracia>0){gracia--;return defi;} sumD+=defi; nD++; if(reloj)conReloj(); float t=dt*1000; suma+=t; if(t>peor)peor=t; if(++n<N)return defi;
        float todo=suma/ms-N, firme=(suma-peor)/ms-(N-1); n=0; suma=peor=0;
        boolean mal=firme>=.9f; if(!mal&&todo>=.9f){ if(++feo>=2)mal=true; } else if(!mal)feo=0;
        if(reloj){ float me=nG>0?suG/nG:1; suG=0;nG=0; if(mal&&me<.74f)mal=false; /* se perdieron cuadros pero el chip andaba suelto: no fue por la imagen */ aprende(mal,todo<.5f); if(mal){ feo=limpio=0; if(defi<PISO+.02f){if(++piso>=2)corto=true;} else piso=0; } else if(todo<.5f&&++limpio>=8){corto=false;piso=0;} return defi; }
        if(mal){ float q=Math.max(firme,.9f); feo=limpio=0; if(defi<=PISO+.001f){ if(++piso>=2)corto=true; } else piso=0;
            if(techo-defi<.045f&&aguarda==0&&techo<1)tiro=Math.min(40,tiro*2); else if(aguarda==0&&techo>=1)tiro=6;
            defi=Math.max(PISO,defi-Math.min(.14f,.012f+.038f*q)); techo=defi; aguarda=tiro; }
        else if(todo<.5f){ limpio++; if(limpio>=8){corto=false;piso=0;} if(aguarda>0)aguarda--; else if(defi>=techo-.001f&&techo<1){ techo=Math.min(1,techo+.03f); }
            if(aguarda==0&&limpio>=2&&defi<techo){ defi=Math.min(techo,defi+.015f); if(defi>=techo-.001f)aguarda=3; } }
        return defi; }
}
