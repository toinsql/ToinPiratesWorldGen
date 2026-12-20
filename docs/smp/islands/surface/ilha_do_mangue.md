# Ilha do Mangue

## Escopo vigente · 19/12

- **Ilha** — Encaixe de pesca no mangue.
- **Peças** — palafita, estacas, mirante e canais entre raízes.
- **Vistas** — chegada de barco, água sob o piso e acesso.
- **Prova de conclusão** — passar sob a casa, desembarcar e pescar no mirante.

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


### Histórico da entrega até a5e134f · preservar o escopo vigente

## Triagem · S11-1912-04A

A triagem desta ordem comparou em duas vistas as cabanas fisher_1 e fisher_2 do Oh The Biomes We’ve Gone 2.6.4, 15 × 12 × 14 e 17 × 14 × 14. As duas têm solo e água de demonstração presos na base. A alternativa da pasta do autor fishing-hut-on-stilts.nbt, 48 × 30 × 48, inclui 11.409 blocos de água e 7.652 de areia. O arquivo integral substituiria o canal. Para aceitar uma peça, provar quais blocos são da palafita, onde as estacas encostam no fundo e como um barco chega à escada sem cortes de raízes.

A página [Fishing Hut on stilts de KuaDC](https://bloxelizer.com/schematics/fishing-hut-on-stilts-2) anuncia uma peça distinta de 13 × 14 × 24, com 707 blocos, sem água ou terreno na lista de materiais. Pode ser avaliada depois da triagem dos candidatos anteriores e da confirmação do encaixe de desembarque.

## Implantação para QA · S11-1912-04B

Mantida a torre Trek de 12 × 12 × 11 no canal que já registrou água embaixo em wqv0gk6w. O assoalho subiu de Y64 a Y66 para abrir passagem por baixo. As oito estacas originais são prolongadas apenas em suas próprias colunas até encontrar o terreno. A abertura já existente no piso, célula local 7,7, recebe uma escada voltada ao sul, do nível de desembarque à borda do assoalho. Uma coluna sob a viga norte apoia os degraus. O interior, a escada interna do mirante e a bancada de pesca do modelo permanecem. O balcão acompanha os dois blocos de elevação.

A conferência dos dados localizou os oito pés, o vazio do acesso e a bancada na célula 9,4,5. No mundo, entrar de barco pelo lado sul, passar sob a torre entre as estacas, parar junto à nova escada, subir ao balcão e ao mirante e pescar sobre o canal. Conferir continuidade de água e vegetação fora dos blocos da torre, a sustentação das estacas e a leitura da chegada entre as raízes.

### 19/12 · [Conceito de composição](../../references/conceitos/ilha_do_mangue.png)

GPT Image. Orienta as vistas da ficha e mantém a ordem das fontes por peça.

> Prancha cinematográfica Minecraft de duas vistas paisagem empilhadas da Ilha do Mangue, sem texto ou interface. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas uma palafita de pesca em madeira com pequeno mirante, escada de desembarque, estacas, canais navegáveis entre raízes de mangues brancos, samambaias, sapos e caranguejos. Sem povoação ao redor. Em cima, chegada na altura de um barco em canal de água esverdeada e transparente até a palafita esguia de madeira envelhecida, telhado inclinado, janelas iluminadas, vão amplo e visível entre estacas sob o assoalho elevado. Embaixo, vista de perto ao nível da água na outra margem do mesmo canal olhando lateralmente através do vão livre entre as estacas, até a escada acessível que leva ao mirante de pesca. Nenhum tronco na frente da vista. Luz diurna filtrada pela mata úmida em camadas, blocos cúbicos e texturas pixeladas à escala jogável, não realista.

- 19/12 · f8g6gtfz · seed 2235 · ilha_do_mangue · [7 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_do_mangue.jpg) · Água visível entre estacas. Torre isolada atrás das copas. mangrove_weaver e mangrove_shelter recusados. Buscar margens naturais para os dois e conferir passagem, escada e mirante. Separar aviso de flora BWG de defeito do modelo.
