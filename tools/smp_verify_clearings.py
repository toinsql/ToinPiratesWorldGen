"""Compare named outposts to saved blocks of a disposable island, independently of its plan."""
import argparse
import io
import zlib
from collections import Counter, deque
import json
from pathlib import Path
import re

from smp_verify_shire import BASE, sample, nb


def saved_population(game, island):
    counts = Counter()
    seen = set()
    tags = {f"tpirateswg_{island}_guard": "minecraft:iron_golem",
            f"tpirateswg_{island}_resident": "minecraft:villager"}
    if island=="ilha_real_dominada":
        tags = {f"tpirateswg_{island}_guard":"minecraft:vindicator", f"tpirateswg_{island}_resident":"minecraft:pillager"}
    for path in (game / "saves/qa-smp-naval/entities").glob("r.*.mca"):
        with path.open("rb") as region:
            header = region.read(4096)
            for i in range(0, 4096, 4):
                offset = int.from_bytes(header[i:i+3], "big") * 4096
                if not offset:
                    continue
                region.seek(offset)
                size = int.from_bytes(region.read(4), "big")
                if region.read(1) != b"\x02":
                    raise ValueError(f"Unexpected entity codec in {path}")
                raw = zlib.decompress(region.read(size - 1))
                if f"tpirateswg_{island}_".encode() not in raw:
                    continue
                for mob in nb.File.parse(io.BytesIO(raw))["Entities"]:
                    for tag in set(mob.get("Tags", [])) & tags.keys():
                        uid = tuple(mob["UUID"])
                        if uid in seen or mob["id"] != tags[tag] or mob["Health"] <= 0:
                            raise ValueError(f"Invalid or duplicate {tag} at {mob['Pos']}")
                        if island=="ilha_real_dominada":
                            attrs = {str(a["id"]): float(a["base"]) for a in mob["attributes"]}
                            if (not mob.get("PersistenceRequired") or mob.get("CanJoinRaid", True)
                                    or attrs.get("minecraft:generic.armor", 0) < 10
                                    or attrs.get("minecraft:generic.follow_range", 0) < 40):
                                raise ValueError(f"Missing garrison attributes for {tag} at {mob['Pos']}")
                        seen.add(uid)
                        counts[str(mob["id"])] += 1
    return counts


def saved_entry(section, x, y, z):
    # Java 1.21.1 stores a fixed number of palette indices per long, with padding.
    palette = section["palette"]
    index = 0
    if len(palette) > 1:
        bits = max(4, (len(palette) - 1).bit_length())
        word, offset = divmod((y % 16) * 256 + (z % 16) * 16 + x % 16, 64 // bits)
        index = (int(section["data"][word]) >> (offset * bits)) & ((1 << bits) - 1)
    return palette[index]


VINE_SUPPORTS = frozenset("minecraft:" + b for b in (
    "stone_bricks", "stone", "moss_block", "tuff", "dead_fire_coral_block",
    "calcite", "diorite", "andesite", "cobblestone", "mossy_cobblestone",
    "jungle_leaves", "oak_leaves",
))


def vine_contacts(state, chunk, x, y, z):
    """Report candidate supports without waiving any saved block mismatch."""
    faces = {"north": (0, 0, -1), "east": (1, 0, 0), "south": (0, 0, 1),
             "west": (-1, 0, 0), "up": (0, 1, 0)}
    contacts = []
    pending = set(faces)
    while pending and y < 320 and state(x, y, z) == "minecraft:vine":
        section = chunk(x // 16, z // 16)[y // 16]
        props = saved_entry(section, x, y, z).get("Properties", {})
        for face in sorted(pending):
            if props.get(face) != "true":
                pending.remove(face)
                continue
            dx, dy, dz = faces[face]
            block = state(x + dx, y + dy, z + dz)
            if block not in (None, "minecraft:air", "minecraft:cave_air", "minecraft:vine"):
                contacts.append((face, y, str(block)))
                # A wall beside a hanging vine does not end the same-face chain.
                if block in VINE_SUPPORTS:
                    pending.remove(face)
        pending.discard("up")
        y += 1
    return contacts


def check_orientation(section, x, y, z, source, turn, name, errors):
    directions = ("north", "east", "south", "west")
    keys = ("facing", "axis", "half", "hinge", "part", "type")
    if not any(k in source for k in keys):
        return 0
    entry = saved_entry(section, x, y, z)
    actual = entry.get("Properties", {})
    for key in keys:
        if key not in source:
            continue
        expected = str(source[key])
        if key == "facing" and expected in directions:
            expected = directions[(directions.index(expected) + turn) % 4]
        if key == "axis" and turn % 2 and expected in ("x", "z"):
            expected = "x" if expected == "z" else "z"
        if actual.get(key) != expected:
            errors[name, str(entry["Name"]), key, expected, str(actual.get(key))] += 1
    return 1


def beach_route(state, tx, tz, setback):
    """Conservative block walk from the village edge to a water-adjacent column."""
    ground = {"minecraft:" + k for k in ("grass_block", "dirt", "sand", "gravel", "stone", "podzol",
                                         "coarse_dirt", "dirt_path", "stone_bricks")}
    clear = {"minecraft:air", "minecraft:short_grass", "minecraft:tall_grass",
             "regions_unexplored:grass_sprouts", "biomesoplenty:sprout", "minecraft:fern"}
    todo = deque([(0, 80, 24, 0)])
    seen = set()
    while todo:
        x, y, z, steps = todo.popleft()
        if (x, y, z) in seen or abs(x) > 24 or not 24 <= z <= setback + 25:
            continue
        seen.add((x, y, z))
        if state(tx+x, y, tz+z) not in ground:
            continue
        if any(state(tx+x, y+h, tz+z) not in clear for h in (1, 2)):
            continue
        for dx, dz in ((0, 1), (1, 0), (-1, 0), (0, -1)):
            u, v = x+dx, z+dz
            if y in (62, 63) and state(tx+u, 62, tz+v) == "minecraft:water":
                print("Beach access", steps, "steps to", tx+x, y, tz+z)
                return
            for dy in (0, -1, 1):
                if dy == 1 and state(tx+x, y+3, tz+z) not in clear:
                    continue
                if dy == -1 and state(tx+u, y+2, tz+v) not in clear:
                    continue
                todo.append((u, y+dy, v, steps+1))
    raise ValueError("No dry walk from terrace to water")


def street_routes(state, tx, tz, doors):
    """Reach the outside of a ground-floor door from the same start as beach_route."""
    clear = {"minecraft:"+k for k in ("air","short_grass","tall_grass","fern","poppy",
                                      "dandelion","cornflower","azure_bluet","oxeye_daisy")}
    floor = {"minecraft:"+k for k in ("grass_block","dirt","coarse_dirt","rooted_dirt","dirt_path","podzol",
                                      "gravel","stone","stone_bricks","cobblestone","mossy_cobblestone",
                                      "spruce_planks","dark_oak_planks","stone_brick_stairs",
                                      "spruce_stairs","cobblestone_stairs")}
    queue = deque([(tx,80,tz+24,0)])
    reached = {}
    while queue:
        x,y,z,n = queue.popleft()
        if (x,y,z) in reached:
            continue
        if abs(x-tx)>55 or not -41<=z-tz<=26 or not 79<=y<=82:
            continue
        if state(x,y,z) not in floor or any(state(x,y+h,z) not in clear for h in (1,2)):
            continue
        reached[x,y,z] = n
        for u,v in ((x+1,z),(x-1,z),(x,z-1),(x,z+1)):
            for h in (y,y-1,y+1):
                if h>y and state(x,y+3,z) not in clear:
                    continue
                if h<y and state(u,y+2,v) not in clear:
                    continue
                queue.append((u,h,v,n+1))
    accessible = set()
    for name, entries in doors.items():
        steps = [reached[x,y,z] for x,j,z in entries for y in (j-1,j-2) if (x,y,z) in reached]
        print("Door approach", name, min(steps) if steps else "unverified")
        if steps:
            accessible.add(name)
    return accessible


def tide_vault_route(state, cx, base, cz):
    """Trace a two-block-high dry route from the vault threshold to the bay."""
    clear = {"minecraft:"+b for b in ("air","fern","short_grass","tall_grass","blue_orchid","vine")}
    floors = {"minecraft:"+b for b in ("stone","calcite","diorite","andesite","tuff","grass_block",
              "dirt","moss_block","sand","sandstone","stone_brick_stairs","stone_bricks","smooth_stone")}
    if any(state(cx,base+h,cz+3)!="minecraft:jungle_door" for h in (6,7)):
        return None
    start = (cx,base+6,cz+4)
    queue = deque([(start,0)])
    seen = set()
    while queue:
        pos,steps = queue.popleft()
        if pos in seen:
            continue
        seen.add(pos)
        x,y,z = pos
        if not (abs(x-cx)<=24 and 4<=z-cz<=85 and 63<=y<=base+6):
            continue
        if state(x,y-1,z) not in floors or any(state(x,h,z) not in clear for h in (y,y+1)):
            continue
        for dx,dz in ((0,1),(1,0),(-1,0),(0,-1)):
            a,c = x+dx,z+dz
            if y<=64 and state(a,62,c)=="minecraft:water" and state(a,63,c) in clear:
                return steps,pos
            for dy in (0,-1,1):
                # The lower end needs headroom for the one-block step.
                if dy==1 and state(x,y+2,z) not in clear:
                    continue
                if dy==-1 and state(a,y+1,c) not in clear:
                    continue
                target = a,y+dy,c
                if target not in seen:
                    queue.append((target,steps+1))
    return None


def tide_coast(run, game, tx, tz, x, z, lib, state, chunk, entities, errors):
    """Check coastal additions only for clients carrying the matching plan snapshot."""
    plan = json.loads((game.parent/"tide_coast.json").read_text("utf8"))
    seed = json.loads((game.parent/"island-changes.json").read_text("utf8"))["seed"]
    salt = seed ^ (x*341873128712) ^ (z*132897987541)
    def signed(n):
        return ((n+2**31) % 2**32)-2**31
    offset = plan["harborOffset"] + signed(salt>>16) % (2*plan["harborDrift"]+1) - plan["harborDrift"]
    print("Tide harbor",tx+offset,tz)
    used = set()
    for p in plan["pieces"]:
        name = p["model"]
        if name in used:
            errors["duplicate coastal model",name] += 1
        used.add(name)
        m = lib[name]
        w,_,l = map(int,m["size"])
        dx = {"peak":0, "cavern":signed(salt>>24)%7-3, "sea":signed(salt)%19-9}.get(p["zone"],offset)
        if name=="tide_vault":
            cx,base,cz = tx+dx+p["x"],p["y"],tz+p["z"]
            route = tide_vault_route(state,cx,base,cz)
            print("Tide vault door to water",route)
            if not route:
                errors[name,"no dry approach"] += 1
            for h in range(1,5):
                if state(cx,base+h,cz)!="minecraft:air":
                    errors[name,"obstructed chamber",h] += 1
        mismatches = Counter()
        chests = []
        for index, block in zip(m["pos"],m["states"],strict=True):
            i = int(index)
            u,v,h = i%w,i//w%l,i//(w*l)
            width,length = w,l
            for _ in range(p["turn"]):
                u,v,width,length = length-1-v,u,length,width
            at = tx+dx+p["x"]+u-width//2,p["y"]+h,tz+p["z"]+v-length//2
            entry = m["palette"][int(block)]
            expected = str(entry["Name"])
            if expected == "minecraft:cobweb":
                continue
            actual = state(*at)
            if name=="tide_vault" and {expected,actual}=={"minecraft:grass_block","minecraft:dirt"}:
                continue  # Turf spreads in daylight and decays in shade.
            if actual != expected:
                if sum(mismatches.values())<3:
                    print("Tide mismatch",name,at,expected,actual)
                mismatches[expected,actual] += 1
            elif expected == "minecraft:chest" or (name=="tide_vault" and expected=="minecraft:barrel"):
                chests.append(at)
            elif "Properties" in entry:
                a,b,c = at
                section = chunk(a//16,c//16)[b//16]
                check_orientation(section,a,b,c,entry["Properties"],p["turn"],name,errors)
        if mismatches:
            errors[name,"coastal block changes"] += sum(mismatches.values())
        print(name,len(m["pos"]),mismatches)
        if "loot" in p:
            caches = [at for at in chests if entities.get(at,{}).get("LootTable")=="minecraft:chests/"+p["loot"]
                      and entities[at].get("LootTableSeed")]
            print("Tide loot",name,p["loot"],caches)
            if len(caches)!=1:
                errors[name,"expected one cache"]+=1
    population = saved_population(game,"ilha_das_mares")
    print("Tide market population",population)
    if population["minecraft:villager"]!=3:
        errors["missing tide residents"]+=1


def archive_piece(archive, path, count, alpine=False):
    """Read the exact source in the QA client, including model-specific replacements."""
    import gzip
    from zipfile import ZipFile

    with ZipFile(archive) as source:
        raw = nb.File.parse(io.BytesIO(gzip.decompress(source.read(path))))
    w, h, length = map(int, raw["size"])
    palette, positions, states = [], [], []
    for cell in raw["blocks"]:
        x, y, z = map(int, cell["pos"])
        entry = raw["palette"][int(cell["state"])]
        block = str(entry["Name"])
        if block in {"minecraft:air", "minecraft:structure_block"}:
            continue
        if alpine and block == "incubation:hay_nest":
            entry = {"Name": "minecraft:hay_block"}
        if alpine and block == "minecraft:jigsaw":
            entry = {"Name": "minecraft:grass_block" if y == 0 else "minecraft:dark_oak_fence_gate"}
        positions.append((y * length + z) * w + x)
        states.append(len(palette))
        palette.append(entry)
    if len(set(positions)) != count or len(positions) != count:
        raise ValueError(f"Unexpected number of cells in {path}")
    return {"size": (w,h,length), "palette": palette, "pos": positions, "states": states}


def verify(run, island, require_fleet=False):
    if not re.fullmatch(r"[a-z0-9_]{8}",run):
        raise ValueError("Specify a disposable client ID")
    profiles = BASE/("mqdk-client-"+run)/"salmoura.json"
    if not profiles.exists():
        profiles = Path(__file__).resolve().parents[1] / "src/main/resources/data/tpirateswg/salmoura.json"
    if island == "ilha_do_ovo":
        # SmpEggPasture has no town or central landmark.
        district = {"layout":"pasture", "landmark":None, "outposts":["coop","ilha_do_ovo_alpine","picnic"]}
    else:
        district = next(p for p in json.loads(profiles.read_text("utf8")) if p["id"] == island)
    names = district["outposts"]
    entities = {}
    x, z, lib, _, chunk, _, state = sample(run, island, district["landmark"] or "coop", entities)
    game = BASE / ("mqdk-client-" + run) / "leve"
    log = (game / "logs/latest.log").read_text("utf8", errors="replace")
    if island == "ilha_do_ovo":
        lib = dict(lib)
        lib["ilha_do_ovo_alpine"] = archive_piece(
            game/"config/tpirateswg/smp-structures/ilhas/ct-overhaul-village.zip",
            "data/ctov/structure/village/mountain_alpine/jobsite/chicken_coop.nbt", 244, alpine=True)
    if island == "ilha_do_farol" and "ilha_do_farol_mastro" in log:
        lib = dict(lib)
        lib["ilha_do_farol_mastro"] = archive_piece(
            next((game/"mods").glob("lithostitched-*.jar")),
            "overlay.breaks_seed_parity/data/minecraft/structure/shipwreck/with_mast_degraded.nbt", 649)
        lib["ilha_do_farol_carga"] = archive_piece(
            next((game/"mods").glob("t_and_t-*.jar")),
            "data/kaisyn/structure/ships/wreckage_ocean/wreckage_1.nbt", 47)
    if f"SMP inland fallback {island} " in log:
        raise ValueError("No coastal terrace found")
    placements = re.findall(rf"SMP outpost center={x},{z} piece=(\w+) pos=(-?\d+),(-?\d+),(-?\d+) rise=\d+", log)
    observed = Counter(p[0] for p in placements)
    print(island, run, "observed", observed)
    errors = Counter()
    if district.get("residents"):
        expected = Counter((r["lot"], "guard" if r.get("guard") else "resident")
                           for r in district["residents"])
        spawned = Counter(re.findall(rf"SMP settlement resident {re.escape(island)} (\w+) (guard|resident) ", log))
        # The first population build only recorded the independent spawn samples.
        if not spawned and island=="ilha_real" and "reason=STRUCTURE" in log:
            tx,tz = map(int,re.search(r"SMP coastal terrace ilha_real x=(-?\d+) z=(-?\d+)",log).groups())
            plots = {lot["model"]:lot for lot in district["quarter"]}
            expected = Counter(("iron_golem" if r.get("guard") else "villager",
                                tx+plots[r["lot"]]["x"]+r.get("dx",0),80+r["dy"],
                                tz+plots[r["lot"]]["z"]+r.get("dz",0)) for r in district["residents"])
            spawned = Counter((kind,int(u),int(h),int(v)) for kind,u,h,v in re.findall(
                r"SMP outside pool ilha_real minecraft:(villager|iron_golem) .*?position=BlockPos\{x=(-?\d+), y=(\d+), z=(-?\d+)\}, reason=STRUCTURE",log))
        saved = saved_population(game, island)
        print("Population", spawned, "saved", saved)
        guard,resident = ("minecraft:vindicator","minecraft:pillager") if island=="ilha_real_dominada" else ("minecraft:iron_golem","minecraft:villager")
        if spawned != expected or saved != Counter(guard if r.get("guard")
                                                  else resident for r in district["residents"]):
            errors["population mismatch"] += 1
    if observed != Counter(names) or len(set(names)) != len(names):
        errors["expected exactly one per model", tuple(names)] += 1
    rotations = re.findall(rf"SMP clearing {re.escape(island)} (\w+) turn=([0-3]) x=(-?\d+) z=(-?\d+)", log)
    if Counter(r[0] for r in rotations) != observed:
        raise ValueError("Incomplete placement metadata")
    moved_picnic = (island == "ilha_das_estacoes" and district["landmark"] == "picnic"
                    and "picnic" in names and district.get("uniqueClearings"))
    if district["layout"]=="wild" and not moved_picnic:
        from smp_verify_wild import inspect as check_landmark
        floor=61 if district["theme"]=="mangrove" else 80
        if not check_landmark(run,island,district["landmark"],floor):
            errors["incomplete wild landmark"]+=1
        if district["theme"]=="light":
            tx,tz=map(int,re.search(rf"SMP coastal terrace {island} x=(-?\d+) z=(-?\d+)",log).groups())
            beach_route(state,tx,tz,district["coastSetback"])
    elif district["layout"]=="grotto":
        tx,tz = map(int,re.search(rf"SMP coastal terrace {island} x=(-?\d+) z=(-?\d+)",log).groups())
        base = 80 - district["depth"]
        if island=="ilha_das_mares" and (game.parent/"tide_coast.json").exists():
            tide_coast(run,game,tx,tz,x,z,lib,state,chunk,entities,errors)
            tz += json.loads((game.parent/"tide_coast.json").read_text("utf8")).get("grottoZ",0)
        placements.append((district["landmark"], str(tx), str(base), str(tz)))
        for height in (2,3):
            if state(tx-19,base+height,tz+12)!="minecraft:iron_door":
                errors["missing tide door", height] += 1
        a,b,c = district["market"]
        if state(tx+a,base+b,tz+c)!=district["marketBlock"]:
            errors["missing tide market"] += 1
        for u,y,v,table in [(23,1,26,"buried_treasure"),(35,15,31,"underwater_ruin_big"),(42,31,42,"shipwreck_supply")]:
            pos = (tx+u-24,base+y,tz+v-24)
            block = state(*pos)
            tag = entities.get(pos,{})
            if (block!="minecraft:chest" or tag.get("LootTable")!="minecraft:chests/"+table
                    or not tag.get("LootTableSeed")):
                errors["missing tide cache",table] += 1
            else:
                print("Tide cache",table,pos)
    elif district.get("coastSetback"):
        tx,tz = map(int,re.search(rf"SMP coastal terrace {island} x=(-?\d+) z=(-?\d+)",log).groups())
        if district["theme"] == "wreck":
            placements.append((district["landmark"],str(tx),"65",str(tz+21)))
        else:
            placements.append((district["landmark"],str(tx),"80",str(tz-49)))
        # A surface lake can destroy access even if all imported blocks survive.
        for cx in range((tx-56)//16, (tx+56)//16+1):
            for cz in range((tz-80)//16, (tz+30)//16+1):
                sections = chunk(cx,cz)
                if sections is None:
                    errors["missing town chunk",cx,cz] += 1
                    continue
                for sy in (4,5):
                    palette = sections.get(sy,{}).get("palette",[])
                    if not any(entry["Name"]=="minecraft:lava" for entry in palette):
                        continue
                    for u in range(cx*16,cx*16+16):
                        for v in range(cz*16,cz*16+16):
                            dx,dz = u-tx,v-tz
                            if not (abs(dx)<=56 and abs(dz+5)<=35 or abs(dx)<=32 and abs(dz+49)<=31):
                                continue
                            for h in range(max(78,sy*16),min(84,sy*16+16)):
                                if state(u,h,v)=="minecraft:lava":
                                    errors["lava near town",cx,cz] += 1
    quarter = {lot["model"]:lot for lot in district.get("quarter", [])}
    if quarter and any(k in lib for k in quarter):
        if len(quarter)!=len(district["quarter"]) or "plains_center" in quarter:
            raise ValueError("Duplicate or generic settlement model")
        for name, lot in quarter.items():
            a, c = str(tx + lot["x"]), str(tz + lot["z"])
            placements.append((name, a, "80", c))
            rotations.append((name, str(lot["turn"]), a, c))
            if name.endswith(("_1", "_2", "_4")) and name!="rt_market_1":
                if not any((game/"screenshots").glob(f"*-{island}-fachada-{name}.png")):
                    errors["missing facade",name] += 1
        if not any((game/"screenshots").glob(f"*-{island}-bancas.png")):
            errors["missing market"] += 1
    elif quarter and require_fleet:
        errors["missing private quarter"] += 1
    ships = {v["model"]:v for v in district.get("fleet", [])}
    moorings = re.findall(rf"SMP mooring {re.escape(island)} (\w+) x=(-?\d+) y=(-?\d+) z=(-?\d+) turn=([0-3])", log)
    if require_fleet or moorings:
        if Counter(m[0] for m in moorings) != Counter(ships.keys()):
            errors["missing or duplicate vessel", tuple(ships)] += 1
        for key, a, b, c, turn in moorings:
            placements.append((key, a, b, c))
            rotations.append((key, turn, a, c))
            if not any((game/"screenshots").glob(f"*-{island}-frota-{key}.png")):
                errors["missing photograph", key] += 1
    soil = Counter()
    loot = Counter()
    seeds = set()
    doors = {}
    for name, sx, sy, sz in placements:
        landmark = name == district["landmark"] and not moved_picnic
        turn = 0 if landmark else next(int(t) for k,t,a,b in rotations if k == name and (a,b)==(sx,sz))
        cx, cy, cz = map(int, (sx,sy,sz))
        model = lib[name]
        width, _, length = map(int, model["size"])
        palette = [str(s["Name"]) for s in model["palette"]]
        if name in ships:
            draft = ships[name]["draft"]
            if cy != 63-draft:
                errors[name, "draft"] += 1
            w, l = (length,width) if turn%2 else (width,length)
            for u in range(cx-w//2-1,cx-w//2+w+1):
                for v in range(cz-l//2-1,cz-l//2+l+1):
                    # The hull needs a continuous layer of water below the keel, including the edges.
                    if state(u,cy-1,v) not in {"minecraft:water","minecraft:seagrass","minecraft:tall_seagrass",
                                                "minecraft:kelp","minecraft:kelp_plant"}:
                        errors[name,"keel",state(u,cy-1,v)] += 1
        checked = oriented = lanes = 0
        for index, block in zip(model["pos"],model["states"],strict=True):
            expected = palette[int(block)]
            # SmpModels replaces lava cauldrons when loading the private library.
            if expected == "minecraft:lava_cauldron":
                expected = "minecraft:cauldron"
            if name != "wreck_drydock" and expected in ("minecraft:mossy_stone_bricks","minecraft:cracked_stone_bricks"):
                expected = "minecraft:stone_bricks"
            if expected == "minecraft:cobweb":
                continue
            if island == "ilha_real_dominada" and name == "keep":
                if expected == "minecraft:snow":
                    continue
                if expected in ("minecraft:ice", "minecraft:snow_block"):
                    expected = "minecraft:andesite"
            pos = int(index)
            u, v, y = pos%width, pos//width%length, pos//(width*length)
            w, l = width, length
            for _ in range(turn):
                u, v, w, l = l-1-v, u, l, w
            wx, wz = cx+u-w//2, cz+v-l//2
            if (not landmark and name not in quarter and name not in ships and (wx//16, wz//16)!=(cx//16, cz//16)) or chunk(wx//16,wz//16) is None:
                raise ValueError(f"{name} missing or split chunk {wx} {wz}")
            actual = state(wx,cy+y,wz)
            if island == "bioma_woodland" and name == "fox_fire" and expected == "minecraft:spruce_planks" and actual == "minecraft:hay_block":
                expected = "minecraft:hay_block"
            if name in quarter and expected.endswith("_door"):
                properties = model["palette"][int(block)]["Properties"]
                if properties["half"] == "lower" and y<=3:
                    directions = ("north","east","south","west")
                    facing = (directions.index(str(properties["facing"]))+turn)%4
                    dx,dz = ((0,-1),(1,0),(0,1),(-1,0))[facing]
                    # Some doors open inward. Reach the threshold from either side without
                    # walking through any door, including the paired vestibule doors.
                    for side in (1,-1):
                        doors.setdefault(name,[]).append((wx+side*dx,cy+y,wz+side*dz))
            checked += 1
            if island == "ilha_real_dominada" and name in {"royal_escort", "royal_cutter"} and expected == "minecraft:white_wool":
                sail_axis = u if turn % 2 == 0 else v
                expected = "minecraft:red_wool" if (y + 2*sail_axis) % 9 == 0 else "minecraft:black_wool"
            if name == "archery" and expected == "minecraft:target":
                # The two targets look west in the original CTOV archery range.
                dx, dz = ((-1,0),(0,-1),(1,0),(0,1))[turn]
                floor = state(wx+4*dx,cy+y-2,wz+4*dz)
                if (floor in {"minecraft:dirt_path", "minecraft:coarse_dirt", "minecraft:grass_block", "minecraft:dirt"}
                        and state(wx+4*dx,cy+y-1,wz+4*dz) == "minecraft:air"
                        and all(state(wx+n*dx,cy+y,wz+n*dz) == "minecraft:air" for n in range(1,5))):
                    lanes += 1
                else:
                    errors[name, "blocked firing lane", wx, wz] += 1
            if district["landmark"]=="keep" and landmark and expected in ("minecraft:chest","minecraft:barrel"):
                entity=entities.get((wx,cy+y,wz),{})
                table="tpirateswg:chests/royal_tower" if y>=23 else "tpirateswg:chests/royal_stores"
                if entity.get("id")!=expected or entity.get("LootTable")!=table:
                    errors[name,expected,"missing loot table"]+=1
                else:
                    loot[table]+=1
                    seeds.add(int(entity.get("LootTableSeed",0)))
            # Random ticks convert grass under roofs to dirt and spread grass to exposed soil.
            if {expected,actual} == {"minecraft:grass_block","minecraft:dirt"}:
                soil[name,expected,actual] += 1
            elif actual != expected:
                if name=="tide_grotto" and expected=="minecraft:air" and actual=="minecraft:vine":
                    contacts = vine_contacts(state,chunk,wx,cy+y,wz)
                    # Natural vine growth is non-solid. Only accept a recorded face
                    # leading to an intact full support, never an unsupported chain.
                    if any(block in VINE_SUPPORTS for _,_,block in contacts):
                        print("Supported growth",(wx,cy+y,wz),contacts)
                        continue
                if name == "tide_grotto" and sum(errors.values()) < 20:
                    print("Grotto mismatch", (wx, cy+y, wz), "local", (u, y, v),
                          expected, "->", actual, "above", state(wx, cy+y+1, wz))
                    if actual == "minecraft:vine":
                        print("Vine contacts", vine_contacts(state, chunk, wx, cy+y, wz))
                errors[name,expected,actual] += 1
            else:
                props = model["palette"][int(block)].get("Properties", {})
                section = chunk(wx//16, wz//16).get((cy+y)//16, {})
                oriented += check_orientation(section, wx, cy+y, wz, props, turn, name, errors)
        print(name, cx,cy,cz, "turn", turn, "checked", checked, "oriented", oriented)
        if name == "archery":
            print("Clear firing lanes", lanes)
            if lanes != 2:
                errors[name, "expected two firing lanes"] += 1
        if not checked:
            raise ValueError(f"Empty outpost {name}")
    print("Grass/dirt transitions", soil)
    if district["landmark"]=="keep":
        print("Castle loot",loot,"distinct seeds",len(seeds))
        beach_route(state, tx, tz, district["coastSetback"])
        if len(seeds)!=19 or 0 in seeds:
            errors["keep","19 distinct loot seeds",len(seeds)]+=1
    if district["landmark"]=="keep" and quarter:
        accessible = street_routes(state,tx,tz,doors)
        houses = {name for name in quarter if name.endswith(("_1","_2","_4")) and name!="rt_market_1"}
        if accessible != houses:
            errors["unverified door approaches",tuple(sorted(houses ^ accessible))] += 1
    if errors:
        raise ValueError(f"Saved block mismatches {errors}")


if __name__ == "__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("run")
    parser.add_argument("island")
    parser.add_argument("--fleet", action="store_true")
    args=parser.parse_args()
    verify(args.run,args.island,args.fleet)
