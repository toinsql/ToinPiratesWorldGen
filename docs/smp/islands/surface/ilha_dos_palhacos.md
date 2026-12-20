# Ilha dos Palhaços

## Escopo vigente · 19/12

- **Ilha** — Destino de pista hostil.
- **Peças** — entrada entre rochas, esfera negra e pista sob lona própria.
- **Vistas** — esfera no horizonte, fachada e percurso.
- **Prova de conclusão** — usar a esfera como guia e atravessar a pista hostil.

## Revisão do autor · bloqueia o aceite

Reprovada a cópia roxa do Circo. Procurar outra silhueta e uma entrada ameaçadora visível entre rochas, com esfera escura acima do conjunto, conforme foto 1726. [Fachada de feira de horror](https://www.planetminecraft.com/project/elsas-cabinet-of-curiosities-american-horror-story-freak-show/) e [ruas do festival de twilightArcher](https://www.planetminecraft.com/project/traveling-circus-6502366/) apenas para direção visual. Verificar a aproximação noturna e a leitura da entrada a pé. Não reutilizar a tenda de ggia. Falta conjunto gratuito compatível.

As propostas antigas abaixo servem como registro do protótipo.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_dos_palhacos` · [L678](../../MASTER_PLAN.md#L678) · [Índice das referências](../REFERENCIAS.md) · Anotação 53

[1726](../../references/notebook/20261216_181726.jpg) Tenda sob bola escura, palhaços malvados, mágicos e circo. Lápis-lazúli e redstone anotados.

## Composição e atividade

Seguir a esfera negra e atravessar a pista hostil sob a lona. [Pesquisa de composição](https://www.planetminecraft.com/project/traveling-circus-6502366/). Sob a esfera escura, seguir o percurso invertido. Verificar a presença de hostis. Ilusões ainda pendentes. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `tent`. Fora do núcleo, procurar tent, garden_ruin, wood_camp em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:ominous_woods, alternativa minecraft:plains. Minérios — minecraft:lapis_ore.
- Superfície — minecraft:witch, minecraft:vindicator, alexsmobs:crow.
- Subsolo — minecraft:lush_caves com minecraft:cave_spider, minecraft:skeleton, minecraft:bat.
- Mesa de flechas com mão vazia — 8 `spider_eye` → 2 `fermented_spider_eye` e 8 `bone` → 1 `carved_pumpkin`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

- 19/12 · S11-1912-05D · ilha_dos_palhacos · Duas imagens do autor liberam a pista. Conta 05, base 3ed0493, manter arquivos de 05C e SmpClown*.java e tools/ilha_dos_palhacos.*. Compartilhados por patch. Abrir C:/Projetos/Mod/PiratesWorldGen/docs/smp/references/autor-1912/palhacos/fachada.png e arena.png no mesmo diretório. Seguir a planta da fachada (75 de frente, 32 de altura e 78 de profundidade). Lona vermelha e branca encaixada entre rochas, rosto na entrada, esfera negra suspensa. Arena circular com arquibancadas, bastidores e percurso hostil entre alvos, rampas, espinhos, aro de fogo e canhão até a boca oposta. Preservar encostas. Sem reutilizar Circo. Entregar commit, medidas, evidência de percurso e compileJava. QA pela principal.
[Fachada](../../references/autor-1912/palhacos/fachada.png) · [Arena](../../references/autor-1912/palhacos/arena.png)


### Histórico da entrega até 3ed0493 · preservar o escopo vigente

## S11-1912-05C · Peça pendente para o acesso e a pista

A esfera escura deve aparecer acima da abertura rochosa e ajudar o jogador a encontrar a entrada. No interior, a pista precisa permitir escolher entre atravessar o eixo exposto e contornar pelos lados. O ponto de retorno deve continuar reconhecível pela abertura e pela esfera.

A busca no catálogo de 225 JARs e no índice dos acervos por circo, tenda de espetáculo, carnaval e feira não revelou um conjunto com essa entrada e pista. A busca na biblioteca do autor encontrou `circus-tent.nbt`, 75 × 32 × 78, correspondente à tenda usada para Circo. Descartado para Palhaços pelo veto à cópia. Consulta externa em ordem:

1. [Phantom Node](https://market.phantom-node.com/explore?q=circus). Filtro consultado, sem candidato confirmável.
2. [Minecraft Schematics](https://www.minecraft-schematics.com/schematic/879/). A tenda de pixsay tem lona festiva e interior vazio. A publicação não confirma permissão de uso.
3. [Shulkr](https://www.shulkr.com/en/schematics/page/7). A tenda de ggia já corresponde à peça do Circo.
4. [Bloxelizer](https://bloxelizer.com/schematics). Busca por circo escuro, feira assombrada e pista sem candidato com entrada rochosa, esfera e interior utilizável.

Solicitada à principal uma vista específica da fachada e da pista de Palhaços. A foto 1726 descreve a relação entre as peças. Para seleção ou réplica, usar como escala de triagem um envelope de aproximadamente 75 × 32 × 78 para o corpo e deixar a altura da esfera em aberto até a referência. A medida de triagem vem da tenda já inventariada. O modelo final e a diferença de escala dependem da imagem do autor. Nenhuma peça externa incorporada.

A espera pela imagem acima terminou com a ordem 05D.
