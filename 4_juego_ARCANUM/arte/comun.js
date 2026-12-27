// azar con semilla
let S=7;function rnd(){S|=0;S=S+0x6D2B79F5|0;let t=Math.imul(S^S>>>15,1|S);t=t+Math.imul(t^t>>>7,61|t)^t;return((t^t>>>14)>>>0)/4294967296}
const R=(a,b)=>a+rnd()*(b-a),G=()=>{let s=0;for(let i=0;i<6;i++)s+=rnd();return(s-3)/1.2};
const lerp=(a,b,t)=>a+(b-a)*t,cl=(v,a,b)=>Math.max(a,Math.min(b,v));
function catmull(P,n=14){const o=[];for(let i=0;i<P.length-1;i++){const a=P[Math.max(0,i-1)],b=P[i],c=P[i+1],d=P[Math.min(P.length-1,i+2)];for(let k=0;k<n;k++){const t=k/n,t2=t*t,t3=t2*t;o.push([0,1].map(j=>.5*(2*b[j]+(c[j]-a[j])*t+(2*a[j]-5*b[j]+4*c[j]-d[j])*t2+(3*b[j]-a[j]-3*c[j]+d[j])*t3)))}}o.push(P[P.length-1].slice(0,2));return o}
// poses: x adelante, y arriba; altura 2
const POSE={
 nadir:{cad:[0,.94],pecho:[.05,1.42],cue:[.1,1.6],cab:[.16,1.83],pA:[[.0,.94],[-.3,.52],[-.62,.03],[-.44,.0]],pB:[[.02,.94],[.4,.62],[.44,.03],[.62,.0]],bA:[[.06,1.5],[-.3,1.36],[-.5,1.7],[-.52,1.82]],bB:[[.1,1.52],[.44,1.42],[.8,1.56],[.92,1.6]]},
 zyra:{cad:[-.12,1.2],pecho:[.24,1.46],cue:[.4,1.56],cab:[.6,1.7],pA:[[-.12,1.2],[-.5,1.08],[-.94,1.26],[-1.1,1.22]],pB:[[-.1,1.2],[.2,.86],[-.1,.52],[-.02,.38]],bA:[[.26,1.5],[-.06,1.72],[-.4,1.86],[-.5,1.94]],bB:[[.32,1.5],[.66,1.34],[1.02,1.42],[1.14,1.46]]}};
function hud(c,W,osc,mundo,d){const tinta=osc?'#f4f1ff':'#1b1622',ten=osc?'rgba(255,255,255,.16)':'rgba(27,22,34,.16)';c.save();c.textBaseline='alphabetic';
 const barra=(x,y,w,h,v,col,der)=>{c.fillStyle=ten;c.beginPath();c.roundRect(x,y,w,h,h/2);c.fill();c.fillStyle=col;c.beginPath();const l=w*v;c.roundRect(der?x+w-l:x,y,l,h,h/2);c.fill()};
 const f=(n,p)=>c.font=p+'px '+n;c.fillStyle=tinta;f('JB',34);c.textAlign='left';c.fillText('NADIR',70,78);c.textAlign='right';c.fillText('ZYRA',W-70,78);f('JM',19);c.globalAlpha=.65;c.textAlign='left';c.fillText('Gravedad',198,78);c.textAlign='right';c.fillText('Tormenta',W-178,78);c.globalAlpha=1;
 const gN=c.createLinearGradient(70,0,620,0);gN.addColorStop(0,'#6a35e8');gN.addColorStop(1,'#a678ff');const gZ=c.createLinearGradient(W-620,0,W-70,0);gZ.addColorStop(0,'#35d2e6');gZ.addColorStop(1,'#0d8fb5');barra(70,96,550,20,d.n,gN,true);barra(W-620,96,550,20,d.z,gZ,false);barra(250,126,370,9,d.tn,osc?'#d9ccff':'#3a2c57',true);barra(W-620,126,370,9,d.tz,osc?'#c9f4fb':'#174553',false);
 c.textAlign='center';c.fillStyle=tinta;f('JL',66);c.fillText(d.t,W/2,112);f('JM',17);c.globalAlpha=.7;c.fillText(mundo,W/2,142);c.globalAlpha=1;
 // rasgadura
 const y=170,w=340,x0=W/2-w/2;c.strokeStyle=ten;c.lineWidth=5;c.lineCap='round';c.lineJoin='round';const P=[];S=91;for(let i=0;i<=24;i++)P.push([x0+w*i/24,y+(i%2?1:-1)*R(2,8)]);const tr=(k)=>{c.beginPath();for(let i=0;i<=k;i++)i?c.lineTo(...P[i]):c.moveTo(...P[i]);c.stroke()};tr(24);c.strokeStyle=osc?'#ffb347':'#e0562b';tr(Math.round(24*d.r));c.restore()}
