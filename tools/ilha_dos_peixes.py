"""Prepare a separate private palette. Never package the author's structures in the mod."""
import argparse
import hashlib
from pathlib import Path

import nbtlib as nb
import numpy as np

from smp_kingdom import packed, template

SOURCES = {
    "ilha_dos_peixes_defumador": ("fishing-hut-on-stilts.nbt",
        "d98730ef84b79f314bafaf98208b0e0145ba34fb92336e299d0e154ace27d19e", 1675),
    "ilha_dos_peixes_trapiche": ("fishing-hut.nbt",
        "512453e2b79dc8ce26b673189d2f97737e5540c82c35b85cad5bd059b58c6442", 1750)
}
NATURE = {"water", "air", "structure_void", "sand", "gravel", "kelp", "kelp_plant",
          "seagrass", "tall_seagrass", "stone"}


def extract(path, digest, expected):
    if hashlib.sha256(path.read_bytes()).hexdigest() != digest:
        raise ValueError(f"Reinspect changed model {path}")
    palette, grid = template(nb.load(path))
    for i, state in enumerate(palette):
        if str(state["Name"]).removeprefix("minecraft:") in NATURE:
            grid[grid == i] = -1
    y, z, x = np.where(grid >= 0)
    grid = grid[y.min():y.max()+1, z.min():z.max()+1, x.min():x.max()+1]
    model = packed(palette, grid)
    ids = model["states"]
    names = [str(model["palette"][int(i)]["Name"]) for i in ids]
    if len(ids) != expected or names.count("minecraft:crafting_table") != 1:
        raise ValueError(f"Unexpected contents in {path}")
    print(path.name, list(map(int, model["size"])), len(ids))
    return model


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path, help="Private config/tpirateswg/smp-structures directory")
    parser.add_argument("--source", type=Path, default=Path("F:/Structure Pack"))
    args = parser.parse_args()
    output = args.directory / "ilha_dos_peixes.nbt"
    if output.exists():
        raise FileExistsError(output)
    data = {name: extract(args.source / path, sha, count)
            for name, (path, sha, count) in SOURCES.items()}
    output.parent.mkdir(parents=True, exist_ok=True)
    with output.open("xb") as stream:
        nb.File(data).save(stream, gzipped=True)
