# Ilha da Grécia

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_da_grecia` · [L682](../../MASTER_PLAN.md#L682) · [Índice das referências](../REFERENCIAS.md) · Anotação 91

## Composição e atividade

Seguir a colunata clara até o templo e trocar mel. [Pesquisa de composição](https://www.planetminecraft.com/project/free-temple-build-parthenon-on-the-acropolis-of-athens/). Verificar o ritmo dos pilares claros contra a cobertura de tijolos e a entrada do templo. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `bandstand`. Fora do núcleo, procurar bandstand, picnic, apiary em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:mediterranean_forest, alternativa minecraft:plains. Minérios — minecraft:iron_ore.
- Superfície — minecraft:goat, minecraft:rabbit, minecraft:bee.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:skeleton, minecraft:glow_squid.
- Mesa de flechas com mão vazia — 2 `honey_bottle` → 3 `golden_carrot` e 8 `copper_ingot` → 1 `spyglass`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_da_grecia.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas templo grego de pedra calcária clara, frontão terracota e colunata escalonada sobre costa mediterrânea de ciprestes, oliveiras e arbustos, junto a um pequeno apiário com apicultor negociando mel. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Abaixo, ver a entrada do templo pelas colunas com colmeias de madeira em primeiro plano e água azul entre rochas.

### 19/12 · S11-1912-01B · implantação em revisão

Ligar o mercado à colmeia da encosta por uma busca de mel.

A implantação de apiary e picnic agora usa clareiras únicas por seed. A colmeia de apiary 3 × 3 × 3 fica duas camadas acima da pedra. Com garrafa vazia na banca, seguir a pista e observar uma abelha visível junto à colmeia. Agachar permite coleta normal. Voltar à banca com mel recebe a segunda garrafa da troca uma vez. O templo continua pendente.

Nos mods, acropolis de Cataclysm é um conjunto fragmentado de combate. Os templos das vilas IBÉRICA, rústica e suíça têm coberturas e torres incompatíveis nos dois ângulos. Busca nominal nos oito arquivos sem templo grego. No acervo do autor, the-parthenon.nbt tem 55 × 40 × 109, com 346 blocos de ouro e 154 de ouro bruto. [29753.schem](https://www.minecraft-schematics.com/schematic/29753/) mede 203 × 71 × 113. Os dois excedem o encaixe sem corte. Não incorporados. Pesquisas seguintes em [Phantom](https://market.phantom-node.com/post/templo-griego-z4rqhh6z), [Minecraft Schematics](https://www.minecraft-schematics.com/schematic/17957/), [Shulkr](https://www.shulkr.com/en/schematics/uExXBtiu9btp/greek-temple-villager-trading-hall) e [Bloxelizer](https://bloxelizer.com/schematics/ancient-greek-temple). Respectivamente 94 × 38 × 59, acesso bloqueado pela verificação do site, blocos de enxofre posteriores ao preset e 107 × 43 × 51. Sem importação. SQUARE e bandstand não representam o conceito.

compileJava em lote passou. Pendente em mundo descartável pela principal — colmeia, abelhas, coleta e comércio. Sem aceite.

### Referência específica do autor · 19/12 · templo-comercial

[Original recebido](../../references/autor-1912/templo-comercial.png). Templo de 25 × 18 × 35 pela legenda e planta, colunas claras, friso azul, frontão com balança, telha terracota, entrada e bancas no salão de trocas. Restrita a esta peça. Pendente de implementação e comparação no cliente.

- 19/12 · S11-1912-01B/C · ilha_da_grecia · cskslo5g · 2235 · Versão SQUARE anterior à imagem do autor. O templo some da chegada marítima. Rua cortada por desnível e vila de madeira genérica sem linguagem grega, noite com fogo à direita. Trocar o núcleo inteiro pela linguagem do templo comercial, conferir ligação do salão ao porto, apiário e piquenique. Exigir vistas externas, interiores e atividade comercial na mudança. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-cskslo5g (leve/screenshots, leve/island-maps e evidence/gradle.log). Pendente. Retestar apenas o que mudar.



### 19/12 · S11-1912-01B/C · Ligar o templo comercial ao apiário e ao piquenique

Substitui a implantação anterior. Fonte do autor em autor-1912/templo-comercial.png, planta e legenda 25 × 18 × 35. A escada de nove blocos leva à nave entre doze bancas. Colunas de quartzo, friso azul, frontão com balança, telha de barro e lanternas. Um ensaio local da geometria com estados simulados contou 5.531 células, três degraus, corredor central 3 × 3 livre e uma banca de flechas. A garrafa aponta para o apiário da rota. Conferir em jogo o encontro da escada com a rua, posição da colmeia, nave, balcão e visada do mar. Friso, estandartes e balança simplificados em blocos. Permanecem pendentes porto, casas próprias e comparação com a referência. compileJava do lote passou.
