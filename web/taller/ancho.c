// Seis cielos propios para OrionOS Remote: uno por estrella. Todo calculado, sin fotos de nadie.
#include <stdio.h>
#include <stdlib.h>
#include <math.h>
#include <string.h>
#include <pthread.h>
#include <stdint.h>
typedef struct{float x,y,z;} V; static inline V v(float a,float b,float c){V r={a,b,c};return r;} static inline V ad(V a,V b){return v(a.x+b.x,a.y+b.y,a.z+b.z);} static inline V mu(V a,float k){return v(a.x*k,a.y*k,a.z*k);} static inline V mm(V a,V b){return v(a.x*b.x,a.y*b.y,a.z*b.z);} static inline V mx(V a,V b,float t){return ad(mu(a,1-t),mu(b,t));}
static inline float cl(float x,float a,float b){return x<a?a:x>b?b:x;} static inline float ss(float a,float b,float x){x=cl((x-a)/(b-a),0,1);return x*x*(3-2*x);}
static inline uint32_t h3(int x,int y,int z){uint32_t h=(uint32_t)x*374761393u+(uint32_t)y*668265263u+(uint32_t)z*2147483647u;h=(h^(h>>13))*1274126177u;h^=h>>16;h*=2246822519u;return h^(h>>13);}
static inline float gr(uint32_t h,float x,float y,float z){h&=15;float u=h<8?x:y,w=h<4?y:(h==12||h==14)?x:z;return((h&1)?-u:u)+((h&2)?-w:w);}
static float no(float x,float y,float z){int X=(int)floorf(x),Y=(int)floorf(y),Z=(int)floorf(z);x-=X;y-=Y;z-=Z;float u=x*x*x*(x*(x*6-15)+10),w=y*y*y*(y*(y*6-15)+10),t=z*z*z*(z*(z*6-15)+10);
#define G(a,b,c) gr(h3(X+a,Y+b,Z+c),x-a,y-b,z-c)
float a=G(0,0,0),b=G(1,0,0),c=G(0,1,0),d=G(1,1,0),e=G(0,0,1),f=G(1,0,1),g=G(0,1,1),i=G(1,1,1);a+=(b-a)*u;c+=(d-c)*u;e+=(f-e)*u;g+=(i-g)*u;a+=(c-a)*w;e+=(g-e)*w;return a+(e-a)*t;}
static float fb(float x,float y,float z,int o){float s=0,a=.5,n=0;for(int i=0;i<o;i++){s+=a*no(x,y,z);n+=a;float X=x*1.62f+y*1.18f+3.1f;y=y*1.62f-x*1.18f+7.7f;x=X;z=z*2.01f+1.3f;a*=.52f;}return s/n;}
static float rd(float x,float y,float z,int o){float s=0,a=.5,n=0,p=1;for(int i=0;i<o;i++){float k=1-fabsf(no(x,y,z))*1.75f;k=k<0?0:k;k*=k;s+=a*k*p;n+=a;p=cl(k*1.6f,0,1);float X=x*1.66f+y*1.12f+1.7f;y=y*1.66f-x*1.12f+9.2f;x=X;z=z*2.03f+5.1f;a*=.52f;}return s/n;}
#ifndef W
#define W 2000
#define H 1180
#endif
#ifndef DX
#define DX 0.f
#endif
static float *F; static int cual;
static float dens(float x,float y,float s,float f,float w){float a=fb(x*f+s,y*f,s*.7f,5),b=fb(x*f+5.2f,y*f+s+1.3f,s,5);return fb(x*f+w*a+s,y*f+w*b,s*1.3f,8);}
static V gas(float x,float y,float s,float f,float w,float lx,float ly,V fria,V media,V borde,float lo,float hi){ // gas con luz lateral: el borde que mira a la estrella se enciende
  float d=dens(x,y,s,f,w),dx=lx-x,dy=ly-y,r=sqrtf(dx*dx+dy*dy)+1e-4f,e=.012f/f*2.2f,d2=dens(x+dx/r*e,y+dy/r*e,s,f,w);float m=ss(lo,hi,d),luz=cl((d-d2)*9.f,0,1.6f),lej=1/(1+r*r*5.5f);float fil=rd(x*f*1.7f+d*1.4f+s,y*f*1.7f+d*1.1f,s*2,7);
  V c=mu(mx(fria,media,cl(m*1.2f*lej*1.7f,0,1)),m*(.35f+1.0f*fil)*(.32f+1.25f*lej));return ad(c,mu(borde,luz*m*(1-m*.45f)*(.18f+1.5f*lej)*(.4f+fil)));}
static V px(float x,float y){ // x: 0..0.45  y: 0..1
  V c=v(0,0,0);
  if(cual==0){ // Rigel: nebulosa azul de reflexion
    float lx=.335f,ly=.135f,r=hypotf(x-lx,y-ly);c=v(.0045f,.0072f,.0175f);c=ad(c,mu(v(.010f,.018f,.050f),ss(1.f,0.f,y)*.8f));
    c=ad(c,mu(gas(x,y,3.7f,3.1f,1.35f,lx,ly,v(.02f,.05f,.16f),v(.12f,.30f,.86f),v(.42f,.66f,1.f),-.12f,.34f),.95f));c=ad(c,mu(gas(x*1.1f,y*1.1f,11.3f,5.6f,1.1f,lx*1.1f,ly*1.1f,v(.05f,.05f,.17f),v(.22f,.30f,.80f),v(.55f,.70f,1.f),.02f,.42f),.5f));
    float po=ss(.02f,.34f,dens(x,y,21.f,2.3f,1.6f));c=mu(c,1-.74f*po);c=ad(c,mu(v(.32f,.52f,1.f),.0032f/(r*r+.0042f)));c=ad(c,mu(v(.75f,.86f,1.f),.00018f/(r*r+.00006f)));
    float ax=fabsf(x-lx),ay=fabsf(y-ly);c=ad(c,mu(v(.55f,.72f,1.f),.55f*(expf(-ay*760)*expf(-ax*26)+expf(-ax*760)*expf(-ay*26))));
  }else if(cual==1){ // Betelgeuse: el borde de una supergigante
    float cx=.44f,cy=.055f,R=.215f,dx=x-cx,dy=y-cy,r=hypotf(dx,dy);c=v(.0135f,.0052f,.0045f);c=ad(c,mu(v(.060f,.014f,.006f),ss(.95f,0,y)));
    c=ad(c,mu(gas(x,y,8.1f,2.9f,1.5f,cx,cy,v(.09f,.022f,.012f),v(.62f,.16f,.05f),v(1.f,.42f,.14f),-.10f,.36f),.62f));float po=ss(.0f,.34f,dens(x,y,33.f,2.6f,1.5f));c=mu(c,1-.72f*po);
    if(r<R){float z=sqrtf(R*R-r*r)/R,X=dx/R,Y=dy/R;float a=fb(X*2.3f,Y*2.3f,z*2.3f+4,6),g=rd(X*4.6f+a*1.6f,Y*4.6f+a,z*4.6f,7),g2=fb(X*13.f+a*3,Y*13.f,z*13.f,5);float t=cl(.40f+.75f*a+.62f*(g-.36f)+.20f*g2,0,1.25f),l=.20f+.80f*powf(z,.62f);V k=mx(mx(v(.55f,.05f,.008f),v(1.25f,.30f,.045f),cl(t*1.45f,0,1)),v(1.9f,1.0f,.36f),cl(t*1.7f-.85f,0,1));c=mu(k,l*1.05f);c=ad(c,mu(v(1.3f,.32f,.06f),powf(1-z,5)*.75f));}
    else{float an=atan2f(dy,dx),e=(r-R)/R,pr=rd(cosf(an)*3.4f,sinf(an)*3.4f,e*2.2f+3,6);c=ad(c,mu(v(1.35f,.34f,.07f),expf(-e*(9.f-5.5f*pr))*(.22f+.9f*pr)));c=ad(c,mu(v(.95f,.20f,.045f),.050f/(e*4.2f+.16f)*expf(-e*1.5f)));}
  }else if(cual==2){ // Nebulosa de Orion: nucleo rosa, alas magenta, borde verdeagua
    float lx=.225f,ly=.215f,r=hypotf((x-lx)*1.0f,(y-ly)*.92f);c=v(.0085f,.0042f,.0145f);float wx=fb(x*4,y*4,2,5)*.10f,wy=fb(x*4+9,y*4,5,5)*.10f,rr=hypotf(x-lx+wx,(y-ly+wy)*.86f);
    V m=gas(x,y,5.3f,3.4f,1.7f,lx,ly,v(.10f,.03f,.15f),v(.95f,.17f,.52f),v(1.f,.55f,.78f),-.16f,.30f);c=ad(c,mu(m,1.05f*expf(-rr*2.1f)+.12f));V t=gas(x*1.05f,y*1.05f,17.9f,3.9f,1.4f,lx,ly,v(.012f,.07f,.10f),v(.10f,.50f,.52f),v(.45f,.95f,.90f),-.02f,.36f);c=ad(c,mu(t,.75f*ss(.05f,.24f,rr)*expf(-rr*2.2f)));
    float po=ss(-.02f,.32f,dens(x,y,41.f,3.0f,1.9f));c=mu(c,1-.80f*po*ss(.0f,.12f,rr));c=ad(c,mu(v(1.f,.62f,.78f),.0042f/(rr*rr+.0085f)*(.55f+.6f*rd(x*9,y*9,1,6))));c=ad(c,mu(v(1.f,.86f,.92f),.00035f/(r*r+.0006f)));
  }else if(cual==3){ // Bellatrix: planeta de hielo con anillos
    float cx=.335f,cy=.175f,R=.118f,dx=x-cx,dy=y-cy,r=hypotf(dx,dy);c=v(.0032f,.0088f,.0115f);c=ad(c,mu(gas(x,y,6.6f,2.7f,1.6f,.02f,.02f,v(.006f,.055f,.075f),v(.04f,.36f,.42f),v(.40f,.92f,.95f),-.06f,.36f),.60f));float po=ss(.0f,.34f,dens(x,y,27.f,2.5f,1.5f));c=mu(c,1-.70f*po);
    float ca=.906f,sa=.4226f,rx=dx*ca+dy*sa,ry=(-dx*sa+dy*ca)/.27f,q=hypotf(rx,ry)/R;int delante=(-dx*sa+dy*ca)>0;float an=0;V ac=v(0,0,0);if(q>1.32f&&q<2.32f){float b=.52f+.48f*no(q*34,1,2)+.30f*no(q*90,4,1);an=ss(1.32f,1.38f,q)*ss(2.32f,2.24f,q)*cl(b,0,1)*(1-.90f*expf(-powf((q-1.92f)/.030f,2)))*.62f;float som=(rx*.62f+(-dx*sa+dy*ca)*.0f>0&&fabsf(-dx*sa+dy*ca)<R*.96f&&!delante)?.20f:1;ac=mu(mx(v(.30f,.66f,.72f),v(.80f,.95f,.96f),cl(b,0,1)),.60f*som);}
    if(r<R){float z=sqrtf(R*R-r*r)/R,X=dx/R,Y=dy/R,L=cl(-X*.70f-Y*.42f+z*.36f,0,1),Yr=-X*sa+Y*ca;float ba=fb(X*.8f+3,Yr*5.6f+.8f*fb(X*2.4f,Y*2.4f,z*2,4),z*.7f,6);V k=mx(v(.05f,.30f,.38f),v(.52f,.88f,.92f),cl(.5f+1.1f*ba,0,1));c=mu(k,powf(L,1.15f)*1.15f);c=ad(c,mu(v(.35f,.95f,1.f),powf(1-z,3.2f)*L*1.25f));if(delante&&an>0)c=ad(mu(c,1-an*.92f),mu(ac,an));}
    else{float e=(r-R)/R;c=ad(c,mu(v(.18f,.70f,.80f),.16f*expf(-e*7.5f)*cl(.55f-dx/R*.55f-dy/R*.35f,0,1)));if(an>0)c=ad(mu(c,1-an*.8f),mu(ac,an));}
  }else if(cual==4){ // Saiph: el brazo de la galaxia
    float a=.72f,ux=x*cosf(a)+y*sinf(a),uy=-x*sinf(a)+y*cosf(a)+.045f;uy+=.030f*fb(ux*3,uy*3,1,4);float b=expf(-uy*uy/.0085f),b2=expf(-uy*uy/.045f);c=v(.0062f,.0052f,.0165f);float n=.5f+.9f*fb(ux*5,uy*9,3,8);
    c=ad(c,mu(mx(v(.20f,.15f,.62f),v(.62f,.42f,.95f),cl(n,0,1)),b*.62f*(.4f+n)));c=ad(c,mu(v(.10f,.07f,.30f),b2*.55f));c=ad(c,mu(v(1.f,.78f,.92f),b*b*b*.30f*cl(n,0,1)*ss(.62f,.10f,ux)));
    float po=rd(ux*3.4f+2,uy*7.5f+.7f*fb(ux*4,uy*4,7,5),4,8),pp=ss(.30f,.62f,po)*expf(-powf((uy-.006f)/.050f,2));c=mu(c,1-.90f*pp);c=ad(c,mu(v(.32f,.08f,.10f),pp*(1-pp)*.55f*b));
    V m=gas(x,y,9.4f,4.2f,1.3f,.05f,.10f,v(.03f,.02f,.10f),v(.45f,.16f,.62f),v(.80f,.52f,1.f),.05f,.42f);c=ad(c,mu(m,.42f));
  }else{ // Eclipse: corona de plata
    float cx=.225f,cy=.205f,R=.083f,dx=x-cx,dy=y-cy,r=hypotf(dx,dy),e=(r-R)/R,an=atan2f(dy,dx);if(e>0){float s=0;for(int i=0;i<3;i++){float f=5.f+i*7.f;s+=(.55f/(i+1))*rd(cosf(an)*f*.42f+i*3,sinf(an)*f*.42f,e*(.55f-.12f*i)+i*5.f,6);}float eq=.62f+.55f*powf(fabsf(cosf(an-.35f)),2.2f);float k=expf(-e*(2.5f-1.5f*s)/eq);c=ad(c,mu(v(.90f,.94f,1.f),k*(.10f+.95f*s*s)*.95f));c=ad(c,mu(v(.80f,.88f,1.f),.020f/(e*e*2.2f+.030f)*expf(-e*2.0f)));c=ad(c,mu(v(1.f,.45f,.42f),expf(-e*58)*.55f*(.4f+.9f*rd(cosf(an)*7,sinf(an)*7,2,4))));}
      float da=hypotf(x-(cx+R*.735f),y-(cy-R*.700f)),fu=ss(-.045f,.0f,e);c=ad(mu(c,1),mu(mu(v(1.f,1.f,1.f),.0000165f/(da*da+.0000060f)+.00042f/(da*da+.0016f)*.55f),fu));}
  return mu(c,(float[]){.60f,.86f,.50f,.86f,.50f,.95f}[cual]);}
static void *hilo(void*p){int k=(int)(long)p;for(int j=k;j<H;j+=2)for(int i=0;i<W;i++){V c=px((i+.5f)/H-DX,(j+.5f)/H);float*q=F+3*(j*W+i);q[0]=c.x;q[1]=c.y;q[2]=c.z;}return 0;}
static uint32_t sd=1; static float rn(){sd^=sd<<13;sd^=sd>>17;sd^=sd<<5;return(sd>>8)/16777216.f;}
static void pinta(float x,float y,float s,V c,float ha){int r=(int)(ha>0?90*ha+8:s*5+2);for(int j=(int)y-r;j<=y+r;j++)for(int i=(int)x-r;i<=x+r;i++){if(i<0||j<0||i>=W||j>=H)continue;float dx=i+.5f-x,dy=j+.5f-y,d=dx*dx+dy*dy,k=expf(-d/(2*s*s));if(ha>0){k+=ha*.11f/(1+d*.055f)*ss(r*r,0,d);k+=ha*.42f*(expf(-fabsf(dx)*1.5f-fabsf(dy)*.090f/ha)+expf(-fabsf(dy)*1.5f-fabsf(dx)*.090f/ha));}float*q=F+3*(j*W+i);q[0]+=c.x*k;q[1]+=c.y*k;q[2]+=c.z*k;}}
static float cu(float x){x=x<0?0:x;x=(x*(2.51f*x+.03f))/(x*(2.43f*x+.59f)+.14f);return powf(cl(x,0,1),1/2.2f);}
int main(int c,char**a){cual=atoi(a[1]);F=calloc(W*H*3,4);pthread_t t[2];for(long i=0;i<2;i++)pthread_create(t+i,0,hilo,(void*)i);for(int i=0;i<2;i++)pthread_join(t[i],0);
  sd=77+cual*991;V tn[6]={{.80f,.88f,1.f},{1.f,.84f,.72f},{1.f,.86f,.95f},{.82f,.97f,1.f},{.90f,.86f,1.f},{1.f,1.f,1.f}};int n=(cual==4?8200:cual==5?2300:4300)*W/1080*H/2400*13/10;
  float ex=cual==1?.44f:cual==3?.335f:cual==5?.225f:-9,ey=cual==1?.055f:cual==3?.175f:.205f,er=cual==1?.222f:cual==3?.120f:cual==5?.110f:0;
  for(int i=0;i<n;i++){float x=rn()*W,y=rn()*H;if(ex>-1&&hypotf(x/H-DX-ex,y/H-ey)<er)continue;if(cual==4&&i<5200){float u=rn()*1.2f-.1f,g=(rn()+rn()+rn()-1.5f)*.11f;x=(u*.752f-(g-.045f)*.659f+DX)*H;y=(u*.659f+(g-.045f)*.752f)*H;if(x<0||x>=W||y<0||y>=H)continue;}float m=powf(rn(),7.5f),b=.055f+1.05f*m;float te=rn();V k=mx(tn[cual],te<.16f?v(1.f,.76f,.56f):te<.5f?v(.72f,.84f,1.f):v(1,1,1),.55f);pinta(x,y,.55f+.62f*m,mu(k,b),0);}
  for(int i=0;i<(cual==5?9:20);i++){float x=rn()*W,y=rn()*H;if(ex>-1&&hypotf(x/H-DX-ex,y/H-ey)<er+.02f)continue;pinta(x,y,1.05f+.5f*rn(),mu(mx(tn[cual],v(1,1,1),.4f),.55f+.45f*rn()),.10f+.16f*rn());}
  FILE*f=fopen(a[2],"wb");fprintf(f,"P6\n%d %d\n255\n",W,H);uint8_t*L=malloc(W*3);for(int j=0;j<H;j++){float y=(j+.5f)/H,vi=1-.42f*ss(.38f,.98f,y);for(int i=0;i<W;i++){float*q=F+3*(j*W+i),x=(i+.5f)/W-.5f,v2=vi*(1-.30f*x*x*2);for(int k=0;k<3;k++){float g=(rn()+rn()-1.f)*.85f;L[i*3+k]=(uint8_t)cl(cu(q[k]*v2*.92f)*255+g+.5f,0,255);}}fwrite(L,1,W*3,f);}fclose(f);return 0;}
