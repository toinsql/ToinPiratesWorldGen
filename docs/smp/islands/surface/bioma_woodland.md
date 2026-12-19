# Bosque costeiro

Salmoura · Carta 2 · Repetível · Em desenvolvimento, sem aceite.

Perfil `bioma_woodland` · [L379](../../MASTER_PLAN.md#L379) · [Índice das referências](../REFERENCIAS.md)

## Composição e atividade

Procurar acampamentos sob a floresta. [Pesquisa de composição](https://www.planetminecraft.com/project/lands-of-elysia/). Procurar o acampamento nas clareiras entre troncos intactos. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `fox_lodge`. Procurar fox_lodge e fox_fire em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:woodland, alternativa minecraft:plains. Minérios — minecraft:iron_ore.
- Superfície — minecraft:fox, minecraft:chicken, minecraft:pig.
- Subsolo — minecraft:dripstone_caves com minecraft:spider, minecraft:zombie.
- Sem balcão central. Verificar o recurso do bioma em cada ocorrência.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Comparar todas as cópias.


### 18/12 · Salmoura · seed 2235 · avaliação aberta

Identificar a fumaça do acampamento entre os troncos, obter bagas doces na cabana e seguir agachado à noite até avistar uma raposa. Receber cinco bagas luminosas para cultivar.

Na carta 2, buscar fox_lodge perto da costa, com transição em torno de 180 blocos e uma tentativa por região de 5 × 5 chunks. Saque tpirateswg:chests/woodland no primeiro recipiente existente. A recompensa de exploração é individual por ocorrência. Ainda falta comprovar a atividade em sobrevivência.

Modelos retirados da versão anterior, em ordem de função — wood_camp, hut. Ver [procedências e restrições](../../qa/reports/QA_ESTRUTURAS.md#salmoura--18-de-dezembro--acesso-e-habitats). A reutilização de peças fora de vila de mod continua bloqueando o aceite.

Triagem das alternativas externas em ordem de consulta — [market.phantom-node.com](https://market.phantom-node.com/post/rustic-forest-c-jsfmr8ji) · [minecraft-schematics.com](https://www.minecraft-schematics.com/schematic/17585/) · [shulkr.com](https://www.shulkr.com/en/schematics/VnQVzvjlsmnu/medieval-fantasy-log-house) · [bloxelizer.com](https://bloxelizer.com/schematics/barbarian-fortified-camp). Nenhum arquivo externo novo foi incorporado. Autoria, gratuidade, versão e licença não confirmadas para adoção. Manter a pesquisa de descobertas secundárias. A comparação de diversidade e a visita livre continuam abertas.

[Referência de composição para comparação](https://www.planetminecraft.com/project/abandoned-camp-6908578/).

### 18/12 · gset4axq · 2235 · provisório

Clareira para a cabana antes de nascer a vegetação local. Recusar água, toras, folhas e variação acima de dois blocos. Conservar a mata onde a implantação falhar. CTOV, data/ctov/structure/village/taiga/house/small_1.nbt e taiga/deco/campfire_2.nbt. Telhado íngreme escuro, madeira de coníferas, luz sob o beiral e abrigo de 9 × 11 × 9. A fogueira de 4 × 2 × 3 deve dar a pista sem substituir o abrigo.

[Comparação de composição](https://www.planetminecraft.com/project/lands-of-elysia/) e referência 06 para intercalar aberturas e massas de copa. Alternativas de abrigo pesquisadas, sem importação ou licença presumida — [Matixs555](https://market.phantom-node.com/pt/post/taiga-medieval-62ca3n2c), [Klutzyfingers](https://www.minecraft-schematics.com/schematic/991/), [zoppix](https://www.shulkr.com/en/schematics/UdDCYSmazbEh/a-frame-mountain-chalet), [Base Inicial](https://bloxelizer.com/pt-BR/schematics/starterbase-taiga). Já há abrigo funcional de mod. O chalé alpino mudaria a silhueta.

[Prova no salvo](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-gset4axq/evidence/habitat-loot.txt) com quatro cabanas e quatro recipientes associados à tabela do Bosque. Vinte fogueiras salvas e uma fora da cobertura. Mapa parcial 699/8448. A foto de chão encontra uma encosta e folhas. Conferir passagem pela porta, distribuição das fogueiras e raposas ao anoitecer. O conteúdo sorteado e a recompensa permanecem sem prova.
