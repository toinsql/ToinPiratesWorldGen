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

## 19/12 · S11-1912-03B · Abrigo de basalto sobre o coreto das trilhas

Integrar tools/ilha_do_guarda_chuva.patch pela principal. A referência conceitos/ilha_do_guarda_chuva.png pede estratos, raízes e interior seco. A formação é relevo próprio, com raio nominal 36 e quatro apoios nos cantos do coreto. Não importar o terreno, a casa e os minérios de manepear-s-tree-from-unstable-smp.nbt nem a cúpula de treeshroom.nbt, conferidas em duas vistas no catálogo de 323 itens. A chuva ainda precisa parecer uma cortina na borda.

Conferi em dois ângulos os modelos privados CTOV de tools/smp_salmoura.py, plains/jobsite/gazebo 7×9×7, plains/deco/beekeeper, picnic_mat, beach/house/small_1, small_2 e big_3. O abrigo engloba peças baixas com camas e portas de selva. Descartei sea_loft pela altura e sea_inn pelo volume único de hospedagem. Uso local sem redistribuição presumida. O plano busca seis posições e caminhos por seed. Confirmar portas livres e sombra de cada casa. O barril de picnic passa a atender com mão vazia no lugar da mesa da praça antiga.

Sair sob chuva a oeste ou leste e voltar em 600 ticks ao raio de dez blocos do coreto, sob tufo ou basalto real. Mantidos a escolha persistente, os andaimes ou lã e o retorno para trocar bambu e linha. Validar chuva, luz, contato, fauna e acesso em jogo. compileJava e compilação isolada das classes do patch passaram. QA ainda precisa resolver o balcão pelo perfil em NaturalWorldGameTests. Sem aprovação.

## 19/12 · S11-1912-03B · Copa costeira com nervuras abertas e quedas sobre água

Em f22_ynrn o coreto 22122 94 4421 ficou no interior. Os seis lotes foram verificados no relatório de rotas com três moradores, mas a floresta esconde a chegada e a copa parece um platô. Aplicar o complemento tools/ilha_do_guarda_chuva_costa.patch após o patch anterior. O eixo X continua escolhido pela seed. Procurar a borda sul com 25 blocos de recuo e priorizar candidatos com água à frente. Abrir espaços entre oito nervuras, reduzir a espessura do estrato e deixar raízes com luz abaixo da copa. As nascentes da face marítima só nascem onde a queda está livre até a água em Y62.

compileJava e compilação conjunta passaram. Conferir os novos lotes, visada, quedas, luz noturna e atividade com início ao ar livre durante a chuva a leste ou oeste. Nenhuma árvore removida para abrir visada. A proximidade da água depende do encaixe real. Sem aceite.

## 19/12 · Copa contínua de costa a costa

Ordem E. Conferidos guarda-chuva-reprovada.png, o conceito do autor e ik5b46rx na seed 2235. A copa acompanha o contorno da ilha até nove blocos além da margem. Estratos de basalto e tufo, oito nervuras sob o teto, raízes centrais e luzes suspensas. Nascentes apenas sobre água com coluna livre. Cada chunk gera sua parte antes do filtro local das ruas e escreve apenas em ar, preservando árvores e relevo. O coreto continua no ponto costeiro.

Amostragem da fórmula em malha de quatro blocos na seed 2235. Cobertura de 73.600 pontos conectados, incluindo os 71.650 pontos de terra. Limites relativos amostrados X −672 a +664 e Z −624 a +628. O ponto mais próximo de borda sul exposta apareceu a 54 blocos do coreto. Na chuva, a prova agora começa em solo, água ou barco na faixa exposta, com a janela de 30 segundos até o abrigo. A validação procura basalto acima do coreto. compileJava e compilação dos arquivos do patch contra a integração passaram. Conferir no mundo distância real de chegada, continuidade, altura, luz em terra e a cortina de água em condições de chuva.

## 19/12 · Desembarque aberto e trilha iluminada sob a copa

Revisão de f8g6gtfz, seed 2235. O destino estava encoberto por água e a foto de sea_hut estava escura. A geração de caminhos e postes passa a ler o relevo antes de levantar a copa no chunk ativo. A rede busca uma trilha da enseada ao coreto e usa espaçamento de cinco blocos entre candidatos a luminárias. Os encaixes continuam sujeitos a terreno, plantas e desnível. Se não houver ligação seca, o planejador registra aviso.

A copa continua acompanhando todo o contorno. No setor sul, uma abertura de 184 blocos fica livre de nascentes no rumo do desembarque. Na seed 2235, a reprodução do contorno e da seleção determinística em 31.252 colunas de perímetro encontrou 22 candidatos a nascente contra 750 na regra anterior, antes da inspeção de água livre no chunk. A medida é de candidatos e não do fluxo observado no jogo.

compileJava, compilação dos arquivos integrados com os patches e validação JSON passaram. Conferir do barco a visada da vila, o piso e a luz da trilha até o coreto, casas e serviços, e a travessia no prazo de 30 segundos com chuva real. A ligação seca e a aparência das quedas dependem dessa prova.

## 19/12 · Intervalo válido entre lanternas

A inicialização de 67i_i1zf expôs o mínimo de seis blocos do validador SmpPorts. A principal já corrigiu no checkout integrado antes de iniciar bx3dsuaf. Atualizei o patch de origem para seis blocos e mantive a nota anterior como registro da primeira entrega. A nova execução ultrapassou a inicialização. A prova de visada, caminho e chuva ainda depende das capturas e da visita.

## 19/12 · Copa mais leve e luz ao nível da trilha

Em ofn5fnog, a principal confirmou seis lotes íntegros e cinco moradores. Quatro câmeras expiraram e as cenas sob a copa continuaram escuras. A cobertura conserva exatamente o mesmo contorno. Reduzi as camadas internas do teto, a profundidade das oito nervuras e a cobertura de folhas. Mantive tronco, raízes e as nascentes sobre água. A reprodução da seleção na seed 2235 conservou 73.600 colunas em malha de quatro blocos e contou 291.930 posições de teto e folhas contra 601.366 anteriores, queda de 51,5%. A medição exclui raízes, nascentes e luzes e não mede tempo de renderização.

Ao lado dos postes previstos, as trilhas podem receber uma lanterna baixa em solo firme. Cada encaixe usa somente o chunk ativo e evita plantas, paredes e piso da via. compileJava e compilação dos arquivos integrados passaram. Conferir panorama e mar, mapa parcial identificado, visão da copa nas quatro margens e a travessia da água ao coreto sob chuva, incluindo o caminho iluminado às casas e serviços.

## 20/12 · Menos atualizações de altura na copa

No x0_7xp0f, a câmera de panorama posicionou às 00h40m22 e expirou às 00h42m52. O executor exige a seção no topo de WORLD_SURFACE mesmo nas vistas cujo assunto é a vila por baixo da copa. Encaminhei à principal a adaptação do alvo de validação e o panorama dedicado acima da copa. Ainda falta medir o tempo de renderização com essas câmeras.

Para reduzir o custo real da geração, a copa passa a gravar a coluna de cima para baixo. Assim, o primeiro bloco aceito de cada tipo de altura já é o mais alto e os seguintes não elevam de novo aquele mapa. A amostra anterior mede 291.930 escritas candidatas em 73.600 colunas para teto e folhas. O número de elevações por mapa fica limitado pelo número de colunas, antes de considerar blocos preexistentes. O cálculo de densidade também evita procurar a costa quando o perfil de Guarda-Chuva não tem fundação. A mudança preserva forma, nervuras, mata, trilhas e quedas. compileJava e compilação conjunta sobre cópias das fontes integradas passaram. Conferir o efeito no cliente e depois provar visada, quatro margens e trajeto até o coreto sob chuva.

## 20/12 · Luz quente nos acessos das construções

As vistas destino e posto-sea_hut de x0_7xp0f mostram o desembarque sem cortina na frente da lente, mas os acessos das construções ainda somem na sombra. Antes de erguer a copa, o gerador procura solo firme à frente dos dois cantos de cada peça e encaixa luz quente no chão até dois blocos acima ou abaixo da base do lote. Planta, água, paver e bloco de construção ficam preservados. Não há mudança na cobertura ou nas quedas. compileJava e compilação conjunta passaram. Provar se as luzes realmente nascem nas entradas e deixam a caminhada legível do barco ao coreto e aos serviços.

## 20/12 · FLASH-2012-03 · Claridade no povoado e quedas até o mar

No reteste 9xh3du20 as onze vistas capturaram e os seis lotes ficaram íntegros, mas o chão ficou escuro e a cortina não apareceu na chegada. Lampiões quentes em pés de selva ocupam apenas posições livres, sobre solo ou rocha, na área do povoado. A queda recebe a coluna de água descendente apenas onde o bordo tem ar livre até o mar. O corredor de chegada permanece sem fontes no seu centro. A copa conserva a extensão. Cinco peças CTOV já presentes no acervo privado dão portas à vila: sobrado sea_loft, cozinha kitchen, biblioteca sea_books, casa cottage e pomar sea_orchard. Conferidas as duas vistas dos modelos, sem nova distribuição. O gerador protege as células dos lotes e o vão baixo sob telhados antes da vegetação. Provar luz, perspectiva do barco, quedas, núcleo e excursão sob chuva. compileJava processResources, dados e compilação conjunta passaram.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Chove sempre. Debaixo da copa gigante mora a única coisa seca da ilha.

- Desafio: Passar a noite. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `artifacts:umbrella`.
- Minérios: nenhum.
- Moradores na superfície: minecraft:parrot, naturalist:dragonfly, minecraft:frog, naturalist:snail, luminousworld:emerald_swallowtail.
<!-- /motivo -->
