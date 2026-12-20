# Savana de baobás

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


### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

Biblioteca privada ativa savanna_shelter 7 × 10 × 7, cama laranja, lanternas e baú, e savanna_fold 12 × 7 × 7, duas portas e água. As bordas de grama e terra da origem ficam fora da escrita. Conferir apoio de cada célula baixa e a contenção do bebedouro antes de aceitar a posição. A busca existente tenta outro encaixe ou rotação se a borda vazar. Manter a escova do abrigo, escolha entre procurar gazelas ou observar um tatu sob o baobá, duas escamas e retorno para escovação.


### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

Referência recebida. Manter a savana aberta com um único acampamento em vez de repetir estruturas por toda a costa. A configuração passa a usar o plano de clareiras do Bosque, restringindo o segundo ponto ao anel imediato. O abrigo de acácia ainda tem paredes e cama onde o conceito pede tenda de tecido. Manter a divergência aberta.


### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

A referência pede tenda e cercado. Foram substituídos os dois modelos CTOV anteriores. Em dois ângulos, a tenda de Iron's Spells não tem baú, as variantes 1 e 2 de Towns and Towers têm paredes de terracota e a 3 tem lã, troncos, tapetes, lanterna e baú acessível. Escolhida data/kaisyn/structure/outpost/camps/savanna_plateau/side/tent_savanna_plateau_3.nbt de t_and_t-fabric-neoforge-1.13.11.jar. Cercado data/create_ltab/structure/pillage/houses/plains_animal_pen_1.nbt de create_ltab-4.1.1.jar. Descartados o estábulo coberto MVS e o muro de pedra Salem. Uso privado.

Verificados os hashes do inventário e os dois NBT locais. Extração isolada deu 79 e 21 células, respectivamente. Escova pela tabela local, sem saque de posto invasor, entidade, jigsaw ou piso importado. O cercado não contém bebedouro. O baú do modelo fica em (4,1,3) após deslocamento vertical de um bloco para preservar o solo.

### 19/12 · S11-1912-02D

Correção do encaixe de ik5b46rx. A seleção do acampamento avalia candidatos perto da margem natural, privilegiando 48 blocos de interior e cota próxima de Y78, com diferença de até um bloco na fundação. O segundo lote prefere cota próxima da tenda. Cores, estruturas e atividade preservadas. Conferir a silhueta das copas, passagem entre as peças e os três portões efetivamente instalados.

### 20/12 · Ordem D · Apoio e implantação antes da flora
A rodada f8g6gtfz rejeitou tenda e cercado em [-1660,-306] e [-1661,-306], Y68. A nova seleção mede cada coluna ocupada e exige cota comum sob os pés, com relevo de até um bloco nas demais colunas. Procura o cercado em chunks vizinhos, com cota próxima à tenda; só retorna o par completo. Usa a implantação antes da vegetação e proteção dos blocos efetivos da construção. Mantidos os modelos privados Towns and Towers (9 × 6 × 9, 79 células) e Create LTAB (5 × 2 × 6, 21 células, três porteiras). Compilação no F: aprovada. Confirmar ambos os modelos completos, apoio, acesso entre peças, baobás e silhueta da enseada.


## FLASH-2012-06 · Encaixe de estruturas e segredos · 20/12

- **Ilha**. Savana aberta com baobás dominando a silhueta e parada pequena de tropeiros.
- **Peças**. savanna_shelter e savanna_fold, mais 3 encaixes dentre poço de acácia, parada de cavalaria, tenda de troca e depósito de acácia (Moog’s Voyager Structures).
- **Vistas**. Conferir os baobás acima do acampamento na chegada e o poço ou a parada de cavalaria pelo chão seco. [Conceito da ilha](../../references/conceitos/bioma_baobab_savanna.png). [Baobab Savanna em jogo](https://www.youtube.com/watch?v=oO_znFACwxA&t=138s).
- **Prova de conclusão**. Percorrer o acampamento e procurar os trechos protegidos pelas copas entre os novos pontos. Em duas ocorrências, conferir apoios, acessos, preservação das árvores e variação do conjunto. Implantação e aprovação visual pendentes no jogo.

A ordem e as posições dos candidatos derivam da ocorrência e da seed, com procura de solo estável e sem nivelamento. O posicionamento acontece antes da vegetação; a proteção atua sobre os blocos da construção e os vãos cobertos de passagem identificados pelo módulo. Permanecem os perfis de minério, superfície e caverna de Salmoura.

Os dois ângulos do catálogo dos mods instalados foram comparados com o conceito local. As origens exatas e os identificadores dos modelos estão em [bioma_salmoura_flash.py](../../../../tools/bioma_salmoura_flash.py). A importação usa os JARs locais conferidos contra o inventário, sem copiar entidades, inventário de origem ou regras de geração. Os modelos resultantes ficam numa biblioteca privada e sem licença de redistribuição presumida. Os oito acervos e a biblioteca do autor não forneceram as peças desta rodada porque a seleção foi atendida no modpack. A casa desértica de telhado florido ficou fora. A torre Savanna tem parentesco de planta com a do brejo e ficou fora para manter silhuetas distintas.
