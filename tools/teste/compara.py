"""compara.py mundoA mundoB [amostra] [x0 z0 x1 z1 em chunks] : compara blocos dos chunks prontos nos dois mundos"""
import sys,os,zlib,struct,random,collections,glob
def nbt(b):
    p=0
    def S():
        nonlocal p; n=struct.unpack_from('>H',b,p)[0]; s=b[p+2:p+2+n].decode('utf8','replace'); p+=2+n; return s
    def V(t):
        nonlocal p
        if t in F: f,n=F[t]; v=struct.unpack_from(f,b,p)[0]; p+=n; return v
        if t==8: return S()
        if t in(7,11,12):
            n=struct.unpack_from('>i',b,p)[0]; k={7:1,11:4,12:8}[t]; v=b[p+4:p+4+n*k]; p+=4+n*k
            return v if t==7 else struct.unpack('>%d%s'%(n,'i' if t==11 else 'q'),v)
        if t==9:
            e=b[p]; n=struct.unpack_from('>i',b,p+1)[0]; p+=5; return [V(e) for _ in range(n)]
        d={}
        while True:
            e=b[p]; p+=1
            if e==0: return d
            k=S(); d[k]=V(e)
    F={1:('>b',1),2:('>h',2),3:('>i',4),4:('>q',8),5:('>f',4),6:('>d',8)}
    p=3; return V(10)
class R:
    def __init__(s,w): s.w=w; s.f={}
    def get(s,x,z):
        k=(x>>5,z>>5)
        if k not in s.f:
            q=f'{s.w}/region/r.{k[0]}.{k[1]}.mca'; s.f[k]=open(q,'rb').read() if os.path.exists(q) else b''
        b=s.f[k]; i=4*((x&31)+(z&31)*32)
        if len(b)<8192: return None
        o=int.from_bytes(b[i:i+3],'big')*4096
        if not o: return None
        n=int.from_bytes(b[o:o+4],'big'); 
        return nbt(zlib.decompress(b[o+5:o+4+n]))
def blocos(c):
    out={}
    for s in c['sections']:
        bs=s.get('block_states'); 
        if not bs: continue
        pal=[q['Name'] for q in bs['palette']]
        if 'data' not in bs: out[s['Y']]=[pal[0]]*4096; continue
        n=max(4,(len(pal)-1).bit_length()); per=64//n; m=(1<<n)-1; L=[]
        for v in bs['data']:
            v&=0xffffffffffffffff
            for _ in range(per): L.append(pal[v&m] if (v&m)<len(pal) else '?'); v>>=n
        out[s['Y']]=L[:4096]
    return out
A,B=R(sys.argv[1]),R(sys.argv[2]); N=int(sys.argv[3]) if len(sys.argv)>3 else 60
ks=[]
for f in glob.glob(sys.argv[1]+'/region/*.mca'):
    q=os.path.basename(f).split('.'); 
    if os.path.exists(sys.argv[2]+'/region/'+os.path.basename(f)): ks+=[(int(q[1])*32+i,int(q[2])*32+j) for i in range(32) for j in range(32)]
random.seed(1); random.shuffle(ks); n=ig=dif=tot=0; D=collections.Counter()
for x,z in ks:
    if n>=N: break
    a=A.get(x,z); b=B.get(x,z)
    if not a or not b or a.get('Status')!='minecraft:full' or b.get('Status')!='minecraft:full': continue
    n+=1; a=blocos(a); b=blocos(b); d=0
    for y in a:
        if a[y]!=b.get(y):
            for i,(p,q) in enumerate(zip(a[y],b.get(y,['falta']*4096))):
                if p!=q: d+=1; D[(p,q)]+=1
        tot+=4096
    ig+=d==0; dif+=d
print(f'{n} chunks, {ig} identicos, {dif} blocos diferentes de {tot} ({dif*100/max(1,tot):.4f}%)')
for k,v in D.most_common(12): print(v,*k)
