# Ilha das Marés

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_das_mares` · [L694](../../MASTER_PLAN.md#L694) · [Índice das referências](../REFERENCIAS.md)

## Composição e atividade

Mergulhar na entrada da gruta e buscar luz sob a água. [Pesquisa de composição](https://www.9minecraft.net/tideworn-map/). Verificar a porta inferior da gruta entre 0 e 5999 e entre 12000 e 17999 ticks sem trovoada. Na alta, a aproximação por dentro pelo corredor sul aciona a saída automática. Verificar o bloqueio do botão pelo norte. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `tide_grotto`. Fora do núcleo, procurar tide_fisher, tide_chemist e tide_vault em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:wetland, alternativa minecraft:plains. Minérios — nenhum.
- Superfície — minecraft:frog, minecraft:turtle, naturalist:crab.
- Subsolo — minecraft:lush_caves com minecraft:drowned, minecraft:glow_squid, minecraft:bat.
- Barril original com mão vazia — 16 `kelp` → 2 `dried_kelp_block` e 4 `prismarine_shard` → 1 `sea_lantern`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 18/12 · gruta costeira · provisório

ATi Structures Vanilla, data/ati_structures/structure/jungle_grotto.nbt, 48³. Implantar 30 blocos abaixo do piso, com seleção de costa por seed, a 52 blocos do limite estimado. Manter o volume de pedra sob as raízes, musgo, cipós, quedas de água e andar de madeira escura sobre a copa. Comparar as aberturas com a referência 05. Sem importar entidades, inventários, TNT ou geradores. Postos CTOV em data/ctov/structure/village/ — swamp/jobsite/fishing_hut.nbt para pesca, swamp/jobsite/chemist.nbt para preparar poções e jungle/jobsite/vault.nbt para exploração. A versão pantanosa do cofre repetiria a linguagem da cabana sem oferecer outra atividade. Prévia em F:/Minecraft/PiratesWorldGen/smp-qa/tide-grotto.png e resume-ct1, 3 e 6.png. Acervo particular, sem licença de distribuição presumida.

Seguir as quedas até o barril da construção superior, escolher entre comércio de alga e abastecimento no baú alto, buscar o tesouro submerso e descer à porta de ferro na maré baixa. Voltar com prismarinho para obter luz. [Dragontooth Pier de CamNFG](https://www.minecraft-schematics.com/schematic/3223/) não resolve a passagem subterrânea. As buscas externas de cais e grutas continuam incompletas. A porta interna ainda precisa provar que controla o acesso. Não contar os três baús como três atividades distintas. Referência provisória de duas atividades no Bosque, investigação com saque e observação de raposa. Alvo de dez, zero atividades comprovadas em visita livre, déficit dez.

### Seed 2235 · correção e evidências

qtgd1pey, parcial 1319/7308, piso Y65, areia plana e porão exposto, sete plantas duplas sobre pedra perdidas. ryecsig0, parcial 1315/7308, piso Y80, base Y50. O morro verde substituiu a plataforma de areia, o porão ficou enterrado e as plantas duplas sobreviveram. Fotos de mar, chão, panorama, destino, noite e três postos na galeria. O piso diante da gruta ainda tem cortes retos. No panorama, duas rãs e oito tartarugas. À noite, 15 morcegos e três lulas luminosas subterrâneas. Caranguejos e afogados sem prova.

[Relatório](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ryecsig0/evidence/ilha_das_mares-clearings.txt). Cada posto apareceu uma vez. As tabelas buried_treasure, underwater_ruin_big e shipwreck_supply foram gravadas em baús originais. Sem coleta comprovada. Onze divergências impedem aprovação. Na gruta, sete samambaias, uma vinha em espaços de ar e água no lugar da erva marinha acima de folhas de carvalho em (-21978,51,4870). No cofre, um broto RU e uma samambaia. Verificar a entrada superior, a maré e a saída em visita livre. Os três baús, o barril de comércio e a porta interna foram escolhas de implementação. Cópias before-tide-posts-1b967976… e before-tide-ground-7952d3d3… na raiz do QA.


### 18/12 · corredor da gruta · provisória

[Seed 2235, t_9pgafe](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-t_9pgafe/evidence/ilha_das_mares-clearings.txt), mapa parcial 1320/7308. Gradle 0, verificação estrita falhou. Erva marinha e três postos preservados. Em (−21976,69,4881) e (−21980,81,4883) há cipós em ar, sob cipós originais e sem contato lateral. Compatível com crescimento, sem prova temporal. Manter o registro. Fotos mostram corte reto da colina e costa pouco reconhecível. A [referência de cavernas](https://www.windowscentral.com/minecraft-java-edition-caves-and-cliffs-update-release-candidate-1) orienta o contraste entre a boca e a vegetação. Pendente aprofundar a chegada marítima.

Porta (−22007,52,4881), botão (−22008,53,4881) voltado a norte. Busca conservadora a pé, com dois blocos livres, encontrou 945 posições a partir do norte e 94 do sul, sem conexão com a porta fechada. Não exclui natação, saltos ou outra entrada. Liberar saída pela aproximação nos dois blocos ao sul. Barrar o botão pelo norte em alta. Testar simultaneidade e trovoada. Não confundir passagem local com controle da gruta inteira.

Pesquisa de cais após ATi e CTOV. Phantom Node sem peça confirmada, [Gego, Medieval fishing docks](https://www.minecraft-schematics.com/schematic/26407/) grande, .schem, sem passagem de maré demonstrada. Shulkr sem correspondência confirmada. [Fishing Home de JPCore](https://bloxelizer.com/schematics/fishing-home) sobrepõe a pesca. Nenhum download, licença de redistribuição não confirmada.


[Comparação de 12 capturas e seis referências](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/mares-referencias-2235.html). Pequeninos dd5z87h0, Campos de Trevo dcdwllx1 e Marés ikfqa26m, 2235. A rua dos Pequeninos enquadra a porta com vegetação e a luz indica o interior. Nos Campos, flores, troncos e copas criam três planos. Em Marés a relva plana esconde a base da gruta, a praia tem um trecho reto e falta sinal luminoso de entrada. Reprovada visualmente. ikfqa26m parcial 1115/7308. Gradle 0, executor 1, uma vinha em ar. A rotina fechou antes da travessia. Os dois morcegos vistos na superfície à noite nasceram em local permitido segundo o executor.


### 18/12/2026 · Etapa 11 · Marés, Correios e Moinhos

O autor escolheu Pequeninos e Campos de Trevo como referências conjuntas de acabamento para todas as ilhas, junto às referências cinematográficas. [Comparativo 2235](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/mares-referencias-2235.html) com as capturas existentes. Nenhum reteste dos favoritos.

**Marés, provisória e reprovada no visual.** Mudança registrada nas duas seeds — “Saída automática pelo corredor sul e bloqueio do botão norte na maré alta”. Em 2235, [ikfqa26m](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ikfqa26m/evidence/ilha_das_mares-clearings.txt), parcial 1115/7308, oito fotos, Gradle 0 e executor 1. Uma vinha em ar e encerramento antes da passagem. Unificado o critério de encerramento do cliente. Não repetir essa rodada.

Seed 0, [0frdmblq](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0frdmblq/evidence/gradle.log), parcial 1316/6970, oito fotos, Gradle 0. SMP tide exit passed. Porta em (−22364,52,4861), chegada a Z4860,05 em sobrevivência. Baixa abre, alta fecha, aproximação por dentro abre e após atravessar fecha. Preparação por teleporte, sem crédito de visita livre. Falta verificar clique externo, trovoada, jogadores em sentidos opostos e possíveis desvios. [Conferência dos blocos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0frdmblq/evidence/ilha_das_mares-clearings.txt). Executor 1. Três cipós em ar. Os dois primeiros ficam sob cipós do modelo. O terceiro em (−22356,76,4849) tem ar acima e tijolos de pedra a oeste. [Vizinhança no salvo](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0frdmblq/evidence/vine-neighbours.txt). Investigar origem antes de mexer na vegetação. Cada posto apareceu uma vez e as três tabelas de saque estão presentes, sem prova de coleta.

**Próximo trabalho.** Em Marés revisar a transição do gramado para a costa e a entrada visível do mar. O recorte reto e a passagem escura persistem. Não repetir as seeds fotografadas sem nova alteração efetiva. Correios e Moinhos continuam placeholders SQUARE. Comparar a carroça mail_cart com o globo colorido da torre e a oficina grain_workshop com a fábrica CTOV. Integrar serviços e rotas próprias antes do QA. Verificar permissões, implantação, comércio, farinha e entregas no jogo. Biblioteca privada com 108 modelos, sem ativação rural. Não retomar LOD ou mapa completo.

## 18/12 · Revisão da costa, provisória

Sem página própria no índice das fotos do caderno. O plano propõe a gruta condicionada ao mar. O autor reprovou o visual e pediu uma ilha grande com vários segredos, fiel às duas vistas. Comparar [porto](../../references/mares/porto.png) da água com o mercado, estátua e casas em níveis, e [caveira](../../references/mares/caveira.png) com falésia, farol, cascatas e arco. Diâmetro nominal v2 de 2.000 a 2.400 blocos. A enseada ocupa só uma parte da ilha.

A gruta ATi de 48 blocos permanece como destino. Abertura baixa junto à água, luz fria sob a rocha, escala humana. Na margem, madeira iluminada, bancas e telhados em vários patamares. Conferir portas, contraste das fachadas claras e telhas quentes das fotos, vegetação e desníveis a pé. Pequeninos orienta a integração dos acessos. Campos de Trevo orienta o ritmo das copas.

### Peças e descartes

Origens e hashes em tools/smp_salmoura.py, função tide_models. Biblioteca privada, sem autorização presumida de redistribuição. Farol de Fisherman’s Haven, navio de Aquamirae, estátua de Sea Dwellers e seis palmeiras Luminous. Tidal Towns em run/config/tpirateswg/smp-structures/tidal-towns.jar, pasta data/joshie/structure/village/ocean, fornece small_house1, tower_1, waterwheel_house, weaponsmith, large_platform_1 e wonky_1. Descartada straight_pieces_1 pelos vãos no piso. CTOV fornece hospedaria beach/house/mid_2, bancas desert e jungle, estrada e lampião de praia. Conferir 15 peças no salvo, além das palmeiras, gruta e postos. [Importação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/mares-statue.txt). Na biblioteca do autor lighthouse-p0mlizov.nbt, torre listrada de 15 × 37 × 16, maior que o farol de 9 × 26 × 11 escolhido para a crista.

Alternativas consultadas, sem importar arquivos externos. Prioridade aos modelos locais.

1. Phantom Node — [torre](https://market.phantom-node.com/post/simple-lighthou-eew6lpb3), [navio](https://market.phantom-node.com/post/the-black-pearl-ymr4cxq7?from=landing_trending) grande demais para a enseada e [salão](https://market.phantom-node.com/post/trading-hall-bfnebbh5) fechado.
2. Minecraft Schematics — [base de EdCr0w](https://www.minecraft-schematics.com/schematic/5353/), [navio de xRedeyex](https://www.minecraft-schematics.com/schematic/16055/), [arena de BreadBuilds](https://www.minecraft-schematics.com/schematic/25181/). A caveira deve integrar a falésia e a vila precisa de funções próprias.
3. Shulkr — [Coppercliff](https://www.shulkr.com/en/schematics/nn95ZQAhextJ/coppercliff-lighthouse-original-coastal-tower), [Black Pearl](https://www.shulkr.com/en/schematics/Xyx4z2pGWpHR) e [Kame House](https://www.shulkr.com/en/schematics/ZldSVnyXfYRP/kame-house). Evitar uma casa isolada de linguagem diferente.
4. Bloxelizer — [farol](https://bloxelizer.com/schematics/lighthouse-4) e [barco](https://bloxelizer.com/schematics/boat). Funções já cobertas nos mods.

### Percursos a verificar em sobrevivência

- Luz submersa → escolher a baixa ou explorar a costa → atravessar a gruta e localizar a saída sul → voltar com fragmentos para trocar por luz.
- Velas na baía → nadar ou usar barco → procurar o tesouro a bordo → seguir para as provisões do cais e investigar o mapa na roda-d’água → voltar equipado para o mergulho.
- Tridente → examinar a base ou subir até a hospedaria → procurar material de cartografia e ferramentas na forja → buscar o esconderijo do farol e reconhecer a rota do arco pelo alto.

Sete recipientes costeiros com saque previsto. Conferir abertura e recompensa e distinguir segredos de baús à vista. Não contar como sete descobertas confirmadas.

### Segredos ambientais · revisão posterior a 32t48sst

Além dos recipientes, três descobertas de sobrevivência com pistas e recompensas por jogador em SmpTrials. Cada uma pode ser encontrada sem completar as anteriores. As três exigem carta v2. Validar no jogo a permanência das recompensas e ausência de duplicação, a linha de visão e a água navegável.

1. A pista no cais sugere entrar pelo sul. Atravessar de barco o arco oeste sem desmontar para recuperar a luneta do barqueiro.
2. Voltar ao farol de noite e usar a luneta para mirar a cascata a leste do mercado. Recompensa de concha de náutilo.
3. Seguir o brilho para dentro da caverna leste e mergulhar até a galeria inferior. Recompensa de quatro fragmentos de prismarinho, para levar ao barril da gruta na volta.

A rodada 32t48sst mede 1.114 de raio na 2235, terraço em (−22487, 5105), wetland. A compilação isolada da revisão posterior passou. Essas três interações e a correção do encaixe do cais não fazem parte daquela rodada.

### 18/12 · Marés reprovada · 2235 · jeqdi02i

[Resultado dos blocos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-jeqdi02i/evidence/ilha_das_mares-clearings.txt) e [contatos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-jeqdi02i/evidence/mares-contact.txt). Gradle 0, executor 1, 12 fotos, raio 1114, saída sul confirmada, três aldeões no mercado. Faltou tide_vault. No chunk (-1370,328), piso Y95, os 36 centros com margem de um bloco em quatro rotações atingem no mínimo 13 folhas acima do piso. Não cortar as copas. Procurar outro encaixe compatível por seed e garantir o acesso ao subsolo sem preencher a sala ou escavar os vãos naturais. O gerador ignora os blocos de ar do modelo, inclusive os interiores subterrâneos.

As quatro vinhas em ar previsto têm contatos pelas faces gravadas. Oeste Y64 em tufo, norte Y71 em coral de fogo morto, norte Y82 e sul Y90 em tufo. O verificador agora relata contato direto ou pela mesma face da vinha acima. Mantida a reprovação e pendente a conferência da passagem. Sem nova execução do cliente. Verificar os três segredos em sobrevivência após corrigir a implantação. GPT Image em paralelo para as outras ilhas. Marés segue as referências do autor.

### 18/12 · Marés · 2235 · 4wg2hu1g · reprovada

[Comparação da rodada, referências e favoritos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/mares-4wg2hu1g.html). [Blocos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-4wg2hu1g/evidence/ilha_das_mares-clearings.txt). [Foto do cofre](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-4wg2hu1g/leve/screenshots/qa-20261218-232437-ilha_das_mares-posto-tide_vault.png). Mapa parcial 1588/20586. Gradle 0, executor 1. Porta de maré atravessada. Na escada 100 blocos conferidos. No cofre 481 conferidos, uma terra virou relva. Barril com buried_treasure em (-22534,86,5090). A saliência de Y85 para Y83 na saída da boca impede o caminho seco. Vinhas com contato confirmado em tijolos, coral morto e musgo. Falta visita real e coleta.

O cofre CTOV jungle/jobsite/vault agora fica no vão existente da boca, com deriva lateral por seed. Biblioteca sem ar importado para essa peça. Escada de Dungeons and Taverns, data/nova_structures/structure/end_castle/bridge/stairs_slope_b_2.nbt, acabamento em tijolos de pedra. A escada de Iron’s Spells fechava o acesso inferior e a de Create LTAB era um recinto inteiro. Percurso pretendido desde a praia pela encosta até o brilho, escolher subir, abrir a porta e investigar a escada interna para alcançar o barril. Só a tabela está provada.

A captura ainda diverge de caveira.png e porto.png em vegetação, pontes, bandeiras, iluminação, ocupação da encosta e altura aparente do farol. [Skull Pirate Island](https://www.planetminecraft.com/project/skull-pirate-island-tropical-themed/) como pesquisa secundária de tema, sem importar mapa. Autor reiterou fidelidade exata. Para a rodada seguinte, duas casas de Tidal Towns em data/joshie/structure/village/ocean/houses/ no JAR privado tidal-towns.jar, cartographer_tower.nbt com mesa para mapas e fisherman_hut.nbt com armazenamento e escada. Comparados os dois ângulos. São plataformas flutuantes, inadequadas para ocupar a terra. Descartada a torre U Sea v2 em ruínas. Conservar as peças em âmbito local, sem presumir licença de redistribuição.

### 18/12 · Marés, 2235, nsz881j_

[Comparação das 14 capturas com as seis paisagens e as duas referências do autor](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-nsz881j_/evidence/comparacao.jpg) · [Leitura pontual](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-nsz881j_/evidence/vine-camera-review.txt) · [Resultado original](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-nsz881j_/evidence/ilha_das_mares-clearings.txt).

Gradle 0, executor 1 preservado. Mapa parcial de 1578/20586 chunks. A gruta ficou em (-22487,50,5041). O relatório de blocos não acusou erro na porta, mercado ou três baús. A rota do cofre até a água tem 51 passos de grade. Falta jogar e retirar o saque. As únicas divergências eram vinhas em Y74. Em (-22498,5028) a face sul continua acima do muro até pedregulho musgoso em Y75. Em (-22474,5055) chega a folhas de selva ao sul em Y75 e carvalho a oeste em Y77. Leitura direta das duas cadeias, sem repetir o lote. A câmera antiga ocupava andesito em Y76 e Y77. Na galeria nova há luz 8 nos pés e 9 nos olhos, com 16 células livres em Y68. Falta a foto na próxima alteração jogável.

A feira e a casa dupla ocupam a entrada antes dominada pela ruína. A encosta ainda tem poucas fachadas e luzes em comparação com porto.png. O arco parece um tubo com faixas contínuas de rocha nua. A caveira é legível de frente, mas o maxilar termina em paredes retas e a vegetação não acompanha a face como em caveira.png. Rever os pilares e a integração da rocha antes de outra rodada. Ainda faltam a comparação com os favoritos, outras seeds e sobrevivência. Sem aprovação.

### 19/12 · Implementação em revisão

Abertura deslocada lateralmente conforme a altura, dois pilares de raios e topos diferentes, ruído vertical no calcário em lugar de faixas horizontais repetidas. Ajustada a identificação da primeira rocha sobre o vão para permitir trepadeiras. [Pesquisa de perfil](https://www.planetminecraft.com/project/small-pirate-island-separate-schematics/). Manter porto.png e caveira.png como alvo, sem importação desse mapa.

### 19/12 · [Comparação com Pequeninos e Trevos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-asn2tzu1.html)

A gruta passou na conferência do salvo. O arco parecia uma caverna fechada pelas trepadeiras. Canal aberto no lado da enseada e centro do vão livre. O porto continua menos denso e iluminado que porto.png. Acesso a pé, continuidade das copas e luz noturna ainda abaixo da meta. Sem aprovação.

### 19/12 · Saída oeste e iluminação · kr_u_k2d

[Canal, retorno e noite](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-kr_u_k2d/evidence/ilha_das_mares-review.jpg) e [células reais](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-kr_u_k2d/evidence/ilha_das_mares-saved.txt). A saída lateral revela mar, escarpas e vegetação. Mantida a enseada. A distância entre as casas e o vazio atrás do mercado continuam maiores que em porto.png. Falta atravessar de barco e conferir o conjunto em sobrevivência.

[Peças instaladas](../../../../build/tide-light.jpg). BWG 2.6.4 data/biomeswevegone/structure/village/swamp/swamp_lamp_1 e pumpkin_patch/pumpkin_patch_lamp_1, luz protegida por alçapões junto ao comércio e ao piloto. T&T 1.13.11 data/kaisyn/structure/village/jungle_tribal/jungle_lamp_1, quatro tochas de selva perto da forja. Só sobre solo disponível, sem importação de entidades. A opção red_rock_lamp_1 contém uma fogueira em cima. Descartada junto com os [módulos de doca](../../../../build/tide-dock.jpg) de Dungeons and Taverns com conectores isolados e coberturas em camadas repetidas. Uso local, sem presumir redistribuição.

## 19/12 · [Comparação visual c34zz_iv](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-c34zz_iv.html#ilha_das_mares)

Seed 2235. O arco emoldura a água e a cascata esconde uma galeria lateral. A caveira ainda domina a fachada. Faltam a água turquesa, as encostas iluminadas e o conjunto de telhados e trapiches da referência. O ponto de vista do navio e o sentido da luz diferem do original. A galeria atrás da cascata liga o arco e a segunda boca por 78 passos de grade com água em Y62 e três blocos livres de largura e altura. Evidência em galeria-cascata.txt. A vegetação e a iluminação estão abaixo das referências de acabamento, sobretudo entre os dois acessos. Aprovação pendente.

## 19/12 · S11-1912-03B · Conectar os sete trapiches e reduzir a máscara de calcário

Comparação com porto.png, caveira.png e base1912-s4g5qhs_/comparacao.jpg. Inspeção nos dois ângulos de smp_structure_views.render dos modelos privados de salmoura.nbt, incluindo tide_grotto (ATi), cais, mapa, pesca, bazar e garagem. Descartei tide_jetty por descontinuidades no piso. Sem nova importação nem permissão de redistribuição inferida.

O porto deriva com a seed. Desloquei pesca um bloco a leste, mapas dois ao norte, bazar dois a oeste e dois ao norte, garagem dois a oeste e quatro ao norte. A busca ortogonal em Y64 sobre fogueiras, lajes de pinheiro e carvalho e alçapões de pinheiro com Y65 e Y66 livres ligou 1.031 posições dos sete módulos. Nenhum bloco de modelo aquático coincide com outro ou com os lotes terrestres e o caminho. A travessia no jogo ainda precisa confirmar as formas dos blocos, sobretudo na junção estreita da passarela. As barras de borda recebem estacas somente pela água até apoio firme. A face passa de 44 a 36 blocos de largura máxima. Luminárias procuram encosta acima dos serviços. Fundo claro com prismarina e luz local sem trocar o bioma nem alterar a galeria oeste.

compileJava passou. Preservar a evidência c34zz_iv da galeria. Conferir aproximação, noite, estacas e acesso aos mapas e ao bazar. A cor turquesa e a densidade dos telhados na encosta seguem pendentes, sem aprovação.

## 19/12 · S11-1912-03B · Água de Salmoura fora da origem e segunda linha de telhados

f22_ynrn mostrou o recife cinzento. O teste inStartingSea limitava a seleção de mar_salmoura a ±800 em X e Z, muito antes da ilha de seed 2235. Aplicar tools/ilha_das_mares.patch em NaturalBiomeSource para o recife v2, Y48–68 e faixa sul 28–150. Mantida a condição antiga para praias iniciais. Sem outra paleta global. O braço oeste da cascata não foi escavado.

Nos dois ângulos privados CTOV, escolhi kitchen pela cozinha com duas luzes, sea_books pela torre com porta sobre escada e sea_pair pelos dois leitos. Descartei beach_center pelo plano de praça e sea_orchard pelo talhão plano. A frente dos três lotes acompanha a deriva do mercado em níveis 72–74, sem coincidência de blocos com os demais lotes. Lâmpadas procuram seis pontos e pendem sob apoios válidos dos beirais, preservando passagem. Sem novos arquivos de estrutura.

Nos postos de f22_ynrn, as fotos não demonstram todos os pés. tide_chemist tem quatro troncos de apoio em Y local 0 e primeiro degrau no mesmo nível. tide_fisher tem quatro troncos em Y1 sobre 70 células de terra em Y0, enterradas um bloco. A diferença permitida pelo encaixe é de um bloco. Não alterar nem repetir esses postos com base apenas na câmera. Conferir contato em dados salvos se disponível. compileJava e seis patches juntos passaram. Conferir exclusivamente a cor, telhados, portas e iluminação alterados.

## 19/12 · S11-1912-03B · Contato dos oito apoios no salvo f22_ynrn

Inspeção somente leitura das paletas e dos índices dos blocos já salvos em leve/saves/qa-smp-naval/region na seed 2235. Conferidos os quatro cantos após as rotações registradas no log. Em tide_fisher, rotação 2, X −22394 e −22390 combinados com Z 4117 e 4121, há spruce_log em Y97 e Y96 e dirt em Y95. Em tide_chemist, rotação 3, X −22090 e −22084 combinados com Z 3906 e 3910, spruce_log em Y92 toca dirt em Y91 e Y90. Oito apoios com contato contínuo, nenhum vão nesses pés. Não extrapolar a outras seeds nem à galeria. Nenhuma alteração de jogo ou reteste.

## 19/12 · Luzes de chegada nos postes do cais

A rodada ik5b46rx, seed 2235, mostra água turquesa e a segunda linha de telhados iluminada. As luminárias novas marcam a chegada no cais e a roda d’água. Entre os sete módulos aquáticos do acervo local, só tide_quay e tide_wheel têm postes de cerca originais com topo livre e altura adequada. Seleção determinística pelo poste mais ao sul com topo exposto. Vistoria de suporte e ar no chunk ativo antes de colocar. A galeria de 78 passos e o piso dos trapiches ficam preservados. Conferir o cais à noite e a aproximação pelo canal. A luz da passagem oculta continua coberta pela evidência anterior.

## 19/12 · Serviços e iluminação na frente portuária

A comparação f8g6gtfz e porto.png mostra menos volumes e pontos de luz na primeira linha. Aproximei a pilotagem e a forja em três blocos e a vigia em dois, na direção dos trapiches. São os mesmos três volumes já selecionados do acervo privado e o mesmo terreno por seed. A máscara dos volumes deslocados não colidiu com as demais peças nas 13 posições do eixo portuário. Os pontos de luz dos beirais agora favorecem andares baixos sobre os serviços. Mantive o suporte acima e duas células livres abaixo da lanterna. Conferir da água e à noite, subir aos serviços e preservar a evidência dos 78 passos da passagem oculta. compileJava passou.

## 20/12 · Sobrado e beirais iluminados na encosta

A principal confirmou os serviços, a água turquesa, os três caches e a leitura da caveira em x0_7xp0f. Mantive água, navegação e gruta. Escolhi a peça de vila sea_loft já disponível no acervo CTOV local e conferi suas duas vistas 3D. O sobrado fica na segunda linha leste, no patamar Y75, sem repetir uma planta da vila. A máscara de 280 células não encontrou colisões nos 13 deslocamentos do porto. A rouparia, a estalagem, a vigia e o sobrado também passam a pedir luz no terreno. Mais pontos nos beirais preservam altura livre de passagem. compileJava, compilação conjunta e dados JSON passaram. Prova pendente pelo barco, noite e acesso ao sobrado e serviços da encosta.

## 20/12 · FLASH-2012-03 · Postos costeiros fora do porto

O núcleo confirmado, a caveira e a gruta ficaram intactos. Fora do núcleo, a lista de clareiras passa a incluir pesca fishing, serraria saw, abrigo sea_hut e cartografia maps junto dos dois postos anteriores. Conferi as duas vistas dos modelos CTOV. A busca da costa mantém a exclusão em torno do porto e reserva os postos antes da vegetação. Provar chegada, serviços, peças e apoio natural sem repetir a gruta preservada. Compilação conjunta passou.

<!-- motivo -->
## Motivo de existir · 22/12/2026

A cada maré baixa, uma porta aparece por alguns minutos.

- Desafio: Mergulhar (segundos) 30. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `artifacts:charm_of_sinking`.
- Minérios: croptopia:salt_ore.
- Moradores na superfície: minecraft:frog, minecraft:turtle, naturalist:crab, hybrid_aquatic:horseshoe_crab.
<!-- /motivo -->
