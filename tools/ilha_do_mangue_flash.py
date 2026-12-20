"""Extract reviewed Flash structures, with block states only, from the local modpack."""
import argparse
import gzip
import hashlib
import io
import json
import zipfile
from pathlib import Path

import nbtlib as nb
import numpy as np

from smp_kingdom import packed, template


PROFILES = ("ilha_do_mangue", "ilha_do_circo", "baratie", "ilha_das_mulheres")
SOIL = {"dirt", "grass_block", "dirt_path", "coarse_dirt", "podzol", "gravel", "sand", "mud", "packed_mud"}
VEGETATION = {"vine", "water", "short_grass", "tall_grass", "muddy_mangrove_roots",
              "mangrove_roots", "hanging_roots", "sea_pickle", "moss_carpet"}


def extract(row, mods):
    with zipfile.ZipFile(mods / row["jar"]) as archive:
        raw = archive.read(row["path"])
    if hashlib.sha256(raw).hexdigest() != row["sha256"]:
        raise ValueError(f"Source changed since the visual review: {row['path']}")
    root = nb.File.parse(io.BytesIO(gzip.decompress(raw)))
    palette, grid = template(root)
    # Detach the demonstration substrate and natural plants while retaining
    # actual decks, furniture, potted flowers and the built structure.
    for index, state in enumerate(palette):
        name = str(state["Name"]).removeprefix("minecraft:")
        if str(state["Name"]) == "bountiful:bountyboard":
            state["Name"] = nb.String("minecraft:oak_planks")
            if "Properties" in state:
                del state["Properties"]
            continue
        if name in VEGETATION or name.endswith(("_leaves", "_sapling")):
            grid[grid == index] = -1
        elif name in SOIL:
            base = grid[:2]
            base[base == index] = -1
    data = packed(palette, grid)
    indices = data["pos"]
    if not len(indices):
        raise ValueError(f"No architectural blocks: {row['name']}")
    y, z, x = np.unravel_index(indices, grid.shape)
    bounds = [(int(values.min()), int(values.max()) + 1) for values in (y, z, x)]
    (lo_y, hi_y), (lo_z, hi_z), (lo_x, hi_x) = bounds
    cropped = grid[lo_y:hi_y, lo_z:hi_z, lo_x:hi_x]
    result = packed(palette, cropped)
    if len(result["pos"]) != len(indices):
        raise ValueError(f"Empty or incomplete crop: {row['name']}")
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("profile", choices=PROFILES)
    parser.add_argument("--mods", type=Path, default=Path("run/mods"))
    parser.add_argument("--output", type=Path, default=Path("run/config/tpirateswg/smp-structures"))
    args = parser.parse_args()
    manifest = Path(__file__).with_name(args.profile + "_flash.json")
    rows = json.loads(manifest.read_text(encoding="utf-8"))
    models = nb.File()
    for row in rows:
        name = row["name"]
        if name in models:
            raise ValueError(f"Duplicate Flash model: {name}")
        models[name] = extract(row, args.mods)
        dimensions = " × ".join(map(str, map(int, models[name]["size"])))
        print(f"{name}: {dimensions}, {len(models[name]['pos'])} blocks")
    args.output.mkdir(parents=True, exist_ok=True)
    target = args.output / (args.profile + "_flash.nbt")
    staging = target.with_suffix(".tmp")
    models.save(staging, gzipped=True)
    staging.replace(target)


if __name__ == "__main__":
    main()
