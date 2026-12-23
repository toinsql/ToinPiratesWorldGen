"""Farda dos guardas: camisa branca, lenco e calca azul-marinho, boné. Arte propria, pintada pixel a pixel."""
import random, pathlib
from PIL import Image
OUT = pathlib.Path(__file__).resolve().parents[1] / 'src/main/resources/assets/tpirateswg/textures/entity/guarda'
OUT.mkdir(parents=True, exist_ok=True)
def mix(a, b, k): return tuple(int(a[i]+(b[i]-a[i])*k) for i in range(3))
def make(n, skin, hair, eye, beard, officer):
    rng = random.Random(n); im = Image.new('RGBA', (64, 64)); px = im.load()
    def put(x, y, c, k=0.0):
        k += rng.uniform(-.045, .045); c = mix(c, (255, 250, 235), k) if k > 0 else mix(c, (22, 18, 44), -k); px[x, y] = c+(255,)
    # Caixa: (u, v, largura, altura, fundo); f(face, x, y, w, h) -> cor, sombra
    def box(u, v, w, h, d, f):
        for face, x0, y0, fw, fh in (('top', u+d, v, w, d), ('bot', u+d+w, v, w, d), ('right', u, v+d, d, h), ('front', u+d, v+d, w, h), ('left', u+d+w, v+d, d, h), ('back', u+d+w+d, v+d, w, h)):
            for y in range(fh):
                for x in range(fw):
                    c = f(face, x, y, fw, fh)
                    if c is None: continue
                    side = {'top': .10, 'bot': -.22, 'right': -.07, 'left': -.07, 'front': 0, 'back': -.05}[face]
                    put(x0+x, y0+y, c[0], c[1]+side)
    white, shade, navy, gold, boot, belt = (240, 240, 236), (205, 212, 222), (38, 66, 122), (226, 184, 78), (58, 42, 38), (92, 60, 40)
    if officer: navy = (30, 44, 92)
    def head(face, x, y, w, h):
        if face == 'bot': return skin, -.05
        if face == 'top': return hair, 0
        if face == 'front':
            if y == 0 or y == 1 and x in (0, 1, 6, 7): return hair, .05*(x % 2)
            if y == 3 and x in (1, 2, 5, 6): return mix(hair, skin, .25), -.05
            if y == 4: 
                if x in (1, 6): return (246, 246, 244), 0
                if x in (2, 5): return eye, 0
            if y == 5 and x in (3, 4): return skin, -.10
            if beard and (y == 7 or y == 6 and x in (0, 1, 6, 7) or y == 6 and x in (2, 5)): return mix(hair, skin, .15), 0
            if y == 6 and x in (3, 4): return mix(skin, (150, 60, 60), .45), 0
            return skin, .05-.018*y
        if face == 'back': return (hair, -.02*y+.05*(x % 2)) if y < 6 else (skin, -.08)
        if y < 3 or (x > 3 if face == 'right' and False else False): return hair, .04*(x % 2)
        edge = x < 5 if face == 'right' else x > 2
        if y < 6 and edge: return hair, .04*(x % 2)-.01*y
        return skin, -.03
    box(0, 0, 8, 8, 8, head)
    def cap(face, x, y, w, h):
        if face == 'top': return white, .05-.02*abs(x-3.5)
        if face == 'bot': return None
        if y == 0: return white, 0
        if y == 1: return shade, 0
        if y == 2: return (gold, 0) if face == 'front' and x in (3, 4) else (navy, .05)
        if y == 3 and face == 'front': return (30, 32, 44), .12*(1 <= x <= 6)
        return None
    box(32, 0, 8, 8, 8, cap)
    def body(face, x, y, w, h):
        if face == 'bot': return navy, 0
        if face == 'top': return white, 0
        if y >= 11: return navy, .03
        if y == 10: return (gold, 0) if face == 'front' and x in (3, 4) else (belt, 0)
        if face == 'front':
            if y <= 3 and x in (2, 5) and y >= 0 or y == 0: return navy, .04
            if y in (1, 2) and x in (3, 4): return mix(skin, white, .1), -.04*y
            if y == 3 and x in (3, 4): return navy, .16
            if y in (4, 5) and x in (3, 4): return navy, .02-.05*(x == 4)
            if y == 6 and x == 3: return navy, -.05
            if officer and x == 1 and y == 3: return gold, 0
            return white, -.012*y-(.07 if x in (0, 7) else 0)-(.05 if y == 9 else 0)
        if face == 'back' and y < 4: return navy, .06*(y == 3)-.02
        return white, -.015*y-(.05 if x in (0, w-1) else 0)-(.05 if y == 9 else 0)
    box(16, 16, 8, 12, 4, body)
    def arm(face, x, y, w, h):
        if face == 'top': return (gold, 0) if officer else (white, 0)
        if face == 'bot': return skin, -.05
        if officer and y == 0: return gold, -.08
        if y < 5 or y < 8 and officer: return white, -.015*y-(.04 if x == 0 else 0)
        if y == 5 or y == 8 and officer: return navy, .05
        return skin, .03-.02*(y-5)-(.04 if x == 0 else 0)
    box(40, 16, 4, 12, 4, arm); box(32, 48, 4, 12, 4, arm)
    def leg(face, x, y, w, h):
        if face == 'top': return navy, 0
        if face == 'bot': return boot, -.2
        if y >= 8: return boot, .14*(y == 8)-.02*(y-8)+(.08 if face == 'front' and y == 10 and x in (1, 2) else 0)
        return navy, .03-.02*y-(.06 if x == 0 else 0)+(.05 if x == 2 and face == 'front' else 0)
    box(0, 16, 4, 12, 4, leg); box(16, 48, 4, 12, 4, leg)
    im.save(OUT / ('guarda_%d.png' % n)); return im
S = [make(1, (222, 172, 134), (74, 48, 34), (62, 96, 150), False, False), make(2, (150, 100, 70), (34, 26, 26), (60, 40, 30), True, False), make(3, (236, 190, 156), (196, 140, 70), (70, 120, 90), False, False), make(4, (204, 150, 112), (96, 92, 92), (90, 70, 50), True, True)]
if __name__ == '__main__':
    import sys
    o = Image.new('RGBA', (4*18, 34), (120, 120, 120, 255))
    for i, s in enumerate(S):
        def b(sx, sy, w, h, x, y): p = s.crop((sx, sy, sx+w, sy+h)); o.paste(p, (i*18+1+x, 1+y), p)
        b(8, 8, 8, 8, 4, 0); b(40, 8, 8, 8, 4, 0); b(20, 20, 8, 12, 4, 8); b(44, 20, 4, 12, 0, 8); b(36, 52, 4, 12, 12, 8); b(4, 20, 4, 12, 4, 20); b(20, 52, 4, 12, 8, 20)
    if len(sys.argv) > 1: o.resize((o.width*10, o.height*10), 0).save(sys.argv[1])
