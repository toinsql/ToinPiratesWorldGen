# Savana de baobás

## Escopo vigente · 19/12

- **Ilha** — Savana costeira (encaixe de estruturas e segredos).
- **Peças** — baobás, tenda, baú, cercado e três porteiras.
- **Vistas** — copas do mar, abrigo e cercado.
- **Prova de conclusão** — entrar na tenda e conferir escova e porteiras.

Salmoura · Carta 2 · Repetível · Em desenvolvimento, sem aceite.

Perfil `bioma_baobab_savanna` · [L379](../../MASTER_PLAN.md#L379) · [Índice das referências](../REFERENCIAS.md)

## Composição e atividade

Observar gazelas e tatus sob os baobás. [Pesquisa de composição](https://www.planetminecraft.com/project/the-nok11500-bc--ancient-african-culture-on-displays01e03/). Preservar as copas altas em torno dos acampamentos de savana. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `tent`. Fora do núcleo, procurar tent, wood_camp em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomeswevegone:baobab_savanna, alternativa minecraft:plains. Minérios — minecraft:iron_ore, minecraft:copper_ore.
- Superfície — minecraft:horse, alexsmobs:gazelle, minecraft:armadillo.
- Subsolo — minecraft:dripstone_caves com minecraft:skeleton, minecraft:spider.
- Sem balcão central. Verificar o recurso do bioma em cada ocorrência.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Comparar todas as cópias.


### 18/12 · Salmoura · seed 2235 · avaliação aberta

Usar uma tenda como ponto de partida para encontrar uma escova. Procurar um tatu visível junto ao tronco espesso de um baobá, receber duas escamas e voltar para escovar outros animais.

Na carta 2, buscar tent perto da costa, com transição em torno de 165 blocos e uma tentativa por região de 8 × 8 chunks. Saque tpirateswg:chests/baobab no primeiro recipiente existente. A recompensa de exploração é individual por ocorrência. Ainda falta comprovar a atividade em sobrevivência.

Destinos e postos herdados nesta revisão, em ordem de função — tent, wood_camp. Ver [procedências e restrições](../../qa/reports/QA_ESTRUTURAS.md#salmoura--18-de-dezembro--acesso-e-habitats). A reutilização de peças fora de vila de mod continua bloqueando o aceite.

Triagem das alternativas externas em ordem de consulta — [market.phantom-node.com](https://market.phantom-node.com/post/castillo-de-tob-bwvwymse) · [minecraft-schematics.com](https://www.minecraft-schematics.com/schematic/21098/) · [shulkr.com](https://www.shulkr.com/en/schematics/LmCU19qQyqVg/casa-de-fin-y-jake) · [bloxelizer.com](https://bloxelizer.com/schematics). Nenhum arquivo externo novo foi incorporado. Autoria, gratuidade, versão e licença não confirmadas para adoção. Manter a pesquisa de descobertas secundárias. A comparação de diversidade e a visita livre continuam abertas.

[Referência de composição para comparação](https://www.planetminecraft.com/project/savana-style/).

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/bioma_baobab_savanna.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas savana costeira dourada, baobás gigantes de troncos volumosos e copas espalhadas, rocha ferruginosa, gazelas e tatus, um acampamento discreto de uma tenda e pequeno cercado de madeira. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Abaixo tatu entre ervas em primeiro plano e gazelas à sombra de um baobá.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

Biblioteca privada ativa savanna_shelter 7 × 10 × 7, cama laranja, lanternas e baú, e savanna_fold 12 × 7 × 7, duas portas e água. As bordas de grama e terra da origem ficam fora da escrita. Conferir apoio de cada célula baixa e a contenção do bebedouro antes de aceitar a posição. A busca existente tenta outro encaixe ou rotação se a borda vazar. Manter a escova do abrigo, escolha entre procurar gazelas ou observar um tatu sob o baobá, duas escamas e retorno para escovação.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

Referência recebida. Manter a savana aberta com um único acampamento em vez de repetir estruturas por toda a costa. A configuração passa a usar o plano de clareiras do Bosque, restringindo o segundo ponto ao anel imediato. O abrigo de acácia ainda tem paredes e cama onde o conceito pede tenda de tecido. Manter a divergência aberta.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

A referência pede tenda e cercado. Foram substituídos os dois modelos CTOV anteriores. Em dois ângulos, a tenda de Iron's Spells não tem baú, as variantes 1 e 2 de Towns and Towers têm paredes de terracota e a 3 tem lã, troncos, tapetes, lanterna e baú acessível. Escolhida data/kaisyn/structure/outpost/camps/savanna_plateau/side/tent_savanna_plateau_3.nbt de t_and_t-fabric-neoforge-1.13.11.jar. Cercado data/create_ltab/structure/pillage/houses/plains_animal_pen_1.nbt de create_ltab-4.1.1.jar. Descartados o estábulo coberto MVS e o muro de pedra Salem. Uso privado.

Verificados os hashes do inventário e os dois NBT locais. Extração isolada deu 79 e 21 células, respectivamente. Escova pela tabela local, sem saque de posto invasor, entidade, jigsaw ou piso importado. O cercado não contém bebedouro. O baú do modelo fica em (4,1,3) após deslocamento vertical de um bloco para preservar o solo.

- 19/12 · S11-1912-02B/C · bioma_baobab_savanna · ik5b46rx · 2235 · savanna_shelter em -26712,-4472 e savanna_fold em -26728,-4488. Fauna diurna de 13 tatus e 16 cavalos. Tenda isolada sem a luz do acampamento. A cerca mal aparece atrás da árvore. Falta o baobá dominante recortado do mar e o capim dourado entre as copas. Procurar encaixe com vista sobre a enseada. Manter caráter pontual. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.


### Histórico da entrega até d30ab7c · preservar o escopo vigente

### 19/12 · S11-1912-02D

Correção do encaixe de ik5b46rx. A seleção do acampamento avalia candidatos perto da margem natural, privilegiando 48 blocos de interior e cota próxima de Y78, com diferença de até um bloco na fundação. O segundo lote prefere cota próxima da tenda. Cores, estruturas e atividade preservadas. Conferir a silhueta das copas, passagem entre as peças e os três portões efetivamente instalados.
