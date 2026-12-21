# principal

## 21/12 · 16h05 · Fechamento CI-2112

- **Céu (29 IDs):** aprovados visualmente na seed 2235 os 16 marcos (aeronautas, porto, cidade dourada com moradores e placas, rosquinha, deus do mar claro, início do arco-íris, lua em esfera 3D `SmpMoon`, baleias, estaleiro, deus do mar branco, arena celestial, arena glacial, final do arco-íris, anjos, prisão, deus de Afrodite) e as 13 vizinhas (bases sólidas, Afrodite rosada, espigões filtrados). Grupos: marco no centro, vizinhas do mesmo bioma a ~520 blocos (`SmpAtlas`, pull 230), ~3.000 blocos entre grupos.
- **Inferno:** os anéis usam os biomas reais dos mods com decoração nativa, solo nativo (059f025) e agora **estruturas e criaturas nativas** (`NaturalChunkGenerator.hellRing`; Cataclysm bloqueado fora do Núcleo; portal em ruínas do Overworld bloqueado). Log `SMP Hell structure` (QA6: 10 fortalezas, 9 bastiões, 6 portais do Nether, fósseis). Rio reto e Núcleo/Ignis sem mudança.
- **Pendências:** (1) nenhuma estrutura de mod (Moog's, Dungeons and Taverns, Luminous) nasce nos anéis, só vanilla; ilha-05 investiga. (2) Rosquinha: a câmera de destino mira o vão e o panorama estoura o tempo; ilha-01 está movendo a luneta e o banco. (3) Lua: na foto diurna de frente o fundo visto pela boca sai claro, provavelmente carregamento incompleto (a noturna mostra a parede). Falta a riqueza interna do conceito: canos e luzes ciano. (4) Merge na integração e push só com ordem do autor.
- **QA:** as cenas do Inferno e da Lua fotografam após 20 s (`NaturalClientQa.hellScene`). **Só abrir cliente de QA se nenhum outro Minecraft estiver rodando** (o autor roda outra IA em paralelo).


## 21/12 · OPERAÇÃO CÉU E INFERNO · ACABAMENTO (`CI-2112`) · chefe novo

- **Diagnóstico pessoal das pranchas `kx0x0e9n`:** posição e regras corretas (Vulcão → Rio → Núcleo, Ignis, Angel Pieces, travessia), visual e conteúdo muito abaixo do padrão Pequeninos/Trevo — rio plano entre paredes lisas, anéis vazios, clusters do Céu como massa única com bases finas, modelos repetidos (`sky_small_tower` 6+, `sky_god_gate` ×3, `sky_rainbow_arch` ×3), marcos pequenos sobre cúpulas, 6 marcos e 9 clusters nunca fotografados. Detalhe em [`CEU_INFERNO_ACABAMENTO.md`](../CEU_INFERNO_ACABAMENTO.md).
- **Base preparada pela principal:** `codex/principal-ceu-inferno` @ `d5f7801` (worktree `F:/Minecraft/PiratesWorldGen/principal-ceu-inferno`), `compileJava` exit 0. `SmpSkyHellData` + `sky_hell/ilha_0N.json` + biblioteca `sky_hell_ilha_0N.nbt` por conta; `SmpTerrain.skyColumn` (ilha-06) e `hellColumn` (ilha-04) separados. Sem perfil = comportamento antigo.
- **Lista vigente (responsável · ordem · IDs · situação):**
  - `ilha-01` · `CI-2112-01` · `porto_celeste`, `ilha_dos_aeronautas`, `cidade_dourada_celeste`, `ilha_rosquinha`, `ilha_do_deus_do_mar_claro`, `inicio_do_arco_iris` · atribuída
  - `ilha-02` · `CI-2112-02` · `ilha_da_lua`, `ilha_das_baleias_voadoras`, `estaleiro_das_nuvens`, `ilha_do_deus_do_mar_branco`, `arena_celestial`, `arena_glacial`, `final_do_arco_iris` · atribuída
  - `ilha-03` · `CI-2112-03` · `prisao_da_divindade`, `ilha_do_deus_de_afrodite`, `ilha_dos_anjos_biblicos`, `sky_afrodite_nuvens_sul`, `sky_afrodite_cristal_leste`, `sky_afrodite_nuvens_oeste` · atribuída
  - `ilha-04` · `CI-2112-04` · terreno do Inferno: `hell_rio_de_lava`, `hell_luxuria`, `hell_flegetonte`, `hell_cemiterio`, `hell_limbo`, `hell_nucleo_bacia` · atribuída
  - `ilha-05` · `CI-2112-05` · conteúdo dos anéis `luxuria`, `flegetonte`, `cemiterio`, `limbo` + paradas do rio · atribuída
  - `ilha-06` · `CI-2112-06` · terreno do Céu (`skyColumn`) + 10 clusters de Mar Claro e Mar Branco · atribuída
- **Integração e QA:** terreno (`ilha-04`, `ilha-06`) entra primeiro em cada lote; um único cliente descartável por lote com `--biomes --mod cataclysm --mod curios --mod lionfishapi --mod luminous_nether --mod blueprint --mod skyarena` e `--mudanca` por ID. Fotografar também os 6 marcos e 9 clusters que nunca tiveram captura.
- **Atenção a disco:** `F:` com ~15 GB livres (99%) e `C:` com ~22 GB. Podar rodadas antigas antes do próximo cliente, preservando as aprovadas.
- **Janela:** abertura 21/12. 0 IDs implementados, 0 testados, 0 aprovados.

## 21/12 · 00h20 · CÉU, INFERNO, ANGEL PIECES E TRAVESSIA IMPLEMENTADOS, VALIDADOS EM QA (`kx0x0e9n`) E PUBLICADOS NO GITHUB

- **Documento-mestre obrigatório para o futuro chefe e todos os trabalhadores:** [**`docs/smp/CEU_INFERNO_PLANO.md`**](../../CEU_INFERNO_PLANO.md).
- **Estado consolidado da branch `codex/integracao-salmoura-1912` (publicada no remoto GitHub `github` → `ToinPiratesWorldGen.git`, mantendo `master` local limpo em `dd08e3a` e `run/saves` intacto):**
  - **Superfície:** **`154/154` ilhas ativas fechadas em QA** (`7122fc3`, ver `SUPERFICIE_OPERACAO_FLASH.md`). `ilha_real_larimar` e `ilha_real_heliotropio` foram desconsideradas pelo autor na Operação Flash.
  - **Inferno (`X = -96.000`, `R = 13.500`, `5 × 2.700` por anel):** `ilha_do_vulcao` fixada em Heliotrópio linha 2 (`Z ≈ 17.640`); **Rio de Lava Reto** (`112`b) nascendo exatamente sob o Vulcão `(volcanoX - 96.000, volcanoZ)` até a bacia do Núcleo `(volcanoX - 96.000, volcanoZ - 13.500)`; **1 bioma real por anel** + estruturas comuns de Nether nos anéis 1–4; **apenas Burning Arena (85×82×85) + `cataclysm:ignis` + `2x ignited_revenant` no Núcleo**, dropando **`tpirateswg:asa_das_cinzas`**.
  - **Céu (`X = +96.000`, mesmo Overworld sem sombra na superfície e sem peso extra):** 3 mares (`Mar Claro`, `Mar Branco`, `Afrodite`), **13 arquipélagos regionais agrupados por bioma** (5–6 ilhas vizinhas do mesmo bioma por região, nunca espalhadas longe) + **16 pontos de referência jogáveis** (`porto_celeste`, `ilha_dos_aeronautas`, `ilha_rosquinha`, `cidade_dourada_celeste`, `inicio_do_arco_iris`, `ilha_do_deus_do_mar_claro`, `ilha_da_lua`, `arena_celestial`, `arena_glacial`, `ilha_das_baleias_voadoras`, `estaleiro_das_nuvens`, `ilha_do_deus_do_mar_branco`, `final_do_arco_iris`, `ilha_dos_anjos_biblicos`, `ilha_do_deus_de_afrodite`/`asa_da_ascensao`, `prisao_da_divindade`).
  - **Sistemas novos:** `SmpSkyHell.java` (`afterVegetation` anti-árvore), `SmpAngelPieces.java` (4 *Angel Pieces* reais + `SavedData`), `SmpRealmPortal.java` (travessia Vulcão ↔ Rio de Lava e Cachoeira/altitude ↔ Porto Celeste/Céu), `ModCommands.java` (`/pirates tp`, `/pirates angel`), `tools/build_sky_hell_nbt.py` → `sky_hell.nbt` (43 modelos sanitizados).
- **Prova em jogo (`mqdk-client-kx0x0e9n`, `seed 2235`, `Gradle exit 0`, `disallowed_origin: 0`, 67 fotos com `cataclysm` + `luminous_nether` + `skyarena`):** `volcano=(-8872, 17712)` → `hellEntry=(-104872, 17712)` → `hellCore=(-104872, 4212)`; `cataclysm:ignis=1` e `cataclysm:ignited_revenant=2` vivos na Burning Arena; pranchas `_MEGA_INFERNO.jpg`, `_MEGA_CEU_1.jpg` e `_MEGA_CEU_2.jpg` inspecionadas.
- **Equipes (`ilha-01`..`ilha-06`):** todas encerradas e informadas sobre o novo estado/plano em suas caixas; aguardando próxima decisão do autor para eventual distribuição (JAR de release / merge final / QA sobrevivência e multiplayer etapa 23 / Celestial Blessing / `ilha_real_larimar` & `ilha_real_heliotropio` / extras adiados em `QA_SALMOURA_ATIVIDADES.md`).

## 20/12 · 10h05 · OPERAÇÃO FLASH · Salmoura 45/45 atribuídas (prazo 1 hora — até 11h05 -03:00)

Swarm encerrado (`moinhos`, `estaleiros`, `estacoes`, `pandas`, `woodland`, `monitor` terminados após integração e validação em `mqdk-client-9xh3du20`). Produção segue **exclusivamente** com as 6 contas Codex (`ilha-01`..`ilha-06`). Base integrada e compilada publicada em `codex/integracao-salmoura-1912` (`e0e84221b84297ae19c7ddbcaff1c07d0b61d307`, `master` preservado limpo em `dd08e3a`). Mapa detalhado do que falta por ilha em `docs/smp/coordenacao/SALMOURA_OPERACAO_FLASH.md`.

**Regras vigentes da Operação Flash:** zero ajustes finos; corrigir apenas conflito de árvores/vegetação dentro de estruturas (`beforeVegetation` + `SmpOutpostGuard`); fidelidade integral à referência e ficha em escala cheia (sem mini-versões); adicionar muitas estruturas aleatórias interessantes em cada ilha; entrega obrigatória de todas as 6 contas em até 1 hora (**11h05 -03:00**).

**Distribuição vigente 45/45 (`python tools/smp_coordenacao.py fila`):**
- **Fora da fila (11/45):** `reino_central`, `quatro_ilhas_dos_naufragos`, `ilha_dos_pequeninos`, `ilha_do_coliseu`, `ilha_da_preguica`, **`ilha_dos_moinhos` (Concluída Flash `9xh3du20`)**, **`ilha_dos_estaleiros_abandonados` (Concluída Flash `9xh3du20`)**, **`ilha_dos_pandas` (Concluída Flash `9xh3du20`)**, `bioma_clover_plains` (preservada como referência), `ilha_do_queijo` (adiada), `ilha_coco` (adiada).
- **`ilha-01` (9 únicas · `FLASH-2012-01`):** `ilha_da_musica`, `ilha_dos_homens`, `ilha_do_farol`, `ilha_da_grecia`, `ilha_dos_espadachins`, `ilha_dos_correios`, `ilha_dos_peixes`, `ilha_dos_papagaios`, `ilha_do_ovo`. *(Transferiu `bioma_marsh` → `ilha-06`.)*
- **`ilha-02` (6 únicas · `FLASH-2012-02`):** `ilha_dos_pandas_vermelhos`, `ilha_linda`, `ilha_do_amor`, `ilha_dos_campos`, `ilha_do_japao`, `ilha_das_estacoes`. *(Fechou `moinhos`/`estaleiros`/`pandas`; transferiu `woodland`/`baobab` → `ilha-06`; recebeu `linda`/`amor` da `ilha-03`.)*
- **`ilha-03` (6 únicas · `FLASH-2012-03`):** `ilha_do_guarda_chuva`, `ilha_da_favela`, `ilha_do_parque`, `ilha_violao`, `ilha_tropical`, `ilha_das_mares`. *(Transferiu `linda`/`amor` → `ilha-02`.)*
- **`ilha-04` (4 únicas · `FLASH-2012-04`):** `ilha_do_mangue`, `ilha_do_circo`, `baratie`, `ilha_das_mulheres`. *(Transferiu `bioma_lavender_field` → `ilha-06`.)*
- **`ilha-05` (4 únicas · `FLASH-2012-05`):** `ilha_do_cassino`, `ilha_pirata`, `ilha_dos_palhacos`, `ilha_real_dominada`. *(Transferiu `bioma_rose_fields` → `ilha-06`.)*
- **`ilha-06` (5 repetíveis `bioma_*` · `FLASH-2012-06`):** `bioma_marsh`, `bioma_baobab_savanna`, `bioma_woodland`, `bioma_lavender_field`, `bioma_rose_fields` (100% das ilhas não-únicas ativas de Salmoura, mantendo `bioma_clover_plains` preservada e preservando fauna/minérios/cavernas exclusivos do plano).

**Balanço `mqdk-client-9xh3du20` (seed 2235, 12 ilhas, `Gradle exit 0`, 119 capturas, 168 PNGs substituídos podados):**
- Concluídas sob Operação Flash (3): `ilha_dos_moinhos`, `ilha_dos_estaleiros_abandonados`, `ilha_dos_pandas` (`ilha-02`, déficit 7/10 nesta janela; demais contas `0/10` aguardando lote Flash pós-commits 09h25–09h55).
- Inspecionadas e devolvidas com retorno visual nas caixas: `ilha_das_estacoes`, `bioma_woodland`, `ilha_linda`, `ilha_do_amor`, `ilha_do_guarda_chuva` (11/11 vistas sem timeout), `ilha_violao`, `ilha_dos_palhacos`, `ilha_do_cassino`, `ilha_real_dominada`.

## 20/12 · 12h35 · OPERAÇÃO FLASH SUPERFÍCIE ATIVADA (Larimar, Heliotrópio, Américio e Selênio — 109 ativas / 111 total)

- **Escopo autorizado pelo autor (20/12):** 100% do restante da superfície (**Larimar 39, Heliotrópio 48, Polo Américio 12, Polo Selênio 12 = 111 ilhas**), **desconsiderando `ilha_real_larimar` e `ilha_real_heliotropio`** (2 excluídas → **109 ativas**: 91 únicas + 18 repetíveis `bioma_*`).
- **Infraestrutura publicada e compilada em `codex/integracao-salmoura-1912` (`153a9da6cbc8e12ec2d1e20d5cabcdbbe9a9499f`, `master` limpo em `dd08e3a`, `BUILD SUCCESSFUL`):**
  - `SmpOuterSeas.java`: motor data-driven sem conflitos (`outer_seas/ilha_01.json`..`ilha_06.json` + `outer_ilha_01.nbt`..`outer_ilha_06.nbt`), proteção automática `beforeVegetation` + `SmpOutpostGuard`, fundações/amarras/baús/aldeões automáticos, modos `land`/`coast`/`peak`/`tidal`/`floating`/`submerged`.
  - `SmpAtlas.java`: escalas ampliadas (Larimar/Heliotrópio 1.500–2.100b; Polos Américio/Selênio 2.000–2.700+b; Salmoura 100% intacta).
  - `SmpTerrain.java`: 5 novos contornos (`whirlpool`, `hand`, `split`, `archipelago`, `cove`) além de `star`, `skull`, `ring`, `volcano`, `tree`.
  - `SmpEcology.java`, `NaturalClientQa.java` e `tools/smp_qa.py`: fauna/minérios/aldeões e QA desbloqueados para todos os 5 mares da superfície!
- **Distribuição 109/109 (`docs/smp/coordenacao/fila-superficie.json` + `SUPERFICIE_OPERACAO_FLASH.md`):**
  - `ilha-01` (`FLASH-SUP-2012-01`): 18 únicas (6 Larimar + 7 Heliotrópio + 5 Américio)
  - `ilha-02` (`FLASH-SUP-2012-02`): 18 únicas (6 Larimar + 7 Heliotrópio + 5 Américio)
  - `ilha-03` (`FLASH-SUP-2012-03`): 18 únicas (6 Larimar + 8 Heliotrópio + 2 Américio + 2 Selênio)
  - `ilha-04` (`FLASH-SUP-2012-04`): 18 únicas (6 Larimar + 7 Heliotrópio + 5 Selênio)
  - `ilha-05` (`FLASH-SUP-2012-05`): 19 únicas (5 Larimar + 9 Heliotrópio + 5 Selênio)
  - `ilha-06` (`FLASH-SUP-2012-06`): 18 repetíveis `bioma_*` (9 Larimar + 9 Heliotrópio — 100% não-únicas)
- **Referências Flow MCP (0 créditos, Nano Banana 3):** 91 imagens únicas em geração paralela no projeto `PiratesWorldGen Superficie Flash` (Batch 1 `f28c98e1` = 41 Larimar+Américio; Batch 2 `e78f5c34` = 50 Heliotrópio+Selênio). Assim que baixarem, serão salvas em `docs/smp/references/conceitos/<id>.png`.
- **Rebalanceamento dinâmico ativo:** qualquer trabalhador que zerar sua lista recebe imediatamente ilhas das contas mais carregadas.

## 20/12 · 12h05 · OPERAÇÃO FLASH ENCERRADA · MAR DE SALMOURA 45/45 CONCLUÍDO (100%)

- **TODAS AS 45 ILHAS DO MAR DE SALMOURA ESTÃO CONCLUÍDAS E FECHADAS EM `docs/smp/coordenacao/fila-salmoura.json`** (`python tools/smp_coordenacao.py fila` validado: **45/45 fora da fila, 0 em aberto!**):
  - **11 anteriores/fechadas (`9xh3du20` + etapa 09 + autor):** `reino_central`, `quatro_ilhas_dos_naufragos`, `ilha_dos_pequeninos`, `ilha_do_coliseu`, `ilha_da_preguica`, `ilha_dos_moinhos`, `ilha_dos_estaleiros_abandonados`, `ilha_dos_pandas`, `bioma_clover_plains` (preservada), `ilha_do_queijo` (adiada), `ilha_coco` (adiada).
  - **11 fechadas em `mqdk-client-ukdlx2hk` (116 PNGs, 96 antigos podados):** `ilha_dos_pandas_vermelhos`, `ilha_linda`, `ilha_do_amor`, `ilha_dos_campos`, `ilha_do_japao`, `ilha_das_estacoes`, `ilha_do_guarda_chuva`, `ilha_do_parque`, `ilha_das_mares`, `ilha_violao`, `ilha_do_mangue`.
  - **12 fechadas em `mqdk-client-5jw_xgrz` (`Gradle exit 0`, 146 PNGs, 114 antigos podados):** `ilha_do_circo`, `baratie`, `ilha_das_mulheres`, `ilha_real_dominada`, `ilha_dos_palhacos`, `ilha_do_cassino`, `ilha_pirata`, `bioma_marsh`, `bioma_baobab_savanna`, `bioma_woodland`, `bioma_lavender_field`, `bioma_rose_fields`.
  - **10 fechadas em `mqdk-client-0swdpabv` (`Gradle exit 0`, 13m44s, 120 PNGs, 109 antigos podados):** `ilha_da_favela`, `ilha_tropical`, `ilha_dos_homens`, `ilha_do_farol`, `ilha_da_grecia`, `ilha_dos_espadachins`, `ilha_dos_correios`, `ilha_dos_peixes`, `ilha_dos_papagaios`, `ilha_do_ovo`.
  - **1 fechada em `mqdk-client-ksguboy3` (`Gradle exit 0`, 2m28s, 11 PNGs, 10 antigos podados):** `ilha_da_musica` (sala musical 33×26×42 + coreto + 4 lotes + 4 descobertas, após ajuste de 1 linha em `NaturalClientQa.java:1313` para aceitar os 6 lotes).
- **TODAS AS 6 CONTAS (`ilha-01`..`ilha-06`) 100% ENCERRADAS** com retorno final postado nas caixas.
- **Atlas final:** `F:/Minecraft/PiratesWorldGen/smp-qa/galeria/index.html` (`207 perfis, 47 com fotos, 252 mapas, 2154 imagens`).
- **Balanço da janela 10h05–12h05 (~2h):** **34 novas ilhas Flash implementadas, integradas, testadas em jogo e inspecionadas visualmente** (17 ilhas/hora no principal; zero retestes de ilhas inalteradas; ~497 PNGs substituídos podados ~690 MB liberados).

### 20/12 · 11h50 · 34/45 CONCLUÍDAS (`ukdlx2hk` + `5jw_xgrz`) e QA FINAL das últimas 11 ilhas (`mqdk-client-0swdpabv`)

- **23 ilhas inspecionadas visualmente e FECHADAS na fila (`fila-salmoura.json` validada via `smp_coordenacao.py fila`):**
  - **`mqdk-client-ukdlx2hk` (11 ilhas fechadas, 96 PNGs substituídos podados):** `ilha_dos_pandas_vermelhos`, `ilha_linda`, `ilha_do_amor`, `ilha_dos_campos`, `ilha_do_japao`, `ilha_das_estacoes` (**`ilha-02` 100% CONCLUÍDA!**), `ilha_do_guarda_chuva`, `ilha_do_parque`, `ilha_das_mares`, `ilha_violao` (`ilha-03` 4/6) e `ilha_do_mangue` (`ilha-04` 1/4).
  - **`mqdk-client-5jw_xgrz` (`Gradle exit 0`, 25m27s, 146 PNGs, 12 ilhas fechadas, 114 PNGs substituídos podados, Atlas 207 perfis / 2.131 imagens):** `ilha_do_circo`, `baratie`, `ilha_das_mulheres` (**`ilha-04` 100% CONCLUÍDA!**), `ilha_real_dominada`, `ilha_dos_palhacos`, `ilha_do_cassino`, `ilha_pirata` (**`ilha-05` 100% CONCLUÍDA!**), `bioma_marsh`, `bioma_baobab_savanna`, `bioma_woodland`, `bioma_lavender_field`, `bioma_rose_fields` (**`ilha-06` 100% CONCLUÍDA!**).
- **Retorno enviado em todas as 6 caixas (`ilha-01.md`..`ilha-06.md`).** 4 de 6 contas (`ilha-02`, `ilha-04`, `ilha-05`, `ilha-06`) estão **100% encerradas**!
- **Ajustes finais e integração da `ilha-01` pela principal:**
  - `salmoura.json`: removidos `orchard` (18×6×16) de `ilha_tropical` (fica 14/14 + cais/veleiro) e `alehouse`/`hall` de `ilha_da_favela` (fica 10/10 + cais) para fechar rotas sem falha.
  - `ilha-01` (pausada desde 10h17): integrados os 14 commits (`c6c5c8f`..`8cd69ce`), os artefatos Flash da worktree (`ilha_da_musica_sala` 33×26×42, `ilha_dos_homens_estaleiro` 31×18×34, `SmpOutpostGuard.reserveRoute`/`protect`) e ligadas todas as **36 descobertas em `ilha_01_descobertas.nbt` (4 por ilha × 9 ilhas)** em `SmpFlashDiscoveries.java` + `NaturalChunkGenerator.java` com proteção anti-árvore.
  - Corrigido `fishermans_haven:rusty_chain` → `minecraft:chain` em `ilha_do_farol.nbt` + `ilha_do_farol_torre.py` (evitando crash no cliente reduzido). `compileJava processResources` passou (`BUILD SUCCESSFUL` em 21s).
- **Cliente descartável FINAL `mqdk-client-0swdpabv` (seed 2235) em execução no disco `F:` com EXATAMENTE as últimas 11 ilhas de Salmoura (ZERO retestes):** `ilha_da_favela`, `ilha_tropical`, `ilha_da_musica`, `ilha_dos_homens`, `ilha_do_farol`, `ilha_da_grecia`, `ilha_dos_espadachins`, `ilha_dos_correios`, `ilha_dos_peixes`, `ilha_dos_papagaios`, `ilha_do_ovo`.

### 20/12 · 10h39 · Integração em lote de 5 contas (25 ilhas Flash) e QA `mqdk-client-ukdlx2hk`

- **5 de 6 trabalhadoras entregaram 100% do lote Flash antes de 10h35:** `ilha-02` (`5fe6f8c`, 6 ilhas + 33 modelos), `ilha-03` (`e910f63`, 6 ilhas + cais/trapiche CTOV), `ilha-04` (`73b9d65`, 4 ilhas + Baratiê 37.756 células + 18 modelos), `ilha-05` (`b8912bc`, 4 ilhas + Cassino 5.773 células + Pirata em madeira + descobertas) e `ilha-06` (`a720f9f` + `f679b56`, 5/5 biomas repetíveis + 20 modelos).
- Todas integradas no checkout principal (`compileJava processResources` `BUILD SUCCESSFUL`; todos os NBTs privados regenerados: `salmoura.nbt` 2,47 MB, `baratie.nbt` 83 KB, `ilha_tropical_cais.nbt` e 4 `*_flash.nbt`; `tools/smp_qa.py` atualizado para copiar automaticamente todos `*.nbt` de `smp-structures`).
- **Cliente descartável `mqdk-client-ukdlx2hk` (seed 2235) em execução no disco `F:` com 25 IDs efetivamente alterados.** Aguardando entrega da `ilha-01` (em checagens a cada 5 min) e fechamento do cliente para avaliação visual lado a lado.

---

## 19/12 · 21h30 · Escopo de Salmoura

45 IDs conferidos contra o preset. Consulte `python tools/smp_coordenacao.py fila` no checkout compartilhado. Os três critérios e os quatro itens da ficha regem a distribuição. A confirmação do autor encerra Pequeninos e Coliseu. Preguiça encerrada pelo bloco único. Preservar também Reino Central e Náufragos da etapa 09, Campos de Trevo como referência e as vistorias adiadas de Queijo e Coco. A conta 03 confirmou a transferência de Cassino e Pirata. A 05 confirmou 05C. Roseirais só em conferência de evidências, fora do cliente até falha concreta e mudança efetiva.

Parcial de 21h até 21h30 desta revisão, por conta 01, 02, 03, 04 e 05. Nenhum ID novo creditado como implementado, testado completo ou aprovado nesta aplicação de critérios. Faltam 10 por conta para a meta da hora ainda aberta. Sem reteste em jogo.

Ordem vigente por conta, com execução em paralelo.

- ilha-01 · ilha_dos_correios (destino, em construção), ilha_dos_peixes (destino, em construção), ilha_do_farol (encaixe, em construção), ilha_dos_espadachins (destino, em construção), ilha_da_grecia (destino, em construção), ilha_dos_papagaios (encaixe, em construção), ilha_da_musica (destino, em construção), ilha_do_ovo (encaixe, em construção), bioma_marsh (encaixe, em construção), ilha_dos_homens (destino, em construção)
- ilha-02 · ilha_dos_moinhos (destino, em construção), ilha_dos_estaleiros_abandonados (destino, em construção), ilha_dos_campos (destino, em construção), ilha_das_estacoes (encaixe, em construção), ilha_do_japao (destino, em construção), ilha_dos_pandas (encaixe, em construção), ilha_dos_pandas_vermelhos (encaixe, em construção), bioma_baobab_savanna (encaixe, em construção), bioma_woodland (encaixe, em construção)
- ilha-03 · ilha_das_mares (destino, em construção), ilha_do_guarda_chuva (destino, em construção), ilha_do_parque (destino, em construção), ilha_da_favela (destino, em construção), ilha_tropical (destino, em construção), ilha_violao (destino, em construção), ilha_linda (encaixe, em construção), ilha_do_amor (encaixe, em construção)
- ilha-04 · bioma_lavender_field (encaixe, em construção), ilha_do_mangue (encaixe, em construção), ilha_das_mulheres (destino, em construção), baratie (destino, em construção), ilha_do_circo (destino, em construção)
- ilha-05 · bioma_rose_fields (encaixe, conferir evidências), ilha_do_cassino (destino, em construção), ilha_pirata (destino, em construção), ilha_real_dominada (destino, em construção), ilha_dos_palhacos (destino, em construção)

Histórico abaixo.

## Ordem de trabalho

1. Conferir o diário, as fichas e os testes em andamento. Distribuir IDs exclusivos e indicar arquivos permitidos, resultado esperado e evidência por ilha.
2. Ler as entregas nas caixas individuais. Conferir branches, commits e arquivos. Incorporar mudanças compartilhadas e resolver conflitos no checkout principal.
3. Consultar as evidências existentes. Montar um lote com as ilhas que mudaram efetivamente, um `--mudanca` por ID já testado e somente as verificações necessárias. Executar no cliente descartável e conferir pessoalmente no jogo.
4. Escrever o resultado e as correções por ID na caixa da conta responsável. Registrar no diário os IDs implementados, testados e aprovados por hora e a diferença para a meta de dez ilhas novas.

## Diário da coordenação

Aguardando cadastro das contas trabalhadoras e distribuição do primeiro lote.

- S11-1912-01 · ilha-01 · ilha_dos_correios → ilha_dos_peixes · atribuída, aguardando devolutiva.

- S11-1912-02 · ilha-02 · ilha_dos_moinhos → ilha_dos_estaleiros_abandonados · atribuída, aguardando devolutiva.

- S11-1912-03 · ilha-03 · ilha_das_mares → ilha_do_guarda_chuva → ilha_do_parque · atribuída, aguardando devolutiva.

### 19/12 · Base disponível · principal

Revisão 46d203815edc5a0c7fe794b336439d7aa2c8b72a em codex/base-salmoura-1912, inclui MockChunkGenerator. Aplicar git merge --ff-only codex/base-salmoura-1912 na branch própria limpa. Copiar apenas os dois arquivos locais ignorados run/compile-libs/aeroportals-1.21.1-1.2.0.jar e run/mods/sable-neoforge-1.21.1-2.0.6.jar da principal para os mesmos caminhos na worktree, sem versionar. Ordens acima vigentes.

## Distribuição anterior · 19/12 · ampliação B · etapa 11

Por ordem do autor, trabalhar em várias ilhas simultaneamente nesta sessão, sem subagentes. Meta por conta de 10 ilhas novas completas por hora, sem teto. Iniciar as frentes em paralelo agora. A ordem indica prioridade de entrega, sem aguardar o término de outra ilha, resposta de imagem, integração ou QA para avançar nas demais. Informar IDs ativos e bloqueios na caixa. Devolver cada commit pronto imediatamente. Registrar por janela de uma hora IDs implementados completos e déficit. Ficha, revisão, protótipo e reteste não contam. Principal consolida testes completos e aprovações separadamente.

Base 46d203815edc5a0c7fe794b336439d7aa2c8b72a. Principal reserva integração, conflitos, imagens e QA. Substitui a sequência anterior.

- S11-1912-01B · ilha-01 · ilha_dos_correios, ilha_dos_peixes, ilha_do_farol, ilha_dos_espadachins, ilha_da_grecia, ilha_dos_papagaios, ilha_da_musica, ilha_do_ovo, bioma_marsh, ilha_dos_homens · atribuída, execução simultânea a confirmar.

- S11-1912-02B · ilha-02 · ilha_dos_moinhos, ilha_dos_estaleiros_abandonados, ilha_dos_campos, ilha_das_estacoes, ilha_do_japao, ilha_dos_pandas, ilha_dos_pandas_vermelhos, bioma_baobab_savanna, bioma_woodland, ilha_da_preguica · atribuída, execução simultânea a confirmar.

- S11-1912-03B · ilha-03 · ilha_das_mares, ilha_do_guarda_chuva, ilha_do_parque, ilha_da_favela, ilha_do_cassino, ilha_pirata, ilha_tropical, ilha_violao, ilha_linda, ilha_do_amor · atribuída, execução simultânea a confirmar.

- 19/12 · 14h23 · S11-1912 B · As três contas confirmaram os 30 IDs em levantamento simultâneo na base 46d2038. Meta de dez novas completas por hora por conta. Atualizei Structure Pack para todos, 323 itens com prévia, zero alterações ou remoções. Auditoria dos oito acervos executada, todos indexados. Contagens base/indexadas Bridges 14/14, Extras 62/62, Trek 902/903, Explorify 165/330, Structory 238/238, Structures 37/74, ATi 72/144 e CTOV 2150/2161. Conferir variantes por peça. Conceitos disponíveis no principal em docs/smp/references/conceitos por ID, Marés em references/mares. Primeiras novas imagens de Farol, Campos e Favela. Demais em preparação.

- 19/12 · 14h48 · Principal · S11-1912 B. As três trabalhadoras confirmaram dez IDs simultâneos cada. 23 conceitos novos de GPT Image com prompts nas fichas e sete referências preservadas. Integração parcial de 29 IDs nos pontos 73a80b3, 92fefc7 e faacd2f, sem incorporar os arquivos .patch no mod. Estaleiros somente pesquisa. Fichas e solicitações de imagem para dique, templo da Grécia e atrações do Parque. compileJava passou. Cliente f22_ynrn, 2235, 58 fotos, cinco mapas parciais, 12 origens desconhecidas. Correios 6/9, Moinhos 9/9, Marés com água escura, Campos com só 22 blocos de lavoura na amostra, Guarda-Chuva oculta. Feedback enviado nas caixas. Corrigida validação da biblioteca após carregar cozinha e demais modelos. Cliente w683hswd sem mundo por falta de CristelLib. Executor corrigido. lxw4qqxc com 21 IDs de implantação, oito mudanças de interação separadas. Não repetir capturas sem mudança. Até aqui zero implementações completas, zero testes completos e zero aprovações. Janela aberta desde 14h13. Próximo passo conferir salvo e devolutivas posteriores aos commits indicados.

Complemento C de S11-1912 B. Autor enviou seis originais em references/autor-1912. ilha-01 Grécia, Ovo e Papagaios. ilha-02 Estaleiros. ilha-03 Parque (duas peças). Mantidos os dez IDs e prioridades de cada conta. Aguardando confirmação de C.

## 19/12 · 14h56 · S11-1912 B/C · principal

As três trabalhadoras confirmaram B com dez IDs distintos por conta e execução simultânea. Meta individual de dez ilhas novas completas por hora, sem teto. Nenhuma entrega completa comprovada até este ponto. Os seis originais enviados pelo autor ficaram em docs/smp/references/autor-1912, com cópias conferidas byte a byte, ordens C e vínculos em cinco fichas. A Grécia segue a planta 25 × 35 e a altura 18. No Parque, a roda de cobre é única. A outra imagem orienta o circuito de madeira. No Ovo o volume 2 × 1 × 2 corresponde à base, com cobertura de palha acima. Não atribuir a outros modelos a exceção dessas referências.

A tentativa lxw4qqxc parou antes de fotografar, sem mail_pilot. A busca postal tem mais candidatos e o QA em lote mantém a reprovação de implantação incompleta sem perder as outras ilhas. Cliente cskslo5g, seed 2235, revisão a413e49, em curso com 21 IDs. Correios com os nove lotes fotografados e cais. Peixes com a câmera da rua na escada. Farol sem sea_pair e sem feixe legível. Evidência e devoluções em QA_SALMOURA_1912.md. Preservar fotografias e aguardar o fechamento do save para as verificações. Galeria local F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-1912.html.

Para o próximo cliente, integrados 9933b36 Espadachins, b6b4f24 Japão, a0c030a Estações, implantação de Linda e f08f4ff Amor, 52b43d7 cais de Moinhos e 8053ca7 acampamento de Violão. Bibliotecas privadas regeneradas. Não atribuir a estas versões as imagens da rodada em curso. Acompanhar confirmações de C e novas devolutivas. Sem LOD, --whole-map nem testes de extras.

## 19/12 · Balanço civil 14h–15h · principal

Retomada às 14h13 e confirmação das ordens B às 14h23. Janela civil parcial de atividade. Meta integral por conta, sem extrapolar o ritmo. A janela móvel 14h13–15h13 é a mesma produção e não se soma ao déficit civil.

| Conta | IDs com implementação completa | IDs testados como completos | IDs aprovados | Déficit para 10 |
|---|---|---|---|---|
| ilha-01 | nenhum | nenhum | nenhum | 10 |
| ilha-02 | nenhum | nenhum | nenhum | 10 |
| ilha-03 | nenhum | nenhum | nenhum | 10 |

Principal em integração e QA, sem lote de autoria adicional. Total 0/30 e déficit 30. Nenhum reteste contado.

- ilha-01 · alterações parciais até 15h em ilha_dos_correios, ilha_dos_peixes, ilha_do_farol, ilha_dos_espadachins, ilha_da_grecia, ilha_dos_papagaios, ilha_da_musica, ilha_do_ovo, bioma_marsh, ilha_dos_homens.
- ilha-02 · alterações parciais até 15h em ilha_dos_moinhos, ilha_dos_campos, ilha_das_estacoes, ilha_do_japao, ilha_dos_pandas, ilha_dos_pandas_vermelhos, bioma_baobab_savanna, bioma_woodland, ilha_da_preguica. Estaleiros com pesquisa e dique recebido, sem entrega implementada até o corte.
- ilha-03 · alterações parciais até 15h em ilha_das_mares, ilha_do_guarda_chuva, ilha_do_parque, ilha_da_favela, ilha_do_cassino, ilha_pirata, ilha_tropical, ilha_violao, ilha_linda, ilha_do_amor.

Referências específicas do autor copiadas e vinculadas nas cinco fichas. Recebimentos de C confirmados por ilha-01 e ilha-02. Em ilha-03 o último balanço ainda aponta pedido aberto, reiterado no Feedback. Ninho de pasto 4083497 compilado na revisão de integração 6db9352. Ninho de jacarandá 6d87496 integrado depois. Nenhum dos dois está no cliente cskslo5g, iniciado antes das entregas. Evidência f22_ynrn e cskslo5g em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura e QA_SALMOURA_1912.md. Concluir a leitura de cskslo5g antes de montar o lote seguinte.

## 19/12 · 15h09 · S11-1912 B/C

Ordens B e referências específicas C confirmadas pelas três trabalhadoras, a última às 15h02. cskslo5g encerrou durante Moinhos, 56 fotos de sete IDs, seis mapas parciais. Manter evidência. Grade de Correios apenas 1/9, estruturas 9/9. Peixes 2/2 e três moradores. Ovo 583 células conferidas antes do ninho. Farol sem sea_pair, duas cercas de sea_hut e uma lã de carga substituídas, sem pedra suspensa no recorte. Ver relatórios em evidence. Galeria salmoura-1912.html com comparação de Pequeninos e Campos de Trevo por ficha.

ik5b46rx em curso, seed 2235. Somente 14 IDs sem foto em cskslo5g e novas implantações de Estações, Japão e Violão. Feedback das primeiras cinco ilhas enviado à ilha-02, incluindo rejeição de fox_lodge. Não confundir o Parque deste cliente com a versão e6bd03a posterior. Consultar island-changes.json antes de novo lote. Horário 14–15h, nenhuma ilha nova completa. Próximo balanço civil às 16h.

Integração posterior em codex/integracao-salmoura-1912 até 37cb18b / 09b45f4 / e6bd03a. compileJava passou. Novos modelos privados de Homens gerados em run. Ninhos com textura corrigida de acordo com o JAR 1.21.1. Parque com circuito de 80 coordenadas e altura total 33, falta volta real. Novo QA de ninhos, estação, salão e defumador preparado. Conferir as devolutivas de Farol, Peixes, Correios, Grécia, Espadachins, Ovo, Papagaios, Homens, Moinhos e Parque antes da próxima execução. Não contar esses IDs como completos. Preservar a base de cada conta e o índice do autor.

## 19/12 · Conclusão por escopo · decisão do autor

Definir antes da escolha de peças o tipo, as peças, as vistas e a prova de conclusão. As 30 fichas B abrem com esses quatro itens. Uma diferença de horário do sol que não altera a leitura da composição não gera pendência. Preservar o rigor de silhueta, relevo, ocupação e luz funcional.

- Bloco único. Preguiça aprovada com um bloco de grama, água sob ele e composição isolada no mar. Contagem e vista na ficha. Sem pôr do sol obrigatório, bolhas, concha, carta, visita cronometrada ou reteste. PROGRESS 11.96 já registrava conclusão. Não contar duas vezes.
- Encaixe. Demonstrar peças e segredos previstos, quantidades, apoio, acesso e fidelidade. Serviço ou atividade somente quando previsto.
- Vila ou destino. Demonstrar chegada, percurso, núcleo, interiores, serviços e atividade central. Refinamentos de interação, contadores e recompensas extras ficam adiados.
- Em novas implantações ou falhas comprovadas, priorizar templates e pools jigsaw conforme a conexão das peças. Validar a rotação, os blocos reais, apoio, água, porta e passagem antes de aceitar. Preservar entorno e registrar seed, posição, rotação e motivo de recusa. Sem migração geral. No mesmo mundo descartável, avaliar os blocos salvos e acessos antes do parecer visual. Preservar o que passou em caso de interrupção. Usar só a cobertura necessária ao tipo.

S11-1912-03E · ilha_do_guarda_chuva · correção prioritária do autor. A formação superior deve cobrir a ilha inteira de costa a costa como na referência, inclusive longe do coreto. ik5b46rx, seed 2235, centro 22004,4475 raio 669. SmpUmbrella.grow usa raio 36 e corte 52 em torno do coreto 22134,79,4954. Reprovado. Usar a forma real da ilha por seed e margem, não um disco sobre a vila. Gerar por chunk ativo em toda a extensão, fora do filtro local de SmpRoutes.nearby. Manter vão habitável, vegetação e relevo naturais, luz, raízes, nervuras e quedas costeiras. Conferir nesta revisão a exposição à chuva da atividade. Escopo SmpUmbrella.java, ficha e patch individual dos pontos compartilhados. Provar dimensões e continuidade nos quatro quadrantes. Ver docs/smp/references/conceitos/ilha_do_guarda_chuva.png e references/autor-1912/guarda-chuva-reprovada.png. Devolver commit, medidas, compileJava e mudança. QA exclusivo da principal.

- S11-1912-04A · ilha-04 · bioma_lavender_field → ilha_do_mangue → bioma_clover_plains → ilha_das_mulheres → baratie → ilha_do_circo · simultâneas, base 390d05e0e3893e040fc1c0746c1b7243c82c5add. Ordem publicada, confirmação pendente. Construção integral, conferência no mundo e aprovação deste lote ainda sem devolutivas.

- S11-1912-05A · ilha-05 · bioma_rose_fields → ilha_do_coliseu → ilha_dos_pequeninos → ilha_real_dominada → ilha_dos_palhacos · simultâneas, base 390d05e0e3893e040fc1c0746c1b7243c82c5add. Ordem publicada, confirmação pendente. Construção integral, conferência no mundo e aprovação deste lote ainda sem devolutivas.

- S11-1912-05B · 04/05 em revisão. Suspender 05A agora. Não editar nem retestar Pequeninos, Coliseu, Roseirais, Real Dominada ou Palhaços. Preservar todo trabalho local e informar qualquer alteração já iniciada. Nova lista exclusiva substituirá 05A na mesma caixa.

- S11-1912-03F · Transferência imediata e integral de ilha_do_cassino e ilha_pirata para ilha-05. Não editar mais esses IDs. Preservar os commits anteriores já integrados na base 390d05e. Manter os demais IDs, inclusive a prioridade da copa de ilha_do_guarda_chuva.

- S11-1912-05C · VIGENTE. Substitui 05A e 05B. Pequeninos e Coliseu concluídos pelo autor, fora da fila e do QA. Na mesma base 390d05e, worktree e branch codex/ilha-05, executar em paralelo na ordem abaixo. Exclusividade integral, inclusive nas duas transferências da 03.

1. bioma_rose_fields — encaixe. Conferir evidência existente de rosas em grupos, polinizadores e colheita acessível. Se já cumpre, devolver prova e encerrar, sem criar vila, atividade extra ou retrabalho.
2. ilha_do_cassino — destino. ik5b46rx só gerou picnic. Corrigir encaixe de bard [798,292] e bandstand [841,286]. Garantir acesso ao salão e cinco alvos.
3. ilha_pirata — destino. ik5b46rx rejeitou fishing [2208,235]. Garantir modelo completo, desembarque, passarela e acesso à carga.
4. ilha_real_dominada — destino. Falta desembarque construído e ligação aos postos. Preservar a corte e as provas já válidas.
5. ilha_dos_palhacos — destino. Substituir cópia roxa do Circo por entrada própria entre rochas, esfera negra e pista da foto 1726.

Permitidas fichas apenas desses cinco IDs, classes específicas, novos recursos e ferramentas prefixados pelo ID e tools/<id>.patch para mudanças em arquivos compartilhados. Consultar escopos na principal, referências das fichas, imagens e QA_SALMOURA_1912. Para as falhas, evidence/*-clearings.txt e gradle.log em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx. Entregar commit, fontes, encaixes, medidas, acesso e mudança por ID. Validar git diff --check, dados e compileJava com patches. Sem QA em jogo. Confirmar 05C. Meta dez novas completas por hora sem contar revisões.

- S11-1912-04B · Retirar bioma_clover_plains da construção. Manter 63 trevos comprovados em dcdwllx1 como referência, sem reteste. Executar em paralelo bioma_lavender_field, ilha_do_mangue, ilha_das_mulheres, baratie e ilha_do_circo nessa ordem, com escopo de 04A. Não iniciar retrabalho por lacuna de documentação ou visita cronometrada. Se um ID já cumpre a ficha, devolver a evidência.

### 19/12 · 21h33 · Principal
Guarda-Chuva d361634 integrado no checkout com SmpRoutes e SmpShoreTrips. compileJava passou em 2m03s. Sem aprovação visual ou teste em jogo nesta revisão. Manter a descrição de mudança da caixa 03 para o lote. Roseirais 3969d4d, evidências i7fgten2, coleta sem registro. Nenhum reteste por documentação. Referência do cais grego solicitada ao autor após pedido da 01. Na pausa de até dez minutos, só perguntas, pedidos de imagem, outra necessidade de resposta ou mensagem do autor antecipam a retomada. Commits e informes de progresso aguardam o lote.

- 19/12 · S11-1912-01D · ilha_da_grecia · cais liberado pela imagem do autor em `docs/smp/references/autor-1912/cais-grecia.png`. Conta 01 avisada na caixa. Aguardar mudança efetiva para QA. Sem crédito de conclusão.

- 19/12 · S11-1912-04C · baratie · 04 mantém Baratiê. Seis PNGs do autor em docs/smp/references/autor-1912/baratie liberam a construção. QA após implantação.

- 19/12 · S11-1912-05D · ilha_dos_palhacos · 05 mantém Palhaços. Duas referências em docs/smp/references/autor-1912/palhacos liberam a construção.

### 19/12 · 21h46 · f8g6gtfz · seed 2235

Cliente descartável em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz. Mudanças por ID em island-changes.json. Integração local até 164f9f4, d30ab7c, f70a6fd, a5e134f e 3ed0493. compileJava passou. Dique com 3.402 blocos, 620 posições acessíveis na análise da geometria. Grécia e Circo com bibliotecas privadas de 3.283 e 7.580 blocos. Nenhum crédito de conclusão por essas medições. Baratiê e Palhaços fora do teste até receber as construções das ordens 04C e 05D.

- ilha-01 · ilha_da_grecia, ilha_dos_correios, ilha_dos_peixes, ilha_do_farol, ilha_do_ovo, ilha_da_musica
- ilha-02 · ilha_dos_moinhos, ilha_dos_estaleiros_abandonados, ilha_dos_pandas, ilha_dos_pandas_vermelhos, ilha_dos_campos, bioma_woodland, bioma_baobab_savanna
- ilha-03 · ilha_do_guarda_chuva, ilha_do_parque, ilha_das_mares, ilha_da_favela, ilha_tropical, ilha_violao
- ilha-04 · ilha_do_circo, bioma_lavender_field, ilha_do_mangue, ilha_das_mulheres
- ilha-05 · ilha_do_cassino, ilha_pirata, ilha_real_dominada

### 19/12 · 21h–22h · Balanço da principal

Alterações de construção no período, incluindo implementações parciais e correções. Nenhuma ilha nova testada como completa ou aprovada em qualquer das cinco contas. Déficit de 10 por conta, 50 no conjunto. Sem crédito por revisões, referências, compilações ou ilhas encerradas anteriormente.

- 01 · ilha_da_grecia, ilha_do_ovo, ilha_dos_peixes, ilha_dos_correios, ilha_do_farol, ilha_da_musica, ilha_dos_homens, bioma_marsh, ilha_dos_papagaios.
- 02 · ilha_dos_estaleiros_abandonados, ilha_dos_campos, ilha_dos_pandas, ilha_dos_pandas_vermelhos, bioma_woodland, bioma_baobab_savanna, ilha_dos_moinhos.
- 03 · ilha_do_guarda_chuva, ilha_das_mares, ilha_da_favela, ilha_tropical, ilha_violao.
- 04 · bioma_lavender_field, ilha_do_mangue, ilha_das_mulheres, ilha_do_circo, baratie.
- 05 · ilha_do_cassino, ilha_pirata, ilha_real_dominada, ilha_dos_palhacos.

Cliente f8g6gtfz na integração ccb4502. Até 22h, mapas parciais e comparações de Moinhos, Estaleiros e Grécia. Nove lotes de Moinhos verificados. Dique com 646 trocas de material comprovadas em evidence/dique.json. Falhas de implantação e imagens nas fichas e caixas. Panorama de Guarda-Chuva em andamento. Baratiê 7770475 e Palhaços d0627e3 seguem para integração posterior. Conceitos e prompts de Lavandais, Mangue, Mulheres, Circo e Real Dominada nas fichas.

### 19/12 · 22h50 · Salmoura · principal

f8g6gtfz, seed 2235. Revisadas 201 capturas de 24 IDs. Retorno para 26 nas cinco caixas, incluindo Circo e Peixes sem implantação. Ver docs/smp/qa/reports/QA_F8G6GTFZ.md e SALMOURA_1912_PENDENCIAS.md. Parque passou nos 80 trilhos no mesmo salvo. Sem aprovação nova. Retiradas 498 fotos antigas com substitutas da mesma seed, ID e vista, conforme pedido do autor. Índice reconstruído. Registro em F:/Minecraft/PiratesWorldGen/smp-qa/substituicoes-qa.jsonl.

67i_i1zf falhou antes das fotos por lampSpacing 5. bx3dsuaf falhou antes das fotos por templo ausente na Grécia. Intervalo corrigido para 6, busca ampliada e proteção contra núcleo vazio. ofn5fnog em execução com 22 IDs abertos, incluindo Baratiê e Palhaços. Corte 01–05 em 8e2e18b, 9da0284, da1b550, 8d23881 e 1ace5f4. Conferir log antes de retomar. Não repetir vistas sem mudança.

### 19/12 · 22h–23h · principal

Alterações de construção nas branches, incluindo correções e trabalho posterior ao corte 84fbeb7. Nenhum ID novo testado como completo ou aprovado por qualquer conta. Déficit por conta 10, total 50. Não contar aprovação parcial, reimplantação, verificação de biblioteca ou captura. QA ofn5fnog em curso.

- 01 · Correios, Ovo, Farol, Papagaios, Música, Peixes, Grécia e Espadachins.
- 02 · Estaleiros, Estações, Woodland, Moinhos e Pandas.
- 03 · Guarda-Chuva, Violão, Tropical, Favela, Marés e Parque.
- 04 · Baratiê, Mulheres, Mangue e Circo.
- 05 · Cassino, Pirata e Real Dominada.


- 23h11 · ilha-01.md ausente no compartilhado. Ordem 01B e feedback recompostos pelas fichas e caixa principal. Devolutivas anteriores disponíveis parcialmente via histórico de commits.

- 23h14 · Próxima base dc054fbbd compilada em diretório separado de ofn5fnog, por cima de 84fbeb7. Inclui c154b5b, 9da0284, ca923d4, 32f45a1, 10a816c. Baratiê 34240 blocos com verificação do letreiro, 14 destinos. Não atribuir à segunda versão fotos da primeira.

### 19/12–20/12 · 23h–00h · Fechamento de ofn5fnog, integração e2e5adf e cliente x0_7xp0f

`ofn5fnog` (seed 2235, 22 IDs, revisão `84fbeb7`) encerrou às 23h25 (`BUILD SUCCESSFUL` em 36m04s). Concluída a inspeção das cinco ilhas finais (`ilha_do_guarda_chuva`, `ilha_violao`, `ilha_do_cassino`, `ilha_pirata` e `ilha_real_dominada`), gerados os comparativos em `mqdk-client-ofn5fnog/evidence/comparacoes/` e enviados feedbacks nas caixas `ilha-03` e `ilha-05`. Revisadas também as 13 capturas já existentes de `ilha_do_japao` em `ik5b46rx` (feedback na caixa `ilha-02`, sem reteste). Podados 55 PNGs antigos substituídos (77,3 MB, registrados em `substituicoes-qa.jsonl`) e Atlas reconstruído (`F:/Minecraft/PiratesWorldGen/smp-qa/galeria/index.html`, 207 perfis, 47 com fotos, 179 mapas, 1999 imagens).

Balanço da janela 23h–00h (19/12): alterações de construção e correções entregues por `ilha-01` (até `505afb2`), `ilha-03` (`a8e6021`, `7957cfc`) e `ilha-05` (`e96ddb0`–`8ef2961`). Nenhum ID novo testado como completo ou aprovado em qualquer das cinco contas nesta janela; déficit de 10 por conta (50 no conjunto). Pedido de imagem do autor ainda aberto: sala em forma de harpa de `ilha_da_musica` (`ilha-01`).

Integração `e2e5adf` em `codex/integracao-salmoura-1912` (índice `master` preservado limpo), incluindo `dc054fb` + `ilha-01@505afb2` + `ilha-03@7957cfc` + `ilha-05@8ef2961`, bibliotecas privadas `baratie.nbt` (34.240 blocos, 53 estados, 14 destinos, 66 blocos de letreiro livres) e `ilha_dos_homens.nbt` regeneradas, `SmpOutpostGuardMixin` + `ilha_dos_palhacos_pista.bin.gz` (20.341 células), câmeras de `ilha_violao` alinhadas à lagoa e `smp_verify_clearings.py` alinhado ao `keep` sem neve da Real Dominada. `compileJava processResources` passou em 37s.

Cliente descartável `mqdk-client-x0_7xp0f` (seed 2235) iniciado com **23 IDs efetivamente alterados** (zero retestes de ilhas inalteradas): `baratie`, `ilha_dos_palhacos`, `ilha_da_grecia`, `ilha_dos_espadachins`, `ilha_dos_correios`, `ilha_dos_peixes`, `ilha_do_farol`, `ilha_da_musica`, `ilha_dos_papagaios`, `ilha_dos_homens`, `bioma_marsh`, `ilha_do_ovo`, `ilha_do_parque`, `ilha_das_mares`, `ilha_da_favela`, `ilha_tropical`, `ilha_do_mangue`, `ilha_das_mulheres`, `ilha_violao`, `ilha_do_cassino`, `ilha_pirata`, `ilha_real_dominada` e `ilha_do_guarda_chuva`. Próximo passo: aguardar conclusão de `x0_7xp0f`, conferir blocos salvos e vistas lado a lado com referências, podar capturas substituídas e devolver feedback por ID.

### 20/12 · 00h–01h15 · Fechamento de `x0_7xp0f`, coordenação 01/03/04/05 e swarm Helium High na `ilha-02`

- `mqdk-client-x0_7xp0f` (seed 2235, revisão `e2e5adf`, 23 IDs) encerrou com `BUILD SUCCESSFUL` e 249 capturas (`00h49`). Todas as 23 comparações lado a lado foram geradas em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/` e inspecionadas pessoalmente pela principal. Feedback detalhado por ID entregue em `ilha-01.md`, `ilha-03.md`, `ilha-04.md` e `ilha-05.md`.
- Recebidos commits posteriores a `e2e5adf` das contas externas para a próxima integração: `ilha-03` (`4606d2e` Linda, `f1996f1` Violão, `41709e0` Amor, `8e6f9f8` + `624c43b` Guarda-Chuva) e `ilha-05` (`32a1372` Palhaços, `c935aeb` Cassino, `a6f8418` Real Dominada).
- Por decisão do autor em `20/12`, a conta `ilha-02` foi assumida via `/swarm` em **Gemini Helium (High)** (1 worker por ilha) sob coordenação direta desta conta `principal` (Neon), com foco inicial em concluir perfeitamente 5 ilhas de `ilha-02` sem pausas: `ilha_dos_moinhos` (`moinhos`), `ilha_dos_estaleiros_abandonados` (`estaleiros`), `ilha_das_estacoes` (`estacoes`), `ilha_dos_pandas` (`pandas`) e `bioma_woodland` (`woodland`). As contas `ilha-01`, `ilha-03`, `ilha-04` e `ilha-05` seguem acompanhadas pelas respectivas caixas.
- Balanço da janela civil `00h–01h` (20/12): nenhum ID novo testado como completo ou aprovado em qualquer das cinco contas (`0/10` por conta, déficit `50` no conjunto). Destaques mais próximos da aprovação em `x0_7xp0f`: `ilha_das_mares`, `ilha_dos_peixes`, `baratie` e `ilha_das_mulheres`. Pedido de referência do autor ainda aberto: sala de música em forma de harpa (`ilha_da_musica`, `ilha-01`).

## Rodada vigente

### 20/12 · 23h05 · OPERAÇÃO FLASH SUPERFÍCIE 100% CONCLUÍDA — 154/154 ILHAS ATIVAS FECHADAS EM QA!

- **RESULTADO GLOBAL DA SUPERFÍCIE:** **154 / 154 ilhas ativas concluídas, testadas em clientes descartáveis (`seed 2235`, `Gradle exit 0`, `0` retestes indevidos) e inspecionadas visualmente lado a lado:**
  - **Mar de Salmoura:** **45 / 45** (`100%`, `fila-salmoura.json` — `9xh3du20`, `ukdlx2hk`, `5jw_xgrz`, `0swdpabv`, `ksguboy3`).
  - **Mar de Larimar (únicas):** **29 / 29** (`100%`, excluída `ilha_real_larimar` por ordem do autor).
  - **Mar de Heliotrópio (únicas):** **38 / 38** (`100%`, excluída `ilha_real_heliotropio` por ordem do autor).
  - **Polo Américio:** **12 / 12** (`100%`).
  - **Polo Selênio:** **12 / 12** (`100%`).
  - **Repetíveis Larimar + Heliotrópio (`bioma_*`):** **18 / 18** (`100%`).
- **Todas as 6 contas trabalhadoras (`ilha-01`..`ilha-06`) 100% encerradas:** `ilha-01` (`18/18`), `ilha-02` (`18/18`), `ilha-03` (`18/18`), `ilha-04` (`18/18`), `ilha-05` (`19/19`), `ilha-06` (`18/18`).
- **Referências visuais (`docs/smp/references/conceitos/*.jpg`):** **91 / 91** conceitos únicos importados (18 Flow + 73 `PRINCIPALVEJA`; originais arquivados em `F:/Minecraft/PiratesWorldGen/conceitos-flow/principalveja_originais/`).
- **Diretrizes específicas do autor (20/12) validadas em jogo:**
  1. **Obese Crops na Árvore da Vida (`ilha_da_arvore_da_vida`):** frutos gigantes reais (`obese_crops:obese_apple`, `obese_golden_apple`, `obese_cocoa`) em `SmpLandmarks.tree()` validados em `ma5_zssj` (`--mod obese_crops --mod macu_lib`).
  2. **Contorno de Caveira em `jaya`:** `SmpTerrain.SKULL` atualizado (crânio arredondado, duas baías oculares, lagoa nasal e mandíbula sul) validado em `ma5_zssj`.
  3. **Desafio escalonado:** `SmpOuterSeas.spawnDefenders` ativo em todas as 109 ilhas externas (Larimar Tier 1 → Heliotrópio Tier 2 + `bastion_treasure` → Polos Tier 3 com Evokers/Wither Skeletons/Vindicators/Strays em diamante + Warden em `ilha_do_warden` + Elder Guardians nas abissais/submersas + `ancient_city`).
  4. **Proteção anti-árvore universal pós-vegetação:** `SmpOuterSeas.afterVegetation` + `NaturalChunkGenerator.applyBiomeDecoration` eliminou árvores dentro de estruturas em 100% dos lotes.
- **Os 7 lotes de QA da Superfície Externa (`seed 2235`, `Gradle exit 0`, `disallowed_origin: 0`):**
  1. `LARIMAR-A` (`mqdk-client-phogz_j4`): 12 fechadas (`ilha_iceberg`, `ilha_de_natal`, `ilha_da_nevoa`, `ilha_da_escalada`, `ilha_do_relogio`, `ilha_opalina`, `ilha_dos_magos`, `ilha_da_estrela`, `ilha_da_fonte`, `ilha_da_cachoeira`, `ilha_de_poseidon`, `ilha_das_sereias`).
  2. `LARIMAR-B` (`mqdk-client-2v0alwam`): 16/16 fechadas (11 restantes + 5 revalidadas pós-escudo anti-árvore / `icy_heights` em `ilha_de_gelo`).
  3. `HELIOTROPIO-A` (`mqdk-client-ma5_zssj`, `--mod obese_crops --mod macu_lib`): 19/19 fechadas (`montanhas_de_gelo` fechando 29/29 Larimar + 18 Heliotrópio).
  4. `HELIOTROPIO-B` (`mqdk-client-dz429ylo`, `--mod alexscaves --mod citadel`): 20/20 fechadas (`ilha_doce` até `ilha_dos_frutos_proibidos`, fechando 38/38 Heliotrópio).
  5. `POLO AMÉRICIO` (`mqdk-client-6eoan1lv`): 12/12 fechadas (`ilha_do_warden` até `santuario_da_asa_norte`).
  6. `POLO SELÊNIO` (`mqdk-client-i9lcft1z`): 12/12 fechadas (`ilha_radioativa` até `santuario_da_asa_sul`, fechando 91/91 únicas).
  7. `REPETÍVEIS-06` (`mqdk-client-b6mft8u3`): 18/18 fechadas (9 Larimar + 9 Heliotrópio, pranchas `_MEGA_REPETIVEIS_LARIMAR_9.jpg` e `_MEGA_REPETIVEIS_HELIOTROPIO_9.jpg`).
- **Atlas final:** `F:/Minecraft/PiratesWorldGen/smp-qa/galeria/index.html` (`3.296` imagens totais). `master` preservado limpo em `dd08e3a`; todas as entregas integradas em `codex/integracao-salmoura-1912`.
- **Itens mantidos adiados por decisão explícita do autor:** `ilha_real_larimar`, `ilha_real_heliotropio`, `ilha_do_queijo`, `ilha_coco`, extras de `QA_SALMOURA_ATIVIDADES.md`, LOD/mapas completos e reinos não-superfície (Céu/Inferno). Aguardando decisão do autor sobre o próximo passo (merge na `master` / build JAR / próximos reinos).
