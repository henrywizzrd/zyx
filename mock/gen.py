import json, datetime
R="/_blob/ef463e73d263513224b8d199a51da4c1"; B="/_blob/121cd996efa24fa1fdd392ce1f2f0fa9"
HEAD='''<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>{title}</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<style>
@font-face{{font-family:"ZyxDot";src:url({R}) format("truetype");font-weight:400}}
@font-face{{font-family:"ZyxDot";src:url({B}) format("truetype");font-weight:700}}
body{{margin:0}}
button{{font:inherit;color:inherit;border:0;background:none;padding:0}}
</style>
</helmet>
<div style="width:390px;height:844px;box-sizing:border-box;position:relative;overflow:hidden;background:#ECECEA;font-family:ZyxDot, system-ui, sans-serif;color:#0E0E0E">
{body}
</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{{"$preview":{{"width":390,"height":844}}}}'>
class Component extends DCLogic {{
renderVals() {{ return {{}}; }}
}}
</script>
</body>
</html>
'''
CARD="background:#FBFBFA;border:1px solid rgba(0,0,0,0.07);box-shadow:0 1px 1px rgba(0,0,0,0.06),0 8px 16px rgba(0,0,0,0.06)"
REC="background:#DFDFDC;box-shadow:inset 0 2px 3px rgba(0,0,0,0.12),inset 0 -1px 0 rgba(255,255,255,0.9)"
def ico(name,size=20,sw=2,color="currentColor"):
    p={
    "note":'<path d="M9 18V5l11-2v13"/><circle cx="6" cy="18" r="3"/><circle cx="17" cy="16" r="3"/>',
    "folder":'<path d="M3 7a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><path d="M12 16v-5"/><circle cx="10" cy="16" r="1.6"/><path d="M12 11l3-1"/>',
    "search":'<circle cx="11" cy="11" r="7"/><path d="M20 20l-4-4"/>',
    "grid":'<rect x="4" y="4" width="6.5" height="6.5" rx="2"/><rect x="13.5" y="4" width="6.5" height="6.5" rx="2"/><rect x="4" y="13.5" width="6.5" height="6.5" rx="2"/><rect x="13.5" y="13.5" width="6.5" height="6.5" rx="2"/>',
    "back":'<path d="M15 5l-7 7 7 7"/>',
    "plus":'<path d="M12 5v14M5 12h14"/>',
    "list":'<path d="M4 6h11M4 12h11M4 18h7"/><path d="M18 15v6M15 18h6"/>',
    "file":'<path d="M14 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8z"/><path d="M14 3v5h5"/><path d="M12 17v-5l3 1"/><circle cx="10.5" cy="17" r="1.5"/>',
    "home":'<path d="M4 11l8-7 8 7v8a1 1 0 0 1-1 1h-4v-6h-6v6H5a1 1 0 0 1-1-1z"/>',
    "lib":'<rect x="5" y="7" width="14" height="13" rx="3"/><path d="M8 4h8"/>',
    "live":'<circle cx="12" cy="12" r="2"/><path d="M8.5 8.5a5 5 0 0 0 0 7M15.5 8.5a5 5 0 0 1 0 7M6 6a8.5 8.5 0 0 0 0 12M18 6a8.5 8.5 0 0 1 0 12"/>',
    "play":'<path d="M8 5l11 7-11 7z"/>',
    "more":'<circle cx="6" cy="12" r="1.4"/><circle cx="12" cy="12" r="1.4"/><circle cx="18" cy="12" r="1.4"/>',
    }[name]
    return f'<svg aria-hidden="true" width="{size}" height="{size}" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="{sw}" stroke-linecap="round" stroke-linejoin="round">{p}</svg>'
TINTS=["#CBD5DC","#E4D3C3","#D2D0E5","#D5DFCD","#E6CFD3","#D9D6CC"]
def cover(i,size="100%",radius=16,h=None):
    t=TINTS[i%len(TINTS)]
    hh=f"height:{h}px;" if h else "aspect-ratio:1/1;"
    return f'<div style="width:{size};{hh}border-radius:{radius}px;background:{t};display:flex;align-items:center;justify-content:center;color:rgba(14,14,14,0.38)">{ico("note",34,1.8)}</div>'
def collage(ids):
    cells="".join(f'<div style="background:{TINTS[i%6]};display:flex;align-items:center;justify-content:center;color:rgba(14,14,14,0.32)">{ico("note",18,1.8)}</div>' for i in ids)
    return f'<div style="width:100%;aspect-ratio:1/1;border-radius:16px;overflow:hidden;display:grid;grid-template-columns:repeat(2, minmax(0, 1fr));gap:2px;background:#FBFBFA">{cells}</div>'
def songcard(i,title,artist,extra=""):
    return f'''<div style="{CARD};border-radius:22px;padding:10px 10px 12px;display:flex;flex-direction:column;gap:8px;{extra}">{cover(i)}<div style="padding:0 4px"><div style="font-size:18px;font-weight:700;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">{title}</div><div style="font-size:15px;color:#6F6F6A;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">{artist}</div></div></div>'''
def listcard(ids,title,sub,extra=""):
    return f'''<div style="{CARD};border-radius:22px;padding:10px 10px 12px;display:flex;flex-direction:column;gap:8px;{extra}">{collage(ids)}<div style="padding:0 4px"><div style="font-size:18px;font-weight:700;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">{title}</div><div style="font-size:15px;color:#6F6F6A">{sub}</div></div></div>'''
ADDCARD=f'''<button aria-label="Add music" style="{CARD};border-radius:22px;padding:10px 10px 12px;display:flex;flex-direction:column;gap:8px;text-align:left"><div style="width:100%;aspect-ratio:1/1;box-sizing:border-box;border-radius:16px;border:2px dashed #9A9A95;display:flex;align-items:center;justify-content:center">{ico("plus",40,2.4)}</div><div style="padding:0 4px"><div style="font-size:18px;font-weight:700">Add</div><div style="font-size:15px;color:#6F6F6A">Playlist or files</div></div></button>'''
def header(right=True):
    r=f'<button aria-label="Add music" style="width:44px;height:44px;border-radius:22px;{CARD};display:flex;align-items:center;justify-content:center">{ico("plus",20,2.4)}</button>' if right else '<div style="width:44px"></div>'
    return f'''<div style="position:absolute;top:0;left:0;right:0;padding:58px 18px 12px;display:flex;align-items:center;justify-content:space-between;background:#ECECEA;z-index:2">
<button aria-label="Back" style="width:44px;height:44px;border-radius:22px;{CARD};display:flex;align-items:center;justify-content:center">{ico("back",20,2.4)}</button>
<div style="font-size:22px;font-weight:700">Offline music</div>
{r}</div>'''
def dock(active="lib"):
    def tab(k,label):
        on = k==active
        bg = f"{REC};" if on else ""
        return f'<div style="flex:1;height:60px;border-radius:30px;{bg}display:flex;flex-direction:column;align-items:center;justify-content:center;gap:2px">{ico(k,22,2.2)}<span style="font-size:14px">{label}</span></div>'
    return f'''<div style="position:absolute;left:14px;right:14px;bottom:22px;display:flex;gap:10px;align-items:center;z-index:3">
<div style="flex:1;height:72px;border-radius:36px;{CARD};display:flex;align-items:center;padding:0 6px;gap:4px">{tab("home","Home")}{tab("lib","Library")}{tab("live","Live")}</div>
<div style="width:72px;height:72px;border-radius:36px;{CARD};display:flex;align-items:center;justify-content:center">{ico("search",24,2.6)}</div></div>'''

boards={}
def write(name,title,body):
    open(f"project/{name}","w").write(HEAD.format(title=title,R=R,B=B,body=body))

# 1 Library with new button
rows=[("Liked Songs","#5B3FC4"),("Best of NCS: The Top 500…",None),("Espiso #2",None),("Espiso #sing",None),("Espiso#3",None),("Feeling",None),("Intrusmental",None),("Me only",None)]
cards=""
for k,(t,c) in enumerate(rows):
    tile = f'<div style="width:58px;height:58px;border-radius:14px;background:#5B3FC4;flex:none;display:flex;align-items:center;justify-content:center;color:#E8E1FF"><svg aria-hidden="true" width="26" height="26" viewBox="0 0 24 24" fill="currentColor"><path d="M12 21s-8-5.2-8-11a4.5 4.5 0 0 1 8-2.8A4.5 4.5 0 0 1 20 10c0 5.8-8 11-8 11z"/></svg></div>' if c else f'<div style="width:58px;height:58px;border-radius:14px;background:#B9B9B4;flex:none"></div>'
    cards+=f'<div style="{CARD};border-radius:20px;padding:8px;display:flex;align-items:center;gap:10px;height:74px;box-sizing:border-box">{tile}<div style="font-size:17px;font-weight:700;line-height:1.15;overflow:hidden;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical">{t}</div></div>'
body1=f'''<div style="padding:60px 18px 0;display:flex;flex-direction:column;gap:16px">
<div style="height:60px;border-radius:30px;{CARD};display:flex;padding:5px;box-sizing:border-box">
<div style="flex:1;display:flex;align-items:center;justify-content:center;font-size:20px;color:#6F6F6A">Profile</div>
<div style="flex:1;border-radius:25px;{CARD};display:flex;align-items:center;justify-content:center;font-size:20px;font-weight:700">Playlists</div></div>
<div style="display:flex;gap:8px;align-items:center">
<div style="flex:1;height:54px;border-radius:27px;{CARD};display:flex;align-items:center;gap:10px;padding:0 16px;color:#6F6F6A;font-size:17px;white-space:nowrap">{ico("search",20,2.6,"#0E0E0E")}Search</div>
<button aria-label="Offline music" style="width:54px;height:54px;border-radius:27px;background:#0E0E0E;color:#FBFBFA;display:flex;align-items:center;justify-content:center;box-shadow:0 6px 14px rgba(0,0,0,0.18)">{ico("folder",24,2.2)}</button>
<button aria-label="Sort A to Z" style="width:54px;height:54px;border-radius:27px;{CARD};font-weight:700;font-size:16px">A–Z</button>
<button aria-label="Layout" style="width:54px;height:54px;border-radius:27px;{CARD};display:flex;align-items:center;justify-content:center">{ico("grid",22,2.4)}</button></div>
<div style="display:grid;grid-template-columns:repeat(2, minmax(0, 1fr));gap:10px">{cards}</div></div>
{dock()}'''
write("Main.dc.html","Library with the Offline music button",body1)

# 2 empty
body2=header(False)+f'''<div style="position:absolute;top:126px;left:18px;right:18px;display:flex;flex-direction:column;gap:18px">
<div style="font-size:16px;color:#6F6F6A;line-height:1.35">Music you add from Files. It stays on this iPhone.</div>
<div style="display:grid;grid-template-columns:repeat(2, minmax(0, 1fr));gap:12px">{ADDCARD}</div></div>
{dock()}'''
write("Empty.dc.html","Offline music, empty",body2)

# 3 sheet
opt=lambda ic,t,s: f'<button style="display:flex;align-items:center;gap:14px;padding:14px;border-radius:22px;{CARD};text-align:left;width:100%;box-sizing:border-box"><div style="width:52px;height:52px;border-radius:16px;{REC};display:flex;align-items:center;justify-content:center;flex:none">{ico(ic,24,2.2)}</div><div><div style="font-size:19px;font-weight:700">{t}</div><div style="font-size:15px;color:#6F6F6A;line-height:1.3">{s}</div></div></button>'
body3=header(False)+f'''<div style="position:absolute;top:126px;left:18px;right:18px;display:flex;flex-direction:column;gap:18px">
<div style="font-size:16px;color:#6F6F6A;line-height:1.35">Music you add from Files. It stays on this iPhone.</div>
<div style="display:grid;grid-template-columns:repeat(2, minmax(0, 1fr));gap:12px">{ADDCARD}</div></div>
<div style="position:absolute;inset:0;background:rgba(14,14,14,0.32);z-index:4"></div>
<div style="position:absolute;left:10px;right:10px;bottom:10px;z-index:5;background:#ECECEA;border-radius:34px;padding:10px 16px 18px;display:flex;flex-direction:column;gap:12px;box-shadow:0 -6px 30px rgba(0,0,0,0.18)">
<div style="width:40px;height:5px;border-radius:3px;background:#C4C4BF;align-self:center"></div>
<div style="font-size:22px;font-weight:700;padding:2px 4px">Add music</div>
{opt("file","Import music from Files","MP3, M4A, WAV or FLAC. Pick as many as you like")}
{opt("list","Create playlist","An empty playlist to drag songs into")}
<button style="height:52px;border-radius:26px;{REC};font-size:18px;font-weight:700">Cancel</button>
</div>'''
write("AddSheet.dc.html","Add music popup",body3)

# 4 grid
songs=[(1,"Late Bus Home","Linh Hà"),(2,"Phố Cũ (demo)","Minh Q"),(3,"voice memo 12","Unknown artist"),(4,"Ocean Floor","The Paper Kites Club"),(5,"Untitled 04","Tyson")]
sc="".join(songcard(i,t,a) for i,t,a in songs)
body4=header(True)+f'''<div style="position:absolute;top:126px;left:18px;right:18px;bottom:0;overflow:hidden">
<div style="display:grid;grid-template-columns:repeat(2, minmax(0, 1fr));gap:12px">
{listcard([0,2,4,1],"Night drive","4 songs")}{listcard([3,5,0,2],"Demos","3 songs")}
{sc}{ADDCARD}</div></div>
{dock()}'''
write("Grid.dc.html","Offline music with songs and playlists",body4)

# 5 drag
lift=f"transform:translate(70px,-34px) scale(1.06);box-shadow:0 22px 40px rgba(0,0,0,0.22);z-index:6;position:relative"
target="outline:3px solid #0E0E0E;outline-offset:3px"
grid5=listcard([0,2,4,1],"Night drive","4 songs")+listcard([3,5,0,2],"Demos","3 songs")+ \
  songcard(1,"Late Bus Home","Linh Hà",target)+songcard(2,"Phố Cũ (demo)","Minh Q","opacity:0.25;box-shadow:none") + \
  songcard(3,"voice memo 12","Unknown artist")+songcard(4,"Ocean Floor","The Paper Kites Club")
body5=header(True)+f'''<div style="position:absolute;top:126px;left:18px;right:18px;bottom:0;overflow:hidden">
<div style="display:grid;grid-template-columns:repeat(2, minmax(0, 1fr));gap:12px">{grid5}</div></div>
<div style="position:absolute;left:128px;top:318px;width:171px;z-index:6;pointer-events:none">{songcard(2,"Phố Cũ (demo)","Minh Q","transform:rotate(-3deg) scale(1.04);box-shadow:0 24px 44px rgba(0,0,0,0.25)")}</div>
<div style="position:absolute;left:50%;transform:translateX(-50%);top:676px;z-index:7;background:#0E0E0E;color:#FBFBFA;border-radius:22px;padding:10px 18px;font-size:16px;font-weight:700;white-space:nowrap">Drop to make a playlist</div>
{dock()}'''
write("Drag.dc.html","Dragging a song onto another",body5)

now=datetime.datetime.now(datetime.UTC).strftime("%Y-%m-%dT%H:%M:%SZ")
names=[("Main.dc.html","1 · Library: new Offline music button"),("Empty.dc.html","2 · Offline music, nothing yet"),("AddSheet.dc.html","3 · Tap + : the popup"),("Grid.dc.html","4 · Playlists first, then songs"),("Drag.dc.html","5 · Hold a song, drop it on another")]
x=0
for n,t in names:
    boards[n]={"x":x,"y":0,"w":390,"h":844,"title":t}; x+=470
idx={"v":3,"createdOnFiles":{"v":1,"at":now},"title":"ZYX Offline music mock","launch":{"view":"canvas"},"pages":[],"boards":boards,"order":[n for n,_ in names],
 "notes":{"n1":{"x":0,"y":900,"w":390,"text":"The ↓ Downloaded only button is replaced by Offline music (black, folder with a note). Only music imported from Files shows there, never songs downloaded in the app.","fill":"yellow" if False else "orange"},
          "n2":{"x":1880,"y":900,"w":390,"text":"Drop on a song: both become a new playlist named New playlist, then a rename box opens. Drop on a playlist: the song moves into it and leaves the page.","fill":"orange"}},
 "designSystems":[]}
json.dump(idx,open("project/canvas.json","w"),ensure_ascii=False)
