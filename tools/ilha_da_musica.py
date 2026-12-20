"""Prepare two private structures for the lavender village from the author's local files."""
import argparse
import hashlib
from pathlib import Path

import nbtlib as nb
import numpy as np

from smp_kingdom import packed, state, template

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


if __name__ == "__main__":
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path, help="Private config/tpirateswg/smp-structures directory")
    parser.add_argument("--source", type=Path, default=Path("F:/Structure Pack"))
    args=parser.parse_args()
    models={"ilha_da_musica_"+role:extract(role,args.source/name,digest)
            for role,(name,digest) in MODELS.items()}
    with (args.directory/"ilha_da_musica.nbt").open("xb") as stream:
        nb.File(models).save(stream,gzipped=True)
