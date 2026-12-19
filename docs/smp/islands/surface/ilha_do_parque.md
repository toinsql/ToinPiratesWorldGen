# Ilha do Parque

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_do_parque` · [L676](../../MASTER_PLAN.md#L676) · [Índice das referências](../REFERENCIAS.md) · Anotação 44

[1724](../../references/notebook/20261216_181724.jpg) Parque abandonado, roda-gigante, montanha-russa, dinheiro escondido e comida.

## Composição e atividade

Seguir os trilhos até a roda-gigante e buscar ouro sob os assentos. [Pesquisa de composição](https://www.planetminecraft.com/project/abonded-carnival/). Conferir a roda contra o horizonte. Começar de carrinho ao sul e seguir a oeste. Testar o topo a sete blocos sobre a reta norte e as rampas energizadas. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `tent`. Fora do núcleo, procurar garden_ruin, tent, picnic em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:dead_forest, alternativa minecraft:plains. Minérios — minecraft:redstone_ore.
- Superfície — alexsmobs:crow, minecraft:fox, naturalist:hedgehog.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:cave_spider, minecraft:skeleton.
- Mesa de flechas com mão vazia — 8 `redstone` → 1 `minecart` e 4 `pumpkin` → 12 `cookie`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 19/12 · Ocupação pontual abandonada

[Referência de duas vistas](../../references/conceitos/ilha_do_parque.png). Sem moradores.

> Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas parque abandonado sem moradores, roda-gigante, montanha-russa, tenda, ruína de jardim, piquenique, dinheiro escondido e comida, floresta morta. A silhueta de uma imensa roda de gôndolas cor de cobre à contra-luz recortada por galhos nus de um bosque de árvores mortas, cores desbotadas e atmosfera melancólica, trilhos com curvas e rampas sobre terreno irregular. Em baixo, ponto de vista de um carrinho passando por baixo de uma gôndola com brilho discreto de ouro sob o assento. Sem cidade, vila, ruas, casas ou porto. Referência visual para mod Minecraft Java original, feita de blocos, sem texto. Díptico cinematográfico paisagem, acima chegada pelo mar vista do convés e abaixo vista de exploração a pé no mesmo lugar. Luz de fim de tarde e vegetação nativa preservada, escala de jogador. Sem HUD.

### 19/12 · Implementação em revisão

Depois de completar a volta de carrinho, a pista direciona para a cabine inferior da roda se ainda houver ouro no chão. Quando outro visitante já retirou o bloco, a mensagem muda. O alvo de Y79 no salvo antigo iwyh5pt0 contém terra. Verificar em nova implementação o momento em que a roda grava o bloco e a leitura após a coleta.

### 19/12 · [Atividade e3u0g_vn · 2235](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-e3u0g_vn/evidence/ilha_do_parque-activity.txt)

A gôndola inferior vermelha e o ouro estão no salvo novo. Não transportar a conclusão do mundo antigo. A clareira ainda é plana demais. Apenas pré-requisitos verificados, sem aprovação. [Comparação das sete capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-e3u0g_vn/evidence/atividades-review.jpg).

## 19/12 · Conjunto abandonado da foto 1724

A roda e os trilhos precisam ser vistos juntos sobre a mata morta. O registro e3u0g_vn mostra uma clareira plana com trilhos rentes ao chão. A roda e a volta retangular continuam provisórias. A busca nominal por roda e montanha-russa não encontrou peças nos mods, nos oito acervos ou nos 323 itens da pasta do autor. Na pesquisa web do Phantom Node não apareceu correspondência. No Minecraft Schematics, [roda de dus2ia](https://www.minecraft-schematics.com/schematic/23990/) e [montanha-russa de madeira de Raycka13](https://www.minecraft-schematics.com/schematic/13383/) de 74 × 92 × 34. A página de download da montanha-russa pediu login. Sem arquivos importados, licença confirmada ou inspeção 3D dos dois modelos. Shulkr e Bloxelizer não mostraram conjunto equivalente na busca inicial. Não considerar esgotada a pesquisa.
