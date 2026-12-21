# Nuvens do Arco-Íris de Afrodite

ID no preset `sky_afrodite_arco_iris`.

- **Ilha** · A cisterna é a parada central. O quartzo claro enquadra o caminho, e o veio dourado orienta a chegada.
- **Peças** · Poço recortado de Moog’s Soaring, veio de cascatas âmbar e corredor entre dois grupos minerais.
- **Vistas** · Aproximação passando pelo veio, vista da água do poço e caminho entre os cristais.
- **Prova de conclusão** · Localizar o poço e os dois afloramentos, atravessar o corredor, verificar contenção da água e conferir os apoios nas bordas.

## Seleção anterior e descartes

- `oeste_poco_das_nuvens` · Moog’s Soaring Structures 2.3.1, `data/mss/structure/1_21_0/desert_well.nbt`, prévia `489d6154`. Recorte no plano inferior do reservatório. Removidos o maciço aéreo de pedra e os galhos de acácia. Superfície de quartzo e calcita.
- `oeste_refugio_partido` · Moog’s Voyager Structures 5.2.1, `data/mvs/structure/1_21_0/ruins/small_ruin.nbt`, prévia `b2fdf00d`. 17×14×13, com peça parcialmente aberta, baú e contraste claro da nuvem.

Comparei o poço desértico, os jardins suspensos e a mansão Witchisland em dois ângulos. Somente o poço funciona como parada pequena, e a ruína preserva o perfil de descoberta. Não foi importado terreno de outro mapa.

## Correção após o QA `whb54818`

`arco_iris_veio_luminoso` (23 × 28 × 16) e `arco_iris_corredor_de_quartzo` (23 × 18 × 15). A ruína saiu para liberar a circulação. A descoberta mantém o poço sem introduzir um segundo arco-íris.

Os afloramentos foram construídos a partir da imagem que o autor enviou. Os montes de calcita e neve assentam só nas posições das peças e as cascatas usam vidro e blocos luminosos fixos. O solver escolhe posição e rotação por seed, pede três descobertas por ilha e preserva a geração compartilhada entre as peças.

O catálogo de mods já tinha o geodo aproveitado e o `crystal/base.nbt` usado em outra ilha. Nos acervos de construções predominavam portais, ruínas ou peças para prospecção. A torre cristalina de `F:/Structure Pack` (21 × 44 × 29) apareceu nas duas vistas como construção com telhado azul sobre terreno gramado. Para a leitura de nuvem e cristal, descartei a árvore de praça do Phantom Node, o palácio pago identificado no Minecraft Schematics, a amostra 9 × 5 × 9 e a pagoda do Shulkr e a ilha maciça com dragão do Bloxelizer. Nenhum arquivo externo dessas páginas foi incorporado. [Phantom Node](https://market.phantom-node.com/post/amethyst-tree-a-3pi5kbb2) · [Minecraft Schematics](https://www.minecraft-schematics.com/schematic/29556/) · [Shulkr](https://www.shulkr.com/en/schematics/dMn2YxZciiDU/ametysth-build) · [Pagoda do Shulkr](https://www.shulkr.com/en/schematics/27PSen5IcTyb/floating-pagoda) · [Bloxelizer](https://bloxelizer.com/es/schematics/island-with-dragon)

[Referência do autor](../../references/conceitos/sky_afrodite_nuvens.jpg) · [Prévia dos seis afloramentos](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-qa1-comparacao.jpg>) · [Prancha do QA anterior](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/qa1-recorte.jpg>). Validar o encaixe na nova base das ilhas em jogo.

## Correção após o QA `6hjnppjo`

Veio luminoso (23 × 33 × 21) e corredor (23 × 24 × 21). A queda mais longa tem fios de até 16 blocos. Conferir a vista lateral das quedas junto ao corredor e a rota até a cisterna.

Cada afloramento leva agora duas cortinas luminosas em faces opostas, com alturas alternadas. O raio máximo de busca acompanha 80% do raio de cada ilha. O relevo da nuvem no entorno está com a ilha-06. A prova pede vistas de perfil e à noite, além da rota a pé. [Prévia dos modelos corrigidos](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-qa2-comparacao.jpg>) · [Pranchas resumidas do QA](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/qa2-recorte.jpg>).

## CI-2112-03D · Nuvens rosadas

O veio luminoso e o corredor ganharam nuvens de lã e terracota rosa. O novo `arco_iris_cerejeira_no_varadouro` (14 × 11 × 8) forma uma parada estreita com duas copas de alturas diferentes.

O perfil pede quatro descobertas por ilha, das quais três trazem a paleta rosada. O terreno vem da base da principal. A prova adiciona uma vista lateral das manchas rosadas, das copas e das cascatas, bem como a confirmação em jogo dos quatro encaixes e da rota anterior. [Imagem do autor](../../references/conceitos/sky_afrodite_nuvens.jpg) · [Prévia das nove peças](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-03d-comparacao.jpg>).
