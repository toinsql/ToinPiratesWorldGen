"""Arte das fases novas da Divindade: ceu de estrelas, mundo afogado, sinais no chao, moldura da barra e reliquias."""
import math, os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
T = 'src/main/resources/assets/tpirateswg/textures/'
rng = np.random.default_rng(77)

def save(im, p): os.makedirs(os.path.dirname(T+p), exist_ok=True); im.save(T+p, optimize=True)
def noise(w, h, cx, cy, seed):
    r = np.random.default_rng(seed).random((cy, cx)); r = np.concatenate([r, r[:, :1]], 1); r = np.concatenate([r, r[:1]], 0)
    x = np.linspace(0, cx, w, endpoint=False); y = np.linspace(0, cy, h, endpoint=False); xi = x.astype(int); yi = y.astype(int); fx = x-xi; fy = (y-yi)[:, None]
    fx = fx*fx*(3-2*fx); fy = fy*fy*(3-2*fy)
    a = r[yi][:, xi]*(1-fx)+r[yi][:, xi+1]*fx; b = r[yi+1][:, xi]*(1-fx)+r[yi+1][:, xi+1]*fx
    return a*(1-fy)+b*fy
def fbm(w, h, c, seed, n=6): return sum(noise(w, h, c << k, max(1, c << k >> 1), seed+k)*.55**k for k in range(n))/sum(.55**k for k in range(n))

def sky():
    w, h = 1024, 512
    a, b, c = fbm(w, h, 4, 1), fbm(w, h, 3, 40), fbm(w, h, 6, 90)
    band = np.exp(-((np.linspace(-1, 1, h)[:, None]*1.6 + .45*np.sin(np.linspace(0, 2*math.pi, w))[None])**2)*3)
    neb = np.clip((a-.42)*3.2, 0, 1)*(.35+.9*band)
    img = np.zeros((h, w, 3)); img[:] = (4, 5, 14)
    for amt, col in ((neb*np.clip((b-.38)*3, 0, 1), (64, 40, 150)), (neb*np.clip((.62-b)*3, 0, 1), (20, 96, 150)), (np.clip((c-.6)*4, 0, 1)*band, (190, 90, 150)), (band**3*.22, (150, 170, 230))): img += amt[..., None]*np.array(col)
    im = np.clip(img, 0, 255)
    for n, lo, hi, s in ((5200, 40, 150, 0), (900, 140, 255, 0), (150, 220, 255, 1)):
        for _ in range(n):
            x, y = rng.integers(w), rng.integers(4, h-4); v = rng.integers(lo, hi); t = np.array([(255, 235, 210), (205, 225, 255), (255, 255, 255)][rng.integers(3)])*v/255
            im[y, x] = np.maximum(im[y, x], t)
            if s:
                for d, k in ((1, .55), (2, .22), (3, .08)):
                    for dx, dy in ((d, 0), (-d, 0), (0, d), (0, -d)): im[y+dy, (x+dx) % w] = np.maximum(im[y+dy, (x+dx) % w], t*k)
    save(Image.fromarray(im.astype('uint8')), 'gui/fb/espaco.png')

def planet():
    n = 512; y, x = np.mgrid[0:n, 0:n]; dx, dy = (x-n/2+.5)/(n*.43), (y-n/2+.5)/(n*.43); d = np.hypot(dx, dy); z = np.sqrt(np.clip(1-d*d, 0, 1))
    f = fbm(n*2, n, 7, 200)
    u = ((np.arctan2(dx, z)/math.pi+.5)*n).astype(int) % (n*2); v = np.clip(((dy*.5+.5)*n), 0, n-1).astype(int); land = f[v, u]; cloud = fbm(n*2, n, 9, 300)[v, u]
    sea = np.array((16, 62, 120))*(.7+.6*land[..., None]); isle = np.array((70, 150, 92)); im = np.where((land > .64)[..., None], isle, sea); im = np.where(((land > .615) & (land <= .64))[..., None], (70, 190, 190), im)
    im = im+(np.clip((cloud-.5)*3.4, 0, .85)[..., None])*(np.array((235, 245, 255))-im)
    light = np.clip(dx*-.55+dy*-.5+z*.75, .04, 1); im = im*light[..., None]+np.array((90, 180, 255))*(np.clip(d-.72, 0, 1)*1.9)[..., None]*np.clip(light+.2, 0, 1)[..., None]
    a = np.where(d <= 1, 255, np.clip(1-(d-1)/.14, 0, 1)**2*150); im = np.where((d > 1)[..., None], (110, 190, 255), im)
    save(Image.fromarray(np.dstack([np.clip(im, 0, 255), a]).astype('uint8')), 'gui/fb/planeta.png')

def signs():
    S = 1024
    def blank(): im = Image.new('L', (S, S)); return im, ImageDraw.Draw(im)
    def ring(d, r, w, v=255): d.ellipse((S/2-r, S/2-r, S/2+r, S/2+r), outline=v, width=w)
    def tri(d, a, r, s, v=255, back=False):
        k = -1 if back else 1; c = (S/2+math.cos(a)*r, S/2+math.sin(a)*r); d.polygon([(c[0]-math.cos(a)*s*k, c[1]-math.sin(a)*s*k), (c[0]+math.cos(a+1.9)*s, c[1]+math.sin(a+1.9)*s), (c[0]+math.cos(a-1.9)*s, c[1]+math.sin(a-1.9)*s)], fill=v)
    def out(im, name, fill):
        g = im.filter(ImageFilter.GaussianBlur(14)); y, x = np.mgrid[0:S, 0:S]; d = np.hypot(x-S/2, y-S/2)/(S/2)
        a = np.maximum(np.array(im, float), np.array(g, float)*.75)+np.where(d < .94, fill*255*(.35+.65*d**3), 0)
        o = np.full((S, S, 4), 255, float); o[..., 3] = np.clip(a, 0, 255); save(Image.fromarray(o.astype('uint8')).resize((256, 256), Image.LANCZOS), 'gui/fb/%s.png' % name)
    im, d = blank(); ring(d, 480, 26); ring(d, 420, 8); ring(d, 150, 14)
    for i in range(8): tri(d, i*math.pi/4, 330, 62)
    for i in range(24): a = i*math.pi/12; d.line([(S/2+math.cos(a)*428, S/2+math.sin(a)*428), (S/2+math.cos(a)*470, S/2+math.sin(a)*470)], fill=255, width=9)
    out(im, 'presagio_2', .2)
    im, d = blank()
    for k in range(5):
        p = [(S/2+math.cos(k*2*math.pi/5+t*.05)*(470-t*7.4), S/2+math.sin(k*2*math.pi/5+t*.05)*(470-t*7.4)) for t in range(60)]
        for i in range(59): d.line([p[i], p[i+1]], fill=255-i*2, width=max(4, 34-i//2))
    out(im, 'presagio_3', .55)
    im, d = blank(); ring(d, 484, 18); ring(d, 440, 6); ring(d, 300, 6)
    for i in range(12): a = i*math.pi/6; tri(d, a, 370, 40, back=True)
    for i in range(6): a = i*math.pi/3; d.line([(S/2, S/2), (S/2+math.cos(a)*290, S/2+math.sin(a)*290)], fill=120, width=8)
    out(im, 'presagio_4', .26)

def bar():
    # Moldura de 512x72: coral escuro com filete de ouro, um olho no meio e dois tridentes nas pontas.
    s = 4; W, H = 512*s, 72*s; im = Image.new('RGBA', (W, H)); d = ImageDraw.Draw(im); gold, dark, lite = (214, 170, 84, 255), (22, 26, 44, 255), (255, 232, 170, 255)
    y0, y1 = 30*s, 52*s; x0, x1 = 46*s, W-46*s
    d.polygon([(x0-14*s, (y0+y1)//2), (x0, y0-6*s), (x1, y0-6*s), (x1+14*s, (y0+y1)//2), (x1, y1+6*s), (x0, y1+6*s)], fill=dark, outline=gold, width=2*s)
    d.line([(x0+2*s, y0-4*s), (x1-2*s, y0-4*s)], fill=lite, width=s)
    d.rectangle((x0, y0, x1, y1), fill=(0, 0, 0, 0)); d.rectangle((x0, y0, x1, y1), outline=gold, width=s)
    for side in (-1, 1):
        cx = x0-22*s if side < 0 else x1+22*s; cy = (y0+y1)//2
        d.line([(cx-side*8*s, cy), (cx+side*14*s, cy)], fill=gold, width=3*s)
        for o in (-1, 0, 1): d.line([(cx+side*4*s, cy), (cx+side*8*s, cy+o*9*s), (cx+side*(22 if o == 0 else 18)*s, cy+o*9*s)], fill=gold, width=2*s, joint='curve'); q = (cx+side*(22 if o == 0 else 18)*s, cy+o*9*s); d.polygon([(q[0]+side*4*s, q[1]), (q[0]-side*3*s, q[1]-3*s), (q[0]-side*3*s, q[1]+3*s)], fill=lite)
    c = (W//2, 21*s)
    for i in range(16):
        a = math.pi+i*math.pi/15; r = (17 if i % 2 else 22)*s; d.line([(c[0]+math.cos(a)*11*s, c[1]+math.sin(a)*11*s), (c[0]+math.cos(a)*r, c[1]+math.sin(a)*r)], fill=gold, width=2*s)
    d.ellipse((c[0]-12*s, c[1]-12*s, c[0]+12*s, c[1]+12*s), fill=dark, outline=gold, width=2*s)
    d.polygon([(c[0]-9*s, c[1]), (c[0], c[1]-6*s), (c[0]+9*s, c[1]), (c[0], c[1]+6*s)], fill=(235, 248, 255, 255)); d.ellipse((c[0]-4*s, c[1]-4*s, c[0]+4*s, c[1]+4*s), fill=(40, 130, 190, 255)); d.ellipse((c[0]-s*1.5, c[1]-3*s, c[0]+s*1.5, c[1]+3*s), fill=(8, 10, 20, 255))
    save(im.resize((512, 72), Image.LANCZOS), 'gui/fb/barra_divina.png')

def px(rows, pal, name):
    im = Image.new('RGBA', (16, 16)); [im.putpixel((x, y), pal[c]) for y, r in enumerate(rows) for x, c in enumerate(r) if c in pal]; save(im, 'item/%s.png' % name)
def items():
    P = {k: tuple(int(v[i:i+2], 16) for i in (0, 2, 4))+(255,) for k, v in dict(k='0b1022', d='16264a', b='24508a', c='3f93c4', l='9fe4f4', w='f2fdff', g='d6a24a', G='ffe08a', o='8a5a22', p='6b3fa0', r='e05a4a').items()}
    px(['................','.......kk.......','......kwlk......','.....kwlck......','.....kllcbk.....','....kwlcbbk.....','....klcbbdk.....','...kwlcbbdk.....','...klcgbbdk.....','...klcbbgdk.....','....kcbbdk......','....kcbddk......','.....kbdk.......','.....kddk.......','......kk........','................'], P, 'fragmento_da_divindade')
    px(['................','................','.......GG.......','..G....GG....G..','..GG..GggG..GG..','..gGG.GrrG.GGg..','..gGGGGggGGGGg..','..gGgGGGGGGgGg..','..ogGgGGGGgGgo..','..ogGGGGGGGGgo..','..oggggggggggo..','..ocbolbboccbo..','..oggggggggggo..','...oooooooooo...','................','................'], P, 'coroa_dos_mares')
    px(['..........l...lw','.........lwl.lwl','..........lclwl.','.....l.....lwcl.','......l...lwlwl.','.......l.lclcl..','.........Gclcl..','........GgGl.ll.','.......kgGg.....','......kbdg......','.....kbdk.......','....kbdk........','...kbdk.........','..GgdK..........','.ggGk...........','.og.............'], P, 'tridente_do_silencio')
    px(['................','................','...kkk...kkk....','..kwlck.klcbk...','.kwllcckccbbdk..','.klGccccccbGdk..','.klgGcccccGgdk..','.kccgGccbGgbdk..','..kccgGbGgbdk...','...kccgGgbdk....','....kcgGgdk.....','.....kcgdk......','......kdk.......','.......k........','................','................'], P, 'coracao_do_navio')
    px(['................','................','................','....kkkkkkkk....','...kGgdbbdgGk...','..kgdbbccbbdgk..','..kdbbcllcbbdk..','..kdbcllllcbdk..','..kdbckkkkcbdk..','..kgdkkkkkkdgk..','..kGdk....kdGk..','..kgdk....kdgk..','...kk......kk...','................','................','................'], P, 'elmo_do_silencio')
    px(['................','..kkk......kkk..','.kGgdk....kdgGk.','.kgddbkkkkbddgk.','.kddbbccccbbddk.','.kdkbbclлcbbkdk.'.replace('л','l'),'.kkkdbclwlcbdkkk'[:16],'...kdbcllcbdk...','...kdbbccbbdk...','...kgdbccbdgk...','...kGgdbbdgGk...','...kdbbddbbdk...','...kdbbkkbbdk...','...kkkk..kkkk...','................','................'], P, 'peitoral_do_silencio')
    px(['................','................','...kkkkkkkkkk...','...kGgggGggGk...','...kdbbccbbdk...','...kdbbkkbbdk...','...kdbck.kbdk...'.replace('ck.k','ckkk'),'...kdbk..kbdk...','...kdck..kcdk...','...kdbk..kbdk...','...kdbk..kbdk...','...kgdk..kdgk...','...kGgk..kgGk...','....kk....kk....','................','................'], P, 'calca_do_silencio')
    px(['................','................','................','................','..kkkk....kkkk..','..kGgk....kgGk..','..kdbk....kbdk..','..kdck....kcdk..','..kdbk....kbdk..','.kgdbk....kbdgk.','.kGgdk....kdgGk.','.kkkkk....kkkkk.','................','................','................','................'], P, 'botas_do_silencio')

def armor():
    """Folhas de 128x64 (o dobro da medida padrao): cota azul-abismo, filetes de ouro e veios de luz."""
    def sheet(which):
        im = np.zeros((64, 128, 4)); n = noise(128, 64, 32, 16, 9 if which == 1 else 10)*.35+noise(128, 64, 128, 64, 5)*.2
        def face(x, y, w, h, kind):
            x, y, w, h = x*2, y*2, w*2, h*2
            for j in range(h):
                for i in range(w):
                    e = min(i, w-1-i); k = .62+.5*(1-j/h)+n[y+j, x+i]-.25; col = np.array((30, 58, 104))*k
                    if (j % 6 == 5 or (i+(j//6 % 2)*3) % 6 == 5) and kind != 'plain': col *= .72
                    if e == 0 or kind == 'hem' and j >= h-2 or kind == 'top' and j < 2: col = np.array((214, 164, 78))*(.75+.4*(1-j/h))
                    if kind == 'core' and abs(i-w/2+.5)+abs(j-h*.36) < 5: col = np.array((150, 236, 250)) if abs(i-w/2+.5)+abs(j-h*.36) < 3 else np.array((230, 190, 100))
                    if kind in ('core', 'hem') and abs(i-w/2+.5) < 1 and j > h*.6: col = np.array((96, 200, 226))
                    im[y+j, x+i] = (*np.clip(col, 0, 255), 255)
        if which == 1:
            face(8, 0, 8, 8, 'plain')
            for i, x in enumerate((0, 8, 16, 24)): face(x, 8, 8, 8, 'hem')
            im[20:32, 18:30] = 0; im[26:32, 16:32] = 0
            face(20, 16, 8, 4, 'plain'); face(28, 16, 8, 4, 'plain')
            for x, w, k in ((16, 4, 'hem'), (20, 8, 'core'), (28, 4, 'hem'), (32, 8, 'core')): face(x, 20, w, 12, k)
            face(44, 16, 4, 4, 'plain')
            for x in (40, 44, 48, 52): face(x, 20, 4, 6, 'hem')
            face(8, 16, 4, 4, 'plain')
            for x in (0, 4, 8, 12): face(x, 26, 4, 6, 'top')
        else:
            for x, w in ((16, 4), (20, 8), (28, 4), (32, 8)): face(x, 27, w, 5, 'top')
            for x in (0, 4, 8, 12): face(x, 20, 4, 9, 'hem')
        return Image.fromarray(im.astype('uint8'))
    save(sheet(1), 'models/armor/silencio_layer_1.png'); save(sheet(2), 'models/armor/silencio_layer_2.png')

for f in (sky, planet, signs, bar, items, armor): f()

def data():
    """Modelos, nomes e receitas das reliquias."""
    import json
    A = 'src/main/resources/assets/tpirateswg/'; D = 'src/main/resources/data/tpirateswg/recipe/'
    def dump(o, p): open(p, 'w', encoding='utf8', newline='\n').write(json.dumps(o, ensure_ascii=False, indent=2)+'\n')
    names = {'fragmento_da_divindade': ('Fragmento da Divindade', 'Shard of the Divinity'), 'coroa_dos_mares': ('Coroa dos Mares', 'Crown of the Seas'), 'tridente_do_silencio': ('Tridente do Silêncio', 'Trident of Silence'), 'coracao_do_navio': ('Coração do Navio', 'Heart of the Ship'),
             'elmo_do_silencio': ('Elmo do Silêncio', 'Helm of Silence'), 'peitoral_do_silencio': ('Peitoral do Silêncio', 'Chestplate of Silence'), 'calca_do_silencio': ('Calças do Silêncio', 'Leggings of Silence'), 'botas_do_silencio': ('Botas do Silêncio', 'Boots of Silence')}
    for i, f in enumerate(('pt_br', 'en_us')):
        p = A+'lang/%s.json' % f; d = json.load(open(p, encoding='utf8'))
        for k, v in names.items(): d['item.tpirateswg.'+k] = v[i]
        d['entity.tpirateswg.selo_da_divindade'] = ('Selo da Divindade', 'Seal of the Divinity')[i]; dump(d, p)
    for n in names:
        if n != 'coroa_dos_mares': dump({'parent': 'minecraft:item/handheld' if n.startswith('tridente') else 'minecraft:item/generated', 'textures': {'layer0': 'tpirateswg:item/'+n}}, A+'models/item/%s.json' % n)
    def el(a, b, t): return {'from': a, 'to': b, 'faces': {k: {'uv': [0, 0, 16, 16] if k in ('up', 'down') else [0, 2, 16, 14], 'texture': t} for k in ('north', 'south', 'east', 'west', 'up', 'down')}}
    e = []
    for a, b in (([3.4, 11, 3.4], [12.6, 13, 4]), ([3.4, 11, 12], [12.6, 13, 12.6]), ([3.4, 11, 4], [4, 13, 12]), ([12, 11, 4], [12.6, 13, 12])): e.append(el(a, b, '#1'))
    for x, z, h in [(x, z, 2.6 if x == 7.3 else 1.7) for x in (3.4, 7.3, 11.2) for z in (3.4, 12)]+[(x, 7.3, 2.2) for x in (3.4, 12)]:
        w, q = (1.4, .6) if z in (3.4, 12) else (.6, 1.4); e.append(el([x, 13, z], [x+w, 13+h, z+q], '#1')); e.append(el([x+w/2-.35, 13+h-.1, z+q/2-.35], [x+w/2+.35, 13.6+h, z+q/2+.35], '#2'))
    for a, b in (([7.2, 11.4, 3.1], [8.8, 12.7, 3.5]), ([4.8, 11.6, 3.2], [5.6, 12.4, 3.5]), ([10.4, 11.6, 3.2], [11.2, 12.4, 3.5])): e.append(el(a, b, '#2'))
    dump({'textures': {'1': 'minecraft:block/gold_block', '2': 'minecraft:block/diamond_block', 'particle': 'minecraft:block/gold_block'}, 'elements': e, 'display': {'head': {'rotation': [0, 180, 0], 'translation': [0, 0, 0], 'scale': [1.62, 1.62, 1.62]}}}, A+'models/item/coroa_dos_mares_cabeca.json')
    dump({'parent': 'minecraft:item/generated', 'loader': 'neoforge:separate_transforms', 'textures': {'layer0': 'tpirateswg:item/coroa_dos_mares', 'particle': 'tpirateswg:item/coroa_dos_mares'}, 'base': {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'tpirateswg:item/coroa_dos_mares'}}, 'perspectives': {'head': {'parent': 'tpirateswg:item/coroa_dos_mares_cabeca'}}}, A+'models/item/coroa_dos_mares.json')
    def shaped(n, rows, key, out=None, only=None):
        r = {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': rows, 'key': {k: {'item': v} for k, v in key.items()}, 'result': {'id': out or 'tpirateswg:'+n, 'count': 1}}
        if only: r = {'neoforge:conditions': [{'type': 'neoforge:mod_loaded', 'modid': only}], **r}
        dump(r, D+n+'.json')
    F = 'tpirateswg:fragmento_da_divindade'
    shaped('tridente_do_silencio', [' FF', ' TF', 'N  '], {'F': F, 'T': 'minecraft:trident', 'N': 'minecraft:netherite_ingot'})
    shaped('coracao_do_navio', ['FPF', 'PHP', 'FPF'], {'F': F, 'P': 'minecraft:prismarine_crystals', 'H': 'minecraft:heart_of_the_sea'})
    for n, b in (('elmo', 'helmet'), ('peitoral', 'chestplate'), ('calca', 'leggings'), ('botas', 'boots')): shaped(n+'_do_silencio', ['PFP', 'FAF' if n == 'peitoral' else 'PAP', 'PFP' if n in ('peitoral', 'calca') else 'P P'], {'P': 'minecraft:prismarine_crystals', 'F': F, 'A': 'minecraft:netherite_'+b})
    shaped('motor_primordial', ['FAF', 'EME', 'FAF'], {'F': F, 'A': 'create:precision_mechanism', 'E': 'create:electron_tube', 'M': 'create:brass_casing'}, 'create:creative_motor', 'create')
    shaped('municao_divina', ['FGF', 'GCG', 'FGF'], {'F': F, 'G': 'minecraft:gunpowder', 'C': 'create:brass_casing'}, 'createbigcannons:creative_autocannon_ammo_container', 'createbigcannons')
data()
