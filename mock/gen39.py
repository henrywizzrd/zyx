src=open('gen32.py').read()
exec(src[:src.find('# ---------- A:')])
PANEL="background:#17181B"
SOFT="background:rgba(255,255,255,0.07)"
def P(x,y,w,h,inner,r=26,bg=PANEL):
    return f'<div style="position:absolute;left:{x}px;top:{y}px;width:{w}px;height:{h}px;border-radius:{r}px;{bg};overflow:hidden">{inner}</div>'
def pill(t,on=False,h=36):
    st="background:#F2F2EF;color:#111" if on else f"{SOFT};color:{TX}"
    return f'<div style="height:{h}px;padding:0 16px;border-radius:{h//2}px;{st};display:flex;align-items:center;font-size:14px;font-weight:700">{t}</div>'
def toggle(on):
    return f'<div style="width:40px;height:24px;border-radius:12px;background:{"#F2F2EF" if on else "rgba(255,255,255,0.16)"};position:relative"><div style="position:absolute;top:3px;{"right" if on else "left"}:3px;width:18px;height:18px;border-radius:9px;background:{"#111" if on else "#F2F2EF"}"></div></div>'
MARK=[]
def minimal():
    M,G=16,12; railW=64; x0=M+railW+G; rightW=344; xr=W-M; midW=xr-x0-rightW-G
    dockH=76; yb=H-M-dockH-G
    topH=440; y2=M+topH+G; botH=yb-y2
    o=""
    navs=[("home",1),("feed",0),("new",0),("search",0),("live",0)]
    extra={"feed":'<path d="M5 5h14v10H9l-4 4z"/>',"new":'<path d="M4 17l6-6 4 4 6-7"/>'}
    def navicon(k): 
        if k in extra: return f'<svg aria-hidden="true" width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">{extra[k]}</svg>'
        return I(k,21,2)
    rail=ab(8,10,f'<div style="width:48px;height:48px;display:flex;align-items:center;justify-content:center;font-size:20px;font-weight:700;color:{TX}">Z<span style="width:5px;height:5px;border-radius:3px;background:#C8382E;margin:-10px 0 0 1px"></span></div>')
    rail+=ab(8,76,'<div style="display:flex;flex-direction:column;gap:8px">'+"".join(f'<div style="width:48px;height:48px;border-radius:14px;{"background:rgba(255,255,255,0.12);color:"+TX if on else "color:"+DIM};display:flex;align-items:center;justify-content:center">{navicon(k)}</div>' for k,on in navs)+'</div>')
    rail+=ab(8,H-2*M-112,f'<div style="width:48px;height:48px;border-radius:14px;color:{DIM};display:flex;align-items:center;justify-content:center">{I("gear",21,2)}</div>')
    rail+=ab(10,H-2*M-56,avatar("Tyson","#4B6BD6",44))
    o+=P(M,M,railW,H-2*M,rail,22)
    MARK.append(len(o))
    a1,b1=TINT[0]
    hero=(f'<div style="position:absolute;inset:0;background:linear-gradient(120deg,{b1} 0%,#17181B 62%)"></div>'
      +ab(midW-360,30,f'<div style="color:rgba(255,255,255,0.10)">{I("note",380,1)}</div>')
      +ab(28,24,pill("Trending in Vietnam",False,36))
      +f'<div style="position:absolute;right:24px;top:24px;display:flex;gap:8px">{pill("Songs",True)}{pill("Albums")}</div>'
      +ab(28,topH-236,f'<div style="font-size:15px;color:{DIM}">#1 this week · up 2 since yesterday</div><div style="font-size:80px;font-weight:700;letter-spacing:-2px;line-height:1.05;color:{TX};margin-top:6px">{S[0][0]}</div><div style="font-size:20px;color:{DIM};margin-top:6px">{S[0][1]}</div>')
      +ab(28,topH-72,f'<div style="height:48px;padding:0 24px;border-radius:24px;background:#F2F2EF;color:#111;display:flex;align-items:center;gap:8px;font-size:16px;font-weight:700">{I("play",18,2)}Play</div>')
      +f'<div style="position:absolute;right:28px;bottom:42px;display:flex;gap:6px;align-items:center"><div style="width:28px;height:4px;border-radius:2px;background:#F2F2EF"></div>'+''.join('<div style="width:10px;height:4px;border-radius:2px;background:rgba(255,255,255,0.25)"></div>' for _ in range(4))+'</div>')
    o+=P(x0,M,midW,topH,hero)
    rows=""
    PLS=[("Nhạc Việt hot nhất",50),("Chill cuối tuần",40),("Lofi học bài",62),("Indie Việt",35)]
    for k,(t,n) in enumerate(PLS):
        on=k==0
        rows+=f'<div style="height:64px;border-radius:20px;{"background:#F2F2EF;color:#111" if on else ""};display:flex;align-items:center;gap:12px;padding:0 14px 0 10px">{cover(k+3,44,44,12,False)}<div style="flex:1;min-width:0"><div style="font-size:15px;font-weight:700;{"" if on else "color:"+TX}">{t}</div><div style="font-size:13px;{"color:rgba(17,17,17,0.6)" if on else "color:"+DIM}">{n} songs</div></div><div style="font-size:13px;font-weight:700;{"color:#111" if on else "color:"+FAINT}">{k+1}</div></div>'
    lst=(ab(24,22,pill("Top playlists",False,34))+ab(12,74,f'<div style="width:{rightW-24}px;display:flex;flex-direction:column;gap:4px">{rows}</div>')
      +ab(16,topH-64,f'<div style="width:{rightW-32}px;height:48px;border-radius:24px;{SOFT};color:{TX};display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:700">See all</div>'))
    o+=P(xr-rightW,M,rightW,topH,lst)
    # bottom: your music | artist | up next
    bw1=int((midW-G)*0.58); bw2=midW-G-bw1
    gh=(botH-70-22-2*10)//3; gw=(bw1-44-10)//2
    MINE=[("Liked Songs","25 songs"),("Chill tối","18 songs"),("Đi làm","24 songs"),("Lofi","12 songs"),("Chạy bộ","31 songs"),("All songs","142 songs")]
    cells="".join(f'<div style="width:{gw}px;height:{gh}px;border-radius:16px;{SOFT};overflow:hidden;display:flex;align-items:center;gap:12px">{cover(i+2,gh,gh,0,False)}<div style="min-width:0"><div style="font-size:15px;font-weight:700;color:{TX};white-space:nowrap;overflow:hidden;text-overflow:ellipsis">{n}</div><div style="font-size:12px;color:{DIM}">{c}</div></div></div>' for i,(n,c) in enumerate(MINE))
    b1=(ab(26,22,f'<div style="font-size:20px;font-weight:700;color:{TX}">Your music</div>')
        +f'<div style="position:absolute;right:22px;top:18px">{pill("Open library",False,32)}</div>'
        +ab(22,70,f'<div style="width:{bw1-44}px;display:flex;flex-wrap:wrap;gap:10px">{cells}</div>'))
    o+=P(x0,y2,bw1,botH,b1)
    AR=[("Lam Phong","#2E6C73",12),("Hạ Vy","#8A4B3A",9),("Minh Khang","#4B3F8C",7),("An Nhiên","#3D7A50",6),("Bảo Lâm","#8C3F68",4),("Quốc Thiên","#7A6F2E",3)]
    cw=(bw2-48)//3; rh=(botH-70-18)//2
    arts="".join(f'<div style="width:{cw}px;height:{rh}px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:6px">{avatar(n,c,68)}<div style="text-align:center"><div style="font-size:14px;font-weight:700;color:{TX};white-space:nowrap">{n}</div><div style="font-size:12px;color:{DIM}">{k} songs</div></div></div>' for n,c,k in AR)
    b2=(ab(24,22,f'<div style="font-size:20px;font-weight:700;color:{TX}">Your artists</div>')
        +f'<div style="position:absolute;right:20px;top:18px">{pill("See all",False,32)}</div>'
        +ab(24,66,f'<div style="width:{bw2-48}px;display:flex;flex-wrap:wrap">{arts}</div>'))
    o+=P(x0+bw1+G,y2,bw2,botH,b2)
    rh2=(botH-70-20-3*8)//4
    rec="".join(f'<div style="height:{rh2}px;display:flex;align-items:center;gap:12px">{cover(i,rh2-6,rh2-6,12,False)}<div style="flex:1;min-width:0"><div style="font-size:15px;font-weight:700;color:{TX};white-space:nowrap;overflow:hidden;text-overflow:ellipsis">{S[i][0]}</div><div style="font-size:12px;color:{DIM}">{S[i][1]}</div></div><div style="font-size:12px;color:{FAINT}">{d}</div></div>' for i,d in [(4,"2 min ago"),(5,"1 h ago"),(6,"Yesterday"),(7,"Yesterday")])
    b3=(ab(24,22,f'<div style="font-size:20px;font-weight:700;color:{TX}">Recently played</div>')
        +ab(24,68,f'<div style="width:{rightW-48}px;display:flex;flex-direction:column;gap:8px">{rec}</div>'))
    o+=P(xr-rightW,y2,rightW,botH,b3)
    MARK.append(len(o))
    # dock in five pieces, on every page: song, the five buttons, time, volume, listening mode / lyrics / queue
    dw=xr-x0; dy=yb+G
    small=lambda n:f'<div style="width:40px;height:40px;border-radius:20px;color:{TX};display:flex;align-items:center;justify-content:center">{I(n,18,2)}</div>'
    extra2={"head":'<path d="M5 15v-3a7 7 0 0 1 14 0v3"/><rect x="4" y="14" width="4" height="6" rx="1.5"/><rect x="16" y="14" width="4" height="6" rx="1.5"/>'}
    ic=lambda k:f'<svg aria-hidden="true" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">{extra2[k]}</svg>' if k in extra2 else I(k,18,2)
    wv,wm,wb,wi=190,172,296,300
    wt=dw-wv-wm-wb-wi-4*G
    DK="background:#1D1E22"
    x=x0
    o+=P(x,dy,wi,dockH,ab(12,12,f'<div style="display:flex;gap:12px;align-items:center">{cover(0,52,52,14,False)}<div><div style="font-size:16px;font-weight:700;color:{TX}">{S[0][0]}</div><div style="font-size:13px;color:{DIM}">{S[0][1]}</div></div></div>'),24,DK); x+=wi+G
    o+=P(x,dy,wb,dockH,f'<div style="height:100%;display:flex;align-items:center;justify-content:center;gap:8px">{small("shuf")}{small("prev")}<div style="width:48px;height:48px;border-radius:24px;background:#F2F2EF;color:#111;display:flex;align-items:center;justify-content:center">{I("play",20,2)}</div>{small("next")}{small("rep")}</div>',24,DK); x+=wb+G
    o+=P(x,dy,wt,dockH,f'<div style="height:100%;display:flex;align-items:center;gap:12px;padding:0 20px;font-size:12px;color:{DIM}">1:24{bar(0.38,wt-40-70,4)}3:41</div>',24,DK); x+=wt+G
    o+=P(x,dy,wv,dockH,f'<div style="height:100%;display:flex;align-items:center;gap:10px;padding:0 20px;color:{DIM}">{I("vol",18,2)}{bar(0.6,wv-40-28,4)}</div>',24,DK); x+=wv+G
    mode=lambda k,on=False:f'<div style="width:44px;height:44px;border-radius:14px;{"background:#F2F2EF;color:#111" if on else SOFT+";color:"+TX};display:flex;align-items:center;justify-content:center">{ic(k)}</div>'
    o+=P(x,dy,wm,dockH,f'<div style="height:100%;display:flex;align-items:center;justify-content:center;gap:8px">{mode("head")}{mode("lyr")}{mode("queue")}</div>',24,DK)
    return o
BG="background:#000"
full=minimal()
RAIL=full[:MARK[0]].replace('background:rgba(255,255,255,0.12);color:'+TX,'color:'+DIM,1)
DOCK=full[MARK[1]:]
def player():
    M,G=16,12; x0=M+64+G; xr=W-M; pw=xr-x0; ph=H-M-76-G-M
    import smoke as SM
    uri=SM.data_uri(666,390,(0.42,0.72,0.72),(0.13,0.28,0.31))
    smoke=f'<div style="position:absolute;inset:0;background:center / cover no-repeat url({uri})"></div>'
    cs=440; cx=110; cy=(ph-cs-96)//2
    left=(ab(cx,cy,f'<div style="border-radius:36px;box-shadow:0 30px 60px rgba(0,0,0,0.45)">{cover(0,cs,cs,36)}</div>')
        +ab(cx,cy+cs+26,f'<div style="width:{cs}px;text-align:center"><div style="font-size:32px;font-weight:700;color:{TX}">{S[0][0]}</div><div style="font-size:18px;color:rgba(242,242,239,0.7);margin-top:4px">{S[0][1]}</div></div>'))
    lx=cx+cs+110; lw=pw-lx-70
    L=LYR+["Mình giữ lại một câu chưa kịp nói"]
    lines="".join(f'<div style="font-size:{40 if i==2 else 30}px;font-weight:700;line-height:1.25;color:{"#fff" if i==2 else "rgba(242,242,239,"+("0.5" if abs(i-2)==1 else "0.28")+")"}">{l}</div>' for i,l in enumerate(L))
    right=ab(lx,(ph-7*62)//2-10,f'<div style="width:{lw}px;display:flex;flex-direction:column;gap:22px">{lines}</div>')
    close=f'<div style="position:absolute;left:24px;top:22px;width:40px;height:40px;border-radius:20px;background:rgba(255,255,255,0.12);color:{TX};display:flex;align-items:center;justify-content:center"><svg aria-hidden="true" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 9l6 6 6-6"/></svg></div>'
    dock=DOCK.replace(f'<div style="width:44px;height:44px;border-radius:14px;{SOFT};color:{TX};display:flex;align-items:center;justify-content:center">{I("lyr",18,2)}',f'<div style="width:44px;height:44px;border-radius:14px;background:#F2F2EF;color:#111;display:flex;align-items:center;justify-content:center">{I("lyr",18,2)}',1)
    return RAIL+P(x0,M,pw,ph,smoke+left+right+close,26,"background:#0E1114")+dock
def player_queue():
    M,G=16,12; x0=M+64+G; xr=W-M; pw=xr-x0; ph=H-M-76-G-M
    import smoke as SM
    uri=SM.data_uri(666,390,(0.42,0.72,0.72),(0.13,0.28,0.31))
    smoke=f'<div style="position:absolute;inset:0;background:center / cover no-repeat url({uri})"></div>'
    cs=440; cx=110; cy=(ph-cs-96)//2
    left=(ab(cx,cy,f'<div style="border-radius:36px;box-shadow:0 30px 60px rgba(0,0,0,0.45)">{cover(0,cs,cs,36)}</div>')
        +ab(cx,cy+cs+26,f'<div style="width:{cs}px;text-align:center"><div style="font-size:32px;font-weight:700;color:{TX}">{S[0][0]}</div><div style="font-size:18px;color:rgba(242,242,239,0.7);margin-top:4px">{S[0][1]}</div></div>'))
    lx=cx+cs+110; lw=pw-lx-70
    DUR=["3:20","4:02","3:12","4:05","2:58","3:30","3:48"]
    rows="".join(f'<div style="height:64px;display:flex;align-items:center;gap:14px;padding:0 14px;border-radius:18px;{"background:rgba(0,0,0,0.28)" if j==0 else ""}">{cover(i,46,46,12,False)}<div style="flex:1;min-width:0"><div style="font-size:17px;font-weight:700;color:#fff">{S[i][0]}</div><div style="font-size:13px;color:rgba(242,242,239,0.7)">{S[i][1]}</div></div><div style="font-size:13px;color:rgba(242,242,239,0.6)">{DUR[j]}</div><div style="color:rgba(242,242,239,0.5)">{I("more",18,2)}</div></div>' for j,i in enumerate([1,2,3,4,5,6,7]))
    right=(ab(lx,70,f'<div style="width:{lw}px;display:flex;align-items:flex-end;justify-content:space-between"><div><div style="font-size:30px;font-weight:700;color:#fff">Up next</div><div style="font-size:15px;color:rgba(242,242,239,0.7);margin-top:2px">7 songs · from Trending in Vietnam</div></div><div style="height:36px;padding:0 16px;border-radius:18px;background:rgba(0,0,0,0.28);color:#fff;display:flex;align-items:center;font-size:14px;font-weight:700">Clear</div></div>')
        +ab(lx-14,150,f'<div style="width:{lw+28}px;display:flex;flex-direction:column;gap:6px">{rows}</div>'))
    close=f'<div style="position:absolute;left:24px;top:22px;width:40px;height:40px;border-radius:20px;background:rgba(255,255,255,0.12);color:{TX};display:flex;align-items:center;justify-content:center"><svg aria-hidden="true" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 9l6 6 6-6"/></svg></div>'
    dock=DOCK.replace(f'<div style="width:44px;height:44px;border-radius:14px;{SOFT};color:{TX};display:flex;align-items:center;justify-content:center">{I("queue",18,2)}',f'<div style="width:44px;height:44px;border-radius:14px;background:#F2F2EF;color:#111;display:flex;align-items:center;justify-content:center">{I("queue",18,2)}',1)
    return RAIL+P(x0,M,pw,ph,smoke+left+right+close,26,"background:#0E1114")+dock

board("PcPlayerQueue.dc.html","PcPlayerQueue",player_queue())
print("ok")
