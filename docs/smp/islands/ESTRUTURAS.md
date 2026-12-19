**Regra prioritária do autor · 18/12/2026 · Preservar o entorno natural.** Em todas as ilhas, usar posições específicas só excepcionalmente. Preferir locais naturalmente compatíveis com a peça. Limpar apenas as posições tridimensionais dos blocos efetivos da construção. Preservar relevo, solo, água, árvores, raízes, vegetação e decoração nos vãos e ao redor. Não raspar, nivelar nem suprimir a geração no retângulo do modelo, no chunk, nos vizinhos ou numa faixa de segurança. Se houver conflito de acesso ou sustentação, procurar outro encaixe. Verificar no jogo o contato com o terreno e a continuidade da vegetação em cada lado.

# Biblioteca comum de estruturas do SMP

**Ordem obrigatória por peça · autor, 18/12/2026 · prevalece sobre orientações anteriores.** 1) Mods instalados no modpack → 2) biblioteca dos oito acervos de estruturas de mods → 3) biblioteca de schematics baixados pelo autor em `F:/Structure Pack` → 4) somente schematics gratuitos, nesta ordem, Phantom Node → Minecraft Schematics → Shulkr → Bloxelizer → 5) pedir ao autor uma imagem de referência específica da peça. A cada etapa comparar em 3D com a referência, função, escala, acabamento, interior e terreno. Se nada for suficientemente parecido e bom, avançar à próxima fonte, sem aceitar uma peça inferior só porque existe. Registrar buscas e descartes na ficha. Esgotados os quatro sites, informar ao autor a ilha, a peça, a função, as dimensões e o que faltou. Aguardar a imagem e então replicar exatamente a peça mostrada, apenas para esse pedido. Avançar nas demais enquanto aguarda. GPT Image não substitui a imagem enviada pelo autor. Sem compra, improviso ou dispensa de QA.

**GPT Image e ocupação · 18/12/2026.** Gerar agora referências em paralelo para as demais ilhas, inclusive enquanto Marés está em andamento. Em Marés usar as imagens do autor `porto.png` e `caveira.png`. Antes de cada geração, consultar ficha, caderno, habitantes e história. Incluir literalmente no prompt enviado ao GPT Image, preenchendo os colchetes com a decisão específica da ilha, “Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é [selvagem, de ocupação pontual ou povoada]. Mostre apenas [elementos previstos na ficha].” Para ilha selvagem, excluir cidade, vila, ruas, praça, casas e porto urbano. Destacar relevo, vegetação, fauna, grutas, água e descobertas naturais. Se houver ocupação pontual, listar somente as peças autorizadas, sem povoação ao redor. Nas povoadas indicar escala e funções próprias. Rejeitar e refazer qualquer imagem que invente urbanização. Registrar o prompt preenchido e a decisão na ficha.

## Atualização do acervo

O comando de uma ilha compara tamanho e data dos arquivos com o último índice, inclusive regiões dos mundos Java. Ao atualizar, o leitor registra as entradas em F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/structure-pack.json e mantém o catálogo dos mods separado. Use --force quando um arquivo puder ter sido substituído mantendo tamanho e data. Nenhum original é modificado. Prévias de mundos são amostras, as de volumes gigantes têm redução indicada. Arquivos sem prévia ficam no filtro Sem vista até receberem inspeção própria.

O pedido de 18/12 inclui o [Bloxelizer](https://bloxelizer.com/schematics). Pesquisar o tema em português e inglês e por atividades e formas relacionadas. Comparar escala real, versão, autor e planta do material gratuito com o destino e os arquivos locais. Verificar coincidências de nome, conteúdo e variantes antes de importar. Não baixar outra cópia se a peça adequada já estiver na biblioteca. Exemplo confirmado na ficha do Coliseu.

**Biblioteca do autor · 18/12/2026.** Antes de cada ilha, inclusive ao retomá-la, conferir recursivamente `F:\Structure Pack`. O autor acrescenta arquivos continuamente. Atualizar com `python tools/smp_structure_pack.py`, abrir **Structure Pack · último lote** e depois **Structure Pack** no [catálogo local](file:///F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/index.html) e comparar as novidades em 3D com a ficha e o destino. Procurar primeiro nos mods instalados, depois nos oito acervos, nas construções prontas da pasta e nos sites gratuitos conforme ESTRUTURAS.md. Incluir [Bloxelizer](https://bloxelizer.com/schematics) na pesquisa de schematics gratuitos após Phantom Node, Minecraft Schematics e Shulkr. Conferir também a página original dos arquivos do Bloxelizer que já estiverem na pasta. Registrar na ficha os caminhos relativos, origem e permissões conhecidas, adequação e descartes. Preservar os arquivos do autor. Não ativar pacotes, carregar mundos da pasta, construir substitutos ou presumir licença de redistribuição. Havendo lacunas, registrá-las e prosseguir a pesquisa.

**Geração natural obrigatória.** A direção visual é um mundo cinematográfico de piratas inspirado em One Piece, com silhuetas reconhecíveis do convés, paisagens em camadas e surpresas pelo caminho. Nunca repetir praças, mesmo que pertençam a mod. A exceção para peças de vila de mod não autoriza copiar o conjunto. Escolher entre TODAS as estruturas do modpack após inspeção 3D. Ruínas, placas apontando para vilas reais e mansões são exemplos, não um catálogo fechado. Respeitar a proibição de abandono na capital. Definir em dados a seleção e os critérios de terreno de cada ilha. Variar por seed, costa, vegetação, relevo, distâncias e acesso, sem coordenadas fixas. Em cada única deve aparecer uma ocorrência de cada estrutura escolhida. Procurar alternativas de posição até obter implantação válida. Reprovar qualquer ausência ou duplicata. Verificar no mundo, pois uma reserva ou um registro isolado não prova que a estrutura ficou inteira.

Rodar `python tools/smp_structure_views.py` após alterações nos JARs. Consultar F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/index.html e catalogo.json. Comparar os dois ângulos, conferir variantes, ocupação e procedência. O hash elimina cópias binárias. Verificar também versões, rotações e aliases. Ver em 3D os conjuntos montados no cliente descartável, com Just Enough Structures quando necessário. Revisar interiores, saque, geração de entidades e rotas. Um conector jigsaw sozinho não representa a construção. Seguir a ordem obrigatória por peça acima, sem pular os acervos ou a biblioteca do autor.

Vale para **todas as ilhas e todos os reinos**. O autor pediu construções existentes em terreno natural. Escolher pelas funções, clima, escala, história, permissões e desenho de cada ilha. Consultar o plano inteiro e o pedido original. Reabrir também o caderno indicado por `python tools/smp_island.py <id>`. Para os reinos, consultar [a composição de referência](../references/reino-central.png). Para toda ilha, abrir as [seis paisagens enviadas pelo autor](../qa/reports/QA_MONTANHAS.md).

## Ordem de escolha

**Reutilização e identidade.** Seguir a ordem obrigatória por peça acima. A única exceção à proibição de reutilizar estruturas é uma peça de vila já existente em mod. Não repetir a planta da vila, nem disfarçar cópias por rotação, cor ou troca de bioma.

1. Conferir o [inventário](../references/mod-research/structures.csv) por função, silhueta, tamanho e interior. Verificar se o arquivo pertence mesmo ao mod. Conferir a origem das peças dos [oito acervos](../references/mod-research/island-packs.csv). Conferir depois os downloads do autor em `F:/Structure Pack`. Um datapack não é uma vila de mod.
2. Se as três bibliotecas anteriores não oferecerem uma peça adequada, pesquisar schematics gratuitos em [Phantom Node](https://market.phantom-node.com/explore?q=lobby), [Minecraft Schematics](https://www.minecraft-schematics.com), [Shulkr](https://www.shulkr.com/en) e [Bloxelizer](https://bloxelizer.com/schematics). Se faltarem opções adequadas, solicitar a imagem ao autor. Registrar a página direta, autor, gratuidade, versão, formato, licença, dimensões, função e restrições. Não baixar executáveis nem redistribuir sem permissão. Descartar demos pagas, tutoriais e imagens sem arquivo como fontes de peças.

### Conferências em cada fonte

Auditar falhas com `python tools/smp_island_packs.py --audit`. Examinar exclusões. Não ativar geração global. Conferir o identificador de origem e o hash antes de reservar uma peça para a ilha. Uma cópia com outro nome continua ocupada. Conferir na ficha se houve uso anterior e se a exceção de vila de mod é comprovada.

- Analisar o NBT, a paleta, portas, fundações, interiores, direção, nível d’água e riscos. Se a leitura local e o cliente não bastarem, usar [Just Enough Structures](https://modrinth.com/mod/just-enough-structures) em perfil isolado para inspecionar estruturas registradas. A ferramenta é opcional. Os ZIPs privados não registram estruturas no menu do jogo.
- Ajustar a encosta e os acessos à construção escolhida. Rever cada ilha no cliente e nos mapas, incluindo bordas de chunks, raízes, lotes, luz e rotas. Atualizar a ficha, o relatório de QA e o diário também quando um teste falhar.

## Fontes escolhidas pelo autor

| Galeria | Uso a investigar | NBT base | Registros |
|---|---|---:|---:|
| [YUNG’s Bridges](https://modrinth.com/mod/yungs-bridges/gallery?g=1.21.1&l=neoforge) | Pontes de pedra e madeira ajustadas ao vão e às margens | 14 | 14 |
| [YUNG’s Extras](https://modrinth.com/mod/yungs-extras/gallery?g=1.21.1&l=neoforge) | Poços e marcos de deserto ou pântano | 62 | 62 |
| [Trek](https://modrinth.com/datapack/trek/gallery?g=1.21.1&l=neoforge) | Vilas, torres, postos e costa | 902 | 903 |
| [Explorify](https://modrinth.com/datapack/explorify/gallery?g=1.21.1&l=neoforge) | Tabernas, sinalização, acampamentos e vigias | 165 | 330 |
| [Structory](https://modrinth.com/datapack/structory/gallery?g=1.21.1&l=neoforge) | Fazendas, povoados e ruínas onde couberem | 238 | 238 |
| [Structures](https://modrinth.com/datapack/structures-mod/gallery?g=1.21.1&l=neoforge) | Cabanas, alojamentos e salões | 37 | 74 |
| [ATi Structures Vanilla](https://modrinth.com/datapack/ati-structures-vanilla-edition/gallery?g=1.21.1&l=neoforge) | Castelos, templos, torres e embarcações | 72 | 144 |
| [ChoiceTheorem’s Overhauled Village](https://modrinth.com/mod/ct-overhaul-village/gallery?g=1.21.1&l=neoforge) | Casas e oficinas por bioma, povoações em diferentes cotas inspiradas nas fotos alpina e de inverno | 2.150 | 2.161 |
| **Total** | | **3.640** | **3.926** |

Os 286 registros com `scope=review` incluem variantes antigas, caminhos opcionais e um modelo vazio. O catálogo conta entradas em diretórios de estruturas. Há ainda dois NBT legados em `source_archive` do Structures fora desses diretórios. Não há aprovação individual dos 3.640 modelos. `base` identifica o caminho de dados aceito para triagem. As colunas `external`, `flags` e `entities` ajudam a filtrar dependências e riscos.

## Reprodução na raiz do projeto

```powershell
$env:PYTHONUTF8 = "1"
python tools/smp_island_packs.py --audit
python tools/smp_island_packs.py --find mountain_alpine
python tools/smp_island_packs.py --find bridge/stone
```

Os originais verificados ficam em `build/smp-modrinth`. A auditoria gera oito ZIPs com NBT bruto em `run/config/tpirateswg/smp-structures/ilhas`, fora de `mods`, dos datapacks ativos e do JAR. Os NBT brutos ainda podem conter comandos, entidades ou inventários. Para preparar uma seleção, usar `read_model` de [smp_island_packs.py](../../../tools/smp_island_packs.py) e conferir a saída de `template` e `packed` de [smp_kingdom.py](../../../tools/smp_kingdom.py). A biblioteca de execução usa blocos visuais filtrados. Validar novamente os recursos proibidos para a ilha específica.

## Reino Central habitado

Sem ruínas, estruturas abandonadas, naufrágios, variantes quebradas ou imóveis com aparência de abandono. A regra cobre o porto e o interior. As residências CTOV selecionadas são `village/beach/house/big_1` e `village/plains/house/big_2`. Para atualizar uma biblioteca privada do Reino já existente, usar `python tools/smp_island_packs.py --residences` com numpy e nbtlib disponíveis. A preparação completa também inclui essas duas casas. A seleção não autoriza inserir moradores, saques ou regras de outros mods automaticamente.

## Identidade da ilha inteira · decisão vigente de 17/12/2026

**Destino obrigatório e direção da civilização.** Manter a estrutura de destino, a foto `-destino` e sua validação no executor. Antes de selecionar a primeira casa, abrir o modelo de destino em 3D. Extrair dele a escala dos moradores, proporções de fachada, paleta, telhados, portas, janelas, iluminação e relação com o relevo. Registrar esses elementos na ficha. Se houver civilização, aplicar essa linguagem a TODA a povoação, incluindo cada moradia, oficina, comércio, rua, porto e serviço. Variar planta, volume e detalhes conforme a função. Comparar a foto do destino lado a lado com a rua, a vila e as fachadas individuais. Se o destino parecer um anexo temático de uma vila genérica, reprovar a ilha. Essa regra não obriga a urbanizar ilhas selvagens.

- Antes de escolher modelos, traduzir nome, caderno, habitantes e escala em critérios visuais e de jogo. Justificar cada casa pelo morador, atividade, porte, silhueta, entrada e interior. Todas as casas devem ser diferentes e combinarem com o tema. A exceção para peças de vila de mod nunca autoriza clonar casas, praças ou conjuntos. Comparar fachadas e planta com a galeria antes de implementar.
- Nos Pequeninos, a foto de 17/12 reprova casas normais em duas fileiras, praça plana, árvore artificial e pomar isolado. Procurar moradias baixas, portas utilizáveis na encosta, desníveis, vegetação abundante e árvores gigantes acima delas, conforme foto 1732. No Coliseu, o edifício gigante deve constituir quase toda a ilha. Medir o vão entre arquibancada e costa. Uma arena de 64 blocos no interior de uma ilha de 1.570 reprova. Baratiê é o próprio restaurante em forma de peixe em mar aberto.
- Mapear explorações diferentes desde o desembarque. Para cada percurso, registrar o que chama atenção, o que o jogador decide e faz, como descobre outro lugar e o que ganha ou pode fazer ao voltar. Misturar descobertas pequenas e grandes com interação entre habitats. Procurar outras estruturas do modpack além dos exemplos citados. Não contar casas repetidas, tempo ocioso nem caminhada vazia como conteúdo.
- Cronometrar uma visita real de muitos minutos em sobrevivência, com liberdade de percurso, sem teleporte ou esperas de carregamento na medição. Anotar escolhas, desvios, duração ativa, atividades, recompensas realmente obtidas e trechos sem interesse. Uma sequência de fotos, três estruturas e um teste automatizado não aprovam a experiência.
