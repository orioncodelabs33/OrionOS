precision highp float;
varying vec2 vQ; uniform float uT,uAsp,uNiv,uEner,uRad,uGal,uZoom,uGiro; uniform vec2 uCen; uniform vec3 uTin,uTin2; uniform sampler2D uRui;
float r3(vec3 p){ vec3 i=floor(p),f=fract(p); f=f*f*(3.-2.*f); vec2 u=(i.xy+vec2(37.,17.)*i.z+f.xy+.5)/256.; vec2 g=texture2D(uRui,u).rg; return mix(g.x,g.y,f.z); }
void main(){
  vec2 q=(vQ-uCen)*2.; q.x/=uAsp; q/=uZoom; float R=.848*uRad,r=length(q); vec3 c=vec3(0.);
  if(r<R*1.02&&uGal<.98){ // recorre la esfera por dentro
    float z=sqrt(max(0.,R*R-r*r)),L=0.,H=0.; float cs=cos(uGiro*.6),sn=sin(uGiro*.6);
    for(int i=0;i<9;i++){ float t=(float(i)+.5)/9.; vec3 p=vec3(q,mix(z,-z,t))/R; float d=length(p); p.xz=mat2(cs,-sn,sn,cs)*p.xz;
      float n=r3(p*3.2+vec3(0.,uT*.35,0.))*.62+r3(p*7.5-vec3(uT*.5,0.,uT*.3))*.38;
      float fil=1.-abs(n*2.-1.); fil=pow(fil,14.); // filamentos electricos
      float dn=smoothstep(1.,.1,d); L+=fil*dn*(1.-.5*t); H+=smoothstep(.42,.80,n)*dn*dn; }
    float a=z/R; L*=a/9.;H*=a/9.; c+=(mix(uTin,uTin2,.35)*L*2.0*(1.+.9*uNiv+uEner)+uTin*uTin*H*.75*(1.+.3*uNiv))*(1.-uGal);
  }
  float n=exp(-r*r/(R*R)*(34.-12.*uNiv))*(.20+.42*uNiv+.30*uEner)*(1.+.12*sin(uT*2.2)); c+=mix(uTin2,vec3(1.),.25)*n*.62; // corazon
  float bor=r/R; float fr=smoothstep(.80,1.,bor)*smoothstep(1.035,.995,bor); c+=uTin*fr*.34*(1.-uGal)*(1.+1.2*uNiv); // vidrio en el borde
  float af=exp(-max(0.,bor-1.)*5.2)*step(1.,bor)+step(bor,1.)*bor*bor*bor; c+=uTin*af*.115*(1.+1.4*uNiv); // atmosfera
  float an=atan(q.y,q.x); float ray=r3(vec3(cos(an)*3.2,sin(an)*3.2,uT*.22))*r3(vec3(cos(an)*9.,sin(an)*9.,uT*.4+7.)); c+=mix(uTin,uTin2,.4)*pow(ray,2.2)*exp(-max(0.,bor-.9)*2.3)*smoothstep(.70,1.02,bor)*(.55+2.4*uNiv+.6*uEner); // haces de luz
  gl_FragColor=vec4(c,1.);
}
