# Reino Central

## Escopo vigente · 19/12

Concluída na etapa 09. Fora da fila.

- **Ilha** — Capital habitada de Salmoura.
- **Peças** — Praça, moradias mobiliadas e serviços em uso.
- **Vistas** — Chegada, fachadas, interiores e praça iluminada.
- **Prova de conclusão** — Manter o resultado da etapa 09 com a capital habitada e acessível.

Ilha Central é o mesmo Reino Central **habitado**. Não usar ruínas, estruturas abandonadas, embarcações destruídas ou variantes deterioradas em nenhuma área. Na seleção de 17/12, duas casas antigas deram lugar a moradias mobiliadas do CTOV. A biblioteca visual elimina teias, troca vasos secos por papoulas e restaura tijolos rachados. A luminária suspensa da praça ilumina as ruas. O plano reserva os cidadãos personalizados para outra fase. Consultar o [guia comum de estruturas](../ESTRUTURAS.md).

Marco único e fixo de Salmoura, centrado em X=0 e Z=0, com raio nominal de 340 blocos. “Reino de Porto Real” é a sugestão provisória da seção 8.1. O nome no atlas continua Reino Central. Os quatro náufragos veem o mesmo castelo por rumos diferentes, conforme o [mapa](../../references/notebook/20261216_181748.jpg). Os desenhos da [cidade e do porto](../../references/notebook/20261216_181637.jpg) e a [segunda foto](../../references/notebook/20261216_181647.jpg) mostram casas ladeando as torres e um ponto de atracação para levar o barco à oficina.

## Leitura da paisagem

Para a revisão do cais, abri a [cena de porto noturno no Modrinth](https://cdn.modrinth.com/data/ha3as976/images/b8ce1a3a6fc876557c62234f63377ba610baee26.png) e a [vista marítima do Castelo de Alba](https://www.impress.co.jp/newsrelease/2021/11/2021111701-02.jpg). A primeira mostra como uma sequência curta de lanternas indica a passagem junto à água. A segunda separa o contorno das torres das luzes mais baixas no cais. Manter livre o eixo de desembarque e testar os pontos de luz laterais da própria praça sem shaders. As cenas orientam a composição e não fornecem modelos.

A [referência visual](../../references/reino-central.png) mostra a cidade subindo da costa até o castelo. O jogador pediu essa composição para todo reino. Consulte [as construções e a preparação local](REINO_CONSTRUCOES.md). O relevo do Reino Central tem uma enseada ocidental, um centro elevado e bairros em cotas variadas. A implantação usa arquivos prontos. O mapa da seção 8.1 é uma referência de funções. O porto fornecido pelo jogador abre para oeste, onde está a entrada principal por mar.

| Referência | Centro X, Z | Cota de implantação | Uso previsto |
|---|---|---|---|
| Gran Fuerte Medieval | 0, −40 | 110 | Governo e lobby |
| Medieval castle | −112, −36 | 87 no tabuleiro, 83 no piso inferior | Banco e tesouro |
| Medieval Port | −207, 0 | 63 no cais | Porto, oficina e estaleiro |
| Centro com fonte | 7, 68 | 87 | Praça e comércio |
| Segundo centro | 114, −16 | 88 | Ofícios e serviços |
| Torre costeira | −196, 62 | 70 | Referência ao sul do porto |

A saída da fortaleza fica a leste, em (52, −40). A muralha sul é fechada. O acesso ao castelo oeste fica na ponte sul, em (−112, −2). Conservar o espaço sob o tabuleiro e o acesso por escada. O arquivo de blocos não guarda o ar desses corredores. A entrada marítima aponta para oeste, com água até Y=62. A rua encontra o porto em (−173, 29).

O gerador mistura o relevo em várias escalas e limita a inclinação entre fundações. O promontório ocidental sustenta o castelo mesmo na seed 2. As casas usam afastamentos variáveis e rotação por seed. Cada rua nova parte da rede existente. As trilhas nas bordas dos modelos e os acessos aos três embarcadouros secundários orientam o traçado. Ao trocar a biblioteca, rever os acessos e a altura dos pisos. Os navios decorativos só aparecem onde há calado. Há alvos de cartografia, leitura e ofícios, com cidadãos previstos para outra fase.

## Ecologia e restrições

O bioma de referência é [mediterranean_forest](../../references/mod-research/biome-ecology.json) do Biomes O’ Plenty, com clima ameno e alternativa de planície. A floresta de origem tem ciprestes e carvalhos floridos. A biblioteca atual usa palmeiras e carvalhos do MVS. Nas áreas ajardinadas, agrupar papoulas, margaridas, dentes-de-leão, arbustos e relva entre os caminhos. Reservar copas altas para marcar as entradas dos bairros. Variar a altura das árvores e a densidade das manchas. Não ocupar passagens, tabuleiros das bancas ou fachadas. A faixa de areia, o miolo de terra e a base de pedra permanecem separados dos cais de madeira.

As duas fotos dizem “sem animais”. A fauna comum do bioma de referência fica de fora. As listas de criaturas diurnas, noturnas, aquáticas, subterrâneas e minérios estão vazias. A ambientação depende das plantas e dos serviços. A proteção cobre a ilha, margem, áreas dos barcos e uma reserva estreita até a coordenada 390 em cada eixo. Em criativo, operadores com permissão de nível 2 podem editar. O bloqueio de PvP considera os dois lados da fronteira.

## Inspeção necessária

O personagem entrou e saiu das duas casas CTOV usando as portas em sobrevivência. O [registro da caminhada](../../qa/screenshots/0/reino_central/interiores/resultado.txt) também indica a posição das duas visitas. O guia sinaliza os acessos visitados entre seus seis destinos, com um diário independente por jogador. O [passeio no cais](../../qa/screenshots/0/reino_central/antes-horizonte/reino-guindaste-noite.png) ganhou duas luminárias laterais. Os 16 pontos antes escuros receberam luz.

No cais sul, agache e use a mesa de cartografia com ambas as mãos vazias. A ficha indica a extensão estimada em terra, a Coroa e a ausência de censo. O guia aponta as entradas de seis locais, inclusive o próprio cais sul. A seção de visitas é pessoal, por ilha e região, e não revela os recursos. [Capturas e diferenças entre as três seeds](../../qa/reports/QA_REINO.md#cartografia-e-horizonte--etapas-09-e-20). O banco aguarda o mod do autor e as funções do estaleiro ficam para depois.

Na [galeria da seed 0](../../qa/reino.html) estão o sobrevoo, a chegada e o percurso a pé. O teste em sobrevivência atravessou o cais, a ponte e a porta do banco, entrou no salão e alcançou o pátio da fortaleza pelo leste. A verificação geométrica cobriu 227 lotes em três seeds. Os resultados de iluminação e os limites de cada método estão no [relatório](../../qa/reports/QA_REINO.md#caminhada-e-iluminação--etapa-09).

Na pesquisa complementar apareceram [Medieval Kingdom](https://www.planetminecraft.com/project/medieval-kingdom-4932047/) e [Goldspire](https://www.minecraft-schematics.com/schematic/27026/). O acesso visual às imagens externas ficou pendente nesta retomada. Para comparar o recorte das torres acima das copas e a iluminação das ruas, usei as referências enviadas pelo autor e as capturas locais.

Consultar o [relatório das encostas e dos acessos](../../qa/reports/QA_REINO.md). Separar sempre a varredura de todas as colunas do terreno, os blocos verificados nos chunks gerados e o que foi observado no cliente 3D.

Conferir o contorno das torres desde as quatro rotas, degraus dos cais, circulação da oficina ao banco, caminhos de cada porta à praça, apoio das copas e leitura noturna. Verificar que os jardins não bloqueiam janelas ou lojas. Conferir ausência de criaturas e minérios locais, proteção do castelo e dos materiais decorativos e funcionamento dos serviços. As referências são metas de projeto. A cidade ainda é um protótipo.

## Proteção e cobertura

No cliente de teste da seed 0, foram disparados eventos de quebra, ataque e dano associado a um jogador em X=0, 390, 391 e 650, todos em Z=0. O castelo e o cais impediram as ações. Os dois pontos externos as permitiram. O teste emite eventos sem quebrar a construção e sem ferir jogadores. Não representa duas conexões pela rede.

O [teste da fronteira](../../qa/reports/QA_REINO.md#fronteira-do-cais) conferiu extensão de fileira e retração por eventos, fluxo de água e consumo de madeira pelo fogo. Lava, colocação, ferramentas, ignição direta, baldes e explosões passaram no perfil de fronteira. Nos ensaios do pacote completo, verificar também circuitos, destruição por criaturas e montagem ou desmontagem por outros mods.

A primeira versão manual com ruas circulares e bancas foi retirada por orientação do jogador. As capturas anteriores à revisão são apenas histórico.

## Ruas de encosta · 17/12

O planejador preserva a ligação do porto à fortaleza e as posições das construções. Antes de plantar e iluminar, compara os acessos a até 100 blocos de distância ortogonal. Busca outra ligação quando a caminhada ultrapassa o dobro dessa distância mais 12 passos. Aproveita o piso existente, contorna os lotes e evita a água. Essas medidas são escolhas de implementação para o Reino. A [planta atual](../../qa/maps/ruas/smp-reino-0.png) e a [anterior](../../qa/maps/ruas/antes/smp-reino-0.png) mostram a conexão pelo lado leste da praça e a volta pelo banco. Veja as [quatro seeds](../../qa/reports/QA_REINO.md#ligações-entre-bairros--etapa-09).

Na [vila costeira](https://i.pinimg.com/474x/4e/1b/e3/4e1be37af13500bc5e944fc6fef7d65e.jpg), a escadaria vence a diferença de cota entre os desembarques e as casas sem eliminar os patamares. No [porto com passagem central](https://i.pinimg.com/originals/b6/56/8a/b6568adfa22e470e2af7a2bc40d9e5e5.png), a passagem e as luzes baixas orientam a subida. Para o Reino, manter as soleiras e a altura de cada lote, unir caminhos próximos por trechos curtos e iluminados e conferir a leitura da subida entre árvores. As imagens são referências de composição. A prévia de Vanilla Tyme no Planet Minecraft ficou indisponível. Os dois modelos mobiliados do CTOV e as luminárias da praça já atendem à tarefa.
As [quatro aproximações e o fundo do mar](../../qa/reports/QA_REINO.md#quatro-aproximações-e-fundo-do-mar--seed-0) foram conferidos na rodada 6t3fpiss. O autor deixou o LOD para depois de todas as ilhas.

O [percurso em sobrevivência](../../qa/screenshots/0/reino_central/ruas/resultado.txt) confirmou a ligação de 102 passos entre as casas, com iluminação em todas as 105 amostras de rua e 32 pedidos de salto. Rever o conforto na subida.

## Mercado do cais leste

A banca é do modelo market de Tidal Towns. A mesa de flechas fica no tablado, perto do toldo azul. O diário indica o acesso do mercado. Ao descobrir a plataforma, o jogador recebe as coordenadas da mesa. Usar a mesa com a mão principal vazia abre as [trocas de provisões](../../ECONOMY.md). O autor autorizou o comércio antes do sistema de NPCs. O prédio do banco e a área do estaleiro mantêm seus acessos físicos.

O [teste de comércio](../../qa/reports/QA_REINO.md#mercado-do-cais-leste) conferiu a devolução das sobras e duas trocas em sobrevivência na seed 0. O tablado segue o relevo. A mesa fica em X 297, 278 e 277 nas seeds 0, 2235 e −117, sempre em Y=63 e Z=10 nas três medições. A sala do banco permanece visitável e o estaleiro continua reservado.

## Escadas e bairros

Na [nova caminhada](../../qa/screenshots/0/reino_central/escadas/resultado.txt), o jogador pediu 14 saltos no mesmo trajeto, ante 32. As escadas acompanham subidas de ao menos duas colunas alinhadas. Entradas, curvas ambíguas e degraus isolados conservaram o piso. Ver [mapas e cortes](../../qa/reports/QA_REINO.md#escadas-nas-ruas) e [vistas de 2235 e −117](../../qa/reports/QA_REINO.md#bairros-em-3d). A distância de renderização prejudicou a inspeção vertical do mar. O LOD continua reservado para depois das ilhas.

### Chegada pelo leste

Na referência [Bridleigh](https://www.planetminecraft.com/project/bridleigh-a-medieval-empire/), a faixa baixa de construções à beira da água permite distinguir o volume da fortaleza acima dos telhados. Na aproximação de jangada, conferir se o mercado se distingue do morro e se a borda de desembarque fica legível na altura do jogador. Preservar o canal livre de obstáculos. [Controles de proteção com baldes](../../qa/reports/QA_REINO.md#fronteira-do-reino-e-baldes) passaram na seed 2235.

O [percurso leste em 2235](../../qa/reports/QA_REINO.md#da-praia-ao-pátio-do-banco) confirmou a identificação dos toldos, o desembarque no piso de madeira e a ligação pelo mercado até a oficina e o pátio do banco em sobrevivência. A amarração e as outras rotas ainda precisam de prova.

Em 2235, a [oficina de alvenaria e o açougue](../../qa/reports/QA_REINO.md#da-oficina-ao-açougue) têm portas funcionais e descoberta confirmada no primeiro ambiente. A [prova noturna](../../qa/reports/QA_REINO.md#oficina-à-noite) também confirmou a escada interna e a segunda porta da oficina. A comparação das três seeds não detectou blocos externos no modelo do açougue, inclusive no balcão.

## Comparação com a biblioteca

[Resultados por modelo](../../qa/reports/QA_REINO.md#conferência-dos-modelos-da-etapa-09). Os 227 lotes em 0, 2235 e −117 preservaram os estados dos blocos previstos e os vãos examinados. Para modelos intactos, repetir a comparação após mudanças de geração e inspecionar por teleporte as diferenças. Reservar caminhadas detalhadas a intervenções no interior.

<!-- motivo -->
## Motivo de existir · 22/12/2026

A capital. Tudo o que se traz do mar é vendido, encomendado ou contado aqui.

- Desafio: Percorrer cantos da ilha 6. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `relics:hunting_belt`.
- Minérios: nenhum.
- Moradores na superfície: nenhum.
<!-- /motivo -->
