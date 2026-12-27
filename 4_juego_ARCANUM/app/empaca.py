"""arma android/assets: datos, sonidos en OGG, musica, voces y videos"""
import os,glob,shutil,subprocess as sp,re,sys
A='/orion/juego/app/'; S='/orion/juego/sonido/salida/'; Z=A+'android/assets/'; shutil.rmtree(Z,ignore_errors=True); [os.makedirs(Z+d) for d in('','s','k','v')]
for f in glob.glob(A+'datos/*'): shutil.copy(f,Z)
def ogg(a,b,hz,ca,q): sp.run(['ffmpeg','-v','error','-y','-i',a,'-ac',str(ca),'-ar',str(hz),'-c:a','libvorbis','-q:a',str(q),b],check=True)
for f in sorted(glob.glob(S+'magias/*.wav')): ogg(f,Z+'s/m%d.ogg'%int(os.path.basename(f)[:2]),32000,1,4)
for f in sorted(glob.glob(S+'pelea/*.wav')): ogg(f,Z+'s/'+os.path.basename(f)[:-4]+'.ogg',32000,1,4)
MUS=('menu','cuento','pelea1','pelea2','pelea3')
for f in sorted(glob.glob(S+'juego/*.wav')):
    n=os.path.basename(f)[:-4]; ogg(f,Z+('k/' if n in MUS else 's/')+n+'.ogg',48000 if n in MUS else 32000,2 if n in MUS else 1,3.5 if n in MUS else 4)
for f in sorted(glob.glob(S+'voz/*.wav')): ogg(f,Z+'v/'+os.path.basename(f)[:-4]+'.ogg',32000,1,4)
for f in('pelicula','inicio'):
    if os.path.exists(A+'film/%s.mp4'%f): shutil.copy(A+'film/%s.mp4'%f,Z)
def mb(p): return sum(os.path.getsize(os.path.join(r,x)) for r,_,q in os.walk(p) for x in q)/1e6
print('datos %.1f MB  efectos %.2f  musica %.2f  voces %.2f  videos %.1f  total %.1f'%(sum(os.path.getsize(f) for f in glob.glob(A+'datos/*'))/1e6,mb(Z+'s'),mb(Z+'k'),mb(Z+'v'),sum(os.path.getsize(f) for f in glob.glob(Z+'*.mp4'))/1e6,mb(Z))); print(len(os.listdir(Z+'s')),'efectos',len(os.listdir(Z+'k')),'temas',len(os.listdir(Z+'v')),'voces')
pcm=0
for f in glob.glob(Z+'s/*.ogg'): d=float(sp.run(['ffprobe','-v','error','-show_entries','format=duration','-of','csv=p=0',f],capture_output=True,text=True).stdout); pcm+=d*32000*2
print('efectos ya abiertos en memoria: %.1f MB'%(pcm/1e6))
