"""Index installed mods without loading their classes. Run with Python 3.11+ in the repository root."""
import hashlib
import io
import json
from pathlib import Path
import re
import tomllib
from zipfile import ZipFile

DEST = Path("docs/smp")
TYPES = ("biome", "structure", "placed_feature", "configured_feature", "structure_set", "recipe",
         "loot_table", "biome_modifier", "template_pool", "dimension")
PATH = re.compile(r"data/([^/]+)/(?:worldgen/|neoforge/)?(" + "|".join(TYPES) + r")/(.+)\.json$")


def index(archive, depth=0):
    meta, resources, children = [], {}, {}
    for path in archive.namelist():
        if path in ("META-INF/neoforge.mods.toml", "META-INF/mods.toml"):
            try:
                meta.extend(tomllib.loads(archive.read(path).decode("utf-8-sig")).get("mods", []))
            except ValueError:
                # Some metadata accepted by the loader is not strict TOML.
                meta.extend({"modId": value} for value in re.findall(r'modId\s*=\s*"([^"]+)"',
                            archive.read(path).decode("utf-8-sig").split("[[dependencies")[0]))
        if match := PATH.fullmatch(path):
            ns, kind, name = match.groups()
            resources.setdefault(kind, set()).add(ns + ":" + name)
        if path.endswith("/lang/en_us.json"):
            try:
                for key in json.loads(archive.read(path)):
                    if re.fullmatch(r"(entity|block|item)\.\w+\.\w+", key):
                        kind, ns, name = key.split(".")
                        resources.setdefault("lang_" + kind, set()).add(ns + ":" + name)
            except ValueError:
                pass
        if depth < 3 and path.startswith("META-INF/jarjar/") and path.endswith(".jar"):
            children[path] = index(ZipFile(io.BytesIO(archive.read(path))), depth + 1)
    meta = list({row['modId']: row for row in meta}.values())
    if not meta and "fabric.mod.json" in archive.namelist():
        data = json.loads(archive.read("fabric.mod.json"))
        meta.append(dict(data, modId=data.get("id")))
    return {"modules": [{k: row.get(k, "") for k in ("modId", "version", "description")} for row in meta],
            "resources": {k: sorted(v) for k, v in sorted(resources.items())}, "embedded": children}


def main():
    rows = []
    out = {}
    for jar in sorted(Path("run/mods").glob("*.jar")):
        with ZipFile(jar) as archive, jar.open("rb") as raw:
            entry = index(archive)
            entry["sha256"] = hashlib.file_digest(raw, "sha256").hexdigest()
        out[jar.name] = entry
        mods, ids = entry["modules"], entry["resources"]
        names = ", ".join(str(m["modId"]) for m in mods)
        desc = " ".join(str(m["description"]) for m in mods)
        desc = " ".join(desc.split()).replace("|", "/")[:180]
        counts = [str(len(ids.get(k, []))) for k in ("biome", "structure", "biome_modifier", "recipe")]
        rows.append(" | ".join([jar.name, names, *counts, desc]))
    if not rows:
        raise SystemExit("run/mods sem JARs")
    dest = DEST / "references/mod-research"
    dest.mkdir(parents=True, exist_ok=True)
    (dest / "inventory.json").write_text(json.dumps(out, indent=2, ensure_ascii=False) + "\n", encoding="utf8")
    (DEST / "MOD_INVENTORY.md").write_text(
        f"# Inventário estático de {len(rows)} JARs\n\n[IDs, módulos internos e SHA-256](references/mod-research/inventory.json)"
        " · [Integração por sistema](MASTER_PLAN.md#13-fase-10--integração-dos-mods-instalados)\n\n"
        "As contagens refletem JSONs de primeiro nível. Traduções são pistas, sem comprovar registro ou compatibilidade."
        " Regenerar com `python tools/smp_inventory.py`.\n\n"
        "JAR | IDs | Biomas | Estruturas | Modificadores | Receitas | Descrição do autor\n"
        "---|---|---|---|---|---|---\n" + "\n".join(rows) + "\n", encoding="utf8")


if __name__ == "__main__":
    main()
