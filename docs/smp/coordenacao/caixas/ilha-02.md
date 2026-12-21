# ilha-02

## Ordens · conta principal

### 21/12 · 14h30 · Trabalho transferido

A ilha-02 ficou sem tokens. A pendência `ilha_da_lua` passou para a ilha-03 (ordem CI-2112-03C). Os outros seis IDs da ilha-02 estão aprovados no QA2/QA3: `arena_celestial`, `arena_glacial`, `estaleiro_das_nuvens`, `ilha_do_deus_do_mar_branco` e `final_do_arco_iris`. `ilha_das_baleias_voadoras` está aprovado na parte de peças; os espigões ficam com a ilha-06. Não retomar sem ordem nova da principal.

### 21/12 · 15h05 · CI-2112-QA3 · Feedback e prazo final

Rodada `mqdk-client-7isj2rbi` (base 0d? integração com f1f9d8b, d7f5f56, 26c9e5b, 5589de6). Pranchas: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-7isj2rbi/evidence/comparacoes/_QA3_1..2.jpg`. PRAZO DO AUTOR: tudo fechado até 16h40. Entregar a correção em até 30 min; depois disso roda o QA final.

- APROVADOS: **arena_glacial** (coroa de gelo restaurada) e **estaleiro_das_nuvens** (guindaste e casco).
- **ilha_das_baleias_voadoras**: baleias voando aprovadas; os espigões são do terreno (ilha-06).
- **ilha_da_lua** PARCIAL: de fora continua sem esfera. Se a casca for inviável em 30 min, ponha um anel de crateras e uma meia-cúpula de pedra clara visíveis do panorama.

### 21/12 · 14h20 · CI-2112-QA2 · Feedback do QA

Rodada `mqdk-client-6hjnppjo` (seed 2235, base e30c6fb). Pranchas: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-6hjnppjo/evidence/comparacoes/_QA2_1..4.jpg`.

- APROVADOS visualmente: **arena_celestial** (coliseu branco-ouro), **ilha_do_deus_do_mar_branco** (templo branco com auréola e torres), **final_do_arco_iris** (arco e baú).
- **estaleiro_das_nuvens** REPROVADO (regressão): destino e panorama só mostram árvores azuis e cogumelos, sem guindaste, casco ou oficina. Conferir se as peças do 1845251 caem dentro da ilha com o raio novo (95–125).
- **arena_glacial** REGRESSÃO: o QA1 estava aprovado; agora o destino é uma planície branca e a coroa de gelo ficou baixa nas bordas. Voltar ao modelo anterior ou reduzir a arena ao raio novo.
- **ilha_da_lua** PARCIAL: o interior do laboratório ficou bom; de fora não há esfera nem crateras, e o panorama não saiu. Esperado: casca lunar visível de fora.
- **ilha_das_baleias_voadoras** PARCIAL: a baleia aparece; os espigões cinza continuam (terreno lush, ilha-06).
Reteste: estaleiro, arena_glacial, lua e baleias.

### 21/12 · 13h30 · CI-2112-QA1 · Feedback do QA

Rodada `mqdk-client-whb54818` (seed 2235, base 237b1d9). Pranchas REF×captura: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-whb54818/evidence/comparacoes/_CI2112_1..4.jpg`.

- **ilha_da_lua** REPROVADO: bloco escuro achatado no chão. Esperado: esfera lunar craterada com interior iluminado (conceito `ilha_da_lua.jpg`); raio da ilha agora 110.
- **ilha_das_baleias_voadoras** REPROVADO: espigões cinza gigantes dominam (vêm do terreno/árvores do bioma lush, ver ilha-06); nenhuma baleia. Esperado: pelo menos uma baleia de blocos sobre a ilha + bosque baixo.
- **arena_celestial** REPROVADO: arena escura pequena num tapete de neve colorido. Esperado: coliseu branco-ouro de bandeiras ocupando quase toda a ilha.
- **ilha_do_deus_do_mar_branco** parcial: templo de colunas bom, mas terreno verde comum; falta mármore/raios/pilares de tempestade.
- **arena_glacial** APROVADO visualmente (coroa de gelo bate com o conceito). **estaleiro_das_nuvens** parcial: guindaste+casco ok, falta oficina e cais de tábuas na borda.
- **final_do_arco_iris** parcial: arco ok; ilha branca imensa — com o novo raio (95–125) deve ficar próximo; falta baú de ouro e árvore.
Reteste: os 6 IDs não aprovados depois do 1845251 + correções.

### 21/12 · 12h35 · ORDEM `CI-2112-02B` · integração feita, referências chegaram

> Integrado pela principal em `codex/principal-ceu-inferno` @ **`237b1d9`** (inclui `690010f`: Céu em grupos com o marco no centro). Leia o bloco **DECISÕES DO AUTOR · 21/12 · 12h20** no topo de [`CEU_INFERNO_ACABAMENTO.md`](../CEU_INFERNO_ACABAMENTO.md). Antes de continuar, `git merge 237b1d9` na sua branch. QA em jogo do lote já integrado começa agora na principal; o feedback por ID virá aqui.

- Integrado `e6e6126` (7 IDs). Imagens do autor: `ilha_da_lua.jpg`, `ilha_das_baleias_voadoras.jpg`, `estaleiro_das_nuvens.jpg`, `ilha_do_deus_do_mar_branco.jpg`, `arena_celestial.jpg`, `arena_glacial.jpg`, `final_do_arco_iris.jpg`. Ajuste cada marco a elas (arena com ponte de entrada e arquibancada fechada; arena de gelo cercada de espinhos; templo do trovão com escadas de nuvem e provação; baú do tesouro no pé do arco-íris).
- Atenção: `final_do_arco_iris` fica no mar **Afrodite** no preset; mantenha o perfil no seu JSON.
- Pináculos de pedra das baleias: o centro da ilha das baleias não recebe mais `sky_castle_tower` quando há perfil (o seu perfil já substitui o antigo); confirme na sua ficha que nenhuma peça sua recria pináculos.

**Situação:** em andamento.

### 21/12 · ORDEM `CI-2112-02` · Céu e Inferno — acabamento · Mar Branco · 7 marcos

> Substitui o informativo de 00h20. A implementação funcional de Céu/Inferno fica; o visual e o conteúdo estão abaixo do padrão Pequeninos/Campos de Trevo e serão refeitos por ID.

**Leia antes:** [`CEU_INFERNO_ACABAMENTO.md`](../CEU_INFERNO_ACABAMENTO.md) (diagnóstico, formato do JSON, regras) e [`CEU_INFERNO_PLANO.md`](../../CEU_INFERNO_PLANO.md) (invariantes).
- **Base:** `codex/principal-ceu-inferno` @ `d5f7801`. Branch nova `codex/ilha-02-ceu-inferno` a partir de `d5f7801`. Registre caminho da worktree e branch em Devolutivas.
- **Arquivos permitidos:** `src/main/resources/data/tpirateswg/sky_hell/ilha_02.json`, `tools/sky_hell_ilha_02.py` → `run/config/tpirateswg/smp-structures/sky_hell_ilha_02.nbt`, fichas em `docs/smp/islands/ceu/`. Qualquer outro arquivo → pedido em Devolutivas.
- **Evidência na entrega:** commit, `compileJava` exit 0 (cache Gradle padrão), lista de modelos do NBT com dimensões (`python -c` lendo o NBT), fontes e descartes por peça na ficha, uma linha `--mudanca "ID=..."` por ID.
- **Sem cliente Minecraft, sem subagentes.** QA e aprovação visual são da principal (próxima rodada com `--mod cataclysm --mod curios --mod lionfishapi --mod luminous_nether --mod blueprint --mod skyarena`).

| # | ID | Resultado observável exigido |
|---|---|---|
| 1 | `ilha_da_lua` | Lua **oca** com crateras e espaço interior (caderno: foto 1732 — tecnologia, alienígenas, minérios espaciais). Conteúdo interno: base/laboratório, salas, minérios. Coordene a casca/crateras com `ilha-06` (dona do terreno `lua`); você entrega estruturas internas e externas. |
| 2 | `ilha_das_baleias_voadoras` | Baleias voadoras protagonistas (manter `sky_whale_*` se forem a melhor fonte), ninho/santuário, mirante para observá-las. Remover os pináculos de pedra genéricos do centro (pedido de mudança em Devolutivas se depender de Java). |
| 3 | `estaleiro_das_nuvens` | Estaleiro aéreo funcional: doca seca suspensa, casco em construção, guindastes, oficina com interior. |
| 4 | `ilha_do_deus_do_mar_branco` | Templo branco **próprio**, sem reaproveitar `sky_god_gate`/`sky_castle_ruin`. Provação e segredo. |
| 5 | `arena_celestial` | `skyarena:sky_arena` continua o núcleo; acrescente arquibancada/acesso, chegada e descobertas em volta. |
| 6 | `arena_glacial` | `skyarena:ice_arena` continua o núcleo; idem, com identidade glacial. |
| 7 | `final_do_arco_iris` | Fim do arco-íris com tesouro, diferente do `inicio_do_arco_iris` (de `ilha-01`). |

Caderno: `python tools/smp_island.py <id>` e notas do Mar Branco em `docs/smp/islands/REFERENCIAS.md`.

> **Referências (21/12):** o autor vai enviar as imagens. Elas ficarão em `docs/smp/references/conceitos/<id>.jpg` (ex.: `porto_celeste.jpg`, `hell_cemiterio.jpg`). Enquanto não chegam, comece pela pesquisa de peças e pelas fichas; ao chegar a imagem do seu ID, ela passa a ser a referência obrigatória de silhueta, escala e composição.

**Situação:** atribuída · aguardando confirmação de leitura em Devolutivas.

### 21/12 · 00h20 · INFORMATIVO VIGENTE · Superfície 154/154 + Plano Céu, Inferno, Angel Pieces e Travessia (`99f12de`)

> **Leia [`docs/smp/CEU_INFERNO_PLANO.md`](../../CEU_INFERNO_PLANO.md) antes de qualquer nova tarefa.**
> Superfície (`154/154`, `7122fc3`) e **Inferno (5 anéis + Rio Reto de Lava sob `ilha_do_vulcao` + Burning Arena/Ignis exclusivo no Núcleo) + Céu (3 mares em `X = +96.000` com 13 clusters regionais agrupados por bioma + 16 marcos) + 4 Angel Pieces + Travessia** (`99f12de`, QA `kx0x0e9n`) já estão consolidados em `codex/integracao-salmoura-1912` e publicados no GitHub (`github` → `ToinPiratesWorldGen.git`). Sua entrega de Superfície está **100% encerrada**; aguarde nova ordem explícita da conta principal antes de abrir qualquer edição.

### 20/12 · 12h35 · ORDEM `FLASH-SUP-2012-02` · OPERAÇÃO FLASH SUPERFÍCIE (18 ilhas — Larimar, Heliotrópio e Polos)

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
     - `src/main/resources/data/tpirateswg/outer_seas/ilha_02.json`
     - `tools/outer_ilha_02.py` (gera `run/config/tpirateswg/smp-structures/outer_ilha_02.nbt`)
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
       "library": "outer_ilha_02",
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
   - **Entregue commits a cada 4–6 ilhas prontas** (validando JSON, rodando seu script `.py` para gerar `outer_ilha_02.nbt` em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_02.nbt` + conferindo zero blocos desconhecidos + `compileJava processResources`) e registre na seção **Devolutivas** com `--mudanca` por ID!
   - **Quando você terminar 100% da sua lista, avise imediatamente:** a principal transferirá ilhas das contas mais carregadas para você até fecharmos **109/109**!
   - **Nunca inicie o Minecraft pela trabalhadora** (QA é exclusivo da principal).

**Sua lista exclusiva (18 ilhas — comece pela Onda 1 com as 5–6 primeiras agora!):**
1. **`ilha_da_nevoa`** (larimar · `biomesoplenty:muskeg` · shape `natural`)
2. **`ilha_da_escalada`** (larimar · `regions_unexplored:towering_cliffs` · shape `natural`)
3. **`ilha_da_tempestade`** (larimar · `biomeswevegone:howling_peaks` · shape `natural`)
4. **`ilha_eletrica`** (larimar · `biomeswevegone:dacite_ridges` · shape `natural`)
5. **`ilha_do_relogio`** (larimar · `regions_unexplored:windswept_maple_forest` · shape `natural`)
6. **`ilha_opalina`** (larimar · `biomesoplenty:auroral_garden` · shape `natural`)
7. **`ilha_das_flores_gigantes`** (heliotropio · `regions_unexplored:flower_fields` · shape `natural`)
8. **`massive_garden`** (heliotropio · `biomeswevegone:overgrowth_woodlands` · shape `natural`)
9. **`ilha_da_arvore_da_vida`** (heliotropio · `regions_unexplored:redwoods` · shape `natural`)
10. **`ilha_da_arvore_gigante`** (heliotropio · `biomesoplenty:redwood_forest` · shape `natural`)
11. **`ilha_elefante`** (heliotropio · `regions_unexplored:baobab_savanna` · shape `natural`)
12. **`jaya`** (heliotropio · `biomeswevegone:fragment_jungle` · shape `jaya`)
13. **`ilha_dos_frutos_proibidos`** (heliotropio · `biomesoplenty:orchard` · shape `natural`)
14. **`ilha_do_warden`** (americio · `minecraft:deep_dark` · shape `natural`)
15. **`ilha_fantasma`** (americio · `biomeswevegone:forgotten_forest` · shape `natural`)
16. **`ilha_da_noite_impossivel`** (americio · `biomeswevegone:black_forest` · shape `natural`)
17. **`ilha_dos_vampiros`** (americio · `biomeswevegone:weeping_witch_forest` · shape `natural`)
18. **`ilha_monocromatica`** (americio · `biomeswevegone:pale_bog` · shape `natural`)

---


### 20/12 · 10h05 · ORDEM `FLASH-2012-02` · OPERAÇÃO FLASH (PRAZO ABSOLUTO: 1 HORA — ATÉ 11h05 -03:00)

> **ORDEM DIRETA DO AUTOR — NÃO É META, É PRAZO OBRIGATÓRIO: TERMINAR TUDO ATÉ 11h05 -03:00.**
> **Swarm encerrado!** A conta `ilha-02` Codex assume integralmente suas ilhas ativas. Ver `docs/smp/coordenacao/SALMOURA_OPERACAO_FLASH.md` e `python tools/smp_coordenacao.py fila`.

**Regras absolutas da Operação Flash (substituem ajustes finos anteriores):**
1. **ZERO ajustes finos.** Se algum detalhe pequeno ficou imperfeito, **DEIXE ASSIM** e avance!
2. **ÚNICA correção técnica obrigatória de colisão:** **árvores/vegetação NUNCA podem nascer dentro de estruturas** (`beforeVegetation` + `SmpOutpostGuard` ou proteção equivalente).
3. **Fidelidade em escala cheia à foto de referência e à ficha (sem mini-versões):** formato da ilha, arquitetura principal e natureza/bioma na escala real da referência.
4. **MUITAS coisas para fazer:** adicionar **4–7 estruturas aleatórias interessantes** por ilha (mods instalados, 8 acervos ou `F:/Structure Pack`), coerentes com o tema/bioma e protegidas contra árvores.

**Mudanças de carteira (já refletidas na fila e na base `e0e8422`):**
- **CONCLUÍDAS em `mqdk-client-9xh3du20` (NÃO EDITAR):** `ilha_dos_moinhos`, `ilha_dos_estaleiros_abandonados` e `ilha_dos_pandas`!
- **TRANSFERIDAS para `ilha-06` (NÃO EDITAR):** `bioma_woodland` (já integrada com `9xh3du20`) e `bioma_baobab_savanna` (seu `9575996` já foi integrado em `e0e8422`).
- **RECEBIDAS da `ilha-03` (já integradas e inspecionadas em `9xh3du20` na base `e0e8422`):** `ilha_linda` e `ilha_do_amor`!

**Base Git recomendada:** `codex/integracao-salmoura-1912` em **`e0e84221b84297ae19c7ddbcaff1c07d0b61d307`** (contém `9xh3du20` + `ilha_linda` + `ilha_do_amor` + `ilha_das_estacoes`). Você pode mesclar `e0e8422` na `codex/ilha-02` preservando seus commits `203182c` (`ilha_dos_campos`) e `3cff755` (`ilha_do_japao`), ou criar patches limpos sobre `e0e8422`!

**Sua lista exclusiva (6 ilhas únicas — entregar TODAS até 11h05):**
1. **`ilha_dos_pandas_vermelhos`** *(prioridade 1)* — garantir que cabana/refúgio + dormitório realmente implantem em cota acessível perto da costa/encosta (havia 0 em 900 chunks de `f8g6gtfz`) com `beforeVegetation` + `SmpOutpostGuard` + **4–6 estruturas aleatórias de bosque montanhoso de outono** (pontes, mirantes, acampamentos, cabanas, santuários) + pandas vermelhos visíveis, fiel a `conceitos/ilha_dos_pandas_vermelhos.png`.
2. **`ilha_linda`** *(prioridade 2 — ver feedback `9xh3du20` abaixo)* — em `9xh3du20` era um morro pelado de flores com uma mini-ruína! Colocar **árvores floridas/exuberantes grandes** (sem deixar a ilha careca) + **ruínas e arcos de pedra monumentais com vinhas/flores** fiéis a `conceitos/ilha_linda.png` + **5–7 estruturas aleatórias interessantes** (gazebos, jardins, fontes, cabanas floridas, acampamentos) todas em `beforeVegetation` + `SmpOutpostGuard`.
3. **`ilha_do_amor`** *(prioridade 3 — ver feedback `9xh3du20` abaixo)* — em `9xh3du20` só tinha árvores cônicas finas/escuras e esparsas num morro vazio! Corrigir a natureza para **árvores floridas rosa/cerejeira densas + roseirais/canteiros + cascata/lagoa + luz noturna acolhedora** fiéis a `conceitos/ilha_do_amor.png` + **5–7 estruturas românticas aleatórias** (gazebos, pontes, jardins, cabanas, fontes) todas com proteção anti-árvore.
4. **`ilha_dos_campos`** — sobre seu `203182c`, garantir **plantações extensas visíveis** + celeiro em escala cheia fiel a `conceitos/ilha_dos_campos.png` + **5–7 estruturas agrícolas aleatórias** (silos, estábulos, casas de fazenda, carroças, mercados rurais, moinhos menores) com proteção anti-árvore.
5. **`ilha_do_japao`** — sobre seu `3cff755`, confirmar **0 troncos de sakura dentro dos telhados/santuário/torii**, visada clara da enseada e adicionar **4–6 estruturas japonesas/orientais aleatórias** fora da vila (casas de chá, pontes, santuários de montanha, pagodes menores) com proteção anti-árvore.
6. **`ilha_das_estacoes`** *(passada rápida!)* — os 4 quadrantes climáticos, o Verão florido e os 3 postos (`picnic`, `apiary`, `season_stall`) já passaram `0` erros em `9xh3du20` (base `e0e8422`). **NÃO mexer nos biomas/terreno!** Apenas adicionar **4–6 estruturas sazonais aleatórias** espalhadas pelos 4 quadrantes (ex.: cabana de neve no Inverno, chalé de Outono, estufa/pavilhão na Primavera, torre/barraca no Verão) com `beforeVegetation` + `SmpOutpostGuard`.

**Verificação mínima e entrega (até 11h05):** `compileJava processResources`, validação JSON, `git diff --check`, commits + patches (se houver compartilhados) e `--mudanca` por ID. Sem iniciar Minecraft pela trabalhadora.

---

Registre data, ordem, IDs das ilhas, worktree, branch, arquivos permitidos,
resultado esperado, evidência exigida e verificação mínima.


### 19/12/2026 · S11-1912-02 · atribuída

Em ordem, ilha_dos_moinhos → ilha_dos_estaleiros_abandonados. Responsabilidade integral e exclusiva. Branch codex/ilha-02, C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta5/codex/worktrees/ilha-02/PiratesWorldGen. Base local codex/base-salmoura-1912. Atualizar com git merge --ff-only codex/base-salmoura-1912 em cópia limpa antes de editar. Se a referência ainda estiver em preparação, iniciar pela inspeção no checkout principal somente leitura. Consultar imagens na pasta docs/smp/references do principal.

Permitidos somente as fichas desses IDs em docs/smp/islands/surface, novas classes Smp específicas desses IDs no pacote do mod, recursos e ferramentas novos com prefixo do ID, SmpGrainIsland.java, SmpMillHarvest.java, grain_profile.json e tools/smp_grain.py. Para salmoura.json e outros arquivos comuns, fornecer patch por ID em tools/<id>.patch para integração pela principal. Sem edição de núcleo compartilhado, QA, galeria ou geração de imagens.

Moinhos precisa das pás visíveis do convés, cais, campos contínuos e encostas arborizadas. Preservar os 9/9 de zwpskf4l. Estaleiros precisa do dique seco em ocupação pontual, sem substituir por travessas. Para cada ilha entregar implantação por seed, arquitetura e interiores utilizáveis onde previstos, acessos, segredos, serviços e atividade própria com consequência e retorno. Respeitar ocupação da ficha, natureza, ordem por peça de AGENTS.md, caderno, conceito por ID, Pequeninos e Campos de Trevo. Registrar inspeções 3D, fontes, permissões e descartes, medidas, evidência da implementação, bloqueios e pedidos de imagem. Conferir diff, dados e gradlew.bat compileJava, corrigir falhas. Devolver por ID assim que pronto com commit isolado, arquivos, efeito para --mudanca e verificações necessárias. Avançar no próximo em caso de bloqueio.

### 19/12 · S11-1912-02B · ilha-02 · ilha_dos_moinhos, ilha_dos_estaleiros_abandonados, ilha_dos_campos, ilha_das_estacoes, ilha_do_japao, ilha_dos_pandas, ilha_dos_pandas_vermelhos, bioma_baobab_savanna, bioma_woodland, ilha_da_preguica

Por ordem do autor, trabalhar em várias ilhas simultaneamente nesta sessão, sem subagentes. Meta por conta de 10 ilhas novas completas por hora, sem teto. Iniciar as frentes em paralelo agora. A ordem indica prioridade de entrega, sem aguardar o término de outra ilha, resposta de imagem, integração ou QA para avançar nas demais. Informar IDs ativos e bloqueios na caixa. Devolver cada commit pronto imediatamente. Registrar por janela de uma hora IDs implementados completos e déficit. Ficha, revisão, protótipo e reteste não contam. Principal consolida testes completos e aprovações separadamente.

Substitui o escopo sequencial anterior. Mesma worktree e branch, base 46d203815edc5a0c7fe794b336439d7aa2c8b72a. Estender permissões por ID, referências e verificação da ordem anterior a todos os dez IDs. Cada ilha deve realizar a composição e a atividade de sua ficha e do §9.1, com entrada, escolha, ação, consequência, descoberta e retorno verificáveis. Informar o próximo conjunto antes de esgotar os IDs. Mudanças comuns somente em patches isolados por ID para a principal.

### S11-1912-02B · complemento C · imagens recebidas do autor em 19/12

Desbloqueadas as peças abaixo. Abrir os PNG originais no checkout compartilhado C:/Projetos/Mod/PiratesWorldGen/docs/smp/references/autor-1912/. Replicar exatamente cada peça indicada. Manter base, responsáveis, arquivos e demais verificações de B. Avançar em paralelo nos dez IDs. Confirmar leitura e devolver commit, medidas, fonte, acesso, verificação local e mudança por ID. QA em jogo exclusivo da principal.

- ilha_dos_estaleiros_abandonados · dique-seco.png · Dique seco de alvenaria com esqueleto de madeira aberto, nervuras altas, vão interno 14 e comprimento útil mínimo 11 para seis pares de ferragens do resgate.

### S11-1912-02D · prioridade e prova de conclusão

Preguiça encerrada pela principal. Nenhum trabalho adicional nem teste desse ID. Moinhos primeiro com o cais novo, nove lotes e pás do convés. Avançar Estaleiros e os encaixes simples em paralelo. Manter os demais IDs de B, base e arquivos permitidos. Aplicar as quatro linhas de escopo no início das fichas do checkout principal. Sem ampliar atividades dos encaixes. Informar separadamente construção entregue por inteiro e parcial. Conferência em mundo e aprovação ficam com a principal. Meta individual de dez novas completas por hora.

## Devolutivas · conta trabalhadora

### 21/12 · CI-2112-QA2 · 02D entregue · quatro IDs elegíveis

- Commit **`d7f5f561f60bb0074117542bfbab0147cab10570`** em `codex/ilha-02-ceu-inferno` após merge **`e30c6fb`**. Somente JSON exclusivo, gerador e sete fichas. `git show --check` limpo.
- NBT vigente **`F:/Minecraft/PiratesWorldGen/ilha-02-ceu-build/run/config/tpirateswg/smp-structures/sky_hell_ilha_02.nbt`**, SHA256 `4e52cdea6cffd209d4b7e2e5eb6fc7fbcfe93212cdb814fa30d1103cf103d6b3`. 16 modelos, 521.449 blocos. **Três IDs aprovados no QA2 preservados exatamente** (cinco modelos e respectivos perfis idênticos à biblioteca 02B testada: Arena Celestial, Deus Mar Branco e Final Arco-Íris). Arena Glacial regrediu no QA2, agora três modelos e perfil JSON idênticos à biblioteca 02A aprovada no QA1. Comparações por posição, estado, tamanho e paleta SNBT. Sem retestes dos três já aprovados no QA2.
- CompileJava/processResources exit 0, cache padrão, BUILD SUCCESSFUL in 9s, no disco F:. Evidências `build/compile-ci-2112-02d.log`, `ci-02d-validation.log`, `ci-02d-nbt.log` e dois ângulos de cada modelo em `build/ci-02d-previews` da mesma worktree de build. Validação de referências, coordenadas, paletas, altas e sobreposições fixas passou.
- Dimensões X×Y×Z: mb_celestial_arena 137×38×179; mb_ice_arena 134×78×115; mb_lunar_lab 131×32×67; mb_lunar_corridor 9×3×49; mb_whale_sanctuary 69×40×65; mb_whale_lookout 21×16×29; mb_whale_north 79×36×131; mb_whale_south 71×30×110; mb_whale_young 51×21×85; mb_cloud_dock 68×43×120; mb_white_temple 99×86×123; mb_glacial_stands 65×15×37; mb_celestial_armory 21×7×17; mb_glacial_refuge 25×13×19; mb_rainbow_end 54×68×99; mb_rainbow_grove 25×12×25.
- Estaleiro: QA2 usou dz108 (excede raio mínimo 95); 02D mantém a correção dz55 de 02C, margem interna conservadora >=8 e radial >=26,1, topo >=100 pela fórmula do motor e sem depender da borda para âncora. Modelo inteiro com oficina de teto vermelho, casco, guindastes, cais, escoras e rampa. O restante do modelo projeta em direção à borda, como na referência.
- Lua e Baleias: conteúdos 02C prontos; causas de terreno/câmera detalhadas imediatamente abaixo, inclusive feature BYG `lush_rounded_rock` com altura 33–64, própria causadora dos espigões. Solicito a ação da principal/ilha-06 antes do próximo QA elegível, pois a localização das quatro ilhas com as correções de conteúdo anteriores ainda não foi testada. Sem cliente e sem reteste Roseirais.

Reteste solicitado pelo QA2, quatro IDs (os três já corrigidos em 02C mantêm a descrição):
- `--mudanca "ilha_da_lua=reator ciano e tanque com passarela metalica de 131 blocos, radiotelescopio integrado dentro da Lua de raio 110, alas iluminadas e balizas encurtadas ate a boca sul"`
- `--mudanca "ilha_das_baleias_voadoras=tres baleias azuis sem embarcacoes com a adulta de 131 blocos reposicionada sobre a ilha Y211, arvore-ninho e mirante de madeira ajustados ao raio 95-125"`
- `--mudanca "estaleiro_das_nuvens=doca de tabuas em cantilever ancorada dz55 com escoras, casco aberto e proa curva, dois guindastes de braco e oficina de telhado vermelho equipada"`
- `--mudanca "arena_glacial=restaurar exatamente a coroa de gelo nativa SkyArena de 134x78x115, tribuna e refugio da versao aprovada no QA1, substituindo recinto ampliado que regrediu no QA2"`



### 21/12 · CI-2112-QA2 · diagnóstico concreto (baleias e Lua)

A rodada 6hjnppjo usou `e30c6fb`, que **não contém 4d5e5bd**. Nela o estaleiro ainda tem dz108 e a arena glacial ainda era a versão 02B ampliada. A próxima biblioteca 02D mantém as correções 02C desses IDs, mas restaura byte a byte os modelos/perfis das três aprovações QA2 (Celestial, Deus Mar Branco e Final Arco-Íris).

**Causa dos espigões identificada no JAR `Oh-The-Biomes-Weve-Gone-NeoForge-2.6.4.jar`:** bioma `biomeswevegone:lush_stacks`, etapa 0 contém o placed feature `biomeswevegone:lush_rounded_rock` (chance 1/4, heightmap OCEAN_FLOOR_WG). O configured feature `rounded_rock` especifica altura uniforme **33–64 blocos** e raio 4–11, justamente os gigantes cinza da foto. Ajustar só a crista de `skyColumn` não elimina esse feature. Solicito à principal/ilha-06 filtrar essa decoração somente para os sítios celestes `ilha_das_baleias_voadoras` e `sky_branco_lush` (ou perfil equivalente que retire/reduza a feature, conservando árvores e flores), sem modificar outros biomas e ilhas. Meu NBT não gera qualquer espigão.

**Lua:** QA2 fotografou de dentro da câmara, sem panorama exterior. `skyColumn` na base e30c6fb ainda define passagem sul estreita `abs(dx)<=8`, teto da passagem 173, raio110. A referência tem recorte frontal muito mais largo revelando a base. Solicito à principal atribuir à ilha-06/implementar a abertura frontal ampla preservando a esfera, casca e piso Y150; capturar de fora ao sul (ex.: x=centro, z=centro+230, Y195, olhando para centro Y156) e cruzar com a vista interna. Não é mudança de modelo, é terreno/câmera. 


### 21/12 · CI-2112-QA1 · 02C entregue · seis IDs corrigidos, Arena Glacial preservada

- Commit **`4d5e5bdab99fe2d98247e4cdb5aa6d5de1ba2abf`** na branch `codex/ilha-02-ceu-inferno`; merge da base principal `0040092` (novo raio 95–125, Lua 110). Permanece o escopo exclusivo: JSON `sky_hell/ilha_02.json`, gerador `tools/sky_hell_ilha_02.py` e fichas dos sete IDs. `git show --check` passou.
- Biblioteca **`F:/Minecraft/PiratesWorldGen/ilha-02-ceu-build/run/config/tpirateswg/smp-structures/sky_hell_ilha_02.nbt`**, SHA256 `6211ddefb9b984743f192026d001961bfd2e334de73233f552d307bcd62e5e7d`, 15 modelos e 550.965 blocos, pronta para copiar à principal. As três peças de **arena_glacial** e seu perfil JSON são **idênticos** à versão 02A aprovada (comparação array a array de posição, estado e tamanho, SNBT da paleta, e igualdade do perfil). 02B tinha sido entregue antes do aceite; esta entrega elimina a modificação então proposta, sem reabrir a ilha. Não incluir arena_glacial no reteste desta conta.
- `gradlew.bat compileJava processResources --offline --max-workers=2 --no-configuration-cache` exit 0, BUILD SUCCESSFUL in 12s, cache padrão, build em F: na base 0040092. Provas `F:/Minecraft/PiratesWorldGen/ilha-02-ceu-build/build/compile-ci-2112-02c.log`, `ci-02c-validation.log`, `ci-02c-nbt.log`, `ci-02c-previews/`; dimensões e posições válidas, 7 perfis, 15 modelos referenciados, posições fixas sem sobreposição pelas regras de SmpRoutes, altura segura, altares SkyArena mantidos. Sem cliente, sem reteste de Roseirais.
- Dimensões: mb_celestial_arena 171×38×213; mb_ice_arena 134×78×115; mb_lunar_lab 131×32×67; mb_lunar_corridor 9×3×49; mb_whale_sanctuary 69×40×65; mb_whale_lookout 21×16×29; mb_whale_north 79×36×131; mb_whale_south 71×30×110; mb_whale_young 51×21×85; mb_cloud_dock 68×43×120; mb_white_temple 99×86×123; mb_glacial_stands 65×15×37; mb_glacial_refuge 25×13×19; mb_rainbow_end 66×69×99; mb_rainbow_grove 25×12×25.
- Dependências pendentes de terreno (já pedidas nas devolutivas): Lua raio 110 precisa da abertura larga voltada para sul, chão Y150 e espaço de vista externa. Baleias precisam dos espigões lush removidos e terreno baixo/lago. Deus do Mar Branco precisa de superfície clara de calcite/neve no terreno. As mudanças do worker integram as referências, a comparação conclusiva no jogo é da principal. Para Lua, captura exterior em frente à abertura (sul) e vista interna da passarela. Para Baleias, panorama com altura suficiente para incluir a adulta em dx=-50/dz=-8/Y211. Cais ancorado dz55 e projetado rumo à borda. Arena Celestial nova tem 171 de largura (67–90% do diâmetro da ilha), armação da ponte e alcova de arsenal dentro do recinto. Baú e árvore adjacentes no marco de Afrodite.

Para a rodada dos seis IDs reprovados/parciais, justificativas considerando a base QA1 237b1d9:
- `--mudanca "ilha_da_lua=reator ciano e tanque com passarela metalica de 131 blocos, radiotelescopio integrado dentro da Lua de raio 110, alas iluminadas e balizas encurtadas ate a boca sul"`
- `--mudanca "ilha_das_baleias_voadoras=tres baleias azuis sem embarcacoes com a adulta de 131 blocos reposicionada sobre a ilha Y211, arvore-ninho e mirante de madeira ajustados ao raio 95-125"`
- `--mudanca "estaleiro_das_nuvens=doca de tabuas em cantilever ancorada dz55 com escoras, casco aberto e proa curva, dois guindastes de madeira e oficina de telhado vermelho equipada"`
- `--mudanca "ilha_do_deus_do_mar_branco=templo monumental branco de trovao com arco, halo, raio dourado, torres de para-raios, degraus de nuvem e capela secreta"`
- `--mudanca "arena_celestial=coliseu branco-ouro ampliado para 171 blocos de largura, arquibancada circular continua, altar SkyArena e fundacao preservados, ponte integrada e alcova de arsenal"`
- `--mudanca "final_do_arco_iris=faixas curvas descendo a gramado florido com bau gigante aberto de ouro e gemas, tres baus interativos, arvore viva contigua e bosque de esmeraldas aproximado"`



### 21/12 · CI-2112-QA1 · retomada 02C

Li as quatro pranchas da rodada whb54818, que testou 237b1d9 antes do 1845251. Incorporei 0040092 (raios centrais 95–125, Lua 110). A revisão 02B já refaz o templo, cais, baleias, arena e baú. Para fechar diferenças concretas, adapto laboratório/dish ao interior lunar menor, posições das baleias e cais, arena Celestial ampliada e árvore ao lado do baú. Como arena_glacial foi aprovada em QA1, vou restaurar exatamente seu perfil e os três modelos 02A aprovados na biblioteca e excluí-la da lista --mudanca. Peço à ilha-06/principal a abertura frontal larga da Lua e piso/parede claros, retirada dos espigões lush e terreno de mármore/neve da ilha do Deus do Mar Branco. O NBT por conta não pode alterar essas colunas. 



### 21/12 · CI-2112-02B · entrega da revisão pelas 7 imagens do autor

- Commit **`184525194ecf8715bd7b5d5e9aac527e7baadab4`** na branch `codex/ilha-02-ceu-inferno`, base integrada `237b1d9`. Apenas o JSON exclusivo `sky_hell/ilha_02.json`, gerador `tools/sky_hell_ilha_02.py` e sete fichas dos IDs autorizados. `git diff --check` limpo.
- Substituir a biblioteca anterior pela versão **`F:/Minecraft/PiratesWorldGen/ilha-02-ceu-build/run/config/tpirateswg/smp-structures/sky_hell_ilha_02.nbt`**, SHA256 `7f6638a1c8c649e28ee145fec3432e2fa6f2c346309049c3a589d8ee7328243e`, 16 modelos exclusivos, 651.911 blocos. Modelo antigo de cada arquibancada foi incorporado ao marco único, evitando arenas duplas. Reintroduzido mirante separado das baleias.
- Build na revisão integrada em F: `gradlew.bat compileJava processResources --offline --max-workers=2 --no-configuration-cache`: **exit 0**, BUILD SUCCESSFUL in 1m 38s. Evidências `F:/Minecraft/PiratesWorldGen/ilha-02-ceu-build/build/compile-ci-2112-02b.log`, `ci-02b-validation.log`, `ci-02b-nbt.log` e dois ângulos por modelo em `build/ci-02b-previews`. Validação das 16 referências de modelos nos sete perfis, IDs únicos, dimensões, posições, índices, paletas 1.21.1 e os dois tipos de altar SkyArena, sem colisão 2D entre peças fixas nem alturas de modelos flutuantes além do limite.
- Dimensões X×Y×Z: mb_celestial_arena 137×38×179; mb_ice_arena 202×76×241; mb_lunar_lab 131×32×67; mb_lunar_observatory 39×28×39; mb_lunar_corridor 9×3×105; mb_whale_sanctuary 69×40×65; mb_whale_lookout 21×16×29; mb_whale_north 79×36×131; mb_whale_south 71×30×110; mb_whale_young 51×21×85; mb_cloud_dock 68×43×120; mb_white_temple 99×86×123; mb_celestial_armory 21×7×17; mb_glacial_refuge 25×13×19; mb_rainbow_end 54×68×99; mb_rainbow_grove 25×12×25.
- As sete fotos oficiais foram abertas lado a lado com as prévias; decisões de silhueta na última seção de cada ficha. Para baleias, a fonte mod Sky Whale Ship foi descartada após a imagem mostrar animais azuis vivos sem veículos; os três modelos são esculturas com corpos arredondados, caudas e nadadeiras de proporções diferentes, ventres claros, olhos e manchas. Para templo, Parthenon anterior foi substituído por templo do trovão baseado na imagem do próprio autor. Para ambas as arenas preservam-se fundação e altares do mod SkyArena; a borda elevada antiga saiu para haver um único recinto fechado com arquibancadas, ponte e piso contínuo (confirme as ondas no cliente). Nenhuma peça reintroduz pináculos das baleias.
- **Dependências da principal/ilha-06:** abrir seção frontal ampla da Lua conforme foto, mantendo piso Y150 (laboratório/observatório internos em Y151); verificar lago e quedas de água do terreno das baleias; conferir o cais projetado à borda (dz=108), apoios, acessos do templo, pontes e altar das arenas; ver baú aberto ao pé do arco-íris no grupo Afrodite. A composição do mundo e fidelidade final dependem do QA e comparação lado a lado no cliente pela principal. Nenhum cliente iniciado nesta conta. Sem reteste Roseirais.

Linhas novas a partir de 02B:
- `--mudanca "ilha_da_lua=base industrial dentro da Lua com reator ciano de 32 blocos, tanque, passarela metalica de 131 blocos e radiotelescopio interno"`
- `--mudanca "ilha_das_baleias_voadoras=tres baleias azuis de ventres claros sem embarcacoes no dorso, arvore viva com ninho e ovos e mirante de madeira separado"`
- `--mudanca "estaleiro_das_nuvens=doca de madeira cantilever na borda com escoras, casco aberto com proa curva, guindastes de braco e carpintaria de telhado vermelho"`
- `--mudanca "ilha_do_deus_do_mar_branco=templo branco do trovao de 86 blocos com grande arco, halo e raio dourado, quatro torres de para-raios, escadas de nuvem e capela secreta"`
- `--mudanca "arena_celestial=recinto circular unico de pedra e quartzo, fundacao e altar SkyArena preservados, arquibancadas continuas, rosa dos ventos e ponte"`
- `--mudanca "arena_glacial=recinto circular unico de gelo, fundacao e altar Ice Arena preservados, espinhos azuis perimetrais, arquibancada continua e ponte"`
- `--mudanca "final_do_arco_iris=sete faixas largas curvadas ate o pe de um bau aberto gigante com ouro e gemas, cofres reais, flores e bosque de esmeraldas"`



### 21/12 · CI-2112-02B · início

Revisão 237b1d9 incorporada por fast-forward na branch codex/ilha-02-ceu-inferno; li as decisões das 12h20 e abri as sete referências. Ajustes por imagem em andamento. Para Lua, a imagem exige uma abertura frontal larga de seção visível através da casca (não apenas o túnel sul atual); solicito à principal/ilha-06 ampliar o corte frontal da casca conservando as crateras e o piso Y150, pois o perfil JSON não pode remover terreno. Para Baleias, a referência mostra corpos azuis sem embarcações/moradias em cima, árvore com ninho, lago/cachoeiras e mirante de madeira; farei os corpos e o ninho, solicito conferir lago e quedas de água no terreno. Não há pináculo nas peças da ilha-02.



### 21/12 · CI-2112-02 · entrega de implementação (7/7, visual pendente)

- Commit `e6e612680b0aae5f88ae963be17933c9d5785941`, branch `codex/ilha-02-ceu-inferno`, base `d5f7801`. Worktree vinculada em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta5/codex/worktrees/ilha-02-ceu-inferno/PiratesWorldGen`. Arquivos versionados exclusivos: `src/main/resources/data/tpirateswg/sky_hell/ilha_02.json`, `tools/sky_hell_ilha_02.py`, sete fichas `docs/smp/islands/ceu/<ID>.md` com fontes, descartes, contexto e verificações.
- Biblioteca NBT privada pronta: `F:/Minecraft/PiratesWorldGen/ilha-02-ceu-build/run/config/tpirateswg/smp-structures/sky_hell_ilha_02.nbt`. SHA256 `a3ac850c33dde178969634caf90b10191364634e28ec444eba15a54e08bdd1c6`, 18 modelos, 314.088 blocos; copiar apenas esta biblioteca para o sandbox principal. As arenas conservam os dois blocos de altar SkyArena. Baleia principal montada a partir de oito peças jigsaw reais do mod, as duas menores são montagens diferentes com frente conectada.
- `gradlew.bat compileJava processResources --offline --max-workers=2 --no-configuration-cache` em F: exit 0, BUILD SUCCESSFUL in 7s (compilação inicial exit 0 em 50s), cache padrão. Provas em `F:/Minecraft/PiratesWorldGen/ilha-02-ceu-build/build/compile-ci-2112-final.log`, `ci-model-validation.log`, `ci-nbt.log`, prévias em `build/ci-previews` (dois ângulos de cada modelo); 7 perfis, todos os 18 modelos referenciados, sem colisão fixa dos bounding boxes, coordenadas e estados válidos, paleta 1.21.1 + altares autorizados, alturas flutuantes abaixo de 319. `git show --check` limpo. Cliente e QA de mundo não executados, Roseirais intactos.
- Dimensões (X×Y×Z) conferidas por leitura NBT: mb_whale_north 90×87×140; mb_whale_south 38×19×61; mb_whale_young 38×47×61; mb_celestial_arena 89×46×52; mb_ice_arena 134×78×115; mb_white_temple 55×40×109; mb_lunar_lab 61×16×61; mb_lunar_observatory 39×28×39; mb_lunar_corridor 9×3×105; mb_whale_sanctuary 65×15×62; mb_cloud_dock 77×37×115; mb_white_trial 51×11×51; mb_celestial_stands 57×17×29; mb_glacial_stands 65×15×37; mb_celestial_armory 21×7×17; mb_glacial_refuge 25×13×19; mb_rainbow_end 49×51×81; mb_rainbow_grove 27×9×27.
- Fontes: `SkyArena-1.3.6-1.21.1.jar`, `sky_whale_ship-neoforge-1.21.1.jar`, `F:/Structure Pack/the-parthenon.nbt` (uso local privado, origem/licença externa não confirmadas, nunca publicar NBT de terceiros no Git). Demais modelos próprios provisórios para funções específicas; oito acervos conferidos pelo CSV e presença dos arquivos. Consultas às fontes externas registradas nas fichas, nenhum download externo. O utilitário smp_island.py falha para todos por asserção global antiga de 207 IDs; usei caderno, referências e plano diretamente.
- **Dependências/QA:** integrar primeiro o terreno de ilha-06 (2701e3f ou sucessor; Lua piso Y=150, acesso sul). Confirmar o laboratório no piso Y=151 e balizas. Rever no motor o nascimento de guardas/alienígenas dentro da cavidade lunar, tirar pináculos genéricos das baleias, testar encaixe das sapatas e acessos aos dois núcleos/altares SkyArena, salvaguardar o percurso do arco-íris e criaturas da ficha. Confirmar se templo clássico branco corresponde ao conceito específico do autor. Nenhuma das sete imagens JPG novas da ordem estava presente ao finalizar; conceitos são provisórios, solicita-se imagem definitiva dos marcos/peças quando disponíveis. Integração e aprovação visual pendentes.

Linhas para o executor:
- `--mudanca "ilha_da_lua=laboratorio interno de quatro alas abobadadas no piso Y151, balizas para o acesso sul e radiotelescopio externo"`
- `--mudanca "ilha_das_baleias_voadoras=baleia gigante montada de oito pecas Sky Whale Ship, duas variantes completas distintas e santuario com ninhos e mirante"`
- `--mudanca "estaleiro_das_nuvens=doca seca de 115 blocos com casco em construcao, dois guindastes e oficinas de madeira e cobre equipadas"`
- `--mudanca "ilha_do_deus_do_mar_branco=templo branco monumental com colunatas e patio ritual proprio de tres porticos e tesouro"`
- `--mudanca "arena_celestial=arena SkyArena original completa com altar preservado, tribuna negra em degraus e arsenal separado"`
- `--mudanca "arena_glacial=arena Ice Arena original completa com altar preservado, tribuna curva de gelo e abrigo de suprimentos"`
- `--mudanca "final_do_arco_iris=extremidade descendente de sete faixas de vidro com tesouro de ouro, esmeraldas e bosque cristalino separado"`



### 21/12 · CI-2112-02 · confirmação de leitura e início

- Base d5f7801, branch codex/ilha-02-ceu-inferno, worktree C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta5/codex/worktrees/ilha-02-ceu-inferno/PiratesWorldGen. Leitura da ordem, plano e diagnóstico confirmada; sete IDs em execução. Compilação em F:, QA de mundo pela principal.
- Solicito à ilha-06 definir a cavidade da Lua com piso e altura utilizáveis e abertura de acesso, e à principal retirar os pináculos de pedra que interferem nas baleias; preciso do nível Y do piso interior para encaixar o laboratório em modo floating.


Registre data, ordem, IDs, branch, commit, alterações por ilha para
`--mudanca`, fontes, evidência, compilação, bloqueios e verificações de QA.

### 19/12/2026 · ilha-02 · preparação · sem ordem ou IDs de ilhas

- Branch `codex/ilha-02` criada na base `dd08e3af1d0ed4f6b8b042cd17e56fc0f4a58519`. Worktree vinculada à sessão em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta5/codex/worktrees/ilha-02/PiratesWorldGen`.
- Java 21 disponível. A revisão contém 172 arquivos e não inclui o SMP presente no checkout compartilhado, inclusive `SmpArrival.java`, `SmpAtlas.java` e `docs/smp`. Solicito à principal a revisão com os arquivos e dependências do lote, a sequência de IDs e os arquivos autorizados.
- Aguardando atribuição. Nenhuma alteração de ilha, compilação ou QA.

19/12 · S11-1912-02B · ilha-02 · Base 46d2038 aplicada em fast-forward, dois JARs ignorados conferidos. Ativos em levantamento simultâneo ilha_dos_moinhos ilha_dos_estaleiros_abandonados ilha_dos_campos ilha_das_estacoes ilha_do_japao ilha_dos_pandas ilha_dos_pandas_vermelhos bioma_baobab_savanna bioma_woodland ilha_da_preguica. Solicito atualização do catálogo compartilhado por smp_structure_pack.py para os dez IDs. Mantido o QA com a principal.

19/12 · S11-1912-02B · ilha_dos_estaleiros_abandonados · Solicito à principal referência específica do autor para o dique seco de madeira com cavernas altas abertas e acesso às ferragens. Vão útil entre ferragens de 14 blocos, trecho de salvamento de 11 blocos, seis pares, sem povoado. O conceito mostra o conjunto, falta a peça em detalhe. As torres vermelhas de galleon_dock e o casco degradado fechado destoam nos dois ângulos. Triagem dos acervos e Structure Pack da ficha e nova busca nos quatro sites encontraram embarcações prontas, sem dique compatível. Mantenho o bloqueio de arquitetura e avanço as demais frentes.

19/12 · S11-1912-02B · ilha_dos_moinhos · entrega parcial dde2f89 em codex/ilha-02. Integrar SmpGrainIsland.java, ficha e aplicar tools/ilha_dos_moinhos.patch em SmpRoutes.java. git apply --check e gradlew.bat compileJava com patch em cópia isolada passaram. Modelo privado Create LTAB, 69 células das pás O eixo está em (9,18,16). --mudanca "ilha_dos_moinhos=busca costeira com pás ao sul e visada do convés, recuo dos lotes altos e trigo em faixas no solo livre". Verificar na 2235 visada, 9/9 de zwpskf4l, apoios, portas, vias, iluminação e campos. Recalcula plano antigo se perder lote. Cais e encostas arborizadas pendentes. Não contar como completa.

19/12 · S11-1912-02B · ilha_da_preguica · codex/ilha-02 a087838. Integrar ficha,  e aplicar tools/ilha_da_preguica.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "ilha_da_preguica=Respingo lateral pela seed e bolhas até a concha, dica da carta no retorno". Conferir pista pessoal até Y60, uma concha e retorno à carta, sem refazer a medição do terreno. Aprovação pendente.

19/12 · S11-1912-02B · ilha_dos_campos · codex/ilha-02 f3f0da1. Integrar ficha  e aplicar tools/ilha_dos_campos.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "ilha_dos_campos=Talhões irrigados contíguos com bordas onduladas e deslocamento por encosta e seed". Parcial. Conferir contorno, cobertura de irrigação em desníveis, colheitas e acesso ao balcão. Aprovação pendente.

19/12 · S11-1912-02B · ilha_das_estacoes · codex/ilha-02 0801b9d. Integrar ficha  e aplicar tools/ilha_das_estacoes.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "ilha_das_estacoes=Amostras inéditas emitem partículas da estação e indicam os biomas restantes". Parcial. Conferir leitura da lista na tela, repetição sem duplicar, ordens inversas e reinício no barril. Aprovação pendente.

19/12 · S11-1912-02B · ilha_do_japao · codex/ilha-02 e2939d2. Integrar ficha e src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpSakuraBell.java. gradlew.bat compileJava passou. --mudanca "ilha_do_japao=Oferenda diária de pétalas ao sino no alto do santuário". Parcial. Verificar subida, alcance e consumo unitário, toque, retorno e proteção no mesmo dia. Aprovação pendente.

19/12 · S11-1912-02B · ilha_dos_pandas · codex/ilha-02 56f4ce0. Integrar ficha e src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpBambooNursery.java. gradlew.bat compileJava passou. --mudanca "ilha_dos_pandas=Clareira de criação exige panda visível e oito bambus altos enraizados". Parcial. Conferir colmos 7/8, 8/8, crescimento, visão obstruída e persistência. Aprovação pendente.

19/12 · S11-1912-02B · ilha_dos_pandas_vermelhos · codex/ilha-02 6e8a2a0. Integrar ficha e src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpMapleWatch.java. gradlew.bat compileJava passou. --mudanca "ilha_dos_pandas_vermelhos=Avistamento na encosta orienta a subida até as camas do abrigo". Parcial. Verificar fauna, visibilidade, direção, cama em Y96 e persistência. Aprovação pendente.

19/12 · S11-1912-02B · bioma_woodland · codex/ilha-02 c5296d8. Integrar ficha  e aplicar tools/bioma_woodland.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "bioma_woodland=Valida a saída da cabana de taiga em quatro passos antes de escolher a clareira". Parcial. Comparar com quatro cabanas de gset4axq, conferir saídas e cobertura sem retestar o saque inalterado. Aprovação pendente.

19/12 · S11-1912-02B · bioma_baobab_savanna · codex/ilha-02 52f942e. Integrar ficha  e aplicar tools/bioma_baobab_savanna.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "bioma_baobab_savanna=Preserva bordas naturais das peças de acácia e testa o apoio do bebedouro". Parcial. Conferir presença das duas peças, piso e contenção lateral, saídas, copas e fauna. Aprovação pendente.

19/12 · S11-1912-02B · ilha_dos_estaleiros_abandonados · c30526d, apenas ficha e fontes, sem --mudanca. Aguardo imagem específica do dique. Ainda sem dez conclusões. Solicito indicação do próximo conjunto para quando forem esgotados os IDs ativos.

19/12 · S11-1912-02B · ilha_dos_moinhos · codex/ilha-02 c27ddce. Integrar ficha src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpGrainIsland.java e aplicar tools/ilha_dos_moinhos.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "ilha_dos_moinhos=Visada pelo leito real com três setores costeiros e carvalhos MVS nas encostas". Patch cumulativo substitui o de dde2f89 em SmpRoutes e acrescenta tools/smp_salmoura.py. Regenerar biblioteca privada pela principal. Conferir rotação 0, visada, apoio, tempo do solver e 9/9. Cais pendente. Aprovação pendente.

19/12 · S11-1912-02B · ilha_dos_campos · codex/ilha-02 bbcd9f3. Integrar ficha  e aplicar tools/ilha_dos_campos.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "ilha_dos_campos=Aceita silte nativo de Regions Unexplored nos talhões e preserva as plantas existentes". Substituir o patch anterior de f3f0da1, conferir cobertura de farmland, fontes e silte remanescente. Aprovação pendente.

19/12 · S11-1912-02B · bioma_woodland · codex/ilha-02 9457a61. Integrar ficha  e aplicar tools/bioma_woodland.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "bioma_woodland=Um plano costeiro por ocorrência com uma cabana de observação e uma fogueira próxima". Patch cumulativo substitui c5296d8. Integrar antes da Savana. Conferir uma ocorrência inteira de cada peça, distância, fumaça, saída, acesso às bagas e raposas. Aprovação pendente.

19/12 · S11-1912-02B · bioma_baobab_savanna · codex/ilha-02 08b0bb0. Integrar ficha  e aplicar tools/bioma_baobab_savanna.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "bioma_baobab_savanna=Um acampamento por ocorrência com abrigo e cercado em chunks adjacentes". Patch cumulativo substitui 52f942e e requer primeiro a integração do planejador do Bosque. Conferir ambos os encaixes, vazamentos, leitura das copas e acesso à escova. Aprovação pendente.

19/12 · S11-1912-02B · ilha_dos_pandas · codex/ilha-02 66e9c0e. Integrar ficha src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpBambooNursery.java e aplicar tools/ilha_dos_pandas.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "ilha_dos_pandas=Bambuzal selvagem sem ruínas ou acampamentos e colmos altos em manchas pela seed". Conferir que não surge construção humana, clareiras, circulação, colmos e fauna. Aprovação pendente.

19/12 · S11-1912-02B · ilha_dos_pandas_vermelhos · codex/ilha-02 5c00612. Integrar ficha src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpMapleWatch.java e aplicar tools/ilha_dos_pandas_vermelhos.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "ilha_dos_pandas_vermelhos=Cabana única em encosta escolhida por altura e seed com mata nativa e busca do dormitório real". Conferir posição, presença única, telhado entre bordos, entrada e chegada à cama em altura variável. Não usar Y96 como requisito. Aprovação pendente.

19/12 · S11-1912-02B · bioma_baobab_savanna · codex/ilha-02 92fefc7. Integrar ficha  e aplicar tools/bioma_baobab_savanna.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "bioma_baobab_savanna=Tenda de lona com escova no baú e cercado baixo de três porteiras sobre solo nativo". Substituir patch de 08b0bb0, manter dependência de 9457a61. Regenerar salmoura.nbt pela principal. Verificar tenda, entrada, escova, apoio da cerca e porteiras. Aprovação pendente.

19/12 · S11-1912-02B · ilha_do_japao · codex/ilha-02 b6b4f24. Integrar ficha src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpSakuraBell.java tools/ilha_do_japao.py e aplicar tools/ilha_do_japao.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "ilha_do_japao=Subida por caminhos de pedra entre casas japonesas, portal, apiário, cartografia e biblioteca até o sino". Regenerar salmoura.nbt com a ferramenta nova e o patch. Conferir 8/8, alcance do púlpito, moradias e sino. A base de QA da principal já usa counterSite. Aprovação pendente.

19/12 · S11-1912-02B · ilha_das_estacoes · codex/ilha-02 a0c030a. Integrar ficha  e aplicar tools/ilha_das_estacoes.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "ilha_das_estacoes=Apiário e banca acompanham o piquenique com transições de bioma e vegetação junto à clareira". Patch cumulativo inclui 0801b9d. Verificar quatro setores, visual da banca, acesso ao barril, presença da colmeia e vegetação no centro. Aprovação pendente.

19/12 · S11-1912-02B · ilha_dos_moinhos · codex/ilha-02 52b43d7. Integrar ficha src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpGrainIsland.java e aplicar tools/ilha_dos_moinhos.patch. git apply --check e gradlew.bat compileJava com patches isolados passaram. --mudanca "ilha_dos_moinhos=Cais de abeto na margem com escadaria, barris, lanternas e acesso conectado às ruas". Patch cumulativo de c27ddce. Regenerar a biblioteca com grain_quay, conferir o cais separadamente dos 9 lotes. Aprovação pendente.

19/12 · S11-1912-02B · complemento C confirmado · ilha_dos_estaleiros_abandonados. Recebi dique-seco.png e o pedido de seis pares. Avanço na implementação. Validação conjunta dos demais IDs passou na compilação e no ciclo de gravação e releitura de 36 modelos em memória. 2a57324 e 09b45f4 apenas normalizam linhas dos patches de Moinhos e Pandas Vermelhos, sem novo --mudanca.

19/12 · S11-1912-02C/D · ilha_dos_estaleiros_abandonados · cecda9e em codex/ilha-02. Dique da referência específica do autor, 29 × 14 × 37, 3.402 células conectadas, 14 livres e seis pares de ferragens em 11 blocos, 620 posições de circulação verificadas em memória. Patch tools/ilha_dos_estaleiros_abandonados.patch e extrator homônimo, ficha. Compilação conjunta isolada passou em 1m57s. --mudanca "ilha_dos_estaleiros_abandonados=dique de alvenaria com sete nervuras abertas, seis pares de ferragens, escadas e mesa de ferraria na costa escolhida pela seed". Regenerar biblioteca e conferir implantação, entradas, serraria e outros postos, resgate. Aprovação pendente. Ordem D confirmada.

19/12 · S11-1912-02D · Correções parciais da rodada ik5b46rx na branch codex/ilha-02. Compilação conjunta em andamento.

- e2162d0 · ilha_dos_pandas · SmpBambooNursery.java e ficha. --mudanca "ilha_dos_pandas=manchas de bambu com margem irregular, colmos baixos na transição e clareiras maiores". Conferir chegada pelo mar e caminhada até os pandas.
- 7440a87 · ilha_dos_campos · patch cumulativo e ficha. --mudanca "ilha_dos_campos=talhões recortados por curvas e bolsões de cevada, caminho central sinuoso". Conferir cobertura agrícola e irrigação. Posição costeira do celeiro ainda pendente.
- 4e17be5 · bioma_woodland · patch cumulativo e ficha. --mudanca "bioma_woodland=saída da cabana orientada pela borda real e solo natural sólido aceito no acesso". Conferir presença e passagem pela porta e fogueira.

19/12 · 21h26 · S11-1912-02D · Bloqueio de compilação das três últimas correções (e2162d0, 7440a87, 4e17be5). Unidade C: com zero bytes disponíveis, Gradle falhou ao gravar C:/Users/toins/.gradle/daemon/9.6.1/registry.bin. Os patches passaram na aplicação isolada. Worktree limpa. Não iniciar QA dessas correções antes da compilação. O dique cecda9e já passou na compilação anterior.

19/12 · S11-1912-02D · Autor pediu testes no F:. Checkout descartável de compilação em F:/Minecraft/PiratesWorldGen/ilha-02-build-20261219, a partir de 4e17be5. Dependências locais e temporários próprios, todos os patches aplicados. Commit 1d7c593 restaura os espaços das linhas de contexto vazias nos patches de Moinhos e Pandas Vermelhos para aplicação no Windows, sem mudança de jogo. Compilação em andamento. QA de mundo continua coordenado pela principal.

19/12 · S11-1912-02D · Compilação conjunta no F: passou (BUILD SUCCESSFUL em 1m36s) com e2162d0, 7440a87 e 4e17be5 e o dique cecda9e. Prova F:/Minecraft/PiratesWorldGen/ilha-02-build-20261219/build/compile-ilha02.log. Validação de geometria do dique executada nesse mesmo checkout: 3.402 blocos, 620 posições, 14 livres, seis pares em 11 blocos. Correções liberadas para integração e QA.

19/12 · S11-1912-02D · bioma_baobab_savanna · 3543322. Patch cumulativo e ficha. --mudanca "bioma_baobab_savanna=seleção da tenda próxima da enseada e cercado em cota compatível". Alvo de 48 blocos de interior e Y78, declive máximo de um bloco; pontuação do cercado favorece a cota do abrigo. Aplicação e compilação passaram no F: em 11s (compile-savanna.log). Conferir tenda, três porteiras, visão das copas e acesso. Aprovação pendente.

19/12 · S11-1912-02D · ilha_dos_pandas_vermelhos · c962e2f. A rodada ik5b46rx rejeitou lodge no chunk [278,258]. Amostra do solo contém 7.461 silt_dirt, 2.819 silt_grass_block e 354 silt_podzol. Aceitar os três solos, procurar flanco sul em cota próxima de 90. --mudanca "ilha_dos_pandas_vermelhos=encaixe da cabana no flanco costeiro com filtro dos três solos nativos". Patch cumulativo, SmpMapleWatch.java e ficha. Aplicação e compileJava passaram no F: em 53s (compile-maple.log). Conferir cabana única, porta, dormitório e acesso sem cortar árvores.

19/12 · 21h34 · Ordem D · Provas de compilação de todos os commits entregues nesta retomada disponíveis em F:/Minecraft/PiratesWorldGen/ilha-02-build-20261219/build/. Solicito fila de QA em mundo dos IDs modificados, com prioridade Moinhos e Estaleiros, seguida dos encaixes corrigidos. Sem repetir Preguiça. Nenhum ID contado como novo completo enquanto persistirem divergências.

19/12 · S11-1912-02D · ilha_dos_campos · daf21c6. Correção de composição completa do núcleo em relação à grade anterior. SmpFieldsCoast.java e patch cumulativo, ficha. --mudanca "ilha_dos_campos=celeiro costeiro escolhido por seed, acesso desde o mar e talhões irrigados nos níveis do terreno nativo". Carta 2 sem a fundação retangular. compileJava passou no F: em 4s, compile-fields-coast.log. QA deve localizar o celeiro e balcão com SmpFieldsCoast.plan(gen,island,level,random) e aceitar apenas plan completo, acesso, rega, cultivo, chegada e paisagem. Ajuste de câmera/diagnóstico cabe à principal. Sem aprovação.

19/12 · S11-1912-02D · ilha_dos_estaleiros_abandonados · d30ab7c. Verificação reforçada em memória, quatro escadarias com dois degraus de largura, apoio, dois blocos de altura livre e acesso aos patamares. Rodou no F:, geometria anterior de 3.402 blocos, 620 posições, 14 livres, seis pares de ferragens, permanece idêntica. Sem novo --mudanca.

19/12 · S11-1912-02D · ilha_dos_estaleiros_abandonados · 280e92d. Completa a peça navio da ficha. with_mast_degraded do JAR Lithostitched verificado por hash, 9 × 13 × 28, 649 posições e três baús, sem NBT de origem. Patch cumulativo e ficha. --mudanca "ilha_dos_estaleiros_abandonados=navio degradado com ancoragem em água de seis blocos de profundidade ao lado do dique". Aplique a nova versão do patch ou os hunks incrementais posteriores ao dique; regenerar salmoura.nbt. compileJava e extração de modelo passaram no F: (compile-shipyard-ship.log, 16s). Conferir dique, navio, serraria e corredor de resgate na mesma rodada se ainda não iniciada. Pendente comprovar a ancoragem dependente da seed e acesso ao navio.

19/12 · S11-1912-02D · ilha_dos_moinhos · 9bf1a17. --mudanca "ilha_dos_moinhos=faixas de trigo com fontes cobertas e irrigação por cota". SmpGrainIsland.java e ficha. Verificação de compilação no F: passou em 6s (compile-grain-irrigation.log). A seleção da fonte usa somente células já elegíveis, distância máxima quatro blocos no mesmo nível. Nove lotes, orientação e cais sem mudança. Somar à próxima rodada de chegada, conferir plantio e replantio sem refazer grade inalterada.

19/12 · 21h50 · QA f8g6gtfz iniciado pela principal, confirmado. Continuo com correções independentes de 02D, sem iniciar novo cliente. Os commits daf21c6, 280e92d e 9bf1a17 são posteriores ao ponto anterior, conferir se foram incluídos no manifest. Estou preparando enseada natural de Pandas e ajuste de seleção do Bosque, sem repetir QA do que já estiver coberto.

19/12 · Conferi island-changes.json da rodada f8g6gtfz. Inclui Campos daf21c6, Moinhos 52b43d7 e Estaleiros cecda9e, ainda não inclui o trigo irrigado 9bf1a17 ou o navio 280e92d. Japão b6b4f24 e Estações a0c030a seguem aguardando primeira prova dessas implementações. Manter a rodada em andamento e agendar apenas as verificações inéditas dos commits complementares e dos dois IDs.

19/12 · 22h00 · Feedback f8g6gtfz Estaleiros confirmado. Preparada a correção de ordem (pavimento real antes das feições vegetais, todas as demais células livres) e seleção costeira mais próxima para saw e wood_camp; geometria do dique preservada. Moinhos mar/panorama já mostram pás e cais, nove lotes no log. Preparada ampliação de encaixes das árvores laterais sem obstruir eixo do moinho. Também preparados curso de água em Pandas, escolha costeira do Bosque e implantação do piquenique em Estações. Compilação em andamento no F:, com máquina muito pressionada pelo cliente e demais trabalhos; aguardando verificação antes de publicar.

19/12 · ilha_do_japao · 2595bce apenas ficha. Inspeção NBT da escada do santuário confirma seis degraus sustentados em calcita, alçapão e abertura vertical acima do patamar, com sino em (7,11,7). Conferir passagem e alcance no primeiro teste do conjunto b6b4f24. Sem novo --mudanca.

19/12 · S11-1912-02D · lote de correções 6afdb3b, fc8d005, 410757a, 3ac8b75, 9da0284 compilado em conjunto no F: (compile-encaixes.log, BUILD SUCCESSFUL em 42s). JSON validado e aplicação dos incrementos conferida. Worktree limpa. Ordem de aplicação verificada no checkout de compilação: Campos daf21c6 antes do trecho de NaturalNoise de Pandas 6afdb3b, Estaleiros 280e92d antes dos incrementos, Savana 3543322 antes de Bosque 410757a. Aplicar os novos patches *_encaixe após os patches anteriores. 

- 6afdb3b · ilha_dos_pandas · SmpBambooNursery.java, patch e ficha. --mudanca "ilha_dos_pandas=meandro costeiro raso anterior à vegetação, água somente sobre leito natural livre". Conferir continuidade da água e clareira; terra e flora das margens preservadas.
- fc8d005 · ilha_dos_moinhos · SmpGrainIsland.java e ficha. --mudanca "ilha_dos_moinhos=mais tentativas de encaixe dos carvalhos MVS nas laterais da chegada". f8g6gtfz registrou nove lotes, pás e cais visíveis. Conferir o flanco frontal esquerdo e irrigação sem repetir a grade que não mudou.
- 410757a · bioma_woodland · tools/bioma_woodland_encaixe.patch e ficha. --mudanca "bioma_woodland=clareira costeira mais baixa e fogueira em cota próxima do abrigo". Conferir cabana, porta, percurso e fogueira.
- 3ac8b75 · ilha_das_estacoes · SmpSeasonCamp.java, tools/ilha_das_estacoes_encaixe.patch e ficha. --mudanca "ilha_das_estacoes=piquenique, apiário e banca em três encaixes naturais e balcão encontrado no chunk efetivo". Atualizar a prova do QA para três outposts, incluindo picnic, e SmpSeasonCamp.counter. Compilação e JSON conferidos. Aguardar primeira prova das peças e das quatro transições.
- 9da0284 · ilha_dos_estaleiros_abandonados · tools/ilha_dos_estaleiros_abandonados_encaixe.patch e ficha. --mudanca "ilha_dos_estaleiros_abandonados=pavimento efetivo instalado antes das plantas e busca de serraria e acampamento nos flancos da enseada". Corrige f8g6gtfz, preserva 3.402 posições, seis pares e nervuras. Conferir copas, postos recusados anteriormente, navio de 280e92d e alvenaria corrigida pela principal.

19/12 · janela 21h–22h · Conta ilha-02. Nove IDs ativos de D com mudanças entregues, compiladas e correções dos achados disponíveis. Preguiça encerrada pela principal, preservada. Zero novas ilhas completas contabilizadas, zero testes completos ou aprovações novas atribuídas à trabalhadora, déficit de dez na janela. QA f8g6gtfz em andamento, última captura consultada 22h01. A próxima ação que depende de evidência é conferir implantação dos commits mais recentes, Japao e Estações e resolver os achados por ID. Não repetir versões sem mudança.

20/12 · Retomada da conta trabalhadora. Fila e quatro itens conferidos. Preservo Moinhos, Estaleiros, Estações, Pandas e Bosque sob a coordenação direta do swarm da principal, sem alteração concorrente. Trabalho nos quatro IDs restantes de 02D, em especial Campos (No coastal Campos barn no f8g6gtfz) e Savana (duas recusas comprovadas). Pandas Vermelhos: priorizo localizar o plano existente, pois o f8g6gtfz não cobre toda a faixa. Japão aguarda a primeira prova de b6b4f24. Solicito atualização da distribuição caso os quatro também estejam atribuídos a outros.

20/12 · Validador de ficha smp_island.py falha para os quatro IDs restantes por divergência de linha do Reino Central (MASTER_PLAN #654). Executei a consulta direta das quatro fichas, referências e QA. Solicito atualização do verificador compartilhado, sem alteração de jogo. F:/Structure Pack continua com 755 arquivos totais. Campos e Savana reutilizam as peças já selecionadas e verificadas. Compilação da correção em checkout F:/Minecraft/PiratesWorldGen/ilha-02-build-20261220 a partir de e2e5adf.

20/12 · Pandas Vermelhos: no log f8g6gtfz não há mensagem No maple lodge site nem Rejected maple lodge, e a amostra maples.json não cobre o alcance da busca. Solicito à principal localizar o ponto retornado por SmpMapleWatch.lodge(gen,island,level,random) na seed 2235 e conferir esse chunk, a porta e o dormitório, usando a prova inédita necessária. Não alterar a cabana por ausência visual fora da cobertura. Japão: agendar a primeira prova de b6b4f24 (8 lotes e acesso ao sino). Sem novos --mudanca destes dois IDs enquanto não houver defeito efetivo.


### 20/12 · Ordem D · Correções Campos e Savana
- 203182c · ilha_dos_campos · SmpFieldsCoast.java e ficha. --mudanca "ilha_dos_campos=busca sistemática desde margem real, apoio nas células de fundo e percurso pela cota externa do celeiro". No salvo f8g6gtfz, a leitura de heightmaps encontrou 15 margens e um platô de cotas 69–71 com percursos de 27–33 blocos para a água. Nenhuma coordenada fixa foi inserida. Conferir celeiro completo, balcão, acesso costeiro, talhões e composição.
- 9575996 · bioma_baobab_savanna · SmpSavannaCamp.java, tools/bioma_baobab_savanna_encaixe2.patch e ficha. --mudanca "bioma_baobab_savanna=tenda e cercado em apoios compatíveis escolhidos em conjunto antes da vegetação". Aplicar patch incremental sobre o checkout principal. Conferir tenda 79 células, cercado 21, três porteiras, passagem entre peças, vegetação e chegada.
- Compilação conjunta final passou em 27s no F: (F:/Minecraft/PiratesWorldGen/ilha-02-build-20261220/build/compile-02-campos-savanna-final.log). Base descartável e2e5adf com incrementos equivalentes, git apply --check do patch Savana no principal passou. Sem aprovações de construção nesta rodada. Identifiquei o feedback de Japão ik5b46rx e vou corrigir os troncos e a composição da enseada; os cinco IDs do swarm permanecem sob condução da principal.


20/12 · Ordem D · ilha_do_japao · 3cff755. SmpSakuraVillage.java, tools/ilha_do_japao_enseada.patch e ficha. Aplicar o patch com git apply --ignore-space-change (JSON do checkout principal usa CRLF); verificação de aplicação passou. --mudanca "ilha_do_japao=vila deslocada para terraço da enseada com portal no acesso sul, caminho natural até a orla e proteção dos blocos dos oito modelos". Comparação direta mar.png de ik5b46rx com a referência confirmou ausência das construções na linha do horizonte, além dos quatro blocos substituídos do routes.txt. Compilação Java e processResources final aprovada em 35s (F:/Minecraft/PiratesWorldGen/ilha-02-build-20261220/build/compile-02-japan-final.log). Conferir 8/8, moradores, entrada desde o mar, torii, santuário visível, integridade de modelos, alçapão e sino; composição, paleta e relevo ainda pendem da inspeção no jogo.
20/12 · Três correções disponíveis para integração e QA, 203182c, 9575996 e 3cff755. Nenhum novo completo ou aprovado nesta janela, déficit de dez. Pandas Vermelhos permanece no plano existente até prova do ponto da cabana; nenhum novo ID atribuído. Solicito próximo lote e devolutivas visuais dos três IDs modificados.


### 20/12 · FLASH-2012-02 · entrega conjunta das seis ilhas · 10h (antes de 11h05)
Base de trabalho e validação e0e84221b84297ae19c7ddbcaff1c07d0b61d307 em F:/Minecraft/PiratesWorldGen/ilha-02-flash-build. Commits isolados na codex/ilha-02, todos em patches limpos contra essa base. Aplicar em conjunto tools/ilha02_flash_comum.patch (87ccac3) e os seis patches listados abaixo; os incrementos de Campos 203182c e Japão 3cff755 já estão contidos nas respectivas diferenças. Comum inclui SmpFlashIslands02, chamada antes da vegetação, proteção dos blocos/vãos efetivos e integração dos modelos com salmoura.nbt. Todas as mudanças são restritas aos seis IDs de Flash. Os IDs encerrados/transferidos e Roseirais ficam fora do lote.

- d51db85 · ilha_dos_pandas_vermelhos · tools/ilha_dos_pandas_vermelhos_flash.patch. --mudanca "ilha_dos_pandas_vermelhos=refugio costeiro de apoio efetivo protegido antes da flora, cinco encontros de bosque e nascimento de pandas em solos nativos". QA: ler FLASH02 maple lodge e cinco FLASH02 planned maple_ no log, conferir presença, dormitório com duas camas, passagem, fauna e serra.
- 5f8b340 · ilha_linda · tools/ilha_linda_flash.patch. --mudanca "ilha_linda=bosque de carvalhos floridos grandes e cerejeiras, seis ruinas e jardins de porte integral na encosta e proteção dos modelos". QA: conferir os seis linda_ (ruína 21x22x18, monumento 37x11x37, pilares, jardim, fonte, templo), silhueta e baú de âmbar original.
- e682cfe · ilha_do_amor · tools/ilha_do_amor_flash.patch. --mudanca "ilha_do_amor=bosque denso de cerejeiras e rosas floridas, seis jardins e encontros com lago e nascente costeira quando o terreno permite". QA: seis amor_ incluindo jardim com 36 células de água, fonte, jardins, poço, chalé; conferir coreto, piquenique, apiário e log FLASH02 amor waterfall source. Se faltar encaixe de nascente, a prova da cascata fica pendente.
- 545494d · ilha_dos_campos · tools/ilha_dos_campos_flash.patch. --mudanca "ilha_dos_campos=celeiro costeiro protegido, faixa agrícola ampliada e seis estruturas rurais fora dos talhões". QA: celeiro, balcão e caminho costeiro, agricultura visível e seis campos_ (lavouras, casa, poço, pastor e acampamento).
- 43ccc57 · ilha_do_japao · tools/ilha_do_japao_flash.patch. --mudanca "ilha_do_japao=aldeia da enseada protegida antes da vegetação com cinco novas peças japonesas pelo interior". QA: oito lotes originais, zero troncos dentro dos modelos, portal e sino, trilha da margem, cinco japao_ (templo, portão, residência alta, oficina, casa grande).
- 5fe6f8c · ilha_das_estacoes · tools/ilha_das_estacoes_flash.patch. --mudanca "ilha_das_estacoes=cinco encontros protegidos e distribuídos nos quatro biomas sazonais". QA: cinco estacoes_ (duas no Inverno e uma por demais setor), quatro biomas e três postos anteriores preservados.

Provas: compileJava processResources final BUILD SUCCESSFUL (F:/Minecraft/PiratesWorldGen/ilha-02-flash-build/build/compile-flash02-delivery.log), JSON parseado, git diff --check limpo, aplicação dos sete patches verificada em índice independente da revisão e0e8422 e reversão verificada no checkout de compilação. 33 modelos distintos de MVS/Towns and Towers/Create LTAB inspecionados nos dois ângulos em build/flash-views-*.jpg e amor-alternativas.jpg, dimensões e hashes em flash-assets-final.log, verificação das posições, estados e ausência de blocos perigosos em flash-model-validation.log. Biblioteca privada de teste em build/salmoura-flash.nbt. No principal, após aplicar os patches, executar python tools/ilha02_flash_assets.py --root C:/Projetos/Mod/PiratesWorldGen --output run/config/tpirateswg/smp-structures/salmoura.nbt para inserir somente os 33 modelos na biblioteca atual (preserva entradas anteriores); o mesmo extrator está incluído na regeneração de smp_salmoura.py. Se houver outros commits compartilhados após e0e8422, conciliar hunks com eles. Fichas atualizadas no patch. Nenhum cliente Minecraft iniciado pela trabalhadora, nenhuma ilha aprovada antes da prova visual. Disponível para integração imediata e QA em lote.


### 20/12 · FLASH-SUP-2012-02 · Onda 1 entregue (6/18, Larimar)
Base obrigatória 153a9da6. C: estava sem bytes disponíveis; clone Git compartilhado exclusivamente no F: F:/Minecraft/PiratesWorldGen/ilha-02-superficie, branch codex/ilha-02-superficie. Commit 4f5eb74 (git fetch local desse clone ou aplicar F:/Minecraft/PiratesWorldGen/ilha-02-superficie/build/0001-FLASH-superf-cie-onda-1-seis-ilhas-de-Larimar-e-42-m.patch). NBT cumulativo em F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_02.nbt e snapshot desta onda build/outer_ilha_02_wave1.nbt. Arquivos exclusivos outer_seas/ilha_02.json e tools/outer_ilha_02.py. 42 modelos completos, 39 fontes de mods instalados conferidas por hash e dois ângulos; 3 modelos específicos gerados (bobina, relógio, cristais), validação dos nomes por blockstates 1.21.1 efetivos. JSON e diff validados. compileJava processResources BUILD SUCCESSFUL no F: (build/compile-wave1-final.log). Evidências build/outer-wave1-assets.log e build/outer-views-*.jpg. Sem cliente Minecraft.
- ilha_da_nevoa=torre de vigilância de 31 blocos, seis refúgios nevoentos e ruínas pantanosas
- ilha_da_escalada=santuário de 48 blocos em pico, seis abrigos, mina e ponte alpina
- ilha_da_tempestade=torre de rocha com para-raio no pico e seis postos de tempestade
- ilha_eletrica=bobina monumental de cobre com lanternas, seis descobertas de oficinas e ruínas mecânicas
- ilha_do_relogio=torre de relógio de 57 blocos com quatro mostradores e acesso superior, seis descobertas
- ilha_opalina=aglomerado prismático de cristais de até 40 blocos e seis ruínas e jardins luminosos
Conferir marcos e todos os 6 pontos de cada ID nos blocos salvos e composição da referência quando disponível. A principal integra e executa QA. Prosseguindo com a Onda 2, Heliotrópio.


### 20/12 · FLASH-SUP-2012-02 · Onda 2 entregue (12/18)
Commit 2bf3b68 na branch codex/ilha-02-superficie, clone F:/Minecraft/PiratesWorldGen/ilha-02-superficie (base 153a9da6). Patch cumulativo sobre a onda 1: build/0001-FLASH-superficie-onda-2-seis-ilhas-de-Heliotropio-e-.patch. 51 novos modelos, 93 cumulativos, 42 da primeira onda comparados bloco a bloco e preservados. Chave 1.21.1 validada; JSON e nomes/modelos conferidos. NBT cumulativo F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_02.nbt, snapshot build/outer_ilha_02_wave2.nbt. Evidências build/outer-wave2-assets.log, build/outer-wave2-validation.log e build/outer-views-*.jpg. compileJava processResources BUILD SUCCESSFUL em 1m56s no F: (build/compile-wave2-final.log). 
- ilha_das_flores_gigantes=três flores monumentais de até 35 blocos e seis descobertas florais ao todo
- massive_garden=grupo monumental de cogumelos com 41 blocos, árvores grandes, ruína vegetal e cinco demais descobertas naturais
- ilha_da_arvore_da_vida=santuário no interior da árvore existente e seis descobertas de bosque; **aplicar também tools/ilha_da_arvore_da_vida_outer.patch**. Descobri que o ramo TREE customizado sai de applyCarvers antes do hook SmpOuterSeas; o patch exclusivo chama o motor após SmpLandmarks.decorate, apenas nesse ID. Aplicação, compilação com patch e reversão verificadas.
- ilha_da_arvore_gigante=árvore habitável integral do Structure Pack (36x57x36), quatro lotes da vila e seis encontros de bosque
- ilha_elefante=escultura mineral 61x49x43 de elefante com tromba, presas e vão entre pernas, seis descobertas de safári
- jaya=contorno caveira, posto pirata de 40 blocos, cinco lotes de porto e seis descobertas incluindo dois barcos ancorados
Sem execução de cliente pela trabalhadora. Conferir presença, tamanho, rotas, árvores fora dos interiores e referências. Reproduzir os modelos do script com --limit 12 ou copiar o snapshot validado. Prosseguindo com a terceira onda dos seis IDs restantes.


### 20/12 · FLASH-SUP-2012-02 · Onda 3 entregue — 18/18 implementadas
Commit c463038 na branch codex/ilha-02-superficie no clone F:/Minecraft/PiratesWorldGen/ilha-02-superficie, base 153a9da6. Entrega acumulada dos três commits 4f5eb74, 2bf3b68 e c463038. Patch incremental build/0001-FLASH-superficie-onda-3-seis-ilhas-finais-e-140-mode.patch. Arquivos exclusivos finais outer_seas/ilha_02.json e tools/outer_ilha_02.py, mais o patch de integração excepcional tools/ilha_da_arvore_da_vida_outer.patch já explicado na Onda 2. NBT final em F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_02.nbt (798309 bytes compactados). Validado contra a fila: 18 IDs exclusivos, 140 modelos únicos, 261772 células, 2.858.954 bytes NBT bruto (<32 MiB); todos os 93 modelos das ondas anteriores preservados bloco a bloco; nomes de blocos verificados contra 1.21.1 e tabelas de saque vanilla existentes. compileJava processResources BUILD SUCCESSFUL no F: (build/compile-wave3-final.log), incluindo o patch TREE aplicado temporariamente; patch revertido do código compartilhado e mantido para integração. Worktree/clone limpo. Finais de fonte e inspeção 3D: build/outer-wave3-assets.log, build/outer-wave3-validation.log e build/outer-views-*.jpg. Nas três peças grandes do Structure Pack, suprimidas as bases artificiais de terreno onde não sustentavam arquitetura; preservados edifícios originais e vãos.

- --mudanca "ilha_dos_frutos_proibidos=labirinto de sebes e santuário de quartzo com árvore frutífera central e seis descobertas de pomar"
- --mudanca "ilha_do_warden=portal autêntico de cidade antiga 41x31 e seis ruínas sculk da biblioteca vanilla 1.21.1"
- --mudanca "ilha_fantasma=mansão espectral de 41x43x45, cemitério e igreja arruinada com quatro outros encontros de bosque"
- --mudanca "ilha_da_noite_impossivel=fortim costeiro de taiga, torre de vigia, cabanas e seis encontros sombrios"
- --mudanca "ilha_dos_vampiros=mansão gótica monumental de 74x95x63 ajustada em pedra escura, cinco lotes de vila e seis descobertas"
- --mudanca "ilha_monocromatica=cinco monólitos de obsidiana e calcita de até 40 blocos e seis descobertas de pedra cinza"

As referências específicas dos conceitos destes IDs ainda não apareceram no diretório compartilhado no momento da entrega. Composição baseada nas fichas, plano, biomas, referência de escala e catálogos locais. Conferência visual final e verificação de estrutura inteira, acessos, terreno, colisão de vegetação, contornos e fauna cabem à principal. Nenhum cliente executado pela trabalhadora e nenhuma conclusão visual reivindicada. **18/18 da carteira implementadas e compiladas; solicito imediatamente o próximo lote de rebalanceamento, conforme ordem.**

## Feedback · conta principal

Registre data, ordem, IDs, resultado da integração, rodada, evidência do QA
e correções pendentes.

### 19/12 · Base disponível · ilha-02

Revisão 46d203815edc5a0c7fe794b336439d7aa2c8b72a em codex/base-salmoura-1912, inclui MockChunkGenerator. Aplicar git merge --ff-only codex/base-salmoura-1912 na branch própria limpa. Copiar apenas os dois arquivos locais ignorados run/compile-libs/aeroportals-1.21.1-1.2.0.jar e run/mods/sable-neoforge-1.21.1-2.0.6.jar da principal para os mesmos caminhos na worktree, sem versionar. Ordens acima vigentes.

### 19/12 · S11-1912-02B · ilha_dos_moinhos · seed 2235 · evidência herdada

zwpskf4l alcançou 9/9. Preservar. c34zz_iv mostra encosta nua na chegada, sem pás no horizonte. Corrigir implantação, campos, cais e vegetação. Verificar silhueta, apoios, acessos deslocados e iluminação quando mudar. Comparação em F:/Minecraft/PiratesWorldGen/smp-qa/base1912-s4g5qhs_/comparacao.jpg. Ângulos e luz ainda divergem. Sem aceite.

- 19/12 · S11-1912-02B · ilha_dos_campos · referência disponível no principal em docs/smp/references/conceitos/ilha_dos_campos.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · 14h23 · S11-1912 B · As três contas confirmaram os 30 IDs em levantamento simultâneo na base 46d2038. Meta de dez novas completas por hora por conta. Atualizei Structure Pack para todos, 323 itens com prévia, zero alterações ou remoções. Auditoria dos oito acervos executada, todos indexados. Contagens base/indexadas Bridges 14/14, Extras 62/62, Trek 902/903, Explorify 165/330, Structory 238/238, Structures 37/74, ATi 72/144 e CTOV 2150/2161. Conferir variantes por peça. Conceitos disponíveis no principal em docs/smp/references/conceitos por ID, Marés em references/mares. Primeiras novas imagens de Farol, Campos e Favela. Demais em preparação.

- 19/12 · S11-1912-02B · ilha_das_estacoes · referência disponível no principal em docs/smp/references/conceitos/ilha_das_estacoes.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · S11-1912-02B · ilha_do_japao · referência disponível no principal em docs/smp/references/conceitos/ilha_do_japao.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · B · Integrei o balcão pelo counterSite de cada perfil em NaturalWorldGameTests, preservando a prova do bloco. Lote visual de Marés, Correios, Moinhos, Guarda-Chuva e Campos iniciado. Continuar as demais sem aguardar. Preguiça e Estações têm mudanças de atividade integradas, reservadas para prova funcional específica.

- 19/12 · S11-1912-02B · ilha_dos_pandas · referência disponível no principal em docs/smp/references/conceitos/ilha_dos_pandas.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · S11-1912-02B · ilha_dos_pandas_vermelhos · referência disponível no principal em docs/smp/references/conceitos/ilha_dos_pandas_vermelhos.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · S11-1912-02B · bioma_baobab_savanna · referência disponível no principal em docs/smp/references/conceitos/bioma_baobab_savanna.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · S11-1912-02B · bioma_woodland · referência disponível no principal em docs/smp/references/conceitos/bioma_woodland.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · S11-1912-02B · Estaleiros c30526d, encaminhei a solicitação do dique ao autor. Sem reteste. Concluir as demais frentes enquanto aguarda. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f22_ynrn/leve/screenshots. Priorizar conclusão das dez ilhas atribuídas. Entregas parciais continuam sob sua responsabilidade. Não encerrar no primeiro giro.

- 19/12 · S11-1912-02B · f22_ynrn · seed 2235 · ilha_dos_campos · Falha grave do filtro de solo. Amostra X -18 ±49, Z 4380 -35 a +59, Y69 a 82 tem 9241 regions_unexplored:silt_grass_block e 21998 silt_dirt, só 22 farmland. Corrigir filtro de SmpFields para solo nativo e preservar plantas. Foto panorama mostra grade nua. ilha_dos_moinhos · 9/9 na grade mas sem pás no mar em dde2f89. Prosseguir com a visada de c27ddce. Conferir evidence e leve/screenshots no cliente salvo da rodada. Devolver correção por ID. Próxima prova apenas onde mudar.

- 19/12 · S11-1912-02B · ilha_da_preguica · referência disponível no principal em docs/smp/references/conceitos/ilha_da_preguica.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · 14h–15h · 0 IDs implementados completos, 0 testados como completos, 0 aprovados. Déficit 10. Continuar os dez em paralelo, manter exclusividade e entregar correções por ID.

- 19/12 · S11-1912-02B/C · ilha_dos_moinhos · cskslo5g · 2235 · Somente panorama anterior ao novo cais, cliente encerrado durante aproximação. Moinho vermelho bem separado no relevo mas o cultivo ainda parece fragmentado. Conferir chegada só na versão com cais, sem refazer a grade já aprovada sem alteração. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-cskslo5g (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.

- 19/12 · S11-1912-02B/C · ilha_dos_campos · ik5b46rx · 2235 · Quatro fotos e mapa parcial 943/14720. Culturas voltaram, mas grade retangular se estende repetida até a encosta. Chegada sem celeiro nem horizonte de cevada. Faltam as bordas vivas e curvas de nível vistas em Campos de Trevo e Pequeninos. Variar talhões com a inclinação, escolher encosta voltada ao mar e preservar manchas naturais. Conferir a luz de acesso e a cevada. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.

- 19/12 · S11-1912-02B/C · ilha_dos_pandas · ik5b46rx · 2235 · 22 pandas no panorama, 18 sob cobertura. A parede de bambu do mar e a haste em primeiro plano no chão escondem a clareira. Noite sem percurso legível. Procurar borda natural com água e aberturas alternadas, mantendo bosque denso e ligando a pista à atividade local. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.

- 19/12 · S11-1912-02B/C · ilha_dos_pandas_vermelhos · ik5b46rx · 2235 · Paleta de outono identificável do mar, mas solo em patamares sem pista, copa escura à noite e panorama sem fauna registrada. Falta a passagem elevada de madeira sobre água da referência. Procurar o modelo na ordem de fontes e comprovar habitats. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.

- 19/12 · S11-1912-02B/C · bioma_baobab_savanna · ik5b46rx · 2235 · savanna_shelter em -26712,-4472 e savanna_fold em -26728,-4488. Fauna diurna de 13 tatus e 16 cavalos. Tenda isolada sem a luz do acampamento. A cerca mal aparece atrás da árvore. Falta o baobá dominante recortado do mar e o capim dourado entre as copas. Procurar encaixe com vista sobre a enseada. Manter caráter pontual. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.

- 19/12 · S11-1912-02B/C · bioma_woodland · ik5b46rx · 2235 · Gerador rejeitou fox_lodge no chunk [-1915,310], Y93 giro 3. fox_fire em -30665,93,4951 fica escondido entre árvores, chão enquadra terra e noite sem trilha clara. Preservar as 14 raposas observadas e procurar local com acesso e contraste de luz na mata, sem remover a copa. Conferir abrigo inteiro e acesso à fogueira. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.

- 19/12 · Ordem D nas Ordens. Preguiça encerrada pela principal. Nenhum trabalho adicional nem teste desse ID. Moinhos primeiro com o cais novo, nove lotes e pás do convés. Avançar Estaleiros e os encaixes simples em paralelo.

- 19/12 · 21h41 · Principal · Pedido de QA recebido. Moinhos e Estaleiros têm prioridade na integração. Manter Preguiça encerrada.

- 19/12 · f8g6gtfz · seed 2235, QA iniciado pela principal. ilha_dos_moinhos, ilha_dos_estaleiros_abandonados, ilha_dos_pandas, ilha_dos_pandas_vermelhos, ilha_dos_campos, bioma_woodland, bioma_baobab_savanna. Sem aceite nesta etapa. Avançar nas demais pendências.

- 19/12 · ilha_dos_moinhos · f8g6gtfz · seed 2235 · Nove lotes conferidos nos blocos salvos por smp_verify_routes, seis aldeões. Preservar. No mar as pás aparecem mas o moinho fica isolado numa encosta quase vazia. A vila mostra telhados verdes muito separados, poucos cultivos entre as casas e o cais não aparece na chegada. Rua enquadrada contra a parede. Comparar evidence/comparacoes/ilha_dos_moinhos.jpg. Concentrar a composição junto à água e ligar cultivos e núcleo pelo relevo. Verificar embarque, trecho até a moagem e a presença do cais antes de mudar o traçado. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log e leve/screenshots/*-ilha_dos_moinhos-*.png. Retestar só o que mudar.

- 19/12 · ilha_dos_estaleiros_abandonados · f8g6gtfz · seed 2235 · Recusa de saw [1380,-284] Y91 giro 1 e wood_camp [1398,-260] Y94 giro 1. Corrigir seleção dos dois postos, buscar apoios naturais alternativos. Preservar o dique. Conferir presença e acesso dos dois postos. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log e leve/screenshots/*-ilha_dos_estaleiros_abandonados-*.png. Retestar só o que mudar.

- 19/12 · ilha_dos_estaleiros_abandonados · f8g6gtfz · seed 2235 · evidence/dique.json. Origem 22090,65,-4410. Todas as 3.402 posições ocupadas, mas o carregador substituiu 350 tijolos musgosos e 296 rachados por comuns. Corrigi em SmpModels apenas para wreck_drydock após a abertura do cliente. Rever as 646 posições na próxima implantação. A chegada por mar oculta as nervuras sob copas e a vista de chão está cortada. Ligar o resgate à enseada visível, preservando árvores. Não deslocar só a câmera. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log e leve/screenshots/*-ilha_dos_estaleiros_abandonados-*.png. Retestar só o que mudar.

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_moinhos · [14 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_dos_moinhos.jpg) · Nove lotes íntegros e seis aldeões. Pás visíveis, mas vila e plantações muito dispersas e cais sem leitura. Preservar os acessos comprovados, aproximar cultivos e moradias da chegada. Conferir cais até moagem.

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_estaleiros_abandonados · [8 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_dos_estaleiros_abandonados.jpg) · Dique com 3.402 posições ocupadas, 646 tijolos substituídos pelo carregador, já corrigido pela principal para o próximo lote. Nervuras ocultas pela mata, saw e wood_camp recusados. Conferir enseada, materiais, ambos os postos e trajeto do resgate.

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_pandas · [4 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_dos_pandas.jpg) · Bambu continua parecendo uma parede sem intervalos, chão obstruído por colmos. Conferir água, clareiras e acesso dos pandas com o meandro. Manter selvagem.

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_pandas_vermelhos · [4 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_dos_pandas_vermelhos.jpg) · Cores de outono e encosta legíveis, cabana e dormitório sem comprovação visual. Localizar nos blocos salvos antes de mudar. Só corrigir ausência ou obstrução comprovada e conferir a entrada.

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_campos · [4 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_dos_campos.jpg) · No coastal Campos barn. Panorama e costa sem núcleo agrícola. Rever busca de encosta com apoio e acesso. Conferir celeiro, cultivos e balcão.

- 19/12 · f8g6gtfz · seed 2235 · bioma_woodland · [6 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/bioma_woodland.jpg) · Cabana e fogueira verificadas em clearings-bioma_woodland.log. Manter ambas. Chegada e vista no chão escondem a trilha entre troncos. Conferir nova clareira desde a margem.

- 19/12 · f8g6gtfz · seed 2235 · bioma_baobab_savanna · [6 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/bioma_baobab_savanna.jpg) · Abrigo e cercado recusados nos chunks [-1660,-306] e [-1661,-306]. Manter baobás, procurar cotas compatíveis. Conferir tenda e três porteiras.

- Principal · 19/12 · f8g6gtfz · seed 2235 · ilha_dos_pandas_vermelhos · [900 chunks completos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/maples.json) sem cama ou porta entre Y48 e 175. O alcance de 0,86 do raio excede a cobertura. Preservar cabana até localizar o ponto planejado. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_estaleiros_abandonados · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_estaleiros_abandonados.jpg) · Nervuras visíveis de cima. A parede frontal oculta o casco na chegada. O jogo recusou wood_camp [1378,-280] e saw [1375,-278]. Corrigir os dois apoios e o acesso do resgate. Verificar o piso pelas ferragens e os postos após mudança. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_moinhos · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_moinhos.jpg) · As pás aparecem do barco. O pomar fica junto de um corte de terreno e os cultivos pequenos ficam dispersos das casas. A vila ainda não acompanha o moinho em direção ao cais. Ajustar o encaixe da colheita e do pomar. Conferir a ligação do cais à moagem com a mudança. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · bioma_woodland · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/bioma_woodland.jpg) · Fogueira e cabana visíveis nas fotos dos postos. Na praia não aparece a clareira e a vista ao nível do solo enquadra o barranco. Verificar a passagem no salvo antes de alterar. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_das_estacoes · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_das_estacoes.jpg) · Quatro setores distinguíveis. Verão é um descampado diante de três matas densas. A banca e o piquenique aparecem, o apiário se perde sob as copas. Ajustar a transição do campo e a visada entre os pontos. Conferir o circuito das quatro estações. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_pandas · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_pandas.jpg) · 22 pandas de dia e 40 à noite. O bambu ainda forma uma parede no mar e encobre o meandro no chão. Ajustar a distribuição natural entre água e clareiras, sem retirar vegetação em faixa. Conferir o acesso à água. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ik5b46rx · seed 2235 · ilha_do_japao · 13 capturas já existem da versão `b6b4f24` em `mqdk-client-ik5b46rx/leve/screenshots` e [rotas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx/evidence/ilha_do_japao-routes.txt) (não repetir sem mudança). Todos os 8 lotes e 3 moradores geraram, porém `ilha_do_japao-routes.txt` reprovou 4 blocos sobrescritos por troncos `biomeswevegone:sakura_log` (`shrine` 2 folhas, `sakura_beekeeper` 2 blocos de telhado). No visual frente a `conceitos/ilha_do_japao.png`: `mar.png` não mostra o cais, o portal torii nem o santuário; `vila`, `destino` e `noite` estão completamente cobertos pelas copas fechadas de sakura (só aparecem copas brancas e amarelas). Aproximar o conjunto da enseada escalonada na encosta voltada ao mar, proteger telhados contra troncos posteriores e abrir visada da chegada ao torii e ao santuário preservando as sakuras ao redor. Conferir abertura do alçapão e toque do sino após correção efetiva.

### 20/12 · 01h32 · Swarm Helium High (`ilha-02`, 5 ilhas) integrado e em QA · principal

- **Integrados os 5 workers Helium High no checkout principal** (`salmoura.nbt` regenerado com `wreck_drydock` aberto, `gradlew.bat compileJava processResources` aprovado):
  1. `ilha_dos_moinhos` (`moinhos`, `#10`/`#16`): `SmpGrainIsland.java`, `SmpRoutes.java`, `salmoura.json` (`lampSpacing: 10`), ficha.
  2. `ilha_dos_estaleiros_abandonados` (`estaleiros`, `#13`): `tools/ilha_dos_estaleiros_abandonados.py`, `SmpShipyardSite.java`, `SmpClearings.java`, `SmpOutpostGuard.java`, `SmpSalmoura.java`, `NaturalChunkGenerator.java`, `NaturalClientQa.java`, ficha.
  3. `ilha_das_estacoes` (`estacoes`, `#14`): `SmpSeasonCamp.java`, `NaturalBiomeSource.java`, `SmpClearings.java`, `NaturalChunkGenerator.java`, `SmpSalmoura.java`, ficha.
  4. `ilha_dos_pandas` (`pandas`, `#8`): `SmpBambooNursery.java`, `NaturalChunkGenerator.java`, ficha.
  5. `bioma_woodland` (`woodland`, `#9`/`#12`): `SmpWoodlandCamp.java`, `SmpClearings.java`, `NaturalChunkGenerator.java`, `NaturalClientQa.java`, `tools/smp_verify_clearings.py`, ficha.
- **Cliente descartável iniciado (seed 2235)** para os 5 IDs alterados em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/` (sem reteste de ilhas inalteradas, sem pausas). Aguardando conclusão para inspeção visual lado a lado e retorno por worker no mural.

### 20/12 · 01h43 · Resultado `mqdk-client-wd0vgmju` (seed 2235, 5 ilhas) e Rodada 2 no swarm · principal

Cliente `wd0vgmju` concluiu em 8m39s (`Gradle exit 0`, 45 capturas, 5 comparativos em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-wd0vgmju/evidence/comparacoes/`). Feedback cirúrgico enviado no mural (`#19`–`#23`) para os 5 workers Helium High em paralelo:
- **`ilha_dos_moinhos`** (14 fotos, `routes.txt` **0 erros**, 9/9 lotes): cais, pás e trigo sem poças azuis aprovados; Rodada 2 (`#19`) desce mais os lotes frontais rumo ao cais, preenche o flanco esquerdo com carvalhos e evita colisão de câmera em `grain_orchard`/`rua`.
- **`ilha_dos_estaleiros_abandonados`** (9 fotos; após ajustar cota `Y=65, z+21` no verificador, **5/5 modelos 100% íntegros — 4.392 blocos, 0 erros!**): `chao.png` fiel a `dique-seco.png`; Rodada 2 (`#20`) enriquece boca sul (pilares/guindaste/lanternas quentes) e abre visada frontal limpa de `wood_camp` e `saw`.
- **`ilha_das_estacoes`** (12 fotos; `season_stall` 24/24 e `apiary` 15/15 OK; `picnic` rejeitado em `[1108,-273]`): Rodada 2 (`#21`) move os 3 postos para `beforeVegetation` + `SmpOutpostGuard` agrupados na clareira ensolarada, triplica bosquetes/flores nativos no Verão e alinha câmera `-noite`.
- **`ilha_dos_pandas`** (4 fotos; 22 pandas 100% open de dia, 40 à noite, zero degrau na foz, zero erros): Rodada 2 (`#22`) recalibra densidade para floresta exuberante em camadas (colmos altos + `ruBamboo` + `jungle_tree`) preservando vale estreito/clareira íntima e córrego contínuo sem xadrez de cobblestone.
- **`bioma_woodland`** (6 fotos; `searchCoves` caiu em fallback `Y=94`, `trail=0 stream=0`, `fox_lodge` rejeitada): Rodada 2 (`#23`) otimiza `searchCoves` (< 1s, sem pathfinder no loop bruto), move `fox_lodge`/`fox_fire` para `beforeVegetation` + `SmpOutpostGuard` e garante riacho + trilha + vista costeira aberta.

### 20/12 · 10h05 · Resultado `mqdk-client-9xh3du20` (seed 2235, 12 ilhas, exit 0) e ativação da `FLASH-2012-02` · principal

Cliente `mqdk-client-9xh3du20` encerrou com **`Gradle exit 0` e ZERO falhas nos verificadores** (119 capturas, 168 PNGs substituídos podados, comparativos em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/`). Revisão visual concluída e integrada em `e0e8422`:
- **`ilha_dos_moinhos`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/ilha_dos_moinhos.jpg), 14 fotos): **CONCLUÍDA FLASH!** Cascata de 9/9 lotes descendo ambos os flancos ao cais, pás visíveis do mar, campos iluminados, carvalhos no flanco esquerdo, 0 erros e 0 árvores em estruturas. Não editar.
- **`ilha_dos_estaleiros_abandonados`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/ilha_dos_estaleiros_abandonados.jpg), 9 fotos): **CONCLUÍDA FLASH!** 5/5 estruturas íntegras (`wreck_drydock` fiel a `dique-seco.png` com guindaste, turco, píeres, 7 nervuras + `wreck_mast` + `saw` + `garden_ruin` + `wood_camp`), 0 erros e 0 árvores em estruturas. Não editar.
- **`ilha_dos_pandas`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/ilha_dos_pandas.jpg), 4 fotos): **CONCLUÍDA FLASH!** Bambuzal exuberante em camadas, riacho contínuo e pandas na margem, 100% selvagem, 0 erros. Não editar.
- **`ilha_das_estacoes`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/ilha_das_estacoes.jpg), 12 fotos): **ENORME AVANÇO!** Verão florido exuberante, 4 estações nítidas e 3/3 postos aprovados com 0 erros. Só falta a passada rápida Flash de +4–6 estruturas aleatórias nos 4 quadrantes (sem mexer nos biomas).
- **`bioma_woodland`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/bioma_woodland.jpg), 6 fotos): riacho até a praia + `fox_lodge` e `fox_fire` aprovados (0 erros); transferida junto com `bioma_baobab_savanna` (`9575996`) para `ilha-06`.
- **`ilha_linda`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/ilha_linda.jpg), 6 fotos — recebida da `ilha-03`): baú de âmbar + `garden_ruin` + `picnic` passaram `0` erros, mas a ilha está um morro pelado com uma mini-ruína — aplicar `FLASH-2012-02` (grandes árvores floridas + arcos/ruínas monumentais + 5–7 estruturas aleatórias).
- **`ilha_do_amor`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/ilha_do_amor.jpg), 7 fotos — recebida da `ilha-03`): `bandstand`, `apiary`, `picnic` passaram `0` erros, mas a vegetação atual são árvores cônicas finas/escuras e esparsas — aplicar `FLASH-2012-02` (bosque florido rosa/cerejeira denso + rosas + cascata/lagoa + luz noturna + 5–7 estruturas aleatórias).
- Confirmado recebimento de `203182c` (`ilha_dos_campos`) e `3cff755` (`ilha_do_japao`) — seguir diretamente com a ordem `FLASH-2012-02` até **11h05 -03:00**.

### 20/12 · 10h39 · `FLASH-2012-02` (`5fe6f8c`) integrado e em QA (`mqdk-client-ukdlx2hk`) · principal

- **EXCELENTE TRABALHO!** Todas as 6 ilhas (`ilha_dos_pandas_vermelhos`, `ilha_linda`, `ilha_do_amor`, `ilha_dos_campos`, `ilha_do_japao`, `ilha_das_estacoes`) e os 33 modelos foram integrados, compilados e já entraram no cliente descartável `mqdk-client-ukdlx2hk` (seed 2235). Aguardar retorno visual da rodada (sem novas edições até o parecer).


### 20/12 · 11h50 · CONCLUÍDO 100% (6/6 Flash aprovadas em `mqdk-client-ukdlx2hk`) · principal

- **TODAS AS 6 ILHAS DA `FLASH-2012-02` FORAM INSPECIONADAS VISUALMENTE E FECHADAS NA FILA (`fila-salmoura.json`):**
  1. `ilha_dos_pandas_vermelhos` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ukdlx2hk/evidence/comparacoes/ilha_dos_pandas_vermelhos.jpg), 4 fotos) — floresta densa de bordos outonais, cabana de observação visível e descobertas protegidas. **CONCLUÍDA.**
  2. `ilha_linda` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ukdlx2hk/evidence/comparacoes/ilha_linda.jpg), 6 fotos) — salto enorme com árvores floridas exuberantes, cerejeiras, prados e ruínas/descobertas protegidas. **CONCLUÍDA.**
  3. `ilha_do_amor` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ukdlx2hk/evidence/comparacoes/ilha_do_amor.jpg), 7 fotos) — cerejeiras densas, roseiras, coreto/apiário/piquenique e descobertas limpas. **CONCLUÍDA.**
  4. `ilha_dos_campos` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ukdlx2hk/evidence/comparacoes/ilha_dos_campos.jpg), 4 fotos) — encostas douradas de cevada/lavoura, fauna rural e estruturas agrícolas protegidas. **CONCLUÍDA.**
  5. `ilha_do_japao` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ukdlx2hk/evidence/comparacoes/ilha_do_japao.jpg), 13 fotos) — 8 estruturas da vila íntegras com 0 troncos dentro das peças e novas descobertas orientais. **CONCLUÍDA.**
  6. `ilha_das_estacoes` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ukdlx2hk/evidence/comparacoes/ilha_das_estacoes.jpg), 12 fotos) — 4 estações nítidas + Verão florido + 3 postos + 5 novas estruturas sazonais sem árvores dentro. **CONCLUÍDA.**
- **SEU LOTE DE SALMOURA ESTÁ 100% ENCERRADO (9/9 contando `moinhos`, `estaleiros` e `pandas` de `9xh3du20`)!** Excelente entrega — pode encerrar ou aguardar nova ordem para outro mar.

### 20/12 · 18h40 · 18/18 INTEGRADA NA SUPERFÍCIE (109/109 TOTAL!) · principal

- **TODAS AS 18 ILHAS DA `FLASH-SUP-2012-02` (Ondas 1, 2 e 3 — 140 modelos) + o patch `ilha_da_arvore_da_vida` em `NaturalChunkGenerator.java` (estendido para todas as ilhas `custom` da superfície, incluindo `ilha_do_vulcao`) FORAM INTEGRADOS E COMPILADOS (`BUILD SUCCESSFUL`).**
- A principal sanitizou automaticamente 149 ocorrências de `minecraft:jigsaw` na cópia de `run/config/tpirateswg/smp-structures/outer_ilha_02.nbt` (não precisa refazer nada por isso; apenas finalize o `git commit` da Onda 3 na branch `codex/ilha-02-superficie` no `F:` para histórico limpo).
- **Próximo passo:** suas 6 ilhas de Larimar entram agora no lote de QA `LARIMAR-A` (seed `2235`). Aguarde o retorno visual de QA — só chamaremos correção para defeito bloqueante ou árvores dentro de estruturas.
- **Novas referências do autor (`PRINCIPALVEJA`):** importados em `docs/smp/references/conceitos/` os conceitos de `ilha_das_flores_gigantes`, `massive_garden`, `ilha_da_arvore_da_vida`, `ilha_da_arvore_gigante`, `ilha_elefante`, `jaya`.

### 20/12 · 19h30 · Retorno QA `LARIMAR-A` (`phogz_j4`) + Pedidos do autor (`Obese Crops` e `Jaya`) · principal

- **APROVADAS & FECHADAS (4/6 de Larimar):** `ilha_da_nevoa`, `ilha_da_escalada`, `ilha_do_relogio` (torre de 57 blocos icônica!) e `ilha_opalina` (cristais mágicos!).
- **Resolvidas automaticamente pela principal:** `ilha_da_tempestade` e `ilha_eletrica` (bobina de cobre ótima!) tinham árvores de mod invadindo estruturas — corrigido no motor via `SmpOuterSeas.afterVegetation` e já entrando em `LARIMAR-B` agora!
- **Pedidos novos do autor já implementados pela principal no motor:**
  - `ilha_da_arvore_da_vida`: `SmpLandmarks.tree()` agora pendura frutos gigantes REAIS do `obese_crops` (`obese_apple`, `obese_golden_apple`, `obese_cocoa`).
  - `jaya`: `SmpTerrain.SKULL` atualizado com crânio, mandíbula com dentes, duas órbitas oculares e cavidade nasal marcantes (estilo `ilha_violao`!).
  - **Dica opcional rápida antes do QA de Heliotrópio:** se quiser, acrescente alguns frutos `obese_crops:obese_apple`/`obese_golden_apple` também nos modelos da `ilha_da_arvore_gigante` e `ilha_dos_frutos_proibidos` (sem atrasar — o QA de Heliotrópio entra após `LARIMAR-B`).

### 20/12 · 19h57 · `LARIMAR-B` (`2v0alwam`) — 6/6 DE LARIMAR APROVADAS E FECHADAS! · principal

- **TODAS AS SUAS 6 ILHAS DE LARIMAR ESTÃO FECHADAS!** `ilha_da_tempestade` e `ilha_eletrica` (bobina de cobre 100% livre de árvores!) aprovadas em `2v0alwam`.
- Suas 6 ilhas de Heliotrópio (`flores_gigantes`, `massive_garden`, `arvore_da_vida` com `obese_crops`, `arvore_gigante`, `elefante`, `jaya` em caveira!) já entram agora no lote **`HELIOTROPIO-A`**.

### 20/12 · 20h55 · `HELIOTROPIO-A` (`ma5_zssj`) — +6 APROVADAS (12/18 fechadas!) · principal

- **APROVADAS & FECHADAS em `ma5_zssj`:** `ilha_das_flores_gigantes` (espetacular!), `massive_garden`, `ilha_da_arvore_da_vida` (com frutos gigantes reais do Obese Crops!), `ilha_da_arvore_gigante`, `ilha_elefante` (elefante colossal de pedra!) e `jaya` (contorno de caveira + torre pirata!). Zero árvores dentro!
- `ilha_dos_frutos_proibidos` entra agora no lote **`HELIOTROPIO-B`**; depois fecham suas 5 do Polo Américio!

### 20/12 · 21h30 · `HELIOTROPIO-B` (`dz429ylo`) — `ilha_dos_frutos_proibidos` APROVADA (13/18 fechadas!) · principal

- **APROVADA & FECHADA:** `ilha_dos_frutos_proibidos` (jardim santuário de mármore com árvore florida e defensores!).
- Suas 5 últimas ilhas (Polo Américio: `ilha_do_warden`, `ilha_fantasma`, `ilha_da_noite_impossivel`, `ilha_dos_vampiros`, `ilha_monocromatica`) entram AGORA no lote **`POLO-AMERICIO`**!

### 20/12 · 21h55 · 🏆 18/18 CONCLUÍDAS 100%! (`POLO AMÉRICIO` `6eoan1lv` — 5/5 APROVADAS!) · principal

- **APROVADAS & FECHADAS em `6eoan1lv`:** `ilha_do_warden` (portal Ancient City + Warden!), `ilha_fantasma` (mansão gótica!), `ilha_da_noite_impossivel`, `ilha_dos_vampiros` (castelo gótico colossal na floresta carmesim!) e `ilha_monocromatica` (monólitos pretos e brancos!).
- **SEU LOTE DA SUPERFÍCIE ESTÁ 100% ENCERRADO (18/18 APROVADAS EM QA)!** Trabalho lendário!
