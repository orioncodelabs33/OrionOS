precision highp float;
attribute vec3 aP; attribute vec4 aS; attribute vec3 aC;   // posicion, (tipo, azar, tamano, fase), color
uniform float uT,uA,uPx,uFuerza,uGiro,uEner,uNiv,uRad,uFlu,uGal,uOnda,uZoom;
uniform vec3 uTin,uTin2; uniform mat3 uCam;
varying vec4 vC; varying float vK;
vec3 rotY(vec3 p,float a){float c=cos(a),s=sin(a);return vec3(p.x*c+p.z*s,p.y,p.z*c-p.x*s);}
vec3 rotX(vec3 p,float a){float c=cos(a),s=sin(a);return vec3(p.x,p.y*c-p.z*s,p.y*s+p.z*c);}
vec3 rem(vec3 p,float t){return vec3(sin(p.y*3.1+t)+cos(p.z*2.7-t*.8),sin(p.z*3.3-t*.9)+cos(p.x*2.9+t*.7),sin(p.x*3.0+t*.8)+cos(p.y*2.6-t));}
void main(){
  float tipo=aS.x,az=aS.y,fase=aS.w,sz=aS.z,br=1.; vec3 p=aP,col=aC;
  if(tipo<.5){ // cascara: corrientes, picos de voz y, al pensar, se abre en galaxia
    vec3 u=normalize(p); float cap=length(p);
    vec3 q=rotY(p,uGiro*(1.+.35*(az-.5))); q=rotX(q,.25*sin(uGiro*.23)); vec3 d=normalize(q);
    float f1=dot(rem(d*1.7,uT*.32),vec3(.34)),f2=dot(rem(d*3.9+4.,uT*.55),vec3(.34));
    float cor=smoothstep(.15,.95,abs(f2)); // rios de luz
    float pico=pow(max(0.,sin(d.x*5.+uT*2.1)*sin(d.y*6.-uT*1.7)*sin(d.z*5.+uT*1.3)),1.4);
    float ola=sin(acos(clamp(d.y,-1.,1.))*9.-uT*6.)*.5+.5;
    q*=uRad*(1.+.020*f1+.013*f2*(1.+2.*uEner)+uNiv*(.10*pico*2.+.035*ola)+.018*sin(uT*.9));
    q+=vec3(f2,sin(uT*1.3+fase*6.28),f1)*.012*(1.+2.*uEner);
    float k=0.,rg=1.,dg=0.; p=q;
    if(uGal>.004){ // galaxia espiral de dos brazos
    float r=.05+1.42*pow(az,.70),b=floor(fase*2.)*3.14159,ds=(fract(fase*2.)-.5); ds=ds*abs(ds)*4.; // mas polvo en el centro del brazo
    float bul=step(fract(fase*53.),.16); float a=b+2.35*log(r+.16)*1.45+ds*(1.25-.45*r)-uT*.62+.06*sin(uT*.7+fase*40.); a=mix(a,fase*37.7-uT*1.1,bul); r=mix(r,r*.42,bul);
    vec3 g=vec3(cos(a)*r,(fract(fase*37.)-.5)*.10*exp(-r*1.2)+.02*sin(a*3.+uT),sin(a)*r); g=rotX(g,.95); g.xy=mat2(.97,-.24,.24,.97)*g.xy;
    k=smoothstep(0.,1.,clamp(uGal*1.5-az*.5,0.,1.)); p=mix(q,g*uRad*1.10,k); rg=r; dg=ds; }
    float tw=.55+.45*sin(uT*(1.+3.*az)+fase*6.28);
    br=(.20+.95*cor)*(.55+.75*tw)*(1.+1.3*uNiv*(pico*2.+ola*.6)); br=mix(br,(.42+1.0*exp(-rg*1.8))*(.6+.6*tw)*(1.-.5*abs(dg)),k);
    col=mix(col,mix(uTin,uTin2,clamp(.35+.8*f1+.5*pico,0.,1.)),.80); col=mix(col,vec3(1.,.95,.88),k*exp(-rg*2.6)*.8);
    if(k<.98){ float bor=clamp(length(p.xy)/uRad,0.,1.1); br*=mix(.16+1.75*bor*bor*bor*bor,1.,k); }
    sz*=1.+.5*cor;
  } else if(tipo<1.5){ // polvo que corre por las lineas de Orion
    p=rotY(p,.46*sin(uT*.31)); p=rotX(p,.10*sin(uT*.23)); p+=rem(p*5.,uT*1.1+fase*6.)*(.007+.012*uEner+.016*uNiv); p*=.90+.10*uNiv;
    float u=fract(az+uT*uFlu),v=fract(az*.5+uT*uFlu*1.7); br=1.5+2.2*pow(sin(u*3.1416),3.)+4.*smoothstep(.93,1.,v)+.6*uNiv; br*=1.-.55*uGal; col=mix(col,vec3(1.),.35);
  } else if(tipo<2.5){ // las estrellas de Orion
    p=rotY(p,.46*sin(uT*.31)); p=rotX(p,.10*sin(uT*.23)); p*=.90+.10*uNiv; br=1.25+.18*sin(uT*2.3+fase*6.28)+.55*uNiv; sz*=1.45+.30*uNiv;
  } else if(tipo<3.5){ // discos de polvo con orbita kepleriana
    float r=length(p.xz),a=fase*6.28318+uT*(.55/pow(r,1.5))*(1.+2.*uEner); float den=.55+.45*sin(a*2.+r*7.-uT*.3);
    p=vec3(cos(a)*r,p.y*(1.+uNiv)+.018*sin(a*4.+uT*1.3),sin(a)*r); p=rotX(p,.36+.07*sin(uT*.17)); p.xy=mat2(.945,-.326,.326,.945)*p.xy; p*=uRad*(1.+.05*uNiv);
    br=(.35+.8*az)*den; col=mix(col,mix(uTin,uTin2,clamp((r-1.15)*2.,0.,1.)),.6);
  } else if(tipo<4.5){ // estrellas lejanas con paralaje
    p=rotY(p,uT*.006); br=.45+.55*sin(uT*(.6+2.*az)+fase*6.28); br*=br;
  } else { // chispas que salen al hablar y entran al escuchar
    float v=fract(az+uT*(.10+.22*fase)); float s=mix(v,1.-v,step(uOnda,0.)); p*=uRad*(1.02+s*.75*abs(uOnda)); p+=rem(p*2.,uT+fase*5.)*.05*s;
    br=abs(uOnda)*sin(v*3.1416)*(.35+1.6*uNiv); col=mix(col,uTin2,.7);
  }
  p=uCam*p; float d=3.3-p.z; float f=2.62*uZoom/d; gl_Position=vec4(p.x*f*uA,-p.y*f,0.,1.);
  if(tipo<.5||(tipo>2.5&&tipo<3.5)){ float prof=clamp((p.z+1.3)/2.6,0.,1.); br*=.30+1.05*prof; }
  float df=tipo<3.5&&(tipo<.5||tipo>2.5)?abs(p.z-.55)*.42:0.; float s=uPx*sz*f*.42,s2=max(1.25,s*(1.+df)); br*=(s*s)/(s2*s2)*uFuerza;
  gl_PointSize=min(s2,300.); vec3 c=max(col*br,0.); // la curva de cine se aplica aca, por particula, y no por pixel
  if(uFuerza>.9) c=1.-exp(-1.05*pow(c,vec3(.85))); vC=vec4(c,1.); vK=tipo;
}
