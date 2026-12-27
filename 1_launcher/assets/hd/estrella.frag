precision mediump float;
varying vec4 vC; varying float vK;
void main(){ vec2 q=gl_PointCoord*2.-1.; float r2=dot(q,q),r=sqrt(r2),m=max(0.,1.-r);
  float n=exp(-r2*90.),h=exp(-r*6.)*.40*m,s=(exp(-abs(q.x)*40.)*max(0.,1.-abs(q.y)*1.05)+exp(-abs(q.y)*40.)*max(0.,1.-abs(q.x)*1.05))*.62*m;
  vec2 d=vec2(q.x+q.y,q.x-q.y)*.7071; s+=(exp(-abs(d.x)*60.)*max(0.,1.-abs(d.y)*2.)+exp(-abs(d.y)*60.)*max(0.,1.-abs(d.x)*2.))*.24;
  vec3 c=mix(vC.rgb,vec3(1.),clamp(n*1.6+s*.5,0.,1.)); gl_FragColor=vec4(c*min(1.,n*1.5+h+s),1.); }
