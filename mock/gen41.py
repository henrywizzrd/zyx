import json
src=open('gen32.py').read()
exec(src[:src.find('# ---------- A:')])
INK="#F2F2EF"; DIM="rgba(242,242,239,0.60)"; FAINT="rgba(242,242,239,0.36)"; RED="#D7301F"
UP="background:#19191A;box-shadow:inset 0 1px 0 rgba(255,255,255,0.10),inset 0 0 0 1px rgba(255,255,255,0.04),0 12px 24px rgba(0,0,0,0.6)"
UP2="background:#242425;box-shadow:inset 0 1px 0 rgba(255,255,255,0.14),0 3px 6px rgba(0,0,0,0.55)"
DOWN="background:#070707;box-shadow:inset 0 2px 5px rgba(0,0,0,0.95),inset 0 -1px 0 rgba(255,255,255,0.08)"
WHITE="background:#F2F2EF;color:#0B0B0B;box-shadow:inset 0 -2px 0 rgba(0,0,0,0.18),0 4px 10px rgba(0,0,0,0.6)"
M,G=16,12; RW=64; X0=M+RW+G; XR=W-M; DH=76; YB=H-M-DH-G; CW=XR-X0; CH=YB-M
def P(x,y,w,h,inner,r=26,st=UP):
    return f'<div style="position:absolute;left:{x}px;top:{y}px;width:{w}px;height:{h}px;border-radius:{r}px;{st};overflow:hidden">{inner}</div>'
def T(t,s=20,c=INK,w=700,extra=""): return f'<div style="font-size:{s}px;font-weight:{w};color:{c};white-space:nowrap;{extra}">{t}</div>'
def switch(items,on,h=40):
    c="".join(f'<div style="height:{h-8}px;padding:0 16px;border-radius:{(h-8)//2}px;display:flex;align-items:center;font-size:14px;font-weight:700;{UP2+";color:"+INK if i==on else "color:"+DIM}">{t}</div>' for i,t in enumerate(items))
    return f'<div style="display:inline-flex;gap:2px;padding:4px;border-radius:{h//2}px;{DOWN}">{c}</div>'
def chip(t,h=34): return f'<div style="height:{h}px;padding:0 16px;border-radius:{h//2}px;{UP2};color:{INK};display:flex;align-items:center;gap:8px;font-size:14px;font-weight:700">{t}</div>'
def rnd(n,d=40,st=UP2,c=INK,s=18): return f'<div style="width:{d}px;height:{d}px;border-radius:{d//2}px;{st};color:{c};display:flex;align-items:center;justify-content:center;flex:none">{n if n.startswith("<") else I(n,s,2)}</div>'
def track(p,w,h=8): return f'<div style="width:{w}px;height:{h}px;border-radius:{h}px;{DOWN}"><div style="width:{int(w*p)}px;height:{h}px;border-radius:{h}px;background:{INK}"></div></div>'
def dot(d=7): return f'<span style="display:inline-block;width:{d}px;height:{d}px;border-radius:50%;background:{RED};flex:none"></span>'
def tray(inner,w,h,r=18,extra=""): return f'<div style="width:{w}px;height:{h}px;border-radius:{r}px;{DOWN};{extra}">{inner}</div>'
X={"feed":'<path d="M5 5h14v10H9l-4 4z"/>',"new":'<path d="M4 17l6-6 4 4 6-7"/>',"head":'<path d="M5 15v-3a7 7 0 0 1 14 0v3"/><rect x="4" y="14" width="4" height="6" rx="1.5"/><rect x="16" y="14" width="4" height="6" rx="1.5"/>',
   "grid":'<rect x="5" y="5" width="6" height="6" rx="1.5"/><rect x="13" y="5" width="6" height="6" rx="1.5"/><rect x="5" y="13" width="6" height="6" rx="1.5"/><rect x="13" y="13" width="6" height="6" rx="1.5"/>',
   "folder":'<path d="M4 7h6l2 2h8v9H4z"/><path d="M12 12v4M10 14h4"/>',"heart":'<path d="M12 20s-7-4.4-7-10a4 4 0 0 1 7-2.5A4 4 0 0 1 19 10c0 5.600-7 10-7 10z"/>',"down":'<path d="M6 9l6 6 6-6"/>'}
def IC(k,s=18,sw=2):
    if k in X: return f'<svg aria-hidden="true" width="{s}" height="{s}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="{sw}" stroke-linecap="round" stroke-linejoin="round">{X[k]}</svg>'
    return I(k,s,sw)
def rail(active):
    navs=["home","feed","new","search","live"]
    it="".join(f'<div style="width:48px;height:48px;border-radius:16px;{DOWN+";color:"+INK if k==active else "color:"+DIM};display:flex;align-items:center;justify-content:center">{IC(k,21)}</div>' for k in navs)
    o=ab(8,10,f'<div style="width:48px;height:48px;display:flex;align-items:center;justify-content:center;font-size:20px;font-weight:700;color:{INK}">Z<span style="width:5px;height:5px;border-radius:3px;background:{RED};margin:-10px 0 0 1px"></span></div>')
    o+=ab(8,76,f'<div style="display:flex;flex-direction:column;gap:8px">{it}</div>')
    o+=ab(8,H-2*M-116,f'<div style="width:48px;height:48px;border-radius:16px;color:{DIM};display:flex;align-items:center;justify-content:center">{IC("gear",21)}</div>')
    av=f'<div style="width:44px;height:44px;border-radius:22px;background:#8E8E88;color:#0B0B0B;display:flex;align-items:center;justify-content:center;font-size:18px;font-weight:700">T</div>'
    o+=ab(6,H-2*M-60,f'<div style="width:52px;height:52px;border-radius:26px;{DOWN if active=="me" else ""};display:flex;align-items:center;justify-content:center">{av}</div>')
    return P(M,M,RW,H-2*M,o,24)
def dock(lit=None):
    wv,wm,wb,wi=190,172,296,300; wt=CW-wv-wm-wb-wi-4*G; y=YB+G; x=X0; o=""
    o+=P(x,y,wi,DH,ab(10,10,f'<div style="display:flex;gap:12px;align-items:center">{tray(ab(4,4,cover(0,48,48,12,False)),56,56,16,"position:relative")}<div>{T(S[0][0],16)}<div style="display:flex;align-items:center;gap:6px;margin-top:2px">{dot(6)}{T(S[0][1],13,DIM,400)}</div></div></div>'),24); x+=wi+G
    o+=P(x,y,wb,DH,f'<div style="height:100%;display:flex;align-items:center;justify-content:center;gap:10px">{rnd("shuf")}{rnd("prev")}{rnd("play",48,WHITE,"#0B0B0B",20)}{rnd("next")}{rnd("rep")}</div>',24); x+=wb+G
    o+=P(x,y,wt,DH,f'<div style="height:100%;display:flex;align-items:center;gap:12px;padding:0 20px;font-size:12px;color:{DIM}">1:24{track(0.38,wt-40-70)}3:41</div>',24); x+=wt+G
    o+=P(x,y,wv,DH,f'<div style="height:100%;display:flex;align-items:center;gap:10px;padding:0 20px;color:{DIM}">{IC("vol")}{track(0.6,wv-40-28)}</div>',24); x+=wv+G
    md=lambda k:f'<div style="width:44px;height:44px;border-radius:14px;{DOWN if k==lit else UP2};color:{INK};display:flex;align-items:center;justify-content:center;position:relative">{IC(k)}{ab(33,5,dot(5)) if k==lit else ""}</div>'
    o+=P(x,y,wm,DH,f'<div style="height:100%;display:flex;align-items:center;justify-content:center;gap:8px">{md("head")}{md("lyr")}{md("queue")}</div>',24)
    return o
DOTS="background-image:radial-gradient(rgba(255,255,255,0.10) 1.2px,transparent 1.6px);background-size:14px 14px"
def home():
    rightW=344; midW=CW-rightW-G; topH=440; y2=M+topH+G; botH=YB-y2; o=rail("home")
    cs=260
    hero=(f'<div style="position:absolute;inset:0;{DOTS};-webkit-mask-image:linear-gradient(100deg,transparent 30%,#000 95%);mask-image:linear-gradient(100deg,transparent 30%,#000 95%)"></div>'
      +ab(28,24,f'<div style="display:flex;align-items:center;gap:10px">{dot(8)}{T("Trending in Vietnam",16)}</div>')
      +f'<div style="position:absolute;right:24px;top:18px">{switch(["Songs","Albums"],0)}</div>'
      +ab(28,topH-250,T("#1 this week · up 2 since yesterday",15,DIM,400)+T(S[0][0],84,INK,700,"letter-spacing:-2px;line-height:1.05;margin-top:6px")+T(S[0][1],20,DIM,400,"margin-top:6px"))
      +ab(28,topH-76,f'<div style="display:flex;gap:10px;align-items:center"><div style="height:48px;padding:0 24px;border-radius:24px;{WHITE};display:flex;align-items:center;gap:8px;font-size:16px;font-weight:700">{I("play",18,2)}Play</div>{rnd(IC("heart",20),48)}{rnd("more",48,UP2,INK,20)}</div>')
      +f'<div style="position:absolute;right:36px;top:{(topH-cs-16)//2+14}px">{tray(ab(8,8,cover(0,cs,cs,22)),cs+16,cs+16,30,"position:relative")}</div>'
      +f'<div style="position:absolute;right:36px;bottom:26px;display:flex;gap:6px;align-items:center"><div style="width:26px;height:6px;border-radius:3px;background:{INK}"></div>'+''.join(f'<div style="width:6px;height:6px;border-radius:3px;background:rgba(255,255,255,0.22)"></div>' for _ in range(4))+'</div>')
    o+=P(X0,M,midW,topH,hero)
    PLS=[("Nhạc Việt hot nhất",50),("Chill cuối tuần",40),("Lofi học bài",62),("Indie Việt",35)]
    rows="".join(f'<div style="height:66px;border-radius:20px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 16px 0 9px">{cover(k+3,48,48,13,False)}<div style="flex:1;min-width:0">{T(t,15)}{T(str(n)+" songs",13,DIM,400)}</div>{T(str(k+1),15,FAINT)}</div>' for k,(t,n) in enumerate(PLS))
    lst=(ab(24,24,T("Top playlists",20))+ab(14,70,f'<div style="width:{rightW-28}px;display:flex;flex-direction:column;gap:8px">{rows}</div>')
      +ab(14,topH-62,f'<div style="width:{rightW-28}px;height:46px;border-radius:23px;{UP2};color:{INK};display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:700">See all</div>'))
    o+=P(XR-rightW,M,rightW,topH,lst)
    bw1=int((midW-G)*0.58); bw2=midW-G-bw1
    gh=(botH-68-20-2*10)//3; gw=(bw1-44-10)//2
    MINE=[("Liked Songs","25 songs"),("Chill tối","18 songs"),("Đi làm","24 songs"),("Lofi","12 songs"),("Chạy bộ","31 songs"),("All songs","142 songs")]
    def tile(i,n,c,w,h):
        cv=f'<div style="width:{h-12}px;height:{h-12}px;border-radius:12px;background:#5B3FD0;color:#fff;display:flex;align-items:center;justify-content:center;flex:none">{IC("heart",22)}</div>' if n=="Liked Songs" else cover(i+2,h-12,h-12,12,False)
        return f'<div style="width:{w}px;height:{h}px;border-radius:18px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 6px;box-sizing:border-box">{cv}<div style="min-width:0">{T(n,15)}{T(c,12,DIM,400)}</div></div>'
    cells="".join(tile(i,n,c,gw,gh) for i,(n,c) in enumerate(MINE))
    b1=(ab(26,22,T("Your music",20))+f'<div style="position:absolute;right:20px;top:16px">{chip("Open library")}</div>'+ab(22,68,f'<div style="width:{bw1-44}px;display:flex;flex-wrap:wrap;gap:10px">{cells}</div>'))
    o+=P(X0,y2,bw1,botH,b1)
    AR=[("Lam Phong",12),("Hạ Vy",9),("Minh Khang",7),("An Nhiên",6),("Bảo Lâm",4),("Quốc Thiên",3)]
    GR=["#B9B9B2","#8E8E88","#6F6F6A","#A3A39C","#7C7C76","#C9C9C2"]
    cw=(bw2-40)//3; rh=(botH-66-14)//2
    def art(i,n,k): return f'<div style="width:{cw}px;height:{rh}px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:6px"><div style="width:76px;height:76px;border-radius:38px;{DOWN};display:flex;align-items:center;justify-content:center"><div style="width:64px;height:64px;border-radius:32px;background:{GR[i]};color:#0B0B0B;display:flex;align-items:center;justify-content:center;font-size:26px;font-weight:700">{n[0]}</div></div><div style="text-align:center">{T(n,14)}{T(str(k)+" songs",12,DIM,400,"text-align:center")}</div></div>'
    b2=(ab(24,22,T("Your artists",20))+f'<div style="position:absolute;right:18px;top:16px">{chip("See all")}</div>'+ab(20,64,f'<div style="width:{bw2-40}px;display:flex;flex-wrap:wrap">{"".join(art(i,n,k) for i,(n,k) in enumerate(AR))}</div>'))
    o+=P(X0+bw1+G,y2,bw2,botH,b2)
    rh2=(botH-66-18-3*8)//4
    rec="".join(f'<div style="height:{rh2}px;border-radius:16px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 14px 0 6px">{cover(i,rh2-12,rh2-12,11,False)}<div style="flex:1;min-width:0">{T(S[i][0],15)}{T(S[i][1],12,DIM,400)}</div>{T(d,12,FAINT,400)}</div>' for i,d in [(4,"2 min ago"),(5,"1 h ago"),(6,"Yesterday"),(7,"Yesterday")])
    b3=ab(24,22,T("Recently played",20))+ab(14,64,f'<div style="width:{rightW-28}px;display:flex;flex-direction:column;gap:8px">{rec}</div>')
    o+=P(XR-rightW,y2,rightW,botH,b3)
    return o+dock()
def library():
    o=rail("me"); pw=372; rx=X0+pw+G; rw=XR-rx
    bh=344
    rings="background:#151515;background-image:repeating-radial-gradient(circle at 68% 46%,rgba(255,255,255,0.055) 0 1px,transparent 1px 9px)"
    stat=lambda n,l:f'<div style="flex:1;height:64px;border-radius:18px;{UP2};display:flex;flex-direction:column;align-items:center;justify-content:center">{T(n,20)}{T(l,12,DIM,400)}</div>'
    prof=(f'<div style="position:absolute;left:10px;top:10px;width:{pw-20}px;height:{bh}px;border-radius:20px;{rings};box-shadow:inset 0 0 0 1px rgba(255,255,255,0.06)"></div>'
      +ab(pw-20-44,22,rnd("more",36,"background:rgba(0,0,0,0.45)",INK,18))
      +ab((pw-112)//2,36,f'<div style="width:112px;height:112px;border-radius:56px;background:#8E8E88;border:3px solid {INK};color:#0B0B0B;display:flex;align-items:center;justify-content:center;font-size:46px;font-weight:700;box-sizing:border-box">T</div>')
      +ab(0,156,f'<div style="width:{pw}px;display:flex;flex-direction:column;align-items:center;gap:4px"><div style="display:flex;align-items:baseline;gap:8px">{T("Tyson",34)}{T("#xxxx",14,FAINT,400)}</div><div style="display:flex;align-items:center;gap:8px">{dot(7)}{T("Last played · Sóng Đêm",14,INK,400)}</div>{T("75.4 hours this month",14,DIM,400)}</div>')
      +ab(22,bh-74,f'<div style="width:{pw-44}px;display:flex;gap:10px">{stat("3","followers")}{stat("2","following")}</div>')
      +ab(16,bh+26,f'<div style="width:{pw-32}px;display:flex;padding:4px;border-radius:24px;{DOWN};box-sizing:border-box"><div style="flex:1;height:40px;border-radius:20px;display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:700;color:{DIM}">Profile</div><div style="flex:1;height:40px;border-radius:20px;{UP2};display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:700;color:{INK}">Playlists</div></div>')
      +ab(16,bh+92,f'<div style="width:{pw-32}px;height:64px;border-radius:20px;background:#F2F2EF;color:#0B0B0B;display:flex;align-items:center;gap:12px;padding:0 14px;box-sizing:border-box"><div style="width:38px;height:38px;border-radius:19px;background:#0B0B0B;color:#F2F2EF;display:flex;align-items:center;justify-content:center;font-size:18px">✳</div><div style="flex:1"><div style="font-size:15px;font-weight:700">Christmas songs are on New</div><div style="font-size:12px;opacity:0.65">7 days to go · top songs in Vietnam</div></div>{I("side",18,2)}</div>')
      +ab(22,bh+178,T("This week",16))
      +ab(16,bh+208,f'<div style="width:{pw-32}px;display:flex;gap:10px">'+"".join(f'<div style="flex:1;height:74px;border-radius:18px;{DOWN};display:flex;flex-direction:column;align-items:center;justify-content:center">{T(n,22)}{T(l,12,DIM,400)}</div>' for n,l in [("142","songs"),("18.2 h","listened"),("9","playlists")])+'</div>')
      +ab(16,CH-62,f'<div style="width:{pw-32}px;height:46px;border-radius:23px;{UP2};color:{INK};display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:700">Edit profile</div>'))
    o+=P(X0,M,pw,CH,prof)
    # toolbar
    th=60
    tb=(ab(12,10,f'<div style="width:{rw-24-3*50-2}px;height:40px;border-radius:20px;{DOWN};display:flex;align-items:center;gap:10px;padding:0 16px;box-sizing:border-box;color:{DIM};font-size:15px">{IC("search",18)}Search your music</div>')
        +f'<div style="position:absolute;right:12px;top:10px;display:flex;gap:10px">{rnd(IC("folder",19),40,WHITE,"#0B0B0B")}<div style="width:40px;height:40px;border-radius:20px;{UP2};color:{INK};display:flex;align-items:center;justify-content:center;font-size:12px;font-weight:700">A–Z</div>{rnd(IC("grid",18),40)}</div>')
    o+=P(rx,M,rw,th,tb,30)
    y=M+th+G; ch=104
    cont=(ab(12,12,tray(ab(6,6,cover(0,68,68,14)),80,80,20,"position:relative"))
          +ab(110,18,T("Continue",13,DIM,400)+T(S[0][0],22,INK,700,"margin-top:2px")+T("Lam Phong · Chill tối",13,DIM,400))
          +ab(110,84,track(0.42,rw-110-250,6))+ab(rw-232,78,T("1:24 / 3:41",12,DIM,400))
          +f'<div style="position:absolute;right:20px;top:{(ch-56)//2}px">{rnd("play",56,WHITE,"#0B0B0B",22)}</div>')
    o+=P(rx,y,rw,ch,cont); y+=ch+G
    mh=300; gw=(rw-44-20)//3; gh=(mh-64-18-10)//2
    MINE=[("Liked Songs","Playlist · 16"),("Đi làm","Playlist · 24"),("Chill tối","Playlist · 18"),("Chạy bộ","Playlist · 31"),("Tàu Đêm","Bảo Lâm"),None]
    def quad(i,s):
        q=s//2-1
        return f'<div style="width:{s}px;height:{s}px;border-radius:12px;overflow:hidden;display:flex;flex-wrap:wrap;gap:2px;flex:none">'+"".join(cover(i+k,q,q,0,False) for k in range(4))+'</div>'
    def mt(i,it):
        s=gh-12
        if it is None:
            st=f'<div style="position:relative;width:{s}px;height:{s}px;flex:none">'+"".join(f'<div style="position:absolute;left:{k*7}px;top:{k*5}px;border-radius:10px;box-shadow:0 0 0 2px #070707">{cover(k+4,s-16,s-16,10,False)}</div>' for k in range(3))+'</div>'
            return f'<div style="width:{gw}px;height:{gh}px;border-radius:18px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 14px 0 6px;box-sizing:border-box">{st}<div style="flex:1">{T("12 more",15)}{T("See all",12,DIM,400)}</div><div style="color:{DIM}">{I("side",18,2)}</div></div>'
        n,c=it
        cv=(f'<div style="width:{s}px;height:{s}px;border-radius:12px;background:#5B3FD0;color:#fff;display:flex;align-items:center;justify-content:center;flex:none">{IC("heart",24)}</div>' if n=="Liked Songs" else cover(3,s,s,12) if n=="Tàu Đêm" else quad(i,s))
        return f'<div style="width:{gw}px;height:{gh}px;border-radius:18px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 6px;box-sizing:border-box">{cv}<div style="min-width:0">{T(n,16)}{T(c,12,DIM,400)}</div></div>'
    o+=P(rx,y,rw,mh,ab(24,22,T("Your music",20))+ab(22,64,f'<div style="width:{rw-44}px;display:flex;flex-wrap:wrap;gap:10px">{"".join(mt(i,it) for i,it in enumerate(MINE))}</div>')); y+=mh+G
    bh2=YB-y; cs=140; lw=4*cs+3*12+44; mw=rw-G-lw
    def rc(i,n,a): return f'<div style="width:{cs}px"><div style="width:{cs}px;border-radius:18px;{DOWN};padding:6px;box-sizing:border-box">{cover(i,cs-12,cs-12,13)}<div style="padding:8px 4px 4px">{T(n,14,INK,700,"overflow:hidden;text-overflow:ellipsis")}{T(a,12,DIM,400)}</div></div></div>'
    imp=f'<div style="width:{cs}px;height:{cs+44}px;border-radius:18px;border:2px dashed rgba(255,255,255,0.22);box-sizing:border-box;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:8px;color:{INK}">{I("plus",26,2)}{T("Import",14)}{T("From files",12,DIM,400)}</div>'
    ra=(ab(24,22,T("Recently added",20))+f'<div style="position:absolute;right:18px;top:16px">{chip("See all")}</div>'
        +ab(22,64,f'<div style="display:flex;gap:12px">{rc(3,"Tàu Đêm","Bảo Lâm")}{rc(5,"Nắng Hai Giờ","Hạ Vy")}{rc(2,"Đường Về","Minh Khang")}{imp}</div>'))
    o+=P(rx,y,lw,bh2,ra)
    rh=(bh2-64-16-3*8)//4
    MP=[(0,"3:40"),(2,"3:42"),(1,"4:02"),(3,"4:05")]
    mp="".join(f'<div style="height:{rh}px;border-radius:14px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 12px 0 12px">{T(str(j+1),13,FAINT)}{cover(i,rh-12,rh-12,10,False)}<div style="flex:1;min-width:0"><div style="display:flex;align-items:center;gap:8px">{T(S[i][0],14)}{dot(6) if j==0 else ""}</div>{T(S[i][1],11,DIM,400)}</div>{T(d,12,FAINT,400)}</div>' for j,(i,d) in enumerate(MP))
    o+=P(rx+lw+G,y,mw,bh2,ab(24,22,T("Most played",20))+f'<div style="position:absolute;right:18px;top:16px">{chip("See all")}</div>'+ab(14,64,f'<div style="width:{mw-28}px;display:flex;flex-direction:column;gap:8px">{mp}</div>'))
    return o+dock()
def player():
    import smoke as SM
    uri=SM.data_uri(666,390,(0.42,0.72,0.72),(0.13,0.28,0.31))
    sm=f'<div style="position:absolute;inset:0;background:center / cover no-repeat url({uri})"></div>'
    cs=440; cx=110; cy=(CH-cs-96)//2
    left=(ab(cx,cy,f'<div style="border-radius:36px;box-shadow:0 30px 60px rgba(0,0,0,0.45)">{cover(0,cs,cs,36)}</div>')
        +ab(cx,cy+cs+26,f'<div style="width:{cs}px;text-align:center"><div style="font-size:32px;font-weight:700;color:{INK}">{S[0][0]}</div><div style="font-size:18px;color:rgba(242,242,239,0.7);margin-top:4px">{S[0][1]}</div></div>'))
    lx=cx+cs+110; lw=CW-lx-70
    L=LYR+["Mình giữ lại một câu chưa kịp nói"]
    lines="".join(f'<div style="font-size:{40 if i==2 else 30}px;font-weight:700;line-height:1.25;color:{"#fff" if i==2 else "rgba(242,242,239,"+("0.5" if abs(i-2)==1 else "0.28")+")"}">{l}</div>' for i,l in enumerate(L))
    right=ab(lx,(CH-7*62)//2-10,f'<div style="width:{lw}px;display:flex;flex-direction:column;gap:22px">{lines}</div>')
    close=ab(22,20,rnd(IC("down",18,2.2),40,"background:#19191A;box-shadow:inset 0 1px 0 rgba(255,255,255,0.14),0 4px 10px rgba(0,0,0,0.5)"))
    return rail(None)+P(X0,M,CW,CH,sm+left+right+close,26,"background:#0E1114;box-shadow:inset 0 0 0 1px rgba(255,255,255,0.05),0 12px 24px rgba(0,0,0,0.6)")+dock("lyr")
BG="background:#0B0B0B"
B=[("PcDotHome","D1 · Dot: Home",home(),0),("PcDotLibrary","D2 · Dot: Library (opened from the avatar on the rail)",library(),1540),("PcDotPlayer","D3 · Dot: Player, smoke stage with the Dot frame",player(),3080)]
c=json.load(open('project/canvas.json'))
for n,t,body,x in B:
    board(n+".dc.html",n,body)
    c['boards'][n+".dc.html"]={"x":x,"y":2000,"w":1440,"h":900,"title":t,"page":"pc"}
    if n+".dc.html" not in c['order']: c['order'].append(n+".dc.html")
json.dump(c,open('project/canvas.json','w'),ensure_ascii=False)
print("ok")
