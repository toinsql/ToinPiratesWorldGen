"""Measure actual paving continuity and lamp supports outside the nine route buildings."""
import re
import sys
from collections import Counter
import numpy as np

from smp_verify_shire import BASE, sample


def survey(run, island):
    prefix = {"ilha_dos_correios": "mail", "ilha_dos_moinhos": "grain"}[island]
    _, _, models, _, chunk, blocks, state = sample(run, island, prefix + ("_tower" if prefix == "mail" else "_mill"))
    text = (BASE / ("mqdk-client-" + run) / "leve/logs/latest.log").read_text("utf8", errors="replace")
    sites = re.findall(rf"SMP route {island} (\w+) x=(-?\d+) y=(\d+) z=(-?\d+) turn=([0-3])", text)
    if len(sites) != 9:
        raise ValueError(sites)
    plots, heights = set(), []
    for name, x, y, z, turn in sites:
        w, _, d = map(int, models[name]["size"])
        if int(turn) % 2:
            w, d = d, w
        heights.append(int(y))
        plots.update((int(x)-w//2+i, int(z)-d//2+j) for i in range(w) for j in range(d))
    xs, zs = zip(*plots)
    road = "minecraft:polished_andesite" if prefix == "mail" else "minecraft:dirt_path"
    post = "biomeswevegone:" + ("white_dacite_brick_wall" if prefix == "mail" else "rocky_stone_wall")
    paving, lamps, missing = set(), set(), set()
    for cx in range((min(xs)-6)//16, (max(xs)+6)//16+1):
        for cz in range((min(zs)-6)//16, (max(zs)+6)//16+1):
            sections = chunk(cx, cz)
            if sections is None:
                missing.add((cx, cz))
                continue
            for cy, section in sections.items():
                if not any(str(b["Name"]) in (road, post) for b in section["palette"]):
                    continue
                arr = blocks(cx, cy, cz)
                for n in np.flatnonzero((arr == road) | (arr == post)):
                    x, y, z = cx*16+int(n)%16, cy*16+int(n)//256, cz*16+int(n)//16%16
                    if (x, z) in plots or not min(heights)-8 <= y <= max(heights)+8:
                        continue
                    if arr[n] == road:
                        paving.add((x, y, z))
                    elif state(x, y-1, z) != post:
                        lamps.add((x, y, z))
    supports = Counter(state(x, y-1, z) for x, y, z in lamps)
    print(island, "missing chunks", len(missing), "lamp bases", len(lamps), supports)
    print(road, len(paving), "visible paving cells excluding bare dirt")
    groups = []
    while paving:
        queue = [paving.pop()]
        for x, y, z in queue:
            for dx, dz in [(1,0), (-1,0), (0,1), (0,-1)]:
                for dy in [-1, 0, 1]:
                    q = x+dx, y+dy, z+dz
                    if q in paving:
                        paving.remove(q)
                        queue.append(q)
        groups.append(len(queue))
    print("Paving components", len(groups), "largest", sorted(groups, reverse=True)[:10])
    if not groups or not lamps or supports["minecraft:air"] or supports["minecraft:water"] or missing:
        raise ValueError("Incomplete lane evidence")


if __name__ == "__main__":
    survey(*sys.argv[1:])
