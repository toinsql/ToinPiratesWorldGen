"""Distribui o conteudo do modpack: catalogo de ilhas, mares, niveis de item, tesouros e fichas.

python -X utf8 tools/smp_conteudo.py <dados.json> <registries.json> <item_tiers.json> [cruza.json]
As decisoes ficam em tools/conteudo/*.txt. Rodar de novo da sempre o mesmo resultado.
"""
import collections, json, pathlib, re, sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / 'src/main/resources/data'
OWN = RES / 'tpirateswg'
SRC = ROOT / 'tools/conteudo'
NS = dict(am='alexsmobs', ac='alexscaves', na='naturalist', cc='crittersandcompanions', lw='luminousworld', lb='luminous_beasts',
          lm='luminous_monsters', ln='luminous_nether', ha='hybrid_aquatic', td='treasures_of_the_dead', uu='undead_unleashed',
          mm='mowziesmobs', qu='quark', ca='cataclysm', bl='brazil_legends', ii='illagerinvasion', ir='irons_spellbooks',
          up='upgrade_aquatic', aq='aquaculture', aqm='aquamirae', sl='sealife', ti='tide', fh='fishermans_haven',
          ru='regions_unexplored', fo='ftboceanmobs', wd='winter_drop_ruined')
ORE = dict(c='minecraft:coal_ore', i='minecraft:iron_ore', u='minecraft:copper_ore', g='minecraft:gold_ore', l='minecraft:lapis_ore',
           r='minecraft:redstone_ore', e='minecraft:emerald_ore', d='minecraft:diamond_ore', z='create:zinc_ore', s='croptopia:salt_ore',
           f='hybrid_aquatic:crystalline_sulfur', m='irons_spellbooks:mithril_ore', y='alexscaves:radrock_uranium_ore',
           G='alexscaves:guanostone_redstone_ore', C='alexscaves:coprolith_coal_ore', q='minecraft:nether_quartz_ore',
           n='minecraft:nether_gold_ore', p='createpropulsion:platinum_ore')
BASE = dict(salmoura='minecraft:plains', larimar='minecraft:snowy_taiga', heliotropio='minecraft:jungle', americio='minecraft:snowy_plains',
            selenio='minecraft:dark_forest', claro='tpirateswg:smp/claro', branco='tpirateswg:smp/branco', afrodite='tpirateswg:smp/afrodite')
SEA_BIOME = dict(americio='tpirateswg:polo_americio', larimar='tpirateswg:larimar', salmoura='tpirateswg:mar_salmoura',
                 heliotropio='tpirateswg:mar_heliotropio', selenio='tpirateswg:polo_selenio')
# O oceano do jogo que cada mar imita: herda as mesmas etiquetas em todos os mods.
SEA_LIKE = dict(americio=['frozen_ocean', 'deep_frozen_ocean'], larimar=['cold_ocean', 'deep_cold_ocean'], salmoura=['ocean', 'deep_ocean'],
                heliotropio=['lukewarm_ocean', 'deep_lukewarm_ocean', 'warm_ocean'], selenio=['deep_cold_ocean', 'deep_frozen_ocean'])
# Regioes submersas dentro de cada mar.
# deep_cold_ocean e deep_frozen_ocean ficam fora: no modpack so tem cinco especies cada.
SEA_PATCH = dict(
    americio=['minecraft:frozen_ocean', 'hybrid_aquatic:frozen_trench'],
    larimar=['minecraft:cold_ocean', 'hybrid_aquatic:cold_trench', 'hybrid_aquatic:trench'],
    salmoura=['minecraft:ocean', 'minecraft:deep_ocean', 'hybrid_aquatic:seagrass_bed', 'hybrid_aquatic:red_meadow', 'regions_unexplored:hyacinth_deeps'],
    heliotropio=['minecraft:warm_ocean', 'minecraft:lukewarm_ocean', 'minecraft:deep_lukewarm_ocean', 'hybrid_aquatic:deep_warm_ocean',
                 'hybrid_aquatic:coral_reef', 'hybrid_aquatic:deep_coral_reef', 'hybrid_aquatic:tropical_deep_coral_reef',
                 'hybrid_aquatic:warm_trench', 'hybrid_aquatic:lukewarm_trench'],
    selenio=['biomeswevegone:dead_sea', 'create_abyss:abyss'])
# Nadadores sem bioma proprio nos mods: um mar para cada.
SWIMMERS = dict(
    salmoura='am:mimic_octopus ha:goldfish ha:pearlfish ti:blue_neonfish ti:sleepy_carp ti:pentapus ti:marstilus up:cassiopea_jellyfish aqm:shellback',
    larimar='am:orca ha:hagfish ti:coelacanth ti:neptune_koi ti:windbass ti:shooting_starfish aqm:golden_moth create_abyss:isopod',
    heliotropio='am:hammerhead_shark am:triops ti:sun_emblem ti:midas_fish ti:uranias_pisces ti:incandescent_larva up:box_jellyfish aq:starshell_turtle lb:sea_viper lb:coral_sea_viper ca:lionfish ca:urchinkin ha:beakling',
    americio='ti:pluto_snail ti:nephrosilu ti:deep_blue ti:dragon_fish create_abyss:pelican_eel create_abyss:abyssal_cuttlefish aqm:eel am:sea_bear up:great_thrasher wd:puffer_nautilius',
    selenio='ti:shadow_shark ti:darkness_eater ti:voidseeker ti:vengeance ti:judgment_fish ti:echo_snapper up:immortal_jellyfish create_abyss:magmatic_snail '
            'ti:saturn_cuttlefish ti:chasm_eel ti:alpha_fish ti:devils_hole_pupfish fo:sludgeling wd:creeper_nautilus')
# Campeoes das ilhas repetiveis: chefes e raros do modpack que nao tinham lugar.
CHAMPIONS = dict(
    salmoura='td:captain_blooming_skeleton td:captain_golden_skeleton lw:hermit_king',
    larimar='ca:elite_draugr ii:sorcerer lw:frigid_gator aqm:tortured_soul ca:drowned_host wd:krakentilus',
    heliotropio='lw:golden_hermit_king lw:gilded_ent fo:mossback_goliath am:tusklin ii:invoker lb:gilded_ent ha:karkinos',
    americio='ca:royal_draugr ca:aptrgangr ir:ice_spider fo:corrosive_craig lw:wind_phoenix aqm:maze_mother',
    selenio='uu:tormentomb uu:flamebreather fo:rift_minotaur fo:tentacled_horror fo:abyssal_sludge ac:forsaken lb:crimson_mushlin_king '
            'lb:warped_mushlin_king ln:mushlin_king td:captain_shadow_skeleton am:mimicube am:skreecher',
    claro='lb:baby_wind_phoenix ii:sorcerer', branco='lb:wind_phoenix ca:elite_draugr fo:rift_weaver',
    afrodite='ca:endermaptera ca:ender_golem fo:rift_demon fo:riftling_observer am:warped_mosco')
COMMON = {'minecraft:' + x for x in 'zombie skeleton spider creeper witch enderman slime cow sheep pig chicken bat rabbit fox wolf horse salmon cod '
          'zombie_villager drowned cave_spider glow_squid tropical_fish squid husk stray'.split()}
SEA_LOOT = dict(
    salmoura=['minecraft:iron_ingot:4:10', 'minecraft:copper_ingot:6:16', 'minecraft:emerald:2:5', 'minecraft:gold_nugget:8:20', 'minecraft:experience_bottle:2:5', 'minecraft:saddle:1:1'],
    larimar=['create:zinc_ingot:4:10', 'minecraft:redstone:8:20', 'minecraft:lapis_lazuli:6:14', 'minecraft:emerald:4:8', 'minecraft:gold_ingot:3:7', 'irons_spellbooks:arcane_essence:4:9'],
    heliotropio=['minecraft:gold_ingot:4:10', 'minecraft:emerald:4:9', 'minecraft:golden_apple:1:2', 'create:brass_ingot:3:8', 'minecraft:ender_pearl:2:4', 'relics:relic_experience_bottle:1:3'],
    americio=['minecraft:diamond:2:5', 'minecraft:emerald:8:16', 'minecraft:golden_apple:2:4', 'minecraft:echo_shard:1:3', 'irons_spellbooks:permafrost_shard:1:2', 'minecraft:totem_of_undying:1:1'],
    selenio=['irons_spellbooks:mithril_scrap:2:5', 'minecraft:diamond:1:4', 'alexscaves:uranium_shard:2:5', 'irons_spellbooks:epic_ink:1:2', 'minecraft:experience_bottle:8:16', 'minecraft:totem_of_undying:1:1'],
    claro=['createpropulsion:platinum_ingot:2:6', 'minecraft:gold_ingot:6:14', 'minecraft:diamond:1:3', 'create:precision_mechanism:1:2', 'minecraft:wind_charge:6:14'],
    branco=['minecraft:diamond:2:6', 'createpropulsion:platinum_ingot:3:7', 'minecraft:breeze_rod:2:5', 'irons_spellbooks:upgrade_orb:1:1', 'minecraft:golden_apple:2:4'],
    afrodite=['minecraft:diamond:4:9', 'minecraft:shulker_shell:1:2', 'minecraft:enchanted_golden_apple:1:1', 'minecraft:end_crystal:1:2', 'irons_spellbooks:upgrade_orb:1:2'])
LEVEL_FIX = {'minecraft:honeycomb': 0, 'minecraft:gold_nugget': 0, 'minecraft:gold_ingot': 1, 'minecraft:ink_sac': 0, 'minecraft:amethyst_shard': 1, 'minecraft:ender_eye': 5,
             'minecraft:diorite': 0, 'minecraft:granite': 0, 'minecraft:andesite': 0, 'minecraft:saddle': 0, 'minecraft:emerald': 0, 'minecraft:quartz': 3, 'minecraft:copper_bulb': 3}


def full(x):
    if ':' not in x: return 'minecraft:' + x
    a, b = x.split(':', 1)
    return NS.get(a, a) + ':' + b


def rows(name):
    for line in open(SRC / name, encoding='utf8'):
        line = line.strip()
        if line and line[0] != '#': yield line


def write(path, data, compact=False):
    path.parent.mkdir(parents=True, exist_ok=True)
    text = json.dumps(data, ensure_ascii=False, **({'separators': (',', ':')} if compact else {'indent': 2})) + '\n'
    if not path.exists() or path.read_text(encoding='utf8') != text: path.write_text(text, encoding='utf8', newline='\n')


def main():
    data, reg, tiers = (json.load(open(p, encoding='utf8')) for p in sys.argv[1:4])
    entities, biomes = reg['entities'], reg['biomes']
    preset_path = OWN / 'worldgen/world_preset/smp.json'
    preset = json.load(open(preset_path, encoding='utf8'))
    source = preset['dimensions']['minecraft:overworld']['generator']['biome_source']
    catalog = [d for d in source['smp']['catalog'] if not d.get('added')]
    original = SRC / 'catalogo_base.json'
    if original.exists(): catalog = json.load(open(original, encoding='utf8'))
    else: write(original, catalog)
    byid = {d['id']: d for d in catalog}
    used = collections.Counter()
    purpose = {}

    def spawn(value, old):
        out = []
        for m in value.split():
            if m == '=': out += old
            elif m != '-': out.append(full(m))
        return list(dict.fromkeys(m for m in out if m in entities or m.startswith('minecraft:')))[:32]

    for line in list(rows('unicas_a.txt')) + list(rows('unicas_b.txt')):
        id_, why, trial, surface, cave, ores, relic = (x.strip() for x in line.split('|'))
        d = byid[id_]
        d['surface_mobs'], d['cave_mobs'] = spawn(surface, d['surface_mobs']), spawn(cave, d['cave_mobs'])
        old = d['ores']
        if ores == '=': pass
        elif ores == '-': d['ores'] = []
        else: d['ores'] = [full(o) if o.endswith(('sulfur', 'debris')) else full(o) + '_ore' for o in ores.split()]
        if id_ == 'ilha_das_agulhas_magneticas': d['ores'] = old
        if id_ == 'reino_central': d['surface_mobs'] = d['cave_mobs'] = []  # a capital e protegida; a fauna entra pelo codigo
        t = trial.split()
        entry = {'motivo': why, 'tipo': t[0]}
        if t[0] in ('caca', 'cria'): entry['alvos'] = ['monstros'] if t[1] == 'monstros' else [full(m) for m in t[1].split(',')]; entry['n'] = int(t[2])
        elif t[0] == 'minera': entry['alvos'] = [full(m) for m in t[1].split(',')]; entry['n'] = int(t[2])
        elif t[0] == 'coleta': entry['alvos'] = [full(t[1])]; entry['n'] = int(t[2])
        elif t[0] == 'elite': entry['alvos'] = [full(t[1])]; entry['nome'] = t[2].replace('_', ' '); entry['n'] = 1
        else: entry['n'] = int(t[1]) if len(t) > 1 else 1
        if relic != '-': entry['reliquia'] = relic if ':' in relic else full(relic)
        purpose[id_] = entry
    for d in catalog:
        used.update(set(d['surface_mobs'] + d['cave_mobs']))

    # --- ilhas repetiveis novas -------------------------------------------------------------------------
    names, sea = [], None
    for line in rows('repetiveis.txt'):
        if line[0] == '@': sea = line[1:]; continue
        biome, name, ore, cave = (x.strip() for x in line.split('|'))
        path = biome.split(':')[1].replace('/', '_')
        id_ = ('sky_' + sea + '_' if sea in ('claro', 'branco', 'afrodite') else 'bioma_') + path
        if id_ in byid or any(n[1] == id_ for n in names): id_ += '_' + biome.split(':')[0][:3]
        names.append((sea, id_, biome, name, [] if ore == '-' else [ORE[o] for o in ore.split()], cave))
    total = len(catalog) + len(names)
    cap = {m: 26 for m in COMMON}
    cap.update({'minecraft:bat': 60, 'minecraft:glow_squid': 34})
    group = lambda m: entities[m]['category']
    monster = lambda m: entities[m].get('enemy') or group(m) == 'monster'

    def choose(pool, want, limit=9):
        pool = [m for m in pool if used[m] < cap.get(m, limit)]
        pool.sort(key=lambda m: (used[m] + (4 if m in COMMON else 0), m))
        got = pool[:want]
        used.update(got)
        return got

    for sea, id_, biome, name, ores, cave in names:
        native = [m for l in biomes[biome]['spawns'].values() for m in l if m in entities]
        under = [m for l in biomes.get(cave, {'spawns': {}})['spawns'].values() for m in l if m in entities]
        land = [m for m in native if group(m) in ('creature', 'misc') and not monster(m)]
        foes = [m for m in native if monster(m)]
        life = [m for m in native if m not in land and m not in foes]
        surface = choose(land, 4) + choose(foes, 3) + choose(life, 3)
        below = choose([m for m in under if m not in surface] + ['minecraft:bat'], 2) + choose([m for m in foes if m not in surface], 2)
        if not below: below = ['minecraft:bat']
        catalog.append({'id': id_, 'name': name, 'sea': sea, 'preferred': biome, 'base': BASE[sea], 'cave': biome if cave == '-' else cave, 'ores': ores,
                        'shape': 'natural', 'repeatable': True, 'surface_mobs': surface, 'cave_mobs': below, 'islet': True})

    # Quem ainda nao tem ilha vai para a ilha repetivel do proprio bioma, a que tiver menos moradores.
    sea_life = {m for s in SEA_BIOME for b in SEA_PATCH[s] if b in biomes for l in biomes[b]['spawns'].values() for m in l}
    like = {m for s in SEA_LIKE.values() for b in s for l in biomes['minecraft:' + b]['spawns'].values() for m in l}
    swim = {full(m) for s in SWIMMERS.values() for m in s.split()}
    placed = lambda: {m for d in catalog for m in d['surface_mobs'] + d['cave_mobs']} | sea_life | like | swim
    repeat = [d for d in catalog if d['repeatable']]
    homes = collections.defaultdict(list)
    for d in catalog:
        for b in {d['preferred'], d['cave']}:
            for l in biomes.get(b, {'spawns': {}})['spawns'].values():
                for m in l: homes[m].append((d, b == d['cave'] and b != d['preferred']))
    done = placed()
    for m in sorted(m for m, v in entities.items() if v['mob'] and m not in done and m in homes):
        spots = [h for h in homes[m] if h[0]['repeatable']] or homes[m]
        spots = [h for h in spots if h[0]['id'] not in ('reino_central', 'trono_do_nucleo')]
        if not spots: continue
        d, below = min(spots, key=lambda h: (len(h[0]['cave_mobs' if h[1] else 'surface_mobs']), h[0]['id']))
        d['cave_mobs' if below else 'surface_mobs'].append(m)

    # Criaturas sem bioma nos mods: colocadas a mao onde combinam.
    for line in rows('moradores_extra.txt'):
        biome, mobs = (x.strip() for x in line.split('|'))
        for d in catalog:
            if d['repeatable'] and d['preferred'] == biome:
                d['surface_mobs'] = list(dict.fromkeys(d['surface_mobs'] + [full(m) for m in mobs.split() if full(m) in entities]))[:32]
                for m in mobs.split():
                    if full(m) not in entities: print('criatura inexistente', m)
                break
        else: print('bioma sem ilha', biome)

    # --- gravacao ---------------------------------------------------------------------------------------
    source['smp']['islets'] = True
    source['smp']['catalog'] = catalog
    source['sea_regions'] = [SEA_PATCH[s] for s in ('americio', 'larimar', 'salmoura', 'heliotropio', 'selenio')]
    write(preset_path, preset)
    tag = OWN / 'tags/worldgen/biome/smp_templates.json'
    listed = {v if isinstance(v, str) else v['id'] for v in json.load(open(tag, encoding='utf8'))['values']}
    listed |= {d[k] for d in catalog for k in ('preferred', 'cave')} | {b for l in SEA_PATCH.values() for b in l}
    write(tag, {'replace': False, 'values': [{'id': b, 'required': False} for b in sorted(listed) if ':' in b]})

    members = collections.defaultdict(set)
    skip = re.compile(r'unseaworthy|has_structure/(trial_chambers|stronghold)')
    for t, values in data['btag'].items():
        for s, refs in SEA_LIKE.items():
            if not skip.search(t) and any('minecraft:' + r in values for r in refs): members[t].add(SEA_BIOME[s])
    for s in SEA_BIOME.values():
        for t in ('minecraft:is_ocean', 'minecraft:is_overworld', 'c:is_ocean', 'c:is_aquatic'): members[t].add(s)
    for t, seas in members.items():
        ns, path = t.split(':')
        write(RES / ns / 'tags/worldgen/biome' / (path + '.json'), {'replace': False, 'values': [{'id': s, 'required': False} for s in sorted(seas)]})
    # Os barcos do jogo continuam navegando: antes nenhum mar do SMP contava como oceano para o Unseaworthy.
    write(RES / 'unseaworthy/tags/worldgen/biome/sinks_boats.json', {'replace': True, 'values': []})
    # As manchas de mod exclusivas de um mar recebem os mesmos nadadores do bioma principal.
    uses = collections.Counter(b for l in SEA_PATCH.values() for b in l)
    for s in SWIMMERS:
        own = [b for b in SEA_PATCH[s] if uses[b] == 1 and not b.startswith('minecraft:')]
        write(OWN / f'tags/worldgen/biome/aguas_{s}.json', {'replace': False, 'values': [SEA_BIOME[s]] + [{'id': b, 'required': False} for b in own]})
    for s, mobs in SWIMMERS.items():
        for ns in sorted({full(m).split(':')[0] for m in mobs.split()}):
            write(OWN / f'neoforge/biome_modifier/mar_{s}_{ns}.json', {
                # O Create Abyss so registra os bichos em desenvolvimento; no jogo final o ovo nao existe e o arquivo tem de ser ignorado.
                'neoforge:conditions': [{'type': 'neoforge:item_exists', 'item': full(m) + '_spawn_egg'} for m in mobs.split() if full(m).startswith(ns + ':')] if ns == 'create_abyss' else [{'type': 'neoforge:mod_loaded', 'modid': ns}], 'type': 'neoforge:add_spawns', 'biomes': f'#tpirateswg:aguas_{s}',
                'spawners': [{'type': full(m), 'weight': 2, 'minCount': 1, 'maxCount': 2} for m in mobs.split() if full(m).startswith(ns + ':') and full(m) in entities]})

    life = collections.defaultdict(set)
    for line in rows('mares.txt'):
        s, mobs = (x.strip() for x in line.split('|'))
        for m in mobs.split() + SWIMMERS[s].split():
            if full(m) in entities: life[full(m)].add(s)
            else: print('bicho de mar inexistente', m)
    write(OWN / 'sea_life.json', {m: sorted(s) for m, s in sorted(life.items())}, True)

    tiers.update(LEVEL_FIX)
    for k in tiers:
        if k.startswith('heralds_luna:') or 'music_disc' in k: tiers[k] = 0  # bandeiras e discos sao enfeite
    write(OWN / 'item_levels.json', {k: v for k, v in sorted(tiers.items()) if v > 0 and ':' in k}, True)
    champions = {s: [full(m) for m in v.split() if full(m) in entities] for s, v in CHAMPIONS.items()}
    write(OWN / 'sea_loot.json', SEA_LOOT | {s: SEA_LOOT['afrodite'][:1] + ['minecraft:gold_ingot:6:14', 'minecraft:quartz:8:20', 'minecraft:blaze_rod:2:5']
                                         for s in ('luxuria', 'flegetonte', 'cemiterio', 'limbo', 'nucleo')})
    write(OWN / 'loot_modifiers/loot_por_mar.json', {'type': 'tpirateswg:loot_por_mar', 'conditions': []})
    write(RES / 'neoforge/loot_modifiers/global_loot_modifiers.json', {'replace': False, 'entries': ['tpirateswg:loot_por_mar']})
    typical = dict(salmoura=2.8, larimar=4.6, heliotropio=4.6, americio=6.9, selenio=6.9, claro=6, branco=7, afrodite=8)
    for i, p in purpose.items():
        level = tiers.get(p.get('reliquia'), 0)
        if level > typical.get(byid[i]['sea'], 9) + 1: print('reliquia forte demais', i, byid[i]['sea'], p['reliquia'], level)
    write(OWN / 'island_purpose.json', {'ilhas': purpose, 'campeoes': champions})

    # Um item de mod ausente invalidaria a tabela inteira no jogo; o tipo proprio so pula a entrada.
    def loot_type(ns): return 'minecraft:item' if ns == 'minecraft' else 'tpirateswg:item_opcional'

    def entry(text, weight=1):
        ns, path, low, high = text.split(':')
        return {'type': loot_type(ns), 'weight': weight, 'name': f'{ns}:{path}', 'functions': [
            {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': int(low), 'max': int(high)}}]}

    def table(s, relic):
        pools = []
        if relic: pools.append({'rolls': 1, 'entries': [{'type': loot_type(relic.split(':')[0]), 'name': relic}]})
        pools.append({'rolls': {'type': 'minecraft:uniform', 'min': 3, 'max': 5}, 'entries': [entry(x) for x in SEA_LOOT[s]]})
        pools.append({'rolls': 2, 'entries': [entry('minecraft:gold_nugget:6:18'), entry('minecraft:emerald:1:4')]})
        return {'type': 'minecraft:chest', 'pools': pools}

    folder = OWN / 'loot_table/tesouro'
    for s in SEA_LOOT: write(folder / f'mar_{s}.json', table(s, None))
    for d in catalog:
        if d['id'] in purpose and d['sea'] in SEA_LOOT: write(folder / f"{d['id']}.json", table(d['sea'], purpose[d['id']].get('reliquia')))

    # --- distancia minima das estruturas e chao dos biomas de outras dimensoes -------------------------------
    grades = {}
    for line in rows('estruturas.txt'):
        level, names_ = line.split('|')
        for pattern in names_.split():
            rx = re.compile(re.escape(pattern).replace(r'\*', '.*') + '$')
            hits = [k for k in reg['structures'] if rx.match(k)]
            if not hits: print('estrutura sem par', pattern)
            for k in hits: grades[k] = float(level)
    write(OWN / 'structure_grades.json', dict(sorted(grades.items())))
    write(OWN / 'foreign_surfaces.json', {a: [b, c] for a, b, c in ([x.strip() for x in l.split('|')] for l in rows('superficies.txt'))})

    # --- conferencia ------------------------------------------------------------------------------------
    now = placed() | {m for l in champions.values() for m in l} | {m for p in purpose.values() if p['tipo'] == 'elite' for m in p['alvos']}
    if len(sys.argv) > 4:
        cross = json.load(open(sys.argv[4], encoding='utf8'))
        now |= set(cross['usedMobs'])
    left = sorted(m for m, v in entities.items() if v['mob'] and m not in now)
    natural = [m for m in left if m in homes or any(m in l for b in biomes.values() for l in b['spawns'].values())]
    count = collections.Counter(m for d in catalog for m in set(d['surface_mobs'] + d['cave_mobs']))
    ores = collections.Counter(o for d in catalog for o in d['ores'])
    print('ilhas', len(catalog), 'novas', len(names), '| mobs sem uso', len(left), 'com bioma natural', len(natural), natural[:40])
    print('mais repetidos', [(m, round(100 * n / len(catalog))) for m, n in count.most_common(12)])
    print('minerios %', {o.split(':')[1]: round(100 * n / len(catalog)) for o, n in ores.most_common()}, 'sem minerio', sum(not d['ores'] for d in catalog))
    print('biomas sem uso', sorted(b for b in biomes if b not in {d[k] for d in catalog for k in ('preferred', 'cave', 'base')}
                                   and b not in {x for l in SEA_PATCH.values() for x in l} and b not in SEA_BIOME.values()))
    print('sem uso', left)


main()
