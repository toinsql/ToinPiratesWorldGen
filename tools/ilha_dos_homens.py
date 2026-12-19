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
    "oficina": "mason_1",
    "cordas": "fletcher_1",
    "pesca": "fisher_1",
    "cartas": "cartographer_1",
    "ferreiro": "toolsmith_and_weaponsmith_1",
    "piloto": "medium_house_1",
    "remadores": "medium_house_2",
    "lanterna": "meadow_swiss/meadow_lamp_1",
    "via": "old_growth_taiga_polish/streets/straight_01",
}


def extract(jar, role, source):
    if role not in {"lanterna", "via"}:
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
    if role == "oficina" and "minecraft:stonecutter" not in blocks:
        raise ValueError("Missing stonecutter")
    print(role, list(map(int, visual["size"])), len(blocks))
    return visual


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("game", type=Path)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    out = args.output or args.game / "config/tpirateswg/smp-structures/ilha_dos_homens.nbt"
    with ZipFile(args.game / "mods/t_and_t-fabric-neoforge-1.13.11.jar") as jar:
        data = {"ilha_dos_homens_" + k: extract(jar, k, v) for k, v in PIECES.items()}
    with out.open("xb") as dest:
        nb.File(data).save(dest, gzipped=True)
