"""Index island references from local biome JSON. Does not install or copy mods."""
import hashlib
import json
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RESEARCH = ROOT / "docs/smp/references/mod-research"
DATA = ROOT / "src/main/resources/data/tpirateswg/worldgen/world_preset/smp.json"
MODS = ("BiomesOPlenty-", "regions-unexplored-", "Oh-The-Biomes-Weve-Gone-", "Luminous Overworld ")
KINDS = ("biome", "placed_feature", "configured_feature")


def read_sources():
    inventory = json.loads((RESEARCH / "inventory.json").read_text("utf-8"))
    records = {kind: {} for kind in KINDS}
    for prefix in MODS:
        name, = (n for n in inventory if n.startswith(prefix))
        jar = ROOT / "run/mods" / name
        with jar.open("rb") as stream:
            if hashlib.file_digest(stream, "sha256").hexdigest() != inventory[name]["sha256"].lower():
                raise ValueError(f"Changed source {name}")
        with zipfile.ZipFile(jar) as z:
            for filename in z.namelist():
                parts = filename.split("/", 4)
                if len(parts) != 5 or parts[0] != "data" or parts[2] != "worldgen":
                    continue
                _, namespace, _, kind, path = parts
                if kind in records and path.endswith(".json"):
                    records[kind][namespace + ":" + path[:-5]] = json.loads(z.read(filename))
    return records


def plants(records, features):
    # Follow references through selectors and patches without confusing the
    # configured and placed entries that frequently share the same name.
    seen, blocks = set(), set()

    def visit(node):
        if isinstance(node, list):
            for child in node:
                visit(child)
        elif isinstance(node, dict):
            if "Name" in node:
                blocks.add(node["Name"])
            for key, value in node.items():
                if key not in ("type", "Name", "predicate", "predicates"):
                    visit(value)
        elif isinstance(node, str) and ":" in node and node not in seen:
            seen.add(node)
            for kind in KINDS[1:]:
                if node in records[kind]:
                    visit(records[kind][node])

    visit(features)
    return sorted(blocks)


def main():
    records = read_sources()
    catalog = json.loads(DATA.read_text("utf-8"))["dimensions"]["minecraft:overworld"]["generator"]["biome_source"]["smp"]["catalog"]
    result = {}
    for name, biome in sorted(records["biome"].items()):
        steps = biome.get("features", [])
        foliage = steps[9] if len(steps) > 9 else []
        result[name] = {
            "islands": [d["id"] for d in catalog if d["preferred"] == name],
            "vegetation": foliage,
            "block_hints": plants(records, foliage),
            "spawns": {kind: [[s["type"], s["weight"], s["minCount"], s["maxCount"]] for s in entries]
                       for kind, entries in biome.get("spawners", {}).items() if entries},
        }
    missing = {d["preferred"] for d in catalog if d["preferred"].split(":")[0] in
               ("biomesoplenty", "regions_unexplored", "biomeswevegone", "luminousworld") and d["preferred"] not in result}
    if missing:
        raise ValueError(f"Missing biome references: {sorted(missing)}")
    print(len(result), "biomes,", sum(len(r["islands"]) for r in result.values()), "island references")
    target = RESEARCH / "biome-ecology.json"
    target.write_text("{\n" + ",\n".join("  " + json.dumps(k) + ": " + json.dumps(v)
                                          for k, v in result.items()) + "\n}\n", encoding="utf-8")


if __name__ == "__main__":
    main()
