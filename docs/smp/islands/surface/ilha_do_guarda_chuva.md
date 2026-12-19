# Ilha do Guarda-Chuva

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_do_guarda_chuva` · [L671](../../MASTER_PLAN.md#L671) · [Índice das referências](../REFERENCIAS.md) · Anotação 89

## Composição e atividade

Encontrar abrigo sob a cobertura gigante e visitar o coreto. [Pesquisa de composição](https://www.curseforge.com/minecraft-bedrock/maps/survival-mushroom-village-achievements-on). Comparar o perímetro da sombra com a área habitada e testar o abrigo na chuva. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `bandstand`. Fora do núcleo, procurar sea_hut, apiary, picnic em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:rainforest, alternativa minecraft:plains. Minérios — minecraft:copper_ore.
- Superfície — minecraft:parrot, naturalist:dragonfly, minecraft:frog.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:spider, minecraft:glow_squid.
- Mesa de flechas com mão vazia — 16 `bamboo` → 12 `scaffolding` e 5 `string` → 2 `white_wool`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 19/12 · Conceito de ilha povoada

[Referência de duas vistas](../../references/conceitos/ilha_do_guarda_chuva.png). A povoação está prevista na carta. O modelo atual ainda é provisório.

> Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é povoada. Mostre apenas uma peculiar formação natural gigante em guarda-chuva protegendo uma pequena vila da chuva, coreto, cabana, apiário, piquenique, floresta tropical, bambu, papagaios e sapos. Ilha do Guarda-Chuva em Salmoura durante uma chuva tropical ao entardecer. De longe vê-se um único grande pilar natural de basalto coberto por enormes estratos horizontais de rocha e raízes como um guarda-chuva acima das casas. Água escorre em cortinas pelo perímetro deixando as casas secas. Abrigo aberto de lados, telhados inclinados de bambu e cobre oxidado distintos. Luz quente refletida no chão junto ao limite seco. Sem guarda-chuva artificial, sem cogumelos. Referência visual cinematográfica Minecraft Java voxel fiel a blocos, para mod próprio. Díptico horizontal sem texto com dois painéis empilhados em tela paisagem. Acima, vista ampla de chegada pelo mar de um barco na altura do convés mostrando toda a silhueta. Abaixo, vista imersiva em primeira pessoa à altura dos olhos junto à atividade local. Mesmo cenário, rica vegetação em camadas, escala habitável, sem HUD.

### 19/12 · Implementação em revisão

Na chuva, atravessar o limite da cobertura a partir do oeste para obter andaimes ou do leste para obter lã. Alcance o pilar central seco em 30 s. Verificar chuva no ponto de origem, sombra real e persistência da escolha. A cobertura de lã e SQUARE seguem provisórias e ficam aquém da formação da referência.

### 19/12 · [Atividade e3u0g_vn · 2235](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-e3u0g_vn/evidence/ilha_do_guarda_chuva-activity.txt)

Dezoito pontos de céu aberto de cada lado e sete sob lã. Planta SQUARE provisória. Falta testar a travessia na chuva. Apenas pré-requisitos verificados, sem aprovação. [Comparação das sete capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-e3u0g_vn/evidence/atividades-review.jpg).

## 19/12 · Cobertura e povoamento

A imagem de e3u0g_vn mostra a cobertura de lã apoiada num poste sobre um terreno aberto. A referência mostra raízes, copa horizontal, cortina de água e coreto à beira do rio. A formação natural continua obrigatória. Dungeons Arise jungle_tree_house_0_main (31 × 44 × 31) é uma casa suspensa com arcos. Moogs Voyager Structures tree_monument (37 × 11 × 37) é uma ruína baixa. Não servem de cobertura. Triagem nos oito acervos e no Structure Pack de 323 itens. Em F:/Structure Pack, treeshroom.nbt tem perfil de cúpula pétrea, mega-cherry-tree.nbt tem copa rosa e raízes expostas. manepear-s-tree-from-unstable-smp.nbt (115 × 152 × 114) tem copa larga verde, mas inclui moradia, terreno e minérios. Não importar o terreno. Verificar separação da árvore, origem e permissão antes de qualquer uso. Não foi possível confirmar a página original no Bloxelizer. Sem implantação nova.
