"""Calado de cada navio: compara o peso (tabela do Sable) com a agua deslocada camada por camada."""
import collections, fb_vazamento as v
def props(s):
    n = s.split('[')[0].split(':')[1]; d = 'type=double' in s
    if n.endswith('slab'): return ((.5, 1) if d else (.25, .5)) if not any(w in n for w in ('stone', 'brick')) else ((1, 1) if d else (.5, .5))
    if n.endswith('stairs'): return (.25, .5) if 'brick' not in n else (1, .5)
    if any(w in n for w in ('fence', 'trapdoor', 'door', 'ladder', 'chain', 'lantern', 'bars', 'candle', 'carpet')): return .25, .25
    if any(w in n for w in ('planks', 'log', 'wood', 'barrel', 'chest')): return .5, 1
    if n in ('mast', 'yard', 'sail_winch', 'keel', 'rudder', 'ratlines', 'cable_guide'): return .28, .3
    return 1, 1
def balance(ship):
    B = ship.B; mass = sum(props(s)[0] for s in B.values()); S = {p for p, s in B.items() if v.solid(s)}
    xs, ys, zs = zip(*B); out = []; total = 0; done = None
    for h in range(min(ys), 14):
        lo = (min(xs) - 1, min(ys) - 1, min(zs) - 1); hi = (max(xs) + 1, h, max(zs) + 1)
        seen = {lo}; q = collections.deque([lo])
        while q:
            p = q.popleft()
            for d in v.D:
                n = v.add(p, d)
                if n in seen or n in S or not all(lo[i] <= n[i] <= hi[i] for i in range(3)): continue
                seen.add(n); q.append(n)
        air = sum(1 for x in range(lo[0], hi[0] + 1) for y in range(lo[1], h + 1) for z in range(lo[2], hi[2] + 1) if (x, y, z) not in seen and (x, y, z) not in S)
        vol = air + sum(props(s)[1] for p, s in B.items() if p[1] <= h)
        out.append((h, round(vol))); 
        if done is None and vol >= mass: done = h if not total or vol == total else h - 1 + (mass - total) / (vol - total) + 0
        total = vol
    return mass, done, out
if __name__ == '__main__':
    import fb_navios as nav, io, contextlib
    with contextlib.redirect_stdout(io.StringIO()): r = nav.build()
    for s in r: m, d, o = balance(s); print(s.id, 'peso %.0f' % m, 'agua ate a camada', d, 'linha', nav.WATER[s.id], o)
