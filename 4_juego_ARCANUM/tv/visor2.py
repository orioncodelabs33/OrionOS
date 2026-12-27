import sys,json,base64,re,time; from playwright.sync_api import sync_playwright
S={}; 
for b in open('sombras2.txt').read().split('=== ')[1:]: n,c=b.split('\n',1); S[n.strip()]=c
W,H=1280,720; b64=base64.b64encode(open('escena2.bin','rb').read()).decode()
with sync_playwright() as p:
    b=p.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist']); g=b.new_page(viewport=dict(width=W,height=H)); g.on('console',lambda m:None if 'ReadPixels' in m.text else print('js',m.text[:300])); g.goto('file:///orion/juego/tv/visor2.html'); t=time.time()
    r=g.evaluate("([S,b,W,H])=>{try{window.g=arma2(S,b,W,H);window.h=hornea(g);return 'ok'}catch(e){return 'MAL '+(e.stack||e)}}",[S,b64,W,H]); print(r[:900])
    if r[0]=='o':
        x=g.evaluate("()=>h"); open('horno.bin','wb').write(base64.b64decode(x[0])+base64.b64decode(x[1]))
        for k,cam in enumerate([None,dict(e=[2.7,.62,3.5],o=[-.35,1.12,-.3],f=44)]): print('gl',g.evaluate("([W,H,c])=>dibuja2(g,W,H,c)",[W,H,cam]),'%.1f s'%(time.time()-t)); g.locator('#c').screenshot(path='/tmp/v%d.jpg'%k,type='jpeg',quality=90)
    b.close()
