"""Private, per-piece extraction for the cherry hillside. Never load pools or entity NBT."""
import gzip
import hashlib
import io
import json
import zipfile

import nbtlib as nb

from smp_kingdom import ROOT, packed, state, template

JAR = "t_and_t-fabric-neoforge-1.13.11.jar"
BASE = "data/kaisyn/structure/village/flower_forest_japanese/"
PIECES = {
    "sakura_gate": "flower_forest_gate_2",
    "sakura_lamp": "flower_forest_lamp_1",
    "sakura_road": "streets/straight_04",
    "sakura_maps": "houses/flower_forest_cartographer_1",
    "sakura_library": "houses/flower_forest_library_1",
    "sakura_family": "houses/flower_forest_medium_house_1",
    "sakura_beekeeper": "houses/flower_forest_small_house_3",
    "sakura_gardener": "houses/flower_forest_small_house_4",
}


def models():
    inventory = json.loads((ROOT / "docs/smp/references/mod-research/inventory.json").read_text("utf8"))
    jar = ROOT / "run/mods" / JAR
    with jar.open("rb") as stream:
        if hashlib.file_digest(stream, "sha256").hexdigest() != inventory[JAR]["sha256"]:
            raise ValueError("Review changed Japanese village templates")
    result = {}
    with zipfile.ZipFile(jar) as archive:
        for key, path in PIECES.items():
            root = nb.File.parse(io.BytesIO(gzip.decompress(archive.read(BASE + path + ".nbt"))))
            if root.get("entities"):
                raise ValueError(path)
            palette, grid = template(root)
            for block in root["blocks"]:
                if palette[block["state"]]["Name"] != "minecraft:jigsaw":
                    continue
                x, y, z = map(int, block["pos"])
                final = str(block["nbt"]["final_state"])
                name, _, props = final.removeprefix("minecraft:").partition("[")
                if name in {"structure_void", "grass_block", "dirt"}:
                    grid[y,z,x] = -1
                    continue
                if name not in {"spruce_stairs", "cobblestone_stairs", "birch_planks",
                                "spruce_planks", "cobbled_deepslate"}:
                    raise ValueError(final)
                properties = dict(pair.split("=") for pair in props.rstrip("]").split(",") if pair)
                grid[y,z,x] = len(palette)
                palette.append(state(name, properties))
            if key == "sakura_gate":
                for entry in palette:
                    if entry["Name"] in {"minecraft:stripped_spruce_log", "minecraft:stripped_spruce_wood"}:
                        entry["Name"] = nb.String(entry["Name"].replace("spruce", "mangrove"))
            if key == "sakura_road":
                grid = grid[:1,:,9:12]
                if any(i < 0 or palette[int(i)]["Name"] != "minecraft:cobblestone" for i in grid.flat):
                    raise ValueError("Check the stone walk")
            if key == "sakura_lamp":
                grid = grid[1:]
            result[key] = packed(palette, grid)
    return result
