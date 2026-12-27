precision highp float;
attribute vec3 aP;    // posicion en la forma actual
attribute vec3 aQ;    // posicion en la forma siguiente
attribute vec4 aS;    // tipo, azar, tamano, fase
attribute vec3 aC;    // color
uniform float uT,uA,uPx,uEsc,uGiro,uDif,uEner,uNiv,uRad,uFlu,uMo,uFig,uAni,uInc,uRol,uQui,uTam;
uniform vec3 uTin;
varying vec4 vC; varying float vK;
vec3 rotY(vec3 p,float a){float c=cos(a),s=sin(a);return vec3(p.x*c+p.z*s,p.y,p.z*c-p.x*s);}
vec3 rotX(vec3 p,float a){float c=cos(a),s=sin(a);return vec3(p.x,p.y*c-p.z*s,p.y*s+p.z*c);}
vec3 rotZ(vec3 p,float a){float c=cos(a),s=sin(a);return vec3(p.x*c-p.y*s,p.x*s+p.y*c,p.z);}
vec3 remolino(vec3 p,float t){return vec3(sin(p.y*3.1+t)+cos(p.z*2.7-t*.8),sin(p.z*3.3-t*.9)+cos(p.x*2.9+t*.7),sin(p.x*3.0+t*.8)+cos(p.y*2.6-t));}
void main(){
  float tipo=aS.x,az=aS.y,fase=aS.w; float mo=smoothstep(0.,1.,clamp(uMo*1.35-az*.35,0.,1.)); vec3 p=mix(aP,aQ,mo); float br=1.,sz=aS.z; vec3 col=aC;
  p+=normalize(remolino(aP*2.+fase*5.,fase*6.)+.001)*sin(mo*3.1416)*.20;       // al cambiar de forma el polvo vuela, no se desliza
  float lat=.5+.5*sin(uT*1.1);
  if(tipo<.5){
    float n=dot(remolino(p*1.3,uT*.55+fase),vec3(.33));
    p=rotY(p,(uGiro+uDif*(az-.5))*(1.-uQui)); p=rotX(p,(.22*sin(uT*.05)+uInc)*(1.-uQui)); p=rotZ(p,uRol*(1.-uQui));
    float onda=sin(p.y*6.+uT*5.)*uNiv*.10+sin(p.x*9.-uT*7.+fase)*uNiv*.06;
    p*=uRad*(1.+.014*n+.015*lat+onda*(1.-uQui)+az*az*az*.10*uEner);
    p+=remolino(p*2.,uT*.9+fase*2.)*.012*(1.+2.2*uEner)*(1.-.6*uQui);
    br=.42+.85*pow(.5+.5*sin(uT*(1.2+3.*az)+fase*6.28),2.); br*=1.05+1.0*uNiv; col=mix(col,uTin,.62);
  } else if(tipo<1.5){
    p=rotY(p,.42*sin(uT*.35)); p+=remolino(p*5.,uT*1.1+fase*6.)*(.010+.016*uEner+.02*uNiv); p*=.92+.10*uNiv;
    float u=fract(az+uT*uFlu); br=(.35+1.0*pow(sin(u*3.1416),2.))*uFig; col=mix(col,uTin,.35);
  } else if(tipo<2.5){
    p=rotY(p,.42*sin(uT*.35)); p*=.92+.10*uNiv; br=(.85+.15*sin(uT*2.3+fase*6.28)+.5*uNiv)*uFig; sz*=(1.+.25*uNiv)*(.3+.7*uFig);
  } else if(tipo<3.5){
    float a=fase*6.28318+uT*(.25+.35*az)*(1.+2.2*uEner); float r=length(p.xz); p=vec3(cos(a)*r,p.y+.03*sin(a*3.+uT),sin(a)*r); p=rotX(p,.42+.12*sin(uT*.2)); p.xy=mat2(.94,-.34,.34,.94)*p.xy; p*=uRad*(1.+.05*uNiv);
    br=(.45+.75*az)*uAni; col=mix(col,uTin,.55);
  } else {
    p=rotY(p,uT*.08+fase); p*=.55+.25*uNiv; br=(.5+.5*lat)*(1.-.75*uQui); col=mix(col,uTin,.75);
  }
  float d=2.9-p.z; float f=2.35/d*uTam; gl_Position=vec4(p.x*f*.86*uA,-p.y*f*.86,0.,1.);
  float prof=clamp((p.z+1.2)/2.4,0.,1.); if(tipo<.5||tipo>2.5&&tipo<3.5) br*=mix(.26+1.15*prof*prof,1.1,uQui);
  if(tipo<.5){ float bor=clamp(length(p.xy)/uRad,0.,1.1); float esf=uFig*(1.-uQui); br*=mix(1.,.20+1.45*bor*bor*bor,esf); sz*=.82+.30*bor; }
  gl_PointSize=min(uPx*sz*f*uEsc,512.); vC=vec4(col,br); vK=tipo;
}
