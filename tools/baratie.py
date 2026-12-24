"""Baratie do autor (24/12): peixe inteiro, salao redondo de pe-direito duplo, cozinha, quartos e chapeu de chef visitavel.

Frente (boca) em -z, cauda em +z, porta social em +x. y=0 e o piso do conves de servico; a agua fica em y=-1.
Referencias em docs/smp/references/autor-1912/baratie. Uso: python tools/baratie.py destino.nbt [previa.png]
"""
import sys
from collections import Counter, deque
from math import atan2, cos, hypot, pi, sin, sqrt
from pathlib import Path

X, Z, BOTTOM, TOP = 44, 70, -8, 49
OAK, BEAM, RED = "oak_planks", "stripped_spruce_log", "crimson_planks"
WHITE, GOLD, TEAL = "smooth_quartz", "yellow_terracotta", "waxed_oxidized_cut_copper"
MAIN, MEZZ, ROOF, HAT = 6, 12, 18, 28   # pisos
B = {}
MARKS = {}


def put(x, y, z, name, **p):
    q = (x, y, z)
    if name is None:
        B.pop(q, None)
        return
    assert abs(x) <= X and abs(z) <= Z and BOTTOM <= y <= TOP, q
    B[q] = name, tuple(sorted(p.items()))


def box(x1, x2, y1, y2, z1, z2, name, **p):
    for x in range(min(x1, x2), max(x1, x2) + 1):
        for y in range(y1, y2 + 1):
            for z in range(min(z1, z2), max(z1, z2) + 1):
                put(x, y, z, name, **p)


def name(x, y, z):
    return B.get((x, y, z), ("", ()))[0]


def smooth(a, b, v):
    t = min(1, max(0, (v - a) / (b - a)))
    return t * t * (3 - 2 * t)


def hull(z, y=5):
    """Meia largura do casco: corpo arredondado com o bojo do salao no meio."""
    a = abs(z)
    if a > 50:
        return -1
    w = 25 * sqrt(max(0, 1 - (a / 53) ** 6)) + 7.5 * smooth(27, 15, a)
    if y < 0:
        w *= .55 + .45 * sqrt(max(0, 1 - (-y / 9) ** 2.2))
    return int(round(w))


def oval(x, z, rx, rz):
    return (x / rx) ** 2 + (z / rz) ** 2


def vessel():
    for y in range(-8, MAIN + 1):
        for z in range(-50, 51):
            w = hull(z, y)
            nw = min(hull(z - 1, y), hull(z + 1, y))
            for x in range(-w, w + 1):
                edge = abs(x) == w or abs(x) > nw
                if y == -8:
                    put(x, y, z, RED)
                elif y == 0:
                    put(x, y, z, WHITE if edge else OAK)
                elif y == MAIN:
                    put(x, y, z, WHITE if edge else ("spruce_planks" if (abs(z) + 3) % 9 == 0 else OAK))
                elif edge:
                    if y < 0:
                        put(x, y, z, BEAM if z % 7 == 0 and abs(x) > 6 else RED)
                    else:
                        put(x, y, z, BEAM if z % 7 == 0 else RED if y == 1 else TEAL)
    # Janelas em arco no conves de servico e lanternas logo acima da agua.
    for side in (-1, 1):
        for z0 in range(-42, 46, 7):
            c = z0 + 3 if z0 < 0 else z0 + 4
            if abs(c) > 44:
                continue
            for dz in (-1, 0, 1):
                w = hull(c + dz)
                for x in range(w - 2, w + 1):
                    if (side * x, 3, c + dz) in B:
                        for y in range(2, 5 if dz else 6):
                            if y < 5:
                                put(side * x, y, c + dz, "yellow_stained_glass" if (y + dz) % 2 else "glass")
                if dz == 0:
                    put(side * w, 5, c, GOLD)
            z = z0
            w = hull(z)
            if abs(z) < 46 and abs(side * w + side) <= X and not (side > 0 and abs(z) < 8):
                put(side * (w + 1), 2, z, BEAM)
                put(side * (w + 1), 1, z, "lantern", hanging="true")
    # Amurada do conves principal em ripa cruzada.
    for z in range(-46, 48):
        w = hull(z)
        nw = min(hull(z - 1), hull(z + 1)) if abs(z) < 50 else -1
        for side in (-1, 1):
            for x in range(max(0, min(w, nw + 1)), w + 1):
                if side > 0 and abs(z) < 4:
                    continue
                post = z % 5 == 0
                put(side * x, MAIN + 1, z, BEAM if post else "crimson_fence")
                if post:
                    put(side * x, MAIN + 2, z, "crimson_slab")
    for z in (46, 47, 48, 49, 50):
        for x in range(-hull(z), hull(z) + 1):
            if (x, MAIN, z) in B and (x, MAIN, z + 1) not in B:
                put(x, MAIN + 1, z, "crimson_fence")


def head():
    """Cabeca de peixe: labio dourado, garganta vermelha com degraus, olho grande e faixa laranja atras das guelras."""
    solid = {}
    for z in range(-70, -45):
        t = (z + 70) / 24                       # 0 no focinho, 1 na gola
        rx = 10 + 12 * sqrt(t * (2 - t))
        up = 19 + 5 * sqrt(t * (2 - t))         # topo
        low = -2 - 5 * t
        cy = 7
        for x in range(-24, 25):
            for y in range(BOTTOM, 27):
                ry = (up - cy) if y >= cy else (cy - low)
                r = (abs(x) / rx) ** 2.3 + (abs(y - cy) / ry) ** 2.3
                if r <= 1:
                    solid[x, y, z] = r
    jaw_low = lambda z: 0 if z <= -66 else min(MAIN, (z + 66 + 1) // 2 + 0)
    jaw_top = lambda z: max(11, 17 - int((z + 70) * .33))
    for (x, y, z), r in solid.items():
        inside = r < .72
        t = (z + 70) / 24
        throat = z < -51 and jaw_low(z) < y < jaw_top(z)
        half = 8 + 5 * min(1, t * 2)
        cut = abs(y - 8.5) < (-55 - z) * .56 and y > jaw_low(z)      # fenda que se ve de lado
        if throat and abs(x) <= half or cut:
            continue
        rim = z <= -51 and jaw_low(z) <= y <= jaw_top(z) and abs(x) <= half + 1.5
        if y == jaw_low(z) and z < -51 and abs(x) <= half:
            shade = "red_terracotta" if abs(x) > 2 else "red_wool"
        elif rim and r < .86:
            shade = "red_terracotta"
        elif z in (-48, -47):
            shade = "orange_terracotta"
        elif z == -46:
            shade = WHITE
        else:
            shade = WHITE if (x + y + z) % 11 else "quartz_bricks"
        put(x, y, z, shade)
    # Labio dourado: contorna a abertura dos dois lados.
    for z in range(-70, -52):
        for (x, y) in {(a, b) for (a, b, c) in solid if c == z}:
            if (x, y, z) not in B:
                continue
            free = [(x + dx, y + dy, z + dz) for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, -1), (0, 0, 1))]
            outer = any(q not in solid for q in free)
            if outer and any(q in solid and q not in B for q in free):
                put(x, y, z, GOLD)
    # Lingua em degraus ate a porta, com guarda e lanternas.
    for z in range(-66, -50):
        y = jaw_low(z)
        for x in range(-3, 4):
            if jaw_low(z) > jaw_low(z - 1) and z > -66:
                put(x, y, z, "crimson_stairs", facing="south")
        if z % 5 == 0:
            for x in (-7, 7):
                put(x, y + 1, z, BEAM)
                put(x, y + 2, z, "lantern")
    # Garganta: parede com portas duplas para o conves da proa.
    for z in range(-51, -45):
        for x in range(-4, 5):
            for y in range(MAIN + 1, MAIN + 6):
                put(x, y, z, None)
            put(x, MAIN, z, "red_wool" if abs(x) < 2 else OAK)
            put(x, MAIN + 6, z, BEAM)
        for y in range(MAIN + 1, MAIN + 6):
            put(-5, y, z, BEAM)
            put(5, y, z, BEAM)
    for x in range(-4, 5):
        for y in range(MAIN + 1, MAIN + 6):
            put(x, y, -51, "yellow_stained_glass" if abs(x) in (2, 3) and y < MAIN + 5 else BEAM)
    door(-1, MAIN + 1, -51, "south", "left")
    door(0, MAIN + 1, -51, "south", "right")
    put(1, MAIN + 1, -51, BEAM), put(1, MAIN + 2, -51, "yellow_stained_glass")
    put(-2, MAIN + 1, -51, BEAM)
    for z in (-49, -46):
        put(0, MAIN + 5, z, "lantern", hanging="true")
    # Olhos: aro dourado, branco e pupila.
    for z in range(-65, -49):
        for y in range(9, 24):
            r = hypot((z + 57) * .95, y - 15.5)
            if r > 4.6:
                continue
            for side in (-1, 1):
                xs = [abs(a) for a in range(-24, 25) if (a, y, z) in B and a * side > 0]
                if not xs:
                    continue
                m = max(xs)
                put(side * (m + 1), y, z, GOLD if r > 3.5 else WHITE if r > 2.2 or (z == -58 and y == 17) else "black_concrete")


def door(x, y, z, facing, hinge, wood="spruce"):
    put(x, y, z, wood + "_door", facing=facing, hinge=hinge, half="lower")
    put(x, y + 1, z, wood + "_door", facing=facing, hinge=hinge, half="upper")


def tail():
    for z in range(47, 71):
        t = (z - 47) / 23
        # Pedunculo vermelho ate a forquilha.
        if t < .35:
            r = 6 - 7 * t
            for x in range(-7, 8):
                for y in range(-4, 9):
                    if hypot(x / 1.1, y - 2) <= r and (x, y, z) not in B:
                        put(x, y, z, RED)
        outer = 3 + 21 * t ** .85
        inner = max(0, (t - .42) * 20)
        for side in (-1, 1):
            for s2 in range(0, 50):
                s = s2 / 2
                if not inner <= s <= outer:
                    continue
                x, y = side * round(s), round(3 + s * .95)
                shade = GOLD if s > outer - 1.9 else "orange_terracotta" if s < inner + 1.2 and inner > 0 or z >= 69 else "light_gray_concrete" if round(s) % 4 == 0 else WHITE
                for k in (0, 1) if t < .9 else (0,):
                    put(x, y - k, z, shade)
                if s > outer - 1.9:
                    put(x, y + 1, z, GOLD)


def dock():
    """Porta social a estibordo: escadaria larga, vasos e toldo. A bombordo, a barbatana vira plataforma de pesca."""
    for x in range(30, 45):
        y = max(0, min(MAIN, MAIN - (x - 33) // 1)) if x > 33 else MAIN
        y = MAIN if x <= 33 else max(1, MAIN - (x - 33))
        for z in range(-3, 4):
            if x > hull(z) - 1:
                for yy in range(-1 if x > 38 else max(1, y - 2), y):
                    put(x, yy, z, BEAM if z in (-3, 3) else OAK)
                put(x, y, z, "spruce_stairs" if 33 < x < 39 else OAK, **({"facing": "west"} if 33 < x < 39 else {}))
                if abs(z) < 2 and not 33 < x < 39 and x < 34:
                    put(x, MAIN, z, "red_wool")
        for z in (-4, 4):
            if x > hull(z):
                for yy in range(-2, y + 2):
                    put(x, yy, z, BEAM if x % 4 == 0 else "crimson_fence" if yy > y else OAK if yy >= y - 2 else None)
                if x % 4 == 0:
                    put(x, y + 2, z, "lantern")
    box(39, 44, 0, 0, -9, 9, OAK)
    for z in range(-9, 10):
        for x in range(39, 45):
            put(x, 1, z, None if abs(z) > 3 else name(x, 1, z) and OAK)
    for x in range(39, 45):
        for z in range(-3, 4):
            put(x, 1, z, None)
    for z in range(-3, 4):
        put(38, 1, z, "spruce_stairs", facing="west")
    for z in (-9, -4, 4, 9):
        for x in (39, 44):
            box(x, x, -5, 1, z, z, BEAM)
            put(x, 2, z, "lantern")
    for x in (-4, 4):
        pass
    # Barbatanas de bombordo: a "nadadeira" onde os cozinheiros brigam no convés baixo.
    for z in range(-16, 17):
        far = int(43 - 9 * abs(z / 16) ** 1.6)
        for x in range(hull(z, 0) + 1, far + 1):
            put(-x, 0, z, GOLD if x >= far - 1 else "orange_terracotta" if x == far - 2 else "quartz_bricks" if z % 4 == 0 else WHITE)
            if z % 8 == 0:
                put(-x, -1, z, BEAM)
    for z in (-12, -4, 4, 12):
        far = int(43 - 9 * abs(z / 16) ** 1.6)
        put(-far, 1, z, BEAM)
        put(-far, 2, z, "lantern")
    for z in (-9, 9):
        put(-38, 1, z, "barrel", facing="up")
        put(-38, 1, z + 1, "composter", level="0")
        put(-37, 1, z, "crafting_table")
    # Porta do casco para a barbatana.
    for z in range(-1, 2):
        for x in range(hull(z) - 2, hull(z) + 2):
            for y in range(1, 4):
                put(-x, y, z, None)
    w = hull(0)
    for y in range(1, 5):
        put(-w, y, -2, BEAM), put(-w, y, 1, BEAM)
    put(-w, 4, -1, BEAM), put(-w, 4, 0, BEAM), put(-w, 3, -1, TEAL), put(-w, 3, 0, TEAL)
    door(-w, 1, -1, "east", "left")
    door(-w, 1, 0, "east", "right")


RX, RZ = 24, 28


def ring(rx, rz, thick=1):
    """Celulas da borda de uma oval, sem vaos em diagonal."""
    out = set()
    for x in range(-rx - 1, rx + 2):
        for z in range(-rz - 1, rz + 2):
            if oval(x, z, rx + .3, rz + .3) <= 1 and any(oval(x + a, z + b, rx + .3, rz + .3) > 1 for a, b in ((thick, 0), (-thick, 0), (0, thick), (0, -thick))):
                out.add((x, z))
    return out


def hall():
    wall = ring(RX, RZ)
    inner = ring(RX - 1, RZ - 1) - wall
    disk = {(x, z) for x in range(-RX - 3, RX + 4) for z in range(-RZ - 3, RZ + 4) if oval(x, z, RX + .3, RZ + .3) <= 1}
    eave = {(x, z) for x in range(-RX - 4, RX + 5) for z in range(-RZ - 4, RZ + 5) if oval(x, z, RX + 2.6, RZ + 2.6) <= 1}
    for x, z in eave:
        put(x, ROOF, z, WHITE if (x, z) in ring(RX + 2, RZ + 2) else "spruce_planks" if (x, z) not in disk else OAK)
    for x, z in ring(RX + 2, RZ + 2):
        post = (x + z) % 5 == 0
        put(x, ROOF + 1, z, BEAM if post else "crimson_fence")
        if post:
            put(x, ROOF + 2, z, "crimson_slab")
    for x, z in disk - wall:
        put(x, MAIN, z, "supplementaries:checker_block" if False else (OAK if (x // 3 + z // 3) % 2 else "spruce_planks"))
    for x, z in wall:
        a = atan2(z / RZ, x / RX)
        k = round(a / (pi / 15))
        off = abs(a - k * pi / 15) * hypot(x, z)
        for y in range(MAIN + 1, ROOF):
            if y in (MAIN + 1, MEZZ, ROOF - 1):
                m = WHITE
            elif k % 2 == 0 and off < 1.9:
                top = (10 if off < .7 else 9) if y < MEZZ else (16 if off < .7 else 15)
                base = 8 if y < MEZZ else 14
                m = ("yellow_stained_glass" if (y + x + z) % 2 else "glass") if base <= y <= top else GOLD if y == top + 1 else TEAL
            elif k % 2 and off < .6:
                m = BEAM
            else:
                m = TEAL
            put(x, y, z, m)
    # Forro vermelho por dentro, com rodape escuro, deixando as janelas livres.
    for x, z in inner:
        if z > 13:
            continue
        near = [q for q in ((x + 1, z), (x - 1, z), (x, z + 1), (x, z - 1)) if q in wall]
        for y in range(MAIN + 1, ROOF):
            if any(name(q[0], y, q[1]) in ("glass", "yellow_stained_glass", GOLD) for q in near) or not near:
                continue
            put(x, y, z, "dark_oak_planks" if y <= MAIN + 2 else BEAM if y == MEZZ else "red_terracotta")
    # Mezanino em anel; sobre a cozinha vira salao reservado.
    for x, z in disk - wall:
        if oval(x, z, RX - 7, RZ - 8) > 1 or z >= 12:
            put(x, MEZZ, z, "spruce_planks" if (x + z) % 7 == 0 else OAK)
    for x, z in {q for q in disk if oval(*q, RX - 7, RZ - 8) > 1 and q[1] < 12}:
        if any(oval(x + a, z + b, RX - 7, RZ - 8) <= 1 for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))):
            put(x, MEZZ + 1, z, BEAM if (x + z) % 4 == 0 else "oak_fence")
            put(x, MEZZ, z, BEAM)
    for x in range(-RX, RX + 1):
        if oval(x, 12, RX - 7, RZ - 8) <= 1:
            put(x, MEZZ + 1, 12, BEAM if x % 4 == 0 else "oak_fence")
            put(x, MEZZ, 12, BEAM)
    # Vigas do teto em leque.
    for x, z in disk - wall - inner:
        a = atan2(z, x)
        k = round(a / (pi / 6))
        if abs(a - k * pi / 6) * hypot(x, z) < .8 and hypot(x, z) > 5:
            put(x, ROOF - 1, z, BEAM)
    # Colunas que seguram o mezanino.
    for k in range(12):
        a = k * pi / 6 + pi / 12
        x, z = round((RX - 7) * cos(a)), round((RZ - 8) * sin(a))
        if z < 11 and name(x, MEZZ, z):
            box(x, x, MAIN + 1, MEZZ - 1, z, z, BEAM)
    # Portas: social (+x), proa (-z), popa pela cozinha (+z) e bombordo.
    for side in (1, -1):
        for z in range(-2, 3):
            for x in range(RX - 2, RX + 1):
                for y in range(MAIN + 1, MAIN + 6):
                    put(side * x, y, z, None)
            put(side * RX, MAIN + 5, z, GOLD)
        for y in range(MAIN + 1, MAIN + 5):
            for z in (-2, 1, 2):
                put(side * RX, y, z, BEAM if z != 1 else "yellow_stained_glass")
            for z in (-1, 0):
                put(side * RX, y, z, "yellow_stained_glass" if y > MAIN + 2 else None)
        f = "west" if side > 0 else "east"
        door(side * RX, MAIN + 1, -1, f, "right" if side > 0 else "left")
        door(side * RX, MAIN + 1, 0, f, "left" if side > 0 else "right")
    for end in (-1, 1):
        for x in range(-2, 3):
            for z in range(RZ - 2, RZ + 1):
                for y in range(MAIN + 1, MAIN + 6):
                    put(x, y, end * z, None)
            put(x, MAIN + 5, end * RZ, GOLD)
            for y in range(MAIN + 1, MAIN + 5):
                put(x, y, end * RZ, BEAM if abs(x) == 2 else "yellow_stained_glass")
        f = "south" if end < 0 else "north"
        for x, h in ((-1, "left" if end < 0 else "right"), (0, "right" if end < 0 else "left")):
            for y in (1, 2):
                put(x, MAIN + y, end * RZ, None)
            door(x, MAIN + 1, end * RZ, f, h)
        put(1, MAIN + 1, end * RZ, BEAM)
    # Toldo listrado e tapete ate a escadaria.
    for x in range(RX + 1, 32):
        for z in range(-3, 4):
            h = MAIN + 6 - (1 if abs(z) == 3 else 0) - (1 if x > 29 else 0)
            put(x, h, z, "red_wool" if (x // 2) % 2 else "white_wool")
        for z in (-1, 0, 1):
            put(x, MAIN, z, "red_wool")
    for z in (-3, 3):
        box(31, 31, MAIN + 1, MAIN + 3, z, z, BEAM)
        put(30, MAIN + 3, z, "lantern", hanging="true")
        put(30, MAIN + 1, z, None)
    for z in (-6, 6):
        put(28, MAIN + 1, z, "spruce_planks")
        put(28, MAIN + 2, z, "flowering_azalea_leaves", persistent="true")
        put(28, MAIN + 3, z, "flowering_azalea_leaves", persistent="true")
    # Tapete do salao ate a coluna central.
    for z in range(-RZ + 1, -8):
        for x in (-1, 0, 1):
            put(x, MAIN, z, "red_wool" if x == 0 else "red_concrete")
    for x in range(8, RX):
        for z in (-1, 0, 1):
            put(x, MAIN, z, "red_wool" if z == 0 else "red_concrete")


STEPS = HAT - MAIN + 0


def spiral():
    """Uma volta inteira de escada em torno da coluna branca: salao, mezanino, terraco e quarto do Zeff."""
    # Torre do terraco.
    for x in range(-10, 11):
        for z in range(-10, 11):
            r = hypot(x, z)
            if r > 9.6:
                continue
            edge = r > 8.55
            for y in range(ROOF + 1, HAT):
                if edge:
                    m = WHITE if y in (ROOF + 1, HAT - 1) else TEAL
                    a = atan2(z, x)
                    k = round(a / (pi / 5))
                    if abs(a - k * pi / 5) * r < 1.2 and ROOF + 3 <= y <= ROOF + 5:
                        m = "yellow_stained_glass"
                    put(x, y, z, m)
            if r <= 9.6:
                put(x, HAT, z, WHITE if edge else OAK)
    # Beiral vermelho e varanda de telhado embaixo do chapeu.
    for x in range(-12, 13):
        for z in range(-12, 13):
            if 9.6 < hypot(x, z) <= 11.6:
                put(x, HAT, z, "red_terracotta" if hypot(x, z) > 10.7 else BEAM)
    # Coluna branca com base de barril.
    for x in range(-4, 5):
        for z in range(-4, 5):
            if hypot(x, z) <= 4.3:
                for y in range(MAIN + 1, HAT):
                    put(x, y, z, "dark_oak_planks" if y <= MAIN + 3 else GOLD if y == MAIN + 4 else WHITE)
    tread = {}
    for x in range(-9, 10):
        for z in range(-9, 10):
            r = hypot(x, z)
            if not 4.3 < r <= 8.3:
                continue
            a = (atan2(z, x) - pi * .75) % (2 * pi)      # comeca virada para a entrada
            n = int(a / (2 * pi * .9) * STEPS) + 1
            if n <= STEPS:
                tread[x, z] = n
    MARKS["tread"] = tread
    for (x, z), n in tread.items():
        for y in range(MAIN + n + 1, MAIN + n + 5):
            if y <= HAT + 4 and (y != HAT + 0 or True):
                put(x, y, z, None)
    for (x, z), n in tread.items():
        y = MAIN + n
        a = atan2(z, x) + pi / 2
        dx, dz = cos(a), sin(a)
        facing = ("east" if dx > 0 else "west") if abs(dx) > abs(dz) else ("south" if dz > 0 else "north")
        put(x, y, z, "spruce_stairs", facing=facing)
        if y - 1 > MAIN:
            put(x, y - 1, z, OAK if y - 1 not in (MEZZ, ROOF) else OAK)
        if hypot(x, z) > 7.4 and not (y in (MEZZ, MEZZ + 1) or y in (ROOF, ROOF + 1)) and y < ROOF:
            pass
    # Patamares: ponte para o mezanino e piso do terraco.
    level = [(x, z) for (x, z), n in tread.items() if MAIN + n == MEZZ]
    ax = sum(x for x, _ in level) / len(level)
    az = sum(z for _, z in level) / len(level)
    d = hypot(ax, az)
    ux, uz = ax / d, az / d
    s = 7.0
    while s < 23:
        for t in (-1.4, -.7, 0, .7, 1.4):
            x, z = round(ux * s - uz * t), round(uz * s + ux * t)
            if (x, z) not in tread and oval(x, z, RX - 1.5, RZ - 1.5) < 1:
                if name(x, MEZZ, z) in ("", BEAM, OAK, "spruce_planks"):
                    put(x, MEZZ, z, OAK)
                if name(x, MEZZ + 1, z) in ("oak_fence", BEAM):
                    put(x, MEZZ + 1, z, None)
        s += .4
    MARKS["bridge"] = round(ux * 12), MEZZ + 1, round(uz * 12)
    # Corrimao do lado de fora da escada, onde ha queda.
    for (x, z), n in tread.items():
        y = MAIN + n
        for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            q = (x + a, z + b)
            if q in tread or hypot(*q) < 8.3 or y >= ROOF:
                continue
            if name(q[0], y, q[1]) or name(q[0], y + 1, q[1]):
                continue
            if y < MAIN + 2 or abs(y - MEZZ) <= 1:
                continue
            put(q[0], y, q[1], BEAM if n % 3 == 0 else "oak_fence")
            put(q[0], y + 1, q[1], "oak_fence")
            put(q[0], y - 1, q[1], BEAM)
    # Porta da torre para o terraco, no patamar.
    lev = [(x, z) for (x, z), n in tread.items() if MAIN + n == ROOF]
    ax, az = sum(x for x, _ in lev) / len(lev), sum(z for _, z in lev) / len(lev)
    d = hypot(ax, az)
    # Alguns passos adiante o piso ja existe; abre dois vaos opostos e largos.
    for k in (-1, 1):
        for t in (-1, 0, 1):
            for r in (8, 9, 10):
                c = (round(ax / d * r - az / d * t), round(az / d * r + ax / d * t))
                for y in range(ROOF + 1, ROOF + 4):
                    if hypot(*c) > 8.3:
                        put(c[0], y, c[1], None)
                if c not in tread:
                    put(c[0], ROOF, c[1], OAK)
    MARKS["terrace"] = round(ax / d * 11), ROOF + 1, round(az / d * 11)


def terrace():
    """Segundo andar: salao ao ar livre de piso xadrez, cercado por passarela alta."""
    for x in range(-19, 20):
        for z in range(-19, 20):
            r = hypot(x, z)
            if 9.6 < r <= 17.4 and (x, z) not in MARKS["tread"]:
                put(x, ROOF, z, "supplementaries:checker_block" if False else ("red_terracotta" if (x // 2 + z // 2) % 2 else WHITE))
            if r > 18.5:
                continue
            if r > 17.4:
                a = atan2(z, x)
                k = round(a / (pi / 12))
                for y in range(ROOF + 1, ROOF + 7):
                    m = WHITE if y == ROOF + 1 else TEAL
                    if abs(a - k * pi / 12) * r < 1 and k % 2 and ROOF + 3 <= y <= ROOF + 5:
                        m = "yellow_stained_glass"
                    put(x, y, z, m)
            if r > 14.4:
                put(x, ROOF + 7, z, WHITE if r > 17.4 or r < 15.2 else OAK)
    for x in range(-19, 20):
        for z in range(-19, 20):
            r = hypot(x, z)
            for lo, hi in ((17.6, 18.5), (14.4, 15.3)):
                if lo < r <= hi:
                    put(x, ROOF + 8, z, BEAM if (x + 2 * z) % 6 == 0 else "crimson_fence")
    # Duas escadas curvas ate a passarela.
    for start in (pi * .30, pi * 1.30):
        cells = {}
        for x in range(-15, 16):
            for z in range(-15, 16):
                r = hypot(x, z)
                if 12.2 < r <= 14.9:
                    a = (atan2(z, x) - start) % (2 * pi)
                    n = int(a / (pi * .30) * 7) + 1
                    if n <= 7:
                        cells[x, z] = n
        for (x, z), n in cells.items():
            a = atan2(z, x) + pi / 2
            dx, dz = cos(a), sin(a)
            f = ("east" if dx > 0 else "west") if abs(dx) > abs(dz) else ("south" if dz > 0 else "north")
            for y in range(ROOF + 1, ROOF + 12):
                put(x, y, z, None)
            for y in range(ROOF + 1, ROOF + n):
                put(x, y, z, "red_terracotta" if y < ROOF + n - 1 else OAK)
            put(x, ROOF + n, z, "spruce_stairs", facing=f)
        a = start + pi * .335
        for r in (13.2, 14, 14.8, 15.6):
            for t in (-.04, 0, .04, .08):
                x, z = round(r * cos(a + t)), round(r * sin(a + t))
                put(x, ROOF + 7, z, OAK)
                put(x, ROOF + 8, z, None)
                put(x, ROOF + 9, z, None)
    # Portas do terraco para a varanda, nos quatro lados.
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        for r in (17, 18, 19):
            for t in (-1, 0, 1):
                x, z = dx * r + dz * t, dz * r + dx * t
                for y in range(ROOF + 1, ROOF + 4):
                    put(x, y, z, None)
        for t in (-2, 2):
            x, z = dx * 19 + dz * t, dz * 19 + dx * t
            put(x, ROOF + 3, z, "supplementaries:sconce_wall", facing="east" if dx > 0 else "west" if dx < 0 else "south" if dz > 0 else "north", lit="true")
    # Escadas externas do conves principal ate a varanda.
    for sx in (-1, 1):
        for sz in (-1, 1):
            for n in range(1, 13):
                z = sz * (37 - n)
                for x in (13, 14, 15):
                    y = MAIN + n
                    if name(sx * x, y, z) and n < 12:
                        pass
                    for yy in range(y + 1, y + 4):
                        put(sx * x, yy, z, None)
                    put(sx * x, y, z, "quartz_stairs", facing="south" if sz < 0 else "north")
                    if y - 1 > MAIN:
                        put(sx * x, y - 1, z, WHITE)
                for x in (12, 16):
                    if abs(x) <= hull(z) and not name(sx * x, y, z):
                        put(sx * x, y, z, WHITE)
                        put(sx * x, y + 1, z, "crimson_fence")
            for x in (13, 14, 15):
                for zz in (24, 23, 22, 21):
                    for yy in (ROOF + 1, ROOF + 2, ROOF + 3):
                        put(sx * x, yy, sz * zz, None)
                    if not name(sx * x, ROOF, sz * zz):
                        put(sx * x, ROOF, sz * zz, OAK)


def hat():
    """Chapeu de chef: por dentro, os aposentos do dono."""
    for y in range(HAT + 1, 48):
        r = 8.4 if y < 39 else 9.8 if y in (39, 47) else 11.6 if y < 45 else 11
        for x in range(-12, 13):
            for z in range(-12, 13):
                d = hypot(x, z)
                if y >= 39:
                    lobes = r - .9 + .9 * cos(atan2(z, x) * 7)
                    if d <= lobes:
                        put(x, y, z, "white_wool" if (x + y + z) % 13 == 0 else "white_concrete")
                elif d <= r and d > r - 1.35:
                    put(x, y, z, "red_wool" if y in (HAT + 2, HAT + 3) else "white_concrete")
    for y in range(39, 44):
        for x in range(-7, 8):
            for z in range(-7, 8):
                if hypot(x, z) <= 7:
                    put(x, y, z, None)
    for x in range(-7, 8):
        for z in range(-7, 8):
            if hypot(x, z) <= 7:
                put(x, 43, z, "spruce_planks")
    # Garfo e faca cruzados dos dois lados, e janelas redondas.
    for side in (-1, 1):
        for j in range(-3, 4):
            for q in (j, -j):
                xs = [a for a in range(4, 10) if (side * a, 34 + j, q) in B]
                if xs:
                    put(side * max(xs), 34 + j, q, "black_concrete")
                    if (side * (max(xs) - 1), 34 + j, q) not in B:   # por dentro a parede continua inteira
                        put(side * (max(xs) - 1), 34 + j, q, "red_wool" if 34 + j in (HAT + 2, HAT + 3) else "white_concrete")
        for z in (-3, 3):
            put(side * [a for a in range(4, 10) if (side * a, 37, z) in B][-1], 37, z, "black_concrete")
    for z0 in (-1, 1):
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                zz = [a for a in range(4, 10) if (dx, 33 + dy, z0 * a) in B]
                for a in zz:
                    put(dx, 33 + dy, z0 * a, "yellow_stained_glass" if dx or dy else "glass")
    top = MARKS["tread"]
    free = lambda x, z: (x, z) not in top or top[x, z] < STEPS - 5
    hole = [q for q, n in top.items() if n >= STEPS - 5]
    # Guarda em volta do vao da escada.
    for x, z in hole:
        for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            q = (x + a, z + b)
            if q not in top and hypot(*q) < 6.9 and name(q[0], HAT, q[1]) and not name(q[0], HAT + 1, q[1]) and top[x, z] < STEPS - 1:
                put(q[0], HAT + 1, q[1], "spruce_fence")
    spots = [q for q in ((x, z) for x in range(-6, 7) for z in range(-6, 7)) if hypot(*q) < 6.2 and all((q[0] + a, q[1] + b) not in hole for a in (-1, 0, 1) for b in (-1, 0, 1))]
    MARKS["zeff"] = min(spots, key=lambda q: hypot(*q)) if spots else (0, 0)
    for x, z in spots:
        if hypot(x, z) < 3.4:
            put(x, HAT, z, "red_wool")
    # Cama dupla, bau, estante e a tela.
    for z in (0, 1):
        put(5, HAT + 1, z, "red_bed", facing="east", part="foot"), put(6, HAT + 1, z, "red_bed", facing="east", part="head")
    for x, z, m, p in ((3, 5, "chest", {"facing": "north"}), (2, 6, "bookshelf", {}), (1, 6, "bookshelf", {}), (0, 6, "supplementaries:globe", {"facing": "north"}), (4, 4, "furniture:lamp_red", {}),
                       (5, -2, "barrel", {"facing": "up"}), (5, -3, "farmersdelight:spruce_cabinet", {"facing": "west"}), (3, -5, "lectern", {"facing": "south"}), (-1, 6, "bookshelf", {})):
        if (x, z) in spots or hypot(x, z) < 7:
            if (x, z) not in top or top[x, z] < STEPS - 5:
                put(x, HAT + 1, z, m, **p)
    for x, z in ((1, 6), (2, 6), (-1, 6)):
        if name(x, HAT + 1, z) == "bookshelf":
            put(x, HAT + 2, z, "bookshelf")
    for x, z in ((0, 0), (4, 0), (0, 4)):
        for y in range(HAT + 6, 43):
            put(x, y, z, "chain", axis="y")
        put(x, HAT + 5, z, "lantern", hanging="true")


FONT = {"B": ("110", "101", "110", "101", "110"), "A": ("010", "101", "111", "101", "101"), "R": ("110", "101", "110", "101", "101"),
        "T": ("111", "010", "010", "010", "010"), "I": ("111", "010", "010", "010", "111"), "E": ("111", "100", "110", "100", "111")}


def signs():
    # Laterais: placa grande na altura do beiral, sobre a porta social. O lado +x le de +z para -z.
    for side in (-1, 1):
        x = side * (RX + 3)
        for z in range(-17, 18):
            for y in range(ROOF - 5, ROOF + 2):
                rim = abs(z) == 17 or y in (ROOF - 5, ROOF + 1)
                put(x, y, z, GOLD if rim else WHITE)
        for z in (-16, -10, 10, 16):
            for xx in range(int(RX * sqrt(max(0, 1 - (z / RZ) ** 2))), RX + 3):
                put(side * xx, ROOF - 3, z, BEAM)
        for i, ch in enumerate("BARATIE"):
            for j, row in enumerate(FONT[ch]):
                for k, bit in enumerate(row):
                    if bit == "1":
                        put(x, ROOF - j, -side * (13 - i * 4 - k) , "dark_prismarine")
    # Proa e popa: letreiro sobre o guarda-corpo da varanda.
    for end in (-1, 1):
        z = end * (RZ + 3)
        for x in range(-15, 16):
            h = 7 + (max(0, 3 - abs(x) // 3) if end > 0 else 0)
            for y in range(ROOF, ROOF + h):
                put(x, y, z, "red_terracotta" if abs(x) == 15 or y in (ROOF, ROOF + h - 1) else WHITE if y < ROOF + 7 else TEAL)
        for x in (-14, -7, 7, 14):
            box(x, x, ROOF, ROOF, end * (RZ - 1), z, BEAM)
            box(x, x, ROOF - 1, ROOF - 1, end * RZ, z, BEAM)
        for i, ch in enumerate("BARATIE"):
            for j, row in enumerate(FONT[ch]):
                for k, bit in enumerate(row):
                    if bit == "1":
                        put(end * (13 - i * 4 - k), ROOF + 5 - j, z, "black_concrete")
    for side in (-1, 1):
        pass


def rigging():
    """Dois mastros, cada um com cesto e duas vergas de lona listrada, como na vista aerea."""
    for m in (-40, 40):
        box(0, 0, MAIN + 1, 46, m, m, BEAM)
        for y in range(MAIN + 1, 30):
            for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                put(a, y, m + b, GOLD if y % 9 == 0 or 20 <= y <= 26 else BEAM)
        for y in (MAIN + 1, MAIN + 2):
            for a in (-1, 1):
                for b in (-1, 1):
                    put(a, y, m + b, WHITE if y == MAIN + 2 else BEAM)
        for y, r in ((30, 3), (42, 2)):
            for a in range(-r, r + 1):
                for b in range(-r, r + 1):
                    if hypot(a, b) <= r + .3:
                        if a or b:
                            put(a, y, m + b, GOLD)
                        if hypot(a, b) > r - .7:
                            put(a, y + 1, m + b, "crimson_fence")
        for y in (27, 38):
            half = 14 if y == 27 else 12
            for k in range(-half, half + 1):
                if abs(m + k) > Z:
                    continue
                if name(0, y, m + k) == "" or abs(k) > 1:
                    put(0, y, m + k, "spruce_log", axis="z")
                if abs(k) > 1:
                    drop = 4 - (abs(k) * 2) // half
                    for h in range(1, drop + 1):
                        bow = (h - 1) // 2
                        put(1 + bow, y - h + (1 if h == 1 and False else 0), m + k, "red_wool" if (abs(k) // 3) % 2 else "white_wool")
                    put(1, y, m + k, BEAM)
            for k in (-half, half):
                put(0, y - 1, m + k, "lantern", hanging="true")
        # Escada para o cesto: chega-se a tudo.
        for y in range(MAIN + 1, 31):
            put(-2, y, m, "ladder", facing="west")
        put(-3, 31, m, None)
        put(-2, 31, m, None)
        for k in range(1, 5):
            put(0, 45, m + k, "black_wool"), put(0, 44, m + k, "white_wool" if k in (2, 3) else "black_wool"), put(0, 46, m + k, "black_wool")
        # Estais de corrente ate a amurada.
        for side in (-1, 1):
            x0 = hull(m) - 1
            for n in range(0, 23):
                x = round(side * (3 + (x0 - 3) * n / 22))
                y = 30 - n
                if y > MAIN + 1 and not name(x, y, m + 2):
                    put(x, y, m + 2, "chain", axis="y")


def table(x, y, z, seats="xz", food=0):
    """Mesa redonda de toalha branca com lampiao; as cadeiras sao de verdade (Create Interiors)."""
    if any(name(x + a, y, z + b) or name(x + a, y + 1, z + b) for a in range(-2, 3) for b in range(-2, 3)):
        return False
    if any(not name(x + a, y - 1, z + b) for a in range(-2, 3) for b in range(-2, 3)):
        return False
    for a in (-1, 0, 1):
        for b in (-1, 0, 1):
            put(x + a, y, z + b, "white_wool" if a or b else BEAM)
            put(x + a, y + 1, z + b, "white_carpet")
    put(x, y, z, "white_wool")
    put(x, y + 1, z, "lantern")
    dish = ["farmersdelight:roast_chicken_block", "farmersdelight:honey_glazed_ham_block", "farmersdelight:shepherds_pie_block", "farmersdelight:gleaming_salad_block", "cake", "farmersdelight:rice_roll_medley_block"]
    if food:
        d = dish[food % len(dish)]
        put(x + 1, y + 1, z + 1, d, **({} if d == "cake" else {"facing": "north"}))
    put(x - 1, y + 1, z + 1, "supplementaries:goblet")
    if "x" in seats:
        put(x + 2, y, z, "interiors:red_chair", facing="west"), put(x - 2, y, z, "interiors:red_chair", facing="east")
    if "z" in seats:
        put(x, y, z + 2, "interiors:red_chair", facing="north"), put(x, y, z - 2, "interiors:red_chair", facing="south")
    MARKS.setdefault("tables", []).append((x, y, z))
    return True


def dining():
    n = 0
    y = MAIN + 1
    for x, z in ((-12, -16), (12, -16), (-6, -21), (6, -21), (-15, -9), (15, -9), (-19, -3), (-14, 0), (15, 6), (-15, 7), (-19, 4), (10, -11), (-10, -10), (19, -5), (19, 5)):
        n += table(x, y, z, food=n + 1)
    # Lustres de duas alturas.
    for x, z in ((0, -14), (-13, -4), (13, -4)):
        box(x, x, MEZZ + 2, ROOF - 1, z, z, "chain", axis="y")
        for a in range(-2, 3):
            for b in range(-2, 3):
                if abs(a) + abs(b) in (2, 3) and max(abs(a), abs(b)) == 2 or (a == 0 or b == 0):
                    put(x + a, MEZZ + 2, z + b, "spruce_fence" if a or b else BEAM)
                if max(abs(a), abs(b)) == 2 and abs(a) != abs(b) and 0 in (a, b):
                    put(x + a, MEZZ + 1, z + b, "lantern", hanging="true")
                    put(x + a, MEZZ + 3, z + b, "lantern")
    # Mezanino e salao reservado.
    y = MEZZ + 1
    for k in range(16):
        a = k * pi / 8 + pi / 16
        x, z = round((RX - 4) * cos(a) * .99), round((RZ - 4.5) * sin(a))
        table(x, y, z, seats="z" if abs(x) > abs(z) else "x", food=k % 3)
    for x, z in ((-8, 18), (0, 21), (8, 18)):
        table(x, y, z, food=3)
    # Palco com gramofone no salao reservado e bar no fundo.
    for x in range(-6, 7):
        if not name(x, y, 25) and name(x, MEZZ, 25):
            put(x, y, 25, "farmersdelight:spruce_cabinet", facing="north")
    # Terraco.
    y = ROOF + 1
    for k in range(12):
        a = k * pi / 6 + pi / 12
        table(round(13 * cos(a)), y, round(13 * sin(a)), food=k % 2)
    # Conves da proa e da popa.
    y = MAIN + 1
    for z in (-41, 41):
        for x in (-12, 12):
            table(x, y, z, food=1)
    for x in (-7, 7):
        for z in (-34, 34):
            table(x, y, z)


def kitchen():
    """Cozinha aberta para o salao, com coifas, fogoes, ilhas e duas portas de vaivem."""
    y = MAIN + 1
    disk = lambda x, z: oval(x, z, RX - .8, RZ - .8) < 1
    for x in range(-RX, RX + 1):
        for z in range(13, RZ):
            if disk(x, z):
                put(x, MAIN, z, "polished_diorite" if (x + z) % 2 else "polished_andesite")
    # Divisoria com passa-pratos largo.
    for x in range(-RX, RX + 1):
        if not disk(x, 13):
            continue
        for yy in range(MAIN + 1, MEZZ):
            gap = abs(x) <= 9 and MAIN + 2 <= yy <= MAIN + 4
            opening = abs(x) in (12, 13) and yy <= MAIN + 3
            put(x, yy, 13, None if gap or opening else BEAM if abs(x) in (10, 11, 14) or yy == MEZZ - 1 else "spruce_planks" if yy == MAIN + 1 else "white_concrete")
        if abs(x) <= 9:
            put(x, MAIN + 1, 13, "farmersdelight:spruce_cabinet", facing="north") if x % 3 else put(x, MAIN + 1, 13, BEAM)
    for x in (-8, -5, -2, 1, 4, 7):
        put(x, MAIN + 2, 13, ("farmersdelight:roast_chicken_block", "cake", "farmersdelight:stuffed_pumpkin_block", "farmersdelight:rice_roll_medley_block", "farmersdelight:shepherds_pie_block", "farmersdelight:honey_glazed_ham_block")[(x + 8) // 3], **({} if x == -5 else {"facing": "north"}))
    # Duas ilhas de trabalho.
    for c in (-6, 6):
        for x in range(c - 3, c + 4):
            put(x, y, 17, "farmersdelight:stove" if x in (c - 2, c, c + 2) else "smooth_stone", **({"facing": "north", "lit": "true"} if x in (c - 2, c, c + 2) else {}))
            put(x, y, 18, "smooth_stone")
        for x, m in ((c - 2, "farmersdelight:cooking_pot"), (c, "farmersdelight:skillet"), (c + 2, "farmersdelight:cooking_pot")):
            put(x, y + 1, 17, m, facing="north", support="false" if "skillet" in m else "none")
        put(c - 1, y + 1, 18, "farmersdelight:cutting_board", facing="north")
        put(c + 1, y + 1, 18, "farmersdelight:cutting_board", facing="north")
        put(c + 3, y + 1, 18, "supplementaries:jar")
        # Coifa.
        for x in range(c - 3, c + 4):
            for z in (16, 17, 18, 19):
                put(x, MEZZ - 1, z, "deepslate_tiles")
        box(c - 2, c + 2, MEZZ - 2, MEZZ - 2, 17, 18, "deepslate_tile_slab", type="top")
        for x in (c - 3, c + 3):
            put(x, MEZZ - 2, 16, "lantern", hanging="true")
    # Linha de fogoes, pias e prateleiras na parede do fundo.
    for x in range(-14, 15):
        zs = [z for z in range(14, RZ + 1) if disk(x, z) and not name(x, y, z)]
        if not zs or abs(x) <= 2:
            continue
        z = max(zs)
        m, p = [("farmersdelight:stove", {"facing": "north", "lit": "true"}), ("smoker", {"facing": "north"}), ("water_cauldron", {"level": "3"}), ("farmersdelight:spruce_cabinet", {"facing": "north"}), ("blast_furnace", {"facing": "north"}), ("barrel", {"facing": "up"})][x % 6]
        put(x, y, z, m, **p)
        if x % 6 == 3:
            put(x, y + 1, z, "farmersdelight:cutting_board", facing="north")
        if x % 2 and name(x, y + 2, z + 1) not in ("", "glass", "yellow_stained_glass"):
            put(x, y + 2, z, "supplementaries:item_shelf", facing="north")
    for x, z, m in ((-17, 16, "farmersdelight:tomato_crate"), (-17, 17, "farmersdelight:cabbage_crate"), (-16, 18, "farmersdelight:onion_crate"), (17, 16, "farmersdelight:carrot_crate"), (17, 17, "farmersdelight:potato_crate"), (16, 18, "farmersdelight:rice_bag")):
        if not name(x, y, z):
            put(x, y, z, m)
    for x in (-10, 0, 10):
        put(x, MEZZ - 1, 21, "chain", axis="y"), put(x, MEZZ - 2, 21, "lantern", hanging="true")
    # Mesa do peixe do dia, onde a cozinha recebe a pesca.
    put(0, y, 16, "fletching_table")
    put(0, y + 1, 16, None)


def service():
    """Conves de servico: corredor central vermelho e catorze comodos, todos com porta e uso."""
    y = 1
    for z in range(-44, 45):
        for x in (-3, 3):
            for yy in range(1, MAIN):
                put(x, yy, z, "dark_oak_planks" if yy <= 2 else BEAM if yy == MAIN - 1 or z % 6 == 0 else TEAL)
        for x in range(-2, 3):
            put(x, 0, z, "red_wool" if abs(x) < 2 else "dark_oak_planks")
        if z % 6 == 3:
            put(0, MAIN - 1, z, "lantern", hanging="true")
    cuts = [-44, -27, -17, -6, 6, 17, 27, 44]
    roles = {(-1, 0): "tripulacao", (1, 0): "tripulacao", (-1, 1): "hospede", (1, 1): "hospede", (-1, 2): "barbatana", (1, 2): "hospede", (-1, 3): "despensa", (1, 3): "adega",
             (-1, 4): "lavanderia", (1, 4): "despensa", (-1, 5): "enfermaria", (1, 5): "jogos", (-1, 6): "maquinas", (1, 6): "maquinas"}
    for i, (a, b) in enumerate(zip(cuts, cuts[1:])):
        for side in (-1, 1):
            role = roles[side, i]
            for z in (a, b):
                for x in range(4, hull(z) - 0):
                    for yy in range(1, MAIN):
                        if (side * x, yy, z) not in B:
                            put(side * x, yy, z, "spruce_planks" if yy < 5 else BEAM)
            c = (a + b) // 2
            if role == "barbatana":
                c = -1
            if i in (0, 6):
                c = -30 if i == 0 else 30
            for yy in (1, 2):
                put(side * 3, yy, c, None)
            door(side * 3, 1, c, "west" if side < 0 else "east", "left")
            furnish(role, side, a + 1, b - 1, c)
    # Fechos das pontas.
    for z in (-44, 44):
        for x in range(-2, 3):
            for yy in range(1, MAIN):
                put(x, yy, z, "dark_oak_planks" if yy < 3 else TEAL)
    # Escadas para o conves principal: uma na proa e outra na popa.
    for end in (-1, 1):
        for n in range(1, MAIN + 1):
            z = end * (31 + n)
            for x in range(-2, 3):
                put(x, n, z, "spruce_stairs", facing="south" if end > 0 else "north")
                for yy in range(1, n):
                    put(x, yy, z, OAK)
                for yy in range(n + 1, n + 4):
                    if yy >= MAIN - 1 or yy > n:
                        put(x, yy, z, None)
        for z in range(31, 38):
            for x in (-3, 3):
                if z < 38:
                    put(x, MAIN, end * z, BEAM), put(x, MAIN + 1, end * z, "crimson_fence")
        for x in range(-3, 4):
            put(x, MAIN + 1, end * 31, "crimson_fence") if abs(x) else put(x, MAIN + 1, end * 31, BEAM)
            put(x, MAIN, end * 31, BEAM)
        # Atras da escada o corredor vira armario de limpeza: cheio, sem vao morto.
        for z in range(38, 44):
            for x in range(-2, 3):
                for yy in range(1, MAIN):
                    put(x, yy, end * z, "barrel" if yy < 4 and (x + z + yy) % 3 else "spruce_planks", **({"facing": "up"} if yy < 4 and (x + z + yy) % 3 else {}))
    for end in (-1, 1):
        for z in range(38, 45):
            pass


def furnish(role, side, a, b, c):
    out = lambda z: hull(z) - 2
    F = "west" if side > 0 else "east"          # olhando para o corredor
    O = "east" if side > 0 else "west"
    s = lambda x: side * x

    def at(x, y, z, m, **p):
        if (s(x), y, z) not in B and abs(z - c) > (0 if x > 5 else 1):
            put(s(x), y, z, m, **p)

    floor = {"tripulacao": "spruce_planks", "hospede": "oak_planks", "despensa": "polished_andesite", "adega": "spruce_planks", "lavanderia": "polished_diorite", "enfermaria": "smooth_quartz", "jogos": "dark_oak_planks", "maquinas": "polished_deepslate", "barbatana": "stripped_spruce_wood"}[role]
    for z in range(a, b + 1):
        for x in range(4, hull(z)):
            if name(s(x), 0, z) == OAK:
                put(s(x), 0, z, floor)
    for z in (a + 2, b - 2):
        at(8, MAIN - 1, z, "lantern", hanging="true")
        at(16, MAIN - 1, z, "lantern", hanging="true")
    if role == "tripulacao":
        for x in range(6, out(a) - 1, 4):
            for z, f, dz in ((a, "north", 1), (b, "south", -1)):
                for yy in (1, 3):
                    at(x, yy, z + dz, "blue_bed", facing=f, part="foot"), at(x, yy, z, "blue_bed", facing=f, part="head")
                for zz in (z, z + dz):
                    at(x, 2, zz, "spruce_slab", type="top")
                at(x + 1, 1, z, "chest", facing="south" if dz > 0 else "north")
                for yy in (1, 2, 3):
                    at(x + 1, yy, z + dz, "ladder", facing="west" if True else "east") if False else None
                at(x + 1, 3, z, "supplementaries:sconce_wall", facing="south" if dz > 0 else "north", lit="true")
        for zz in range(c - 1, c + 2):
            for x in range(5, out(c) - 1):
                put(s(x), 0, zz, "red_wool")
    elif role == "hospede":
        for z, f, dz in ((a + 1, "north", 1), (b - 1, "south", -1)):
            for x in (9, 13):
                at(x, 1, z, "blue_bed" if x == 9 else "white_bed", facing=f, part="foot"), at(x, 1, z - dz, "blue_bed" if x == 9 else "white_bed", facing=f, part="head")
            at(11, 1, z - dz, "farmersdelight:spruce_cabinet", facing="south" if dz > 0 else "north"), at(11, 2, z - dz, "furniture:lamp_red")
            at(7, 1, z - dz, "chest", facing="south" if dz > 0 else "north"), at(15, 1, z - dz, "bookshelf"), at(15, 2, z - dz, "flower_pot")
        for zz in range(c - 1, c + 2):
            for x in range(7, 16):
                put(s(x), 0, zz, "light_blue_wool" if abs(zz - c) else "blue_wool")
        at(18, 1, c, "white_wool"), at(18, 2, c, "white_carpet"), at(17, 1, c, "interiors:blue_chair", facing=O)
    elif role in ("despensa", "adega"):
        goods = ["farmersdelight:tomato_crate", "farmersdelight:cabbage_crate", "farmersdelight:onion_crate", "farmersdelight:carrot_crate", "farmersdelight:beetroot_crate", "farmersdelight:potato_crate", "farmersdelight:rice_bag", "melon", "pumpkin"]
        for x in range(6, out((a + b) // 2) - 1):
            for z in (a, b):
                for yy in (1, 2, 3):
                    if role == "adega":
                        at(x, yy, z, "barrel", facing="south" if z == a else "north")
                    else:
                        at(x, yy, z, goods[(x * 3 + yy * 5 + z) % 9] if (x + yy) % 4 else "barrel", **({} if (x + yy) % 4 else {"facing": "up"}))
        for x in range(9, out(c) - 3, 2):
            at(x, 1, a + 3, "barrel", facing="up"), at(x, 1, b - 3, "barrel" if role == "adega" else "farmersdelight:rice_bale", facing="up")
            at(x, 2, a + 3, "supplementaries:goblet" if role == "adega" else "supplementaries:jar")
    elif role == "lavanderia":
        for x in range(6, out(c) - 1, 2):
            at(x, 1, a, "water_cauldron", level="3"), at(x, 1, b, "barrel", facing="up"), at(x, 2, b, ("white_wool", "light_blue_wool", "red_wool")[x % 3])
        for x in range(8, out(c) - 1):
            at(x, 4, c + 3, "oak_fence"), at(x, 3, c + 3, "white_wool" if x % 3 else "red_wool")
    elif role == "enfermaria":
        for x in range(7, out(c) - 1, 3):
            at(x, 1, a + 1, "white_bed", facing="north", part="foot"), at(x, 1, a, "white_bed", facing="north", part="head"), at(x + 1, 1, a, "farmersdelight:spruce_cabinet", facing="south")
        for x, m in ((7, "brewing_stand"), (9, "cauldron"), (11, "bookshelf"), (13, "chest")):
            at(x, 1, b, m, **({"facing": "north"} if m == "chest" else {}))
    elif role == "jogos":
        for x in (9, 15):
            for aa in (-1, 0, 1):
                for bb in (-1, 0, 1):
                    at(x + aa, 1, c + bb, "green_wool" if aa or bb else "spruce_planks")
            at(x, 2, c, "lantern")
            at(x, 1, c - 2, "interiors:red_chair", facing="south"), at(x, 1, c + 2, "interiors:red_chair", facing="north")
        for x in range(6, 14):
            at(x, 1, b, "farmersdelight:spruce_cabinet", facing="north"), at(x, 2, b, "supplementaries:goblet" if x % 2 else "supplementaries:jar")
        at(7, 1, a, "jukebox"), at(9, 1, a, "note_block"), at(11, 1, a, "supplementaries:globe", facing="south"), at(8, 3, a, "supplementaries:blackboard", facing="south")
    elif role == "maquinas":
        for x in range(6, out(c) - 1, 3):
            at(x, 1, b, "create:fluid_tank", bottom="true", top="false", shape="window"), at(x, 2, b, "create:fluid_tank", bottom="false", top="true", shape="window")
            at(x + 1, 1, b, "create:andesite_casing"), at(x + 1, 2, b, "create:copper_casing")
        for x in (7, 11, 15):
            at(x, 3, c, "create:large_cogwheel", axis="z") if x <= out(c) - 2 else None
            at(x + 1, 1, a, "barrel", facing="up"), at(x, 1, a, "stonecutter", facing="south"), at(x + 2, 1, a, "create:railway_casing")
        at(9, 1, c + 2, "blast_furnace", facing="north", lit="true"), at(10, 1, c + 2, "blast_furnace", facing="north", lit="true"), at(9, 2, c + 2, "bricks"), at(10, 2, c + 2, "bricks")
        for yy in (3, 4, 5):
            at(9, yy, c + 2, "bricks")
    elif role == "barbatana":
        for x, z, m, p in ((8, a, "barrel", {"facing": "up"}), (9, a, "barrel", {"facing": "up"}), (10, a, "chest", {"facing": "south"}), (12, a, "loom", {"facing": "south"}), (14, a, "crafting_table", {}), (8, b, "barrel", {"facing": "up"}), (10, b, "smoker", {"facing": "north"}), (12, b, "chest", {"facing": "north"}), (14, b, "composter", {})):
            at(x, 1, z, m, **p)
        for x in range(5, hull(0) - 1):
            put(s(x), 0, -1, "red_wool"), put(s(x), 0, 0, "red_wool")


def finish():
    # Volumes fechados que ninguem alcanca viram madeira macica: nada de sala perdida.
    outside = {(X + 1, BOTTOM - 1, 0)}
    q = deque(outside)
    while q:
        x, y, z = q.popleft()
        for a, b, c in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            p = x + a, y + b, z + c
            if abs(p[0]) > X + 1 or abs(p[2]) > Z + 1 or not BOTTOM - 1 <= p[1] <= TOP + 1 or p in outside:
                continue
            m = B.get(p)
            if m and (m[0] not in SOFT):
                continue
            outside.add(p)
            q.append(p)
    MARKS["outside"] = outside
    seen = reachable()
    lost = 0
    body = {(x, y, z) for x in range(-X, X + 1) for y in range(BOTTOM, TOP + 1) for z in range(-Z, Z + 1)} - outside - set(B)
    air = set(body)
    while air:
        first = air.pop()
        group, q = [first], deque([first])
        while q:
            x, y, z = q.popleft()
            for a, b, c in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
                p = x + a, y + b, z + c
                if p in air:
                    air.remove(p), group.append(p), q.append(p)
        if not any(p in seen for p in group):
            lost += len(group)
            for p in group:
                put(*p, "spruce_planks" if p[1] < 0 else "white_concrete")
    print("celulas mortas preenchidas:", lost)
    # Ligacoes de cercas e vidros.
    for (x, y, z), (n, p) in list(B.items()):
        if n.endswith("_fence"):
            c = {}
            for d, a, b in (("east", 1, 0), ("west", -1, 0), ("south", 0, 1), ("north", 0, -1)):
                m = name(x + a, y, z + b)
                c[d] = "true" if m and (m.endswith("_fence") or solid(m)) else "false"
            put(x, y, z, n, **c)
        elif n == "ladder":
            pass


SOFT = {"lantern", "chain", "ladder", "oak_fence", "spruce_fence", "crimson_fence", "white_carpet", "red_carpet", "supplementaries:sconce_wall", "supplementaries:goblet", "supplementaries:jar", "crimson_slab", "flower_pot", "spruce_stairs", "crimson_stairs", "quartz_stairs", "spruce_slab"}


def solid(m):
    return bool(m) and m not in SOFT and not m.endswith(("_door", "_bed")) and ":" not in m


def reachable():
    """Anda a partir do cais e da boca: sobe um bloco por vez e usa escada de mao."""
    def free(p):
        n = name(*p)
        return n in ("", "red_carpet", "ladder", "supplementaries:sconce_wall", "chain") or n.endswith("_door")

    def stand(p):
        if not free(p) or not free((p[0], p[1] + 1, p[2])):
            return False
        n = name(p[0], p[1] - 1, p[2])
        return bool(n) and not n.endswith("_fence") and n not in ("lantern", "chain", "supplementaries:goblet") or name(*p) == "ladder" or n == "ladder"

    start = [p for p in ((42, 1, 0), (0, 1, -68), (-36, 1, 3)) if stand(p)]
    assert len(start) == 3, start
    seen = {start[0]}
    MARKS["starts"] = start
    q = deque(seen)
    while q:
        x, y, z = q.popleft()
        for a, b, c in [(i, k, j) for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)) for k in (0, 1, -1, -2, -3)] + [(0, 1, 0), (0, -1, 0)]:
            p = x + a, y + b, z + c
            if p in seen or abs(p[0]) > X or abs(p[2]) > Z or not stand(p):
                continue
            if b == 1 and a | c and not free((x, y + 2, z)):
                continue
            if b < 0 and any(not free((p[0], yy, p[2])) for yy in range(p[1], y + 2)):
                continue
            seen.add(p)
            q.append(p)
    return seen


def check():
    seen = reachable()
    for p in MARKS["starts"]:
        assert p in seen, ("ponto de chegada isolado", p)
    want = {"salao": (0, MAIN + 1, -12), "cozinha": (0, MAIN + 1, 20), "mezanino": MARKS["bridge"], "terraco": MARKS["terrace"], "passarela": (16, ROOF + 8, 1), "varanda": (0, ROOF + 1, 22),
            "cesto da proa": (-2, 31, -41), "cesto da popa": (-2, 31, 41), "proa": (8, MAIN + 1, -44), "popa": (8, MAIN + 1, 44), "zeff": (MARKS["zeff"][0], HAT + 1, MARKS["zeff"][1]), "corredor": (0, 1, 0)}
    cuts = [-44, -27, -17, -6, 6, 17, 27, 44]
    for i, (a, b) in enumerate(zip(cuts, cuts[1:])):
        for side in (-1, 1):
            want[f"comodo {i} {side}"] = (side * 6, 1, {0: -30, 6: 30}.get(i, (a + b) // 2) if (side, i) != (-1, 2) else -1)
    bad = {k: v for k, v in want.items() if v not in seen}
    # Buracos: com as portas fechadas, o ar do servico e o do salao nao podem chegar ao lado de fora.
    for start, lo, hi, limit in (((0, 1, 0), 1, MAIN - 1, lambda x, z: abs(x) > hull(z) or abs(z) > 45), ((0, MAIN + 1, -12), MAIN + 1, ROOF - 1, lambda x, z: oval(x, z, RX + 1, RZ + 1) > 1)):
        flood, q = {start}, deque([start])
        while q:
            x, y, z = q.popleft()
            for a, b, c in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
                p = x + a, y + b, z + c
                m = name(*p)
                if p in flood or not lo <= p[1] <= hi or m and m not in SOFT:
                    continue
                flood.add(p)
                if not limit(p[0], p[2]):
                    q.append(p)
        holes = sorted(p for p in flood if limit(p[0], p[2]))
        print("buracos na parede", len(holes), holes[:6])
        bad.update({} if not holes else {"parede furada": holes[0]})
    print("alcancados", len(seen), "faltam", bad)
    # Superficies andaveis cobertas que ficaram de fora.
    lone = Counter()
    for (x, y, z), (n, _) in B.items():
        p = (x, y + 1, z)
        if p in B or (x, y + 2, z) in B or p in MARKS["outside"] or p in seen or not solid(n):
            continue
        lone[y] += 1
    print("pisos internos sem acesso por altura", dict(lone))
    return not bad


def preview(path):
    from PIL import Image, ImageDraw
    pal = {OAK: (184, 148, 95), "spruce_planks": (115, 85, 49), BEAM: (120, 90, 52), RED: (126, 58, 86) if False else (122, 40, 50), WHITE: (236, 230, 223), GOLD: (225, 165, 40), TEAL: (83, 163, 134), "glass": (190, 220, 235), "yellow_stained_glass": (240, 210, 90),
           "red_terracotta": (143, 61, 47), "orange_terracotta": (205, 95, 40), "white_concrete": (225, 228, 230), "white_wool": (240, 240, 240), "red_wool": (165, 40, 35), "red_concrete": (142, 33, 33), "black_concrete": (15, 15, 20), "black_wool": (20, 20, 25), "lantern": (255, 200, 90),
           "crimson_fence": (110, 35, 50), "dark_prismarine": (45, 85, 72), "quartz_bricks": (228, 222, 214), "light_gray_concrete": (170, 170, 165), "spruce_stairs": (115, 85, 49), "dark_oak_planks": (66, 43, 20), "quartz_stairs": (225, 220, 212)}
    ims = []
    for view in ("aereo", "proa", "corte"):
        W, H, k = 1300, 760, 4.4
        im = Image.new("RGB", (W, H), (40, 95, 160))
        d = ImageDraw.Draw(im)
        cells = B if view != "corte" else {p: v for p, v in B.items() if p[0] >= 0}
        out = []
        for (x, y, z), (n, _) in cells.items():
            if all((x + a, y + b, z + c) in cells for a, b, c in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, 0, 1), (0, 0, -1))):
                continue
            if view in ("aereo", "corte"):
                sx, sy, dep = z * 1.0, -y * .78 - x * .62, -x * .78 + y * .62
                if view == "corte":
                    sy, dep = -y * 1.0 - x * .25, -x + y * .2
            else:
                sx, sy, dep = -x * .86 + z * .5, -y * .92 + (-z * .86 - x * .5) * .38, (-z * .86 - x * .5) * .92 + y * .38
            out.append((dep, sx, sy, n, x, y, z))
        out.sort(key=lambda o: o[0])
        kk = 9 if view != "proa" else 8
        for dep, sx, sy, n, x, y, z in out:
            c = pal.get(n, (150, 110, 70))
            top = (x, y + 1, z) not in cells
            f = 1.0 if top else .78
            if y < 0:
                f *= .55
            c = tuple(int(v * f) for v in c)
            u, v = W / 2 + sx * kk, H * (.62 if view != "corte" else .8) + sy * kk
            d.rectangle((u - kk / 2, v - kk / 2, u + kk / 2, v + kk / 2), fill=c)
        ims.append(im)
    sheet = Image.new("RGB", (1300, 760 * 3))
    for i, im in enumerate(ims):
        sheet.paste(im, (0, 760 * i))
    sheet.save(path)


def mirror():
    """A porta social fica a bombordo, como na vista aerea do autor: proa a esquerda de quem chega."""
    swap = {"east": "west", "west": "east", "left": "right", "right": "left"}
    old = dict(B)
    B.clear()
    for (x, y, z), (n, props) in old.items():
        p = {swap.get(k, k) if n.endswith("_fence") else k: swap.get(v, v) if k in ("facing", "hinge") else v for k, v in props}
        put(-x, y, z, n, **p)


def boat(kind, wool, wood):
    """Barcos de fregues: bote a remo, veleirinho e barca de carga. y=0 e a quilha, a agua chega a y=1."""
    b = {}
    half, long, mast = {"bote": (1, 3, 0), "veleiro": (2, 6, 11), "barca": (3, 9, 15)}[kind]
    def w(z):
        return int(round(half * sqrt(max(0, 1 - (z / (long + .6)) ** 4)))) if z < 0 else half if z < long else half - (1 if half > 1 else 0)
    deck = 1 if kind == "bote" else 2 if kind == "veleiro" else 2
    for z in range(-long, long + 1):
        for x in range(-w(z), w(z) + 1):
            edge = abs(x) == w(z) or z in (-long, long) or abs(x) > w(max(-long, z - 1))
            b[x, 0, z] = (wood + "_planks", {}) if abs(x) < half or half == 1 else (wood + "_planks", {})
            for y in range(1, deck + 2):
                if edge:
                    b[x, y, z] = ((wood + "_planks", {}) if y < deck + 1 else ("stripped_" + wood + "_log", {"axis": "z"}))
                else:
                    b[x, y, z] = ("air", {})
            if not edge:
                b[x, deck - (1 if kind == "bote" else 1), z] = (wood + "_planks", {})
        if kind != "bote" and z == -long:
            b[0, deck + 2, z] = (wood + "_fence", {})
            b[0, deck + 3, z] = ("lantern", {})
    if kind == "bote":
        b[0, 1, 1] = (wood + "_slab", {"type": "bottom"})
        b[0, 1, -2] = ("barrel", {"facing": "up"})
        b[0, 1, 2] = ("lantern", {})
    else:
        m = -1 if kind == "veleiro" else -2
        for y in range(deck, mast + 1):
            b[0, y, m] = ("stripped_spruce_log", {})
        top = mast - 1
        span = half + 2
        for x in range(-span, span + 1):
            b[x, top, m - 1] = ("spruce_fence", {"east": "true", "west": "true"})
            for y in range(deck + 4, top):
                belly = 1 if deck + 4 < y < top - 1 else 0
                b[x, y, m - 1 - belly] = ("white_wool" if x % 2 else wool, {})
        b[0, mast + 1, m] = (wool, {})
        b[0, mast + 1, m + 1] = (wool, {})
        for z in (long - 2, long - 1):
            b[1 - half + (z % 2), deck, z] = ("barrel", {"facing": "up"})
        b[half - 1, deck, long - 1] = ("lantern", {})
        if kind == "barca":
            for z in range(3, 8):
                for x in range(-2, 3):
                    b[x, deck + 4, z] = (wood + "_slab", {"type": "bottom"})
                    if abs(x) == 2 and z in (3, 7):
                        for y in range(deck + 2, deck + 4):
                            b[x, y, z] = (wood + "_fence", {})
            b[0, deck, 5] = ("crafting_table", {})
            b[-1, deck, -6] = ("hay_block", {})
            b[1, deck, -5] = ("melon", {})
    return b


FLEET = [("bote", "red_wool", "oak"), ("veleiro", "red_wool", "spruce"), ("veleiro", "light_blue_wool", "oak"), ("veleiro", "yellow_wool", "dark_oak"), ("barca", "lime_wool", "spruce"), ("barca", "orange_wool", "oak"), ("bote", "red_wool", "spruce")]


def pack(cells, nb):
    lo = [min(p[i] for p in cells) for i in range(3)]
    size = [max(p[i] for p in cells) - lo[i] + 1 for i in range(3)]
    palette, ids, pos, states = [], {}, [], []
    for (x, y, z), (n, props) in sorted(cells.items(), key=lambda e: (e[0][2], e[0][1], e[0][0])):
        key = n, tuple(sorted(props.items()))
        if key not in ids:
            ids[key] = len(palette)
            tag = nb.Compound({"Name": nb.String("minecraft:" + n)})
            if props:
                tag["Properties"] = nb.Compound({k: nb.String(v) for k, v in props.items()})
            palette.append(tag)
        pos.append(x - lo[0] + size[0] * (z - lo[2] + size[2] * (y - lo[1])))
        states.append(ids[key])
    return nb.Compound({"size": nb.IntArray(size), "palette": nb.List[nb.Compound](palette), "pos": nb.IntArray(pos), "states": nb.IntArray(states)})


def glow():
    """Luz de ambiente dentro de casa: bloco invisivel do proprio jogo, onde ha teto."""
    n = 0
    for x in range(-36, 37, 5):
        for z in range(-50, 51, 5):
            for y in (3, MAIN + 4, MEZZ + 4, ROOF + 4, HAT + 4):
                if (x, y, z) in B or not any((x, k, z) in B for k in range(y + 1, y + 16)) or not any((x, k, z) in B for k in range(y - 5, y)):
                    continue
                put(x, y, z, "light", level="13", waterlogged="false")
                n += 1
    print(n, "luzes de ambiente")


def life(path):
    """Mesas, postos e salas para a gente do restaurante, ja no lado espelhado."""
    import json
    seats = []
    for x, y, z in MARKS["tables"]:
        c = [[-x + a, y, z + b] for a, b in ((2, 0), (-2, 0), (0, 2), (0, -2)) if name(-x + a, y, z + b) == "interiors:red_chair"]
        if c:
            seats.append({"m": [-x, y, z], "c": c})
    def spot(x, y, z):
        for r in range(0, 5):
            for a in range(-r, r + 1):
                for b in range(-r, r + 1):
                    p = (x + a, y, z + b)
                    if max(abs(a), abs(b)) == r and p not in B and (p[0], y + 1, p[2]) not in B and solid(name(p[0], y - 1, p[2])):
                        return list(p)
        raise ValueError((x, y, z))
    y = MAIN + 1
    out = {"mesas": seats, "cozinha": [spot(*p) for p in ((-7, y, 20), (-5, y, 15), (6, y, 20), (5, y, 15), (-12, y, 21), (12, y, 21))], "dono": spot(1, y, 21), "balcao": [spot(*p) for p in ((-8, y, 11), (-4, y, 11), (4, y, 11), (8, y, 11), (0, y, 11), (-11, y, 10))],
           "porta": spot(-21, y, 3), "cais": spot(-42, 1, 0), "musica": spot(3, MEZZ + 1, 22), "conves": [spot(*p) for p in ((6, y, -44), (-34 + 6, y, 10), (0, ROOF + 1, 22))], "peixe": [0, y, 16]}
    Path(path).write_text(json.dumps(out), encoding="utf-8")
    print(len(seats), "mesas com", sum(len(s["c"]) for s in seats), "cadeiras")


def export(destination):
    import nbtlib as nb
    palette, ids, cells, states = [], {}, [], []
    for (x, y, z), state in sorted(B.items(), key=lambda e: (e[0][2], e[0][1], e[0][0])):
        if state not in ids:
            ids[state] = len(palette)
            n, props = state
            tag = nb.Compound({"Name": nb.String(n if ":" in n else "minecraft:" + n)})
            if props:
                tag["Properties"] = nb.Compound({k: nb.String(v) for k, v in props})
            palette.append(tag)
        w, l = 2 * X + 1, 2 * Z + 1
        cells.append(x + X + w * (z + Z + l * (y - BOTTOM)))
        states.append(ids[state])
    data = nb.File({"baratie": nb.Compound({"size": nb.IntArray([2 * X + 1, TOP - BOTTOM + 1, 2 * Z + 1]), "palette": nb.List[nb.Compound](palette), "pos": nb.IntArray(cells), "states": nb.IntArray(states)})})
    for i, (kind, wool, wood) in enumerate(FLEET):
        data[f"barco_{i}"] = pack(boat(kind, wool, wood), nb)
    destination.parent.mkdir(parents=True, exist_ok=True)
    data.save(destination, gzipped=True)
    print(len(cells), "blocos", len(palette), "estados", len(MARKS["tables"]), "mesas")


if __name__ == "__main__":
    for step in (vessel, head, tail, hall, dock, spiral, terrace, hat, kitchen, service, signs, rigging, dining, finish):
        step()
    glow()
    ok = check()
    mirror()
    if len(sys.argv) > 2:
        preview(sys.argv[2])
    if ok:
        export(Path(sys.argv[1]))
        life(Path(__file__).parents[1] / "src/main/resources/data/tpirateswg/baratie.json")
    else:
        sys.exit("inacessivel")
