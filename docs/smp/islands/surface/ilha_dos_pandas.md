# Ilha dos Pandas

## Escopo vigente · 19/12

- **Ilha** — Bambuzal selvagem (encaixe de estruturas e segredos).
- **Peças** — bambu, curso de água, clareiras e pandas, sem edificações.
- **Vistas** — costa, margens e clareira entre os colmos.
- **Prova de conclusão** — chegar à clareira e observar os pandas.

Salmoura · Lote 01 · Em teste, sem aceite visual. Marco único por seed.

[Plano 9.1](../../MASTER_PLAN.md#91-mar-de-salmoura) · [Notas e fotos](../REFERENCIAS.md) 21 · [Referência de composição](https://www.planetminecraft.com/server/hemisphere-survival/) · [Paisagens](../../qa/reports/QA_MONTANHAS.md)

A mata de bambus de RU é o marco visto do convés. Preservar clareiras próprias do bioma e observar se pandas podem nascer junto ao bambu. Evitar construções que encubram a mata.

## Permissões do preset

- Bioma preferido `regions_unexplored:bamboo_forest` e base de contingência `minecraft:plains`.
- Minérios permitidos — minecraft:coal_ore.
- Superfície — minecraft:panda, crittersandcompanions:stick_bug, naturalist:dragonfly.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:axolotl, minecraft:glow_squid.

As listas indicam permissão. Confirmar os blocos, a fauna e os acessos em mundo descartável. [Seleção das peças](../ESTRUTURAS.md) e [resultados do lote](../../qa/reports/QA_SALMOURA.md).

[Revisão futura](../REPAGINACOES.md) · Verificar se há clareiras acessíveis para observar pandas sem derrubar o bambuzal.

## Carta 2 · Exploração

Alternar ruínas de jardim e acampamentos nas aberturas do bambuzal. Peças dos [acervos CTOV e Trek](../ESTRUTURAS.md), conforme o terreno. Verificar variação, acesso e iluminação.

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md) · Ainda sem aprovação. Conferir em 0, 2235 e −117 os encontros efetivos na superfície e em grutas, os pontos externos e a atividade. A lista de espécies permite o nascimento e não garante presença. Falta comparar descobertas com uma repetível do mesmo porte e demonstrar a meta de 5×.

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_dos_pandas.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é selvagem. Mostre apenas bosque monumental de bambu verde em colinas úmidas descendo até a água, clareiras ensolaradas, riacho sobre pedras musgosas e uma família de pandas gigantes pretos e brancos. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Sem construção humana, casas, cais ou ruínas. Abaixo vislumbrar os pandas pela fresta entre bambus, escala de animal do jogo. Nenhum outro animal.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

O bambuzal permanece selvagem. A escolha é localizar uma clareira com oito colmos ou cultivar os que faltam. Agachar segurando bambu perto de um panda informa o número de colunas no entorno de quatro blocos, sem contar a altura de um único colmo várias vezes. Ao completar, quatro farinhas de osso individuais para recompor a mata. A área de criação pode voltar a ser usada com os pandas. Não há criação automática de entidades, remoção de flora ou novos modelos.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

Conceito da principal consultado. A mata e as clareiras substituem os postos humanos previstos na proposta antiga. O bioma cresce primeiro, a busca lê a superfície do próprio chunk e acrescenta colmos de 7 a 15 blocos em solos permitidos, apenas em colunas de ar. A máscara de ruído deixa áreas abertas e a margem livre para os encontros. Conferir transição até a água, luminosidade e presença de família de pandas. O riacho do conceito depende do relevo local.

- 19/12 · S11-1912-02B/C · ilha_dos_pandas · ik5b46rx · 2235 · 22 pandas no panorama, 18 sob cobertura. A parede de bambu do mar e a haste em primeiro plano no chão escondem a clareira. Noite sem percurso legível. Procurar borda natural com água e aberturas alternadas, mantendo bosque denso e ligando a pista à atividade local. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.


### Histórico da entrega até d30ab7c · preservar o escopo vigente

### 19/12 · S11-1912-02D

Correção D após ik5b46rx. As manchas adicionais agora deixam uma margem irregular maior, bambus mais baixos na transição e clareiras mais largas no interior. A geração anterior do bioma permanece. Verificar a visibilidade dos pandas e a passagem da margem à clareira, sem alterar a atividade.

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_pandas · [4 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_dos_pandas.jpg) · Bambu continua parecendo uma parede sem intervalos, chão obstruído por colmos. Conferir água, clareiras e acesso dos pandas com o meandro. Manter selvagem.

### 19/12 · Ordem D · ajuste de implantação

A enseada do conceito exige água entre os colmos. O terreno da carta 2 agora acompanha um meandro que abre a costa sul e se aprofunda suavemente até a linha do mar, sem remover árvores. A água da abertura usa somente células de ar acima de leito raso, e florestas e fauna nascem depois da forma inicial. Verificar se o canal se conecta à enseada e se a margem livre permite ver os pandas.

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_pandas · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_pandas.jpg) · 22 pandas de dia e 40 à noite. O bambu ainda forma uma parede no mar e encobre o meandro no chão. Ajustar a distribuição natural entre água e clareiras, sem retirar vegetação em faixa. Conferir o acesso à água. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### 20/12 · Correção após ofn5fnog · swarm `ilha_dos_pandas`

**Leituras e auditoria obrigatórias concluídas:** `AGENTS.md`, `PROGRESS.md`, `docs/smp/PROMPT_RETOMADA.md`, `docs/smp/coordenacao/PROMPT_TRABALHADOR.md`, `docs/smp/coordenacao/README.md`, `docs/smp/README.md`, `docs/smp/MASTER_PLAN.md` (§9.1, §20 e diretrizes vigentes), `docs/smp/DECISIONS.md`, `docs/smp/ETAPAS.md`, `docs/smp/NEXT_AGENT_PROMPT.md`, `docs/smp/REFERENCES.md`, `docs/smp/MOD_INVENTORY.md`, `docs/smp/references/original-request/PEDIDO.md` (nota 21 — sem esboço individual no caderno), `docs/smp/islands/REFERENCIAS.md`, `docs/smp/islands/ESTRUTURAS.md`, `docs/smp/islands/REPAGINACOES.md`, `docs/smp/qa/reports/QA_MONTANHAS.md` e as 6 imagens `montanhas/01..06.png`, `docs/smp/qa/reports/DOMINADA_REPROVADA.png`, `.agents/skills/pirates-islands/SKILL.md` e referências (`decisoes.md`, `tema.md`, `revisao.md`, `lotes.md`), `docs/smp/references/conceitos/ilha_dos_pandas.png`, `docs/smp/coordenacao/caixas/ilha-02.md`, comparativo `ofn5fnog` e 4 capturas + mapa parcial + `gradle.log`, além das referências de qualidade `bioma_clover_plains` (`dcdwllx1`) e `ilha_dos_pequeninos` (`u9ocbkjf`).

**Nota sobre `python tools/smp_island.py ilha_dos_pandas`:** o script retornou `ValueError: Check plan line 654 for Reino Central` (desvio de linha em `MASTER_PLAN.md` fora do escopo desta ilha; não editado).

**Auditoria de peças e fontes (ordem obrigatória, ilha 100% selvagem):**
- Mods instalados / oito acervos / `F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/catalogo.json` (527 entradas): encontrados apenas `mvs:medium_bamboo_cart` e `mvs:small_bamboo_lantern` — **descartados** porque a ficha exige ilha **100% selvagem** (zero construções, ruínas, acampamentos, carroças ou lanternas humanas).
- `F:/Structure Pack` (755 arquivos, conferência recursiva somente leitura): **0** arquivos com `panda`/`bamb`. Nenhuma peça humana prevista ou necessária; sites gratuitos não acionados.

**Causas-raiz identificadas em `ofn5fnog` (seed 2235, `x=-4431, z=52, radius=511`):**
1. **Parede homogênea de bambu no mar/panorama/chão:** o bioma nativo `regions_unexplored:bamboo_forest` executava `regions_unexplored:tree/group/bamboo_forest_primary` (`count: 3` com `noise_slope` `offset: 6, slope: -4`, gerando até dezenas de árvores `regions_unexplored:tree/bamboo` por chunk) e `tree/group/bamboo_forest_secondary` (`minecraft:bamboo_some_podzol`) sem respeitar clareiras, margem costeira nem riacho — resultando em `13.140` blocos de `regions_unexplored:bamboo_leaves` e `1.885` `bamboo_log` contra apenas `949` `minecraft:bamboo` na amostra, com **19/22 (86%)** pandas de dia e **33/40 (83%)** à noite presos sob copa fechada.
2. **Degrau de água flutuante em `mar.png`:** `SmpBambooNursery.fillCreek()` preenchia `y <= 63` (um bloco **acima** da superfície oceânica real em `Y=62`, `seaLevel - 1`), criando a linha azul elevada visível na foz da enseada em `ofn5fnog/mar.png`.
3. **Riacho desconectado da clareira central e falta de sub-bosque/camadas:** o meandro só começava em `dz >= 0.35 * radius` (179 blocos ao sul do centro), deixando o centro (`chao`, `noite`, `panorama`) sem curso d'água nem clareira ensolarada.

**Correções implementadas (`SmpBambooNursery.java` + patch mínimo `tools/swarm_ilha_dos_pandas.patch` em `NaturalChunkGenerator.java`):**
- Hook em `NaturalChunkGenerator.applyBiomeDecoration` para `SmpTerrain.BAMBOO` (carta v2): mantém todas as feições nativas (minérios, geodos, discos, molas, `glow_lichen`, `cherry_shrub`, `bamboo_flowers`, `fern_sparse`, `short_grass_sparse`), substituindo apenas `regions_unexplored:tree/group/bamboo_forest_primary` e `tree/group/bamboo_forest_secondary` antes da geração — **zero corte pós-geração, zero faixas raspadas, zero bordas quadradas de chunk**.
- **Campo orgânico contínuo (`groveScore`)** em `SmpBambooNursery.java` compartilhado entre costa, riacho, clareira central (com deslocamento pela seed) e manchas multi-oitava (inspirado em `conceitos/ilha_dos_pandas.png`, `montanhas/04.png`, `montanhas/06.png` e no ritmo vegetal de `bioma_clover_plains`): ~7% borda costeira herbácea/musgosa livre de parede, ~33–37% clareiras ensolaradas e vale do riacho, ~21–22% brotos jovens nas bordas (`height 3..7`), ~22–23% bambu fino médio (`height 6..13`), ~11–13% núcleos densos (`height 9..17`) com acentos seletivos de `regions_unexplored:tree/bamboo` (máx. 2 tentativas em núcleo interno `lx,lz ∈ [3..12]`, `inland >= edge + 24`, `cd >= 16`) e raras copas `minecraft:jungle_tree` com cipós (`inland >= edge + 38`, `cd >= 20`, `score >= 0.46`, `y >= 68`, 28%/chunk elegível) para profundidade vertical no horizonte.
- **Meandro contínuo e água nivelada:** `fillCreek()` corrigido para `y <= 62` (`WATER_TOP = 62`, nivelado ao mar!), com `creek()` estendido suavemente até `dz = 0.22 * radius` e fade natural na foz (`mouth`) e nas margens (`cd / 22.`). Acima da maré (`dz ∈ [-0.18R, 0.28R)`), `dressCreekAndBanks()` veste o leito natural com `moss_block`, `mossy_cobblestone`, `gravel`, `cobblestone` e cria poças rasas apenas em células internas do chunk (`lx,lz ∈ [1..14]`) totalmente vedadas nos 4 lados e no fundo (`isSealedBasin`), preservando relevo e árvores.
- **Sub-bosque rico e leitura noturna natural:** `moss_block`, `moss_carpet`, `short_grass`, `fern`, `large_fern` e `pink_tulip` sobre clareiras e piso dos bambuzais (sem sobrescrever flores/arbustos nativos de RU). Sem lanternas, tochas ou qualquer elemento humano — a clareira e o vale abertos para o céu devolvem a luz lunar natural sobre grama, água e pandas preto e branco.
- **Atividade `SmpBambooNursery.visit()` preservada:** intacta (agachar com bambu perto de panda visível com 8+ colmos enraizados em raio de 4 blocos → 4 farinhas de osso). Com os núcleos densos (`height 9..17`) emoldurando as clareiras, a visibilidade dos pandas e o acesso aos 8/8 melhoram.
- **Comparação com referências de qualidade:** ritmo de espaços abertos e flores aproximado de `bioma_clover_plains` (`dcdwllx1`); integração natural ao relevo e escala animal em relação ao ambiente alinhados a `ilha_dos_pequeninos` (`u9ocbkjf`), mantendo identidade 100% selvagem.

**Verificação local realizada:** simulação Python da distribuição em `2235`, `0` e `-117`; dry-run Python + `git apply --check` estrito de `tools/swarm_ilha_dos_pandas.patch`. Compilação Gradle e QA visual em jogo pendentes pela `@coordinator`.

### 20/12 · Rodada 2 (`wd0vgmju` → calibração final)

- **Evidência `wd0vgmju` (seed 2235):** [comparativo](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-wd0vgmju/evidence/comparacoes/ilha_dos_pandas.jpg). Sucessos comprovados: **0 erros no QA**, **degrau de água Y=63 eliminado em `mar.png`**, **22/22 pandas abertos de dia e 40/40 à noite** (`surface/open`), **0 construções humanas**.
- **Causas-raiz corrigidas em `SmpBambooNursery.java` (hook em `NaturalChunkGenerator.java` já integrado, sem novo patch):**
  1. **Florestamento muito ralo (`regions_unexplored:bamboo_log=7`, `bamboo_leaves=131`, `minecraft:bamboo=1467`):** (a) ordem invertida em `placeFlora` — sub-bosque e bambu fino rodavam *antes* das árvores e bloqueavam `above.isAir()`, impedindo `ruBamboo` e `jungle_tree`; (b) `shoreEdge` largo demais (`18±11`) + `inland < edge + 24` e `heartClearing=30` deixaram ~85% da ilha como gramado pelado. **Ajuste:** ordem corrigida (1º `ruBamboo` 5 tentativas em núcleo / 2 em médio a partir de `edge+8`, 2º `jungle_tree` 0.58/chunk nas encostas `score>=0.36`, 3º `minecraft:bamboo` **190 tentativas/chunk** em `OCEAN_FLOOR` com alturas **4–9 / 8–15 / 11–22**, 4º sub-bosque **64 tentativas/chunk**). `shoreEdge` ajustado para `8.5±4.5`, `creekOpen` para `5.5±2.5`, `heartClearing` para `20±4.5`. Simulação em 3 seeds (`2235`, `0`, `-117`): **~74–75% bambuzal em camadas** (dense 30–35%, mid 23–26%, edge 16–18%) e **~25–26% clareira/costa/riacho**.
  2. **Xadrez de cobblestone e represas de borda de chunk no riacho (`chao.png`, `panorama.png`):** `lx/lz ∈ [1..14]` deixava tiras cinzentas retas de 2 blocos em cada divisa de chunk, e `patch > -.35` criava ilhotas de grama dentro da água. **Ajuste:** removida a trava `interior` e o buraco por `patch`; `isSealedBasin` agora lê vizinhos cardinais diretamente via `WorldGenLevel` dentro do buffer 3×3 (sem `level.getChunk`, 100% livre de deadlock e vazamento). Leito natural trocado para `sand`/`gravel`/`mossy_cobblestone` (sem cobblestone cinza) com degraus musgosos naturais de 1 bloco (`moss_block`/`mossy_cobblestone`/`gravel`).

<!-- motivo -->
## Motivo de existir · 22/12/2026

Um bambuzal calmo onde o panda guarda a única madeira leve de Salmoura.

- Desafio: Criar panda 1. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `artifacts:rooted_boots`.
- Minérios: nenhum.
- Moradores na superfície: minecraft:panda, crittersandcompanions:stick_bug, naturalist:dragonfly, luminousworld:hairstreak.
<!-- /motivo -->
