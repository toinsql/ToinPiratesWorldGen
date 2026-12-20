"""Build the private collection for the island-01 outer-sea profiles."""
import argparse
import gzip
import io
import json
import math
from contextlib import ExitStack
from pathlib import Path
from zipfile import ZipFile

import nbtlib as nb
import numpy as np

from smp_kingdom import packed, state, template

MVS = "MoogsVoyager*"
MSS = "MoogsSoaring*"
TT = "t_and_t-*"
NORDIC = "nordic_structures*"
WDA = "DungeonsArise*"
CTOV = "ct-overhaul-village.zip"
EXPLORIFY = "explorify.zip"
STRUCTORY = "structory.zip"
YUNG = "yungs-bridges.zip"
TREK = "trek.zip"

# Each archive member is matched by its full suffix and must resolve uniquely.
SOURCES = {
    "gelo_lago": (MSS, "1_21_0/frozen_pond"),
    "gelo_iglu": (MVS, "1_21_0/houses/small_igloo"),
    "gelo_caes": (CTOV, "pillager_outpost/snowy/feature_kennel"),
    "gelo_fogueira": (MVS, "1_21_0/other_decoration/campsite"),
    "gelo_rastros": (TREK, "overworld/common/frozen_remains"),
    "gelo_ponte": (YUNG, "bridge/stone/15_1"),
    "gelo_pool": (CTOV, "village/snowy_igloo/deco/climatologist"),
    "iceberg_cabana": (CTOV, "village/snowy_igloo/house/med_1"),
    "iceberg_sonda": (CTOV, "village/snowy_igloo/jobsite/miner"),
    "iceberg_bote": (STRUCTORY, "outcast_villager/boat/2/top"),
    "iceberg_tenda": (WDA, "merchant_campsite/merchant_campsite_tent_0"),
    "iceberg_carga": (TT, "snowy_taiga_viking/houses/snowy_taiga_fisher_1"),
    "iceberg_abrigo": (MVS, "1_21_0/houses/medium_igloo_1"),
    "montanhas_fortim": (TT, "outpost/towers/snowy_plains/base_plate"),
    "montanhas_forja": (TT, "snowy_taiga_viking/houses/snowy_taiga_mason_1"),
    "montanhas_ponte": (YUNG, "bridge/stone/31_0"),
    "montanhas_veio": (STRUCTORY, "outcast_villager/mine/start"),
    "montanhas_oficina": (CTOV, "village/mountain_alpine/jobsite/miner"),
    "montanhas_casa": (CTOV, "village/mountain_alpine/house/med_1"),
    "montanhas_andaime": (STRUCTORY, "outcast_villager/mine/secondary"),
    "montanhas_trilhos": (MVS, "1_21_0/other_decoration/mine_with_campsite"),
    "nevada_refugio": (CTOV, "village/mountain_alpine/house/big_1"),
    "nevada_posto": (CTOV, "pillager_outpost/snowy/smith_tent"),
    "nevada_vigia": (CTOV, "pillager_outpost/snowy/tower"),
    "nevada_barreira": (CTOV, "pillager_outpost/snowy/cook_tent"),
    "nevada_ruina": (STRUCTORY, "ruin/taiga_surface/arch1"),
    "nevada_gruta": (NORDIC, "structure/abandonednordicmine1"),
    "nevada_acampamento": (TT, "outpost/camps/snowy_beach/base_plate"),
    "neve_cabana": (CTOV, "village/mountain_alpine/jobsite/hunter"),
    "neve_defumador": (TT, "snowy_taiga_viking/houses/snowy_taiga_leatherworker_1"),
    "neve_posto": (CTOV, "village/snowy_igloo/jobsite/hunter"),
    "neve_gruta": (NORDIC, "structure/abandonednordicmine2"),
    "neve_troncos": (MVS, "1_21_0/log_pile/birch_log_pile"),
    "neve_ruina": (STRUCTORY, "ruin/taiga_surface/ruin2"),
    "neve_vigia": (EXPLORIFY, "watchtower/taiga/main"),
    "natal_chale": (CTOV, "village/christmas/house/big_1"),
    "natal_estalagem": (CTOV, "village/christmas/house/med_2"),
    "natal_padaria": (CTOV, "village/christmas/jobsite/bakery"),
    "natal_cais": (CTOV, "village/christmas/jobsite/fishing_hut"),
    "natal_oficina": (CTOV, "village/christmas/jobsite/factory"),
    "natal_globo": (CTOV, "village/christmas/deco/snowglobe"),
    "natal_boneco": (CTOV, "village/christmas/deco/snowman"),
    "natal_cantoria": (CTOV, "village/christmas/deco/bard_house"),
    "natal_cabaninha": (CTOV, "village/christmas/house/small_2"),
    "natal_mercado": (CTOV, "village/christmas/house/med_3"),
    "iceberg_marco": (MVS, "1_21_0/ruins/small_ruin"),
    "iceberg_salvamento": (WDA, "illager_campsite/illager_campsite_tent_3"),
    "montanhas_atalho": (STRUCTORY, "ruin/taiga_surface/bridge1"),
    "montanhas_guarita": (STRUCTORY, "ruin/taiga_surface/tower1"),
    "montanhas_reserva": (CTOV, "village/mountain_alpine/jobsite/warehouse"),
    "natal_moinho": (CTOV, "village/christmas/jobsite/sawmill"),
}
OMIT = {"air", "cave_air", "void_air", "structure_void", "structure_block", "barrier",
        "spawner", "trial_spawner", "vault", "command_block", "repeating_command_block",
        "chain_command_block", "end_portal", "nether_portal", "light", "lava", "powder_snow"}
PORTS = {"iron_chain": "chain", "pale_moss_carpet": "moss_carpet",
         "pale_oak_log": "birch_log", "pale_oak_planks": "birch_planks"}


def parse(data):
    if data.startswith(bytes.fromhex("1f8b")):
        data = gzip.decompress(data)
    return nb.File.parse(io.BytesIO(data))


def convert_name(original, registry):
    namespace, _, name = original.partition(":")
    if namespace != "minecraft" or name in OMIT:
        return None
    if name.endswith("_shelf"):
        return "bookshelf"
    name = PORTS.get(name, name)
    return name if name in registry else None


def extract(root, registry, model_name):
    palette, grid = template(root)
    for block in root["blocks"]:
        tag = block.get("nbt")
        x, y, z = map(int, block["pos"])
        if str(palette[int(block["state"])]["Name"]) != "minecraft:jigsaw":
            continue
        final = str(tag.get("final_state", "minecraft:air")) if tag else "minecraft:air"
        original, _, properties = final.removesuffix("]").partition("[")
        name = convert_name(original, registry)
        if name:
            grid[y, z, x] = len(palette)
            props = dict(pair.split("=", 1) for pair in properties.split(",") if "=" in pair)
            palette.append(state(name, props if original == "minecraft:" + name else {}))
        else:
            grid[y, z, x] = -1

    snowy_landscape={"montanhas_fortim","montanhas_trilhos","montanhas_veio","nevada_ruina","neve_ruina","neve_vigia",
                     "neve_defumador","gelo_rastros","gelo_lago","iceberg_marco","biblio_cartas","asa_capela","inverno_rocha"}
    for index, entry in enumerate(palette):
        original = str(entry["Name"])
        name = convert_name(original, registry)
        if name is None or name == "jigsaw":
            grid[grid == index] = -1
        elif model_name in snowy_landscape and name in {"grass_block","moss_block","green_wool"}:
            palette[index] = state("snow_block", {})
        elif model_name in snowy_landscape and name in {"short_grass","fern","tall_grass","large_fern",
                                                       "vine","moss_carpet"}:
            grid[grid == index] = -1
        elif model_name=="polar_farol" and name=="redstone_lamp":
            palette[index]=state("ochre_froglight",{"axis":"y"})
        elif model_name=="selva_templo" and name in {"blue_terracotta","blue_concrete","blue_wool"}:
            palette[index]=state("mossy_stone_bricks",{})
        elif original != "minecraft:" + name:
            palette[index] = state(name, {})
        elif name in {"water","ice"} and model_name == "gelo_lago":
            # The floating-island source is used as a lake, without a detached stone underside.
            palette[index] = state("packed_ice", {})
        elif name == "water" and (model_name == "iceberg_bote" or model_name.startswith("frota_")):
            grid[grid == index] = -1
    if model_name=="polar_farol":
        for name,positions in (
            ("gold_block", [(x,59,z) for x in range(14,17) for z in range(19,22)]),
            ("beacon",[(15,60,20)]), ("yellow_stained_glass",[(15,61,20),(15,64,20)]),
        ):
            index=len(palette)
            palette.append(state(name,{}))
            for x,y,z in positions:
                grid[y,z,x]=index
        for y in (62,63,65,66,67):
            grid[y,20,15]=-1
    if model_name.startswith("frota_") and model_name not in {"frota_carga","frota_resgate"}:
        ice_at_waterline(palette,grid)
    if model_name == "jurassica_esqueleto":
        grid=grid.repeat(3,axis=1).repeat(3,axis=2).repeat(2,axis=0)
    if model_name == "gelo_lago":
        ice = [i for i, b in enumerate(palette)
               if str(b["Name"]) in {"minecraft:ice", "minecraft:packed_ice", "minecraft:blue_ice"}]
        _, y_counts = np.unique(np.where(np.isin(grid, ice))[0], return_counts=True)
        mask = np.isin(grid, ice)
        if not y_counts.size:
            raise ValueError("Missing frozen surface in pond")
        surface = int(np.argmax(mask.sum(axis=(1, 2))))
        grid = grid[max(0, surface - 1):]
    model = packed(palette, grid)
    if len(model["states"]) < 16:
        raise ValueError(f"Unusable model {model_name}")
    return model


class Volume:
    def __init__(self, width, height, depth):
        self.grid = np.full((height, depth, width), -1, dtype=np.int32)
        self.palette = []
        self.index = {}

    def put(self, x, y, z, name, **props):
        key = name, tuple(sorted(props.items()))
        if key not in self.index:
            self.index[key] = len(self.palette)
            self.palette.append(state(name, props))
        self.grid[y, z, x] = self.index[key]

    def pack(self):
        return packed(self.palette, self.grid)


def iceberg():
    """An offshore karst with a connected dry floor and two navigable grotto mouths."""
    w, h, d = 111, 76, 83
    volume = Volume(w, h, d)
    peaks = [(54, 26, 70, 35, 25), (30, 41, 51, 21, 26),
             (78, 42, 45, 24, 24), (91, 53, 29, 15, 20),
             (20, 58, 28, 14, 18), (55, 58, 26, 25, 20)]
    for z in range(d):
        for x in range(w):
            ridge = max(top * max(0.0,1 - math.hypot((x-px)/rx,(z-pz)/rz))**.82
                        for px,pz,top,rx,rz in peaks)
            shelves = math.sin(x * .37 + z * .13) * 2.1 + math.cos(z * .43) * 2
            height = min(h, int(ridge + shelves))
            if height < 5:
                continue
            dry = (x-44)**2/18**2 + (z-44)**2/21**2
            inlet = (x-68)**2/10**2 + max(0,39-z)**2/11**2
            access = abs(x - (45 + max(0, z-56)//4)) < 7 and z >= 51
            for y in range(height):
                if y >= 8 and ((dry < 1 and y < 22 - 7*dry) or (access and y < 17)):
                    continue
                if y >= 3 and inlet < 1 and y < 16 - 5*inlet:
                    continue
                name = "snow_block" if y > height-3 and ridge > 21 and (x+z//3)%11>3 else "packed_ice"
                if name == "packed_ice" and (y < 5 or (x*3+z+y)//5 % 9 == 0):
                    name = "blue_ice"
                volume.put(x,y,z,name)
    for x,z in ((35,42),(44,36),(52,49),(45,57)):
        volume.put(x,7,z,"sea_lantern")
    for x,z in ((44,40),(41,48),(49,53)):
        volume.put(x,8,z,"barrel",facing="up",open="false")
    for z in range(60,79):
        for x in range(42,52):
            y=7 if z < 70 else 6
            volume.put(x,y,z,"packed_ice" if x in (42,51) else "spruce_planks")
    return volume.pack()


def festive_tree():
    """A walk-around spruce with visible presents and a lit star above the chalets."""
    volume = Volume(35, 45, 35)
    c = 17
    for z in range(7,28):
        for x in range(7,28):
            if math.hypot(x-c,z-c)<11:
                volume.put(x,0,z,"snow_block" if (x+z) % 4 else "stone_bricks")
    for y in range(1,37):
        for z in range(c-1,c+2):
            for x in range(c-1,c+2):
                volume.put(x,y,z,"spruce_log",axis="y")
    for start,radius in ((5,14),(10,12),(15,10),(20,9),(25,7),(30,5),(34,3)):
        for layer in range(5):
            radius_here = max(1.8, radius - layer*.9)
            for x in range(2,33):
                for z in range(2,33):
                    angle=math.atan2(z-c,x-c)
                    distance=math.hypot(x-c,z-c)
                    edge=radius_here + .7*math.cos(angle*7)
                    if abs(x-c)<=1 and abs(z-c)<=1 or distance>edge:
                        continue
                    if (x*17+z*23+start*7+layer) % 19 == 0 and distance>edge-2:
                        balls=("red_wool","yellow_wool","orange_wool","light_blue_wool","shroomlight")
                        volume.put(x,start+layer,z,balls[(x+2*z+start) % len(balls)])
                    else:
                        volume.put(x,start+layer,z,"spruce_leaves",persistent="true",distance="1")
    for y, radius in ((38,1),(39,2),(40,4),(41,2),(42,1),(43,0)):
        for x in range(c-radius,c+radius+1):
            for z in range(c-radius,c+radius+1):
                if abs(x-c)+abs(z-c)<=radius:
                    volume.put(x,y,z,"glowstone" if x==c or z==c else "yellow_stained_glass")
    for k,(x,z) in enumerate(((12,13),(18,11),(22,13),(11,19),(23,20),(16,23),(20,23))):
        color=("red_wool","lime_wool","cyan_wool")[k%3]
        for u in (x,x+1):
            for v in (z,z+1):
                volume.put(u,1,v,color)
        volume.put(x,2,z,"barrel",facing="up",open="false")
    return volume.pack()


HOP = "HopoBetterUnderwaterRuins*"
SOURCES.update({
    "cobras_templo": (TT, "jungle_tribal/houses/jungle_temple_1"),
    "cobras_altar": (EXPLORIFY, "ruins/monument/02"),
    "cobras_poco": (STRUCTORY, "decoration/jungle_well"),
    "cobras_ruina": (STRUCTORY, "outcast_villager/mossy_ruin/outer2"),
    "cobras_posto": (CTOV, "village/jungle/jobsite/garden"),
    "cobras_cache": (EXPLORIFY, "supply_cache/jungle/01"),
    "macacos_praca": (CTOV, "village/jungle_tree/town_center"),
    "macacos_casa": (CTOV, "village/jungle_tree/house/house_1"),
    "macacos_oficina": (CTOV, "village/jungle_tree/house/house_2"),
    "macacos_albergue": (CTOV, "village/jungle_tree/house/house_3"),
    "macacos_cais": (CTOV, "village/jungle/jobsite/fishing_hut"),
    "macacos_pomar": (CTOV, "village/jungle_tree/jobsite/garden"),
    "macacos_vigia": (WDA, "jungle_tree_house/jungle_tree_house_0_main"),
    "macacos_cantoria": (CTOV, "village/jungle_tree/deco/bard_house"),
    "macacos_pavilhao": (CTOV, "village/jungle_tree/jobsite/gazebo"),
    "macacos_pontilhao": (YUNG, "bridge/wood/13_0"),
    "macacos_sombra": (CTOV, "village/jungle_tree/jobsite/hunter"),
    "macacos_canteiro": (CTOV, "village/jungle_tree/jobsite/botanist"),
    "selva_templo": (WDA, "abandoned_temple/abandoned_temple_1"),
    "selva_torre": (MVS, "1_21_0/jungle_tower/base"),
    "selva_colunata": (EXPLORIFY, "ruins/square/01"),
    "selva_arcada": (STRUCTORY, "outcast_villager/mossy_ruin/outer1"),
    "selva_altar": (STRUCTORY, "outcast_villager/ruin1"),
    "selva_fungo": (WDA, "giant_mushroom/red_giant_mushroom_part_0"),
    "selva_portal": (STRUCTORY, "outcast_villager/mossy_ruin/outer3"),
    "garden_chifre": (HOP, "underwater_city/fossils/6"),
    "garden_vertebras": (HOP, "underwater_city/fossils/13"),
    "garden_campo": (CTOV, "village/jungle/deco/archeology_tent"),
    "garden_acampamento": (WDA, "illager_campsite/illager_campsite_tent_2"),
    "garden_observatorio": (EXPLORIFY, "ruins/monument/01"),
    "garden_canteiro": (CTOV, "village/jungle/jobsite/botanist"),
    "jurassica_esqueleto": (HOP, "underwater_city/fossils/10"),
    "jurassica_costelas": (HOP, "underwater_city/fossils/8"),
    "jurassica_cranio": (HOP, "underwater_city/fossils/3"),
    "jurassica_escavacao": (CTOV, "village/jungle_tree/deco/archeology_tent"),
    "jurassica_corredor": (STRUCTORY, "outcast_villager/farm_ruin/outer2"),
    "jurassica_mirante": (TT, "jungle_tribal/houses/jungle_cartographer_1"),
    "jurassica_abrigo": (TT, "outpost/camps/sparse_jungle/side/tent_sparse_jungle"),
    "inseto_casulo": (STRUCTORY, "harvest/manor2/amethyst_shrine"),
    "inseto_passarela": (YUNG, "bridge/wood/17_0"),
    "inseto_estacao": (CTOV, "village/swamp/jobsite/botanist"),
    "inseto_posto": (EXPLORIFY, "mangrove_hut/main/01"),
    "inseto_escamas": (STRUCTORY, "ruin/swamp/ruin3"),
    "inseto_tronco": (MVS, "1_21_0/dead_tree/mangrove"),
})


def rocky_serpent():
    """A coiled stone guardian with a walkable mouth facing the coastal approach."""
    volume=Volume(69,40,63)
    stone=("mossy_cobblestone","stone_bricks","mossy_stone_bricks","andesite","tuff")
    for t in np.linspace(0,math.tau*1.08,144):
        radius=27-2.7*t
        cx=35+radius*math.cos(t)
        cz=33+radius*math.sin(t)
        for x in range(max(0,int(cx)-5),min(69,int(cx)+6)):
            for z in range(max(0,int(cz)-5),min(63,int(cz)+6)):
                dist=(x-cx)**2+(z-cz)**2
                for y in range(0,9):
                    if dist+(y-3)**2<=22:
                        volume.put(x,y,z,stone[(x//4+z//5+y//4)%len(stone)])
    for y in range(0,35):
        for z in range(25,53):
            for x in range(20,49):
                shape=((x-34)/(14-.14*abs(y-16)))**2+((z-40)/17)**2+((y-16)/15)**2
                if shape>1 or 2<y<11 and abs(x-34)<8 and z>=29:
                    continue
                volume.put(x,y,z,stone[(x//5+z//5+y//4)%len(stone)])
    for x in (27,41):
        for z in range(41,50):
            for y in range(19,22):
                volume.put(x,y,z,"blackstone")
            if z>=45:
                volume.put(x,20,z,"ochre_froglight",axis="y")
    for x in (29,39):
        for z in (44,47,50):
            for y in range(8,13):
                volume.put(x,y,z,"bone_block",axis="y")
    for z in range(31,57):
        for x in range(28,41):
            volume.put(x,0,z,"stone_bricks" if (x+z)%5 else "mossy_stone_bricks")
            for y in range(1,6):
                volume.grid[y,z,x]=-1
    for x,z in ((30,33),(39,33),(30,46),(39,46)):
        volume.put(x,1,z,"lantern")
    volume.put(34,1,32,"barrel",facing="up",open="false")
    return volume.pack()


def fossil_valley():
    """The remains of a giant animal with a route between the exposed ribs."""
    volume=Volume(63,29,57)
    ivory="bone_block"
    for z in range(8,55):
        x=31+round(4*math.sin(z/13))
        for u in range(x-2,x+3):
            volume.put(u,0,z,"calcite")
            volume.put(u,1,z,"calcite")
            volume.put(u,2,z,ivory,axis="z")
            if z%3==1:
                volume.put(u,3,z,"calcite")
        if z%4 or not 14<=z<=42:
            continue
        for side in (-1,1):
            for t in np.linspace(0,math.pi*.65,42):
                u=x+side*round(21*math.sin(t))
                y=2+round(17*(1-math.cos(t)))
                v=z+round(t*2)
                for a in (u,u+side):
                    volume.put(a,y,v,ivory,axis="y" if y>10 else "x")
                    if y>0:
                        volume.put(a,y-1,v,"calcite")
    for x in range(19,45):
        for z in range(2,19):
            for y in range(0,15):
                dist=((x-32)/12)**2+((z-11)/9)**2+((y-7)/9)**2
                if dist<=1 and not (0<y<8 and 24<x<40 and z<14) and not (8<=y<=10 and abs(x-32)>5 and 7<z<11):
                    volume.put(x,y,z,"calcite" if (x+y+z)%6 else ivory,**({"axis":"x"} if (x+y+z)%6==0 else {}))
    for x,z in ((10,22),(50,28),(15,41),(46,40)):
        volume.put(x,0,z,"mud_bricks")
        volume.put(x,1,z,"lantern")
    return volume.pack()


def termite_lives():
    """Buttressed clay mounds with climbable galleries and a honey chamber."""
    volume=Volume(77,53,65)
    centers=((36,32,51,18),(18,38,34,12),(52,38,37,14),(57,22,27,11),(21,20,22,10))
    for y in range(53):
        for z in range(65):
            for x in range(77):
                density=0.
                for u,v,height,width in centers:
                    if y>=height:
                        continue
                    radius=width*(1-y/height)**.46+1.1*math.sin(y/2.4+x*.24)
                    if math.hypot(x-u,z-v)<radius:
                        density=max(density,1.0)
                if not density or (1<=y<11 and abs(x-36)<5 and z>31):
                    continue
                if 2<=y<18 and ((x-36)/10)**2+((z-32)/10)**2<1:
                    continue
                tone=("terracotta","brown_terracotta","orange_terracotta","packed_mud")[int(abs(math.sin(x/6+z/9+y/11)+math.sin(y/4-z/7))*1.9)%4]
                volume.put(x,y,z,tone)
    for z in range(24,56):
        for x in range(32,41):
            volume.put(x,0,z,"packed_mud")
            for y in range(1,5):
                volume.grid[y,z,x]=-1
    for x,z in ((31,27),(37,23),(41,30),(37,39)):
        volume.put(x,1,z,"honeycomb_block")
        volume.put(x,2,z,"shroomlight")
    for x,z in ((34,28),(40,30)):
        volume.put(x,1,z,"barrel",facing="up",open="false")
    return volume.pack()


SOURCES.update({
    "aranhas_ruina": (STRUCTORY, "harvest/ruined_cottage"),
    "aranhas_caverna": (STRUCTORY, "harvest/old_manor/cellar4"),
    "aranhas_alpendre": (CTOV, "village/halloween/jobsite/hunter"),
    "aranhas_ninho": (TT, "outpost/camps/sparse_jungle/side/workshop"),
    "aranhas_retiro": (EXPLORIFY, "ruins/house/ruins_02"),
    "aranhas_mirante": (STRUCTORY, "ruin/swamp/ruin2"),
    "inverno_posto": (CTOV, "village/snowy_igloo/deco/archeology_tent"),
    "inverno_abrigado": (CTOV, "village/mountain_alpine/jobsite/fishing_hut"),
    "inverno_rocha": (STRUCTORY, "ruin/taiga_surface/tower3"),
    "inverno_vigia": (NORDIC, "structure/vikingtower"),
    "inverno_tronco": (MVS, "1_21_0/other_decoration/snowy_medium_fossil"),
    "inverno_pouso": (MVS, "1_21_0/houses/medium_igloo_2"),
    "polar_farol": (WDA, "lighthouse/lighthouse_part_1"),
    "polar_faroleiro": (TT, "beach_lighthouse/side/beach_main_house_1"),
    "polar_cabana": (TT, "beach_lighthouse/side/beach_outdoor_shack_1"),
    "polar_marco": (TT, "beach_lighthouse/side/beach_giant_cross_1"),
    "polar_salvamento": (CTOV, "village/beach/deco/archeology_tent"),
    "polar_mastros": (NORDIC, "structure/special_viking_longboat_1"),
    "polar_fogueira": (WDA, "merchant_campsite/merchant_campsite_tent_4"),
    "polar_falesia": (STRUCTORY, "ruin/taiga_surface/ruin3"),
    "frota_capitania": (TT, "village_ocean/pieces/mothership/mothership_1"),
    "frota_escorta_a": (TT, "village_ocean/pieces/escort/escort_1"),
    "frota_escorta_b": (TT, "village_ocean/pieces/escort/escort_2"),
    "frota_escorta_c": (NORDIC, "structure/special_viking_longboat_2"),
    "frota_bote_a": (TT, "village_ocean/pieces/small_ship/small_ship_1"),
    "frota_bote_b": (TT, "village_ocean/pieces/small_ship/small_ship_2"),
    "frota_bote_c": (TT, "village_ocean/pieces/small_ship/small_ship_3"),
    "frota_resgate": (WDA, "illager_campsite/illager_campsite_tent_1"),
    "frota_carga": (STRUCTORY, "harvest/camp/barrels"),
    "frota_apoio": (STRUCTORY, "outcast_villager/boat/1/top"),
    "biblio_cartas": (TT, "snowy_taiga_viking/houses/snowy_taiga_library_1"),
    "biblio_ruina": (STRUCTORY, "ruin/northern_ruins/doorway"),
    "biblio_posto": (EXPLORIFY, "supply_cache/taiga/01"),
    "biblio_pesquisa": (CTOV, "village/mountain_alpine/jobsite/cartographer"),
    "biblio_escada": (STRUCTORY, "ruin/taiga_surface/tower2"),
    "biblio_travessia": (YUNG, "bridge/stone/22_0"),
    "asa_capela": (NORDIC, "structure/shrine1"),
    "asa_colunas": (STRUCTORY, "unsorted/stone_brick_pillars_ruins_3"),
    "asa_sino": (CTOV, "village/snowy_igloo/jobsite/gazebo"),
    "asa_guardiao": (CTOV, "village/snowy_igloo/deco/goddess_statue"),
    "asa_mirante": (STRUCTORY, "ruin/northern_ruins/castle1"),
    "asa_bussola": (STRUCTORY, "unsorted/stone_brick_sun_dial"),
})


def webbed_den():
    """A broken, mossy vault with a suspended web and chambers off the main path."""
    volume=Volume(53,33,55)
    for z in range(5,49):
        for x in range(4,49):
            dx,dz=(x-26)/22,(z-28)/23
            edge=dx*dx+dz*dz
            if edge>1:
                continue
            top=max(0,round(28*(1-edge)**.65+2*math.sin(x*.8+z*.35)))
            for y in range(top):
                chamber=(x-26)**2/17**2 + (z-29)**2/18**2 + (y-9)**2/12**2<1
                entry=abs(x-26)<6 and 0<y<11 and z>=32
                if y>0 and (chamber or entry):
                    continue
                color=("tuff","deepslate","moss_block","stone")[(x//6+z//5+y//4)%4]
                volume.put(x,y,z,color)
    for arm in range(9):
        angle=math.tau*arm/9
        for s in range(3,18):
            x=26+round(math.cos(angle)*s)
            z=27+round(math.sin(angle)*s)
            volume.put(x,13+abs(s-9)//5,z,"cobweb")
    for radius in (5,9,14):
        for step in range(radius*5):
            angle=math.tau*step/(radius*5)
            x=26+round(math.cos(angle)*radius)
            z=27+round(math.sin(angle)*radius)
            volume.put(x,13+(step%3==0),z,"cobweb")
    for x,z in ((17,28),(33,28),(21,23),(31,34)):
        volume.put(x,1,z,"barrel",facing="up",open="false")
        volume.put(x,2,z,"cobweb")
    return volume.pack()


def wind_arch():
    """Twin wind-cut ice arches framing a lit shelter beneath the solid span."""
    volume=Volume(77,49,61)
    for cx,cz,rx,rz,top in ((35,28,31,17,45),(52,41,19,13,30)):
        for z in range(max(0,cz-rz),min(61,cz+rz+1)):
            for x in range(max(0,cx-rx),min(77,cx+rx+1)):
                edge=((x-cx)/rx)**2+((z-cz)/rz)**2
                peak=top*(1-edge)+2*math.cos(x/3+z/6)
                start=0
                if abs(x-cx)<rx*.68:
                    start=round(top*.62*(1-((x-cx)/(rx*.68))**2)**.65)
                for y in range(start,min(49,math.ceil(peak))):
                    if y<0:
                        continue
                    block="blue_ice" if y<6 or (x//3+z//4+y//5)%8==0 else "packed_ice"
                    if y>=peak-2 and peak>15 and (x+z)%7>1:block="snow_block"
                    volume.put(x,y,z,block)
    for z in range(25,58):
        for x in range(32,39):
            volume.put(x,0,z,"spruce_planks")
    for x in (28,42):
        for y in range(1,7):
            for z in range(30,41):
                if y in (1,6) or z in (30,40):
                    volume.put(x,y,z,"stripped_spruce_log",axis="z")
    for x in range(28,43):
        for z in range(29,42):
            volume.put(x,7+max(0,3-abs(35-x)//2),z,"spruce_slab",type="top")
    for x,z in ((31,33),(40,39)):
        volume.put(x,1,z,"lantern")
        volume.put(x,0,z,"spruce_planks")
    volume.put(34,1,31,"barrel",facing="up",open="false")
    return volume.pack()


def glacial_library():
    """Read the shelves beneath a blue-ice vault, then follow the far aisle to the archive."""
    volume=Volume(73,48,71)
    for z in range(2,68):
        for x in range(1,72):
            edge=(abs(x-36)/36)**2+(abs(z-31)/42)**2
            top=46*(1-edge)+3*math.sin(x/4+z/9)
            if top<1:
                continue
            for y in range(min(48,math.ceil(top))):
                reading_room=11<x<62 and 11<z<52 and 0<y<15
                passage=29<x<43 and z>=44 and 0<y<18
                if reading_room or passage:
                    continue
                block="packed_ice" if (x//6+z//5+y//5)%4 else "blue_ice"
                if y>=top-2 and top>17:block="snow_block"
                volume.put(x,y,z,block)
    for x in range(12,62):
        for z in range(13,56):
            volume.put(x,0,z,"spruce_planks" if 28<=x<=44 else "polished_deepslate")
    for z in (17,24,31,38,45):
        for x in (*range(15,27),*range(47,59)):
            for y in range(1,5):
                volume.put(x,y,z,"bookshelf")
        for x in (13,60):
            for y in range(1,13):
                volume.put(x,y,z,"polished_deepslate")
            volume.put(x,5,z,"sea_lantern")
    for x in (28,44):
        for y in range(1,19):
            volume.put(x,y,55,"polished_deepslate")
        for y in range(9,15,3):
            volume.put(x,y,54,"sea_lantern")
    for x in range(28,45):
        arch=13+round(5*(1-((x-36)/9)**2))
        for y in range(arch,arch+3):
            volume.put(x,y,55,"chiseled_deepslate")
    for x,z in ((32,21),(40,21),(32,34),(40,34)):
        volume.put(x,1,z,"lectern",facing="north" if z<30 else "south")
    for x in (32,36,40):
        volume.put(x,1,14,"barrel",facing="up",open="false")
    return volume.pack()


def winged_sanctuary():
    """An icy shrine between tall wings whose stone feathers arc away from the nave."""
    volume=Volume(127,65,65)
    cx=63
    for z in range(10,58):
        for x in range(40,79):
            if 20<z<55 or abs(x-cx)<7:
                volume.put(x,0,z,"smooth_quartz" if (x+z)%6>0 else "calcite")
    for x in (43,51,67,75):
        for z in (21,32,43,54):
            for y in range(1,15):
                volume.put(x,y,z,"quartz_pillar",axis="y")
            volume.put(x,12,z,"sea_lantern")
    for x in range(40,79):
        for z in range(19,57):
            y=16+max(0,10-abs(x-cx)//2)
            volume.put(x,y,z,"snow_block" if (z+x)%4==0 else "smooth_quartz")
            if z in (19,56):
                volume.put(x,y-1,z,"blue_ice")
    for side in (-1,1):
        for t in np.linspace(0,1,70):
            wing_x=15+40*t
            wing_y=19+38*t**1.65
            wing_z=33-12*t
            for k in range(9):
                shift=k-4
                x=cx+side*round(wing_x+k*.2)
                y=round(wing_y-shift*.85)
                z=round(wing_z+shift*.61)
                volume.put(x,y,z,"quartz_block" if k%3 else "blue_ice")
        for k in range(11):
            for t in np.linspace(0,1,36):
                x=cx+side*round(15+k*3.6+t*(17-k*.8))
                y=round(20+27*(k/11)**1.7-11*math.sin(t*1.8))
                z=round(34-k*.8+t*(8+k*.45))
                for dx in (0,side):
                    for dz in (0,1):
                        volume.put(x+dx,y,z+dz,"smooth_quartz" if (k+t*7)%5>1 else "packed_ice")
                        if y>8:
                            volume.put(x+dx,y-1,z+dz,"calcite")
        for x in (cx+side*16,cx+side*23):
            for y in range(1,22):
                volume.put(x,y,34,"quartz_pillar",axis="y")
    for x in (54,64):
        for z in (20,32,47):
            volume.put(x,1,z,"soul_lantern")
    for x in (56,59,62):
        volume.put(x,1,24,"barrel",facing="up",open="false")
    return volume.pack()


def join_lighthouse(base, crown):
    """Match the original up/down jigsaws at (15,30,20) and (15,0,20)."""
    count=len(base["palette"])
    for b in crown["blocks"]:
        x,y,z=map(int,b["pos"])
        b["pos"]=nb.List[nb.Int]([x,y+31,z])
        b["state"]=nb.Int(int(b["state"])+count)
    base["size"]=nb.List[nb.Int]([31,68,31])
    base["blocks"].extend(crown["blocks"])
    base["palette"].extend(crown["palette"])
    return base


def ice_at_waterline(palette,grid):
    """Fill the floe around the hull and leave the original walkable deck open."""
    y=1
    w,h=grid.shape[2],grid.shape[1]
    ice={name:len(palette)+offset for offset,name in enumerate(("packed_ice","blue_ice"))}
    palette.extend(state(name,{}) for name in ice)
    for z in range(h):
        for x in range(w):
            shape=((x-(w-1)/2)/(w*.61))**2+((z-(h-1)/2)/(h*.55))**2
            if shape>.88+.14*math.sin(x*.63+z*.49):
                continue
            if grid[y,z,x]<0 and grid[y+1,z,x]<0:
                grid[y,z,x]=ice["packed_ice" if (x//4+z//7)%4 else "blue_ice"]


GENERATED = {"iceberg_grutas": iceberg, "natal_pinheiro": festive_tree, "cobras_serpente": rocky_serpent,
             "garden_vale": fossil_valley, "inseto_cupinzeiros": termite_lives,
             "aranhas_camara": webbed_den, "inverno_arcos": wind_arch,
             "biblio_arquivo": glacial_library, "asa_santuario": winged_sanctuary}


def render_checked(model, target):
    from smp_structure_views import render, voxels
    width,height,depth=map(int,model["size"])
    count=len(model["pos"])
    encoded=[]
    for i in range(count):
        flat=int(model["pos"][i])
        x=flat % width
        rest=flat // width
        z=rest % depth
        y=rest // depth
        encoded.append(nb.Compound({"pos": nb.List[nb.Int]([x,y,z]),
                                     "state":nb.Int(model["states"][i])}))
    raw=io.BytesIO()
    nb.File({"size":model["size"],"palette":model["palette"],
             "blocks":nb.List[nb.Compound](encoded)}).write(raw)
    xyz,rgb,*_=voxels(raw.getvalue())
    render(xyz,rgb).save(target)


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("game",type=Path)
    parser.add_argument("output",type=Path)
    parser.add_argument("--vanilla",type=Path,required=True,
                        help="1.21.1 archive containing the vanilla blockstate assets")
    parser.add_argument("--profiles",type=Path,default=Path("src/main/resources/data/tpirateswg/outer_seas/ilha_01.json"))
    parser.add_argument("--evidence",type=Path)
    args=parser.parse_args()
    profiles=json.loads(args.profiles.read_text(encoding="utf-8"))
    keys={piece["model"] for profile in profiles
          for piece in [profile["landmark"],*profile["cluster"],*profile["discoveries"]]}
    with ZipFile(args.vanilla) as jar:
        registry={Path(n).stem for n in jar.namelist() if n.startswith("assets/minecraft/blockstates/")
                  and n.endswith(".json")}
    if not {"packed_ice","oak_planks","chain","stone_bricks"} <= registry or "pale_oak_planks" in registry:
        raise ValueError("Expected the vanilla 1.21.1 block registry")
    models={}
    with ExitStack() as stack:
        archives={}
        for model in sorted(keys):
            if model in GENERATED:
                result=GENERATED[model]()
                origin="concept"
            else:
                pattern,suffix=SOURCES[model]
                if pattern not in archives:
                    path=(args.game/"config/tpirateswg/smp-structures/ilhas"/pattern if pattern.endswith(".zip")
                          else next((args.game/"mods").glob(pattern)))
                    archives[pattern]=stack.enter_context(ZipFile(path))
                archive=archives[pattern]
                matches=[n for n in archive.namelist() if n.endswith("/"+suffix+".nbt")]
                if len(matches)!=1:
                    raise ValueError(f"{model}: expected one source for {suffix}, got {matches}")
                origin=matches[0]
                raw=parse(archive.read(origin))
                if model=="polar_farol":
                    raw=join_lighthouse(raw,parse(archive.read(origin.replace("part_1","part_2"))))
                result=extract(raw,registry,model)
            used=sorted({int(index) for index in result["states"]})
            remap={index:offset for offset,index in enumerate(used)}
            result["palette"]=nb.List[nb.Compound]([result["palette"][index] for index in used])
            result["states"]=nb.IntArray([remap[int(index)] for index in result["states"]])
            states={str(b["Name"]) for b in result["palette"]}
            absent=states - {f"minecraft:{name}" for name in registry}
            if absent:
                raise ValueError(f"{model}: unknown blocks {sorted(absent)}")
            models[model]=result
            print(model,*map(int,result["size"]),len(result["states"]),origin)
            if args.evidence:
                render_checked(result,args.evidence/(model+".png"))
    with args.output.open("xb") as stream:
        nb.File(models).save(stream,gzipped=True)


if __name__=="__main__":
    main()
