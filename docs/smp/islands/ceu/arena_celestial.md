# Arena Celestial · CI-2112-02

§9.7, desafio Sky Arena. Ocupação pontual de combate, sem vila. Core `mb_celestial_arena` é estrutura inteira do mod SkyArena 1.3.6 (89×46×52, `data/skyarena/structure/sky_arena.nbt`); dois ângulos comparados no catálogo 24d04d13… . Altares do próprio mod preservados no NBT. Arquibancada em degraus de pedra-negra (`mb_celestial_stands`) e arsenal de descanso, planejamento e equipamento (`mb_celestial_armory`) separados, paleta vulcânica e luz âmbar do core.

- **Fontes e descartes:** SkyArena já é núcleo obrigatório. Moogs `arena_*` jigsaw são segmentos incompatíveis com núcleo inteiro; oito acervos sem arquibancada correspondente, Structure Pack `colosseum-by-ragedsky.nbt` arena completa, composição inadequada para anexar. [Phantom](https://market.phantom-node.com/), [Minecraft Schematics](https://www.minecraft-schematics.com/), [Shulkr](https://www.shulkr.com/en/schematics), [Bloxelizer](https://bloxelizer.com/schematics) consultados para anfiteatros; acessórios próprios sob medida, nenhum outro núcleo importado.
- **Percurso:** chegada pela tribuna, abastecimento no arsenal sorteado a 85–125 blocos e entrada no desafio. Retornar para ondas e recompensas conforme [wiki Demi's Sky Arena](https://github.com/JrDemiurg/DemisSkyArenaMod/wiki).
- **Prova:** principal documenta núcleo com altar funcional, chegada e degraus transitáveis, conexão com terreno, arsenal e ativação do desafio. Sem cliente worker. Imagem definitiva pendente.

Ferramenta de ficha `tools/smp_island.py` executada para este ID e interrompida pela asserção global de 207 IDs do preset; usei REFERENCIAS.md, MASTER_PLAN §9.7/9.8 e preset diretamente. Prévia offline em F:/Minecraft/PiratesWorldGen/ilha-02-ceu-build/build/ci-previews. A aprovação visual no mundo permanece com a principal.

## 21/12 · CI-2112-02B · Referência definitiva

[Imagem do autor](../../references/conceitos/arena_celestial.jpg). Coliseu circular de pedra cinza-clara e quartzo, borda e arquibancadas contínuas, pilares, ouro, bandeiras vermelhas e ponte frontal, piso com rosa dos ventos. Fundação e altar SkyArena preservados no NBT único; substituí as antigas bordas elevadas por uma única arquibancada em volta do piso contínuo, para eliminar a aparência de duas arenas aninhadas, com arco, ponte e desenho de bússola no piso. A antiga tribuna avulsa saiu. Arsenal em pedra-cinza e vidro vermelho permanece descoberta aleatória. QA: ponte contínua, circulação da arquibancada, recinto fechado e altar funcional, comparar fachada e piso com a referência.

## CI-2112-QA1 · correção em raio 95–125

O QA da revisão 02A mostrou arena pequena e escura. A arena branca-dourada de 02B foi ampliada a raio construído 84, ocupando 67–88% do diâmetro nominal da ilha, com recinto único e ponte. O armorial passa a ser alcova sob a arquibancada, evitando descoberta fora do raio. O altar SkyArena e fundação nativa permanecem, verificar ondas e percurso real.

## QA2 · APROVADA, restauração exata

Prancha _QA2_1, whb54818 → 6hjnppjo, base e30c6fb: coliseu branco-ouro aprovado pela principal. A versão 02C tinha ampliado a arena antes da resposta, mas não foi integrada nessa rodada. Restauro o perfil, arena e arsenal da versão 1845251 efetivamente testada, sem alteração dos blocos, para manter a aprovação. Reteste excluído.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Aqui se decide quem merece subir. A plateia é feita de vento.

- Desafio: Caçar monstros 16. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `simplyswords:tempest`.
- Minérios: minecraft:lapis_ore.
- Moradores na superfície: minecraft:goat, minecraft:breeze.
<!-- /motivo -->
