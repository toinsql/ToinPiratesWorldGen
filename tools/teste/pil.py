"""pil.py arquivo.pilhas <trecho no caminho> [prof] : arvore de custo a partir das pilhas. Sem trecho mostra raiz util."""
import sys,collections
f,alvo=sys.argv[1],sys.argv[2]; prof=int(sys.argv[3]) if len(sys.argv)>3 else 3; corte=float(sys.argv[4]) if len(sys.argv)>4 else .8
tot=0; T=collections.Counter()
for l in open(f,encoding='utf8'):
    n,p=l.rstrip('\n').split(' ',1); n=int(n); tot+=n; q=[x for x in p.split(';') if x]
    i=next((k for k,x in enumerate(q) if alvo in x),None)
    if i is None: continue
    q=[x for x in q[i:] if 'mixinextras$bridge' not in x and '$wrapped' not in x and 'lambda$' not in x]
    for d in range(1,min(prof,len(q))+1): T[tuple(q[:d])]+=n
def show(pre,d):
    for k,v in sorted(((k,v) for k,v in T.items() if len(k)==d and k[:d-1]==pre),key=lambda a:-a[1]):
        if v*100/tot>=corte: print('  '*(d-1)+f'{v*100/tot:.1f}% {k[-1]}'); show(k,d+1)
show((),1)
