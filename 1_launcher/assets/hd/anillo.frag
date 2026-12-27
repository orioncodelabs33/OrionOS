precision highp float; varying vec3 vR; varying float vB; uniform float uT,uNiv; uniform vec3 uTin,uTin2; uniform sampler2D uEsp;
float barra(float a,float n,float w){float f=abs(fract(a*n/6.28318)-.5)*2.;return smoothstep(1.-w,1.-w+.12,1.-f);}
void main(){ float a=vR.x,y=vR.y,k=vR.z,e=0.; vec3 c=uTin; float lin=smoothstep(.0,.10,y)*smoothstep(.22,.10,y);
  if(k<.5){ float u=fract(a/6.28318); float m=texture2D(uEsp,vec2(abs(u*2.-1.),.5)).r; float alto=.10+.86*m; float b=smoothstep(.55,.40,abs(fract(u*180.)-.5)); e=b*smoothstep(alto,alto-.10,y)*(.30+.95*m)+lin*.35; c=mix(uTin,uTin2,y*1.1); }
  else if(k<1.5){ float s=step(.12,fract(a/6.28318*3.)); e=(smoothstep(0.,.15,y)*smoothstep(1.,.85,y))*s*.55; e+=smoothstep(.985,1.,cos(a-uT*.9))*1.6; }
  else if(k<2.5){ float t1=barra(a,180.,.16)*step(y,.45),t2=barra(a,36.,.05)*step(y,.95); e=t1*.42+t2*.75+lin*.5; e*=.35+.65*smoothstep(-.4,.6,sin(a*1.+uT*.2)); }
  else { e=.42*smoothstep(-.2,1.,sin(a*2.)); c=uTin2; }
  vec3 z=c*e*vB*1.15; gl_FragColor=vec4(z/(z*.55+.62),1.); }
