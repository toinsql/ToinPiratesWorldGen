"""Read only completed chunks in the area covered by a disposable survey."""
import argparse
from collections import Counter
import json
import re

from smp_verify_shire import BASE, sample


def inspect(run, profile, log):
    key = profile["id"]
    entities = {}
    x,z,lib,_,chunk,_,state = sample(run,key,profile["landmark"],entities)
    sites = re.findall(rf"SMP outpost center={x},{z} piece=(\w+) pos=(-?\d+),(-?\d+),(-?\d+)", log)
    expected = profile["habitat"]["loot"]
    checked = Counter()
    caches = Counter()
    pending = Counter()
    seen = set()
    errors = []
    for name,a,h,b in sites:
        u,y,v = int(a),int(h),int(b)
        cx,cz = u//16,v//16
        if chunk(cx,cz) is None:
            pending[name] += 1
            continue
        if name not in profile["outposts"] or (cx,cz) in seen:
            errors.append(("unexpected placement",name,u,v))
        seen.add((cx,cz))
        checked[name] += 1
        model = lib[name]
        palette = [str(s["Name"]) for s in model["palette"]]
        storage = {"minecraft:barrel","minecraft:chest"}
        if not any(palette[int(i)] in storage for i in model["states"]):
            continue
        w,height,d = map(int,model["size"])
        found = [(pos,tag) for pos,tag in entities.items()
                 if pos[0]//16==cx and pos[2]//16==cz and y<=pos[1]<y+height
                 and max(abs(pos[0]-u),abs(pos[2]-v))<=max(w,d)//2
                 and tag.get("LootTable")==expected]
        if len(found)!=1:
            errors.append(("cache count",name,u,v,len(found)))
            continue
        pos,tag = found[0]
        if tag.get("id") not in storage or state(*pos)!=tag["id"] or not tag.get("LootTableSeed"):
            errors.append(("invalid storage",name,pos))
            continue
        caches[name] += 1
    print(key,"saved posts",dict(checked),"loot",dict(caches),"outside full chunks",dict(pending),
          "errors",errors[:8])
    return not errors and bool(caches)


if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("run")
    args=parser.parse_args()
    if not re.fullmatch("[a-z0-9_]{8}",args.run):
        parser.error("Use a disposable run ID")
    folder=BASE/("mqdk-client-"+args.run)
    log=(folder/"leve/logs/latest.log").read_text("utf8",errors="replace")
    profiles=json.loads((folder/"salmoura.json").read_text("utf8"))
    results=[inspect(args.run,p,log) for p in profiles if p.get("habitat") and "SMP island "+p["id"]+" " in log]
    if not results or not all(results):
        raise SystemExit("Incomplete evidence of habitat loot")
