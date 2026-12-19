# Reino Central · revisão de 17 de dezembro de 2026

Geração da etapa 09 concluída. A validação do pacote integral e do multiplayer continua nas etapas seguintes. Ver [implantação](../../islands/surface/reino_central.md), [modelos](../../islands/surface/REINO_CONSTRUCOES.md), [imagem do autor](../../references/reino-central.png) e [critérios de aprovação](../CRITERIOS.md).

## Reprodução

Usar Java 21, NeoForge 21.1.265 e a biblioteca privada local de 35 modelos, dos quais dois foram retirados da seleção para a capital. Executar os perfis em série na raiz. Cada execução cria uma pasta isolada em `build`. Conferir a saída do Python, o arquivo `evidence/gradle.log` e as imagens. O perfil com biomas inclui BOP, BWG e RU. A situação do modpack completo está no [QA naval](QA_NAVAL.md).

```powershell
$env:PYTHONUTF8 = "1"
$env:GRADLE_USER_HOME = "$PWD/.gradle/smp-home"
python tools/smp_island.py reino_central
python tools/smp_qa.py light --build
python tools/smp_qa.py naval --biomes --build
python tools/smp_qa.py client --biomes --coast --seed 0 --build
python tools/smp_qa.py client --biomes --housing --seed 0 --build
python tools/smp_qa.py client --biomes --walk --seed 0 --build
python tools/smp_qa.py client --biomes --interiors --seed 0 --build
python tools/smp_qa.py client --biomes --guide --seed -117 --build
python tools/smp_qa.py client --biomes --approaches --seed 0 --build
python tools/smp_qa.py client --biomes --districts --seed -117
python tools/smp_qa.py client --biomes --market --seed 0 --build
```

## O que conferir

O mapa de planejamento cobre X e Z de −350 a 350. O norte fica em cima. O amarelo indica pavimento, o verde escuro indica copas, o marrom mostra a projeção das construções e o creme claro marca as luminárias. A área do porto aparece preenchida porque o modelo inclui água. A varredura mede a altura do terreno seco entre vizinhos nos quatro rumos, inclusive nas bordas de chunks. Exclui o relevo interno dos modelos. O teste visita todas as ruas sem saltos diagonais e verifica os encontros com os lotes, o calado dos navios presentes e as bases das árvores importadas.

O mapa de blocos usa a cor de mapa do bloco superior e sombreia o desnível ao norte. Cada corte exibe em cima o sentido oeste–leste em Z=−40 e embaixo o sentido norte–sul em X=0, de Y=10 a 229. Os testes usam `fillFromNoise` e `SmpLandmarks.decorate` sobre ProtoChunks. Em todas as colunas das ruas, verificam o pavimento e três blocos de ar. Conferem ainda três blocos de água e três de ar no acesso ao porto, o telhado do armazém, a bandeira, o teto, o piso e a passagem junto à escada no castelo.

## Resultados com as casas do CTOV

O perfil naval `yozsu3yd` passou os 18 testes e a conferência do JAR. Todas as ruas formaram uma só rede. O desnível máximo observado entre vizinhos secos no plano foi de um bloco. Os passos até o porto usam apenas deslocamentos ortogonais no pavimento.

| Seed e mapa | Colunas secas | Pavimento | Acessos | Árvores | Luminárias | Passos até o porto |
|---|---:|---:|---:|---:|---:|---:|
| [0](../maps/smp-reino-0.png) | 190.850 | 8.606 | 73 | 436 | 127 | 326 |
| [2](../maps/smp-reino-2.png) | 180.133 | 7.781 | 68 | 384 | 113 | 316 |
| [2235](../maps/smp-reino-2235.png) | 186.892 | 8.971 | 84 | 400 | 133 | 326 |
| [−117](../maps/smp-reino--117.png) | 187.364 | 8.112 | 70 | 447 | 121 | 316 |

Na seed 0, a varredura do [mapa de blocos](../maps/smp-reino-blocos-0.png) percorreu os 1.936 chunks do quadrado de análise. Gerou 1.548 chunks de terreno especial, com 396.288 colunas. Nos demais 388, em azul escuro, verificou que nenhuma terra, via ou modelo do Reino caiu no oceano externo. Não gerou o fundo do oceano comum. Há cortes nas seeds [0](../maps/smp-reino-cortes-0.png), [2235](../maps/smp-reino-cortes-2235.png) e [−117](../maps/smp-reino-cortes--117.png). A seed 2 tem apenas o mapa de planejamento.

O cliente `b4zfqeo6` concluiu 41 capturas na seed 0, das quais 19 são do Reino. A chegada pelo [cais](../screenshots/0/reino_central/encostas/reino-cais.png) mostra os armazéns e o castelo acima da mata. Comparar a [encosta atual](../screenshots/0/reino_central/encostas/reino-castelo.png) com a antiga. A [colina](../screenshots/0/reino_central/encostas/reino-colina.png) mostra a subida contornando a fortaleza. Há luz ao longo da [rua à noite](../screenshots/0/reino_central/encostas/reino-noite.png), mas ainda há trechos escuros. O [subsolo](../screenshots/0/reino_central/encostas/reino-subsolo.png) está aberto. Na praia foram observados dois quelônios e 21 peixes tropicais. A remada deslocou a jangada 5,20 blocos. Os eventos de quebra e PvP passaram na verificação de limite.

Folhas ocultavam três câmeras. O perfil `esksshx6` repetiu a travessia e as três fotos junto às entradas, com aprovação do executor e JAR. A [ponte](../screenshots/0/reino_central/encostas/reino-ponte.png), a [casa litorânea](../screenshots/0/reino_central/encostas/reino-ctov_beach.png) e a [casa da encosta](../screenshots/0/reino_central/encostas/reino-ctov_plains.png) ficaram visíveis. Essas três fotos substituem as obstruídas no [conjunto atual](../screenshots/0/reino_central/encostas/). Os originais permanecem na pasta descartável. A distância de renderização ainda limita o horizonte e o panorama não enquadra toda a costa.

## Histórico de diagnóstico

- `yiykfwwt` deixou três cenas incompletas e uma quina de terra sob a fortaleza. A [vista antiga](../screenshots/0/reino_central/encostas/antes-castelo.png) já usa os modelos importados.
- `pf47_k5h` recuperou as cenas e confirmou a entrada a leste. A projeção separada revelou degraus e um navio encalhado. O ajuste de altura entre lotes, a saliência a oeste e a sondagem do fundo vieram depois.
- `qz58ulr4` passou os onze testes leves antes de incluir a verificação do subsolo.
- `_o52ib48` tentou gerar oceano comum com contexto incompleto. Após separar o oceano externo, `d1nwzped` revelou que parte do navio sul podia cair fora da geração do Reino. A sondagem de todos os chunks do casco resolveu o corte. `n4gahlfu` passou 18/18 antes da troca das residências.
- `k2ucdmud` mostrou o subsolo desobstruído e a vista noturna com pouca luz nas ruas. As copas no fundo da primeira vista do porto ainda estavam carregando. A câmera agora começa pelo cais e espera pelo cenário. Os acessos das casas, a subida principal e a iluminação mudaram depois desse ensaio.

## Caminhada e iluminação · etapa 09

[Abrir a galeria](../reino.html). As 19 vistas de inspeção e as cinco a pé de dia antecedem a mudança de luz. As seis vistas a pé de noite já usam o novo espaçamento. Compare o [mapa do sobrevoo](../maps/smp-reino-blocos-0.png), os [mapas da primeira revisão](../maps/iluminacao/) e o [mapa da galeria após a segunda revisão do cais](../maps/cais/smp-reino-blocos-0.png).

Na seed 0, o cliente se posicionou uma vez no cais depois do ensaio da jangada. O caminho seguiu as ruas geradas usando os controles de andar e saltar. O servidor integrado confirmou cada parada com o jogador no chão em sobrevivência. Não houve voo nem teleporte entre as paradas. A navegação manual desde a praia continua pendente.

- [Dia, p6mf29wq](../screenshots/0/reino_central/caminhada-dia/resultado.txt) passou por cinco pontos entre o guindaste e a fortaleza, incluindo a ponte e o pátio do banco. Houve 71 amostras sem luz artificial em 514 posições.
- [Noite, dlxjxfar](../screenshots/0/reino_central/caminhada-noite/resultado.txt) confirmou a abertura da porta de carvalho escuro e a entrada no [salão do banco](../screenshots/0/reino_central/caminhada-noite/percurso-salao.png), a volta pela ponte e a subida até o [interior da fortaleza](../screenshots/0/reino_central/caminhada-noite/percurso-fortaleza.png). Foram 543 transições e 75 pedidos de salto. Das 544 amostras, 414 estiveram nas ruas, todas com luz de bloco. Das 130 amostras sobre os modelos, 16 deram zero. A volta repete pontos. A comparação inclui 30 posições extras na segunda caminhada.

O cálculo de espaçamento das luminárias agora acompanha o custo da propagação nos três eixos. A [execução leve 8nocc8q8](../maps/iluminacao/resultado.txt) passou 11/11 com os três mods de biomas e a conferência do JAR. O plano da seed 2 teve 238 luminárias e 378 árvores. Nas demais, o teste percorreu o quadrado de 1.936 chunks de cada seed. Só gerou os chunks do Reino e verificou os limites no restante.

| Seed | Chunks gerados | Colunas | Árvores | Luminárias | Acessos com trajeto |
|---|---:|---:|---:|---:|---:|
| [0](../maps/iluminacao/smp-reino-blocos-0.png) | 1.548 | 396.288 | 422 | 270 | [73/73](../maps/iluminacao/smp-reino-lotes-0.csv) |
| [2235](../maps/iluminacao/smp-reino-blocos-2235.png) | 1.535 | 392.960 | 392 | 272 | [84/84](../maps/iluminacao/smp-reino-lotes-2235.csv) |
| [−117](../maps/iluminacao/smp-reino-blocos--117.png) | 1.574 | 402.944 | 438 | 243 | [70/70](../maps/iluminacao/smp-reino-lotes--117.csv) |

SmpSiteGameTest lê colisões dos blocos decorados. Busca pisos ligados à entrada com 1,8 bloco de folga e até 1,2 de desnível. Nas moradias e oficinas exige os dois lados de ao menos uma porta acessíveis, considerando portas de madeira e portões operáveis. Nos centros, porto e fortalezas exige proximidade do ponto interno. O primeiro ensaio crtgj7mt ignorou a altura fracionária do tapete em seis casas. A correção compara a altura dos pés. Essa análise aproxima a passagem de uma pessoa. Não simula todos os movimentos da porta, saltos, corrimãos nem todos os cômodos.

## Fronteira do cais

O cliente `9a4dhhf2` passou na seed 2235 com biomas e JAR. O teste `SmpClientQaBorder` solicita uma região temporária e monta os controles sobre o oceano em Y=180. Confere X=390 dentro e X=396 fora da proteção. A área é verificada vazia antes e limpa ao terminar. Um evento de extensão usa três pedras e o resolvedor de movimento, outro testa a retração grudenta. Água e fogo recebem ticks de jogo. A água entrou e a madeira queimou apenas no controle externo. Quebra e PvP continuaram corretos em X=0, 390, 391 e 650. A jangada completou o retorno e avançou 5,05 blocos com o remo.

Esses casos não demonstram todos os circuitos de redstone, fontes de lava, fogo em blocos de ar ou formas de desmontagem dos mods. Os mixins atuam no consumo de combustível pelo fogo e no fluxo horizontal externo. Os eventos de proteção são exclusivos do gerador SMP.

## Cartografia e Horizonte · etapas 09 e 20

O cliente agacha com as mãos vazias na mesa do cais sul, em sobrevivência, após posicionamento de teste. As abas do livro são a ficha, os acessos e o diário. As medidas usam os extremos secos antes das fundações. A terceira tela de `1m61hdao` omitia o Reino. A correção começou em `r08t4i3f`. Para conferir as diferenças entre versões, abra as três imagens de cada linha.

| Seed e log | Mesa X, Y, Z | Extensão | Capturas |
|---|---|---|---|
| [0 · r08t4i3f](../screenshots/0/reino_central/cartografia/resultado.txt) | −3, 63, 271 | 562 × 533 | [Ficha](../screenshots/0/reino_central/cartografia/guia-0.png) · [5 acessos](../screenshots/0/reino_central/cartografia/guia-1.png) · [Visitas](../screenshots/0/reino_central/cartografia/guia-2.png) |
| [2235 · ubqaynos](../screenshots/2235/reino_central/cartografia/resultado.txt) | −3, 63, 252 | 537 × 504 | [Ficha](../screenshots/2235/reino_central/cartografia/guia-0.png) · [5 acessos](../screenshots/2235/reino_central/cartografia/guia-1.png) · [Visitas](../screenshots/2235/reino_central/cartografia/guia-2.png) |
| [−117 · fiwvwlsk](../screenshots/-117/reino_central/cartografia/resultado.txt) | −3, 63, 241 | 517 × 510 | [Ficha](../screenshots/-117/reino_central/cartografia/guia-0.png) · [6 acessos](../screenshots/-117/reino_central/cartografia/guia-1.png) · [Visitas por região](../screenshots/-117/reino_central/cartografia/guia-2.png) |

Em 2235 o parâmetro `--restart` reabriu a partida na areia, antes de visitar a capital. O UUID do casco permaneceu igual. Nos três mundos o arquivo do diário terminou com as células da praia leste e do Reino, nessa ordem. Em −117 o cliente também mediu, em memória, 405 páginas em português com a fonte do jogo e largura de 114 pixels. Máximo de 14 linhas, na escala 2. O livro e a mesa usam as interfaces vanilla locais. A pista aparece na primeira chegada. O cadastro completo serve apenas ao ensaio de tamanho.

O diário agrupa descobertas por região e apresenta as mais recentes primeiro dentro de cada grupo. Com duas ou mais regiões, o índice aponta para cada grupo e o nome sublinhado volta ao índice. A primeira visita a uma célula dispara `SmpIslandDiscoveredEvent`. O campo `firstInRegion` identifica a primeira ilha daquele mar ou anel a partir das células já gravadas. O simples trânsito por água não conta. Não foram atribuídas recompensas.

## Iluminação do passeio e visitas às casas

No mundo de teste `dlxjxfar`, os 16 pontos sem luz eram consecutivos no cais, em X de −198 a −183, Y=64, Z=29. Duas luminárias da praça ficam agora ao lado do passeio, com os apoios e as lanternas de lados opostos da borda de chunk em Z=32. Os [18 GameTests navais de gedciwm0](../maps/cais/resultado.txt) passaram. O total de luminárias subiu para 272, 274 e 245 nas seeds 0, 2235 e −117.

Em [fjgsgt56](../screenshots/0/reino_central/antes-horizonte/resultado.txt), o validador recusou dois pisos apesar da luz mínima 2. O arquivo de região mostra 23 tijolos e dois blocos de grama até a estrada. O teste agora exige o material real de cada posição, dois blocos de ar e luz positiva. O cliente `7983ye59` confirmou 25/25 com mínimo 2.

No [percurso n9jfhe17](../screenshots/0/reino_central/interiores/resultado.txt) o personagem foi posicionado apenas na primeira entrada. Usou a interação de abrir portas e os controles de caminhar e saltar em sobrevivência. O servidor confirmou apoio em cada modelo, a visita e a volta à rua. As seis capturas abrangem as soleiras e os primeiros ambientes. A [casa litorânea](../screenshots/0/reino_central/interiores/percurso-ctov_beach-dentro.png) tem mesa, lanterna e janela. Na [casa alta](../screenshots/0/reino_central/interiores/percurso-ctov_plains-dentro.png) vê-se a escada junto à passagem. Não há inspeção de andares superiores nesse teste.

O teste antigo contou 557 transições, 63 pedidos de salto, 548 amostras de rua e nenhuma amostra sem luz de bloco. Entre os acessos (84,125) e (56,63), a diferença registrada de 545 incluía uma parada repetida para fotografar a porta. A planta confirma 544 deslocamentos para uma distância ortogonal de 90 blocos. Veja a [revisão das ruas](#ligações-entre-bairros--etapa-09).

## Visitas individuais

O servidor grava os lotes por UUID e origem da peça em `structures` no diário, mantendo os registros antigos de células. O apoio sobre uma peça da capital dispara `SmpStructureDiscoveredEvent` uma vez por jogador e implantação. A varanda ou o piso externo que pertence à peça já conta. O livro assinala com ✓ os destinos do diretório já visitados. As casas são registradas, embora estejam fora dos seis destinos. O [perfil leve r18diq1r](../maps/cais/leve.txt) passou 11/11, incluindo persistência, privacidade, os seis marcadores e navegação por 266 locais em 13 regiões. Falta uma conexão externa com o consumidor dos eventos do Horizonte.

## Limites e próxima inspeção

Testar os demais lotes com escadas e passarelas, atracação manual e duas conexões reais. O autor adiou o mod do banco e a funcionalidade do estaleiro. Os cidadãos vêm depois. Faltam o pacote completo e a aprovação visual. Preservar a ausência de fauna e minérios locais no Reino. A fauna das praias é independente.

## Quatro aproximações e fundo do mar · seed 0

O [extrato de 6t3fpiss](../screenshots/0/reino_central/aproximacoes/resultado.txt) documenta as 17 capturas a 16 chunks, o encerramento e os 25 pontos do cais com luz mínima 2. As imagens estão na [galeria](../reino.html), com os quatro pontos na areia e as comparações com fjgsgt56. A torre aparece nos quatro rumos. A copa ao sul cobre parte dela e há uma faixa de cor na água, especialmente visível nas aproximações diurnas. O acabamento do horizonte foi adiado.

Cruzei os limites centrais do gerador identificados pelo GameTest 1ghuv7w7 com o último bloco de fundo em OCEAN_FLOOR dos arquivos de região salvos em 6t3fpiss. Distâncias absolutas a partir da origem e alturas Y, na direção da praia.

| Rumo | Saída do Reino | Fundo Y | Entrada da praia | Fundo Y |
|---|---|---|---|---|
| Norte | 368→369 | 32→33 | 544→545 | 34→32 |
| Leste | 367→368 | 33→33 | 543→544 | 32→34 |
| Sul | 383→384 | 32→32 | 543→544 | 35→34 |
| Oeste | 336→337 | 33→33 | 544→545 | 34→32 |

O maior salto nessas bordas caiu para dois blocos. Há depressões isoladas no trecho de oceano comum, inclusive em Z=401 no sul. A amostragem dos eixos não cobre todo o leito. A rodada antecede os novos caminhos.

## Ligações entre bairros · etapa 09

Usei a mesma biblioteca de 35 modelos e os mesmos endereços nas duas medições. O perfil leve com biomas passou 11/11 e a inspeção do JAR em n6pre9kw e pwwgncsu. O teste visita a rede a partir de cada acesso e mede o menor número de passos ortogonais até os demais. A amostra inclui todos os pares cuja soma das distâncias horizontais em X e Z é de até 100 blocos. O [comparativo original](../maps/ruas/antes/) preserva as distâncias de partida.

| Seed e planta | Pares | Mais curtos | Acima de 3× antes → depois | Maior trajeto atual | Ruas, colunas | Árvores | Luminárias |
|---|---:|---:|---:|---:|---:|---:|---:|
| [0](../maps/ruas/smp-reino-0.png) | [295](../maps/ruas/smp-reino-rotas-0.csv) | 98 | 48 → 0 | 179 | 11.841 | 405 | 351 |
| [2](../maps/ruas/smp-reino-2.png) | [305](../maps/ruas/smp-reino-rotas-2.csv) | 107 | 21 → 0 | 188 | 10.610 | 354 | 306 |
| [2235](../maps/ruas/smp-reino-2235.png) | [404](../maps/ruas/smp-reino-rotas-2235.csv) | 156 | 73 → 0 | 190 | 12.573 | 364 | 367 |
| [−117](../maps/ruas/smp-reino--117.png) | [299](../maps/ruas/smp-reino-rotas--117.csv) | 120 | 39 → 0 | 190 | 11.134 | 419 | 318 |

Das 1.303 caminhadas, 481 encurtaram e 822 mantiveram a distância. A soma passou de 193.089 a 109.055 passos. O contorno do banco em (−112, −2) até (−119, −91) caiu de 1.274 para 154 passos. A primeira tentativa, 1ghuv7w7, dava 680 porque o custo do caminho ao redor do lote excedia o limite de busca. Agora o planejador confere o comprimento antes de aceitar a ligação. A planta mostra as ruas por cima das copas e os acessos em branco.

O [log dos testes](../maps/ruas/resultado.txt) distingue os quatro planejamentos dos três testes com blocos. Nas seeds [0](../maps/ruas/smp-reino-blocos-0.png), [2235](../maps/ruas/smp-reino-blocos-2235.png) e [−117](../maps/ruas/smp-reino-blocos--117.png) foram 35.548 pisos com três blocos livres, 227 lotes acessíveis, sem raízes suspensas ou cortes maiores que um bloco entre colunas vizinhas secas. Mais pavimento e mais luminárias ocupam parte dos jardins. Há menos árvores. A troca precisa ser revista a pé e do alto.

Na [caminhada 5a58itz9](../screenshots/0/reino_central/ruas/resultado.txt), o cliente confirmou 102 passos entre acessos e 114 incluindo a entrada e a saída das duas casas em sobrevivência. O servidor registrou ambas as descobertas. As 105 amostras da rua tinham luz de bloco. Os 32 pedidos de salto indicam que a [subida](../screenshots/0/reino_central/ruas/percurso-rua-2.png) ainda merece revisão. As [nove fotos](../screenshots/0/reino_central/ruas/) mostram os interiores e três pontos intermediários. O perfil com biomas passou também no build e na inspeção do JAR.

## Bairros em 3D

A câmera em Y=318 enquadra quatro setores de cada cidade. O restante do roteiro mostra a enseada ao nível da água, a passagem leste da fortaleza e a iluminação da encosta. As vistas aéreas mostram o traçado entre as copas. As plantas e os mapas de blocos complementam as áreas fora do enquadramento.

| Seed e registro | Setores vistos do alto | Vistas próximas |
|---|---|---|
| [2235 · i1se18r8](../screenshots/2235/reino_central/bairros/resultado.txt) | [NO](../screenshots/2235/reino_central/bairros/reino-noroeste.png) · [NE](../screenshots/2235/reino_central/bairros/reino-nordeste.png) · [SO](../screenshots/2235/reino_central/bairros/reino-sudoeste.png) · [SE](../screenshots/2235/reino_central/bairros/reino-sudeste.png) | [Enseada](../screenshots/2235/reino_central/bairros/reino-enseada.png) · [Portão](../screenshots/2235/reino_central/bairros/reino-portao.png) · [Noite](../screenshots/2235/reino_central/bairros/reino-bairro-noite.png) |
| [−117 · 7i5vljhn](../screenshots/-117/reino_central/bairros/resultado.txt) | [NO](../screenshots/-117/reino_central/bairros/reino-noroeste.png) · [NE](../screenshots/-117/reino_central/bairros/reino-nordeste.png) · [SO](../screenshots/-117/reino_central/bairros/reino-sudoeste.png) · [SE](../screenshots/-117/reino_central/bairros/reino-sudeste.png) | [Enseada](../screenshots/-117/reino_central/bairros/reino-enseada.png) · [Portão](../screenshots/-117/reino_central/bairros/reino-portao.png) · [Noite](../screenshots/-117/reino_central/bairros/reino-bairro-noite.png) |

Ambas passaram no executor. Em 2235, a 16 chunks, a névoa encobriu parte da costa. Em −117, 22 chunks ajudaram a ler a faixa de areia e as diferentes densidades dos bairros. O mar aparece preto e recortado nessas verticais. Na enseada a água aparece azul e o castelo fica acima dos armazéns. A causa da diferença visual ainda não foi isolada. A iluminação marca a subida da colina à noite. A revisão segue aberta.

## Mercado do cais leste

No [cliente 5ah65b4g](../screenshots/0/reino_central/mercado/resultado.txt) com biomas, build e JAR, a posição em sobrevivência foi preparada junto à [mesa original](../screenshots/0/reino_central/mercado/mercado-banca.png), na seed 0, em (297, 63, 10). O teste forneceu onze bacalhaus crus. A dica apareceu na primeira descoberta. A mira acertou o bloco e o uso da mão principal vazia abriu as [cinco ofertas](../screenshots/0/reino_central/mercado/mercado-ofertas.png) em português.

Uma retirada por clique e outra por Shift consumiram oito peixes. O servidor confirmou duas trocas, [seis pães e três bacalhaus restantes](../screenshots/0/reino_central/mercado/mercado-saldo.png). Três peixes não liberaram outra compra. O afastamento por teleporte de teste fechou o menu e os três peixes voltaram à mochila. Nenhum NPC foi colocado. A tela usa MerchantMenu e o jogo contabiliza a estatística padrão de troca com aldeão. O ensaio não cobre chegada remando, venda entre jogadores ou economia de longo prazo.

O [servidor leve 9uzbfiw8](../maps/escadas/resultado.txt) passou 11/11 com biomas e verificação do JAR. Cada oferta recusou a entrega de uma unidade a menos sem consumir o pagamento e aceitou o preço exato. Os resultados não são insumos diretos de outra oferta. Duas listas de ofertas mantiveram contagens independentes. A mesa real ficou dentro da proteção com dois blocos de ar acima nas três seeds. As coordenadas variam com o litoral.

## Escadas nas ruas

O ensaio upw16yh6 parou na compilação por nomes duplicados no teste de orientação. Após a correção, 9uzbfiw8 verificou a subida entre dois pisos de rua e a folga em todas as colunas. A estrutura da rede permanece igual. O planejador só usa degraus em conjuntos de duas ou mais colunas com uma direção de subida, fora das soleiras.

| Seed e mapa | Cota da banca X, Y, Z | Degraus | Acessos geométricos | Cortes |
|---|---|---:|---:|---|
| [0](../maps/escadas/smp-reino-blocos-0.png) | 297, 63, 10 | 1.262 | 73/73 | [X e Z](../maps/escadas/smp-reino-cortes-0.png) |
| [2235](../maps/escadas/smp-reino-blocos-2235.png) | 278, 63, 10 | 1.321 | 84/84 | [X e Z](../maps/escadas/smp-reino-cortes-2235.png) |
| [−117](../maps/escadas/smp-reino-blocos--117.png) | 277, 63, 10 | 1.184 | 70/70 | [X e Z](../maps/escadas/smp-reino-cortes--117.png) |

As quatro plantas anteriores conferem por SHA-256. O servidor de testes registrou atraso de 38,7 s durante o levantamento síncrono. Essa varredura faz parte da prova de geração e não mede os tempos de jogo.

No [cliente nfa3v_1q](../screenshots/0/reino_central/escadas/resultado.txt), os pedidos de salto passaram de 32 para 14. O roteiro de sobrevivência manteve 102 passos entre os acessos, 114 ao todo, duas descobertas e luz em 105/105 amostras de rua. O condutor de QA dá tempo para a subida natural do degrau antes de pedir salto. Os números medem pedidos do controle, não a quantidade de blocos de escada. Compare o mesmo trecho [antes](../screenshots/0/reino_central/ruas/percurso-rua-2.png) e [depois](../screenshots/0/reino_central/escadas/percurso-rua-2.png). No [trecho alto](../screenshots/0/reino_central/escadas/percurso-rua-3.png) ainda há mudanças de cota em blocos inteiros nas curvas. A [galeria](../reino.html) compara os nove pares da caminhada e sete ângulos dos bairros de 2235 e −117. Teste local em Node dos 88 arquivos e das 45 ações de comparação de ida e volta.

## Fronteira do Reino e baldes

[Registro de 2wgaaz5s](../screenshots/2235/reino_central/fronteira/resultado.txt), seed 2235. A bancada descartável verificou os dois sentidos dos pistões, água, lava, fogo, colocação, machado, ignição, enchimento e esvaziamento de balde, explosão e mesa comum. O bloco de vidro sobreviveu do lado protegido e quebrou fora. Os eventos de PvP e quebra distinguiram X 390 de 391 em Z 0. Falta verificar máquinas de mods e jogadores simultâneos.

O [remo](../screenshots/2235/reino_central/fronteira/smp-5-remo.png) deslocou a jangada 5,03 blocos após dois saltos locais de teste. A sequência não comprova atracação.

## Da praia ao pátio do banco

Comando usado na raiz com Java 21 e a biblioteca privada instalada.

```powershell
python tools/smp_qa.py client --biomes --land --seed 2235 --build
```

A compilação de z7r2v3o4 falhou ao tratar um array de células como lista. Em wfj_hehc, o cliente perdeu o convés na chegada após 317,20 blocos. O Gradle retornou zero e o executor recusou o percurso. A correção orienta a mira pela posição lateral do mercado e solta o remo assim que o cliente e o servidor concordam sobre a chegada.

[Registro de j6cfpqr4](../screenshots/2235/reino_central/desembarque/resultado.txt) com biomas e JAR. Depois do posicionamento inicial no convés em terra, o cliente agachou para lançar a jangada e usou o remo normal durante 317,88 blocos, sem saltos de teste. O servidor confirmou o jogador fora do casco sobre o piso em 294, 63, 0. [Chegada](../screenshots/2235/reino_central/desembarque/smp-3-chegada.png), [desembarque](../screenshots/2235/reino_central/desembarque/percurso-desembarque.png) e [passarela](../screenshots/2235/reino_central/desembarque/percurso-passarela.png). Os toldos destacam as bancas. A faixa em Z 3 permite contornar a abertura da plataforma.

O roteiro passou na [rua da oficina](../screenshots/2235/reino_central/desembarque/percurso-oficina.png) no passo 346, cruzou a ponte e terminou no [pátio do banco](../screenshots/2235/reino_central/desembarque/percurso-banco.png) no passo 642. Houve 64 pedidos de salto e nenhuma amostra sem luz de bloco, incluindo 591 amostras de rua. A foto da oficina mostra a rua de lado. A câmera das próximas execuções segue a porta. O salão foi conferido separadamente em dlxjxfar. O percurso automatizado não mede a facilidade de manobra por uma pessoa, a amarração ou a permanência da jangada após o desembarque.

## Da oficina ao açougue

```powershell
python tools/smp_qa.py client --biomes --workshops --seed 2235 --build
```

[Registro f894ldxe](../screenshots/2235/reino_central/oficinas/resultado.txt). O teste inicia no mesmo acesso atingido pelo percurso da jangada. A partir daí o jogador anda, abre as portas e volta à rua em sobrevivência. O servidor registrou as duas descobertas. Entre acessos foram 325 passos. Com as duas visitas foram 347 passos, 22 pedidos de salto e zero amostras sem luz artificial, com 328 amostras sobre ruas. O executor validou nove fotos e o JAR.

Na [oficina](../screenshots/2235/reino_central/oficinas/percurso-masons_house_1-dentro.png) há uma escada à esquerda e uma segunda porta à frente. No [açougue](../screenshots/2235/reino_central/oficinas/percurso-butcher_shop_1-dentro.png) o balcão ocupa boa parte do primeiro campo de visão. A [saída](../screenshots/2235/reino_central/oficinas/percurso-butcher_shop_1-saida.png) abre para a rua em declive. Falta percorrer a escada, os cômodos além das portas e a área de serviço. Os pontos medidos não representam todos os interiores do Reino.

## Oficina à noite

```powershell
python tools/smp_qa.py client --loft --biomes --seed 2235 --build
```

[Registro ik8nv2r0](../screenshots/2235/reino_central/andar/resultado.txt). Posicionamento inicial dentro da oficina na altura 94. Em sobrevivência, o jogador subiu a [escada](../screenshots/2235/reino_central/andar/percurso-patamar.png) até o [andar superior](../screenshots/2235/reino_central/andar/percurso-andar.png) na altura 98, desceu e passou pela porta até a [área de trabalho](../screenshots/2235/reino_central/andar/percurso-fundos.png). Voltou ao ponto inicial em 18 passos, sem pedidos de salto e com luz de bloco nas 19 posições. A foto de retorno mostra a porta em primeiro plano. O teste cobre a passagem pela oficina nesta seed. Não incluiu o balcão do açougue.

## Conferência dos modelos da etapa 09

O autor pediu uma comparação direta para os interiores importados. O teste de servidor `python tools/smp_qa.py light --build` executou os 11 GameTests em d4ivpj7y e passou na inspeção do JAR. O [resumo por seed](../maps/interiores/resultado.txt) inclui o acesso aos lotes e as quatro praias.

| Seed e CSV | Lotes | Vãos conferidos | Blocos dos modelos | Divergências |
|---|---:|---:|---:|---:|
| [0](../maps/interiores/smp-reino-interiores-0.csv) | 73 | 190.509 | 192.589 | 0 |
| [2235](../maps/interiores/smp-reino-interiores-2235.csv) | 84 | 194.903 | 201.323 | 0 |
| [−117](../maps/interiores/smp-reino-interiores--117.csv) | 70 | 190.346 | 190.651 | 0 |
| Total | 227 | 575.758 | 584.563 | 0 |

SmpSiteGameTest percorre cada coluna dos 28 modelos distintos nos chunks decorados. Compara o estado de cada bloco com a peça já rotacionada e verifica os espaços vazios acima do terreno ou da água até o último bloco da coluna. Considera o piso rebaixado do banco. As coordenadas X e Z no CSV são o canto do modelo. No açougue de 2235 com origem em (17, −154), os 937 blocos e os 306 espaços conferiram, inclusive na área de serviço. Não houve motivo para repetir a caminhada. O ensaio não cobre espaços externos sem cobertura, alterações de jogadores ou a decoração de outros mods carregados posteriormente.

O [casco persistido](../screenshots/2235/reino_central/desembarque/casco.txt) no mundo descartável j6cfpqr4 tem o mesmo UUID dos quatro quadros da travessia. O centro permaneceu próximo do cais, em (296,77, 63,22, −0,80), ao gravar o subnível. O teste não usou âncora.

## Proteção contra a quebra mecânica do Create

O Create 6.0.10 usa BlockHelper.destroyBlock para blocos quebrados por máquinas fixas e móveis. KingdomCreateMixin intercepta a chamada comum a destroyBlockAs antes de alterar o bloco ou emitir itens. A regra verifica a posição atingida no servidor e o gerador SMP. O teste leve sem Create passou, com aviso de classe opcional ausente. O [cliente tosuz6pw](../screenshots/2235/reino_central/fronteira/create.txt) na 21.1.248 chamou a rotina do mod em dois blocos de pedra de uma bancada descartável. Em X 390 a pedra permaneceu e não gerou itens. Em X 396 a pedra foi removida. O teste também repetiu os controles da divisa. [Lista de recursos e JARs](../screenshots/2235/reino_central/fronteira/mods.json). A cobertura é da rotina de quebra, não de cada montagem mecânica ou de cada mod.

## Fechamento técnico da etapa 09

No NeoForge 21.1.265, `python tools/smp_qa.py light --biomes --build` passou 11/11 testes em [vbmccjk4](../maps/interiores/neo265.txt) com BOP, RU e BWG. Os três CSV de interiores são idênticos byte a byte a d4ivpj7y. O servidor registrou uma tentativa do Regions Unexplored de localizar uma classe de tela do cliente e um erro de registro de posição do allay. Os dois apareceram antes da execução dos testes. O [cliente com Create e outros 22 JARs](QA_NAVAL.md#atualização-para-neoforge-211265) passou na mesma versão.

A revisão inclui a [galeria do Reino](../reino.html), as [quatro praias](../../islands/surface/quatro_ilhas_dos_naufragos.md), as entradas e o desembarque. As vistas aéreas de −117 ainda mostram diferenças de cor na água e as de 2235 têm névoa no litoral. O autor adiou o trabalho de LOD. A etapa de geração abrange a implantação física e os acessos. A operação de âncoras, a manobra humana e a entrega da jangada a nove conexões reais precisam de validação de navegação e multiplayer. A aprovação de temporada também depende do pacote integral.
