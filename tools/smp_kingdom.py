"""Prepare a private library for SMP. Requires nbtlib and numpy, never writes into the mod JAR."""
import argparse
import gzip
import hashlib
import io
from pathlib import Path
import zipfile

import nbtlib as nb
import numpy as np

from smp_structures import LIB, ROOT, install

INPUTS = {
    "medieval-castle.nbt": "35517b4f203e24fb9cc624080b959864954da1777d45acce20e75efdc8eea33c",
    "11907.schematic": "a611edf670d80c5d155addbc95aac3158b018b5e592205140443391ce375183c",
    "spawn-gran-fuer-kv3i7jik.litematic": "1b49ad40dc50eeed67589617dfa9b432e13208036331db0361f24a52dd693778",
}
WOOD = ["oak", "spruce", "birch", "jungle", "acacia", "dark_oak"]
COLORS = "white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black".split()


def port_state(block, meta):
    # The legacy ID table covers exactly MightyEagle's download. Strip fire, ore,
    # infested stone and functional circuitry, keeping the silhouette of the crane.
    if block in (17, 162):
        wood = WOOD[(meta & 3) + (4 if block == 162 else 0)]
        return wood + "_log", dict(axis="yxz"[meta >> 2])
    if block in (134, 135, 136, 164, 114):
        wood = {134:"spruce", 135:"birch", 136:"jungle", 164:"dark_oak", 114:"nether_brick"}[block]
        return wood + "_stairs", dict(facing=["east","west","south","north"][meta & 3],
                                      half="top" if meta & 4 else "bottom")
    if block in (44, 126):
        name = WOOD[meta & 7] if block == 126 else {0:"smooth_stone",1:"sandstone",3:"cobblestone",6:"nether_brick"}[meta & 7]
        return name+"_slab", dict(type="top" if meta & 8 else "bottom")
    if block in (50, 76) and meta != 5:
        return "wall_torch", dict(facing=["","east","west","south","north"][meta])
    if block in (54, 68):
        return ("chest" if block == 54 else "oak_wall_sign"), dict(facing=["","","north","south","west","east"][meta])
    if block in (5,125):
        return WOOD[meta]+"_planks", {}
    if block in (35,160):
        return COLORS[meta]+("_wool" if block == 35 else "_stained_glass_pane"), {}
    if block == 38:
        return ["poppy","blue_orchid","allium","azure_bluet","red_tulip","orange_tulip","white_tulip","pink_tulip","oxeye_daisy"][meta], {}
    name = {
        0:"air", 1:"stone", 2:"grass_block", 3:"dirt", 9:"water", 12:"sand", 13:"gravel",
        15:"stone", 16:"stone", 24:["sandstone","chiseled_sandstone","cut_sandstone"][min(meta,2)],
        27:"rail",29:"iron_block",31:"fern" if meta==2 else "short_grass",34:"iron_bars",
        37:"dandelion",43:"smooth_stone",50:"torch",51:"lantern",55:"air",66:"rail",69:"lever",
        82:"clay",85:"oak_fence",87:"netherrack",89:"glowstone",97:"stone",
        98:"cracked_stone_bricks" if meta==2 else "stone_bricks",101:"iron_bars",102:"glass_pane",
        112:"nether_bricks",113:"nether_brick_fence",170:"hay_block",191:"dark_oak_fence",
    }[block]
    return name, {}


def state(name, props):
    tag = nb.Compound({'Name':nb.String('minecraft:'+name)})
    if props:
        tag["Properties"] = nb.Compound({k:nb.String(v) for k,v in props.items()})
    return tag


def port(root):
    blocks = np.array(root["Blocks"]).view("u1").reshape(25,80,68)
    meta = np.asarray(root["Data"]).reshape(blocks.shape)
    palette, grid = [], np.zeros(blocks.shape, dtype=int)
    for code in np.unique(blocks.astype(int)*16+meta):
        b, d = divmod(int(code),16)
        name, props = port_state(b,d)
        mask = (blocks==b) & (meta==d)
        if name.endswith("_fence") or name.endswith("_pane") or name=="iron_bars":
            for y,z,x in np.argwhere(mask):
                links = {}
                for key,dx,dz in (("west",-1,0),("east",1,0),("north",0,-1),("south",0,1)):
                    if 0<=x+dx<68 and 0<=z+dz<80 and blocks[y,z+dz,x+dx] not in (0,9,50,51):
                        links[key] = "true"
                grid[y,z,x] = len(palette)
                palette.append(state(name,links))
        else:
            grid[mask] = len(palette)
            palette.append(state(name,props))
    return palette,grid


def fort(root):
    region, = root["Regions"].values()
    palette = region["BlockStatePalette"]
    # Litematica stores negative extents relative to the minimum corner.
    dims = tuple(abs(int(region["Size"][axis])) for axis in "yzx")
    raw = np.append(np.asarray(region["BlockStates"],dtype=np.uint64),np.uint64(0))
    bits = max(2,(len(palette)-1).bit_length())
    offsets = np.arange(np.prod(dims),dtype=np.uint64)*bits
    i,b = offsets//64, offsets%64
    grid = (((raw[i] >> b) | (raw[i+1] << (64-b))) & ((1<<bits)-1)).astype(int).reshape(dims)
    assert np.count_nonzero(grid)==53106
    return palette,grid


def template(root):
    w,h,l = map(int,root["size"])
    grid = np.full((h,l,w),-1,dtype=int)
    for block in root["blocks"]:
        x,y,z = map(int,block["pos"])
        grid[y,z,x] = int(block["state"])
    return root["palette"],grid


def packed(palette, grid, *, keep_air=False):
    # Keep visual block states only. No entities, commands, inventories, spawn rules or loot.
    palette = nb.List[nb.Compound](palette)
    for idx,p in enumerate(palette):
        key = str(p["Name"])
        if keep_air and key in ("minecraft:air","minecraft:cave_air"):
            continue
        if key in ("minecraft:air","minecraft:structure_void","minecraft:cave_air","minecraft:jigsaw",
                   "minecraft:structure_block","minecraft:spawner","minecraft:fire","minecraft:lava",
                   "minecraft:command_block","minecraft:chain_command_block","minecraft:repeating_command_block",
                   "minecraft:dispenser","minecraft:tnt","minecraft:player_head"):
            grid[grid==idx] = -1
        elif key=="minecraft:grass":
            p["Name"] = nb.String("minecraft:short_grass")
        elif key=="minecraft:iron_chain":
            p["Name"] = nb.String("minecraft:chain")
        elif key.endswith("_ore"):
            palette[idx] = state("stone",{})
        elif key.endswith("_leaves"):
            p.setdefault("Properties",nb.Compound())["persistent"] = nb.String("true")
    h,l,w = grid.shape
    flat = grid.ravel()
    keep = np.flatnonzero(flat>=0)
    return nb.Compound(dict(size=nb.IntArray([w,h,l]), palette=palette, pos=nb.IntArray(keep),
                            states=nb.IntArray(flat[keep])))


def prepare(folder,game):
    install(game)
    models = nb.File()
    for name,sha in INPUTS.items():
        file = folder/name
        if not file.is_file():
            raise FileNotFoundError(f'Missing original {file}. Keeping existing library.')
        if hashlib.sha256(file.read_bytes()).hexdigest()!=sha:
            raise ValueError(f"Review new dimensions and palette before changing {name}")
        root = nb.load(file)
        key,decode = {".nbt":("castle",template),".schematic":("port",port),".litematic":("fort",fort)}[file.suffix]
        models[key] = packed(*decode(root))
    for slug,base,entries in [
        ("epic-structures-villages","minecraft/structure/village/plains/",
         ["town_centers/plains_fountain_01","town_centers/plains_meeting_point_2"]+
         ["houses/plains_"+n for n in "armorer_house_1 big_house_1 butcher_shop_1 cartographer_1 fisher_cottage_1 fletcher_house_1 library_1 library_2 masons_house_1 medium_house_1 medium_house_2 small_house_1 small_house_3 small_house_6 tool_smith_1 temple_3 weaponsmith_1".split()]),
        ("tidal-towns","joshie/structure/village/ocean/",["pieces/market","houses/cartographer_tower","houses/fisherman_hut","centers/center"]),
        ("medieval-buildings","medieval_buildings/structure/",["tower","ship","house_1","house_2"]),
        ("MoogsVoyagerStructures","mvs/structure/1_21_0/nature/",["medium_jungle_palm","medium_oak_tree","small_oak_tree"]),
    ]:
        file = next((ROOT/"run/mods").glob(slug+"-*.jar")) if slug.startswith("Moogs") else game/LIB/(slug+".jar")
        with zipfile.ZipFile(file) as jar:
            for entry in entries:
                data = jar.read("data/"+base+entry+".nbt")
                root = nb.File.parse(io.BytesIO(gzip.decompress(data)))
                key = entry.split("/")[-1].removeprefix("plains_")
                models[key] = packed(*template(root))
    from smp_island_packs import residences
    residences(models)
    target = game/LIB/"reino.nbt"
    temporary = target.with_suffix(".nbt.tmp")
    models.save(temporary,gzipped=True)
    if set(nb.load(temporary)) != set(models):
        raise ValueError("Incomplete kingdom library")
    temporary.replace(target)
    print(target,len(models),"templates",sum(len(t["pos"]) for t in models.values()),"blocks")


if __name__=="__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("--builds",type=Path,required=True)
    cli.add_argument("--game",type=Path,default=ROOT/"run")
    args = cli.parse_args()
    prepare(args.builds,args.game)
