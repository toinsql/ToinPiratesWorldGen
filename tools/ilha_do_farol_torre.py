"""Build a private Farol palette from two inspected installed-mod templates."""

import argparse
import gzip
import io
from pathlib import Path
from zipfile import ZipFile

import nbtlib as nb

from smp_kingdom import packed, state, template


def extract(jar, name, dimensions):
    with ZipFile(jar) as archive:
        raw = archive.read(name)
    nbt = nb.File.parse(io.BytesIO(gzip.decompress(raw)))
    if tuple(nbt["size"]) != dimensions:
        raise ValueError(f"Unexpected shape for {name}")
    palette, grid = template(nbt)
    for i, entry in enumerate(palette):
        name = str(entry["Name"])
        if name in {"minecraft:jigsaw", "minecraft:structure_block", "minecraft:structure_void"}:
            grid[grid == i] = -1
        elif name == "fishermans_haven:rusty_chain":
            props = {k: str(v) for k, v in entry.get("Properties", {}).items() if k in {"axis", "waterlogged"}}
            palette[i] = state("chain", props)
    return palette, grid


def make(game, output):
    tower, volume = extract(
        game / "mods/fishermans_haven-3.0507-neoforge-1.21.1.jar",
        "data/fishermans_haven/structure/lighthouse.nbt", (9, 26, 11),
    )
    if volume[1, 6, 3] >= 0 and str(tower[int(volume[1, 6, 3])]["Name"]) != "minecraft:air":
        raise ValueError("The interior spot for the faroleiro counter is occupied")
    volume[1, 6, 3] = len(tower)
    tower.append(state("crafting_table", {}))
    house, rooms = extract(
        game / "mods/t_and_t-fabric-neoforge-1.13.11.jar",
        "data/kaisyn/structure/village/beach_lighthouse/side/beach_main_house_1.nbt",
        (9, 10, 14),
    )
    items = {"ilha_do_farol_torre": packed(tower, volume),
             "ilha_do_farol_refugio": packed(house, rooms)}
    with output.open("xb") as stream:
        nb.File(items).save(stream, gzipped=True)
    for name, model in items.items():
        print(name, list(model["size"]), len(model["pos"]))


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("game", type=Path)
    cli.add_argument("--output", required=True, type=Path)
    args = cli.parse_args()
    make(args.game, args.output)
