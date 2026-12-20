# Ilha Linda

## Escopo vigente · 19/12

- **Ilha** — Prado florido (encaixe de estruturas e segredos).
- **Peças** — ruína entre flores, tesouro e piquenique.
- **Vistas** — escarpa, ruína e clareira inferior.
- **Prova de conclusão** — chegar à ruína e acessar o tesouro e o piquenique.

Salmoura · Marco único em teste. [Plano](../../MASTER_PLAN.md#91-mar-de-salmoura) · [Caderno](../REFERENCIAS.md) 66 · fotos gerais · [Paisagens](../../qa/reports/QA_MONTANHAS.md)

[Elarion](https://www.planetminecraft.com/project/free-elarion-3-5k-rpg-survival-map-1-20-survival-friendly-java-download/) inspira a alternância de pedra, vegetação baixa e campos de flores. Referência apenas visual.

## Permissões do preset

- Bioma preferido `regions_unexplored:flower_fields` e base de contingência `minecraft:plains`.
- Minérios permitidos — nenhum.
- Superfície — minecraft:rabbit, crittersandcompanions:ladybug, naturalist:hedgehog, naturalist:butterfly.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:glow_squid, minecraft:skeleton.

## Carta 2 · Exploração

Buscar trechos de pedra entre as flores e investigar o piso das ruínas à procura de luz de sapo ocre. Piqueniques devem formar pausas no caminho. Peças dos [acervos CTOV e Trek](../ESTRUTURAS.md), conforme o terreno. Verificar variação, acesso e iluminação.

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md) · Ainda sem aprovação. Conferir em 0, 2235 e −117 os encontros efetivos na superfície e em grutas, os pontos externos e a atividade. A lista de espécies permite o nascimento e não garante presença. Falta comparar descobertas com uma repetível do mesmo porte e demonstrar a meta de 5×.

### Cliente 7g3d6bkt · seed 2235

X −8753 Z 4317, diâmetro nominal 1.336. 8 coelhos e 4 ouriços. Campo florido e escarpa costeira visíveis. A amostra não comprova a presença das ruínas. Amostra de animais em torno do panorama, sem censo subterrâneo.

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_linda.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas campos floridos multicoloridos, vegetação baixa, escarpas de rocha clara e uma pequena ruína de pedra coberta de flores escondendo tesouro, coelhos e ouriços. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Sem habitantes. Abaixo, folhas e pétalas no primeiro plano quase ocultam o canto de um baú na ruína com vista do oceano.

## 19/12 · S11-1912-03B · Pista luminosa nas pedras das ruínas floridas

O conceito ilha_linda.png emoldura o achado entre flores e pedras. A vista de 7g3d6bkt não provou a ruína. Inspecionei a garden_ruin privada de 4×4×6 em duas vistas e nas quatro rotações. Há lajes e degraus sobre parte do piso. O piquenique não tem o pavimento de pedra da pista.

Na variante 2, selecionar um paralelepípedo livre por cima e com terra ou pedra embaixo. O vidro amarelo revela a luz de sapo ocre, que o visitante pode desenterrar ou manter como sinal à noite. No retorno ao campo, a ausência da luz distingue uma ruína explorada. Não retirar flores nem abrir vala. Aplicar tools/ilha_linda.patch. As quatro rotações têm ao menos um candidato no modelo. compileJava e compilação conjunta passaram. Conferir luz, integridade do jardim e retirada em uma ruína nova. O arco florido maior e o baú da referência seguem pendentes. Sem aprovação.



## 19/12 · S11-1912-03B · Uma ruína sobre o piquenique da encosta

Complemento a cd1c931 para layout v2. A malha antiga podia repetir a mesma ruína sem relação com o piquenique. O plano escolhe uma direção pela seed, procura um ponto de terreno com até um bloco de desnível na faixa externa de 72% a 93% do raio e favorece o piquenique abaixo da ruína, mais próximo da água. A única ruína usa a variante de tesouro. A vegetação nasce antes de testar as quatro orientações e posições locais. Registrar como falha se faltar peça, mesmo com posição reservada.

Aplicar tools/ilha_linda_encosta.patch. compileJava, compilação conjunta e aplicação a seco na principal passaram. Conferir os dois pontos de clearings.plan, subida, pista de âmbar e solo. Sem aprovação.
