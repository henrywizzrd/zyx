import cv2,numpy as np,subprocess as P
S=2;W,H=390,844;rd=lambda f:cv2.imread(f)
def mask():
    m=np.zeros((H*S,W*S),np.uint8)
    def rr(x0,y0,x1,y1,r):
        cv2.rectangle(m,(int((x0+r)*S),int(y0*S)),(int((x1-r)*S),int(y1*S)),255,-1);cv2.circle(m,(int((x0+r)*S),int((y0+y1)/2*S)),int(r*S),255,-1,cv2.LINE_AA);cv2.circle(m,(int((x1-r)*S),int((y0+y1)/2*S)),int(r*S),255,-1,cv2.LINE_AA)
    rr(20,708,370,760,26);rr(20,768,298,830,31);rr(308,768,370,830,31);return m
M=mask()
def withdock(pg,dk,top): # page (890 tall) moved down by top on a 920 canvas, the dock on it with its own frosted glass
    bg=pg[4,4].astype(int);c=np.zeros((920*S,W*S,3),np.uint8);c[:]=bg;c[top*S:(top+890)*S]=pg[:min(890,920-top)*S]
    y=slice(top*S,(top+H)*S);reg=c[y].copy();bl=cv2.GaussianBlur(cv2.resize(reg,None,fx=.25,fy=.25,interpolation=cv2.INTER_AREA),(0,0),7);bl=cv2.resize(bl,(W*S,H*S));g=cv2.add(cv2.convertScaleAbs(bl,alpha=.38),dk);c[y]=np.where(M[...,None]>0,g,reg);return c
def maps(th,fit,srcH):
    X,Y=np.meshgrid((np.arange(W*S)+.5)/S-W/2,(np.arange(H*S)+.5)/S-H/2);p=W/2/np.tan(th);a=np.arctan(X/p);g=np.cos(th)/np.cos(a)*fit
    return (((a/th+1)/2*W)*S).astype(np.float32),((Y/g+srcH/2)*S).astype(np.float32)
MX,MY=maps(.47,1.035,920)
full=lambda c:cv2.remap(c,MX,MY,cv2.INTER_CUBIC,borderMode=cv2.BORDER_REPLICATE)
def rows(pg,dk,sc,bands): # only the rows that scroll sideways bend, each round its own middle; the dock hangs in an arc
    x=(np.arange(W*S)+.5)/S-W/2;th=.62;p=W/2/np.tan(th);a=np.arctan(x/p);u=((a/th+1)/2*W*S).astype(np.float32);k=(1/np.cos(a)).astype(np.float32);k=k/(1+(k.max()-1)*.62)
    o=pg.copy()
    for y0,y1,pad in bands:
        y0-=sc;y1-=sc
        if y1<0 or y0>890: continue
        yc=(y0+y1)/2;t0,t1=int(max(0,y0-pad)*S),int(min(890,y1+pad)*S)
        if t1-t0<4: continue
        ys=(np.arange(t0,t1)+.5)/S;my=((yc+(ys[:,None]-yc)/k[None,:])*S).astype(np.float32);mx=np.repeat(u[None,:],len(ys),0);strip=pg.copy();bgc=pg[4,4];ya,yb=int(max(0,y0-3)*S),int(max(0,min(890,y1+2))*S);strip[:ya]=bgc;strip[yb:]=bgc;
        o[t0:t1]=cv2.remap(strip,mx,my,cv2.INTER_CUBIC,borderMode=cv2.BORDER_REPLICATE)
    if sc>4:
        t=np.clip((np.arange(60*S,96*S)/S-62)/30,0,1)[:,None,None];o[60*S:96*S]=(o[60*S:96*S]*t+pg[4,4]*(1-t)).astype(np.uint8);o[:60*S]=pg[:60*S]
        o[60*S:66*S,120*S:270*S]=pg[60*S:66*S,120*S:270*S]
    c=withdock(o,dk,0)[:H*S];flat=o[:H*S];g=(18*(x/195)**2-9).astype(np.float32)
    ys=np.arange(H*S);mx=np.repeat(np.arange(W*S,dtype=np.float32)[None],H*S,0);my=(ys[:,None]-g[None,:]*S).astype(np.float32);w=cv2.remap(c,mx,my,cv2.INTER_LINEAR);mm=cv2.remap(M,mx,my,cv2.INTER_LINEAR)[...,None]/255.
    return (w*mm+flat*(1-mm)).astype(np.uint8)
BANDS=[(354,545,10),(639,909,11),(975,1330,11)]
def corner(im):
    m=np.zeros(im.shape[:2],np.uint8);r=46*S;h,w=m.shape;cv2.rectangle(m,(r,0),(w-r,h),255,-1);cv2.rectangle(m,(0,r),(w,h-r),255,-1)
    for x,y in((r,r),(w-r-1,r),(r,h-r-1),(w-r-1,h-r-1)):cv2.circle(m,(x,y),r,255,-1,cv2.LINE_AA)
    return m[...,None]/255.
from PIL import Image,ImageDraw,ImageFont
import glob
def sheet(items,out=None,gap=44,top=108):
    n=len(items);cw=(W+gap)*S;c=np.zeros(((H+top+36)*S,n*cw+36*S,3),np.uint8);c[:]=(236,233,233);pi=Image.fromarray(c[...,::-1]);d=ImageDraw.Draw(pi)
    import subprocess
    f=lambda w,s:ImageFont.truetype(FONT[w],s*S)
    for i,(t,s,_) in enumerate(items):
        x=36*S+i*cw;d.text((x,30*S),t,font=f('b',21),fill='#17181B');d.text((x,62*S),s,font=f('r',15),fill='#5C5D66')
    return np.array(pi)[...,::-1].copy()
def fill(c,ims,gap=44,top=108):
    for i,im in enumerate(ims):
        x=(36+i*(W+gap))*S;y=top*S;m=corner(im);c[y:y+H*S,x:x+W*S]=(im*m+c[y:y+H*S,x:x+W*S]*(1-m)).astype(np.uint8)
    return c
fc=lambda s:P.run(['fc-match','-f','%{file}',s],capture_output=True,text=True).stdout
FONT={'b':fc('Inter:semibold'),'r':fc('Inter:regular')}
if __name__=='__main__':
    D={k:rd(f'/tmp/dk_{k}.png') for k in('home','library','search')};T={k:rd(f'/tmp/ht_{k}.png') for k in D}
    it=[('Home 1. Cong cả màn hình','Đúng kiểu player',0),('Home 2. Chỉ hàng bìa và dock cong','Chữ và danh sách vẫn thẳng',0),('Library, cong cả màn hình','',0),('Search, cong cả màn hình','',0)]
    c=fill(sheet(it),[full(withdock(T['home'],D['home'],40)),rows(T['home'],D['home'],0,BANDS),full(withdock(T['library'],D['library'],40)),full(withdock(T['search'],D['search'],40))]);cv2.imwrite('/home/claude/zyx-home-curved.png',cv2.resize(c,None,fx=.7,fy=.7,interpolation=cv2.INTER_AREA))
    base=sheet(it[:2]);h,w=base.shape[:2];w2,h2=w//2//2*2,h//2//2*2
    ff=P.Popen(f'ffmpeg -y -loglevel error -f rawvideo -pix_fmt bgr24 -s {w2}x{h2} -r 30 -i - -c:v libx264 -crf 18 -preset veryfast -pix_fmt yuv420p -movflags +faststart /home/claude/zyx-home-curved.mp4',shell=True,stdin=P.PIPE)
    fr=[]
    for i in range(60):
        g=rd(f'/tmp/hf_{i:02d}.png');sc=360*(1-np.cos(np.pi*i/59))/2
        fr.append(cv2.resize(fill(base.copy(),[full(withdock(g,D['home'],40)),rows(g,D['home'],sc,BANDS)]),(w2,h2),interpolation=cv2.INTER_AREA))
    for f in [fr[0]]*18+fr+[fr[-1]]*18+fr[::-1]+[fr[0]]*8: ff.stdin.write(f.tobytes())
    ff.stdin.close();ff.wait()
