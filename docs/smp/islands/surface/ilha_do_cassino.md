# Ilha do Cassino

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_do_cassino` · [L675](../../MASTER_PLAN.md#L675) · [Índice das referências](../REFERENCIAS.md) · Anotação 62

## Composição e atividade

Jogar a sequência de alvos ao lado do salão. [Pesquisa de composição](https://netherixstudios.com/store/dracconos-end-spawn/). Com a mão vazia, tocar um alvo e seguir cinco indicações em dez segundos. As fichas contam pontos por sessão e não valem ouro. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `inn`. Fora do núcleo, procurar picnic, bard, bandstand em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomeswevegone:skyris_vale, alternativa minecraft:plains. Minérios — nenhum.
- Superfície — naturalist:firefly, alexsmobs:blue_jay, minecraft:rabbit.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:spider, minecraft:skeleton.
- Mesa de flechas com mão vazia — 8 `gold_nugget` → 4 `firework_rocket` e 6 `amethyst_shard` → 1 `music_disc_wait`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_do_cassino.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas um salão de jogos em madeira escura com telhado de cobre e janelas âmbar, pequeno coreto de músico e sequência de alvos coloridos ao lado do salão entre copas azuladas de Skyris Vale. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Abaixo, perspectiva da varanda aberta para os alvos e interior iluminado com fichas, sem letreiros, sem neon moderno.

## 19/12 · S11-1912-03B · Salão com alvos sinalizados e câmbio interno

O conceito do autor mostra um salão curto iluminado com alvos sob árvores azuis. Conferi inn na biblioteca privada, 44×48×43, portas e barris, e no Structure Pack os dois ângulos de casino.nbt 78×57×92 e casino (1).nbt 120×91×91. Descartados pelo volume de galpão e pelo terreno de neve com anexo arredondado, respectivamente. Nenhum download nem permissão de redistribuição presumida. O salão existente ainda é alto em comparação ao conceito.

A implantação varia até 32% do raio por eixo. Retirada a praça SQUARE, o balcão de câmbio usa o barril interno em (27,1,10) do modelo, com duas aproximações laterais desocupadas. Piquenique, bardo e coreto procuram clareiras únicas. Cinco acertos em dez segundos mantêm fichas da sessão sem valor em ouro. A próxima mira solta partículas visíveis só ao jogador e a vitória aponta para o câmbio. Voltar para trocar pepitas por fogos ou ametistas pelo disco.

Aplicar tools/ilha_do_cassino.patch. compileJava e compilação conjunta passaram. Conferir o acesso pela porta sul, a posição do balcão, cinco alvos, erro e reinício, as três clareiras e a luz. Sem aprovação.

## 19/12 · S11-1912-05C · Encaixes e cinco alvos físicos

A rodada ik5b46rx observou apenas o piquenique. As posições do bardo e do coreto foram rejeitadas. O patch conserva essas peças CTOV da seleção anterior: `plains/deco/bard_house`, 7 × 6 × 7 e 103 blocos, e `plains/jobsite/gazebo`, 7 × 9 × 7 e 209 blocos. As amostras passaram a cobrir cada coluna ocupada antes de escolher a clareira. Uma copa sobre o local só é aceita quando fica fora dos blocos efetivos do modelo. O encaixe ainda depende do chão natural e da altura dos blocos gerados.

O salão de 44 × 48 × 43 mantém a aproximação sul e o barril interno. A linha de alvos foi de três para cinco blocos, com 3 m entre centros. A sequência de cinco acertos usa todos os alvos das gerações novas e mantém a partida nos três alvos de chunks antigos. Preservados o limite de dez segundos e o câmbio.

Aplicar `tools/ilha_do_cassino.patch` antes do patch da Ilha Pirata se ambos entrarem no mesmo build. `git diff --check` e `gradlew.bat compileJava` passaram com o patch aplicado. Em QA, conferir as três clareiras inteiras, a altura das soleiras, a chegada ao barril pelo acesso sul e os cinco alvos acessíveis a pé. Cobertura visual e implantação em jogo pendentes.


## Revisão de f8g6gtfz · seed 2235

O registro de 22h27 confirma o piquenique e o coreto. O bardo foi rejeitado em [798,292]. O ajuste antecipa somente a casa do bardo CTOV de 7 × 6 × 7 para depois dos carvers e antes da decoração vegetal na carta 2. A rocha natural agora é um apoio possível, desde que as colunas ocupadas passem na altura e no encaixe. As peças existentes, a entrada e os alvos permanecem com a execução da 05C.

Este patch é um complemento à integração da 05C e de Palhaços. A compilação conjunta e a verificação das três peças da biblioteca passaram. Conferir o bardo inteiro, as duas peças que já apareceram, o acesso ao salão e os alvos na próxima rodada elegível.


## Complemento visual de f8g6gtfz · seed 2235

Na comparação da principal, o salão está legível no alto, com uma mancha contínua de solo exposto à frente. Na carta 2, a construção do núcleo passa para antes da decoração vegetal. A geração do bioma volta a ocorrer nos vãos entre o salão, a pista e os arredores, sem faixa de exclusão. A rota nova parte da ponta do caminho existente e procura margem baixa junto a água navegável. Seleciona um percurso que acompanha desníveis de até um bloco entre passos. Marca somente superfícies naturais com passagem livre, sem cortar vegetação. A chegada por água, a continuidade da rota e a leitura do salão ainda precisam de confirmação no cliente descartável.

O patch desta revisão é incremental sobre 1ace5f4, com a primeira correção do bardo já aplicada. Compilação e aplicação da pilha verificadas.


## Revisão de ofn5fnog · seed 2235

O posto do bardo gerou, mas o salvo registrou 21 células substituídas por rochas e tronco após a implantação. A proteção durante a geração passa a abranger os blocos efetivamente colocados e as duas células de circulação entre pisos e cobertura. A proteção pertence ao ProtoChunk, sem área de exclusão no entorno. O patch também fornece a proteção aos postos afetados de Pirata e Real Dominada. Compare somente após aplicar esta revisão sobre a base que já inclui `55378a5`.


## Revisão de x0_7xp0f · seed 2235

O log de 00h34 registrou `No walkable natural landing`. Depois disso os três postos aparecem com posições no log. O problema aqui é o desembarque. A busca anterior aceitava apenas água profunda quase junto ao ponto de chegada e tentava cinco pontos que podiam pertencer à mesma faixa de costa. A revisão seleciona margens em setores distintos, admite a transição rasa quando há continuidade até água navegável e procura um caminho para essas margens em conjunto. A trilha segue alturas do terreno e só marca superfícies livres. Mantidos salão, postos, proteção do bardo e cinco alvos. Conferir a chegada de barco, a saída da água e a subida até o salão na próxima rodada.


## Complemento visual · x0_7xp0f · 20/12

A proteção dos três postos foi confirmada no salvo. O mesmo salão passa a usar um encaixe no arco costeiro e mantém a frente voltada para o acesso pelo sul. A fundação fica restrita à cobertura do salão e às ligações dos alvos, sem rampa artificial prolongada até a água. Lanterna quente no caminho exterior e coreto existente em terreno compatível no entorno da frente. Mantidos o salão, os cinco alvos e os outros postos. O complemento requer o planejamento de desembarque da revisão `c935aeb`. Conferir a vista do barco sem retirar a mata, a entrada iluminada e a ligação real à margem. A aproximação visível ainda depende da implantação no mundo.

## FLASH-2012-05 · salão em escala cheia, varanda e embarcadouro

No salvo 9xh3du20 a fachada e a luz do Cassino não eram legíveis do mar. O novo salão adapta a taverna de ItsTopHatEdits do Structure Pack, em 33 × 26 × 42 blocos com 5.773 células. Os dois cassinos de 78 × 57 × 92 e 120 × 91 × 91 continuaram descartados pelo volume e pelo terreno incorporado. Os pavilhões baixos de Witch Villa do Dungeons and Taverns têm lajes planas e fachadas fechadas. A taverna escolhida conserva os dois andares, as mesas, as portas duplas e o madeiramento. O ajuste põe cobre encerado na parte alta do telhado, luz âmbar nas janelas e mesas na varanda aberta para a enseada. A importação local exclui o tapete de terreno copiado e os estados que dependem de versões posteriores ou de circuitos. Fonte privada pelo nome completo no importador, sem transportar o binário.

O salão é ancorado na costa como destino e protegido no volume entre piso e cobertura e nos blocos construídos. A rota existente procura uma margem navegável e ganha uma passarela curta na direção da água mais funda. Os cinco alvos permanecem no leste. O barril de atendimento fica na coordenada já usada pela troca do salão. O coreto passa a procurar uma clareira perto do salão. Banca de apostas, fonte, jardim, poço de cobre e refúgio em madeira do MVS instalado entram em cinco clareiras com proteção anterior à vegetação. Os dois ângulos e as dimensões por fonte estão fixados no catálogo e no importador.

compileJava processResources, JSON, git diff --check e importação privada passaram. Em QA, conferir a chegada pelo mar, o uso de barco e saída pelo embarcadouro, a fachada à noite, o caminho da varanda até o coreto e os cinco alvos. Conferir a integridade dos cinco pontos novos, dos postos alterados e o volume livre dentro do salão. A versão anterior de luz e posição de 6872f26 foi incorporada ou substituída pelo novo patch contra e0e8422 + Real Dominada.

<!-- motivo -->
## Motivo de existir · 22/12/2026

A casa sempre ganha, menos de quem entende os alvos. O dono guarda as fichas falsas num cofre.

- Desafio: Percorrer cantos da ilha 4. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `relics:golden_tooth`.
- Minérios: nenhum.
- Moradores na superfície: naturalist:firefly, minecraft:rabbit, alexsmobs:raccoon.
<!-- /motivo -->
