# Ilha dos Pequeninos

**CONCLUÍDA · confirmação expressa do autor em 19/12/2026.** Preservar a implementação e as provas. Fora da distribuição, de novos testes e da contagem de ilhas novas. As pendências anteriores estão arquivadas.

## Escopo concluído · 19/12

- **Ilha** — Vila de encosta em escala reduzida.
- **Peças** — moradias, portas baixas, pomar, cozinha e grandes copas.
- **Vistas** — chegada, casas na encosta, trilha e interior.
- **Prova de conclusão** — percorrer a ligação do pomar à cozinha e confirmar escala e apoio das árvores.

## Histórico da cozinha · 18/12

A bancada fica imediatamente a oeste do defumador. Aproximar pelo norte. Dois espaços de piso e altura livre passaram nas três [amostras](../../qa/reports/QA_ESTRUTURAS.md). Em avwrpoml (2235) o cliente comprou bolo e ensopado, abriu a fabricação agachado e conservou os dois produtos após salvar. Comparar [The Shire — A Hobbit Village](https://www.planetminecraft.com/project/the-hobbit-849972/) com a foto 1732 pela integração entre fachada baixa e encosta. A escala das copas segue em revisão.

## Portas da encosta · 18/12 · em teste

As seis passagens foram verificadas em pysn0xzs, dd5z87h0 e 6wptwhrg, seeds 0, 2235 e −117. A análise de quartos preservou oito plantas. O acesso à bancada usa a mão vazia para obter ensopado com 12 trigos ou bolo com seis maçãs. Agachar mantém a fabricação normal. Compras confirmadas em sobrevivência com insumos fornecidos pelo teste. Nas duas rodadas com rastreio houve um esqueleto indevido em cada uma. Ver o [relatório de estruturas](../../qa/reports/QA_ESTRUTURAS.md).

Nas vistas de 5c87g4rm e 5_ntv6m_ as encostas acompanham o vale, mas os dois carvalhos ainda pouco se destacam da crista na chegada. Comparar com a foto 1732 e [The Shire](https://www.planetminecraft.com/project/the-shire-the-lord-of-the-rings-amp-the-hobbit-inspired-build/). A imagem direta desta referência pediu verificação e a comparação fica pendente. Nos 323 itens do autor, mega-cherry-tree.nbt tem raízes expostas de 121 × 114 e manepear-s-tree-from-unstable-smp.nbt traz terreno próprio. Ambos exigiriam comprovar que não cobrem as fachadas nem o acesso à cozinha. Sem importação ou licença presumida.

As nove portas inferiores incluem três junto a armários e seis externas em cinco alturas. Na cópia privada retirei cinco lajes sob vigas e dois baús vazios que impediam cruzar normalmente a casa superior. As portas superiores dividem uma soleira. Verificar a passagem da trilha à cozinha, subir ao patamar Y98 e sair pelas duas portas. Contar blocos de portas não detectava esses obstáculos. Abertura, circulação entre cômodos, atividades e visita em sobrevivência continuam pendentes.

## Conferência no mundo e novas fontes · 18/12

No [catálogo de casas do Bloxelizer](https://bloxelizer.com/schematics/collection/houses), consultei o tema hobbit, vila na encosta e Shire. Não identifiquei um conjunto melhor documentado que o de Shadow95 para essa escala. Entre as prévias de `F:\Structure Pack`, uma casa pequena de carvalho (cool-little-oak-house.nbt) ainda tem telhado independente e não integra o teto à colina. Mantive o original de Shadow95.

O teste m7pt341p passou os onze GameTests. Nos clientes ztcxskhf (0) e ejxd30vs (−117) saíram 17 vistas por seed e 176/176 e 187/187 chunks FULL. O verificador encontrou 216 blocos de portas, camas, iluminação e serviços e os troncos inteiros dos dois carvalhos distintos em cada seed. A execução q5wbf1lj (2235) antecede as árvores. Não confundir oito plantas de quartos com oito casas aprovadas. Ainda verificar transição nas quatro bordas, altura aparente das árvores na foto 1732, acessos individuais e visita cronometrada.

## Encosta de Shadow95 · 18/12/2026 · em teste

A anotação 65 e a foto 1732 pedem uma colina habitada. A foto da vila plana continua reprovada. O mod Lios também foi reprovado em 1zze0bwq. Visto de fora parecia um rochedo isolado. Seis dos sete quartos repetiam a disposição de camas e piso mesmo após descontar rotação e reflexão. O teste de identificação deve distinguir moradias também pelo interior.

Procurei nos mods e acervos, depois em [Phantom Node](https://market.phantom-node.com/post/la-casa-hobbit-jpbfbvmg), [Minecraft Schematics](https://www.minecraft-schematics.com/schematic/19357/) e [Shulkr](https://www.shulkr.com/en/schematics/rkOUfYpKa5S1/hobbit-hole). As peças avulsas não oferecem o conjunto completo e New Hobbiton, de Niffy1992, exige login. Escolhi [Hobbit Village](https://www.planetminecraft.com/project/hobbit-village-4431030/) de Shadow95. O autor oferece schematic e [mapa gratuito em ZIP](https://www.mediafire.com/file/r0wlnv8o6z04bib/Hobbits_Village.zip/file). Usei a região original do ZIP como modelo privado. Não há autorização confirmada para redistribuição. Não carregar o save nem copiar entidades, lojas, baús com itens, comandos ou plugins.

O setor central tem trilhas entre a água, moradias escavadas e árvores na crista. A casa do lado leste repetia outra casa ao norte e ficou fora da seleção. A vila inteira é o destino. Entradas baixas de pinheiro, telhados vivos sobre quartos escavados, paredes claras por dentro, madeira escura e lanternas unem cada núcleo. Procurar do sul a fachada da cozinha, seguir o caminho de água até o morro e escolher entre subir até a casa alta ou seguir para o grupo ocidental. A bancada original da cozinha em X10 Y69 Z280 do arquivo abre o comércio com mão vazia. Agachado deve manter a bancada comum. Verificar trigo para ensopado e maçãs para bolo, descoberta do caminho de volta e valor das explorações periféricas em sobrevivência.

Em tools/smp_hobbit.py o recorte X −116…43 e Z 128…383 preserva a topografia original de Y62 a Y122. A posição no mundo varia pela seed. Oito áreas com camas deram oito padrões no teste de piso. Ver F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/shire-moradias.png. Isso não prova oito casas diferentes nem o aceite da ilha. Revisar acessos, fachadas, escala, raízes, copa gigante e transição entre a vegetação do modelo e o bioma. Trechos posteriores da ficha referentes ao pomar e Lios são históricos.

## Escolha do conjunto de encosta · sem aceite

A foto 1732 sugere descobrir uma povoação dentro do relevo. A proposta inicial de caminhar por uma praça até um pomar foi rejeitada na galeria. Espalhar abrigos isolados hobbit_hole pelo campo permitiria procurar portas entre árvores, mas não demonstrou interiores distintos nem uma povoação completa. A vila de prado de Towns and Towers tampouco resolve a escala.

Escolhi para teste [Hobbit Hill Village de Lios](https://modrinth.com/project/hobbit-hill-village), versão 0.0.6, BvNDnIwh. Uso local como dados privados, sem redistribuição. Após o exame dos mods instalados e acervos, o conjunto de doze partes permite explorar diferentes cotas no mesmo morro. O destino é a própria povoação. O perfil baixo das entradas, madeira sob cobertura vegetal e ambientes escavados devem se repetir como linguagem em todas as moradias, com plantas diferentes. A mesa de flechas do interior serve ao comércio. Verificar se quem chega encontra as portas, escolhe entre subir e entrar, acha o sino e consegue negociar e voltar ao exterior. Avaliar se as duas ruínas e o poço oferecem atividades coerentes com a vida no morro. Medir tempo ativo e comparar com repetível equivalente.

A prévia de 132 × 78 × 71 mostra portas em cotas diferentes. Ainda conferir a escala de cada lar, a copa gigante sobre a crista, variação da encosta, circulação e continuidade em 0, 2235 e −117. O modelo substitui o pomar e a árvore feita por código. O trecho anterior sobre substituição pendente é histórico.

## Revisão do autor · bloqueia o aceite

Foto 1732, nota 65. A vila plana em 1oox07p9 não atende aos morros habitados do caderno. Observar em [Hobbiton](https://tlauncher.org/en/maps_24/hobbiton-1-20-4_23486.html) como a copa na crista orienta e as trilhas contornam as casas baixas. Selecionar moradias inseridas na encosta, com entradas acessíveis. O acervo aponta hobbit_hole de Trek e Qrafty, conferir origem antes da escolha. O teste dos achados usa duas ruínas e um poço de Dungeons and Taverns distribuídos em cotas e distâncias variáveis. Ainda substituir a praça e a árvore artificial. Ver [rodadas](../../qa/reports/QA_ESTRUTURAS.md).

As propostas antigas abaixo servem como registro do protótipo.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_dos_pequeninos` · [L680](../../MASTER_PLAN.md#L680) · [Índice das referências](../REFERENCIAS.md) · Anotação 65

[1732](../../references/notebook/20261216_181732.jpg) Esboço “ilha hobbit”. Morros com casas, muita vegetação e árvores gigantes no topo. Ver minérios ao lado.

## Composição e atividade

Explorar o pomar sob a copa alta. [Pesquisa de composição](https://www.planetminecraft.com/project/hobbit-hole-6735936/). Conferir a relação entre a copa alta e os morros. Ainda falta validar casas escavadas habitáveis. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

O modelo local é `shire`. Fora do núcleo conferir os três achados de Dungeons and Taverns de [island_encounters.json](../../../../src/main/resources/data/tpirateswg/island_encounters.json), `remnant_ruin_smith`, `remnant_medium_remnant` e `well_oak`. Inspecionar apoio, interior, saque e acesso em cada posição.

## Permissões

- Bioma regions_unexplored:highland_fields, alternativa minecraft:plains. Minérios — minecraft:iron_ore.
- Superfície — minecraft:rabbit, naturalist:hedgehog, minecraft:sheep, minecraft:bee.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:spider, minecraft:glow_squid.
- Bancada da cozinha com mão vazia — 12 `wheat` → 1 `mushroom_stew` e 6 `apple` → 1 `cake`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### Comparação de copas · 18/12

Nas três chegadas por mar (pysn0xzs, dd5z87h0 e u9ocbkjf), a crista ainda se confunde com os morros vizinhos. No catálogo, os dois ângulos de `mvs:1_21_0/nature/medium_dark_oak_tree` e `medium_dark_oak_tree_2` mostram copas arredondadas sobre troncos livres. As peças `mss:1_21_0/tree_3` e `tree_4` trazem recortes de terreno com rocha e água, sem ganho suficiente de largura. A `biomeswevegone:features/trees/redwood/redwood_tree_canopy2` mede 16 × 42 × 17, tem copa cônica e marcadores de lã branca e vermelha no NBT. É parte da geração da árvore. Descartada como árvore pronta. Manter os dois modelos instalados provisoriamente e pesquisar copa larga com tronco alto, sem base artificial. Nenhum novo modelo importado.

### 18/12 · Raízes e copas

Revistos caderno 1732, destino e crista, com [referência da paisagem](https://www.planetminecraft.com/project/lotr-the-fellowship-of-the-ring-advmapprt1/). Manter fachadas baixas visíveis sob copas que ultrapassem a crista. Na pasta, oak-tree-08.nbt tem apenas 22 blocos de altura. tree-house-base.nbt inclui uma casa alta e vintage-fairy-treehouse-2f51e1c7.litematic inclui base e água. A consulta de carvalho grande em Phantom Node, Minecraft Schematics, Shulkr e Bloxelizer encontrou [Large Oak Tree, de 3081](https://www.minecraft-schematics.com/schematic/3139/), 30 × 45 × 30. Download redireciona ao login. Sem importação ou licença confirmada.

As duas árvores instaladas têm 2987 e 1176 blocos. O verificador agora exige o par integral de uma mesma variante. Sementes 0, 2235 e −117 passaram em pysn0xzs, dd5z87h0 e u9ocbkjf, nos arquivos evidence/shire-canopies.txt. Teste de preparação em memória passou de 897 a 909 combinações, distância mínima 36. A biblioteca ativa manteve 897. Falta testar modelos grandes, ancoragem e vista do convés.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Um povo minúsculo que troca coisas grandes. Perder a confiança deles é perder o caminho.

- Desafio: Percorrer cantos da ilha 7. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `artifacts:charm_of_shrinking`.
- Minérios: minecraft:iron_ore.
- Moradores na superfície: minecraft:rabbit, naturalist:hedgehog, minecraft:sheep, minecraft:bee, luminousworld:littlewood.
<!-- /motivo -->
