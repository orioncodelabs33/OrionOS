precision mediump float; varying vec2 vQ; uniform sampler2D uTx; uniform vec2 uPaso;
void main(){ vec3 c=(texture2D(uTx,vQ+uPaso*vec2(-1.,-1.)).rgb+texture2D(uTx,vQ+uPaso*vec2(1.,-1.)).rgb+texture2D(uTx,vQ+uPaso*vec2(-1.,1.)).rgb+texture2D(uTx,vQ+uPaso*vec2(1.,1.)).rgb)*.25; float l=max(c.r,max(c.g,c.b)); gl_FragColor=vec4(c*smoothstep(.10,.55,l),1.); }
