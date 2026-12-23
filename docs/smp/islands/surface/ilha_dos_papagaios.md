# Ilha dos Papagaios

Salmoura · Lote 01 · Em teste, sem aceite visual. Marco único por seed.

[Plano 9.1](../../MASTER_PLAN.md#91-mar-de-salmoura) · [Notas e fotos](../REFERENCIAS.md) 29 · [Referência de composição](https://www.tweaktown.com/news/104253/minecraft-gets-revolutionary-new-feature-the-ability-to-pause-game-finally/index.html) · [Paisagens](../../qa/reports/QA_MONTANHAS.md)

As copas de jacarandá do BWG devem ocultar parte do pomar CTOV até a chegada a pé. Procurar papagaios e tucanos. Verificar frutas, ninhos raros e acesso ao pomar.

## Permissões do preset

- Bioma preferido `biomeswevegone:jacaranda_jungle` e base de contingência `minecraft:plains`.
- Minérios permitidos — minecraft:copper_ore.
- Superfície — minecraft:parrot, alexsmobs:toucan, alexsmobs:hummingbird, crittersandcompanions:leaf_insect.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:glow_squid, alexsmobs:centipede_head.

As listas indicam permissão. Confirmar os blocos, a fauna e os acessos em mundo descartável. [Seleção das peças](../ESTRUTURAS.md) e [resultados do lote](../../qa/reports/QA_SALMOURA.md).

[Revisão futura](../REPAGINACOES.md) · Checar se a mata deixa ver clareiras e se o pomar se integra às copas.

## Carta 2 · Exploração

Procurar pomares e acampamentos entre os jacarandás e conferir as aves frugívoras. Peças dos [acervos CTOV e Trek](../ESTRUTURAS.md), conforme o terreno. Verificar variação, acesso e iluminação.

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md) · Ainda sem aprovação. Conferir em 0, 2235 e −117 os encontros efetivos na superfície e em grutas, os pontos externos e a atividade. A lista de espécies permite o nascimento e não garante presença. Falta comparar descobertas com uma repetível do mesmo porte e demonstrar a meta de 5×.

### 19/12 · S11-1912-01B · implantação em revisão

Seguir as aves entre as copas até a reserva de frutas do pomar.

No conceito, os frutos ficam escondidos entre jacarandás. Conferidos os quatro tipos de folha de jacarandá no JAR do BWG 2.6.4 e as composteiras nos NBT orchard e sea_orchard. Com sementes de trigo, tocar as folhas observando um papagaio e um tucano em qualquer ordem. A composteira central ou a do pomar com baús dá a pista e libera uma maçã dourada por jogador. Ninhos e integração das copas ainda pendentes.

compileJava em lote passou. Pendente em mundo descartável pela principal — fauna real, linha de visão, dois pomares e recompensa. Sem aceite.

### 19/12 · S11-1912-01B/C · Apoiar o ninho aberto na ramificação do jacarandá

Original do autor em autor-1912/ninho-copa.png. Modelo de madeira 2 × 2 × 2 com ovo de quartzo e duas faces abertas. Procurar em copas de jacarandá com madeira vizinha na horizontal e folhas acima, somente em oito posições de ar no chunk ativo. Conferidos os nomes dos troncos e folhas em BWG e BOP, oito estados e limites das caixas. compileJava com patches passou. Verificar frequência, suporte, abertura, aves e visada da copa junto ao pomar na principal. Comparação visual pendente.

### 19/12 · S11-1912-01B/C · Sincronizar a textura do ovo da copa

A correção da principal usa quartz_block_bottom. Igualdade dos cinco modelos JSON conferida diretamente com o checkout compartilhado. Nenhuma nova mudança de jogo na integração da principal. Manter a prova pendente de 6d87496.

### 19/12 · S11-1912-01D · Apoiar o ninho em dois blocos de ramo perto do pomar

O ninho só encaixa quando dois blocos contíguos de madeira de jacarandá sustentam a base, com folhas acima e visada livre em uma das faces abertas. A busca é mais frequente até 72 blocos do pomar central. A construção continua dentro do chunk ativo, sem podar a copa. O log da rodada informa a posição. compileJava conjunto passou. Conferir acesso ao pomar, visada do ovo, sustentação e frequência em jogo.

### 19/12 · S11-1912-01D · Encaixar o pomar pela seed junto às copas

O pomar existente da biblioteca passa a procurar uma margem interior firme pelo relevo e pela seed. A Carta 2 gera primeiro a vegetação e insere apenas os blocos da peça. A busca do ninho tem como centro o pomar realmente escolhido, e a interação verifica a composteira real. A composteira antiga continua reconhecida nos mundos anteriores. Manter o perfil de encaixe, sem povoação nova. compileJava conjunto passou. A vistoria deve conferir a chegada pela relva, o acesso da composteira e o ovo sobre um ramo com apoio.

### 19/12 · S11-1912-01D · Validar o delta na base integrada

O delta para ccb4502 foi aplicado junto aos demais em cópia temporária e compileJava passou. O patch instrui a integração dos arquivos comuns, com as classes da entrega anterior. A verificação é de código e não acrescenta mudança de jogo.

### 19/12 · S11-1912-01D · Preparar o pomar natural para a revisão integrada

A comparação ofn5fnog mostrou jacarandás e trilha. Na amostra do salvo, 975 chunks completos em torno do centro, 883 com jacarandá. Nenhum registro do bloco do ninho na área gravada consultada. Não conclui ausência na ilha. A versão nova mantém vegetação e composteira, implanta o pomar por seed e procura pontos de apoio de dois blocos de madeira de jacarandá ao redor dele. Delta de integração preserva o caso fora da Carta 2. compileJava passou no conjunto sobre 84fbeb7. Usar o log SMP canopy nest para escolher uma vista verificável e conferir ovo, apoio e acesso.

### 19/12 · S11-1912-01D · Encaixar o ninho no galho com copa ao redor

Inspeção de 975 chunks completos de ofn5fnog identificou 2.255 posições geométricas com dois blocos conectados de madeira, ar para o ninho de 2 × 2 × 2, frente visível e folhas ao redor. O teste antigo procurava folhas dentro do mesmo volume horizontal e descartava o topo do ramo. Agora um tronco fica diretamente sob o ninho e o outro pode continuar o ramo para fora do contorno. A copa pode estar ao lado. Conserva a forma do autor, procura apenas dentro do chunk ativo e grava somente os oito blocos do ninho. Frequência reduzida para manter descobertas raras. compileJava passou em dc054fb. Conferir a coordenada do log, o ovo sustentado e o rumo a partir do pomar em jogo.

### 20/12 · Preservar as origens terrestres de cogumelos gigantes

No salvo x0_7xp0f existem seis ninhos, com oito blocos cada e apoio de jacarandá. O mesmo cliente mostrou cogumelos gigantes no mar porque o placed feature BWG escolhe WORLD_SURFACE_WG mesmo sobre água. O filtro só rejeita a ocorrência aquática de huge_mushrooms no bioma jacaranda_jungle do SMP. Mantém pequenos fungos, cogumelos gigantes de terra e os demais biomas. O registro do ninho em QA usa WARN para aparecer no mesmo filtro que as demais estruturas. compileJava passou em e2e5adf. Conferir a costa e o trajeto do pomar até um ninho já comprovado.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Os papagaios repetem segredos de marujos mortos. Seguir o bando leva ao ninho mais alto.

- Desafio: Subir até a altura 95. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `artifacts:helium_flamingo`.
- Minérios: nenhum.
- Moradores na superfície: minecraft:parrot, alexsmobs:toucan, alexsmobs:hummingbird, crittersandcompanions:leaf_insect, luminousworld:birdwing.
<!-- /motivo -->
