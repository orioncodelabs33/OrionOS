precision highp float;
attribute vec3 aP;    // posicion base (esfera unidad o figura de Orion)
attribute vec4 aS;    // tipo, azar, tamano, fase
attribute vec3 aC;    // color
uniform float uT,uA,uPx,uEsc,uGiro,uEner,uNiv,uRad,uFlu;
uniform vec3 uTin;
varying vec4 vC; varying float vK;
vec3 rotY(vec3 p,float a){float c=cos(a),s=sin(a);return vec3(p.x*c+p.z*s,p.y,p.z*c-p.x*s);}
vec3 rotX(vec3 p,float a){float c=cos(a),s=sin(a);return vec3(p.x,p.y*c-p.z*s,p.y*s+p.z*c);}
vec3 remolino(vec3 p,float t){ // campo suave sin divergencia aparente
  return vec3(sin(p.y*3.1+t)+cos(p.z*2.7-t*.8),sin(p.z*3.3-t*.9)+cos(p.x*2.9+t*.7),sin(p.x*3.0+t*.8)+cos(p.y*2.6-t));
}
void main(){
  float tipo=aS.x,az=aS.y,fase=aS.w; vec3 p=aP; float br=1.,sz=aS.z; vec3 col=aC;
  float lat=.5+.5*sin(uT*1.1);
  if(tipo<.5){ // polvo de la cascara
    float n=dot(remolino(p*1.3,uT*.55+fase),vec3(.33));
    float vel=1.+.6*(az-.5); p=rotY(p,uGiro*vel); p=rotX(p,.22*sin(uGiro*.31));
    float onda=sin(p.y*6.+uT*5.)*uNiv*.10+sin(p.x*9.-uT*7.+fase)*uNiv*.06;
    p*=uRad*(1.+.014*n+.015*lat+onda+az*az*az*.10*uEner);
    p+=remolino(p*2.,uT*.9+fase*2.)*.012*(1.+2.2*uEner);
    br=.42+.85*pow(.5+.5*sin(uT*(1.2+3.*az)+fase*6.28),2.); br*=1.05+1.0*uNiv; col=mix(col,uTin,.62);
  } else if(tipo<1.5){ // polvo que corre por las lineas de Orion
    p=rotY(p,.42*sin(uT*.35)); p+=remolino(p*5.,uT*1.1+fase*6.)*(.010+.016*uEner+.02*uNiv); p*=.92+.10*uNiv;
    float u=fract(az+uT*uFlu); br=.35+1.0*pow(sin(u*3.1416),2.); col=mix(col,uTin,.35);
  } else if(tipo<2.5){ // las estrellas de Orion
    p=rotY(p,.42*sin(uT*.35)); p*=.92+.10*uNiv; br=.85+.15*sin(uT*2.3+fase*6.28)+.5*uNiv; sz*=1.+.25*uNiv;
  } else if(tipo<3.5){ // anillos de polvo en orbita
    float a=fase*6.28318+uT*(.25+.35*az)*(1.+2.2*uEner); float r=length(p.xz); p=vec3(cos(a)*r,p.y+.03*sin(a*3.+uT),sin(a)*r); p=rotX(p,.42+.12*sin(uT*.2)); p.xy=mat2(.94,-.34,.34,.94)*p.xy; p*=uRad*(1.+.05*uNiv);
    br=.45+.75*az; col=mix(col,uTin,.55);
  } else { // velos de nebulosa
    p=rotY(p,uGiro*.5+fase); p*=.55+.25*uNiv; br=.5+.5*lat; col=mix(col,uTin,.75);
  }
  float d=2.9-p.z; float f=2.35/d; gl_Position=vec4(p.x*f*.86*uA,-p.y*f*.86,0.,1.);
  float prof=clamp((p.z+1.2)/2.4,0.,1.); if(tipo<.5||tipo>2.5&&tipo<3.5) br*=.26+1.15*prof*prof;
  if(tipo<.5){ float bor=clamp(length(p.xy)/uRad,0.,1.1); br*=.20+1.45*bor*bor*bor; sz*=.82+.30*bor; }
  gl_PointSize=min(uPx*sz*f*uEsc,512.); vC=vec4(col,br); vK=tipo;
}
