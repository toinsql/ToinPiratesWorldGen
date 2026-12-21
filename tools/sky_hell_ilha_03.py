"""Build the private model library for the Afrodite profiles of ilha-03."""
from __future__ import annotations

import argparse
import json
from pathlib import Path
from zipfile import ZipFile

import nbtlib

from build_sky_hell_nbt import ROOT, find_jar, pack_model, read_blocks_from_nbt


PROFILE = ROOT / "src/main/resources/data/tpirateswg/sky_hell/ilha_03.json"
OUTPUT = ROOT / "run/config/tpirateswg/smp-structures/sky_hell_ilha_03.nbt"
SOURCES = {
    "sul_arco_das_nuvens": (
        "aquamirae-", "data/aquamirae/structure/surface/arch.nbt"
    ),
    "sul_sinal_apagado": (
        "MoogsVoyagerStructures-", "data/mvs/structure/1_21_0/ruins/ruined_beacon.nbt"
    ),
    "leste_geodo_visitavel": (
        "Cataclysm 1.21.1-", "data/cataclysm/structure/amethyst_nest.nbt"
    ),
    "leste_torre_de_amostras": (
        "MoogsVoyagerStructures-", "data/mvs/structure/1_21_0/houses/diorite_tower.nbt"
    ),
    "oeste_poco_das_nuvens": (
        "MoogsSoaringStructures-", "data/mss/structure/1_21_0/desert_well.nbt"
    ),
    "oeste_refugio_partido": (
        "MoogsVoyagerStructures-", "data/mvs/structure/1_21_0/ruins/small_ruin.nbt"
    ),
}


# Import the actual construction cells while matching the terrain and palette of Afrodite.
CLOUD_GROUND = {
    "dirt": "white_wool",
    "coarse_dirt": "white_wool",
    "rooted_dirt": "calcite",
    "dirt_path": "smooth_quartz",
    "grass_block": "white_wool",
    "moss_block": "white_wool",
    "moss_carpet": "white_carpet",
    "sand": "calcite",
    "gravel": "calcite",
}
PALETTES = {
    "sul_arco_das_nuvens": {
        "packed_ice": "calcite",
        "snow_block": "white_wool",
        "ice": "smooth_quartz",
    },
    "sul_sinal_apagado": {
        "stone": "calcite",
        "stone_bricks": "quartz_bricks",
        "tuff": "calcite",
        "cobblestone": "calcite",
        "mossy_cobblestone": "calcite",
        "mossy_stone_bricks": "quartz_bricks",
        "obsidian": "raw_gold_block",
    },
    "leste_geodo_visitavel": {
        "stone": "calcite",
        "cobblestone": "calcite",
        "mossy_cobblestone": "calcite",
        "clay": "smooth_quartz",
    },
    "leste_torre_de_amostras": {
        "green_terracotta": "purple_terracotta",
        "green_concrete": "amethyst_block",
        "cobblestone": "calcite",
        "barrel": "bookshelf",
        "spruce_planks": "smooth_quartz",
        "spruce_slab": "smooth_quartz_slab",
        "spruce_stairs": "smooth_quartz_stairs",
        "stripped_spruce_wood": "quartz_pillar",
        "stripped_oak_wood": "chiseled_quartz_block",
        "spruce_fence": "iron_bars",
    },
    "oeste_poco_das_nuvens": {
        "sandstone": "quartz_block",
        "smooth_sandstone": "smooth_quartz",
        "chiseled_sandstone": "chiseled_quartz_block",
        "mangrove_roots": "calcite",
        "cactus": "amethyst_block",
    },
    "oeste_refugio_partido": {
        "stone": "calcite",
        "stone_bricks": "quartz_bricks",
        "cracked_stone_bricks": "smooth_quartz",
        "andesite": "calcite",
        "mossy_cobblestone": "calcite",
    },
}


def locate_jar(query, folders):
    for folder in folders:
        candidates = sorted(p for p in folder.glob("*.jar") if query.lower() in p.name.lower())
        if candidates:
            return candidates[0]
    return find_jar(query)


def prepare_model(name, cells, known):
    materials = CLOUD_GROUND | PALETTES[name]
    if name == "oeste_poco_das_nuvens":
        # Omit the levitating terrain mass and keep the well and its original approach.
        water_plane = min(y for (_, y, _), state in cells.items() if state[0] == "minecraft:water")
        ground = {"minecraft:acacia_wood", "minecraft:dark_oak_leaves"}
        cells = {pos: state for pos, state in cells.items()
                 if pos[1] >= water_plane - 1 and state[0] not in ground}

    adapted = {}
    for pos, (block, states) in cells.items():
        path = block.removeprefix("minecraft:")
        replacement = materials.get(path)
        if replacement:
            block = f"minecraft:{replacement}"
            if not path.endswith(("_slab", "_stairs")):
                states = ()
        if block not in known:
            raise ValueError(f"{name}: unknown Minecraft 1.21.1 block {block}")
        adapted[pos] = block, states
    return pack_model(adapted)


def generate(vanilla_jar, mods, output):
    profiles = json.loads(PROFILE.read_text(encoding="utf-8"))
    models = [
        p["model"] for profile in profiles["sky"]
        for p in [*profile["pieces"], *profile["discoveries"]]
    ]
    if len(models) != len(set(models)) or set(models) != SOURCES.keys():
        raise ValueError("Every Afrodite model must have one profile entry and one source")

    prefix = "assets/minecraft/blockstates/"
    with ZipFile(vanilla_jar) as archive:
        known = {
            f"minecraft:{name[len(prefix):-5]}"
            for name in archive.namelist()
            if name.startswith(prefix) and name.endswith(".json")
        }
    if "minecraft:smooth_quartz" not in known:
        raise ValueError("Missing vanilla blockstates in the 1.21.1 resources JAR")

    result = nbtlib.File()
    for model in models:
        jar, internal = SOURCES[model]
        with ZipFile(locate_jar(jar, mods)) as archive:
            _, cells = read_blocks_from_nbt(archive.read(internal))
        result[model] = prepare_model(model, cells, known)

    output.parent.mkdir(parents=True, exist_ok=True)
    staging = output.with_suffix(".nbt.tmp")
    result.save(staging, gzipped=True)
    staging.replace(output)


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("--vanilla-jar", required=True, type=Path)
    cli.add_argument("--mods", action="append", type=Path, default=[])
    cli.add_argument("--output", default=OUTPUT, type=Path)
    generate(**vars(cli.parse_args()))
