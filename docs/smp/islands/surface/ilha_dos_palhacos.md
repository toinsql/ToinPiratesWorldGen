# Ilha dos Palhaços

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

## S11-1912-05C · Peça pendente para o acesso e a pista

A esfera escura deve aparecer acima da abertura rochosa e ajudar o jogador a encontrar a entrada. No interior, a pista precisa permitir escolher entre atravessar o eixo exposto e contornar pelos lados. O ponto de retorno deve continuar reconhecível pela abertura e pela esfera.

A busca no catálogo de 225 JARs e no índice dos acervos por circo, tenda de espetáculo, carnaval e feira não revelou um conjunto com essa entrada e pista. A busca na biblioteca do autor encontrou `circus-tent.nbt`, 75 × 32 × 78, correspondente à tenda usada para Circo. Descartado para Palhaços pelo veto à cópia. Consulta externa em ordem:

1. [Phantom Node](https://market.phantom-node.com/explore?q=circus). Filtro consultado, sem candidato confirmável.
2. [Minecraft Schematics](https://www.minecraft-schematics.com/schematic/879/). A tenda de pixsay tem lona festiva e interior vazio. A publicação não confirma permissão de uso.
3. [Shulkr](https://www.shulkr.com/en/schematics/page/7). A tenda de ggia já corresponde à peça do Circo.
4. [Bloxelizer](https://bloxelizer.com/schematics). Busca por circo escuro, feira assombrada e pista sem candidato com entrada rochosa, esfera e interior utilizável.

Solicitada à principal uma vista específica da fachada e da pista de Palhaços. A foto 1726 descreve a relação entre as peças. Para seleção ou réplica, usar como escala de triagem um envelope de aproximadamente 75 × 32 × 78 para o corpo e deixar a altura da esfera em aberto até a referência. A medida de triagem vem da tenda já inventariada. O modelo final e a diferença de escala dependem da imagem do autor. Nenhuma peça externa incorporada.

## S11-1912-05D · Pista hostil construída a partir das referências

**Identidade.** A esfera entre as bandeiras denuncia a entrada pelo mar. Na boca da fachada, procurar o primeiro piso marcado. Escolher por qual lado esquivar dos espinhos e dos alvos, passar pelo aro, subir a rampa e alcançar a boca oposta. Os bastidores guardam o balcão de escambo e o baú. Voltar para melhorar o tempo pessoal ou negociar os recursos anunciados no balcão.

- **Medidas e peças.** 75 × 32 × 78, com 20.111 posições ocupadas no modelo. Lona vermelha e branca, arcos de madeira, bandeiras, rosto na fachada, esfera negra suspensa, arena circular com arquibancadas em níveis e dois bastidores. A pista tem alvos, rampa, espinhos, aro iluminado com fogueiras acesas e canhão cenográfico.
- **Fonte.** Modelo original em blocos a partir de [fachada](../../references/autor-1912/palhacos/fachada.png), [arena](../../references/autor-1912/palhacos/arena.png) e caderno 1726. Descartes e acervos consultados registrados no histórico. O modelo de Circo e o protótipo roxo ficam fora das cartas novas de Palhaços. A peça isolada ocupa o conjunto completo, com acessos e interior voltados para uma única implantação.
- **Encaixe.** Busca nas quatro orientações da costa, com limites de altura do piso e desnível. Inspeção das colunas efetivas, apoios e ligação nas duas bocas. Peso extra para encontros com rocha nas duas laterais. Retirada da antiga terraplenagem de Palhaços na carta 2. Os pilares ocupam só as colunas de apoio. Vegetação e terreno nativo continuam nos vãos e ao redor. O gerador registra qualquer obstrução em células previstas e rejeita terreno sem encaixe.
- **Verificação do modelo.** O gerador de dados reproduz o recurso byte a byte. A análise de circulação encontrou 4.820 posições caminháveis conectadas à entrada. Chegou às sete marcas em ordem, com 17, 23, 20, 22, 25 e 14 passos por trecho, 121 no total. O mesmo grafo liga a entrada ao balcão e ao baú. O tempo de pista e o recorde pessoal são registrados pelo servidor quando o jogador percorre as marcas.
- **QA no mundo.** Aplicar `tools/ilha_dos_palhacos.patch` com o recurso e as classes `SmpClown*`. As vistas da fachada, chegada, panorama, chão, noite, pista, bastidores e saída usam a posição e a rotação selecionadas. Verificar no cliente descartável o contato com ambas as encostas, a integridade da lona, a leitura e a suspensão da esfera, as duas bocas, a travessia em sobrevivência, o baú e o balcão. O grafo do modelo não mede a colisão dos estados no mundo nem o encaixe real. Aparência lado a lado e aceite visual pendentes.


## Revisão de ofn5fnog · seed 2235

Os 20.111 blocos da revisão anterior bateram com o salvo. O carregador foi preservado. A seleção agora compara mais trechos de costa, rejeita vistas sem água navegável à frente e dá peso à altura da margem e à obstrução prevista entre mar e entrada. Nenhuma supressão de floresta. A máscara oposta ganhou moldura, olhos acesos e luminárias, e as arquibancadas ganharam luz nas duas alturas. A vista dos bastidores sai de dentro dos blocos e a câmera de chegada usa o ponto navegável do plano.

O modelo revisado mede 75 × 32 × 78 e tem 20.341 células. O verificador reproduz o recurso e conecta os sete pontos em 121 passos, além do balcão e do baú. A chegada real, a máscara vista da pista, a saída e a iluminação ainda precisam ser examinadas no jogo.


## Revisão de x0_7xp0f · seed 2235

As oito capturas da integração `e2e5adf` mostram a máscara acesa e os bastidores legíveis. Na vista do mar, a encosta arborizada ainda encobre a fachada e parte da esfera. A busca agora amostra mais trechos laterais e compara visadas no eixo e pelos dois lados da fachada, próximas à altura do embarque. A pontuação penaliza a extensão de encosta seca, a cobertura prevista na linha de visão e a água sem continuidade verificável na sondagem. A frente pode ser vista do melhor ponto em água correspondente à implantação. O critério só muda a escolha do local. A mata e a geometria da pista permanecem.

Em QA, comparar a chegada ao nível do mar e a relação entre margem, árvores, fachada e esfera. A altura usada para estimar copa é uma aproximação. A seleção não comprova, por si só, que a fachada ficará visível entre as árvores geradas.


## Complemento visual · x0_7xp0f · 20/12

A pista e os bastidores foram preservados. A boca ao fundo ganhou uma máscara em relevo mais larga, olhos iluminados e moldura mais alta. A grade baixa contorna a pista com aberturas nos eixos das passagens. Correntes laterais, lanternas no arco e remates iluminados nos estandartes reforçam a leitura da esfera. Usar junto da busca de encaixe costeiro `32a1372`, ainda sem captura. O modelo tem 20.808 células e a conferência estática manteve os sete pontos e os 121 passos. Conferir o espaço entre os portões da grade, a leitura da face ao fundo e o enquadramento ao nível do mar.

## FLASH-2012-05 · descobertas e proteção da arena

O salvo 9xh3du20 preservou a chegada pela fachada. A nova reserva da arena protege os blocos construídos e o interior entre piso e lona efetivamente colocados. Áreas abertas ao redor e a vegetação nas encostas ficam disponíveis. Sem mexer na pista, na máscara, no apoio ou na escolha da vista marítima.

Quatro peças do MVS instalado, examinadas nos dois ângulos do catálogo local. Bilheteria vermelha (7 × 9 × 7), figura mascarada (4 × 14 × 5), lampião cenográfico (10 × 6 × 13) e cogumelo de feira (4 × 10 × 5). São quatro silhuetas e papéis distintos. O modelo grande da biblioteca do autor continua descartado por repetir Circo. Sorteio por seed em clareiras de encosta entre 88 e 190 blocos da arena, com até um bloco de desnível sob cada peça. As quatro peças passam pela implantação antes da vegetação e recebem proteção dos blocos e da passagem sob cobertura.

Importação privada verificou as quatro fontes. O modelo existente reproduziu 20.808 blocos e 121 passos ordenados no grafo. compileJava processResources e git diff --check passaram. Em QA, conferir posição única, apoio e acessos das quatro peças, troncos e folhas dentro da arena e leitura da fachada nas vistas de chegada e à noite.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Quem ri primeiro perde. A trilha das máscaras termina no baú do dono do riso.

- Desafio: Vencer o campeão ii:provoker O_Último_Riso. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `artifacts:whoopee_cushion`.
- Minérios: nenhum.
- Moradores na superfície: minecraft:witch, minecraft:vindicator, alexsmobs:crow.
<!-- /motivo -->
