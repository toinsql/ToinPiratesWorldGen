# Ilha Pirata

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_pirata` · [L673](../../MASTER_PLAN.md#L673) · [Índice das referências](../REFERENCIAS.md) · Anotação 33

## Composição e atividade

Atracar sob as bandeiras do porto e negociar pescado por uma luneta. [Pesquisa de composição](https://piratemc.com/topic/competition-build-a-pirate-creative-spawn/). Buscar a bandeira preta e o toldo listrado no cais oeste. A bancada de troca fica debaixo do toldo. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `longship`. Fora do núcleo, procurar tent, fishing, saw em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:tropics, alternativa minecraft:plains. Minérios — minecraft:coal_ore.
- Superfície — minecraft:pillager, alexsmobs:seagull, minecraft:parrot, naturalist:crab.
- Subsolo — minecraft:lush_caves com minecraft:drowned, minecraft:skeleton, minecraft:bat.
- Mesa de flechas com mão vazia — 16 `string` → 1 `crossbow` e 8 `cod` → 1 `spyglass`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_pirata.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é povoada. Mostre apenas porto clandestino hostil sob enormes bandeiras negras, navio comprido atracado, estacas, barracas de mercado de pescado, oficina de serragem, casas de madeira naval reaproveitada sobre a enseada, piratas e mata tropical densa. Arquitetura própria em todas as fachadas, volumes e entradas variados, caminhos locais acompanhando o terreno, nada de vila genérica.Da sombra das lonas do mercado enquadrar o navio e a entrada estreita entre penhascos. Paleta de alcatrão, cobre e velas vinho.

## 19/12 · S11-1912-03B · Atracação do navio e carga junto ao púlpito

O conceito ilha_pirata.png pede um cais hostil, sinal preto e mercado clandestino entre penhascos. Comparei as duas faces de longship 21×22×13, saw, fishing, kitchen, beach_center, sea_books, villa e sea_orchard da biblioteca privada de tools/smp_salmoura.py. Descartei a praça de barracas brancas e o pomar de chegada. O núcleo agora mantém livres a vista do sino e a saída para o toldo, com oito peças diferentes e sem repetir a serraria, a tenda ou a pesca das três clareiras. Uso local, sem distribuição presumida.

O navio passa de Z65 a Z62 local, com amarração lateral 0 ou 1 por seed. O deslocamento −1 colidia com um alçapão em Y65. Em ambas as opções livres o cais termina em 58 e a borda da embarcação começa em 59. Ao desembarcar, decidir entre o convés próximo do púlpito com o baú de provisões (15,3,4) e a travessia até o toldo a oeste. Voltar com bacalhau para a luneta ou linha para a besta. Conferir o bloco livre acima do baú e a abertura real.

Aplicar tools/ilha_pirata.patch. compileJava e compilação conjunta passaram. Validar pela água, passarela, presença hostil, cômodos e trocas. A costa ainda usa a geometria antiga do porto e requer avaliação contra o conceito. Sem aprovação.

## 19/12 · S11-1912-05C · Encaixe da casa de pesca

ik5b46rx salvou tenda e serraria e rejeitou a casa de pesca em [2208,235]. Mantida a peça CTOV `beach/jobsite/fishing_hut`, 9 × 9 × 9, com 158 blocos. O patch mede as colunas ocupadas durante a busca, aceita areia natural sob a casa de pesca e permite copa alta somente fora do volume de blocos efetivos. A casa continua sujeita a checagem no terreno real. O navio 21 × 22 × 13 e a passarela que aproximou casco e cais permanecem como na base integrada. O baú junto ao púlpito é a carga a localizar no convés.

Aplicar `tools/ilha_do_cassino.patch` antes de `tools/ilha_pirata.patch`, pois ambos tocam a mesma seleção de clareiras. A compilação conjunta e `git diff --check` passaram. Em QA, conferir o modelo salvando inteiros os três postos, aproximar pela água, cruzar a passarela e abrir o baú junto ao púlpito. O posicionamento em jogo e a travessia permanecem pendentes.


## Revisão de f8g6gtfz · seed 2235

A casa de pesca e a serraria foram registradas como implantadas. O modelo `tent` de 9 × 5 × 9 e 139 blocos foi rejeitado em [2234,242]. A tenda passa a validar as colunas efetivas e pode se apoiar em areia natural. A colocação passa para depois dos carvers e antes da decoração vegetal na carta 2. Os demais postos permanecem na fase anterior da 05C.

Este patch assume a integração da 05C, de Palhaços e do complemento do Cassino. A compilação conjunta e a verificação das três peças da biblioteca passaram. Conferir tenda completa, os outros dois postos, a travessia do cais e a carga junto ao púlpito.


## Complemento visual de f8g6gtfz · seed 2235

A comparação mostra a enseada como um retângulo de margens retas e pouca vegetação entre os serviços. Na carta 2, o gerador deixa de escavar e preencher a bacia decorativa inteira. A densidade do terreno limita a calha de navegação sob o navio. As margens e o fundo fora da calha voltam ao relevo do bioma. A passarela central mantém a ligação com o casco. A travessa e dois píeres curtos em posições diferentes alcançam a praia e o mercado, com apoios somente sob os pontos construídos. A decoração vegetal volta aos vãos depois da implantação das peças.

O patch desta revisão é incremental sobre 1ace5f4 e o complemento visual do Cassino. Compilação e aplicação da pilha verificadas. Conferir margem e fundo ao redor do cais, tenda, acesso do convés à passarela e aos serviços e abertura da carga.


## Revisão de ofn5fnog · seed 2235

A tenda e a serraria foram registradas no mundo. A casa de pesca foi rejeitada em [2208,235], e as folhas da palmeira invadiram a tenda. A casa de pesca entra antes da decoração vegetal e a proteção pontual do patch do Cassino abrange a tenda e a casa de pesca. Preservada a revisão de enseada `10a816c`, que ainda não estava no cliente desta rodada. A densidade visual do casario precisa ser reavaliada junto à enseada integrada antes de deslocar casas que já geraram.

## FLASH-2012-05 · porto de madeira nas encostas

A comparação de x0_7xp0f confirmou os três postos e o navio, com casario de barro genérico e a tenda escondida pela folhagem. Nas cartas v2, o povoado da costa usa sete modelos diferentes em lotes sorteados no relevo atrás do cais. A taverna, a casa comprida, a moradia e a oficina vieram dos módulos de pântano do Dungeons and Taverns. A armaria, a casa de cartas e o alojamento são de Towns and Towers. Cada casario abre em um piso real, tem portas ou entradas próprias e usa os móveis e as bancadas do modelo. Os encaixes projetam os ramais caminháveis sobre o terreno existente. Toldos vermelhos pontuam as entradas que têm espaço. O depósito, o facho, a torre de vigia, a fogueira e o bote de salvamento formam cinco descobertas separadas. O conjunto de barro anterior e os módulos de selva com telhado verde ficaram fora por repetir o problema confirmado em QA.

Modelos revistos nos dois ângulos do catálogo, dimensões e hashes presos no importador privado. O facho do Fisherman's Haven mantém a geometria com corrente vanilla adequada. A tenda procura um trecho aberto junto à encosta e ganha reserva de ar na entrada em direção oeste rotacionada. A madeira, o piso e o acesso de cada novo lote entram na geração anterior à vegetação. O navio, a passarela, a carga e o mercado clandestino do cais preservam a montagem aprovada.

compileJava processResources, JSON, importação e git diff --check passaram. No salvo, conferir as sete construções, o caminho desde o cais e as cinco descobertas únicas. Checar acessos, diferentes alturas, casario de madeira, tenda livre no interior e na entrada e visada à noite. Reaproveitar as provas do navio e da carga em x0_7xp0f até haver mudança efetiva.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Ninhada de contrabandistas. O capitão morto ainda guarda a parte dele do saque.

- Desafio: Vencer o campeão td:captain_skeleton Capitão_Sem_Partilha. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `treasures_of_the_dead:captain_hat`.
- Minérios: nenhum.
- Moradores na superfície: minecraft:pillager, alexsmobs:seagull, treasures_of_the_dead:totd_skeleton.
<!-- /motivo -->
