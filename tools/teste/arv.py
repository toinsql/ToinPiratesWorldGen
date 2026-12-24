"""arv.py pilhas raiz prof min% : arvore a partir de um metodo"""
import sys,collections
f,r,pf,m=sys.argv[1],sys.argv[2],int(sys.argv[3]),float(sys.argv[4]);L=[];tot=0
for l in open(f,encoding='utf8'):
    c,q=l.rstrip('\n').split(' ',1);q=q.split(';');c=int(c)
    if 'Minecraft.runTick' in q: tot+=c
    for i,x in enumerate(q):
        if x==r: L.append((c,q[i:]));break
def rec(L,d,ind):
    G=collections.defaultdict(list)
    for c,q in L:
        if len(q)>1:G[q[1]].append((c,q[1:]))
    for k,v in sorted(G.items(),key=lambda x:-sum(c for c,_ in x[1])):
        s=sum(c for c,_ in v)*100/tot
        if s<m:continue
        if len(G)==1 and d<200: rec(v,d,ind); print if 0 else None; 
        else:
            print('  '*ind+f'{s:.1f} {k}'); 
            if d>0: rec(v,d-1,ind+1)
print(tot,sum(c for c,_ in L)*100/tot);rec(L,pf,0)
