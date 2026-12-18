import json, math
src=open('gen43.py').read()
exec(src[:src.rfind('BG="background:#0B0B0B"')])
def wave(w,h,played,seed=1,dot=6,gap=3):
    step=dot+gap; n=w//step; out=""
    for k in range(n):
        v=0.25+0.75*abs(math.sin(k*0.37*seed+1.3)*math.cos(k*0.11+seed))
        rows=max(1,int((h//step)*v)); hh=rows*step
        col="#fff" if k/n<played else "rgba(255,255,255,0.32)"
        out+=f'<div style="width:{dot}px;height:{hh}px;background:radial-gradient(circle,{col} {dot/2-0.6}px,transparent {dot/2}px) 0 0/{dot}px {step}px repeat-y"></div>'
    return f'<div style="height:{h}px;display:flex;align-items:center;gap:{gap}px">{out}</div>'
DOTOV="background-image:radial-gradient(rgba(255,255,255,0.16) 1.3px,transparent 1.7px);background-size:12px 12px"
MARK=lambda c="rgba(255,255,255,0.85)":f'<div style="font-size:16px;font-weight:700;color:{c}">ZYX<span style="display:inline-block;width:5px;height:5px;border-radius:3px;background:{RED};vertical-align:top;margin-left:2px"></span></div>'
def post(who,i,when,cap,kind,w,sel=False,counts=("128","14","6")):
    head=f'<div style="display:flex;align-items:center;gap:12px">{av(who,42,i)}<div style="flex:1">{T(who,16)}{T(when,12,DIM,400)}</div><div style="color:{DIM}">{I("more",18,2)}</div></div>'
    capt=T(cap,15,INK,400,"margin:12px 2px 14px;white-space:normal;line-height:1.45")
    cw=w; ch=300; nw=290; nh=56
    ov=f'<div style="position:absolute;inset:0;{DOTOV};-webkit-mask-image:linear-gradient(110deg,transparent 35%,#000 100%);mask-image:linear-gradient(110deg,transparent 35%,#000 100%)"></div>'
    if kind=="song":
        a,b=TINT[0]; tx=248; tw=cw-tx-26
        inner=(ov+ab(24,24,f'<div style="border-radius:18px;box-shadow:0 14px 30px rgba(0,0,0,0.35)">{cover(0,196,196,18)}</div>')
               +ab(tx,26,f'<div style="display:flex;align-items:center;gap:8px">{dot(7)}{T("Played 14 times this week",12,"rgba(255,255,255,0.75)",400)}</div>'+T("Sóng Đêm",40,"#fff",700,"letter-spacing:-1px;margin-top:6px")+T("Lam Phong · Chill tối",16,"rgba(255,255,255,0.78)",400,"margin-top:2px"))
               +ab(tx,122,wave(tw,40,0.38,1.0))
               +ab(tx,166,f'<div style="width:{tw}px;display:flex;justify-content:space-between">{T("1:24",12,"rgba(255,255,255,0.7)",400)}{T("3:41",12,"rgba(255,255,255,0.7)",400)}</div>')
               +ab(tx,190,f'<div style="display:flex;gap:10px"><div style="height:40px;padding:0 18px;border-radius:20px;background:#fff;color:#0B0B0B;display:flex;align-items:center;gap:8px;font-size:14px;font-weight:700">{I("play",15,2)}Play</div><div style="height:40px;padding:0 16px;border-radius:20px;background:rgba(0,0,0,0.28);color:#fff;display:flex;align-items:center;gap:8px;font-size:14px;font-weight:700">{I("plus",16,2)}Queue</div></div>')
               +ab(cw-86,ch-40,MARK()))
        card=notched(cw,ch,nw,nh,22,f"background:linear-gradient(135deg,{a} -40%,{b} 75%)",inner)
    else:
        a,b=TINT[2]
        L=[("Mưa rơi trên mái hiên chiều",0.45),("Mình gọi tên nhau rất khẽ",1),("Như sợ cơn mưa nghe thấy",0.45)]
        inner=(ov+ab(cw-250,-30,f'<div style="opacity:0.9;border-radius:30px;transform:rotate(8deg);box-shadow:0 20px 40px rgba(0,0,0,0.35)">{cover(1,280,280,30,False)}</div>')
               +f'<div style="position:absolute;inset:0;background:linear-gradient(90deg,{b} 45%,transparent 85%)"></div>'
               +ab(26,24,f'<div style="display:flex;align-items:center;gap:12px">{cover(1,44,44,10,False)}<div>{T("Mưa Tháng Sáu",16,"#fff")}{T("Hạ Vy · 1:02",13,"rgba(255,255,255,0.75)",400)}</div></div>')
               +ab(26,92,"".join(T(l,28 if o==1 else 22,f"rgba(255,255,255,{o})",700,"line-height:1.45") for l,o in L))
               +ab(cw-86,ch-40,MARK()))
        card=notched(cw,ch,nw,nh,22,f"background:linear-gradient(135deg,{a} -30%,{b} 70%)",inner)
    acts=f'<div style="position:absolute;left:0;bottom:0;height:{nh-8}px;display:flex;align-items:center;gap:8px">{pill("heart_on",counts[0])}{pill("comment",counts[1])}{pill("repost",counts[2])}</div>'
    body=head+capt+f'<div style="position:relative">{card}{acts}</div>'
    ring="box-shadow:inset 0 0 0 2px rgba(242,242,239,0.55)," if sel else "box-shadow:"
    return f'<div style="width:{w+40}px;border-radius:26px;background:#141415;{ring}inset 0 1px 0 rgba(255,255,255,0.06);padding:20px;box-sizing:border-box">{body}</div>'
# ---------- New ----------
SONGS=[("Sóng Đêm","Lam Phong","Chill tối","3:41","up",2),("Mưa Tháng Sáu","Hạ Vy","Mùa Mưa","4:02","same",0),("Đường Về","Minh Khang","Đường Về","3:12","new",0),("Phố Không Đèn","Lam Phong","Chill tối","4:05","down",1),("Gió Mùa Cũ","An Nhiên","Gió","2:58","up",5),("Tàu Đêm","Bảo Lâm","Ga Cuối","3:30","up",1),("Nắng Hai Giờ","Hạ Vy","Mùa Mưa","3:48","down",3),("Biển Xa","Minh Khang","Đường Về","3:20","new",0),("Đèn Vàng","Quốc Thiên","Đèn Vàng","3:55","same",0),("Ngõ Nhỏ","An Nhiên","Gió","3:07","up",4),("Mùa Đông Này","Bảo Lâm","Ga Cuối","4:11","down",2)]
def change(k,n):
    if k=="new": return f'<div style="display:flex;align-items:center;gap:5px">{dot(6)}{T("NEW",11,INK)}</div>'
    if k=="same": return T("–",13,FAINT,400)
    arrow="▲" if k=="up" else "▼"
    return T(f"{arrow} {n}",12,INK if k=="up" else DIM,700 if k=="up" else 400)
def new_page():
    o=rail("new"); th=64
    bar=(ab(20,12,f'<div style="display:flex;align-items:center;gap:12px">{T("Top in",20)}<div style="height:40px;padding:0 14px 0 16px;border-radius:20px;{UP2};display:flex;align-items:center;gap:8px;color:{INK};font-size:15px;font-weight:700">Vietnam{IC("down",16)}</div>{switch(["Songs","Albums"],0,40)}</div>')
         +f'<div style="position:absolute;right:20px;top:12px;display:flex;align-items:center;gap:14px">{T("Apple Music chart · updated 2 h ago",13,DIM,400)}<div style="height:40px;padding:0 16px;border-radius:20px;background:#F2F2EF;color:#0B0B0B;display:flex;align-items:center;gap:10px;font-size:14px;font-weight:700"><span style="font-size:15px">✳</span>Christmas songs · 7 days</div></div>')
    o+=P(X0,M,CW,th,bar,32)
    y=M+th+G; h=YB-y; rw=440; lw=CW-rw-G
    rh=52
    hdr=f'<div style="height:30px;display:flex;align-items:center;gap:14px;padding:0 14px;color:{FAINT};font-size:12px"><div style="width:26px">#</div><div style="width:54px"></div><div style="width:44px"></div><div style="flex:1">Title</div><div style="width:190px">Album</div><div style="width:44px;text-align:right">Time</div><div style="width:24px"></div></div>'
    def row(j,s):
        t,a,al,d,k,n=s; on=j==0
        return (f'<div style="height:{rh}px;border-radius:16px;{UP2 if on else ""};display:flex;align-items:center;gap:14px;padding:0 14px">'
                f'{T(str(j+1),15,INK if j<3 else DIM,700,"width:26px")}<div style="width:54px">{change(k,n)}</div>{cover(j,44,44,10,False)}'
                f'<div style="flex:1;min-width:0"><div style="display:flex;align-items:center;gap:8px">{T(t,15)}{dot(6) if on else ""}</div>{T(a,12,DIM,400)}</div>'
                f'{T(al,13,DIM,400,"width:190px;overflow:hidden;text-overflow:ellipsis")}{T(d,13,DIM,400,"width:44px;text-align:right")}<div style="width:24px;color:{DIM}">{I("more",16,2)}</div></div>')
    rows="".join(row(j,s) for j,s in enumerate(SONGS[:12]))
    tbl=(ab(24,20,f'<div style="display:flex;align-items:baseline;gap:10px">{T("Top 50 songs",22)}{T("Vietnam · this week",13,DIM,400)}</div>')
         +f'<div style="position:absolute;right:20px;top:14px;display:flex;gap:10px"><div style="height:40px;padding:0 18px;border-radius:20px;{WHITE};display:flex;align-items:center;gap:8px;font-size:14px;font-weight:700">{I("play",15,2)}Play all</div>{rnd("shuf",40)}</div>'
         +ab(14,66,f'<div style="width:{lw-28}px;height:{h-80}px;border-radius:22px;{DOWN};padding:6px 8px;box-sizing:border-box;overflow:hidden">{hdr}<div style="display:flex;flex-direction:column;gap:4px">{rows}</div></div>'))
    o+=P(X0,y,lw,h,tbl)
    rx=X0+lw+G; ph=300
    one=(ab(20,20,tray(ab(8,8,cover(0,184,184,18)),200,200,24,"position:relative"))
         +ab(240,24,f'<div style="display:flex;align-items:center;gap:8px">{dot(7)}{T("#1 for 3 weeks",13,INK,400)}</div>'+T("Sóng Đêm",34,INK,700,"letter-spacing:-1px;margin-top:10px")+T("Lam Phong",16,DIM,400,"margin-top:2px")+T("Up 2 since yesterday",13,DIM,400,"margin-top:18px"))
         +ab(240,164,f'<div style="display:flex;gap:10px"><div style="height:44px;padding:0 20px;border-radius:22px;{WHITE};display:flex;align-items:center;gap:8px;font-size:15px;font-weight:700">{I("play",16,2)}Play</div>{rnd("plus",44)}</div>')
         +ab(20,240,f'<div style="width:{rw-40}px;height:40px;border-radius:14px;{DOWN};display:flex;align-items:center;justify-content:space-between;padding:0 14px;box-sizing:border-box">{T("Plays from YouTube Music",12,DIM,400)}{T("Wrong song?",12,INK,700)}</div>'))
    o+=P(rx,y,rw,ph,one); y2=y+ph+G; sh=(h-ph-2*G)//2
    def mini(title,items,yy):
        r="".join(f'<div style="height:52px;border-radius:14px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 12px 0 6px">{cover(c,40,40,10,False)}<div style="flex:1;min-width:0">{T(t,14)}{T(a,12,DIM,400)}</div>{T(x,13,INK,700)}</div>' for c,t,a,x in items)
        return P(rx,yy,rw,sh,ab(22,18,T(title,18))+f'<div style="position:absolute;right:16px;top:14px">{chip("See all",30)}</div>'+ab(14,56,f'<div style="width:{rw-28}px;display:flex;flex-direction:column;gap:6px">{r}</div>'))
    o+=mini("Rising fast",[(4,"Gió Mùa Cũ","An Nhiên","▲ 18"),(9,"Ngõ Nhỏ","An Nhiên","▲ 12")],y2)
    o+=mini("New today",[(2,"Đường Về","Minh Khang","#3"),(7,"Biển Xa","Minh Khang","#8")],y2+sh+G)
    return o+dock()
# ---------- Search ----------
def field(text,typed=False):
    c=INK if typed else DIM
    end=(rnd("x",30,UP2,INK,14) if typed else f'<div style="height:28px;padding:0 10px;border-radius:8px;{UP2};display:flex;align-items:center;font-size:12px;color:{DIM}">Ctrl K</div>')
    return f'<div style="height:56px;border-radius:28px;{DOWN};display:flex;align-items:center;gap:14px;padding:0 14px 0 20px;box-sizing:border-box;color:{c}">{IC("search",22)}<div style="flex:1;font-size:20px;color:{c}">{text}{"<span style=\"display:inline-block;width:2px;height:22px;background:"+INK+";vertical-align:middle;margin-left:2px\"></span>" if typed else ""}</div>{end}</div>'
def topbar(text,typed):
    sw=240
    return P(X0,M,CW,84,ab(14,14,f'<div style="width:{CW-28-sw-14}px">{field(text,typed)}</div>')+f'<div style="position:absolute;right:14px;top:20px">{switch(["YouTube Music","YouTube"],0,44)}</div>',42)
def search_empty():
    o=rail("search")+topbar("Search YouTube Music",False); y=M+84+G; h=YB-y; lw=520; rw=CW-lw-G
    REC=["sóng đêm lam phong","lofi học bài","hạ vy","nhạc giáng sinh","đường về acoustic","minh khang live","bảo lâm ga cuối","indie việt 2026","mưa tháng sáu lyrics","nhạc đêm khuya"]
    rr="".join(f'<div style="height:52px;border-radius:14px;display:flex;align-items:center;gap:14px;padding:0 10px 0 14px;color:{DIM}">{IC("rep",17)}<div style="flex:1;font-size:15px;color:{INK}">{t}</div>{IC("x",16)}</div>' for t in REC)
    left=(ab(22,20,T("Recent searches",20))+f'<div style="position:absolute;right:16px;top:16px">{chip("Delete all",32)}</div>'
          +ab(14,66,f'<div style="width:{lw-28}px;height:{h-80}px;border-radius:22px;{DOWN};padding:8px;box-sizing:border-box;display:flex;flex-direction:column;gap:2px">{rr}</div>'))
    o+=P(X0,y,lw,h,left)
    TR=["sóng đêm","mưa tháng sáu","nhạc noel 2026","lofi chill","bảo lâm","đường về","nhạc phim","acoustic","indie việt","top hits"]
    cw2=(rw-44-12)//2
    tr="".join(f'<div style="width:{cw2}px;height:50px;border-radius:16px;{UP2};display:flex;align-items:center;gap:14px;padding:0 16px;box-sizing:border-box">{T(str(k+1),15,INK if k<3 else FAINT,700,"width:18px")}{T(t,15)}{ab(0,0,"") if k else ""}</div>' for k,t in enumerate(TR))
    th=50*5+4*10+70
    right=(ab(24,20,f'<div style="display:flex;align-items:center;gap:10px">{dot(7)}{T("Trending in Vietnam",20)}</div>')+ab(22,66,f'<div style="width:{rw-44}px;display:flex;flex-wrap:wrap;gap:10px 12px">{tr}</div>'))
    AR=[("Lam Phong",0),("Hạ Vy",1),("Minh Khang",2),("An Nhiên",3),("Bảo Lâm",4),("Quốc Thiên",5),("Mai Anh",6)]
    arts="".join(f'<div style="display:flex;flex-direction:column;align-items:center;gap:8px;width:96px"><div style="width:84px;height:84px;border-radius:42px;{DOWN};display:flex;align-items:center;justify-content:center">{av(n,72,i)}</div>{T(n,13)}</div>' for n,i in AR)
    right+=ab(24,th+14,T("Your artists",20))+ab(22,th+50,f'<div style="display:flex;gap:12px">{arts}</div>')
    MO=[("Chill",0),("Lofi",2),("Christmas",4),("Acoustic",3),("Sleep",6)]
    mw=(rw-44-4*12)//5
    moods="".join(f'<div style="position:relative;width:{mw}px;height:76px;border-radius:18px;overflow:hidden">{cover(i,mw,76,18,False)}<div style="position:absolute;left:14px;bottom:12px">{T(n,16,"#fff")}</div></div>' for n,i in MO)
    right+=ab(24,th+184,T("Moods and genres",20))+ab(22,th+220,f'<div style="display:flex;gap:12px">{moods}</div>')
    o+=P(X0+lw+G,y,rw,h,right)
    return o+dock()
def search_results():
    o=rail("search")+topbar("sóng đêm",True); y=M+84+G; h=YB-y; r1=404; lw=600; rw=CW-lw-G
    top=(ab(22,20,T("Top result",18))
         +ab(20,60,tray(ab(8,8,cover(0,264,264,22)),280,280,28,"position:relative"))
         +ab(326,80,T("Song",12,DIM,400)+T("Sóng Đêm",34,INK,700,"letter-spacing:-1px;margin-top:4px")+T("Lam Phong · Chill tối · 3:41",14,DIM,400,"margin-top:2px"))
         +ab(326,276,f'<div style="display:flex;gap:10px"><div style="height:44px;padding:0 20px;border-radius:22px;{WHITE};display:flex;align-items:center;gap:8px;font-size:15px;font-weight:700">{I("play",16,2)}Play</div>{rnd("plus",44)}{rnd(IC("heart",18),44)}</div>'))
    o+=P(X0,y,lw,r1,top)
    SR=[(0,"Sóng Đêm","Lam Phong","3:41"),(2,"Sóng Ngầm","Minh Khang","3:33"),(6,"Đêm Không Sóng","Hạ Vy","3:16"),(0,"Sóng Đêm (Acoustic)","Lam Phong","3:58"),(3,"Sóng Đêm (Live)","Lam Phong · Live session","4:20"),(5,"Đêm Sóng Vỗ","Bảo Lâm","3:05")]
    sr="".join(f'<div style="height:54px;border-radius:14px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 14px 0 6px">{cover(c,42,42,10,False)}<div style="flex:1;min-width:0">{T(t,15)}{T(a,12,DIM,400)}</div>{T(d,13,DIM,400)}<div style="color:{DIM}">{I("more",16,2)}</div></div>' for c,t,a,d in SR)
    o+=P(X0+lw+G,y,rw,r1,ab(22,20,T("Songs",18))+f'<div style="position:absolute;right:16px;top:14px">{chip("See all",30)}</div>'+ab(14,56,f'<div style="width:{rw-28}px;display:flex;flex-direction:column;gap:6px">{sr}</div>'))
    y2=y+r1+G; h2=YB-y2; aw=470; bw=CW-aw-G
    AR=[("Lam Phong",0,"Artist"),("Sóng Đêm Band",3,"Artist"),("Đêm Trắng",5,"Artist")]
    arts="".join(f'<div style="display:flex;flex-direction:column;align-items:center;gap:8px;width:130px"><div style="width:104px;height:104px;border-radius:52px;{DOWN};display:flex;align-items:center;justify-content:center">{av(n,92,i)}</div>{T(n,14)}{T(k,12,DIM,400)}</div>' for n,i,k in AR)
    o+=P(X0,y2,aw,h2,ab(22,20,T("Artists",18))+ab(22,66,f'<div style="width:{aw-44}px;display:flex;justify-content:space-between">{arts}</div>'))
    cs=(bw-44-3*14)//4
    AL=[(0,"Chill tối","Lam Phong · Album"),(3,"Sóng Đêm","Lam Phong · Single"),(5,"Đêm Nay","Bảo Lâm · Album"),(2,"Nhạc đêm khuya","Playlist · 40 songs")]
    al="".join(f'<div style="width:{cs}px;border-radius:18px;{DOWN};padding:6px;box-sizing:border-box">{cover(c,cs-12,cs-60,13)}<div style="padding:8px 4px 2px">{T(t,14)}{T(s,12,DIM,400)}</div></div>' for c,t,s in AL)
    o+=P(X0+aw+G,y2,bw,h2,ab(22,20,T("Albums and playlists",18))+ab(22,62,f'<div style="display:flex;gap:14px">{al}</div>'))
    return o+dock()
BG="background:#0B0B0B"
B=[("PcDotFeed","D5 · Dot: Feed, Everyone (Following left, posts centre, Listening now right)",rail("feed")+following()+center()+listening()+dock()),
   ("PcDotFeedComments","D6 · Dot: Feed, comments open on the right",rail("feed")+following()+center(True)+comments()+dock()),
   ("PcDotNew","D7 · Dot: New, Apple Music chart (top 50 table, #1, rising, new today)",new_page()),
   ("PcDotSearch","D8 · Dot: Search before typing (recent, trending, your artists)",search_empty()),
   ("PcDotSearchResults","D9 · Dot: Search results (YouTube Music)",search_results())]
for n,t,body in B: board(n+".dc.html",n,body)
print("ok")
