"""Prepare four fairground discoveries in a private Salmoura structure snapshot."""

import argparse
import gzip
import hashlib
import io
from pathlib import Path
import zipfile

import nbtlib as nb

from smp_kingdom import packed, template

MODELS = {
    "palhacos_bilheteria": ("stall/red_stall.nbt",
                            "d90a66afd15b1565cfb5fdacdfcc70e8656f2d9c8b2a734462b4a38072b34fe6"),
    "palhacos_mascara": ("other_decoration/nether_devil.nbt",
                        "4b851a967cb7745bd5541582c38b96a59f8d8b5f11d080c79565551a9516f7eb"),
    "palhacos_lampeiro": ("other_decoration/lamp_chest.nbt",
                          "ee554dffb5306cf415150ad4c9487becc6dcd5a1084741fb16ff2be853013ae7"),
    "palhacos_cogumelo": ("other_decoration/mushroom_statue.nbt",
                          "626cb01011793d49fd606d5ac52746087dc105ac15b859004cd72369a69fa1fe"),
}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("mods", type=Path)
    parser.add_argument("base", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    archive = nb.load(args.base)
    with zipfile.ZipFile(args.mods / "MoogsVoyagerStructures-universal-1.21-5.2.1.jar") as mod:
        for name, (path, digest) in MODELS.items():
            raw = mod.read(f"data/mvs/structure/1_21_0/{path}")
            payload = gzip.decompress(raw)
            if digest not in (hashlib.sha256(raw).hexdigest(), hashlib.sha256(payload).hexdigest()):
                raise ValueError(f"Review changed source for {name}")
            model = nb.File.parse(io.BytesIO(payload))
            width, _, depth = map(int,model["size"])
            if max(width,depth) > 14:
                raise ValueError(f"Unexpected footprint for {name}")
            palette, grid = template(model)
            if any(not str(block["Name"]).startswith("minecraft:") for block in palette):
                raise ValueError(f"Unexpected modded block for {name}")
            archive[name] = packed(palette, grid)
            if not len(archive[name]["pos"]):
                raise ValueError(f"Empty structure for {name}")
            print(name, tuple(map(int,model["size"])), len(archive[name]["pos"]))
    temporary = args.output.with_suffix(".nbt.tmp")
    archive.save(temporary, gzipped=True)
    temporary.replace(args.output)


if __name__ == "__main__":
    main()
