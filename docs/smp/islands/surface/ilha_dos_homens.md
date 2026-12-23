# Ilha dos Homens

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_dos_homens` · [L670](../../MASTER_PLAN.md#L670) · [Índice das referências](../REFERENCIAS.md) · Anotação 71

## Composição e atividade

Correr de barco entre as boias da enseada e regressar à oficina naval. [Pesquisa de composição](https://www.planetminecraft.com/project/townlet-ale-smp-1-world-save/). A largada verde fica a sul do casco. Cruzar os quatro pares de boias seguintes em zigue-zague e voltar de barco. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `longship`. Fora do núcleo, procurar saw, fishing, sea_hut em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma regions_unexplored:grassland, alternativa minecraft:plains. Minérios — minecraft:iron_ore.
- Superfície — alexsmobs:seagull, naturalist:crab, minecraft:turtle, minecraft:dolphin.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:drowned, minecraft:glow_squid.
- Mesa de flechas com mão vazia — 12 `oak_log` → 1 `oak_boat` e 6 `string` → 1 `fishing_rod`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 19/12 · S11-1912-01B · implantação em revisão

Registrar a volta da enseada na oficina do cais.

A prova de SmpTrials já exige barco e passagem nos pares de boias. Guardar o melhor tempo da ilha por jogador e retornar com tábua de carvalho ao cortador da serraria saw do HARBOR, em (-38,2,12) relativamente à implantação atual. Primeiro registro rende um barco de carga por uma tábua. Os próximos atualizam a marca se houver melhora. A planta do porto continua provisória.

compileJava em lote passou. Pendente em mundo descartável pela principal — volta de barco, retorno ao cortador, entrega única e nova marca. Sem aceite.

### 19/12 · S11-1912-01B/C · Ligar a oficina da regata a sete lotes da costa

Substitui HARBOR. Navio privado longship 21 × 22 × 13 com 539 células, escadas, carvalho escuro e abeto. Oficina, cordoaria, pesca, cartografia, ferreiro e moradias do piloto e remadores no mod instalado T&T 1.13.11, old_growth_taiga_polish. Via de cascalho do conjunto e poste meadow_swiss. Inspeção em dois ângulos. Telhados altos de abeto, descartados salão e tendas nórdicas de porte e solo incompatíveis. Extrair apenas para uso local com tools/ilha_dos_homens.py sobre run, sem redistribuir os modelos. Confirmadas nove peças, bancada, cortador e camas no arquivo privado. A regata usa as boias e o cortador do lote real, com caminho de retorno buscado na margem. compileJava em lote passou. Conferir as oito implantações, calado, aproximação à margem, largada verde, zigue-zague, volta e registro, fachadas, interiores e acessos. Sem aprovação visual.

### 19/12 · S11-1912-01D · Sondar a água entre as boias da regata e na volta

A sequência da regata original continua com largada e quatro passagens. Em layout de rotas, testar deslocamentos costeiros e exigir água acima do fundo nas aberturas, nas ligações e no retorno. Boias e contador usam as mesmas cinco coordenadas registradas por ilha. Somente as posições efetivas das boias são desenhadas na água do chunk ativo. compileJava conjunto passou. Pendente confirmar o percurso, número de boias completas, retorno ao verde e oficina no mundo descartável.

### 19/12 · S11-1912-01D · Medir o fundo de cada trecho da regata

A sondagem de ruas usada antes devolve Y63 para todo leito abaixo de Y64. A regata agora consulta diretamente OCEAN_FLOOR_WG, mede aberturas e passagens e reutiliza leituras durante a escolha. O circuito permanece com cinco pares de boias. compileJava conjunto passou. Conferir traçado, embarque, retorno e oficina no cliente da principal.

### 19/12 · S11-1912-01D · Validar o delta na base integrada

O delta para ccb4502 foi aplicado junto aos demais em cópia temporária e compileJava passou. O patch instrui a integração dos arquivos comuns, com as classes da entrega anterior. A verificação é de código e não acrescenta mudança de jogo.

### 19/12 · S11-1912-01D · Reunir oficina, atracação e regata na enseada

QA ofn5fnog seed 2235 registrou a oficina em Y94, o longship em Y60, cinco adornos sob água e No continuous regatta course. A oficina passa a preferir a margem baixa. A busca considera a areia seca, procura o casco perto da chegada e verifica cinco passagens em circuito curto com saída e retorno dentro do setor. Três tapetes e o vaso de muda passam a Y63 sobre escadas superiores e o segundo vaso a Y64 sobre madeira. As duas vistas do catálogo T&T mostram volumes distintos. Oficina de vela clara 7 × 5 × 7, pesca de cobertura verde 10 × 8 × 7 e forja com chaminé 9 × 9 × 7 vêm de snowy_taiga_viking, com stonecutter, barril e smithing_table confirmados no NBT; as outras quatro peças Polish continuam distintas. JAR original intacto. compileJava passou sobre 84fbeb7. Conferir saída da oficina ao barco, cápsula do casco, manobra pelas cinco passagens e retorno, sem executar testes neste checkout.

### 19/12 · S11-1912-01D · Registrar as cinco passagens da regata no QA

O perfil de QA passa a registrar os cinco centros do circuito escolhido. A leitura de água no salvo anterior encontrou, por exemplo, colunas com dois blocos de água nos cinco trechos em torno de X 13071 e Z 707. O registro permite comparar os centros gerados com as balizas e o percurso real. compileJava passou sobre dc054fb com os artefatos e o cache de projeto temporário em F:. Esta instrumentação não gera um novo --mudanca.

### 20/12 · Iluminar as balizas e recuperar bosques na encosta

As cinco passagens existem no salvo x0_7xp0f, cada uma com seu par completo. Centros X/Y/Z 13095/62/704, 13073/62/726, 13084/62/748, 13106/62/748, 13117/62/726. O log passa a emitir WARN no perfil QA. As balizas recebem luz acima das marcas sem ocupar a faixa de manobra. Na encosta, pequenos bosques de abeto e carvalho crescem só na relva exposta fora das peças. compileJava passou em e2e5adf. Pavilhão do estaleiro ainda pendente. Mods e acervos oferecem cais estreitos e cabanas, e a pasta do autor não tem um estaleiro aberto identificado. A Base Pirata de PhantomMarket tem 220 × 99 × 128. No Minecraft Schematics, Shipyard 24 × 15 × 21 exige autenticação para abrir a peça. SeaPort no Shulkr tem 80 × 87, armazém e farol de pedra. O dockhouse visto na listagem do Bloxelizer é uma moradia. Nenhum deles foi incorporado. Solicitar imagem específica do pavilhão de madeira aberto, aproximadamente 24 × 15 × 21, incluindo rampa e bancada da regata.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Pescadores teimosos apostam o barco em quem tira o maior peixe.

- Desafio: Pescar 8. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `relics:jellyfish_necklace`.
- Minérios: nenhum.
- Moradores na superfície: alexsmobs:seagull, naturalist:crab, minecraft:turtle, minecraft:dolphin, aquaculture:box_turtle.
<!-- /motivo -->
