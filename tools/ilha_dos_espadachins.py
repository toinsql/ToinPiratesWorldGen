"""Extract only inspected visual T&T village pieces into a separate, private library."""
import argparse
import gzip
import io
from pathlib import Path
from zipfile import ZipFile

import nbtlib as nb
from smp_kingdom import packed, state, template

PREFIX = "data/kaisyn/structure/village/flower_forest_japanese/"
PIECES = {
    "arcos": "houses/flower_forest_fletcher_1",
    "armas": "houses/flower_forest_weaponsmith_1",
    "escola": "houses/flower_forest_library_1",
    "mestre": "houses/flower_forest_medium_house_1",
    "aprendizes": "houses/flower_forest_large_house_1",
    "artesao": "houses/flower_forest_small_house_2",
    "jardim": "houses/flower_forest_park_1",
    "lanterna": "flower_forest_lamp_1",
    "via": "streets/straight_03",
}


def extract(jar, role, source):
    tag = nb.File.parse(io.BytesIO(gzip.decompress(jar.read(PREFIX + source + ".nbt"))))
    palette, grid = template(tag)
    for b in tag["blocks"]:
        if palette[b["state"]]["Name"] != "minecraft:jigsaw":
            continue
        x, y, z = map(int, b["pos"])
        final = str(b["nbt"]["final_state"])
        name, _, props = final.removesuffix("]").partition("[")
        if name in ("minecraft:structure_void", "minecraft:air"):
            grid[y,z,x] = -1
        else:
            if not name.startswith("minecraft:"):
                raise ValueError(final)
            grid[y,z,x] = len(palette)
            palette.append(state(name[10:], dict(pair.split("=") for pair in props.split(",") if pair)))
    if role == "via":
        grid = grid[:1, :, :3]
        if any(i < 0 or palette[int(i)]["Name"] != "minecraft:cobblestone" for i in grid.flat):
            raise ValueError("Street changed")
    visual = packed(palette, grid)
    blocks = [str(visual["palette"][i]["Name"]) for i in visual["states"]]
    if role == "arcos" and blocks.count("minecraft:fletching_table") != 1:
        raise ValueError("Missing trading counter")
    if role == "mestre" and "minecraft:white_bed" not in blocks:
        raise ValueError("Missing teacher bed")
    print(role, list(map(int, visual["size"])), len(blocks))
    return visual


def bridge(game):
    library = game / "config/tpirateswg/smp-structures/ilhas/yungs-bridges.zip"
    with ZipFile(library) as jar:
        data = jar.read("data/yungsbridges/structure/bridge/wood/15_0.nbt")
    source = nb.File.parse(io.BytesIO(gzip.decompress(data) if data.startswith(b"\x1f\x8b") else data))
    if list(source["size"]) != [3, 4, 15]:
        raise ValueError("Changed coastal bridge shape")
    palette, grid = template(source)
    for i, item in enumerate(palette):
        name = str(item["Name"])
        props = {str(k): str(v) for k, v in item.get("Properties", {}).items()}
        if name in {"minecraft:lime_stained_glass", "minecraft:yellow_stained_glass"}:
            palette[i] = state("stripped_spruce_log", {"axis": "y"})
        elif name.startswith("minecraft:oak_"):
            palette[i] = state(name[10:].replace("oak_", "spruce_", 1), props)
    return packed(palette, grid)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("game", type=Path)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    out = args.output or args.game / "config/tpirateswg/smp-structures/ilha_dos_espadachins.nbt"
    with ZipFile(args.game / "mods/t_and_t-fabric-neoforge-1.13.11.jar") as jar:
        data = {"ilha_dos_espadachins_" + k: extract(jar, k, v) for k, v in PIECES.items()}
    data["ilha_dos_espadachins_ponte"] = bridge(args.game)
    with out.open("xb") as dest:
        nb.File(data).save(dest, gzipped=True)
