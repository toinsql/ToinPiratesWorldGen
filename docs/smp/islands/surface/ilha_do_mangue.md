# Ilha do Mangue

## Revisão do autor · bloqueia o aceite

A foto de chão em 1oox07p9 ficou atrás de um tronco. Procurar palafita pronta com estacas visíveis e água passando sob a casa, como na [referência de pântano](https://www.planetminecraft.com/project/swamp-house-full-interior-world-download-included/). Retirado o desenho manual do posto. Não aprovar pela lista de fauna.

As propostas antigas abaixo servem como registro do protótipo.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_do_mangue` · [L679](../../MASTER_PLAN.md#L679) · [Índice das referências](../REFERENCIAS.md) · Anotação 26

## Composição e atividade

Pescar no mirante do mangue e localizar raízes entre canais. [Pesquisa de composição](https://www.planetminecraft.com/project/simple-starters-bayou-abode/). Conservar raios de visão entre raízes e água a partir da cabana de pesca. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `reeds`. Fora do núcleo, procurar reeds, fishing, wood_camp em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomeswevegone:white_mangrove_marshes, alternativa minecraft:plains. Minérios — minecraft:coal_ore.
- Superfície — minecraft:frog, alexsmobs:caiman, minecraft:tropical_fish, naturalist:crab.
- Subsolo — minecraft:lush_caves com minecraft:slime, minecraft:bat, minecraft:glow_squid.
- Mesa de flechas com mão vazia — 4 `cod` → 2 `mangrove_propagule` e 12 `clay_ball` → 1 `fishing_rod`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.


### 18/12 · Salmoura · seed 2235 · avaliação aberta

Seguir o canal raso para pescar à sombra do assoalho, subir à bancada, trocar bacalhau ou argila e retornar pelos propágulos. Entre a casa do Create com dependências e a torre Trek, manter as oito estacas da torre com barro, lanternas e madeira do mangue. A base de terreno em fishing-hut-on-stilts.nbt da pasta do autor exige outra análise de implantação. Em g7cqe767 havia ar sob as estacas. Em wqv0gk6w há água. As copas ainda tapam os postos e falta provar a entrada e as trocas.



Destinos e postos herdados nesta revisão, em ordem de função — reeds, fishing, wood_camp. Ver [procedências e restrições](../../qa/reports/QA_ESTRUTURAS.md#salmoura--18-de-dezembro--acesso-e-habitats). A reutilização de peças fora de vila de mod continua bloqueando o aceite.

Triagem das alternativas externas em ordem de consulta — [market.phantom-node.com](https://market.phantom-node.com/post/barco-con-velas-9i2juxfx) · [minecraft-schematics.com](https://www.minecraft-schematics.com/schematic/8789/) · [shulkr.com](https://www.shulkr.com/en/schematics/MzfyyntwOEci/pond-stash) · [bloxelizer.com](https://bloxelizer.com/schematics/fishing-hut-on-stilts-2). Nenhum arquivo externo novo foi incorporado. Autoria, gratuidade, versão e licença não confirmadas para adoção. Manter a pesquisa de descobertas secundárias. A comparação de diversidade e a visita livre continuam abertas.

## Triagem · S11-1912-04A

A triagem desta ordem comparou em duas vistas as cabanas fisher_1 e fisher_2 do Oh The Biomes We’ve Gone 2.6.4, 15 × 12 × 14 e 17 × 14 × 14. As duas têm solo e água de demonstração presos na base. A alternativa da pasta do autor fishing-hut-on-stilts.nbt, 48 × 30 × 48, inclui 11.409 blocos de água e 7.652 de areia. O arquivo integral substituiria o canal. Para aceitar uma peça, provar quais blocos são da palafita, onde as estacas encostam no fundo e como um barco chega à escada sem cortes de raízes.

A página [Fishing Hut on stilts de KuaDC](https://bloxelizer.com/schematics/fishing-hut-on-stilts-2) anuncia uma peça distinta de 13 × 14 × 24, com 707 blocos, sem água ou terreno na lista de materiais. Pode ser avaliada depois da triagem dos candidatos anteriores e da confirmação do encaixe de desembarque.

## Implantação para QA · S11-1912-04B

Mantida a torre Trek de 12 × 12 × 11 no canal que já registrou água embaixo em wqv0gk6w. O assoalho subiu de Y64 a Y66 para abrir passagem por baixo. As oito estacas originais são prolongadas apenas em suas próprias colunas até encontrar o terreno. A abertura já existente no piso, célula local 7,7, recebe uma escada voltada ao sul, do nível de desembarque à borda do assoalho. Uma coluna sob a viga norte apoia os degraus. O interior, a escada interna do mirante e a bancada de pesca do modelo permanecem. O balcão acompanha os dois blocos de elevação.

A conferência dos dados localizou os oito pés, o vazio do acesso e a bancada na célula 9,4,5. No mundo, entrar de barco pelo lado sul, passar sob a torre entre as estacas, parar junto à nova escada, subir ao balcão e ao mirante e pescar sobre o canal. Conferir continuidade de água e vegetação fora dos blocos da torre, a sustentação das estacas e a leitura da chegada entre as raízes.

## Correção de f8g6gtfz · seed 2235

A rodada mostrou água entre as estacas, mas a torre ficou atrás das copas. O log recusou o tecelão em Y91 e o abrigo em Y94. A torre Trek de 12 × 12 × 11 avançou 24 blocos em direção à boca do mesmo canal, com bancada, escada e mirante preservados. Assim a aproximação passa pelo lado de água da torre, sem remover a cortina de copas. Os apoios continuam nas posições dos próprios postes.

O tecelão 10 × 12 × 11 e o abrigo 7 × 12 × 10 usam os modelos CTOV de pântano já selecionados. A busca troca as clareiras altas por margens baixas, junto ao canal, e procura alternar os lados. Cada peça tem um único chunk candidato por seed e procura localmente quatro orientações. Preserva o solo de apresentação do mundo, usando só os blocos arquitetônicos. A entrada exige espaço à frente da escada inferior e aproximação por água ou solo firme. Quando o primeiro degrau é elevado, recebe um pouso apoiado de um bloco. Logs e folhagem existentes continuam a bloquear encaixes incompatíveis.

Foram conferidas nos NBTs as escadas inferiores e os espaços de aproximação de ambas as variantes. Na seed 2235, conferir uma torre na boca do canal, uma ocorrência de cada posto, água entre as estacas, chegada por barco, escada, bancada e mirante. Registrar posição, giro e apoio. O aviso de escrita distante da flora BWG continua separado de recusas de peças e de erros de acesso.

### 20/12 · Retorno x0_7xp0f

A amostragem de terreno seco devolvia Y63 para colunas submersas comuns. Os dois postos exigiam leito abaixo dessa altura e eram recusados. Agora a busca usa a altura do leito sem o limite de terreno seco. A torre Trek e a bancada avançam 62 blocos rumo à boca do canal a partir da origem do distrito. Tecelão e abrigo procuram encaixes rasos nas duas margens. Estacas e escadas chegam ao leito ou ao desembarque sem nivelar os arredores. A proteção acompanha as células instaladas e os vãos mínimos de acesso durante a decoração de árvores.

Na seed 2235, conferir os três modelos completos, leito e água entre estacas, acesso de barco e escadas, bancada, pesca e mirante. Comparar as palafitas abertas e a vegetação entre elas com o conceito da ficha e registrar qualquer recusa residual.

### 20/12 · Operação Flash

O leito guia a busca da torre Trek e da bancada. O encaixe amostra a base e três linhas do canal voltadas à água. Os dois postos CTOV procuram margens em torno do mesmo ponto. A torre e os postos são instalados no fim da escavação, antes das plantas. Estacas, escadas, vãos sob telhado e o corredor de barco recebem proteção pontual.

O Dungeons and Taverns instalado fornece cinco descobertas isoladas em posições sorteadas pelo terreno. A palafita de pesca tem 5 × 7 × 7 blocos, o posto de mapas 11 × 13 × 7, a cabana de ervas 10 × 8 × 7, o defumador 9 × 9 × 9 e o refúgio 8 × 7 × 9. Foram comparadas as duas vistas do catálogo. O segmento de caminho do mod foi descartado porque a geometria exportada era um piso de terra. A extração local registra os caminhos e hashes em `tools/ilha_do_mangue_flash.json`.

Na rodada da principal, conferir a passagem da água, a bancada e o mirante, os dois postos CTOV, as cinco descobertas e seus acessos. Comparar o número de palafitas e o contato com a água com a referência. Verificar a integridade das células nas quais o QA anterior achou troncos, folhas e vinhas.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Labirinto de raízes e maré. Só com a água baixa se vê a entrada da toca.

- Desafio: Caçar am:caiman 3. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `artifacts:flippers`.
- Minérios: nenhum.
- Moradores na superfície: minecraft:frog, alexsmobs:caiman, minecraft:tropical_fish, naturalist:crab, aquaculture:arrau_turtle, hybrid_aquatic:fiddler_crab.
<!-- /motivo -->
