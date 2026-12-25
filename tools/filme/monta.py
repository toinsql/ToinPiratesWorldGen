"""Transforma a gravacao da filmadora na cena que vai no mod.
Uso: python tools/filme/monta.py <gravacao.mkv> <pontos.txt> <nome> [--taxa 4000] [--laco 24] [--luz filtro]
--laco N funde os N ultimos quadros com os primeiros, para a cena repetir sem emenda. A saida e MPEG-1 1280x720 a 24 quadros (FbReelCodec)."""
import argparse, os, subprocess
R = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
a = argparse.ArgumentParser(); a.add_argument('video'); a.add_argument('pontos'); a.add_argument('nome'); a.add_argument('--taxa', type=int, default=4000); a.add_argument('--laco', type=int, default=0); a.add_argument('--luz', default=''); a.add_argument('--de', type=int, default=0); a.add_argument('--ate', type=int, default=0); a.add_argument('--usa', default='', help='quais pontos ficam e em que ordem, como 2,0'); a.add_argument('--sabe', default='', help='x,z no conves dos primeiros pontos gravados, da mesma altura: 6.5,19;8,19;5,19'); a.add_argument('--quer', default='', help='x,z de onde as pessoas pisam: 8,16.3')
o = a.parse_args(); dest = os.path.join(R, 'src/main/resources/assets/tpirateswg/cenas'); os.makedirs(dest, exist_ok=True)
marks = [l.split()[1:] for l in open(o.pontos) if l.strip()][o.de:o.ate or None]; n = len(marks)
if o.sabe:
    # No conves plano, a distancia e as coordenadas de tela vezes ela mudam em linha reta: tres pontos conhecidos dao qualquer outro.
    import numpy as np
    q = lambda t: np.array([[*map(float, c.split(',')), 1] for c in t.split(';')])
    A, B = q(o.sabe), q(o.quer)
    for k, l in enumerate(marks):
        m = np.array([[*map(float, c.split(','))] for c in l[:len(A)]]); y = B @ np.linalg.lstsq(A, np.c_[m[:, 0] / m[:, 2], m[:, 1] / m[:, 2], 1 / m[:, 2]], rcond=None)[0]
        marks[k] = [f'{u / w:.5f},{v / w:.5f},{1 / w:.5f}' for u, v, w in y]
marks = [[l[int(k)] for k in o.usa.split(',')] for l in marks] if o.usa else marks; luz = (o.luz + ',') if o.luz else ''
cor = 'scale=in_color_matrix=bt601:out_color_matrix=bt709:out_range=tv,format=yuv420p'
corte = f'trim=start_frame={o.de}:end_frame={o.de + n},setpts=PTS-STARTPTS,'
if o.laco:
    k = o.laco; m = n - k
    # Comeca no quadro k: os ultimos k viram os primeiros aos poucos.
    f = f'[0:v]{corte}{luz}split[x][y];[x]trim=start_frame={k},setpts=PTS-STARTPTS[p];[y]trim=end_frame={k},setpts=PTS-STARTPTS[q];[p][q]xfade=transition=fade:duration={(k - 1) / 24}:offset={(m - k) / 24},trim=end_frame={m},{cor}[v]'
    p = [[*map(float, ','.join(l).split(','))] for l in marks]
    marks = []
    for i in range(m):
        w = max(0, (i - (m - k)) / (k - 1)); u = p[i + k]; v = p[i + 2 * k - n] if w > 0 else u
        marks.append([','.join(f'{x + (y - x) * w:.5f}' for x, y in zip(u[j:j + 3], v[j:j + 3])) for j in range(0, len(u), 3)])
else: f = f'[0:v]{corte}{luz}{cor}[v]'
saida = os.path.join(dest, o.nome + '.m1v')
for passo in (1, 2):
    subprocess.run(['ffmpeg', '-loglevel', 'error', '-y', '-i', o.video, '-filter_complex', f, '-map', '[v]', '-r', '24', '-c:v', 'mpeg1video', '-b:v', f'{o.taxa}k', '-maxrate', f'{o.taxa * 3}k', '-bufsize', f'{o.taxa * 2}k', '-bf', '2', '-g', '72', '-mbd', 'rd', '-trellis', '2', '-cmp', '2', '-subcmp', '2', '-pass', str(passo), '-passlogfile', f'/tmp/cena_{o.nome}', '-f', 'mpeg1video', saida], check=True)
open(os.path.join(dest, o.nome + '.txt'), 'w', newline='\n').write(''.join(f'{i} {" ".join(l)}\n' for i, l in enumerate(marks)))
print(o.nome, len(marks), 'quadros', os.path.getsize(saida) // 1024, 'KB')
