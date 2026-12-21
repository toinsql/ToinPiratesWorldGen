# Relevo de Céu

## CI-2112-06 · Terreno

- **Ilha**. Os arquipélagos de Mar Claro e Mar Branco mantêm seis centros previstos por conjunto no mesmo Overworld em X = +96.000. Afrodite mantém as nuvens e os cristais.
- **Peças**. Relevo com patamares, formas rochosas sólidas e afuniladas, pequenos lagos nos topos abertos e ilhotas menores em ocorrências selecionadas. A Lua tem três crateras e câmara com entrada pelo sul. A Rosquinha tem um aro rochoso espesso e centro aberto.
- **Vistas**. Abrir ângulo baixo o suficiente para ler a ponta e as nervuras das bases contra o céu. Fazer vista oblíqua larga para ler céu entre as ilhas. Comparar [a Lua no caderno](../../references/notebook/20261216_181732.jpg), [a Rosquinha no caderno](../../references/notebook/20261216_181734.jpg) e a referência de [ilhas suspensas do Aetherial Realms](https://www.curseforge.com/minecraft/mc-mods/aetherial-realms).
- **Prova de conclusão**. Mostrar as silhuetas separadas e a rocha sem cortes visíveis em iluminação equivalente. Percorrer a entrada sul da Lua até o interior. Mostrar a abertura da Rosquinha de cima e de baixo. Confirmar contato entre estruturas e relevo, e continuidade da flora fora dos volumes ocupados. A avaliação no cliente cabe à principal.

A mudança vive só em `SmpTerrain.skyColumn(...)`. O perfil inicial em `d5f7801` usa um passo nominal de 605 blocos entre os centros adjacentes do arquipélago. O limite teórico de alcance horizontal do novo terreno fica perto de 163 blocos nas maiores repetíveis. A amostragem fora do jogo mediu 98–130 blocos de espessura máxima conforme a ocorrência. Registro no commit 2701e3f.
