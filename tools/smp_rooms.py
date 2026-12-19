"""Inspect sleeping areas of imported Salmoura templates. No world edits."""
import argparse
from collections import defaultdict
from PIL import ImageDraw
from smp_structure_views import ROOT, OUT, Image, nb, np, color, render


def rooms(a):
    """Compare connected clear floor and bed positions, ignoring orientation and materials."""
    h,l,w=a.shape
    beds={str(s) for s in np.unique(a) if str(s).endswith("_bed")}
    pending=set(map(tuple,np.argwhere(np.isin(a,list(beds)))))
    while pending:
        y,z,x=min(pending)
        footprint={(z,x)}
        queue=[(z,x)]
        for u,v in queue:
            pending.discard((y,u,v))
            for r,c in ((u-1,v),(u+1,v),(u,v-1),(u,v+1)):
                if not (0<=r<l and 0<=c<w and 0<y<h-1) or (r,c) in footprint:
                    continue
                tile=a[y,r,c]
                if tile in beds or ((tile in ("air","cave_air") or tile.endswith("_carpet"))
                                    and a[y+1,r,c] in ("air","cave_air")
                                    and a[y-1,r,c] not in ("air","void","cave_air","water")):
                    footprint.add((r,c))
                    queue.append((r,c))
        z0,x0=np.min(queue,axis=0)
        z1,x1=np.max(queue,axis=0)
        plan=np.zeros((z1-z0+1,x1-x0+1),np.uint8)
        for r,c in queue:
            plan[r-z0,c-x0]=2 if a[y,r,c] in beds else 1
        signature=min((m.shape,m.tobytes()) for k in range(4) for m in
                      (np.rot90(plan,k),np.flipud(np.rot90(plan,k))))
        yield signature,(int(x),int(y),int(z)),len(queue)


def inspect(name):
    m=nb.load(ROOT/"run/config/tpirateswg/smp-structures/salmoura.nbt")[name]
    w,h,l=map(int,m["size"])
    names=[str(item["Name"]).split(":")[-1] for item in m["palette"]]
    a=np.full((h,l,w),"void",object)
    a.flat[np.asarray(m["pos"],int)]=np.array(names,object)[np.asarray(m["states"],int)]
    found=list(rooms(a))
    if not found:
        print("Sem camas identificadas.")
        return
    groups=defaultdict(list)
    out=Image.new("RGB",(896,((len(found)+1)//2)*223),"#182230")
    draw=ImageDraw.Draw(out)
    for i,(signature,(x,y,z),size) in enumerate(found):
        groups[signature].append((x,y,z))
        room=a[max(0,y-1):y+2,max(0,z-6):z+7,max(0,x-6):x+7]
        valid=~np.isin(room,["air","cave_air","void"])
        xyz=np.argwhere(valid)[:,[2,0,1]]
        rgb=np.array([(240,80,60) if s.endswith("_bed") else
                      (240,190,80) if s.endswith("_door") else color(s) for s in room[valid]],np.uint8)
        u,v=i%2*448,i//2*223
        out.paste(render(xyz,rgb),(u,v))
        draw.text((u+22,v+200),f"X {x}   Y {y}   Z {z}     {size} células    grupo {list(groups).index(signature)+1}",fill="white")
    OUT.mkdir(parents=True,exist_ok=True)
    out.save(OUT/(name+"-moradias.png"))
    for n,locations in enumerate(groups.values(),1):
        print("Grupo",n,len(locations),"ambientes",locations)


if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("model")
    inspect(parser.parse_args().model)
