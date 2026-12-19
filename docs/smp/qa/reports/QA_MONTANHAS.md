# Direção cinematográfica de todas as ilhas

**Ordem obrigatória por peça · autor, 18/12/2026 · prevalece sobre orientações anteriores.** 1) Mods instalados no modpack → 2) biblioteca dos oito acervos de estruturas de mods → 3) biblioteca de schematics baixados pelo autor em `F:/Structure Pack` → 4) somente schematics gratuitos, nesta ordem, Phantom Node → Minecraft Schematics → Shulkr → Bloxelizer → 5) pedir ao autor uma imagem de referência específica da peça. A cada etapa comparar em 3D com a referência, função, escala, acabamento, interior e terreno. Se nada for suficientemente parecido e bom, avançar à próxima fonte, sem aceitar uma peça inferior só porque existe. Registrar buscas e descartes na ficha. Esgotados os quatro sites, informar ao autor a ilha, a peça, a função, as dimensões e o que faltou. Aguardar a imagem e então replicar exatamente a peça mostrada, apenas para esse pedido. Avançar nas demais enquanto aguarda. GPT Image não substitui a imagem enviada pelo autor. Sem compra, improviso ou dispensa de QA.


Pesquisar e abrir referências cinematográficas de Minecraft específicas antes de cada ilha. Registrar fonte e decisões na ficha. Comparar a chegada pelo mar, a silhueta, a paisagem a pé e à noite com as referências e com outras ilhas da galeria. Variar por seed a posição dos núcleos conforme encostas, água e acessos, inclusive fora do centro. Distribuir muitas estruturas, flora, espécies e atividades próprias por habitat. Uma vila repetida com um monumento diferente reprova. Baratiê exige o restaurante flutuante em forma de peixe, cercado de mar aberto, sem ilha de terra. Circo, Palhaços e Coliseu exigem conjuntos prontos distintos.

O autor quer vistas marcantes em todas as escalas. **Antes de criar cada ilha, pesquisar imagens cinematográficas de Minecraft relacionadas ao seu bioma, relevo e tema.** Abrir as imagens. Registrar os links e as escolhas de composição na ficha. Reabrir o caderno e as seis referências abaixo. Os desenhos e as permissões do SMP continuam definindo o conteúdo da ilha.

## Seis paisagens enviadas pelo autor em 17/12/2026

| Imagem original | O que observar |
|---|---|
| [01 · Floresta e agulhas de pedra](../../references/montanhas/01.png) | A torre emerge acima da copa. Picos estreitos e largos se alternam ao fundo, com espaços de céu entre eles. |
| [02 · Vale de rocha avermelhada](../../references/montanhas/02.png) | O rio conduz o olhar para a curva entre paredes assimétricas. A vegetação aparece em patamares e no alto das escarpas. |
| [03 · Fortaleza no deserto](../../references/montanhas/03.png) | As dunas mais baixas criam uma faixa aberta antes das serras. O edifício é reconhecível pelo recorte e pela cor. |
| [04 · Aldeia entre bosques](../../references/montanhas/04.png) | Telhados, água e bambus próximos contrastam com as massas de floresta de várias cores ao fundo. |
| [05 · Falésias floridas e arcos](../../references/montanhas/05.png) | A costa recortada revela grutas, aberturas e saliências. Manchas de árvores com flores acompanham a água e destacam a rocha clara. Conferir sustentação e passagens. |
| [06 · Vale de coníferas](../../references/montanhas/06.png) | O rio sinuoso atravessa campos abertos, bosques esparsos e encostas com pequenas manchas de flores. A serra recuada deixa o vale respirar. |

Essas imagens são referências externas fornecidas pelo autor. As capturas do jogo vão em `qa/screenshots`. Não confundir as duas fontes.

## Verificação de cada ilha

- Descrever o que se vê do convés, qual elemento orienta a chegada e o que só se descobre a pé. Manter o acesso navegável e as linhas de visão importantes.
- Criar profundidade com elementos próximos, intermediários e distantes. Uma ilha baixa pode usar bancos de areia, um canal sinuoso, manchas de vegetação e um marco costeiro. Reservar picos enormes para os locais onde o plano pede escala monumental.
- Consultar [a ecologia dos biomas dos mods](../../references/mod-research/biome-ecology.json). Variar porte, densidade e paleta conforme água, altitude e exposição. Conferir animais, minérios, vegetação e blocos permitidos. Preservar as áreas de respiro e o que distingue a ilha das vizinhas.
- Conferir no cliente a vista do mar, do chão, do alto e à noite em mundos descartáveis. Avaliar também sem shaders. Registrar seed, câmera, distância de renderização e limitações. Comparar a silhueta, as transições e os caminhos com a intenção da ficha.

## O que o preset SMP gera hoje

O [preset SMP](../../../../src/main/resources/data/tpirateswg/worldgen/world_preset/smp.json) usa `coastal_overworld`. O [perfil de relevo costeiro](../../../../src/main/resources/data/tpirateswg/worldgen/density_function/coastal/offset.json) combina o ruído de terreno com um perfil do Tectonic. Há variação pela seed. Escolher um bioma como `towering_cliffs` não garante um paredão em um ponto específico. Reino, praias e outros marcos com geometria própria usam rotinas especiais. A cota da fortaleza e a altura das torres não medem a elevação natural do mundo.

Em 17/12, o GameTest `smpAtlas` mediu 3.872 posições em quatro ilhas e três seeds com o perfil `light --biomes --build`. A grade de até 21 × 21 pontos por ilha usa o raio local para determinar o passo. Cada valor abaixo é o maior Y amostrado por `getBaseHeight(OCEAN_FLOOR_WG) - 1` dentro do contorno previsto, antes da decoração. [Dados por seed, coordenadas e espaçamentos](../smp-mountains.csv).

| Ilha | Seed 0 | Seed 2235 | Seed −117 |
|---|---:|---:|---:|
| Montanhas de Gelo | 102 | 116 | 180 |
| Ilha da Escalada | 107 | 111 | 136 |
| Ilha do Oeste | 117 | 110 | 119 |
| Ilha dos Pandas Vermelhos | 96 | 108 | 97 |

O maior ponto observado foi X=2321, Y=180, Z=−3112 em Montanhas de Gelo, 117 blocos acima de Y=63. A grade pode perder picos estreitos. O teste não mede a forma das paredes, arcos, vegetação, visibilidade ou beleza da paisagem. Ainda é preciso visitar essas ilhas e comparar as vistas nas três seeds. O levantamento não alterou o relevo delas.
