# separa "float a=..,b=a*2;" en declaraciones sueltas (ISPC no deja usar a en la misma linea)
import re,sys
TY=re.compile(r'(?:(?:const|static|uniform|varying)\s+)*(?:float|int64|int8|int|u32|u8|bool|V3|C4|Sup)\s+(?=[A-Za-z_]\w*\s*(?:=|,|;|\[))')
def pre(s):
    s=re.sub(r'//[^\n]*','',s); o=[]; i=0; n=len(s); ini=True; par=0
    while i<n:
        if ini and par==0:
            m=TY.match(s,i)
            if m:
                j=m.end(); d=0; cor=[j]; ok=False
                while j<n:
                    c=s[j]
                    if c in '([{': d+=1
                    elif c in ')]}': d-=1
                    elif c==',' and d==0: cor.append(j+1)
                    elif c==';' and d==0: ok=True; break
                    j+=1
                if ok and len(cor)>1:
                    t=m.group(0); cor.append(j+1); o.append(' '.join(t+s[a:b-1].strip()+';' for a,b in zip(cor,cor[1:]))); i=j+1; ini=True; continue
        c=s[i]; o.append(c)
        if c=='(' : par+=1
        elif c==')': par-=1
        if c in ';{}' or (c==')' ): ini=True
        elif not c.isspace(): ini=False
        i+=1
    return ''.join(o)
if __name__=='__main__': open(sys.argv[2],'w').write(pre(open(sys.argv[1]).read()))
