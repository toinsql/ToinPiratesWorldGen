"""incl.py arq [min%] : custo inclusivo por metodo, sem java/minecraft puro"""
import sys,collections
f=sys.argv[1];m=float(sys.argv[2]) if len(sys.argv)>2 else 1;tot=0;T=collections.Counter()
for l in open(f,encoding='utf8'):
    c,q=l.rstrip('\n').split(' ',1);c=int(c);tot+=c
    for x in set(q.split(';')): T[x]+=c
for k,v in T.most_common(400):
    if v*100/tot<m: break
    print(f'{v*100/tot:5.1f}% {k[:110]}')
