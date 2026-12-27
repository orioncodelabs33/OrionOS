"""Que hace cada hechizo en numeros (version 2.0). De aqui sale Datos.java, que usan el simulador y la TV.
H(tipo, daño, tinta, aviso, recupera, alcance, radio, velocidad, dura, cuantos, efecto, dura efecto, espera, extras) en cuadros de 1/60.
Lo propio de cada hechizo esta en Artes.java; el tipo dice de que clase es (para la IA, los gestos y el rival)."""
def H(t,d,ti,av=14,re=16,al=9.,ra=.5,ve=11.,du=60,n=1,ef='',ed=0,cd=90,x=''): return (t,d,ti,av,re,al,ra,ve,du,n,ef,ed,cd,x)
MEC={
1:[H('PROY',9,18,14,16,8,.6,7,170,cd=170),H('LINEA',12,26,20,22,6.4,1.6,ef='ALZA',ed=22,cd=170),H('ORBITA',4.5,18,10,10,9,.5,13,420,3,cd=330,x='seg')],
2:[H('PISO',9,18,18,18,8,1.15,du=16,ef='ALZA',cd=110),H('EMBISTE',10.5,26,22,24,6.5,1.1,ef='EMPUJA',ed=36,x='armadura,rompe',cd=200),H('MURO',10,16,10,12,9,1.1,12,210,ef='EMPUJA',ed=34,cd=260,x='seg,rompe')],
3:[H('LINEA',8,14,13,16,5.9,.7,ef='LENTO',ed=50,cd=70,x='bajo'),H('TELE',5,18,7,8,cd=170,ef='CIEGA',ed=100),H('ZONA',1.6,22,14,12,2.2,2.1,du=260,ef='CIEGA',ed=36,cd=330)],
4:[H('LINEA',5.5,9,7,11,5.6,.65,cd=26,x='mueve'),H('EMBISTE',9,20,9,14,8,.9,cd=190),H('INVOCA',5.5,26,14,12,12,1.1,3.3,330,1,ef='ATURDE',ed=12,cd=520)],
5:[H('PROY',6.5,12,11,13,8,.65,12,100,cd=90,x='vuelve,mueve'),H('LINEA',5,18,14,16,6.6,1.6,ef='EMPUJA',ed=62,cd=140),H('ESCUDO',0,18,9,10,2.6,2.6,du=210,cd=300)],
6:[H('PROY',6.5,14,12,15,12,.62,9,210,cd=70,x='rebota'),H('ONDA',10,22,16,20,2.9,2.9,ef='EMPUJA',ed=34,cd=130),H('ZONA',0,20,14,12,6.5,3,du=240,ef='SELLA',ed=12,cd=400)],
7:[H('TRAMPA',5,10,9,10,3,1.0,du=900,n=4,ef='QUEMA',ed=110,cd=38),H('LINEA',2.3,20,12,50,4.3,1.5,du=42,ef='QUEMA',ed=80,cd=130,x='canal'),H('TELE',8,22,10,14,2.6,2.0,ef='EMPUJA',ed=26,cd=170,x='trampa')],
8:[H('PISO',10,20,18,18,9.5,1.5,du=42,ef='QUEMA',ed=110,cd=120),H('EMBISTE',14,24,26,24,3.4,1.25,ef='TUMBA',ed=40,x='armadura',cd=140),H('ESCUDO',7,22,10,12,3.3,3.3,du=130,ef='TUMBA',ed=34,cd=330,x='seg')],
9:[H('ZONA',0,14,8,10,2,2.5,du=270,n=3,cd=150),H('EMBISTE',6,14,6,10,7,1.0,cd=130,x='atras'),H('ONDA',9,22,13,17,2.4,2.4,ef='QUEMA',ed=70,cd=150,x='humo')],
10:[H('PROY',8,14,14,16,10,.5,15,60,cd=80),H('EMBISTE',6.5,18,10,14,7,1.0,ef='EMPUJA',ed=20,cd=140),H('ESCUDO',8,16,5,18,du=42,x='contra',ef='HIELO',ed=56,cd=190)],
11:[H('AGARRA',7,16,15,20,7.6,.6,16,36,ef='ATRAE',ed=26,cd=130),H('PROY',8,24,18,20,9,1.5,7.5,86,ef='EMPUJA',ed=30,cd=190,x='ola'),H('PROY',4,20,14,16,9,.85,4.8,170,ef='ATA',ed=82,cd=230,x='sigue')],
12:[H('ZONA',0,14,12,12,6,2.9,du=240,ef='LENTO',ed=26,cd=260),H('INVOCA',9,16,10,10,9,1.2,3.7,280,1,ef='LENTO',ed=70,cd=230,x='seg'),H('TELE',4,16,4,6,2,1.1,ef='CIEGA',ed=90,cd=190,x='niebla')],
13:[H('PROY',6,16,15,16,9,.65,8.5,110,ef='ATA',ed=54,cd=130,x='sigue,piso'),H('AGARRA',12,24,17,22,5.6,.7,17,24,ef='ALZA',cd=150),H('CURA',0,26,14,14,3.6,.8,du=260,cd=480)],
14:[H('TRAMPA',4,9,9,9,3,.95,du=900,n=4,ef='ALZA',cd=50),H('ZONA',1.2,18,13,13,7,1.0,du=300,ef='VENENO',ed=80,cd=230),H('TELE',7,14,7,9,9,2.2,ef='VENENO',ed=120,cd=140,x='trampa')],
15:[H('PROY',6,15,11,14,10,.7,9.5,110,ef='ATA',ed=44,x='sigue',cd=130),H('EMBISTE',4.3,18,10,18,4.4,1.3,n=3,cd=90),H('INVOCA',3.6,24,14,12,5.5,.8,8,520,1,cd=600,x='loba,leve')],
16:[H('PISO',6,15,13,14,8,.95,du=17,ef='ATA',ed=42,cd=110),H('TELE',9,16,6,8,8,1.9,du=56,ef='ALZA',cd=150,x='seg'),H('BUFF',0,22,8,10,14,9,du=250,ef='CIEGA',ed=200,cd=420)],
17:[H('PROY',3.2,16,12,14,9,.55,5.2,190,3,'SUENO',1,x='sigue',cd=120),H('ESCUDO',7,16,7,9,du=200,x='una',cd=300),H('TRAMPA',8,18,12,12,3.4,1.2,du=700,n=2,ef='EMPUJA',ed=14,cd=150)],
18:[H('COPIA',0,0),H('COPIA',0,0),H('COPIA',0,0)],
19:[H('LINEA',9,18,20,18,11,.6,cd=90),H('PISO',5.6,24,13,16,11,1.15,du=26,n=3,cd=160),H('ONDA',5,20,12,16,4,4,ef='CIEGA',ed=60,cd=170)],
20:[H('PROY',6,13,11,13,11,.45,17,50,1,cd=60),H('TRAMPA',0,14,8,9,3.2,1.3,du=620,n=3,cd=70),H('TELE',4,11,4,6,3,1.7,cd=100,x='costado')],
21:[H('ONDA',5,14,11,14,3.7,3.7,ef='CIEGA',ed=80,cd=140),H('LINEA',2.7,24,18,62,12,.6,du=54,cd=170,x='canal'),H('INVOCA',4,20,13,12,11,.45,14,560,1,cd=520)],
22:[H('PROY',6.2,13,12,13,8.5,.55,11,150,cd=100,x='seg'),H('REBOBINA',0,32,9,10,cd=520),H('ONDA',3,24,13,12,4.2,4.2,ef='PAUSA',ed=54,cd=320)],
23:[H('PROY',5.2,10,9,12,10,.45,16,52,ef='HILO',ed=600,cd=40,x='mueve'),H('TIRON',3.3,18,12,14,12,x='hilos',ef='ATRAE',ed=24,cd=140),H('CURA',5,22,13,13,du=1,cd=420)],
24:[H('PROY',6,13,12,14,10,.6,12,76,x='dado',cd=70),H('CARTA',10,16,12,14,8,1.0,cd=110),H('BUFF',0,14,9,9,du=300,x='doble',cd=240)],
25:[H('PROY',8,13,13,15,7.5,.6,12,40,cd=90,x='seg'),H('AGARRA',9,18,14,18,5,.7,18,20,ef='ATRAE',ed=20,cd=120),H('PISO',6,20,15,16,8,1.5,du=22,ef='LENTO',ed=60,cd=190)],
26:[H('PROY',4.2,18,14,15,10,.55,3.9,300,3,x='sigue',cd=170),H('ONDA',9,20,17,20,2.6,2.6,ef='ATURDE',ed=34,cd=140),H('PROY',8,22,17,18,9,2.3,4.6,130,ef='LENTO',ed=80,cd=210,x='ola')],
27:[H('PROY',3,11,9,12,9,.4,16,44,3,x='abanico',cd=50),H('AGARRA',5,16,12,16,4.7,.75,19,18,ef='ROBA',ed=10,cd=130),H('LINEA',12,6,12,17,6.6,.8,x='sangre',cd=110)],
28:[H('PROY',10,17,18,18,7.4,.85,13,36,cd=95,x='piso'),H('PISO',4.6,20,15,16,8,.95,du=18,n=3,ef='LENTO',ed=60,cd=170),H('BUFF',5,14,13,12,9,.6,13,du=60,x='coraza',cd=80)],
29:[H('INVOCA',2.5,18,13,12,11,.45,14,600,1,cd=200),H('PROY',6.6,15,13,15,8.5,.6,13,78,x='vuelve,seg',cd=120),H('LINEA',6,18,14,15,7.2,1.1,ef='ATRAE',ed=24,cd=150)],
30:[H('ARMA',10,14,15,16,8.5,.9,cd=62),H('INVOCA',5,18,13,12,8,.8,4.6,300,2,cd=230),H('TELE',0,16,7,8,4,4,cd=180,x='limpia')],
31:[H('LINEA',11,12,13,16,3.4,1.6,x='corta',cd=52),H('ESCUDO',5,0,5,9,9,.9,du=62,x='todo,furia,seg',cd=190),H('AGARRA',5,18,14,16,6.8,.7,16,28,ef='SELLA',ed=180,cd=270)],
32:[H('PROY',9,15,14,16,10,.9,7.5,100,cd=85,x='corta'),H('PISO',8,20,14,14,9,1.6,du=24,ef='TUMBA',ed=30,cd=230),H('TELE',0,16,7,8,x='atras',cd=170)],
33:[H('PISO',9.5,14,13,14,11,1.25,du=26,ef='ALZA',cd=62),H('TRAMPA',5.5,14,10,12,9,.8,du=900,n=5,ef='ALZA',cd=95),H('TELE',5,16,5,8,9,1.0,ef='ALZA',cd=150,x='trampa')],
}
# golpe basico de cada mago: (aviso, recupera, daño, alcance, efecto, clase) y al final el golpe cargado, que rompe la guardia
# clase: 0 cuerpo a cuerpo, 1 dispara, 2 alrededor
GO=.84; GM={9:.86,10:.86,12:.85,13:.82,16:.88,22:.94,1:.92,17:.95,3:1.08,6:1.08,14:.95,2:.92,29:.92,23:1.08,26:1.08,19:1.08}
def G(*q): return list(q)
def q(a,r,d,al=1.7,e='',c=0): return (a,r,d,al,e,c)
BAS={
1:G(q(9,11,5.6,2.1,'ATRAE'),q(9,11,5.6,2.1,'ATRAE'),q(12,18,7.4,2.0,'ALZA'),q(20,22,11,2.2,'TUMBA')),
2:G(q(13,14,9.5,2.0),q(16,21,12,2.2,'EMPUJA'),q(25,24,15,2.4,'EMPUJA',2)),
3:G(q(10,11,4.6,3.0),q(10,11,4.6,3.0),q(13,17,6.4,3.1,'LENTO'),q(20,20,9.5,3.2,'ATRAE')),
4:G(q(5,7,3.2,1.65),q(5,7,3.2,1.65),q(5,7,3.2,1.65),q(5,8,3.4,1.65),q(8,14,5.6,1.8,'EMPUJA'),q(16,18,8.8,2.0,'ALZA')),
5:G(q(7,9,4.4,2.0),q(7,9,4.4,2.0),q(9,16,6,2.1,'ALZA'),q(17,19,8.8,2.5,'EMPUJA')),
6:G(q(9,11,5,2.0,'',2),q(9,11,5,2.0,'',2),q(12,17,7.2,2.2,'EMPUJA',2),q(20,21,10,2.6,'ALZA',2)),
7:G(q(8,10,4.1,4.6,'',1),q(8,10,4.1,4.6,'',1),q(11,16,5.8,4.6,'QUEMA',1),q(19,20,9,2.4,'EMPUJA',2)),
8:G(q(14,15,9.8,1.9,'QUEMA'),q(18,23,13.5,2.1,'TUMBA'),q(27,25,17,2.2,'EMPUJA')),
9:G(q(5,8,3.5,1.6),q(5,8,3.5,1.6),q(6,9,3.7,1.6),q(9,15,5.6,1.8,'LENTO'),q(16,18,8.6,1.9,'ALZA')),
10:G(q(10,12,5.8,2.6,'FRIO'),q(10,12,5.8,2.6,'FRIO'),q(13,18,8,2.7,'EMPUJA'),q(21,22,11.5,2.7,'FRIO')),
11:G(q(12,13,7.2,2.2),q(12,14,7.2,2.2),q(16,21,10,2.4,'EMPUJA'),q(23,24,13,2.6,'ALZA')),
12:G(q(8,10,4.7,1.8),q(8,10,4.7,1.8),q(10,15,6.4,2.4,'ATRAS'),q(18,19,8.8,2.0,'ALZA')),
13:G(q(11,12,6,2.6),q(11,12,6,2.6),q(14,19,8,2.7,'ATA'),q(22,22,11.5,2.8,'TUMBA')),
14:G(q(9,10,4,4.4,'ESPORA',1),q(9,10,4,4.4,'ESPORA',1),q(12,16,5.6,4.4,'ESPORA',1),q(19,20,8.6,2.3,'ALZA',2)),
15:G(q(6,7,3.6,1.7),q(6,7,3.6,1.7),q(6,8,3.6,1.7),q(8,10,4.4,1.8),q(10,17,6,2.0,'EMPUJA'),q(17,18,9.4,2.4,'TUMBA')),
16:G(q(7,9,4.4,1.8),q(7,9,4.4,1.8),q(9,15,6.2,2.6,'ATRAS'),q(17,19,9.4,2.0,'ALZA')),
17:G(q(9,11,4.2,4.2,'SUENO',1),q(9,11,4.2,4.2,'SUENO',1),q(12,17,5.8,4.2,'SUENO',1),q(20,20,8.4,2.4,'EMPUJA',2)),
18:G(q(8,10,4.8,1.8),q(8,10,4.8,1.8),q(10,17,6.4,1.9,'EMPUJA'),q(19,20,9.6,2.1,'ALZA')),
19:G(q(10,12,6,2.6),q(10,12,6,2.6),q(13,18,8.2,2.7,'ALZA'),q(22,22,12,2.8,'TUMBA')),
20:G(q(8,9,3.7,5.2,'COLOR',1),q(8,9,3.7,5.2,'COLOR',1),q(10,15,5.2,5.2,'COLOR',1),q(18,19,8.4,2.4,'EMPUJA',2)),
21:G(q(11,13,6.6,2.5),q(11,13,6.6,2.5),q(14,19,9,2.6,'CIEGA'),q(23,23,12,2.7,'EMPUJA')),
22:G(q(8,10,3.3,1.8,'ECO'),q(8,10,3.3,1.8,'ECO'),q(11,16,4.8,1.9,'ECO'),q(19,20,7.6,2.0,'LENTO')),
23:G(q(8,10,4.6,2.4,'HILO'),q(8,10,4.6,2.4,'HILO'),q(11,16,6.2,2.5,'HILO'),q(19,20,9,2.5,'ATRAE')),
24:G(q(8,9,4.3,5.4,'AZAR',1),q(8,9,4.3,5.4,'AZAR',1),q(10,15,5.8,5.4,'AZAR',1),q(18,19,9,2.0,'ALZA')),
25:G(q(11,12,6.6,2.1),q(11,12,6.6,2.1),q(14,19,9.2,2.2,'EMPUJA'),q(22,23,12,2.3,'TUMBA')),
26:G(q(12,13,7,2.1),q(12,13,7,2.1),q(16,21,9.4,2.3,'ATURDE',2),q(23,23,12.4,2.5,'ALZA',2)),
27:G(q(6,8,3.7,1.8),q(6,8,3.7,1.8),q(6,8,3.7,1.8),q(9,15,5.8,2.0,'EMPUJA'),q(16,18,8.8,2.1,'ALZA')),
28:G(q(14,15,9.6,2.1),q(18,22,13,2.2,'TUMBA'),q(26,24,16,2.5,'EMPUJA',2)),
29:G(q(10,11,5.6,1.9),q(10,11,5.6,1.9),q(13,18,8,2.0,'EMPUJA'),q(21,21,11,2.2,'ALZA')),
30:G(q(9,11,5.1,2.3),q(9,11,5.1,2.3),q(12,17,7.2,2.4,'ALZA'),q(20,21,10.4,2.6,'EMPUJA')),
31:G(q(12,14,8,2.5,'CORTA'),q(12,14,8,2.5,'CORTA'),q(17,22,12,2.7,'EMPUJA'),q(25,24,15,2.9,'TUMBA')),
32:G(q(9,11,5.2,2.1),q(9,11,5.2,2.1),q(12,17,7.2,2.2,'EMPUJA'),q(20,20,10,2.3,'TUMBA')),
33:G(q(7,9,4.4,1.9),q(7,9,4.4,1.9),q(7,9,4.4,1.9),q(11,16,6.8,2.1,'ALZA'),q(18,19,9.6,2.4,'EMPUJA')),
}
# caracter: agresor, guardia, tirador, trampero, tramposo
CAR=dict(zip(range(1,34),'guardia guardia tramposo agresor tirador tirador trampero agresor tramposo guardia guardia tramposo guardia trampero agresor tramposo trampero tramposo tirador tirador tirador tramposo tirador tirador guardia tirador agresor guardia trampero agresor agresor tramposo tirador'.split()))
FORMA=dict(zip(range(1,34),'ancla ancla filo veloz veloz eco fuego fuego etereo ancla fuego etereo ancla doble doble doble filo filo filo doble tirador lento filo eco ancla lento veloz ancla doble filo doble etereo etereo'.split()))
if __name__=='__main__':
    import sys; sys.path.insert(0,'/orion/juego/datos'); from magos import M
    T=['PROY','LINEA','PISO','EMBISTE','ONDA','ZONA','TRAMPA','TELE','ESCUDO','CURA','AGARRA','INVOCA','BUFF','REBOBINA','MURO','ORBITA','COPIA','TIRON','CARTA','ARMA']; E=['','ATRAE','TUMBA','CIEGA','EMPUJA','QUEMA','SELLA','LENTO','HIELO','ATA','VENENO','SUENO','ROBA','ATURDE','HILO','ALZA','PAUSA','FRIO','ESPORA','COLOR','ECO','AZAR','CORTA','ATRAS']
    X=['armadura','rompe','atras','vuelve','rebota','todo','humo','contra','niebla','trampa','sigue','loba','una','abanico','costado','hilos','dado','doble','coraza','sangre','limpia','corta','furia','seg','bajo','mueve','canal','ola','piso','leve']
    for n in MEC:
        for h in MEC[n]:
            assert h[0] in T and h[10] in E,(n,h); assert all(q in X for q in h[13].split(',') if q),(n,h)
    f=lambda v:('%g'%v)+'f'; o=['package arcanum;','/** Generado por datos/mecanicas.py. No editar a mano. */','public final class Datos {','    public static final int '+', '.join(f'{n}={i}' for i,n in enumerate(T))+';','    public static final int '+', '.join(f'E_{n or "NADA"}={i}' for i,n in enumerate(E))+';','    public static final int '+', '.join(f'X_{n.upper()}=1<<{i}' for i,n in enumerate(X))+';','    public static final String[] NOMBRE={"",'+','.join('"%s"'%m['nombre'] for m in M)+'};','    /** daño, velocidad, alcance, defensa, dificultad (1 a 5) */','    public static final int[][] ST={{3,3,3,3,3},'+','.join('{%s}'%','.join(map(str,m['st'])) for m in M)+'};','    /** tipo,daño,tinta,aviso,recupera,alcance,radio,velocidad,dura,cuantos,efecto,duraEfecto,espera */','    public static final float[][][] H={{},']
    for n in range(1,34): o.append('        {'+','.join('{%s}'%','.join(f(v) for v in (T.index(h[0]),*h[1:10],E.index(h[10]),h[11],h[12])) for h in MEC[n])+'},')
    o+=['    };','    /** extras de cada hechizo (bits X_) */','    public static final int[][] X={{0,0,0},'+','.join('{%s}'%','.join(str(sum(1<<X.index(q) for q in h[13].split(',') if q)) for h in MEC[n]) for n in range(1,34))+'};']
    o+=['    /** golpe basico: aviso, recupera, daño, alcance, efecto, clase (0 cuerpo, 1 dispara, 2 alrededor). El ultimo renglon es el golpe cargado */','    public static final float[][][] BAS={{{8,10,5,1.8f,0,0},{8,10,5,1.8f,0,0},{10,17,6.5f,1.9f,4,0},{19,20,9.6f,2.1f,15,0}},']
    for n in range(1,34): o.append('        {'+','.join('{%s}'%','.join(f(v) for v in (a,r,d,al,E.index(e),c)) for a,r,d,al,e,c in [(a,r,d*GO*GM.get(n,1),al,e,c) for a,r,d,al,e,c in BAS[n]])+'},')
    P=['agresor','guardia','tirador','trampero','tramposo']; F=['ancla','filo','veloz','eco','fuego','etereo','doble','tirador','lento']; o+=['    };','    public static final int C_AGRESOR=0,C_GUARDIA=1,C_TIRADOR=2,C_TRAMPERO=3,C_TRAMPOSO=4;','    public static final int[] CARACTER={0,'+','.join(str(P.index(CAR[n])) for n in range(1,34))+'};','    public static final int F_ANCLA=0,F_FILO=1,F_VELOZ=2,F_ECO=3,F_FUEGO=4,F_ETEREO=5,F_DOBLE=6,F_TIRADOR=7,F_LENTO=8;','    public static final int[] FORMA={0,'+','.join(str(F.index(FORMA[n])) for n in range(1,34))+'};','    /** ajuste fino que encontro el simulador: multiplica el daño y la vida de cada mago */','    public static final float[] AJ_D=new float[34], AJ_V=new float[34];','    static{ java.util.Arrays.fill(AJ_D,1f); java.util.Arrays.fill(AJ_V,1f); }','}']
    open('/orion/juego/nucleo/src/arcanum/Datos.java','w').write('\n'.join(o)); print('ok',len(o))
