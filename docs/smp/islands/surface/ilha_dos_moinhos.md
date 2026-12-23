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

- 19/12 · ilha_dos_moinhos · f8g6gtfz · seed 2235 · Nove lotes conferidos nos blocos salvos por smp_verify_routes, seis aldeões. Preservar. No mar as pás aparecem mas o moinho fica isolado numa encosta quase vazia. A vila mostra telhados verdes muito separados, poucos cultivos entre as casas e o cais não aparece na chegada. Rua enquadrada contra a parede. Comparar evidence/comparacoes/ilha_dos_moinhos.jpg. Concentrar a composição junto à água e ligar cultivos e núcleo pelo relevo. Verificar embarque, trecho até a moagem e a presença do cais antes de mudar o traçado. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log e leve/screenshots/*-ilha_dos_moinhos-*.png. Retestar só o que mudar.

### 19/12 · Ordem D · Continuidade da colheita

A faixa de trigo acrescentada no solo livre recebe agora fontes cobertas em cada grupo contíguo por cota dentro do chunk. Cada célula cultivada fica a até quatro blocos da fonte em cada eixo, em piso no mesmo nível. O solver usa somente as posições livres que já passavam no filtro de trigo e mantém em estado natural os grupos pequenos. A oficina, nove lotes e cais permanecem. Compilado no F:. Conferir replantio e extensão visual dos campos no próximo lote.

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_moinhos · [14 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_dos_moinhos.jpg) · Nove lotes íntegros e seis aldeões. Pás visíveis, mas vila e plantações muito dispersas e cais sem leitura. Preservar os acessos comprovados, aproximar cultivos e moradias da chegada. Conferir cais até moagem.

### 19/12 · f8g6gtfz, 2235 · observação durante QA da principal

A captura mar mostra as pás ao sul na cota 94 e o cais na margem à vista do convés. O log registra os nove lotes com moinho em (35038,94,-3990), rotação 0. Panorama mostra cultivo em faixas, casas separadas e carvalhos no relevo. A encosta frontal esquerda ainda está nua em comparação com a referência. Foi ampliada a procura de encaixes dos carvalhos MVS nas laterais da chegada, fora do eixo das pás e dos campos principais. Cada tentativa continua exigindo solo sob as raízes e ar em todas as posições efetivas. Aguardar prova da alteração e da irrigação.

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_moinhos · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_moinhos.jpg) · As pás aparecem do barco. O pomar fica junto de um corte de terreno e os cultivos pequenos ficam dispersos das casas. A vila ainda não acompanha o moinho em direção ao cais. Ajustar o encaixe da colheita e do pomar. Conferir a ligação do cais à moagem com a mudança. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### 20/12 · Correção de implantação, encaixe do pomar, campos contínuos e encostas (moinhos) · aguardando integração e QA

**Leituras e conferências visuais concluídas:** `AGENTS.md`, `PROGRESS.md` (últimas entradas), `docs/smp/PROMPT_RETOMADA.md`, `docs/smp/coordenacao/PROMPT_TRABALHADOR.md`, `docs/smp/coordenacao/README.md`, `docs/smp/coordenacao/caixas/ilha-02.md`, `.agents/skills/pirates-islands/SKILL.md` e `references/{decisoes,tema,revisao,lotes}.md`, `docs/smp/README.md`, `MASTER_PLAN.md` (§§6, 9.1, 11, 19, 20), `DECISIONS.md`, `ETAPAS.md`, `NEXT_AGENT_PROMPT.md`, `REFERENCES.md`, `MOD_INVENTORY.md`, `PEDIDO.md`, `ESTRUTURAS.md`, `REPAGINACOES.md`, `QA_MONTANHAS.md` e as seis imagens `montanhas/01.png`–`06.png`, `DOMINADA_REPROVADA.png`, `conceitos/ilha_dos_moinhos.png`, além das capturas e logs de `ofn5fnog` (`mar`, `panorama`, `vila`, `destino`, `noite`, `rua`, `posto-grain_orchard`, `posto-grain_wheat`, `posto-grain_harvest`, `posto-grain_pen`, `posto-grain_workshop`). Consulta somente leitura a `run/config/tpirateswg/smp-structures/salmoura.nbt`, `tools/smp_island_packs.lock.json`, `F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/catalogo.json` e `F:/Structure Pack` (sem rodar `smp_structure_pack.py`/`smp_structure_views.py`). Nota: `python tools/smp_island.py ilha_dos_moinhos` interrompeu antes de concluir devido a divergência alheia na linha 654 de `MASTER_PLAN.md` (`Reino Central`).

**Diagnóstico de `ofn5fnog` (seed 2235):**
1. **`grain_orchard` em corte abrupto:** colocado em `(35078,79,-4013)`, 15 blocos abaixo do moinho (`y=94`), pois `SmpRoutes.solve()` verificava apenas `maxSlope=1` no interior 3×3 do lote e penalizava `|hi - mill.y()| * 2`.
2. **Cultivos dispersos e casas atrás do moinho:** a busca aleatória em 360° (`innerRadius=24..51`) deixou `grain_miller` (`z=-4020`), `grain_reapers` (`z=-4024`), `grain_shepherd` e `grain_pen` (`z=-4034`) atrás da crista do moinho, afastando `grain_wheat` e `grain_harvest` e expondo apenas uma rampa nua na chegada (`mar.png`).
3. **Irrigação fragmentada e visível:** `sow()` agrupava por sub-chunk `8×8` e `y` individual usando `OAK_SLAB` inferior encharcado, espalhando quadrados azuis por toda a encosta (`panorama.png`/`vila.png`).
4. **Encosta frontal esquerda sem carvalhos e iluminação noturna espaçada:** o corredor livre frontal `|dx|<48` e `interior<24` deixavam a margem esquerda nua em `mar.png`; `lampSpacing=14` escurecia as faixas baixas e a descida para o cais em `noite.png`.
5. **Transição cais → caminho:** `landing` aceitava `68` contra o topo do cais em `66` (salto de 2 blocos) e limitava a busca a 3 tentativas.

**Alterações aplicadas (preservando entorno natural — zero nivelamento ou raspagem de terreno):**
- `src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpGrainIsland.java`:
  - `lotOffset(island, name)`: disposição em crescente descendente rumo ao cais em ambos os flancos, espelhável por seed (`island.salt() & 1L`) e validada em Python sem sobreposições ou bloqueio da visada das pás em ambas as orientações e nas 4 rotações (`grain_miller` `±27,4`, `grain_workshop` `±26,23`, `grain_wheat` `±24,42`, `grain_shepherd` `±45,18`, `grain_pen` `±42,41`, `grain_reapers` `∓27,4`, `grain_harvest` `∓26,25`, `grain_orchard` `∓24,44`).
  - `hasCliff(...)` e `terracePenalty(...)`: verifica anel de terreno ao redor (`pad` 4 e 8) para evitar paredões e barrancos (limite estrito `<=3` para `grain_orchard`/`grain_harvest` e `<=4` nos demais nas 200 primeiras tentativas, relaxado só como fallback tardio até 420 tentativas para preservar 9/9) e conduz a descida suave do moinho até a cota do cais (`>=66`).
  - `sow(...)`: amplia organicamente os trigais rumo ao cais (`dz=8..74`, `|dx|<=56`, `interior>=14`), ignora beiradas de estrada (`DIRT_PATH`/`POLISHED_ANDESITE` dentro do chunk) e tetos finos de caverna (`y-1` sólido), e substitui os `OAK_SLAB` inferiores por `SPRUCE_SLAB` de metade superior (`SlabType.TOP`) encharcados em guloso por chunk hidratando `y` e `y-1` sem poças azuis visíveis.
  - `grove(...)`: estreita a faixa livre frontal apenas para o corredor real das pás (`dz>-12 && dz<62 && |dx+5|<26`, `interior>=14`), preenchendo as encostas costeiras laterais com carvalhos MVS apoiados em solo nativo e ar livre.
  - `quay(...)`: prioriza transição de 1 bloco (`landing` 65–67 na primeira passada, 68 só em fallback), amplia tentativas de ligação para 6 e verifica calado livre em `z+11` e `z+13`.
- `tools/swarm_ilha_dos_moinhos.patch` (validado com `git apply --check`): integra `lotOffset`, `hasCliff`, `terracePenalty` e `attempts=420` em `SmpRoutes.java` (mantendo todo o restante e fallbacks intactos) e reduz `lampSpacing` de `14` para `10` em `salmoura.json` para iluminação noturna contínua do cais à crista.
- `SmpMillHarvest.java`, `grain_profile.json` e `tools/smp_grain.py` preservados sem alterações desnecessárias (sintaxe/delimitadores/assinaturas conferidos).

**Verificação no QA (após integração e compilação pela principal):**
- `--mudanca "ilha_dos_moinhos=vila escalonada descendo pelos flancos rumo ao cais, filtro de paredao no pomar e lotes, trigo continuo com lajes de abeto superiores ocultas e carvalhos nas encostas frontais, lampSpacing 10 e cais com degrau suave"`
- Conferir na seed 2235: (1) 9/9 lotes e 6 aldeões preservados; (2) `grain_orchard` e `grain_harvest` fora de cortes/cavernas; (3) `grain_wheat` e `grain_harvest` agrupados junto às casas e à oficina descendo rumo ao cais; (4) `mar.png` com pás visíveis, cais ligado ao caminho e encosta esquerda arborizada; (5) ausência de quadrados azuis nos trigais em `panorama.png`/`vila.png`; (6) `noite.png` iluminando a subida do cais até o moinho.

### 20/12 · Rodada 2 após `wd0vgmju` (seed 2235) · aguardando integração e QA

**Resultado de `wd0vgmju` (`ilha_dos_moinhos-routes.txt` + `comparacoes/ilha_dos_moinhos.jpg`):**
- **Avanços confirmados:** 9/9 lotes íntegros (0 erros), 5 aldeões registrados, `grain_harvest` e `grain_orchard` fora dos cortes de `ofn5fnog`, trigais dourados contínuos **sem poças azuis** graças às lajes de abeto superiores encharcadas, cais de abeto + pás brancas visíveis em `mar.png`.
- **Causa-raiz remanescente identificada em `gradle.log`:** `grain_workshop` (`z=-4011`), `grain_miller` (`z=-4022`), `grain_reapers` (`z=-3999`), `grain_harvest` (`z=-4017`), `grain_orchard` (`z=-4039`) e `grain_shepherd` (`z=-4020`) continuaram **atrás** do moinho (`z=-3990`) e `grain_pen` saltou para `(35130,110,-3973)` porque a encosta sul (`y=94→62`) tem inclinação suave ~1:2 (`hi-lo = 2..4`), que era integralmente rejeitada por `maxSlope = 1` em `SmpRoutes.java` e pelo filtro `ringMax > 3` em `hasCliff()`. Com `grain_orchard` atrás de `grain_miller`, a câmera `posto-grain_orchard.png` entrou no telhado verde-cobre vizinho.

**Correções aplicadas nesta rodada (preservando entorno natural):**
- `SmpGrainIsland.java`:
  - `lotOffset(...)`: cascata mais pronunciada pelos dois flancos rumo ao cais (`grain_miller` `±26,6`, `grain_workshop` `±26,26`, `grain_wheat` `±23,47`, `grain_shepherd` `±46,26`, `grain_pen` `±44,46`, `grain_reapers` `∓27,8`, `grain_harvest` `∓27,30`, `grain_orchard` `∓26,52`), validada com 0 sobreposições e 0 bloqueios de visada nas 2 orientações e 4 rotações; `grain_orchard` fica 22 blocos ao sul de `grain_harvest` e longe das casas de telhado verde.
  - `hasCliff(...)` e `terracePenalty(...)`: toleram encosta costeira natural 1:2 enquanto bloqueiam paredões/barrancos reais (`wallLimit` 6/7 em `pad=4`, 9/10 em `pad=8`, `dropLimit` 6/7); penalidade forte (`16.0/bloco`) para `dz < -6` puxa a vila inteira para o lado do mar.
  - `support(site, chunk)`: preenchimento vertical pontual **exclusivamente** sob colunas ocupadas `y==0` de cada lote (`COBBLESTONE` ou `DIRT` sob solo, máx. 6 blocos até encontrar sólido), eliminando cantos flutuantes sem tocar no terreno ou vegetação ao redor.
  - `grove(...)`: corredor frontal estreitado apenas para pás/escada do cais (`|dx+5|<16`), `interior>=12`, até 2 carvalhos MVS por chunk nas encostas costeiras laterais (`dz>=16`, `threshold=.02`), preenchendo o flanco esquerdo nu em `mar.png`.
  - `sow(...)`: adiciona `Blocks.LANTERN` sobre cada laje superior encharcada de abeto (em ar) para aquecer visualmente os trigais descendo até o cais em `noite.png`.
- `tools/swarm_ilha_dos_moinhos.patch` (contra o estado atual em disco, já com rodada 1; `git apply --check` exit=0 + dry-run Python/JSON OK):
  - `SmpRoutes.java`: `maxSlope=4` e `site.y()=hi` para `coastalMill && index>0`, e chamada a `SmpGrainIsland.support(site,chunk)` após `site.draw(chunk)`.
  - `salmoura.json`: `lampSpacing` de `10` para `7` (seguro acima do mínimo `6`).

**`--mudanca`:** `"ilha_dos_moinhos=encosta frontal habilitada com maxSlope 4 e sapata pontual sob y0, vila em cascata ate o cais com pomar afastado, carvalhos no flanco esquerdo, lanternas nas lajes dos trigais e lampSpacing 7"`

<!-- motivo -->
## Motivo de existir · 22/12/2026

O vento mói o ano todo. Farinha aqui vale mais que ouro em mar aberto.

- Desafio: Coletar minecraft:wheat 24. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `create:goggles`.
- Minérios: minecraft:coal_ore.
- Moradores na superfície: minecraft:cow, minecraft:sheep, naturalist:turkey, naturalist:mole.
<!-- /motivo -->
