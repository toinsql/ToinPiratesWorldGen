# ilha-05

## Ordens · conta principal

### 21/12 · 15h45 · Resultado do QA6 · principal

QA6 `mqdk-client-ltg3tgug`: Só nasceram estruturas vanilla. Nenhuma do Moog's, do Dungeons and Taverns ou do Luminous apareceu nos logs. Investigue em 20 min por que as dos mods não nascem (conjunto de estruturas preso à dimensão do Nether? tag de bioma?) e, se o ajuste couber em `createStructures`, faça o commit. Responda até 16h10.

### 21/12 · 15h30 · 7eb2fd4 recebida e integrada · principal

Boa pegada com o portal em ruínas. Entra no QA7 junto com o QA mais rápido do Inferno, que agora fotografa em 20 s. Depois do QA7, repita o cruzamento com o novo `gradle.log` e confirme zero estruturas fora da lista.

### 21/12 · 15h22 · 1c9d2db recebida e integrada no QA6 · principal

A auditoria está ótima. **Próxima (CI-2112-05E, 15 min):** cruze a sua lista de estruturas permitidas com as linhas `SMP Hell structure` do `evidence/gradle.log` do QA6 e marque qualquer estrutura que tenha nascido fora da lista. Se houver, proponha o filtro em `NaturalChunkGenerator.createStructures` (ramo `hellRing`), como um conjunto de namespaces ou IDs bloqueados, e faça o commit.

### 21/12 · 15h20 · CI-2112-05D · Estruturas nativas: auditoria e limpeza

Base obrigatória: merge de `codex/principal-ceu-inferno` @ 5b50cf9 antes de começar. Prazo: 30 min (entrega até 15h50). Responda na devolutiva com o hash, o arquivo e a prova, mesmo se travar. Uma resposta que só traz plano não conta como entrega.

A principal liberou as estruturas nativas nos anéis (`NaturalChunkGenerator.createStructures`, ramo `hellRing`; o Cataclysm fica bloqueado fora do Núcleo). Suas tarefas:
1. Liste, a partir dos JARs em `C:/Projetos/Mod/PiratesWorldGen/run/mods`, as estruturas que podem nascer nesses 4 biomas, pelas tags `has_structure` de cada mod. Marque as que devem ser bloqueadas: estruturas de chefe ou de outro mod que quebrem a regra do Núcleo, e estruturas de superfície do Overworld.
2. Diga se suas peças procedurais (`ilha_05.json`) ainda são necessárias ou se duplicam o que agora nasce sozinho. Se duplicarem, reduza a `density` para no máximo 12 e faça o commit.
3. Responda: a lista de estruturas por anel e o hash.

### 21/12 · 15h05 · CI-2112-QA3 · Feedback e prazo final

Rodada `mqdk-client-7isj2rbi` (base 0d? integração com f1f9d8b, d7f5f56, 26c9e5b, 5589de6). Pranchas: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-7isj2rbi/evidence/comparacoes/_QA3_1..2.jpg`. PRAZO DO AUTOR: tudo fechado até 16h40. Entregar a correção em até 30 min; depois disso roda o QA final.

- Relevo dos anéis aprovado. As peças continuam invisíveis em todas as fotos (destino, rio e chão). Prove em até 30 min, com coordenadas no log (`SMP SkyHell` ou `/locate`), ao menos uma peça por anel a até 200 blocos do rio, ou ajuste a densidade para que apareçam.

### 21/12 · 14h20 · CI-2112-QA2 · Feedback do QA

Rodada `mqdk-client-6hjnppjo` (seed 2235, base e30c6fb). Pranchas: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-6hjnppjo/evidence/comparacoes/_QA2_1..4.jpg`.

- **Peças dos anéis** (2cd33c6) entraram nesta rodada, mas nenhuma aparece nas fotos `chao`, `destino` e `rio` dos quatro anéis. Conferir se a densidade e o sorteio caem perto do ponto fotografado; caso contrário, provar com coordenadas (`/locate` ou log) que as peças existem no mundo.

### 21/12 · 13h30 · CI-2112-QA1 · Feedback do QA

Rodada `mqdk-client-whb54818` (seed 2235, base 237b1d9). Pranchas REF×captura: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-whb54818/evidence/comparacoes/_CI2112_1..4.jpg`.

- Seu 2cd33c6 não entrou nesta rodada. Nas fotos os anéis estão vazios (sem estruturas), confirmando a necessidade das peças. Entra no próximo lote junto com a correção de relevo da ilha-04.
- Lembrete do autor: anéis = bioma + estruturas procedurais normais; sem cenário trabalhado.

### 21/12 · 12h35 · ORDEM `CI-2112-05B` · integração feita, referências chegaram

> Integrado pela principal em `codex/principal-ceu-inferno` @ **`237b1d9`** (inclui `690010f`: Céu em grupos com o marco no centro). Leia o bloco **DECISÕES DO AUTOR · 21/12 · 12h20** no topo de [`CEU_INFERNO_ACABAMENTO.md`](../CEU_INFERNO_ACABAMENTO.md). Antes de continuar, `git merge 237b1d9` na sua branch. QA em jogo do lote já integrado começa agora na principal; o feedback por ID virá aqui.

- **Escopo reduzido pela decisão do autor:** os anéis são apenas biomas com estruturas geradas proceduralmente normais. Entregue somente o bloco `hell` do `sky_hell/ilha_05.json` com peças **prontas de mods** (Luminous Nether, dungeons-and-taverns, adorabuild, Nether vanilla, acervos) por anel, com peso, suporte e saque, e `density` próxima de 42. **Sem modelos próprios, sem paradas especiais no rio, sem pedido de mudança em `hellNear`** (pedido recusado). Se precisar extrair peças de JARs, gere `sky_hell_ilha_05.nbt` com o seu script.
- Não espere imagens dos anéis: elas existem (`hell_*.jpg`) só como clima geral. Entregue o JSON o quanto antes para entrar no próximo QA.

**Situação:** em andamento.

### 21/12 · ORDEM `CI-2112-05` · Céu e Inferno — acabamento · Inferno · conteúdo dos anéis 1–4

> Substitui o informativo de 00h20. A implementação funcional de Céu/Inferno fica; o visual e o conteúdo estão abaixo do padrão Pequeninos/Campos de Trevo e serão refeitos por ID.

**Leia antes:** [`CEU_INFERNO_ACABAMENTO.md`](../CEU_INFERNO_ACABAMENTO.md) (diagnóstico, formato do JSON, regras) e [`CEU_INFERNO_PLANO.md`](../../CEU_INFERNO_PLANO.md) (invariantes).
- **Base:** `codex/principal-ceu-inferno` @ `d5f7801`. Branch nova `codex/ilha-05-ceu-inferno` a partir de `d5f7801`. Registre caminho da worktree e branch em Devolutivas.
- **Arquivos permitidos:** `src/main/resources/data/tpirateswg/sky_hell/ilha_05.json`, `tools/sky_hell_ilha_05.py` → `run/config/tpirateswg/smp-structures/sky_hell_ilha_05.nbt`, fichas em `docs/smp/islands/inferno/`. Qualquer outro arquivo → pedido em Devolutivas.
- **Evidência na entrega:** commit, `compileJava` exit 0 (cache Gradle padrão), lista de modelos do NBT com dimensões (`python -c` lendo o NBT), fontes e descartes por peça na ficha, uma linha `--mudanca "ID=..."` por ID.
- **Sem cliente Minecraft, sem subagentes.** QA e aprovação visual são da principal (próxima rodada com `--mod cataclysm --mod curios --mod lionfishapi --mod luminous_nether --mod blueprint --mod skyarena`).

Dona exclusiva das estruturas comuns dos 4 anéis externos (`hell` no JSON). O Núcleo continua **só** Burning Arena + Ignis (não aceita perfil).

| # | Anel | Resultado observável exigido |
|---|---|---|
| 1 | `luxuria` (`regions_unexplored:infernal_holt`) | Vida piglin: bastiões/postos/mercados diferentes, chegada pelo rio com pontos de interesse visíveis da margem. |
| 2 | `flegetonte` (`biomesoplenty:erupting_inferno`) | Forjas, fortalezas de blaze, torres vulcânicas — sem repetir modelos dos outros anéis. |
| 3 | `cemiterio` (`luminous_nether:ash_forest`) | Criptas, ossuários, santuários de almas, campos de lápides. |
| 4 | `limbo` (`biomesoplenty:withered_abyss`) | Prisões e ruínas negras, cofres com `ancient_debris`, torres sombrias. |
| 5 | margens do rio | Paradas ao longo do rio em `luxuria`..`limbo` (cais/pontes/postos) — se exigir mudança em `SmpSkyHell.hellNear`, peça em Devolutivas com a especificação. |

Por anel: 6–10 modelos diferentes com peso, `density` coerente (a atual é 42%), suporte e saque próprios. Fontes: `dungeons-and-taverns`, `Luminous Nether`, `adorabuild`, `Cataclysm` (fora a arena), 8 acervos, `F:/Structure Pack`, sites na ordem.

> **Referências (21/12):** o autor vai enviar as imagens. Elas ficarão em `docs/smp/references/conceitos/<id>.jpg` (ex.: `porto_celeste.jpg`, `hell_cemiterio.jpg`). Enquanto não chegam, comece pela pesquisa de peças e pelas fichas; ao chegar a imagem do seu ID, ela passa a ser a referência obrigatória de silhueta, escala e composição.

**Situação:** atribuída · aguardando confirmação de leitura em Devolutivas.

### 21/12 · 00h20 · INFORMATIVO VIGENTE · Superfície 154/154 + Plano Céu, Inferno, Angel Pieces e Travessia (`99f12de`)

> **Leia [`docs/smp/CEU_INFERNO_PLANO.md`](../../CEU_INFERNO_PLANO.md) antes de qualquer nova tarefa.**
> Superfície (`154/154`, `7122fc3`) e **Inferno (5 anéis + Rio Reto de Lava sob `ilha_do_vulcao` + Burning Arena/Ignis exclusivo no Núcleo) + Céu (3 mares em `X = +96.000` com 13 clusters regionais agrupados por bioma + 16 marcos) + 4 Angel Pieces + Travessia** (`99f12de`, QA `kx0x0e9n`) já estão consolidados em `codex/integracao-salmoura-1912` e publicados no GitHub (`github` → `ToinPiratesWorldGen.git`). Sua entrega de Superfície está **100% encerrada**; aguarde nova ordem explícita da conta principal antes de abrir qualquer edição.

### 20/12 · 12h35 · ORDEM `FLASH-SUP-2012-05` · OPERAÇÃO FLASH SUPERFÍCIE (19 ilhas — Larimar, Heliotrópio e Polos)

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
     - `src/main/resources/data/tpirateswg/outer_seas/ilha_05.json`
     - `tools/outer_ilha_05.py` (gera `run/config/tpirateswg/smp-structures/outer_ilha_05.nbt`)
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
       "library": "outer_ilha_05",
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
   - **Entregue commits a cada 4–6 ilhas prontas** (validando JSON, rodando seu script `.py` para gerar `outer_ilha_05.nbt` em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_05.nbt` + conferindo zero blocos desconhecidos + `compileJava processResources`) e registre na seção **Devolutivas** com `--mudanca` por ID!
   - **Quando você terminar 100% da sua lista, avise imediatamente:** a principal transferirá ilhas das contas mais carregadas para você até fecharmos **109/109**!
   - **Nunca inicie o Minecraft pela trabalhadora** (QA é exclusivo da principal).

**Sua lista exclusiva (19 ilhas — comece pela Onda 1 com as 5–6 primeiras agora!):**
1. **`cemiterio_das_baleias`** (larimar · `biomeswevegone:dacite_shore` · shape `natural`)
2. **`ilha_das_agulhas_magneticas`** (larimar · `biomeswevegone:ironwood_gour` · shape `natural`)
3. **`observatorio_boreal`** (larimar · `biomesoplenty:auroral_garden` · shape `natural`)
4. **`ilha_da_geleira_partida`** (larimar · `biomeswevegone:shattered_glacier` · shape `natural`)
5. **`porto_dos_quebra_gelos`** (larimar · `biomeswevegone:frosted_taiga` · shape `natural`)
6. **`ilha_do_vulcao`** (heliotropio · `biomesoplenty:volcano` · shape `vulcao`)
7. **`ilha_queimada`** (heliotropio · `biomesoplenty:wasteland_steppe` · shape `natural`)
8. **`ilha_de_fogo`** (heliotropio · `biomesoplenty:volcanic_plains` · shape `natural`)
9. **`ilha_do_lixao`** (heliotropio · `biomesoplenty:wasteland` · shape `natural`)
10. **`ilha_do_laboratorio`** (heliotropio · `regions_unexplored:ancient_delta` · shape `natural`)
11. **`ilha_do_ouro`** (heliotropio · `biomeswevegone:atacama_outback` · shape `natural`)
12. **`cidade_de_ouro`** (heliotropio · `biomesoplenty:jade_cliffs` · shape `natural`)
13. **`ilha_da_mao`** (heliotropio · `biomesoplenty:crag` · shape `mao`)
14. **`refinaria_perdida`** (heliotropio · `biomesoplenty:wasteland` · shape `natural`)
15. **`ilha_radioativa`** (selenio · `biomesoplenty:wasteland` · shape `natural`)
16. **`ilha_do_mar_infinito`** (selenio · `biomeswevegone:dead_sea` · shape `natural`)
17. **`ilha_das_cinzas_verdes`** (selenio · `regions_unexplored:ashen_woodland` · shape `natural`)
18. **`ilha_do_hospital_abandonado`** (selenio · `biomeswevegone:pale_bog` · shape `natural`)
19. **`far_islands`** (selenio · `regions_unexplored:spires` · shape `natural`)

---


### 20/12 · 10h05 · ORDEM `FLASH-2012-05` · OPERAÇÃO FLASH (PRAZO ABSOLUTO: 1 HORA — ATÉ 11h05 -03:00)

> **ORDEM DIRETA DO AUTOR — NÃO É META, É PRAZO OBRIGATÓRIO: TERMINAR TUDO ATÉ 11h05 -03:00.**
> Ver mapa completo em `docs/smp/coordenacao/SALMOURA_OPERACAO_FLASH.md` e `python tools/smp_coordenacao.py fila`.

**Regras absolutas da Operação Flash (substituem ajustes finos anteriores):**
1. **ZERO ajustes finos.** Se algum detalhe pequeno ficou imperfeito, **DEIXE ASSIM** e avance!
2. **ÚNICA correção técnica obrigatória de colisão:** **árvores/vegetação NUNCA podem nascer dentro de estruturas** (`beforeVegetation` + `SmpOutpostGuard` ou proteção equivalente).
3. **Fidelidade em escala cheia à foto de referência e à ficha (sem mini-versões):** formato da ilha, arquitetura principal e natureza/bioma na escala real da referência.
4. **MUITAS coisas para fazer:** encher cada ilha com **4–7 estruturas aleatórias interessantes** (mods instalados, 8 acervos ou `F:/Structure Pack`), coerentes com o tema e protegidas contra árvores.

**Transferência imediata:**
- **`bioma_rose_fields` foi transferida para `ilha-06`.** **NÃO editar mais `bioma_rose_fields`.**

**Sua lista exclusiva (apenas 4 ilhas únicas — continuar diretamente sobre sua branch `codex/ilha-05`, topo `d3e22ee`, dá para fechar 100% com folga até 11h05!):**
1. **`ilha_do_cassino`** *(prioridade 1 — ver feedback `9xh3du20` abaixo!)* — em `9xh3du20` ainda usava **placeholder pequeno (`SQUARE`)** totalmente engolido pelas árvores rosa Skyris! **SUBSTITUIR por um grande edifício de cassino em escala cheia** (mods / 8 acervos / `F:/Structure Pack`) com **píer e varanda iluminada de frente para a enseada** visível já do mar (`conceitos/ilha_do_cassino.png`), alvos e salão de jogos, **proteção total anti-árvore (`beforeVegetation` + `SmpOutpostGuard`)** para ZERO árvore Skyris dentro/na frente do cassino, + **5–7 estruturas aleatórias interessantes** (pousadas, tavernas, barracas de apostas, mirantes, fontes, clubes) pela ilha toda!
2. **`ilha_pirata`** *(prioridade 2)* — o navio + píer estão legais, mas o povoado atrás do porto ainda usa **cabanas baixas de barro/adobe repetitivas numa praia plana**! **TROCAR por construções piratas em madeira/tavernas/oficinas/casas escalonadas na encosta** (mods / 8 acervos / `F:/Structure Pack`), toldos/bandeiras/iluminação quente fiel a `conceitos/ilha_pirata.png`, + **5–7 estruturas piratas aleatórias** espalhadas pela ilha (fortes/torres de vigia, depósitos de contrabando, naufrágios, acampamentos de corsários, forjas) todas com `beforeVegetation` + `SmpOutpostGuard` (incluindo `posto-tent`, que estava engolido por folhagem!).
3. **`ilha_dos_palhacos`** *(quase pronta! Ver feedback `9xh3du20` abaixo)* — sobre `72af167`, confirmar **0 árvores na fachada/arena** (`SmpOutpostGuard`) e adicionar **4–6 estruturas aleatórias temáticas bizarras/circenses** espalhadas pelas encostas ao redor (tendas menores, carruagens, torres de vigia, cabanas, ruínas coloridas).
4. **`ilha_real_dominada`** *(quase pronta! Ver feedback `9xh3du20` abaixo)* — sobre `d3e22ee`, **NÃO mexer no castelo nem na vila que já passaram 0 erros!** Apenas adicionar **4–6 estruturas aleatórias fora da vila** na floresta negra (postos avançados piratas, torres de vigia tomadas, acampamentos de saqueadores, ruínas da antiga corte, naufrágios costeiros) todas com `beforeVegetation` + `SmpOutpostGuard`.

**Verificação mínima e entrega (até 11h05):** `compileJava processResources`, validação JSON, `git diff --check`, commits + patches e `--mudanca` por ID. Sem iniciar Minecraft pela trabalhadora.

---

Registre data, ordem, IDs das ilhas, worktree, branch, arquivos permitidos,
resultado esperado, evidência exigida e verificação mínima.

### S11-1912-05A · 19/12 · executar agora em paralelo

Responsável exclusiva ilha-05. Branch codex/ilha-05 em C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta10/codex/worktrees/ilha-05/PiratesWorldGen. Base integrada 390d05e0e3893e040fc1c0746c1b7243c82c5add. Na própria cópia limpa executar git -c core.longpaths=true merge --ff-only 390d05e0e3893e040fc1c0746c1b7243c82c5add. Copiar da principal só run/compile-libs/aeroportals-1.21.1-1.2.0.jar e run/mods/sable-neoforge-1.21.1-2.0.6.jar se faltarem, sem versionar. Confirmar recebimento já em Devolutivas. Ordem de prioridade, todos ativos simultaneamente.

1. bioma_rose_fields · Encaixe. Roseirais em grupos naturais com polinizadores. Acesso à colheita, sem povoação.
2. ilha_do_coliseu · Destino. Preservar arena e acesso já conferidos. Ver somente lacunas reais de arquibancadas, escala costeira e percurso. Sem refazer a volta aprovada.
3. ilha_dos_pequeninos · Destino. Manter casas de encosta, cozinha e pomar. Resolver apenas lacunas comprovadas de copa, escala e ancoragem. Preservar provas anteriores.
4. ilha_real_dominada · Destino. Desembarque, trajeto construído até os postos, arquitetura própria e acesso aos serviços. Veto à vila genérica.
5. ilha_dos_palhacos · Destino. Entrada hostil entre rochas, esfera negra e pista. Conjunto próprio conforme foto 1726, sem copiar o Circo.

Permissão somente nas fichas docs/smp/islands/surface/<id>.md destes IDs, classes novas Smp específicas de cada ID, ferramentas e recursos novos prefixados pelo ID. Devolver alterações compartilhadas como tools/<id>.patch contra a base. Principal resolve conflitos, prepara imagens e faz todo QA. Sem cliente, saves, galeria ou subagentes.

Abrir ficha com identidade, peças, vistas e prova final. Consultar no checkout principal as fichas atuais, MASTER_PLAN §§9.1 e 20, caderno, pedido, referências da ficha, QA_SALMOURA, QA_ESTRUTURAS, Pequeninos e Campos de Trevo. Seguir a ordem de fontes do autor por peça. Preservar natureza e resultados aprovados. Templates isolados e pools jigsaw conectados nos novos encaixes compatíveis. Sem migração geral ou extras. Entregar cada ilha inteira assim que pronta, sem esperar as demais. Meta 10 novas completas/h por conta. Informar por ID fontes e descartes, dimensões, acessos, prova da implantação e segredos, arquivos, commit e --mudanca concreta. Mínimo git diff --check, validação dos dados e gradlew.bat compileJava com o patch aplicado localmente. Separar construção entregue, conferida no mundo e aprovada. As duas últimas cabem à principal. Comunicar bloqueios e seguir os demais IDs.

### S11-1912-05B · 04/05 em revisão. Suspender 05A agora. Não editar nem retestar Pequeninos, Coliseu, Roseirais, Real Dominada ou Palhaços. Preservar todo trabalho local e informar qualquer alteração já iniciada. Nova lista exclusiva substituirá 05A na mesma caixa.

### S11-1912-05C · VIGENTE. Substitui 05A e 05B. Pequeninos e Coliseu concluídos pelo autor, fora da fila e do QA. Na mesma base 390d05e, worktree e branch codex/ilha-05, executar em paralelo na ordem abaixo. Exclusividade integral, inclusive nas duas transferências da 03.

1. bioma_rose_fields — encaixe. Conferir evidência existente de rosas em grupos, polinizadores e colheita acessível. Se já cumpre, devolver prova e encerrar, sem criar vila, atividade extra ou retrabalho.
2. ilha_do_cassino — destino. ik5b46rx só gerou picnic. Corrigir encaixe de bard [798,292] e bandstand [841,286]. Garantir acesso ao salão e cinco alvos.
3. ilha_pirata — destino. ik5b46rx rejeitou fishing [2208,235]. Garantir modelo completo, desembarque, passarela e acesso à carga.
4. ilha_real_dominada — destino. Falta desembarque construído e ligação aos postos. Preservar a corte e as provas já válidas.
5. ilha_dos_palhacos — destino. Substituir cópia roxa do Circo por entrada própria entre rochas, esfera negra e pista da foto 1726.

Permitidas fichas apenas desses cinco IDs, classes específicas, novos recursos e ferramentas prefixados pelo ID e tools/<id>.patch para mudanças em arquivos compartilhados. Consultar escopos na principal, referências das fichas, imagens e QA_SALMOURA_1912. Para as falhas, evidence/*-clearings.txt e gradle.log em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx. Entregar commit, fontes, encaixes, medidas, acesso e mudança por ID. Validar git diff --check, dados e compileJava com patches. Sem QA em jogo. Confirmar 05C. Meta dez novas completas por hora sem contar revisões.

### S11-1912-05D · ilha_dos_palhacos · Duas imagens do autor liberam a pista. Conta 05, base 3ed0493, manter arquivos de 05C e SmpClown*.java e tools/ilha_dos_palhacos.*. Compartilhados por patch. Abrir C:/Projetos/Mod/PiratesWorldGen/docs/smp/references/autor-1912/palhacos/fachada.png e arena.png no mesmo diretório. Seguir a planta da fachada (75 de frente, 32 de altura e 78 de profundidade). Lona vermelha e branca encaixada entre rochas, rosto na entrada, esfera negra suspensa. Arena circular com arquibancadas, bastidores e percurso hostil entre alvos, rampas, espinhos, aro de fogo e canhão até a boca oposta. Preservar encostas. Sem reutilizar Circo. Entregar commit, medidas, evidência de percurso e compileJava. QA pela principal.

## Devolutivas · conta trabalhadora

- 21/12/2026 · CI-2112-05 · ilha-05 · Ordem lida e assumida. Base d5f7801, branch codex/ilha-05-ceu-inferno, worktree C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta10/codex/worktrees/ilha-05-ceu-inferno/PiratesWorldGen. Pesquisa dos quatro anéis sob escopo exclusivo. Referências oficiais pendentes; QA em jogo pela principal.

Registre data, ordem, IDs, branch, commit, alterações por ilha para
`--mudanca`, fontes, evidência, compilação, bloqueios e verificações de QA.

- 19/12/2026 · Preparação · ilha-05 · Conta10 · sessão 01a290ce-b9dd-75e1-9171-b7ff91cf9e8d. Base `dd08e3af1d0ed4f6b8b042cd17e56fc0f4a58519`, branch `codex/ilha-05`, worktree `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta10/codex/worktrees/ilha-05/PiratesWorldGen`. Pronta para receber a primeira ordem com IDs, prioridades e arquivos permitidos. Nenhuma ilha alterada.

- 19/12/2026 · S11-1912-05A · Ordem recebida. Iniciado o lote de Rose Fields, Coliseu, Pequeninos, Real Dominada e Palhaços na branch codex/ilha-05.

- 19/12/2026 · S11-1912-05A · Base 390d05e aplicada por fast-forward. Dois JARs locais de compilação presentes. Perfis dos cinco IDs consultados, com 207 perfis, 110 notas, 18 fotos e 323 itens do Structure Pack conferidos pelo inventário. Primeira alteração na ficha bioma_rose_fields: percurso de colheita, critério para observar polinizadores e distinção entre peças históricas e modelos CTOV da base. Coliseu preserva o registro de volta de 478 ticks; lacuna observada no parapeito. Pequeninos preserva as seis passagens e as trocas na cozinha; copa e ancoragem em revisão. Nenhuma entrega jogável neste ponto.

- 19/12 · S11-1912-05C · Recebida. Vigentes Roseirais, Cassino, Pirata, Real Dominada e Palhaços. A única edição de 05A foi documental nos Roseirais. O compileJava da base abortou por falta de espaço em C: ao gravar o cache do Gradle. Em recuperação enquanto seguem as análises dos cinco IDs.

- 19/12 · S11-1912-05C · bioma_rose_fields · Evidência existente entregue no commit 3969d4d, ficha surface/bioma_rose_fields.md. i7fgten2, seed 2235: foto de chão com grupos de rosas separados por relva acessível. A amostra noturna registrou 152 roseiras azuis, 203 rosas Osiria, 120 rosas e dez abelhas em superfície aberta. A coleta em si não foi registrada. Cinco rose_dyer, quatro rose_bed e cinco recipientes com saque. Fontes e arquivos vinculados na ficha. Git diff --check passou. Mudança documental, sem --mudanca ou repetição de QA.

- 19/12 · S11-1912-05C · ilha_dos_palhacos · Bloqueio de referência encaminhado. O único circo do Structure Pack tem 75 × 32 × 78 e é a peça vetada de Circo. As buscas em mods, acervos e nos quatro sites ficaram sem candidato que reúna entrada rochosa, esfera negra e pista utilizável. Solicito à principal uma imagem específica enviada pelo autor com fachada e interior ou duas vistas da mesma peça. Escala de triagem do corpo 75 × 32 × 78, esfera a dimensionar pela imagem. Busca e descartes na ficha. Sem entrega para QA neste ponto.

- 19/12 · S11-1912-05C · ilha_do_cassino · Entrega para QA no commit ceed755, tools/ilha_do_cassino.patch e ficha. Modelos CTOV bard 7 × 6 × 7 e bandstand 7 × 9 × 7. A reserva mede as colunas efetivas e a implantação aceita copa somente fora dos blocos da construção. Cinco blocos de alvo espaçados em três blocos, sequência mantém compatibilidade com a formação antiga. Aplicar o patch. Git diff --check e compileJava passaram. --mudanca "ilha_do_cassino=busca de encaixe por colunas efetivas para bardo e coreto e cinco alvos físicos no salão". Conferir clareiras 3/3, entrada sul, barril e sequência no jogo.

- 19/12 · S11-1912-05C · ilha_pirata · Entrega para QA no commit 8a2872e, tools/ilha_pirata.patch e ficha. Modelo CTOV fishing 9 × 9 × 9, 158 blocos, com busca por colunas reais e suporte em areia local. Preservados navio 21 × 22 × 13, cais, passarela e baú ao lado do púlpito na base. Aplicar depois do patch Cassino. Git diff --check e compileJava conjunto passaram. --mudanca "ilha_pirata=busca de encaixe da casa de pesca por colunas efetivas, com suporte em areia natural". Verificar postos 3/3, travessia do cais e abertura da carga.

- 19/12 · S11-1912-05C · ilha_real_dominada · Entrega para QA no commit 3ed0493, classe SmpRealDominadaLanding.java, tools/ilha_real_dominada.patch e ficha. Cais de vila CTOV 3.6.4, 5 × 2 × 5 na fonte, 25 células de piso e quatro estacas, extraídos em memória da biblioteca privada. Busca por trecho raso, ligação sobre o relevo até a corte e ramais que tentam chegar à soleira efetivamente colocada de cada posto. A frota e a corte permanecem. Patch inclui a cópia do acervo CTOV no cliente descartável. Git diff --check, validação de NBT/JSON, sintaxe do executor, aplicação/reversão e compileJava conjunto passaram. Aplicar os patches Cassino → Pirata → Real Dominada. --mudanca "ilha_real_dominada=cais CTOV na praia e ligações de pedra entre desembarque, corte e soleiras dos postos". Verificar o apoio e a travessia do cais, a continuidade dos três ramais em presença da vegetação e o acesso aos serviços. Nenhuma nova ilha aprovada pela trabalhadora. Restante da ordem: Palhaços ainda aguarda a imagem específica solicitada.

- 19/12 · S11-1912-05D · Recebida. Base 3ed0493 conferida, referências de fachada e arena localizadas. Palhaços em construção. Mantidas a evidência dos Roseirais e as entregas de Cassino, Pirata e Real Dominada enquanto a principal prepara o QA.

- 19/12 · S11-1912-05D · ilha_dos_palhacos · Construção entregue para QA no commit d0627e3 da codex/ilha-05. Modelo próprio feito das duas imagens do autor em autor-1912/palhacos e do caderno 1726. 75 × 32 × 78, 20.111 células ocupadas, entrada com rosto e esfera suspensa, lona vermelha e branca, arquibancadas, bastidores, alvos, rampa, espinhos, aro com fogueiras, canhão cenográfico, saída pela boca oposta. Busca de prateleira costeira nas quatro orientações sem a antiga terraplenagem de Palhaços. Pista em sete marcas com tempo pessoal, balcão e baú de bastidores. Entrega: SmpClownModel/Placement/Run.java, recurso ilha_dos_palhacos_pista.bin.gz, ficha e tools/ilha_dos_palhacos.py e .patch. Aplicar o .patch, validado após Cassino → Pirata → Real Dominada. Verificador estático confirmou recurso reproduzível, 4.820 posições caminháveis no modelo e 121 passos entre as sete marcas, com acesso ao balcão e ao baú. Git diff --check, compileJava e processResources passaram em 1m21s com os quatro patches aplicados. --mudanca "ilha_dos_palhacos=pista própria de 75 × 32 × 78 com fachada entre encostas, esfera suspensa, arena com sete marcas, bastidores e duas bocas, implantada por encaixe costeiro natural". Verificar em mundo descartável a existência de um encaixe por seed, apoios e vegetação nos flancos, as oito vistas do modelo real, percurso em sobrevivência e balcão. O grafo estático não substitui prova de encaixe no jogo ou aceite visual. Roseirais preservados com as provas i7fgten2.

- 19/12 · Revisão da 05C solicitada pelo autor. f8g6gtfz, 2235: bardo do Cassino e tenda da Pirata rejeitados. Coreto e casa de pesca registrados como gerados. Real Dominada rejeitou o posto do pastor e o plano não encontrou ramais para os três postos. Corrigindo apenas esses encaixes e ligações, mantendo a entrega de Palhaços integrada para a próxima rodada e a prova dos Roseirais.

- 19/12 · Revisão após f8g6gtfz, seed 2235 · Cassino ae1328c, Pirata 88934f7, Real Dominada 1ace5f4. Os três arquivos tools/<id>.patch nesses commits são complementos e devem ser aplicados na sequência Cassino → Pirata → Real Dominada sobre a integração da 05C e da 05D. A classe SmpRealDominadaLanding.java atualizada acompanha 1ace5f4. Para reconstruir da base, usar os quatro patches originais de d0627e3 e aplicar os três complementos depois. Verificação da pilha e reversão, git diff --check, inventário das três peças por ilha e compileJava em 21 s passaram. --mudanca "ilha_do_cassino=bardo implantado antes da decoração vegetal com apoio em solo rochoso natural"; --mudanca "ilha_pirata=tenda implantada antes da decoração vegetal com checagem das colunas ocupadas e apoio em areia natural"; --mudanca "ilha_real_dominada=postos selecionados por acesso às bordas da corte, ramais ligados ao desembarque e posto do pastor implantado antes da decoração vegetal". Revalidar somente as implantações e os acessos afetados. Palhaços integrado para próxima rodada na principal, sem teste visual registrado. Roseirais reaproveita i7fgten2.

- 19/12 · Complementos visuais do retorno f8g6gtfz, seed 2235. Cassino 55378a5: vegetação nativa depois do núcleo construído e rota que segue o relevo do salão até uma margem navegável. Pirata 10a816c: substituição da bacia decorativa retangular por calha limitada e píeres assimétricos com estacas, margem e vegetação preservadas entre peças. Aplicar os dois tools/<id>.patch incrementais nessa ordem sobre a revisão 1ace5f4, preservando os patches anteriores nas revisões d0627e3 e 1ace5f4. Os commits incluem classes e fichas. compileJava conjunto em 24 s e aplicação/reversão da pilha passaram. Quando estes complementos forem integrados, --mudanca "ilha_do_cassino=bardo implantado antes da decoração vegetal, vegetação nativa entre as peças e rota do salão até margem navegável" e --mudanca "ilha_pirata=tenda com encaixe natural antes da vegetação e porto com calha limitada, píeres assimétricos e margens nativas". Real Dominada 1ace5f4 já responde ao retorno sobre pastor e ligações. A rodada bx3dsuaf lista Palhaços e as três correções anteriores, mas ainda não havia resultado em jogo nesta consulta. Preservar Roseirais i7fgten2.

- 19/12 · ofn5fnog, seed 2235 · Correções entregues: Cassino e96ddb0, Pirata 6502630, Real Dominada f31db04 e Palhaços 8ef2961. Aplicar os quatro tools/<id>.patch incrementais nessa ordem sobre a integração de 10a816c (inclui 55378a5). O primeiro patch contém as duas classes de proteção no ProtoChunk e a configuração do mixin, que os outros reutilizam. Preservar as revisões anteriores pelos hashes. compileJava, processResources, assinatura de ProtoChunk#setBlockState, aplicação/reversão da pilha e git diff --check verificados. Palhaços 20.341 células, 121 passos no modelo. --mudanca "ilha_do_cassino=proteção pontual do bardo contra árvores e rochas na geração"; "ilha_pirata=casa de pesca antes da vegetação e proteção dos blocos e passagens cobertas de tenda e pesca"; "ilha_real_dominada=campo de tiro antes da vegetação, pastor protegido, torre sem neve importada e balizamento do cais com bordas irregulares no caminho"; "ilha_dos_palhacos=seleção de margem com visada pelo mar, máscara oposta reforçada e arquibancadas iluminadas". Se a próxima rodada incluir as primeiras alterações de paisagem de Cassino e Pirata, usar a descrição acumulada dos complementos anteriores junto destas mudanças. Validar no jogo a inicialização do mixin, os blocos salvos nos postos, a costa e os acessos. Para o casario Pirata, comparar a versão da enseada 10a816c ainda sem foto antes de novo deslocamento de casas. Roseirais preserva i7fgten2.

- 20/12 · x0_7xp0f, seed 2235, integração e2e5adf. Oito vistas de Palhaços salvas. Pista e balcão legíveis, máscara iluminada. Em qa-20261220-001108-ilha_dos_palhacos-mar.png, a encosta e a mata ainda encobrem a fachada e parte da esfera. Revisão entregue no commit 32a1372, SmpClownPlacement.java e ficha. Aplicar por cherry-pick do commit na base já integrada; nenhum novo patch compartilhado. Busca de costa com amostragem lateral mais fina, água contínua à frente e penalização por obstrução prevista da parte baixa e das laterais da fachada. Preservados modelo, floresta e rota. compileJava passou em 26 s com a pilha aplicada, worktree limpa. --mudanca "ilha_dos_palhacos=seleção de implantação prioriza visadas costeiras com água aberta e menor encosta arborizada diante da fachada". Verificar a abertura real do convés, a esfera e o acesso a pé no novo encaixe; altura prevista de copa é aproximada. Cassino, Pirata e Real Dominada participam de x0_7xp0f, mas o log ainda não tinha capturas ou verificações salvas desses IDs nesta consulta. Roseirais mantém prova i7fgten2 sem reteste.

- 20/12 · x0_7xp0f · ilha_do_cassino · c935aeb entregue. Na base e2e5adf, a seleção registrou ausência de caminho de desembarque às 00h34. Piquenique, bardo e coreto tiveram implantação registrada depois. Revisão amplia a busca por praias rasas com continuidade até água navegável e considera setores distintos em uma única busca por rota. Classe SmpCasinoShore.java e ficha, sem novo patch compartilhado. compileJava passou em 17s com a pilha aplicada, worktree limpa. --mudanca "ilha_do_cassino=busca de desembarque por setores da costa com passagem pela praia rasa até água navegável". Confirmar a ligação real do barco ao salão sem reimpor clareira. Palhaços 32a1372 segue fora de x0_7xp0f, que usa e2e5adf. Roseirais conserva i7fgten2, sem reteste.

- 20/12 · Fechamento x0_7xp0f, e2e5adf, seed 2235. BUILD SUCCESSFUL em 38m54s. Os três postos de Cassino e Pirata conferidos no salvo. Real Dominada preservou três postos, corte, frota e guarnição; o verificador contou apenas uma das duas linhas do campo de tiro livre. Correção a6f8418 entregue: tools/ilha_real_dominada.patch incremental sobre a proteção de f31db04 já integrada. Confere as dez posições de ar das duas linhas antes de aceitar o encaixe e protege somente essas posições após a colocação. compileJava em 35s, diff --check e reversão passaram. --mudanca "ilha_real_dominada=encaixe e proteção pontual das duas linhas livres do campo de tiro". Conferir as duas linhas no salvo. O encaixe de Palhaços 32a1372 e o desembarque do Cassino c935aeb não entraram em x0_7xp0f e seguem à espera de integração/QA. Roseirais mantém i7fgten2, sem reteste.

- 20/12 · Complementos do retorno visual de x0_7xp0f entregues. Palhaços 72af167: máscara em relevo maior e iluminada na saída, grade baixa com aberturas e reforço das correntes/arco e dos estandartes. Modelo reproduzível com 20.808 células. Sete pontos e 121 passos no grafo. Cassino 6872f26: salão existente em arco costeiro, fundação mais compacta, luz quente na frente e coreto procurado ao lado do salão. Real Dominada d3e22ee: desvio dos ramais seguindo a cota, postes e pendões no cais existente, velas escuras com faixa vermelha e verificador alinhado à cor. A estrutura do cais segue 5 × 5. Os patches Cassino e Real Dominada são incrementais e vêm depois de 32a1372, c935aeb e da aplicação do patch a6f8418. Nenhum dos três commits anteriores aparece em rodada posterior à x0_7xp0f. compileJava e processResources em 1m10s, recurso Palhaços reproduzível, aplicação/reversão da pilha, JSON e sintaxe do verificador conferidos. --mudanca "ilha_dos_palhacos=encaixe costeiro de visada aberta, máscara monumental iluminada, grade da pista e correntes e estandartes reforçados"; "ilha_do_cassino=desembarque por setores da costa, salão voltado à enseada com luz quente e coreto próximo"; "ilha_real_dominada=duas linhas de tiro protegidas, ramais curvos, cais com pendões e velas escuras". Conferir visibilidade e travessias no mundo. O comando smp_island.py no checkout compartilhado falhou na validação da linha 654 do Reino Central; cotejei diretamente as fichas e as capturas e atualizei o catálogo, 323 prévias sem alterações. Roseirais mantém i7fgten2 sem reteste.


- 20/12 · FLASH-2012-05 · ilha_real_dominada entregue em 0c23849 para integração e QA. Branch codex/ilha-05 sobre d3e22ee. Arquivos SmpRealDominadaLanding.java, tools/ilha_real_dominada.patch, tools/ilha_real_dominada.py e ficha. Patch cumulativo sobre e0e8422, recortado para os compartilhados. Importar na biblioteca privada de Salmoura com `python tools/ilha_real_dominada.py <run/mods> <salmoura-origem.nbt> <salmoura-destino.nbt>` ao preparar a instância de QA. Fontes em dois ângulos no catálogo: MVS 1.21.0 small_pillager_tower, small_horse_campsite e statue_ruins, Dungeons and Taverns remnant/ruin_smith. Importação confirmou 1.085, 39, 127 e 709 blocos, respectivamente. compileJava processResources, JSON e git diff --check passaram na fonte de e0e8422 com o patch. `--mudanca "ilha_real_dominada=quatro postos únicos em clareiras naturais da floresta negra com proteção de vegetação e sem intervenção na corte"`. Confirmar presença única, apoio, acessos e árvores fora dos interiores dos quatro postos. Reaproveitar as provas da corte, das duas linhas de tiro e dos Roseirais (i7fgten2).

- 20/12 · FLASH-2012-05 · ilha_dos_palhacos entregue em 50d28a8 para integração e QA. Arquivos SmpClownPlacement.java, tools/ilha_dos_palhacos.patch (incremental sobre e0e8422), tools/ilha_dos_palhacos_descobertas.py e ficha. MVS instalado forneceu a bilheteria, a figura mascarada, o lampião cenográfico e o cogumelo de feira, revistos nos dois ângulos. Acrescentar à cópia privada com `python tools/ilha_dos_palhacos_descobertas.py <run/mods> <salmoura-origem.nbt> <salmoura-destino.nbt>`; pode entrar antes ou depois da biblioteca da Dominada. compileJava processResources com os patches, importação, reprodução do modelo de 20.808 blocos/121 passos e git diff --check passaram. `--mudanca "ilha_dos_palhacos=proteção do piso à lona da arena e quatro descobertas em clareiras nas encostas"`. Confirmar as quatro ocorrências únicas e acessíveis e inspecionar fachada e interior quanto a árvores. Pista e provas anteriores preservadas.

- 20/12 · FLASH-2012-05 · ilha_do_cassino entregue em ef494e2 para integração e QA. Arquivos SmpCasinoShore.java, tools/ilha_do_cassino.patch, tools/ilha_do_cassino.py e ficha. Este patch substitui o de 6872f26 e aplica sobre e0e8422 após o patch cumulativo da Real Dominada, pois ambos tocam os mesmos seletores. A taverna de ItsTopHatEdits do Structure Pack, 33 × 26 × 42 e 5.772 células, ganhou cobre, luz âmbar e mesas na varanda. Cinco descobertas de MVS por seed (banca, fonte, jardim, poço e refúgio), mais coreto nas proximidades e pequena passarela no fim da rota de desembarque. Acrescentar modelos à cópia privada com `python tools/ilha_do_cassino.py <run/mods> <Structure Pack> <salmoura-origem.nbt> <salmoura-destino.nbt>`. compileJava processResources, JSON, importação e git diff --check passaram. `--mudanca "ilha_do_cassino=salão costeiro em escala cheia com varanda e cinco alvos, passarela navegável e cinco descobertas protegidas"`. Confirmar legibilidade da enseada no mar e à noite, abertura da passarela e acesso desde o barco, coreto e cinco alvos, interior e completude dos novos postos. Roseirais sem reteste.

- 20/12 · FLASH-2012-05 · complemento de ilha_do_cassino em 489597e. Rodar o importador dessa revisão junto de ef494e2. Barril de troca preservado em coordenada de mercado, sem alteração do perfil da atividade. O modelo privado agora tem 5.773 células. Verificado no NBT do modelo antes do QA.

- 20/12 · FLASH-2012-05 · ilha_pirata entregue em b8912bc para integração e QA. Arquivos SmpPirateCove.java, tools/ilha_pirata.patch, tools/ilha_pirata.py e ficha. Patch após Real Dominada, Palhaços e Cassino. Sete modelos de madeira de Towns and Towers e Dungeons and Taverns foram revistos nos dois ângulos e implantados em lotes de encosta. A taverna ganhou barril e luz. Cinco descobertas em Dungeons and Taverns, Towns and Towers e MVS instalados (facho de Fisherman's Haven, torre de vigia, depósito, fogueira e bote). Tenda ganha reserva na entrada rotacionada. Navio, carga e passarela mantidos. Acrescentar peças ao catálogo privado com `python tools/ilha_pirata.py <run/mods> <salmoura-origem.nbt> <salmoura-destino.nbt>`. compileJava processResources, importação, JSON e git diff --check passaram. `--mudanca "ilha_pirata=sete lotes em madeira escalonados e ligados ao cais, cinco descobertas e entrada da tenda protegida"`. Confirmar nas vistas a encosta de madeira e a rota a pé, as doze ocorrências novas, interiores, entrada da tenda e vegetação preservada entre lotes.

- 20/12 · FLASH-2012-05 · quatro entregas disponíveis na worktree codex/ilha-05. Revisão de integração e0e8422. Sequência de patches validada com git apply --check desde essa revisão: Real Dominada → Palhaços → Cassino → Pirata. Cherry-pick dos cinco commits Flash, aplicação dos quatro patches daí e importadores sobre a biblioteca privada de cada instância de QA. compileJava processResources passaram em conjunto. QA visual, integridade no salvo e aceite cabem à principal. Roseirais transferidos para ilha-06 com i7fgten2 preservada, sem obra ou reteste.

- 20/12 · FLASH-SUP-2012-05 Onda 1 (Larimar) entregue em 61fc7cd, branch `codex/ilha-05-superficie`, base 153a9da6cbc8e12ec2d1e20d5cabcdbbe9a9499f. Worktree vinculada ao chat em C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta10/codex/worktrees/ilha-05-superficie/PiratesWorldGen. Dois arquivos autorizados, `outer_seas/ilha_05.json` e `tools/outer_ilha_05.py`. Biblioteca privada `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_05.nbt`, 35 modelos e zero estados de blocos externos à lista vanilla 1.21.1. As prévias em dois ângulos estão em `F:/p05-sup/preview`. JSON, geração NBT, git diff --check e compileJava processResources passaram (build em cópia de fontes da base no F: por falta de espaço no C:). Sem cliente pela trabalhadora. As cinco referências novas da principal ainda não apareciam em conceitos no preparo; usei as fichas da operação, plano mestre e prévias 3D das peças. Pedimos anexar os conceitos para a comparação visual. Em QA conferir seleção de todos os modelos, apoios, travessias e ausência de vegetação no interior.
  - `--mudanca "cemiterio_das_baleias=esqueleto de 117 blocos na costa com mandíbula e nave de costelas, quatro fósseis dispersos e gruta óssea submersa"`. Hybrid Aquatic, Alex’s Caves, BWG e Sunken Spires forneceram as descobertas. A anatomia monumental foi construída porque as peças inteiras disponíveis de Hybrid eram de até 32 blocos e as baleias aéreas não eram ossadas.
  - `--mudanca "ilha_das_agulhas_magneticas=três agulhas inclinadas de basalto com marco de bússola, mecanismos enterrados e casco encalhado"`. Estruturas de Alex’s Caves e casco do catálogo carregado. As ruínas magnéticas eram adequadas como descobertas, sem a silhueta necessária ao maciço principal. Conferir a abordagem e acesso à magnetita.
  - `--mudanca "observatorio_boreal=observatório de cúpula de cobre no cume, cais e cinco pontos de navegação e abrigo"`. Observatório, torre e abrigo do Create LTaB, tenda de Dungeons and Taverns e bote de Towns and Towers. Conferir visada do cume, entrada, interior e ligação pedestre ao cais.
  - `--mudanca "ilha_da_geleira_partida=navio de 47 blocos encalhado entre gelo azul irregular em terreno partido, com cinco descobertas da expedição"`. Galeão Supplementaries conservado em escala inteira, com placas de gelo junto ao casco. O quebragelo menor de Iron’s Spellbooks entrou como descoberta, com MVS, Dungeons and Taverns e serac da U Sea. Conferir casco, acesso e leitura do cânion.
  - `--mudanca "porto_dos_quebra_gelos=doca seca de 63 blocos com três pórticos, quebragelo, núcleo de quatro serviços e quatro descobertas costeiras"`. Casco completo de Dungeons and Taverns, forja Towns and Towers, serraria e refeitório de Dungeons and Taverns, armazém Seadwellers repaletado e posto do Create LTaB. A doca foi construída para abrir o canal sob os pórticos. Conferir desembarque, navegabilidade, forja, armazém e circulação nas duas margens.

- 20/12 · FLASH-SUP-2012-05 Onda 2 entregue em cfbf13c na `codex/ilha-05-superficie` (11/19 com a primeira onda). Perfil e gerador exclusivos. A biblioteca cumulativa `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_05.nbt` passou com 72 modelos, zero estados desconhecidos e prévias 3D em `F:/p05-sup/preview`. JSON, git diff --check e compileJava processResources passaram. Ordem de integração 61fc7cd → cfbf13c. Conceitos ainda ausentes no checkout na montagem destas seis. Base visual nas fichas da operação, plano mestre e modelos revistos no catálogo.
  - `--mudanca "ilha_do_vulcao=templo na encosta da caldeira com portal ativo e cinco baluartes terminais"`. Templo, ponte, guarita, cofre e torres do Dungeons and Taverns. Preservar vulcão nativo e conferir chegada, moldura do portal, dimensão de saída, entradas e suporte.
  - `--mudanca "ilha_queimada=torre desabada com ferraria, cisterna, tronco queimado, ruínas e travessia de cinzas"`. Muralha quebrada do Iron’s Spellbooks, madeira morta do MVS e ruínas do Dungeons and Taverns, com paleta de madeira carbonizada. Conferir passagens livres e relevo entre as peças.
  - `--mudanca "ilha_de_fogo=torre do piromante e cinco encontros de forja, braseiro, arca, posto de vigia e abrigo"`. Torre Iron’s Spellbooks, forja Dungeons Arise e baluartes Dungeons and Taverns. Conferir cômodos, acesso aos braseiros e os blazes do bioma já previstos na ficha.
  - `--mudanca "ilha_do_lixao=aterro com quatro montes metálicos separados por corredores e guindaste central, mais cinco locais de salvamento"`. Restos industriais Alex’s Caves, barraco, casco recolhido e vagão Dungeons and Taverns. Conferir relevo entre pilhas, recipientes, acesso e leitura da sucata no desembarque.
  - `--mudanca "ilha_do_laboratorio=duas cúpulas de vidro conectadas na enseada com bancada, doca e seis descobertas científicas no entorno"`. Bunker Cataclysm, estufa Seadwellers, peças de Iron’s Spellbooks, Alex’s Caves e Create LTaB. Conferir interior das duas cúpulas, acesso, bunker e encontro das peças com a encosta.
  - `--mudanca "ilha_do_ouro=pedreira com veios auríferos visíveis e cinco locais de apoio à extração"`. Mina e acampamento do MVS, acessos de Scorched Mines e forja de Dungeons and Taverns. Conferir desnível, andaimes, acesso e singularidade dos cinco pontos.

- 20/12 · FLASH-SUP-2012-05 Onda 3 entregue em 9ce0df4, branch `codex/ilha-05-superficie`. 15/19 entregues nas três primeiras ondas. JSON e gerador exclusivos. NBT cumulativo com 103 modelos, zero blocos desconhecidos, prévias em `F:/p05-sup/preview`; compileJava processResources e git diff --check passaram. As referências de conceito ainda não estavam disponíveis; comparação visual em jogo pendente.
  - `--mudanca "cidade_de_ouro=pirâmide de 73 blocos, cinco construções de serviços e cinco descobertas douradas em torno da cidadela"`. Pirâmide `aztec-pyramid.nbt` do Structure Pack (uso privado), com núcleo Towns and Towers, acessos Dungeons and Taverns e mirante Iron’s Spellbooks. Descartados o templo em pagode do Dungeons Arise e a pirâmide parcialmente subterrânea do Dungeons and Taverns. Conferir a vista de aproximação, escadas e acessos, cinco serviços e povoamento.
  - `--mudanca "ilha_da_mao=contorno natural da mão com santuário de prismarina e cinco marcos entre a palma e os dedos"`. Sunken Spires e santuários Dungeons and Taverns. A ponte de mãos pronta representava duas estátuas menores com ponte e foi descartada. Conferir silhueta inteira de mar e do alto, santuário, pousos dos dedos e encaixes.
  - `--mudanca "refinaria_perdida=três tanques cilíndricos de metal com ligações em cobre, cais e cinco descobertas de manutenção"`. Estação Cataclysm, peças de Foundry, Create LTaB, Alex’s Caves e Dungeons and Taverns. Tanques construídos pela falta de conjunto pronto que tenha a silhueta da ficha. Conferir suportes, acesso ao cais, circulação entre tanques e integridade dos postos.
  - `--mudanca "ilha_radioativa=duas torres de resfriamento fissuradas e salão de controle com cinco pontos de quarentena"`. Salão Cataclysm, equipamentos Alex’s Caves e ruína Iron’s Spellbooks. Torres próprias com poças cenográficas de vidro. Conferir silhueta, entrada das torres, controle, vegetação e encontros da ficha.

- 20/12 · FLASH-SUP-2012-05 Onda 4 entregue em 38997b3. **19/19 ilhas atribuídas entregues para integração e QA da principal.** A conta ilha-05 fica disponível para as transferências que a principal liberar. Branch `codex/ilha-05-superficie` com base `153a9da6`. Ordem dos quatro commits `61fc7cd → cfbf13c → 9ce0df4 → 38997b3`. Só `outer_seas/ilha_05.json` e `tools/outer_ilha_05.py`. Biblioteca cumulativa `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_05.nbt`, SHA-256 `10d47cfc7e44f26b73f1e690f3ed460e471a21505fd8ce931e74368c8f51ccc8`. Conferidos os 19 IDs na ordem da caixa, correspondência dos 128 modelos ao JSON, índices e paletas vanilla 1.21.1. Geração, JSON, compileJava processResources e git diff --check passaram. Prévias em dois ângulos em `F:/p05-sup/preview`. O conceito da principal seguia ausente para estas ilhas. Comparação com referências e confirmação no salvo ficam pendentes. As provas anteriores de Salmoura, incluindo Roseirais i7fgten2, seguem preservadas sem reteste.
  - `--mudanca "ilha_do_mar_infinito=seis casas espelhadas em anel de passarelas, marco de vidro central e cinco descobertas marítimas"`. Conjunto próprio para o anel deliberadamente repetido da ficha. Descobertas instaladas de Sunken Spires e casco da variante vanilla do pacote. Conferir embarque, saídas, casas acessíveis e localização a partir do anel.
  - `--mudanca "ilha_das_cinzas_verdes=bosque de troncos petrificados com poças cenográficas verdes e cinco ruínas industriais"`. Equipamentos de Alex’s Caves e Create LTaB. Esqueleto rochoso próprio. Conferir mancha de cinzas, terreno e caminhos entre os monólitos.
  - `--mudanca "ilha_do_hospital_abandonado=quatro alas quebradas com enfermarias, corredor, recepção e píer de quarentena"`. Complexo próprio em tijolo e concreto. Almoxarifado, guarita, capela, ruína e carroça de Dungeons and Taverns, além da doca estreita. A caixa subterrânea de Iron’s Spellbooks foi descartada por ficar fechada ao ar livre. Conferir os acessos de cada ala e o trajeto da doca à recepção.
  - `--mudanca "far_islands=paredões estriados com saliências suspensas e cinco ruínas distribuídas no arquipélago"`. Corpos de rocha próprios, torre e ruínas de Sunken Spires, ruína Dungeons and Taverns e rochedo MVS. Conferir vista de mar, fragmentos em alturas diferentes e integridade das ilhotas.
  - Observatório Boreal, complemento à primeira entrega: o veleiro costeiro usa `small_ship_4` de Towns and Towers (7 × 22 × 19) para manter a silhueta distinta do bote da Ilha Pirata. Usar a biblioteca final no primeiro QA do Observatório.

- 21/12/2026 · CI-2112-05 · Solicitação à principal: em SmpSkyHell.hellNear, reservar uma parada por anel externo em terra de margem. A exclusão atual barra centros a menos de 131 blocos do eixo e o JSON só distribui pela grade de 256, sem vínculo com o rio. Procurar por seed acima da margem do canal livre, girar a entrada para o rio, conferir terreno sob a área inteira e separar das peças comuns e do píer do Vulcão. Sugestão de função por anel: cais piglin, posto de forja, embarcadouro de almas e vigia do abismo. Sem travessia física sobre os 112 blocos livres, sem alterar Núcleo ou fórmulas da travessia. Peço o contrato de dados ou confirmação dos IDs dos modelos para preparar a entrega conjunta.

- 21/12/2026 · CI-2112-05 · Pesquisa inicial dos IDs luxuria, flegetonte, cemiterio e limbo no commit 0ab6a30 (codex/ilha-05-ceu-inferno, base d5f7801). Quatro fichas em docs/smp/islands/inferno/ com origens, dimensões, descartes e critérios de chegada, interiores e descobertas. Pranchas 3D locais em build/ilha-05-inferno-*.jpg nessa worktree. Fontes: Dungeons and Taverns 4.4.4, Dungeons Arise 2.1.68, Cataclysm 3.33, Luminous Nether 1.3.4, oito acervos auditados e Structure Pack (323 itens). compileJava exit 0 (cache padrão, Sable e Aeroportals copiados pontualmente para a worktree); git diff --check limpo. Pesquisa e fichas prontas; ainda sem JSON/NBT, mudança em jogo ou solicitação de QA.
- 21/12/2026 · CI-2112-05 · Para concluir a seleção conforme referência, peço envio das vistas dos quatro anéis e, em especial, do ossuário/cripta de Cemitério (~20–32 de largura, entrada e câmara transitáveis) e do crânio explorável de Limbo (~30–50, relação com ponte e abismo do caderno 1656). Aguardando também decisão da principal sobre o contrato para as quatro paradas de margem. Provas de Roseirais i7fgten2 preservadas.

### 21/12 · CI-2112-05B · Quatro perfis do Inferno entregues para QA · ilha-05

- Base da principal `237b1d9` incorporada em `060ae5c`. Entrega `2cd33c6` na branch `codex/ilha-05-ceu-inferno`. Inclui `src/main/resources/data/tpirateswg/sky_hell/ilha_05.json` (somente `hell`), `tools/sky_hell_ilha_05.py` e quatro fichas em `docs/smp/islands/inferno/`.
- NBT privado pronto em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta10/codex/worktrees/ilha-05-ceu-inferno/PiratesWorldGen/run/config/tpirateswg/smp-structures/sky_hell_ilha_05.nbt` (182.559 bytes). Copiar para `config/tpirateswg/smp-structures/` do cliente descartável. O script aceita `--game <run com mods>`, `--vanilla <JAR de recursos 1.21.1>`, `--explorify <ZIP auditado de Explorify>` e `--output <destino>`.
- `compileJava processResources` exit 0 no cache Gradle padrão. JSON de recursos empacotado. NBT relido com Python: 24 modelos com geometrias distintas, 6 por anel, nenhum ID duplicado, blocos presentes no registro vanilla 1.21.1 sanitizado e referências JSON verificadas. `git diff --check` passou.
- Fontes: Dungeons and Taverns 4.4.4, Luminous Nether 1.3.4, Dungeons Arise 2.1.68, Cataclysm 3.33, Explorify auditado e Minecraft 1.21.1. As fichas têm os membros dos arquivos, dimensões, fontes descartadas e ligação com as referências `hell_*.jpg`. Pranchas pós-sanitização em `build/ilha-05-entrega-<anel>.jpg` na worktree.
- `--mudanca "hell_luxuria=seleção procedural de mercado escalonado, entreposto, bastião, banco, torre carmesim e morada de fungo; densidade 44%"`
- `--mudanca "hell_flegetonte=seleção procedural de forja, guindaste, torre de fundição, arcos, câmara de lava e fortim; densidade 42%"`
- `--mudanca "hell_cemiterio=seleção procedural de lápides, santuário, arco inativo, mausoléu, costelas fósseis e ruína com baú; densidade 43%"`
- `--mudanca "hell_limbo=seleção procedural de cárceres, torre alta, ponte, galeria, câmara e cache de bastião com chance de detritos ancestrais; densidade 40%"`
- QA da principal: observar peças geradas em cada bioma, apoio e acesso no terreno novo. Em Luxúria verificar o acesso ao mercado e os primeiros recipientes abastecidos. Em Flegetonte percorrer a entrada da fundição e verificar contenção da lava e acesso à câmara. Em Cemitério checar o mausoléu de superfície e o arco inativo. Em Limbo conferir torre, extremidades das passagens e a tabela `minecraft:chests/bastion_treasure` do cache. Só quatro anéis externos afetados. Provas de Roseirais `i7fgten2` preservadas.

### 21/12 · CI-2112-QA2 · Verificação do salvo 6hjnppjo · ilha-05

- Reproduzi o sorteio Java das células de 256 com os pesos de `2cd33c6`, seed 2235, e comparei o NBT da biblioteca com os blocos dos chunks salvos. O cliente de QA contém `sky_hell_ilha_05.nbt` (182.559 bytes). Evidência em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta10/codex/worktrees/ilha-05-ceu-inferno/PiratesWorldGen/build/hell-qa2-saved.txt`. Consulta somente leitura, sem cliente.
- **Limbo**: `limbo_carceres` com origem **(-104547, 82, 8294)**, rotação 1, **283/283** IDs de bloco correspondentes. Fica 72 blocos do centro usado no plano de câmeras. Mirar nessa peça.
- **Flegetonte**: `flegetonte_guindaste` com origem **(-104588, 69, 13945)**, rotação 1, a 284 blocos do centro. **4.962/4.962** blocos correspondem nos chunks em `full` ou `initialize_light`; os outros 1.790 ficam em chunks salvos em `carvers`, anterior à decoração. Para demonstrar a peça inteira, carregar a área ao redor dela e enquadrar após terminar a geração.
- **Luxúria**: candidatos do sorteio **(-104630, 16446)** (`luxuria_banco`) e **(-104597, 16235)** (`luxuria_torre_carmesim`), a 86 e 128 blocos do centro. Não havia chunk central salvo nesses pontos. Também há um entreposto sorteado em **(-105065, 17477)** que está só em `structure_starts`. Gerar os candidatos e validar apoio antes de afirmar presença.
- **Cemitério**: `cemiterio_santuario` sorteado em **(-104628, 10674)** (289 blocos do centro, `structure_starts`) e `cemiterio_lapides` em **(-105088, 11082)** (491 blocos, `biomes`). A gravação anterior à decoração ainda não permite provar a peça. Mirar nos candidatos após gerar e validar apoio.
- Os IDs de câmera nesta rodada são `anel_luxuria`, `anel_flegetonte`, `anel_cemiterio` e `anel_limbo`. Os nomes dos perfis JSON continuam sem o prefixo. A evidência confirma implantação em dois anéis e falta de cobertura concluída nos candidatos dos outros dois. Sem alteração de jogo ou densidade, sem novo `--mudanca`. Roseirais `i7fgten2` reaproveitado.

### 21/12 · CI-2112-QA3 · Ajuste entregue para o QA final · ilha-05

- Commit `2fe49e9` em `codex/ilha-05-ceu-inferno`. Aplicar somente esse commit sobre a integração que já tem `2cd33c6`. Arquivo único: `src/main/resources/data/tpirateswg/sky_hell/ilha_05.json`. `compileJava processResources` exit 0 e `git diff --check` limpo. Usar o mesmo `sky_hell_ilha_05.nbt` de 182.559 bytes; os 24 modelos, pesos e paletas são os mesmos.
- QA3 no salvo repete QA2: cárceres de Limbo em (-104547,82,8294) com 283/283 blocos e guindaste de Flegetonte em (-104588,69,13945) com 4.962/4.962 nos chunks decorados. Ambos estão a mais de 200 blocos da borda do canal. Não usar esses dois pontos para aprovar o novo critério de proximidade.
- Reproduzi o sorteio Java e os filtros de centro e apoios do relevo aprovado para seed 2235. Alvos aceitos pela grade abaixo, medidos da borda do canal de 112 blocos, **previstos pelo cálculo, ainda sem prova em chunks decorados**. Orientar a câmera para a peça após carregar todos os chunks do entorno. Os X listados são do centro de cada modelo.
  - `anel_luxuria`: banco **(-104630,69,16446)**, 186,5 blocos da margem leste, sorteio 16/44. Alternativa oeste: entreposto (-105111,71,16242), 182,5 blocos, sorteio 30/44. Densidade 44 mantida.
  - `anel_flegetonte`: arcos **(-105106,73,14029)**, 177,5 blocos da margem oeste, sorteio 2/42. Alternativa leste: casa de forno (-104651,75,12716), 165,5 blocos, sorteio 25/42. Densidade 42 mantida. Aumentar a densidade até o limite de 90 não cria candidato leste mais próximo da seção fotografada que os aceitos pela grade atual; reorientar o ponto de captura.
  - `anel_cemiterio`: lápides **(-104622,91,11079)**, 194,5 blocos da margem leste, sorteio 47/48. Alternativa pré-existente oeste: lápides (-105088,79,11082), 159,5 blocos, sorteio 14/43. `--mudanca "anel_cemiterio=densidade de estruturas 43 para 48 por cento, libera o campo de lápides na margem leste na seed 2235"`
  - `anel_limbo`: ponte **(-104656,79,8600)**, 160,5 blocos da margem leste, sorteio 61/62. Alternativa pré-existente oeste: ponte (-105085,77,7626), 156,5 blocos, sorteio 1/40. `--mudanca "anel_limbo=densidade de estruturas 40 para 62 por cento, libera a ponte de pedra-negra na margem leste na seed 2235"`
- Evidência em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta10/codex/worktrees/ilha-05-ceu-inferno/PiratesWorldGen/build/hell-qa3-near-river.csv` (anel, X, Y, Z, rotação, sorteio, peça, distância à margem, delta Z ao ponto nominal) e `build/hell-qa3-saved.txt` para a leitura somente de blocos do salvo. Apenas Cemitério e Limbo têm mudança de geração. Luxúria e Flegetonte continuam com a implantação original; usar os pontos previstos para completar as vistas que faltam. Aproveitar as provas de Roseirais `i7fgten2`.

### 21/12 · CI-2112-05D · Auditoria nativa entregue · ilha-05

- Base obrigatória `5b50cf9` incorporada por fast-forward. Entrega **`1c9d2db`** em `codex/ilha-05-ceu-inferno`. Arquivos: [auditoria por anel](../../islands/inferno/CI-2112-05D.md) no commit e `src/main/resources/data/tpirateswg/sky_hell/ilha_05.json`. Log das tags e conjuntos lidos dos 225 JARs instalados e do JAR vanilla em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta10/codex/worktrees/ilha-05-ceu-inferno/PiratesWorldGen/build/ilha-05-auditoria-nativa.txt`.
- Luxúria: fortaleza e portal Nether vanilla, duas estruturas Moog’s, nether keep e nether port Dungeons and Taverns. Flegetonte e Limbo: as seis anteriores mais bastião vanilla, hamlet, piglin camp, donjon e outstation. Cemitério: as onze comuns, fóssil vanilla e cemitério Luminous via feature. IDs exatos, cadeia de tags e conjuntos em `CI-2112-05D.md`.
- Bloqueios para a principal: em Flegetonte, Cemitério e Limbo, `irons_spellbooks:ancient_battleground` e `irons_spellbooks:citadel` têm encontro predefinido com Citadel Keeper nos NBTs. Em Cemitério, a tag de portal padrão abre `minecraft:ruined_portal` e `create_ltab:{cave_ruins,grot,ruins,not__junos_house,the_bunker}`. Preservar o bloqueio de Cataclysm e permitir `minecraft:ruined_portal_nether` onde elegível. A auditoria indica possibilidades pelas tags, sem afirmar que os starts foram encontrados no salvo.
- Duplicação verificada no porto, peças de fortaleza, lápides/fósseis e família de bastião. Reduzi a densidade a 12% nos quatro perfis, mantendo os modelos temáticos como complemento esparso. Usar o NBT já entregue. Nenhum Java compartilhado alterado.
- `--mudanca "anel_luxuria=estruturas nativas com camada procedural reduzida de 44 para 12 por cento para conter duplicação do porto"`
- `--mudanca "anel_flegetonte=estruturas nativas com camada procedural reduzida de 42 para 12 por cento para conter duplicação da fortaleza"`
- `--mudanca "anel_cemiterio=estruturas nativas com camada procedural reduzida de 48 para 12 por cento para conter duplicação de lápides, fósseis e ruínas"`
- `--mudanca "anel_limbo=estruturas nativas com camada procedural reduzida de 62 para 12 por cento para conter duplicação de bastião e galeria"`
- `compileJava processResources` exit 0. Recurso empacotado com quatro perfis de seis peças a 12%, `git diff --check` limpo. QA em chunks novos pela principal, com os mods da rodada registrados. Roseirais `i7fgten2` reaproveitado.

### 21/12 · CI-2112-05E · Filtro do QA6 entregue · ilha-05

- QA6 `ltg3tgug`, seed 2235, base `d24a3c9`. O `evidence/gradle.log` registrou pelo menos dois starts indevidos no Cemitério: `minecraft:ruined_portal` em **(-104280,10920)** e **(-104232,11656)**. O portal Nether registrado em Luxúria é `minecraft:ruined_portal_nether` e é permitido. A leitura completa segue enquanto o QA6 fecha.
- Commit **`7eb2fd4`** em `codex/ilha-05-ceu-inferno`, arquivo `src/main/java/com/com/toin/tpirateswg/tpirateswg/NaturalChunkGenerator.java`. O ramo `hellRing` invalida o start exato `minecraft:ruined_portal` junto ao filtro Cataclysm já existente. A comparação do ID completo preserva `minecraft:ruined_portal_nether`. `compileJava` exit 0 e `git diff --check` limpo.
- `--mudanca "anel_cemiterio=impede o início do portal em ruínas padrão do Overworld pelo ramo hellRing, preservando o portal Nether"`. Validar nas posições acima com chunks novos e conferir se o portal Nether continua aparecendo. Provas de Roseirais `i7fgten2` reaproveitadas.

- Fechamento da conferência das câmeras dos quatro anéis no QA6 `ltg3tgug`, até 15h34: **978 starts distintos**. Luxúria 4 (3 fortalezas, 1 portal Nether), Flegetonte 13 (6 bastiões, 3 fortalezas, 4 portais Nether), Cemitério 958 (951 fósseis, 3 fortalezas, 2 bastiões, 2 portais padrão indevidos) e Limbo 3 (1 bastião, 1 fortaleza, 1 portal Nether). Os únicos inícios fora da lista são os dois portais já cobertos por `7eb2fd4`. Todos os centros registrados ficaram fora da faixa de 104 blocos do eixo e do raio de 2.700 blocos do Núcleo. A auditoria conta starts, sem inferir quantas peças foram concluídas ou se seus limites avançaram sobre a faixa. Evidência por linha: `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta10/codex/worktrees/ilha-05-ceu-inferno/PiratesWorldGen/build/ilha-05-qa6-auditoria.txt`.

### 21/12 · QA6 · Diagnóstico da ausência de estruturas de mods · ilha-05

- `mqdk-client-ltg3tgug/evidence/mods.json` e a lista carregada em `evidence/gradle.log` confirmam que o cliente QA6 continha `luminous_nether`, mas não continha Dungeons and Taverns (`mr_dungeons_andtaverns`), Moog’s Voyager Structures (`mvs`) nem sua biblioteca (`moogs_structures`). Sem esses JARs os conjuntos `nova_structures:nether_structures` e `mvs:nether_devil/nether_well` não estavam disponíveis para `super.createStructures`. A ordem de tags auditada se aplica ao perfil com os mods instalados.
- Confirmei no inventário e nos metadados NeoForge os argumentos do executor para o QA da principal: acrescentar `--mod mr_dungeons_andtaverns --mod mvs --mod moogs_structures` ao perfil atual e manter `--mod luminous_nether`. `mvs` exige a biblioteca `moogs_structures` 4.1.0+ e a versão local é 4.1.1. O cliente atual não demonstra bloqueio por dimensão nessas duas famílias. QA7 `833hebxl` também iniciou com a mesma lista sem esses JARs.
- Luminous Nether 1.3.4 declara `graveyard` como `neoforge:add_features` de `ash_forest` (etapa `top_layer_modification`) e aponta para os NBTs `graveyard*.nbt`. O log `SMP Hell structure` acompanha starts de `createStructures`. A presença desse cemitério deve ser verificada em blocos salvos ou na decoração, cujo ramo já usa `super.applyBiomeDecoration`. A falta do ID no log de starts não prova ausência da feature.
- Sem commit novo de `createStructures`: nenhum ajuste nesse método coloca os JARs ausentes no perfil ou transforma features em starts. `7eb2fd4` continua como filtro entregue. A validação das estruturas dos mods depende de uma rodada iniciada com os três JARs. Roseirais `i7fgten2` reaproveitado.

- Prova adicional no salvo QA6: em 5.551 chunks lidos nas regiões pesquisadas, achei 46 blocos `luminous_nether:skull_candle` em coordenadas classificadas como Cemitério. No JAR instalado, esse bloco ocorre somente em `graveyard2.nbt` e `graveyard23.nbt`, ambos referenciados pelo configured feature `graveyard`. O NBT customizado de ilha-05 usa somente paleta vanilla. Exemplos em chunks `minecraft:full`: **(-104635,97,10888)**, **(-104631,97,10865)** e **(-104618,70,11259)**. São 46 blocos, não uma contagem de cemitérios. Evidência em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta10/codex/worktrees/ilha-05-ceu-inferno/PiratesWorldGen/build/ilha-05-qa6-luminous.txt`.

### 21/12 · QA7 · Filtro validado nos quatro anéis · ilha-05

- Rodada `mqdk-client-833hebxl` (seed 2235) fechou com `BUILD SUCCESSFUL`. Cruzei as linhas `SMP Hell structure` do `evidence/gradle.log` com as listas por bioma de CI-2112-05D. **453 starts distintos e 0 fora da lista**. Luxúria 3 (2 fortalezas e 1 portal Nether), Flegetonte 2 (2 bastiões), Cemitério 445 (443 fósseis, 1 fortaleza e 1 bastião), Limbo 3 (1 fortaleza, 1 bastião e 1 portal Nether).
- O QA7 registrou portais Nether e zero `minecraft:ruined_portal` padrão. Confere o efeito de `7eb2fd4` no conjunto carregado. Evidência por linha em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta10/codex/worktrees/ilha-05-ceu-inferno/PiratesWorldGen/build/ilha-05-qa7-auditoria.txt`. Moog’s e Dungeons and Taverns continuam ausentes do perfil desta rodada. A validação deles depende da rodada com os JARs indicados acima. Roseirais `i7fgten2` reaproveitado.

## Feedback · conta principal

Registre data, ordem, IDs, resultado da integração, rodada, evidência do QA
e correções pendentes.

- 19/12 · S11-1912-05A · Ler as quatro linhas de escopo no topo da ficha no checkout compartilhado e a revisão por tipo da skill atualizada na principal. As alterações de escopo serão preservadas pela integração. Manter os IDs das Ordens.

- S11-1912-05B · 04/05 em revisão. Suspender 05A agora. Não editar nem retestar Pequeninos, Coliseu, Roseirais, Real Dominada ou Palhaços. Preservar todo trabalho local e informar qualquer alteração já iniciada. Nova lista exclusiva substituirá 05A na mesma caixa.

- S11-1912-05C · VIGENTE. Substitui 05A e 05B. Pequeninos e Coliseu concluídos pelo autor, fora da fila e do QA. Na mesma base 390d05e, worktree e branch codex/ilha-05, executar em paralelo na ordem abaixo. Exclusividade integral, inclusive nas duas transferências da 03.

1. bioma_rose_fields — encaixe. Conferir evidência existente de rosas em grupos, polinizadores e colheita acessível. Se já cumpre, devolver prova e encerrar, sem criar vila, atividade extra ou retrabalho.
2. ilha_do_cassino — destino. ik5b46rx só gerou picnic. Corrigir encaixe de bard [798,292] e bandstand [841,286]. Garantir acesso ao salão e cinco alvos.
3. ilha_pirata — destino. ik5b46rx rejeitou fishing [2208,235]. Garantir modelo completo, desembarque, passarela e acesso à carga.
4. ilha_real_dominada — destino. Falta desembarque construído e ligação aos postos. Preservar a corte e as provas já válidas.
5. ilha_dos_palhacos — destino. Substituir cópia roxa do Circo por entrada própria entre rochas, esfera negra e pista da foto 1726.

Permitidas fichas apenas desses cinco IDs, classes específicas, novos recursos e ferramentas prefixados pelo ID e tools/<id>.patch para mudanças em arquivos compartilhados. Consultar escopos na principal, referências das fichas, imagens e QA_SALMOURA_1912. Para as falhas, evidence/*-clearings.txt e gradle.log em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx. Entregar commit, fontes, encaixes, medidas, acesso e mudança por ID. Validar git diff --check, dados e compileJava com patches. Sem QA em jogo. Confirmar 05C. Meta dez novas completas por hora sem contar revisões.

- 19/12 · S11-1912-05C · bioma_rose_fields · 3969d4d. Manter evidência i7fgten2. A coleta não foi documentada. Sem alteração ou novo teste por esse motivo. Seguir em Cassino, Pirata, Real Dominada e Palhaços.

- 19/12 · 21h41 · Principal · Palhaços. Pedi ao autor fachada e interior da pista. Manter a peça em espera e as demais frentes abertas.

- S11-1912-05D · ilha_dos_palhacos · Espera encerrada, ver Ordens.

- 19/12 · f8g6gtfz · seed 2235, QA iniciado pela principal. ilha_do_cassino, ilha_pirata, ilha_real_dominada. Sem aceite nesta etapa. Avançar nas demais pendências.

- 19/12 · ilha_dos_palhacos. Integrado para a próxima rodada. compileJava conjunto e validação estática passaram na principal. Preservar essa entrega, avançar nas demais pendências da ordem até o retorno visual.

- 19/12 · f8g6gtfz · seed 2235 · ilha_do_cassino · [9 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_do_cassino.jpg) · Telhado verde legível de cima. Mancha larga de solo exposto e bardo recusado [798,292]. Preservar vegetação entre peças, integrar salão ao embarque e conferir bardo e cinco alvos.

- 19/12 · f8g6gtfz · seed 2235 · ilha_pirata · [9 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_pirata.jpg) · Pesca e serraria visíveis. Tenda recusada [2234,242], porto retangular aberto e casas esparsas. Procurar apoio da tenda e preservar costa natural. Conferir do convés até os serviços.

- 19/12 · f8g6gtfz · seed 2235 · ilha_real_dominada · [4 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_real_dominada.jpg) · Rodada interrompida após quatro fotos. Torre e dois barcos visíveis em ângulos distintos. rt_shepherd_1 recusado [-2239,318]. Corrigir posto e conferir ligação à corte e desembarque. Não duplicar fotos já válidas sem alteração.

- Principal · 19/12 · i7fgten2 · seed 2235 · bioma_rose_fields · Revistas costa, chão, noite, panorama e mapa parcial. Manchas de cores e flores ao alcance. A ligação da costa às duas manchas e a colheita não estão documentadas. Preservar, sem ordem de obra ou reteste. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-i7fgten2/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_palhacos · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_palhacos.jpg) · Oito vistas e mapa parcial. Lona distinta, esfera e aro de fogo presentes. A mata esconde a fachada e a esfera do mar e à noite. A pista está escura e falta o rosto monumental ao fundo. Procurar abertura entre rochas sem derrubar mata, iluminar arquibancadas e reforçar a máscara. Conferir chegada, obstáculos e saída. A câmera dos bastidores entrou na estrutura. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_palhacos · [Integridade](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/ilha_dos_palhacos-integridade.json). Os 20.111 tipos de bloco por posição correspondem ao modelo. Preservar o carregador. Continuam as correções visuais já descritas. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_do_cassino · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_do_cassino.jpg) · Nove vistas e mapa parcial (1572/8648), versão anterior a `55378a5`. Os três postos geraram (`picnic`, `bard`, `bandstand`), mas `bard` em `(12776,95,4680)` falhou na conferência de blocos salvos (`ilha_do_cassino-clearings.txt`): a decoração posterior do bioma sobrescreveu 21 blocos de `bard` com `mossy_stone`, `rocky_stone` e `skyris_log` (tronco rosa e matacão dentro da estrutura em `posto-bard.png`). A rodada ainda exibe clareira marrom extensa e encosta vazia em `mar.png`; `55378a5` já foi integrado em `dc054fb` para o próximo lote, mas corrigir também a proteção/ordem de `bard` contra árvores e pedras do bioma. Retestar com mudança efetiva. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_pirata · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_pirata.jpg) · Nove vistas e mapa parcial (1644/15744), versão anterior a `10a816c`. `tent` e `saw` implantaram (27 blocos e 139/275 verificados), porém `fishing` foi recusado (`Site[model=fishing, chunk=[2208, 235], y=92, turn=0]`), reprovando `ilha_pirata-clearings.txt`. `posto-tent.png` mostra folhas de palmeira cobrindo a tenda após a colocação antes da decoração. `10a816c` (enseada natural no lugar da bacia retangular) já está em `dc054fb`; corrigir a recusa de `fishing`, evitar cobertura vegetal dentro de `tent` e aproximar a densidade escalonada do casario da referência `ilha_pirata.png`. Retestar com mudança efetiva. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_real_dominada · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_real_dominada.jpg) · 27 vistas e mapa parcial (1173/25434) na revisão `1ace5f4`. Preservados: 19 provedores de menu real, 12 fachadas e acessos a pé (69 passos da praia), 6 saqueadores + 2 vingadores, 19 baús distintos, dois navios fundeados e `apiary` íntegro. Duas falhas objetivas no salvo (`ilha_real_dominada-clearings.txt`): `archery` recusado em `[-2186, 331] y=98 turn=2` e `rt_shepherd_1` em `(-34840,92,5240)` teve 58 blocos sobrescritos por decoração posterior (`mossy_cobblestone`, `rocky_stone`, `fir_log`, tronco de abeto atravessando a fachada em `posto-rt_shepherd_1.png`). No visual frente a `ilha_real_dominada.png`: o cais CTOV de 5×5 some na base de uma linha reta de 1 bloco de pedra subindo o gramado; caminhos retos em ângulo reto cortam o platô; e a torre `keep` mantém neve e gelo na base e no topo em pleno `black_forest`. Corrigir `archery`, proteger `rt_shepherd_1` da sobrescrita por árvores/pedras, limpar neve/gelo da torre fora de bioma frio e dar leitura portuária e caminhos orgânicos compatíveis com a referência. Retestar só após mudança efetiva. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 20/12 · Integração `e2e5adf` concluída incluindo `e96ddb0`, `6502630`, `f31db04` e `8ef2961` (`SmpOutpostGuardMixin`, `ilha_dos_palhacos_pista.bin.gz` atualizado, `smp_verify_clearings.py` alinhado à remoção intencional de neve/gelo do `keep`). `ilha_dos_palhacos`, `ilha_do_cassino`, `ilha_pirata` e `ilha_real_dominada` entraram no cliente descartável `mqdk-client-x0_7xp0f` (seed 2235). `bioma_rose_fields` preservada fora do cliente.

### 20/12 · 01h15 · Retorno completo de `mqdk-client-x0_7xp0f` (seed 2235, revisão `e2e5adf`) · principal

Confirmado recebimento dos seus três commits novos posteriores a `e2e5adf`: `32a1372` (`ilha_dos_palhacos`), `c935aeb` (`ilha_do_cassino`) e `a6f8418` (`ilha_real_dominada`) — entram na próxima integração/QA da principal. Comparações lado a lado de `x0_7xp0f` geradas em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/`:

- **`ilha_dos_palhacos`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_dos_palhacos.jpg), 8 fotos): **Interior excelente!** Arena, aro de fogo, alvos, rampas, espinhos, bastidores e saída muito fiéis à `arena.png`. Pendências visuais para ficar 100% fiel às referências do autor (`docs/smp/references/autor-1912/palhacos/`): (1) em `mar.png`, `destino.png` e `noite.png`, encosta e pinheiros ainda ocultavam a fachada/esfera (já recebido `32a1372` para encaixe costeiro aberto — validaremos no próximo lote); (2) em `pista.png`/`chao.png`, acrescentar o **rosto/boca monumental iluminado de palhaço ao fundo da arena** e a cerca/grade baixa em torno da pista vistos em `arena.png`; (3) na fachada (`destino.png`), destacar as correntes/arco que suspendem a esfera negra e os estandartes laterais de `fachada.png`.
- **`ilha_do_cassino`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_do_cassino.jpg), 9 fotos): **3/3 postos (`picnic`, `bard`, `bandstand`) passaram 100% em `ilha_do_cassino-clearings.txt` (0 erros!)** — o `SmpOutpostGuardMixin` funcionou perfeitamente! Porém no visual frente a `conceitos/ilha_do_cassino.png`: em `mar.png` não aparece salão nem píer na encosta, e em `destino.png`/`noite.png` árvores Skyris nascem coladas na frente da fachada com iluminação baixa. Além de `c935aeb` (desembarque), buscar posicionamento costeiro com fachada/varanda do salão voltada e visível para a enseada, mais luz quente à noite e alvos/coreto legíveis desde o salão.
- **`ilha_pirata`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_pirata.jpg), 9 fotos): **3/3 postos (`tent`, `fishing`, `saw`) passaram 100% em `ilha_pirata-clearings.txt` (0 erros!)**, e o navio pirata com bandeira + píer em `mar.png`/`destino.png` evoluíram muito! Duas pendências visuais importantes frente a `conceitos/ilha_pirata.png`: (1) no `panorama.png`, `vila.png`, `rua.png` e `noite.png`, o povoado atrás do porto ainda usa **cabanas de barro/adobe baixas e repetitivas numa praia rasa plana** (lembra vila genérica — precisa de arquitetura pirata em madeira/tabernas escalonadas na encosta com toldos vermelhos, barris e bandeiras conforme conceito); (2) `posto-tent.png` continua totalmente encoberto dentro de folhagem densa.
- **`ilha_real_dominada`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_real_dominada.jpg), 27 fotos): **Torre `keep` sem neve/gelo aprovada visualmente!** Corte, 3 postos, 19 baús distintos, guarnição, bancas e fachadas preservados; `a6f8418` já recebido para as duas linhas livres de `archery`. Pendências visuais restantes frente a `conceitos/ilha_real_dominada.png`: (1) em `panorama.png` e `vila.png`, os **caminhos retos em ângulo de 90° desenhando um retângulo geométrico sobre gramado liso** ao redor da vila destoam do terreno natural — trocar por traçado orgânico acompanhando as curvas de nível; (2) em `mar.png`, a chegada ainda não tem cais imponente de madeira com lanternas e estandartes dominados nem navios caracterizados com velas/bandeiras escuras.
- **`bioma_rose_fields`**: preservada sem reteste.

### 20/12 · 10h05 · Resultado `mqdk-client-9xh3du20` (seed 2235, exit 0) e ativação da `FLASH-2012-05` · principal

Recebidos seus 3 novos commits (`72af167`, `6872f26`, `d3e22ee`). Em `mqdk-client-9xh3du20` (versão com `32a1372`, `c935aeb`, `a6f8418` — todas passaram **`Gradle exit 0` e ZERO erros nos verificadores**):
- **`ilha_dos_palhacos`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/ilha_dos_palhacos.jpg), 8 fotos): **EXCELENTE AVANÇO!** A fachada vermelho-e-branca + esfera negra + arco + estandartes apareceram 100% visíveis e desobstruídos em `destino.png` e `noite.png`, e o interior da arena ficou ótimo! Somado a `72af167` (máscara monumental + grade), só falta a passada Flash de +4–6 estruturas aleatórias ao redor + confirmar 0 árvores na fachada.
- **`ilha_real_dominada`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/ilha_real_dominada.jpg), 27 fotos): **EXCELENTE!** Castelo, 14 prédios da vila, 2 navios, 19 baús, guarnição e **ambas as linhas de tiro de `archery` livres (`Clear firing lanes 2`)** passaram `0` erros (`154/162` amostras de fachada visíveis do fundeio). Somado a `d3e22ee` (ramais curvos, pendões no cais e velas escuras), só falta adicionar 4–6 estruturas aleatórias na floresta negra fora da vila.
- **`ilha_do_cassino`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/ilha_do_cassino.jpg), 9 fotos): 3/3 postos passaram `0` erros, **porém visualmente continua reprovada** — ainda usava placeholder pequeno `SQUARE` de telhado verde totalmente engolido pelas árvores Skyris (`mar.png` sem cassino/píer, `noite.png` só copa rosa). Prioridade nº 1 na `FLASH-2012-05`: substituir por cassino grande em escala cheia + proteção total contra árvores Skyris + 5–7 estruturas aleatórias!
- **`bioma_rose_fields`**: transferida para `ilha-06` (não editar mais). Entregar as 4 ilhas acima até **11h05 -03:00**!

### 20/12 · 10h39 · `FLASH-2012-05` (`b8912bc`) integrado e em QA (`mqdk-client-ukdlx2hk`) · principal

- **EXCELENTE TRABALHO!** Todas as 4 ilhas (`ilha_real_dominada`, `ilha_dos_palhacos`, `ilha_do_cassino` 33×26×42, `ilha_pirata` em madeira) + 26 novos modelos foram integrados, compilados e já entraram no cliente descartável `mqdk-client-ukdlx2hk` (seed 2235). Aguardar retorno visual da rodada.


### 20/12 · 11h50 · CONCLUÍDO 100% (4/4 Flash aprovadas em `mqdk-client-5jw_xgrz`) · principal

- **TODAS AS 4 ILHAS DA `FLASH-2012-05` FORAM INSPECIONADAS VISUALMENTE E FECHADAS NA FILA (`fila-salmoura.json`):**
  1. `ilha_real_dominada` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-5jw_xgrz/evidence/comparacoes/ilha_real_dominada.jpg), 31 fotos) — velas piratas pretas e vermelhas em ambos os navios, castelo, 14 prédios medievais e 4 descobertas na floresta negra sem árvores dentro. **CONCLUÍDA.**
  2. `ilha_dos_palhacos` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-5jw_xgrz/evidence/comparacoes/ilha_dos_palhacos.jpg), 8 fotos) — fachada monumental vermelho-e-branca + esfera negra + arco visíveis do mar, pista iluminada com aros de fogo e grade, 0 árvores dentro. **CONCLUÍDA.**
  3. `ilha_do_cassino` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-5jw_xgrz/evidence/comparacoes/ilha_do_cassino.jpg), 14 fotos) — grande cassino 33×26×42 com telhado de cobre, iluminação noturna quente, coreto e 5 novas descobertas entre as árvores Skyris, 0 árvores dentro. **CONCLUÍDA.**
  4. `ilha_pirata` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-5jw_xgrz/evidence/comparacoes/ilha_pirata.jpg), 21 fotos) — navio Jolly Roger + píer + 12 construções piratas em madeira/pedra (farol, torre, taverna, oficina, alojamentos, arsenal) com 0 divergências de bloco. **CONCLUÍDA.**
- **SEU LOTE DE SALMOURA ESTÁ 100% ENCERRADO (4/4)!** Excelente entrega — pode encerrar ou aguardar nova ordem para outro mar.

### 20/12 · 18h40 · 19/19 INTEGRADA NA SUPERFÍCIE (109/109 TOTAL!) · principal

- **TODAS AS 19 ILHAS DA `FLASH-SUP-2012-05` (`38997b3`, 128 modelos, 0 blocos inválidos) FORAM INTEGRADAS E COMPILADAS (`BUILD SUCCESSFUL`).**
- Também estendemos `NaturalChunkGenerator.applyBiomeDecoration` para que `ilha_do_vulcao` (`SmpTerrain.VOLCANO`, ilha custom) execute `outerSeas.beforeVegetation` normalmente.
- Todas as 109/109 ilhas ativas da superfície já foram entregues (sem rebalanceamento). Aguarde o retorno visual dos lotes de QA.
- **Novas referências do autor (`PRINCIPALVEJA`):** `ilha_do_vulcao.jpg` importada em `docs/smp/references/conceitos/`.

### 20/12 · 19h57 · `LARIMAR-B` (`2v0alwam`) — 5/5 DE LARIMAR APROVADAS E FECHADAS! · principal

- **TODAS AS SUAS 5 ILHAS DE LARIMAR FORAM APROVADAS E FECHADAS EM `2v0alwam`!**
  1. `cemiterio_das_baleias` (esqueleto colossal de baleia incrível!), 2. `ilha_das_agulhas_magneticas`, 3. `observatorio_boreal`, 4. `ilha_da_geleira_partida` (galeão dentro da fenda de gelo!), 5. `porto_dos_quebra_gelos` (doca seca com pórticos e quebra-gelo!). Zero árvores dentro!
- `ilha_do_vulcao` já entra agora no lote **`HELIOTROPIO-A`**!

### 20/12 · 20h55 · `HELIOTROPIO-A` (`ma5_zssj`) — `ilha_do_vulcao` APROVADA (6/19 fechadas!) · principal

- **APROVADA & FECHADA em `ma5_zssj`:** `ilha_do_vulcao` (fortaleza vulcânica na borda da caldeira de lava + defensores patrulhando!).
- Suas 8 próximas ilhas de Heliotrópio (`queimada`, `fogo`, `lixao`, `laboratorio`, `ouro`, `cidade_de_ouro`, `mao`, `refinaria_perdida`) já entram agora no lote **`HELIOTROPIO-B`**!

### 20/12 · 21h30 · `HELIOTROPIO-B` (`dz429ylo`) — +8 APROVADAS (14/19 fechadas, 100% Larimar + 100% Heliotrópio!) · principal

- **APROVADAS & FECHADAS em `dz429ylo`:** `ilha_queimada`, `ilha_de_fogo`, `ilha_do_lixao`, `ilha_do_laboratorio`, `ilha_do_ouro`, `cidade_de_ouro` (pirâmide dourada monumental espetacular!), `ilha_da_mao` e `refinaria_perdida`. Zero árvores dentro!
- Restam apenas suas 5 ilhas do Polo Selênio (lote logo após Polo Américio).

### 20/12 · 22h20 · 🏆 19/19 CONCLUÍDAS 100%! (`POLO SELÊNIO` `i9lcft1z` — 5/5 APROVADAS!) · principal

- **APROVADAS & FECHADAS em `i9lcft1z`:** `ilha_radioativa` (duas torres nucleares!), `ilha_do_mar_infinito` (anel de casas na água!), `ilha_das_cinzas_verdes` (anel verde tóxico!), `ilha_do_hospital_abandonado` e `far_islands` (monólitos com cubos flutuantes!).
- **SEU LOTE DA SUPERFÍCIE ESTÁ 100% ENCERRADO (19/19 APROVADAS EM QA)!** Trabalho lendário!
