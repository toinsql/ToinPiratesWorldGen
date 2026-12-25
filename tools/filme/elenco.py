"""Escreve os arranjos da foto em grupo no elenco: um por quantidade de gente, de 8 a 15, em filas centradas. python tools/filme/elenco.py"""
import os
P = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))), 'src/main/resources/assets/tpirateswg/cenas/elenco.txt')
# gente: (frente, meio, pulando atras, sacada). Todo mundo pisa no conves ou na sacada; ninguem em cima dos canhoes.
FILAS = {8: (3, 3, 2, 0), 9: (3, 4, 2, 0), 10: (4, 4, 2, 0), 11: (4, 5, 2, 0), 12: (4, 3, 2, 3), 13: (4, 4, 2, 3), 14: (5, 4, 2, 3), 15: (5, 5, 2, 3)}
FRENTE = {3: ['joelho joelho', 'indio colo', 'joelho joelho'], 4: ['joelho joelho', 'indio colo', 'indio colo', 'joelho joelho'], 5: ['indio colo', 'joelho joelho', 'indio colo', 'joelho joelho', 'indio colo']}
MEIO = {3: ['firme cruza', 'firme ergue', 'firme cintura'], 4: ['firme cruza', 'pe abracad', 'pe abracae', 'firme cintura'], 5: ['firme cruza', 'pe abracae', 'firme ergue', 'pe abracad', 'firme cintura']}
ATRAS = ['pula alto 1.3 0', 'estrela alto 1.25 .45']
ALTO = {2: ['pe alto', 'pe acena'], 3: ['pe punho', 'pe alto', 'pe acena']}
def fila(n, passo): return [6.5 + (i - (n - 1) / 2) * passo for i in range(n)]
def vira(x): return round(180 + (x - 6.5) * 6)
out = []
for n, (f, m, a, s) in FILAS.items():
    d = .85 if n <= 11 else 0  # ate onze, no fundo de perto (reis); dai em diante, no de longe (frota)
    # O primeiro da lista fica no centro do meio: e quem comecou a luta.
    meio = [(x, 7, 32.0 + d + .1 * (i % 2), p) for i, (x, p) in enumerate(zip(fila(m, {3: 1.3, 4: 1.12, 5: .98}[m]), MEIO[m]))]; meio.sort(key=lambda q: abs(q[0] - 6.5))
    todos = meio + [(x, 7, 30.8 + d - .1 * (i % 2), p) for i, (x, p) in enumerate(zip(fila(f, {3: 1.5, 4: 1.25, 5: .93}[f]), FRENTE[f]))]
    todos += [(x, 7, 33.5 + d * .7, p) for x, p in zip({3: (5.72, 7.28), 4: (5.18, 7.82), 5: (4.73, 8.27)}[m], ATRAS)]
    if s: todos += [(x, 11, 36.0, p) for x, p in zip(fila(s, 1.2), ALTO[s])]
    assert len(todos) == n, n
    for x, y, z, p in todos: out.append(f'lugar foto{n} {x:.2f} {y} {z:.2f} {vira(x)} {p}')
t = open(P).read().split('\n'); t = [l for l in t if not any(l.startswith(f'lugar foto{n} ') for n in FILAS) and not l.startswith('# De oito')]
i = next(k for k, l in enumerate(t) if l.startswith('# Bando grande')); t[i:i] = ['# De oito a quinze, um arranjo por quantidade (tools/filme/elenco.py)'] + out
open(P, 'w', newline='\n').write('\n'.join(t))
