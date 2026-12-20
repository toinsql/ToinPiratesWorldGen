"""Dique seco de Estaleiros. Referência exclusiva do autor, dique-seco.png, 19/12."""
from collections import deque
from random import Random

import numpy as np

from smp_kingdom import packed, state

# X and Z are in the district frame, Y is relative to the masonry floor.
MIN_Z, MAX_Z = 3, 39
MAX_Y = 20
FRAMES = range(9, 34, 4)
PAIRS = range(16, 27, 2)


def geometry():
    cells = {}
    rng = Random(191250)

    def put(x, y, z, block, **properties):
        assert -14 <= x <= 14 and MIN_Z <= z <= MAX_Z and 0 <= y <= MAX_Y
        cells[x, y, z] = (block, properties)

    def stone(x, y, z):
        palette = ["stone_bricks"] * 10 + ["cracked_stone_bricks"] * 2 + ["andesite", "tuff"]
        palette += ["mossy_stone_bricks"] * (4 if y <= 1 or (z + 2*x) % 11 < 2 else 1)
        put(x, y, z, rng.choice(palette))

    # The worn floor extends under both walkways. The sea-facing south mouth
    # (z = MAX_Z, x = -12..12) stays completely open so the hull ribs, double
    # keel and six hardware pairs read clearly from the cove. The north wall
    # retains the hillside while keeping both shore aisles open.
    for z in range(MIN_Z, MAX_Z+1):
        for x in range(-14, 15):
            stone(x, 0, z)
            if abs(x) == 9:
                put(x, 0, z, "polished_andesite" if z % 4 else "cracked_stone_bricks")
            if abs(x) < 13 and z != MIN_Z:
                continue
            if abs(x) in (9, 10) and z == MIN_Z:
                continue
            for y in range(1, 8):
                stone(x, y, z)
            put(x, 7, z, "stone_bricks")
            if abs(x) == 14:
                put(x, 8, z, "dark_oak_fence",
                    north="false" if z == MIN_Z else "true",
                    south="false" if z == MAX_Z else "true")
            elif z == MIN_Z and abs(x) < 13:
                put(x, 8, z, "dark_oak_fence", east="true", west="true")
    for x in (-6, 0, 6):
        put(x, 8, MIN_Z, "lantern")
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
        for z in (6, 13, 21, 29, 36, MAX_Z):
            put(side*13, 8, z, "lantern")
        for z in (15, 20, 25):
            put(side*12, 6, z, "chain", axis="y")
            put(side*12, 5, z, "lantern", hanging="true")
        for z in range(14, 29):
            put(side*12, 1, z, "dark_oak_slab", type="top")
        put(side*12, 2, 21, "lantern")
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
    # Curved stemhead and sternpost tips stay inside [MIN_Z, MAX_Z] and Y <= 13.
    for x in (-1, 0):
        put(x, 5, 37, "dark_oak_stairs", facing="north", half="top")
        put(x, 6, 37, "stripped_dark_oak_log", axis="y")
        put(x, 7, 37, "stripped_dark_oak_log", axis="y")
        put(x, 8, 37, "spruce_stairs", facing="north")
        put(x, 8, 38, "dark_oak_stairs", facing="north", half="top")
        put(x, 9, 38, "spruce_slab", type="bottom")
        put(x, 5, 5, "dark_oak_stairs", facing="south", half="top")
        put(x, 6, 5, "stripped_dark_oak_log", axis="y")
        put(x, 7, 5, "stripped_dark_oak_log", axis="y")
        put(x, 8, 5, "spruce_stairs", facing="south")
        put(x, 8, 4, "dark_oak_stairs", facing="south", half="top")
    # Longitudinal bilge stringers ground the open hull frames like dique-seco.png.
    for z in range(FRAMES[0], FRAMES[-1]+1):
        for x in (-4, 3):
            put(x, 1, z, "spruce_slab", type="bottom")
    for z in FRAMES:
        for side in (-1, 1):
            def column(distance):
                return distance if side == 1 else -1-distance
            facing = "east" if side == 1 else "west"
            inward = "west" if side == 1 else "east"
            for r in range(1, 7):
                put(column(r), 1, z, "dark_oak_log", axis="x")
            for r, y in ((3, 2), (4, 2), (5, 3), (6, 4)):
                for base in range(2, y):
                    put(column(r), base, z, "stripped_dark_oak_log", axis="x")
                put(column(r), y, z, "spruce_stairs", facing=facing)
            put(column(4), 3, z, "spruce_slab", type="bottom")
            put(column(5), 2, z, "stripped_dark_oak_log", axis="x")
            put(column(6), 3, z, "stripped_dark_oak_log", axis="x")
            for y in range(3, 12):
                put(column(7), y, z, "stripped_dark_oak_log" if y % 4 else "dark_oak_log", axis="y")
            put(column(7), 2, z, "dark_oak_stairs", facing=facing, half="top")
            # Outward upper flare starts above Y=8 so the outer rescue aisle keeps generous headroom.
            put(column(8), 9, z, "dark_oak_stairs", facing=inward, half="top")
            put(column(8), 10, z, "stripped_dark_oak_log", axis="y")
            put(column(8), 11, z, "stripped_dark_oak_log", axis="y")
            put(column(8), 12, z, "stripped_spruce_log", axis="x")
            if z in (9, 21, 33):
                put(column(8), 13, z, "spruce_slab", type="top")
                put(column(8), 14, z, "lantern")
            else:
                put(column(8), 13, z, "spruce_slab", type="bottom")
    # Asymmetric weathered wooden cranes framing the open sea-facing mouth,
    # inspired by dique-seco.png and conceitos/ilha_dos_estaleiros_abandonados.png.
    # East shipyard crane (mast at x=14, z=37) with jib angled slightly toward the cove mouth.
    for y in range(8, 19):
        put(14, y, 37, "dark_oak_log", axis="y")
    for y in (8, 9, 10):
        put(14, y, 36, "spruce_fence", south="true")
        put(14, y, 38, "spruce_fence", north="true")
    put(13, 17, 37, "stripped_dark_oak_log", axis="x")
    put(12, 17, 37, "stripped_dark_oak_log", axis="x")
    put(11, 17, 37, "stripped_dark_oak_log", axis="x")
    put(10, 17, 37, "dark_oak_slab", type="top")
    put(12, 16, 37, "spruce_stairs", facing="east", half="top")
    put(13, 15, 37, "spruce_stairs", facing="east", half="top")
    put(14, 19, 37, "lantern")
    for y in (16, 15, 14):
        put(10, y, 37, "chain", axis="y")
    put(10, 13, 37, "lantern", hanging="true")
    put(11, 16, 37, "chain", axis="y")
    put(11, 15, 37, "lantern", hanging="true")
    # Counterweight arm projecting slightly north-east along the coping wall.
    put(14, 16, 36, "stripped_dark_oak_log", axis="z")
    put(14, 16, 35, "barrel", facing="up")
    # West mooring derrick (shorter, asymmetrical) at x=-14, z=37.
    for y in range(8, 16):
        put(-14, y, 37, "dark_oak_log", axis="y")
    put(-14, 8, 36, "spruce_fence", south="true")
    put(-14, 8, 38, "spruce_fence", north="true")
    put(-13, 14, 37, "stripped_dark_oak_log", axis="x")
    put(-12, 14, 37, "stripped_dark_oak_log", axis="x")
    put(-11, 14, 37, "dark_oak_slab", type="top")
    put(-13, 13, 37, "spruce_stairs", facing="west", half="top")
    put(-14, 16, 37, "lantern")
    for y in (13, 12):
        put(-11, y, 37, "chain", axis="y")
    put(-11, 11, 37, "lantern", hanging="true")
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
    # Sea-facing south mouth (z = MAX_Z, x = -12..12) must remain completely open
    # so the wooden hull ribs and six hardware pairs read clearly from the cove.
    for x in range(-12, 13):
        assert (x, 0, MAX_Z) in cells
        assert all((x, y, MAX_Z) not in cells for y in range(1, MAX_Y+1)), f"Blocked sea mouth at {(x, MAX_Z)}"
    # And the entire inner hull view corridor (x = -8..7, z = 34..39) stays open above the stem.
    for x in range(-8, 8):
        for y in range(10, MAX_Y+1):
            assert all((x, y, z) not in cells for z in range(34, MAX_Z+1))
    # Smithing table must be present and reachable from the west rescue aisle.
    assert cells.get((-11, 1, 21), (None,))[0] == "smithing_table"
    assert (-10, 21) in reached and (-11, 20) in reached
    # Every standing or hanging lantern must have a direct vertical support.
    for (x, y, z), (block, props) in cells.items():
        if block == "lantern":
            support = (x, y+1, z) if props.get("hanging") == "true" else (x, y-1, z)
            assert support in cells, f"Unsupported lantern at {(x, y, z)}"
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
    grid = np.full((MAX_Y+1, MAX_Z-MIN_Z+1, 29), -1, dtype=int)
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
