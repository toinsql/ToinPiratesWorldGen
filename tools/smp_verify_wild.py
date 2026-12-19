"""Check actual saved blocks in a disposable Salmoura run, without starting Minecraft."""
import argparse
from collections import Counter
import re
import numpy as np
from smp_verify_shire import BASE, sample


def inspect(run, island, key, floor):
    x,z,_,model,chunk,blocks,state=sample(run,island,key)
    log=(BASE/("mqdk-client-"+run)/"leve/logs/latest.log").read_text("utf8",errors="replace")
    terrace=re.search(rf"SMP coastal terrace {re.escape(island)} x=(-?\d+) z=(-?\d+)",log)
    if terrace:
        x,z=map(int,terrace.groups())
    elif key == "reeds":
        # The tower shifts with the seed. Its table lies three blocks east of center.
        candidates=[]
        for dx in range(-30,31):
            for dz in range(-30,31):
                a,b=x//16+dx,z//16+dz
                section=blocks(a,4,b)
                if section is None:
                    continue
                for idx in np.flatnonzero(section[256:512]=="minecraft:crafting_table"):
                    u,v=a*16+int(idx)%16-3,b*16+int(idx)//16
                    if state(u+3,64,v)=="minecraft:mangrove_planks" or any(
                            state(u+i,64,v)=="minecraft:mangrove_log" for i in range(-5,6)):
                        candidates.append((u,v))
        if len(candidates)!=1:
            raise ValueError(f"Cannot identify a single tower {candidates}")
        x,z=candidates[0]
    w,_,d=map(int,model["size"])
    palette=[str(t["Name"]) for t in model["palette"]]
    mismatches=Counter()
    checked=0
    for pos,index in zip(model["pos"],model["states"]):
        n=int(pos)
        dx,y,dz=n%w-w//2,n//(w*d),n//w%d-d//2
        name=palette[int(index)]
        if key=="reeds" and (y==0 or y==1 and name!="minecraft:mangrove_log"):
            continue
        actual=state(x+dx,floor+y,z+dz)
        checked+=1
        if actual!=name:
            mismatches[name,actual]+=1
    print(island,x,z,checked,"mismatches",mismatches.most_common(15))
    if key=="reeds":
        water=Counter(state(x+a,62,z+b) for a in range(-6,6) for b in range(-5,6))
        print("Under deck at Y62",water)
        if water["minecraft:water"]<100 or water["minecraft:mangrove_log"]!=8:
            return False
    return not mismatches


if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("run")
    run=parser.parse_args().run
    passed=True
    for entry in [("ilha_do_mangue","reeds",61),("ilha_das_estacoes","picnic",80),("ilha_do_farol","beacon",80)]:
        try:
            passed &= inspect(run,*entry)
        except ValueError as error:
            print(entry[0],error)
            passed=False
    if not passed:
        raise SystemExit("Incomplete wild landmarks")
