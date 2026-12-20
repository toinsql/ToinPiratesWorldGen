"""Build the private, 1.21.1-compatible structure library for ilha-05."""

import argparse
from collections import Counter
import gzip
import hashlib
import io
import json
from math import tau
from pathlib import Path
import zipfile

import nbtlib as nb
import numpy as np

from smp_kingdom import packed, state, template

ROOT = Path(__file__).resolve().parents[1]
PROFILE = ROOT / "src/main/resources/data/tpirateswg/outer_seas/ilha_05.json"
LIBRARY = "outer_ilha_05"
BLOCKSTATES = "assets/minecraft/blockstates/"
OMIT = {
    "air", "cave_air", "void_air", "structure_void", "jigsaw", "structure_block",
    "barrier", "spawner", "command_block", "chain_command_block", "repeating_command_block",
    "light", "bedrock", "water", "lava", "tnt", "pale_moss_carpet",
}
KNOWN_REPLACEMENTS = {
    "iron_chain": "chain", "short_dry_grass": "dead_bush", "tall_dry_grass": "dead_bush",
    "bush": "fern", "firefly_bush": "glow_lichen", "leaf_litter": "brown_carpet",
    "pale_oak_log": "birch_log", "pale_oak_planks": "birch_planks", "pale_moss_block": "moss_block",
    "create:brass_block": "cut_copper", "create:copper_casing": "waxed_exposed_cut_copper",
    "create:brass_casing": "waxed_cut_copper", "create:industrial_iron_block": "iron_block",
    "create:andesite_casing": "polished_andesite", "create:framed_glass": "glass",
    "create:framed_glass_pane": "glass_pane",
    "alexscaves:galena": "deepslate", "alexscaves:galena_bricks": "deepslate_bricks",
    "alexscaves:scarlet_neodymium_pillar": "red_terracotta",
    "alexscaves:azure_neodymium_pillar": "cyan_terracotta",
    "alexscaves:scarlet_neodymium_node": "redstone_block",
    "alexscaves:azure_neodymium_node": "lapis_block",
    "alexscaves:galena_iron_ore": "deepslate_iron_ore", "alexscaves:packed_galena": "polished_deepslate",
    "alexscaves:galena_pillar": "polished_basalt", "alexscaves:galena_slab": "polished_deepslate_slab",
    "alexscaves:galena_stairs": "polished_deepslate_stairs",
    "alexscaves:galena_brick_stairs": "deepslate_brick_stairs", "alexscaves:galena_brick_wall": "deepslate_brick_wall",
    "alexscaves:energized_galena_scarlet": "redstone_block", "alexscaves:scarlet_magnet": "lodestone",
    "alexscaves:magnetic_activator": "lightning_rod", "alexscaves:scrap_metal": "weathered_cut_copper",
    "alexscaves:scrap_metal_plate": "iron_block", "alexscaves:metal_scaffolding": "iron_bars",
    "alexscaves:metal_rebar": "chain", "alexscaves:metal_barrel": "barrel",
    "alexscaves:smooth_bone": "bone_block", "alexscaves:thin_bone": "bone_block",
    "alexscaves:smooth_bone_slab": "smooth_quartz_slab", "alexscaves:smooth_bone_stairs": "smooth_quartz_stairs",
    "alexscaves:smooth_bone_wall": "diorite_wall", "alexscaves:bone_ribs": "bone_block",
    "alexscaves:bone_nodule": "calcite", "hybrid-aquatic:bone_stairs": "smooth_quartz_stairs",
    "alexscaves:radrock": "tuff", "alexscaves:acidic_radrock": "moss_block",
    "alexscaves:radrock_bricks": "tuff_bricks", "alexscaves:cinder_block": "polished_tuff",
    "alexscaves:cinder_block_slab": "polished_tuff_slab",
    "alexscaves:rusty_scaffolding": "iron_bars", "alexscaves:rusty_rebar": "chain",
    "alexscaves:rusty_scrap_metal": "exposed_cut_copper", "alexscaves:rusty_scrap_metal_plate": "cut_copper",
    "alexscaves:waste_drum": "barrel", "alexscaves:acid": "lime_stained_glass",
    "alexscaves:galena_brick_slab": "deepslate_brick_slab",
    "cataclysm:dungeon_block": "smooth_quartz", "cataclysm:stone_pillar": "quartz_pillar",
    "irons_spellbooks:wisewood_bookshelf": "bookshelf", "irons_spellbooks:book_stack": "bookshelf",
    "create:polished_cut_andesite_slab": "polished_andesite_slab",
    "hybrid-aquatic:bone_slab": "smooth_quartz_slab", "hybrid-aquatic:bone_wall": "diorite_wall",
    "create:cut_deepslate_bricks": "deepslate_bricks", "create:cut_deepslate": "polished_deepslate",
    "create:cut_deepslate_slab": "polished_deepslate_slab", "create:cut_deepslate_stairs": "polished_deepslate_stairs",
    "create:polished_cut_granite": "polished_granite", "create:cut_granite_bricks": "polished_granite",
    "create:cut_granite_brick_stairs": "polished_granite_stairs",
    "create:copper_shingles": "waxed_cut_copper", "create:exposed_copper_shingles": "waxed_exposed_cut_copper",
    "create:weathered_copper_shingles": "waxed_weathered_cut_copper",
    "create:copper_shingle_stairs": "waxed_cut_copper_stairs", "create:copper_shingle_slab": "waxed_cut_copper_slab",
    "create:cut_scorchia_slab": "polished_blackstone_slab", "create:cut_scorchia_stairs": "polished_blackstone_stairs",
    "create:small_scorchia_brick_wall": "polished_blackstone_brick_wall", "create:metal_girder": "iron_block",
    "create:weathered_iron_window_pane": "gray_stained_glass_pane",
    "create:ornate_iron_window_pane": "gray_stained_glass_pane", "create:spruce_window_pane": "glass_pane",
    "create:dark_oak_window": "brown_stained_glass", "create:andesite_bars": "iron_bars",
    "create:andesite_ladder": "ladder", "create:brass_door": "iron_door", "create:train_door": "iron_door",
    "create:cut_tuff_bricks": "tuff_bricks", "create:cut_tuff": "polished_tuff",
    "create:polished_cut_tuff": "polished_tuff", "create:cut_tuff_brick_slab": "tuff_brick_slab",
    "create:cut_andesite": "polished_andesite", "create:cut_andesite_stairs": "polished_andesite_stairs",
    "create:cut_scoria": "polished_blackstone", "create:scoria_pillar": "basalt",
    "create:bound_cardboard_block": "barrel", "create:cardboard_block": "spruce_planks",
    "create:copycat_panel": "spruce_trapdoor", "create:copycat_step": "spruce_stairs",
    "create:andesite_encased_shaft": "polished_andesite", "create:encased_chain_drive": "polished_deepslate",
    "create:gearbox": "chiseled_tuff", "create:mechanical_bearing": "chiseled_tuff",
    "create:millstone": "grindstone", "create:haunted_bell": "bell", "create:white_seat": "white_carpet",
    "create:veridium": "weathered_cut_copper", "create:cut_veridium": "waxed_weathered_cut_copper",
    "create:small_veridium_bricks": "waxed_weathered_cut_copper",
    "create:cut_veridium_bricks": "waxed_weathered_cut_copper",
    "create:small_veridium_brick_stairs": "waxed_weathered_cut_copper_stairs",
    "create:cut_veridium_brick_stairs": "waxed_weathered_cut_copper_stairs",
    "create:cut_veridium_stairs": "waxed_weathered_cut_copper_stairs",
    "create:cut_veridium_brick_wall": "prismarine_wall", "create:small_veridium_brick_wall": "prismarine_wall",
    "create:experience_block": "amethyst_block",
    "supplementaries:rope": "chain", "supplementaries:gold_bars": "iron_bars",
    "supplementaries:gold_door": "iron_door", "supplementaries:gold_trapdoor": "iron_trapdoor",
    "supplementaries:sconce_wall": "wall_torch", "supplementaries:candle_holder": "candle",
    "supplementaries:safe": "barrel", "supplementaries:pulley_block": "barrel",
    "supplementaries:flag_white": "white_wool", "supplementaries:rope_knot": "chain",
}

# Source paths and hashes from the two-angle catalogue.
ASSETS = {
    'baleia_grande_banco': (
        'hybrid_aquatic-neoforge-1.21.1-1.7.5.jar',
        'data/hybrid_aquatic/structures/whale_fall_1.nbt',
        '1e5217ca787d12157be6141a5b96dcbd59ab603bfd1ef208d090da4fa3669a6f',
    ),
    'baleia_juvenil': (
        'hybrid_aquatic-neoforge-1.21.1-1.7.5.jar',
        'data/hybrid_aquatic/structures/whale_fall_2.nbt',
        '9657eca6faeccb2a0040d4c805d72d8c87b1474cd9caf5816088fb6eebe00f42',
    ),
    'baleia_vertebras': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/whalefall_body_0.nbt',
        'b3dc1df5338b7c07b9e84e8431b06550b384360a622ec5f4e482174722840309',
    ),
    'baleia_arco_rugoso': (
        'Oh-The-Biomes-Weve-Gone-NeoForge-2.6.4.jar',
        'data/biomeswevegone/structure/fossils/rugged_1.nbt',
        'bc587b2f31674665961e707026652b9d253c453a26cbd0ff6225aaa664952526',
    ),
    'baleia_gruta_submersa': (
        'sunken-spires-1.0.jar',
        'data/joshie/structure/prismarine_fossil_large.nbt',
        'b9638bbd958628da7e6452e90b22f3e25e4a74207dbef880bc5d15bb175249ff',
    ),
    'agulha_posto': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/magnetic_ruins_0.nbt',
        '76c0faa13690e74e61fadf8527deb35211db760b43bd3a50446f29a8f1fc5864',
    ),
    'agulha_ponte': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/magnetic_ruins_7.nbt',
        '857095788f922489e7d3b8fd5dbf93f45e5b8e04acb0d4f86ed3cf0ad14e4f27',
    ),
    'agulha_bobina': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/magnetic_ruins_5.nbt',
        '57bf6eb9a17f21ee8b15c5ad923805105fcd51c1c90e8b832ef1301a42da131d',
    ),
    'agulha_bussola': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/magnetic_ruins_9.nbt',
        'f8dc21d96b1f6a32b662dc5830e8d48aea37af0413658b73db7ef5deb7ed1e04',
    ),
    'agulha_casco': (
        'lithostitched-1.8.1-neoforge-21.1.jar',
        'overlay.breaks_seed_parity/data/minecraft/structure/shipwreck/sideways_backhalf.nbt',
        '049fbc7a6ac5668b267f6bbeb5e989e89cd91115962dbf717ccb0b294c9ad6fb',
    ),
    'boreal_observatorio': (
        'create_ltab-4.1.1.jar',
        'data/create_ltab/structure/spruce/observatory.nbt',
        'c2d14f0245d1a077d5e208d1a2d2f03155231a96ce8b8578eb26fbca721d3516',
    ),
    'boreal_torre': (
        'create_ltab-4.1.1.jar',
        'data/create_ltab/structure/spruce/fire_tower.nbt',
        'd364aa9ed58e05d7a757fa93675eae095e1ff7b61dc40d1fa63e6432456f0016',
    ),
    'boreal_cartografo': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/tavern/tavern_event_trader_car_librarian_snowy.nbt',
        '76e9eecc15991c856b704b6c686646a8fea6bdd95936c640364d3643ac4c8350',
    ),
    'boreal_abrigo': (
        'create_ltab-4.1.1.jar',
        'data/create_ltab/structure/spruce/spruce_house_1.nbt',
        'f2c8e8227f4310cc19359920a77b765197fa1616409c224435e0b8e48d4b4064',
    ),
    'boreal_ruina_celeste': (
        'create_ltab-4.1.1.jar',
        'data/create_ltab/structure/ruins/ruin2.nbt',
        '915a5dd55d910521be1696fc2d0c463aa2fd2c2357c31a7930c9614f6f68d08b',
    ),
    'boreal_cais': (
        't_and_t-fabric-neoforge-1.13.11.jar',
        'data/kaisyn/structure/ships/village_ocean/pieces/small_ship/small_ship_4.nbt',
        '4645697b8db3c23e05383bca3912ad998f6b33aac4e58130c047f30fb434d663',
    ),
    'geleira_navio': (
        'supplementaries-1.21.1-4.1.6-neoforge.jar',
        'data/supplementaries/structure/galleon/galleon.nbt',
        '606276118098c521e822a76d73181b02b29c1ac08fec7fc65507c3ebfa28d1c6',
    ),
    'geleira_quebra_gelo': (
        'irons_spellbooks-1.21.1-3.16.4.jar',
        'data/irons_spellbooks/structure/impaled_icebreaker.nbt',
        '93a321fc64e8048cbdb5f8950f82f04e9396e91ef79107d3ef31340f998d0368',
    ),
    'geleira_serac': (
        'u_sea-1.2.5+mc1.19-1.21.11.jar',
        'data/u_sea/structure/island/cold/glacier.nbt',
        'd0b40b95f12279c541085c4f6ad726f69739860198d7a9285ba9cb01f9995ce2',
    ),
    'geleira_campo': (
        'MoogsVoyagerStructures-universal-1.21-5.2.1.jar',
        'data/mvs/structure/1_21_0/other_decoration/campsite.nbt',
        '907c8d167cf21f7904033bb98e5ee1120367fb45f2fe4b351346b42c92a7fae9',
    ),
    'geleira_fossil': (
        'MoogsVoyagerStructures-universal-1.21-5.2.1.jar',
        'data/mvs/structure/1_21_0/other_decoration/snowy_medium_fossil.nbt',
        'c353012392a303c9f63ed91002f1007271de62647575c474dce87d05ca1dbeaa',
    ),
    'geleira_provisoes': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/tavern/tavern_event_food_supply_snowy.nbt',
        'd4956f3bc49ccf10258d50fefb2541db6bcb2aa41a264b6f14267ba32cf32ea1',
    ),
    'porto_casco': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/end_castle/ship/end_galleon.nbt',
        '8404655624f78a57bb0b647bcdbd7b8d027daddb7ee396f8c96327533dd99816',
    ),
    'porto_armazem': (
        'seadwellers-1.0.0-neoforge-1.21.1.jar',
        'data/seadwellers/structure/warehouse.nbt',
        '634372274f4c99a8f819c0627bdb5c917e65038bd155ba11cfd5106f34ebb6a4',
    ),
    'porto_forja': (
        't_and_t-fabric-neoforge-1.13.11.jar',
        'data/kaisyn/structure/village/snowy_taiga_viking/houses/snowy_taiga_toolsmith_1.nbt',
        '9ce2198c98b1de04ead8695235f0e11153b8e446bf1db303387b844bc51affb3',
    ),
    'porto_refeitorio': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/tavern/tavern_house_snowy.nbt',
        'b3fa06030c305be75264016f56ab78b74c9a4277d9d019dd1bdc2263308f73c3',
    ),
    'porto_reparo': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/tavern/tavern_event_trader_car_smithing_table_snowy.nbt',
        '23a1a7cace0117531a30f2b887ca03beafe2fab9fc713cad0a843077cc534d87',
    ),
    'porto_lenha': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/tavern/tavern_event_log_snowy.nbt',
        'b7f3931dc9ae1699a950d89f6142c534cd1eb5df546348a31ff9b9a83ff83989',
    ),
    'porto_poco': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/tavern/tavern_event_well_snowy.nbt',
        'de6142d0ae59c3b2648c96d7c455b97f55a411580b6142b1f31a674e14c0742d',
    ),
    'porto_posto': (
        'create_ltab-4.1.1.jar',
        'data/create_ltab/structure/spruce/snow_fort.nbt',
        '5af1c1e6c7fda0c216379533b020be2f6545f22f791ae1ec58fe124183cb985d',
    ),
    'porto_serraria': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/remnant/sawmill.nbt',
        '5e7e2b169f86c46d2a2f30cebb2b6a7d76eb503be1757ea844df64a338bf41a3',
    ),
    'vulcao_portal': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/nether_port/nether_port_main.nbt',
        '6cde365a6ac69331e1aac336ea94edee1d475391ddb70388534a73bef0980e1a',
    ),
    'vulcao_ponte': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/nether_port/nether_port_bridge_path_1.nbt',
        '530a311e99ab20b1c32396a46901cc7bc98932506f8751167c315b5c5a88997a',
    ),
    'vulcao_guarita': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/nether_port/nether_port_bridge_house_2.nbt',
        'cd73b0492cd0ec9de418994edb9c6a27b0c0a26c604c9f6ea120064e83c8303a',
    ),
    'vulcao_colunas': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/nether_skeleton_tower/nether_skeleton_tower_1_basalt.nbt',
        '09d2a3c4696cb7defe90a6b15b42d083f7445889c6bc14cfbf1cab6dee23ac73',
    ),
    'vulcao_vault': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/piglin_outstation/piglin_outpost_vault.nbt',
        'a4cb87c70a2162636cd3579db8aff29f97a29f6fc1698c3ee9f9061d4ae4e5ac',
    ),
    'vulcao_chamine': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/nether_skeleton_tower/nether_skeleton_tower_3_basalt.nbt',
        'e369804bcb3d3ec665f085c2ff5c084bd5c974a9232d2bf0fb358db4165212b4',
    ),
    'queimada_torre': (
        'irons_spellbooks-1.21.1-3.16.4.jar',
        'data/irons_spellbooks/structure/citadel/rampart/straight_destroyed_01.nbt',
        'cf76062b3560b10a9a0f140a1ed3f66540b9f3b6784e4b98847749e752a6c84f',
    ),
    'queimada_guarda': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/remnant/big_remnant.nbt',
        '6b41344c7db9b5fae2d90b260be57a59da3be9867e94e17b72409ec875612215',
    ),
    'queimada_passagem': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/remnant/bridge_remnant.nbt',
        '4a08396c2b9fdc9e6b914f4b8642a9e9ba60f41c9a3cbb1386369ff00e81a5b0',
    ),
    'queimada_troncos': (
        'MoogsVoyagerStructures-universal-1.21-5.2.1.jar',
        'data/mvs/structure/1_21_0/dead_tree/jungle.nbt',
        '55a5a765538129d6fc61c1e9f2975c97a9810a66288ecc5f036325c5df12e1fc',
    ),
    'queimada_ferraria': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/remnant/forrest_smith.nbt',
        '723ca4e36599a8f141119c37fb705ef2ee6a7041947449ba0e633ce61234eaf6',
    ),
    'queimada_cisterna': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/remnant/classic_village/well.nbt',
        'bffefac43e528ce42cc5f6f2afc060c49deb0a76722e57ba463d18bb5d00e7aa',
    ),
    'fogo_fortaleza': (
        'irons_spellbooks-1.21.1-3.16.4.jar',
        'data/irons_spellbooks/structure/pyromancer_tower/tower.nbt',
        '961b9500074378599fdb968645275eedfbe6acd3f4b237d32175b87491aebfd7',
    ),
    'fogo_forja': (
        'DungeonsArise-1.21.1-2.1.68-release.jar',
        'data/dungeons_arise/structure/foundry/foundry_passage_1_quad_exterior.nbt',
        '21de3ba74227f390fa90f1fe77ff592c973b91aa9f191018d10e4fd2b30e729b',
    ),
    'fogo_braseiro': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/skeleton_camp/skeleton_camp_waste_fire.nbt',
        '475b3344f3d5cc8761e9951ff447064943d7c1d84d9c0ed31b4936429f4fde18',
    ),
    'fogo_arca': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/nether_port/nether_port_bridge_path_4.nbt',
        '875de7c2ffbc97de338a6fcc34851f93a1c6eac6dc886a79f679faf797c68ebd',
    ),
    'fogo_estudo': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/skeleton_camp/skeleton_camp_crimson_event_2.nbt',
        '5fe1d3734af67d524507888fa56636283b7b5b42e24d9df1bf0f239724293d5f',
    ),
    'fogo_baluarte': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/nether_port/nether_port_bridge_house_3.nbt',
        '47fed82b4a23e83aa308e473b102b6872f067162c0a8a84ffc596d7f7600c9ba',
    ),
    'lixao_guindaste': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/toxic_ruins_11.nbt',
        '5ccd641bdddf104023178bc56ce12149363357a12cbb07c11a0c30e5473a9e7c',
    ),
    'lixao_prensa': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/toxic_ruins_10.nbt',
        '3eef8d497c67df7edd0e2eb5e035b2d0cb53fa75a404aef80a7b81683dd2f720',
    ),
    'lixao_barraco': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/underground_cabin_3.nbt',
        '426b3a558922fad17edb931ee1e0398da8c562ad90150f4c4c1d72b558c3632c',
    ),
    'lixao_casco_sucata': (
        'lithostitched-1.8.1-neoforge-21.1.jar',
        'overlay.breaks_seed_parity/data/minecraft/structure/shipwreck/upsidedown_backhalf.nbt',
        '750d2215e11046cf44e79570a230351b68ae284495e589f71775ec8eb4dec71f',
    ),
    'lixao_vagao': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/tavern/tavern_event_trash_trader_snowy.nbt',
        '37d0bedfade891f63a3c656db0583beeb1e2ec39829d446b460decceb6dea9e4',
    ),
    'laboratorio_estufa': (
        'seadwellers-1.0.0-neoforge-1.21.1.jar',
        'data/seadwellers/structure/greenhouse.nbt',
        '2213d6269a17d10a98e91b9a4b67860d962a3095ebb967782183a552e08122f0',
    ),
    'laboratorio_bunker': (
        "L_Ender's Cataclysm 1.21.1-3.33.jar",
        'data/cataclysm/structure/ancient_factory_a.nbt',
        '3040647014f82390975bae3ae6cede2b6a9a5fca5ff90bb03e087f7b06f22746',
    ),
    'laboratorio_biblioteca': (
        'irons_spellbooks-1.21.1-3.16.4.jar',
        'data/irons_spellbooks/structure/pyromancer_tower/cellar_dungeon/research.nbt',
        '5f424e054949ff8c3bd7cd5214d224286db064406e91ceeeb1de3f262e3cef7c',
    ),
    'laboratorio_lente': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/magnetic_ruins_8.nbt',
        'fa3002c94d3a1d863625f5151bafd4b37fbac71050fa5cd1bc3692ae3c6ca0f4',
    ),
    'laboratorio_arquivo': (
        'irons_spellbooks-1.21.1-3.16.4.jar',
        'data/irons_spellbooks/structure/catacombs/room/double_storage.nbt',
        'a12a2ba3f7a524e7349c83f402ffbde46e7ad301753fa8fd0e9de44a4b5fc887',
    ),
    'laboratorio_bateria': (
        'create_ltab-4.1.1.jar',
        'data/create_ltab/structure/ruins/ruin22.nbt',
        'd2c6f808520cf4ea13a0b8119be14c5df3ec6da80f943098642be1e20a4df55f',
    ),
    'ouro_mina': (
        'MoogsVoyagerStructures-universal-1.21-5.2.1.jar',
        'data/mvs/structure/1_21_0/other_decoration/mine_with_campsite.nbt',
        'c6a5036e9ef49da3db045cc67dee0ab0196212283573ed9f4e8b37d3a51dce9e',
    ),
    'ouro_andaime': (
        'DungeonsArise-1.21.1-2.1.68-release.jar',
        'data/dungeons_arise/structure/scorched_mines/scorched_mines_stairway_0.nbt',
        '81f056648d3a16e52d5aa5ae8a1e44733736b8ea004bde1ba6258faf8f1cdc9e',
    ),
    'ouro_deposito': (
        'DungeonsArise-1.21.1-2.1.68-release.jar',
        'data/dungeons_arise/structure/scorched_mines/scorched_mines_barrels_0.nbt',
        '251a84b0911f78abf90c87d64e0b287d958e933b0d64e2318b99d7f8ea11c13c',
    ),
    'ouro_refugio': (
        'DungeonsArise-1.21.1-2.1.68-release.jar',
        'data/dungeons_arise/structure/scorched_mines/scorched_mines_housing_0.nbt',
        '87a3c14ed8ac9f7e05ceba0b299ea6753745bc26ae61fb762f9f08be483282e5',
    ),
    'ouro_boca': (
        'DungeonsArise-1.21.1-2.1.68-release.jar',
        'data/dungeons_arise/structure/scorched_mines/scorched_mines_well_0.nbt',
        'c14267bae8effa571b7f6b451f4f97ec29bc59b5c5c35b299ef6e4a051051f54',
    ),
    'ouro_joias': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/remnant/classic_village/smith_1.nbt',
        'edbb72c780b62f1a8293b2d7e9e3e057f687954e557b85f90416473901a7ca23',
    ),
    'cidade_piramide': (
        None,
        'aztec-pyramid.nbt',
        '95c379a6dd6f5d6149797c4ef86d9872d36886b7eecdcfc76419a44ebf25614a',
    ),
    'cidade_ourives': (
        't_and_t-fabric-neoforge-1.13.11.jar',
        'data/kaisyn/structure/village/badlands_pueblo/houses/badlands_armorer_1.nbt',
        'c93b1c85ad66c0dc388230883ebb6c9914c2b8c0fc736042c50b653407982462',
    ),
    'cidade_casa': (
        't_and_t-fabric-neoforge-1.13.11.jar',
        'data/kaisyn/structure/village/badlands_pueblo/houses/badlands_large_house_1.nbt',
        'ec8a83251b194fd6a3ea0a18cb06bbcf2c0cda1672de3c1acecf3cdfb70adef7',
    ),
    'cidade_biblioteca': (
        't_and_t-fabric-neoforge-1.13.11.jar',
        'data/kaisyn/structure/village/badlands_pueblo/houses/badlands_library_1.nbt',
        '1559da214ee1fc9abcc34071f4dda2985fadca94483f8f49fcaa8dd88dbdfe90',
    ),
    'cidade_mestre': (
        't_and_t-fabric-neoforge-1.13.11.jar',
        'data/kaisyn/structure/village/badlands_pueblo/houses/badlands_mason_1.nbt',
        '3b9c87c959324d6ccba1c70f7a2ff33adf7470ae5b881f4ea31c3d76fd53d96a',
    ),
    'cidade_santuario': (
        't_and_t-fabric-neoforge-1.13.11.jar',
        'data/kaisyn/structure/village/badlands_pueblo/houses/badlands_temple_1.nbt',
        '3741a1cd3f07f6e20cfe689c4d2cb227652ed717c74a5db921dd39c290d1bbd6',
    ),
    'cidade_partilha': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/desert_ruin/house/desert_ruins_house_4.nbt',
        '91bba484c6bdc92a89735f83d2a018a90d4c3419784e15ae5d4228f770498a69',
    ),
    'cidade_porta': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/desert_ruin/house/desert_ruins_house_15.nbt',
        'bb36ad558a606f7e009409e3bae797360393af50050bafb4023679d636cd0c35',
    ),
    'cidade_olaria': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/desert_ruin/house/desert_ruins_house_6.nbt',
        'ba10bb1c0bd6ab4bb55fb195e358339a8ddf3af065b77d89cb676d5a430473f4',
    ),
    'cidade_mirante': (
        'irons_spellbooks-1.21.1-3.16.4.jar',
        'data/irons_spellbooks/structure/villages/badlands/priest_house.nbt',
        '09086d22e595c0c59cf86fe12a39f09b7a33ef7cd06c67bc80f880e1e0f0e406',
    ),
    'cidade_acesso': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/desert_ruin/temple/desert_ruins_temple_main_start.nbt',
        '98be23399540f1ae105322d838675cf5cce4dd78ddbb037da9987fd7854663da',
    ),
    'mao_santuario': (
        'sunken-spires-1.0.jar',
        'data/joshie/structure/ocean_temple.nbt',
        '075105f488efe2b9f3c14ec7cb8cce777a2bf9dde2bf0d2f32f7e6dcc3772b66',
    ),
    'mao_dedo': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/shrine/shrine_tower/shrine_tower_head.nbt',
        '1b41d4a612a28b78ed0cbbb717ed2fa8311ec9a7898db5d05f4c89fb266c201a',
    ),
    'mao_pedra': (
        'sunken-spires-1.0.jar',
        'data/joshie/structure/conduit_ruins_2.nbt',
        '89beedd5161aee428541c51ccd69544e0ee1237d033d5ec493c9ce84d21076a7',
    ),
    'mao_vigilia': (
        'sunken-spires-1.0.jar',
        'data/joshie/structure/conduit_ruins_3.nbt',
        '3205c36a57c8e2785792524668753c3c4e44ce4fa497178a26979bc0d029a9db',
    ),
    'mao_escada': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/shrine/shrine_combat/hallway/shrine_hallway_1_4.nbt',
        '8249b4b0cba32b19f86dabbc895cdfca399997b90c7c165f69d93d79318a95a8',
    ),
    'mao_voto': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/shrine/shrine_combat/room/shrine_goal_2.nbt',
        'f3508c76508723b7268e3f1d46ed9bcd2ec76085d985641e06ff8359c2092632',
    ),
    'refinaria_estacao': (
        "L_Ender's Cataclysm 1.21.1-3.33.jar",
        'data/cataclysm/structure/ancient_factory_q.nbt',
        '4d74903aef5e4e78bc5a82d17830dfed93d0a3d7dc18f7531e48fb53bdb4a8ff',
    ),
    'refinaria_quadra': (
        'DungeonsArise-1.21.1-2.1.68-release.jar',
        'data/dungeons_arise/structure/foundry/foundry_passage_0_stairway_exterior.nbt',
        '89f5790948a3fba88bfa79f23a2b3e30627aefdcb0b6dabbea785b79e96aec5c',
    ),
    'refinaria_tunel': (
        'DungeonsArise-1.21.1-2.1.68-release.jar',
        'data/dungeons_arise/structure/foundry/foundry_passage_6_stairway.nbt',
        'ea94f9a9ba7658a7ad7f7d9208d2895e512b81f217a7279e3f1f4d0a1cc23229',
    ),
    'refinaria_valvula': (
        'create_ltab-4.1.1.jar',
        'data/create_ltab/structure/ruins/ruin7.nbt',
        'dee4816985c7920218e21deb428bb6ac9725cc176df2982eda04efcb943b1f6d',
    ),
    'refinaria_relatorio': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/toxic_ruins_7.nbt',
        '6424ceeb2ba5754f31327916bf9f9087ffda353d3b1203c6f2ad2aa33ae07d30',
    ),
    'refinaria_abastecimento': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/tavern/tavern_event_trader_car_armorer_snowy.nbt',
        'f51cdac789560e97df91c29996a45304d0332f707dcff1daa0dc2e1306c6dfb3',
    ),
    'radio_sala': (
        "L_Ender's Cataclysm 1.21.1-3.33.jar",
        'data/cataclysm/structure/ancient_factory_w.nbt',
        '90851ac8e0ba3129400b8447fda2a01482f26219cf2a59fea8c173c3da402eaa',
    ),
    'radio_tambor': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/toxic_ruins_0.nbt',
        'ec9b3210ea074a99a0e1d7ecff549485480820e899ea9bfde9947be5a66b56c5',
    ),
    'radio_guindaste': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/toxic_ruins_9.nbt',
        'cdc766f741183a99bfc74c573168009a5899380a1951a68b7c427bcb6a2aec61',
    ),
    'radio_avaria': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/toxic_ruins_8.nbt',
        '487b6e6976f5afbfdca96d8aee66e98d74e21cda4c8156b1d5789099926febb3',
    ),
    'radio_sensor': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/toxic_ruins_6.nbt',
        '9742a525bf105ffc9a474cc49d724b88eed66e0420d842400467fa2cf13165ff',
    ),
    'radio_quarentena': (
        'irons_spellbooks-1.21.1-3.16.4.jar',
        'data/irons_spellbooks/structure/citadel/rampart/straight_destroyed_02.nbt',
        'e061be860f0bfd8878611f901aa2a5b9751ee2d7a342756d94ce8a0619c46515',
    ),
    'mar_sino': (
        'sunken-spires-1.0.jar',
        'data/joshie/structure/city_ruins/ruins_center.nbt',
        '2324da9260287c08da1fecf80539b530345094399b76a8a5a5169b11e0a06970',
    ),
    'mar_pescador': (
        'sunken-spires-1.0.jar',
        'data/joshie/structure/city_ruins/house_2.nbt',
        'b6c7f33633f298eedb5fc08219fa2e8410830b1bb8f149fe1399f58f89199f4c',
    ),
    'mar_escolho': (
        'sunken-spires-1.0.jar',
        'data/joshie/structure/prismarine_fossil_2.nbt',
        '12003defc54614389fa8b17732908752a2ef09cae0c159e2d4e6bcb23bd1fe62',
    ),
    'mar_portico': (
        'sunken-spires-1.0.jar',
        'data/joshie/structure/ocean_temple_bottom.nbt',
        '84214f48b612ff2ba1dc9812fb3c8c0c95e86b23a972fbcbc996ee15b6ef6a55',
    ),
    'cinzas_silo': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/toxic_ruins_4.nbt',
        '386eaeebf8ad7e2c0bfc946080fb48a4cbaab4f79f7862205569f6acf3c04c0e',
    ),
    'cinzas_vertedouro': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/toxic_ruins_2.nbt',
        '0f31bf0a48501afc2893462d36f330ef3304a1374894bec194d9a29d50d5242b',
    ),
    'cinzas_subestacao': (
        'alexscaves-2.0.10.jar',
        'data/alexscaves/structure/toxic_ruins_3.nbt',
        '85cb43ba7de988560cd6d8b13def352df28bc29b56c2635aaeedf3be036daed1',
    ),
    'cinzas_pedra': (
        'create_ltab-4.1.1.jar',
        'data/create_ltab/structure/ruins/ruin15.nbt',
        '417b52a8e6351a269845dfd094c409a2487742ba2fba0d493d4836d24b664b55',
    ),
    'cinzas_rele': (
        'create_ltab-4.1.1.jar',
        'data/create_ltab/structure/ruins/ruin18.nbt',
        'f77a34a477cb436fa33ea2f1a2ea269c4114d4ce060b9c4a6c4d75f2590a79b4',
    ),
    'hospital_almoxarifado': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/remnant/classic_village/butcher_2.nbt',
        '3e79aa735254531e59a59410e5fd5735a6dcbb0c1781eb61674169d3ed92a6bf',
    ),
    'hospital_vigia': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/remnant/classic_village/library_1.nbt',
        'd3f1d9124245e63cd8b836e2831fb216f142f680d2599e75ab795d683f9306b8',
    ),
    'hospital_abandono': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/remnant/medium_remnant.nbt',
        '2979c4a138ca06a679d27098db3c45be0c6dbec364a28b802d4cd8e6a0afa611',
    ),
    'hospital_capela': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/remnant/graveyard.nbt',
        '6dd60a45d58ad3d0f5706938c734240d5b851bbe25bca5dedfd44a35b564007c',
    ),
    'hospital_ambulancia': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/tavern/tavern_event_trader_car_butcher_snowy.nbt',
        'e5187a68cb1b9850f1df71a760e6d5058dc6581b2bcbd5820c18a014af754823',
    ),
    'far_torre': (
        'sunken-spires-1.0.jar',
        'data/joshie/structure/ocean_spires.nbt',
        'df3ef59154b29e9f3ed3f8dfbb8fdb7a581ffda6b57f93e6623055339a38865c',
    ),
    'far_arcos': (
        'sunken-spires-1.0.jar',
        'data/joshie/structure/ocean_shrine.nbt',
        '55a4ab4502b9d8287205f59723dd6a57ea2f8c7d04b6ebd4eca663b88a945c3d',
    ),
    'far_eco': (
        'sunken-spires-1.0.jar',
        'data/joshie/structure/city_ruins/house_3.nbt',
        '905e7da57d9d8d87c917ddc3fedac9af3b8eff33599879cc1823846a7ab58b7a',
    ),
    'far_sinal': (
        'dungeons-and-taverns-v4.4.4.jar',
        'data/nova_structures/structure/wild_ruin/wild_ruin_23.nbt',
        '4f745328c62d605e90291cd53fc448e092d5c2fdc1b6f07b985226c46dc31193',
    ),
    'far_rocha': (
        'MoogsVoyagerStructures-universal-1.21-5.2.1.jar',
        'data/mvs/structure/1_21_0/nature/medium_stone_rock_2.nbt',
        'ff1def7416e06eb212ac99c7d271184f4e08387faec5e84dcaea305d82e5296e',
    ),
    'mar_bau': (
        'lithostitched-1.8.1-neoforge-21.1.jar',
        'overlay.breaks_seed_parity/data/minecraft/structure/shipwreck/upsidedown_fronthalf.nbt',
        '299df265db3dfdd59eb4f364e0bdd8489bdffae659f6bf934c54844764ca0c05',
    ),
}


class Geometry:
    """Sparse geometry in local x/y/z coordinates, converted to SMP packed NBT."""

    def __init__(self):
        self.cells = {}

    def put(self, x, y, z, block):
        self.cells[x, y, z] = block

    def ellipsoid(self, center, radii, block, wall=None):
        cx, cy, cz = center
        rx, ry, rz = radii
        for x in range(cx-rx, cx+rx+1):
            for y in range(cy-ry, cy+ry+1):
                for z in range(cz-rz, cz+rz+1):
                    d = ((x-cx)/rx)**2 + ((y-cy)/ry)**2 + ((z-cz)/rz)**2
                    if d <= 1 and (wall is None or d >= wall):
                        self.put(x, y, z, block)

    def beam(self, start, end, radius, block):
        steps = max(abs(a-b) for a,b in zip(start,end))
        for n in range(steps+1):
            point = tuple(round(a+(b-a)*n/max(steps,1)) for a,b in zip(start,end))
            self.ellipsoid(point,(radius,)*3,block)

    def as_model(self):
        minimum = tuple(min(point[i] for point in self.cells) for i in range(3))
        maximum = tuple(max(point[i] for point in self.cells) for i in range(3))
        w,h,d = (b-a+1 for a,b in zip(minimum,maximum))
        blocks = sorted(set(self.cells.values()))
        lookup = {name:idx for idx,name in enumerate(blocks)}
        grid = np.full((h,d,w),-1,dtype=np.int32)
        x0,y0,z0 = minimum
        for (x,y,z), block in self.cells.items():
            grid[y-y0,z-z0,x-x0] = lookup[block]
        return packed([state(name,{}) for name in blocks],grid)


def leviathan():
    """Broad baleen skull, articulated spine and broken ribs, without a plinth."""
    g = Geometry()
    bone, weathered = "bone_block","calcite"
    g.ellipsoid((0,8,-29),(14,7,18),bone,wall=0.56)
    for side in (-1,1):
        jaw = [(side*3,4,-53),(side*12,3,-38),(side*14,5,-27),(side*8,9,-15)]
        for a,b in zip(jaw,jaw[1:]):
            g.beam(a,b,2,weathered)
        for x in range(side*9-3,side*9+4):
            for y in range(8,13):
                for z in range(-40,-35):
                    if (x-side*9)**2+(y-10)**2+(z+38)**2<=11:
                        g.cells.pop((x,y,z),None)
    for index,z in enumerate(range(-14,56,4)):
        y = max(3,16-index//2)
        x = round(2*np.sin(index/4))
        radius = 3 if index<10 else 2
        g.ellipsoid((x,y,z),(radius,radius,3),bone)
        g.ellipsoid((x,y+2,z),(radius-1,2,1),weathered)
        if index>=9:
            continue
        for side in (-1,1):
            span = 10+min(index,7)
            ends = [(x,y,z),(x+side*8,y-1,z+1),(x+side*span,y-8,z+3)]
            if not (index in {2,6} and side==1):
                ends.append((x+side*(span-2),2,z+5))
            for a,b in zip(ends,ends[1:]):
                g.beam(a,b,2 if index<5 else 1,bone)
    for side in (-1,1):
        g.beam((0,4,52),(side*10,2,60),1,weathered)
        g.beam((side*10,2,60),(side*16,1,58),1,bone)
    return g.as_model()


def magnetic_needles():
    """Three leaning magnetite fins, with a lodestone on their open approach."""
    g = Geometry()
    for index,(x0,z0,height,lean,width) in enumerate(((-13,3,49,-12,5),(9,10,63,16,7),(2,-14,39,8,4))):
        for y in range(height):
            f = y/(height-1)
            cx = x0+round(lean*f**1.18)
            cz = z0+round((index-1)*8*f)
            span = max(1,round(width*(1-f)**0.65))
            for x in range(cx-span,cx+span+1):
                for z in range(cz-span-1,cz+span+2):
                    d = abs(x-cx)/(span+1) + abs(z-cz)/(span+2)
                    if d>1.22+0.11*np.sin(x*0.4+y*0.3):
                        continue
                    material = "polished_basalt" if (x+z)%5 else "blackstone"
                    if x==cx+span//2 and (z+y)%13<3 and 9<y<height-5:
                        material = "raw_iron_block"
                    g.put(x,y,z,material)
    for z in range(20,27):
        for x in range(-3,4):
            if abs(x)+abs(z-23)<6:
                g.put(x,0,z,"polished_blackstone_bricks")
    g.put(0,1,23,"lodestone")
    g.put(-3,1,23,"soul_lantern")
    g.put(3,1,23,"soul_lantern")
    return g.as_model()


def breakwater():
    """An open, high-sided dry dock with ribbed gantries along the quay."""
    g = Geometry()
    for x in range(-19,20):
        for z in range(-31,32):
            if abs(x)>=13 or z<=-27:
                g.put(x,0,z,"polished_andesite" if (x+z)%7 else "andesite")
            if abs(x)==13 and -26<=z<=28:
                g.put(x,1,z,"cut_copper" if z%9==0 else "polished_deepslate")
    for z in (-23,4,23):
        for side in (-1,1):
            x = side*17
            g.beam((x,1,z),(x,17,z),1,"stripped_dark_oak_log")
            g.beam((x,9,z),(side*11,17,z),1,"stripped_spruce_log")
            g.put(side*14,1,z,"lantern")
        g.beam((-17,18,z),(17,18,z),1,"stripped_dark_oak_log")
        g.beam((0,9,z),(0,17,z),1,"chain")
        g.put(0,8,z,"iron_block")
    for z in range(-24,27,7):
        for side in (-1,1):
            x = side*19
            g.put(x,1,z,"stripped_dark_oak_log")
            g.put(x,2,z,"lantern")
    return g.as_model()


def landing_dock():
    g = Geometry()
    for z in range(25):
        for x in range(-2,3):
            if z<19 and abs(x)==2:
                continue
            g.put(x,0,z,"dark_oak_planks")
    for z in (1,7,13,19,24):
        for x in (-2,2):
            for y in range(-3,2):
                g.put(x,y,z,"stripped_spruce_log")
            g.put(x,2,z,"soul_lantern")
    return g.as_model()



def scrap_yard():
    """Salvage piles with clear lanes and an open working crane."""
    g = Geometry()
    materials = ("iron_block","waxed_exposed_cut_copper","waxed_oxidized_cut_copper",
                 "polished_deepslate","oxidized_copper","cobbled_deepslate","cut_copper")
    piles = [(-19,-19,15,15,13),(18,-12,12,11,15),(-10,14,18,12,13),(23,21,10,8,9)]
    for cx,cz,h,rx,rz in piles:
        for z in range(cz-rz,cz+rz+1):
            for x in range(cx-rx,cx+rx+1):
                d = ((x-cx)/rx)**2+((z-cz)/rz)**2
                if d>=1 or (x*13+z*7)%19==0:
                    continue
                peak = max(0,round(h*(1-d)**1.9+2*np.sin(x*.45+z*.34)))
                for y in range(peak):
                    if (x+z+y)%13==0 and y>1:
                        continue
                    g.put(x,y,z,materials[(x//3+2*z//4+y*(x%3+1))%len(materials)])
    for x in range(-6,8):
        for z in range(-22,26):
            if abs(x-(z//10))<4 and (x,z) != (0,0) and (x,1,z) not in g.cells:
                g.put(x,0,z,"coarse_dirt")
    g.beam((16,0,6),(16,23,6),1,"exposed_cut_copper")
    g.beam((16,23,6),(-1,24,-3),1,"oxidized_cut_copper")
    g.beam((16,13,6),(9,22,2),1,"polished_deepslate")
    g.beam((-1,15,-3),(-1,23,-3),1,"chain")
    g.put(-1,14,-3,"iron_block")
    for x,z in ((-2,14),(5,-15),(8,20)):
        g.put(x,1,z,"barrel")
        g.put(x,2,z,"lantern")
    return g.as_model()


def laboratory():
    """Two habitable glass domes on a narrow concrete research terrace."""
    g = Geometry()
    for center,radius,height in ((-17,14,13),(17,12,11)):
        for x in range(center-radius,center+radius+1):
            for z in range(-radius,radius+1):
                d=((x-center)/radius)**2+(z/radius)**2
                if d>1:
                    continue
                g.put(x,0,z,"polished_diorite" if d<0.82 else "smooth_quartz")
                for y in range(1,height+1):
                    radial=d+(y/height)**2
                    if 0.85<=radial<=1.07:
                        entry=abs(z)<=2 and abs(x-center)>radius-3 and y<=3
                        front=abs(x-center)<=2 and z>radius-3 and y<=3
                        if not entry and not front:
                            pane="light_blue_stained_glass" if (x+z+y)%7 else "cyan_stained_glass"
                            g.put(x,y,z,"iron_block" if x==center or z==0 else pane)
        for x,z,block in ((center-4,-4,"brewing_stand"),(center+4,-4,"enchanting_table"),
                          (center-4,4,"barrel"),(center+4,4,"cartography_table")):
            g.put(x,1,z,block)
        for x,z in ((center-6,-3),(center+6,3)):
            g.put(x,1,z,"smooth_quartz")
            g.put(x,2,z,"sea_lantern")
    for x in range(-5,7):
        for z in range(-2,3):
            g.put(x,0,z,"iron_block")
            g.put(x,4,z,"light_blue_stained_glass")
        for z in (-3,3):
            for y in range(1,5):
                g.put(x,y,z,"iron_block" if x%3==0 else "light_blue_stained_glass")
    for z in range(13,32):
        for x in range(-20,-13):
            g.put(x,0,z,"smooth_quartz")
            if x in {-20,-14} and z%4==0:
                g.put(x,1,z,"sea_lantern")
    return g.as_model()


def refinery():
    """Riveted cylindrical tanks, elevated copper service lines and a dock."""
    g = Geometry()
    for cx,cz,rad,height in ((-15,-12,12,19),(13,-5,10,15),(-8,14,7,12)):
        for x in range(cx-rad,cx+rad+1):
            for z in range(cz-rad,cz+rad+1):
                d = np.hypot(x-cx,z-cz)
                if d>rad:
                    continue
                if d>=rad-1.8 or abs(x-cx)<=2 or abs(z-cz)<=2:
                    g.put(x,0,z,"polished_deepslate")
                for y in range(1,height):
                    if not rad-1.5<=d<=rad:
                        continue
                    if z>cz and abs(x-cx)<=2 and y<=3:
                        continue
                    metal="waxed_exposed_cut_copper" if y%5 in {0,4} else "light_gray_concrete"
                    g.put(x,y,z,metal)
                depth=round(2.5*(1-d/rad))
                g.put(x,height+depth,z,"iron_block" if d>rad-2 else "waxed_weathered_cut_copper")
        g.put(cx-3,1,cz,"barrel")
        g.put(cx+3,1,cz,"smithing_table")
        g.put(cx+3,2,cz,"lantern")
    for x,z in ((-16,6),(11,7),(-4,23)):
        g.beam((x,0,z),(x,10,z),1,"waxed_weathered_cut_copper")
    g.beam((-16,10,6),(11,10,7),1,"waxed_cut_copper")
    g.beam((-4,10,7),(-4,10,23),1,"waxed_exposed_cut_copper")
    for x in range(-4,6):
        for z in range(21,40):
            g.put(x,0,z,"polished_andesite")
            if x in {-4,5} and z%5==0:
                g.put(x,1,z,"dark_oak_fence")
                g.put(x,2,z,"lantern")
    return g.as_model()


def cooling_towers():
    """Two fractured concrete cooling shells and a vented control hall."""
    g=Geometry()
    for cx,cz,height,base,neck in ((-16,-8,36,14,9),(17,-3,31,12,7)):
        for y in range(height):
            ring=neck+(base-neck)*(1-y/(height-1))**2+2*(y/(height-1))**5
            for x in range(cx-base-1,cx+base+2):
                for z in range(cz-base-1,cz+base+2):
                    radial=np.hypot(x-cx,z-cz)
                    if y==0 and radial<base:
                        g.put(x,y,z,"lime_stained_glass" if radial<base-4 else "gray_concrete")
                    if not ring-1.55<=radial<=ring:
                        continue
                    if y<5 and z>cz and abs(x-cx)<3:
                        continue
                    if y>height-9 and x>cx+3 and z<cz+3 and (x-z+y)%9>3:
                        continue
                    wall="gray_concrete" if (x*7+y*3+z)%11<2 else "light_gray_concrete"
                    g.put(x,y,z,wall)
    for x in range(-18,20):
        for z in range(14,27):
            g.put(x,0,z,"polished_andesite")
            g.put(x,7,z,"gray_concrete")
            if abs(x+1)==19 or z in {14,26}:
                for y in range(1,7):
                    if z==26 and abs(x)<4 and y<5:
                        continue
                    mat="gray_stained_glass" if y in {3,4} and x%6 not in {0,1} else "light_gray_concrete"
                    g.put(x,y,z,mat)
    for x in (-14,-9,10,15):
        g.put(x,1,19,"waxed_weathered_cut_copper")
        g.put(x,2,19,"sea_lantern")
        g.put(x,1,21,"barrel")
    return g.as_model()


def endless_harbour():
    """An intentional repeat of six cottages around a single mirrored landing."""
    g=Geometry()
    for x in range(-41,42):
        for z in range(-41,49):
            r=np.hypot(x,z)
            if 32<=r<=36 or (abs(x)<=2 and -33<=z<=48) or (abs(z)<=2 and abs(x)<=33):
                g.put(x,0,z,"spruce_planks")
            if r<=11:
                g.put(x,0,z,"dark_oak_planks")
    for i in range(6):
        angle=tau*i/6
        cx,cz=round(31*np.cos(angle)),round(31*np.sin(angle))
        for x in range(cx-5,cx+6):
            for z in range(cz-4,cz+5):
                g.put(x,0,z,"spruce_planks")
                if abs(x-cx)==5 or abs(z-cz)==4:
                    for y in range(1,5):
                        door=abs(x-cx)<=1 and abs(z-cz)==4 and y<=3
                        if door:
                            continue
                        material="gray_stained_glass" if y in {2,3} and (x+z)%5<2 else "weathered_cut_copper"
                        g.put(x,y,z,material)
                y=9-min(4,abs(z-cz))
                g.put(x,y,z,"dark_oak_planks")
                if abs(x-cx)==5:
                    for fill in range(5,y):
                        g.put(x,fill,z,"stripped_spruce_log")
        for dx,dz in ((-4,-3),(4,-3),(-4,3),(4,3)):
            g.put(cx+dx,0,cz+dz,"stripped_spruce_log")
        g.put(cx-2,1,cz,"barrel")
        g.put(cx+2,1,cz,"soul_lantern")
    for x in range(-5,6):
        for y in range(1,12):
            if y in {1,11} or abs(x)==5:
                g.put(x,y,0,"polished_deepslate")
            else:
                g.put(x,y,0,"cyan_stained_glass" if (x+y)%4 else "blue_stained_glass")
    for x in (-6,6):
        g.put(x,1,0,"sea_lantern")
    return g.as_model()


def ash_grove():
    """Broken petrified trees and monoliths around an acidic-looking basin."""
    g=Geometry()
    for x in range(-24,25):
        for z in range(-22,23):
            radius=np.hypot(x/1.13,z)
            if 8<radius<18+1.4*np.sin(x*.31+z*.43):
                g.put(x,0,z,"lime_stained_glass" if (x-z)%6 else "green_stained_glass")
            elif 18<radius<22 and (x*3+z*5)%8<5:
                g.put(x,0,z,"basalt")
    for i,(x,z,h) in enumerate(((-15,-11,22),(-18,3,18),(-13,13,20),(11,-15,17),
                                 (18,-3,25),(16,13,16),(0,19,13),(-2,-19,12))):
        block="polished_basalt" if i%2 else "tuff"
        g.beam((x,1,z),(x-1+i%4,h,z+i%3),2,block)
        for side in (-1,1):
            g.beam((x,h-8,z),(x+side*(3+i%4),h-3,z+side*3),1,block)
        g.put(x,1,z,"moss_block")
    for x,z in ((-5,6),(6,-9),(12,4)):
        g.beam((x,0,z),(x,9,z),1,"polished_deepslate")
        g.put(x,7,z+1,"ochre_froglight")
    return g.as_model()


def quarantine_hospital():
    """Four ward wings, central glazed intake corridor and a loading ramp."""
    g=Geometry()
    wings=[(-34,-12,-23,-5),(-34,-12,5,23),(12,34,-23,-5),(12,34,5,23),(-12,12,-5,5)]
    for room,(xmin,xmax,zmin,zmax) in enumerate(wings):
        roof_height=11 if room<4 else 14
        for x in range(xmin,xmax+1):
            for z in range(zmin,zmax+1):
                g.put(x,0,z,"polished_andesite")
                g.put(x,roof_height,z,"deepslate_tiles")
                if room<4 and abs(x-(xmin+xmax)//2)<=8:
                    g.put(x,roof_height+1+(7-abs(x-(xmin+xmax)//2))//3,z,"deepslate_tiles")
                edge=x in {xmin,xmax} or z in {zmin,zmax}
                if not edge:
                    continue
                for y in range(1,roof_height):
                    opening=(abs(z)<=2 and x in {xmin,xmax}) or (abs(x)<=3 and z in {zmin,zmax})
                    wing_passage=room<4 and ((x==xmax and xmax<0) or (x==xmin and xmin>0))
                    wing_passage=wing_passage and abs(z-(zmin+zmax)//2)<=2
                    if (opening or wing_passage) and y<=4:
                        continue
                    window=y in {3,4,7,8} and ((x*5+z*9)%9 in {1,2,3} if z in {zmin,zmax}
                                                 else z%5 in {1,2})
                    if window and (x+y+z)%11==0:
                        continue
                    block="gray_stained_glass" if window else ("mossy_stone_bricks" if (x+y*3+z)%17<3 else "bricks")
                    g.put(x,y,z,block)
        if room<4:
            for x in range(xmin+3,xmax-3,5):
                z=zmin+4
                g.put(x,1,z,"white_wool")
                g.put(x+1,1,z,"light_gray_wool")
                g.put(x+2,1,z,"barrel")
                g.put(x+2,2,z,"soul_lantern")
                g.put(x,1,zmax-4,"bookshelf")
    for side in (-1,1):
        side_range=range(6,22) if side>0 else range(-21,-5)
        for z in side_range:
            for x in range(-13,14):
                if abs(x)>7 or abs(z)<=7:
                    g.put(x,0,z,"polished_andesite")
                if abs(x) in {7,13} and abs(z)%5==0:
                    g.beam((x,0,z),(x,4,z),1,"stone_bricks")
                if abs(x) in {7,13}:
                    g.put(x,5,z,"iron_bars")
    for z in range(6,32):
        for x in range(-4,5):
            g.put(x,0,z,"polished_andesite")
            if abs(x)==4 and z%4==0:
                g.put(x,1,z,"soul_lantern")
    for x in range(-3,4):
        g.put(x,8,5,"smooth_quartz")
    for y in range(6,11):
        g.put(0,y,5,"smooth_quartz")
    return g.as_model()



def isolation_jetty():
    g=Geometry()
    for z in range(37):
        for x in range(-3,4):
            if z<27 and abs(x)>2:
                continue
            g.put(x,0,z,"dark_oak_planks")
        if z%5==2:
            for x in (-2,2):
                g.put(x,1,z,"iron_bars")
                g.put(x,2,z,"soul_lantern")
    for x in (-3,3):
        g.beam((x,0,29),(x,4,29),1,"stripped_dark_oak_log")
    g.beam((-3,5,29),(3,5,29),1,"stripped_dark_oak_log")
    g.put(-2,1,33,"barrel")
    return g.as_model()


def far_fracture():
    """Striped cliff fragments rise around a gap with offset terraces."""
    g=Geometry()
    strata=("deepslate","tuff","calcite","andesite","dripstone_block","stone")
    for cx,cz,rx,rz,height,drift in ((-15,-9,10,10,51,-8),(13,-9,9,11,44,7),
                                     (-4,14,8,7,35,-5),(18,15,7,6,23,6)):
        for y in range(height):
            t=y/(height-1)
            vx=cx+round(drift*t**1.45)
            vz=cz+round(4*np.sin(y*.14))
            w=max(2,rx*(1-.58*t))
            l=max(2,rz*(1-.52*t))
            for x in range(vx-round(w),vx+round(w)+1):
                for z in range(vz-round(l),vz+round(l)+1):
                    d = abs((x-vx)/w)**1.55+abs((z-vz)/l)**1.55
                    cut = 0.90+0.19*np.sin(x*.37+y*.39)+0.10*np.sin(z*.42)
                    if d<cut and (y<height-7 or (x+z+y)%9>1):
                        g.put(x,y,z,strata[(y//4+(x-z)//11)%len(strata)])
    for x,y,z in ((-5,42,-11),(5,35,-5),(18,29,10),(-6,32,10),(-11,48,-5)):
        g.ellipsoid((x,y,z),(3,2,4),"calcite")
        g.put(x,y+2,z,"moss_block")
    g.beam((-5,0,8),(5,0,8),1,"polished_andesite")
    g.put(0,1,8,"lodestone")
    return g.as_model()

CUSTOM = {
    "baleia_cetaceo": leviathan,
    "agulha_macico": magnetic_needles,
    "porto_doca_seca": breakwater,
    "boreal_pier": landing_dock,
    "lixao_aterro": scrap_yard,
    "laboratorio_cupulas": laboratory,
    "refinaria_tanques": refinery,
    "radio_central": cooling_towers,
    "mar_anel": endless_harbour,
    "cinzas_bosque": ash_grove,
    "hospital_levante": quarantine_hospital,
    "hospital_quarentena": isolation_jetty,
    "far_falha": far_fracture,

}


def vanilla_names(jar):
    with zipfile.ZipFile(jar) as ref:
        names = {path[len(BLOCKSTATES):-5] for path in ref.namelist()
                 if path.startswith(BLOCKSTATES) and path.endswith(".json")}
    if len(names)<900 or "pale_oak_planks" in names:
        raise ValueError("Use blockstates from Minecraft Java 1.21.1")
    return names


def raw_model(mods, name):
    jar,path,digest = ASSETS[name]
    if jar is None:
        raw = (Path("F:/Structure Pack")/path).read_bytes()
    else:
        with zipfile.ZipFile(mods/jar) as archive:
            raw = archive.read(path)
    body = gzip.decompress(raw) if raw.startswith(b"\x1f\x8b") else raw
    if digest not in (hashlib.sha256(raw).hexdigest(),hashlib.sha256(body).hexdigest()):
        raise ValueError(f"Unsigned change in reviewed asset {name}: {path}")
    root = nb.File.parse(io.BytesIO(body))
    if "palette" not in root:
        root["palette"] = root["palettes"][0]
    return root


def glacier_shell(grid, palette):
    """Add a broken ice apron without covering the ship deck or planking."""
    h,d,w = grid.shape
    rim = np.pad(grid,((0,0),(5,5),(5,5)),constant_values=-1)
    ice = len(palette)
    palette.append(state("blue_ice",{}))
    palette.append(state("packed_ice",{}))
    for z in range(d+10):
        for x in range(w+10):
            side = -1 if x<w/2+5 else 1
            edge = 4 if side<0 else w+5
            wave = 2.5*np.sin(z*.31+side)+1.4*np.sin(z*.67)
            reach = 1.8+2.0*np.sin(z*.11+side)**2
            offset = abs(x-(edge+wave))
            if offset > reach or z < 2+(x+side)%4 or z>d+6-(x-side)%4:
                continue
            drift = max(0,1-abs(z-(d*.7 if side<0 else d*.25))/13)
            lip = max(1,round((2+9*drift)*(1-offset/(reach+1))))
            for y in range(lip):
                if rim[y,z,x]<0:
                    rim[y,z,x]=ice+int(y>1)
    return rim


def import_model(mods, name, vanilla, discarded):
    root = raw_model(mods,name)
    palette,grid = template(root)
    for idx,entry in enumerate(palette):
        key = str(entry["Name"])
        short = key.removeprefix("minecraft:")
        if short in OMIT:
            grid[grid==idx] = -1
            continue
        replacement = KNOWN_REPLACEMENTS.get(short)
        if not replacement and short.endswith("_shelf"):
            replacement="bookshelf"
        if replacement in vanilla:
            properties = entry.get("Properties", {})
            allowed = ()
            if replacement.endswith("_stairs"):
                allowed = ("facing", "half", "shape", "waterlogged")
            elif replacement.endswith("_slab"):
                allowed = ("type", "waterlogged")
            elif replacement in {"ladder", "wall_torch", "iron_trapdoor", "iron_door"}:
                allowed = ("facing", "half", "hinge", "open", "powered", "waterlogged")
            palette[idx] = state(replacement,{k:str(properties[k]) for k in allowed if k in properties})
        elif short not in vanilla:
            discarded[key] += int(np.count_nonzero(grid==idx))
            grid[grid==idx] = -1
        if name=="porto_casco" and short in {"purpur_block","purpur_pillar","end_stone_bricks"}:
            palette[idx] = state({"purpur_block":"polished_deepslate","purpur_pillar":"stripped_spruce_log",
                                  "end_stone_bricks":"polished_andesite"}[short],{})
        if name=="porto_armazem":
            stone=short.removeprefix("mossy_")
            replacements={"dark_prismarine":"polished_deepslate","prismarine_brick_slab":"waxed_cut_copper_slab",
                          "sea_lantern":"shroomlight","dead_brain_coral_block":"snow_block"}
            replacement=replacements.get(short,stone)
            if replacement!=short and replacement in vanilla:
                properties=entry.get("Properties",{}) if stone==replacement else {}
                palette[idx]=state(replacement,{key:str(value) for key,value in properties.items()})
    if name in {"hospital_almoxarifado","hospital_vigia"}:
        for idx,entry in enumerate(list(palette)):
            short=str(entry["Name"]).removeprefix("minecraft:")
            if short.endswith("_stairs") and (short.startswith("oak_") or short.startswith("spruce_")):
                properties=entry.get("Properties",{})
                palette[idx]=state("deepslate_tile_stairs",{
                    key:str(properties[key]) for key in ("facing","half","shape","waterlogged") if key in properties
                })
            elif short in {"cobblestone","mossy_cobblestone"}:
                palette[idx]=state("bricks" if short=="cobblestone" else "mossy_stone_bricks",{})
    if name.startswith("cidade_"):
        for idx,entry in enumerate(list(palette)):
            short=str(entry["Name"]).removeprefix("minecraft:")
            replacements={"red_terracotta":"yellow_terracotta","terracotta":"yellow_terracotta",
                          "red_sandstone":"cut_sandstone","orange_terracotta":"ochre_froglight"}
            replacement=replacements.get(short)
            if replacement:
                palette[idx]=state(replacement,{})
            if name=="cidade_piramide" and short in {"sand","smooth_sandstone"}:
                slab=grid[0]
                if np.count_nonzero(slab==idx)>grid.shape[1]*grid.shape[2]*.30:
                    z,x=np.indices(slab.shape)
                    side=np.maximum(abs(z-grid.shape[1]//2),abs(x-grid.shape[2]//2))
                    slab[(slab==idx)&(side>grid.shape[1]*.40)]=-1
    if name.startswith(("refinaria_", "lixao_")):
        for idx,entry in enumerate(palette):
            if str(entry["Name"]) in {"minecraft:snow","minecraft:snow_block"}:
                grid[grid==idx]=-1
    if name.startswith("queimada_"):
        for idx,entry in enumerate(list(palette)):
            block=str(entry["Name"]).removeprefix("minecraft:")
            properties={key:str(value) for key,value in entry.get("Properties",{}).items()}
            if block.endswith(("_leaves","_sapling")) or block in {"short_grass","vine","grass_block"}:
                grid[grid==idx]=-1
            elif block.endswith(("_log","_wood","_planks")):
                replacement="stripped_dark_oak_log" if block.endswith(("_log","_wood")) else "dark_oak_planks"
                properties={key:value for key,value in properties.items() if key=="axis"}
                palette[idx]=state(replacement,properties)
    if name.startswith("laboratorio_") and name in {"laboratorio_biblioteca","laboratorio_arquivo"}:
        for idx,entry in enumerate(palette):
            if str(entry["Name"]) in {"minecraft:netherrack","minecraft:basalt"}:
                grid[grid==idx]=-1
    if name.startswith("lixao_"):
        for idx,entry in enumerate(palette):
            if str(entry["Name"]) in {"minecraft:snow","minecraft:snow_block"}:
                grid[grid==idx]=-1
    if name=="ouro_mina":
        for idx,entry in enumerate(list(palette)):
            block=str(entry["Name"])
            if block in {"minecraft:coal_ore","minecraft:iron_ore","minecraft:deepslate_iron_ore"}:
                palette[idx]=state("raw_gold_block",{})
            elif block=="minecraft:grass_block":
                palette[idx]=state("coarse_dirt",{})
    if name=="vulcao_portal":
        _,depth,width=grid.shape
        grid=np.pad(grid,((0,0),(0,13),(0,0)),constant_values=-1)
        x,z=width//2,depth+7
        stone,obsidian,portal=range(len(palette),len(palette)+3)
        palette.extend((state("red_nether_bricks",{}),state("obsidian",{}),state("nether_portal",{"axis":"x"})))
        grid[0,depth-1:depth+12,x-9:x+10]=stone
        grid[1:10,z,x-4:x+5]=obsidian
        grid[2:9,z,x-3:x+4]=portal
    if name=="geleira_navio":
        grid=glacier_shell(grid,palette)
    return packed(palette,grid)


def selected_models(profiles):
    ids = set()
    models = set()
    for profile in profiles:
        name=profile["id"]
        if name in ids or profile["library"] != LIBRARY:
            raise ValueError(f"Duplicate island or wrong library: {name}")
        ids.add(name)
        discoveries=profile["discoveries"]
        if not 5 <= len(discoveries) <= 8:
            raise ValueError(f"Expected five to eight discoveries for {name}")
        pieces=[profile["landmark"],*profile.get("cluster",[]),*discoveries]
        for piece in pieces:
            model=piece["model"]
            if model in models:
                raise ValueError(f"Reused structure: {model}")
            models.add(model)
    return sorted(models)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--mods",type=Path,required=True)
    parser.add_argument("--vanilla-jar",type=Path,required=True)
    parser.add_argument("--output",type=Path,
                        default=ROOT/"run/config/tpirateswg/smp-structures"/f"{LIBRARY}.nbt")
    parser.add_argument("--previews",type=Path)
    args = parser.parse_args()
    names = selected_models(json.loads(PROFILE.read_text("utf8")))
    vanilla=vanilla_names(args.vanilla_jar)
    out=nb.File({})
    discarded=Counter()
    if args.previews:
        from smp_structure_views import color, render
        args.previews.mkdir(parents=True,exist_ok=True)
    for name in names:
        model=CUSTOM[name]() if name in CUSTOM else import_model(args.mods,name,vanilla,discarded)
        width,height,depth=map(int,model["size"])
        indices=np.asarray(model["pos"])
        states=np.asarray(model["states"])
        palette=model["palette"]
        blocks=[str(entry["Name"]).removeprefix("minecraft:") for entry in palette]
        if not len(indices) or len(indices)!=len(states) or any(blocks[idx] not in vanilla for idx in set(states)):
            raise ValueError(f"Empty, corrupt or incompatible model: {name}")
        used,inverse=np.unique(states,return_inverse=True)
        model["palette"]=nb.List[nb.Compound]([palette[int(idx)] for idx in used])
        model["states"]=nb.IntArray(inverse)
        out[name]=model
        if args.previews:
            xyz=np.stack((indices%width,indices//(width*depth),indices//width%depth),axis=1)
            rgb=np.array([color(block) for block in blocks],np.uint8)[states]
            render(xyz,rgb).save(args.previews/f"{name}.png")
        print(f"{name} {width}x{height}x{depth} {len(indices)} blocos")
    args.output.parent.mkdir(parents=True,exist_ok=True)
    temporary=args.output.with_suffix(".nbt.tmp")
    out.save(temporary,gzipped=True)
    if set(nb.load(temporary))!=set(names):
        raise ValueError("Incomplete structure snapshot")
    temporary.replace(args.output)
    print(f"{len(names)} modelos e zero blocos desconhecidos: {args.output}")
    if discarded:
        print("Paleta externa filtrada:",dict(sorted(discarded.items())))


if __name__ == "__main__":
    main()
