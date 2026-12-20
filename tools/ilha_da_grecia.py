"""Import the author's local copy of Losenoc's Ancient Greek House for private SMP use."""
import argparse
import gzip
import io
import hashlib
from pathlib import Path
from zipfile import ZipFile

import nbtlib as nb
import numpy as np

from smp_kingdom import packed, state, template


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


def coastal_house(archive, filename):
    path="data/ctov/structure/village/desert_oasis/house/"+filename+".nbt"
    model=nb.File.parse(io.BytesIO(gzip.decompress(archive.read(path))))
    palette, grid=template(model)
    plaster={
        "chiseled_sandstone":"chiseled_quartz_block",
        "cut_sandstone":"quartz_bricks",
        "smooth_sandstone":"smooth_quartz",
        "smooth_sandstone_slab":"smooth_quartz_slab",
        "smooth_sandstone_stairs":"smooth_quartz_stairs",
        "sandstone_wall":"diorite_wall",
        "green_bed":"blue_bed",
    }
    for i, original in enumerate(list(palette)):
        name=str(original["Name"]).removeprefix("minecraft:")
        props={k:str(v) for k,v in original.get("Properties",{}).items()}
        if name=="jigsaw":
            for cell in model["blocks"]:
                if int(cell["state"])!=i:
                    continue
                x,y,z=map(int,cell["pos"])
                brick=str(cell["nbt"]["final_state"])
                known={
                    "minecraft:spruce_planks":state("spruce_planks",{}),
                    "minecraft:smooth_sandstone_stairs":state("smooth_quartz_stairs",{"facing":"north"}),
                }
                if brick not in known:
                    raise ValueError(brick)
                grid[y,z,x]=len(palette)
                palette.append(known[brick])
        elif name in plaster:
            palette[i]=state(plaster[name],props)
        elif name in {"spruce_slab","spruce_stairs"}:
            roof=grid[6:]
            roof[roof==i]=len(palette)
            palette.append(state("brick_"+name.split("_")[1],props))
        elif name=="campfire":
            palette[i]=state(name,props|{"lit":"false"})
    result=packed(palette,grid)
    names=[str(result["palette"][i]["Name"]) for i in result["states"]]
    assert names.count("minecraft:blue_bed")==({"med_2":4,"small_4":2}[filename])
    assert names.count("minecraft:spruce_door")==2
    print(filename,list(map(int,result["size"])),len(names))
    return result


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path, help="Private config/tpirateswg/smp-structures directory")
    parser.add_argument("--source", type=Path, default=Path("F:/Structure Pack/29465.schem"))
    parser.add_argument("--ctov", type=Path)
    args = parser.parse_args()
    model = prepare(args.source)
    print(list(map(int, model["size"])), len(model["pos"]))
    data={"ilha_da_grecia_casa":model}
    with ZipFile(args.ctov or args.directory/"ilhas/ct-overhaul-village.zip") as source:
        for role, path in (("terraco","small_4"),("encosta","med_2")):
            data["ilha_da_grecia_"+role]=coastal_house(source,path)
    out = args.directory / "ilha_da_grecia.nbt"
    with out.open("xb") as stream:
        nb.File(data).save(stream, gzipped=True)
