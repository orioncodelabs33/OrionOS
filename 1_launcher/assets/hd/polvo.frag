precision mediump float;
varying vec4 vC; varying float vK;
void main(){ vec2 q=gl_PointCoord*2.-1.; float e=max(0.,1.-dot(q,q)); e*=e*e; vec3 c=vC.rgb*e; gl_FragColor=vec4(c+c*c*e*.35,1.); }
