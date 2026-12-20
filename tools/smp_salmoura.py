"""Build visual-only local templates from pinned modpack assets. No pack activation."""
import gzip
import hashlib
import io
import json
import zipfile
import nbtlib as nb
import numpy as np
from smp_kingdom import ROOT, LIB, template, packed
from smp_island_packs import read_model, CTOV


EXTRA = {
    "keep":("trek","trek","overworld/rare/castle"),
    "occupied":("trek","trek","overworld/rare/abandoned_castle_pillager"),
    "longship":("trek","trek","overworld/medium/ship_pillager"),
    "shrine":("trek","trek","village/cherry/houses/cherry_temple_1"),
    "reeds":("trek","trek","overworld/medium/mangrove_watchtower_1"),
    "dojo":("ati-structures-vanilla-edition","ati_structures","dojo"),
    "beacon":("ati-structures-vanilla-edition","ati_structures","lighthouse"),
    "inn":("ati-structures-vanilla-edition","ati_structures","villager_inn"),
    "tent":("explorify","explorify","campsite/tent/01"),
    "kitchen":(CTOV,"ctov","village/beach/jobsite/restaurant"),
    "mill":(CTOV,"ctov","village/beach/jobsite/water_mill"),
    "saw":(CTOV,"ctov","village/beach/jobsite/sawmill"),
    "sakura":("trek","trek","village/cherry/houses/cherry_small_house_1")
}


def coliseum():
    """IndigoFox947, https://bloxelizer.com/schematics/colosseum-4, author's local copy."""
    from pathlib import Path
    raw=(Path("F:/Structure Pack")/"Colosseum-bloxelizer.nbt").read_bytes()
    if hashlib.sha256(raw).hexdigest()!="13ba50757ea67804e838e7019ada971e1cc1a697bb52a4bd838b96ee3842817d":
        raise ValueError("Review changed Bloxelizer Colosseum")
    root=nb.File.parse(io.BytesIO(gzip.decompress(raw) if raw.startswith(b"\x1f\x8b") else raw))
    palette,grid=template(root)
    if grid.shape!=(58,193,161) or root.get("entities") or len(root["blocks"])!=293404:
        raise ValueError("Unexpected arena geometry")
    for block in palette:
        if block["Name"]=="minecraft:emerald_block":
            block["Name"]=nb.String("minecraft:green_concrete")
    if palette[int(grid[1,190,80])]["Name"]!="minecraft:quartz_pillar":
        raise ValueError("South entrance changed")
    # The two athletes' tunnels end at painted doors. Omit their plugs and
    # the infill between columns in the outer gallery, in the local copy only.
    for end in (-1, 1):
        for offset in range(51, 55):
            grid[:3, 96 + end * offset, 79:82] = -1
        for side in (-1, 1):
            arch = 80 + side * 4
            grid[:3, 96 + end * 63, arch-1:arch+2] = -1
    # Import whole CTOV village decorations in the private library only.
    # Positions are local to the surveyed gallery, away from the two walking lanes.
    for row in json.loads((ROOT/"tools/coliseum_lights.json").read_text("utf8")):
        lamp = read_model(CTOV, "data/ctov/structure/village/desert/deco/"+row["model"]+".nbt")
        lp, cells = template(lamp)
        if lamp.get("entities") or any("nbt" in b and b["nbt"].get("final_state")!="minecraft:air"
                                      for b in lamp["blocks"]):
            raise ValueError("Unexpected CTOV lamp contents")
        base = np.argwhere(cells[0] == next(i for i,t in enumerate(lp) if t["Name"]=="minecraft:cut_sandstone"))
        (bz,bx), = base
        first = len(palette)
        palette.extend(lp)
        for end in (-1,1):
            for side in (-1,1):
                for y,z,x in np.argwhere(cells>=0):
                    idx = int(cells[y,z,x])
                    if lp[idx]["Name"] in ("minecraft:air","minecraft:jigsaw","minecraft:structure_void"):
                        continue
                    u,v = 80+side*row["offset"]+x-bx,96+end*row["depth"]+z-bz
                    existing = grid[y,v,u]
                    if existing>=0 and palette[existing]["Name"]!="minecraft:air":
                        raise ValueError(f"Gallery lamp intersects structure at {u},{y},{v}")
                    grid[y,v,u] = first+idx
    # Complete four-step flight facing the original west aisle. The connector's
    # final state is air. Never copy the monastery pool into the arena.
    flight=json.loads((ROOT/"tools/coliseum_access.json").read_text("utf8"))
    with zipfile.ZipFile(ROOT/"run/mods"/flight["jar"]) as archive:
        raw=archive.read(flight["path"])
    if hashlib.sha256(raw).hexdigest()!=flight["sha256"]:
        raise ValueError("Review changed west stair")
    stair=nb.File.parse(io.BytesIO(gzip.decompress(raw)))
    if stair.get("entities") or any("nbt" in b and b["nbt"].get("final_state")!="minecraft:air"
                                    for b in stair["blocks"]):
        raise ValueError("Unexpected stair contents")
    sp,steps=template(stair)
    first=len(palette)
    palette.extend(sp)
    for y,z,x in np.argwhere(steps>=0):
        idx=int(steps[y,z,x])
        if sp[idx]["Name"] in ("minecraft:air","minecraft:jigsaw"):
            continue
        u,v=80+flight["x"]+x,96+flight["z"]+z
        existing=grid[y,v,u]
        if existing>=0 and palette[existing]["Name"]!="minecraft:air":
            raise ValueError("West stair obstructed")
        grid[y,v,u]=first+idx
    return packed(palette,grid)


def royal_quarter():
    """Unique houses, stalls and street junctions from Trek's taiga village."""
    profiles=json.loads((ROOT/"src/main/resources/data/tpirateswg/salmoura.json").read_text("utf8"))
    lots=next(site["quarter"] for site in profiles if site["id"]=="ilha_real_dominada")
    models={}
    for lot in [*lots, {"model":"rt_shepherd_1"}]:
        key=lot["model"]
        name=key.removeprefix("rt_")
        if name.startswith("market_"):
            path="town_centers/taiga_"+name
        elif name.startswith(("straight_", "crossroad_", "corner_", "square_")):
            path="streets/"+name
        else:
            path="houses/taiga_"+name
        root=read_model("trek", "data/trek/structure/village/taiga/"+path+".nbt")
        palette,grid=template(root)
        if key in models or any(not str(b["Name"]).startswith("minecraft:") for b in palette):
            raise ValueError(key)
        models[key]=packed(palette, grid)
    return models


def royal_fleet():
    """Towns and Towers village boats. Only retain the hull and furnishing states."""
    from smp_kingdom import state
    pieces = {
        "royal_escort": ("escort/escort_1", "acf05403fdd7dc72f7a041b882112918f2bf905d7e0ac8053747ee49317025a7"),
        "royal_cutter": ("small_ship/small_ship_3", "a4a93af841e437bbbe469726763a254b2d91d6ec8116b781ca740ca804cb9a96"),
    }
    models = {}
    with zipfile.ZipFile(ROOT / "run/mods/t_and_t-fabric-neoforge-1.13.11.jar") as archive:
        for name, (path, digest) in pieces.items():
            raw = gzip.decompress(archive.read("data/kaisyn/structure/ships/village_ocean/pieces/"+path+".nbt"))
            if hashlib.sha256(raw).hexdigest() != digest:
                raise ValueError("Review changed ship " + name)
            source = nb.File.parse(io.BytesIO(raw))
            palette, grid = template(source)
            palette.append(state("spruce_slab", {"type":"top", "waterlogged":"true"}))
            # Resolve the keel connector to the author's own final_state. No jigsaw entities.
            for cell in source["blocks"]:
                x, y, z = map(int, cell["pos"])
                block = palette[int(cell["state"])]
                if block["Name"] == "minecraft:jigsaw":
                    final = str(cell["nbt"]["final_state"])
                    if final == "minecraft:spruce_slab[type=top,waterlogged=true]":
                        grid[y,z,x] = len(palette)-1
                    elif final != "minecraft:air":
                        raise ValueError(final)
                if block["Name"] == "minecraft:water" or (y > 1 and block["Name"] == "minecraft:air"):
                    grid[y,z,x] = -1
                if name == "royal_cutter" and y == 0 and block["Name"] == "minecraft:air":
                    grid[y,z,x] = -1
            # Keep only the escort cabin's submerged air pockets, not a box of air.
            if name == "royal_escort":
                for cell in source["blocks"]:
                    x, y, z = map(int, cell["pos"])
                    if y == 1 and palette[int(cell["state"])]["Name"] == "minecraft:jigsaw":
                        grid[y,z,x] = next(k for k, b in enumerate(palette) if b["Name"] == "minecraft:air")
            models[name] = packed(palette, grid, keep_air=name == "royal_escort")
    return models


FIELD_PIECES = {
    "mail_archive": "taiga/jobsite/library",
    "mail_chart": "taiga/jobsite/cartography",
    "mail_quills": "taiga/jobsite/archer",
    "grain_wheat": "plains/jobsite/farm",
    "grain_orchard": "plains/jobsite/orchard",
    "grain_pen": "plains/jobsite/pen",
    "grain_harvest": "savanna/jobsite/farm",
    "rose_dyer": "plains/jobsite/shepherd",
    "rose_bed": "taiga/deco/flowerbed",
    "reef_chart": "beach/jobsite/cartographer",
    "marsh_chart": "swamp/jobsite/cartographer",
    "mangrove_weaver": "swamp/jobsite/shepherd",
    "mangrove_shelter": "swamp/house/small_1",
    "tide_fisher": "swamp/jobsite/fishing_hut",
    "tide_chemist": "swamp/jobsite/chemist",
    "tide_vault": "jungle/jobsite/vault",
    "fox_lodge": "taiga/house/small_1",
    "fox_fire": "taiga/deco/campfire_2",
    "season_stall": "jungle/deco/stall_1"
}


def clover_models():
    """Enlarge BOP's existing four-quadrant plant, preserving its alpha and shading."""
    from PIL import Image
    from smp_kingdom import state
    from pathlib import Path
    jar = Path(__file__).resolve().parents[1]/"run/mods/BiomesOPlenty-neoforge-1.21.1-21.1.0.14.jar"
    if hashlib.sha256(jar.read_bytes()).hexdigest() != "5f3c8d752c2e0464eca8c9527d8ffe498129fd37a2fe86a266b64c98371763b1":
        raise ValueError("Review HugeCloverFeature and the petal model before updating BOP")
    with zipfile.ZipFile(jar) as z:
        base = "assets/biomesoplenty/"
        variants = json.loads(z.read(base+"blockstates/huge_clover_petal.json"))["variants"]
        model = json.loads(z.read(base+"models/block/huge_clover_petal.json"))
        def texture(key):
            path = model["textures"][key].split(":")[1]
            return Image.open(io.BytesIO(z.read(base+"textures/"+path+".png"))).convert("RGBA")
        leaf, stem = texture("petal"), texture("stem")
    # The original diagonal stem plane ends at the inside corner of each quadrant.
    # Collapse the transparent columns before scaling so a thin stalk cannot vanish.
    assert stem.getbbox() == (15, 1, 16, 16)
    stalk = stem.crop(stem.getbbox())
    result = {}
    for radius, height in [(6, 6), (9, 10), (12, 13), (16, 16)]:
        part = np.full((height, radius, radius), -1, dtype=int)
        rgba = np.asarray(leaf.resize((radius, radius), Image.Resampling.NEAREST))
        part[-1] = np.where(rgba[:,:,3] == 0, -1, np.digitize(rgba[:,:,0], [145, 184]))
        part[:-1,-1,-1] = np.where(np.asarray(stalk.resize((1,height-1)))[:,0,3], 3, -1)
        def oriented(direction):
            return np.rot90(part, -variants["facing="+direction].get("y",0)//90, axes=(1,2))
        # Placement order from the pinned HugeCloverFeature.place.
        grid = np.block([[oriented("north"), oriented("east")],
                         [oriented("west"), oriented("south")]])
        palette = [state(n,{}) for n in ("dark_oak_leaves","oak_leaves","azalea_leaves","bamboo_block")]
        result[f"clover_{height}"] = packed(palette, grid)
    return result


def tide_grotto():
    root = read_model("ati-structures-vanilla-edition", "data/ati_structures/structure/jungle_grotto.nbt")
    palette, grid = template(root)
    # The single patch on a non-sturdy leaf loses its seagrass on a fluid
    # update. Use the grotto's most frequent native bed at that contact only.
    def indices(name):
        return [i for i,row in enumerate(palette) if row["Name"]=="minecraft:"+name]
    bed = grid[:-1]
    contact = np.isin(grid[1:],indices("seagrass")) & np.isin(bed,indices("oak_leaves"))
    if contact.sum()!=1:
        raise ValueError("Review changed grotto substrate")
    bed[contact] = indices("moss_block")[0]
    # Retain the underground passages but never import payloads or triggers for explosives.
    return packed(palette, grid, keep_air=True)


def field_pieces():
    """Import only the selected village pieces, never the mod's pools or NBT payloads."""
    result = {}
    seen = set()
    for key, style in FIELD_PIECES.items():
        root = read_model(CTOV, "data/ctov/structure/village/"+style+".nbt")
        palette, grid = template(root)
        if root.get("entities") or any(not str(row["Name"]).startswith("minecraft:") for row in palette):
            raise ValueError("Unresolved field model "+style)
        model = packed(palette,grid)
        if max(grid.shape[1:]) > 14 or not len(model["pos"]):
            raise ValueError("Field model outside chunk "+style)
        # Compare geometry through all yaw rotations, independent of palette order.
        mask = grid >= 0
        signature = min((r.shape,r.tobytes()) for r in
                        (np.rot90(mask,k,axes=(1,2)) for k in range(4)))
        if signature in seen:
            raise ValueError("Repeated field layout "+style)
        seen.add(signature)
        result[key] = model
    return result


def rural_models():
    """Read the authored junctions. Never copy mobs, inventories or command NBT."""
    from smp_kingdom import state
    inventory = json.loads((ROOT/"docs/smp/references/mod-research/inventory.json").read_text("utf8"))

    def installed(jar, path):
        file = ROOT/"run/mods"/jar
        with file.open("rb") as stream:
            if hashlib.file_digest(stream,"sha256").hexdigest() != inventory[jar]["sha256"]:
                raise ValueError("Review changed "+jar)
        with zipfile.ZipFile(file) as archive:
            return nb.File.parse(io.BytesIO(gzip.decompress(archive.read(path+".nbt"))))

    def resolved(root):
        palette, grid = template(root)
        for b in root["blocks"]:
            if palette[b["state"]]["Name"]!="minecraft:jigsaw":
                continue
            x,y,z = map(int,b["pos"])
            final = str(b["nbt"]["final_state"])
            if final == "minecraft:structure_void":
                grid[y,z,x] = -1
                continue
            if final == "minecraft:cobblestone_stairs[facing=east,half=bottom,shape=straight,waterlogged=false]":
                grid[y,z,x] = len(palette)
                palette.append(state("cobblestone_stairs", dict(facing="east",half="bottom",
                                                                shape="straight",waterlogged="false")))
                continue
            if final in {"biomeswevegone:skyris_planks", "biomeswevegone:willow_log",
                         "minecraft:stripped_dark_oak_log", "minecraft:jungle_fence"}:
                grid[y,z,x] = len(palette)
                palette.append(nb.Compound(Name=nb.String(final)))
                continue
            if final not in {"minecraft:gold_block","minecraft:glowstone","minecraft:air","minecraft:grass_block",
                             "minecraft:stone","minecraft:dirt"}:
                raise ValueError(final)
            grid[y,z,x] = len(palette)
            palette.append(state(final.split(":")[1],{}))
        return palette, grid

    jar = "MoogsVoyagerStructures-universal-1.21-5.2.1.jar"
    path = "data/mvs/structure/1_21_0/cartographer_tower/"
    base, tower = resolved(installed(jar,path+"base"))
    roof, cap = resolved(installed(jar,path+"top"))
    # Matching up_west and down_west at (10,47,10) and (10,0,10).
    assert tower.shape==(48,21,22) and cap.shape==(10,21,22)
    joined = np.concatenate((tower, np.where(cap<0,-1,cap+len(base))))
    models = {"mail_tower":packed([*base,*roof],joined)}
    cart = installed("dungeons-and-taverns-v4.4.4.jar",
                     "data/nova_structures/structure/tavern/tavern_event_trader_car_cartographer")
    models["mail_cart"] = packed(*resolved(cart))
    tent = installed("t_and_t-fabric-neoforge-1.13.11.jar",
                     "data/kaisyn/structure/outpost/camps/savanna_plateau/side/tent_savanna_plateau_3")
    fold = installed("create_ltab-4.1.1.jar","data/create_ltab/structure/pillage/houses/plains_animal_pen_1")
    if tent.get("entities") or fold.get("entities"):
        raise ValueError("Unexpected savanna camp entities")
    # The chest has an outpost loot payload. packed keeps only its state.
    palette, canvas = resolved(tent)
    if canvas.shape!=(5,9,9) or palette[int(canvas[0,3,4])]["Name"]!="minecraft:chest":
        raise ValueError("Review the brush chest")
    models["savanna_shelter"] = packed(palette,np.pad(canvas,((1,0),(0,0),(0,0)),constant_values=-1))
    palette, rails = template(fold)
    gate=next(b for b in fold["blocks"] if list(b["pos"])==[0,1,2])
    if gate["nbt"]["final_state"]!="minecraft:oak_fence_gate[facing=east,in_wall=false,open=false,powered=false]":
        raise ValueError("Review the pen gate")
    rails[1,2,0]=len(palette)
    palette.append(state("oak_fence_gate",dict(facing="east",in_wall="false",open="false",powered="false")))
    rails[0]=-1
    models["savanna_fold"] = packed(palette,rails[:2])
    mill = installed("create_ltab-4.1.1.jar","data/create_ltab/structure/big_windmill")
    palette, grid = resolved(mill)
    # The source fixes an open door across the side passage. Its original
    # closing plane points at a wall. Keep both halves on the existing sill.
    for y,half in ((1,"lower"),(2,"upper")):
        block=palette[int(grid[y,14,23])]
        props=block["Properties"]
        if (block["Name"]!="minecraft:spruce_door" or props["half"]!=half
                or props["facing"]!="west" or props["open"]!="true"):
            raise ValueError("Review the side entrance of big_windmill")
        grid[y,14,23]=len(palette)
        palette.append(state("spruce_door",dict(half=half,hinge="left",powered="false",open="false",facing="south")))
    models["grain_mill"] = packed(palette,grid)
    workshop = installed("create_ltab-4.1.1.jar",
                         "data/create_ltab/structure/pillage/houses/plains_medium_house_3")
    palette, grid = resolved(workshop)
    # The two gearboxes below the crank and millstone must survive the import.
    for x, machine in ((3,"hand_crank"),(4,"millstone")):
        top, bottom = int(grid[1,4,x]), int(grid[0,4,x])
        if (min(top,bottom)<0 or palette[top]["Name"] != "create:"+machine
                or palette[bottom]["Name"] != "create:gearbox"
                or palette[bottom]["Properties"]["axis"] != "z"):
            raise ValueError("Review Create workshop transmission")
    models["grain_workshop"] = packed(palette,grid)
    models["grain_grist"] = packed(*template(read_model(CTOV,"data/ctov/structure/village/plains/jobsite/windmill.nbt")))
    stable = read_model("trek","data/trek/structure/village/plains/houses/plains_stable_1.nbt")
    models["mail_stable"] = packed(*template(stable))
    bwg = "Oh-The-Biomes-Weve-Gone-NeoForge-2.6.4.jar"
    village = "data/biomeswevegone/structure/village/"
    for name, path in (("mail_lamp", "skyris/skyris_lamp_1"),
                       ("grain_lamp", "salem/salem_lamp_1")):
        models[name] = packed(*resolved(installed(bwg, village+path)))
    for name, jar, path in (
            ("tide_reed_light", bwg, village+"swamp/swamp_lamp_1"),
            ("tide_oak_light", bwg, village+"pumpkin_patch/pumpkin_patch_lamp_1"),
            ("tide_torch_light", "t_and_t-fabric-neoforge-1.13.11.jar",
             "data/kaisyn/structure/village/jungle_tribal/jungle_lamp_1")):
        models[name] = packed(*resolved(installed(jar, path)))
    # The surrounding empty volume holds jigsaw connectors, not paving.
    for name, jar, path in (
            ("mail_road", bwg, village+"skyris/streets/skyris_straight_03"),
            ("grain_road", "create_ltab-4.1.1.jar", "data/create_ltab/structure/pillage/streets/straight_04")):
        palette, grid = resolved(installed(jar, path))
        street = grid[:1] if name == "mail_road" else grid[:1, :, :3]
        if any(i < 0 or str(palette[int(i)]["Name"]) not in {
                "minecraft:dirt", "minecraft:dirt_path", "minecraft:polished_andesite"} for i in street.flat):
            raise ValueError("Review paving in "+path)
        models[name] = packed(palette, street)
    for role, house in {"postmaster":"cartographer_house_1", "rider":"small_house_3",
                        "sorters":"small_house_4", "pilot":"small_house_5"}.items():
        house = installed("Oh-The-Biomes-Weve-Gone-NeoForge-2.6.4.jar",
                          "data/biomeswevegone/structure/village/skyris/houses/skyris_"+house)
        models["mail_"+role] = packed(*resolved(house))
    for role, house in {"reapers":"medium_house_2","shepherd":"small_house_1",
                        "miller":"small_house_2"}.items():
        house = installed("create_ltab-4.1.1.jar","data/create_ltab/structure/pillage/houses/plains_"+house)
        models["grain_"+role] = packed(*resolved(house))
    return models


def validate_tide_plan(models):
    """Catch overwritten cells before importing the coastal templates."""
    plan = json.loads((ROOT/"src/main/resources/data/tpirateswg/tide_coast.json").read_text("utf8"))
    # Water, paths and houses translate together. The ship and summit vary separately.
    groups = {"peak": {}, "sea": {}, "port": {}, "cavern": {}}
    for p in plan["pieces"]:
        name = p["model"]
        group = groups.get(p["zone"], groups["port"])
        model = models[name]
        w, _, l = map(int, model["size"])
        for index in model["pos"]:
            y, rem = divmod(int(index), w*l)
            z, x = divmod(rem, w)
            width, length = w, l
            for _ in range(p["turn"]):
                x, z, width, length = length-1-z, x, length, width
            at = (p["x"]+x-width//2, p["y"]+y, p["z"]+z-length//2)
            if at in group:
                raise ValueError(f"{name} overwrites {group[at]} at {at}")
            group[at] = name
    drift = plan["harborDrift"]
    offsets = {"cavern": range(-3,4), "peak": [0], "sea": range(-9, 10),
               "port": range(plan["harborOffset"]-drift, plan["harborOffset"]+drift+1)}
    occupied = {}
    for zone, cells in groups.items():
        for x, y, z in cells:
            for dx in offsets[zone]:
                if -24 <= x+dx < 24 and -24 <= z-plan["grottoZ"] < 24:
                    raise ValueError(f"{cells[x,y,z]} encroaches on tide_grotto at offset {dx}")
                other = occupied.setdefault((x+dx, y, z), zone)
                if other != zone:
                    raise ValueError(f"{cells[x,y,z]} collides with {other} at offset {dx}")


def tide_models(vault=None):
    """Private, individual templates. Retain the authored junction finishes only."""
    from smp_kingdom import state
    inventory = json.loads((ROOT/"docs/smp/references/mod-research/inventory.json").read_text("utf8"))
    result = {}

    def add(key, obj):
        palette, grid = template(obj)
        for block in obj["blocks"]:
            if palette[int(block["state"])]["Name"] != "minecraft:jigsaw":
                continue
            x,y,z = map(int,block["pos"])
            raw = str(block["nbt"]["final_state"]).removeprefix("minecraft:")
            name, _, values = raw.partition("[")
            if name in ("air","structure_void"):
                grid[y,z,x] = -1
                continue
            if key=="vault_stairs" and name in ("end_stone_brick_stairs","end_stone_bricks"):
                name = name.replace("end_stone_brick","stone_brick")
                values = values.replace(" ","")
            elif name not in ("campfire","spruce_slab","spruce_trapdoor","jungle_planks"):
                raise ValueError(raw)
            grid[y,z,x] = len(palette)
            palette.append(state(name,dict(pair.split("=") for pair in values.rstrip("]").split(",") if pair)))
        for row in palette:
            if key=="vault_stairs":
                material = str(row["Name"]).removeprefix("minecraft:")
                finish = {"purpur_block":"stone_bricks","purpur_stairs":"stone_brick_stairs",
                          "purpur_slab":"stone_brick_slab","end_stone_brick_stairs":"stone_brick_stairs"}
                if material in finish:
                    row["Name"] = nb.String("minecraft:"+finish[material])
            # These two mods are not runtime dependencies of the lite client.
            replace = {"air":"air","luminousworld:palm_log":"jungle_log","luminousworld:palm_leaves":"jungle_leaves",
                       "fishermans_haven:rusty_chain":"chain"}.get(str(row["Name"]))
            if replace:
                row["Name"] = nb.String("minecraft:"+replace)
            if replace == "chain":
                props = row["Properties"]
                direction = str(props.pop("facing"))
                props["axis"] = nb.String({"west":"x","east":"x","north":"z","south":"z"}[direction])
            if key in ("cloth","fruit","fish"):
                tint = {"cloth":"red","fruit":"blue","fish":"red"}[key]
                row["Name"] = nb.String(str(row["Name"]).replace("yellow_",tint+"_").replace("brown_wool",tint+"_wool"))
            if key == "trident":
                name = str(row["Name"]).removeprefix("minecraft:")
                if name in ("mossy_stone_bricks","stone_bricks","mossy_cobblestone","cobblestone"):
                    row["Name"] = nb.String("minecraft:calcite" if "mossy" in name else "minecraft:polished_diorite")
                for suffix in ("stairs","wall","slab"):
                    if name.endswith("_"+suffix) and "prismarine" not in name:
                        row["Name"] = nb.String("minecraft:diorite_"+suffix)
        # Preserve deck slabs, posts, openings and the original silhouette.
        # Only swap the material on the upper courses of each imported building.
        if key in ("pilot","forge","watch","wheel","inn","charts","angler"):
            roof = {"pilot":5,"forge":6,"watch":11,"wheel":10,"inn":8,"charts":10,"angler":8}[key]
            for index, row in enumerate(list(palette)):
                material = str(row["Name"]).removeprefix("minecraft:")
                if material in ("spruce_slab","spruce_stairs","jungle_slab","jungle_stairs"):
                    replacement = ("brick_" if key in ("pilot","wheel","inn","charts") else "cut_copper_")+material.split("_")[-1]
                    layer = grid[roof:]
                elif material in ("oak_planks","stripped_jungle_log"):
                    replacement = "calcite" if key in ("forge","watch") else "smooth_sandstone"
                    layer = grid[2:roof]
                else:
                    continue
                layer[layer==index] = len(palette)
                palette.append(state(replacement,dict(row.get("Properties",{})) if "_" in material
                                     and material.endswith(("_slab","_stairs")) else {}))
        if any(not str(row["Name"]).startswith("minecraft:") for row in palette):
            raise ValueError("Unresolved tide block "+key)
        result["tide_"+key] = packed(palette,grid,keep_air=key=="corsair")

    def read(file, digest, paths):
        with file.open("rb") as stream:
            if hashlib.file_digest(stream,"sha256").hexdigest() != digest:
                raise ValueError("Review new tide source "+file.name)
        with zipfile.ZipFile(file) as archive:
            for key,path in paths.items():
                add(key,nb.File.parse(io.BytesIO(gzip.decompress(archive.read(path+".nbt")))))

    read(ROOT/"run"/LIB/"tidal-towns.jar","349ab80789a83bca9dd9fc1d9f9244962b808ff358a27eba465fe93a081d35a4",
         {key:"data/joshie/structure/village/ocean/"+path for key,path in {
             "bazaar":"pieces/market","boathouse":"pieces/double_house",
             "charts":"houses/cartographer_tower","angler":"houses/fisherman_hut",
             "pilot":"houses/small_house1","watch":"houses/tower_1","wheel":"houses/waterwheel_house",
             "forge":"houses/weaponsmith","quay":"pieces/large_platform_1",
             "jetty":"roads/straight_pieces_1","gangway":"roads/wonky_1"}.items()})
    for jar,paths in {
        "dungeons-and-taverns-v4.4.4.jar":{"vault_stairs":"data/nova_structures/structure/end_castle/bridge/stairs_slope_b_2"},
        "seadwellers-1.0.0-neoforge-1.21.1.jar":{"trident":"data/seadwellers/structure/statue"},
        "aquamirae-neoforge-1.21.1-7.2.13.jar":{"corsair":"data/aquamirae/structure/pirate_ship"},
        "fishermans_haven-3.0507-neoforge-1.21.1.jar":{"lantern":"data/fishermans_haven/structure/lighthouse"},
        "Luminous Overworld V1.5.52 -NeoForge 1.21.1.jar":{
            "palm"+str(i):"data/luminousworld/structure/"+variant
            for i,variant in enumerate(("bigwildpalm1","bigwildpalm2","smallwildpalm1","smallwildpalm2",
                                        "smallwildpalm3","smallwildpalm4"))}
    }.items():
        read(ROOT/"run/mods"/jar,inventory[jar]["sha256"],paths)
    for key,path in {"inn":"beach/house/mid_2",
                     "cloth":"desert/deco/stall","fruit":"desert/deco/stall_2","fish":"jungle/deco/stall_1",
                     "lane":"beach/roads/straight","lamp":"beach/deco/lamp_2"}.items():
        add(key,read_model(CTOV,"data/ctov/structure/village/"+path+".nbt"))

    return result


def prepare():
    inventory = json.loads((ROOT / "docs/smp/references/mod-research/inventory.json").read_text("utf8"))
    models = nb.File()
    models.update(field_pieces())
    from ilha02_flash_assets import models as flash02_models
    models.update(flash02_models(ROOT))
    models.update(rural_models())
    from ilha_do_japao import models as japanese_village
    models.update(japanese_village())
    models.update(tide_models(models["tide_vault"]))
    models.update(clover_models())
    from ilha_dos_estaleiros_abandonados import model as drydock
    models["wreck_drydock"] = drydock()
    wreck_jar=ROOT/"run/mods/lithostitched-1.8.1-neoforge-21.1.jar"
    with wreck_jar.open("rb") as stream:
        if hashlib.file_digest(stream,"sha256").hexdigest()!=inventory[wreck_jar.name]["sha256"]:
            raise ValueError("Review the degraded ship")
    with zipfile.ZipFile(wreck_jar) as archive:
        root=nb.File.parse(io.BytesIO(gzip.decompress(archive.read(
            "overlay.breaks_seed_parity/data/minecraft/structure/shipwreck/with_mast_degraded.nbt"))))
        if root.get("entities"):
            raise ValueError("Unexpected ship entities")
        palette,grid=template(root)
        models["wreck_mast"]=packed(palette,grid[:13])
    from smp_clover import models as reference_clovers
    models.update(reference_clovers())
    models["tide_grotto"] = tide_grotto()
    models.update(royal_fleet())
    models.update(royal_quarter())
    from smp_hobbit import village, ridge_variants
    models["shire"]=village()
    models["coliseum"]=coliseum()
    name = "MoogsVoyagerStructures-universal-1.21-5.2.1.jar"
    jar = ROOT / "run/mods" / name
    with jar.open("rb") as stream:
        if hashlib.file_digest(stream, "sha256").hexdigest() != inventory[name]["sha256"]:
            raise ValueError("Review changed Moog's Voyager Structures")
    with zipfile.ZipFile(jar) as archive:
        trees={}
        for name in ("medium_dark_oak_tree","medium_dark_oak_tree_2"):
            raw=archive.read(f"data/mvs/structure/1_21_0/nature/{name}.nbt")
            root=nb.File.parse(io.BytesIO(gzip.decompress(raw)))
            if root.get("entities") or any("nbt" in b for b in root["blocks"]):
                raise ValueError("Unexpected tree content")
            trees[name]=packed(*template(root))
            models[name]=trees[name]
        ridge_variants(models["shire"],trees)
        for size in ("small","medium"):
            raw=archive.read(f"data/mvs/structure/1_21_0/nature/{size}_oak_tree.nbt")
            root=nb.File.parse(io.BytesIO(gzip.decompress(raw)))
            if root.get("entities") or any("nbt" in cell for cell in root["blocks"]):
                raise ValueError("Unexpected grain grove data")
            models["grain_oak_"+size]=packed(*template(root))
        raw = archive.read("data/mvs/structure/1_21_0/houses/barn.nbt")
        palette, grid = template(nb.File.parse(io.BytesIO(gzip.decompress(raw))))
        assert grid.shape == (10, 18, 15)
        # The mob jigsaw occupies a floor tile. Replace it without a pool or entity.
        assert palette[int(grid[1,7,8])]["Name"] == "minecraft:jigsaw"
        grid[1,7,8] = next(i for i,p in enumerate(palette) if p["Name"] == "minecraft:spruce_planks")
        models["campos_barn"] = packed(palette, grid)
    # The separate jetty of the author's hut, including its own ladder and stair flight.
    from pathlib import Path
    dock_path = Path("F:/Structure Pack/fishing-hut.nbt")
    if hashlib.sha256(dock_path.read_bytes()).hexdigest() != "512453e2b79dc8ce26b673189d2f97737e5540c82c35b85cad5bd059b58c6442":
        raise ValueError("Review the mill quay")
    hut=nb.load(dock_path)
    palette, grid=template(hut)
    pier=grid[:6,18:30,5:12].copy()
    for index in np.unique(pier[0]):
        if index<0:
            continue
        entry=palette[int(index)]
        if entry["Name"]!="minecraft:spruce_slab":
            raise ValueError("Unexpected submerged quay cell")
        entry["Properties"]["waterlogged"]=nb.String("true")
    models["grain_quay"]=packed(palette,pier)
    if len(models["grain_quay"]["pos"])!=111:
        raise ValueError("Incomplete mill quay")
    # Small terrain-fit encounters. Both Trek pieces have their ground layer at y=0.
    for key, path in {"wood_camp":"medium/camp_2", "garden_ruin":"common/ruine_5"}.items():
        root = read_model("trek", "data/trek/structure/overworld/"+path+".nbt")
        palette, grid = template(root)
        if root.get("entities") or any(b["nbt"].get("id") != "minecraft:campfire" or b["nbt"].get("Items") for b in root["blocks"] if "nbt" in b):
            raise ValueError("Unexpected data in "+path)
        models[key] = packed(palette, grid)
    for key,style in {
        "bard":"plains/deco/bard_house", "apiary":"plains/deco/beekeeper",
        "picnic":"plains/deco/picnic_mat", "archery":"plains/jobsite/archery_range",
        "villa":"beach/house/big_1", "bungalow":"beach/house/big_3",
        "orchard":"jungle/jobsite/orchard", "lodge":"mountain/house/big_1",
        "bandstand":"plains/jobsite/gazebo", "coop":"plains/jobsite/chicken_coop",
        "hall":"plains/house/med_2", "cottage":"plains/house/small_1",
        "loft":"plains/house/small_2", "hut":"plains/house/small_3",
        "duplex":"plains/house/big_2", "books":"plains/jobsite/library",
        "maps":"plains/jobsite/cartography", "alehouse":"plains/jobsite/tavern",
        "sea_hut":"beach/house/small_1", "sea_pair":"beach/house/small_2",
        "sea_loft":"beach/house/small_3", "sea_inn":"beach/house/big_2",
        "fishing":"beach/jobsite/fishing_hut", "sea_books":"beach/jobsite/library",
        "sea_orchard":"beach/jobsite/orchard"
    }.items():
        root = read_model(CTOV,"data/ctov/structure/village/"+style+".nbt")
        palette,grid = template(root)
        for i,entry in enumerate(palette):
            block = str(entry["Name"])
            if block in ("etched:etching_table","etched:album_jukebox","etched:radio","muffins_picnic:red_picnic_basket"):
                substitute = {"etched:etching_table":"crafting_table", "etched:album_jukebox":"jukebox",
                              "etched:radio":"note_block", "muffins_picnic:red_picnic_basket":"barrel"}[block]
                palette[i] = nb.Compound(Name=nb.String("minecraft:"+substitute))
            elif block in ("incubation:hay_nest", "spell_engine:spell_binding"):
                substitute = "hay_block" if key=="coop" else "jukebox"
                palette[i] = nb.Compound(Name=nb.String("minecraft:"+substitute))
            elif block == "archers:archers_workbench":
                palette[i] = nb.Compound(Name=nb.String("minecraft:fletching_table"))
            elif block == "village_taverns:barrel":
                palette[i] = nb.Compound(Name=nb.String("minecraft:barrel"))
            elif not block.startswith("minecraft:"):
                raise ValueError((style,block))
        models[key] = packed(palette,grid)
    # Resolve the active CTOV town-center pools and validate their road sockets.
    # The private snapshot does not install CTOV's global Lithostitched modifiers.
    from smp_island_packs import source
    with zipfile.ZipFile(source(CTOV)) as ctov:
        for style in ("plains","beach"):
            pool=json.loads(ctov.read(f"data/ctov/worldgen/template_pool/village/{style}/town_centers.json"))
            center, = pool["elements"]
            name=center["element"]["location"].replace("ctov:","")
            data=read_model(CTOV, "data/ctov/structure/"+name+".nbt")
            palette, grid=template(data)
            roads=[tuple(map(int,b["pos"])) for b in data["blocks"]
                   if b.get("nbt",{}).get("pool")==f"ctov:village/{style}/roads"]
            half=grid.shape[1]//2
            assert set(roads)=={(0,1,half),(half*2,1,half),(half,1,0),(half,1,half*2)}
            models[style+"_center"]=packed(palette,grid)
    for key,(pack,ns,path) in EXTRA.items():
        source = read_model(pack, f"data/{ns}/structure/{path}.nbt")
        palette, grid = template(source)
        for i, block in enumerate(palette):
            name = str(block["Name"])
            if name.startswith("minecraft:"):
                continue
            if name.startswith("farmersdelight:"):
                material = {"stove":"smoker","cooking_pot":"cauldron","canvas_rug":"white_carpet",
                            "rope":"chain","cutting_board":"oak_pressure_plate","skillet":"heavy_weighted_pressure_plate",
                            "stuffed_pumpkin_block":"pumpkin"}.get(name.split(":")[1],
                            "cake" if name.endswith("_block") else "barrel")
            elif name=="sawmill:sawmill":
                material="stonecutter"
            elif name.startswith("create:"):
                print("Mill visual conversion", name)
                material="oak_log" if name.endswith("shaft") else "spruce_planks"
            else:
                raise ValueError((path,name))
            palette[i] = nb.Compound(Name=nb.String("minecraft:"+material))
        models[key] = packed(palette,grid)
    # The hillside now also references CTOV models loaded above.
    validate_tide_plan(models)
    target = ROOT / "run" / LIB / "salmoura.nbt"
    target.parent.mkdir(parents=True, exist_ok=True)
    tmp = target.with_suffix(".nbt.tmp")
    models.save(tmp, gzipped=True)
    if set(nb.load(tmp)) != set(models):
        raise ValueError("Incomplete Salmoura library")
    tmp.replace(target)
    print(target, list(models))


if __name__ == "__main__":
    prepare()

