import json
src=open('gen41.py').read()
exec(src[:src.find('BG="background:#0B0B0B"')])
GREEN="#2FB45A"
GR=["#B9B9B2","#8E8E88","#6F6F6A","#A3A39C","#7C7C76","#C9C9C2","#94948E","#B0B0A9","#82827C"]
def av(n,d,i=0,on=False,ring="#19191A"):
    g=f'<div style="position:absolute;right:-1px;bottom:-1px;width:{max(10,d//3)}px;height:{max(10,d//3)}px;border-radius:50%;background:{GREEN};border:3px solid {ring};box-sizing:border-box"></div>' if on else ""
    return f'<div style="position:relative;width:{d}px;height:{d}px;flex:none"><div style="width:{d}px;height:{d}px;border-radius:50%;background:{GR[i%len(GR)]};color:#0B0B0B;display:flex;align-items:center;justify-content:center;font-size:{int(d*0.42)}px;font-weight:700">{n[0]}</div>{g}</div>'
LW,RWc=280,372; CXc=X0+LW+G; CWc=CW-LW-RWc-2*G; RX=XR-RWc
PEOPLE=[("Hạ Vy",1,"Online"),("Minh Khang",1,"Online"),("An Nhiên",1,"Online"),("Bảo Lâm",0,"12 min ago"),("Lam Phong",0,"1 h ago"),("Quốc Thiên",0,"3 h ago"),("Mai Anh",0,"Yesterday"),("Đức Huy",0,"2 days ago"),("Thảo Nhi",0,"Last week")]
def following():
    rows="".join(f'<div style="height:56px;border-radius:16px;{DOWN if k==0 else ""};display:flex;align-items:center;gap:12px;padding:0 10px">{av(n,38,k,o==1)}<div style="min-width:0">{T(n,15)}{T(s,12,GREEN if o else DIM,400)}</div></div>' for k,(n,o,s) in enumerate(PEOPLE))
    return P(X0,M,LW,CH,ab(22,22,f'<div style="display:flex;align-items:baseline;gap:8px">{T("Following",20)}{T("9",14,DIM,400)}</div>')+ab(22,52,T("3 online",13,GREEN,400))+ab(10,90,f'<div style="width:{LW-20}px;display:flex;flex-direction:column;gap:4px">{rows}</div>'))
def notched(w,h,nw,nh,r,bg,inner):
    d=rpath([(0,0),(w,0),(w,h),(nw,h),(nw,h-nh),(0,h-nh)],r)
    return f'<div style="position:relative;width:{w}px;height:{h}px;clip-path:path(\'{d}\');{bg}">{inner}</div>'
def pill(icon,n,on=False): return f'<div style="height:40px;padding:0 14px;border-radius:20px;{DOWN};display:flex;align-items:center;gap:8px;color:{INK};font-size:14px;font-weight:700">{IC(icon,17) if icon!="heart_on" else f"<span style=color:{RED}>"+IC("heart",17)+"</span>"}{n}</div>'
X["comment"]='<path d="M5 5h14v10H10l-5 4z"/>'; X["repost"]='<path d="M7 7h10l-3-3M17 17H7l3 3"/>'; X["share"]='<path d="M12 4v11M8 8l4-4 4 4"/><path d="M5 13v6h14v-6"/>'; X["send"]='<path d="M5 12h13M13 7l5 5-5 5"/>'
def post(who,i,when,cap,kind,w,sel=False,counts=("128","14","6")):
    head=f'<div style="display:flex;align-items:center;gap:12px">{av(who,42,i)}<div style="flex:1">{T(who,16)}{T(when,12,DIM,400)}</div><div style="color:{DIM}">{I("more",18,2)}</div></div>'
    capt=T(cap,15,INK,400,"margin:12px 2px 14px;white-space:normal;line-height:1.45")
    cw=w; ch=300; nw=290; nh=56
    if kind=="song":
        a,b=TINT[0]
        inner=(ab(24,24,f'<div style="border-radius:18px;box-shadow:0 14px 30px rgba(0,0,0,0.35)">{cover(0,196,196,18)}</div>')
               +ab(246,40,T("Sóng Đêm",40,"#fff",700,"letter-spacing:-1px")+T("Lam Phong",18,"rgba(255,255,255,0.78)",400,"margin-top:4px")+T("Chill tối · 3:41",14,"rgba(255,255,255,0.6)",400,"margin-top:18px"))
               +ab(cw-86,ch-40,f'<div style="font-size:16px;font-weight:700;color:rgba(255,255,255,0.85)">ZYX<span style="display:inline-block;width:5px;height:5px;border-radius:3px;background:{RED};vertical-align:top;margin-left:2px"></span></div>'))
        card=notched(cw,ch,nw,nh,22,f"background:linear-gradient(135deg,{a} -40%,{b} 75%)",inner)
    else:
        a,b=TINT[2]
        L=["Mưa rơi trên mái hiên chiều","Mình gọi tên nhau rất khẽ","Như sợ cơn mưa nghe thấy"]
        inner=(ab(26,24,f'<div style="display:flex;align-items:center;gap:12px">{cover(1,44,44,10,False)}<div>{T("Mưa Tháng Sáu",16,"#fff")}{T("Hạ Vy",13,"rgba(255,255,255,0.75)",400)}</div></div>')
               +ab(26,96,"".join(T(l,28,"#fff",700,"line-height:1.35") for l in L))
               +ab(cw-86,ch-40,f'<div style="font-size:16px;font-weight:700;color:rgba(255,255,255,0.85)">ZYX<span style="display:inline-block;width:5px;height:5px;border-radius:3px;background:{RED};vertical-align:top;margin-left:2px"></span></div>'))
        card=notched(cw,ch,nw,nh,22,f"background:linear-gradient(135deg,{a} -30%,{b} 80%)",inner)
    acts=f'<div style="position:absolute;left:0;bottom:0;height:{nh-8}px;display:flex;align-items:center;gap:8px">{pill("heart_on",counts[0])}{pill("comment",counts[1])}{pill("repost",counts[2])}</div>'
    body=head+capt+f'<div style="position:relative">{card}{acts}</div>'
    ring="box-shadow:inset 0 0 0 2px rgba(242,242,239,0.55)," if sel else "box-shadow:"
    return f'<div style="width:{w+40}px;border-radius:26px;background:#141415;{ring}inset 0 1px 0 rgba(255,255,255,0.06);padding:20px;box-sizing:border-box">{body}</div>'
def center(sel=False):
    top=(ab(20,16,switch(["Following","Everyone"],1,44))
         +f'<div style="position:absolute;right:20px;top:18px;display:flex;gap:10px"><div style="height:40px;padding:0 18px;border-radius:20px;{WHITE};display:flex;align-items:center;gap:8px;font-size:15px;font-weight:700">{IC("share",17)}Share</div></div>')
    w=CWc-40-40
    posts=(post("Hạ Vy",1,"shared a song · 12 min ago","Nghe lúc 2 giờ sáng hợp ghê, ai thức thì nghe thử",'song',w,sel)
           +'<div style="height:12px"></div>'
           +post("Minh Khang",2,"shared lyrics · 40 min ago","Đoạn này nghe hoài không chán",'lyrics',w,False,("86","9","3")))
    feed=ab(20,76,f'<div style="width:{CWc-40}px;height:{CH-76}px;overflow:hidden">{posts}</div>')
    return P(CXc,M,CWc,CH,top+feed)
NOW=[(1,"Hạ Vy",1,"Mưa Tháng Sáu","Hạ Vy"),(2,"Minh Khang",2,"Đường Về","Minh Khang"),(3,"An Nhiên",3,"Phố Không Đèn","Lam Phong"),(4,"Bảo Lâm",4,"Gió Mùa Cũ","An Nhiên"),(5,"Lam Phong",5,"Tàu Đêm","Bảo Lâm"),(6,"Quốc Thiên",6,"Nắng Hai Giờ","Hạ Vy")]
def listening():
    rows="".join(f'<div style="height:66px;border-radius:18px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 12px 0 8px">{cover(c,50,50,12,False)}<div style="flex:1;min-width:0">{T(t,15)}{T(ar,12,DIM,400)}</div>{av(n,30,i,True,"#070707")}</div>' for c,n,i,t,ar in NOW)
    tog=f'<div style="display:flex;align-items:center;gap:8px">{T("Show mine",13,DIM,400)}<div style="width:40px;height:24px;border-radius:12px;{DOWN};position:relative"><div style="position:absolute;top:3px;right:3px;width:18px;height:18px;border-radius:9px;background:{INK}"></div></div></div>'
    week=(f'<div style="width:{RWc-28}px;height:120px;border-radius:22px;{UP2};display:flex;align-items:center;gap:14px;padding:0 16px;box-sizing:border-box">'
          f'<div style="width:84px;height:84px;border-radius:16px;background:#0B0B0B;box-shadow:inset 0 0 0 1px rgba(255,255,255,0.1);display:flex;flex-direction:column;align-items:center;justify-content:center">{T("18.2 h",18)}{T("this week",10,DIM,400)}</div>'
          f'<div style="flex:1">{T("Your week",16)}{T("142 songs · top: Sóng Đêm",12,DIM,400,"margin-top:2px;white-space:normal")}<div style="margin-top:10px;display:inline-flex;height:32px;padding:0 14px;border-radius:16px;{WHITE};align-items:center;font-size:13px;font-weight:700">Share my week</div></div></div>')
    return P(RX,M,RWc,CH,ab(22,22,T("Listening now",20))+f'<div style="position:absolute;right:20px;top:24px">{tog}</div>'+ab(14,70,f'<div style="width:{RWc-28}px;display:flex;flex-direction:column;gap:8px">{rows}</div>')+ab(14,CH-134,week))
CM=[("An Nhiên",3,"8 min","Bài này nghe lúc mưa là hết nước chấm","12"),("Bảo Lâm",4,"6 min","Cover ai làm vậy, đẹp ghê","5"),("Hạ Vy",1,"5 min","Ảnh bìa mình tự chỉnh đó 😄","9"),("Quốc Thiên",6,"2 min","Thêm vào playlist rồi","2"),("Mai Anh",7,"just now","Có lyric chưa bạn ơi","")]
def comments():
    rows="".join(f'<div style="display:flex;gap:12px">{av(n,34,i)}<div style="flex:1;min-width:0"><div style="display:flex;align-items:baseline;gap:8px">{T(n,14)}{T(t,11,FAINT,400)}</div>{T(c,14,INK,400,"white-space:normal;line-height:1.4;margin-top:2px")}</div><div style="display:flex;flex-direction:column;align-items:center;color:{DIM};gap:2px">{IC("heart",15)}{T(h,11,DIM,400)}</div></div>' for n,i,t,c,h in CM)
    rows=rows.replace("😄","")
    head=(ab(22,20,f'<div style="display:flex;align-items:baseline;gap:8px">{T("Comments",20)}{T("14",14,DIM,400)}</div>')+f'<div style="position:absolute;right:18px;top:16px">{rnd("x",36)}</div>'
          +ab(14,66,f'<div style="width:{RWc-28}px;height:62px;border-radius:18px;{DOWN};display:flex;align-items:center;gap:12px;padding:0 10px;box-sizing:border-box">{cover(0,44,44,10,False)}<div style="flex:1">{T("Sóng Đêm",14)}{T("Hạ Vy shared · 12 min ago",12,DIM,400)}</div></div>'))
    lst=ab(22,148,f'<div style="width:{RWc-44}px;display:flex;flex-direction:column;gap:20px">{rows}</div>')
    inp=ab(14,CH-62,f'<div style="width:{RWc-28}px;display:flex;gap:10px;align-items:center">{av("Tyson",36,1)}<div style="flex:1;height:44px;border-radius:22px;{DOWN};display:flex;align-items:center;padding:0 16px;color:{DIM};font-size:14px">Add a comment</div>{rnd(IC("send",18),44,WHITE,"#0B0B0B")}</div>')
    return P(RX,M,RWc,CH,head+lst+inp)
BG="background:#0B0B0B"
B=[("PcDotFeed","D5 · Dot: Feed, Everyone (Following left, posts centre, Listening now right)",rail("feed")+following()+center()+listening()+dock()),
   ("PcDotFeedComments","D6 · Dot: Feed, comments open on the right",rail("feed")+following()+center(True)+comments()+dock())]
for n,t,body in B: board(n+".dc.html",n,body)
print("ok")
