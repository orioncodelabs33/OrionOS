import asyncio
from playwright.async_api import async_playwright
async def main():
    async with async_playwright() as p:
        b=await p.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox','--use-angle=swiftshader','--enable-unsafe-swiftshader'])
        pg=await b.new_page(viewport={'width':1300,'height':900},device_scale_factor=2.2)
        await pg.goto('http://127.0.0.1:8099/temas/'); await pg.wait_for_timeout(1500)
        await pg.evaluate("""()=>{const f=document.querySelector('.tvv .fe'),h=document.querySelector('.tvv .ho'); }""")
        el=pg.locator('#tv3 .sc'); await el.scroll_into_view_if_needed(); await pg.wait_for_timeout(900)
        await el.screenshot(path='tv_inicio.png')
        for t in ('atardecer','bosque','oceano','aurora','neon'):
            try:
                await pg.click('#temas button[data-t="%s"]'%t,timeout=2500); await pg.wait_for_timeout(1300); await pg.locator('#tv3 .sc').scroll_into_view_if_needed(); await el.screenshot(path='tv_%s.png'%t)
            except Exception as e: print(t,str(e)[:90])
        print(await pg.evaluate("Array.from(document.querySelectorAll('#temas button')).map(b=>b.dataset.t)"))
        await b.close()
asyncio.run(main())
