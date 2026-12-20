"""Dique seco de Estaleiros. Referência exclusiva do autor, dique-seco.png, 19/12."""
from collections import deque
from random import Random

import numpy as np

from smp_kingdom import packed, state

# X and Z are in the district frame, Y is relative to the masonry floor.
MIN_Z, MAX_Z = 3, 39
FRAMES = range(9, 34, 4)
PAIRS = range(16, 27, 2)


def geometry():
    cells = {}
    rng = Random(191250)

    def put(x, y, z, block, **properties):
        assert -14 <= x <= 14 and MIN_Z <= z <= MAX_Z and 0 <= y <= 13
        cells[x, y, z] = (block, properties)

    def stone(x, y, z):
        palette = ["stone_bricks"] * 10 + ["cracked_stone_bricks"] * 2 + ["andesite", "tuff"]
        palette += ["mossy_stone_bricks"] * (4 if y <= 1 or (z + 2*x) % 11 < 2 else 1)
        put(x, y, z, rng.choice(palette))

    # The worn floor extends under both walkways. The two shore entrances
    # align with the aisles between the frames and the stairs up to the coping.
    for z in range(MIN_Z, MAX_Z+1):
        for x in range(-14, 15):
            stone(x, 0, z)
            if abs(x) == 9:
                put(x, 0, z, "polished_andesite" if z % 4 else "cracked_stone_bricks")
            if abs(x) < 13 and z not in (MIN_Z, MAX_Z):
                continue
            if abs(x) in (9, 10) and z in (MIN_Z, MAX_Z):
                continue
            for y in range(1, 8):
                stone(x, y, z)
            put(x, 7, z, "stone_bricks")
            if abs(x) == 14:
                put(x, 8, z, "dark_oak_fence", north="true", south="true")
            elif z in (MIN_Z, MAX_Z) and abs(x) < 13:
                put(x, 8, z, "dark_oak_fence", east="true", west="true")
    for side in (-1, 1):
        # Two flights, each two blocks wide, rise towards the middle of the dock.
        for start, step in ((6, 1), (36, -1)):
            for n in range(7):
                for col in (11, 12):
                    for y in range(1, n+1):
                        stone(col*side, y, start+step*n)
                    put(col*side, n+1, start+step*n, "stone_brick_stairs",
                        facing="south" if step == 1 else "north")
        for z in range(13, 30):
            put(side*12, 7, z, "stone_bricks")
            if z in (13, 29):
                put(side*11, 7, z, "stone_bricks")
        for z in (6, 13, 21, 29, 36):
            put(side*13, 8, z, "lantern")
        for z in (15, 20, 25):
            put(side*12, 6, z, "chain", axis="y")
            put(side*12, 5, z, "lantern", hanging="true")
        for z in range(14, 29):
            put(side*12, 1, z, "dark_oak_slab", type="top")
        for z in (5, 37):
            put(side*12, 1, z, "polished_andesite")
            put(side*12, 2, z, "lantern")

    put(-11, 1, 21, "smithing_table")
    # Paired stringers, stepped stem and stern. An even beam has its centre at X = -0.5.
    for z in range(6, 37):
        rise = max(0, 9-z, z-33)
        for x in (-1, 0):
            for y in range(1, 3+rise):
                put(x, y, z, "stripped_spruce_log", axis="z" if rise == 0 else "y")
    for z in FRAMES:
        for side in (-1, 1):
            def column(distance):
                return distance if side == 1 else -1-distance
            facing = "east" if side == 1 else "west"
            for r in range(1, 7):
                put(column(r), 1, z, "dark_oak_log", axis="x")
            for r, y in ((3, 2), (4, 2), (5, 3), (6, 4)):
                for base in range(2, y):
                    put(column(r), base, z, "stripped_dark_oak_log", axis="x")
                put(column(r), y, z, "spruce_stairs", facing=facing)
            for y in range(3, 13):
                put(column(7), y, z, "stripped_dark_oak_log" if y % 4 else "dark_oak_log", axis="y")
            put(column(7), 2, z, "dark_oak_stairs", facing=facing, half="top")
            put(column(8), 12, z, "stripped_spruce_log", axis="x")
            put(column(8), 13, z, "spruce_slab", type="bottom")
    # The original salvage coordinates are kept. Each iron post has a plinth
    # and a horizontal metal head, with its outer face exposed to the aisle.
    for z in PAIRS:
        for x in (-7, 7):
            put(x, 1, z, "polished_andesite")
            put(x, 2, z, "chiseled_stone_bricks")
            put(x, 3, z, "iron_bars")
            put(x, 4, z, "anvil", facing="east")
    return cells


def verify(cells):
    accessible = {(x, z) for x in range(-14, 15) for z in range(MIN_Z, MAX_Z+1)
                  if (x, 0, z) in cells and all((x, h, z) not in cells for h in (1, 2))}
    queue = deque([(9, MAX_Z)])
    reached = set(queue)
    while queue:
        x, z = queue.popleft()
        for point in ((x-1,z), (x+1,z), (x,z-1), (x,z+1)):
            if point in accessible and point not in reached:
                queue.append(point)
                reached.add(point)
    assert all((x,z) in reached for x in (-10,-9,9,10) for z in (MIN_Z, MAX_Z))
    for z in FRAMES:
        for y in range(5, 12):
            assert (-8,y,z) in cells and (7,y,z) in cells
            assert all((x,y,z) not in cells for x in range(-7,7))
    posts = {(x,y,z) for (x,y,z),(block,_) in cells.items() if block == "iron_bars"}
    assert posts == {(x,3,z) for x in (-7,7) for z in PAIRS}
    for x, _, z in posts:
        assert (x + (1 if x>0 else -1), z) in reached
    # Check each ascent against the actual blocks, including the landing and
    # the free space over the steps. This catches missing support and headroom.
    for side in (-1, 1):
        for start, step in ((6, 1), (36, -1)):
            for col in (11, 12):
                x=side*col
                assert (x, start-step) in reached or (side*10, start-step) in reached
                for n in range(7):
                    z=start+step*n
                    y=n+1
                    block, props=cells[x,y,z]
                    assert block=="stone_brick_stairs"
                    assert props["facing"]==("south" if step==1 else "north")
                    assert (x,y-1,z) in cells
                    assert all((x,y+d,z) not in cells for d in (1,2))
                landing=start+step*7
                assert cells[x,7,landing][0]=="stone_bricks"
                assert all((x,y,landing) not in cells for y in (8,9))
    return len(reached)


def model():
    cells = geometry()
    verify(cells)
    grid = np.full((14, MAX_Z-MIN_Z+1, 29), -1, dtype=int)
    palette, indices = [], {}
    for (x,y,z), (block, props) in cells.items():
        key = (block, tuple(sorted(props.items())))
        if key not in indices:
            indices[key] = len(palette)
            palette.append(state(block, props))
        grid[y,z-MIN_Z,x+14] = indices[key]
    return packed(palette,grid)


if __name__ == "__main__":
    cells = geometry()
    print(len(cells), "blocos,", verify(cells), "posições acessíveis, 14 livres, 6 pares em 11 blocos")
