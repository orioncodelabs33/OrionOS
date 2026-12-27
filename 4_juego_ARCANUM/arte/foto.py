import sys
from playwright.sync_api import sync_playwright
f,o,w,h=sys.argv[1],sys.argv[2],int(sys.argv[3]),int(sys.argv[4])
with sync_playwright() as p:
    b=p.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--allow-file-access-from-files']); g=b.new_page(viewport={'width':w,'height':h}); g.on('console',lambda m:print(m.text)); g.on('pageerror',lambda e:print('ERR',e)); g.goto('file:///orion/juego/arte/'+f)
    try: g.wait_for_function("document.title=='LISTO'",timeout=90000)
    except Exception as e: print('sin LISTO')
    g.screenshot(path=o); b.close()
