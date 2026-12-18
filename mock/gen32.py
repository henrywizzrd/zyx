import math
src=open('gen.py').read()
exec(src[:src.find('\ndef cover(')])
W,H=1440,900
G=12
TX="#F2F2EF"; DIM="rgba(242,242,239,0.62)"; FAINT="rgba(242,242,239,0.38)"
GLASS="background:linear-gradient(160deg,rgba(255,255,255,0.13),rgba(255,255,255,0.05));backdrop-filter:blur(30px) saturate(170%);-webkit-backdrop-filter:blur(30px) saturate(170%)"
DEEP="background:linear-gradient(160deg,rgba(18,19,23,0.72),rgba(18,19,23,0.58));backdrop-filter:blur(30px) saturate(150%);-webkit-backdrop-filter:blur(30px) saturate(150%)"
CHIP="background:rgba(255,255,255,0.10);box-shadow:inset 0 1px 0 rgba(255,255,255,0.10)"
TINT=[("#9FC8C2","#21474F"),("#E0A57A","#5A2C22"),("#A79BE0","#2C2357"),("#A6D9A0","#1F4A30"),("#E09AB8","#55203E"),("#D9CF8A","#4B4520"),("#8FB4E6","#1E3256")]
S=[("Sóng Đêm","Lam Phong"),("Mưa Tháng Sáu","Hạ Vy"),("Đường Về","Minh Khang"),("Phố Không Đèn","Lam Phong"),
   ("Gió Mùa Cũ","An Nhiên"),("Tàu Đêm","Bảo Lâm"),("Nắng Hai Giờ","Hạ Vy"),("Biển Xa","Minh Khang"),("Chiều Tháng Mười","An Nhiên")]
LYR=["Đèn phố tắt dần sau lưng mình","Gió kể chuyện cũ bên hiên nhà","Mình đi qua những con sóng đêm","Không ai hỏi vì sao ta còn thức","Tay cầm ánh trăng như giữ lời hứa","Sáng mai biển lại xanh như chưa từng"]

def I(name,size=20,sw=2):
    extra={"bell":'<path d="M6 16V11a6 6 0 0 1 12 0v5l2 2H4z"/><path d="M10 20a2 2 0 0 0 4 0"/>',
           "gear":'<circle cx="12" cy="12" r="3"/><path d="M12 3v3M12 18v3M3 12h3M18 12h3M5.6 5.6l2.1 2.1M16.3 16.3l2.1 2.1M5.6 18.4l2.1-2.1M16.3 7.7l2.1-2.1"/>',
           "prev":'<path d="M18 6l-8 6 8 6z"/><path d="M6 6v12"/>',"next":'<path d="M6 6l8 6-8 6z"/><path d="M18 6v12"/>',
           "shuf":'<path d="M4 7h3l10 10h3M4 17h3l3-3M14 10l3-3h3"/><path d="M18 5l2 2-2 2M18 15l2 2-2 2"/>',
           "rep":'<path d="M5 10V9a3 3 0 0 1 3-3h11l-3-3M19 14v1a3 3 0 0 1-3 3H5l3 3"/>',
           "vol":'<path d="M4 10h4l5-4v12l-5-4H4z"/><path d="M16 9a4 4 0 0 1 0 6"/>',
           "min":'<path d="M6 12h12"/>',"max":'<rect x="6" y="6" width="12" height="12" rx="2"/>',"x":'<path d="M6 6l12 12M18 6L6 18"/>',
           "arrow":'<path d="M7 17L17 7M9 7h8v8"/>',"side":'<path d="M10 7l5 5-5 5"/>',"yt":'<rect x="3" y="6" width="18" height="12" rx="4"/><path d="M10 9.5v5l4.5-2.5z"/>',
           "lyr":'<path d="M4 6h16M4 11h10M4 16h13"/>',"queue":'<path d="M4 6h12M4 11h12M4 16h7"/><path d="M17 14v6l4-3z"/>'}
    if name in extra:
        return f'<svg aria-hidden="true" width="{size}" height="{size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="{sw}" stroke-linecap="round" stroke-linejoin="round">{extra[name]}</svg>'
    return ico(name,size,sw)

def cover(i,w,h,r=0,icon=True):
    a,b=TINT[i%len(TINT)]
    n=f'<div style="color:rgba(255,255,255,0.34)">{I("note",int(min(w,h)*0.22),1.6)}</div>' if icon else ""
    return f'<div style="width:{w}px;height:{h}px;border-radius:{r}px;background:linear-gradient(150deg,{a},{b});display:flex;align-items:center;justify-content:center;flex:none">{n}</div>'

def rpath(pts,r):
    n=len(pts); out=[]
    def pt(P,Q,d):
        L=math.hypot(Q[0]-P[0],Q[1]-P[1]); return (P[0]+(Q[0]-P[0])/L*d,P[1]+(Q[1]-P[1])/L*d)
    segs=[]
    for i in range(n):
        A,P,C=pts[i-1],pts[i],pts[(i+1)%n]
        ri=min(r,math.hypot(P[0]-A[0],P[1]-A[1])/2,math.hypot(C[0]-P[0],C[1]-P[1])/2)
        cr=(P[0]-A[0])*(C[1]-P[1])-(P[1]-A[1])*(C[0]-P[0])
        segs.append((pt(P,A,ri),pt(P,C,ri),ri,1 if cr>0 else 0))
    s=segs[-1][1]; d=f"M{s[0]:.1f},{s[1]:.1f}"
    for p1,p2,ri,sw in segs:
        d+=f" L{p1[0]:.1f},{p1[1]:.1f} A{ri:.1f},{ri:.1f} 0 0 {sw} {p2[0]:.1f},{p2[1]:.1f}"
    return d+" Z"

def shape(x,y,w,h,d,fill,inner="",z=1):
    """A glass or cover panel cut to path d (local coords), with a soft hairline on its edge."""
    return f'''<div style="position:absolute;left:{x}px;top:{y}px;width:{w}px;height:{h}px;z-index:{z}">
<div style="position:absolute;inset:0;clip-path:path('{d}');{fill}"></div>
<svg aria-hidden="true" width="{w}" height="{h}" style="position:absolute;inset:0;pointer-events:none"><path d="{d}" fill="none" stroke="rgba(255,255,255,0.14)" stroke-width="1"/></svg>
<div style="position:absolute;inset:0;clip-path:path('{d}')">{inner}</div></div>'''

def box(x,y,w,h,r,fill,inner="",z=1):
    return shape(x,y,w,h,rpath([(0,0),(w,0),(w,h),(0,h)],r),fill,inner,z)

def ab(x,y,html,extra=""):
    return f'<div style="position:absolute;left:{x}px;top:{y}px;{extra}">{html}</div>'

def caption():
    b=lambda n:f'<div style="width:34px;height:30px;display:flex;align-items:center;justify-content:center;color:{DIM}">{I(n,15,1.8)}</div>'
    return f'<div style="display:flex;gap:2px">{b("min")}{b("max")}{b("x")}</div>'

def round_btn(name,d=40,dark=False):
    bg="background:#F2F2EF;color:#111" if dark else f"{CHIP};color:{TX}"
    return f'<div style="width:{d}px;height:{d}px;border-radius:{d//2}px;{bg};display:flex;align-items:center;justify-content:center">{I(name,int(d*0.45),2)}</div>'

def avatar(name,c,d,dot=False):
    g=f'<div style="position:absolute;right:-1px;bottom:-1px;width:{d//3}px;height:{d//3}px;border-radius:50%;background:#2FB45A;border:2px solid #17181C"></div>' if dot else ""
    return f'<div style="position:relative;width:{d}px;height:{d}px;flex:none"><div style="width:{d}px;height:{d}px;border-radius:50%;background:{c};display:flex;align-items:center;justify-content:center;font-size:{int(d*0.42)}px;font-weight:700;color:#fff">{name[0]}</div>{g}</div>'

def logo(size=26):
    return f'<div style="font-size:{size}px;font-weight:700;letter-spacing:-1px;color:{TX}">ZYX<span style="display:inline-block;width:6px;height:6px;border-radius:3px;background:#C8382E;vertical-align:top;margin-left:2px"></span></div>'

def nav(active,gap=22):
    items=[("home","Home"),("lib","Library"),("search","Search"),("live","Live")]
    out=""
    for k,lab in items:
        on=k==active
        st=f"background:rgba(255,255,255,0.16);color:{TX}" if on else f"color:{DIM}"
        out+=f'<div aria-label="{lab}" style="width:48px;height:48px;border-radius:16px;{st};display:flex;align-items:center;justify-content:center">{I(k,22,2)}</div>'
    return f'<div style="display:flex;flex-direction:column;align-items:center;gap:{gap}px">{out}</div>'

def seg(items,on):
    c="".join(f'<div style="height:34px;padding:0 16px;border-radius:17px;display:flex;align-items:center;font-size:15px;font-weight:700;{"background:#F2F2EF;color:#111" if i==on else "color:"+DIM}">{t}</div>' for i,t in enumerate(items))
    return f'<div style="display:flex;gap:2px;padding:3px;border-radius:20px;{CHIP}">{c}</div>'

def bar(p,w,h=6):
    return f'<div style="width:{w}px;height:{h}px;border-radius:{h}px;background:rgba(255,255,255,0.16)"><div style="width:{int(w*p)}px;height:{h}px;border-radius:{h}px;background:#F2F2EF"></div></div>'

BG=f"background:#0D0E11;background-image:radial-gradient(900px 620px at 28% 70%,rgba(70,140,150,0.42),transparent 70%),radial-gradient(700px 520px at 82% 18%,rgba(205,120,80,0.30),transparent 70%),radial-gradient(600px 500px at 60% 110%,rgba(110,90,200,0.22),transparent 70%)"

def board(name,title,body):
    html=HEAD.format(title=title,R=R,B=B,body=body)
    html=html.replace("width:390px;height:844px","width:1440px;height:900px").replace("background:#ECECEA;","")
    html=html.replace("color:#0E0E0E","color:#F2F2EF;"+BG).replace('"width":390,"height":844','"width":1440,"height":900')
    open(f"project/{name}","w").write(html)

# ---------- A: three cards over the player, notches everywhere ----------
def layoutA():
    o=""
    # L: top bar + left rail
    L=rpath([(0,0),(864,0),(864,60),(80,60),(80,868),(0,868)],22)
    o+=shape(16,16,864,868,L,DEEP,
        ab(22,16,logo())+ab(134,13,seg(["New","Feed"],0))+ab(300,20,f'<div style="font-size:15px;color:{DIM}">Trending in Vietnam this week</div>')
        +ab(16,96,nav("home"))+ab(16,800,avatar("Tyson","#4B6BD6",48)))
    # top right: search + bell + window buttons
    o+=box(892,16,532,60,22,DEEP,
        ab(10,10,f'<div style="width:300px;height:40px;border-radius:20px;{CHIP};display:flex;align-items:center;gap:10px;padding:0 14px;box-sizing:border-box;color:{DIM};font-size:15px">{I("search",18,2)}Search songs, artists</div>')
        +ab(320,10,round_btn("bell"))+ab(368,10,round_btn("gear"))+ab(418,15,caption()))
    # row 1: three chart cards, label pill in the bottom-right notch
    nw,nh=176,52; cw=[430,430,432]; x=108
    for k in range(3):
        w=cw[k]; h=264; t,a=S[[0,1,2][k]]
        d=rpath([(0,0),(w,0),(w,h-nh),(w-nw,h-nh),(w-nw,h),(0,h)],22)
        a1,b1=TINT[k]
        inner=(ab(22,16,f'<div style="font-size:64px;font-weight:700;color:rgba(255,255,255,0.9);line-height:1">{k+1}</div>')
               +ab(w-90,22,f'<div style="color:rgba(255,255,255,0.30)">{I("note",60,1.5)}</div>')
               +ab(22,h-60,f'<div style="font-size:15px;color:rgba(255,255,255,0.78)">{a}</div><div style="font-size:13px;color:rgba(255,255,255,0.6);margin-top:2px">{["+2 since yesterday","New this week","−1 since yesterday"][k]}</div>'))
        o+=shape(x,88,w,h,d,f"background:linear-gradient(150deg,{a1},{b1})",inner)
        o+=box(x+w-nw+G,88+h-nh+G,nw-G,nh-G,20,GLASS,
            f'<div style="height:100%;display:flex;align-items:center;justify-content:space-between;padding:0 6px 0 16px;font-size:15px;font-weight:700;color:{TX}"><span>{t}</span>{round_btn("play",28,True)}</div>')
        x+=w+G
    # row 2: player with the controls in the bottom-left notch
    px,py,pw,ph=108,364,832,520; cnw,cnh=440,132
    d=rpath([(0,0),(pw,0),(pw,ph),(cnw,ph),(cnw,ph-cnh),(0,ph-cnh)],22)
    lines="".join(f'<div style="font-size:{28 if i==2 else 22}px;font-weight:700;color:{TX if i==2 else FAINT};line-height:1.25">{l}</div>' for i,l in enumerate(LYR[:5]))
    inner=(ab(24,24,cover(0,340,340,18))
           +ab(392,28,f'<div style="display:flex;gap:6px">{"".join(f"<div style=\'height:32px;padding:0 14px;border-radius:16px;display:flex;align-items:center;gap:6px;font-size:14px;font-weight:700;{s}\'>{I(ic,15,2)}{t}</div>" for ic,t,s in [("lyr","Lyrics","background:#F2F2EF;color:#111"),("queue","Queue",CHIP+";color:"+TX)])}</div>')
           +ab(392,92,f'<div style="width:400px;display:flex;flex-direction:column;gap:14px">{lines}</div>')
           +ab(pw-48,ph-300,f'<div style="width:28px;height:200px;border-radius:14px;{CHIP};position:relative"><div style="position:absolute;left:4px;right:4px;bottom:4px;height:120px;border-radius:10px;background:#F2F2EF"></div></div>')
           +ab(pw-50,ph-86,f'<div style="color:{DIM}">{I("vol",22,2)}</div>'))
    o+=shape(px,py,pw,ph,d,GLASS,inner)
    ctr="".join(f'<div style="color:{DIM}">{I(n,19,2)}</div>' if n not in("play",) else round_btn("pause" if False else "play",44,True) for n in ["shuf","prev","play","next","rep"])
    o+=box(px,py+ph-cnh+G,cnw-G,cnh-G,22,GLASS,
        f'''<div style="padding:16px 20px;display:flex;flex-direction:column;gap:12px;color:{TX}">
<div style="display:flex;justify-content:space-between;align-items:flex-end"><div><div style="font-size:20px;font-weight:700">{S[0][0]}</div><div style="font-size:14px;color:{DIM}">{S[0][1]}</div></div>
<div style="display:flex;align-items:center;gap:18px">{ctr}</div></div>
<div style="display:flex;align-items:center;gap:10px;font-size:12px;color:{DIM}">1:24{bar(0.38,300)}3:41</div></div>''')
    # queue column with fanned next covers
    qx,qw=952,472
    rows="".join(f'''<div style="display:flex;align-items:center;gap:12px">{cover(i,44,44,10,False)}<div style="flex:1;min-width:0"><div style="font-size:15px;font-weight:700;color:{TX}">{S[i][0]}</div><div style="font-size:13px;color:{DIM}">{S[i][1]}</div></div><div style="font-size:13px;color:{FAINT};width:44px;text-align:right">{["3:12","4:05","2:58","3:30"][j]}</div></div>''' for j,i in enumerate([3,4,5,6]))
    fan="".join(ab(qw-250+k*44,ph-210+k*14,cover(7-k,200,250,22),f"transform:rotate({-18+k*9}deg);transform-origin:bottom right;box-shadow:0 10px 30px rgba(0,0,0,0.35);border-radius:22px") for k in range(3))
    o+=box(qx,py,qw,ph,22,DEEP,
        ab(24,22,f'<div style="font-size:22px;font-weight:700;color:{TX}">Up next</div><div style="font-size:14px;color:{DIM};margin-top:2px">From Chill tối</div>')
        +ab(qw-64,22,round_btn("shuf"))
        +ab(24,96,f'<div style="width:{qw-48}px;display:flex;flex-direction:column;gap:14px">{rows}</div>')+fan)
    return o

# ---------- B: big page block with a bite, rail, stacked friends ----------
def layoutB():
    o=""
    o+=box(16,16,60,60,30,GLASS,ab(0,0,f'<div style="width:60px;height:60px;display:flex;align-items:center;justify-content:center;font-size:24px;font-weight:700;color:{TX}">Z<span style="width:6px;height:6px;border-radius:3px;background:#C8382E;margin:-12px 0 0 2px"></span></div>'))
    o+=box(16,88,60,796,30,DEEP,ab(6,24,nav("home",18))+ab(6,736,avatar("Tyson","#4B6BD6",48)))
    # main block: notch bottom-right, round bite on the left edge
    mx,my,mw,mh=88,16,972,868; R=34; nx,ny=mw-420,mh-300; cy=434; br=31
    d=(f"M{R},0 H{mw-R} A{R},{R} 0 0 1 {mw},{R} V{ny-R} A{R},{R} 0 0 1 {mw-R},{ny} H{nx+R} A{R},{R} 0 0 0 {nx},{ny+R} "
       f"V{mh-R} A{R},{R} 0 0 1 {nx-R},{mh} H{R} A{R},{R} 0 0 1 0,{mh-R} V{cy+br} A{br},{br} 0 0 0 0,{cy-br} V{R} A{R},{R} 0 0 1 {R},0 Z")
    a1,b1=TINT[0]
    inner=(ab(36,32,seg(["New","Feed"],0))
           +ab(36,96,f'<div style="font-size:15px;color:rgba(255,255,255,0.78)">#1 in Vietnam this week</div>')
           +ab(32,124,f'<div style="font-size:104px;font-weight:700;letter-spacing:-3px;line-height:1;color:#fff">{S[0][0]}</div>')
           +ab(36,246,f'<div style="font-size:22px;color:rgba(255,255,255,0.85)">{S[0][1]}</div>')
           +ab(36,296,f'<div style="display:flex;gap:10px"><div style="height:46px;padding:0 22px;border-radius:23px;background:#F2F2EF;color:#111;display:flex;align-items:center;gap:8px;font-size:16px;font-weight:700">{I("play",18,2)}Play</div><div style="height:46px;padding:0 20px;border-radius:23px;{CHIP};color:#fff;display:flex;align-items:center;gap:8px;font-size:16px;font-weight:700">{I("yt",19,2)}Open in YouTube Music</div></div>')
           +ab(mw-380,60,f'<div style="color:rgba(255,255,255,0.22)">{I("note",300,1.2)}</div>')
           +ab(36,400,f'<div style="font-size:18px;font-weight:700;color:#fff;margin-bottom:12px">Also climbing</div><div style="display:flex;gap:12px">{"".join(f"<div>{cover(i,150,150,18)}<div style=\'font-size:14px;font-weight:700;color:#fff;margin-top:8px\'>{S[i][0]}</div><div style=\'font-size:12px;color:rgba(255,255,255,0.7)\'>{S[i][1]}</div></div>" for i in [1,2,3])}</div>'))
    o+=shape(mx,my,mw,mh,d,f"background:linear-gradient(155deg,{a1} 0%,{b1} 78%)",inner)
    # now playing pill at the bottom of the main block
    o+=box(mx+24,my+mh-24-60,500,60,30,GLASS,
        f'<div style="height:100%;display:flex;align-items:center;gap:12px;padding:0 8px;color:{TX}">{cover(5,44,44,22,False)}<div style="flex:1"><div style="font-size:15px;font-weight:700">{S[5][0]}</div><div style="margin-top:6px">{bar(0.55,250,4)}</div></div><div style="color:{DIM}">{I("prev",18,2)}</div>{round_btn("play",44,True)}<div style="color:{DIM};margin-right:6px">{I("next",18,2)}</div></div>',z=3)
    # round button sitting in the bite
    o+=ab(mx-23,my+cy-23,f'<div aria-label="Collapse side bar" style="width:46px;height:46px;border-radius:23px;background:#F2F2EF;color:#111;display:flex;align-items:center;justify-content:center">{I("side",20,2.4)}</div>',"z-index:4")
    # genres in the notch
    chips=[("Pop",0),("V-Pop",1),("Lofi",0),("Indie",0),("R&B",0),("Rap",1),("Ballad",0),("EDM",0),("Acoustic",0)]
    rows=""
    for r in range(3):
        rows+='<div style="display:flex;gap:8px">'+"".join(f'<div style="height:38px;padding:0 18px;border-radius:19px;display:flex;align-items:center;font-size:15px;font-weight:700;{"background:#F2F2EF;color:#111" if on else "border:1px solid rgba(255,255,255,0.22);color:"+TX}">{t}</div>' for t,on in chips[r*3:r*3+3])+'</div>'
    o+=box(mx+nx+G,my+ny+G,420-G,300-G,30,GLASS,
        ab(26,24,f'<div style="font-size:22px;font-weight:700;color:{TX}">Browse by genre</div><div style="font-size:14px;color:{DIM};margin-top:2px">Pick two to mix the chart</div>')
        +ab(26,100,f'<div style="display:flex;flex-direction:column;gap:10px">{rows}</div>'))
    # right column
    rx,rw=1072,352
    o+=box(rx,16,rw,52,26,DEEP,ab(8,6,f'<div style="width:220px;height:40px;border-radius:20px;{CHIP};display:flex;align-items:center;gap:10px;padding:0 14px;box-sizing:border-box;color:{DIM};font-size:15px">{I("search",18,2)}Search</div>')+ab(240,11,caption()))
    people=[("Minh Thư","#D6704B",4,"2 min"),("Khoa","#3F9C7A",6,"now"),("Bảo Ngọc","#8A5BD1",1,"now")]
    ys=[80,150,220]; hs=[150,150,340]
    for k,(n,c,i,when) in enumerate(people):
        last=k==2
        top=f'<div style="display:flex;align-items:center;gap:12px;padding:14px 16px">{avatar(n,c,40,True)}<div style="flex:1"><div style="font-size:15px;font-weight:700;color:{TX}">{n}</div><div style="font-size:13px;color:{DIM}">Listening · {when}</div></div><div style="color:{DIM}">{I("more",18,2)}</div></div>'
        body=ab(16,70,f'<div style="display:flex;gap:14px;align-items:center">{cover(i,96 if last else 52,96 if last else 52,14)}<div><div style="font-size:{18 if last else 15}px;font-weight:700;color:{TX}">{S[i][0]}</div><div style="font-size:13px;color:{DIM}">{S[i][1]}</div></div></div>')
        extra=ab(16,190,f'<div style="display:flex;flex-direction:column;gap:8px;width:{rw-32}px"><div style="height:42px;border-radius:21px;{CHIP};display:flex;align-items:center;justify-content:center;gap:8px;font-size:14px;font-weight:700;color:{TX}">{I("yt",18,2)}Find in YouTube Music</div><div style="height:42px;border-radius:21px;border:1px solid rgba(255,255,255,0.2);display:flex;align-items:center;justify-content:center;font-size:14px;font-weight:700;color:{TX}">Open {n}\'s profile</div></div>') if last else ""
        fill=GLASS if last else f"background:linear-gradient(160deg,rgba(255,255,255,{0.10+k*0.03}),rgba(255,255,255,{0.05+k*0.02}));backdrop-filter:blur(30px);-webkit-backdrop-filter:blur(30px)"
        o+=box(rx,ys[k],rw,hs[k],26,fill,top+body+extra,z=2+k)
    o+=ab(rx+4,ys[0]-0,"",)
    fan="".join(ab(rw-230+k*40,312-230+k*12,cover(k+2,180,220,20),f"transform:rotate({-16+k*9}deg);transform-origin:bottom right;box-shadow:0 10px 30px rgba(0,0,0,0.35);border-radius:20px") for k in range(3))
    o+=box(rx,572,rw,312,26,DEEP,
        ab(22,20,f'<div style="font-size:22px;font-weight:700;color:{TX}">My week</div><div style="font-size:14px;color:{DIM};margin-top:4px">4 h 12 min · 38 songs</div><div style="font-size:13px;color:{FAINT};margin-top:16px;width:160px">Most played: {S[0][0]}</div>')
        +ab(rw-58,18,round_btn("arrow"))+fan)
    return o

board("PcBento.dc.html","PcBento",layoutA())
board("PcFocus.dc.html","PcFocus",layoutB())
print("ok")
