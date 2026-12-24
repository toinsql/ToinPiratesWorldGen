"""parada.py arq.jfr [ini fim] : pilhas da Server thread por instante; mostra o que ocupou cada segundo mais cheio"""
import subprocess,sys,collections,re
J='C:/Users/toins/OneDrive/Desktop/Misc/graalvm-jdk-21.0.11+9.1/bin/jfr.exe'
p=subprocess.Popen([J,'print','--stack-depth','96','--events','jdk.ExecutionSample,jdk.NativeMethodSample',sys.argv[1]],stdout=subprocess.PIPE,text=True,encoding='utf8',errors='replace')
R=collections.defaultdict(list);t=th=st=None
for l in p.stdout:
    s=l.strip()
    if s.startswith('startTime'): t=re.search(r'(\d\d:\d\d:\d\d)',s).group(1)
    elif s.startswith('sampledThread'): th='Server thread' in s
    elif s.startswith('stackTrace'): st=[]
    elif s=='}' :
        if th and st: R[t].append(st)
        th=st=None
    elif st is not None and 'line:' in s: st.append('.'.join(s.split('(')[0].split('.')[-2:]))
for k,v in sorted(R.items(),key=lambda x:-len(x[1]))[:int(sys.argv[2]) if len(sys.argv)>2 else 4]:
    print(k,len(v)); T=collections.Counter(x for q in v for x in set(q))
    for a,b in T.most_common(60):
        if not re.search('MinecraftServer|Thread|Iterator|Pipeline|EventBus|Lambda|Abstract',a): print('  ',b,a)
