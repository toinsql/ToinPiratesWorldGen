"""aquece.py <classes.txt do -Xlog:class+load:uptime> <segundos do inicio da entrada> <saida>: classes abertas so depois de entrar no mundo"""
import re,sys
de=float(sys.argv[2]); vistos=set(); out=[]
for l in open(sys.argv[1],encoding='utf8',errors='replace'):
    m=re.match(r'\[([\d.]+)s\]\s*(\S+) source: (.*)',l)
    if not m: continue
    t,n,f=float(m[1]),m[2],m[3]
    if t<de or n in vistos: continue
    if n.startswith(('java.','jdk.','sun.','com.sun.')) or '/0x' in n or 'Lambda' in n or '$Proxy' in n or 'LambdaForm' in n or '__Lookup__' in f or '__JVM' in f or 'MixinProxy' in n or 'FbRemoteQa' in n: continue
    vistos.add(n); out.append(n)
open(sys.argv[3],'w',encoding='utf8',newline='\n').write('\n'.join(out)+'\n'); print(len(out),'classes')
