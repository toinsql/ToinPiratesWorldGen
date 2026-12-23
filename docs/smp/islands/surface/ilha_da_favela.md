# Ilha da Favela

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_da_favela` · [L681](../../MASTER_PLAN.md#L681) · [Índice das referências](../REFERENCIAS.md) · Anotação 93

## Composição e atividade

Subir os becos por escadas entre casas de fachadas coloridas. [Pesquisa de composição](https://www.planetminecraft.com/project/favela-houses-1/). Comparar os patamares coloridos vistos de baixo e testar todos os degraus até as casas. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `loft`. Fora do núcleo, procurar loft, hut, bard em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma regions_unexplored:towering_cliffs, alternativa minecraft:plains. Minérios — minecraft:copper_ore.
- Superfície — alexsmobs:blue_jay, minecraft:cat, naturalist:bird.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:skeleton, minecraft:spider.
- Mesa de flechas com mão vazia — 12 `clay_ball` → 8 `bricks` e 3 `red_dye` → 8 `red_concrete`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

## 19/12 · S11-1912-03B · Becos em dois ramais de encosta

O conceito ilha_da_favela.png pede patamares coloridos subindo da costa. Em vez dos seis aterros com a mesma casa, o planejador de ruas procura duas ramificações a partir do sobrado alto e favorece desníveis de 2, 4 e 6 blocos, com retorno pela travessa do cartógrafo. A posição de cada porta depende do terreno. A troca de argila por tijolos ou de corante por concreto vermelho passa à mesa de cartografia com mão vazia. Verificar a aproximação inferior e a volta pelas portas do duplex, o bardo e a varanda da taverna.

Inspecionei os dois ângulos privados e portas de loft, hut, maps, duplex, alehouse, books e bard do acervo local de tools/smp_salmoura.py. Descartei cottage por repetir a silhueta térrea. O sobrado 9×11×9 tem escada e dois baús, o duplex 10×13×15 tem porta alta e a oficina 9×10×9 tem uma mesa. Revestimento só em tábuas de carvalho externas. Preservar camas, portas, balcões, biblioteca e interior. Sem importação ou licença de distribuição presumida.

Aplicar tools/ilha_da_favela.patch. compileJava e compilação conjunta dos patches passaram. Conferir sete lotes únicos, encaixe de cada porta, inclinação real, moradores, vegetação e iluminação. Falta provar a vista do mar e a diferença de altura. Sem aprovação.

## 19/12 · Fachadas e encosta voltadas à costa

Na vista do mar de ik5b46rx a encosta domina o quadro e esconde a comunidade. Em solo, há sete lotes na prova de rotas, mas parte dos panos ficou cinza. O centro passa a procurar a costa sul com recuo nominal de 88 blocos, e o planejador continua encaixando portas e becos na altura do relevo. As tábuas externas nos recuos que formam paredes também ganham a cor de cada lote. A regra exige tábuas acima e abaixo para separar paredes de pisos e telhados nos recuos. Sem ampliar a lista de estruturas. Conferir sete encaixes, vista marítima, subida ao cartógrafo e troca real.

## 19/12 · Casario visível da enseada e becos mais curtos

A rodada f8g6gtfz mostra os lotes dispersos em torno da clareira de pedra. O recuo nominal da costa caiu de 88 para 69 blocos e o raio externo dos dois becos de 54 para 45. O planejador considera a obstrução pelo relevo no campo visual do barco, mantendo o encaixe de portas e a procura de desníveis.

No relatório routes-ilha_da_favela.log, as 582 substituições de tábuas são as seis cores da fachada. Para alehouse, as 16 alterações para terracota verde e os dois vasos de papoula correspondem a SmpFavela.facade e à normalização de vasos em SmpModels. Foram contabilizados nove aldeões. Solicito que a principal use essa paleta como expectativa na comparação por bloco, mantendo a prova de portas e orientação. compileJava e compilação conjunta passaram. Conferir os sete lotes, a visada, subir pelos dois becos e realizar a troca no cartógrafo.

## 20/12 · Dois becos voltados à enseada

Os sete lotes e nove moradores aparecem nos registros de x0_7xp0f, com as fachadas ocultas pela encosta. As duas ramificações apontam agora para flancos distintos em direção ao mar, com variação de seed. A ligação da praia procura o lote mais próximo da água e retorna à rede de vielas por solo seco. Mantidos os sete modelos, as terracotas e a mesa do cartógrafo. compileJava e compilação conjunta passaram. Conferir sete encaixes, casario do convés, o aviso de margem sem ligação quando aplicável e a subida até a troca. A paleta do bioma permanece pendente de comparação visual.

## 20/12 · FLASH-2012-03 · Mais fachadas nos dois becos

O morro ainda parecia frio e sem casario no x0_7xp0f. A seleção por seed ganha casa cottage, sobrado hall, cozinha kitchen, galinheiro coop e biblioteca sea_books da biblioteca local, vistos em dois ângulos. Foram escolhidos volumes diferentes, com cores próprias e uso. O mesmo encaixe de dois becos conserva as portas e progride em direção à enseada. A iluminação pode aproximar os postes. A proteção do núcleo vem no patch de Guarda-Chuva e não remove a mata fora dos modelos. Provar do barco, subir ao cartógrafo e fazer a troca. Ainda falta uma prova visual de integração da vegetação e do cais. Compilação conjunta passou.

## 20/12 · FLASH-2012-03 · Cais no pé das vielas

O mesmo modelo de vila CTOV de 5 × 2 × 5, inspecionado em duas vistas, funciona como cais menor sob os becos. É uma peça de vila existente. Favela tem apenas o cais e retém seus próprios serviços e trajeto, sem copiar o barco ou a pousada de Tropical. A busca conecta o lote mais próximo da água e procura banco firme com leito raso, preservando terra, água e vegetação fora dos apoios. Os acessos dos lotes também recebem luz quente quando houver solo livre. Se o terreno recusar o cais, mantém-se a possibilidade de um percurso seco e o log registra a falta de apoio. compileJava, processResources e compilação conjunta com as alterações anteriores passaram. Prova pendente do barco pelo cais, subida pelos becos e troca no cartógrafo.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Cada escada leva a um telhado, e cada telhado conhece um atalho. Subir é o desafio.

- Desafio: Subir até a altura 110. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `artifacts:cloud_in_a_bottle`.
- Minérios: minecraft:copper_ore.
- Moradores na superfície: minecraft:cat, alexsmobs:blue_jay, naturalist:bird, naturalist:lizard.
<!-- /motivo -->
