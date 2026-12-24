import hashlib,pathlib,re,shutil,sys,datetime
I=pathlib.Path('C:/Users/toins/AppData/Roaming/PrismLauncher/instances/pirata aiai novo'); M=I/'minecraft'
W=pathlib.Path('F:/Minecraft/PiratesWorldGen'); B=W/'release/instancia-antes-2412'; B.mkdir(parents=True,exist_ok=True)
h=lambda p: hashlib.sha256(p.read_bytes()).hexdigest()
def eol(b): return '\r\n' if b'\r\n' in b else '\n'
arq={M/'mods/tpirateswg-2.0.0.jar':W/'principal-ceu-inferno/build/libs/tpirateswg-2.0.0.jar',M/'mods/spmovesets-2.1-neoforge-1.21.1.jar':W/'spmovesets-port/build/spmovesets-2.1-neoforge-1.21.1.jar'}
cfg=I/'instance.cfg'; q=M/'config/quark-common.toml'; s=M/'config/spark/config.json'
for p in [*arq,cfg,q,s]:
    d=B/p.name if p!=s else B/'spark-config.json'
    if not d.exists(): shutil.copy2(p,d)
    assert d.stat().st_size>0
for d,o in arq.items():
    shutil.copy2(o,d); assert h(o)==h(d); print('ok',d.name,d.stat().st_size,h(d)[:16])
t=q.read_text(encoding='utf8'); n,c=re.subn(r'("Shift Right" = )0\b',r'\g<1>62',t); assert c<=1; q.write_text(n,encoding='utf8',newline=eol(q.read_bytes())); print('quark',c)
t=s.read_text(encoding='utf8'); s.write_text(t.replace('"backgroundProfiler": true','"backgroundProfiler": false'),encoding='utf8',newline=eol(s.read_bytes()))
jvm=re.search(r'^JvmArgs=.*$',(W/'FLOODBORN/instancia/instance.cfg').read_text(encoding='utf8'),re.M)[0]
t=cfg.read_text(encoding='utf8')
def put(k,v):
    global t
    if re.search(rf'^{k}=.*$',t,re.M): t=re.sub(rf'^{k}=.*$',lambda m:f'{k}={v}',t,count=1,flags=re.M)
    else: t=t.replace('[General]\n',f'[General]\n{k}={v}\n',1)
put('OverrideMemory','true'); put('MaxMemAlloc','6000'); put('OverrideJavaArgs','true'); put('JvmArgs',jvm.split('=',1)[1])
cfg.write_text(t,encoding='utf8',newline=eol(cfg.read_bytes())); print([l for l in t.splitlines() if re.match('Override(Memory|JavaArgs)|MaxMem|Jvm',l)])
