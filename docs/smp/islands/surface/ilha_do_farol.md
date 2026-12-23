# Ilha do Farol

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

### 19/12 · S11-1912-01B · implantação em revisão

Mapear o naufrágio à luz do farol e devolver a carta ao faroleiro.

Comparação do conceito da principal com o caderno 1726 e os dois ângulos do catálogo. O casco de lado de Lithostitched não tem o mastro que sobressai na névoa. A variante inteira with_mast de 21 blocos de altura compete com o farol. Selecionada with_mast_degraded de 9 × 13 × 28 em lithostitched-1.8.1-neoforge-21.1.jar, overlay.breaks_seed_parity/data/minecraft/structure/shipwreck/with_mast_degraded.nbt. Na margem oposta, t_and_t-fabric-neoforge-1.13.11.jar, data/kaisyn/structure/ships/wreckage_ocean/wreckage_1.nbt, 14 × 3 × 14. Só leitura dos mods presentes. Sem copiar inventários ou entidades, ativar overlay ou distribuir os modelos.

Aplicar tools/ilha_do_farol.patch. A frota escolhe rotação e profundidade por seed. Removida a exclusão de vegetação do desembarque e dos chunks dos destroços no Farol. O mastro mostra o lado dos baús. Usar papel na bancada para a pista, nos recipientes em qualquer ordem e de volta na bancada para obter uma bússola por jogador. A primeira marca orienta a próxima travessia. O progresso persiste entre visitas.

Inspeção dos NBT confirma 649 e 47 blocos úteis, três baús e três barris sem tampa bloqueada. Compilação conjunta passou. A principal precisa conferir o acesso dos dois lados, neblina, alcance do feixe, contêineres persistidos, recompensa única e altura do promontório. O mastro da peça ainda é vertical e a referência mostra inclinação. Sem aceite.

### 19/12 · S11-1912-01B/C · Aproximar o farol do canal e conferir a base de sea_pair

cskslo5g 2235, leitura do salvo. Confirmadas luzes em 22069,106–107,523 e bancada em 22066,96,519. O recorte da carga T&T coincide em 46/47 células, lã preta em 22117,62,607 substituída por solo. O relatório farol-suporte.txt da principal atribui a pedra à saliência conectada. Manter a frota. Recuo costeiro 60 → 46, margem 27 → 23, decoração natural reativada e feixe inclinado até 68 blocos. A dupla de 9 × 5 × 7 precisa de três encaixes com variação máxima de um bloco antes da reserva. Após a vegetação tentar até a borda interna do chunk sem escavar. compileJava conjunto passou. Conferir colisões, vegetação dentro da torre, vigia, carta, fachadas inteiras, alcance do feixe à noite e acesso da água. A sondagem anterior à decoração não garante ausência de árvores.

### 19/12 · S11-1912-01B/C · Afastar as quilhas do recife e buscar terreno para a cabana

No salvo cskslo5g as 101 pedras em Y57 e 36 em Y61 incluem respectivamente quatro e uma sob células da camada inferior. A pedra alcança a lã em 22117,62,607 e duas cercas em 21755,94–95,−187. Projetando apenas a base dos mesmos modelos 48 blocos ao sul no salvo há água em 330/330 e 256/256 posições. Usar distância à costa calculada pela seed, mínimo de 52 no contorno sondado, buscar o mastro a partir de 82 e a carga de 70 após o recuo. Nenhuma edição na saliência ou no casco. Sondar três apoios também para sea_hut e preferir a faixa de costa. compileJava conjunto passou. Conferir em jogo posições finais, cerco de água, cercas, lã e pista da carta.

### 19/12 · S11-1912-01D · Procurar um promontório aberto e outro encaixe para as cabanas

A captura marítima de f8g6gtfz registra a torre oculta pela costa. O planejador agora inspeciona 96 seções da linha costeira, exige apoio na largura da torre e favorece promontórios com água aberta à frente. O recuo passa de 46 para 40. A dupla sea_pair usa uma faixa diferente de procura por seed, com até 384 candidatos e a mesma verificação de apoio. compileJava conjunto passou. Delta ccb4502 validado. A frota e seus modelos permanecem como na revisão anterior. Conferir chegada, apoio das cabanas e feixe à noite na rodada da principal.

### 20/12 · Implantar uma torre de alvenaria com lanternim no promontório

Comparei em dois ângulos o Fishermans Haven com WDA, T&T, U Sea e Dungeons and Taverns. A torre Fishermans Haven de 9 × 26 × 11 tem a alvenaria clara, escada interna e lanternim forte do pedido. T&T tem base ampla de 25 × 29. U Sea tem 47 de altura e decoração muito mais densa. As peças WDA são mais largas e a variante do End pede outra linguagem. A implantação nova procura apoios e acesso real numa faixa de promontórios sem terraço artificial, orienta a entrada para o mar, acrescenta a bancada no piso da torre e usa a lanterna original para o feixe. Refúgio de serviço T&T distinto da cabana de praia, modelo beach_main_house_1, de 9 × 10 × 14. Sem entidades, saque nem pools de origem. A frota permanece. compileJava confirmado em e2e5adf. Atualizar a câmera de destino para o ponto SMP coastal lighthouse da nova geração. Conferir a escada, apoio, lanternim, destroços e carta.

<!-- motivo -->
## Motivo de existir · 22/12/2026

O faroleiro anotou onde cada navio afundou. A luz aponta para o que ele não contou.

- Desafio: Subir até a altura 100. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `minecraft:nautilus_shell`.
- Minérios: nenhum.
- Moradores na superfície: alexsmobs:seagull, minecraft:turtle, naturalist:crab.
<!-- /motivo -->
