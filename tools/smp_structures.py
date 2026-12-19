"""Audit structure libraries. The selected archives are data, never NeoForge mods."""
import argparse
import csv
import gzip
import hashlib
import json
from pathlib import Path
import re
import shutil
import struct
import urllib.request
import zipfile
import zlib

ROOT = Path(__file__).resolve().parents[1]
CACHE = ROOT / "build/smp-candidates"
LOCK = json.loads(Path(__file__).with_suffix(".lock.json").read_text("utf-8"))
ACTIVE = ("epic-structures-villages", "tidal-towns", "medieval-buildings")
LIB = Path("config/tpirateswg/smp-structures")
REPORT = ROOT / "docs/smp/references/mod-research/structures.csv"


def archive(slug):
    spec = LOCK[slug]
    file = CACHE / (slug + ".jar")
    if not file.exists():
        if not spec["url"].startswith("https://cdn.modrinth.com/"):
            raise ValueError("Not a Modrinth CDN file")
        req = urllib.request.Request(spec["url"], headers={"User-Agent": "toinsql/PiratesWorldGen/1.0"})
        with urllib.request.urlopen(req, timeout=90) as response:
            data = response.read()
        if hashlib.sha512(data).hexdigest() != spec["sha512"]:
            raise ValueError(f"Download checksum mismatch for {slug}")
        CACHE.mkdir(parents=True, exist_ok=True)
        file.write_bytes(data)
    if hashlib.sha512(file.read_bytes()).hexdigest() != spec["sha512"]:
        raise ValueError(f"Cache checksum mismatch for {slug}")
    return file


def install(game):
    target = game / LIB
    target.mkdir(parents=True, exist_ok=True)
    for slug in ACTIVE:
        src = archive(slug)
        dest = target / src.name
        if dest.exists():
            if hashlib.sha512(dest.read_bytes()).hexdigest() != LOCK[slug]["sha512"]:
                raise ValueError(f"Existing different file at {dest}")
        else:
            shutil.copyfile(src, dest)
        print(slug, LOCK[slug]["version"], dest)


def list_length(data, key):
    marker = b"\x09\x00" + bytes([len(key)]) + key
    pos = data.find(marker)
    return struct.unpack_from(">i", data, pos+len(marker)+1)[0] if pos >= 0 else -1


def scan(file):
    # Static triage only. Read list headers and palette names without materialising millions
    # of nested block compounds. Runtime strictly decodes the selected templates as NBT.
    with zipfile.ZipFile(file) as jar:
        for name in sorted(jar.namelist()):
            if not re.search(r"/structures?/.*\.nbt$", name):
                continue
            raw = jar.read(name)
            incomplete = False
            try:
                data = gzip.decompress(raw) if raw.startswith(b"\x1f\x8b") else raw
            except EOFError:
                # Some BWG tree pieces have readable NBT but no complete gzip trailer.
                # Record their metadata for inspection only. Never import partial files.
                data = zlib.decompressobj(31).decompress(raw)
                incomplete = True
            except OSError:
                yield (file.stem, name, -1, -1, -1, -1, -1, -1, "", "invalid_gzip")
                continue
            pos = data.find(b"\x09\x00\x04size\x03\x00\x00\x00\x03")
            size = struct.unpack_from(">iii", data, pos+12) if pos >= 0 else (-1,)*3
            ids = set(re.findall(rb"\x08\x00\x04Name..([a-z0-9_.-]+:[a-z0-9_/.-]+)", data, re.S))
            mods = sorted({s.split(b":")[0].decode() for s in ids if not s.startswith(b"minecraft:")})
            flags = [key for key in ("jigsaw", "spawner", "command_block", "structure_block", "lava",
                     "tnt", "portal", "trial_spawner", "vault", "chest", "barrel", "water", "_ore")
                     if any(key.encode() in block for block in ids)]
            if incomplete:
                flags.append("incomplete_gzip")
            if b"LootTable" in data:
                flags.append("loot")
            if not ids or min(size) <= 0:
                flags.append("review")
            yield (file.stem, name, *size, list_length(data, b"blocks"), list_length(data, b"entities"),
                   len(ids), "|".join(mods), "|".join(flags))


def audit():
    count = 0
    with REPORT.open("w", encoding="utf-8", newline="") as handle:
        rows = csv.writer(handle, lineterminator="\n")
        rows.writerow(("archive","resource","x","y","z","records","entities","block_ids","external","flags"))
        for file in [archive(slug) for slug in LOCK] + sorted((ROOT/"run/mods").glob("*.jar")):
            for row in scan(file):
                rows.writerow(row)
                count += 1
    print(count, REPORT)


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("--audit", action="store_true")
    cli.add_argument("--install", type=Path, metavar="GAME_DIRECTORY")
    args = cli.parse_args()
    if args.audit:
        audit()
    if args.install:
        install(args.install)
    if not args.audit and not args.install:
        cli.print_help()
