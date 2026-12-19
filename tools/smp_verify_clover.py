"""Compare giant clovers with the exact library saved by the disposable client."""
import argparse
from collections import Counter
import json
import re

from smp_verify_shire import BASE, np, sample


def references(folder, names, lib, chunk, state, x, z):
    """Check the rotated voxels in completed chunks, including hanging lights."""
    log = (folder / "leve/logs/latest.log").read_text("utf8", errors="replace")
    sites = re.findall(r"SMP clover (\w+) (-?\d+) (\d+) (-?\d+) turn=([0-3])", log)
    matched, partial, errors = Counter(), Counter(), Counter()
    positions = set()
    for key, sx, sy, sz, turn in sites:
        a, b, c, turn = map(int, (sx, sy, sz, turn))
        if max(abs(a-x), abs(c-z)) > 180:
            continue
        if key not in names or (a,c) in positions:
            errors[key, "unexpected tree"] += 1
            continue
        positions.add((a,c))
        model = lib[key]
        w,h,d = map(int, model["size"])
        assert w == d and w % 2 == 1
        palette = [str(s["Name"]) for s in model["palette"]]
        diff = Counter()
        for n, i in zip(model["pos"], model["states"], strict=True):
            n = int(n)
            u, v, y = n%w-w//2, n//w%d-d//2, b+n//(w*d)
            for _ in range(turn):
                u, v = -v, u
            actual = state(a+u, y, c+v)
            if actual is None:
                partial[key] += 1
                break
            if actual != palette[i]:
                diff[key, palette[i], actual] += 1
            if y == b:
                for below in range(y-1, y-5, -1):
                    soil = state(a+u,below,c+v)
                    if soil != "minecraft:oak_wood":
                        if soil in (None, "minecraft:air", "minecraft:water", "minecraft:cave_air"):
                            diff[key, "unsupported root", soil] += 1
                        break
                else:
                    diff[key, "root too deep"] += 1
        else:
            if diff:
                errors.update(diff)
            else:
                matched[key] += 1
    print("Complete",dict(matched),"partial",dict(partial),"mismatches",errors)
    missing = [key for key in [*names, "copa"] if not any(
        (folder/"leve/screenshots").glob(f"*-bioma_clover_plains-{key}.png"))]
    print("Missing photos", missing)
    return not errors and not missing and all(matched[key] for key in names)


def inspect(run):
    key = "bioma_clover_plains"
    x, z, lib, _, chunk, blocks, state = sample(run, key, "clover_6")
    folder = BASE / ("mqdk-client-" + run)
    profiles = json.loads((folder / "salmoura.json").read_text("utf8"))
    names = next(p["habitat"]["canopy"] for p in profiles if p["id"] == key)
    if "clover_standard" in names:
        return references(folder, names, lib, chunk, state, x, z)
    bamboo = "minecraft:bamboo_block"
    stems = set()
    complete = 0
    for cx in range(x // 16 - 10, x // 16 + 11):
        for cz in range(z // 16 - 10, z // 16 + 11):
            sections = chunk(cx, cz)
            if sections is None:
                continue
            complete += 1
            for cy, section in sections.items():
                if any(entry["Name"] == bamboo for entry in section["palette"]):
                    for n in np.flatnonzero(blocks(cx, cy, cz) == bamboo):
                        stems.add((cx*16 + int(n)%16, cy*16 + int(n)//256, cz*16 + int(n)//16%16))
    counts = Counter()
    errors = []
    for a, b, c in sorted(stems):
        if any(state(*pos) == bamboo for pos in ((a-1,b,c), (a,b-1,c), (a,b,c-1))):
            continue
        height = 1
        while state(a,b+height,c) == bamboo:
            height += 1
        name = f"clover_{height+1}"
        if name not in names:
            errors.append((a,b,c,height))
            continue
        model = lib[name]
        w, _, d = map(int, model["size"])
        palette = [str(row["Name"]) for row in model["palette"]]
        cells = [(int(n)%w, int(n)//(w*d), int(n)//w%d, palette[i])
                 for n, i in zip(model["pos"], model["states"])]
        roots = [(u,v) for u,y,v,s in cells if y == 0 and s == bamboo]
        left, north = a-min(u for u,v in roots), c-min(v for u,v in roots)
        actual = [(state(left+u,b+y,north+v), s) for u,y,v,s in cells]
        if any(t is None for t,s in actual):
            counts["partial"] += 1
        elif any(t != s for t,s in actual):
            errors.append((a,b,c,name,sum(t != s for t,s in actual)))
        else:
            counts[name] += 1
    print(run, "full chunks", complete, "models", dict(counts), "errors", len(errors), errors[:8])
    return not errors and all(counts[n] for n in names)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("run")
    if not inspect(parser.parse_args().run):
        raise SystemExit("Incomplete clover evidence")
