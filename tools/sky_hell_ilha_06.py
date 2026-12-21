#!/usr/bin/env python3
"""Export the reviewed private Minecraft 1.21.1 library for island-06."""

from __future__ import annotations

import argparse
from collections import Counter
import gzip
import hashlib
from io import BytesIO
import json
from pathlib import Path
from zipfile import ZipFile

import nbtlib

from build_sky_hell_nbt import ROOT, pack_model, remap_block

LIBRARY = "sky_hell_ilha_06"
PROFILE_PATH = ROOT / "src/main/resources/data/tpirateswg/sky_hell/ilha_06.json"
INSTALLED = {
    "create_ltab": ("create_ltab-4.1.1.jar", "data/create_ltab/structure/"),
}
PACKS = {
    "ctov": ("ct-overhaul-village", "data/ctov/structure/"),
    "trek": ("trek", "data/trek/structure/"),
    "structures": ("structures-mod", "data/structures/structure/"),
    "structory": ("structory", "data/structory/structure/"),
    "explorify": ("explorify", "data/explorify/structure/"),
}
# Reviewed excerpts, exported individually without enabling their original spawn rules.
MODELS = {
    "sky_claro_skyris_moinho_de_vento": ("ctov", "village/mountain_alpine/jobsite/windmill"),
    "sky_claro_skyris_posto_de_mapas": ("ctov", "village/mountain_alpine/jobsite/cartographer"),
    "sky_claro_skyris_marco_musgoso": ("create_ltab", "ruins/ruin19"),
    "sky_claro_sakura_balanco_cerejeira": ("structures", "swing_cherry/swing_cherry"),
    "sky_claro_sakura_pesqueiro_rosado": ("trek", "village/cherry/houses/cherry_fisher_1"),
    "sky_claro_sakura_pavilhao_rosado": ("trek", "village/cherry/houses/cherry_library_1"),
    "sky_claro_lavender_posto_de_essencias": ("ctov", "village/mountain/jobsite/alchemist"),
    "sky_claro_lavender_estacao_de_secagem": ("structory", "harvest/camp/tent"),
    "sky_claro_lavender_pavilhao_da_lavanda": ("ctov", "village/beach/jobsite/gazebo"),
    "sky_claro_flowers_canteiro_de_polinizacao": ("ctov", "village/plains_fortified/jobsite/flower_farm"),
    "sky_claro_flowers_deposito_do_campo": ("structory", "harvest/camp/barrels"),
    "sky_claro_chalk_observatorio_giz": ("ctov", "village/desert_oasis/jobsite/observatory"),
    "sky_claro_chalk_abrigo_giz": ("ctov", "village/mountain/house/small_2"),
    "sky_branco_mystic_santuario_de_ametista": ("structory", "harvest/manor2/amethyst_shrine"),
    "sky_branco_mystic_cabana_mistica": ("explorify", "dark_forest_settlement/house/05"),
    "sky_branco_mystic_oficina_mistica": ("ctov", "village/mushroom/jobsite/alchemist"),
    "sky_branco_enchanted_refugio_dos_cipos": ("trek", "village/jungle/jungle_village_15"),
    "sky_branco_enchanted_marco_musgoso": ("ctov", "village/common/mossy_waystone"),
    "sky_branco_auroral_laboratorio_auroral": ("ctov", "village/snowy_igloo/jobsite/alchemist"),
    "sky_branco_auroral_cristal_auroral": ("trek", "overworld/medium/lush_ice"),
    "sky_branco_snowblossom_cercado_nevado": ("trek", "village/snowy/houses/snowy_animal_pen_1"),
    "sky_branco_snowblossom_abrigo_alameda": ("ctov", "village/snowy_igloo/house/med_2"),
    "sky_branco_lush_patamar_verde": ("ctov", "village/jungle_tree/jobsite/garden"),
    "sky_branco_lush_moinho_do_pilar": ("ctov", "village/jungle_tree/jobsite/windmill"),
    "sky_branco_lush_cabana_florestal": ("trek", "village/jungle/jungle_village_14"),
}
GROUND = {
    "grass_block", "dirt", "dirt_path", "podzol", "coarse_dirt", "rooted_dirt", "farmland",
    "sand", "moss_block", "loam", "mud", "snow", "powder_snow",
}
REMOVE = {"fire", "soul_fire", "lava", "water", "end_portal", "nether_portal", "structure_void",
          "command_block", "chain_command_block", "repeating_command_block", "dispenser", "tnt",
          "player_head", "moving_piston", "piston_head", "infested_stone", "light", "barrier"}
REPLACE = {"grass": "short_grass", "bush": "short_grass", "iron_chain": "chain"}
# Keep the visible mechanism in the reviewed windmill as static blocks.
CREATE_STATICS = {
    "white_sail": "white_wool", "piston_extension_pole": "spruce_fence",
    "gearbox": "polished_andesite", "millstone": "grindstone", "shaft": "chain",
    "mechanical_drill": "iron_block", "gearshift": "polished_andesite",
    "mechanical_piston": "stripped_spruce_log", "radial_chassis": "spruce_planks",
    "windmill_bearing": "polished_andesite", "sail_frame": "spruce_trapdoor",
}


FLOWERS = {
    "white": "oxeye_daisy", "brown": "brown_mushroom", "gray": "azure_bluet",
    "blue": "cornflower", "light_gray": "white_tulip", "yellow": "dandelion",
    "black": "brown_mushroom", "magenta": "allium", "green": "fern", "lime": "short_grass",
    "purple": "allium", "light_blue": "blue_orchid", "orange": "orange_tulip",
    "cyan": "blue_orchid", "pink": "pink_tulip", "red": "poppy",
}
FIXTURES = {
    "morevillagers:gardening_table": "composter",
    "villagersplus:alchemist_table": "brewing_stand",
    "spell_engine:spell_binding": "lectern",
}


def read_palette(path: Path) -> set[str]:
    prefix = "assets/minecraft/blockstates/"
    with ZipFile(path) as archive:
        known = {
            "minecraft:" + Path(member).stem for member in archive.namelist()
            if member.startswith(prefix) and member.endswith(".json")
        }
    if not {"minecraft:calcite", "minecraft:lodestone", "minecraft:cherry_planks"} <= known:
        raise ValueError("Use the pinned Minecraft 1.21.1 client resources JAR")
    return known


def load_source(raw: bytes, known: set[str]):
    if raw.startswith(b"\x1f\x8b"):
        raw = gzip.decompress(raw)
    root = nbtlib.File.parse(BytesIO(raw), byteorder="big")
    palette = root["palette"] if "palette" in root else root["palettes"][0]
    states = []
    for entry in palette:
        name = str(entry["Name"])
        props = {str(k): str(v) for k, v in entry.get("Properties", {}).items()}
        block = name.split(":", 1)[1]
        if name == "waystones:waystone" or name.startswith("waystones:mossy_waystone"):
            # An ordinary navigation marker. It must never register a foreign waypoint.
            name, props = "minecraft:lodestone", {}
        elif name.startswith("floralis:") and block.removesuffix("_flower_crop") in FLOWERS:
            name, props = "minecraft:" + FLOWERS[block.removesuffix("_flower_crop")], {}
        elif name in FIXTURES:
            name, props = "minecraft:" + FIXTURES[name], {}
        elif name.startswith("create:") and block in CREATE_STATICS:
            name, props = "minecraft:" + CREATE_STATICS[block], {}
        elif not name.startswith("minecraft:") or block in REMOVE:
            states.append(None)
            continue
        elif block in REPLACE or block.endswith("_shelf"):
            name, props = "minecraft:" + REPLACE.get(block, "bookshelf"), {}
        mapped = remap_block(name, props)
        if mapped is None or mapped[0] not in known:
            states.append(None)
            continue
        name, props = mapped
        if "waterlogged" in props:
            props["waterlogged"] = "false"
        states.append((name, tuple(sorted(props.items()))))

    cells = {}
    removed = Counter()
    for block in root["blocks"]:
        x, y, z = map(int, block["pos"])
        index = int(block["state"])
        state = states[index]
        if state is None:
            name = str(palette[index]["Name"])
            if name not in {"minecraft:air", "minecraft:cave_air", "minecraft:void_air",
                            "minecraft:jigsaw", "minecraft:structure_block", "minecraft:water",
                            "minecraft:structure_void", "minecraft:cobweb"}:
                removed[name] += 1
            continue
        if y == 0 and state[0].split(":", 1)[1] in GROUND:
            continue
        cells[x,y,z] = state
    if not cells or removed.total() > len(cells) * .08:
        raise ValueError(f"Too much filtered content: {dict(removed)}")
    return cells, removed


def signature(model):
    """Compare occupied footprints, ignoring yaw and block colour."""
    width, _, length = map(int, model["size"])
    points = []
    for value in model["pos"]:
        index = int(value)
        x = index % width
        z = index // width % length
        y = index // (width * length)
        points.append((x, y, z))
    forms = []
    for turn in range(4):
        w, l = (width, length) if turn % 2 == 0 else (length, width)
        forms.append((w, l, tuple(sorted(points))))
        points = [(l-1-z, y, x) for x, y, z in points]
    return min(forms)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--mods", type=Path, required=True)
    parser.add_argument("--packs", type=Path, required=True, help="Directory with the pinned original pack archives")
    parser.add_argument("--vanilla", type=Path, required=True, help="Minecraft client-extra resources JAR")
    parser.add_argument("--output", type=Path, default=ROOT / "run/config/tpirateswg/smp-structures/sky_hell_ilha_06.nbt")
    args = parser.parse_args()

    profiles = json.loads(PROFILE_PATH.read_text(encoding="utf-8"))
    ids = [profile["id"] for profile in profiles["sky"]]
    names = []
    for profile in profiles["sky"]:
        if not profile["id"].startswith(("sky_claro_", "sky_branco_")) or profile.get("pieces"):
            raise ValueError(f"Unexpected non-discovery profile: {profile['id']}")
        discoveries = profile["discoveries"]
        if not 2 <= len(discoveries) <= 4 or profile["pickDiscoveries"] != len(discoveries):
            raise ValueError(f"Expected two to four discoveries for {profile['id']}")
        for piece in discoveries:
            if piece["library"] != LIBRARY or not 0 <= piece["minRadius"] < piece["maxRadius"]:
                raise ValueError(f"Unexpected discovery config: {piece}")
            names.append(piece["model"])
    if len(ids) != 10 or len(set(ids)) != 10 or profiles["hell"] or set(names) != set(MODELS) or len(set(names)) != len(names):
        raise ValueError("Invalid island-06 discovery inventory")
    if len(MODELS) != len(set(MODELS.values())):
        raise ValueError("Repeated source structure")

    inventory = json.loads((ROOT / "docs/smp/references/mod-research/inventory.json").read_text(encoding="utf-8"))
    locks = json.loads((ROOT / "tools/smp_island_packs.lock.json").read_text(encoding="utf-8"))
    known = read_palette(args.vanilla)
    library = nbtlib.File()
    seen = set()
    for source in sorted({entry[0] for entry in MODELS.values()}):
        if source in INSTALLED:
            filename, prefix = INSTALLED[source]
            path, method, expected = args.mods / filename, "sha256", inventory[filename]["sha256"]
        else:
            slug, prefix = PACKS[source]
            spec = locks[slug]
            path, method, expected = args.packs / spec["file"], "sha512", spec["sha512"]
        with path.open("rb") as stream:
            if hashlib.file_digest(stream, method).hexdigest() != expected:
                raise ValueError(f"Source differs from the indexed archive: {path}")
        with ZipFile(path) as archive:
            for name, (pack, resource) in MODELS.items():
                if pack != source:
                    continue
                cells, removed = load_source(archive.read(f"{prefix}{resource}.nbt"), known)
                model = pack_model(cells, max_dim=30)
                form = signature(model)
                if form in seen:
                    raise ValueError(f"Repeated structure geometry: {name}")
                seen.add(form)
                if not {str(state["Name"]) for state in model["palette"]} <= known:
                    raise ValueError(f"Unsupported model palette: {name}")
                library[name] = model
                print(name, list(map(int, model["size"])), len(model["pos"]), dict(removed))
    args.output.parent.mkdir(parents=True, exist_ok=True)
    library.save(args.output, gzipped=True)


if __name__ == "__main__":
    main()
