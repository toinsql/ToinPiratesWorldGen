# Operação Céu e Inferno · Acabamento (21/12/2026)

Chefe: conta `principal`. Trabalhadoras: `ilha-01`..`ilha-06`. Ordens `CI-2112-01`..`CI-2112-06` nas caixas.

> **DECISÕES DO AUTOR · 21/12 · 12h20 (prevalecem sobre a distribuição acima)**
> 1. **Anéis do Inferno não devem ser super trabalhados:** são apenas biomas com estruturas geradas proceduralmente normais (peças prontas de mods, sorteadas pela grade). Nada de modelos próprios, cenografia ou paradas especiais. O Núcleo continua só Burning Arena + Ignis.
> 2. **Céu = grupos de ilhas com UMA ilha no centro, que é o marco.** As vizinhas do grupo são ilhas de um único bioma repetível. Implementado pela principal em `690010f` (`SmpAtlas.SKY_GROUP_BIOME`): Claro e Branco 5 vizinhas, Afrodite 4. Pares que dividem bioma ficam em grupos vizinhos: `porto_celeste`+`inicio_do_arco_iris` (sakura), `ilha_do_deus_do_mar_branco`+`arena_glacial` (snowblossom), `ilha_dos_anjos_biblicos`+`prisao_da_divindade` (nuvens).
> 3. **IDs reais de Afrodite no preset:** `sky_afrodite_nuvens`, `sky_afrodite_espelhos`, `sky_afrodite_arco_iris` (os nomes `_sul/_leste/_oeste` deste documento estavam errados). `final_do_arco_iris` é do mar Afrodite.
> 4. **Referências do autor importadas:** `docs/smp/references/conceitos/<id>.jpg` para os 16 marcos, 6 IDs do Inferno, `sky_afrodite_nuvens` e `ilha_flutuante_formato` (formato geral das ilhas do Céu).

## Por que reabrir

A implementação funcional (`99f12de` + `dedf9e0`, QA `kx0x0e9n`) está correta em **posição e regras** (alinhamento Vulcão → Rio → Núcleo, Ignis vivo, 4 Angel Pieces, travessia). O **visual e o conteúdo** ficaram muito abaixo do padrão Pequeninos / Campos de Trevo exigido pelo autor para TODAS as ilhas. Conferência pessoal das pranchas `_MEGA_INFERNO.jpg`, `_MEGA_CEU_1.jpg`, `_MEGA_CEU_2.jpg` em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-kx0x0e9n/evidence/comparacoes/` (defeitos efetivos documentados, não ajuste fino):

**Inferno**
- Rio de Lava Reto é uma faixa laranja plana entre paredes verticais lisas. Sem cânion, margens, quedas de lava, pontes, colunas de basalto ou pontos de parada.
- Flegetonte, Cemitério e Limbo aparecem como planícies vazias. Limbo mostra fragmentos soltos no ar e vazio. Quase nenhuma estrutura comum visível por anel.
- Núcleo: Burning Arena correta (manter), mas a bacia em volta é um disco liso.

**Céu**
- Os clusters aparecem como uma massa contínua gigante e não como 5–6 ilhas flutuantes vizinhas. Os topos são cúpulas lisas e as fotos `-baixo` mostram cascas finas e vazios pretos em vez de bases rochosas profundas.
- Repetição proibida: `sky_small_tower` em 6+ lugares, `sky_god_gate` nos três deuses, `sky_rainbow_arch` nos dois arco-íris e num cluster de Afrodite, `sky_castle_tower`/`sky_castle_ruin`/`sky_calcite_house` reciclados.
- Marcos pequenos sobre cúpulas vazias: Lua (cúpula cinza + torre mínima, deveria ser oca com crateras e interior), Rosquinha (não lê como rosquinha), Prisão (plataforma pequena), arco-íris (arco pequeno em morro de grama).
- Nunca fotografados: `ilha_dos_aeronautas`, `cidade_dourada_celeste`, `ilha_do_deus_do_mar_claro`, `estaleiro_das_nuvens`, `ilha_do_deus_do_mar_branco`, `final_do_arco_iris` e 9 dos 13 clusters.

> **Referências (21/12):** o autor vai enviar as imagens. Elas ficarão em `docs/smp/references/conceitos/<id>.jpg` (ex.: `porto_celeste.jpg`, `hell_cemiterio.jpg`). Enquanto não chegam, comece pela pesquisa de peças e pelas fichas; ao chegar a imagem do seu ID, ela passa a ser a referência obrigatória de silhueta, escala e composição.

## Base Git e arquivos exclusivos

- **Base obrigatória:** branch `codex/principal-ceu-inferno` @ **`d5f7801`** (= `dedf9e0` + infraestrutura de dados por conta). Crie `codex/<ID>-ceu-inferno` a partir de `d5f7801` (mesmo repositório; não precisa de fetch).
- **Infra nova (`SmpSkyHellData.java`):** cada conta edita **somente** `src/main/resources/data/tpirateswg/sky_hell/<ilha_0N>.json` e gera **somente** `run/config/tpirateswg/smp-structures/sky_hell_<ilha_0N>.nbt` com seu script `tools/sky_hell_<ilha_0N>.py` (reaproveite `remap_block`, `read_blocks_from_nbt`, `pack_model`, `extract_single`, `find_jar` de `tools/build_sky_hell_nbt.py` por import; não edite esse arquivo nem `sky_hell.nbt`).
- Terreno: `SmpTerrain.skyColumn(...)` pertence só a `ilha-06`; `SmpTerrain.hellColumn(...)` pertence só a `ilha-04`. Ninguém mais toca em `SmpTerrain.java`.
- Pedidos de mudança em Java compartilhado (`SmpSkyHell`, `SmpAtlas`, `SmpAngelPieces`, `SmpRealmPortal`, `smp_qa.py`) → **Devolutivas** da sua caixa; a principal implementa.

### Formato do JSON

```json
{
  "sky": [
    {
      "id": "porto_celeste",
      "loot": "minecraft:chests/...",
      "pieces": [
        {"model": "porto_cais", "library": "sky_hell_ilha_01", "dx": 0, "dz": 0, "turn": -1,
         "support": "minecraft:smooth_quartz", "supportDepth": 10},
        {"model": "dirigivel", "library": "sky_hell_ilha_01", "mode": "floating", "dx": 70, "dz": 20, "y": 170, "turn": 1}
      ],
      "discoveries": [
        {"model": "porto_mirante", "library": "sky_hell_ilha_01", "minRadius": 60, "maxRadius": 180, "turn": -1}
      ],
      "pickDiscoveries": 6
    }
  ],
  "hell": [
    {"ring": "cemiterio", "density": 55,
     "models": [{"model": "cripta_alta", "library": "sky_hell_ilha_05", "weight": 3,
                 "support": "minecraft:soul_soil", "loot": "minecraft:chests/nether_bridge"}]}
  ]
}
```

- `pieces`: posição fixa relativa ao centro da ilha. `mode` `ground` (padrão, exige chão real `top >= 100`) ou `floating` (`y` absoluto, sem sapata). `turn: -1` = rotação por seed. `boss: true` só onde a ordem mandar.
- `discoveries`: sorteadas por seed num anel `minRadius..maxRadius`, até 24 tentativas cada, sem sobreposição; `pickDiscoveries` quantas usar.
- `hell`: substitui por completo a lista do anel (`luxuria`, `flegetonte`, `cemiterio`, `limbo`). `density` = % das células de 256 blocos (máx. 90). O Núcleo não aceita perfil.
- Um id sem perfil mantém o comportamento antigo. Ids duplicados entre contas derrubam o carregamento: só use os seus.

## Regras (todas as contas)

1. Invariantes de [`CEU_INFERNO_PLANO.md`](../CEU_INFERNO_PLANO.md) sem exceção: Céu em `X = +96.000` e Inferno em `X = -96.000`; fórmula `hellEntry`/`hellCore` e rio reto de 112 blocos intocados; 1 bioma por anel; Núcleo **só** Burning Arena + Ignis; clusters agrupados; anti-árvore `afterVegetation`.
2. Ordem obrigatória por peça (AGENTS.md): mods instalados → 8 acervos → `F:/Structure Pack` → Phantom Node → Minecraft Schematics → Shulkr → Bloxelizer → pedir imagem ao autor via principal. Modelo próprio em Python só quando nada serve e só se ficar cinematográfico. Registrar buscas e descartes na ficha.
3. **Sem repetição** de modelo entre marcos/clusters (nem rotação/cor). Cada marco com identidade, atividade, segredo e motivo para voltar (pista → escolha → ação → consequência). Escala cheia, nada de miniatura sobre cúpula vazia.
4. Antes de cada ID: `python tools/smp_island.py <id>`, reabrir as fotos do caderno indicadas em `docs/smp/islands/REFERENCIAS.md`, pesquisar referências cinematográficas de Minecraft do tema e registrar links na ficha `docs/smp/islands/ceu/<id>.md` ou `docs/smp/islands/inferno/<anel>.md` (crie a pasta).
5. Sem cliente Minecraft, sem QA em jogo e sem subagentes: implemente, rode `gradlew.bat compileJava` (cache padrão, **nunca** `GRADLE_USER_HOME=.gradle/smp-home`), confira o NBT gerado e entregue. QA, fotos e aprovação são da principal.
6. Entrega em **Devolutivas**: ordem, IDs, commit, arquivos, fontes/descartes, compileJava, e uma linha `--mudanca "ID=alteração concreta"` por ID.
7. Meta: 10 IDs completos por hora por conta, sem teto. Avance nos outros IDs enquanto espera respostas.

## Distribuição vigente (34 IDs)

| Conta | Ordem | IDs (ordem de execução) |
|---|---|---|
| `ilha-01` | `CI-2112-01` | Mar Claro · `porto_celeste`, `ilha_dos_aeronautas`, `cidade_dourada_celeste`, `ilha_rosquinha`, `ilha_do_deus_do_mar_claro`, `inicio_do_arco_iris` |
| `ilha-02` | `CI-2112-02` | Mar Branco · `ilha_da_lua`, `ilha_das_baleias_voadoras`, `estaleiro_das_nuvens`, `ilha_do_deus_do_mar_branco`, `arena_celestial`, `arena_glacial`, `final_do_arco_iris` |
| `ilha-03` | `CI-2112-03` | Afrodite · `prisao_da_divindade`, `ilha_do_deus_de_afrodite`, `ilha_dos_anjos_biblicos`, `sky_afrodite_nuvens_sul`, `sky_afrodite_cristal_leste`, `sky_afrodite_nuvens_oeste` |
| `ilha-04` | `CI-2112-04` | Inferno terreno · `hell_rio_de_lava` (cânion), `hell_luxuria`, `hell_flegetonte`, `hell_cemiterio`, `hell_limbo`, `hell_nucleo_bacia` (relevo em `hellColumn`) |
| `ilha-05` | `CI-2112-05` | Inferno conteúdo · anéis `luxuria`, `flegetonte`, `cemiterio`, `limbo` (estruturas comuns, descobertas) + margens/paradas do rio |
| `ilha-06` | `CI-2112-06` | Céu terreno (`skyColumn`: silhueta flutuante, bases rochosas, separação das 5–6 ilhas por cluster, Lua oca, Rosquinha) + conteúdo dos 10 clusters de Mar Claro e Mar Branco |

Dependências: `ilha-01`, `ilha-02` e `ilha-03` não esperam o terreno novo; posicionem por `dx/dz` relativos e `minRadius/maxRadius` modestos. A principal integra o terreno (`ilha-04`, `ilha-06`) primeiro em cada lote e reconfere encaixe dos demais.
