"""Prepare the Pirate Cove's timber settlement and five isolated discoveries."""

import argparse
import gzip
import hashlib
import io
from pathlib import Path
import zipfile

import nbtlib as nb

from smp_kingdom import packed, state, template

TOWNS="t_and_t-fabric-neoforge-1.13.11.jar"
TAVERNS="dungeons-and-taverns-v4.4.4.jar"
MVS="MoogsVoyagerStructures-universal-1.21-5.2.1.jar"
TAIGA="data/kaisyn/structure/village/snowy_taiga_viking/houses/snowy_taiga_"
SWAMP="data/minecraft/structure/village_swamp/swamp_village_"
MVS_ROOT="data/mvs/structure/1_21_0"
MODELS={
    "pirata_porto_taberna": (TAVERNS, SWAMP+"house6.nbt",
                             "2a500926d6705bd284e6e2c7e21ade99bd3388a263ee98c04eaafb284b04bd65"),
    "pirata_porto_armaria": (TOWNS, TAIGA+"armorer_1.nbt",
                             "99c0872b3b496833070b8bd599966dc950f9b6210003c8638cc1575531b80a04"),
    "pirata_porto_cartas": (TOWNS, TAIGA+"library_1.nbt",
                            "022188a0442f2b00dad9b3a40ff46ed07d2854724653ece2c982ddf50c634717"),
    "pirata_porto_oficina": (TAVERNS, SWAMP+"fletching2.nbt",
                             "e2a92e7860b0a13ceec67f6e9b19e683e3d672c97fad1dfc0979153e4a2b5bbe"),
    "pirata_porto_longhouse": (TAVERNS, SWAMP+"house1.nbt",
                               "d1fae7c837d4bda3bf87970e4873d6dbbde3cfd3fa261c1064edc97756011611"),
    "pirata_porto_moradia": (TAVERNS, SWAMP+"house2.nbt",
                             "6f57677abfa482c673f3f0c922fae34aa5896a5f0cf7306c6967f2d5ad0c1309"),
    "pirata_porto_alojamento": (TOWNS, TAIGA+"small_house_4.nbt",
                                "bc28f33b54c6265040e64e75847a8a481115b90d1226ba75cd91efc929b3345b"),
    "pirata_facho": ("fishermans_haven-3.0507-neoforge-1.21.1.jar", "data/fishermans_haven/structure/lighthouse.nbt",
                     "d72fe7b09aaf6d65652ef1ece99ca01aecd5f9e6d19d386aedbdfe5711067133"),
    "pirata_vigia": (TAVERNS, SWAMP+"cartography.nbt",
                     "1beaf144bc44e1b9760ee33fbd71b696c79e377b61dd82c97145fb34214e76f1"),
    "pirata_deposito": (MVS, f"{MVS_ROOT}/shed.nbt",
                        "1a62c956e951388d135218d7bfcae6fa8c93a63f3367ed084effe94c32ee3861"),
    "pirata_fogueira": (MVS, f"{MVS_ROOT}/other_decoration/fire_camp.nbt",
                        "74c0f21a26dfd58c3e857ea2f1101387ee069ba6ed468fb94ddba5ada2a81f8b"),
    "pirata_bote": (TOWNS, "data/kaisyn/structure/ships/village_ocean/pieces/small_ship/small_ship_1.nbt",
                    "349555c26b2e1d65f45816ae44169a86af1b7a6f1e3c5909491a0ccf390fe573"),
}


def convert(model, name):
    palette,grid=template(model)
    if max(grid.shape[1:])>14:
        raise ValueError(f"Unexpected footprint for {name}")
    for idx,entry in enumerate(list(palette)):
        block=str(entry["Name"])
        if block=="fishermans_haven:rusty_chain" and name=="pirata_facho":
            facing=str(entry["Properties"]["facing"])
            palette[idx]=state("chain",dict(axis="x" if facing in {"west","east"} else "z",
                                            waterlogged="false"))
        elif not block.startswith("minecraft:"):
            raise ValueError(f"Unexpected block {block} in {name}")
        if block in {"minecraft:snow","minecraft:snow_block","minecraft:structure_void",
                     "minecraft:grass_block","minecraft:dirt","minecraft:water"}:
            grid[grid==idx]=-1
        elif block=="minecraft:white_wool" and name=="pirata_bote":
            palette[idx]=state("red_wool",{})
    if name.startswith("pirata_porto_"):
        awning=len(palette)
        palette.append(state("red_wool",{}))
        light=len(palette)
        palette.append(state("lantern",dict(hanging="true",waterlogged="false")))
        for b in model["blocks"]:
            source=palette[int(b["state"])]
            facing=str(source.get("Properties",{}).get("orientation",""))
            if str(source["Name"])!="minecraft:jigsaw" or facing not in {"south_up","west_up"}:
                continue
            x,y,z=map(int,b["pos"])
            def exterior(offset):
                return (z,x+offset) if facing=="south_up" else (z+offset,x)
            for offset in (-1,0,1):
                u,v=exterior(offset)
                if 0<=u<grid.shape[1] and 0<=v<grid.shape[2] and grid[y+3,u,v]<0:
                    grid[y+3,u,v]=awning
            u,v=exterior(1)
            if (0<=u<grid.shape[1] and 0<=v<grid.shape[2] and grid[y+3,u,v]==awning
                    and grid[y+2,u,v]<0):
                grid[y+2,u,v]=light
    for b in model["blocks"]:
        idx=int(b["state"])
        if str(palette[idx]["Name"])=="minecraft:jigsaw" and b["nbt"].get("final_state")=="minecraft:dark_oak_planks":
            x,y,z=map(int,b["pos"])
            grid[y,z,x]=len(palette)
            palette.append(state("dark_oak_planks",{}))
    if name=="pirata_porto_taberna":
        assert grid[1,7,6]>=0 and grid[2,7,6]<0 and grid[3,7,6]<0
        grid[2,7,6]=len(palette)
        palette.append(state("barrel",dict(facing="east",open="false")))
        grid[3,7,6]=len(palette)
        palette.append(state("lantern",dict(hanging="false",waterlogged="false")))
    return packed(palette,grid)


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("mods",type=Path)
    parser.add_argument("base",type=Path)
    parser.add_argument("output",type=Path)
    args=parser.parse_args()
    archive=nb.load(args.base)
    for name,(jar,path,digest) in MODELS.items():
        with zipfile.ZipFile(args.mods/jar) as mod:
            raw=mod.read(path)
        payload=gzip.decompress(raw)
        if digest not in (hashlib.sha256(raw).hexdigest(),hashlib.sha256(payload).hexdigest()):
            raise ValueError(f"Review changed source for {name}")
        archive[name]=convert(nb.File.parse(io.BytesIO(payload)),name)
        if not len(archive[name]["pos"]):
            raise ValueError(f"Empty model for {name}")
        print(name,tuple(map(int,archive[name]["size"])),len(archive[name]["pos"]))
    temporary=args.output.with_suffix(".nbt.tmp")
    archive.save(temporary,gzipped=True)
    temporary.replace(args.output)


if __name__=="__main__":
    main()
