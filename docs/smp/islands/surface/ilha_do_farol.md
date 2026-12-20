# Ilha do Farol

## Escopo vigente · 19/12

- **Ilha** — Promontório de navegação (encaixe de estruturas e segredos).
- **Peças** — farol, carta, cabanas e dois destroços.
- **Vistas** — feixe do mar, costa, lanterna e dois naufrágios.
- **Prova de conclusão** — chegar à torre, consultar a carta e acessar os dois conjuntos de recipientes.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_do_farol` · [L687](../../MASTER_PLAN.md#L687) · [Índice das referências](../REFERENCIAS.md)

[1726](../../references/notebook/20261216_181726.jpg) Farol isolado, neblina intermitente e sinal de navegação.

## Composição e atividade

Reconhecer a luz do farol e procurar restos de embarcação junto à costa. [Pesquisa de composição](https://www.planetminecraft.com/project/lighthouse-6914885/). Ver se o feixe se destaca além das árvores. Névoa intermitente e destroços ainda precisam de verificação. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `beacon`. Fora do núcleo, procurar wood_camp, fishing, sea_hut em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma regions_unexplored:rocky_reef, alternativa minecraft:plains. Minérios — minecraft:copper_ore.
- Superfície — alexsmobs:seagull, minecraft:turtle, naturalist:crab.
- Subsolo — minecraft:lush_caves com minecraft:drowned, minecraft:bat, minecraft:glow_squid.
- Mesa de flechas com mão vazia — 6 `copper_ingot` → 1 `lightning_rod` e 6 `coal` → 2 `lantern`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.


### 18/12 · Salmoura · seed 2235 · avaliação aberta

Um clarão entre as palmeiras orienta o desembarque. Procurar a bancada interna da ATi em vez de um balcão na areia. Trocar cobre ou carvão e usar o sinal giratório para retornar na névoa. Em g7cqe767 o recife impediu três postos. Em wqv0gk6w o acesso à água tem 32 passos mas um rochedo com palmeira ainda esconde a torre de madeira. Proteger o canal mantendo os promontórios laterais. Faltam destroços adequados e comprovação do sinal e das trocas.



Destinos e postos herdados nesta revisão, em ordem de função — beacon, wood_camp, fishing, sea_hut. Ver [procedências e restrições](../../qa/reports/QA_ESTRUTURAS.md#salmoura--18-de-dezembro--acesso-e-habitats). A reutilização de peças fora de vila de mod continua bloqueando o aceite.

Triagem das alternativas externas em ordem de consulta — [market.phantom-node.com](https://market.phantom-node.com/post/lighthouse-gold-foo0ioiy) · [minecraft-schematics.com](https://www.minecraft-schematics.com/schematic/8007/) · [shulkr.com](https://www.shulkr.com/en/schematics/gC380LtgAl5n/red-and-white-coastal-lighthouse) · [bloxelizer.com](https://bloxelizer.com/schematics/lighthouse-4). Nenhum arquivo externo novo foi incorporado. Autoria, gratuidade, versão e licença não confirmadas para adoção. Manter a pesquisa de descobertas secundárias. A comparação de diversidade e a visita livre continuam abertas.

[Referência de composição para comparação](https://www.planetminecraft.com/project/realistic-lighthouse/).

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_do_farol.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas um único farol de pedra clara com lanterna dourada acesa sobre promontório de rocha escura, neblina costeira entrecortada pelo facho, vegetação curvada pelo vento, recifes e destroços de um naufrágio na praia. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Na vista inferior os destroços parcialmente submersos em primeiro plano conduzem o olhar até o sinal.

### 19/12 · S11-1912-01B · implantação em revisão

Mapear o naufrágio à luz do farol e devolver a carta ao faroleiro.

Comparação do conceito da principal com o caderno 1726 e os dois ângulos do catálogo. O casco de lado de Lithostitched não tem o mastro que sobressai na névoa. A variante inteira with_mast de 21 blocos de altura compete com o farol. Selecionada with_mast_degraded de 9 × 13 × 28 em lithostitched-1.8.1-neoforge-21.1.jar, overlay.breaks_seed_parity/data/minecraft/structure/shipwreck/with_mast_degraded.nbt. Na margem oposta, t_and_t-fabric-neoforge-1.13.11.jar, data/kaisyn/structure/ships/wreckage_ocean/wreckage_1.nbt, 14 × 3 × 14. Só leitura dos mods presentes. Sem copiar inventários ou entidades, ativar overlay ou distribuir os modelos.

Aplicar tools/ilha_do_farol.patch. A frota escolhe rotação e profundidade por seed. Removida a exclusão de vegetação do desembarque e dos chunks dos destroços no Farol. O mastro mostra o lado dos baús. Usar papel na bancada para a pista, nos recipientes em qualquer ordem e de volta na bancada para obter uma bússola por jogador. A primeira marca orienta a próxima travessia. O progresso persiste entre visitas.

Inspeção dos NBT confirma 649 e 47 blocos úteis, três baús e três barris sem tampa bloqueada. Compilação conjunta passou. A principal precisa conferir o acesso dos dois lados, neblina, alcance do feixe, contêineres persistidos, recompensa única e altura do promontório. O mastro da peça ainda é vertical e a referência mostra inclinação. Sem aceite.

- 19/12 · S11-1912-01B/C · ilha_do_farol · cskslo5g · 2235 · Às 14h54m47 o gerador rejeitou sea_pair no chunk [1383,-5] Y94 giro 2. reef_chart registrado em 22216,95,152. Corrigir a escolha antes da reserva e procurar outro encaixe para sea_pair. Exigir modelo inteiro e acesso à carta. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-cskslo5g (leve/screenshots, leve/island-maps e evidence/gradle.log). Pendente. Retestar apenas o que mudar.

- 19/12 · S11-1912-01B/C · ilha_do_farol · cskslo5g · 2235 · Panorama e noite mostram torre no centro de uma grande área de areia nua, luz quase apagada. Da água o farol some atrás de uma árvore. Em frota-carga há planos cinza aparentemente suspensos. Mastro vertical. Mapa 1374/7392. Aproximar o promontório do canal e recuperar o feixe visível do mar. Investigar os planos no salvo antes de alterar a frota. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-cskslo5g (leve/screenshots, leve/island-maps e evidence/gradle.log). Pendente. Retestar apenas o que mudar.

- 19/12 · S11-1912-01B/C · ilha_do_farol · cskslo5g · 2235 · Resolvida dúvida da frota. evidence/farol-suporte.txt confirma 113/113 posições de pedra acima do ar ligadas por faces à pedra em Y62, 2463/2463 blocos conectados no recorte. Preservar saliência e naufrágio. A imagem não comprova pedra flutuante. Manter as correções de implantação, luz e acesso já pedidas. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-cskslo5g (leve/screenshots, leve/island-maps e evidence/gradle.log). Pendente. Retestar apenas o que mudar.



### 19/12 · S11-1912-01B/C · Aproximar o farol do canal e conferir a base de sea_pair

cskslo5g 2235, leitura do salvo. Confirmadas luzes em 22069,106–107,523 e bancada em 22066,96,519. O recorte da carga T&T coincide em 46/47 células, lã preta em 22117,62,607 substituída por solo. O relatório farol-suporte.txt da principal atribui a pedra à saliência conectada. Manter a frota. Recuo costeiro 60 → 46, margem 27 → 23, decoração natural reativada e feixe inclinado até 68 blocos. A dupla de 9 × 5 × 7 precisa de três encaixes com variação máxima de um bloco antes da reserva. Após a vegetação tentar até a borda interna do chunk sem escavar. compileJava conjunto passou. Conferir colisões, vegetação dentro da torre, vigia, carta, fachadas inteiras, alcance do feixe à noite e acesso da água. A sondagem anterior à decoração não garante ausência de árvores.

- 19/12 · S11-1912-01B/C · ilha_do_farol · cskslo5g · 2235 · Conferência inédita dos modelos dos JARs do cliente em ilha_do_farol-acervos.txt. Além de sea_pair ausente há 2 cercas de abeto substituídas por pedra em sea_hut e lã preta substituída por stone_grass_block na carga. O verificador de embarcações indica 101 e 36 posições de pedra abaixo da área dos modelos, distinguir apoio de destroço encalhado de falha no casco. Conferir integralidade após o recuo em 40372f4. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-cskslo5g (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.


### Histórico da entrega até 164f9f4 · preservar o escopo vigente

### 19/12 · S11-1912-01B/C · Afastar as quilhas do recife e buscar terreno para a cabana

No salvo cskslo5g as 101 pedras em Y57 e 36 em Y61 incluem respectivamente quatro e uma sob células da camada inferior. A pedra alcança a lã em 22117,62,607 e duas cercas em 21755,94–95,−187. Projetando apenas a base dos mesmos modelos 48 blocos ao sul no salvo há água em 330/330 e 256/256 posições. Usar distância à costa calculada pela seed, mínimo de 52 no contorno sondado, buscar o mastro a partir de 82 e a carga de 70 após o recuo. Nenhuma edição na saliência ou no casco. Sondar três apoios também para sea_hut e preferir a faixa de costa. compileJava conjunto passou. Conferir em jogo posições finais, cerco de água, cercas, lã e pista da carta.

- 19/12 · ilha_do_farol · f8g6gtfz · seed 2235 · Faltou t_and_t no cliente de QA. A principal corrigiu a seleção da dependência para a próxima mudança elegível. Não alterar a ilha por esse erro. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log e leve/screenshots/*-ilha_do_farol-*.png. Retestar só o que mudar.

- 19/12 · f8g6gtfz · seed 2235 · ilha_do_farol · [9 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_do_farol.jpg) · Mastro na água, sea_pair recusada [1383,-5]. Farol oculto pela costa na chegada. Procurar promontório com vista e apoio. A principal incluiu t_and_t no executor para a carga, que só volta ao QA com mudança de jogo.
