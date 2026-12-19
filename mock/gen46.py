import json, math
src=open('gen45.py').read()
exec(src[:src.rfind('BG="background:#0B0B0B"')])
X["eye"]='<path d="M3 12s3.5-6 9-6 9 6 9 6-3.5 6-9 6-9-6-9-6z"/><circle cx="12" cy="12" r="2.5"/>'; X["link"]='<path d="M10 14a4 4 0 0 0 5.7 0l3-3a4 4 0 0 0-5.7-5.7l-1 1"/><path d="M14 10a4 4 0 0 0-5.7 0l-3 3a4 4 0 0 0 5.7 5.7l1-1"/>'
X["refresh"]='<path d="M19 8a7 7 0 1 0 1 6"/><path d="M19 3v5h-5"/>'; X["cam"]='<path d="M4 8h4l2-2h4l2 2h4v11H4z"/><circle cx="12" cy="13" r="3.5"/>'; X["lock"]='<rect x="5" y="11" width="14" height="9" rx="2"/><path d="M8 11V8a4 4 0 0 1 8 0v3"/>'
X["mail"]='<rect x="4" y="6" width="16" height="12" rx="2"/><path d="M4 8l8 6 8-6"/>'; X["out"]='<path d="M10 5H5v14h5M14 8l4 4-4 4M18 12H9"/>'; X["pc"]='<rect x="3" y="5" width="18" height="12" rx="2"/><path d="M8 20h8"/>'
def fld(label,val,ph=False,icon=None,w=420,end=""):
    return f'<div style="width:{w}px">{T(label,13,DIM,400,"margin:0 0 6px 4px")}<div style="height:52px;border-radius:26px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 18px;box-sizing:border-box;font-size:16px;color:{DIM if ph else INK}">{IC(icon,18) if icon else ""}<div style="flex:1">{val}</div>{end}</div></div>'
def sticker(): return f'<div style="display:inline-block;transform:rotate(-4deg);background:#F2F2EF;color:#0B0B0B;border-radius:18px;padding:10px 26px 12px;box-shadow:0 10px 30px rgba(0,0,0,0.6),inset 0 -3px 0 rgba(0,0,0,0.2);font-size:72px;font-weight:700;letter-spacing:-2px">ZYX<span style="display:inline-block;width:14px;height:14px;border-radius:7px;background:{RED};vertical-align:top;margin:14px 0 0 4px"></span></div>'
def brand(w,h):
    return P(16,16,w,h,f'<div style="position:absolute;inset:0;{DOTS}"></div><div style="position:absolute;inset:0;background:radial-gradient(70% 60% at 50% 45%,transparent 0%,#19191A 85%)"></div>'+ab(0,h//2-150,f'<div style="width:{w}px;display:flex;flex-direction:column;align-items:center;gap:26px">{sticker()}{T("YOUR MUSIC",34,INK,700,"letter-spacing:2px")}{T("YOUR WAY",34,INK,700,"letter-spacing:2px;margin-top:-18px")}</div>')+ab(32,h-56,T("Windows · v0.1",13,FAINT,400)),30)
def signin():
    bw=700; o=brand(bw,H-32); fx=16+bw+(W-16-bw-420)//2; fy=200
    form=(ab(fx,fy,T("Sign in",40)+T("Use your ZYX account, the same one as on your phone.",15,DIM,400,"margin-top:6px"))
          +ab(fx,fy+110,fld("Email","name@example.com",True,"mail"))
          +ab(fx,fy+200,fld("Password","••••••••••",False,"lock",420,f'<span style="color:{DIM}">{IC("eye",18)}</span>'))
          +ab(fx,fy+290,f'<div style="width:420px;display:flex;justify-content:flex-end">{T("Forgot password?",14,INK,700)}</div>')
          +ab(fx,fy+330,f'<div style="width:420px;height:54px;border-radius:27px;{WHITE};display:flex;align-items:center;justify-content:center;font-size:17px;font-weight:700">Sign in</div>')
          +ab(fx,fy+410,f'<div style="width:420px;display:flex;justify-content:center;gap:6px">{T("New to ZYX?",14,DIM,400)}{T("Create an account",14,INK,700)}</div>')
          +ab(fx,fy+470,f'<div style="width:420px;height:46px;border-radius:16px;{DOWN};display:flex;align-items:center;gap:10px;padding:0 16px;box-sizing:border-box">{IC("lock",16)}{T("Your password stays on the server. ZYX keeps only a sign-in token on this PC.",12,DIM,400,"white-space:normal")}</div>'))
    return o+form
def questions():
    bw=700; o=brand(bw,H-32); fx=16+bw+60; fw=W-fx-60; fy=70
    steps="".join(f'<div style="flex:1;height:6px;border-radius:3px;background:{INK if k<2 else "rgba(255,255,255,0.15)"}"></div>' for k in range(4))
    C=[("Vietnam","Detected from your time zone",True),("United States","",False),("Japan","",False),("South Korea","",False),("Thailand","",False),("Philippines","",False)]
    rows="".join(f'<div style="height:60px;border-radius:20px;{DOWN};padding:5px;box-sizing:border-box">'+(f'<div style="height:50px;border-radius:16px;{UP2};display:flex;align-items:center;gap:12px;padding:0 16px">{T(n,16)}{T(s,12,DIM,400)}<div style="flex:1"></div>{dot(7)}{IC("check",18)}</div>' if on else f'<div style="height:50px;display:flex;align-items:center;padding:0 16px">{T(n,16,DIM,400)}</div>')+'</div>' for n,s,on in C)
    o+=(ab(fx,fy,f'<div style="width:{fw}px;display:flex;gap:8px">{steps}</div>')+ab(fx,fy+22,T("Step 2 of 4 · required",13,DIM,400))
        +ab(fx,fy+64,T("Where are you listening from?",32)+T("Used for charts and suggestions. You can change it in Settings.",14,DIM,400,"margin-top:6px"))
        +ab(fx,fy+164,f'<div style="width:{fw}px;height:50px;border-radius:25px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 18px;box-sizing:border-box;color:{DIM};font-size:15px">{IC("search",18)}Search 195 countries</div>')
        +ab(fx,fy+230,f'<div style="width:{fw}px;display:flex;flex-direction:column;gap:8px">{rows}</div>')
        +ab(fx,H-110,f'<div style="width:{fw}px;display:flex;justify-content:space-between">{btnU("Back",None,50)}{btnW("Continue",None,50)}</div>'))
    return o
def empty_dock():
    d=dock(); d=d.replace(S[0][0],"Nothing playing",1).replace(S[0][1],"Pick a song to start",1).replace("1:24","0:00").replace("3:41","0:00")
    return d
def first_run():
    o=rail("home"); lw=CW-420-G
    folder="".join(f'<div style="width:12px;height:12px;border-radius:6px;background:{INK if (r in (0,1) and c<5) or r>=1 else "transparent"};opacity:{0.9 if r in (1,7) or c in (0,11) else 0.25}"></div>' for r in range(8) for c in range(12))
    main=(f'<div style="position:absolute;inset:0;{DOTS};opacity:0.6"></div>'
          +ab((lw-216)//2,150,f'<div style="width:216px;display:grid;grid-template-columns:repeat(12,12px);gap:6px">{folder}</div>')
          +ab(0,330,f'<div style="width:{lw}px;display:flex;flex-direction:column;align-items:center;gap:8px">{T("Add your music",36)}{T("Pick a folder with your songs. ZYX reads them on this PC; nothing is uploaded.",15,DIM,400)}</div>')
          +ab(0,440,f'<div style="width:{lw}px;display:flex;justify-content:center;gap:12px">{btnW("Choose music folder",None,52)}{btnU("Search YouTube Music","search",52)}</div>')
          +ab(0,520,f'<div style="width:{lw}px;display:flex;justify-content:center">{T("MP3, M4A, FLAC, WAV, OGG, AIFF, ALAC · up to 6 folders deep",12,FAINT,400)}</div>'))
    o+=P(X0,M,lw,CH,main)
    rows="".join(f'<div style="height:58px;border-radius:16px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 12px 0 8px">{T(str(j+1),14,DIM,700,"width:16px")}{cover(j,42,42,10,False)}<div style="flex:1">{T(S[j][0],14)}{T(S[j][1],12,DIM,400)}</div>{rnd("play",34,UP2,INK,14)}</div>' for j in range(6))
    o+=P(X0+lw+G,M,420,CH,ab(22,22,f'<div style="display:flex;align-items:center;gap:8px">{dot(7)}{T("Trending in Vietnam",18)}</div>')+ab(22,50,T("Listen while you set up",13,DIM,400))+ab(14,86,f'<div style="width:392px;display:flex;flex-direction:column;gap:8px">{rows}</div>'))
    return o+empty_dock()
SRC=open('gen41.py').read()
lib_body=None
exec(SRC[SRC.find('def library():'):SRC.find('def player():')])
def import_popup():
    w,h=760,640; x=(W-w)//2; y=(H-h)//2-20; pw=w-56
    st=[(0,"Sóng Đêm","Lam Phong","ok"),(1,"Mưa Tháng Sáu","Hạ Vy","ok"),(2,"Đường Về (H2K cover)","Minh Khang","check"),(3,"Phố Không Đèn","Lam Phong","ok"),(4,"Gió Mùa Cũ (Remix)","An Nhiên","none")]
    def badge(s): return {"ok":f'<div style="display:flex;align-items:center;gap:6px;color:{INK};font-size:12px">{IC("check",15)}Matched</div>',"check":f'<div style="height:30px;padding:0 12px;border-radius:15px;{UP2};display:flex;align-items:center;gap:6px;color:{INK};font-size:12px;font-weight:700">{dot(6)}Pick version</div>',"none":T("Not found",12,DIM,400)}[s]
    rows="".join(f'<div style="height:52px;border-radius:14px;display:flex;align-items:center;gap:12px;padding:0 10px">{cover(c,38,38,9,False)}<div style="flex:1">{T(t,14)}{T(a,12,DIM,400)}</div>{badge(s)}</div>' for c,t,a,s in st)
    inner=(ab(28,24,T("Import",22))+ab(w-64,20,rnd("x",36))
           +ab(28,74,switch(["From this PC","Playlist link"],1,44))
           +ab(28,136,fld("Paste a Spotify, YouTube Music or SoundCloud playlist link","open.spotify.com/playlist/…",False,"link",pw))
           +ab(28,232,f'<div style="width:{pw}px;height:64px;border-radius:18px;{UP2};display:flex;align-items:center;gap:14px;padding:0 12px;box-sizing:border-box">{cover(2,44,44,10,False)}<div style="flex:1">{T("Đêm muộn",16)}{T("Spotify · 32 songs · 29 matched on YouTube Music",12,DIM,400)}</div>{chip("Rename",32)}</div>')
           +ab(28,308,f'<div style="width:{pw}px;height:230px;border-radius:20px;{DOWN};padding:6px;box-sizing:border-box;display:flex;flex-direction:column;gap:2px;overflow:hidden">{rows}</div>')
           +ab(28,h-60,T("Only the exact version counts as a match. Covers and remixes need your pick.",12,DIM,400))
           +f'<div style="position:absolute;right:28px;bottom:20px;display:flex;gap:10px">{btnU("Cancel",None,44)}{btnW("Import 29 songs",None,44)}</div>')
    return dimmed(library(),modal(x,y,w,h,inner))
def edit_profile():
    w,h=620,660; x=(W-w)//2; y=(H-h)//2-20; pw=w-56
    rings="background:#151515;background-image:repeating-radial-gradient(circle at 68% 46%,rgba(255,255,255,0.06) 0 1px,transparent 1px 9px)"
    inner=(ab(28,24,T("Edit profile",22))+ab(w-64,20,rnd("x",36))
           +ab(28,72,f'<div style="position:relative;width:{pw}px;height:150px;border-radius:20px;{rings}">{ab(pw-130,14,btnU("Cover","cam",34))}</div>')
           +ab(52,160,f'<div style="position:relative">{av("Tyson",104,1)}<div style="position:absolute;right:-4px;bottom:-4px">{rnd(IC("cam",16),36,WHITE,"#0B0B0B")}</div></div>')
           +ab(28,290,f'<div style="display:flex;gap:14px">{fld("Name","Tyson",False,None,(pw-14)*2//3)}{fld("Tag","#xxxx",True,None,(pw-14)//3)}</div>')
           +ab(28,380,f'<div style="width:{pw}px">{T("Bio",13,DIM,400,"margin:0 0 6px 4px")}<div style="height:76px;border-radius:22px;{DOWN};padding:14px 18px;box-sizing:border-box;font-size:15px;color:{INK}">Nghe nhạc đêm, code ban ngày.</div></div>')
           +ab(28,496,f'<div style="width:{pw}px;height:62px;border-radius:18px;{DOWN};display:flex;align-items:center;gap:14px;padding:0 18px;box-sizing:border-box"><div style="flex:1">{T("Show what I am listening to",15)}{T("Others see it in Listening now",12,DIM,400)}</div>{tog(True)}</div>')
           +f'<div style="position:absolute;right:28px;bottom:24px;display:flex;gap:10px">{btnU("Cancel",None,44)}{btnW("Save",None,44)}</div>')
    return dimmed(library(),modal(x,y,w,h,inner))
def follows():
    w,h=520,620; x=(W-w)//2; y=(H-h)//2-20; pw=w-56
    P_=[("Hạ Vy",1,"Following",True),("Minh Khang",2,"Follow back",False),("An Nhiên",3,"Following",True)]
    rows="".join(f'<div style="height:62px;border-radius:16px;display:flex;align-items:center;gap:12px;padding:0 10px">{av(n,42,i,i<3,"#070707")}<div style="flex:1">{T(n,15)}{T("Follows you",12,DIM,400)}</div>{btnU(b,"check",36) if on else btnW(b,None,36)}</div>' for n,i,b,on in P_)
    inner=(ab(28,24,T("Tyson",22))+ab(w-64,20,rnd("x",36))
           +ab(28,72,f'<div style="width:{pw}px;display:flex;padding:4px;border-radius:24px;{DOWN};box-sizing:border-box"><div style="flex:1;height:40px;border-radius:20px;{UP2};display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:700;color:{INK}">3 followers</div><div style="flex:1;height:40px;border-radius:20px;display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:700;color:{DIM}">2 following</div></div>')
           +ab(28,136,f'<div style="width:{pw}px;height:46px;border-radius:23px;{DOWN};display:flex;align-items:center;gap:10px;padding:0 16px;box-sizing:border-box;color:{DIM};font-size:15px">{IC("search",17)}Search people</div>')
           +ab(28,196,f'<div style="width:{pw}px;display:flex;flex-direction:column;gap:6px">{rows}</div>'))
    return dimmed(library(),modal(x,y,w,h,inner))
NAV=[("user","Account"),("sliders","Appearance"),("vol","Playback"),("folder","Music folders"),("bell","Notifications"),("win","Windows"),("globe","Language"),("doc","Log"),("info","About")]
def settings_page(sel,content):
    o=railg(); nw=280
    nv="".join(f'<div style="height:46px;border-radius:15px;{DOWN+";color:"+INK if k==sel else "color:"+DIM};display:flex;align-items:center;gap:12px;padding:0 14px;font-size:15px;font-weight:700">{IC(i,18) if i in X else I(i,18,2)}{t}</div>' for k,(i,t) in enumerate(NAV))
    left=(ab(14,16,f'<div style="width:{nw-28}px;height:76px;border-radius:20px;{UP2};display:flex;align-items:center;gap:12px;padding:0 12px;box-sizing:border-box">{av("Tyson",48,1)}<div>{T("Tyson",17)}{T("Signed in",12,DIM,400)}</div></div>')+ab(14,108,f'<div style="width:{nw-28}px;display:flex;flex-direction:column;gap:4px">{nv}</div>'))
    o+=P(X0,M,nw,CH,left); rx=X0+nw+G; rw=XR-rx
    return o+P(rx,M,rw,CH,content(rw))+dock()
def rowset(t,sub,ctrl,w=None): return f'<div style="height:66px;border-radius:18px;{DOWN};display:flex;align-items:center;gap:14px;padding:0 18px"><div style="flex:1">{T(t,15)}{T(sub,12,DIM,400)}</div>{ctrl}</div>'
def rows_block(items,rw,y): return ab(28,y,f'<div style="width:{rw-56}px;display:flex;flex-direction:column;gap:8px">{"".join(items)}</div>')
def music_folders(rw):
    F=[("D:\\Music","142 songs · checked 2 min ago"),("C:\\Users\\Tyson\\Music","38 songs · checked 2 min ago"),("E:\\Lossless","64 songs · drive not connected")]
    fr=[f'<div style="height:72px;border-radius:18px;{DOWN};display:flex;align-items:center;gap:14px;padding:0 14px 0 18px"><span style="color:{INK}">{IC("folder",22)}</span><div style="flex:1">{T(p,16)}<div style="display:flex;align-items:center;gap:6px;margin-top:2px">{dot(6) if "not" in s else ""}{T(s,12,DIM,400)}</div></div>{rnd(IC("refresh",17),38)}{rnd("x",38)}</div>' for p,s in F]
    return (ab(28,24,T("Music folders",26))+ab(28,62,T("ZYX reads songs from these folders on this PC. Nothing is uploaded.",13,DIM,400))
            +f'<div style="position:absolute;right:28px;top:26px">{btnW("Add folder","plus",44)}</div>'
            +rows_block(fr,rw,104)
            +ab(28,370,T("Reading",22))
            +rows_block([rowset("Watch for new songs","Add songs to Library as soon as they appear in a folder",tog(True)),rowset("Lyrics from .lrc files","Use a .lrc file with the same name as the song",tog(True)),rowset("Ignore short files","Skip sounds shorter than 30 seconds",tog(False))],rw,410))
def windows_s(rw):
    return (ab(28,24,T("Windows",26))+ab(28,62,T("How ZYX behaves on this PC.",13,DIM,400))
            +rows_block([rowset("Start with Windows","Open ZYX in the tray when you sign in to Windows",tog(False)),
                         rowset("Close button keeps music playing","Closing the window hides ZYX in the tray",tog(True)),
                         rowset("Media keys","Play, pause, next and previous from the keyboard",tog(True)),
                         rowset("Taskbar controls","Previous, play and next under the taskbar preview",tog(True)),
                         rowset("Song change notice","A small Windows notice when a new song starts",tog(False)),
                         rowset("Hardware acceleration","Uses the graphics card for the smoke and effects",tog(True))],rw,104))
def account_s(rw):
    return (ab(28,24,T("Account",26))+ab(28,62,T("Your ZYX account, shared with the phone apps.",13,DIM,400))
            +rows_block([rowset("Email","t•••@g•••.com",btnU("Change",None,36)),
                         rowset("Password","Changed 3 months ago",btnU("Change","lock",36)),
                         rowset("Linked Gmail","Used to send a code if you forget your password",btnW("Link Gmail",None,36)),
                         rowset("Signed in on this PC","Since Dec 18, 2026",btnU("Sign out","out",36))],rw,104)
            +ab(28,430,T("Your data",22))
            +rows_block([rowset("Listening stats","Hours, top songs and artists, kept with your account",tog(True)),rowset("Clear search history","Removes recent searches on this PC",btnU("Clear",None,36))],rw,470))
def search_youtube():
    sw=240
    tb=P(X0,M,CW,84,ab(14,14,f'<div style="width:{CW-28-sw-14}px">{field("sóng đêm",True)}</div>')+f'<div style="position:absolute;right:14px;top:20px">{switch(["YouTube Music","YouTube"],1,44)}</div>',42)
    y=M+84+G; h=YB-y; cw=(CW-44-2*18)//3; ch=int(cw*9/16)
    V=[(0,"Sóng Đêm · Official Music Video","Lam Phong","1.2M views · 3 weeks ago","3:58"),(3,"Sóng Đêm (Live at Hà Nội)","Lam Phong","340K views · 1 week ago","4:20"),(1,"Sóng Đêm · Lyric video","ZYX Lyrics","88K views · 2 weeks ago","3:43"),(5,"Sóng Đêm · Guitar cover","Bảo Lâm","52K views · 5 days ago","3:35"),(2,"Making of Sóng Đêm","Lam Phong","21K views · 1 month ago","9:12"),(6,"Sóng Đêm · 1 hour loop","Chill Room","9.4K views · 4 days ago","1:00:00")]
    cards="".join(f'<div style="width:{cw}px"><div style="position:relative;border-radius:18px;{DOWN};padding:6px">{cover(c,cw-12,ch-12,13)}<div style="position:absolute;right:14px;bottom:14px;padding:3px 8px;border-radius:8px;background:rgba(0,0,0,0.75);font-size:12px;color:#fff">{d}</div></div><div style="padding:10px 4px 0">{T(t,15)}{T(a+" · "+v,12,DIM,400,"margin-top:2px")}</div></div>' for c,t,a,v,d in V)
    body=ab(22,20,f'<div style="display:flex;align-items:baseline;gap:10px">{T("Videos",18)}{T("Plays the sound only; the picture is not shown",12,DIM,400)}</div>')+ab(22,58,f'<div style="width:{CW-44}px;display:flex;flex-wrap:wrap;gap:18px">{cards}</div>')
    return rail("search")+tb+P(X0,y,CW,h,body)+dock()
def new_albums():
    o=rail("new"); th=64
    bar=(ab(20,12,f'<div style="display:flex;align-items:center;gap:12px">{T("Top in",20)}<div style="height:40px;padding:0 14px 0 16px;border-radius:20px;{UP2};display:flex;align-items:center;gap:8px;color:{INK};font-size:15px;font-weight:700">Vietnam{IC("down",16)}</div>{switch(["Songs","Albums"],1,40)}</div>')
         +f'<div style="position:absolute;right:20px;top:24px">{T("Apple Music chart · updated 2 h ago",13,DIM,400)}</div>')
    o+=P(X0,M,CW,th,bar,32); y=M+th+G; h=YB-y
    cs=(CW-44-4*18)//5
    A=[("Chill tối","Lam Phong","up",1),("Mùa Mưa","Hạ Vy","same",0),("Đường Về","Minh Khang","new",0),("Ga Cuối","Bảo Lâm","up",4),("Gió","An Nhiên","down",2),("Đèn Vàng","Quốc Thiên","new",0),("Hẻm Mưa","Lam Phong","up",2),("Đêm Nay","Bảo Lâm","down",1),("Ngõ Nhỏ","An Nhiên","same",0),("Biển Xa","Minh Khang","up",3)]
    cards="".join(f'<div style="width:{cs}px"><div style="position:relative;border-radius:20px;{DOWN};padding:6px">{cover(k,cs-12,cs-12,15)}<div style="position:absolute;left:14px;top:14px;min-width:34px;height:34px;padding:0 8px;box-sizing:border-box;border-radius:17px;{WHITE if k==0 else "background:rgba(0,0,0,0.6);color:#fff"};display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:700">{k+1}</div></div><div style="display:flex;align-items:center;gap:8px;padding:10px 4px 0"><div style="flex:1;min-width:0">{T(t,15)}{T(a,12,DIM,400)}</div>{change(c,n)}</div></div>' for k,(t,a,c,n) in enumerate(A))
    body=(ab(24,20,f'<div style="display:flex;align-items:baseline;gap:10px">{T("Top albums",22)}{T("Vietnam · this week",13,DIM,400)}</div>')
          +f'<div style="position:absolute;right:20px;top:14px">{btnW("Play #1","play",40)}</div>'
          +ab(22,70,f'<div style="width:{CW-44}px;display:flex;flex-wrap:wrap;gap:22px 18px">{cards}</div>'))
    return o+P(X0,y,CW,h,body)+dock()
def all_playlists():
    o=rail("me"); th=76
    bar=(ab(18,18,rnd("back",40))+ab(72,14,T("Your playlists",24)+T("9 playlists · 142 songs",13,DIM,400))
         +f'<div style="position:absolute;right:18px;top:18px;display:flex;gap:10px">{chip("Recently played",40)}{rnd(IC("grid",18),40)}{btnW("New playlist","plus",40)}</div>')
    o+=P(X0,M,CW,th,bar,30); y=M+th+G; h=YB-y
    cs=(CW-44-5*18)//6
    PL_=[("Liked Songs","25 songs"),("Chill tối","18 songs"),("Đi làm","24 songs"),("Lofi","12 songs"),("Chạy bộ","31 songs"),("Đêm muộn","29 songs · imported"),("Mưa","14 songs"),("Acoustic","20 songs"),("Ngủ","9 songs")]
    def cv(k,n):
        if n=="Liked Songs": return f'<div style="width:{cs-12}px;height:{cs-12}px;border-radius:15px;background:#5B3FD0;color:#fff;display:flex;align-items:center;justify-content:center">{IC("heart",40)}</div>'
        q=(cs-12-3)//2
        return f'<div style="width:{cs-12}px;height:{cs-12}px;border-radius:15px;overflow:hidden;display:flex;flex-wrap:wrap;gap:3px">'+"".join(cover(k+j,q,q,0,False) for j in range(4))+'</div>'
    cards="".join(f'<div style="width:{cs}px"><div style="border-radius:20px;{DOWN};padding:6px">{cv(k,n)}</div><div style="padding:10px 4px 0">{T(n,15)}{T(c,12,DIM,400)}</div></div>' for k,(n,c) in enumerate(PL_))
    body=ab(22,22,f'<div style="width:{CW-44}px;display:flex;flex-wrap:wrap;gap:22px 18px">{cards}</div>')
    return o+P(X0,y,CW,h,body)+dock()
BG="background:#0B0B0B"
B=[("PcDotSignIn","F1 · Dot: Sign in",signin()),
   ("PcDotQuestions","F2 · Dot: First-run questions, step 2 of 4 (country)",questions()),
   ("PcDotFirstRun","F3 · Dot: First run, no music folder yet",first_run()),
   ("PcDotImport","F4 · Dot: Import (playlist link; From this PC is the other tab)",import_popup()),
   ("PcDotEditProfile","F5 · Dot: Edit profile",edit_profile()),
   ("PcDotFollows","F6 · Dot: Followers and following",follows()),
   ("PcDotSetAccount","F7 · Dot: Settings › Account",settings_page(0,account_s)),
   ("PcDotSetFolders","F8 · Dot: Settings › Music folders",settings_page(3,music_folders)),
   ("PcDotSetWindows","F9 · Dot: Settings › Windows",settings_page(5,windows_s)),
   ("PcDotSearchYT","F10 · Dot: Search, YouTube tab (videos)",search_youtube()),
   ("PcDotNewAlbums","F11 · Dot: New, Albums",new_albums()),
   ("PcDotAllPlaylists","F12 · Dot: Your playlists (See all from Library)",all_playlists())]
for n,t,body in B: board(n+".dc.html",n,body)
json.dump([[n,t] for n,t,_ in B],open('/tmp/f_boards.json','w'),ensure_ascii=False)
print("ok")
