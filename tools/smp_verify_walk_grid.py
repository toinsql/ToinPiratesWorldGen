"""Conservative block-grid reachability diagnostic. Does not simulate survival or approve an island."""
from collections import deque
from functools import lru_cache
import re
import sys
from smp_verify_shire import BASE, sample


def inspect(run, island, all_lots=False):
    _,_,lib,_,_,_,state=sample(run,island,"mail_tower")
    log=(BASE/("mqdk-client-"+run)/"leve/logs/latest.log").read_text("utf8",errors="replace")
    sites=re.findall(rf"SMP route {island} (\w+) x=(-?\d+) y=(\d+) z=(-?\d+) turn=([0-3])",log)
    targets={"mail_tower":{"lectern":"LECTERN","cartography_table":"TOWER"},
             "mail_cart":{"cartography_table":"CART"},"mail_quills":{"fletching_table":"WORKSHOP"},
             "grain_mill":{"spruce_door":"MILL_DOOR"},"grain_workshop":{"millstone":"MILL"},
             "grain_wheat":{"composter":"SERVICE"}}
    stops={}
    for name,cx,cy,cz,t in sites:
        if name not in targets:
            continue
        model=lib[name]
        for raw,index in zip(model["pos"],model["states"],strict=True):
            expected=str(model["palette"][index]["Name"])
            key=targets[name].get(expected.split(":")[-1])
            if not key or key in stops:
                continue
            w,_,d=map(int,model["size"])
            n=int(raw)
            u,h,v=n%w,n//(w*d),n//w%d
            for _ in range(int(t)):
                u,v,w,d=d-1-v,u,d,w
            at=int(cx)+u-w//2,int(cy)+h,int(cz)+v-d//2
            if state(*at)!=expected:
                raise ValueError((key,at,state(*at)))
            stops[key]=at
    if len(stops)!=(4 if island=="ilha_dos_correios" else 3):
        raise ValueError(stops)
    approaches={}
    if all_lots:
        if len(sites)!=9 or len({s[0] for s in sites})!=9:
            raise ValueError("Expected nine distinct lots")
        for name,cx,cy,cz,t in sites:
            model=lib[name]
            cx,cy,cz,t=map(int,(cx,cy,cz,t))
            w,_,d=map(int,model["size"])
            doors=set()
            for raw,index in zip(model["pos"],model["states"],strict=True):
                entry=model["palette"][index]
                if not str(entry["Name"]).endswith("_door") or str(entry["Properties"]["half"])!="lower":
                    continue
                n=int(raw)
                u,h,v=n%w,n//(w*d),n//w%d
                if h>2:
                    continue
                width,depth=w,d
                for _ in range(t):
                    u,v,width,depth=depth-1-v,u,depth,width
                at=cx+u-width//2,cy+h,cz+v-depth//2
                if state(*at)!=str(entry["Name"]):
                    raise ValueError((name,at,"missing door"))
                doors.add(at)
            if doors:
                approaches[name+" door"]=doors
            else:
                # Open stalls and fields need a usable edge, not a fictional doorway.
                if t%2:
                    w,d=d,w
                approaches[name+" edge"]={(cx+u-w//2,cy+h,cz+v-d//2)
                    for u in range(-1,w+1) for v in range(-1,d+1) for h in (0,1,2)
                    if (u in (-1,w)) != (v in (-1,d))}
    x,y,z=next(iter(stops.values()))
    @lru_cache(None)
    def open_cell(a,b,c):
        block=state(a,b,c)
        return block in ("minecraft:air","minecraft:cave_air","minecraft:ladder","minecraft:wheat",
                         "minecraft:short_grass","minecraft:tall_grass","minecraft:fern","minecraft:poppy",
                         "minecraft:dandelion","minecraft:cornflower","minecraft:azure_bluet","minecraft:oxeye_daisy",
                         "regions_unexplored:grass_sprouts","biomesoplenty:sprout","biomesoplenty:wildflower",
                         "biomesoplenty:tall_white_lavender","minecraft:vine") or (block or "").endswith("_door")
    @lru_cache(None)
    def supports(a,b,c):
        block=state(a,b-1,c)
        if not block:
            return False
        return state(a,b,c)=="minecraft:ladder" or block=="minecraft:ladder" or block.split(":")[1] in {
            "oak_leaves","grass_block","silt_grass_block","silt_dirt","dirt","coarse_dirt","dirt_path","polished_andesite",
            "cobblestone","mossy_cobblestone","farmland","stone","gravel","andesite","deepslate_tiles",
            "deepslate_bricks","polished_deepslate","bricks","stone_bricks","cobbled_deepslate","brown_terracotta","gray_terracotta","nether_bricks","silt_dirt"
        } or block.endswith(("_planks","_log","_wood","_stairs","_slab","_bricks","_tiles"))
    def stand(a,b,c):
        return open_cell(a,b,c) and open_cell(a,b+1,c) and supports(a,b,c)
    def near(p,q):
        return abs(p[0]-q[0])+abs(p[2]-q[2])==1 and p[1]-1<=q[1]<=p[1]+1
    starts=[(x+dx,b,z+dz) for dx,dz in [(1,0),(-1,0),(0,1),(0,-1)] for b in range(y-1,y+2) if stand(x+dx,b,z+dz)]
    if not starts:
        raise ValueError(("No adjacent start",island))
    queue=deque([(starts[0],0)])
    seen={starts[0]}
    reached={}
    access={}
    while queue and (len(reached)<len(stops) or len(access)<len(approaches)):
        p,n=queue.popleft()
        for name,points in approaches.items():
            if p in points:
                access.setdefault(name,(n,p))
        for name,q in stops.items():
            if near(p,q):
                reached.setdefault(name,(n,p))
        u,h,v=p
        ladder=state(u,h,v)=="minecraft:ladder" or state(u,h-1,v)=="minecraft:ladder"
        for dx,dz in [(1,0),(-1,0),(0,1),(0,-1)]+([(0,0)] if ladder else []):
            for dy in [0,1,-1]:
                a,b,c=u+dx,h+dy,v+dz
                if (a,b,c) in seen or abs(a-x)>95 or abs(c-z)>95 or b<y-15 or b>y+30:
                    continue
                if dy>0 and not open_cell(u,h+2,v) or dy<0 and not open_cell(a,h+1,c):
                    continue
                if stand(a,b,c):
                    seen.add((a,b,c))
                    queue.append(((a,b,c),n+1))
    print(island,"start",starts[0],"visited",len(seen),"adjacent",reached,"unconfirmed",set(stops)-set(reached))
    if all_lots:
        print("Reachable lots",len(access),access)
        missing=(set(stops)-set(reached)) | (set(approaches)-set(access))
        if missing:
            raise ValueError(("Unconfirmed access",sorted(missing)))


if __name__=="__main__":
    inspect(sys.argv[1],sys.argv[2],"--lots" in sys.argv[3:])
