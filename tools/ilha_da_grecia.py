"""Import the author's local copy of Losenoc's Ancient Greek House for private SMP use."""
import argparse
import hashlib
from pathlib import Path

import nbtlib as nb
import numpy as np

from smp_kingdom import packed, state


def indices(data, count):
    values = []
    value = shift = 0
    for byte in data:
        value |= (int(byte) & 127) << shift
        if int(byte) & 128:
            shift += 7
            if shift > 28:
                raise ValueError("Invalid Sponge palette index")
        else:
            values.append(value)
            value = shift = 0
    if shift or len(values) != count:
        raise ValueError("Unexpected number of block indices")
    return values


def prepare(path):
    digest = "b85267ed10916816a75b54719d89b289cdf7f52ff79b81ba9d27cffe6f01846e"
    if hashlib.sha256(path.read_bytes()).hexdigest() != digest:
        raise ValueError("Reinspect the changed source before importing")
    source = nb.load(path)["Schematic"]
    dims = tuple(map(int, (source["Height"], source["Length"], source["Width"])))
    if dims != (19, 31, 27) or int(source["Version"]) != 3:
        raise ValueError("Unexpected Sponge layout")
    blocks = source["Blocks"]
    palette = []
    for key, index in sorted(blocks["Palette"].items(), key=lambda entry: int(entry[1])):
        name, _, properties = str(key).removesuffix("]").partition("[")
        assert int(index) == len(palette) and name.startswith("minecraft:")
        if name == "minecraft:iron_block":
            name = "minecraft:quartz_block"
        palette.append(state(name[10:], dict(p.split("=") for p in properties.split(",") if p)))
    grid = np.array(indices(blocks["Data"], np.prod(dims))).reshape(dims)
    keep = {"minecraft:bricks", "minecraft:orange_wool"}
    ground = [i for i, tag in enumerate(palette) if str(tag["Name"]) not in keep]
    grid[0][np.isin(grid[0], ground)] = -1
    # Retain the original support directly below lower doors, without importing the garden terrain.
    floor = len(palette)
    palette.append(state("smooth_quartz", {}))
    for index, block in enumerate(palette):
        if block["Name"] == "minecraft:spruce_door":
            grid[0][grid[1] == index] = floor
    for index, block in enumerate(palette):
        if str(block["Name"]) in {
            "minecraft:lever", "minecraft:stone_button", "minecraft:oak_wall_sign",
            "minecraft:oak_pressure_plate", "minecraft:stone_pressure_plate",
            "minecraft:tall_grass", "minecraft:short_grass",
        }:
            grid[grid == index] = -1
    model = packed(palette, grid)
    names = [str(model["palette"][i]["Name"]) for i in model["states"]]
    assert "minecraft:black_bed" in names and names.count("minecraft:spruce_door") == 20
    return model


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path, help="Private config/tpirateswg/smp-structures directory")
    parser.add_argument("--source", type=Path, default=Path("F:/Structure Pack/29465.schem"))
    args = parser.parse_args()
    model = prepare(args.source)
    print(list(map(int, model["size"])), len(model["pos"]))
    out = args.directory / "ilha_da_grecia.nbt"
    with out.open("xb") as stream:
        nb.File({"ilha_da_grecia_casa": model}).save(stream, gzipped=True)
