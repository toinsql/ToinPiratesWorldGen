# Ilha do Deus de Afrodite

- **Ilha** · Destino de combate nas nuvens. O templo anuncia a guarda da Asa da Ascensão.
- **Peças** · Templo próprio, arena caminhável e acessos unidos. Só a peça da arena leva `boss: true`, com centro firme e espaço livre em Y+4. O pórtico `sky_god_gate` fica descartado.
- **Vistas** · Templo e arena legíveis da chegada, passagem entre ambos, centro do combate e vista posterior da ilha.
- **Prova de conclusão** · Entrar pelo templo, alcançar a arena, verificar surgimento do Arcanjo no centro, derrotá-lo e receber `tpirateswg:asa_da_ascensao` em jogo. Conferir apoios e saída.

## Seleção

`skyarena:sky_arena` (89×46×52, prévia `24d04d13`) tem piso vulcânico e é a arena de outro ID. O Parthenon YUNG’s (50×24×25, `ef9d2b31`) pertence à linguagem marítima já usada em Poseidon. No Trek, os santuários pequenos não comportam templo e combate. `big-temple.nbt` do Structure Pack (41×38×151, `099d3fd2`) é linear e horizontal, sem arena central. `greekhouse.schem` (37×54×45, `91e0d3d0`) tem composição de pagode residencial.

A pesquisa em Phantom Node não encontrou templo com essa função. [Medium Greek-esque Quartz Temple](https://www.minecraft-schematics.com/schematic/12165/) serve de comparação para o peristilo. [Greek Temple Villager Trading Hall](https://www.shulkr.com/en/schematics/uExXBtiu9btp/greek-temple-villager-trading-hall) tem 35×17×35 e interior comercial em arenito. [Temple](https://bloxelizer.com/schematics/temple-2) é uma pagoda de 492 blocos de largura. Foram descartados por escala, interior ou integração. Caderno 1805 inspecionado.

## Implementação de 21/12

**Modelo `afrodite_templo_e_arena` (113 × 55 × 113)**. A chegada passa pela arena circular com desenho dourado no piso, pela estátua alada com cetro e pela colunata com flores rosas. A escadaria conduz ao interior aberto sob a cúpula. O barril fica no interior, atrás da passagem.

Apenas esta peça recebe `boss: true`. A releitura do NBT confirmou piso em Y+3 e centro livre em Y+4 e Y+5. As duas posições dos Breezes têm apoio e altura livre. A escadaria foi verificada bloco a bloco na faixa central. Conferir em jogo a entrada, os apoios, o combate e a obtenção da Asa da Ascensão.

[Imagem do autor](../../references/conceitos/ilha_do_deus_de_afrodite.jpg). [Comparação em duas vistas](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-03b-comparacao.jpg>) e [elevação frontal](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/ilha_do_deus_de_afrodite-frente.png>). A composição, a luz e o encaixe no terreno seguem para avaliação visual da principal.

<!-- motivo -->
## Motivo de existir · 22/12/2026

O amor virou prisão. Quem ama a si mesmo não sai.

- Desafio: Caçar evoker, breeze, enderman 8. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `relics:ring_of_the_seven_deadly_sins`.
- Minérios: minecraft:emerald_ore.
- Moradores na superfície: minecraft:enderman, minecraft:evoker.
<!-- /motivo -->
