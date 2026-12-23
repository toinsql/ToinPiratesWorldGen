# Ilha Linda

Salmoura · Marco único em teste. [Plano](../../MASTER_PLAN.md#91-mar-de-salmoura) · [Caderno](../REFERENCIAS.md) 66 · fotos gerais · [Paisagens](../../qa/reports/QA_MONTANHAS.md)

[Elarion](https://www.planetminecraft.com/project/free-elarion-3-5k-rpg-survival-map-1-20-survival-friendly-java-download/) inspira a alternância de pedra, vegetação baixa e campos de flores. Referência apenas visual.

## Permissões do preset

- Bioma preferido `regions_unexplored:flower_fields` e base de contingência `minecraft:plains`.
- Minérios permitidos — nenhum.
- Superfície — minecraft:rabbit, crittersandcompanions:ladybug, naturalist:hedgehog, naturalist:butterfly.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:glow_squid, minecraft:skeleton.

## Carta 2 · Exploração

Buscar trechos de pedra entre as flores e investigar o piso das ruínas à procura de luz de sapo ocre. Piqueniques devem formar pausas no caminho. Peças dos [acervos CTOV e Trek](../ESTRUTURAS.md), conforme o terreno. Verificar variação, acesso e iluminação.

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md) · Ainda sem aprovação. Conferir em 0, 2235 e −117 os encontros efetivos na superfície e em grutas, os pontos externos e a atividade. A lista de espécies permite o nascimento e não garante presença. Falta comparar descobertas com uma repetível do mesmo porte e demonstrar a meta de 5×.

### Cliente 7g3d6bkt · seed 2235

X −8753 Z 4317, diâmetro nominal 1.336. 8 coelhos e 4 ouriços. Campo florido e escarpa costeira visíveis. A amostra não comprova a presença das ruínas. Amostra de animais em torno do panorama, sem censo subterrâneo.

## 19/12 · S11-1912-03B · Pista luminosa nas pedras das ruínas floridas

O conceito ilha_linda.png emoldura o achado entre flores e pedras. A vista de 7g3d6bkt não provou a ruína. Inspecionei a garden_ruin privada de 4×4×6 em duas vistas e nas quatro rotações. Há lajes e degraus sobre parte do piso. O piquenique não tem o pavimento de pedra da pista.

Na variante 2, selecionar um paralelepípedo livre por cima e com terra ou pedra embaixo. O vidro amarelo revela a luz de sapo ocre, que o visitante pode desenterrar ou manter como sinal à noite. No retorno ao campo, a ausência da luz distingue uma ruína explorada. Não retirar flores nem abrir vala. Aplicar tools/ilha_linda.patch. As quatro rotações têm ao menos um candidato no modelo. compileJava e compilação conjunta passaram. Conferir luz, integridade do jardim e retirada em uma ruína nova. O arco florido maior e o baú da referência seguem pendentes. Sem aprovação.

## 19/12 · S11-1912-03B · Uma ruína sobre o piquenique da encosta

Complemento a cd1c931 para layout v2. A malha antiga podia repetir a mesma ruína sem relação com o piquenique. O plano escolhe uma direção pela seed, procura um ponto de terreno com até um bloco de desnível na faixa externa de 72% a 93% do raio e favorece o piquenique abaixo da ruína, mais próximo da água. A única ruína usa a variante de tesouro. A vegetação nasce antes de testar as quatro orientações e posições locais. Registrar como falha se faltar peça, mesmo com posição reservada.

Aplicar tools/ilha_linda_encosta.patch. compileJava, compilação conjunta e aplicação a seco na principal passaram. Conferir os dois pontos de clearings.plan, subida, pista de âmbar e solo. Sem aprovação.

## 20/12 · Baú enterrado sob a pista de âmbar

A ficha exige chegar à ruína e acessar o tesouro e o piquenique. Em ik5b46rx, a ruína 4 × 4 × 6 e a toalha aparecem nas fotos. A pista antiga permitia retirar apenas a luz ocre. O conceito mostra o canto de um baú entre pedras e flores. A mesma pista agora cobre um baú abaixo do pavimento, com uma esmeralda e dois sorteios de sementes de flor-tocha ou bagas brilhantes. A luz ocre fica sob o baú quando houver terra ou pedra. O tesouro é único na mesma ruína, sem duplicar construções ou retirar vegetação. A pista pode ser aberta à mão.

A inspeção do NBT mostrou dois paralelepípedos expostos com ar acima (2,1) e (2,2), preservados pelas rotações. A implantação exige suporte de solo ou pedra e ProtoChunk para guardar o saque. JSON, compileJava e compilação do patch sobre a fonte integrada passaram. Na vistoria dedicada, partir do piquenique, subir até a ruína, reconhecer a pista, retirar o vidro, abrir o baú e recolher o saque. Comparar de novo o enquadramento da ruína e das flores com a referência. O arco maior do conceito continua pendente.

### 20/12 · FLASH-2012-02

Manter tesouro de âmbar e piquenique prévios. Reforçar bosque florido em meio aos campos por árvores de cerejeira e carvalho florido nativos nas manchas livres. Adicionar ruína monumental de MVS 21 × 22 × 18, monumento vegetal 37 × 11 × 37, pilares de pedra, jardim de púlpito, fonte e templo em ruínas Towns and Towers. Preservar pedra musgosa dessas peças e seu tamanho integral. A aproximação sul favorece a ruína de maior altura e os outros destinos variam por seed. Conferir chegada, vegetação, passagem pelo conjunto e o tesouro original.

Fonte das novas peças: mods instalados primeiro (Moogs Voyager Structures 1.21.1, Towns and Towers 1.13.11 e Create LTAB 4.1.1, conforme tools/ilha02_flash_assets.py). Hash de cada NBT conferido com o catálogo local e 33 modelos inspecionados nos dois ângulos; prévias e medidas em F:/Minecraft/PiratesWorldGen/ilha-02-flash-build/build/flash-views-*.jpg e flash-assets-final.log, além de amor-alternativas.jpg. Extração privada apenas de estados de blocos, sem NBT de inventários ou entidade, sem ativar pools. A biblioteca do autor (755 arquivos) foi conferida recursivamente. Verificações Java e recursos no F: concluídas. Implantação no mundo, integridade e aprovação visual cabem à principal.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Um jardim que ninguém plantou. As borboletas só aparecem em volta do que está enterrado.

- Desafio: Percorrer cantos da ilha 6. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `artifacts:lucky_scarf`.
- Minérios: nenhum.
- Moradores na superfície: minecraft:rabbit, crittersandcompanions:ladybug, naturalist:hedgehog, naturalist:butterfly, luminousworld:monarch, luminousworld:spring_azure.
<!-- /motivo -->
