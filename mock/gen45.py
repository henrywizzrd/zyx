import json, math
src=open('gen44.py').read()
exec(src[:src.rfind('BG="background:#0B0B0B"')])
X["clock"]='<circle cx="12" cy="12" r="8"/><path d="M12 8v4l3 2"/>'; X["check"]='<path d="M5 12l5 5 9-10"/>'; X["user"]='<circle cx="12" cy="8" r="4"/><path d="M4 20a8 8 0 0 1 16 0"/>'
X["sliders"]='<path d="M5 7h14M5 17h14"/><circle cx="9" cy="7" r="2"/><circle cx="15" cy="17" r="2"/>'; X["globe"]='<circle cx="12" cy="12" r="8"/><path d="M4 12h16M12 4c3 3 3 13 0 16M12 4c-3 3-3 13 0 16"/>'
X["info"]='<circle cx="12" cy="12" r="8"/><path d="M12 11v5M12 8v.5"/>'; X["doc"]='<path d="M7 4h7l4 4v12H7z"/><path d="M10 12h5M10 16h5"/>'; X["win"]='<rect x="4" y="5" width="16" height="14" rx="2"/><path d="M4 9h16"/>'
X["album"]='<circle cx="12" cy="12" r="8"/><circle cx="12" cy="12" r="2"/>'; X["next2"]='<path d="M5 12h10M11 8l4 4-4 4M19 6v12"/>'; X["trash"]='<path d="M5 7h14M9 7V5h6v2M7 7l1 12h8l1-12"/>'
def railg():
    o=rail(None); g=f'<div style="width:48px;height:48px;border-radius:16px;color:{DIM};display:flex;align-items:center;justify-content:center">{IC("gear",21)}</div>'
    return o.replace(g,g.replace(f"color:{DIM}",f"{DOWN};color:{INK}"))
def tog(on): return f'<div style="width:46px;height:28px;border-radius:14px;{DOWN};position:relative;flex:none"><div style="position:absolute;top:4px;{"right" if on else "left"}:4px;width:20px;height:20px;border-radius:10px;background:{INK if on else "#5A5A58"}"></div>{ab(-12,10,dot(6)) if on else ""}</div>'
def btnW(t,ic=None,h=44): return f'<div style="height:{h}px;padding:0 20px;border-radius:{h//2}px;{WHITE};display:flex;align-items:center;gap:8px;font-size:15px;font-weight:700">{I(ic,16,2) if ic else ""}{t}</div>'
def btnU(t,ic=None,h=44): return f'<div style="height:{h}px;padding:0 18px;border-radius:{h//2}px;{UP2};color:{INK};display:flex;align-items:center;gap:8px;font-size:15px;font-weight:700">{IC(ic,16) if ic else ""}{t}</div>'
# ---------- Playlist ----------
PL=[(0,"Sóng Đêm","Lam Phong","Chill tối","2 days ago","3:41"),(1,"Mưa Tháng Sáu","Hạ Vy","Mùa Mưa","2 days ago","4:02"),(2,"Đường Về","Minh Khang","Đường Về","5 days ago","3:12"),(3,"Phố Không Đèn","Lam Phong","Chill tối","1 week ago","4:05"),(4,"Gió Mùa Cũ","An Nhiên","Gió","1 week ago","2:58"),(5,"Tàu Đêm","Bảo Lâm","Ga Cuối","2 weeks ago","3:30"),(6,"Nắng Hai Giờ","Hạ Vy","Mùa Mưa","2 weeks ago","3:48"),(0,"Biển Xa","Minh Khang","Đường Về","3 weeks ago","3:20"),(1,"Đèn Vàng","Quốc Thiên","Đèn Vàng","1 month ago","3:55"),(2,"Ngõ Nhỏ","An Nhiên","Gió","1 month ago","3:07"),(3,"Mùa Đông Này","Bảo Lâm","Ga Cuối","1 month ago","4:11"),(4,"Hẻm Mưa","Lam Phong","Chill tối","2 months ago","3:26")]
def table(rows,w,h,playing=0,cols=("Album","Added")):
    hdr=f'<div style="height:30px;display:flex;align-items:center;gap:14px;padding:0 14px;color:{FAINT};font-size:12px"><div style="width:26px">#</div><div style="width:44px"></div><div style="flex:1">Title</div><div style="width:170px">{cols[0]}</div><div style="width:110px">{cols[1]}</div><div style="width:44px;text-align:right">Time</div><div style="width:24px"></div></div>'
    def row(j,r):
        c,t,a,al,ad,d=r; on=j==playing
        return (f'<div style="height:52px;border-radius:16px;{UP2 if on else ""};display:flex;align-items:center;gap:14px;padding:0 14px">{T(str(j+1),14,INK if on else DIM,700,"width:26px")}{cover(c,44,44,10,False)}'
                f'<div style="flex:1;min-width:0"><div style="display:flex;align-items:center;gap:8px">{T(t,15)}{dot(6) if on else ""}</div>{T(a,12,DIM,400)}</div>'
                f'{T(al,13,DIM,400,"width:170px")}{T(ad,13,DIM,400,"width:110px")}{T(d,13,DIM,400,"width:44px;text-align:right")}<div style="width:24px;color:{DIM}">{I("more",16,2)}</div></div>')
    return f'<div style="width:{w}px;height:{h}px;border-radius:22px;{DOWN};padding:6px 8px;box-sizing:border-box;overflow:hidden">{hdr}<div style="display:flex;flex-direction:column;gap:4px">{"".join(row(j,r) for j,r in enumerate(rows))}</div></div>'
def playlist_page():
    o=rail(None); lw=392; cs=lw-56
    left=(ab(20,20,rnd("back",40))+ab(lw-60,20,rnd("more",40))
          +ab(20,76,tray(ab(8,8,f'<div style="width:{cs}px;height:{cs}px;border-radius:20px;overflow:hidden;display:flex;flex-wrap:wrap;gap:3px">'+"".join(cover(k,(cs-3)//2,(cs-3)//2,0,False) for k in range(4))+'</div>'),cs+16,cs+16,28,"position:relative"))
          +ab(24,cs+112,T("Playlist",13,DIM,400)+T("Chill tối",38,INK,700,"letter-spacing:-1px;margin-top:2px")
              +f'<div style="display:flex;align-items:center;gap:8px;margin-top:8px">{av("Tyson",24,1)}{T("Tyson · 18 songs · 1 h 06 min",13,DIM,400)}</div>'
              +T("Mấy bài nghe lúc tối muộn, mưa càng hợp.",14,INK,400,"margin-top:14px;white-space:normal;width:"+str(lw-48)+"px;line-height:1.45"))
          +ab(24,CH-70,f'<div style="display:flex;gap:10px">{btnW("Play","play",48)}{rnd("shuf",48)}<div style="height:48px;padding:0 16px;border-radius:24px;{UP2};color:{INK};display:flex;align-items:center;font-size:14px;font-weight:700">A–Z</div>{rnd("plus",48)}</div>'))
    o+=P(X0,M,lw,CH,left)
    rx=X0+lw+G; rw=XR-rx
    right=(ab(20,16,f'<div style="width:{rw-40}px;display:flex;align-items:center;gap:12px"><div style="flex:1;height:44px;border-radius:22px;{DOWN};display:flex;align-items:center;gap:10px;padding:0 16px;color:{DIM};font-size:15px">{IC("search",18)}Search in this playlist</div>{chip("Your order",36)}</div>')
           +ab(14,76,table(PL,rw-28,CH-90)))
    o+=P(rx,M,rw,CH,right)
    return o+dock()
# ---------- Artist ----------
def artist_page():
    o=rail(None); bh=320
    photo=(f'<div style="position:absolute;left:0;top:0;width:{CW}px;height:{bh+40}px;background:radial-gradient(120% 140% at 75% 10%,#8E8E88 0%,#3A3A38 45%,#151515 85%)"></div>'
           f'<div style="position:absolute;left:0;top:0;width:{CW}px;height:{bh+40}px;{DOTOV};opacity:0.8"></div>'
           +ab(CW-420,40,f'<div style="width:300px;height:300px;border-radius:150px;background:#B9B9B2;opacity:0.55;display:flex;align-items:center;justify-content:center;font-size:140px;font-weight:700;color:#0B0B0B">L</div>')
           +ab(20,20,rnd("back",40,"background:rgba(0,0,0,0.45)"))
           +ab(36,150,T("Artist",14,"rgba(255,255,255,0.75)",400)+T("Lam Phong",80,INK,700,"letter-spacing:-2px;line-height:1")+f'<div style="display:flex;align-items:center;gap:8px;margin-top:12px">{dot(7)}{T("24 songs in your music · on YouTube Music",15,"rgba(255,255,255,0.8)",400)}</div>'))
    sy=bh; sh=CH-bh
    pop=[(0,"Sóng Đêm","Chill tối","3:41"),(3,"Phố Không Đèn","Chill tối","4:05"),(5,"Hẻm Mưa","Chill tối","3:26"),(2,"Sóng Đêm (Acoustic)","Single","3:58")]
    pr="".join(f'<div style="height:52px;border-radius:14px;{UP2 if j==0 else ""};display:flex;align-items:center;gap:14px;padding:0 14px">{T(str(j+1),14,DIM,700,"width:16px")}{cover(c,40,40,10,False)}<div style="flex:1">{T(t,15)}{T(al,12,DIM,400)}</div>{T(d,13,DIM,400)}<div style="color:{DIM}">{I("more",16,2)}</div></div>' for j,(c,t,al,d) in enumerate(pop))
    lw=640
    sheet=(ab(28,22,f'<div style="display:flex;gap:10px;align-items:center">{btnW("Play","play",48)}{rnd("shuf",48)}{btnU("Following","check",40)}</div>')
           +ab(28,92,T("Popular",18))+ab(20,124,f'<div style="width:{lw}px;border-radius:20px;{DOWN};padding:6px;box-sizing:border-box;display:flex;flex-direction:column;gap:4px">{pr}</div>'))
    ax=lw+60; cs=128
    al="".join(f'<div style="width:{cs}px">{cover(c,cs,cs,16)}<div style="padding-top:8px">{T(t,14)}{T(y,12,DIM,400)}</div></div>' for c,t,y in [(0,"Chill tối","Album · 2025"),(2,"Sóng Đêm","Single · 2026"),(4,"Hẻm Mưa","EP · 2024")])
    fans="".join(f'<div style="display:flex;flex-direction:column;align-items:center;gap:6px;width:90px">{av(n,64,i)}{T(n,12)}</div>' for n,i in [("Hạ Vy",1),("Bảo Lâm",4),("An Nhiên",3),("Minh Khang",2)])
    sheet+=ab(ax,92,T("Albums and singles",18))+ab(ax,128,f'<div style="display:flex;gap:16px">{al}</div>')
    sheet+=ab(ax,330,T("Fans also like",18))+ab(ax,362,f'<div style="display:flex;gap:14px">{fans}</div>')
    sheet+=f'<div style="position:absolute;right:24px;top:28px;color:{DIM}">{I("more",20,2)}</div>'
    sh_div=f'<div style="position:absolute;left:0;top:{sy}px;width:{CW}px;height:{sh}px;border-radius:30px 30px 0 0;background:#141415;box-shadow:0 -14px 30px rgba(0,0,0,0.45),inset 0 1px 0 rgba(255,255,255,0.08)">{sheet}</div>'
    o+=P(X0,M,CW,CH,photo+sh_div)
    return o+dock()
# ---------- Profile of another user ----------
def user_page():
    o=rail("feed"); pw=372; bh=300
    rings="background:#151515;background-image:repeating-radial-gradient(circle at 30% 40%,rgba(255,255,255,0.055) 0 1px,transparent 1px 9px)"
    stat=lambda n,l:f'<div style="flex:1;height:60px;border-radius:18px;{UP2};display:flex;flex-direction:column;align-items:center;justify-content:center">{T(n,19)}{T(l,12,DIM,400)}</div>'
    prof=(f'<div style="position:absolute;left:10px;top:10px;width:{pw-20}px;height:{bh}px;border-radius:20px;{rings};box-shadow:inset 0 0 0 1px rgba(255,255,255,0.06)"></div>'
          +ab(22,22,rnd("back",36,"background:rgba(0,0,0,0.45)"))+ab(pw-58,22,rnd("more",36,"background:rgba(0,0,0,0.45)"))
          +ab((pw-112)//2,40,f'<div style="border:3px solid {INK};border-radius:50%">{av("Hạ Vy",106,1,True,"#151515")}</div>')
          +ab(0,166,f'<div style="width:{pw}px;display:flex;flex-direction:column;align-items:center;gap:4px">{T("Hạ Vy",32)}<div style="display:flex;align-items:center;gap:8px">{dot(7)}{T("Listening to Mưa Tháng Sáu",14,INK,400)}</div>{T("41.2 hours this month",13,DIM,400)}</div>')
          +ab(22,bh-58,f'<div style="width:{pw-44}px;display:flex;gap:10px">{stat("128","followers")}{stat("64","following")}</div>')
          +ab(16,bh+26,f'<div style="width:{pw-32}px;display:flex;gap:10px"><div style="flex:1;height:48px;border-radius:24px;{WHITE};display:flex;align-items:center;justify-content:center;gap:8px;font-size:15px;font-weight:700">{IC("check",17)}Following</div>{rnd(IC("share",18),48)}</div>')
          +ab(22,bh+102,T("Top this month",16))
          +ab(16,bh+134,f'<div style="width:{pw-32}px;display:flex;flex-direction:column;gap:6px">'+"".join(f'<div style="height:52px;border-radius:14px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 12px 0 6px">{cover(c,40,40,10,False)}<div style="flex:1">{T(t,14)}{T(a,12,DIM,400)}</div>{T(n,12,DIM,400)}</div>' for c,t,a,n in [(1,"Mưa Tháng Sáu","Hạ Vy","42 plays"),(0,"Sóng Đêm","Lam Phong","31 plays"),(6,"Nắng Hai Giờ","Hạ Vy","18 plays")])+'</div>'))
    o+=P(X0,M,pw,CH,prof)
    rx=X0+pw+G; rw=XR-rx
    cs=(rw-44-3*14)//4
    pls="".join(f'<div style="width:{cs}px;border-radius:18px;{DOWN};padding:6px;box-sizing:border-box">{cover(c,cs-12,cs-80,13)}<div style="padding:8px 4px 2px">{T(t,14)}{T(n,12,DIM,400)}</div></div>' for c,t,n in [(1,"Mưa đầu mùa","22 songs"),(3,"Đi làm sớm","30 songs"),(5,"Ngủ ngon","14 songs"),(6,"Lofi đêm","40 songs")])
    top=ab(20,16,switch(["Posts","Playlists"],1,44))+ab(22,84,T("Public playlists",18))+ab(22,120,f'<div style="display:flex;gap:14px">{pls}</div>')
    py=120+cs-80+12+60+30
    def mini(t,a,c,cap,cnt):
        return (f'<div style="flex:1;border-radius:22px;background:#141415;box-shadow:inset 0 1px 0 rgba(255,255,255,0.06);padding:16px;box-sizing:border-box">{T(cap,14,INK,400,"white-space:normal;margin-bottom:12px")}'
                f'<div style="height:120px;border-radius:18px;background:linear-gradient(135deg,{TINT[c][0]} -40%,{TINT[c][1]} 75%);position:relative;overflow:hidden">{ab(14,14,cover(c,92,92,14))}{ab(122,24,T(t,22,"#fff")+T(a,14,"rgba(255,255,255,0.75)",400))}{ab(122,74,wave(220,26,0.5,2.0,5,3))}</div>'
                f'<div style="display:flex;gap:8px;margin-top:12px">{pill("heart_on",cnt[0])}{pill("comment",cnt[1])}</div></div>')
    top+=ab(22,py,T("Recent posts",18))+ab(22,py+36,f'<div style="width:{rw-44}px;display:flex;gap:14px">{mini("Mưa Tháng Sáu","Hạ Vy",1,"Bài mới của mình, nghe thử nha",("212","31"))}{mini("Nắng Hai Giờ","Hạ Vy",6,"Chiều nay nắng quá",("96","8"))}</div>')
    o+=P(rx,M,rw,CH,top)
    return o+dock()
# ---------- overlays ----------
def dimmed(behind,modal): return behind+f'<div style="position:absolute;inset:0;background:rgba(0,0,0,0.62)"></div>'+modal
def modal(x,y,w,h,inner): return P(x,y,w,h,inner,30,"background:#1B1B1C;box-shadow:inset 0 1px 0 rgba(255,255,255,0.12),0 30px 80px rgba(0,0,0,0.8)")
def share_popup():
    w,h=760,620; x=(W-w)//2; y=(H-h)//2-20
    a,b=TINT[0]; pw=w-56; ph=250
    prev=(f'<div style="position:relative;width:{pw}px;height:{ph}px;border-radius:24px;overflow:hidden;background:linear-gradient(135deg,{a} -40%,{b} 75%)"><div style="position:absolute;inset:0;{DOTOV};-webkit-mask-image:linear-gradient(110deg,transparent 35%,#000 100%);mask-image:linear-gradient(110deg,transparent 35%,#000 100%)"></div>'
          +ab(22,22,f'<div style="border-radius:16px;box-shadow:0 12px 26px rgba(0,0,0,0.35)">{cover(0,206,206,16)}</div>')
          +ab(252,34,T("Sóng Đêm",40,"#fff",700,"letter-spacing:-1px")+T("Lam Phong · Chill tối",16,"rgba(255,255,255,0.78)",400,"margin-top:2px"))
          +ab(252,130,wave(pw-280,40,0.38,1.0))+ab(pw-86,ph-40,MARK())+'</div>')
    inner=(ab(28,24,T("Share to Feed",22))+ab(w-64,20,rnd("x",36))
           +ab(28,74,f'<div style="display:flex;gap:12px;align-items:center">{switch(["Song card","Lyrics card","My week"],0,44)}</div>')
           +ab(28,136,prev)
           +ab(28,136+ph+16,f'<div style="width:{pw}px;height:58px;border-radius:18px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 10px;box-sizing:border-box">{cover(0,40,40,10,False)}<div style="flex:1">{T("Sóng Đêm",14)}{T("Playing now",12,DIM,400)}</div>{chip("Change",32)}</div>')
           +ab(28,136+ph+86,f'<div style="width:{pw}px;height:48px;border-radius:24px;{DOWN};display:flex;align-items:center;padding:0 18px;box-sizing:border-box;color:{DIM};font-size:15px">Say something about it</div>')
           +f'<div style="position:absolute;right:28px;bottom:24px;display:flex;gap:10px">{btnU("Cancel",None,44)}{btnW("Post",None,44)}</div>'
           +ab(28,h-56,f'<div style="display:flex;align-items:center;gap:8px">{T("Visible to",13,DIM,400)}{chip("Everyone",30)}</div>'))
    behind=rail("feed")+following()+center()+listening()+dock()
    return dimmed(behind,modal(x,y,w,h,inner))
def popups():
    bg=f'<div style="position:absolute;inset:0;{DOTS}"></div>'
    def lab(x,y,t): return ab(x,y,T(t,14,DIM,400))
    # listening now
    lw,lh=380,560; lx,ly=60,150
    ln=(ab((lw-236)//2,28,tray(ab(8,8,cover(1,220,220,22)),236,236,28,"position:relative"))
        +ab(0,284,f'<div style="width:{lw}px;text-align:center">{T("Mưa Tháng Sáu",26)}{T("Hạ Vy",15,DIM,400,"margin-top:2px")}</div>')
        +ab(28,356,f'<div style="width:{lw-56}px;height:44px;border-radius:16px;{DOWN};display:flex;align-items:center;gap:10px;padding:0 12px;box-sizing:border-box">{av("Hạ Vy",28,1,True,"#070707")}{T("Hạ Vy is listening · 2 min",13,INK,400)}</div>')
        +ab(28,414,f'<div style="width:{lw-56}px;display:flex;flex-direction:column;gap:10px"><div style="height:46px;border-radius:23px;{WHITE};display:flex;align-items:center;justify-content:center;gap:8px;font-size:15px;font-weight:700">{I("play",15,2)}Play in ZYX</div><div style="display:flex;gap:10px"><div style="flex:1;height:42px;border-radius:21px;{UP2};color:{INK};display:flex;align-items:center;justify-content:center;font-size:13px;font-weight:700">YouTube Music</div><div style="flex:1;height:42px;border-radius:21px;{UP2};color:{INK};display:flex;align-items:center;justify-content:center;font-size:13px;font-weight:700">Apple Music</div></div></div>'))
    o=bg+lab(lx,ly-34,"Listening now · from Feed")+modal(lx,ly,lw,lh,ln)
    # song menu
    mw=300; mx=lx+lw+60; my=150
    items=[("next2","Play next"),("queue","Add to queue"),("plus","Add to playlist","›"),("user","Go to artist"),("album","Go to album"),("share","Share to Feed")]
    it="".join(f'<div style="height:44px;border-radius:14px;{DOWN if k==0 else ""};display:flex;align-items:center;gap:12px;padding:0 12px;color:{INK};font-size:15px">{IC(i,18)}<div style="flex:1">{t}</div>{T(e[0],16,DIM) if e else ""}</div>' for k,(i,t,*e) in enumerate(items))
    mh=8+44*7+20+16
    menu=(ab(8,8,f'<div style="width:{mw-16}px;display:flex;flex-direction:column;gap:2px">{it}<div style="height:1px;background:rgba(255,255,255,0.08);margin:8px 6px"></div><div style="height:44px;border-radius:14px;display:flex;align-items:center;gap:12px;padding:0 12px;color:{INK};font-size:15px">{IC("trash",18)}<div style="flex:1">Remove from this playlist</div>{dot(6)}</div></div>'))
    o+=lab(mx,my-34,"Song menu · the ⋯ on any row")+P(mx,my,mw,mh,menu,22,"background:#1B1B1C;box-shadow:inset 0 1px 0 rgba(255,255,255,0.12),0 24px 60px rgba(0,0,0,0.8)")
    # wrong song
    ww,wh=520,560; wx=mx+mw+60; wy=150
    opts=[(0,"Sóng Đêm","Lam Phong · Official audio","3:41",True),(0,"Sóng Đêm (Lyric video)","Lam Phong","3:43",False),(3,"Sóng Đêm (Live)","Lam Phong · Live session","4:20",False),(5,"Sóng Đêm (Cover)","Bảo Lâm","3:35",False)]
    op="".join(f'<div style="height:62px;border-radius:16px;{UP2 if s else DOWN};display:flex;align-items:center;gap:12px;padding:0 14px 0 8px">{cover(c,46,46,10,False)}<div style="flex:1">{T(t,15)}{T(a,12,DIM,400)}</div>{T(d,12,DIM,400)}<div style="width:22px;height:22px;border-radius:11px;{DOWN};display:flex;align-items:center;justify-content:center">{"<div style=\"width:10px;height:10px;border-radius:5px;background:"+INK+"\"></div>" if s else ""}</div></div>' for c,t,a,d,s in opts)
    wr=(ab(28,24,T("Which one is right?",22))+ab(ww-64,20,rnd("x",36))
        +ab(28,62,T("Chart song: Sóng Đêm · Lam Phong. Pick the YouTube Music match to play from now on.",13,DIM,400,"white-space:normal;width:"+str(ww-56)+"px;line-height:1.45"))
        +ab(28,120,f'<div style="width:{ww-56}px;display:flex;flex-direction:column;gap:8px">{op}</div>')
        +ab(28,120+4*70+12,f'<div style="width:{ww-56}px;height:44px;border-radius:22px;{DOWN};display:flex;align-items:center;gap:10px;padding:0 16px;box-sizing:border-box;color:{DIM};font-size:14px">{IC("search",16)}Search YouTube Music yourself</div>')
        +f'<div style="position:absolute;right:28px;bottom:24px;display:flex;gap:10px">{btnU("Cancel",None,44)}{btnW("Use this one",None,44)}</div>')
    o+=lab(wx,wy-34,"Wrong song? · from New")+modal(wx,wy,ww,wh,wr)
    o+=ab(60,60,T("Popups",28)+T("Each opens over the page it comes from.",14,DIM,400,"margin-top:4px"))
    return o
# ---------- Settings ----------
def settings():
    o=railg(); nw=280
    NAV=[("user","Account"),("sliders","Appearance"),("vol","Playback"),("folder","Music folders"),("bell","Notifications"),("win","Windows"),("globe","Language"),("doc","Log"),("info","About")]
    nv="".join(f'<div style="height:46px;border-radius:15px;{DOWN+";color:"+INK if k==1 else "color:"+DIM};display:flex;align-items:center;gap:12px;padding:0 14px;font-size:15px;font-weight:700">{IC(i,18) if i in X else I(i,18,2)}{t}</div>' for k,(i,t) in enumerate(NAV))
    left=(ab(14,16,f'<div style="width:{nw-28}px;height:76px;border-radius:20px;{UP2};display:flex;align-items:center;gap:12px;padding:0 12px;box-sizing:border-box">{av("Tyson",48,1)}<div>{T("Tyson",17)}{T("tyson@zyx · signed in",12,DIM,400)}</div></div>')
          +ab(14,108,f'<div style="width:{nw-28}px;display:flex;flex-direction:column;gap:4px">{nv}</div>'))
    o+=P(X0,M,nw,CH,left)
    rx=X0+nw+G; rw=XR-rx
    def mini_theme(kind):
        w,h=200,120
        if kind=="Dot":
            body=f'<div style="width:{w}px;height:{h}px;border-radius:14px;background:#0B0B0B;position:relative;overflow:hidden;{DOTS}">{ab(12,12,f"<div style=\"width:40px;height:{h-24}px;border-radius:10px;background:#19191A\"></div>")}{ab(60,12,f"<div style=\"width:128px;height:56px;border-radius:10px;background:#19191A\"></div>")}{ab(60,76,f"<div style=\"width:128px;height:32px;border-radius:10px;background:#070707\"></div>")}{ab(70,26,dot(7))}</div>'
        elif kind=="Material":
            body=f'<div style="width:{w}px;height:{h}px;border-radius:14px;background:#1E1B24;position:relative;overflow:hidden">{ab(12,12,"<div style=\"width:40px;height:96px;border-radius:20px;background:#3A3150\"></div>")}{ab(60,12,"<div style=\"width:128px;height:56px;border-radius:24px;background:#4F3D7A\"></div>")}{ab(60,76,"<div style=\"width:60px;height:32px;border-radius:16px;background:#D0BCFF\"></div>")}</div>'
        elif kind=="Pop":
            body=f'<div style="width:{w}px;height:{h}px;border-radius:14px;background:#F4EFE6;position:relative;overflow:hidden">{ab(12,12,"<div style=\"width:40px;height:96px;border-radius:10px;background:#fff;border:2px solid #111;box-shadow:3px 3px 0 #111\"></div>")}{ab(62,12,"<div style=\"width:120px;height:52px;border-radius:10px;background:#FFD24A;border:2px solid #111;box-shadow:3px 3px 0 #111\"></div>")}{ab(62,76,"<div style=\"width:80px;height:28px;border-radius:10px;background:#7FD1FF;border:2px solid #111;box-shadow:3px 3px 0 #111\"></div>")}</div>'
        else:
            body=f'<div style="width:{w}px;height:{h}px;border-radius:14px;background:linear-gradient(135deg,#21474F,#0E1114 70%);position:relative;overflow:hidden">{ab(12,12,"<div style=\"width:40px;height:96px;border-radius:20px;background:rgba(255,255,255,0.14);box-shadow:inset 0 1px 0 rgba(255,255,255,0.3)\"></div>")}{ab(60,12,"<div style=\"width:128px;height:56px;border-radius:24px;background:rgba(255,255,255,0.14);box-shadow:inset 0 1px 0 rgba(255,255,255,0.3)\"></div>")}</div>'
        return body
    TH=[("Dot","Default",True),("Material","Your accent colour",False),("Pop","Raised, hard shadows",False),("Glass","Coming later",False)]
    tiles="".join(f'<div style="width:224px;border-radius:22px;{DOWN if on else UP2};padding:12px;box-sizing:border-box;position:relative">{mini_theme(n)}<div style="display:flex;align-items:center;gap:8px;margin-top:10px">{T(n,15,INK if n!="Glass" else DIM)}{dot(6) if on else ""}</div>{T(s,12,DIM,400)}</div>' for n,s,on in TH)
    def rowset(t,sub,ctrl): return f'<div style="height:66px;border-radius:18px;{DOWN};display:flex;align-items:center;gap:14px;padding:0 18px"><div style="flex:1">{T(t,15)}{T(sub,12,DIM,400)}</div>{ctrl}</div>'
    content=(ab(28,24,T("Appearance",26))+ab(28,62,T("Dot is the default look. Your choice is kept on this computer.",13,DIM,400))
             +ab(28,100,f'<div style="display:flex;gap:14px">{tiles}</div>')
             +ab(28,290,f'<div style="width:{rw-56}px;display:flex;flex-direction:column;gap:8px">'
                 +rowset("Dot mode","Light or dark",switch(["Light","Dark"],1,40))
                 +rowset("Text size","Pixel font, all text",f'<div style="display:flex;align-items:center;gap:12px">{T("A",12,DIM)}{track(0.5,180)}{T("A",18,INK)}</div>')
                 +'</div>')
             +ab(28,460,T("Playback",22))
             +ab(28,500,f'<div style="width:{rw-56}px;display:flex;flex-direction:column;gap:8px">'
                 +rowset("Output device","Where the sound plays",chip(f"Speakers (Realtek){IC('down',14)}",36))
                 +rowset("Crossfade","Blend the end of a song into the next",f'<div style="display:flex;align-items:center;gap:12px">{track(0.3,160)}{T("3 s",13,INK)}</div>')
                 +rowset("Same loudness for every song","Evens out quiet and loud songs",tog(True))
                 +'</div>'))
    o+=P(rx,M,rw,CH,content)
    return o+dock()
BG="background:#0B0B0B"
B=[("PcDotPlaylist","E1 · Dot: Playlist page (from Home, Library, Search). Albums use the same layout",playlist_page()),
   ("PcDotArtist","E2 · Dot: Artist page, content sheet over the photo",artist_page()),
   ("PcDotUser","E3 · Dot: Another user's profile (from Feed)",user_page()),
   ("PcDotShare","E4 · Dot: Share to Feed (Share button)",share_popup()),
   ("PcDotPopups","E5 · Dot: Popups (Listening now, song menu, wrong song)",popups()),
   ("PcDotSettings","E6 · Dot: Settings (gear on the rail)",settings())]
for n,t,body in B: board(n+".dc.html",n,body)
print("ok")
