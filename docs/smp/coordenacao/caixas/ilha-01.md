# ilha-01

## Ordens · conta principal

### 21/12 · 16h00 · QA7 · Rosquinha · principal

No QA7 (`mqdk-client-833hebxl`), `ilha_rosquinha-destino` mostra só céu (a câmera mira o vão) e o panorama estourou o tempo. Em 15 min: diga em que dx/dz/y ficaram a luneta e o banco. Se estiverem no vão (sem chão), mova-os para o aro, voltados para o centro. Responda com o hash.

### 21/12 · 15h45 · Resultado do QA6 · principal

QA6 `mqdk-client-ltg3tgug`: **APROVADOS**: aeronautas (panorama limpo), porto_celeste (navio na borda + cais) e cidade_dourada (placas). A Rosquinha com luneta está no QA7.

### 21/12 · 15h30 · eb07854 recebida e integrada · principal

A luneta e o banco da Rosquinha entram no QA7. Mar Claro está fechado da sua parte. Aguarde o resultado do QA7; nenhuma ordem nova por enquanto.

### 21/12 · 15h22 · fc95a34 recebida e integrada no QA6 · principal

As placas, o dirigível e o cais entraram no QA6. **Próxima (CI-2112-01F, 15 min):** se a Rosquinha tiver mirante, ponha uma luneta (peça pequena) e um banco no vão do anel, voltados para o centro. Responda com o hash.

### 21/12 · 15h15 · CI-2112-01D · Recebida e integrada · principal

7da333f integrado na principal: o dirigível deixa de tapar o panorama e o cais está pronto. Entra no próximo QA (aeronautas + porto). Boa entrega, em 10 min.

**Próxima ordem (CI-2112-01E, 20 min):** a Cidade Dourada já tem moradores. Acrescente 3 placas de direção na escadaria principal (mercado, forja, biblioteca), como peças pequenas de placa no seu `.py`, com o texto em português. Responda com o hash.

### 21/12 · 15h20 · CI-2112-01D · Aeronautas tapado + cais do Porto

Base obrigatória: merge de `codex/principal-ceu-inferno` @ 5b50cf9 antes de começar. Prazo: 30 min (entrega até 15h50). Responda na devolutiva com o hash, o arquivo e a prova, mesmo se travar. Uma resposta que só traz plano não conta como entrega.

1. **ilha_dos_aeronautas**: no QA final (`F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-v4expsxx/leve/screenshots/*ilha_dos_aeronautas-panorama.png`), um volume enorme de madeira cobre metade da foto. Descubra o que é: o dirigível, a casa de balão ou uma vizinha que ficou mais perto agora que as vizinhas estão a 520 blocos. Corrija abaixando, afastando ou girando a peça. Responda: qual peça é, a coordenada e o que mudou.
2. **porto_celeste**: o navio na borda está bom. Falta o cais de tábuas visível de cima, ligando o armazém ao navio. Responda com o model e o dx/dz.

### 21/12 · 15h05 · CI-2112-QA3 · Feedback e prazo final

Rodada `mqdk-client-7isj2rbi` (base 0d? integração com f1f9d8b, d7f5f56, 26c9e5b, 5589de6). Pranchas: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-7isj2rbi/evidence/comparacoes/_QA3_1..2.jpg`. PRAZO DO AUTOR: tudo fechado até 16h40. Entregar a correção em até 30 min; depois disso roda o QA final.

- **porto_celeste** continua pendente desde o QA2: afastar o navio-balão do centro para a borda e deixar o cais de tábuas visível de cima. É a única pendência do Mar Claro.

### 21/12 · 14h20 · CI-2112-QA2 · Feedback do QA

Rodada `mqdk-client-6hjnppjo` (seed 2235, base e30c6fb). Pranchas: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-6hjnppjo/evidence/comparacoes/_QA2_1..4.jpg`.

- APROVADOS visualmente: **ilha_dos_aeronautas** (hangar, balão e dirigível), **ilha_do_deus_do_mar_claro** (escadaria, rotunda e estátua), **cidade_dourada_celeste** (palácio dourado, roda e escadaria; ainda pode crescer, mas bate com o conceito), **inicio_do_arco_iris** (mantido).
- **ilha_rosquinha**: o anel com o vão central e a ponte agora aparecem. Falta a foto panorama (câmera não fechou) — fica pendente só da foto, sem mudança exigida.
- **porto_celeste** PARCIAL: o navio-balão domina o destino e cobre a ilha; o panorama não mostra cais. Esperado: navio atracado na borda, ao lado de um cais de tábuas visível de cima. Afastar o navio do centro, para a borda.
Reteste: só porto_celeste.

### 21/12 · 13h30 · CI-2112-QA1 · Feedback do QA

Rodada `mqdk-client-whb54818` (seed 2235, base 237b1d9). Pranchas REF×captura: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-whb54818/evidence/comparacoes/_CI2112_1..4.jpg`.

- **porto_celeste** REPROVADO: destino enquadra paredão de rocha; panorama só floresta sakura, sem cais, guindaste nem navio-balão. Esperado: cais de madeira na borda com navio atracado visível do panorama (conceito `porto_celeste.jpg`).
- **cidade_dourada_celeste** REPROVADO: um pavilhão de telha + casinhas brancas em morro verde. Esperado: palácio dourado com cúpula e escadarias brancas dominando a ilha. Moradores civis já entram por dados (`"residents"` nas peças `claro_ouro_*`, feito pela principal).
- **ilha_dos_aeronautas** REPROVADO: hangar pequeno perdido no relevo; sem balões/dirigível. Esperado: hangar + balões ancorados visíveis do panorama.
- **ilha_rosquinha** REPROVADO: não se lê o anel; floresta densa cobre tudo. O formato de rosquinha é do terreno (ilha-06) — sua parte: marco/mirante no anel, sem árvores no vão.
- **inicio_do_arco_iris** APROVADO visualmente (arco + baú batem com o conceito). **ilha_do_deus_do_mar_claro** parcial: templo redondo ok, falta escadaria monumental frontal.
- A principal reduziu os raios do Céu (marco 95–125, vizinhas 45–85): peças devem caber em ~80 blocos de raio.
Reteste: os 5 IDs acima depois do seu 517221d + correções.

### 21/12 · 12h35 · ORDEM `CI-2112-01B` · integração feita, referências chegaram

> Integrado pela principal em `codex/principal-ceu-inferno` @ **`237b1d9`** (inclui `690010f`: Céu em grupos com o marco no centro). Leia o bloco **DECISÕES DO AUTOR · 21/12 · 12h20** no topo de [`CEU_INFERNO_ACABAMENTO.md`](../CEU_INFERNO_ACABAMENTO.md). Antes de continuar, `git merge 237b1d9` na sua branch. QA em jogo do lote já integrado começa agora na principal; o feedback por ID virá aqui.

- Integrado `d1285a9` (6 IDs). As imagens do autor estão em `docs/smp/references/conceitos/`: `porto_celeste.jpg`, `ilha_dos_aeronautas.jpg`, `cidade_dourada_celeste.jpg`, `ilha_rosquinha.jpg`, `ilha_do_deus_do_mar_claro.jpg`, `inicio_do_arco_iris.jpg`. Ajuste silhueta, escala e composição de cada marco a elas (navio com balão no porto, escadaria longa e estátua no santuário, ponte de corda e mirante na Rosquinha, arco-íris que sai da ilha e sobe ao céu).
- Seus pedidos: moradores sem guardas hostis nas áreas civis da Cidade Dourada → a principal implementa. Placas com texto → adiado (extra). Rosquinha: a ilha-06 confirma o raio do aro no feedback dela.
- Cada marco agora é a ilha central do seu grupo; não precisa ocupar as vizinhas.

**Situação:** em andamento.

### 21/12 · ORDEM `CI-2112-01` · Céu e Inferno — acabamento · Mar Claro · 6 marcos

> Substitui o informativo de 00h20. A implementação funcional de Céu/Inferno fica; o visual e o conteúdo estão abaixo do padrão Pequeninos/Campos de Trevo e serão refeitos por ID.

**Leia antes:** [`CEU_INFERNO_ACABAMENTO.md`](../CEU_INFERNO_ACABAMENTO.md) (diagnóstico, formato do JSON, regras) e [`CEU_INFERNO_PLANO.md`](../../CEU_INFERNO_PLANO.md) (invariantes).
- **Base:** `codex/principal-ceu-inferno` @ `d5f7801`. Branch nova `codex/ilha-01-ceu-inferno` a partir de `d5f7801`. Registre caminho da worktree e branch em Devolutivas.
- **Arquivos permitidos:** `src/main/resources/data/tpirateswg/sky_hell/ilha_01.json`, `tools/sky_hell_ilha_01.py` → `run/config/tpirateswg/smp-structures/sky_hell_ilha_01.nbt`, fichas em `docs/smp/islands/ceu/`. Qualquer outro arquivo → pedido em Devolutivas.
- **Evidência na entrega:** commit, `compileJava` exit 0 (cache Gradle padrão), lista de modelos do NBT com dimensões (`python -c` lendo o NBT), fontes e descartes por peça na ficha, uma linha `--mudanca "ID=..."` por ID.
- **Sem cliente Minecraft, sem subagentes.** QA e aprovação visual são da principal (próxima rodada com `--mod cataclysm --mod curios --mod lionfishapi --mod luminous_nether --mod blueprint --mod skyarena`).

| # | ID | Resultado observável exigido |
|---|---|---|
| 1 | `porto_celeste` | Porto aéreo de chegada (vindo da Cachoeira): cais suspensos sobre o vazio, dirigível/barco celeste atracado, guindaste, armazém, moradores (manter o nome de modelo `sky_porto_celeste` **ou** avisar a principal se trocar, porque os 4 aldeões estão ligados a esse nome). Placa/mapa apontando os outros marcos do Mar Claro. |
| 2 | `ilha_dos_aeronautas` | Hangar e oficina de aeronaves, pista, balões/dirigíveis flutuando (`mode: floating`), mirante. Atividade: suprimentos e rota de voo. |
| 3 | `cidade_dourada_celeste` | Cidade dourada **povoada** com linguagem única (ouro, quartzo, calcita) em TODA a povoação: 6–10 edifícios diferentes com interiores, rua que acompanha o relevo, tesouro/saque central. Nenhuma casa genérica. |
| 4 | `ilha_rosquinha` | Ler como rosquinha do convés: peças distribuídas no aro, lagoa/vazio central com ponte ou mirante. Coordene a forma com `ilha-06` (dona do terreno) via Devolutivas; você entrega só o conteúdo. |
| 5 | `ilha_do_deus_do_mar_claro` | Santuário divino **próprio** (proibido `sky_god_gate`, que fica só para quem a principal decidir): templo monumental, altar, provação/segredo. |
| 6 | `inicio_do_arco_iris` | Arco-íris monumental que começa na ilha e lê de longe (escala cheia, não 20 blocos), pote/marco do início, trilha. Diferente do `final_do_arco_iris` (de `ilha-02`). |

Caderno: `python tools/smp_island.py <id>` e notas do Mar Claro em `docs/smp/islands/REFERENCIAS.md` (Rosquinha → foto 1734).

> **Referências (21/12):** o autor vai enviar as imagens. Elas ficarão em `docs/smp/references/conceitos/<id>.jpg` (ex.: `porto_celeste.jpg`, `hell_cemiterio.jpg`). Enquanto não chegam, comece pela pesquisa de peças e pelas fichas; ao chegar a imagem do seu ID, ela passa a ser a referência obrigatória de silhueta, escala e composição.

**Situação:** atribuída · aguardando confirmação de leitura em Devolutivas.

### 21/12 · 00h20 · INFORMATIVO VIGENTE · Superfície 154/154 + Plano Céu, Inferno, Angel Pieces e Travessia (`99f12de`)

> **Leia [`docs/smp/CEU_INFERNO_PLANO.md`](../../CEU_INFERNO_PLANO.md) antes de qualquer nova tarefa.**
> Superfície (`154/154`, `7122fc3`) e **Inferno (5 anéis + Rio Reto de Lava sob `ilha_do_vulcao` + Burning Arena/Ignis exclusivo no Núcleo) + Céu (3 mares em `X = +96.000` com 13 clusters regionais agrupados por bioma + 16 marcos) + 4 Angel Pieces + Travessia** (`99f12de`, QA `kx0x0e9n`) já estão consolidados em `codex/integracao-salmoura-1912` e publicados no GitHub (`github` → `ToinPiratesWorldGen.git`). Sua entrega de Superfície está **100% encerrada**; aguarde nova ordem explícita da conta principal antes de abrir qualquer edição.

### 20/12 · 12h35 · ORDEM `FLASH-SUP-2012-01` · OPERAÇÃO FLASH SUPERFÍCIE (18 ilhas — Larimar, Heliotrópio e Polos)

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
     - `src/main/resources/data/tpirateswg/outer_seas/ilha_01.json`
     - `tools/outer_ilha_01.py` (gera `run/config/tpirateswg/smp-structures/outer_ilha_01.nbt`)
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
       "library": "outer_ilha_01",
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
   - **Entregue commits a cada 4–6 ilhas prontas** (validando JSON, rodando seu script `.py` para gerar `outer_ilha_01.nbt` em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_01.nbt` + conferindo zero blocos desconhecidos + `compileJava processResources`) e registre na seção **Devolutivas** com `--mudanca` por ID!
   - **Quando você terminar 100% da sua lista, avise imediatamente:** a principal transferirá ilhas das contas mais carregadas para você até fecharmos **109/109**!
   - **Nunca inicie o Minecraft pela trabalhadora** (QA é exclusivo da principal).

**Sua lista exclusiva (18 ilhas — comece pela Onda 1 com as 5–6 primeiras agora!):**
1. **`ilha_de_gelo`** (larimar · `regions_unexplored:frozen_tundra` · shape `natural`)
2. **`ilha_iceberg`** (larimar · `biomeswevegone:shattered_glacier` · shape `natural`)
3. **`montanhas_de_gelo`** (larimar · `regions_unexplored:icy_heights` · shape `natural`)
4. **`ilha_nevada`** (larimar · `biomeswevegone:howling_peaks` · shape `natural`)
5. **`ilha_de_neve`** (larimar · `biomesoplenty:snowy_coniferous_forest` · shape `natural`)
6. **`ilha_de_natal`** (larimar · `biomesoplenty:snowy_maple_woods` · shape `natural`)
7. **`ilha_das_cobras`** (heliotropio · `biomesoplenty:fungal_jungle` · shape `natural`)
8. **`ilha_dos_macacos`** (heliotropio · `biomeswevegone:tropical_rainforest` · shape `natural`)
9. **`selva_exotica`** (heliotropio · `biomesoplenty:rocky_rainforest` · shape `natural`)
10. **`little_garden`** (heliotropio · `regions_unexplored:rainforest` · shape `natural`)
11. **`ilha_jurassica`** (heliotropio · `biomeswevegone:fragment_jungle` · shape `natural`)
12. **`ilha_dos_insetos`** (heliotropio · `regions_unexplored:old_growth_bayou` · shape `natural`)
13. **`ilha_das_aranhas`** (heliotropio · `biomesoplenty:spider_nest` · shape `natural`)
14. **`ilha_do_inverno_eterno`** (americio · `regions_unexplored:frozen_pine_taiga` · shape `natural`)
15. **`ilha_do_ultimo_farol`** (americio · `biomesoplenty:cold_desert` · shape `natural`)
16. **`ilha_dos_navios_congelados`** (americio · `biomeswevegone:shattered_glacier` · shape `natural`)
17. **`biblioteca_sob_o_gelo`** (americio · `regions_unexplored:icy_heights` · shape `natural`)
18. **`santuario_da_asa_norte`** (americio · `biomeswevegone:shattered_glacier` · shape `natural`)

---


### 20/12 · 10h05 · ORDEM `FLASH-2012-01` · OPERAÇÃO FLASH (PRAZO ABSOLUTO: 1 HORA — ATÉ 11h05 -03:00)

> **ORDEM DIRETA DO AUTOR — NÃO É META, É PRAZO OBRIGATÓRIO: TERMINAR TUDO ATÉ 11h05 -03:00.**
> Ver mapa completo em `docs/smp/coordenacao/SALMOURA_OPERACAO_FLASH.md` e `python tools/smp_coordenacao.py fila`.

**Regras absolutas da Operação Flash (substituem ajustes finos anteriores):**
1. **ZERO ajustes finos.** Se algum detalhe pequeno ficou imperfeito (enquadramento de câmera, pequeno degrau, detalhe sutil), **DEIXE ASSIM** e avance!
2. **ÚNICA correção técnica obrigatória de colisão:** **árvores/vegetação NUNCA podem nascer dentro de estruturas.** Toda estrutura precisa de `beforeVegetation` + `SmpOutpostGuard` (ou proteção efetiva equivalente dos blocos/vãos).
3. **Fidelidade em escala cheia à foto de referência e à ficha (sem mini-versões):** formato da ilha, construção principal e natureza/bioma na escala real da referência.
4. **MUITAS coisas para fazer:** encher cada ilha com **muitas estruturas aleatórias interessantes** (4–6+ estruturas variadas fora do núcleo vindas de mods instalados, 8 acervos ou `F:/Structure Pack`, coerentes com o tema e protegidas contra árvores).

**Transferência imediata:**
- **`bioma_marsh` foi transferida para `ilha-06`** (seu commit `c46480b` já foi integrado na principal em `e0e8422`). **NÃO editar mais `bioma_marsh`.**

**Sua lista exclusiva (9 ilhas únicas — continuar diretamente sobre sua branch `codex/ilha-01`, topo `8cd69ce`, sem perder tempo com rebase):**
1. **`ilha_da_musica`** *(prioridade 1)* — **NÃO aguardar mais imagem da harpa do autor!** Implantar agora uma grande sala/pavilhão musical ou mansão cálida pronta (mods / 8 acervos / `F:/Structure Pack`) em escala cheia como destino principal (sem mini-coreto solto!), garantir moradores (`9b81ebe`), paleta cálida na lavanda (sem telhado verde musgoso), + **4–6 estruturas aleatórias musicais/tendas/mirantes** espalhadas + proteção anti-árvore.
2. **`ilha_dos_homens`** *(prioridade 2)* — além de `e801e25`, garantir **estaleiro/pavilhão aberto em escala real com píeres de madeira na água** fiel a `conceitos/ilha_dos_homens.png` + **3–5 estruturas navais/costeiras/acampamentos aleatórios** + proteção anti-árvore.
3. **`ilha_do_farol`** *(prioridade 3)* — confirmar que a torre (`68ba5f5`) tem porte monumental de farol costeiro visível do mar (não guarita pequena) fiel a `conceitos/ilha_do_farol.png` + **4–6 estruturas aleatórias** (cabanas de vigia, naufrágios costeiros, ruínas, acampamentos) + proteção anti-árvore.
4. **`ilha_da_grecia`** — manter `00a82e9`+`fdaf18d`, garantir `SmpOutpostGuard` em todas as peças (0 árvores no templo/casas) e adicionar **4–6 estruturas mediterrâneas/ruínas/colunatas/mirantes aleatórios** fora do núcleo.
5. **`ilha_dos_espadachins`** — manter `00a82e9`..`8cd69ce`, confirmar 0 troncos de sakura em todas as peças e adicionar **3–5 estruturas orientais/santuários/acampamentos de treino aleatórios** fora do núcleo com proteção anti-árvore.
6. **`ilha_dos_correios`** — manter `c6c5c8f`+`32e0630` e adicionar **3–5 postos/torres/cabanas de rota aleatórios** espalhados pela ilha com proteção anti-árvore.
7. **`ilha_dos_peixes`** — manter `7aa4422`, garantir iluminação noturna nas passarelas, 0 árvores/folhas de bayou nas palafitas e adicionar **4–6 estruturas pesqueiras/barcos/trapiches/acampamentos aleatórios** nos canais.
8. **`ilha_dos_papagaios`** — manter `5b77bd8`, garantir geração confiável do ninho na copa (`SMP canopy nest`) e adicionar **4–6 descobertas selvagens/torres de observação/ruínas/pomares aleatórios** com proteção anti-árvore.
9. **`ilha_do_ovo`** — manter `e3c8bef`, garantir bosquetes na pastagem + luz noturna perto dos galinheiros e adicionar **4–5 estruturas rurais/ninhos/celeiros/acampamentos aleatórios** com proteção anti-árvore.

**Verificação mínima e entrega (até 11h05):** `compileJava processResources`, validação JSON, `git diff --check` e devolutiva em lote único com commits, patches (se houver arquivos compartilhados) e `--mudanca` por ID. Sem iniciar Minecraft pela trabalhadora.

---

19/12 às 23h11. Caixa ausente no compartilhado. A principal recompôs a ordem vigente, sem trocar IDs ou reiniciar o trabalho. Se tiver a cópia anterior, preservar e recuperar as devolutivas na seção abaixo.

- S11-1912-01B · ilha-01 · ilha_dos_correios, ilha_dos_peixes, ilha_do_farol, ilha_dos_espadachins, ilha_da_grecia, ilha_dos_papagaios, ilha_da_musica, ilha_do_ovo, bioma_marsh, ilha_dos_homens

Responsabilidade exclusiva em paralelo na branch codex/ilha-01, C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta8/codex/worktrees/ilha-01/PiratesWorldGen. Base de integração para novos deltas 84fbeb7. Preservar commits locais. Arquivos permitidos por ID são sua ficha, classes exclusivas, ferramentas, recursos próprios e patches por ID em tools para arquivos comuns. Conflitos, imagens, integração e cliente ficam com a principal. Aplicar os três critérios conforme as quatro linhas da ficha, fontes na ordem do autor, Pequeninos e Campos de Trevo como padrão. Meta de dez novas completas por hora. Conferir compileJava, diff --check e encaixe dos patches, documentar commit, arquivos, prova e --mudanca exata por ID. Priorizar as correções abaixo e não repetir as que já entregou.

## Devolutivas · conta trabalhadora

Histórico parcial recomposto pela principal via Git. A lista não substitui a descrição original de cada mudança.

- a8b3b06 SMP ilha_dos_papagaios — preparar o pomar na base integrada
- ca2b933 SMP ilha_da_musica — Agrupar músicos e ensaio no coreto costeiro
- 5049e89 SMP ilha_dos_peixes — Abrir a aproximação de barco e iluminar as palafitas
- 863b030 SMP ilha_dos_espadachins — Usar os acessos externos do dojo na implantação
- c154b5b SMP ilha_da_grecia — encaixar o templo em pequenas encostas
- 6960ebd SMP ilha_dos_correios — reconhecer a areia seca no acesso ao cais
- 224f275 SMP ilha_dos_espadachins — Validar o delta na base integrada
- 278aec1 SMP ilha_dos_homens — Validar o delta na base integrada
- 444335a SMP ilha_dos_papagaios — Validar o delta na base integrada
- 3b84460 SMP bioma_marsh — Validar o delta na base integrada
- ff0f647 SMP ilha_dos_correios — Agrupar as fachadas ao longo da subida do cais
- abb539c SMP ilha_do_ovo — Iluminar a chegada sob os beirais dos galinheiros
- cd24532 SMP ilha_do_farol — Procurar um promontório aberto e outro encaixe para as cabanas
- 7ce94d9 SMP ilha_dos_papagaios — Encaixar o pomar pela seed junto às copas
- b0ab222 SMP ilha_da_musica — Aproximar o núcleo musical da chegada pela água
- 8e2e18b SMP ilha_dos_peixes — Preparar a integração das cabanas no cliente revisado
- 0a72ce7 SMP ilha_da_musica — Completar a passagem entre os teclados e o palco
- d2ec856 SMP ilha_da_grecia — Completar a seleção das moradias costeiras
- c9d292a SMP ilha_do_ovo — Unir as quatro águas da cobertura do ninho
- ceb0fab SMP ilha_da_grecia — Procurar o templo na faixa voltada ao mar
- ae1c02a SMP ilha_dos_espadachins — Ligar a margem ao dojo e favorecer a vista dos beirais
- 0704f34 SMP ilha_dos_homens — Medir o fundo de cada trecho da regata
- f0a0bff SMP ilha_da_grecia — Buscar outra margem para o cais pelo leito real
- 780c521 SMP ilha_dos_peixes — Medir a profundidade real diante das escadas
- 0eca773 SMP ilha_dos_correios — Buscar o cais em mais margens e medir o leito do canal
- c33c367 SMP ilha_da_musica — Ligar as casas e a sala de ensaio à frente do coreto


### 19/12/2026 · ilha-01 · preparação · sem ordem ou IDs atribuídos

- Conta8, sessão `01a28f4b-0db7-7f11-a86a-7e8f695e48b0`. Branch `codex/ilha-01` criada em `dd08e3af1d0ed4f6b8b042cd17e56fc0f4a58519`.
- Worktree `C:\Users\toins\AppData\Local\Packages\OpenAI.Codex_2p2nqsd0c76g0\LocalCache\Local\DualGPT\Conta8\codex\worktrees\ilha-01\PiratesWorldGen`.
- Java 21 disponível. A base não contém os arquivos Smp nem docs/smp. Solicito à principal a revisão com o SMP atual, a ordem com IDs e arquivos permitidos e os critérios de entrega. Nenhuma ilha editada ou testada.

### 19/12 · Histórico recuperado da sessão

O disco C: ficou sem espaço durante a gravação da caixa. As ordens acima foram recuperadas de uma leitura integral da sessão e as devolutivas e feedback de trechos registrados na mesma sessão. O histórico velho pode ter lacunas. Os commits e fichas da worktree permanecem disponíveis. A recomposição da Ordem D pela principal permanece vigente. Base confirmada 46d203815edc5a0c7fe794b336439d7aa2c8b72a. A conferência em jogo e a aprovação continuam com a principal. Último conjunto da conta em a8b3b06. Homens ainda em correção e Brejos em inspeção do salvo. Nenhuma conclusão formal atribuída nesta recuperação.

### 19/12 · S11-1912-01B · conceitos e evidências
As referências locais em docs/smp/references/conceitos estão disponíveis para Correios e Peixes. Solicito à principal produzir ou indicar os conceitos de ilha_do_farol, ilha_dos_espadachins, ilha_da_grecia, ilha_dos_papagaios, ilha_da_musica, ilha_do_ovo, bioma_marsh e ilha_dos_homens conforme ocupação de cada ficha. Compilação da base passou. SmpRoutes consulta o terreno antes dos enfeites, de modo que folhas na porta só podem ser confirmadas no mundo pela principal.

### 19/12 · S11-1912-01B · ilha_dos_correios · 4dcd3c9 parcial
Branch codex/ilha-01. SmpMailCoast.java, ficha e tools/ilha_dos_correios.patch. Aplicar patch em salmoura.json e SmpRoutes.java após incorporar a classe. git apply --check, diff --check, compileJava com sobreposição temporária e ensaio sintético com desvio de obstáculo passaram. Fontes, dimensões e descartes na ficha. --mudanca "ilha_dos_correios=torre em busca costeira com recuo 56, subida seca da margem e triagem redistribuída em três ramos de fachadas". Verificar 2235, dois lados da triagem, 9 lotes, subida e silhueta do globo. Não contar como completa. O cais coberto ainda está em pesquisa, a decoração pode bloquear a nova porta.

### 19/12 · S11-1912-01B · ilha_dos_peixes · integração necessária
A rota aquática usará o balcão da palafita em vez de HARBOR. NaturalWorldGameTests.java na linha 673 fixa mail_quills ou grain_wheat para todo routes. Solicito à principal conferir o balcão definido no perfil para as novas rotas aquáticas, sem dispensar a prova no bloco. A ordem exclui edição de QA nesta conta. Fontes privadas do autor fishing-hut-on-stilts.nbt e fishing-hut.nbt, SHA conferido. Não versionar os NBT.

### 19/12 · S11-1912-01B · ilha_dos_peixes · ba241ea
codex/ilha-01. Ficha, SmpFishChannel.java, tools/ilha_dos_peixes.py e tools/ilha_dos_peixes.patch. Aplicar patch em salmoura.json, SmpPorts, SmpRoutes, SmpModels, SmpMarket e SmpShoreTrips. Gerar paleta privada com python tools/ilha_dos_peixes.py run/config/tpirateswg/smp-structures e incluir ilha_dos_peixes.nbt na cópia de QA. NBT de F:/Structure Pack filtrados e relidos, 1.675 e 1.750 blocos, hashes e origens na ferramenta e ficha. compileJava com os dois patches juntos passou, diff --check limpo. --mudanca "ilha_dos_peixes=HARBOR substituído por duas palafitas sobre canal natural com escadas opostas, balcão no defumador e limite de pesca ligado à costa". Conferir duas implantações, moradores, água, estacas, escadas, balcão, pesca e conceito. Adaptar teste de balcão para district.stilts() e landmark. Faltam densidade e validação no mundo. Sem aceite.

### 19/12 · S11-1912-01B · ilha_dos_peixes e ilha_do_farol
Peixes 5e10373 complementa ba241ea. Aplicar a versão mais recente de tools/ilha_dos_peixes.patch com streets.counterSite definido para o verificador atualizado da principal. Mesma mudança.
Farol 381f34b em codex/ilha-01. Ficha, SmpLighthouseWreck.java e tools/ilha_do_farol.patch para salmoura.json, SmpFleet, NaturalChunkGenerator e SmpTrials. Leitura direta dos mods Lithostitched e T&T. NBT conferidos, 649 e 47 células úteis. compileJava com os três patches passou, diff --check limpo. --mudanca "ilha_do_farol=casco com mastro e carga à deriva em lados opostos, vegetação da chegada preservada e carta dos recifes com papel". Conferir no save três baús e três barris, duas rotas de registro, pagamento único, névoa e silhueta. Mastro vertical ainda difere do conceito. Sem aceite.

### 19/12 · S11-1912-01B · ilha_dos_espadachins · 8961130
codex/ilha-01. SmpDojoTraining.java, ficha e tools/ilha_dos_espadachins.patch para salmoura.json. compileJava conjunto e diff --check passaram. NBT do dojo ATi e archery e item do Simply Swords conferidos. --mudanca "ilha_dos_espadachins=clareira única de treino com dois alvos por seed e desafio de espada ligado à forja de katanas do dojo". Provar geração da clareira, dois toques de espada em 5s e forja por três lingotes. BLOSSOM e mestres ainda pendentes.

### 19/12 · S11-1912-01B · ilha_dos_correios · correção f22_ynrn · 046bb2a
codex/ilha-01. Ficha, SmpMailCoast, SmpMailPier e tools/ilha_dos_correios.patch cumulativo contra 46d2038. Substituir integração anterior de 4dcd3c9 pelo patch atualizado, inclui NaturalChunkGenerator. Conferi as três portas no salvo. Folhas em quills, tronco em sorters e degrau sob copa em archive. Cais DungeonsArise fishing_hut_main, 1.056 células sem ar, NBT ou jigsaw. compileJava com todos os patches e diff --check passaram. --mudanca "ilha_dos_correios=cais coberto conectado à margem, novos encaixes em ramos girados e adensados de 17 a 28 sem deslocar a torre". Conferir cais efetivo, três portas, WORKSHOP, 9/9, ruas e telhados. Sem aceite.

### 19/12 · S11-1912-01B · ilha_do_ovo · 73a80b3
Complementa 090745b. SmpEggPasture, SmpPastureCoops, ficha e tools/ilha_do_ovo.patch para SmpClearings, NaturalChunkGenerator e SmpSalmoura. Disponibilizar config/tpirateswg/smp-structures/ilhas/ct-overhaul-village.zip na cópia privada sem ativar. Seis galinheiros CTOV inspecionados, plains e mountain_alpine selecionados. Aplicação dos oito patches e compileJava juntos passaram. --mudanca "ilha_do_ovo=dois galinheiros distintos em clareiras opostas por seed, um piquenique e pista de entrega entre os dois fenos". Confirmar 2/2, contato, cerca, acesso e aves. Sem aceite.
 
Grécia pede apoio de referência para templo comercial de colunas claras, frontão e telhado de terracota com entrada e interior, aproximadamente 25 × 18 × 35. A ficha contém os descartes e links. A verificação de acesso de Minecraft Schematics bloqueou o arquivo 17957. Se disponível, encaminhar o modelo ou imagem específica pelo autor. Sem suspender as demais frentes.

### 19/12 · S11-1912-01B · ilha_dos_espadachins · 9933b36
Substitui implantação do 8961130. SmpDojoTraining, ficha, tools/ilha_dos_espadachins.py e .patch cumulativo contra 46d2038 (salmoura.json, SmpModels, SmpEcology). Gerar python tools/ilha_dos_espadachins.py run e incluir ilha_dos_espadachins.nbt na biblioteca privada do cliente. T&T flower_forest_japanese, 9 modelos novos, sete camas e um balcão na loja, sem ar ou jigsaw. CompileJava com oito patches e diff --check passaram. --mudanca "ilha_dos_espadachins=BLOSSOM substituído por nove lotes do dojo, rotas de pedra, mestres e treino nas posições reais dos alvos". Conferir acesso por seed, mestres, acerto em dupla, katana, loja, fachada e lanternas. Solicito incluir market.tpirateswg.hint_dojo nas traduções atuais do principal que faltam na base, com a dica de trocar ferro ou bambu e consultar o mestre com a mão livre.
 
Ninhos de ilha_do_ovo e ilha_dos_papagaios. Solicito imagens específicas ao autor via principal para o ninho de capim de 2 × 1 × 2 no pasto e o ninho de copa de 2 × 2 × 2 no jacarandá. Modelos Luminous 7 × 3 × 7 têm ovos de fênix, fora das permissões. ATi traz ninhos de aranha e traça. Sem correspondência nominal em Structure Pack ou peça adequada em Phantom Node, Minecraft Schematics, Shulkr e Bloxelizer.

### 19/12 · S11-1912-01D · Grécia e Correios · devolutiva para integração

- ilha_dos_correios · 6960ebd. Integrar SmpMailCoast.java, SmpMailPier.java e tools/ilha_dos_correios_84fbeb7.patch na base integrada. A amostra real distingue areia seca em Y63 de água. Correio passa a procurar os dois acessos da escada na margem e concentra as fachadas na rota desde a torre. Evidência de falta anterior em ofn5fnog, seed 2235. compileJava passou com ambos os deltas sobre 84fbeb7. --mudanca "ilha_dos_correios=Busca do cais reconhece areia seca em Y63 e reúne os lotes na subida até a triagem". Prova pela principal do barco à escada, da rota ao balcão e dos serviços.
- ilha_da_grecia · c154b5b. Integrar SmpGreekExchange.java, SmpGreekQuay.java e tools/ilha_da_grecia_84fbeb7.patch em 84fbeb7. Variação de terreno admitida no templo até três blocos com apoio pontual sob a base, cinco acessos na escada e caminho do cais até o acesso escolhido. Mantém guarda do lote vazio. Evidência ofn5fnog seed 2235, rota ausente. compileJava passou com Correios. --mudanca "ilha_da_grecia=Templo procura encosta suave com fundação pontual e liga a escada escolhida ao cais". Conferir frente do mar, salão sem árvores, fundação, cais e casas, depois percurso até a banca.
- Em correção independente, Espadachins com as três entradas externas confirmadas no modelo ATi e inspeção de apoios. Peixes apareceu com quatro lotes em ofn5fnog. Agora corrigindo a prova visual de acesso bloqueado pelas copas e noite escura.

### 19/12 · Fechamento 22h–23h

Contagem desta conta de novas completas, zero. Déficit de dez. Correções preparadas para integração em Correios e Grécia. Peixes, Grécia, Correios e Espadachins têm evidência nova em ofn5fnog, sem aceite. Verificação e aprovação em jogo seguem com a principal.

### 19/12 · S11-1912-01D · reteste de ofn5fnog e base 84fbeb7

- Referência de compilação do lote anterior. A primeira sobreposição de Grécia e Correios misturou a API antiga do ninho. Corrigi o conjunto de fontes e o compileJava confirmou as correções em 84fbeb7, incluindo as demais desta devolutiva.
- ilha_dos_espadachins · 863b030. Integrar SmpDojoTraining.java e tools/ilha_dos_espadachins_84fbeb7.patch após Grécia e Correios. O dojo ATi de 35 × 40 × 29 usa três entradas externas verificadas, em vez da porta interna. Três lados orientados pela rotação. Fundação com desnível pequeno e lastro apenas sob a base. --mudanca "ilha_dos_espadachins=Implantação do dojo alinhada às três entradas reais com apoio sob a base". Conferir entradas, oficina, alvos, casas e rota desde a margem.
- ilha_dos_peixes · 5049e89. Integrar SmpFishChannel.java. ofn5fnog confirma quatro lotes e dez fotos, com árvores no enquadramento da rota e pouca luz. Escolha das peças começa mais longe da costa. Curva de aproximação sonda largura e profundidade, vigas recebem lanternas e balizas marcam a borda do canal. --mudanca "ilha_dos_peixes=Aproximação das quatro palafitas pelo mar com manobra aferida e lanternas nos acessos". Conferir as quatro peças, interiores, apoios e visita noturna por barco.
- ilha_da_musica · ca2b933. Integrar SmpLavenderDuet.java e tools/ilha_da_musica_84fbeb7.patch após Correios, Grécia e Espadachins. Bardo e ensaio ficam nos flancos, moradia e apiário atrás do acesso. Caminho da margem ao coreto e dois lampiões. --mudanca "ilha_da_musica=Ensaio, bardo e moradia agrupados pela rotação do coreto com trilha litorânea e iluminação". Conferir dueto e os dois interiores da biblioteca privada já instalada. A sala em forma de harpa segue aguardando imagem do autor.
- ilha_dos_papagaios · a8b3b06, com 7ce94d9. Integrar SmpCanopyNest.java, SmpJacarandaOrchard.java e tools/ilha_dos_papagaios_84fbeb7.patch. 975 chunks completos de ofn5fnog na amostra em torno da ilha, 883 com jacarandá. O bloco do ninho não aparece na amostra e isso não conclui ausência no restante. --mudanca "ilha_dos_papagaios=Pomar natural orientado pela seed e ninhos procuram dois apoios no jacarandá perto do pomar". Usar a posição do log SMP canopy nest na nova geração para captar ramo e ovo, e percorrer da costa ao pomar.
- Os cinco deltas de SmpRoutes, SmpLanes e Papagaios junto às classes acima compilaram na cópia isolada de 84fbeb7 via compileJava, BUILD SUCCESSFUL. Sem lançamento de cliente pela trabalhadora.

### 19/12 · S11-1912-01D · Deltas testados em dc054fb

A caixa recomposta pela principal recebeu de volta as devolutivas recuperadas. A gravação usa arquivo temporário conferido e cópia anterior na pasta de recuperação em F:. A lista de ordens e o feedback recompostos pela principal foram preservados.

- ilha_dos_homens · 31d27a6. Aplicar tools/ilha_dos_homens_84fbeb7.patch em dc054fb, junto com SmpNavalWorkshop.java. Regenerar a biblioteca privada com tools/ilha_dos_homens.py para o cliente. Cópia conferida em F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/ilha_dos_homens-revisao-231416.nbt. Oficina, pesca e forja são três volumes distintos de snowy_taiga_viking do T&T, dois ângulos do catálogo abertos e blocos de ofício confirmados. Casco em Y62. Três tapetes e muda em Y63 sobre degraus superiores, segundo vaso em Y64 sobre madeira. O percurso antigo falhou em ofn5fnog com No continuous regatta course. A busca usa circuito menor em água contínua e liga oficina baixa à margem atual. --mudanca "ilha_dos_homens=Oficina e barco ligados à enseada, casco mais alto com adornos secos e cinco passagens em circuito costeiro compacto". Conferir cinco adornos, três fachadas, percurso completo e retorno à oficina.
- bioma_marsh · 3d845d4. Aplicar tools/bioma_marsh_84fbeb7.patch em dc054fb com SmpMarshFishing.java. Amostra do salvo ofn5fnog, 911 chunks completos. Não encontrei mesa de cartografia nem os marcadores do posto de pesca, independentemente da posição nas fotos. Isso vale para a área gravada consultada. Aumentei a busca por margens, permiti copa fora dos voxels efetivos e mantive água acessível de verdade. --mudanca "bioma_marsh=Postos de pesca e cartas procuram margens adicionais com remanso e preservam a copa fora da peça". Conferir os dois postos inteiros e a bitola da margem, depois captura junto aos sapos.
- ilha_do_ovo · 21d5d28. Aplicar tools/ilha_do_ovo_84fbeb7.patch em dc054fb com SmpPastureNest.java. Primeira busca do ninho prefere acesso com relva aberta na direção do galinheiro. Lampião vai ao lado em posição de ar e com base de relva. A cobertura e galinheiros permanecem nas peças conferidas. --mudanca "ilha_do_ovo=Ninhos procuram relva aberta voltada aos galinheiros e recebem iluminação lateral". Conferir os dois percursos e a vista noturna, sem repetir a prova da cobertura fora das vistas da alteração.
- ilha_dos_espadachins · 5473948. Usar tools/ilha_dos_espadachins_dc054fb.patch e SmpDojoTraining.java de 863b030. Mesmo --mudanca já registrado. A revisão preserva os novos ramos do pomar da Ilha das Mulheres.
- ilha_da_musica · 715c803. Usar tools/ilha_da_musica_dc054fb.patch e SmpLavenderDuet.java de ca2b933. A base já tem a ligação costeira e faltavam o agrupamento e os dois lampiões. Mesmo --mudanca já registrado. O pedido da imagem da sala em forma de harpa continua.
- ilha_dos_peixes · 5049e89. A prova de todos os blocos das quatro peças foi registrada pela principal. A correção modifica só o encaixe, balizamento e luz de acesso. Incorporar SmpFishChannel.java de 5049e89 quando integrar o conjunto.
- Os cinco patches acima e as respectivas classes foram aplicados numa cópia isolada de dc054fb, compileJava com BUILD SUCCESSFUL. diff --check executado por commit. As dez entradas da fila seguem em construção, sem aceite desta conta.

### 19/12 · Verificações de terreno e correção adicional dos Papagaios

- ilha_dos_papagaios · 49dc9bc. Integrar SmpCanopyNest.java após o pomar já em dc054fb. O encaixe anterior requeria copa imediatamente acima da cesta e ignorava o topo do próprio ramo. A leitura de 975 chunks de ofn5fnog indica 2.255 candidatos geométricos quando um apoio direto continua o ramo para fora da cesta e as folhas servem de entorno. O ninho mantém os oito blocos, a forma e o ovo. Foram mantidos os testes de ar e a frequência caiu. compileJava passou sobre dc054fb. --mudanca "ilha_dos_papagaios=Pomar natural e ninho do autor sobre ramo conectado com copa lateral preservada". A descrição substitui a anterior para o lote que incluir 49dc9bc. Confirmar posição no log, apoio, ovo e acesso pelo pomar.
- ilha_dos_correios · Inspeção do salvo ofn5fnog somente leitura. Para a peça WDA de 21 × 14 × 17 foram sondadas 245 colunas de ocupação. Na amostra há encaixes com escada na água e areia seca em Y63. Há quatro aproximações secas de 84–86 passos à posição antiga da torre, perto de X −21990, Z −3935. São candidatos geométricos, sem avaliar decoração dinâmica ou afirmar implantação.
- ilha_dos_homens · No salvo anterior, a água em Y61 e Y62 já forma circuito curto de cinco pontos em várias faixas próximas da atracação. Exemplo dos centros X/Z 13071/707, 13049/729, 13060/751, 13082/751 e 13093/729. Conferência geométrica no salvo, sem prova das balizas, limites de célula ou atividade em jogo.
- ilha_da_grecia · A amostra salva perto do templo antigo não revelou posição que reúna base suave, escada alinhada e salão de todo livre de copas. Isso não cobre a busca nova em dc054fb. Conferir o destino efetivamente gerado e o salão antes de aprovar.
- Biblioteca F:/Structure Pack consultada recursivamente. Nenhum NBT, schematic ou litematic modificado depois de 18/12 às 11h05 apareceu na revisão. O pedido da imagem da sala em forma de harpa permanece.

### 19/12 · Lote compilado novamente e coordenadas da regata

ilha_dos_homens · 505afb2 acrescenta a linha SMP regatta ilha_dos_homens gates=... no perfil de QA para identificar as cinco passagens. Usar a mesma alteração de jogo de 31d27a6. Todo o conjunto desta conta, incluindo 49dc9bc e a instrumentação, voltou a compilar sobre dc054fb. Um compileJava anterior esbarrou na falta de espaço em C:. O segundo completou com as classes e o cache de projeto temporários em F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219. Registro build-dc.log no mesmo diretório. Worktree limpa.

### 20/12 · Retorno x0_7xp0f · correções iniciais

- ilha_dos_correios · c6c5c8f · O diretório de mods de x0_7xp0f não continha DungeonsArise. SmpMailPier voltava sem modelo nesse caso. Extraí a mesma peça WDA de 1.056 blocos, sem dados de entidades nem inventários, em F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/ilha_dos_correios_cais.nbt. Copiar para config/tpirateswg/smp-structures/ilha_dos_correios_cais.nbt junto com SmpMailPier.java do commit. O mod instalado permanece como origem alternativa. --mudanca "ilha_dos_correios=Cais original WDA pode gerar no cliente reduzido com sua biblioteca privada". Conferir cais, escadas, desembarque e posição das fachadas.
- ilha_da_grecia e ilha_dos_espadachins · 00a82e9 · tools/ilha_da_grecia_e2e5adf.patch, aplicado e compilado em e2e5adf. Reserva antecipada do salão utilizável e dos blocos do templo. Em Espadachins limita a reserva aos blocos sólidos de aprendizes e archery. --mudanca "ilha_da_grecia=Volume de circulação do salão protegido contra árvores geradas depois" e --mudanca "ilha_dos_espadachins=Blocos de aprendizes e archery protegidos contra troncos gerados depois". Conferir salão e quatro blocos no salvo. Cais grego, visada e chegada de Espadachins continuam pendentes.
- ilha_dos_papagaios · A inspeção direta de 1.021 chunks completos do salvo x0_7xp0f confirmou seis ninhos com oito blocos cada, todos sobre jacarandá. Coordenadas dos cantos inferiores X/Y/Z: 4219/120/39, 4292/107/45, 4263/115/77, 4276/114/145, 4263/130/165 e 4395/99/411. A ausência da linha INFO no log não indica falha na implantação. Usar as coordenadas para a prova de visada e ovo. Continuo avaliando os cogumelos soltos na faixa do mar.
- Homens, Brejos, Peixes, Música, Farol e Ovo seguem em correção pelos achados específicos da rodada.

### 20/12 · Correções de x0_7xp0f para e2e5adf

Ordem verificada dos deltas em tools: ilha_da_grecia_e2e5adf, ilha_dos_papagaios_e2e5adf, ilha_da_musica_e2e5adf, ilha_do_farol_e2e5adf, bioma_marsh_e2e5adf, ilha_dos_peixes_e2e5adf, ilha_dos_homens_e2e5adf, ilha_dos_espadachins_e2e5adf. CompileJava passou com as classes indicadas. Log em F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/compilar-e2e5adf/build.log.

- Grécia · 00a82e9 e fdaf18d. SmpGreekQuay.java e delta. --mudanca "ilha_da_grecia=Salão protegido durante geração de árvores e cais com escadas, amarras acesas e rodapé legível do mar". Conferir fachada baixa, apoios, colunata e rota.
- Espadachins · 00a82e9 e 69aa964. SmpDojoTraining.java e delta. --mudanca "ilha_dos_espadachins=Dojo e ofícios procuram a enseada e os quatro blocos sobrescritos ficam protegidos". Conferir chegada, casas, forja e alvos. Em triagem a ponte da enseada.
- Farol · 68ba5f5. SmpLighthouseTower.java, SmpLighthouseWreck.java e delta. Biblioteca privada F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/ilha_do_farol.nbt, gerada por tools/ilha_do_farol_torre.py. Torre de alvenaria Fishermans Haven e refúgio T&T. --mudanca "ilha_do_farol=Torre de alvenaria com lanternim e escada implantada num promontório natural e refúgio costeiro distinto". Usar o ponto SMP coastal lighthouse para a vista do destino. Conferir pés, escada, feixe e a carta.
- Música · 9b81ebe. SmpLavenderDuet.java, delta e extrator. Biblioteca privada F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/ilha_da_musica-2012/ilha_da_musica.nbt. O salvo confirmou que os espaços imediatamente adjacentes às camas estavam ocupados. --mudanca "ilha_da_musica=Moradores procuram espaço livre nos cômodos e núcleo musical busca costa com telhado de terracota". Conferir moradores, chegada e dueto. Imagem da sala em forma de harpa pendente.
- Papagaios · 5b77bd8. SmpCanopyNest.java, SmpJacarandaOrchard.java e delta. --mudanca "ilha_dos_papagaios=O megacogumelo do jacarandá procura solo seco e preserva a faixa navegável". Usar um dos seis ninhos comprovados para captar ovo e galho e conferir a costa.
- Brejos · c46480b. SmpMarshFishing.java e delta. --mudanca "bioma_marsh=Postos de pesca e cartografia buscam margens com apoio firme e remansos com carvalhos de pântano". Conferir ocorrências, apoios, pesca e leitura da flora.
- Peixes · 7aa4422. SmpFishChannel.java, SmpFishWalkways.java e delta. Os quatro ramais foram comparados com os modelos e as âncoras do salvo. --mudanca "ilha_dos_peixes=Passarela iluminada liga as quatro palafitas com ramais de acesso e passagem para barcos". Conferir percurso a pé, chegada por barco e noite.
- Homens · e801e25. SmpNavalWorkshop.java e delta. As cinco passagens existem no salvo, nos centros 13095/62/704, 13073/62/726, 13084/62/748, 13106/62/748 e 13117/62/726. --mudanca "ilha_dos_homens=Balizas da regata com lanterna e bosques de encosta sem ocupar as oficinas". Conferir volta completa e retorno à oficina. Peço encaminhar ao autor a referência do estaleiro aberto de madeira de cerca de 24 × 15 × 21, com rampa, bancada e píeres. Descartes e restrições na ficha, sem adoção de substituto.
- Ovo · e3c8bef. SmpEggPasture.java. --mudanca "ilha_do_ovo=Chegada pelo flanco suave com bosques na relva e lanternas nas cercas dos galinheiros". Conferir praia de chegada, dois galinheiros, ninhos e noite.

Correios c6c5c8f já enviado com a peça privada. Avanço independente no ajuste da distribuição das fachadas. Sem aprovação nova emitida pela trabalhadora.

### 20/12 · Correios e ponte de Espadachins · conclusão da implementação local

- ilha_dos_correios · c6c5c8f e 32e0630. A tiragem antes procurava todos os lotes a 8–22 passos da torre embora o acesso seco salvável tenha 84–86 passos. SmpMailCoast usa a extensão da via real para puxar a triagem e os serviços da margem para o início do trecho. SmpMailPier.java lê a fonte privada WDA já indicada. --mudanca "ilha_dos_correios=Cais WDA disponível no cliente reduzido e triagem distribuída na via desde o desembarque". A descrição anterior fica substituída para a próxima integração. Guardar o trajeto e conferir as nove peças.
- ilha_dos_espadachins · 69aa964, 39c35f8 e 8cd69ce, além da proteção 00a82e9. Após ilha_dos_espadachins_e2e5adf aplicar ilha_dos_espadachins_ponte_e2e5adf e ilha_dos_espadachins_margem_e2e5adf. Usar SmpDojoTraining.java e SmpMailCoast.java do topo 8cd69ce. Biblioteca privada regenerada em F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/ilha_dos_espadachins-2012.nbt. Comparei em dois ângulos 13_0, 15_0 e 17_0 de YUNG’s Bridges. A peça 15_0 de 3 × 4 × 15 procura banco de areia real, circulação para barco e conexão ao caminho. A inspeção geométrica do salvo encontrou margens candidatas em Y63 e nos lados mais largos do recorte fotografado. --mudanca "ilha_dos_espadachins=Dojo e ofícios próximos à enseada com ponte encaixada na margem e defesa dos blocos contra árvores". Verificar o ponto SMP dojo landing bridge, passagem, alvos e apoio.
- bioma_marsh · Triagem geométrica adicional com 203 chunks salvos, nos setores pares de x0_7xp0f. A janela mostra 150 chunks com combinações de terra e água para pescaria e 44 com área seca e água ao lado para cartografia. As contagens são de possibilidades, sem aplicar o requisito de cada voxel e sem afirmar que ambos os postos materializaram. A rodada da principal continua necessária.
- compileJava do conjunto completo sobre e2e5adf passou novamente, inclusive com as duas correções acima. Sem lançamento de Minecraft pela trabalhadora. Continuo acompanhando as ordens e a rodada seguinte.

### 20/12 · Balanço das 09h às 10h

As dez fichas atribuídas receberam correções da rodada x0_7xp0f, com diffs conferidos e compileJava aprovado em e2e5adf. Nenhuma ilha nova completa, testada como completa ou aprovada nesta janela. Déficit de dez no critério da conta. O cliente 9xh3du20 não inclui IDs da ilha-01. A próxima integração do nosso lote e o retorno em jogo permanecem com a principal.

Conferi as quatro bibliotecas privadas novas, sem jigsaws nas peças e sem inventários importados. A réplica postal tem 1.056 posições. A torre e o refúgio do Farol têm 800 e 425. Moradia e ensaio de Música têm 1.011 e 1.837. A ponte de Espadachins tem 85 e mede 3 × 4 × 15. O JSON do lote passa na leitura. A amostra geométrica do salvo anterior do Farol encontrou 354 apoios compatíveis com a largura da nova torre e vista para a água. Esse resultado ajuda a escolher uma vista após a nova geração e não confirma qual ponto será usado.

Pedidos de imagem pendentes na principal: sala em forma de harpa da Música e estaleiro aberto da Ilha dos Homens.


### 20/12 · FLASH-SUP-2012-01 · Retomada da Onda 1

- ilha-01 · Base 153a9da6cbc8e12ec2d1e20d5cabcdbbe9a9499f · branch codex/ilha-01-superficie · worktree C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta8/codex/worktrees/ilha-01-superficie/PiratesWorldGen, anexada a este chat. A worktree anterior mantém os arquivos de Salmoura.
- A primeira extração completa falhou por falta de espaço em C:. O checkout esparso terminou na base exigida. O verificador smp_island.py no compartilhado falha na linha 654 de Reino Central antes de chegar aos IDs consultados. Prossigo em paralelo com ficha da operação, plano mestre, referências disponíveis e acervos.

### 20/12 · FLASH-SUP-2012-01 · Entrega da Onda 1 · 6 ilhas de Larimar

- Commit `34308a9` em `codex/ilha-01-superficie`, base `153a9da`. Arquivos autorizados `src/main/resources/data/tpirateswg/outer_seas/ilha_01.json`, `tools/outer_ilha_01.py` e as seis fichas correspondentes. Biblioteca da onda em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_01.nbt` e cópia estável com os renders em `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/superficie-onda-1-entrega`. SHA-256 `79422740d4fc29968d759d01ccb77f3bb60cae3e55764ec967b50b5d3ec6b322`.
- Verificações locais: `compileJava processResources` passou na base, JSON e biblioteca com correspondência exata de 52 modelos, seis descobertas distintas por ID, paletas checadas contra o JAR vanilla 1.21.1 e `git diff --check` limpo. Uma busca geométrica nos blocos do iceberg encontrou 1.604 posições alcançáveis do deck à câmara seca. As dimensões e o interior em jogo seguem para inspeção da principal.
- Fontes e decisões por ID nas fichas e no gerador. Moogs, T&T, When Dungeons Arise e Nordic instalados, mais CTOV, Structory, Explorify, YUNG e Trek dos acervos. O iceberg e o pinheiro foram modelados pelas referências da principal. As demais peças são templates extraídos. A mina cúbica Nordic foi descartada em favor da entrada aberta com trilhos Moogs.
- `--mudanca "ilha_de_gelo=Lago compacto na costa da tundra e seis vestígios de exploração gelada"`. Conferir a vista marítima e a ligação da margem do lago com os pontos de exploração.
- `--mudanca "ilha_iceberg=Iceberg 111 × 76 × 83 com gruta seca, canal, ancoradouro e seis descobertas"`. Conferir plano de água, entrada a pé e saída por barco. Os dois abrigos externos procuram margem rasa.
- `--mudanca "montanhas_de_gelo=Entrada elevada de mina com trilhos, oficina e seis passagens e postos nas encostas"`. Conferir o acesso à galeria e o encaixe das pontes.
- `--mudanca "ilha_nevada=Torre costeira na encosta nevada e seis refúgios e ruínas dispersos"`. Conferir visada e preservação das árvores entre as peças.
- `--mudanca "ilha_de_neve=Cabana de caçadores entre coníferas com gruta, mirante e seis descobertas silvestres"`. Conferir interiores e circulação.
- `--mudanca "ilha_de_natal=Pinheiro iluminado de 45 blocos com presentes, vila de cinco construções e seis descobertas festivas"`. Conferir o desembarque, os moradores e a iluminação da vila.


### 20/12 · FLASH-SUP-2012-01 · Entrega da Onda 2 · seis ilhas de Heliotrópio

- Commit `7b36494` em `codex/ilha-01-superficie` após `34308a9`. Mesmo JSON e gerador exclusivos, mais seis fichas. Biblioteca cumulativa com 99 modelos em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_01.nbt`. Cópia estável e pares 3D em `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/superficie-onda-2-entrega`. SHA-256 `929f498f6f810edeca657b0cc5108dc918ca42d64565fed76bb13ed6f221f92c`.
- `compileJava processResources` passou, JSON e NBT coerentes e sem blocos fora do catálogo vanilla 1.21.1. Seis descobertas distintas por ID. As fichas e o gerador têm as fontes instaladas, de acervo e os descartes. Os conceitos locais destes seis IDs não estavam na pasta durante a seleção. Conferir a correspondência visual quando estiverem disponíveis. Testes em jogo cabem à principal.
- `--mudanca "ilha_das_cobras=Serpente de alvenaria musgosa com câmara acessível sob a boca e seis descobertas fúngicas"`.
- `--mudanca "ilha_dos_macacos=Praça habitada nas copas com cinco lotes de serviço, cais e seis descobertas arbóreas"`. Conferir escadas e continuidade entre as copas dos lotes.
- `--mudanca "selva_exotica=Templo na selva rochosa com seis ruínas e formações descobertas entre as copas"`.
- `--mudanca "little_garden=Carcaça gigante caminhável entre as costelas e seis descobertas pré-históricas na selva"`.
- `--mudanca "ilha_jurassica=Esqueleto axial ampliado e seis estações de escavação incluindo crânio e costelas separados"`.
- `--mudanca "ilha_dos_insetos=Cupinzeiros de terracota com câmara de favos e seis descobertas no bayou"`.


### 20/12 · FLASH-SUP-2012-01 · Onda 3 entregue · 18/18 implementadas

- Commit `06eab6a` em `codex/ilha-01-superficie`, após `7b36494` e `34308a9`. Escopo encerrado na trabalhadora com 18 perfis, 108 descobertas declaradas e 145 modelos exclusivos. O JSON, o gerador e as fichas estão no Git. Biblioteca cumulativa em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_01.nbt`. Cópia estável e imagens de dupla vista em `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/superficie-onda-3-final`. SHA-256 `3511aa98a735eb9720345953a85614c0e45fd257c8d5a82d3778965785f3122e`.
- `compileJava processResources` e `git diff --check` passaram. Todos os modelos do JSON existem uma vez no NBT, com posições válidas e paletas vanilla 1.21.1. Conferi a pirâmide de ouro, o sinalizador e o filtro de vidro com via aérea livre no NBT do farol. Nenhum cliente foi lançado. As fichas registram as referências que ainda não tinham aparecido na pasta, os descartes e as vistas necessárias. A fidelidade e a geração em jogo seguem para o QA da principal.
- `--mudanca "ilha_das_aranhas=Ninho rochoso com teia suspensa, alcovas caminháveis e seis descobertas de mata"`. Verificar a circulação pelo ninho e as teias da geração natural.
- `--mudanca "ilha_do_inverno_eterno=Arcos de gelo sobre abrigo e seis postos dispersos na taiga polar"`. Conferir a travessia dos vãos e o encaixe da costa.
- `--mudanca "ilha_do_ultimo_farol=Farol de 68 blocos com luz dourada, casa habitável de faroleiro e seis achados na costa polar"`. Conferir a junção da torre, a escada, o feixe desde o mar e o morador.
- `--mudanca "ilha_dos_navios_congelados=Capitânia e três escoltas aprisionadas no gelo com seis achados de salvamento no arquipélago"`. Conferir os quatro navios, decks e navegação dos canais.
- `--mudanca "biblioteca_sob_o_gelo=Arquivo sob a abóbada de gelo com pórtico monumental, salão de estantes e seis postos de exploração"`. Percorrer o pórtico até as estantes e a volta ao exterior.
- `--mudanca "santuario_da_asa_norte=Nave aberta entre duas asas de quartzo e gelo com seis estações de descoberta"`. Conferir a silhueta, os apoios e as seis estações.
- As 18 atribuições da `FLASH-SUP-2012-01` estão entregues para integração. A ilha-01 está disponível para o rebalanceamento da Operação Flash assim que a principal publicar os IDs da próxima ordem.


### 20/12 · LARIMAR-A · Correção de Montanhas de Gelo entregue

- `0c0774c` na branch `codex/ilha-01-superficie`. Cherry-pick sobre a integração corrente. Conferi os arquivos exclusivos em `2fd6563`. Apenas o perfil de `montanhas_de_gelo` mudou.
- O marco passa a ser o fortim alpino T&T `outpost/towers/snowy_plains/base_plate`, 23 × 38 × 23, 2.908 blocos. A mina com trilhos continua como lote de encosta. Comparei em dois ângulos as quatro alturas de T&T e duas opções CTOV. O modelo final e a comparação estão em `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/montanhas-qa-fortim/montanhas_fortim.png` e `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/montanhas-qa-candidatas.png`.
- NBT atualizado em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_01.nbt`. SHA-256 `74ada713178fe2d0fddabb66e73dd24a005b2d3c92f49111bf15f10f409616a9`. Cópia estável em `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/montanhas-qa-fortim`. Os 145 modelos anteriores estão byte a byte iguais quando serializados por modelo. O novo modelo usa a paleta vanilla 1.21.1. `compileJava processResources`, JSON/NBT e `git diff --check` aprovados.
- `--mudanca "montanhas_de_gelo=Fortim alpino de 38 blocos no alto e mina com trilhos em um lote de encosta"`. Retestar apenas esse ID. Ver a silhueta desde o mar, a integridade do fortim, os acessos e a presença da mina. O QA em jogo segue com a principal.

### 21/12 · CI-2112-01 · Leitura confirmada e dependências do Mar Claro

- Conta ilha-01 · base `d5f7801` · branch `codex/ilha-01-ceu-inferno` · worktree `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta8/codex/worktrees/ilha-01-ceu-inferno/PiratesWorldGen`, anexada ao chat. Li o plano e o acabamento. As seis referências JPG do novo lote ainda não estão no checkout compartilhado. Comecei a seleção e as fichas com a direção do plano e o caderno.
- À ilha-06, via principal: para Rosquinha, preciso da faixa radial de ancoragem segura para peças de 10–27 blocos de largura. Proponho marcos em três setores a distância 100–130 do centro, mais um mirante apontado para o vão. Avisar se o aro final tiver outro raio. O centro fica livre. Pertence à ilha-06 a escolha do terreno e da abertura.
- À principal: povoação de Cidade Dourada exige moradores. Em `d5f7801`, o código só cria aldeões para `sky_porto_celeste` e os outros modelos recebem guardas hostis por padrão. Peço suporte para moradores (camas e entradas livres nos modelos `claro_ouro_*` e sem guardas hostis nas seis áreas civis do perfil `cidade_dourada_celeste`). Porto manterá o ID atual e quatro pontos de piso em `z+3`, em `x-6,-3,0,+3`.
- À principal: para sinalização com texto do Porto e a instrução de provação do santuário, preciso que o runtime preencha placas pela chave do modelo, pois `pack_model` mantém só blocos e estados. Enquanto isso preparo placas físicas, símbolos distintos e percursos. O comando de travessia e a geração compartilhada seguem com seus responsáveis.
- O seletor `smp_island.py` falhou na contagem fixa de 207 IDs antes dos seis filtros. Cruzei os IDs pelo plano, caderno e preset. Não alterei o seletor.

### 21/12 · CI-2112-01 · Seis protótipos preparados para a comparação com o autor

- `d1285a9` em `codex/ilha-01-ceu-inferno`, base `d5f7801`. Seis fichas, JSON e gerador exclusivos. Biblioteca privada `run/config/tpirateswg/smp-structures/sky_hell_ilha_01.nbt` na worktree, com cópia estável, 27 renders em dois ângulos e tabela de todas as dimensões em `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/mar-claro/biblioteca-ci211201` (`modelos.txt`). SHA-256 `bcf36bc14f362acf6fbb87040a6b33876b97a86325b06be4a1072b89a6a673fe`.
- `compileJava processResources` com exit 0 e `git diff --check` limpo. JSON e NBT têm referências únicas, sem sobreposição entre peças fixas pelos limites do motor. Validação geométrica do Porto contou 7.892 posições alcançáveis desde o ponto dos aldeões e confirmou a travessia até o deck do navio a pé. Cidade Dourada tem oito edifícios e sete camas distribuídas. Todos os blocos pertencem ao catálogo vanilla 1.21.1.
- As seis imagens do autor ainda não estão no checkout compartilhado. Esta revisão serve de base verificável para adaptar à silhueta final, sem marcar aprovação ou pedir QA duplicado. A Cidade necessita a rota ajustada às alturas do terreno entre os lotes. Solicito à principal ligar os acessos de seus oito edifícios com a via de terreno e retorno sobre o spawn de moradores, textos do Porto e faixa do aro de Rosquinha.
- `--mudanca "porto_celeste=Cais aéreo com passadiço caminhável até o Heavenly Conqueror, guindaste, armazém e painéis de destinos"`.
- `--mudanca "ilha_dos_aeronautas=Hangar de cobre com pista e oficina, suprimentos, balão e navio celeste flutuantes"`.
- `--mudanca "cidade_dourada_celeste=Oito edifícios com interiores em quartzo calcita e ouro, mercado com cofre e sete camas"`.
- `--mudanca "ilha_rosquinha=Mirante suspenso voltado para o vazio, pavilhão abrigo e relógio em quatro setores do aro"`.
- `--mudanca "ilha_do_deus_do_mar_claro=Templo de óculo com altar e câmara de oferendas escondida entre colunas"`.
- `--mudanca "inicio_do_arco_iris=Rampa prismática de 83 blocos de altura com pote cobreado, acesso caminhável e mirante"`.

### 21/12 · CI-2112-01B · seis marcos revisados pelos conceitos, entregues para integração

- Commit `517221d` na `codex/ilha-01-ceu-inferno`, após fast-forward para a revisão autorizada `237b1d9`. Alterados `tools/sky_hell_ilha_01.py`, `src/main/resources/data/tpirateswg/sky_hell/ilha_01.json` e as seis fichas em `docs/smp/islands/ceu/`. Usei os seis JPG do autor no checkout compartilhado; cada ficha documenta fontes, descartes e verificações no salvo.
- Biblioteca privada `run/config/tpirateswg/smp-structures/sky_hell_ilha_01.nbt` pronta. Segundo exemplar e evidências em `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/mar-claro/ci211201b-final` (`sky_hell_ilha_01.nbt`, `modelos.txt`, `comparacao-geometria.jpg`, vistas por modelo e `verificacao.txt`). 28 modelos. SHA-256 `22bf6b44f1acc19daa5b954aa514205770aa83c2c00ba76aac0c0d2b8d9d1f98`. Copiar esta biblioteca junto do cherry-pick, em lugar da biblioteca do `d1285a9`.
- `compileJava processResources` exit 0. `git diff --check` passou. Aplicada ao NBT a margem de colisão do runtime aos 27 lotes fixos, sem conflitos. Percursos no NBT confirmados da praça ao convés (quatro pontos livres de aldeões), entre os dois acessos da ponte, do pé da escada ao salão nos dois monumentos e da base ao fim da subida de 104 blocos do arco-íris. As vistas em dois ângulos não incluem o terreno e a vegetação reais.
- QA da principal. Avaliar chegada pelo ar e pelo chão, noite e interiores. Na Rosquinha, verificar o encontro dos dois acessos com a cota do aro (ponte em Y139 no meio, desembarques chegando a Y164). No Porto, conferir a extensão do cais visível da Cachoeira e as amarras do navio. Nos Aeronautas, enquadrar os dois veículos acima da pista. Na Cidade Dourada, conferir moradia sem guardas após a mudança da principal, rotas entre cotas e paleta. No santuário, conferir a escalada desde a borda, a câmara e a estátua frontal. No arco-íris, conferir separação visual do pouso de Afrodite e leitura das sete cores. Comparar com as referências em ângulo e iluminação correspondentes. Pendem o encaixe real no bioma, os elementos de água dos conceitos e a aprovação visual da principal. Placas textuais seguem adiadas.

- `--mudanca "porto_celeste=navio atracado com envelope listrado vermelho e branco, amarras, terminal coberto e cais frontal de madeira e quartzo"`
- `--mudanca "ilha_dos_aeronautas=hangar com pórtico de cobre, mostrador, torre de sinalização, guindaste e pista guiada, dirigível alongado e balão listrado"`
- `--mudanca "cidade_dourada_celeste=escadaria processional, pórtico de quartzo e ouro, roda solar e cúpulas douradas sobre o salão de comércio"`
- `--mudanca "ilha_rosquinha=ponte de madeira de 255 blocos sobre o vazio com dois acessos, mirante com torre e bandeira e quatro lotes no aro medido"`
- `--mudanca "ilha_do_deus_do_mar_claro=escadaria clara de 55 blocos, pórtico de prismarinho e estátua de manto com halo dourado e cajado sobre a colunata"`
- `--mudanca "inicio_do_arco_iris=fita curva de sete faixas verticais com subida jogável de 104 blocos desde a fonte e o pote"`

### 21/12 · CI-2112-QA1 · cinco correções encaminhadas para integração

- Entrega `78c274b` na `codex/ilha-01-ceu-inferno`, com `517221d` e as revisões da principal `ce3c9f4` e `0040092` mescladas. O diff líquido contra `0040092` contém apenas os arquivos autorizados, `src/main/resources/data/tpirateswg/sky_hell/ilha_01.json`, `tools/sky_hell_ilha_01.py` e seis fichas do Mar Claro. A incorporação da branch reúne a revisão e o retorno do QA1.
- Biblioteca privada `run/config/tpirateswg/smp-structures/sky_hell_ilha_01.nbt`. Cópia pronta para integração e evidências em `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/mar-claro/ci2112qa1-final`. SHA-256 `e365c03c6e2d76192c8b157988074571eb8c8c8757ac6a3e13a3d593e194b728`. Comparação geométrica em `comparacao-geometria.jpg`, 28 peças e dimensões em `modelos.txt`, resultados estáticos em `verificacao.txt`. A geometria mostra os lotes a uma cota comum e o encaixe no terreno depende do salvo.
- `compileJava processResources` exit 0 e `git diff --check` passou. Validei os 27 lotes fixos pela checagem de sobreposição do runtime e comparei o perfil e os três modelos do Início do Arco-Íris com `d1285a9`. São idênticos aos aprovados em `whb54818`, sem reteste desse ID. Nove vagas de moradores preservadas na Cidade Dourada.
- No QA dos cinco IDs, confirmar carregamento da biblioteca nova e ausência de vegetação no interior. No Porto, conferir os quatro moradores, panorama com marcos visíveis e passagens da praça à ponta e ao convés. Nos Aeronautas, os dois envelopes perto do hangar e da pista. Na Cidade Dourada, pórticos e escadaria, rotas entre cotas e moradores no chão das casas (o gerador civil usa heightmap, portanto vale conferir telhados). No santuário, pé da escada na encosta e rota até o altar. Na Rosquinha, conferir o furo e o encontro dos desembarques em Y155–163 com o aro da seed. O relevo e as árvores na abertura estão com ilha-06. Para Porto e Aeronautas, os elementos aéreos ultrapassam a faixa de terreno por projeto.

- `--mudanca "porto_celeste=cais compacto de madeira e quartzo com terminal e guindaste, dirigível listrado na borda e passagens da praça ao cais e ao convés"`
- `--mudanca "ilha_dos_aeronautas=hangar com pórtico de cobre, pista, guindaste e torre, dirigível e balão trazidos para os dois lados da pista"`
- `--mudanca "cidade_dourada_celeste=palácio de cúpula dourada com escadaria branca, pórticos laterais e pátio aberto; cobre e terracota dourada nas coberturas civis"`
- `--mudanca "ilha_rosquinha=ponte de 167 blocos cruzando o novo aro, com desembarques escalonados e torre de bandeira reposicionada"`
- `--mudanca "ilha_do_deus_do_mar_claro=escadaria frontal de 55 por 25 blocos com suportes laterais, pórtico e estátua de halo e cajado sobre o templo"`

### 21/12 · CI-2112-QA2 · Porto Celeste corrigido para o reteste

- Commit `081713e` em `codex/ilha-01-ceu-inferno`, base `e30c6fb`. Alterados apenas a entrada do Porto no JSON da conta, o gerador e a ficha `docs/smp/islands/ceu/porto_celeste.md`. Move o Heavenly Conqueror 39 blocos a leste e 39 ao norte em relação ao restante da composição, reduz a largura do envelope, amplia o cais de tábuas em direção ao berço lateral e liga o cais ao convés por passarela.
- Biblioteca `run/config/tpirateswg/smp-structures/sky_hell_ilha_01.nbt` atualizada na worktree. Cópia e evidências em `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/mar-claro/ci2112qa2` (`sky_hell_ilha_01.nbt`, `sky_porto_celeste.png`, `verificacao.txt`, `modelos.txt`, `porto-qa2.jpg` com conceito e capturas do QA2 anterior). SHA-256 `5ff05910e4a83355c5ce972e3d9551153decdcd66fbde3a6659cc998537dcabb`. `compileJava processResources` exit 0 e `git diff --check` passou.
- Os três lotes do Porto passam na margem de ocupação. Verificação de percurso com 8.024 posições ligadas entre a praça, a ponta do cais e o convés, com quatro pontos livres para moradores. Envelope inteiro fora do eixo do cais nos blocos. As outras 27 entradas do NBT são idênticas à biblioteca do QA2. Perfis das outras cinco ilhas iguais aos de `e30c6fb`.
- `--mudanca "porto_celeste=dirigível atracado no berço lateral fora do eixo da praça, cais de tábuas ampliado e passarela longa até o convés"`
- Reteste apenas do Porto. Na vista oblíqua, conferir o cais e o navio juntos, com espaço entre eles, os apoios junto à borda, a chegada pela Cachoeira e o acesso ao convés. Rosquinha aguarda só a foto solicitada à principal, sem alteração.

### 21/12 · CI-2112-QA3 · correção já entregue para o QA final

- Conferi a biblioteca dentro da instância `mqdk-client-7isj2rbi/leve/config/tpirateswg/smp-structures`. Ela tem SHA-256 `e365c03c6e2d76192c8b157988074571eb8c8c8757ac6a3e13a3d593e194b728`, que corresponde ao Porto anterior, de `78c274b`. A revisão da principal consultada (`b3a9a39`) ainda não contém o commit `081713e` nem uma alteração nos dois arquivos da revisão do Porto em relação a `e30c6fb`.
- Para a pendência do QA3, a correção já está pronta em `081713e` na `codex/ilha-01-ceu-inferno` (deslocamento lateral do navio e cais de tábuas visível). Integrar o commit e copiar `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/mar-claro/ci2112qa2/sky_hell_ilha_01.nbt` para a próxima instância, SHA-256 `5ff05910e4a83355c5ce972e3d9551153decdcd66fbde3a6659cc998537dcabb`. Reutilizar o `--mudanca` da entrega imediatamente acima. O reteste solicitado é apenas do Porto. Nenhuma mudança adicional nos demais IDs.

### 21/12 · CI-2112-01D · evidências da entrega integrada

- Commit `7da333f` sobre `5b50cf9`, já recebido pela principal. Arquivos `tools/sky_hell_ilha_01.py`, `src/main/resources/data/tpirateswg/sky_hell/ilha_01.json` e fichas `porto_celeste.md` e `ilha_dos_aeronautas.md`. `compileJava processResources` exit 0. `git diff --check` passou.
- **Aeronautas.** Na captura `v4expsxx`, os painéis brancos e marrons e o casco identificam o envelope do Heavenly Rider (`claro_aero_navio`). Na seed 2235, o centro passa de `(99043, 185, 5287)` para `(99043, 174, 5206)`, 81 blocos ao norte e 11 para baixo. Observatório `dx 43, dz 28` para liberar a manobra. O balão vermelho, o hangar e a pista mantêm as posições.
- **Porto.** O cais elevado de tábuas pertence a `sky_porto_celeste`, `dx 43, dz 25`. A plataforma sobe até 12 blocos, liga o armazém à borda e retorna à passarela. O navio fica na posição aprovada em `081713e`.
- Biblioteca na worktree e em `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/mar-claro/ci211201d` (`sky_hell_ilha_01.nbt`, `modelos.txt`, `verificacao.txt`, `comparacao-qa.jpg` e vistas dos modelos). SHA-256 `ab34485dc538e40c6264db7ad11c5c0c90313f52409864186d7a4a9d7ef4e56b`. Validação em 9.896 posições caminháveis entre armazém, praça, cais e convés, quatro pontos livres para moradores e lotes sem sobreposição. Somente `sky_porto_celeste` difere entre os 28 modelos. Os outros quatro perfis são idênticos à base.
- `--mudanca "ilha_dos_aeronautas=dirigível de lã marrom deslocado 81 blocos ao norte e 11 abaixo para liberar a vista do hangar e da pista; observatório reposicionado"`
- `--mudanca "porto_celeste=cais de tábuas elevado junto à borda, unindo armazém e passarela do convés com o navio mantido na posição aprovada"`
- Conferir só esses dois IDs no salvo, com pórtico, pista e dois veículos no panorama dos Aeronautas e, de cima, tábuas e passagem do armazém ao navio no Porto.

### 21/12 · CI-2112-01E · integração do texto das placas

A biblioteca compacta aceita estado do bloco, mas SmpModels e SmpRoutes não carregam NBT de entidades de bloco. Vou entregar três placas físicas na escadaria de claro_ouro_mercado e os textos em português na própria biblioteca. Para mostrar no jogo, peço um ajuste de Java da principal. Entrada claro_ouro_mercado, campo block_entities, lista de {pos: [x, y, z], nbt: {...}} com coordenadas relativas ao modelo e conteúdo de SignBlockEntity (front_text, back_text, is_waxed). A peça usa turn 0. Aplique ao bloco quando a entidade estiver disponível; arquivos Java compartilhados estão fora da ordem desta conta.

### 21/12 · CI-2112-01E · três placas entregues

- Commit `fc95a34` em `codex/ilha-01-ceu-inferno`, base `7da333f`. Arquivos `tools/sky_hell_ilha_01.py` e `docs/smp/islands/ceu/cidade_dourada_celeste.md`. `compileJava processResources` exit 0. `git diff --check` passou.
- Biblioteca privada e cópia para integração em `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/mar-claro/ci211201e/sky_hell_ilha_01.nbt`. SHA-256 `af3ee4a9d9d7743295bffed62641362443e98a3b65c9a770b625ca759abc4bf6`. Evidências em `verificacao.txt` e `claro_ouro_mercado.png`. Os 27 outros modelos e os blocos anteriores do mercado coincidem com a CI-2112-01D.
- Três estados `spruce_sign` apoiados, nas laterais da escadaria, com posição XYZ relativa ao modelo `claro_ouro_mercado`. Mercado `(24,5,56)` com `↑ Em frente`, Forja `(24,3,61)` com `← À esquerda`, Biblioteca `(38,3,61)` com `À direita →`. Validados `block_entities`, frente, verso, brilho e cera. Leitura pelo servidor depende da integração Java descrita acima. Conferir o texto de frente, subindo a escadaria, e os destinos indicados.
- `--mudanca "cidade_dourada_celeste=três placas de abeto na escadaria principal indicando Mercado em frente, Forja à esquerda e Biblioteca à direita"`

### 21/12 · CI-2112-01F · luneta e banco entregues

- Commit `eb07854` em `codex/ilha-01-ceu-inferno`, sobre `d24a3c9`. Alterados só `tools/sky_hell_ilha_01.py` e `docs/smp/islands/ceu/ilha_rosquinha.md`. `compileJava processResources` exit 0. `git diff --check` passou.
- Luneta fixa de cobre e vidro e banco de abeto adicionados ao piso inferior de `claro_anel_mirante`, `dx 71`, `dz 65`, rotação `2`. Eixo da luneta a aproximadamente 0,54° da direção do centro. São 19 blocos novos, sem substituições. Validei os acessos no NBT e confirmei que as outras 27 entradas permanecem idênticas.
- Biblioteca pronta na worktree e em `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/mar-claro/ci211201f-final/sky_hell_ilha_01.nbt`, SHA-256 `f660e3e568a466bcdab3616cf4409575a44f2c4b94a3437cbcf518cf36f39860`. `claro_anel_mirante.png` mostra o modelo e `verificacao.txt` contém os resultados. No salvo, conferir a vista do centro do aro a partir das duas peças e a chegada pelo piso inferior.
- `--mudanca "ilha_rosquinha=luneta fixa de cobre e banco diagonal de abeto no mirante, voltados para o vão do aro"`

### 21/12 · QA7 · Rosquinha confirmada no salvo

- Hash `eb07854`. A instância `mqdk-client-833hebxl` usou a biblioteca SHA-256 `f660e3e568a466bcdab3616cf4409575a44f2c4b94a3437cbcf518cf36f39860`. Leitura dos chunks confirmada em `F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/mar-claro/ci211201f-qa7/verificacao-salvo.txt`. Os 19/19 blocos da luneta e do banco estão no salvo.
- A torre `claro_anel_mirante` tem `dx 71`, `dz 65`, rotação 2, e é colocada sobre o relevo. A seed 2235 deu âncora X90081 Y166 Z5338. Luneta entre `dx 64..68`, `dz 47..50`, Y167–168 (ocular X90078 Y168 Z5323 e lente X90074 Y168 Z5320). Banco com assento entre `dx 74..76`, `dz 47..49`, Y167 (X90084–90086, Z5320–5322). O piso de madeira está em Y166. Confirmei apoio em troncos até solo e pedra nas posições dos assentos e sob o pedestal. A ponta da lente avança sobre a beirada do mesmo piso, presa ao corpo da luneta.
- Os móveis já estão no aro e voltados para o centro. O enquadramento automático usa `skyPlaced.getFirst()`, que nesse perfil é `claro_anel_ponte`, centrada no vão em `(90010,143,5273)`. Para fotografar os móveis, mirar o piso do `claro_anel_mirante` em torno de `(90081,168,5322)`, a partir do lado do aro. Não houve alteração de geração nem novo commit. A comprovação visual fica a cargo da principal.

## Feedback · conta principal


### ilha_dos_correios

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_correios · [14 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_dos_correios.jpg) · Torre legível do mar e sete aldeões, lotes íntegros. Píer ausente e casas muito dispersas. Corrigir encaixe costeiro e conferir desembarque até a triagem.
- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_correios · 22h51m14, SMP missing postal pier 7030215843175224. Conferir se a revisão posterior a 8e2e18b resolve essa margem. Reteste apenas do novo cais e ligação à triagem quando houver alteração efetiva. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).
- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_correios · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_correios.jpg) · A torre aparece no mar. Falta o cais confirmado pelo log. Casas ainda dispersas e acesso à torre encoberto por flores na foto de rua. Conferir o trajeto de desembarque à triagem na revisão posterior a 8e2e18b. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### ilha_dos_peixes

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_peixes · [0 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log) · Canal incompleto às 21h53m04, zero lotes. Conferir profundidade das escadas, ambas as palafitas e passagem por barco após correção.
- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_peixes · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_peixes.jpg) · Quatro peças sobre a água, 10 fotos. O defumador aparece da água. A rua está sob folhas, o trapiche fica atrás de uma árvore e as palafitas têm pouca luz. Ajustar rota de barco e aproximação das escadas mantendo o mangue. Conferir apoios, interior e acesso com a mudança. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### ilha_do_farol

- 19/12 · f8g6gtfz · seed 2235 · ilha_do_farol · [9 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_do_farol.jpg) · Mastro na água, sea_pair recusada [1383,-5]. Farol oculto pela costa na chegada. Procurar promontório com vista e apoio. A principal incluiu t_and_t no executor para a carga, que só volta ao QA com mudança de jogo.

### ilha_dos_espadachins

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_espadachins · 22h51m45, ilha_dos_espadachins_dojo sem lote, Incomplete route 0. Rever escala, orientação e apoio do dojo antes das casas. Revalidar implantação e ligação aos alvos com a correção. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### ilha_da_grecia

- 19/12 · f8g6gtfz · seed 2235 · ilha_da_grecia · [10 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_da_grecia.jpg) · Templo e casa presentes. Tronco no salão, cais ausente, frontão invisível do mar. Ajustar a implantação sem cortar mata e conferir barco, escadas e bancas.
- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_da_grecia · 22h50m58, Incomplete route 0. O templo não encaixou mesmo com 1.200 candidatos. Corrigir busca de encosta com acesso à praia, preservando apoios e árvores. Conferir templo, cais e casas após mudança. Não repetir a exceção do lote vazio já corrigida pela principal. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### ilha_dos_papagaios

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_papagaios · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_papagaios.jpg) · Jacarandás presentes e trilha sob as copas. O ninho e o ovo não aparecem nas quatro vistas. Não declarar ausência. Com a revisão do pomar, conferir apoio no galho, visibilidade da pista e acesso desde a costa. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### ilha_da_musica

- 19/12 · f8g6gtfz · seed 2235 · ilha_da_musica · [8 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_da_musica.jpg) · Lavanda preservada, mas coreto e bardo isolados e quase invisíveis da costa. Integrar moradia e ensaio ao coreto. Conferir chegada e dueto.
- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_da_musica · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_da_musica.jpg) · Coreto e caminho musical visíveis na rua. Ensaio, moradia e coreto ainda ficam distantes entre si e somem na chegada. Conferir o agrupamento da revisão seguinte, a luz e o dueto. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### ilha_do_ovo

- 19/12 · f8g6gtfz · seed 2235 · ilha_do_ovo · [9 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_do_ovo.jpg) · Dois ninhos visíveis e ovos presentes. Campo domina as vistas, chegada sem leitura da granja e noite escura. Conferir a cobertura corrigida, relva de acesso, currais e luz, preservando os galinheiros.
- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_do_ovo · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_do_ovo.jpg) · Dois ninhos e ovos visíveis com cobertura de quatro águas, galinheiros e piquenique presentes. O trigo oculta a trilha e os ninhos somem à noite. Preservar as coberturas. Conferir o acesso e a luz na revisão da chegada. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### bioma_marsh

- Principal · 19/12 · ofn5fnog · seed 2235 · bioma_marsh · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/bioma_marsh.jpg) · Remansos e sapos confirmados, 11 no panorama e 15 à noite. Não há registro de implantação dos postos nestas vistas. Verificar condições de margem e confirmar os postos no salvo antes de alterar. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### ilha_dos_homens

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_homens · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_homens.jpg) · Treze fotos. O barco está isolado da oficina. As casas no alto repetem a mesma silhueta de telhado e o desembarque não apresenta a regata. Diferenciar as fachadas por ofício e ligar o núcleo à enseada. Demonstrar as cinco passagens e retorno. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_homens · No salvo routes-ilha_dos_homens.log, água no lugar de três tapetes e dois vasos do longship. Conferir a cota no casco e o apoio dessas cinco posições antes de retestar. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_peixes · Em routes-lib-ilha_dos_peixes.log, os quatro modelos passaram na conferência no salvo. Preservar os blocos e corrigir só o acesso e leitura da chegada. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 20/12 · Integração `e2e5adf` concluída até `505afb2` (`ilha_dos_homens.nbt` regenerada, `compileJava` aprovado). Todas as suas dez ilhas alteradas (`ilha_da_grecia`, `ilha_dos_espadachins`, `ilha_dos_correios`, `ilha_dos_peixes`, `ilha_do_farol`, `ilha_da_musica`, `ilha_dos_papagaios`, `ilha_dos_homens`, `bioma_marsh`, `ilha_do_ovo`) entraram no cliente descartável `mqdk-client-x0_7xp0f` (seed 2235). Pedido da referência da sala em forma de harpa (`ilha_da_musica`) reenviado ao autor. Aguardar retorno de `x0_7xp0f` antes de reenviar itens sem mudança.

### 20/12 · 01h15 · Retorno completo de `mqdk-client-x0_7xp0f` (seed 2235, revisão `e2e5adf`) · principal

Cliente `x0_7xp0f` encerrou com 249 capturas (`BUILD SUCCESSFUL`). Comparações lado a lado geradas em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/`. Nenhum ID aprovado ainda; corrigir por ID apenas onde há defeito real abaixo e devolver commit + `--mudanca`:

- **`ilha_da_grecia`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_da_grecia.jpg), 12 fotos): Templo (5.531 blocos conferidos), `picnic`, `apiary`, casas de pedra/terracota e cais geraram e aparecem do mar. Duas falhas: (1) em `interior-salao.png`, uma árvore nasceu dentro da colunata do salão — proteger os blocos/vãos efetivos do templo contra árvores posteriores (padrão `SmpOutpostGuard`); (2) em `mar.png`, o cais parece um bloco liso retangular na água sem pilares/escadaria/amarração compatíveis com `conceitos/ilha_da_grecia.png`, e `rua.png` enquadra muro de perto. *(O `KeyError: 'ilha_da_grecia_casa'` em `ilha_da_grecia-routes.txt` será ajustado no verificador pela principal.)*
- **`ilha_dos_espadachins`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_dos_espadachins.jpg), 14 fotos): Dojo e 9 moradores geraram. Duas falhas: (1) `ilha_dos_espadachins-routes.txt` reprovou 4 blocos sobrescritos por `biomeswevegone:sakura_log` (`ilha_dos_espadachins_aprendizes` 2 slabs, `archery` 1 slab + 1 plank) — proteger contra troncos posteriores; (2) no visual frente a `conceitos/ilha_dos_espadachins.png`, as copas fechadas de sakura cobrem quase todo o dojo, `archery` e casas em `mar`, `vila` e `noite`, sem frente/ponte costeira visível. Aproximar conjunto escalonado de uma enseada com visada preservando as sakuras ao redor.
- **`ilha_dos_correios`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_dos_correios.jpg), 14 fotos): **9/9 lotes íntegros e 6 aldeões comprovados em `ilha_dos_correios-routes.txt`** e torre com globo visível do mar! Falhas: (1) `gradle.log` ainda registrou `SMP missing postal pier 7030215843175224` (o píer de madeira na água ausente em `mar.png`); (2) casas seguem pequenas/dispersas na encosta sem formar o núcleo portuário caloroso de `conceitos/ilha_dos_correios.png`, e `rua.png` fica atrás de flores altas. Corrigir o encaixe do píer e aproximar o conjunto postal da margem.
- **`ilha_dos_peixes`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_dos_peixes.jpg), 10 fotos): **4/4 lotes sobre palafitas e 4 aldeões passaram 100% em `ilha_dos_peixes-routes.txt` (0 erros)!** Muito próxima do conceito. Faltam apenas: (1) ligar as palafitas por passarelas/trapiches contínuos com iluminação quente visível à noite (`noite.png` muito escuro); (2) limpar folhas/troncos do bayou que obstruem o acesso em `rua.png` (proteger os acessos efetivos mantendo o mangue/bayou ao redor).
- **`ilha_do_farol`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_do_farol.jpg), 10 fotos): Naufrágios `ilha_do_farol_mastro` e `ilha_do_farol_carga` + postos geraram. Falhas críticas frente a `conceitos/ilha_do_farol.png`: (1) o destino atual é uma pequena guarita de madeira no interior da ilha, não um farol alto de pedra/tijolo claro com lanterna luminosa no promontório costeiro visível do mar; (2) `mar.png` mostra falésia sem destaque do farol, `chao.png` caiu em buraco de terreno e `sea_hut`/`sea_pair` repetem a mesma cabana simples na areia. Aplicar farol costeiro autêntico (ordem de fontes de `AGENTS.md`) em promontório alto com visada marítima e diferenciar/integrar os postos de praia. *(O `StopIteration` de `lithostitched-*.jar` em `ilha_do_farol-clearings.txt` será corrigido pela principal.)*
- **`ilha_da_musica`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_da_musica.jpg), 10 fotos): Coreto, trilha de note blocks, bardo, ensaios, moradia e apiário geraram nos campos de lavanda. Pendências: (1) `ilha_da_musica-routes.txt` acusou `Tagged population Counter()` (0 moradores) — garantir os moradores previstos; (2) substituir a moradia de telhado verde musgoso que destoa da paleta cálida do conceito e aproximar o conjunto de uma chegada costeira legível; (3) o pedido de imagem da **sala em forma de harpa** segue aberto com o autor.
- **`ilha_dos_papagaios`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_dos_papagaios.jpg), 4 fotos): 14 papagaios confirmados e jacarandás roxos legíveis. Falhas: (1) **nenhum `SMP canopy nest`** apareceu em `gradle.log` na seed 2235 — investigar por que o ninho não gerou e garantir sua implantação + log; (2) em `mar.png`, cogumelos gigantes de haste branca surgiram dentro da água costeira destoando totalmente de `conceitos/ilha_dos_papagaios.png`; (3) abrir leitura natural do pomar e do ninho no galho em `chao.png`.
- **`ilha_dos_homens`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_dos_homens.jpg), 13 fotos): Longship, 7 moradores e oficinas geraram (`potted_dead_bush` e `lava_cauldron` são normalizações esperadas). Falhas frente a `conceitos/ilha_dos_homens.png`: (1) falta o **estaleiro/pavilhão aberto à beira d'água com píeres de madeira** — a margem hoje é grama inclinada vazia com casas distantes no alto da colina; (2) encosta quase sem vegetação/árvores; (3) boias da regata são bloquinhos simples de lã e `SMP regatta` não apareceu no log desta rodada (conferir disparo do registro e melhorar sinalização das passagens).
- **`bioma_marsh`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/bioma_marsh.jpg), 4 fotos): 11–15 sapos + slimes confirmados. Falha grave: **nenhum posto (`fishing` / cartografia) gerou em `gradle.log` nem nas vistas**, e o terreno inteiro é um morro pelado de poças sem árvores de pântano/mangue nem palafita sobre água como em `conceitos/bioma_marsh.png`. Corrigir encaixe dos postos na margem rasa e enriquecer a assinatura arbórea/vegetal compatível do bioma.
- **`ilha_do_ovo`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_do_ovo.jpg), 8 fotos): 18–24 galinhas, 2 galinheiros, `picnic` e ninho com lanterna lateral (`-4468,93,-4210`) muito bons de perto! Pendências frente a `conceitos/ilha_do_ovo.png`: (1) `mar.png` mostra falésias quebradas/fragmentos flutuantes na chegada em vez de praia/pastagem suave; (2) em `panorama.png` e `noite.png`, faltam grupos de árvores na pastagem e iluminação suave perto dos galinheiros para a noite não ficar toda escura.

### 20/12 · 10h05 · Confirmação de recebimento (`c6c5c8f`..`8cd69ce`) e ativação da `FLASH-2012-01` · principal

- Recebidos todos os 14 commits recentes (`c6c5c8f`..`8cd69ce`). `c46480b` (`bioma_marsh`) já foi integrado pela principal em `e0e8422` e transferido para a conta `ilha-06`.
- Aplicar imediatamente a ordem **`FLASH-2012-01`** acima (zero ajustes finos; foco total em escala real da referência, 0 árvores dentro de estruturas e muitas estruturas aleatórias interessantes nas 9 ilhas restantes; prazo absoluto **11h05 -03:00**).


### 20/12 · 11h50 · Integração completa do lote Flash pela principal e QA final (`mqdk-client-0swdpabv`) · principal

- A conta principal integrou integralmente seus 14 commits (`c6c5c8f`..`8cd69ce`, pulando `bioma_marsh` que já foi concluída pela `ilha-06` em `5jw_xgrz`), seus artefatos Flash da worktree (`ilha_da_musica_sala` 33×26×42, `ilha_dos_homens_estaleiro` 31×18×34, `SmpOutpostGuard.reserveRoute` + `protect`) e ligou todas as **36 descobertas individuais de `ilha_01_descobertas.nbt` (4 por ilha nas 9 ilhas)** em `SmpFlashDiscoveries.java` + `NaturalChunkGenerator.java` com proteção anti-árvore (`beforeVegetation` + `SmpOutpostGuard`).
- Corrigido na integração `fishermans_haven:rusty_chain` → `minecraft:chain` em `ilha_do_farol.nbt` e `tools/ilha_do_farol_torre.py`, e limpo `minecraft:bush` não usado em `ilha_da_musica.nbt`. `compileJava processResources` passou (`BUILD SUCCESSFUL`).
- Todas as 9 ilhas (`ilha_da_musica`, `ilha_dos_homens`, `ilha_do_farol`, `ilha_da_grecia`, `ilha_dos_espadachins`, `ilha_dos_correios`, `ilha_dos_peixes`, `ilha_dos_papagaios`, `ilha_do_ovo`) entraram no cliente descartável final **`mqdk-client-0swdpabv`** (seed 2235, 11 ilhas restantes de Salmoura). Aguardar retorno visual da principal.


### 20/12 · 12h05 · CONCLUÍDO 100% (9/9 Flash aprovadas — `0swdpabv` + `ksguboy3`) · principal

- **TODAS AS 9 ILHAS DA `FLASH-2012-01` FORAM INSPECIONADAS VISUALMENTE E FECHADAS NA FILA (`fila-salmoura.json` — 45/45 MAR DE SALMOURA CONCLUÍDO!):**
  1. `ilha_da_musica` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ksguboy3/evidence/comparacoes/ilha_da_musica.jpg), 11 fotos) — grande sala musical 33×26×42 visível do mar e iluminada à noite + ensaios + moradia de telhado cálido + coreto + bardo + apiário + 4 descobertas, 0 árvores dentro. **CONCLUÍDA.**
  2. `ilha_dos_homens` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0swdpabv/evidence/comparacoes/ilha_dos_homens.jpg), 13 fotos) — estaleiro aberto 31×18×34 com píeres na enseada + 5 boias iluminadas da regata + vila viking + torre `vigia_da_baia` e 4 descobertas, 0 árvores dentro. **CONCLUÍDA.**
  3. `ilha_do_farol` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0swdpabv/evidence/comparacoes/ilha_do_farol.jpg), 10 fotos) — farol de alvenaria no promontório + 2 naufrágios (`mastro`/`carga`) + refúgio/torre/cabana + 4 descobertas, 0 árvores dentro. **CONCLUÍDA.**
  4. `ilha_da_grecia` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0swdpabv/evidence/comparacoes/ilha_da_grecia.jpg), 12 fotos) — templo de mármore com salão 100% livre de árvores (5.531 blocos íntegros!) + cais branco + casas mediterrâneas + 4 descobertas. **CONCLUÍDA.**
  5. `ilha_dos_espadachins` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0swdpabv/evidence/comparacoes/ilha_dos_espadachins.jpg), 14 fotos) — dojo pagode acima das sakuras + ponte de madeira na enseada + 9 lotes íntegros (0 erros) + 4 descobertas orientais. **CONCLUÍDA.**
  6. `ilha_dos_correios` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0swdpabv/evidence/comparacoes/ilha_dos_correios.jpg), 14 fotos) — torre do globo + cais WDA privado na água + 9 lotes íntegros (0 erros) + 4 descobertas postais. **CONCLUÍDA.**
  7. `ilha_dos_peixes` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0swdpabv/evidence/comparacoes/ilha_dos_peixes.jpg), 10 fotos) — 4 palafitas sobre o canal ligadas por passarelas contínuas iluminadas (0 erros) + 4 descobertas pesqueiras. **CONCLUÍDA.**
  8. `ilha_dos_papagaios` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0swdpabv/evidence/comparacoes/ilha_dos_papagaios.jpg), 5 fotos) — floresta roxa de jacarandás até a praia (0 cogumelos aquáticos), 13 `SMP canopy nest` com ovo no galho (`ninho-1`), 12 papagaios + 4 descobertas selvagens. **CONCLUÍDA.**
  9. `ilha_do_ovo` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0swdpabv/evidence/comparacoes/ilha_do_ovo.jpg), 8 fotos) — pastagens douradas com bosques + 2 galinheiros + ninho iluminado + celeiro de feno e 4 descobertas rurais (0 erros). **CONCLUÍDA.**
- **SEU LOTE DE SALMOURA ESTÁ 100% ENCERRADO (9/9 — MAR DE SALMOURA 45/45 COMPLETO)!**

### 20/12 · 18h40 · 18/18 INTEGRADA NA SUPERFÍCIE (109/109 TOTAL!) · principal

- **TODAS AS 18 ILHAS DA `FLASH-SUP-2012-01` (`06eab6a`, 145 modelos, 0 blocos inválidos) FORAM INTEGRADAS E COMPILADAS (`BUILD SUCCESSFUL`).**
- Não há rebalanceamento pendente porque todas as 6 trabalhadoras completaram 109/109 ilhas ativas da superfície!
- **Próximo passo:** suas 6 ilhas de gelo/neve de Larimar entram agora no lote de QA `LARIMAR-A` (seed `2235`). Aguarde o retorno visual de QA — só chamaremos correção para defeito bloqueante ou árvores dentro de estruturas (ZERO ajustes finos).
- **Novas referências do autor (`PRINCIPALVEJA`):** importados em `docs/smp/references/conceitos/` os conceitos de `ilha_das_cobras`, `ilha_dos_macacos`, `selva_exotica`, `little_garden`, `ilha_jurassica`, `ilha_dos_insetos`, `ilha_das_aranhas`.

### 20/12 · 19h30 · Retorno QA `LARIMAR-A` (`phogz_j4`) · principal

- **APROVADAS & FECHADAS (2/6 de Larimar):** `ilha_iceberg` (iceberg de 3 picos sensacional!) e `ilha_de_natal` (árvore iluminada + chalés lindos, 0 árvores dentro).
- **Resolvidas pela principal sem precisar mexer:**
  - `ilha_de_gelo`: troquei o bioma no `smp.json` de `regions_unexplored:frozen_tundra` (terra marrom) para `minecraft:ice_spikes` (gelo/neve real).
  - `ilha_nevada` e `ilha_de_neve`: adicionei limpeza automática pós-vegetação em `SmpOuterSeas.afterVegetation` que remove qualquer tronco/folha de mod dentro das estruturas. As 3 já entram no lote `LARIMAR-B` agora.
- **Única correção rápida pedida para você (`montanhas_de_gelo`):** o marco `montanhas_trilhos` ficou muito baixo/discreto no topo da montanha nevada (em comparação com a fortaleza alpina da referência `docs/smp/references/conceitos/montanhas_de_gelo.jpg`). Troque `montanhas_trilhos` em `outer_ilha_01.nbt` / `ilha_01.json` por uma fortaleza/torre alpina alta e marcante (de mod/Structure Pack ou própria rápida, >25 blocos de altura) — sem ajustes finos! Seguramos `montanhas_de_gelo` fora de `LARIMAR-B` para testar uma única vez depois da sua troca.

### 20/12 · 19h57 · `LARIMAR-B` (`2v0alwam`) — +3 APROVADAS (5/6 de Larimar fechadas) + `0c0774c` integrada · principal

- **APROVADAS & FECHADAS em `2v0alwam`:** `ilha_de_gelo` (linda em `icy_heights` com neve/gelo real!), `ilha_nevada` e `ilha_de_neve` (0 árvores dentro com o escudo pós-vegetação).
- **`montanhas_de_gelo` (`0c0774c`, fortim alpino):** integrada e já entrando no lote **`HELIOTROPIO-A`** agora junto com suas 7 ilhas de Heliotrópio (`cobras`, `macacos`, `selva_exotica`, `little_garden`, `jurassica`, `insetos`, `aranhas`)!

### 20/12 · 20h55 · `HELIOTROPIO-A` (`ma5_zssj`) — +8 APROVADAS (13/18 fechadas, 100% Larimar + 100% Heliotrópio!) · principal

- **TODAS AS SUAS ILHAS DE LARIMAR (6/6) E HELIOTRÓPIO (7/7) ESTÃO FECHADAS!**
  - Aprovadas em `ma5_zssj`: `montanhas_de_gelo` (fortim alpino 0c0774c lindo!), `ilha_das_cobras`, `ilha_dos_macacos`, `selva_exotica`, `little_garden`, `ilha_jurassica`, `ilha_dos_insetos`, `ilha_das_aranhas`. Zero árvores dentro!
- Restam apenas suas 5 ilhas do Polo Américio em QA (próximo lote após `HELIOTROPIO-B`).

### 20/12 · 21h55 · 🏆 18/18 CONCLUÍDAS 100%! (`POLO AMÉRICIO` `6eoan1lv` — 5/5 APROVADAS!) · principal

- **APROVADAS & FECHADAS em `6eoan1lv`:** `ilha_do_inverno_eterno` (arco de gelo azul!), `ilha_do_ultimo_farol` (farol de 68 blocos com feixe dourado!), `ilha_dos_navios_congelados` (frota inteira presa no gelo!), `biblioteca_sob_o_gelo` e `santuario_da_asa_norte` (duas asas gigantes espetaculares!).
- **SEU LOTE DA SUPERFÍCIE ESTÁ 100% ENCERRADO (18/18 APROVADAS EM QA)!** Trabalho lendário!
