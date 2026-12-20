# Ilha do Parque

## Escopo vigente · 19/12

- **Ilha** — Parque abandonado (vila ou destino com atividade central).
- **Peças** — roda única, circuito de madeira, tenda, ruína, piquenique e esconderijo.
- **Vistas** — frente da roda, lateral da pista, embarque e estação.
- **Prova de conclusão** — completar uma volta e localizar o ouro sob a gôndola.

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

## 19/12 · S11-1912-03B · Acesso à cabine vermelha e volta de carrinho por seed

Aplicar tools/ilha_do_parque.patch em salmoura.json e SmpPorts. Conferi a foto 1724, o conceito e os dois ângulos de tent, picnic e garden_ruin da biblioteca local. Mantidos a tenda com camas e baús e o piquenique com barril. A ruína pequena não substitui atração. A busca de roda e montanha-russa registrada acima continua aberta. Nenhuma peça externa importada.

Conjunto deslocado pela seed em até 31% do raio por eixo, inclusive os trilhos antes desenhados pelo centro absoluto. No circuito existente, 128 células com dois vizinhos cada, diferença de altura até um, inclinações em todos os degraus e quatro marcos nas cotas 0,0,7,0. Impulsão a cada seis blocos nos lados e nas rampas. Escolher trocar redstone pelo carrinho ou abastecer-se na tenda, fazer a volta e procurar o brilho sob a cabine de baixo. Três degraus levam ao assento, com duas células livres e acesso lateral ao esconderijo. A pista distingue saque disponível e retirado.

compileJava e compilação do patch passaram. Verificar partida a oeste desde o sul, curvas, iluminação, subida a pé e retirada por baixo. A silhueta e a clareira ainda divergem da referência. Sem aceite.

## 19/12 · S11-1912-03B · Uma ruína externa sem repetir tenda e piquenique

A inspeção cruzada encontrou tent e picnic tanto no conjunto da roda quanto na lista externa. O complemento tools/ilha_do_parque_jardim.patch deixa só garden_ruin em uma clareira calculada por seed. A tenda e o piquenique continuam ao lado dos trilhos. JSON e compilação conjunta conferidos. Verificar ocorrência única no salvo novo.

Na nova busca, o [Phantom Node](https://market.phantom-node.com/post/my-little-pony-2nyvuxqd) retornou uma montagem temática incompatível. Minecraft Schematics exigiu login nos downloads das rodas de [dus2ia](https://www.minecraft-schematics.com/schematic/23990/) e [SuperNovaXIII](https://www.minecraft-schematics.com/schematic/11179/) e da [montanha-russa de madeira](https://www.minecraft-schematics.com/schematic/13383/). [Shulkr](https://www.shulkr.com/en) e [Bloxelizer](https://bloxelizer.com/schematics) não revelaram modelo gratuito acessível compatível com a mata morta e a cabine de saque. Sem licença verificada, descarga ou avaliação 3D desses arquivos. Solicitação à principal de referências específicas para a roda oxidada com gôndolas e para a volta de madeira.

### Referência específica do autor · 19/12 · roda-gigante

[Original recebido](../../references/autor-1912/roda-gigante.png). Uma roda de cobre envelhecido 25 × 29 × 5 com sol central, luzes, gôndola acessível por rampa sobre o esconderijo e bilheteria. Restrita a esta peça. Pendente de implementação e comparação no cliente.

### Referência específica do autor · 19/12 · montanha-russa

[Original recebido](../../references/autor-1912/montanha-russa.png). Montanha-russa de madeira 33 × 9 × 33, treliças e estação, circuito fechado com subida e descida passando pela mesma roda de cobre. Não duplicar a roda. Restrita a esta peça. Pendente de implementação e comparação no cliente.



## 19/12 · S11-1912-03B · Roda de cobre e circuito de madeira do autor

Complemento S11-1912-03C. Fontes diretas docs/smp/references/autor-1912/roda-gigante.png e montanha-russa.png, abertas no compartilhado. A roda do primeiro desenho prevalece sobre a branca da vista de conjunto. Uma roda de 25 × 29 × 5, 12 gôndolas, aro e nervuras de cobre em diferentes estágios, sol central, luminárias, bilheteria e rampa externa. A gôndola vermelha fica sobre o ouro em (0,−1,−3). O caminho com marcas de cobre liga a rampa ao embarque. Substitui a indicação antiga da reta sul e topo de sete blocos.

Conforme planta 33 × 9 e frente 33 × 33 do segundo desenho, a montanha-russa sobe a oeste, passa atrás da mesma roda, desce e faz outra elevação a leste. Partir da estação para oeste em (12,0,−7). Marcos seguintes (0,9,−7), (−16,27,−11), (0,16,−15), (16,3,−11), depois retornar. Completar a volta dá a pista da gôndola. A mesa no acesso continua trocando redstone por carrinho e abóbora por biscoitos.

Extraí as posições do construtor Java local com saídas de bloco simuladas. Revisei duas vistas 3D por peça e do conjunto. 2.092 posições, 80 trilhos, 71 energizados com fonte a até oito ligações, 5 marcos, três blocos livres acima dos trilhos e dois sobre a rampa. Corrigidas interferências da treliça e luz, e a curva nordeste. compileJava, 16 patches compilados juntos e git apply --check na principal passaram. Aplicar tools/ilha_do_parque_autor.patch após a primeira versão do Parque. Verificar impulso real, curvas, embarque, pista, alcance do ouro e escala na chegada. A treliça e o perfil da descida ainda diferem da perspectiva artística. Sem aprovação visual.

- 19/12 · f8g6gtfz · seed 2235 · ilha_do_parque · [11 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_do_parque.jpg) · Roda e embarque legíveis no chão. Mar mostra só encosta e a clareira parece vazia. Aproximar a silhueta da enseada e integrar a estação à pista. Preservar o circuito de 80 trilhos, 71 energizados, altura máxima 32, verificado em park-continuidade.log. Conferir chegada e esconderijo.
