"""Junta tools/conteudo/recados_*.txt em recados.json. Falha se faltar ilha, tipo ou numero."""
import json, pathlib, sys
R = pathlib.Path(__file__).resolve().parent
D = R.parent / 'src/main/resources/data/tpirateswg'
ids = {c['id'] for c in json.load(open(D / 'worldgen/world_preset/smp.json', encoding='utf-8'))['dimensions']['minecraft:overworld']['generator']['biome_source']['smp']['catalog'] if not c.get('repeatable')}
ilhas, gerais = {}, []
for f in sorted((R / 'conteudo').glob('recados_*.txt')):
    for n, l in enumerate(open(f, encoding='utf-8'), 1):
        l = l.strip()
        if not l or l[0] == '#': continue
        q, t, a, k, x = l.split('|', 4)
        assert t in 'EMBARVDCPN' and int(k) > 0, (f.name, n, l)
        e = dict(q=q, t=t, a=[i for i in a.split(',') if i], n=int(k), x=x)
        if f.name == 'recados_gerais.txt': gerais.append(e)
        else:
            assert q in ids, (f.name, n, q)
            e['q'] = 'todos'; ilhas.setdefault(q, []).append(e)
falta = ids - set(ilhas)
json.dump(dict(ilhas=ilhas, gerais=gerais), open(D / 'recados.json', 'w', encoding='utf-8', newline='\n'), ensure_ascii=False, separators=(',', ':'))
print(len(ilhas), 'ilhas,', sum(map(len, ilhas.values())), 'pedidos próprios,', len(gerais), 'gerais; sem pedido:', sorted(falta))
# Vida das ilhas: estilo de casa e tamanho do povoado.
casas = json.load(open('F:/Minecraft/PiratesWorldGen/tmp-principal/casas.json'))
K = 'kaisyn:village/'; X = K + 'exclusives/'; V = 'minecraft:village/'; B = 'biomeswevegone:village/'
ESTILOS = dict(classico=[X + 'classic/houses/', V + 'plains/houses/'], rustico=[X + 'rustic/houses/', V + 'plains/houses/'], polinesia=[K + 'sparse_jungle_polynesian/houses/'], tribal=[K + 'jungle_tribal/houses/'],
    japao=[K + 'flower_forest_japanese/houses/'], suico=[K + 'meadow_swiss/houses/'], mediterraneo=[X + 'mediterranean/houses/regular/'], iberico=[X + 'iberian/houses/'], romeno=[K + 'birch_forest_romanian/houses/'],
    sueco=[X + 'swedish/houses/'], tudor=[X + 'tudor/houses/'], salem=[B + 'salem/houses/', B + 'pumpkin_patch/houses/'], pantano=[B + 'swamp/houses/', K + 'swamp_boat/houses/'], savana=[V + 'savanna/houses/'],
    cogumelo=[K + 'mushroom_fields_fantasy/houses/'], neve=[V + 'snowy/houses/', K + 'snowy_taiga_viking/houses/'], viking=[K + 'snowy_taiga_viking/houses/'], skyris=[B + 'skyris/houses/'], polones=[K + 'old_growth_taiga_polish/houses/'],
    deserto=[V + 'desert/houses/', K + 'badlands_pueblo/houses/'], nilotico=[X + 'nilotic/houses/', V + 'desert/houses/'], oeste=[B + 'red_rock/houses/', V + 'savanna/houses/'], tenda=[K + 'wooded_badlands_tipi/houses/'], doce=['alexscaves:gingerbread_house'])
estilos = {}
for k, ps in ESTILOS.items():
    l = sorted({n for n, s, b, j in casas if any(n.startswith(p) for p in ps) and s[0] <= 15 and s[2] <= 15 and s[1] >= 4 and 'zombie' not in n and 'animal_pen' not in n and 'accessory' not in n and 'lamp' not in n and 'stable' not in n})
    estilos[k] = l
ilhas = {}
for l in open(R / 'conteudo/vida.txt', encoding='utf-8'):
    if l.strip() and l[0] != '#':
        i, e, n = l.split(); assert i in ids and e in estilos, l; ilhas[i] = dict(e=e, n=int(n))
assert not ids - set(ilhas), ids - set(ilhas)
json.dump(dict(estilos=estilos, ilhas=ilhas), open(D / 'vida.json', 'w', encoding='utf-8', newline='\n'), separators=(',', ':'))
print({k: len(v) for k, v in estilos.items()})
