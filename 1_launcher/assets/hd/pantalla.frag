precision mediump float; varying vec2 vQ; uniform sampler2D uTx,uRui; uniform vec2 uPaso;
void main(){ gl_FragColor=vec4(texture2D(uTx,vQ).rgb+(texture2D(uRui,vQ*uPaso).r-.5)*.016,1.); }
