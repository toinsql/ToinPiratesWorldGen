"""Navio do menu: o galeao do porto visto de lado, contra o por do sol. Lido do modelo do mod instalado, com as velas do Sable Seas.
Uso: python tools/fb_menu.py [previa.png]"""
import os, sys, math, random
from PIL import Image, ImageFilter
import fb_navios as nav

TINT = [('dark_oak', (62, 41, 24)), ('spruce', (104, 78, 48)), ('stripped_oak', (178, 144, 88)), ('oak', (150, 120, 74)), ('birch', (196, 178, 124)), ('jungle', (150, 108, 76)), ('mangrove', (112, 52, 46)), ('brick', (150, 94, 78)),
        ('gold', (246, 208, 86)), ('lantern', (255, 206, 120)), ('red', (158, 44, 38)), ('black', (32, 32, 38)), ('white', (232, 232, 226)), ('wool', (226, 222, 206)), ('glass', (190, 214, 220)), ('cobble', (124, 124, 124)), ('stone', (120, 120, 120)),
        ('iron', (190, 190, 190)), ('chain', (70, 74, 88)), ('barrel', (124, 92, 54)), ('chest', (150, 104, 44)), ('rope', (170, 140, 90)), ('mast', (92, 66, 40)), ('yard', (110, 82, 50)), ('cannon', (58, 58, 64))]
P = 7  # pixels por bloco

def color(s):
    n = s.split('[')[0]
    return next((c for k, c in TINT if k in n), (118, 88, 56))

def main():
    ship = next(s for s in nav.build() if s.id == 'galeao')
    xs, ys, zs = zip(*ship.B)
    z0, z1, y1 = min(zs) - 3, max(zs) + 9, max(ys) + 3
    W, H = (z1 - z0 + 1) * P, (y1 + 1) * P
    img = Image.new('RGBA', (W, H)); px = img.load(); rnd = random.Random(7)
    line = nav.WATER['galeao']
    # Bloco mais proximo de quem olha, com sombra pela profundidade e luz quente na borda de tras.
    seen = {}
    for (x, y, z), s in ship.B.items():
        if y < line - 1: continue
        k = (z, y)
        if k not in seen or x > seen[k][0]: seen[k] = (x, s)
    mid = sum(xs) / len(xs); wide = (max(xs) - min(xs)) / 2 + 1
    def block(z, y, x, s):
        thin = any(w in s for w in ('fence', 'chain', 'rope', 'bars', 'lantern', 'rod', 'button', 'torch', 'trapdoor'))
        base = color(s); shade = .50 + .24 * (x - mid) / wide
        for j in range(P):
            for i in range(P):
                if thin and not (P // 2 - 1 <= i <= P // 2 + 1): continue
                if 'slab' in s and 'type=bottom' in s and j < P // 2: continue
                if 'slab' in s and 'type=top' in s and j >= P // 2: continue
                g = shade * (1.06 if j == 0 else .82 if j == P - 1 else 1) * (.93 + .14 * rnd.random())
                X, Y = (z - z0) * P + i, (y1 - y) * P + j
                if 0 <= X < W and 0 <= Y < H: px[X, Y] = (int(base[0] * g * 1.02), int(base[1] * g * .86), int(base[2] * g * .92), 255)
    for (z, y), (x, s) in sorted(seen.items(), key=lambda q: q[1][0]): block(z, y, x, s)
    # Porao escuro atras das portinholas, para o casco nao ficar vazado.
    for z in range(min(zs), max(zs) + 1):
        col = [y for (q, y) in seen if q == z and y < line + 7]
        if not col: continue
        for y in range(line - 1, max(col)):
            if (z, y) in seen: continue
            for i in range(P * P):
                X, Y = (z - z0) * P + i % P, (y1 - y) * P + i // P
                if not px[X, Y][3]: px[X, Y] = (22, 14, 16, 255)
    # Cordame: do alto de cada mastro para a borda e entre os mastros.
    tops = {}
    for (x, y, z), b in ship.B.items():
        if 'mast' in b or 'fence' in b and y > 20: tops[z] = max(tops.get(z, 0), y)
    masts = sorted(z for z in tops if tops[z] > 17)
    def cord(a, b, sag=0):
        n = int(max(abs(a[0] - b[0]), abs(a[1] - b[1])) * P)
        for k in range(n + 1):
            t = k / n; X = int((a[0] + (b[0] - a[0]) * t - z0 + .5) * P); Y = int((y1 - a[1] - (b[1] - a[1]) * t + .5 + sag * math.sin(math.pi * t)) * P)
            if 0 <= X < W and 0 <= Y < H and px[X, Y][3] == 0: px[X, Y] = (44, 26, 24, 255)
    deck = max(y for (q, y) in seen if q == (min(zs) + max(zs)) // 2 and y < line + 9)
    dz = nav.DIR[ship.bow][1]
    for z in masts:
        for k in (3, 5, 7): cord((z, tops[z] - 5), (z - dz * k, deck), .5); 
    for a, b in zip(masts, masts[1:]): cord((a, tops[a] - 2), (b, tops[b] - 2), 1.6)
    tip = max(ship.B, key=lambda k: k[2] * dz); front = max(masts, key=lambda z: z * dz)
    cord((front, tops[front] - 2), (tip[2], tip[1]), .8); cord((front, tops[front] - 8), (tip[2] - 4 * dz, tip[1] - 2), .8)
    # Contorno claro onde a luz do sol escapa por cima.
    base = img.copy(); bp = base.load()
    for Y in range(1, H):
        for X in range(1, W - 1):
            if bp[X, Y][3] and not bp[X, Y - 1][3]: r, g, b, a = bp[X, Y]; px[X, Y] = (min(255, r + 120), min(255, g + 74), min(255, b + 30), 255)
    # Velas de lado: arco cheio de vento para a proa, com o sol atravessando o pano.
    lay = Image.new('RGBA', (W, H)); lp = lay.load()
    dz = nav.DIR[ship.bow][1]
    for (at, w, h) in ship.sails:
        x, y, z = at
        for j in range(int(h * P)):
            v = j / (h * P); belly = (.7 + w * .36 * math.sin(math.pi * (.10 + .84 * v))) * P
            for i in range(int(belly) + 1):
                u = i / max(1, belly)
                X = int((z - z0 + .5) * P + dz * i); Y = (y1 - y) * P + j + 2
                if not (0 <= X < W and 0 <= Y < H): continue
                lit = .60 + .40 * u ** 1.5 - .16 * v; seam = .93 if (j // (P * 2)) % 2 else 1
                lp[X, Y] = (int(min(255, 262 * lit * seam)), int(208 * lit * seam), int(150 * lit * seam), 255)
    img.alpha_composite(lay)
    if dz < 0: img = img.transpose(Image.FLIP_LEFT_RIGHT)
    out = os.path.join(nav.W, 'src/main/resources/assets/tpirateswg/textures/gui/fb/galeao.png')
    img.save(out); print(img.size, 'linha', (y1 + 1 - line) * P / H)
    if len(sys.argv) > 1:
        b = Image.new('RGBA', (W * 2, H * 2), (226, 140, 96, 255)); b.alpha_composite(img.resize((W * 2, H * 2), 0)); b.save(sys.argv[1])

main()
