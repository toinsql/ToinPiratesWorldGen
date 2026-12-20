from smp_verify_shire import sample,BASE,nb
from collections import Counter
import numpy as np
import json,sys
import ilha_dos_palhacos as clown
run=sys.argv[1]
root=BASE/('mqdk-client-'+run)
def rotate(x,z,t):
    for _ in range(t):
        x,z=-z,x
    return x,z
def check(k):
    cx,cz,_,_,chunk,blocks,state=sample(run,k,'apiary')
    cells=[]
    if k=='baratie':
        m=nb.load(root/'leve/config/tpirateswg/smp-structures/baratie.nbt')['baratie']
        w,h,l=map(int,m['size'])
        for raw,index in zip(m['pos'],m['states'],strict=True):
            raw=int(raw)
            cells.append((raw%w-w//2,raw//(w*l),raw//w%l-l//2,str(m['palette'][index]['Name'])))
        anchors=[(cx+x,55,cz+z,t) for x in range(-21,22) for z in range(-21,22) for t in range(4)]
    else:
        clown.arena()
        clown.facade()
        clown.obstacles()
        if clown.encoded()!=clown.RESOURCE.read_bytes():
            raise ValueError('arena mismatch')
        cells=[(u,y,v,'minecraft:'+s.split(';')[0].removeprefix('minecraft:')) for (u,y,v),s in clown.blocks.items()]
        anchors=[]
        for x in range(cx//16-43,cx//16+44):
            for z in range(cz//16-43,cz//16+44):
                for y,section in (chunk(x,z) or {}).items():
                    if not any(b['Name']=='minecraft:fletching_table' for b in section['palette']):
                        continue
                    for i in np.where(blocks(x,y,z)=='minecraft:fletching_table')[0]:
                        for t in range(4):
                            dx,dz=rotate(28,-6,t)
                            anchors.append((x*16+int(i%16)-dx,y*16+int(i//256)-1,z*16+int(i//16%16)-dz,t))
    def actual(p,cell):
        x,y,z,t=p
        u,dy,v,block=cell
        dx,dz=rotate(u,v,t)
        return state(x+dx,y+dy,z+dz)
    if not anchors:
        raise ValueError('no saved anchor')
    probes=cells[::max(1,len(cells)//45)]
    best=max(anchors,key=lambda p:sum(actual(p,c)==c[-1] for c in probes))
    errors=Counter()
    for cell in cells:
        b=actual(best,cell)
        if b!=cell[-1]:
            errors[(cell[-1],b)]+=1
    print(k,best,len(cells),sum(errors.values()),errors.most_common(5))
    (root/'evidence'/(k+'-integridade.json')).write_text(json.dumps(dict(origin=best,cells=len(cells),mismatches=sum(errors.values()),details=errors.most_common()),indent=2))
    return not errors
if __name__=='__main__':
    results=[check(k) for k in sys.argv[2:]]
    sys.exit(0 if all(results) else 1)
