import re,sys
from playwright.sync_api import sync_playwright
names=sys.argv[1:]
with sync_playwright() as p:
    b=p.chromium.launch(); pg=b.new_page(viewport={"width":1440,"height":900})
    for n in names:
        s=open(f"project/{n}.dc.html").read()
        body=s.split("</helmet>")[1].split("</x-dc>")[0]
        css=re.search(r"<style>(.*?)</style>",s,re.S).group(1)
        css=re.sub(r"@font-face\{[^}]*\}","",css)
        fonts='@font-face{font-family:"ZyxDot";src:url(file://FONTS_DIR/ZyxDot-Regular.ttf);font-weight:400}@font-face{font-family:"ZyxDot";src:url(file://FONTS_DIR/ZyxDot-Bold.ttf);font-weight:700}'
        open("/tmp/zyx-mock.html","w").write(f"<html><head><meta charset=utf-8><style>{fonts}{css}</style></head><body>{body}</body></html>")
        pg.goto("file:///tmp/zyx-mock.html"); pg.wait_for_timeout(300)
        pg.screenshot(path=f"out/{n}.png",full_page=True)
    b.close()
