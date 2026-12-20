"""Prepare private structures for the lavender village from the author's local files."""
import argparse
import hashlib
from pathlib import Path

import nbtlib as nb
import numpy as np

from smp_kingdom import packed, state, template

HALL_SOURCE = "tuber-tavern-by-itstophateditsyt-dc-tophatyt-yt-tophat-afk.nbt"
HALL_HASH = "370878bf579e8bea08a4ea9fd122092c5ea89598785fcf2bc08b492a3c8a8006"

MODELS = {
    "moradia": ("cottage-1.nbt", "c68574b0356e3c517667e031b891813bf54d124efca091fd8b2d9c0d14a69d7a"),
    "ensaios": ("casa (2).nbt", "ccee05a9bd328c32c6bfb9c7ae3e635677b2572ac3a90d4e3bee24c989a9181d"),
}


def extract(role, path, digest):
    if hashlib.sha256(path.read_bytes()).hexdigest() != digest:
        raise ValueError(f"Reinspect {path}")
    palette, grid = template(nb.load(path))
    for i, block in enumerate(palette):
        name = str(block["Name"])
        props = {k: str(v) for k, v in block.get("Properties", {}).items()}
        if name in {"minecraft:bush", "minecraft:structure_block", "minecraft:sea_pickle"}:
            grid[grid==i] = -1
        elif name == "minecraft:spruce_shelf":
            palette[i] = state("spruce_planks", {})
        elif name == "minecraft:spruce_door" and props.get("facing") == "null":
            palette[i] = state("spruce_door", props | {"facing": "east", "open": "false"})
        elif name == "minecraft:spruce_door":
            palette[i] = state("spruce_door", props | {"open": "false"})
        elif role == "moradia" and name == "minecraft:moss_block":
            palette[i] = state("terracotta", {})
        elif role == "moradia" and name in {"minecraft:fern", "minecraft:oxeye_daisy", "minecraft:moss_carpet"}:
            roof = grid[grid.shape[0]//2:]
            roof[roof == i] = -1
        elif role=="ensaios" and name in {"minecraft:blast_furnace", "minecraft:smoker"}:
            palette[i] = state("bookshelf", {})
        elif role=="ensaios" and name in {"minecraft:grass_block", "minecraft:dirt", "minecraft:dirt_path"}:
            grid[grid==i] = -1
        elif role=="ensaios" and name == "minecraft:dark_oak_stairs":
            roof = grid[10:]
            roof[roof==i] = len(palette)
            palette.append(state("purpur_stairs", props))
    if role=="moradia":
        grid=grid[1:]
    model=packed(palette,grid)
    names=[str(model["palette"][int(i)]["Name"]) for i in model["states"]]
    if names.count("minecraft:spruce_door")!=2 or not any(n.endswith("_bed") for n in names):
        raise ValueError("Expected door and beds")
    if role=="ensaios" and names.count("minecraft:jukebox")!=1:
        raise ValueError("Expected rehearsal jukebox")
    print(role, list(map(int,model["size"])), len(names))
    return model


def hall(path):
    if hashlib.sha256(path.read_bytes()).hexdigest() != HALL_HASH:
        raise ValueError(f"Reinspect {path}")
    palette, grid = template(nb.load(path))
    for index, block in enumerate(palette):
        name = str(block["Name"]).removeprefix("minecraft:")
        props = {k: str(v) for k, v in block.get("Properties", {}).items()}
        if name in {"grass_block", "dirt", "sea_pickle", "spruce_wall_sign"}:
            grid[grid == index] = -1
        elif name.endswith("_shelf"):
            palette[index] = state("bookshelf", {})
        elif name == "iron_chain":
            palette[index] = state("chain", props)
        elif name == "pale_moss_carpet":
            palette[index] = state("purple_carpet", {})
        elif name == "spruce_door":
            palette[index] = state(name, props | {"open": "false"})
    air = {-1, *(i for i, block in enumerate(palette) if str(block["Name"])
              in {"minecraft:air", "minecraft:cave_air", "minecraft:void_air"})}
    # The paired benches face the house instruments across a clear center aisle.
    for x in (10, 22):
        for z in (19, 23, 27, 31):
            if grid[1, z, x] not in air:
                raise ValueError(f"Obstructed seating at {x}, {z}")
            grid[1, z, x] = len(palette)
            palette.append(state("spruce_stairs", {"half": "bottom", "shape": "straight",
                          "waterlogged": "false", "facing": "east" if x == 10 else "west"}))
    for x, item in ((14, "jukebox"), (18, "note_block")):
        if grid[1, 15, x] not in air or grid[2, 15, x] not in air:
            raise ValueError("Obstructed rehearsal platform")
        grid[1, 15, x] = len(palette)
        palette.append(state(item, {}))
    model = packed(palette, grid)
    print("sala", list(map(int, model["size"])), len(model["states"]))
    return model


if __name__ == "__main__":
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path, help="Private config/tpirateswg/smp-structures directory")
    parser.add_argument("--source", type=Path, default=Path("F:/Structure Pack"))
    args=parser.parse_args()
    models={"ilha_da_musica_"+role:extract(role,args.source/name,digest)
            for role,(name,digest) in MODELS.items()}
    models["ilha_da_musica_sala"] = hall(args.source / HALL_SOURCE)
    with (args.directory/"ilha_da_musica.nbt").open("xb") as stream:
        nb.File(models).save(stream,gzipped=True)
