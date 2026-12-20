# Ilha dos Moinhos

## Escopo vigente · 19/12

- **Ilha** — Vila de moagem (vila ou destino com atividade central).
- **Peças** — cais de abeto, moinho, oficina, cultivos e casas.
- **Vistas** — pás do convés, degraus, rua e mó.
- **Prova de conclusão** — desembarcar, confirmar os nove lotes e chegar à moagem.

## Revisão do autor · bloqueia o aceite

Comparar o perfil do moinho acima dos campos escalonados com a [referência visual](https://br.pinterest.com/pin/1125968707778268/). O código anterior inclui bancada manual ainda sem prova de moagem. Substituir por modelo pronto adequado e testar farinha.

As propostas antigas abaixo servem como registro do protótipo.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_dos_moinhos` · [L696](../../MASTER_PLAN.md#L696) · [Índice das referências](../REFERENCIAS.md)

## Composição e atividade

Colher o trigal e seguir a água até o moinho. [Pesquisa de composição](https://www.artofit.org/image-gallery/848154542344208394/25-minecraft-windmill-builds-to-impress-your-friends/). Seguir a irrigação até o edifício do moinho. O modelo visual ainda não processa grãos com Create. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `campos_barn`. Fora do núcleo, procurar mill, coop, apiary em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma regions_unexplored:barley_fields, alternativa minecraft:plains. Minérios — minecraft:iron_ore, minecraft:coal_ore.
- Superfície — minecraft:cow, minecraft:chicken, naturalist:turkey, minecraft:sheep.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:spider, minecraft:glow_squid.
- Mesa de flechas com mão vazia — 6 `wheat` → 4 `bread` e 12 `wheat_seeds` → 2 `hay_block`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.


### 18/12 · oficina · placeholder town

Campos de cevada RU. [Referência visual](https://www.pinterest.com/pin/25-minecraft-windmill-builds-to-impress-your-friends-moms-got-the-stuff--846465692472165595/) para pás acima do trigo. Create LTAB 4.1.1, sob data/create_ltab/structure/. big_windmill.nbt, 28×27×19, telhado de pedra escalonado, madeira, pás claras e ala baixa. Uma única roda de britagem e nenhuma mó. CTOV village/plains/jobsite/windmill.nbt tem broca e pistão. Nenhum prova farinha. Em pillage/houses/plains_medium_house_3.nbt, 9×8×13, oficina compacta, escada de entrada a leste no conector oeste, caixas de engrenagens sob manivela e mó. Conferir se o vão aberto serve à produção e se a fachada combina a pé. plains_big_house_1.nbt separa os equipamentos verticalmente. plains/watermill.nbt requer curso de água. Ver [contagem local](file:///F:/Minecraft/PiratesWorldGen/smp-qa/millstone-count-2203.txt). Percurso proposto das pás até a colheita, escolher entre vender trigo ou moer, voltar para processar nova safra. Sem farinha comprovada.

Phantom Node sem oficina confirmada. [Mini Windmill de Abdo5](https://www.minecraft-schematics.com/schematic/24603/) pequeno, .litematic. Shulkr sem transmissão comprovada. [Windmill de AmberCreeper452](https://bloxelizer.com/schematics/windmill-3) 27×46×21, sem prova de moagem. Nenhum externo importado ou autorizado para redistribuição. Falta integrar sem a bancada manual e sem a praça antiga.


Importada grain_workshop, 340 blocos, na biblioteca privada. Conector resolvido pela escada de pedregulho original. Manivela para cima em (3,1,4), mó em (4,1,4), duas caixas de eixo Z logo abaixo. Sem ativação. Ver [registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/workshop-2204.txt). Comparar com a fábrica CTOV das planícies antes da integração.

### 18/12 · Decisão de moagem

A fábrica CTOV data/ctov/structure/village/plains/jobsite/factory.nbt tem 15 × 20 × 15, uma mó, 36 velas, 15 trilhos, estação, prensa, misturador, queimadores e bomba. Descartada para a moagem rural. A oficina grain_workshop mede 9 × 8 × 13 e oferece manivela e mó lado a lado, com caixas de engrenagens de eixo Z sob as duas. O telhado quente contrasta com a pedra da ala baixa do moinho e pede revisão de fachada no jogo. A referência dos terraços voltou na pesquisa, mas a página do Pinterest não abriu nesta retomada. Conferir a transição da oficina até as pás acima do trigo e testar farinha em sobrevivência antes do aceite. Sem ativação ou teste da praça antiga.
18/12 · Oficina importada tem manivela voltada para cima em (-1,1,-2), mó em (0,1,-2) e duas caixas de eixo Z em Y0 nesses X/Z. Não há porta de madeira no modelo, conferir a face aberta. O moinho tem rolamento para sul em (-5,18,7). Falta verificar funcionamento e farinha no jogo. SQUARE segue fora do QA.

### 18/12 · Atividade de grãos em preparação

`SmpMillHarvest` registra no servidor a colheita de trigo maduro, a interação com uma mó Create e a entrega de quatro farinhas a um compostor na ilha, com recompensa única por jogador e ilha. A receita instalada Create 6.0.10 `data/create/recipe/milling/wheat.json` transforma trigo em `create:wheat_flour`. A interação registra visita à mó, não comprova a origem da farinha nem seu funcionamento; a entrega aceita farinha obtida de outra fonte. Falta garantir um compostor acessível na fazenda, integrar traduções, compilar e verificar o percurso e funcionamento real da oficina em mundo descartável. Nenhum teste foi executado nesta etapa; SQUARE continua desativada.


### 18/12 · Conceito visual GPT Image

[Conceito de duas vistas](../../references/conceitos/ilha_dos_moinhos.png). Resumo do pedido visual e aplicação. Ilha agrícola povoada com cevada em terraços, moinho de quatro pás claras no alto, oficina à beira do riacho, celeiro, pastagens e cais de embarque. Chegada de navio ao entardecer e oficina a pé. A atividade liga trigo maduro, moagem Create e entrega da farinha. Não copiar o globo, a rua postal nem os serviços de Correios. A imagem é referência de projeto. Sem aceite ou prova de geração.

### 18/12 · Auditoria da moagem

Create 6.0.10 expõe `inputInv`, `outputInv` e velocidade na entidade da mó; `process()` consome um item e insere resultados. A atividade agora observa essas variações com o jogador próximo e exige quatro unidades produzidas e retiradas, além de uma configuração física de mó, duas caixas de engrenagens e manivela. O serviço exige compostor com pelo menos duas lavouras adjacentes e água adjacente. As contagens não identificam quem retirou os itens nem vinculam os itens entregues individualmente à saída; a operação ainda precisa de validação contra outros jogadores e automação. Interação com a mó reinicia a observação transitória. Falta confirmar a configuração física da fazenda, o funcionamento em jogo, compilação e testes de concorrência e reinício. Nenhum QA foi executado.

### 18/12 · Serviço e estações

Moinhos continua SQUARE. A composteira de grain_wheat em (5,0,2) fica entre duas lavouras e ao lado de água. As outras quatro composteiras inspecionadas não satisfazem o serviço. grain_workshop tem mó em (4,1,4), manivela a oeste e caixas sob ambas. O evento agora verifica a ilha ocupada pelo ID do atlas e libera o observador da mó ao desconectar. Falta verificar desconexão, concorrência, automação e retirada em jogo. O plano inativo SmpGrainIsland pede grain_home_1 a 3, ausentes na biblioteca de nsz881j_. Resolver as moradias antes da ativação. [Medições](file:///F:/Minecraft/PiratesWorldGen/smp-qa/mail-grain-stations-nsz881j_.txt)

### 19/12 · Implementação em revisão

As pás sinalizam a rota de produção. Escolha entre vender a colheita no compostor e operar a mó da oficina para entregar farinha. Trigal e oficina formam o primeiro grupo de busca. As casas, o pomar, o curral e a segunda lavoura seguem o relevo de cada seed. Nova safra para comércio. A entrega de farinha remunera uma vez.

Destino big_windmill do create_ltab-4.1.1.jar com cobertura alta avermelhada, panos de madeira e quatro pás claras. Moradias do mesmo JAR em data/create_ltab/structure/pillage/houses/, sem entidades e sem geração de ataques. plains_medium_house_2 para os ceifeiros com duas camas e duas alas, plains_small_house_1 para o pastor com uma cama e lanternas, plains_small_house_2 para o moleiro com torre e camas no piso superior. Entradas em X local 1. Descartada small_house_4, torre de pedra destoante. Não usar os antigos nomes grain_home_1 a 3 do protótipo inativo. [Candidatos](../../../../build/pieces.jpg). Uso privado. Conferir transmissão, alturas das entradas, acesso entre colheita e moagem e a silhueta da encosta.

### 19/12 · [Comparação com Pequeninos e Trevos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-asn2tzu1.html)

Seis moradores e nove construções conferidas. A vista da vila não terminou de renderizar. Caminho de lavoura straight_04 do Create LTAB e salem_lamp_1 de BWG com poste estreito para a encosta. Acesso a pé, continuidade das copas e luz noturna ainda abaixo da meta. Sem aprovação.

### 19/12 · [Atividade e3u0g_vn · 2235](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-e3u0g_vn/evidence/ilha_dos_moinhos-activity.txt)

Cinco entidades de bloco ativas na oficina. Mó, manivela, caixas e composteira encontradas. O solo de silte agora recebe 587 blocos de caminho e 17 postes. Faltava desobstruir a porta do moinho. Apenas pré-requisitos verificados, sem aprovação. [Comparação das sete capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-e3u0g_vn/evidence/atividades-review.jpg).

### 19/12 · [Conectividade no salvo](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ufoa3unk/evidence/new-layout-grid.txt)

Moinhos, ufoa3unk. A porta de serviço foi orientada para a saída, alterando a procura de encaixe. Moinho em (35265,95,-4435), mó em (35239,95,-4466), composteira em (35297,95,-4456). Conferidas quatro portas sem bloqueios, nove modelos e cinco moradores presentes no recorte. A grade encontrou acesso à mó e à composteira. Desnível de um bloco visível na lateral. Contagem atual de 640 blocos de caminho, 39 trechos de pavimento e 13 postes. A medição anterior de 587 e 17 é de outro encaixe. Conferir a colheita, transmissão, retirada, entrega, desconexão e concorrência. [Comparativo](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-19-12.html).

## 19/12 · [Comparação visual c34zz_iv](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-c34zz_iv.html#ilha_dos_moinhos)

Seed 2235. A oficina ficou junto do moinho e a lavoura na faixa intermediária. O moinho não aparece na chegada pelo mar. Faltam o cais, os campos contínuos, as árvores das encostas e o perfil de telhados da referência. A câmera da rua entrou em uma cobertura, por isso a foto não comprova o acesso. A grade ampliada encontrou silte junto a duas portas. O ritmo das plantações ainda não acompanha Campos de Trevo. As entradas precisam do acabamento dos Pequeninos. Aprovação pendente.

### 19/12 · Conferência da principal · seed 2235

zwpskf4l alcançou 9/9. Preservar. c34zz_iv mostra encosta nua na chegada, sem pás no horizonte. Corrigir implantação, campos, cais e vegetação. Verificar silhueta, apoios, acessos deslocados e iluminação quando mudar. [Comparativo parcial](file:///F:/Minecraft/PiratesWorldGen/smp-qa/base1912-s4g5qhs_/comparacao.jpg). Sem novo cliente ou aceite.




### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

No conceito, as pás dominam a chegada sobre o trigo. Conferi os dois ângulos do big_windmill de Create LTAB e a biblioteca privada salmoura.nbt. Volume 28 × 27 × 19, eixo (9,18,16), 69 células de vela e armação em Z17, Y11–26. Preservadas as peças e permissões da ficha. A rotação zero expõe as pás ao sul.

Aplicar tools/ilha_dos_moinhos.patch junto de SmpGrainIsland. O alvo recua 84 blocos da costa sul da seed. O traçado estima a visada até o convés a Y67 e afasta os lotes altos do eixo. Se algum dos nove lotes falhar, o plano anterior é recalculado. Faixas de trigo maduro acompanham a superfície livre entre o moinho e o mar. Mantidos a oficina, o comércio, a escolha entre venda e moagem e as plantas existentes. Sem irrigação artificial nas faixas novas, após a colheita convém replantar logo.

Conferir 9/9, acessos, sombras, silhueta através das copas e continuidade efetiva dos campos na seed 2235. A visada amostra terreno, não árvores. Cais e arborização adicional pendentes. A mudança ainda não comprova o enquadramento de referência.

f22_ynrn mostra o plano interior (35241,95,−4469), rotação 3, sem pás na chegada. O amostrador de ruas devolve 63 em todo leito baixo. A condição anterior de no máximo 61 nunca passava. Consultar OCEAN_FLOOR_WG no ponto do convés, buscar também a oeste e a leste e preservar o plano completo anterior em último caso.

Conferidos os dois ângulos de small_oak_tree e medium_oak_tree, MoogsVoyagerStructures-universal-1.21-5.2.1.jar, data/mvs/structure/1_21_0/nature. Biblioteca privada, sem redistribuição. NBT local sem entidades nem cargas em blocos, 252 e 483 células, 11 × 12 × 11 e 12 × 18 × 14. Testadas quatro rotações em memória. A seleção evita o eixo frontal, exige solo sob todas as raízes e ar em cada célula efetiva. Sem substituir a camada de terra. Para o cais descartar as pontes vermelhas de end_castle e seu terminal isolado.

### Principal · 19/12 · f22_ynrn · seed 2235

Nove de nove lotes alcançados, quatro moradores registrados, 476 pisos em dez grupos. Pás ocultas do convés, lavouras fragmentadas, encostas nuas e câmera da rua sob cobertura. [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-1912.html#ilha_dos_moinhos). Mapa parcial. Ângulo e luz não coincidem com a referência. Sem aprovação. Correção posterior em lxw4qqxc.




### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

O catálogo instalado ofereceu módulos vermelhos de end_castle e cabanas inteiras. Nos oito acervos não apareceu um cais nominal compatível. Em F:/Structure Pack, conferidos dois ângulos de fishing-hut-on-stilts.nbt e fishing-hut.nbt. A primeira tem plataforma contínua com a casa. Na segunda, o cais é uma peça separável em X5–11, Y0–5, Z18–29, com escada, três metros de passagem central, lanterna de cada lado e acesso à água. Arquivo local SHA256 512453e2b79dc8ce26b673189d2f97737e5540c82c35b85cad5bd059b58c6442. Tentativa de conferir [página homônima](https://bloxelizer.com/schematics/fishing-hut) inconclusiva. Não atribuir licença. Apenas biblioteca privada local, sem redistribuição. Conversão de iron_chain para chain e lajes da linha d'água encharcadas. Extração isolada, 111 posições de 7 × 6 × 12, sem NBT dos recipientes.

Plano independente dos nove lotes. Procura margem sul a partir da posição final do moinho, confere o patamar alto, o leito para desembarque e a ligação pelo caminho compartilhado. Sem ajuste de cota do barranco. Conferir lanterna, acesso pela água, ligação sem salto, contato lateral com o terreno e visada. Ausência do cais reprova a implantação.

- 19/12 · S11-1912-02B/C · ilha_dos_moinhos · cskslo5g · 2235 · Somente panorama anterior ao novo cais, cliente encerrado durante aproximação. Moinho vermelho bem separado no relevo mas o cultivo ainda parece fragmentado. Conferir chegada só na versão com cais, sem refazer a grade já aprovada sem alteração. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-cskslo5g (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.
