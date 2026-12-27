import asyncio
from playwright.async_api import async_playwright
async def main():
    async with async_playwright() as p:
        b=await p.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox'])
        pg=await b.new_page(viewport={'width':1120,'height':630},device_scale_factor=1.5); await pg.goto('file:///orion/web/r3/antes.html'); await pg.wait_for_timeout(900); await pg.screenshot(path='antes.png'); await b.close()
asyncio.run(main())
