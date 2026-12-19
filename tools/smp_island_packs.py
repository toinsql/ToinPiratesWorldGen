"""Private SMP template library. Read archives as data, never enable their generators."""
import argparse
import csv
import gzip
import hashlib
import io
import json
from pathlib import Path
import re
import urllib.request
import zipfile

from smp_structures import ROOT, LIB, scan

PACKS = json.loads(Path(__file__).with_suffix(".lock.json").read_text("utf-8"))
CACHE = ROOT / "build/smp-modrinth"
REPORT = ROOT / "docs/smp/references/mod-research/island-packs.csv"
CTOV = "ct-overhaul-village"


def source(slug):
    spec = PACKS[slug]
    path = CACHE / spec["file"]
    if not path.exists():
        if not spec["url"].startswith("https://cdn.modrinth.com/"):
            raise ValueError("Expected Modrinth CDN")
        request = urllib.request.Request(spec["url"], headers={"User-Agent": "toinsql/PiratesWorldGen/1.0"})
        with urllib.request.urlopen(request, timeout=90) as response:
            data = response.read()
        if hashlib.sha512(data).hexdigest() != spec["sha512"]:
            raise ValueError(f"Download mismatch for {slug}")
        CACHE.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
    if hashlib.sha512(path.read_bytes()).hexdigest() != spec["sha512"]:
        raise ValueError(f"Review changed file for {slug}")
    return path


def audit(game):
    # Keep raw NBT only, outside all pack discovery paths. Index legacy and optional
    # overlays separately. A resource from another version must never shadow the base.
    target = game / LIB / "ilhas"
    target.mkdir(parents=True, exist_ok=True)
    temp = REPORT.with_suffix(".csv.tmp")
    with temp.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.writer(handle, lineterminator="\n")
        writer.writerow("pack resource x y z records entities block_ids external flags scope".split())
        for slug in PACKS:
            path = source(slug)
            out = target / (slug + ".zip")
            partial = out.with_suffix(".zip.tmp")
            count = base = 0
            with zipfile.ZipFile(path) as archive, zipfile.ZipFile(partial, "w") as library:
                for _, name, *values in scan(path):
                    count += 1
                    valid = re.fullmatch(r"data/[a-z0-9_.-]+/structure/[a-z0-9_./-]+\.nbt", name)
                    flags = values[-1]
                    use = valid and not any(t in flags for t in ("gzip", "review")) and ".." not in name
                    writer.writerow((slug, name, *values, "base" if use else "review"))
                    if use:
                        library.writestr(name, archive.read(name))
                        base += 1
            if not base:
                raise ValueError(f"No base templates for {slug}")
            partial.replace(out)
            print(slug, base, "base /", count, "indexed")
    temp.replace(REPORT)


def read_model(slug, name):
    import nbtlib as nb
    with zipfile.ZipFile(source(slug)) as archive:
        if not name.endswith(".nbt") or "/structure/" not in name:
            raise ValueError("Choose a structure NBT from the catalog")
        data = archive.read(name)
    return nb.File.parse(io.BytesIO(gzip.decompress(data) if data.startswith(b"\x1f\x8b") else data))


def residences(models):
    from smp_kingdom import packed, template
    for name, style in (("ctov_beach", "beach/house/big_1"), ("ctov_plains", "plains/house/big_2")):
        root = read_model(CTOV, "data/ctov/structure/village/" + style + ".nbt")
        ids = {str(p["Name"]) for p in root["palette"]}
        if not any(i.endswith("_bed") for i in ids) or any(not i.startswith("minecraft:") for i in ids):
            raise ValueError(f"Review residence {style}")
        models[name] = packed(*template(root))


def main():
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("--game", type=Path, default=ROOT / "run")
    cli.add_argument("--audit", action="store_true")
    cli.add_argument("--residences", action="store_true", help="Add CTOV to an existing private kingdom library")
    cli.add_argument("--find", help="Filter catalog by literal path or pack, e.g. mountain_alpine")
    args = cli.parse_args()
    if args.audit:
        audit(args.game)
    if args.residences:
        import nbtlib as nb
        path = args.game / LIB / "reino.nbt"
        models = nb.load(path)
        residences(models)
        temp = path.with_suffix(".nbt.tmp")
        models.save(temp, gzipped=True)
        if set(nb.load(temp)) != set(models):
            raise ValueError("Incomplete library")
        temp.replace(path)
        print(path, len(models), "templates")
    if args.find:
        with REPORT.open(encoding="utf-8") as handle:
            for row in csv.DictReader(handle):
                if args.find.lower() in (row["pack"] + "/" + row["resource"]).lower():
                    print(row["pack"], row["resource"], "x".join(row[k] for k in "xyz"),
                          row["scope"], row["flags"], row["external"])


if __name__ == "__main__":
    main()
