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
    art = ["....RRRRRRRRRRR....", "..RRRWWWWWWWWWRRR..", ".RRWWWWWWWWWWWWWRR.", ".RWWWKKWWWWWKKWWWR.", "RRWWWWKKWWWKKWWWWRR", "RWWKKKKWWWWWKKKKWWR",
           "RWWKKLKWRRRWKLKKWWR", "RWWWKKWRRRRRWKKWWWR", "RWWWWWWRRRRRWWWWWWR", "RRWWWWWWRRRWWWWWWRR", ".RWWWWWWWWWWWWWWWR.", ".RRWWTWTWTWTWTWWRR.", "..RRR.........RRR.."]
    colors = {"R": PURPLE if interior else RED, "W": "white_concrete", "K": "black_concrete", "L": "shroomlight", "T": "smooth_quartz"}
    for r, line in enumerate(art):
        for c, ch in enumerate(line):
            if ch == ".":
                continue
            x, y = c - 9, 20 - r
            nose = ch == "R" and abs(x) <= 2 and 10 <= y <= 14
            put(x, y, z, "red_concrete" if nose else colors[ch])
            if z < 38 and (nose or ch == "K" and y == 17):
                put(x, y, z + 1, "red_concrete" if nose else "white_concrete")
    for x in (-8, 8):
        for y in range(1, 9):
            put(x, y, z, BEAM)
        put(x, 5, z + 1, "shroomlight")


def facade():
    """Fachada da prancha do autor: rosto na boca de cena, lona em gomos, torres, arco e esfera negra."""
    for x in range(-12, 13):
        for z in range(27, 38):
            put(x, 0, z, "deepslate_bricks" if abs(x) >= 5 else "red_terracotta" if abs(x) >= 3 else "polished_andesite")
    # Corredor iluminado atras do rosto.
    for z in range(29, 36):
        for x in range(-9, 10):
            for y in range(1, 12):
                d = max(abs(x) / 8.4, 0) ** 2.6 + (y / 10.4) ** 2.6
                if .8 < d <= 1.35:
                    put(x, y, z, BEAM if (z % 3 == 0) else TRIM)
        if z % 3 == 0:
            for x in (-6, 6):
                put(x, 5, z, "shroomlight")
            put(0, 9, z, "lantern;hanging=true")
    # Lona em gomos: desce do alto da fachada para a barra dourada em cada vao.
    for x in range(-37, 38):
        w = abs(x)
        if w < 9:
            continue
        if w <= 23:
            t = (w - 9) / 14
            top = 23 - 5.5 * sin(pi * t) + 1.5 * t
            hem = 13.5 - 5 * t
        else:
            t = (w - 23) / 14
            top = 24.5 - 11 * t ** .8 - 2.4 * sin(pi * t)
            hem = 8.5 + 3.8 * t
        top, hem = round(top), round(hem)
        for y in range(hem, top + 1):
            k = (y - hem) / max(1, top - hem)
            z = round(37 - 7 * k ** 1.5 - max(0, w - 24) * .26)
            slant = w + round((top - y) * (.55 if w <= 23 else -.4))
            cloth = GOLD if y == hem else RED if slant // 3 % 2 == 0 else WHITE
            put(x, y, z, cloth)
            put(x, y, z - 1, cloth)
        # Parede funda em pedra e madeira, vista por baixo da lona.
        for y in range(1, hem):
            put(x, y, 33 - max(0, w - 28) // 3, BEAM if w % 6 == 0 else STONE if w > 24 else TRIM)
        if w % 6 == 3:
            put(x, 4, 34 - max(0, w - 28) // 3, "lantern")
            put(x, 3, 34 - max(0, w - 28) // 3, "spruce_fence")
        if 25 <= w <= 34:
            put(x, 1, 36, "spruce_fence")
            if w % 4 == 1:
                put(x, 1, 36, BEAM)
                put(x, 2, 36, "lantern")
    # Capuz listrado em volta do rosto.
    for z in range(31, 38):
        grow = (37 - z) * .22
        for x in range(-13, 14):
            for y in range(1, 23):
                d = hypot(x / (12.2 - grow * .4), max(0, y - 9) / (11.2 + grow))
                if .9 < d <= 1.07:
                    seg = round(atan2(max(0, y - 9), x) * 13 / pi) if y > 9 else y // 2 + 40
                    put(x, y, z, RED if seg % 2 == 0 else WHITE)
    face(37)
    for side in (-1, 1):
        # Colunas de cortina listrada ao lado da entrada, com capitel dourado e lampioes.
        for w in range(11, 17):
            for y in range(1, 13):
                put(side * w, y, 37, RED if w % 2 else WHITE)
        for w in range(10, 18):
            put(side * w, 13, 37, GOLD)
            put(side * w, 14, 37, BEAM if w % 3 else "shroomlight")
        for w in (10, 17):
            upright(side * w, 37, 12, BEAM)
            put(side * w, 9, 38, "shroomlight")
        # Torres internas que sustentam o arco.
        for w in (13, 15):
            for z in (33, 35):
                upright(side * w, z, 27, BEAM, 14)
        for y in range(15, 28, 3):
            for w in range(12, 17):
                put(side * w, y, 36, GOLD if y in (15, 18) else TRIM)
            put(side * 14, y + 1, 36, "shroomlight" if y != 21 else "red_terracotta")
        # Torres externas com cesto da gavea e bandeira.
        for w in (22, 24):
            for z in (34, 36):
                upright(side * w, z, 26, BEAM if (w + z) % 4 else TRIM)
        for y in range(5, 26, 4):
            for w in range(22, 25):
                put(side * w, y, 36, TRIM)
        for y in (18, 24):
            for w in range(20, 27):
                put(side * w, y, 37, GOLD if y == 18 else "red_terracotta")
                put(side * w, y, 33, TRIM)
            for w in (20, 26):
                put(side * w, y + 1, 37, "shroomlight")
        upright(side * 23, 35, 31, BEAM, 25)
        for k in range(1, 9):
            for dy in range(3):
                put(side * 23 + k, 30 - dy - (k // 3) % 2, 35, RED if (k + dy) % 5 else "red_terracotta")
        # Estandarte roxo com o rosto do palhaco.
        art = ["GGGGGGGGG", "GPPPPPPPG", "GPRPPPRPG", "GRRWWWRRG", "GRWWWWWRG", "GPWKWKWPG", "GPWWRWWPG", "GPWRWRWPG", "GPPWRWPPG", "GPPPPPPPG", "GPPPPPPPG", ".GPPPPPG.", "..GPPPG..", "...GGG..."]
        for r, line in enumerate(art):
            for c, ch in enumerate(line):
                if ch != ".":
                    put(side * 23 + c - 4, 17 - r, 38, {"G": "gold_block" if r == 0 else GOLD, "P": PURPLE, "R": "red_concrete", "W": "white_concrete", "K": "black_concrete"}[ch])
        # Cordoes de lampadas entre as torres.
        for w in range(16, 23):
            y = round(26 - 4 * sin(pi * (w - 15) / 8))
            put(side * w, y, 35, "shroomlight" if w % 2 else "red_terracotta")
        for w in range(25, 35):
            put(side * w, round(25 - (w - 24) * .75 - 2 * sin(pi * (w - 24) / 11)), 35, "shroomlight" if w % 2 else "orange_terracotta")
    # Arco de madeira por cima de tudo.
    for n in range(200):
        a = pi * n / 199
        for r, state in ((14.5, BEAM), (13.4, TRIM)):
            x, y = round(r * cos(a)), round(20 + (r - 3.6) * sin(a))
            for z in (33, 34, 35):
                put(x, min(31, y), z, state)
        if n % 25 == 12:
            put(round(14.5 * cos(a)), min(31, round(20 + 10.9 * sin(a))), 36, "shroomlight")
    # Esfera negra oca presa por correntes, com rachaduras roxas.
    for x in range(-6, 7):
        for y in range(18, 31):
            for z in range(27, 38):
                d = hypot(x, y - 25, z - 32)
                if 3.7 <= d <= 4.9:
                    crack = (x * 3 + y * 5 + z) % 17 < 2 and abs(x) >= 2
                    put(x, y, z, "purple_concrete" if crack else "blackstone" if (x * 7 + y * 3 + z) % 5 == 0 else "black_concrete")
    put(0, 30, 32, "chain")
    put(0, 31, 32, BEAM)
    for side in (-1, 1):
        for y in range(24, 29):
            put(side * 7, y, 34, "chain")
        put(side * 7, 23, 34, "lantern;hanging=true")
        for w in range(5, 13):
            put(side * w, round(27.5 - 3 * sin(pi * (w - 4) / 9)), 35, "chain;axis=x")
    put(0, 31, 36, "red_concrete")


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
