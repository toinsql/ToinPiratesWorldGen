"""Extract the inspected WDA fishing hut into the private postal quay library."""

import argparse
import gzip
import io
from pathlib import Path
from zipfile import ZipFile

import nbtlib


SOURCE = "data/dungeons_arise/structure/fishing_hut/fishing_hut_main.nbt"


def extract(jar, output):
    with ZipFile(jar) as archive:
        with gzip.GzipFile(fileobj=io.BytesIO(archive.read(SOURCE))) as stream:
            source = nbtlib.File.parse(stream)
    if list(source["size"]) != [21, 14, 17]:
        raise ValueError("Unexpected postal quay dimensions")
    palette = source["palette"]
    kept = []
    for cell in source["blocks"]:
        state = palette[int(cell["state"])]
        if str(state["Name"]) in {"minecraft:air", "minecraft:jigsaw"}:
            continue
        kept.append(nbtlib.Compound({"pos": cell["pos"], "state": cell["state"]}))
    if len(kept) != 1056:
        raise ValueError("Unexpected postal quay block count")
    template = nbtlib.File({
        "size": source["size"],
        "palette": palette,
        "blocks": nbtlib.List[nbtlib.Compound](kept),
    })
    with output.open("xb") as stream:
        template.save(stream, gzipped=True)


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("jar", type=Path)
    cli.add_argument("--output", type=Path, required=True)
    args = cli.parse_args()
    extract(args.jar, args.output)
