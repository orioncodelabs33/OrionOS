precision mediump float;
varying vec4 vC; varying float vK;
void main(){
  vec2 q=gl_PointCoord*2.-1.; float r2=dot(q,q); if(r2>1.) discard; float r=sqrt(r2),e; vec3 c=vC.rgb;
  if(vK>1.5&&vK<2.5){ // estrella: nucleo blanco, halo de color y destellos
    float n=exp(-r2*95.),h=exp(-r*6.5)*.55,s=(exp(-abs(q.x)*38.)*max(0.,1.-abs(q.y)*1.05)+exp(-abs(q.y)*38.)*max(0.,1.-abs(q.x)*1.05))*.50;
    e=(n+h+s*(1.-r))*vC.a; c=mix(c,vec3(1.),clamp(n*1.4+s*.35,0.,1.));
  } else if(vK>3.5){ e=(1.-r)*(1.-r)*.085*vC.a; }
  else { float n=exp(-r2*9.); e=n*(1.-r2)*vC.a; c=mix(c,vec3(1.),n*n*.55); }
  gl_FragColor=vec4(c*e,e*.55);
}
