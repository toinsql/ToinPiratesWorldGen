"""Build the private model library for the Afrodite profiles of ilha-03."""
from __future__ import annotations

import argparse
import json
import math
from pathlib import Path
from zipfile import ZipFile

import nbtlib

from build_sky_hell_nbt import ROOT, b, find_jar, pack_model, read_blocks_from_nbt


PROFILE = ROOT / "src/main/resources/data/tpirateswg/sky_hell/ilha_03.json"
OUTPUT = ROOT / "run/config/tpirateswg/smp-structures/sky_hell_ilha_03.nbt"
LUNAR_LIBRARY = OUTPUT.with_name("sky_hell_ilha_02.nbt")
SOURCES = {
    "sul_sinal_apagado": (
        "MoogsVoyagerStructures-", "data/mvs/structure/1_21_0/ruins/ruined_beacon.nbt"
    ),
    "leste_geodo_visitavel": (
        "Cataclysm 1.21.1-", "data/cataclysm/structure/amethyst_nest.nbt"
    ),
    "oeste_poco_das_nuvens": (
        "MoogsSoaringStructures-", "data/mss/structure/1_21_0/desert_well.nbt"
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
    "oeste_poco_das_nuvens": {
        "sandstone": "quartz_block",
        "smooth_sandstone": "smooth_quartz",
        "chiseled_sandstone": "chiseled_quartz_block",
        "mangrove_roots": "calcite",
        "cactus": "amethyst_block",
    },
}


def put(cells, x, y, z, material, **properties):
    cells[x, y, z] = b(f"minecraft:{material}", **properties)


def disc(cells, cx, y, cz, rx, rz, material):
    for x in range(cx - rx, cx + rx + 1):
        for z in range(cz - rz, cz + rz + 1):
            if ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 <= 1:
                put(cells, x, y, z, material)


def rail(cells, points, material, radius=0):
    """Join consecutive points so diagonal ribs stay connected in voxels."""
    for start, end in zip(points, points[1:]):
        dx, dy, dz = (q - p for p, q in zip(start, end))
        steps = max(1, 2 * max(abs(dx), abs(dy), abs(dz)))
        for i in range(steps + 1):
            x, y, z = (round(a + t * i / steps) for a, t in zip(start, (dx, dy, dz)))
            for ox in range(-radius, radius + 1):
                for oy in range(-radius, radius + 1):
                    for oz in range(-radius, radius + 1):
                        if abs(ox) + abs(oy) + abs(oz) <= radius:
                            put(cells, x + ox, y + oy, z + oz, material)


def prison():
    cells = {}
    # A four-sided stone terrace under a dark sphere and the hanging towers.
    for y in range(4):
        disc(cells, 0, y, 0, 57 - y, 46 - y,
             "polished_blackstone_bricks" if y in (0, 2) else "smooth_quartz")
    for z in range(-52, -38):
        floor = min(3, (z + 52) // 4)
        for x in range(-9, 10):
            for y in range(floor + 1):
                material = "polished_blackstone" if abs(x) >= 8 else "smooth_quartz"
                put(cells, x, y, z, material)
                put(cells, x, y, -z, material)
        if z % 4 == 0:
            for x in (-8, 8):
                put(cells, x, floor + 1, z, "ochre_froglight")
    for angle in range(0, 360, 3):
        t = math.radians(angle)
        for r in (22, 23, 29, 30):
            put(cells, round(r * math.cos(t)), 3, round(r * math.sin(t)),
                "gilded_blackstone" if r in (23, 29) else "polished_blackstone_bricks")

    # Preserve exactly four dispatch blocks, all at the same height for the scripted rupture.
    sockets = (
        (-16, -16, "blue_ice", "light_blue_stained_glass"),
        (-16, 16, "emerald_block", "lime_stained_glass"),
        (16, 16, "amethyst_block", "purple_stained_glass"),
        (16, -16, "magma_block", "orange_stained_glass"),
    )
    for x, z, socket, glass in sockets:
        disc(cells, x, 4, z, 6, 6, "polished_blackstone_bricks")
        disc(cells, x, 5, z, 3, 3, "smooth_quartz")
        for dx in range(-5, 6):
            for dz in range(-5, 6):
                if 4 <= math.hypot(dx, dz) <= 5.5:
                    put(cells, x + dx, 4, z + dz, "sea_lantern")
                    put(cells, x + dx, 5, z + dz, glass)
        put(cells, x, 6, z, socket)

    for x in range(-25, 26):
        for y in range(7, 57):
            for z in range(-25, 26):
                r2 = x*x + (y - 31)**2 + z*z
                if not 23.6**2 <= r2 <= 25**2:
                    continue
                if abs(x) <= 6 and y <= 19:
                    continue
                rib = (abs(z) <= 1 or abs(x) in (12, 13) or y in (13, 31, 46))
                put(cells, x, y, z, "polished_blackstone" if rib else "tinted_glass")

    # The event only replaces obsidian inside its 17×21×17 box. The inner seal
    # sits wholly inside that box and can be seen through the arched opening.
    for x in range(-7, 8):
        for y in range(10, 25):
            for z in range(-7, 8):
                r2 = x*x + (y - 17)**2 + z*z
                if 5.8**2 <= r2 <= 7**2:
                    put(cells, x, y, z, "crying_obsidian" if (x + y + z) % 3 == 0 else "obsidian")
                elif r2 <= 3:
                    put(cells, x, y, z, "sea_lantern")

    for side in (-1, 1):
        for z0 in (-17, 17):
            x0 = side * 34
            for y in range(4, 58):
                breadth = 4 if y < 40 else 3 if y < 52 else 1
                for x in range(x0 - breadth, x0 + breadth + 1):
                    for z in range(z0 - breadth, z0 + breadth + 1):
                        trim = abs(x - x0) == breadth and abs(z - z0) == breadth
                        material = "smooth_quartz" if trim else "polished_blackstone_bricks"
                        if not trim and y in (14, 25, 37, 48, 54):
                            material = "raw_gold_block"
                        if z == z0 - breadth and x == x0 and 9 <= y <= 48:
                            material = "ochre_froglight" if y % 4 == 0 else "black_stained_glass"
                        put(cells, x, y, z, material)
            put(cells, x0, 58, z0, "raw_gold_block")
        for x0 in range(38, 55, 8):
            x0 *= side
            for y in range(4, 23):
                put(cells, x0, y, 13, "smooth_quartz")
                put(cells, x0, y, 14, "smooth_quartz")
            rail(cells, [(x0, 21, 13), (x0 + side * 4, 26, 13),
                         (x0 + side * 8, 21, 13)], "quartz_bricks")
    for direction in (-1, 1):
        arch = []
        for dx in range(-34, 35):
            arch.append((dx, round(39 + 22 * math.sqrt(max(0, 1 - (dx / 35) ** 2))),
                         direction * 16))
        rail(cells, arch, "polished_blackstone_bricks", 2)
        rail(cells, [(x, y - 2, z) for x, y, z in arch], "raw_gold_block")
        for tilt in (-1, 1):
            points = [(-32, 32 - 14 * tilt, direction * 22),
                      (-14, 32 - 7 * tilt, direction * 26),
                      (0, 32, direction * 27),
                      (14, 32 + 7 * tilt, direction * 26),
                      (32, 32 + 14 * tilt, direction * 22)]
            rail(cells, points, "raw_gold_block", 1)
            for x in range(-28, 29, 7):
                y = round(32 + x * 14 * tilt / 32)
                z = direction * (27 - abs(x) // 7)
                rail(cells, [(x - 2, y, z), (x, y + 2, z + direction),
                             (x + 2, y, z), (x, y - 2, z + direction), (x - 2, y, z)],
                     "ochre_froglight")
    for z in (-26, 26):
        for x in range(-8, 9):
            top = 12 + round(6 * math.sqrt(max(0, 1 - (x / 9) ** 2)))
            for y in range(4, top + 1):
                if abs(x) >= 6 or y >= top - 1:
                    put(cells, x, y, z, "smooth_quartz")
            if x in (-7, 7):
                put(cells, x, 7, z, "ochre_froglight")
    put(cells, 8, 4, 19, "barrel")
    return cells


def flower_trim(cells, x, y, z):
    for dx, dy, dz in ((0, 0, 0), (-1, 0, 0), (1, 0, 0), (0, 0, 1), (0, 1, 0)):
        put(cells, x + dx, y + dy, z + dz, "cherry_leaves", persistent="true")


def feather_wing(cells, root, direction, span, rise, palette):
    rx, ry, rz = root
    core, edge, tip = palette
    for index in range(11):
        t = index / 10
        shoulder = (
            rx + direction * round(span * (0.18 + 0.50 * t)),
            ry + round(rise * (0.44 + 0.60 * t)),
            rz - round(3 * t),
        )
        point = (
            rx + direction * round(span * (0.48 + 0.52 * t)),
            ry + round(rise * (0.05 + 1.13 * t)),
            rz - 5 - round(4 * t),
        )
        rail(cells, [root, shoulder], core, 2)
        rail(cells, [shoulder, point], edge, 2 if index < 5 else 1)
        rail(cells, [point, (point[0] + direction * 2, point[1] + 1, point[2])], tip)
    rail(cells, [root, (rx + direction * round(span * .52), ry + rise, rz - 2),
                 (rx + direction * span, ry + rise + 4, rz - 8)], core, 1)


def archangel_temple():
    cells = {}
    # The centre of the combined template is the arena's clear spawn column.
    for y in range(4):
        disc(cells, 0, y, 0, 56 - y, 56 - y, "quartz_bricks" if y == 1 else "smooth_quartz")
    for x in range(-47, 48):
        for z in range(-48, 34):
            r = math.hypot(x, z)
            if any(abs(r - radius) < .75 for radius in (14, 24, 34, 44)):
                put(cells, x, 3, z, "raw_gold_block" if (x + z) % 11 else "ochre_froglight")
            elif r <= 39 and (abs(x) <= 1 or abs(z) <= 1):
                put(cells, x, 3, z, "pink_terracotta")

    dome_z = 28
    for y in range(4, 12):
        disc(cells, 0, y, dome_z, 23, 22, "quartz_bricks" if y % 3 == 0 else "smooth_quartz")
    for z in range(1, 25):
        floor = min(11, 4 + (z - 1) // 3)
        for x in range(-7, 8):
            for y in range(4, 12):
                if y <= floor:
                    put(cells, x, y, z, "smooth_quartz" if abs(x) <= 5 else "quartz_bricks")
                else:
                    cells.pop((x, y, z), None)
        if z % 4 == 0:
            put(cells, -7, floor + 1, z, "ochre_froglight")
            put(cells, 7, floor + 1, z, "ochre_froglight")

    for i in range(12):
        angle = (i + 0.5) * math.tau / 12
        x, z = round(19 * math.cos(angle)), dome_z + round(19 * math.sin(angle))
        if z < dome_z and abs(x) <= 5:
            continue
        for y in range(12, 29):
            radius = 1 if y in (12, 13, 26, 27, 28) else 0
            material = "raw_gold_block" if y in (13, 26) else "quartz_pillar"
            for dx in range(-radius, radius + 1):
                for dz in range(-radius, radius + 1):
                    put(cells, x + dx, y, z + dz, material)
        flower_trim(cells, x, 12, z)
    for x in range(-23, 24):
        for z in range(dome_z - 23, dome_z + 24):
            r = math.hypot(x, z - dome_z)
            if 18.0 <= r <= 23:
                for y in (28, 29, 30):
                    put(cells, x, y, z, "raw_gold_block" if y == 29 else "smooth_quartz")
    for y in range(31, 50):
        r = 22 * math.sqrt(max(0, 1 - ((y - 31) / 19) ** 2))
        for x in range(-22, 23):
            for z in range(dome_z - 22, dome_z + 23):
                d = math.hypot(x, z - dome_z)
                if abs(d - r) < 1.4:
                    angle = math.atan2(z - dome_z, x)
                    material = "ochre_froglight" if abs(math.sin(8 * angle)) < .11 else "raw_gold_block"
                    put(cells, x, y, z, material)
    disc(cells, 0, 49, dome_z, 7, 7, "raw_gold_block")
    for y in range(50, 55):
        put(cells, 0, y, dome_z, "gold_block" if y % 2 else "ochre_froglight")
    put(cells, 0, 12, dome_z + 9, "barrel")

    # Keep the two Breeze spawns clear of the staircase walls.
    for x in (-6, 6):
        for y in (5, 6):
            cells.pop((x, y, 4), None)

    for side in (-1, 1):
        for i in range(7):
            x, z = side * (28 + 3 * i), 24 - 8 * i
            for y in range(4, 23):
                for dx, dz in ((0, 0), (-1, 0), (1, 0), (0, -1), (0, 1)):
                    put(cells, x + dx, y, z + dz, "quartz_pillar" if y != 20 else "raw_gold_block")
            flower_trim(cells, x, 23, z)
        beam = [(side * (28 + 3 * i), 22, 24 - 8 * i) for i in range(7)]
        rail(cells, beam, "smooth_quartz", 1)
        for a, b in zip(beam, beam[1:]):
            for i in range(1, 8):
                x = round(a[0] + (b[0] - a[0]) * i / 8)
                y = 22 - round(5 * math.sin(math.pi * i / 8))
                z = round(a[2] + (b[2] - a[2]) * i / 8)
                flower_trim(cells, x, y, z)
                if i in (2, 6):
                    put(cells, x, y - 1, z, "ochre_froglight")
        for x, z in ((22, 2), (20, 14), (13, 20), (10, 5), (33, -26)):
            flower_trim(cells, side * x, 4, z)

    # The figure in armour on the left is a sculpture; the boss stands on the arena floor.
    for y in range(4, 32):
        pelvis = y < 14
        head = y >= 25
        rx = 2 if head else 4 if pelvis else 5
        for x in range(-30 - rx, -30 + rx + 1):
            for z in range(-4, 5):
                if pelvis and y < 12 and x == -30:
                    continue
                if (x + 30)**2 / rx**2 + z*z / 15 > 1:
                    continue
                material = "smooth_quartz"
                if y in (13, 17, 23, 29) or (not head and z == -3 and (x + y) % 4 == 0):
                    material = "gold_block"
                if not head and z >= 2:
                    material = "pink_terracotta"
                put(cells, x, y, z, material)
    rail(cells, [(-36, 6, -3), (-36, 35, -3)], "raw_gold_block", 1)
    rail(cells, [(-38, 31, -3), (-36, 37, -3), (-34, 31, -3)], "ochre_froglight")
    for side in (-1, 1):
        feather_wing(cells, (-30 + 3 * side, 20, 3), side, 16, 12,
                     ("smooth_quartz", "calcite", "quartz_bricks"))
        feather_wing(cells, (side * 2, 12, 15), side, 10, 8,
                     ("raw_gold_block", "smooth_quartz", "ochre_froglight"))
    disc(cells, 0, 4, 15, 6, 4, "quartz_bricks")
    put(cells, 0, 12, 15, "ochre_froglight")
    return cells


def biblical_angel():
    cells = {}
    for y in range(5):
        disc(cells, 0, y, 0, 68 - 2 * y, 37 - y,
             "calcite" if y in (0, 2) else "smooth_quartz")
    for x in range(-12, 13):
        for z in range(-40, -19):
            put(cells, x, 2 if z < -32 else 3, z, "smooth_quartz")
            put(cells, x, 2 if z < -32 else 3, -z, "smooth_quartz")
    for x, z, rx, rz in ((-43, -16, 14, 7), (-38, 19, 17, 7), (-23, -23, 11, 4),
                          (33, -20, 14, 6), (43, 17, 13, 7), (23, 23, 10, 5)):
        for y in (5, 6, 7):
            disc(cells, x, y, z, rx - 2 * (y - 5), rz - (y - 5),
                 "snow_block" if y > 5 else "calcite")
    for x, z in ((-39, -22), (-36, 21), (38, 19), (41, -17), (-13, -22), (12, 24)):
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                if dx*dx + dz*dz > 5:
                    continue
                for y in range(5, 12 - abs(dx) - abs(dz)):
                    put(cells, x + dx, y, z + dz, "amethyst_block" if y % 3 else "calcite")
        put(cells, x, 5, z, "ochre_froglight")

    middle = 42
    for side in (-1, 1):
        for y, span, rise, z in ((41, 51, 21, 3), (30, 42, 12, 5), (23, 34, 9, -2)):
            feather_wing(cells, (side * 18, y, z), side, span, rise,
                         ("smooth_quartz", "calcite", "quartz_bricks"))

    for radius, tilt, roll in ((32, 0, 0), (28, 65, 42), (29, -65, -42)):
        angle = math.radians(tilt)
        rotation = math.radians(roll)
        points = []
        for degrees in range(0, 361, 3):
            t = math.radians(degrees)
            x = radius * math.cos(t)
            y = radius * math.sin(t) * math.cos(angle)
            points.append((round(x * math.cos(rotation) - y * math.sin(rotation)),
                           round(middle + x * math.sin(rotation) + y * math.cos(rotation)),
                           round(radius * math.sin(t) * math.sin(angle))))
        rail(cells, points, "raw_gold_block", 2)
        rail(cells, [(x, y, z - 2) for x, y, z in points], "gold_block")
        for index in range(0 if tilt == 0 else 7, 120, 15 if tilt == 0 else 30):
            x, y, z = points[index]
            z -= 3
            for dx in range(-4, 5):
                for dy in range(-2, 3):
                    if abs(dx) / 4 + abs(dy) / 2 <= 1:
                        put(cells, x + dx, y + dy, z, "smooth_quartz")
            for dy in (-1, 0, 1):
                put(cells, x, y + dy, z - 1, "yellow_stained_glass")
            put(cells, x, y, z - 2, "polished_blackstone")
            put(cells, x - 1, y - 1, z - 1, "ochre_froglight")
            put(cells, x + 1, y + 1, z - 1, "ochre_froglight")

    for x in range(-8, 9):
        for y in range(middle - 8, middle + 9):
            for z in range(-8, 9):
                r2 = x*x + (y - middle)**2 + z*z
                if r2 <= 8**2:
                    block = "ochre_froglight" if r2 < 6**2 or (x + y + z) % 5 == 0 else "yellow_stained_glass"
                    put(cells, x, y, z, block)
    rail(cells, [(0, 5, 0), (0, middle + 9, 0)], "ochre_froglight")
    disc(cells, 0, 5, -15, 11, 6, "quartz_bricks")
    for x in (-10, 10):
        for z in (-17, -13):
            put(cells, x, 6, z, "ochre_froglight")
    put(cells, 8, 5, 9, "barrel")
    return cells


# Each entry describes a separate outcrop, with the tallest visible crystal first.
# Crystal tuples contain x, z, base radius, height, x/z lean, and the clear-crystal flag.
# Cascade tuples contain the z face, the x centre, the number of threads, and drop length.
OUTCROPS = {
    "nuvens_cascata_dourada": (
        (10, 8, 17),
        ((-3, 2, 3, 17, -2, 1, False), (3, 3, 2, 13, 2, 1, True),
         (-5, -2, 2, 9, -2, -1, False), (2, -1, 2, 8, 1, -1, False)),
        ((-1, -2, 4, 16), (1, 2, 3, 13)),
    ),
    "nuvens_buque_de_ametista": (
        (8, 7, 10),
        ((-1, 0, 3, 17, 0, 1, False), (3, 1, 2, 12, 2, 1, False),
         (-4, 2, 2, 10, -2, -1, False), (0, -3, 1, 7, 0, -1, True)),
        ((1, -1, 3, 9), (-1, 2, 2, 7)),
    ),
    "espelhos_fonte_prismatica": (
        (10, 9, 16),
        ((-5, 2, 2, 15, -2, 1, True), (3, 3, 2, 18, 2, -1, False),
         (4, -2, 2, 11, 1, -1, True), (-4, -3, 1, 8, -2, 0, False)),
        ((-1, -3, 3, 15), (1, 3, 4, 12)),
    ),
    "espelhos_lascas_refletoras": (
        (9, 6, 9),
        ((-3, 0, 2, 11, -2, 0, True), (1, 1, 3, 16, 3, -1, True),
         (5, 1, 2, 10, 2, 1, False), (-1, -3, 1, 7, -1, -2, False)),
        ((1, -2, 3, 8), (-1, 2, 2, 6)),
    ),
    "arco_iris_veio_luminoso": (
        (11, 7, 17),
        ((-4, 1, 3, 15, -2, 1, True), (3, 2, 2, 12, 2, -1, True),
         (-1, -3, 2, 10, 1, -1, False), (6, 0, 1, 7, 2, 0, False)),
        ((-1, -3, 4, 16), (1, 3, 3, 14)),
    ),
    "arco_iris_corredor_de_quartzo": (
        (11, 7, 9),
        ((-5, -2, 2, 13, -2, 1, True), (5, 2, 2, 14, 2, 0, True),
         (-4, 3, 2, 10, -2, 2, False), (5, -2, 1, 8, 2, -1, False)),
        ((-1, -4, 3, 8), (1, 4, 3, 7)),
    ),
}


def crystal(cells, x, y, z, radius, height, lean_x, lean_z, pale):
    point = "white_stained_glass" if pale else "magenta_stained_glass"
    face = "smooth_quartz" if pale else "amethyst_block"
    shadow = "calcite" if pale else "purple_stained_glass"
    tip_length = 2 * radius + 1
    for rise in range(height):
        t = rise / (height - 1)
        cx, cz = x + round(t * lean_x), z + round(t * lean_z)
        tip = rise > height - tip_length
        width = max(0, min(radius, (height - 1 - rise) // 2)) if tip else radius
        for dx in range(-width, width + 1):
            for dz in range(-width, width + 1):
                if abs(dx) + abs(dz) > width + width // 2:
                    continue
                block = point if tip and dx >= 0 else shadow if dx < 0 else face
                put(cells, cx + dx, y + rise, cz + dz, block)


def outcrop(name):
    (rx, rz, rise), shards, tails = OUTCROPS[name]
    cells = {}
    # A compact layered rock foot, with an irregular front and the terrain in the gaps.
    for y in range(rise + 1):
        scale = .48 + .52 * math.sin(min(1, y / max(1, rise - 2)) * math.pi / 2)
        for x in range(-rx, rx + 1):
            for z in range(-rz, rz + 1):
                distance = (x / rx) ** 2 + (z / rz) ** 2
                rim = scale * scale + .045 * math.cos(x * 1.2 + z * .85)
                if distance > rim:
                    continue
                snowy = y >= rise - 2 and (x + 2 * z) % 7 != 1
                put(cells, x, y, z, "snow_block" if snowy else "calcite")
    if name.startswith("espelhos_"):
        disc(cells, 0, rise + 1, -1, 4, 3, "light_blue_stained_glass")
        put(cells, 0, rise, -1, "sea_lantern")
    for x, z, width, height, lean_x, lean_z, pale in shards:
        crystal(cells, x, rise + 1, z, width, height, lean_x, lean_z, pale)
    for x, z in ((-rx + 2, 0), (-rx // 2, 3), (-2, 4), (2, 4), (rx // 2, -3), (rx - 2, 0)):
        if (x, rise, z) in cells and (x, rise + 1, z) not in cells:
            bud = "amethyst_cluster" if x % 2 == 0 else "medium_amethyst_bud"
            put(cells, x, rise + 1, z, bud, facing="up", waterlogged="false")
    # From the outer ledge, solid bands of glass trace the fall without placing water.
    for face, center, threads, drop in tails:
        for i in range(threads):
            x = center - threads // 2 + i
            edge = max(z for z in range(rz + 1) if (x, rise, face * z) in cells)
            lip = face * (edge + 2 + i % 2)
            for z in range(edge, abs(lip) + 1):
                put(cells, x, rise, face * z, "ochre_froglight")
            length = drop - (i + 1) % 3
            for y in range(rise - length, rise):
                material = "yellow_stained_glass"
                if (rise - y + 2 * i) % 5 == 1:
                    material = "ochre_froglight"
                put(cells, x, y, lip, material)
                if (rise - y + i) % 6 == 3:
                    put(cells, x, y, lip + face, "glowstone")
    return cells


LANDMARKS = {
    "prisao_coroa_encadeada": prison,
    "afrodite_templo_e_arena": archangel_temple,
    "anjos_orbes_e_seis_asas": biblical_angel,
}


def lunar_clearance(profile, library, shell):
    """Return the installed laboratory cells and the headroom under their roofs."""
    models = nbtlib.load(library)
    clearance = set()
    for piece in profile["pieces"]:
        if piece["library"] != "sky_hell_ilha_02":
            continue
        model = models[piece["model"]]
        width, _, length = map(int, model["size"])
        turn = piece["turn"]
        if turn not in (0, 2):
            raise ValueError("The Lunar laboratory clearance expects a north or south alignment")
        dx, dz = piece["dx"] - shell["dx"], piece["dz"] - shell["dz"]
        dy = piece["y"] - shell["y"]
        for raw in model["pos"]:
            y, rem = divmod(int(raw), width * length)
            z, x = divmod(rem, width)
            if turn == 2:
                x, z = width - 1 - x, length - 1 - z
            x, z = x - width // 2 + dx, z - length // 2 + dz
            cell_y = y + dy
            clearance.add((x, cell_y, z))
            if y <= 2:
                clearance.add((x, cell_y + 1, z))
                clearance.add((x, cell_y + 2, z))
    return clearance


def moon_shell(clearance):
    """Shape an eroded hollow Moon around the middle span of the laboratory."""
    radius = 29
    craters = []
    for x, y, z, width, depth in (
        (-.57, .78, .48, .21, 3.7), (.41, .88, .24, .11, 2.1),
        (-.91, .21, .45, .13, 2.6), (-.82, -.33, .48, .16, 3.0),
        (-.44, -.74, .56, .23, 4.0), (.35, -.87, .57, .18, 3.2),
        (.92, -.36, .29, .15, 2.8), (.78, .45, .50, .15, 2.8),
        (.69, .61, -.53, .20, 3.7), (-.37, -.13, -.92, .18, 3.0),
        (.55, -.62, -.56, .13, 2.8), (-.78, .57, -.45, .12, 2.1),
        (.12, .47, -.88, .22, 3.6), (.03, -.33, -.94, .10, 2.0),
    ):
        magnitude = math.sqrt(x*x + y*y + z*z)
        craters.append((x / magnitude, y / magnitude, z / magnitude, width * width, depth))

    cells = {}
    for x in range(-radius, radius + 1):
        for y in range(-radius, radius + 1):
            for z in range(-radius, radius + 1):
                r2 = x*x + y*y + z*z
                if r2 < 20**2 or r2 > radius**2 + 12:
                    continue
                local_y = y + radius
                # The aperture opens to the south above the access stair.
                aperture = (x / 22)**2 + ((y + 3) / 22)**2
                frayed = .045 * math.sin(x * .4 + y) + .055 * math.cos(y * .6 - x)
                if z > 6 and aperture < 1 + frayed:
                    continue
                # Side galleries traverse the ring at deck height.
                if abs(z) <= 10 and -8 <= y <= 0 and abs(x) > 20:
                    continue

                r = math.sqrt(r2)
                texture = (.43 * math.sin(x * .44 - y * .31 + z * .24)
                           + .34 * math.cos(z * .63 + y * .25) + .22 * math.sin(y * .49 - x * .52))
                hollow = rim = 0.0
                for ux, uy, uz, width2, depth in craters:
                    d2 = (2 - 2 * (x*ux + y*uy + z*uz) / r) / width2
                    if d2 < 1:
                        hollow = max(hollow, depth * (1 - max(0, d2)) ** .68)
                    if .72 < d2 < 1.55:
                        rim = max(rim, 1.25 * (1 - abs(d2 - 1.12) / .43))
                surface = min(radius + .15, radius + texture + rim - hollow)
                shell_depth = 5.7 + .5 * math.cos(x * .35 + z * .27)
                if not surface - shell_depth <= r <= surface:
                    continue
                mix = (x * 139 + y * 59 + z * 97) % 19
                if r <= surface - shell_depth + 1:
                    material = "polished_andesite" if mix > 6 else "stone"
                    if z < -16 and y > -5 and mix == 3 and (x + z) % 7 <= 1:
                        material = "sea_lantern"
                elif hollow > 1.6:
                    material = "polished_andesite" if mix < 14 else "smooth_stone"
                else:
                    material = "calcite" if mix < 14 else "smooth_stone" if mix < 18 else "diorite"
                put(cells, x, local_y, z, material)
    bounds = [(min(p[i] for p in cells), max(p[i] for p in cells)) for i in range(3)]
    (min_x, max_x), (min_y, _), (min_z, max_z) = bounds
    center_x, center_z = (min_x + max_x + 1) // 2, (min_z + max_z + 1) // 2
    fitted = {}
    for (x, y, z), state in cells.items():
        dx, dy, dz = x - center_x, y - min_y, z - center_z
        reactor_headroom = dx*dx + dz*dz < 10**2 and 22 <= dy <= 55
        if not reactor_headroom and (dx, dy, dz) not in clearance:
            fitted[x, y, z] = state
    fitted_bounds = [(min(p[i] for p in fitted), max(p[i] for p in fitted)) for i in range(3)]
    if fitted_bounds != bounds:
        raise ValueError("The Lunar laboratory clearance changed the shell placement envelope")
    return fitted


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


def generate(vanilla_jar, mods, output, lunar_library):
    profiles = json.loads(PROFILE.read_text(encoding="utf-8"))
    models = [
        p["model"] for profile in profiles["sky"]
        for p in [*profile["pieces"], *profile["discoveries"]]
        if p["library"] == "sky_hell_ilha_03"
    ]
    if len(models) != len(set(models)) or set(models) != (SOURCES.keys() | LANDMARKS.keys() | OUTCROPS.keys() | {"lua_casca"}):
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
    moon = next(profile for profile in profiles["sky"] if profile["id"] == "ilha_da_lua")
    shell = next(piece for piece in moon["pieces"] if piece["model"] == "lua_casca")
    for model in models:
        if model == "lua_casca" or model in LANDMARKS or model in OUTCROPS:
            if model == "lua_casca":
                cells = moon_shell(lunar_clearance(moon, lunar_library, shell))
            elif model in LANDMARKS:
                cells = LANDMARKS[model]()
            else:
                cells = outcrop(model)
            invalid = {state[0] for state in cells.values()} - known
            if invalid:
                raise ValueError(f"{model}: unknown blocks {sorted(invalid)}")
            result[model] = pack_model(cells)
            continue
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
    cli.add_argument("--lunar-library", default=LUNAR_LIBRARY, type=Path)
    generate(**vars(cli.parse_args()))
