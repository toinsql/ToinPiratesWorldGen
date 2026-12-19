"""Six voxel studies of the author's two clover sheets, 18 December 2026."""
from math import cos, sin, pi, hypot, ceil
from random import Random

import numpy as np
from smp_kingdom import packed, state


# Stem centre lines (x, y, z), crown radius, inclination and stem thickness.
FORMS = {
    "standard": ([(0,0,0),(0,6,0),(1,11,0)], 11, 4, 1.5),
    "bent": ([(0,0,0),(0,3,0),(2,6,0),(6,10,1),(6,13,1)], 9, 4, 1.2),
    "bush": ([(0,0,0),(0,4,0)], 8, 2, 1.1),
    "giant": ([(0,0,0),(0,4,0),(1,9,0),(0,16,0)], 15, 6, 2.4),
    "spiral": ([(0,0,0),(-2,4,1),(3,9,2),(4,12,-1),(1,15,-3),
                (-4,18,-2),(-4,21,1),(0,24,2),(3,26,1)], 12, 5, 1.45),
    "hat": ([(0,0,0),(-1,4,0),(0,10,0)], 15, 1, 2.1),
}
BRANCHES = {
    "bent": [((2,6,0),(-6,8,0),4)],
    "spiral": [((-1,5,1),(-9,8,2),5), ((4,12,-1),(10,15,-2),4),
               ((-4,18,-2),(-10,21,-3),4)],
    "hat": [((-1,4,0),(-7,5,2),4)],
}


def models():
    return {"clover_"+name: build(name, *spec) for name,spec in FORMS.items()}


def build(name, spine, radius, rise, girth):
    rng = Random("salmoura/"+name)
    cells = {}
    palette = []
    ids = {}

    def block(key, **props):
        token = (key, tuple(props.items()))
        if token not in ids:
            ids[token] = len(palette)
            palette.append(state(key, props))
        return ids[token]

    bark = block("oak_wood")
    dark = block("dark_oak_wood")
    moss = block("moss_block")
    leaves = block("azalea_leaves")
    bloom = block("flowering_azalea_leaves")
    shade = block("oak_leaves")
    lit = name in ("giant","spiral","hat")
    spiral = name == "spiral"

    def limb(start, end, r1, r2):
        length = max(abs(a-b) for a,b in zip(start,end))
        for step in range(2*length+1):
            t = step/(2*length)
            x,y,z = [a+t*(b-a) for a,b in zip(start,end)]
            r = r1+t*(r2-r1)
            for u in range(round(x)-ceil(r),round(x)+ceil(r)+1):
                for v in range(round(z)-ceil(r),round(z)+ceil(r)+1):
                    if hypot(u-x,v-z) <= r:
                        cells[u,round(y),v] = dark if rng.random()<.19 else bark

    for a,b in zip(spine,spine[1:]):
        limb(a,b,girth,girth)
    for j in range(6):
        angle = pi*j/3+.24
        length = round(girth*2.2+rng.random())
        limb((0,round(girth*1.8),0),(round(length*cos(angle)),0,round(length*sin(angle))),girth*.72,.8)
    for x,y,z in list(cells):
        if y<3 and (x,y+1,z) not in cells and rng.random()<.62:
            cells[x,y,z] = moss

    crowns = []
    def crown(center, r, tilt, yaw, minor=False):
        cx,cy,cz = center
        # Two rounded lobes per leaflet, with a cleft at its outer end.
        profile = (.07,.09,.14,.20,.26,.34,.42,.50,.56,.58,.55,.48,.32)
        surface = {}
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                for j in range(4):
                    a = yaw+j*pi/2
                    d = (x*cos(a)+z*sin(a))/r
                    side = abs(z*cos(a)-x*sin(a))/r
                    if not 0<=d<=1:
                        continue
                    i = min(11,int(d*12))
                    width = profile[i]+(profile[i+1]-profile[i])*(d*12-i)
                    if side>width or d>.77+min(.23,side*.86):
                        continue
                    # A dipped midrib and raised margins keep the four blades
                    # legible at deck height, including on the broad shade tree.
                    fold = side*(1.1 if name=="hat" else r*.31)
                    h = cy+round(d*tilt*(1.0,.56,.18,.72)[j]+fold
                                 -d**5*(.5 if minor else 1.25))
                    surface[cx+x,cz+z] = (h,j,d,side)
                    break
        crowns.append((center,r,tilt,yaw,minor,surface))
        for (x,z),(h,j,d,side) in surface.items():
            thickness = 2 if minor or r<10 else 3
            for n in range(thickness):
                cells[x,h-n,z] = shade if n==thickness-1 else leaves
            if side<.052 and d<.79:
                cells[x,h,z] = moss
            elif not minor and .48<d<.91 and rng.random()<.045:
                if name in ("standard","giant","hat","bush"):
                    cells[x,h,z] = moss
                    cells[x,h+1,z] = block("oxeye_daisy")
                else:
                    cells[x,h,z] = bloom
        for j in range(4):
            a = yaw+j*pi/2
            if not minor and r>=10:
                limb((cx,cy-4,cz),(cx+round(r*.51*cos(a)),cy-2,cz+round(r*.51*sin(a))),1.25,.88)
            for sign in (-1,1):
                edge = [(x,z) for (x,z),(h,k,d,s) in surface.items()
                        if k==j and d>.55 and sign*((z-cz)*cos(a)-(x-cx)*sin(a))>0
                        and any((x+u,z+v) not in surface for u,v in ((1,0),(-1,0),(0,1),(0,-1)))]
                if not edge:
                    continue
                rng.shuffle(edge)
                for n,(x,z) in enumerate(edge[:1 if minor else 3]):
                    y = surface[x,z][0]
                    while (x,y,z) in cells:
                        y -= 1
                    lamp = lit and n==0 and (not minor or sign==1)
                    count = min(y-1, rng.randint(2,5) if lit or name=="bent" else rng.randint(1,2))
                    if count<1 or any((x,y-k,z) in cells for k in range(count)):
                        continue
                    for k in range(count):
                        last = k==count-1
                        if lamp:
                            value = block("soul_lantern" if spiral else "lantern",hanging="true") if last else block("chain")
                        else:
                            value = block("cave_vines",age="25") if last else block("cave_vines_plant")
                        cells[x,y-k,z] = value

    for a,b,r in BRANCHES.get(name,[]):
        limb(a,b,1.08,.82)
        crown(b,r,1,.31,True)
    crown(spine[-1],radius,rise,{"bent":.32,"spiral":.19,"giant":pi/4,"hat":.12}.get(name,0))
    cells = reshape_leaves(name, cells, crowns, shade, leaves, bloom, block("birch_leaves"))
    height = max(y for x,y,z in cells)+1
    grid = np.full((height,31,31),-1,dtype=int)
    for (x,y,z),value in cells.items():
        assert max(abs(x),abs(z))<=15 and y>=0,(name,x,y,z)
        grid[y,z+15,x+15] = value
    return packed(palette,grid)


def reshape_leaves(name, original, crowns, shade, leaves, bloom, rib):
    """Reshape each crown around the immutable attachments of the original tree."""
    # Keep the original RNG stream and every attachment, including the flowers
    # and the first link of each pendant. Only leaf blocks may be edited here.
    foliage = {shade, leaves, bloom}
    fixed = {p:v for p,v in original.items() if v not in foliage}
    cells = fixed.copy()
    for (cx,cy,cz),r,tilt,yaw,minor,surface in crowns:
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                for j in range(4):
                    a = yaw+j*pi/2
                    d = (x*cos(a)+z*sin(a))/r
                    s = abs(z*cos(a)-x*sin(a))/r
                    if d<0 or d>1.04:
                        continue
                    # Four narrow bases flare into eight round lobes. Preserve
                    # open sky between leaflets as well as the notch in each tip.
                    lobe = ((d-.728)/.304)**2 + ((s-.25)/.30)**2
                    base = d<=.815 and s<=.54
                    if not base and (lobe>1 or s<.92*(d-.815)):
                        continue
                    if s>.70*d+.36/r or (s>d and d>0):
                        continue
                    u,v = cx+x,cz+z
                    if max(abs(u),abs(v))>15:
                        continue
                    fold = min(s,.36)*r*(.24 if name=="hat" else .36)
                    h = cy+round(d*tilt*(1,.56,.18,.72)[j]+fold
                                 +max(0,1-lobe)*r*.065 - max(0,d-.84)*r*.42)
                    old = surface.get((u,v))
                    if old:
                        # Join the new slopes to the existing vine anchors.
                        h = min(h,old[0]+(1 if r<10 else 2))
                        if (u,old[0]+1,v) in fixed:
                            h = old[0]
                    bottom = min(h-1,old[0]-1) if old else h-1
                    if not minor and r>=10:
                        bottom -= 1
                    for y in range(bottom,h+1):
                        pos = u,y,v
                        if pos in fixed:
                            continue
                        cells[pos] = (shade if y==bottom else
                            bloom if old and original.get((u,old[0],v))==bloom and y==h else
                            rib if s*r<.84 and y==h else leaves)
                    break
    for x,y,z in fixed:
        # Leaves that carry a lantern, a vine or a flower are structural.
        for dy in (-1,1):
            level = y+dy
            while original.get((x,level,z)) in foliage:
                p = x,level,z
                cells.setdefault(p,original[p])
                level += dy
    assert {p:v for p,v in cells.items() if v not in foliage and v != rib} == fixed
    return cells
