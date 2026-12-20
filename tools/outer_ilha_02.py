"""FLASH-SUP-2012-02 private model extraction and profile generation.
Use current 1.21.1 blockstate registries; never activate source packs or entity NBT.
"""
import argparse
import gzip
import hashlib
import io
import json
import math
import re
import zipfile
from pathlib import Path

import nbtlib as nb
import numpy as np

from smp_kingdom import packed, template

ROOT=Path(__file__).resolve().parents[1]
CAT=Path("F:/Minecraft/PiratesWorldGen/smp-qa/estruturas")
PACK=Path("F:/Structure Pack")
MVS="MoogsVoyagerStructures-universal-1.21-5.2.1.jar"
TT="t_and_t-fabric-neoforge-1.13.11.jar"
CL="create_ltab-4.1.1.jar"
DT="dungeons-and-taverns-v4.4.4.jar"
DA="DungeonsArise-1.21.1-2.1.68-release.jar"
M="data/mvs/structure/1_21_0/"
T="data/kaisyn/structure/village/"
C="data/create_ltab/structure/"
D="data/nova_structures/structure/"
V="data/minecraft/structure/"
A="data/dungeons_arise/structure/"

def m(p):return (MVS,M+p+".nbt")
def t(p):return (TT,T+p+".nbt")
def c(p):return (CL,C+p+".nbt")
def d(p):return (DT,D+p+".nbt")
def v(p):return (DT,V+p+".nbt")
def a(p):return (DA,A+p+".nbt")
def pack(p):return ("Structure Pack",p+".nbt")

def tc(biome,name):return t(biome+"/houses/"+name)

class Sculpture:
    """Sparse blocks. Shapes are drawn at their full model dimensions, with open interiors."""
    def __init__(self,w,h,l):
        self.grid=np.full((h,l,w),-1,dtype=np.int32)
        self.palette=[]
        self.ids={}
        self.w,self.h,self.l=w,h,l
    def block(self,x,y,z,name,props=None):
        if not (0<=x<self.w and 0<=y<self.h and 0<=z<self.l):return
        key=(name,tuple(sorted((props or {}).items())))
        if key not in self.ids:
            tag=nb.Compound(Name=nb.String("minecraft:"+name))
            if props:tag["Properties"]=nb.Compound({k:nb.String(v) for k,v in props.items()})
            self.ids[key]=len(self.palette);self.palette.append(tag)
        self.grid[y,z,x]=self.ids[key]
    def box(self,x0,y0,z0,x1,y1,z1,name,props=None):
        for y in range(y0,y1+1):
            for z in range(z0,z1+1):
                for x in range(x0,x1+1):self.block(x,y,z,name,props)
    def disc(self,cx,y,cz,r,name,inner=0):
        for x in range(cx-r,cx+r+1):
            for z in range(cz-r,cz+r+1):
                q=(x-cx)**2+(z-cz)**2
                if inner**2<=q<=r*r:self.block(x,y,z,name)
    def result(self):return packed(self.palette,self.grid)

def clock():
    # Stone and brass clock tower with an entrance, staircase, four faces and roof lantern.
    b=Sculpture(21,57,21);cx=cz=10
    for y in range(47):
        r=8 if y<4 else 6 if y<40 else 8
        for x in range(cx-r,cx+r+1):
            for z in range(cz-r,cz+r+1):
                edge=max(abs(x-cx),abs(z-cz))==r
                if not edge and y not in (0,12,25,39,46):continue
                if edge and 1<=y<=4 and abs(x-cx)<=1 and z==cz+r:continue
                if edge and 8<y<38 and y%12 in (4,5,6) and ((abs(x-cx)==r and abs(z-cz)<=1) or (abs(z-cz)==r and abs(x-cx)<=1)):
                    b.block(x,y,z,"yellow_stained_glass");continue
                b.block(x,y,z,"chiseled_stone_bricks" if y%12==0 or (edge and abs(x-cx)==r and abs(z-cz)==r) else "stone_bricks")
    for y in range(1,45):
        b.block(cx, y, cz-4,"oak_planks")
        b.block(cx,y,cz-3,"ladder",{"facing":"south","waterlogged":"false"})
    for y in range(5,39):
        for sx in (-1,1):
            for sz in (-1,1):
                b.block(cx+sx*7,y,cz+sz*7,"stone_brick_wall")
                if y in (5,17,29,37):
                    b.block(cx+sx*7,y,cz+sz*7,"cut_copper")
        if y in (8,16,24,32):
            for x,z in [(cx-7,cz),(cx+7,cz),(cx,cz-7),(cx,cz+7)]:
                b.block(x,y,z,"lantern",{"hanging":"false","waterlogged":"false"})
    for side in (-1,1):
        # The face casing projects from the masonry above a copper cornice.
        for y in (32,39,44):
            for u in range(-6,7):
                for distance in (6,7,8):
                    b.block(cx+u,y,cz+side*distance,"cut_copper")
                    b.block(cx+side*distance,y,cz+u,"cut_copper")
        for u in range(-5,6):
            for v in range(-5,6):
                q=u*u+v*v
                if q>25:continue
                material="cut_copper" if q>=17 else "smooth_quartz"
                if (u==0 and -1<=v<=3) or (v==0 and 0<=u<=3):material="blackstone"
                b.block(cx+u,38+v,cz+side*8,material)
                b.block(cx+side*8,38+v,cz+u,material)
    for y in range(47,54):
        r=max(1,7-(y-47))
        b.disc(cx,y,cz,r,"dark_prismarine",max(0,r-1))
    b.block(cx,54,cz,"lightning_rod",{"facing":"up","powered":"false","waterlogged":"false"})
    b.block(cx+2,2,cz,"chest",{"facing":"south","type":"single","waterlogged":"false"})
    return b.result()

def coil():
    # Open octagonal copper station, luminous insulators and conducting spires.
    b=Sculpture(27,48,27);cx=cz=13
    for y in range(3):
        b.disc(cx,y,cz,12-y,"polished_deepslate" if y==0 else "tuff_bricks")
    for sx,sz in [(-7,0),(7,0),(0,-7),(0,7)]:
        x,z=cx+sx,cz+sz
        b.box(x-1,3,z-1,x+1,24,z+1,"waxed_cut_copper")
        for y in (7,13,19,24):b.disc(x,y,z,2,"exposed_cut_copper",1)
        b.block(x,25,z,"lightning_rod",{"facing":"up","powered":"false","waterlogged":"false"})
    b.box(cx-1,3,cz-1,cx+1,40,cz+1,"cut_copper")
    for y in range(6,40,4):
        b.disc(cx,y,cz,5,"oxidized_cut_copper",4)
        for dx,dz in [(5,0),(-5,0),(0,5),(0,-5)]:b.block(cx+dx,y+1,cz+dz,"sea_lantern")
        b.disc(cx,y+1,cz,3,"cut_copper",2)
    b.block(cx,41,cz,"lightning_rod",{"facing":"up","powered":"false","waterlogged":"false"})
    for y in range(3,39):
        b.block(cx+2,y,cz,"ladder",{"facing":"east","waterlogged":"false"})
    b.box(cx-4,3,cz+4,cx-2,3,cz+6,"waxed_cut_copper")
    b.block(cx-3,4,cz+5,"chest",{"facing":"south","type":"single","waterlogged":"false"})
    return b.result()

def crystals():
    # Full-size prismatic geological garden. Separate calcite roots and sharply tapered crystals.
    b=Sculpture(41,44,41)
    for cx,cz,h,r,glow,core,lean in [
            (20,20,40,6,"purple_stained_glass","amethyst_block",1),
            (10,21,26,4,"pink_stained_glass","amethyst_block",-1),
            (29,13,32,5,"cyan_stained_glass","prismarine",1),
            (26,31,23,4,"light_blue_stained_glass","prismarine",-1),
            (12,9,19,3,"white_stained_glass","calcite",-1),
            (33,25,16,3,"magenta_stained_glass","amethyst_block",1)]:
        for y in range(h):
            midx=cx+int(lean*y/12)
            radius=max(0,int(r*min(1,(h-y)/(h*.28))+.5))
            for x in range(midx-radius,midx+radius+1):
                for z in range(cz-radius,cz+radius+1):
                    dist=abs(x-midx)+abs(z-cz)
                    if dist>radius+int(radius*.35):continue
                    material="calcite" if y<3 else core
                    if y>h*.25 and dist>=radius-1:material=glow
                    if y in (4,12,22) and dist==radius:material="sea_lantern"
                    b.block(x,y,z,material)
    b.block(18,1,10,"chest",{"facing":"south","type":"single","waterlogged":"false"})
    return b.result()


def petal_flower(kind="sunflower"):
    """Full-height wildflower with structural stems, leaves and volumetric petals."""
    b=Sculpture(33,39,33);cx=cz=16
    if kind=="sunflower":
        height=31
        palette=("yellow_wool","orange_wool","brown_terracotta")
    elif kind=="tulip":
        height=27
        palette=("pink_wool","magenta_wool","red_terracotta")
    else:
        height=35
        palette=("white_wool","pink_wool","yellow_terracotta")
    for y in range(height):
        x=cx+int(math.sin(y*.08)*2)
        b.disc(x,y,cz,1,"green_terracotta")
        if y%5==0:b.block(x,y,cz,"lime_terracotta")
    for side,y in [(-1,8),(1,15),(-1,21)]:
        for d in range(1,10):
            yy=y+d//4;xx=cx+side*d
            for dz in range(-max(1,4-d//3),max(1,4-d//3)+1):
                b.block(xx,yy,cz+dz,"green_wool" if d>5 else "moss_block")
    x=cx+int(math.sin(height*.08)*2)
    rays=6 if kind in ("tulip","lily") else 10
    for n in range(rays):
        angle=n*2*math.pi/rays
        if kind=="tulip":
            # Upright cup of six distinct petals, broad at the lip.
            for y in range(height-1,height+10):
                r=5+min(3,(y-height+1)//3)
                px=x+round(r*math.cos(angle));pz=cz+round(r*math.sin(angle))
                for u in range(-2,3):
                    xx=px+round(u*math.sin(angle));zz=pz-round(u*math.cos(angle))
                    b.block(xx,y,zz,palette[n%2])
                    if y<height+7:b.block(xx+1,y,zz,palette[n%2])
        else:
            for r in range(4,13):
                px=x+int(round(r*math.cos(angle)));pz=cz+int(round(r*math.sin(angle)))
                ry=height+int(2*math.sin(r/3))+(r-10 if kind=="lily" and r>10 else 0)
                width=2 if kind!="lily" else max(1,3-abs(r-7)//2)
                for du in range(-width,width+1):
                    for dv in range(-width,width+1):
                        if du*du+dv*dv<=width*width+1:b.block(px+du,ry,pz+dv,palette[n%2])
    for y in (height-1,height,height+1):
        b.disc(x,y,cz,5,palette[2])
    b.block(x,height+2,cz,"shroomlight")
    return b.result()

def massive_mushrooms():
    b=Sculpture(47,45,47)
    for cx,cz,h,r,material in [(23,23,41,15,"red_mushroom_block"),(10,10,25,9,"brown_mushroom_block"),(35,33,29,9,"red_mushroom_block")]:
        for y in range(h-6):
            b.disc(cx,y,cz,max(1,3-y//11),"mushroom_stem")
        for y in range(h-8,h+1):
            radius=max(0,int(r*math.sqrt(max(0,1-((y-(h-8))/8)**2))))
            for x in range(cx-radius,cx+radius+1):
                for z in range(cz-radius,cz+radius+1):
                    if (x-cx)**2+(z-cz)**2<=radius**2:
                        block="mushroom_stem" if (x+z+y)%19==0 and y>h-6 else material
                        b.block(x,y,z,block)
        for n in range(6):
            ang=n*math.pi/3;x=cx+int((r-3)*math.cos(ang));z=cz+int((r-3)*math.sin(ang))
            b.block(x,h-9,z,"shroomlight")
    return b.result()

def elephant():
    # Weathered sandstone elephant formation, arched legs, sculpted trunk and tusks.
    b=Sculpture(61,49,43)
    def ellipsoid(cx,cy,cz,rx,ry,rz,base="andesite"):
        for x in range(max(0,int(cx-rx)),min(b.w,int(cx+rx)+1)):
            for y in range(max(0,int(cy-ry)),min(b.h,int(cy+ry)+1)):
                for z in range(max(0,int(cz-rz)),min(b.l,int(cz+rz)+1)):
                    q=((x-cx)/rx)**2+((y-cy)/ry)**2+((z-cz)/rz)**2
                    if q<=1:
                        material="tuff" if (x*7+y*3+z)%13==0 else "cobblestone" if q>.82 and (x+y+z)%7==0 else base
                        b.block(x,y,z,material)
    # Four separated pillars, body raised so the safari route passes underneath.
    for x in (20,39):
        for z in (13,29):
            for y in range(20):
                b.disc(x,y,z,6 if y<3 else 5,"andesite")
    ellipsoid(29,29,21,22,15,17)
    ellipsoid(49,28,20,11,13,11)
    ellipsoid(43,29,9,8,12,3,"tuff")
    ellipsoid(43,29,33,8,12,3,"tuff")
    for y in range(7,29):
        x=52+int(5*math.sin((29-y)/22*math.pi/2))
        b.disc(x,y,20,3 if y>12 else 2,"andesite")
    for side in (-1,1):
        z=20+side*7
        for n in range(9):
            b.disc(53+n//2,19+n//2,z+side*(n//4),1,"bone_block")
    for z in (13,27):b.block(55,31,z,"blackstone")
    return b.result()

def warden_gate():
    b=Sculpture(43,39,29);cx=21;cz=14
    for y in range(3):
        b.disc(cx,y,cz,12-y,"deepslate_tiles")
    for x in (8,34):
        b.box(x-3,2,cz-4,x+3,29,cz+4,"deepslate_bricks")
        for y in (4,12,20,27):
            b.box(x-4,y,cz-5,x+4,y,cz+5,"polished_deepslate")
            b.block(x,y+1,cz+6,"soul_lantern",{"hanging":"false","waterlogged":"false"})
    for x in range(8,35):
        arch=30+int(6*math.sin((x-8)/26*math.pi))
        for y in range(arch-4,arch+1):
            for z in range(cz-4,cz+5):
                b.block(x,y,z,"reinforced_deepslate" if y==arch else "deepslate_bricks")
    for x,z in [(12,9),(30,9),(17,20),(25,20)]:
        b.disc(x,3,z,3,"sculk")
        b.block(x,4,z,"sculk_catalyst",{"bloom":"false"})
    b.block(21,3,8,"chest",{"facing":"south","type":"single","waterlogged":"false"})
    return b.result()

def monoliths():
    b=Sculpture(37,42,37);cx=cz=18
    for x,z,h,r in [(18,18,40,3),(8,18,26,2),(28,18,29,2),(18,8,23,2),(18,28,25,2)]:
        for y in range(h):
            rr=max(0,r-int(y>h-5)-int(y>h-2))
            for xx in range(x-rr,x+rr+1):
                for zz in range(z-rr,z+rr+1):
                    b.block(xx,y,zz,"obsidian" if (xx+zz+y)%5 else "polished_blackstone")
            if y in (2,9,17,25) and y<h-2:
                b.disc(x,y,z,rr+1,"calcite",rr)
    for angle in range(0,360,30):
        x=cx+round(14*math.cos(math.radians(angle)));z=cz+round(14*math.sin(math.radians(angle)))
        b.block(x,1,z,"smooth_quartz")
        b.block(x,2,z,"soul_lantern",{"hanging":"false","waterlogged":"false"})
    return b.result()

# Each tuple is the main model, ground, then independent themed discoveries.
# All source paths are exact native NBTs from the installed 1.21.1 catalog.
ISLANDS={
 "ilha_da_nevoa":(d("firewatch_tower/firewatch_mangrove"),"coast",[
   c("swamp/ruin_m_1"),c("swamp/smallmangrove_house"),c("swamp/smallmangrove_house2"),
   m("houses/small_swamp_house"),v("village_swamp/swamp_village_fisher"),v("village_swamp/swamp_village_cauldron")]),
 "ilha_da_escalada":(a("abandoned_temple/abandoned_temple_0"),"peak",[
   m("other_decoration/mine_with_campsite"),m("houses/medium_igloo_2"),d("firewatch_tower/firewatch_taiga"),
   tc("meadow_swiss","meadow_small_house_1"),tc("snowy_taiga_viking","snowy_taiga_shepherd_1"),a("monastery/monastery_bridge_0")]),
 "ilha_da_tempestade":(m("houses/diorite_tower"),"peak",[
   m("houses/deepslate_house"),m("ruins/castle_ruins"),c("spruce/observatory"),m("other_decoration/campsite"),
   tc("old_growth_taiga_polish","old_growth_taiga_temple_1"),m("well/wells/rocky_well")]),
 "ilha_eletrica":("coil","peak",[
   c("pillage/houses/plains_medium_house_3"),a("mechanical_nest/mechanical_nest_towers_6_special"),
   m("well/small_copper_well"),c("big_windmill"),c("birch/birch_mine"),c("birch/birch_house_2")]),
 "ilha_do_relogio":("clock","coast",[
   c("birch/birch_house_6"),m("other_decoration/small_windmill"),tc("birch_forest_romanian","birch_forest_small_house_1"),
   c("birch/birch_house_1"),m("ruins/small_ruin"),m("other_decoration/wheat_grain_bin")]),
 "ilha_opalina":("crystals","coast",[
   m("houses/prismarine_house_1"),m("houses/prismarine_house_2"),m("ruins/ruined_beacon"),
   m("ruins/stone_pillars"),m("other_decoration/lecturn_garden"),m("stone_fountain")]),
}
GENERATED={"coil":coil,"clock":clock,"crystals":crystals,
           "sunflower":lambda:petal_flower("sunflower"),"tulip":lambda:petal_flower("tulip"),
           "lily":lambda:petal_flower("lily"),"massive_mushrooms":massive_mushrooms,"elephant":elephant,
           "warden_gate":warden_gate,"monoliths":monoliths}
# Installed Aquamirae templates derive from the catalog, independent of the file's version spelling.
def aq(path):
    catalog=json.loads((CAT/"catalogo.json").read_text("utf8"))["rows"]
    target="data/aquamirae/structure/"+path+".nbt"
    return next((row["mod"],target) for row in catalog if row["path"]==target)
ISLANDS.update({
 "ilha_das_flores_gigantes":("sunflower","coast",[
      "tulip","lily",m("houses/flower_hole"),m("other_decoration/bee_dome"),
      tc("flower_forest_japanese","flower_forest_park_1"),tc("meadow_swiss","meadow_medium_house_2")]),
 "massive_garden":("massive_mushrooms","land",[
      m("nature/big_oak_tree"),m("nature/medium_jungle_tree"),m("nature/medium_dark_oak_tree"),
      m("ruins/log_ruin"),m("ruins/tree_monument"),tc("forest_ruins","forest_temple_1")]),
 "ilha_da_arvore_da_vida":(tc("jungle_tribal","jungle_temple_1"),"land",[
      m("houses/azelea_house"),m("nature/medium_jungle_palm"),m("nature/medium_birch_tree"),
      m("other_decoration/fox_hut"),tc("jungle_tribal","jungle_library_1"),m("well/wells/jungle_well")]),
 "ilha_da_arvore_gigante":(pack("tree-house-base"),"coast",[
      m("nature/medium_oak_tree"),m("nature/medium_cherry_tree"),m("other_decoration/medium_bench"),
      tc("jungle_tribal","jungle_small_house_1"),tc("jungle_tribal","jungle_mason_1"),m("well/wells/oak_well")]),
 "ilha_elefante":("elephant","coast",[
      m("nature/medium_acacia_tree"),m("other_decoration/small_horse_campsite"),m("well/wells/acacia_well"),
      d("firewatch_tower/firewatch_savanna"),m("other_decoration/fire_camp"),m("ruins/statue_ruins")]),
 "jaya":(aq("pirate_outpost"),"tidal",[
      aq("pirate_ship"),m("small_ship"),c("jungle/well_1"),tc("jungle_tribal","jungle_toolsmith_1"),
      tc("jungle_tribal","jungle_weaponsmith_1"),tc("forest_ruins","forest_fisher_1")]),
})
CONTOURS={"jaya":"skull"}
LOOT={
    "ilha_das_flores_gigantes":"minecraft:chests/village/village_plains_house",
    "massive_garden":"minecraft:chests/jungle_temple",
    "ilha_da_arvore_da_vida":"minecraft:chests/jungle_temple",
    "ilha_da_arvore_gigante":"minecraft:chests/village/village_savanna_house",
    "ilha_elefante":"minecraft:chests/village/village_savanna_house",
    "jaya":"minecraft:chests/shipwreck_treasure",
}
CLUSTERS={
 "ilha_da_arvore_gigante":[tc("jungle_tribal","jungle_cartographer_1"),tc("jungle_tribal","jungle_leatherworker_1"),
      m("nature/medium_dark_oak_tree_2"),tc("jungle_tribal","jungle_large_house_1")],
 "jaya":[d("tavern/tavern_house_swamp"),tc("jungle_tribal","jungle_fisher_1"),
      tc("jungle_tribal","jungle_small_house_2"),tc("jungle_tribal","jungle_small_house_3"),
      tc("jungle_tribal","jungle_armorer_1")]
}



def orchard_sanctuary():
    # A maze of living hedges and a marble shrine, with room to walk around the fruit tree.
    b=Sculpture(39,20,39);cx=cz=19
    for r,gap_side in [(16,0),(12,1),(8,2)]:
        for x in range(cx-r,cx+r+1):
            for z in range(cz-r,cz+r+1):
                if max(abs(x-cx),abs(z-cz))!=r:continue
                gap=(z==cz+r and abs(x-cx-4)<=2) if gap_side==0 else (x==cx-r and abs(z-cz+4)<=2) if gap_side==1 else (z==cz-r and abs(x-cx+3)<=2)
                if gap:continue
                b.block(x,0,z,"chiseled_quartz_block")
                for y in range(1,4):
                    b.block(x,y,z,"oak_leaves",{"persistent":"true","distance":"1","waterlogged":"false"})
        for x,z in [(cx-r,cz-r),(cx+r,cz+r),(cx-r,cz+r),(cx+r,cz-r)]:
            b.box(x,0,z,x,5,z,"quartz_pillar",{"axis":"y"})
            b.block(x,6,z,"lantern",{"hanging":"false","waterlogged":"false"})
    for x,z in [(cx-5,cz-5),(cx+5,cz-5),(cx-5,cz+5),(cx+5,cz+5)]:
        b.box(x,0,z,x,8,z,"quartz_pillar",{"axis":"y"})
        b.disc(x,8,z,2,"smooth_quartz")
    for y in range(2):b.disc(cx,y,cz,5-y,"smooth_quartz")
    for y in range(2,13):b.disc(cx,y,cz,1,"oak_log")
    for y in range(8,17):
        r=max(2,6-abs(y-12))
        b.disc(cx,y,cz,r,"oak_leaves")
    for x,y,z in [(16,10,17),(22,12,16),(19,11,23),(23,14,21),(17,14,22)]:
        b.block(x,y,z,"red_wool")
    b.block(cx+2,2,cz,"chest",{"facing":"south","type":"single","waterlogged":"false"})
    return b.result()

VANILLA_JAR=Path("C:/Users/toins/.gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar")
ANCIENT_HASHES={
 "city_center/city_center_1":"c931dbee5b6d5213abf74c043a25e40b22c599f4871dfe80f1b6b56576c8fc07",
 "structures/barracks":"3a856b023f86e1a48f947d0261d28df0931414a7fffa69a4659be07d2abcd246",
 "structures/camp_1":"34448589727c0e1245c3761bebc1e77bd210e2148e59b85d8d3fdc0658faee90",
 "structures/chamber_1":"4b79f29dee7e2953403334ffd0789a5b91f889b9ec6ffa34ac03087a4428f95b",
 "structures/ice_box_1":"80473dff53bcb4c485a86b5b59dd5dc54122ac68eda0829e849bd4a07a62b4c8",
 "structures/tall_ruin_2":"9d568891aa9d449b816bb1a00cf07a2ef157f8c845a1f24640176a5a75ab5250",
 "structures/large_pillar_1":"aecb6245de67749a25e873241e1c3118431c8834223afbc069001771fa971c5b"
}
def ancient(path):return ("Minecraft 1.21.1","data/minecraft/structure/ancient_city/"+path+".nbt")

GENERATED["orchard_sanctuary"]=orchard_sanctuary
ISLANDS.update({
 "ilha_dos_frutos_proibidos":("orchard_sanctuary","land",[
      tc("flower_forest_japanese","flower_forest_small_farm_1"),tc("birch_forest_romanian","birch_forest_small_farm_1"),
      c("pillage/houses/plains_fountain_01"),d("remnant/bee_keeper"),
      tc("meadow_swiss","meadow_fisher_1"),m("well/wells/birch_well")]),
 "ilha_do_warden":(ancient("city_center/city_center_1"),"coast",[
      ancient("structures/barracks"),ancient("structures/camp_1"),ancient("structures/chamber_1"),
      ancient("structures/ice_box_1"),ancient("structures/tall_ruin_2"),ancient("structures/large_pillar_1")]),
 "ilha_fantasma":(pack("old-mansion"),"coast",[
      d("remnant/graveyard"),pack("hauntedchurch"),c("dark_forest/dark_forest_house_1"),
      d("remnant/big_remnant"),d("mangrove_witch_hut/mangrove_witch_hut_1"),d("remnant/remnant_tree")]),
 "ilha_da_noite_impossivel":(d("remnant/taiga_castle"),"coast",[
      m("houses/warped_house"),d("firewatch_tower/firewatch_dark_oak"),c("dark_forest/dark_tree"),
      m("well/wells/dark_oak_well"),d("remnant/woodland_hut"),d("remnant/zombie_horse_ranch")]),
 "ilha_dos_vampiros":(pack("gothic-mansion-with-twin-spires-and-ivy-clad-stone-walls"),"coast",[
      d("remnant/birch_forrest_graveyard"),d("remnant/ruin_smith"),d("remnant/forrest_smith"),
      a("thornborn_towers/thornborn_towers_hanging_medium_1"),d("remnant/school_remnant"),
      tc("forest_ruins","forest_weaponsmith_1")]),
 "ilha_monocromatica":("monoliths","coast",[
      m("houses/diorite_and_deepslate_house"),c("cave_ruins/cave_ruin1"),c("cave_ruins/cave_ruin3"),
      d("remnant/medium_remnant"),d("remnant/bridge_remnant"),m("well/wells/snowy_well")]),
})
CLUSTERS["ilha_dos_vampiros"]=[
      c("dark_forest/dark_forest_house_2"),c("dark_forest/dark_forest_house_3"),
      d("remnant/classic_village/church_1"),d("remnant/ominous_shop"),
      tc("old_growth_taiga_polish","old_growth_taiga_library_1")]
LOOT.update({
 "ilha_dos_frutos_proibidos":"minecraft:chests/jungle_temple",
 "ilha_do_warden":"minecraft:chests/ancient_city",
 "ilha_fantasma":"minecraft:chests/woodland_mansion",
 "ilha_da_noite_impossivel":"minecraft:chests/pillager_outpost",
 "ilha_dos_vampiros":"minecraft:chests/woodland_mansion",
 "ilha_monocromatica":"minecraft:chests/ruined_portal",
})

def spec(name,ground="land",main=False):
    result={"model":name,"ground":ground,"maxSlope":8 if main else 5,"supportDepth":10 if main else 6,
            "supportBlock":"minecraft:cobblestone","turn":-1}
    if main:
        result["minInland"]=20
        if ground=="coast":result["maxInland"]=220
    else:result.update(minRadius=90,maxRadius=550)
    return result

def registries(root):
    names=set()
    vanilla=Path("C:/Users/toins/.gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar")
    jars=[vanilla]+[p for p in (root/"run/mods").glob("*.jar") if re.search("biomesoplenty|biomeswevegone|regions_unexplored|^create-",p.name,re.I)]
    for path in jars:
        with zipfile.ZipFile(path) as z:
            for entry in z.namelist():
                match=re.fullmatch(r"assets/([^/]+)/blockstates/(.+)\.json",entry)
                if match:names.add(match.group(1)+":"+match.group(2))
    if "minecraft:stone" not in names:raise ValueError("Minecraft 1.21.1 registry unavailable")
    return names

def normalize_model(obj,known,substitutions,key_name):
    palette,grid=template(obj)
    remove={"minecraft:jigsaw","minecraft:structure_block","minecraft:structure_void","minecraft:barrier",
            "minecraft:spawner","minecraft:command_block","minecraft:chain_command_block","minecraft:repeating_command_block",
            "minecraft:tnt","minecraft:lava","minecraft:fire","minecraft:soul_fire"}
    for index,tag in enumerate(palette):
        key=str(tag["Name"])
        if key in remove:
            grid[grid==index]=-1
            continue
        if key_name.startswith("monocromatica_"):
            suffix=key.split(":")[-1]
            if re.match(r"(red|orange|yellow|pink|green|lime|blue|cyan|purple|magenta|brown)_",suffix):
                converted="minecraft:"+re.sub(r"^[a-z]+_","gray_",suffix)
                if converted in known:
                    palette[index]=nb.Compound(Name=nb.String(converted))
                    continue
            if key in ("minecraft:mossy_cobblestone","minecraft:mossy_stone_bricks"):
                palette[index]=nb.Compound(Name=nb.String(key.replace("mossy_","")))
                continue
        if key in known:continue
        suffix=key.split(":")[-1]
        if suffix=="iron_chain":new="minecraft:chain"
        elif suffix=="grass":new="minecraft:short_grass"
        elif suffix.endswith("_shelf"):new="minecraft:bookshelf"
        elif suffix=="bush":new="minecraft:short_grass"
        elif suffix.startswith("pale_"):new="minecraft:"+suffix.replace("pale_oak","birch").replace("pale_moss","moss")
        elif "lantern" in suffix or "lamp" in suffix:new="minecraft:lantern"
        elif "chest" in suffix or "barrel" in suffix:new="minecraft:barrel"
        elif "plank" in suffix:new="minecraft:spruce_planks"
        elif "log" in suffix or "wood" in suffix:new="minecraft:spruce_log"
        elif "stone" in suffix or "brick" in suffix:new="minecraft:stone_bricks"
        else:new="minecraft:air"
        if new not in known:new="minecraft:air"
        substitutions[key]=new
        palette[index]=nb.Compound(Name=nb.String(new))
    if key_name=="da_tempestade_marco":
        tops=np.argwhere(grid>=0)
        nonair=[p for p in tops if str(palette[int(grid[tuple(p)])]["Name"]) not in
                ("minecraft:air","minecraft:cave_air","minecraft:structure_void")]
        top=max(nonair,key=lambda p:(p[0],-abs(p[1]-grid.shape[1]/2)-abs(p[2]-grid.shape[2]/2)))
        if int(top[0])+1>=grid.shape[0]:grid=np.pad(grid,((0,1),(0,0),(0,0)),constant_values=-1)
        grid[int(top[0])+1,int(top[1]),int(top[2])]=len(palette)
        palette.append(nb.Compound(Name=nb.String("minecraft:lightning_rod"),
                    Properties=nb.Compound(facing=nb.String("up"),powered=nb.String("false"),waterlogged=nb.String("false"))))
    return packed(palette,grid)

def build(root,out,limit):
    catalogue=json.loads((CAT/"catalogo.json").read_text("utf8"))["rows"]
    catalogue += json.loads((CAT/"structure-pack.json").read_text("utf8"))["rows"]
    rows={(r["mod"],r["path"]):r for r in catalogue}
    known=registries(root)
    models=nb.File(); profiles=[]; used=set(); substitutions={}
    for id,(landmark,ground,discoveries) in list(ISLANDS.items())[:limit]:
        prefix=id.removeprefix("ilha_")
        def add(key,source):
            if isinstance(source,str):
                item=GENERATED[source]()
                print("GENERATED",key,list(map(int,item["size"])),len(item["pos"]),source)
            else:
                owner,path=source
                if owner=="Minecraft 1.21.1":
                    relative=path.removeprefix("data/minecraft/structure/ancient_city/").removesuffix(".nbt")
                    record={"sha":ANCIENT_HASHES[relative],"img":"rendered-from-packed-model"}
                    with zipfile.ZipFile(VANILLA_JAR) as archive:raw=archive.read(path)
                    plain=gzip.decompress(raw)
                    if hashlib.sha256(plain).hexdigest()!=record["sha"]:raise ValueError(path)
                    obj=nb.File.parse(io.BytesIO(plain))
                else:record=rows[owner,path]
                if owner=="Structure Pack":
                    raw=(PACK/path).read_bytes()
                    if hashlib.sha256(raw).hexdigest()!=record["sha"]:raise ValueError(path)
                    obj=nb.load(PACK/path)
                elif owner!="Minecraft 1.21.1":
                    with zipfile.ZipFile(root/"run/mods"/owner) as z:raw=z.read(path)
                    plain=gzip.decompress(raw)
                    if hashlib.sha256(plain).hexdigest()!=record["sha"]:raise ValueError(path)
                    obj=nb.File.parse(io.BytesIO(plain))
                if record["sha"] in used:raise ValueError("Repeated source "+path)
                used.add(record["sha"])
                item=normalize_model(obj,known,substitutions,key)
                print("SOURCE",key,list(map(int,item["size"])),len(item["pos"]),owner,path,record["img"])
            if not item["pos"].size:raise ValueError("Empty "+key)
            states=list(map(int,item["states"]))
            for index in set(states):
                name=str(item["palette"][index]["Name"])
                if name not in known or name in {"minecraft:jigsaw","minecraft:structure_block","minecraft:barrier","minecraft:spawner","minecraft:tnt"}:
                    raise ValueError((key,name))
            models[key]=item
            return key
        main=add(prefix+"_marco",landmark)
        cluster=[]
        for n,source in enumerate(CLUSTERS.get(id,[]),1):
            p=spec(add(prefix+"_nucleo_"+str(n),source))
            p.update(minRadius=30,maxRadius=120)
            cluster.append(p)
        extras=[]
        for n,source in enumerate(discoveries,1):
            piece=spec(add(prefix+"_descoberta_"+str(n),source))
            if id=="jaya" and n in (1,2):piece.update(ground="floating",waterline=3 if n==1 else 1)
            extras.append(piece)
        landmark_spec=spec(main,ground,True)
        if id=="ilha_da_arvore_da_vida":landmark_spec.update(minRadius=0,maxRadius=18,maxSlope=4,supportDepth=4)
        if id=="ilha_da_arvore_gigante":landmark_spec.update(maxSlope=10,supportDepth=12,minInland=55,maxInland=260)
        if id=="ilha_elefante":landmark_spec.update(maxSlope=9,supportDepth=12,minInland=55,maxInland=240)
        if id=="massive_garden":landmark_spec.update(maxSlope=9,supportDepth=12,minInland=45)
        if id=="ilha_fantasma":landmark_spec.update(maxSlope=10,supportDepth=12,minInland=40,maxInland=240)
        if id=="ilha_dos_vampiros":landmark_spec.update(maxSlope=14,supportDepth=16,minInland=60,maxInland=260)
        if id=="ilha_do_warden":landmark_spec.update(maxSlope=8,supportDepth=10,minInland=32)
        if id=="ilha_dos_frutos_proibidos":landmark_spec.update(maxSlope=7,supportDepth=8,minInland=50)
        profiles.append({"id":id,"library":"outer_ilha_02","contour":CONTOURS.get(id,"natural"),
                         "landmark":landmark_spec,"cluster":cluster,"discoveries":extras,
                         "pickDiscoveries":0,"loot":LOOT.get(id,"minecraft:chests/shipwreck_supply"),
                         "villagers":len(cluster) if cluster else 0})
    out.parent.mkdir(parents=True,exist_ok=True)
    models.save(out,gzipped=True)
    (ROOT/"src/main/resources/data/tpirateswg/outer_seas/ilha_02.json").write_text(
        json.dumps(profiles,indent=2,ensure_ascii=False)+"\n",encoding="utf8")
    print("VALIDATED",len(profiles),"islands",len(models),"models",len(used),"catalogue sources","substitutions",substitutions)

if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("--root",type=Path,default=Path("C:/Projetos/Mod/PiratesWorldGen"))
    parser.add_argument("--output",type=Path,default=Path("F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_02.nbt"))
    parser.add_argument("--limit",type=int,default=18)
    args=parser.parse_args()
    build(args.root,args.output,args.limit)
