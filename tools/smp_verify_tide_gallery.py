"""Look for a continuous boat-sized route behind the waterfall in a saved QA world."""
import re
import sys
from collections import deque

from smp_verify_shire import BASE, sample


def crossing(state, cx, cz):
    # A 3x3 square of water with room for hull and rider. Require passage
    # behind the rock spur so a detour around the seaward side cannot pass.
    open_water = set()
    for x in range(-121, -71):
        for z in range(-6, 44):
            if state(cx+x, 62, cz+z) == "minecraft:water" and all(
                state(cx+x, y, cz+z) in ("minecraft:air", "minecraft:cave_air")
                for y in (63, 64, 65)
            ):
                open_water.add((x, z))
    centers = {(x, z) for x, z in open_water if all(
        (x+i, z+j) in open_water for i in (-1, 0, 1) for j in (-1, 0, 1)
    ) and not (-100 <= x <= -96 and z > 11)}
    start, end = (-112, 40), (-82, 30)
    if start not in centers or end not in centers:
        raise ValueError("Arch or waterfall mouth obstructed")
    queue = deque([start])
    prev = {start: None}
    while queue:
        x, z = queue.popleft()
        if (x, z) == end:
            path = []
            point = end
            while point is not None:
                path.append(point)
                point = prev[point]
            return path[::-1]
        for point in ((x+1, z), (x-1, z), (x, z+1), (x, z-1)):
            if point in centers and point not in prev:
                prev[point] = (x, z)
                queue.append(point)
    raise ValueError("No connected channel behind the waterfall")


if __name__ == "__main__":
    run = sys.argv[1]
    *_, state = sample(run, "ilha_das_mares", "tide_grotto")
    log = (BASE / ("mqdk-client-" + run) / "leve/logs/latest.log").read_text("utf8")
    center = re.search(r"SMP coastal terrace ilha_das_mares x=(-?\d+) z=(-?\d+)", log)
    if not center:
        raise ValueError("Missing coastal terrace coordinates")
    route = crossing(state, *map(int, center.groups()))
    print(run, "water Y62, clearance Y63..65, width 3, steps", len(route)-1, route)
