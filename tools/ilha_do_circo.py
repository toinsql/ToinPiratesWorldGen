"""Prepare the author's local circus tent without shipping its source blocks."""
import argparse
from collections import deque
import math
from pathlib import Path

import nbtlib as nb


def verify_access(blocks, width, length):
    """Check access to the course from the exterior and leave every gate clear."""
    center = (width // 2, length // 2)
    decorative = {"minecraft:brown_carpet", "minecraft:stone_button"}

    def open_column(p):
        x, z = p
        return all(blocks.get((x, y, z), "") in decorative | {""} for y in (1, 2))

    frontier = deque([center])
    visited = {center}
    while frontier:
        x, z = frontier.popleft()
        for pt in ((x + 1, z), (x - 1, z), (x, z + 1), (x, z - 1)):
            if 0 <= pt[0] < width and 0 <= pt[1] < length and pt not in visited and open_column(pt):
                visited.add(pt)
                frontier.append(pt)
    sides = sum(any(condition(x, z) for x, z in visited) for condition in (
        lambda x, z: x == 0, lambda x, z: x == width - 1,
        lambda x, z: z == 0, lambda x, z: z == length - 1,
    ))
    if sides < 2:
        raise ValueError("The pavilion needs at least two entries to the course")
    for gate in range(16):
        a = gate * math.pi / 8
        x = center[0] + math.floor(6 * math.cos(a) + .5)
        z = center[1] + math.floor(6 * math.sin(a) + .5)
        top = 5  # Maximum marker height after any quarter turn.
        if any((x, y, z) in blocks for y in range(1, top + 3)):
            raise ValueError(f"Circus track is blocked at gate {gate}")
    return sides


def prepare(source, destination):
    raw = nb.load(source)
    width, height, length = map(int, raw["size"])
    if (width, height, length) != (75, 32, 78):
        raise ValueError(f"Unexpected tent footprint {(width, height, length)}")
    length += 1  # Keep the pivot on the same block for all four rotations.
    aliases = {"minecraft:iron_chain": "minecraft:chain"}
    presentation = {"minecraft:short_grass", "minecraft:poppy", "minecraft:dandelion"}
    palette = []
    for state in raw["palette"]:
        name = str(state["Name"])
        if not name.startswith("minecraft:"):
            raise ValueError(f"Unexpected dependency {name}")
        entry = nb.Compound({"Name": nb.String(aliases.get(name, name))})
        if "Properties" in state:
            entry["Properties"] = state["Properties"]
        palette.append(entry)
    positions, states, blocks = [], [], {}
    for entry in raw["blocks"]:
        x, y, z = map(int, entry["pos"])
        state = int(entry["state"])
        name = str(palette[state]["Name"])
        if y == 0 or y == 1 and name in presentation:
            continue
        if not (0 <= x < width and 0 <= y < height and 0 <= z < length) or (x, y, z) in blocks:
            raise ValueError(f"Invalid or duplicate position {(x, y, z)}")
        blocks[x, y, z] = name
        positions.append(x + width * (z + length * y))
        states.append(state)
    sides = verify_access(blocks, width, length)
    model = nb.Compound({
        "size": nb.IntArray([width, height, length]),
        "palette": nb.List[nb.Compound](palette),
        "pos": nb.IntArray(positions),
        "states": nb.IntArray(states),
    })
    destination.parent.mkdir(parents=True, exist_ok=True)
    temp = destination.with_suffix(".tmp")
    nb.File({"ilha_do_circo_pavilhao": model}).save(temp, gzipped=True)
    temp.replace(destination)
    print(f"{len(positions)} blocks, {sides} accessible sides, 16 clear gates")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path)
    parser.add_argument("destination", type=Path)
    args = parser.parse_args()
    prepare(args.source, args.destination)
