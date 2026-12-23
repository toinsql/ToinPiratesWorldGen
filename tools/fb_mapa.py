"""Marcos do mapa: um desenho de tinta e um nome em portugues para cada estrutura do pacote.
Le os JARs de run/mods, grava data/tpirateswg/mapa_estruturas.json e assets/tpirateswg/mapa/*.png. Arte propria."""
import glob, json, os, re, sys, zipfile
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src/main/resources')
INK = {'D': (70, 31, 28), 'B': (113, 60, 50), 'M': (164, 109, 82), 'L': (210, 168, 123), 'P': (239, 209, 159)}
ART = {
'torre': """
..D.D.D.D..
..DLDLDLD..
..DLLLMBD..
...DLLMD...
...DLDMD...
...DLDMD...
...DLLMD...
...DLLBD...
...DLDMD...
...DLLMD...
..DLLLMBD..
..DLLDMBD..
.DDDDDDDDD.""",
'farol': """
.....D.....
....DDD....
.M..DPD..M.
..M.DPD.M..
....DDD....
...DBBBD...
....DLD....
...DLLMD...
...DBBBD...
...DLLMD...
..DLLLLMD..
..DBBBBBD..
..DLLDLMD..
.DDDDDDDDD.""",
'navio': """
......D.......
...LLLDLL.....
..LPPPDPPL.D..
..LPPLDPPL.DL.
..LPPLDPLM.DPL
...LLLDLM..DPL
......D....DL.
D.....D....D.D
DDBBDDDDDDBDDD
.DLLLLLLLLLMD.
..DMDMDMDMDD..
M..DDDDDDDD..M
.MM..MM..MM...""",
'naufragio': """
..D........
..DL....D..
...DL..DM..
...DPLDM...
....DDL....
D...DD.....
DD.DDBD...D
.DLLLLBD.DD
..DMDLLMDD.
M..DDDDLD.M
.MM..MDDMM.
...MM...M..""",
'castelo': """
.....D..D......
D.D..DBBD..D.D.
DDD..DBD...DDD.
DLD.D.D.D..DLD.
DLDDDDDDDDDDLD.
DMDDLLLLLLDDMD.
DLDLLDLLDLLDLD.
DLDLLLLLLLLDLD.
DMDLLMDDMLLDMD.
DLDLLDBBDLLDLD.
DDDDDDBBDDDDDD.""",
'templo': """
......D......
....DDLDD....
..DDLLLLLDD..
DDLLLLMLLLLDD
DDDDDDDDDDDDD
.DLD.DLD.DLD.
.DLD.DLD.DLD.
.DMD.DLD.DMD.
.DLD.DMD.DLD.
.DLD.DLD.DLD.
DDDDDDDDDDDDD
DLLLLLLLLLLMD
DDDDDDDDDDDDD""",
'piramide': """
.......D.......
......DLD......
.....DLLBD.....
....DLLLMBD....
...DLLMLLBBD...
...DDDDDDDDD...
..DLLLLLLMBBD..
.DLLMLDDLLMBBD.
.DDDDDBBDDDDDD.
DLLLLDBBDLLMBBD
DDDDDDDDDDDDDDD""",
'ruina': """
.........D..
DDD.....DLD.
DLD.....DLD.
DLD..D..DMD.
DMD.DLD.DLD.
DLD.DLD..DD.
DLD..DD.....
DMDD...DDD..
DLLD.D.DLLD.
DDDDDDDDDDDD
..M..M...M..""",
'arena': """
...DDDDDDDD...
.DDLDLDLDLDDD.
DLDLLLLLLLLDLD
DLLDDDDDDDDLLD
DLDDPPPPPPDDMD
DDDPPMPPMPPDDD
DLDDPPPPPPDDMD
DLLDDDDDDDDLMD
DLDLDLDLDLDLBD
.DDLDLDLDLDDD.
...DDDDDDDD...""",
'caverna': """
.....DDD......
...DDLLLDD....
..DLLLMLLLD...
.DLLDDDDDLLD..
.DLDDDDDDDLMD.
DLLDDDDDDDDLMD
DLDDDBDDDDDLMD
DLDDDDDDBDDMBD
DLDDDDDDDDDMBD
DDDDDDDDDDDDDD""",
'tenda': """
.....D.D.....
......D......
.....DLD.....
....DLLMD....
....DLLMD....
...DLLDLMD...
..DLLLDLLMD..
..DLLDBDLMD..
.DLLLDBDLLMD.
DLLLDBBBDLLMD
DDDDDDDDDDDDD""",
'santuario': """
D...........D
DDDDDDDDDDDDD
.DBBBBBBBBBD.
..DDDDDDDDD..
...DL...DL...
.DDDDDDDDDDD.
...DL...DL...
...DL...DL...
...DL.D.DL...
...DLDPDDL...
...DLDDDDL...
..DDDDDDDDD..""",
'baleia': """
............D.D
..M.M........D.
...M........DD.
..DDDDD....DDD.
.DLLLLLDDDDLD..
DLLLLLLLLLLMD..
DLDLLLLLLLMBD..
DLLLLLLLLMBD...
.DPPPPPPMBD....
..DDDDDDDD.....""",
'osso': """
.DD......DD.
DPLD....DPLD
DLPLDDDDPLLD
.DDLPPPPLDD.
...DDDDDD...
.D.D.DD.D.D.
.D.D.DD.D.D.
.DD..DD..DD.
.....DD.....""",
'moinho': """
DL.......LD
LDL.....LDL
.LDL...LDL.
..LDLDLDL..
...LDDDL...
..LDLDLDL..
.LDLDLDLDL.
LDL.DLD.LDL
DL.DLLMD.LD
...DLLMD...
..DLLDLMD..
..DLLDLMD..
..DDDDDDD..""",
'oceano': """
.....D.......
....DLD...D..
...DLLMD.DLD.
...DDDDD.DLD.
....DLD..DMD.
.DD.DLD..DLD.
DLLDDLDDDDLDD
DLLLLLLLLLLMD
DDDDDDDDDDDDD
.MM..MM..MM..
M..MM..MM..MM""",
'vulcao': """
....M..M.....
...M.MM..M...
....M..MM....
.....DDD.....
....DBMBD....
...DLDMDBD...
..DLLDMLLBD..
..DLLLDLMBD..
.DLLMLLLLMBD.
DLLLLLMLLLMBD
DDDDDDDDDDDDD""",
'arco': """
..DDDDDDDD..
.DLLLLLLLMD.
DLLLDDDDLLMD
DLLD....DLMD
DLMD....DLBD
DLLD....DMBD
DLLD....DLBD
DMLD....DLBD
DDDD....DDDD""",
'portal': """
DDDDDDDDD
DBMBBBMBD
DBDDDDDBD
DMDPLPDBD
DBDLMLDMD
DBDPLPDBD
DBDLMLDBD
DMDPLPDBD
DBDLMLDMD
DDDDDDDDD""",
'prisao': """
.DDDDDDDDD.
DLLLLLLLLMD
DLDDDDDDDMD
DLDPDPDPDMD
DLDPDPDPDMD
DLDPDPDPDMD
DLDPDPDPDMD
DLDDDDDDDMD
DLLLLLLLLMD
DDDDDDDDDDD""",
'arvore': """
....DDDD.....
..DDLLLLDD...
.DLLLMLLLLD..
DLLMLLLLMLLD.
DLLLLLMLLLLMD
DMLLMLLLLMLMD
.DMLLLLMLLMD.
..DDMDDMDDD..
....DDBD.....
.....DBD.....
.....DBD.....
....DDBDD....""",
'mina': """
.....DDDD...
...DDLLLDD..
..DLDDDDDLD.
.D.D.LDL..DD
...D.LDL...D
.....LDL....
.....LDL....
.....LDL....
..DDDDDDDDD.
..DMDMDMDMD.
...DDDDDDD..""",
'xis': """
DD......DD
DBD....DBD
.DBD..DBD.
..DBDDBD..
...DBBD...
...DBBD...
..DBDDBD..
.DBD..DBD.
DBD....DBD
DD......DD""",
}
# Ordem importa: a primeira palavra que bater decide o desenho.
KIND = [('naufragio', 'shipwreck undead_pirate_ship impaled_icebreaker'), ('baleia', 'whale'), ('navio', 'ship galleon galley corsair boat raft skipper hopper oil_rig sea_fortress tide_breaker blimp heavenly'), ('farol', 'lighthouse whalelight'),
        ('moinho', 'windmill mill'), ('vulcao', 'volcano'), ('osso', 'fossil graveyard bone skeleton skull'), ('prisao', 'prison bastille asylum'), ('arena', 'arena coliseum colossuem challenger battleground'),
        ('piramide', 'pyramid desert_temple jungle_temple'), ('oceano', 'ocean underwater sunken ocean_monument atlantis conduit trident prismarine abyssal seadwellers coral'), ('mina', 'mine mineshaft mining quarry foundry factory forge railroad smith nest'),
        ('castelo', 'castle citadel fort fortress keep palace mansion bastion stronghold acropolis manor bunker outpost'), ('portal', 'portal'), ('vila', 'village town settlement hamlet'),
        ('caverna', 'cave cavern catacomb labyrinth dungeon den hollow grot pit canyon trial chamber crypt'), ('torre', 'tower spire windvane beacon minaret'), ('templo', 'temple cathedral monastery sanctuary church chapel'),
        ('santuario', 'shrine altar statue totem well grove deposit'), ('tenda', 'camp campsite tent'), ('ruina', 'ruin ruins abandoned remains'), ('arco', 'arch bridge spikes rock'), ('arvore', 'tree mushroom palm orchard plateau'),
        ('casa', 'house hut cabin cottage farm pub bathhouse inn tavern shop shelter aviary barn igloo')]
WORDS = {}
# Tabela em linhas simples: palavra inglesa e complemento em portugues (@ concorda com o genero do nome).
for part in """abandoned=abandonad@;ancient=antig@;sunken=afundad@;ruined=em ruínas;ruin=em ruínas;ruins=em ruínas;frozen=congelad@;frosted=congelad@;cursed=amaldiçoad@;infested=infestad@;small=pequen@;large=grande;big=grande;undead=dos mortos-vivos;pirate=pirata;bandit=dos bandidos
illager=dos saqueadores;pillager=dos saqueadores;jungle=da selva;desert=do deserto;snow=da neve;snowy=da neve;taiga=da taiga;plains=da planície;savanna=da savana;mangrove=do mangue;swamp=do pântano;ocean=do oceano;underwater=submers@;birch=das bétulas;cherry=das cerejeiras;spruce=dos abetos;oak=dos carvalhos
dark=sombri@;forest=da floresta;badlands=das terras áridas;nether=do Nether;end=do End;viking=viking;dwarf=dos anões;mushroom=dos cogumelos;merchant=do mercador;fishing=de pesca;sky=do céu;ice=de gelo;warm=das águas quentes;cold=das águas frias;temperate=das águas calmas;heavenly=celestial;mountain=da montanha
evoker=dos invocadores;pyromancer=do piromante;firecaller=do conjurador de fogo;illusioner=do ilusionista;sorcerer=do feiticeiro;diorite=de diorito;deepslate=de ardósia;calcite=de calcita;mechanical=mecânic@;greenwood=do bosque;plague=da peste;scorched=calcinad@;thornborn=dos espinhos;wishing=dos desejos;soul=das almas
burning=em chamas;amethyst=de ametista;occupied=ocupad@;red=vermelh@;white=branc@;lush=verdejante;dripstone=de espeleotemas;prismarine=de prismarinho;prairie=da pradaria;giant=gigante;special=especial;lost=perdid@;underground=subterrâne@;gingerbread=de gengibre;cake=de bolo;donut=de rosquinha;soda=de refrigerante;acid=ácid@
forlorn=esquecid@;umvuthana=dos umvuthana;wrought=de ferro forjado;frostmaw=do Frostmaw;licowitch=da bruxa do alcaçuz;beached=encalhad@;pumpkin=das abóboras;salem=de Salém;skyris=dos skyris;forgotten=esquecid@;floating=flutuante;collector=do colecionador;dragon=do dragão;axolotl=dos axolotes;skull=da caveira;kings=do rei
witch=da bruxa;woodland=da mata;flower=das flores;sand=da areia;stone=de pedra;bamboo=do bambu;acacia=das acácias;palm=das palmeiras;trident=do tridente;conduit=do canalizador;meadow=do prado;beach=da praia;sparse=da mata rala;sunflower=dos girassóis;grove=do arvoredo;crimson=carmesim;warped=distorcid@;basalt=do basalto;wooded=da mata;cave=da caverna;volcano=do vulcão;pub=;kisegi=de Kisegi;shiraz=de Shiraz;kayra=de Kayra""".replace('\n', ';').split(';'):
    k, v = part.split('='); WORDS[k] = v
NOUN = dict(navio=('Navio', 'o'), naufragio=('Naufrágio', 'o'), baleia=('Baleia', 'a'), farol=('Farol', 'o'), moinho=('Moinho', 'o'), vulcao=('Vulcão', 'o'), osso=('Ossada', 'a'), prisao=('Prisão', 'a'), arena=('Arena', 'a'), piramide=('Pirâmide', 'a'), oceano=('Ruínas submersas', 'as'), mina=('Mina', 'a'),
            castelo=('Fortaleza', 'a'), portal=('Portal', 'o'), vila=('Vila', 'a'), caverna=('Masmorra', 'a'), torre=('Torre', 'a'), templo=('Templo', 'o'), santuario=('Santuário', 'o'), tenda=('Acampamento', 'o'), ruina=('Ruínas', 'as'), arco=('Formação de pedra', 'a'), arvore=('Árvore antiga', 'a'), casa=('Casa', 'a'))
# Palavra que troca o nome base: poco nao e santuario, balsa nao e navio.
BASE = [w.split('=') for w in '''well=Poço,o;garden=Jardim,o;stall=Barraca,a;tavern=Taverna,a;farm=Fazenda,a;farmer=Fazenda,a;hut=Cabana,a;huts=Cabanas,as;cabin=Cabana,a;pond=Lagoa,a;lake=Lagoa,a;river=Riacho,o;hole=Lagoa,a;firewatch=Torre de vigia,a;statue=Estátua,a;camp=Acampamento,o;campsite=Acampamento,o
bridge=Ponte,a;castle=Castelo,o;fort=Forte,o;outpost=Posto,o;palace=Palácio,o;manor=Solar,o;graveyard=Cemitério,o;lantern=Lampião,o;pile=Pilha de toras,a;cart=Carroça,a;monument=Monumento,o;raft=Balsa,a;city=Cidade,a;arch=Arco,o;dome=Redoma,a;shrine=Altar,o;altar=Altar,o;tent=Tenda,a;shop=Loja,a;market=Mercado,o;fountain=Fonte,a
crypt=Cripta,a;library=Biblioteca,a;church=Igreja,a;boat=Barco,o;stable=Estábulo,o;barn=Celeiro,o;mushroom=Cogumelo gigante,o;fossil=Fóssil,o;oasis=Oásis,o;remnant=Ruínas,as;outstation=Posto,o;spire=Pináculo,o;spires=Pináculos,os;temple=Templo,o;lighthouse=Farol,o;windmill=Moinho,o;village=Vila,a'''.replace('\n', ';').split(';')]
# Nomes escolhidos um a um, quando a regra ficaria estranha.
NAMED = {'dungeons_arise:keep_kayra': 'Torreão de Kayra', 'dungeons_arise:shiraz_palace': 'Palácio de Shiraz', 'dungeons_arise:typhon': 'Tufão', 'dungeons_arise:greenwood_pub': 'Taverna do bosque', 'dungeons_arise:bathhouse': 'Casa de banhos', 'dungeons_arise:aviary': 'Aviário', 'dungeons_arise:coliseum': 'Coliseu',
         'dungeons_arise:ceryneian_hind': 'Corça de Cerineia', 'dungeons_arise:foundry': 'Fundição', 'dungeons_arise:heavenly_challenger': 'Desafiante celestial', 'dungeons_arise:heavenly_conqueror': 'Conquistador celestial', 'dungeons_arise:heavenly_rider': 'Cavaleiro celestial', 'dungeons_arise:illager_corsair': 'Corsário dos saqueadores',
         'dungeons_arise:illager_galley': 'Galé dos saqueadores', 'dungeons_arise:mechanical_nest': 'Ninho mecânico', 'dungeons_arise:small_blimp': 'Dirigível', 'dungeons_arise:plague_asylum': 'Asilo da peste', 'dungeons_arise:wishing_well': 'Poço dos desejos', 'dungeons_arise:monastery': 'Mosteiro', 'dungeons_arise:kisegi_sanctuary': 'Santuário de Kisegi',
         'cataclysm:acropolis': 'Acrópole', 'cataclysm:burning_arena': 'Arena em chamas', 'cataclysm:sunken_city': 'Cidade afundada', 'cataclysm:ancient_factory': 'Fábrica antiga', 'cataclysm:ruined_citadel': 'Cidadela em ruínas', 'cataclysm:cursed_pyramid': 'Pirâmide amaldiçoada', 'cataclysm:frosted_prison': 'Prisão congelada', 'cataclysm:soul_black_smith': 'Ferreiro das almas', 'cataclysm:amethyst_nest': 'Ninho de ametista',
         'brazil_legends:cuca_hut': 'Cabana da Cuca', 'brazil_legends:saci_deposit': 'Esconderijo do Saci', 'brazil_legends:lost_cathedral': 'Catedral perdida', 'supplementaries:galleon': 'Galeão', 'supplementaries:road_sign': 'Placa de estrada', 'takesapillage:bastille': 'Bastilha', 'minecraft:mansion': 'Mansão da mata', 'minecraft:stronghold': 'Fortaleza do End',
         'minecraft:bastion_remnant': 'Bastião', 'minecraft:fortress': 'Fortaleza do Nether', 'minecraft:end_city': 'Cidade do End', 'minecraft:ancient_city': 'Cidade antiga', 'minecraft:igloo': 'Iglu', 'minecraft:monument': 'Monumento do oceano', 'minecraft:mineshaft': 'Mina abandonada', 'minecraft:trial_chambers': 'Câmaras de desafio', 'minecraft:pillager_outpost': 'Posto dos saqueadores', 'minecraft:buried_treasure': 'Tesouro enterrado',
         'create_ltab:kings_castle': 'Castelo do rei', 'create_ltab:thecastle': 'O castelo', 'create_ltab:oil_rig': 'Plataforma de petróleo', 'create_ltab:railroad': 'Estrada de ferro', 'create_ltab:the_bunker': 'O abrigo', 'create_ltab:not__junos_house': 'A casa que não é da Juno', 'create_ltab:big_windmill': 'Grande moinho', 'create_ltab:quarry': 'Pedreira', 'irons_spellbooks:catacombs': 'Catacumbas', 'irons_spellbooks:citadel': 'Cidadela',
         'irons_spellbooks:ancient_battleground': 'Campo de batalha antigo', 'irons_spellbooks:ice_spider_den': 'Toca da aranha de gelo', 'irons_spellbooks:impaled_icebreaker': 'Quebra-gelo empalado', 'illagerinvasion:labyrinth': 'Labirinto', 'nordic_structures:bigvikingeatinghouse': 'Salão de banquete viking', 'nordic_structures:dwarfcavern_1': 'Caverna dos anões', 'nordic_structures:largevikingvillage': 'Grande vila viking',
         'nordic_structures:tyrfingrshrine': 'Altar da Tyrfing', 'nordic_structures:vikingfarm': 'Fazenda viking', 'nordic_structures:vikingfort': 'Forte viking', 'nordic_structures:vikinglongboatboss': 'Drácar do chefe', 'nordic_structures:specialvikinglongboat_1': 'Drácar', 'nordic_structures:specialvikinglongboat_2': 'Drácar', 'nordic_structures:vikingtent': 'Tenda viking', 'nordic_structures:vikingtower': 'Torre viking',
         'nordic_structures:vikingstatue': 'Estátua viking', 'nordic_structures:vikingstatuebirch': 'Estátua viking', 'nordic_structures:vikingstatueplains': 'Estátua viking', 'aquamirae:surface/arch': 'Arco de gelo', 'aquamirae:surface/spiral': 'Espiral de gelo', 'hybrid_aquatic:whale_fall': 'Carcaça de baleia', 'mowziesmobs:umvuthana_grove': 'Bosque dos umvuthana', 'mowziesmobs:frostmaw_spawn': 'Toca do Frostmaw',
         'skyarena:sky_arena': 'Arena do céu', 'skyarena:ice_arena': 'Arena de gelo', 'treasures_of_the_dead:sea_fortress': 'Fortaleza do mar', 'treasures_of_the_dead:skull_merchant_house': 'Casa do mercador de caveiras', 'alexscaves:licowitch_tower': 'Torre da bruxa do alcaçuz', 'alexscaves:gingerbread_town': 'Vila de gengibre', 'alexscaves:ferrocave': 'Caverna magnética', 'alexscaves:dino_bowl': 'Vale dos dinossauros', 'alexscaves:soda_bottle': 'Garrafa de refrigerante',
         'tpirateswg:porto': 'Porto', 'tpirateswg:doca': 'Doca de conserto', 'tpirateswg:cativeiro': 'Cativeiro', 'tpirateswg:tesouro': 'Tesouro encontrado', 'tpirateswg:gingerbread_town': 'Vila de gengibre'}
FORCE = {'brazil_legends:cuca_hut': 'casa', 'supplementaries:road_sign': 'ruina', 'nordic_structures:bigvikingeatinghouse': 'casa', 'nordic_structures:largevikingvillage': 'vila', 'mowziesmobs:frostmaw_spawn': 'caverna', 'alexscaves:ferrocave': 'caverna', 'alexscaves:dino_bowl': 'arvore', 'dungeons_arise:typhon': 'navio', 'dungeons_arise:small_blimp': 'navio', 'dungeons_arise:ceryneian_hind': 'santuario',
         'tpirateswg:porto': 'navio', 'tpirateswg:doca': 'navio', 'tpirateswg:cativeiro': 'prisao', 'tpirateswg:tesouro': 'xis', 'nordic_structures:dwarfcavern_1': 'caverna', 'minecraft:end_city': 'torre', 'minecraft:ancient_city': 'ruina', 'cataclysm:burning_arena': 'arena', 'alexscaves:soda_bottle': 'santuario', 'nordic_structures:tyrfingrshrine': 'santuario', 'minecraft:buried_treasure': 'xis'}

def ids():
    out = set()
    jars = glob.glob(os.path.join(ROOT, 'run/mods/*.jar')) + glob.glob(os.path.join(ROOT, 'build/moddev/artifacts/neoforge-*-merged.jar'))
    for j in jars:
        try: z = zipfile.ZipFile(j)
        except zipfile.BadZipFile: continue
        for n in z.namelist():
            m = re.match(r'(?:.*/)?data/([^/]+)/worldgen/structure/(.+)\.json$', n)
            if m: out.add(m[1] + ':' + m[2])
    for f in glob.glob(os.path.join(RES, 'data/*/worldgen/structure/**/*.json'), recursive=True):
        p = f.replace('\\', '/').split('/data/')[-1]; out.add(p.split('/')[0] + ':' + p.split('/worldgen/structure/')[1][:-5])
    return sorted(out | set(NAMED))

def kind(id, words):
    if id in FORCE: return FORCE[id]
    path = id.split(':')[1]
    for icon, keys in KIND:
        for k in keys.split():
            if k in words or k + 's' in words or ('_' in k and k in path) or (len(k) > 4 and k in path and not (k == 'grove' and 'mangrove' in path)): return icon
    return 'ruina' if id.startswith(('create_ltab', 'mvs', 'nova_structures')) else 'casa'

def name(id, icon, words):
    if id in NAMED: return NAMED[id]
    noun, g = NOUN.get(icon, ('Construção', 'a'))
    base = ''
    for k, v in BASE:
        if k in words and not (k == 'mushroom' and icon != 'arvore'): noun, g = v.split(','); base = k; break
    extra = []
    for w in words:
        if w == base: continue
        t = WORDS.get(w) or (WORDS.get(w[:-1]) if w.endswith('s') else None)
        if not t or t in extra: continue
        if (icon in ('ruina', 'oceano') or noun == 'Ruínas') and 'ruínas' in t or icon == 'oceano' and w in ('ocean', 'underwater', 'sunken') or icon == 'arvore' and w == 'mushroom': continue
        extra.append(t.replace('@s', g if len(g) > 1 else g + 's').replace('@', g))
    # Adjetivos antes de "do/da", no maximo dois complementos.
    extra.sort(key=lambda t: t.startswith(('d', 'e')) and ' ' in t)
    return ' '.join([noun] + (extra[:2] if len(extra) > 1 and ' ' not in extra[0] else extra[:1]))

def main():
    out = {}
    for id in ids():
        words = [w for w in re.split(r'[_/]|\d+', id.split(':')[1]) if w]
        icon = kind(id, words)
        out[id] = [icon, name(id, icon, words)]
    with open(os.path.join(RES, 'data/tpirateswg/mapa_estruturas.json'), 'w', encoding='utf8', newline='\n') as f: json.dump(out, f, ensure_ascii=False, indent=0)
    folder = os.path.join(RES, 'assets/tpirateswg/mapa'); os.makedirs(folder, exist_ok=True)
    sheet = Image.new('RGB', (1500, 520), (239, 209, 159)); x = y = 8
    for k, art in ART.items():
        rows = art.strip('\n').split('\n'); w = max(map(len, rows))
        im = Image.new('RGBA', (w, len(rows)))
        for j, r in enumerate(rows):
            for i, c in enumerate(r):
                if c in INK: im.putpixel((i, j), (*INK[c], 255))
        im.save(os.path.join(folder, k + '.png'))
        b = im.resize((w * 9, len(rows) * 9), 0)
        if x + b.width > 1490: x, y = 8, y + 140
        sheet.paste(b, (x, y), b); x += b.width + 14
    if len(sys.argv) > 1: sheet.save(sys.argv[1])
    from collections import Counter
    print(len(out), Counter(v[0] for v in out.values()))
    for i, (k, v) in enumerate(out.items()):
        if i % 9 == 0: print(k, v)

if __name__ == '__main__': main()
