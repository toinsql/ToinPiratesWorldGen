# Lavandais

## Escopo vigente · 19/12

- **Ilha** — Encaixe selvagem nos Lavandais.
- **Peças** — manchas de lavanda e colmeias.
- **Vistas** — costa, clareiras e colmeia entre flores.
- **Prova de conclusão** — alcançar a lavanda e observar as colmeias e os polinizadores.

Salmoura · Carta 2 · Repetível · Em desenvolvimento, sem aceite.

Perfil `bioma_lavender_field` · [L379](../../MASTER_PLAN.md#L379) · [Índice das referências](../REFERENCIAS.md)

## Composição e atividade

Buscar lavanda e colmeias. [Pesquisa de composição](https://www.pinterest.com/ideas/cherry-blossom-bee-farm-minecraft/901879559962/). Preservar os trechos de lavanda entre clareiras com apiários. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `apiary`. Fora do núcleo, procurar apiary, picnic em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:lavender_field, alternativa minecraft:plains. Minérios — minecraft:copper_ore.
- Superfície — minecraft:bee, minecraft:rabbit, minecraft:sheep.
- Subsolo — minecraft:dripstone_caves com minecraft:bat, minecraft:spider.
- Sem balcão central. Verificar o recurso do bioma em cada ocorrência.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Comparar todas as cópias.


### 18/12 · Salmoura · seed 2235 · avaliação aberta

Entre jacarandás e manchas de lavanda, procurar o apiário pelo voo das abelhas. Levar lavanda até uma abelha com néctar por três favos. Voltar com frascos do piquenique para colher mel.

Na carta 2, buscar picnic perto da costa, com transição em torno de 100 blocos e uma tentativa por região de 5 × 5 chunks. Saque tpirateswg:chests/lavender no primeiro recipiente existente. A recompensa de exploração é individual por ocorrência. Ainda falta comprovar a atividade em sobrevivência.

Destinos e postos herdados nesta revisão, em ordem de função — apiary, picnic. Ver [procedências e restrições](../../qa/reports/QA_ESTRUTURAS.md#salmoura--18-de-dezembro--acesso-e-habitats). A reutilização de peças fora de vila de mod continua bloqueando o aceite.

Triagem das alternativas externas em ordem de consulta — [market.phantom-node.com](https://market.phantom-node.com/post/flower-farm-l29wtt20) · [minecraft-schematics.com](https://www.minecraft-schematics.com/schematic/29468/) · [shulkr.com](https://www.shulkr.com/en/schematics/sRg3FbuW9LOa/dappled-witch-house) · [bloxelizer.com](https://bloxelizer.com/schematics/macherberry-4x4-v1-1). Nenhum arquivo externo novo foi incorporado. Autoria, gratuidade, versão e licença não confirmadas para adoção. Manter a pesquisa de descobertas secundárias. A comparação de diversidade e a visita livre continuam abertas.


### Histórico da entrega até a5e134f · preservar o escopo vigente

A [referência do bioma de Biomes O’ Plenty](https://biomesoplenty.wiki.gg/wiki/Lavender_Field) mostra manchas abertas com carvalhos floridos, jacarandás e ninhos. A lona de abelheiro do Dungeons and Taverns, 13 × 6 × 13, traz um retângulo de solo e uma cobertura dominante nas duas vistas do catálogo. A revisão mantém a peça pequena de apicultura de village/plains/deco/beekeeper já filtrada na biblioteca privada, com uma colmeia orientada para a abertura entre as cercas.

O patch rejeita um encaixe se a saída da colmeia ou os dois blocos livres para o jogador estiverem obstruídos, se faltar piso ou se a avaliação precisar ler outro chunk. Simula os blocos do modelo antes de escrever. O apiário passa a usar a busca de clareiras nas quatro rotações e em anéis de até seis blocos no chunk selecionado. O piquenique mantém a implantação anterior. Na seed de revisão, registrar densidade das colmeias, saída das abelhas e continuidade das manchas. A circulação entre apiário e piquenique continua pendente no jogo.

### 19/12 · [Conceito de composição](../../references/conceitos/bioma_lavender_field.png)

GPT Image. Orienta as vistas da ficha e mantém a ordem das fontes por peça.

> Conceito cinematográfico de Minecraft para Lavandais no Mar de Salmoura, prancha paisagem com duas vistas horizontais empilhadas do mesmo sítio, sem texto ou interface. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é selvagem. Mostre apenas costa natural de relva e pedra, suaves encostas com manchas de lavanda e clareiras irregulares, colmeias de madeira na relva, abelhas, ovelhas e um coelho. Sem casas, cidade, vila, ruas, praça, caminhos construídos ou porto urbano. Em cima, chegada de barco ao nível da água olhando a costa extensa, planos de vegetação sobrepostos até o horizonte, lavanda violeta em grandes manchas interrompidas por relva alta verde, árvores espaçadas. Embaixo, visão em primeira pessoa no chão da mesma encosta, colmeia cúbica baixa em clareira acessível com entrada visível e abelhas entre flores, oceano visto no intervalo entre dois morros. Blocos e flora pixelada à escala real de Minecraft com Biomes O’ Plenty, luz diurna lateral clara, materiais nítidos, profundidade e variedade sem exagero.

- 19/12 · f8g6gtfz · seed 2235 · bioma_lavender_field · [4 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/bioma_lavender_field.jpg) · Lavanda visível. O log registra apiários, mas nenhuma vista comprova a saída da colmeia. Preservar enquanto a principal confere blocos. Só corrigir se houver conflito comprovado.

- Principal · 19/12 · f8g6gtfz · seed 2235 · bioma_lavender_field · Saídas livres nos quatro apiários em chunks completos. Duas posições fora da cobertura. [Blocos salvos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/saidas-lavanda.json). Preservar, sem reteste ou correção por falta de foto. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log).


## FLASH-2012-06 · Encaixe de estruturas e segredos · 20/12

- **Ilha**. Campo de lavanda com ocupação pontual. A lavanda, as abelhas e as formas das encostas continuam sendo o primeiro plano.
- **Peças**. apiary e picnic, mais 3 encaixes dentre o posto do apicultor (Dungeons and Taverns), o moinho pequeno, o jardim de leitura e o banco (Moog’s Voyager Structures).
- **Vistas**. Do mar, conferir a continuidade das manchas roxas e uma silhueta baixa. A pé, procurar a área de leitura e o acesso ao apicultor entre os grupos de lavanda. [Conceito da ilha](../../references/conceitos/bioma_lavender_field.png). [Galeria de Biomes O’ Plenty, vista Lavender Field and Dune Beach](https://www.curseforge.com/minecraft/mc-mods/biomes-o-plenty/gallery).
- **Prova de conclusão**. Ver a entrada do apiário e a proximidade das flores. Em duas ocorrências, confirmar o acesso aos três novos encaixes, coexistência com a lavanda e rotação do conjunto de peças. Implantação e aprovação visual pendentes no jogo.

A ordem e as posições dos candidatos derivam da ocorrência e da seed, com procura de solo estável e sem nivelamento. O posicionamento acontece antes da vegetação; a proteção atua sobre os blocos da construção e os vãos cobertos de passagem identificados pelo módulo. Permanecem os perfis de minério, superfície e caverna de Salmoura.

Os dois ângulos do catálogo dos mods instalados foram comparados com o conceito local. As origens exatas e os identificadores dos modelos estão em [bioma_salmoura_flash.py](../../../../tools/bioma_salmoura_flash.py). A importação usa os JARs locais conferidos contra o inventário, sem copiar entidades, inventário de origem ou regras de geração. Os modelos resultantes ficam numa biblioteca privada e sem licença de redistribuição presumida. Os oito acervos e a biblioteca do autor não forneceram as peças desta rodada porque a seleção foi atendida no modpack. O posto de tecido azul ficou de fora para conservar a abertura do campo e diferenciar esta ilha da tenda de savana.
