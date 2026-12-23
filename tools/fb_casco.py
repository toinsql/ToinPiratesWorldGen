"""Casco como o Sable Seas 0.5.0 ve: porao, linha da agua, borda, inclinacao e a menor fresta. Mesmas contas de HullInteriorMap e Hydrostatics.

Uso: python -X utf8 tools/fb_casco.py [navio...]
"""
import sys, math, collections
import numpy as np
D6 = ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1), (0, 1, 0), (0, -1, 0))
RAYS = ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (1, -1), (-1, 1), (-1, -1))
OPEN = ('carpet', 'torch', 'button', 'lever', 'air', 'rail', 'pressure', 'tripwire', 'candle', 'flower', 'wire', 'rope', 'banner', 'sign', 'cobweb', 'flower_pot', 'skull', 'head')
MASS = dict(mast=.28, yard=.24, sail_winch=.45, keel=1.5, ratlines=.09, hull_panel=.22, bulkhead=.25, bilge=.42, mast_band=.35, boom=.25, cleat=.15)
def name(s): return s.split('[')[0].split(':')[1]
def solid(s): n = name(s); return not (any(n.endswith(w) or w + '_' in n for w in OPEN) or n in ('lantern', 'soul_lantern'))
def props(s):
    """massa, altura ocupada (y0, y1), area ocupada"""
    n = name(s)
    if n in MASS: return MASS[n], 0, 1, 1 if n in ('hull_panel', 'bulkhead', 'keel') else .2
    if n.endswith('slab'):
        y = (0, 1) if 'type=double' in s else (.5, 1) if 'type=top' in s else (0, .5)
        stone = any(w in n for w in ('stone', 'brick')); return (1 if stone else .5) * (y[1] - y[0]) * (1 if stone else 1), *y, 1
    if n.endswith('stairs'): return 1 if 'brick' in n else .25, 0, 1, .75
    if any(w in n for w in ('fence', 'trapdoor', 'door', 'ladder', 'chain', 'lantern', 'bars', 'candle', 'carpet', 'sign', 'button')): return .25, 0, 1, .2
    if any(w in n for w in ('planks', 'log', 'wood', 'barrel', 'chest', 'bookshelf', 'crafting')): return .5, 0, 1, 1
    return 1, 0, 1, 1

class Hull:
    def __init__(h, ship):
        B = ship.B; P = np.array(list(B)); h.o = P.min(0) - 1; n = P.max(0) + 2 - h.o; S = np.zeros(n, bool)
        for k, s in B.items():
            if solid(s): S[tuple(np.array(k) - h.o)] = True
        h.S = S; low = np.zeros(n, bool); acc = np.zeros((n[0], n[2]), bool)
        for y in range(n[1]):
            low[:, y, :] = acc
            if y == 1 or y == 2:  # a camada logo acima do fundo aceita vizinho solido
                f = S[:, y - 1, :]; g = f.copy(); g[1:] |= f[:-1]; g[:-1] |= f[1:]; g[:, 1:] |= f[:, :-1]; g[:, :-1] |= f[:, 1:]
                if y == 2: low[:, y, :] |= g
            acc |= S[:, y, :]
        hits = np.zeros(n, int)
        for dx, dz in RAYS:
            # Varre no sentido contrario ao raio: ha solido adiante, ate 32 passos.
            far = np.full(n, 99); X = range(n[0]) if dx <= 0 else range(n[0] - 1, -1, -1); Z = range(n[2]) if dz <= 0 else range(n[2] - 1, -1, -1)
            for x in X:
                for z in Z:
                    a, b = x + dx, z + dz
                    if 0 <= a < n[0] and 0 <= b < n[2]: far[x, :, z] = np.where(S[a, :, b], 1, far[a, :, b] + 1)
            hits += far <= 32
        I = low & ~S & (hits >= 6)
        opened = np.ones((n[0], n[2]), bool)
        for y in range(n[1]):
            st = opened & ~S[:, y, :]; st[0] = st[-1] = True; st[:, 0] = st[:, -1] = True; st &= ~S[:, y, :]
            if y == 0: st = ~S[:, y, :]
            while True:
                g = st.copy(); g[1:] |= st[:-1]; g[:-1] |= st[1:]; g[:, 1:] |= st[:, :-1]; g[:, :-1] |= st[:, 1:]; g &= ~S[:, y, :]
                if (g == st).all(): break
                st = g
            I[:, y, :] |= ~S[:, y, :] & ~st; opened = st
        h.I = I; out = ~S & ~I; h.frestas = []
        for x, y, z in np.argwhere(I):
            for dx, dy, dz in D6:
                if out[x + dx, y + dy, z + dz]: h.frestas.append((y + 1 if dy > 0 else y if dy == 0 else y, (x, y, z), (dx, dy, dz)))
        h.frestas = sorted((float(y + h.o[1]), tuple(int(v) for v in np.array(p) + h.o), d) for y, p, d in h.frestas)
        cells = [(x + .5, y, y + 1, z + .5, 1.) for x, y, z in np.argwhere(I) + h.o]; m = 0; g = np.zeros(3)
        for (x, y, z), s in B.items():
            q, a, b, area = props(s); m += q; g += q * np.array((x + .5, y + (a + b) / 2, z + .5))
            if solid(s): cells.append((x + .5, y + a, y + b, z + .5, area))
        h.C = np.array(cells, float); h.m = m; h.g = g / m
        h.ns = ship.bow in 'ns'; h.solve()
    def dentro(h, k): q = tuple(int(k[i] - h.o[i]) for i in range(3)); return all(0 <= q[i] < h.S.shape[i] for i in range(3)) and bool(h.I[q])
    def solve(h, extra=0):
        x, a, b, z, A = h.C.T; lo, hi = a.min(), b.max(); m = h.m + extra
        for _ in range(40):
            w = (lo + hi) / 2
            if (np.clip(w - a, 0, b - a) * A).sum() < m: lo = w
            else: hi = w
        h.w = w; dv = np.clip(w - a, 0, b - a) * A; v = dv.sum(); X, Z = x - h.g[0], z - h.g[2]
        c = (w > a) & (w < b); ar = A[c]; bx, bz = (dv * X).sum(), (dv * Z).sum(); by = (dv * (a + np.clip(w - a, 0, b - a) / 2 - h.g[1])).sum()
        ix = (ar * (X[c] ** 2 + 1 / 12)).sum() - (ar * X[c]).sum() ** 2 / ar.sum(); iz = (ar * (Z[c] ** 2 + 1 / 12)).sum() - (ar * Z[c]).sum() ** 2 / ar.sum()
        h.ex, h.ez = bx, bz; h.f = ((ar * x[c]).sum() / ar.sum(), (ar * z[c]).sum() / ar.sum())
        mx, mz = (by + ix) / v, (by + iz) / v; h.gm, p = (mx, mz) if h.ns else (mz, mx); r, t = (bx, bz) if h.ns else (bz, bx)
        h.list = math.degrees(math.atan2(-r, v * h.gm)) if h.gm > 0 else 99; h.trim = math.degrees(math.atan2(-t, v * p)) if p > 0 else 99
        h.low = h.frestas[0][0] if h.frestas else 99; h.draft = w - a.min()
        h.total = (np.clip(h.low - a, 0, b - a) * A).sum()
    def line(h): return f'massa {h.m:.1f} linha {h.w:.2f} calado {h.draft:.2f} borda {h.low - h.w:.2f} reserva {h.total - h.m:.0f} GM {h.gm:.2f} banda {h.list:.1f} trim {h.trim:.1f} porao {int(h.I.sum())} frestas {len(h.frestas)}'

if __name__ == '__main__':
    import io, contextlib, fb_navios as nav
    with contextlib.redirect_stdout(io.StringIO()): r = nav.build()
    for s in r:
        if len(sys.argv) > 1 and s.id not in sys.argv[1:]: continue
        h = Hull(s); print(s.id, 'altura', h.o[1] + 1, h.line()); print('   mais baixas', h.frestas[:10], collections.Counter(f[0] for f in h.frestas[:300]).most_common(8))
