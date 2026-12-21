# Plano Funcional — Inferno (5 Anéis + Rio Reto de Lava) e Céu (3 Mares + Regiões de Biomas + Pontos de Referência)

> **Decisões confirmadas pelo autor · 20/12/2026**
> 1. **3 Mares do Céu mantidos:** Mar Claro (sul), Mar Branco (centro) e Afrodite (norte, com Angel Piece e Prisão da Divindade).
> 2. **Escala média + alinhamento exato com a Ilha do Vulcão:**
>    - `ilha_do_vulcao` fixada na faixa média de Heliotrópio (linha 2, `Z ≈ 17.640`, `|X| ≤ 13.230` — meio termo entre a entrada em `Z = 6.300` e o Polo Selênio em `Z = 27.300`).
>    - **Inferno centrado em `(volcanoX - 96.000, volcanoZ - 13.500)`** com raio total **`13.500` blocos** (`5` anéis de **`2.700` blocos** cada).
>    - A **borda sul de Luxúria (boca do Rio de Lava Reto)** fica em **`(volcanoX - 96.000, volcanoZ)`** — **exatamente abaixo da Ilha do Vulcão** (`ΔX = -96.000, ΔZ = 0`)!
>    - **Rio de Lava Reto:** canal navegável de lava aberta (~112 blocos de largura, leito profundo `Y = 44`, margens esculpidas) seguindo em linha reta para o norte de `Z = volcanoZ` até a bacia do **Núcleo** em `Z = volcanoZ - 13.500`.
> 3. **Inferno simplificado por anel + Núcleo com Boss:**
>    - Cada um dos 4 anéis externos possui **1 bioma fixo**, mobs nativos e estruturas comuns de Nether (`Luminous Nether`, `adorabuild`, `dungeons-and-taverns`).
>    - **Apenas o Núcleo** recebe a estrutura principal monumental: **Burning Arena (`L_Ender's Cataclysm`)** com o boss **Ignis (`cataclysm:ignis`)** (fallback `Soberano Infernal` se Cataclysm não estiver carregado), que dropa o item real **`tpirateswg:asa_das_cinzas`** (*Angel Piece*).
> 4. **Céu leve no mesmo Overworld (`X = +96.000`) com aglomerados regionais por bioma:**
>    - Mesmo `ServerLevel` do Overworld (luz solar natural, sem sombra na superfície, chunks 100% descarregados quando vazios, compatível com `SmpTransit`).
>    - **Biomas repetíveis em regiões agrupadas (clusters):** em vez de espalhar cópias do mesmo bioma pelo mapa, cada bioma repetível forma **um único arquipélago regional** de 5–6 ilhas flutuantes próximas entre si (visíveis umas das outras no céu!).
>    - Mix de biomas bonitos dos mods (`skyris_vale`, `sakura_grove`, `lavender_field`, `flower_fields`, `chalk_cliffs`, `mystic_grove`, `enchanted_tangle`, `auroral_garden`, `snowblossom_grove`, `lush_stacks`) em ilhas flutuantes com vegetação real de bioma; **Afrodite** composta por nuvens sólidas, cristais, quartzo, ametista e ouro.
>    - **Pontos de referência jogáveis** (poucas ilhas únicas com atividades/arenas/estaleiros/templos): `porto_celeste`, `ilha_dos_aeronautas`, `ilha_rosquinha`, `cidade_dourada_celeste`, `inicio_do_arco_iris`, `ilha_do_deus_do_mar_claro`, `ilha_da_lua`, `arena_celestial` (`skyarena`), `arena_glacial` (`skyarena`), `ilha_das_baleias_voadoras` (`sky_whale_ship`), `estaleiro_das_nuvens`, `ilha_do_deus_do_mar_branco`, `final_do_arco_iris`, `ilha_dos_anjos_biblicos`, `ilha_do_deus_de_afrodite` (*Asa da Ascensão*), `prisao_da_divindade`.
> 5. **Travessia funcional incluída agora (`SmpRealmPortal.java`):**
>    - **Ilha do Vulcão ↔ Boca do Rio de Lava (Luxúria):** via `SmpTransit` para embarcações Sable + teleporte seguro com resistência a fogo para jogador/barco.
>    - **Ilha da Cachoeira / altitude alta (`Y ≥ 265` na Cachoeira ou `Y ≥ 295` livre) ↔ Mar Claro (`Porto Celeste` / `X + 96.000`):** com retorno suave ao cair abaixo de `Y ≤ 4` no Céu (`Slow Falling` sobre o oceano).
>    - **Angel Pieces reais em `tpirateswg`:** `asa_do_silencio`, `asa_da_ruina`, `asa_da_ascensao`, `asa_das_cinzas` (`fireResistant`, persistência em `SavedData`, recuperação automática se perdidas/destruídas, comandos `/pirates angel` e `/pirates tp`).

---

## Mapa de Coordenadas (Layout v2)

| Reino | Centro X | Limites / Raio | Observações |
|---|---:|---|---|
| **Superfície** | `0` | `X ∈ [-37.800, +37.800]`, `Z ∈ [-37.800, +37.800]` | `ilha_do_vulcao` em Heliotrópio linha 2 (`Z ≈ +17.640`, `|X| ≤ 13.230`) |
| **Inferno (5 anéis)** | `volcanoX - 96.000` | Raio `13.500` (`5 × 2.700` por anel), centro `Z = volcanoZ - 13.500` | Entrada do Rio de Lava Reto em `(volcanoX - 96.000, volcanoZ)` — exatamente abaixo do Vulcão |
| **Céu (3 mares)** | `+96.000` | `X ∈ [+87.000, +105.000]`, `Z ∈ [-11.500, +11.500]` | Mar Claro `Z ∈ [+3.500, +11.500]` · Mar Branco `Z ∈ [-3.500, +3.500]` · Afrodite `Z ∈ [-11.500, -3.500]` |

---

## Tabela dos 5 Anéis do Inferno

| Anel | Raio (do Núcleo) | Bioma Único | Mobs Principais | Minérios | Estruturas |
|---|---|---|---|---|---|
| **Luxúria** (externo) | `10.800–13.500` | `regions_unexplored:infernal_holt` | Piglin, Hoglin, Piglin Brute | `nether_gold_ore` | Comuns: casas carmesim, banco piglin, torres/postos |
| **Flegetonte** | `8.100–10.800` | `biomesoplenty:erupting_inferno` | Blaze, Magma Cube, Strider | `nether_quartz_ore` | Comuns: forjas/bastiões de pedra-negra, torres vulcânicas |
| **Cemitério** | `5.400–8.100` | `luminous_nether:ash_forest` (fallback `soul_sand_valley`) | Skeleton, Ghast, Luminous Nether | `nether_quartz_ore`, `coal_ore` | Comuns: cemitérios, criptas, santuários de almas |
| **Limbo** | `2.700–5.400` | `biomesoplenty:withered_abyss` | Wither Skeleton, Enderman | `ancient_debris` | Comuns: ruínas negras, prisões, torres sombrias |
| **Núcleo** (centro) | `0–2.700` | `biomesoplenty:crystalline_chasm` | Blaze, Magma Cube + **Ignis** | `nether_gold_ore`, `gold_ore` | **EXCLUSIVA:** Burning Arena (`cataclysm`) + **Ignis** → dropa **Asa das Cinzas** |

---

## Mapa dos 3 Mares do Céu — 13 Regiões Agrupadas (Clusters) e 16 Pontos de Referência

> **Regra obrigatória de distribuição no Céu:** biomas repetíveis NUNCA devem ser espalhados longe uns dos outros. Cada bioma repetível forma **um único arquipélago regional agrupado** (5–6 ilhas flutuantes vizinhas do mesmo bioma).

### 13 Arquipélagos Regionais Agrupados (`SmpAtlas.java` + `SmpTerrain.java`)

| Mar do Céu | Região / Cluster | Bioma Real | Estilo das Ilhas Flutuantes |
|---|---|---|---|
| **Mar Claro** (`Z ∈ [+3.500, +11.500]`) | `sky_claro_skyris` | `biomeswevegone:skyris_vale` | Prados aéreos esmeralda com floresta skyris |
| **Mar Claro** | `sky_claro_sakura` | `biomeswevegone:sakura_grove` | Cerejeiras rosadas em terraços flutuantes |
| **Mar Claro** | `sky_claro_lavender` | `biomesoplenty:lavender_field` | Campos lilases floridos sobre rocha aérea |
| **Mar Claro** | `sky_claro_flowers` | `biomesoplenty:flower_fields` | Jardins policromáticos suspensos |
| **Mar Claro** | `sky_claro_chalk` | `regions_unexplored:chalk_cliffs` | Penhascos brancos de giz com topo verde |
| **Mar Branco** (`Z ∈ [-3.500, +3.500]`) | `sky_branco_mystic` | `biomesoplenty:mystic_grove` | Bosques místicos rosados/roxos |
| **Mar Branco** | `sky_branco_enchanted` | `biomeswevegone:enchanted_tangle` | Floresta encantada em camadas |
| **Mar Branco** | `sky_branco_auroral` | `biomesoplenty:auroral_garden` | Jardins aurorais claros e brilhantes |
| **Mar Branco** | `sky_branco_snowblossom` | `regions_unexplored:snowblossom_grove` | Flores nevadas de altitude |
| **Mar Branco** | `sky_branco_lush` | `biomeswevegone:lush_stacks` | Pilares/ilhas exuberantes suspensas |
| **Afrodite** (`Z ∈ [-11.500, -3.500]`) | `sky_afrodite_nuvens_sul` | `biomesoplenty:auroral_garden` | Nuvens sólidas brancas, quartzo e cristais |
| **Afrodite** | `sky_afrodite_cristal_leste` | `biomeswevegone:enchanted_tangle` | Nuvens + ametista, quartzo e detalhes dourados |
| **Afrodite** | `sky_afrodite_nuvens_oeste` | `regions_unexplored:snowblossom_grove` | Nuvens brancas elevadas com cristais celestes |

### 16 Pontos de Referência Jogáveis (`SmpSkyHell.java` + `sky_hell.nbt`)

| Mar do Céu | ID do Marco | Fonte / Estrutura Principal | Função / Atividade |
|---|---|---|---|
| **Mar Claro** | `porto_celeste` | `mss` / cais aéreo | Chegada oficial a partir da Cachoeira/altitude |
| **Mar Claro** | `ilha_dos_aeronautas` | `mss` / hangar e dirigíveis | Ponto de exploração aérea e suprimentos |
| **Mar Claro** | `ilha_rosquinha` | Anel flutuante + anel central | Silhueta icônica com lagoa/vazio central |
| **Mar Claro** | `cidade_dourada_celeste` | `mss` / cidade dourada | Centro aéreo dourado com exploração e saque |
| **Mar Claro** | `inicio_do_arco_iris` | Arco prismático + marco | Extremidade sul da rota do arco-íris |
| **Mar Claro** | `ilha_do_deus_do_mar_claro` | Santuário celeste | Marco divino do Mar Claro |
| **Mar Branco** | `ilha_da_lua` | Cratera lunar / `end_stone` | Marco lunar elevado com exploração temática |
| **Mar Branco** | `arena_celestial` | `skyarena:sky_arena` | Arena aérea de combate (`SkyArena`) |
| **Mar Branco** | `arena_glacial` | `skyarena:ice_arena` | Arena glacial flutuante (`SkyArena`) |
| **Mar Branco** | `ilha_das_baleias_voadoras` | `sky_whale_ship` | Grande navio/baleia voadora explorável |
| **Mar Branco** | `estaleiro_das_nuvens` | Estaleiro aéreo | Construção/reparo naval nas nuvens |
| **Mar Branco** | `ilha_do_deus_do_mar_branco` | Templo celeste branco | Marco divino do Mar Branco |
| **Mar Branco** | `final_do_arco_iris` | Arco prismático + tesouro | Extremidade norte do arco-íris |
| **Afrodite** | `ilha_dos_anjos_biblicos` | Monumento angelical | Marco temático de anjos em Afrodite |
| **Afrodite** | `ilha_do_deus_de_afrodite` | Templo de Afrodite + Arcanjo | Boss/guardião que dropa **`tpirateswg:asa_da_ascensao`** |
| **Afrodite** | `prisao_da_divindade` | Prisão monumental + 4 pedestais | Altar final das 4 *Angel Pieces* |

---

## Arquitetura & Mapa de Arquivos (Implementado em `99f12de`)

| Arquivo | Responsabilidade |
|---|---|
| `tools/build_sky_hell_nbt.py` → `run/config/tpirateswg/smp-structures/sky_hell.nbt` | Extrai, monta (ex.: Burning Arena 85×82×85 a partir das peças do Cataclysm) e sanitiza os **43 modelos** (`1,38 MB`) de Inferno e Céu para Minecraft 1.21.1. Sempre reconstruir o NBT por este script. |
| `src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpAtlas.java` | Fixa `ilha_do_vulcao` em Heliotrópio linha 2 (`Z ≈ 17.640`, `|X| ≤ 13.230`), calcula `hellEntry = (volcanoX - 96.000, volcanoZ)` e `hellCore = (volcanoX - 96.000, volcanoZ - 13.500)`, define os 5 anéis (`5 × 2.700`), os 3 mares do Céu (`X = +96.000`), os 13 clusters regionais e os 16 marcos. |
| `src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpTerrain.java` | Esculpe os 5 anéis contínuos, o **Rio de Lava Reto** (`112` blocos livres até o Núcleo), a bacia do Núcleo e as ilhas flutuantes do Céu (incluindo nuvens/cristais de Afrodite, cratera da Lua e formato Rosquinha). |
| `src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpSkyHell.java` | Implanta estruturas comuns nos anéis 1–4, **somente** a Burning Arena + `cataclysm:ignis` + `2x cataclysm:ignited_revenant` no Núcleo, os 16 marcos + descobertas leves no Céu e o escudo pós-vegetação `afterVegetation` anti-árvore dentro de estruturas. |
| `src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpAngelPieces.java` | Registra e controla as 4 *Angel Pieces* reais (`tpirateswg:asa_do_silencio`, `asa_da_ruina`, `asa_da_ascensao`, `asa_das_cinzas`), `fireResistant`, persistência em `SavedData`, drops dos 4 guardiões/bosses (Américio, Selênio, Afrodite e Ignis no Núcleo) e **ativação cooperativa da Bênção Celestial** ao encaixar as 4 peças nos pedestais da `prisao_da_divindade`. |
| `src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpRealmPortal.java` | Travessia ativa: **Ilha do Vulcão ↔ Boca do Rio de Lava (Luxúria)** e **Cachoeira / altitude (`Y ≥ 265` ou `Y ≥ 295`) ↔ Porto Celeste / Céu (`X + 96.000`)**, com suporte a embarcações Sable (`SmpTransit`) e retorno seguro com `Slow Falling` ao cair do Céu (`Y ≤ 4`). |
| `src/main/java/com/com/toin/tpirateswg/tpirateswg/NaturalBiomeSource.java` & `NaturalChunkGenerator.java` & `SmpEcology.java` | Resolvem biomas reais dos mods nos 5 anéis e nos 13 clusters celestes, executam decoração real de bioma (`super.applyBiomeDecoration`) e spawns coerentes por anel/mar. |
| `src/main/java/com/com/toin/tpirateswg/tpirateswg/ModRegistries.java` & `ModCommands.java` | Registram os 4 itens `asa_*` e os comandos `/pirates tp <destino>` e `/pirates angel <status|locate|recover>`. |
| `src/main/resources/data/tpirateswg/worldgen/world_preset/smp.json` | Preset SMP v2 com todas as definições dos 5 anéis, 3 mares celestes e biomas de mods. |

---

## Regras Obrigatórias para Trabalhadores e Futuro Chefe

Ao trabalhar em qualquer melhoria, revisão, estrutura extra ou teste de Céu/Inferno, **preservar sem exceção**:
1. **Mesmo Overworld (`X = -96.000` Inferno, `X = +96.000` Céu):** nunca colocar ilhas celestes acima da superfície (`X ≈ 0`) para não gerar sombra nem carregar chunks desnecessários.
2. **Alinhamento exato Vulcão → Rio de Lava Reto → Núcleo:** nunca alterar a fórmula `hellEntry = (volcanoX - 96.000, volcanoZ)` nem a linha reta do rio de lava (`112` blocos livres) até `(volcanoX - 96.000, volcanoZ - 13.500)`.
3. **1 bioma fixo por anel + Núcleo exclusivo do Boss:** nos 4 anéis externos colocar apenas mobs e estruturas comuns do tema; no Núcleo, **somente** a Burning Arena + **Ignis** dropando `tpirateswg:asa_das_cinzas`.
4. **Clusters agrupados no Céu:** cada bioma repetível do Céu permanece em **uma única região agrupada** de 5–6 ilhas vizinhas; nunca espalhar ilhas do mesmo bioma por todo o mapa.
5. **Proteção anti-árvore e sanitização NBT:** toda estrutura nova entra via `tools/build_sky_hell_nbt.py` → `sky_hell.nbt` (filtrando `jigsaw`, `structure_block` e blocos inexistentes em 1.21.1) e permanece protegida por `SmpSkyHell.afterVegetation`.
6. **Dependências obrigatórias no cliente QA de Céu/Inferno:** incluir `--biomes --mod cataclysm --mod curios --mod lionfishapi --mod luminous_nether --mod blueprint --mod skyarena` ao rodar `tools/smp_qa.py`.
7. **Git / GitHub:** o trabalho SMP vive na branch `codex/integracao-salmoura-1912` (mantendo `master` local em `dd08e3a` e `run/saves` intocado). O remoto GitHub válido é **`github`** (`https://github.com/toinsql/ToinPiratesWorldGen.git`).

---

## Status Atual e Evidência de QA (21/12/2026)

- **Estado:** **IMPLEMENTADO, COMPILADO (`BUILD SUCCESSFUL`), VALIDADO EM JOGO (`mqdk-client-kx0x0e9n`) E PUBLICADO NO GITHUB (`99f12de` em `ToinPiratesWorldGen`).**
- **Prova em jogo (`mqdk-client-kx0x0e9n`, `seed 2235`, `Gradle exit 0`, `disallowed_origin: 0`, 67 capturas):**
  - Alinhamento exato verificado: `volcano=(-8872, 17712)` → `hellEntry=(-104872, 17712)` → `hellCore=(-104872, 4212)`.
  - Boss vivo confirmado na Burning Arena (85×82×85): `cataclysm:ignis=1` e `cataclysm:ignited_revenant=2`.
  - Pranchas inspecionadas visualmente: `_MEGA_INFERNO.jpg`, `_MEGA_CEU_1.jpg`, `_MEGA_CEU_2.jpg` em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-kx0x0e9n/evidence/comparacoes/`.
  - Nota técnica: o script `tools/smp_qa.py` retornou exit 1 apenas porque o validador antigo de nomes de fotos da superfície exige sufixos `-mar`/`-chao`/`-noite`/`-map`, enquanto as fotos novas de Céu/Inferno usam `-rio`/`-baixo`; o cliente Minecraft e todas as 67 fotos passaram limpos (`Gradle exit 0`).
- **Próximas frentes opcionais (aguardam escolha do autor):**
  1. Build do JAR de release e merge final na `master` local.
  2. Teste de sobrevivência/multiplayer ponta a ponta (etapa 23: travessia real de barco Sable pelo Vulcão → Rio de Lava → Ignis → Asa das Cinzas e Cachoeira → Céu → Afrodite → Prisão da Divindade).
  3. Ativação cooperativa da *Celestial Blessing* com as 4 *Angel Pieces* nos 4 pedestais da Prisão da Divindade.
  4. `ilha_real_larimar`, `ilha_real_heliotropio`, ou extras adiados em `docs/smp/qa/reports/QA_SALMOURA_ATIVIDADES.md` / LOD.
