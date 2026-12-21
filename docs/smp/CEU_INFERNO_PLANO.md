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

## Etapas de Execução e Verificação

1. **Biblioteca NBT sanitizada (`tools/build_sky_hell_nbt.py` → `sky_hell.nbt`):** extrair/montar `burning_arena` (Cataclysm), `sky_arena`/`ice_arena` (SkyArena), `sky_whale_ship`, marcos `MoogsSoaringStructures` / `DungeonsArise` e estruturas comuns de Nether (`Luminous Nether` / `adorabuild` / `dungeons-and-taverns`), filtrando blocos desconhecidos para 1.21.1.
2. **Atlas, Terreno e Decoração Real (`SmpAtlas.java`, `SmpTerrain.java`, `NaturalBiomeSource.java`, `NaturalChunkGenerator.java`, `smp.json`, `smp_templates.json`):**
   - Reservar `ilha_do_vulcao` na linha 2 de Heliotrópio e alinhar o Inferno exatamente abaixo dela.
   - Gerar os 5 anéis contínuos + Rio de Lava Reto + bacia do Núcleo com vegetação/features reais dos biomas.
   - Implementar clusters regionais agrupados no Céu (10 regiões de biomas de mods + 3 regiões de nuvens/cristais em Afrodite) + 16 pontos de referência jogáveis com decoração real dos biomas sobre ilhas flutuantes.
3. **Motor de Estruturas, Bosses, Angel Pieces e Travessia (`SmpSkyHell.java`, `SmpAngelPieces.java`, `SmpRealmPortal.java`, `ModRegistries.java`, `ModCommands.java`):**
   - Implantar estruturas comuns nos 4 anéis externos, Burning Arena + Ignis no Núcleo, e os 16 marcos + descobertas leves nas ilhas celestes (com escudo pós-vegetação anti-árvore).
   - Registrar as 4 Angel Pieces (`asa_do_silencio`, `asa_da_ruina`, `asa_da_ascensao`, `asa_das_cinzas`), drop garantido do Ignis (e guardião de Afrodite), `SavedData` anti-perda e comandos `/pirates angel` e `/pirates tp`.
   - Ativar travessia funcional Vulcão ↔ Rio de Lava e Cachoeira/Altitude ↔ Mar Claro (Sable + jogador).
4. **Compilação e QA Isolado em Jogo (`F:`):** `gradlew compileJava processResources` + cliente descartável fotografando os 5 anéis, o Rio de Lava Reto, a Burning Arena + Ignis no Núcleo e os 3 mares celestes com clusters e marcos.
5. **Inspeção visual, atualização de docs e push para o GitHub.**
