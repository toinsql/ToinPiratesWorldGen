# Ilha da Grécia

## Escopo vigente · 19/12

- **Ilha** — Mercado helênico (vila ou destino com atividade central).
- **Peças** — templo comercial, doze bancas, casas, porto, apiário e piquenique.
- **Vistas** — frontão do mar, colunas, escada e salão.
- **Prova de conclusão** — entrar pelo porto e demonstrar a troca na banca.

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

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_da_grecia.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas templo grego de pedra calcária clara, frontão terracota e colunata escalonada sobre costa mediterrânea de ciprestes, oliveiras e arbustos, junto a um pequeno apiário com apicultor negociando mel. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Abaixo, ver a entrada do templo pelas colunas com colmeias de madeira em primeiro plano e água azul entre rochas.

### 19/12 · S11-1912-01B · implantação em revisão

Ligar o mercado à colmeia da encosta por uma busca de mel.

A implantação de apiary e picnic agora usa clareiras únicas por seed. A colmeia de apiary 3 × 3 × 3 fica duas camadas acima da pedra. Com garrafa vazia na banca, seguir a pista e observar uma abelha visível junto à colmeia. Agachar permite coleta normal. Voltar à banca com mel recebe a segunda garrafa da troca uma vez. O templo continua pendente.

Nos mods, acropolis de Cataclysm é um conjunto fragmentado de combate. Os templos das vilas IBÉRICA, rústica e suíça têm coberturas e torres incompatíveis nos dois ângulos. Busca nominal nos oito arquivos sem templo grego. No acervo do autor, the-parthenon.nbt tem 55 × 40 × 109, com 346 blocos de ouro e 154 de ouro bruto. [29753.schem](https://www.minecraft-schematics.com/schematic/29753/) mede 203 × 71 × 113. Os dois excedem o encaixe sem corte. Não incorporados. Pesquisas seguintes em [Phantom](https://market.phantom-node.com/post/templo-griego-z4rqhh6z), [Minecraft Schematics](https://www.minecraft-schematics.com/schematic/17957/), [Shulkr](https://www.shulkr.com/en/schematics/uExXBtiu9btp/greek-temple-villager-trading-hall) e [Bloxelizer](https://bloxelizer.com/schematics/ancient-greek-temple). Respectivamente 94 × 38 × 59, acesso bloqueado pela verificação do site, blocos de enxofre posteriores ao preset e 107 × 43 × 51. Sem importação. SQUARE e bandstand não representam o conceito.

compileJava em lote passou. Pendente em mundo descartável pela principal — colmeia, abelhas, coleta e comércio. Sem aceite.

### Referência específica do autor · 19/12 · templo-comercial

[Original recebido](../../references/autor-1912/templo-comercial.png). Templo de 25 × 18 × 35 pela legenda e planta, colunas claras, friso azul, frontão com balança, telha terracota, entrada e bancas no salão de trocas. Restrita a esta peça. Pendente de implementação e comparação no cliente.

- 19/12 · S11-1912-01B/C · ilha_da_grecia · cskslo5g · 2235 · Versão SQUARE anterior à imagem do autor. O templo some da chegada marítima. Rua cortada por desnível e vila de madeira genérica sem linguagem grega, noite com fogo à direita. Trocar o núcleo inteiro pela linguagem do templo comercial, conferir ligação do salão ao porto, apiário e piquenique. Exigir vistas externas, interiores e atividade comercial na mudança. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-cskslo5g (leve/screenshots, leve/island-maps e evidence/gradle.log). Pendente. Retestar apenas o que mudar.



### 19/12 · S11-1912-01B/C · Ligar o templo comercial ao apiário e ao piquenique

Substitui a implantação anterior. Fonte do autor em autor-1912/templo-comercial.png, planta e legenda 25 × 18 × 35. A escada de nove blocos leva à nave entre doze bancas. Colunas de quartzo, friso azul, frontão com balança, telha de barro e lanternas. Um ensaio local da geometria com estados simulados contou 5.531 células, três degraus, corredor central 3 × 3 livre e uma banca de flechas. A garrafa aponta para o apiário da rota. Conferir em jogo o encontro da escada com a rua, posição da colmeia, nave, balcão e visada do mar. Friso, estandartes e balança simplificados em blocos. Permanecem pendentes porto, casas próprias e comparação com a referência. compileJava do lote passou.

### 19/12 · S11-1912-01D · ilha_da_grecia · cais liberado

[Referência do cais enviada pelo autor](../../references/autor-1912/cais-grecia.png) após descartes registrados em 0f12ac6. Manter o [templo comercial](../../references/autor-1912/templo-comercial.png). Conferir da água a escada baixa, o patamar de carga entre amarras, o pórtico florido e a subida entre balaustradas e braseiros até a rua. Percorrer do barco à banca sem bloqueio e conferir o contato da alvenaria com a água e o relevo.


### Histórico da entrega até 164f9f4 · preservar o escopo vigente

### 19/12 · S11-1912-01D · Reforçar a vista do frontão e ligar uma residência grega ao templo

O encaixe do templo de 25 × 18 × 35 avalia o perfil da chegada pelo mar. Telhas em degraus e balança de terracota e cobre. Casa do acervo do autor 29465.schem, Ancient Greek House de Losenoc. Conferidos dois ângulos no catálogo, 27 × 19 × 31, interiores, camas, portas, 3.283 células selecionadas. Excluir camada de solo, metadados, inventários e acionadores, manter o apoio sob a porta baixa. Extrair a biblioteca em arquivo privado. Descartadas greekhouse.schem, 37 × 54 × 45 com telhados sobrepostos, ancient-greece-stash, 51 × 59 × 81 com massa de vegetação, e casas Badlands Pueblo com paredes vermelhas e entradas incompatíveis. compileJava dos dez patches passou. Entrega parcial. Pendente cais de pedra clara, demais moradias, percurso desde a água e demonstração da banca no salão.

### 19/12 · S11-1912-01D · Registrar as buscas pelo cais e pelas casas da encosta

Cais de pedra clara solicitado ao autor pela principal, cerca de 15 × 7 × 22, com escada desde a água e entrada na rua. Nos mods, os cais do End do Nova Structures pertencem a outro ambiente e têm módulos dependentes. Nos oito acervos, a única peça pelo nome foi o pier CTOV de pântano. Sem cais nomeado no Structure Pack. Nos gratuitos, o [barco do Phantom](https://market.phantom-node.com/post/barco-medieval-udyzcqq9) é veículo, o [cais medieval](https://www.minecraft-schematics.com/schematic/26407/) com 95 × 36 × 71 inclui um distrito inteiro, o [SeaPort](https://www.shulkr.com/es/schematics/JVfqcSu88kog/seaport) ocupa 80 × 87 e inclui armazém e farol, e a [Fishing Home](https://bloxelizer.com/schematics/fishing-home) é uma palafita de bambu. Nenhuma peça importada desses sites. Nas moradias, examinei os dois ângulos da italian-home e das desert_house0 e desert_house2 de 4 Biome Assets. A primeira inclui a piscina e jardim que destoam da encosta. As outras duas têm terraços, mas a leitura das camadas mostra volume sem piso contínuo nem aposentos mobiliados. Descartadas. A casa de Losenoc permanece fonte da residência implementada. Sem mudança de jogo nesta anotação.

### 19/12 · S11-1912-01D · Implantar o cais do autor abaixo do templo

Fonte original autor-1912/cais-grecia.png. Modelei 15 × 7 × 22 acima da base Y62, com degraus a partir da água, patamar, degraus até a rua, balaustradas, amarras, braseiros, luminárias, carga e pérgola florida. A base submersa se prolonga apenas nas colunas estruturais quando encontra apoio firme. Buscar margem ao lado da visada do templo e usar o roteador para ligar a escadaria à entrada, sem escavar terreno. A rua usa quartzo e postes claros. O ensaio sintético do planejador confirmou o enlace, a sequência de 22 posições, o degrau submerso e a rejeição de área fora da ilha. compileJava dos dez patches passou. Pendente comparar com o original na seed 2235 e conferir aproximação, apoios, percurso, frontão e banca. A proa é contextual e não entrou no modelo.

- 19/12 · ilha_da_grecia · f8g6gtfz seed 2235 · F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log · 21:52:49 SMP missing Greek quay. Correção na mesma conta, base integrada ccb4502 como referência para compartilhados. ajustar a busca no perfil costeiro e a ligação entre a escada e a via. Conferir barco até templo e apoios. Só novo QA após mudança efetiva. Manter ordem e arquivos vigentes.

- 19/12 · ilha_da_grecia · f8g6gtfz · seed 2235 · Comparação evidence/comparacoes/ilha_da_grecia.jpg. Vista mar sem templo nem cais. Vista destino confirma colunas e telhado, mas as copas ocultam o frontão e há árvore dentro do salão na vista interior-salao. Procurar outro encaixe com visada costeira e volume interno desimpedido, sem derrubar a mata. Conferir a escadaria até a banca e a vista de dentro do salão. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log e leve/screenshots/*-ilha_da_grecia-*.png. Retestar só o que mudar.

### 19/12 · S11-1912-01D · Buscar outra margem para o cais pelo leito real

Em f8g6gtfz seed 2235, integrada ccb4502, o templo e a residência apareceram sem reserva do cais. A altura de ruas colapsava o leito em 63 e o cais exigia até 61 na aproximação. Substituir pela leitura de OCEAN_FLOOR_WG e ampliar a procura até 170 blocos para os lados e 184 além da costa estimada. A rua continua ligada à escada real do templo. Simulação com altura 63 no oceano e leito medido separadamente confirmou o acesso entre as escadas e o mercado. compileJava conjunto passou. Patch incremental da ccb4502 passou em git apply --check. Sem confirmação em mundo.

- 19/12 · f8g6gtfz · seed 2235 · ilha_da_grecia · [10 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_da_grecia.jpg) · Templo e casa presentes. Tronco no salão, cais ausente, frontão invisível do mar. Ajustar a implantação sem cortar mata e conferir barco, escadas e bancas.

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_da_grecia · 22h50m58, Incomplete route 0. O templo não encaixou mesmo com 1.200 candidatos. Corrigir busca de encosta com acesso à praia, preservando apoios e árvores. Conferir templo, cais e casas após mudança. Não repetir a exceção do lote vazio já corrigida pela principal. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### 19/12 · S11-1912-01D · Procurar o templo na faixa voltada ao mar

A comparação f8g6gtfz mostrou o frontão atrás da vegetação e uma árvore no salão. A leitura do salvo detectou 165 células de tronco ou folha no recorte interno do salão antigo. A posição agora procura uma faixa mais próxima do mar, com deslocamento de busca de 46 blocos e menor preferência pela plataforma alta. A visada se estende até água aberta e penaliza a altura de encostas secas com uma margem para copas. A regra de encaixe continua preservando as árvores e o terreno nos vãos. A sondagem não prevê cada árvore individual, por isso o interior deve ser inspecionado no novo mundo. compileJava conjunto passou. Verificar frontão, nave, escada, banca e cais no mesmo percurso.

### 19/12 · S11-1912-01D · Moradias distintas de pedra clara

A biblioteca privada agora reúne a residência 29465 e duas casas CTOV Desert Oasis. Comparei em dois ângulos as oito variantes pequenas e médias. Escolhi small_4, com terraço baixo e um quarto, e med_2, com volume de encosta e duas camas. A preparação mantém as plantas e entradas originais, usa quartzo na alvenaria, terracota nas telhas superiores e camas azuis próximas ao vocabulário do templo. As peças medem 10 × 9 × 7 e 11 × 10 × 12, com 244 e 562 células. Verifiquei as duas metades de cada porta, seis células de cama no conjunto e a extração de 3.283 células da casa anterior. Nenhum NBT entrou no Git.

Gerar uma nova ilha_da_grecia.nbt com tools/ilha_da_grecia.py e o CTOV privado. compileJava do lote passou. Verificar chegada pelo cais, frontão e interior do templo, três casas e bancas no mesmo percurso. A entrega permanece parcial até a implantação e a prova em jogo.
