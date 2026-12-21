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
