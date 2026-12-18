import numpy as np, base64, io
from PIL import Image
def fract(x): return x-np.floor(x)
def h21(px,py):
    px=fract(px*123.34); py=fract(py*456.21); d=px*(px+45.32)+py*(py+45.32); px=px+d; py=py+d
    return fract(px*py)
def noise(px,py):
    ix=np.floor(px); iy=np.floor(py); fx=px-ix; fy=py-iy; ux=fx*fx*(3-2*fx); uy=fy*fy*(3-2*fy)
    a=h21(ix,iy); b=h21(ix+1,iy); c=h21(ix,iy+1); d=h21(ix+1,iy+1)
    return (a*(1-ux)+b*ux)*(1-uy)+(c*(1-ux)+d*ux)*uy
def fbm(px,py):
    v=0; a=0.5
    for _ in range(4):
        v=v+a*noise(px,py); px=px*2.02+1.7; py=py*2.02+9.2; a*=0.5
    return v
def ss(a,b,x):
    t=np.clip((x-a)/(b-a),0,1); return t*t*(3-2*t)
def smoke(w,h,cols,t=10.0):
    y,x=np.mgrid[0:h,0:w].astype(np.float64)
    px=x/h*2.2; py=y/h*2.2
    qx=fbm(px,py+t*0.11); qy=fbm(px+5.2-t*0.09,py+1.3-t*0.09)
    rx=fbm(px+3.6*qx+1.7+t*0.15,py+3.6*qy+9.2+t*0.15); ry=fbm(px+3.6*qx+8.3-t*0.13,py+3.6*qy+2.8-t*0.13)
    f=fbm(px+3.2*rx,py+3.2*ry)
    c0,c1,c2,c3=[np.array(c) for c in cols]
    mix=lambda a,b,k:a*(1-k[...,None])+b*k[...,None]
    col=mix(c0[None,None,:]*np.ones((h,w,1)),c1,ss(0.25,0.75,f))
    col=mix(col,c2,ss(0.35,0.95,np.hypot(qx,qy))*0.85)
    col=mix(col,c3,ss(0.45,0.85,ry)*0.75)
    col=col*(0.6+0.65*f*f+0.25*rx)[...,None]
    return Image.fromarray((np.clip(col,0,1)*255).astype(np.uint8))
def data_uri(w,h,accent,bg):
    a=np.array(accent); b=np.array(bg)
    im=smoke(w,h,[b*0.55,a*0.5,a*0.92,a*0.22])
    buf=io.BytesIO(); im.save(buf,"JPEG",quality=88)
    return "data:image/jpeg;base64,"+base64.b64encode(buf.getvalue()).decode()
