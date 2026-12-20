"""Build the original Palhaços model from the two author reference sheets."""
from collections import deque
from gzip import compress
from math import atan2, cos, hypot, pi, sin
from pathlib import Path
from struct import pack
import argparse
import json
import sys

ROOT = Path(__file__).resolve().parents[1]
RESOURCE = ROOT / "src/main/resources/data/tpirateswg/structure/ilha_dos_palhacos_pista.bin.gz"
SIZE = (75, 32, 78)
ENTRY = (0, 0, 36)
EXIT = (0, 0, -37)
GATES = (ENTRY, (0, 0, 19), (-12, 0, 8), (0, 2, 0), (12, 0, -10), (0, 0, -23), EXIT)
COUNTER = (28, 1, -6)
CACHE = (27, 1, -13)
RED, WHITE, GOLD, PURPLE = "red_wool", "white_wool", "yellow_terracotta", "purple_wool"
TRIM, BEAM, STONE = "spruce_planks", "dark_oak_log", "polished_deepslate"
blocks = {}


def put(x, y, z, state):
    if not (-37 <= x <= 37 and 0 <= y < 32 and -39 <= z <= 38):
        raise ValueError((x, y, z))
    blocks[x, y, z] = state


def row(xs, y, z, state):
    for x in xs:
        put(x, y, z, state)


def upright(x, z, height, state=BEAM, start=1):
    for y in range(start, height + 1):
        put(x, y, z, state)


def stripes(x, z):
    return RED if round(atan2(x, z + 3) * 32 / pi) % 2 == 0 else WHITE


def arena():
    for x in range(-37, 38):
        for z in range(-39, 39):
            radius = hypot(x, (z + 2) * 0.96)
            axis = abs(x) <= 4 and (z >= 24 or z <= -26)
            if radius <= 36 or axis:
                star = (abs(x) <= 1 + max(0, 12 - abs(z)) // 6 and abs(z) <= 13
                        or abs(z) <= 1 + max(0, 12 - abs(x)) // 6 and abs(x) <= 13)
                if axis:
                    paving = "red_terracotta" if abs(x) <= 2 else "polished_andesite"
                elif radius < 24:
                    paving = GOLD if star and abs(x) + abs(z) < 15 else "white_terracotta"
                    if not star and ((x * 13 + z * 23) % 41 < 3 or 22.5 < radius <= 24):
                        paving = ("red_terracotta", "purple_terracotta")[(x + z) % 2]
                else:
                    paving = ("deepslate_bricks", "polished_andesite")[(x + z) % 5 == 0]
                put(x, 0, z, paving)
            if 24.5 <= radius < 34.5 and not axis:
                aisle = abs(x) <= 2 or abs(z + 2) <= 2
                tier = min(6, 1 + int((radius - 24.5) * .69))
                put(x, tier, z, "polished_andesite" if aisle else ("red_terracotta", "purple_terracotta")[tier % 2])
                if tier > 1 and radius < 30:
                    put(x, tier - 1, z, "deepslate_bricks")
                if 24.5 <= radius < 25.0 and (x + 2 * z) % 6 == 0:
                    put(x, 1, z, TRIM)
                    put(x, 2, z, "lantern")
                elif 24.5 <= radius < 25.1 and not aisle:
                    put(x, 1, z, "iron_bars")
            if 33.5 < radius <= 35.5 and not axis:
                for y in range(1, 13):
                    if y > 4 or (x % 5 != 0 and z % 5 != 0):
                        put(x, y, z, stripes(x, z) if y >= 8 else STONE)
            if radius <= 36 and -38 <= z <= 34:
                roof = 14 + int(13 * max(0, 1 - (radius / 37) ** 1.48))
                put(x, roof, z, stripes(x, z))
                if (x + z) % 4 == 0 and radius > 6:
                    put(x, roof - 1, z, stripes(x, z))
                if radius <= 4:
                    put(x, roof + (2 if radius <= 1 else 1), z, TRIM)

    # A continuous low rail outlines the arena, with openings at the aisles.
    rail=set()
    for n in range(480):
        a=2*pi*n/480
        x,z=round(24*cos(a)),round(24*sin(a))-2
        if abs(x)<4 or abs(z+6)<=3 or abs(z-12)<=3:continue
        rail.add((x,z))
    for x,z in sorted(rail):
        if (x,0,z) not in blocks:continue
        if (x,1,z) in blocks:continue
        put(x,1,z,"spruce_fence" if (x+z)%5 else "dark_oak_log")
        if (x+z)%5==0 and (x,2,z) not in blocks:put(x,2,z,"lantern")

    # Side aisles open onto furnished dressing rooms beneath the stands.
    for side in (-1, 1):
        for z in (-18, -11, -4, 3, 10, 17):
            for x in range(27, 34):
                for y in range(1, 4):
                    if ((x * side, y, z) in blocks and blocks[x * side, y, z] == "deepslate_bricks"
                            and x <= 31):
                        blocks.pop((x * side, y, z))
            upright(side * 31, z, 4, BEAM)
            put(side * 30, 4, z, "lantern;hanging=true")
        for x, z in ((30, -8), (32, -6), (31, 4), (30, 11)):
            put(side * x, 1, z, "barrel")
        for z in (-16, -8, 5, 14):
            put(side * 30, 1, z, "red_carpet")
    for side in (-1, 1):
        for x in range(23, 30):
            for z in range(-8, -5):
                for y in (1, 2):
                    blocks.pop((side * x, y, z), None)
        for x in range(27, 30):
            for z in range(-14, -3):
                for y in (1, 2):
                    blocks.pop((side * x, y, z), None)
    put(*COUNTER, "fletching_table")
    put(*CACHE, "chest;facing=south")

    # Proscenium set ahead of the wall. Its arch stays open for the last gate.
    for x in range(-14, 15):
        for y in range(2, 24):
            radius = (x / 14.5) ** 2 + ((y - 12) / 12) ** 2
            if .71 < radius <= 1 and not (y <= 8 and abs(x) <= 7):
                put(x, y, -33, "polished_blackstone" if (x+y)%5 else GOLD)
    face(-33, interior=True)
    # Robe the old opening with a raised face seen over the ring.
    for x in range(-12, 13):
        for y in range(8, 23):
            if (x / 12.5)**2 + ((y-14)/10.5)**2>1:continue
            if y<=10 and abs(x)<8:continue
            state="light_gray_concrete" if abs(x)>9 else "white_concrete"
            if 13<=y<=16 and 3<=abs(x)<=8:
                state="blackstone" if not (y==14 and abs(x)==5) else "shroomlight"
            if 12<=y<=15 and abs(x)<=2:state="red_concrete"
            if y in (17,18) and 4<=abs(x)<=9:state=PURPLE
            if y>=19:state=PURPLE if y>=21 else GOLD
            put(x,y,-31,state)
            if state=="red_concrete":put(x,y,-30,state)
    for x in range(-8,9):
        put(x,9,-30,"red_nether_bricks")
        if x%2!=0:put(x,8,-30,"smooth_quartz")
    for x in (-5, 5):
        put(x, 13, -32, "shroomlight")
        put(x, 14, -32, "red_stained_glass")
    for x in (-11, 11):
        for y in (5, 10, 16, 20):
            put(x, y, -31, "shroomlight")
    # Illuminated posts alternate along the lowest row and the upper aisles.
    for n in range(24):
        a=n*pi/12
        x,z=round(26*cos(a)),round(26*sin(a))-2
        if abs(x)<=5:continue
        if (x, 2, z) not in blocks:put(x, 2, z, "spruce_planks")
        put(x, 3, z, "spruce_fence")
        put(x, 4, z, "lantern")
        x,z=round(32*cos(a)),round(32*sin(a))-2
        if abs(x)>5:
            if (x, 7, z) not in blocks:put(x, 7, z, "spruce_fence")
            put(x, 8, z, "lantern")
    for x in (-9, 9):
        for z in (20, 12, -15, -22):
            upright(x, z, 6, RED)
            for y in (2, 4, 6):
                put(x, y, z, WHITE)
            put(x, 7, z, "lantern")
    for n in range(20):
        a = n * pi / 10
        x, z = round(30 * cos(a)), round(30 * sin(a)) - 2
        if abs(x) < 6:
            continue
        for y in range(13, 17):
            put(x, y, z, "chain")
        put(x, 12, z, "lantern;hanging=true")
        for y in range(8, 13):
            put(x // 2 + (1 if x > 0 else -1), y + 5, z, PURPLE if y < 12 else GOLD)


def face(z, interior=False):
    for x in range(-10, 11):
        for y in range(1, 20):
            if (x / 10.5) ** 2 + ((y - 10) / 10.5) ** 2 > 1:
                continue
            if y <= 7 and abs(x) <= (5 if y > 4 else 6):
                continue
            state = "white_concrete" if abs(x) < 9 else RED
            if 8 <= y <= 10 and abs(x) < 8:
                state = "red_nether_bricks" if y == 10 else RED
                if y == 8 and x in (-5, -3, -1, 1, 3, 5):
                    state = "smooth_quartz"
            if 12 <= y <= 14 and 3 <= abs(x) <= 7:
                state = STONE if y != 13 or abs(x) != 5 else ("redstone_block" if interior else "shroomlight")
            if 12 <= y <= 15 and abs(x) <= 2:
                state = "red_concrete"
            if y >= 16:
                state = PURPLE if interior else RED
            if interior and y == 16:
                state = GOLD
            put(x, y, z, state)
            if abs(x) <= 2 and 12 <= y <= 15:
                put(x, y, z + 1, state)
    for x in (-7, 7):
        for y in (2, 5, 9):
            put(x, y, z + 1, "shroomlight")


def facade():
    for x in range(-37, 38):
        wing = abs(x)
        if wing >= 9:
            for z in range(21, min(38, 37 - max(0, (wing - 29) // 2)) + 1):
                rise = round(17 - 4 * ((wing - 26) / 16) ** 2 - (z - 24) * .32)
                cloth = RED if (wing + (z - 21) // 2) // 3 % 2 == 0 else WHITE
                put(x, rise, z, cloth)
                put(x, rise - 1, z, cloth)
                if z >= 34:
                    put(x, rise - 2, z, GOLD if (x + z) % 4 else TRIM)
        if abs(x) <= 12:
            for z in range(27, 38):
                put(x, 0, z, "deepslate_bricks" if abs(x) >= 5 else "red_terracotta")
        if 10 <= wing <= 34:
            for y in range(2, 11):
                if wing in (13, 14, 22, 23, 32, 33):
                    put(x, y, 35, TRIM if wing % 2 == 0 else BEAM)
                elif wing <= 20:
                    put(x, y, 35, WHITE if wing % 4 < 2 else RED)
            if wing % 5 == 0:
                put(x, 4, 35, "lantern")
    face(37)
    for x in (-23, 23):
        upright(x, 35, 28, BEAM)
        upright(x - 1, 35, 25, TRIM, 17)
        upright(x + 1, 35, 25, TRIM, 17)
        for y in (6, 10, 20, 26):
            put(x, y, 36, "shroomlight")
        for dx in range(-3, 4):
            for y in range(5, 17):
                if abs(dx) + max(0, 7 - y) > 3:
                    continue
                skull = abs(dx) <= 2 and 8 <= y <= 12
                color = GOLD if abs(dx) == 3 or y in (5, 16) else WHITE if skull else PURPLE
                if skull and (abs(dx) == 1 and y == 11 or dx == 0 and y == 9):
                    color = RED
                put(x + dx, y, 37, color)
        for fx in range(0, 8):
            put(x + fx, 31 - fx // 4, 35, RED)
            if fx < 6:
                put(x + fx, 30 - fx // 4, 35, "red_terracotta")
    for x in range(-15, 16):
        h = round(31 - 10 * (abs(x) / 15) ** 2)
        put(x, h, 32, TRIM)
        put(x, h - 1, 32, BEAM)
        if x % 5 == 0:
            put(x, h - 2, 32, "lantern;hanging=true")
    for x in (-15, 15):
        upright(x, 32, 22)
        put(x, 22, 33, "shroomlight")
    for x in range(-6, 7):
        for y in range(18, 31):
            for z in range(25, 38):
                d = hypot(x, y - 24, z - 31)
                if 5 <= d <= 6:
                    put(x, y, z, "crying_obsidian" if abs(x) >= 4 and (x+y+z) % 7 == 0
                        else "blackstone" if (x+y+z) % 4 else "polished_blackstone")
    put(0, 31, 31, "chain")
    for side in (-1,1):
        for step in range(5):
            x=side*(4+step)
            put(x,27+step//2,33,"chain")
        for x,y in ((side*9,29),(side*12,27),(side*15,24)):
            put(x,y,33,TRIM)
            put(x,y-1,33,"lantern;hanging=true")
        # Each pennant has a gold hem leading into its dark tip.
        for dy in range(3):
            put(side*23,4-dy,37,GOLD if dy<2 else PURPLE)
        for dx in (-2,2):
            put(side*23+dx,10,38,GOLD)
        for y in (8,12):
            put(side*23,y,38,"white_concrete")
        put(side*23,10,38,"shroomlight")


def obstacles():
    for x, z in ((-8, 14), (8, 11), (-13, -9), (12, -17), (-7, -17)):
        upright(x, z + 1, 2, TRIM)
        put(x, 2, z, "target")
        put(x, 1, z, "stripped_spruce_log")
    for x in range(-3, 4):
        for z in range(-3, 5):
            height = 2 if abs(z) <= 1 else 1 if abs(z) <= 3 else 0
            for y in range(1, height + 1):
                put(x, y, z, "polished_andesite")
    for x, z in ((-5, 8), (6, 6), (-7, -5), (3, -14)):
        for dx in range(-1, 2):
            for dz in range(-1, 2):
                put(x + dx, 0, z + dz, STONE)
                put(x + dx, 1, z + dz, "pointed_dripstone;vertical_direction=up,thickness=tip")
    # Bright ring at the port side. The center retains a three-block-wide passage.
    for x in range(-16, -8):
        for y in range(1, 10):
            d = hypot(x + 12, (y - 5) * .9)
            if 3 <= d <= 4.25:
                put(x, y, 10, "magma_block" if (x+y)%2 else "shroomlight")
    for x in (-16, -8):
        put(x, 1, 10, "campfire;lit=true")
    for x in (-14, -12, -10):
        put(x, 10, 10, "campfire;lit=true")
    # Stage prop from the arena sheet. No charge or ignition mechanism.
    for x in range(12, 17):
        for z in range(-3, 1):
            put(x, 1, z, TRIM)
    for x,z in ((12,-2),(16,-2),(12,0),(16,0)):
        put(x, 1, z, "stripped_spruce_log;axis=x")
        put(x, 2, z, "spruce_trapdoor;half=bottom")
    for offset in range(6):
        y, z = 2 + offset // 2, -offset
        row(range(13, 16), y, z, "polished_blackstone")
        row(range(13, 16), y+1, z, "deepslate_bricks")
    for x, y, z in GATES:
        put(x, y, z, GOLD)


def validate():
    assert tuple(max(k[i] for k in blocks) - min(k[i] for k in blocks) + 1 for i in range(3)) == SIZE
    def distances(start):
        steps = {start: 0}
        queue = deque([start])
        while queue:
            x, y, z = queue.popleft()
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                for dy in (0, 1, -1):
                    p = (x + dx, y + dy, z + dz)
                    ground = blocks.get(p)
                    if p in steps or not ground or ground.startswith(("pointed_dripstone", "campfire")):
                        continue
                    if (p[0], p[1] + 1, p[2]) in blocks or (p[0], p[1] + 2, p[2]) in blocks:
                        continue
                    if dy == 1 and (x, y + 3, z) in blocks:
                        continue
                    steps[p] = steps[x, y, z] + 1
                    queue.append(p)
        return steps

    seen = distances(ENTRY)
    missing = [p for p in (*GATES, (27, 0, -12), (28, 0, -5)) if p not in seen]
    if missing:
        raise ValueError(f"Unreachable positions {missing}")
    parts = [distances(a).get(b) for a, b in zip(GATES, GATES[1:])]
    if any(length is None for length in parts):
        raise ValueError("The numbered gates cannot be followed in order")
    return dict(size=SIZE, occupied=len(blocks), walkable_positions=len(seen), gates=GATES,
                segment_steps=parts, total_gate_steps=sum(parts), entry=ENTRY, exit=EXIT,
                counter=COUNTER, cache=CACHE)



def encoded():
    palette = sorted(set(blocks.values()))
    index = {state: i for i, state in enumerate(palette)}
    out = bytearray(pack(">IHHHH", 0x50434c4e, *SIZE, len(palette)))
    for state in palette:
        content = state.encode("ascii")
        out += pack(">H", len(content)) + content
    out += pack(">I", len(blocks))
    for (x, y, z), state in sorted(blocks.items()):
        out += pack(">bbbB", x, y, z, index[state])
    out += pack(">B", len(GATES))
    for point in (*GATES, COUNTER, CACHE):
        out += pack(">bbb", *point)
    return compress(out, mtime=0)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    arena()
    facade()
    obstacles()
    print(json.dumps(validate(), ensure_ascii=False))
    data = encoded()
    if args.check:
        sys.exit(0 if RESOURCE.read_bytes() == data else "Palhaços resource differs from source")
    RESOURCE.parent.mkdir(parents=True, exist_ok=True)
    RESOURCE.write_bytes(data)
