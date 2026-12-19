"""Read Shadow95's free Hobbit Village map as a private schematic, without opening a save.
https://www.planetminecraft.com/project/hobbit-village-4431030/
https://www.mediafire.com/file/r0wlnv8o6z04bib/Hobbits_Village.zip/file
"""
import hashlib
import io
import zipfile
import zlib
from functools import lru_cache

import nbtlib as nb
import numpy as np

from smp_kingdom import ROOT, packed

DIGEST = '5813619a70c5a277db8a36cc2baefe3fc824de299a74847dbda691ebd1c3c6cc'
SOURCE = ROOT/'build/smp-candidates/Hobbits_Village.zip'
X, Y, Z = -116, 60, 128
W, H, L = 160, 100, 256


def sections(region, cx, cz):
    index = 4*(cx%32+32*(cz%32))
    offset = int.from_bytes(region[index:index+3], 'big')*4096
    if not offset or region[offset+4]!=2:
        raise ValueError(f"Missing or invalid village chunk {cx} {cz}")
    size = int.from_bytes(region[offset:offset+4], 'big')
    chunk = nb.File.parse(io.BytesIO(zlib.decompress(region[offset+5:offset+4+size])))
    if chunk['DataVersion']!=1976:
        raise ValueError('Expected Java 1.14.4')
    for section in chunk['Level']['Sections']:
        y = int(section['Y'])*16
        if 'Palette' not in section or y+16<=Y or y>=Y+H:
            continue
        palette = section['Palette']
        # Before 1.16 packed states straddle 64-bit boundaries.
        bits = max(4, (len(palette)-1).bit_length())
        words = np.append(np.asarray(section['BlockStates'],dtype=np.uint64), np.uint64(0))
        shift = np.arange(4096,dtype=np.uint64)*bits
        block = ((words[shift//64]>>(shift%64))|(words[shift//64+1]<<(64-shift%64)))&((1<<bits)-1)
        yield y, palette, block.reshape(16,16,16)


def village():
    with SOURCE.open('rb') as stream:
        if hashlib.file_digest(stream,'sha256').hexdigest()!=DIGEST:
            raise ValueError('Review changed Hobbit Village source')
    grid = np.zeros((H,L,W),np.int32)
    palette = [nb.Compound(Name=nb.String('minecraft:air'))]
    lookup = {palette[0].snbt():0}
    with zipfile.ZipFile(SOURCE) as world:
        @lru_cache(None)
        def read(rx,rz):
            return world.read(f'Hobbits Village/region/r.{rx}.{rz}.mca')
        for cx in range(X//16,(X+W-1)//16+1):
            for cz in range(Z//16,(Z+L-1)//16+1):
                for y,p,g in sections(read(cx//32,cz//32),cx,cz):
                    codes = []
                    for state in p:
                        name = str(state['Name'])
                        if name=='minecraft:grass_path':
                            state['Name']=nb.String('minecraft:dirt_path')
                        if name.endswith('_wall'):
                            sides=state['Properties']
                            for side in ('north','south','east','west'):
                                sides[side]=nb.String({'true':'low','false':'none'}[str(sides[side])])
                        if name in ('minecraft:player_wall_head','minecraft:player_head'):
                            state=palette[0]
                        if name.startswith('minecraft:infested_'):
                            state['Name']=nb.String(name.replace('infested_',''))
                        key=state.snbt()
                        if key not in lookup:
                            lookup[key]=len(palette)
                            palette.append(state)
                        codes.append(lookup[key])
                    x,z = cx*16-X,cz*16-Z
                    grid[max(y-Y,0):y-Y+16,z:z+16,max(x,0):x+16]=np.asarray(codes)[
                        g[max(0,Y-y):,:,max(0,-x):min(16,W-x)]]
    names = np.array([str(b['Name'])[10:] for b in palette])
    # The original low lintels leave only 1.5 blocks above the front steps.
    # The two high doors share a step and each opens against a chest.
    # Keep the separate cupboard doors and their contents out of this pass.
    for u, y, v, expected in (
            (132,69,168,'spruce_slab'), (56,70,162,'spruce_slab'),
            (108,80,99,'spruce_slab'), (97,87,91,'spruce_slab'),
            (58,98,64,'spruce_slab'), (58,98,62,'chest'), (60,98,64,'chest')):
        if names[grid[y-Y,v,u]] != expected:
            raise ValueError(f"Changed village threshold at {u},{y},{v}")
        grid[y-Y,v,u]=0
    # The natural generator supplies the deep substrate. Keep all rooms and the
    # surrounding earth, including the explicit air between the floor and roof.
    ground = np.isin(names,['grass_block','dirt','coarse_dirt','dirt_path','gravel','sand',
                            'clay','stone','granite','diorite','andesite','farmland','water'])
    solid = ground[grid]
    if not solid.any(axis=0).all():
        raise ValueError("Incomplete ground profile")
    height = H-1-solid[::-1].argmax(axis=0)
    y = np.arange(H)[:,None,None]
    air = np.isin(names,['air','cave_air'])[grid]
    interior = ~(ground|np.isin(names,['air','cave_air','grass','fern','tall_grass','oak_leaves',
                                       'dark_oak_leaves','acacia_leaves','birch_leaves']))[grid]
    low = np.minimum(height-4,np.where(interior & (y<height),y-2,H).min(axis=0))
    # Include air below the roof even away from a wall.
    low = np.minimum(low,np.where(air & (y<height) & (y>=6),y-2,H).min(axis=0))
    grid[(y<low)|(air & (y>height+1))]=-1
    if names[grid[69-Y,280-Z,10-X]]!='crafting_table':
        raise ValueError('Missing original workshop')
    model=packed(palette,grid,keep_air=True)
    model['terrain']=nb.IntArray(height.ravel())
    print('Hobbit Village',len(model['pos']),'cells',height.min()+Y,height.max()+Y)
    return model


def ridge_sites(model,tree):
    w,h,l=map(int,model['size'])
    tw,th,tl=map(int,tree['size'])
    floor=np.asarray(model['terrain'],int).reshape(l,w)
    pos=np.asarray(model['pos'],int)
    states=np.asarray(model['states'],int)
    names=[str(b['Name'])[10:] for b in model['palette']]
    # Check soil, aerial clearance and the root contact patch of the actual template.
    clear={'air','short_grass','tall_grass','fern','large_fern','dandelion','poppy','cornflower','azure_bluet','oxeye_daisy'}
    occupied=np.zeros((h,l,w),bool)
    occupied.flat[pos]=np.array([k not in clear for k in names])[states]
    surface=np.zeros((h,l,w),bool)
    surface.flat[pos]=np.array([k=='grass_block' for k in names])[states]
    p=np.asarray(tree['pos'],int)
    y,z,x=p//(tw*tl),p//tw%tl,p%tw
    roots=y<=1
    if not roots.any():
        raise ValueError("Tree template has no roots at its base")
    result=[]
    # A large canopy can start far down the hillside. Test the soil below
    # the roots, not the north-west corner of the template's bounding box.
    threshold=floor.max()-5
    rz,rx=z[roots][0],x[roots][0]
    for v,u in np.argwhere(floor>=threshold) - [rz,rx]:
        if v<0 or u<0:continue
        if v+tl>l or u+tw>w:continue
        land=floor[v+z[roots],u+x[roots]]
        low=int(land.min())
        if low<threshold or land.max()-low>1 or not surface[land,v+z[roots],u+x[roots]].all():continue
        # The village's source volume ends below the tops of tall trees.
        # Above it there are no village cells to collide with.
        crown=(y>=2) & (y+low<h)
        if occupied[y[crown]+low,v+z[crown],u+x[crown]].any():continue
        if occupied[low+2:low+th,v+z[roots],u+x[roots]].any():continue
        if not surface[low:low+2,v+z[roots],u+x[roots]].any(axis=0).all():continue
        result.append((int(u+tw//2-w//2),low,int(v+tl//2-l//2)))
    return result


def ridge_variants(model,trees):
    """Find independent root and canopy positions. Never synthesize trunks or leaves."""
    left,right=trees
    a=ridge_sites(model,trees[left])
    b=np.asarray(ridge_sites(model,trees[right]))
    if not len(a) or not len(b):
        raise ValueError("Missing ridge sites")
    # Keep a compact sample of valid pairs. The game chooses one using the island seed.
    variants=[]
    aw,_,al=map(int,trees[left]['size'])
    bw,_,bl=map(int,trees[right]['size'])
    for x,y,z in a:
        valid=b[(b[:,0]-x)**2+(b[:,2]-z)**2>=36**2]
        dx=valid[:,0]-bw//2-(x-aw//2)
        dz=valid[:,2]-bl//2-(z-al//2)
        valid=valid[(dx>=aw)|(dx<=-bw)|(dz>=al)|(dz<=-bl)]
        if len(valid):
            other=valid[len(variants)%len(valid)]
            variants.append(nb.IntArray([x,y,z,*other]))
    if not variants:
        raise ValueError("Crowded ridge")
    model['companions']=nb.List[nb.String]([nb.String(left),nb.String(right)])
    model['variants']=nb.List[nb.IntArray](variants)
    print('Ridge variants',len(variants))
