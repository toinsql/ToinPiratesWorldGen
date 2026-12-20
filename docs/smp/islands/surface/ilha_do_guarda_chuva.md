# Ilha do Guarda-Chuva

## Escopo vigente · 19/12

- **Ilha** — Vila sob a copa (vila ou destino com atividade central).
- **Peças** — copa de costa a costa sobre a ilha inteira, com oito nervuras, quedas, coreto, moradias, apiário e piquenique.
- **Vistas** — silhueta do mar, água na borda e rua iluminada.
- **Prova de conclusão** — entrar sob a copa e alcançar casas e serviços.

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



## 19/12 · S11-1912-03B · Abrigo de basalto sobre o coreto das trilhas

Integrar tools/ilha_do_guarda_chuva.patch pela principal. A referência conceitos/ilha_do_guarda_chuva.png pede estratos, raízes e interior seco. A formação é relevo próprio, com raio nominal 36 e quatro apoios nos cantos do coreto. Não importar o terreno, a casa e os minérios de manepear-s-tree-from-unstable-smp.nbt nem a cúpula de treeshroom.nbt, conferidas em duas vistas no catálogo de 323 itens. A chuva ainda precisa parecer uma cortina na borda.

Conferi em dois ângulos os modelos privados CTOV de tools/smp_salmoura.py, plains/jobsite/gazebo 7×9×7, plains/deco/beekeeper, picnic_mat, beach/house/small_1, small_2 e big_3. O abrigo engloba peças baixas com camas e portas de selva. Descartei sea_loft pela altura e sea_inn pelo volume único de hospedagem. Uso local sem redistribuição presumida. O plano busca seis posições e caminhos por seed. Confirmar portas livres e sombra de cada casa. O barril de picnic passa a atender com mão vazia no lugar da mesa da praça antiga.

Sair sob chuva a oeste ou leste e voltar em 600 ticks ao raio de dez blocos do coreto, sob tufo ou basalto real. Mantidos a escolha persistente, os andaimes ou lã e o retorno para trocar bambu e linha. Validar chuva, luz, contato, fauna e acesso em jogo. compileJava e compilação isolada das classes do patch passaram. QA ainda precisa resolver o balcão pelo perfil em NaturalWorldGameTests. Sem aprovação.

## 19/12 · S11-1912-03B · Copa costeira com nervuras abertas e quedas sobre água

Em f22_ynrn o coreto 22122 94 4421 ficou no interior. Os seis lotes foram verificados no relatório de rotas com três moradores, mas a floresta esconde a chegada e a copa parece um platô. Aplicar o complemento tools/ilha_do_guarda_chuva_costa.patch após o patch anterior. O eixo X continua escolhido pela seed. Procurar a borda sul com 25 blocos de recuo e priorizar candidatos com água à frente. Abrir espaços entre oito nervuras, reduzir a espessura do estrato e deixar raízes com luz abaixo da copa. As nascentes da face marítima só nascem onde a queda está livre até a água em Y62.

compileJava e compilação conjunta passaram. Conferir os novos lotes, visada, quedas, luz noturna e atividade com início ao ar livre durante a chuva a leste ou oeste. Nenhuma árvore removida para abrir visada. A proximidade da água depende do encaixe real. Sem aceite.

### Principal · 19/12 · f22_ynrn · seed 2235

Seis modelos conferidos e três moradores registrados. A formação parece um platô do alto, some do mar e deixa as casas escuras entre os troncos. Faltam a borda de água e luz sob a copa. [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-1912.html#ilha_do_guarda_chuva). Mapa parcial. Ângulo e luz não coincidem com a referência. Sem aprovação. Correção posterior em lxw4qqxc.

S11-1912-03E · ilha_do_guarda_chuva · correção prioritária do autor. A formação superior deve cobrir a ilha inteira de costa a costa como na referência, inclusive longe do coreto. ik5b46rx, seed 2235, centro 22004,4475 raio 669. SmpUmbrella.grow usa raio 36 e corte 52 em torno do coreto 22134,79,4954. Reprovado. Usar a forma real da ilha por seed e margem, não um disco sobre a vila. Gerar por chunk ativo em toda a extensão, fora do filtro local de SmpRoutes.nearby. Manter vão habitável, vegetação e relevo naturais, luz, raízes, nervuras e quedas costeiras. Conferir nesta revisão a exposição à chuva da atividade. Escopo SmpUmbrella.java, ficha e patch individual dos pontos compartilhados. Provar dimensões e continuidade nos quatro quadrantes. Ver docs/smp/references/conceitos/ilha_do_guarda_chuva.png e references/autor-1912/guarda-chuva-reprovada.png. Devolver commit, medidas, compileJava e mudança. QA exclusivo da principal.


## 19/12 · Copa contínua de costa a costa

Ordem E. Conferidos guarda-chuva-reprovada.png, o conceito do autor e ik5b46rx na seed 2235. A copa acompanha o contorno da ilha até nove blocos além da margem. Estratos de basalto e tufo, oito nervuras sob o teto, raízes centrais e luzes suspensas. Nascentes apenas sobre água com coluna livre. Cada chunk gera sua parte antes do filtro local das ruas e escreve apenas em ar, preservando árvores e relevo. O coreto continua no ponto costeiro.

Amostragem da fórmula em malha de quatro blocos na seed 2235. Cobertura de 73.600 pontos conectados, incluindo os 71.650 pontos de terra. Limites relativos amostrados X −672 a +664 e Z −624 a +628. O ponto mais próximo de borda sul exposta apareceu a 54 blocos do coreto. Na chuva, a prova agora começa em solo, água ou barco na faixa exposta, com a janela de 30 segundos até o abrigo. A validação procura basalto acima do coreto. compileJava e compilação dos arquivos do patch contra a integração passaram. Conferir no mundo distância real de chegada, continuidade, altura, luz em terra e a cortina de água em condições de chuva.
