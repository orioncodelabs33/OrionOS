precision mediump float; varying vec2 vQ; uniform sampler2D uTx; uniform vec2 uPaso;
void main(){ vec3 c=texture2D(uTx,vQ).rgb*.227; c+=(texture2D(uTx,vQ+uPaso*1.385).rgb+texture2D(uTx,vQ-uPaso*1.385).rgb)*.316; c+=(texture2D(uTx,vQ+uPaso*3.231).rgb+texture2D(uTx,vQ-uPaso*3.231).rgb)*.0703; gl_FragColor=vec4(c,1.); }
