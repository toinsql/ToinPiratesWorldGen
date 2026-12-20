
**Ordem obrigatória por peça · autor, 18/12/2026 · prevalece sobre orientações anteriores.** 1) Mods instalados no modpack → 2) biblioteca dos oito acervos de estruturas de mods → 3) biblioteca de schematics baixados pelo autor em `F:/Structure Pack` → 4) somente schematics gratuitos, nesta ordem, Phantom Node → Minecraft Schematics → Shulkr → Bloxelizer → 5) pedir ao autor uma imagem de referência específica da peça. A cada etapa comparar em 3D com a referência, função, escala, acabamento, interior e terreno. Se nada for suficientemente parecido e bom, avançar à próxima fonte, sem aceitar uma peça inferior só porque existe. Registrar buscas e descartes na ficha. Esgotados os quatro sites, informar ao autor a ilha, a peça, a função, as dimensões e o que faltou. Aguardar a imagem e então replicar exatamente a peça mostrada, apenas para esse pedido. Avançar nas demais enquanto aguarda. GPT Image não substitui a imagem enviada pelo autor. Sem compra, improviso ou dispensa de QA.

**GPT Image e ocupação · 18/12/2026.** Gerar agora referências em paralelo para as demais ilhas, inclusive enquanto Marés está em andamento. Em Marés usar as imagens do autor `porto.png` e `caveira.png`. Antes de cada geração, consultar ficha, caderno, habitantes e história. Incluir literalmente no prompt enviado ao GPT Image, preenchendo os colchetes com a decisão específica da ilha, “Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é [selvagem, de ocupação pontual ou povoada]. Mostre apenas [elementos previstos na ficha].” Para ilha selvagem, excluir cidade, vila, ruas, praça, casas e porto urbano. Destacar relevo, vegetação, fauna, grutas, água e descobertas naturais. Se houver ocupação pontual, listar somente as peças autorizadas, sem povoação ao redor. Nas povoadas indicar escala e funções próprias. Rejeitar e refazer qualquer imagem que invente urbanização. Registrar o prompt preenchido e a decisão na ficha.

**Regra prioritária do autor · 18/12/2026 · Preservar o entorno natural.** Em todas as ilhas, usar posições específicas só excepcionalmente. Preferir locais naturalmente compatíveis com a peça. Limpar apenas as posições tridimensionais dos blocos efetivos da construção. Preservar relevo, solo, água, árvores, raízes, vegetação e decoração nos vãos e ao redor. Não raspar, nivelar nem suprimir a geração no retângulo do modelo, no chunk, nos vizinhos ou numa faixa de segurança. Se houver conflito de acesso ou sustentação, procurar outro encaixe. Verificar no jogo o contato com o terreno e a continuidade da vegetação em cada lado.

# Revisão por ilha

## Definição de pronto por tipo · 19/12/2026

Esta decisão prevalece sobre os critérios gerais anteriores. Antes de escolher peças, abrir a ficha com quatro itens curtos. Registrar o que a ilha é, quais peças entram, quais vistas devem corresponder à referência e qual prova encerra o trabalho.

| Tipo | Conferência no mundo | Encerramento pela principal |
|---|---|---|
| Bloco único | Contar no salvo o bloco previsto, verificar posição e isolamento. | Comparar a composição com a referência. Preguiça aprovada. Horário do sol, bolhas, concha, carta e visita cronometrada não são requisitos. |
| Encaixe de estruturas e segredos | Verificar quantidades, integridade, sustentação, entradas, percursos e segredos previstos. Nas selvagens preservar a ocupação natural. | Percorrer a chegada, os acessos e os segredos e comparar as vistas da ficha. Incluir serviço ou atividade somente se estiver previsto. |
| Vila ou destino com atividade central | Conferir chegada, silhueta, núcleo, casas e serviços previstos, interiores e descobertas. | Percorrer da chegada ao destino e demonstrar a experiência central. Adiar ajustes de contadores, recompensas e interações extras. |

Aplicar só os itens do tipo escolhido. Comparar enquadramento, escala e luz que afetam a leitura. Um horário diferente por si só não reprova. A exigência visual da referência continua, inclusive a copa do Guarda-Chuva do tamanho da ilha inteira.

Nos encaixes novos e nas falhas comprovadas, preferir templates nativos para peças isoladas e pools jigsaw para conjuntos conectados. Definir na ficha quantidade, conectores, rotação, faixa de relevo e costa. Validar a peça girada nos blocos efetivos, apoio, água, colisão, porta e ligação com o percurso. Procurar outro encaixe em caso de conflito. Preservar os vãos e a geração natural. Registrar seed, posição, rotação e motivo de recusa por peça. Manter os geradores próximos da conclusão.

Fazer duas passagens no mesmo mundo descartável. Primeiro conferir presença, integridade e acessos nos blocos salvos, inclusive nas divisas. Depois comparar somente as vistas necessárias. Peça obrigatória ausente reprova o ID e o lote continua. Em interrupção, preservar provas e retomar só o que ficou descoberto. Não repetir testes sem mudança efetiva. Encerrar cada ID assim que cumprir a ficha. Separar na fila por conta construção entregue, conferida no mundo e aprovada. Meta de dez novas completas por hora por conta, sem duplicar créditos.


Em 18/12/2026 o autor acrescentou a biblioteca dinâmica `F:\Structure Pack` e a pesquisa no [Bloxelizer](https://bloxelizer.com/schematics). Conferir as novidades e a procedência. Seguir a ordem do guia ESTRUTURAS.md e comparar somente modelos gratuitos.

Registre o estado, a versão da carta e a evidência de cada item. Diferencie proposta, código, simulação, observação e aprovação.

Usar a tabela de escopo acima como checklist. Para cada prova guardar o ID, seed, rodada, coordenadas e evidência. Registrar falhas, correção e cobertura restante. Nas ilhas com habitats, conferir espécies, luz, minérios e permissões por camada. Manter as comparações de diversidade e seeds aplicáveis à ficha.

## Mapas de blocos

Abra o resultado no filtro **Com mapas** e no botão **Ver mapa**. Compare a copa e o telhado com a foto próxima. Verifique se a marca de parcial corresponde às áreas transparentes. Confira o total de chunks em SMP block map e a seed no arquivo. Só considere completa a captura com cobertura integral. Se um teste cair, execute `python tools/smp_gallery.py` para preservar o último levantamento e anote a falha. O servidor deve consumir o resultado FULL já fornecido, pois o cache pode descarregar um chunk antes do restante do lote.

## Regressões conhecidas

- Mudanças no plano deslocam linhas em REFERENCIAS.md. Execute a consulta sem ID antes de encerrar.
- Um Gradle com saída zero pode perder cenas. Compare a lista esperada às imagens gravadas e ao log. Marque as fotos da carta anterior como arquivo.
- A lista de fauna não intercepta automaticamente moradores de ninhos ou entidades importadas. Compare os registros com a ficha.
- Uma vila com muitos modelos ainda pode ficar isolada da costa. Observe a chegada e procure um percurso contínuo até o centro.
- Alterações de escala exigem revisar barreiras, mapa, Log Pose, domínios remotos, limites de altura e separação em 100 seeds.

## Antes de aprovar

**Reutilização e identidade.** Seguir a ordem obrigatória por peça acima. A única exceção à proibição de reutilizar estruturas é uma peça de vila já existente em mod. Não repetir a planta da vila, nem disfarçar cópias por rotação, cor ou troca de bioma.

Pesquisar e abrir referências cinematográficas de Minecraft específicas antes de cada ilha. Registrar fonte e decisões na ficha. Comparar a chegada pelo mar, a silhueta, a paisagem a pé e à noite com as referências e com outras ilhas da galeria. Variar por seed a posição dos núcleos conforme encostas, água e acessos, inclusive fora do centro. Distribuir muitas estruturas, flora, espécies e atividades próprias por habitat. Uma vila repetida com um monumento diferente reprova. Baratiê exige o restaurante flutuante em forma de peixe, cercado de mar aberto, sem ilha de terra. Circo, Palhaços e Coliseu exigem conjuntos prontos distintos.

Conferir uma linha por estrutura, com origem, exclusividade, seed, posição real, acesso e captura. Marcar falha para praças repetidas, jigsaws vazios, placas sem destino, terrenos cortados, estruturas ausentes ou modelos sobrepostos. Verificar a silhueta com o nome oculto.

## Identidade da ilha inteira · decisão vigente de 17/12/2026

Para os destinos com núcleo habitado, aplicar os critérios seguintes. **Destino obrigatório e direção da civilização.** Manter a estrutura de destino, a foto `-destino` e sua validação no executor. Antes de selecionar a primeira casa, abrir o modelo de destino em 3D. Extrair dele a escala dos moradores, proporções de fachada, paleta, telhados, portas, janelas, iluminação e relação com o relevo. Registrar esses elementos na ficha. Se houver civilização, aplicar essa linguagem a TODA a povoação, incluindo cada moradia, oficina, comércio, rua, porto e serviço. Variar planta, volume e detalhes conforme a função. Comparar a foto do destino lado a lado com a rua, a vila e as fachadas individuais. Se o destino parecer um anexo temático de uma vila genérica, reprovar a ilha. Essa regra não obriga a urbanizar ilhas selvagens.

- Antes de escolher modelos, traduzir nome, caderno, habitantes e escala em critérios visuais e de jogo. Justificar cada casa pelo morador, atividade, porte, silhueta, entrada e interior. Todas as casas devem ser diferentes e combinarem com o tema. A exceção para peças de vila de mod nunca autoriza clonar casas, praças ou conjuntos. Comparar fachadas e planta com a galeria antes de implementar.
- Nos Pequeninos, a foto de 17/12 reprova casas normais em duas fileiras, praça plana, árvore artificial e pomar isolado. Procurar moradias baixas, portas utilizáveis na encosta, desníveis, vegetação abundante e árvores gigantes acima delas, conforme foto 1732. No Coliseu, o edifício gigante deve constituir quase toda a ilha. Medir o vão entre arquibancada e costa. Uma arena de 64 blocos no interior de uma ilha de 1.570 reprova. Baratiê é o próprio restaurante em forma de peixe em mar aberto.
- Mapear explorações diferentes desde o desembarque. Para cada percurso, registrar o que chama atenção, o que o jogador decide e faz, como descobre outro lugar e o que ganha ou pode fazer ao voltar. Misturar descobertas pequenas e grandes com interação entre habitats. Procurar outras estruturas do modpack além dos exemplos citados. Não contar casas repetidas, tempo ocioso nem caminhada vazia como conteúdo.
- Demonstrar o percurso previsto na ficha. Cronometrar somente quando o tempo fizer parte da experiência central exigida.

### Clareiras e recipientes

Na Real, e1j41gy3 e lz4cwqal, a grama variava dois blocos e a pedra descia seis. Medir a altura de todas as colunas por substrato antes de alterar o filtro de solo. Conferir a posição depois das cavernas e da decoração. Comparar orientação e metades na paleta salva. Um baú do modelo pode ficar sem entidade e sem saque. Conferir entidade, tabela, semente, menu e acesso pelo interior separadamente. Usar s6yhsoce como controle para os três postos.
