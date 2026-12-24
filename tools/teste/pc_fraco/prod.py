"""Abre o jogo de verdade (JAR, sem Gradle) numa pasta de instalacao limpa, lendo as bibliotecas do Prism. python prod.py <pasta do jogo> <segundos> [-Dx=y ...]"""
import json,os,subprocess,sys,pathlib,time,re
P=pathlib.Path('C:/Users/toins/AppData/Roaming/PrismLauncher'); L=P/'libraries'; S=pathlib.Path(__file__).parent
import ctypes
if os.environ.get("NUCLEOS","F")!="0":
    k=ctypes.windll.kernel32; k.GetCurrentProcess.restype=ctypes.c_void_p; k.SetProcessAffinityMask.argtypes=[ctypes.c_void_p,ctypes.c_size_t]; print("afinidade",k.SetProcessAffinityMask(k.GetCurrentProcess(),int(os.environ.get("NUCLEOS","F"),16)))
game=pathlib.Path(sys.argv[1]).resolve(); limite=int(sys.argv[2]); extra=sys.argv[3:]
def caminho(n):
    ext='jar'
    if '@' in n: n,ext=n.split('@')
    g,a,v,*c=n.split(':'); return L/g.replace('.','/')/a/v/(f"{a}-{v}{'-'+c[0] if c else ''}.{ext}")
def serve(l):
    ok=not l.get('rules')
    for r in l.get('rules',[]):
        o=r.get('os',{}).get('name')
        if o is None or o=='windows': ok=r['action']=='allow'
    return ok
mc,nf,lw=(json.load(open(P/'meta'/f)) for f in ('net.minecraft/1.21.1.json','net.neoforged/21.1.268.json','org.lwjgl3/3.3.3.json'))
cp={}
for d in (lw,mc,nf):
    for l in d['libraries']:
        if serve(l):
            n=l['name']
            if 'natives' in n and 'natives-windows' not in n or n.endswith(('windows-arm64','windows-x86')): continue
            p=caminho(n); k=n.split(':'); k=(k[0],k[1],k[3] if len(k)>3 else '')
            cp[k]=p
falta=[str(p) for p in cp.values() if not p.exists()]
if falta: print('faltam',len(falta),falta[:4])
main=caminho('com.mojang:minecraft:1.21.1:client')
v={'auth_player_name':'Dev','version_name':'1.21.1','game_directory':str(game),'assets_root':str(P/'assets'),'assets_index_name':mc['assetIndex']['id'],'auth_uuid':'380df991f603344ca090369bad2a924a','auth_access_token':'0','user_type':'legacy','version_type':'release'}
args=re.sub(r'\$\{(\w+)\}',lambda m:v[m[1]].replace(' ','\0'),nf['minecraftArguments']).split(' '); args=[a.replace('\0',' ') for a in args]
java=os.environ.get('JAVA','C:/Users/toins/AppData/Roaming/PrismLauncher/java/java-runtime-delta/bin/java.exe')
f=S/'prod.args'; f.write_text('-cp "'+os.pathsep.join(str(p).replace('\\','/') for p in [*cp.values(),main])+'"\n',encoding='utf8')
cmd=[java,'-Djava.io.tmpdir=F:/Minecraft/PiratesWorldGen/tmp-60/tmp','-Xms512m','-Xmx'+os.environ.get('HEAP','5g'),os.environ.get('GC','-XX:+UseSerialGC'),*os.environ.get('CC','-XX:ReservedCodeCacheSize=512m').split(),f'-Dforgewrapper.librariesDir={L}',f"-Dforgewrapper.installer={caminho('net.neoforged:neoforge:21.1.268:installer')}",f'-Dforgewrapper.minecraft={main}',*mc['+jvmArgs'],*extra,'@'+str(f),nf['mainClass'],*args]
print(len(cp),'bibliotecas',flush=True)
livre=subprocess.run(['powershell','-NoProfile','-File',str(S/'mc_running.ps1')],capture_output=True,text=True).stdout
if 'livre' not in livre: sys.exit('ja ha um Minecraft aberto: '+livre)
env=dict(os.environ); env['PATH']=os.pathsep.join(x for x in env['PATH'].split(os.pathsep) if '<graalvm>' not in x.lower())
p=subprocess.Popen(cmd,cwd=game,stdout=open(S/'prod.log','w',encoding='utf8'),stderr=subprocess.STDOUT,env=env); print('pid',p.pid,flush=True); (S/'meus.pid').write_text(str(p.pid))
try: print('saiu',p.wait(timeout=limite))
except subprocess.TimeoutExpired: p.kill(); print('encerrado pelo tempo')
