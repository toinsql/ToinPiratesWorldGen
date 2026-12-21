#!/usr/bin/env python3
"""Private models for the seven Mar Branco/Afrodite landmarks (CI-2112-02)."""
from __future__ import annotations

import argparse
import math
import re
import zipfile
from pathlib import Path

import nbtlib
from nbtlib import Compound

import build_sky_hell_nbt as shared

ROOT = Path(__file__).resolve().parents[1]
MODS = Path("C:/Projetos/Mod/PiratesWorldGen/run/mods")
VANILLA = Path("C:/Users/toins/.gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar")
OUT = ROOT / "run/config/tpirateswg/smp-structures/sky_hell_ilha_02.nbt"


def block(name, **properties):
    return shared.b("minecraft:" + name, **properties)


def fill(cells, x1, x2, y1, y2, z1, z2, material, **properties):
    for x in range(x1, x2 + 1):
        for y in range(y1, y2 + 1):
            for z in range(z1, z2 + 1):
                cells[x, y, z] = block(material, **properties)


def ellipsoid(cells, center, radii, material, hollow=False):
    cx, cy, cz = center
    rx, ry, rz = radii
    for x in range(cx-rx, cx+rx+1):
        for y in range(cy-ry, cy+ry+1):
            for z in range(cz-rz, cz+rz+1):
                d=((x-cx)/rx)**2+((y-cy)/ry)**2+((z-cz)/rz)**2
                if d<=1 and (not hollow or d>=.64):
                    cells[x,y,z]=block(material)


def timber(cells, start, end, width, material="stripped_spruce_log"):
    steps=max(abs(a-b) for a,b in zip(start,end))
    for t in range(steps+1):
        x,y,z=(round(a+(b-a)*t/max(1,steps)) for a,b in zip(start,end))
        fill(cells,x-width,x+width,y-width,y+width,z-width,z+width,material)


def shell(cells, x1, x2, z1, z2, height, wall, floor, glass, doorway):
    fill(cells, x1, x2, 0, 0, z1, z2, floor)
    for x in range(x1, x2 + 1):
        for z in range(z1, z2 + 1):
            for y in range(1, height):
                edge = x in (x1, x2) or z in (z1, z2)
                if not edge or (z == z1 and abs(x - doorway) <= 1 and y <= 3):
                    continue
                window = 2 <= y <= min(4, height - 2) and (x + z) % 7 in (2, 3, 4)
                cells[x, y, z] = block(glass if window else wall)
            cells[x, height, z] = block(floor)


def lunar_lab():
    c = {}
    # A continuous pressurized complex, with four distinct rooms and a central gallery.
    shell(c, -30, 30, -12, 12, 8, "white_concrete", "polished_deepslate", "cyan_stained_glass", 0)
    for x1, x2, z1, z2 in ((-30, -13, 12, 30), (13, 30, 12, 30),
                            (-30, -13, -30, -12), (13, 30, -30, -12)):
        shell(c, x1, x2, z1, z2, 9, "smooth_quartz", "iron_block", "cyan_stained_glass", (x1+x2)//2)
        for x in range((x1+x2)//2-1, (x1+x2)//2+2):
            for y in range(1, 4):
                c.pop((x, y, z1 if z1 == 12 else z2), None)
                c.pop((x, y, z1 if z1 == -30 else z2), None)
    # Glass research domes mark the four wings, and a barrel vault links them.
    for sx in (-21, 21):
        for sz in (-21, 21):
            for dx in range(-9, 10):
                for dz in range(-9, 10):
                    r = math.hypot(dx, dz)
                    if r <= 8.8:
                        c.pop((sx + dx, 9, sz + dz), None)
                        y = 9 + int(6 * math.sqrt(1 - (r / 9) ** 2))
                        c[sx + dx, y, sz + dz] = block("iron_block" if abs(dx) <= 1 or abs(dz) <= 1 else "cyan_stained_glass")
    for x in range(-30, 31):
        for z in range(-6, 7):
            c.pop((x, 8, z), None)
            y = 8 + int(5 * math.sqrt(1 - (z / 7) ** 2))
            c[x, y, z] = block("iron_block" if x % 7 == 0 or abs(z) == 6 else "light_blue_stained_glass")
        for y in range(8, 13):
            if x in (-30, 30):
                for z in range(-6, 7):
                    if y <= 8 + int(5 * math.sqrt(1 - (z / 7) ** 2)):
                        c[x, y, z] = block("white_concrete")
    for x in range(-27, 28, 6):
        c[x, 0, 0] = block("sea_lantern")
        c[x, 7, 0] = block("end_rod", facing="down")
    for sx in (-23, 23):
        for sz in (-23, 23):
            for x in range(sx-5, sx+6):
                for z in range(sz-5, sz+6):
                    if abs(x-sx) == 5 or abs(z-sz) == 5:
                        c[x, 1, z] = block("smooth_quartz")
            c[sx, 1, sz] = block("crafting_table" if sz < 0 else "brewing_stand")
            c[sx+3, 1, sz+2] = block("barrel", facing="up")
            c[sx-3, 1, sz-2] = block("chest", facing="south")
            c[sx, 2, sz+5] = block("redstone_lamp")
    # Sample chambers; ore and alien specimens represented by crystal displays.
    for x, ore in ((-25, "diamond_ore"), (-17, "redstone_ore"), (17, "amethyst_block"), (25, "emerald_ore")):
        fill(c, x-1, x+1, 1, 1, 6, 8, "iron_block")
        c[x, 2, 7] = block(ore)
        for y in (2, 3, 4):
            for dx, dz in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                c[x+dx, y, 7+dz] = block("light_blue_stained_glass")
    # Airlock passage is open, framed by indicator lights.
    fill(c, -3, 3, 0, 0, -25, -13, "iron_block")
    for z in range(-25, -12):
        for x in (-3, 3):
            fill(c, x, x, 1, 4, z, z, "white_concrete")
        fill(c, -3, 3, 5, 5, z, z, "light_blue_stained_glass")
        if z % 4 == 0:
            c[0, 0, z] = block("sea_lantern")
    # Visible suspended gangway, a luminous central reactor and industrial conduits.
    # The author reference shows the central reactor looking through the lunar opening.
    fill(c,-65,65,0,0,-9,9,"polished_andesite")
    for x in range(-65,66):
        for z in (-9,9):
            c[x,1,z]=block("iron_bars")
            if x%8==0:c[x,0,z]=block("sea_lantern")
    for x in range(-6,7):
        for z in range(-6,7):
            for y in range(1,32):
                r=math.hypot(x,z)
                if r<=5.4 and (r>=4 or y in (1,31)):
                    c[x,y,z]=block("cyan_stained_glass" if y%7 else "polished_deepslate")
                elif r<=2:
                    c[x,y,z]=block("sea_lantern")
    for y in (1,8,15,22,29):
        for x in range(-8,9):
            for z in range(-8,9):
                if 6<=math.hypot(x,z)<8.5:c[x,y,z]=block("iron_block")
    for sx in (-1,1):
        timber(c,(sx*7,26,0),(sx*20,26,0),1,"cut_copper")
        timber(c,(sx*20,26,0),(sx*20,12,0),1,"cut_copper")
        fill(c,sx*20-2,sx*20+2,12,12,-2,2,"oxidized_copper")
    ellipsoid(c,(48,13,0),(8,10,8),"white_concrete",hollow=True)
    ellipsoid(c,(48,14,0),(4,6,4),"yellow_stained_glass")
    for x in (42,54):
        fill(c,x-1,x+1,1,10,-1,1,"iron_block")
    # At radius 110 the dish needs to share the lab platform, inside the chamber.
    for (x,y,z),state in lunar_observatory().items():
        c[x-46,y,z]=state
    # Front access stairs rise to a viewing platform above the lab roof.
    for z in range(-36,-12):
        y=(z+36)//2
        for x in range(-4,5):
            c[x,y,z]=block("polished_andesite_stairs",facing="south")
        for x in (-5,5):c[x,y+1,z]=block("iron_bars")
    return c


def lunar_observatory():
    c = {}
    # Enclosed control room under a large radio telescope dish.
    shell(c, -10, 10, -10, 10, 7, "white_concrete", "iron_block", "light_blue_stained_glass", 0)
    for x in range(-7, 8, 4):
        c[x, 1, 8] = block("lectern", facing="north")
        c[x, 2, 9] = block("cyan_stained_glass")
    c[8, 1, 4] = block("chest")
    fill(c, -2, 2, 8, 14, -2, 2, "iron_block")
    for x in range(-19, 20):
        for z in range(-19, 20):
            r = math.hypot(x, z)
            if r <= 19:
                y = 15 + int(r*r/43)
                c[x, y, z] = block("smooth_quartz" if r < 17 else "polished_andesite")
                if abs(x) <= 1 or abs(z) <= 1:
                    c[x, y+1, z] = block("iron_block")
    fill(c, 0, 0, 16, 26, 0, 0, "iron_bars")
    c[0, 27, 0] = block("sea_lantern")
    return c


def lunar_corridor():
    c = {}
    # Sparse light poles mark the natural cave floor between the southern opening and lab.
    for z in range(-24, 25, 12):
        for x in (-4, 4):
            c[x, 0, z] = block("iron_block")
            c[x, 1, z] = block("iron_bars")
            c[x, 2, z] = block("sea_lantern")
    return c


def whale_sanctuary():
    """Ancient living tree carrying the huge nest shown in the author's reference."""
    c={}
    for y in range(0,26):
        r=max(3,int(8-y*.17))
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                if math.hypot(x,z)<=r:
                    c[x,y,z]=block("oak_log",axis="y")
    for a in range(0,360,60):
        angle=math.radians(a)
        root=(round(13*math.cos(angle)),0,round(13*math.sin(angle)))
        timber(c,(0,5,0),root,2,"oak_log")
        branch=(round(22*math.cos(angle)),25+(a%3),round(17*math.sin(angle))-6)
        timber(c,(0,13,0),branch,2,"oak_log")
        ellipsoid(c,(branch[0],branch[1]+4,branch[2]),(12,6,10),"oak_leaves")
    ellipsoid(c,(0,30,-8),(15,7,12),"oak_leaves")
    timber(c,(0,15,1),(0,23,22),2,"oak_log")
    # The woven bowl is open, lined with moss and three large egg-like calcite forms.
    for x in range(-15,16):
        for z in range(-11,12):
            r=(x/15)**2+(z/11)**2
            if r<=1:
                y=23+int(5*r)
                c[x,y,z+22]=block("stripped_oak_log",axis="x" if (x+z)%2 else "z")
                if r>.65:c[x,y+1,z+22]=block("oak_fence")
    for x,z in ((-6,1),(2,-3),(7,4)):
        ellipsoid(c,(x,28,z+22),(3,5,3),"calcite")
    # A staircase spirals around the trunk, with a landing at the nest level.
    for step in range(28):
        theta=step*math.pi/7
        x,z=round(11*math.cos(theta)),round(11*math.sin(theta))
        next_theta=(step+1)*math.pi/7
        next_x,next_z=round(11*math.cos(next_theta)),round(11*math.sin(next_theta))
        for n in range(6):
            u=round(x+(next_x-x)*n/5)
            v=round(z+(next_z-z)*n/5)
            fill(c,u-1,u+1,step,step,v-1,v+1,"oak_planks")
        if step%3==0:c[x,step+1,z]=block("lantern")
    fill(c,-6,6,27,27,10,18,"oak_planks")
    c[0,28,13]=block("barrel",facing="up")
    return c


def whale_lookout():
    c={}
    # A small elevated timber viewing station, intentionally much smaller than the nest.
    for x in (-7,7):
        for z in (-6,6):
            fill(c,x-1,x+1,0,9,z-1,z+1,"oak_log")
    fill(c,-9,9,6,6,-8,8,"spruce_planks")
    for x in range(-9,10):
        for z in (-8,8):
            if abs(x)>2:c[x,7,z]=block("oak_fence")
    for z in range(-8,9):
        for x in (-9,9):c[x,7,z]=block("oak_fence")
    for x in range(-10,11):
        for z in range(-9,10):
            y=12+(9-abs(z))//3
            c[x,y,z]=block("spruce_planks")
    for z in range(-19,-8):
        y=(z+19)//2
        fill(c,-2,2,y,y,z,z,"spruce_planks")
        c[-3,y+1,z]=block("oak_fence")
        c[3,y+1,z]=block("oak_fence")
    c[0,7,4]=block("lectern",facing="south")
    c[6,7,3]=block("chest")
    return c


def blue_whale(length, width, height, fin_span, bent):
    """Original living whale sculpture based on the author's blue/white cetaceans."""
    c={}
    front=int(length*.39)
    tail=-int(length*.60)
    def section(t):
        # Full rounded head and narrow peduncle, with a short curved nose cap.
        if t<.55:
            return math.sin(math.pi*t/1.1)**.72
        if t<.88:
            return 1-.09*(t-.55)/.33
        return .91*math.sqrt(max(0,1-((t-.88)/.12)**2))
    for z in range(tail,front+1):
        t=(z-tail)/(front-tail)
        radius_factor=section(t)
        # A rounded broad head, gently tapered tail stalk.
        rx=max(1,width*radius_factor*(.66+.43*t))
        ry=max(1,height*radius_factor*(.64+.39*t))
        cy=int(bent*math.sin(math.pi*(1-t)))
        for x in range(-math.ceil(rx),math.ceil(rx)+1):
            for y in range(cy-math.ceil(ry),cy+math.ceil(ry)+1):
                if (x/rx)**2+((y-cy)/ry)**2>1:continue
                if y<cy-ry*.20:
                    name="calcite" if (z+x+y)%9 else "light_gray_concrete"
                elif y<cy+ry*.12:
                    name="light_blue_terracotta" if (z-x)%7 else "blue_terracotta"
                elif y>cy+ry*.65 and (x+3*z)%19<3:
                    name="blue_ice"
                else:
                    name="blue_concrete" if (x+y+z)%6 else "blue_terracotta"
                c[x,y,z]=block(name)
    # Swept pectoral fins descend toward the tips, and twin tail flukes sweep back.
    for side in (-1,1):
        for x in range(width//2,fin_span+1):
            u=(x-width/2)/max(1,fin_span-width/2)
            center_z=int(front*.32-18*u)
            chord=max(1,int(11*(1-u)**.55))
            cy=int(-height*.15-u*height*.65)
            for z in range(center_z-chord,center_z+chord+1):
                for y in range(cy-1,cy+2):
                    c[side*x,y,z]=block("calcite" if y==cy-1 else "blue_concrete")
        for x in range(0,width+9):
            u=x/(width+9)
            z0=tail+4-int(8*u)
            chord=max(1,int(7*math.sin(math.pi*(.12+.79*u))))
            for z in range(z0-chord,z0+chord+1):
                for y in range(int(bent+5*u)-1,int(bent+5*u)+2):
                    c[side*x,y,z]=block("blue_terracotta" if y==int(bent+5*u)-1 else "blue_concrete")
    # Eyes and mouth line, positioned on both rounded cheeks.
    z=int(front*.56)
    t=(z-tail)/(front-tail)
    rx=width*section(t)*(.66+.43*t)
    for side in (-1,1):
        x=side*round(rx*.96)
        for dz in (-1,0,1):
            c[x,1,z+dz]=block("white_concrete")
        c[x+side,1,z]=block("black_concrete")
    for z in range(int(front*.57),front-1):
        t=(z-tail)/(front-tail)
        rx=width*section(t)*(.66+.43*t)
        for side in (-1,1):
            c[side*round(rx*.92),-max(1,int(height*.20)),z]=block("gray_concrete")
    return c


def cloud_dock():
    """Timber drydock cantilevered from the island, as in the author reference."""
    c={}
    # Three braced parallel piers, with working platform at y=9 and access ramp.
    for x in range(-33,34):
        for z in range(-52,56):
            if abs(x)>=14 or z<-40 or z>45:
                c[x,9,z]=block("spruce_planks")
                if abs(x)==33 or (z==55 and abs(x)>4):c[x,10,z]=block("oak_fence")
    for z in (-43,-22,0,22,44):
        for x in (-30,30):
            timber(c,(x,0,z-7),(x,8,z+3),1)
            timber(c,(x,0,z),(x,8,z),1)
        timber(c,(-32,7,z),(32,7,z),1)
    for z in range(-64,-51):
        y=min(9,max(0,z+64))
        for x in range(-4,5):c[x,y,z]=block("spruce_planks")
        c[-5,y+1,z]=block("oak_fence")
        c[5,y+1,z]=block("oak_fence")
    # Curved unfinished vessel hull raised on timber blocks, with ribs and planking.
    for z in range(-43,49):
        frac=(z+43)/92
        width=max(1,int(16*math.sin(math.pi*frac)**.65))
        keel=11+int(8*max(0,(frac-.72)/.28)**2)
        for x in range(-width,width+1):
            y=keel+int((abs(x)/width)**2*11)
            if z%8 in (0,1) or abs(x)>=width-1 or z<13:
                c[x,y,z]=block("stripped_spruce_log",axis="z") if z%8 in (0,1) else block("spruce_planks")
                if z%8 in (0,1):
                    c[x,y+1,z]=block("oak_log",axis="x")
        if z%8==0:
            fill(c,-width,width,keel+12,keel+12,z,z,"stripped_oak_log",axis="x")
            for x in (-width,width):
                c[x,keel+13,z]=block("oak_fence")
    # Curled stempost visible at the outboard prow.
    for y in range(21,39):
        z=44+int((y-21)*.45)
        fill(c,-1,1,y,y,z-1,z+1,"stripped_birch_log")
    for x in range(-3,4):
        for y in range(34,42):
            if 2<=math.hypot(x,y-38)<4.5:
                c[x,y,53]=block("smooth_quartz")
    for x,z,side in ((-26,-20,1),(27,24,-1)):
        timber(c,(x,9,z),(x,39,z),1)
        timber(c,(x,37,z),(x+side*24,37,z),1)
        timber(c,(x,20,z),(x+side*15,36,z),1)
        for y in range(23,36):c[x+side*22,y,z]=block("chain",axis="y")
        fill(c,x+side*22-3,x+side*22+3,22,22,z-3,z+3,"oak_planks")
        for sx in (-2,2):c[x+side*22+sx,23,z]=block("barrel",facing="up")
    # Red tiled carpenter's workshop, exposed timber frame and warm lamps.
    workshop={}
    shell(workshop,-32,-11,-46,-18,9,"oak_planks","spruce_planks","glass",-21)
    for x in range(-34,-8):
        for z in range(-48,-16):
            y=10+max(0,11-abs(x+21))//2
            workshop[x,y,z]=block("brick_stairs",facing="east" if x<-21 else "west")
    for x in (-32,-22,-11):
        for z in (-46,-18):
            fill(workshop,x,x,1,10,z,z,"stripped_spruce_log")
    for z in (-42,-32,-22):
        workshop[-29,1,z]=block("crafting_table")
        workshop[-14,1,z]=block("smithing_table")
        workshop[-15,1,z+1]=block("anvil")
        workshop[-22,8,z]=block("lantern",hanging="true")
        workshop[-28,1,z+2]=block("barrel",facing="up")
    for (x,y,z),state in workshop.items():c[x,y+9,z]=state
    for x in (16,22,28):
        for dz in range(-38,-32):
            for y in range(10,13):c[x,y,dz]=block("stripped_birch_log",axis="z")
    c[18,10,-20]=block("chest")
    c[21,10,-20]=block("crafting_table")
    return c


def thunder_temple():
    """White divine temple, lightning emblem, halo, cloud stairs and secret chapel."""
    c={}
    # Stepped marble plinth, main doors open to the southern cloud approach.
    for y,r in ((0,39),(1,37),(2,35),(3,33),(4,31),(5,29)):
        fill(c,-r,r,y,y,-r,r,"smooth_quartz")
    for x in range(-28,29):
        for z in range(-28,28):
            c[x,6,z]=block("quartz_bricks" if (x+z)%8 else "gold_block")
    for x in range(-25,26):
        for z in range(-20,27):
            for y in range(7,38):
                if x not in (-25,25) and z not in (-20,26):continue
                opening=z==-20 and abs(x)<=13 and y<31 and (y<22 or (x/13)**2+((y-22)/10)**2<1)
                side_window=x in (-25,25) and z%10 in (2,3,4) and 16<y<28
                if not opening:c[x,y,z]=block("white_stained_glass" if side_window else "smooth_quartz")
    # Fluted monumental columns framing the archway.
    for x in (-32,-20,20,32):
        for z in (-22,19):
            for y in range(6,39):
                r=3 if y in (6,7,35,36,37,38) else 2
                for dx in range(-r,r+1):
                    for dz in range(-r,r+1):
                        if math.hypot(dx,dz)<=r+.2:
                            c[x+dx,y,z+dz]=block("gold_block" if y in (8,35) else "quartz_pillar")
    for y in range(38,47):
        r=34-(y-38)
        fill(c,-r,r,y,y,-24+(y-38)//2,23-(y-38)//2,"smooth_quartz")
        if y in (39,43):
            for x in range(-r,r+1):
                c[x,y,-24+(y-38)//2]=block("chiseled_quartz_block")
    # Crown lantern rotunda and golden halo in the frontal plane.
    for i in range(12):
        a=2*math.pi*i/12
        x,z=round(11*math.cos(a)),round(11*math.sin(a))
        fill(c,x-1,x+1,47,62,z-1,z+1,"quartz_pillar")
        c[x,63,z]=block("gold_block")
    for x in range(-14,15):
        for z in range(-14,15):
            r=math.hypot(x,z)
            if r<=14:
                y=63+int(9*math.sqrt(1-(r/14)**2))
                c[x,y,z]=block("smooth_quartz")
                if abs(x)<1 or abs(z)<1:c[x,y,z]=block("gold_block")
    for x in range(-23,24):
        for y in range(39,86):
            r=math.hypot(x,y-62)
            if 21.5<=r<=23.5:
                c[x,y,-21]=block("gold_block" if (x+y)%6 else "shroomlight")
    # Golden lightning bolt above the arch.
    for y in range(33,45):
        center=round(-4+(y-33)*.65) if y>38 else round(3-(38-y)*.9)
        fill(c,center-2,center+2,y,y,-25,-24,"gold_block")
    # Freestanding thunder towers with copper lightning rods.
    for sx in (-1,1):
        x=sx*45
        for z in (-20,20):
            for y in range(0,61):
                r=4 if y<8 or y in (38,39,54,55,56) else 3
                for dx in range(-r,r+1):
                    for dz in range(-r,r+1):
                        if abs(dx)==r or abs(dz)==r or y<3:
                            c[x+dx,y,z+dz]=block("quartz_pillar" if y%9 else "gold_block")
                if 20<y<43:c[x,y,z]=block("sea_lantern")
            fill(c,x-1,x+1,61,63,z-1,z+1,"cut_copper")
            c[x,64,z]=block("lightning_rod",facing="up")
    # Four accessible ascending steps of white cloud with small gaps for the trial.
    for n in range(8):
        y=n//2
        z=-83+n*6
        fill(c,-5,5,y,y,z,z+4,"snow_block" if n%2 else "smooth_quartz")
        for x in (-5,5):c[x,y+1,z+2]=block("sea_lantern")
    for z in range(-39,-27):
        y=3+(z+39)//4
        fill(c,-8,8,y,y,z,z,"smooth_quartz")
        c[-8,y+1,z]=block("quartz_slab",type="bottom")
        c[8,y+1,z]=block("quartz_slab",type="bottom")
    # Divine hall altar, side chapel and secret behind the side pillars.
    fill(c,-5,5,7,7,13,22,"chiseled_quartz_block")
    fill(c,-2,2,8,9,16,19,"gold_block")
    c[0,10,18]=block("sea_lantern")
    for x in (-19,19):
        for z in (-8,8,19):
            c[x,7,z]=block("sea_lantern")
    fill(c,15,23,7,7,8,22,"smooth_quartz")
    fill(c,15,15,8,14,13,22,"quartz_pillar")
    fill(c,15,23,8,14,22,22,"quartz_pillar")
    c[19,8,20]=block("chest",facing="north")
    c[-19,7,14]=block("lectern",facing="north")
    return c


def core_cells(raw, ice):
    """Keep the native arena and altar at their original relative locations, changing decorative materials."""
    _,cells=shared.read_blocks_from_nbt(raw)
    xs,ys,zs=zip(*cells)
    cx=(min(xs)+max(xs))//2
    cy=min(ys)
    cz=(min(zs)+max(zs))//2
    out={}
    for (x,y,z),state in cells.items():
        name,props=state
        if name.startswith("minecraft:"):
            plain=name.split(":")[1]
            if ice:
                swap={"obsidian":"blue_ice","andesite":"packed_ice","cobblestone":"packed_ice"}
            else:
                swap={"obsidian":"stone_bricks","blackstone":"stone_bricks","polished_blackstone":"polished_andesite",
                      "polished_blackstone_bricks":"stone_bricks","basalt":"polished_andesite",
                      "magma_block":"smooth_quartz","red_nether_bricks":"stone_bricks",
                      "netherrack":"stone","deepslate":"stone_bricks","cobbled_deepslate":"cobblestone"}
            if plain in swap:
                state=block(swap[plain])
        out[x-cx,y-cy,z-cz]=state
    return out


def enclosed_arena(raw, ice=False):
    floor=26 if ice else 16
    radius=96 if ice else 67
    inner=radius-19
    paving="blue_ice" if ice else "smooth_quartz"
    wall="packed_ice" if ice else "stone_bricks"
    column="blue_ice" if ice else "quartz_pillar"
    accent="blue_stained_glass" if ice else "gold_block"
    # The native arena foundation and battle altar remain. Its former visible
    # inner wall is replaced by the single enclosed bowl in the author's image.
    c={pos:state for pos,state in core_cells(raw,ice).items()
       if pos[1]<=floor or state[0] in shared.PRESERVE_OPTIONAL_MOD_BLOCKS}
    # Circular arena shell, protected central native altar, stepped seating and contiguous approach.
    for x in range(-radius,radius+1):
        for z in range(-radius,radius+1):
            r=math.hypot(x,z)
            if r>radius:continue
            c.setdefault((x,0,z),block(wall))
            if r<inner:c[x,floor,z]=block(paving)
            else:c.setdefault((x,floor,z),block(paving))
            gate=z>0 and abs(x)<=6
            if inner<=r<=radius and not gate:
                tier=floor+int((r-inner)//3)
                for y in range(0,tier):
                    if r>radius-3 or y>=tier-2:c.setdefault((x,y,z),block(wall))
                c.setdefault((x,tier,z),block("smooth_quartz_slab" if ice else "stone_brick_slab",type="bottom"))
                if radius-2.5<=r<=radius:
                    for y in range(tier,tier+8):c.setdefault((x,y,z),block(column if (x+z)%5==0 else wall))
                    c[x,tier+8,z]=block(paving)
    if not ice:
        for x in range(-inner+1,inner):
            for z in range(-inner+1,inner):
                r=math.hypot(x,z)
                if r>inner-1:continue
                # Compass rose on the walkable core floor.
                if (abs(x)<=1 and abs(z)<inner*.75) or (abs(z)<=1 and abs(x)<inner*.75) or abs(abs(x)-abs(z))<=1 and r<inner*.52 or abs(r-inner*.62)<.7:
                    c[x,floor,z]=block("polished_andesite")
                elif (x+z)%7==0:
                    c.setdefault((x,floor,z),block(paving))
    for i in range(24):
        a=2*math.pi*i/24
        x,z=round((radius-1)*math.cos(a)),round((radius-1)*math.sin(a))
        if z>0 and abs(x)<10:continue
        for y in range(floor+6,floor+21):
            fill(c,x-1,x+1,y,y,z-1,z+1,column)
        fill(c,x-2,x+2,floor+19,floor+20,z-2,z+2,accent)
        c[x,floor+21,z]=block("sea_lantern")
        if not ice:
            c[x,floor+18,z]=block("red_banner",rotation=str((i*16//24)%16))
        else:
            # Tapered blue ice spires radiate outward around the bowls, as in the image.
            height=22+(i*7)%20
            for h in range(height):
                radius2=max(1,4-int(h*4/height))
                xx=x+round(math.cos(a)*h*.20)
                zz=z+round(math.sin(a)*h*.20)
                for dx in range(-radius2,radius2+1):
                    for dz in range(-radius2,radius2+1):
                        if dx*dx+dz*dz<=radius2*radius2:
                            c[xx+dx,floor+9+h,zz+dz]=block("blue_ice" if (dx+dz+h)%5 else "packed_ice")
    # Wide open arch, ornamented gate flanks, bridge with a walkable rise from outer landing.
    for x in (-8,8):
        fill(c,x-2,x+2,floor,floor+18,radius-3,radius+2,column)
        fill(c,x-3,x+3,floor+16,floor+17,radius-4,radius+3,accent)
    for x in range(-8,9):
        arch=floor+10+int(7*math.sqrt(max(0,1-(x/8)**2)))
        fill(c,x,x,arch,arch+2,radius-2,radius+2,column)
    for z in range(radius-45,radius+44):
        y=floor-max(0,int((z-radius)*floor/43))
        for x in range(-5,6):
            c[x,y,z]=block(paving if abs(x)<5 else column)
            if z>=radius:
                c[x,max(0,y-1),z]=block(wall)
        for x in (-6,6):
            c[x,y,z]=block(column)
            c[x,y+1,z]=block("quartz_slab",type="bottom")
            if z%8==0:
                c[x,y+2,z]=block("sea_lantern")
    return c


def celestial_armory():
    c={}
    shell(c,-10,10,-8,8,6,"stone_bricks","polished_andesite","red_stained_glass",0)
    for x in (-8,-4,4,8):
        c[x,1,5]=block("anvil" if x<0 else "smithing_table")
        c[x,2,7]=block("lantern")
    c[7,1,0]=block("chest")
    return c


def glacial_stands():
    c={}
    # Crescent-shaped spectator tiers of packed ice and quartz with lantern-lined approaches.
    for x in range(-32,33):
        for z in range(-18,19):
            r=math.hypot(x,z+12)
            if 16<=r<=34 and z>=-6:
                y=int((r-16)//3)
                fill(c,x,x,0,y,z,z,"packed_ice")
                c[x,y+1,z]=block("smooth_quartz_slab",type="bottom")
                if r>32 and (x+z)%6==0:
                    c[x,y+2,z]=block("sea_lantern")
    for x,z in ((-28,6),(28,6),(-24,11),(24,11)):
        for y in range(1,14):
            c[x,y,z]=block("blue_ice" if y%3 else "quartz_block")
        c[x,14,z]=block("sea_lantern")
    fill(c,-4,4,0,0,-18,4,"quartz_bricks")
    for z in range(-17,4,4):
        c[-4,1,z]=block("sea_lantern")
        c[4,1,z]=block("sea_lantern")
    c[0,1,-17]=block("chest")
    return c


def glacial_refuge():
    c={}
    shell(c,-12,12,-9,9,7,"snow_block","spruce_planks","blue_stained_glass",0)
    for x in range(-12,13):
        for z in range(-9,10):
            c[x,8+(12-abs(x))//3,z]=block("packed_ice")
    for x in (-8,-4,4,8):
        c[x,1,6]=block("barrel",facing="up")
        c[x,2,8]=block("sea_lantern")
    c[0,1,6]=block("crafting_table")
    c[5,1,2]=block("chest")
    return c


def rainbow_end():
    c={}
    # Steeply descending luminous endpoint of a broad eight-block-high ribbon.
    colours=("red","orange","yellow","lime","cyan","blue","purple")
    for z in range(-62,13):
        t=(12-z)/74
        y=int(65*math.sqrt(t))
        for i,col in enumerate(colours):
            cx=(i-3)*4+int(10*math.sin(t*math.pi/2))
            for dx in range(-2,2):
                for depth in range(3):
                    c[cx+dx,y+depth,z]=block(col+"_stained_glass" if depth else col+"_concrete")
    # Preserve turf among the flowers. Huge chest sculpture with open raised lid beside the rainbow.
    for x in range(-30,20):
        for z in range(4,34):
            if math.hypot((x+5)*.9,z-19)<23:
                c[x,0,z]=block("grass_block" if (x+z)%5 else "moss_block")
                if (x*11+z*7)%17==0:
                    c[x,1,z]=block(("poppy","dandelion","allium","azure_bluet")[(x+z)%4])
    cx=-16; cz=24
    for x in range(cx-9,cx+10):
        for z in range(cz-6,cz+7):
            c[x,1,z]=block("dark_oak_planks")
            for y in range(2,9):
                if x in (cx-9,cx+9) or z in (cz-6,cz+6):
                    if y in (2,8) or abs(x-cx)>7 or abs(z-cz)>4:
                        c[x,y,z]=block("stripped_dark_oak_log",axis="x" if z in (cz-6,cz+6) else "z")
                    else:c[x,y,z]=block("spruce_planks")
            if abs(x-cx)<8 and abs(z-cz)<5:
                y=4+int((math.sin(x*.82)+math.cos(z*.64)+2)*.7)
                fill(c,x,x,2,y,z,z,"gold_block")
                if (x*3+z)%9==0:c[x,y+1,z]=block("diamond_block" if (x+z)%2 else "emerald_block")
    for x in range(cx-9,cx+10):
        for z in range(cz+5,cz+13):
            y=8+int((z-(cz+5))*1.2)
            for dy in (0,1):
                c[x,y+dy,z]=block("stripped_dark_oak_log",axis="z") if abs(x-cx)>=8 else block("dark_oak_planks")
    fill(c,cx-1,cx+1,4,6,cz-7,cz-7,"gold_block")
    for x,z in ((-21,14),(-13,13),(-7,17)):
        c[x,1,z]=block("chest",facing="north")
        c[x+1,1,z]=block("raw_gold_block")
    for x,z in ((-26,7),(15,9),(-25,28),(14,29)):
        c[x,1,z]=block("amethyst_block")
        c[x,2,z]=block("amethyst_cluster",facing="up")
    return c


def rainbow_grove():
    c={}
    # A compact natural grove with flowers, crystals and a mineable emerald seam.
    for x in range(-13,14):
        for z in range(-13,14):
            r=math.hypot(x,z)
            if r<13:
                c[x,0,z]=block("grass_block" if (x+z)%3 else "moss_block")
                if (x*3+z*7)%13==0:c[x,1,z]=block(("allium","poppy","cornflower","dandelion")[(x+z)%4])
    for x,z,leaf in ((-8,-5,"oak_leaves"),(7,3,"azalea_leaves"),(-2,8,"flowering_azalea_leaves")):
        fill(c,x,x,1,8,z,z,"oak_log")
        ellipsoid(c,(x,8,z),(4,3,4),leaf)
    for x,z in ((0,0),(-1,2),(3,-2)):
        c[x,1,z]=block("emerald_ore")
        c[x+1,1,z]=block("amethyst_block")
    c[4,1,0]=block("chest")
    return c


def vanilla_registry():
    with zipfile.ZipFile(VANILLA) as jar:
        return {f"minecraft:{m.group(1)}" for path in jar.namelist()
                if (m := re.fullmatch(r"assets/minecraft/blockstates/(.+)\.json",path))}


def sanitize(cells, valid):
    safe={}
    for pos,state in cells.items():
        name,props=state
        if name in shared.PRESERVE_OPTIONAL_MOD_BLOCKS or name in valid:
            safe[pos]=state
        elif name.endswith("_shelf"):
            safe[pos]=block("bookshelf")
        elif name.startswith("minecraft:pale_"):
            safe[pos]=block("birch_planks")
        else:
            safe[pos]=block("smooth_quartz")
    return safe


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--out",type=Path,default=OUT)
    parser.add_argument("--mods",type=Path,default=MODS)
    args=parser.parse_args()
    shared.MODS=args.mods
    valid=vanilla_registry()
    root=Compound()
    sources={
        "mb_celestial_arena":("SkyArena","data/skyarena/structure/sky_arena.nbt"),
        "mb_ice_arena":("SkyArena","data/skyarena/structure/ice_arena.nbt"),
    }
    for name,(jar,path) in sources.items():
        with zipfile.ZipFile(shared.find_jar(jar)) as archive:
            raw=archive.read(path)
            if name=="mb_ice_arena":
                _,cells=shared.read_blocks_from_nbt(raw)
            else:
                cells=enclosed_arena(raw)
        root[name]=shared.pack_model(sanitize(cells,valid))
    for name,func in {
        "mb_lunar_lab":lunar_lab,
        "mb_lunar_corridor":lunar_corridor,
        "mb_whale_sanctuary":whale_sanctuary,"mb_whale_lookout":whale_lookout,
        "mb_whale_north":lambda:blue_whale(125,22,18,39,6),
        "mb_whale_south":lambda:blue_whale(104,19,15,35,-5),
        "mb_whale_young":lambda:blue_whale(79,13,11,25,3),
        "mb_cloud_dock":cloud_dock,
        "mb_white_temple":thunder_temple,"mb_glacial_stands":glacial_stands,"mb_celestial_armory":celestial_armory,
        "mb_glacial_refuge":glacial_refuge,"mb_rainbow_end":rainbow_end,
        "mb_rainbow_grove":rainbow_grove,
    }.items():
        root[name]=shared.pack_model(sanitize(func(),valid))
    args.out.parent.mkdir(parents=True,exist_ok=True)
    nbtlib.File(root,gzipped=True).save(args.out)
    for name,model in root.items():
        print(name,list(model["size"]),len(model["pos"]))
    print(f"Saved {len(root)} models to {args.out}")


if __name__=="__main__":
    main()
