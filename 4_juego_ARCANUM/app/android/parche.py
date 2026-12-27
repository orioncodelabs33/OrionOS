#!/usr/bin/env python3
"""parche.py viejo.apk nuevo.apk salida.parche : arma el nuevo copiando del viejo las entradas iguales (la PC ya tiene el viejo).
formato: 'ORP1', int32 n, n x (int64 desde (-1 = literal), int64 largo), literales seguidos"""
import sys,zipfile,struct,hashlib
def ent(f):
    b=open(f,'rb').read(); d={}
    for i in zipfile.ZipFile(f).infolist():
        nl,el=struct.unpack('<HH',b[i.header_offset+26:i.header_offset+30]); p=i.header_offset+30+nl+el; d[i.filename]=(p,i.compress_size,i.CRC,i.compress_type)
    return b,d
va,vd=ent(sys.argv[1]); nb,nd=ent(sys.argv[2]); ops=[]; lit=bytearray(); pos=0
def literal(a,b):
    if b>a:
        if ops and ops[-1][0]==-1: ops[-1][1]+=b-a
        else: ops.append([-1,b-a])
        lit.extend(nb[a:b])
for n,(p,c,crc,t) in sorted(nd.items(),key=lambda x:x[1][0]):
    o=vd.get(n)
    if o and o[1:]==(c,crc,t) and c>64 and va[o[0]:o[0]+c]==nb[p:p+c]: literal(pos,p); ops.append([o[0],c]); pos=p+c
literal(pos,len(nb))
with open(sys.argv[3],'wb') as f:
    f.write(b'ORP1'+struct.pack('<i',len(ops)))
    for a,b in ops: f.write(struct.pack('<qq',a,b))
    f.write(lit)
# prueba
r=bytearray(); k=0
for a,b in ops:
    if a<0: r+=lit[k:k+b]; k+=b
    else: r+=va[a:a+b]
assert bytes(r)==nb; print(len(ops),'partes, literal',len(lit),'sha',hashlib.sha256(nb).hexdigest())
