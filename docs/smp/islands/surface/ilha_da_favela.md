# Ilha da Favela

## Escopo vigente · 19/12

- **Ilha** — Comunidade vertical (vila ou destino com atividade central).
- **Peças** — sete lotes, dois becos e comércio.
- **Vistas** — encosta do mar, fachadas, escadas e banca.
- **Prova de conclusão** — subir pelos becos até o cartógrafo e demonstrar a troca.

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

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_da_favela.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é povoada. Mostre apenas uma comunidade costeira vertical numa encosta escarpada tropical, moradias de alvenaria colorida em volumes assimétricos sobre lajes e terraços habitados, varandas distintas, becos estreitos com escadarias sinuosas encaixadas na rocha, vegetação entre desníveis e moradores. Arquitetura própria em todas as fachadas, volumes e entradas variados, caminhos locais acompanhando o terreno, nada de vila genérica.Mar azul profundo, fachadas turquesa, terracota, mostarda, anil. Vista inferior do beco subindo por pátios entre moradias com frestas de vista para o mar.

## 19/12 · S11-1912-03B · Becos em dois ramais de encosta

O conceito ilha_da_favela.png pede patamares coloridos subindo da costa. Em vez dos seis aterros com a mesma casa, o planejador de ruas procura duas ramificações a partir do sobrado alto e favorece desníveis de 2, 4 e 6 blocos, com retorno pela travessa do cartógrafo. A posição de cada porta depende do terreno. A troca de argila por tijolos ou de corante por concreto vermelho passa à mesa de cartografia com mão vazia. Verificar a aproximação inferior e a volta pelas portas do duplex, o bardo e a varanda da taverna.

Inspecionei os dois ângulos privados e portas de loft, hut, maps, duplex, alehouse, books e bard do acervo local de tools/smp_salmoura.py. Descartei cottage por repetir a silhueta térrea. O sobrado 9×11×9 tem escada e dois baús, o duplex 10×13×15 tem porta alta e a oficina 9×10×9 tem uma mesa. Revestimento só em tábuas de carvalho externas. Preservar camas, portas, balcões, biblioteca e interior. Sem importação ou licença de distribuição presumida.

Aplicar tools/ilha_da_favela.patch. compileJava e compilação conjunta dos patches passaram. Conferir sete lotes únicos, encaixe de cada porta, inclinação real, moradores, vegetação e iluminação. Falta provar a vista do mar e a diferença de altura. Sem aprovação.


### Histórico da entrega até f70a6fd · preservar o escopo vigente

## 19/12 · Fachadas e encosta voltadas à costa

Na vista do mar de ik5b46rx a encosta domina o quadro e esconde a comunidade. Em solo, há sete lotes na prova de rotas, mas parte dos panos ficou cinza. O centro passa a procurar a costa sul com recuo nominal de 88 blocos, e o planejador continua encaixando portas e becos na altura do relevo. As tábuas externas nos recuos que formam paredes também ganham a cor de cada lote. A regra exige tábuas acima e abaixo para separar paredes de pisos e telhados nos recuos. Sem ampliar a lista de estruturas. Conferir sete encaixes, vista marítima, subida ao cartógrafo e troca real.

- 19/12 · f8g6gtfz · seed 2235 · ilha_da_favela · [12 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_da_favela.jpg) · Vista mar sem casario, clareira de pedra extensa e moradias esparsas. Conferir diferenças no alehouse em routes-ilha_da_favela.log, distinguir paleta intencional de perda real. Distribuir fachadas nos desníveis e conferir vielas a pé.
