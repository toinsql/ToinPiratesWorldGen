# Ilha das Estações

## Escopo vigente · 19/12

- **Ilha** — Quatro estações (encaixe de estruturas e segredos).
- **Peças** — quatro setores de vegetação, apiário, banca e piquenique.
- **Vistas** — transições de copa e clareira.
- **Prova de conclusão** — atravessar os quatro setores e acessar colmeia e barril.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_das_estacoes` · [L684](../../MASTER_PLAN.md#L684) · [Índice das referências](../REFERENCIAS.md) · Anotação 61

[1732](../../references/notebook/20261216_181732.jpg) Quatro estações na mesma ilha. Carvão, ferro e cobre anotados.

## Composição e atividade

Percorrer quatro setores sazonais e reunir culturas de climas distintos. [Pesquisa de composição](https://x.com/CoastlineCrew). Cruzar o centro e comparar as copas em quatro direções e a transição entre elas. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `picnic`. Fora do núcleo, procurar apiary, wood_camp, picnic em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:seasonal_forest, alternativa minecraft:plains. Minérios — minecraft:coal_ore, minecraft:iron_ore, minecraft:copper_ore.
- Superfície — minecraft:fox, minecraft:rabbit, naturalist:deer, naturalist:butterfly.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:glow_squid, minecraft:spider.
- Mesa de flechas com mão vazia — 12 `sweet_berries` → 12 `snowball` e 2 `pumpkin` → 8 `melon_slice`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.


### 18/12 · Salmoura · seed 2235 · avaliação aberta

Distinguir coníferas brancas, sakuras, campina e mata outonal. O barril do piquenique CTOV orienta a coleta com tesoura nas folhas, samambaias ou gramíneas dos quatro biomas. Escolher a ordem e voltar ao barril com a mão vazia por seis cenouras douradas. Preferir as transições naturais a uma praça dividida em quadrantes. Em g7cqe767 o gramado central e o espaço ao redor dos postos ainda parecem vazios. Falta jogar o ciclo da coleta.



Destinos e postos herdados nesta revisão, em ordem de função — picnic, apiary, wood_camp. Ver [procedências e restrições](../../qa/reports/QA_ESTRUTURAS.md#salmoura--18-de-dezembro--acesso-e-habitats). A reutilização de peças fora de vila de mod continua bloqueando o aceite.

Triagem das alternativas externas em ordem de consulta — [market.phantom-node.com](https://market.phantom-node.com/post/flower-farm-l29wtt20) · [minecraft-schematics.com](https://www.minecraft-schematics.com/schematic/16079/) · [shulkr.com](https://www.shulkr.com/es/schematics/YfkPMKy4Fdj7/pumpkin-melon-farms) · [bloxelizer.com](https://bloxelizer.com/schematics/macherberry-4x4-v1-1). Nenhum arquivo externo novo foi incorporado. Autoria, gratuidade, versão e licença não confirmadas para adoção. Manter a pesquisa de descobertas secundárias. A comparação de diversidade e a visita livre continuam abertas.

[Referência de composição para comparação](https://www.planetminecraft.com/project/four-seasons-2729088/).

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_das_estacoes.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas quatro setores climáticos contíguos no relevo de UMA ilha, primavera de flores claras, verão verde, outono de bordos alaranjados e inverno nevado, um apiário e uma pequena banca de colheitas sazonais em clareira de piquenique. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Acima elevar a câmera para deixar visíveis os quatro setores unidos por um vale sem divisórias. Abaixo, da banca, avistar a transição das árvores até o sopé nevado.




### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

Manter o percurso livre da página 1732 e o piquenique CTOV. A tesoura registra uma amostra por bioma real. Pétalas, verde, mel e neve identificam respectivamente sakuras, campina, floresta outonal e coníferas nevadas. A lista de regiões restantes permite escolher o próximo desvio. Repetir o bioma não emite nova marca. Ao fechar as quatro amostras, regressar ao barril e usar a mão vazia para retirar seis cenouras douradas e reiniciar. Sem mudança de peças. O gramado vazio de g7cqe767 continua em revisão.




### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

Conceito da principal consultado. A banca CTOV jungle/deco/stall_1 e o apiário plains/deco/beekeeper medem 3 × 4 × 3 e 3 × 3 × 3. Aproximar do piquenique 5 × 7 × 5 e de seu barril. Procurar duas clareiras em chunks distintos com centros de 14 a 39 blocos, preferindo o lado das sakuras para a colmeia. O bioma volta a decorar inclusive o centro. A transição ondulada dos quatro setores começa mais perto da toalha, com o apoio central limitado à largura de cinco blocos. Sem máscara de escavação nos postos sazonais.

### 19/12 · Ordem D · ajuste de implantação

O piquenique torna-se uma das três peças únicas do plano, escolhido por seed em terreno natural perto da junção dos quatro biomas. Apiário e banca buscam terrenos próximos da clareira. Retirada a fundação de terra retangular da carta 2 para este perfil. A posição do barril passa a ser reconhecida no chunk carregado pela presença do tapete do piquenique. Conferir transições, acesso ao barril e colmeia em jogo.

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_das_estacoes · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_das_estacoes.jpg) · Quatro setores distinguíveis. Verão é um descampado diante de três matas densas. A banca e o piquenique aparecem, o apiário se perde sob as copas. Ajustar a transição do campo e a visada entre os pontos. Conferir o circuito das quatro estações. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### 20/12 · Correção completa de Verão, visada, encaixe natural e iluminação · @estacoes

- **Leituras e referências conferidas:** `AGENTS.md`, `SKILL.md` (+ `lotes.md`, `decisoes.md`, `tema.md`, `revisao.md`), `PROMPT_RETOMADA.md`, `PROMPT_TRABALHADOR.md`, `MASTER_PLAN.md` (§§6, 9.1, 11, 19, 20), `DECISIONS.md`, `ETAPAS.md`, `NEXT_AGENT_PROMPT.md`, `REFERENCES.md`, `MOD_INVENTORY.md`, `PEDIDO.md`, `ESTRUTURAS.md`, `REFERENCIAS.md`, `REPAGINACOES.md`, `QA_MONTANHAS.md` e suas 6 imagens, `DOMINADA_REPROVADA.png`, caderno `1732`, `conceitos/ilha_das_estacoes.png`, `bioma_clover_plains` (`dcdwllx1`) e comparativo com `ilha_dos_pequeninos`.
- **Ordem obrigatória de fontes conferida (somente leitura):**
  1. *Mods instalados:* mantido `regions_unexplored:grassland` no setor de Verão (preserva o ID exigido em `SmpTrials.java` e a prova da tesoura). Diagnosticado que `regions_unexplored:tree/group/grassland` gera apenas `oak_shrub_small` e `tulips` tem `rarity_filter: 12`, explicando o descampado nu de `ofn5fnog`. Enriquecimento natural do Verão usa exclusivamente `configured_feature` reais já presentes nos JARs instalados: `biomesoplenty:flowering_oak_tree`, `biomeswevegone:orchard_tree1`/`orchard_tree2`/`orchard_tree5` (árvores com maçãs/flores), `biomesoplenty:oak_bush`, `biomesoplenty:sunflower`, `regions_unexplored:patch/prairie_flowers`, `biomeswevegone:clover_patch`, `biomeswevegone:yellow_daffodil`, `biomesoplenty:flower_field`, `regions_unexplored:patch/clover` (com fallbacks vanilla `TreeFeatures.FANCY_OAK`/`BIRCH` e `VegetationFeatures.PATCH_SUNFLOWER`/`FLOWER_MEADOW`).
  2. *Oito acervos (CTOV):* inspecionados em bloco os três NBTs exatos usados na ilha — `village/plains/deco/picnic_mat.nbt` (`5×7×5`, `muffins_picnic:red_picnic_basket` → `minecraft:barrel`, `cake`, `oak_fence`, `oak_stairs`, `oak_trapdoor`), `village/plains/deco/beekeeper.nbt` (`3×3×3`, `beehive` em `(1,2,0)`, dois `oak_fence`) e `village/jungle/deco/stall_1.nbt` (`3×4×3`, toldo `white_wool`/`brown_wool`, `mossy_cobblestone`).
  3. *`F:/Structure Pack` (755 arquivos):* conferência recursiva somente leitura encontrou 6 hits relacionados (`Assets - stalls/1.12/valturystallfreepack.schematic`, `valturystallfreepack.schem`, `farmer-villager-house-jungle-biome*.nbt`, `hanging-gardens-of-babylon.nbt`); descartados para não introduzir vila/edifício extra nem formato legado fora da escala pontual de `3×4×3`.
  4. *Sites gratuitos:* triagem prévia da ficha mantida; nenhum arquivo externo novo necessário.
- **Diagnóstico de `ofn5fnog` (seed 2235):**
  - `season_stall` `(17720,91,-4344)` caiu no Outono atrás de bordo; `picnic` `(17736,91,-4360)` caiu no Inverno sob abeto escuro; `apiary` `(17752,92,-4357)` caiu na borda da Primavera sob sakuras. A foto `noite.png` atravessava copa nevada sem luz.
  - Fronteiras em `NaturalBiomeSource.java` tinham ruído simples (`±26`), produzindo cruz quase reta no mapa parcial e em `panorama.png`.
- **Correções entregues (sem raspar terreno nem alterar blocos originais dos modelos):**
  - **`SmpSeasonCamp.java` (exclusivo):**
    - `plan(...)`: seleciona os 3 postos por seed perto da junção das 4 estações com preferência de bioma ensolarado/legível (`picnic` → Verão, fallback Primavera/Outono; `apiary` → Primavera/Verão; `season_stall` → Verão/Outono), evitando coníferas escuras no núcleo e mantendo distância `12..38` blocos do `picnic`, `>= 12` entre si e `|Δy| <= 2`.
    - `hasOpenApproach(...)`: exige ao menos 2 lados horizontais caminháveis (ou todos os checáveis dentro do chunk) com 2 blocos de altura livre sem troncos/folhas, além de acesso direto desobstruído ao `BARREL` (`picnic`) e à `BEEHIVE` (`apiary`). Em conflito, o gerador tenta outro encaixe natural sem cortar árvore alheia.
    - `lightPost(...)`: adiciona lanternas quentes **somente em posições que eram `air`** (100% compatível com `smp_verify_clearings.py`, zero substituição de bloco original): 2 lanternas `hanging=true` nos cantos diagonais do guarda-sol do `picnic` (longe de barril/bolo/escada), 1 lanterna `hanging=false` sobre um `oak_fence` do `apiary` e 2 lanternas `hanging=true` sob o toldo da `season_stall` sobre os balcões laterais `mossy_cobblestone`.
    - `enrichSummer(...)`: preenche o setor `regions_unexplored:grassland` após a decoração e colocação dos postos com ruído amostrado por posição `(u,v)` (sem grade de chunk), alternando bosquetes espaçados de carvalhos floridos/frutíferos e clareiras ensolaradas de girassóis, trevos e flores de campina — respeitando `dist >= 14` (árvores), `>= 11` (arbustos) e `>= 8` (flores) ao redor dos 3 postos e margem costeira (`interior >= 8/14`).
    - `counter(...)`: preservado intacto para localização do barril do piquenique.
  - **`tools/swarm_ilha_das_estacoes.patch` (4 arquivos compartilhados, validado com `git apply --check` estrito exit 0):**
    - `NaturalBiomeSource.java`: fronteira das 4 estações com duas oitavas orgânicas (`44+16`) atenuadas perto do centro (`Math.min(1.0, hypot(u,v)/160.0)`), mantendo garantia matemática de `max_warp = 42.43 < 80` nos quatro cantos `(±80,±80)` de `NaturalWorldGameTests`.
    - `SmpClearings.java`: delega `seasons` para `SmpSeasonCamp.plan(...)`.
    - `NaturalChunkGenerator.java`: chama `SmpSeasonCamp.enrichSummer(...)` após decoração e colocação dos postos em `seasons` (v2).
    - `SmpSalmoura.java`: chama `SmpSeasonCamp.hasOpenApproach(...)` antes de colocar e `SmpSeasonCamp.lightPost(...)` após colocar os blocos de `ilha_das_estacoes`.
- **Verificações locais pendentes na principal (sem Gradle/Minecraft neste worker):** compilar, aplicar patch, gerar novo mundo descartável e conferir `mar`, `panorama`, `verao`, `primavera`, `outono`, `inverno`, `destino`, `posto-picnic`, `posto-apiary`, `posto-season_stall`, `chao`, `noite`, circuito de amostras nos 4 biomas, acesso ao barril e à colmeia e ausência de divergência em `smp_verify_clearings.py`.

### 20/12 · Rodada 2 pós-QA `wd0vgmju` (seed 2235) · @estacoes

- **Diagnóstico de `wd0vgmju`:** `season_stall` (24/24) e `apiary` (15/15) passaram 100% em `clearings.txt`; `picnic` foi rejeitado em `[1108,-273] y=91 turn=2` por `hasOpenApproach` rodar após as copas densas. Em `verao.png` e `mar.png`, o enriquecimento funcionou (`orchard_leaves=97`, `flowering_oak_leaves=3`, `yellow_daffodil=5`, `clover=8`, `poppy_bush=4`, `white_lavender=5`), mas ainda ~80% vazio. Em `noite.png`, a câmera caiu atrás de copa roxa escura.
- **Correções da Rodada 2:**
  - `SmpSeasonCamp.java`: adicionados `beforeVegetation(...)` e `appliesGuard(...)` cobrindo `picnic`, `apiary` e `season_stall`; `seasonPenalty` reforçado para agrupar o `picnic` na clareira ensolarada de Verão (`SUMMER=0, SPRING=24, AUTUMN=28, WINTER=60`), `apiary` em Primavera/Verão (`0/2/24/60`) e `season_stall` em Verão/Outono (`0/8/14/60`); `hasOpenApproach` relaxado para exigir ao menos 1 lado caminhável (encaixe pré-vegetação); `lightPost` agora também protege as lanternas via `SmpOutpostGuard.Access`; `enrichSummer` elevado para 5 tentativas de árvore/chunk (`grove > -0.18`, `interior >= 10`, `crowdedTree` checando `LOGS` em raio 2), 2 tentativas de `oak_bush` e 6 tentativas de flora/chunk; adicionados `campFocus`, `groundEye` e `nightEye`.
  - `tools/swarm_ilha_das_estacoes.patch` (contra o estado atual em disco, `git apply --check` exit 0): registra `SmpSeasonCamp.beforeVegetation` em `SmpClearings.java`, `SmpSeasonCamp.appliesGuard` em `SmpOutpostGuard.java`, `SmpSeasonCamp.ID` em `NaturalChunkGenerator.applyCarvers` e câmeras `-chao`/`-noite` focadas na clareira real dos 3 postos em `NaturalClientQa.java`.

### 20/12 · FLASH-2012-02

Preservar os quatro biomas e os três postos já aprovados em 9xh3du20. Acrescentar cinco encontros nos setores medidos pelo bioma efetivo (sem alterar o terreno): cabana e templo nórdicos no Inverno, chalé de bétula no Outono, casa de telhas japonesas na Primavera e fogueira MVS no Verão. Implantação anterior à vegetação, sem suprimir árvores em retângulos. Conferir o circuito e as cinco novas peças com a prova inédita.

Fonte das novas peças: mods instalados primeiro (Moogs Voyager Structures 1.21.1, Towns and Towers 1.13.11 e Create LTAB 4.1.1, conforme tools/ilha02_flash_assets.py). Hash de cada NBT conferido com o catálogo local e 33 modelos inspecionados nos dois ângulos; prévias e medidas em F:/Minecraft/PiratesWorldGen/ilha-02-flash-build/build/flash-views-*.jpg e flash-assets-final.log, além de amor-alternativas.jpg. Extração privada apenas de estados de blocos, sem NBT de inventários ou entidade, sem ativar pools. A biblioteca do autor (755 arquivos) foi conferida recursivamente. Verificações Java e recursos no F: concluídas. Implantação no mundo, integridade e aprovação visual cabem à principal.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Quatro estações ao mesmo tempo. Colher nas quatro prova que se deu a volta inteira.

- Desafio: Percorrer cantos da ilha 8. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `relics:leafy_mantle`.
- Minérios: nenhum.
- Moradores na superfície: minecraft:fox, minecraft:rabbit, naturalist:deer, naturalist:butterfly, naturalist:bear, luminousworld:ringlet.
<!-- /motivo -->
