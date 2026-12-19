"""Inspect saved columns uphill of the Royal Island settlement in a disposable run."""
import argparse
import math
import re

import numpy as np

from smp_verify_shire import BASE, sample


def anchorage(model, state, tx, tz):
    """Sample rays from the anchorage camera to the upper facade, using saved blocks."""
    width, _, length = map(int, model["size"])
    face = {}
    for cell in map(int, model["pos"]):
        x = cell % width - width//2
        z = cell//width % length - length//2 - 49
        y = cell//(width*length) + 80
        if y >= 104:
            face[x, y] = max(z, face.get((x, y), -100))
    visible = 0
    for (x, y), z in face.items():
        for step in range(1, 184-z):
            t = step/(184-z)
            block = state(tx+math.floor(.5+x*t), math.floor(71+(y+.5-71)*t), tz+184-step)
            if block is None:
                raise ValueError("Missing chunk between anchorage and keep")
            if block not in ("minecraft:air", "minecraft:cave_air"):
                break
        else:
            visible += 1
    print("Upper facade samples visible from anchorage", visible, "/", len(face))
    return visible


def peat_cover(blocks, tx, tz):
    """Compare the same terrace window across runs, excluding underground peat."""
    bare = ferns = 0
    for cx in range((tx-68)//16, (tx+67)//16+1):
        for cz in range((tz-37)//16, (tz+32)//16+1):
            sections = [blocks(cx, cy, cz) for cy in range(4, 10)]
            if any(s is None for s in sections):
                raise ValueError(f"Missing terrace chunk {cx} {cz}")
            grid = np.stack(sections).reshape(96, 16, 16)
            x = cx*16 + np.arange(16)[None,:] - tx
            z = cz*16 + np.arange(16)[:,None] - tz
            mask = (x>=-68) & (x<68) & (z>=-37) & (z<33)
            top = 95 - np.argmax(grid[::-1] != "minecraft:air", axis=0)
            surface = np.take_along_axis(grid, top[None], axis=0)[0]
            below = np.take_along_axis(grid, np.maximum(top-1, 0)[None], axis=0)[0]
            bare += int(np.sum(mask & (surface == "biomeswevegone:peat")))
            ferns += int(np.sum(mask & (surface == "minecraft:fern") & (below == "biomeswevegone:peat")))
    print("Terrace peat Y64-159, exposed", bare, "under ferns", ferns)


def inspect(run):
    log = (BASE / ("mqdk-client-" + run) / "leve/logs/latest.log").read_text("utf8", errors="replace")
    island = "ilha_real_dominada" if "SMP coastal terrace ilha_real_dominada " in log else "ilha_real"
    *_, model, chunk, blocks, state = sample(run, island, "keep")
    tx, tz = map(int, re.search(rf"SMP coastal terrace {island} x=(-?\d+) z=(-?\d+)", log).groups())
    if island == "ilha_real_dominada":
        anchorage(model, state, tx, tz)
        peat_cover(blocks, tx, tz)
    # Detect the roof of a terrain cavity. Exclude foliage, structures and the deep caves.
    natural = ["minecraft:" + block for block in ("stone", "dirt", "grass_block", "granite", "diorite",
                                                  "andesite", "gravel", "deepslate", "podzol")]
    air = ["minecraft:air", "minecraft:cave_air"]
    surveyed = 0
    failures = []
    heights = {}
    for cx in range((tx-110)//16, (tx+110)//16+1):
        for cz in range((tz-155)//16, (tz-30)//16+1):
            if chunk(cx,cz) is None:
                raise ValueError(f"Missing slope chunk {cx} {cz}")
            # Array order is Y, Z, X within a Java chunk section.
            grid = np.stack([blocks(cx,cy,cz) for cy in range(4,10)]).reshape(96,16,16)
            dx = cx*16 + np.arange(16)[None,:] - tx
            dz = cz*16 + np.arange(16)[:,None] - tz
            margin = np.minimum(np.maximum(abs(dx)-50,abs(dz+5)-29),
                                np.maximum(abs(dx)-26,abs(dz+49)-25))
            mask = (margin>0) & (margin<=88) & (abs(dx)<=110) & (dz>=-155) & (dz<=-30)
            surveyed += int(mask.sum())
            void = np.isin(grid,air)
            stone = np.isin(grid,natural)
            tops = 159-np.argmax(stone[::-1],axis=0)
            for z,x in np.argwhere(mask & stone.any(axis=0)):
                heights[cx*16+int(x),cz*16+int(z)] = int(tops[z,x])
            gap = np.zeros((16,16),dtype=int)
            for y in range(96):
                for z,x in np.argwhere(mask & stone[y] & (gap>=5)):
                    failures.append((int(gap[z,x]),cx*16+int(x),64+y,cz*16+int(z)))
                gap = np.where(void[y],gap+1,0)
    print(run, "surveyed", surveyed, "columns, gaps >=5 under terrain", len(failures))
    rises = [abs(h-heights[q]) for (x,z),h in heights.items()
             for q in ((x+1,z),(x,z+1)) if q in heights]
    if rises:
        print("Neighbouring terrain samples",len(rises),"rises >=8",sum(r>=8 for r in rises),"max",max(rises))
    if failures:
        print("Largest gaps (height, x, roof y, z)",sorted(failures,reverse=True)[:5])
        raise SystemExit(1)


if __name__=="__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("run")
    inspect(parser.parse_args().run)
