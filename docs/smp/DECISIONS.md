**Publicação da vista ao longe e fim dos restos de exemplo · 31/12/2026 · ordem do autor.** "Publica para os jogadores como atualização, e tira tudo que era placeholder tipo a opção de ver as telas finais no menu." Esclarecido depois: "placeholders que podem aparecer para jogadores".
1. **Jogador não vê ferramenta de criação.** Saíram a linha "Telas finais" da pausa, o bloco e a comida de exemplo do modelo do NeoForge e as chaves de exemplo da configuração. Estúdio e Detector de Estruturas existem só por comando (`/give`), fora da aba criativa.
2. **Comando que mexe no mundo ou fura a exploração é de administrador:** `/pirates spawn`, `/pirates gui`, `/pirates studio`, `/tpirates` e `/logpose` inteiro. Seguem abertos `/pirates diario` e `/pirates angel status`.
3. **Ficaram:** `/floodborn telas`, `/teste` e `/floodborn navios`, já restritos a administrador, e os quatro navios do porto, que são a mercadoria até o autor enviar os dele.

**Otimização geral · 24/12/2026 · pedido do autor.** Meta: 1080p com 100 quadros por segundo, ou 60 firmes, em PC com vídeo integrado e 8 GB, e servidor pago de 4 GB para o Java. Sem mudar regra, dano, saque, tempo, tamanho de ilha nem a cara do jogo.
1. **Só fica o que mediu ganho.** Provas em [OTIMIZACAO.md](qa/reports/OTIMIZACAO.md). ImmediatelyFast, Noisium e o descanso de bichos escondidos foram testados e recusados.
2. **Conserto de mod alheio é por mixin nosso**, sem tocar nem redistribuir o código deles: Quark, ProgressiveStages, Alex's Caves, Grappling Hook, Veil, AzureLib, GeckoLib, Sable e Sable Seas.
3. **Opções de vídeo em três conjuntos** (Leve, Médio, Bonito), escolhidos sozinhos só na primeira abertura; depois quem manda é a pessoa. O botão "Desempenho" fica na tela de Opções.
4. **Ondas:** o Leve usa o nível MEDIUM do Sable Seas. O LOW foi recusado porque achata o mar perto do barco.
5. **Memória pelo PC:** o atualizador escolhe 3.500, 4.500 ou 6.000 MB, nunca mais que metade, e não mexe se a pessoa trocou à mão.
6. **Java:** o atualizador põe os argumentos medidos uma única vez, só onde a pessoa não escreveu os dela. ZGC foi recusado: com 3.500 MB o jogo caiu para 2,5 quadros. Medir sempre no Java da Microsoft que o Prism usa, porque o GraalVM demora mais a aquecer e engana.
7. **Mapa pronto** é comando de operador (`/pirates preparar`). O mapa inteiro nunca foi rodado, por ordem do autor.
8. **Bichos longe** pensam em passo lento a partir de 48 blocos e mais lento a partir de 96. Quem está perto, luta, cai, queima, tem dono, leva alguém ou é chefe não muda; idade, sumiço e ovos seguem o relógio normal.
9. **Flywheel no automático** usa `flywheel:instancing` em vídeo integrado (`LightFlywheelMixin`): mesma imagem e um quarto do custo de vídeo no convés. Placa própria e escolha manual não mudam. Arquivo `-client` do pacote só entra em instalação nova, por isso a escolha está no mod.
10. **Navio grande** ficou em 52 a 54 quadros no PC de teste. Não empobrecer ondas nem velas para chegar a 60 sem o autor pedir.
11. **Estrutura gigante de mod** é lida de forma compacta (`FbTemplates`), com resultado idêntico. Não trocar o leitor sem repetir a comparação de todas (`tools/teste/estruturas/T.java`).
12. **Durante o passo da física dos navios** nada pode carregar mapa (`FbStep`). Aviso de batida novo deve ler só o que já está na memória; carregar ali trava o servidor para sempre.
13. **Contas pesadas de rota** nascem em segundo plano; o tique do jogador só usa o que já está pronto.


**Mundo vivo: gente, missões, clima local, mares, pesca, mapas e atmosfera · decisão do autor · 23/12/2026.** Vale em mundo SMP novo (`islets: true`).
1. **Missões** não aparecem mais no chat nem ao pisar na ilha. A pessoa as encontra ao conversar, entrar em uma construção ou por um acontecimento. Surgem na tela com animação e ficam em um cartão no canto superior até o fim. A recompensa é outra, anunciada junto do pedido, e **nunca é dica de tesouro**. A HUD de missões completa vem depois, com o horizonte.
2. **Tesouro se acha por mapa perdido**, na própria ilha ou em outra. O mapa usa o Pirate Maps do autor.
3. **Gente no lugar de aldeões**, com as mesmas funções, conversa cinematográfica na linguagem do Reel and Ripple e skins que combinem com o ofício.
4. **Clima local**: chove em uma região e na vizinha não. O Sable Seas muda com o tempo do lugar. Aurora, eclipse solar que muda a luz, estrelas cadentes e outros, todos muito bonitos.
5. **Mares**: Salmoura normal, Larimar e Heliotrópio agitados, polos muito agitados, com ondas gigantes e vento forte.
6. **Atmosfera**: sons de bichos onde eles estariam e música por lugar, com faixas do jogo ou livres da internet, nunca sons criados do zero. Vento e mar continuam no Sable Seas.
7. **Colher com clique e destaque de itens** em versão própria, sem instalar os mods.
8. Mods que devem estar no pack: Sable Seas 0.4.0, Pirate Maps, Reel and Ripple, Cinematic Interaction e Cinematic Delight.


**Plano vigente Céu, Inferno, Angel Pieces e Travessia · decisão do autor · 20–21/12/2026 (prevalece sobre rascunhos antigos de Céu/Inferno).**
1. **Mesmo Overworld deslocado (`X = -96.000` Inferno, `X = +96.000` Céu):** gera como regiões/biomas próprios no mesmo `ServerLevel` do Overworld para evitar sombra das ilhas flutuantes no chão, manter chunks vazios 100% descarregados e compatibilizar com `SmpTransit`.
2. **Inferno em escala média (`R = 13.500`, `5` anéis de `2.700` blocos) alinhado sob `ilha_do_vulcao`:** `ilha_do_vulcao` fica na linha 2 de Heliotrópio (`Z ≈ 17.640`); a boca do **Rio de Lava Reto** (`112` blocos livres) nasce exatamente em `(volcanoX - 96.000, volcanoZ)` e segue reto para o norte até a bacia do Núcleo em `(volcanoX - 96.000, volcanoZ - 13.500)`.
3. **1 bioma real por anel + Núcleo exclusivo do Boss:** os 4 anéis externos (`Luxúria`, `Flegetonte`, `Cemitério`, `Limbo`) têm **1 bioma fixo**, mobs nativos e estruturas comuns de Nether; **apenas o Núcleo** tem a estrutura monumental principal (**Burning Arena** do `L_Ender's Cataclysm` + **`cataclysm:ignis`**) dropando a *Angel Piece* real **`tpirateswg:asa_das_cinzas`**.
4. **Céu em 3 mares (`Mar Claro`, `Mar Branco`, `Afrodite`) com clusters regionais por bioma e pontos de referência jogáveis:** biomas repetíveis ficam **agrupados em uma única região próxima entre si** (13 arquipélagos regionais de 5–6 ilhas vizinhas, sem espalhar o mesmo bioma pelo mapa), somados a **16 pontos de referência jogáveis** (`porto_celeste`, `ilha_dos_aeronautas`, `ilha_rosquinha`, `cidade_dourada_celeste`, `inicio_do_arco_iris`, `ilha_do_deus_do_mar_claro`, `ilha_da_lua`, `arena_celestial`, `arena_glacial`, `ilha_das_baleias_voadoras`, `estaleiro_das_nuvens`, `ilha_do_deus_do_mar_branco`, `final_do_arco_iris`, `ilha_dos_anjos_biblicos`, `ilha_do_deus_de_afrodite` com `asa_da_ascensao`, `prisao_da_divindade`).
5. **4 Angel Pieces reais + Travessia funcional + Comandos:** `SmpAngelPieces.java` (`asa_do_silencio`, `asa_da_ruina`, `asa_da_ascensao`, `asa_das_cinzas`, `fireResistant`, `SavedData`), `SmpRealmPortal.java` (Vulcão ↔ Rio de Lava; Cachoeira/altitude ↔ Porto Celeste/Céu) e `/pirates tp` / `/pirates angel`.
6. **Documento completo obrigatório para trabalhadores e futuro chefe:** [`docs/smp/CEU_INFERNO_PLANO.md`](CEU_INFERNO_PLANO.md) (já implementado em `99f12de` e validado em jogo em `mqdk-client-kx0x0e9n`).

**Operação Flash Superfície (Larimar, Heliotrópio, Américio e Selênio) · decisão vigente do autor · 20/12/2026.**
1. **Escopo:** concluir o restante inteiro da superfície (**Larimar, Heliotrópio, Polo Américio e Polo Selênio**), **desconsiderando `ilha_real_larimar` e `ilha_real_heliotropio`** (demorariam demais). Total ativo: **109 ilhas** (91 únicas + 18 repetíveis `bioma_*`).
2. **Distribuição e rebalanceamento:** `ilha-06` fica exclusivamente com todas as **18 ilhas não-únicas (repetíveis)** de Larimar e Heliotrópio; `ilha-01`..`ilha-05` dividem as **91 ilhas únicas** (18/18/18/18/19). Sempre que qualquer trabalhador ficar totalmente livre, transferir ilhas dos trabalhadores mais carregados para ele.
3. **Escala maior:** ilhas de Larimar e Heliotrópio são maiores e mais desafiadoras (diâmetro 1.500–2.100 blocos), e as dos Polos Américio e Selênio são ainda maiores (2.000–2.700+ blocos).
4. **Referências e estruturas próprias:** gerar referências pelo **Flow MCP**; permitir estruturas próprias (ex.: geradores Python → NBT) **somente quando necessário e realmente bonitas e cinematográficas**, sem perder tempo. Manter zero ajustes finos, proteção obrigatória contra árvores dentro de estruturas (`SmpOuterSeas` + `beforeVegetation` + `SmpOutpostGuard`) e muitas estruturas aleatórias interessantes. Ver mapa completo em `docs/smp/coordenacao/SUPERFICIE_OPERACAO_FLASH.md`.

**Operação Flash · decisão vigente do autor · 20/12/2026 (prevalece sobre ajustes finos anteriores).**
1. **ZERO ajustes finos.** Não perder tempo ajustando pequenos detalhes; se algo menor ficar imperfeito, fica assim.
2. **Única correção técnica obrigatória de conflito:** árvores e vegetação NUNCA podem nascer dentro de estruturas (`beforeVegetation` + `SmpOutpostGuard` ou proteção equivalente).
3. **Fidelidade integral à foto de referência e à ficha (sem mini-versões):** a ilha precisa entregar em escala cheia o formato, a arquitetura principal e a natureza/bioma da referência e da ficha.
4. **Muitas coisas para fazer:** distribuir muitas estruturas aleatórias interessantes (mods instalados, 8 acervos e `F:/Structure Pack`), coerentes com o tema/bioma e protegidas contra árvores.
5. **Somente trabalhadores Codex (`ilha-01`..`ilha-06`) — swarm encerrado.** Prazo absoluto de **1 hora** para todas as contas entregarem suas ilhas atribuídas.
6. **`ilha-06` exclusiva para as ilhas não-únicas (repetíveis de bioma) de Salmoura:** cada perfil usa um bioma real de mod já instalado (`preferred` em `smp.json`), aparece várias vezes no mar (`repeatable: true`), mantém suas particularidades de animais/minérios/caverna do plano mestre e ganha variedade rica de estruturas aleatórias compatíveis por ocorrência. Ver mapa completo em `docs/smp/coordenacao/SALMOURA_OPERACAO_FLASH.md`.

**Prioridade do autor · 19/12/2026 · Todas as ilhas primeiro.** Concluir a construção e o acabamento cinematográfico e agradável de TODAS as ilhas antes de retomar pequenas funcionalidades e seus testes de sobrevivência. A construção completa inclui geração de estruturas, interiores, acessos, segredos, descobertas, atividades próprias e motivos para explorar e voltar. Tudo isso é prioridade agora. Adiar só extras como a recompensa da luneta e os detalhes da moagem. O autor exige que as ilhas fiquem EXATAMENTE iguais às referências. Conferir lado a lado no jogo, com ângulo e luz correspondentes, a composição, a silhueta, as proporções, o relevo, a arquitetura, a vegetação e a água. Registrar divergências e manter a aprovação visual pendente enquanto houver diferenças. Preservar o entorno natural. Implementar a identidade de jogo definida na ficha. Consultar a fila adiada em docs/smp/qa/reports/QA_SALMOURA_ATIVIDADES.md.

**Lote conduzido pelo agente principal · 18/12/2026.** Por padrão trabalhar sozinho para preservar a cota Plus, sem convocar subagentes automaticamente. Preparar referências e implementar várias ilhas por rodada, avançando nas próximas enquanto o cliente descartável executa o QA. O principal reúne todas as ilhas com mudanças elegíveis no mesmo lote, faz pessoalmente a conferência no jogo, compara cada captura com as referências e corrige as diferenças. Só usar subagentes se o autor voltar a solicitá-los. Nesse caso, preferir Terra quando disponível, atribuir uma ilha inteira por responsável, da pesquisa à implementação e às correções, e reservar imagens, integração, QA em lote e avaliação visual ao principal. Devolver os achados a todos os responsáveis de uma vez, separados por ID. Nenhum subagente deve iniciar testes no jogo. Não estimar consumo de cota sem dados. **Critério de entrega dos subagentes.** Definir antes do início o resultado observável, arquivos permitidos, evidência exigida e verificação mínima. Cada subagente deve executar, inspecionar a própria mudança, verificar, corrigir falhas e prosseguir até completar a tarefa. Não encerrar apenas com plano, diagnóstico preliminar, decisão técnica pendente ou sugestão de pesquisa que possa executar. Em bloqueio concreto, avisar o principal durante a execução, indicar tentativas e evidência e avançar a parte independente. O principal confere o resultado nos arquivos e nos testes, devolve pendências com critérios precisos e assume a correção se necessário. Uma resposta de encerramento do agente não comprova entrega.

**Identidade obrigatória.** Antes de selecionar peças, definir para cada ilha uma experiência que dependa do lugar, com pista, escolha, ação, consequência e motivo para voltar. Se trocar o nome ou o monumento e a experiência continuar servindo para outra ilha, refazer. Preservar as ilhas selvagens.

**GPT Image e ocupação · 18/12/2026.** Gerar agora referências em paralelo para as demais ilhas, inclusive enquanto Marés está em andamento. Em Marés usar as imagens do autor `porto.png` e `caveira.png`. Antes de cada geração, consultar ficha, caderno, habitantes e história. Incluir literalmente no prompt enviado ao GPT Image, preenchendo os colchetes com a decisão específica da ilha, “Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é [selvagem, de ocupação pontual ou povoada]. Mostre apenas [elementos previstos na ficha].” Para ilha selvagem, excluir cidade, vila, ruas, praça, casas e porto urbano. Destacar relevo, vegetação, fauna, grutas, água e descobertas naturais. Se houver ocupação pontual, listar somente as peças autorizadas, sem povoação ao redor. Nas povoadas indicar escala e funções próprias. Rejeitar e refazer qualquer imagem que invente urbanização. Registrar o prompt preenchido e a decisão na ficha.

**Regra prioritária do autor · 18/12/2026 · Preservar o entorno natural.** Em todas as ilhas, usar posições específicas só excepcionalmente. Preferir locais naturalmente compatíveis com a peça. Limpar apenas as posições tridimensionais dos blocos efetivos da construção. Preservar relevo, solo, água, árvores, raízes, vegetação e decoração nos vãos e ao redor. Não raspar, nivelar nem suprimir a geração no retângulo do modelo, no chunk, nos vizinhos ou numa faixa de segurança. Se houver conflito de acesso ou sustentação, procurar outro encaixe. Verificar no jogo o contato com o terreno e a continuidade da vegetação em cada lado.

> Quando for colocar alguma construção em local especifico (que nao era pra acontecer muito em todas as ilhas, mas tudo bem), não limpe todo o local em volta pra colocar aquela construção. Deixe tudo natural, apenas com o local dos blocos da construção limpos.

# Decisões confirmadas

**Ordem obrigatória por peça · autor, 18/12/2026 · prevalece sobre orientações anteriores.** 1) Mods instalados no modpack → 2) biblioteca dos oito acervos de estruturas de mods → 3) biblioteca de schematics baixados pelo autor em `F:/Structure Pack` → 4) somente schematics gratuitos, nesta ordem, Phantom Node → Minecraft Schematics → Shulkr → Bloxelizer → 5) pedir ao autor uma imagem de referência específica da peça. A cada etapa comparar em 3D com a referência, função, escala, acabamento, interior e terreno. Se nada for suficientemente parecido e bom, avançar à próxima fonte, sem aceitar uma peça inferior só porque existe. Registrar buscas e descartes na ficha. Esgotados os quatro sites, informar ao autor a ilha, a peça, a função, as dimensões e o que faltou. Aguardar a imagem e então replicar exatamente a peça mostrada, apenas para esse pedido. Avançar nas demais enquanto aguarda. GPT Image não substitui a imagem enviada pelo autor. Sem compra, improviso ou dispensa de QA.

**Regra prioritária do autor · 18/12/2026** — “Nunca repetir testes de ilhas anteriores se você não tiver mudado nada nelas.”

Antes de iniciar um teste, consultar PROGRESS.md, a ficha e as evidências por ID. Reaproveitar os resultados existentes e retirar do lote toda ilha sem mudança efetiva. Trocar de IA, de seed ou de rodada, editar documentação, galeria, câmera ou verificador não é uma alteração da ilha. Se uma mudança compartilhada afetar o jogo naquela ilha, registrar o efeito concreto por ID. Testar apenas o que mudou e as verificações inéditas necessárias para essa mudança, sem repetir as já cobertas. Registrar a mudança e o resultado. Usar o tempo poupado nas próximas ilhas, com meta mínima de 10 por hora, sem contar retestes como entregas.

**Retomada de 18/12.** O autor reiterou todas as ilhas antes do LOD e a continuidade pela seção 20, começando pelo ensaio pendente. Os dois compartilhamentos cx_6b25402e… e cx_6b2540aa… têm o mesmo texto. Manter a foto do destino e avaliar a povoação pela linguagem da estrutura. Aberturas locais para passagem e o tempo pessoal da corrida são escolhas de implementação em teste, sem aprovação do autor.

**Biblioteca do autor · 18/12/2026.** Antes de cada ilha, inclusive ao retomá-la, conferir recursivamente `F:\Structure Pack`. O autor acrescenta arquivos continuamente. Atualizar com `python tools/smp_structure_pack.py`, abrir o filtro Structure Pack no [catálogo local](file:///F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/index.html) e comparar as novidades em 3D com a ficha e o destino. Procurar primeiro nos mods instalados, depois nos oito acervos, nas construções prontas da pasta e nos sites gratuitos conforme ESTRUTURAS.md. Incluir [Bloxelizer](https://bloxelizer.com/schematics) na pesquisa de schematics gratuitos após Phantom Node, Minecraft Schematics e Shulkr. Conferir também a página original dos arquivos do Bloxelizer que já estiverem na pasta. Registrar na ficha os caminhos relativos, origem e permissões conhecidas, adequação e descartes. Preservar os arquivos do autor. Não ativar pacotes, carregar mundos da pasta, construir substitutos ou presumir licença de redistribuição. Havendo lacunas, registrá-las e prosseguir a pesquisa.

**Tema e criatividade · 17/12/2026.** O autor pede que a seleção considere todas as estruturas disponíveis. Interpretar as pistas da ilha, comparar propostas de composição e de exploração e deixar descobertas do acervo influírem na escolha. O destino continua obrigatório e orienta toda civilização presente. Ver [método da skill](../../.agents/skills/pirates-islands/references/tema.md).

**Geração natural obrigatória.** A direção visual é um mundo cinematográfico de piratas inspirado em One Piece, com silhuetas reconhecíveis do convés, paisagens em camadas e surpresas pelo caminho. Nunca repetir praças, mesmo que pertençam a mod. A exceção para peças de vila de mod não autoriza copiar o conjunto. Escolher entre TODAS as estruturas do modpack após inspeção 3D. Ruínas, placas apontando para vilas reais e mansões são exemplos, não um catálogo fechado. Respeitar a proibição de abandono na capital. Definir em dados a seleção e os critérios de terreno de cada ilha. Variar por seed, costa, vegetação, relevo, distâncias e acesso, sem coordenadas fixas. Em cada única deve aparecer uma ocorrência de cada estrutura escolhida. Procurar alternativas de posição até obter implantação válida. Reprovar qualquer ausência ou duplicata. Verificar no mundo, pois uma reserva ou um registro isolado não prova que a estrutura ficou inteira.

**Reutilização e identidade.** Seguir a ordem obrigatória por peça acima. A única exceção à proibição de reutilizar estruturas é uma peça de vila já existente em mod. Não repetir a planta da vila, nem disfarçar cópias por rotação, cor ou troca de bioma.

Pesquisar e abrir referências cinematográficas de Minecraft específicas antes de cada ilha. Registrar fonte e decisões na ficha. Comparar a chegada pelo mar, a silhueta, a paisagem a pé e à noite com as referências e com outras ilhas da galeria. Variar por seed a posição dos núcleos conforme encostas, água e acessos, inclusive fora do centro. Distribuir muitas estruturas, flora, espécies e atividades próprias por habitat. Uma vila repetida com um monumento diferente reprova. Baratiê exige o restaurante flutuante em forma de peixe, cercado de mar aberto, sem ilha de terra. Circo, Palhaços e Coliseu exigem conjuntos prontos distintos.

## Ordem de produção · 17/12/2026

O autor pediu que o trabalho de LOD (representação de terreno distante) fique para **depois de concluir todas as ilhas**. Preservar o protótipo e as evidências da etapa 09. Não fazer novas rodadas de ajuste do horizonte nem usar a visibilidade distante como condição para avançar na produção das ilhas. Continuar a verificar litoral, acessos, construções e vistas normais em 3D.

## Continuidade e MQDK · 17/12/2026

Consultar PROGRESS.md antes de iniciar cada tarefa. Reaproveitar as evidências existentes. Não refazer entregas nem repetir testes concluídos sem uma alteração, falha ou hipótese nova que justifique a rodada. Atualizar o diário a cada ação de trabalho.

O autor reafirmou o uso das [skills do MQDK](https://github.com/toinsql/mqdk-agent-skills) na implementação e nos testes. Ler integralmente as conversas indicadas e conferir o trabalho já executado no disco antes de retomar o último passo. Prosseguir pela seção 20 do plano. O [prompt reutilizável](PROMPT_RETOMADA.md) aceita vários links. O [guia técnico](NEXT_AGENT_PROMPT.md) registra a etapa em curso.

## Direção cinematográfica de todas as ilhas · 17/12/2026

Antes de fazer cada ilha, pesquisar imagens cinematográficas de Minecraft específicas para o tema, o relevo e o bioma dela. Abrir as imagens e registrar na ficha os links e o que cada referência ajudou a decidir. O autor acrescentou as falésias floridas com arcos naturais e o vale de coníferas com rio sinuoso como exemplos de composições diferentes.

O autor quer geração cinematográfica em cada ilha, das menores praias aos grandes reinos. Montanhas gigantes são uma possibilidade onde combinarem com a identidade da ilha. Trabalhar silhueta, profundidade, contraste, vegetação e a descoberta gradual do cenário ao navegar e caminhar. Usar os biomas dos mods para enriquecer a composição dentro das restrições locais. Conferir as [seis imagens e os critérios de inspeção](qa/reports/QA_MONTANHAS.md) a cada retomada.

## Biblioteca comum de todas as ilhas · 17/12/2026

O autor escolheu YUNG’s Bridges, YUNG’s Extras, Trek, Explorify, Structory, Structures e ATi Structures Vanilla como fontes de peças. Usar também ChoiceTheorem’s Overhauled Village (CTOV) e suas imagens para compor povoações conforme o relevo. Vale para todo o atlas, inclusive os próximos reinos. Cada ilha recebe apenas o que fizer sentido para ela. Preferir os dados dos modelos e preservar o controle da geração pelo SMP. Usar Just Enough Structures para análise se a inspeção local não bastar. Ver [guia comum](islands/ESTRUTURAS.md).

Se a sessão anterior não tiver concluído a coleta, conferir as oito fontes, baixar os arquivos ausentes e revisar o que ficou de fora. Só se faltar uma construção adequada no modpack e nas bibliotecas, consultar as opções gratuitas de [Phantom Node Marketplace](https://market.phantom-node.com/explore?q=lobby), [Minecraft Schematics](https://www.minecraft-schematics.com), [Shulkr](https://www.shulkr.com/en) e [Bloxelizer](https://bloxelizer.com/schematics). Essa ordem vale para todas as ilhas.

Ilha Central e Reino Central são o mesmo lugar. É um reino habitado. Excluir ruínas, destroços, imóveis abandonados e variantes degradadas, inclusive no porto. Manter os interiores utilizáveis, a iluminação, os caminhos e a aparência de lugar cuidado. A seção 8.1 prevê cidadãos personalizados numa fase posterior.

## Demais decisões do SMP

- Preset adicional somente para mundos novos. Mar em Y=63, grade base de 750 e passos de 1.500/2.250. Preservar Natural e Clássico.
- Até nove jogadores, várias semanas sem datas de liberação. Restringir origem de recursos, liberar trocas, transporte e processamento.
- Quatro Angel Pieces únicas. Portadores diferentes podem reuni-las. Devolver as perdidas ao santuário de origem. A duração de 72 horas é proposta do plano.
- Priorizar a continuidade dos navios Sable. Regiões isoladas no mesmo mundo com altitude virtual são aceitáveis.
- Três mares celestes. Cinco anéis infernais. Excluir Ice and Fire.

### Ocorrência e distância entre ilhas

- Cada marco com identidade própria ocupa uma posição exclusiva no mapa inteiro por seed. A Rosquinha e a Árvore da Vida são exemplos. O Reino Central é fixo. O grupo dos Náufragos reserva exatamente quatro praias.
- Ilhas definidas apenas por biomas dos mods são repetíveis. Cada perfil deve aparecer pelo menos duas vezes no mar permitido, com suas próprias listas explícitas de minérios, criaturas de superfície e criaturas de caverna. Lista vazia proíbe a origem local. Continuam livres o transporte, o processamento e o comércio.
- Reservar os marcos antes de preencher as vagas. Distribuir cópias por frequência e distância, evitando vizinhas iguais e considerando também o bioma usado por marcos próximos. Se faltar espaço para as ocorrências obrigatórias, apontar o mar e a capacidade.
- Validar em 100 seeds a contagem de cada identidade, as exceções fixas, a distância mínima observada entre cópias, a estabilidade da carta e as permissões locais. Conferir a geração real com o modpack em etapa separada.


### Orientações de 17/12

- Após cada compactação de contexto, reler novamente o plano mestre inteiro, o diário e os documentos da tarefa antes de retomar. Conferir o ponto real no código e nas evidências. Ao mostrar o Reino ao autor, distinguir fotos do jogo, referências e versões anteriores.

- Em cada retomada, ler o plano inteiro. Manter o diário após cada tarefa, as decisões do autor, a ficha do que mudou, os resultados e o próximo passo em Markdown. Registrar falhas e diferenciar verificações automáticas de inspeção visual.
- Inspecionar a ilha por inteiro. Verificar encaixes, bordas de chunks, desníveis, árvores, caminhos e costa, junto das vistas em 3D. Priorizar uma paisagem natural, com relevo irregular e vegetação entre as edificações.

- Deixar Wakes de fora.
- Entregar a jangada física sem vela apoiada na areia da ilha. O lançamento requer a ação do dono no convés, agachado com o remo. Evitar deriva, entrega duplicada e perda ao reconectar.
- Reabrir o plano e as imagens do caderno por ilha. Preservar todos os nomes e separar conceitos semelhantes. Consultar [referências por nome](islands/REFERENCIAS.md).
- Dar vida a todas as ilhas, inclusive às criadas do zero, usando elementos observados nos biomas naturais de BWG, RU, BOP e outros mods. Manter a exclusividade de fauna e minérios. Lugares sem animais podem ganhar vida com vegetação, sinais de atividade, luz e ambiente.
- Usar construções prontas em todas as ilhas, de mods e mapas existentes ou dos sites indicados. Escolher zonas, orientação e limites de implantação. O relevo e a flora acompanham a seed. Não traçar quarteirões regulares ou construir casas, castelos e bancas bloco a bloco no código. Ver [seleção do Reino](islands/surface/REINO_CONSTRUCOES.md).
- Em todos os reinos, reabrir a [referência visual enviada](references/reino-central.png). Posicionar as construções existentes em cotas diferentes, seguindo enseadas e encostas. Conferir em 3D vistas a pé, marítimas e aéreas. Os mods gratuitos selecionados entram como bibliotecas privadas de estruturas sem ativar seus geradores. Não comprar mapas.

### Retomada das ruas · 17/12/2026
O autor reiterou a prioridade das ilhas e a continuidade a partir da [última sessão](https://chatgpt.com/s/cx_6b2448bddba081918f086f23fb94bf82). Aproveitar inclusive execuções já encerradas e retomar o desvio a pé no Reino antes de avançar pela seção 20, respeitando as dependências.

### Serviços da capital · 17/12/2026

O autor ainda vai criar o mod do banco e deixou a funcionalidade do estaleiro para depois. Manter os prédios, as passagens e a atracação. Esses dois sistemas não bloqueiam a etapa 09. O autor autorizou implementar o comércio já, independente do novo sistema de NPCs, que ainda não foi iniciado.

### Retomada de 17/12/2026

O autor reiterou que se deve concluir primeiro os ensaios iniciados, seguir a seção 20 pelas dependências e finalizar todas as ilhas antes dos ajustes de LOD. Manter os presets e usar somente mundos descartáveis.

### Revisão de interiores · 17/12/2026

O autor dispensou caminhadas longas para cada construção importada. Conferir se a geração acrescentou blocos dentro dos modelos originais, usando teleporte pontual quando necessário. Reservar os testes detalhados aos interiores modificados.

### Mods por ilha · 17/12/2026

Por orientação do autor, para as próximas ilhas usar todos os mods necessários à ilha e suas dependências ou o modpack inteiro. Antes de implementar, identificar nos JARs os provedores de blocos, entidades, biomas, estruturas e mecânicas. No cliente descartável, registrar as versões efetivamente carregadas e conferir o conteúdo na geração. Uma execução com substitutos vanilla não comprova a presença dos recursos dos mods.

No ambiente anterior de desenvolvimento com NeoForge 21.1.248, os JARs locais de Better Lib e Quark declaram mínimo 21.1.252, Music Regions 21.1.255, Let Me Despawn e Almanac 21.1.262, Curios 21.1.265. Os requisitos foram lidos nos seis META-INF/neoforge.mods.toml. Verificar as versões novamente se o pacote ou o ambiente mudar. Isso não descreve a instalação externa do jogador.

### NeoForge do projeto · 17/12/2026

O autor pediu atualizar o NeoForge após conferir os requisitos dos seis JARs acima. A versão ativa passa de 21.1.248 para [21.1.265](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.265/), mínimo comum declarado. Mantidos Minecraft 1.21.1, Java 21, os presets e os JARs instalados. Registros anteriores na 21.1.248 continuam históricos.

### Pacote e chegada · 17/12/2026

O autor pediu testar juntos os 223 JARs do inventário antes de continuar até o fim da etapa 10. Nas demais ilhas, carregar o conjunto necessário com dependências ou o pacote completo. Manter LOD adiado.

Após este ensaio completo, o autor prefere somente os mods necessários em cada ilha e as respectivas dependências, incluindo estruturas, geração, biomas, blocos e fauna pertinentes. Não repetir os 223 por padrão.

### Mar de Salmoura · 17/12/2026

Continuar até terminar todas as ilhas de Salmoura. O autor confirmou que a Ilha do Vulcão pertence a Heliotrópio. Seção 6 do plano e preset já a colocam em Heliotrópio. A ordem de produção da etapa 12 não muda sua região.

O autor pediu lotes de dez ilhas antes dos testes, mínimo de fotos e arquivos no disco F. Guardar mundos, logs, material de inspeção e entregas em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura. Manter código e diário no repositório e replicar os arquivos da entrega em F.

O autor pediu comparar modelos e nomes no Studio, criar galeria e instalar Naturalist e Critters and Companions. Instalação local dos dois em run/mods, sem substituir os 223 JARs. Reservar rato à Ilha do Queijo e panda-vermelho à ilha correspondente, sem liberar outras espécies por automatismo.

### Continuidade do lote 01 · 17/12/2026

O autor reiterou a leitura integral do plano, do diário, da conversa e da documentação antes de continuar. Consultar também as 110 notas do pedido. As notas 73 e 74 separam Violão e Música. Manter os dois IDs enquanto se confere a atribuição da silhueta na seção 10.

### Biomas vivos como base · 17/12/2026

O autor quer partir dos biomas existentes de Oh The Biomes We've Gone, Regions Unexplored e Biomes O' Plenty, com apenas os acréscimos essenciais para cada tema. Preservar a decoração natural, as permissões locais e a identidade do caderno. O compartilhamento cx_6b246e5cd2ac8191b53d332c95b344ab confirma a instalação de Naturalist e Critters and Companions. O quarto provedor de biomas não está identificado nesse histórico.

O autor dispensou procurar ou instalar um quarto pacote se não existir outro no modpack. A inspeção local encontrou uma opção terrestre adicional, luminousworld:auburn_forest, do Luminous Overworld. Incluída no índice para ilhas compatíveis. Conservar os biomas que já correspondem às dez fichas.

### Identidade e utilidade das ilhas · 17/12/2026

O autor rejeitou os espaços vazios, caminhos sem destino e trios de construções pequenas isoladas. Conservar o ambiente vivo do bioma instalado, distribuir peças compatíveis com a paisagem e dar um motivo jogável a cada marco. Conferir o interior do Coco e do Queijo e usar materiais colhíveis próprios.
Atualização do autor em 17/12/2026. Manter os materiais provisórios, inclusive o concreto. Adiar Coco e Queijo, incluindo as vistorias internas. Essa decisão substitui a proposta de novos blocos.
O autor exige vila completa quando houver ocupação central. Eliminar trios de casas isoladas. Preservar ambientes naturais quando não couber vila.
Toda ilha deve incentivar a navegação. Marcos únicos preservam identidade, função e beleza próprias sobre terreno natural. Nas repetíveis, variar o cenário por seed e por cópia, mantendo em todas as ocorrências o diferencial daquele bioma.

Por solicitação do autor, atualizar [a lista de ilhas a revisitar](islands/REPAGINACOES.md) após cada lote. Coco e Queijo adiados. Na Música, reservar efeitos especiais para uma fase futura.

## 17/12 · Fauna, exploração e capturas
Escolher os animais pelo interesse em permanecer em cada ilha. Prever estruturas próprias do ambiente também fora das vilas, distribuídas conforme o terreno e a seed em todas as ilhas, respeitando exceções explícitas como o bloco único da Preguiça. Manter capturas de todas as ilhas e produzir as seguintes enquanto o cliente trabalha. Registrar separadamente evidência antiga, atual e pendente.
- Escala desejada pelo autor para novas ilhas de 600 a 2.500 blocos de diâmetro conforme o perfil, com exceções pequenas. Ampliar os mares junto. Medidas sugeridas em WORLD_ARCHITECTURE ainda não aprovadas nem aplicadas. Preservar saves e presets.
- SUBSTITUI A ESCALA ANTERIOR · Somar 400 a todos os limites. Diâmetros de 1.000–1.400, 1.400–2.000 e 2.000–2.900. Ampliar mares proporcionalmente. Fator adotado de 1,4 sobre a proposta. Usar mapa superior e fotos de perto em vez de exigir uma captura aérea distante.
- O autor pediu uma skill contínua para todas as ilhas. Manter .agents/skills/pirates-islands com os aprendizados das visitas. As únicas precisam ser reconhecíveis pelo conjunto de habitats, estruturas, variedade de fauna e flora e atividades distribuídas na ilha inteira.


### Diversidade por habitat · 17/12/2026

Em todas as ilhas, distribuir várias estruturas, flora, espécies compatíveis e atividades que sustentem a visita. Separar de fato os mobs da superfície e das cavernas. Nas únicas, o autor pede 5× mais conteúdo. Como critério de trabalho, comparar a diversidade de descobertas jogáveis com uma repetível de escala semelhante. Registrar a referência, a contagem e a diferença na ficha. Não multiplicar automaticamente a população simultânea. Consulte a skill pirates-islands e suas referências de decisões e revisão.

O mapa superior deve vir dos blocos reais do mundo em jogo. Mostrar copas, vegetação, telhados, caminhos, água e relevo. Identificar seed, rodada e cobertura. Deixar lacunas transparentes e marcar mapas parciais. Contornos matemáticos servem apenas ao diagnóstico e ficam fora da galeria.

O autor adiou o acabamento dos mapas completos e dos cortes na galeria. Priorizar agora todas as ilhas de Salmoura, sem retomar --whole-map nem LOD. Preservar mapas reais e capturas existentes.

## Identidade da ilha inteira · decisão vigente de 17/12/2026

**Destino obrigatório e direção da civilização.** Manter a estrutura de destino, a foto `-destino` e sua validação no executor. Antes de selecionar a primeira casa, abrir o modelo de destino em 3D. Extrair dele a escala dos moradores, proporções de fachada, paleta, telhados, portas, janelas, iluminação e relação com o relevo. Registrar esses elementos na ficha. Se houver civilização, aplicar essa linguagem a TODA a povoação, incluindo cada moradia, oficina, comércio, rua, porto e serviço. Variar planta, volume e detalhes conforme a função. Comparar a foto do destino lado a lado com a rua, a vila e as fachadas individuais. Se o destino parecer um anexo temático de uma vila genérica, reprovar a ilha. Essa regra não obriga a urbanizar ilhas selvagens.

- Antes de escolher modelos, traduzir nome, caderno, habitantes e escala em critérios visuais e de jogo. Justificar cada casa pelo morador, atividade, porte, silhueta, entrada e interior. Todas as casas devem ser diferentes e combinarem com o tema. A exceção para peças de vila de mod nunca autoriza clonar casas, praças ou conjuntos. Comparar fachadas e planta com a galeria antes de implementar.
- Nos Pequeninos, a foto de 17/12 reprova casas normais em duas fileiras, praça plana, árvore artificial e pomar isolado. Procurar moradias baixas, portas utilizáveis na encosta, desníveis, vegetação abundante e árvores gigantes acima delas, conforme foto 1732. No Coliseu, o edifício gigante deve constituir quase toda a ilha. Medir o vão entre arquibancada e costa. Uma arena de 64 blocos no interior de uma ilha de 1.570 reprova. Baratiê é o próprio restaurante em forma de peixe em mar aberto.
- Mapear explorações diferentes desde o desembarque. Para cada percurso, registrar o que chama atenção, o que o jogador decide e faz, como descobre outro lugar e o que ganha ou pode fazer ao voltar. Misturar descobertas pequenas e grandes com interação entre habitats. Procurar outras estruturas do modpack além dos exemplos citados. Não contar casas repetidas, tempo ocioso nem caminhada vazia como conteúdo.
- Cronometrar uma visita real de muitos minutos em sobrevivência, com liberdade de percurso, sem teleporte ou esperas de carregamento na medição. Anotar escolhas, desvios, duração ativa, atividades, recompensas realmente obtidas e trechos sem interesse. Uma sequência de fotos, três estruturas e um teste automatizado não aprovam a experiência.

## Retomada · 18/12/2026

Autor reiterou a prioridade de terminar as ilhas antes de LOD e aproveitar rodadas concluídas. As sete capturas documentam a sessão interrompida na conferência de Salmoura. Preservar os originais e os presets.

### Ordem reafirmada em 18/12

Concluir todas as ilhas de Salmoura antes das etapas seguintes da seção 20. Adiar o LOD até concluir todas as ilhas de todos os mares.

### 18/12 · Reforço do autor sobre as vilas

O autor rejeitou novamente a combinação de uma vila genérica repetida com um destino de estilo diferente. Aplique a linguagem do destino a toda a povoação antes de avançar nas atividades periféricas. A Ilha Real com SQUARE está reprovada, independentemente dos testes de frota, tesouro ou acesso.

## Identidade por ilha · 18/12/2026

O autor reiterou que rejeita ilhas genéricas e a mesma vila em vários destinos. Comparar o conjunto completo com os mods instalados e os oito acervos. Se faltar construção adequada, conferir a biblioteca do autor e prosseguir nos sites gratuitos na ordem de ESTRUTURAS. A verificação de coordenadas é apenas uma proteção mínima. Uma vila com a mesma linguagem, os mesmos quarteirões e casas deslocadas continua reprovada.

## Lote máximo e padrão dos Pequeninos · 18/12/2026

O autor exige sempre o maior número possível de ilhas por vez, com meta mínima de 10 ilhas por hora, sem limitar o lote a dez. Cada ilha deve receber a mesma qualidade e o mesmo esforço criativo dos Pequeninos. Cenário bonito, vivo e cheio de estruturas prontas personalizadas para o tema. Pesquisar construções individualmente nos sites gratuitos, inclusive para funções secundárias e descobertas fora da vila. Manter a prioridade dos mods e a ordem dos acervos. Comparar no jogo a silhueta, paisagem, habitantes, serviços, interiores, iluminação e percursos. Proibido repetir a mesma vila ou trocar apenas o monumento. Avançar as demais ilhas durante o QA. Registrar por hora os IDs implementados, testados e aprovados separadamente, com evidências e déficit real. Nunca sacrificar a qualidade ou contar fichas, revisões e rodadas como novas ilhas.

## 18/12/2026 · As três coroas e a antiga corte

Salmoura tem um único reino ativo, o Reino Central. O autor esclareceu que a Ilha Real Dominada é a antiga Ilha Real de Salmoura, muito distante do centro e muito difícil. Larimar e Heliotrópio recebem uma Ilha Real cada. Ambas exigem civilizações gigantes, completas e distintas, de acordo com clima, povo e navegação de cada mar. O antigo bairro de doze prédios não atende à escala desses reinos. Não mexer em LOD antes de terminar as ilhas.

## 18/12 · Veto à vila genérica

Ver fala literal e critérios em docs/smp/PROMPT_RETOMADA.md e docs/smp/NEXT_AGENT_PROMPT.md. Exemplo reprovado em docs/smp/qa/reports/DOMINADA_REPROVADA.png. A rua, cada casa, o porto e os serviços devem pertencer ao lugar mesmo sem ver o destino. Caminhos acompanham relevo e blocos da ilha. Exigir descobertas e encontros inesperados também fora do núcleo. Identificar placeholders antes do QA.

## 18/12 · Campos de trevo

O autor quer trevos gigantes como árvores, de tamanhos e formatos variados quando possível, preservando a forma do trevo. Buscar modelos prontos nos mods, acervos e sites permitidos. A decisão veio da conversa, sem atribuição ao caderno.

Autor autorizou ampliar o modelo original de Biomes O’ Plenty em blocos naturais por conversão, sem desenhar outro trevo. Continuar a busca de modelos prontos. Exceção específica para essa conversão.
18/12/2026 · Campos de Trevo. O autor achou feio o trevo ampliado de BOP. Preservar as quatro escalas atuais provisoriamente. Apresentar schematics prontos de trevos gigantes para aprovação antes de qualquer troca.

### 18/12/2026 · Folhas dos Campos de Trevo
O autor forneceu [prancha 1](references/trevos-1.png) e [prancha 2](references/trevos-2.png) e pediu diretamente os seis trevos em blocos. Exceção específica para reproduzir essas referências, mantendo a biblioteca anterior. Em seguida reprovou a leitura visual e restringiu a revisão a “APENAS AS FOLHAS”. Preservar troncos, raízes, galhos, flores independentes, musgo, correntes, luzes e trepadeiras. Não extrapolar esta autorização para outras construções.


**Referências de qualidade do autor · 18/12/2026.** Ilha dos Pequeninos e Campos de Trevo são os dois favoritos do autor. TODAS as ilhas devem alcançar o nível de beleza e acabamento de ambas e das referências cinematográficas. Comparar escala dos habitantes, acessos e integração ao relevo com Pequeninos, silhueta, variedade e ritmo da vegetação com Campos de Trevo e profundidade, luz e chegada pelo mar com as imagens do tema. Registrar na ficha, com capturas lado a lado, o que ainda fica abaixo dessas referências. Preservar a identidade de cada ilha. A preferência não equivale a aprovação de QA. Meta mínima de 10 ilhas novas por hora, sem teto e sem contar retestes.

### 18/12 · Marés

O autor reprovou a versão anterior. Exige ilha grande com vários segredos e reprodução das duas vistas enviadas, adaptadas ao jogo. Preservar a gruta das marés. Referências em [porto](references/mares/porto.png) e [caveira](references/mares/caveira.png). Depois continuar Salmoura com as duas referências de qualidade e ao menos dez ilhas novas por hora, sem repetir ilhas inalteradas.
18/12 · O autor reiterou que Marés deve ficar EXATAMENTE igual à referência. Manter a comparação explícita de caveira.png e porto.png com as capturas reais, sem aceitar uma aproximação como conclusão.

18/12 · As capturas de retomada confirmam a preferência vigente pelo principal sozinho, com várias ilhas por rodada. A segunda entrega postal é escolha de implementação em avaliação.

19/12 · O autor reiterou a continuidade do plano completo após compactação, prioridade de Marés, Correios e Moinhos, avanço das demais durante o QA, mínimo de dez ilhas por hora, registro contínuo e veto ao reteste de ilha sem alteração.

**19/12 · Caminhos automáticos.** Nas ilhas compatíveis, gerar a implantação das estruturas e as ligações entre acessos a partir do terreno e da seed. Usar o módulo compartilhado para evitar posicionamento manual. Preservar os perfis próprios, a natureza e a verificação das rotas no jogo.

## 19/12 · Produção simultânea por conta

Cada conta trabalhadora conduz várias ilhas diferentes simultaneamente, com IDs exclusivos e meta mínima de dez ilhas novas completas por hora por conta, sem teto. Prioridade indica ordem de entrega. Avançar nas demais durante bloqueios e QA. Principal centraliza imagens, integração, conflitos, QA e avaliação visual. Sem subagentes.

## 19/12 · 14h56 · S11-1912 B/C · principal

As três trabalhadoras confirmaram B com dez IDs distintos por conta e execução simultânea. Meta individual de dez ilhas novas completas por hora, sem teto. Nenhuma entrega completa comprovada até este ponto. Os seis originais enviados pelo autor ficaram em docs/smp/references/autor-1912, com cópias conferidas byte a byte, ordens C e vínculos em cinco fichas. A Grécia segue a planta 25 × 35 e a altura 18. No Parque, a roda de cobre é única. A outra imagem orienta o circuito de madeira. No Ovo o volume 2 × 1 × 2 corresponde à base, com cobertura de palha acima. Não atribuir a outros modelos a exceção dessas referências.

## 19/12 · Conclusão por escopo · decisão do autor

Definir antes da escolha de peças o tipo, as peças, as vistas e a prova de conclusão. As 30 fichas B abrem com esses quatro itens. Uma diferença de horário do sol que não altera a leitura da composição não gera pendência. Preservar o rigor de silhueta, relevo, ocupação e luz funcional.

- Bloco único. Preguiça aprovada com um bloco de grama, água sob ele e composição isolada no mar. Contagem e vista na ficha. Sem pôr do sol obrigatório, bolhas, concha, carta, visita cronometrada ou reteste. PROGRESS 11.96 já registrava conclusão. Não contar duas vezes.
- Encaixe. Demonstrar peças e segredos previstos, quantidades, apoio, acesso e fidelidade. Serviço ou atividade somente quando previsto.
- Vila ou destino. Demonstrar chegada, percurso, núcleo, interiores, serviços e atividade central. Refinamentos de interação, contadores e recompensas extras ficam adiados.
- Em novas implantações ou falhas comprovadas, priorizar templates e pools jigsaw conforme a conexão das peças. Validar a rotação, os blocos reais, apoio, água, porta e passagem antes de aceitar. Preservar entorno e registrar seed, posição, rotação e motivo de recusa. Sem migração geral. No mesmo mundo descartável, avaliar os blocos salvos e acessos antes do parecer visual. Preservar o que passou em caso de interrupção. Usar só a cobertura necessária ao tipo.

S11-1912-03E · ilha_do_guarda_chuva · correção prioritária do autor. A formação superior deve cobrir a ilha inteira de costa a costa como na referência, inclusive longe do coreto. ik5b46rx, seed 2235, centro 22004,4475 raio 669. SmpUmbrella.grow usa raio 36 e corte 52 em torno do coreto 22134,79,4954. Reprovado. Usar a forma real da ilha por seed e margem, não um disco sobre a vila. Gerar por chunk ativo em toda a extensão, fora do filtro local de SmpRoutes.nearby. Manter vão habitável, vegetação e relevo naturais, luz, raízes, nervuras e quedas costeiras. Conferir nesta revisão a exposição à chuva da atividade. Escopo SmpUmbrella.java, ficha e patch individual dos pontos compartilhados. Provar dimensões e continuidade nos quatro quadrantes. Ver docs/smp/references/conceitos/ilha_do_guarda_chuva.png e references/autor-1912/guarda-chuva-reprovada.png. Devolver commit, medidas, compileJava e mudança. QA exclusivo da principal.

## 19/12 · 21h30 · Escopo de Salmoura

45 IDs conferidos contra o preset. Consulte `python tools/smp_coordenacao.py fila` no checkout compartilhado. Os três critérios e os quatro itens da ficha regem a distribuição. A confirmação do autor encerra Pequeninos e Coliseu. Preguiça encerrada pelo bloco único. Preservar também Reino Central e Náufragos da etapa 09, Campos de Trevo como referência e as vistorias adiadas de Queijo e Coco. A conta 03 confirmou a transferência de Cassino e Pirata. A 05 confirmou 05C. Roseirais só em conferência de evidências, fora do cliente até falha concreta e mudança efetiva.

Parcial de 21h até 21h30 desta revisão, por conta 01, 02, 03, 04 e 05. Nenhum ID novo creditado como implementado, testado completo ou aprovado nesta aplicação de critérios. Faltam 10 por conta para a meta da hora ainda aberta. Sem reteste em jogo.

## 22/12/2026 · Remake das ilhas da superfície · decisão do autor

Prevalece sobre as fichas antigas das ilhas citadas. O código fica em `SmpRemake*.java`, `SmpFarLands`, `SmpAbyss`, `SmpRainbow`, `SmpDriftIsland` e `SmpSculpt`.

- **Excluídas:** Profundezas, Mar Infinito, Refinaria Perdida, Ilha do Ouro e Ilha dos Peixes. A Ilha Móvel saiu do mapa fixo e virou um lugar que troca de posição entre Salmoura, Larimar e Heliotrópio (nunca com alguém em cima; some quando sai da vista).
- **Hora própria:** Olhos e Fantasma sempre noite, Noite Impossível sempre dia, Relógio instável (e Log Pose três vezes mais lento), polos com 5 min de dia e 5 de noite, Far Islands com 2 e 2. Nos polos os monstros nascem e atacam a qualquer hora e não queimam.
- **Far Islands:** ruído esticado como nas Far Lands, biomas e blocos misturados, placas de teleporte em sequência e o chefe da Asa da Ruína no fim. O chefe saiu do Santuário da Asa Sul.
- **Redemoinhos:** só um anel de terra com o funil; a ilha de verdade é o Reino dos Homens-Peixe, no mesmo Overworld (x=8, z=62008). Entrar sem capacete de mergulho causa dano; as colunas de bolhas são a saída. Unifica a Ilha dos Peixes.
- **Fortaleza Subaquática e Fósseis Subaquáticos:** sem ilha, em mar aberto. **Tornado e redemoinho de areia:** fenômenos que puxam o jogador, não construções.
- **Altura do Overworld:** 544 blocos (antes 384), para a montanha da Escalada, as árvores e as Far Islands. O ruído nativo continua até 319.
- **Folclore:** mod Brazil Legends 1.7.0 (Modrinth), dependência opcional.
- **Arco-íris do Céu:** faixa física desenhada por efeito visual, ligando as ilhas entre si.

## 22/12/2026 · Ilhas com motivo, mares cheios, valor por distância, tesouros e vista ao longe · decisão do autor

Tudo fica atrás de `islets: true` no atlas SMP. Mundos já criados não têm esse campo e continuam iguais. As ilhas únicas mantêm posição e raio.

- **Nada em toda parte.** Minério, bicho, monstro e estrutura só aparecem onde a lista da ilha manda. Fonte única em `tools/conteudo/*.txt`; `tools/smp_conteudo.py` gera o atlas, as tags, os níveis e os loots. Não editar os JSON gerados à mão.
- **155 ilhas repetíveis novas**, uma por bioma que faltava, nos cinco mares da superfície e nos três do céu. São menores que as antigas.
- **Os cinco mares são oceano de verdade** para o jogo e para os mods: estruturas, peixes e monstros do mar aparecem entre as ilhas. Barco comum continua flutuando neles.
- **Cada ilha única tem motivo, desafio e relíquia**, listados em `islands/MOTIVOS.md` e no fim de cada ficha. `/pirates diario` mostra o desafio.
- **Valor de 0 a 9 conforme a distância** (`SmpAtlas.Chart.grade`). Ele limita minério, estrutura e loot. O perigo crescente fica para o sistema de horizonte.
- **Loot por mar.** Todo item tem nível. O baú só entrega até o valor do lugar mais 1. Acima disso, 1,2% de chance e só em ilha única a partir do valor 2,4.
- **Tesouros enterrados.** Um por ilha única e parte das repetíveis. A pista vem do desafio. `SmpTreasures.locate` e `SmpTreasureFoundEvent` são públicos para o futuro mod de mapas.
- **Vista ao longe** (`SmpLod`, `SmpLodClient`): ilhas até 350 blocos do jogador; Reino Central até 1.150; Árvore da Vida até 1.800; Vulcão, Escalada, Árvore Gigante, Elefante, Torres e Mão entre 1.200 e 1.700. Some aos poucos na névoa. Desliga em tempestade de areia ou neve, cegueira, fumaça, debaixo d'água e no Inferno. O mar continua até o horizonte.
- **Vista fiel · pedido do autor · 31/12/2026.** Fala literal: "melhorar o LOD [...] para que o LOD mostre exatamente o que o jogador vai ver só que numa qualidade pior né, pq tem umas ilhas de flores laranjas por exemplo que fica verde no LOD. E também faça o LOD de ilhas ser mais realista ao ficar meio que com um fog para mostrar que tá longe [...] sem quebrar o FPS". Por isso a cor não sai mais do nome do bioma: `SmpSwatch` planta uma amostra de cada bioma com as regras do próprio gerador, e o cliente (`SmpLodColors`) lê a textura instalada. Alcances e regra da tempestade não mudaram.
- **Qualidades da vista · pedido do autor · 31/12/2026.** Fala literal: "Otimize esse LOD para o FPS ficar praticamente igual quando está sem LOD. Faça o LOD da água não comer NADA de FPS e o LOD das ilhas comer muito pouco." Níveis Batata, Baixa, Média, Alta e Desligada. A Alta pode custar caro; a Média deve segurar 75 a 80 quadros onde sem LOD há 90, sem placa de vídeo.
- **O servidor não gera chunk para a vista.** Ele estima o relevo em segundo plano, e o cliente guarda a silhueta real do que já visitou.
- **Portal do Nether comum não acende** nesses mundos: o Inferno só se alcança pelo Vulcão.
- **Ainda não filtrados:** trocas de aldeão e o loot da dimensão do End.

## 23/12/2026 · Navios do porto e frutas

- **O autor constrói os navios funcionais.** Fala literal: "Eu mesmo construo o navio funcional. So adicione um menu de debug pra eu mandar os .nbt". Os quatro cascos feitos por `tools/fb_navios.py` são provisórios. Não gastar mais tempo neles.
- **Menu de debug:** `/floodborn navios` (administração). Arrasta-se o `.nbt` para a janela ou usa-se Escolher arquivo. Arquivos em `config/tpirateswg/navios`; mandar de novo com o mesmo nome atualiza o navio. Tirar move para a subpasta `apagados`.
- **Vagas:** pequeno, médio, grande, oferta (rodízio) ou guardado. Sem navio do autor na vaga, volta o provisório.
- **Sable Seas 0.5.0** é a versão com que testamos e a que vai no pacote.
- **Frutas** só saem de tesouro. As raras pesam mais que as míticas e a distância melhora a sorte. Na morte final a fruta volta ao mundo; quem é trazido de volta recupera a sua se ninguém a comeu.

**Modelos das ilhas dentro do JAR · autor, 23/12/2026.** "Coloca essa pasta no jar final. Eu tenho permissão." Os NBT de `run/config/tpirateswg/smp-structures` entram no JAR pelo `processResources`, inclusive para o pacote público. O autor declarou ter a permissão de distribuir. A pasta `run/` continua fora do git: quem compila precisa dela, e a compilação avisa se faltar. Um arquivo de mesmo nome em `config/tpirateswg/smp-structures` passa na frente do que está no JAR.

**Pacote FLOODBORN publicado · 23/12/2026.** Decisões do agente dentro do que o autor aprovou:
- Repositório público `toinsql/FLOODBORN`; nova versão só vai ao ar com ordem do autor.
- Os ajustes escolhidos pelo autor no Prism seguem no pacote. Ficaram de fora o do LootPlus (cada Rerí cairia como um item separado) e o do ServerCore (cita uma categoria de bicho que não existe no pacote).
- As telas de primeira abertura do Create Deep Seas já vêm fechadas. A do AnalogLib, que pede para baixar FFmpeg e yt-dlp, fica à escolha de cada jogador.
- Nenhuma faixa de estrela ou missão cobre outra faixa nem a Divindade durante a luta.


**Correção de bugs e acabamento · autor, 23/12/2026.** Pedido literal em `docs/smp/PEDIDO_CORRECOES.md`. Falas dadas durante o trabalho:
- "O violão em primeira pessoa nao precisa aparecer inteiro, coloque a visao ser como seria a visao de alguem que realmente ta com um violao na mao." Violão no colo, braço esquerdo no braço dele, tampo cortado pela borda da tela.
- "A gazua também ta horrivel, ta voando, nao precisava colocar 3D." Item plano comum, preso no punho.
- "os efeitos dentro das nuvens deve colocar um fog que nao da de ver nada em volta, nao apenas fumaça na cara." Névoa em camadas no próprio mundo (`FbCloudDive.mist`), com ou sem shader.
- "nos seus testes, desative o mod que faz o minecraft ficar com fps limitado." O Dynamic FPS sai só da instalação de teste; no pacote continua.
- **Fila de clientes:** 15 segundos contados depois que o cliente da IA fecha, zerando se outro abrir.

Decisões do agente dentro do pedido:
- **Menu, horizonte e morte** usam fotos do próprio jogo com o Photon, tiradas do mesmo ponto em três horas, animadas por shader. O navio é de blocos, desenhado em 3D e refletido na água: o maior enviado pelo autor em `/floodborn navios`, ou o galeão lido do mod instalado (nada dele é redistribuído). O menu segue o relógio de quem joga: dia das 8 às 16, noite das 20 às 5, tarde no resto.
- **Batalha final:** Divindade 65% maior, ato novo ABISMO, cinco golpes novos, tempestade local, raios em volta da arena e céu de cada fase. A frase "Vocês aprenderam a nadar" foi retirada por ordem do autor.
- **Dinheiro:** barra de ouro vale 2.000 Reri e nenhuma missão paga em ouro.
- **Vaga da bainha** (`sheath`, Ace's Spell Utils) removida; a do Fighting Arts fica.
- **Pátio de Testes** em X = -40.000, Z = 0, por `/teste`. Fica longe das ilhas e só administração entra.
- **Quadro do horizonte · autor, 23/12:** a mesma cena de antes (sol subindo, navio na água), simulada com peças do Minecraft. Um navio diferente por título: jangada, veleiro, chalupa, nau, galeão e capitânia, lidos dos mods instalados (`data/tpirateswg/quadros` e `navios`). Nuvens de cubos como as do nosso céu (`horizonte.fsh`).
- **Menu é um "gif" · autor, 23/12:** foto do jogo mais um shader leve. O navio é desenhado uma vez e vira imagem. Medido em placa integrada: 1,1 ms por quadro em 1920x1080; o quadro do livro, 2,5 ms a 30 por segundo.
- **Pegadas · autor, 23/12:** todo toque no chão com um pouco de avanço marca, inclusive andando aos pulos.
- **Testes curtos · autor, 23/12:** o cliente de QA fecha sozinho quando o roteiro acaba (`FbRemoteQa`), não prende o mouse e nunca fica aberto à espera de código.
- **Navio do menu · autor, 23/12:** blocos de verdade desenhados a cada quadro, vistos de popa em três quartos, com a proa para a esquerda e para longe, rumo à ilha: o destino fica sempre à frente. Sobe, desce e balança na onda, com corte na linha da água, reflexo próprio e esteira (`FbMenu.cruise`, `Hull.sail`, `menu.fsh`). O navio do livro continua sendo uma imagem.
- **Menu tem duas horas:** pôr do sol de dia e luar das 20 h às 5 h, as duas a partir da mesma foto.
- **Dinheiro em baú é Reri:** ouro e esmeralda soltos em qualquer baú viram Reri (barra 36, esmeralda 30). Ouro em barra só de minério, receita ou roubo, porque vale 2.000 no comerciante (`SmpLoot.coins`).
- **Violão em primeira pessoa · autor, 24/12:** as cordas ficam viradas para fora, nunca para o rosto de quem toca, e o violão fica encostado no corpo. Quem toca vê as costas e a quina de cima da caixa (`FbPose.hands`, "violao").
- **Sem espaço das costas (Arsenal) · autor, 24/12:** o espaço da espadinha no inventário não existe; o do Fighting Arts fica. As armas do Arsenal continuam. Item que estava guardado volta ao inventário na entrada (`BackSlotScreenMixin`, `BackSlotMixin`, `FbReset.back`).

### Rodada final · autor, 24/12/2026 (pedido literal em `PEDIDO_RODADA_FINAL.md`)
- **Guardas:** gente só ataca quem errou (bater, roubar, quebrar ouro). Recompensa vira caça apenas em ilha da marinha; nas outras o guarda desconfia, encara e segue. A capital não é ilha da marinha. Prisão dentro da cidade da ilha; o guarda sai do posto às vezes; preso não apanha.
- **Reino Central:** os dois portos (compra e conserto) nascem na primeira visita, venha a pessoa de onde vier (`FbPort.visit`).
- **Pedidos:** nada de desafio ao pisar na ilha. Quem pede é morador, bilhete preso em árvore ou acontecimento (`SmpErrands`, `recados.json`, `SmpEvents`). Só segredo de ilha se anuncia sozinho.
- **Baratiê** refeito do zero por `tools/baratie.py`: cozinheiros, garçons e clientes de verdade, cardápio pago, espera na mesa (`SmpRestaurant`).
- **Árvore da Vida:** torre por dentro, andares com desafio e chefe, galhos com pontes e casas (`SmpLifeTower`).
- **Pequeninos:** capital com ruas, casas de cogumelo, toco, abóbora e bota, feira e gente de 40% do tamanho; chá de encolher para quem visita (`SmpTiny`).
- **Japão e demais habitadas:** cidade maior, vilarejos pelo resto da ilha, santuários, placas altas e bilhetes (`SmpLife`, `vida.json`).
- **Baús:** todo baú, barril ou caixa que nasceu vazio recebe saque do lugar na primeira abertura (`SmpStock`). A contagem de "sem saque" num mundo fechado não é defeito.
- **Horizonte de dez pontas**, com status no livro e treino além do lendário.
- **Pilares do Céu:** jatos de água no Larimar lançam o navio ao céu com furos no casco. A subida pela cachoeira saiu (`FbJets`).
- **Confiança do navio** pelo formato do casco; por dentro pode mudar à vontade (`FbTrust`).
- **Corpo único:** o do Corpse deu lugar ao nosso, que dá para carregar; a bússola da morte aponta para ele (`FbBody`).
- **Peças desativadas** em `desativados.json`; o remo e o motorzinho ficam.
- **Divindade em quatro fases:** duas na arena, uma no End com o Dragão, uma no espaço. Barra própria, cenas entre fases, selos, correntes e golpe em conjunto; dom permanente por função, tela dos novos reis e relíquias (`FbDivinity`, `FbDivineStage`, `FbFilm`, `FbKings`, `FbRelics`).
- **Efeito que informa aparece sempre:** partículas nossas ignoram o "mínimo" das opções (`FbShow`). O jogo do autor usa o mínimo, e era por isso que o vento do Sable Seas sumia (`WindAlwaysMixin`).
- **Âncora viaja com o navio:** antes de uma travessia entre mares ela é recolhida e, na chegada, volta ao cabrestante (`FbStow`). Quem viaja é mantido no convés durante o salto (`FbJets.seats`).
- **Etiqueta de bloco com nome inexistente** perde só esse nome, nunca a etiqueta inteira (`TagHoleMixin`). Vale para todo mod do pacote.
- **Passar água por cima da borda** é a mecânica do Sable Seas do autor e não foi alterada.
- **Travessia segue o relógio, não os tiques:** depois de uma parada o servidor corre os tiques atrasados de uma vez; soltar gente por contagem de tiques derruba quem ainda não recebeu o convés (`FbJets`).
- **Última prova antes de instalar ou publicar:** abrir o JAR com a cópia da pasta `config` e do `options.txt` da instância do autor, não só com os ajustes de teste. Foi assim que apareceu a queda do ModernFix.


**24/12/2026, 20h · Otimização, segunda rodada (autor).** O autor não viu diferença na primeira. Pede 60 quadros estáveis o tempo todo em computador fraco, com os testes adaptados para isso, sem quebrar nada. Tudo deve ir para o GitHub. Publicar aos jogadores continua exigindo ordem própria.

- **Desenho no mundo troca a câmera, nunca multiplica (24/12):** conforme o momento do quadro, o jogo já guardou ou não a rotação da câmera. Multiplicar de novo aplica a rotação duas vezes, e o desenho anda junto com a tela. Era o defeito das pegadas, corrigido em 23/12 e reaberto no dia seguinte pelo conserto do shader. Todo desenho novo usa `FbInk.on` ou `FbInk.view`.
- **Gráficos do mod · autor, 24/12:** tela própria em Opções (`FbGraphics`) para nuvens, aurora, estrelas cadentes e os outros efeitos. Nenhuma opção muda regra do jogo: a estrela que cai no mundo, os avisos de golpe e a fumaça que esconde a passagem do vulcão aparecem sempre.
- **Meta de desempenho · autor, 24/12:** 60 quadros estáveis o tempo todo em PC mais fraco que o do autor. Medir com o processo limitado e olhar os piores quadros, não só a média.
- **Tudo no GitHub · autor, 24/12:** enviar cada avanço a `github` (`ToinPiratesWorldGen`). Publicar aos jogadores continua dependendo de ordem.

- **Cor do mar de longe e ramos na principal · pedido do autor · 31/12/2026.** Fala literal: "Iguala, e aí ve todas as branches que não estão na main que são mais recentes que a main e manda pra main de todos os repositórios". E: "Verifica se oq vc mandou pra main são as versões mais recentes mesmo viu?". O mar de longe segue a cor da água de perto. A principal de cada repositório guarda a versão mais nova.
