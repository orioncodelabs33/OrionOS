"""maltrata el servidor de los mandos: cientos de conexiones, basura, cortes a mitad, y al final tiene que seguir atendiendo"""
import socket,os,base64,time,random,threading
H=('127.0.0.1',8733)
def con(t=2): s=socket.create_connection(H,t); s.settimeout(t); return s
def ws():
    s=con(); s.sendall(b'GET /ws HTTP/1.1\r\nHost: x\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Key: '+base64.b64encode(os.urandom(16))+b'\r\nSec-WebSocket-Version: 13\r\n\r\n'); d=b''
    while b'\r\n\r\n' not in d: d+=s.recv(1000)
    return s
def man(s,t):
    b=t.encode(); k=os.urandom(4); s.sendall(bytes([0x81,0x80|len(b)])+k+bytes(c^k[i&3] for i,c in enumerate(b)))
def ok():
    t=time.time(); s=con(); s.sendall(b'GET /h HTTP/1.1\r\n\r\n'); r=s.recv(100); s.close(); return r.startswith(b'HTTP/1.1 204'),round((time.time()-t)*1000,1)
print('sano',ok())
A=[]
for i in range(300):
    try: A.append(con())
    except Exception as e: print('no entra',i,e); break
def espera():
    t=time.time()
    while time.time()-t<20:
        try:
            if ok()[0]: return 'vuelve a atender a los %.1f s'%(time.time()-t)
        except Exception: pass
        time.sleep(.2)
    return 'NO ATIENDE'
print('300 conexiones mudas abiertas (entran 60):',espera())
for s in A: s.close()
for i in range(400):
    s=con(); s.sendall(os.urandom(random.randint(1,3000))); s.close()
print('basura:',ok())
for i in range(120):
    s=ws(); man(s,'hola|z%d'%(i%2)); man(s,'h'); man(s,'p|a|b|c'); man(s,'n|'); man(s,'e|x'); man(s,'c|1'); man(s,'q'*100); (s.sendall(b'\x81\xfe') if i%3 else None); s.close()
print('mandos que entran y se van mal:',ok())
# mismo celular que vuelve a entrar mientras la conexion vieja sigue abierta: la vieja no tiene que sacar a la nueva
s1=ws(); man(s1,'hola|yo'); time.sleep(.2); s2=ws(); man(s2,'hola|yo'); time.sleep(.3); s1.close(); time.sleep(.3); man(s2,'h'); time.sleep(.2); d=s2.recv(4000); print('la nueva sigue viva:',b'\x81\x01h' in d)
T=[time.time()]; n=0
for i in range(60): man(s2,'h'); d=s2.recv(500); n+=b'h' in d; time.sleep(.01)
print('latidos contestados',n,'de 60'); s2.close(); print('final',ok())
