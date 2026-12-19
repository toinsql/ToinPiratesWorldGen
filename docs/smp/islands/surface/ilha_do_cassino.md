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
