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
        "bricks": "yellow_terracotta", "brick_slab": "waxed_cut_copper_slab",
        "brick_stairs": "waxed_cut_copper_stairs", "mud_bricks": "polished_diorite",
        "sand": "calcite", "chiseled_sandstone": "chiseled_quartz_block",
        "cut_sandstone_slab": "quartz_slab",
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


def envelope(cells, cx, cy, cz, rx, ry, rz, colors):
    """Build a hollow fabric balloon with alternating panels around its axis."""
    for x in range(-rx, rx+1):
        for y in range(-ry, ry+1):
            for z in range(-rz, rz+1):
                if (x/rx)**2 + (y/ry)**2 + (z/rz)**2 > 1:
                    continue
                if (x/(rx-2))**2 + (y/(ry-2))**2 + (z/(rz-2))**2 < 1:
                    continue
                sector = int((math.atan2(x/rx,z/rz)+math.pi)*6/math.pi)
                put(cells,cx+x,cy+y,cz+z,colors[sector%2])


def canopy(cells, cx, z0, z1, width, y0, material):
    for x in range(-width,width+1):
        y=y0+(width-abs(x))//2
        for z in range(z0,z1+1):
            put(cells,cx+x,y,z,material)
            if z in (z0,z1):
                put(cells,cx+x,y-1,z,"stripped_dark_oak_log",axis="x")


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
    # Put the berth beside the island, with open sky between the balloon and the square.
    ship_x, ship_z = 67, -15
    ship = wda_ship("heavenly_conqueror", 4)
    for (x,y,z), material in ship.items():
        cells[x+ship_x,y+2,z+ship_z] = material

    floor(cells,29,65,4,31,0,"spruce_planks")
    floor(cells,62,73,6,37,0,"spruce_planks")
    for x in (34,47,60,72):
        for z in (16,30):
            put(cells,x,1,z,"quartz_pillar",axis="y")
            put(cells,x,2,z,"lantern")
    for x in range(41,66+ship_x-28):
        y=min(13,(x-41)//4)
        for z in range(ship_z+19,ship_z+24):
            put(cells,x,y,z,"spruce_planks")
            if ship_x+12<=x<=ship_x+26 and ship_z+20<=z<=ship_z+22:
                cells.pop((x,y+1,z),None)
                cells.pop((x,y+2,z),None)
        if x<ship_x+24:
            for z in (ship_z+19,ship_z+23):
                put(cells,x,y+1,z,"spruce_fence",east="true",west="true")
    # The inland approach leaves the sakuras on either side of one narrow landing route.
    floor(cells,-3,3,-39,-20,0,"spruce_planks")
    for z in (-38,-29,-21):
        put(cells,-3,1,z,"lantern")
    # A short cross-pier links the center finger to the two sheltered docking slips.
    for z in range(29,33):
        for x in range(-25,26):
            put(cells,x,0,z,"spruce_planks")
    # The main arrival pier projects past the timber terminal on masonry brackets.
    floor(cells,-5,5,33,76,0,"spruce_planks")
    floor(cells,-12,12,63,77,0,"spruce_planks")
    floor(cells,-15,15,75,85,0,"spruce_planks")
    for z in (47,62,74,83):
        half=5 if z<63 else 12 if z<75 else 15
        for x in (-half,half):
            for y in range(0,4):
                put(cells,x,y,z,"quartz_pillar",axis="y")
            put(cells,x,4,z,"lantern")
            for rise in range(1,10):
                put(cells,x+(-1 if x>0 else 1)*(rise//2),rise,z,"quartz_bricks")
    for x in (-34,-18):
        for z in (4,15,24):
            for y in range(1,10):
                put(cells,x,y,z,"stripped_spruce_log",axis="y")
            put(cells,x,8,z+1,"lantern",hanging="true")
    floor(cells,-34,-18,4,24,0,"spruce_planks")
    canopy(cells,-26,3,25,9,9,"dark_oak_planks")
    for x in (-32,-27,-22):
        put(cells,x,1,6,"barrel",facing="up",open="false")
    # Lift the shore-side wharf above the ridge and connect it to both loading routes.
    floor(cells,21,31,31,54,0,"spruce_planks")
    for x in range(22,98):
        level=min(12,(x-22)//3)
        edge=55 if x<61 else 70
        for z in range(47,edge+1):
            put(cells,x,level,z,"spruce_planks")
        if x%9==4:
            put(cells,x,level+1,edge,"dark_oak_fence")
            put(cells,x,level+2,edge,"lantern")
    # Direct return lane from the raised wharf to the gangway, beside the ship.
    for z in range(8,48):
        level=min(12,5+(z-8)//5)
        for x in range(62,67):
            put(cells,x,level,z,"spruce_planks")
        if z%9==4:
            put(cells,62,level+1,z,"spruce_fence",north="true",south="true")
    for x,z in ((31,49),(46,54),(63,64),(79,64),(94,64),(62,39)):
        level=min(12,(x-22)//3) if z>=47 else min(12,5+(z-8)//5)
        for y in range(level):
            put(cells,x,y,z,"quartz_pillar" if y<3 else "stripped_spruce_log",axis="y")
        put(cells,x,level+1,z,"stripped_spruce_log",axis="y")
        put(cells,x,level+2,z,"lantern")
    # Keep the donor deck and its proven gangway, adding the red fabric above its sails.
    envelope(cells,ship_x+31,57,ship_z+31,17,9,25,("white_wool","red_wool"))
    for dx,dz in ((23,17),(23,45),(39,17),(39,45)):
        x,z=ship_x+dx,ship_z+dz
        deck=max((y for px,y,pz in cells if px==x and pz==z and y<48),default=14)
        for y in range(deck+1,52):
            put(cells,x,y,z,"chain",axis="y")
    x0=(min(x for x,y,z in cells)+max(x for x,y,z in cells)+1)//2
    z0=(min(z for x,y,z in cells)+max(z for x,y,z in cells)+1)//2
    floor(cells,x0-9,x0+7,z0-4,z0+7,0,"smooth_quartz")
    for x in range(x0-9,x0+8):
        for z in range(z0-4,z0+8):
            for y in (1,2):
                cells.pop((x,y,z),None)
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
    # High entrance, two framed shop bays and an airfield signal tower.
    for x in range(-24,25):
        crown=12+round(13*math.sqrt(1-(x/25)**2))
        for y in range(13,crown+1):
            put(cells,x,y,12,"stripped_spruce_wood",axis="y")
        for y in range(max(13,crown-2),crown+1):
            put(cells,x,y,13,"waxed_exposed_cut_copper")
        if abs(x) in range(11,22):
            for y in range(5,9):
                put(cells,x,y,12,"orange_stained_glass")
    for x in range(-5,6):
        for y in range(15,25):
            radius=math.hypot(x,y-19)
            if 3.3<=radius<=4.6 or radius<4 and (x==0 or y==19 and x>=0):
                put(cells,x,y,14,"gold_block")
    for x in (-28,-20):
        for z in (-26,-18):
            for y in range(1,34):
                put(cells,x,y,z,"stripped_dark_oak_log",axis="y")
    for y in (2,14,27):
        floor(cells,-28,-20,-26,-18,y,"spruce_planks")
    for y in range(1,28):
        put(cells,-27,y,-26,"stripped_spruce_log",axis="y")
        put(cells,-27,y,-25,"ladder",facing="south",waterlogged="false")
    canopy(cells,-24,-27,-17,5,33,"waxed_weathered_cut_copper")
    for z in range(14,67):
        for x in (-6,6):
            put(cells,x,0,z,"yellow_concrete" if z%8<4 else "polished_andesite")
    nautical_crane(cells,-24,25,1)
    return cells


def scout_balloon():
    cells={}
    envelope(cells,0,17,0,10,9,13,("white_wool","red_wool"))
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
    cells=wda_ship("heavenly_rider",8)
    envelope(cells,31,42,32,21,13,28,("brown_wool","white_wool"))
    for x,z in ((17,22),(17,42),(45,22),(45,42)):
        for y in range(22,36):
            cells.setdefault((x,y,z),b("minecraft:chain",axis="y"))
    return cells


def golden_dome(cells, cx, cy, cz, radius, rise):
    for x in range(-radius,radius+1):
        for z in range(-radius,radius+1):
            radial=math.hypot(x,z)
            if radial<=radius:
                angle=math.atan2(z,x)
                y=cy+round(rise*math.sqrt(1-(radial/(radius+0.5))**2))
                block="gold_block" if abs(math.sin(6*angle))<0.72 else "yellow_terracotta"
                put(cells,cx+x,y,cz+z,block)
                if radial>=radius-1:
                    put(cells,cx+x,cy,cz+z,"smooth_quartz")
    for y in range(cy+rise,cy+rise+4):
        put(cells,cx,y,cz,"gold_block")


CITY_DIRECTION_SIGNS = {
    (-7,5,31): ("Mercado", "↑ Em frente", "", ""),
    (-7,3,36): ("Forja", "← À esquerda", "", ""),
    (7,3,36): ("Biblioteca", "À direita →", "", ""),
}


def city_sign_entities(cells):
    origin=tuple(min(axis) for axis in zip(*cells))

    def face(lines):
        return nb.Compound({
            "messages": nb.List[nb.String](
                [nb.String(json.dumps({"text": line},ensure_ascii=False)) for line in lines]),
            "color": nb.String("black"),
            "has_glowing_text": nb.Byte(1),
        })

    return nb.List[nb.Compound]([
        nb.Compound({
            "pos": nb.List[nb.Int]([nb.Int(value-offset) for value,offset in zip(pos,origin)]),
            "nbt": nb.Compound({
                "id": nb.String("minecraft:sign"),
                "front_text": face(lines),
                "back_text": face(("", "", "", "")),
                "is_waxed": nb.Byte(1),
            }),
        })
        for pos,lines in CITY_DIRECTION_SIGNS.items()
    ])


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
    # The exchange forms the temple-front silhouette of the whole city.
    golden_dome(cells,0,24,-7,18,13)
    for cx in (-20,20):
        for x in range(cx-4,cx+5):
            for z in range(13,22):
                edge=x in (cx-4,cx+4) or z in (13,21)
                if edge:
                    for y in range(14,27):
                        put(cells,x,y,z,"quartz_pillar",axis="y")
        golden_dome(cells,cx,26,17,5,7)
    for x in range(-18,19):
        crown=11+round(10*math.sqrt(1-(min(abs(x),17)/18)**2))
        for y in range(1,23):
            if abs(x)>12 or y>=crown:
                put(cells,x,y,21,"smooth_quartz")
        for y in range(crown,crown+2):
            put(cells,x,y,22,"gold_block")
    for x in range(-14,15):
        for y in range(28,56):
            radius=math.hypot(x,y-42)
            if 11.8<=radius<=12.9 or (radius<=12 and (abs(x)<=0 or y==42 or abs(abs(x)-abs(y-42))<0.45)):
                put(cells,x,y,9,"gold_block")
    cells={(x,y+7,z):state for (x,y,z),state in cells.items()
           if not (abs(x)<=4 and 10<=z<=18 and y>7)}
    for x in range(-24,25):
        for z in (-19,-6,6,19):
            if x%6==0 or abs(x)>=22:
                for y in range(7):
                    put(cells,x,y,z,"calcite" if y<5 else "quartz_bricks")
    for z in range(20,45):
        y=min(7,(44-z)//3)
        width=12 if z<=26 else 9
        for x in range(-width,width+1):
            put(cells,x,y,z,"smooth_quartz" if abs(x)!=width-2 else "gold_block")
        if z%6==2:
            for x in (-width,width):
                put(cells,x,y+1,z,"quartz_bricks")
                put(cells,x,y+2,z,"lantern")
    for side in (-1,1):
        # Lateral porticos meet the residential terraces below the palace plinth.
        for distance in range(21,32):
            y=max(2,7-(distance-21)//2)
            for z in range(-16,18):
                put(cells,side*distance,y,z,"quartz_bricks" if z%6 else "smooth_quartz")
        for z in (-15,-5,5,15):
            for y in range(8):
                put(cells,side*30,y,z,"quartz_pillar",axis="y")
            put(cells,side*30,8,z,"gold_block")
            put(cells,side*30,9,z,"lantern")
    for pos in CITY_DIRECTION_SIGNS:
        put(cells,*pos,"spruce_sign",rotation="0",waterlogged="false")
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
    for x in (-7,7):
        for z in (-3,8):
            for y in range(1,26):
                put(cells,x,y,z,"stripped_dark_oak_log",axis="y")
    for y in (11,22):
        floor(cells,-7,7,-3,8,y,"spruce_planks")
        for x in (-7,7):
            for z in range(-3,9):
                put(cells,x,y+1,z,"spruce_fence")
    for y in range(1,23):
        put(cells,-6,y,-2,"stripped_spruce_log",axis="y")
        put(cells,-5,y,-2,"ladder",facing="east",waterlogged="false")
    canopy(cells,0,-4,9,8,25,"red_terracotta")
    for y in range(29,38):
        put(cells,0,y,2,"spruce_fence")
    for x in range(1,9):
        for y in range(34,38-(x//3)):
            put(cells,x,y,2,"red_wool")
    # Local southeast points into the opening after the lookout's half turn.
    put(cells,3,1,7,"chiseled_quartz_block")
    put(cells,3,2,7,"tinted_glass")
    for x,z in ((4,7),(4,8),(5,8),(6,8),(6,9),(7,9)):
        put(cells,x,2,z,"waxed_cut_copper")
    put(cells,7,2,10,"light_blue_stained_glass")
    put(cells,6,1,9,"polished_andesite_wall",up="true")
    put(cells,5,2,9,"lightning_rod",facing="south",waterlogged="false",powered="false")

    for x,z in ((-5,10),(-4,9),(-3,8)):
        put(cells,x,1,z,"spruce_slab",type="bottom",waterlogged="false")
        put(cells,x-1,1,z-1,"stripped_spruce_log",axis="y")
        put(cells,x-1,2,z-1,"spruce_trapdoor",facing="north",
            half="bottom",open="true",powered="false",waterlogged="false")
    return cells


def ring_bridge():
    """Suspended deck with straight sightlines across the opening and two rim approaches."""
    cells={}
    for x in range(-83,84):
        distance=abs(x)
        y=round(13*(distance/83)**2)
        for z in range(-2,3):
            put(cells,x,y,z,"spruce_planks")
        if distance<68:
            for z in (-3,3):
                put(cells,x,y,z,"stripped_dark_oak_log",axis="x")
                put(cells,x,y+1,z,"oak_fence",east="true",west="true")
        if distance in (18,42,65,72,80):
            for z in (-3,3):
                for extra in range(1,4):
                    put(cells,x,y+extra,z,"stripped_dark_oak_log",axis="y")
                put(cells,x,y+4,z,"lantern")
    for side in (-1,1):
        for distance in range(73,84):
            for z in range(3,37):
                y=12+(z-3)//4
                put(cells,side*distance,y,side*z,"spruce_planks")
                if distance==73 and z<31:
                    put(cells,side*distance,y+1,side*z,"spruce_fence",north="true",south="true")
        for z in (4,17,30,35):
            for distance in (73,83):
                y=12+(z-3)//4
                for level in range(0,y+2):
                    put(cells,side*distance,level,side*z,"stripped_dark_oak_log",axis="y")
                put(cells,side*distance,y+2,side*z,"lantern")
        for level in range(1,21):
            put(cells,side*79,level,side*36,"stripped_dark_oak_log",axis="y")
            put(cells,side*79,level,side*37,"ladder",
                facing="south" if side>0 else "north",waterlogged="false")
    return cells


def guardian_statue(cells):
    # A standing, draped figure facing the front stairs, with an outstretched hand and staff.
    for y in range(37,62):
        t=(y-37)/25
        cx=2+round(3*t)
        half=round(7-4*t+math.sin(t*math.pi))
        for x in range(cx-half,cx+half+1):
            for z in range(-9,-1):
                if ((x-cx)/(half+0.5))**2+((z+5)/4.5)**2<=1:
                    fold=(x+2*z)%6
                    put(cells,x,y,z,"smooth_quartz" if fold<4 else "calcite")
    for x in range(-14,13):
        if x in range(2,10):
            continue
        y=58+max(0,-x-4)//3
        for dx,dz in ((0,0),(0,1),(0,2),(1,0)):
            for relief in (0,1,2):
                put(cells,x+dx,y+relief,-6+dz,"quartz_block" if relief else "calcite")
    for y in range(60,73):
        for x in range(0,11):
            for z in range(-9,0):
                if ((x-5)/5.4)**2+((y-66)/6.7)**2+((z+4)/4.5)**2<=1:
                    hair=y>68 or z<-6
                    put(cells,x,y,z,"chiseled_quartz_block" if hair else "smooth_quartz")
    for y in range(42,81):
        put(cells,13,y,-5,"gold_block")
    for x in range(8,19):
        for y in range(76,87):
            if 3.9<=math.hypot(x-13,y-81)<=5.2:
                put(cells,x,y,-5,"gold_block")
    put(cells,13,81,-5,"sea_lantern")
    for x in range(-13,24):
        for y in range(46,83):
            distance=math.hypot(x-5,y-64)
            if 17.2<=distance<=18.2:
                put(cells,x,y,-12,"gold_block")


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
                    put(cells,x,25,z,"prismarine_bricks")
            if 12<=radius<24:
                crown=26+round(20*math.sqrt(max(0,1-(radius/27)**2)))
                put(cells,x,crown,z,"prismarine_bricks" if int(radius)%4 else "smooth_quartz")
    for x in range(-10,11):
        for z in range(-11,6):
            if x in (-10,10) or z==-11 or z==5 and abs(x)>3:
                for y in range(4,12):
                    put(cells,x,y,z,"chiseled_quartz_block" if y%3 else "tuff_bricks")
            put(cells,x,12,z,"smooth_quartz")
    for x in (-7,7):
        for z in (-7,1):
            put(cells,x,4,z,"lantern")
    # A long open approach leads to the arch between blue-and-gold columns.
    for z in range(26,81):
        y=max(0,12-(z-26)//4)
        for x in range(-12,13):
            put(cells,x,y,z,"prismarine_bricks" if abs(x) in (7,8) else "smooth_quartz")
        if z%8==2:
            for x in (-12,12):
                for level in range(y+1):
                    put(cells,x,level,z,"quartz_bricks")
                put(cells,x,y+1,z,"quartz_pillar",axis="y")
                put(cells,x,y+2,z,"sea_lantern")
    # Raise the temple and its access as a single placement to retain the stair connection.
    elevated={(x,y+9,z):state for (x,y,z),state in cells.items() if z<26}
    elevated.update({(x,y,z):state for (x,y,z),state in cells.items() if z>=26})
    cells=elevated
    for x in range(-12,13):
        for y in range(13,36):
            crown=23+round(10*math.sqrt(1-(x/13)**2))
            if abs(x)>=10 or y>=crown:
                put(cells,x,y,18,"smooth_quartz")
            if y in (crown,crown+1):
                put(cells,x,y,19,"prismarine_bricks")
    for x in (-17,17):
        for y in range(14,28):
            put(cells,x,y,21,"blue_terracotta")
            if y%4==0:
                put(cells,x,y,22,"gold_block")
    guardian_statue(cells)
    for x,z in ((0,-8),(-6,-8),(6,-8)):
        put(cells,x,13,z,"barrel",facing="up",open="false")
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
           "claro_anel_ponte":ring_bridge,"claro_deus_templo":sun_court,"claro_arco_inicio":rainbow_origin}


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
        cells=trim_to_registry(cells,registry)
        model=pack_model(cells)
        if name=="claro_ouro_mercado":
            model["block_entities"]=city_sign_entities(cells)
        models[name]=model
        print(name,*map(int,model["size"]),len(model["states"]),flush=True)
        if args.evidence:
            render_model(model,args.evidence/(name+".png"))
    args.output.parent.mkdir(exist_ok=True,parents=True)
    with args.output.open("xb") as stream:
        nb.File(models).save(stream,gzipped=True)


if __name__=="__main__":
    main()
