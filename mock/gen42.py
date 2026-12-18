import json
src=open('gen41.py').read()
exec(src[:src.find('BG="background:#0B0B0B"')])
def player_queue():
    import smoke as SM
    uri=SM.data_uri(666,390,(0.42,0.72,0.72),(0.13,0.28,0.31))
    sm=f'<div style="position:absolute;inset:0;background:center / cover no-repeat url({uri})"></div>'
    cs=440; cx=110; cy=(CH-cs-96)//2
    left=(ab(cx,cy,f'<div style="border-radius:36px;box-shadow:0 30px 60px rgba(0,0,0,0.45)">{cover(0,cs,cs,36)}</div>')
        +ab(cx,cy+cs+26,f'<div style="width:{cs}px;text-align:center"><div style="font-size:32px;font-weight:700;color:{INK}">{S[0][0]}</div><div style="font-size:18px;color:rgba(242,242,239,0.7);margin-top:4px">{S[0][1]}</div></div>'))
    qx=cx+cs+90; qw=CW-qx-40; qy=40; qh=CH-80
    DUR=["3:20","4:02","3:12","4:05","2:58","3:30","3:48"]
    rh=62
    def row(j,i):
        nxt=j==0
        st=f"{UP2}" if nxt else ""
        return (f'<div style="height:{rh}px;border-radius:18px;{st};display:flex;align-items:center;gap:14px;padding:0 14px 0 8px">'
                f'{tray(ab(4,4,cover(i,42,42,11,False)),50,50,14,"position:relative;flex:none")}'
                f'<div style="flex:1;min-width:0">{T(S[i][0],16)}{T(S[i][1],13,DIM,400)}</div>'
                f'{T("Next" if nxt else "",12,INK,700)}{T(DUR[j],13,DIM,400,"width:36px;text-align:right")}'
                f'<div style="color:{DIM}">{I("more",18,2)}</div></div>')
    rows="".join(row(j,i) for j,i in enumerate([1,2,3,4,5,6,7]))
    panel=(ab(24,22,f'<div style="width:{qw-48}px;display:flex;align-items:flex-end;justify-content:space-between"><div>{T("Up next",28)}{T("7 songs · from Trending in Vietnam",14,DIM,400,"margin-top:2px")}</div>{chip("Clear")}</div>')
        +ab(14,96,f'<div style="width:{qw-28}px;height:{qh-96-14}px;border-radius:22px;{DOWN};padding:8px;box-sizing:border-box;display:flex;flex-direction:column;gap:6px;overflow:hidden">{rows}</div>'))
    q=P(qx,qy,qw,qh,panel,28,"background:rgba(14,14,14,0.82);box-shadow:inset 0 1px 0 rgba(255,255,255,0.10),0 20px 40px rgba(0,0,0,0.5)")
    close=ab(22,20,rnd(IC("down",18,2.2),40,"background:#19191A;box-shadow:inset 0 1px 0 rgba(255,255,255,0.14),0 4px 10px rgba(0,0,0,0.5)"))
    stage=P(X0,M,CW,CH,sm+left+close,26,"background:#0E1114;box-shadow:inset 0 0 0 1px rgba(255,255,255,0.05),0 12px 24px rgba(0,0,0,0.6)")
    q=q.replace(f"left:{qx}px;top:{qy}px",f"left:{X0+qx}px;top:{M+qy}px",1)
    return rail(None)+stage+q+dock("queue")
BG="background:#0B0B0B"
board("PcDotQueue.dc.html","PcDotQueue",player_queue())
print("ok")
