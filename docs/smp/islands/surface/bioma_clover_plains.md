# Campos de trevo

## Escopo vigente · 19/12

- **Ilha** — Encaixe natural em Campos de Trevo.
- **Peças** — trevos gigantes e variantes, vegetação de campo e montarias.
- **Vistas** — silhueta do mar e variação de escala do solo à copa.
- **Prova de conclusão** — reconhecer os trevos e localizar montarias preservando a vegetação.

Salmoura · Carta 2 · Repetível · Em desenvolvimento, sem aceite.

Perfil `bioma_clover_plains` · [L379](../../MASTER_PLAN.md#L379) · [Índice das referências](../REFERENCIAS.md)

## Composição e atividade

Reconhecer os trevos e encontrar montarias. [Pesquisa de composição](https://www.planetminecraft.com/project/bright-meadow/). Verificar a presença dos trevos mesmo longe das casas e dos galinheiros. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `hut`. Fora do núcleo, procurar coop, hut em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma regions_unexplored:clover_plains, alternativa minecraft:plains. Minérios — minecraft:iron_ore, minecraft:coal_ore.
- Superfície — minecraft:cow, minecraft:horse, minecraft:donkey.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:zombie.
- Sem balcão central. Verificar o recurso do bioma em cada ocorrência.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Comparar todas as cópias.


### 18/12 · Salmoura · seed 2235 · avaliação aberta

Procurar os suprimentos na cabana junto ao campo aberto, escolher uma montaria domada e alcançar 96 blocos de distância sem desmontar. Ganhar quatro cenouras douradas e retornar pela criação de animais.

Na carta 2, buscar hut perto da costa, com transição em torno de 145 blocos e uma tentativa por região de 7 × 7 chunks. Saque tpirateswg:chests/clover no primeiro recipiente existente. A recompensa de exploração é individual por ocorrência. Ainda falta comprovar a atividade em sobrevivência.

Destinos e postos herdados nesta revisão, em ordem de função — hut, coop. Ver [procedências e restrições](../../qa/reports/QA_ESTRUTURAS.md#salmoura--18-de-dezembro--acesso-e-habitats). A reutilização de peças fora de vila de mod continua bloqueando o aceite.

Triagem das alternativas externas em ordem de consulta — [market.phantom-node.com](https://market.phantom-node.com/post/refined-stable-usg9i125) · [minecraft-schematics.com](https://www.minecraft-schematics.com/schematic/1542/) · [shulkr.com](https://www.shulkr.com/en/schematics/zu0vdTueLbnj/finished-castle) · [bloxelizer.com](https://bloxelizer.com/schematics). Nenhum arquivo externo novo foi incorporado. Autoria, gratuidade, versão e licença não confirmadas para adoção. Manter a pesquisa de descobertas secundárias. A comparação de diversidade e a visita livre continuam abertas.

[Referência de composição para comparação](https://www.planetminecraft.com/project/rustic-stable/).

### Origem e medição · 18/12

O índice e a revisão das 18 fotos disponíveis não identificaram anotação específica para Campos de Trevo. Distinguir da Ilha dos Campos. A cavalgada e a recompensa são propostas de implementação. Em o8lpu9s2, seed 2235, a amostra de panorama registrou 804 trevos, oito cavalos, seis burros e oito vacas. No [salvo parcial](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-o8lpu9s2/evidence/clover-distance.txt), 437 chunks completos numa janela central de 21 × 21 chunks tinham 26123 trevos. Destes, 7458 estavam a pelo menos 64 blocos horizontais do centro mais próximo dentre as dez estruturas de criação e três cabanas registradas. As três cabanas tinham saque. Mapa parcial 883/7052. A cavalgada continua sem comprovação. Sem aceite.

### 18/12 · yyf337_u · 2235 · provisório

O autor autorizou ampliar o modelo huge_clover do Biomes O’ Plenty 21.1.0.14. Quatro escalas da mesma geometria com caule de bambu e copas de folhas. Preservar corredores entre grupos para a cavalgada, seguindo a abertura do vale da referência 06. [Conferência por bloco](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-yyf337_u/evidence/giant-clovers.txt) por tools/smp_verify_clover.py em 441 chunks completos. 33 de 6, 28 de 10, 30 de 13 e 22 de 16 blocos, 113 correspondências e zero divergências. Mapa parcial 935/7052. Vistos chão, mar, panorama e noite. Faltam observação de cima das quatro folhas e cavalgada real.

Buscas de formatos — [Black Clover Skull](https://market.phantom-node.com/post/black-clover-sk-5n44nguj) é um crânio, [Giant Tree Spawn](https://www.minecraft-schematics.com/schematic/4298/) é árvore, [Mega Cherry Tree](https://www.shulkr.com/en/schematics/FCBYSplWWWvX/mega-cherry-tree) é cerejeira e [árvores no Bloxelizer](https://bloxelizer.com/schematics/tag/tree) sem segundo trevo tridimensional confirmado. Callsign.clover foi registrado como plano na rodada anterior. Sem novos arquivos externos.

18/12/2026 · Campos de Trevo. O autor achou feio o trevo ampliado de BOP. Preservar as quatro escalas atuais provisoriamente. Apresentar schematics prontos de trevos gigantes para aprovação antes de qualquer troca.

O levantamento em Phantom Node encontrou referências a Black Clover. Em Minecraft Schematics, [Clover Grinder](https://www.minecraft-schematics.com/schematic/2979/) de MisfitMC, 38 × 25 × 35, é uma farm com lâmpadas e assinatura na cobertura. [Foto](https://cdn.minecraft-schematics.com/pictures/2979/large-picture-2979.png?time=1397105929). Shamrock V é veleiro. Shulkr sem trevo identificado. [Callsign.clover](https://bloxelizer.com/schematics/callsign-clover) do Bloxelizer mede 165 × 1 × 245. Revistas em dois ângulos as cópias locais catedral-de-plantas.nbt e [Botanical_Village_Square-bloxelizer.nbt](https://bloxelizer.com/schematics/botanical-village-square). Ambas são construções sem trevo gigante aproveitável. Sem alteração de modelo, importação ou novo QA dos Campos.

### 18/12 · Revisão restrita à folhagem
[Referência do autor, Padrão, Curvado e Arbusto](../../references/trevos-1.png) e [Gigante, Espiral e Chapéu](../../references/trevos-2.png). A autorização direta para as seis formas substituiu a espera por schematic. O autor reprovou as folhas de m4wbpodx. Em regions_unexplored:clover_plains o verde da grama aparecia nos intervalos e a copa do Gigante parecia uma única massa na foto vertical. A escolha foi arredondar cada par de lóbulos, estreitar a junção, deixar o céu visível entre folhas e reforçar a dobra em cada nervura com folhas de bétula. Ampliar a copa inteira reduziria os intervalos. Preservadas as alturas dos troncos e as posições dos enfeites. Sem mudança no habitat, em serviços ou em rotas.
[Projeção superior dos NBT com cores indicativas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/evidence/copas.png) e [diferença de blocos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/evidence/folhas-diff.txt).

### 18/12/2026 · 21h44 · Etapa 11 · Campos de Trevo provisório

Somente folhas de bioma_clover_plains. Seed 2235, dcdwllx1, [63 trevos completos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/evidence/giant-clovers.txt) na amostra, 19 Padrão, 13 Curvado, 17 Arbusto, 2 Gigante, 7 Espiral, 5 Chapéu. Zero divergências nos blocos esperados, fotos completas, Gradle e executor 0. Mapa parcial 1160/7052. [Vista superior](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/leve/screenshots/qa-20261218-214047-bioma_clover_plains-copa.png) com quatro folhas em coração mais legíveis. De lado persiste pouco contraste com a grama. [Conferência dos modelos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/evidence/folhas-diff.txt) com 2.310 blocos não foliares preservados. O resultado não exclui a interferência de azaleia observada em m4wbpodx em outras implantações.

Não repetir QA sem alteração efetiva. Aguardar avaliação visual do autor. Não alterar outras partes do trevo. Permanecem pendentes a revisão integral e a visita livre. Fora deste ajuste, retomar Marés pela evidência ryecsig0 antes de avançar Correios e Moinhos. Sem LOD ou mapa completo.
