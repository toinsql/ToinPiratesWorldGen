# Produzir o máximo de ilhas por vez

**19/12 · Critério vigente antes de distribuir ou selecionar peças.** Consultar `python tools/smp_coordenacao.py fila` e os quatro itens da ficha (ilha, peças, vistas, prova de conclusão). Esta decisão prevalece sobre orientações gerais e históricos abaixo. Só reabrir uma conclusão por decisão do autor ou defeito efetivo documentado. Ausência de aceite antigo, horário do sol e duração da visita não reabrem uma ilha.

1. **Bloco único**. Conferir no salvo o bloco isolado e a posição, depois a composição da referência. Preguiça encerrada.
2. **Encaixe de estruturas e segredos**. Verificar peças inteiras, apoios e acessos. Percorrer a chegada, entradas e segredos previstos e comparar com a referência. Exigir apenas serviços e atividades da ficha.
3. **Vila ou destino com atividade central**. Conferir silhueta, chegada, núcleo, interiores, serviços previstos e descobertas. Percorrer a rota e demonstrar a atividade central. Adiar extras de recompensa e contagem.

Pequeninos e Coliseu estão concluídas por confirmação do autor. Em Roseirais, conferir as provas existentes antes de liberar qualquer intervenção. Meta de 10 novas completas por hora por conta, sem crédito por revisão ou reteste.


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


## GPT Image e produção em paralelo · 18/12/2026

**Lote conduzido pelo agente principal · 18/12/2026.** Por padrão trabalhar sozinho para preservar a cota Plus, sem convocar subagentes automaticamente. Preparar referências e implementar várias ilhas por rodada, avançando nas próximas enquanto o cliente descartável executa o QA. O principal reúne todas as ilhas com mudanças elegíveis no mesmo lote, faz pessoalmente a conferência no jogo, compara cada captura com as referências e corrige as diferenças. Só usar subagentes se o autor voltar a solicitá-los. Nesse caso, preferir Terra quando disponível, atribuir uma ilha inteira por responsável, da pesquisa à implementação e às correções, e reservar imagens, integração, QA em lote e avaliação visual ao principal. Devolver os achados a todos os responsáveis de uma vez, separados por ID. Nenhum subagente deve iniciar testes no jogo. Não estimar consumo de cota sem dados. **Critério de entrega dos subagentes.** Definir antes do início o resultado observável, arquivos permitidos, evidência exigida e verificação mínima. Cada subagente deve executar, inspecionar a própria mudança, verificar, corrigir falhas e prosseguir até completar a tarefa. Não encerrar apenas com plano, diagnóstico preliminar, decisão técnica pendente ou sugestão de pesquisa que possa executar. Em bloqueio concreto, avisar o principal durante a execução, indicar tentativas e evidência e avançar a parte independente. O principal confere o resultado nos arquivos e nos testes, devolve pendências com critérios precisos e assume a correção se necessário. Uma resposta de encerramento do agente não comprova entrega.

**Identidade.** Em destinos com atividade central, definir pista, escolha, ação, consequência e motivo para voltar. Nos demais, respeitar os limites da ficha.

**GPT Image e ocupação · 18/12/2026.** Gerar agora referências em paralelo para as demais ilhas, inclusive enquanto Marés está em andamento. Em Marés usar as imagens do autor `porto.png` e `caveira.png`. Antes de cada geração, consultar ficha, caderno, habitantes e história. Incluir literalmente no prompt enviado ao GPT Image, preenchendo os colchetes com a decisão específica da ilha, “Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é [selvagem, de ocupação pontual ou povoada]. Mostre apenas [elementos previstos na ficha].” Para ilha selvagem, excluir cidade, vila, ruas, praça, casas e porto urbano. Destacar relevo, vegetação, fauna, grutas, água e descobertas naturais. Se houver ocupação pontual, listar somente as peças autorizadas, sem povoação ao redor. Nas povoadas indicar escala e funções próprias. Rejeitar e refazer qualquer imagem que invente urbanização. Registrar o prompt preenchido e a decisão na ficha.

Para cada ilha, com a exceção de Marés, criar com GPT Image uma referência cinematográfica própria por ilha antes de fechar o projeto visual. Usar a ficha, o caderno, as imagens do autor, o bioma instalado, o destino em 3D e, quando houver, a escala dos moradores. Pedir cenas em blocos de Minecraft que mostrem chegada pelo mar e percurso a pé, com relevo, vegetação, luz e atividades reconhecíveis. Guardar o conceito por ID, registrar na ficha o prompt, o caminho e as decisões aplicáveis e comparar com capturas reais. Manter a pesquisa externa e a ordem dos acervos. O conceito não comprova QA nem substitui a referência que só o autor pode fornecer para construir uma peça ausente.

Trabalhar no maior lote possível, com meta mínima de 10 ilhas novas por hora, sem teto. Enquanto A roda no cliente descartável, implementar B e preparar as referências de C e das próximas. Conferir o resultado de A, iniciar o QA elegível de B e avançar C enquanto B roda. Voltar às correções de A sem travar a fila. Se uma peça ou imagem demorar, registrar o impedimento e avançar outra ilha. Reaproveitar evidências, nunca retestar sem mudança concreta e separar por hora IDs novos implementados, testados e aprovados, com déficit. Manter o mesmo padrão de acabamento e a visita livre.

**Referências de qualidade do autor · 18/12/2026.** Ilha dos Pequeninos e Campos de Trevo são os dois favoritos do autor. TODAS as ilhas devem alcançar o nível de beleza e acabamento de ambas e das referências cinematográficas. Comparar escala dos habitantes, acessos e integração ao relevo com Pequeninos, silhueta, variedade e ritmo da vegetação com Campos de Trevo e profundidade, luz e chegada pelo mar com as imagens do tema. Registrar na ficha, com capturas lado a lado, o que ainda fica abaixo dessas referências. Preservar a identidade de cada ilha. A preferência não equivale a aprovação de QA. Meta mínima de 10 ilhas novas por hora, sem teto e sem contar retestes.

**Ordem obrigatória por peça · autor, 18/12/2026 · prevalece sobre orientações anteriores.** 1) Mods instalados no modpack → 2) biblioteca dos oito acervos de estruturas de mods → 3) biblioteca de schematics baixados pelo autor em `F:/Structure Pack` → 4) somente schematics gratuitos, nesta ordem, Phantom Node → Minecraft Schematics → Shulkr → Bloxelizer → 5) pedir ao autor uma imagem de referência específica da peça. A cada etapa comparar em 3D com a referência, função, escala, acabamento, interior e terreno. Se nada for suficientemente parecido e bom, avançar à próxima fonte, sem aceitar uma peça inferior só porque existe. Registrar buscas e descartes na ficha. Esgotados os quatro sites, informar ao autor a ilha, a peça, a função, as dimensões e o que faltou. Aguardar a imagem e então replicar exatamente a peça mostrada, apenas para esse pedido. Avançar nas demais enquanto aguarda. GPT Image não substitui a imagem enviada pelo autor. Sem compra, improviso ou dispensa de QA.

**Regra prioritária do autor · 18/12/2026** — “Nunca repetir testes de ilhas anteriores se você não tiver mudado nada nelas.”

Antes de iniciar um teste, consultar PROGRESS.md, a ficha e as evidências por ID. Reaproveitar os resultados existentes e retirar do lote toda ilha sem mudança efetiva. Trocar de IA, de seed ou de rodada, editar documentação, galeria, câmera ou verificador não é uma alteração da ilha. Se uma mudança compartilhada afetar o jogo naquela ilha, registrar o efeito concreto por ID. Testar apenas o que mudou e as verificações inéditas necessárias para essa mudança, sem repetir as já cobertas. Registrar a mudança e o resultado. Usar o tempo poupado nas próximas ilhas, com meta mínima de 10 por hora, sem contar retestes como entregas.

No executor, a IA informa `--mudanca "ID=alteração concreta na ilha"` para cada ID já testado que realmente mudou. O executor exclui do lote os IDs anteriores sem alteração declarada e ignora a mesma alteração já fotografada naquela seed. A descrição é responsabilidade da IA. Usar a mesma descrição nas seeds previstas da mesma implementação. Nunca inventar ou reformular a justificativa para contornar a regra.

Decisão do autor de 18/12/2026. Meta mínima de **10 ilhas por hora**. Se houver 17, 30 ou mais ilhas independentes prontas para avançar, trabalhe em todas. A cada liberação de uma dependência, acrescente as próximas. Não fixe o tamanho do lote em dez. Não aguarde a virada da hora. Preserve o trabalho já feito.

## Começar a janela

1. Registre hora local inicial e estado anterior de cada ID no diário. Confira o fim de PROGRESS, as rodadas já iniciadas, as fichas e a seção 20 do MASTER_PLAN. Priorize Salmoura. LOD, mapas completos e cortes de galeria continuam adiados. Nunca abra um save de jogador.
2. Liste todos os IDs ainda pendentes da etapa liberada. Inclua repaginações e falhas. Diferencie criação de revisão. Ordene pela dependência real e pelo que já tem evidência aproveitável. Uma espera de renderização não impede pesquisar, comparar e implementar outras ilhas. Um ID bloqueado volta à fila assim que a lacuna for resolvida.
3. Use as skills MQDK e reaproveite índices, versões, permissões e evidências comuns válidas. Antes de **cada** ilha, mesmo retomada, releia o diário, rode `python tools/smp_island.py <id>` e `python tools/smp_structure_pack.py`. Confira recursivamente a biblioteca, último lote e catálogo completo. Reabra ficha, pedido original, fotos, REFERENCIAS, ESTRUTURAS, QA_MONTANHAS e seis imagens, e a referência da capital para reinos. Pesquise e abra imagens cinematográficas próprias da ilha. Registre links e decisões por ID.

## Usar o padrão dos Pequeninos

Abra [a ficha](../../../../docs/smp/islands/surface/ilha_dos_pequeninos.md), [a foto 1732](../../../../docs/smp/references/notebook/20261216_181732.jpg) e [os testes](../../../../docs/smp/qa/reports/QA_ESTRUTURAS.md). Use os critérios abaixo em conjunto com [tema](tema.md), [decisões](decisoes.md) e [revisão](revisao.md).

| Prova nos Pequeninos | Exigência para cada ID |
|---|---|
| A escala dos moradores determina a entrada na encosta. As seis passagens externas ocupam cinco alturas. | Explicar como o nome, os habitantes e o destino determinam silhueta, volumes, acesso e relação com água e terreno. Não impor seis portas ou cinco alturas a outro tema. |
| Oito plantas foram analisadas. Baús e lajes podiam bloquear portas completas. | Comparar fachadas e interiores um a um. Verificar piso, altura livre, abertura, caminho de entrada, uso e saída. Confirmar o acesso desde o desembarque no mundo salvo e em jogo. |
| A cozinha integra obtenção de ingredientes, troca, fabricação normal e recompensa salva. | Dar a cada vila ou destino central motivos de retorno e escolhas jogáveis próprias. Testar interação, custo, falha, recompensa, persistência e uso normal do bloco. Uma decoração ou uma casa repetida não soma atividade. |
| As copas e os spawns indevidos seguem em revisão. | Confirmar árvores, raízes, transições, habitats, cavernas, costa, luz e riscos em várias seeds. Uma evidência parcial permanece parcial. |

Para ilhas selvagens, avaliar a escala de fauna, vegetação, abrigo e exploração sem impor uma vila. Nas únicas, medir 5× a diversidade jogável de uma repetível comparável, identificar a referência e documentar as contagens. Não multiplicar automaticamente a população. Baratiê continua em mar aberto. Coliseu deve ocupar quase toda a ilha. Circo e Palhaços exigem conjuntos distintos. Capital sempre habitada.

## Selecionar e implementar em conjunto

- Compare primeiro todos os mods instalados e os oito acervos. Audite lacunas e exclusões. Em seguida confira a pasta do autor. Para cada ilha, pesquise também os schematics gratuitos de Phantom Node, Minecraft Schematics, Shulkr e Bloxelizer nessa ordem. Mesmo com destino resolvido, procure as demais construções, serviços e descobertas que faltam. Priorize os modelos de mod adequados na seleção. Confira as páginas originais dos arquivos locais do Bloxelizer. Preserve proveniência, permissões, alternativas e descartes. Nunca comprar, construir substitutos, ativar pacotes nem carregar mundos da pasta.
- Abra cada destino em 3D antes de selecionar sua primeira casa. Monte uma tabela comum de modelos reservados por ID, com origem, caminho, hash, variantes, função e planta. Cruze com a galeria e com todo o lote antes de importar. Só peças de vila de mods admitem reúso. Proibido repetir praça, casa na mesma vila, conjunto ou planta, mesmo após giros, espelhamento ou mudanças de paleta. Não acrescente IDs a LEGACY_TOWNS para ganhar velocidade.
- Compartilhe código de geração, importação e verificação. Mantenha seleção e implantação em dados por ilha. Posicione por seed, relevo, água, costa, distância e circulação. Exija a ocorrência integral de cada estrutura escolhida uma vez em cada única. Procure outras posições válidas antes de reprovar. Confira rotas, serviços e descobertas em habitats diferentes, inclusive longe do centro.
- Reúna alterações compatíveis em uma compilação. Rode o cliente com vários argumentos `--island`, um por ID, para aproveitar uma inicialização por seed. Distribua os grupos conforme o tempo medido por vista e o limite do executor. Reduza apenas o grupo técnico quando necessário. Mantenha a produção do restante em andamento. Não lance vários clientes pesados sobre a mesma máquina quando competirem por memória.

## Acabamento conforme a ficha

Selecionar apenas as verificações abaixo aplicáveis à ocupação, às peças e às vistas definidas na ficha.

1. **Pesquisa de construções.** Procure termos específicos do tema, da função e da arquitetura, inclusive sinônimos em inglês. Procure o conjunto principal, imóveis de escala humana, serviços, peças menores e destinos secundários em habitats diferentes. Abra as páginas originais. Registre site, URL, crédito, gratuidade, permissões, versão, dimensões, interior, caminho local e decisão. Diferencie referência visual de arquivo disponível. Se o acesso falhar, registre a lacuna e avance para outra fonte. Continue até resolver a função. Não preencha com construção padrão.
2. **Cenário.** Componha a chegada com primeiro plano, silhueta e fundo. Enquadre o destino entre vegetação e relevo. Varie alturas, cobertura, clareiras e linhas de visão. Observe as transições a pé. Reprove um tapete plano de grama em torno de um grupo de casas, paredes artificiais, árvores suspensas e terrenos que só parecem bonitos de um ângulo.
3. **Vida.** Justifique onde cada morador trabalha, circula e se abriga. Distribua espécies compatíveis, vegetação, alimento, ameaças e interações por habitat. Confira no jogo se aparecem, se conseguem circular e se permanecem ao salvar. Em locais selvagens ou no mar, desenvolva a ecologia e as atividades próprias do lugar.
4. **Detalhe e uso.** Para cada construção pronta, confira escala, materiais, relação com o terreno, interior, luz, entrada, saída, motivo de visita e conexão com outro ponto. Personalize a seleção, implantação, população, economia, pistas e recompensas. Não desenhe construções por código. Cada trecho deve ter escolhas e descobertas pequenas e grandes, sem usar volume de blocos como medida de conteúdo.
5. **Comparação.** Coloque as imagens da chegada, rua, fachadas, interiores e noite ao lado do destino, das referências e de ilhas vizinhas. Descreva o que ainda identifica o lugar se o nome e o monumento principal forem ocultados. Se restar a mesma vila, a mesma costa ou a mesma sequência de atividades, reprove e volte à seleção. O lote não recebe aprovação coletiva.

## Enquanto o QA roda

1. Fixe o código, os perfis e a biblioteca correspondentes à rodada. Anote a seed e o diretório. Avance os demais IDs em dados e fichas enquanto o cliente roda. Não altere arquivos de uma rodada em curso nem atribua a ela correções posteriores.
2. Exemplo de agrupamento de duas regressões, ampliável com todos os IDs compatíveis em cada seed. Use `python tools/smp_qa.py client --seed 0 --island ilha_real --island ilha_dos_pequeninos`. Compare também 2235 e -117. Execute `python tools/smp_qa.py light` para as mudanças comuns. Confira o suporte real do executor antes de agrupar. Atualmente as compras da Real, Pequeninos e Coliseu exigem cliente com um ID. Reserve execuções individuais para provas exclusivas ou falhas. Não repita resultados válidos sem mudança relevante.
3. Conferir blocos salvos e acessos antes da avaliação das vistas correspondentes.
4. Demonstrar a atividade central quando prevista e encerrar cada ilha independentemente.

## Medir e continuar

Atualize PROGRESS após cada tarefa, inclusive falhas. A cada 60 minutos e na interrupção, registre intervalo, IDs únicos, evidências, pendências, causa de atrasos e próximo lote. Sincronize DECISIONS, ficha, QA, ETAPAS, NEXT_AGENT_PROMPT e REPAGINACOES. Use uma linha por ID.

| ID | Antes | Alteração funcional | Seed e rodada | Evidência 3D e sobrevivência | Estado e próximo passo |
|---|---|---|---|---|---|

Informe separadamente quantas foram implementadas, quantas passaram no QA técnico e quantas foram aprovadas. **Feitas = IDs distintos que alcançaram o aceite integral no intervalo.** Uma revisão, nova seed, foto, ficha, preparação ou peça isolada não equivale a outra ilha. Não some as colunas. Se a taxa ficar abaixo de dez por hora, explicite o déficit, agrupe verificações compatíveis e mantenha os demais IDs avançando. Se restarem menos de dez na etapa, conclua todas e prossiga conforme as dependências. Não encerre o trabalho só porque completou uma janela.
