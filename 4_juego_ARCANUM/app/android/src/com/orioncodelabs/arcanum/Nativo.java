package com.orioncodelabs.arcanum;
/** Puente a las dos funciones de video que Java no trae (ver nativo/arc.c). Si no estan, el juego usa el camino comun. */
final class Nativo { static final boolean OK; static { boolean k=false; try{ System.loadLibrary("arc"); k=true; }catch(Throwable e){ android.util.Log.w("ARCANUM","sin arc: "+e); } OK=k; } static native int abre(); static native void textura(int t,int n); static native void fondo(int n,int f,int w,int h); }
