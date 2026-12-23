"""Porao seco: o menor conjunto de blocos que fecha o casco abaixo de uma altura (corte minimo entre o mar e o porao)."""
import collections
# O que nao barra a agua (BlockState.blocksMotion falso).
OPEN = ('carpet', 'torch', 'button', 'lever', 'air', 'rail', 'pressure', 'tripwire', 'candle', 'flower', 'wire', 'rope')
SIDE = ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1))
D = SIDE + ((0, 1, 0), (0, -1, 0))
add = lambda p, d: (p[0] + d[0], p[1] + d[1], p[2] + d[2])
def solid(s): return s is not None and not any(t in s.split('[')[0].split(':')[1] for t in OPEN)

def plugs(ship, top):
    B = ship.B; xs, ys, zs = zip(*B); lo = (min(xs) - 1, min(ys) - 1, min(zs) - 1); hi = (max(xs) + 1, top, max(zs) + 1)
    S = {p for p, s in B.items() if solid(s)}
    ok = lambda p: all(lo[i] <= p[i] <= hi[i] for i in range(3))
    def ray(p, d):
        while True:
            p = add(p, d)
            if p in S: return True
            if not ok(p): return False
    cells = {(x, y, z) for x in range(lo[0], hi[0] + 1) for y in range(lo[1], hi[1] + 1) for z in range(lo[2], hi[2] + 1)} - S
    inn = {p for p in cells if all(ray(p, d) for d in SIDE + ((0, -1, 0),))}
    # Miolo do porao: cercado dos quatro lados por porao ou casco.
    core = {p for p in inn if all(add(p, d) in inn or add(p, d) in S for d in SIDE)}
    sea = {p for p in cells if p[1] == lo[1] or p[0] in (lo[0], hi[0]) or p[2] in (lo[2], hi[2])}
    flow = set()  # pares (a, b): agua passando de a para b
    used = {}     # celula -> de onde veio
    INF = 10 ** 6
    for k in range(500):
        seen = {('o', p): None for p in sea}; q = collections.deque(seen); end = None
        while q and end is None:
            u = q.popleft(); t, p = u
            if t == 'o':  # saida da celula: vai para vizinhas, ou volta pelo proprio miolo se a celula esta em uso
                for d in D:
                    n = add(p, d)
                    if n not in cells or n in sea or (p, n) in flow: continue
                    v = ('c', n) if n in core else ('i', n)
                    if v in seen: continue
                    seen[v] = u
                    if v[0] == 'c': end = v; break
                    q.append(v)
                if end is None and p in used and ('i', p) not in seen: seen[('i', p)] = u; q.append(('i', p))
            else:  # entrada: atravessa se livre, ou desfaz o trecho de quem ja passou
                if p not in used:
                    if ('o', p) not in seen: seen[('o', p)] = u; q.append(('o', p))
                else:
                    b = used[p]
                    if b not in sea and ('o', b) not in seen: seen[('o', b)] = u; q.append(('o', b))
        if end is None: return sorted(p for t, p in seen if t == 'i' and ('o', p) not in seen), len(core)
        path = [end]
        while seen[path[-1]] is not None: path.append(seen[path[-1]])
        path.reverse()
        for a, b in zip(path, path[1:]):
            if a[1] == b[1]: continue
            if a[0] == 'o' and b[0] in 'ic': flow.add((a[1], b[1]))
            else: flow.discard((b[1], a[1]))
        used = {b: a for a, b in flow if b not in core}
    return None, len(core)

if __name__ == '__main__':
    import fb_navios as nav
    for s in nav.build():
        w = nav.WATER[s.id]
        for up in (0, 1, 2, 3):
            b, n = plugs(s, w + up); print(s.id, 'linha', w, '+', up, 'porao', n, 'frestas', None if b is None else len(b), [(p, s.B.get(p)) for p in (b or [])][:14])
