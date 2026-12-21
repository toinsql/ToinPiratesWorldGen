"""Generate the private structure library for ilha-01's Mar Claro landmarks."""
from __future__ import annotations

import argparse
import io
import json
import math
from pathlib import Path
from zipfile import ZipFile

import nbtlib as nb
import build_sky_hell_nbt as shared
from build_sky_hell_nbt import b, find_jar, pack_model, read_blocks_from_nbt

ROOT = Path(__file__).resolve().parents[1]
LIBRARY = "sky_hell_ilha_01"
WDA = "DungeonsArise"
TT = "t_and_t"
CTOV = "ct-overhaul-village.zip"
STRUCTORY = "structory.zip"
MVS = "MoogsVoyagerStructures"
MED = "village/exclusives/mediterranean/houses/regular/"
SOURCES = {
    "claro_porto_deposito": (CTOV, "village/beach/jobsite/warehouse"),
    "claro_porto_tenda": (WDA, "merchant_campsite/merchant_campsite_tent_1"),
    "claro_aero_observatorio": (TT, "outpost/towers/exclusives/tudor/base_plate"),
    "claro_aero_oficina": (TT, "outpost/camps/wooded_badlands/side/kitchen"),
    "claro_aero_suprimentos": (STRUCTORY, "harvest/camp/barrels"),
    "claro_ouro_arquivo": (TT, MED + "med_cartographer_1"),
    "claro_ouro_forja": (TT, MED + "med_armorer_and_weaponsmith_1"),
    "claro_ouro_hospedaria": (TT, MED + "med_large_house_3"),
    "claro_ouro_boticario": (TT, MED + "med_small_house_4"),
    "claro_ouro_estalagem": (TT, MED + "med_medium_house_2"),
    "claro_ouro_biblioteca": (TT, MED + "med_library_1"),
    "claro_ouro_lapidador": (CTOV, "village/desert_oasis/jobsite/jewelry_shop"),
    "claro_anel_pavilhao": (CTOV, "village/plains/jobsite/gazebo"),
    "claro_anel_abrigo": (TT, "village/meadow_swiss/houses/meadow_small_house_2"),
    "claro_anel_calendario": (STRUCTORY, "outcast_villager/sundial"),
    "claro_deus_ofertas": (STRUCTORY, "harvest/manor2/amethyst_shrine"),
    "claro_deus_pouso": (TT, "village/exclusives/mediterranean/town_centers/med_meeting_point_1"),
    "claro_arco_jardim": (CTOV, "village/jungle/jobsite/flower_farm"),
    "claro_arco_mirante": (MVS, "1_21_0/well/wells/acacia_well"),
}


def put(cells, x, y, z, name, **properties):
    cells[x, y, z] = b("minecraft:" + name, **properties)


def archive(game, source):
    if source.endswith(".zip"):
        return game / "config/tpirateswg/smp-structures/ilhas" / source
    return find_jar(source)


def extract(game, name):
    source, suffix = SOURCES[name]
    with ZipFile(archive(game, source)) as z:
        members = [n for n in z.namelist() if n.endswith("/" + suffix + ".nbt")]
        if len(members) != 1:
            raise ValueError(f"Expected a unique source for {name}: {members}")
        _, template = read_blocks_from_nbt(z.read(members[0]))
    if name.startswith("claro_ouro_"):
        return gold_palette(template)
    return template


def gold_palette(template):
    """Unify the city's materials across architecturally distinct templates."""
    blocks = {
        "terracotta": "smooth_quartz", "white_terracotta": "calcite",
        "orange_terracotta": "chiseled_quartz_block", "brown_terracotta": "polished_diorite",
        "yellow_terracotta": "gold_block", "red_terracotta": "cut_copper",
        "sandstone": "calcite", "smooth_sandstone": "smooth_quartz",
        "cut_sandstone": "polished_diorite", "cobblestone": "polished_diorite",
        "sandstone_stairs": "quartz_stairs", "smooth_sandstone_stairs": "smooth_quartz_stairs",
        "sandstone_slab": "quartz_slab", "oak_planks": "birch_planks",
        "glass_pane": "yellow_stained_glass_pane", "glass": "yellow_stained_glass",
    }
    return {p: (("minecraft:" + blocks[s[0][10:]], s[1]) if s[0][10:] in blocks else s)
            for p, s in template.items()}


def trim_to_registry(cells, registry):
    swaps = {"pale_oak_planks": "birch_planks",
             "pale_moss_carpet": "moss_carpet", "short_dry_grass": "short_grass"}
    result = {}
    for p, (name, properties) in cells.items():
        if not name.startswith("minecraft:"):
            continue
        name = name[10:]
        if name.endswith("_shelf"):
            name, properties = "bookshelf", ()
        elif name in swaps:
            name, properties = swaps[name], ()
        if name in registry and name not in {"air", "jigsaw", "barrier", "light",
                                             "structure_block", "spawner", "trial_spawner", "water", "lava"}:
            result[p] = ("minecraft:" + name, properties)
    return result


def wda_ship(key, count):
    result = {}
    with ZipFile(find_jar(WDA)) as z:
        for index in range(count):
            offset_x, offset_z = ((0, 0), (32, 0), (32, 32), (0, 32))[index % 4]
            offset_y = 32 * (index // 4)
            _, piece = read_blocks_from_nbt(z.read(
                f"data/dungeons_arise/structure/{key}/{key}_part_{index}.nbt"))
            result.update({(x + offset_x, y + offset_y, z + offset_z): material
                           for (x, y, z), material in piece.items()})
    return result


def floor(cells, left, right, back, front, y, material):
    for x in range(left, right + 1):
        for z in range(back, front + 1):
            put(cells, x, y, z, material)


def nautical_crane(cells, x, z, start):
    for y in range(start, start + 18):
        put(cells, x, y, z, "stripped_dark_oak_log", axis="y")
        if y % 5 == 1:
            put(cells, x, y, z + 1, "waxed_copper_block")
    for dx in range(20):
        put(cells, x + dx, start + 17, z, "stripped_spruce_log", axis="x")
        if dx < 10:
            put(cells, x + dx, start + 9 + dx // 2, z, "stripped_spruce_log", axis="x")
    for y in range(start + 5, start + 17):
        put(cells, x + 18, y, z, "chain", axis="y")
    put(cells, x + 18, start + 4, z, "lantern", hanging="true")


def wayfinding(cells):
    boards = [
        (-27, "cyan_concrete", ("01110","11111","01110","00100","01110")),  # Aeronauts
        (-14, "gold_block", ("11111","10001","10101","10101","11111")),  # Gold City
        (-1, "orange_concrete", ("01110","11011","10001","11011","01110")),  # Ring
        (12, "ochre_froglight", ("10101","01110","11111","01110","10101")),  # Sun court
        (25, "magenta_concrete", ("01110","11011","10001","10001","10001")),  # Rainbow
    ]
    for cx, color, lines in boards:
        for row, line in enumerate(lines):
            for index, lit in enumerate(line):
                put(cells,cx+index-2,8-row,-14,color if lit=="1" else "stripped_dark_oak_wood",
                    **({"axis":"y"} if lit!="1" or color=="ochre_froglight" else {}))
        put(cells,cx,2,-13,"spruce_wall_sign",facing="south",waterlogged="false")


def port():
    cells = {}
    floor(cells, -35, 35, -19, 17, 0, "spruce_planks")
    floor(cells, -13, 14, -9, 12, 0, "smooth_quartz")
    for x1, x2 in ((-31, -21), (21, 31)):
        floor(cells, x1, x2, 18, 47, 0, "spruce_planks")
        for z in (20, 28, 36, 46):
            for x in (x1, x2):
                put(cells, x, 1, z, "stripped_dark_oak_log", axis="y")
                put(cells, x, 2, z, "lantern")
    for side in (-1, 1):
        for i in range(4):
            x = side * (12 + 5 * i)
            for y in range(1, 6):
                put(cells, x, y, -15, "quartz_pillar", axis="y")
            put(cells, x, 4, -13, "chain", axis="y")
            put(cells, x, 3, -13, "lantern", hanging="true")
    for x in range(-32, 33):
        put(cells, x, 6, -15, "waxed_cut_copper_slab", type="top")
    for x in (-27,-14,-1,12,25):
        for y in range(1,8):
            put(cells,x,y,-14,"stripped_dark_oak_log",axis="y")
    wayfinding(cells)
    for x, z in ((-16, 11), (15, 11), (-18, -6), (18, -6)):
        put(cells,x,1,z,"barrel",facing="up",open="false")
    nautical_crane(cells, 24, 21, 1)
    ship = wda_ship("heavenly_conqueror", 4)
    for (x,y,z), material in ship.items():
        cells[x + 28,y + 2,z + 24] = material
    # The dock and ship share one placement and elevation. The gangway lands inside the deck.
    for x in range(25,66):
        y=min(13,(x-25)//2)
        for z in range(43,48):
            put(cells,x,y,z,"spruce_planks")
            if 40<=x<=54 and 44<=z<=46:
                cells.pop((x,y+1,z),None)
                cells.pop((x,y+2,z),None)
        if x<52:
            for z in (43,47):
                put(cells,x,y+1,z,"spruce_fence")
    # Maintenance fingers grow directly out of the pier and cover the four approach directions.
    for side in (-1,1):
        for distance in range(20,87):
            for x in range(-3,4):
                put(cells,x,0,side*distance,"spruce_planks")
            if distance%9==0:
                put(cells,-3,1,side*distance,"lantern")
        for distance in range(36,92):
            for z in range(-3,4):
                put(cells,side*distance,0,z,"spruce_planks")
            if distance%9==0:
                put(cells,side*distance,1,3,"lantern")
    # A short cross-pier links the center finger to the two sheltered docking slips.
    for z in range(29,33):
        for x in range(-25,26):
            put(cells,x,0,z,"spruce_planks")
    return cells


def hangar():
    cells = {}
    for z in range(-37,67):
        for x in range(-5,6):
            put(cells,x,0,z,"polished_andesite" if abs(x)>3 else "smooth_stone")
        if z % 8 == 0:
            put(cells,0,0,z,"white_concrete")
            for x in (-7,7):
                put(cells,x,0,z,"sea_lantern")
    floor(cells,-25,25,-34,13,0,"spruce_planks")
    for original in (-29,-18,-7,5,12):
        z=original
        for x in (-23,23):
            for y in range(1,12):
                put(cells,x,y,z,"stripped_dark_oak_log",axis="y")
        for x in range(-24,25):
            height=13+min(13,(24-abs(x))//2)
            put(cells,x,height-1,z,"stripped_spruce_log",axis="x")
            if z==12 and abs(x)>8:
                put(cells,x,2,z,"waxed_exposed_copper")
        for x in (-15,15):
            put(cells,x,12,z,"chain",axis="y")
            put(cells,x,11,z,"lantern",hanging="true")
    for x in range(-25,26):
        y=13+min(13,(25-abs(x))//2)
        for z in range(-34,14):
            if abs(x)==25 or z in (-34,13):
                put(cells,x,y,z,"waxed_cut_copper_slab",type="top")
            else:
                put(cells,x,y,z,"waxed_weathered_cut_copper")
    for x,z,item in ((18,-16,"smithing_table"),(20,-14,"crafting_table"),
                       (17,-11,"grindstone"),(18,-5,"barrel"),(21,0,"barrel"),(18,5,"barrel")):
        put(cells,x,1,z,item)
    return cells


def scout_balloon():
    cells={}
    for x in range(-10,11):
        for y in range(8,26):
            for z in range(-13,14):
                outer=(x/10)**2+((y-17)/9)**2+(z/13)**2
                inner=(x/9)**2+((y-17)/8)**2+(z/12)**2
                if outer<=1 and inner>=1:
                    put(cells,x,y,z,"white_wool" if z%6<3 else "light_blue_wool")
    for x in (-3,3):
        for z in (-4,4):
            for y in range(2,10):
                put(cells,x,y,z,"chain",axis="y")
    floor(cells,-4,4,-5,5,0,"spruce_planks")
    for x in range(-4,5):
        for z in range(-5,6):
            if abs(x)==4 or abs(z)==5:
                put(cells,x,1,z,"spruce_fence")
    put(cells,0,1,-4,"barrel",facing="up",open="false")
    return cells


def dock_ship():
    return wda_ship("heavenly_rider",8)


def gold_exchange():
    """Open assay hall with a central strongroom behind the trading floor."""
    cells={}
    for x in range(-25,26):
        for z in range(-21,22):
            if abs(x)<=21 or abs(z)<=16:
                put(cells,x,0,z,"smooth_quartz" if (x+z)%9 else "gold_block")
    for x in (-22,-14,14,22):
        for z in (-18,-6,6,18):
            for y in range(1,14):
                put(cells,x,y,z,"quartz_pillar",axis="y")
            put(cells,x,13,z,"gold_block")
            put(cells,x,12,z+1,"lantern",hanging="true")
            put(cells,x,13,z+1,"chain",axis="y")
    for x in range(-24,25):
        y=14+max(0,11-abs(x)//2)
        for z in range(-21,22):
            roof="cut_copper" if (x+24)%7 else "smooth_quartz"
            put(cells,x,y,z,roof)
            if z in (-21,21):
                put(cells,x,y-1,z,"gold_block")
    for x in range(-10,11):
        for z in range(-18,-4):
            if x in (-10,10) or z==-18 or z==-5 and abs(x)>2:
                for y in range(1,8):
                    put(cells,x,y,z,"polished_diorite" if y<6 else "chiseled_quartz_block")
            put(cells,x,8,z,"smooth_quartz")
    for x in (-8,-4,4,8):
        put(cells,x,1,-15,"barrel",facing="up",open="false")
        for z in (3,11):
            put(cells,x,1,z,"chiseled_quartz_block")
            put(cells,x,2,z,"lantern")
    for x in (-16,16):
        put(cells,x,1,13,"stonecutter")
        put(cells,x,1,4,"smithing_table")
    for z in range(20,29):
        for x in range(-4,5):
            put(cells,x,0,z,"smooth_quartz" if x else "gold_block")
    return cells


def ring_lookout():
    cells={}
    for z in range(-26,12):
        half=3 if z<-13 else min(10,3+(z+13))
        for x in range(-half,half+1):
            put(cells,x,0,z,"spruce_planks" if abs(x)>1 else "calcite")
        if z%4==0:
            for x in (-half,half):
                put(cells,x,1,z,"waxed_cut_copper")
                put(cells,x,2,z,"lantern")
    for x in (-9,9):
        for z in (-4,9):
            for y in range(1,6):
                put(cells,x,y,z,"quartz_pillar",axis="y")
    for x in range(-10,11):
        for z in range(-4,10):
            if x in (-10,10) or z in (-4,9):
                put(cells,x,6,z,"waxed_weathered_cut_copper_slab",type="top")
    for x in range(-9,10):
        put(cells,x,1,11,"glass_pane",east="true",west="true")
    put(cells,0,1,6,"barrel",facing="up",open="false")
    return cells


def sun_court():
    """An open lantern temple with a screened path to its upper offering."""
    cells={}
    for y,radius in ((0,33),(1,31),(2,28),(3,24)):
        for x in range(-radius,radius+1):
            for z in range(-radius,radius+1):
                if math.hypot(x,z)<=radius:
                    put(cells,x,y,z,"calcite" if y<2 else "smooth_quartz")
    for section in range(12):
        a=math.tau*section/12
        x,z=round(22*math.cos(a)),round(22*math.sin(a))
        for dx,dz in ((-1,0),(0,0),(1,0),(0,-1),(0,1)):
            for y in range(4,24):
                put(cells,x+dx,y,z+dz,"quartz_pillar" if 6<y<22 else "chiseled_quartz_block",**({"axis":"y"} if 6<y<22 else {}))
        put(cells,x,24,z,"gold_block")
        put(cells,x,5,z,"sea_lantern")
    for x in range(-30,31):
        for z in range(-30,31):
            radius=math.hypot(x,z)
            if 20<=radius<28:
                put(cells,x,24,z,"smooth_quartz")
                if 24<=radius<26:
                    put(cells,x,25,z,"waxed_weathered_cut_copper")
            if 12<=radius<24:
                crown=26+round(20*math.sqrt(max(0,1-(radius/27)**2)))
                put(cells,x,crown,z,"waxed_weathered_cut_copper" if int(radius)%4 else "smooth_quartz")
    for x in range(-10,11):
        for z in range(-11,6):
            if x in (-10,10) or z==-11 or z==5 and abs(x)>3:
                for y in range(4,12):
                    put(cells,x,y,z,"chiseled_quartz_block" if y%3 else "tuff_bricks")
            put(cells,x,12,z,"smooth_quartz")
    for x in (-7,7):
        for z in (-7,1):
            put(cells,x,4,z,"lantern")
    for z in range(11,38):
        y=max(0,min(3,(38-z)//4))
        for x in range(-4,5):
            put(cells,x,y,z,"blue_terracotta" if x%3 else "smooth_quartz")
    for x,z in ((0,-8),(-6,-8),(6,-8)):
        put(cells,x,4,z,"barrel",facing="up",open="false")
    return cells


def rainbow_origin():
    """A broad walkable prism rises from the copper vessel and points north."""
    cells={}
    bands=("magenta_concrete","blue_concrete","cyan_concrete","lime_concrete",
           "yellow_concrete","orange_concrete","red_concrete")
    for z in range(-106,23):
        progress=(22-z)/128
        # A one-block rise per horizontal step supports ordinary walking.
        y=min(103,round(79*math.sin(progress*math.pi/2)))
        center=round(31*progress**2)
        for index,block in enumerate(bands):
            for offset in range(-2+index*4,2+index*4):
                x=center+offset-11
                put(cells,x,y,z,block)
                if (x+z)%11 in (0,1):
                    put(cells,x,y-1,z,block)
        for x in (center-13,center+14):
            put(cells,x,y+1,z,"white_stained_glass")
            if z%7==0:
                put(cells,x,y+2,z,"end_rod",facing="up")
    for z in range(22,38):
        for x in range(-15,16):
            if math.hypot(x,(z-29)*1.8)<=16:
                put(cells,x,0,z,"calcite" if (x+z)%5 else "chiseled_quartz_block")
    for y in range(1,10):
        radius=5+round(3*math.sin(math.pi*y/11))
        for x in range(-radius,radius+1):
            for z in range(-radius,radius+1):
                distance=math.hypot(x,z)
                if radius-1<=distance<=radius:
                    put(cells,x,y,z+28,"waxed_cut_copper" if y in (1,8,9) else "polished_blackstone_bricks")
                if y==7 and distance<radius-1:
                    put(cells,x,y,z+28,"gold_block" if (x+z)%4 else "ochre_froglight",**({"axis":"y"} if (x+z)%4==0 else {}))
    put(cells,0,8,28,"barrel",facing="up",open="false")
    return cells


GENERATED={"sky_porto_celeste":port,"claro_aero_hangar":hangar,
           "claro_aero_navio":dock_ship,"claro_aero_balao":scout_balloon,
           "claro_ouro_mercado":gold_exchange,"claro_anel_mirante":ring_lookout,
           "claro_deus_templo":sun_court,"claro_arco_inicio":rainbow_origin}


def render_model(model,path):
    from smp_structure_views import render, voxels
    w,h,d=map(int,model["size"])
    blocks=[]
    for position,state in zip(model["pos"],model["states"]):
        y, rem=divmod(int(position),w*d)
        z, x=divmod(rem,w)
        blocks.append(nb.Compound({"pos":nb.List[nb.Int]([x,y,z]),"state":state}))
    stream=io.BytesIO()
    nb.File({"size":model["size"],"palette":model["palette"],
             "blocks":nb.List[nb.Compound](blocks)}).write(stream)
    render(*voxels(stream.getvalue())[:2]).save(path)


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--game",type=Path,required=True)
    parser.add_argument("--vanilla",type=Path,required=True)
    parser.add_argument("--output",type=Path,default=ROOT/"run/config/tpirateswg/smp-structures"/(LIBRARY+".nbt"))
    parser.add_argument("--profiles",type=Path,default=ROOT/"src/main/resources/data/tpirateswg/sky_hell/ilha_01.json")
    parser.add_argument("--evidence",type=Path)
    args=parser.parse_args()
    shared.MODS=args.game/"mods"
    with ZipFile(args.vanilla) as f:
        registry={Path(n).stem for n in f.namelist() if n.startswith("assets/minecraft/blockstates/")
                  and n.endswith(".json")}
    if not {"quartz_pillar","chain","waxed_copper_block"} <= registry or "pale_oak_planks" in registry:
        raise ValueError("Use the Java 1.21.1 vanilla blockstates")
    profiles=json.loads(args.profiles.read_text(encoding="utf8"))
    names=[p["model"] for row in profiles["sky"] for kind in ("pieces","discoveries") for p in row[kind]]
    if not names or len(set(names))!=len(names):
        raise ValueError("Empty or duplicated model selection")
    models={}
    for name in sorted(names):
        cells=GENERATED[name]() if name in GENERATED else extract(args.game,name)
        model=pack_model(trim_to_registry(cells,registry))
        models[name]=model
        print(name,*map(int,model["size"]),len(model["states"]),flush=True)
        if args.evidence:
            render_model(model,args.evidence/(name+".png"))
    args.output.parent.mkdir(exist_ok=True,parents=True)
    with args.output.open("xb") as stream:
        nb.File(models).save(stream,gzipped=True)


if __name__=="__main__":
    main()
