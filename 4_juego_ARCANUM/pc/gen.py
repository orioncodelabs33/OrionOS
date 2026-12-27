"""Genera android.opengl.GLES30 para la PC: mismas llamadas que en la TV, servidas por ANGLE + SwiftShader."""
F='''v glActiveTexture i
v glAttachShader i i
v glBindBuffer i i
v glBindFramebuffer i i
v glBindRenderbuffer i i
v glBindTexture i i
v glBindVertexArray i
v glBindAttribLocation i i s
v glBlendFunc i i
v glBlendFuncSeparate i i i i
v glBlendEquation i
v glBufferData i i b i
v glBufferSubData i i i b
i glCheckFramebufferStatus i
v glClear i
v glClearColor f f f f
v glColorMask z z z z
v glCompileShader i
v glCompressedTexImage2D i i i i i i i b
i glCreateProgram
i glCreateShader i
v glCullFace i
v glDeleteBuffers i I
v glDeleteFramebuffers i I
v glDeleteTextures i I
v glDeleteProgram i
v glDeleteVertexArrays i I
v glDeleteShader i
v glDeleteRenderbuffers i I
v glDepthFunc i
v glDepthMask z
v glDisable i
v glDrawArrays i i i
v glDrawElements i i i o
v glDrawArraysInstanced i i i i
v glDrawElementsInstanced i i i o i
v glDrawBuffers i I
v glEnable i
v glEnableVertexAttribArray i
v glDisableVertexAttribArray i
v glFinish
v glFlush
v glFramebufferTexture2D i i i i i
v glFramebufferRenderbuffer i i i i
v glFrontFace i
v glGenBuffers i I
v glGenFramebuffers i I
v glGenTextures i I
v glGenVertexArrays i I
v glGenRenderbuffers i I
v glGenerateMipmap i
i glGetError
v glGetIntegerv i I
v glGetProgramiv i i I
v glGetShaderiv i i I
i glGetUniformLocation i s
v glInvalidateFramebuffer i i I
v glLinkProgram i
v glPixelStorei i i
v glPolygonOffset f f
v glReadPixels i i i i i i b
v glRenderbufferStorage i i i i
v glScissor i i i i
v glTexImage2D i i i i i i i i b
v glTexParameteri i i i
v glTexStorage2D i i i i i
v glTexSubImage2D i i i i i i i i b
v glUniform1f i f
v glUniform1i i i
v glUniform2f i f f
v glUniform3f i f f f
v glUniform4f i f f f f
v glUniform1fv i i G
v glUniform2fv i i G
v glUniform3fv i i G
v glUniform4fv i i G
v glUniformMatrix4fv i i z G
v glUseProgram i
v glVertexAttribPointer i i i z i o
v glVertexAttribDivisor i i
v glViewport i i i i'''
J={'i':'int','f':'float','z':'boolean','s':'String','b':'java.nio.Buffer','I':'int[]','G':'float[]','o':'int','v':'void'}; C={'i':'jint','f':'jfloat','z':'jboolean','s':'jstring','b':'jobject','I':'jintArray','G':'jfloatArray','o':'jint','v':'void'}; R={'i':'int','f':'float','z':'unsigned char','s':'const char*','b':'const void*','I':'int*','G':'const float*','o':'const void*','v':'void'}
K=dict(FALSE=0,TRUE=1,POINTS=0,LINES=1,LINE_STRIP=3,TRIANGLES=4,TRIANGLE_STRIP=5,ZERO=0,ONE=1,SRC_COLOR=0x300,ONE_MINUS_SRC_COLOR=0x301,SRC_ALPHA=0x302,ONE_MINUS_SRC_ALPHA=0x303,DST_ALPHA=0x304,ONE_MINUS_DST_ALPHA=0x305,DST_COLOR=0x306,ONE_MINUS_DST_COLOR=0x307,CULL_FACE=0xB44,BLEND=0xBE2,DEPTH_TEST=0xB71,SCISSOR_TEST=0xC11,POLYGON_OFFSET_FILL=0x8037,NO_ERROR=0,CW=0x900,CCW=0x901,FRONT=0x404,BACK=0x405,BYTE=0x1400,UNSIGNED_BYTE=0x1401,SHORT=0x1402,UNSIGNED_SHORT=0x1403,INT=0x1404,UNSIGNED_INT=0x1405,FLOAT=0x1406,HALF_FLOAT=0x140B,VERTEX_SHADER=0x8B31,FRAGMENT_SHADER=0x8B30,COMPILE_STATUS=0x8B81,LINK_STATUS=0x8B82,NEVER=0x200,LESS=0x201,EQUAL=0x202,LEQUAL=0x203,GREATER=0x204,ALWAYS=0x207,VENDOR=0x1F00,RENDERER=0x1F01,VERSION=0x1F02,EXTENSIONS=0x1F03,NEAREST=0x2600,LINEAR=0x2601,NEAREST_MIPMAP_NEAREST=0x2700,LINEAR_MIPMAP_NEAREST=0x2701,NEAREST_MIPMAP_LINEAR=0x2702,LINEAR_MIPMAP_LINEAR=0x2703,TEXTURE_MAG_FILTER=0x2800,TEXTURE_MIN_FILTER=0x2801,TEXTURE_WRAP_S=0x2802,TEXTURE_WRAP_T=0x2803,TEXTURE_2D=0xDE1,TEXTURE_CUBE_MAP=0x8513,TEXTURE0=0x84C0,CLAMP_TO_EDGE=0x812F,REPEAT=0x2901,MIRRORED_REPEAT=0x8370,FRAMEBUFFER=0x8D40,RENDERBUFFER=0x8D41,COLOR_ATTACHMENT0=0x8CE0,DEPTH_ATTACHMENT=0x8D00,FRAMEBUFFER_COMPLETE=0x8CD5,NONE=0,ARRAY_BUFFER=0x8892,ELEMENT_ARRAY_BUFFER=0x8893,STREAM_DRAW=0x88E0,STATIC_DRAW=0x88E4,DYNAMIC_DRAW=0x88E8,DEPTH_BUFFER_BIT=0x100,COLOR_BUFFER_BIT=0x4000,RGB=0x1907,RGBA=0x1908,RED=0x1903,RG=0x8227,R8=0x8229,RG8=0x822B,RGB8=0x8051,RGBA8=0x8058,RGB565=0x8D62,DEPTH_COMPONENT=0x1902,DEPTH_COMPONENT16=0x81A5,DEPTH_COMPONENT24=0x81A6,TEXTURE_COMPARE_MODE=0x884C,TEXTURE_COMPARE_FUNC=0x884D,COMPARE_REF_TO_TEXTURE=0x884E,PACK_ALIGNMENT=0xD05,UNPACK_ALIGNMENT=0xCF5,TEXTURE_MAX_LEVEL=0x813D,TEXTURE_BASE_LEVEL=0x813C,SAMPLES=0x80A9,COLOR=0x1800,DEPTH=0x1801,MAX=0x8008,FUNC_ADD=0x8006,TEXTURE_SWIZZLE_R=0x8E42,TEXTURE_SWIZZLE_A=0x8E45,COMPRESSED_RGB8_ETC2=0x9274,COMPRESSED_RGBA8_ETC2_EAC=0x9278,COMPRESSED_R11_EAC=0x9270,R11F_G11F_B10F=0x8C3A,MAX_TEXTURE_SIZE=0xD33)
j=['package android.opengl;','/** Solo para probar en la PC. En la TV se usa la clase de Android. */','public class GLES30 {']+['    public static final int GL_%s=%d;'%(k,v) for k,v in K.items()]; c=['#include <jni.h>','#include <dlfcn.h>','#include <stdio.h>','#include <stdlib.h>','#include <string.h>','static void*gl; static void*S(const char*n){void*p=dlsym(gl,n);if(!p)fprintf(stderr,"falta %s\\n",n);return p;}']; P='Java_android_opengl_GLES30_'
for l in F.split('\n'):
    r,n,*a=l.split(); ps=[];cp=[];call=[];pre='';post='';typ=[]
    for i,t in enumerate(a):
        x='a%d'%i; ps.append(J[t]+' '+x); 
        if t in'IG': ps.append('int o%d'%i)
        cp.append(C[t]+' '+x); typ.append(R[t])
        if t in'IG': cp.append('jint o%d'%i); f='Int' if t=='I' else 'Float'; ct='jint' if t=='I' else 'jfloat'; pre+=f'{ct}*p{i}=(*e)->GetPrimitiveArrayCritical(e,{x},0);'; post=f'(*e)->ReleasePrimitiveArrayCritical(e,{x},p{i},0);'+post; call.append(f'({R[t]})(p{i}+o{i})')
        elif t=='s': pre+=f'const char*p{i}=(*e)->GetStringUTFChars(e,{x},0);'; post=f'(*e)->ReleaseStringUTFChars(e,{x},p{i});'+post; call.append(f'p{i}')
        elif t=='b': pre+=f'char*p{i}={x}?(char*)(*e)->GetDirectBufferAddress(e,{x}):0;'; call.append(f'p{i}')
        elif t=='o': call.append(f'(const void*)(long){x}')
        else: call.append(x)
    if 'b' in a: # respeta la posicion del buffer como Android
        k=a.index('b'); j.append(f'    static native {J[r]} n_{n}({", ".join(ps)});'); j.append(f'    public static {J[r]} {n}({", ".join(ps)}){{ n_{n}({", ".join("tr(a%d)"%i if t=="b" else "a%d"%i for i,t in enumerate(a))}); }}'); jn='n_1'+n
    else: j.append(f'    public static native {J[r]} {n}({", ".join(ps)});'); jn=n
    c.append(f'JNIEXPORT {C[r]} JNICALL {P}{jn}(JNIEnv*e,jclass k{"," if cp else ""}{",".join(cp)}){{static {R[r]}(*f)({",".join(typ) or "void"});if(!f)f=S("{n}");{pre}{"int r=" if r=="i" else ""}f({",".join(call)});{post}{"return r;" if r=="i" else ""}}}')
j+=['    static java.nio.Buffer tr(java.nio.Buffer b){ if(b==null)return null; return ((java.nio.ByteBuffer)b).slice(); }','    public static native void glShaderSource(int s,String t);','    public static native String glGetShaderInfoLog(int s);','    public static native String glGetProgramInfoLog(int s);','    public static native String glGetString(int s);','    public static native boolean abre(String dir,int w,int h,int ms);','    public static native void foto(String f,int w,int h);','    public static native int lienzoMS(int w,int h,int s);','}']
c.append('''JNIEXPORT void JNICALL Java_android_opengl_GLES30_glShaderSource(JNIEnv*e,jclass k,jint s,jstring t){static void(*f)(unsigned,int,const char*const*,const int*);if(!f)f=S("glShaderSource");const char*p=(*e)->GetStringUTFChars(e,t,0);f(s,1,&p,0);(*e)->ReleaseStringUTFChars(e,t,p);}
JNIEXPORT jstring JNICALL Java_android_opengl_GLES30_glGetShaderInfoLog(JNIEnv*e,jclass k,jint s){static void(*f)(unsigned,int,int*,char*);if(!f)f=S("glGetShaderInfoLog");char b[8000]={0};f(s,7999,0,b);return (*e)->NewStringUTF(e,b);}
JNIEXPORT jstring JNICALL Java_android_opengl_GLES30_glGetProgramInfoLog(JNIEnv*e,jclass k,jint s){static void(*f)(unsigned,int,int*,char*);if(!f)f=S("glGetProgramInfoLog");char b[8000]={0};f(s,7999,0,b);return (*e)->NewStringUTF(e,b);}
JNIEXPORT jstring JNICALL Java_android_opengl_GLES30_glGetString(JNIEnv*e,jclass k,jint s){static const unsigned char*(*f)(unsigned);if(!f)f=S("glGetString");return (*e)->NewStringUTF(e,(const char*)f(s));}
typedef void*P_;
JNIEXPORT jboolean JNICALL Java_android_opengl_GLES30_abre(JNIEnv*e,jclass k,jstring d,jint w,jint h,jint ms){const char*p=(*e)->GetStringUTFChars(e,d,0);char q[600];snprintf(q,600,"libEGL.so.1");void*eg=dlopen(q,RTLD_NOW|RTLD_GLOBAL);snprintf(q,600,"libGLESv2.so.2");gl=dlopen(q,RTLD_NOW|RTLD_GLOBAL);if(!eg||!gl){fprintf(stderr,"%s\\n",dlerror());return 0;}
 P_(*gp)(int,P_,const long*)=dlsym(eg,"eglGetPlatformDisplay");int(*ini)(P_,int*,int*)=dlsym(eg,"eglInitialize");int(*cc)(P_,const int*,P_*,int,int*)=dlsym(eg,"eglChooseConfig");P_(*ctx)(P_,P_,P_,const int*)=dlsym(eg,"eglCreateContext");P_(*pb)(P_,P_,const int*)=dlsym(eg,"eglCreatePbufferSurface");int(*mc)(P_,P_,P_,P_)=dlsym(eg,"eglMakeCurrent");int(*ge)(void)=dlsym(eg,"eglGetError");
 P_ dp=gp(0x31DD,0,0);int a,b;if(!ini(dp,&a,&b)){fprintf(stderr,"egl init %x\\n",ge());return 0;}int ca[]={0x3024,8,0x3023,8,0x3022,8,0x3021,8,0x3025,24,0x3040,0x40,0x3033,1,0x3032,ms>0,0x3031,ms,0x3038};P_ cf;int n=0;if(!cc(dp,ca,&cf,1,&n)||!n){fprintf(stderr,"config %x\\n",ge());return 0;}int xa[]={0x3098,3,0x3038};P_ x=ctx(dp,cf,0,xa);int sa[]={0x3057,w,0x3056,h,0x3038};P_ s=pb(dp,cf,sa);if(!mc(dp,s,s,x)){fprintf(stderr,"current %x\\n",ge());return 0;}return 1;}
static unsigned rf[2],fm;
JNIEXPORT jint JNICALL Java_android_opengl_GLES30_lienzoMS(JNIEnv*e,jclass k,jint w,jint h,jint sm){void(*gf)(int,unsigned*)=S("glGenFramebuffers");void(*gr)(int,unsigned*)=S("glGenRenderbuffers");void(*bf)(unsigned,unsigned)=S("glBindFramebuffer");void(*br)(unsigned,unsigned)=S("glBindRenderbuffer");void(*st)(unsigned,int,unsigned,int,int)=S("glRenderbufferStorageMultisample");void(*fr)(unsigned,unsigned,unsigned,unsigned)=S("glFramebufferRenderbuffer");unsigned r[3];gf(2,rf);gr(3,r);fm=rf[0];bf(0x8D40,rf[0]);br(0x8D41,r[0]);st(0x8D41,sm,0x8058,w,h);fr(0x8D40,0x8CE0,0x8D41,r[0]);br(0x8D41,r[1]);st(0x8D41,sm,0x81A6,w,h);fr(0x8D40,0x8D00,0x8D41,r[1]);bf(0x8D40,rf[1]);br(0x8D41,r[2]);st(0x8D41,0,0x8058,w,h);fr(0x8D40,0x8CE0,0x8D41,r[2]);bf(0x8D40,0);return rf[0];}
JNIEXPORT void JNICALL Java_android_opengl_GLES30_foto(JNIEnv*e,jclass k,jstring fn,jint w,jint h){void(*f)(int,int,int,int,unsigned,unsigned,void*)=S("glReadPixels");void(*bf)(unsigned,unsigned)=S("glBindFramebuffer");void(*bl)(int,int,int,int,int,int,int,int,unsigned,unsigned)=S("glBlitFramebuffer");unsigned char*b=malloc(w*h*4);if(fm){bf(0x8CA8,rf[0]);bf(0x8CA9,rf[1]);bl(0,0,w,h,0,0,w,h,0x4000,0x2600);bf(0x8D40,rf[1]);}f(0,0,w,h,0x1908,0x1401,b);const char*p=(*e)->GetStringUTFChars(e,fn,0);FILE*o=fopen(p,"wb");fprintf(o,"P6\\n%d %d\\n255\\n",w,h);for(int y=h-1;y>=0;y--)for(int x=0;x<w;x++)fwrite(b+(y*w+x)*4,1,3,o);fclose(o);free(b);if(fm)bf(0x8D40,rf[0]);}''')
open('src/android/opengl/GLES30.java','w').write('\n'.join(j)); open('glshim.c','w').write('\n'.join(c)); print(len(F.split('\n')),'funciones')
