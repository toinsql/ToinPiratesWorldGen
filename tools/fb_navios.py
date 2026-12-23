"""Receitas dos navios do porto: casco lido do mod de origem, velas, leme, guinchos e ancora do Sable Seas.

Uso: python tools/fb_navios.py [saida_previa.png]
Grava data/tpirateswg/navios/*.json. O casco NAO e copiado: o jogo le o modelo do mod instalado e aplica a receita.
"""
import sys, os, json, zipfile, gzip, struct, io, collections
W = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MODS = os.path.join(W, 'run', 'mods')
OUT = os.path.join(W, 'src/main/resources/data/tpirateswg/navios')

class R:
    def __init__(s, b): s.b, s.i = b, 0
    def f(s, c, n): v = struct.unpack_from('>' + c, s.b, s.i)[0]; s.i += n; return v
    def st(s): n = s.f('H', 2); v = s.b[s.i:s.i + n].decode('utf8', 'replace'); s.i += n; return v
    def p(s, t):
        if t in (1, 2, 3, 4, 5, 6): c, n = {1: ('b', 1), 2: ('h', 2), 3: ('i', 4), 4: ('q', 8), 5: ('f', 4), 6: ('d', 8)}[t]; return s.f(c, n)
        if t == 7: n = s.f('i', 4); v = s.b[s.i:s.i + n]; s.i += n; return v
        if t == 8: return s.st()
        if t == 9: k = s.f('b', 1); n = s.f('i', 4); return [s.p(k) for _ in range(n)]
        if t == 10:
            o = {}
            while (k := s.f('b', 1)): n = s.st(); o[n] = s.p(k)
            return o
        n = s.f('i', 4); return [s.f('i' if t == 11 else 'q', 4 if t == 11 else 8) for _ in range(n)]

def load(jar, base):
    ns, path = base.split(':')
    f = next(x for x in os.listdir(MODS) if x.startswith(jar))
    d = zipfile.ZipFile(os.path.join(MODS, f)).read(f'data/{ns}/structure/{path}.nbt')
    r = R(gzip.decompress(d) if d[:2] == b'\x1f\x8b' else d); r.f('b', 1); r.st(); t = r.p(10)
    pal = t.get('palette') or t['palettes'][0]
    return t['size'], {tuple(b['pos']): (pal[b['state']], b.get('nbt') or {}) for b in t['blocks']}

DIR = {'n': (0, -1), 's': (0, 1), 'e': (1, 0), 'w': (-1, 0)}
NAME = {'n': 'north', 's': 'south', 'e': 'east', 'w': 'west'}
OPP = {'n': 's', 's': 'n', 'e': 'w', 'w': 'e'}
S = 'sableseas:'

# Altura do modelo onde comeca o casco seco.
WATER = dict(chalupa=2, nau=4, galera=5, galeao=6)
DRY = dict(chalupa=1, nau=2, galera=1, galeao=2)

import fb_vazamento

class Ship:
    def __init__(s, id, jar, base, bow, title, text, price, order, color):
        s.id, s.base, s.bow, s.color = id, base, bow, color
        s.meta = dict(titulo=title, texto=text, preco=price, ordem=order)
        s.size, src = load(jar, base)
        s.B = {}
        for k, (b, nb) in src.items():
            n = b['Name']
            if n == 'minecraft:jigsaw':
                f = nb.get('final_state', 'minecraft:air')
                if f == 'minecraft:air': continue
                s.B[k] = f; continue
            p = b.get('Properties')
            s.B[k] = n + ('[' + ','.join(f'{a}={c}' for a, c in sorted(p.items())) + ']' if p else '')
        s.src = dict(s.B); s.nbt = {}; s.drop('water', 'air'); s.sails = []; s.t = 0
    def drop(s, *words, where=lambda x, y, z: True):
        for k in [k for k, v in s.B.items() if any(w in v.split('[')[0].split(':')[1] for w in words) and where(*k)]: del s.B[k]
    def cut(s, y, *keep):
        for k in [k for k in s.B if k[1] >= y and not any(all(a[i] <= k[i] <= a[i + 3] for i in range(3)) for a in keep)]: del s.B[k]
    def put(s, k, state, nbt=None):
        s.B[tuple(k)] = state
        if nbt: s.nbt[tuple(k)] = nbt
    def mast(s, x, z, y0, y1):
        for y in range(y0, y1 + 1): s.put((x, y, z), S + f'mast[facing={NAME[s.bow]}]')
    def sail(s, x, y, z, w, h, winch, half=None):
        """Verga na frente do mastro (x,z) na altura y e vela w x h; winch = lugar desejado do guincho."""
        dx, dz = DIR[s.bow]; px, pz = x + dx, z + dz; ax, az = -dz, dx
        half = half or w // 2
        for i in range(-half, half + 1): s.put((px + ax * i, y, pz + az * i), S + f'yard[facing={NAME[s.bow]}]')
        yard = (px, y, pz); s.t += 1
        s.nbt[yard] = dict(id=S + 'rig', Cut=0, Width=w, Height=h, Color=s.color, Fabric=1, Damage=0, Hung=True, Measured=True, ReverseMount=False, HungAt=s.t, Opening=0, Target=0, Angle=0, TrimTarget=0)
        s.sails.append((yard, w, h))
        for i in range(1, h + 1):
            for j in range(-(w // 2), w // 2 + 1):
                k = (px + ax * j, y - i, pz + az * j)
                if j and k in s.B: print('  !', s.id, 'vela bate em', k, s.B[k])
        g = s.free(winch); side = 'w' if s.bow in 'ns' else 'n'
        s.put(g, S + f'sail_winch[facing={NAME[OPP[s.bow]]}]', dict(id=S + 'rig', winch=[yard[i] - g[i] for i in range(3)]))
        if g != tuple(winch): print('  guincho', s.id, winch, '->', g)
    def solid(s, k): return k in s.B and not any(w in s.B[k] for w in ('slab', 'stairs', 'fence', 'carpet', 'door', 'chain', 'rope', 'ladder', 'lantern', 'torch'))
    def free(s, k):
        best = None
        for y in range(k[1] - 1, k[1] + 2):
            for x in range(k[0] - 4, k[0] + 5):
                for z in range(k[2] - 4, k[2] + 5):
                    if (x, y, z) in s.B or (x, y + 1, z) in s.B or (x, y - 1, z) not in s.B or not (s.solid((x, y - 1, z)) or 'slab[type=top' in s.B[(x, y - 1, z)] or 'type=top' in s.B[(x, y - 1, z)]): continue
                    d = abs(x - k[0]) + abs(z - k[2]) + 2 * abs(y - k[1])
                    if best is None or d < best[0]: best = (d, (x, y, z))
        assert best, (s.id, 'sem lugar para', k); return best[1]
    def helm(s, x, z, wheel, bearing, foot, gear=None):
        """Timao, eixo ate o mancal e pas do leme. gear = (y, z do timao) quando o timao fica mais para dentro."""
        axis = 'z' if s.bow in 'ns' else 'x'; dx, dz = DIR[s.bow]
        def col(a, b, x, z):
            for y in range(a, b): s.put((x, y, z), 'create:shaft[axis=y]')
        stern = f'facing={NAME[OPP[s.bow]]}'
        if gear:
            gy, n = gear; wx, wz = x + dx * n, z + dz * n
            col(gy + 1, wheel, wx, wz); other = 'x' if axis == 'z' else 'z'
            s.put((wx, gy, wz), f'create:gearbox[axis={other}]')
            for i in range(1, n): s.put((x + dx * i, gy, z + dz * i), f'create:shaft[axis={axis}]')
            s.put((x, gy, z), f'create:gearbox[axis={other}]'); col(bearing + 1, gy, x, z)
        else: wx, wz = x, z; col(bearing + 1, wheel, x, z)
        s.put((wx, wheel, wz), S + f'deck_wheel[{stern},on_floor=true]')
        for i in range(0, 2):
            for h in range(0, 2): s.B.pop((wx - dx * (1 + i), wheel + h, wz - dz * (1 + i)), None) if i == 0 else None
        s.B.pop((wx, wheel + 1, wz), None)
        s.put((x, bearing, z), 'create:mechanical_bearing[facing=down]', dict(id='create:mechanical_bearing', ScrollValue=2))
        for bx, by, bz in foot: s.put((bx, by, bz), S + f'rudder[facing={NAME[s.bow]}]')
        s.wheel = (wx, wheel, wz); s.bearing = (x, bearing, z)
    def keel(s, y, cells):
        for x, z in cells: s.put((x, y, z), S + f'keel[facing={NAME[s.bow]}]')
    def anchor(s, x, y, z):
        s.put((x, y, z), S + 'cable_guide[axis=y,connected_first=false,connected_second=false]'); s.B.pop((x, y + 2, z), None); s.put((x, y + 1, z), S + 'anchor'); s.anc = (x, y + 1, z)
        for yy in range(-2, y):
            if (x, yy, z) in s.B: print('  ! ancora tapada', s.id, (x, yy, z), s.B[(x, yy, z)])
    def seal(s):
        """Fecha portinholas e furos por onde o porao encheria: ate DRY blocos acima da linha da agua."""
        count = 0
        for _ in range(8):  # fechar um furo revela porao novo atras dele
            holes, _n = fb_vazamento.plugs(s, WATER[s.id] + DRY[s.id])
            if not holes: break
            count += len(holes)
            for k in holes:
                near = [s.B.get((k[0] + d[0], k[1] + d[1], k[2] + d[2]), '') for d in fb_vazamento.D]
                full = [v for v in near if v.split('[')[0].endswith(('planks', 'log', 'wood', 'bricks'))]
                s.put(k, max(set(full), key=full.count) if full else 'minecraft:spruce_planks' if s.id == 'chalupa' else 'minecraft:dark_oak_planks')
        left, hold = fb_vazamento.plugs(s, WATER[s.id] + DRY[s.id])
        print('  casco', s.id, 'tampoes', count, 'sobra', len(left), 'porao', hold)
    def wood(s, k):
        near = [s.B.get((k[0] + d[0], k[1] + d[1], k[2] + d[2]), '') for d in fb_vazamento.D]
        full = sorted(v for v in near if v.split('[')[0].endswith(('planks', 'log', 'wood', 'bricks')))
        return max(sorted(set(full)), key=full.count) if full else 'minecraft:spruce_planks' if s.id == 'chalupa' else 'minecraft:dark_oak_planks'
    def balance(s, gm, edge=2):
        """Tampa o que ficaria debaixo d'agua, esvazia miolo macico do lado fundo e poe lastro de pedra no lado raso, ate o navio boiar reto."""
        import fb_casco; add = fb_vazamento.add; put = hollow = stone = 0
        for turn in range(40):
            h = fb_casco.Hull(s); low = {p for y, p, d in h.frestas if y < h.w + edge and d[1] <= 0 or y < h.w + .6}
            if low:
                for p in low: s.put(p, s.wood(p)); put += 1
                continue
            if abs(h.list) < .8 and abs(h.trim) < .8 and h.gm >= gm: break
            # Lado fundo = para onde o empuxo falta. e = momento que sobra, em massa x bloco.
            ex, ez = h.ex, h.ez; f = h.f; moves = []
            for k, v in s.B.items():
                n = fb_casco.name(v)
                if k in s.nbt or not n.endswith(('planks', 'log', 'wood')): continue
                lx, lz = k[0] + .5 - f[0], k[2] + .5 - f[1]
                hid = all(add(k, d) in s.B and fb_casco.solid(s.B[add(k, d)]) and fb_casco.props(s.B[add(k, d)])[3] == 1 for d in fb_vazamento.D)
                under = k[1] + 1.2 < h.w and any(add(k, d) not in s.B and not h.dentro(add(k, d)) for d in fb_vazamento.D[:4] + ((0, -1, 0),))
                for kind, dm in [(1, -fb_casco.props(v)[0])] * int(hid) + [(2, 1.5)] * int(under):
                    # Quanto a jogada corrige, na proporcao do que falta em cada eixo.
                    gain = (dm * lx * ex / 6 + dm * lz * ez) / (abs(ex) / 6 + abs(ez) + 1e-9); lift = dm * (h.g[1] - k[1] - .5)
                    if abs(h.list) >= .8 or abs(h.trim) >= .8: score = gain / abs(dm) + (.15 * lift if h.gm < gm else 0)
                    else: score = lift - 2 * abs(dm * lx) - .3 * abs(dm * lz)
                    moves.append((score, k, kind))
            moves.sort(key=lambda m: (-m[0], m[1])); done = 0
            for score, k, kind in moves[:10]:
                if score <= 0 or k not in s.B: continue
                if kind == 1 and all(add(k, d) in s.B for d in fb_vazamento.D): del s.B[k]; hollow += 1; done += 1
                elif kind == 2: s.put(k, 'minecraft:blackstone'); stone += 1; done += 1
            if not done: break
        print('  casco', s.id, 'tampas', put, 'ocos', hollow, 'lastro', stone, 'voltas', turn, '|', fb_casco.Hull(s).line())
    def save(s):
        gone = [list(k) for k, v in s.src.items() if not v.startswith(('minecraft:air', 'minecraft:water')) and k not in s.B]
        pal, seta = [], []
        for k, v in s.B.items():
            if s.src.get(k) == v and k not in s.nbt: continue
            if v not in pal: pal.append(v)
            e = [*k, pal.index(v)]
            if k in s.nbt: e.append(s.nbt[k])
            seta.append(e)
        # Remocoes em faixas ao longo de x para o arquivo ficar pequeno.
        gone.sort(key=lambda k: (k[1], k[2], k[0])); runs = []
        for x, y, z in gone:
            if runs and runs[-1][1:3] == [y, z] and runs[-1][3] == x - 1: runs[-1][3] = x
            else: runs.append([x, y, z, x])
        xs = [k for k in s.B]
        o = dict(modelo=s.base, **s.meta, vaga=['pequeno', 'medio', 'grande', 'especial'][s.meta['ordem'] - 1], linha=WATER[s.id], proa=NAME[s.bow], blocos=len(s.B), timao=s.wheel, mancal=s.bearing, ancora=s.anc, velas=[[*y, w, h] for y, w, h in s.sails], cor=s.color, caixa=[min(k[i] for k in xs) for i in range(3)] + [max(k[i] for k in xs) for i in range(3)], tira=runs, paleta=pal, poe=seta)
        os.makedirs(OUT, exist_ok=True)
        with open(os.path.join(OUT, s.id + '.json'), 'w', encoding='utf8', newline='\n') as f: json.dump(o, f, ensure_ascii=False, separators=(',', ':'))
        print(s.id, 'blocos', len(s.B), 'velas', len(s.sails), 'area', sum(w * h for _, w, h in s.sails), 'caixa', o['caixa'], os.path.getsize(os.path.join(OUT, s.id + '.json')) // 1024, 'KB')

def build():
    out = []
    # Pequeno: chalupa de um mastro (Towns and Towers).
    a = Ship('chalupa', 't_and_t', 'kaisyn:ships/village_ocean/pieces/escort/escort_1', 'n', 'Chalupa', 'Um mastro, quatro camas. Rápida de virar e fácil de levar por uma pessoa só.', 150_000, 1, 0xFFF1D5)
    a.drop('wool'); a.cut(5, (3, 5, 0, 5, 7, 5), (4, 5, 1, 4, 5, 1)); a.drop('slab', where=lambda x, y, z: y == 4 and z >= 17)
    a.mast(4, 11, 4, 24)
    a.sail(4, 21, 11, 11, 12, (4, 4, 13))
    for x in (3, 4, 5): a.put((x, 3, 17), 'minecraft:spruce_planks')
    for x in (3, 4, 5): a.put((x, 3, 18), 'minecraft:spruce_slab[type=top]')
    a.helm(4, 16, 4, 3, [(4, 2, 16), (4, 1, 16), (4, 0, 16)])
    a.keel(-1, [(4, z) for z in (5, 7, 9)]); a.anchor(7, 4, 2); out.append(a)
    # Medio: nau da vila do mar (Towns and Towers).
    b = Ship('nau', 't_and_t', 'kaisyn:ships/village_ocean/pieces/mothership/mothership_1', 's', 'Nau', 'Porão, cozinha e dois conveses. Uma tripulação de quatro leva bem.', 600_000, 2, 0xF4EBD2)
    b.drop('wool'); b.cut(12, (7, 29, 13, 9, 33, 15))
    b.drop('fence', where=lambda x, y, z: y >= 8 and (x <= 5 or x >= 11) and 8 <= z <= 16 or y >= 10)
    b.mast(8, 14, 8, 28)
    b.sail(8, 21, 14, 11, 12, (7, 6, 17)); b.sail(8, 28, 14, 9, 6, (9, 6, 17))
    b.helm(8, 1, 10, 3, [(8, 2, 1), (8, 1, 1), (8, 0, 1)], gear=(8, 2))
    b.keel(-1, [(8, z) for z in (6, 9, 12, 15, 18)]); b.anchor(12, 7, 23); out.append(b)
    # Grande: navio pirata (Aquamirae).
    c = Ship('galera', 'aquamirae', 'aquamirae:pirate_ship', 'e', 'Navio de Guerra', 'Três mastros, castelo na popa e lugar para o bando inteiro.', 2_500_000, 3, 0x4C4A50)
    c.drop('wool', 'cobweb', 'banner', 'skeleton_skull'); c.cut(12, (0, 12, 0, 11, 14, 18)); c.drop('ladder', where=lambda x, y, z: y >= 9 and 20 <= x <= 24)
    c.mast(6, 9, 13, 26); c.mast(23, 9, 8, 28); c.mast(39, 9, 9, 24)
    for y in range(10, 27): c.put((22, y, 9), S + 'ratlines[facing=east]')
    c.sail(6, 25, 9, 9, 9, (8, 12, 7)); c.sail(23, 21, 9, 11, 10, (27, 6, 6)); c.sail(23, 27, 9, 9, 5, (27, 6, 12)); c.sail(39, 17, 9, 11, 5, (36, 7, 6)); c.sail(39, 23, 9, 9, 5, (36, 7, 12))
    c.helm(4, 9, 12, 4, [(4, y, 9) for y in range(0, 4)])
    c.keel(-1, [(x, 9) for x in (10, 13, 16, 19, 22, 25, 28)]); c.anchor(38, 8, 14); out.append(c)
    # Oferta especial: galeao (Supplementaries).
    d = Ship('galeao', 'supplementaries', 'supplementaries:galleon/galleon', 's', 'Galeão Dourado', 'O mais bonito do cais. Velas claras, castelo de tijolo e canhões de brinde.', 4_500_000, 4, 0xF7E3A8)
    d.drop('wool', 'cobweb', 'spawn_box', 'banner', 'rope', 'pulley_block'); d.cut(15, (8, 26, 26, 10, 31, 28), (9, 33, 0, 9, 36, 46), (9, 11, 36, 9, 16, 46)); d.drop('ladder', where=lambda x, y, z: y >= 9 and z == 8)
    d.mast(9, 9, 9, 26); d.mast(9, 15, 8, 32); d.mast(9, 27, 11, 25)
    for y in range(10, 25): d.put((9, y, 8), S + 'ratlines[facing=south]')
    d.sail(9, 25, 9, 11, 10, (7, 8, 11)); d.sail(9, 24, 15, 11, 12, (6, 8, 18)); d.sail(9, 31, 15, 9, 6, (12, 8, 18)); d.sail(9, 18, 27, 11, 5, (6, 8, 23)); d.sail(9, 25, 27, 9, 6, (12, 8, 23))
    for y in range(0, 5):
        for z in (0, 1): d.B.pop((9, y, z), None)
    d.helm(9, 2, 13, 4, [(9, y, z) for y in range(0, 4) for z in (2, 1)])
    d.keel(-1, [(9, z) for z in (8, 11, 14, 17, 20, 23)]); d.anchor(12, 8, 38); out.append(d)
    # A chalupa ganha amurada fechada em volta do conves inteiro.
    foot = {(x, z) for x, y, z in a.B if y == 3 and -1 <= x <= 9 and z <= 16} | {(4, z) for z in range(17)}
    foot |= {(x, z) for x in range(1, 8) for z in range(3, 13)}
    for x, z in sorted(foot):
        k = (x, 4, z); v = a.B.get(k, '')
        if any((x + i, z + j) not in foot for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1))) and (not v or 'slab' in v) and k not in a.nbt: a.put(k, 'minecraft:spruce_planks')
    for s, gm in zip(out, (.8, .8, .8, .8)): s.seal(); s.balance(gm); s.save()
    return out

def preview(ships, path):
    """Isometrica simples, so para conferir o encaixe."""
    from PIL import Image, ImageDraw
    COL = {'wool': (235, 230, 215), 'spruce': (115, 82, 48), 'dark_oak': (72, 46, 24), 'birch': (205, 188, 132), 'oak': (166, 134, 82), 'mud': (140, 105, 82), 'gold': (250, 210, 60), 'mast': (150, 100, 50), 'yard': (150, 100, 50), 'rudder': (220, 60, 40), 'wheel': (255, 0, 255), 'shaft': (0, 230, 230), 'gearbox': (0, 200, 200), 'bearing': (0, 255, 140), 'winch': (255, 150, 0), 'anchor': (60, 120, 255), 'cable': (60, 120, 255), 'keel': (200, 60, 200), 'ratlines': (200, 170, 90)}
    def col(n):
        n = n.split('[')[0].split(':')[1]
        for w in ('mast', 'yard', 'rudder', 'wheel', 'shaft', 'gearbox', 'bearing', 'winch', 'anchor', 'cable', 'keel', 'ratlines', 'gold', 'dark_oak', 'spruce', 'birch', 'mud', 'oak'):
            if w in n: return COL[w]
        return (130, 130, 135)
    q = 7; tiles = []
    for s in ships:
        for view in (0, 1):
            cells = {}
            for (x, y, z), v in s.B.items(): cells[(x, y, z)] = col(v)
            dx, dz = DIR[s.bow]; ax, az = -dz, dx
            if view == 1:
                for (px, py, pz), w, h in s.sails:
                    for i in range(1, h + 1):
                        for j in range(-(w // 2), w // 2 + 1): cells.setdefault((px + ax * j, py - i, pz + az * j), tuple((s.color >> n) & 255 for n in (16, 8, 0)))
            f = (lambda x, y, z: (x, y, z)) if view == 0 else (lambda x, y, z: (-x, y, -z))
            pts = sorted(((f(*k), c) for k, c in cells.items()), key=lambda e: (e[0][0] + e[0][2] + e[0][1] * 1.0))
            P = lambda x, y, z: ((x - z) * q * .87, (x + z) * q * .5 - y * q)
            xs = [P(*k)[0] for k, _ in pts]; ys = [P(*k)[1] for k, _ in pts]
            im = Image.new('RGB', (int(max(xs) - min(xs)) + 4 * q, int(max(ys) - min(ys)) + 4 * q), (28, 36, 50)); d = ImageDraw.Draw(im); ox, oy = 2 * q - min(xs), 2 * q - min(ys)
            for (x, y, z), c in pts:
                a, b = P(x, y, z); a += ox; b += oy; w, h = q * .87, q * .5
                d.polygon([(a, b), (a + w, b + h), (a, b + 2 * h), (a - w, b + h)], fill=c)
                d.polygon([(a - w, b + h), (a, b + 2 * h), (a, b + 2 * h + q), (a - w, b + h + q)], fill=tuple(int(v * .62) for v in c))
                d.polygon([(a + w, b + h), (a, b + 2 * h), (a, b + 2 * h + q), (a + w, b + h + q)], fill=tuple(int(v * .8) for v in c))
            tiles.append(im)
    cw = max(t.width for t in tiles); H = [max(t.height for t in tiles[i::4]) for i in range(1)]
    ch = max(t.height for t in tiles); o = Image.new('RGB', (cw * 4, ch * 2), (28, 36, 50))
    for i, t in enumerate(tiles): o.paste(t, (i % 4 * cw, i // 4 * ch))
    o.save(path)

if __name__ == '__main__':
    r = build()
    if len(sys.argv) > 1: preview(r, sys.argv[1])
