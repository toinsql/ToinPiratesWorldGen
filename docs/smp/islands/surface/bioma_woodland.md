# Bosque costeiro

## Escopo vigente · 19/12

- **Ilha** — Bosque costeiro (encaixe de estruturas e segredos).
- **Peças** — riacho, cabana de observação e fogueira.
- **Vistas** — margem, trilha e abrigo entre as copas.
- **Prova de conclusão** — caminhar da água até a cabana e a fogueira.

Salmoura · Carta 2 · Repetível · Em desenvolvimento, sem aceite.

Perfil `bioma_woodland` · [L379](../../MASTER_PLAN.md#L379) · [Índice das referências](../REFERENCIAS.md)

## Composição e atividade

Procurar acampamentos sob a floresta. [Pesquisa de composição](https://www.planetminecraft.com/project/lands-of-elysia/). Procurar o acampamento nas clareiras entre troncos intactos. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `fox_lodge`. Procurar fox_lodge e fox_fire em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:woodland, alternativa minecraft:plains. Minérios — minecraft:iron_ore.
- Superfície — minecraft:fox, minecraft:chicken, minecraft:pig.
- Subsolo — minecraft:dripstone_caves com minecraft:spider, minecraft:zombie.
- Sem balcão central. Verificar o recurso do bioma em cada ocorrência.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Comparar todas as cópias.


### 18/12 · Salmoura · seed 2235 · avaliação aberta

Identificar a fumaça do acampamento entre os troncos, obter bagas doces na cabana e seguir agachado à noite até avistar uma raposa. Receber cinco bagas luminosas para cultivar.

Na carta 2, buscar fox_lodge perto da costa, com transição em torno de 180 blocos e uma tentativa por região de 5 × 5 chunks. Saque tpirateswg:chests/woodland no primeiro recipiente existente. A recompensa de exploração é individual por ocorrência. Ainda falta comprovar a atividade em sobrevivência.

Modelos retirados da versão anterior, em ordem de função — wood_camp, hut. Ver [procedências e restrições](../../qa/reports/QA_ESTRUTURAS.md#salmoura--18-de-dezembro--acesso-e-habitats). A reutilização de peças fora de vila de mod continua bloqueando o aceite.

Triagem das alternativas externas em ordem de consulta — [market.phantom-node.com](https://market.phantom-node.com/post/rustic-forest-c-jsfmr8ji) · [minecraft-schematics.com](https://www.minecraft-schematics.com/schematic/17585/) · [shulkr.com](https://www.shulkr.com/en/schematics/VnQVzvjlsmnu/medieval-fantasy-log-house) · [bloxelizer.com](https://bloxelizer.com/schematics/barbarian-fortified-camp). Nenhum arquivo externo novo foi incorporado. Autoria, gratuidade, versão e licença não confirmadas para adoção. Manter a pesquisa de descobertas secundárias. A comparação de diversidade e a visita livre continuam abertas.

[Referência de composição para comparação](https://www.planetminecraft.com/project/abandoned-camp-6908578/).

### 18/12 · gset4axq · 2235 · provisório

Clareira para a cabana antes de nascer a vegetação local. Recusar água, toras, folhas e variação acima de dois blocos. Conservar a mata onde a implantação falhar. CTOV, data/ctov/structure/village/taiga/house/small_1.nbt e taiga/deco/campfire_2.nbt. Telhado íngreme escuro, madeira de coníferas, luz sob o beiral e abrigo de 9 × 11 × 9. A fogueira de 4 × 2 × 3 deve dar a pista sem substituir o abrigo.

[Comparação de composição](https://www.planetminecraft.com/project/lands-of-elysia/) e referência 06 para intercalar aberturas e massas de copa. Alternativas de abrigo pesquisadas, sem importação ou licença presumida — [Matixs555](https://market.phantom-node.com/pt/post/taiga-medieval-62ca3n2c), [Klutzyfingers](https://www.minecraft-schematics.com/schematic/991/), [zoppix](https://www.shulkr.com/en/schematics/UdDCYSmazbEh/a-frame-mountain-chalet), [Base Inicial](https://bloxelizer.com/pt-BR/schematics/starterbase-taiga). Já há abrigo funcional de mod. O chalé alpino mudaria a silhueta.

[Prova no salvo](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-gset4axq/evidence/habitat-loot.txt) com quatro cabanas e quatro recipientes associados à tabela do Bosque. Vinte fogueiras salvas e uma fora da cobertura. Mapa parcial 699/8448. A foto de chão encontra uma encosta e folhas. Conferir passagem pela porta, distribuição das fogueiras e raposas ao anoitecer. O conteúdo sorteado e a recompensa permanecem sem prova.

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/bioma_woodland.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas floresta costeira temperada de carvalhos, riacho na ravina, samambaias, uma única pequena cabana de observação semioculta, acampamento com fogueira e raposas. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Abaixo, ver a fumaça da fogueira por um intervalo entre raízes e uma raposa passando.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

O modelo CTOV fox_lodge de 9 × 11 × 9 tem porta de abeto local (4,1,2) voltada para dentro. Sair pela normal oposta já rotacionada. Conferir duas colunas sob o beiral e duas além da planta no chunk ativo. Água, solo inadequado, obstáculo rígido na passagem ou desnível acima de um bloco fazem a busca tentar outro encaixe. Sem remover raízes ou cortar folhas. Manter o roteiro da fumaça às bagas da cabana e da raposa noturna às bagas luminosas cultiváveis.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

A nova referência mostra uma única cabana entre árvores e uma fogueira. As quatro cabanas e vinte fogueiras de gset4axq excedem esse limite. A geração agora usa um plano por seed e ocorrência com fox_lodge e fox_fire separados por no máximo dois chunks em cada eixo. O plano não protege retângulos contra cavernas. A mata nasce antes do encaixe. Se a posição falhar, permanece o registro de ausência e a ilha reprova.

- 19/12 · S11-1912-02B/C · bioma_woodland · ik5b46rx · 2235 · Gerador rejeitou fox_lodge no chunk [-1915,310], Y93 giro 3. fox_fire em -30665,93,4951 fica escondido entre árvores, chão enquadra terra e noite sem trilha clara. Preservar as 14 raposas observadas e procurar local com acesso e contraste de luz na mata, sem remover a copa. Conferir abrigo inteiro e acesso à fogueira. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.


### Histórico da entrega até d30ab7c · preservar o escopo vigente

### 19/12 · S11-1912-02D

Correção D após ik5b46rx. O modelo tem passagem na borda mais próxima do eixo da porta. Usar a face externa pela geometria rotacionada e permitir piso sólido natural na saída, mantendo o limite de um bloco de desnível. Conferir se o novo critério evita a rejeição de fox_lodge no chunk [-1915,310] sem cortar vegetação. A cabana e fogueira continuam únicas.

- 19/12 · f8g6gtfz · seed 2235 · bioma_woodland · [6 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/bioma_woodland.jpg) · Cabana e fogueira verificadas em clearings-bioma_woodland.log. Manter ambas. Chegada e vista no chão escondem a trilha entre troncos. Conferir nova clareira desde a margem.

### 19/12 · Ordem D · ajuste de implantação

A busca da cabana e fogueira agora prioriza terrenos baixos a cerca de 55 blocos da margem e cota próxima de 79. A fogueira procura cota semelhante à da cabana, favorecendo menor distância. São mantidas as verificações de saída e as origens das peças. Confirmar cabana, fogueira e raposas em mundo.

- Principal · 19/12 · ofn5fnog · seed 2235 · bioma_woodland · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/bioma_woodland.jpg) · Fogueira e cabana visíveis nas fotos dos postos. Na praia não aparece a clareira e a vista ao nível do solo enquadra o barranco. Verificar a passagem no salvo antes de alterar. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### 20/12 · Swarm `woodland` · diagnóstico no salvo `ofn5fnog` e correção costeira (`SmpWoodlandCamp`)

**Leituras e referências conferidas:** `AGENTS.md`, `PROGRESS.md`, `docs/smp/PROMPT_RETOMADA.md`, `docs/smp/coordenacao/PROMPT_TRABALHADOR.md`, `docs/smp/coordenacao/README.md`, `docs/smp/README.md`, `docs/smp/MASTER_PLAN.md` (§6, §9.1, §11, §19, §20), `docs/smp/DECISIONS.md`, `docs/smp/ETAPAS.md`, `docs/smp/NEXT_AGENT_PROMPT.md`, `docs/smp/REFERENCES.md`, `docs/smp/MOD_INVENTORY.md`, `docs/smp/references/original-request/PEDIDO.md`, `docs/smp/islands/REFERENCIAS.md`, `docs/smp/islands/ESTRUTURAS.md`, `docs/smp/islands/REPAGINACOES.md`, `.agents/skills/pirates-islands/SKILL.md` e referências (`lotes.md`, `decisoes.md`, `tema.md`, `revisao.md`), `docs/smp/qa/reports/QA_MONTANHAS.md` + 6 imagens (`01.png`–`06.png`), `docs/smp/qa/reports/DOMINADA_REPROVADA.png`, `docs/smp/references/conceitos/bioma_woodland.png`, e referências de qualidade em jogo (`qa-20261218-105205-ilha_dos_pequeninos-colina.png` e `qa-20261218-204306-bioma_clover_plains-chao.png`). `python tools/smp_island.py bioma_woodland` parou em inconsistência pré-existente do plano de outra ilha (`Check plan line 654 for Reino Central`), registrada sem alteração.

**Auditoria de fontes (ordem obrigatória, somente leitura):** `F:/Structure Pack` (755 arquivos listados recursivamente; candidatos como `Creepy_Cabin_(with_interior)-bloxelizer.nbt`, `barbarian_fortified_camp-bloxelizer.nbt`, `forest-tower.litematic`, `raifox-medivial-house.nbt`, `sprawling-mangrove-log-cabin-mansion.nbt` descartados por porte/tom/função divergentes da pequena cabana de observação costeira da referência) e `catalogo.json` dos oito acervos. Mantidos os modelos CTOV já integrados em `salmoura.nbt`: `fox_lodge` (`taiga/house/small_1`, 9 × 11 × 9, com porta de abeto, cama, baú, 9 lanternas e fogueira de chaminé) e `fox_fire` (`taiga/deco/campfire_2`, 4 × 2 × 3, `lit=true`, originalmente com `signal_fire=false` sobre `spruce_planks`).

**Diagnóstico no mundo salvo (`ofn5fnog`, seed `2235`):**
- Ilha centrada em `(-30794, 4465)`, raio `666.0`. `fox_lodge` em `(-30635, 93, 4966)` estava íntegra, com `spruce_door` voltada ao norte em `(-30635, 94..95, 4964)`, degrau `deepslate_brick_stairs` em `(-30635, 93, 4963)`, baú em `(-30636, 94, 4966)`, camas em `(-30634, 94, 4965..4966)` e 9 lanternas. Ligação reta até `fox_fire` `(-30616, 92, 4952)` caminhável em `Y=93`.
- **Causas-raiz das falhas visuais:** (1) `SmpClearings.java` sorteava 192 chunks aleatórios num raio de 666 com custo puxando para `inland=55` e `Y=79`, colocando o acampamento a **~112 blocos da água** e em **`Y=93/92`** (areia em `z=5078`, água em `z=5094`), atrás da crista costeira; (2) `fox_fire` veio com `signal_fire=false` sobre `spruce_planks` (pouca fumaça acima das copas) e havia **`0` `sweet_berry_bush`** em 7 × 7 chunks ao redor; (3) não havia o **riacho** previsto no escopo e em `conceitos/bioma_woodland.png`; (4) `NaturalClientQa.java` apontava `-panorama`, `-chao` e `-noite` para o centro geométrico `(-30794, 4465)` em `Y=110` (**a 526 blocos** do acampamento) e `-mar` para `x=-30794` (~225 blocos a oeste).

**Correção implementada:**
- Nova classe dedicada `src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpWoodlandCamp.java`:
  - Varre 36 azimutes a partir do quadrante sul ensolarado (`island.salt()`) até a linha d'água real (`heights.at >= 64`).
  - Seleciona `fox_fire` em clareira costeira baixa (`Y=64..77`, `20..62` blocos da água, evitando "poço" com penalidade de vizinhos mais altos) e `fox_lodge` 1–2 chunks atrás/acima (`+1..+8` blocos de elevação, igual à silhueta do conceito), validando rota caminhável (`SmpPathfinder.link`, desnível ≤ 1) da praia → `fox_fire` → `fox_lodge`.
  - No `onPlacement` de `fox_fire`, troca apenas o bloco sob a fogueira por `hay_block` e ativa `CampfireBlock.SIGNAL_FIRE=true` + `LIT=true` (coluna de fumaça alta acima das copas).
  - No `decorateChunk` (restrito ao bounding box do acampamento, sem cortar troncos/folhas nem raspar retângulos): riacho sinuoso com cascata musgosa (`WATER`, `MOSSY_COBBLESTONE`, `COBBLESTONE`, `GRAVEL`, `MOSS_BLOCK`, `FERN`) no flanco lateral esquerdo (fallback direito) com contenção de margem e travessia seca ao cruzar a trilha; trilha natural (`COARSE_DIRT`, `ROOTED_DIRT`, `PODZOL`) ligando a água → fogueira → cabana; moitas maduras de `SWEET_BERRY_BUSH` (`AGE` 2–3) e `FERN` em solo livre da clareira.
- Patch limpo `tools/swarm_bioma_woodland.patch` (validado por `git apply --check` e dry-run Python com 3/3 hunks exatos): integra `SmpWoodlandCamp` em `SmpClearings.java`, `NaturalChunkGenerator.java` e enquadramento real em `NaturalClientQa.java` (`-panorama`, `-mar`, `-chao`, `-noite` na enseada planejada).
- `--mudanca`: `bioma_woodland=Acampamento costeiro baixo com riacho musgoso, trilha da praia a fogueira e cabana, fumaça alta de sinal e bagas doces sem cortar a mata`.
- **Estado:** aguardando integração do patch, compilação e QA em jogo pela conta principal. Sem aprovação.

### 20/12 · Rodada 2 após QA `wd0vgmju` (seed `2235`)

- **Falhas observadas em `wd0vgmju`:** `searchCoves` levou ~20s e retornou `null` (`link` dentro do loop e detecção de costa pulando praias `Y=63`), caindo no `fallbackSearch` no topo do morro (`Y=94`, `trail=0`, `stream=0`). `fox_lodge` foi rejeitada em `[-1895, 283]` por árvores geradas antes do encaixe, deixando `posto-fox_lodge.png` vazio e `mar.png` contra um barranco.
- **Correções aplicadas:**
  - `SmpWoodlandCamp.java`: busca costeira em **2 estágios** (detecção de costa incluindo areia `Y=63`, pontuação rápida só por `heights` com `maxFireY=84`, `maxLodgeY=98`, `inland` 14..78 e penalidade suave de poço; `SmpPathfinder.link` + `planStream` apenas nos **top 16** pares, garantindo `< 1s` e fallback costeiro real com `trail` + `stream`); `seaEye` sobre água aberta (`<= 61`, `interior < -12`); `beforeVegetation` + `appliesGuard` e proteção explícita de `hay_block` + `SIGNAL_FIRE=true` em `SmpOutpostGuard.Access`.
  - `tools/swarm_bioma_woodland.patch` (contra estado em disco pós-rodada 1, 3/3 hunks exatos em `SmpClearings.java`, `SmpOutpostGuard.java`, `NaturalChunkGenerator.java`): ativa `beforeVegetation` + `SmpOutpostGuard` e o callback `onPlacement` em `applyCarvers` para `fox_lodge` e `fox_fire`.
- `--mudanca`: `bioma_woodland=Busca costeira rapida em dois estagios incluindo praias Y63, encaixe pre-vegetacao protegido para fox_lodge e fox_fire com fumaca alta, riacho selado nas divisas, trilha e bagas doces`.
- **Estado:** aguardando integração, compilação e novo QA pela conta principal.


## FLASH-2012-06 · Encaixe de estruturas e segredos · 20/12

- **Ilha**. Bosque fechado onde o riacho aponta a chegada e as clareiras revelam cabanas e vestígios ao caminhar.
- **Peças**. fox_lodge, fox_fire e riacho existentes, mais 3 encaixes dentre a cabana do bosque e o vestígio de pedra (Dungeons and Taverns), o abrigo coberto e a fonte de pedra (Moog’s Voyager Structures).
- **Vistas**. Conferir a chegada pelo riacho antes das vistas das descobertas no interior. A folhagem continua dominante. [Conceito da ilha](../../references/conceitos/bioma_woodland.png). [Galeria de Biomes O’ Plenty, vista Woodland](https://www.curseforge.com/minecraft/mc-mods/biomes-o-plenty/gallery).
- **Prova de conclusão**. Confirmar que a chegada e as duas peças de 9xh3du20 se mantêm íntegras. Conferir os novos encaixes, desníveis, acesso e copas em duas ocorrências. Implantação e aprovação visual pendentes no jogo.

A ordem e as posições dos candidatos derivam da ocorrência e da seed, com procura de solo estável e sem nivelamento. O posicionamento acontece antes da vegetação; a proteção atua sobre os blocos da construção e os vãos cobertos de passagem identificados pelo módulo. Permanecem os perfis de minério, superfície e caverna de Salmoura.

Os dois ângulos do catálogo dos mods instalados foram comparados com o conceito local. As origens exatas e os identificadores dos modelos estão em [bioma_salmoura_flash.py](../../../../tools/bioma_salmoura_flash.py). A importação usa os JARs locais conferidos contra o inventário, sem copiar entidades, inventário de origem ou regras de geração. Os modelos resultantes ficam numa biblioteca privada e sem licença de redistribuição presumida. Os oito acervos e a biblioteca do autor não forneceram as peças desta rodada porque a seleção foi atendida no modpack. O monte de toras de pinheiro repete a planta do monte de acácia e saiu da seleção. O raio de separação poupa a vizinhança do acampamento original.
