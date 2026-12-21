# Relevo de Céu

## CI-2112-06 · Terreno

- **Ilha**. Os arquipélagos de Mar Claro e Mar Branco mantêm seis centros previstos por conjunto no mesmo Overworld em X = +96.000. Afrodite mantém as nuvens e os cristais.
- **Peças**. Relevo com patamares, formas rochosas sólidas e afuniladas, pequenos lagos nos topos abertos e ilhotas menores em ocorrências selecionadas. A Lua tem três crateras e câmara com entrada pelo sul. A Rosquinha tem um aro rochoso espesso e centro aberto.
- **Vistas**. Abrir ângulo baixo o suficiente para ler a ponta e as nervuras das bases contra o céu. Fazer vista oblíqua larga para ler céu entre as ilhas. Comparar [a Lua no caderno](../../references/notebook/20261216_181732.jpg), [a Rosquinha no caderno](../../references/notebook/20261216_181734.jpg) e a referência de [ilhas suspensas do Aetherial Realms](https://www.curseforge.com/minecraft/mc-mods/aetherial-realms).
- **Prova de conclusão**. Mostrar as silhuetas separadas e a rocha sem cortes visíveis em iluminação equivalente. Percorrer a entrada sul da Lua até o interior. Mostrar a abertura da Rosquinha de cima e de baixo. Confirmar contato entre estruturas e relevo, e continuidade da flora fora dos volumes ocupados. A avaliação no cliente cabe à principal.

A mudança vive só em `SmpTerrain.skyColumn(...)`. O perfil inicial em `d5f7801` usa um passo nominal de 605 blocos entre os centros adjacentes do arquipélago. O limite teórico de alcance horizontal do novo terreno fica perto de 163 blocos nas maiores repetíveis. A amostragem fora do jogo mediu 98–130 blocos de espessura máxima conforme a ocorrência. Registro no commit 2701e3f.

## CI-2112-06B · Comparação com a referência do autor

A [referência das ilhas flutuantes](../../references/conceitos/ilha_flutuante_formato.jpg) mostra ilhas de portes diferentes, topos recortados, ombros de rocha e pontas profundas com nervuras menores. Nas formas comuns de Mar Claro e Mar Branco, a base agora afunila para uma ponta fora do centro. A faixa rochosa sob o topo sustenta o contorno e as nervuras irregulares quebram a silhueta vista de baixo.

A comparação de 15 perfis Skyris fora do jogo manteve a área ocupada, a paleta e as alturas de superfície por coluna. A espessura máxima por ilha passou de 98–130 para 127–150 blocos. Nas amostras dos flancos entre 72% e 84% do raio, a espessura média caiu de 1,9 a 5,3 blocos, conforme a ocorrência. Conferir a ponta e os flancos em ângulo baixo na próxima rodada da principal.

Na Rosquinha, o raio nominal é de 260 blocos. A borda interna fica aproximadamente entre 107 e 117 blocos do centro. A borda externa é calculada entre 248 e 262 blocos antes do recorte pela forma do terreno. A linha média do aro fica a cerca de 183 blocos. Use o terreno da seed para assentar a área completa da peça.

A imagem do autor também mostra raízes vegetais, cipós suspensos e cachoeiras com saída para o vazio. O relevo nesta ordem resolve a forma rochosa. A implantação desses elementos precisa de uma etapa de decoração que confira apoios e controle o percurso da água. A pendência foi encaminhada à principal.

## CI-2112-QA1 · Correções com os raios compactos

A amostra do salvo `mqdk-client-whb54818` (seed 2235) confirma o centro vazio da Rosquinha e a continuidade da rocha nos pontos medidos do aro e de Mystic. Em Mystic, a coluna a (−58, +58) do centro contém rocha entre Y105 e Y168. O enquadramento do QA recuava 82 blocos a partir da primeira peça e baixava 24 blocos, o que pode colocar a câmera dentro do terreno. A principal recebeu um pedido para enquadrar as bases do lado de fora e incluir uma vista da Rosquinha centrada no atlas.

O perfil novo usa a escala dos raios das vizinhas e mantém o afunilamento medido. Na Rosquinha de raio 140, a borda interna agora varia aproximadamente de 72 a 79 blocos. A externa varia de 134 a 142 blocos e a faixa média passa a cerca de 107. Os modelos de aro estão posicionados a cerca de 113–119 blocos do centro. Confirmar a área ocupada pelas peças na seed do QA.

Em Lush e Baleias os morros procedurais têm menos altura. Os espigões da captura são compatíveis com `biomeswevegone:lush_rounded_rock`, feature de `lush_stacks` executada durante a decoração. A principal recebeu a identificação da feature para filtragem exclusiva no Céu. Em Afrodite, as nuvens passam a ter bordas lobuladas e relevos baixos, com pontas minerais e manchas pequenas de musgo em vez de grandes áreas roxas. A vegetação do bioma próprio foi encaminhada à principal.

As 180 amostras de terreno fora do jogo cobriram raios de 45 a 125 blocos, com pelo menos 95% dos blocos de cada projeção ligados à massa principal em todos os perfis testados. Nas amostras de Baleias e Afrodite, todas as colunas ficaram ligadas à massa. Os 1.200 cortes radiais da Rosquinha confirmaram o furo e o aro nos dois raios testados, 140 e 260 blocos. A prova em jogo cabe à principal.

## CI-2112-QA2 · Vegetação de Snowblossom e contorno de Afrodite

O salvo `mqdk-client-6hjnppjo` confirma a seleção de `biomesoplenty:snowblossom_grove`. O JAR do Biomes O’ Plenty usado no QA traz as features `trees_snowblossom_grove` e `flower_snowblossom_grove`. O perfil anterior cobria a ilha com blocos sólidos de neve. O novo deixa solo contínuo no interior e em áreas abrigadas das encostas, com neve nas faixas expostas. Em 30 perfis de cinco sais e seis raios, de 26% a 84% das colunas de Snowblossom passaram a ter grama no topo. Conferir em jogo a ocorrência de árvores e flores do bioma e a continuidade das áreas nevadas.

Afrodite passa a ter três lóbulos assimétricos conectados à nuvem principal, reentrâncias no contorno, alturas variadas nas extremidades e camadas claras de neve, calcita e quartzo. O interior continua conectado para permitir a implantação dos marcos e o acesso aos cristais. Comparar a [referência do autor para as Nuvens](../../references/conceitos/sky_afrodite_nuvens.jpg) com uma vista oblíqua alta e outra lateral. Conferir a sustentação das descobertas nas saliências menores.

O amostrador executou 210 perfis, incluindo 30 de Snowblossom, além dos 1.200 cortes radiais da Rosquinha. A filtragem dos espigões de Lush/Baleias e o enquadramento de baixo dos marcos dependem da principal. O QA2 ainda usou a câmera anterior e a feature apontada no QA1.
