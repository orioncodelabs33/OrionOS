"""Abre el mando en Chrome sin pantalla, como dos celulares, y lo conecta al juego de verdad (Banco red)."""
import asyncio,sys,os,time,subprocess
from playwright.async_api import async_playwright
async def tv(n):
    open('/tmp/pedido','w').close(); t=time.time()
    while os.path.exists('/tmp/pedido') and time.time()-t<8: await asyncio.sleep(.05)
    import cv2; cv2.imwrite(f'/tmp/tv_{n}.jpg',cv2.imread('/tmp/tv.ppm'),[1,88])
async def orden(s):
    open('/tmp/orden.t','w').write(s); os.replace('/tmp/orden.t','/tmp/orden'); t=time.time()
    while os.path.exists('/tmp/orden') and time.time()-t<4: await asyncio.sleep(.02)
async def main():
    async with async_playwright() as p:
        b=await p.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
        tam=[(844,390),(740,360)]; P=[]; E=[]
        for i,(w,h) in enumerate(tam):
            c=await b.new_context(viewport={'width':w,'height':h},device_scale_factor=2,has_touch=True,is_mobile=True); q=await c.new_page(); q.on('pageerror',lambda e:E.append(str(e))); q.on('console',lambda m:E.append(m.text) if m.type=='error' else None); P.append(q)
        a,z=P; await a.goto('http://127.0.0.1:8733/'); await a.wait_for_timeout(500); await a.tap('#ent'); await a.wait_for_timeout(300)
        async def tecla(q,i): await q.locator('.dp').nth('UDLROB'.index(i)).dispatch_event('pointerdown'); await q.wait_for_timeout(230)
        await tecla(a,'D'); await tecla(a,'D'); await tecla(a,'O'); await a.wait_for_timeout(900); await tv('unir')
        await z.goto('http://127.0.0.1:8733/'); await z.wait_for_timeout(500); await z.tap('#ent'); await z.wait_for_timeout(1200)
        for q,n in((a,32),(z,6)): await q.locator('.m').nth(n).click(); await q.wait_for_timeout(250)
        await a.screenshot(path='/tmp/m_eli.png'); await tv('elige')
        for q,n in((a,32),(z,6)): await q.locator('.m').nth(n).click(); await q.wait_for_timeout(250)
        await a.wait_for_timeout(1200); await tecla(a,'O'); await a.wait_for_timeout(1500); await tecla(a,'O'); await a.wait_for_timeout(3600)
        cdp=await a.context.new_cdp_session(a); W,H=tam[0]
        async def tt(tipo,pts): await cdp.send('Input.dispatchTouchEvent',{'type':tipo,'touchPoints':[{'x':x,'y':y,'id':k} for k,(x,y) in enumerate(pts)]})
        async def cen(i): g=await a.locator('#'+i).bounding_box(); return g['x']+g['width']/2,g['y']+g['height']/2
        async def toque(i,ms): c=await cen(i); await tt('touchStart',[c]); await a.wait_for_timeout(ms); await tt('touchEnd',[])
        async def log(t): await orden('log'); await a.wait_for_timeout(60); print('   ^',t,flush=True)
        await orden('lejos'); await log('(limpia)')
        # palanca y golpes sueltos
        s=(150,270); await tt('touchStart',[s]); await tt('touchMove',[(s[0]+50,s[1])]); await a.wait_for_timeout(500); await tt('touchEnd',[]); await orden('cerca'); await toque('gol',60); await a.wait_for_timeout(500); await log('un toque de GOLPE')
        await orden('cerca'); await toque('gol',1500); await a.wait_for_timeout(500); await log('GOLPE sostenido 1,5 s')
        for i in('h1','h2','h3','fue'):
            await a.wait_for_timeout(700); await orden('lejos'); await orden('cerca'); g=await cen('gol'); c=await cen(i); d=((c[0]-g[0])**2+(c[1]-g[1])**2)**.5; k=45/d
            await tt('touchStart',[g]); await a.wait_for_timeout(35); await tt('touchMove',[(g[0]+(c[0]-g[0])*k,g[1]+(c[1]-g[1])*k)]); await a.wait_for_timeout(60); await tt('touchEnd',[]); await a.wait_for_timeout(900); await log('deslizar de GOLPE a '+i)
        await orden('cerca'); await toque('h1',50); await a.wait_for_timeout(900); await log('tocar h1'); await toque('esq',50); await a.wait_for_timeout(600); await log('esquive'); await toque('gua',400); await a.wait_for_timeout(300); await log('guardia')
        await orden('unico'); await a.wait_for_timeout(300); await a.screenshot(path='/tmp/m_pel.png'); await orden('cerca'); u=await cen('uni'); await tt('touchStart',[u]); await a.wait_for_timeout(620); await tv('carga'); await tt('touchEnd',[]); await a.wait_for_timeout(700); await tv('remate'); await a.wait_for_timeout(2600); await log('ONE SHOT cargado 0,6 s')
        await orden('sello'); await a.wait_for_timeout(300); await toque('sel',90); await a.wait_for_timeout(500); await a.screenshot(path='/tmp/m_sel0.png'); await tv('sello')
        G=await a.evaluate('modo=="sello"?D.s[sm.n].map(q=>q.map(p=>{const[X,Y,s]=geo();return[X+p[0]*s,Y-p[1]*s]})):null'); print('trazos',None if G is None else len(G))
        if G:
            for q in G:
                await tt('touchStart',[q[0]])
                for x,y in q[1::2]+[q[-1]]: await tt('touchMove',[(x+3,y-3)])
                await tt('touchEnd',[])
            print('precision',await a.evaluate('prec().toFixed(2)'),'titulo',await a.evaluate("$('st').textContent")); print('cubierto',await a.evaluate('cober().toFixed(2)'),'fin',await a.evaluate('fin')); await a.screenshot(path='/tmp/m_sel1.png'); await a.wait_for_timeout(2300); await tv('sello2')
        await a.wait_for_timeout(2500); await log('Sello'); await tv('mundo')
        await a.locator('#pau').click(); await a.wait_for_timeout(500); await tv('pausa'); await a.screenshot(path='/tmp/m_pau.png'); print('sonido',await a.evaluate('ac?ac.state:"sin audio"'))
        print('errores',E); await b.close()
asyncio.run(main())
