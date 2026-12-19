# Ilha dos Correios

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
