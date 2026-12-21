#!/usr/bin/env python3
"""Build sanitized private NBT structure library for Sky (3 seas) and Hell (5 rings + Ignis Core)."""
from __future__ import annotations

import gzip
import io
import math
import os
import sys
import zipfile
from pathlib import Path

import nbtlib
from nbtlib import Compound, Int, IntArray, List, String

ROOT = Path(__file__).resolve().parent.parent
MODS = ROOT / "run" / "mods"
OUT = ROOT / "run" / "config" / "tpirateswg" / "smp-structures" / "sky_hell.nbt"

SKIP_BLOCKS = {
    "minecraft:air",
    "minecraft:cave_air",
    "minecraft:void_air",
    "minecraft:structure_void",
    "minecraft:structure_block",
    "minecraft:jigsaw",
    "minecraft:barrier",
    "minecraft:light",
    "minecraft:spawner",
    "minecraft:trial_spawner",
}

# Optional mod blocks preserved in NBT (SmpModels provides runtime fallback if mod is absent).
PRESERVE_OPTIONAL_MOD_BLOCKS = {
    "cataclysm:altar_of_fire",
    "skyarena:altar_battle",
    "skyarena:altar_battle_top",
}


def remap_block(name: str, props: dict[str, str] | None) -> tuple[str, dict[str, str]] | None:
    if name in SKIP_BLOCKS:
        return None
    if name in PRESERVE_OPTIONAL_MOD_BLOCKS:
        return name, dict(props or {})
    if name.startswith("minecraft:"):
        # Clean 1.21.4+ or invalid blocks just in case
        if name == "minecraft:iron_chain":
            return "minecraft:chain", dict(props or {})
        if name == "minecraft:cobweb":
            return None
        return name, dict(props or {})
    # Remap Luminous Nether / SkyArena / Waystones / RealmRPG blocks to rich vanilla equivalents
    low = name.lower()
    if "waystone" in low:
        return "minecraft:lodestone", {}
    if "skeleton" in low:
        return None
    if "flag" in low or "banner" in low:
        return "minecraft:crimson_wall_sign" if "wall" in low else "minecraft:red_banner", {}
    if "vase" in low or "pot" in low:
        return "minecraft:decorated_pot", {}
    if "lamp" in low or "lantern" in low or "candle" in low or "fire_pit" in low:
        return "minecraft:soul_lantern" if ("ash" in low or "ghost" in low) else "minecraft:shroomlight", {}
    if "slab" in low:
        return ("minecraft:polished_blackstone_brick_slab" if "ash" in low else "minecraft:nether_brick_slab"), {}
    if "stair" in low:
        return ("minecraft:polished_blackstone_brick_stairs" if "ash" in low else "minecraft:nether_brick_stairs"), {}
    if "wall" in low:
        return ("minecraft:polished_blackstone_brick_wall" if "ash" in low else "minecraft:nether_brick_wall"), {}
    if "gold" in low or "pedestal" in low:
        return "minecraft:gilded_blackstone", {}
    if "grass" in low or "nylium" in low:
        return "minecraft:soul_soil" if "ash" in low else "minecraft:crimson_nylium", {}
    if "ash" in low or "ghost" in low:
        return "minecraft:polished_blackstone_bricks", {}
    if "fungirack" in low or "mushlin" in low:
        return "minecraft:red_nether_bricks", {}
    if "trap" in low or "vent" in low or "bump" in low:
        return "minecraft:chiseled_polished_blackstone", {}
    return "minecraft:polished_blackstone_bricks", {}


def parse_structure_bytes(raw: bytes) -> nbtlib.File:
    if raw[:2] == b"\x1f\x8b":
        raw = gzip.decompress(raw)
    return nbtlib.File.parse(io.BytesIO(raw), byteorder="big")


def read_blocks_from_nbt(raw: bytes) -> tuple[tuple[int, int, int], dict[tuple[int, int, int], tuple[str, tuple[tuple[str, str], ...]]]]:
    root = parse_structure_bytes(raw)
    sz = [int(v) for v in root["size"]]
    pal = []
    for entry in root["palette"]:
        bname = str(entry["Name"])
        pdict = {}
        if "Properties" in entry:
            for k, v in entry["Properties"].items():
                pdict[str(k)] = str(v)
        mapped = remap_block(bname, pdict)
        if mapped is None:
            pal.append(None)
        else:
            mname, mprops = mapped
            pal.append((mname, tuple(sorted(mprops.items()))))
    cells: dict[tuple[int, int, int], tuple[str, tuple[tuple[str, str], ...]]] = {}
    for blk in root["blocks"]:
        st = pal[int(blk["state"])]
        if st is None:
            continue
        bx, by, bz = (int(v) for v in blk["pos"])
        cells[(bx, by, bz)] = st
    return (sz[0], sz[1], sz[2]), cells


def pack_model(cells: dict[tuple[int, int, int], tuple[str, tuple[tuple[str, str], ...]]], max_dim: int = 256) -> Compound:
    if not cells:
        raise ValueError("Empty model")
    xs = [p[0] for p in cells]
    ys = [p[1] for p in cells]
    zs = [p[2] for p in cells]
    min_x, max_x = min(xs), max(xs)
    min_y, max_y = min(ys), max(ys)
    min_z, max_z = min(zs), max(zs)
    w = max_x - min_x + 1
    h = max_y - min_y + 1
    l = max_z - min_z + 1
    if w > max_dim or h > max_dim or l > max_dim:
        raise ValueError(f"Model exceeds {max_dim}: {w}x{h}x{l}")

    pal_index: dict[tuple[str, tuple[tuple[str, str], ...]], int] = {}
    pal_list: list[Compound] = []
    pos_arr: list[int] = []
    st_arr: list[int] = []

    for (x, y, z), st in sorted(cells.items(), key=lambda kv: (kv[0][1], kv[0][2], kv[0][0])):
        idx = pal_index.get(st)
        if idx is None:
            idx = len(pal_list)
            pal_index[st] = idx
            entry = Compound({"Name": String(st[0])})
            if st[1]:
                entry["Properties"] = Compound({k: String(v) for k, v in st[1]})
            pal_list.append(entry)
        lx, ly, lz = x - min_x, y - min_y, z - min_z
        pos_arr.append((ly * l + lz) * w + lx)
        st_arr.append(idx)

    return Compound({
        "size": IntArray([w, h, l]),
        "pos": IntArray(pos_arr),
        "states": IntArray(st_arr),
        "palette": List[Compound](pal_list),
    })


def find_jar(substr: str) -> Path:
    for p in sorted(MODS.glob("*.jar")):
        if substr.lower() in p.name.lower():
            return p
    raise FileNotFoundError(f"Missing JAR matching {substr} in {MODS}")


def extract_single(jar_path: Path, internal: str) -> Compound:
    with zipfile.ZipFile(jar_path) as z:
        _, cells = read_blocks_from_nbt(z.read(internal))
    return pack_model(cells)


def stitch_burning_arena(cataclysm_jar: Path) -> Compound:
    offsets = [
        ("data/cataclysm/structure/burning_arena1.nbt", (0, 0, 0)),
        ("data/cataclysm/structure/burning_arena2.nbt", (0, 0, 38)),
        ("data/cataclysm/structure/burning_arena3.nbt", (47, 0, 0)),
        ("data/cataclysm/structure/burning_arena4.nbt", (47, 0, 38)),
        ("data/cataclysm/structure/burning_arena5.nbt", (0, 48, 0)),
        ("data/cataclysm/structure/burning_arena6.nbt", (0, 48, 38)),
        ("data/cataclysm/structure/burning_arena7.nbt", (47, 48, 0)),
        ("data/cataclysm/structure/burning_arena8.nbt", (47, 48, 38)),
    ]
    merged: dict[tuple[int, int, int], tuple[str, tuple[tuple[str, str], ...]]] = {}
    with zipfile.ZipFile(cataclysm_jar) as z:
        for path, (ox, oy, oz) in offsets:
            _, cells = read_blocks_from_nbt(z.read(path))
            for (x, y, zc), st in cells.items():
                merged[(x + ox, y + oy, zc + oz)] = st
    return pack_model(merged)


# --- Procedural cinematic iconic landmarks (only where no mod piece fits) ---
def b(name: str, **props: str) -> tuple[str, tuple[tuple[str, str], ...]]:
    return name, tuple(sorted(props.items()))


def make_hell_river_pier() -> Compound:
    """Obsidian/basalt arrival & return dock right at the Lava River mouth under the Volcano."""
    c: dict[tuple[int, int, int], tuple[str, tuple[tuple[str, str], ...]]] = {}
    for x in range(-10, 11):
        for z in range(-12, 13):
            if abs(x) <= 6 or (abs(z) <= 5 and abs(x) <= 10):
                c[(x, 0, z)] = b("minecraft:obsidian")
                edge = abs(x) in (6, 10) or abs(z) in (5, 12)
                c[(x, 1, z)] = b("minecraft:gilded_blackstone" if edge else "minecraft:polished_blackstone_bricks")
    # Twin basalt obelisks with gold rings and soul fire beacons guiding north up the Lava River
    for sx in (-6, 6):
        for sz in (-11, 11):
            for y in range(2, 13):
                c[(sx, y, sz)] = b("minecraft:polished_basalt" if y % 3 else "minecraft:gold_block")
            c[(sx, 13, sz)] = b("minecraft:soul_fire")
            c[(sx, 12, sz)] = b("minecraft:soul_soil")
    # Return portal frame (crying obsidian arch) at south end
    for x in range(-3, 4):
        for y in range(2, 9):
            if abs(x) == 3 or y == 8:
                c[(x, y, 10)] = b("minecraft:crying_obsidian")
            elif y == 2:
                c[(x, y, 10)] = b("minecraft:magma_block")
    # Supply chests
    c[(-4, 2, -6)] = b("minecraft:chest")
    c[(4, 2, -6)] = b("minecraft:chest")
    return pack_model(c)


def make_sky_porto_celeste() -> Compound:
    """Grand aerial arrival sky-port with twin mooring piers, quartz arch, towers, and chests."""
    c: dict[tuple[int, int, int], tuple[str, tuple[tuple[str, str], ...]]] = {}
    # Main plaza deck
    for x in range(-16, 17):
        for z in range(-16, 17):
            r = math.hypot(x, z)
            if r <= 16.5:
                c[(x, 0, z)] = b("minecraft:smooth_quartz")
                if r >= 15.2:
                    c[(x, 1, z)] = b("minecraft:gold_block" if (x + z) % 3 == 0 else "minecraft:quartz_pillar")
                elif abs(x) <= 2 or abs(z) <= 2:
                    c[(x, 0, z)] = b("minecraft:chiseled_quartz_block")
    # Twin airship mooring piers extending East & West
    for side in (-1, 1):
        for x in range(16, 26):
            for z in range(-3, 4):
                c[(side * x, 0, z)] = b("minecraft:oak_planks" if abs(z) < 3 else "minecraft:stripped_birch_log")
            c[(side * x, 1, -3)] = b("minecraft:birch_fence")
            c[(side * x, 1, 3)] = b("minecraft:birch_fence")
        for y in range(1, 9):
            c[(side * 24, y, -3)] = b("minecraft:quartz_pillar")
            c[(side * 24, y, 3)] = b("minecraft:quartz_pillar")
        c[(side * 24, 9, -3)] = b("minecraft:sea_lantern")
        c[(side * 24, 9, 3)] = b("minecraft:sea_lantern")
    # Grand arrival arch + beacon crown at center
    for x in range(-6, 7):
        for y in range(1, 18):
            if abs(x) in (5, 6) and y <= 14:
                c[(x, y, -6)] = b("minecraft:quartz_pillar" if y % 4 else "minecraft:gold_block")
            if y >= 13 and abs(x) <= 6 and (x * x) / 36.0 + ((y - 13) * (y - 13)) / 25.0 <= 1.05:
                if (x * x) / 20.0 + ((y - 13) * (y - 13)) / 11.0 >= 0.75:
                    c[(x, y, -6)] = b("minecraft:gold_block" if y >= 16 else "minecraft:smooth_quartz")
    c[(0, 18, -6)] = b("minecraft:sea_lantern")
    # 4 corner watch-lanterns & market stalls with beds/chests for villagers
    for sx in (-9, 9):
        for sz in (-9, 9):
            for dx in range(-2, 3):
                for dz in range(-2, 3):
                    if abs(dx) == 2 and abs(dz) == 2:
                        for y in range(1, 6):
                            c[(sx + dx, y, sz + dz)] = b("minecraft:quartz_pillar")
                    c[(sx + dx, 6, sz + dz)] = b("minecraft:light_blue_wool" if (dx + dz) % 2 == 0 else "minecraft:white_wool")
            c[(sx, 1, sz)] = b("minecraft:chest")
            c[(sx + 1, 1, sz)] = b("minecraft:lantern")
            c[(sx - 1, 1, sz)] = b("minecraft:barrel")
    return pack_model(c)


def make_sky_rainbow_arch() -> Compound:
    """Monumental 7-band rainbow gateway arch over a cloud/quartz dais."""
    c: dict[tuple[int, int, int], tuple[str, tuple[tuple[str, str], ...]]] = {}
    colors = [
        "minecraft:red_concrete",
        "minecraft:orange_concrete",
        "minecraft:yellow_concrete",
        "minecraft:lime_concrete",
        "minecraft:light_blue_concrete",
        "minecraft:blue_concrete",
        "minecraft:purple_concrete",
    ]
    for x in range(-18, 19):
        for z in range(-6, 7):
            if math.hypot(x * 0.55, z) <= 6.2:
                c[(x, 0, z)] = b("minecraft:white_wool" if (x + z) % 2 else "minecraft:smooth_quartz")
    for x in range(-18, 19):
        for y in range(1, 24):
            r = math.hypot(x, y - 1)
            if 10.0 <= r <= 17.0:
                band = int((17.0 - r) / 1.0)
                band = max(0, min(len(colors) - 1, band))
                for z in range(-2, 3):
                    block_name = colors[band] if abs(z) <= 1 else colors[band].replace("_concrete", "_stained_glass")
                    c[(x, y, z)] = b(block_name)
    c[(0, 1, 0)] = b("minecraft:gold_block")
    c[(0, 2, 0)] = b("minecraft:chest")
    c[(-4, 1, 0)] = b("minecraft:sea_lantern")
    c[(4, 1, 0)] = b("minecraft:sea_lantern")
    return pack_model(c)


def make_sky_angel_rings() -> Compound:
    """Biblical-angel concentric golden/quartz floating rings with glowing eye core for Afrodite."""
    c: dict[tuple[int, int, int], tuple[str, tuple[tuple[str, str], ...]]] = {}
    # Base cloud/gold platform
    for x in range(-10, 11):
        for z in range(-10, 11):
            if math.hypot(x, z) <= 10.2:
                c[(x, 0, z)] = b("minecraft:smooth_quartz" if math.hypot(x, z) < 7 else "minecraft:gold_block")
    cy = 18
    for x in range(-17, 18):
        for y in range(1, 36):
            for z in range(-17, 18):
                dy = y - cy
                # Ring 1: XY plane tilted
                r1 = math.hypot(x, dy)
                if abs(z) <= 1 and 14.2 <= r1 <= 16.4:
                    c[(x, y, z)] = b("minecraft:sea_lantern" if (x + y) % 5 == 0 else "minecraft:gold_block")
                # Ring 2: YZ plane
                r2 = math.hypot(z, dy)
                if abs(x) <= 1 and 11.2 <= r2 <= 13.2:
                    c[(x, y, z)] = b("minecraft:amethyst_block" if (z + y) % 4 == 0 else "minecraft:quartz_block")
                # Ring 3: diagonal XZ
                r3 = math.hypot(x, z)
                if abs(dy - (x * 0.35)) <= 1.1 and 8.0 <= r3 <= 9.8:
                    c[(x, y, z)] = b("minecraft:gold_block")
                # Glowing core eye
                rc = math.sqrt(x * x + dy * dy + z * z)
                if rc <= 3.6:
                    c[(x, y, z)] = b("minecraft:sea_lantern" if rc > 2.1 else "minecraft:diamond_block")
    c[(0, 1, 0)] = b("minecraft:chest")
    c[(0, 1, 2)] = b("minecraft:chest")
    return pack_model(c)


def make_sky_god_gate() -> Compound:
    """Monumental Divine Gate temple with sculpted wings, colonnade, and guardian altar."""
    c: dict[tuple[int, int, int], tuple[str, tuple[tuple[str, str], ...]]] = {}
    for x in range(-14, 15):
        for z in range(-14, 15):
            r = math.hypot(x, z)
            if r <= 14.5:
                c[(x, 0, z)] = b("minecraft:smooth_quartz")
                if r <= 11.5:
                    c[(x, 1, z)] = b("minecraft:chiseled_quartz_block" if (x + z) % 4 == 0 else "minecraft:quartz_bricks")
                if r <= 5.5:
                    c[(x, 2, z)] = b("minecraft:gold_block")
    # 8 perimeter pillars
    for i in range(8):
        ang = i * math.tau / 8.0
        px = int(round(11 * math.cos(ang)))
        pz = int(round(11 * math.sin(ang)))
        for y in range(2, 16):
            c[(px, y, pz)] = b("minecraft:quartz_pillar" if y % 4 else "minecraft:gold_block")
        c[(px, 16, pz)] = b("minecraft:sea_lantern")
    # Giant winged gateway at north edge
    for x in range(-14, 15):
        ax = abs(x)
        if 4 <= ax <= 14:
            wing_bot = 6 + int((ax - 4) * 0.5)
            wing_top = 18 + int(math.sin((ax - 4) / 10.0 * math.pi) * 9)
            for y in range(wing_bot, wing_top + 1):
                c[(x, y, -10)] = b("minecraft:white_concrete" if y < wing_top - 1 else "minecraft:gold_block")
        if ax in (3, 4):
            for y in range(2, 22):
                c[(x, y, -10)] = b("minecraft:gold_block" if y % 3 == 0 else "minecraft:quartz_pillar")
    for x in range(-4, 5):
        for y in range(19, 23):
            c[(x, y, -10)] = b("minecraft:gold_block")
    c[(0, 23, -10)] = b("minecraft:sea_lantern")
    # Central guardian altar & chests
    c[(0, 3, 0)] = b("minecraft:amethyst_block")
    c[(0, 4, 0)] = b("minecraft:sea_lantern")
    c[(-2, 3, 0)] = b("minecraft:chest")
    c[(2, 3, 0)] = b("minecraft:chest")
    return pack_model(c)


def make_sky_divinity_prison() -> Compound:
    """Prisao da Divindade: sealed obsidian/gold/amethyst floating chamber with 4 Angel Piece pedestals."""
    c: dict[tuple[int, int, int], tuple[str, tuple[tuple[str, str], ...]]] = {}
    for x in range(-15, 16):
        for z in range(-15, 16):
            r = math.hypot(x, z)
            if r <= 15.5:
                c[(x, 0, z)] = b("minecraft:obsidian")
                c[(x, 1, z)] = b("minecraft:gilded_blackstone" if r > 12.5 else "minecraft:polished_deepslate")
    # 4 Angel Piece Pedestals (N, S, E, W)
    pedestals = [
        (0, -8, "minecraft:blue_ice"),       # Asa do Silencio (Americio)
        (0, 8, "minecraft:emerald_block"),   # Asa da Ruina (Selenio)
        (8, 0, "minecraft:amethyst_block"),  # Asa da Ascensao (Afrodite)
        (-8, 0, "minecraft:magma_block"),    # Asa das Cinzas (Nucleo)
    ]
    for px, pz, gem in pedestals:
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                c[(px + dx, 2, pz + dz)] = b("minecraft:gold_block")
        c[(px, 3, pz)] = b("minecraft:quartz_pillar")
        c[(px, 4, pz)] = b(gem)
        c[(px, 5, pz)] = b("minecraft:end_rod")
    # Central sealed prison cage (floating obsidian/crying obsidian sphere with golden chains)
    for x in range(-6, 7):
        for y in range(8, 21):
            for z in range(-6, 7):
                r = math.sqrt(x * x + (y - 14) ** 2 + z * z)
                if 4.7 <= r <= 5.8:
                    c[(x, y, z)] = b("minecraft:crying_obsidian" if (x + y + z) % 3 == 0 else "minecraft:obsidian")
                elif r <= 1.8:
                    c[(x, y, z)] = b("minecraft:sea_lantern")
    for sx in (-10, 10):
        for sz in (-10, 10):
            for y in range(2, 22):
                c[(sx, y, sz)] = b("minecraft:obsidian" if y % 4 else "minecraft:gold_block")
            for step in range(1, 7):
                cx = sx - int(math.copysign(step, sx))
                cz = sz - int(math.copysign(step, sz))
                cy = 20 - step
                c[(cx, cy, cz)] = b("minecraft:chain")
    c[(0, 2, 0)] = b("minecraft:chest")
    return pack_model(c)


def main() -> None:
    cataclysm = find_jar("L_Ender's Cataclysm")
    skyarena = find_jar("SkyArena")
    whale = find_jar("sky_whale_ship")
    mss = find_jar("MoogsSoaringStructures")
    lum_nether = find_jar("Luminous Nether")
    dt = find_jar("dungeons-and-taverns")

    root = Compound()
    print("Stitching Cataclysm Burning Arena (8 pieces)...")
    root["burning_arena"] = stitch_burning_arena(cataclysm)

    singles: list[tuple[str, Path, str]] = [
        # Hell common structures (4 outer rings)
        ("hell_nether_port", dt, "data/nova_structures/structure/nether_port/nether_port_main.nbt"),
        ("hell_piglin_house1", dt, "data/nova_structures/structure/nether_port/nether_port_bridge_house_1.nbt"),
        ("hell_piglin_house2", dt, "data/nova_structures/structure/nether_port/nether_port_bridge_house_2.nbt"),
        ("hell_crimson_tower", lum_nether, "data/luminous_nether/structure/fungaltower1.nbt"),
        ("hell_piglin_bank", lum_nether, "data/luminous_nether/structure/piglinbank.nbt"),
        ("hell_blaze_shrine", dt, "data/minecraft/structure/nether_fortress/bridge/arena_1.nbt"),
        ("hell_basalt_tower", dt, "data/minecraft/structure/nether_fortress/bridge_tower/nether_fortress_bridge_tower_a.nbt"),
        ("hell_basalt_fort", lum_nether, "data/luminous_nether/structure/fungalshrine.nbt"),
        ("hell_magma_arena", dt, "data/minecraft/structure/nether_fortress/bridge/small_arena_1.nbt"),
        ("hell_soul_tower", lum_nether, "data/luminous_nether/structure/shrine1.nbt"),
        ("hell_graveyard", lum_nether, "data/luminous_nether/structure/graveyard2.nbt"),
        ("hell_soul_keep", dt, "data/minecraft/structure/nether_fortress/bridge_tower/nether_fortress_bridge_tower_c.nbt"),
        ("hell_soul_arena", dt, "data/minecraft/structure/nether_fortress/bridge/small_arena_2.nbt"),
        ("hell_limbo_fort", dt, "data/minecraft/structure/nether_fortress/bridge/nether_fortress_bridge_arena_roofed.nbt"),
        ("hell_limbo_tower", dt, "data/minecraft/structure/nether_fortress/bridge_tower/nether_fortress_bridge_tower_d.nbt"),
        ("hell_limbo_jail", lum_nether, "data/luminous_nether/structure/jail1.nbt"),
        ("hell_limbo_vault", dt, "data/minecraft/structure/nether_fortress/bridge/arena_2.nbt"),
        # Sky Arenas & Sky Whale Ships
        ("sky_arena", skyarena, "data/skyarena/structure/sky_arena.nbt"),
        ("ice_arena", skyarena, "data/skyarena/structure/ice_arena.nbt"),
        ("sky_whale_1", whale, "data/sky_whale_ship/structure/whaleship.nbt"),
        ("sky_whale_2", whale, "data/sky_whale_ship/structure/whaleship2.nbt"),
        ("sky_whale_small", whale, "data/sky_whale_ship/structure/whaleship_vsmall.nbt"),
        # MoogsSoaringStructures (100% vanilla)
        ("sky_large_tower", mss, "data/mss/structure/1_21_0/large_tower.nbt"),
        ("sky_castle_tower", mss, "data/mss/structure/1_21_0/castle_tower.nbt"),
        ("sky_castle_ruin", mss, "data/mss/structure/1_21_0/castle_ruin.nbt"),
        ("sky_white_house", mss, "data/mss/structure/1_21_0/white_house.nbt"),
        ("sky_diorite_house", mss, "data/mss/structure/1_21_0/diorite_house.nbt"),
        ("sky_calcite_house", mss, "data/mss/structure/1_21_0/calcite_house.nbt"),
        ("sky_small_tower", mss, "data/mss/structure/1_21_0/small_tower.nbt"),
        ("sky_small_oak_house", mss, "data/mss/structure/1_21_0/small_oak_house.nbt"),
        ("sky_spruce_huts", mss, "data/mss/structure/1_21_0/spruce_huts.nbt"),
        ("sky_cherry_river", mss, "data/mss/structure/1_21_0/cherry_river.nbt"),
        ("sky_birch_river", mss, "data/mss/structure/1_21_0/birch_river.nbt"),
        ("sky_frozen_pond", mss, "data/mss/structure/1_21_0/frozen_pond.nbt"),
        ("sky_desert_well", mss, "data/mss/structure/1_21_0/desert_well.nbt"),
        ("sky_leaf_hollow", mss, "data/mss/structure/1_21_0/leaf_hollow.nbt"),
    ]

    for key, jar_path, internal in singles:
        try:
            root[key] = extract_single(jar_path, internal)
            sz = list(root[key]["size"])
            print(f"  + {key}: {sz[0]}x{sz[1]}x{sz[2]} ({len(root[key]['pos'])} blocks)")
        except Exception as exc:
            print(f"ERROR extracting {key} from {jar_path.name}:{internal}: {exc}", file=sys.stderr)
            raise

    # Procedural iconic landmarks
    for key, fn in [
        ("hell_river_pier", make_hell_river_pier),
        ("sky_porto_celeste", make_sky_porto_celeste),
        ("sky_rainbow_arch", make_sky_rainbow_arch),
        ("sky_angel_rings", make_sky_angel_rings),
        ("sky_god_gate", make_sky_god_gate),
        ("sky_divinity_prison", make_sky_divinity_prison),
    ]:
        root[key] = fn()
        sz = list(root[key]["size"])
        print(f"  + {key} [proc]: {sz[0]}x{sz[1]}x{sz[2]} ({len(root[key]['pos'])} blocks)")

    OUT.parent.mkdir(parents=True, exist_ok=True)
    nbtlib.File(root, gzipped=True).save(OUT)
    print(f"SAVED {len(root)} models -> {OUT} ({OUT.stat().st_size / 1024:.1f} KB)")


if __name__ == "__main__":
    main()
