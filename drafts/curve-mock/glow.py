import json
from playwright.sync_api import sync_playwright as PW
import curve as C, wall as W
# the flat player first (own canvas), then the whole picture bent like a curved monitor
js=C.js.split('// one wall for everything')[0]+r'''
function flat(o,pos,only){const S=only?.5:2.5,w=o.w,h=o.h,kk=only?'cg':'cv';const cv=o[kk]||(o[kk]=document.createElement('canvas'));if(cv.width!=w*S){cv.width=w*S;cv.height=h*S}const c=cv.getContext('2d');c.setTransform(S,0,0,S,0,0);const cx=w/2,i0=Math.floor(pos),m=pos-i0,key=n=>O[mod(n,7)];
 c.clearRect(0,0,w,h);
 for(let n=i0-3;n<=i0+4;n++){const d=n-pos,X=cx+d*(o.cw+o.gap);if(X<-o.cw||X>w+o.cw)continue;c.drawImage(TX[key(n)],X-o.cw/2,o.cy-o.ch/2,o.cw,o.ch);c.globalAlpha=only?0:Math.min(.45,Math.abs(d)*.3);c.drawImage(TX.dark,X-o.cw/2-.5,o.cy-o.ch/2-.5,o.cw+1,o.ch+1);c.globalAlpha=1}
 if(only)return cv;
 c.textAlign='center';c.textBaseline='alphabetic';for(const k of [i0,i0+1]){const d=k-pos,a=Math.max(0,1-Math.abs(d)*1.9);if(!a)continue;c.globalAlpha=a;c.fillStyle='#fff';c.font=`700 ${o.fs}px Inter`;c.fillText(N[key(k)][0],o.tx+d*o.cw*.9,o.v.t);c.fillStyle='#ffffffb5';c.font=`400 ${o.fs*.6}px Inter`;c.fillText(N[key(k)][1],o.tx+d*o.cw*.9,o.v.a)}c.globalAlpha=1;
 const ic=(n,x,y,s,a=1,col='#fff')=>{c.globalAlpha=a;c.fillStyle=col;c.font=`${s}px Ion`;c.textAlign='center';c.textBaseline='middle';c.fillText(IC[n],x,y+1);c.globalAlpha=1};
 const L=o.tl;c.lineCap='round';c.lineWidth=5;const seg=(a,b,s)=>{c.strokeStyle=s;c.beginPath();c.moveTo(a,o.v.l);c.lineTo(b,o.v.l);c.stroke()};const k=L[0]+(L[1]-L[0])*.38;seg(L[0],L[1],'#ffffff33');seg(L[0],k,'#fff');c.beginPath();c.arc(k,o.v.l,7,0,7);c.fillStyle='#fff';c.fill();
 c.font='500 13px Inter';c.fillStyle='#ffffff99';c.textBaseline='middle';c.fillText('1:24',L[0]+14,o.v.l+22);c.fillText('3:41',L[1]-14,o.v.l+22);
 for(const [x,n,s,a] of o.ct){if(n=='pause'){c.beginPath();c.arc(x,o.v.c,o.pr,0,7);c.fillStyle='#fff';c.fill();ic(n,x,o.v.c,o.pr*.9,1,'#111')}else ic(n,x,o.v.c,s,a)}
 c.fillStyle='#ffffff20';c.beginPath();c.roundRect(o.pill-84,o.v.p-26,168,52,26);c.fill();ic('text',o.pill-52,o.v.p,23);ic('headset-outline',o.pill,o.v.p,23);ic('list',o.pill+52,o.v.p,23);
 for(const [x,n] of o.top){c.beginPath();c.arc(x,o.v.b,22,0,7);c.fillStyle='#ffffff1f';c.fill();ic(n,x,o.v.b,22)}
 return cv}
const mk=(o,k,W,H)=>{const c=o[k]||(o[k]=document.createElement('canvas'));if(c.width!=W){c.width=W;c.height=H}return c};
function warp(c,F,o,S,step){const w=o.w,h=o.h,fs=F.width/w,th=o.bend,e=1/Math.cos(th),P=(w/2)/Math.tan(th);
 for(let X=0;X<w*S;X+=step){const x=X/S+.25-w/2,a=Math.atan(x/P),g=1/Math.cos(a)/e*o.fit,u=(a/th+1)/2*w,H=h*g;c.drawImage(F,Math.max(0,Math.min(u*fs,F.width-2)),0,1.6,F.height,X,(h-H)/2*S,step+.05,H*S)}}
// a little noise so that the wide light does not show steps
const NZ=(()=>{const c=document.createElement('canvas');c.width=c.height=256;const x=c.getContext('2d'),d=x.createImageData(256,256);let s=7;for(let i=0;i<d.data.length;i+=4){s=(s*16807)%2147483647;d.data[i]=d.data[i+1]=d.data[i+2]=s%255;d.data[i+3]=13}x.putImageData(d,0,0);return c})();
function draw(cv,o,pos){const S=2,w=o.w,h=o.h,c=cv.getContext('2d'),F=flat(o,pos);c.setTransform(1,0,0,1,0,0);const i0=Math.floor(pos),m=pos-i0,key=n=>O[mod(n,7)];
 c.fillStyle='#07080c';c.fillRect(0,0,w*S,h*S);
 // base: the song's own deep colour, darker towards the wall so the light has something to stand out from
 for(const [k,a] of [[key(i0),1],[key(i0+1),m]]){c.globalAlpha=a*.3;c.fillStyle=BG[k];c.fillRect(0,0,w*S,h*S)}c.globalAlpha=1;
 // light: the bent covers themselves, blurred twice (wide wash + tight rim), added on top
 const q=.25,pd=60,G=mk(o,'g1',Math.round(w*q)+pd*2,Math.round(h*q)+pd*2),gc=G.getContext('2d');gc.setTransform(1,0,0,1,0,0);gc.clearRect(0,0,G.width,G.height);gc.translate(pd,pd);
 const f0=flat(o,pos,1);warp(gc,f0,o,q,.5);
 // carry the outermost columns past the screen edge, otherwise the light fades at the sides
 gc.setTransform(1,0,0,1,0,0);gc.drawImage(G,pd+1,0,2,G.height,0,0,pd+1,G.height);gc.drawImage(G,G.width-pd-3,0,2,G.height,G.width-pd-1,0,pd+1,G.height);
 c.globalCompositeOperation='screen';c.imageSmoothingQuality='high';
 for(const [bl,al,sat,sy] of o.light){const B=mk(o,'g2',G.width,G.height),b=B.getContext('2d');b.clearRect(0,0,B.width,B.height);b.filter=`blur(${bl*q}px) saturate(${sat})`;b.drawImage(G,0,0);b.filter='none';
  c.globalAlpha=al;const Y=(o.cy*.985)*S,hh=G.height/q*S*sy,off=(pd/q+o.cy)*S*sy;c.drawImage(B,-pd/q*S,o.cy*S-off,G.width/q*S,hh)}
 c.globalAlpha=1;c.globalCompositeOperation='source-over';c.fillStyle=c.createPattern(NZ,'repeat');c.fillRect(0,0,w*S,h*S);
 warp(c,F,o,S,1);
}
const V=(w)=>({w:390,h:844,tx:195,cy:322,cw:236,ch:272,gap:26,fs:28,fit:1.09,tl:[34,356],pr:37,pill:195,ct:[[46,'shuffle',25,.7],[110,'play-skip-back',32,1],[195,'pause'],[280,'play-skip-forward',32,1],[344,'repeat',25,.7]],top:[[42,'chevron-down'],[348,'heart']],v:{b:92,t:524,a:554,l:602,c:684,p:772}});
const L1=[[60,.62,2.1,1.12],[18,.55,1.8,1]],L2=[[120,.95,2.6,1.75],[46,.7,2.2,1.15],[16,.7,1.7,1]];const R={a:{...V(),bend:.56,light:L1},b:{...V(),bend:.56,light:L2},l:{light:[[90,.75,2.4,1.5],[34,.6,2.1,1.1],[14,.6,1.7,1]],w:844,h:390,tx:422,cy:142,cw:186,ch:196,gap:24,fs:22,fit:1.1,bend:.72,tl:[64,244],pr:29,pill:708,ct:[[318,'shuffle',21,.7],[366,'play-skip-back',26,1],[422,'pause'],[478,'play-skip-forward',26,1],[526,'repeat',21,.7]],top:[[60,'chevron-down'],[784,'heart']],v:{b:46,t:276,a:296,l:326,c:344,p:334}}};
window.go=pos=>document.querySelectorAll('canvas[id]').forEach(c=>draw(c,R[c.id],pos));window.ok=load().then(()=>go(3));'''
a=C.ph('a','1. Sáng vừa','Ánh sáng ôm quanh viền bìa',390,844);b=C.ph('b','2. Sáng mạnh','Màu bìa lan ra gần hết màn',390,844);l=C.ph('l','Xoay ngang','Mức ở giữa hai kiểu',844,390)
H=lambda x:f'<meta charset=utf-8><style>{W.css}</style>{x}<script>{js}</script>'
open('glow.html','w').write(H(a+b+l));open('glowv.html','w').write(H(a+b))
if __name__=='__main__':
    with PW() as p:
        g=p.chromium.launch().new_page(viewport={'width':2100,'height':980},device_scale_factor=1.25);g.on('pageerror',lambda e:print(e));g.goto('file:///home/claude/setmock/glow.html');g.evaluate('ok');g.locator('body').screenshot(path='/home/claude/zyx-player-glow.png')
