precision highp float; attribute vec3 aR; // angulo, lado(0/1), cual anillo
uniform float uT,uA,uRad,uNiv,uEner,uZoom,uGal; uniform mat3 uCam; varying vec3 vR; varying float vB;
vec3 rx(vec3 p,float a){float c=cos(a),s=sin(a);return vec3(p.x,p.y*c-p.z*s,p.y*s+p.z*c);} vec3 rz(vec3 p,float a){float c=cos(a),s=sin(a);return vec3(p.x*c-p.y*s,p.x*s+p.y*c,p.z);} vec3 ry(vec3 p,float a){float c=cos(a),s=sin(a);return vec3(p.x*c+p.z*s,p.y,p.z*c-p.x*s);}
void main(){ float k=aR.z,r0,w,sp; if(k<.5){r0=1.17;w=.085;sp=.10;} else if(k<1.5){r0=1.33;w=.013;sp=-.16;} else if(k<2.5){r0=1.44;w=.055;sp=.07;} else {r0=1.62;w=.010;sp=-.05;}
  float r=r0+w*aR.y+(k<.5?uNiv*.05*aR.y:0.); vec3 p=vec3(cos(aR.x)*r,0.,sin(aR.x)*r); float t=uT*(1.+1.6*uEner);
  if(k<.5) p=rx(p,1.5708+.10*sin(t*.31)); else if(k<1.5){p=rx(p,.55+.30*sin(t*.19));p=rz(p,.75+t*.05);} else if(k<2.5){p=rx(p,1.05+.22*sin(t*.23));p=rz(p,-.70+.15*sin(t*.13));} else {p=rx(p,1.35);p=ry(p,.30*sin(t*.11));}
  p*=uRad; p=uCam*p; vB=(.40+.60*clamp((p.z+1.4)/2.8,0.,1.)); if(k<.5) vB*=1.-uGal*.6; float d=3.3-p.z,f=2.62*uZoom/d; gl_Position=vec4(p.x*f*uA,-p.y*f,0.,1.); vR=vec3(aR.x+uT*sp*(1.+2.*uEner),aR.y,k); }
