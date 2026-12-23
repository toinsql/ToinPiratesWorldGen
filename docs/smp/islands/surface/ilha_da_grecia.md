# Ilha da Grécia

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_da_grecia` · [L682](../../MASTER_PLAN.md#L682) · [Índice das referências](../REFERENCIAS.md) · Anotação 91

## Composição e atividade

Seguir a colunata clara até o templo e trocar mel. [Pesquisa de composição](https://www.planetminecraft.com/project/free-temple-build-parthenon-on-the-acropolis-of-athens/). Verificar o ritmo dos pilares claros contra a cobertura de tijolos e a entrada do templo. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `bandstand`. Fora do núcleo, procurar bandstand, picnic, apiary em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:mediterranean_forest, alternativa minecraft:plains. Minérios — minecraft:iron_ore.
- Superfície — minecraft:goat, minecraft:rabbit, minecraft:bee.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:skeleton, minecraft:glow_squid.
- Mesa de flechas com mão vazia — 2 `honey_bottle` → 3 `golden_carrot` e 8 `copper_ingot` → 1 `spyglass`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 19/12 · S11-1912-01B · implantação em revisão

Ligar o mercado à colmeia da encosta por uma busca de mel.

A implantação de apiary e picnic agora usa clareiras únicas por seed. A colmeia de apiary 3 × 3 × 3 fica duas camadas acima da pedra. Com garrafa vazia na banca, seguir a pista e observar uma abelha visível junto à colmeia. Agachar permite coleta normal. Voltar à banca com mel recebe a segunda garrafa da troca uma vez. O templo continua pendente.

Nos mods, acropolis de Cataclysm é um conjunto fragmentado de combate. Os templos das vilas IBÉRICA, rústica e suíça têm coberturas e torres incompatíveis nos dois ângulos. Busca nominal nos oito arquivos sem templo grego. No acervo do autor, the-parthenon.nbt tem 55 × 40 × 109, com 346 blocos de ouro e 154 de ouro bruto. [29753.schem](https://www.minecraft-schematics.com/schematic/29753/) mede 203 × 71 × 113. Os dois excedem o encaixe sem corte. Não incorporados. Pesquisas seguintes em [Phantom](https://market.phantom-node.com/post/templo-griego-z4rqhh6z), [Minecraft Schematics](https://www.minecraft-schematics.com/schematic/17957/), [Shulkr](https://www.shulkr.com/en/schematics/uExXBtiu9btp/greek-temple-villager-trading-hall) e [Bloxelizer](https://bloxelizer.com/schematics/ancient-greek-temple). Respectivamente 94 × 38 × 59, acesso bloqueado pela verificação do site, blocos de enxofre posteriores ao preset e 107 × 43 × 51. Sem importação. SQUARE e bandstand não representam o conceito.

compileJava em lote passou. Pendente em mundo descartável pela principal — colmeia, abelhas, coleta e comércio. Sem aceite.

### 19/12 · S11-1912-01B/C · Ligar o templo comercial ao apiário e ao piquenique

Substitui a implantação anterior. Fonte do autor em autor-1912/templo-comercial.png, planta e legenda 25 × 18 × 35. A escada de nove blocos leva à nave entre doze bancas. Colunas de quartzo, friso azul, frontão com balança, telha de barro e lanternas. Um ensaio local da geometria com estados simulados contou 5.531 células, três degraus, corredor central 3 × 3 livre e uma banca de flechas. A garrafa aponta para o apiário da rota. Conferir em jogo o encontro da escada com a rua, posição da colmeia, nave, balcão e visada do mar. Friso, estandartes e balança simplificados em blocos. Permanecem pendentes porto, casas próprias e comparação com a referência. compileJava do lote passou.

### 19/12 · S11-1912-01D · Reforçar a vista do frontão e ligar uma residência grega ao templo

O encaixe do templo de 25 × 18 × 35 avalia o perfil da chegada pelo mar. Telhas em degraus e balança de terracota e cobre. Casa do acervo do autor 29465.schem, Ancient Greek House de Losenoc. Conferidos dois ângulos no catálogo, 27 × 19 × 31, interiores, camas, portas, 3.283 células selecionadas. Excluir camada de solo, metadados, inventários e acionadores, manter o apoio sob a porta baixa. Extrair a biblioteca em arquivo privado. Descartadas greekhouse.schem, 37 × 54 × 45 com telhados sobrepostos, ancient-greece-stash, 51 × 59 × 81 com massa de vegetação, e casas Badlands Pueblo com paredes vermelhas e entradas incompatíveis. compileJava dos dez patches passou. Entrega parcial. Pendente cais de pedra clara, demais moradias, percurso desde a água e demonstração da banca no salão.

### 19/12 · S11-1912-01D · Registrar as buscas pelo cais e pelas casas da encosta

Cais de pedra clara solicitado ao autor pela principal, cerca de 15 × 7 × 22, com escada desde a água e entrada na rua. Nos mods, os cais do End do Nova Structures pertencem a outro ambiente e têm módulos dependentes. Nos oito acervos, a única peça pelo nome foi o pier CTOV de pântano. Sem cais nomeado no Structure Pack. Nos gratuitos, o [barco do Phantom](https://market.phantom-node.com/post/barco-medieval-udyzcqq9) é veículo, o [cais medieval](https://www.minecraft-schematics.com/schematic/26407/) com 95 × 36 × 71 inclui um distrito inteiro, o [SeaPort](https://www.shulkr.com/es/schematics/JVfqcSu88kog/seaport) ocupa 80 × 87 e inclui armazém e farol, e a [Fishing Home](https://bloxelizer.com/schematics/fishing-home) é uma palafita de bambu. Nenhuma peça importada desses sites. Nas moradias, examinei os dois ângulos da italian-home e das desert_house0 e desert_house2 de 4 Biome Assets. A primeira inclui a piscina e jardim que destoam da encosta. As outras duas têm terraços, mas a leitura das camadas mostra volume sem piso contínuo nem aposentos mobiliados. Descartadas. A casa de Losenoc permanece fonte da residência implementada. Sem mudança de jogo nesta anotação.

### 19/12 · S11-1912-01D · Implantar o cais do autor abaixo do templo

Fonte original autor-1912/cais-grecia.png. Modelei 15 × 7 × 22 acima da base Y62, com degraus a partir da água, patamar, degraus até a rua, balaustradas, amarras, braseiros, luminárias, carga e pérgola florida. A base submersa se prolonga apenas nas colunas estruturais quando encontra apoio firme. Buscar margem ao lado da visada do templo e usar o roteador para ligar a escadaria à entrada, sem escavar terreno. A rua usa quartzo e postes claros. O ensaio sintético do planejador confirmou o enlace, a sequência de 22 posições, o degrau submerso e a rejeição de área fora da ilha. compileJava dos dez patches passou. Pendente comparar com o original na seed 2235 e conferir aproximação, apoios, percurso, frontão e banca. A proa é contextual e não entrou no modelo.

### 19/12 · S11-1912-01D · Buscar outra margem para o cais pelo leito real

Em f8g6gtfz seed 2235, integrada ccb4502, o templo e a residência apareceram sem reserva do cais. A altura de ruas colapsava o leito em 63 e o cais exigia até 61 na aproximação. Substituir pela leitura de OCEAN_FLOOR_WG e ampliar a procura até 170 blocos para os lados e 184 além da costa estimada. A rua continua ligada à escada real do templo. Simulação com altura 63 no oceano e leito medido separadamente confirmou o acesso entre as escadas e o mercado. compileJava conjunto passou. Patch incremental da ccb4502 passou em git apply --check. Sem confirmação em mundo.

### 19/12 · S11-1912-01D · Procurar o templo na faixa voltada ao mar

A comparação f8g6gtfz mostrou o frontão atrás da vegetação e uma árvore no salão. A leitura do salvo detectou 165 células de tronco ou folha no recorte interno do salão antigo. A posição agora procura uma faixa mais próxima do mar, com deslocamento de busca de 46 blocos e menor preferência pela plataforma alta. A visada se estende até água aberta e penaliza a altura de encostas secas com uma margem para copas. A regra de encaixe continua preservando as árvores e o terreno nos vãos. A sondagem não prevê cada árvore individual, por isso o interior deve ser inspecionado no novo mundo. compileJava conjunto passou. Verificar frontão, nave, escada, banca e cais no mesmo percurso.

### 19/12 · S11-1912-01D · Moradias distintas de pedra clara

A biblioteca privada agora reúne a residência 29465 e duas casas CTOV Desert Oasis. Comparei em dois ângulos as oito variantes pequenas e médias. Escolhi small_4, com terraço baixo e um quarto, e med_2, com volume de encosta e duas camas. A preparação mantém as plantas e entradas originais, usa quartzo na alvenaria, terracota nas telhas superiores e camas azuis próximas ao vocabulário do templo. As peças medem 10 × 9 × 7 e 11 × 10 × 12, com 244 e 562 células. Verifiquei as duas metades de cada porta, seis células de cama no conjunto e a extração de 3.283 células da casa anterior. Nenhum NBT entrou no Git.

Gerar uma nova ilha_da_grecia.nbt com tools/ilha_da_grecia.py e o CTOV privado. compileJava do lote passou. Verificar chegada pelo cais, frontão e interior do templo, três casas e bancas no mesmo percurso. A entrega permanece parcial até a implantação e a prova em jogo.

### 19/12 · S11-1912-01D · Encaixar o templo em pequenas encostas

QA ofn5fnog seed 2235 recusou o templo sob exigência de desnível máximo de um bloco. O templo pode agora procurar encostas com até três blocos de desnível e testar cinco pontos na escada frontal. Mantém preferência pela costa e procura recuos alternativos. O cais faz rota para a entrada escolhida. Apoios de quartzo entram apenas em vazios sob a peça, com solo firme, respeitando a vegetação existente e o limite do chunk ativo. compileJava passou na base 84fbeb7 com Correios. Conferir no jogo cais, árvores, apoios, casas e percurso.

### 20/12 · Reservar o salão e os blocos de Espadachins antes das árvores

x0_7xp0f confirmou uma árvore no salão da Grécia e quatro blocos de Espadachins trocados por troncos. O patch usa a proteção existente em ProtoChunk no estágio de cavernas para reservar os blocos do templo e os espaços de circulação sob o teto. Em Espadachins só reserva as partes sólidas nas duas peças com falha, aprendizes e archery. O uso se limita ao chunk ativo. Não remove árvores existentes, não bloqueia origens fora da peça e preserva os outros temas. compileJava passou sobre e2e5adf. Conferir as duas ilhas separadamente. Visada, cais e ponte continuam em revisão.

### 20/12 · Dar leitura às amarras e à escadaria do cais

Comparação direta de x0_7xp0f com o cais-grecia.png do autor. Mantive a peça de 15 × 7 × 22 e as duas escadas. A alvenaria ganha rodapé de pedra envelhecida, cantos claros e arremates nos pilares. Dois lampiões sobre amarras e correntes junto à face da água dão escala à aproximação. O centro fica livre para desembarque e passagem de carga. compileJava passou no conjunto e2e5adf. Conferir a fachada por baixo, degraus da água, apoios e percurso ao salão protegido.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Oliveiras, mármore e uma oferenda que nunca foi feita ao mar.

- Desafio: Coletar minecraft:honeycomb 4. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `minecraft:golden_apple`.
- Minérios: nenhum.
- Moradores na superfície: minecraft:goat, minecraft:rabbit, minecraft:bee, naturalist:tortoise.
<!-- /motivo -->
