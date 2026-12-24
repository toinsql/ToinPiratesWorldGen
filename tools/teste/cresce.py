import re,sys
def rd(f):
    d={}
    for l in open(f,errors='replace'):
        m=re.match(r'\s*\d+:\s+(\d+)\s+(\d+)\s+(\S+)',l)
        if m: d[m[3]]=(int(m[1]),int(m[2]))
    return d
D=[rd(f) for f in sys.argv[1:]]
a,b=D[0],D[-1]
print('total',[round(sum(v[1] for v in d.values())/1e6) for d in D])
for k in sorted(b,key=lambda k:-(b[k][1]-a.get(k,(0,0))[1]))[:32]:
    print(' '.join(f"{d.get(k,(0,0))[1]/1e6:7.1f}" for d in D), f"{b[k][0]:>9}", k[:95])
