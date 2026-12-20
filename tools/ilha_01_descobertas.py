"""Extract the individually inspected Flash discoveries from local mod and acervo archives."""
import argparse
import gzip
import io
from contextlib import ExitStack
from pathlib import Path
from zipfile import ZipFile

import nbtlib as nb
from smp_kingdom import packed, state, template

TT = "t_and_t-*"
MVS = "MoogsVoyager*"
NORDIC = "nordic_structures*"
WDA = "DungeonsArise*"
K = "data/kaisyn/structure/"
M = "data/mvs/structure/1_21_0/"
D = "data/dungeons_arise/structure/"
N = "data/nordic_structures/structure/"
S = "data/structory/structure/"
W = "data/explorify/structure/watchtower/"


def village(folder, name):
    return K + "village/" + folder + "/houses/" + name


SOURCES = {
    "ilha_da_musica": {
        "tenda_de_coro": (TT, K + "village/exclusives/wandering_trader_camp/side/trader_tent_blue_1"),
        "fogueira_de_versos": (MVS, M + "other_decoration/fire_camp"),
        "sinos_da_encosta": ("structory.zip", S + "harvest/chapel/bell"),
        "pavilhao_dos_ouvintes": (WDA, D + "merchant_campsite/merchant_campsite_tent_2"),
    },
    "ilha_dos_homens": {
        "vigia_da_baia": (NORDIC, N + "vikingtower"),
        "acampamento_dos_remadores": (NORDIC, N + "vikingtent"),
        "deposito_de_mastros": (MVS, M + "log_pile/spruce_log_pile"),
        "abrigo_de_velas": (TT, K + "outpost/camps/wooded_badlands/side/workshop"),
    },
    "ilha_do_farol": {
        "marco_das_correntes": (MVS, M + "ruins/ruined_beacon"),
        "caravela_perdida": (MVS, M + "small_ship"),
        "vigia_de_pedra": (MVS, M + "houses/diorite_tower"),
        "acampamento_de_salvamento": (TT, K + "outpost/camps/savanna_plateau/side/workshop"),
    },
    "ilha_da_grecia": {
        "colunas_caidas": (MVS, M + "ruins/stone_pillars"),
        "estatua_da_encosta": (MVS, M + "ruins/statue_ruins"),
        "relogio_de_sol": ("structory.zip", S + "outcast_villager/sundial"),
        "casa_de_ceramica": (TT, 'data/kaisyn/structure/village/badlands_pueblo/houses/badlands_mason_1'),
    },
    "ilha_dos_espadachins": {
        "estabulo_dos_viajantes": (TT, village("flower_forest_japanese", "flower_forest_stable_1")),
        "jardim_da_concentracao": (TT, village("flower_forest_japanese", "flower_forest_park_2")),
        "forja_da_trilha": (TT, village("flower_forest_japanese", "flower_forest_weaponsmith_1")),
        "patio_de_pausa": (TT, village("flower_forest_japanese", "flower_forest_park_1")),
    },
    "ilha_dos_correios": {
        "carro_das_malas": (MVS, M + "carts/large_cart_1"),
        "posto_de_cartas": (TT, village("meadow_swiss", "meadow_cartographer_and_library_1")),
        "parada_da_trilha": (WDA, D + "merchant_campsite/merchant_campsite_tent_3"),
        "vigia_dos_mensageiros": ("explorify.zip", W + "taiga/tower/whole"),
    },
    "ilha_dos_peixes": {
        "casa_das_redes": (TT, 'data/kaisyn/structure/village/swamp_boat/houses/swamp_fisher_1'),
        "posto_dos_canais": (TT, 'data/kaisyn/structure/village/swamp_boat/houses/swamp_cartographer_1'),
        "abrigo_do_remeiro": (TT, 'data/kaisyn/structure/village/swamp_boat/houses/swamp_small_house_2'),
        "balsa_das_iscas": ("structory.zip", S + "outcast_villager/boat/3/top"),
    },
    "ilha_dos_papagaios": {
        "poco_sob_as_copas": (MVS, M + "well/wells/jungle_well"),
        "restos_cobertos": (MVS, M + "ruins/log_ruin"),
        "clareira_do_pomar": (MVS, M + "ruins/tree_monument"),
        "mirante_silvestre": ("structory.zip", S + "outcast_villager/mossy_ruin/main"),
    },
    "ilha_do_ovo": {
        "celeiro_de_feno": (MVS, M + "houses/barn"),
        "canteiro_das_aboboras": (MVS, M + "other_decoration/pumpkin_pile"),
        "poceiro_da_granja": (MVS, M + "well/wells/birch_well"),
        "posto_do_pastor": (TT, village("meadow_swiss", "meadow_shepherd_1")),
    },
}
OMIT = {"structure_block", "structure_void", "barrier", "spawner", "trial_spawner", "vault",
        "command_block", "chain_command_block", "repeating_command_block", "end_portal",
        "nether_portal", "water_cauldron", "lava", "powder_snow"}
REPLACE = {"pale_moss_carpet": "moss_carpet", "iron_chain": "chain",
           "spruce_shelf": "bookshelf", "pale_oak_log": "stripped_birch_log"}


def extract(data, role):
    if data.startswith(bytes.fromhex("1f8b")):
        data = gzip.decompress(data)
    raw = nb.File.parse(io.BytesIO(data))
    palette, grid = template(raw)
    for index, block in enumerate(palette):
        name = str(block["Name"]).removeprefix("minecraft:")
        if ":" in name or name in OMIT or name == "jigsaw":
            grid[grid == index] = -1
        elif name in REPLACE:
            props = {k: str(v) for k, v in block.get("Properties", {}).items()}
            palette[index] = state(REPLACE[name], props if name == "iron_chain" else {})
    model = packed(palette, grid)
    if len(model["states"]) < 10:
        raise ValueError("Empty discovery " + role)
    return model, data


def evidence(images, group, output):
    from PIL import Image, ImageDraw
    from smp_structure_views import render, voxels

    sheet = Image.new("RGB", (1120, 720), "#222634")
    draw = ImageDraw.Draw(sheet)
    for num, (role, data) in enumerate(images):
        item = render(*voxels(data)[:2])
        item.thumbnail((540, 315))
        x, y = (num % 2) * 560, (num // 2) * 360
        sheet.paste(item, (x + 8, y + 23))
        draw.text((x + 8, y + 5), role, fill="white")
    sheet.save(output / (group + ".png"))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("game", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--evidence", type=Path)
    args = parser.parse_args()
    models = {}
    with ExitStack() as stack:
        archives = {}
        for group, pieces in SOURCES.items():
            views = []
            for role, (pattern, path) in pieces.items():
                if pattern not in archives:
                    archive = (args.game / "config/tpirateswg/smp-structures/ilhas" / pattern
                               if pattern.endswith(".zip") else next((args.game / "mods").glob(pattern)))
                    archives[pattern] = stack.enter_context(ZipFile(archive))
                model, raw = extract(archives[pattern].read(path + ".nbt"), role)
                print(group, role, *map(int, model["size"]), len(model["states"]))
                models[group + "_descoberta_" + role] = model
                views.append((role, raw))
            if args.evidence:
                evidence(views, group, args.evidence)
    with args.output.open("xb") as stream:
        nb.File(models).save(stream, gzipped=True)


if __name__ == "__main__":
    main()
