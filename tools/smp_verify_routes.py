"""Compare every non-air cell in a route to the disposable save."""
from collections import Counter
import json
import re
import sys

from smp_verify_clearings import BASE, check_orientation, sample, saved_population


def verify(run, island):
    if not re.fullmatch(r"[a-z0-9_]{8}", run):
        raise ValueError("Expected a disposable run")
    root = BASE / ("mqdk-client-" + run)
    game = root / "leve"
    district = next(d for d in json.loads((root / "salmoura.json").read_text("utf8"))
                    if d["id"] == island and d["layout"] in ("routes","stilts"))
    log = (game / "logs/latest.log").read_text("utf8", errors="replace")
    sites = re.findall(rf"SMP route {re.escape(island)} (\w+) x=(-?\d+) y=(\d+) z=(-?\d+) turn=([0-3])", log)
    required = [district["landmark"], *district["outposts"]]
    if len(set(required)) != len(required) or Counter(s[0] for s in sites) != Counter(required):
        raise ValueError((island, "missing or repeated route", required, sites))
    _, _, lib, _, chunk, _, state = sample(run, island, "picnic" if island == "ilha_da_grecia" else district["landmark"])
    errors = Counter()
    soil = Counter()
    occupied = set()
    for name, sx, sy, sz, rotation in sites:
        cx, cy, cz, turn = map(int, (sx, sy, sz, rotation))
        if name == "ilha_da_grecia_templo":
            cells = {}
            for line in (game / "greek-temple.txt").read_text("utf8").splitlines():
                x, y, z, expected = line.split()
                pos = int(x), int(y), int(z)
                if pos in occupied:
                    raise ValueError((name, "overlap", pos))
                occupied.add(pos)
                cells[pos] = expected
                actual = state(*pos)
                if actual != expected:
                    errors[name, expected, actual] += 1
            bounds = tuple(max(axis) - min(axis) + 1 for axis in zip(*cells))
            if bounds != (25, 18, 35) or "minecraft:fletching_table" not in cells.values():
                raise ValueError((name, bounds, "invalid dimensions or counter"))
            print(name, bounds, "checked", len(cells))
            continue
        if name == "ilha_dos_espadachins_dojo":
            cy -= 2  # SmpModels retains the two foundation layers under the dojo.
        model = lib[name]
        w, h, l = map(int, model["size"])
        checked = oriented = 0
        for raw, index in zip(model["pos"], model["states"], strict=True):
            entry = model["palette"][index]
            expected = str(entry["Name"])
            if expected in ("minecraft:air", "minecraft:cave_air", "minecraft:cobweb"):
                continue
            if expected in ("minecraft:mossy_stone_bricks", "minecraft:cracked_stone_bricks"):
                expected = "minecraft:stone_bricks"
            offset = int(raw)
            x, y, z = offset % w, offset // (w*l), offset // w % l
            width, length = w, l
            for _ in range(turn):
                x, z, width, length = length-1-z, x, length, width
            x, y, z = cx+x-width//2, cy+y, cz+z-length//2
            if (x, y, z) in occupied:
                raise ValueError((name, "overlap", x, y, z))
            occupied.add((x, y, z))
            actual = state(x, y, z)
            checked += 1
            if {actual,expected} == {"minecraft:grass_block","minecraft:dirt"}:
                soil[name,expected,actual] += 1
                print("Soil transition", name, (x,y,z), expected, "->", actual)
                continue
            if actual != expected:
                if errors[name, expected, actual] < 2:
                    print(name, (x, y, z), expected, "->", actual)
                errors[name, expected, actual] += 1
                continue
            oriented += check_orientation(chunk(x//16, z//16)[y//16], x, y, z,
                                          entry.get("Properties", {}), turn, name, errors)
        print(name, cx, cy, cz, "turn", turn, "checked", checked, "oriented", oriented)
    print("Grass/dirt transitions",soil)
    population = saved_population(game, island)
    print("Tagged population", population)
    if not population or errors:
        raise ValueError((island, population, errors))


if __name__ == "__main__":
    verify(*sys.argv[1:])
