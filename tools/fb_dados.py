"""Receitas, nomes e modelos simples do FLOODBORN."""
import json, pathlib
R = pathlib.Path(__file__).resolve().parents[1] / 'src/main/resources'
M = 'minecraft:'
def ing(x): return {'tag': x[1:]} if x.startswith('#') else {'item': x if ':' in x else M + x}
def shaped(name, rows, key, count=1, cat='misc', out=None):
    w('data/tpirateswg/recipe/%s.json' % name, {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': rows, 'key': {k: ing(v) for k, v in key.items()}, 'result': {'id': 'tpirateswg:' + (out or name), 'count': count}})
def loose(name, items, count=1, out=None):
    w('data/tpirateswg/recipe/%s.json' % name, {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [ing(i) for i in items], 'result': {'id': 'tpirateswg:' + (out or name), 'count': count}})
def w(path, data):
    p = R / path; p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf8', newline='\n')

shaped('bolsa_de_reri', [' S ', 'LGL', 'LLL'], {'S': 'string', 'L': 'leather', 'G': 'gold_nugget'})
shaped('cofre_de_reri', ['IGI', 'PBP', 'IPI'], {'I': 'iron_ingot', 'G': 'gold_ingot', 'P': '#minecraft:planks', 'B': 'tpirateswg:bolsa_de_reri'})
loose('kit_medico', ['leather', 'paper', 'paper', 'red_dye', 'honey_bottle'])
loose('kit_medico_maca', ['leather', 'paper', 'paper', 'red_dye', 'apple'], out='kit_medico')
loose('gazua', ['iron_nugget', 'iron_nugget', 'stick'], 2)
loose('chave', ['iron_ingot', 'iron_nugget', 'iron_nugget'])
for m, a in (('cobre', 'copper_ingot'), ('ferro', 'iron_ingot')): shaped('cadeado_de_' + m, [' N ', 'N N', 'MMM'], {'N': 'iron_nugget', 'M': a})
shaped('cadeado_de_diamante', [' I ', 'I I', 'MDM'], {'I': 'iron_ingot', 'M': 'iron_ingot', 'D': 'diamond'})
shaped('mascara_de_raposa', ['PPP', 'ROR'], {'P': 'paper', 'R': 'red_dye', 'O': 'orange_dye'})
shaped('mascara_de_caveira', ['BBB', 'BPB'], {'B': 'bone', 'P': 'paper'})
loose('lenco_de_marujo', ['red_wool', 'red_wool', 'string'])
shaped('violao', ['  T', 'PSS', 'PP '], {'T': 'stick', 'P': '#minecraft:planks', 'S': 'string'})
shaped('mural_de_recompensas', ['PPP', 'WWW', 'S S'], {'P': 'paper', 'W': '#minecraft:planks', 'S': 'stick'})
shaped('ancora_da_alma', ['ETE', 'IHI', 'EIE'], {'E': 'echo_shard', 'T': 'totem_of_undying', 'I': 'iron_block', 'H': 'heart_of_the_sea'})

loose('logue_pose_larimar', ['compass', 'gold_ingot', 'glass_pane', 'light_blue_dye', 'tpirateswg:ima_de_salmoura', 'tpirateswg:ima_de_salmoura', 'tpirateswg:ima_de_salmoura'])
loose('logue_pose_heliotropio', ['compass', 'gold_ingot', 'glass_pane', 'red_dye', 'tpirateswg:ima_de_larimar', 'tpirateswg:ima_de_larimar', 'tpirateswg:ima_de_larimar'])

PT = {
 'item.tpirateswg.ima_de_salmoura': 'Ímã de Salmoura', 'item.tpirateswg.lagrima_da_divindade': 'Lágrima da Divindade', 'entity.tpirateswg.divindade': 'A Divindade', 'item.tpirateswg.ima_de_larimar': 'Ímã de Larimar',
 'item.tpirateswg.reri': 'Rerí', 'item.tpirateswg.bolsa_de_reri': 'Bolsa de Rerí', 'item.tpirateswg.cofre_de_reri': 'Cofre de Rerí',
 'item.tpirateswg.kit_medico': 'Kit médico', 'item.tpirateswg.segundo_folego': 'Segundo Fôlego', 'item.tpirateswg.concha_da_vida': 'Concha da Vida', 'item.tpirateswg.ancora_da_alma': 'Âncora da Alma',
 'item.tpirateswg.gazua': 'Gazua', 'item.tpirateswg.chave': 'Chave', 'item.tpirateswg.chave_da_cela': 'Chave da cela',
 'item.tpirateswg.cadeado_de_cobre': 'Cadeado de cobre', 'item.tpirateswg.cadeado_de_ferro': 'Cadeado de ferro', 'item.tpirateswg.cadeado_de_diamante': 'Cadeado de diamante',
 'item.tpirateswg.mascara_de_raposa': 'Máscara de raposa', 'item.tpirateswg.mascara_de_caveira': 'Máscara de caveira', 'item.tpirateswg.lenco_de_marujo': 'Lenço de marujo',
 'item.tpirateswg.violao': 'Violão', 'item.tpirateswg.iguaria': 'Iguaria', 'item.tpirateswg.iguaria.de': 'Iguaria de %s',
 'block.tpirateswg.mural_de_recompensas': 'Mural de recompensas',
 'entity.tpirateswg.corpo': 'Corpo', 'entity.tpirateswg.guarda': 'Guarda',
 'effect.tpirateswg.cancao_de_guerra': 'Canção de Guerra', 'effect.tpirateswg.assombro': 'Assombro',
 'key.categories.floodborn': 'FLOODBORN', 'key.tpirateswg.livro': 'Livro do horizonte', 'key.tpirateswg.habilidade_1': 'Habilidade da 1ª função', 'key.tpirateswg.habilidade_2': 'Habilidade da 2ª função',
}
EN = {
 'item.tpirateswg.ima_de_salmoura': 'Salmoura Lodestone Shard', 'item.tpirateswg.lagrima_da_divindade': 'Tear of the Divinity', 'entity.tpirateswg.divindade': 'The Divinity', 'item.tpirateswg.ima_de_larimar': 'Larimar Lodestone Shard',
 'item.tpirateswg.reri': 'Rerí', 'item.tpirateswg.bolsa_de_reri': 'Rerí Pouch', 'item.tpirateswg.cofre_de_reri': 'Rerí Coffer',
 'item.tpirateswg.kit_medico': 'Medkit', 'item.tpirateswg.segundo_folego': 'Second Wind', 'item.tpirateswg.concha_da_vida': 'Shell of Life', 'item.tpirateswg.ancora_da_alma': 'Soul Anchor',
 'item.tpirateswg.gazua': 'Lockpick', 'item.tpirateswg.chave': 'Key', 'item.tpirateswg.chave_da_cela': 'Cell Key',
 'item.tpirateswg.cadeado_de_cobre': 'Copper Padlock', 'item.tpirateswg.cadeado_de_ferro': 'Iron Padlock', 'item.tpirateswg.cadeado_de_diamante': 'Diamond Padlock',
 'item.tpirateswg.mascara_de_raposa': 'Fox Mask', 'item.tpirateswg.mascara_de_caveira': 'Skull Mask', 'item.tpirateswg.lenco_de_marujo': "Sailor's Scarf",
 'item.tpirateswg.violao': 'Guitar', 'item.tpirateswg.iguaria': 'Delicacy', 'item.tpirateswg.iguaria.de': '%s Delicacy',
 'block.tpirateswg.mural_de_recompensas': 'Bounty Board',
 'entity.tpirateswg.corpo': 'Body', 'entity.tpirateswg.guarda': 'Guard',
 'effect.tpirateswg.cancao_de_guerra': 'War Song', 'effect.tpirateswg.assombro': 'Haunted',
 'key.categories.floodborn': 'FLOODBORN', 'key.tpirateswg.livro': 'Horizon book', 'key.tpirateswg.habilidade_1': 'First role ability', 'key.tpirateswg.habilidade_2': 'Second role ability',
}
for f, add in (('pt_br', PT), ('en_us', EN)):
    p = R / ('assets/tpirateswg/lang/%s.json' % f); d = json.loads(p.read_text(encoding='utf8')); d.update(add)
    p.write_text(json.dumps(d, ensure_ascii=False, indent=2) + '\n', encoding='utf8', newline='\n')

# Mural: tres tabuas de largura, dois postes e um telhadinho.
W, D, PL = '#w', '#d', '#p'
def cube(a, b, t): return {'from': a, 'to': b, 'faces': {f: {'texture': t, 'uv': [0, 0, min(16, max(1, abs(b[0]-a[0]) if f not in ('east', 'west') else abs(b[2]-a[2]))), min(16, max(1, abs(b[1]-a[1]) if f not in ('up', 'down') else abs(b[2]-a[2])))]} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}
els = [cube([-14, 0, 6.5], [-11, 32, 9.5], D), cube([27, 0, 6.5], [30, 32, 9.5], D)]
for i in range(3): els.append(cube([-11, 7 + i*7.6, 7.2 + (i % 2)*.15], [8, 14.4 + i*7.6, 9], PL)); els.append(cube([8, 7 + i*7.6, 7.2 + (i % 2)*.15], [27, 14.4 + i*7.6, 9], PL))
els += [cube([-11, 29.4, 6.8], [8, 31.4, 9.4], D), cube([8, 29.4, 6.8], [27, 31.4, 9.4], D), cube([-11, 5, 6.8], [8, 7, 9.4], D), cube([8, 5, 6.8], [27, 7, 9.4], D)]
def roof(z0, z1, ang): 
    out = []
    for a, b in ((-16, 0), (0, 16), (16, 32)):
        c = cube([a, 31.2, z0], [b, 32, z1], W); c['rotation'] = {'angle': ang, 'axis': 'x', 'origin': [8, 32, 8]}; out.append(c)
    return out
els += roof(8, 14, 22.5) + roof(2, 8, -22.5)
w('assets/tpirateswg/models/block/mural_de_recompensas.json', {'parent': 'block/block', 'render_type': 'minecraft:cutout', 'textures': {'w': 'minecraft:block/dark_oak_planks', 'd': 'minecraft:block/stripped_dark_oak_log', 'p': 'minecraft:block/spruce_planks', 'particle': 'minecraft:block/spruce_planks'}, 'elements': els,
  'display': {'gui': {'rotation': [20, 205, 0], 'translation': [0, -3, 0], 'scale': [.36, .36, .36]}, 'ground': {'scale': [.25, .25, .25]}, 'fixed': {'scale': [.4, .4, .4], 'translation': [0, -4, 0]}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'scale': [.25, .25, .25]}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [.3, .3, .3]}}})
w('assets/tpirateswg/models/item/mural_de_recompensas.json', {'parent': 'tpirateswg:block/mural_de_recompensas'})
w('assets/tpirateswg/blockstates/mural_de_recompensas.json', {'variants': {'facing=%s' % f: ({'model': 'tpirateswg:block/mural_de_recompensas', 'y': y} if y else {'model': 'tpirateswg:block/mural_de_recompensas'}) for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
w('data/tpirateswg/loot_table/blocks/mural_de_recompensas.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'tpirateswg:mural_de_recompensas'}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
print('ok')
