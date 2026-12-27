"""Corta la red entre el mando y el juego (como un Wi-Fi que se cae) y mide cuanto tarda en volver. Uso: ./celu.sh 95 prueba_corte.py"""
import asyncio,os,time,re
from playwright.async_api import async_playwright
CONG=False; NC=0
async def bombea(r,w):
    try:
        while True:
            d=await r.read(65536)
            while CONG: await asyncio.sleep(.01)
            if not d: break
            w.write(d); await w.drain()
    except Exception: pass
    try: w.close()
    except Exception: pass
async def cliente(r,w):
    global NC; NC+=1
    while CONG: await asyncio.sleep(.01)
    try: r2,w2=await asyncio.open_connection('127.0.0.1',8733)
    except Exception: w.close(); return
    await asyncio.gather(bombea(r,w2),bombea(r2,w))
async def orden(s):
    open('/tmp/orden.t','w').write(s); os.replace('/tmp/orden.t','/tmp/orden'); t=time.time()
    while os.path.exists('/tmp/orden') and time.time()-t<4: await asyncio.sleep(.01)
async def estado():
    n=len(re.findall('ESTADO est',open('/tmp/red.txt').read())); await orden('estado'); t=time.time()
    while time.time()-t<3:
        L=re.findall(r'ESTADO est (\d+) pausa (\w+) red (\w+) fase (\d+) sel (-?\d+) cuantos (\d+) b (-?\d+) vx (-?\d+)( mago (-?\d+),(-?\d+) m (-?\d+),(-?\d+))? pSel (\d+)',open('/tmp/red.txt').read())
        if len(L)>n: e=L[-1]; return dict(est=int(e[0]),pausa=e[1]=='true',red=e[2]=='true',fase=int(e[3]),sel=int(e[4]),n=int(e[5]),b=int(e[6]),vx=int(e[7]),mago=(e[9],e[10]),m=(e[11],e[12]))
        await asyncio.sleep(.01)
async def foto(n):
    open('/tmp/pedido','w').close(); t=time.time()
    while os.path.exists('/tmp/pedido') and time.time()-t<8: await asyncio.sleep(.03)
    import cv2; cv2.imwrite(f'/tmp/tv_{n}.jpg',cv2.imread('/tmp/tv.ppm'),[1,88])
async def main():
    global CONG; await asyncio.start_server(cliente,'127.0.0.1',8740); mal=[]
    def ver(n,c,x=''): print(('  bien ' if c else '  MAL  ')+n,x,flush=True); (None if c else mal.append(n))
    async with async_playwright() as p:
        b=await p.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--no-sandbox','--autoplay-policy=no-user-gesture-required']); P=[];E=[]
        for w,h in((844,390),(740,360)):
            c=await b.new_context(viewport={'width':w,'height':h},device_scale_factor=2,has_touch=True,is_mobile=True); q=await c.new_page(); q.on('pageerror',lambda e:E.append(str(e))); P.append(q)
        a,z=P; await a.goto('http://127.0.0.1:8740/'); await a.wait_for_timeout(700); await a.tap('#ent'); await a.wait_for_timeout(400)
        async def tecla(q,i): await q.locator('.dp').nth('UDLROB'.index(i)).dispatch_event('pointerdown'); await q.wait_for_timeout(230)
        async def vis(q): return await q.evaluate("[ok,$('cx').style.display,$('cxt').textContent,modo].join('/')")
        async def vuelve(q):
            t=time.time()
            while time.time()-t<15 and not await q.evaluate('ok'): await asyncio.sleep(.02)
            return time.time()-t
        # 1. corte en el menu: los toques viejos no tienen que mover nada despues
        e=await estado(); print('menu',e); CONG=True
        for k in 'DDDO': await tecla(a,k)
        await a.wait_for_timeout(3500); ver('el mando avisa que no encuentra la TV',(await vis(a)).startswith('0/flex'),await vis(a)); CONG=False; t=await vuelve(a); ver('vuelve solo en el menu',t<2.6,f'{t:.1f} s'); await a.wait_for_timeout(700)
        f=await estado(); ver('los toques viejos no cuentan',f['est']==e['est'] and f['sel']==e['sel'],f)
        # 2. a pelear uno contra uno
        await tecla(a,'D'); await tecla(a,'D'); await tecla(a,'O'); await a.wait_for_timeout(1200); await z.goto('http://127.0.0.1:8740/'); await z.wait_for_timeout(700); await z.tap('#ent'); await z.wait_for_timeout(1300)
        for q,n in((a,32),(z,6)): await q.locator('.m').nth(n).click(); await q.wait_for_timeout(250)
        for q,n in((a,32),(z,6)): await q.locator('.m').nth(n).click(); await q.wait_for_timeout(250)
        await a.wait_for_timeout(1200); await tecla(a,'O'); await a.wait_for_timeout(1500); await tecla(a,'O'); await a.wait_for_timeout(4500); e=await estado(); ver('estan peleando',e['est']==6 or e['n']==2,e); PEL=e['est']
        cdp=await a.context.new_cdp_session(a)
        async def tt(tipo,pts): await cdp.send('Input.dispatchTouchEvent',{'type':tipo,'touchPoints':[{'x':x,'y':y,'id':k} for k,(x,y) in enumerate(pts)]})
        s=(150,270); await tt('touchStart',[s]); await tt('touchMove',[(s[0]+50,s[1])]); await a.wait_for_timeout(400); e=await estado(); ver('camina con la palanca',abs(e['vx'])>50 or e['vx']!=0,e['vx'])
        CONG=True; await a.wait_for_timeout(700); e=await estado(); ver('sin senal deja de caminar',e['vx']==0 and not e['pausa'],e); CONG=False; await a.wait_for_timeout(500); e=await estado(); ver('corte corto (0,7 s): sigue sin pausa',not e['pausa'] and e['vx']!=0,e)
        CONG=True; await a.wait_for_timeout(3600); e=await estado(); ver('corte largo: la pelea espera',e['pausa'] and e['red'],e); await foto('corte'); await a.wait_for_timeout(2500); await tt('touchEnd',[]); CONG=False; t0=time.time(); t=await vuelve(a); t2=await vuelve(z); ver('vuelven los dos mandos',t+t2<2.6,f'{t:.1f} s y {t+t2:.1f} s')
        while time.time()-t0<8:
            e=await estado()
            if not e['pausa']: break
            await asyncio.sleep(.05)
        ver('la pelea sigue sola',not e['pausa'],f'{time.time()-t0:.1f} s desde que volvio la red'); ver('los mandos vuelven a la pelea',(await vis(a)).endswith('pelea') and (await vis(z)).endswith('pelea'),(await vis(a),await vis(z)))
        # 3. se va el segundo celular de verdad: pausa; con OK sigue y no vuelve a frenar
        await z.close(); await a.wait_for_timeout(900); e=await estado(); ver('si un celular se cierra, pausa',e['pausa'],e); await orden('O'); await a.wait_for_timeout(1500); e=await estado(); ver('con OK sigue y no frena de nuevo',not e['pausa'],e)
        # 4. largo: 20 s sin red
        await orden('volver'); await a.wait_for_timeout(900); CONG=True; await a.wait_for_timeout(20000); CONG=False; t=await vuelve(a); ver('vuelve despues de 20 s',t<2.6,f'{t:.1f} s, {NC} conexiones'); await a.wait_for_timeout(600); e=await estado(); await tecla(a,'D'); await a.wait_for_timeout(200); f=await estado(); ver('el mando maneja el menu',f['sel']==e['sel']+1,(e['sel'],f['sel']))
        print('errores de la pagina',E); print('RESULTADO','todo bien' if not mal and not E else mal); await b.close()
asyncio.run(main())
