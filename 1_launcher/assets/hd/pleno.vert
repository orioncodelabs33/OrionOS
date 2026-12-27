attribute vec2 aQ; varying vec2 vQ; void main(){ vQ=aQ*.5+.5; gl_Position=vec4(aQ,0.,1.); }
