import numpy as np, cv2, base64, json
src=open('gen38.py').read()
exec(src[:src.find('BG="background:#000"')])
import smoke as SM
a=np.array((0.42,0.72,0.72)); b=np.array((0.13,0.28,0.31))
small=np.array(SM.smoke(720,450,[b*0.55,a*0.5,a*0.92,a*0.22]))
FULL=cv2.resize(small,(W,H),interpolation=cv2.INTER_CUBIC)
def uri(img,q=86):
    ok,buf=cv2.imencode(".jpg",cv2.cvtColor(img,cv2.COLOR_RGB2BGR),[cv2.IMWRITE_JPEG_QUALITY,q])
    return "data:image/jpeg;base64,"+base64.b64encode(buf.tobytes()).decode()
def glass_img(x,y,w,h,r,rim=18,amp=34,blur=5,lift=0.07):
    yy,xx=np.mgrid[0:h,0:w].astype(np.float32); px=xx+0.5-w/2; py=yy+0.5-h/2
    qx=np.abs(px)-(w/2-r); qy=np.abs(py)-(h/2-r)
    d=-(np.hypot(np.maximum(qx,0),np.maximum(qy,0))+np.minimum(np.maximum(qx,qy),0)-r)
    gy,gx=np.gradient(d); n=np.hypot(gx,gy)+1e-6; gx/=n; gy/=n
    t=np.clip(1-d/rim,0,1); bend=amp*t*t*t
    mx=(x+xx-gx*bend).astype(np.float32); my=(y+yy-gy*bend).astype(np.float32)
    src=cv2.GaussianBlur(FULL,(0,0),blur)
    out=cv2.remap(src,mx,my,cv2.INTER_LINEAR,borderMode=cv2.BORDER_REFLECT).astype(np.float32)/255
    out=out*(1-lift)+lift
    out*=(1-0.20*np.exp(-((d-rim*0.55)/(rim*0.30))**2))[...,None]
    lit=np.clip(-(gx*0.55+gy*0.83),0,1); back=np.clip(gx*0.55+gy*0.83,0,1)
    edge=np.exp(-(d/1.5)**2)
    out+=(edge*(0.20+0.62*lit+0.34*back))[...,None]
    out+=(0.10*np.exp(-(d/7.0)**2)*back)[...,None]*np.array([0.75,1.0,1.0])
    return (np.clip(out,0,1)*255).astype(np.uint8)
def GP(x,y,w,h,inner,r):
    return (f'<div style="position:absolute;left:{x}px;top:{y}px;width:{w}px;height:{h}px;border-radius:{r}px;overflow:hidden;'
            f'background:url({uri(glass_img(x,y,w,h,r))}) 0 0 / {w}px {h}px no-repeat;box-shadow:0 12px 32px rgba(0,0,0,0.28)">{inner}</div>')
def P(x,y,w,h,inner,r=26,bg=PANEL):
    if w==64: return GP(x,y,w,h,inner,32)
    if h==76: return GP(x,y,w,h,inner,38)
    return ""
MARK.clear(); full=minimal()
WELL="background:rgba(255,255,255,0.14);box-shadow:inset 0 1px 0 rgba(255,255,255,0.22)"
full=full.replace('background:rgba(255,255,255,0.12);color:'+TX,'color:'+DIM,1)
full=full.replace(f'<div style="width:44px;height:44px;border-radius:14px;{SOFT};color:{TX};display:flex;align-items:center;justify-content:center">{I("lyr",18,2)}',f'<div style="width:44px;height:44px;border-radius:22px;background:#F2F2EF;color:#111;display:flex;align-items:center;justify-content:center">{I("lyr",18,2)}',1)
full=full.replace(f'width:44px;height:44px;border-radius:14px;{SOFT}',f'width:44px;height:44px;border-radius:22px;{WELL}')
full=full.replace('width:40px;height:40px;border-radius:20px;color:'+TX,f'width:40px;height:40px;border-radius:20px;{WELL};color:'+TX)
full=full.replace('background:rgba(255,255,255,0.16)"><div style="width:','background:rgba(255,255,255,0.24)"><div style="width:')
full=full.replace(f'font-size:12px;color:{DIM}">1:24','font-size:12px;color:rgba(242,242,239,0.85)">1:24').replace(f'padding:0 20px;color:{DIM}">','padding:0 20px;color:rgba(242,242,239,0.85)">')
def player_glass():
    M,G=16,12; x0=M+64+G; xr=W-M; pw=xr-x0; ph=H-M-76-G-M
    bg=f'<div style="position:absolute;inset:0;background:url({uri(small,88)}) center / cover no-repeat"></div>'
    cs=440; cx=x0+110; cy=M+(ph-cs-96)//2
    left=(ab(cx,cy,f'<div style="border-radius:36px;box-shadow:0 30px 60px rgba(0,0,0,0.45)">{cover(0,cs,cs,36)}</div>')
        +ab(cx,cy+cs+26,f'<div style="width:{cs}px;text-align:center"><div style="font-size:32px;font-weight:700;color:{TX}">{S[0][0]}</div><div style="font-size:18px;color:rgba(242,242,239,0.7);margin-top:4px">{S[0][1]}</div></div>'))
    lx=cx+cs+110; lw=xr-lx-70
    L=LYR+["Mình giữ lại một câu chưa kịp nói"]
    lines="".join(f'<div style="font-size:{40 if i==2 else 30}px;font-weight:700;line-height:1.25;color:{"#fff" if i==2 else "rgba(242,242,239,"+("0.5" if abs(i-2)==1 else "0.28")+")"}">{l}</div>' for i,l in enumerate(L))
    right=ab(lx,M+(ph-7*62)//2-10,f'<div style="width:{lw}px;display:flex;flex-direction:column;gap:22px">{lines}</div>')
    chev=f'<div style="width:100%;height:100%;color:{TX};display:flex;align-items:center;justify-content:center"><svg aria-hidden="true" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 9l6 6 6-6"/></svg></div>'
    close=f'<div style="position:absolute;left:{x0+8}px;top:{M}px;width:48px;height:48px;border-radius:24px;overflow:hidden;background:url({uri(glass_img(x0+8,M,48,48,24,rim=12,amp=20))}) 0 0 / 48px 48px no-repeat;box-shadow:0 8px 20px rgba(0,0,0,0.25)">{chev}</div>'
    return bg+left+right+close+full
BG="background:#0E1114"
board("PcPlayerGlass.dc.html","PcPlayerGlass",player_glass())
c=json.load(open('project/canvas.json'))
c['boards']["PcPlayerGlass.dc.html"]={"x":1540,"y":1000,"w":1440,"h":900,"title":"2b · Player in glass: smoke fills the window, rail and dock are glass","page":"pc"}
if "PcPlayerGlass.dc.html" not in c['order']: c['order'].append("PcPlayerGlass.dc.html")
json.dump(c,open('project/canvas.json','w'),ensure_ascii=False)
print("ok")
