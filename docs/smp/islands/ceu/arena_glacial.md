# Arena Glacial · CI-2112-02

§9.7, variante glacial de Sky Arena. Ocupação pontual de combate na neve. Core `mb_ice_arena`: SkyArena 1.3.6, `data/skyarena/structure/ice_arena.nbt` 134×78×115, prévia 2b203062… com espetos de quartzo e gelo, altares nativos preservados. `mb_glacial_stands` é tribuna curva de gelo compacto e quartzo; `mb_glacial_refuge` abrigo com teto triangular de gelo, bancadas e suprimentos.

- **Fontes:** núcleo de mod preferencial obrigatório. Moogs `frozen_pond` é lago congelado compartilhado no Céu, não apoio de arena. Oito acervos: Trek `ice_fort` reaproveitado em Larimar, `tower_of_ice` estreita; ATi `ice_tribe` assentamento, fora do escopo. Structure Pack `elsa-spalace.nbt` tem 132×177×153, palácio de outra função, ultrapassa margem vertical. [Phantom](https://market.phantom-node.com/), [Minecraft Schematics](https://www.minecraft-schematics.com/), [Shulkr](https://www.shulkr.com/en/schematics), [Bloxelizer](https://bloxelizer.com/schematics) consultados, sem peça de tribuna em continuidade com o core. Acessórios próprios de tamanho compatível.
- **Percurso:** atravessar tribuna de gelo (chegada dz=94), buscar abrigo térmico e suprimentos antes de acionar altar. Voltar para novas ondas do Sky Arena.
- **Prova:** inspeção do altar, borda de gelo, acessos e desníveis, abrigo, nenhuma estrutura enterrada ou árvore dentro, comparar com a arena Celestial e referência do autor quando chegar.

Ferramenta de ficha `tools/smp_island.py` executada para este ID e interrompida pela asserção global de 207 IDs do preset; usei REFERENCIAS.md, MASTER_PLAN §9.7/9.8 e preset diretamente. Prévia offline em F:/Minecraft/PiratesWorldGen/ilha-02-ceu-build/build/ci-previews. A aprovação visual no mundo permanece com a principal.

## 21/12 · CI-2112-02B · Referência definitiva

[Imagem do autor](../../references/conceitos/arena_glacial.jpg). Arena circular contínua de gelo com ponte de acesso, arco de entrada, piso azul e espinhos gigantes de gelo apontados para fora. A fundação nativa Ice Arena e altares permanecem no núcleo; os antigos espinhos internos foram substituídos pelos espinhos no perímetro e pela arquibancada única em gelo compacto/azul, arquibancadas contínuas e estacas afuniladas no perímetro. Ponte e arco conectados ao mesmo modelo, tribuna avulsa removida. Refúgio separado permanece descoberta. QA: confirmar altar, piso, escada/ponte, espinhos ao redor e vista sem lacunas de estrutura; atenção ao encaixe das grandes fundações com terreno real.

## CI-2112-QA1 · APROVADA, preservação

A principal aprovou visualmente a coroa de gelo da versão 02A no QA whb54818. A revisão 02B tinha sido entregue antes dessa confirmação. Restaurei o perfil e os três modelos exatos da revisão aprovada (núcleo Ice Arena, tribuna e refúgio de gelo), sem alteração de blocos pelo worker. Este ID não entra nas justificativas de reteste da ilha-02.

## QA2 · regressão observada na versão 02B

Base e30c6fb usou o recipiente circular grande da 02B e não o restauro de 02C. _QA2_1 mostra borda baixa e área branca. A solução pedida (voltar ao modelo anterior) já foi feita em 4d5e5bd: os três NBTs e perfil JSON de 02A foram restaurados bloco a bloco. Agora o reteste do ID é justificado pela regressão registrada e restauração efetiva em relação ao QA2.

<!-- motivo -->
## Motivo de existir · 22/12/2026

O gelo lembra cada golpe. O campeão ainda está de pé dentro dele.

- Desafio: Vencer o campeão mm:frostmaw Campeão_do_Gelo. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `simplyswords:icewhisper`.
- Minérios: minecraft:diamond_ore.
- Moradores na superfície: minecraft:stray, alexsmobs:snow_leopard.
<!-- /motivo -->
