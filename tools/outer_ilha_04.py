"""Prepare the private structure library for the Ilha 04 surface assignment."""
from __future__ import annotations

import argparse
import gzip
import io
import json
import math
from pathlib import Path
from zipfile import ZipFile

import nbtlib as nb
import numpy as np

from smp_kingdom import packed, template


ROOT = Path(__file__).resolve().parents[1]
LIBRARY = "outer_ilha_04"
PROFILE_PATH = ROOT / "src/main/resources/data/tpirateswg/outer_seas/ilha_04.json"
FORBIDDEN = {
    "air", "cave_air", "void_air", "structure_void", "structure_block", "jigsaw",
    "barrier", "spawner", "trial_spawner", "command_block", "chain_command_block",
    "repeating_command_block", "end_portal", "nether_portal", "fire", "lava",
    "water", "tnt", "bush",
}
SUBSTRATE = {"dirt", "grass_block", "dirt_path", "coarse_dirt", "gravel", "sand", "mud", "podzol"}
SOURCES = {
    "spires": ("sunken-spires-", "data/joshie/structure/"),
    "sea": ("seadwellers-", "data/seadwellers/structure/"),
    "mvs": ("MoogsVoyagerStructures-", "data/mvs/structure/1_21_0/"),
    "mss": ("MoogsSoaringStructures-", "data/mss/structure/1_21_0/"),
    "dnt": ("dungeons-and-taverns-", "data/nova_structures/structure/"),
    "wda": ("DungeonsArise-", "data/dungeons_arise/structure/"),
    "irons": ("irons_spellbooks-", "data/irons_spellbooks/structure/"),
    "illagers": ("IllagerInvasion-", "data/illagerinvasion/structure/"),
    "cataclysm": ("L_Ender's Cataclysm", "data/cataclysm/structure/"),
    "towns": ("t_and_t-", "data/kaisyn/structure/"),
    "create": ("create_ltab-", "data/create_ltab/structure/"),
    "rafts": ("u_sea-", "data/u_sea/structure/raft/"),
    "aquamirae": ("aquamirae-", "data/aquamirae/structure/"),
    "vanilla_overlays": ("lithostitched-", "overlay.breaks_seed_parity/data/minecraft/structure/"),
}


def piece(model, ground="land", *, radius=None, slope=6, depth=12, support=None, waterline=0, turn=-1):
    result = {"model": model, "ground": ground, "maxSlope": slope, "supportDepth": depth, "turn": turn}
    if radius:
        result.update(minRadius=radius[0], maxRadius=radius[1])
    if support:
        result["supportBlock"] = "minecraft:" + support
    if waterline:
        result["waterline"] = waterline
    return result


def asset(alias, source, path, ground="land", **terrain):
    return piece(alias, ground, **terrain), (source, path)


def built(alias, design, ground="land", **terrain):
    return piece(alias, ground, **terrain), design


def profile(island, contour, landmark, discoveries, *, cluster=(), inhabitants=0, loot="shipwreck_supply"):
    return island, contour, landmark, discoveries, cluster, inhabitants, loot


WET = "submerged"
TIDAL = "tidal"
LAND = "land"
COAST = "coast"
FLOAT = "floating"
PEAK = "peak"
MARINE = {"slope": 10, "depth": 16, "support": "prismarine"}
ROCKY = {"slope": 12, "depth": 16, "support": "stone_bricks"}

PROFILES = [
    profile("ilha_submersa", "archipelago",
        asset("submersa_santuario", "spires", "ocean_shrine", WET, **MARINE),
        [
            asset("submersa_banho", "sea", "bath", WET, **MARINE),
            asset("submersa_estufa", "sea", "greenhouse", WET, **MARINE),
            asset("submersa_biblioteca", "sea", "library", WET, **MARINE),
            asset("submersa_jardim", "sea", "park", WET, **MARINE),
            asset("submersa_capela", "sea", "chapel", WET, **MARINE),
        ],
        cluster=[asset("submersa_cupula", "sea", "center", WET, radius=(39, 112), **MARINE)]),
    profile("ilha_dos_fosseis_subaquaticos", "natural",
        built("fosseis_ossada", "leviathan", WET, **MARINE),
        [
            asset("fosseis_cranio", "spires", "prismarine_fossil_large", WET, **MARINE),
            asset("fosseis_costelas", "spires", "prismarine_fossil_1", WET, **MARINE),
            asset("fosseis_ninho", "spires", "prismarine_fossil_2", WET, **MARINE),
            asset("fosseis_acampamento", "mvs", "other_decoration/campsite", COAST, **ROCKY),
            asset("fosseis_transporte", "rafts", "temperate/grid", FLOAT, waterline=1),
        ]),
    profile("fortaleza_subaquatica", "natural",
        asset("fortaleza_bastiao", "dnt",
              "trident_trials_monument/small_monument/trident_trials_monument_small_entry", WET, **MARINE),
        [
            asset("fortaleza_forja", "spires", "ocean_forge", WET, **MARINE),
            asset("fortaleza_sentina", "sea", "prison", WET, **MARINE),
            asset("fortaleza_portico", "sea", "portal", WET, **MARINE),
            asset("fortaleza_posto", "spires", "ocean_spires_top", TIDAL),
            asset("fortaleza_arsenal", "sea", "smithy", WET, **MARINE),
        ],
        cluster=[built("fortaleza_doca", "wet_dock", TIDAL, radius=(35, 160), support="dark_prismarine")]),
    profile("ilha_dos_redemoinhos", "whirlpool",
        built("redemoinhos_espiral", "undertow", WET, **MARINE),
        [
            asset("redemoinhos_casco", "vanilla_overlays", "shipwreck/rightsideup_backhalf_degraded", WET, **MARINE),
            asset("redemoinhos_rotunda", "spires", "conduit_ruins_2", WET, **MARINE),
            asset("redemoinhos_deposito", "sea", "ship", WET, **MARINE),
            asset("redemoinhos_balsa", "rafts", "cold/wide_tide_breaker", FLOAT, waterline=1),
            asset("redemoinhos_vigia", "spires", "city_ruins/ruins_center", TIDAL),
        ]),
    profile("ilha_do_tornado", "natural",
        built("tornado_torre", "wind_column", PEAK, **ROCKY),
        [
            asset("tornado_abrigo_rocha", "dnt", "ruin_town/ruin_town_outpost_2", LAND, **ROCKY),
            asset("tornado_abrigo_encosta", "dnt", "ruin_town/ruin_town_outpost_5", LAND, **ROCKY),
            asset("tornado_escavacao", "dnt", "badlands_miner_outpost/badlands_miner_outpost_tower", LAND, **ROCKY),
            asset("tornado_fornalha", "irons", "pyromancer_tower/tower", LAND, **ROCKY),
            asset("tornado_refugio", "mvs", "ruins/stone_pillars", LAND, **ROCKY),
        ]),
    profile("ilha_das_torres_gigantes", "natural",
        built("torres_cidadela", "twin_towers", PEAK, **ROCKY),
        [
            asset("torres_portaria", "irons", "evoker_fort/decorations/tower", LAND, **ROCKY),
            asset("torres_caminho", "wda", "monastery/monastery_bridges_deco_0", LAND, **ROCKY),
            asset("torres_refeitorio", "mvs", "houses/barn", LAND, **ROCKY),
            asset("torres_albergue", "mvs", "houses/diorite_and_deepslate_house", LAND, **ROCKY),
            asset("torres_baluarte", "irons", "evoker_fort/tower", LAND, **ROCKY),
        ],
        cluster=[
            asset("torres_cidadela_fria", "cataclysm", "abandoned_spire", LAND, radius=(65, 180), **ROCKY),
            asset("torres_campanario", "illagers", "labyrinth/tower", PEAK, radius=(57, 142), **ROCKY),
            asset("torres_guarda", "irons", "citadel/rampart/tower", PEAK, radius=(60, 175), **ROCKY),
            asset("torres_estalagem", "mvs", "houses/tall_house", LAND, radius=(36, 146), **ROCKY),
        ], inhabitants=5),
    profile("ilha_do_egito", "cove",
        built("egito_piramide", "step_pyramid", LAND, slope=10, support="sandstone"),
        [
            asset("egito_poco", "mvs", "well/wells/desert_well", LAND, support="sandstone"),
            asset("egito_acampamento", "towns", "outpost/camps/wooded_badlands/side/tent_wooded_badlands", LAND),
            asset("egito_ceramica", "mvs", "houses/mud_brick_house_1", LAND, slope=8),
            asset("egito_entrada_antiga", "towns", "other/desert_temple_mimic/pyramid_main", LAND, slope=8),
            asset("egito_oficina", "towns", "village/badlands_pueblo/houses/badlands_mason_1", LAND),
        ],
        cluster=[
            built("egito_esfinge", "sphinx", LAND, radius=(52, 140), slope=8, support="sandstone"),
            built("egito_oasis", "oasis", COAST, radius=(65, 170), support="sandstone"),
            asset("egito_morada", "mvs", "houses/desert_house", LAND, radius=(40, 120)),
            asset("egito_bazar", "towns", "village/badlands_pueblo/town_centers/badlands_meeting_point_1",
                  LAND, radius=(55, 156), slope=8, support="sandstone"),
        ], inhabitants=4, loot="desert_pyramid"),
    profile("deserto_infinito", "natural",
        built("infinito_piramide", "buried_pyramid", LAND, slope=10, support="sandstone"),
        [
            asset("infinito_tenda", "towns", "outpost/camps/savanna_plateau/side/tent_savanna_plateau_1", LAND),
            asset("infinito_poco", "mvs", "other_decoration/desert_pump", LAND),
            asset("infinito_carro", "mvs", "carts/large_cart_2", LAND),
            asset("infinito_estacao", "mvs", "ruins/small_ruin", LAND, slope=8),
            built("infinito_alcatrao", "tar_well", LAND, support="sandstone"),
        ], loot="desert_pyramid"),
    profile("cactos_finados", "split",
        built("cactos_arvoredo", "cactus_grove", LAND, slope=9, support="red_sandstone"),
        [
            asset("cactos_acampamento", "towns", "village/wooded_badlands_tipi/houses/large_huts/wooded_badlands_large_hut_yellow_1"),
            asset("cactos_poco", "mvs", "well/wells/acacia_well"),
            asset("cactos_passagem", "wda", "bandit_towers/bandit_towers_crossing_4_bridge_mini", TIDAL,
                  support="stripped_acacia_log"),
            asset("cactos_pilares", "mvs", "ruins/statue_ruins", LAND),
            built("cactos_mirante", "dry_footbridge", TIDAL, support="red_sandstone"),
        ], loot="village/village_desert_house"),
    profile("ilha_do_redemoinho_de_areia", "ring",
        built("areia_vortice", "sand_vortex", LAND, slope=10, support="sandstone"),
        [
            asset("areia_caravana", "mvs", "carts/large_cart_1", LAND),
            asset("areia_vigia", "towns", "village/badlands_pueblo/houses/badlands_cartographer_1", LAND),
            asset("areia_refugio", "towns", "village/wooded_badlands_tipi/houses/large_huts/wooded_badlands_large_hut_black_1", LAND),
            asset("areia_ruina", "dnt", "ruin_town/ruin_town_outpost_3", LAND, slope=7),
            asset("areia_cabana", "towns", "village/badlands_pueblo/houses/badlands_large_house_4", LAND),
        ], loot="desert_pyramid"),
    profile("ilha_do_oeste", "natural",
        built("oeste_arco", "canyon_arch", LAND, slope=12, support="red_sandstone"),
        [
            asset("oeste_poste", "towns", "village/exclusives/piglin/piglin_watchtower_1", LAND),
            asset("oeste_ponte", "wda", "monastery/monastery_bridge_terminator", LAND, slope=10),
            asset("oeste_caixa_de_agua", "mvs", "other_decoration/wheat_grain_bin", LAND),
            asset("oeste_trilha_ferrada", "dnt", "badlands_miner_outpost/badlands_miner_outpost_mine_long", LAND),
            asset("oeste_cantina", "towns", "village/badlands_pueblo/houses/badlands_large_house_1", LAND),
        ],
        cluster=[
            asset("oeste_cartorio", "towns", "village/badlands_pueblo/houses/badlands_library_1", radius=(39, 112)),
            asset("oeste_hospedaria", "towns", "village/badlands_pueblo/houses/badlands_large_house_3", radius=(42, 118)),
            asset("oeste_ferreiro", "towns", "village/badlands_pueblo/houses/badlands_toolsmith_and_weaponsmith_1", radius=(45, 139)),
        ], inhabitants=4, loot="village/village_desert_house"),
    profile("ilha_do_velho_oeste", "cove",
        built("velho_oeste_rua", "western_street", LAND, slope=8, support="red_sandstone"),
        [
            asset("velho_oeste_mineracao", "mvs", "other_decoration/mine_with_campsite", LAND, slope=9),
            asset("velho_oeste_deposito", "dnt", "badlands_miner_outpost/badlands_miner_outpost_event_12", LAND, slope=9),
            asset("velho_oeste_trilhos", "dnt", "badlands_miner_outpost/badlands_miner_outpost_mine_t-curve_big_1", LAND),
            asset("velho_oeste_encomendas", "towns", "village/badlands_pueblo/houses/badlands_armorer_1", LAND),
            asset("velho_oeste_rebanho", "towns", "village/wooded_badlands_tipi/houses/large_huts/wooded_badlands_large_hut_brown_1", LAND),
        ],
        cluster=[
            built("velho_oeste_posto_sheriff", "sheriff", LAND, radius=(44, 125)),
            asset("velho_oeste_cocheiras", "mvs", "other_decoration/small_horse_campsite", LAND, radius=(38, 115)),
            asset("velho_oeste_escola", "towns", "village/badlands_pueblo/houses/badlands_large_house_2", LAND, radius=(48, 139)),
        ], inhabitants=6, loot="abandoned_mineshaft"),

    profile("ilha_movel", "natural",
        built("movel_amarra", "palm_mooring", LAND, radius=(1, 18), support="sandstone"),
        [
            asset("movel_palmeira", "mvs", "nature/medium_jungle_palm", LAND, radius=(15, 39), support="sandstone"),
            built("movel_rochas", "warm_rocks", LAND, radius=(13, 43), support="sandstone"),
            built("movel_recife", "coral_arch", WET, radius=(30, 94), **MARINE),
            asset("movel_pilaretes", "sea", "rock_pile", WET, radius=(25, 97), **MARINE),
            built("movel_poca", "tide_pool", TIDAL, radius=(26, 95), support="sandstone"),
        ]),
    profile("ilha_zumbificada", "cove",
        built("zumbificada_cais", "rotted_quay", COAST, slope=9, support="stripped_dark_oak_log"),
        [
            asset("zumbificada_mastro", "vanilla_overlays", "shipwreck/with_mast_degraded", TIDAL, support="spruce_log"),
            asset("zumbificada_porao", "vanilla_overlays", "shipwreck/sideways_backhalf_degraded", WET, **MARINE),
            asset("zumbificada_oficina", "dnt", "ruin_town/ruin_town_outpost_1", LAND, **ROCKY),
            asset("zumbificada_cabana", "mvs", "houses/small_swamp_house", LAND, **ROCKY),
            asset("zumbificada_cripta", "dnt", "undead_crypt/undead_crypt_room_5", LAND, **ROCKY),
        ],
        cluster=[
            asset("zumbificada_armazem", "mvs", "ruins/log_ruin", LAND, radius=(45, 145), **ROCKY),
            asset("zumbificada_guarda", "dnt", "ruin_town/ruin_town_outpost_4", LAND, radius=(32, 123), **ROCKY),
            asset("zumbificada_fornalha", "dnt", "badlands_miner_outpost/badlands_miner_outpost_event_16",
                  LAND, radius=(40, 130), **ROCKY),
        ]),
    profile("ilha_morta", "natural",
        built("morta_cruz", "grave_cross", PEAK, **ROCKY),
        [
            asset("morta_cripta_maior", "irons", "catacombs/room/large_crypt_1", LAND, **ROCKY),
            asset("morta_catacumba", "dnt", "undead_crypt/undead_crypt_room_cross", LAND, **ROCKY),
            built("morta_cemiterio", "graveyard", LAND, slope=8, support="cobbled_deepslate"),
            asset("morta_mausoleu", "irons", "catacombs/room/crypt_2", LAND, **ROCKY),
            asset("morta_fonte", "mvs", "well/wells/dark_oak_well", LAND, **ROCKY),
        ], loot="buried_treasure"),
    profile("castelo_negro", "natural",
        built("negro_castelo", "obsidian_castle", PEAK, slope=12, depth=16, support="blackstone"),
        [
            asset("negro_ponte_arruinada", "irons", "citadel/rampart/straight_destroyed_01", LAND, **ROCKY),
            asset("negro_baluarte", "mvs", "ruins/castle_ruins", LAND, **ROCKY),
            asset("negro_vigia", "irons", "citadel/rampart/straight_destroyed_02", LAND, **ROCKY),
            asset("negro_catacumba", "dnt", "undead_crypt/undead_crypt_room_t", LAND, **ROCKY),
            asset("negro_capela", "dnt", "undead_crypt/undead_crypt_room_statue_room", LAND, **ROCKY),
        ], loot="ruined_portal"),
    profile("ilha_das_profundezas", "split",
        built("profundezas_moradias", "rift_houses", LAND, slope=11, depth=15, support="cobbled_deepslate"),
        [
            asset("profundezas_passagem", "wda", "monastery/monastery_bridge_0", LAND, **ROCKY),
            asset("profundezas_morada", "mvs", "houses/deepslate_house", LAND, **ROCKY),
            asset("profundezas_posto", "mvs", "houses/diorite_tower", LAND, **ROCKY),
            asset("profundezas_cripta", "dnt", "undead_crypt/undead_crypt_room_l_1", LAND, **ROCKY),
            asset("profundezas_mina", "dnt", "badlands_miner_outpost/badlands_miner_outpost_mine_curve_big_1", LAND, **ROCKY),
        ],
        cluster=[
            asset("profundezas_refugio", "aquamirae", "pirate_shelter/tunnel_top", LAND, radius=(45,146), **ROCKY),
            asset("profundezas_apoio", "wda", "monastery/monastery_corridor_terminator", LAND, radius=(48,146), **ROCKY),
            asset("profundezas_terminal", "irons", "citadel/rampart/straight_overgrown", LAND, radius=(55,160), **ROCKY),
        ], loot="abandoned_mineshaft"),
    profile("santuario_da_asa_sul", "natural",
        built("asa_santuario", "wing_shrine", PEAK, slope=13, depth=14, support="blackstone"),
        [
            asset("asa_farol_partido", "mvs", "ruins/ruined_beacon", LAND, **ROCKY),
            asset("asa_altar", "mvs", "other_decoration/lecturn_garden", LAND, **ROCKY),
            asset("asa_refugio", "mvs", "houses/warped_house", LAND, **ROCKY),
            asset("asa_corredor", "wda", "monastery/monastery_corridor_0", LAND, **ROCKY),
            asset("asa_camera", "dnt", "undead_crypt/undead_crypt_room_l_2", LAND, **ROCKY),
        ], loot="ruined_portal"),

]


class Voxels:
    def __init__(self):
        self.cells = {}

    def put(self, x, y, z, block):
        self.cells[int(x), int(y), int(z)] = block

    def box(self, x0, x1, y0, y1, z0, z1, block):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                for x in range(x0, x1 + 1):
                    self.put(x, y, z, block)

    def remove(self, x0, x1, y0, y1, z0, z1):
        for point in list(self.cells):
            x, y, z = point
            if x0 <= x <= x1 and y0 <= y <= y1 and z0 <= z <= z1:
                del self.cells[point]

    def encode(self):
        low = tuple(min(p[i] for p in self.cells) for i in range(3))
        high = tuple(max(p[i] for p in self.cells) for i in range(3))
        w, h, l = (end - start + 1 for start, end in zip(low, high))
        grid = np.full((h, l, w), -1, dtype=np.int32)
        names = {name: i for i, name in enumerate(sorted(set(self.cells.values())))}
        for (x, y, z), block in self.cells.items():
            grid[y - low[1], z - low[2], x - low[0]] = names[block]
        palette = []
        for name in names:
            block, _, props = name.partition("[")
            entry = nb.Compound({"Name": nb.String("minecraft:" + block)})
            if props:
                entry["Properties"] = nb.Compound({
                    key: nb.String(value) for key, value in
                    (part.split("=", 1) for part in props.removesuffix("]").split(","))
                })
            palette.append(entry)
        return packed(palette, grid)


def leviathan():
    v = Voxels()
    for x in range(-34, 35):
        y = 3 + round(2 * math.sin(x / 12))
        z = round(3 * math.sin(x / 15))
        v.box(x, x, y, y + 2, z - 1, z + 1, "bone_block")
        if x % 4 == 0 and -22 < x < 25:
            r = 6 + round(7 * math.cos(x * math.pi / 52))
            for side in (-1, 1):
                for n in range(26):
                    t = n / 25 * 1.48
                    rib_y = y + round(8 * math.sin(t))
                    rib_z = z + side * round(r * (1 - math.cos(t)))
                    v.box(x, x + 1, rib_y, rib_y + 1, rib_z, rib_z + 1, "bone_block")
    for x in range(24, 40):
        for z in range(-6, 7):
            if ((x - 30) / 10) ** 2 + (z / 7) ** 2 <= 1:
                v.box(x, x, 2, 3, z, z, "bone_block")
                v.box(x, x, 8, 10, z, z, "bone_block")
                if abs(z) >= 4 and x % 3 == 0:
                    v.box(x, x, 4, 7, z, z, "calcite")
    v.put(29, 4, 0, "chest")
    v.put(26, 4, 1, "sea_lantern")
    for x in (-24, -11, 3, 16, 31):
        v.box(x, x + 1, 0, 2, -1, 1, "calcite")
    return v.encode()


def helix(underwater):
    v = Voxels()
    steps = 420
    height = 49 if not underwater else 11
    radius = 22 if not underwater else 25
    for n in range(steps + 1):
        t = n / steps
        turn = (3.2 if not underwater else 1.65) * math.tau * t
        r = radius * (0.32 + 0.68 * (t if not underwater else 1 - t))
        y = round(t * height)
        x, z = round(r * math.cos(turn)), round(r * math.sin(turn))
        v.box(x - 1, x + 1, y, y, z - 1, z + 1,
              "prismarine_bricks" if underwater else "smooth_stone")
        side = 2 if math.cos(turn) >= 0 else -2
        v.put(x + side, y + 1, z, "dark_prismarine" if underwater else "tinted_glass")
        if n % 21 == 0:
            v.box(x, x, max(0, y - 4), y - 1, z, z,
                  "oxidized_copper" if underwater else "tuff_bricks")
            v.put(x + side, y + 2, z, "sea_lantern" if underwater else "glowstone")
    if underwater:
        v.box(-4, 4, 0, 0, -4, 4, "dark_prismarine")
        for y in range(1, height + 1):
            for x, z in ((-4, -4), (-4, 4), (4, 4), (4, -4)):
                v.put(x, y, z, "prismarine")
        v.put(0, 1, 0, "chest")
        v.put(-1, 1, 0, "sea_lantern")
    else:
        v.box(-4, 8, 0, 0, -4, 4, "tuff_bricks")
        for n in range(22):
            x=round(n * math.cos(3.2 * math.tau))
            z=round(n * math.sin(3.2 * math.tau))
            v.box(x-1, x+1, height, height, z-1, z+1, "smooth_stone")
        for x, z in ((-3, -3), (-3, 3), (3, -3), (3, 3)):
            v.box(x, x, 1, height + 2, z, z, "polished_tuff")
        v.box(-6, 6, height + 1, height + 1, -6, 6, "smooth_stone")
        v.put(0, height + 2, 0, "barrel")
        for x in (-6, 6):
            v.box(x, x, height + 2, height + 2, -6, 6, "stone_brick_wall")
    return v.encode()


def dock():
    v = Voxels()
    for x in (-7, 7):
        v.box(x - 1, x + 1, 0, 0, -12, 12, "prismarine_bricks")
        for z in (-10, -4, 4, 10):
            v.box(x, x, 1, 4, z, z, "dark_prismarine")
            v.put(x, 5, z, "sea_lantern")
    v.box(-7, 7, 0, 0, -12, -10, "prismarine_bricks")
    v.box(-7, 7, 0, 0, 10, 12, "prismarine_bricks")
    v.put(-6, 1, 11, "barrel")
    return v.encode()


def twin_towers():
    v = Voxels()
    bridge = 34
    for center, height in ((-21, 62), (21, 55)):
        v.box(center-7, center+7, 0, 0, -7, 7, "polished_andesite")
        for y in range(1, height - 9):
            block = "andesite" if y % 6 else "polished_andesite"
            for u in range(-6, 7):
                for x, z in ((center+u,-6),(center+u,6),(center-6,u),(center+6,u)):
                    if y % 8 in (2,3,4) and abs(u) <= 1:
                        continue
                    v.put(x, y, z, "stone_bricks" if abs(u) >= 5 else block)
            phase = (y-1) % 36
            walk = [(x,-4) for x in range(-4,5)] + [(4,z) for z in range(-4,5)] + [
                (x,4) for x in range(4,-5,-1)] + [(-4,z) for z in range(4,-5,-1)]
            x,z=walk[phase]
            v.box(center+x-1,center+x+1,y,y,z-1,z+1,"spruce_planks")
            if y % 8 == 0:
                v.put(center+x, y+1, z, "lantern")
        for y in range(height-9, height):
            r = max(1,6-(y-(height-9))*2//3)
            for d in range(-r,r+1):
                for x,z in ((center+d,-r),(center+d,r),(center-r,d),(center+r,d)):
                    v.put(x,y,z,"deepslate_tiles")
        v.box(center-1,center+1,height,height+3,0,0,"dark_oak_fence")
        v.box(center+1,center+6,height+2,height+3,0,0,"red_wool")
        v.remove(center-2,center+2,1,4,5,7)
        # Doorways and a landing adjacent to each tower's stair.
        inner=center+(6 if center<0 else -6)
        v.remove(inner,inner,bridge+1,bridge+4,-2,2)
        v.box(center-4,center+4,bridge,bridge,-2,2,"spruce_planks")
        v.box(center-1,center+1,bridge+1,bridge+3,-1,-1,"bookshelf")
        v.put(center,bridge+1,2,"barrel")
    v.box(-20,20,bridge,bridge,-2,2,"spruce_planks")
    for x in range(-15,16):
        arch=round(27 + 6 * (1 - (x / 16) ** 2))
        v.box(x,x,arch,bridge-1,-2,-1,"stone_bricks")
        v.box(x,x,arch,bridge-1,1,2,"stone_bricks")
        if x % 3 == 0:
            for side in (-2,2):
                v.put(x,bridge+1,side,"stone_brick_wall")
                if x % 6 == 0:
                    v.put(x,bridge+2,side,"lantern")
    return v.encode()


def pyramid(radius, layers, buried=False):
    v = Voxels()
    for y in range(layers + 1):
        r = radius - y // 2 * 2
        if r < 2:
            break
        for z in range(-r, r + 1):
            for x in range(-r, r + 1):
                edge = max(abs(x), abs(z))
                if y == 0 or edge >= r - (2 if y % 2 == 0 else 1):
                    block = "smooth_sandstone" if y % 6 in (0,1) else "sandstone"
                    v.put(x, y, z, block)
    v.box(-6, 6, 0, 0, -7, radius + 4, "cut_sandstone")
    v.box(-6, 6, 6, 6, -7, 7, "cut_sandstone")
    for a in (-6, 6):
        v.box(a, a, 1, 5, -7, 7, "chiseled_sandstone")
        for z in (-5, 0, 5):
            v.put(a + (1 if a < 0 else -1), 3, z, "glowstone")
    v.box(-6, 6, 1, 5, -7, -7, "cut_sandstone")
    v.box(-2, 2, 1, 1, -5, -2, "gold_block")
    v.put(0, 2, -4, "chest")
    v.remove(-2, 2, 1, 5, 3, radius + 6)
    for x in (-6, 6):
        v.box(x-1,x+1,1,13,radius+4,radius+6,"cut_sandstone")
        v.put(x,14,radius+5,"gold_block")
    if buried:
        for side in (-1, 1):
            for x in range(6, radius + 1):
                for z in range(5, radius + 1):
                    y = max(0, 4 - abs(z - 17) // 4 - (radius - x) // 5)
                    if y:
                        v.box(side*x,side*x,0,y,z,z,"sandstone")
    return v.encode()


def sphinx():
    v = Voxels()
    for z in range(-19,15):
        r = 7 if z <= 8 else 5
        for x in range(-r,r+1):
            for y in range(1,10):
                if (x/r)**2+((y-4)/7)**2 < 1.2:
                    v.put(x,y,z,"cut_sandstone" if z % 6 == 0 else "sandstone")
    for x in (-6,6):
        v.box(x-2,x+2,0,2,6,24,"smooth_sandstone")
        for z in (22,24):
            v.box(x-2,x+2,1,2,z,z,"chiseled_sandstone")
    v.box(-5,5,7,16,5,13,"smooth_sandstone")
    v.box(-4,4,12,20,8,16,"cut_sandstone")
    v.box(-3,3,14,17,17,17,"smooth_sandstone")
    v.put(0,16,18,"chiseled_sandstone")
    for x in (-2,2):
        v.put(x,17,17,"black_terracotta")
    for y in (18,20):
        v.box(-6,6,y,y,6,16,"blue_terracotta")
    v.remove(-2,2,1,4,1,14)
    v.put(0,1,2,"chest")
    return v.encode()


def oasis():
    v = Voxels()
    for x in range(-10,11):
        for z in range(-8,9):
            r=(x/10)**2+(z/8)**2
            if 0.6 < r <= 1.0:
                v.put(x,0,z,"cut_sandstone")
                if (x+z)%5==0:
                    v.put(x,1,z,"sandstone_wall")
            elif r <= 0.60:
                v.put(x,0,z,"smooth_sandstone")
                v.put(x,1,z,"water" if r<=0.42 else "sandstone")
    for x in (-7,7):
        v.box(x,x,0,5,8,8,"stripped_jungle_log")
        v.box(x-3,x+3,6,6,7,9,"jungle_leaves[persistent=true]")
        v.box(x-1,x+1,6,6,5,11,"jungle_leaves[persistent=true]")
        v.put(x,4,8,"lantern")
    return v.encode()


def tar_well():
    v = Voxels()
    v.box(-4,4,0,0,-4,4,"sandstone")
    for x in range(-3,4):
        for z in range(-3,4):
            if max(abs(x),abs(z))==3:
                v.put(x,1,z,"red_sandstone_wall")
            else:
                v.put(x,1,z,"black_concrete_powder")
    for x in (-4,4):
        v.box(x,x,1,5,-3,-3,"dark_oak_fence")
        v.put(x,5,-2,"lantern")
    v.box(-4,4,5,5,-3,-3,"dark_oak_planks")
    v.put(4,1,3,"barrel")
    return v.encode()


def cactus_grove():
    v = Voxels()
    for x,z,h in ((-12,-6,26),(0,3,43),(14,-8,33)):
        for y in range(h):
            r = 3 if y < h - 4 else 2
            for dx in range(-r,r+1):
                for dz in range(-r,r+1):
                    if dx*dx+dz*dz <= r*r+1:
                        v.put(x+dx,y,z+dz,"green_terracotta" if (dx+dz)%3 else "moss_block")
        for side in (-1,1):
            yy=h//2 + 3*side
            for n in range(1,9):
                for w in range(-1,2):
                    v.put(x+side*n,yy+n//2,z+w,"green_terracotta")
            v.box(x+side*8-1,x+side*8+1,yy+5,yy+12,z-1,z+1,"green_terracotta")
            v.put(x+side*8,yy+13,z,"flowering_azalea")
        v.box(x-2,x+2,0,0,z-2,z+2,"red_sandstone")
    v.put(-3,1,7,"barrel")
    return v.encode()


def footbridge():
    v = Voxels()
    for x in range(-12,13):
        y=2-abs(x)//5
        v.box(x,x,y,y,-2,2,"acacia_planks")
        for z in (-2,2):
            v.put(x,y+1,z,"acacia_fence")
            if x % 4 == 0:
                v.box(x,x,0,y-1,z,z,"red_sandstone")
                v.put(x,y+2,z,"lantern")
    return v.encode()


def sand_vortex():
    v = Voxels()
    for n in range(480):
        t=n/479
        theta=math.tau*2.35*t
        r=7+24*t
        x,z=round(r*math.cos(theta)),round(r*math.sin(theta))
        y=round(17*t)
        v.box(x-2,x+2,max(0,y-3),y,z-2,z+2,"cut_red_sandstone" if n%18<5 else "sandstone")
        if n % 27 == 0:
            v.box(x,x,max(0,y-8),y-1,z,z,"red_sandstone")
            v.put(x+2,y+1,z,"shroomlight")
    v.box(-5,5,0,0,-5,5,"chiseled_red_sandstone")
    v.put(0,1,0,"chest")
    return v.encode()


def canyon_arch():
    v = Voxels()
    for x in range(-22,23):
        arch = round(21*(1-(x/22)**2))
        for z in range(-5,6):
            curve=max(0,arch-abs(z)//2)
            for y in range(curve,curve+7-abs(z)//2):
                block=("red_sandstone","terracotta","orange_terracotta","red_terracotta")[y%4]
                v.put(x,y,z,block)
        if abs(x)>=19:
            v.box(x,x,0,5,-4,4,"red_sandstone")
    for x in range(-17,18):
        y=round(21*(1-(x/22)**2))+7
        v.put(x,y,0,"acacia_planks")
        if x % 5 == 0:
            v.put(x,y,2,"lantern")
    v.put(20,7,1,"chest")
    return v.encode()


def storefront(v,cx,cz,width,depth,wall,trim,beds=False):
    x0,x1=cx-width//2,cx+width//2
    z0,z1=cz-depth//2,cz+depth//2
    v.box(x0-1,x1+1,0,0,z0-1,z1+3,"spruce_planks")
    for y in range(1,7):
        for x in range(x0,x1+1):
            for z in (z0,z1):
                if z == z1 and abs(x-cx)<=1 and y<=3:
                    continue
                glass = z == z1 and 2<=y<=3 and (x-x0) in (2,width-2)
                v.put(x,y,z,"glass" if glass else wall)
        for z in range(z0,z1+1):
            for x in (x0,x1):
                v.put(x,y,z,trim if z in (z0,z1) else wall)
    v.box(x0-1,x1+1,7,7,z0-1,z1+1,trim)
    v.box(x0,x1,8,9,z1,z1,wall)
    v.box(x0+1,x1-1,10,10,z1,z1,trim)
    v.box(x0,x1,4,4,z1+1,z1+3,trim)
    for x in (x0,x1):
        v.box(x,x,1,3,z1+3,z1+3,"spruce_fence")
        v.put(x,3,z1+2,"lantern")
    v.box(x0+2,x1-2,1,1,z0+2,z0+2,"barrel")
    if beds:
        for x in (x0+2,x1-2):
            v.put(x,1,z0+3,"white_bed[facing=south,occupied=false,part=foot]")
            v.put(x,1,z0+4,"white_bed[facing=south,occupied=false,part=head]")
    v.put(cx,1,z0+3,"chest")


def western_street():
    v=Voxels()
    storefront(v,-15,0,15,14,"spruce_planks","dark_oak_planks",True)
    storefront(v,4,-2,13,11,"terracotta","stripped_spruce_log",True)
    storefront(v,20,1,9,9,"acacia_planks","dark_oak_planks",True)
    v.box(-23,-7,5,5,8,10,"spruce_planks")
    for x in range(-23,-6):
        if x%2==0:
            v.put(x,6,10,"spruce_fence")
    v.box(0,8,10,11,3,3,"cut_red_sandstone")
    v.box(2,6,12,12,3,3,"cut_red_sandstone")
    v.put(4,11,4,"light_weighted_pressure_plate")
    v.put(4,1,-5,"cartography_table")
    v.put(20,1,-2,"crafting_table")
    v.box(-25,25,0,0,12,14,"coarse_dirt")
    for x in (-24,-7,11,25):
        v.box(x,x,1,4,13,13,"dark_oak_fence")
        v.put(x,4,12,"lantern")
    return v.encode()


def sheriff():
    v=Voxels()
    storefront(v,0,0,13,12,"oak_planks","stripped_dark_oak_log",True)
    v.box(2,4,2,5,-4,-4,"iron_bars")
    v.put(-1,3,6,"bell")
    return v.encode()


def palm_mooring():
    v=Voxels()
    for x,z in ((-4,-3),(5,4)):
        for y in range(15):
            v.put(x+y//6,y,z+y//9,"stripped_jungle_log")
        x+=2
        z+=1
        for dx,dz in ((1,0),(-1,0),(0,1),(0,-1),(1,1),(-1,1)):
            for n in range(1,5):
                v.put(x+dx*n,14-abs(n-2)//2,z+dz*n,"jungle_leaves[persistent=true]")
    v.box(1,1,0,3,1,1,"stripped_jungle_log")
    v.put(2,2,1,"chain")
    return v.encode()


def warm_rocks():
    v=Voxels()
    for x in range(-5,6):
        for z in range(-4,5):
            weight=max(0,15-x*x//2-z*z)
            for y in range(weight//4):
                v.put(x,y,z,"smooth_sandstone" if y%2 else "calcite")
    return v.encode()


def coral_arch():
    v=Voxels()
    for x in range(-7,8):
        h=max(0,8-x*x//6)
        v.box(x,x,h,h+2,-1,1,"prismarine")
        for z in (-1,1):
            if x%3==0:
                v.put(x,h+3,z,"tube_coral_block")
            if x%4==0:
                v.put(x,h+2,z,"horn_coral_block")
    for x in (-7,7):
        v.box(x-1,x+1,0,2,-2,2,"dead_brain_coral_block")
    return v.encode()


def tide_pool():
    v=Voxels()
    for x in range(-6,7):
        for z in range(-5,6):
            r=(x/6)**2+(z/5)**2
            if r>1:
                continue
            v.put(x,0,z,"sandstone")
            if r<0.53:
                v.put(x,1,z,"water")
            else:
                v.put(x,1,z,"smooth_sandstone")
                if (x+2*z)%5==0:
                    v.put(x,2,z,"calcite")
    return v.encode()


def rotted_quay():
    v=Voxels()
    for z in range(-18,20):
        for x in range(-6,7):
            if (x*7+z*3)%19>1 or abs(x)<2:
                v.put(x,1,z,"dark_oak_planks")
        if z%6==0:
            for x in (-6,6):
                v.box(x,x,0,5,z,z,"stripped_dark_oak_log")
                v.put(x,6,z,"soul_lantern")
    storefront(v,-12,-2,9,12,"dark_oak_planks","stripped_spruce_log")
    storefront(v,10,-3,9,12,"spruce_planks","dark_oak_planks")
    for x in (-11,8):
        v.remove(x,x+2,6,11,-7,1)
    v.box(-5,5,0,0,-17,-15,"cobbled_deepslate")
    return v.encode()


def grave_cross():
    v=Voxels()
    v.box(-9,9,0,0,-7,7,"polished_deepslate")
    for y in range(1,65):
        width=17 if 40<=y<=49 else 3
        for x in range(-width,width+1):
            for z in range(-2,3):
                if abs(x)==width or abs(z)==2 or y in (1,40,49,64):
                    v.put(x,y,z,"deepslate_bricks" if (x+y)%4 else "polished_blackstone")
    for x in (-17,-3,0,3,17):
        for y in (41,48):
            v.put(x,y,3,"soul_lantern")
    v.box(-8,8,1,6,-6,-6,"deepslate_tiles")
    for x in (-8,8):
        v.box(x,x,1,6,-6,5,"deepslate_tiles")
    v.box(-8,8,7,7,-6,5,"deepslate_bricks")
    v.remove(-2,2,1,4,1,7)
    v.put(0,1,-5,"chest")
    v.put(0,6,-3,"soul_lantern")
    return v.encode()


def graveyard():
    v=Voxels()
    for x in (-9,-4,2,8):
        for z in (-7,0,7):
            v.box(x-1,x+1,0,0,z,z+3,"cobbled_deepslate")
            height=2+(x+z)%3
            v.box(x,x,1,height,z,z,"polished_deepslate_wall")
            v.box(x-1,x+1,height,height,z,z,"deepslate_bricks")
            if (x+z)%4==0:
                v.put(x,1,z+2,"soul_lantern")
    v.box(-4,3,0,0,11,13,"deepslate_bricks")
    v.put(0,1,11,"chest")
    return v.encode()


def obsidian_castle():
    v=Voxels()
    v.box(-29,29,0,1,-21,21,"blackstone")
    v.box(-25,25,2,2,-18,18,"polished_blackstone_bricks")
    for y in range(3,17):
        for x in range(-28,29):
            for z in (-20,20):
                if z==20 and abs(x)<5 and y<11:
                    continue
                v.put(x,y,z,"blackstone" if y%5 else "polished_blackstone_bricks")
        for z in range(-20,21):
            for x in (-28,28):
                v.put(x,y,z,"polished_deepslate" if y%5 else "polished_blackstone_bricks")
    for cx,cz,h in ((-24,-17,43),(24,-17,36),(-24,15,34),(24,15,42),(0,-12,58)):
        radius=6 if cx else 9
        for y in range(2,h):
            r=radius if y<h-12 else max(1,radius-(y-(h-12))//2)
            for d in range(-r,r+1):
                for x,z in ((cx+d,cz-r),(cx+d,cz+r),(cx-r,cz+d),(cx+r,cz+d)):
                    if y<h-13 and abs(d)<=1 and y%9 in (4,5,6):
                        block="red_stained_glass"
                    else:
                        block="obsidian" if abs(d)==r else ("polished_blackstone_bricks" if y%6 else "deepslate_tiles")
                    v.put(x,y,z,block)
        v.box(cx-1,cx+1,h,h+2,cz,cz,"polished_blackstone_wall")
        v.remove(cx-2,cx+2,3,6,cz+radius-1,cz+radius+1)
    for y in (2,11,20,29,38):
        v.box(-7,7,y,y,-19,-5,"dark_oak_planks")
        for z in range(-17,-8):
            yy=y+(z+17)
            v.box(5,6,yy,yy,z,z,"dark_oak_planks")
            v.remove(5,6,yy+1,yy+2,z,z)
    v.remove(-3,3,3,8,-6,-2)
    v.box(-5,5,0,1,20,31,"polished_blackstone_bricks")
    for x in (-5,5):
        for z in range(20,32,3):
            v.box(x,x,2,4,z,z,"blackstone_wall")
            v.put(x,5,z,"soul_lantern")
    v.put(0,3,-14,"chest")
    v.put(0,39,-14,"barrel")
    return v.encode()


def rift_houses():
    v=Voxels()
    for side in (-1,1):
        for row in range(3):
            x=side*(16+row*3)
            y=row*8
            z=-15+row*11
            for xx in range(x-6,x+7):
                for zz in range(z-6,z+7):
                    v.put(xx,y,zz,"cobbled_deepslate")
            for h in range(y+1,y+5):
                for d in range(-5,6):
                    for xx,zz in ((x+d,z-5),(x+d,z+5),(x-5,z+d),(x+5,z+d)):
                        if zz==z+5 and abs(xx-x)<=1:
                            continue
                        v.put(xx,h,zz,"deepslate_bricks" if h==y+1 else "dark_oak_planks")
            v.box(x-6,x+6,y+5,y+5,z-6,z+6,"deepslate_tile_slab")
            v.box(x-5,x+5,0,y-1,z-4,z-4,"tuff_bricks")
            v.put(x+3,y+1,z-3,"chest")
            v.put(x,y+4,z+6,"soul_lantern")
            for n in range(11):
                zz=z+n
                yy=y+n*8//11
                v.box(x-side*7-1,x-side*7+1,yy,yy,zz,zz,"spruce_planks")
            if row>0:
                v.box(-abs(x)+5,abs(x)-5,y,y,z+5,z+7,"dark_oak_planks")
                for bx in range(-abs(x)+5,abs(x)-4,4):
                    v.put(bx,y+1,z+5,"dark_oak_fence")
                    v.put(bx,y+1,z+7,"dark_oak_fence")
    return v.encode()


def wing_shrine():
    v=Voxels()
    v.box(-14,14,0,0,-10,12,"polished_blackstone_bricks")
    for x in (-12,-6,6,12):
        for z in (-7,7):
            v.box(x-1,x+1,1,12,z-1,z+1,"polished_blackstone_bricks")
            v.put(x,10,z+2,"soul_lantern")
    for h in range(9):
        v.box(-14+h,14-h,13+h,13+h,-10+h//2,10-h//2,"blackstone" if h%3 else "obsidian")
    v.box(-3,3,1,3,-7,-4,"polished_blackstone")
    v.put(0,4,-5,"chest")
    for side in (-1,1):
        for finger in range(5):
            steps=42-finger*4
            for i in range(steps+1):
                t=i/steps
                x=side*round(4+48*t-finger*2*t)
                y=round(21+(46-finger*7)*t+8*math.sin(t*math.pi))
                z=-5-finger*2+round(4*t*t)
                feather=max(1,round((4+finger)*math.sin(math.pi*t)))
                v.box(x-1,x+1,y-feather,y,z-1,z+1,"obsidian")
                if i%6==0:
                    v.put(x,y,z+2,"emerald_block")
            for i in range(4,steps,6):
                t=i/steps
                x=side*round(4+48*t-finger*2*t)
                y=round(21+(46-finger*7)*t+8*math.sin(t*math.pi))
                z=-5-finger*2+round(4*t*t)
                v.put(x,y+1,z,"sea_lantern")
        for x in range(7,17):
            v.box(side*x,side*x,1,21,-7,-6,"blackstone")
    return v.encode()


DESIGNS = {"twin_towers": twin_towers, "leviathan": leviathan, "undertow": lambda: helix(True),
           "wind_column": lambda: helix(False), "wet_dock": dock,
           "step_pyramid": lambda: pyramid(32,30), "buried_pyramid": lambda: pyramid(24,20,True),
           "sphinx": sphinx, "oasis": oasis, "tar_well": tar_well, "cactus_grove": cactus_grove,
           "dry_footbridge": footbridge, "sand_vortex": sand_vortex, "canyon_arch": canyon_arch,
           "western_street": western_street, "sheriff": sheriff,
           "palm_mooring": palm_mooring, "warm_rocks": warm_rocks, "coral_arch": coral_arch,
           "tide_pool": tide_pool, "rotted_quay": rotted_quay, "grave_cross": grave_cross,
           "graveyard": graveyard, "obsidian_castle": obsidian_castle,
           "rift_houses": rift_houses, "wing_shrine": wing_shrine}


def clean_state(entry, allowed):
    old = str(entry["Name"])
    if old.startswith("minecraft:") and old.removeprefix("minecraft:") in FORBIDDEN:
        return None
    block = old
    if old in ("minecraft:iron_chain", "minecraft:grass"):
        block = {"minecraft:iron_chain": "minecraft:chain", "minecraft:grass": "minecraft:short_grass"}[old]
    if old.startswith("minecraft:") and old.endswith("_shelf"):
        block = "minecraft:bookshelf"
    if block not in allowed:
        local = old.split(":", 1)[-1]
        if local.endswith(("_log", "_wood")):
            block = "minecraft:dark_oak_log"
        elif local.endswith(("_glass", "_glass_pane")):
            block = "minecraft:cyan_stained_glass"
        elif local.endswith(("_brick", "_bricks", "_stone")):
            block = "minecraft:stone_bricks"
        elif local.endswith(("_planks", "_boards")):
            block = "minecraft:dark_oak_planks"
        else:
            return None
    if block != old:
        return nb.Compound({"Name": nb.String(block)})
    return entry


def import_model(source, mods, allowed):
    group, path = source
    glob, folder = SOURCES[group]
    jars = sorted(mods.glob(glob + "*.jar"))
    if len(jars) != 1:
        raise ValueError(f"Expected one local JAR for {group}, found {jars}")
    member = folder + path + ".nbt"
    with ZipFile(jars[0]) as jar:
        raw = jar.read(member)
    root = nb.File.parse(io.BytesIO(gzip.decompress(raw) if raw.startswith(b"\x1f\x8b") else raw))
    if "palette" not in root:
        root["palette"] = root["palettes"][0]
    palette, grid = template(root)
    floor = grid[:1]
    for index, entry in enumerate(palette):
        block = clean_state(entry, allowed)
        if block is None:
            grid[grid == index] = -1
        else:
            palette[index] = block
            if str(block["Name"]).removeprefix("minecraft:") in SUBSTRATE:
                floor[floor == index] = -1
    ys, zs, xs = np.where(grid >= 0)
    if not len(ys):
        raise ValueError(f"No usable structure cells in {member}")
    view = grid[ys.min():ys.max()+1, zs.min():zs.max()+1, xs.min():xs.max()+1].copy()
    if "/undead_crypt/" in member or "/catacombs/room/" in member:
        open_crypt_entrance(view)
    return packed(palette, view), f"{jars[0].name} · {member}"


def open_crypt_entrance(view):
    """Expose one air pocket in an isolated crypt module at walking height."""
    h, length, width = view.shape
    if h < 5 or length < 5 or width < 5:
        return
    best = None
    for candidate in (view, view[:, ::-1, :], view.transpose(0, 2, 1),
                      view.transpose(0, 2, 1)[:, ::-1, :]):
        _, run, span = candidate.shape
        for x in range(2, span - 2):
            for z in range(1, min(7, run - 1)):
                throat = candidate[1:4,z:z+2,x-1:x+2]
                if np.any(throat >= 0) or np.any(candidate[0,:z+2,x] < 0):
                    continue
                score = z*4 + abs(x-span//2)
                if best is None or score < best[0]:
                    best = score,candidate,z,x
                break
    if best is not None:
        _,candidate,z,x=best
        candidate[1:4,:z,x-1:x+2] = -1


def minecraft_blocks(client):
    prefix = "assets/minecraft/blockstates/"
    with ZipFile(client) as jar:
        return {"minecraft:" + name.removeprefix(prefix).removesuffix(".json")
                for name in jar.namelist() if name.startswith(prefix) and name.endswith(".json")}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--mods", type=Path, default=ROOT / "run/mods")
    default_client = Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"
    parser.add_argument("--minecraft-jar", type=Path, default=default_client)
    parser.add_argument("--output", type=Path, default=ROOT / "run/config/tpirateswg/smp-structures" / (LIBRARY + ".nbt"))
    parser.add_argument("--write-profiles", action="store_true", help="Update the tracked JSON from the reviewed layouts")
    args = parser.parse_args()

    allowed = minecraft_blocks(args.minecraft_jar)
    out = nb.File()
    profiles = []
    for island, contour, landmark, discoveries, cluster, inhabitants, loot in PROFILES:
        profile_specs = [landmark, *cluster, *discoveries]
        if not 5 <= len(discoveries) <= 8:
            raise ValueError(f"Invalid discovery count for {island}")
        for spec, source in profile_specs:
            name = spec["model"]
            if name in out:
                raise ValueError(f"Model reused across destinations: {name}")
            if isinstance(source, str):
                model, origin = DESIGNS[source](), "modelo autoral"
            else:
                model, origin = import_model(source, args.mods, allowed)
            names = {str(model["palette"][index]["Name"]) for index in set(map(int, model["states"]))}
            if names - allowed or len(model["pos"]) != len(set(map(int, model["pos"]))):
                raise ValueError(f"Unsupported or duplicate cells in {name}: {sorted(names - allowed)}")
            out[name] = model
            size = " x ".join(str(int(n)) for n in model["size"])
            print(f"{island} | {name} | {size} | {len(model['pos'])} | {origin}")
        profiles.append({"id": island, "library": LIBRARY, "contour": contour, "landmark": landmark[0],
                         "cluster": [p for p, _ in cluster], "discoveries": [p for p, _ in discoveries],
                         "pickDiscoveries": 0, "loot": "minecraft:chests/" + loot, "villagers": inhabitants})
    if args.write_profiles:
        PROFILE_PATH.write_text(json.dumps(profiles, indent=2) + "\n", encoding="utf-8")
    elif json.loads(PROFILE_PATH.read_text(encoding="utf-8")) != profiles:
        raise ValueError("The tracked profile JSON is out of sync")
    args.output.parent.mkdir(parents=True, exist_ok=True)
    temporary = args.output.with_suffix(".tmp")
    out.save(temporary, gzipped=True)
    temporary.replace(args.output)


if __name__ == "__main__":
    main()
