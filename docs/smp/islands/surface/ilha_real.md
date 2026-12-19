# Ilha Real · arquivo do protótipo

Retirada das cartas novas em 18/12. [Comparação das três seeds](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/ilha-real.html). A antiga corte é agora a [Dominada](ilha_real_dominada.md). Ver também [Larimar](ilha_real_larimar.md) e [Heliotrópio](ilha_real_heliotropio.md). Os testes de aldeões abaixo são históricos.

## Povoação do castelo · 18/12 · em validação

O autor reprovou novamente a vila genérica. O destino Trek permanece obrigatório. Na captura cu67au1l, o piso de pedra sustenta uma torre alta com vigas salientes, telhado escuro, vãos estreitos e acesso por arco. O corpo baixo mantém telhados inclinados. As casas devem acompanhar as proporções humanas, empenas, base mineral, abeto, portas utilizáveis e luz de lanternas, preservando a leitura da torre por cima da vila.

A versão nova descarta SQUARE, a fonte, as fileiras e o caminho artificial com bandeiras. Comparei CTOV mountain, mountain_alpine e taiga_fortified com Trek snowy e taiga em dois ângulos. As famílias CTOV repetiam volumes e os abrigos de neve ficavam baixos demais. As vistas ficam em F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/real-qa. Os caminhos abaixo são relativos a data/trek/structure/village/taiga/ do arquivo bloqueado em tools/smp_island_packs.lock.json. Sem autorização de redistribuição presumida.

- town_centers/taiga_market_1.nbt usa bancas de madeira separadas, lanternas e toldos coloridos. O balcão diante do baú da banca norte atende a troca de papel e pão. As sete vias em streets/ são straight_01 a straight_04, corner_01, crossroad_02 e square_01. Esta última é uma ramificação curta de terra com três acessos.
- Em houses/taiga_*.nbt, a cartographer_1 atende os navegadores ao lado da big_house_1, casa de maior porte com quatro camas e telhado cruzado na aproximação ao castelo. A toolsmith_1 acompanha a via do oeste com ala lateral e duas camas. A armorer_1 usa chaminés duplas. A mason_1 fecha o ramo com uma oficina de pedra. A small_house_2 recebe o morador junto à curva. A medium_house_1 tem andar superior acessível pela fachada.
- A leste, a pequena small_house_4 contrasta em tamanho com a torre octogonal fletcher_1, que usa quatro bancadas de flechas. A medium_house_2 tem entrada dupla. A library_1, comprida, acompanha a curva. A tannery_1 traz uma área de trabalho externa junto à casa. Fora do núcleo, shepherd_1 substitui o alojamento de telhado oriental. Conferir as fachadas e as plantas em jogo. Sem aceite automático.
- O controle técnico cu67au1l, anterior à troca de vila, passou com 611 posições de embarcações. 6e__x260 registrou um broto na cabine da escolta. Revalidar o ajuste de vegetação. Ainda faltam população, guardas, circulação, interação e visita livre.

Os itens abaixo registram as versões anteriores.


## Revisão de 18/12 · chegada reprovada

### Comparação dos quartos na biblioteca do autor

Em memória, conferi a contagem dos registros de posição e estado contra o cabeçalho de cada NBT. Tratei as lacunas como ar para a triagem de pisos junto às camas com smp_rooms.rooms. O método agrupa espaços ligados na mesma altura e desconta giros e reflexões. Não mede fachadas ou casas independentes.

| Arquivo em F:/Structure Pack | Ambientes / plantas | Decisão |
|---|---|---|
| ravenhold.nbt | 19 / 17 | [Ravenhold de senaro](https://www.shulkr.com/es/schematics/xdvjvtFgnT6c/ravenhold) corresponde em nome e dimensões. A fortaleza acompanha o desnível, mas repete os pares em Y47 e Y63. Contém 34 blocos de ferro e 22 de ouro. Descartada como povoação completa. |
| ocean-mega-base.nbt | 4 / 1 | Quatro quadrantes idênticos e 96 blocos de ouro. Descartada. |
| glimmer-grove.nbt | 6 / 6 | A vila acompanha o cais em vez de cercar uma praça. Há 832 blocos de minério e cinco de comando. O volume claro junto à água precisa ser avaliado por dentro. Origem e autorização pendentes. Não usar como reino sem confirmar castelo, embarcações e escala. |

Nenhuma dessas peças foi ativada. A paleta do último arquivo também motivou o teste do filtro das três variantes de comando. As duas coleções HousePackassets.schem e house_pack.schem trazem peças lado a lado para escolha individual, não povoações prontas.

Reabri 1701, a referência do Reino e as seis cenas de 1zze0bwq. A água está visível. O morro ocupa a linha de visão e oculta o castelo. Na vista noturna as chamas estão na chaminé. Usar [Sunfalls Rampart, Varuna](https://www.planetminecraft.com/project/sunfalls-rampart-download-medieval-lobby-amp-minigame-map-varuna-studios/) para comparar porto baixo, muralha intermediária e castelo acima da vegetação. Buscar uma encosta que revele os três níveis do convés, sem rebaixar toda a costa.

Revistos os dois ângulos de irons_spellbooks/citadel (volume fechado), Nordic Structures largevikingvillage1 e thegiantfort8 (paliçadas e pátios baixos). Nenhum resolve o conjunto da foto. Nos 323 arquivos locais, [Castle-bloxelizer.nbt de GraniteRiver434](https://bloxelizer.com/es/schematics/castillo-2) coincide em dimensões 72 × 37 × 60, 2.929 pedras, 2.305 tijolos de pedra e 1.445 escadas desse material. Há 46 portas em duas metades, três bancadas e uma cama. Verificar os cômodos antes de propor uso residencial. O telhado de carvalho escuro e as torres de pedra servem de referência para as casas. O arquivo citadel.nbt tem boa implantação em desnível, mas DataVersion 5005 e 18 baús de cobre oxidado, incompatíveis com este cliente. Descartar a base plana hc4-starterbase-fortified-island-base-with-tudor-manor-and-f.nbt. Sem permissão confirmada de redistribuição, sem importações. Falta comparar conjuntos gratuitos segundo ESTRUTURAS.md e medir os acessos ao mar.

## Resultado de 1zze0bwq

Na busca gratuita de 18/12, o [Castillo medieval do Phantom Node](https://market.phantom-node.com/post/castillo-mediev-pqd7tqil) está em mcstructure. [Aysgarth, de emree](https://www.minecraft-schematics.com/schematic/3082/) anuncia 341 × 305 × 75, portos, mercado e casas variadas. O download pediu autenticação. [30808 de chishiya no Shulkr](https://www.shulkr.com/en/schematics/TlRcnYdiEJLD/30808) tem torres redondas e telhados vermelhos sobre a água, mas a publicação indica 1.21.4. No Bloxelizer, privilegiar a cópia local já identificada. Nenhum destes conjuntos recebeu aceite. Próxima comparação em 3D deve incluir interiores e moradias da mesma linguagem, além do perfil elevado do castelo.

Na seed 2235 a vista de mar voltou a mostrar água e o morro da costa. A chegada ainda oculta a vila. A torre de pedra e madeira não dá unidade às fileiras de casas em torno da fonte. Reprovada. Comparar as seis fotos com o destino antes de trocar a povoação.

## Revisão do autor · bloqueia o aceite

SQUARE repetida. Em b3k71gdv a câmera registrou a parede de pedra, sem leitura do porto. Comparar com [Free Estate](https://www.minecraft.net/en-us/marketplace/pdp/glowfischdesigns/free-estate/3fd91fe3-6b92-4dae-b114-9e2440395e18) somente como referência da escala do castelo. Exigir vista marítima com água e perfil da costa.

As propostas antigas abaixo servem como registro do protótipo.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil histórico `ilha_real` · [Antiga corte no plano vigente](../../MASTER_PLAN.md#L672) · [Índice das referências](../REFERENCIAS.md)

[1701](../../references/notebook/20261216_181701.jpg) Castelo do rei, tesouros, casas, embarcações e população, sem minérios.

## Composição e atividade

Subir ao castelo entre casas e procurar o tesouro atrás da muralha. [Pesquisa de composição](https://builtbybit.com/resources/spawn-royal-castle-1100x1100.32761/). Manter a torre acima das casas. A ficha de permissões continua sem fauna. Guardas dependem da etapa de NPCs. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `keep`. Fora do núcleo, procurar lodge, archery, apiary em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:forested_field, alternativa minecraft:plains. Minérios — nenhum.
- Superfície — nenhum nascimento local.
- Subsolo — biomesoplenty:forested_field com nenhum nascimento local.
- Mesa de flechas com mão vazia — 16 `bread` → 4 `golden_carrot` e 16 `paper` → 1 `compass`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### Nova triagem de porto e castelo · 18/12

Reabri 1701, Reino Central, os seis ângulos de 1zze0bwq e o catálogo (12 no último lote, 323 na pasta, nenhuma alteração). A chegada mostra um paredão sob a mata. Não aprovar a vista antes de enxergar a embarcação junto ao porto e o castelo acima do casario. A página de [Seaside Medieval Fortress](https://www.planetminecraft.com/project/seaside-medieval-fortress/) abriu, mas a imagem original falhou, sem comparação visual conclusiva.

O [castelo do Phantom Node](https://market.phantom-node.com/post/medieval-castle-nfc31vca) não tem interior. [Large Medieval Castle Town, Klutzyfingers](https://www.minecraft-schematics.com/schematic/1217/) permite uso em servidores na descrição. Anuncia fortaleza, três tipos de habitação, bancas e estufas. O download direcionou para login. Confirmar diversidade das casas e porto antes de qualquer importação. Sem licença de redistribuição confirmada. No Shulkr reapareceu 30808, já registrado. [Medieval Castle do Bloxelizer](https://bloxelizer.com/schematics/medieval-castle) é um castelo em Litematic. Não comprova um reino com frota. Nenhuma substituição nesta triagem.

### Implantação costeira · teste técnico de 18/12

A identidade pede casas habitadas, castelo, embarcações, guardas e tesouro. A povoação atual permanece provisória. O ensaio separa o problema de visibilidade da seleção de um conjunto completo. A margem de 70 blocos está em salmoura.json. A seleção avalia 17 posições no arco sul da ilha, confrontando as duas alas com o contorno e procurando mar aberto. Casas, terreno, ruas, destino e balcão usam a mesma origem. A seed 2235 em n3654ies deslocou a origem do centro 13261 4471 para 13646 5370. A torre aparece acima dos telhados na foto do mar. A encosta em degraus regulares e os quatro apiários reprovam a rodada. Testar a transição com ruído e as clareiras individuais.

A comparação de 12 prévias em dois ângulos incluiu os dois 29753.schem (mesmo templo), Castle-bloxelizer.nbt e três candidatas verificadas em memória. citadel.nbt tem 170 minérios de ferro, 322 de carvão e baús de cobre oxidado. arunika-enchanted-floating-castle.nbt não contém camas. red-castle.nbt tem 16 ambientes de descanso, mas apenas cinco plantas, além de minérios e DataVersion 5005. Sem importação ou licença de distribuição presumida. Nenhum mundo de F:/Structure Pack foi carregado.

### Campo de arco e chegada · 18/12

[QA dos quatro modelos](../../qa/reports/QA_ESTRUTURAS.md#ilha-real--clareiras-e-saque--1812). Em s6yhsoce, seed 2235, a torre do arco voltou após proteger o solo da escavação. As vistas dos postos têm floresta carregada ao fundo. Na chegada, vê-se a torre de pedra acima das casas. A rua continua genérica, e a praça com fonte, o alojamento isolado e o pequeno apiário ainda não dão unidade ao reino. A comparação de silhueta e das fachadas reprova a povoação provisória.

O castelo possui 17 baús e dois barris com tabelas próprias. A despensa oferece provisões e papel que pode ser usado no balcão da bússola. A torre oferece papel e um colecionável. Verificar no jogo se o visitante encontra as escadas, consegue abrir os recipientes atrás das portas e completar a troca. O acesso calculado em 48 passos termina na praia, sem medição de duração ou recompensa em sobrevivência.

### Frota do reino · 18/12 · em prova

Comparei em dois ângulos as peças do catálogo local 95, 6898, 6963 e 7045–7050. O barco de Aquamirae tem silhueta pirata, o de Seadwellers traz um trecho de terreno, e o galeão do Supplementaries tem grande volume de velas listradas que compete com o castelo. Em Towns and Towers, o navio principal inclui bloco de ouro bruto e cobre. As duas escoltas são semelhantes. Escolhi só a primeira, com velame branco, lanternas, mesa de cartografia e camas. O barco de apoio menor tem dois barris, casco curto e convés aberto. As velas claras se destacam das coníferas, com madeira escura nos dois cascos. Comparar a chegada pelo canal livre entre os dois e a altura da torre. Conferir embarque a partir da água.

Origem local em run/mods/t_and_t-fabric-neoforge-1.13.11.jar, pasta data/kaisyn/structure/ships/village_ocean/pieces/. Arquivos escort/escort_1.nbt e small_ship/small_ship_3.nbt. Hashes descomprimidos em tools/smp_salmoura.py. Uso na biblioteca privada, sem permissão de redistribuição presumida. Resolvida a quilha pelo estado final do conector do autor. Sem entidades, saques, spawns globais ou dados de inventário originais. A seleção em salmoura.json pede profundidade de cinco e três blocos e afastamentos de 44 e 29 além da margem de costa. As posições efetivas variam com a seed e o fundo marinho.

## Retomada de 18/12 · 6vxpd_04

O mercado com toldos, as empenas de pedra, os caibros escuros e a torre aparecem juntos na vila. A rua enquadra a base da torre. Na foto da casa grande o beiral fica cortado. A vista do fundeio mostra as velas, mas a mata esconde a torre. O piso gramado ao redor dos lotes forma uma clareira muito lisa. Testar a recuperação de papoulas, dentes-de-leão e grama baixa do forested_field, com proteção dos telhados, ruas e acesso pelo sul. Conferir a leitura da encosta contra a referência [Harvestville](https://www.planetminecraft.com/project/castle-starter-base-survival/), em especial o contraste da fortificação com a vegetação na chegada. Não importar a construção.

Sem mudanças entre os 323 itens de F:/Structure Pack. Revi as 12 prévias recentes e a série casa-medieval. [Castle-bloxelizer.nbt](https://bloxelizer.com/es/schematics/castillo-2) duplicaria a função do destino. Botanical_Village_Square-bloxelizer.nbt criaria uma segunda praça isolada, e Medieval_Build_PACK-bloxelizer.nbt traz torres que competem com a silhueta principal. Sem importação ou licença de redistribuição presumida. O navegador recusou file://. Inspeção pelos índices locais e imagens de dois ângulos.

### Moradores e segurança

Amostrei espaço de dois blocos sobre pisos das casas em 6vxpd_04. Testar oito aldeões junto à cartografia, casa grande, ferraria de ferramentas, flecheiro, biblioteca, curtume, armaria e pedreiro. O ofício depende da bancada assumida em jogo. Não confirmei a circulação do sobrado medium_house_1. Dois golems de ferro como guardas experimentais na via da fortificação e junto ao mercado. Verificar as trocas e o comportamento com o jogador. Na -117 de iu_t7306 a torre aparece no fundeio, mas a oficina do pedreiro foi destruída por lava. Reprovação mantida até nova prova.

### Percursos a validar em sobrevivência

- Do convés, seguir as velas e procurar a torre entre as copas. Desembarcar, localizar as bancas coloridas e decidir se vale trocar provisões ou guardar o pão. A compra automática confirmou quatro cenouras douradas, sem medir o custo de chegar com pão numa partida normal.
- Da banca, seguir o eixo da rua até a torre. Procurar a despensa, escolher entre vasculhar a torre e voltar ao mercado com papel. A troca por bússola está comprovada com insumos de teste. O saque efetivo e o ciclo completo continuam pendentes.
- A partir dos ofícios, comparar os serviços oferecidos com os destinos externos. Conferir se é possível descobrir o pastor, o apiário e o campo de arco sem recorrer às coordenadas. Medir o que o jogador encontra, escolhe e ganha nesses desvios. Linhas de tiro livres e fotos dos postos não demonstram essa experiência.

Persistem clareiras amplas nas laterais da vila. Revisar as transições para o bosque sem perder acessos ou permitir lagos na vila. A praça comum foi removida da Real. Os outros casos de planta compartilhada estão em [Repaginações](../REPAGINACOES.md). Não contar os doze edifícios como doze atividades. Ainda falta a comparação de diversidade com uma repetível de escala semelhante.
