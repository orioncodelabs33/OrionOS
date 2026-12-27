precision highp float; varying vec2 vQ; uniform float uAsp; uniform sampler2D uRui;
float r2(vec2 p){ vec2 i=floor(p),f=fract(p); f=f*f*(3.-2.*f); return texture2D(uRui,(i+f+.5)/256.).r; }
float fb(vec2 p){ float s=0.,a=.5; for(int i=0;i<6;i++){ s+=a*r2(p); p=mat2(1.6,1.2,-1.2,1.6)*p+3.7; a*=.5; } return s; }
void main(){ vec2 q=(vQ-.5)*vec2(1./uAsp,1.); vec2 w=vec2(fb(q*2.2+3.),fb(q*2.2+9.)); float n=fb(q*2.6+w*2.4),m=fb(q*4.4-w*1.7+20.),pol=fb(q*6.+w*3.+40.);
  float ban=exp(-pow((q.y*.86+q.x*.42-.04+.22*(w.x-.5))*2.7,2.)); vec3 c=vec3(.006,.009,.022);
  c+=vec3(.050,.085,.24)*pow(n,2.2)*(.35+1.5*ban); c+=vec3(.20,.055,.22)*pow(m,3.4)*ban*1.5; c+=vec3(.03,.16,.19)*pow(n*m,2.2)*2.2*ban;
  c*=mix(1.,.30,smoothstep(.50,.78,pol)*ban); c*=1.-.55*dot(q,q); gl_FragColor=vec4(sqrt(max(c,0.)),1.); }
