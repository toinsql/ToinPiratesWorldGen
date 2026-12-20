"""Extract only inspected visual T&T village pieces into a separate, private library."""
import argparse
import gzip
import io
from pathlib import Path
from zipfile import ZipFile

import nbtlib as nb
from smp_kingdom import packed, state, template

PREFIX = "data/kaisyn/structure/village/"
PIECES = {
    "oficina": "snowy_taiga_viking/houses/snowy_taiga_mason_1",
    "cordas": "fletcher_1",
    "pesca": "snowy_taiga_viking/houses/snowy_taiga_fisher_1",
    "cartas": "cartographer_1",
    "ferreiro": "snowy_taiga_viking/houses/snowy_taiga_toolsmith_1",
    "piloto": "medium_house_1",
    "remadores": "medium_house_2",
    "lanterna": "meadow_swiss/meadow_lamp_1",
    "via": "old_growth_taiga_polish/streets/straight_01",
}


def extract(jar, role, source):
    if "/" not in source:
        source = "old_growth_taiga_polish/houses/old_growth_taiga_" + source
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
        grid = grid[:1].transpose(0, 2, 1)
        if any(i < 0 or palette[int(i)]["Name"] != "minecraft:gravel" for i in grid.flat):
            raise ValueError("Street changed")
    visual = packed(palette, grid)
    blocks = [str(visual["palette"][i]["Name"]) for i in visual["states"]]
    if role == "cordas" and blocks.count("minecraft:fletching_table") != 1:
        raise ValueError("Missing trading counter")
    if role in {"piloto", "remadores"} and "minecraft:red_bed" not in blocks:
        raise ValueError("Missing crew bed")
    if role == "ferreiro" and "minecraft:smithing_table" not in blocks:
        raise ValueError("Missing forge")
    if role == "pesca" and "minecraft:barrel" not in blocks:
        raise ValueError("Missing fishing barrel")
    if role == "oficina" and "minecraft:stonecutter" not in blocks:
        raise ValueError("Missing stonecutter")
    print(role, list(map(int, visual["size"])), len(blocks))
    return visual


def shipyard():
    """Timber arches, open boat cradle and piers from the author's shipyard view."""
    import numpy as np

    palette, indexes = [], {}
    grid = np.full((18, 34, 31), -1, dtype=np.int32)

    def put(x, y, z, name, **properties):
        key = (name, tuple(sorted(properties.items())))
        if key not in indexes:
            indexes[key] = len(palette)
            palette.append(state(name, properties))
        grid[y, z, x] = indexes[key]

    for z in range(34):
        for x in range(31):
            if 7 <= z <= 26 and 2 <= x <= 28 or z < 7 and 12 <= x <= 18 or z > 26 and (2 <= x <= 6 or 24 <= x <= 28):
                put(x, 0, z, "spruce_planks")
    for z in (7, 13, 19, 26):
        for x in (3, 27):
            for y in range(9):
                put(x, y, z, "stripped_dark_oak_log", axis="y")
        for x in range(3, 28):
            rise = min(7, (x - 3) * 2, (27 - x) * 2)
            put(x, 8 + rise, z, "stripped_dark_oak_log", axis="x")
            if x < 8 or x > 22:
                put(x, 7 + rise, z, "spruce_planks")
        for x in (6, 24):
            put(x, 10, z, "chain", axis="y")
            put(x, 9, z, "lantern", hanging="true")
    for z in range(6, 28):
        for x in range(2, 29):
            y = 9 + min(7, (min(x - 2, 28 - x) + 1) * 2 // 3)
            put(x, y, z, "spruce_slab" if x in (2, 3, 27, 28) else "brick_slab",
                type="top" if x % 2 else "bottom")
    for z in range(10, 24):
        half = min(4, z - 9, 24 - z)
        put(11, 2, z, "stripped_dark_oak_log", axis="z")
        for side, direction in ((-1, "east"), (1, "west")):
            for step in range(1, half + 1):
                name = "spruce_stairs" if step == half else "spruce_planks"
                put(11 + side * step, 2 + step // 2, z, name,
                    **({"facing": direction} if step == half else {}))
        if z in (11, 16, 21):
            for x in range(8, 15):
                put(x, 1, z, "stripped_dark_oak_log", axis="x")
    for x, z, item in ((23, 11, "stonecutter"), (24, 13, "crafting_table"),
                      (23, 17, "barrel"), (24, 20, "smithing_table"), (22, 21, "barrel")):
        put(x, 1, z, item)
    for z in (10, 16, 22, 30, 33):
        for x in (2, 28):
            put(x, 0, z, "stripped_dark_oak_log", axis="y")
            put(x, 1, z, "spruce_fence")
            if z in (16, 30, 33):
                put(x, 2, z, "lantern")
    for x in (18, 20, 22):
        put(x, 7, 26, "red_wool" if x == 20 else "white_wool")
        put(x, 8, 26, "spruce_fence", east="true", west="true")
    model = packed(palette, grid)
    print("estaleiro", list(map(int, model["size"])), len(model["states"]))
    return model


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("game", type=Path)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    out = args.output or args.game / "config/tpirateswg/smp-structures/ilha_dos_homens.nbt"
    with ZipFile(args.game / "mods/t_and_t-fabric-neoforge-1.13.11.jar") as jar:
        data = {"ilha_dos_homens_" + k: extract(jar, k, v) for k, v in PIECES.items()}
    data["ilha_dos_homens_estaleiro"] = shipyard()
    with out.open("xb") as dest:
        nb.File(data).save(dest, gzipped=True)
