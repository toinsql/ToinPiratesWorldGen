import gzip,struct,sys
def rd(b):
    p=[0]
    def g(f):
        n=struct.calcsize('>'+f); v=struct.unpack_from('>'+f,b,p[0])[0]; p[0]+=n; return v
    def st(): n=g('H'); s=b[p[0]:p[0]+n]; p[0]+=n; return s.decode('utf8','replace')
    def pay(t):
        if t in(1,2,3,4,5,6): return g('bhiqfd'[t-1])
        if t==7: n=g('i'); p[0]+=n; return n
        if t==8: return st()
        if t==9: e=g('b'); n=g('i'); return [pay(e) for _ in range(n)]
        if t==10:
            o={}
            while True:
                e=g('b')
                if e==0: return o
                k=st(); o[k]=pay(e)
        if t==11: n=g('i'); p[0]+=4*n; return n
        if t==12: n=g('i'); p[0]+=8*n; return n
    t=g('b'); st(); return pay(t),p[0]==len(b)
for f in sys.argv[1:]:
    o,fim=rd(gzip.open(f).read()); d=o.get('Data',o); q=d.get('Player',d)
    print(f.split('/')[-1],'inteiro' if fim else 'SOBRA','| hora',d.get('Time'),'dia',d.get('DayTime'),'| Pos',[round(x,1) for x in q.get('Pos',[])],'modo',q.get('playerGameType'))
