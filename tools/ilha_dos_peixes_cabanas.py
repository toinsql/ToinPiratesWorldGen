"""Extract furnished CTOV cabins as private models for the fish channel."""
import argparse
import gzip
import io
from pathlib import Path
from zipfile import ZipFile

import nbtlib as nb
import numpy as np

from smp_kingdom import packed, state, template

CABINS = (("cabana_rede", "small_2", (7, 13, 11)), ("cabana_remo", "med_2", (13, 13, 8)))


def extract(archive, variant, size):
    member = "data/ctov/structure/village/swamp/house/" + variant + ".nbt"
    source = nb.File.parse(io.BytesIO(gzip.decompress(archive.read(member))))
    if tuple(map(int, source["size"])) != size:
        raise ValueError(f"Changed CTOV cabin {variant}")
    palette, grid = template(source)
    for value, block in enumerate(palette):
        name = str(block["Name"])
        if name == "minecraft:jigsaw":
            for y, z, x in np.argwhere(grid == value):
                if y == 2:
                    grid[y,z,x] = len(palette)
                    palette.append(state("spruce_planks", {}))
                else:
                    grid[y,z,x] = -1
        elif name in {"minecraft:grass_block", "minecraft:dirt", "minecraft:water"}:
            grid[grid == value] = -1
        elif not name.startswith("minecraft:"):
            raise ValueError(name)
    model = packed(palette, grid)
    names = [str(model["palette"][int(i)]["Name"]) for i in model["states"]]
    if "minecraft:magenta_bed" not in names or names.count("minecraft:oak_door") != 2:
        raise ValueError(f"Unusable interior in {variant}")
    print(variant, size, len(names))
    return model


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path, help="Private config/tpirateswg/smp-structures directory")
    parser.add_argument("--ctov", type=Path)
    args = parser.parse_args()
    archive = args.ctov or args.directory / "ilhas/ct-overhaul-village.zip"
    with ZipFile(archive) as ctov:
        models = {"ilha_dos_peixes_" + name: extract(ctov, source, size)
                  for name, source, size in CABINS}
    with (args.directory / "ilha_dos_peixes_cabanas.nbt").open("xb") as stream:
        nb.File(models).save(stream, gzipped=True)
