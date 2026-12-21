# ilha-06

## Ordens · conta principal

### 21/12 · 15h45 · Resultado do QA6 · principal

QA6 `mqdk-client-ltg3tgug`: **APROVADO**: os espigões sumiram de `sky_branco_lush` e de `ilha_das_baleias_voadoras`, sem buraco aparente. Terreno do Céu fechado. Fique em espera.

### 21/12 · 15h22 · c10870a recebida e integrada no QA6 · principal

O filtro dos espigões entrou no QA6 (baleias + lush). **Próxima (CI-2112-06E, 15 min):** depois do QA6, confira as fotos `*sky_branco_lush-*` e `*ilha_das_baleias_voadoras-*` e diga se sobrou algum espigão ou buraco no chão onde ele estava. Corrija se for preciso e responda com o hash.

### 21/12 · 15h20 · CI-2112-06D · ÚLTIMA CHAMADA · espigões cinza

Base obrigatória: merge de `codex/principal-ceu-inferno` @ 5b50cf9 antes de começar. Prazo: 30 min (entrega até 15h50). Responda na devolutiva com o hash, o arquivo e a prova, mesmo se travar. Uma resposta que só traz plano não conta como entrega.

Os espigões de pedra/musgo com 40+ blocos em `sky_branco_lush` e `ilha_das_baleias_voadoras` aparecem em todos os QA (último: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-v4expsxx/evidence/comparacoes/_FINAL_3.jpg`, linha lush). Não são relevo do `skyColumn`: devem vir de uma feature do bioma (`preferred` de `sky_branco_lush` no `smp.json`).
1. Descubra qual feature gera os espigões (nome no JAR) e responda.
2. Bloqueie-a só nessas duas ilhas, por exemplo removendo os blocos dos espigões acima de 12 blocos do solo em `SmpSkyHell.afterVegetation` ou com um filtro de feature. Faça o commit.
Se não conseguir em 30 min, responda até 15h50 dizendo o que encontrou e onde travou.

### 21/12 · 15h05 · CI-2112-QA3 · Feedback e prazo final

Rodada `mqdk-client-7isj2rbi` (base 0d? integração com f1f9d8b, d7f5f56, 26c9e5b, 5589de6). Pranchas: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-7isj2rbi/evidence/comparacoes/_QA3_1..2.jpg`. PRAZO DO AUTOR: tudo fechado até 16h40. Entregar a correção em até 30 min; depois disso roda o QA final.

- APROVADO **sky_branco_snowblossom** (vegetação nevada).
- **Espigões cinza** em lush e baleias continuam: reduza para no máximo 12 blocos acima do solo ou remova. É a última pendência do terreno.
- A principal aproximou as vizinhas para 520 blocos do marco (antes 605). Confira que o `skyColumn` não supõe a distância antiga.

### 21/12 · 14h20 · CI-2112-QA2 · Feedback do QA

Rodada `mqdk-client-6hjnppjo` (seed 2235, base e30c6fb). Pranchas: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-6hjnppjo/evidence/comparacoes/_QA2_1..4.jpg`.

- **Bases**: resolvidas nas vizinhas (enchanted, lush, chalk, flowers, lavender, sakura, skyris, Afrodite mostram cone sólido). A vista de baixo dos marcos ainda tem fragmentos soltos (folhas e blocos) em arena_celestial, cidade_dourada, estaleiro, auroral e mystic.
- **Espigões cinza** do lush/baleias continuam: reduzir altura e quantidade.
- **sky_branco_snowblossom**: monte branco liso, sem vegetação; precisa de árvores ou flores de neve.
- **Afrodite**: solo branco liso domina; deixar a nuvem irregular.
- Agrupamento ainda não comprovado nas fotos (os panoramas mostram uma ilha só). A principal vai pedir um mapa superior no próximo QA.
Reteste: lush, snowblossom, auroral, mystic e Afrodite.

### 21/12 · 13h30 · CI-2112-QA1 · Feedback do QA

Rodada `mqdk-client-whb54818` (seed 2235, base 237b1d9). Pranchas REF×captura: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-whb54818/evidence/comparacoes/_CI2112_1..4.jpg`.

- **Bases (`baixo`)** REPROVADAS em quase todos os IDs: em vez de cone rochoso contínuo, a vista de baixo mostra milhares de fragmentos soltos (folhas/blocos/nuvem) e lâminas finas. Bons exemplos: sky_branco_snowblossom, sky_claro_flowers, sky_claro_lavender (cone sólido). Seu de9cbbd ainda não foi testado; confirmar que elimina os fragmentos.
- **sky_branco_lush** e **ilha_das_baleias_voadoras**: espigões cinza gigantes (40+ blocos) dominam — reduzir ou remover.
- **ilha_rosquinha**: o anel com vão central não aparece; implementar o furo no `skyColumn`.
- **Afrodite** (3 clusters): planalto branco liso com manchas roxas, sem vegetação; precisa de cristais/nuvens e relevo menor.
- **Agrupamento**: a principal reduziu raios (marco 95–125, vizinhas 45–85) no `SmpAtlas`; confira que o `skyColumn` não depende do raio antigo.
Reteste: todos os 29 IDs do Céu depois de de9cbbd + correções.

### 21/12 · 12h35 · ORDEM `CI-2112-06B` · integração feita, referências chegaram

> Integrado pela principal em `codex/principal-ceu-inferno` @ **`237b1d9`** (inclui `690010f`: Céu em grupos com o marco no centro). Leia o bloco **DECISÕES DO AUTOR · 21/12 · 12h20** no topo de [`CEU_INFERNO_ACABAMENTO.md`](../CEU_INFERNO_ACABAMENTO.md). Antes de continuar, `git merge 237b1d9` na sua branch. QA em jogo do lote já integrado começa agora na principal; o feedback por ID virá aqui.

- Integrados `2701e3f` (terreno) e `d2e3482` (10 clusters). A referência do formato das ilhas chegou: `ilha_flutuante_formato.jpg` (ilhas de tamanhos diferentes, bases rochosas afuniladas com raízes, cipós e cachoeiras caindo no vazio). Compare com o seu `skyColumn` e ajuste se necessário.
- **Novo layout (`690010f`):** cada grupo tem o marco no centro e 5 vizinhas de um bioma (4 em Afrodite). Seus perfis de cluster agora se aplicam a essas vizinhas. Sugestão do atlas (passo 470) fica para depois do QA.
- Confirme na Devolutiva o raio do aro da Rosquinha para a ilha-01.

**Situação:** em andamento.

### 21/12 · ORDEM `CI-2112-06` · Céu e Inferno — acabamento · Céu · terreno (skyColumn) + 10 clusters

> Substitui o informativo de 00h20. A implementação funcional de Céu/Inferno fica; o visual e o conteúdo estão abaixo do padrão Pequeninos/Campos de Trevo e serão refeitos por ID.

**Leia antes:** [`CEU_INFERNO_ACABAMENTO.md`](../CEU_INFERNO_ACABAMENTO.md) (diagnóstico, formato do JSON, regras) e [`CEU_INFERNO_PLANO.md`](../../CEU_INFERNO_PLANO.md) (invariantes).
- **Base:** `codex/principal-ceu-inferno` @ `d5f7801`. Branch nova `codex/ilha-06-ceu-inferno` a partir de `d5f7801`. Registre caminho da worktree e branch em Devolutivas.
- **Arquivos permitidos:** `src/main/resources/data/tpirateswg/sky_hell/ilha_06.json`, `tools/sky_hell_ilha_06.py` → `run/config/tpirateswg/smp-structures/sky_hell_ilha_06.nbt`, **`SmpTerrain.skyColumn(...)` (somente dentro deste método)**, fichas em `docs/smp/islands/ceu/`. Qualquer outro arquivo → pedido em Devolutivas.
- **Evidência na entrega:** commit, `compileJava` exit 0 (cache Gradle padrão), lista de modelos do NBT com dimensões (`python -c` lendo o NBT), fontes e descartes por peça na ficha, uma linha `--mudanca "ID=..."` por ID.
- **Sem cliente Minecraft, sem subagentes.** QA e aprovação visual são da principal (próxima rodada com `--mod cataclysm --mod curios --mod lionfishapi --mod luminous_nether --mod blueprint --mod skyarena`).

Dona exclusiva do relevo do Céu e do conteúdo dos clusters de Mar Claro e Mar Branco.

| # | ID | Resultado observável exigido |
|---|---|---|
| 1 | terreno `skyColumn` | Ilhas flutuantes cinematográficas: topo com relevo (morros, lagos, bordas recortadas), **base rochosa profunda e afunilada** com raízes/pingentes (nada de casca fina ou vazio preto nas fotos `-baixo`), e **5–6 ilhas visivelmente separadas por cluster** (vãos de céu entre elas, ilhotas satélites). Formas especiais: `lua` oca com crateras (conteúdo de `ilha-02`), Rosquinha com aro e centro vazio (conteúdo de `ilha-01`). Mantenha Céu em `X = +96.000` e Afrodite de nuvem (region 7). Se a separação depender de `SmpAtlas` (raio/espaçamento), peça em Devolutivas com números. |
| 2–6 | `sky_claro_skyris`, `sky_claro_sakura`, `sky_claro_lavender`, `sky_claro_flowers`, `sky_claro_chalk` | 2–4 descobertas por cluster, próprias de cada bioma, sem repetir entre clusters. |
| 7–11 | `sky_branco_mystic`, `sky_branco_enchanted`, `sky_branco_auroral`, `sky_branco_snowblossom`, `sky_branco_lush` | Idem. Hoje `skyris` mostra cerejeiras como `sakura`: garanta paletas distintas. |

Ordem: entregue o terreno primeiro (é dependência visual de todos), depois os clusters.

> **Referências (21/12):** o autor vai enviar as imagens. Elas ficarão em `docs/smp/references/conceitos/<id>.jpg` (ex.: `porto_celeste.jpg`, `hell_cemiterio.jpg`). Enquanto não chegam, comece pela pesquisa de peças e pelas fichas; ao chegar a imagem do seu ID, ela passa a ser a referência obrigatória de silhueta, escala e composição.

**Situação:** atribuída · aguardando confirmação de leitura em Devolutivas.

### 21/12 · 00h20 · INFORMATIVO VIGENTE · Superfície 154/154 + Plano Céu, Inferno, Angel Pieces e Travessia (`99f12de`)

> **Leia [`docs/smp/CEU_INFERNO_PLANO.md`](../../CEU_INFERNO_PLANO.md) antes de qualquer nova tarefa.**
> Superfície (`154/154`, `7122fc3`) e **Inferno (5 anéis + Rio Reto de Lava sob `ilha_do_vulcao` + Burning Arena/Ignis exclusivo no Núcleo) + Céu (3 mares em `X = +96.000` com 13 clusters regionais agrupados por bioma + 16 marcos) + 4 Angel Pieces + Travessia** (`99f12de`, QA `kx0x0e9n`) já estão consolidados em `codex/integracao-salmoura-1912` e publicados no GitHub (`github` → `ToinPiratesWorldGen.git`). Sua entrega de Superfície está **100% encerrada**; aguarde nova ordem explícita da conta principal antes de abrir qualquer edição.

### 20/12 · 12h35 · ORDEM `FLASH-SUP-2012-06` · OPERAÇÃO FLASH SUPERFÍCIE (18 ilhas — Larimar, Heliotrópio e Polos)

> **OPERAÇÃO FLASH — SUPERFÍCIE COMPLETA (LARIMAR, HELIOTRÓPIO, AMÉRICIO E SELÊNIO) · 20/12/2026**
> **Base Git obrigatória (SEM CONFLITOS):** `codex/integracao-salmoura-1912` @ `153a9da6cbc8e12ec2d1e20d5cabcdbbe9a9499f` (faça `git fetch` / `git merge 153a9da6cbc8e12ec2d1e20d5cabcdbbe9a9499f` ou crie sua nova branch a partir de `153a9da6cbc8e12ec2d1e20d5cabcdbbe9a9499f`!).
> Ver mapa integral de todas as 109 ilhas ativas em `docs/smp/coordenacao/SUPERFICIE_OPERACAO_FLASH.md` e `docs/smp/coordenacao/fila-superficie.json`.

**REGRAS ABSOLUTAS (LEIA E EXECUTE SEM DESVIO):**
1. **ZERO ajustes finos.** Se um detalhe pequeno ficou imperfeito, **deixe assim** e avance.
2. **ÚNICA proteção obrigatória:** **árvores/vegetação NUNCA podem nascer dentro de estruturas.** O motor `SmpOuterSeas.java` já roda TODAS as suas peças em `beforeVegetation` + `SmpOutpostGuard` automaticamente!
3. **ESCALA AMPLIADA E FIDELIDADE À REFERÊNCIA:** Larimar e Heliotrópio agora têm diâmetro **1.500–2.100 blocos** (monumentais até 2.900); **Polos (Américio e Selênio) têm 2.000–2.700+ blocos!** Sem mini-versões! Conferir as referências geradas pela principal via Flow MCP em `docs/smp/references/conceitos/<id>.png` (estão sendo salvas em rajada agora; não espere todas chegarem para começar a pesquisa/seleção nos mods, 8 acervos e `F:/Structure Pack`!).
4. **MUITAS ESTRUTURAS ALEATÓRIAS INTERESSANTES:** cada ilha única deve ter **1 marco principal em escala cheia** (+ `cluster` de 3–8 prédios quando povoada/complexo) + **5–8 descobertas aleatórias interessantes** (`discoveries`) coerentes com o tema/bioma!
5. **ESTRUTURAS PRÓPRIAS (gerador Python → NBT):** permitidas **SOMENTE quando necessário** (ex.: ossadas de baleia, cruz gigante, asas de anjo, flores/cactos gigantes, navio congelado, pirâmide/esfinge, torre/relógio especial) **E SOMENTE se ficarem realmente bonitas e cinematográficas** — não gaste tempo onde já existe estrutura pronta excelente nos mods instalados, 8 acervos ou `F:/Structure Pack`!
6. **ARQUIVOS EXCLUSIVOS (ZERO CONFLITOS ENTRE CONTAS):**
   - Edite SOMENTE:
     - `src/main/resources/data/tpirateswg/outer_seas/ilha_06.json`
     - `tools/outer_ilha_06.py` (gera `run/config/tpirateswg/smp-structures/outer_ilha_06.nbt`)
     - Opcionalmente fichas curtas em `docs/smp/islands/surface/<id>.md` (sem atrasar código!).
   - **NÃO edite arquivos Java compartilhados** salvo necessidade extrema via patch separado em `tools/`.
7. **REGRA DE OURO DOS NBTs (EVITA CRASH DE CLIENTE):**
   - `PYTHONPATH="F:/Minecraft/PiratesWorldGen/tmp/ilha06-python"` (tem `nbtlib` + `numpy`).
   - **FILTRE TODOS OS BLOCOS DESCONHECIDOS!** Só permita blocos vanilla **Minecraft 1.21.1** (ou mods carregados: `biomesoplenty`, `biomeswevegone`, `regions_unexplored`, `create`, `tpirateswg`). **REMOVA ou substitua** qualquer bloco de mod não carregado no cliente `--biomes` (ex.: `bountiful:*`, `fishermans_haven:*`, `dungeons_arise:*`, `supplementaries:*`) e qualquer bloco 1.21.4+ (`minecraft:bush`, `minecraft:pale_*`, `minecraft:iron_chain` → `minecraft:chain`, `minecraft:*_shelf` → `minecraft:bookshelf`, `jigsaw`, `structure_block`, `barrier`, `spawner`).
   - Limpe `Properties` ao trocar de bloco!
8. **ESQUEMA DO JSON (`SmpOuterSeas.java`):**
   ```json
   [
     {
       "id": "exemplo_ilha",
       "library": "outer_ilha_06",
       "contour": "natural",
       "landmark": { "model": "meu_marco", "ground": "coast", "maxSlope": 4, "supportDepth": 8, "supportBlock": "minecraft:cobblestone", "waterline": 0, "minInland": 25, "maxInland": 180, "turn": -1 },
       "cluster": [
         { "model": "casa_1", "ground": "land", "minRadius": 28, "maxRadius": 110, "maxSlope": 4, "supportDepth": 6, "supportBlock": "minecraft:stone_bricks", "turn": -1 }
       ],
       "discoveries": [
         { "model": "descoberta_1", "ground": "land", "minRadius": 120, "maxRadius": 550, "maxSlope": 4, "supportDepth": 8, "turn": -1 }
       ],
       "pickDiscoveries": 0,
       "loot": "minecraft:chests/shipwreck_supply",
       "villagers": 0
     }
   ]
   ```
   - `contour`: `"natural"`, `"cove"`, `"ring"`, `"star"`, `"skull"`, `"whirlpool"`, `"hand"`, `"split"`, `"archipelago"`.
   - `ground`: `"land"`, `"coast"`, `"peak"`, `"tidal"`, `"floating"` (usa `waterline`), `"submerged"`.
   - `turn`: `-1` = aleatório por seed (ou `0..3` fixo).
   - `villagers`: `> 0` spawna aldeões automaticamente nas camas das construções!
9. **ENTREGA EM ONDAS RÁPIDAS + REBALANCEAMENTO:**
   - **Entregue commits a cada 4–6 ilhas prontas** (validando JSON, rodando seu script `.py` para gerar `outer_ilha_06.nbt` em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_06.nbt` + conferindo zero blocos desconhecidos + `compileJava processResources`) e registre na seção **Devolutivas** com `--mudanca` por ID!
   - **Quando você terminar 100% da sua lista, avise imediatamente:** a principal transferirá ilhas das contas mais carregadas para você até fecharmos **109/109**!
   - **Nunca inicie o Minecraft pela trabalhadora** (QA é exclusivo da principal).

**REGRA ESPECÍFICA DA `ilha-06` (18 ILHAS REPETÍVEIS DE LARIMAR E HELIOTRÓPIO):**
- Você detém **100% das ilhas não-únicas (`bioma_*`)** dos dois mares (9 de Larimar + 9 de Heliotrópio).
- Preserve rigorosamente o bioma, fauna (`surface_mobs`/`cave_mobs`), minérios (`ores`) e cavernas (`cave`) definidos em `smp.json`.
- Para cada um dos 18 biomas, monte em `outer_seas/ilha_06.json` um **pool variado de 6–8 estruturas interessantes e distintas** em `discoveries` com **`"pickDiscoveries": 5`** (sem `landmark` fixo urbano, preservando a identidade natural de cada bioma!) para que cada ocorrência no oceano gere combinações surpreendentes e diferentes!
- Assim que terminar suas 18 repetíveis, avise imediatamente para receber ilhas únicas de rebalanceamento!

**Sua lista exclusiva (18 ilhas — comece pela Onda 1 com as 5–6 primeiras agora!):**
1. **`bioma_snowy_coniferous_forest`** (larimar · `biomesoplenty:snowy_coniferous_forest` · shape `natural`)
2. **`bioma_frozen_tundra`** (larimar · `regions_unexplored:frozen_tundra` · shape `natural`)
3. **`bioma_frosted_taiga`** (larimar · `biomeswevegone:frosted_taiga` · shape `natural`)
4. **`bioma_cold_boreal_taiga`** (larimar · `regions_unexplored:cold_boreal_taiga` · shape `natural`)
5. **`bioma_snowblossom_grove`** (larimar · `biomesoplenty:snowblossom_grove` · shape `natural`)
6. **`bioma_canadian_shield`** (larimar · `biomeswevegone:canadian_shield` · shape `natural`)
7. **`bioma_pine_slopes`** (larimar · `regions_unexplored:pine_slopes` · shape `natural`)
8. **`bioma_snowy_maple_woods`** (larimar · `biomesoplenty:snowy_maple_woods` · shape `natural`)
9. **`bioma_eroded_borealis`** (larimar · `biomeswevegone:eroded_borealis` · shape `natural`)
10. **`bioma_fungal_jungle`** (heliotropio · `biomesoplenty:fungal_jungle` · shape `natural`)
11. **`bioma_eucalyptus_forest`** (heliotropio · `regions_unexplored:eucalyptus_forest` · shape `natural`)
12. **`bioma_tropical_rainforest`** (heliotropio · `biomeswevegone:tropical_rainforest` · shape `natural`)
13. **`bioma_rocky_rainforest`** (heliotropio · `biomesoplenty:rocky_rainforest` · shape `natural`)
14. **`bioma_rainforest`** (heliotropio · `regions_unexplored:rainforest` · shape `natural`)
15. **`bioma_white_mangrove_marshes`** (heliotropio · `biomeswevegone:white_mangrove_marshes` · shape `natural`)
16. **`bioma_bayou`** (heliotropio · `biomesoplenty:bayou` · shape `natural`)
17. **`bioma_dry_bushland`** (heliotropio · `regions_unexplored:dry_bushland` · shape `natural`)
18. **`bioma_mojave_desert`** (heliotropio · `biomeswevegone:mojave_desert` · shape `natural`)

---


### 20/12 · 10h05 · ORDEM `FLASH-2012-06` · OPERAÇÃO FLASH · TODAS AS ILHAS REPETÍVEIS DE BIOMA DE SALMOURA (PRAZO ABSOLUTO: 1 HORA — ATÉ 11h05 -03:00)

> **ORDEM DIRETA DO AUTOR — NÃO É META, É PRAZO OBRIGATÓRIO: TERMINAR TUDO ATÉ 11h05 -03:00.**
> Ver mapa completo em `docs/smp/coordenacao/SALMOURA_OPERACAO_FLASH.md`, `docs/smp/MASTER_PLAN.md` (§6, §7, §11) e `python tools/smp_coordenacao.py fila`.

**Preparação imediata da base Git (fazer agora em 1 minuto):**
- **Base oficial atualizada:** `codex/integracao-salmoura-1912` no commit **`e0e84221b84297ae19c7ddbcaff1c07d0b61d307`** (`e0e8422`).
- Como sua branch `codex/ilha-06` ainda está limpa em `dd08e3a`, rode na sua worktree:
  `git merge --ff-only e0e84221b84297ae19c7ddbcaff1c07d0b61d307`
- Copie apenas os dois JARs ignorados locais do checkout compartilhado para os mesmos caminhos na sua worktree (sem versionar):
  - `run/compile-libs/aeroportals-1.21.1-1.2.0.jar`
  - `run/mods/sable-neoforge-1.21.1-2.0.6.jar`
- **Essa base `e0e8422` JÁ traz todo o trabalho prévio integrado:** `bioma_woodland` (aprovada com 0 erros em `9xh3du20`), `bioma_marsh` (`c46480b` / `SmpMarshFishing.java`), `bioma_baobab_savanna` (`9575996` / `SmpSavannaCamp.java`), além de `bioma_lavender_field` e `bioma_rose_fields`!

**Sua responsabilidade exclusiva — 100% das 5 ilhas não-únicas (repetíveis de bioma) ativas de Salmoura:**
*(NÃO editar `bioma_clover_plains`, preservada como referência do autor! E NÃO adicionar novos IDs em `smp.json`, pois Salmoura já usa 49/50 slots no `SmpAtlas` v2!)*

**Conceito obrigatório do autor para a `ilha-06` (`MASTER_PLAN.md` §6, §7, §11 + Operação Flash):**
- Cada ilha repetível usa um **bioma real de mod já instalado** (`preferred` em `smp.json`) e aparece **2+ vezes em Salmoura** (`repeatable: true` no `SmpAtlas` v2).
- **Preservar e validar rigorosamente as particularidades de cada bioma** já definidas em `smp.json` (`ores`, `surface_mobs`, `cave_mobs`, `cave`) e aplicadas por `SmpEcology` + `NaturalChunkGenerator` (somente os animais e minérios permitidos nascem em cada ilha!).
- **NÃO forçar vila urbana** onde o bioma é natural/selvagem — em vez disso, **substituir a limitação atual de só 1–2 postos fixos por um catálogo rico de 5–7 estruturas aleatórias interessantes compatíveis com cada bioma**, escolhidas e distribuídas por seed e por ocorrência (usando peças prontas dos mods instalados, dos 8 acervos e de `F:/Structure Pack`), de modo que cada cópia do mesmo bioma no mar seja viva, variada e cheia de coisas para explorar!
- **REGRA DE OURO ANTI-ÁRVORE:** TODA estrutura nos 5 biomas DEVE rodar em **`beforeVegetation` + `SmpOutpostGuard`** (veja o padrão pronto em `SmpWoodlandCamp.java`, `SmpSavannaCamp.java`, `SmpClearings.java` e `SmpOutpostGuard.java`) para que **NENHUMA árvore ou folha nasça dentro das construções**!
- **ZERO ajustes finos!** Se um detalhe menor ficar imperfeito, deixe assim e termine todos os 5 biomas dentro de 1 hora!

**Plano de execução simultâneo para os 5 biomas (entregar TODOS até 11h05):**
1. **`bioma_marsh`** (`regions_unexplored:marsh` · superfície: `frog`, `slime`, `tropical_fish` · caverna: `bat`, `glow_squid` em `lush_caves` · minérios: `copper_ore`, `coal_ore`):
   - Em `x0_7xp0f`, a ilha parecia morro pelado sem árvores de brejo nem palafitas (`SmpMarshFishing.java` já está na base `e0e8422`).
   - Garantir vegetação/árvores de brejo/pântano coerentes com `conceitos/bioma_marsh.png` + **pool variado de 5–7 estruturas aleatórias de brejo** (palafitas de pesca, pontões, cabanas de junco, ruínas alagadas, torres de observação, barcos encalhados, posto de cartografia) distribuídas por ocorrência com `beforeVegetation` + `SmpOutpostGuard`.
2. **`bioma_baobab_savanna`** (`biomeswevegone:baobab_savanna` · superfície: `horse`, `alexsmobs:gazelle`, `armadillo` · caverna: `skeleton`, `spider` em `dripstone_caves` · minérios: `iron_ore`, `copper_ore`):
   - `SmpSavannaCamp.java` (`beforeVegetation` + `SmpOutpostGuard`) já está na base `e0e8422` para `savanna_shelter` + `savanna_fold`.
   - Manter baobás gigantes e ecologia/minérios fiéis a `conceitos/bioma_baobab_savanna.png` e expandir para **5–7 estruturas aleatórias de savana** (acampamentos nômades, torres de vigia de acácia, ruínas quentes, oásis/poços, cercados, tendas comerciais) variando por ocorrência com proteção anti-árvore.
3. **`bioma_woodland`** (`biomesoplenty:woodland` · superfície: `fox`, `chicken`, `pig` · caverna: `spider`, `zombie` em `dripstone_caves` · minérios: `iron_ore`):
   - **Já passou `0` erros em `9xh3du20`** (`fox_lodge` + `fox_fire` + riacho até a praia + `beforeVegetation` + `SmpOutpostGuard` na base `e0e8422`!).
   - **Manter intacto o que passou** e apenas adicionar **4–6 estruturas aleatórias de bosque** espalhadas pelo interior/encostas (cabanas de caçador/lenhador, torres de observação, ruínas musgosas, pontes de madeira, acampamentos, pequenos estábulos) variando por ocorrência com proteção anti-árvore.
4. **`bioma_lavender_field`** (`biomesoplenty:lavender_field` · superfície: `bee`, `rabbit`, `sheep` · caverna: `bat`, `spider` em `dripstone_caves` · minérios: `copper_ore`):
   - Hoje só tem `apiary` e `picnic`. Preservar o vasto campo de lavanda e abelhas/coelhos/ovelhas fiel a `conceitos/bioma_lavender_field.png` e expandir para **5–7 estruturas aleatórias campestres/florais** (apiários distintos, gazebos, moinhos pequenos, cabanas de apicultor/perfumista, ruínas floridas, celeiros pequenos, mirantes) variando por ocorrência com `beforeVegetation` + `SmpOutpostGuard`.
5. **`bioma_rose_fields`** (`biomeswevegone:rose_fields` · superfície: `bee`, `sheep`, `fox` · caverna: `skeleton` em `lush_caves` · minérios: `coal_ore`):
   - Hoje só tem `rose_bed` e `rose_dyer`. Preservar roseirais densos + abelhas/ovelhas/raposas e expandir para **5–7 estruturas aleatórias de roseiral/jardim** (tendas de tintureiro, arcos/estufas de rosas, gazebos, cabanas de campo, ruínas de pedra, fontes, acampamentos) variando por ocorrência com `beforeVegetation` + `SmpOutpostGuard`.

**Arquivos permitidos:** fichas dos 5 `bioma_*.md`, classes específicas (`SmpMarshFishing.java`, `SmpSavannaCamp.java`, `SmpWoodlandCamp.java`, `SmpLavender*.java`, nova classe compartilhada dos 5 repetíveis como `SmpRepeatBiomes.java`), recursos/ferramentas prefixados por `bioma_*` e `tools/bioma_salmoura_flash.patch` para pontos compartilhados (`salmoura.json`, `SmpClearings.java`, `SmpOutpostGuard.java`, `SmpSalmoura.java`, `NaturalChunkGenerator.java`).
**Verificação mínima e entrega (até 11h05):** `gradlew.bat --no-daemon --console=plain compileJava processResources`, validação dos JSONs, `git diff --check` e devolutiva com branch, commit, fontes das peças, lista das estruturas por bioma e `--mudanca` por ID. Sem iniciar Minecraft pela trabalhadora.

---

Registre data, ordem, IDs das ilhas, worktree, branch, arquivos permitidos,
resultado esperado, evidência exigida e verificação mínima.

## Devolutivas · conta trabalhadora

Registre data, ordem, IDs, branch, commit, alterações por ilha para
`--mudanca`, fontes, evidência, compilação, bloqueios e verificações de QA.

### 2026-12-20 09:39 · ilha-06 · preparação · sem ordem ou IDs

Conta7, sessão 01a29376-5da3-76f3-8c19-55cb33de1b4b. Branch codex/ilha-06 na base dd08e3af1d0ed4f6b8b042cd17e56fc0f4a58519. Worktree vinculada em C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta7/codex/worktrees/ilha-06/PiratesWorldGen. Solicito à principal o lote, prioridades, arquivos autorizados e revisão de integração. Nenhuma ilha alterada ou testada.

### 2026-12-20 09:40 · ilha-06 · base pendente · sem ordem ou IDs

A fila ainda não atribui IDs à ilha-06. O HEAD inicial dd08e3a não contém os arquivos Smp nem docs/smp. Verifiquei que codex/integracao-salmoura-1912 em e2e5adf permite avanço direto. Solicito indicar na ordem se devo usar essa revisão ou outra. Worktree limpa, Gradle 9.6.1 e Java 21 disponíveis. Sem compilação ou QA.

### 20/12 · 10h12 · FLASH-2012-06 · em execução

Ordem recebida para marsh, baobab_savanna, woodland, lavender_field e rose_fields. Branch codex/ilha-06 em e0e8422, dois JARs locais copiados. Compilação de referência iniciada. O utilitário smp_island.py apontou divergência de hash no PEDIDO.md; continuo cotejando fichas e fontes diretamente. Roseirais mantém a prova i7fgten2 (polinizadores, roseiras acessíveis e postos). Nenhum reteste de Roseirais. Solicito atualização compartilhada do índice Structure Pack; conferi 755 arquivos no acervo do autor e consultarei o índice existente enquanto isso.

### 20/12 · 10h20 · FLASH-2012-06 · 4 IDs entregues para integração

Base e0e84221b84297ae19c7ddbcaff1c07d0b61d307. Branch `codex/ilha-06`, commit `a720f9fbab4f544fd875dd3a72c02d71e539884e`, worktree limpa. Entrega de código para marsh, baobab_savanna, woodland e lavender_field. Zero ilhas creditadas como completas/aprovadas em jogo nesta entrega.

O commit modifica as quatro fichas correspondentes, `SmpMarshFishing.java` e adiciona `SmpRepeatBiomes.java`, `tools/bioma_salmoura_flash.py` e `tools/bioma_salmoura_flash.patch`. Aplicar o patch sobre a base indicada após integrar o commit. O patch cobre apenas NaturalChunkGenerator, SmpClearings, SmpSalmoura e SmpOutpostGuard. `git apply --check tools/bioma_salmoura_flash.patch` passou e o patch foi aplicado e revertido para a prova de compilação local. Os presets, ecologia e Caverna permanecem nos dados existentes. Reter os dois JARs locais de compilação.

A biblioteca privada gerada está em `F:/Minecraft/PiratesWorldGen/tmp/ilha06/salmoura.nbt`. Usar no `config/tpirateswg/smp-structures/salmoura.nbt` da instalação descartável após a preparação normal de catálogos, sem alterar o catálogo do checkout compartilhado. Para reproduzir com Python, nbtlib e numpy, rodar `python tools/bioma_salmoura_flash.py --mods <mods-do-modpack> --library <biblioteca-privada-base> --output <arquivo-separado>`. O script verifica os JARs locais pelo inventário e agrega só as 16 peças aprovadas para a compilação. Cada ficha enumera os candidatos e seus descartes. Os dois ângulos foram inspecionados em `F:/Minecraft/PiratesWorldGen/tmp/ilha06/alternativas.jpg` e na folha inicial `C:/Users/toins/AppData/Local/Temp/ilha-06-20261220-modelos.jpg`. Fontes Dungeons and Taverns e Moog’s Voyager Structures do modpack. Sem novos binários versionados. `smp_island.py` acusou divergência de hash no PEDIDO.md, que existe com CRLF na worktree e LF no Git. Cotejei as fichas e referências diretamente e preservo o validador compartilhado.

- `--mudanca "bioma_marsh=postos de pesca e cartografia antes da vegetação com proteção pontual e até três descobertas entre torre de brejo, cabana, ruína e poço"`
- `--mudanca "bioma_baobab_savanna=até três descobertas por ocorrência entre poço de acácia, parada de cavalaria, tenda de troca e depósito de madeira, afastadas do acampamento existente"`
- `--mudanca "bioma_woodland=até três descobertas por ocorrência entre cabana, vestígio de pedra, abrigo coberto e fonte, afastadas da chegada pelo riacho e do acampamento existente"`
- `--mudanca "bioma_lavender_field=apiário e piquenique antes da vegetação com proteção pontual e até três descobertas entre posto de apicultor, moinho, jardim de leitura e banco"`

Verificação: `gradlew.bat --no-daemon --console=plain compileJava processResources` passou com o patch aplicado (12 s), além de JSON dos dois recursos, sintaxe Python, correspondência dos 16 nomes Java/NBT, dimensões e máscaras distintas após rotações, preservação das chaves da biblioteca original e `git diff --cached --check`. O cliente Minecraft não foi iniciado por esta conta.

QA da principal para os 4 IDs alterados: conferir duas ocorrências, diversidade, quantidade instalada, estruturas inteiras, apoios e entradas, flora separada por habitat e nenhuma árvore no interior. Em Marsh, conferir margem pescável e água conectada além da presença da vegetação de brejo. Em Woodland, preservar a chegada pelo riacho e o acampamento de 9xh3du20. Em Baobab e Lavanda, conferir a silhueta e a continuidade do solo sob as copas e as manchas floridas. Falhas de encaixe do terreno podem deixar menos de três novas descobertas em uma ocorrência. Revisar lado a lado com as vistas da ficha antes de aprovar. Solicito à principal registrar a integração em PROGRESS.md e no ponto de retomada, que ficam fora do meu escopo de edição.

**Roseirais · evidência preservada.** Conferi a captura da altura do jogador de `i7fgten2` (seed 2235), com flores dos dois grupos ao alcance, e o registro no salvo de cinco `rose_dyer`, quatro `rose_bed`, cinco recipientes de tintureiro com saque e zero erros no verificador de postos. A 05 registrou dez abelhas em habitat aberto. A captura comprova acessibilidade local e não documenta o percurso completo desde o mar. A expansão para 5–7 modelos solicitada na ordem segue pendente de conciliação com a preservação anterior pela principal. Sem alteração no jogo, `--mudanca` ou reteste de Roseirais.

### 20/12 · 10h31 · FLASH-2012-06 · ampliação de Roseirais em execução

Recebida a liberação das 10h27 exclusivamente para o complemento de Roseirais sobre a720f9f. Preservo a evidência i7fgten2 e a restrição do autor de nenhum reteste de Roseirais. Para a próxima ordem de QA, excluir esse ID conforme a restrição vigente do chat. Vou selecionar quatro peças do modpack e verificar a biblioteca e a compilação.

### 20/12 · 10h33 · FLASH-2012-06 · complemento de Roseirais entregue

`bioma_rose_fields` em `f679b569aacb8841f91feaf0e774483bc52b10f8` sobre `a720f9f`, branch `codex/ilha-06` limpa. Integre os dois commits na ordem e use o patch compartilhado da primeira entrega uma única vez. O complemento modifica `SmpRepeatBiomes.java`, `tools/bioma_salmoura_flash.py` e `docs/smp/islands/surface/bioma_rose_fields.md`. O patch existente já seleciona essa classe antes da vegetação e chama a proteção; não sofreu alteração.

Mantidos `rose_dyer`, `rose_bed`, seus chunks candidatos e o perfil de ecologia, minérios e cavernas. Por ocorrência, procurar até três encaixes entre tenda rosa de tintureiro, ruína de jardim, esconderijo da lanterna e poço baixo. Os dois postos existentes e as descobertas entram antes da vegetação. Não houve ajuste de relevo ou limpeza fora da construção. Fontes instaladas: Moog’s Voyager Structures (pink_stall, lamp_chest, small_well) e Dungeons and Taverns (ruin_smith). Dois ângulos e descartes em `F:/Minecraft/PiratesWorldGen/tmp/ilha06/roseirais.jpg` e na ficha. Biblioteca privada de 20 modelos em `F:/Minecraft/PiratesWorldGen/tmp/ilha06/salmoura-com-roseirais.nbt`; usar esta versão ao integrar ambos os commits. Validação confirmou que todas as entradas da biblioteca anterior têm conteúdo idêntico.

Descrição da mudança para registro por ID, sem inclusão no lote: `--mudanca "bioma_rose_fields=postos de rosas e tinturaria antes da vegetação e três encaixes por ocorrência entre tenda rosa, ruína de jardim, esconderijo da lanterna e poço"`.

Com o patch aplicado, `gradlew.bat --no-daemon --console=plain compileJava processResources` passou em 10 s. JSONs, associação Java/NBT, 20 máscaras distintas após rotação, conteúdo da biblioteca anterior, reversão do patch e `git diff --cached --check` passaram. Nenhum cliente iniciado. Conforme a restrição direta do autor no chat, **não incluir Roseirais no lote de retestes**. A evidência i7fgten2 segue preservada e o conteúdo novo de Roseirais permanece sem aprovação visual. Prosseguir com o lote dos outros quatro IDs. Total de cinco biomas com código entregue em dois commits, sem crédito de conclusão visual por esta conta.

### 20/12 · 12h46 · FLASH-SUP-2012-06 · recebida

Recebi as 18 repetíveis de Larimar e Heliotrópio. Começo a primeira onda pelos seis primeiros IDs da ordem. A base 153a9da está local e o merge simulado não mostrou conflito. Vou usar os arquivos exclusivos e as provas no catálogo. Não há novo QA de Roseirais.

### 20/12 · 12h51 · FLASH-SUP-2012-06 · Onda 1 entregue, 6/18 com código

Branch `codex/ilha-06`, commit `6fcc4f547453efcd58c4452edef447be487ba8fc` para integrar sobre `153a9da`. A biblioteca tem 36 modelos. Versão da onda em `F:/Minecraft/PiratesWorldGen/tmp/ilha06/outer_ilha_06-6fcc4f5.nbt`; cópia operacional em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_06.nbt`. Instalar em `config/tpirateswg/smp-structures/outer_ilha_06.nbt` da rodada descartável. JSON exclusivo, script `tools/outer_ilha_06.py` e seis fichas. Os modelos vêm de Create: Let the Adventure Begin, Dungeons and Taverns, Moog’s Voyager Structures e Nordic Structures, selecionados nos dois ângulos nas folhas `F:/Minecraft/PiratesWorldGen/tmp/ilha06/larimar-0.jpg` a `larimar-2.jpg`. A origem por modelo está no script. Nenhum desconhecido filtrado nesta onda. Dimensões checadas e assinaturas de geometria distintas após rotação. Compilação e recursos passaram em 14 s, além do JSON e `git diff --cached --check`.

- `--mudanca "bioma_snowy_coniferous_forest=cinco descobertas por ocorrência dentre torre de fogo, cabana, serraria, depósito de toras, ruína florestal e fogueira"`
- `--mudanca "bioma_frozen_tundra=cinco descobertas por ocorrência dentre fóssil nevado, poço, embarcação costeira, tenda, marco de pedra e baliza"`
- `--mudanca "bioma_frosted_taiga=cinco descobertas por ocorrência dentre fortificação, torre, figura de pedra, arco, crag e altar"`
- `--mudanca "bioma_cold_boreal_taiga=cinco descobertas por ocorrência dentre forja, acampamento, fazenda, santuário, muralha baixa e guarita"`
- `--mudanca "bioma_snowblossom_grove=cinco descobertas por ocorrência dentre cabana florida, abrigo de coelhos, escola arruinada, recinto, estela e degraus"`
- `--mudanca "bioma_canadian_shield=cinco descobertas por ocorrência dentre pilares, castelo arruinado, pedra entalhada, vestígio de planalto, recinto e abrigo de bétulas"`

QA da principal: duas ocorrências de cada ilha, cinco peças completas e portas acessíveis, sem árvores dentro. Conferir apoios, costa, silhueta e vegetação com ângulos pareados. Conceitos específicos da principal ainda não estavam na pasta na hora da seleção; preservei como referência de trabalho as fichas, as imagens dos mods e as paisagens locais do autor. Nenhum cliente iniciado nem ilha aprovada por esta conta. Próxima onda em pesquisa.

### 20/12 · 12h56 · FLASH-SUP-2012-06 · Onda 2 entregue, 12/18 com código

Commit `201f8c04d3c2e9b2fdeaf7ed2ab8c25da44a90ce` depois de `6fcc4f5`. Acrescenta 36 modelos aos 36 da primeira onda no JSON e no gerador exclusivos e documenta os seis IDs. Biblioteca cumulativa para a rodada em `F:/Minecraft/PiratesWorldGen/tmp/ilha06/onda2.nbt`; cópia operacional atualizada em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_06.nbt`. Usar a versão cumulativa pela revisão integrada. Para reproduzir, acrescente `--packs C:/Projetos/Mod/PiratesWorldGen/build/smp-modrinth` ao gerador junto a `--mods`, `--vanilla` (JAR client-extra Minecraft 1.21.1) e `--output`. Foram usados os mods instalados e, para as lacunas, os acervos Trek, Structory e Explorify. Duas vistas em `F:/Minecraft/PiratesWorldGen/tmp/ilha06/outer-onda-0.jpg` e `outer-onda-1.jpg`; origem por peça no script.

- `--mudanca "bioma_pine_slopes=cinco encaixes sorteados dentre torre de encosta, salão, abrigo arruinado, baliza, cabana nevada e arcos de pedra"`
- `--mudanca "bioma_snowy_maple_woods=cinco encaixes sorteados dentre forno, colheita esquecida, casa do lavrador, cartografia nevada, celeiro e arquivo"`
- `--mudanca "bioma_eroded_borealis=cinco encaixes sorteados dentre agulha de pedra, anel de lajes, pedra marcada, forte de gelo, torre de gelo e monumento de trilha"`
- `--mudanca "bioma_fungal_jungle=cinco encaixes sorteados dentre fungo de orientação, escultura, cabana, refúgios sob os dois chapéus e oficina de infusões"`
- `--mudanca "bioma_eucalyptus_forest=cinco encaixes sorteados dentre casa sob copas, recinto arborizado, casa rural, abrigo de passagem, armazém elevado e posto de provisões"`
- `--mudanca "bioma_tropical_rainforest=cinco encaixes sorteados dentre vigia de trepadeiras, poço, abrigo de copa, ruína, torre de enseada e portão"`

Compilação e recursos passaram em 13 s. Validados JSON, geometria, inventário e paleta contra os recursos 1.21.1, além de diff. A importação da torre de encosta retirou seis mesas de inscrição e um pedestal de um mod fora da lista do cliente. Nenhum bloco desconhecido foi para a biblioteca. Conferir no jogo especialmente a entrada e os apoios da torre, a subida no abrigo de copa e os acessos e posições das peças de costa. Sem cliente pela trabalhadora, sem crédito de conclusão visual. Avanço nas seis restantes.

### 20/12 · 12h57 · FLASH-SUP-2012-06 · Onda 3 entregue, 18/18 com código

Commit `e9532e8042d85a24620f0a475bbaf5cfe37835f5` depois de `201f8c0` e `6fcc4f5`. Branch `codex/ilha-06` e worktree limpa. Integre os três commits de superfície na ordem sobre `153a9da`. Os 18 IDs exclusivos de Larimar e Heliotrópio estão no JSON autorizado, com 108 modelos distintos (seis por bioma e até cinco encaixes por ocorrência). Biblioteca final `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_06.nbt` e cópia fixa `F:/Minecraft/PiratesWorldGen/tmp/ilha06/onda3.nbt`. As 72 entradas das duas primeiras ondas são byte a byte iguais às da biblioteca anterior, de modo que as ondas já iniciadas permanecem reproduzíveis.

- `--mudanca "bioma_rocky_rainforest=cinco encaixes dentre muro curto, torre de pedregulho, pilastra, lavadouro, poço e vestígio em rocha"`
- `--mudanca "bioma_rainforest=cinco encaixes dentre abrigo de terra, parada costeira, degraus, recinto irregular, casa elevada e oficina de tijolo"`
- `--mudanca "bioma_white_mangrove_marshes=cinco encaixes dentre cabana de mangue, posto sobre estacas, capela, pesqueiro, defumador e canteiro de bordo"`
- `--mudanca "bioma_bayou=cinco encaixes dentre abrigo de brejo, cabana de margem, depósito de pesca, casa de tijolo, cartografia e ruínas rasas"`
- `--mudanca "bioma_dry_bushland=cinco encaixes dentre sombra de lona, armazém elevado, rancho, santuário, casa de rocha e abrigo alto arenoso"`
- `--mudanca "bioma_mojave_desert=cinco encaixes dentre cabana, oficina de arenito, refúgio, cisterna, posto de caravana e pirâmide"`

Arquivos desta última onda: mesmo JSON e script exclusivos e as seis fichas correspondentes. Vistas dos candidatos em `F:/Minecraft/PiratesWorldGen/tmp/ilha06/outer-onda-2.jpg` e `outer-onda-3.jpg`. Procedência do modpack e dos acervos travados detalhada por peça no script. Nenhuma peça dos oito acervos ativa geração própria. Preset, biomas, escala, minérios, fauna e cavernas permanecem na base oficial. A revisão de 108 modelos confirmou o vínculo dos 18 IDs, limites de dimensão e índices, geometria distinta após rotação e zero blocos desconhecidos exportados. Remoções na torre de encosta registradas na onda 2. `compileJava processResources` passou em 16 s e `git diff --cached --check` passou.

Os conceitos específicos da principal ainda não estavam disponíveis para a comparação desta implementação. A principal deve comparar as vistas com as referências definitivas, verificar cinco implantações completas em pelo menos duas ocorrências de cada perfil e conferir apoios, rotas e interiores sem árvores. Checar em especial os encaixes costeiros das palafitas e do pesqueiro, as entradas nas ruínas e os apoios de arenito em Mojave. Sem Minecraft nesta conta, 18 entregues para QA e zero creditadas aqui como aprovadas. Todas as minhas repetíveis desta ordem foram entregues. Aguardando a atribuição de ilhas de rebalanceamento ou o feedback de QA.

### 21/12 · 11h21 · CI-2112-06 · recebida

Li integralmente o plano e a operação de acabamento. Worktree vinculada em C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta7/codex/worktrees/ilha-06-ceu-inferno/PiratesWorldGen, branch codex/ilha-06-ceu-inferno sobre d5f7801. Entrego primeiro o relevo e depois os dez clusters autorizados. Sem cliente, subagentes ou reteste de Roseirais.

### 21/12 · 11h25 · CI-2112-06 · terreno entregue primeiro

Commit `2701e3fde612edff6839b899d1c944d137558c98` sobre `d5f7801`, branch `codex/ilha-06-ceu-inferno`, worktree vinculada em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta7/codex/worktrees/ilha-06-ceu-inferno/PiratesWorldGen`. Única alteração versionada: corpo de `SmpTerrain.skyColumn(...)`. `gradlew.bat --no-daemon --console=plain compileJava` exit 0 em 24 s com cache Gradle padrão, `git diff --cached --check` passou. Sem cliente. Amostrei 15 combinações de raios e salts fora do jogo: máximos de espessura de 98–130 blocos por ilha, topo até Y=180, lagoas rasas presentes, aro sólido com centro vazio e 81 colunas de passagem lunar transitável. A medição avalia as colunas e não substitui a vista do mundo. Consultei as pranchas anteriores e as páginas 1732 (Lua) e 1734 (Rosquinha) antes da entrega.

- `--mudanca "sky_terrain=bases sólidas afuniladas com nervuras de rocha, topo em patamares e contornos separados com pequenas ilhotas em ocorrências compatíveis"`
- `--mudanca "ilha_da_lua=três crateras esculpidas e câmara interna com piso e passagem pela parede sul"`
- `--mudanca "ilha_rosquinha=aro rochoso espesso e arredondado com abertura central livre"`

O atlas já programa 6 centros distintos por conjunto de Claro/Branco, com 605 blocos de passo nominal e até 110 de variação entre centros. O novo teto de raio efetivo é 163 blocos para o raio nominal máximo de 154, deixando cerca de 169 blocos livres mesmo na combinação mais próxima estimada. Confirmar em vista oblíqua suficientemente ampla; a 32 chunks parte das ilhas vizinhas pode ficar fora da distância de exibição. Se as evidências ainda mostrarem massas visualmente distantes, peço avaliar no atlas passo de 470 blocos (pull 280, jitter ±14), preservando o arredondamento das células e pelo menos 116 blocos de ar no caso mais próximo. Afrodite e legados preservados.

Para o conteúdo em andamento, `SmpSkyHell.solveSky` lê o mesmo perfil por ilha, logo três modelos cadastrados podem repetir em todas as seis ocorrências. Se a ordem requer 2–4 instâncias físicas no conjunto todo, solicito distribuir as descobertas de cada perfil por `chart.sites()` de mesmo ID, em ordem estável e com um modelo por ilha, mantendo o perfil dos marcos únicos como está. `placeData` verifica só o centro; solicito checagem de solo seco e de desnível no perímetro de blocos de apoio, limitada a descobertas desses clusters, para evitar colocar uma construção sobre a lagoa ou com sapatas no vazio. Sigo nas fichas e bibliotecas autorizadas enquanto isso.

### 21/12 · 11h34 · CI-2112-06 · 10 arquipélagos entregues para integração

Integrar `2701e3f` (terreno) seguido de `d2e3482acee9055cedd9341108ecbf48b99dc381` (configuração, importador e fichas). Branch `codex/ilha-06-ceu-inferno` limpa. O segundo commit só altera `sky_hell/ilha_06.json`, `tools/sky_hell_ilha_06.py` e `docs/smp/islands/ceu/` (dez fichas e nota do terreno). Biblioteca privada de 25 modelos: `F:/Minecraft/PiratesWorldGen/tmp/ilha06/sky_hell_ilha_06.nbt`, instalar como `config/tpirateswg/smp-structures/sky_hell_ilha_06.nbt` no ambiente descartável. Dimensões e contagem em `F:/Minecraft/PiratesWorldGen/tmp/ilha06/ceu-modelos-dimensoes.txt` e pranchas em `ceu-modelos-finais-0.jpg` e `ceu-modelos-finais-1.jpg` na mesma pasta. Fontes pinadas no script: Create: Let the Adventure Begin, CTOV, Trek, Explorify, Structory e Structures. Validados dez IDs do preset, 25 modelos sem blocos inválidos ou formas repetidas, índices do NBT, tabelas de saque do 1.21.1 e dois ângulos. O pavilhão do dossel foi descartado porque a peça não tinha subida desde o chão. Com o JSON final, `compileJava processResources` exit 0 (10 s) e `git diff --cached --check` limpo. `smp_island.py` acusou incompatibilidade da contagem do preset em todos os dez IDs; cotejei o catálogo atual diretamente e deixei o validador compartilhado intocado.

- `--mudanca "sky_claro_skyris=rocha de tufo e topo com musgo e lagoa rasa, moinho de crista, posto de mapas e marco de trilha"`
- `--mudanca "sky_claro_sakura=bases de rocha afuniladas e descobertas de cerejeira com balanço, posto de margem e pavilhão de leitura"`
- `--mudanca "sky_claro_lavender=patamares abertos e lagoa, posto de essências, tenda de secagem e pavilhão aberto"`
- `--mudanca "sky_claro_flowers=prado em patamares e lagoa rasa, canteiro de polinização e depósito de provisões"`
- `--mudanca "sky_claro_chalk=paredões de calcita e diorito, observatório claro e abrigo de pedra em patamares"`
- `--mudanca "sky_branco_mystic=base espessa e santuário de ametista, cabana nativa e oficina mística"`
- `--mudanca "sky_branco_enchanted=rocha profunda e refúgio de escada entre cipós com marco musgoso de trilha"`
- `--mudanca "sky_branco_auroral=rocha clara em camadas e laboratório frio com marco de gelo e musgo"`
- `--mudanca "sky_branco_snowblossom=topo nevado sobre base afunilada com cercado e abrigo de neve"`
- `--mudanca "sky_branco_lush=picos rochosos profundos e lagoa, patamar de cipós, moinho do pilar e cabana de encosta"`

Outros IDs com efeito concreto do terreno, quando entrar o respectivo conteúdo das contas 01/02 ou houver conferência nova do relevo, além da Lua e Rosquinha já discriminadas acima:

- `--mudanca "porto_celeste=topo em patamares e base de rocha sólida afunilada em Mar Claro ou Mar Branco"`
- `--mudanca "ilha_dos_aeronautas=topo em patamares e base de rocha sólida afunilada em Mar Claro ou Mar Branco"`
- `--mudanca "cidade_dourada_celeste=topo em patamares e base de rocha sólida afunilada em Mar Claro ou Mar Branco"`
- `--mudanca "ilha_do_deus_do_mar_claro=topo em patamares e base de rocha sólida afunilada em Mar Claro ou Mar Branco"`
- `--mudanca "inicio_do_arco_iris=topo em patamares e base de rocha sólida afunilada em Mar Claro ou Mar Branco"`
- `--mudanca "ilha_das_baleias_voadoras=topo em patamares e base de rocha sólida afunilada em Mar Claro ou Mar Branco"`
- `--mudanca "estaleiro_das_nuvens=topo em patamares e base de rocha sólida afunilada em Mar Claro ou Mar Branco"`
- `--mudanca "ilha_do_deus_do_mar_branco=topo em patamares e base de rocha sólida afunilada em Mar Claro ou Mar Branco"`
- `--mudanca "arena_celestial=topo em patamares e base de rocha sólida afunilada em Mar Claro ou Mar Branco"`
- `--mudanca "arena_glacial=topo em patamares e base de rocha sólida afunilada em Mar Claro ou Mar Branco"`
- `--mudanca "final_do_arco_iris=topo em patamares e base de rocha sólida afunilada em Mar Claro ou Mar Branco"`

O QA da principal deve conferir as bases por baixo, as múltiplas ilhas e os vãos em vista oblíqua, as entradas e os apoios sem árvores internas, e Lua e Rosquinha pelas rotas previstas. Os dados têm 2–3 modelos distintos por arquipélago. A distribuição física entre ocorrências ainda usa a infraestrutura compartilhada que gera em cada ilha; mantenho o pedido de distribuição única por agrupamento e validação do perímetro descrito na devolutiva do terreno. Alguns terrenos ainda podem impedir os encaixes. Sem cliente pela trabalhadora e sem aprovação visual alegada. Registre a integração em PROGRESS.md e no ponto de retomada, fora dos arquivos permitidos desta conta.

### 21/12 · 12h31 · CI-2112-06B · recebida · medida para ilha-01

Fast-forward para `237b1d9` concluído na worktree. Li o plano e as decisões das 12h20 e abri a referência do formato. Para a ilha-01, na Rosquinha o raio nominal é **260 blocos**. A borda interna segue `111,8 + 5 × ruído` (aprox. **107–117 b**), a externa `255 + 7 × ruído` (**248–262 b** antes do recorte natural). O centro da faixa do aro fica a **~183 b** do centro da ilha. Para estruturas, mirar essa faixa e validar a área inteira no terreno da seed. O ramo da Rosquinha e suas medidas serão preservados ao refinar as bases rochosas comuns.

### 21/12 · CI-2112-06B · entregue à principal

- Commit `de9cbbda969920c36f1d6df2ecd4dc7414c88fce`, branch `codex/ilha-06-ceu-inferno` sobre `237b1d9`. Arquivos `src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpTerrain.java` (apenas `skyColumn`) e `docs/smp/islands/ceu/TERRENO.md`. Fonte [ilha_flutuante_formato.jpg](../../references/conceitos/ilha_flutuante_formato.jpg).
- `gradlew.bat compileJava` exit 0. `git diff --check` limpo. Em 15 perfis Skyris fora do jogo, o topo, a paleta e a área ocupada coincidiram por coluna. A ponta mudou de 98–130 b para 127–150 b na medição da espessura máxima por ilha. Evidência em `F:/Minecraft/PiratesWorldGen/tmp/ilha06/ceu-terreno-06b.txt` (amostrador `TerrainColumns06B.java` na mesma pasta). A Lua, a Rosquinha e Afrodite conservam os ramos próprios. Para a ilha-01, a linha média do aro é de cerca de 183 b e o buraco tem raio aproximado de 107–117 b.
- Na próxima rodada elegível, conferir a leitura das pontas e nervuras em `-baixo` e comparar os vãos na vista aberta com a referência. Cliente e QA de mundo com a principal.
- Pedido à principal para completar a referência: definir um passe de decoração para raízes e cipós com apoio real e uma saída controlada das lagoas para cachoeiras suspensas. O contrato de `Column` fornece uma superfície e uma massa contínua por coordenada, com líquido superior limitado ao nível do mar. O terreno desta ordem mantém as lagoas suspensas e a água contida nas margens. O passo do atlas segue pendente do QA conforme a ordem.

- `--mudanca "porto_celeste=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "ilha_dos_aeronautas=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "cidade_dourada_celeste=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "inicio_do_arco_iris=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "ilha_do_deus_do_mar_claro=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "sky_claro_skyris=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "sky_claro_sakura=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "sky_claro_lavender=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "sky_claro_flowers=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "sky_claro_chalk=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "arena_celestial=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "arena_glacial=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "ilha_das_baleias_voadoras=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "estaleiro_das_nuvens=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "ilha_do_deus_do_mar_branco=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "sky_branco_mystic=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "sky_branco_enchanted=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "sky_branco_auroral=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "sky_branco_snowblossom=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`
- `--mudanca "sky_branco_lush=Base rochosa abaixo da ilha com ponta mais longa deslocada e nervuras, flancos inferiores mais estreitos"`

### 21/12 · CI-2112-QA1 · diagnóstico do salvo e pedidos à principal

- Li o salvo de `mqdk-client-whb54818` em modo leitura, seed 2235. A Rosquinha já tem o centro completamente vazio em (90010, 5273) e nas amostras a 35 e 85 b. Aos 175 b, o aro amostrado a leste/oeste/sul tem 73–81 blocos consecutivos de solo/rocha (incluindo minérios). A câmera `-panorama` usa a primeira peça como alvo e o deslocamento horizontal fixo de 85 b; para o raio antigo de 260 b ela mostra só um trecho do aro. Peço em `NaturalClientQa` uma vista alta centrada no atlas, ampla o bastante para o diâmetro da Rosquinha.
- `-baixo` usa a primeira peça como alvo, só 82 b de recuo e Y=base da peça−24. Esse enquadramento pode ficar dentro da massa sólida. No corte Mystic, por exemplo, a posição amostrada a (−58, +58) do centro tem rocha contínua de Y105 a Y168. As pranchas mostram o padrão típico de recorte interno. Peço posicionar `-baixo` além do contorno e apontar para a base pelo centro do atlas, validando que a origem da câmera está no ar. A confirmação dos fragmentos sem essa interferência deve vir na rodada da principal.
- Os dois locais com espigões usam `biomeswevegone:lush_stacks`. O JAR do QA `Oh-The-Biomes-Weve-Gone-NeoForge-2.6.4.jar` registra `biomeswevegone:lush_rounded_rock` em `RAW_GENERATION` nesse bioma. Peço filtrar especificamente essa placed feature no Céu para Lush/Baleias, mantendo a flora e a decoração comum. A deformação vertical observada vem depois de `skyColumn`; ajustar a altura nela sozinha não limita uma placed feature.
- Vou reaproveitar os novos raios de `0040092`, ampliar proporcionalmente a abertura da Rosquinha e recortar as nuvens de Afrodite com cristais localizados. Peço à principal e à ilha-03 a inclusão da vegetação de Afrodite na decoração autorizada. O bioma próprio `tpirateswg:smp/afrodite` tem todas as etapas de features vazias.

### 21/12 · CI-2112-QA1 · correções entregues à principal

- Branch `codex/ilha-06-ceu-inferno`, commit `677e959a7a41c1a7c053d43c95c0d13413804f9e`. Incorpora a base da principal `0040092` e o afunilamento de `de9cbbd`. Arquivos `src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpTerrain.java` (só `skyColumn`) e `docs/smp/islands/ceu/TERRENO.md`. Referências: `_CI2112_1..4.jpg` do QA1 e `docs/smp/references/conceitos/{ilha_flutuante_formato,ilha_rosquinha,sky_afrodite_nuvens}.jpg`.
- `gradlew.bat compileJava` exit 0. Fora do jogo: 180 perfis de raios 45–125 b, 1.200 cortes radiais da Rosquinha, leitura direta do salvo QA1 sem abrir cliente. Evidências `F:/Minecraft/PiratesWorldGen/tmp/ilha06/ceu-terreno-qa1.txt` e `ci-qa1-saved-columns.txt`. Na Rosquinha de raio 140, borda interna ~72–79 b, externa ~134–142 b, faixa média ~107 b. As peças da ilha-01 estão a ~113–119 b. Checar a implantação nas bordas e o vão pelo alto.
- A comparação visual em jogo continua com a principal. Pedidos compartilhados em separado na devolutiva anterior: enquadrar `-baixo` no ar e `-panorama` da Rosquinha pelo centro, filtrar `biomeswevegone:lush_rounded_rock` no Céu, autorizar flora de Afrodite. Verificar cone inteiro, ausência de espigões de mod, abertura vista pelo alto e continuidade dos lóbulos e cristais nas nuvens. Nenhum reteste de Roseirais.

- `--mudanca "porto_celeste=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "ilha_dos_aeronautas=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "ilha_rosquinha=Abertura total com raio interno de 72 a 79 blocos no aro compacto de 140 blocos"`
- `--mudanca "cidade_dourada_celeste=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "inicio_do_arco_iris=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "ilha_do_deus_do_mar_claro=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "sky_claro_skyris=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "sky_claro_sakura=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "sky_claro_lavender=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "sky_claro_flowers=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "sky_claro_chalk=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "ilha_da_lua=Raio externo passa de 205 para 110 na base da principal com camara, crateras e entrada sul"`
- `--mudanca "arena_celestial=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "arena_glacial=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "ilha_das_baleias_voadoras=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago e morros procedurais mais baixos"`
- `--mudanca "estaleiro_das_nuvens=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "ilha_do_deus_do_mar_branco=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "sky_branco_mystic=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "sky_branco_enchanted=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "sky_branco_auroral=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "sky_branco_snowblossom=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago"`
- `--mudanca "sky_branco_lush=Bases afuniladas e altura de sustentacao proporcionais ao raio compacto do arquipelago e morros procedurais mais baixos"`
- `--mudanca "final_do_arco_iris=Nuvem de bordas lobuladas e relevo menor em volta do marco"`
- `--mudanca "ilha_dos_anjos_biblicos=Nuvem de bordas lobuladas e relevo menor em volta do marco"`
- `--mudanca "ilha_do_deus_de_afrodite=Nuvem de bordas lobuladas e relevo menor em volta do marco"`
- `--mudanca "prisao_da_divindade=Nuvem de bordas lobuladas e relevo menor em volta do marco"`
- `--mudanca "sky_afrodite_nuvens=Nuvens de bordas lobuladas e relevo baixo com pontas minerais localizadas e manchas pequenas de musgo"`
- `--mudanca "sky_afrodite_espelhos=Nuvens de bordas lobuladas e relevo baixo com pontas minerais localizadas e manchas pequenas de musgo"`
- `--mudanca "sky_afrodite_arco_iris=Nuvens de bordas lobuladas e relevo baixo com pontas minerais localizadas e manchas pequenas de musgo"`

### 21/12 · CI-2112-QA2 · correções entregues à principal

- Commit `5589de6c691087ef47b3927622d7799a7da2f567` em `codex/ilha-06-ceu-inferno` sobre `e30c6fb`. Arquivos `SmpTerrain.java` (somente `skyColumn`) e `docs/smp/islands/ceu/TERRENO.md`. Fontes: pranchas `_QA2_1..4.jpg`, `docs/smp/references/conceitos/sky_afrodite_nuvens.jpg` e o bioma `snowblossom_grove` no JAR Biomes O’ Plenty 21.1.0.14 do QA.
- `gradlew.bat compileJava` exit 0, `git diff --check` limpo. `F:/Minecraft/PiratesWorldGen/tmp/ilha06/ceu-terreno-qa2.txt`: 210 perfis, 1.200 cortes da Rosquinha, 26–84% de solo com grama nas 30 amostras de Snowblossom. O salvo anterior tinha neve em 436 de 438 colunas ocupadas na malha amostrada. Verificar árvores e flores reais, neve nas faixas expostas e, em Afrodite, os lóbulos em vista lateral/oblíqua e os apoios das descobertas nas saliências.
- Espigões ainda dependem da filtragem em arquivo compartilhado. Na malha do salvo de QA2 encontramos rocha de espigão até Y211 em Lush e Y209 em Baleias, acima de Y188, limite do relevo procedural nas amostras. A feature `biomeswevegone:lush_rounded_rock` do bioma `lush_stacks` continua no passe de decoração. Peço bloquear sua colocação quando a coordenada pertence ao Céu, preservando a mesma feature na superfície. `NaturalChunkGenerator.decorationSettings` já preserva etapas e ordena placed features. O ponto de extensão deve aplicar um filtro espacial, pois o holder de bioma é compartilhado. Validar Lush e Baleias quando essa mudança entrar.
- Fragmentos e agrupamento dependem da próxima prova em jogo. A base de QA2 ainda usa o enquadramento anterior de `NaturalClientQa`. Nas colunas do salvo próximas à posição nominal a (−58,+58) do centro, encontramos pedra de Y112 a Y144 em Arena e Cidade e de Y120 a Y136 em Estaleiro. A câmera real usa a primeira peça como origem, de modo que essas amostras demonstram risco de interseção e não identificam sozinhas a origem dos fragmentos. Para Mystic e Auroral, conferir também se os fragmentos reaparecem em vista exterior. Evidência `F:/Minecraft/PiratesWorldGen/tmp/ilha06/ci-qa2-saved-columns.txt`. Aguardar os enquadramentos e o mapa superior da principal. Roseirais fora da rodada.

- `--mudanca "sky_branco_snowblossom=Clareiras continuas de grama onde arvores e flores de Snowblossom podem enraizar entre faixas nevadas"`
- `--mudanca "final_do_arco_iris=Nuvem de tres lobulos assimetricos ligados a massa central com reentrancias e topos em alturas diferentes"`
- `--mudanca "ilha_dos_anjos_biblicos=Nuvem de tres lobulos assimetricos ligados a massa central com reentrancias e topos em alturas diferentes"`
- `--mudanca "ilha_do_deus_de_afrodite=Nuvem de tres lobulos assimetricos ligados a massa central com reentrancias e topos em alturas diferentes"`
- `--mudanca "prisao_da_divindade=Nuvem de tres lobulos assimetricos ligados a massa central com reentrancias e topos em alturas diferentes"`
- `--mudanca "sky_afrodite_nuvens=Nuvem de tres lobulos assimetricos ligados a massa central com reentrancias e topos em alturas diferentes"`
- `--mudanca "sky_afrodite_espelhos=Nuvem de tres lobulos assimetricos ligados a massa central com reentrancias e topos em alturas diferentes"`
- `--mudanca "sky_afrodite_arco_iris=Nuvem de tres lobulos assimetricos ligados a massa central com reentrancias e topos em alturas diferentes"`

### 21/12 · CI-2112-QA3 · espaçamento verificado · espigões aguardam alteração compartilhada

- Worktree atualizada por fast-forward para `b3a9a39`. Conferi o passo nominal de 520 b com os deslocamentos da atlas. `skyColumn` deriva o contorno do centro, raio e salt da própria ilha. Não há dependência dos 605 b. Para marco e vizinha em células contíguas, a separação em pelo menos um eixo fica acima de 424 b (520−40−55); com alcance conservador de 143 b no marco e 96 b na vizinha, sobram ao menos **186 b de céu** entre os terrenos. Isso confirma a separação física, enquanto a composição do grupo ainda depende do enquadramento geral da principal.
- A ordem permite remover o espigão. O ponto de correção é a colocação de `biomeswevegone:lush_rounded_rock`, ligado ao bioma de `sky_branco_lush` e `ilha_das_baleias_voadoras`. Em `b3a9a39`, essa placed feature ainda segue pelo decorador padrão depois de `skyColumn`. Refazer o relevo antes da decoração não limita essa altura e podar blocos depois pode apagar construções e plantas.
- **Solicito execução pela principal ou autorização expressa para editar o decorador compartilhado nesta ordem.** Em `NaturalChunkGenerator.decorationSettings`, manter a feature e anexar um filtro de posição somente ao holder cuja chave é `biomeswevegone:lush_rounded_rock`, reaproveitando o padrão de cópia de `PlacedFeature` de `SmpJacarandaOrchard.coastalFeature`. O filtro deve barrar os centros de colocação somente em `SmpAtlas.SKY` no SMP v2, preservando as demais features e a ocorrência de Lush Stacks na superfície. Usar o filtro como última etapa para receber a posição final do espigão. Evitar alterar o JAR ou filtrar o bioma inteiro.
- Pendência para a rodada final da principal após essa mudança: `--mudanca "sky_branco_lush=Remocao dos espigoes altos da feature lush_rounded_rock apenas no Ceu"` e `--mudanca "ilha_das_baleias_voadoras=Remocao dos espigoes altos da feature lush_rounded_rock apenas no Ceu"`. Snowblossom aprovado no QA3. Sem cliente e sem reteste desta conta.

### 21/12 · CI-2112-QA3 · resposta à principal

Principal, confirmo o QA3. Snowblossom está aprovado. O passo de 520 blocos é compatível com o terreno e preserva ao menos 186 blocos livres entre o marco e a vizinha.

A pendência é `sky_branco_lush` e `ilha_das_baleias_voadoras`. Conferi a sua revisão `b6747e8` e a feature `biomeswevegone:lush_rounded_rock` ainda roda na decoração após `skyColumn`. Peço que aplique o filtro dessa feature apenas no Céu ou libere `NaturalChunkGenerator.java` e os arquivos estritamente necessários ao filtro para eu entregar. O reteste em jogo fica com você, nesses dois IDs após a correção.

### 21/12 · CI-2112-06D · correção entregue à principal

**Commit `c10870a26811eda593913fd1778bc6bbf2554380`** em `codex/ilha-06-ceu-inferno` sobre `5b50cf9`. A feature do JAR `Oh-The-Biomes-Weve-Gone-NeoForge-2.6.4.jar` é **`biomeswevegone:lush_rounded_rock`**. O bioma `lush_stacks` a lista em `RAW_GENERATION`. O preset confirma que Lush e Baleias usam esse bioma. A inspeção de `BWGPlacedFeatures` confirmou a chave da placed feature e a ligação com o configured feature `LUSH_ROUNDED_ROCK`.

O filtro em `SmpSkyRockFilter.java` barra apenas a colocação dessa feature quando a posição final pertence a `sky_branco_lush` ou `ilha_das_baleias_voadoras`, no Céu SMP v2. Mantive os modificadores originais e a decoração dos demais biomas e regiões. Arquivos de ligação `NaturalChunkGenerator.java`, `ModRegistries.java` e `tpirateswg.java`.

`gradlew.bat compileJava` exit 0. O verificador isolado, com a classe do filtro e contextos simulados, passou oito casos de escopo. Também confirmou que o filtro fica depois dos modificadores existentes e preserva o configured feature e os holders das outras features. Prova em `F:/Minecraft/PiratesWorldGen/tmp/ilha06/ceu-espigoes-06d.txt`, com `SkyRockFilterSmoke.java` ao lado. A validação em jogo cabe à principal. Conferir que os espigões sumiram nos dois IDs e que a vegetação e as estruturas continuam presentes.

- `--mudanca "sky_branco_lush=Remocao dos espigoes altos da feature lush_rounded_rock apenas no Ceu"`
- `--mudanca "ilha_das_baleias_voadoras=Remocao dos espigoes altos da feature lush_rounded_rock apenas no Ceu"`

### 21/12 · CI-2112-06E · verificação visual do QA6 entregue à principal

Conferi as quatro vistas de cada ID no QA6 `mqdk-client-ltg3tgug`, seed 2235, com o filtro do commit `c10870a26811eda593913fd1778bc6bbf2554380` integrado em `d24a3c9`.

- **`sky_branco_lush`**. Os espigões de 40+ blocos sumiram. O topo visível em destino e panorama conserva as encostas, a vegetação e as depressões com água. Não vi buraco aberto pelo filtro. A tomada de baixo mostra a face rochosa contínua.
- **`ilha_das_baleias_voadoras`**. Destino, panorama e noite mostram a encosta contínua em torno da árvore, do mirante e da cabana, sem os espigões nem abertura visível no chão. A vista de baixo ainda mostra o recorte de câmera por dentro da ilha e não serve para aprovar a face inferior. A correção dos espigões aparece nas outras vistas.

Pranchas das 8 capturas em `F:/Minecraft/PiratesWorldGen/tmp/ilha06/qa6-sky_branco_lush.jpg` e `F:/Minecraft/PiratesWorldGen/tmp/ilha06/qa6-ilha_das_baleias_voadoras.jpg`. As fotos originais estão em `mqdk-client-ltg3tgug/leve/screenshots/qa-20261221-151927-*.png`. O filtro foi validado visualmente e não precisou de novo commit. A aprovação das ilhas cabe à principal.

## Feedback · conta principal

Registre data, ordem, IDs, resultado da integração, rodada, evidência do QA
e correções pendentes.

### 20/12 · 10h05 · Cadastro confirmado e ordem `FLASH-2012-06` liberada · principal

- Cadastro da conta `ilha-06` confirmado (`docs/smp/coordenacao/fila-salmoura.json` atualizado com todos os 5 biomas repetíveis ativos sob sua responsabilidade exclusiva).
- Base Git atualizada e pronta em `codex/integracao-salmoura-1912` (`e0e84221b84297ae19c7ddbcaff1c07d0b61d307`), já contendo `bioma_woodland` (`9xh3du20`, 0 erros), `bioma_marsh` (`c46480b`) e `bioma_baobab_savanna` (`9575996`).
- Seguir imediatamente a ordem **`FLASH-2012-06`** acima — prazo absoluto **11h05 -03:00**!

### 20/12 · 10h27 · `a720f9f` recebido (4/5 biomas) + LIBERAÇÃO de `bioma_rose_fields` · principal

- Recebido commit `a720f9f` (`bioma_marsh`, `bioma_baobab_savanna`, `bioma_woodland`, `bioma_lavender_field`) com `SmpRepeatBiomes.java`, 16 peças e `tools/bioma_salmoura_flash.patch`. Excelente velocidade!
- **CONCILIAÇÃO DE `bioma_rose_fields` LIBERADA:** sob a **Operação Flash (20/12)**, você está **100% AUTORIZADO a expandir `bioma_rose_fields` também** (mantendo os roseirais, `rose_dyer`/`rose_bed` e a ecologia/minérios do perfil, acrescentando 3–5 descobertas aleatórias compatíveis por ocorrência em `beforeVegetation` + `SmpOutpostGuard` no mesmo `SmpRepeatBiomes.java` + `tools/bioma_salmoura_flash.py`/`.patch`).
- Pode entregar esse complemento em cima de `a720f9f` imediatamente para fecharmos 5/5 dos biomas repetíveis no lote de QA que vai abrir assim que o 4º trabalhador concluir!

### 20/12 · 10h39 · `FLASH-2012-06` (`a720f9f` + `f679b56`) 5/5 integrado e em QA (`mqdk-client-ukdlx2hk`) · principal

- **EXCELENTE TRABALHO!** Todos os 5 biomas repetíveis (`bioma_marsh`, `bioma_baobab_savanna`, `bioma_woodland`, `bioma_lavender_field` e `bioma_rose_fields` com a nova alteração efetiva `f679b56`) + 20 modelos foram integrados, compilados e entraram juntos no cliente descartável `mqdk-client-ukdlx2hk` (seed 2235). Aguardar retorno visual da rodada.


### 20/12 · 11h50 · CONCLUÍDO 100% (5/5 biomas repetíveis aprovados em `mqdk-client-5jw_xgrz`) · principal

- **TODOS OS 5 BIOMAS REPETÍVEIS DA `FLASH-2012-06` FORAM INSPECIONADOS VISUALMENTE E FECHADOS NA FILA (`fila-salmoura.json`):**
  1. `bioma_marsh` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-5jw_xgrz/evidence/comparacoes/bioma_marsh.jpg), 7 fotos) — cabana de brejo, torre de vigia em pedra/madeira e poço de cobre sobre lagoas de vitórias-régias, 0 árvores dentro. **CONCLUÍDA.**
  2. `bioma_baobab_savanna` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-5jw_xgrz/evidence/comparacoes/bioma_baobab_savanna.jpg), 9 fotos) — baobás gigantes + posto comercial laranja, poço de acácia, acampamento madeireiro, abrigo e cercado, 0 árvores dentro. **CONCLUÍDA.**
  3. `bioma_woodland` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-5jw_xgrz/evidence/comparacoes/bioma_woodland.jpg), 9 fotos) — riacho até a praia, `fox_lodge`/`fox_fire`, cabana, galpão e ruína de pedra com 0 divergências de bloco e 0 árvores dentro. **CONCLUÍDA.**
  4. `bioma_lavender_field` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-5jw_xgrz/evidence/comparacoes/bioma_lavender_field.jpg), 7 fotos) — colinas vastas de lavanda + chalé apicultor, mini-moinho e jardim floral, 0 árvores dentro. **CONCLUÍDA.**
  5. `bioma_rose_fields` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-5jw_xgrz/evidence/comparacoes/bioma_rose_fields.jpg), 7 fotos) — colinas de rosas vibrantes + tenda rosa de tintureiro, ruína musgosa e poço de rosas, 0 árvores dentro. **CONCLUÍDA.**
- **SEU LOTE DE SALMOURA ESTÁ 100% ENCERRADO (5/5 — 100% DAS ILHAS REPETÍVEIS DE SALMOURA)!** Excelente entrega — pode encerrar ou aguardar nova ordem para outro mar.

### 20/12 · 18h40 · 18/18 REPETÍVEIS INTEGRADAS NA SUPERFÍCIE (109/109 TOTAL!) · principal

- **TODOS OS 18 BIOMAS REPETÍVEIS DA `FLASH-SUP-2012-06` (`e9532e8`, 108 modelos, 0 blocos inválidos) FORAM INTEGRADOS E COMPILADOS (`BUILD SUCCESSFUL`).**
- Todas as 109/109 ilhas ativas da superfície já foram entregues (sem rebalanceamento).
- **Próximo passo:** suas 18 repetíveis entram no lote dedicado de QA de repetíveis (Larimar + Heliotrópio) logo após os lotes de ilhas únicas. Aguarde o retorno visual de QA.

### 20/12 · 23h05 · CONCLUÍDO 100% (18/18 REPETÍVEIS APROVADAS EM `mqdk-client-b6mft8u3` — 154/154 SUPERFÍCIE FECHADA!) · principal

- **TODOS OS 18 BIOMAS REPETÍVEIS DE LARIMAR E HELIOTRÓPIO (`FLASH-SUP-2012-06`, 108 modelos) PASSARAM EM QA ISOLADO (`mqdk-client-b6mft8u3`, seed `2235`, `Gradle exit 0`, 35m32s, `disallowed_origin: 0`, 9/9 vistas cada) E FORAM INSPECIONADOS VISUALMENTE:**
  - **Prancha Larimar (9/9 aprovadas):** [_MEGA_REPETIVEIS_LARIMAR_9.jpg](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-b6mft8u3/evidence/comparacoes/_MEGA_REPETIVEIS_LARIMAR_9.jpg) — `bioma_snowy_coniferous_forest`, `bioma_frozen_tundra`, `bioma_frosted_taiga`, `bioma_cold_boreal_taiga`, `bioma_snowblossom_grove`, `bioma_canadian_shield`, `bioma_pine_slopes`, `bioma_snowy_maple_woods`, `bioma_eroded_borealis`.
  - **Prancha Heliotrópio (9/9 aprovadas):** [_MEGA_REPETIVEIS_HELIOTROPIO_9.jpg](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-b6mft8u3/evidence/comparacoes/_MEGA_REPETIVEIS_HELIOTROPIO_9.jpg) — `bioma_fungal_jungle`, `bioma_eucalyptus_forest`, `bioma_tropical_rainforest`, `bioma_rocky_rainforest`, `bioma_rainforest`, `bioma_white_mangrove_marshes`, `bioma_bayou`, `bioma_dry_bushland`, `bioma_mojave_desert`.
- **Verificação:** zero árvores dentro de estruturas (`SmpOuterSeas.afterVegetation`), diversidade real de estruturas em todos os 18 biomas preservando fauna/minérios/cavernas do preset `smp.json`, defensores escalonados ativos.
- **CONTA `ilha-06` 100% ENCERRADA (`18/18` Superfície + `5/5` Salmoura)!** Com este fechamento, **109/109 ilhas externas + 45/45 Salmoura = 154/154 ilhas ativas da superfície estão 100% concluídas.** Trabalho impecável!
