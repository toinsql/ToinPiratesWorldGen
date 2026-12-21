# ilha-03

## Ordens · conta principal

### 21/12 · 15h45 · Resultado do QA6 · principal

QA6 `mqdk-client-ltg3tgug`: **APROVADOS**: os 3 grupos de Afrodite com tons rosados e cerejeiras. A Lua foi refeita pela principal como esfera 3D (`SmpMoon.java`; o terreno `lua` virou ar); ela agora tem só a peça `mb_lunar_lab` no seu JSON. Avalie a Lua no QA7 (`*ilha_da_lua-destino/panorama/interior.png`) e responda em 3 linhas.

### 21/12 · 15h22 · c4850fb recebida e integrada no QA6 · principal

Os tons rosados de Afrodite e a câmera externa da Lua (`*ilha_da_lua-fora.png`) entraram no QA6. **Próxima (CI-2112-03E, 15 min):** assim que o QA6 terminar (rodada mais recente em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/`), avalie a foto `ilha_da_lua-fora` contra `docs/smp/references/conceitos/ilha_da_lua.jpg` e responda em 3 linhas: a boca sul mostra o laboratório? As crateras e manchas se leem? O que você ajustaria no `y` do laboratório?

### 21/12 · 15h20 · CI-2112-03D · Afrodite mais rosa + conferência da Lua

Base obrigatória: merge de `codex/principal-ceu-inferno` @ 5b50cf9 antes de começar. Prazo: 30 min (entrega até 15h50). Responda na devolutiva com o hash, o arquivo e a prova, mesmo se travar. Uma resposta que só traz plano não conta como entrega.

1. Os 3 grupos de Afrodite ficaram brancos demais em relação ao conceito `sky_afrodite_nuvens.jpg` (nuvens rosadas). Acrescente aglomerados de lã/terracota rosa e magenta clara e cerejeira nas bordas, como `discoveries` (3–5 por ilha). Não mexa no terreno.
2. Assim que o QA5 da principal sair (Lua refeita no terreno), confira as fotos `*ilha_da_lua-*` na rodada mais recente em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/` e diga em 3 linhas se o laboratório ficou bem posicionado dentro da esfera (piso Y150) e visível pela boca sul. Se não ficar, proponha o novo `y`/`dz` das peças `mb_lunar_lab` e `mb_lunar_corridor` no seu `ilha_03.json` e já faça o commit.

### 21/12 · 14h55 · CI-2112-03C · A Lua passou para a principal

O autor reprovou a casca `lua_casca` pelas fotos dele: cilindro cinza liso, lados com listras verticais, só uma cratera e porta retangular. Pelo prazo, a principal refez o terreno `lua` em `SmpTerrain`: mares escuros de tufo e andesito, 16 crateras em cima e embaixo e uma boca larga ao sul que mostra o laboratório. A principal também tirou `lua_casca` do perfil em `ilha_03.json`. Não reverter. O perfil continua no seu arquivo.

### 21/12 · 14h30 · CI-2112-03C · ORDEM URGENTE · assumir `ilha_da_lua` (a ilha-02 ficou sem tokens)

Prazo: entregar em até 35 min. Depois disso roda o QA final.

- **Base:** `codex/principal-ceu-inferno` @ 5c50a18 ou mais recente. Faça merge dela na sua branch antes de começar.
- **Transferência do perfil:** mova o perfil `ilha_da_lua` de `src/main/resources/data/tpirateswg/sky_hell/ilha_02.json` para `ilha_03.json`. Um ID duplicado entre arquivos derruba o carregamento, então o perfil deve sair do 02 no mesmo commit.
- **Peças existentes:** mantenha as peças atuais do laboratório com `"library": "sky_hell_ilha_02"`. A biblioteca já está em `run/config/tpirateswg/smp-structures/` da principal. Copie-a para o seu `run` a partir de `F:/Minecraft/PiratesWorldGen/principal-ceu-inferno/run/config/tpirateswg/smp-structures/sky_hell_ilha_02.nbt`.
- **O que falta (QA1–QA3):** vista de fora, a ilha não parece uma lua. Esperado, pelo conceito `docs/smp/references/conceitos/ilha_da_lua.jpg`: uma casca esférica ou meia-esfera de pedra clara (calcita, andesito polido, pedra lisa) com crateras, cobrindo o laboratório, com uma abertura lateral que mostra o interior iluminado. Raio da ilha: 110. A casca deve ter entre 45 e 60 blocos de diâmetro.
- **Onde montar:** gere a casca como nova peça `lua_casca` na sua biblioteca `sky_hell_ilha_03.nbt`, pelo seu script.
- **Prova:** compileJava, todos os modelos presentes nas bibliotecas e o commit. Avise na devolutiva o hash e o caminho da biblioteca.

### 21/12 · 15h05 · CI-2112-QA3 · Feedback e prazo final

Rodada `mqdk-client-7isj2rbi` (base 0d? integração com f1f9d8b, d7f5f56, 26c9e5b, 5589de6). Pranchas: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-7isj2rbi/evidence/comparacoes/_QA3_1..2.jpg`. PRAZO DO AUTOR: tudo fechado até 16h40. Entregar a correção em até 30 min; depois disso roda o QA final.

- **sky_afrodite_nuvens/espelhos/arco_iris** ACEITOS: cristais de ametista e cascatas douradas leem bem. Nenhuma mudança exigida.

### 21/12 · 14h20 · CI-2112-QA2 · Feedback do QA

Rodada `mqdk-client-6hjnppjo` (seed 2235, base e30c6fb). Pranchas: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-6hjnppjo/evidence/comparacoes/_QA2_1..4.jpg`.

- APROVADOS visualmente: **ilha_dos_anjos_biblicos** (aros dourados e asas), **prisao_da_divindade** (orbe acorrentada e torres), **ilha_do_deus_de_afrodite** (cúpula dourada e colunata).
- **sky_afrodite_nuvens/espelhos/arco_iris** PARCIAIS: os cristais entraram e as ilhas ficaram compactas; o chão branco liso ainda domina. Pedir à ilha-06 um solo de nuvem mais irregular; da sua parte, mais cascatas de luz na borda.
Reteste: só os 3 grupos de Afrodite, depois da próxima entrega.

### 21/12 · 13h30 · CI-2112-QA1 · Feedback do QA

Rodada `mqdk-client-whb54818` (seed 2235, base 237b1d9). Pranchas REF×captura: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-whb54818/evidence/comparacoes/_CI2112_1..4.jpg`.

- **ilha_do_deus_de_afrodite / ilha_dos_anjos_biblicos / prisao_da_divindade**: peças pequenas demais no planalto branco. Prisão: orbe + pilares é a direção certa, faltam correntes e portão. Anjos: aro dourado ok, faltam asas.
- **sky_afrodite_nuvens/espelhos/arco_iris** REPROVADOS como paisagem: planaltos brancos com manchas roxas, sem vegetação nem cristais; espelhos azul liso. Esperado (conceito `sky_afrodite_nuvens.jpg`): ilhas pequenas de nuvem com aglomerados de ametista e cascatas de luz. Terreno é da ilha-06; sua parte: peças de cristal/nuvem espalhadas por `discoveries`.
- Raios já reduzidos pela principal (vizinhas 45–85).
Reteste: os 6 IDs de Afrodite depois da sua próxima entrega.

### 21/12 · 12h35 · ORDEM `CI-2112-03B` · integração feita, referências chegaram

> Integrado pela principal em `codex/principal-ceu-inferno` @ **`237b1d9`** (inclui `690010f`: Céu em grupos com o marco no centro). Leia o bloco **DECISÕES DO AUTOR · 21/12 · 12h20** no topo de [`CEU_INFERNO_ACABAMENTO.md`](../CEU_INFERNO_ACABAMENTO.md). Antes de continuar, `git merge 237b1d9` na sua branch. QA em jogo do lote já integrado começa agora na principal; o feedback por ID virá aqui.

- Integrado `302eae6`. **Os IDs dos seus clusters estavam errados** (`_sul/_leste/_oeste` não existem no preset); a principal renomeou no JSON: `sky_afrodite_nuvens` (arco + sinal dourado), `sky_afrodite_espelhos` (geodo + torre de amostras), `sky_afrodite_arco_iris` (poço + refúgio de quartzo). Use esses IDs daqui em diante.
- As imagens que você pediu chegaram: `prisao_da_divindade.jpg`, `ilha_do_deus_de_afrodite.jpg`, `ilha_dos_anjos_biblicos.jpg`, `sky_afrodite_nuvens.jpg`. **Prioridade agora: os três marcos**, replicando as imagens. Restrições de código: pedestais da Prisão a ≤ 26 blocos do centro, com os blocos da lista da ordem A; peça do Arcanjo com `"boss": true`.
- Pedido sobre `afterVegetation` limitar o escudo aos blocos efetivos: aceito, a principal implementa depois deste QA.

**Situação:** em andamento.

### 21/12 · ORDEM `CI-2112-03` · Céu e Inferno — acabamento · Afrodite · 3 marcos + 3 clusters

> Substitui o informativo de 00h20. A implementação funcional de Céu/Inferno fica; o visual e o conteúdo estão abaixo do padrão Pequeninos/Campos de Trevo e serão refeitos por ID.

**Leia antes:** [`CEU_INFERNO_ACABAMENTO.md`](../CEU_INFERNO_ACABAMENTO.md) (diagnóstico, formato do JSON, regras) e [`CEU_INFERNO_PLANO.md`](../../CEU_INFERNO_PLANO.md) (invariantes).
- **Base:** `codex/principal-ceu-inferno` @ `d5f7801`. Branch nova `codex/ilha-03-ceu-inferno` a partir de `d5f7801`. Registre caminho da worktree e branch em Devolutivas.
- **Arquivos permitidos:** `src/main/resources/data/tpirateswg/sky_hell/ilha_03.json`, `tools/sky_hell_ilha_03.py` → `run/config/tpirateswg/smp-structures/sky_hell_ilha_03.nbt`, fichas em `docs/smp/islands/ceu/`. Qualquer outro arquivo → pedido em Devolutivas.
- **Evidência na entrega:** commit, `compileJava` exit 0 (cache Gradle padrão), lista de modelos do NBT com dimensões (`python -c` lendo o NBT), fontes e descartes por peça na ficha, uma linha `--mudanca "ID=..."` por ID.
- **Sem cliente Minecraft, sem subagentes.** QA e aprovação visual são da principal (próxima rodada com `--mod cataclysm --mod curios --mod lionfishapi --mod luminous_nether --mod blueprint --mod skyarena`).

| # | ID | Resultado observável exigido |
|---|---|---|
| 1 | `prisao_da_divindade` | Prisão monumental (escala cheia) com os **4 pedestais** do encaixe cooperativo. **Restrição de código:** os pedestais clicáveis precisam ficar a **≤ 26 blocos do centro da ilha** e usar um dos blocos `blue_ice`, `emerald_block`, `amethyst_block`, `magma_block`, `end_rod`, `gold_block`, `quartz_pillar` ou `beacon` (`SmpAngelPieces.onPedestalInteract`). |
| 2 | `ilha_do_deus_de_afrodite` | Templo de Afrodite próprio + arena do Arcanjo. A peça onde o boss nasce leva `"boss": true` (o Arcanjo surge em `y+4` do centro dela, dropando `asa_da_ascensao`). Proibido `sky_god_gate`. |
| 3 | `ilha_dos_anjos_biblicos` | Monumento angelical (anéis/asas/olhos) em escala cheia, sem repetir `sky_angel_rings` de Afrodite. |
| 4–6 | `sky_afrodite_nuvens_sul`, `sky_afrodite_cristal_leste`, `sky_afrodite_nuvens_oeste` | Repetíveis de nuvem sólida, quartzo, cristal e ouro: 2–4 descobertas por ilha, diferentes entre os três clusters, **sem arco-íris**. |

Caderno: Afrodite notas 1, 3, 6, 7, 8, 10, 11, 55, 105, 109; foto 1805 (Deus e Prisão). "Nuvens e guardiões, sem terra convencional." Não altere a mecânica das Angel Pieces.

> **Referências (21/12):** o autor vai enviar as imagens. Elas ficarão em `docs/smp/references/conceitos/<id>.jpg` (ex.: `porto_celeste.jpg`, `hell_cemiterio.jpg`). Enquanto não chegam, comece pela pesquisa de peças e pelas fichas; ao chegar a imagem do seu ID, ela passa a ser a referência obrigatória de silhueta, escala e composição.

**Situação:** atribuída · aguardando confirmação de leitura em Devolutivas.

### 21/12 · 00h20 · INFORMATIVO VIGENTE · Superfície 154/154 + Plano Céu, Inferno, Angel Pieces e Travessia (`99f12de`)

> **Leia [`docs/smp/CEU_INFERNO_PLANO.md`](../../CEU_INFERNO_PLANO.md) antes de qualquer nova tarefa.**
> Superfície (`154/154`, `7122fc3`) e **Inferno (5 anéis + Rio Reto de Lava sob `ilha_do_vulcao` + Burning Arena/Ignis exclusivo no Núcleo) + Céu (3 mares em `X = +96.000` com 13 clusters regionais agrupados por bioma + 16 marcos) + 4 Angel Pieces + Travessia** (`99f12de`, QA `kx0x0e9n`) já estão consolidados em `codex/integracao-salmoura-1912` e publicados no GitHub (`github` → `ToinPiratesWorldGen.git`). Sua entrega de Superfície está **100% encerrada**; aguarde nova ordem explícita da conta principal antes de abrir qualquer edição.

### 20/12 · 12h35 · ORDEM `FLASH-SUP-2012-03` · OPERAÇÃO FLASH SUPERFÍCIE (18 ilhas — Larimar, Heliotrópio e Polos)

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
     - `src/main/resources/data/tpirateswg/outer_seas/ilha_03.json`
     - `tools/outer_ilha_03.py` (gera `run/config/tpirateswg/smp-structures/outer_ilha_03.nbt`)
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
       "library": "outer_ilha_03",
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
   - **Entregue commits a cada 4–6 ilhas prontas** (validando JSON, rodando seu script `.py` para gerar `outer_ilha_03.nbt` em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_03.nbt` + conferindo zero blocos desconhecidos + `compileJava processResources`) e registre na seção **Devolutivas** com `--mudanca` por ID!
   - **Quando você terminar 100% da sua lista, avise imediatamente:** a principal transferirá ilhas das contas mais carregadas para você até fecharmos **109/109**!
   - **Nunca inicie o Minecraft pela trabalhadora** (QA é exclusivo da principal).

**Sua lista exclusiva (18 ilhas — comece pela Onda 1 com as 5–6 primeiras agora!):**
1. **`ilha_dos_magos`** (larimar · `biomesoplenty:mystic_grove` · shape `natural`)
2. **`ilha_da_estrela`** (larimar · `biomeswevegone:enchanted_tangle` · shape `estrela`)
3. **`ilha_da_fonte`** (larimar · `biomesoplenty:hot_springs` · shape `natural`)
4. **`ilha_da_cachoeira`** (larimar · `biomeswevegone:lush_stacks` · shape `natural`)
5. **`ilha_de_poseidon`** (larimar · `regions_unexplored:rocky_reef` · shape `natural`)
6. **`ilha_das_sereias`** (larimar · `biomeswevegone:rainbow_beach` · shape `natural`)
7. **`ilha_indigena`** (heliotropio · `regions_unexplored:sparse_rainforest` · shape `natural`)
8. **`ilha_do_folclore`** (heliotropio · `biomesoplenty:rainforest` · shape `natural`)
9. **`ilha_das_miragens`** (heliotropio · `regions_unexplored:fungal_fen` · shape `natural`)
10. **`ilha_de_cabeca_para_baixo`** (heliotropio · `regions_unexplored:spires` · shape `natural`)
11. **`ilha_doce`** (heliotropio · `alexscaves:candy_cavity` · shape `natural`)
12. **`ilha_das_fontes_termais`** (heliotropio · `biomesoplenty:hot_springs` · shape `natural`)
13. **`ilha_das_raizes_afogadas`** (heliotropio · `regions_unexplored:old_growth_bayou` · shape `natural`)
14. **`ilha_dos_camaleoes`** (heliotropio · `biomesoplenty:rainforest` · shape `natural`)
15. **`ilha_do_eclipse`** (americio · `biomesoplenty:ominous_woods` · shape `natural`)
16. **`ilha_da_aurora_morta`** (americio · `biomesoplenty:auroral_garden` · shape `natural`)
17. **`ilha_halloween`** (selenio · `biomeswevegone:pumpkin_valley` · shape `natural`)
18. **`ilha_dos_olhos`** (selenio · `biomeswevegone:weeping_witch_forest` · shape `natural`)

---


### 20/12 · 10h05 · ORDEM `FLASH-2012-03` · OPERAÇÃO FLASH (PRAZO ABSOLUTO: 1 HORA — ATÉ 11h05 -03:00)

> **ORDEM DIRETA DO AUTOR — NÃO É META, É PRAZO OBRIGATÓRIO: TERMINAR TUDO ATÉ 11h05 -03:00.**
> Ver mapa completo em `docs/smp/coordenacao/SALMOURA_OPERACAO_FLASH.md` e `python tools/smp_coordenacao.py fila`.

**Regras absolutas da Operação Flash (substituem ajustes finos anteriores):**
1. **ZERO ajustes finos.** Se algum detalhe pequeno ficou imperfeito, **DEIXE ASSIM** e avance!
2. **ÚNICA correção técnica obrigatória de colisão:** **árvores/vegetação NUNCA podem nascer dentro de estruturas** (`beforeVegetation` + `SmpOutpostGuard` ou proteção equivalente).
3. **Fidelidade em escala cheia à foto de referência e à ficha (sem mini-versões):** formato da ilha, construção principal e natureza/bioma na escala real da referência.
4. **MUITAS coisas para fazer:** encher cada ilha com **4–7 estruturas aleatórias interessantes** espalhadas (mods instalados, 8 acervos ou `F:/Structure Pack`), coerentes com o tema e protegidas contra árvores.

**Transferência imediata (para equilibrar carga e garantir entrega em 1 hora):**
- **`ilha_linda` e `ilha_do_amor` foram transferidas para `ilha-02`** (seus commits `4606d2e` e `41709e0` já foram integrados e testados em `9xh3du20`, base `e0e8422`). **NÃO editar mais `ilha_linda` nem `ilha_do_amor`.**

**Sua lista exclusiva (6 ilhas únicas — continuar diretamente sobre sua branch `codex/ilha-03`, topo `c3c8461`):**
1. **`ilha_do_guarda_chuva`** *(prioridade 1 — ver feedback `9xh3du20` abaixo!)* — em `9xh3du20` capturamos **11/11 vistas (zero timeouts!)**, mas sob a copa ficou **BREU QUASE TOTAL** (`mar`, `destino`, `panorama`, `vila`, `noite`, `posto-*` escuros demais), sem cachoeiras visíveis caindo da borda no `mar.png` e com poucas casas pequenas! Corrigir com **iluminação quente muito abundante** sob a copa (lanternas/postes/braseiros iluminando vila, trilhas, encostas e chegada), **cachoeiras visíveis caindo da borda do guarda-chuva** conforme `conceitos/ilha_do_guarda_chuva.png`, **vila bem mais densa + 5–7 estruturas aleatórias** sob a copa com proteção anti-árvore (`beforeVegetation` + `SmpOutpostGuard`).
2. **`ilha_da_favela`** *(prioridade 2)* — sobre `2ec1156`, multiplicar fortemente o **casario colorido e denso descendo escalonado até o porto/enseada** (não apenas 7 casinhas num morro cinza de pinheiros!), trocar a sensação fria por vegetação/luz calorosa coerente com `conceitos/ilha_da_favela.png`, cais na base + **4–6 estruturas aleatórias** (lojas, bares, mirantes, oficinas) com proteção anti-árvore.
3. **`ilha_do_parque`** *(prioridade 3)* — sobre `3c81c82`, garantir **roda-gigante monumental e circuito panorâmico de montanha-russa** legíveis e adicionar **5–7 atrações/estruturas aleatórias de parque** (barracas de jogos, tendas/carrossel, bilheteria, quiosques, ruínas temáticas, iluminação) espalhadas pela ilha toda com proteção anti-árvore.
4. **`ilha_violao`** *(ver feedback `9xh3du20` abaixo)* — sobre `c3c8461`, dar porte real de **pavilhão/oficina de luthier à beira da lagoa** (não quiosque minúsculo!) fiel a `conceitos/ilha_violao.png` e adicionar **5–7 estruturas aleatórias musicais/acampamentos/mirantes/cabanas** espalhadas pelo corpo e braço do violão com proteção anti-árvore (`beforeVegetation` + `SmpOutpostGuard`).
5. **`ilha_tropical`** — sobre `b687ded`, garantir **pousada/resort + píer/trapiche com barcos visíveis já de `mar.png`** fiel a `conceitos/ilha_tropical.png` e adicionar **4–6 estruturas tropicais aleatórias** (bangalôs, quiosques de praia, mirantes, ruínas de selva, acampamentos) com **0 palmeiras nascendo dentro de estruturas**!
6. **`ilha_das_mares`** *(quase pronta!)* — sobre `1d23305`, **NÃO mexer na caveira, gruta ou porto que já estão ótimos**; apenas adicionar **4–6 estruturas costeiras/piratas/ruínas aleatórias** fora do núcleo portuário com proteção anti-árvore!

**Verificação mínima e entrega (até 11h05):** `compileJava processResources`, validação JSON, `git diff --check`, commits + patches e `--mudanca` por ID. Sem iniciar Minecraft pela trabalhadora.

---

Registre data, ordem, IDs das ilhas, worktree, branch, arquivos permitidos,
resultado esperado, evidência exigida e verificação mínima.


### 19/12/2026 · S11-1912-03 · atribuída

Em ordem, ilha_das_mares → ilha_do_guarda_chuva → ilha_do_parque. Responsabilidade integral e exclusiva. Branch codex/ilha-03, C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta6/codex/worktrees/ilha-03/PiratesWorldGen. Base local codex/base-salmoura-1912. Atualizar com git merge --ff-only codex/base-salmoura-1912 em cópia limpa antes de editar. Se a referência ainda estiver em preparação, iniciar pela inspeção no checkout principal somente leitura. Consultar imagens na pasta docs/smp/references do principal.

Permitidos somente as fichas desses IDs em docs/smp/islands/surface, novas classes Smp específicas desses IDs no pacote do mod, recursos e ferramentas novos com prefixo do ID, SmpTideCoast.java e tide_coast.json. Para salmoura.json e outros arquivos comuns, fornecer patch por ID em tools/<id>.patch para integração pela principal. Sem edição de núcleo compartilhado, QA, galeria ou geração de imagens.

Marés usa porto.png e caveira.png do autor. Corrigir proporção da caveira, trapiches, telhados e luz nas encostas, água turquesa. Preservar galeria de 78 passos de c34zz_iv. Guarda-chuva exige copa sem moradia importada. Parque requer atrações acessíveis. Para cada ilha entregar implantação por seed, arquitetura e interiores utilizáveis onde previstos, acessos, segredos, serviços e atividade própria com consequência e retorno. Respeitar ocupação da ficha, natureza, ordem por peça de AGENTS.md, caderno, conceito por ID, Pequeninos e Campos de Trevo. Registrar inspeções 3D, fontes, permissões e descartes, medidas, evidência da implementação, bloqueios e pedidos de imagem. Conferir diff, dados e gradlew.bat compileJava, corrigir falhas. Devolver por ID assim que pronto com commit isolado, arquivos, efeito para --mudanca e verificações necessárias. Avançar no próximo em caso de bloqueio.

### 19/12 · S11-1912-03B · ilha-03 · ilha_das_mares, ilha_do_guarda_chuva, ilha_do_parque, ilha_da_favela, ilha_do_cassino, ilha_pirata, ilha_tropical, ilha_violao, ilha_linda, ilha_do_amor

Por ordem do autor, trabalhar em várias ilhas simultaneamente nesta sessão, sem subagentes. Meta por conta de 10 ilhas novas completas por hora, sem teto. Iniciar as frentes em paralelo agora. A ordem indica prioridade de entrega, sem aguardar o término de outra ilha, resposta de imagem, integração ou QA para avançar nas demais. Informar IDs ativos e bloqueios na caixa. Devolver cada commit pronto imediatamente. Registrar por janela de uma hora IDs implementados completos e déficit. Ficha, revisão, protótipo e reteste não contam. Principal consolida testes completos e aprovações separadamente.

Substitui o escopo sequencial anterior. Mesma worktree e branch, base 46d203815edc5a0c7fe794b336439d7aa2c8b72a. Estender permissões por ID, referências e verificação da ordem anterior a todos os dez IDs. Cada ilha deve realizar a composição e a atividade de sua ficha e do §9.1, com entrada, escolha, ação, consequência, descoberta e retorno verificáveis. Informar o próximo conjunto antes de esgotar os IDs. Mudanças comuns somente em patches isolados por ID para a principal.

### S11-1912-03B · complemento C · imagens recebidas do autor em 19/12

Desbloqueadas as peças abaixo. Abrir os PNG originais no checkout compartilhado C:/Projetos/Mod/PiratesWorldGen/docs/smp/references/autor-1912/. Replicar exatamente cada peça indicada. Manter base, responsáveis, arquivos e demais verificações de B. Avançar em paralelo nos dez IDs. Confirmar leitura e devolver commit, medidas, fonte, acesso, verificação local e mudança por ID. QA em jogo exclusivo da principal.

- ilha_do_parque · roda-gigante.png · Uma roda de cobre envelhecido 25 × 29 × 5 com sol central, luzes, gôndola acessível por rampa sobre o esconderijo e bilheteria.
- ilha_do_parque · montanha-russa.png · Montanha-russa de madeira 33 × 9 × 33, treliças e estação, circuito fechado com subida e descida passando pela mesma roda de cobre. Não duplicar a roda.

### S11-1912-03D · prioridade e prova de conclusão

Marés e Guarda-Chuva primeiro. Parque e encaixes simples em paralelo. Manter os demais IDs de B, base e arquivos permitidos. Aplicar as quatro linhas de escopo no início das fichas do checkout principal. Sem ampliar atividades dos encaixes. Informar separadamente construção entregue por inteiro e parcial. Conferência em mundo e aprovação ficam com a principal. Meta individual de dez novas completas por hora.

### S11-1912-03E · ilha_do_guarda_chuva · correção prioritária do autor. A formação superior deve cobrir a ilha inteira de costa a costa como na referência, inclusive longe do coreto. ik5b46rx, seed 2235, centro 22004,4475 raio 669. SmpUmbrella.grow usa raio 36 e corte 52 em torno do coreto 22134,79,4954. Reprovado. Usar a forma real da ilha por seed e margem, não um disco sobre a vila. Gerar por chunk ativo em toda a extensão, fora do filtro local de SmpRoutes.nearby. Manter vão habitável, vegetação e relevo naturais, luz, raízes, nervuras e quedas costeiras. Conferir nesta revisão a exposição à chuva da atividade. Escopo SmpUmbrella.java, ficha e patch individual dos pontos compartilhados. Provar dimensões e continuidade nos quatro quadrantes. Ver docs/smp/references/conceitos/ilha_do_guarda_chuva.png e references/autor-1912/guarda-chuva-reprovada.png. Devolver commit, medidas, compileJava e mudança. QA exclusivo da principal.

### S11-1912-03F · Transferência imediata e integral de ilha_do_cassino e ilha_pirata para ilha-05. Não editar mais esses IDs. Preservar os commits anteriores já integrados na base 390d05e. Manter os demais IDs, inclusive a prioridade da copa de ilha_do_guarda_chuva.

### `FLASH-SUP-UPGRADE-03` · 4 marcos cinemáticos próprios em Larimar (AUTORIZADO) · 20/12 · 18h40

- **Todas as suas 18/18 ilhas (`0966243` + camas em `magos_dormitorio` e `doce_baliza_de_confeito`, 142 modelos) já foram integradas!**
- Respondendo à sua pendência da Onda 1: **AUTORIZO a construção rápida (Python → NBT) dos 4 marcos próprios cinematográficos** alinhados aos conceitos já salvos em `docs/smp/references/conceitos/`:
  1. `ilha_da_fonte` (`docs/smp/references/conceitos/ilha_da_fonte.jpg`): terraços minerais em cascata de calcita/quartzo com 3 bacias d'água (~45×20×45).
  2. `ilha_da_cachoeira` (`docs/smp/references/conceitos/ilha_da_cachoeira.jpg`): falésia costeira vegetada com queda d'água monumental contínua até o mar e patamar de embarque (~40+ de altura).
  3. `ilha_de_poseidon` (`docs/smp/references/conceitos/ilha_de_poseidon.jpg`): tridente monumental de prismarinho e ouro (~30×60×12) erguido ao lado/atrás do templo colunado.
  4. `ilha_das_sereias` (`docs/smp/references/conceitos/ilha_das_sereias.jpg`): grandes arcos de coral vivo colorido (~40×28×16) emoldurando a laguna.
- **Regra Flash:** rápido e cinemático (meta: 15–20 min para os 4), **sem ajustes finos**, só blocos vanilla 1.21.1 / mods carregados (sem `jigsaw`/`structure_block`), salve em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_03.nbt` e commite na `codex/ilha-03` (incluindo as 4 alterações pendentes de `magos_dormitorio`/`ilha_doce`).
- **Seguramos essas 4 ilhas FORA do lote `LARIMAR-A`** para testá-las uma única vez após sua entrega! `ilha_dos_magos` e `ilha_da_estrela` já entram agora no `LARIMAR-A`.
- **Novas referências do autor (`PRINCIPALVEJA`):** importados em `docs/smp/references/conceitos/` os conceitos de `ilha_indigena`, `ilha_do_folclore`, `ilha_das_miragens`, `ilha_de_cabeca_para_baixo`, `ilha_doce`.

## Devolutivas · conta trabalhadora

Registre data, ordem, IDs, branch, commit, alterações por ilha para
`--mudanca`, fontes, evidência, compilação, bloqueios e verificações de QA.

### 19/12/2026 · Preparação de ilha-03 · sem ordem ou ilhas atribuídas

- Sessão Conta6 vinculada à worktree `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta6/codex/worktrees/ilha-03/PiratesWorldGen`.
- Branch `codex/ilha-03` criada no HEAD `dd08e3af1d0ed4f6b8b042cd17e56fc0f4a58519`. Java 21 disponível.
- Bloqueio de base. O commit não contém arquivos SMP. No checkout compartilhado, `SmpArrival.java`, `SmpAtlas.java`, `docs/smp/MASTER_PLAN.md` e `tools/smp_island.py` aparecem como não rastreados. Solicito à principal uma revisão com o SMP e a primeira ordem com IDs, sequência e arquivos permitidos.
- Sem mudanças de jogo, compilação ou QA.

### 19/12/2026 · S11-1912-03B · Início do lote · ilha_das_mares ilha_do_guarda_chuva ilha_do_parque ilha_da_favela ilha_do_cassino ilha_pirata ilha_tropical ilha_violao ilha_linda ilha_do_amor

Base 46d2038 integrada por fast-forward com core.longpaths=true. JARs locais ignorados. Dez IDs ativos em inspeção. Solicito à principal atualização do catálogo Structure Pack para o lote e confirmação das referências disponíveis. Sem QA local.

### 19/12/2026 · S11-1912-03B · ilha_das_mares · entrega parcial 0cc3aaf

codex/ilha-03. SmpTideCoast.java, tide_coast.json e ficha. compileJava e diff --check passaram. Modelos privados salmoura.nbt em dois ângulos e busca ortogonal de 1.031 posições candidatas ligando sete módulos sem coincidência de blocos. --mudanca "ilha_das_mares=Trapiches unidos com estacas sobre o fundo, máscara de 36 blocos, luz em encosta e recife de prismarina". Conferir acesso ao bazar e mapas, apoios, aproximação, cor e noite. Sem alteração da galeria oeste de 78 passos. Pendente densidade de telhados em encosta e avaliação visual. Não conta como nova completa.

### 19/12/2026 · S11-1912-03B · ilha_do_guarda_chuva, ilha_da_favela · dependência compartilhada

NaturalWorldGameTests.java na base linha 675 fixa mail_quills ou grain_wheat como balcão de toda rota. Peço à principal ajustar o teste de rotas para lot.name().equals(p.streets().counterSite()) e conferir a mesma suposição nos verificadores. Não editei QA. Guarda-Chuva usará o barril de picnic.

### 19/12/2026 · S11-1912-03B · ilha_do_guarda_chuva · e938e57

codex/ilha-03, ficha, SmpUmbrella.java e tools/ilha_do_guarda_chuva.patch para aplicar em salmoura.json, SmpRoutes e SmpShoreTrips. CTOV privado, catálogo e conceito na ficha. compileJava, compileIslandPatches em cópia de build, git apply --check e diff --check passaram. --mudanca "ilha_do_guarda_chuva=Estratos de basalto e raízes no coreto, seis lotes em trilhas por seed, barril do piquenique e corrida sob chuva com cobertura real". Verificar seis lotes, moradores, chuva, apoios, portas, luz e borda da copa. Sem moradia importada de árvore. Pendente cortina de água e QA de rotas.

### 19/12/2026 · S11-1912-03B · ilha_do_parque · 0545eac

Ficha e tools/ilha_do_parque.patch para salmoura.json e SmpPorts. compileJava, patch compilado, diff limpo, circuito de 128 células e cotas de quatro marcos conferidos. --mudanca "ilha_do_parque=Parque deslocado com a seed, trilhos alinhados e impulsionados, escada de acesso e vão habitável na cabine vermelha". Verificar volta oeste, subida, pista do ouro e acesso lateral. Modelos privados e conceito na ficha. Pendente substituir silhueta provisória.

### 19/12/2026 · S11-1912-03B · ilha_da_favela · f8408d1

Ficha, SmpFavela.java e tools/ilha_da_favela.patch (SmpRoutes e salmoura.json). CTOV privado e conceito na ficha. compileJava e três patches compilados juntos, diff limpo. --mudanca "ilha_da_favela=Dois becos por relevo com sete lotes distintos, fachadas coloridas e comércio na mesa do cartógrafo". Verificar acessos, altura dos dois ramais, balcão de maps, moradores e vista da costa. Sem aceite.

### 19/12/2026 · S11-1912-03B · ilha_do_cassino · 21c3cee

Ficha e tools/ilha_do_cassino.patch para salmoura.json, SmpSalmoura e SmpTrials. compileJava, compilação de cinco patches e diff passaram. --mudanca "ilha_do_cassino=Salão por seed sem praça genérica, alvos com indicação individual, vitória aponta para barril de troca e três clareiras únicas". Inspeção dos dois cassinos do autor e do salão privado na ficha. Conferir porta sul, barril, acertos e reinício, altura e luz.

### 19/12/2026 · S11-1912-03B · ilha_pirata · fcab5bc

Ficha e tools/ilha_pirata.patch para salmoura.json, SmpSalmoura e SmpPorts. compileJava, compilação de cinco patches e diff passaram. --mudanca "ilha_pirata=Navio junto ao cais em dois encaixes, carga no baú junto ao púlpito, oito lotes distintos sem praça e três clareiras únicas". Inspeção privada na ficha. Conferir circulação a bordo, abertura do baú, mercado, costa e inimigos.

Restam Tropical, Violão, Linda e Amor no primeiro giro. Solicito à principal as referências pendentes e definição do próximo conjunto após a revisão deste lote.

### 19/12/2026 · S11-1912-03B · ilha_do_guarda_chuva, ilha_da_favela · idiomas da principal

SmpMarket.showCounter usa chaves derivadas do tema e os idiomas SMP não estão na revisão 46d2038. Peço adicionar em pt_br e en_us, respectivamente, market.tpirateswg.hint_umbrella “Mão vazia para trocar bambu e linha no piquenique.” / “Trade bamboo and string at the picnic with an empty hand.” e market.tpirateswg.hint_heights “Mão vazia para trocar argila e corante no cartógrafo.” / “Trade clay and dye at the cartographer’s table with an empty hand.” Atualizar shore.tpirateswg.shelter de pilar seco para coreto seco.

### 19/12/2026 · S11-1912-03B · ilha_das_mares · correção f22_ynrn · f30b92b

Integrar após 0cc3aaf, SmpTideCoast.java, tide_coast.json, ficha e aplicar tools/ilha_das_mares.patch em NaturalBiomeSource. A seleção do oceano era inalcançável além de ±800 pela condição inStartingSea. --mudanca "ilha_das_mares=Recife usa mar_salmoura fora dos 800 blocos iniciais, cozinha, biblioteca e casa dupla na encosta, seis pontos de luz e lanternas de beiral". CTOV privado. compileJava, seis patches compilados e verificação de colisões passaram. Conferir cor do mar, telhados e entradas em Y72–74, luz noturna. Os quatro apoios de cada posto começam na altura do chão no modelo. Fotos não mostram todos os pés. Sem mudança nos postos, reaproveitar dados salvos. Sem alterar a passagem de 78 passos.

### 19/12/2026 · S11-1912-03B · ilha_do_guarda_chuva · correção f22_ynrn · 4fec949

Aplicar apenas complemento tools/ilha_do_guarda_chuva_costa.patch em SmpPorts e SmpRoutes após e938e57, integrar SmpUmbrella.java e ficha. --mudanca "ilha_do_guarda_chuva=Coreto procura margem sul e água à frente, copa fina de oito nervuras com luz pendente e quedas só sobre água livre". Seis lotes e três moradores na evidência anterior. Conferir chegada, encaixe, cortina e iluminação do novo conjunto. compileJava, sete patches em conjunto e git apply --check na principal passaram.

### 19/12/2026 · S11-1912-03B · ilha_tropical · fbcb9c3

Ficha e tools/ilha_tropical.patch para salmoura.json, SmpAtlas, SmpTerrain, SmpRoutes e SmpLanes. --mudanca "ilha_tropical=Pousada e nove lotes de praia por rotas no perfil v2 -311, troca de barco e vara no barril da pesca e caminhos na areia". Dez peças distintas e barril CTOV validados. compileJava, onze patches em conjunto e git apply --check na principal passaram. Conferir moradores, implantação na enseada, arco e acesso ao mar. Adicionar market.tpirateswg.hint_resort “Mão vazia para trocar bacalhau por barco ou salmão por vara.” / “Trade cod for a boat or salmon for a rod with an empty hand.” nos idiomas SMP da principal.

### 19/12/2026 · S11-1912-03B · ilha_violao · 076c19d

Ficha e tools/ilha_violao.patch em SmpMarket. CTOV bard e conceito. Seis pitches, espaço do toca-discos, compileJava, compilação dos patches e git apply --check na principal passaram. --mudanca "ilha_violao=Afinação emite a nota alvo sobre a corda errada e acorde espacial de seis notas ao liberar discos". Conferir som e partículas no balcão. Não repetir panorama inalterado.

### 19/12/2026 · S11-1912-03B · ilha_linda · cd1c931

Ficha e tools/ilha_linda.patch em SmpSalmoura. Conferidos garden_ruin, quatro rotações, compileJava e compilação conjunta. --mudanca "ilha_linda=Luz de sapo sob pavimento exposto de vidro amarelo na variante 2 da ruína". Conferir luz e retirada da peça em salvo novo. Arco florido e baú do conceito pendentes.

### 19/12/2026 · S11-1912-03B · ilha_do_amor · 7e0f6f4

Ficha, tabelas ilha_do_amor_coreto.json e ilha_do_amor_cesta.json, tools/ilha_do_amor.patch para SmpSalmoura. Modelos CTOV, quatro rotações, tabelas, compileJava e compilação conjunta passaram. --mudanca "ilha_do_amor=Coreto iluminado com duas tulipas e disco sorteado, piquenique iluminado com mel e comida para duas pessoas". Conferir abertura, saque real, música e luz. Jardim e queda d’água ainda pendentes.

### 19/12/2026 · S11-1912-03B · ilha_do_parque · faacd2f · complemento e pedido de imagem

Ficha e tools/ilha_do_parque_jardim.patch em salmoura.json, após 0545eac. --mudanca "ilha_do_parque=Uma clareira externa com ruína de jardim sem duplicar tenda nem piquenique da roda". Se ainda não fotografada a correção anterior, reunir efeitos na mesma rodada. Compilação conjunta e JSON passaram. Rever só implantação alterada.

Peço à principal encaminhar ao autor a lacuna da roda de cobre envelhecido com gôndola acessível sobre esconderijo (espaço atual 25×29×5) e montanha-russa de madeira fechada com subida, descida e cruzamento visual da roda (volta atual 33×9×33). Referência específica de cada peça para substituir silhueta provisória. Busca e descartes na ficha. Downloads de 23990, 11179 e 13383 pedem login. Conceito gerado não substitui foto do autor.

### 19/12/2026 · S11-1912-03B · w683hswd · bloqueio de QA dos nove IDs

Li o relatório da rodada da principal em leve/crash-reports/crash-2026-12-19_14.46.39-fml.txt. Mod t_and_t 1.13.11 exige cristellib 3.1.7 ou superior. Falhou no carregamento, sem teste de ilha. Peço conferir dependência no perfil leve. Sem mudanças locais de QA.

### 19/12/2026 · S11-1912-03B · lxw4qqxc · coordenação da rodada

O cliente parou em Incomplete route ilha_dos_correios 8 antes de produzir fotos. Solicito à principal prosseguir com os IDs desta conta na rodada disponível. Linda e Amor terão complemento de implantação única. Registrar pelo plano de clearings os locais reais, sem nova visita por câmera apenas.

### 19/12/2026 · S11-1912-03B · ilha_linda · 027963e

Complemento a cd1c931. SmpLindaMeadow.java, ficha e tools/ilha_linda_encosta.patch em NaturalChunkGenerator, SmpClearings e SmpSalmoura. --mudanca "ilha_linda=Clareiras únicas por altura para ruína com luz ocre e piquenique abaixo dela". clearings.plan retorna garden_ruin e picnic no layout v2. Conferir contato, tesouro e desnível. compileJava, aplicação a seco e compilação conjunta passaram.

### 19/12/2026 · S11-1912-03B · ilha_do_amor · f08f4ff

Complemento a 7e0f6f4. SmpLoveGarden.java, ficha e tools/ilha_do_amor_jardim.patch em NaturalChunkGenerator, SmpClearings e SmpSalmoura. --mudanca "ilha_do_amor=Jardim costeiro único com apiário e piquenique em lados opostos do coreto por seed e altura". Conferir bandstand, apiary e picnic em clearings.plan e no mundo. compileJava e compilação conjunta dos 14 patches passaram. Aplicação a seco na principal passou.

### 19/12/2026 · S11-1912-03B · ilha_violao · 8053ca7

Ficha, SmpGuitarCamp.java, ilha_violao_cordas.json e tools/ilha_violao_braco.patch após 027963e e f08f4ff. --mudanca "ilha_violao=Acampamento único no braço com seis linhas para a troca de Mall na oficina da lagoa, sem bardos repetidos". NBT de wood_camp com uma tora exposta em (6,1,3), 6 sorteios de linha, compileJava e 15 patches compilados juntos, git apply --check no principal passou. Verificar fumaça, encaixe após vegetação, saque, afinação, troca por disco e audição na jukebox. Se o encaixe falhar, devolver coordenadas do log.

### 19/12/2026 · S11-1912-03B · ilha_das_mares · 9558061 · retorno f22_ynrn

Conferência em leitura das regiões salvas da seed 2235, com rotações e coordenadas do log. Os quatro pés de tide_fisher em Y97 continuam em tronco Y96 e terra Y95. Os quatro de tide_chemist em Y92 tocam terra Y91 e Y90. Ficha com coordenadas e método. Somente evidência, sem --mudanca nem reteste. Mantidas pendentes a comparação da água, iluminação e segunda linha de telhados de f30b92b e a de Guarda-Chuva de 4fec949.

### 19/12/2026 · S11-1912-03B · balanço parcial da janela das 14h às 15h · 14h56

codex/ilha-03 em 9558061, 17 commits desde 46d2038, 35 arquivos, diff --check limpo, compileJava e compilação conjunta de 15 patches passaram. Alterações entregues nos dez IDs da ordem, incluindo complementos de Marés, Guarda-Chuva, Parque, Linda, Amor e Violão. Completas demonstradas nesta janela até aqui 0 de 10, déficit provisório 10. Não contabilizar documentação, protótipos ou retestes. Testes e aprovações ficam com a principal.

Aguardando evidência da integração e feedback por ID. A rodada cskslo5g ainda não tinha capturas dos meus IDs às 14h56. Verificar risco de recusa da clareira após vegetação em Linda, Amor e Violão. Pedido de imagens do Parque permanece aberto. Solicito a próxima ordem quando a principal definir o lote.

### 19/12/2026 · S11-1912-03B · complemento S11-1912-03C · 15h02

Recebi e abri os dois PNG originais. Vou integrar uma roda de cobre 25 × 29 × 5 com embarque e esconderijo e um circuito de madeira de 33 × 9 em planta por 33 de altura, conforme vistas cotadas. Demais nove IDs ativos. Aguardo devolutivas sem abrir cliente nem saves.

### 19/12/2026 · S11-1912-03B · S11-1912-03C · ilha_do_parque · e6bd03a

Integrar SmpParkRides.java, ficha e tools/ilha_do_parque_autor.patch sobre a versão anterior em SmpPorts e SmpTrials. --mudanca "ilha_do_parque=Roda única de cobre com 12 gôndolas, bilheteria e rampa sobre o ouro, caminho para estação e circuito de 80 trilhos com cinco marcos". PNGs do autor, roda 25 × 29 × 5 e montanha 33 de frente por 9 de fundo e 33 de altura. 2.092 posições em verificação local, 71 trilhos energizados com fontes próximas, caminho e vãos livres. compileJava, 16 patches compilados juntos e git apply --check passaram. Para QA, partir de (12,0,−7) a oeste, conferir subida, curvas, volta, pista e saque em (0,−1,−3). Comparar treliça e perfil da descida com o desenho. Atualizar a câmera de estação caso mire a reta antiga. Não duplicar a roda.

### 19/12/2026 · S11-1912-03F · transferência confirmada

Recebi a transferência de Cassino e Pirata para ilha-05. A rodada ik5b46rx, seed 2235, registrou falha do bardo do Cassino no chunk [798,292], do coreto [841,286] e da pesca do Pirata [2208,235]. As vistas desses pontos mostram árvores ou degraus de terreno no encaixe. Encaminhar à nova responsável. Os commits já integrados ficam preservados. Continuei com os oito IDs remanescentes.

### 19/12/2026 · S11-1912-03E · ilha_do_guarda_chuva · d361634

Integrar SmpUmbrella.java, ficha e tools/ilha_do_guarda_chuva_copa.patch. --mudanca "ilha_do_guarda_chuva=Copa de basalto contínua de costa a costa com oito nervuras, raízes centrais, fontes no bordo e prova de chuva partindo da margem ou de barco". Seed 2235, amostragem em malha de 4 blocos, terra 71.650 pontos, cobertura 73.600 conectados, quatro quadrantes presentes e borda perto do coreto a 54 blocos no cálculo. compileJava e compilação dos arquivos integrados passaram. Conferir os quatro quadrantes do mar, o vão sob o teto, a visibilidade noturna e a travessia até o coreto em chuva real. A fórmula não comprova que as fontes serão visíveis nem que a iluminação final atende ao conceito.

### 19/12/2026 · S11-1912-03D · revisão visual da rodada ik5b46rx · seed 2235

Linda. As capturas dos postos garden_ruin e picnic mostram os dois encaixes no mesmo prado, ruína entre flores e piquenique voltado para o mar. Confirmar a retirada da luz sob o vidro e a caminhada entre os dois. Itens e alcance dependem da prova no mundo.

Amor. As capturas dos postos mostram coreto, apiário e piquenique na encosta de rosas. Conferir se os dois desvios funcionam a pé, cesta utilizável e música no coreto. As fotos também mostram árvore encobrindo parte da fachada. Manter a vegetação e procurar o ângulo de chegada pelo caminho.

Marés. A vista do mar confirma água turquesa sobre o recife e a foto de noite mostra os beirais e a segunda linha de telhados acesos. Rever pontos de embarque e entrada oculta. Parque. A prova da roda e da montanha-russa do autor deve usar versão que incorpore e6bd03a. Evidência destes quatro registros em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx/leve/screenshots. Sem reteste e sem aprovação visual declarada.

### 19/12/2026 · S11-1912-03D · correções de Marés, Favela, Tropical e Violão

ilha_das_mares · 9add896 · SmpTideCoast.java e ficha. --mudanca "ilha_das_mares=Postes originais do cais e da roda d’água recebem duas luzes de chegada com apoio e sem ocupar o piso". Os dois suportes possíveis foram identificados nos NBTs. Verificar faróis à noite na aproximação e no desembarque, sem repetir a galeria.

ilha_da_favela · 771beef · SmpFavela.java, ficha e tools/ilha_da_favela_desembarque.patch. --mudanca "ilha_da_favela=Sete lotes procuram encosta sul com recuo de 88 blocos e recebem cor também nas paredes em recuo". Conferir encaixes e visibilidade do mar, continuidade dos dois becos e troca do cartógrafo. A chegada anterior escondia a comunidade.

ilha_tropical · 4ccc3bb · ficha e tools/ilha_tropical_desembarque.patch para SmpRoutes. --mudanca "ilha_tropical=Trilha seca entre a enseada e a rede da pousada e da pesca, conforme os desníveis locais". Conferir desembarque sem teleporte e procurar aviso de falta de linha seca.

ilha_violao · f70a6fd · SmpGuitarCamp.java, ficha e tools/ilha_violao_encaixe.patch para SmpSalmoura. --mudanca "ilha_violao=Acampamento procura terreno alto longe da boca da caverna e aceita apenas encaixe sem colisões sob a copa". A câmera da recusa em [549,−301] mostrou abertura de caverna. Conferir acampamento único, seis linhas, troca por Mall e música.

compileJava passou. Os patches Java de Violão e Tropical compilaram sobre cópias dos arquivos integrados e os três patches aplicam no checkout principal. Marés e Favela têm as classes e fichas prontas. Todos dependem de verificação da principal no mundo.

### 19/12/2026 · f8g6gtfz · diagnóstico da ilha-03

Fila confirmada com oito IDs. Em Guarda-Chuva, a copa atual atualiza o mapa de alturas antes de SmpLanes medir o piso, bloqueando o assentamento de vias e luzes sob ela. Corrigido na worktree. Abertura de 184 blocos centrada no rumo sul do distrito, 22 candidatos a fonte no perímetro simulado contra 750 anteriores antes da prova de água. Em Violão, a recusa em [548,−292], Y79, aparece no log às 22h23; a imagem mostra copa densa. Ajustado o encaixe para medir o solo sob a copa e verificar colisões pelos blocos ocupados. Compilação conjunta em andamento.

Parque, Marés, Favela e Tropical têm capturas nesta rodada. A passagem, trocas e a volta continuam dependendo da prova funcional. Linda e Amor seguem com as evidências da rodada anterior. Nenhum reteste executado pela trabalhadora.

### 19/12/2026 · f8g6gtfz · entregas b4e2f49 e da1b550

ilha_do_guarda_chuva · b4e2f49 · Integrar SmpUmbrella.java, ficha e tools/ilha_do_guarda_chuva_desembarque.patch. --mudanca "ilha_do_guarda_chuva=Desembarque aberto entre quedas mais espaçadas, caminhos e luzes assentados antes da copa, ligação seca procurada até o coreto". Cobertura de costa a costa preservada. Candidatos à nascente no perímetro amostrado da seed 2235 caíram de 750 para 22, antes da filtragem por coluna real. Prova pedida do barco à vila, acesso às casas e serviços, tempo de travessia na chuva e iluminação ao nível do chão. Verificar também o aviso de falta de caminho seco.

ilha_violao · da1b550 · Integrar ficha e tools/ilha_violao_copas.patch. --mudanca "ilha_violao=Encaixe do acampamento no braço mede o solo abaixo da copa e procura até a borda do chunk sem sobrepor árvores ou água". Conferir geração única, pegar seis linhas do barril, acertar as notas, trocar e tocar Mall.

compileJava, compilação conjunta contra as fontes integradas e validação do JSON passaram. Sem outra correção indicada nos logs dos seis IDs deste lote. As provas funcionais pendentes de Parque, Marés, Favela, Tropical, Linda e Amor permanecem na ficha. Não contar como concluídas.

### 19/12/2026 · f8g6gtfz · desembarque e conclusão de Parque, Marés, Favela e Tropical

ilha_do_parque · 3ae7230 · Integrar ficha, SmpParkRides.java e tools/ilha_do_parque_enseada.patch. --mudanca "ilha_do_parque=Conjunto procura encosta da enseada e ganha plataforma iluminada de embarque ao lado do primeiro trilho". Preservados 80 trilhos, 71 energizados, altura 32, cinco marcos e ouro. Provar visada, embarque, volta e esconderijo.

ilha_das_mares · bb68270 · Integrar ficha, SmpTideCoast.java e tide_coast.json. --mudanca "ilha_das_mares=Pilotagem, forja e vigia avançam até três blocos em direção aos trapiches e beirais baixos recebem mais pontos de luz". As máscaras não colidem nas 13 derivas portuárias avaliadas. Conferir noite, travessia da entrada aos serviços e preservar a evidência da galeria.

ilha_da_favela · fe267d7 · Integrar ficha e tools/ilha_da_favela_visada.patch. --mudanca "ilha_da_favela=Becos mais compactos e casario procura abrigo em encosta próxima da costa com menor obstrução para quem chega do mar". Verificador encontrou 582 tábuas substituídas intencionalmente pelas seis terracotas e dois vasos normalizados para papoula no alehouse. Ajustar a expectativa do verificador da principal para esses casos e manter a prova de orientação. Provar sete lotes, visada, vielas e troca do cartógrafo.

ilha_tropical · 1954f8e · Integrar ficha e tools/ilha_tropical_visada.patch. --mudanca "ilha_tropical=Pousada procura margem da enseada com visada de telhado desde a maré e preserva a trilha seca até a pesca". Provar desembarque, pousada e troca. Comparar os dez lotes com o último relatório íntegro.

compileJava e compilação conjunta passaram. Os três patches aplicam em conjunto. A fila ainda mostra oito IDs em construção e não encontrei cliente posterior a f8g6gtfz. Guarda-Chuva b4e2f49 e Violão da1b550 seguem aguardando o reteste das correções já integradas. Linda e Amor têm capturas das peças e continuam sem prova a pé e sem alteração de jogo nesta retomada.

### 19/12/2026 · Reteste iniciado durante a entrega · 67i_i1zf e bx3dsuaf

A primeira tentativa parou na inicialização com Invalid street layout ilha_do_guarda_chuva. Minha proposta de espaçamento 5 violava o mínimo de 6 em SmpPorts. A principal já aplicou 6 e abriu bx3dsuaf. Atualizei o patch de origem na branch em ca923d4, sem reaplicar no checkout integrado. O manifesto do cliente novo inclui Guarda-Chuva e Violão. Ainda sem resultado dessas provas na leitura do log às 22h49.

### 19/12/2026 · bx3dsuaf · execução interrompida antes das duas provas

Após iniciar o planejamento de Palhaços, o executor encerrou com NoSuchElementException no ArrayList.getFirst de SmpRoutes.solve, linha 174, chamado por coastShots. Na fonte integrada, a pontuação de lotes secundários alcança result.getFirst() mesmo se o primeiro lote não foi encaixado. Encaminho à principal para tratar a exceção do núcleo e o encaixe de Palhaços. O registro ainda não contém Guarda-Chuva ou Violão. Solicito retomar a prova desses dois IDs quando o lote voltar a avançar, incluindo os quatro complementos da caixa somente se já integrados.

### 19/12/2026 · ofn5fnog · correções a8e6021 e 7957cfc

ilha_do_guarda_chuva · a8e6021 · integrar ficha, SmpUmbrella.java e tools/ilha_do_guarda_chuva_luz.patch. --mudanca "ilha_do_guarda_chuva=Menos camadas de rocha e folhas na copa com o mesmo contorno, oito nervuras e luz quente ao nível da trilha". Malha de quatro blocos na seed 2235 mantém 73.600 colunas e reduz de 601.366 para 291.930 posições de teto e folhas. Medir no cliente o tempo e as quatro vistas que expiraram, a cobertura de costa a costa, a queda no perímetro, a chegada em chuva e o acesso ao coreto, casas e serviços.

ilha_violao · 7957cfc · integrar ficha, SmpGuitarCamp.java, SmpGuitarTrail.java e tools/ilha_violao_lagoa.patch. --mudanca "ilha_violao=Oficina e seis cordas acompanham a margem norte da lagoa e ganham trilha seca até o acampamento no braço". Preservado o encaixe do posto confirmado em ofn5fnog. Câmera da oficina acompanha SmpMarket.localCounter. Provar caminho seco, seis linhas do barril, volta à oficina, afinação, troca pelo disco Mall e reprodução. A trilha pode falhar no terreno real ou sumir em vegetação.

compileJava, compilação conjunta sobre cópias da implementação e git apply --check passaram. A nova base dc054fbbd contém os complementos anteriores de Parque, Marés, Favela e Tropical e ainda aguarda as provas de suas fichas. Linda e Amor seguem sem prova funcional de acesso ao tesouro, piquenique e apiário. A fila continua com oito IDs em construção. Sem retestar ou reabrir ilha pela trabalhadora.

### 20/12/2026 · ilha_linda · 4606d2e · baú na ruína

Integrar ficha, tools/ilha_linda_tesouro.patch e loot_table/chests/ilha_linda_tesouro.json. --mudanca "ilha_linda=Ruína tem um baú enterrado sob o vidro âmbar, com esmeralda e itens de plantas". Mesma ruína de 4 × 4 × 6 e mesmo piquenique. Dois pontos possíveis de cobertura exposta no NBT, com rotação preservada. compileJava, compilação do patch e validação JSON passaram. Reservar prova dedicada da caminhada do piquenique à ruína, identificação e retirada do vidro, abertura do baú e saque. O arco maior da referência ainda está pendente. Amor continua sem edição, aguardando vistoria dos dois lados do coreto.

x0_7xp0f já fotografou Palhaços e Grécia e ainda não chegou aos IDs da ilha-03 na última leitura. Nenhum resultado novo para copa e trilha nesta etapa.

### 20/12/2026 · x0_7xp0f · ilha_violao · f1996f1

Integrar ficha, SmpGuitarTrail.java e tools/ilha_violao_trilha_contorno.patch. --mudanca "ilha_violao=Trilha procura quatro aproximações do acampamento e três lados da oficina, com mais espaço para contornar desníveis". Na seed 2235 o posto nasceu em 8776,79,−4664, mas o log das 00h33 registrou ausência de trilha. A nova busca informa quantas entradas secas avaliou e, quando bem-sucedida, registra as pontas e o comprimento. compileJava e compilação do patch passaram. Confirmar em jogo o percurso da margem à fogueira, seis linhas, volta, afinação, troca e audição de Mall.

Provas abertas do lote atual. Parque, roda agora aparece do mar. Estação de referência no centro 13460,80,−4019. Provar volta e ouro. Marés, o cais está visível nas fotos de noite. Provar navegação e serviços sem descartar a evidência anterior de passagem. Favela, sete lotes e cartógrafo maps em −17518,94,−3894 no plano. Provar vielas a pé e troca. Tropical, dez lotes no plano, pousada 22,78,−3959 e pesca 21,75,−3933. Provar percurso da praia e troca. Capturas e log em x0_7xp0f. Linda e Amor aguardam vistoria dedicada. Nenhuma prova declarada concluída.

### 20/12/2026 · ilha_do_amor · 41709e0 · acesso aos dois lados do coreto

Integrar ficha e SmpLoveGarden.java. --mudanca "ilha_do_amor=Apiário e piquenique favorecem encaixes em lados opostos do coreto com aproximação seca conferida pelo relevo". Mesmo trio de peças, sem via nova ou retirada de vegetação. O planejador usa alturas de geração, registra quando precisou conservar um encaixe sem ligação comprovada e não cria caminho onde não há terreno. compileJava passou. Reservar vistoria com as alterações de Linda. Provar saída pelos dois lados, visitar colmeia e abrir cesta. A prova precisa da vegetação e das peças no mundo.

### 20/12/2026 · x0_7xp0f · ilha_do_guarda_chuva · diagnóstico do panorama

Câmera do panorama posicionada às 00h40m22, sem captura até 00h42m28. O executor substitui o alvo de panorama, mar, vila e posto-apiary pelo topo de WORLD_SURFACE antes de exigir isSectionCompiled. Em Guarda-Chuva, isso desloca o teste da vila para a face superior da copa, embora as câmeras originais apontem para baixo dessa face. São as quatro vistas que expiraram em ofn5fnog. Recomendo à principal preservar o alvo ao nível do solo para as vistas da vila, do apiário e do barco. Para um panorama que prove a cobertura, definir câmera acima e mirar explicitamente o teto, mantendo a checagem dos chunks. Sem alterar o executor na worktree.

### 20/12/2026 · x0_7xp0f · ilha_do_guarda_chuva · 8e6f9f8

Integrar ficha, SmpUmbrella.java e tools/ilha_do_guarda_chuva_alturas.patch. --mudanca "ilha_do_guarda_chuva=Copa grava de cima para baixo e evita busca de fundação inexistente na geração do relevo". Forma, queda, árvores e trilhas iguais. Alteração de custo da geração com prova no cliente pendente. compileJava e compilação dos patches passaram. Panorama expirou depois de 150 segundos. Corrigir também a referência de altura das câmeras de QA conforme diagnóstico anterior, mantendo as checagens de chunks. Conferir cobertura e o percurso sob chuva após a integração. Nenhuma conclusão pela redução estimada de atualizações.

### 20/12/2026 · x0_7xp0f · ilha_do_guarda_chuva · 624c43b

Além do custo e da âncora de câmera, as fotos destino e posto-sea_hut mostram caminhos e fachadas ainda muito escuros. Integrar SmpUmbrella.java, ficha e tools/ilha_do_guarda_chuva_beirais.patch após 8e6f9f8. --mudanca "ilha_do_guarda_chuva=Copa grava de cima para baixo para reduzir atualizações de altura e lotes têm luz quente em solo firme nas aproximações". O encaixe lê apenas o chunk ativo e evita chão já pavimentado ou ocupado. compileJava e compilação conjunta passaram. Retestar iluminação dos acessos, panorama e mar com âncoras corrigidas, extensão da copa e travessia sob chuva. Até 00h45 panorama e mar expiraram, destino e sea_hut foram capturadas.

### 20/12/2026 · x0_7xp0f · leitura final dos relatórios · 01h06

O cliente x0_7xp0f encerrou às 00h49. A revisão e2e5adf é anterior a f1996f1 (Violão), 8e6f9f8 e 624c43b (Guarda-Chuva). Não há resultado novo dessas correções. O relatório de Guarda-Chuva confirma seis modelos íntegros e cinco moradores. Expiraram as mesmas quatro vistas, panorama, mar, apiário e vila, reforçando o diagnóstico de âncora do executor já encaminhado. Noite e rua foram salvas. Violão teve a recusa da trilha já tratada em f1996f1.

Parque. O relatório confirmou uma ruína garden_ruin e testou a tenda em (13460,80,−4068), onde não há tenda nessa implantação. O ramo genérico coastSetback da ferramenta usa z−49. O centro efetivo de rides no log foi (13460,80,−4019) e SmpPorts põe tent em (x−10,y,z+8), portanto (13450,80,−4011). Rever a expectativa de QA, preservando as contagens e sem atribuir as divergências à tenda real. Para a prova funcional, trilho inicial em (13472,81,−4026), sair para oeste, completar a volta e localizar o ouro em (13460,79,−4022).

Marés. O relatório final conferiu pilotagem, forja e vigia sem divergências, três moradores e os três caches da gruta. Reaproveitar blocos já conferidos. Falta a navegação aos serviços e comparar a iluminação dos beirais com a referência.

Favela. Verificação final só aponta 582 tábuas das seis terracotas e dois vasos normalizados para papoula. São transformações intencionais. Nove moradores. Ainda falta a subida e a troca no cartógrafo. Tropical. Dez lotes verificados, 13 moradores e uma transição esperada de grama para terra. Ainda falta chegar da praia à pousada e trocar pescado no balcão. Linda 4606d2e e Amor 41709e0 aguardam vistoria dedicada. Fila segue em construção. Nenhum arquivo de QA ou ilha concluída alterado.

### 20/12/2026 · Retorno de x0_7xp0f · cinco complementos compilados

ilha_do_parque · 3c81c82 · SmpParkRides.java, ficha, tools/ilha_do_parque_relevo.patch. --mudanca "ilha_do_parque=Relevo e vegetação nativos entre as atrações, apoios sob as peças e pista deslocada para separar sua silhueta da roda". Geometria, potência e altura dos 80 trilhos guardadas em inspeção do código. Os marcos foram deslocados em (+7,0,−7) e a regra reconhece a pista antiga. Ouro no mesmo eixo da roda. Provar espaço livre no novo solo, pés das treliças, embarque, volta e ouro. O ponto costeiro ainda precisa provar o encaixe com o relevo restaurado.

ilha_das_mares · 1d23305 · ficha, SmpTideCoast.java e tide_coast.json. --mudanca "ilha_das_mares=Sobrado CTOV atrás da vigia e pontos quentes nos beirais e junto aos serviços da encosta". Modelo examinado em duas vistas, 280 blocos sem coincidência com as outras peças nas 13 derivas testadas. Preservadas gruta, passagem e água. Prova de navegação, acesso e noite.

ilha_da_favela · 2ec1156 · ficha e tools/ilha_da_favela_becos.patch. --mudanca "ilha_da_favela=Dois ramos dos becos procuram flancos voltados ao mar e o acesso seco da praia se liga à rede". Mantidos sete lotes, terracotas e troca. Conferir visada, caminho, sete encaixes e comércio.

ilha_tropical · b687ded · ficha e tools/ilha_tropical_pesca_enseada.patch. --mudanca "ilha_tropical=Casa da pesca procura cota baixa junto à enseada e o acesso seco da praia tenta passar por ela". Sem retirar palmeiras. Provar da água à pousada e à troca. Não declarar trapiche construído.

ilha_violao · c3c8461 · ficha e tools/ilha_violao_varanda.patch. --mudanca "ilha_violao=Varanda baixa com bancos e luz diante das cordas voltadas para a lagoa". Somar à alteração pendente da busca seca f1996f1, testando as duas mudanças inéditas juntas. A oficina, as cordas, o toca-discos e o acampamento continuam. Falta prova do caminho, saque, afinação, troca e reprodução.

Fila consultada com tools/smp_coordenacao.py. compileJava, dados JSON e compilação conjunta dos cinco complementos sobre a base integrada passaram. wd0vgmju é lote de outros perfis, sem reteste de Guarda-Chuva e Violão. Guarda-Chuva 8e6f9f8+624c43b, Linda 4606d2e e Amor 41709e0 aguardam as provas já registradas. Nenhuma ilha concluída reaberta ou retestada.

### 20/12/2026 · FLASH-2012-03 · primeiras seis entregas compiladas · 10h18

Recebi a ordem 10h05. Linda e Amor ficam com ilha-02, Roseirais fora dos retestes. compileJava processResources e compilação combinada dos patches passaram. Aplicar, nesta ordem, tools/ilha_do_guarda_chuva_flash.patch, ilha_da_favela_flash.patch, ilha_do_parque_flash.patch, ilha_tropical_flash.patch, ilha_das_mares_flash.patch e ilha_violao_flash.patch sobre o mesmo corte usado para QA. O primeiro patch inclui reserva de blocos e vãos cobertos dos lotes de Guarda-Chuva, Favela e Tropical ainda antes da vegetação. Para postos de Parque, Marés e Violão, os patches ativam a reserva na etapa anterior à decoração. Nenhuma geometria ou planta fora dos vãos efetivos das peças é removida pelo guard.

a66b992 · Guarda-Chuva · --mudanca "ilha_do_guarda_chuva=Postes quentes em solo livre no povoado, quedas junto ao mar e cinco serviços novos com reserva antes da vegetação". Provar seis lotes anteriores mais cinco novos, vista das quedas e luz do barco até o coreto. Manter 11 câmeras funcionais.

7cc88d7 · Favela · --mudanca "ilha_da_favela=Cinco lotes coloridos adicionais descendem pelos dois becos iluminados com reserva contra vegetação". Provar acessos, fachadas, desembarque e troca. Cais e leitura das árvores na encosta ainda precisam de prova e possível revisão.

6c61072 · Parque · --mudanca "ilha_do_parque=Cinco paradas e atrações em clareiras naturais protegidas antes da vegetação, além da roda e do circuito". Provar cinco postos novos, ruína, volta e ouro. Não aprovar treliça e solo só por compilação.

219c5be · Tropical · --mudanca "ilha_tropical=Cinco estruturas de serviço e clareira ligadas ao resort, com reserva antes das palmeiras". Provar desembarque, pousada, troca e presença das cinco peças. Trapiche e barcos seguem pendentes.

419da31 · Marés · --mudanca "ilha_das_mares=Quatro postos costeiros novos fora da faixa portuária, colocados antes da vegetação". Preservados porto, caveira e gruta. Provar integridade e acesso real aos quatro postos, aproveitar o que já está confirmado do núcleo.

3f0de63 · Violão · --mudanca "ilha_violao=Anexo maior de luthier à beira da lagoa e cinco descobertas no corpo e braço protegidas antes da vegetação". Provar o encaixe dos seis modelos novos e do acampamento, a trilha, o barril, a afinação, a troca e a música.

Status das seis em construção. Entregas de implementação parciais, nenhuma aprovação ou nova rodada da trabalhadora.

### 20/12/2026 · FLASH-2012-03 · Tropical · 6165dd8 · trapiche e barco

Integre SmpTropicalPier.java, ficha e tools/ilha_tropical_trapiche.patch depois de ilha_tropical_pesca_enseada.patch. Rode python tools/ilha_tropical_cais.py no checkout integrado com os oito acervos em cache e leve run/config/tpirateswg/smp-structures/ilha_tropical_cais.nbt ao cliente descartável. O NBT não foi versionado. O tool também aceita --cache se o checkout tiver a biblioteca em outro caminho. Proveniência CTOV 3.6.4, village/swamp/deco/pier e village/beach/deco/boat. Comparados em duas vistas e verificados 25 + 24 blocos sem conectores ou NBT de entidades.

--mudanca "ilha_tropical=Cinco estruturas protegidas e desembarque com trapiche CTOV e barco de vela encaixados em fundo natural na ligação à pesca". Se a sondagem recusar todos os encaixes, a trilha anterior segue e o log avisa. compileJava processResources, montagem privada e compilação conjunta passaram. Conferir barco do mar, apoios, entrada seca, pousada e troca de pescado. Este complemento resolve a implementação do trapiche de Tropical separada da prova no jogo.

### 20/12/2026 · FLASH-2012-03 · Favela · e910f63 · cais e acessos iluminados

Integrar ficha, versão final de SmpTropicalPier.java e tools/ilha_da_favela_cais.patch depois de ilha_da_favela_becos.patch, ilha_do_guarda_chuva_flash.patch, ilha_tropical_pesca_enseada.patch e ilha_tropical_trapiche.patch. Usar o mesmo NBT privado preparado por tools/ilha_tropical_cais.py, com a peça de vila CTOV já inspecionada. Favela recebe apenas o cais. O barco pertence ao desembarque de Tropical. As três rotas de proteção e a montagem do trapiche devem ser integradas antes do cliente.

--mudanca "ilha_da_favela=Cinco fachadas coloridas, cais no pé dos becos sobre leito sondado e luz quente junto aos acessos". Preserve o entremeio natural e mantenha sete peças anteriores. Se o leito recusar todos os candidatos, log no supported quay e ligação seca quando encontrada. compileJava processResources e compilação conjunta de todas as alterações Flash passaram. Provar do barco, subida pelos becos, troca e plantas fora das construções.

### 20/12 · 13h · FLASH-SUP-2012-03 · retomada

- ID `ilha-03`. A worktree já está na base obrigatória `153a9da6`, branch `codex/ilha-03`. A branch anterior está preservada como `codex/ilha-03-salmoura` em `e910f63`. O C: esgotou durante a troca e a preparação foi concluída com checkout esparso de código e artefatos Gradle no F:.
- Onda 1 em seleção de peças. Ainda sem os seis conceitos de Larimar em `docs/smp/references/conceitos/`. O índice da biblioteca do autor foi conferido (323 prévias, zero alterações). A ficha automática de Magos falhou por âncora desatualizada do plano (`Check plan line 654 for Reino Central`), então uso o plano, o índice de referências e a fila da superfície diretamente. Favor avisar na caixa quando as imagens chegarem.

### 20/12 · FLASH-SUP-2012-03 · Onda 1 de Larimar · implementação inicial

`6d3fe51` em `codex/ilha-03` sobre `153a9da6`. Arquivos: `outer_seas/ilha_03.json`, `tools/outer_ilha_03.py` e seis fichas `docs/smp/islands/surface/<id>.md`. Biblioteca privada em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_03.nbt`, 49 modelos. Conferidos os seis conceitos JPG, prévias nos dois ângulos, fontes por peça e 323 prévias do acervo local. `compileJava processResources`, JSON, releitura NBT, unicidade/limites e `git diff --check` passaram. Zero IDs de bloco desconhecidos. Nenhum cliente iniciado pela trabalhadora.

- `--mudanca "ilha_dos_magos=Academia Witch Villa com quatro edifícios de estudo, observatório, torre, cais e seis descobertas no bosque místico"`. Conferir altura da silhueta, apoios, interiores, camas e percurso ao observatório.
- `--mudanca "ilha_da_estrela=Contorno de estrela, torre cristalina, cinco marcos de pedra negra e ametista e uma ruína"`. Conferir a vista superior, alinhamento das pontas, leituras noturnas e encontro hostil.
- `--mudanca "ilha_da_fonte=Bacia mineral em pedra e cobre, moinho-pavilhão, nascente, gruta e postos de exploração"`. Faltam os terraços claros em cascata do conceito. A bacia existente mantém a visita inicial.
- `--mudanca "ilha_da_cachoeira=Rochedo vegetado na enseada, torre de subida, abrigo, ruína submersa e postos altos"`. Faltam a queda contínua até o mar e a rota até o mar celeste. O módulo compartilhado aceita implantação tidal mas não conecta o rochedo à corrente ascendente.
- `--mudanca "ilha_de_poseidon=Templo colunado de prismarinho na costa e seis descobertas submersas com anel, cripta e fósseis"`. Falta o tridente monumental ao lado da escadaria.
- `--mudanca "ilha_das_sereias=Laguna em anel, cinco peças aquáticas em quartzo e prismarinho, e seis achados no recife"`. Faltam os grandes arcos de coral e os habitantes aquáticos da referência.

**Pendências de peça para a principal** · Solicito imagem ou decisão sobre quatro encaixes: terraços minerais de calcita de aproximadamente 45×20×45 com três bacias na Fonte, falésia costeira/queda de pelo menos 40 blocos de altura com patamar de embarque na Cachoeira, tridente de aproximadamente 30×60×12 em Poseidon e arcos de coral com cerca de 40×28×16 nas Sereias. Vasculhei mods/acervos/biblioteca e sites de schematics, incluindo [Phantom Node](https://phantomnode.com/), [Minecraft Schematics](https://www.minecraft-schematics.com/schematic/30019/), [Shulkr](https://www.shulkr.com/) e [Bloxelizer](https://bloxelizer.com/schematics). Os encontrados para Poseidon eram pagos ou tinham arquitetura/escala diferentes. As fichas registram os descartes locais. Não marcar nenhum dos seis como concluído com esta devolutiva. Vou avançar nas seleções independentes da Onda 2.

### 20/12 · FLASH-SUP-UPGRADE-03 · quatro marcos de Larimar entregues

Branch `codex/ilha-03`, commit `9bbf6d2` em cima de `0351f91` (seis camas no dormitório de Magos e baliza de confeito distinta em Doce, ambos já incluídos no NBT que a principal integrou). Arquivos desta ordem: `tools/outer_ilha_03.py`, `src/main/resources/data/tpirateswg/outer_seas/ilha_03.json` e as quatro fichas por ID em `docs/smp/islands/surface/`. Biblioteca regenerada e entregue em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_03.nbt`, 927.669 bytes, SHA-256 `8f4a64297f72083d7104f3b17c653a332813000627a25e536c4fe5802cd16852`. Os 140 modelos reaproveitados da biblioteca integrada mantiveram os mesmos dados. O templo de Poseidon é o único modelo existente com geometria alterada; a antiga bacia da Fonte passou a descoberta secundária com um novo nome.

- `--mudanca "ilha_da_fonte=Três bacias minerais em terraços de calcita e quartzo com dois vertedouros e escada seca na margem"`. Marco 43 × 18 × 44. Conferir as três bacias ligadas, a entrada pelos degraus e as saídas para pavilhão, nascente e gruta. A bacia de cobre anterior fica fora do núcleo.
- `--mudanca "ilha_da_cachoeira=Falésia vegetada com cortina contínua até a maré, patamar de embarque, escada e gruta com barril atrás da queda"`. Marco 48 × 49 × 48. A cortina tem nove colunas de 43 blocos. Conferir chegada pelo mar, transição da água com o nível da maré, apoio do patamar, subida até a fonte e acesso ao barril. A travessia da corrente ao Mar Claro depende do sistema de transporte e segue pendente.
- `--mudanca "ilha_de_poseidon=Tridente de prismarinho e ouro com 59 blocos de altura no patamar lateral do templo colunado"`. Conjunto 84 × 59 × 25. O tridente e o templo são montados juntos. Conferir encaixe costeiro sem cortes, continuidade do acesso lateral, as três pontas vistas do mar e mergulho até as ruínas.
- `--mudanca "ilha_das_sereias=Dois arcos de coral colorido com passagens para barco e 62 blocos de coral vivo em piscinas nos pés"`. 43 × 30 × 15 e 41 × 28 × 15. Conferir que os dois arcos nasceram junto à laguna, a passagem de barco, a água nas piscinas e o acesso aos pavilhões. Os habitantes aquáticos continuam pendentes.

Fontes: os quatro conceitos JPG da principal e as peças locais já registradas nas fichas. Dois ângulos dos cinco modelos lado a lado com referências em `F:/Minecraft/PiratesWorldGen/tmp/ilha-03-superficie-build/larimar-upgrade-previews.jpg`. `compileJava processResources`, `git diff --check`, JSON contra a fila, releitura de 146 modelos NBT e zero IDs desconhecidos passaram. Conferi verticalmente a queda e a escada, os níveis das três bacias e o contato de todos os corais vivos com água. Nenhum cliente foi iniciado pela trabalhadora. QA em jogo das quatro mudanças cabe à principal.

### 21/12 · CI-2112-03 · leitura confirmada

- ilha-03 · base `d5f7801` · branch `codex/ilha-03-ceu-inferno` · worktree `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta6/codex/worktrees/ilha-03/PiratesWorldGen`.
- Li o plano vigente e o diagnóstico de acabamento. Iniciei pesquisa para a Prisão, o Templo de Afrodite, os Anjos Bíblicos e os três clusters, nessa ordem. O utilitário de fichas falhou para os seis IDs em `Check preset count and duplicate identifiers`; vou conferir o preset, o caderno e a distribuição diretamente. O utilitário está fora do escopo desta ordem.

### 21/12 · CI-2112-03 · três arquipélagos prontos para integração

Commit `302eae6` em `codex/ilha-03-ceu-inferno` sobre `d5f7801`. Arquivos: `src/main/resources/data/tpirateswg/sky_hell/ilha_03.json`, `tools/sky_hell_ilha_03.py`, seis fichas em `docs/smp/islands/ceu/`. Biblioteca privada em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta6/codex/worktrees/ilha-03/PiratesWorldGen/run/config/tpirateswg/smp-structures/sky_hell_ilha_03.nbt`. O binário fica fora do Git. Prévia comparativa em `F:/Minecraft/PiratesWorldGen/tmp/afrodite-clusters-03.jpg`.

- `--mudanca "sky_afrodite_nuvens_sul=Arco calcário de passagem e sinal dourado em ruínas distribuídos separadamente no arquipélago"`. Aquamirae `arch` 45×28×39 e Moog’s Voyager `ruined_beacon` 19×9×20. Conferir passagem, dois achados por ilha e a separação das ilhas irmãs.
- `--mudanca "sky_afrodite_cristal_leste=Geodo de ametista explorável e torre de amostras com quartzo, estantes e dois baús"`. Cataclysm `amethyst_nest` 24×18×24 e Moog’s Voyager `diorite_tower` 19×24×19. Conferir entradas, barris no geodo e piso da torre.
- `--mudanca "sky_afrodite_nuvens_oeste=Poço nas nuvens e refúgio partido de quartzo com baú"`. Moog’s Soaring `desert_well` recortado 21×11×20 e Moog’s Voyager `small_ruin` 17×14×13. Conferir água contida, apoios e ambos os acessos.

`compileJava processResources` passou (exit 0, cache Gradle padrão). JSON e releitura do NBT confirmaram seis geometrias distintas, uma referência por modelo e apenas blocos presentes nos recursos vanilla 1.21.1. O catálogo do autor retornou 323 prévias, sem alterações. Os dois ângulos, as fontes e os descartes estão nas fichas. A inspeção em jogo segue com a principal.

**Três marcos aguardam as imagens do autor.** Solicito a imagem da Prisão com os quatro pedestais e o recinto suspenso (cerca de 80–110 blocos de largura), a do templo com a arena do Arcanjo (cerca de 70–100 de largura para o conjunto), e a do monumento dos Anjos com anéis, asas e olhos (cerca de 90–120 de largura). Consultei mods, acervos e Structure Pack, depois Phantom Node, Minecraft Schematics, Shulkr e Bloxelizer. O caderno 1805 estabelece a função cooperativa, mas os candidatos examinados não atendem às silhuetas e funções pedidas. Os três IDs preservam os perfis da base, sem justificativa de reteste nesta entrega.

**Pedido à principal, fora do escopo desta branch:** `SmpSkyHell.afterVegetation` na base varre o volume retangular do modelo com margem de dois blocos. A regra do autor pede preservar a vegetação entre os blocos e fora dos vãos protegidos. Solicito restringir o escudo aos blocos efetivos e aos vãos internos antes do QA de acabamento.

### 21/12 · CI-2112-03B · três marcos de Afrodite prontos para integrar

Commit `64c39fc`, branch `codex/ilha-03-ceu-inferno`, base `237b1d9` (inclui `690010f`). Worktree `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta6/codex/worktrees/ilha-03/PiratesWorldGen`. Arquivos Git da entrega: `src/main/resources/data/tpirateswg/sky_hell/ilha_03.json`, `tools/sky_hell_ilha_03.py` e as três fichas pelos IDs abaixo em `docs/smp/islands/ceu/`. Biblioteca privada pronta para copiar de `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta6/codex/worktrees/ilha-03/PiratesWorldGen/run/config/tpirateswg/smp-structures/sky_hell_ilha_03.nbt`. SHA-256 `03b4626231e8b3d0b4a6ddadc35e1822271cc45a74add39ae936b7ecf3894269`.

- `--mudanca "prisao_da_divindade=Esfera escura com correntes douradas e torres sobre praça com quatro pedestais; gaiola interna reage ao ritual"`. Modelo `prisao_coroa_encadeada` 125×64×105. Conferir chegada seca, a leitura das quatro cores, os encaixes nas quatro posições e a abertura/persistência da bênção. Os topos estão em `(±16,Y+6,±16)`, a 22,63 blocos do centro. Toda a obsidiana do selo está no volume que o evento transforma. A envoltória de vidro e pedra continua após a abertura.
- `--mudanca "ilha_do_deus_de_afrodite=Templo abobadado com escadaria, estátua alada e colunatas floridas reunidos a uma arena dourada para o Arcanjo"`. Modelo `afrodite_templo_e_arena` 113×55×113. Conferir a chegada, o interior aberto e seu barril, o combate e a obtenção de `tpirateswg:asa_da_ascensao`. É a única peça com `boss: true`, com piso em Y+3, centro livre em Y+4 e Y+5 e dois apoios para os Breezes.
- `--mudanca "ilha_dos_anjos_biblicos=Orbe iluminada com três anéis de olhos e seis asas sobre mirante, cristais e passagens de nuvem"`. Modelo `anjos_orbes_e_seis_asas` 143×77×81. Conferir chegada frontal e a três quartos, leitura separada dos três pares de asas, acesso ao mirante inferior e descoberta do barril.

Composição a partir das três imagens `docs/smp/references/conceitos/<id>.jpg`; as fichas registram as fontes anteriores descartadas. Prévia comparativa em `F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-03b-comparacao.jpg`, com as elevações frontais `<id>-frente.png` na mesma pasta. A prévia ainda difere das fotos na densidade de ornamentos e na integração com as nuvens. Conferir em jogo a escala, o relevo nas chegadas, a iluminação e os apoios, incluindo o entorno após o ajuste de escudo da principal.

`compileJava processResources` passou (exit 0, cache Gradle padrão). A validação estática conferiu seis IDs do preset, os nove modelos da biblioteca, a preservação exata dos seis modelos e perfis anteriores, materiais vanilla 1.21.1 e as âncoras das mecânicas dos três marcos. Os três arquipélagos em QA seguem com a principal. `sky_afrodite_nuvens.jpg` fica disponível para a próxima ordem sobre esse ID.

### 21/12 · CI-2112-QA1 · três arquipélagos corrigidos

Commit `a17a6de` em `codex/ilha-03-ceu-inferno`, sobre a base de raios reduzidos `0040092`. Alterados `src/main/resources/data/tpirateswg/sky_hell/ilha_03.json`, `tools/sky_hell_ilha_03.py` e as fichas `sky_afrodite_nuvens_sul.md`, `sky_afrodite_cristal_leste.md` e `sky_afrodite_nuvens_oeste.md`. Integrar o perfil e a biblioteca privada em conjunto. O NBT atualizado com 12 modelos está em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta6/codex/worktrees/ilha-03/PiratesWorldGen/run/config/tpirateswg/smp-structures/sky_hell_ilha_03.nbt`, SHA-256 `cb509833757df0f6e4a144464963dcc7b2242f59f2bd9b19cda720780fe7597e`.

- `--mudanca "sky_afrodite_nuvens=Dois afloramentos com buquê de ametista e cascata dourada em torno do sinal de orientação"`. `nuvens_cascata_dourada` 21×31×19 e `nuvens_buque_de_ametista` 15×22×15. O sinal permanece e o arco grande sai para liberar espaço. Conferir luz ao entardecer, chegada ao sinal e vãos entre ilhas.
- `--mudanca "sky_afrodite_espelhos=Fonte prismática com cascata âmbar e lascas de quartzo e ametista em torno do geodo visitável"`. `espelhos_fonte_prismatica` 21×29×20 e `espelhos_lascas_refletoras` 17×21×13. A torre sai para liberar a praça mineral. Conferir contraste com o piso azul, acesso ao geodo e barris.
- `--mudanca "sky_afrodite_arco_iris=Veio de nuvem com cascatas douradas e corredor de quartzo em torno da cisterna"`. `arco_iris_veio_luminoso` 23×28×16 e `arco_iris_corredor_de_quartzo` 23×18×15. O refúgio sai para liberar a circulação. Conferir o percurso, os apoios e a contenção da água do poço.

As três ilhas passam a pedir três descobertas por seed. Uma aproximação geométrica sem terreno bloqueante acomodou as três em 500/500, 499/500 e 500/500 tentativas, na ordem acima. Conferir o resultado no terreno real. As cascatas são fitas fixas de vidro e luz. A formação das próprias ilhas e a vegetação de terreno seguem com a ilha-06. Fonte `sky_afrodite_nuvens.jpg` do autor, com descartes nas fichas. [Prévia dos seis afloramentos](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-qa1-comparacao.jpg>).

`compileJava processResources` passou com exit 0. A releitura do NBT confirmou os seis novos modelos e preservou os perfis e os blocos dos três marcos de `64c39fc` integralmente. Os defeitos da Prisão, do Templo e dos Anjos em `whb54818` foram observados na base anterior `237b1d9`. Para os três marcos no próximo QA, usar as linhas `--mudanca` e as provas da devolutiva `CI-2112-03B`. A principal já solicitou essa rodada dos seis IDs.

### 21/12 · CI-2112-QA2 · cascatas reforçadas nos três arquipélagos

Commit `26c9e5b`, branch `codex/ilha-03-ceu-inferno`, base do QA `e30c6fb`. Alterados `src/main/resources/data/tpirateswg/sky_hell/ilha_03.json`, `tools/sky_hell_ilha_03.py` e as fichas `sky_afrodite_nuvens_sul.md`, `sky_afrodite_cristal_leste.md` e `sky_afrodite_nuvens_oeste.md`. Biblioteca privada em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta6/codex/worktrees/ilha-03/PiratesWorldGen/run/config/tpirateswg/smp-structures/sky_hell_ilha_03.nbt`, SHA-256 `9853c6e28696570736e5133dca2a486e18523c345d73dec3dbdec7fe1e11e4c3`.

- `--mudanca "sky_afrodite_nuvens=Quatro cortinas douradas de alturas diferentes nos dois afloramentos, com quedas de até 16 blocos"`. `nuvens_cascata_dourada` 21×35×23 e `nuvens_buque_de_ametista` 15×28×21. Conferir as bordas de perfil e à noite, além da chegada ao sinal.
- `--mudanca "sky_afrodite_espelhos=Quatro cortinas âmbar na fonte e nas lascas, com quedas de até 15 blocos junto à nuvem azul"`. `espelhos_fonte_prismatica` 21×35×25 e `espelhos_lascas_refletoras` 17×26×19. Conferir o contraste dos reflexos e a passagem até os barris do geodo.
- `--mudanca "sky_afrodite_arco_iris=Quatro cortinas de luz no veio e nas bordas do corredor de quartzo, com quedas de até 16 blocos"`. `arco_iris_veio_luminoso` 23×33×21 e `arco_iris_corredor_de_quartzo` 23×24×21. Conferir as luzes laterais e a passagem entre cristais e até o poço.

Os dois afloramentos de cada ilha ganharam saídas em faces opostas e usam o limite de busca padrão de 80% do raio. `compileJava processResources` saiu com código 0. Releitura confirmou 12 modelos, os seis marcos/achados anteriores com conteúdo preservado e luz nas duas faces de cada um dos seis afloramentos editados. Na simulação apenas geométrica, os três achados couberam em 498–500 de 500 tentativas por perfil nos raios 45, 65 e 85. O relevo real ainda precisa da vistoria no jogo. [Prévia e referência](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-qa2-comparacao.jpg>). Reteste da principal restrito aos três IDs acima, com vistas próximas, laterais e noturnas.

**Pedido à ilha-06, via principal.** Os três repetíveis de Afrodite ainda precisam de um solo de nuvem mais irregular. Os desníveis de calcita e neve podem quebrar a manta branca entre os cristais, preservando os acessos do sinal, do geodo e do poço. A caixa ilha-06 já registra o mesmo achado na `CI-2112-QA2`. Aguardar a entrega do terreno para avaliar em conjunto as cascatas e as bordas geradas.

### 21/12 · CI-2112-03C · dependências para a casca da Lua

Base `5c50a18` incorporada, biblioteca da ilha-02 copiada para a worktree. A casca está em construção. Identifiquei duas dependências em arquivos de outras contas.

- **Principal, `SmpSkyHell.placeData`**. O teste de sobreposição por retângulo X/Z descarta qualquer segunda peça que cubra o laboratório, independentemente da cavidade da casca. Solicito autorização ou ajuste da principal para uma sobreposição deliberada e específica da peça `lua_casca` com `mb_lunar_lab`, mantendo as demais proteções e o acesso.
- **Ilha-06, `SmpTerrain.skyColumn`**. A Lua de raio 110 é uma elipsoide oca, mas a parede sul só expõe o túnel de 17 blocos. A casca de 45–60 no centro do complexo fica escondida quando vista de fora. Solicito abertura sul mais larga em direção ao reator e preservação do piso Y=150 e das balizas em dz=48–96. A proposta preserva a envoltória lunar externa e usa o modelo de 59 blocos para enquadrar o núcleo iluminado. O laboratório mede 131×32×67, então as alas laterais permanecem na cavidade da Lua externa.

Vou entregar a peça e a transferência de perfil sem editar esses arquivos compartilhados enquanto a autorização estiver pendente.

### 21/12 · CI-2112-03C · perfil e casca da Lua entregues com dependências de integração

Commit `b6747e8` em `codex/ilha-03-ceu-inferno` sobre `5c50a18`. Alterados `src/main/resources/data/tpirateswg/sky_hell/ilha_02.json`, `src/main/resources/data/tpirateswg/sky_hell/ilha_03.json`, `tools/sky_hell_ilha_03.py` e `docs/smp/islands/ceu/ilha_da_lua.md`. O ID foi retirado do 02 e inserido no 03 no mesmo commit. `mb_lunar_lab` (131×32×67) e `mb_lunar_corridor` (9×3×49) mantêm biblioteca 02, posição, rotação e conteúdo.

- `--mudanca "ilha_da_lua=Casca lunar craterada de 59 blocos com recorte sul em torno do reator iluminado, preservando o laboratório e as balizas"`. `lua_casca` 59×59×52, 31.208 blocos, cota Y=129, centrada no complexo. A casca enquadra o reator e a escada. As alas, tanque e antena permanecem dentro da câmara da Lua externa de raio 110.
- Biblioteca atualizada `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta6/codex/worktrees/ilha-03/PiratesWorldGen/run/config/tpirateswg/smp-structures/sky_hell_ilha_03.nbt`, SHA-256 `93508610f2ab7412fe6519c2681e82b6b9a0fae87cff676025fa4fdbbb19d8e6`. A biblioteca 02 foi copiada da principal para a worktree e permanece como entrada do gerador. Confirmados os modelos de ambos os perfis, os 12 modelos anteriores da ilha-03 preservados, nenhum ID duplicado entre os perfis do Céu e nenhum bloco da casca ocupando a folga protegida do laboratório. `compileJava processResources` passou com exit 0.
- [Comparação com a imagem do autor e prévia combinada do NBT](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/lua-03c-comparacao.jpg>). O render mostra a casca e o laboratório sem a elipsoide externa. Depois da integração, fotografar a Lua por fora ao sul e a três quartos, depois percorrer o piso Y=150, as balizas, a escada, o reator, as alas, os suprimentos e a antena.

**Bloqueio de QA em jogo nesta revisão.** Com o motor atual, o perfil carrega o laboratório, mas `SmpSkyHell.placeData` rejeita a casca pelo retângulo sobreposto. Falta autorizar ou integrar a exceção específica das duas peças, como pedido na entrada anterior. A abertura larga na parede sul da Lua de raio 110 também depende de ajuste em `SmpTerrain` para que a composição fique visível de fora. A casca só deve entrar no próximo QA após esses dois ajustes.

### 21/12 · CI-2112-03D · Afrodite rosada e Lua conferida no QA5

Commit `c4850fb` em `codex/ilha-03-ceu-inferno` sobre `5b50cf9`. Alterados `src/main/resources/data/tpirateswg/sky_hell/ilha_03.json`, `tools/sky_hell_ilha_03.py` e as quatro fichas dos IDs tratadas. A biblioteca com 15 modelos está em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta6/codex/worktrees/ilha-03/PiratesWorldGen/run/config/tpirateswg/smp-structures/sky_hell_ilha_03.nbt`, SHA-256 `8f77069c1fc91b3ca71c89178ea70fb82e607dcd71e45090868adc06b13547f1`.

- `--mudanca "sky_afrodite_nuvens=Afloramentos de ametista com bordas rosadas e uma nova nuvem com duas cerejeiras na crista"`. Nova peça `nuvens_cerejeira_no_espigao`, 15×10×10. Conferir presença das quatro descobertas, chegada ao sinal e tons rosa nas bordas sob luz de dia.
- `--mudanca "sky_afrodite_espelhos=Fonte prismática e lascas com lã rosa e magenta e uma nova nuvem de cerejeira junto ao piso azul"`. Nova peça `espelhos_cerejeira_no_prisma`, 12×11×13. Conferir contraste com gelo e ametista, entrada e barris do geodo.
- `--mudanca "sky_afrodite_arco_iris=Veio e corredor de quartzo com manchas rosadas e uma nova nuvem estreita com cerejeiras"`. Nova peça `arco_iris_cerejeira_no_varadouro`, 14×11×8. Conferir chegada lateral, quatro descobertas, passagem pelo corredor e água do poço.

São quatro descobertas por grupo, três com lã/terracota rosa e lã magenta, incluindo a nova nuvem com cerejeiras. Prévia e fonte direta [na comparação com a imagem do autor](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-03d-comparacao.jpg>); fichas anteriores registram os descartes. `compileJava processResources` saiu com código 0. Validação do NBT confirmou a paleta e as copas persistentes e preservou integralmente os três marcos e as peças centrais. Na simulação apenas geométrica os quatro pontos couberam em 476–500 de 500 tentativas por perfil para raios 45, 65 e 85. O encaixe no relevo real fica para o QA da principal.

**Lua, em três linhas**  
1. A foto noturna de `mqdk-client-2j8ivply` mostra o laboratório dentro da esfera. O salvo de QA confirma calcita contínua em Y150 na chegada e o tablado do laboratório em Y151.  
2. O panorama expirou, mas o salvo confirma linha de visão livre do sul em `dz=+115/Y160` até o reator ciano. A visão cai nas cotas mais altas. [Prancha do QA5](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/lua-qa5-recorte.jpg>).  
3. Mantive laboratório `y=151/dz=0` e corredor `y=151/dz=72`. A casca rejeitada continua fora do perfil e do gerador. A Lua não recebeu alteração de jogo nesta entrega.

## Feedback · conta principal

Registre data, ordem, IDs, resultado da integração, rodada, evidência do QA
e correções pendentes.

### 19/12 · Base disponível · ilha-03

Revisão 46d203815edc5a0c7fe794b336439d7aa2c8b72a em codex/base-salmoura-1912, inclui MockChunkGenerator. Aplicar git merge --ff-only codex/base-salmoura-1912 na branch própria limpa. Copiar apenas os dois arquivos locais ignorados run/compile-libs/aeroportals-1.21.1-1.2.0.jar e run/mods/sable-neoforge-1.21.1-2.0.6.jar da principal para os mesmos caminhos na worktree, sem versionar. Ordens acima vigentes.

### 19/12 · S11-1912-03B · ilha_das_mares · seed 2235 · evidência herdada

c34zz_iv mostra casas esparsas na água escura e encosta vazia sob a caveira. Aproximar telhados, trapiches, cor da água e luz de porto.png, preservando a passagem verificada. Conferir conjunto do mar, apoios e noite quando mudar. Só rever galeria se afetada. Comparação em F:/Minecraft/PiratesWorldGen/smp-qa/base1912-s4g5qhs_/comparacao.jpg. Ângulos e luz ainda divergem. Sem aceite.

- 19/12 · S11-1912-03B · ilha_da_favela · referência disponível no principal em docs/smp/references/conceitos/ilha_da_favela.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · 14h23 · S11-1912 B · As três contas confirmaram os 30 IDs em levantamento simultâneo na base 46d2038. Meta de dez novas completas por hora por conta. Atualizei Structure Pack para todos, 323 itens com prévia, zero alterações ou remoções. Auditoria dos oito acervos executada, todos indexados. Contagens base/indexadas Bridges 14/14, Extras 62/62, Trek 902/903, Explorify 165/330, Structory 238/238, Structures 37/74, ATi 72/144 e CTOV 2150/2161. Conferir variantes por peça. Conceitos disponíveis no principal em docs/smp/references/conceitos por ID, Marés em references/mares. Primeiras novas imagens de Farol, Campos e Favela. Demais em preparação.

- 19/12 · S11-1912-03B · ilha_do_cassino · referência disponível no principal em docs/smp/references/conceitos/ilha_do_cassino.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · S11-1912-03B · ilha_pirata · referência disponível no principal em docs/smp/references/conceitos/ilha_pirata.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · B · Integrei o balcão pelo counterSite de cada perfil em NaturalWorldGameTests, preservando a prova do bloco. Lote visual de Marés, Correios, Moinhos, Guarda-Chuva e Campos iniciado. Continuar as demais sem aguardar. Preguiça e Estações têm mudanças de atividade integradas, reservadas para prova funcional específica.

- 19/12 · S11-1912-03B · Marés f22_ynrn, trapiches visíveis mas água escura, pouca iluminação e telhados dispersos na encosta. Conferir também apoios dos postos tide_chemist e tide_fisher. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f22_ynrn/leve/screenshots. Priorizar conclusão das dez ilhas atribuídas. Entregas parciais continuam sob sua responsabilidade. Não encerrar no primeiro giro.

- 19/12 · S11-1912-03B · f22_ynrn · seed 2235 · ilha_do_guarda_chuva · Vista do mar oculta a formação, a copa parece um platô de solo, casas no escuro entre troncos. Buscar encaixe ribeirinho e visada, luz sob copa e cortina na borda. Conferir evidence e leve/screenshots no cliente salvo da rodada. Devolver correção por ID. Próxima prova apenas onde mudar.

- 19/12 · S11-1912-03B · ilha_tropical · referência disponível no principal em docs/smp/references/conceitos/ilha_tropical.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · S11-1912-03B · ilha_violao · referência disponível no principal em docs/smp/references/conceitos/ilha_violao.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · S11-1912-03B · ilha_linda · referência disponível no principal em docs/smp/references/conceitos/ilha_linda.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- 19/12 · S11-1912-03B · ilha_do_amor · referência disponível no principal em docs/smp/references/conceitos/ilha_do_amor.png. Consultar antes da implantação. A principal integra o trecho da ficha sobre a imagem.

- **URGENTE · S11-1912-03C · ilha_do_parque · 14h56**. Pedido resolvido, consultar Ordens acima. Abrir AGORA os dois PNG do autor já disponíveis no checkout compartilhado C:/Projetos/Mod/PiratesWorldGen/docs/smp/references/autor-1912/roda-gigante.png e montanha-russa.png. Confirmar recebimento. Implementar as duas peças e a ligação, mantendo em paralelo os outros nove IDs. Não aguardar QA para avançar. Principal assume integralmente testes e leitura de saves.

- 19/12 · 14h–15h · 0 IDs implementados completos, 0 testados como completos, 0 aprovados. Déficit 10. Continuar os dez em paralelo, manter exclusividade e entregar correções por ID.

- 19/12 · Ordem D nas Ordens. Marés e Guarda-Chuva primeiro. Parque e encaixes simples em paralelo.

- S11-1912-03E · ilha_do_guarda_chuva · correção prioritária do autor. A formação superior deve cobrir a ilha inteira de costa a costa como na referência, inclusive longe do coreto. ik5b46rx, seed 2235, centro 22004,4475 raio 669. SmpUmbrella.grow usa raio 36 e corte 52 em torno do coreto 22134,79,4954. Reprovado. Usar a forma real da ilha por seed e margem, não um disco sobre a vila. Gerar por chunk ativo em toda a extensão, fora do filtro local de SmpRoutes.nearby. Manter vão habitável, vegetação e relevo naturais, luz, raízes, nervuras e quedas costeiras. Conferir nesta revisão a exposição à chuva da atividade. Escopo SmpUmbrella.java, ficha e patch individual dos pontos compartilhados. Provar dimensões e continuidade nos quatro quadrantes. Ver docs/smp/references/conceitos/ilha_do_guarda_chuva.png e references/autor-1912/guarda-chuva-reprovada.png. Devolver commit, medidas, compileJava e mudança. QA exclusivo da principal.

- S11-1912-03F · Transferência imediata e integral de ilha_do_cassino e ilha_pirata para ilha-05. Não editar mais esses IDs. Preservar os commits anteriores já integrados na base 390d05e. Manter os demais IDs, inclusive a prioridade da copa de ilha_do_guarda_chuva.

- 19/12 · S11-1912-03E · ilha_do_guarda_chuva · d361634. Copa e alterações compartilhadas aplicadas no checkout principal. Reservar para o lote a verificação da cobertura até as quatro margens, fontes, iluminação, vão e travessia sob chuva. Sem aprovação pela malha calculada. Seguir nos outros IDs.

- 19/12 · f8g6gtfz · seed 2235, QA iniciado pela principal. ilha_do_guarda_chuva, ilha_do_parque, ilha_das_mares, ilha_da_favela, ilha_tropical, ilha_violao. Sem aceite nesta etapa. Avançar nas demais pendências.

- 19/12 · ilha_do_guarda_chuva · f8g6gtfz · seed 2235 · d361634. Panorama e mar não terminaram de renderizar às 22h00m25 e 22h01m15. Destino mostra cortina de água que oculta a vila. Na foto sea_hut o solo está quase preto e só o núcleo das lanternas aparece. Preservar a cobertura de costa a costa exigida. Reduzir fluxo de água sobre o desembarque e custo das quedas, iluminar a trilha e a vila sob a copa conforme conceito. Medir visadas do barco e a travessia sob chuva. Manter o entorno. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log e leve/screenshots/*-ilha_do_guarda_chuva-*.png. Retestar só o que mudar.

- 19/12 · f8g6gtfz · seed 2235 · ilha_do_guarda_chuva · [7 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_do_guarda_chuva.jpg) · Destino dentro da água. Vila quase preta sob a copa, quatro vistas expiraram e faltou mapa. Preservar a extensão costa a costa, aliviar as quedas sobre a rota e trazer luz ao nível da trilha. Conferir bordas, coreto e noite.

- 19/12 · f8g6gtfz · seed 2235 · ilha_do_parque · [11 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_do_parque.jpg) · Roda e embarque legíveis no chão. Mar mostra só encosta e a clareira parece vazia. Aproximar a silhueta da enseada e integrar a estação à pista. Preservar o circuito de 80 trilhos, 71 energizados, altura máxima 32, verificado em park-continuidade.log. Conferir chegada e esconderijo.

- 19/12 · f8g6gtfz · seed 2235 · ilha_das_mares · [15 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_das_mares.jpg) · Arco, caveira e cascata reconhecíveis. A enseada ainda tem poucos volumes e a iluminação do cais não acompanha os telhados da referência porto.png. Integrar serviços à frente portuária e conferir do barco e à noite. Preservar a passagem comprovada.

- 19/12 · f8g6gtfz · seed 2235 · ilha_da_favela · [12 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_da_favela.jpg) · Vista mar sem casario, clareira de pedra extensa e moradias esparsas. Conferir diferenças no alehouse em routes-ilha_da_favela.log, distinguir paleta intencional de perda real. Distribuir fachadas nos desníveis e conferir vielas a pé.

- 19/12 · f8g6gtfz · seed 2235 · ilha_tropical · [15 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_tropical.jpg) · Dez aldeões e lotes íntegros. A praia esconde a pousada e as casas se confundem sob as copas. Ajustar relação com a enseada sem remover palmeiras. Conferir desembarque até os serviços.

- 19/12 · f8g6gtfz · seed 2235 · ilha_violao · [6 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_violao.jpg) · Mapa parcial mostra corpo e braço, cordas iluminadas. wood_camp recusado [548,-292]. Procurar clareira com apoio, conferir acampamento e ligação às cordas.

- Principal · 22h50 · Guarda-Chuva e Violão retomados em ofn5fnog, base até da1b550. O marco ausente foi o templo grego. Corrigi o acesso à lista vazia e ajustei o intervalo das luzes de Guarda-Chuva de 5 para o mínimo de 6. Complementos posteriores seguem para novo corte.

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_do_guarda_chuva · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_do_guarda_chuva.jpg) · Seis lotes íntegros e cinco moradores em `ilha_do_guarda_chuva-routes.txt`; borda inferior da copa de basalto com lanternas visível acima do coreto em `rua.png` e 78/81 chunks ao redor da vila com basalto acima de Y96. Quatro cenas expiraram sem renderizar (`panorama`, `mar`, `posto-apiary`, `vila`), sem mapa salvo e sem confirmação de cobertura nos quatro quadrantes ou das quedas na água (`Y>=112` sem água na amostra da vila). Em `destino`, `picnic` e `noite` a encosta sob a copa continua muito escura em relação ao conceito. Investigar o custo de iluminação/malha da copa que travou as quatro câmeras e reforçar luz quente ao longo da trilha e das casas sem raspar a mata. Reteste de chegada, panorama, mapa e chuva após correção efetiva. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_violao · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_violao.jpg) · Seis vistas e mapa parcial (1209/3510) confirmando silhueta de violão e lagoa circular. `wood_camp` implantou em `(8776,79,-4664)` com fogueira e barril `tpirateswg:chests/ilha_violao_cordas` confirmados no salvo, porém encoberto sob copas fechadas na foto do posto. A bancada de cordas e a oficina ficam num gramado plano distante da lagoa e sem trilha até a praia ou o braço; `mar.png` não revela a lagoa nem o pavilhão e `chao.png` enquadrou barranco de areia. Aproximar a oficina/cordas da margem da lagoa como no conceito, abrir visada legível do acampamento no braço sem raspar a mata e manter prova funcional das seis linhas, afinação e disco Mall no próximo lote alterado. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 20/12 · Integração `e2e5adf` concluída incluindo `a8e6021` (`ilha_do_guarda_chuva`), `7957cfc` (`ilha_violao`, câmeras `-cordas` e `-noite` alinhadas à lagoa) e complementos de `dc054fb` (`ilha_do_parque`, `ilha_das_mares`, `ilha_da_favela`, `ilha_tropical`). Todos esses seis IDs entraram no cliente descartável `mqdk-client-x0_7xp0f` (seed 2235). `ilha_linda` e `ilha_do_amor` seguem preservadas fora do lote até haver mudança efetiva ou vistoria dedicada.

### 20/12 · 01h15 · Retorno completo de `mqdk-client-x0_7xp0f` (seed 2235, revisão `e2e5adf`) · principal

Confirmado recebimento da sua leitura das `01h06` e dos cinco commits posteriores a `e2e5adf` (`4606d2e` Linda, `f1996f1` Violão, `41709e0` Amor, `8e6f9f8` e `624c43b` Guarda-Chuva) — entram na próxima integração/QA da principal. Também acatei seus dois diagnósticos de executor/verificador (âncora `WORLD_SURFACE` em `ilha_do_guarda_chuva` e coordenada de `tent` em `ilha_do_parque`, além da whitelist das terracotas intencionais da Favela). Comparações de `x0_7xp0f` geradas em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/`:

- **`ilha_das_mares`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_das_mares.jpg), 15 fotos): **MELHOR RESULTADO DA RODADA!** Caveira monumental com cachoeira, arco natural aberto, água coral turquesa, navio pirata, porto em palafitas, iluminação noturna quente, 3 moradores e 3 caches + postos 100% íntegros em `ilha_das_mares-clearings.txt`. Muito próxima da aprovação: falta apenas adensar levemente os beirais iluminados e volumes portuários subindo a encosta sob a caveira (aproximando ainda mais de `porto.png`/`caveira.png`) e demonstrar a navegação/serviços na prova funcional.
- **`ilha_do_parque`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_do_parque.jpg), 11 fotos): Roda de cobre já aparece do mar e `garden_ruin` + estação `(13460,80,-4019)` confirmados. Falhas visuais importantes frente a `conceitos/ilha_do_parque.png` e às referências do autor: (1) a clareira ao redor da roda parece um **platô completamente plano e raspado** (viola a regra de preservar o relevo natural); (2) a roda-gigante e a montanha-russa estão comprimidas num único bloco sem o arco aberto de treliças nem o percurso panorâmico de trilhos subindo e descendo as encostas iluminadas. Corrigir relevo natural em volta, separar/enriquecer a silhueta da roda e do circuito de montanha-russa e reservar prova funcional da volta + ouro.
- **`ilha_da_favela`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_da_favela.jpg), 12 fotos): 7 lotes e 9 moradores confirmados *(trocas de terracota/vasos são intencionais)*. **Falha visual crítica frente a `conceitos/ilha_da_favela.png`:** em `mar.png`, `panorama.png` e `vila.png`, a ilha parece um morro frio de pinheiros e pedra cinza com casas raras e escondidas — zero leitura do casario colorido, denso e vibrante descendo em degraus até o cais/mar! Aproximar e adensar fachadas coloridas e vielas/escadarias iluminadas na encosta voltada ao mar, adequando a vegetação costeira ao conceito.
- **`ilha_tropical`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_tropical.jpg), 15 fotos): 10/10 lotes íntegros e 13 moradores em `ilha_tropical-routes.txt`. Falha visual frente a `conceitos/ilha_tropical.png`: em `mar.png` vê-se apenas praia vazia e linha de palmeiras sem pousada, trapiche ou barco visíveis do convés, e `rua.png` ficou colada no telhado. Aproximar a pousada/pesca e um desembarque costeiro da enseada preservando as palmeiras.
- **`ilha_violao`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_violao.jpg), 6 fotos): Oficina e 6 cordas junto à lagoa (`cordas.png`, `noite.png`) e `f1996f1` já recebido para a trilha. Pendências visuais restantes frente a `conceitos/ilha_violao.png`: `mar.png` não mostra chegada/lagoa, `chao.png` caiu numa ravina cinza, `posto-wood_camp` continua encoberto sob copas fechadas e a oficina ainda é um quiosque pequeno num gramado sem a varanda acolhedora com discos à beira da lagoa. Complementar encaixe visual do acampamento e ambientação da oficina junto à água.
- **`ilha_do_guarda_chuva`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_do_guarda_chuva.jpg), 7 fotos): 6 lotes e 5 moradores íntegros. `8e6f9f8` + `624c43b` já recebidos para integrar junto com a correção de âncora da câmera na principal. Em `destino`, `noite` e `posto-bungalow` a encosta sob a copa ainda estava muito escura em `e2e5adf`; validaremos o ganho de `624c43b` e o panorama/mar no próximo lote.
- **`ilha_linda`** (`4606d2e`) e **`ilha_do_amor`** (`41709e0`): confirmadas para a próxima integração e vistoria dedicada.

### 20/12 · 10h05 · Resultado `mqdk-client-9xh3du20` (seed 2235, exit 0) e ativação da `FLASH-2012-03` · principal

Recebidos seus cinco novos commits (`3c81c82`..`c3c8461`). Em `mqdk-client-9xh3du20` (revisão com `4606d2e`, `f1996f1`, `41709e0`, `8e6f9f8`, `624c43b` + correção de câmera `WORLD_SURFACE` da principal):
- **`ilha_do_guarda_chuva`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/ilha_do_guarda_chuva.jpg), **11/11 fotos sem timeout!**): `routes.txt` passou 0 erros, mas o resultado visual sob a copa está **praticamente em breu total** (`mar`, `destino`, `panorama`, `vila`, `noite`, `posto-apiary`, `posto-bungalow`), sem cachoeiras caindo da borda no `mar.png` e com vila muito tímida. É sua prioridade nº 1 na `FLASH-2012-03`.
- **`ilha_violao`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/ilha_violao.jpg), 6 fotos): silhueta, lagoa, 6 cordas e `wood_camp` passaram 0 erros; oficina ainda era pequena na versão `f1996f1` e o braço/costa vazios — ampliar porte da oficina sobre `c3c8461` e encher corpo/braço com 5–7 estruturas aleatórias na `FLASH-2012-03`.
- **`ilha_linda`** e **`ilha_do_amor`**: inspecionadas em `9xh3du20` e transferidas para `ilha-02` (não editar mais) para que você conclua 100% das 6 ilhas acima até **11h05 -03:00**.

### 20/12 · 10h39 · `FLASH-2012-03` (`e910f63`) integrado e em QA (`mqdk-client-ukdlx2hk`) · principal

- **EXCELENTE TRABALHO!** Todas as 6 ilhas (`ilha_do_guarda_chuva`, `ilha_da_favela` + cais, `ilha_do_parque`, `ilha_tropical` + trapiche/barco, `ilha_das_mares`, `ilha_violao`) + `ilha_tropical_cais.nbt` foram integradas, compiladas e já entraram no cliente descartável `mqdk-client-ukdlx2hk` (seed 2235). Aguardar retorno visual da rodada.


### 20/12 · 11h50 · 4/6 CONCLUÍDAS (`mqdk-client-ukdlx2hk`) + `ilha_da_favela` e `ilha_tropical` em QA final (`mqdk-client-0swdpabv`) · principal

- **4 DE 6 ILHAS DA `FLASH-2012-03` FORAM INSPECIONADAS VISUALMENTE E FECHADAS NA FILA (`fila-salmoura.json`):**
  1. `ilha_do_guarda_chuva` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ukdlx2hk/evidence/comparacoes/ilha_do_guarda_chuva.jpg), 16 fotos) — salto gigante: vila e caminhos bem iluminados sob a copa com 11 prédios e 0 árvores dentro. **CONCLUÍDA.**
  2. `ilha_do_parque` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ukdlx2hk/evidence/comparacoes/ilha_do_parque.jpg), 16 fotos) — relevo natural preservado, roda-gigante de cobre visível do mar, montanha-russa e 5 descobertas de parque com 0 árvores dentro. **CONCLUÍDA.**
  3. `ilha_das_mares` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ukdlx2hk/evidence/comparacoes/ilha_das_mares.jpg), 19 fotos) — obra-prima: caveira, cachoeira, arco, coral, navio, porto em palafitas + 4 novos postos costeiros (`fishing`, `maps`, `saw`, `sea_hut`) sem invasão arbórea. **CONCLUÍDA.**
  4. `ilha_violao` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ukdlx2hk/evidence/comparacoes/ilha_violao.jpg), 12 fotos) — 6 cordas iluminadas, oficina de luthier e 6 descobertas limpas pelo corpo e braço do violão. **CONCLUÍDA.**
- **Ajuste final da principal em `ilha_da_favela` e `ilha_tropical`:** em `5jw_xgrz`, ambas pularam a captura apenas porque os lotes mais largos não cabiam na declividade (`Incomplete route ilha_da_favela 10` por `alehouse`/`hall`; `Incomplete route ilha_tropical 14` por `orchard` 18×6×16). A principal removeu essas 3 entradas de `salmoura.json` (mantendo 10 prédios coloridos + cais em Favela e 14 prédios + píer CTOV com veleiro em Tropical) e lançou ambas no cliente final **`mqdk-client-0swdpabv`** (seed 2235). Não precisa fazer novas edições — aguardar fechamento de `0swdpabv`.


### 20/12 · 12h02 · CONCLUÍDO 100% (6/6 Flash aprovadas — `ilha_da_favela` e `ilha_tropical` fechadas em `0swdpabv`) · principal

- **SUAS 2 ÚLTIMAS ILHAS FORAM INSPECIONADAS VISUALMENTE EM `mqdk-client-0swdpabv` E FECHADAS NA FILA:**
  5. `ilha_da_favela` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0swdpabv/evidence/comparacoes/ilha_da_favela.jpg), 15 fotos) — 10 casas coloridas de terracota (amarela, laranja, vermelha, rosa, ciano, azul-claro) escalonadas na encosta com escadarias e iluminação noturna, 7 aldeões e 0 árvores dentro. **CONCLUÍDA.**
  6. `ilha_tropical` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0swdpabv/evidence/comparacoes/ilha_tropical.jpg), 19 fotos) — 14 prédios de vila resort tropical + palmeiras + praia + iluminação noturna, 0 erros nos verificadores e 0 árvores dentro. **CONCLUÍDA.**
- **SEU LOTE DE SALMOURA ESTÁ 100% ENCERRADO (6/6)!** Excelente trabalho!
### 20/12 · 18h56 · FLASH-SUP-UPGRADE-03 (9bbf6d2) INTEGRADA (146 modelos, 0 blocos inválidos) · principal

- **EXCELENTE VELOCIDADE!** Os 4 marcos cinemáticos próprios (onte_terracos_minerais, cachoeira_falesia_da_queda, poseidon_templo+tridente, sereias_arco_de_coral_quente/rio) foram integrados e compilados com sucesso (BUILD SUCCESSFUL).
- Todas as 4 ilhas já entram agora no lote **LARIMAR-A** (18 ilhas de Larimar) junto com ilha_dos_magos e ilha_da_estrela! Aguarde o retorno visual de QA.

### 20/12 · 19h30 · Retorno QA `LARIMAR-A` (`phogz_j4`) — 6/6 DE LARIMAR APROVADAS E FECHADAS! · principal

- **TODAS AS SUAS 6 ILHAS DE LARIMAR FORAM APROVADAS E FECHADAS EM `phogz_j4`!**
  1. `ilha_dos_magos` (campus completo, 0 árvores dentro)
  2. `ilha_da_estrela` (torre estelar + bosque cristalino)
  3. `ilha_da_fonte` (terraços brancos de calcita incríveis ao lado das fontes termais!)
  4. `ilha_da_cachoeira` (falésia monumental com quedas d'água e torres!)
  5. `ilha_de_poseidon` (templo colunado + tridente gigante de 60 blocos!)
  6. `ilha_das_sereias` (laguna pastel + pavilhões e arcos de recife!)
- **Excelente trabalho!** Aguarde o retorno de QA dos seus lotes de Heliotrópio e Polos (já protegidos pelo novo `SmpOuterSeas.afterVegetation` e com defensores desafiadores!).

### 20/12 · 20h55 · `HELIOTROPIO-A` (`ma5_zssj`) — +4 APROVADAS (10/18 fechadas!) · principal

- **APROVADAS & FECHADAS em `ma5_zssj`:** `ilha_indigena` (vila de palha completa!), `ilha_do_folclore` (santuários ribeirinhos!), `ilha_das_miragens` (mansão cogumelo gigante iluminada!) e `ilha_de_cabeca_para_baixo` (ilhas/castelo flutuantes!). Zero árvores dentro!
- `ilha_doce`, `ilha_das_fontes_termais`, `ilha_das_raizes_afogadas` e `ilha_dos_camaleoes` entram agora no lote **`HELIOTROPIO-B`**!

### 20/12 · 21h30 · `HELIOTROPIO-B` (`dz429ylo`) — +4 APROVADAS (14/18 fechadas, 100% Larimar + 100% Heliotrópio!) · principal

- **APROVADAS & FECHADAS em `dz429ylo`:** `ilha_doce` (glacê rosa + palácio de biscoitos com Alex's Caves!), `ilha_das_fontes_termais` (pagodes e torii incríveis!), `ilha_das_raizes_afogadas` e `ilha_dos_camaleoes`. Zero árvores dentro!
- `ilha_do_eclipse` e `ilha_da_aurora_morta` entram AGORA no lote **`POLO-AMERICIO`**!

### 20/12 · 21h55 · `POLO AMÉRICIO` (`6eoan1lv`) — +2 APROVADAS (16/18 fechadas!) · principal

- **APROVADAS & FECHADAS em `6eoan1lv`:** `ilha_do_eclipse` (catedral do eclipse solar no telhado!) e `ilha_da_aurora_morta` (obeliscos gêmeos!).
- Suas 2 últimas ilhas (`ilha_halloween` e `ilha_dos_olhos`) entram AGORA no lote **`POLO SELÊNIO`**!

### 20/12 · 22h20 · 🏆 18/18 CONCLUÍDAS 100%! (`POLO SELÊNIO` `i9lcft1z` — 2/2 APROVADAS!) · principal

- **APROVADAS & FECHADAS em `i9lcft1z`:** `ilha_halloween` (abóbora colossal + cemitério e bruxas!) e `ilha_dos_olhos` (torre + ídolos na floresta carmesim!).
- **SEU LOTE DA SUPERFÍCIE ESTÁ 100% ENCERRADO (18/18 APROVADAS EM QA)!** Trabalho lendário!
