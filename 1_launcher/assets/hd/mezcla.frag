precision highp float; varying vec2 vQ; uniform sampler2D uNu,uB1,uB2,uCi; uniform float uT,uAsp,uNiv,uEntra; uniform vec2 uCen; uniform vec3 uTin;
void main(){ vec2 d=(vQ-uCen); float r=length(d*vec2(1./uAsp,1.)); vec3 nu=texture2D(uNu,vQ).rgb,b1=texture2D(uB1,vQ).rgb,b2=texture2D(uB2,vQ).rgb;
  vec3 ci=texture2D(uCi,vQ).rgb; ci*=ci; ci*=mix(.55,1.,smoothstep(.10,.75,r)); vec3 c=nu+b1*1.1+b2*1.35;
  vec3 st=texture2D(uB2,vec2(uCen.x+d.x*.42,uCen.y+d.y*3.2)).rgb; c+=st*uTin*.34*(1.+1.5*uNiv)*exp(-abs(d.y)*14.); // destello anamorfico
  c=ci*(1.+.3*uNiv)+c*uEntra; c*=1.-.42*smoothstep(.45,1.05,r); c=(c*(2.51*c+.03))/(c*(2.43*c+.59)+.14); float lu=dot(c,vec3(.3,.55,.15)); c=mix(vec3(lu),c,1.22);
  c=pow(clamp(c,0.,1.),vec3(1./1.55)); gl_FragColor=vec4(c,1.); }
