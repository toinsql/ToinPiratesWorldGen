"""Build the author's six-view Baratiê as a private, verified Salmoura model."""
import argparse
from collections import Counter, deque
from math import ceil, floor as cell_at, hypot, sqrt
from pathlib import Path

import nbtlib as nb

X, Z, BOTTOM, TOP = 44, 70, -8, 49
OAK, BEAM, RED = "oak_planks", "stripped_spruce_log", "crimson_planks"
WHITE, GOLD, TEAL = "smooth_quartz", "yellow_terracotta", "waxed_oxidized_cut_copper"
RAIL = "dark_oak_fence"
BLOCKS = {}


def put(x,y,z,name,**props):
    p = x,y,z
    if name is None:
        BLOCKS.pop(p,None)
    else:
        assert abs(x)<=X and abs(z)<=Z and BOTTOM<=y<=TOP, p
        BLOCKS[p] = name,tuple(sorted(props.items()))


def box(x1,x2,y1,y2,z1,z2,name,**props):
    for x in range(x1,x2+1):
        for y in range(y1,y2+1):
            for z in range(z1,z2+1):
                put(x,y,z,name,**props)


def ellipse(z,rx,rz,center=0):
    return int(rx * sqrt(max(0,1-((z-center)/rz)**2)))


def vessel():
    # Rounded keel and ribs. The top is a complete floor; the ballast below is sealed.
    for y in range(-8,5):
        scale = min(1,max(.38,.45+(y+8)*.055))
        for z in range(-51,52):
            width=ellipse(z,37*scale,56)
            for x in range(-width,width+1):
                if y in (-8,4) or abs(x)>=width-1 or abs(z)==51:
                    rib = abs(z)%7==0 and y<3
                    put(x,y,z, OAK if y==4 else BEAM if rib else WHITE if y==3 else RED)
                elif y==0 and abs(x)<width-1 and abs(x)<=15 and -32<=z<=34:
                    put(x,y,z,OAK)
                if y==4 and abs(x)==width and (x<0 or abs(z)>4) and abs(z)>24:
                    put(x,5,z,RAIL)
        if y in (1,2):
            for z in range(-42,43,7):
                width=ellipse(z,37*scale,56)
                for side in (-1,1):
                    put(side*(width+1),y,z,"lantern" if y==1 else BEAM)
    # A side landing for fishing. The bridge rises one block per tread to the promenade.
    box(36,44,0,0,-4,4,OAK)
    for x in range(37,43):
        y=min(4,max(0,42-x))
        box(x,x,min(0,y),y,-2,2,OAK)
        for z in (-3,3):
            put(x,y+1,z,RAIL)
    for x in (38,43):
        for z in (-4,4):
            box(x,x,-2,1,z,z,BEAM)
            put(x,2,z,"lantern")
    for x in range(41,44):
        put(x,1,-4,RAIL)
        put(x,1,4,RAIL)
    for side in (-1,1):
        for z0 in (-32,-24,-16,-8,8,16,24,32):
            for dz in range(-2,3):
                for dy in range(-1,2):
                    r=hypot(dz,dy)
                    if r>2.15:
                        continue
                    y=2+dy
                    scale=min(1,max(.38,.45+(y+8)*.055))
                    x=side*ellipse(z0+dz,37*scale,56)
                    put(x,y,z0+dz,GOLD if r>=1.4 else "brown_stained_glass")
    # Approach through the mouth. The gold lip frames the opening at the waterline.
    for z in range(-64,-43):
        t=(z+64)/21
        half=int(11+5*sin_half(t))
        peak=int(11+4*sin_half(t))
        floor=min(4,max(0,z+57))
        for x in range(-half,half+1):
            h=int(peak*sqrt(max(0,1-(x/(half+1))**2)))
            put(x,floor,z,RED if abs(x)<half-1 else GOLD if z<=-63 else WHITE)
            for y in range(floor+1,h+1):
                adjacent=int(peak*sqrt(max(0,1-((abs(x)+1)/(half+1))**2)))
                rim=abs(x)>=half-1 or y>=min(h-1,adjacent+1)
                if rim:
                    color=GOLD if z<=-63 and (y==h or abs(x)>=half-1) else "orange_terracotta" if z in (-49,-48) else WHITE
                    put(x,y,z,color)
                elif abs(x)<=7 and floor+1<=y<=floor+4:
                    put(x,y,z,None)
        if z in (-61,-56,-51):
            for x in (-5,5):
                put(x,floor+1,z,"lantern")
    # Inlaid eyes on both cheeks with a gold bezel and white glint.
    for z in range(-59,-48):
        for y in range(7,15):
            r=hypot((z+54)/1.15,y-11)
            if r>4.2:
                continue
            side_x=max((abs(x) for x in range(-17,18) if (x,y,z) in BLOCKS),default=-1)
            if side_x<0:
                continue
            for side in (-1,1):
                shade=GOLD if r>3.2 else WHITE if r>2.1 or (y==12 and z==-55) else "black_concrete"
                put(side*(side_x+1),y,z,shade)
    # A red peduncle carries the two gold-edged white tail lobes.
    for z in range(49,71):
        t=(z-49)/21
        spread=int(3+18*t)
        notch=max(0,int((t-.30)*13))
        for x in range(-spread,spread+1):
            if abs(x)<notch:
                continue
            fraction=abs(x)/max(1,spread)
            rise=3+int((3+10*t)*fraction**1.35*t)
            lo=rise-2
            hi=rise+1
            for y in range(lo,hi+1):
                edge=abs(x)>=spread-1 or notch>0 and abs(x)==notch or z==70
                shade=RED if z<54 else GOLD if edge and y>=rise else WHITE
                put(x,y,z,shade)


def sin_half(t):
    return sqrt(max(0,t*(2-t)))


def lantern(x,y,z):
    put(x,y,z,"lantern")


def table(x,y,z):
    for dx in (-1,1):
        for dz in (-1,1):
            put(x+dx,y,z+dz,BEAM)
    box(x-1,x+1,y+1,y+1,z-1,z+1,"white_wool")
    lantern(x,y+2,z)
    for side in (-1,1):
        put(x+2*side,y,z,"spruce_planks")
        put(x+2*side,y+1,z,"red_carpet")
        put(x+3*side,y+1,z,"spruce_trapdoor",
            facing="east" if side>0 else "west",open="true")


FONT = [
    ("110","101","110","101","110"), ("010","101","111","101","101"),
    ("110","101","110","101","101"), ("010","101","111","101","101"),
    ("111","010","010","010","010"), ("111","010","010","010","111"),
    ("111","100","110","100","111"),
]


def nameplate(y,z):
    box(-15,15,y-1,y+5,z,z,WHITE)
    for x in (-7,7):
        box(x,x,y-1,y,z,z+9,BEAM)
    for letter, rows in enumerate(FONT):
        for j,row in enumerate(rows):
            for i,bit in enumerate(row):
                if bit=="1":
                    put(13-letter*4-i,y+4-j,z,"dark_prismarine")


def flank_sign(y):
    for side in (-1,1):
        box(side*21,side*21,y-1,y+5,-15,15,WHITE)
        for z in (-11,11):
            a,b=sorted((side*17,side*20))
            box(a,b,y-1,y,z,z,BEAM)
        for letter,rows in enumerate(FONT):
            for j,row in enumerate(rows):
                for i,bit in enumerate(row):
                    if bit=="1":
                        put(side*21,y+4-j,side*(13-letter*4-i),"dark_prismarine")


def restaurant():
    # The tall, glazed lower room and the smaller gallery follow two oval footprints.
    for y in range(5,27):
        upper=y>=19
        rx,rz=(20,19) if upper else (28,30)
        for z in range(-rz,rz+1):
            width=ellipse(z,rx,rz)
            for x in range(-width,width+1):
                if abs(x)<width-1 and abs(z)<rz-1:
                    if y in (18,26):
                        put(x,y,z,OAK if y==18 else WHITE)
                    continue
                if y in (5,11,18,19,26):
                    color=WHITE
                elif (abs(z)%7 in (2,3,4) or abs(x)%7 in (2,3,4)) and y%7 in (0,1,2):
                    color="yellow_stained_glass" if abs(z)%7 in (2,4) else "glass"
                else:
                    color=TEAL if abs(z)%7 else BEAM
                put(x,y,z,color)
    # Twin entrance and service portals plus the side canopy and red runner.
    for z in range(-30,27):
        put(0,5,z,"red_carpet")
    for z in range(-35,-23):
        box(-3,3,5,9,z,z,None)
    for x in range(18,35):
        box(x,x,5,8,-2,2,None)
        for z in range(-3,4):
            put(x,9,z,"red_wool" if (z+3)%3!=1 else "white_wool")
    for x in (-4,4):
        for z in (-27,21):
            box(x,x,5,9,z,z,BEAM)
            lantern(x,8,z-1)
    # Present the glazed wings to the boat, behind the flared white fish cheeks.
    for x in range(-29,30):
        z=-34+int(13*(abs(x)/29)**2)
        arch=min(abs(x-window) for window in (-25,-18,-11,11,18,25))
        for y in range(5,16):
            if abs(x)<=4 and y<=9:
                continue
            if arch<=2 and 7<=y<=12-arch:
                material="glass" if arch<2 else GOLD
            elif y in (5,15):
                material=WHITE
            else:
                material=BEAM if x%7==0 else TEAL
            put(x,y,z,material)
        if x%7==0 and abs(x)>4:
            put(x,10,z-1,BEAM)
            put(x,9,z-1,"lantern",hanging="true")
    nameplate(19,-35)
    flank_sign(12)
    # Banquet tables along the runner, bar, ribs overhead and life rings.
    for x in (-9,9):
        for z in (-17,-8,1,10):
            table(x,5,z)
    for x in (-16,16):
        for z in (-14,-6,2):
            table(x,5,z)
    box(-21,-19,5,5,-11,6,BEAM)
    for z in range(-11,7,3):
        put(-19,6,z,"lantern")
        put(-21,6,z,BEAM)
        put(-21,7,z,"barrel")
    for z in (-17,-8,2,11):
        box(-17,17,17,17,z,z,BEAM)
        box(0,0,14,16,z,z,"chain",axis="y")
        for x in (-2,0,2):
            put(x,13,z,"lantern",hanging="true")
    for z in (-20,-11,0,9):
        for x in (-12,12):
            put(x,15,z,"chain",axis="y")
            put(x,14,z,"lantern",hanging="true")
    for z in (-15,-1,13):
        for side in (-1,1):
            x=side*(ellipse(z,28,30)-2)
            for dy in (6,7,8):
                put(x,dy,z,"white_wool" if dy==7 else "red_wool")
            put(x-side,7,z,"blue_wall_banner",facing="west" if side>0 else "east")
    # The large central chandelier hangs from a rimmed beam, with a lower tier.
    box(-3,3,17,17,-7,-1,BEAM)
    box(0,0,14,16,-4,-4,"chain",axis="y")
    for x in range(-4,5):
        for z in range(-8,1):
            radius=hypot(x,z+4)
            if 2.7<radius<=4.25 or x==0 or z==-4:
                put(x,13,z,BEAM if x==0 or z==-4 else GOLD)
            if 2.8<radius<=4.2 and (x==0 or z==-4 or abs(x)==3 and abs(z+4)==2):
                put(x,12,z,"lantern",hanging="true")
    box(-2,2,12,12,-4,-4,GOLD)
    for x in (-2,0,2):
        put(x,11,-4,"lantern",hanging="true")
    # Both stair runs climb to a U-shaped mezzanine around the double-height hall.
    for z in range(-17,17):
        for x in (*range(-16,-12),*range(13,17)):
            put(x,11,z,OAK)
            if abs(x)==13:
                put(x,12,z,RAIL)
    box(-16,16,11,11,15,18,OAK)
    for x in range(-12,13):
        put(x,12,15,RAIL)
    for side in (-1,1):
        for step in range(7):
            z=6+step
            box(side*11-1,side*11+1,5,5+step,z,z,OAK)
            for x in range(side*11-1,side*11+2):
                put(x,5+step,z,"spruce_stairs",facing="south")
        box(min(side*11,side*15),max(side*11,side*15),11,11,13,14,OAK)
        box(side*13,side*13,12,12,13,14,None)
        lantern(side*16,13,-12)
    # A rear stair climbs from the gallery to the open promenade above the salon.
    for x in (-10,10):
        box(min(x,2*x//3),max(x,2*x//3),11,11,13,15,OAK)
        box(x-1,x+1,11,11,13,15,OAK)
        box(x-1,x+1,12,13,14,15,None)
        for step in range(7):
            z=16+step
            for u in range(x-1,x+2):
                box(u,u,12,12+step,z,z,OAK)
                put(u,12+step,z,"spruce_stairs",facing="south")
                box(u,u,13+step,14+step,z,z,None)
        approach=7 if x>0 else -7
        box(min(x-1,approach),max(x+1,approach),18,18,23,24,OAK)
        box(approach,approach,18,18,20,24,OAK)
    box(-2,2,19,23,13,18,None)
    for z in range(-28,29):
        width=ellipse(z,28,30)
        if width<10:
            continue
        for side in (-1,1):
            put(side*width,19,z,RAIL)
    for x in (-1,1):
        a,b=sorted((15*x,21*x))
        box(a,b,19,22,-2,2,None)
    for z in range(-16,17,8):
        table(-15,19,z)
        table(15,19,z)
    # Chef's hat crowns the central roof, over the two smaller chimney stacks.
    for y in range(27,43):
        radius=6 if y<35 else 9 if y in (35,42) else 11 if y<41 else 10
        for x in range(-radius,radius+1):
            for z in range(-radius,radius+1):
                r=hypot(x,z)
                if r<=radius and (r>radius-1.4 or y in (27,35,36,42)):
                    put(x,y,z,"red_wool" if y in (29,30) else WHITE)
    # Crossed utensils on the cap above the promenade.
    for j in range(-3,4):
        put(j,33+j,-7,"black_concrete")
        put(-j,33+j,-7,"black_concrete")
    for x in (-10,10):
        box(x-1,x+1,26,33,9,11,"bricks")
        box(x-1,x+1,34,34,9,11,"deepslate_bricks")


def kitchen():
    # A glazed aft annex closes the food-preparation room around the working islands.
    for z in range(17,33):
        for x in range(-13,14):
            if abs(x)<13 and z<32:
                for y in range(5,11):
                    if BLOCKS.get((x,y,z),("",()))[0] in (TEAL,"glass","yellow_stained_glass"):
                        put(x,y,z,None)
            else:
                for y in range(5,12):
                    shade="glass" if y in (7,8) and (x+z)%5 in (1,2,3) else WHITE
                    put(x,y,z,shade)
            put(x,12,z,BEAM if x%5==0 else OAK)
    for x in (-7,0,7):
        put(x,11,26,"chain",axis="y")
        put(x,10,26,"lantern",hanging="true")
    for z in range(13,31):
        width=ellipse(z,25,52)
        for x in range(-14,15):
            if abs(x)>width-2:
                continue
            put(x,4,z,"polished_diorite" if (x+z)%2 else "polished_andesite")
    # A wide serving opening sits between two solid dividers.
    for x in range(-15,16):
        for y in range(5,12):
            if abs(x)>8 or y>8:
                put(x,y,15,WHITE)
    box(-7,7,5,5,16,16,BEAM)
    box(-7,7,5,5,20,21,WHITE)
    put(0,5,19,"fletching_table")
    for x in (-10,-7,-4,4,7,10):
        put(x,5,25,"smoker",facing="north")
        put(x,6,25,"polished_granite_slab")
        put(x,9,25,"lantern",hanging="true")
        put(x,5,28,"barrel")
    for side in (-1,1):
        center=side*7
        box(center-4,center+4,10,10,24,27,"polished_andesite")
        box(center-3,center+3,11,11,25,26,"polished_deepslate")
        for x in range(center-4,center+5):
            put(x,10,23,"deepslate_tile_stairs",facing="south")
            put(x,10,28,"deepslate_tile_stairs",facing="north")
        box(center-2,center+2,10,11,25,26,"deepslate_bricks")
        box(center-1,center+1,12,15,25,25,"polished_deepslate")
    for x in (-4,-2,2,4):
        put(x,11,20,"chain",axis="y")
        put(x,10,20,"copper_grate")
        put(x,6,21,"decorated_pot" if abs(x)==4 else "cake")
    for x in (-11,11):
        put(x,5,21,"cauldron")
        put(x,5,22,"barrel")
        put(x,6,22,"flower_pot")
    for x in (-5,5):
        put(x,5,26,"campfire",lit="true",facing="south")
        put(x,5,27,"barrel")
        put(x,6,27,"copper_trapdoor",half="top")
    for z in (20,22,25,28):
        put(2,5,z,"barrel")
        put(2,6,z,"decorated_pot" if z%2 else "cake")
        put(-12,7,z,"spruce_slab",type="top")
        put(-12,8,z,"flower_pot")
        put(-12,9,z,"chain",axis="y")
    for x in (-13,13):
        box(x,x,5,6,19,26,"barrel")
        put(x,5,18,"water_cauldron",level="3")
    for x in (-8,8):
        put(x,5,19,"crafting_table")
        lantern(x,6,20)


def stern_gallery():
    box(-2,2,12,12,15,15,None)
    box(-2,2,13,15,29,30,None)
    for z in range(17,33):
        for x in (-13,13):
            put(x,13,z,"warped_fence")
            if z%5==0:
                put(x,13,z,BEAM)
                lantern(x,14,z)
    for x in range(-13,14):
        put(x,13,32,WHITE if x%5==0 else "warped_fence")
    for z in range(20,49,6):
        for side in (-1,1):
            for y in range(-4,5):
                scale=min(1,max(.38,.45+(y+8)*.055))
                x=side*(ellipse(z,37*scale,56)+1)
                put(x,y,z,BEAM)
            x=side*ellipse(z,37,56)
            put(x,5,z,RAIL)
            if z<=44:
                lantern(x-2*side,5,z)


def bed(x,y,z,color):
    put(x,y,z,color+"_bed",facing="south",part="foot")
    put(x,y,z+1,color+"_bed",facing="south",part="head")


def cabins():
    # Service deck below the promenade. The central passage stays open throughout.
    for z in range(-33,34):
        box(-15,15,0,0,z,z,OAK)
        put(0,1,z,"red_carpet")
        for x in (-15,15):
            box(x,x,1,3,z,z,TEAL)
        if z%7==0:
            put(2,3,z,"lantern",hanging="true")
    labels = [(-30,-22,"red"),(-20,-10,"blue"),(-8,2,"blue"),(4,12,"storage"),
              (14,22,"laundry"),(24,32,"service")]
    for a,b,role in labels:
        for side in (-1,1):
            lo,hi=(4,14) if side>0 else (-14,-4)
            for end in (a,b):
                box(lo,hi,1,3,end,end,BEAM)
            inner=4*side
            for z in range(a+1,b):
                if abs(z-(a+b)//2)>1:
                    box(inner,inner,1,3,z,z,TEAL)
            entrance=(a+b)//2
            for zz in (entrance-2,entrance+2):
                box(inner,inner,1,3,zz,zz,BEAM)
                put(inner-side,3,zz,"lantern",hanging="true")
            put(inner,3,entrance,"white_wool" if role=="blue" else "red_wool")
            put(inner-side,2,entrance-2,"blue_wall_banner" if role=="blue" else "red_wall_banner",
                facing="west" if side>0 else "east")
            if role in ("red","blue"):
                for x in (lo+2,hi-2):
                    bed(x,1,b-3,role)
                    if a==-20:
                        box(x,x,2,2,b-3,b-2,"spruce_slab",type="top")
                        facing="east" if x==hi-2 else "west"
                        step_x=x+(-1 if x==hi-2 else 1)
                        post_x=x+(-2 if x==hi-2 else 2)
                        box(post_x,post_x,1,3,b-3,b-3,BEAM)
                        box(step_x,step_x,1,3,b-3,b-3,"ladder",facing=facing)
                        bed(x,3,b-3,"blue")
                put(lo+1,1,a+2,"chest",facing="south")
                put(hi-1,1,a+2,"bookshelf")
            else:
                name={"storage":"barrel","laundry":"water_cauldron","service":"stonecutter"}[role]
                for z in range(a+2,b-1,2):
                    props={"level":"3"} if role=="laundry" else {}
                    put(lo+1,1,z,name,**props)
                    put(hi-1,1,z,"barrel")
                    if role=="laundry":
                        put(lo+1,3,z,"white_wool")
    # Stair aperture with clearance in both directions and a dry route to service rooms.
    for step in range(5):
        z=-35-step
        for x in (-6,-5,-4):
            box(x,x,-1,step,z,z,OAK)
            for y in range(step+1,max(5,step+3)):
                put(x,y,z,None)
    box(-6,2,0,0,-35,-32,OAK)
    put(12,1,9,"chest",facing="west")


def rigging():
    # Two lateral mast stations frame the nameplate from the bow and remain
    # separated in profile. Both sit on their own deck beams.
    for mast,z in ((-22,-25),(23,25)):
        box(mast-1,mast+1,5,45,z-1,z+1,BEAM)
        for y in (17,32,43):
            box(mast-3,mast+3,y,y,z-3,z+3,GOLD)
            for x in (mast-3,mast+3):
                lantern(x,y+1,z)
        for y in (24,38):
            box(mast-14,mast+14,y,y,z,z,BEAM,axis="x")
            for x in range(-12,13):
                drop=3+int((12-abs(x))*.20)
                for h in range(1,drop+1):
                    put(mast+x,y-h,z+min(2,h//2),"white_wool" if (x//3)%3 else "red_wool")
            lantern(mast-14,y-1,z)
            lantern(mast+14,y-1,z)
        for n in range(13):
            y=38-n
            for side in (-1,1):
                put(mast+n*side,y,z,"chain",axis="y")
                if n<12:
                    put(mast+n*side,y-1,z,"chain",axis="y")
        box(mast,mast,46,49,z,z,BEAM)
        flag_a,flag_b=sorted((mast,mast+(5 if mast<0 else -5)))
        box(flag_a,flag_b,46,48,z,z,"black_wool")
        put(mast+(3 if mast<0 else -3),47,z,"white_wool")
    for z in (-42,39):
        for x in (-11,11):
            table(x,5,z)


def reachable(start):
    # Height changes by one block per move. Furnishings count as obstacles.
    walk_through={"red_carpet"}
    def passable(p):
        return p not in BLOCKS or BLOCKS[p][0] in walk_through
    def walk(p):
        x,y,z=p
        floor=BLOCKS.get((x,y-1,z),("",()))[0]
        return y>=1 and floor not in ("","red_carpet","lantern","chain","dark_oak_fence") and passable(p) and passable((x,y+1,z))
    if not walk(start):
        raise ValueError(f"Blocked mouth entrance {start}")
    points=deque([start])
    seen={start}
    while points:
        x,y,z=points.popleft()
        for dx,dz in ((1,0),(-1,0),(0,1),(0,-1)):
            for dy in (0,1,-1):
                p=x+dx,y+dy,z+dz
                if p not in seen and walk(p):
                    seen.add(p)
                    points.append(p)
    return seen


def trim_detached_decoration():
    pending=set(BLOCKS)
    start=(0,4,-40)
    assert start in pending
    queue=deque([start])
    pending.remove(start)
    while queue:
        x,y,z=queue.popleft()
        for next_pos in ((x+1,y,z),(x-1,y,z),(x,y+1,z),(x,y-1,z),(x,y,z+1),(x,y,z-1)):
            if next_pos in pending:
                pending.remove(next_pos)
                queue.append(next_pos)
    trim={"lantern","yellow_terracotta","dark_oak_fence","chain","black_concrete"}
    structural=[(p,BLOCKS[p][0]) for p in pending if BLOCKS[p][0] not in trim]
    if structural:
        raise ValueError(f"Detached structural blocks: {structural[:10]}")
    for p in pending:
        BLOCKS.pop(p)


def verify_bow_view():
    lettering=[p for p,state in BLOCKS.items() if p[2]==-35 and state[0]=="dark_prismarine"]
    assert len(lettering)==66
    for eye in ((0,3,-116),(-52,17,-103)):
        blocked=[]
        for x,y,z in lettering:
            target=x+.5,y+.5,z-.01
            ray=tuple(a-b for a,b in zip(target,eye))
            samples=ceil(max(map(abs,ray))*5)
            for i in range(samples):
                point=tuple(cell_at(origin+delta*i/samples) for origin,delta in zip(eye,ray))
                if point in BLOCKS:
                    blocked.append((x,y,z))
                    break
        if blocked:
            raise ValueError(f"Bow sign is obscured from {eye}: {blocked[:8]}")
    for x,z in ((-22,-25),(23,25)):
        assert all((x,y,z) in BLOCKS for y in range(5,46)), (x,z)
    print("All 66 front lettering blocks visible from both bow views")


def validate():
    start=(0,1,-63)
    seen=reachable(start)
    targets={
        "pontao": (44,1,0), "salao": (0,5,-16), "cozinha": (0,5,18),
        "mezanino": (15,12,3), "galeria de popa": (0,13,31), "galeria superior": (0,19,0), "mirante": (23,19,2), "corredor": (0,1,3),
        "aposentos": (8,1,-26), "tripulacao": (8,1,-15), "hospedes": (8,1,-3),
        "despensa": (8,1,8), "lavanderia": (8,1,18), "servico": (8,1,28),
    }
    missing={name:pos for name,pos in targets.items() if pos not in seen}
    if missing:
        raise ValueError(f"Unreachable rooms: {missing}")
    assert BLOCKS[(0,5,19)][0]=="fletching_table"
    assert (11,1,9) in seen and BLOCKS[(12,1,9)][0]=="chest"
    for point in ((2,5,23), (-4,5,-21)):
        assert point in seen and point not in BLOCKS
    print("Verified walking access to", ", ".join(targets))
    return Counter(state[0] for state in BLOCKS.values())


def export(destination):
    # Output only solid/authored cells, with no native sea or external air mask.
    palette, ids, cells, states=[],{},[],[]
    for (x,y,z), state in sorted(BLOCKS.items(), key=lambda entry:(entry[0][2],entry[0][1],entry[0][0])):
        if state not in ids:
            ids[state]=len(palette)
            name,props=state
            tag=nb.Compound({"Name":nb.String("minecraft:"+name)})
            if props:
                tag["Properties"]=nb.Compound({key:nb.String(value) for key,value in props})
            palette.append(tag)
        w,l=2*X+1,2*Z+1
        cells.append(x+X+w*(z+Z+l*(y-BOTTOM)))
        states.append(ids[state])
    data=nb.File({"baratie":nb.Compound({
        "size":nb.IntArray([2*X+1,TOP-BOTTOM+1,2*Z+1]),"palette":nb.List[nb.Compound](palette),
        "pos":nb.IntArray(cells),"states":nb.IntArray(states),
    })})
    destination.parent.mkdir(parents=True,exist_ok=True)
    temp=destination.with_suffix(".tmp")
    data.save(temp,gzipped=True)
    temp.replace(destination)
    print(f"{len(cells)} blocks, {len(palette)} states")


if __name__=="__main__":
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("destination",type=Path)
    args=parser.parse_args()
    vessel()
    restaurant()
    kitchen()
    stern_gallery()
    cabins()
    rigging()
    trim_detached_decoration()
    validate()
    verify_bow_view()
    export(args.destination)
