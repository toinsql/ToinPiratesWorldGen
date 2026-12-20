# Brejos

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

### 19/12 · S11-1912-01B · implantação em revisão

Vincular o prêmio dos sapos à captura real nos dois habitats.

O conceito mostra margem e remanso entre raízes. Em SmpFieldTrips, manter a chave anterior para quem já ganhou. Em cada brejo válido, fisgar junto a um sapo visível a seis blocos da boia na faixa da margem e depois no interior ou ao inverso. O limite de 95 blocos acompanha o habitat do perfil. A primeira captura dá a pista do outro remanso. A segunda rende as quatro vitórias-régias originais. Sem mob extra. A disponibilidade de água interior e de sapos ainda precisa ser confirmada.

compileJava em lote passou. Pendente em mundo descartável pela principal — água dos dois lados, sapos visíveis, ausência de prêmio só com boia e chave antiga. Sem aceite.

### 19/12 · S11-1912-01D · Encaixar os postos na margem de um remanso pescável

Conceito autor bioma_marsh.png. Comparei em dois ângulos fishing (9 × 9 × 9, vila costeira CTOV) e marsh_chart (7 × 12 × 12, cartógrafo CTOV de pântano). Para escolher o encaixe agora exige piso firme a até um passo da construção e quatro colunas livres de água com profundidade de dois blocos até três posições da margem. A busca usa somente o chunk ativo depois da decoração e preserva juncos, raízes e solo. compileJava conjunto passou. Conferir que os dois postos continuam encontráveis e que os remansos e os sapos servem à atividade nas duas faixas do perfil.

### 19/12 · S11-1912-01D · Validar o delta na base integrada

O delta para ccb4502 foi aplicado junto aos demais em cópia temporária e compileJava passou. O patch instrui a integração dos arquivos comuns, com as classes da entrega anterior. A verificação é de código e não acrescenta mudança de jogo.

### 19/12 · S11-1912-01D · Procurar postos em remansos sem cortar as copas

O salvo ofn5fnog seed 2235 contém 911 chunks completos da ilha na amostra. Neles não apareceram nem a mesa de cartografia do posto nem barris, cercas de selva e tronco descascado da pescaria. Sem inferência sobre setores ainda não salvos. A busca sonda candidatos adicionais e reconhece a água sob vegetação não bloqueante, mantendo espaço de lançamento e margem firme. A copa pode permanecer sobre vãos, com veto nos voxels sólidos dos modelos. Mantidos postos CTOV originais e captura junto aos sapos. compileJava passou no conjunto sobre 84fbeb7. Conferir ocorrências, apoio, chegada, pescaria de superfície perto dos sapos da margem e do interior.

### 20/12 · Apoiar a pescaria na margem com pés de madeira no remanso

x0_7xp0f continuou sem registrar os dois postos. Depois da busca original, o planejador tenta encaixes costeiros no chunk ativo. A pescaria exige chão seco junto a água e estende apenas as colunas de madeira da peça onde há fundo firme. A cartografia exige chão seco e um ponto de arremesso acessível. A procura respeita copa e troncos. Bosques baixos de carvalho de pântano vêm da feature vanilla e crescem só junto a água verdadeira, nos blocos de solo já existentes. compileJava passou em e2e5adf. Conferir geração, pés, passagem entre os postos e remanso de sapos em jogo.


## FLASH-2012-06 · Encaixe de estruturas e segredos · 20/12

- **Ilha**. Brejo selvagem com pesca e cartografia de margem. Manter corredores de água, juncos e copas baixas.
- **Peças**. fishing e marsh_chart, mais 3 encaixes dentre a torre de brejo (Dungeons and Taverns), a cabana de pântano, a ruína de estátua e o poço de cobre (Moog’s Voyager Structures).
- **Vistas**. Do barco, comparar a torre entre copas, palafitas e as faixas de água com o conceito. A pé, comparar a margem pescável e a chegada à cartografia. [Conceito da ilha](../../references/conceitos/bioma_marsh.png). [Galeria de Regions Unexplored](https://modrinth.com/datapack/regions-unexplored/gallery).
- **Prova de conclusão**. Ver o local de pesca, a passagem pela margem e os três adicionais intactos em duas ocorrências. Conferir o acesso à água e se as árvores nativas ladeiam a construção sem invadir o interior. A distribuição antiga das duas peças costeiras usa as candidaturas por trecho e foi movida para antes da vegetação. Implantação e aprovação visual pendentes no jogo.

A ordem e as posições dos candidatos derivam da ocorrência e da seed, com procura de solo estável e sem nivelamento. O posicionamento acontece antes da vegetação; a proteção atua sobre os blocos da construção e os vãos cobertos de passagem identificados pelo módulo. Permanecem os perfis de minério, superfície e caverna de Salmoura.

Os dois ângulos do catálogo dos mods instalados foram comparados com o conceito local. As origens exatas e os identificadores dos modelos estão em [bioma_salmoura_flash.py](../../../../tools/bioma_salmoura_flash.py). A importação usa os JARs locais conferidos contra o inventário, sem copiar entidades, inventário de origem ou regras de geração. Os modelos resultantes ficam numa biblioteca privada e sem licença de redistribuição presumida. Os oito acervos e a biblioteca do autor não forneceram as peças desta rodada porque a seleção foi atendida no modpack. A torre de savana e a de floresta da mesma família ficaram fora deste lote. Os modelos além da margem entram apenas em solo seco e baixo. O vão do canal fica reservado à pesca original.
