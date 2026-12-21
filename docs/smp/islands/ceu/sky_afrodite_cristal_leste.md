# Espelhos de Afrodite

ID no preset `sky_afrodite_espelhos`.

- **Ilha** · A cavidade do geodo é o destino a pé. Dois afloramentos quebram a superfície azul com cristais inclinados e lâminas vítreas.
- **Peças** · Geodo de Cataclysm com barris, fonte prismática com luz âmbar e lascas de quartzo e ametista.
- **Vistas** · Vista aérea dos cristais sobre a nuvem, perfil da fonte e boca aberta do geodo.
- **Prova de conclusão** · Encontrar os dois afloramentos, caminhar até a abertura do geodo e alcançar os barris. Conferir apoio, cobertura e que o azul aparece entre os cristais.

## Seleção anterior e descartes

- `leste_geodo_visitavel` · Cataclysm 3.33, `data/cataclysm/structure/amethyst_nest.nbt`, prévia `27ebd34a`. 24×18×24, com interior preservado e embasamento claro.
- `leste_torre_de_amostras` · Moog’s Voyager Structures 5.2.1, `data/mvs/structure/1_21_0/houses/diorite_tower.nbt`, prévia `936fe254`. 19×24×19. O interior recebeu estantes em lugar dos barris dispersos.

O cristal de Moog `crystal/base.nbt` já foi usado em Magos. Optei pelo geodo com cavidade própria e pela torre de planta independente. O acervo do autor oferecia torres altas demais e com função de habitação.

## Correção após o QA `whb54818`

`espelhos_fonte_prismatica` (21 × 29 × 20) e `espelhos_lascas_refletoras` (17 × 21 × 13). A torre saiu para abrir espaço aos cristais. O geodo preserva a descoberta de interior.

Os afloramentos foram construídos a partir da imagem que o autor enviou. Os montes de calcita e neve assentam só nas posições das peças e as cascatas usam vidro e blocos luminosos fixos. O solver escolhe posição e rotação por seed, pede três descobertas por ilha e preserva a geração compartilhada entre as peças.

O catálogo de mods já tinha o geodo aproveitado e o `crystal/base.nbt` usado em outra ilha. Nos acervos de construções predominavam portais, ruínas ou peças para prospecção. A torre cristalina de `F:/Structure Pack` (21 × 44 × 29) apareceu nas duas vistas como construção com telhado azul sobre terreno gramado. Para a leitura de nuvem e cristal, descartei a árvore de praça do Phantom Node, o palácio pago identificado no Minecraft Schematics, a amostra 9 × 5 × 9 e a pagoda do Shulkr e a ilha maciça com dragão do Bloxelizer. Nenhum arquivo externo dessas páginas foi incorporado. [Phantom Node](https://market.phantom-node.com/post/amethyst-tree-a-3pi5kbb2) · [Minecraft Schematics](https://www.minecraft-schematics.com/schematic/29556/) · [Shulkr](https://www.shulkr.com/en/schematics/dMn2YxZciiDU/ametysth-build) · [Pagoda do Shulkr](https://www.shulkr.com/en/schematics/27PSen5IcTyb/floating-pagoda) · [Bloxelizer](https://bloxelizer.com/es/schematics/island-with-dragon)

[Referência do autor](../../references/conceitos/sky_afrodite_nuvens.jpg) · [Prévia dos seis afloramentos](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-qa1-comparacao.jpg>) · [Prancha do QA anterior](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/qa1-recorte.jpg>). Validar o encaixe na nova base das ilhas em jogo.

## Correção após o QA `6hjnppjo`

Fonte prismática (21 × 35 × 25) e lascas (17 × 26 × 19). A queda mais longa tem fios de até 15 blocos. Conferir os reflexos junto à fonte, a leitura do contraste entre âmbar e azul e o acesso ao geodo.

Cada afloramento leva agora duas cortinas luminosas em faces opostas, com alturas alternadas. O raio máximo de busca acompanha 80% do raio de cada ilha. O relevo da nuvem no entorno está com a ilha-06. A prova pede vistas de perfil e à noite, além da rota a pé. [Prévia dos modelos corrigidos](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-qa2-comparacao.jpg>) · [Pranchas resumidas do QA](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/qa2-recorte.jpg>).

## CI-2112-03D · Nuvens rosadas

Faixas rosadas quebram o branco em volta da fonte e das lascas. O novo `espelhos_cerejeira_no_prisma` (12 × 11 × 13) marca uma borda com uma copa isolada entre o terreno azul e a ametista.

O perfil pede quatro descobertas por ilha, das quais três trazem a paleta rosada. O terreno vem da base da principal. A prova adiciona uma vista lateral das manchas rosadas, das copas e das cascatas, bem como a confirmação em jogo dos quatro encaixes e da rota anterior. [Imagem do autor](../../references/conceitos/sky_afrodite_nuvens.jpg) · [Prévia das nove peças](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/afrodite-03d-comparacao.jpg>).
