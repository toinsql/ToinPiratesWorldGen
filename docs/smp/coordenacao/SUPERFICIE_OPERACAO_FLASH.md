# Operação Flash · Restante da Superfície (Larimar, Heliotrópio, Américio e Selênio — 111 ilhas)

> **ORDEM DO AUTOR · 20/12/2026 · OPERAÇÃO FLASH SUPERFÍCIE COMPLETA**
> - **Desconsideradas:** `ilha_real_larimar` e `ilha_real_heliotropio` (reinos grandes demais para a janela Flash).
> - **Ativas:** **109 ilhas** (**91 únicas** distribuídas entre `ilha-01`..`ilha-05` + **18 repetíveis `bioma_*`** exclusivamente na **`ilha-06`**).
> - **Escala ampliada (`SmpAtlas.radiusV2`):** Larimar e Heliotrópio agora geram com diâmetro **1.500–2.100 blocos** (e monumentais até 2.900); **Américio e Selênio (Polos)** geram ainda maiores, **2.000–2.700+ blocos**!
> - **Motor sem conflitos (`SmpOuterSeas.java`):** cada conta edita APENAS seu JSON exclusivo `src/main/resources/data/tpirateswg/outer_seas/ilha_0X.json`, seu script `tools/outer_ilha_0X.py` e sua biblioteca `run/config/tpirateswg/smp-structures/outer_ilha_0X.nbt`. Proteção anti-árvore (`beforeVegetation` + `SmpOutpostGuard`), fundações, amarras, baús e moradores são automáticos!
> - **Regras Flash:** ZERO ajustes finos; 100% fidelidade em escala cheia às referências Flow MCP (`docs/smp/references/conceitos/<id>.png`) e ao plano; **MUITAS estruturas aleatórias interessantes** em cada ilha (5–8+ descobertas); estruturas próprias geradas em Python/NBT permitidas **somente quando necessário e realmente bonitas/cinematográficas**; **ZERO blocos de mods não carregados** nos NBTs; rebalanceamento dinâmico assim que qualquer trabalhador ficar livre!

## Resumo 100% da Cobertura (111/111 ilhas auditadas contra `smp.json`)

| Conta | Tipo | Qtd | Distribuição por mar | JSON / Biblioteca exclusiva | Status |
|---|---|---:|---|---|---|
| **Excluídas** | Ilhas Reais | 2 | `ilha_real_larimar`, `ilha_real_heliotropio` | — | **Desconsideradas pelo autor** |
| **`ilha-01`** | Únicas | 18 | 6 Larimar + 7 Heliotrópio + 5 Américio | `outer_seas/ilha_01.json` · `outer_ilha_01.nbt` | **0/18 (Em obra)** |
| **`ilha-02`** | Únicas | 18 | 6 Larimar + 7 Heliotrópio + 5 Américio | `outer_seas/ilha_02.json` · `outer_ilha_02.nbt` | **0/18 (Em obra)** |
| **`ilha-03`** | Únicas | 18 | 6 Larimar + 8 Heliotrópio + 2 Américio + 2 Selênio | `outer_seas/ilha_03.json` · `outer_ilha_03.nbt` | **0/18 (Em obra)** |
| **`ilha-04`** | Únicas | 18 | 6 Larimar + 7 Heliotrópio + 5 Selênio | `outer_seas/ilha_04.json` · `outer_ilha_04.nbt` | **0/18 (Em obra)** |
| **`ilha-05`** | Únicas | 19 | 5 Larimar + 9 Heliotrópio + 5 Selênio | `outer_seas/ilha_05.json` · `outer_ilha_05.nbt` | **0/19 (Em obra)** |
| **`ilha-06`** | Repetíveis (`bioma_*`) | 18 | 9 Larimar + 9 Heliotrópio (100% não-únicas) | `outer_seas/ilha_06.json` · `outer_ilha_06.nbt` | **0/18 (Em obra)** |
| **TOTAL** | **91 únicas + 18 rep + 2 excl.** | **111** | **Larimar 39 · Heliotrópio 48 · Américio 12 · Selênio 12** | **0 arquivos compartilhados** | **0/109 concluídas** |

## `ilha-01` (18 ilhas)

| # | ID | Mar | Bioma (`smp.json`) | Fauna / Minérios | O que falta (Flash) | Status |
|---:|---|---|---|---|---|---|
| 1 | `ilha_de_gelo` | larimar | `regions_unexplored:frozen_tundra` | rabbit, fox, stray / iron_ore | Selvagem: lagos congelados, gelo compacto, blocos glaciais, ursos polares + 5-7 descobertas geladas. | Pendente |
| 2 | `ilha_iceberg` | larimar | `biomeswevegone:shattered_glacier` | polar_bear, seal / diamond_ore | Ocupação pontual: grande formação de iceberg com interior/gruta gelada explorável + acampamentos/naufrágios. | Pendente |
| 3 | `montanhas_de_gelo` | larimar | `regions_unexplored:icy_heights` | rabbit, fox, stray / iron_ore, emerald_ore | Ocupação pontual: picos de gelo altos, ferro/esmeralda, pontes/postos de mineração nas encostas. | Pendente |
| 4 | `ilha_nevada` | larimar | `biomeswevegone:howling_peaks` | rabbit, fox, stray / iron_ore, emerald_ore | Selvagem: montanhas nevadas, avalanches/encostas íngremes, cabras/animais + 5-6 refúgios/ruínas alpinas. | Pendente |
| 5 | `ilha_de_neve` | larimar | `biomesoplenty:snowy_coniferous_forest` | rabbit, fox, stray / diamond_ore, emerald_ore, iron_ore | Ocupação pontual: floresta nevada de coníferas, criaturas geladas, cabanas de caçadores e grutas. | Pendente |
| 6 | `ilha_de_natal` | larimar | `biomesoplenty:snowy_maple_woods` | rabbit, fox, stray / lapis_ore, redstone_ore | Povoada: vila festiva de Natal (grande pinheiro decorado, presentes, chalés iluminados, cais) + descobertas. | Pendente |
| 7 | `ilha_das_cobras` | heliotropio | `biomesoplenty:fungal_jungle` | anaconda, rattlesnake / iron_ore | Ocupação pontual: selva fúngica fechada, estátuas/templos de serpente em pedra musgosa, cavernas venenosas. | Pendente |
| 8 | `ilha_dos_macacos` | heliotropio | `biomeswevegone:tropical_rainforest` | capuchin_monkey, parrot / coal_ore, redstone_ore | Povoada na copa: vila nas árvores gigantes com pontes suspensas, cabanas elevadas e fauna de macacos. | Pendente |
| 9 | `selva_exotica` | heliotropio | `biomesoplenty:rocky_rainforest` | parrot, ocelot, spider / copper_ore | Selvagem (sem praia): selva rochosa fechada até o mar com templos engolidos pela mata e cachoeiras. | Pendente |
| 10 | `little_garden` | heliotropio | `regions_unexplored:rainforest` | parrot, ocelot, spider / gold_ore | Selvagem monumental: selva pré-histórica, ruínas/acampamentos em escala de gigantes e ossadas de dinossauros. | Pendente |
| 11 | `ilha_jurassica` | heliotropio | `biomeswevegone:fragment_jungle` | parrot, ocelot, spider / gold_ore | Ocupação pontual: selva jurássica, grandes fósseis/esqueletos de dinossauros e acampamentos arqueológicos. | Pendente |
| 12 | `ilha_dos_insetos` | heliotropio | `regions_unexplored:old_growth_bayou` | parrot, ocelot, spider / copper_ore | Selvagem monumental: bayou antigo com cupinzeiros/colmeias colossais em terracota e ninhos gigantes. | Pendente |
| 13 | `ilha_das_aranhas` | heliotropio | `biomesoplenty:spider_nest` | spider / coal_ore | Selvagem: floresta de teias densas, ninhos/casulos gigantes e cavernas tomadas por aranhas. | Pendente |
| 14 | `ilha_do_inverno_eterno` | americio | `regions_unexplored:frozen_pine_taiga` | polar_bear, stray / iron_ore | POLAR (2000-2700b): taiga glacial sob nevascas, arcos de gelo gigantes, cavernas congeladas e bases soterradas. | Pendente |
| 15 | `ilha_do_ultimo_farol` | americio | `biomesoplenty:cold_desert` | polar_bear, stray / zinc_ore | POLAR (2000-2700b): deserto frio escuro dominado por UM farol colossal de pedra com feixe dourado + casa do faroleiro. | Pendente |
| 16 | `ilha_dos_navios_congelados` | americio | `biomeswevegone:shattered_glacier` | polar_bear, stray / iron_ore | POLAR (2000-2700b, contour=archipelago): geleira partida prendendo frota inteira de galeões/fragatas congelados no gelo. | Pendente |
| 17 | `biblioteca_sob_o_gelo` | americio | `regions_unexplored:icy_heights` | polar_bear, stray / lapis_ore, emerald_ore | POLAR (2000-2700b): picos gelados com grande pórtico de caverna abrindo para biblioteca monumental sob o gelo. | Pendente |
| 18 | `santuario_da_asa_norte` | americio | `biomeswevegone:shattered_glacier` | polar_bear, stray / iron_ore | POLAR monumental (2000-2900b): cidadela glacial sagrada com ASAS DE ANJO monumentais em pedra/gelo + templo/escadaria. | Pendente |

## `ilha-02` (18 ilhas)

| # | ID | Mar | Bioma (`smp.json`) | Fauna / Minérios | O que falta (Flash) | Status |
|---:|---|---|---|---|---|---|
| 1 | `ilha_da_nevoa` | larimar | `biomesoplenty:muskeg` | stray, skeleton / iron_ore | Ocupação pontual: pântano boreal nevoento, passarelas, torres veladas e esconderijos de assassinos. | Pendente |
| 2 | `ilha_da_escalada` | larimar | `regions_unexplored:towering_cliffs` | rabbit, fox, stray / iron_ore | Ocupação pontual: montanha vertical monumental (pico), plataformas/acampamentos de subida + santuário no topo. | Pendente |
| 3 | `ilha_da_tempestade` | larimar | `biomeswevegone:howling_peaks` | stray, drowned / copper_ore, diamond_ore | Ocupação pontual: rochedos tempestuosos, para-raios/torres de tempestade, abrigo de pedra e ruínas. | Pendente |
| 4 | `ilha_eletrica` | larimar | `biomeswevegone:dacite_ridges` | rabbit, fox, stray / copper_ore | Ocupação pontual: cristas de dacito, torres de cobre/bobinas antigas, lâmpadas de cobre e máquinas. | Pendente |
| 5 | `ilha_do_relogio` | larimar | `regions_unexplored:windswept_maple_forest` | rabbit, fox, stray / gold_ore, iron_ore | Ocupação pontual: grande torre de relógio em pedra/latão, engrenagens, ruínas temporais e descobertas. | Pendente |
| 6 | `ilha_opalina` | larimar | `biomesoplenty:auroral_garden` | rabbit, fox, stray / lapis_ore | Selvagem/cristais: jardins aurorais, grandes cristais de ametista/prismarinho, grutas luminosas + postos. | Pendente |
| 7 | `ilha_das_flores_gigantes` | heliotropio | `regions_unexplored:flower_fields` | parrot, ocelot, spider / iron_ore, gold_ore | Ocupação pontual: flores gigantes coloridas monumentais (20-35 blocos), chalés florais e pontes. | Pendente |
| 8 | `massive_garden` | heliotropio | `biomeswevegone:overgrowth_woodlands` | parrot, ocelot, spider / copper_ore, redstone_ore, iron_ore | Selvagem monumental: árvores/cogumelos/samambaias em escala colossal, arcos de pedra e veios ricos. | Pendente |
| 9 | `ilha_da_arvore_da_vida` | heliotropio | `regions_unexplored:redwoods` | bee, hummingbird / — | Ocupação pontual monumental (TREE): Árvore da Vida colossal com raízes gigantes, frutos pendurados e santuário interior. | Pendente |
| 10 | `ilha_da_arvore_gigante` | heliotropio | `biomesoplenty:redwood_forest` | parrot, ocelot, spider / iron_ore | Povoada vertical: grande árvore colossal com vila espiralada/casas na copa, pontes e docas elevadas. | Pendente |
| 11 | `ilha_elefante` | heliotropio | `regions_unexplored:baobab_savanna` | elephant / coal_ore | Ocupação pontual: savana de baobás com formação monumental de elefante/tromba + postos de safári. | Pendente |
| 12 | `jaya` | heliotropio | `biomeswevegone:fragment_jungle` | parrot, ocelot, spider / gold_ore, copper_ore, coal_ore | Povoada (contour=skull): silhueta de caveira com baías nos olhos, porto pirata de madeira, tavernas e ruínas na selva. | Pendente |
| 13 | `ilha_dos_frutos_proibidos` | heliotropio | `biomesoplenty:orchard` | parrot, ocelot, spider / — | Ocupação pontual: pomar misterioso de árvores raras, labirinto/santuário de mármore e lanternas. | Pendente |
| 14 | `ilha_do_warden` | americio | `minecraft:deep_dark` | polar_bear, stray / diamond_ore | POLAR (2000-2700b): Deep Dark exposto a céu aberto, portais/arcos monumentais de cidade antiga, sculk e ruínas. | Pendente |
| 15 | `ilha_fantasma` | americio | `biomeswevegone:forgotten_forest` | polar_bear, stray / diamond_ore | POLAR (2000-2700b): floresta esquecida nevoenta, mansão espectral em ruínas, cemitérios e lanternas azuis. | Pendente |
| 16 | `ilha_da_noite_impossivel` | americio | `biomeswevegone:black_forest` | polar_bear, stray / coal_ore | POLAR (2000-2700b): floresta negra opressiva, acampamentos fortificados de lanternas na costa e ruínas sombrias. | Pendente |
| 17 | `ilha_dos_vampiros` | americio | `biomeswevegone:weeping_witch_forest` | polar_bear, stray / lapis_ore | POLAR povoada hostil (2000-2700b): castelo gótico monumental de pedra-negra no pico + vila gótica sombria. | Pendente |
| 18 | `ilha_monocromatica` | americio | `biomeswevegone:pale_bog` | polar_bear, stray / coal_ore, iron_ore | POLAR (2000-2700b): pântano pálido branco-e-preto, monolitos de obsidiana e arcos de pedra branca sobre água escura. | Pendente |

## `ilha-03` (18 ilhas)

| # | ID | Mar | Bioma (`smp.json`) | Fauna / Minérios | O que falta (Flash) | Status |
|---:|---|---|---|---|---|---|
| 1 | `ilha_dos_magos` | larimar | `biomesoplenty:mystic_grove` | rabbit, fox, stray / lapis_ore, emerald_ore | Povoada: academia arcana, torres de magos, biblioteca, observatórios, cais + 5-7 descobertas mágicas. | Pendente |
| 2 | `ilha_da_estrela` | larimar | `biomeswevegone:enchanted_tangle` | rabbit, fox, stray / lapis_ore | Ocupação pontual (contour=star): formato estrela 5 pontas, monolitos nas pontas, torre arcana central hostil. | Pendente |
| 3 | `ilha_da_fonte` | larimar | `biomesoplenty:hot_springs` | rabbit, fox, stray / zinc_ore | Ocupação pontual: fontes termais minerais em terraços, pavilhões de madeira e cavernas minerais. | Pendente |
| 4 | `ilha_da_cachoeira` | larimar | `biomeswevegone:lush_stacks` | salmon, rabbit / zinc_ore | Ocupação pontual: falésias altas com cachoeira monumental e ponto de subida ao céu + cais/postos. | Pendente |
| 5 | `ilha_de_poseidon` | larimar | `regions_unexplored:rocky_reef` | rabbit, fox, stray / copper_ore, zinc_ore | Ocupação pontual: templo marítimo monumental de prismarinho/mármore, tridente gigante e ruínas submersas. | Pendente |
| 6 | `ilha_das_sereias` | larimar | `biomeswevegone:rainbow_beach` | rabbit, fox, stray / — | Povoada aquática (contour=ring/cove): recifes/praia arco-íris, pavilhões perolados sobre a lagoa + descobertas. | Pendente |
| 7 | `ilha_indigena` | heliotropio | `regions_unexplored:sparse_rainforest` | parrot, ocelot, spider / gold_ore | Povoada: aldeia indígena com ocas circulares de palha, totens, praça central com fogueira e canoas. | Pendente |
| 8 | `ilha_do_folclore` | heliotropio | `biomesoplenty:rainforest` | parrot, ocelot, spider / lapis_ore | Ocupação pontual: selva brasileira mística, santuários folclóricos, cabanas ribeirinhas e tochas/lanternas. | Pendente |
| 9 | `ilha_das_miragens` | heliotropio | `regions_unexplored:fungal_fen` | parrot, ocelot, spider / redstone_ore | Ocupação pontual: pântano fúngico psicodélico, cogumelos gigantes luminosos, arcos ilusórios e pavilhões. | Pendente |
| 10 | `ilha_de_cabeca_para_baixo` | heliotropio | `regions_unexplored:spires` | parrot, ocelot, spider / iron_ore, gold_ore | Ocupação pontual: pináculos invertidos, estruturas/ruínas suspensas sob rochedos e mina invertida. | Pendente |
| 11 | `ilha_doce` | heliotropio | `alexscaves:candy_cavity` | — / — | Povoada: ilha de doces/biscoito com castelo doce monumental, casas de gengibre e bengalas doces. | Pendente |
| 12 | `ilha_das_fontes_termais` | heliotropio | `biomesoplenty:hot_springs` | parrot, ocelot, spider / zinc_ore | Ocupação pontual: terraços azuis de fontes termais, gêiseres de vapor e decks/casas de banho de cedro. | Pendente |
| 13 | `ilha_das_raizes_afogadas` | heliotropio | `regions_unexplored:old_growth_bayou` | parrot, ocelot, spider / copper_ore | Ocupação pontual (contour=archipelago): canais navegáveis sob pilares de raízes gigantes de mangue e palafitas. | Pendente |
| 14 | `ilha_dos_camaleoes` | heliotropio | `biomesoplenty:rainforest` | parrot, ocelot, spider / gold_ore | Selvagem: floresta tropical multicolorida com ruínas camufladas em vinhas, poças e descobertas ocultas. | Pendente |
| 15 | `ilha_do_eclipse` | americio | `biomesoplenty:ominous_woods` | polar_bear, stray / lapis_ore | POLAR (2000-2700b): bosques sinistros com anéis astronômicos concêntricos de obsidiana e observatórios do eclipse. | Pendente |
| 16 | `ilha_da_aurora_morta` | americio | `biomesoplenty:auroral_garden` | polar_bear, stray / diamond_ore | POLAR (2000-2700b): jardim auroral cristalizado com obeliscos rúnicos quebrados, poças espectrais e ruínas antigas. | Pendente |
| 17 | `ilha_halloween` | selenio | `biomeswevegone:pumpkin_valley` | zombie, spider / coal_ore | POLAR (2000-2700b): vale de abóboras com abóboras gigantes iluminadas, casas mal-assombradas, torres de bruxa e cemitério. | Pendente |
| 18 | `ilha_dos_olhos` | selenio | `biomeswevegone:weeping_witch_forest` | zombie, spider / mithril_ore | POLAR (2000-2700b): floresta bizarra com totens/olhos gigantes vigiando o mar e ruínas estranhas. | Pendente |

## `ilha-04` (18 ilhas)

| # | ID | Mar | Bioma (`smp.json`) | Fauna / Minérios | O que falta (Flash) | Status |
|---:|---|---|---|---|---|---|
| 1 | `ilha_submersa` | larimar | `regions_unexplored:rocky_reef` | rabbit, fox, stray / — | Ocupação pontual (contour=archipelago + submerged): civilização submarina abandonada, cúpulas e ruínas submersas. | Pendente |
| 2 | `ilha_dos_fosseis_subaquaticos` | larimar | `biomeswevegone:dacite_shore` | rabbit, fox, stray / coal_ore, zinc_ore | Ocupação pontual (submerged+coast): ossadas gigantes pré-históricas no mar raso/costa + acampamento arqueológico. | Pendente |
| 3 | `fortaleza_subaquatica` | larimar | `biomesoplenty:gravel_beach` | rabbit, fox, stray / zinc_ore | Ocupação pontual (submerged+tidal): fortaleza de prismarinho/cobre na linha d'água/fundo, doca de submarino. | Pendente |
| 4 | `ilha_dos_redemoinhos` | larimar | `biomesoplenty:crag` | rabbit, fox, stray / copper_ore | Ocupação pontual (contour=whirlpool): espiral em torno do redemoinho central, destroços e passagem secreta. | Pendente |
| 5 | `ilha_do_tornado` | larimar | `regions_unexplored:spires` | rabbit, fox, stray / copper_ore | Ocupação pontual: pináculos de rocha, funil/torre de vento monumental, bunkers de pedra e ruínas. | Pendente |
| 6 | `ilha_das_torres_gigantes` | larimar | `regions_unexplored:towering_cliffs` | rabbit, fox, stray / coal_ore | Povoada vertical: várias torres medievais gigantes ligadas por pontes elevadas nos penhascos + descobertas. | Pendente |
| 7 | `ilha_do_egito` | heliotropio | `biomeswevegone:mojave_desert` | parrot, ocelot, spider / gold_ore | Povoada (contour=cove): pirâmides escalonadas monumentais, esfinge, obeliscos, bazar de arenito e cais no oásis. | Pendente |
| 8 | `deserto_infinito` | heliotropio | `biomeswevegone:windswept_desert` | parrot, ocelot, spider / gold_ore | Ocupação pontual: dunas vastas, pirâmides semienterradas, poços de petróleo/alcatrão e tendas nômades. | Pendente |
| 9 | `cactos_finados` | heliotropio | `regions_unexplored:saguaro_desert` | parrot, ocelot, spider / emerald_ore | Ocupação pontual (contour=split): duas metades separadas por rio central, cactos gigantes monumentais e pontes. | Pendente |
| 10 | `ilha_do_redemoinho_de_areia` | heliotropio | `regions_unexplored:joshua_desert` | parrot, ocelot, spider / emerald_ore | Ocupação pontual (contour=ring): vórtice de areia/arenito no centro, caravanas soterradas e ruínas. | Pendente |
| 11 | `ilha_do_oeste` | heliotropio | `biomeswevegone:red_rock_valley` | parrot, ocelot, spider / copper_ore | Povoada pequena: cânions vermelhos, arcos naturais, postos comerciais de madeira, caixas d'água e pontes. | Pendente |
| 12 | `ilha_do_velho_oeste` | heliotropio | `biomeswevegone:rugged_badlands` | parrot, ocelot, spider / gold_ore | Povoada (contour=cove): cidade de Velho Oeste completa (saloon, banco, xerife, minas abandonadas e trilhos). | Pendente |
| 13 | `ilha_movel` | heliotropio | `biomesoplenty:tropics` | parrot, ocelot, spider / — | Microilha selvagem (raio 45): pequena ilha tropical compacta com palmeiras, rochedos e poste de amarração. | Pendente |
| 14 | `ilha_zumbificada` | selenio | `biomesoplenty:dead_forest` | zombie, spider / copper_ore | POLAR (2000-2700b): vila portuária abandonada e decadente, navios encalhados na lama e ruínas infestadas. | Pendente |
| 15 | `ilha_morta` | selenio | `biomesoplenty:old_growth_dead_forest` | skeleton, zombie / coal_ore | POLAR (2000-2700b): floresta morta dominada por CRUZ GIGANTESCA de pedra, criptas góticas e mar de lápides. | Pendente |
| 16 | `castelo_negro` | selenio | `biomesoplenty:ominous_woods` | zombie, spider / coal_ore | POLAR monumental (2000-2700b): castelo negro gótico colossal em obsidiana/pedra-negra, torres pontiagudas e ponte arruinada. | Pendente |
| 17 | `ilha_das_profundezas` | selenio | `biomesoplenty:crag` | zombie, spider / mithril_ore | POLAR (2000-2700b, contour=split): fenda abissal imensa revelando moradias subterrâneas escalonadas e pontes suspensas. | Pendente |
| 18 | `santuario_da_asa_sul` | selenio | `biomeswevegone:crimson_tundra` | zombie, spider / mithril_ore | POLAR monumental (2000-2900b): cidadela sombria de tundra carmesim com ASAS DE ANJO monumentais em obsidiana/esmeralda + templo. | Pendente |

## `ilha-05` (19 ilhas)

| # | ID | Mar | Bioma (`smp.json`) | Fauna / Minérios | O que falta (Flash) | Status |
|---:|---|---|---|---|---|---|
| 1 | `cemiterio_das_baleias` | larimar | `biomeswevegone:dacite_shore` | rabbit, fox, stray / iron_ore | Selvagem monumental: esqueletos colossais de baleias e arcos de costelas na costa escura + descobertas. | Pendente |
| 2 | `ilha_das_agulhas_magneticas` | larimar | `biomeswevegone:ironwood_gour` | rabbit, fox, stray / zinc_ore | Ocupação pontual: agulhas de magnetita/basalto inclinadas, navios encalhados e marcos de bússola. | Pendente |
| 3 | `observatorio_boreal` | larimar | `biomesoplenty:auroral_garden` | rabbit, fox, stray / lapis_ore | Ocupação pontual (peak): grande observatório astronômico com cúpula de latão/telescópio + trilhas e cais. | Pendente |
| 4 | `ilha_da_geleira_partida` | larimar | `biomeswevegone:shattered_glacier` | rabbit, fox, stray / diamond_ore | Ocupação pontual (contour=split): geleira partida por cânion azul com grande navio preso no gelo + acampamentos. | Pendente |
| 5 | `porto_dos_quebra_gelos` | larimar | `biomeswevegone:frosted_taiga` | rabbit, fox, stray / iron_ore, zinc_ore | Povoada (contour=cove): porto industrial ártico, estaleiros/docas secas, quebra-gelos ancorados, forjas e armazéns. | Pendente |
| 6 | `ilha_do_vulcao` | heliotropio | `biomesoplenty:volcano` | piglin, magma_cube / iron_ore, coal_ore | Ocupação pontual monumental (contour=ring/vulcao): vulcão/caldeira de lava, entrada do Inferno, portais e bastiões. | Pendente |
| 7 | `ilha_queimada` | heliotropio | `biomesoplenty:wasteland_steppe` | parrot, ocelot, spider / coal_ore | Ocupação pontual: estepe carbonizada, troncos queimados, torres de vigia incendiadas e ruínas em cinzas. | Pendente |
| 8 | `ilha_de_fogo` | heliotropio | `biomesoplenty:volcanic_plains` | blaze / iron_ore, redstone_ore, coal_ore | Ocupação pontual: planícies vulcânicas, rios de magma, fortalezas/braseiros de tijolo do Nether e blazes. | Pendente |
| 9 | `ilha_do_lixao` | heliotropio | `biomesoplenty:wasteland` | parrot, ocelot, spider / copper_ore | Ocupação pontual: pilhas monumentais de sucata de ferro/cobre, navios quebrados, guindastes e barracos. | Pendente |
| 10 | `ilha_do_laboratorio` | heliotropio | `regions_unexplored:ancient_delta` | parrot, ocelot, spider / copper_ore | Ocupação pontual (contour=cove): complexo científico/bunker de ferro e quartzo no penhasco, cúpulas de vidro e doca. | Pendente |
| 11 | `ilha_do_ouro` | heliotropio | `biomeswevegone:atacama_outback` | parrot, ocelot, spider / gold_ore | Ocupação pontual: pedreira a céu aberto com grandes veios de ouro, andaimes, fornalhas e acampamentos contrabandistas. | Pendente |
| 12 | `cidade_de_ouro` | heliotropio | `biomesoplenty:jade_cliffs` | parrot, ocelot, spider / — | Povoada monumental (contour=cove): cidadela dourada escalonada, zigurates/templos de ouro, cachoeiras e portões. | Pendente |
| 13 | `ilha_da_mao` | heliotropio | `biomesoplenty:crag` | parrot, ocelot, spider / coal_ore | Ocupação pontual (contour=hand): formação gigantesca de mão emergindo do oceano + santuários na palma/dedos. | Pendente |
| 14 | `refinaria_perdida` | heliotropio | `biomesoplenty:wasteland` | parrot, ocelot, spider / copper_ore | Ocupação pontual (contour=cove): torres de perfuração, tanques cilíndricos de ferro, tubulações de cobre e píer industrial. | Pendente |
| 15 | `ilha_radioativa` | selenio | `biomesoplenty:wasteland` | slime, zombie, creeper / radrock_uranium_ore, emerald_ore | POLAR (2000-2700b): fábrica nuclear em ruínas com torres de resfriamento, poças verdes de urânio e guindastes. | Pendente |
| 16 | `ilha_do_mar_infinito` | selenio | `biomeswevegone:dead_sea` | zombie, spider / — | POLAR (2000-2700b): mar morto com cais/portal central rodeado por anel surreal de casas idênticas na névoa. | Pendente |
| 17 | `ilha_das_cinzas_verdes` | selenio | `regions_unexplored:ashen_woodland` | zombie, spider / copper_ore | POLAR (2000-2700b): floresta de cinzas petrificadas, poças verdes corrosivas e monolitos/ruínas industriais. | Pendente |
| 18 | `ilha_do_hospital_abandonado` | selenio | `biomeswevegone:pale_bog` | zombie, spider / coal_ore | POLAR (2000-2700b): sanatório/hospital abandonado monumental de várias alas em tijolo/concreto + píer de quarentena. | Pendente |
| 19 | `far_islands` | selenio | `regions_unexplored:spires` | zombie, spider / diamond_ore | POLAR (2000-2700b, contour=archipelago): geometria anômala estilo Far Lands, paredões listrados, blocos suspensos e ruínas. | Pendente |

## `ilha-06` (18 ilhas)

| # | ID | Mar | Bioma (`smp.json`) | Fauna / Minérios | O que falta (Flash) | Status |
|---:|---|---|---|---|---|---|
| 1 | `bioma_snowy_coniferous_forest` | larimar | `biomesoplenty:snowy_coniferous_forest` | wolf, fox, rabbit / coal_ore, iron_ore | Repetível: manter bioma/fauna/minérios/caverna (`dripstone_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 2 | `bioma_frozen_tundra` | larimar | `regions_unexplored:frozen_tundra` | polar_bear, stray, rabbit / iron_ore | Repetível: manter bioma/fauna/minérios/caverna (`dripstone_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 3 | `bioma_frosted_taiga` | larimar | `biomeswevegone:frosted_taiga` | rabbit, wolf / zinc_ore, coal_ore | Repetível: manter bioma/fauna/minérios/caverna (`dripstone_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 4 | `bioma_cold_boreal_taiga` | larimar | `regions_unexplored:cold_boreal_taiga` | fox, moose, wolf / copper_ore | Repetível: manter bioma/fauna/minérios/caverna (`dripstone_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 5 | `bioma_snowblossom_grove` | larimar | `biomesoplenty:snowblossom_grove` | rabbit, fox, sheep / lapis_ore | Repetível: manter bioma/fauna/minérios/caverna (`dripstone_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 6 | `bioma_canadian_shield` | larimar | `biomeswevegone:canadian_shield` | goat, grizzly_bear, fox / iron_ore, zinc_ore | Repetível: manter bioma/fauna/minérios/caverna (`dripstone_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 7 | `bioma_pine_slopes` | larimar | `regions_unexplored:pine_slopes` | wolf, goat / coal_ore | Repetível: manter bioma/fauna/minérios/caverna (`dripstone_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 8 | `bioma_snowy_maple_woods` | larimar | `biomesoplenty:snowy_maple_woods` | rabbit, stray, fox / redstone_ore, iron_ore | Repetível: manter bioma/fauna/minérios/caverna (`dripstone_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 9 | `bioma_eroded_borealis` | larimar | `biomeswevegone:eroded_borealis` | goat, stray, polar_bear / copper_ore, lapis_ore | Repetível: manter bioma/fauna/minérios/caverna (`dripstone_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 10 | `bioma_fungal_jungle` | heliotropio | `biomesoplenty:fungal_jungle` | slime, leafcutter_ant, frog / redstone_ore | Repetível: manter bioma/fauna/minérios/caverna (`lush_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 11 | `bioma_eucalyptus_forest` | heliotropio | `regions_unexplored:eucalyptus_forest` | parrot, sugar_glider, wolf / coal_ore | Repetível: manter bioma/fauna/minérios/caverna (`dripstone_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 12 | `bioma_tropical_rainforest` | heliotropio | `biomeswevegone:tropical_rainforest` | ocelot, toucan, parrot / iron_ore, coal_ore | Repetível: manter bioma/fauna/minérios/caverna (`lush_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 13 | `bioma_rocky_rainforest` | heliotropio | `biomesoplenty:rocky_rainforest` | parrot, tiger, chicken / gold_ore | Repetível: manter bioma/fauna/minérios/caverna (`dripstone_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 14 | `bioma_rainforest` | heliotropio | `regions_unexplored:rainforest` | parrot, frog / iron_ore | Repetível: manter bioma/fauna/minérios/caverna (`dripstone_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 15 | `bioma_white_mangrove_marshes` | heliotropio | `biomeswevegone:white_mangrove_marshes` | frog, mudskipper, tropical_fish / copper_ore | Repetível: manter bioma/fauna/minérios/caverna (`lush_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 16 | `bioma_bayou` | heliotropio | `biomesoplenty:bayou` | frog, crocodile, pig / coal_ore, copper_ore | Repetível: manter bioma/fauna/minérios/caverna (`lush_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 17 | `bioma_dry_bushland` | heliotropio | `regions_unexplored:dry_bushland` | rabbit, husk, armadillo / gold_ore, iron_ore | Repetível: manter bioma/fauna/minérios/caverna (`lush_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |
| 18 | `bioma_mojave_desert` | heliotropio | `biomeswevegone:mojave_desert` | husk, roadrunner / redstone_ore, copper_ore | Repetível: manter bioma/fauna/minérios/caverna (`dripstone_caves`) + pool de **6–8 estruturas variadas** (`pickDiscoveries: 5`) variando por ocorrência. | Pendente |

## Atualização 20/12 · 18h40 · 109/109 Integradas e QA em Lote Iniciado

- **Implementação e integração:** **109/109 (100%)** integradas no branch `codex/integracao-salmoura-1912` (`793` modelos NBT sanitizados para MC 1.21.1, `0` blocos inválidos, `BUILD SUCCESSFUL`).
  - `ilha-01`: 18/18 integradas (145 modelos)
  - `ilha-02`: 18/18 integradas (140 modelos; `jigsaw` sanitizado + patch `custom` em `NaturalChunkGenerator`)
  - `ilha-03`: 18/18 integradas (142 modelos; autorizada ordem `FLASH-SUP-UPGRADE-03` para 4 marcos próprios em `ilha_da_fonte`, `ilha_da_cachoeira`, `ilha_de_poseidon`, `ilha_das_sereias`)
  - `ilha-04`: 18/18 integradas (130 modelos; `jigsaw`/`cataclysm`/`irons_*` sanitizados para vanilla 1.21.1)
  - `ilha-05`: 19/19 integradas (128 modelos; patch `custom` para `ilha_do_vulcao`)
  - `ilha-06`: 18/18 repetíveis integradas (108 modelos)
- **Referências visuais (`docs/smp/references/conceitos/`):** **38/91** prontas (18 via Flow + 20 de Heliotrópio importadas de `PRINCIPALVEJA`).
- **QA em andamento:**
  - `LARIMAR-A` (14 ilhas): rodando agora na seed `2235`.
  - Próximos lotes planejados (0 retestes): `LARIMAR-B` (11 ilhas de Larimar + 4 upgrades da `ilha-03` assim que prontos), `HELIOTROPIO-A` (19 ilhas), `HELIOTROPIO-B` (19 ilhas), `POLOS-A` (12 Américio + 12 Selênio em 2 lotes de 12), `REPETIVEIS-06` (18 biomas).
