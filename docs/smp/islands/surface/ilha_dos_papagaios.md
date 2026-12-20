# Ilha dos Papagaios

## Escopo vigente · 19/12

- **Ilha** — Copa de jacarandás (encaixe de estruturas e segredos).
- **Peças** — pomar, ramos, papagaios e ninho do autor.
- **Vistas** — copa lilás, pomar e ovo no ramo.
- **Prova de conclusão** — alcançar o pomar e ver o ovo no ninho sustentado.

Salmoura · Lote 01 · Em teste, sem aceite visual. Marco único por seed.

[Plano 9.1](../../MASTER_PLAN.md#91-mar-de-salmoura) · [Notas e fotos](../REFERENCIAS.md) 29 · [Referência de composição](https://www.tweaktown.com/news/104253/minecraft-gets-revolutionary-new-feature-the-ability-to-pause-game-finally/index.html) · [Paisagens](../../qa/reports/QA_MONTANHAS.md)

As copas de jacarandá do BWG devem ocultar parte do pomar CTOV até a chegada a pé. Procurar papagaios e tucanos. Verificar frutas, ninhos raros e acesso ao pomar.

## Permissões do preset

- Bioma preferido `biomeswevegone:jacaranda_jungle` e base de contingência `minecraft:plains`.
- Minérios permitidos — minecraft:copper_ore.
- Superfície — minecraft:parrot, alexsmobs:toucan, alexsmobs:hummingbird, crittersandcompanions:leaf_insect.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:glow_squid, alexsmobs:centipede_head.

As listas indicam permissão. Confirmar os blocos, a fauna e os acessos em mundo descartável. [Seleção das peças](../ESTRUTURAS.md) e [resultados do lote](../../qa/reports/QA_SALMOURA.md).

[Revisão futura](../REPAGINACOES.md) · Checar se a mata deixa ver clareiras e se o pomar se integra às copas.

## Carta 2 · Exploração

Procurar pomares e acampamentos entre os jacarandás e conferir as aves frugívoras. Peças dos [acervos CTOV e Trek](../ESTRUTURAS.md), conforme o terreno. Verificar variação, acesso e iluminação.

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md) · Ainda sem aprovação. Conferir em 0, 2235 e −117 os encontros efetivos na superfície e em grutas, os pontos externos e a atividade. A lista de espécies permite o nascimento e não garante presença. Falta comparar descobertas com uma repetível do mesmo porte e demonstrar a meta de 5×.

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_dos_papagaios.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas selva costeira de jacarandás com copas lilases altas e entrelaçadas, pomar frutífero sem prédios quase invisível do mar, papagaios e tucanos de cores vivas, ninhos entre galhos. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Vista inferior no pomar escondido, olhar entre troncos e frutas rumo a um ninho. Nenhuma casa.

### 19/12 · S11-1912-01B · implantação em revisão

Seguir as aves entre as copas até a reserva de frutas do pomar.

No conceito, os frutos ficam escondidos entre jacarandás. Conferidos os quatro tipos de folha de jacarandá no JAR do BWG 2.6.4 e as composteiras nos NBT orchard e sea_orchard. Com sementes de trigo, tocar as folhas observando um papagaio e um tucano em qualquer ordem. A composteira central ou a do pomar com baús dá a pista e libera uma maçã dourada por jogador. Ninhos e integração das copas ainda pendentes.

compileJava em lote passou. Pendente em mundo descartável pela principal — fauna real, linha de visão, dois pomares e recompensa. Sem aceite.

### Referência específica do autor · 19/12 · ninho-copa

[Original recebido](../../references/autor-1912/ninho-copa.png). Ninho aberto de madeira 2 × 2 × 2 com ovo sobre ramo real de jacarandá na copa, respeitando tronco e folhagem. Restrita a esta peça. Pendente de implementação e comparação no cliente.



### 19/12 · S11-1912-01B/C · Apoiar o ninho aberto na ramificação do jacarandá

Original do autor em autor-1912/ninho-copa.png. Modelo de madeira 2 × 2 × 2 com ovo de quartzo e duas faces abertas. Procurar em copas de jacarandá com madeira vizinha na horizontal e folhas acima, somente em oito posições de ar no chunk ativo. Conferidos os nomes dos troncos e folhas em BWG e BOP, oito estados e limites das caixas. compileJava com patches passou. Verificar frequência, suporte, abertura, aves e visada da copa junto ao pomar na principal. Comparação visual pendente.



### 19/12 · S11-1912-01B/C · Sincronizar a textura do ovo da copa

A correção da principal usa quartz_block_bottom. Igualdade dos cinco modelos JSON conferida diretamente com o checkout compartilhado. Nenhuma nova mudança de jogo na integração da principal. Manter a prova pendente de 6d87496.

### 19/12 · S11-1912-01D · Apoiar o ninho em dois blocos de ramo perto do pomar

O ninho só encaixa quando dois blocos contíguos de madeira de jacarandá sustentam a base, com folhas acima e visada livre em uma das faces abertas. A busca é mais frequente até 72 blocos do pomar central. A construção continua dentro do chunk ativo, sem podar a copa. O log da rodada informa a posição. compileJava conjunto passou. Conferir acesso ao pomar, visada do ovo, sustentação e frequência em jogo.

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_papagaios · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_papagaios.jpg) · Jacarandás presentes e trilha sob as copas. O ninho e o ovo não aparecem nas quatro vistas. Não declarar ausência. Com a revisão do pomar, conferir apoio no galho, visibilidade da pista e acesso desde a costa. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).
