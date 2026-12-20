# Ilha do Amor

## Escopo vigente · 19/12

- **Ilha** — Jardim de rosas (encaixe de estruturas e segredos).
- **Peças** — coreto, bancos, apiário e piquenique.
- **Vistas** — encosta, coreto e laterais do jardim.
- **Prova de conclusão** — percorrer os dois lados do coreto até colmeia e piquenique.

Salmoura · Marco único em teste. [Plano](../../MASTER_PLAN.md#91-mar-de-salmoura) · [Caderno](../REFERENCIAS.md) 94 · fotos gerais · [Paisagens](../../qa/reports/QA_MONTANHAS.md)

[QSMP Updates](https://x.com/QsmpEN/status/1669845857284558849) inspira o enquadramento do coreto entre flores e áreas de descanso. Referência apenas visual.

## Permissões do preset

- Bioma preferido `biomeswevegone:rose_fields` e base de contingência `minecraft:plains`.
- Minérios permitidos — nenhum.
- Superfície — naturalist:butterfly, minecraft:bee, alexsmobs:hummingbird, naturalist:firefly.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:axolotl, minecraft:glow_squid, minecraft:spider.

## Carta 2 · Exploração

Seguir as flores até o coreto, os apiários e os piqueniques. Verificar se o passeio atrai polinizadores de dia e se há vaga-lumes à noite. Peças dos [acervos CTOV e Trek](../ESTRUTURAS.md), conforme o terreno. Verificar variação, acesso e iluminação.

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md) · Ainda sem aprovação. Conferir em 0, 2235 e −117 os encontros efetivos na superfície e em grutas, os pontos externos e a atividade. A lista de espécies permite o nascimento e não garante presença. Falta comparar descobertas com uma repetível do mesmo porte e demonstrar a meta de 5×.

### Cliente 7g3d6bkt · seed 2235

X 8823 Z 26, diâmetro nominal 1.248. Seis abelhas. Árvores vermelhas e azuis esparsas entre flores. Conferir a frequência das estruturas externas e o nascimento das outras espécies. Amostra de animais em torno do panorama, sem censo subterrâneo.

### 6q708grk · seed 2235 · mapa de blocos parcial

A segunda amostra no mesmo local ainda mostrou só seis abelhas. A noite ficou escura e não confirmou vaga-lumes. Investigar a categoria de spawn e visitar os apiários. [Galeria](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/index.html#ilha_do_amor).

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_do_amor.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas jardins costeiros de roseiras abundantes em encostas, um único coreto aberto em madeira clara, bancos de descanso e apiários, borboletas, beija-flores e abelhas. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Abaixo, coreto enquadrado por roseiras com luz de lanternas e vaga-lumes ao crepúsculo. Sem símbolos de coração gigantes.

## 19/12 · S11-1912-03B · Encontro no coreto e cesta para dois

No conceito ilha_do_amor.png as luzes baixas conduzem da colmeia ao coreto. Inspecionei as duas vistas de bandstand, apiary e picnic no CTOV privado. O palco tem toca-discos no centro, baú entre estantes e tulipa em vaso. O piquenique conserva bolo, bancos, toldo e barril, sem transferir inventários externos. Descartei a oficina bard pelo uso como destino musical no Violão.

Procurar o brilho da tulipa no coreto para escolher entre ouvir o disco sorteado com outro visitante e levá-lo para casa. O baú também contém duas tulipas para presentear. Sob o toldo, duas garrafas de mel e duas porções de comida no barril. Voltar ao palco com outro disco, visitar as abelhas durante o dia e comparar jardins à noite. Saque compartilhado, sem regeneração artificial. O pé do vaso e a base da cesta iluminam os acessos.

Aplicar tools/ilha_do_amor.patch e integrar as duas tabelas locais. Nas quatro rotações o baú e o barril têm ar acima no modelo. JSON, compileJava e compilação conjunta passaram. Conferir itens reais, luz, música, apiário e acesso em jogo. O desnível do jardim e a queda da referência ainda precisam de prova. Sem aprovação.



## 19/12 · S11-1912-03B · Jardim costeiro em torno de um coreto único

Complemento a 7e0f6f4. A partir do contorno sul, buscar o coreto em encosta de até um bloco de desnível, preferindo 58 blocos de recuo. A seed escolhe o lado do apiário e o piquenique procura o outro lado, com a preferência de ficar dois blocos abaixo do palco. O cálculo usa alturas locais e a implantação verifica a vegetação já gerada. Evitar a repetição de coretos e de seus saques. Sem abrir ruas no jardim.

Aplicar tools/ilha_do_amor_jardim.patch. compileJava, compilação conjunta e aplicação a seco na principal passaram. Conferir o trio em clearings.plan e no mundo. Uma posição escolhida não comprova construção, abelhas, luz, acessibilidade ou ligação entre as peças. Sem aprovação.
