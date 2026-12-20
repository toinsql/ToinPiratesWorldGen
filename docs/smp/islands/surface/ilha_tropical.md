# Ilha Tropical

## Escopo vigente · 19/12

- **Ilha** — Vila de praia (vila ou destino com atividade central).
- **Peças** — pousada, nove lotes, biblioteca, pesca e palmeiras.
- **Vistas** — enseada, varanda, trilhas de areia e interiores.
- **Prova de conclusão** — ligar desembarque à pousada e à troca de pesca.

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

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_tropical.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é povoada. Mostre apenas uma vila de praia numa enseada cristalina ao sul, palmeiras altas, pousada de varanda larga, pequena biblioteca ventilada, cabanas distintas de pescadores em madeira clara e palha, praça sombreada e pomar. Arquitetura própria em todas as fachadas, volumes e entradas variados, caminhos locais acompanhando o terreno, nada de vila genérica.Escala de 13 lotes, acesso de areia entre raízes e pequenas varandas, pescadores junto aos barcos.

## 19/12 · S11-1912-03B · Hospedagem na enseada com caminhos da pousada à pesca

A vista do conceito ilha_tropical.png põe a hospedagem sobre a praia. A amostra 6q708grk deixava centenas de blocos entre as casas e a enseada. No layout v2 o perfil de rotas −311 conserva o recorte de RESORT, procura recuo de 44 na baía sul e liga dez lotes ao relevo. O layout antigo mantém −11. Sem repetição da praça branca ou das casas em duas fileiras. Os trechos conectados sobre areia recebem arenito liso.

Conferi nos dois ângulos os modelos CTOV de tools/smp_salmoura.py, em uso privado. Pousada sea_inn 11×5×7, hospedagens sea_hut, sea_pair, bungalow, villa e sea_loft, serviços kitchen, sea_orchard, sea_books e fishing com dois barris. Descartei beach_center por repetir a praça do porto. O primeiro barril da pesca troca seis bacalhaus pelo barco de selva ou três salmões por vara. A hospedagem é ponto de retorno para trazer a pesca da baía e preparar outro passeio.

Aplicar tools/ilha_tropical.patch. Dez identificadores únicos, estoque, lâmpada, piso e balcão verificados no acervo. compileJava e compilação conjunta passaram. Conferir as dez implantações, acessos de areia à água e portas, moradores e palmeiras. Comparar a altura do hotel, arco rochoso e bancadas à beira-mar. Sem prova visual.


### Histórico da entrega até f70a6fd · preservar o escopo vigente

## 19/12 · Trilha da enseada aos serviços

As dez implantações da seed 2235 aparecem no log de ik5b46rx. Da água, a vegetação oculta o início do conjunto. A rota agora procura a última faixa seca da enseada e tenta ligá-la às trilhas existentes com o mesmo limite de um bloco por degrau. Não cria ponte nem modifica a água. A procura registra aviso quando o relevo não oferece ligação pedonal. A inspeção em jogo precisa confirmar a entrada pela praia até a pousada, a pesca e a volta.

- 19/12 · f8g6gtfz · seed 2235 · ilha_tropical · [15 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_tropical.jpg) · Dez aldeões e lotes íntegros. A praia esconde a pousada e as casas se confundem sob as copas. Ajustar relação com a enseada sem remover palmeiras. Conferir desembarque até os serviços.
