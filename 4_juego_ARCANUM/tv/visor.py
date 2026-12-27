import sys,json,base64,re,time; from playwright.sync_api import sync_playwright
S={}; 
for b in open('sombras.txt').read().split('=== ')[1:]: n,c=b.split('\n',1); S[n.strip()]=c
W,H=1280,720; b64=base64.b64encode(open('escena.bin','rb').read()).decode()
with sync_playwright() as p:
    b=p.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist']); g=b.new_page(viewport=dict(width=W,height=H)); g.on('console',lambda m:None if 'ReadPixels' in m.text else print('js',m.text[:300])); g.goto('file:///orion/juego/tv/visor.html'); t=time.time()
    r=g.evaluate("([S,b,W,H,op])=>{try{window.g=arma(S,b,W,H,op);return 'ok '+gl.getParameter(gl.VERSION)}catch(e){return 'MAL '+e}}",[S,b64,W,H,dict(nl=4,esp=1,**{'def':'#define ESPEJO\n#define CHARCO\n#define SUAVE\n#define BRILLO\n'+('#define VERSOM\n' if 'som' in sys.argv else '')},**json.loads(next((a for a in sys.argv if a[0]=='{'),'{}')))]); print(r[:900])
    if r[0]=='o':
        for k,cam in enumerate([None,dict(e=[2.7,.62,3.5],o=[-.35,1.12,-.3],f=44)]): print('gl',g.evaluate("([W,H,c])=>dibuja(g,W,H,c,2.1)",[W,H,cam]),'%.1f s'%(time.time()-t)); g.locator('#c').screenshot(path='/tmp/v%d.jpg'%k,type='jpeg',quality=90)
    b.close()
