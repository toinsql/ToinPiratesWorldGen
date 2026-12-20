"""Build the local structure library for FLASH-SUP-2012-03.

Sources stay in the installed modpack and the author's Structure Pack.
Only the model library consumed by SmpModels is written.
"""

import argparse
from contextlib import ExitStack
import gzip
import io
import json
import math
from pathlib import Path
from zipfile import ZipFile

import nbtlib as nbt


DNT = "dungeons-and-taverns-v4.4.4.jar"
CREATE_SETTLEMENTS = "create_ltab-4.1.0.jar"
TREK = "t_and_t-fabric-neoforge-1.13.11.jar"
VOYAGER = "MoogsVoyagerStructures-1.21-5.0.14.jar"
ARISE = "DungeonsArise-1.21.1-2.1.68-release.jar"
CAVES = "alexscaves-2.0.10.jar"
MONUMENTS = "YungsBetterOceanMonuments-1.21.1-NeoForge-4.1.2.jar"
SPIRES = "sunken-spires-1.0.jar"
SEADWELLERS = "seadwellers-1.0.0-neoforge-1.21.1.jar"
CREATE = "create-1.21.1-6.0.10.jar"

ILLAGERS = "IllagerInvasion-v21.1.6-1.21.1-NeoForge.jar"
LUMINOUS = "LuminousNetherV1.3.3 0 NeoForge 1.21.1.jar"

BWG = "Oh-The-Biomes-Weve-Gone-NeoForge-2.6.4.jar"
SPELLBOOKS = "irons_spellbooks-1.21.1-3.16.3.jar"
SOARING = "MoogsSoaringStructures-1.21-2.1.2.jar"
CATACLYSM = "L_Ender's Cataclysm 1.21.1-3.33.jar"
NORDIC = "nordic_structures-1.7.2-neoforge-1.21.1.jar"
TREASURES = "treasures_of_the_dead-0.9.0-1.21.1.jar"

SOURCES = {
    # ilha_dos_magos
    "magos_academia": (DNT, "data/nova_structures/structure/witch_villa/plot/witch_villa_lobby_1.nbt"),
    "magos_dormitorio": (DNT, "data/nova_structures/structure/witch_villa/plot/witch_villa_large_house_1.nbt"),
    "magos_arquivo": (DNT, "data/nova_structures/structure/witch_villa/plot/witch_villa_house_medium_2.nbt"),
    "magos_aula_de_pocoes": (DNT, "data/nova_structures/structure/witch_villa/plot/witch_villa_outhouse_1.nbt"),
    "magos_jardim_de_estudos": (DNT, "data/nova_structures/structure/witch_villa/plot/witch_villa_side_garden_1.nbt"),
    "magos_observatorio": (CREATE_SETTLEMENTS, "data/create_ltab/structure/spruce/observatory.nbt"),
    "magos_torre_de_cartas": (TREK, "data/kaisyn/structure/outpost/towers/exclusives/tudor/base_plate.nbt"),
    "magos_ermida": (DNT, "data/nova_structures/structure/mangrove_witch_hut/mangrove_witch_hut_1.nbt"),
    "magos_cristal": (VOYAGER, "data/mvs/structure/crystal/base.nbt"),
    "magos_cais": (ARISE, "data/dungeons_arise/structure/fishing_hut/fishing_hut_main.nbt"),
    "magos_portal": (CREATE_SETTLEMENTS, "data/create_ltab/structure/ruins/ruin22.nbt"),

    # ilha_da_estrela
    "estrela_torre": (None, "whimsical-tower-crystal-capped-fantasy-watchtower.nbt"),
    "estrela_marco_torre": (CAVES, "data/alexscaves/structure/magnetic_ruins_5.nbt"),
    "estrela_marco_fonte": (CAVES, "data/alexscaves/structure/magnetic_ruins_6.nbt"),
    "estrela_marco_cruz": (CAVES, "data/alexscaves/structure/magnetic_ruins_7.nbt"),
    "estrela_marco_ponte": (CAVES, "data/alexscaves/structure/magnetic_ruins_8.nbt"),
    "estrela_marco_santuario": (CAVES, "data/alexscaves/structure/magnetic_ruins_9.nbt"),
    "estrela_ruina": (VOYAGER, "data/mvs/structure/ruins/statue_ruins.nbt"),

    # ilha_da_fonte
    "fonte_fonte_de_cobre": (None, "grand-deepslate-fountain.nbt"),
    "fonte_pavilhao": (CREATE_SETTLEMENTS, "data/create_ltab/structure/plains/watermill.nbt"),
    "fonte_gruta_mineral": (CREATE_SETTLEMENTS, "data/create_ltab/structure/cave_ruins/cave_ruin1.nbt"),
    "fonte_fissura": (VOYAGER, "data/mvs/structure/other_decoration/mine_with_campsite.nbt"),
    "fonte_nascente": (VOYAGER, "data/mvs/structure/well/rare_well/rare_well_upper.nbt"),
    "fonte_abrigo": (VOYAGER, "data/mvs/structure/other_decoration/campsite.nbt"),
    "fonte_poco": (CREATE_SETTLEMENTS, "data/create_ltab/structure/pillage/houses/plains_fountain_01.nbt"),

    # ilha_da_cachoeira
    "cachoeira_rochedo": (CREATE_SETTLEMENTS, "data/create_ltab/structure/water/ocean_remnant.nbt"),
    "cachoeira_torre_da_subida": (CREATE_SETTLEMENTS, "data/create_ltab/structure/spruce/fire_tower.nbt"),
    "cachoeira_abrigo": (DNT, "data/nova_structures/structure/tavern/tavern_house_spruce.nbt"),
    "cachoeira_remanso_ruina": (CREATE_SETTLEMENTS, "data/create_ltab/structure/water/ocean_remnant2.nbt"),
    "cachoeira_posto": (TREK, "data/kaisyn/structure/outpost/towers/flower_forest/base_plate.nbt"),
    "cachoeira_mirante": (TREK, "data/kaisyn/structure/village/forest_ruins/houses/forest_temple_1.nbt"),

    # ilha_de_poseidon
    "poseidon_templo": (MONUMENTS, "data/betteroceanmonuments/structure/parthenon/parthenon_0.nbt"),
    "poseidon_santuario_submerso": (SPIRES, "data/joshie/structure/ocean_shrine.nbt"),
    "poseidon_forja_submersa": (SPIRES, "data/joshie/structure/ocean_forge.nbt"),
    "poseidon_cripta": (SPIRES, "data/joshie/structure/ocean_temple.nbt"),
    "poseidon_anel_do_conduite": (SPIRES, "data/joshie/structure/conduit_ruins_3.nbt"),
    "poseidon_ossada": (SPIRES, "data/joshie/structure/prismarine_fossil_large.nbt"),
    "poseidon_fossil": (SPIRES, "data/joshie/structure/prismarine_fossil_1.nbt"),

    # ilha_das_sereias
    "sereias_pavilhao": (SEADWELLERS, "data/seadwellers/structure/shrine.nbt"),
    "sereias_terraco": (SEADWELLERS, "data/seadwellers/structure/terrace.nbt"),
    "sereias_banho": (SEADWELLERS, "data/seadwellers/structure/bath.nbt"),
    "sereias_estufa": (SEADWELLERS, "data/seadwellers/structure/greenhouse.nbt"),
    "sereias_salao": (SEADWELLERS, "data/seadwellers/structure/saloon.nbt"),
    "sereias_mirante": (SEADWELLERS, "data/seadwellers/structure/gazebo.nbt"),
    "sereias_lanternas": (SEADWELLERS, "data/seadwellers/structure/lanterns.nbt"),
    "sereias_estatua": (SEADWELLERS, "data/seadwellers/structure/statue.nbt"),
    "sereias_recife_arco": (SPIRES, "data/joshie/structure/conduit_ruins_2.nbt"),
    "sereias_toca": (SPIRES, "data/joshie/structure/city_ruins/house_2.nbt"),
    "sereias_outro_recife": (SPIRES, "data/joshie/structure/city_ruins/house_1.nbt"),

    # ilha_indigena
    "indigena_casa_de_encontro": (TREK, "data/kaisyn/structure/village/jungle_tribal/town_centers/jungle_meeting_point_2.nbt"),
    "indigena_casa_das_historias": (TREK, "data/kaisyn/structure/village/jungle_tribal/houses/jungle_library_1.nbt"),
    "indigena_cesteiros": (TREK, "data/kaisyn/structure/village/jungle_tribal/houses/jungle_small_house_2.nbt"),
    "indigena_oficina": (TREK, "data/kaisyn/structure/village/jungle_tribal/houses/jungle_toolsmith_1.nbt"),
    "indigena_oca_do_couro": (TREK, "data/kaisyn/structure/village/jungle_tribal/houses/jungle_leatherworker_1.nbt"),
    "indigena_pescadores": (TREK, "data/kaisyn/structure/village/jungle_tribal/houses/jungle_fisher_1.nbt"),
    "indigena_mirante_da_copa": (TREK, "data/kaisyn/structure/village/jungle_tribal/houses/jungle_cartographer_1.nbt"),
    "indigena_arco_e_flecha": (TREK, "data/kaisyn/structure/village/jungle_tribal/houses/jungle_fletcher_1.nbt"),
    "indigena_roca": (TREK, "data/kaisyn/structure/village/jungle_tribal/houses/jungle_small_farm_1.nbt"),
    "indigena_posto_da_enseada": (TREK, "data/kaisyn/structure/village/sparse_jungle_polynesian/houses/sparse_jungle_medium_house_1.nbt"),
    "indigena_embarcacao": (TREK, "data/kaisyn/structure/ships/village_ocean/pieces/small_ship/small_ship_2.nbt"),
    "indigena_santuario": (TREK, "data/kaisyn/structure/village/jungle_tribal/houses/jungle_temple_1.nbt"),

    # ilha_do_folclore
    "folclore_casa_do_bosque": (DNT, "data/nova_structures/structure/mangrove_witch_hut/mangrove_witch_hut_3.nbt"),
    "folclore_cabana_ribeirinha": (TREK, "data/kaisyn/structure/village/swamp_boat/houses/swamp_large_house_1.nbt"),
    "folclore_livros_da_mata": (TREK, "data/kaisyn/structure/village/swamp_boat/houses/swamp_library_1.nbt"),
    "folclore_santuario_alagado": (TREK, "data/kaisyn/structure/village/swamp_boat/houses/swamp_temple_1.nbt"),
    "folclore_desembarque": (TREK, "data/kaisyn/structure/village/swamp_boat/houses/swamp_fisher_1.nbt"),
    "folclore_toca_de_pedra": (DNT, "data/nova_structures/structure/jungle_ruin/jungle_ruins_house_smith.nbt"),
    "folclore_poco_encantado": (DNT, "data/minecraft/structure/village_swamp/swamp_village_cauldron.nbt"),

    # ilha_das_miragens
    "miragens_cogumelo_grande": (ARISE, "data/dungeons_arise/structure/mushroom_village/mushroom_village_house_big_0.nbt"),
    "miragens_torre_do_ilusionista": (ILLAGERS, "data/illagerinvasion/structure/illusioner_tower/tower_3.nbt"),
    "miragens_cogumelo_pendente": (ARISE, "data/dungeons_arise/structure/mushroom_village/mushroom_village_house_small_4.nbt"),
    "miragens_cogumelo_oco": (ARISE, "data/dungeons_arise/structure/mushroom_village/mushroom_village_house_small_6.nbt"),
    "miragens_cogumelo_duplo": (ARISE, "data/dungeons_arise/structure/mushroom_village/mushroom_village_house_small_3.nbt"),
    "miragens_portal_fungico": (LUMINOUS, "data/luminous_nether/structure/fungalportal1.nbt"),
    "miragens_santuario": (DNT, "data/nova_structures/structure/jungle_ruin/jungle_ruins_axolotl_2.nbt"),

    # ilha_de_cabeca_para_baixo
    "inversa_pinhao_de_pedra": (None, "witchisland-floating-witch-s-manor.nbt"),
    "inversa_fragmentos_suspensos": (VOYAGER, "data/mvs/structure/nature/floating_islands.nbt"),
    "inversa_caverna_de_cobre": (CREATE_SETTLEMENTS, "data/create_ltab/structure/ruins/ruin18.nbt"),
    "inversa_portao_partido": (CREATE_SETTLEMENTS, "data/create_ltab/structure/ruins/ruin1.nbt"),
    "inversa_ruina_de_calcita": (CREATE_SETTLEMENTS, "data/create_ltab/structure/ruins/ruin2.nbt"),
    "inversa_posto_da_costa": (TREK, "data/kaisyn/structure/outpost/towers/exclusives/nilotic/base_plate.nbt"),
    "inversa_acesso_da_mina": (CREATE_SETTLEMENTS, "data/create_ltab/structure/jungle/well_1.nbt"),

    # ilha_doce
    "doce_torre_de_alcacuz": (CAVES, "data/alexscaves/structure/licowitch_tower.nbt"),
    "doce_praca_dos_biscoitos": (CAVES, "data/alexscaves/structure/gingerbread_town_center.nbt"),
    "doce_casa_redonda": (CAVES, "data/alexscaves/structure/gingerbread_house_2.nbt"),
    "doce_casa_dos_confeitos": (CAVES, "data/alexscaves/structure/gingerbread_house_7.nbt"),
    "doce_biscoitaria": (CAVES, "data/alexscaves/structure/gingerbread_house_4.nbt"),
    "doce_cabana_1": (CAVES, "data/alexscaves/structure/gingerbread_house_0.nbt"),
    "doce_cabana_2": (CAVES, "data/alexscaves/structure/gingerbread_house_1.nbt"),
    "doce_cabana_3": (CAVES, "data/alexscaves/structure/gingerbread_house_3.nbt"),
    "doce_cabana_4": (CAVES, "data/alexscaves/structure/gingerbread_house_5.nbt"),
    "doce_cabana_5": (CAVES, "data/alexscaves/structure/gingerbread_house_6.nbt"),
    "doce_baliza_de_confeito": (CAVES, "data/alexscaves/structure/gingerbread_house_9.nbt"),

    # ilha_das_fontes_termais
    "termais_casa_de_banho": (TREK, "data/kaisyn/structure/village/flower_forest_japanese/houses/flower_forest_large_house_1.nbt"),
    "termais_deck_da_piscina": (TREK, "data/kaisyn/structure/village/flower_forest_japanese/houses/flower_forest_park_2.nbt"),
    "termais_pavilhao_do_vapor": (TREK, "data/kaisyn/structure/village/flower_forest_japanese/houses/flower_forest_temple_1.nbt"),
    "termais_lagoa_de_entrada": (TREK, "data/kaisyn/structure/village/flower_forest_japanese/houses/flower_forest_fisher_1.nbt"),
    "termais_abrigo_de_cedro": (TREK, "data/kaisyn/structure/village/flower_forest_japanese/houses/flower_forest_medium_house_1.nbt"),
    "termais_seixos_quentes": (TREK, "data/kaisyn/structure/village/flower_forest_japanese/houses/flower_forest_park_1.nbt"),
    "termais_vestuario": (TREK, "data/kaisyn/structure/village/flower_forest_japanese/houses/flower_forest_leatherworker_1.nbt"),

    # ilha_das_raizes_afogadas
    "raizes_porto_dos_canais": (BWG, "data/biomeswevegone/structure/village/swamp/houses/fisher_3.nbt"),
    "raizes_pescaria": (BWG, "data/biomeswevegone/structure/village/swamp/houses/fisher_2.nbt"),
    "raizes_abrigos_das_margens": (DNT, "data/nova_structures/structure/mangrove_witch_hut/mangrove_witch_hut_2.nbt"),
    "raizes_barco_das_raizes": (TREK, "data/kaisyn/structure/ships/village_ocean/pieces/small_ship/small_ship_1.nbt"),
    "raizes_pedras_do_remanso": (TREK, "data/kaisyn/structure/village/forest_ruins/houses/forest_fisher_1.nbt"),
    "raizes_cartas_de_navegacao": (TREK, "data/kaisyn/structure/village/swamp_boat/houses/swamp_cartographer_1.nbt"),
    "raizes_pequeno_refugio": (TREK, "data/kaisyn/structure/village/swamp_boat/houses/swamp_large_house_2.nbt"),

    # ilha_dos_camaleoes
    "camaleoes_ruina_velada": (DNT, "data/nova_structures/structure/jungle_ruin/jungle_ruins_temple3.nbt"),
    "camaleoes_santuario_da_copa": (DNT, "data/nova_structures/structure/jungle_ruin/jungle_ruins_temple1.nbt"),
    "camaleoes_estatua_oculta": (DNT, "data/nova_structures/structure/jungle_ruin/jungle_ruins_villayan_big.nbt"),
    "camaleoes_rochedo_vivo": (DNT, "data/nova_structures/structure/jungle_ruin/jungle_ruins_axolotl.nbt"),
    "camaleoes_arquivo_tomado": (DNT, "data/nova_structures/structure/jungle_ruin/jungle_ruins_house_library.nbt"),
    "camaleoes_camara_do_musgo": (DNT, "data/nova_structures/structure/jungle_ruin/jungle_ruins_temple2.nbt"),
    "camaleoes_pedra_do_artesao": (DNT, "data/nova_structures/structure/jungle_ruin/jungle_ruins_house_mason.nbt"),

    # ilha_do_eclipse
    "eclipse_sala_do_alinhamento": (None, "fantasy-underground-hall-with-eclipse-throne.nbt"),
    "eclipse_torre_ritual": (SPELLBOOKS, "data/irons_spellbooks/structure/pyromancer_tower/tower.nbt"),
    "eclipse_portal_de_obsidiana": (SOARING, "data/mss/structure/nether_portal.nbt"),
    "eclipse_camara_de_astros": (SPELLBOOKS, "data/irons_spellbooks/structure/catacombs/room_origin_arch.nbt"),
    "eclipse_estacao_de_registro": (SPELLBOOKS, "data/irons_spellbooks/structure/pyromancer_tower/cellar_dungeon/research.nbt"),
    "eclipse_cripta_lunar": (LUMINOUS, "data/luminous_nether/structure/graveyard.nbt"),
    "eclipse_atelier_do_eclipse": (SPELLBOOKS, "data/irons_spellbooks/structure/pyromancer_tower/cellar_dungeon/research_2.nbt"),

    # ilha_da_aurora_morta
    "aurora_obeliscos": (CATACLYSM, "data/cataclysm/structure/cursed_pyramid_obelisk1.nbt"),
    "aurora_obeliscos_fraturados": (CATACLYSM, "data/cataclysm/structure/cursed_pyramid_obelisk2.nbt"),
    "aurora_pilar_espectral": (SPELLBOOKS, "data/irons_spellbooks/structure/ice_spider_den/cavern/cavern_extension/broken_pillar_2.nbt"),
    "aurora_estilhacos_da_costa": (VOYAGER, "data/mvs/structure/ruins/stone_pillars.nbt"),
    "aurora_arco_quebrado": (CREATE_SETTLEMENTS, "data/create_ltab/structure/cave_ruins/cave_ruin3.nbt"),
    "aurora_poco_congelado": (SOARING, "data/mss/structure/frozen_pond.nbt"),
    "aurora_monolito_submerso": (DNT, "data/nova_structures/structure/trident_trials_monument/drowned_stage/pillar/pillar8.nbt"),

    # ilha_halloween
    "halloween_cemiterio": (DNT, "data/nova_structures/structure/remnant/graveyard.nbt"),
    "halloween_capela_da_colina": (BWG, "data/biomeswevegone/structure/village/pumpkin_patch/houses/pumpkin_patch_temple_4.nbt"),
    "halloween_casa_sombria": (BWG, "data/biomeswevegone/structure/village/pumpkin_patch/houses/pumpkin_patch_small_house_8.nbt"),
    "halloween_casa_das_bruxas": (BWG, "data/biomeswevegone/structure/village/pumpkin_patch/houses/pumpkin_patch_small_house_5.nbt"),
    "halloween_horta": (None, "Pumpkin_And_Melon_Patch-bloxelizer.nbt"),
    "halloween_mansao": (None, "Creepy_Cabin_(with_interior)-bloxelizer.nbt"),

    # ilha_dos_olhos
    "olhos_torre_do_vigia": (ILLAGERS, "data/illagerinvasion/structure/illusioner_tower/tower_2.nbt"),
    "olhos_idolo_das_raizes": (DNT, "data/nova_structures/structure/villayan/villayan_big.nbt"),
    "olhos_idolo_da_costa": (NORDIC, "data/nordic_structures/structure/vikingstatueplains1.nbt"),
    "olhos_idolo_de_espreita": (NORDIC, "data/nordic_structures/structure/vikingstatueloki.nbt"),
    "olhos_idolo_do_bosque": (NORDIC, "data/nordic_structures/structure/vikingstatuespruce1.nbt"),
    "olhos_ruina_do_mercador": (TREASURES, "data/treasures_of_the_dead/structure/skull_merchant_house.nbt"),
    "olhos_passagem_do_recife": (SEADWELLERS, "data/seadwellers/structure/portal.nbt"),
}

REMOVED = {
    "minecraft:air", "minecraft:cave_air", "minecraft:void_air",
    "minecraft:jigsaw", "minecraft:structure_block", "minecraft:structure_void",
    "minecraft:barrier", "minecraft:spawner", "minecraft:trial_spawner",
    "minecraft:command_block", "minecraft:chain_command_block",
    "minecraft:repeating_command_block",
    "alexscaves:frosted_gingerbread_door", "alexscaves:gingerbread_door",
    "luminous_nether:cult_flag_bottom", "luminous_nether:cult_flag_top",
    "luminous_nether:ghost_flag_bottom", "luminous_nether:ghost_flag_top",
}
REPLACED = {
    "minecraft:iron_chain": "minecraft:chain",
    "minecraft:waxed_lightning_rod": "minecraft:lightning_rod",
    "minecraft:dark_oak_shelf": "minecraft:bookshelf",
    "minecraft:spruce_shelf": "minecraft:bookshelf",
    "minecraft:pale_oak_fence": "minecraft:birch_fence",
    "minecraft:pale_oak_trapdoor": "minecraft:birch_trapdoor",
    "alexscaves:galena": "minecraft:polished_blackstone",
    "alexscaves:galena_bricks": "minecraft:polished_blackstone_bricks",
    "alexscaves:galena_brick_wall": "minecraft:polished_blackstone_brick_wall",
    "alexscaves:galena_brick_slab": "minecraft:polished_blackstone_brick_slab",
    "alexscaves:galena_brick_stairs": "minecraft:polished_blackstone_brick_stairs",
    "alexscaves:galena_slab": "minecraft:polished_blackstone_slab",
    "alexscaves:galena_stairs": "minecraft:polished_blackstone_stairs",
    "alexscaves:galena_iron_ore": "minecraft:crying_obsidian",
    "alexscaves:galena_pillar": "minecraft:polished_basalt",
    "alexscaves:packed_galena": "minecraft:obsidian",
    "alexscaves:energized_galena_scarlet": "minecraft:crying_obsidian",
    "alexscaves:metal_barrel": "minecraft:barrel",
    "alexscaves:metal_rebar": "minecraft:iron_bars",
    "alexscaves:metal_scaffolding": "minecraft:oxidized_copper_grate",
    "alexscaves:scarlet_magnet": "minecraft:amethyst_block",
    "alexscaves:azure_magnet": "minecraft:amethyst_block",
    "alexscaves:scarlet_neodymium_pillar": "minecraft:purple_glazed_terracotta",
    "alexscaves:azure_neodymium_pillar": "minecraft:magenta_glazed_terracotta",
    "alexscaves:magnetic_activator": "minecraft:sea_lantern",
    "alexscaves:scrap_metal": "minecraft:tinted_glass",
    "alexscaves:scrap_metal_plate": "minecraft:polished_blackstone_pressure_plate",
    "create:peculiar_bell": "minecraft:bell",
    "minecraft:pale_moss_block": "minecraft:moss_block",
    "minecraft:pale_oak_leaves": "minecraft:dark_oak_leaves",
    "minecraft:pale_oak_log": "minecraft:dark_oak_log",
    "irons_spellbooks:armor_pile": "minecraft:cauldron",
    "irons_spellbooks:book_stack": "minecraft:chiseled_bookshelf",
    "irons_spellbooks:inscription_table": "minecraft:enchanting_table",
    "irons_spellbooks:wisewood_bookshelf": "minecraft:bookshelf",
    "irons_spellbooks:wisewood_chiseled_bookshelf": "minecraft:chiseled_bookshelf",
    "luminous_nether:ash_brick_slab": "minecraft:polished_blackstone_brick_slab",
    "luminous_nether:ash_brick_stairs": "minecraft:polished_blackstone_brick_stairs",
    "luminous_nether:ash_bricks": "minecraft:polished_blackstone_bricks",
    "luminous_nether:ash_wall_candle": "minecraft:soul_lantern",
    "luminous_nether:cracked_ash_bricks": "minecraft:cracked_polished_blackstone_bricks",
    "luminous_nether:ghostly_loot_vase": "minecraft:decorated_pot",
    "luminous_nether:solid_ash": "minecraft:gray_terracotta",
    "treasures_of_the_dead:skull_merchant_table": "minecraft:cartography_table",
    "minecraft:grass": "minecraft:short_grass",
    "luminous_nether:chiseled_fungirrack_bricks": "minecraft:chiseled_polished_blackstone",
    "luminous_nether:decorative_fungirrack_brick": "minecraft:polished_blackstone_bricks",
    "luminous_nether:fungirrack_brick": "minecraft:polished_blackstone_bricks",
    "luminous_nether:fungirrack_lamp": "minecraft:shroomlight",
    "luminous_nether:fungirrack_slab": "minecraft:polished_blackstone_brick_slab",
    "luminous_nether:fungirrack_stairs": "minecraft:polished_blackstone_brick_stairs",
    "luminous_nether:golden_fungi": "minecraft:warped_fungus",
    "luminous_nether:golden_nylium": "minecraft:warped_nylium",
    "luminous_nether:goldgrass": "minecraft:warped_roots",
    "luminous_nether:loot_vase": "minecraft:decorated_pot",
    "luminous_nether:loot_vase_2": "minecraft:decorated_pot",
    "luminous_nether:loot_vase_3": "minecraft:decorated_pot",
    "alexscaves:cake_layer": "minecraft:white_terracotta",
    "alexscaves:candy_cane": "minecraft:red_terracotta",
    "alexscaves:candy_cane_pole": "minecraft:red_stained_glass_pane",
    "alexscaves:chiseled_candy_cane_block": "minecraft:white_glazed_terracotta",
    "alexscaves:conversion_crucible": "minecraft:cauldron",
    "alexscaves:large_peppermint": "minecraft:red_glazed_terracotta",
    "alexscaves:small_peppermint": "minecraft:red_glazed_terracotta",
    "alexscaves:licoroot": "minecraft:dark_oak_fence",
    "alexscaves:licoroot_sprout": "minecraft:flowering_azalea",
    "alexscaves:licoroot_vine": "minecraft:weeping_vines",
    "alexscaves:rock_candy_pink": "minecraft:pink_stained_glass",
    "alexscaves:rock_candy_purple": "minecraft:purple_stained_glass",
    "alexscaves:sweet_puff": "minecraft:white_wool",
    "alexscaves:block_of_vanilla_frosting": "minecraft:smooth_quartz",
    "alexscaves:frosted_gingerbread_block": "minecraft:orange_terracotta",
    "alexscaves:frosted_gingerbread_brick_slab": "minecraft:smooth_red_sandstone_slab",
    "alexscaves:frosted_gingerbread_brick_stairs": "minecraft:smooth_red_sandstone_stairs",
    "alexscaves:frosted_gingerbread_brick_wall": "minecraft:red_sandstone_wall",
    "alexscaves:gingerbarrel": "minecraft:barrel",
    "alexscaves:gingerbread_block": "minecraft:brown_terracotta",
    "alexscaves:gingerbread_brick_slab": "minecraft:mud_brick_slab",
    "alexscaves:gingerbread_brick_wall": "minecraft:mud_brick_wall",
    "alexscaves:gingerbread_stairs": "minecraft:mud_brick_stairs",
    "alexscaves:sundrop": "minecraft:shroomlight",
    "alexscaves:sweetberry_ice_cream": "minecraft:pink_wool",
    "alexscaves:wafer_cookie_block": "minecraft:birch_planks",
    "alexscaves:wafer_cookie_slab": "minecraft:birch_slab",
    "alexscaves:wafer_cookie_stairs": "minecraft:birch_stairs",
    "alexscaves:wafer_cookie_wall": "minecraft:sandstone_wall",
}
# Material changes for installed templates that already have suitable geometry.
ARCHITECTURE = {
    "magos": {
        "minecraft:cobbled_deepslate": "minecraft:dark_prismarine",
    },
    "sereias": {
        "minecraft:stone": "minecraft:smooth_quartz",
        "minecraft:mossy_stone_bricks": "minecraft:prismarine_bricks",
        "minecraft:mossy_cobblestone": "minecraft:prismarine",
        "minecraft:cracked_stone_bricks": "minecraft:calcite",
        "minecraft:black_stained_glass": "minecraft:light_blue_stained_glass",
        "minecraft:dead_brain_coral_block": "minecraft:pink_terracotta",
    },
}
PROFILE = (
    Path(__file__).resolve().parents[1]
    / "src/main/resources/data/tpirateswg/outer_seas/ilha_03.json"
)


def blockstates(archive, namespace):
    folder = f"assets/{namespace}/blockstates/"
    return {
        f"{namespace}:{name[len(folder):-5]}"
        for name in archive.namelist()
        if name.startswith(folder) and name.endswith(".json")
    }


def read_template(raw):
    if raw.startswith(b"\x1f\x8b"):
        raw = gzip.decompress(raw)
    return nbt.File.parse(io.BytesIO(raw))


def furnish_magos_dormitory(positions, palette):
    rooms = ((3, 3, 3), (3, 3, 6), (3, 3, 9), (3, 3, 12),
             (34, 3, 11), (34, 3, 14))
    floor_blocks = {"minecraft:spruce_planks", "minecraft:oak_planks"}
    by_index = {index: state for index, state in palette.values()}
    for x, y, z in rooms:
        for part, bx in (("head", x), ("foot", x + 1)):
            bed_pos = (bx, y, z)
            floor_index = positions.get((bx, y - 1, z))
            if bed_pos in positions or (bx, y + 1, z) in positions or floor_index is None:
                raise ValueError(f"magos_dormitorio: changed bed clearance at {bed_pos}")
            if str(by_index[floor_index]["Name"]) not in floor_blocks:
                raise ValueError(f"magos_dormitorio: changed bed floor at {bed_pos}")
            state = nbt.Compound({
                "Name": nbt.String("minecraft:light_blue_bed"),
                "Properties": nbt.Compound({
                    "facing": nbt.String("west"),
                    "occupied": nbt.String("false"),
                    "part": nbt.String(part),
                }),
            })
            key = state.snbt()
            if key not in palette:
                palette[key] = (len(palette), state)
            positions[bed_pos] = palette[key][0]


def convert(template, model, known, substitutions):
    bounds = tuple(map(int, template["size"]))
    entries = template.get("palette")
    if entries is None:
        entries = template["palettes"][0]
    architecture = ARCHITECTURE.get(model.split("_", 1)[0], {})
    positions = {}
    palette = {}
    discarded = set()

    for cell in template["blocks"]:
        original = entries[int(cell["state"])]
        name = str(original["Name"])
        if name in REMOVED:
            continue
        replacement = architecture.get(name) or REPLACED.get(name)
        if name not in known and replacement is None:
            discarded.add(name)
            continue
        x, y, z = map(int, cell["pos"])
        if not all(0 <= p < dim for p, dim in zip((x, y, z), bounds, strict=True)):
            raise ValueError(f"{model}: invalid source position {(x, y, z)} in {bounds}")
        if (x, y, z) in positions:
            raise ValueError(f"{model}: duplicate cell {(x, y, z)}")
        state = original
        if replacement:
            if replacement not in known:
                raise ValueError(f"{model}: unknown replacement {replacement}")
            state = nbt.Compound({"Name": nbt.String(replacement)})
            substitutions.add(f"{name} -> {replacement}")
        key = state.snbt()
        if key not in palette:
            palette[key] = (len(palette), state)
        positions[x, y, z] = palette[key][0]

    if discarded:
        raise ValueError(f"{model}: review unsupported blocks {', '.join(sorted(discarded))}")
    if not positions:
        raise ValueError(f"{model}: no usable blocks")

    if model == "magos_dormitorio":
        furnish_magos_dormitory(positions, palette)

    if model == "poseidon_templo":
        if bounds != (50, 24, 25):
            raise ValueError(f"{model}: review trident layout for new temple bounds {bounds}")
        trident = poseidon_trident()
        for x in range(-17, -7):
            for z in range(-2, 3):
                trident.setdefault((x, 0, z), "dark_prismarine")
                trident.setdefault((x, 1, z), "prismarine_brick_slab")
        for (x, y, z), block in trident.items():
            point = (x + 67, y, z + 12)
            if point in positions:
                raise ValueError(f"{model}: trident overlaps the temple at {point}")
            positions[point] = generated_palette_entry(block, palette, known)

    axes = list(zip(*positions, strict=True))
    x0, y0, z0 = map(min, axes)
    width, height, length = [max(values) - min(values) + 1 for values in axes]
    if max(width, height, length) > 256:
        raise ValueError(f"{model}: exceeds SmpModels bound")
    encoded = [
        ((y - y0) * length * width + (z - z0) * width + x - x0, index)
        for (x, y, z), index in positions.items()
    ]
    encoded.sort()
    return nbt.Compound({
        "size": nbt.IntArray([width, height, length]),
        "pos": nbt.IntArray([pos for pos, _ in encoded]),
        "states": nbt.IntArray([index for _, index in encoded]),
        "palette": nbt.List[nbt.Compound](state for _, state in palette.values()),
    })


def carved_pumpkin():
    """A walkable carving based on the pumpkin drawn on notebook sheet 181734."""
    width, height, length = 53, 43, 49
    cx, cz = (width - 1) / 2, (length - 1) / 2
    palette = [
        "orange_terracotta", "orange_concrete", "cut_red_sandstone",
        "brown_terracotta", "stripped_dark_oak_log", "green_terracotta",
        "yellow_stained_glass", "shroomlight", "spruce_planks", "barrel",
    ]
    cells = {}
    for y in range(37):
        for z in range(2, length - 2):
            for x in range(1, width - 1):
                dx, dz = (x - cx) / 25, (z - cz) / 22
                angle = math.atan2(dz, dx)
                rib = math.cos(angle * 12)
                body = (dx * dx + dz * dz) / (0.94 + 0.06 * rib) ** 2
                surface = body + ((y - 18) / 18) ** 2
                eye = 20 <= y <= 27 and abs(abs(x - cx) - 9) <= (27 - y) * 0.53 + 1
                grin = abs(x - cx) <= 13 and 9 <= y <= 13 + abs(x - cx) / 3
                entrance = abs(x - cx) <= 2 and 5 <= y <= 14
                if z < cz - 10 and (eye or grin or entrance):
                    if eye and z == int(cz) - 13:
                        cells[x, y, z] = 6
                    continue
                if surface <= 1 and (surface >= 0.8 or y in (3, 4)):
                    cells[x, y, z] = 8 if y == 4 and surface < 0.8 else (
                        0 if rib > 0.35 else 1 if rib > -0.45 else 2)
    for y in range(34, height):
        stem_x = int(cx) + (y - 34) // 3
        for z in range(int(cz) - 2, int(cz) + 3):
            for x in range(stem_x - 2, stem_x + 3):
                if abs(x - stem_x) + abs(z - cz) <= 3:
                    cells[x, y, z] = 4 if x == stem_x - 1 else 5
    for x in range(int(cx) - 2, int(cx) + 3):
        for z in range(3, int(cz)):
            cells[x, 4, z] = 8
        for y in range(4):
            cells[x, y, 4] = 3
    for x in (int(cx) - 9, int(cx) + 9):
        for y in (20, 22, 24, 26):
            cells[x, y, int(cz) - 12] = 7
    cells[int(cx), 5, int(cz) + 8] = 9
    return nbt.Compound({
        "size": nbt.List[nbt.Int]([width, height, length]),
        "palette": nbt.List[nbt.Compound](
            nbt.Compound({"Name": nbt.String(f"minecraft:{name}")}) for name in palette
        ),
        "blocks": nbt.List[nbt.Compound](
            nbt.Compound({"pos": nbt.List[nbt.Int]([x, y, z]), "state": nbt.Int(index)})
            for (x, y, z), index in cells.items()
        ),
    })


WATERFALL = ("water", {"level": "8"})
WATER_SOURCE = "water"


def generated_palette_entry(block, palette, known):
    name, properties = (block, {}) if isinstance(block, str) else block
    name = f"minecraft:{name}"
    if name not in known:
        raise ValueError(f"Unknown generated block {name}")
    state = nbt.Compound({"Name": nbt.String(name)})
    if properties:
        state["Properties"] = nbt.Compound({
            key: nbt.String(value) for key, value in properties.items()
        })
    key = state.snbt()
    if key not in palette:
        palette[key] = (len(palette), state)
    return palette[key][0]


def generated_template(cells, known):
    axes = list(zip(*cells, strict=True))
    origin = tuple(map(min, axes))
    size = [max(values) - low + 1 for values, low in zip(axes, origin, strict=True)]
    palette = {}
    blocks = []
    for point, block in cells.items():
        position = [v - low for v, low in zip(point, origin, strict=True)]
        state = generated_palette_entry(block, palette, known)
        blocks.append(nbt.Compound({
            "pos": nbt.List[nbt.Int](position),
            "state": nbt.Int(state),
        }))
    return nbt.Compound({
        "size": nbt.List[nbt.Int](size),
        "palette": nbt.List[nbt.Compound](state for _, state in palette.values()),
        "blocks": nbt.List[nbt.Compound](blocks),
    })


def mineral_terraces():
    cells = {}
    terraces = (
        (-2, 12, 2, 18, 9),
        (1, 0, 7, 15, 9),
        (-2, -12, 12, 12, 8),
    )
    for cx, cz, floor, rx, rz in terraces:
        for z in range(cz - rz - 2, cz + rz + 3):
            for x in range(cx - rx - 2, cx + rx + 3):
                edge = ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2
                variation = 0.07 * math.sin(x * 0.64 + z * 0.51)
                if edge > 1.29 + variation:
                    continue
                inner = edge < 0.72 + variation
                if edge > 0.98 + variation:
                    top = min(floor + 1, max(0, round((1.29 + variation - edge) * 21)))
                else:
                    top = floor if inner else floor + 2 + (x + z) % 2
                for y in range(top + 1):
                    if y == top and not inner:
                        cells[x, y, z] = "smooth_quartz" if (x - z) % 5 == 0 else "calcite"
                    else:
                        cells[x, y, z] = "calcite" if (x + 2 * z + y) % 5 else "white_terracotta"
    for cx, cz, floor, rx, rz in terraces:
        for z in range(cz - rz, cz + rz + 1):
            for x in range(cx - rx, cx + rx + 1):
                edge = ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2
                if edge < 0.68 + 0.07 * math.sin(x * 0.64 + z * 0.51):
                    if (x, floor + 2, z) not in cells:
                        cells[x, floor + 1, z] = WATER_SOURCE
    # Join the three basins in series through short stone-lined spillways.
    for cx, cz, top, bottom in ((-2, -12, 13, 8), (0, 0, 8, 3)):
        for offset in range(5, 11):
            z = cz + offset
            for x in range(cx - 2, cx + 3):
                for y in range(bottom - 1, top + 2):
                    if x in (cx - 2, cx + 2) or y == bottom - 1:
                        cells[x, y, z] = "calcite"
                    elif y == top and offset <= 8:
                        cells[x, y, z] = WATER_SOURCE
                    elif y < top and offset >= 8:
                        cells[x, y, z] = WATERFALL
    # A continuous dry ledge and stair approach runs up the eastern bank.
    for z in range(-20, 23):
        y = min(16, max(0, (23 - z) // 2))
        ridge = 18 - max(0, (7 - z) // 6) + round(1.3 * math.sin(z * 0.23))
        for x in range(ridge - 1, ridge + 3):
            for support_y in range(y):
                # Step the approach into the rock with a thinner outer edge.
                inner_edge = ridge - 1
                if x <= inner_edge + (y - support_y) // 3:
                    cells[x, support_y, z] = "calcite"
            cells[x, y, z] = "smooth_quartz"
        if z % 7 == 0:
            cells[ridge + 2, y + 1, z] = "sea_lantern"
    return cells


def coastal_waterfall():
    cells = {}
    for y in range(46):
        for z in range(-23, 10):
            for x in range(-24, 25):
                tapered_x = 24 - y * 0.21 + 2 * math.sin(z * 0.35)
                tapered_z = 17 - y * 0.14
                mass = (x / tapered_x) ** 2 + ((z + 7) / tapered_z) ** 2
                rough = 0.11 * math.sin(x * 0.63 + y * 0.31) + 0.07 * math.cos(z * 0.85)
                crown = 39 + round(5 * math.sin(x * 0.22) * math.cos(z * 0.19) + 3 * math.sin(z * 0.31))
                if y > crown and z < 5:
                    continue
                if mass > 1 + rough:
                    continue
                if abs(x) <= 4 and z >= 6 and y < 41:
                    continue
                if abs(x) <= 7 and 0 <= z <= 8 and 5 <= y <= 10:
                    continue
                wet = abs(x) <= 7 and z >= 3
                if (y in (16, 27, 39) or y == crown) and not wet:
                    material = "moss_block"
                elif wet:
                    material = "tuff" if (x - z + y) % 4 else "mossy_cobblestone"
                else:
                    material = ("stone", "andesite", "tuff", "mossy_cobblestone")[(x + 3*z + y//4) % 4]
                cells[x, y, z] = material
    # Put the water in the open so the upper lip and sea contact remain visible.
    for x in range(-4, 5):
        for z in range(1, 10):
            cells[x, 41, z] = "tuff"
            cells[x, 42, z] = WATER_SOURCE
        for y in range(42):
            cells[x, y, 10] = WATERFALL
            if abs(x) <= 2:
                cells[x, y, 11] = WATERFALL
        cells[x, 42, 10] = WATER_SOURCE

    for z in range(0, 10):
        for x in (-5, 5):
            for y in (41, 42, 43):
                cells[x, y, z] = "mossy_cobblestone"
    for x in range(-5, 6):
        cells[x, 42, 0] = "tuff"
    for x, z in ((-10, -12), (8, -13), (13, -6)):
        base = max((y for xx, y, zz in cells if xx == x and zz == z), default=0)
        for y in range(base + 1, base + 4):
            cells[x, y, z] = "oak_log"
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                if dx * dx + dz * dz <= 5:
                    cells[x + dx, base + 4, z + dz] = ("oak_leaves", {"persistent": "true"})
        cells[x, base + 5, z] = ("oak_leaves", {"persistent": "true"})

    for x in range(-6, 12):
        for z in range(7, 10):
            cells[x, 4, z] = "mossy_cobblestone"
    for x in range(8, 11):
        cells[x, 3, 10] = ("spruce_stairs", {"facing": "north"})
    cells[-4, 5, 2] = "barrel"
    cells[-3, 6, 2] = "sea_lantern"

    for x in range(9, 23):
        for z in range(10, 24):
            cells[x, 2, z] = "spruce_planks"
    for x, z in ((9, 10), (22, 10), (9, 22), (22, 22), (15, 22)):
        for y in range(3):
            cells[x, y, z] = "stripped_spruce_log"
    for x in range(13, 18):
        cells[x, 1, 23] = ("spruce_stairs", {"facing": "north"})
        cells[x, 0, 24] = ("spruce_stairs", {"facing": "north"})
    # Climb past two observation landings to a ledge beside the source pool.
    for y in range(3, 43):
        cells[14, y, 8] = "stripped_spruce_log"
        if y not in (15, 29):
            cells[14, y, 9] = ("ladder", {"facing": "south"})
    for y in (15, 29, 42):
        for x in range(14, 20):
            for z in range(9, 13):
                if x != 14 or z != 9:
                    cells[x, y, z] = "spruce_planks"
            cells[x, y + 1, 12] = "spruce_fence"
        cells[19, y + 1, 10] = "lantern"
        if y < 42:
            cells[14, y, 9] = ("ladder", {"facing": "south"})
    for x in range(5, 15):
        cells[x, 42, 9] = "spruce_planks"
    return cells


def poseidon_trident():
    cells = {}
    for x in range(-10, 11):
        for z in range(-5, 6):
            border = abs(x) >= 9 or abs(z) >= 4
            if (x / 11) ** 2 + (z / 6) ** 2 <= 1:
                for y in range(3 if border else 5):
                    cells[x, y, z] = "dark_prismarine" if border else "prismarine_bricks"
    for x in range(-3, 4):
        for z in range(-1, 2):
            for y in range(5, 7):
                cells[x, y, z] = "gold_block"
    for y in range(7, 59):
        lean = (y - 6) // 15
        radius = 1 if y < 55 else 0
        for x in range(lean - radius, lean + radius + 1):
            for z in range(-radius, radius + 1):
                cells[x, y, z] = "prismarine_bricks" if z <= 0 else "dark_prismarine"
        if y in (10, 31, 40, 54, 57):
            cells[lean, y, 1 if radius else 0] = "gold_block"
    for direction in (-1, 1):
        # The curved shoulders rise into two tapered outer prongs.
        for y in range(32, 56):
            t = (y - 32) / 23
            bend = math.sin(t * math.pi / 2)
            x0 = 2 + direction * round(13 * bend)
            for x in range(x0 - (1 if y < 53 else 0), x0 + (2 if y < 53 else 1)):
                for z in range(-1, 2):
                    cells[x, y, z] = "prismarine" if z <= 0 else "dark_prismarine"
            if y in (41, 50, 54):
                cells[x0, y, 1] = "gold_block"
            if y in (40, 48):
                cells[x0, y, 0] = "sea_lantern"
    for x in range(-8, 13):
        y = 35 + abs(x - 2) // 4
        cells[x, y, 0] = "prismarine_bricks"
        cells[x, y, 1] = "dark_prismarine"
    return cells


def coral_arch(outer_radius, crown, warm):
    cells = {}
    colors = (
        ("pink_terracotta", "magenta_concrete", "orange_terracotta", "pink_concrete", "red_terracotta")
        if warm else
        ("cyan_terracotta", "light_blue_concrete", "purple_terracotta", "magenta_terracotta", "blue_concrete")
    )
    # Real coral grows in small wet pockets at the springings. Solid colored blocks form the dry crown.
    wet_coral = ("brain_coral_block", "fire_coral_block") if warm else ("tube_coral_block", "bubble_coral_block")
    for base_x in (-outer_radius, outer_radius):
        for z in range(-7, 8):
            for x in range(base_x - 4, base_x + 5):
                if ((x - base_x) / 5) ** 2 + (z / 7) ** 2 > 1:
                    continue
                cells[x, 0, z] = "calcite"
                if abs(z) <= 4 and abs(x - base_x) <= 3:
                    cells[x, 1, z] = (wet_coral[(x + z) % 2] if (x - z) % 4 == 0
                                      else WATER_SOURCE)
                else:
                    cells[x, 1, z] = "prismarine" if (x + z) % 3 == 0 else "calcite"
        for x in (base_x - 1, base_x + 1):
            cells[x, 2, 3] = "sea_lantern"

    for x in range(-outer_radius - 4, outer_radius + 5):
        for y in range(2, crown + 6):
            for z in range(-6, 7):
                curve = math.sqrt((x / outer_radius) ** 2 + ((y - 2) / crown) ** 2)
                taper = 0.16 + 0.035 * math.sin(y + x * 0.8 + z)
                if abs(curve - 1) >= taper or abs(z) > 5 - y * 0.08 + math.sin(x * 0.52):
                    continue
                cells[x, y, z] = colors[(x // 4 + y // 4 + z // 3) % len(colors)]
    for branch, x0 in enumerate((-outer_radius, -outer_radius + 6, outer_radius - 6, outer_radius)):
        start = 6 if branch in (0, 3) else crown - 7
        direction = -1 if x0 < 0 else 1
        for step in range(7):
            y = start + step
            x = x0 + direction * step // 2
            for spread in range(-1, 2):
                cells[x + spread, y, 4] = colors[(branch + step // 2) % len(colors)]
            if step == 5:
                cells[x, y, 5] = "sea_lantern"
    return cells


def find_jar(mods, name):
    for folder in mods:
        path = folder / name
        if path.is_file():
            return path
    raise FileNotFoundError(f"{name} was not found in {', '.join(map(str, mods))}")


def build(mods, pack, vanilla, output):
    profiles = json.loads(PROFILE.read_text(encoding="utf-8"))
    ids = {profile["id"] for profile in profiles}
    wanted = [
        piece["model"]
        for profile in profiles
        for piece in [profile["landmark"], *profile["cluster"], *profile["discoveries"]]
    ]
    if len(ids) != len(profiles) or len(set(wanted)) != len(wanted):
        raise ValueError("Duplicate surface island or structure")
    generated = {"halloween_abobora_do_caderno": carved_pumpkin}
    built = {
        "fonte_terracos_minerais": mineral_terraces,
        "cachoeira_falesia_da_queda": coastal_waterfall,
        "sereias_arco_de_coral_quente": lambda: coral_arch(17, 24, True),
        "sereias_arco_de_coral_frio": lambda: coral_arch(16, 22, False),
    }
    expected_models = SOURCES.keys() | generated.keys() | built.keys()
    if set(wanted) != expected_models:
        raise ValueError(f"Profile and source mismatch: {set(wanted) ^ expected_models}")

    with ExitStack() as stack:
        archives = {jar: stack.enter_context(ZipFile(find_jar(mods, jar)))
                    for jar in sorted({jar for jar, _ in SOURCES.values() if jar} | {CREATE})}
        known = blockstates(stack.enter_context(ZipFile(vanilla)), "minecraft")
        known |= blockstates(archives[CREATE], "create")
        known |= blockstates(archives[BWG], "biomeswevegone")
        if "minecraft:stone" not in known:
            raise ValueError(f"No Minecraft block registry in {vanilla}")
        library = nbt.File()
        substitutions = set()
        for name in wanted:
            if name in built:
                library[name] = convert(generated_template(built[name](), known), name, known, substitutions)
                continue
            if name in generated:
                library[name] = convert(generated[name](), name, known, substitutions)
                continue
            jar, member = SOURCES[name]
            raw = archives[jar].read(member) if jar else (pack / member).read_bytes()
            library[name] = convert(read_template(raw), name, known, substitutions)
        for name, model in library.items():
            print(name, "×".join(map(str, map(int, model["size"]))), len(model["pos"]))
        if substitutions:
            print("Substitutions:", ", ".join(sorted(substitutions)))
        print(f"{len(library)} models, {len(profiles)} profiles, zero unknown block IDs")

        output.parent.mkdir(parents=True, exist_ok=True)
        temporary = output.with_suffix(".nbt.tmp")
        library.save(temporary, gzipped=True)
        temporary.replace(output)


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("--mods", type=Path, action="append", required=True, help="installed JAR folder, repeatable")
    cli.add_argument("--pack", type=Path, required=True)
    cli.add_argument("--vanilla", type=Path, required=True)
    cli.add_argument("--output", type=Path, required=True)
    build(**vars(cli.parse_args()))
