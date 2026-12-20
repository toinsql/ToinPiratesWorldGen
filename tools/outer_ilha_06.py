"""Build the private collection of reviewed templates for island account 06."""

import argparse
from collections import Counter
import gzip
import hashlib
from io import BytesIO
import json
from pathlib import Path
from zipfile import ZipFile

import nbtlib as nb
import numpy as np

from smp_kingdom import ROOT, packed, template

LIBRARY = "outer_ilha_06"
PROFILE_PATH = ROOT / "src/main/resources/data/tpirateswg/outer_seas/ilha_06.json"
PRESET_PATH = ROOT / "src/main/resources/data/tpirateswg/worldgen/world_preset/smp.json"
INVENTORY_PATH = ROOT / "docs/smp/references/mod-research/inventory.json"
SOURCES = {
    "create_ltab": ("create_ltab-4.1.1.jar", "data/create_ltab/structure/"),
    "dnt": ("dungeons-and-taverns-v4.4.4.jar", "data/nova_structures/structure/"),
    "mvs": ("MoogsVoyagerStructures-universal-1.21-5.2.1.jar", "data/mvs/structure/1_21_0/"),
    "nordic": ("nordic_structures-1.7.2-neoforge-1.21.1.jar", "data/nordic_structures/structure/"),
    "irons": ("irons_spellbooks-1.21.1-3.16.4.jar", "data/irons_spellbooks/structure/"),
}
PACK_LOCK = ROOT / "tools/smp_island_packs.lock.json"
PACK_PREFIXES = {
    "explorify": "data/explorify/structure/",
    "structory": "data/structory/structure/",
    "trek": "data/trek/structure/",
    "yungs-extras": "data/yungsextras/structure/",
}
MODELS = {
    # Biome identity is represented in the profiles; each source gets one use.
    "larimar_coniferous_watch": ("create_ltab", "spruce/fire_tower"),
    "larimar_coniferous_cabin": ("create_ltab", "spruce/spruce_house_1"),
    "larimar_coniferous_sawmill": ("dnt", "remnant/sawmill"),
    "larimar_coniferous_timber": ("mvs", "log_pile/spruce_log_pile"),
    "larimar_coniferous_overgrown": ("mvs", "ruins/log_ruin"),
    "larimar_coniferous_hearth": ("mvs", "other_decoration/fire_camp"),
    "larimar_tundra_fossil": ("mvs", "other_decoration/snowy_medium_fossil"),
    "larimar_tundra_well": ("mvs", "well/wells/snowy_well"),
    "larimar_tundra_longboat": ("nordic", "special_viking_longboat_1"),
    "larimar_tundra_tent": ("nordic", "vikingtent"),
    "larimar_tundra_marker": ("create_ltab", "ruins/ruin16"),
    "larimar_tundra_beacon": ("mvs", "ruins/ruined_beacon"),
    "larimar_frosted_keep": ("dnt", "remnant/taiga_castle"),
    "larimar_frosted_tower": ("nordic", "vikingtower"),
    "larimar_frosted_figure": ("nordic", "vikingstatuespruce1"),
    "larimar_frosted_arch": ("mvs", "ruins/small_ruin"),
    "larimar_frosted_crag": ("create_ltab", "cave_ruins/cave_ruin1"),
    "larimar_frosted_altar": ("nordic", "shrine1"),
    "larimar_cold_boreal_smith": ("dnt", "remnant/forrest_smith"),
    "larimar_cold_boreal_camp": ("mvs", "other_decoration/campsite"),
    "larimar_cold_boreal_farm": ("nordic", "vikingfarm"),
    "larimar_cold_boreal_shrine": ("nordic", "shrineleviathanxeing1"),
    "larimar_cold_boreal_wall": ("dnt", "remnant/medium_remnant_2"),
    "larimar_cold_boreal_turret": ("mvs", "small_pillager_tower"),
    "larimar_snowblossom_house": ("create_ltab", "cherry_house"),
    "larimar_snowblossom_hutch": ("dnt", "remnant/bunny_base"),
    "larimar_snowblossom_school": ("dnt", "remnant/school_remnant"),
    "larimar_snowblossom_court": ("create_ltab", "ruins/ruin22"),
    "larimar_snowblossom_stela": ("create_ltab", "ruins/ruin14"),
    "larimar_snowblossom_steps": ("create_ltab", "ruins/ruin15"),
    "larimar_shield_pillars": ("mvs", "ruins/stone_pillars"),
    "larimar_shield_castle": ("mvs", "ruins/castle_ruins"),
    "larimar_shield_notch": ("create_ltab", "ruins/ruin2"),
    "larimar_shield_upland": ("dnt", "remnant/big_remnant"),
    "larimar_shield_enclosure": ("dnt", "remnant/big_remnant_2"),
    "larimar_shield_birch": ("dnt", "remnant/birch_forrest_graveyard"),
    "larimar_pine_hall": ("nordic", "vikinglonghouse"),
    "larimar_pine_tower": ("irons", "mountain_tower"),
    "larimar_pine_ruined_shelter": ("structory", "harvest/ruined_large_snowy_spruce_house"),
    "larimar_pine_guide": ("explorify", "guide_post/cold/whole"),
    "larimar_pine_cottage": ("trek", "overworld/medium/snow_cottage"),
    "larimar_pine_ribs": ("create_ltab", "ruins/ruin1"),
    "larimar_maple_baker": ("create_ltab", "plains/baker"),
    "larimar_maple_produce": ("mvs", "other_decoration/pumpkin_pile"),
    "larimar_maple_farmer": ("dnt", "remnant/ruin_farmer"),
    "larimar_maple_cartographer": ("trek", "village/snowy/houses/snowy_cartographer_1"),
    "larimar_maple_barn": ("structory", "harvest/wood_barn_ruin"),
    "larimar_maple_library": ("trek", "village/snowy/houses/snowy_library_1"),
    "larimar_eroded_spire": ("create_ltab", "ruins/ruin3"),
    "larimar_eroded_ring": ("create_ltab", "ruins/ruin9"),
    "larimar_eroded_face": ("create_ltab", "ruins/ruin17"),
    "larimar_eroded_ice_fort": ("trek", "overworld/medium/ice_fort"),
    "larimar_eroded_ice_tower": ("trek", "overworld/medium/tower_of_ice"),
    "larimar_eroded_cairn": ("explorify", "ruins/monument/02"),
    "heliotropio_fungal_giant": ("mvs", "nature/large_mushroom"),
    "heliotropio_fungal_figure": ("mvs", "other_decoration/mushroom_statue"),
    "heliotropio_fungal_hut": ("mvs", "houses/warped_house"),
    "heliotropio_fungal_red_house": ("structory", "harvest/red_mushroom_house"),
    "heliotropio_fungal_brown_house": ("structory", "harvest/brown_mushroom_house"),
    "heliotropio_fungal_brew": ("trek", "village/mushroom/houses/brewing_stand"),
    "heliotropio_eucalyptus_house": ("create_ltab", "dark_forest/dark_forest_house_3"),
    "heliotropio_eucalyptus_grove": ("mvs", "ruins/tree_monument"),
    "heliotropio_eucalyptus_shed": ("create_ltab", "plains/house5"),
    "heliotropio_eucalyptus_wayhouse": ("structory", "harvest/ruined_oak_house"),
    "heliotropio_eucalyptus_trade": ("trek", "overworld/medium/jungle_trade"),
    "heliotropio_eucalyptus_farm": ("explorify", "farmstead/main/02"),
    "heliotropio_tropical_watch": ("dnt", "firewatch_tower/firewatch_mangrove"),
    "heliotropio_tropical_well": ("create_ltab", "jungle/well_1"),
    "heliotropio_tropical_canopy": ("trek", "overworld/medium/jungle_treehouse"),
    "heliotropio_tropical_ruin": ("create_ltab", "swamp/ruin_m_1"),
    "heliotropio_tropical_vault": ("mvs", "ocean_tower"),
    "heliotropio_tropical_gate": ("mvs", "sunzi_gate"),
    "heliotropio_rocky_wall": ("create_ltab", "ruins/ruin8"),
    "heliotropio_rocky_lookout": ("structory", "harvest/cobble_tower_ruin"),
    "heliotropio_rocky_forge": ("create_ltab", "ruins/ruin18"),
    "heliotropio_rocky_wash": ("structory", "harvest/cobble_wash-house"),
    "heliotropio_rocky_well": ("structory", "decoration/jungle_well"),
    "heliotropio_rocky_notch": ("explorify", "ruins/house/04"),
    "heliotropio_rain_shelter": ("create_ltab", "plains/dirt_hut"),
    "heliotropio_rain_hall": ("trek", "overworld/medium/jungle_outpost"),
    "heliotropio_rain_stairs": ("create_ltab", "ruins/ruin6"),
    "heliotropio_rain_outcrop": ("create_ltab", "ruins/ruin7"),
    "heliotropio_rain_stairshed": ("trek", "village/jungle/jungle_village_11"),
    "heliotropio_rain_kiln": ("dnt", "remnant/mud_brick_constructor"),
    "heliotropio_mangrove_house": ("create_ltab", "swamp/smallmangrove_house"),
    "heliotropio_mangrove_overwater": ("trek", "village/swamp/houses/swamp_medium_house_1"),
    "heliotropio_mangrove_shrine": ("yungs-extras", "swamp/misc/swamp_church"),
    "heliotropio_mangrove_fisher": ("trek", "village/swamp/houses/swamp_fisher_1"),
    "heliotropio_mangrove_smokehouse": ("trek", "village/swamp_vanilla/houses/swamp_butcher_1"),
    "heliotropio_mangrove_vegetable": ("trek", "village/swamp/houses/swamp_farm_1"),
    "heliotropio_bayou_frog": ("dnt", "remnant/frog_ranch"),
    "heliotropio_bayou_hut": ("trek", "village/swamp/houses/swamp_small_house_1"),
    "heliotropio_bayou_boathouse": ("trek", "village/swamp_vanilla/houses/swamp_fisher_1"),
    "heliotropio_bayou_brick": ("structory", "harvest/ruined_big_brick_house"),
    "heliotropio_bayou_map": ("trek", "village/swamp/houses/swamp_cartographer_1"),
    "heliotropio_bayou_rocks": ("trek", "overworld/common/small_swamp_ruins"),
    "heliotropio_dry_shade": ("mvs", "stall/blue_stall"),
    "heliotropio_dry_granary": ("mvs", "other_decoration/wheat_grain_bin"),
    "heliotropio_dry_ranch": ("trek", "overworld/medium/desert_ranch"),
    "heliotropio_dry_shrine": ("explorify", "desert_shrine/whole"),
    "heliotropio_dry_rock_hut": ("structory", "outcast_villager/desert/rock_house1"),
    "heliotropio_dry_ridge": ("create_ltab", "sand/sand_house_3"),
    "heliotropio_mojave_house": ("mvs", "houses/desert_house"),
    "heliotropio_mojave_stonework": ("create_ltab", "sand/sand_house"),
    "heliotropio_mojave_hollow": ("structory", "harvest/large_ruined_desert_house"),
    "heliotropio_mojave_cistern": ("yungs-extras", "desert/wells/dry_well_lg"),
    "heliotropio_mojave_caravan": ("trek", "overworld/medium/desert_outpost"),
    "heliotropio_mojave_pyramid": ("explorify", "badlands_pyramid/whole"),
}
DISCARD = {
    "air", "cave_air", "void_air", "structure_void", "jigsaw", "structure_block", "barrier",
    "spawner", "fire", "soul_fire", "water", "lava", "command_block", "chain_command_block",
    "repeating_command_block", "tnt", "dispenser", "player_head", "light", "end_portal", "nether_portal",
}
TERRAIN = {
    "grass_block", "dirt", "dirt_path", "coarse_dirt", "podzol", "mud", "moss_block", "rooted_dirt",
    "sand", "red_sand", "gravel", "snow_block", "snow", "powder_snow",
}
REPLACE = {"iron_chain": "chain", "grass": "short_grass", "bush": "short_grass"}
PACK_NAMESPACES = {"biomesoplenty", "biomeswevegone", "regions_unexplored", "create", "tpirateswg"}


def blockstates(archive, namespaces):
    """Read IDs from blockstate assets in the exact local client artifacts."""
    return {
        f"{parts[1]}:{Path(parts[3]).stem}"
        for member in archive.namelist()
        if len(parts := member.split("/")) == 4
        and parts[0] == "assets" and parts[1] in namespaces
        and parts[2] == "blockstates" and member.endswith(".json")
    }


def known_blocks(vanilla, mods):
    with ZipFile(vanilla) as archive:
        known = blockstates(archive, {"minecraft"})
    if len(known) < 1000 or "minecraft:spruce_planks" not in known:
        raise ValueError("Pass the Minecraft 1.21.1 client resources JAR")
    for jar in mods.glob("*.jar"):
        if jar.name.lower().startswith(("create-", "biomesoplenty", "regionsunexplored",
                                       "regions-unexplored", "oh-the-biomes-weve-gone")):
            with ZipFile(jar) as archive:
                known.update(blockstates(archive, PACK_NAMESPACES))
    return known


def export_model(archive, member, known):
    raw = archive.read(member)
    root = nb.File.parse(BytesIO(gzip.decompress(raw) if raw.startswith(b"\x1f\x8b") else raw))
    if "palette" not in root and "palettes" in root:
        root["palette"] = root["palettes"][0]
    source, grid = template(root)
    palette = []
    filtered = Counter()
    for index, old in enumerate(source):
        original = str(old["Name"])
        namespace, block = original.split(":", 1)
        name = original
        if namespace == "minecraft":
            remap = REPLACE.get(block) or ("bookshelf" if block.endswith("_shelf") else None)
            if remap:
                name = f"minecraft:{remap}"
            if block in DISCARD:
                grid[grid == index] = -1
                palette.append(nb.Compound({"Name": nb.String("minecraft:air")}))
                continue
            if block in TERRAIN:
                # The island supplies the underlying biome surface. Source
                # landscaping at the base is not part of the construction.
                grid[0][grid[0] == index] = -1
        if name not in known:
            filtered[original] += int(np.count_nonzero(grid == index))
            grid[grid == index] = -1
            palette.append(nb.Compound({"Name": nb.String("minecraft:air")}))
            continue
        state = nb.Compound({"Name": nb.String(name)})
        if name == original and "Properties" in old:
            props = nb.Compound(dict(old["Properties"]))
            if "waterlogged" in props:
                props["waterlogged"] = nb.String("false")
            state["Properties"] = props
        palette.append(state)
    occupied = np.argwhere(grid >= 0)
    if not len(occupied):
        raise ValueError(f"No template geometry remains in {member}")
    if filtered.total() / (len(occupied) + filtered.total()) > .06:
        raise ValueError(f"Too many blocks missing from {member}: {dict(filtered)}")
    low, high = occupied.min(axis=0), occupied.max(axis=0) + 1
    grid = grid[tuple(slice(start, stop) for start, stop in zip(low, high))]
    model = packed(palette, grid)
    if any(str(state["Name"]) not in known | {"minecraft:air"} for state in model["palette"]):
        raise ValueError(f"Unknown state after packing {member}")
    return model, grid, filtered


def attest_profiles():
    profiles = json.loads(PROFILE_PATH.read_text(encoding="utf-8"))
    preset = json.loads(PRESET_PATH.read_text(encoding="utf-8"))

    def repeatable_ids(value):
        if isinstance(value, list):
            for entry in value:
                yield from repeatable_ids(entry)
        elif isinstance(value, dict):
            if value.get("repeatable") is True and value.get("id"):
                yield value["id"]
            for entry in value.values():
                yield from repeatable_ids(entry)

    allowed_ids = set(repeatable_ids(preset))
    seen_ids = set()
    used = []
    for profile in profiles:
        key = profile["id"]
        if key not in allowed_ids or not key.startswith("bioma_") or key in seen_ids:
            raise ValueError(f"Wrong or repeated biome in profile: {key}")
        seen_ids.add(key)
        if (profile["library"] != LIBRARY or profile["contour"] != "natural"
                or profile["pickDiscoveries"] != 5 or not 6 <= len(profile["discoveries"]) <= 8
                or profile.get("landmark") or profile.get("cluster") or profile.get("villagers")):
            raise ValueError(f"Unexpected biome profile: {key}")
        used.extend(piece["model"] for piece in profile["discoveries"])
    if set(used) != set(MODELS) or len(used) != len(MODELS) or len(MODELS) != len(set(MODELS.values())):
        raise ValueError("A model is missing, repeated, or unused by the profiles")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--mods", type=Path, required=True)
    parser.add_argument("--vanilla", type=Path, required=True)
    parser.add_argument("--packs", type=Path, required=True, help="Directory containing the locked pack archives")
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()

    attest_profiles()
    known = known_blocks(args.vanilla, args.mods)
    inventory = json.loads(INVENTORY_PATH.read_text(encoding="utf-8"))
    models = nb.File()
    forms = set()
    locked_packs = json.loads(PACK_LOCK.read_text(encoding="utf-8"))
    required_sources = {source[0] for source in MODELS.values()}
    for key in sorted(required_sources):
        if key in SOURCES:
            filename, prefix = SOURCES[key]
            archive_path = args.mods / filename
            algorithm, expected = "sha256", inventory[filename]["sha256"]
        else:
            prefix = PACK_PREFIXES[key]
            archive_path = args.packs / locked_packs[key]["file"]
            algorithm, expected = "sha512", locked_packs[key]["sha512"]
        with archive_path.open("rb") as stream:
            if hashlib.file_digest(stream, algorithm).hexdigest() != expected:
                raise ValueError(f"Local archive differs from the catalog: {archive_path.name}")
        with ZipFile(archive_path) as archive:
            for name, (pack, member) in MODELS.items():
                if pack != key:
                    continue
                model, grid, filtered = export_model(archive, f"{prefix}{member}.nbt", known)
                mask = grid >= 0
                sig = min((r.shape, r.tobytes()) for r in (np.rot90(mask, n, axes=(1, 2)) for n in range(4)))
                if sig in forms:
                    raise ValueError(f"Duplicate geometry in {name}")
                forms.add(sig)
                models[name] = model
                print(name, list(map(int, model["size"])), len(model["pos"]), dict(+filtered))
    if set(models) != set(MODELS):
        raise ValueError("Incomplete structure collection")
    args.output.parent.mkdir(parents=True, exist_ok=True)
    models.save(args.output, gzipped=True)


if __name__ == "__main__":
    main()
