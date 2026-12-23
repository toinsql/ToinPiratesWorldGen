# Ilha do Amor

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

## 19/12 · S11-1912-03B · Encontro no coreto e cesta para dois

No conceito ilha_do_amor.png as luzes baixas conduzem da colmeia ao coreto. Inspecionei as duas vistas de bandstand, apiary e picnic no CTOV privado. O palco tem toca-discos no centro, baú entre estantes e tulipa em vaso. O piquenique conserva bolo, bancos, toldo e barril, sem transferir inventários externos. Descartei a oficina bard pelo uso como destino musical no Violão.

Procurar o brilho da tulipa no coreto para escolher entre ouvir o disco sorteado com outro visitante e levá-lo para casa. O baú também contém duas tulipas para presentear. Sob o toldo, duas garrafas de mel e duas porções de comida no barril. Voltar ao palco com outro disco, visitar as abelhas durante o dia e comparar jardins à noite. Saque compartilhado, sem regeneração artificial. O pé do vaso e a base da cesta iluminam os acessos.

Aplicar tools/ilha_do_amor.patch e integrar as duas tabelas locais. Nas quatro rotações o baú e o barril têm ar acima no modelo. JSON, compileJava e compilação conjunta passaram. Conferir itens reais, luz, música, apiário e acesso em jogo. O desnível do jardim e a queda da referência ainda precisam de prova. Sem aprovação.

## 19/12 · S11-1912-03B · Jardim costeiro em torno de um coreto único

Complemento a 7e0f6f4. A partir do contorno sul, buscar o coreto em encosta de até um bloco de desnível, preferindo 58 blocos de recuo. A seed escolhe o lado do apiário e o piquenique procura o outro lado, com a preferência de ficar dois blocos abaixo do palco. O cálculo usa alturas locais e a implantação verifica a vegetação já gerada. Evitar a repetição de coretos e de seus saques. Sem abrir ruas no jardim.

Aplicar tools/ilha_do_amor_jardim.patch. compileJava, compilação conjunta e aplicação a seco na principal passaram. Conferir o trio em clearings.plan e no mundo. Uma posição escolhida não comprova construção, abelhas, luz, acessibilidade ou ligação entre as peças. Sem aprovação.

## 20/12 · Acessos naturais dos dois lados do coreto

A ficha pede sair do coreto a pé por lados opostos até o apiário e o piquenique. O planejador anterior favorecia alvos em lados opostos, mas aceitava um ponto no lado errado ou separado por um desnível sem considerar o caminho. Agora, ao ranquear os encaixes já previstos, procura acesso pelo lado correspondente em solo seco e com degraus de até um bloco. A verificação usa somente alturas de geração, abaixo do limite de altura. O encaixe anterior de terreno continua como alternativa, com aviso se o lado ou o acesso seco não puderem ser comprovados. Nenhuma via é aberta e não foram acrescentadas peças ou atividades. compileJava passou. Na vistoria dedicada, sair pelo lado de cada peça sem teleporte, chegar à colmeia e abrir a cesta no outro lado. Conferir a caminhada com a vegetação real e as três peças montadas.

### 20/12 · FLASH-2012-02

Preservados coreto, apiário e piquenique, agora antes da flora. Bosque de cerejeiras nas manchas livres do roseiral e seis descobertas: parque, jardim com lago de 36 células de água, fonte com flores Create LTAB, poço vinhoso MVS, chalé de prado, jardim ibérico. Preferir a queda d'água em nascente naturalmente confinada numa encosta costeira, sem escavar ou nivelar; caso o terreno não ofereça encaixe, manter o lago do jardim. Conferir luz, rosas, continuidade do bosque, água, trilhas e acesso aos três pontos originais.

Fonte das novas peças: mods instalados primeiro (Moogs Voyager Structures 1.21.1, Towns and Towers 1.13.11 e Create LTAB 4.1.1, conforme tools/ilha02_flash_assets.py). Hash de cada NBT conferido com o catálogo local e 33 modelos inspecionados nos dois ângulos; prévias e medidas em F:/Minecraft/PiratesWorldGen/ilha-02-flash-build/build/flash-views-*.jpg e flash-assets-final.log, além de amor-alternativas.jpg. Extração privada apenas de estados de blocos, sem NBT de inventários ou entidade, sem ativar pools. A biblioteca do autor (755 arquivos) foi conferida recursivamente. Verificações Java e recursos no F: concluídas. Implantação no mundo, integridade e aprovação visual cabem à principal.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Dois piratas rivais esconderam aqui a promessa que fizeram. As flores marcam o caminho.

- Desafio: Coletar minecraft:rose_bush 6. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `minecraft:totem_of_undying`.
- Minérios: nenhum.
- Moradores na superfície: naturalist:butterfly, minecraft:bee, alexsmobs:hummingbird, naturalist:firefly, luminousworld:cherry_rose.
<!-- /motivo -->
