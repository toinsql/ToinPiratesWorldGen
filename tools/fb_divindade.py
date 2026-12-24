"""Divindade: gera a geometria (divindade.json) e as texturas (corpo e brilho) do chefe final. Tudo proprio."""
import json, math, random, sys
from pathlib import Path
from PIL import Image
R = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/tpirateswg'
S = 512
random.seed(77)
body = Image.new('RGBA', (S, S)); glow = Image.new('RGBA', (S, S)); B = body.load(); G = glow.load()
parts = []; cur = [0, 0, 0]
def alloc(w, h):
    if cur[0] + w > S: cur[0] = 0; cur[1] += cur[2]; cur[2] = 0
    x, y = cur[0], cur[1]; cur[0] += w; cur[2] = max(cur[2], h)
    assert y + h <= S, 'atlas cheio'
    return x, y
def hexa(s): return tuple(int(s[i:i+2], 16) for i in (0, 2, 4))
def mix(a, b, k): return tuple(int(a[i] + (b[i]-a[i])*k) for i in range(3))
SHADE = {'top': 1.08, 'bottom': .62, 'left': .84, 'front': 1.0, 'right': .84, 'back': .8}

def noise(x, y, s): return math.sin(x*.9+s)*.5 + math.sin(y*.6+s*2.1)*.5
def marble(f, x, y, w, h, s):
    c = mix(hexa('b9bccb'), hexa('5d6484'), .18 + .5*(y/max(1, h)) + .16*noise(x, y, s))
    v = abs(math.sin(x*.42 + y*.27 + s + 1.5*math.sin(y*.21+s)))
    if v < .075: return hexa('7ff0ff'), hexa('3fd0f0')
    if v < .17: return mix(c, hexa('2c3150'), .55), None
    if (x*13 + y*29 + int(s*17)) % 23 == 0: return hexa('dfe3ea'), None      # craca
    if f in ('left', 'right', 'back', 'bottom') and noise(x*1.3, y*1.3, s+2) > .55: return mix(c, hexa('2f6d62'), .6), None  # limo
    return c, None
def gold(f, x, y, w, h, s):
    c = mix(hexa('e9bf5e'), hexa('77501f'), .1 + .7*((x+y*2) % 7)/7); edge = x in (0, w-1) or y in (0, h-1)
    if noise(x*1.6, y*1.6, s) > .45: c = mix(c, hexa('4f9a86'), .7)            # azinhavre de quem dormiu no fundo
    return (mix(c, hexa('ffe9a8'), .5) if edge and f in ('top', 'front') else c), (hexa('6b4212') if edge else None)
def coral(f, x, y, w, h, s):
    c = mix(hexa('e0566f'), hexa('7a2148'), y/max(1, h)*.8 + .2*noise(x, y, s))
    return (hexa('ffd0c4') if (x*5 + y*3 + int(s*9)) % 9 == 0 else c), None
def iron(f, x, y, w, h, s):
    c = mix(hexa('5a6070'), hexa('2a2d3a'), y/max(1, h)*.7 + .25*noise(x, y, s))
    return (hexa('9a5a34') if noise(x*1.4, y*1.7, s+4) > .5 else c), None
def water(f, x, y, w, h, s):
    k = y/max(1, h-1); c = mix(hexa('8fd9ea'), hexa('0b2c50'), min(1, k*1.2)); st = math.sin(x*1.7+s*3) + math.sin(y*.5+x*.8+s)
    if st > 1.1: c = mix(c, hexa('e8fdff'), .55)
    a = 238 if k < .55 else int(238 - 150*(k-.55)/.45)
    if k > .8 and (x*7+int(s*13)) % 3 == 0: a = 0
    return c+(a,), (mix((0, 0, 0), hexa('2f9fcc'), .7*(1-k)) if st > .7 else None)
def hair(f, x, y, w, h, s):
    k = y/max(1, h-1); c = mix(hexa('2f86b0'), hexa('0a1f3f'), k*.9 + .12*noise(x, y, s)); lit = (x*3 + int(s*5) + y//5) % 5 == 0
    if lit: c = mix(c, hexa('a8f4ff'), .6)
    return c+(240 if k < .7 or (x*5+int(s*11)) % 3 else 0,), (mix((0, 0, 0), hexa('4fd6f4'), .75*(1-.6*k)) if lit else None)
def core(f, x, y, w, h, s): c = mix(hexa('ffffff'), hexa('66e4ff'), (abs(x-w/2)+abs(y-h/2))/(w/2+h/2)); return c, c
def dark(f, x, y, w, h, s): c = mix(hexa('2a2440'), hexa('151126'), y/max(1, h)); return c, None
def face(f, x, y, w, h, s):
    c, g = marble(f, x, y, w, h, s); g = None; c = mix(hexa('c9ccd8'), hexa('6d7492'), y/max(1, h)*.8)
    if f != 'front': return c, None
    m = min(x, w-1-x)
    if y in (4, 5) and m in (1, 2): return (hexa('ffffff'), hexa('c8fbff')) if y == 4 or m == 2 else (hexa('8ff2ff'), hexa('6fe6ff'))
    if y == 3 and m in (0, 1, 2): return hexa('2a2e4a'), None
    if y > 5 and m == 1: return hexa('7ff0ff'), hexa('45d4f4')               # lagrima acesa
    if y == 8 and m == 3: return hexa('4a3a5c'), None
    if (x, y) in ((5, 0), (5, 1), (4, 2), (6, 2), (6, 7), (5, 9)): return hexa('1c1f38'), None
    return c, None
def veil(f, x, y, w, h, s):
    k = y/max(1, h-1); c = mix(hexa('8f97b4'), hexa('313757'), k*.9 + .1*noise(x, y, s)); fold = (x+int(s)) % 4 == 0
    if fold: c = mix(c, hexa('1f2440'), .5)
    a = 255 if k < .7 or (x*5+int(s*7)) % 3 else 0
    return c+(a,), None
def feather(col):
    a = hexa(col); deep = mix(a, hexa('0d1230'), .78); lit = mix(a, (255, 255, 255), .38)
    def m(f, x, y, w, h, s):
        k = y/max(1, h-1); mid = abs(x-(w-1)/2); rim = x in (0, w-1)
        c = mix(deep, a, .1 + .55*k if h > 5 else .8)
        tip = h <= 5
        if mid < .8: c = mix(a, lit, 1 if tip else .35)
        elif (y + int(mid*2)) % 4 == 0: c = mix(c, hexa('0d1230'), .4)       # barbas
        if tip: c = mix(c, lit, .25 + .6*k)
        g = lit if tip and (mid < .8 or k > .6) else mix((0, 0, 0), a, .8) if mid < .8 or tip else mix((0, 0, 0), a, .3*k)
        return c+(245,), g
    return m

def box(x, y, z, w, h, d, mat, seed=None):
    s = random.random()*9 if seed is None else seed
    W, H = 2*(w+d), h+d; u, v = alloc(W, H)
    faces = (('top', d, 0, w, d), ('bottom', d+w, 0, w, d), ('right', 0, d, d, h), ('front', d, d, w, h), ('left', d+w, d, d, h), ('back', d+w+d, d, w, h))
    for f, fx, fy, fw, fh in faces:
        for i in range(fw):
            for j in range(fh):
                c, g = mat(f, i, j, fw, fh, s); a = c[3] if len(c) > 3 else 255; k = SHADE[f]
                if g is not None and a: G[u+fx+i, v+fy+j] = tuple(g[:3])+(a,)
                B[u+fx+i, v+fy+j] = tuple(min(255, int(q*k)) for q in c[:3])+(a,)
    return [x, y, z, w, h, d, u, v]
def part(name, pivot, boxes, rot=(0, 0, 0), parent='root'): parts.append(dict(n=name, p=parent, o=list(pivot), r=[round(q, 4) for q in rot], b=boxes))
A = math.radians

# Coordenadas de modelo: y para baixo, chao em 24. Desenhado em escala 2.
part('tronco', (0, -28, 0), [box(-7, -10, -4, 14, 8, 8, marble), box(-6, -2, -3, 12, 4, 7, marble), box(-5, 2, -3, 10, 6, 6, marble), box(-8, -12, -5, 16, 3, 10, gold), box(-5, 7, -4, 10, 2, 8, gold), box(-6, -9, -5, 3, 1, 1, gold), box(3, -9, -5, 3, 1, 1, gold), box(-4.5, -9, -5, 1, 7, 1, gold), box(3.5, -9, -5, 1, 7, 1, gold), box(-3, -1, -4.4, 6, 1, 1, gold), box(-2, 2, -3.6, 4, 1, 1, dark), box(-2, 4, -3.6, 4, 1, 1, dark), box(-9, -13, 1, 3, 3, 3, coral), box(6, -14, 1, 2, 4, 3, coral)])
part('vao', (0, -5, -4), [box(-3, -3, -.6, 6, 6, 1, dark)], parent='tronco')
part('coracao', (0, -5, -5), [box(-2, -2, -2, 4, 4, 4, core)], parent='tronco')
part('cabeca', (0, -12, 0), [box(-1.5, -4, -1.5, 3, 4, 3, marble), box(-4, -14, -4, 8, 10, 8, face, 3)], parent='tronco')
part('veu', (0, -14, 0), [box(-4.8, -.4, -3.6, 1, 13, 8, veil, 4), box(3.8, -.4, -3.6, 1, 13, 8, veil, 6), box(-4.5, -.4, 3.8, 9, 14, 1, veil, 8), box(-5, -.6, -4.6, 10, 2, 1, veil, 2)], parent='cabeca')
for i in range(9):  # cabelo de agua, das temporas ate as costas
    q = i/8; an = -math.pi*.62 + q*math.pi*1.24; x, z = 5.0*math.sin(an), 4.9*math.cos(an); ln = (20, 27, 33, 38, 41, 38, 33, 27, 20)[i]
    part('cabelo_%d' % i, (x, -12.5, z), [box(-1.5, 0, -.5, 3, ln//2, 1, hair)], (.10, an, 0), 'cabeca')
    part('cabelo_%d_b' % i, (0, ln//2, 0), [box(-1, 0, -.4, 2, ln-ln//2, 1, hair)], (.12, 0, 0), 'cabelo_%d' % i)
part('coroa', (0, -13, 0), [box(-5, -2, -5, 10, 2, 10, gold)] + [box(x, -2-h, z, 1, h, 1, gold) for x, z, h in ((-5, -5, 6), (4, -5, 3), (-.5, -5, 11), (-5, 4, 4), (4, 4, 4), (-5, -.5, 8), (4, -.5, 7), (-3, -5, 8), (2, -5, 8))] + [box(-2, -4, -5.6, 4, 3, 1, core, 1), box(4.4, -6, -2, 2, 4, 2, coral), box(5.4, -9, -1.6, 1, 4, 1, coral), box(-6.2, -5, 1, 2, 4, 2, coral)], parent='cabeca')
for ring, n, r, w, h in (('halo', 16, 19, 8, 3), ('halo2', 9, 28, 5, 2)):
    part(ring, (0, -9, 7), [], parent='cabeca')
    for i in range(n):
        if ring == 'halo' and i in (2, 3): continue  # quebrado
        a = 2*math.pi*i/n; part('%s_%d' % (ring, i), (r*math.sin(a), -r*math.cos(a), 0), [box(-w/2, -h/2, -.5, w, h, 1, gold)] + ([box(-1, -h/2-6, -1, 2, 6, 2, gold), box(-.5, h/2, -.4, 1, 13, 1, gold)] if i % 2 == 0 and ring == 'halo' else [box(-.5, -h/2-3, -.5, 1, 3, 1, gold)] if i % 2 == 0 else []), (0, 0, a), ring)
for s, n in ((-1, 'e'), (1, 'd')):
    part('ombro_'+n, (s*9.5, -9, 0), [box(-3, -3, -3, 6, 6, 6, gold), box(-2, 2, -2, 4, 13, 4, marble)], (0, 0, -s*.32), 'tronco')
    part('placa_'+n, (0, -2, 0), [box(-4, -2, -4, 8, 3, 8, gold), box(-4.6 if s < 0 else 1.6, -5, -3, 3, 4, 6, marble), box(-6 if s < 0 else 4, -9, -1, 2, 7, 2, coral), box(-3 if s < 0 else 1, -8, 1, 2, 5, 2, coral), box(-7.4 if s < 0 else 5.4, -6, 0, 2, 2, 1, coral)], (0, 0, s*.18), 'ombro_'+n)
    part('antebraco_'+n, (0, 19, 0), [box(-2.5, 0, -2.5, 5, 4, 5, gold), box(-2, 4, -2, 4, 11, 4, marble)], (-.35, 0, 0), 'ombro_'+n)
    part('mao_'+n, (0, 19, 0), [box(-3, 0, -1.5, 6, 6, 3, marble)] + [box(-3+i*1.7, 6, -1, 1, 5 if i in (1, 2) else 4, 2, marble) for i in range(4)] + [box(3 if s < 0 else -4, 1, -1, 1, 4, 2, marble)], (0, 0, 0), 'antebraco_'+n)
part('tridente', (0, 5, 0), [box(-1, -1, -30, 2, 2, 52, iron), box(-1.5, -1.5, -34, 3, 3, 5, gold), box(-6, -1, -33, 12, 2, 2, gold)] + [box(x-1, -1, -33-l, 2, 2, l, gold) for x, l in ((-6, 11), (0, 16), (6, 11))] + [box(x-.5, -.5, -33-l-3, 1, 1, 3, core) for x, l in ((-6, 11), (0, 16), (6, 11))] + [box(-1.5, -1.5, 20, 3, 3, 3, gold)], parent='mao_d')
# Correntes de quem ela afundou, com ancoras na ponta.
for i, (a, ln) in enumerate(((.55, 7), (-.75, 5), (2.5, 6), (-2.35, 8))):
    part('corrente_%d' % i, (7*math.sin(a), -19, -6.4*math.cos(a)), [box(-1 if q % 2 else -.5, q*3, -.5 if q % 2 else -1, 2 if q % 2 else 1, 3, 1 if q % 2 else 2, iron) for q in range(ln)] + [box(-.5, ln*3, -.5, 1, 7, 1, iron), box(-2.5, ln*3+1, -.5, 5, 1, 1, iron), box(-3, ln*3+6, -.5, 6, 2, 1, iron), box(-4, ln*3+4, -.5, 1, 3, 1, iron), box(3, ln*3+4, -.5, 1, 3, 1, iron)], (-.14 if abs(a) < 1.5 else .14, 0, 0))
# Saia de agua: tres andares de panos.
for j, (y, n, r, w, h, t) in enumerate(((-19, 8, 4.5, 5, 18, .16), (-9, 10, 6.5, 6, 20, .2), (2, 12, 9, 7, 20, .24))):
    for i in range(n):
        a = 2*math.pi*(i+.5*j)/n; part('saia_%d_%d' % (j, i), (r*math.sin(a), y, r*math.cos(a)), [box(-w/2, 0, -.5, w, h, 1, water)], (t, a, 0))
# Quatro asas, uma por Angel Piece.
for k, (name, col, up, s) in enumerate((('silencio', '2f93dc', 1, -1), ('ruina', '37a046', -1, -1), ('ascensao', '7a46dc', 1, 1), ('cinzas', 'e2601c', -1, 1))):
    part('asa_'+name, (s*3, -9 if up > 0 else -3, 5), [box(0 if s > 0 else -8, -1.5, -1, 8, 3, 2, gold)], (0, s*.35, 0), 'tronco')
    for i in range(8):
        ln = (33, 40, 41, 37, 32, 27, 21, 15)[i] - (0 if up > 0 else 6); ang = (math.pi*1.0 - i*.215) if up > 0 else (1.08 - i*.135)
        part('pena_%s_%d' % (name, i), (s*(7 + i*.35), -.5+i*.4, .22*i), [box(-2.5, 0, -.5, 5, ln-11, 1, feather(col)), box(-2, ln-11, -.45, 4, 5, 1, feather(col)), box(-1.5, ln-6, -.4, 3, 4, 1, feather(col)), box(-.5, ln-2, -.35, 1, 3, 1, feather(col))], (0, 0, -s*ang), 'asa_'+name)
    for i in range(5):
        ln = (15, 17, 16, 13, 10)[i]; ang = (math.pi*.95 - i*.33) if up > 0 else (1.0 - i*.2)
        part('cobertura_%s_%d' % (name, i), (s*(6 + i*.4), -.5+i*.4, -.9), [box(-2.5, 0, -.5, 5, ln-3, 1, feather(col)), box(-1.5, ln-3, -.45, 3, 3, 1, feather(col))], (0, 0, -s*ang), 'asa_'+name)

(R/'models/entity').mkdir(parents=True, exist_ok=True); (R/'textures/entity').mkdir(parents=True, exist_ok=True)
(R/'models/entity/divindade.json').write_text(json.dumps(dict(w=S, h=S, parts=parts), separators=(',', ':')), encoding='utf8')
body.save(R/'textures/entity/divindade.png'); glow.save(R/'textures/entity/divindade_brilho.png')
print(len(parts), 'pecas', cur)

if len(sys.argv) > 1:  # previa: projeta as caixas de frente, em ordem de profundidade
    import numpy as np
    def M(o, r):
        cx, sx, cy, sy, cz, sz = math.cos(r[0]), math.sin(r[0]), math.cos(r[1]), math.sin(r[1]), math.cos(r[2]), math.sin(r[2])
        X = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]]); Y = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]); Z = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
        m = np.eye(4); m[:3, :3] = Z@Y@X; m[:3, 3] = o; return m
    mats = {'root': np.eye(4)}; pts = []
    for q in parts:
        mats[q['n']] = mats[q['p']] @ M(q['o'], q['r'])
        for x, y, z, w, h, d, u, v in q['b']:
            for f, ox, oy, du, dv, uu, vv, fw, fh in (('front', (x, y, z), None, (1, 0, 0), (0, 1, 0), u+d, v+d, w, h), ('right', (x, y, z+d), None, (0, 0, -1), (0, 1, 0), u, v+d, d, h), ('left', (x+w, y, z), None, (0, 0, 1), (0, 1, 0), u+d+w, v+d, d, h), ('back', (x+w, y, z+d), None, (-1, 0, 0), (0, 1, 0), u+2*d+w, v+d, w, h), ('top', (x, y, z+d), None, (1, 0, 0), (0, 0, -1), u+d, v, w, d)):
                for i in np.arange(0, fw, .34):
                    for j in np.arange(0, fh, .34):
                        c = B[int(uu+i), int(vv+j)]
                        if c[3] < 40: continue
                        g = G[int(uu+i), int(vv+j)]; e = mats[q['n']] @ np.array([ox[k]+du[k]*i+dv[k]*j for k in range(3)]+[1.]); pts.append((e, tuple(max(c[k], g[k] if g[3] else 0) for k in range(3))))
    out = Image.new('RGB', (1500, 760), (58, 66, 92)); px = out.load(); zb = np.full((1500, 760), 1e9)
    for off, yaw in ((370, 0), (1120, .75)):
        for e, c in pts:
            X = e[0]*math.cos(yaw) - e[2]*math.sin(yaw); Z = e[0]*math.sin(yaw) + e[2]*math.cos(yaw)
            sx, sy = int(off + X*6), int(560 + e[1]*6)
            for a in range(3):
                for b in range(3):
                    if 0 <= sx+a < 1500 and 0 <= sy+b < 760 and Z < zb[sx+a, sy+b]: zb[sx+a, sy+b] = Z; px[sx+a, sy+b] = c
    out.save(sys.argv[1])

# ---------------------------------------------------------------- sinais no chao, onda, raio e agua
import numpy as np
D = R/'textures/gui/fb'
def put(name, a): Image.fromarray(np.clip(a, 0, 255).astype('uint8'), 'RGBA').save(D/(name+'.png'))
N = 256; yy, xx = np.mgrid[0:N, 0:N]; rx, ry = (xx-127.5)/127.5, (yy-127.5)/127.5; r = np.hypot(rx, ry); an = np.arctan2(ry, rx)
def ring(c, w): return np.exp(-((r-c)/w)**2)
def white(al): o = np.full((N, N, 4), 255.); o[..., 3] = al*255; o[r > 1] = 0; return o
rip = ring(.94, .025) + .45*ring(.78, .015) + .35*ring(.56, .012) + .16*(r < .94) + .5*ring(.94, .07)*.4
tick = (np.abs(np.sin(an*12)) > .97) & (r > .8) & (r < .9)
put('presagio_0', white(np.clip(rip + .7*tick + .8*np.exp(-(r/.06)**2), 0, 1)))
sun = ring(.93, .03) + .6*ring(.62, .02) + .22*(r < .93) + .75*((np.abs(np.sin(an*8)) > 1-.33*(1-r/.62)) & (r < .6)) + .6*((np.abs(np.cos(an*8)) > .93) & (r > .66) & (r < .86))
put('presagio_1', white(np.clip(sun, 0, 1)))
H = 64; y, x = np.mgrid[0:H, 0:256]; t = y/(H-1.); wob = np.sin(x*2*np.pi/256*4)*.5 + np.sin(x*2*np.pi/256*11+1)*.3 + np.sin(x*2*np.pi/256*23+2)*.2
crest = .16 + .09*wob; al = np.where(t < crest, 0, np.clip((t-crest)*9, 0, 1)*(.92 - .5*t)); foam = np.exp(-((t-crest-.07)/.07)**2) + .5*(np.sin(x*2*np.pi/256*17 + t*9 + 2*wob) > .82)*(1-t)
o = np.zeros((H, 256, 4)); a, b = np.array(hexa('bfeef8')), np.array(hexa('1b5f8f'))
for c in range(3): o[..., c] = a[c] + (b[c]-a[c])*np.clip(t*1.3, 0, 1) + (255-a[c])*np.clip(foam, 0, 1)
o[..., 3] = 255*np.clip(al + .5*foam*(t > crest-.02), 0, 1); put('onda', o)
tt = np.linspace(-1, 1, 64); prof = np.exp(-(tt/.16)**2) + .42*np.exp(-(tt/.5)**2); o = np.zeros((64, 128, 4)); st = 1 - .16*np.sin(np.arange(128)*2*np.pi/32)
for c, (hi, lo) in enumerate(zip((255, 255, 255), (110, 220, 255))): o[..., c] = lo + (hi-lo)*np.exp(-(tt/.22)**2)[:, None]
o[..., 3] = 255*np.clip(prof[:, None]*st[None], 0, 1)*(np.abs(tt) < .98)[:, None]; put('raio', o)
g = np.arange(128)*2*np.pi/128; gx, gy = np.meshgrid(g, g); w1 = np.abs(np.sin(gx*2+1.3*np.sin(gy*2)) + np.sin(gy*3+1.1*np.sin(gx*3+1))); ca = np.exp(-(w1/.22)**2)
o = np.zeros((128, 128, 4)); a, b = np.array(hexa('1d5f86')), np.array(hexa('bdf2f6'))
for c in range(3): o[..., c] = a[c] + (b[c]-a[c])*ca
o[..., 3] = 150 + 70*ca; put('agua', o)
# Lagrima: trofeu da vitoria.
im = Image.new('RGBA', (16, 16)); q = im.load()
for j in range(16):
    for i in range(16):
        w = 5.2*math.sqrt(max(0, 1-((j-10.2)/4.4)**2)) if j > 10 else (j-1.5)*.62
        if 2 <= j <= 14 and abs(i-7.5) <= w:
            e = abs(i-7.5) > w-1.05 or j in (2, 14); k = (i+j)/26; c = mix(hexa('e8fdff'), hexa('2f86c4'), k); q[i, j] = (hexa('143a63') if e else c) + (255,)
for i, j in ((5, 9), (5, 10), (6, 8)): q[i, j] = (255, 255, 255, 255)
for i, j in ((9, 11), (8, 12), (9, 12)): q[i, j] = (255, 205, 110, 255)
im.save(R/'textures/item/lagrima_da_divindade.png'); (R/'models/item/lagrima_da_divindade.json').write_text(json.dumps(dict(parent='minecraft:item/generated', textures=dict(layer0='tpirateswg:item/lagrima_da_divindade'))), encoding='utf8')
