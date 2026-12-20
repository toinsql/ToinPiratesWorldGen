"""Read-only inspection of completed disposable Pequeninos client samples (Java 1.21.1)."""
import argparse
import io
import re
import sys
import zlib
from collections import Counter
from functools import lru_cache
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).resolve().parents[1]/"build/qa-nbt"))
import nbtlib as nb

BASE = Path("F:/Minecraft/PiratesWorldGen/smp-qa/salmoura")


def check_saved_purchases(run, island):
    """Verify persistence after the last interaction, independently of the live menu."""
    if not re.fullmatch(r"[a-z0-9_]{8}", run):
        raise ValueError("Specify a disposable client ID")
    expected = {
        "ilha_real_dominada": {"rotten_flesh": 0, "bone": 0, "golden_apple": 1, "shield": 1},
        "ilha_real": {"bread": 0, "paper": 0, "golden_carrot": 4, "compass": 1},
        "ilha_do_coliseu": {"leather": 0, "flint": 0, "shield": 1, "arrow": 16},
        "ilha_dos_pequeninos": {"wheat": 0, "apple": 0, "mushroom_stew": 1, "cake": 1},
    }[island]
    folder = BASE / ("mqdk-client-"+run) / "leve/saves/qa-smp-naval/playerdata"
    players = list(folder.glob("*.dat"))
    if len(players) != 1:
        raise ValueError(f"Expected one QA buyer, got {len(players)}")
    counts = Counter()
    for stack in nb.load(players[0])["Inventory"]:
        counts[str(stack["id"])] += int(stack["count"])
    actual = {item: counts["minecraft:"+item] for item in expected}
    print("Saved buyer inventory", actual)
    if actual != expected:
        raise ValueError(f"Expected {expected}, got {actual}")


def sample(run,island,model_key,block_entities=None,block_light=None):
    if not re.fullmatch(r"[a-z0-9_]{8}",run):
        raise ValueError("Specify a disposable client ID")
    game=BASE/("mqdk-client-"+run)/"leve"
    folder=game/"saves/qa-smp-naval/region"
    log=(game/"logs/latest.log").read_text("utf8",errors="replace")
    position=re.search(rf"SMP island {re.escape(island)} x=(-?\d+) z=(-?\d+)",log)
    if not position:
        raise ValueError(f"Run {run} has no logged coordinates for {island}")
    x,z=map(int,position.groups())
    lib=nb.load(game/"config/tpirateswg/smp-structures/salmoura.nbt")
    if island=="ilha_dos_peixes" and model_key.startswith("ilha_dos_peixes_"):
        lib=nb.load(game/"config/tpirateswg/smp-structures/ilha_dos_peixes.nbt")
    if island=="ilha_dos_espadachins" and model_key=="ilha_dos_espadachins_dojo":
        lib.update(nb.load(game/"config/tpirateswg/smp-structures/ilha_dos_espadachins.nbt"))
        lib[model_key]=lib["dojo"]
    if island=="ilha_dos_homens" and (game/"config/tpirateswg/smp-structures/ilha_dos_homens.nbt").is_file():
        lib.update(nb.load(game/"config/tpirateswg/smp-structures/ilha_dos_homens.nbt"))
    for library in {
        "ilha_do_circo": ("ilha_do_circo",),
        "ilha_dos_peixes": ("ilha_dos_peixes_cabanas",),
        "ilha_da_musica": ("ilha_da_musica",),
    }.get(island, ()):
        path = game / "config/tpirateswg/smp-structures" / (library + ".nbt")
        if path.is_file():
            lib.update(nb.load(path))
    model=lib[model_key]

    @lru_cache(6)
    def region(rx,rz):
        file=folder/f"r.{rx}.{rz}.mca"
        return file.read_bytes() if file.exists() else b""

    @lru_cache(300)
    def chunk(cx,cz):
        data=region(cx//32,cz//32)
        n=4*(cx%32+32*(cz%32))
        off=int.from_bytes(data[n:n+3],"big")*4096
        if not off:
            return None
        if data[off+4]!=2:
            raise ValueError("Unexpected chunk codec")
        length=int.from_bytes(data[off:off+4],"big")
        raw=zlib.decompress(data[off+5:off+length+4])
        if b"minecraft:full" not in raw:
            return None
        obj=nb.File.parse(io.BytesIO(raw))
        if obj["Status"]!="minecraft:full":return None
        if block_light is not None and obj.get("isLightOn", False):
            for section in obj["sections"]:
                if int(section["Y"]) == 4:
                    data = section.get("BlockLight")
                    block_light[cx,cz] = bytes(data) if data is not None else bytes(2048)
        if block_entities is not None:
            for entity in obj.get("block_entities",[]):
                key=tuple(int(entity[axis]) for axis in "xyz")
                block_entities[key]=entity
        return {int(s["Y"]):s["block_states"] for s in obj["sections"]
                if "block_states" in s and (2 if model_key=="tide_grotto" else 3)<=int(s["Y"])<=10}

    @lru_cache(800)
    def blocks(cx,cy,cz):
        c=chunk(cx,cz)
        if c is None:return None
        if cy not in c:return np.full(4096,"minecraft:air",object)
        s=c[cy]
        names=np.array([str(k["Name"]) for k in s["palette"]],object)
        if len(names)==1:return np.full(4096,names[0],object)
        bits=max(4,(len(names)-1).bit_length())
        n=64//bits
        i=np.arange(4096,dtype=np.uint64)
        packed=np.asarray(s["data"],np.uint64)
        return names[(packed[i//n]>>((i%n)*bits))&((1<<bits)-1)]

    def state(x,y,z):
        b=blocks(x//16,y//16,z//16)
        return None if b is None else b[(y%16)*256+(z%16)*16+(x%16)]

    return x,z,lib,model,chunk,blocks,state


def inspect(run):
    x,z,lib,model,chunk,blocks,state=sample(run,"ilha_dos_pequeninos","shire")
    w,h,l=map(int,model["size"])

    def locate():
        for dx in range(-15,16):
            for dz in range(-15,16):
                cx,cz=x//16+dx,z//16+dz
                c=chunk(cx,cz)
                if not c or 4 not in c:continue
                if not any(s["Name"]=="minecraft:crafting_table" for s in c[4]["palette"]):continue
                for i in np.flatnonzero(blocks(cx,4,cz)=="minecraft:crafting_table"):
                    u,v=cx*16+int(i)%16,cz*16+int(i)//16%16
                    if int(i)//256==5 and state(u+1,69,v)=="minecraft:smoker":
                        return u-126,v-152
        raise ValueError("Did not find the kitchen")
    left,north=locate()
    print(run,"NW",left,north)
    for v in (150,151):
        if (state(left+126,68,north+v)!="minecraft:oak_planks"
                or any(state(left+126,y,north+v)!="minecraft:air" for y in (69,70))):
            raise ValueError("Blocked approach to the kitchen counter")
    print("Kitchen counter clear from north")
    errors=Counter()
    total=Counter()
    entrances=0
    for p,i in zip(model["pos"],model["states"]):
        tag=model["palette"][int(i)]
        name=str(tag["Name"])
        if not name.endswith(("_bed","_door","crafting_table","smoker","lantern","brewing_stand")):continue
        n=int(p)
        u,y,v=left+n%w,60+n//(w*l),north+n//w%l
        actual=state(u,y,v)
        total[name]+=1
        if actual!=name:errors[name,actual]+=1
        if name=="minecraft:spruce_door" and tag["Properties"]["half"]=="lower":
            # Three cupboard doors face stacked storage, not the hillside.
            if (u-left,v-north) in {(43,131),(88,74),(89,74)}:
                continue
            dx,dz={"north":(0,-1),"south":(0,1),"east":(1,0),"west":(-1,0)}[
                str(tag["Properties"]["facing"])]
            entrances+=1
            for sign in (-1,1):
                a,b=u+sign*dx,v+sign*dz
                floor=state(a,y-1,b)
                feet=state(a,y,b)
                head=state(a,y+1,b)
                if (floor not in {"minecraft:dirt","minecraft:coarse_dirt","minecraft:oak_planks",
                                  "minecraft:spruce_planks"} or head!="minecraft:air"
                        or not (feet=="minecraft:air" or (feet or "").endswith("_carpet"))):
                    errors["threshold",a,y,b,floor,feet,head]+=1
    print("Exterior doors checked on both sides",entrances)
    if entrances!=6:errors["door count"]+=1
    print("Checked",dict(total),"mismatches",dict(errors))
    coverage=sum(chunk(cx,cz)!=None for cx in range(left//16,(left+w-1)//16+1)
                 for cz in range(north//16,(north+l-1)//16+1))
    required=((left+w-1)//16-left//16+1)*((north+l-1)//16-north//16+1)
    print("Full chunks",coverage,required)
    if "variants" in model:
        # Require both trees from one seeded variant, including leaves and branches.
        # Testing only dark_oak_wood silently accepted a missing canopy.
        cells = {}
        for key in map(str, model["companions"]):
            piece = lib[key]
            width, _, length = map(int, piece["size"])
            cells[key] = []
            for pos, idx in zip(piece["pos"], piece["states"]):
                name = str(piece["palette"][int(idx)]["Name"])
                if name.endswith(":air"):
                    continue
                n = int(pos)
                cells[key].append((n%width-width//2, n//(width*length), n//width%length-length//2, name))
            if not any(name.endswith("_leaves") for _,_,_,name in cells[key]):
                raise ValueError(f"Missing canopy in {key}")
            cells[key].sort(key=lambda cell: not cell[3].endswith(("_wood", "_log")))

        @lru_cache(None)
        def complete(key, u, y, v):
            return all(state(u+dx,y+dy,v+dz)==name for dx,dy,dz,name in cells[key])

        matches = set()
        pairs = set()
        for option in model["variants"]:
            pair = []
            for i,key in enumerate(model["companions"]):
                dx,dy,dz = map(int,option[i*3:i*3+3])
                at = (str(key),left+w//2+dx,60+dy,north+l//2+dz)
                if complete(*at):
                    matches.add(at)
                    pair.append(at)
            if len(pair)==2:
                pairs.add(tuple(pair))
        print("Complete trees", sorted(matches), "paired variants", len(pairs))
        print("Template blocks per tree", {k:len(v) for k,v in cells.items()})
        if len(matches)!=2 or len(pairs)!=1 or len({m[0] for m in matches})!=2:
            errors["trees"]+=1
    if errors or coverage!=required:raise SystemExit("Incomplete village sample")


if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("run")
    parser.add_argument("--trades", action="store_true")
    args = parser.parse_args()
    inspect(args.run)
    if args.trades:
        check_saved_purchases(args.run, "ilha_dos_pequeninos")
