# Nuvens de Ametista de Afrodite

ID no preset `sky_afrodite_nuvens`.

- **Ilha** · O sinal arruinado orienta a chegada. Os cristais púrpura e as fitas de luz dão escala e direção junto às bordas.
- **Peças** · Sinal de Moog’s Voyager, cascata de nuvem com cristais de duas cores e buquê alto de ametista.
- **Vistas** · Aproximação com ilhas irmãs, corte lateral da cascata ao entardecer e acesso ao sinal.
- **Prova de conclusão** · Encontrar o sinal e os dois afloramentos, distinguir as fitas de luz da nuvem e chegar à base dos cristais. Conferir que os vãos entre as ilhas continuam livres.

## Seleção anterior e descartes

- `sul_arco_das_nuvens` · Aquamirae 7.2.13, `data/aquamirae/structure/surface/arch.nbt`. Prévia `9656dff3`. Geometria 45×28×39, com gelo remodelado em calcita, quartzo e lã branca.
- `sul_sinal_apagado` · Moog’s Voyager Structures 5.2.1, `data/mvs/structure/1_21_0/ruins/ruined_beacon.nbt`. Prévia `3eb13d9f`. Ruína 19×9×20 em quartzo e calcita com marcador de ouro bruto.

A inspeção local em dois ângulos favoreceu as duas peças de mod por escala e função. Os portais monumentais do acervo do autor ficam fora deste repetível. O cenário dispensa arco-íris e povoação.

## Correção após o QA `whb54818`

`nuvens_cascata_dourada` (21 × 31 × 19) e `nuvens_buque_de_ametista` (15 × 22 × 15). O arco de Aquamirae de 45 blocos de largura saiu para liberar terreno. O sinal continua como parada navegável.

Os afloramentos foram construídos a partir da imagem que o autor enviou. Os montes de calcita e neve assentam só nas posições das peças e as cascatas usam vidro e blocos luminosos fixos. O solver escolhe posição e rotação por seed, pede três descobertas por ilha e preserva a geração compartilhada entre as peças.

O catálogo de mods já tinha o geodo aproveitado e o `crystal/base.nbt` usado em outra ilha. Nos acervos de construções predominavam portais, ruínas ou peças para prospecção. A torre cristalina de `F:/Structure Pack` (21 × 44 × 29) apareceu nas duas vistas como construção com telhado azul sobre terreno gramado. Para a leitura de nuvem e cristal, descartei a árvore de praça do Phantom Node, o palácio pago identificado no Minecraft Schematics, a amostra 9 × 5 × 9 e a pagoda do Shulkr e a ilha maciça com dragão do Bloxelizer. Nenhum arquivo externo dessas páginas foi incorporado. [Phantom Node](https://market.phantom-node.com/post/amethyst-tree-a-3pi5kbb2) · [Minecraft Schematics](https://www.minecraft-schematics.com/schematic/29556/) · [Shulkr](https://www.shulkr.com/en/schematics/dMn2YxZciiDU/ametysth-build) · [Pagoda do Shulkr](https://www.shulkr.com/en/schematics/27PSen5IcTyb/floating-pagoda) · [Bloxelizer](https://bloxelizer.com/es/schematics/island-with-dragon)

[Referência do autor](../../references/conceitos/sky_afrodite_nuvens.jpg) · [Prévia dos seis afloramentos](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-qa1-comparacao.jpg>) · [Prancha do QA anterior](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/qa1-recorte.jpg>). Validar o encaixe na nova base das ilhas em jogo.

## Correção após o QA `6hjnppjo`

Cascata dourada (21 × 35 × 23) e buquê (15 × 28 × 21). A queda mais longa tem fios de até 16 blocos. Conferir se ambas aparecem na vista entre as ilhas e se o sinal continua acessível.

Cada afloramento leva agora duas cortinas luminosas em faces opostas, com alturas alternadas. O raio máximo de busca acompanha 80% do raio de cada ilha. O relevo da nuvem no entorno está com a ilha-06. A prova pede vistas de perfil e à noite, além da rota a pé. [Prévia dos modelos corrigidos](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-qa2-comparacao.jpg>) · [Pranchas resumidas do QA](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/qa2-recorte.jpg>).

## CI-2112-03D · Nuvens rosadas

Dois afloramentos receberam bordas de lã rosa e magenta entre a calcita e as cascatas. O novo `nuvens_cerejeira_no_espigao` (15 × 10 × 10) forma uma parada de duas copas perto da crista.

O perfil pede quatro descobertas por ilha, das quais três trazem a paleta rosada. O terreno vem da base da principal. A prova adiciona uma vista lateral das manchas rosadas, das copas e das cascatas, bem como a confirmação em jogo dos quatro encaixes e da rota anterior. [Imagem do autor](../../references/conceitos/sky_afrodite_nuvens.jpg) · [Prévia das nove peças](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-03d-comparacao.jpg>).
