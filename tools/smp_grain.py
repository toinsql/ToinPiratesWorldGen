"""Individual CTOV plains homes for the private Salmoura library.

No pool activation, entities, inventories or redistribution are implied.
"""
from smp_island_packs import CTOV, read_model
from smp_kingdom import packed, template

ORIGINS = {
    "grain_home_1": "data/ctov/structure/village/plains/house/small_1.nbt",
    "grain_home_2": "data/ctov/structure/village/plains/house/small_2.nbt",
    "grain_home_3": "data/ctov/structure/village/plains/house/small_3.nbt",
}

def models():
    result = {}
    for name, path in ORIGINS.items():
        root = read_model(CTOV, path)
        palette, grid = template(root)
        if root.get("entities"):
            raise ValueError(f"Review entities: {path}")
        result[name] = packed(palette, grid)
    return result

if __name__ == "__main__":
    for name, model in models().items():
        print(name, ORIGINS[name], list(model["size"]), len(model["pos"]))
