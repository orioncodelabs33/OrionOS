package arcanum;
import static arcanum.G.*; import android.opengl.GLES30;
/** La imagen donde se dibuja la pelea antes de la pasada final. En la TV los bordes x4 se resuelven adentro del chip (no gastan memoria ni ancho de banda); si el aparato no puede, se copian aparte. */
final class Escena {
    final int W,H; int t; private int f,fr,rc,rd; final boolean chip; private static final int FB=GLES30.GL_FRAMEBUFFER,RB=GLES30.GL_RENDERBUFFER,CA=GLES30.GL_COLOR_ATTACHMENT0,DA=GLES30.GL_DEPTH_ATTACHMENT; private static final int[] TIRA={DA};
    Escena(Plata p,int w,int h){ W=w;H=h; int[] x=new int[1]; t=gen(); GLES30.glBindTexture(T2,t); GLES30.glTexStorage2D(T2,1,GLES30.GL_RGBA8,w,h); par(GLES30.GL_TEXTURE_MIN_FILTER,GLES30.GL_LINEAR,GLES30.GL_TEXTURE_MAG_FILTER,GLES30.GL_LINEAR,GLES30.GL_TEXTURE_WRAP_S,GLES30.GL_CLAMP_TO_EDGE,GLES30.GL_TEXTURE_WRAP_T,GLES30.GL_CLAMP_TO_EDGE); memTex+=w*h*4;
        GLES30.glGenRenderbuffers(1,x,0); rd=x[0]; GLES30.glBindRenderbuffer(RB,rd); GLES30.glGenFramebuffers(1,x,0); f=x[0]; GLES30.glBindFramebuffer(FB,f); boolean c=false;
        if(p.enChip()){ p.fondoChip(4,GLES30.GL_DEPTH_COMPONENT24,w,h); p.texturaChip(t,4); GLES30.glFramebufferRenderbuffer(FB,DA,RB,rd); c=GLES30.glCheckFramebufferStatus(FB)==GLES30.GL_FRAMEBUFFER_COMPLETE&&GLES30.glGetError()==0; }
        chip=c; if(!c){ GLES30.glRenderbufferStorageMultisample(RB,4,GLES30.GL_DEPTH_COMPONENT24,w,h); GLES30.glGenRenderbuffers(1,x,0); rc=x[0]; GLES30.glBindRenderbuffer(RB,rc); GLES30.glRenderbufferStorageMultisample(RB,4,GLES30.GL_RGBA8,w,h); GLES30.glFramebufferRenderbuffer(FB,CA,RB,rc); GLES30.glFramebufferRenderbuffer(FB,DA,RB,rd); GLES30.glGenFramebuffers(1,x,0); fr=x[0]; GLES30.glBindFramebuffer(FB,fr); GLES30.glFramebufferTexture2D(FB,CA,T2,t,0); GLES30.glBindFramebuffer(FB,f); int e=GLES30.glCheckFramebufferStatus(FB); if(e!=GLES30.GL_FRAMEBUFFER_COMPLETE)throw new RuntimeException("escena "+e); } GLES30.glBindFramebuffer(FB,0); }
    void usa(int w,int h){ GLES30.glBindFramebuffer(FB,f); GLES30.glViewport(0,0,w,h); }
    void cierra(int w,int h){ if(!chip){ GLES30.glBindFramebuffer(GLES30.GL_READ_FRAMEBUFFER,f); GLES30.glBindFramebuffer(GLES30.GL_DRAW_FRAMEBUFFER,fr); GLES30.glBlitFramebuffer(0,0,w,h,0,0,w,h,GLES30.GL_COLOR_BUFFER_BIT,GLES30.GL_NEAREST); GLES30.glBindFramebuffer(FB,f); } GLES30.glInvalidateFramebuffer(FB,1,TIRA,0); }
}
