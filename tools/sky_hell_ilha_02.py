#!/usr/bin/env python3
"""Private models for the seven Mar Branco/Afrodite landmarks (CI-2112-02)."""
from __future__ import annotations

import argparse
import math
import re
import zipfile
from pathlib import Path

import nbtlib
from nbtlib import Compound

import build_sky_hell_nbt as shared

ROOT = Path(__file__).resolve().parents[1]
MODS = Path("C:/Projetos/Mod/PiratesWorldGen/run/mods")
PACK = Path("F:/Structure Pack")
VANILLA = Path("C:/Users/toins/.gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar")
OUT = ROOT / "run/config/tpirateswg/smp-structures/sky_hell_ilha_02.nbt"


def block(name, **properties):
    return shared.b("minecraft:" + name, **properties)


def fill(cells, x1, x2, y1, y2, z1, z2, material, **properties):
    for x in range(x1, x2 + 1):
        for y in range(y1, y2 + 1):
            for z in range(z1, z2 + 1):
                cells[x, y, z] = block(material, **properties)


def shell(cells, x1, x2, z1, z2, height, wall, floor, glass, doorway):
    fill(cells, x1, x2, 0, 0, z1, z2, floor)
    for x in range(x1, x2 + 1):
        for z in range(z1, z2 + 1):
            for y in range(1, height):
                edge = x in (x1, x2) or z in (z1, z2)
                if not edge or (z == z1 and abs(x - doorway) <= 1 and y <= 3):
                    continue
                window = 2 <= y <= min(4, height - 2) and (x + z) % 7 in (2, 3, 4)
                cells[x, y, z] = block(glass if window else wall)
            cells[x, height, z] = block(floor)


def lunar_lab():
    c = {}
    # A continuous pressurized complex, with four distinct rooms and a central gallery.
    shell(c, -30, 30, -12, 12, 8, "white_concrete", "polished_deepslate", "cyan_stained_glass", 0)
    for x1, x2, z1, z2 in ((-30, -13, 12, 30), (13, 30, 12, 30),
                            (-30, -13, -30, -12), (13, 30, -30, -12)):
        shell(c, x1, x2, z1, z2, 9, "smooth_quartz", "iron_block", "cyan_stained_glass", (x1+x2)//2)
        for x in range((x1+x2)//2-1, (x1+x2)//2+2):
            for y in range(1, 4):
                c.pop((x, y, z1 if z1 == 12 else z2), None)
                c.pop((x, y, z1 if z1 == -30 else z2), None)
    # Glass research domes mark the four wings, and a barrel vault links them.
    for sx in (-21, 21):
        for sz in (-21, 21):
            for dx in range(-9, 10):
                for dz in range(-9, 10):
                    r = math.hypot(dx, dz)
                    if r <= 8.8:
                        c.pop((sx + dx, 9, sz + dz), None)
                        y = 9 + int(6 * math.sqrt(1 - (r / 9) ** 2))
                        c[sx + dx, y, sz + dz] = block("iron_block" if abs(dx) <= 1 or abs(dz) <= 1 else "cyan_stained_glass")
    for x in range(-30, 31):
        for z in range(-6, 7):
            c.pop((x, 8, z), None)
            y = 8 + int(5 * math.sqrt(1 - (z / 7) ** 2))
            c[x, y, z] = block("iron_block" if x % 7 == 0 or abs(z) == 6 else "light_blue_stained_glass")
        for y in range(8, 13):
            if x in (-30, 30):
                for z in range(-6, 7):
                    if y <= 8 + int(5 * math.sqrt(1 - (z / 7) ** 2)):
                        c[x, y, z] = block("white_concrete")
    for x in range(-27, 28, 6):
        c[x, 0, 0] = block("sea_lantern")
        c[x, 7, 0] = block("end_rod", facing="down")
    for sx in (-23, 23):
        for sz in (-23, 23):
            for x in range(sx-5, sx+6):
                for z in range(sz-5, sz+6):
                    if abs(x-sx) == 5 or abs(z-sz) == 5:
                        c[x, 1, z] = block("smooth_quartz")
            c[sx, 1, sz] = block("crafting_table" if sz < 0 else "brewing_stand")
            c[sx+3, 1, sz+2] = block("barrel", facing="up")
            c[sx-3, 1, sz-2] = block("chest", facing="south")
            c[sx, 2, sz+5] = block("redstone_lamp")
    # Sample chambers; ore and alien specimens represented by crystal displays.
    for x, ore in ((-25, "diamond_ore"), (-17, "redstone_ore"), (17, "amethyst_block"), (25, "emerald_ore")):
        fill(c, x-1, x+1, 1, 1, 6, 8, "iron_block")
        c[x, 2, 7] = block(ore)
        for y in (2, 3, 4):
            for dx, dz in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                c[x+dx, y, 7+dz] = block("light_blue_stained_glass")
    # Airlock passage is open, framed by indicator lights.
    fill(c, -3, 3, 0, 0, -25, -13, "iron_block")
    for z in range(-25, -12):
        for x in (-3, 3):
            fill(c, x, x, 1, 4, z, z, "white_concrete")
        fill(c, -3, 3, 5, 5, z, z, "light_blue_stained_glass")
        if z % 4 == 0:
            c[0, 0, z] = block("sea_lantern")
    return c


def lunar_observatory():
    c = {}
    # Enclosed control room under a large radio telescope dish.
    shell(c, -10, 10, -10, 10, 7, "white_concrete", "iron_block", "light_blue_stained_glass", 0)
    for x in range(-7, 8, 4):
        c[x, 1, 8] = block("lectern", facing="north")
        c[x, 2, 9] = block("cyan_stained_glass")
    c[8, 1, 4] = block("chest")
    fill(c, -2, 2, 8, 14, -2, 2, "iron_block")
    for x in range(-19, 20):
        for z in range(-19, 20):
            r = math.hypot(x, z)
            if r <= 19:
                y = 15 + int(r*r/43)
                c[x, y, z] = block("smooth_quartz" if r < 17 else "polished_andesite")
                if abs(x) <= 1 or abs(z) <= 1:
                    c[x, y+1, z] = block("iron_block")
    fill(c, 0, 0, 16, 26, 0, 0, "iron_bars")
    c[0, 27, 0] = block("sea_lantern")
    return c


def lunar_corridor():
    c = {}
    # Sparse light poles mark the natural cave floor between the southern opening and lab.
    for z in range(-52, 53, 13):
        for x in (-4, 4):
            c[x, 0, z] = block("iron_block")
            c[x, 1, z] = block("iron_bars")
            c[x, 2, z] = block("sea_lantern")
    return c


def whale_sanctuary():
    c = {}
    # Elevated observation pavilion with open sightlines, rounded nest pools and a lookout ramp.
    for x in range(-32, 33):
        for z in range(-23, 24):
            r = (x/32)**2 + (z/23)**2
            if r <= 1:
                c[x, 0, z] = block("stripped_birch_log", axis="y") if r > .90 else block("birch_planks")
                if r > .92 and abs(x) > 3:
                    c[x, 1, z] = block("birch_fence")
    for sx in (-16, 16):
        for sz in (-12, 12):
            fill(c, sx, sx+1, 1, 8, sz, sz+1, "stripped_birch_log")
            c[sx, 9, sz] = block("lantern")
    for x in range(-19, 20):
        for z in range(-14, 15):
            if abs(x) <= 16 or abs(z) < 9:
                y = 9 + int((1-abs(x)/20)*5)
                c[x, y, z] = block("white_wool" if (z//3)%2 else "light_blue_wool")
    for x in (-23, 23):
        for dx in range(-7, 8):
            for dz in range(-7, 8):
                r=math.hypot(dx, dz)
                if r <= 7:
                    c[x+dx, 1, dz] = block("moss_block" if r > 4 else "hay_block")
                    if r > 6:
                        c[x+dx, 2, dz] = block("azalea_leaves")
    for x in range(-4, 5):
        fill(c, x, x, 0, 0, -38, -22, "birch_planks")
        if abs(x)==4:
            fill(c, x, x, 1, 1, -38, -22, "birch_fence")
    c[0,1,-35]=block("lectern", facing="south")
    c[-3,1,4]=block("barrel", facing="up")
    c[3,1,4]=block("chest")
    return c


def cloud_dock():
    c = {}
    # Open drydock, architectural hull ribs, twin overhead gantries and ramps to shops.
    for x in range(-38, 39):
        for z in range(-57, 58):
            if abs(x)>=17 or abs(z)>=50:
                c[x, 0, z] = block("polished_andesite" if (x+z)%11==0 else "spruce_planks")
                if abs(x)==38 or (abs(z)==57 and abs(x)>4):
                    c[x, 1, z] = block("spruce_fence")
    for z in range(-45, 46, 9):
        for x in range(-21,22):
            y = int(abs(x)*.40)
            c[x, y, z] = block("stripped_spruce_log", axis="x")
            c[x, y+1, z] = block("stripped_spruce_log", axis="z")
    for z in range(-47, 48):
        taper = max(1, int(15*math.sqrt(max(0,1-(z/48)**2))))
        for x in range(-taper,taper+1):
            y=3+int((abs(x)/max(1,taper))**2*9)
            if z<14 or abs(x)>=taper-1:
                c[x,y,z] = block("dark_oak_planks" if abs(x)>taper-3 else "spruce_planks")
                if abs(x)==taper:
                    c[x,y+1,z] = block("stripped_spruce_log",axis="z")
    fill(c,-14,14,14,14,-36,5,"spruce_planks")
    for z in (-34, 31):
        for x in (-28,28):
            fill(c,x-1,x+1,1,34,z-1,z+1,"oxidized_copper")
            for y in range(3,34,6):
                fill(c,x-2,x+2,y,y,z-2,z+2,"cut_copper")
        fill(c,-28,28,34,36,z-1,z+1,"cut_copper")
        fill(c,-28,28,30,30,z,z,"iron_bars")
        for x in range(-27,28,6):
            c[x,33,z] = block("lantern", hanging="true")
        fill(c,0,0,19,33,z,z,"chain",axis="y")
        c[0,18,z]=block("iron_block")
    # Workshop under its own roof, with repair benches and large open doors.
    shell(c,-37,-20,-20,17,9,"stripped_spruce_log","spruce_planks","glass", -28)
    for z in (-14,-4,8):
        c[-35,1,z] = block("smithing_table")
        c[-32,1,z] = block("anvil")
        c[-23,1,z] = block("barrel",facing="up")
        c[-24,1,z] = block("crafting_table")
    for z in range(-18,16,6):
        c[-28,8,z]=block("lantern",hanging="true")
    shell(c,20,37,-14,16,7,"cut_copper","spruce_planks","glass",28)
    c[22,1,5]=block("blast_furnace",facing="north")
    c[25,1,5]=block("chest")
    c[33,1,5]=block("crafting_table")
    return c


def temple_trial():
    c = {}
    # An open-air white trial court: choice of three paths, protected treasury behind a maze.
    for x in range(-25,26):
        for z in range(-25,26):
            c[x,0,z]=block("quartz_bricks" if (x+z)%7 else "smooth_quartz")
            if x in (-25,25) or z in (-25,25):
                if abs(x)>2 or z!= -25:
                    fill(c,x,x,1,3,z,z,"quartz_pillar")
    for x in (-16,0,16):
        for z in (-15,9):
            for dx in (-1,1):
                fill(c,x+dx,x+dx,1,8,z,z,"quartz_pillar")
            fill(c,x-2,x+2,9,9,z,z,"chiseled_quartz_block")
            c[x,10,z]=block("sea_lantern")
    for x,z,width in ((-15,-4,8),(8,3,10),(-5,15,12)):
        fill(c,x,x+width,1,3,z,z,"smooth_quartz")
        for i in range(x,x+width+1,3):c[i,4,z]=block("gold_block")
    c[0,1,-21]=block("lectern",facing="north")
    fill(c,-6,6,1,1,18,23,"chiseled_quartz_block")
    c[0,2,21]=block("chest",facing="north")
    c[-4,2,21]=block("amethyst_block")
    c[4,2,21]=block("amethyst_block")
    return c


def celestial_stands():
    c={}
    # Volcanic red-dark sandstone arena viewing tribune, matching the stock core palette.
    for x in range(-28,29):
        for z in range(-14,15):
            level=(z+14)//4
            fill(c,x,x,0,level,z,z,"polished_blackstone_bricks")
            c[x,level+1,z]=block("polished_blackstone_brick_stairs",facing="south") if abs(x)>2 else block("polished_blackstone_bricks")
    for x in (-27,27):
        for z in (-13,13):
            fill(c,x,x,1,15,z,z,"chiseled_polished_blackstone")
            c[x,16,z]=block("shroomlight")
    for x in range(-25,26):
        c[x,9,14]=block("red_nether_brick_fence")
    c[0,1,-14]=block("chest")
    return c


def glacial_stands():
    c={}
    # Crescent-shaped spectator tiers of packed ice and quartz with lantern-lined approaches.
    for x in range(-32,33):
        for z in range(-18,19):
            r=math.hypot(x,z+12)
            if 16<=r<=34 and z>=-6:
                y=int((r-16)//3)
                fill(c,x,x,0,y,z,z,"packed_ice")
                c[x,y+1,z]=block("smooth_quartz_slab",type="bottom")
                if r>32 and (x+z)%6==0:
                    c[x,y+2,z]=block("sea_lantern")
    for x,z in ((-28,6),(28,6),(-24,11),(24,11)):
        for y in range(1,14):
            c[x,y,z]=block("blue_ice" if y%3 else "quartz_block")
        c[x,14,z]=block("sea_lantern")
    fill(c,-4,4,0,0,-18,4,"quartz_bricks")
    for z in range(-17,4,4):
        c[-4,1,z]=block("sea_lantern")
        c[4,1,z]=block("sea_lantern")
    c[0,1,-17]=block("chest")
    return c


def celestial_armory():
    c={}
    shell(c,-10,10,-8,8,6,"polished_blackstone_bricks","polished_blackstone","orange_stained_glass",0)
    for x in (-8,-4,4,8):
        c[x,1,5]=block("anvil" if x<0 else "smithing_table")
        c[x,2,7]=block("shroomlight")
    c[7,1,0]=block("chest")
    return c


def glacial_refuge():
    c={}
    shell(c,-12,12,-9,9,7,"snow_block","spruce_planks","blue_stained_glass",0)
    for x in range(-12,13):
        for z in range(-9,10):
            c[x,8+(12-abs(x))//3,z]=block("packed_ice")
    for x in (-8,-4,4,8):
        c[x,1,6]=block("barrel",facing="up")
        c[x,2,8]=block("sea_lantern")
    c[0,1,6]=block("crafting_table")
    c[5,1,2]=block("chest")
    return c


def rainbow_end():
    c={}
    # A descending ribbon of seven crystal colours ends at the actual treasure mound.
    colours=("red","orange","yellow","lime","cyan","blue","purple")
    for z in range(-42,23):
        y=5+int(45*((22-z)/64)**1.65)
        for i,col in enumerate(colours):
            x=(i-3)*3+int(8*math.sin((z+42)/64*math.pi))
            for dx in (-1,0,1):
                c[x+dx,y,z]=block(col+"_stained_glass")
                if (z+42)%5==0:c[x+dx,y-1,z]=block(col+"_concrete")
    for x in range(-24,25):
        for z in range(-9,39):
            r=math.hypot(x,(z-15)*.95)
            if r<=24:
                c[x,0,z]=block("smooth_quartz" if r>21 else "calcite")
                if r>22 and z>0 and abs(x)>4:c[x,1,z]=block("quartz_slab")
            if r<14:
                y=max(1,int((14-r)*.5))
                for h in range(1,y+1):
                    c[x,h,z]=block("raw_gold_block" if (x+z+h)%5 else "gold_block")
                if (x*3+z)%11==0:
                    c[x,y+1,z]=block("amethyst_block" if z%2 else "emerald_ore")
    c[0,8,15]=block("chest",facing="north")
    c[-3,7,15]=block("chest",facing="north")
    c[3,7,15]=block("chest",facing="north")
    for x,z in ((-20,7),(20,7),(-12,30),(12,30)):
        for y in range(1,8):
            c[x,y,z]=block("quartz_pillar")
        c[x,8,z]=block("sea_lantern")
    return c


def rainbow_grove():
    c={}
    for x in range(-14,15):
        for z in range(-14,15):
            r=math.hypot(x,z)
            if r<14:
                c[x,0,z]=block("moss_block" if r>8 else "calcite")
            if 5<r<9 and (x+z)%4==0:
                c[x,1,z]=block("amethyst_block")
    for x,z,col in ((-8,-5,"pink"),(7,3,"lime"),(-2,8,"cyan")):
        fill(c,x,x,1,6,z,z,"stripped_birch_log")
        for dx in range(-4,5):
            for dz in range(-4,5):
                if math.hypot(dx,dz)<4:
                    c[x+dx,6+int((4-math.hypot(dx,dz))/2),z+dz]=block(col+"_stained_glass")
    c[0,1,0]=block("emerald_ore")
    c[1,1,0]=block("chest")
    return c


def vanilla_registry():
    with zipfile.ZipFile(VANILLA) as jar:
        return {f"minecraft:{m.group(1)}" for path in jar.namelist()
                if (m := re.fullmatch(r"assets/minecraft/blockstates/(.+)\.json",path))}


def sanitize(cells, valid):
    safe={}
    for pos,state in cells.items():
        name,props=state
        if name in shared.PRESERVE_OPTIONAL_MOD_BLOCKS or name in valid:
            safe[pos]=state
        elif name.endswith("_shelf"):
            safe[pos]=block("bookshelf")
        elif name.startswith("minecraft:pale_"):
            safe[pos]=block("birch_planks")
        else:
            safe[pos]=block("smooth_quartz")
    return safe


def whale_models(valid):
    """Assemble the native jigsaw parts at their matched connector offsets."""
    layouts = {
        "mb_whale_north": [
            ("whale_body1", 0, 0, 0), ("whale_body2", 48, 0, 0),
            ("whale_back1", 0, 0, -48), ("whale_back2", 48, 0, -48),
            ("whale_front1", 0, 0, 48), ("whale_front2", 48, 0, 48),
            ("whale_top1", 22, 48, 0), ("whale_top2", 22, 48, 48),
        ],
        "mb_whale_south": [("whalelight", 0, 0, 0), ("whalelightfront", 0, 0, 48)],
        "mb_whale_young": [("whaleship", 0, 0, 0), ("whaleshipfront", 0, 0, 48)],
    }
    result = {}
    with zipfile.ZipFile(shared.find_jar("sky_whale_ship")) as archive:
        for name, parts in layouts.items():
            merged = {}
            for part, ox, oy, oz in parts:
                _, cells = shared.read_blocks_from_nbt(archive.read(f"data/sky_whale_ship/structure/{part}.nbt"))
                for (x, y, z), state in cells.items():
                    merged[x + ox, y + oy, z + oz] = state
            result[name] = shared.pack_model(sanitize(merged, valid))
    return result


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--out",type=Path,default=OUT)
    parser.add_argument("--mods",type=Path,default=MODS)
    args=parser.parse_args()
    shared.MODS=args.mods
    valid=vanilla_registry()
    root=Compound(whale_models(valid))
    sources={
        "mb_celestial_arena":("SkyArena","data/skyarena/structure/sky_arena.nbt"),
        "mb_ice_arena":("SkyArena","data/skyarena/structure/ice_arena.nbt"),
    }
    for name,(jar,path) in sources.items():
        with zipfile.ZipFile(shared.find_jar(jar)) as archive:
            _,cells=shared.read_blocks_from_nbt(archive.read(path))
        root[name]=shared.pack_model(sanitize(cells,valid))
    _,temple=shared.read_blocks_from_nbt((PACK/"the-parthenon.nbt").read_bytes())
    root["mb_white_temple"]=shared.pack_model(sanitize(temple,valid))
    for name,func in {
        "mb_lunar_lab":lunar_lab,"mb_lunar_observatory":lunar_observatory,
        "mb_lunar_corridor":lunar_corridor,
        "mb_whale_sanctuary":whale_sanctuary,"mb_cloud_dock":cloud_dock,
        "mb_white_trial":temple_trial,"mb_celestial_stands":celestial_stands,
        "mb_glacial_stands":glacial_stands,"mb_celestial_armory":celestial_armory,
        "mb_glacial_refuge":glacial_refuge,"mb_rainbow_end":rainbow_end,
        "mb_rainbow_grove":rainbow_grove,
    }.items():
        root[name]=shared.pack_model(sanitize(func(),valid))
    args.out.parent.mkdir(parents=True,exist_ok=True)
    nbtlib.File(root,gzipped=True).save(args.out)
    for name,model in root.items():
        print(name,list(model["size"]),len(model["pos"]))
    print(f"Saved {len(root)} models to {args.out}")


if __name__=="__main__":
    main()
