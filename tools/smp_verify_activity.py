"""Inspect only the activity sites changed in this batch. Never certify a complete island."""
import re
import sys

SUPPORTED = {"ilha_das_mares","ilha_da_preguica","ilha_dos_peixes","ilha_dos_estaleiros_abandonados","ilha_do_guarda_chuva",
             "ilha_do_parque","ilha_dos_correios","ilha_dos_moinhos"}


def verify(run, key):
    from smp_verify_shire import BASE, sample
    from smp_verify_stations import survey
    if key not in SUPPORTED or not re.fullmatch(r"[a-z0-9_]{8}",run):
        raise ValueError((run,key))
    game=BASE/("mqdk-client-"+run)/"leve"
    log=(game/"logs/latest.log").read_text("utf8",errors="replace")
    if key=="ilha_das_mares":
        for view in ("canal","saida","luzes"):
            if not any((game/"screenshots").glob(f"*-{key}-{view}-atividade.png")):
                raise ValueError(view)
    elif not any((game/"screenshots").glob(f"*-{key}-atividade.png")):
        raise ValueError("Missing activity screenshot")
    site=re.search(rf"SMP activity site {key} x=(-?\d+) y=(\d+) z=(-?\d+)",log)
    if not site:
        raise ValueError("Missing activity site")
    x,y,z=map(int,site.groups())
    entities={}
    *_,state=sample(run,key,"mail_tower",entities)
    def at(dx,dy,dz):
        s=state(x+dx,y+dy,z+dz)
        if s is None:
            raise ValueError(("Unloaded",dx,dy,dz))
        return s
    print("Station",key,x,y,z)
    if key=="ilha_das_mares":
        _,_,lib,_,_,_,state=sample(run,key,"tide_grotto")
        # Match every occupied cell at one common rotation directly in the save.
        # The client log filters INFO messages from generation workers.
        centers={"minecraft:jack_o_lantern":"tide_oak_light",
                 "minecraft:pearlescent_froglight":"tide_reed_light",
                 "minecraft:stripped_jungle_wood":"tide_torch_light"}
        lights=[]
        for u in range(x-30,x+79):
            for v in range(z-10,z+41):
                for h in range(65,81):
                    name=centers.get(state(u,h,v))
                    if not name:
                        continue
                    model=lib[name]
                    w,_,d=map(int,model["size"])
                    cells=[(int(n)%w-w//2,int(n)//(w*d),int(n)//w%d-d//2,str(model["palette"][i]["Name"]))
                           for n,i in zip(model["pos"],model["states"],strict=True)]
                    for _ in range(4):
                        if all(state(u+dx,h-3+dy,v+dz)==block for dx,dy,dz,block in cells):
                            if state(u,h-4,v) not in {"minecraft:sand","minecraft:grass_block","minecraft:dirt"}:
                                raise ValueError("Missing foundation "+name)
                            lights.append((name,u,h-3,v))
                            break
                        cells=[(-dz,dy,dx,block) for dx,dy,dz,block in cells]
        print("Bank lights",lights)
        if sorted(k for k,*_ in lights)!=sorted(centers.values()):
            raise ValueError("Missing or repeated shoreline light")
        from collections import deque
        queue=deque([(-112,64)])
        seen=set(queue)
        while queue:
            u,v=queue.popleft()
            if u<=-157 and v<10:
                print("Boat clearance to western outlet",u,v)
                return
            for dx,dz in [(0,1),(0,-1),(1,0),(-1,0)]:
                a,b=u+dx,v+dz
                if not (-160<=a<=-92 and -22<=b<=66) or (a,b) in seen:
                    continue
                seen.add((a,b))
                if all(state(x+a+i,k,z+b+j)==("minecraft:water" if k==62 else "minecraft:air")
                       for i in range(-1,2) for j in range(-1,2) for k in range(62,66)):
                    queue.append((a,b))
        raise ValueError("No 3-wide channel")
    if key in {"ilha_dos_correios","ilha_dos_moinhos"}:
        name="mail_tower" if key=="ilha_dos_correios" else "grain_workshop"
        if not re.search(rf"SMP active station {name} entities=[1-9]",log):
            raise ValueError(("No active station",name))
        survey(run,key)
        return
    if key=="ilha_da_preguica":
        print("Dive column", [at(0,k,0) for k in range(-5,1)])
        valid=at(0,0,0)=="minecraft:grass_block" and all(at(0,i,0)=="minecraft:water" for i in range(-4,0))
        valid &= any(at(dx,-3,dz)=="minecraft:water" for dx,dz in [(1,0),(0,1),(-1,0),(0,-1)])
    elif key=="ilha_dos_peixes":
        counts=[sum(at(u,-3,v)=="minecraft:water" and at(u,-2,v)=="minecraft:air"
                    for u in range(-42,43) for v in span) for span in (range(12,52),range(52,103))]
        print("Exposed water in inner and outer fishing areas",counts)
        valid=min(counts)>0
    elif key=="ilha_dos_estaleiros_abandonados":
        ribs=[at(u,3,v) for u in [-7,7] for v in range(16,27,2)]
        print("Iron ribs",ribs)
        valid=ribs.count("minecraft:iron_bars")==12
    elif key=="ilha_do_guarda_chuva":
        def sky(u):
            return all(at(u,h,0) in {"minecraft:air","minecraft:cave_air"} for h in range(2,95))
        edges=[sum(sky(side*u) for u in range(24,43)) for side in [-1,1]]
        cover=sum(at(u,27,0) in {"minecraft:cyan_wool","minecraft:white_wool"} for u in range(1,8))
        print("Clear western/eastern approaches",edges,"roof",cover)
        valid=min(edges)>0 and cover>0
    else:
        print("Gondola",at(0,3,-3),"cache",at(0,-1,-3))
        valid=at(0,3,-3)=="minecraft:red_concrete" and at(0,-1,-3)=="minecraft:gold_block"
    if not valid:
        raise ValueError("Activity prerequisites missing in saved world")


if __name__=="__main__":
    verify(*sys.argv[1:])
