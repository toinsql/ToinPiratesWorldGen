# Ilha Tropical

Salmoura · Lote 01 · Em teste, sem aceite visual. Marco único por seed.

[Plano 9.1](../../MASTER_PLAN.md#91-mar-de-salmoura) · [Notas e fotos](../REFERENCIAS.md) 49 · 1726 · [Referência de composição](https://www.planetminecraft.com/project/summer-resort-6450198/) · [Paisagens](../../qa/reports/QA_MONTANHAS.md)

Enseada ao sul. As palmeiras de BOP enquadram a vila de praia com 13 lotes CTOV, praça, pousada, biblioteca, pomar, pesca e moradias. Conferir a ligação das portas ao mar, o acesso de barco, os cocos e a vegetação entre casas.

## Permissões do preset

- Bioma preferido `biomesoplenty:tropics` e base de contingência `minecraft:plains`.
- Minérios permitidos — minecraft:copper_ore.
- Superfície — minecraft:parrot, alexsmobs:seagull, minecraft:tropical_fish, minecraft:dolphin, naturalist:crab.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:axolotl, minecraft:glow_squid, alexsmobs:cockroach.

As listas indicam permissão. Confirmar os blocos, a fauna e os acessos em mundo descartável. [Seleção das peças](../ESTRUTURAS.md) e [resultados do lote](../../qa/reports/QA_SALMOURA.md).

[Revisão futura](../REPAGINACOES.md) · Conferir da água se o povoado se integra à enseada. Rever o acesso à praia e o perfil dos telhados.

## Carta 2 · Exploração

Procurar casas de pesca perto da água, cabanas e bangalôs no interior. Conferir a ligação da vila ao mar. Peças dos [acervos CTOV e Trek](../ESTRUTURAS.md), conforme o terreno. Verificar variação, acesso e iluminação.

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md) · Ainda sem aprovação. Conferir em 0, 2235 e −117 os encontros efetivos na superfície e em grutas, os pontos externos e a atividade. A lista de espécies permite o nascimento e não garante presença. Falta comparar descobertas com uma repetível do mesmo porte e demonstrar a meta de 5×.

### Cliente 7g3d6bkt · seed 2235

X 87 Z −4376, diâmetro nominal 1.992. 4 gaivotas e 12 papagaios. Palmeiras, hibiscos, praça e moradias visíveis. Falta demonstrar o acesso entre a vila e a água. Amostra de animais em torno do panorama, sem censo subterrâneo.

### 6q708grk · seed 2235 · mapa de blocos parcial

O mapa mostra um centro compacto, caminhos de areia e palmeiras. A amostra contou 12 papagaios e 8 gaivotas, sem confirmação de fauna subterrânea. [Galeria](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/index.html#ilha_tropical).

## 19/12 · S11-1912-03B · Hospedagem na enseada com caminhos da pousada à pesca

A vista do conceito ilha_tropical.png põe a hospedagem sobre a praia. A amostra 6q708grk deixava centenas de blocos entre as casas e a enseada. No layout v2 o perfil de rotas −311 conserva o recorte de RESORT, procura recuo de 44 na baía sul e liga dez lotes ao relevo. O layout antigo mantém −11. Sem repetição da praça branca ou das casas em duas fileiras. Os trechos conectados sobre areia recebem arenito liso.

Conferi nos dois ângulos os modelos CTOV de tools/smp_salmoura.py, em uso privado. Pousada sea_inn 11×5×7, hospedagens sea_hut, sea_pair, bungalow, villa e sea_loft, serviços kitchen, sea_orchard, sea_books e fishing com dois barris. Descartei beach_center por repetir a praça do porto. O primeiro barril da pesca troca seis bacalhaus pelo barco de selva ou três salmões por vara. A hospedagem é ponto de retorno para trazer a pesca da baía e preparar outro passeio.

Aplicar tools/ilha_tropical.patch. Dez identificadores únicos, estoque, lâmpada, piso e balcão verificados no acervo. compileJava e compilação conjunta passaram. Conferir as dez implantações, acessos de areia à água e portas, moradores e palmeiras. Comparar a altura do hotel, arco rochoso e bancadas à beira-mar. Sem prova visual.

## 19/12 · Trilha da enseada aos serviços

As dez implantações da seed 2235 aparecem no log de ik5b46rx. Da água, a vegetação oculta o início do conjunto. A rota agora procura a última faixa seca da enseada e tenta ligá-la às trilhas existentes com o mesmo limite de um bloco por degrau. Não cria ponte nem modifica a água. A procura registra aviso quando o relevo não oferece ligação pedonal. A inspeção em jogo precisa confirmar a entrada pela praia até a pousada, a pesca e a volta.

## 19/12 · Pousada com visada desde a praia

Em f8g6gtfz, as dez peças ficaram íntegras e foram vistos dez aldeões, mas a praia oculta a pousada. Recuo nominal de 40 blocos, antes 44, e novo critério de seleção da pousada. O planejador favorece o lado da enseada e compara a linha de visada da maré com o relevo entre o barco e o telhado. A ligação existente procura o banco seco e preserva as palmeiras. compileJava e compilação conjunta passaram. Conferir a visada com vegetação real, as dez implantações e o trajeto praia, pousada e troca no balcão de pesca.

## 20/12 · Pesca mais próxima da praia

A principal confirmou os dez lotes em x0_7xp0f e apontou a fachada escondida da água. A pesca procura uma cota mais baixa e perto da enseada. A trilha da praia tenta chegar primeiro a esse lote, voltando à pousada como alternativa. A seleção preserva o relevo, pede apoios secos em todos os pontos e mantém as palmeiras. compileJava e compilação conjunta passaram. Conferir do barco a nova posição e provar o desembarque, chegada à pousada e troca de pescado. Ainda falta verificar a visada real entre as copas.

## 20/12 · FLASH-2012-03 · Serviços e clareiras do resort

À pousada e à pesca próxima da enseada somam-se cottage, hall, apiary, coop e orchard dos acervos, inspecionados em duas vistas. Os serviços ficam no terreno encontrado pelo planejador e o patch de Guarda-Chuva protege os lotes antes de as palmeiras nascerem. A prova continua do desembarque à pousada e à troca. Trapiche com embarcações e confirmação de silhueta seguem pendentes. Compilação conjunta passou.

## 20/12 · FLASH-2012-03 · Trapiche e barco na chegada

Comparei em duas vistas os modelos da vila CTOV pier (5 × 2 × 5) e boat (8 × 5 × 3). Descartei os cais de purpur do End Castle e as cabanas de lago da biblioteca instalada, que não servem ao desembarque. Mantive os dois modelos de vila originais e excluí conectores e cargas de NBT. O gerador procura fundo raso, entrada seca e água livre ao redor do barco. Estacas só continuam pela água sob os troncos existentes. Se nenhum encaixe servir, a trilha seca continua disponível e o gerador registra a falta de cais. O modelo do barco é cenográfico. A troca de barco de selva permanece no pescador. Arquivo NBT privado produzido pelo tool local, sem incluir ativos de terceiros no Git. Validados 25 blocos do trapiche e 24 do barco, compileJava processResources, aplicação dos patches e compilação combinada. Provar em jogo a chegada, as estacas, a ligação à pousada e a troca.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Recifes rasos e coqueiros. O melhor lugar para aprender a mergulhar antes de buscar tesouro fundo.

- Desafio: Mergulhar (segundos) 40. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `artifacts:snorkel`.
- Minérios: minecraft:copper_ore.
- Moradores na superfície: minecraft:parrot, alexsmobs:seagull, minecraft:tropical_fish, minecraft:dolphin, naturalist:crab, hybrid_aquatic:hermit_crab, hybrid_aquatic:starfish.
<!-- /motivo -->
