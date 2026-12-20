# Roseirais

## Escopo vigente · 19/12

- **Ilha** — Encaixe natural nos Roseirais.
- **Peças** — roseiras agrupadas e polinizadores.
- **Vistas** — costa e intervalos entre grupos de rosas.
- **Prova de conclusão** — alcançar e colher rosas entre os polinizadores.

Salmoura · Carta 2 · Repetível · Em desenvolvimento, sem aceite.

Perfil `bioma_rose_fields` · [L379](../../MASTER_PLAN.md#L379) · [Índice das referências](../REFERENCIAS.md)

## Composição e atividade

Colher rosas entre os polinizadores. [Pesquisa de composição](https://www.planetminecraft.com/project/flower-fields-5757252/). Separar agrupamentos de rosas com trilhas naturais e localizar apiários. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `picnic`. Fora do núcleo, procurar picnic, apiary em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomeswevegone:rose_fields, alternativa minecraft:plains. Minérios — minecraft:coal_ore.
- Superfície — minecraft:bee, minecraft:sheep, minecraft:fox.
- Subsolo — minecraft:lush_caves com minecraft:skeleton.
- Sem balcão central. Verificar o recurso do bioma em cada ocorrência.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Comparar todas as cópias.


### 18/12 · Salmoura · seed 2235 · avaliação aberta

Buscar rosas azuis e vermelhas nos intervalos entre as copas. Combinar uma em cada mão para obter o molde floral. Usar os vasos dos piqueniques e voltar pelos corantes.

Na carta 2, buscar picnic perto da costa, com transição em torno de 62 blocos e uma tentativa por região de 6 × 6 chunks. Saque tpirateswg:chests/rose no primeiro recipiente existente. A recompensa de exploração é individual por ocorrência. Ainda falta comprovar a atividade em sobrevivência.

Destinos e postos herdados nesta revisão, em ordem de função — picnic, apiary. Ver [procedências e restrições](../../qa/reports/QA_ESTRUTURAS.md#salmoura--18-de-dezembro--acesso-e-habitats). A reutilização de peças fora de vila de mod continua bloqueando o aceite.

Triagem das alternativas externas em ordem de consulta — [market.phantom-node.com](https://market.phantom-node.com/post/flower-farm-l29wtt20) · [minecraft-schematics.com](https://www.minecraft-schematics.com/schematic/29737/) · [shulkr.com](https://www.shulkr.com/de/schematics/hXy54g2bIHAJ/cherydrvomalo) · [bloxelizer.com](https://bloxelizer.com/schematics/willowspire-haven-2). Nenhum arquivo externo novo foi incorporado. Autoria, gratuidade, versão e licença não confirmadas para adoção. Manter a pesquisa de descobertas secundárias. A comparação de diversidade e a visita livre continuam abertas.

### Conferência 05C · 3969d4d
Conta 05 registrou em i7fgten2 (2235) grupos separados por relva, 152 roseiras azuis, 203 rosas Osiria, 120 rosas e dez abelhas. Coleta sem registro. Preservar o mundo sem reteste.


### Histórico da entrega até 3ed0493 · preservar o escopo vigente

## S11-1912-05A · Identidade e implantação

Da praia, procurar os abetos azuis e vermelhos acima das primeiras manchas de rosas. Escolher entre seguir os grupos próximos da costa ou procurar a rosa azul nas clareiras entre copas. Colher as duas cores onde houver acesso a pé e usar o par na atividade floral já implementada. Os corantes dão motivo para voltar por outro percurso. A ilha é selvagem e os intervalos entre roseiras são parte do caminho. Manter relva, raízes e desníveis entre os grupos.

O bioma instalado BWG já fornece os agrupamentos `rose_field_flowers` e os abetos `rose_field_spruce_trees`. A referência de [Rose Fields](https://cozystudios.org/homestead/biomes/#rose-fields) orienta a alternância entre campo aberto, manchas de flores e copas espaçadas. O perfil autoriza abelhas na superfície. A lista de espécies não comprova a presença delas durante a colheita.

A seção histórica cita `picnic` e `apiary`. A base integrada usa `rose_dyer` e `rose_bed` de CTOV, documentados em `tools/smp_salmoura.py`. A rodada i7fgten2 registrou cinco recipientes de Roseirais com saque. Preservar esse registro. Para o escopo de encaixe, a checagem inédita é partir da costa, chegar naturalmente a duas manchas de cores diferentes, observar polinizadores próximos às rosas e colher. Registrar a chegada e uma vista à altura do jogador entre os grupos. Conferência em jogo pendente.

## S11-1912-05C · Evidência existente

Em i7fgten2, seed 2235, a captura de chão mostra roseiras agrupadas, intervalo de relva caminhável e flores ao alcance. A amostra noturna registrou 152 blocos de roseira azul, 203 rosas Osiria, 120 rosas e dez abelhas em habitat aberto de superfície. A ação de colher não foi registrada. O critério desta ordem é a acessibilidade para colher, visível na captura. O levantamento de postos encontrou cinco `rose_dyer`, quatro `rose_bed` e cinco recipientes com saque. Encaminhado como evidência da implantação existente, sem mudança no jogo.

- [Vista de chão](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-i7fgten2/leve/screenshots/qa-20261218-203106-bioma_rose_fields-chao.png)
- [Blocos e abelhas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-i7fgten2/evidence/gradle.log)
- [Postos e recipientes](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-i7fgten2/evidence/habitat-loot.txt)

- Principal · 19/12 · i7fgten2 · seed 2235 · bioma_rose_fields · Revistas costa, chão, noite, panorama e mapa parcial. Manchas de cores e flores ao alcance. A ligação da costa às duas manchas e a colheita não estão documentadas. Preservar, sem ordem de obra ou reteste. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-i7fgten2/evidence/gradle.log).


## FLASH-2012-06 · Ampliação autorizada às 10h27 · Encaixe de estruturas e segredos

- **Ilha**. Campo selvagem de rosas em grupos naturais. Das manchas azul e Osiria, escolher entre recolher flores perto da costa ou usar a lanterna como pista para a descoberta no interior. O outro caminho revela materiais de tingimento na paleta do campo.
- **Peças**. Manter `rose_dyer` e `rose_bed` com a ecologia e os caminhos entre flores. Em cada ocorrência, procurar três encaixes entre tenda rosa do tintureiro, cache da lanterna, poço baixo (Moog’s Voyager Structures) e ruína de tijolo ajardinada (Dungeons and Taverns).
- **Vistas**. Campo aberto, abetos coloridos espaçados e flores abaixo da linha do horizonte vista do mar. Ao nível das roseiras, usar a lanterna, o tijolo com vegetação rasteira e o tecido baixo como sinais à distância. [Referência de composição floral](https://www.planetminecraft.com/project/flower-fields-5757252/). [Rose Fields em jogo](https://www.youtube.com/watch?v=oO_znFACwxA&t=889s).
- **Prova de conclusão**. Preservar as capturas e a prova de polinizadores e encaixes existentes de `i7fgten2`. As descobertas novas passaram por verificação estática e compilação. A avaliação em jogo da ampliação fica pendente sob a restrição do autor de nenhum reteste de Roseirais.

Os novos candidatos usam a seed e a ocorrência, espaçamento entre descobertas e apoio em solo seco, deixando as posições candidatas dos dois postos existentes disponíveis. A implantação ocorre antes da vegetação. O módulo protege os blocos efetivos e as passagens cobertas que identifica. Não há intervenção em floresta, solo ou flores fora do volume efetivo, nem mudança no perfil de criaturas, minérios e cavernas.

Comparei os dois ângulos no catálogo do modpack. A tenda vermelha repete a planta da tenda rosa e foi descartada. A estátua de fungo destoava da linguagem de roseiras e da escala baixa. A ruína de tijolo e a lanterna foram preferidas por orientar a exploração sem criar povoação. [Arquivos exatos nos mods locais](../../../../tools/bioma_salmoura_flash.py). A biblioteca privada usa somente blocos e não pressupõe licença para redistribuição. As outras fontes da ordem de pesquisa não foram necessárias.
