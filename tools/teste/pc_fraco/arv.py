import sys,collections
# arv.py arquivo raiz minimo% profundidade
f,raiz,mi,pr=sys.argv[1],sys.argv[2],float(sys.argv[3]),int(sys.argv[4])
T=0; C=collections.Counter()
for l in open(f,encoding='utf-8',errors='replace'):
    n,_,s=l.rstrip().partition(' ')
    if not n.isdigit(): continue
    n=int(n); T+=n; p=s.split(';')
    try: i=next(k for k,x in enumerate(p) if x.endswith(raiz))
    except StopIteration: continue
    q=[]
    for x in p[i:]:
        if any(y in x for y in('mixinextras$bridge','lambda$','wrapMethod','$mixinextras$wrapped')) or not x: continue
        if q and q[-1]==x: continue
        q.append(x)
    for k in range(1,min(pr,len(q))+1): C[tuple(q[:k])]+=n
def show(pre,d):
    ch=sorted(((k,v) for k,v in C.items() if len(k)==len(pre)+1 and k[:len(pre)]==pre),key=lambda a:-a[1])
    for k,v in ch:
        if v*100/T<mi: continue
        # comprime cadeia unica
        c=k
        while True:
            nx=[(a,b) for a,b in C.items() if len(a)==len(c)+1 and a[:len(c)]==c]
            if len(nx)==1 and nx[0][1]>=v*.97: c=nx[0][0]
            else: break
        print('%5.1f%% %s%s'%(v*100/T,'  '*d,' > '.join((k[-1],)+((c[-1],) if c!=k else ()))))
        show(c,d+1)
show((),0)
