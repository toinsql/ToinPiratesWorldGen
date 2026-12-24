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
L=[q for k,v in R.items() if k>=sys.argv[2] for q in v]; print(len(L)); T=collections.Counter(x for q in L for x in set(q))
for a,b in T.most_common(150):
    print(round(b*100/len(L),1),a)
