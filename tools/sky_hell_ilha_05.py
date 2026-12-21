#!/usr/bin/env python3
"""Extract existing Nether templates into the private CI-2112-05B library."""
from __future__ import annotations

import argparse
import json
from pathlib import Path
from tempfile import NamedTemporaryFile
from zipfile import ZipFile

import nbtlib

import build_sky_hell_nbt as shared

ROOT = Path(__file__).resolve().parents[1]
LIBRARY = "sky_hell_ilha_05"
PROFILES = ROOT / "src/main/resources/data/tpirateswg/sky_hell/ilha_05.json"
OUTPUT = ROOT / "run/config/tpirateswg/smp-structures" / f"{LIBRARY}.nbt"
ACTIVE_PORTAL_BLOCKS = {"minecraft:nether_portal", "minecraft:end_portal", "minecraft:end_gateway"}

# Exact archive members. Vanilla and the locally audited Explorify archive use
# the same extraction path as installed mods.
SOURCES = {
    "luxuria_mercado": ("dungeons-and-taverns", "data/nova_structures/structure/nether_port/nether_port_main.nbt"),
    "luxuria_entreposto": ("dungeons-and-taverns", "data/nova_structures/structure/nether_port/nether_port_bridge_house_3.nbt"),
    "luxuria_bastiao": ("dungeons-and-taverns", "data/nova_structures/structure/piglin_outstation/piglin_outpost_tower_1.nbt"),
    "luxuria_banco": ("Luminous Nether", "data/luminous_nether/structure/piglinbank.nbt"),
    "luxuria_torre_carmesim": ("Luminous Nether", "data/luminous_nether/structure/fungaltower1.nbt"),
    "luxuria_morada_fungo": ("DungeonsArise", "data/dungeons_arise/structure/mushroom_village_old/mushroom_village_house_0.nbt"),
    "flegetonte_forja": ("L_Ender's Cataclysm", "data/cataclysm/structure/soulblacksmith.nbt"),
    "flegetonte_guindaste": ("L_Ender's Cataclysm", "data/cataclysm/structure/soulblacksmith2.nbt"),
    "flegetonte_torre_fundicao": ("L_Ender's Cataclysm", "data/cataclysm/structure/soul_black_smith_4.nbt"),
    "flegetonte_arcos": ("DungeonsArise", "data/dungeons_arise/structure/foundry/foundry_passage_0_stairway_exterior.nbt"),
    "flegetonte_casa_de_forno": ("DungeonsArise", "data/dungeons_arise/structure/foundry/foundry_corridor_lava_pit_0.nbt"),
    "flegetonte_fortim": ("dungeons-and-taverns", "data/minecraft/structure/nether_fortress/bridge/nether_fortress_bridge_arena_roofed.nbt"),
    "cemiterio_lapides": ("Luminous Nether", "data/luminous_nether/structure/graveyard.nbt"),
    "cemiterio_santuario": ("Luminous Nether", "data/luminous_nether/structure/shrine1.nbt"),
    "cemiterio_arco_de_almas": ("Luminous Nether", "data/luminous_nether/structure/ghostportal.nbt"),
    "cemiterio_mausoleu": ("dungeons-and-taverns", "data/nova_structures/structure/creeping_crypt/crypt_entry/creeping_crypit_entry_house.nbt"),
    "cemiterio_costelas": ("minecraft", "data/minecraft/structure/nether_fossils/fossil_14.nbt"),
    "cemiterio_ruina_ossuario": ("minecraft", "data/minecraft/structure/ruined_portal/portal_9.nbt"),
    "limbo_carceres": ("Luminous Nether", "data/luminous_nether/structure/jail1.nbt"),
    "limbo_torre_abismo": ("Explorify", "data/explorify/structure/bastion_spiral/tower/whole.nbt"),
    "limbo_ponte_vultos": ("Explorify", "data/explorify/structure/bastion_spiral/bridge/long.nbt"),
    "limbo_galeria": ("dungeons-and-taverns", "data/minecraft/structure/nether_fortress/bridge/nether_fortress_bridge_roofed.nbt"),
    "limbo_cofre": ("minecraft", "data/minecraft/structure/bastion/treasure/bases/centers/center_0.nbt"),
    "limbo_camara": ("minecraft", "data/minecraft/structure/bastion/treasure/extensions/fire_room.nbt"),
}


def build(game: Path, vanilla: Path, explorify: Path) -> dict[str, nbtlib.Compound]:
    shared.MODS = game / "mods"
    with ZipFile(vanilla) as archive:
        names = archive.namelist()
        vanilla_ids = {
            f"minecraft:{Path(name).stem}"
            for name in names
            if name.startswith("assets/minecraft/blockstates/") and name.endswith(".json")
        }
        loot_ids = {
            f"minecraft:chests/{Path(name).stem}"
            for name in names
            if name.startswith("data/minecraft/loot_table/chests/") and name.endswith(".json")
        }
    if "minecraft:chain" not in vanilla_ids or "minecraft:pale_oak_planks" in vanilla_ids:
        raise ValueError("Expected Minecraft Java 1.21.1 resources")

    profiles = json.loads(PROFILES.read_text(encoding="utf-8"))["hell"]
    if [row["ring"] for row in profiles] != ["luxuria", "flegetonte", "cemiterio", "limbo"]:
        raise ValueError("Expected the four outer rings in order")
    selected = {}
    for row in profiles:
        if not 6 <= len(row["models"]) <= 10 or not 1 <= row["density"] <= 90:
            raise ValueError(f"Invalid selection for {row['ring']}")
        for entry in row["models"]:
            name = entry["model"]
            if entry["library"] != LIBRARY or name in selected or entry["weight"] < 1:
                raise ValueError(f"Invalid model assignment: {name}")
            if entry["support"] not in vanilla_ids or entry["loot"] not in loot_ids:
                raise ValueError(f"Unknown support or loot table for {name}")
            selected[name] = entry
    if set(selected) != set(SOURCES):
        raise ValueError("JSON profiles and template sources differ")

    archives = {"minecraft": vanilla, "Explorify": explorify}
    models = {}
    for name, (source, member) in SOURCES.items():
        if source not in archives:
            archives[source] = shared.find_jar(source)
        with ZipFile(archives[source]) as archive:
            _, cells = shared.read_blocks_from_nbt(archive.read(member))
        cells = {pos: state for pos, state in cells.items() if state[0] not in ACTIVE_PORTAL_BLOCKS}
        unknown = {state[0] for state in cells.values()} - vanilla_ids
        if unknown:
            raise ValueError(f"{name} contains unavailable blocks: {sorted(unknown)}")
        models[name] = shared.pack_model(cells)
        if max(models[name]["size"][0], models[name]["size"][2]) > 72:
            raise ValueError(f"{name} exceeds the placement scan footprint")
        if name == "limbo_cofre" and not any(
            state[0] in {"minecraft:chest", "minecraft:barrel"} for state in cells.values()
        ):
            raise ValueError("The Limbo cache needs a loot container")
    return models


def main() -> None:
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("--game", type=Path, default=ROOT / "run", help="Game directory with the mod JARs")
    cli.add_argument("--vanilla", type=Path, required=True, help="Minecraft 1.21.1 client resources JAR")
    cli.add_argument("--explorify", type=Path, required=True, help="Audited Explorify archive")
    cli.add_argument("--output", type=Path, default=OUTPUT)
    args = cli.parse_args()

    models = build(args.game, args.vanilla, args.explorify)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    with NamedTemporaryFile(dir=args.output.parent, suffix=".nbt", delete=False) as stream:
        temporary = Path(stream.name)
    try:
        nbtlib.File(models, gzipped=True).save(temporary)
        temporary.replace(args.output)
    finally:
        temporary.unlink(missing_ok=True)
    for name, model in models.items():
        print(name, "x".join(str(int(side)) for side in model["size"]), len(model["pos"]))
    print(args.output)


if __name__ == "__main__":
    main()
