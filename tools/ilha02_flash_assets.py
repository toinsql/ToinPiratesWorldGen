"""Extract private models from the installed, catalogued 1.21.1 mods for FLASH-2012-02."""
import argparse
import gzip
import hashlib
import io
import json
from pathlib import Path
import zipfile

import nbtlib as nb
from smp_kingdom import packed, template

MVS = "MoogsVoyagerStructures-universal-1.21-5.2.1.jar"
TT = "t_and_t-fabric-neoforge-1.13.11.jar"
CL = "create_ltab-4.1.1.jar"
V = "data/mvs/structure/1_21_0/"
T = "data/kaisyn/structure/village/"
C = "data/create_ltab/structure/pillage/houses/"
PIECES = {
    # Forest observation and mountain shelters
    "maple_camp": (MVS, V+"other_decoration/campsite"),
    "maple_well": (MVS, V+"well/wells/spruce_well"),
    "maple_shrine": (TT, T+"old_growth_taiga_polish/houses/old_growth_taiga_temple_1"),
    "maple_cabin": (TT, T+"old_growth_taiga_polish/houses/old_growth_taiga_small_house_1"),
    "maple_watch": (MVS, V+"ruins/small_ruin"),
    # Linda: monumental weathered stone, gardens and paths
    "linda_castle_ruins": (MVS, V+"ruins/castle_ruins"),
    "linda_tree_monument": (MVS, V+"ruins/tree_monument"),
    "linda_pillars": (MVS, V+"ruins/stone_pillars"),
    "linda_lectern_garden": (MVS, V+"other_decoration/lecturn_garden"),
    "linda_stone_fountain": (MVS, V+"stone_fountain"),
    "linda_ruined_temple": (TT, T+"forest_ruins/houses/forest_temple_1"),
    # Amor: garden pavilions, flowers, quiet retreats
    "amor_park": (TT, T+"flower_forest_japanese/houses/flower_forest_park_1"),
    "amor_garden": (TT, T+"flower_forest_japanese/houses/flower_forest_park_2"),
    "amor_fountain": (CL, C+"plains_fountain_01"),
    "amor_well": (MVS, V+"well/rare_well/rare_well_upper"),
    "amor_cottage": (TT, T+"meadow_swiss/houses/meadow_small_house_1"),
    "amor_rose_garden": (TT, T+"exclusives/iberian/houses/iberian_garden_1"),
    # Campos: farm, storage, livestock and farmhouses
    "campos_wheat_farm": (MVS, V+"other_decoration/wooden_wheat_farm"),
    "campos_horse_camp": (MVS, V+"other_decoration/small_horse_campsite"),
    "campos_farmhouse": (CL, C+"plains_medium_house_1"),
    "campos_shepherd": (TT, T+"meadow_swiss/houses/meadow_shepherd_1"),
    "campos_field": (TT, T+"birch_forest_romanian/houses/birch_forest_small_farm_1"),
    "campos_well": (MVS, V+"well/small_copper_well"),
    # Japan: outlying Japanese houses, mountain temple, torii and workshop
    "japao_temple": (TT, T+"flower_forest_japanese/houses/flower_forest_temple_1"),
    "japao_gate": (TT, T+"flower_forest_japanese/flower_forest_gate_1"),
    "japao_lodge": (TT, T+"flower_forest_japanese/houses/flower_forest_small_house_5"),
    "japao_mason": (TT, T+"flower_forest_japanese/houses/flower_forest_mason_1"),
    "japao_large_house": (TT, T+"flower_forest_japanese/houses/flower_forest_large_house_1"),
    # Seasons: two winter/taiga pieces and one distinct template per other sector
    "estacoes_winter": (TT, T+"snowy_taiga_viking/houses/snowy_taiga_small_house_1"),
    "estacoes_winter_temple": (TT, T+"snowy_taiga_viking/houses/snowy_taiga_temple_1"),
    "estacoes_autumn": (TT, T+"birch_forest_romanian/houses/birch_forest_small_house_1"),
    "estacoes_spring": (TT, T+"flower_forest_japanese/houses/flower_forest_small_house_6"),
    "estacoes_summer": (MVS, V+"other_decoration/fire_camp"),
}


def models(root):
    catalogue = json.loads(Path("F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/catalogo.json").read_text("utf8"))
    indexed = {(r["mod"],r["path"]): r for r in catalogue["rows"]}
    seen = set()
    models = nb.File()
    for key,(jar,path) in PIECES.items():
        path += ".nbt"
        record = indexed[jar,path]
        with zipfile.ZipFile(root/"run/mods"/jar) as archive:
            raw = archive.read(path)
        if hashlib.sha256(gzip.decompress(raw)).hexdigest() != record["sha"] or record["sha"] in seen:
            raise ValueError(f"Hash changed or repeated: {key}")
        seen.add(record["sha"])
        obj = nb.File.parse(io.BytesIO(gzip.decompress(raw)))
        palette, grid = template(obj)
        # The imported pool connectors are excluded by packed; keep only states and geometry.
        model = packed(palette, grid)
        models[key] = model
        print(key, list(map(int,model["size"])), len(model["pos"]), jar, path, record["img"])
    return models


def build(root, output):
    output.parent.mkdir(parents=True,exist_ok=True)
    library=nb.load(output) if output.is_file() else nb.File()
    library.update(models(root))
    library.save(output,gzipped=True)


if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("--root",type=Path,required=True)
    parser.add_argument("--output",type=Path,required=True)
    args=parser.parse_args()
    build(args.root,args.output)
