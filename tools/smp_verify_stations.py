"""Check saved postal stops and Create transmission using the interaction predicates."""
import re
import sys
from pathlib import Path
from smp_verify_shire import BASE, sample

DIR = [(1,0),(-1,0),(0,1),(0,-1)]


def matches(state, x, y, z, names):
    offsets = [(1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1)]
    for _ in range(4):
        if all(n == "null" or state(x+dx,y+dy,z+dz) == "minecraft:"+n
               for n,(dx,dy,dz) in zip(names, offsets, strict=True)):
            return True
        offsets = [(-dz,dy,dx) for dx,dy,dz in offsets]
    return False


def survey(run, island):
    entities = {}
    mail = island == "ilha_dos_correios"
    _,_,lib,_,_,_,state = sample(run,island,"mail_tower" if mail else "grain_mill",entities)
    log = (BASE/("mqdk-client-"+run)/"leve/logs/latest.log").read_text("utf8",errors="replace")
    sites = re.findall(rf"SMP route {island} (\w+) x=(-?\d+) y=(\d+) z=(-?\d+) turn=([0-3])",log)
    code = next((Path(__file__).resolve().parents[1]/"src/main/java").rglob("SmpMailDelivery.java")).read_text("utf8")
    signatures = {k:v.lower().replace("blocks.","").replace(" ","").split(",")
                  for k,v in re.findall(r"Block\[\] (\w+)=\{([^}]+)\}",code)}
    expected = {"LECTERN":"minecraft:lectern","TOWER":"minecraft:cartography_table",
                "CART":"minecraft:cartography_table","WORKSHOP":"minecraft:fletching_table"}
    found = {}
    for name,sx,sy,sz,turn in sites:
        m=lib[name]
        for raw,index in zip(m["pos"],m["states"],strict=True):
            block=str(m["palette"][index]["Name"])
            if block not in (*expected.values(),"create:millstone","minecraft:composter"):
                continue
            w,_,d=map(int,m["size"])
            n=int(raw)
            x,y,z=n%w,n//(w*d),n//w%d
            for _ in range(int(turn)):
                x,z,w,d=d-1-z,x,d,w
            x,y,z=int(sx)+x-w//2,int(sy)+y,int(sz)+z-d//2
            if state(x,y,z)!=block:
                raise ValueError((name,block,x,y,z))
            sides=[(x+dx,y,z+dz) for dx,dz in DIR]
            if mail:
                if block=="minecraft:lectern" and str(entities.get((x,y,z),{}).get("id"))!="minecraft:lectern":
                    raise ValueError(("missing lectern entity",x,y,z))
                for key,target in expected.items():
                    if target==block and matches(state,x,y,z,signatures[key]):
                        found.setdefault(key,[]).append((name,x,y,z))
            elif block=="create:millstone":
                if str(entities.get((x,y,z),{}).get("id"))!="create:millstone":
                    raise ValueError(("missing mill entity",x,y,z))
                if state(x,y-1,z)=="create:gearbox" and any(state(a,b,c)=="create:hand_crank" and
                        state(a,b-1,c)=="create:gearbox" for a,b,c in sides):
                    found.setdefault("MILL",[]).append((name,x,y,z))
            elif block=="minecraft:composter":
                neighbors=[(state(a,b,c),state(a,b-1,c)) for a,b,c in sides]
                if sum("minecraft:farmland" in pair for pair in neighbors)>=2 and any("minecraft:water" in pair for pair in neighbors):
                    found.setdefault("SERVICE",[]).append((name,x,y,z))
    print(island,found,flush=True)
    if set(found)!=(set(expected) if mail else {"MILL","SERVICE"}) or any(len(v)!=1 for v in found.values()):
        raise ValueError("Missing or ambiguous station")


if __name__=="__main__":
    for key in ["ilha_dos_correios","ilha_dos_moinhos"]:
        survey(sys.argv[1],key)
