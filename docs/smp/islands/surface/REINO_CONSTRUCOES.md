# Construções prontas para o Reino Central

O [guia de todas as ilhas](../ESTRUTURAS.md) define a prioridade atual. A lista de sites abaixo serve como histórico e alternativa gratuita quando não houver encaixe no acervo. A capital é habitada. Não selecionar estruturas abandonadas. A biblioteca local passou de 33 para 35 arquivos de modelo com a inclusão das casas CTOV. A seleção de execução ignora `house_1` e `big_house_1` e usa as duas residências novas. Os registros de pesquisa anteriores à mudança ficam preservados.

## Seleção do jogador em 17/12/2026

A [imagem de referência](../../references/reino-central.png) orienta **todo reino**. O castelo domina a encosta, as casas acompanham as curvas de nível, os cais ocupam enseadas e a vegetação também aparece entre os telhados. Observar desde o convés, os acessos de pedestres, o alto e o lado oposto. Evitar avenidas radiais, anéis, lotes regulares e aplainamento global. O traçado não precisa repetir o Reino Central. Usar as características de cada bioma.

O jogador forneceu três arquivos da seleção gratuita. A fortaleza vermelha de Cuchufly_ ocupa o cume, o castelo de redrix fica na encosta oeste e o porto de MightyEagle dá para uma enseada ocidental. O formato antigo do porto inclui mecanismos substituídos por materiais inertes. Os arquivos não entram no Git nem no JAR. A foto e a lista de fontes permanecem em docs.

### Como funcionam as bibliotecas

As versões e SHA-512 dos [18 candidatos](../../../../tools/smp_structures.lock.json) estão fixados. A [auditoria estática](../../references/mod-research/structures.csv) lista os arquivos de estrutura dos mods locais e candidatos, incluindo variantes, peças, duplicatas de versões e modelos auxiliares. As sinalizações por paleta indicam possíveis riscos. Não representam 13.380 prédios independentes ou uma inspeção visual de todos eles.

- [Epic Structures Villages](https://modrinth.com/project/epic-structures-villages/version/K0ZGj4xI) fornece os centros urbanos e dezessete modelos de casas e ofícios.
- [Tidal Towns](https://modrinth.com/project/tidal-towns/version/ahvrY85Y) fornece plataformas e edifícios de atracação.
- [Medieval Buildings](https://modrinth.com/project/medieval-buildings/version/kZ7HAN7p) fornece torres, navio e residências.
- [Moog’s Voyager Structures](https://modrinth.com/project/moogs-voyager-structures) já existia no pack. As palmeiras e os dois tamanhos de carvalho vêm de seus modelos de natureza.

O mod lê somente o arquivo local `config/tpirateswg/smp-structures/reino.nbt` no início do uso do Reino e mantém a mesma versão durante o processo. No ambiente de desenvolvimento ele fica em `run/`. Os três novos arquivos originais permanecem fora de `mods/` para impedir a execução de código e a substituição de vilas em outros presets. A paleta é compactada sem comandos, loot, inventários ou entidades. A importação usa três substituições de cozinha quando Farmer’s Delight está ausente. A biblioteca não acompanha o JAR público. Para uso privado no servidor, instalar a biblioteca antes de gerar o mapa. Sem ela o terreno fica sem os edifícios. Um arquivo incompleto precisa de nova importação antes de abrir o mapa. Nunca regenerar sobre saves de jogadores.

### Reprodução local

Em um ambiente com Python, numpy e nbtlib, `python tools/smp_structures.py --audit` confere os 18 candidatos. `python tools/smp_kingdom.py --builds "$HOME/Downloads"` no PowerShell prepara a biblioteca local com os três arquivos fornecidos e os mods selecionados. Usar as versões de entrada de tools/smp_kingdom.py, verificadas por hash. Conservar os originais e as atribuições. Não publicar nem redistribuir arquivos de outros autores sem autorização. O perfil `python tools/smp_qa.py client --biomes --coast --seed 0 --build` cria uma instância descartável.

## Levantamento inicial

Revisão em 17/12/2026, a pedido do jogador. As descrições e dimensões abaixo vêm dos anúncios. O encaixe real exige leitura do arquivo, inspeção das quatro chegadas no jogo e autorização de uso. Não redistribuir o mapa no mod. Registrar a procedência também para arquivos cedidos diretamente.

## Pesquisa inicial de ilhas completas, sem compra

| Construção | O que aproveitaria | O que verificar |
|---|---|---|
| [BlueBay, mateo135](https://www.minecraft-schematics.com/schematic/25833/) | Candidata paga descartada. 500 × 500, castelo e casas com interiores, porto, navios, bancas, loja e sete pontos de NPC. Versão 1.20+. | Pago. Conferir fundo navegável, se o porto está aberto para o oceano e posição do lobby. A diagonal pode ultrapassar o raio nominal de 340. |
| [Stone Kingdom, mateo135](https://www.minecraft-schematics.com/schematic/20084/) | 450 × 450, farol, ponte, campos floridos, porto, castelo, casas com interiores e comércio. A diagonal cabe em 680. | Pago. Conferir interiores do castelo e converter a versão Java disponível. |
| [Historical Medieval Spawn, BreadBuilds](https://www.minecraft-schematics.com/schematic/24574/) | Ilha principal de 490 × 380 com casas, interiores, porto, tendas e lavouras. | Pago. A área total de 687 × 692 ultrapassa o diâmetro nominal. Confirmar castelo e recorte. |
| [Decent Island, BreadBuilds](https://www.minecraft-schematics.com/schematic/24572/) | Ilha de 313 × 326 com dois portos, sete mercados e casas com interiores. | Pago. Bom comércio. Castelo não confirmado. |
| [Red Pirate Bay, mateo135](https://www.minecraft-schematics.com/schematic/26736/) | Castelo, caveira, porto e comércio. | Pago. 700 × 700 e casas sem interiores. Perde para BlueBay na circulação e na escala. |

## Peças para integrar ao relevo

- [Medieval Stronghold Spawn, Cuchufly_](https://market.phantom-node.com/post/spawn-gran-fuer-kv3i7jik) tem bandeiras brancas, fortaleza vermelha e espaço para anúncios. 103 × 112 × 95, Litematica 1.21.8. Conferir paleta em 1.21.1 e ignorar as 14 entidades.
- [Medieval castle, redrix](https://www.shulkr.com/en/schematics/Jt8QchQh9DYb/medieval-castle) tem pátio, fosso, ponte e torres em 67 × 67. O site indica três blocos de Farmer’s Delight.
- [Medieval Port, MightyEagle](https://www.minecraft-schematics.com/schematic/11907/) tem guindaste, dois navios e armazéns para a oficina. Conferir o calado dos barcos.
- [Portland](https://www.minecraft-schematics.com/schematic/7849/) inclui porto e casas mobiliadas em 118 × 114. Excluir a mina e o subterrâneo da área comercial.
- [FREE Medieval Economy Spawn, OrioniX](https://www.minecraft-schematics.com/schematic/30774/) oferece interiores e pontos para NPCs. A zona de combate destoa da área segura. O anúncio não confirma um porto.

A disponibilidade de download não comprova permissão de redistribuição. Não houve compra. A seleção final depende da autorização e da inspeção do terreno, direção, coordenadas de atracação, blocos ausentes e acessos. Manter Y=63 como primeiro ar acima do mar e preservar as quatro praias.
