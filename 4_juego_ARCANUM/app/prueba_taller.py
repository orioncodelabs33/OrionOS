"""El taller desde el celular: Chrome sin pantalla contra el juego de verdad (Banco red)."""
import asyncio,os,time,subprocess,cv2
from playwright.async_api import async_playwright
async def tv(n):
    open('/tmp/pedido','w').close(); t=time.time()
    while os.path.exists('/tmp/pedido') and time.time()-t<8: await asyncio.sleep(.05)
    cv2.imwrite(f'/tmp/tt_{n}.png',cv2.resize(cv2.imread('/tmp/tv.ppm'),(844,475),interpolation=cv2.INTER_AREA))
async def main():
    async with async_playwright() as p:
        b=await p.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox']); E=[]
        c=await b.new_context(viewport={'width':844,'height':390},device_scale_factor=1.5,has_touch=True,is_mobile=True); a=await c.new_page(); a.on('pageerror',lambda e:E.append(str(e))); a.on('console',lambda m:E.append(m.text) if m.type=='error' else None)
        await a.goto('http://127.0.0.1:8733/'); await a.wait_for_timeout(500); await a.tap('#ent'); await a.wait_for_timeout(400)
        async def toca(txt,n=1):
            for _ in range(n): await a.locator('.dp').nth({'▲':0,'▼':1,'◀':2,'▶':3,'OK':4,'Volver':5}[txt]).dispatch_event('pointerdown'); await a.wait_for_timeout(120)
        await toca('▼',7); await toca('OK'); await a.wait_for_timeout(1500); await a.screenshot(path='/tmp/tm_0.png'); await tv(0)
        F=a.locator('#lis .fi')
        async def fle(fila,der,n=1):
            q=a.locator('#lis .fi',has_text=fila).locator('u').nth(1 if der else 0)
            for _ in range(n): await q.dispatch_event('pointerdown'); await a.wait_for_timeout(40); await q.dispatch_event('pointerup'); await a.wait_for_timeout(110)
        await fle('Cabeza',1,3); await fle('Ropa',1,2); await fle('En las manos',0,2); await a.locator('#lis .co_').nth(0).locator('span').nth(8).click(); await a.locator('#lis .co_').nth(1).locator('span').nth(3).click(); await a.wait_for_timeout(600); await a.tap('#nomb'); await a.fill('#nomb','ñandú del sur'); await a.keyboard.press('Enter'); await a.wait_for_timeout(700); await a.screenshot(path='/tmp/tm_1.png'); await tv(1)
        await a.click('#cma'); await a.wait_for_timeout(1300); 
        for i in (3,44,70): await a.locator('#gri .m').nth(i).click(); await a.wait_for_timeout(150)
        await a.wait_for_timeout(300); await a.screenshot(path='/tmp/tm_2.png'); await tv(2); await a.locator('#elige .bt',has_text='Listo').click(); await a.wait_for_timeout(1500)
        await a.locator('#crear .bt',has_text='Guardar').click(); await a.wait_for_timeout(1500); await a.screenshot(path='/tmp/tm_3.png'); await tv(3)
        await a.locator('#galm div').first.click(); await a.wait_for_timeout(300); await a.click('#caz'); await a.wait_for_timeout(700); await a.locator('#crear .bt',has_text='Guardar').click(); await a.wait_for_timeout(1500); await a.screenshot(path='/tmp/tm_4.png'); await tv(4)
        print('propios en pantalla',await a.locator('#galm div').all_inner_texts())
        await a.click('#cpr'); await a.wait_for_timeout(9500); await a.screenshot(path='/tmp/tm_5.png'); await tv(5)
        await a.click('#pau'); await a.wait_for_timeout(300); await toca('▼',2); await toca('OK'); await a.wait_for_timeout(1200); await toca('▼',1); await toca('OK'); await a.wait_for_timeout(1300); await a.locator('#gri .m').nth(33).click(); await a.wait_for_timeout(900); await a.evaluate("document.getElementById('gri').scrollTop=9999"); await a.wait_for_timeout(300); await a.screenshot(path='/tmp/tm_6.png'); await tv(6)
        print('errores',E); await b.close()
asyncio.run(main())
