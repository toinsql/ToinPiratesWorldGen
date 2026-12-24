"""jfr.py arq.jfr saida_prefixo : transforma ExecutionSample em pilhas por thread"""
import subprocess,sys,collections,re
J='C:/Users/toins/OneDrive/Desktop/Misc/graalvm-jdk-21.0.11+9.1/bin/jfr.exe'
p=subprocess.Popen([J,'print','--stack-depth','96','--events','jdk.ExecutionSample,jdk.NativeMethodSample',sys.argv[1]],stdout=subprocess.PIPE,text=True,encoding='utf8',errors='replace')
T=collections.defaultdict(collections.Counter);th=None;st=None
def fecha():
    if th and st:
        g='servidor' if 'Server thread' in th else 'gerador' if 'Worker' in th else 'outros'
        T[g][';'.join(reversed(st))]+=1
for l in p.stdout:
    s=l.strip()
    if s.startswith(('jdk.ExecutionSample','jdk.NativeMethod')): th=None;st=None
    elif s.startswith('sampledThread'): th=s
    elif s.startswith('stackTrace'): st=[]
    elif s=='}': fecha();th=None;st=None
    elif st is not None and 'line:' in s:
        m=s.split('(')[0]; x=m.split('.'); st.append('.'.join(x[-2:]))
for g,c in T.items():
    open(sys.argv[2]+'_'+g+'.pilhas','w',encoding='utf8').write('\n'.join(f'{v} {k}' for k,v in c.items())+'\n'); print(g,sum(c.values()))
