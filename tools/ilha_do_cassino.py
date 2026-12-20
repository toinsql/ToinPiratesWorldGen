"""Prepare the coastal tavern and five Casino discoveries in a private snapshot."""

import argparse
import gzip
import hashlib
import io
from pathlib import Path
import zipfile

import nbtlib as nb
import numpy as np

from smp_kingdom import packed, state, template

TAVERN = "tuber-tavern-by-itstophateditsyt-dc-tophatyt-yt-tophat-afk.nbt"
TAVERN_DIGEST = "370878bf579e8bea08a4ea9fd122092c5ea89598785fcf2bc08b492a3c8a8006"
DISCOVERIES = {
    "cassino_banca": ("stall/orange_stall.nbt",
                       "673694a1974967016c4efc070eb561b417c5cf408717a8dcd9ba609a8396a61c"),
    "cassino_fonte": ("stone_fountain.nbt",
                       "ce2413c7e8e8c8bc30a4afd3eb9e665f01fca2e0d4e6cef377560c44efa7076c"),
    "cassino_jardim": ("other_decoration/lecturn_garden.nbt",
                        "7416c01ac78ef3ff65f9e0605541a1252efa804a9aa40411583e229542b1278b"),
    "cassino_poco": ("well/small_copper_well.nbt",
                      "41a85ee148c1382787db8f341579569d147978c024054785030e83ad6475d36c"),
    "cassino_refugio": ("houses/small_swamp_house.nbt",
                         "a921b35082e52db04bc65cef684a9c7632e1497221b2ede56a679631f4cac915"),
}


def read(raw, digest, name):
    payload = gzip.decompress(raw) if raw.startswith(b"\x1f\x8b") else raw
    if digest not in (hashlib.sha256(raw).hexdigest(), hashlib.sha256(payload).hexdigest()):
        raise ValueError(f"Review changed source for {name}")
    return nb.File.parse(io.BytesIO(payload))


def tavern(raw):
    source=read(raw,TAVERN_DIGEST,TAVERN)
    palette, grid=template(source)
    assert tuple(grid.shape)==(26,42,33)
    for idx,entry in enumerate(list(palette)):
        name=str(entry["Name"]).removeprefix("minecraft:")
        properties={key:str(value) for key,value in entry.get("Properties",{}).items()}
        if name in {"grass_block","dirt","pale_moss_carpet","redstone_wire","repeater","spruce_wall_sign"}:
            grid[grid==idx]=-1
        elif name.endswith("_shelf"):
            palette[idx]=state(name.removesuffix("_shelf")+"_planks",{})
        elif name in {"glass","glass_pane"}:
            palette[idx]=state("orange_stained_"+name,properties)
        elif name in {"redstone_lamp","waxed_copper_bulb"}:
            palette[idx]=state("shroomlight",{})
        elif name=="redstone_block":
            palette[idx]=state("spruce_planks",{})
        elif name in {"deepslate_brick_stairs","deepslate_brick_slab"}:
            for oxidation in ("exposed","weathered"):
                palette.append(state(f"waxed_{oxidation}_cut_copper_"+name.rsplit("_",1)[1],properties))
            for y,z,x in np.argwhere(grid==idx):
                if y>=12:
                    grid[y,z,x]=len(palette)-2+int((z//4+x//3)%5<2)

    def block(name, **properties):
        palette.append(state(name,properties))
        return len(palette)-1

    deck=block("dark_oak_planks")
    post=block("dark_oak_fence",north="false",east="false",south="false",west="false",waterlogged="false")
    light=block("lantern",hanging="false",waterlogged="false")
    green=block("green_carpet")
    red=block("red_carpet")
    counter_x,counter_z=21,10
    assert grid[0,counter_z,counter_x]>=0 and grid[1,counter_z,counter_x]<0
    grid[1,counter_z,counter_x]=block("barrel",facing="up",open="false")
    grid[0,36:42,7:26]=deck
    for x in (7,12,19,25):
        for y,material in ((1,post),(2,light)):
            assert grid[y,40,x]<0
            grid[y,40,x]=material
    for x in (9,11,20,22):
        grid[1,38,x]=deck
        grid[2,38,x]=green
        grid[1,39,x]=red

    for x in (15,16):
        assert str(palette[int(grid[1,34,x])]["Name"])=="minecraft:spruce_door"
        assert all(grid[y,z,x]<0 for y in (1,2) for z in range(35,42))
    return packed(palette, grid)


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("mods",type=Path)
    parser.add_argument("structure_pack",type=Path)
    parser.add_argument("base",type=Path)
    parser.add_argument("output",type=Path)
    args=parser.parse_args()
    archive=nb.load(args.base)
    archive["cassino_salao"]=tavern((args.structure_pack/TAVERN).read_bytes())
    with zipfile.ZipFile(args.mods/"MoogsVoyagerStructures-universal-1.21-5.2.1.jar") as jar:
        for name,(path,digest) in DISCOVERIES.items():
            model=read(jar.read(f"data/mvs/structure/1_21_0/{path}"),digest,name)
            palette, grid=template(model)
            if max(grid.shape[1:])>14:
                raise ValueError(f"Unexpected footprint for {name}")
            archive[name]=packed(palette, grid)
    for name in ("cassino_salao",*DISCOVERIES):
        print(name,tuple(map(int,archive[name]["size"])),len(archive[name]["pos"]))
    temporary=args.output.with_suffix(".nbt.tmp")
    archive.save(temporary,gzipped=True)
    temporary.replace(args.output)


if __name__=="__main__":
    main()
