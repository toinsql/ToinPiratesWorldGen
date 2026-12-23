"""Arte propria do FLOODBORN: icones, livro, cartaz, simbolos e fontes. Tudo desenhado aqui, sem imagem de terceiros."""
import json, math, os, random
import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont, ImageChops

R = os.path.join(os.path.dirname(__file__), '..', 'src/main/resources/assets/')
T = R + 'tpirateswg/textures/'
F = R + 'tpirateswg/font/'
def save(im, path):
    os.makedirs(os.path.dirname(path), exist_ok=True); im.save(path, optimize=True)
def dump(o, path):
    os.makedirs(os.path.dirname(path), exist_ok=True); json.dump(o, open(path, 'w', encoding='utf8'), ensure_ascii=False, indent=1)
def hexc(h): return tuple(int(h[i:i+2], 16) for i in (0, 2, 4))
def mix(a, b, t): return tuple(int(round(a[i] + (b[i]-a[i])*t)) for i in range(3))

# ---------------------------------------------------------------- icones 16x16
class Icon:
    """Camadas com luz vinda do alto a esquerda e contorno escuro da propria cor."""
    def __init__(s, n=16): s.n = n; s.px = {}
    def layer(s, pts, base, hi=None, lo=None, flat=False):
        base = hexc(base) if isinstance(base, str) else base
        hi = hexc(hi) if hi else mix(base, (255, 250, 225), .42); lo = hexc(lo) if lo else mix(base, (24, 14, 40), .38)
        m = {p for p in pts if 0 <= p[0] < s.n and 0 <= p[1] < s.n}
        for (x, y) in m:
            c = base
            if not flat:
                lit = ((x-1, y) not in m) + ((x, y-1) not in m); dark = ((x+1, y) not in m) + ((x, y+1) not in m)
                if lit > dark: c = hi
                elif dark > lit: c = lo
            s.px[x, y] = c
        return m
    def dot(s, x, y, c): s.px[x, y] = hexc(c) if isinstance(c, str) else c
    def done(s, path, outline=True):
        im = Image.new('RGBA', (s.n, s.n)); out = dict(s.px)
        if outline:
            for (x, y), c in list(s.px.items()):
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    q = (x+dx, y+dy)
                    if q not in s.px and 0 <= q[0] < s.n and 0 <= q[1] < s.n:
                        d = mix(c, (18, 10, 30), .72)
                        if q not in out or sum(d) < sum(out[q]): out[q] = d
        for (x, y), c in out.items(): im.putpixel((x, y), c + (255,))
        save(im, path); return im
def rect(x0, y0, x1, y1): return {(x, y) for x in range(x0, x1+1) for y in range(y0, y1+1)}
def disc(cx, cy, r, ry=None):
    ry = ry or r; return {(x, y) for x in range(16) for y in range(16) if ((x-cx)/r)**2 + ((y-cy)/ry)**2 <= 1.02}
def seg(x0, y0, x1, y1, w=0):
    n = int(max(abs(x1-x0), abs(y1-y0))*3)+1; out = set()
    for i in range(n+1):
        x, y = x0+(x1-x0)*i/n, y0+(y1-y0)*i/n
        for dx in range(w+1):
            for dy in range(w+1): out.add((int(round(x))+dx, int(round(y))+dy))
    return out
GOLD, PAPER, INK = 'e6b23c', 'cfe0b4', '3f5a34'
def coin(ic, cx, cy, r=3.3, mark=True):
    ic.layer(disc(cx, cy, r), GOLD, 'ffe58a', 'a8681f')
    if mark:
        for p in ((0, -1), (0, 0), (0, 1), (1, -1), (1, 1), (-1, 0)): ic.dot(int(cx)+p[0], int(cy)+p[1], '8a5418')
RGLYPH = ["xxx.", "x..x", "xxxx", "x.x.", "x..x"]
def note(ic, x, y, w=12, h=7, color=PAPER):
    ic.layer(rect(x, y, x+w-1, y+h-1), color, 'eef6d8', '93aa78')
    for (a, b) in rect(x+1, y+1, x+w-2, y+1) | rect(x+1, y+h-2, x+w-2, y+h-2): ic.dot(a, b, 'a9c08c')
    gx = x + w//2 - 2
    for j, row in enumerate(RGLYPH):
        for i, c in enumerate(row):
            if c == 'x' and j < h-2+1: ic.dot(gx+i, y+1+j, INK)
    for a in range(gx-1, gx+5): ic.dot(a, y+3, INK)

def icons():
    P = T + 'item/'
    ic = Icon(); coin(ic, 8, 8, 5.4, False)
    for j, row in enumerate(["xxxx.", "x...x", "xxxx.", "x.x..", "x..xx"]):
        for i, c in enumerate(row):
            if c == 'x': ic.dot(6+i, 6+j, '7c4a14')
    for a in range(4, 13): ic.dot(a, 8, '7c4a14')
    ic.done(P+'reri_1.png')
    ic = Icon()
    for cx, cy in ((5, 11), (10.5, 12), (8, 6.5)): coin(ic, cx, cy, 3.4)
    ic.done(P+'reri_2.png')
    ic = Icon(); note(ic, 2, 5); ic.done(P+'reri_3.png')
    ic = Icon(); note(ic, 1, 2, 12, 7, 'b9ce9a'); note(ic, 3, 7, 12, 7); ic.done(P+'reri_4.png')
    ic = Icon()
    for k in range(3): ic.layer(rect(2, 12-k*2, 13, 13-k*2), 'b9ce9a', 'e2edc6', '7f9666')
    note(ic, 2, 2, 12, 7); ic.layer(rect(3, 9, 4, 13), 'b4503c', flat=True); ic.layer(rect(11, 9, 12, 13), 'b4503c', flat=True); ic.done(P+'reri_5.png')
    for name, full in (('bolsa_de_reri', 0), ('bolsa_de_reri_cheia', 1)):
        ic = Icon(); body = disc(8, 10, 5.6, 4.8) | rect(6, 4, 10, 6); ic.layer(body, '9a6236', 'c98d55', '5f3820'); ic.layer(rect(5, 5, 11, 5), 'e6b23c'); ic.layer(rect(6, 2, 7, 3) | rect(9, 2, 10, 3), '9a6236')
        for j, row in enumerate(RGLYPH):
            for i, c in enumerate(row):
                if c == 'x': ic.dot(6+i, 8+j, 'f0cf6a')
        for a in range(5, 11): ic.dot(a, 10, 'f0cf6a')
        if full: coin(ic, 13, 13, 2.2, False); coin(ic, 3, 13.4, 2, False)
        ic.done(P+name+'.png')
    ic = Icon(); ic.layer(rect(2, 7, 13, 13), '8b5a33', 'b98050', '573520'); ic.layer(rect(2, 4, 13, 6) | rect(3, 3, 12, 3), 'a06a3d', 'cf9a62', '6b4226')
    for x in (3, 12): ic.layer(rect(x, 3, x, 13), 'e6b23c')
    ic.layer(rect(2, 7, 13, 7), 'c08a2c'); ic.layer(rect(7, 6, 8, 9), 'ffe58a', flat=True); ic.dot(7, 8, '7c4a14'); ic.dot(8, 8, '7c4a14'); ic.done(P+'cofre_de_reri.png')
    # cura
    ic = Icon(); ic.layer(rect(2, 5, 13, 13), 'b5613f', 'd98a62', '7a3a2a'); ic.layer(rect(5, 3, 10, 4) - rect(6, 4, 9, 4), '7a4b2c'); ic.layer(rect(2, 8, 13, 8), '8f4a33', flat=True); ic.layer(rect(5, 7, 10, 12), 'f4ead2'); ic.layer(rect(7, 8, 8, 11) | rect(6, 9, 9, 10), 'cf3b34', flat=True); ic.done(P+'kit_medico.png')
    ic = Icon(); ic.layer(disc(8, 10, 4.4), 'e4574a', 'ff9a7a', '94263c'); ic.layer(rect(6, 3, 9, 5), 'dcd3bd'); ic.layer(rect(7, 1, 8, 2), '9a6236'); ic.dot(6, 8, 'ffe9d2'); ic.dot(6, 9, 'ffc7a8')
    for p in ((8, 8), (8, 9), (7, 10), (8, 10), (9, 10), (8, 11), (8, 12)): ic.dot(*p, 'fff3dc')
    ic.done(P+'segundo_folego.png')
    ic = Icon(); shell = {(x, y) for x in range(16) for y in range(16) if (x-8)**2/42 + (y-12.5)**2/110 <= 1 and y <= 12 and y >= 2}; ic.layer(shell, 'f2c4b0', 'fff0e2', 'c27d86')
    for k in (-5, -3, 0, 3, 5):
        for (x, y) in seg(8, 13, 8+k*1.1, 3+abs(k)*.55): 
            if (x, y) in shell: ic.dot(x, y, 'd68f95')
    ic.layer(rect(6, 12, 10, 13), 'e0a39f'); ic.layer(disc(8, 9, 1.4), 'dff6ff', 'ffffff', '9fd4e8'); ic.done(P+'concha_da_vida.png')
    ic = Icon(); g = 'a8e6ea'; ic.layer(rect(7, 4, 8, 13), g); ic.layer(rect(4, 5, 11, 6), g); ic.layer(disc(7.5, 2.5, 2) - {(7, 2), (8, 2), (7, 3), (8, 3)}, g); ic.layer(seg(2, 9, 4, 12, 1) | seg(13, 9, 11, 12) | seg(4, 12, 7, 13, 1) | seg(11, 12, 8, 13, 1) | {(1, 9), (3, 9), (12, 9), (14, 9)}, '72c0cf', 'd8fbff', '2f7f97'); ic.done(P+'ancora_da_alma.png')
    # imas: lasca escura com veio do mar e limalha arrepiada
    for name, c in (('ima_de_salmoura', 'e8d9b0'), ('ima_de_larimar', '6fc8e4')):
        ic = Icon(); body = seg(4, 12, 10, 5, 2) | rect(4, 9, 9, 12) - {(4, 9)}; ic.layer(body, '4a4658', '8a86a0', '2a2636')
        ic.layer((seg(5, 12, 10, 6) | {(7, 11), (8, 10)}) & body, c, flat=True); ic.dot(9, 6, 'ffffff')
        for p in ((12, 2), (13, 5), (9, 1), (2, 6), (1, 10), (13, 9)): ic.dot(*p, 'a9adb8')
        ic.done(P+name+'.png')
    # furto
    ic = Icon(); ic.layer(seg(2, 13, 11, 4, 0), 'aab4bd', 'e9f1f5', '6d7782'); ic.layer(seg(11, 4, 13, 4) | {(13, 3)}, 'c9d2d8'); ic.layer(seg(5, 14, 14, 7), '8c969f', 'd5dde2', '59626c'); ic.layer({(14, 6), (13, 6)}, 'c9d2d8'); ic.layer(rect(1, 12, 3, 14), '7a4b2c'); ic.done(P+'gazua.png')
    def key(name, c, skull=False):
        ic = Icon(); ic.layer(disc(4.5, 5, 3.3) - disc(4.5, 5, 1.1), c); ic.layer(seg(7, 7, 13, 13), c); ic.layer({(12, 14), (13, 14), (10, 12), (9, 13), (9, 12)}, c)
        if skull: ic.layer(disc(4.5, 5, 2.4), 'e8e2d0'); ic.dot(4, 5, '2b2230'); ic.dot(6, 5, '2b2230'); ic.dot(5, 7, '2b2230')
        ic.done(P+name+'.png')
    key('chave', 'd9a441'); key('chave_da_cela', '8f9aa5', True)
    for name, c, d in (('cadeado_de_cobre', 'd07a4c', '7d3f2a'), ('cadeado_de_ferro', 'c4ccd2', '68737d'), ('cadeado_de_diamante', '6fe0d8', '2b8f98')):
        ic = Icon(); ic.layer((disc(8, 5.4, 4.2, 4.4) - disc(8, 5.6, 2.3, 2.9)) & rect(0, 0, 15, 7), 'b8c0c6', 'eef3f5', '6a737c'); ic.layer(rect(3, 7, 13, 14) - {(3, 7), (13, 7), (3, 14), (13, 14)}, c); ic.layer(rect(3, 9, 13, 9), d, flat=True); ic.layer(rect(7, 10, 9, 11) | rect(8, 12, 8, 13), '2a1c22', flat=True); ic.done(P+name+'.png')
    # mascaras (icone)
    ic = Icon(); ic.layer({(x, y) for y in range(4, 14) for x in range(16) if abs(x-7.5) <= (6 if y < 9 else 6-(y-8)*1.05)} | {(2, 2), (2, 3), (3, 3), (13, 2), (13, 3), (12, 3)}, 'f3ece0', 'ffffff', 'b9a79c'); ic.layer({(2, 3), (3, 4), (13, 3), (12, 4), (7, 4), (8, 4), (7, 5), (8, 5)}, 'cf4436', flat=True)
    for p in ((4, 8), (5, 8), (10, 8), (11, 8)): ic.dot(*p, '241a26')
    for p in ((3, 7), (12, 7), (2, 10), (3, 10), (12, 10), (13, 10)): ic.dot(*p, 'cf4436')
    ic.dot(7, 12, '241a26'); ic.dot(8, 12, '241a26'); ic.done(P+'mascara_de_raposa.png')
    ic = Icon(); ic.layer(disc(7.5, 6.6, 5.7, 5.4) | rect(4, 11, 11, 13), 'e9e1cc', 'fffaf0', 'a99a80'); ic.layer(disc(5, 7.3, 1.6) | disc(10, 7.3, 1.6) | {(7, 10), (8, 10)}, '241a26', flat=True)
    for x in (5, 7, 9): ic.dot(x, 13, '6d5f50')
    ic.done(P+'mascara_de_caveira.png')
    ic = Icon(); ic.layer({(x, y) for y in range(4, 11) for x in range(1, 13) if y < 9 or abs(x-6.5) < 5-(y-8)*1.8}, 'b23a3a', 'e06a58', '6e1f30'); ic.layer(seg(12, 6, 14, 10) | seg(12, 5, 15, 7), 'b23a3a')
    for p in ((3, 6), (6, 6), (9, 6), (4, 8), (7, 8)): ic.dot(*p, 'f3ece0')
    ic.done(P+'lenco_de_marujo.png')
    for i, (a, b) in enumerate((('c4703a', 'ff9d4a'), ('8a4f8f', 'd58ae0'), ('4f8f5a', 'a7e08a'), ('4a7fae', '9ae0f2')), 1):
        ic = Icon(); ic.layer(disc(7.5, 11.5, 6.4, 2.6), 'd9cfba', 'fffaf0', '9a8d78'); ic.layer(disc(7, 8.2, 4.2, 3.2), a); ic.layer(seg(10, 6, 13, 3, 1), 'f0e6d0'); ic.layer({(13, 2), (14, 3)}, 'f0e6d0')
        for p in ((5, 7), (7, 6), (8, 9)): ic.dot(*p, b)
        for p in ((4, 3), (4, 2), (7, 2), (7, 1)): ic.dot(*p, b)
        ic.done(P+'iguaria_%d.png' % i, True)
    sheet = Image.new('RGBA', (16*8, 16*4), (90, 100, 110, 255)); return sheet

def models():
    M = R + 'tpirateswg/models/item/'
    flat = lambda n, **k: dict(parent='minecraft:item/generated', textures={'layer0': 'tpirateswg:item/'+n}, **k)
    for i in range(1, 6): dump(flat('reri_%d' % i), M+'reri_%d.json' % i)
    dump(flat('reri_1', overrides=[{'predicate': {'tpirateswg:quantia': v}, 'model': 'tpirateswg:item/reri_%d' % i} for i, v in ((1, 0), (2, .2), (3, .4), (4, .6), (5, .8))]), M+'reri.json')
    dump(flat('bolsa_de_reri_cheia'), M+'bolsa_de_reri_cheia.json')
    dump(flat('bolsa_de_reri', overrides=[{'predicate': {'tpirateswg:quantia': .2}, 'model': 'tpirateswg:item/bolsa_de_reri_cheia'}]), M+'bolsa_de_reri.json')
    for n in 'cofre_de_reri kit_medico segundo_folego concha_da_vida ancora_da_alma chave chave_da_cela cadeado_de_cobre cadeado_de_ferro cadeado_de_diamante ima_de_salmoura ima_de_larimar'.split(): dump(flat(n), M+n+'.json')
    dump(dict(flat('gazua'), parent='minecraft:item/handheld'), M+'gazua.json')
    for i in range(1, 5): dump(flat('iguaria_%d' % i), M+'iguaria_%d.json' % i)
    dump(flat('iguaria_1', overrides=[{'predicate': {'custom_model_data': i}, 'model': 'tpirateswg:item/iguaria_%d' % i} for i in range(1, 5)]), M+'iguaria.json')

# ---------------------------------------------------------------- violao
def guitar():
    random.seed(4); W = 64
    im = Image.new('RGBA', (W, W)); px = im.load()
    def grain(x0, y0, w, h, base, amp, vert=True):
        cols = [random.uniform(-1, 1) for _ in range(max(w, h))]
        for y in range(h):
            for x in range(w):
                k = cols[(x if vert else y)]*amp + random.uniform(-1, 1)*amp*.35
                px[x0+x, y0+y] = tuple(int(max(0, min(255, c+k))) for c in base) + (255,)
    body = []  # largura de cada fileira de baixo para cima, em meio pixel
    for i in range(20):
        t = i/19; w = 5.6*math.sqrt(max(0, 1-((t-.29)/.31)**2)) if t < .5 else 0
        w2 = 4.4*math.sqrt(max(0, 1-((t-.76)/.255)**2)); waist = 3.5 if .3 < t < .85 else 0
        body.append(max(w, w2, waist))
    # tampo 0..23 x 0..19
    grain(0, 0, 24, 20, (222, 160, 88), 9)
    for y in range(20):
        w = body[19-y]
        for x in range(24):
            d = abs(x+.5-12)/2
            if d > w-.55: px[x, y] = (92, 44, 26, 255)
            elif d > w-1.05: px[x, y] = (244, 222, 176, 255)
            else:
                k = max(0, d/w); c = px[x, y]; px[x, y] = tuple(int(c[j]*(1-.28*k**3)) for j in range(3))+(255,)
    cy = 8.2
    for y in range(20):
        for x in range(24):
            d = math.hypot((x+.5-12)/2, (y+.5-cy)/1.0*.5*2*.5)
            d = math.hypot((x+.5-12)*.5, (y+.5-cy)*.5)
            if d < 1.35: px[x, y] = (40, 22, 20, 255)
            elif d < 1.75: px[x, y] = (236, 196, 96, 255)
            elif d < 2.1: px[x, y] = (150, 60, 40, 255)
    for (x, y, c) in ((8, 15, (70, 36, 26)),): 
        for a in range(8, 16): px[a, 15] = (70, 36, 26, 255)
        for a in range(9, 15): px[a, 14] = (250, 240, 214, 255)
    grain(24, 0, 24, 20, (138, 74, 42), 10)            # fundo
    for y in range(20): px[35, y] = px[36, y] = (196, 130, 70, 255)
    grain(0, 20, 48, 6, (120, 60, 36), 9, False)       # lateral
    for x in range(48): px[x, 20] = px[x, 25] = (238, 212, 160, 255)
    grain(48, 0, 4, 24, (74, 44, 34), 6)               # escala
    for k in range(0, 24, 3):
        for x in range(48, 52): px[x, k] = (214, 206, 180, 255)
    for k in (4, 10, 16): px[49, k] = px[50, k] = (250, 244, 224, 255)
    grain(52, 0, 4, 24, (158, 92, 52), 8)              # braco atras
    grain(48, 24, 8, 8, (104, 54, 34), 8)              # cabeca
    for x, y in ((50, 27), (53, 27), (51, 26), (52, 26), (51, 28), (52, 28), (51, 29), (52, 29)): px[x, y] = (236, 196, 96, 255)
    for y in range(32, 36):
        for x in range(0, 4): px[x, y] = (244, 226, 160, 255) if (x+y) % 2 else (206, 160, 70, 255)   # tarraxa
        for x in range(4, 8): px[x, y] = (240, 238, 228, 255)                                         # corda
    for y in range(36, 44):
        for x in range(0, 16): px[x, y] = ((172, 48, 44) if (x+y) % 4 else (236, 196, 96))+(255,)     # fita
    save(im, T+'item/violao.png')
    u = 16/W
    def uv(x, y, w, h): return [round(v*u, 4) for v in (x, y, x+w, y+h)]
    el = []; cx = 8; z0, z1 = 6.6, 9.4; y0 = -5; s = .72
    def box(a, b, faces, rot=None):
        e = {'from': [round(v, 3) for v in a], 'to': [round(v, 3) for v in b], 'faces': {k: {'uv': v, 'texture': '#0'} for k, v in faces.items()}}
        if rot: e['rotation'] = rot
        el.append(e)
    for i, w in enumerate(body):
        w = max(.8, round(w*2)/2); hw = w*s*1.0; y = y0+i*s; row = 19-i
        side = uv(0, 21, 4, 1)
        f = {'north': uv(12-w*2, row, w*4, 1), 'south': uv(36-w*2, row, w*4, 1), 'east': side, 'west': side}
        up = body[i+1] if i < 19 else 0; dn = body[i-1] if i else 0
        if up < w: f['up'] = uv(0, 22, 16, 3)
        if dn < w: f['down'] = uv(0, 22, 16, 3)
        box([cx-hw, y, z0], [cx+hw, y+s, z1], f)
    top = y0+20*s
    box([cx-.75, top-5.2*s-1.2, z0-.35], [cx+.75, top+10, z0+.45], {'north': uv(48, 0, 4, 24), 'south': uv(52, 0, 4, 24), 'east': uv(52, 0, 1, 24), 'west': uv(52, 0, 1, 24), 'up': uv(52, 0, 4, 1), 'down': uv(52, 0, 4, 1)})
    hx = {'angle': 22.5, 'axis': 'x', 'origin': [cx, top+10, z0]}
    box([cx-1.15, top+9.8, z0-.2], [cx+1.15, top+13.2, z0+.55], {'north': uv(48, 24, 8, 8), 'south': uv(48, 24, 8, 8), 'east': uv(48, 24, 1, 8), 'west': uv(48, 24, 1, 8), 'up': uv(48, 24, 8, 1), 'down': uv(48, 24, 8, 1)}, hx)
    pin = {k: uv(0, 32, 4, 4) for k in ('north', 'south', 'east', 'west', 'up', 'down')}
    for k in range(3):
        for sgn in (-1, 1):
            a = cx+sgn*1.15; b = cx+sgn*1.75
            box([min(a, b), top+10.4+k*.95, z0-.05], [max(a, b), top+10.85+k*.95, z0+.4], pin, hx)
    for k in range(4):
        x = cx-.48+k*.32; box([x-.045, y0+4.6*s, z0-.5], [x+.045, top+10, z0-.42], {'north': uv(4, 32, 4, 4), 'east': uv(4, 32, 1, 4), 'west': uv(4, 32, 1, 4), 'south': uv(4, 32, 4, 4)})
    box([cx-1.3, y0+4.3*s, z0-.45], [cx+1.3, y0+5.2*s, z0], {k: uv(8, 15, 8, 1) for k in ('north', 'up', 'down', 'east', 'west')})
    rb = {k: uv(0, 36, 16, 3) for k in ('north', 'south', 'east', 'west', 'up', 'down')}
    box([cx-1.4, top+8.6, z0-.45], [cx-.75, top+9.3, z0+.6], rb); box([cx-1.55, top+5.6, z0], [cx-1.1, top+9, z0+.3], rb, {'angle': 22.5, 'axis': 'z', 'origin': [cx-1.3, top+9, z0]})
    box([cx-2.1, top+6.4, z0+.1], [cx-1.7, top+9, z0+.35], rb, {'angle': -22.5, 'axis': 'z', 'origin': [cx-1.3, top+9, z0]})
    disp = {'gui': {'rotation': [0, 180, -45], 'translation': [0, 0, 0], 'scale': [.62, .62, .62]}, 'ground': {'translation': [0, 3, 0], 'scale': [.55, .55, .55]}, 'fixed': {'rotation': [0, 0, -45], 'scale': [.8, .8, .8]},
            'thirdperson_righthand': {'rotation': [-8, 178, -62], 'translation': [1.5, 3.4, -1.2], 'scale': [.95, .95, .95]}, 'thirdperson_lefthand': {'rotation': [-8, 178, 62], 'translation': [-1.5, 3.4, -1.2], 'scale': [.95, .95, .95]},
            'firstperson_righthand': {'rotation': [0, 172, -58], 'translation': [-1.5, 1.6, -1], 'scale': [.72, .72, .72]}, 'firstperson_lefthand': {'rotation': [0, 172, 58], 'translation': [1.5, 1.6, -1], 'scale': [.72, .72, .72]}}
    dump({'gui_light': 'front', 'textures': {'0': 'tpirateswg:item/violao', 'particle': 'tpirateswg:item/violao'}, 'elements': el, 'display': disp}, R+'tpirateswg/models/item/violao.json')

# ---------------------------------------------------------------- mascaras no rosto
def masks():
    M = R+'tpirateswg/models/item/'
    def tex(name, paint):
        im = Image.new('RGBA', (32, 32)); d = ImageDraw.Draw(im); paint(d, im); save(im, T+'item/'+name+'_rosto.png')
    def fox(d, im):
        d.rectangle((0, 0, 31, 31), fill=(243, 236, 224)); 
        for y in range(32):
            for x in range(32):
                c = im.getpixel((x, y)); k = random.randint(-5, 5); im.putpixel((x, y), tuple(max(0, min(255, c[i]+k)) for i in range(3))+(255,))
        r = (201, 62, 50); b = (34, 24, 36)
        d.polygon([(7, 0), (10, 0), (9, 6), (8, 6)], fill=r); d.rectangle((0, 0, 1, 3), fill=r); d.rectangle((16, 0, 17, 3), fill=r)
        d.polygon([(2, 8), (7, 10), (6, 11), (2, 10)], fill=b); d.polygon([(15, 8), (10, 10), (11, 11), (15, 10)], fill=b); d.line((1, 6, 6, 8), fill=r); d.line((16, 6, 11, 8), fill=r)
        for y in (12, 14): d.line((0, y, 3, y-1), fill=r); d.line((17, y, 14, y-1), fill=r)
        d.rectangle((20, 0, 25, 5), fill=(243, 236, 224)); d.rectangle((22, 0, 23, 1), fill=b); d.rectangle((20, 8, 25, 13), fill=r); d.rectangle((21, 10, 24, 13), fill=(243, 214, 200)); d.rectangle((0, 28, 31, 31), fill=(120, 40, 40))
    def skull(d, im):
        d.rectangle((0, 0, 31, 31), fill=(228, 219, 198))
        for y in range(32):
            for x in range(32): c = im.getpixel((x, y)); k = random.randint(-9, 6); im.putpixel((x, y), tuple(max(0, min(255, c[i]+k)) for i in range(3))+(255,))
        b = (32, 24, 30); d.ellipse((2, 6, 7, 11), fill=b); d.ellipse((10, 6, 15, 11), fill=b); d.polygon([(8, 11), (9, 11), (10, 13), (7, 13)], fill=b); d.line((4, 15, 13, 15), fill=(120, 104, 88))
        for x in range(4, 15, 2): d.line((x, 14, x, 17), fill=(120, 104, 88))
        d.line((12, 0, 11, 3), fill=(120, 104, 88)); d.line((11, 3, 13, 5), fill=(120, 104, 88)); d.rectangle((0, 28, 31, 31), fill=(60, 44, 40))
    def scarf(d, im):
        d.rectangle((0, 0, 31, 31), fill=(168, 50, 52))
        for y in range(32):
            for x in range(32):
                k = -16 if (x+y) % 7 == 0 else random.randint(-6, 6); im.putpixel((x, y), tuple(max(0, min(255, c+k)) for c in (168, 50, 52))+(255,))
        for y in range(2, 28, 5):
            for x in range(2+(y % 2)*2, 30, 5): d.point((x, y), fill=(243, 236, 224)); d.point((x+1, y), fill=(243, 236, 224))
        d.line((0, 0, 31, 0), fill=(110, 28, 40))
    random.seed(2); tex('mascara_de_raposa', fox); tex('mascara_de_caveira', skull); tex('lenco_de_marujo', scarf)
    f = lambda x, y, w, h: [x/2, y/2, (x+w)/2, (y+h)/2]
    def el(a, b, front, side=None, rot=None):
        side = side or f(0, 24, 4, 2); e = {'from': a, 'to': b, 'faces': {k: {'uv': front if k == 'north' else side, 'texture': '#0'} for k in ('north', 'south', 'east', 'west', 'up', 'down')}}
        if rot: e['rotation'] = rot
        return e
    strap = f(0, 28, 30, 3)
    band = [el([3.7, 9.2, 4], [3.9, 10.2, 12.2], strap, strap), el([12.1, 9.2, 4], [12.3, 10.2, 12.2], strap, strap), el([3.7, 9.2, 12.1], [12.3, 10.2, 12.3], strap, strap)]
    fx = [el([3.6, 3.8, 3.1], [12.4, 12.6, 4], f(0, 0, 18, 18)), el([6.4, 4.6, 1.7], [9.6, 7, 3.1], f(20, 0, 6, 6)),
          el([3.4, 12, 3.2], [6, 15.2, 4], f(20, 8, 6, 6), None, {'angle': 22.5, 'axis': 'z', 'origin': [4.6, 12, 3.6]}), el([10, 12, 3.2], [12.6, 15.2, 4], f(20, 8, 6, 6), None, {'angle': -22.5, 'axis': 'z', 'origin': [11.4, 12, 3.6]})] + band
    sk = [el([3.6, 4.4, 3.1], [12.4, 12.6, 4], f(0, 0, 18, 14)), el([5, 3.2, 3], [11, 5, 4], f(3, 13, 12, 5)), el([3.5, 11.4, 2.8], [12.5, 12.8, 4], f(0, 20, 18, 3))] + band
    sc = [el([3.7, 3.4, 3.4], [12.3, 8.6, 4], f(0, 0, 18, 11)), el([5.2, 2, 3.5], [10.8, 3.6, 4], f(4, 10, 11, 4)), el([3.5, 5.8, 3.6], [4, 8.6, 12.4], f(0, 4, 18, 6), f(0, 4, 18, 6)), el([12, 5.8, 3.6], [12.5, 8.6, 12.4], f(0, 4, 18, 6), f(0, 4, 18, 6)), el([3.6, 5.8, 12], [12.4, 8.6, 12.5], f(0, 4, 18, 6), f(0, 4, 18, 6)),
          el([9, 2.6, 12.3], [10.6, 7, 12.8], f(2, 4, 4, 9), None, {'angle': 22.5, 'axis': 'z', 'origin': [9.6, 6.6, 12.5]}), el([6.6, 3.4, 12.4], [8, 7, 12.9], f(2, 4, 4, 9), None, {'angle': -22.5, 'axis': 'z', 'origin': [8, 6.6, 12.5]})]
    # No rosto, o item e desenhado com o centro na cabeca: 16 unidades = 10 pixels da skin.
    for n, e in (('mascara_de_raposa', fx), ('mascara_de_caveira', sk), ('lenco_de_marujo', sc)):
        worn = {'textures': {'0': 'tpirateswg:item/'+n+'_rosto', 'particle': 'tpirateswg:item/'+n+'_rosto'}, 'elements': e, 'display': {'head': {'rotation': [0, 180, 0], 'translation': [0, 0, 0], 'scale': [1.62, 1.62, 1.62]}}}
        dump(worn, M+n+'_rosto.json')
        dump({'parent': 'minecraft:item/generated', 'loader': 'neoforge:separate_transforms', 'textures': {'layer0': 'tpirateswg:item/'+n, 'particle': 'tpirateswg:item/'+n}, 'base': {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'tpirateswg:item/'+n}}, 'perspectives': {'head': {'parent': 'tpirateswg:item/'+n+'_rosto'}}}, M+n+'.json')

# ---------------------------------------------------------------- papel, livro, cartaz
def noise(w, h, cell, seed):
    rng = np.random.default_rng(seed); gw, gh = w//cell+3, h//cell+3; g = rng.random((gh, gw))
    y, x = np.mgrid[0:h, 0:w]; fx, fy = x/cell, y/cell; ix, iy = fx.astype(int), fy.astype(int); tx, ty = fx-ix, fy-iy
    tx, ty = tx*tx*(3-2*tx), ty*ty*(3-2*ty)
    return (g[iy, ix]*(1-tx)+g[iy, ix+1]*tx)*(1-ty)+(g[iy+1, ix]*(1-tx)+g[iy+1, ix+1]*tx)*ty
def fbm(w, h, cell, seed): return sum(noise(w, h, max(2, cell >> k), seed+k)*.5**k for k in range(5))/1.94
def paper(w, h, seed, torn=0, base=(236, 214, 170), dark=(176, 132, 82)):
    n, fine = fbm(w, h, 96, seed), noise(w, h, 2, seed+9); fib = noise(w, h, 3, seed+20)*.5+noise(w, 1, 2, seed+30)[0]*.5
    y, x = np.mgrid[0:h, 0:w]; edge = np.minimum(np.minimum(x, w-1-x), np.minimum(y, h-1-y)); rough = edge+(fbm(w, h, 24, seed+5)-.5)*22
    k = np.clip((n-.42)*1.3, 0, 1)*.45+np.clip(1-rough/38, 0, 1)**2*.85+(fine-.5)*.07+(fib-.5)*.07; k = np.clip(k, 0, 1)[..., None]
    rgb = np.array(base)*(1-k)+np.array(dark)*k; a = np.full((h, w), 255.)
    if torn:
        cut = edge+(fbm(w, h, 18, seed+7)-.5)*torn*2.6; a = np.clip((cut-torn*.35)*170, 0, 255); burn = np.clip(1-(cut-torn*.35)/7, 0, 1)[..., None]; rgb = rgb*(1-burn*.5)
    return Image.fromarray(np.dstack([np.clip(rgb, 0, 255), a]).astype('uint8'), 'RGBA')

def book():
    # 2x: a tela usa 300 x 190
    W, H = 600, 380; out = Image.new('RGBA', (W, H)); d = ImageDraw.Draw(out)
    leather = paper(W, H, 77, 0, (104, 58, 40), (48, 24, 22)); m = Image.new('L', (W, H)); ImageDraw.Draw(m).rounded_rectangle((0, 0, W-1, H-1), 18, fill=255); out.paste(leather, (0, 0), m)
    for i, c in ((6, (196, 146, 66)), (7, (232, 190, 100)), (8, (140, 92, 40))): d.rounded_rectangle((i, i, W-1-i, H-1-i), 13, outline=c)
    for k in range(5):  # miolo de paginas
        d.rounded_rectangle((14+k*2, 14+k, W-15-k*2, H-15-k), 5, fill=tuple(int(c*(.72+.06*k)) for c in (232, 210, 168))+(255,), outline=(150, 116, 74))
    for side in (0, 1):
        pg = paper(277, 346, 11+side*5); arr = np.asarray(pg).astype(float).copy(); x = np.arange(277); dist = (276-x) if side == 0 else x
        shade = 1-.42*np.exp(-dist/16.)-.10*np.exp(-dist/70.); shade += .05*np.exp(-((dist-48)/26.)**2); arr[..., :3] *= shade[None, :, None]
        pg = Image.fromarray(np.clip(arr, 0, 255).astype('uint8'), 'RGBA'); out.paste(pg, (23+side*277, 17))
    for (cx, cy) in ((16, 16), (W-17, 16), (16, H-17), (W-17, H-17)):
        d.polygon([(cx-14 if cx < 99 else cx+14, cy-14 if cy < 99 else cy+14), (cx+20 if cx < 99 else cx-20, cy-14 if cy < 99 else cy+14), (cx-14 if cx < 99 else cx+14, cy+20 if cy < 99 else cy-20)], fill=(212, 164, 78), outline=(120, 78, 34))
        q = 7; ox = cx-5 if cx < 99 else cx+5; oy = cy-5 if cy < 99 else cy+5; d.ellipse((ox-3, oy-3, ox+3, oy+3), fill=(250, 220, 140), outline=(120, 78, 34))
    save(out, T+'gui/fb/livro.png')
    for i, c in enumerate(((150, 48, 44), (52, 96, 120), (92, 110, 60), (176, 124, 46), (92, 62, 110))):  # fitas marcadoras
        t = Image.new('RGBA', (56, 40)); q = ImageDraw.Draw(t); q.polygon([(0, 4), (56, 4), (46, 20), (56, 36), (0, 36)], fill=c+(255,)); q.line((0, 5, 54, 5), fill=mix(c, (255, 255, 255), .35)+(255,)); q.line((0, 35, 54, 35), fill=mix(c, (0, 0, 0), .45)+(255,)); q.line((0, 9, 50, 9), fill=mix(c, (255, 240, 200), .2)+(255,)); q.line((0, 31, 50, 31), fill=mix(c, (0, 0, 0), .25)+(255,)); save(t, T+'gui/fb/fita_%d.png' % i)
    p = paper(320, 200, 31, 10); save(p, T+'gui/fb/bilhete.png')

def poster():
    W, H = 300, 424; im = paper(W, H, 3, 8, (232, 204, 150), (164, 112, 62)); d = ImageDraw.Draw(im); ink = (70, 40, 28)
    big = ImageFont.truetype(F+'cartaz.ttf', 48); mid = ImageFont.truetype(F+'cartaz.ttf', 22); sm = ImageFont.truetype(F+'livro.ttf', 13)
    def center(t, y, f, squeeze=None):
        l, t0, r, b = f.getbbox(t); layer = Image.new('L', (r-l+4, b-t0+4)); ImageDraw.Draw(layer).text((2-l, 2-t0), t, font=f, fill=255)
        if squeeze: layer = layer.resize(squeeze, Image.LANCZOS)
        n = (fbm(layer.width, layer.height, 8, 8) > .33)*255; layer = ImageChops.multiply(layer, Image.fromarray((n*.35+165).clip(0, 255).astype('uint8')))
        im.paste(Image.new('RGBA', layer.size, ink+(255,)), ((W-layer.width)//2, y), layer)
    center('PROCURADO', 20, big, (262, 46)); center('VIVO OU MORTO', 300, mid, (196, 19))
    d.rectangle((25, 76, W-26, 291), outline=ink, width=3); d.rectangle((30, 81, W-31, 286), fill=(214, 206, 188))
    sky = np.asarray(im).copy(); y, x = np.mgrid[0:205, 0:239]; g = fbm(239, 205, 60, 44)
    c = np.array((196, 205, 200))*(1-y[..., None]/260)+np.array((224, 206, 170))*(y[..., None]/260); c = c*(1-.12*g[..., None]); sky[82:287, 31:270, :3] = np.clip(c, 0, 255); im = Image.fromarray(sky); d = ImageDraw.Draw(im)
    d.line((24, 388, W-25, 388), fill=ink); rng = random.Random(1)
    for k in range(3): d.text((28, 398+k*0), '', font=sm, fill=ink)
    center('M A R I N H A', 394, ImageFont.truetype(F+'cartaz.ttf', 11))
    save(im, T+'gui/fb/cartaz.png')

# ---------------------------------------------------------------- simbolos a nanquim
def symbols():
    Z = 8; N = 32*Z; ink = (58, 34, 26, 255)
    def new(): im = Image.new('RGBA', (N, N)); return im, ImageDraw.Draw(im)
    def fin(im, name, n=64): save(im.resize((n, n), Image.LANCZOS), T+'gui/fb/'+name+'.png')
    s = lambda *a: tuple(v*Z for v in a)
    W = lambda k: int(k*Z)
    def ln(d, pts, w=1.6, c=ink):
        d.line([(x*Z, y*Z) for x, y in pts], fill=c, width=W(w), joint='curve')
        for x, y in (pts[0], pts[-1]): d.ellipse(s(x-w/2, y-w/2, x+w/2, y+w/2), fill=c)
    def pg(d, pts): d.polygon([(x*Z, y*Z) for x, y in pts], fill=ink)
    hole = (0, 0, 0, 0)
    def cut(im, f):
        m = Image.new('L', im.size, 0); f(ImageDraw.Draw(m)); im.paste((0, 0, 0, 0), (0, 0), m)
    # artilheiro
    im, d = new(); a = -24; pts = [(4, 13), (22, 11.5), (22, 9.6), (28, 9.4), (28, 18.6), (22, 18.4), (22, 16.6), (4, 19.4), (2.4, 16.2)]
    r = math.radians(a); pg(d, [(16+(x-14)*math.cos(r)-(y-15)*math.sin(r), 15+(x-14)*math.sin(r)+(y-15)*math.cos(r)) for x, y in pts]); d.ellipse(s(8, 16.5, 20, 28.5), fill=ink); cut(im, lambda q: q.ellipse(s(10.4, 18.9, 17.6, 26.1), fill=255)); d = ImageDraw.Draw(im)
    for k in range(4): t = k*math.pi/4; ln(d, [(14+4.6*math.cos(t), 22.5+4.6*math.sin(t)), (14-4.6*math.cos(t), 22.5-4.6*math.sin(t))], 1.1)
    d.ellipse(s(23.5, 22.5, 29.5, 28.5), fill=ink); fin(im, 'f_artilheiro')
    # ladrao: mascara e moeda
    im, d = new(); pg(d, [(2, 9), (9, 7), (16, 9.6), (23, 7), (30, 9), (28.6, 16.6), (22.6, 20), (17.6, 16.6), (14.4, 16.6), (9.4, 20), (3.4, 16.6)]); cut(im, lambda q: (q.polygon([(x*Z, y*Z) for x, y in ((6, 11.6), (12.6, 13), (10.4, 16), (7, 15))], fill=255), q.polygon([(x*Z, y*Z) for x, y in ((26, 11.6), (19.4, 13), (21.6, 16), (25, 15))], fill=255))); d = ImageDraw.Draw(im); d.ellipse(s(12, 20.6, 20, 28.6), fill=ink); cut(im, lambda q: q.ellipse(s(13.4, 22, 18.6, 27.2), fill=255)); d = ImageDraw.Draw(im); ln(d, [(16, 23.2), (16, 26)], 1.3); fin(im, 'f_ladrao')
    # guerreiro
    im, d = new()
    for sg in (1, -1):
        X = lambda x: 16+sg*x
        pg(d, [(X(-12.6), 3), (X(-9.4), 3.8), (X(7), 20), (X(5), 22), (X(-11.8), 6.4)]); ln(d, [(X(2.6), 24), (X(9), 17.6)], 2); ln(d, [(X(6.6), 21.6), (X(11), 26.4)], 2.4); d.ellipse(s(X(11.6)-1.9, 25, X(11.6)+1.9, 28.8), fill=ink)
    fin(im, 'f_guerreiro')
    # cozinheiro
    im, d = new(); d.rounded_rectangle(s(5, 14, 27, 27), W(4), fill=ink); d.rectangle(s(5, 13, 27, 17), fill=ink); ln(d, [(2.4, 17.4), (29.6, 17.4)], 2.2); cut(im, lambda q: q.rectangle(s(5, 18.8, 27, 19.6), fill=255)); d = ImageDraw.Draw(im)
    for x in (10.5, 16, 21.5): ln(d, [(x, 11), (x-1.6, 8.8), (x+1.4, 6.4), (x, 3.6)], 1.5)
    fin(im, 'f_cozinheiro')
    # medico
    im, d = new(); d.ellipse(s(3, 5, 17.4, 19), fill=ink); d.ellipse(s(14.6, 5, 29, 19), fill=ink); pg(d, [(4, 15), (28, 15), (16, 29)]); cut(im, lambda q: (q.rectangle(s(14.2, 8.6, 17.8, 20.6), fill=255), q.rectangle(s(10, 12.8, 22, 16.4), fill=255))); fin(im, 'f_medico')
    # timoneiro
    im, d = new(); d.ellipse(s(6, 6, 26, 26), fill=ink); cut(im, lambda q: q.ellipse(s(8.8, 8.8, 23.2, 23.2), fill=255)); d = ImageDraw.Draw(im)
    for k in range(8): t = k*math.pi/4; ln(d, [(16+3*math.cos(t), 16+3*math.sin(t)), (16+14*math.cos(t), 16+14*math.sin(t))], 1.8)
    d.ellipse(s(12.4, 12.4, 19.6, 19.6), fill=ink); cut(im, lambda q: q.ellipse(s(14.6, 14.6, 17.4, 17.4), fill=255)); fin(im, 'f_timoneiro')
    # bardo
    im, d = new(); d.ellipse(s(3, 15, 18, 30), fill=ink); d.ellipse(s(9.4, 10.6, 21, 22.2), fill=ink); cut(im, lambda q: q.ellipse(s(9, 17.2, 14.6, 22.8), fill=255)); d = ImageDraw.Draw(im); ln(d, [(16, 16), (27, 5)], 2.8); ln(d, [(25.4, 3.4), (29, 7)], 2.4); fin(im, 'f_bardo')
    # navegador
    im, d = new(); d.ellipse(s(3, 3, 29, 29), fill=ink); cut(im, lambda q: q.ellipse(s(5, 5, 27, 27), fill=255)); d = ImageDraw.Draw(im)
    for k in range(4):
        t = k*math.pi/2; c, z = math.cos(t), math.sin(t); pg(d, [(16+10.6*c, 16+10.6*z), (16-2.8*z, 16+2.8*c), (16+2.8*z, 16-2.8*c)]); t += math.pi/4; ln(d, [(16+4*math.cos(t), 16+4*math.sin(t)), (16+6.6*math.cos(t), 16+6.6*math.sin(t))], 1.2)
    cut(im, lambda q: q.ellipse(s(14.8, 14.8, 17.2, 17.2), fill=255)); fin(im, 'f_navegador')
    # mergulhador
    im, d = new(); d.ellipse(s(5, 3, 27, 25), fill=ink); d.rounded_rectangle(s(4, 22, 28, 28.6), W(2), fill=ink); cut(im, lambda q: (q.ellipse(s(10, 8, 22, 20), fill=255), q.rectangle(s(4, 24.6, 28, 25.4), fill=255))); d = ImageDraw.Draw(im); ln(d, [(16, 8), (16, 20)], 1.2); ln(d, [(10, 14), (22, 14)], 1.2)
    d.ellipse(s(2.4, 11, 6.4, 17), fill=ink); d.ellipse(s(25.6, 11, 29.6, 17), fill=ink); fin(im, 'f_mergulhador')
    # carpinteiro
    im, d = new(); ln(d, [(7, 28), (20, 12)], 3); r = math.atan2(-16, 13); c, z = math.cos(r+math.pi/2), math.sin(r+math.pi/2)
    q = [(21, 10.6)]; pg(d, [(13, 5.6), (17, 3), (28.6, 13), (25.4, 16.8), (21.6, 13.4), (18.6, 15), (14.2, 11)]); ln(d, [(3.4, 13), (3.4, 25), (6, 28.4)], 1.8); ln(d, [(1.8, 11.6), (5, 11.6)], 2.2); fin(im, 'f_carpinteiro')
    # olho da furtividade: contorno fechado, meio e aberto
    for i, h in enumerate((1.2, 5, 9)):
        im, d = new(); w = (255, 255, 255, 255)
        up = [(3+26*t, 16-h*math.sin(math.pi*t)) for t in np.linspace(0, 1, 30)]; dn = [(3+26*t, 16+h*.86*math.sin(math.pi*t)) for t in np.linspace(1, 0, 30)]
        d.polygon([(x*Z, y*Z) for x, y in up+dn], fill=w)
        if i: r = 2.4+i*1.1; cut(im, lambda q: q.ellipse(s(16-r, 16-min(r, h*.9), 16+r, 16+min(r, h*.8)), fill=255)); d = ImageDraw.Draw(im); d.ellipse(s(16-r*.45, 16-r*.45, 16+r*.45, 16+r*.45), fill=w)
        else:
            for t in (.25, .5, .75): x = 3+26*t; ln(d, [(x, 17), (16+(x-16)*1.2, 20.6)], 1.4, w)
        fin(im, 'olho_%d' % i, 32)
    # moldura redonda da habilidade, corda
    im = Image.new('RGBA', (N, N)); d = ImageDraw.Draw(im); d.ellipse(s(1, 1, 31, 31), fill=(38, 24, 22, 255)); 
    for k in range(44):
        t = k*math.tau/44; x, y = 16+13.6*math.cos(t), 16+13.6*math.sin(t); c = (214, 170, 96, 255) if k % 2 else (164, 116, 58, 255); u = t+math.pi/2+.55; ln(d, [(x-1.1*math.cos(u), y-1.1*math.sin(u)), (x+1.1*math.cos(u), y+1.1*math.sin(u))], 1.5, c)
    pp = paper(N, N, 5).convert('RGB'); m = Image.new('L', (N, N)); ImageDraw.Draw(m).ellipse(s(4, 4, 28, 28), fill=255); im.paste(pp, (0, 0), m); fin(im, 'anel')
    # estrela de cinco pontas e caveira do cartaz
    im, d = new(); d.polygon([((16+(13.4 if k % 2 == 0 else 5.8)*math.sin(k*math.pi/5))*Z, (16.6-(13.4 if k % 2 == 0 else 5.8)*math.cos(k*math.pi/5))*Z) for k in range(10)], fill=(255, 255, 255, 255)); fin(im, 'estrela', 32)
    im, d = new(); w = (255, 255, 255, 255); d.ellipse(s(6, 3, 26, 21), fill=w); d.rounded_rectangle(s(10, 17, 22, 26), W(2), fill=w); cut(im, lambda q: (q.ellipse(s(9, 10, 15, 16), fill=255), q.ellipse(s(17, 10, 23, 16), fill=255), q.polygon([(x*Z, y*Z) for x, y in ((16, 16), (14.2, 19.4), (17.8, 19.4))], fill=255), q.rectangle(s(12.8, 22, 13.6, 27), fill=255), q.rectangle(s(15.6, 22, 16.4, 27), fill=255), q.rectangle(s(18.4, 22, 19.2, 27), fill=255))); fin(im, 'caveira', 64)
    # vinheta branca, tingida em jogo
    n = 256; y, x = np.mgrid[0:n, 0:n]; q = np.hypot((x-127.5)/127.5, (y-127.5)/127.5); a = np.clip((q-.45)/.8, 0, 1)**1.6*255; save(Image.fromarray(np.dstack([np.full((n, n), 255)]*3+[a]).astype('uint8'), 'RGBA'), T+'gui/fb/vinheta.png')
    # pegada: sola de bota
    im = Image.new('RGBA', (N, N)); d = ImageDraw.Draw(im); c = (255, 255, 255, 255); d.ellipse(s(10, 2, 22, 19), fill=c); d.rounded_rectangle(s(11, 21, 21, 30), W(3), fill=c)
    for k in range(4): cut(im, lambda q, k=k: q.rectangle(s(8, 5.4+k*3.6, 24, 6.3+k*3.6), fill=255))
    fin(im, 'pegada', 32)
    im, d = new(); w = (255, 255, 255, 255); d.ellipse(s(2, 2, 30, 30), outline=w, width=W(1.4)); d.ellipse(s(8, 8, 24, 24), outline=w, width=W(.7)); d.ellipse(s(15, 15, 17, 17), fill=w)
    for k in range(4): t = k*math.pi/2; ln(d, [(16+11*math.cos(t), 16+11*math.sin(t)), (16+15*math.cos(t), 16+15*math.sin(t))], 1.8, w)
    fin(im, 'anel_mira', 64)

def lock():
    """Corte do cadeado: corpo de metal com janelas para os pinos, molas e gazua."""
    for name, base, dark in (('cobre', (206, 122, 78), (104, 50, 36)), ('ferro', (176, 186, 194), (78, 88, 98)), ('diamante', (110, 206, 206), (36, 104, 118))):
        W, H = 400, 260; im = Image.new('RGBA', (W, H)); m = Image.new('L', (W, H)); ImageDraw.Draw(m).rounded_rectangle((0, 0, W-1, H-1), 34, fill=255); n = fbm(W, H, 40, 12); st = noise(W, H, 2, 6)*.5+noise(1, H, 2, 7)*.5
        y, x = np.mgrid[0:H, 0:W]; k = np.clip(.25+.75*np.abs(y/H-.32)*1.3+(n-.5)*.35+(st-.5)*.18, 0, 1)[..., None]; rgb = np.array(base)*(1-k)+np.array(dark)*k; im.paste(Image.fromarray(np.clip(rgb, 0, 255).astype('uint8')), (0, 0), m); d = ImageDraw.Draw(im)
        hi = mix(base, (255, 255, 255), .55); d.rounded_rectangle((3, 3, W-4, H-4), 31, outline=hi, width=2); d.rounded_rectangle((0, 0, W-1, H-1), 34, outline=mix(dark, (0, 0, 0), .5), width=2)
        d.rounded_rectangle((26, 26, W-27, H-27), 14, fill=(30, 22, 26, 255), outline=mix(dark, (0, 0, 0), .3), width=4); d.rectangle((26, 170, W-27, 206), fill=(52, 38, 38, 255)); d.line((26, 170, W-27, 170), fill=mix(base, (0, 0, 0), .2), width=2); d.line((26, 206, W-27, 206), fill=mix(base, (0, 0, 0), .2), width=2)
        for (a, b) in ((14, 14), (W-15, 14), (14, H-15), (W-15, H-15)): d.ellipse((a-7, b-7, a+7, b+7), fill=mix(base, (255, 255, 255), .25), outline=dark, width=2); d.line((a-4, b-3, a+4, b+3), fill=dark, width=2)
        save(im, T+'gui/fb/cadeado_'+name+'.png')
    im = Image.new('RGBA', (400, 60)); d = ImageDraw.Draw(im); d.rounded_rectangle((250, 14, 399, 46), 14, fill=(112, 66, 40), outline=(48, 26, 22), width=2)
    for k in range(6): d.line((270+k*18, 16, 264+k*18, 44), fill=(76, 42, 30), width=3)
    d.line((262, 19, 388, 19), fill=(176, 116, 72), width=2); d.polygon([(250, 24), (30, 26), (20, 10), (12, 10), (14, 34), (250, 36)], fill=(190, 198, 204)); d.line((250, 25, 32, 27), fill=(244, 248, 250), width=2); d.line((250, 36, 14, 34), fill=(94, 102, 110), width=2); save(im, T+'gui/fb/gazua.png')

def fonts():
    # R cortado: 7 x 8 no tamanho da fonte do jogo
    g = ["xxxxx..", "xx..xx.", "xx..xx.", "xxxxxxx", "xx.xx..", "xx..xx.", "xx...xx", "......."]; g[2] = "xx..xx."; im = Image.new('RGBA', (8, 8))
    rows = [".xxxx...", ".x...x..", ".x...x..", "xxxxxxx.", ".x.x....", ".x..x...", ".x...x..", "........"]
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c == 'x': im.putpixel((x, y), (255, 255, 255, 255))
    save(im, T+'font/reri.png')
    big = Image.new('RGBA', (64, 64)); d = ImageDraw.Draw(big); f = ImageFont.truetype(F+'cartaz.ttf', 60); l, t, r, b = f.getbbox('R'); d.text((8-l, 8-t), 'R', font=f, fill=(255,)*4); h = 8+(b-t)*.52; d.rectangle((1, h-3, 8+(r-l)+5, h+2), fill=(255,)*4); save(big, T+'font/reri_grande.png')
    dump({'providers': [{'type': 'bitmap', 'file': 'tpirateswg:font/reri.png', 'height': 8, 'ascent': 7, 'chars': ['\ue900']}]}, R+'minecraft/font/default.json')
    for name, file, size, shift, gl in (('pirata', 'pirata', 15, 1, 13), ('livro', 'livro', 11.5, 0, 9), ('italico', 'livro_italico', 11.5, 0, 9), ('cartaz', 'cartaz', 12, 1, 11)):
        dump({'providers': [{'type': 'bitmap', 'file': 'tpirateswg:font/reri_grande.png', 'height': gl, 'ascent': int(gl*.86), 'chars': ['\ue900']}, {'type': 'ttf', 'file': 'tpirateswg:'+file+'.ttf', 'size': size, 'oversample': 6, 'shift': [0, shift], 'skip': []}, {'type': 'reference', 'id': 'minecraft:include/default'}]}, F+name+'.json')

if __name__ == '__main__':
    icons(); models(); guitar(); masks(); book(); poster(); symbols(); lock(); fonts()
