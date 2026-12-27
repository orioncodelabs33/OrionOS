package arcanum;
import android.opengl.GLES30;
public class PruebaMedir { public static void corre(Plata p,int fbo,String[] a) throws Exception { Juego.CORTO=a.length>1; if(a.length>2)Juego.CUAL=a[2].equals("dos")?2:3; Juego g=new Juego(p); g.prepara(); g.arranca(); g.va(Juego.MENU); for(int i=0;i<40;i++)g.paso(); Vista.DESTINO=fbo; int[] n={0}; g.medir(()->{ GLES30.glFinish(); if(n[0]++%62==61)GLES30.foto("/tmp/l"+(n[0]/62)+".ppm",1280,720); }); System.out.println("error "+GLES30.glGetError()); } }
