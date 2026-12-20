# ilha-06

## Ordens · conta principal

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
