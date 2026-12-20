"""Prepare two private CTOV village decorations. Do not enable the source pack."""
import argparse
from pathlib import Path

import nbtlib as nbt
import smp_island_packs as packs


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=Path(
        "run/config/tpirateswg/smp-structures/ilha_tropical_cais.nbt"))
    parser.add_argument("--cache", type=Path, default=packs.CACHE)
    args = parser.parse_args()
    out = args.output
    packs.CACHE = args.cache
    result = nbt.Compound()
    for name, path in {
        "pier": "village/swamp/deco/pier",
        "boat": "village/beach/deco/boat",
    }.items():
        source = packs.read_model(packs.CTOV, f"data/ctov/structure/{path}.nbt")
        if source.get("entities"):
            raise ValueError(f"Unexpected entities in {path}")
        palette = source["palette"]
        model = nbt.Compound({"size": source["size"], "palette": palette})
        model["blocks"] = nbt.List[nbt.Compound](
            nbt.Compound({"pos": cell["pos"], "state": cell["state"]})
            for cell in source["blocks"]
            if str(palette[int(cell["state"])]["Name"])
            not in {"minecraft:air", "minecraft:jigsaw", "minecraft:structure_void"}
        )
        result[name] = model
        print(name, list(map(int, model["size"])), len(model["blocks"]))
    out.parent.mkdir(parents=True, exist_ok=True)
    nbt.File(result).save(out, gzipped=True)


if __name__ == "__main__":
    main()
