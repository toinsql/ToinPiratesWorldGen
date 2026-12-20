"""Verify the saved rail circuit and wheel access in the disposable park."""
import re
import sys
from smp_verify_clearings import BASE, sample, saved_entry


def circuit():
    return ([(x, -7) for x in range(16, -17, -1)] +
            [(-16, z) for z in range(-8, -16, -1)] +
            [(x, -15) for x in range(-15, 17)] +
            [(16, z) for z in range(-14, -7)])


def verify(run):
    _, _, _, _, chunk, _, state = sample(run, "ilha_do_parque", "tent")
    log = (BASE / ("mqdk-client-" + run) / "leve/logs/latest.log").read_text("utf8", errors="replace")
    centers = re.findall(r"SMP park rides x=(-?\d+) y=(\d+) z=(-?\d+)", log)
    if len(centers) != 1:
        raise ValueError(("Expected one park", centers))
    ox, oy, oz = map(int, centers[0])
    track = circuit()
    issues, heights, shapes = [], [], []
    powered = 0
    for u, v in track:
        x, z = ox + u, oz + v
        rails = [y for y in range(oy + 1, oy + 33)
                 if state(x, y, z) in ("minecraft:rail", "minecraft:powered_rail")]
        if len(rails) != 1:
            raise ValueError(("Expected one rail", x, z, rails))
        y = rails[0]
        heights.append(y - oy)
        tag = saved_entry(chunk(x // 16, z // 16)[y // 16], x, y, z)
        props = tag["Properties"]
        shapes.append(str(props["shape"]))
        if tag["Name"] == "minecraft:powered_rail":
            powered += 1
            if props.get("powered") != "true":
                issues.append(("no power", x, y, z))
        if any(state(x, y + h, z) != "minecraft:air" for h in (1, 2)):
            issues.append(("blocked", x, y, z))
    for i, (x, z) in enumerate(track):
        for j in (i - 1, (i + 1) % len(track)):
            u, v = track[j]
            axis = "east_west" if u != x else "north_south"
            direction = {(1,0):"east", (-1,0):"west", (0,1):"south", (0,-1):"north"}[u-x,v-z]
            shape = shapes[i]
            dy = heights[j] - heights[i]
            valid = abs(dy) <= 1 and (shape == axis or direction in shape.split("_"))
            if shape.startswith("ascending_"):
                valid = (shape.split("_")[1] in axis.split("_") and
                         (dy == 1 if shape == "ascending_" + direction else dy in (-1, 0)))
            elif dy > 0:
                valid = False
            if not valid:
                issues.append(("slope or shape", x, z, direction, dy, shape))
    for x, y, z in [(12,0,-7), (0,9,-7), (-16,27,-11), (0,16,-15), (16,3,-11)]:
        if state(ox+x, oy+y, oz+z) != "minecraft:redstone_block":
            issues.append(("gate", x,y,z))
    for x,y,z,block in [(0,-1,-3,"gold_block"), (0,1,0,"spruce_stairs"),
                        (0,2,-1,"spruce_stairs"), (0,16,-2,"shroomlight")]:
        if state(ox+x, oy+y, oz+z) != "minecraft:" + block:
            issues.append(("wheel", x,y,z,block))
    print("Rails", len(track), "powered", powered, "highest", max(heights), "issues", issues)
    if issues or max(heights) != 32 or powered != 71:
        raise ValueError("Incomplete park circuit")


if __name__ == "__main__":
    verify(sys.argv[1])
