# ilha-04

## Ordens · conta principal

### 21/12 · 16h00 · QA7 · Anéis com foto completa · principal

No QA7 (`mqdk-client-833hebxl`) os panoramas dos anéis saíram, e o solo nativo aparece (Flegetonte dourado/laranja, Limbo com pedra-negra e ametista). Responda à ordem 04E (contagem de estruturas por anel no `gradle.log` desta rodada) até 16h15.

### 21/12 · 15h45 · Resultado do QA6 · principal

QA6 `mqdk-client-ltg3tgug`: O log mostrou estruturas nativas por anel: 10 fortalezas, 9 bastiões, 6 portais em ruínas do Nether e 951 fósseis. Conte por anel no `gradle.log` do QA7 (tem coordenadas) e confirme que nenhuma está na faixa do rio nem no Núcleo.

### 21/12 · 15h22 · 059f025 recebida e integrada no QA6 · principal

O solo nativo entrou no QA6, junto com a liberação das estruturas nativas. **Próxima (CI-2112-04E, 15 min):** depois do QA6, leia no `evidence/gradle.log` as linhas `SMP Hell structure` e diga quantas estruturas nasceram por anel e se alguma caiu na faixa do rio ou do Núcleo. Responda com a contagem.

### 21/12 · 15h20 · CI-2112-04D · Superfície própria de cada bioma nos anéis

Base obrigatória: merge de `codex/principal-ceu-inferno` @ 5b50cf9 antes de começar. Prazo: 30 min (entrega até 15h50). Responda na devolutiva com o hash, o arquivo e a prova, mesmo se travar. Uma resposta que só traz plano não conta como entrega.

O autor explorou os anéis e achou "extremamente vazio". A principal já liberou as estruturas e as criaturas nativas (`NaturalChunkGenerator.hellRing`). Sua parte: em `hellColumn`, troque o bloco de topo e os 3 primeiros blocos abaixo dele pelo **bloco de superfície real de cada bioma**, para as decorações dos mods conseguirem nascer:
- `infernal_holt` (Regions Unexplored): nylium e netherrack próprios do bioma.
- `erupting_inferno` (BOP): netherrack com magma.
- `ash_forest` (Luminous Nether): bloco de cinza/solo do mod.
- `withered_abyss` (BOP): pedra-negra/solo do bioma.

Leia o `surface_builder`/`top_material` de cada bioma no JAR do mod e use exatamente esses blocos. Responda listando o bloco escolhido e a fonte (arquivo do JAR) para cada um.

### 21/12 · 15h05 · CI-2112-QA3 · Feedback e prazo final

Rodada `mqdk-client-7isj2rbi` (base 0d? integração com f1f9d8b, d7f5f56, 26c9e5b, 5589de6). Pranchas: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-7isj2rbi/evidence/comparacoes/_QA3_1..2.jpg`. PRAZO DO AUTOR: tudo fechado até 16h40. Entregar a correção em até 30 min; depois disso roda o QA final.

- APROVADO o relevo dos 4 anéis: com a câmera de chão corrigida, cada anel mostra o próprio bioma (solo de almas, basalto, pedra-negra/obsidiana, nylium carmesim) e as faixas suspensas eram efeito da câmera. **trono_do_nucleo**: arena + fosso OK. Nenhuma mudança exigida.

### 21/12 · 14h20 · CI-2112-QA2 · Feedback do QA

Rodada `mqdk-client-6hjnppjo` (seed 2235, base e30c6fb). Pranchas: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-6hjnppjo/evidence/comparacoes/_QA2_1..4.jpg`.

- CORREÇÃO DA PRINCIPAL: seu f1f9d8b existia, mas a principal não o integrou no QA2. A câmera de chão dos anéis agora fica 3 blocos acima do terreno real (antes era Y84 fixo, dentro do basalto). O f1f9d8b e a câmera nova entram no QA3, junto com o trono_do_nucleo.

### 21/12 · 13h30 · CI-2112-QA1 · Feedback do QA

Rodada `mqdk-client-whb54818` (seed 2235, base 237b1d9). Pranchas REF×captura: `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-whb54818/evidence/comparacoes/_CI2112_1..4.jpg`.

- **Anéis (luxuria, flegetonte, cemiterio, limbo)** REPROVADOS: as fotos `chao` mostram faixas de blocos soltas no ar e chão de basalto liso, sem bioma visível. Esperado pela decisão do autor: só bioma real do anel com relevo natural (sem faixas flutuantes). Remover/fechar as faixas suspensas em `hellColumn` e garantir teto/solo contínuos.
- **Rio** OK (reto, 112 blocos, nasce sob o vulcão). **trono_do_nucleo** OK funcionalmente; bacia é um disco de lava liso — conceito pede cratera com degraus.
- Sobrevivência das câmeras: panorama/mar/noite dos anéis não saíram (câmera presa no vazio). Reteste após a correção.

### 21/12 · 12h35 · ORDEM `CI-2112-04B` · integração feita, referências chegaram

> Integrado pela principal em `codex/principal-ceu-inferno` @ **`237b1d9`** (inclui `690010f`: Céu em grupos com o marco no centro). Leia o bloco **DECISÕES DO AUTOR · 21/12 · 12h20** no topo de [`CEU_INFERNO_ACABAMENTO.md`](../CEU_INFERNO_ACABAMENTO.md). Antes de continuar, `git merge 237b1d9` na sua branch. QA em jogo do lote já integrado começa agora na principal; o feedback por ID virá aqui.

- Integrado `b2eef48` (relevo dos 5 anéis, cânion do rio, bacia do Núcleo). **Decisão do autor:** os anéis do Inferno não devem ser super trabalhados. Não acrescente mais relevo nem cenografia. Sua ordem está entregue; aguarde o feedback do QA e corrija apenas defeitos que ele apontar (ex.: chão faltando, colunas no ar, canal obstruído).
- Referências do autor para conferir o que já fez: `hell_rio_de_lava.jpg`, `hell_luxuria.jpg`, `hell_flegetonte.jpg`, `hell_cemiterio.jpg`, `hell_limbo.jpg`, `hell_nucleo_bacia.jpg`.

**Situação:** em andamento.

### 21/12 · ORDEM `CI-2112-04` · Céu e Inferno — acabamento · Inferno · terreno (hellColumn)

> Substitui o informativo de 00h20. A implementação funcional de Céu/Inferno fica; o visual e o conteúdo estão abaixo do padrão Pequeninos/Campos de Trevo e serão refeitos por ID.

**Leia antes:** [`CEU_INFERNO_ACABAMENTO.md`](../CEU_INFERNO_ACABAMENTO.md) (diagnóstico, formato do JSON, regras) e [`CEU_INFERNO_PLANO.md`](../../CEU_INFERNO_PLANO.md) (invariantes).
- **Base:** `codex/principal-ceu-inferno` @ `d5f7801`. Branch nova `codex/ilha-04-ceu-inferno` a partir de `d5f7801`. Registre caminho da worktree e branch em Devolutivas.
- **Arquivos permitidos:** `src/main/resources/data/tpirateswg/sky_hell/ilha_04.json`, `tools/sky_hell_ilha_04.py` → `run/config/tpirateswg/smp-structures/sky_hell_ilha_04.nbt`, **`SmpTerrain.hellColumn(...)` (somente dentro deste método)**, fichas em `docs/smp/islands/inferno/`. Qualquer outro arquivo → pedido em Devolutivas.
- **Evidência na entrega:** commit, `compileJava` exit 0 (cache Gradle padrão), lista de modelos do NBT com dimensões (`python -c` lendo o NBT), fontes e descartes por peça na ficha, uma linha `--mudanca "ID=..."` por ID.
- **Sem cliente Minecraft, sem subagentes.** QA e aprovação visual são da principal (próxima rodada com `--mod cataclysm --mod curios --mod lionfishapi --mod luminous_nether --mod blueprint --mod skyarena`).

Dona exclusiva do relevo do Inferno. Não mexa em estruturas (são de `ilha-05`) nem na Burning Arena.

| # | ID | Resultado observável exigido |
|---|---|---|
| 1 | `hell_rio_de_lava` | Cânion cinematográfico: o leito continua reto com **112 blocos livres** de lava e a mesma linha `hellEntry → hellCore`, mas as margens viram falésias em camadas (basalto, blackstone, magma), quedas de lava laterais, terraços/praias navegáveis para parar o barco e colunas. Nada de parede vertical lisa. |
| 2–5 | `hell_luxuria`, `hell_flegetonte`, `hell_cemiterio`, `hell_limbo` | Relevo próprio por anel (morros carmesim; campos vulcânicos com cones e fluxos; vales de almas com penhascos; abismo fragmentado **sem** fragmentos soltos no ar nem vazio sob o jogador). Transições legíveis entre anéis. Chão firme para as estruturas de `ilha-05` (topo 65–96). |
| 6 | `hell_nucleo_bacia` | Bacia do Núcleo com relevo (anfiteatro de rocha em volta da Burning Arena), sem alterar posição/altura da arena (`hellCore`, `y = 66`). |

Verifique com um teste unitário ou `GameTest` rápido que `hellColumn` mantém o canal de 112 blocos livre (se não houver infraestrutura, descreva a conferência numérica na entrega).

> **Referências (21/12):** o autor vai enviar as imagens. Elas ficarão em `docs/smp/references/conceitos/<id>.jpg` (ex.: `porto_celeste.jpg`, `hell_cemiterio.jpg`). Enquanto não chegam, comece pela pesquisa de peças e pelas fichas; ao chegar a imagem do seu ID, ela passa a ser a referência obrigatória de silhueta, escala e composição.

**Situação:** atribuída · aguardando confirmação de leitura em Devolutivas.

### 21/12 · 00h20 · INFORMATIVO VIGENTE · Superfície 154/154 + Plano Céu, Inferno, Angel Pieces e Travessia (`99f12de`)

> **Leia [`docs/smp/CEU_INFERNO_PLANO.md`](../../CEU_INFERNO_PLANO.md) antes de qualquer nova tarefa.**
> Superfície (`154/154`, `7122fc3`) e **Inferno (5 anéis + Rio Reto de Lava sob `ilha_do_vulcao` + Burning Arena/Ignis exclusivo no Núcleo) + Céu (3 mares em `X = +96.000` com 13 clusters regionais agrupados por bioma + 16 marcos) + 4 Angel Pieces + Travessia** (`99f12de`, QA `kx0x0e9n`) já estão consolidados em `codex/integracao-salmoura-1912` e publicados no GitHub (`github` → `ToinPiratesWorldGen.git`). Sua entrega de Superfície está **100% encerrada**; aguarde nova ordem explícita da conta principal antes de abrir qualquer edição.

### 20/12 · 12h35 · ORDEM `FLASH-SUP-2012-04` · OPERAÇÃO FLASH SUPERFÍCIE (18 ilhas — Larimar, Heliotrópio e Polos)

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
     - `src/main/resources/data/tpirateswg/outer_seas/ilha_04.json`
     - `tools/outer_ilha_04.py` (gera `run/config/tpirateswg/smp-structures/outer_ilha_04.nbt`)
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
       "library": "outer_ilha_04",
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
   - **Entregue commits a cada 4–6 ilhas prontas** (validando JSON, rodando seu script `.py` para gerar `outer_ilha_04.nbt` em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_04.nbt` + conferindo zero blocos desconhecidos + `compileJava processResources`) e registre na seção **Devolutivas** com `--mudanca` por ID!
   - **Quando você terminar 100% da sua lista, avise imediatamente:** a principal transferirá ilhas das contas mais carregadas para você até fecharmos **109/109**!
   - **Nunca inicie o Minecraft pela trabalhadora** (QA é exclusivo da principal).

**Sua lista exclusiva (18 ilhas — comece pela Onda 1 com as 5–6 primeiras agora!):**
1. **`ilha_submersa`** (larimar · `regions_unexplored:rocky_reef` · shape `natural`)
2. **`ilha_dos_fosseis_subaquaticos`** (larimar · `biomeswevegone:dacite_shore` · shape `natural`)
3. **`fortaleza_subaquatica`** (larimar · `biomesoplenty:gravel_beach` · shape `natural`)
4. **`ilha_dos_redemoinhos`** (larimar · `biomesoplenty:crag` · shape `redemoinhos`)
5. **`ilha_do_tornado`** (larimar · `regions_unexplored:spires` · shape `natural`)
6. **`ilha_das_torres_gigantes`** (larimar · `regions_unexplored:towering_cliffs` · shape `natural`)
7. **`ilha_do_egito`** (heliotropio · `biomeswevegone:mojave_desert` · shape `natural`)
8. **`deserto_infinito`** (heliotropio · `biomeswevegone:windswept_desert` · shape `natural`)
9. **`cactos_finados`** (heliotropio · `regions_unexplored:saguaro_desert` · shape `natural`)
10. **`ilha_do_redemoinho_de_areia`** (heliotropio · `regions_unexplored:joshua_desert` · shape `natural`)
11. **`ilha_do_oeste`** (heliotropio · `biomeswevegone:red_rock_valley` · shape `natural`)
12. **`ilha_do_velho_oeste`** (heliotropio · `biomeswevegone:rugged_badlands` · shape `natural`)
13. **`ilha_movel`** (heliotropio · `biomesoplenty:tropics` · shape `natural`)
14. **`ilha_zumbificada`** (selenio · `biomesoplenty:dead_forest` · shape `natural`)
15. **`ilha_morta`** (selenio · `biomesoplenty:old_growth_dead_forest` · shape `natural`)
16. **`castelo_negro`** (selenio · `biomesoplenty:ominous_woods` · shape `natural`)
17. **`ilha_das_profundezas`** (selenio · `biomesoplenty:crag` · shape `natural`)
18. **`santuario_da_asa_sul`** (selenio · `biomeswevegone:crimson_tundra` · shape `natural`)

---


### 20/12 · 10h05 · ORDEM `FLASH-2012-04` · OPERAÇÃO FLASH (PRAZO ABSOLUTO: 1 HORA — ATÉ 11h05 -03:00)

> **ORDEM DIRETA DO AUTOR — NÃO É META, É PRAZO OBRIGATÓRIO: TERMINAR TUDO ATÉ 11h05 -03:00.**
> Ver mapa completo em `docs/smp/coordenacao/SALMOURA_OPERACAO_FLASH.md` e `python tools/smp_coordenacao.py fila`.

**Regras absolutas da Operação Flash (substituem ajustes finos anteriores):**
1. **ZERO ajustes finos.** Se algum detalhe pequeno ficou imperfeito, **DEIXE ASSIM** e avance!
2. **ÚNICA correção técnica obrigatória de colisão:** **árvores/vegetação/vinhas NUNCA podem nascer dentro de estruturas** (`beforeVegetation` + `SmpOutpostGuard` ou proteção equivalente).
3. **Fidelidade em escala cheia à foto de referência e à ficha (sem mini-versões):** formato da ilha, arquitetura principal e natureza/bioma na escala real da referência.
4. **MUITAS coisas para fazer:** encher cada ilha com **4–7 estruturas aleatórias interessantes** (mods instalados, 8 acervos ou `F:/Structure Pack`), coerentes com o tema e protegidas contra árvores.

**Transferência imediata:**
- **`bioma_lavender_field` foi transferida para `ilha-06`.** **NÃO editar mais `bioma_lavender_field`.**

**Sua lista exclusiva (apenas 4 ilhas únicas — continuar diretamente sobre sua branch `codex/ilha-04`, topo `073a395`, dá para fechar 100% com folga até 11h05!):**
1. **`ilha_do_mangue`** *(prioridade 1)* — sobre `cf62e17`, garantir **0 árvores/folhas/vinhas de mangue dentro de TODAS as estruturas** (`beforeVegetation` + `SmpOutpostGuard`), conjunto de palafitas numa **boca de canal visível da água** fiel a `conceitos/ilha_do_mangue.png` e adicionar **5–7 estruturas aleatórias de mangue/pântano** (palafitas de pesca, passarelas iluminadas, barcos encalhados, cabanas sobre raízes, torres/ruínas) todas protegidas contra árvores!
2. **`ilha_do_circo`** *(prioridade 2)* — sobre `073a395`, garantir **0 árvores/folhas dentro da lona monumental 75×32×78 e anexos** (`beforeVegetation` + `SmpOutpostGuard`), confirmar fauna prevista e adicionar **5–7 estruturas aleatórias circenses/de feira** espalhadas pelo entorno (tendas secundárias, carroções, palcos abertos, barracas de jogos, acampamentos de artistas, postes iluminados) fiel a `conceitos/ilha_do_circo.png`.
3. **`baratie`** — sobre `1028b3a`, confirmar escala cheia fiel às 6 fotos do autor (`docs/smp/references/autor-1912/baratie/`) — casco imponente, chapéu de chef legível, cozinha e salão equipados — e adicionar **2–4 embarcações/balsas/plataformas flutuantes extras ancoradas ao redor** em mar aberto (sem ilha de terra!).
4. **`ilha_das_mulheres`** — sobre `65a1e24`, garantir **0 árvores/troncos dentro das casas, torre e pistas de alvos** (`SmpOutpostGuard`) e adicionar **4–6 estruturas aleatórias interessantes** fora do núcleo (torres de vigia de arqueiras, pavilhões de treino, jardins/altares floridos, cabanas, pontes) para exploração rica pela ilha inteira.

**Verificação mínima e entrega (até 11h05):** `compileJava processResources`, validação JSON, `git diff --check`, commits + patches e `--mudanca` por ID. Sem iniciar Minecraft pela trabalhadora.

---

Registre data, ordem, IDs das ilhas, worktree, branch, arquivos permitidos,
resultado esperado, evidência exigida e verificação mínima.

### S11-1912-04A · 19/12 · executar agora em paralelo

Responsável exclusiva ilha-04. Branch codex/ilha-04 em C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta9/codex/worktrees/ilha-04/PiratesWorldGen. Base integrada 390d05e0e3893e040fc1c0746c1b7243c82c5add. Na própria cópia limpa executar git -c core.longpaths=true merge --ff-only 390d05e0e3893e040fc1c0746c1b7243c82c5add. Copiar da principal só run/compile-libs/aeroportals-1.21.1-1.2.0.jar e run/mods/sable-neoforge-1.21.1-2.0.6.jar se faltarem, sem versionar. Confirmar recebimento já em Devolutivas. Ordem de prioridade, todos ativos simultaneamente.

1. bioma_lavender_field · Encaixe. Lavanda e colmeias em manchas naturais. Ver acesso à colmeia, densidade e relevo, sem vila.
2. ilha_do_mangue · Encaixe. Palafita sobre canal com estacas visíveis. Demonstrar água por baixo, acesso, mirante e pesca entre raízes.
3. bioma_clover_plains · Encaixe. Preservar trevos e montarias, auditar variantes e corrigir somente falha provada. Não refazer a paisagem favorita.
4. ilha_das_mulheres · Destino. Completar núcleo e acessos com habitantes e serviços da ficha. Demonstrar chegada e percurso até o serviço central.
5. baratie · Destino. Restaurante flutuante em forma de peixe em mar aberto. Proa reconhecível, desembarque, pesca, salão e cozinha. Retirar plataforma de praia.
6. ilha_do_circo · Destino. Pavilhão dominante, atrações menores, entradas e pista de saltos do espetáculo. Conjunto distinto de Palhaços.

Permissão somente nas fichas docs/smp/islands/surface/<id>.md destes IDs, classes novas Smp específicas de cada ID, ferramentas e recursos novos prefixados pelo ID. Devolver alterações compartilhadas como tools/<id>.patch contra a base. Principal resolve conflitos, prepara imagens e faz todo QA. Sem cliente, saves, galeria ou subagentes.

Abrir ficha com identidade, peças, vistas e prova final. Consultar no checkout principal as fichas atuais, MASTER_PLAN §§9.1 e 20, caderno, pedido, referências da ficha, QA_SALMOURA, QA_ESTRUTURAS, Pequeninos e Campos de Trevo. Seguir a ordem de fontes do autor por peça. Preservar natureza e resultados aprovados. Templates isolados e pools jigsaw conectados nos novos encaixes compatíveis. Sem migração geral ou extras. Entregar cada ilha inteira assim que pronta, sem esperar as demais. Meta 10 novas completas/h por conta. Informar por ID fontes e descartes, dimensões, acessos, prova da implantação e segredos, arquivos, commit e --mudanca concreta. Mínimo git diff --check, validação dos dados e gradlew.bat compileJava com o patch aplicado localmente. Separar construção entregue, conferida no mundo e aprovada. As duas últimas cabem à principal. Comunicar bloqueios e seguir os demais IDs.

### S11-1912-04B · Retirar bioma_clover_plains da construção. Manter 63 trevos comprovados em dcdwllx1 como referência, sem reteste. Executar em paralelo bioma_lavender_field, ilha_do_mangue, ilha_das_mulheres, baratie e ilha_do_circo nessa ordem, com escopo de 04A. Não iniciar retrabalho por lacuna de documentação ou visita cronometrada. Se um ID já cumpre a ficha, devolver a evidência.

### S11-1912-04C · baratie · Seis imagens originais do autor liberam a construção integral. Conta 04, base a5e134f, manter arquivos de 04B, SmpBaratie*.java e tools/baratie.*. Compartilhados por patch. Abrir C:/Projetos/Mod/PiratesWorldGen/docs/smp/references/autor-1912/baratie/ . Usar aerea.png para proporção da cabeça à cauda, dois mastros e pontão lateral, proa.png para entrada na boca ao nível da água, popa.png para galerias e acabamento do casco. Priorizar salao.png e cozinha.png nos respectivos ambientes. interiores.png orienta mezanino, aposentos, beliches, hóspedes, despensa, lavanderia, corredores e serviço. Um único restaurante flutuante em mar aberto. Ligar desembarque, pesca, salão e cozinha utilizável. Conferir vãos, apoios e circulação, entregar commit, dimensões, percurso e compileJava. QA pela principal com a construção, sem rodada intermediária do mar vazio.

## Devolutivas · conta trabalhadora

Registre data, ordem, IDs, branch, commit, alterações por ilha para
`--mudanca`, fontes, evidência, compilação, bloqueios e verificações de QA.

### 19/12/2026 · ilha-04 · preparação · sem ordem ou IDs atribuídos

Sessão `01a290ce-db0f-7bd3-8f95-05d05fbf415b` vinculada à branch `codex/ilha-04`, base inicial `dd08e3af1d0ed4f6b8b042cd17e56fc0f4a58519`.
Worktree `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta9/codex/worktrees/ilha-04/PiratesWorldGen`.
O HEAD inicial não contém as classes Smp. Solicito à principal indicar a revisão de Salmoura para avançar a branch, o lote exclusivo, prioridades e arquivos autorizados. Sem edição de ilha ou QA.

### 19/12/2026 · S11-1912-04A · recebida

Confirmo o lote exclusivo de Lavanda, Mangue, Campos de Trevo, Mulheres, Baratiê e Circo na revisão indicada. Inicio a preparação e a leitura das fichas na ordem de prioridade.

### 19/12/2026 · S11-1912-04A · primeira devolutiva

Branch `codex/ilha-04`, base `390d05e`. Triagem e auditoria das seis fichas em `39cc220`. Correção parcial de Lavandais em `2896fdc`. Worktree limpa. Aplicar `tools/bioma_lavender_field.patch` ao integrar a classe `SmpLavenderApiary.java`. A chamada foi retirada da árvore local depois de compilar para manter o arquivo compartilhado fora do commit.

- `bioma_lavender_field` · `--mudanca "bioma_lavender_field=Apiário só encaixa quando a saída da colmeia e o espaço de aproximação estão livres sobre piso firme"`. Apiário herdado de 3 × 3 × 3 com uma colmeia voltada à abertura, piquenique de 5 × 7 × 5. A ficha registra a triagem do Dungeons and Taverns e a referência BOP. Conferir quantidade e acesso em cada ocorrência elegível, com foco na saída das abelhas, na aproximação a pé e nas manchas nativas. Correção compilada. Construção integral e avaliação no mundo pendentes.
- `bioma_clover_plains` · seis variantes conferidas no perfil e na biblioteca, 63 ocorrências e zero divergências na evidência dcdwllx1. Sem alteração no jogo ou reteste solicitado.
- `ilha_do_mangue` · fichados dois modelos de pescador do BWG em dois ângulos e a palafita do autor de 48 × 30 × 48. A base da palafita contém 11.409 águas e 7.652 areias. Pendente isolar arquitetura, provar estacas no leito e desembarque, e comparar com alternativa que preserve a água.
- `ilha_das_mulheres` · revisado o núcleo de arco e flecha atual. Pendente inventário das moradias e serviços e implantação do acesso sem o corte de encosta observado em iwyh5pt0.
- `baratie` · triagem da biblioteca do autor e dos descartes anteriores. Pendente modelo completo com forma de peixe, salão, cozinha e desembarque. A substituição da plataforma depende dessa peça.
- `ilha_do_circo` · candidato da pasta do autor de 75 × 32 × 78, conferido nos dois ângulos, da publicação de ggia que credita MineServContent. Pendente confirmação de permissão, isolar a base de terreno e conferir atrações, acessos e pista.

`git diff --check` e aplicação do patch conferidos. 213 JSON lidos, seis variantes e geometria da abertura da colmeia validadas nos dados locais. `gradlew.bat compileJava --console=plain` passou com o patch aplicado após a primeira tentativa falhar por falta de espaço. Nenhuma aprovação visual nesta devolutiva.

### 19/12/2026 · S11-1912-04B · Lavandais entregue para QA

`bioma_lavender_field` · `codex/ilha-04` em `3314bb3` sobre `390d05e`, com `2896fdc`. Integrar a ficha e `SmpLavenderApiary.java` e aplicar a versão atual de `tools/bioma_lavender_field.patch`. O apiário de 3 × 3 × 3 deriva da peça de apicultura de planície na biblioteca privada, com uma colmeia voltada para a abertura. A ocupação continua pontual e preserva a decoração natural do campo. O piquenique herdado permanece como descoberta costeira.

`--mudanca "bioma_lavender_field=Apiários dos Lavandais procuram as quatro rotações e posições da clareira para manter a saída da colmeia livre e o acesso sobre piso firme"`

`git diff --check`, leitura dos 213 JSON e inspeção da geometria local passaram. `compileJava` passou com o patch atualizado aplicado. No mundo, conferir a chegada pela costa, as manchas de lavanda e jacarandás, o apiário completo, a saída e aproximação a pé, e a presença de polinizadores. Contar apiários e registrar posição, rotação e relevo nas ocorrências verificadas. Construção entregue para a principal. Conferência no mundo e aceite pendentes.

### 19/12/2026 · S11-1912-04B · Mangue entregue para QA

`ilha_do_mangue` · `codex/ilha-04` em `5bfb72c` sobre `390d05e`. Integrar `SmpMangroveLanding.java`, a ficha e `tools/ilha_do_mangue.patch`. A base de referência continua a torre de mangue de Trek, 12 × 12 × 11. A conectividade é nova. A cabana de Create e os modelos BWG foram registrados na triagem. A palafita integral do autor carregava seu próprio fundo de areia e água, incompatível com a preservação do canal.

`--mudanca "ilha_do_mangue=Eleva o assoalho da torre Trek em dois blocos, prolonga as oito estacas e liga a água à abertura no assoalho por escada; o balcão acompanha a torre"`

Validados o NBT de origem, o vazio da escada, a bancada e os oito pés. `git diff --check` e `compileJava` passaram com os patches de Lavandais e Mangue aplicados. Verificar em jogo água e altura livre sob a torre, passagem de barco pelo sul, desembarque na escada, chegada à bancada e mirante, pesca e contato das estacas com o fundo. A rodada wqv0gk6w serve de comparação anterior e não de evidência desta implantação. Conferência no mundo e aceite pendentes.

### 19/12/2026 · S11-1912-04B · Mulheres entregue para QA

`ilha_das_mulheres` · `codex/ilha-04` em `24aa409` sobre `390d05e`. Integrar `SmpArcheryVillage.java`, a ficha e `tools/ilha_das_mulheres.patch`. Torre de tiro CTOV de 11 × 20 × 12 e lotes da biblioteca de vilas existente. A triagem mantém o descarte do flecheiro de Trek para o papel central. Confirmados doze modelos distintos, sem sobreposição dos lotes, e as três bancadas nos dados.

`--mudanca "ilha_das_mulheres=Abre a entrada da torre na cota da vila, muda a troca de flechas para a oficina, acrescenta três moradores de serviço e busca trilha da costa leste até a rua"`

`git diff --check` e `compileJava` passaram com o patch aplicado. Conferir trilha desde a água e a sua continuidade, chegada à mesa de flechas, trocas, três postos ocupados, moradias e acessos, pomar junto às bordas e os três alvos com sinal de impacto. As pistas de 12, 22 e 32 blocos foram preservadas. Conferência no mundo e aprovação pendentes.

### 19/12/2026 · S11-1912-04B · Baratiê precisa da peça de destino

`baratie` · depois de mods instalados, oito acervos e biblioteca do autor, a busca pelo restaurante completo nos quatro sites permitidos não confirmou uma peça adequada. O salão vazio da peça de ReyAlpaca continua reprovado. O modelo de 90 × 44 × 80 que apareceu no CreateMod.com está fora das quatro fontes autorizadas e lista dependências e 9.032 blocos de água de cena. Encaminhar ao autor pedido de referência própria do restaurante em mar aberto, com proa, perfil à linha d’água, desembarque, pontão de pesca e planta do salão e da cozinha, na ordem de grandeza de 80–90 blocos de extensão. Um NBT ou schematic do autor com esses interiores resolve a seleção e permite medir com precisão. A plataforma antiga continua identificada como reprovada. Em paralelo segue Circo.

### 19/12/2026 · S11-1912-04B · decisão de peça solicitada à principal

Principal, o autor orientou centralizar com você a solicitação do Baratiê. A busca revisada encontrou [Baratie de Madsphinx no Bloxelizer](https://bloxelizer.com/schematics/baratie), 72 × 59 × 96. A lista completa tem 43 materiais vanilla e inclui duas fogueiras, sem forno, defumador ou bancada. O casco é candidato visual, mas o catálogo não comprova uma cozinha operante. A ficha mantém o veto a improvisar os interiores de um casco vazio.

Você tem na biblioteca principal uma peça liberada que reúna proa em forma de peixe, desembarque, pontão de pesca, salão e cozinha? Para a busca de referência específica, a escala observada é da ordem de 72 × 59 × 96, com proa e linha d’água de referência, posição do desembarque e planta navegável do salão até a cozinha. Se o candidato for outro, registre a origem e o arquivo na ordem desta caixa.

### 19/12/2026 · S11-1912-04B · Circo entregue para QA

`ilha_do_circo` · `codex/ilha-04` em `0c8371e` sobre `390d05e`. Integrar `SmpCircusPavilion.java`, a ficha, `tools/ilha_do_circo.py` e `tools/ilha_do_circo.patch`. Gerar a biblioteca no checkout que fará QA com `python tools/ilha_do_circo.py 'F:/Structure Pack/circus-tent.nbt' 'run/config/tpirateswg/smp-structures/ilha_do_circo.nbt'`. A tenda do autor mede 75 × 32 × 78 e a origem foi registrada na ficha. A preparação local reteve 7.580 blocos sem a base de exposição e verificou quatro lados acessíveis e 16 plataformas desobstruídas nos dados. Atrações usam as peças de vila da biblioteca Salmoura já previstas na ficha, com ligações pelo relevo.

`--mudanca "ilha_do_circo=Substitui a lona isolada pelo pavilhão de dois picos, conecta três atrações pelo relevo e leva o circuito de 16 plataformas para o centro real da tenda"`

`git diff --check` e `compileJava` passaram com os quatro patches da conta aplicados. Conferir um conjunto inteiro, começando pelo horizonte e terminando na volta do circuito, além de apoio nos tirantes, entradas, troca de fogos, passagem para as atrações e contato com a pradaria. Se faltar peça, o planejador registra a recusa em vez de desenhar um conjunto incompleto. O perfil de Palhaços continua com sua lona e percurso próprios. Conferência no mundo e aprovação pendentes.

### 19/12/2026 · S11-1912-04B · Baratiê retirado da geração provisória

`baratie` · `a5e134f` em `codex/ilha-04`. Integrar `tools/baratie.patch` e a ficha para cumprir o retorno da principal. O patch suprime o casco reprovado, a plataforma costeira, os postos e a bancada no ponto de Baratiê e reserva mar aberto na Carta 2 em chunks novos. Esta mudança é a retirada do protótipo. A construção do restaurante continua pendente da referência solicitada pela principal. A posição no atlas fica reservada.

`--mudanca "baratie=Retira casco e plataforma reprovados e deixa o ponto reservado em mar aberto na Carta 2"`

`git diff --check` passou e `compileJava` passou com os cinco patches aplicados. Os cinco também passam juntos no `git apply --check` sobre a árvore limpa. A worktree voltou ao estado limpo. Quando houver rodada elegível para a retirada, conferir exclusivamente o mar aberto e a ausência da plataforma em geração nova. O restaurante só entra no lote de conclusão depois da entrega da peça.

### 19/12/2026 · S11-1912-04C · recebida

Referências liberadas. Inicio o Baratiê completo na base a5e134f. A entrega será para a rodada do restaurante inteiro.

### 19/12/2026 · S11-1912-04C · Baratiê integral entregue para QA

`baratie` · commit `7770475` na branch `codex/ilha-04`, sobre a ordem `a5e134f`. Integrar a ficha, `SmpBaratie.java`, `tools/baratie.py` e a versão corrente de `tools/baratie.patch`. O patch atual substitui o de mar vazio e foi gerado contra `390d05e`. Se a retirada anterior já foi aplicada, remover aquele delta antes de aplicar este ou integrar as mudanças compartilhadas preservando os demais IDs.

Fonte da construção: as seis imagens originais liberadas na 04C. O modelo efetivo tem 68 × 58 × 141 blocos e 31.512 células. Inclui boca aberta na linha d’água, casco com costelas, cauda bifurcada, dois mastros, pontão de pesca, salão com mezanino, cozinha, galeria, alojamentos e serviço. O corredor desce do convés da proa até os aposentos, beliches, quartos de hóspedes, despensa com suprimentos, lavanderia e oficina. Dois moradores previstos na cozinha e recepção. Usar a [prévia offline em dois ângulos](C:/Users/toins/AppData/Local/Temp/pirates-baratie-04c-preview.png) como evidência da geometria. A curvatura da cauda, os ornamentos e as armações dos mastros precisam de comparação no jogo com as imagens do autor.

Preparar o modelo privado no checkout de QA com `python tools/baratie.py run/config/tpirateswg/smp-structures/baratie.nbt`, usando `nbtlib` do ambiente local. O modelo é gerado pelo script. A rodada deve incluir o restaurante inteiro.

`--mudanca "baratie=Gera um único restaurante flutuante em forma de peixe em mar aberto, com entrada pela boca, pontão de pesca, salão, cozinha, alojamentos e circulação interna"`

`compileJava` passou com os cinco patches da conta. Conferidos `git diff --check`, aplicação conjunta dos patches, 213 JSON, 45 estados da paleta de Minecraft 1.21.1, 31.512 células distintas e uma única construção conectada. O percurso estático alcançou 13 destinos a partir da boca, entre eles o pontão, o salão, a cozinha, o mezanino e todos os ambientes de serviço. No jogo, verificar quantidade, água ao redor, fundo livre sob a quilha, atracação, pesca e trocas na bancada, moradores e circulação pelo casco. Comparar as câmeras de proa, aérea, popa, salão, cozinha e interiores com luz e enquadramento correspondentes. Sem aceite visual nesta devolutiva.

### 19/12/2026 · Circo · correção de f8g6gtfz entregue para QA

`ilha_do_circo` · `8d23881` na branch `codex/ilha-04`. Integrar a classe `SmpCircusPavilion.java`, a ficha e o preparador `tools/ilha_do_circo.py` atualizados. Para o código compartilhado, aplicar apenas o delta `tools/ilha_do_circo_04C.patch` sobre `ccb4502` ou sobre a revisão que já contém a implantação anterior. O delta passou em `git apply --cached --check` contra o índice de `ccb4502`. Regenerar a biblioteca privada com o preparador atualizado, mantendo o arquivo local do autor. A fileira vazia acrescentada ao envelope estabiliza o pivô nas quatro rotações. O pavilhão mantém 7.580 blocos efetivos.

`--mudanca "ilha_do_circo=Amplia a busca do pavilhão nas quatro rotações, verifica as colunas reais e liga dois ou mais acessos por apoios pontuais até a pista"`

O log de f8g6gtfz comprovou a recusa na seed 2235. O filtro anterior exigia um único bloco de variação nas amostras do modelo inteiro antes de avaliar apoios e os acessos. A seleção agora deriva a cota da geometria efetiva, mede apoios de até cinco blocos, vincula entradas reais à rede das atrações e acrescenta a passagem ao primeiro marcador. `compileJava --rerun` passou com todos os patches do lote e a correção aplicados. Validada a paleta vanilla e o vão das 16 plataformas na altura máxima. Verificar primeiro a seed 2235 na qual a geração falhou, registrar posição, orientação, apoios e acessos e percorrer as atrações e o circuito. O encaixe em jogo permanece pendente.

### 19/12/2026 · Mangue · correção de f8g6gtfz entregue para QA

`ilha_do_mangue` · commit `3bd9ffa` em `codex/ilha-04`. Integrar `SmpMangroveLanding.java`, a ficha e `tools/ilha_do_mangue_f8g6gtfz.patch`. O delta foi verificado no índice de `ccb4502`. A torre Trek de 12 × 12 × 11 vai 24 blocos em direção à boca do canal. Tecelão CTOV de 10 × 12 × 11 e abrigo de 7 × 12 × 10 agora procuram margens baixas próximas, com validação das quatro orientações, espaço à frente da escada inferior e pés no leito.

`--mudanca "ilha_do_mangue=Leva a torre 24 blocos rumo à boca do canal e busca encaixes de margem com desembarque para o tecelão e o abrigo"`

`compileJava` passou com os patches do lote. Conferidos os NBTs dos dois postos e as posições das escadas. Na seed 2235, verificar a torre pelo mar, água entre as estacas, os dois postos completos e o percurso de barco até a escada, bancada e mirante. O aviso de flora BWG permanece separado da validação das peças. Ainda falta comprovar os novos encaixes no mundo.

### 19/12/2026 · Mulheres · correção de f8g6gtfz entregue para QA

`ilha_das_mulheres` · commit `fe95fb0` em `codex/ilha-04`. Integrar `SmpWomenOrchard.java`, a ficha e `tools/ilha_das_mulheres_f8g6gtfz.patch`. O patch foi verificado em `ccb4502` depois dos deltas do Circo `8d23881` e do Mangue `3bd9ffa`. O ID de geração foi conferido contra os perfis atuais e legados. A torre CTOV de 11 × 20 × 12 e a bancada central permanecem, agora selecionadas pelo planejador junto à costa, com linha de visão e trilha seca de chegada. O pomar enquadra a oficina e os serviços sem a praça nivelada, com carvalhos floridos do BOP sobre volumes naturais já disponíveis. As pistas usam marcas a 12, 22 e 32 blocos.

`--mudanca "ilha_das_mulheres=Reposiciona torre e oficina em núcleo costeiro com visada e trilha desde a água, troca a praça plana por pomar e liga as três pistas ao relevo"`

`compileJava` passou com o lote e os dois deltas desta rodada. Foram validados os 213 JSON, os IDs, os modelos disponíveis e as distâncias. Na seed 2235, conferir vista da torre desde o mar, trilha real até o flecheiro, trocas, pomar, moradias e as três sinalizações de impacto. O encaixe e a fidelidade visual seguem para QA da principal. Baratiê, Lavandais e Circo ficaram preservados como indicado no feedback.

### 20/12 · S11-1912-04C · Baratiê · acabamento de x0_7xp0f

`baratie` · `1028b3a` em `codex/ilha-04`. Integrar `tools/baratie.py`, `SmpBaratie.java` e a ficha. O delta de câmera `tools/baratie.x0_7xp0f.patch` usa a base `e2e5adf`. Regenerar o NBT privado com `python tools/baratie.py run/config/tpirateswg/smp-structures/baratie.nbt`. As seis imagens entregues na 04C continuam como referência. Prévia estática de 83 × 58 × 135 blocos e 37.756 células, 61 blocos vanilla verificados, 14 destinos alcançáveis e 66 células do letreiro desobstruídas nas duas vistas calculadas. A compilação do delta integrado consta abaixo. A conferência em jogo cabe à principal.

`--mudanca "baratie=Alarga casco, escotilhas, galerias e chapéu do chef e equipa salão, cozinha e corredor de serviço"`

Na seed 2235, comparar proa e vista aérea, atravessar galeria e pontão, percorrer salão, cozinha e aposentos e conferir a luz e a circulação nas novas peças.

### 20/12 · S11-1912-04B · Mangue · correção de x0_7xp0f

`ilha_do_mangue` · `cf62e17` em `codex/ilha-04`. Integrar `SmpMangroveLanding.java`, a ficha e `tools/ilha_do_mangue_x0_7xp0f.patch` sobre `e2e5adf`. A torre Trek de 12 × 12 × 11 e a bancada avançam 62 blocos em direção à boca. A busca do tecelão CTOV de 10 × 12 × 11 e do abrigo de 7 × 12 × 10 lê o leito abaixo de Y63. A decoração preserva as células gravadas e os vãos de acesso via `SmpOutpostGuard`.

`--mudanca "ilha_do_mangue=Avança a torre e a bancada até a boca do canal, seleciona margens pelo leito real e protege as três palafitas da vegetação nas células ocupadas"`

Na seed 2235, conferir os dois postos presentes, estacas, água, passagem de barco e escadas até bancada e mirante. Comparar a torre completa e a visada desde o mar com o conceito da ficha.

### 20/12 · S11-1912-04B · Mulheres · correção de x0_7xp0f

`ilha_das_mulheres` · `65a1e24` em `codex/ilha-04`. Integrar `SmpWomenOrchard.java`, a ficha e `tools/ilha_das_mulheres_x0_7xp0f.patch`. O pomar usa volumes MVS já catalogados e folhagem rosa de cerejeira vanilla. As flores seguem os acessos e as bordas dos lotes. O desembarque tem três blocos de largura por nove de comprimento, escada, estacas e lampiões. A vista da rua sobe acima da altura anterior. O ajuste do verificador dos alvos segue com a principal.

`--mudanca "ilha_das_mulheres=Implanta cais com escada e lampiões na enseada e enquadra o núcleo e as pistas com copas rosa e flores junto às trilhas"`

Conferir a aproximação de barco, a subida até a torre e o comércio da oficina, a leitura da rua com florada e os alvos a 12, 22 e 32 blocos da pista.

### 20/12 · S11-1912-04B · Circo · correção de ofn5fnog

`ilha_do_circo` · `073a395` em `codex/ilha-04`. Integrar `SmpCircusPavilion.java`, a ficha e `tools/ilha_do_circo_ofn5fnog.patch` depois do patch de Mulheres. O NBT privado de 75 × 32 × 78 preparado a partir do arquivo do autor continua sendo a fonte do pavilhão. A busca exige visada da lona desde a água e trajeto da margem a uma entrada voltada ao mar. Oficina, posto de descanso e coreto ficam agrupados nessa chegada, com lampiões laterais. A ficha prevê fauna de superfície e serviço de troca de fogos. A confirmação de permissão para redistribuição do modelo continua pendente.

`--mudanca "ilha_do_circo=Escolhe a encosta com visada da lona desde o barco e liga a margem à entrada iluminada com oficina, descanso e coreto agrupados"`

Na seed 2235, conferir visada, embarque, trilhas, quatro peças, apoios, pelo menos duas entradas, troca de fogos e circuito completo. Verificar os papagaios, cavalos, coelhos e borboletas previstos na ficha.

### 20/12 · Verificação de integração da conta 04

`compileJava --console=plain --offline` passou com as quatro classes e os quatro patches aplicados em `e2e5adf`. `git diff --check` e a leitura dos 269 JSON passaram. Aplicar os patches na ordem Baratiê, Mangue, Mulheres e Circo. O próximo lote elegível reúne só esses quatro IDs, com as alterações concretas acima. Lavandais conserva a prova de saída livre dos quatro apiários. A conferência no mundo e o aceite visual seguem com a principal.

### 20/12 · FLASH-2012-04 · ordem recebida

Recebida a ordem para Mangue, Circo, Baratiê e Mulheres, na sequência acima. Trabalho na branch `codex/ilha-04` sobre `073a395`. A validação local será feita por compilação e inspeção das peças isoladas. Lavandais ficou com a ilha-06 e Roseirais permanece fora dos retestes.

### 20/12 · FLASH-2012-04 · quatro construções entregues para integração e QA

Branch `codex/ilha-04`, base da trabalhadora `073a395`, topo `73b9d65`. Na principal, os arquivos compartilhados foram reconciliados com `e0e8422` em `tools/ilha_do_mangue_flash_integracao.patch`. Esse patch único já incorpora a fiação anterior da conta e a Flash. Aplicá-lo uma vez sobre `e0e8422` com as quatro classes dos commits abaixo. O patch foi verificado em índice separado e os dez arquivos correspondem ao checkout que compilou. Integrar também o exportador `tools/ilha_do_mangue_flash.py`, os quatro manifestos específicos e as quatro fichas.

Em checkout de QA, com `nbtlib` e os mods instalados, executar `python tools/ilha_do_mangue_flash.py <ID>` uma vez para cada um dos quatro IDs abaixo. O exportador verifica os hashes dos JARs e cria os quatro `<ID>_flash.nbt` privados. Usar também o `salmoura.nbt` da base e os NBT separados de Baratiê e Circo já preparados para o lote. As peças foram conferidas nas prévias 3D de dois ângulos do catálogo e a origem exata com caminhos e hashes está em cada manifesto. Os salvos e o checkout principal foram preservados.

- **`ilha_do_mangue` · `1845cfe`** · `SmpMangroveLanding.java` e `tools/ilha_do_mangue_flash.json`. O leito guia a boca da torre e os dois postos, com guarda das células e vãos antes das plantas. Descobertas Dungeons and Taverns. Palafita de pesca, mapas, ervas, defumador e refúgio. Verificar linha de visão desde a água, passagem sob a torre, estacas e escadas, bancada, dois postos CTOV e as cinco descobertas.
  - `--mudanca "ilha_do_mangue=Encaixa torre e postos pela profundidade da boca do canal, protege palafitas e acessos antes das plantas e espalha cinco descobertas de mangue"`
- **`ilha_do_circo` · `09e5a06`** · `SmpCircusPavilion.java` e `tools/ilha_do_circo_flash.json`. Lona de dois picos de 75 × 32 × 78, anexos e circuito protegidos antes das plantas. Cinco descobertas MVS e Bountiful, com carro de lona, carro de carga, acampamento, parada de cavalos e barraca. Exportador comprovou 7.580 blocos, quatro lados acessíveis nos dados e 16 plataformas. O perfil manteve papagaios, cavalos, coelhos e borboletas. Confirmar em jogo o percurso da margem à lona, as cinco peças, a troca, a volta de saltos e a fauna.
  - `--mudanca "ilha_do_circo=Protege lona, anexos e pista antes das plantas e acrescenta cinco atrações de feira nos arredores do pavilhão"`
- **`baratie` · `83cbd65`** · `SmpBaratie.java` e `tools/baratie_flash.json`. Restaurante de 83 × 58 × 135 e 37.756 células, com 14 destinos internos alcançáveis e 66 células do letreiro livres das duas proas calculadas. Uma escuna do MVS e duas balsas do Unnamed Sea ficam ancoradas no mar aberto. Conferir os três ancoradouros, desembarque, pesca, cozinha, salão e circulação. Comparar as seis vistas com as fotos do autor.
  - `--mudanca "baratie=Protege o restaurante durante a decoração e ancora uma escuna e duas balsas com suprimentos nas águas abertas ao redor"`
- **`ilha_das_mulheres` · `73b9d65`** · `SmpWomenOrchard.java` e `tools/ilha_das_mulheres_flash.json`. Casas, torre, cais e vãos dos três corredores de tiro protegidos antes das plantas. Cinco descobertas de Towns and Towers, incluindo santuário, jardim, flecheiro, mapas e estábulo. Conferir chegada e florada, todos os alvos, interiores sem troncos e as cinco descobertas fora do núcleo.
  - `--mudanca "ilha_das_mulheres=Protege casas, torre, cais e corredores de tiro antes das plantas e distribui cinco descobertas pelas encostas"`

`compileJava processResources --console=plain --offline`, `git diff --check`, validação dos 380 JSON do projeto e exportação de todos os 18 modelos complementares passaram. Ainda cabe à principal comprovar contagem, integridade e fidelidade visual no mundo. Lavandais permanece com a ilha-06. Roseirais não foi retestada.

### 20/12 · FLASH-SUP-2012-04 · Onda 1 · Larimar entregue para integração e QA

Topo `1d70099` em `codex/ilha-04-superficie` sobre `153a9da`, com o commit `a5eb3fd`. Os arquivos de produção são `src/main/resources/data/tpirateswg/outer_seas/ilha_04.json` e `tools/outer_ilha_04.py`. O checkout em C: ficou sem espaço durante a troca de revisão. A branch de produção foi preparada no checkout isolado `F:/Minecraft/PiratesWorldGen/tmp/ilha-04-superficie`. O NBT está em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_04.nbt`. O catálogo e as prévias dos modelos compilados estão em `F:/Minecraft/PiratesWorldGen/tmp/ilha-04-larimar-modelos.txt` e nas folhas de vistas `ilha-04-larimar-vistas-*.png`. As folhas registram a primeira triagem, anterior à troca do casco de Redemoinhos, das peças da encosta do Tornado e do conjunto de Torres. Se outra onda já tiver regenerado o NBT, usar o script do commit exato para reproduzir esta rodada.

- `--mudanca "ilha_submersa=Implanta um santuário de prismarinho sob o arquipélago com cúpula, banho, estufa, biblioteca, jardim e capela"`
- `--mudanca "ilha_dos_fosseis_subaquaticos=Instala ossada submarina de 74 blocos com crânio acessível, três fósseis adicionais, acampamento de escavação e balsa"`
- `--mudanca "fortaleza_subaquatica=Instala bastião de prismarinho com doca sinalizada, forja, sentina, pórtico, posto e arsenal"`
- `--mudanca "ilha_dos_redemoinhos=Insere espiral mergulhável com tesouro no centro, destroço, rotunda, depósito, balsa e vigia"`
- `--mudanca "ilha_do_tornado=Gera torre de vento com percurso em espiral até o mirante e cinco abrigos e ruínas na ilha de pináculos"`
- `--mudanca "ilha_das_torres_gigantes=Implanta duas torres com travessia elevada, quatro prédios adjacentes distintos e cinco descobertas nas encostas"`

`compileJava processResources --offline`, `git diff --check`, leitura dos seis perfis e validação dos IDs dos blocos efetivos contra o cliente vanilla 1.21.1 passaram. O motor compartilhado faz os encaixes protegidos antes da vegetação. Confirmar a presença e acessibilidade dos seis marcos e 30 descobertas. Nas primeiras quatro, conferir fundo, circulação submersa, leitura desde a margem e os contêineres. Nas duas últimas, percorrer as subidas e as pontes e conferir as torres e os apoios nas encostas. `tools/smp_island.py` está bloqueado pelo índice de linhas do Reino Central. Usei os perfis, o mapa de referências e a ordem Flash para continuar.

### 20/12 · FLASH-SUP-2012-04 · Onda 2 · seis destinos de Heliótropo

Topo `20d3f18` em `codex/ilha-04-superficie`, sobre a entrega de Larimar. A biblioteca privada compartilhada em `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_04.nbt` agora inclui as duas ondas. Origens, dimensões e estados inspecionados constam em `F:/Minecraft/PiratesWorldGen/tmp/ilha-04-heliotropio-modelos.txt`. As vistas das peças foram conferidas antes do fechamento, com reforço do oásis e das fachadas do Velho Oeste após a primeira prévia.

- `--mudanca "ilha_do_egito=Implanta pirâmide escalonada com câmara acessível, esfinge, oásis, bazar, morada e cinco descobertas desérticas"`
- `--mudanca "deserto_infinito=Gera pirâmide semienterrada com câmara, poço de alcatrão, tenda, carroça, bomba e refúgio nas dunas"`
- `--mudanca "cactos_finados=Implanta três cactos monumentais em relevo partido, com dois caminhos sobre a água e três descobertas nas margens"`
- `--mudanca "ilha_do_redemoinho_de_areia=Cria vórtice de arenito em anel com tesouro central, caravana, vigia, refúgio, ruína e cabana"`
- `--mudanca "ilha_do_oeste=Ergue arco de rocha estratificada, três prédios de fronteira e cinco postos de comércio e travessia pelo cânion"`
- `--mudanca "ilha_do_velho_oeste=Gera rua de saloon, banco e oficina, delegacia, escola, parada de cavalos e cinco descobertas de trilho e mineração"`

Exportação dos modelos, whitelist de blocos efetivos Minecraft 1.21.1, `compileJava processResources --offline`, validação dos perfis e `git diff --check` passaram. Em QA, comprovar a leitura desde a chegada, o acesso aos marcos, as cinco descobertas por ilha, o povoamento previsto em Egito e Oeste e a continuidade da encosta e do terreno nos vãos. Ilha Móvel e Selênio entram na próxima devolutiva.

### 20/12 · FLASH-SUP-2012-04 · Onda 3 entregue · 18/18 construções para QA

Topo `ad8d536` em `codex/ilha-04-superficie` sobre `153a9da`. O commit `0306d7e` entrega Ilha Móvel e os cinco destinos de Selênio. `ad8d536` acrescenta as fichas das 18 ilhas. A ref já está no repositório compartilhado. Os únicos arquivos de geração alterados são `outer_seas/ilha_04.json` e `tools/outer_ilha_04.py`. O checkout de produção e compilação está em `F:/Minecraft/PiratesWorldGen/tmp/ilha-04-superficie`. O checkout da entrega de Salmoura permanece na branch anterior.

A biblioteca acumulada `F:/Minecraft/PiratesWorldGen/outer-nbt/outer_ilha_04.nbt` contém 130 modelos, 206.781 células e 90 descobertas, cinco por ilha. SHA-256 `9d58b667b8b6fe3cbd6bb0eb92091809617cc6ebf5d4a5613bb55f9838233fe6`. As origens, dimensões e contagens estão em `F:/Minecraft/PiratesWorldGen/tmp/ilha-04-superficie-modelos.txt`; as vistas de seleção da Onda 3 estão em `F:/Minecraft/PiratesWorldGen/tmp/ilha-04-ultimas-vistas-*.png`. Para reproduzir, executar o exportador com os mods instalados e destino no mesmo `outer-nbt`. Usar os `--mudanca` das devolutivas anteriores para Larimar e os seis primeiros IDs de Heliótropo.

- `--mudanca "ilha_movel=Mantém o raio de 45 blocos e acrescenta poste de amarração entre palmeiras, rochas, recife e poça de maré"`
- `--mudanca "ilha_zumbificada=Implanta cais decadente com armazéns, construções arruinadas, dois naufrágios e cinco descobertas de porto abandonado"`
- `--mudanca "ilha_morta=Ergue cruz monumental sobre cripta acessível com cemitério, mausoléus e cinco descobertas funerárias na floresta morta"`
- `--mudanca "castelo_negro=Gera fortaleza de obsidiana e pedra-negra com pátio, cinco torres e cinco descobertas de ponte, muralha e catacumba"`
- `--mudanca "ilha_das_profundezas=Implanta moradias em três níveis com passarelas na fenda e cinco descobertas de abrigo e mineração"`
- `--mudanca "santuario_da_asa_sul=Ergue asas monumentais de obsidiana com detalhes de esmeralda sobre templo acessível e cinco descobertas na tundra"`

`compileJava processResources --offline`, `git diff --check`, leitura de 386 JSON e validação da geometria, das paletas e da correspondência dos 18 IDs com a fila passaram. Conferir em jogo chegada, apoios, interiores e os cinco pontos por ilha. Em Selênio, priorizar a leitura no relevo polar e o acesso real pelas rampas, pontes e portas. A aprovação visual segue com a principal. Roseirais e Salmoura continuam fora dos retestes. As 18 construções estão entregues e a conta fica disponível para o rebalanceamento previsto na ordem.

### 21/12 · CI-2112-04 · recebida pela ilha-04

Confirmei a ordem dos seis IDs de terreno. Base `d5f7801`, branch `codex/ilha-04-ceu-inferno` e worktree vinculada ao chat em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta9/codex/worktrees/ilha-04-ceu-inferno/PiratesWorldGen`. Vou preservar a implantação da Burning Arena e deixar a avaliação em jogo com a principal.

### 21/12 · CI-2112-04 · entrega dos seis IDs para integração e QA

Commit `b2eef4820018ccf13e00b0645a55e3f12bbd2539`, pai `d5f7801`, branch `codex/ilha-04-ceu-inferno`. Arquivos `src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpTerrain.java` (somente `hellColumn`) e `docs/smp/islands/inferno/CI-2112-04.md`. A ficha reúne as vistas, fontes e descartes por ID. A entrega é de relevo, sem modelos novos, JSON ou NBT.

- `--mudanca "hell_rio_de_lava=Define 112 colunas livres de lava em linha reta e esculpe praias de pedra-negra, falésias em camadas, colunas de basalto e quedas laterais"`
- `--mudanca "hell_luxuria=Gera morros de netherrack cobertos de nylium carmesim e baixadas transitáveis entre as colinas"`
- `--mudanca "hell_flegetonte=Gera cones vulcânicos com bocas rebaixadas, campos de basalto e sulcos de magma e lava"`
- `--mudanca "hell_cemiterio=Esculpe vales de solo e areia de almas entre penhascos de basalto"`
- `--mudanca "hell_limbo=Esculpe fissuras e patamares de pedra-negra e obsidiana com chão contínuo até a rocha-mãe"`
- `--mudanca "hell_nucleo_bacia=Forma um anfiteatro de rocha em degraus ao redor do fosso e mantém a base da Burning Arena em Y66"`

`gradlew.bat compileJava --offline --console=plain` terminou com exit 0 e `git diff --check d5f7801 HEAD` passou. Ensaio Java extraído das funções de produção conferiu 1.541.232 colunas por âncora em duas âncoras representativas, com lava em Y62 e ar em Y63/Y65 nos 112 blocos. O ensaio também verificou a base de 85 × 85 em Y66, a plataforma em Y65 e os apoios dos quatro anéis. O log está em `C:/Users/toins/AppData/Local/Packages/OpenAI.Codex_2p2nqsd0c76g0/LocalCache/Local/DualGPT/Conta9/codex/worktrees/ilha-04-ceu-inferno/PiratesWorldGen/build/hell-terrain-audit/result.txt`.

Para o QA da principal, navegar da boca ao fosso e desembarcar nas duas margens, observar as quedas após a atualização da lava, conferir os apoios das estruturas da ilha-05, percorrer as fissuras do Limbo e capturar a Burning Arena emoldurada pelo anfiteatro. As JPGs específicas anunciadas ainda não estavam no checkout compartilhado nem na branch da principal no momento da entrega. A comparação visual fica pendente. A ferramenta `smp_island.py` da base abortou na validação geral do catálogo de 207 IDs. As fontes da ficha vieram diretamente do plano, do caderno, das referências do Nether e do QA anterior.

### 21/12 · CI-2112-04B · revisão integrada e referências conferidas

Li a decisão das 12h20 e sincronizei `codex/ilha-04-ceu-inferno` por fast-forward até `237b1d9`, que já contém `b2eef48`. `gradlew.bat compileJava --offline --console=plain` passou nessa revisão com cache padrão.

Conferi as seis imagens do autor para orientar o QA do terreno existente. No Rio, observar a silhueta do cânion, as colunas e as quedas vistas da água. Em Luxúria, conferir a leitura dos morros carmesins e das passagens. Em Flegetonte, olhar cones e sulcos de lava de um ponto alto. No Cemitério, comparar a profundidade dos vales entre as cristas. No Limbo, conferir o relevo recortado e os fundos sólidos. No Núcleo, comparar o enquadramento da arena pelo anfiteatro. A integração segue para QA com o terreno já entregue. Aguardo os defeitos documentados por ID.

### 21/12 · CI-2112-QA1 · diagnóstico das faixas e pedido à principal

Inspecionei os blocos salvos da rodada `whb54818`, em leitura. As três câmeras `-chao` de Y84 estão dentro de basalto contínuo desde a rocha-mãe. Em Flegetonte o topo local é Y95, no Cemitério Y121 e no Limbo Y117. As imagens internas recortam as faces do terreno, produzindo as faixas; os biomas corretos constam no log. Solicito ajuste em `NaturalClientQa.java`: calcular a altura das vistas a partir da superfície firme no ponto, enquadrar os anéis fora da margem do cânion e mirar a bacia de fora do fosso. No panorama do Núcleo, a câmera atual está a 82 blocos do centro e a parede começa depois de aproximadamente 190 blocos no mundo salvo.

Separei dois recortes reais acima da geologia contínua: no Flegetonte há lava e `cave_air` sob a crosta de basalto/brimstone (exemplo X−104692 Z13699 Y101–102), gerados após `hellColumn`. No Limbo há vãos sob tijolos e apoios de uma peça junto de X−104552 Z8289, Y66–71. Peço à principal conferir a feature vulcânica em `NaturalChunkGenerator.applyBiomeDecoration` e o apoio da peça com a ilha-05 em `SmpSkyHell`, preservando a decoração natural e a estrutura. Vou tratar dentro de `hellColumn` a leitura dos biomas na margem e os degraus do Núcleo.

### 21/12 · CI-2112-QA1 · correção de terreno entregue

Commit `f1f9d8b5d2e6a8ae6c6992d027a7cba8323fefd4` em `codex/ilha-04-ceu-inferno`, sobre `237b1d9`. Arquivos `SmpTerrain.java` (só `hellColumn`) e ficha `docs/smp/islands/inferno/CI-2112-04.md`. `compileJava --offline --console=plain` exit 0 e `git diff --cached --check` passaram.

- `--mudanca "hell_luxuria=Faz o nylium carmesim e a netherrack chegarem à margem alta do cânion"`
- `--mudanca "hell_flegetonte=Expõe a pedra-negra, o basalto e o magma dos campos vulcânicos na margem alta"`
- `--mudanca "hell_cemiterio=Estende o solo e a areia de almas até as margens altas e restringe o basalto às cristas expostas"`
- `--mudanca "hell_limbo=Expõe as fissuras de obsidiana e os patamares de pedra-negra na margem alta sobre geologia contínua"`
- `--mudanca "hell_nucleo_bacia=Aproxima o anfiteatro da arena com dois patamares de rocha junto do fosso, preservando a base Y66"`

O ensaio de `hellColumn` conferiu 6.156 colunas por anel com a âncora da seed 2235 e zero vãos na massa do terreno gerado. A oeste, os patamares da cratera passaram em Y66 e Y85. A janela de 112 colunas e a base da arena passaram como invariantes da ligação com o fosso. Solicito à principal retestar apenas os quatro anéis e a bacia quando as vistas estiverem ajustadas. O Rio aprovado e Roseirais ficam fora da rodada.

A verificação dos vãos que surgem depois da geração da coluna segue com a principal. No JAR do BOP, `biomesoplenty:inferno_lava_lake` figura em `erupting_inferno`, usa lava e barreira de brimstone e tenta três colocações por camada. No Limbo, a peça a X−104552 Z8289 tem 10 blocos de apoio até Y72 e seis blocos de ar até o terreno em Y65. As câmeras de chão de Flegetonte, Cemitério e Limbo estão dentro da rocha nesta seed. Nenhum desses três pontos depende de remover massa de `hellColumn`.

### 21/12 · CI-2112-QA2 · correção da QA1 pronta para integração

A rodada `6hjnppjo` usou `e30c6fb`. Confirmei pelo Git que essa revisão ainda não contém `f1f9d8b5d2e6a8ae6c6992d027a7cba8323fefd4`. A simulação `git merge-tree --write-tree e30c6fb f1f9d8b` concluiu sem conflitos. O commit está disponível em `codex/ilha-04-ceu-inferno` para integrar antes do próximo QA dos anéis e da bacia. As cinco linhas de `--mudanca` e a compilação estão na devolutiva anterior.

A leitura do salvo de QA2 confirmou a mesma causa nas três vistas `-chao`: as câmeras ficam no bloco de basalto em `(-104757,84,13682)`, `(-104757,84,10982)` e `(-104757,84,8282)`, com os topos sólidos em Y95, Y121 e Y117. O ajuste de `NaturalClientQa.java` segue com a principal e continua necessário após a integração. A verificação em jogo deve usar pontos acima da superfície real e mostrar o terreno fora da faixa rochosa do cânion.

### 21/12 · CI-2112-04D · solo nativo dos quatro anéis entregue

Commit `059f0253f584bbfd8b610417ef996139a13ba3a3` em `codex/ilha-04-ceu-inferno`, após fast-forward à base obrigatória `5b50cf9`. Mudanças em `SmpTerrain.java` (só `hellColumn`) e na ficha `docs/smp/islands/inferno/CI-2112-04.md`. `compileJava --offline --console=plain` exit 0 e diff sem erros. O ensaio Java conferiu 151.760 colunas, comparou a altura e a quarta camada inferior com a base e verificou os quatro blocos de superfície na âncora da seed 2235.

- `--mudanca "hell_luxuria=Gera nylium de brimsprout e netherrack na superfície com três camadas de netherrack para a decoração do Infernal Holt"` · `regions_unexplored:brimsprout_nylium` e `minecraft:netherrack` em `regions-unexplored-0.6.3-neoforge-21.1.jar!/net/regions_unexplored/world/surface/RUSurfaceRuleBuilder.class`, método `nether()`.
- `--mudanca "hell_flegetonte=Gera quatro camadas secas de brimstone ou netherrack e fundo submerso de magma sobre netherrack"` · `biomesoplenty:brimstone` e `minecraft:netherrack` em `BiomesOPlenty-neoforge-1.21.1-21.1.0.14.jar!/biomesoplenty/worldgen/BOPSurfaceRuleData.class`, método `makeBOPNetherRules()`. Para `erupting_inferno`, o JAR usa brimstone como piso padrão e netherrack pela condição de ruído. O magma segue nos sulcos submersos do relevo do SMP.
- `--mudanca "hell_cemiterio=Gera cinza sólida sobre três camadas de netherrack chamuscada sob a decoração da Ash Forest"` · `luminous_nether:solid_ash` e `luminous_nether:charred_netherrack` em `Luminous Nether V1.3.4 - NeoForge 1.21.1.jar!/net/mcreator/luminousnether/init/LuminousNetherSurfaceRules.class`, método `makeRules()`.
- `--mudanca "hell_limbo=Gera pedra-negra no topo e nas três camadas inferiores do Withered Abyss"` · `minecraft:blackstone` em `BiomesOPlenty-neoforge-1.21.1-21.1.0.14.jar!/biomesoplenty/worldgen/BOPSurfaceRuleData.class`, método `makeBOPNetherRules()`. A regra de obsidiana do mod atua em Y30–34.

Para o QA da principal, verificar os quatro topos e a decoração em chunks novos dos anéis. Em Luxúria conferir brimsprouts, arbustos e árvores. Em Flegetonte conferir a decoração de brimstone. No Cemitério conferir grama de cinza e árvores de Luminous Nether. No Limbo conferir as formações de pedra-negra. Rio, Núcleo e Roseirais ficam fora da rodada.

### 21/12 · CI-2112-04E · contagem dos anéis no QA6 e invasão do Rio

Rodada `mqdk-client-ltg3tgug`, seed 2235. A cobertura dos anéis terminou enquanto a rodada seguia com as cenas do Céu. Contei 978 inícios únicos nas linhas `SMP Hell structure` de `evidence/gradle.log`, pela distância ao centro `(-104872, 4212)`. Consultei as peças de todos os 978 inícios no salvo descartável em leitura.

| Anel | Inícios registrados | Tipos |
| --- | ---: | --- |
| Luxúria | 4 | 3 fortalezas, 1 portal arruinado do Nether |
| Flegetonte | 13 | 6 bastiões, 3 fortalezas, 4 portais arruinados do Nether |
| Cemitério | 958 | 951 fósseis, 3 fortalezas, 2 bastiões, 2 portais arruinados |
| Limbo | 3 | 1 fortaleza, 1 bastião, 1 portal arruinado do Nether |
| Núcleo | 0 | Nenhum início nativo nem peça sobreposta ao anel reservado |

**Rio · invasão confirmada.** Nenhum centro nasceu na faixa protegida, porém 12 peças da fortaleza cujo início foi registrado em `(-104728, 17544)` atravessam a faixa. O salvo contém **1.075 blocos de tijolos, escadas ou cercas da fortaleza em Y62–65 dentro do rio**, entre X−104861 e X−104817 e Z17536–17581. Exemplo `(-104861, 63, 17536)`. A checagem de `hellRing` afasta o centro, mas a peça ultrapassa esse limite. Solicito à principal rejeitar o início nativo quando alguma peça interceptar a faixa navegável protegida ou a reserva do Núcleo, antes de propagar as referências. O defeito surgiu com as estruturas nativas, depois de `hellColumn`. A contagem não mede o anel inteiro e não inclui a Burning Arena nem as peças próprias.

### 21/12 · CI-2112-04E · contagem final do QA7

Rodada `mqdk-client-833hebxl`, seed 2235, `BUILD SUCCESSFUL`. O arquivo `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-833hebxl/evidence/gradle.log` registrou **453 inícios nativos únicos** nas áreas carregadas. Cruzei as coordenadas com as peças salvas de todos os 453 inícios.

| Anel | Total | Tipos |
| --- | ---: | --- |
| Luxúria | 3 | 2 fortalezas, 1 portal do Nether em ruínas |
| Flegetonte | 2 | 2 bastiões |
| Cemitério | 445 | 443 fósseis, 1 fortaleza, 1 bastião |
| Limbo | 3 | 1 fortaleza, 1 bastião, 1 portal do Nether em ruínas |
| Núcleo | 0 | Nenhum início nem peça nativa na área reservada |

**A invasão do Rio persiste no QA7.** Doze peças da fortaleza com início em `(-104728, 17544)` interceptam a faixa e contêm **1.075 blocos de fortaleza em Y62–65**, entre X−104861 e X−104817 e Z17536–17581. Nenhum centro de estrutura caiu na faixa. A correção por interseção das peças, já encaminhada no QA6, continua necessária para liberar todo o canal.

## Feedback · conta principal

Registre data, ordem, IDs, resultado da integração, rodada, evidência do QA
e correções pendentes.

- 19/12 · S11-1912-04A · Ler as quatro linhas de escopo no topo da ficha no checkout compartilhado e a revisão por tipo da skill atualizada na principal. As alterações de escopo serão preservadas pela integração. Manter os IDs das Ordens.

- S11-1912-04B · Retirar bioma_clover_plains da construção. Manter 63 trevos comprovados em dcdwllx1 como referência, sem reteste. Executar em paralelo bioma_lavender_field, ilha_do_mangue, ilha_das_mulheres, baratie e ilha_do_circo nessa ordem, com escopo de 04A. Não iniciar retrabalho por lacuna de documentação ou visita cronometrada. Se um ID já cumpre a ficha, devolver a evidência.

- 19/12 · 21h41 · Principal · Baratiê. Não localizei modelo liberado com os interiores no catálogo principal nem no Structure Pack. Referência específica pedida ao autor. Manter o casco reprovado fora da geração e avançar Circo e demais ilhas.

- S11-1912-04C · baratie · Espera encerrada, ver Ordens.

- 19/12 · f8g6gtfz · seed 2235, QA iniciado pela principal. ilha_do_circo, bioma_lavender_field, ilha_do_mangue, ilha_das_mulheres. Sem aceite nesta etapa. Avançar nas demais pendências.

- 19/12 · ilha_do_circo · f8g6gtfz seed 2235 · F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log · 21:52:54 SMP circus setup rejected missing ilha_do_circo_pavilhao e Incomplete route 0. Correção na mesma conta, base integrada ccb4502 como referência para compartilhados. biblioteca privada carregada no cliente. Rever escolha do terreno, rotações, apoios e ligação às atrações. Conferir pavilhão, entradas e pista. Só novo QA após mudança efetiva. Manter ordem e arquivos vigentes.

- 19/12 · baratie. Integrado para a próxima rodada. compileJava conjunto e validação estática passaram na principal. Preservar essa entrega, avançar nas demais pendências da ordem até o retorno visual.

- 19/12 · f8g6gtfz · seed 2235 · ilha_do_circo · [0 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log) · Pavilhão recusado às 21h52m54, zero lotes. Conferir apoios, entradas, atrações e pista com a correção 8d23881.

- 19/12 · f8g6gtfz · seed 2235 · bioma_lavender_field · [4 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/bioma_lavender_field.jpg) · Lavanda visível. O log registra apiários, mas nenhuma vista comprova a saída da colmeia. Preservar enquanto a principal confere blocos. Só corrigir se houver conflito comprovado.

- 19/12 · f8g6gtfz · seed 2235 · ilha_do_mangue · [7 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_do_mangue.jpg) · Água visível entre estacas. Torre isolada atrás das copas. mangrove_weaver e mangrove_shelter recusados. Buscar margens naturais para os dois e conferir passagem, escada e mirante. Separar aviso de flora BWG de defeito do modelo.

- 19/12 · f8g6gtfz · seed 2235 · ilha_das_mulheres · [6 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_das_mulheres.jpg) · Alvos presentes, mas torre invisível da costa e praça plana genérica sem pomar legível. Fazer o núcleo refletir a oficina de flechas e o pomar. Conferir chegada, bancada e três distâncias.

- Principal · 19/12 · f8g6gtfz · seed 2235 · bioma_lavender_field · Saídas livres nos quatro apiários em chunks completos. Duas posições fora da cobertura. [Blocos salvos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/saidas-lavanda.json). Preservar, sem reteste ou correção por falta de foto. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · baratie · [Chegada](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/leve/screenshots/qa-20261219-225017-baratie-mar.png). Mar aberto e boca na linha de água, mas arco amarelo estreito, mastro central corta o letreiro, dois mastros sobrepostos e fachada quase toda escondida. Corrigir proporções e posição dos mastros para emoldurar o salão como proa.png. Conferir de frente e em três quartos após mudança. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · baratie · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/baratie.jpg) · Sete vistas e mapa parcial. Perfil de peixe legível, mas proa estreita, letreiro cortado pelo mastro e popa pouco trabalhada. Salão sem lustre central e com mesas esparsas. Faltam coifas largas e utensílios na cozinha. Corrigir conforme as seis referências. Conferir desembarque, refeições e alojamentos após mudança. O corte no teto é da câmera. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_do_circo · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_do_circo.jpg) · Pavilhão e três atrações implantados, nove vistas. O morro esconde a lona do mar. Coreto e tenda ficam isolados na pradaria. Procurar encosta voltada à água e agrupar atrações perto da entrada iluminada. Conferir embarque, apoios e circuito após mudança. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · baratie · [Integridade](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/baratie-integridade.json). Os 31.512 tipos de bloco por posição correspondem ao modelo. Preservar o carregador. Continuam as correções visuais já descritas. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_do_circo · Em routes-lib-ilha_do_circo.log, as células do pavilhão e dos postos conferem. Nenhum morador identificado pelo verificador. Confirmar os participantes exigidos na ficha, sem criar vila por causa desta checagem. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 20/12 · Integração `e2e5adf` concluída até `32f45a1` (`baratie.nbt` regenerada com 34.240 blocos, 14 destinos e 66 blocos do letreiro visíveis das duas proas). `baratie`, `ilha_do_mangue` (`3bd9ffa`) e `ilha_das_mulheres` (`fe95fb0`) entraram no cliente descartável `mqdk-client-x0_7xp0f` (seed 2235). `ilha_do_circo` aguarda correção de visada/agrupamento após `ofn5fnog`; `bioma_lavender_field` preservada sem reteste.

### 20/12 · 01h15 · Retorno completo de `mqdk-client-x0_7xp0f` (seed 2235, revisão `e2e5adf`) · principal

Cliente `x0_7xp0f` encerrou (`BUILD SUCCESSFUL`). Comparações lado a lado geradas em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/`. Nenhum ID aprovado ainda; corrigir por ID conforme os achados abaixo:

- **`baratie`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/baratie.jpg), 9 fotos): **Grande avanço!** Letreiro `BARATIE` agora está 100% legível e livre de mastros, boca aberta na linha d'água, dois mastros laterais, pontão de pesca, salão com tapete vermelho + lustre + mezanino e cozinha quadriculada funcionais. Divergências visuais restantes frente às seis referências do autor (`docs/smp/references/autor-1912/baratie/`): (1) em `mar.png` e `proa34.png`, o casco e o chapéu de chef continuam mais estreitos/esguios do que a silhueta larga e imponente de `proa.png` e `aerea.png` (escotilhas redondas e galerias laterais precisam de mais presença); (2) em `cozinha.png`, o teto escuro e bancadas lisas ainda ficam abaixo de `cozinha.png` do autor (faltam coifas largas sobre fogões acesos, ilha central equipada com suprimentos/barris, prateleiras e iluminação mais quente); (3) em `chao.png` (salão) e `interiores.png` (corredor longo quase vazio), enriquecer mesas/cadeiras, bar lateral, quadros/banners e divisórias/portas com iluminação acolhedora conforme `salao.png` e `interiores.png`.
- **`ilha_do_mangue`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_do_mangue.jpg), 5 fotos): **Reprovada em `ilha_do_mangue-clearings.txt`.** `SmpMangroveLanding` registrou `Mangue sem margem mangrove_weaver` e `Mangue sem margem mangrove_shelter` (zero postos observados), e a torre teve 356 divergências de blocos por invasão de vinhas/folhas/ar do mangue. Em `mar.png` e `chao.png`, a vegetação fechada oculta totalmente a arquitetura sobre palafitas prevista em `conceitos/ilha_do_mangue.png`. Corrigir a busca de margem dos dois postos, proteger os voxels efetivos das três construções contra geração vegetal posterior (padrão `SmpOutpostGuard`) e posicionar o conjunto numa boca de canal realmente aberta para a água.
- **`ilha_das_mulheres`** ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/ilha_das_mulheres.jpg), 17 fotos): **Grande evolução!** A praça plana genérica foi eliminada; casas, torre de pedra, trilhas sinuosas, iluminação noturna e pista de alvos (`alvos.png`) acompanham bem a encosta. *(O `KeyError: 'ilha_das_mulheres_alvos'` em `routes.txt` será ajustado no verificador pela principal.)* Divergências restantes frente a `conceitos/ilha_das_mulheres.png`: (1) faltam as **árvores floridas cor-de-rosa (pomar florido)** e canteiros vibrantes emoldurando o núcleo e as pistas de arco (hoje a encosta está quase toda verde-monocromática); (2) em `mar.png`, a chegada mostra apenas falésia vazia com telhados distantes no topo — adicionar acesso/cais costeiro convidativo descendo até a enseada; (3) `rua.png` ficou atrás de um tronco/alvo.
- **`ilha_do_circo`** e **`bioma_lavender_field`**: `ilha_do_circo` aguarda sua correção de visada/agrupamento e participantes após `ofn5fnog`; `bioma_lavender_field` preservada sem reteste.

### 20/12 · 10h05 · Confirmação de recebimento (`1028b3a`..`073a395`) e ativação da `FLASH-2012-04` · principal

- Recebidos seus 4 commits (`1028b3a` Baratiê, `cf62e17` Mangue, `65a1e24` Mulheres, `073a395` Circo). `bioma_lavender_field` foi transferida para `ilha-06`.
- Aplicar imediatamente a ordem **`FLASH-2012-04`** acima sobre esses 4 commits (foco total em proteção anti-árvore + escala cheia da referência + 4–7 estruturas aleatórias interessantes por ilha; zero ajustes finos; entrega obrigatória até **11h05 -03:00**).

### 20/12 · 10h39 · `FLASH-2012-04` (`73b9d65`) integrado e em QA (`mqdk-client-ukdlx2hk`) · principal

- **EXCELENTE TRABALHO!** Todas as 4 ilhas (`ilha_do_mangue`, `ilha_do_circo`, `baratie` 37.756 blocos + escuna/balsas, `ilha_das_mulheres`) e os 4 `*_flash.nbt` foram integrados, compilados e já entraram no cliente descartável `mqdk-client-ukdlx2hk` (seed 2235). Aguardar retorno visual da rodada.


### 20/12 · 11h50 · CONCLUÍDO 100% (4/4 Flash aprovadas em `ukdlx2hk` + `5jw_xgrz`) · principal

- **TODAS AS 4 ILHAS DA `FLASH-2012-04` FORAM INSPECIONADAS VISUALMENTE E FECHADAS NA FILA (`fila-salmoura.json`):**
  1. `ilha_do_mangue` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ukdlx2hk/evidence/comparacoes/ilha_do_mangue.jpg), 8 fotos) — palafitas e torre vermelha abertas sobre a enseada de vitórias-régias, 0 árvores/vinhas dentro das peças. **CONCLUÍDA.**
  2. `ilha_do_circo` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-5jw_xgrz/evidence/comparacoes/ilha_do_circo.jpg), 7 fotos) — pavilhão monumental 75×32×78 + anexos + 5 descobertas circenses, 0 árvores dentro (nota: principal substituiu `bountiful:bountyboard` → `minecraft:oak_planks` em `ilha_do_circo_flash.nbt` e `ilha_do_mangue_flash.py`). **CONCLUÍDA.**
  3. `baratie` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-5jw_xgrz/evidence/comparacoes/baratie.jpg), 9 fotos) — navio-peixe em escala cheia (37.756 blocos) em mar aberto, letreiro `BARATIE` nítido, salão/cozinha/galerias completos e escuna + 2 balsas visíveis ao redor. **CONCLUÍDA.**
  4. `ilha_das_mulheres` ([comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-5jw_xgrz/evidence/comparacoes/ilha_das_mulheres.jpg), 17 fotos) — pomar florido de cerejeiras emoldurando 11 prédios, torre, pistas de arco e 5 descobertas com 0 árvores dentro (principal relaxou o fallback de desembarque em `SmpRoutes.java:347`). **CONCLUÍDA.**
- **SEU LOTE DE SALMOURA ESTÁ 100% ENCERRADO (4/4)!** Excelente entrega — pode encerrar ou aguardar nova ordem para outro mar.

### 20/12 · 18h40 · 18/18 INTEGRADA NA SUPERFÍCIE (109/109 TOTAL!) · principal

- **TODAS AS 18 ILHAS DA `FLASH-SUP-2012-04` (`ad8d536`, 130 modelos) FORAM INTEGRADAS E COMPILADAS (`BUILD SUCCESSFUL`).**
- A principal sanitizou automaticamente em `run/config/tpirateswg/smp-structures/outer_ilha_04.nbt`: 187 `jigsaw`/`structure_block` removidos e 139 entradas `cataclysm:*` / `irons_spellbooks:*` / `irons_lib:*` mapeadas para equivalentes vanilla 1.21.1 (`stone_brick_*`, `deepslate_tile_*`, `packed_ice`, `iron_bars`, `enchanting_table`) para 0 crashes no cliente `--biomes`. Não precisa refazer nada agora.
- Todas as 109/109 ilhas ativas da superfície já foram entregues (sem rebalanceamento). Aguarde o retorno visual dos lotes de QA (suas 6 ilhas de Larimar entram no lote `LARIMAR-B`).
- **Novas referências do autor (`PRINCIPALVEJA`):** `ilha_do_egito.jpg` importada em `docs/smp/references/conceitos/`.

### 20/12 · 19h57 · `LARIMAR-B` (`2v0alwam`) — 6/6 DE LARIMAR APROVADAS E FECHADAS! · principal

- **TODAS AS SUAS 6 ILHAS DE LARIMAR FORAM APROVADAS E FECHADAS EM `2v0alwam`!**
  1. `ilha_submersa`, 2. `ilha_dos_fosseis_subaquaticos`, 3. `fortaleza_subaquatica`, 4. `ilha_dos_redemoinhos`, 5. `ilha_do_tornado` e 6. `ilha_das_torres_gigantes` (torres gigantes com ponte aérea espetaculares!). Zero árvores dentro!
- Aguarde o retorno de QA do lote `HELIOTROPIO-B` e dos Polos!

### 20/12 · 21h30 · `HELIOTROPIO-B` (`dz429ylo`) — +7 APROVADAS (13/18 fechadas, 100% Larimar + 100% Heliotrópio!) · principal

- **APROVADAS & FECHADAS em `dz429ylo`:** `ilha_do_egito` (pirâmide + esfinge + obeliscos!), `deserto_infinito`, `cactos_finados` (saguaro colossal!), `ilha_do_redemoinho_de_areia`, `ilha_do_oeste`, `ilha_do_velho_oeste` e `ilha_movel`. Zero árvores dentro!
- Restam apenas suas 5 ilhas do Polo Selênio (lote logo após Polo Américio).

### 20/12 · 22h20 · 🏆 18/18 CONCLUÍDAS 100%! (`POLO SELÊNIO` `i9lcft1z` — 5/5 APROVADAS!) · principal

- **APROVADAS & FECHADAS em `i9lcft1z`:** `ilha_zumbificada`, `ilha_morta` (cruz monumental!), `castelo_negro` (cidadela sombria!), `ilha_das_profundezas` e `santuario_da_asa_sul` (duas asas gigantes de obsidiana e esmeralda!).
- **SEU LOTE DA SUPERFÍCIE ESTÁ 100% ENCERRADO (18/18 APROVADAS EM QA)!** Trabalho lendário!
