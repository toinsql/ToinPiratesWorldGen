# Brejos

## Escopo vigente · 19/12

- **Ilha** — Brejo de pesca (encaixe de estruturas e segredos).
- **Peças** — posto isolado, canais, juncos e remanso.
- **Vistas** — margem baixa e canal entre raízes.
- **Prova de conclusão** — chegar ao posto e pescar nos dois habitats.

Salmoura · Carta 2 · Repetível · Em desenvolvimento, sem aceite.

Perfil `bioma_marsh` · [L379](../../MASTER_PLAN.md#L379) · [Índice das referências](../REFERENCIAS.md)

## Composição e atividade

Observar sapos e pescar entre as raízes. [Pesquisa de composição](https://www.artofit.org/image-gallery/642396334364171356/minecraft-mangrove-forest-build-idea/). Ver as cabanas entre a água rasa e os juncos sem cortar raízes. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `fishing`. Fora do núcleo, procurar fishing, reeds em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma regions_unexplored:marsh, alternativa minecraft:plains. Minérios — minecraft:copper_ore, minecraft:coal_ore.
- Superfície — minecraft:frog, minecraft:slime, minecraft:tropical_fish.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:glow_squid.
- Sem balcão central. Verificar o recurso do bioma em cada ocorrência.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Comparar todas as cópias.


### 18/12 · Salmoura · seed 2235 · avaliação aberta

Encontrar uma vara nos barris da cabana. Seguir os coaxos, mudar de margem quando a vegetação bloquear a visão e lançar a boia na água perto de um sapo por quatro vitórias-régias. Voltar pelos peixes.

Na carta 2, buscar fishing perto da costa, com transição em torno de 95 blocos e uma tentativa por região de 4 × 4 chunks. Saque tpirateswg:chests/marsh no primeiro recipiente existente. A recompensa de exploração é individual por ocorrência. Ainda falta comprovar a atividade em sobrevivência.

Destinos e postos herdados nesta revisão, em ordem de função — fishing, reeds. Ver [procedências e restrições](../../qa/reports/QA_ESTRUTURAS.md#salmoura--18-de-dezembro--acesso-e-habitats). A reutilização de peças fora de vila de mod continua bloqueando o aceite.

Triagem das alternativas externas em ordem de consulta — [market.phantom-node.com](https://market.phantom-node.com/es/post/la-casa-del-pes-llb7wep2) · [minecraft-schematics.com](https://www.minecraft-schematics.com/schematic/8789/) · [shulkr.com](https://www.shulkr.com/en/schematics/WkxzwffHDWIr/fishing-hut) · [bloxelizer.com](https://bloxelizer.com/schematics/fishing-hut-on-stilts-2). Nenhum arquivo externo novo foi incorporado. Autoria, gratuidade, versão e licença não confirmadas para adoção. Manter a pesquisa de descobertas secundárias. A comparação de diversidade e a visita livre continuam abertas.

[Referência de composição para comparação](https://www.planetminecraft.com/project/fisherman-s-hut-4924159/).

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/bioma_marsh.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas pântano costeiro amplo e baixo com juncos, canais naturais, bancos de lodo e raízes expostas, sapos, um único posto rústico de pesca sobre estacas com carta de navegação e remos. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Abaixo, perspectiva rente à água no canal de juncos, sapo em primeiro plano sobre raiz, reflexos entre estacas.

### 19/12 · S11-1912-01B · implantação em revisão

Vincular o prêmio dos sapos à captura real nos dois habitats.

O conceito mostra margem e remanso entre raízes. Em SmpFieldTrips, manter a chave anterior para quem já ganhou. Em cada brejo válido, fisgar junto a um sapo visível a seis blocos da boia na faixa da margem e depois no interior ou ao inverso. O limite de 95 blocos acompanha o habitat do perfil. A primeira captura dá a pista do outro remanso. A segunda rende as quatro vitórias-régias originais. Sem mob extra. A disponibilidade de água interior e de sapos ainda precisa ser confirmada.

compileJava em lote passou. Pendente em mundo descartável pela principal — água dos dois lados, sapos visíveis, ausência de prêmio só com boia e chave antiga. Sem aceite.
