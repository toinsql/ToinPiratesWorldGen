# Ilha dos Correios

## Escopo vigente · 19/12

- **Ilha** — Porto postal (vila ou destino com atividade central).
- **Peças** — cais, torre do globo, triagem, arquivo, oficina e demais lotes postais.
- **Vistas** — globo do convés, chegada, rua, interior e noite.
- **Prova de conclusão** — ir do cais às nove entradas e usar a triagem.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_dos_correios` · [L695](../../MASTER_PLAN.md#L695) · [Índice das referências](../REFERENCIAS.md)

## Composição e atividade

Buscar mapas e livros para levar correspondência a outros portos. [Pesquisa de composição](https://www.pinterest.com/pin/minecraft-flower-shop--627337423118275362/). Verificar os púlpitos e o acesso ao salão de mapas. As rotas por corvos ficam para outra etapa. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `maps`. Fora do núcleo, procurar maps, apiary, picnic em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:field, alternativa minecraft:plains. Minérios — nenhum.
- Superfície — alexsmobs:crow, naturalist:bird, minecraft:horse.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:glow_squid, minecraft:spider.
- Mesa de flechas com mão vazia — 6 `paper` → 1 `writable_book` e 8 `feather` → 1 `map`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.


### 18/12 · triagem · placeholder town

Campo BOP. [Referência de torre](https://www.9minecraft.net/the-pillager-outpost-map/) para recorte vertical sobre o campo. MVS data/mvs/structure/1_21_0/cartographer_tower/{base,top}.nbt, 22×58×21. As duas vistas simplificadas ocultam a cor do globo. No NBT montado, a partir de Y local 48 há 153 concretos azuis, 104 verdes, 74 vidros brancos e 57 pedras luminosas. Pilares de carvalho sobre tijolos de pedra. Repetir o contraste entre madeira, vidro iluminado e azul nos serviços. Uma porta, mesa cartográfica, púlpito, vinte estantes, cinco baús, vinte e uma lanternas. Verificar acesso entre andares. Trek data/trek/structure/village/plains/houses/plains_stable_1.nbt, 8×8×12, telhado baixo, dois pontos de luz, candidato para troca de montaria. Rota proposta da estrebaria à torre, escolher entre livro e mapa e levar a correspondência a outro porto. Sem entrega comprovada.

Phantom Node sem estação confirmada. [PostOffice de PFComie](https://www.minecraft-schematics.com/schematic/1522/) é pequena e moderna, .schematic, destoaria da torre. Shulkr sem estação confirmada. [Coop 1](https://bloxelizer.com/schematics/coop-1) não comprova serviço postal. Sem importação ou permissão presumida. Faltam moradias, triagem e caminho compatíveis. Não testar a vila antiga.

Inspeção dos dois ângulos do conjunto meadow_swiss de T&T. A biblioteca e a casa de flecheiro compartilham telhados castanhos e panos claros que não recuperam o globo da torre. A casa data/biomeswevegone/structure/village/skyris/houses/skyris_cartographer_house_1.nbt usa prismarinho escuro, vidro azul e 36 estantes Skyris. Candidata para arquivo, pendente verificar os blocos locais. Sem ativação.

Dungeons and Taverns 4.4.4, data/nova_structures/structure/tavern/tavern_event_trader_car_cartographer.nbt. Carroça 5×4×5 de carvalho com toldo de lã, vela e mesa de cartografia. Dois conectores structure_void omitidos conforme estado final. [Importação local](file:///F:/Minecraft/PiratesWorldGen/smp-qa/mail-cart-2212.txt) de 53 blocos como mail_cart, sem entidades. Conferir se a parada secundária permite copiar mapas e descobrir a próxima entrega. Não distribuir sem confirmar permissão.

### 18/12 · Retomada das peças

[Medieval Venture](https://www.planetminecraft.com/project/medieval-venture-vanilla-1-19-2-download/) como referência de agrupamento em torno dos campos. Na prévia de dois ângulos do catálogo, o toldo claro da carroça de 5 × 4 × 5 e o carvalho combinam com os apoios da torre. Aproveitar a mesa da carroça como parada secundária e preservar a leitura do globo acima dos telhados. A casa Skyris de telhado azul recupera essa cor, mas falta confirmar a paleta instalada e as habitações. No modelo mail_tower, porta em (−6,1,0), púlpito (3,2,0) e mesa de cartografia (−3,23,0), relativos ao centro inferior. A oficina mail_quills inclui mesa de flechas em (−2,1,−1), candidata ao serviço. Sem ativação ou teste do protótipo.
18/12 · O JAR Oh-The-Biomes-Weve-Gone-NeoForge-2.6.4.jar bate com o inventário. O NBT descomprimido de skyris_cartographer_house_1 confere com o hash 04aff212aae6060ba5e359828596e9a66eb9b3f77cb5ab7d41a919adec5c1f56. Os doze blocos BWG têm blockstates no JAR. A porta da torre abre no eixo X e a de mail_quills no eixo Z. Ainda falta conferir o registro em jogo. SQUARE segue inativo no QA.


### 18/12 · Conceito visual GPT Image

[Conceito de duas vistas](../../references/conceitos/ilha_dos_correios.png). Resumo do pedido visual e aplicação. Ilha povoada de campos com torre cartográfica e globo azul, arquivo, carroça de toldo branco, estábulo, oficina e porto de encomendas. Chegada de navio ao entardecer e rua a pé. Manter telhados azul-petróleo, madeira clara e entradas escalonadas. A encomenda dá escolha entre a carroça e a sala de mapas elevada, com retorno à oficina. A imagem é referência de projeto. Sem aceite ou prova de geração.

### 18/12 · Serviço e estações

Correios continua SQUARE. A entrega agora guarda o primeiro selo e permite voltar ao púlpito para a rota restante. Duas esmeraldas por rota, uma vez cada. Migração da entrega antiga pelo campo route. As assinaturas conferem no NBT de mail_tower, mail_cart e mail_quills. Ensaio local Java com o trecho da transição e inventário simulado em build/MailCheck.java passou nas duas ordens, tentativa de repetir, entrega antecipada e migração. Falta implantar as estações, ligar o cais à torre e conferir no servidor. [Medições](file:///F:/Minecraft/PiratesWorldGen/smp-qa/mail-grain-stations-nsz881j_.txt)

### 19/12 · Implementação em revisão

O jogador procura o globo para recolher a encomenda e escolhe entre subir à mesa da torre ou localizar a carroça. A oficina recebe o papel. O outro selo dá motivo para voltar. O moinho não usa esse circuito. As posições dos dois ramos variam com a seed e com a diferença de altura do solo.

O destino vem de MoogsVoyagerStructures, cartographer_tower/base e top. Duas peças até Y local 57, globo azul com dourado, madeira, arcos verticais e porta de escala humana. Carroça de Dungeons and Taverns com toldo claro. Em Oh-The-Biomes-Weve-Gone-NeoForge-2.6.4.jar, data/biomeswevegone/structure/village/skyris/houses/, skyris_cartographer_house_1 abriga o cartógrafo, small_house_3 o cavaleiro, small_house_4 os triadores e small_house_5 o piloto. Telhados azuis, panos claros, camas e volumes distintos. Descartei a biblioteca Skyris de 21×21×22 que concorre com o globo e a flecharia Skyris sem mesa de flechas. Arquivo e oficina CTOV ainda destoam das casas no telhado. Conferir no jogo. [Dois ângulos dos candidatos](../../../../build/pieces.jpg). Uso privado dos modelos. Falta ligar ao desembarque e demonstrar comércio e percurso.

### 19/12 · [Comparação com Pequeninos e Trevos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-asn2tzu1.html)

Sete moradores registrados. Uma transição de grama para terra no estábulo em (-22091,93,-4670). As casas ficaram isoladas. Rua skyris_straight_03 e skyris_lamp_1 de BWG, andesito e dacito para a rota postal. Acesso a pé, continuidade das copas e luz noturna ainda abaixo da meta. Sem aprovação.

### 19/12 · [Atividade e3u0g_vn · 2235](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-e3u0g_vn/evidence/ilha_dos_correios-activity.txt)

Quatro assinaturas postais únicas, nove entidades de bloco na torre, 480 blocos de andesito, oito postes sobre grama. Detectado desnível na saída da torre. Apenas pré-requisitos verificados, sem aprovação. [Comparação das sete capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-e3u0g_vn/evidence/atividades-review.jpg).

### 19/12 · [Conectividade no salvo](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-m0oyabch/evidence/ilha_dos_correios-walk-supports.txt)

Correios, m0oyabch. Entrada da torre livre. A análise dos blocos indica rotas da estante até a mesa superior, a carroça e a oficina. O globo ainda não aparece na chegada pelo mar e as ruas têm interrupções. Verificar entregas nas duas ordens, pagamentos e persistência em sobrevivência. [Comparativo](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-19-12.html).

## 19/12 · [Comparação visual c34zz_iv](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-c34zz_iv.html#ilha_dos_correios)

Seed 2235. As oficinas ficaram mais próximas do globo. A chegada pelo mar continua sem a torre e o cais da referência. As fachadas e a iluminação ainda não apresentam a continuidade do conjunto original. A grade alcançou nove lotes. Os trechos de rua e a vegetação ainda não oferecem a sequência de fachadas e acessos dos Pequeninos nem a silhueta de Campos de Trevo. Aprovação pendente.

### 19/12 · Conferência da principal · seed 2235

od38solq, evidence/ilha_dos_correios-walk_grid.txt 8/9. Conferi no save folhas de carvalho dos dois lados da porta (-22074,91,-4604), em X -22073 e -22075. Buscar outro encaixe sem limpar o entorno. c34zz_iv mostra costa sem torre nem cais. Com implantação nova, verificar triagem, lotes deslocados, fachadas, cais e chegada. [Comparativo parcial](file:///F:/Minecraft/PiratesWorldGen/smp-qa/base1912-s4g5qhs_/comparacao.jpg). Sem novo cliente ou aceite.



### 19/12 · S11-1912-01B · implantação em revisão

Aproximar a torre da costa e ligar a margem seca à rede postal.

Aplicar tools/ilha_dos_correios.patch na base 46d2038. O recuo de 56 blocos usa a procura de costa por seed e preserva o terreno de routes. A torre de 22 × 58 × 21 favorece a porta sul e penaliza a obstrução do globo pelo relevo. A busca das fachadas passa de dois ramos de 21–43 para três de 21–36, com preferência pelas laterais da chegada. A subida parte de Y64, com sete tentativas transversais. Falha de encaixe gera aviso e exige revisão. A estante leva ao selo da carroça ou ao da torre e o balcão paga uma vez por percurso. Voltar pelo outro selo.

No NBT privado de mail_sorters (17 × 20 × 15) a porta fica em (9,1,9), eixo X. Não existem folhas nos dois vãos do modelo. A nova implantação desloca a triagem sem cortar copas. A altura de ruído não prevê folhas de decoração. Conferir os dois lados na seed 2235, os nove lotes, continuidade das fachadas e visibilidade do mar contra o conceito. Sem aceite.

Cais ainda pendente. No catálogo, end_castle/dock/dock_house_cross e end_castle/main/end_castle_galleon_dock_1 e 2 aparecem nos dois ângulos com torres e alvenaria incompatíveis. Nos oito acervos, ct-overhaul-village.zip, data/ctov/structure/village/swamp/deco/pier.nbt, é só um tablado de 5 × 2 × 5 com 15 tábuas, dez troncos e um conector vazio. Sem apoio nem serviço coberto. Inspeção local, sem redistribuição. A rota em terra não resolve o cais.

Gradle compileJava com sobreposição temporária do patch passou. Ensaio isolado do A* em margem sintética desviou de obstáculo em 46 pontos, recusou terreno inteiramente bloqueado e preferiu a porta sul. Falta validação em mundo pela principal.

Conservar a torre de f22_ynrn e encaixar o cais coberto na subida.

Conferi as fotos e blocos salvos de f22_ynrn, 2235. O globo já aparece. A oficina tem folhas nos dois lados em Y92. A triagem contém tronco de carvalho a leste da porta. No arquivo, o desnível encontra a copa acima do degrau. O registro mostra 6/9 e 472 pisos em 62 grupos. Manter os critérios da torre. Alterar somente os ramos dos lotes em 60 graus, raios de 17 a 28, distância entre volumes de pelo menos dois blocos e mais sondas próximas. Não remover vegetação nos vãos.

Revisão da fonte instalada para o serviço de carga. Diferentemente do uso residencial rejeitado em Peixes, a base de pedra e a ausência de camas servem ao entreposto postal. DungeonsArise-1.21.1-2.1.68-release.jar, data/dungeons_arise/structure/fishing_hut/fishing_hut_main.nbt, 21 × 14 × 17. Dois ângulos, piso de carvalho Y local 2, encaixe em X0, baia e degraus X17–20, três barris, bancada, fornalha e lanterna. Carregar 1.056 células sem ar nem conector de spawner, sem loot ou entidades, diretamente do mod. Não redistribuir. As estacas descem apenas pela água. A conexão da margem procura nove cortes naturais e conserva a estrada sem cais se nenhum encaixe for possível. A ausência reprova.

Compilação conjunta passou. Patch cumulativo contra 46d2038. Conferir 9/9, WORKSHOP, continuidade das ruas, contato da prancha com a praia, escada no mar, globo e visada entre telhados. Sem aceite.

### Principal · 19/12 · f22_ynrn · seed 2235

Torre com globo já visível do mar, mas ainda sem cais coberto e quase isolada. Seis de nove acessos confirmados. A grade não alcançou arquivo, triagem ou oficina. 472 pisos em 62 grupos e seis moradores registrados. [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-1912.html#ilha_dos_correios). Mapa parcial. Ângulo e luz não coincidem com a referência. Sem aprovação. Correção posterior em lxw4qqxc.

- 19/12 · S11-1912-01B/C · ilha_dos_correios · cskslo5g · 2235 · Mar mostra torre e cais. mail_pilot recuperado e nove lotes fotografados. Mapa parcial 803/7308. Rua aponta para flores na base da torre. Poucas fachadas e luzes visíveis do cais à noite. Corrigir composição e ligação do desembarque ao serviço postal, sem nivelar. Grade pendente do salvamento. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-cskslo5g (leve/screenshots, leve/island-maps e evidence/gradle.log). Pendente. Retestar apenas o que mudar.

- 19/12 · S11-1912-01B/C · ilha_dos_correios · cskslo5g · 2235 · routes passou com sete moradores, lanes 474 pisos em 47 grupos. walk_grid confirma somente 1/9, 100 posições visitadas, saída da torre em -22001,92,-4014. Corrigir o primeiro desnível da soleira para a rua, sem raspar entorno, e verificar o restante da ligação no plano. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-cskslo5g (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.



### 19/12 · S11-1912-01B/C · Conferir o trecho entre a porta e a rua e orientar fachadas para o cais

No salvo cskslo5g em Z −4014 há piso Y91 contínuo da saída em −22001 ao andesito em −21995. O girassol em −22000 explica a interrupção inicial da grade. Busca auxiliar em memória com flores atravessáveis e pisos de folhas atingiu oito dos nove acessos, sem provar passagem em jogo. O arquivo tinha folhas nos dois lados da porta em −21991,87,−3989. O planejador agora verifica as alturas entre a porta e a borda do modelo, prolonga o piso importado quando a relva está livre e orienta os lotes laterais para o cais. Postes a cada seis blocos quando couberem. compileJava em lote passou. Pendente nova grade, interior do arquivo, visada da torre, saída do cais e iluminação. Preservar plantas.


### Histórico da entrega até 164f9f4 · preservar o escopo vigente

### 19/12 · S11-1912-01D · Conferir o cais inteiro e a ligação com a margem

Na origem WDA fishing_hut_main, os dois blocos de chegada estão em (0,2,10–11). A rotação mantém as duas tábuas alinhadas com a margem a Y64. O encaixe rejeita terreno acima da primeira célula de cada coluna e verifica o acesso à água. A busca continua por mais margens e os estados que aceitam água são ajustados abaixo de Y63. compileJava com os dez patches passou. Entrega parcial até a principal demonstrar desembarque, nove entradas, triagem e vista noturna.

- 19/12 · ilha_dos_correios · f8g6gtfz seed 2235 · F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log · 21:52:57 SMP missing postal pier. Correção na mesma conta, base integrada ccb4502 como referência para compartilhados. diagnosticar recusa do píer e procurar outro encaixe sem suprimir vegetação. Conferir escada e entrega. Só novo QA após mudança efetiva. Manter ordem e arquivos vigentes.

### 19/12 · S11-1912-01D · Dar à triagem a orientação da entrega em andamento

Conferi o baú único do modelo privado mail_sorters de 17 × 20 × 15. O papel usado nesse baú, no lote gerado, indica a próxima parada da entrega existente. As duas rotas, critérios e prêmios continuam iguais. O baú abre normalmente sem papel. compileJava conjunto passou. Pendente usar a triagem e demonstrar caminho do cais às nove portas. A triagem não abre um novo percurso.

### 19/12 · S11-1912-01D · Buscar o cais em mais margens e medir o leito do canal

Na rodada f8g6gtfz seed 2235, o log registrou nove lotes e nenhuma reserva para o cais. Conferi a base integrada ccb4502. A altura usada para ruas representa todas as colunas baixas pelo mesmo valor, de modo que agora o encaixe do cais consulta o fundo real para os blocos submersos. A busca percorre margens até 80 blocos para cada lado e margens mais externas, admite uma transição de um bloco na entrada e confere água livre à frente da escada. compileJava conjunto passou. Confirmar reserva, escadas e os nove acessos na próxima execução da principal.

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_correios · [14 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_dos_correios.jpg) · Torre legível do mar e sete aldeões, lotes íntegros. Píer ausente e casas muito dispersas. Corrigir encaixe costeiro e conferir desembarque até a triagem.

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_correios · 22h51m14, SMP missing postal pier 7030215843175224. Conferir se a revisão posterior a 8e2e18b resolve essa margem. Reteste apenas do novo cais e ligação à triagem quando houver alteração efetiva. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_correios · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_correios.jpg) · A torre aparece no mar. Falta o cais confirmado pelo log. Casas ainda dispersas e acesso à torre encoberto por flores na foto de rua. Conferir o trajeto de desembarque à triagem na revisão posterior a 8e2e18b. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).
