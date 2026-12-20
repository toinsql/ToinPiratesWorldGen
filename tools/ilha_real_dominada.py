"""Add the inspected Flash outposts to an explicit private Salmoura snapshot."""

import argparse
import gzip
import hashlib
import io
from pathlib import Path
import zipfile

import nbtlib as nb

from smp_kingdom import packed, template

MVS = "MoogsVoyagerStructures-universal-1.21-5.2.1.jar"
DUNGEONS = "dungeons-and-taverns-v4.4.4.jar"
MVS_ROOT = "data/mvs/structure/1_21_0"
MODELS = {
    "dominada_vigia": (MVS, f"{MVS_ROOT}/small_pillager_tower.nbt",
                      "71f47b2ad19524a960415ad53e695df54ab973c2bc226f0b88c299408e63c5d7",
                      (13, 27, 13)),
    "dominada_forja": (DUNGEONS, "data/nova_structures/structure/remnant/ruin_smith.nbt",
                      "7b24b1529ef10526f96df03605723da4b7e26a559cefeb435f64fdd6c46beea2",
                      (13, 15, 14)),
    "dominada_acampamento": (MVS, f"{MVS_ROOT}/other_decoration/small_horse_campsite.nbt",
                            "dc2a488bc3e17698cddac71ab599bd8b85e5740cd1447485d3979dfdbb1dfecc",
                            (9, 3, 6)),
    "dominada_memorial": (MVS, f"{MVS_ROOT}/ruins/statue_ruins.nbt",
                         "9f70e7be98324c6f8e018262a6775d93bd0f24efd775cc6a964a507270b17eb0",
                         (9, 7, 9)),
}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("mods", type=Path)
    parser.add_argument("base", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    archive = nb.load(args.base)
    for name, (jar, path, digest, size) in MODELS.items():
        with zipfile.ZipFile(args.mods / jar) as mod:
            raw = mod.read(path)
        payload = gzip.decompress(raw)
        if digest not in (hashlib.sha256(raw).hexdigest(), hashlib.sha256(payload).hexdigest()):
            raise ValueError(f"Review changed source for {name}")
        model = nb.File.parse(io.BytesIO(payload))
        if tuple(map(int, model["size"])) != size:
            raise ValueError(f"Unexpected geometry for {name}")
        palette, grid = template(model)
        if any(not str(block["Name"]).startswith("minecraft:") for block in palette):
            raise ValueError(f"Unexpected modded block for {name}")
        archive[name] = packed(palette, grid)
        if not len(archive[name]["pos"]):
            raise ValueError(f"Empty structure for {name}")
        print(name, size, len(archive[name]["pos"]))
    scratch = args.output.with_suffix(".nbt.tmp")
    archive.save(scratch, gzipped=True)
    scratch.replace(args.output)


if __name__ == "__main__":
    main()
