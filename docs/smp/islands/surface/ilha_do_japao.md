# Ilha do Japão

## Escopo vigente · 19/12

- **Ilha** — Vila japonesa (vila ou destino com atividade central).
- **Peças** — portal, santuário, casas, biblioteca, cartógrafo, apiário e sino.
- **Vistas** — subida, beirais, púlpito e sino.
- **Prova de conclusão** — atravessar os oito lotes e tocar o sino.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_do_japao` · [L685](../../MASTER_PLAN.md#L685) · [Índice das referências](../REFERENCIAS.md) · Anotação 92

## Composição e atividade

Subir ao santuário entre cerejeiras e encontrar pétalas. [Pesquisa de composição](https://www.planetminecraft.com/project/cherry-japanese-village-full-interior/). Conservar o santuário acima da linha dos telhados e enquadrar a entrada entre as cerejeiras. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `shrine`. Fora do núcleo, procurar sakura, picnic, apiary em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomeswevegone:sakura_grove, alternativa minecraft:plains. Minérios — minecraft:lapis_ore.
- Superfície — crittersandcompanions:shima_enaga, minecraft:bee, minecraft:fox.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:spider, minecraft:glow_squid.
- Mesa de flechas com mão vazia — 8 `cherry_log` → 12 `pink_petals` e 4 `salmon` → 6 `cooked_salmon`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_do_japao.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é povoada. Mostre apenas uma pequena vila tradicional japonesa com casas de madeira e painéis de papel, telhados de cerâmica escura, santuário vermelho encosta acima, torii, escadas de pedra e cerejeiras sakura com pétalas sobre o caminho, moradores e apiário. Arquitetura própria em todas as fachadas, volumes e entradas variados, caminhos locais acompanhando o terreno, nada de vila genérica.Vista inferior desde uma curva da escada pela vegetação, santuário acima das casas sobre o mar.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

O conceito da principal mostra santuário vermelho sobre telhados escuros, entre sakuras, com escada e torii. O shrine privado atual tem 15 × 18 × 15, escada de mão, baús a Y1 e Y11 e sino central em (7,11,7). A pequena casa rosa Create LTAB cherry_house e seu alias smallcherryhouse têm fachada e cobertura distantes da referência nos dois ângulos. Não incorporadas. A rua genérica continua pendente. O balcão troca madeira por pétalas. Guardar para plantar ou levar uma ao sino, agachar com ela e receber uma muda por dia do mundo. O sino precisa estar íntegro e tocar. Sem alteração de arquitetura.




### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

Conjunto ativo com oito lotes. O shrine Trek, village/cherry/houses/cherry_temple_1, traz telhas escuras, escada, lanternas e sino em (7,11,7). No mod instalado t_and_t-fabric-neoforge-1.13.11.jar, data/kaisyn/structure/village/flower_forest_japanese, conferidos dois ângulos e interior em dados. Madeira aparente, painéis de calcita, lanternas e telhas de ardósia. Escolhidos portal 2 de vão livre com pilares de mangue, luminária 1, faixa central de straight_04 e casas. medium_house_1 tem duas camas e duas entradas. small_house_3 tem portas duplas para o apicultor. small_house_4 tem lavoura junto da casa. Cartografia com mesa, biblioteca com púlpito único para comércio. Mantido apiário CTOV plains/deco/beekeeper. Descartadas 1, 2 e 6 por volume repetido e camas baixas. Sem entidades ou inventários importados. Uso privado.

O gerador prefere o santuário alto e os lotes sucessivamente mais baixos. O portal aceita chegada no eixo do vão. O sino segue a posição e a altura da torre. Teste do extrator com hash do inventário, oito modelos novos, quatro camas, um púlpito, lotes e pavimento sem coordenadas duplicadas. Conferir 8/8, moradores, porta dos fundos, escadas, torii, lanternas e apiário, troca e oferenda.

Comparação adicional com os dois ângulos em F:/Structure Pack. casita-sakura.nbt tem telhado azul. cdrsakura-tower.nbt excede a escala. four-tiered-japanese-pagoda.nbt, pagoda.nbt e japanese-castle-tiered-stone-keep-with-sweeping-roofs.nbt têm bases altas e não substituem moradias. torii-big-japanese-gate.nbt mede 11 × 45 × 71. japanese-house.nbt e japanese-temple.nbt têm a mesma silhueta e caixa de 51 × 42 × 57. As páginas [casa](https://bloxelizer.com/schematics/japanese-house) e [templo](https://bloxelizer.com/schematics/japanese-temple) mostram outras dimensões. Demais páginas homônimas sem confirmação. Não atribuir origem ou licença nem importar esses arquivos.

### 19/12 · Verificação do acesso ao sino (dados)

Modelo shrine da biblioteca privada. Escada de mão em (6,1–6,5), sustentada pelas seis células de calcita em (6,1–6,4). Alçapão de abeto em (6,7,5), adjacente ao patamar em (7,7,5). As células (7,8,5) e (7,9,5) são livres. Sino em (7,11,7), com vão central (7,10,7). As medidas permitem alcançar o sino a partir do patamar superior. Conferir abertura do alçapão e alcance real em jogo na primeira prova do novo conjunto. Sem mudança de jogo.

### 20/12 · FLASH-2012-02

Mantida correção 3cff755 de enseada e portal sul ligados por terreno natural. Implantar os oito lotes antes da vegetação, guardar células construídas e vãos verticais efetivos contra troncos em todos os pisos. Mais cinco encontros Towns and Towers japoneses: templo 9 × 13 × 9, novo torii, casa alta 9 × 12 × 9, oficina de pedreiro e residência grande 14 × 14 × 13. Distantes do núcleo para conservar a leitura do santuário e oferecer exploração. Conferir oito lotes íntegros, torii, sino, acesso e cinco descobertas.

Fonte das novas peças: mods instalados primeiro (Moogs Voyager Structures 1.21.1, Towns and Towers 1.13.11 e Create LTAB 4.1.1, conforme tools/ilha02_flash_assets.py). Hash de cada NBT conferido com o catálogo local e 33 modelos inspecionados nos dois ângulos; prévias e medidas em F:/Minecraft/PiratesWorldGen/ilha-02-flash-build/build/flash-views-*.jpg e flash-assets-final.log, além de amor-alternativas.jpg. Extração privada apenas de estados de blocos, sem NBT de inventários ou entidade, sem ativar pools. A biblioteca do autor (755 arquivos) foi conferida recursivamente. Verificações Java e recursos no F: concluídas. Implantação no mundo, integridade e aprovação visual cabem à principal.

<!-- motivo -->
## Motivo de existir · 22/12/2026

O sino chama quem procura disciplina. O mestre esconde a lâmina de treino no jardim.

- Desafio: Percorrer cantos da ilha 5. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `simplyswords:iron_katana`.
- Minérios: nenhum.
- Moradores na superfície: crittersandcompanions:shima_enaga, minecraft:bee, minecraft:fox, luminousworld:cherry_rose, crittersandcompanions:koi_fish.
<!-- /motivo -->
