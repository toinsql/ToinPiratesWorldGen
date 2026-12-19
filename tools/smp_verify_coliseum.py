"""Compare the placed Colosseum against the local palette and measure its shoreline."""
import argparse
import math
from collections import Counter, deque

from smp_verify_shire import check_saved_purchases, sample

GROUND = {"regions_unexplored:chalk_grass_block", "regions_unexplored:chalk",
          "minecraft:grass_block", "minecraft:dirt", "minecraft:stone"}


def check_lap_and_market(x, z, state):
    """Check a continuous walking line through SmpTrials' six gates and back."""
    gates = [(0,24), (-17,12), (-17,-12), (0,-24), (17,-12), (17,12)]
    path = set()
    for (u,v), (a,b) in zip(gates, gates[1:]+gates[:1]):
        steps = max(abs(a-u), abs(b-v))
        for i in range(steps):
            # Include both sides of a diagonal step for player collision.
            for j in (i, i+1):
                for k in (i, i+1):
                    path.add((u+round((a-u)*j/steps), v+round((b-v)*k/steps)))
    lap_cells = len(path)
    # Connect both southern exits to the pillar's exposed face.
    path.update((u,99) for u in range(-4,5))
    path.update((0,v) for v in range(95,100))
    for u,v in sorted(path):
        a,b = x+u,z+v
        if state(a,65,b) not in GROUND or any(state(a,y,b)!="minecraft:air" for y in (66,67)):
            raise ValueError(f"Obstructed lap or market approach at {a},{b}")
    if state(x,67,z+94)!="minecraft:quartz_pillar":
        raise ValueError("Missing equipment counter")
    print("Clear lap cells", lap_cells, "gates", len(gates), "south counter accessible")


def check_access(x, z, state, block_light, require_light):
    """Follow both branches of each axial entrance at player height."""
    # The galleries bend around a pair of pillars before reaching the sea.
    path = ([(0, v) for v in range(57)] + [(1, 56)]
            + [(2, v) for v in range(56, 61)] + [(3, 60)]
            + [(4, v) for v in range(60, 100)])
    for end in (-1, 1):
        for side in (-1, 1):
            light = []
            for u, v in path:
                a, b = x + side*u, z + end*v
                if 56 <= v <= 94:
                    # Artificial light only, at head height. Java stores even
                    # positions in the low nibble of each section byte.
                    data = block_light.get((a//16,b//16))
                    if data is not None:
                        i = (67%16)*256 + (b%16)*16 + a%16
                        light.append((data[i//2] >> (4*(i%2))) & 15)
                floor = state(a, 65, b)
                if floor not in GROUND:
                    raise ValueError(f"Missing arena floor at {a},65,{b}: {floor}")
                for y in (66, 67, 68):
                    obstacle = state(a, y, b)
                    if obstacle != "minecraft:air":
                        raise ValueError(f"Blocked arena entrance at {a},{y},{b}: {obstacle}")
            missing = sum(56<=v<=94 for _,v in path)-len(light)
            print("Gallery",end,side,"block light Y67",dict(Counter(light)), "missing", missing)
            if require_light and (missing or 0 in light):
                raise ValueError(f"Gallery {end},{side} has dark or missing samples")
    print("Clear field-to-exterior routes", 4, "steps each", len(path)-1)


def stand_access(x, z, state):
    """Screen for a route to the birch terraces, without simulating player physics."""
    start = (x,65,z)
    distance = {start:0}
    todo = deque([start])
    reached = {}
    while todo:
        a,y,b = todo.popleft()
        if state(a,y,b) in ("minecraft:birch_stairs","minecraft:birch_slab","minecraft:birch_planks"):
            reached.setdefault(y,(distance[a,y,b],a,b))
        for u,v in ((a+1,b),(a-1,b),(a,b+1),(a,b-1)):
            if abs(u-x)>84 or abs(v-z)>100:
                continue
            for h in (y,y+1,y-1):
                if (u,h,v) in distance or not 65<=h<=110:
                    continue
                base = state(u,h,v)
                if not base or base in ("minecraft:air","minecraft:water","minecraft:lantern") or base.endswith(("_fence","_wall","_trapdoor")):
                    continue
                if state(u,h+1,v)!="minecraft:air" or state(u,h+2,v)!="minecraft:air":
                    continue
                if h!=y and state(a if h>y else u,min(y,h)+3,b if h>y else v)!="minecraft:air":
                    continue
                distance[u,h,v]=distance[a,y,b]+1
                todo.append((u,h,v))
    print("Stand access estimate, one-block steps, highest floor",max(p[1] for p in distance),
          "birch levels and first approaches",sorted(reached.items()))


def inspect(run):
    block_light = {}
    x,z,_,model,chunk,_,state=sample(run,"ilha_do_coliseu","coliseum",block_light=block_light)
    width,_,length=map(int,model["size"])
    left,north=x-width//2,z-length//2
    palette=[str(tag["Name"]) for tag in model["palette"]]
    cells=set()
    footprint=set()
    checked=0
    errors=Counter()
    for pos,index in zip(model["pos"],model["states"]):
        name=palette[int(index)]
        if name=="minecraft:cobweb":
            continue
        n=int(pos)
        u,y,v=left+n%width,66+n//(width*length),north+n//width%length
        cells.add((u//16,v//16))
        actual=state(u,y,v)
        checked+=1
        if actual==name and name not in ("minecraft:air","minecraft:water"):
            footprint.add((u,v))
        if actual!=name:
            errors[name,actual]+=1
    print(run,x,z,"cells",checked,"mismatches",errors.most_common(12))
    print("FULL",sum(chunk(*c) is not None for c in cells),len(cells))
    gaps=[]
    for angle in range(0,360,5):
        a=math.radians(angle)
        outer=water=None
        for r in range(120):
            u=x+round(math.cos(a)*r)
            v=z+round(math.sin(a)*r)
            if (u,v) in footprint:
                outer=r
            if state(u,62,v)=="minecraft:water" and water is None:
                water=r
        if outer is None or water is None or water<=outer:
            raise ValueError((angle,outer,water))
        gaps.append(water-outer)
    print("Facade projection to sea",len(gaps),"rays",min(gaps),max(gaps))
    if errors:
        raise SystemExit("Incomplete arena")
    rx,rz=width//2+1,length//2+1
    missing = sum(state(x+u,65,z+v) in (None,"minecraft:air","minecraft:cave_air","minecraft:water")
                  for u in range(1-rx,rx) for v in range(1-rz,rz)
                  if (u/rx)**2+(v/rz)**2 <= 1)
    print("Missing ground cells under arena", missing)
    check_access(x, z, state, block_light, "minecraft:lantern" in palette)
    check_lap_and_market(x, z, state)
    stand_access(x, z, state)
    if missing:
        raise SystemExit("Incomplete arena foundation")


if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("run")
    parser.add_argument("--trades", action="store_true")
    args = parser.parse_args()
    inspect(args.run)
    if args.trades:
        check_saved_purchases(args.run, "ilha_do_coliseu")
