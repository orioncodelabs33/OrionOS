"""Reloj de la pelicula: en que segundo empieza y termina cada frase ya compactada."""
import numpy as np
ORI=[(0.02,1.44),(1.98,3.64),(4.64,7.82),(9.22,10.76),(12.06,12.90),(13.60,15.52),(16.44,17.52),(18.84,21.52),(22.62,24.34),(25.22,26.86),(27.80,29.12),(30.24,31.04),(31.66,32.48),(33.22,33.78),(34.74,35.28),(36.22,36.90),(37.82,38.54),(40.30,41.72),(42.40,43.24),(43.70,44.58),(45.38,47.56),(48.78,51.10),(51.96,52.62),(53.66,55.10),(55.94,58.80),(59.66,61.30),(62.42,65.90),(66.96,68.90),(69.64,71.78),(72.76,74.64),(75.46,80.40),(81.24,81.82),(82.82,83.74),(84.68,88.38),(89.74,90.38),(91.32,92.64),(93.64,96.52),(97.46,99.10),(99.52,101.10),(101.94,102.72),(103.68,104.48),(105.62,107.86),(108.70,110.84),(111.78,112.50),(113.46,114.86),(115.66,117.92),(118.88,119.50),(120.06,121.40),(121.94,123.10),(123.92,125.54),(126.40,127.62),(128.22,130.46),(131.64,132.88)]
PAUSA=[.30,.75,.80,.50,.25,.45,.80,.45,.50,.32,.32,.26,.26,.30,.26,.26,.75,.26,.22,.42,.75,.38,.50,.38,.35,.85,.45,.28,.55,.42,.42,.45,.85,.50,.40,.95,.42,.30,.38,.38,.80,.36,.45,.42,.75,.42,.26,.26,.75,.38,.38,.95]
NOM='antes hoja mano kaelum pluma mundo nexaria trazos32 magia tierra brasa savia sombra alba hora hueso forja vivian sinpeso sinsombra caer primero tacho sintinta antiguo esperando anios chocaban rasgaba coserla torneo llamo arcanum noche yla partio plano torres cuerpos miedo profundidad volvio siempre estavez conto33 entrado yalgo fondo borrar magos33 unapluma sinpapel elige'.split()
INI=2.6; T={}; t=INI
for k,(a,b) in enumerate(ORI): T[NOM[k]]=(round(t,3),round(t+b-a,3)); t+=b-a+(PAUSA[k] if k<len(PAUSA) else 0)
FIN_VOZ=t; DUR=118.0
CORR=dict(arcanum=.47,partio=.36,cuerpos=.25,miedo=.12,profundidad=.06) # la palabra cae justo despues del golpe
TV={n:(a+CORR.get(n,0),b+CORR.get(n,0)) for n,(a,b) in T.items()}
def S(n): return T[n][0]
def E(n): return T[n][1]
if __name__=='__main__':
    print(len(ORI),len(PAUSA),len(NOM)); print(' '.join('%s %.2f-%.2f'%(n,*T[n]) for n in NOM)); print('fin voz',FIN_VOZ)
