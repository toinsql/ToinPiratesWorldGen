"""Generate an offline, portable island gallery from SMP QA outputs only."""
from pathlib import Path
import hashlib
import json
import re
import shutil
from tempfile import NamedTemporaryFile

ROOT = Path(__file__).resolve().parents[1]
QA = ROOT / "docs/smp/qa"
OUT = Path("F:/Minecraft/PiratesWorldGen/smp-qa")
KING, BEACH = "reino_central", "quatro_ilhas_dos_naufragos"


def cached_digest(photo, stat, cache):
    # Paths alone are not identities. In particular, partial maps are rewritten
    # during a run, and a file replacement can preserve the modification time.
    stamp = [stat.st_dev, stat.st_ino, stat.st_size, stat.st_mtime_ns, stat.st_ctime_ns]
    key = str(photo)
    entry = cache.get(key)
    if (isinstance(entry, list) and len(entry) == 2 and entry[0] == stamp
            and isinstance(entry[1], str) and re.fullmatch("[0-9a-f]{64}", entry[1])):
        return entry[1]
    with photo.open("rb") as stream:
        digest = hashlib.file_digest(stream, "sha256").hexdigest()
    cache[key] = [stamp, digest]
    return digest


def write_atomic(path, data):
    stream = NamedTemporaryFile(dir=path.parent, delete=False, mode="w", encoding="utf8")
    tmp = Path(stream.name)
    try:
        with stream:
            stream.write(data)
        tmp.replace(path)
    finally:
        tmp.unlink(missing_ok=True)


def build():
    preset = ROOT / "src/main/resources/data/tpirateswg/worldgen/world_preset/smp.json"
    source = json.loads(preset.read_text("utf8"))["dimensions"]["minecraft:overworld"]["generator"]["biome_source"]
    sites = {d["id"]: {key:d[key] for key in ("id","name","sea","preferred","repeatable")} | {"photos":[]}
             for d in source["smp"]["catalog"]}
    from smp_island import review_status
    districts = json.loads((ROOT / "src/main/resources/data/tpirateswg/salmoura.json").read_text("utf8"))
    for key, status in review_status(districts).items():
        if key in sites:
            sites[key]["review"] = status
    folder = OUT / "galeria"
    images = folder / "fotos"
    images.mkdir(exist_ok=True, parents=True)
    seen = set()
    shared_runs = {}
    index = folder / ".photo-digests.json"
    try:
        cache = json.loads(index.read_text("utf8"))
        if not isinstance(cache, dict):
            cache = {}
    except (OSError, ValueError):
        cache = {}

    def add(photo, key, seed, run, title, kind="arquivo"):
        if key not in sites or not photo.is_file():
            return
        stat = photo.stat()
        digest = cached_digest(photo, stat, cache)
        # Identical pictures can document different seeds or QA revisions.
        # Share the PNG on disk, keeping the attribution of each observation.
        observation = (digest, key, seed, run, title)
        if observation in seen:
            return
        seen.add(observation)
        target = images / (digest + photo.suffix.lower())
        if not target.exists():
            shutil.copy2(photo, target)
        label = run.removeprefix("Mapa · ")
        reason = shared_runs.get(label, {}).get(key, "")
        if reason.startswith("PLACEHOLDER"):
            prefix = "PLACEHOLDER" if "teste de terreno" in reason else "PLACEHOLDER REPROVADO"
            title = prefix + " · " + reason.split(" · ")[-1] + " · " + title
            if kind != "mapa" and prefix == "PLACEHOLDER REPROVADO":
                kind = "arquivo"
        sites[key]["photos"].append(dict(src="fotos/"+target.name, seed=seed, run=run, title=title,
                                         kind=kind, time=int(stat.st_mtime)))

    def route(name, fallback=None):
        if name in ("coliseu-volta", "coliseu-assento"):
            return "ilha_do_coliseu"
        if name.startswith(("reino-", "percurso-", "mercado-", "guia-", "smp-3-chegada")):
            return KING
        if name.startswith(("costa-", "smp-", "parcool-")):
            return BEACH
        return fallback

    archive = QA / "screenshots"
    for p in sorted(archive.rglob("*")):
        if p.suffix.lower() in (".png",".jpg",".jpeg",".webp"):
            seed, key, *rest = p.relative_to(archive).parts
            add(p,route(p.stem,key),seed," / ".join(rest[:-1]) or "Arquivo",p.stem)

    groups = list((ROOT/"build").glob("mqdk-client-*")) + list(OUT.glob("*/mqdk-client-*"))
    for group in sorted(groups):
        shots = group/"leve/screenshots"
        if not shots.is_dir():
            continue
        seed, kind = "?", "arquivo"
        log = group/"leve/logs/latest.log"
        if log.exists():
            with log.open(encoding="utf8",errors="replace") as stream:
                for line in stream:
                    if "SMP layout_version=2" in line:
                        kind = "atual"
                    match = re.search(r"Criando mundo novo .*?seed (-?\d+)",line)
                    if match:
                        seed = match[1]
        label = group.name.removeprefix("mqdk-client-")
        snapshot = group/"salmoura.json"
        if snapshot.is_file():
            shared_runs[label] = review_status(json.loads(snapshot.read_text("utf8")))
        for p in sorted(shots.glob("*.png")):
            name = re.sub(r"^qa-\d+-\d+-","",p.stem)
            key, _, view = name.partition("-")
            if key in sites:
                add(p,key,seed,label,view,kind)
            else:
                add(p,route(name),seed,label,name,kind)
        for p in sorted((group/"leve/island-maps").glob("*.png")):
            fields = p.stem.split("@")
            if len(fields) != 5:
                continue
            key, map_seed, x, z, coverage = fields
            if coverage=="partial" and p.with_name(p.name.replace("@partial.png","@full.png")).exists():
                continue
            state = "completo" if coverage == "full" else "parcial"
            details = p.with_suffix(".txt")
            area = ""
            if details.is_file():
                counts = details.read_text("ascii").strip()
                if re.fullmatch(r"[0-9]+/[1-9][0-9]*",counts):
                    area = f" · {counts} chunks"
            add(p,key,map_seed,"Mapa · "+label,
                f"Mapa em jogo {state}{area} · X {x} Z {z} · norte acima · 1 px por bloco","mapa")
    for site in sites.values():
        site["photos"].sort(key=lambda a:(("mapa","atual","arquivo").index(a["kind"]),-a["time"]))
    data = json.dumps(list(sites.values()), ensure_ascii=False, separators=(",",":")).replace("<","\\u003c")
    html = (QA/"ilhas.html").read_text("utf8").replace("/*CATALOG*/[]", data)
    output = folder/"index.html"
    write_atomic(output, html)
    write_atomic(index, json.dumps(cache, separators=(",",":")))
    count = sum(p["kind"]=="mapa" for s in sites.values() for p in s["photos"])
    print(output, len(sites), "perfis,", sum(any(p["kind"]!="mapa" for p in s["photos"]) for s in sites.values()), "com fotos,",count, "mapa," if count==1 else "mapas,",len(seen),"imagens")


if __name__ == "__main__":
    build()
