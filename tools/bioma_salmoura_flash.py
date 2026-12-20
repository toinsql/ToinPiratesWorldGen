"""Install the reviewed local biomes' models into a private Salmoura library."""

import argparse
from copy import deepcopy
import gzip
import hashlib
import io
import json
from pathlib import Path
from zipfile import ZipFile

import nbtlib as nb

from smp_kingdom import ROOT, packed, template

MVS = "MoogsVoyagerStructures-universal-1.21-5.2.1.jar"
DNT = "dungeons-and-taverns-v4.4.4.jar"
MVS_PATH = "data/mvs/structure/1_21_0/"
DNT_PATH = "data/nova_structures/structure/"
MODELS = {
    "bioma_marsh_lookout": (DNT, DNT_PATH + "firewatch_tower/firewatch_swamp.nbt"),
    "bioma_marsh_hut": (MVS, MVS_PATH + "houses/small_swamp_house.nbt"),
    "bioma_marsh_ruin": (MVS, MVS_PATH + "ruins/statue_ruins.nbt"),
    "bioma_marsh_well": (MVS, MVS_PATH + "well/small_copper_well.nbt"),
    "bioma_baobab_well": (MVS, MVS_PATH + "well/wells/acacia_well.nbt"),
    "bioma_baobab_horse_camp": (MVS, MVS_PATH + "other_decoration/small_horse_campsite.nbt"),
    "bioma_baobab_trade": (MVS, MVS_PATH + "stall/orange_stall.nbt"),
    "bioma_baobab_timber": (MVS, MVS_PATH + "log_pile/acacia_log_pile.nbt"),
    "bioma_woodland_hut": (DNT, DNT_PATH + "remnant/woodland_hut.nbt"),
    "bioma_woodland_remnant": (DNT, DNT_PATH + "remnant/medium_remnant.nbt"),
    "bioma_woodland_shed": (MVS, MVS_PATH + "shed.nbt"),
    "bioma_woodland_spring": (MVS, MVS_PATH + "stone_fountain.nbt"),
    "bioma_lavender_beekeeper": (DNT, DNT_PATH + "remnant/bee_keeper.nbt"),
    "bioma_lavender_windmill": (MVS, MVS_PATH + "other_decoration/small_windmill.nbt"),
    "bioma_lavender_garden": (MVS, MVS_PATH + "other_decoration/lecturn_garden.nbt"),
    "bioma_lavender_bench": (MVS, MVS_PATH + "other_decoration/medium_bench.nbt"),
    "bioma_rose_dye_stall": (MVS, MVS_PATH + "stall/pink_stall.nbt"),
    "bioma_rose_garden_ruin": (DNT, DNT_PATH + "remnant/ruin_smith.nbt"),
    "bioma_rose_lantern_cache": (MVS, MVS_PATH + "other_decoration/lamp_chest.nbt"),
    "bioma_rose_well": (MVS, MVS_PATH + "well/small_well.nbt"),
}
SOURCE_SOIL = {
    "grass_block", "dirt", "coarse_dirt", "podzol", "mud", "water",
    "moss_block", "rooted_dirt", "sand", "red_sand", "gravel",
}


def import_model(archive, path):
    root = nb.File.parse(io.BytesIO(gzip.decompress(archive.read(path))))
    palette, grid = template(root)
    palette = deepcopy(palette)
    for index, state in enumerate(palette):
        namespace, block = str(state["Name"]).split(":", 1)
        if namespace != "minecraft":
            raise ValueError(f"Unexpected block namespace in {path}: {namespace}")
        if block in SOURCE_SOIL:
            # The site supplies its own terrain. Leave air and native ground
            # between foundations, including where the source contains a pool.
            grid[0][grid[0] == index] = -1
        if block == "water":
            grid[grid == index] = -1
        properties = state.get("Properties")
        if properties and "waterlogged" in properties:
            properties["waterlogged"] = nb.String("false")
    model = packed(palette, grid)
    width, _, length = model["size"]
    if min(width, length) < 1 or max(width, length) > 14 or not len(model["pos"]):
        raise ValueError(f"Outpost footprint cannot fit a chunk: {path}")
    return model


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--mods", type=Path, required=True)
    parser.add_argument("--library", type=Path, required=True, help="Existing private salmoura.nbt")
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    if args.library.resolve() == args.output.resolve():
        parser.error("Choose a separate output path to preserve the existing private library.")

    inventory = json.loads((ROOT / "docs/smp/references/mod-research/inventory.json").read_text(encoding="utf-8"))
    models = nb.load(args.library, gzipped=True)
    for filename in sorted({source[0] for source in MODELS.values()}):
        path = args.mods / filename
        with path.open("rb") as stream:
            if hashlib.file_digest(stream, "sha256").hexdigest() != inventory[filename]["sha256"]:
                raise ValueError(f"Local mod differs from the reviewed inventory: {filename}")
        with ZipFile(path) as archive:
            for name, (jar, member) in MODELS.items():
                if jar == filename:
                    models[name] = import_model(archive, member)
                    print(name, list(map(int, models[name]["size"])), len(models[name]["pos"]))
    args.output.parent.mkdir(parents=True, exist_ok=True)
    models.save(args.output, gzipped=True)


if __name__ == "__main__":
    main()
