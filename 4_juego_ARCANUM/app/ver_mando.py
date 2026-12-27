"""fotos del mando sin TV: sirve datos/ y le habla a la pagina como si fuera la TV"""
import asyncio,sys,http.server,threading,os
from playwright.async_api import async_playwright
class H(http.server.BaseHTTPRequestHandler):
    def do_GET(s):
        r=s.path.split('?')[0]; f={'/':'mando.html'}.get(r,r[1:]); q='/orion/juego/app/datos/'+os.path.basename(f)
        if not os.path.exists(q): s.send_response(404); s.end_headers(); return
        d=open(q,'rb').read(); s.send_response(200); s.send_header('Content-Type','text/html; charset=utf-8' if q.endswith('html') else 'image/webp' if q.endswith('webp') else 'font/ttf'); s.send_header('Content-Length',str(len(d))); s.end_headers(); s.wfile.write(d)
    def log_message(s,*a): pass
sv=http.server.ThreadingHTTPServer(('127.0.0.1',8799),H); threading.Thread(target=sv.serve_forever,daemon=True).start()
async def main():
    async with async_playwright() as p:
        b=await p.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox'])
        for i,(w,h) in enumerate([(844,390),(720,340),(1180,820)]):
            c=await b.new_context(viewport={'width':w,'height':h},device_scale_factor=2 if i<2 else 1,has_touch=True,is_mobile=True); q=await c.new_page(); E=[]; q.on('pageerror',lambda e:E.append(str(e)))
            await q.goto('http://127.0.0.1:8799/'); await q.wait_for_timeout(400); await q.evaluate("entro=1;$('cx').style.visibility='hidden'")
            n=[33,7,31][i]; await q.evaluate(f"pon({{m:'pelea',j:0,n:{n},t:D.m[{n-1}].n,h:[{(n-1)*3},{(n-1)*3+1},{(n-1)*3+2}]}});est('62,48,0,40,0,1,0,1,0,0,0,1,54,70,30,4,0,34,0,0'.split(','))"); await q.wait_for_timeout(300); await q.screenshot(path=f'/tmp/v{i}_a.png')
            await q.evaluate("est('28,90,0,0,0,1,1,1,1,1,1,1,100,100,100,0,0,0,0,0'.split(','))"); await q.wait_for_timeout(300); await q.screenshot(path=f'/tmp/v{i}_b.png')
            if i==0:
                await q.evaluate("pon({m:'menu',t:'ARCANUM',s:'Elegí en la TV'})"); await q.wait_for_timeout(150); await q.screenshot(path='/tmp/v_menu.png')
                await q.evaluate("$('eng').click()"); await q.wait_for_timeout(200); await q.screenshot(path='/tmp/v_aj.png')
                await q.evaluate("pon({m:'elige',j:0,n:33,t:'Elegí tu mago',tr:1})"); await q.wait_for_timeout(300); await q.screenshot(path='/tmp/v_eli.png')
                await q.evaluate("pon({m:'elige',j:0,p:1,y:[3,40,60],t:'Tres poderes para Antifaz'})"); await q.wait_for_timeout(300); await q.screenshot(path='/tmp/v_cop.png')
                await q.evaluate("pon({m:'sello',n:33,d:5})"); await q.wait_for_timeout(200)
                await q.evaluate("(()=>{const G=D.s[33];for(const g of G.slice(0,2)){const[X,Y,s]=geo();const P=g.map(p=>[X+p[0]*s+4,Y-p[1]*s-3]);cv.onpointerdown({clientX:P[0][0],clientY:P[0][1]});for(const p of P)cv.onpointermove({clientX:p[0],clientY:p[1]});cur=null}})()"); await q.wait_for_timeout(120); await q.screenshot(path='/tmp/v_sel.png')
                await q.evaluate("$('ajl');ajus();$('aj').classList.add('si');[...document.querySelectorAll('.op button')].pop().click()"); await q.wait_for_timeout(300); await q.screenshot(path='/tmp/v_mov.png')
            print(w,h,'errores',E); await c.close()
        await b.close()
asyncio.run(main())
