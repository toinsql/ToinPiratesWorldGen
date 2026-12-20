# Ilha dos Peixes

## Escopo vigente · 19/12

- **Ilha** — Vila de pesca (vila ou destino com atividade central).
- **Peças** — palafitas, trapiches, defumador, cozinha e cabanas.
- **Vistas** — canal, escadas, oficina e balizas à noite.
- **Prova de conclusão** — navegar entre as escadas, acessar a bancada e demonstrar a pesca.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_dos_peixes` · [L688](../../MASTER_PLAN.md#L688) · [Índice das referências](../REFERENCIAS.md)

## Composição e atividade

Pescar junto aos trapiches do povoado e obter baldes para transportar peixes. [Pesquisa de composição](https://www.planetminecraft.com/project/simple-starters-bayou-abode/). Manter espaço junto aos trapiches para embarcar e observar peixes entre os pilares. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `fishing`. Fora do núcleo, procurar fishing, kitchen, sea_hut em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:bayou, alternativa minecraft:plains. Minérios — nenhum.
- Superfície — minecraft:salmon, minecraft:cod, minecraft:tropical_fish, crittersandcompanions:otter, alexsmobs:seagull.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:glow_squid, minecraft:drowned.
- Mesa de flechas com mão vazia — 4 `salmon` → 1 `bucket` e 5 `cod` → 1 `fishing_rod`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 19/12 · Conceito de ilha povoada

[Referência de duas vistas](../../references/conceitos/ilha_dos_peixes.png). A povoação está prevista na carta. O modelo atual ainda é provisório.

> Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é povoada. Mostre apenas a vila artesanal de pescadores, trapiches e casas baixas de pesca, cozinha e cabana externas, canais de bayou, peixes regionais, gaivotas e lontras. A ilha dos Peixes em Salmoura é um delta pantanoso de ciprestes com musgos longos e raízes aéreas, ancoradouros de madeira assimétricos em braços de água comunicantes. Casas diferentes de palafita com redes, alçapões e janelas quentes. Céu dourado refletido nos canais. Sob a água cardumes distinguíveis de salmão, bacalhau, peixes tropicais entre pilares. Deixar espaço para remar, baldes, varas de pesca. Sem cidade grande. Referência visual cinematográfica Minecraft Java voxel fiel a blocos, para mod próprio. Díptico horizontal sem texto com dois painéis empilhados em tela paisagem. Acima, vista ampla de chegada pelo mar de um barco na altura do convés mostrando toda a silhueta. Abaixo, vista imersiva em primeira pessoa à altura dos olhos junto à atividade local. Mesmo cenário, rica vegetação em camadas, escala habitável, sem HUD.

### 19/12 · Implementação em revisão

Pesque no canal dos trapiches e no trecho voltado ao mar, em qualquer ordem. Só contam capturas reais de salmão, bacalhau ou peixe tropical. A primeira revela o pesqueiro restante. A segunda libera um balde para transportar peixe vivo, uma vez por jogador. A leitura de 1oox07p9, seed 2235, identificou 738 e 1036 blocos de água em Y62 nos dois trechos examinados. Falta testar o anzol. HARBOR reprovado até trocar as construções.

### 19/12 · [Atividade e3u0g_vn · 2235](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-e3u0g_vn/evidence/ilha_dos_peixes-activity.txt)

977 pontos de água exposta no canal e 2362 no lado do mar. Planta HARBOR provisória. Falta pescar nos dois sentidos. Apenas pré-requisitos verificados, sem aprovação. [Comparação das sete capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-e3u0g_vn/evidence/atividades-review.jpg).

## 19/12 · Palafitas do canal

A chegada exige um canal entre casas de madeira sobre estacas, com a linha dos telhados abaixo das copas do bayou. O jogador acompanha o cardume sob os assoalhos e escolhe entre remar até o pesqueiro externo ou seguir a pé entre armadilhas e bancadas. Comparar o agrupamento com [Fishing Village](https://www.planetminecraft.com/project/structure-of-the-week-3-fishing-village/) e manter o [conceito próprio](../../references/conceitos/ilha_dos_peixes.png) como alvo.

Triagem nos mods instalados, dois ângulos no catálogo. DungeonsArise 2.1.68, data/dungeons_arise/structure/fishing_hut/fishing_hut_main.nbt, 21 × 14 × 17. O telhado, os barris, a bancada e a lanterna combinam. Há 72 tijolos de pedra na base, sem cama, com conector de gerador de criaturas em (10,5,5). Descartada como moradia em estacas. Dungeons and Taverns 4.4.4, data/nova_structures/structure/village/birch/birch_village_fisherman.nbt, tanque de areia e alvenaria sem a fachada necessária. Fisherman's Haven 3.0507, data/fishermans_haven/structure/lighthouse.nbt, farol listrado fora do programa. Uso apenas para inspeção. Sem importações. Examinar os demais candidatos de madeira do modpack antes dos acervos. Manter HARBOR reprovado.

### 19/12 · S11-1912-01B · implantação em revisão

Trocar HARBOR por duas palafitas voltadas para um canal navegável.

Comparados os dois ângulos das prévias e os NBT. No Create LTAB 4.1.1, data/create_ltab/structure/swamp/smallmangrove_house{,2,3}.nbt, a primeira é baixa e as duas altas têm coberturas minerais pesadas e tufos. Nas vilas swamp de Dungeons and Taverns e BWG, o tanque ou o solo contínuo impede implantar sobre o canal. O pier do CTOV é só um piso. Os oito ZIP locais não apresentaram palafita de pescador compatível na busca nominal. Não ativar pacotes.

Biblioteca privada do autor, F:/Structure Pack. [Fishing Hut On Stilts, KuaDC](https://bloxelizer.com/schematics/fishing-hut-on-stilts), fishing-hut-on-stilts.nbt, 48 × 30 × 48 com cenário, 28 × 27 × 18 após excluir o mar e sedimentos. 1.675 blocos, subida por escada, defumador, duas camas e bancada de trocas. fishing-hut.nbt, 17 × 22 × 30, 1.750 blocos, trapiche com duas escadas e dormitório alto. Página de mesmo nome indisponível, autoria da segunda peça incerta. Sem licença de redistribuição confirmada. Gerar somente na instalação privada com python tools/ilha_dos_peixes.py run/config/tpirateswg/smp-structures. Os hashes estão no importador. Sem entidades, inventários ou terreno da cópia.

Aplicar tools/ilha_dos_peixes.patch. O canal usa o recuo de 40, inverte margens por seed, gira as entradas para dentro e verifica nove sondas por candidato e a propriedade dos chunks. Estacas prolongadas só nas colunas de apoio. Capturar peixe no canal e no mar aberto, em qualquer ordem, para receber o balde e voltar para transportar o peixe vivo. Agachar permite fabricar na bancada do defumador. A outra bancada conserva fabricação normal.

Leitura do arquivo privado gerado e compileJava conjunto com Correios passaram. A principal deve atualizar o teste do balcão fixo de Moinhos. Conferir em jogo as duas casas únicas, contato de cada estaca, plantas, água, circulação de barco, camas e residentes, escadas, trocas, dois pesqueiros e silhueta. A densidade de casas ainda é inferior ao conceito. Sem aceite.

- 19/12 · S11-1912-01B/C · ilha_dos_peixes · cskslo5g · 2235 · Mar mostra a palafita e a segunda estrutura fica atrás da vegetação. Em vila há água aberta entre defumador e trapiche, sem ligação legível nem iluminação da rota. Rua obstruída pela escada não serve como evidência de interior. Mapa parcial 510/9310. Tornar legível o percurso de pesca e defumação, conferir apoios e acesso. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-cskslo5g (leve/screenshots, leve/island-maps e evidence/gradle.log). Pendente. Retestar apenas o que mudar.

- 19/12 · S11-1912-01B/C · ilha_dos_peixes · cskslo5g · 2235 · routes passou com três moradores no salvo anterior a 6dcea69. Manter palafitas e conferir somente mudança de balizas e acessos, incluindo interior inédito. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-cskslo5g (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.



### 19/12 · S11-1912-01B/C · Sinalizar a passagem de barco entre as escadas

cskslo5g, seed 2235. O salvo confirma escadas nos extremos X −22227 e −22208, com musgo e salgueiro no eixo Z679. Sinalizar o lado norte a partir dos degraus usando os mesmos troncos de carvalho escuro e lanternas da palafita do autor. Em Z677 há solo para apoios em X −22225, −22219 e −22210. O do meio desvia do capim alto submerso em −22218. Buscar até duas colunas ao lado no mesmo chunk. A visada da rua recua da escada. compileJava conjunto passou. Conferir navegação real junto aos postes, luz à noite, apoios e interior desde a bancada do defumador. Musgo em −22212 pede desvio local. Vista externa não prova o interior.


### Histórico da entrega até 164f9f4 · preservar o escopo vigente

### 19/12 · S11-1912-01D · Sondar a chegada às escadas das palafitas

A escada do defumador e as duas do trapiche têm cinco posições de água até o acesso no salvo cskslo5g 2235. Conferi o defumador, bancada, fornalha, fogueiras e caldeirão nos dois NBT privados. Os dois modelos continuam distintos e voltados ao canal. Aprovar encaixe apenas se houver cinco blocos de aproximação sem fundo raso na frente do degrau. Ajustar a água dos blocos abaixo de Y63. compileJava conjunto passou. Construção parcial até provar percurso de barco, interior, pesca e vistas.

- 19/12 · ilha_dos_peixes · f8g6gtfz seed 2235 · F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log · 21:53:04 Incomplete fish channel e Incomplete route 0. Correção na mesma conta, base integrada ccb4502 como referência para compartilhados. identificar qual palafita falhou e ajustar a busca pelo canal sem cortar margens. Conferir canal, apoios e escadas. Só novo QA após mudança efetiva. Manter ordem e arquivos vigentes.

### 19/12 · S11-1912-01D · Acrescentar duas cabanas habitáveis nas margens do canal

Conceito de palafitas com habitações menores ao lado do defumador e do trapiche. Nos mods instalados comparei os dois ângulos de quatro casas T&T Swamp Boat, com cascos em vez de apoios. Nos acervos, CTOV swamp/house/small_2 (7 × 13 × 11) e med_2 (13 × 13 × 8) têm degraus, portas, camas e lanternas e se encaixam sem importar solo. Render offline em dois ângulos no arquivo F:/Minecraft/PiratesWorldGen/ilha-01-temp-20261219/peixes-ctov.png. Reaproveitados 290 e 374 blocos, com portas e camas conferidas. Extrair somente para a biblioteca privada. As duas cabanas são testadas separadamente nas laterais do canal, com escadas voltadas à água e pilares de abeto prolongados no mesmo chunk. compileJava conjunto passou. Pendente verificar as quatro peças, apoios, interiores, luz e percurso de pesca na mesma seed.

### 19/12 · S11-1912-01D · Medir a profundidade real diante das escadas

Na base integrada ccb4502, SmpRouteHeights retorna 63 para toda coluna do oceano que não tem sólido a partir de Y64. A checagem exigia até 61, por isso rejeitava as duas palafitas antes de completar a rota em f8g6gtfz. Substituir pela altura de OCEAN_FLOOR_WG. Dar preferência à escada com cinco posições de água e manter o primeiro encaixe de casco como alternativa. O mesmo fundo real serve à aproximação das cabanas. compileJava conjunto passou. Conferir as quatro peças da versão com cabanas, o canal e a atividade. O salvamento anterior mostrava cinco colunas de água na frente das escadas das duas peças principais.

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_peixes · [0 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log) · Canal incompleto às 21h53m04, zero lotes. Conferir profundidade das escadas, ambas as palafitas e passagem por barco após correção.

### 19/12 · S11-1912-01D · Preparar a integração das cabanas no cliente revisado

O delta da base ccb4502 atualiza os dois lotes de cabana e o carregamento de sua biblioteca privada junto às palafitas originais. Passou em git apply --check contra os três arquivos da base integrada. Usar com as classes e fontes de a29304b e 780c521. Nenhuma mudança adicional de jogo além dessas entregas.

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_peixes · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_peixes.jpg) · Quatro peças sobre a água, 10 fotos. O defumador aparece da água. A rua está sob folhas, o trapiche fica atrás de uma árvore e as palafitas têm pouca luz. Ajustar rota de barco e aproximação das escadas mantendo o mangue. Conferir apoios, interior e acesso com a mudança. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_peixes · Em routes-lib-ilha_dos_peixes.log, os quatro modelos passaram na conferência no salvo. Preservar os blocos e corrigir só o acesso e leitura da chegada. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).
