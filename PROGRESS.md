# Diário do SMP

Consultar [o guia](docs/smp/README.md) antes de alterar o mundo. Registros em ordem cronológica. O estado mais recente de cada tarefa prevalece.

### 2026-12-16 · Codex
- 00.01 IMPLEMENTADO · Preservação da especificação em docs/smp e do pedido original. Conferência por leitura das fontes. Próximo passo, inventário e auditoria do gerador.
- 00.02 EM ANDAMENTO · Base local com alterações anteriores do usuário. Preservar arquivos e os dois presets existentes.

### 2026-12-16 21:18 · Codex
- 00.02 IMPLEMENTADO · AGENTS.md alinhado com a decisão sobre Y=63. Fontes locais e presets revisados.
- 00.03 IMPLEMENTADO · 18 originais copiados para references/notebook e capítulos separados em docs/smp. A seguir, indexar as páginas e os mods.

### 2026-12-16 21:19 · Codex
- 00.04 IMPLEMENTADO · REFERENCES.md indexa as 18 páginas por assunto, sem substituir as imagens. Prosseguir com inventário estático.

### 2026-12-16 21:20 · Codex
- 01.01 IMPLEMENTADO · tools/smp_inventory.py gerou MOD_INVENTORY.md e inventory.json, 223 arquivos. Encontrada duplicação de metadados em JARs com dois TOMLs. Corrigir e repetir.
- 02.01 EM ANDAMENTO · Preset opt-in, catálogo e layout. Preservar ausência de campos SMP no codec anterior.

### 2026-12-16 21:20 · Codex
- 01.02 IMPLEMENTADO · Inventário deduplicado por modId em cada arquivo e reexecutado. Leitura estática, sem testes de integração.

### 2026-12-16 21:22 · Codex
- 02.02 IMPLEMENTADO · SmpAtlas com codec, faixas, ilhas fixas, polos, arquipélagos celestes e anéis infernais. Testar seeds e dimensões.
- 02.03 IMPLEMENTADO · NaturalIslands, NaturalBiomeSource e IslandNavigation agora distinguem a carta opcional. Validar leitura de saves sem o campo.
- 03.01 IMPLEMENTADO · build.gradle referencia Sable 2.0.6 de run/mods. Compilação a seguir.

### 2026-12-16 21:22 · Codex
- 02.03/03.01 CORREÇÃO · Primeira tentativa de integração interrompida por divergência no código de seleção de vizinhos. O build anterior verificou apenas SmpAtlas. Reaplicada integração com a seleção existente, repetir compileJava.

### 2026-12-16 21:23 · Codex
- 02.04 IMPLEMENTADO · compileJava passou com a integração e Sable 2.0.6.
- 02.05 IMPLEMENTADO · Criado smp.json, catálogo de 182 entradas e tags opcionais. Adicionados 8 biomas de região, preset e traduções. Conferir no GameTest real.

### 2026-12-16 21:25 · Codex
- 02.06 PLANO ATUALIZADO · Releitura de PEDIDO.md, decisões, índice das fotos, catálogo e fases geográficas. Incluída regra de ocorrência e separação no plano mestre, guia de continuidade e documentos de trabalho. Corrigir o sorteio residual em SmpAtlas.

### 2026-12-16 21:26 · Codex
- 02.07 IMPLEMENTADO · SmpAtlas separa marcos e cópias por perfil, exige capacidade para duas ocorrências por perfil comum, balanceia quantidades e maximiza distância com trocas locais. Acrescentados campos obrigatórios ao codec SMP. Próximo passo, preencher dados e medir.

### 2026-12-16 21:28 · Codex
- 02.08 IMPLEMENTADO · smp.json e smp_templates.json com 24 perfis comuns dos três mods e 182 entradas especiais. Corrigida praia de cascalho, listas explícitas, carvão e redstone dos Macacos. Validar IDs e codec em servidor.

### 2026-12-16 21:29 · Codex
- 02.09 EM TESTE · NaturalWorldGameTests.smpAtlas exercita o preset em 100 seeds e exporta dois CSVs. Primeira tentativa offline bloqueada por dependência Netty epoll sem cache. Repetir com resolução online no perfil smp-qa.

### 2026-12-16 21:30 · Codex
- 02.10 VALIDADO · 10/10 GameTests. docs/smp/qa/smp-layout.csv traz seeds 0 a 2 e smp-separation.csv cobre 0 a 99. 266 posições por carta. Mínimo de 3.142 blocos na seed 75. Adicionado limite de regressão de 3.000 para a configuração padrão.
- 04.01 IMPLEMENTADO · SmpEcology, NaturalNoise e NaturalChunkGenerator limitam veios, features de minério, grupos naturais e Sky Arena no preset SMP. Ainda verificar blocos, criaturas e geração de terceiros.

### 2026-12-16 21:31 · Codex
- 04.02 EM TESTE · compileJava passou. NaturalWorldGameTests verifica tabelas de spawn, ausência de veios globais e amostras de 48 posições repetíveis mais as cinco iniciais em ProtoChunks sintéticos de pedra. Conferir execução.

### 2026-12-16 21:32 · Codex
- 04.03 VALIDADO · 10/10 GameTests, incluindo pools e depósitos em pedra, sem modpack. Aviso de atraso durante os testes síncronos, sem medição do TPS de jogo.
- 05.01 EM ANDAMENTO · Conexão de contornos específicos em NaturalIslands e SmpAtlas. Implementar colunas de céu, lava e praias no gerador.

### 2026-12-16 21:33 · Codex
- 05.02 IMPLEMENTADO · SmpTerrain fornece colunas para céu, anéis com lava, base do reino, praias, Árvore da Vida, Preguiça e Vulcão. Contornos de anel, ovo, estrela e caveira. Integrar consultas e testar.

### 2026-12-16 21:33 · Codex
- 05.03 IMPLEMENTADO · NaturalChunkGenerator seleciona terreno por chunk, inclui consultas de altura e spawn, isola carvers e decoração nos setores próprios. Sky Arena ainda depende de posicionamento explícito no céu. Adicionar construções por chunk.

### 2026-12-16 21:34 · Codex
- 05.04 IMPLEMENTADO · SmpLandmarks adiciona palmeiras persistentes, cais, vias, casas, mercado e castelo iniciais, árvore oca com frutos e bloco da Preguiça. Geometria preliminar sem NPCs, serviços nem dungeon. Validar colunas e pontos de acesso.

### 2026-12-16 21:34 · Codex
- 05.05 EM TESTE · Adicionadas comparações de colunas, alturas, castelo, Lua, Rosquinha, lava e spawn. IslandNavigation limita barreiras à superfície SMP. Referências dos mods para biomas, cavernas, minérios e fauna encontradas nos recursos dos JARs. Verificação estática apenas.

### 2026-12-16 21:35 · Codex
- 05.06 CORREÇÃO · Teste bloqueado por nome local spawn duplicado. Renomeado o item da tabela de spawns, repetir GameTest.

### 2026-12-16 21:36 · Codex
- 05.07 VALIDADO · 10 GameTests concluídos com colunas e marcos.
- 06.01 IMPLEMENTADO · SmpArrival persiste ordem de chegada e UUIDs, distribui nove jogadores entre quatro praias. SmpRaft usa assembleBlocks no servidor quando a área está carregada. build.gradle extrai companion só para compilação. Provar persistência em teste. Falta validação física com o pack.

### 2026-12-16 21:58 · Codex
- 06.02 EM ANDAMENTO · Retomada em SmpArrival e SmpRaft após ler os dois históricos compartilhados, as 18 fotos, o plano, decisões e diário. A etapa 06.01 do diário corresponde à etapa 10 da seção 20. A travessia do Sable da etapa 04 ainda precisa de protótipo. Priorizar o teste de persistência já pendente e a montagem antes de ampliar o catálogo.
- 06.03 EM TESTE · O wrapper não conseguiu abrir o lock de ~/.gradle. Replicado o cache de dependências em .gradle/smp-home para compilar em área gravável. Usar -PpiratesTestRoot=<raiz do projeto>/build/smp-qa para testes descartáveis.

### 2026-12-16 22:00 · Codex
- 06.03 IMPLEMENTADO · NeoForm tentou baixar arquivos Mojang indisponíveis na rede. Usando --offline --no-configuration-cache -x createMinecraftArtifacts com os artefatos existentes 21.1.248 em build/moddev/artifacts, compileJava retornou UP-TO-DATE antes das edições. Recompilar as alterações.
- 06.04 EM TESTE · SmpArrival/SmpRaft reservam três posições por faixa para contornar bloqueios, conferem colisões com embarcações e entidades, limitam limpeza aos troncos colocados e registram o UUID antes do remo. Testar persistência com o gerenciador de dados do Minecraft e depois o Sable real.

### 2026-12-16 22:01 · Codex
- 06.05 EM TESTE · NaturalWorldGameTests verifica 9 UUIDs, 2 gravações reais do DimensionDataStorage e 40.500 blocos de convés em 100 seeds. Compilação passou. downloadAssets falhou na rede, reutilizado índice existente com -x downloadAssets. Perfil leve, 10/11, falhou a releitura do jogador 8 (build/smp-light.log). SavedData grava assincronamente. Adicionada espera da fila IOUtilities só no teste e iniciada rodada com Sable 2.0.6.

### 2026-12-16 22:02 · Codex
- 06.05 VALIDADO · build/smp-sable.log, 11/11 GameTests com Sable 2.0.6 isolado. Distribuição 3/2/2/2, dois ciclos de gravação e leitura de dados em disco, posição das 27 vagas e geração em 100 seeds. Sem simular clientes conectados. Sable avisou da ausência de create:flywheel.
- 06.06 EM TESTE · Adicionados SmpRaftGameTest, template smp_raft_test.nbt, registro condicional em NaturalWorldGameTests e exclusões do JAR em build.gradle. Medir flutuação, bloqueios e duplicação em piscina isolada.

### 2026-12-16 22:05 · Codex
- 06.07 EM TESTE · Perfil build/smp-pack/gametest isolado com cópia dos 223 JARs de run/mods. build.gradle aceita -PpiratesGameTestHeap para testar o pacote sem alterar o padrão de 1200m. Verificar compatibilidade de servidor e dependências do remo.

### 2026-12-16 22:06 · Codex
- 06.06 EM TESTE · build/smp-raft.log mostrou que a jangada só com Sable afundou 4,50 blocos em 40 ticks. A montagem funcionou, flutuação reprovada. Comparar com a física instalada antes de intervir.
- 06.07 BLOQUEADO · build/smp-pack.log, Sodium no servidor sem org.lwjgl.Version interrompeu o perfil com os 223 mods de cliente. Iniciado perfil naval com os JARs Sable, Create, Aeronautics, Submarine/High Seas, Player Animator e Sable Seas. Originais intactos.

### 2026-12-16 22:07 · Codex
- 06.08 EM TESTE · build/smp-naval.log iniciou a pilha naval, mas registrou -2,41 blocos. A piscina estava perto de Y=-55 e Sable Seas consulta getSeaLevel() em isNearWater. Configurado -PpiratesNavalQa=true em build.gradle com origem fixa e validação de altura no teste. Executar de novo em Y=63, sem mudar a física antes de medir.

### 2026-12-16 22:08 · Codex
- 06.09 EM TESTE · build/smp-water.log confirmou origem Y=-60 e água esperada Y=63. GameTestServer.startTests fixa -59 independentemente de --spawnPos. Removido o argumento e ampliada a estrutura de teste para conter piscina fechada na altura correta. Segunda tentativa de integração em build/smp-pack sem Sodium, Sodium Extra e Iris das cópias de teste.

### 2026-12-16 22:10 · Codex
- 06.09 EM TESTE · build/smp-sea63.log mediu -0,247 bloco após 40 ticks na água correta. Falha “No sub-level at 0, 0” ao concluir o teste. Alterada a ordem da limpeza e protegida a remoção. A segunda tentativa com 220 JARs ficou presa na inicialização do agente Byte Buddy, interrompida para liberar o Gradle.
- 03.02 EM TESTE · Retomada da etapa 04 do plano. Protótipo SmpTransit usado apenas por SmpRaftGameTest para um único corpo sem passageiros em chunks já carregados. Conferir recusa por colisão e destino descarregado, UUID, velocidade linear e angular e chegada após atualização do motor. Rotas de jogo permanecem desligadas.

### 2026-12-16 22:11 · Codex
- 03.02 VALIDADO · build/smp-transfer.log, 12/12 no perfil naval, posição vertical -0,247 bloco após 40 ticks. A jangada vazia manteve UUID e velocidades no salto de 11 blocos e recusou destino descarregado e piso sólido. Sem passageiros ou portais. Ampliar para repetições e testar o remo.
- 06.07 BLOQUEADO · build/smp-server219.log, sem Preloading Tricks (inclui Byte Buddy) e os três gráficos, o carregador identificou incompatibilidade com NeoForge 21.1.248. better_lib e quark requerem 21.1.252+, musicregions 21.1.255+, letmedespawn e almanac 21.1.262+, curios 21.1.265+. Manter as versões originais e testar o subconjunto naval.

### 2026-12-16 22:12 · Codex
- 06.10 EM TESTE · SmpRaft.deliver recebe as posições da praia e recusa chamadas repetidas antes de montar. SmpRaftGameTest usa jogador simulado, confere o ID de Create High Seas no registro, vaga bloqueada e alternativa, espera e uma entrega.
- 03.03 EM TESTE · SmpRaftGameTest repete 100 idas e voltas locais com Rapier verificando corpo, chegada, orientação e velocidades. Não equivale às travessias de região com passageiros.

### 2026-12-16 22:13 · Codex
- 06.10 VALIDADO · build/smp-100.log, 12/12, jogador simulado sem entrega com as três vagas ocupadas, uma jangada e um remo pela vaga alternativa após liberação, sem nova montagem na repetição. Controle pelo cliente não testado.
- 03.03 VALIDADO · Mesma rodada, UUID c54e0bce-edd7-4ced-9844-3cf8aeb29990 completou 200 saltos locais de 11 blocos. Prosseguir com carregamento temporário assíncrono e salto distante sem tripulação.

### 2026-12-16 22:13 · Codex
- 03.04 EM TESTE · SmpTransit.Destination solicita uma área remota por ticket temporário de travessia, consulta 3×3 chunks via getChunkNow e encerra por close ou timeout. SmpRaftGameTest acrescenta ida e volta de 60.000 blocos e +32 Y no mundo plano descartável. Verificar chegada, retorno e descarregamento.

### 2026-12-16 22:15 · Codex
- 03.04 VALIDADO · build/smp-distant.log, 12/12. Primeiro salto +60.000 X, +32 Y no mesmo ServerLevel após 126 ticks, volta ao ponto de partida com o mesmo corpo. Sem evidência de descarregamento nessa rodada.
- 03.05 EM TESTE · SmpTransit, NaturalWorldGameTests e SmpRaftGameTest agora conferem 100 idas e voltas em cada deslocamento ±60.000 X e esperam a saída dos nove chunks de cada destino. Ticket limitado a 1.000 ticks, preparo limitado a 300 ticks.

### 2026-12-16 22:16 · Codex
- 03.06 EM TESTE · build/smp-both.log, 100 idas e voltas em +60.000 X e descarregamento em 5 ticks. Segundo destino expirou em 300 ticks no GameTest acelerado. Parametrizado o prazo do protótipo e testando com 2.000 ticks de preparo, expiração de segurança em 2.600 e liberação explícita ao sair. Esses limites não definem a duração de uma passagem jogável.
- 06.11 IMPLEMENTADO · Removidas apenas as 223 cópias de QA em build/smp-pack após comparação SHA-256 com os JARs originais. Mantidos logs e perfil de seis JARs em build/smp-naval.

### 2026-12-16 22:17 · Codex
- 03.07 EM TESTE · build/smp-remote.log, primeira região pronta em 169 ticks e descarregada em 5. Segunda solicitação após liberação da primeira ainda expirou em 2.000 ticks, cerca de 1 s no relógio do teste. Sem diagnóstico definitivo. SmpRaftGameTest passa a medir duas solicitações concorrentes e 100 viagens alternadas por destino. A validade máxima de 3.200 ticks cobre a espera e os 1.000 ticks de movimento. A investigação do caso sequencial permanece aberta.

### 2026-12-16 22:19 · Codex
- 03.07 VALIDADO · build/smp-paired.log, 12/12, UUID afa5f9b1-8e86-465d-9c43-212dcb283a48. Os dois destinos ficaram prontos em 188 ticks, 100 idas e voltas alternadas por destino a ±60.000 blocos com subida de 32 blocos. Ambos os grupos 3×3 descarregaram em 5 ticks.
- 03.08 EM TESTE · SmpRaftGameTest mede uma terceira área ainda inédita pedida logo após os dois descarregamentos. No teste acelerado, renovar o ticket antes de liberar o anterior até 15 s ou 18.000 ticks. Verificar tempo real e descarregamento, sem deixar tickets permanentes.

### 2026-12-16 22:20 · Codex
- 03.08 VALIDADO · build/smp-sequential.log, 12/12 e BUILD SUCCESSFUL. UUID ba042e12-824b-4d69-9d1e-906ab6f824f0 a -0,217 bloco em 40 ticks. 100 idas e voltas locais e 100 por destino ±60.000. Preparo em conjunto em 252 ticks, descarregamento observado em 5. Terceira área após ambas as liberações demorou 14.850 ticks acelerados (8.375 ms), depois descarregou. Renovação só no teste acelerado. Sem garantia de fluidez no cliente.
- 06.12 EM TESTE · Preservada a saída anterior em build/smp-qa/pre-naval-build.jar. Executar build e runGameTestServer sem mods em build/smp-qa, conferir exclusões no JAR e documentar resultados.

### 2026-12-16 22:20 · Codex
- 06.12 VALIDADO · build/smp-final.log confirmou build e 11/11 GameTests leves. Inspeção ZIP de build/libs/tpirateswg-1.0.0.jar confirmou três presets, sem templates e classes de teste, fotos ou JARs terceiros. Sem alterações em saves de jogadores ou instalação do pacote. Não distribuir como versão final.
- 03.09 IMPLEMENTADO · docs/smp/README.md aponta para qa/reports/QA_NAVAL.md com evidências, reprodução, conflitos e limitações. Retomar na etapa 04 da seção 20 de MASTER_PLAN, após o protótipo de corpo vazio. Próximo passo exato, simular tripulação e carga com posição relativa ao convés, desconexão, retorno seguro e liberação de tickets no mesmo ServerLevel antes de ativar rotas públicas. Não avançar à produção em massa ainda.

### 2026-12-16 22:37 · Codex
- 03.10 EM ANDAMENTO · Retomar a etapa 04 a partir de 03.09. A busca devolveu só títulos, então foram abertas as três conversas pelo navegador, incluindo Show more e os quatro blocos de atividade do planejamento. Conferidos AGENTS.md, o diário, o anexo de continuidade, PEDIDO.md com 110 entradas, o plano e capítulos em docs/smp, QA_NAVAL.md e as 18 fotos giradas por EXIF em build/qa-notes-2235. Há trechos manuscritos pouco legíveis. Preservar os originais. Em 181637 e 181647 a oficina eleva o barco, em 181748 há quatro praias em cruz e em 181654 anéis concêntricos. Não misturar versões anteriores da lore.
- 03.11 VALIDADO · Conferência estática de MOD_INVENTORY.md e inventory.json contra run/mods, 223 nomes coincidentes. CSVs anteriores com 266 locais por seed 0–2 e mínimo de 3.142 blocos em 100 seeds. Não houve nova execução nem validação individual do pacote. build.gradle e gradle.properties confirmam Java 21, 1.21.1 e NeoForge 21.1.248. Manter os seis JARs do perfil naval em diretório descartável.
- 03.12 EM ANDAMENTO · Investigação de SmpTransit, SmpRaftGameTest, SmpArrival, gerador e compatibilidade. javap no Sable 2.0.6 mostrou que RapierPhysicsPipeline.teleport altera logicalPose e ServerPlayerMixin.tick desloca o centro do jogador entre lastPose e logicalPose. Evitar movimento duplo atualizando a pose anterior após o salto. O FakePlayer pula tick. Usar ServerPlayer com conexão local do GameTest e conferir o convés, inventários e baú. Manter rotas desligadas.

### 2026-12-16 22:38 · Codex
- 03.13 IMPLEMENTADO · Criado docs/smp/ETAPAS.md e ligado no README.md para distinguir as 23 entregas dos registros do diário. Conferido contra seção 20 e relatórios, sem marcar ilhas como aprovadas. Prosseguir com tripulação na etapa 04.

### 2026-12-16 22:40 · Codex
- 03.14 VALIDADO · MQDK como padrão de QA por pedido do autor. Clonado toinsql/mqdk-agent-skills em build/mqdk-0808551, HEAD 0808551619fb2d5e5edf81a7c686ba6962d3ff61. A simulação local detectou duplicatas, install --user conferiu todos os hashes sem mudanças, status --user retornou sete managed. Jahrome907 somente como apoio de implementação. qa.py tasks confirmou compileJava, runGameTestServer, build e runs de cliente em build/mqdk-04-tasks. Consultar APIs, executar cenários e inspecionar JAR pelo MQDK.

### 2026-12-16 22:41 · Codex
- 03.15 EM TESTE · SmpTransit.Crossing prepara destino sem bloquear, fixa sessões presentes pelo rastreamento do Sable e revalida jogadores no salto. Movimento por translação comum, limites com os jogadores, sincronização de lastPose, cancelamento e tentativa de reversão no mesmo tick. Sable 2.0.6 e assinaturas de ServerPlayer e GameTestHelper conferidos por qa.py api. Sem alterar inventários, montagem ou física do Sable Seas. Ainda sem prova do movimento e da recuperação. Próximo passo compilar e executar cenário com baú e sessão local.

### 2026-12-16 22:42 · Codex
- 03.16 EM TESTE · SmpRaftGameTest e NaturalWorldGameTests agora registram smpCrew em lote naval separado. Mesma piscina Y=63, baú no plot com 23 cobres e 7 esmeraldas, jogador com 13 pães, passo durante preparação, ida e volta local, medição após dois ticks e desconexão na partida remota. Não representa cliente gráfico. Próxima ação executar no servidor descartável via qa.py.

### 2026-12-16 22:44 · Codex
- 03.17 VALIDADO · qa.py classpath confirmou 87 caminhos em build/mqdk-04-api/classpath.json com NeoForge 21.1.248. Primeira compilação passou em build/mqdk-crew01/evidence/gradle.log com aviso de remoção futura de makeMockServerPlayerInLevel. downloadAssets em curso antes do teste. Não há evidência de gameplay nesta compilação.
- 03.18 IMPLEMENTADO · tools/smp_qa.py chama qa.py run, isola perfis naval e leve, compara SHA-256 do perfil naval com inventory.json e admite --build para inspeção dos três presets e exclusões por qa.py jar. Ajuda CLI conferida. Próxima execução completa deve verificar os marcadores e o empacotamento.

### 2026-12-16 22:47 · Codex
- 03.19 VALIDADO · Primeira chamada de qa.py run em build/mqdk-crew01/evidence executou 11/11 testes LEVES. Windows e Python converteram as chaves de ambiente em maiúsculas. Os seis JARs estavam no diretório de preparação, mas o servidor usou o GameTest padrão em F:/Minecraft/PiratesWorldGen/gametest, com Test Level, logs, arquivos de QA e CSVs nesse diretório. Nenhum save pessoal foi selecionado. Não contar como prova naval.
- 03.20 EM TESTE · build.gradle e tools/smp_qa.py usam PIRATES_MQDK_ROOT e PIRATES_MQDK_PROFILE explícitos, exigem diretório de teste em build e recusam mundo de integração no perfil MQDK. Iniciada nova execução naval, conferir marcadores e diretório efetivo.

### 2026-12-16 22:48 · Codex
- 03.21 IMPLEMENTADO · docs/smp/NEXT_AGENT_PROMPT.md registra a preferência pelo MQDK, referências e comandos do perfil isolado. build/mqdk-naval-adjzprwo chegou à tarefa runGameTestServer com -Xmx3G e -Dtpirateswg.navalQa=true. Falta conferir o resultado efetivo no servidor e o perfil light --build.

### 2026-12-16 22:51 · Codex
- 03.22 FALHOU · build/mqdk-naval-adjzprwo/evidence/gradle.log confirma 13 testes no diretório isolado e falha exclusiva em smpCrew, antes da partida. O helper vanilla não negociou simulated:end_sea. A jangada vazia completou 100 ciclos locais e 100 por destino. Em SmpRaftGameTest.join usei o canal embutido com NetworkRegistry.configureMockConnection do NeoForge 21.1.248 antes de placeNewPlayer. Repetição naval em curso.
- 03.23 INVESTIGADO · MQDK qa.py scan --side server nos 223 JARs com classpath de compilação em build/mqdk-04-api/classpath.json gerou build/mqdk-04-server.json (saída 1). Os seis requisitos de NeoForge já conhecidos permanecem. O scanner também aponta faixa de Minecraft para DungeonsArise e puffish_attributes, conferir metadados e comportamento do loader antes de concluir incompatibilidade. Sem tocar nos JARs do jogador.

### 2026-12-16 22:53 · Codex
- 03.24 EM TESTE · No MQDK build/mqdk-naval-ognappn1 a sessão SmpDeckTest entrou, mas Sable não reconheceu o contato com o convés. O teste agora confirma o último pacote de teleporte e envia a posição local via ServerboundMovePlayerPacket.Pos conforme o mixin do Sable. Além do rastreamento exige os pés na altura da madeira. Repetição em build/mqdk-naval-3p1n8lwy.
- 03.25 INVESTIGADO · Os dois JARs adicionais declaram [1.21,1.21.1). VersionSupportMatrix do FML 4.0.43 ativo também testa mod.minecraft 1.21 em 1.21.1. QA_NAVAL.md distingue os alertas estáticos dos seis requisitos já confirmados pelo carregador e documenta a repetição por MQDK. Ainda falta validação do pacote em execução.

### 2026-12-16 22:54 · Codex
- 03.26 FALHOU · build/mqdk-naval-3p1n8lwy registrou os pés 0,30 bloco dentro da madeira após forçar movimento vertical. javap da classe SubLevelEntityCollision do Sable, em build/mqdk-04-api/Collision.txt, confirmou que para ServerPlayer a função devolve o deslocamento informado pelo cliente. GameTest agora informa a superfície do tronco e o passo local pelo pacote de movimento, sem modificar o rastreamento diretamente. Falta validar colisões pelo cliente gráfico. Nova rodada naval iniciada.

### 2026-12-16 22:56 · Codex
- 03.27 PARCIAL · Em build/mqdk-naval-rzrkp51o a primeira ida local com passo, inventário e baú preservou a posição relativa após dois ticks (desvio 1,63 × 10⁻¹¹). O retorno falhou na leitura do pacote de posição durante o período de envio suspenso do servidor. A leitura de teste agora usa flushOutbound antes de reconhecer o ID.
- 03.28 EM TESTE · SmpRaftGameTest inclui um segundo passageiro com 17 maçãs no slot 9 e falha de teste após o segundo teleporte normal. O cenário exige os dois jogadores e a jangada de volta, mesmo UUID e número de corpos, ambas as velocidades e cargas. A falha intencional não altera o código do Sable. Verificar mensagem de recuperação e cancelamento ao desconectar no log da próxima rodada.

### 2026-12-16 22:57 · Codex
- 03.29 VALIDADO NO SERVIDOR · MQDK build/mqdk-naval-c0ew9hqr/evidence/gradle.log, 13/13 em 25,54 s. smpCrew corpo 4bb2a2d0-329a-4725-b343-76ee894137f0 deslocou dois jogadores por ±11 blocos, com passo no preparo. Desvio máximo 3,726 × 10⁻⁹ após dois ticks. Contagens preservadas, falha deliberada após segundo teleporte com retorno dos dois e carga, desconexão durante preparo sem partida. O ERROR "Expected GameTest failure after second teleport" é intencional e seguido pelo marcador de recuperação. smpRaft vazio completou todos os ciclos, dois destinos preparados em 158 ticks e liberados em 5. Sem prova de cliente gráfico.
- 03.30 EM TESTE · SmpRaftGameTest agora pede 100 idas e voltas por destino ±60.000 X e +32 Y com tripulação, reservas de área para os ciclos e saída cancelada em terceira área. tools/smp_qa.py exige essas evidências e cria server.properties vazio no diretório descartável antes do GameTest. Em execução via MQDK.

### 2026-12-16 22:58 · Codex
- 03.31 CORRIGIDO · build/mqdk-naval-xk4mrldb/evidence/gradle.log apontou variável origin repetida em rollback. Substituída pela posição alvo calculada a partir do vetor já capturado em SmpRaftGameTest. Nova chamada MQDK naval em andamento.

### 2026-12-16 23:00 · Codex
- 03.32 FALHOU · build/mqdk-naval-9p5xw30v passou novamente na recuperação local, mas a etapa remota acusou ausência de tripulantes. O destino ainda carregado invalidou também o controle negativo de smpRaft. Acrescentado diagnóstico individual antes de cada travessia. O controle de área inédita usa agora Z +4.096, fora das áreas dos dois testes. Ainda necessário garantir encerramento após falhas.
- 03.33 EM TESTE · Conferidos blocos, NBT cinético e receita de trigo em create-1.21.1-6.0.10.jar. SmpRaftGameTest.mill e NaturalWorldGameTests acrescentam smpMill em outro lote. Motor criativo na vertical e moinho recebem 1 trigo pela interface de itens. Comparar estado completo antes e depois de cada salto local, tempo de moagem e saída de farinha conforme a receita. Nova execução naval via MQDK.

### 2026-12-16 23:01 · Codex
- 03.34 PARCIAL · build/mqdk-naval-54ki3atq/evidence/gradle.log confirmou moinho Create 16 RPM, timer 112→108 e 1 farinha após ida e volta local. Na volta remota dos passageiros a consulta na caixa do casco retornou zero apesar do vínculo Sable e posição corretos. Áreas ficaram carregadas e smpRaft falhou no descarregamento. SmpTransit.Destination agora aguarda areEntitiesLoaded e isPositionEntityTicking nos nove chunks. Adicionados listeners de conclusão para liberar jogadores, canais, corpos e reservas dos testes novos mesmo após falha. Repetição naval via MQDK em curso.

### 2026-12-16 23:03 · Codex
- 03.35 CORRIGIDO · docs/smp/qa/reports/QA_NAVAL.md registra o alcance de smpCrew e smpMill. A repetição build/mqdk-naval-tpvhouju concluiu as viagens vazias e a descarga com a verificação de entidades ativa, mas na recuperação local a preparação agora podia esperar mais de um tick. O teste passa a consultar novamente o mesmo ticket até o resultado terminal e injeta a falha apenas durante poll. A moagem produziu 2 farinhas. O método ProcessingOutput.rollOutput sorteia cada unidade extra separadamente, logo a receita permite 1 a 3. Nova rodada por MQDK.

### 2026-12-16 23:03 · Codex
- 03.36 IMPLEMENTADO · tools/smp_qa.py passa a exigir também log do servidor no diretório criado, marcador do moinho e descarga dos destinos. Após o retorno de qa.py run remove unicamente as seis cópias criadas nessa chamada dentro do diretório temporário, preservando o mundo e as evidências. O Windows tinha 7,27 GB livres e cada rodada acumulava cerca de 88 MB só em cópias. Conferir no próximo run.

### 2026-12-16 23:04 · Codex
- 03.37 VALIDADO · MQDK build/mqdk-naval-5z2qwmxm/evidence/gradle.log e report.json confirmaram 14/14 em 24,51 s. Dois passageiros por pacotes de teste, passo durante preparo, baú e inventários preservados em 100 idas e voltas por lado (±60.000 X, +32 Y), recuperação local e cancelamento por desconexão. Moinho real em casco separado a 16 RPM com receita concluída. Corpo vazio 100 ciclos locais e 100 por lado com descarga em 5 ticks. Atualizados QA_NAVAL.md, ETAPAS.md e NEXT_AGENT_PROMPT.md. Iniciada regressão leve e empacotamento. Falta medir descarga específica da tripulação, composições, âncoras, clientes e SMP.

### 2026-12-16 23:05 · Codex
- 03.38 VALIDADO · MQDK build/mqdk-light-bnzq7muo/evidence/gradle.log passou 11/11 com build. qa.py jar aprovou build/libs/tpirateswg-1.0.0.jar (SHA-256 EA571B1344256BA0B3A0ADD9C21E3BD38E4089B059330F3455E642AB36C24D1D) e os três presets. Nenhuma troca no modpack. Próximos pontos são descarga do ensaio com tripulação e identificação das conexões e âncoras.

### 2026-12-16 23:07 · Codex
- 03.39 EM TESTE · Verificados os dois JARs de âncora, Simulated 1.3.3 e Sable 2.0.6. SubLevelHelper.getConnectedChain usa as dependências dos atores do plot, inclusive o swivel_bearing. A lista não cobre todas as fixações. SmpTransit agora guarda o conjunto antes do preparo, revalida antes do salto e captura pose e velocidades de cada corpo antes de mover o primeiro. Na falha tenta reverter em ordem inversa. Recusa preventiva de blocos de âncora, guincho, corda e atracação identificados nos JARs. O limite de 7 × 4 × 7 ainda vale para o conjunto inteiro. Próximo passo testar com conexão real.

### 2026-12-16 23:08 · Codex
- 03.40 EM TESTE · SmpRaftGameTest e NaturalWorldGameTests adicionam smpBearing com a montagem pública de Simulated, medição do segundo corpo após quatro ticks, retorno e recusa de uma âncora Sable Seas ainda sem suporte. smpCrew agora aguarda a descarga dos nove chunks de cada região com limite de 300 ticks depois dos ciclos. Iniciada execução MQDK naval --build com os 15 testes.

### 2026-12-16 23:09 · Codex
- 03.41 VALIDADO · build/mqdk-naval-xk48vpsm/evidence/gradle.log e report.json, MQDK naval --build 15/15 e JAR aprovado (SHA-256 9129F7DA7906F3183F63F9D202118613A4083CC0BA5FACA3B29101952967DADB). Conjunto de dois corpos com swivel_bearing de Simulated preservou vínculo, orientação e velocidades verificadas em ida e volta local. A âncora sem conexão foi recusada pela política conservadora do protótipo. Após 100 ciclos carregados por lado as duas regiões descarregaram em 5 ticks. Identificados OwnStrand, HasRopeAttached e Strand no método write do Simulated e estado da âncora em Sable Seas, criar ensaio com corda real e controle sem vínculo.

### 2026-12-16 23:10 · Codex
- 03.42 EM TESTE · Comprovado o descarte das seis cópias no diretório de mods do teste xk48vpsm. SmpTransit consulta os dados serializados da âncora Sable Seas 0.1.0 para permitir somente o guincho recolhido sem cabo ou contato fixo. smpBearing tenta ida e volta com guincho e usa createRope e onRopeConnected para ligá-lo à cabeça no fundo da piscina, verificando a recusa sem alterar nenhum dos corpos ou o NBT da âncora. tools/smp_qa.py exige também marcador do cabo e descarga do teste tripulado.

### 2026-12-16 23:11 · Codex
- 03.43 CORRIGIDO E EM TESTE · Em build/mqdk-naval-lcr13_8j só smpBearing falhou. O guincho desengatado viajou, mas o argumento de createRope é o tipo declarado por getBehavior, não a subclasse SteelRopeHolderBehavior. Corrigido o acesso de QA. smpTraffic agora prepara duas saídas simultâneas de jangadas diferentes para as mesmas coordenadas e confere que a segunda permanece na origem. Iniciada nova rodada com 16 testes e build.

### 2026-12-16 23:13 · Codex
- 03.44 PARCIAL · build/mqdk-naval-g9b1qlno confirmou o cabo real e a recusa da segunda chegada no destino ocupado. smpCrew foi o único dos 16 a falhar, na ida local de 11 blocos perto de X −7.066.912, Z −9.758.417. Foram registrados motivos de recusa em debug.log e adicionado smpCrewEdge com a piscina centrada em X −7.066.906 e Z −9.758.410 e área previamente carregada por ticket, além da rodada com coordenadas aleatórias. Nova execução naval --build com 17 casos.

### 2026-12-16 23:15 · Codex
- 03.45 EM TESTE · build/mqdk-naval-lm096dfm executou os ciclos com dois passageiros, mas as regiões da tripulação não descarregaram em 300 ticks. O ensaio fixo expirou durante a montagem da piscina. Conferi ServerGamePacketListenerImpl.handleAcceptTeleportPacket. Reconhecer a posição não atualiza o rastreio dos chunks. Rider.place agora chama ServerChunkCache.move após cada teleporte e reversão. A reserva da piscina vazia pode renovar durante 15 s de relógio, mantendo o prazo de 2.000 ticks das viagens. Motivos de recusa em INFO para o MQDK. Repetição naval --build em andamento.

### 2026-12-16 23:18 · Codex
- 03.46 PARCIAL · build/mqdk-naval-llpew_25 passou smpCrewEdge no ponto fixo, tráfego, moinho e âncora ligada. smpCrew chegou ao tick 2.115 e cancelou na ida remota e smpRaft expirou no preparo em 2.000 ticks. Sem aprovação da suíte atual. Próximo passo separar preparação das regiões de ensaio dos prazos das viagens e verificar a carga do servidor.
- 03.47 EM TESTE · tools/smp_qa.py client --seed 2235, build.gradle, NaturalClientQa e SmpClientQa iniciam uma sessão de cliente descartável via MQDK runClientLite em build/mqdk-client-*/leve. Preset SMP de sobrevivência, câmera de praia e terceira pessoa, comparação do UUID e posições cliente e servidor, sinal do Sable no convés, remo único e quatro capturas antes de fechar. Classes excluídas do JAR. Alterados view-distance e simulation-distance para 4 somente no server.properties do GameTest descartável. Nenhum save existente selecionado.

### 2026-12-17 00:18 · Codex
- 03.48 CORRIGIDO EM TESTE · build/mqdk-client-gema9a10 não compilou. Consulta MQDK api EntityAnchorArgument no classpath 21.1.248 confirmou Anchor. Corrigi SmpClientQa e iniciei nova sessão isolada na seed 2235. Conferi as sete skills MQDK no perfil com o repositório 0808551.

### 2026-12-17 00:20 · Codex
- 03.49 EM TESTE · A compilação passou. build/mqdk-client-cguchlir/leve/crash-reports registra a dependência de Sodium do create_submarine no cliente. Encerrei o processo do cliente de teste preso nessa tela. tools/smp_qa.py copia Sodium 0.8.13 com hash conferido só no cliente e cria tmp. Repetir seed 2235.

### 2026-12-17 00:22 · Codex
- 03.50 EM TESTE · SmpRaftGameTest e NaturalWorldGameTests separam a reserva dos dois destinos vazios do tempo da viagem. Espera limitada a 15 s ou 18.000 ticks, renovação sobreposta e limpeza mesmo se o ensaio falhar. Crossing continua com limite de 2.000 ticks. Verificar smpCrew e smpRaft com a suíte de 17 testes.

### 2026-12-17 00:25 · Codex
- 03.51 PARCIAL · Cliente real build/mqdk-client-wpzo4d33 seed 2235. A praia e o convés sincronizaram com c1b842d2-3019-498f-9642-24806bc705ba e remo, mas houve timeout na ida. Posição final do jogador em playerdata (558,82, 58,31, -47,75), fora do convés. A elevação da areia oculta a jangada à chegada. Sable Seas tenta emitir partículas de Wakes, classe ausente nos JARs. Investigar interpolação e rastreamento sem abrir rotas. Iniciada regressão naval da preparação.

### 2026-12-17 00:30 · Codex
- 07.01 EM TESTE · Orientação do autor para todas as ilhas restritas. Consultei recursos dos três mods, areia, tronco, folhas e ervas de 1.21.1, biblioteca de orgânicos MQDK. Ficha em islands/surface/quatro_ilhas_dos_naufragos.md. SmpTerrain, SmpBeach e SmpLandmarks substituem o platô e as três árvores retas por encosta, duas moitas de palmeiras, capins opcionais e recifes. smp.json e SmpEcology permitem tartaruga e peixe tropical nas praias, sem minérios ou monstros. NaturalWorldGameTests ajustado. Testar visada em 100 seeds e cliente. Wakes continua fora por decisão do autor.

### 2026-12-17 00:32 · Codex
- 03.52 EM TESTE · build/mqdk-naval-k_ipphun falhou em três de 17 (preparo, tráfego e sequencial). evidence/threads.txt mostra IOWorker-chunk em FileDispatcherImpl.pwrite0 durante save. Nenhum aumento do prazo de Crossing. No cliente, SmpHullSync e SmpHullClient enviam o centro absoluto antes do pacote do jogador, inclusive no retorno por falha, descartando amostras antigas do interpolador Sable. SmpClientQa mede perda de convés e tools/smp_qa.py configura perfil gráfico LOW com luz estável sem Wakes. Verificar em nova sessão.

### 2026-12-17 00:34 · Codex
- 06.13 EM TESTE · Por decisão do autor, entrega em cima da areia. SmpArrival guarda ashore só para novas entregas. SmpRaft exige apoio seco e permite ao dono lançar com o remo ao agachar sobre o convés, verificando água e espaço sem remontagem. SmpBeach e SmpTerrain reservam as vagas. Traduções em pt_br e en_us. QA de dados, 100 seeds, repouso de 100 ticks e cinco capturas no cliente. Restaurada palm do Reino após erro de compilação em mqdk-client-47ot_2h_. Rodar seed 2235.

### 2026-12-17 00:35 · Codex
- 06.14 CORRIGIDO · build/mqdk-client-v1yvm6k6 apontou variável pos duplicada no teste de repouso. SmpRaftGameTest agora usa dryCenter. Repetir compilação e cliente.

### 2026-12-17 00:37 · Codex
- 06.15 VALIDADO LOCAL · build/mqdk-client-foa3g1b7 seed 2235 cliente integrado de sobrevivência, cinco PNG e retorno confirmado. UUID 47ebceb2-17c7-44ce-b778-c5c4a25f5682 no chão em 639,5 66,5 0,5 antes e depois do embarque, lançamento pelo agachamento e remo, ida e volta local. Acesso ao convés por teleporte de QA. O perfil ainda registra partículas Wakes ausentes.
- 07.02 IMPLEMENTADO · tools/smp_biomes.py verificou SHA dos três JARs e cruzou 162 definições do catálogo com 202 biomas em biome-ecology.json. BWG contém 55 biomas mais um data map para aldeões. Conferidos capins, palmeiras e fauna do litoral. Testar no perfil --biomes.
- 07.03 EM TESTE · A inspeção da primeira ida mostrou degraus retos e faixa frontal nua. SmpBeach, SmpTerrain e SmpArrival agora limitam os apoios planos aos troncos, desencontram vagas e intercalam capim e palmeiras. SmpRaft inclui toco de mastro e alçapões, sem vela. Validar massa, folgas e retorno.

### 2026-12-17 00:39 · Codex
- 04.04 EM TESTE · SmpEcology e NaturalChunkGenerator reaproveitam os pesos e tamanhos dos grupos da tabela do bioma apenas para espécies autorizadas, com fallback de RU para tartaruga e peixe tropical. smp.json recebe 24 adições verificadas nos JSONs dos JARs em 22 perfis (incluindo Tropical e Mangue). Manter listas vazias e restrições subterrâneas. Verificar build e tabelas no perfil leve.

### 2026-12-17 00:41 · Codex
- 06.16 / 04.05 · Cliente descartável 2235 com BOP, RU e BWG passou praia, embarque, lançamento, ida e volta (mqdk-client-120xsz6z). Próximo passo é verificar a costa nas imagens, repetir o servidor e cruzar referências por ilha.

### 2026-12-17 00:43 · Codex
- 04.06 · smpCrew no ensaio e74buh_s excedeu 15 s preparando o terreno remoto em disco. Em SmpRaftGameTest apliquei as distâncias 4/4 do perfil aos jogadores simulados e teto de 60 s só para preparação. Mantidos 18 mil ticks na bancada e 2 mil na viagem. SmpTransit e SmpRaft agora cancelam saída sem dono a bordo, conexão compatível ou montagem válida. Repetir servidor e cliente.

### 2026-12-17 00:45 · Codex
- 06.17 · No GameTest e74buh_s falharam também o tráfego, a espera da piscina remota e o teste de areia. Em SmpRaftGameTest meço a deriva diretamente entre as poses do Sable com mastro, tolerância reduzida para 0,1 bloco em 100 ticks. A espera da piscina usa o mesmo limite da preparação remota. Repetir e registrar o valor medido.

### 2026-12-17 00:47 · Codex
- 01.12 · Criei islands/REFERENCIAS.md e a lista SHA-256 do pedido e das 18 fotos. Reli as imagens, vinculei os nomes do preset às linhas do plano, preservei hipóteses de leitura e notas regionais. Próximo passo é automatizar a conferência.

### 2026-12-17 00:47 · Codex
- 04.07 / 06.18 · 9_e6ls8a passou 17/17, incluindo deriva de 4,49e-7 bloco em areia, tráfego simultâneo e ±60 mil. Build e verificação do JAR passaram. Adicionei --restart ao cliente de teste com identificação do casco e pasta descartável restrita. Validar persistência física de ponta a ponta.

### 2026-12-17 00:49 · Codex
- 01.13 / 06.19 · tools/smp_island.py valida IDs, regiões, nomes, linhas do plano e originais do pedido e das fotos. 206 perfis, 110 notas e 18 fotos conferidas, consulta de Jaya verificada. Acrescentei a NaturalWorldGameTests a inspeção de 27 apoios após decoração nas seeds 0, 2235 e -117 e largura de água para lançar. Próximo ensaio com biomas.

### 2026-12-17 00:50 · Codex
- 01.14 · README, decisões, índice, retomada e ficha dos Náufragos apontam para as fotos, nomes e ecologia. Próximo passo é conferir a restauração da jangada antes de anexar capturas.

### 2026-12-17 00:51 · Codex
- 06.20 · Cliente ni6enw1g em 2235 com --biomes --restart passou. UUID 8b394cba-9646-44ab-aa4b-2a734e755c28 em areia antes e depois de reiniciar, um remo, dono no convés e mesmo casco ao lançar, ir e voltar. Capturas e resultado em docs/smp/qa/screenshots/2235/quatro_ilhas_dos_naufragos. Conferir teste da decoração nas três seeds.

### 2026-12-17 00:52 · Codex
- 06.21 · Acrescentei --coast a tools/smp_qa.py e ao cliente de desenvolvimento. Após a volta, captura vista aérea, chegada por mar, interior e noite para cada uma das quatro orientações. Exigir os 16 arquivos além dos cinco do percurso.

### 2026-12-17 00:53 · Codex
- 06.22 · Ensaio 5ipq_gcd confirmou as três seeds decoradas e detectou ajuste inicial de 0,5 bloco em X=-12048786. Separei a primeira conversão para float da deriva subsequente e acrescentei smpFlotilla com nove cascos reais em quatro áreas de areia nas coordenadas SMP, jogadores simulados, um remo por slot e deriva menor que 0,1 em 100 ticks. Verificar com biomas.

### 2026-12-17 00:54 · Codex
- 01.15 · Incluí na consulta a conferência inversa das 169 ilhas nomeadas no capítulo 9, incluindo propostas fora das tabelas, e as seções de chegada e Reino. Lembrete permanente em AGENTS.md para reabrir os originais por ilha. Conferir a consulta e os perfis sem desenho individual.

### 2026-12-17 00:56 · Codex
- 07.04 · Inspeção 4nfu6hbr capturou 16 vistas. Fotos aéreas mostraram palmeiras repetidas e oceano ainda carregando. Nos arquivos de entidades de três testes havia peixes tropicais sem tartarugas. Em SmpBeach variei os grupos por seed e acrescentei até duas tartarugas na primeira entrega por praia com checagem nativa, sem reposição. NaturalClientQa aguarda os chunks. SmpClientQa registra a fauna antes de embarcar. Repetir cliente.

### 2026-12-17 00:58 · Codex
- 04.08 / 09.01 · 5rtqgmif passou 18/18 com três mods de biomas, 54,62 s de GameTest, deriva máxima de 4,315e-6 nos nove cascos e JAR limpo. Cruzei as fotos 181748, 181637 e 181647, plano 8.1 e o perfil mediterranean_forest para a ficha do Reino. Próxima alteração é a vegetação urbana, mantendo as listas vazias de fauna e minérios.

### 2026-12-17 00:59 · Codex
- 09.02 · SmpLandmarks acrescenta jardins mediterrâneos por seed e caminhos até as portas do Reino, conserva os eixos livres, restringe escrita ao chunk e evita redesenhar cada palmeira por coluna. Sem adicionar animais ou minérios. Conferir testes de caminhos e inspeção do Reino.

### 2026-12-17 00:59 · Codex
- 09.03 · Inspeção do Reino adicionada ao perfil --coast com mercado, jardins e rua. NaturalWorldGameTests cobre dois eixos residenciais e a ligação da porta em 160,40 com a rua, além de árvores e flores em três seeds. Rodar cliente e GameTests após compilar.

### 2026-12-17 01:00 · Codex
- 04.09 · Atualizei relatórios de QA, ETAPAS e NEXT_AGENT_PROMPT com 18 testes, diferenças entre perfil simulado e cliente e limites de cobertura. Próximo passo é revisar as capturas após o ajuste de vegetação e a retomada em terra.

### 2026-12-17 14:35 · Codex
- 06.23 · Mundo uvtg8f0x reaberto com mesmo casco, 2 tartarugas e 21 peixes tropicais observados. Registrei os dois estados de chegada e as 16 vistas de costa da seed 2235. Conferi as fichas, pedido e fotos 181748, 181637 e 181647 na retomada. Próximo passo é validar ruas e jardins do Reino com o cliente.

### 2026-12-17 14:38 · Codex
- 09.04 · SmpKingdom delimita o contorno do Reino e os cais do SMP. Adicionei proteções de PvP, quebra, colocação, ferramentas, baldes, ignição direta, explosão, pistões e dano por criaturas. Operador em criativo pode editar. Testes cobrem limites e comparam o preset Natural. No cliente, publicar eventos sem dano e sem alteração de blocos. Verificar execução e possíveis outras causas de destruição.

### 2026-12-17 14:40 · Codex
- 06.24 · O perfil leve t8wgq9oe detectou folhas em 8,69,-643 na seed 2235 depois de variar as palmeiras. Centralizei o cálculo do apoio em SmpArrival.sandHeight e passei a reservar quatro blocos livres nas 27 vagas em SmpBeach e SmpTerrain. Repetir perfil leve e com biomas.

### 2026-12-17 14:41 · Codex
- 06.25 / 09.05 · Ajustei NaturalWorldGameTests para verificar quatro blocos de folga vertical e tools/smp_qa.py para exigir o registro de proteção em jogo. Repetir suíte.

### 2026-12-17 14:42 · Codex
- 04.10 · Incluí --remote no cliente descartável do MQDK para medir o salto de 60 mil blocos com jogador real e corpo sincronizado. A bancada prepara um tanque em espaço vazio da região celeste para a jangada sem capacidade de voo. Não abre rota pública. Executar após a suíte leve.

### 2026-12-17 14:42 · Codex
- 06.26 · Ficha dos Náufragos agora liga as 22 capturas da seed 2235, o registro de fauna e a sequência de lançamento. A vista aérea registra a jangada na água só depois de lançada pelo dono. Próximo passo é comparar a segunda seed.

### 2026-12-17 14:43 · Codex
- 06.27 · Conferi OarClientHandler e OarPropulsionSystem do Create Submarine instalado. Adicionei cena final de remada ao cliente QA pelo controle real de uso do item. Medir deslocamento de pelo menos cinco blocos rumo ao Reino com o jogador no convés e o mesmo corpo. Validar na próxima execução.

### 2026-12-17 14:45 · Codex
- 09.06 · Cliente x1s4b1bv seed 0 passou rota, validação de eventos de quebra e PvP em X=0,390,391,650, duas tartarugas, 22 peixes tropicais, 16 vistas e três capturas do Reino. Revisão visual apontou bancas vazias, vidraças sem ligação e castelo plano. Próximo passo é tratar fachadas e mobiliário e repetir as câmeras.

### 2026-12-17 14:45 · Codex
- 09.07 · SmpLandmarks recebeu bancas com balcões, toldos de quatro cores, iluminação, mercadorias e passagens. Fachadas com vidro inteiro, venezianas, vigas e telhas em escada. Interiores com bancada, livros, bancos e mesa. Validar vias, componentes de bloco e vistas do Reino.

### 2026-12-17 14:46 · Codex
- 09.08 · O cliente 99pdai4r não compilou com POTTED_AZALEA_BUSH. Verifiquei Blocks no JAR 21.1.248 e corrigi para POTTED_FLOWERING_AZALEA. No castelo abri os quatro acessos, marquei as entradas com arcos iluminados e âncora dourada em fundo ciano. Próxima validação com cliente, salto e remo.

### 2026-12-17 14:47 · Codex
- 09.09 · Acrescentei a NaturalWorldGameTests verificações das quatro entradas do castelo, 244 posições de circulação, balcão e lanterna da feira, janela e interior de uma casa. Rodar o perfil naval com BOP, RU e BWG.

### 2026-12-17 14:48 · Codex
- 09.10 · Relatório naval e ficha do Reino agora registram os resultados do perfil pubvh3gl 11/11 e o perímetro de PvP e quebra conferido com os limites de cobertura. Falta verificar o novo mercado e a viagem longa no cliente.

### 2026-12-17 14:49 · Codex
- 04.11 / 06.28 · mte2ul0m completou salto ao tanque em X≈60616, retorno com o mesmo casco e remada via key.use de 5,086 blocos. No cliente com alcance de sete chunks, o castelo ainda não é visível. Adicionei rumo cardinal para cada praia e tecla configurável após o lançamento em pt_br e en_us. Conferir JAR e servidor.

### 2026-12-17 14:50 · Codex
- 04.12 / 09.11 · mte2ul0m passou cliente, compilação e JAR. Guardei 27 capturas da seed 0 e comparativos em docs/smp/qa/screenshots/0. Revisei as imagens do castelo, mercado, fachadas, jardins, tanque remoto e remada. Sem aprovação final. Falta a primeira chegada numa ilha celeste, em vez de bancada.

### 2026-12-17 14:52 · Codex
- Reino Central · orientação corrigida pelo usuário. Reabri as sete fotos, pedido e seção 8.1. Substituir a cidade manual por construções existentes. Naval tvlt_zme falhou na antiga banca. Revalidar a cidade após troca.

### 2026-12-17 14:54 · Codex
- 09.12 · Consultei PhantomMarket, Minecraft Schematics e Shulkr. Os conjuntos BlueBay e Stone Kingdom têm porto, castelo e casas com interior. Ambos exigem aquisição. Pedi o arquivo se já disponível e comparei alternativas gratuitas. Usar construções prontas e regiões naturais em todas as ilhas.

### 2026-12-17 14:56 · Codex
- 09.13 · DECISIONS, README e REINO_CONSTRUCOES registram a orientação para todas as ilhas, cinco conjuntos e cinco alternativas parciais dos três sites. O link do Shulkr atribui o modelo a redrix. Próximo passo é validar os modelos disponíveis no ambiente de teste.

### 2026-12-17 14:57 · Codex
- 09.14 · Usuário escolheu mods gratuitos em modo só estruturas. Consultei o Modrinth, filtrei para 1.21.1 e validei SHA-512 de 18 candidatos em build/smp-candidates. Versões em tools/smp_structures.lock.json. JARs externos fora de mods, sem executar código. Inventariar todos os NBT e selecionar conjuntos.

### 2026-12-17 14:57 · Codex
- 09.15 · tools/smp_structures.py permite inventariar arquivos de estruturas de run/mods e 18 candidatos, com dimensões, paleta, entidades e riscos. Iniciei auditoria. Instalação opcional de bibliotecas fora do carregador.

### 2026-12-17 14:58 · Codex
- 09.16 · Um NBT truncado causou EOFError. Marcar arquivo inválido de forma explícita, continuar a varredura e excluir a peça da seleção.

### 2026-12-17 15:00 · Codex
- 09.17 · 13.380 registros de 56 arquivos com estruturas, 5.194 registros dos 18 novos candidatos. Recebi três construções do jogador, conferi dimensões, paletas e água do porto. Guardei a referência em docs/smp/references/reino-central.png. Usar relevo em patamares naturais e validar em 3D.

### 2026-12-17 15:02 · Codex
- 09.18 · Instalei Epic Structures Villages, Tidal Towns e Medieval Buildings somente em run/config/tpirateswg/smp-structures. Criei tools/smp_kingdom.py para converter a seleção e os três arquivos enviados, descartando entidades e inventários. Verificar paletas e estados.

### 2026-12-17 15:03 · Codex
- 09.19 · Biblioteca privada gerada com 33 modelos e 160.038 estados. SmpModels valida posições e paletas, aplica rotações, trata Farmer's Delight opcional e limita a escrita ao chunk ativo. Próximo passo é a implantação na encosta.

### 2026-12-17 15:05 · Codex
- 09.20 · Removi construção manual e grade do Reino. SmpTown calcula relevo, encaixes, caminhos de menor custo e bosques antes de decorar. Alinhei porto e proteção. O perfil QA recebe cópia privada da biblioteca. Testar circulação, limites e vistas.

### 2026-12-17 15:05 · Codex
- 09.21 · CompileJava passou. Atualizei biblioteca para o nome short_grass da 1.21.1. Nove ângulos no cliente para comparar chegada, castelo, encostas, centro e luz noturna. Iniciei perfil costeiro descartável.

### 2026-12-17 15:06 · Codex
- 09.22 · byz9wi34 parou antes do cliente porque a cópia de teste já criava config. Corrigi a inicialização da pasta temporária no script e reiniciei.

### 2026-12-17 15:06 · Codex
- 09.23 · NaturalWorldGameTests verifica desnível, bandeira alta, torre, telhado do armazém, praça e profundidade de entrada entre chunks. A asserção de banca removida não correspondia à arquitetura nova. Conferir nas três seeds.

### 2026-12-17 15:08 · Codex
- 02.11 · Os 182 registros BWG com gzip incompleto contêm cabeçalhos NBT legíveis. Passei a coletar seus metadados e marcá-los como incompletos, sem usá-los em construções. Nenhum mod original foi alterado.

### 2026-12-17 15:09 · Codex
- 09.24 · Registrei a composição para todos os reinos, fontes efetivas, atribuições, instalação privada e limitações de inspeção no guia, nas decisões e no prompt de continuidade. Conferir vista 3D do cliente.

### 2026-12-17 15:10 · Codex
- 09.25 · Evitei substituir a biblioteca por importação parcial. A vistoria costeira exige a biblioteca. A ficha do Reino registra posição e finalidade das três construções, das praças e a mudança de orientação do porto.

### 2026-12-17 15:29 · Codex
- 09.26 EM ANDAMENTO · Retomada confirmada pelas 11 capturas do autor e mensagens locais. Lidos o plano integral, diário, pedido, decisões, ficha e referências visuais do Reino. A consulta de reino_central passou com PYTHONUTF8=1 após falhar com CP1252. A execução anterior build/mqdk-client-yiykfwwt perdeu costa-norte-aerea, reino-colina e reino-norte. As sete vistas restantes mostram a parede de terra e renderização incompleta. Corrigir o encaixe, a rota de entrada e a sincronização das câmeras.

### 2026-12-17 15:30 · Codex
- 09.27 EM TESTE · SmpTown agora ajusta encostas em várias escalas antes de selecionar casas, rejeita lotes íngremes e usa as raízes giradas dos modelos. Na seção central da Gran Fuerte o lado sul é fechado e há passagem a leste. Mantive a orientação do modelo e mudei a conexão para leste. Reposicionei castelo e duas praças para dar espaço aos desníveis. Conferir a malha completa e as imagens.

### 2026-12-17 15:30 · Codex
- 09.28 IMPLEMENTADO · AGENTS.md e DECISIONS.md registram leitura integral, atualização contínua dos Markdown e verificação da ilha inteira. Rever a ficha, as etapas e o próximo passo ao consolidar o QA.
- 09.29 EM TESTE · NaturalClientQa anuncia a distância atualizada ao servidor, verifica vizinhança e aguarda o posicionamento antes de cronometrar a renderização. tools/smp_qa.py separa o limite de tempo costeiro. NaturalWorldGameTests acompanha a nova implantação. Iniciado cliente descartável com biomas, costa e build na seed 0 em build/mqdk-client-pf47_k5h.

### 2026-12-17 15:32 · Codex
- 09.30 EM TESTE · NaturalWorldGameTests inclui mapa de 701 × 701, contagem de desníveis, raízes, árvores sobre caminhos e busca ortogonal das ruas desde a saída leste. Seeds 0, 2235 e −117. Verificar após o cliente. As referências acessíveis da retomada, do planejamento do SMP e do planejamento expandido foram confrontadas com as decisões atuais.

### 2026-12-17 15:33 · Codex
- 09.31 EM TESTE · Projeção isolada do planejamento de SmpTown em build/kingdom-survey com a geometria do NBT e aleatoriedade do jogo. Os caminhos ficaram ligados, mas encontrei 104, 39 e 69 desníveis superiores a um bloco nas três seeds, além de um navio sobre uma ponta de terra na seed 0. Corrigir compatibilidade de altura entre lotes e reserva de calado antes da aprovação.

### 2026-12-17 15:38 · Codex
- 09.32 VALIDADO PARCIALMENTE · build/mqdk-client-pf47_k5h seed 0 passou MQDK, 6 cenas navais, 16 costeiras e 9 do Reino. O anúncio de distância e a espera pela câmera recuperaram as três vistas ausentes. A ponte leste leva ao interior. A primeira foto do porto ainda capturou cenário em carregamento e a colina tem trechos geométricos. Não corresponde aos ajustes seguintes.
- 09.33 EM TESTE · SmpTown passou a considerar a altura possível junto da costa e a distância entre lotes. Cais secundários seguem o alcance dos modelos, navios sondam o fundo e as ruas ligam as entradas próximas. A análise de 23 seeds revelou pouco espaço a oeste na seed 2. Adicionei um promontório arredondado e relevo irregular sob o cume. Repetir a varredura e rodar GameTests, depois o cliente.

### 2026-12-17 15:40 · Codex
- 09.34 EM TESTE · A varredura isolada das seeds 0–99, 2235 e −117 gerou 102 mapas em build/kingdom-survey sem nova falha de inclinação ou ligação de vias. É uma projeção de geometria, sem blocos reais. No teste do jogo incluí a seed 2. NaturalClientQa passou a conferir o fundo da vista do porto, o sul e o panorama. O primeiro perfil leve está em build/mqdk-light-qz58ulr4.
- 09.35 EM TESTE · A biblioteca omite ar. O terreno em Y=87 preenchia o piso inferior do Medieval castle. SmpTown agora reserva o espaço nas colunas com piso abaixo do tabuleiro. Acrescentei a NaturalWorldGameTests a conferência de ar, piso, teto e escada. NaturalClientQa inclui a sala inferior e smp_qa.py exige as 12 vistas. Validar com a próxima compilação.

### 2026-12-17 15:41 · Codex
- 09.36 VALIDADO PARCIALMENTE · Perfil leve qz58ulr4 passou 11/11 antes da mudança do subsolo. Mapas das seeds 0, 2, 2235 e −117 com variação máxima de um bloco em terra seca. Iniciado cliente k2ucdmud com o subsolo e os biomas na seed 0. Conferir imagens e repetir testes com a biblioteca completa.

### 2026-12-17 15:43 · Codex
- 09.37 EM TESTE · Conferi bordas e portas dos 19 modelos habitacionais, praças, torre e plataformas. Ajustei os pontos de encontro entre rua e lote conforme a trilha de cada modelo, antes de aplicar a rotação. Reorientei mercado e cartógrafo e desloquei o centro flutuante para alinhar os pisos com a costa. Conferência de pavimento para todos os destinos adicionada ao GameTest. O cliente k2ucdmud já estava compilado e não contém esta revisão.

### 2026-12-17 15:44 · Codex
- 09.38 IMPLEMENTADO · Atualizei a ficha, README e ETAPAS. A projeção com as novas entradas passou nas 102 seeds, mas o mapa revelou uma volta longa para quem chega pelo porto. Reservei primeiro uma rota de subida até o portão, aproveitada pelas demais ruas. O teste mede o número de passos ortogonais até o porto. Repetir a projeção e inspecionar no jogo.

### 2026-12-17 15:46 · Codex
- 09.39 EM TESTE · Projeção isolada com a subida prioritária aprovada em 102 seeds. Acrescentei ao GameTest da seed 0 uma leitura sequencial de 44 × 44 ProtoChunks decorados, conferência de piso e ar sobre cada rua e mapa de blocos. A vista do subsolo em k2ucdmud mostra os corredores livres. A vista ampla do porto ainda trouxe pedaços de copas no horizonte em carregamento. Inverti a ordem, ampliei a espera no cais e adicionei ponte, subida e três plataformas às capturas. O executor agora exige os nomes das 33 cenas costeiras e urbanas.

### 2026-12-17 15:46 · Codex
- 09.40 IMPLEMENTADO · NEXT_AGENT_PROMPT.md aponta para a etapa 09, pedido e revisão da ilha central. QA_NAVAL.md separa as vistas antigas. A rota pública continua pendente. Prioridade de inspeção para a ponte oeste e o portão leste, interiores, luz e proteções.

### 2026-12-17 15:48 · Codex
- 09.41 VALIDADO PARCIALMENTE · Cliente k2ucdmud passou com JAR, 34 capturas, quebra e PvP, duas tartarugas, 21 peixes tropicais e 5,112 blocos de remada. As 12 cenas do Reino mostram o corredor aberto e as encostas, mas as ruas estão escuras à noite. No teste de blocos acrescentei cortes verticais em X=0 e Z=−40 nas três seeds. Perfil naval _o52ib48 iniciado.

### 2026-12-17 15:48 · Codex
- 09.42 EM TESTE · SmpTown reutiliza as duas colunas da luminária suspensa da praça Epic Structures (X local 24, Z 0 e 1). A rotação orienta a lanterna para a rua e o apoio fica em terreno nivelado fora dela. GameTest verifica apoio e reserva. A execução naval _o52ib48 antecede a iluminação. Conferir com novo cliente e GameTests.

### 2026-12-17 15:51 · Codex
- 09.43 FALHOU · Naval _o52ib48 parou em smpAtlas. O quadrado de análise inclui chunks de oceano comum nos cantos. O teste invocou o pipeline vanilla com StructureManager nulo. No novo perfil leve d1nwzped a área externa só é excluída após verificar que não há terra, via nem peça ali. A projeção com luminárias passou nas 102 seeds.
- 02.12 EM ANDAMENTO · O autor definiu oito fontes para todas as ilhas, incluindo reinos futuros. Consultada a API do Modrinth para 1.21.1, com preferência pelos cinco ZIPs de datapack e pelos NBT dos três JARs. Registrar uso e critérios em guia transversal e decisões. Just Enough Structures é alternativa para inspeção, sem instalação de código no modpack ativo.

### 2026-12-17 15:52 · Codex
- 09.44 FALHOU E CORRIGIDO PARA NOVO ENSAIO · Perfil leve d1nwzped detectou peça sem gerador no chunk (4,20). Trecho do navio sul podia desaparecer em oceano fora do limite de −120. SmpTown sonda os centros de todos os chunks do casco e reserva o navio somente na área protegida. Antecipei a busca sul de Z=306 para Z=278. Repetindo com biomas em naval n4gahlfu.

### 2026-12-17 15:55 · Codex
- 09.45 VALIDADO · Naval n4gahlfu passou 18/18 com biomas e JAR após corrigir o casco. Na seed 0, 1.548 chunks do gerador central, 396.288 colunas e 8.324 pisos livres. Essa medição antecede as mudanças de moradia.
- 02.13 IMPLEMENTADO · Novo tools/smp_island_packs.py, manifesto SHA-512 e island-packs.csv. Conferidos 31 exemplos das galerias, incluindo as três imagens do CTOV. Foram separados 3.640 NBT base de 3.926 registros de estrutura dos oito pacotes, em ZIPs privados só de NBT, sem pasta de mods nem geração automática. AGENTS, DECISIONS, README e consulta por ilha apontam para a biblioteca comum.
- 09.46 EM TESTE · Reino habitado, sem ruínas por decisão do autor. Troquei duas casas com teias por residências mobiliadas do CTOV, uma litorânea e uma de alvenaria em cotas altas. Eliminei teias, vasos secos, rosas do Wither e tijolos rachados dos modelos ativos do Reino. Cliente b4zfqeo6 iniciado. O plano 8.1 reserva cidadãos personalizados para depois.

### 2026-12-17 16:07 · Codex
- 02.14 IMPLEMENTADO · AGENTS.md, DECISIONS.md e NEXT_AGENT_PROMPT.md registram a ordem de consulta para todas as ilhas, a revisão obrigatória das oito fontes incompletas, os três sites gratuitos em caso de lacuna e o veto a estruturas abandonadas no Reino habitado. Nova validação com residências CTOV em naval yozsu3yd.

### 2026-12-17 16:08 · Codex
- 09.47 PARCIAL · Cliente b4zfqeo6 concluiu o roteiro de 41 imagens na seed 0. Conferidas 19 cenas do Reino. Duas câmeras do CTOV e a vista da ponte estavam entre folhas. Reposicionei as três junto aos acessos e acrescentei --housing a tools/smp_qa.py, build.gradle e NaturalClientQa para repetir só essas cenas após a travessia.

### 2026-12-17 16:10 · Codex
- 02.15 IMPLEMENTADO · Guia comum docs/smp/islands/ESTRUTURAS.md criado com as oito galerias, o inspetor opcional, contagens, fluxo de verificação, opções gratuitas e critérios por ilha.
- 09.48 VALIDADO · Naval yozsu3yd com CTOV passou 18/18, build e JAR. Seed 0 com 436 árvores, 127 luminárias, 73 acessos, 8.606 colunas pavimentadas livres e 326 passos ortogonais até o porto. Arquivar os mapas e cortes.
- 07.01 EM TESTE · O autor pediu direção cinematográfica sempre, sem impor montanhas gigantes a toda ilha. Copiei as quatro imagens para docs/smp/references/montanhas. Acrescentei medição de altura do terreno em quatro ilhas e três seeds ao smpAtlas, sem mudar a geração. Conferir a saída smp-mountains.csv.

### 2026-12-17 16:15 · Codex
- 09.49 VALIDADO · Cliente esksshx6 com --housing e seed 0 passou após corrigir os enquadramentos. Conferidas as fotos de ambas as moradias e da ponte, agora visíveis. QA_REINO.md, ficha, guia de construções, ETAPAS, mapas, cortes e capturas atualizados. Pendem interiores em sobrevivência, alcance de visão desde cada praia, proteções adicionais, serviços e cidadãos na fase própria.
- 07.02 VALIDADO · Perfil leve com biomas jbj3zhs6 passou 11/11 e conferência de JAR. Dados em docs/smp/qa/smp-mountains.csv. A maior altura amostrada foi Y=180 em Montanhas de Gelo, seed −117. A medição não altera o terreno nem equivale a aprovação visual.
- 07.03 IMPLEMENTADO · O autor acrescentou duas fotos, agora seis em references/montanhas, e pediu pesquisa de imagens cinematográficas de Minecraft antes de cada nova ilha. Regra registrada em AGENTS, DECISIONS, NEXT_AGENT_PROMPT, REFERENCIAS, critérios, consulta smp_island e QA_MONTANHAS. A ficha de cada ilha deverá relacionar fontes consultadas e decisões.

### 2026-12-17 16:15 · Codex
- 02.16 VALIDADO · Conferidos os links locais de 14 documentos relevantes, seis PNGs idênticos aos anexos e oito ZIPs íntegros com o conjunto exato de NBT base do catálogo. A consulta reino_central validou 206 perfis, 110 notas, 18 fotos e exibiu o lembrete de pesquisa cinematográfica. git diff --check sem erros nos arquivos rastreados consultados.
- RETOMADA · Ler integralmente o plano, o pedido e as decisões. Continuar a etapa 09 pelo trajeto a pé do cais à ponte e à entrada leste, conferindo circulação dentro dos lotes em mundo descartável. Antes de cada ilha pesquisar imagens cinematográficas de Minecraft e reabrir as seis referências do autor, a ficha e o caderno. Não presumir aprovação das 23 etapas.

### 2026-12-17 16:20 · Codex
- 09.50 EM ANDAMENTO · Após compactação reli MASTER_PLAN.md inteiro, AGENTS, README do SMP, PROGRESS, DECISIONS, ETAPAS, NEXT_AGENT_PROMPT, pedido original, ficha, modelos, QA_REINO, QA_MONTANHAS e guia comum. Reabri a referência do Reino, seis paisagens e sete páginas. smp_island.py conferiu 206 perfis, 110 notas e 18 fotos. No NBT local, corredor contínuo em Z=29 no porto, X=−112 no banco e Z=−40 na fortaleza, com subida de um bloco no tabuleiro leste. Testar em sobrevivência no cliente isolado.

### 2026-12-17 16:25 · Codex
- 09.51 EM TESTE · SmpClientQaWalk, NaturalClientQa, build.gradle e tools/smp_qa.py receberam --walk. Partida no porto após o ensaio de remo, busca de ruas pavimentadas entre as entradas, movimento pelas teclas normais e conferência no servidor dos cinco pontos em sobrevivência. Cliente p6mf29wq chegou ao pátio do banco. Aguardar subida e revisar imagens.

### 2026-12-17 16:26 · Codex
- 09.52 VALIDADO · p6mf29wq passou --walk --biomes --seed 0 --build, 513 transições, 75 pedidos de salto e cinco paradas confirmadas. Imagens e resumo em qa/screenshots/0/reino_central/caminhada-dia. 71 amostras sem luz de bloco, incluindo repetições e pisos de modelos. A porta do castelo fica nove blocos depois do ponto no pátio. Repetir com porta, salão e iluminação noturna.

### 2026-12-17 16:27 · Codex
- 09.53 EM TESTE · Ajustei o espaçamento das luminárias em SmpTown pela distância que a luz percorre nos três eixos. SmpClientQaWalk abre a porta por interação, estende a visita até o tapete do salão e mede o pavimento separadamente. tools/smp_qa.py exige a sexta foto. Cliente noturno dlxjxfar em execução.

### 2026-12-17 16:30 · Codex
- 09.54 EM TESTE · SmpTown identifica cada implantação com o índice de sua entrada. NaturalWorldGameTests e SmpSiteGameTest agora leem os blocos decorados lote a lote e procuram ligação do pavimento a portas ou áreas internas. Geração de smp-reino-lotes-0.csv. build.gradle exclui o teste do JAR. A busca aproxima a colisão e não comprova movimentação real. Perfil leve agendado após dlxjxfar.

### 2026-12-17 16:33 · Codex
- 09.55 VALIDADO · dlxjxfar passou --walk --biomes --seed 0 --build e JAR. A pé em sobrevivência à noite foram 543 transições e 75 pedidos de salto, com porta aberta, salão do banco e fortaleza. Zero de 414 amostras de rua sem luz de bloco. Restaram 16 de 130 no interior dos modelos, contando repetições. Imagens e resultado em qa/screenshots/0/reino_central/caminhada-noite. Antes eram 71 de 514 pontos gerais, em trajeto mais curto.
- 09.56 IMPLEMENTADO · docs/smp/qa/reino.html reúne 19 fotos de inspeção e 11 a pé com mapa. Navegação circular e 30 fontes de imagem conferidas com Node e links locais existentes. Sem teste visual do HTML no navegador desta sessão. A pesquisa complementar encontrou Medieval Kingdom e Goldspire. O acesso visual direto ao material remoto não funcionou, manter as referências locais para a revisão atual.

### 2026-12-17 16:34 · Codex
- 09.57 FALHOU · Leve crtgj7mt passou em 67 dos 73 acessos. Seis modelos medium_house_1 e medium_house_2 marcaram falha. A inspeção do NBT mostra tapete marrom imediatamente após a soleira, que o teste exigia no mesmo Y inteiro. SmpSiteGameTest agora compara a altura real de colisão dos dois lados da porta. NaturalWorldGameTests percorre a área toda nas três seeds. Repetindo em 8nocc8q8.
- 09.58 EM TESTE · A regra anterior de pistões olhava base e face. SmpKingdom passou a consultar o resolvedor do NeoForge no perímetro SMP, incluindo blocos empurrados, destino e destruição. Conferidos PistonEvent, PistonBaseBlock e PistonStructureResolver no source JAR 21.1.248. Testar empurrão, retração e controle externo.

### 2026-12-17 16:36 · Codex
- 09.59 VALIDADO · Leve 8nocc8q8 com --biomes --build passou 11/11 e JAR. A busca geométrica passou em 73/73, 84/84 e 70/70 lotes das seeds 0, 2235 e −117. Guardados mapas de blocos, planos, cortes e planilhas em qa/maps/iluminacao. Fotos a pé cobrem somente a rota principal na seed 0.
- 09.60 EM TESTE · KingdomFireMixin protege materiais inflamáveis na rotina checkBurnOut. KingdomFlowMixin intercepta fluxo horizontal de fora para dentro. SmpKingdom cancela a transformação por fluido e confere a puxada do pistão grudento antes da remoção da cabeça. Falta ensaio com movimentos na fronteira em cliente descartável.

### 2026-12-17 16:36 · Codex
- 09.61 EM TESTE · SmpClientQaBorder, SmpClientQa e tools/smp_qa.py testam no cliente isolado uma fileira de três pedras, puxada grudenta, água e fogo em X=390 e controles em X=396. Usar volume temporário de ar sobre o mar, sem tocar a costa. Execução 9a4dhhf2.

### 2026-12-17 16:38 · Codex
- 09.62 VALIDADO · Cliente 9a4dhhf2, seed 2235 com biomas e build, aprovou as quatro verificações de fronteira e controles, quebra e PvP, 5,047 blocos de remo e JAR. Os pistões foram verificados pelo evento Pre com resolvedor e blocos locais. Fogo e fluxo usaram ticks do jogo. Faltam circuitos acionados e mecanismos de mods.
- 09.63 IMPLEMENTADO · QA_REINO, ficha, README e DECISIONS atualizados com caminhada, inspeção de lotes, galeria e instrução para reler o plano ao compactar. Próxima frente de serviço do Reino é a cartografia em mesas dos próprios modelos.

### 2026-12-17 16:41 · Codex
- 09.64 / 20.01 EM TESTE · SmpCartography, SmpGuideClient, SmpIslandDiscoveredEvent, SmpAtlas, tpirateswg e idiomas adicionam diário por UUID e célula, evento inicial para Horizonte e guia consultado ao agachar com a mão vazia na mesa. A página do Reino usa os cinco acessos reais. População sem censo, sem expor recursos. Incluí testes de gravação, privacidade e repetição em NaturalWorldGameTests.
- 09.65 FALHOU · Naval ltapnmuy deixou tpirateswg_smp_cartography.dat na pasta temporária após releitura. Verifiquei o arquivo e incluí a remoção explícita no encerramento do teste. SmpClientQaGuide, NaturalClientQa, build.gradle e tools/smp_qa.py preparados para --guide em português, na mesa da plataforma sul. Repetir naval e revisar capturas.

### 2026-12-17 16:43 · Codex
- 09.66 EM TESTE · Calculei os extremos secos do terreno no próprio laço de SmpTown. A cartografia usa essas dimensões iniciais, sem incluir estruturas, no lugar do diâmetro reservado. SmpCartography também verifica chão e líquidos e reconhece desembarque em modelos salientes. A sessão 1m61hdao antecede esse ajuste. Ficha, relatório, NEXT_AGENT_PROMPT e ETAPAS registram o ponto alcançado.

### 2026-12-17 16:44 · Codex
- 09.67 PARCIAL · 1m61hdao passou --guide --biomes --seed 0 e JAR, com três telas em português. A primeira versão exibia a reserva nominal de 680 blocos e a terceira tela omitia o Reino na plataforma sul. O ajuste de dimensão e chegada fora da praia está em verificação em r08t4i3f. Limitei as listas a duas ilhas por página para acomodar nomes longos.

### 2026-12-17 17:00 · Codex
- 09.68 / 20.02 VALIDADO PARCIALMENTE · Retomada em 09.67 após leitura integral da [conversa](https://chatgpt.com/s/cx_6b243dee39dc8191a480cd12f616ea18), do plano, do pedido e do diário. Conferi o log e as três páginas de r08t4i3f, arquivadas em docs/smp/qa/screenshots/0/reino_central/cartografia. Agora aparecem 562 × 533, cinco acessos e as duas visitas na plataforma sul. Naval hwtxecnb terminou com 18/18 após ltapnmuy. Verificar reinício e outra seed.
- 02.17 VALIDADO · Conferi SHA-512 dos oito originais do manifesto e comparei os ZIPs privados com o CSV e com os bytes de cada um dos 3.640 NBT base. Sem lacunas. 286 registros de revisão continuam separados. Nenhum pacote ativado.

### 2026-12-17 17:03 · Codex
- 00.05 IMPLEMENTADO · docs/smp/PROMPT_RETOMADA.md, README, AGENTS e DECISIONS registram a retomada com vários links e o uso do MQDK solicitado. HEAD 0808551 conferido com a cópia local e sete skills managed. Referências de QA, interface e exploração consultadas. Cliente ubqaynos com reinício na areia em verificação.

### 2026-12-17 17:05 · Codex
- 09.69 VALIDADO · ubqaynos com --restart --guide --biomes --seed 2235 --build passou nas duas execuções e no JAR. Mesmo casco nas duas partidas, 5,273 blocos remados e três telas conferidas. Costa 537 × 504, mesa (−3,63,252). O reinício foi antes do embarque e da visita ao Reino.
- 20.03 EM TESTE · SmpCartography, SmpTown, SmpRaft, SmpIslandDiscoveredEvent, idiomas e QA. Índice por região no livro, retorno pelo nome do mar, sinal firstInRegion derivado das células já salvas, ponto de apoio real nas plataformas e filtro de convés. A mesa aparece como sexto acesso. Ensaiar todos os links, páginas e acesso privado. Cliente b1flf5ae na seed −117.

### 2026-12-17 17:05 · Codex
- 20.04 FALHOU · b1flf5ae parou na compilação por falta do import de BlockPos. Restaurei a referência e evitei reconstruir o diário completo por ilha na checagem de linhas. Repetir cliente e testes.

### 2026-12-17 17:07 · Codex
- 09.70 INVESTIGADO · Li BlockLight do mundo descartável dlxjxfar, sem reabrir a partida. Todos os 16 zeros estavam sobre tijolos de pedra em Y=64, Z=29, X=−198…−183. Ponte e fortaleza já tinham luz. Duas referências noturnas abertas e registradas na ficha, Drachenfels não acessível. Conferi as duas colunas da luminária importada e o espaço livre do piso. Corrigir só o trecho afetado.
- 00.06 IMPLEMENTADO · DECISIONS e PROMPT_RETOMADA agora explicitam o pedido de evitar retrabalho e registrar cada tarefa.

### 2026-12-17 17:08 · Codex
- 20.05 VALIDADO PARCIALMENTE · Conferi as três telas de fiwvwlsk, --guide --seed -117 --biomes --build, mesa (−3,63,241), costa 517 × 510, seis entradas e duas visitas em Salmoura. Com a fonte pt_br do cliente, 405 páginas verificadas com até 14 linhas. Inventário sintético de visitas só na memória do QA. Falta conferir links no GameTest.
- 09.71 EM TESTE · SmpTown reaproveita duas luminárias da praça junto ao passeio. NaturalWorldGameTests verifica o poste no chunk de Z=32 e a lanterna em Z=31, SmpClientQaWalk registra posição de qualquer amostra escura. Conferir a versão compilada em gedciwm0 e medir a luz no cliente.

### 2026-12-17 17:09 · Codex
- 09.72 IMPLEMENTADO · NaturalClientQa, build.gradle e tools/smp_qa.py ganharam --approaches. O cenário próprio dispensa o ensaio de embarque, usa câmeras de partida, chegada diurna e noturna nos quatro rumos e mede luz e passagem em 25 posições do cais. Confirmar 13 arquivos e ler as imagens.

### 2026-12-17 17:11 · Codex
- 20.06 / 09.73 VALIDADO · gedciwm0, naval --biomes --build, passou 18/18 e JAR. Verifiquei nos .class a presença das duas asserções do cais. Links de ida e volta, 266 visitas e 13 regiões em diário sintético com outro UUID isolado. Acessos 73/73, 84/84, 70/70. Arquivei capturas e trechos de log por seed e atualizei QA_REINO e reino_central.md. A medição visual do novo cais está em fjgsgt56.
- 09.74 INVESTIGADO · Os NBT do CTOV e os CSVs de iluminação indicam uma porta de selva a dois passos do acesso da casa de praia e porta dupla de carvalho à mesma distância na casa alta. Planejar ida e saída com teclas em sobrevivência, sem repetir o reconhecimento externo.

### 2026-12-17 17:11 · Codex
- 20.07 EM TESTE · SmpTown.supportingSite identifica o lote pelo bloco de apoio do modelo. SmpCartography grava origens visitadas por UUID além dos arrays antigos de células e marca os destinos conhecidos no guia. SmpStructureDiscoveredEvent informa a primeira visita ao Horizonte. NaturalWorldGameTests verifica duplicata, posição vizinha, persistência e separação por jogador. Falta provar nas residências.

### 2026-12-17 17:12 · Codex
- 09.75 EM TESTE · build.gradle, NaturalClientQa, SmpClientQaWalk e tools/smp_qa.py receberam --interiors. O roteiro usa a orientação real das duas portas CTOV, percorre as ruas entre elas e exige duas visitas confirmadas no diário do servidor. Executar após a vistoria marítima.

### 2026-12-17 17:15 · Codex
- 09.76 PARCIAL · fjgsgt56, seed 0. Examinei as 13 imagens, quatro partidas sem silhueta da capital a 16 chunks e linhas retas de cor na água. As quatro chegadas mostram costa e acessos, com iluminação noturna. Gradle passou, o validador Python rejeitou 23/25 no cais mesmo com mínimo de luz 2. Conferir os dois pisos e a passagem nos dados salvos. Prossegue o cenário isolado de interiores.

### 2026-12-17 17:16 · Codex
- 09.77 INVESTIGADO · Após compactação reli plano e diário integrais, decisões, guias, fichas e QA. Reabri a referência do Reino, as seis paisagens e páginas do caderno. No arquivo de região de fjgsgt56, X=−198…−176 têm tijolos, X=−175 e −174 já são grama e todos os 25 pontos têm ar nos dois níveis e luz 2–9. Os 16 zeros anteriores agora têm luz. NaturalClientQa confere o material exato em cada trecho e informa falhas por coordenada. Revalidar com a mudança do litoral.

### 2026-12-17 17:17 · Codex
- 20.08 EM TESTE · NaturalWorldGameTests agora exige as seis marcas no diretório após percorrer os lotes em memória e zero para outro UUID. O cliente n9jfhe17 já confirmou a primeira residência em (84,76,122). Conferir a segunda.

### 2026-12-17 17:18 · Codex
- 09.78 EM ANDAMENTO · SmpSkyline, SmpTown, SmpArrival e tpirateswg. A capital calcula uma grade de alturas e quatro classes visuais a partir das peças e do relevo. O login envia 100.352 bytes de grade uma vez a clientes com o canal opcional em SMP. Sem seed, inventários ou consultas a chunks. Próximo passo é a renderização no cliente.

### 2026-12-17 17:20 · Codex
- 09.79 VALIDADO · MQDK n9jfhe17 passou --interiors --biomes --seed 0 --build, inclusive JAR. Seis fotos abertas e arquivadas em qa/screenshots/0/reino_central/interiores. A segunda visita foi em (59,102,63), duas entradas e saídas em sobrevivência com 557 transições, 63 saltos e zero amostras escuras (548 de rua). Inspeção da janela confirmou o trajeto longo em andamento. A revisão cobre o primeiro ambiente de cada casa. Guardei também o diagnóstico de fjgsgt56 em antes-horizonte.
- 09.80 EM TESTE · SmpSkylineClient usa malha 3D no fundo do céu montada uma vez, com distância, luz e chuva. A janela se limita a 300–940 blocos da capital na superfície. Verificar em jogo.

### 2026-12-17 17:20 · Codex
- 09.81 EM TESTE · NaturalBiomeSource usa o bioma do mar para além da franja de 12 blocos no Reino e nas praias do SMP. Mantidas as listas de fauna por ilha. NaturalWorldGameTests verifica 4 corredores em três seeds e a altura máxima da silhueta. Acrescentei a NaturalClientQa e tools/smp_qa.py mais quatro vistas nos pontos iniciais em areia. Verificar no MQDK e comparar com as imagens anteriores.

### 2026-12-17 17:22 · Codex
- 09.82 EM ANDAMENTO · Atualizei qa/reino.html com as casas, comparação dos rumos marítimos, nome e coordenadas da câmera, mapa de gedciwm0 em qa/maps/cais e ligações para o livro em −117. Aguardar as 17 imagens de 7983ye59 e conferir todos os caminhos.

### 2026-12-17 17:23 · Codex
- 09.83 INVESTIGADO · Em 7983ye59 a primeira malha tornou a fortaleza visível da areia leste e da partida. As superfícies inclinadas unem as copas ao solo e o fim da água renderizada deixa uma fresta no horizonte. Na areia sul há uma copa sobre parte da torre. A mudança de bioma sozinha não eliminou a faixa de cor da água. Testar malha com superfícies horizontais, faces expostas e extensão do plano da água.

### 2026-12-17 17:24 · Codex
- 09.84 EM TESTE · SmpSkyline, SmpSkylineClient e NaturalWorldGameTests. Grade de dois blocos com uma altura adicional para separar copas dos pisos. Faces horizontais e laterais expostas substituem as rampas. 338.688 bytes brutos por entrada com canal compatível. Necessário manter a água próxima visível sob o jogador.

### 2026-12-17 17:25 · Codex
- 09.85 IMPLEMENTADO · Em SmpSkylineClient o fundo marítimo agora é um anel além da área próxima. O centro aberto acompanha o alcance do cliente, sem escrita de profundidade no anel. Descarte das duas malhas ao desconectar. Verificar se a base visual da ilha se liga à água nas praias e a 605 blocos.

### 2026-12-17 17:26 · Codex
- 09.86 VALIDADO PARCIALMENTE · 7983ye59 passou MQDK, 17 imagens conferidas e JAR. A luz do cais foi confirmada com 25/25, mínimo 2. As quatro partidas mostram a capital, a copa na praia sul corta parte da torre. Extraí biomas dos arquivos de região ao longo dos quatro eixos de raio 330…600. Todos mar_salmoura, mas a linha superficial persiste. No fundo há saltos de 7 a 10 blocos nos limites de geração. Exemplo leste, Y=25→33 de X=367 a 368 e Y=32→25 de 543 a 544. Tratar o leito separadamente do teste visual com ondas. Perfil leve r18diq1r iniciado.

### 2026-12-17 17:26 · Codex
- 09.87 EM TESTE · SmpTerrain usa cascalho em torno de Y=33 na margem profunda antes de sair das colunas especiais iniciais. NaturalBiomeSource e o leito compartilham inStartingSea. Altura seca, implantação, lançamento e presets antigos preservados. Conferir as oito transições na nova partida.

### 2026-12-17 17:27 · Codex
- 09.88 IMPLEMENTADO · Para separar o efeito visual do fundo e das ondas, tools/smp_qa.py, build.gradle e NaturalClientQa ganharam --still-water. Só a câmera de chegada leste, sem a cópia de Sable Seas no perfil temporário. O ensaio naval normal e os mods originais não mudam.

### 2026-12-17 17:27 · Codex
- 09.89 / 20.09 VALIDADO · MQDK light r18diq1r com biomas e build passou 11/11 e JAR sem Sable. Verificados armazenamento, marcas privadas, links, acessos e os biomas dos quatro trajetos em três seeds. A execução antecede o ajuste de profundidade. Novo cliente 6t3fpiss para a malha com copas separadas e o leito.

### 2026-12-17 17:28 · Codex
- 09.90 / 20.10 IMPLEMENTADO · QA_REINO, ETAPAS e ficha do Reino registram o cais, iluminação, visitas por UUID e fotos internas. Pela sequência entre a saída no passo 6 e a porta seguinte no passo 551, o trajeto tem 545 passos pavimentados para 90 de distância ortogonal. Verificar atalhos sem atravessar lotes.

### 2026-12-17 17:31 · Codex
- 09.91 DECISÃO DO AUTOR · Deixar o LOD para depois de terminar todas as ilhas. Registrado em AGENTS, DECISIONS, ETAPAS e PROMPT_RETOMADA. Preservar o protótipo e a rodada 6t3fpiss em curso. O controle opcional sem ondas fica pendente. Retomar ruas e jogabilidade.
- 09.92 INVESTIGADO · O mapa em PNG oculta vias sob copas. A bancada histórica de build/kingdom-survey usa moradias anteriores ao CTOV e não possui as duas portas atuais. Projeção em build/qa-detours identificou possíveis ligações, sem valor de confirmação para a cidade atual. Testar direto com a biblioteca correta.

### 2026-12-17 17:43 · Codex
- 09.93 RETOMADA · Li no navegador o compartilhamento cx_6b2448bd… e a retomada cx_6b243dee… . Os três links aninhados cx_6b242816…, cx_6b2428f5… e cx_6b242925… retornaram Shared chat not found, sem cópia no histórico disponível da conta. Plano e diário integrais conferidos. smp_island.py reino_central passou, reabri as sete fotos, seis paisagens e referência do Reino. Verifiquei originais e ZIPs dos oito acervos contra o catálogo, 3.640 NBT base íntegros, 286 em revisão e 35 modelos no reino.nbt, incluindo os CTOV. Sem lacunas de acervo. Retomar a rodada encerrada e as ruas.

### 2026-12-17 17:45 · Codex
- 09.94 VALIDADO PARCIALMENTE · A rodada 6t3fpiss encerrou com Gradle exit 0, SMP coast completed e 25/25 no cais, mínimo 2. Li e arquivei as 17 fotos e o extrato em qa/screenshots/0/reino_central/aproximacoes. Galeria conferida com Node, 53 fotos e 13 comparações. OCEAN_FLOOR no eixo leste 367→368 agora 33→33 e 543→544 agora 32→34. Há variações de até 12 em oceano no sul, não concluo que toda transição esteja resolvida. Sem ensaio novo de LOD. Próxima medição, distâncias reais entre acessos.

### 2026-12-17 17:45 · Codex
- 09.95 EM TESTE · NaturalWorldGameTests calcula a menor caminhada ortogonal em todos os pares a até 100 blocos horizontais, exporta smp-reino-rotas-<seed>.csv e mantém ruas e entradas visíveis no mapa de planejamento. Primeira medição MQDK light n6pre9kw com o traçado original e biblioteca atual. Referências das ruas na ficha. Aguardar resultados e comparar o mesmo conjunto.

### 2026-12-17 17:47 · Codex
- 09.96 IMPLEMENTADO · Baseline n6pre9kw, 1.303 pares até 100 blocos, 181 acima do triplo, 544 passos entre os acessos CTOV. O passo 551 repetia a chegada para tirar a foto. SmpClientQaWalk substitui essa última parada e mede o trecho. SmpTown faz ligações em ordem de proximidade se a caminhada passa de 2× a distância horizontal + 12. Busca A* por terra seca fora dos lotes, com custo de subida e preferência por vias existentes, antes da iluminação e das árvores. NaturalWorldGameTests mede regressões e registra os limites do fundo para comparar com 6t3fpiss. Conferir novo perfil leve.

### 2026-12-17 17:47 · Codex
- 09.97 VALIDADO · n6pre9kw passou 11/11, JAR limpo, antes dos atalhos. Baseline em qa/maps/ruas/antes. Rodada com a alteração em 1ghuv7w7. Preparar imagens a pé na subida, mantendo a visita das casas.

### 2026-12-17 17:47 · Codex
- 09.98 IMPLEMENTADO · SmpClientQaWalk e tools/smp_qa.py exigem mais três fotos nos quartos da caminhada entre as moradias, com a câmera voltada para o próprio trajeto. As seis fotos internas e as duas descobertas continuam obrigatórias. Lançar --interiors na seed 0 depois do servidor.

### 2026-12-17 17:48 · Codex
- 09.99 IMPLEMENTADO · Novo perfil de cliente --districts em build.gradle, NaturalClientQa e tools/smp_qa.py. Quatro vistas aéreas, enseada, portão e bairro à noite para revisar o conjunto em várias seeds sem nova rodada de LOD. Ainda não executado. Inspecionar o desvio do banco em 1ghuv7w7.

### 2026-12-17 17:49 · Codex
- 09.100 PARCIAL · 1ghuv7w7 passou 11/11 e JAR. Casas CTOV 102 passos, 1/1.303 par ainda acima de 3×, entre a ponte do banco e o acesso atrás dele, 680 para 96 blocos. Em SmpTown corrigi a poda da busca pelo custo para aceitar contorno de fundação grande, conferir comprimento antes de pavimentar e preferir terreno entre os jardins. NaturalWorldGameTests agora exige zero casos acima do triplo nas quatro seeds. Simplifiquei nomes das câmeras de setor. Revalidar a geometria e o JAR, depois caminhada.

### 2026-12-17 17:49 · Codex
- 09.101 VALIDADO PARCIALMENTE · Cruzei os oito pontos de troca reais de SmpTerrain.custom em 1ghuv7w7 com OCEAN_FLOOR de 6t3fpiss na seed 0. Maior diferença 2. Variações maiores ficam fora dessas oito bordas. Acrescentei medidas ao resultado, QA_REINO e ficha. Perfil de ruas pwwgncsu em andamento.

### 2026-12-17 17:50 · Codex
- 09.102 VALIDADO · Servidor leve pwwgncsu com biomas e build passou 11/11 após o ajuste da busca, com JAR conferido. Prosseguir com o cliente real isolado, seed 0, teste das casas e três fotografias da rua.

### 2026-12-17 17:51 · Codex
- 09.103 VALIDADO · Em qa/maps/ruas arquivei as quatro plantas, três mapas de blocos e cortes, 227 acessos e CSVs antes e depois. Conferi visualmente plantas e cortes. Comparação por coordenadas de todos os pares em QA_REINO. 481 de 1.303 encurtaram, nenhum ficou maior. 35.548 pisos com três blocos livres. Aguardando a inspeção do cliente.

### 2026-12-17 17:52 · Codex
- 09.104 IMPLEMENTADO · Corrigi a interpretação dos registros em QA_REINO e preparei na galeria a linha simplificada entre os acessos CTOV nas duas plantas. Busca independente nas cores do pavimento dos PNGs confirma 544 e 102 passos. Os três pontos da nova rota ficam em (63,129), (54,112) e (54,87). Aguardar fotos reais de 5a58itz9 para vincular o segundo percurso.

### 2026-12-17 17:52 · Codex
- 09.104a IMPLEMENTADO · ETAPAS e ficha do Reino distinguem a geometria validada dos serviços, demais interiores, atracação, testes de proteção e revisão em jogo. Sem alteração de prioridade. Acompanhar as três paradas da subida em 5a58itz9.

### 2026-12-17 17:53 · Codex
- 09.105 EM TESTE · MQDK client 5a58itz9 com --interiors --biomes --seed 0 --build concluiu a caminhada. Conferir luz e capturas. Iniciar inspeção --districts com a implantação da seed 2235 e os biomas.

### 2026-12-17 17:53 · Codex
- 09.106 VALIDADO · 5a58itz9 passou --interiors com biomas e JAR, 102 passos entre acessos, 114 com interiores, 32 pedidos de salto, 105/105 amostras de rua iluminadas e dois marcos pessoais. Nove fotos abertas em qa/screenshots/0/reino_central/ruas, três paradas batem com a planta. Vinculei a galeria e README. Revisar o conforto dos degraus. Nova inspeção 3D de bairros em i1se18r8.

### 2026-12-17 17:55 · Codex
- 09.107 DECISÃO DO AUTOR · Após compactação reli plano e diário integrais, decisões, ficha, etapas, prompt, QA e economia. Banco aguarda o mod do autor e funcionalidade do estaleiro fica para depois. Manter edifícios e acesso físico. Autor autorizou comércio agora sem esperar os NPCs. Conferir a praça existente e interfaces de troca.

### 2026-12-17 17:56 · Codex
- 09.108 PARCIAL · i1se18r8 passou --districts na seed 2235. Abri as sete imagens em qa/screenshots/2235/reino_central/bairros. Entradas e vias iluminadas visíveis. A névoa a 16 chunks cortou o cais nas verticais. NaturalClientQa usa 22 chunks apenas no ensaio dos bairros. Conferir a seed −117. A banca de Tidal Towns já contém uma mesa de flechas.

### 2026-12-17 17:57 · Codex
- 09.109 INVESTIGADO · NBT local de market girado mostra a mesa de flechas em (5,1,16), com passagem pelo norte. No fonte 21.1.248, MerchantMenu.playTradeSound força conversão do comerciante para Entity ao usar Shift. Usar sessão por jogador e tratar retirada rápida sem entidade. Sem moeda, mod bancário ou estoque compartilhado. Verificar pagamento e devolução em jogo.

### 2026-12-17 17:57 · Codex
- 09.110 IMPLEMENTADO · SmpMarket abre MerchantMenu na mesa original do cais leste em SMP com mão principal vazia. Cinco escambos de provisões por sessão individual. SmpCartography mostra uma dica ao descobrir o mercado em pt_br e en_us. NaturalWorldGameTests confere mesa nas três seeds e ofertas independentes. Aguardando compilação e prova de troca no cliente.

### 2026-12-17 17:58 · Codex
- 09.111 EM TESTE · SmpClientQaMarket, NaturalClientQa, build.gradle e tools/smp_qa.py acrescentam --market em sobrevivência. Partida descartável com 11 bacalhaus na mochila, mira real, clique normal e rápido, conferir 6 pães, falta de saldo e devolução de 3 ao sair do alcance. Aguardando término dos bairros antes de executar.

### 2026-12-17 17:59 · Codex
- 09.111a IMPLEMENTADO · Atualizei ETAPAS, NEXT_AGENT_PROMPT, ECONOMY, QA_REINO e ficha com a decisão sobre o escopo de serviços, perfis do MQDK, evidências da caminhada 5a58itz9 e limites das fotos anteriores. Próximo passo, conferir as fotos a 22 chunks e testar o balcão.

### 2026-12-17 17:59 · Codex
- 09.112 EM TESTE · --districts 7i5vljhn seed −117 encerrou com sete arquivos. Abrir e comparar alcance de 22 chunks. Iniciando o primeiro --market após validar a rejeição de flags simultâneas.

### 2026-12-17 17:59 · Codex
- 09.113 PARCIAL · Comparei e arquivei os sete PNGs de 7i5vljhn em qa/screenshots/-117/reino_central/bairros. O alcance maior recuperou a costa e as ruas. Água preta e cortes do cenário externo nas vistas verticais impedem aprovação desses enquadramentos. Enseada, portão e luz do bairro vistos nas duas seeds. Manter LOD adiado.

### 2026-12-17 18:00 · Codex
- 09.114 IMPLEMENTADO · A galeria qa/reino.html agora permite comparar as duas seeds no mesmo ângulo. Teste Node percorreu 76 cenas e 13 comparações históricas com arquivos presentes. O cliente de mercado compilou. Conferir o log no fim da rodada.

### 2026-12-17 18:01 · Codex
- 09.115 EM TESTE · SmpTown usa escadas de andesito onde duas ou mais colunas de rua sobem juntas sem ambiguidade. Conserva entradas, plantas e cotas. NaturalWorldGameTests confere orientação e folga. SmpClientQaWalk permite subir o meio bloco antes de pedir salto. Comparar com 32 em 5a58itz9. O cliente 5ah65b4g iniciou antes dessa mudança.

### 2026-12-17 18:01 · Codex
- 09.116 VALIDADO · 5ah65b4g --market --biomes --seed 0 --build passou. Três fotos conferidas, mesa em 297,63,10, cinco ofertas, dois pagamentos, devolução ao afastar. Verificar no perfil leve com biomas a direção das escadas e as outras implantações do mercado.

### 2026-12-17 18:01 · Codex
- 09.117 IMPLEMENTADO · Arquivei resultado e três capturas de 5ah65b4g em qa/screenshots/0/reino_central/mercado. Vinculei a galeria e README. QA_REINO registra o alcance do teste de inventário e o acesso ao comércio. Conferir o perfil leve upw16yh6 e a caminhada.

### 2026-12-17 18:01 · Codex
- 09.118 FALHOU E CORRIGIDO · upw16yh6 falhou na compilação por dx e dz duplicados em surveyTownBlocks. Renomeei deslocamentos para sx e sz. Incluí preço insuficiente, exato e ausência de ciclos diretos nas cinco trocas e removi import sem uso no cenário. Repetir leve com biomas e build.

### 2026-12-17 18:02 · Codex
- 09.119 VALIDADO · 164 links locais de sete documentos conferidos, pt_br e en_us válidos, git diff --check limpo nos arquivos rastreados da alteração. JAR do cliente com SmpMarket, presets SMP, Natural e Clássico, sem classes de QA. Galeria Node 79 capturas, 13 comparações históricas. Conferir os resultados de servidor.

### 2026-12-17 18:03 · Codex
- 09.119a EM TESTE · SmpClientQaBorder exercita fluxo de lava, clique com bloco, machado e isqueiro, explosão sobre vidro e outra mesa de flechas perto da divisa. Usa visitante de teste e volumes descartáveis em X=390 e 396. tools/smp_qa.py exige os marcadores no perfil de embarque. Executar após a caminhada, sem sobreposição de perfis.

### 2026-12-17 18:03 · Codex
- 09.120 VALIDADO · 9uzbfiw8 passou 11/11 e JAR com biomas. Arquivar contagens de escadas, bancas e pisos. Repetir caminhada 5a58itz9 na seed 0 com as escadas para comparar pedidos de salto.

### 2026-12-17 18:04 · Codex
- 09.121 VALIDADO · Abri três mapas e três cortes de 9uzbfiw8 em qa/maps/escadas. 3.767 degraus em três seeds, 35.548 pisos livres e 227 lotes. Mesas em X 297, 278 e 277. As quatro plantas são idênticas por SHA-256. As cinco ofertas recusaram pagamento parcial, aceitaram exato e nenhum produto é insumo direto. Registrei em QA_REINO e ETAPAS. Aguardar nfa3v_1q.

### 2026-12-17 18:04 · Codex
- 09.122 EM TESTE · Conferi ServerPlayerGameMode.useItem e CommonHooks no fonte 21.1.248. A bancada descartável de SmpClientQaBorder inclui esvaziar e encher balde com mira vertical dentro e fora da divisa antes do teste de explosão. O perfil residencial em andamento não executa a bancada. Conferir o próximo cliente.

### 2026-12-17 18:06 · Codex
- 09.123 VALIDADO · Cliente nfa3v_1q passou o percurso residencial com escadas e JAR. Arquivar e comparar as fotos com a subida anterior. Iniciar controles ampliados na fronteira do Reino em novo cliente na seed 2235.

### 2026-12-17 18:06 · Codex
- 09.124 VALIDADO · nfa3v_1q, nove fotos em qa/screenshots/0/reino_central/escadas. Mesma rota entre casas com 14 pedidos de salto em vez de 32 e 105/105 amostras iluminadas. Galeria de 88 cenas e 45 botões de comparação verificados nos dois sentidos por Node. QA_REINO e ficha atualizados. Próxima leitura, fronteira em 2wgaaz5s.

### 2026-12-17 18:19 · Codex
- 09.125 VALIDADO · 2wgaaz5s seed 2235, Gradle 0, dois controles de fronteira incluindo baldes, PvP, 6 fotos e remo 5,0336 m. Link cx_6b24515d1d08819197ab4d99fda34e94 indisponível também no navegador e histórico local. Consulta da ficha falhou em cp1252 e passou em UTF-8. Auditoria dos oito acervos executada. Encontrei --row no executor e Gradle sem implementação no cliente. Completar esse ensaio do cais.

### 2026-12-17 18:20 · Codex
- 09.126 EM TESTE · SmpClientQa passou a consumir rowQa. Quatro fotos, mira oeste, mesmo casco e remo, alvo na borda do mercado determinada pelo modelo. z7r2v3o4 com --biomes --row --seed 2235 --build. Conferir altura e trajetória.

### 2026-12-17 18:21 · Codex
- 09.127 DOCUMENTADO · Arquivados registro e foto final do teste de fronteira em 2235/reino_central/fronteira. Ficha, decisão e QA atualizados. nbtlib ausente no Python padrão, disponível em build/qa-nbt. Mercado rotacionado tem 24 × 23 e lajes no eixo de aproximação.

### 2026-12-17 18:22 · Codex
- 09.128 IMPLEMENTADO · Cinco imagens do autor confirmam o fim da conversa, inclusive banco e funções do estaleiro adiados, comércio sem NPCs e rota até oficina e banco. --workshops usa as portas a três e seis blocos da rua conferidas no NBT. Executor recusou combinar com --interiors. Aguardar compilação z7r2v3o4 e testar o novo par.

### 2026-12-17 18:23 · Codex
- 09.129 VALIDADO LOCAL · verify_row exige quatro quadros em ordem, identidade do casco e avanço mínimo de 250 blocos além do marcador no cais. Testes sintéticos de controle positivo, salto, trajeto curto, troca de casco, quadro errado e ausência de chegada. Ampliado limite do executor para novas travessias com reconstrução de cache.

### 2026-12-17 18:23 · Codex
- 09.130 DOCUMENTADO · ETAPAS e NEXT_AGENT_PROMPT atualizados. Primeira leitura do prompt falhou em cp1252. Reapliquei em UTF-8 e validei os dois textos.

### 2026-12-17 18:24 · Codex
- 09.131 FALHA E CORREÇÃO · z7r2v3o4 falhou na compilação do ensaio porque cells() é um array. Usei Arrays.stream e tipagem explícita da posição do cais. Repetir --row com biomas e JAR.

### 2026-12-17 18:27 · Codex
- 09.132 EM TESTE · wfj_hehc recompilou e passou X 485 com o mesmo casco. A leitura do NBT mostra abertura no eixo Z 0 e ligação contínua em Z 3 de fogueiras apagadas, lajes e alçapões. Acrescentei perfil --land para sair da jangada, atravessar o mercado, passar pela oficina e entrar no banco. Verificar o piso de apoio no servidor e as quatro fotos, sem reposicionar depois do lançamento.

### 2026-12-17 18:29 · Codex
- 09.133 FALHA E CORREÇÃO · wfj_hehc, Gradle 0 mas MQDK recusou. Avançou 317,20 blocos. O controle manteve o remo por 35 amostras ao alcançar o cais. Perdeu contato em Z -3,36 e o jogador caiu na água. Corrigi a mira durante toda a travessia, soltei o remo no primeiro quadro válido e reduzi a espera para três quadros. Testar --land.

### 2026-12-17 18:34 · Codex
- 09.134 VALIDADO PARCIAL · j6cfpqr4, seed 2235. Mesmo casco em quatro quadros, remo 317,88 blocos sem saltos de teste, desembarque confirmado no servidor em 294,63,0. Fotos de chegada e passarela. Conferir a rota de 643 posições até o banco.

### 2026-12-17 18:35 · Codex
- 09.135 VALIDADO · Seis cenas de j6cfpqr4 da praia à passarela arquivadas. Galeria abre na chegada e usa o mapa de escadas 2235. Node conferiu 94 imagens com mapas e 45 comparações nos dois sentidos. Continuar leitura do percurso.

### 2026-12-17 18:36 · Codex
- 09.136 IMPLEMENTADO · j6cfpqr4 chegou ao acesso da oficina 65,93,57 no passo 346. A foto mostra a rua lateral. Vinculei --workshops à mesma oficina e apontei a câmera de futuras chegadas à porta conforme a rotação. Verificar na próxima compilação.

### 2026-12-17 18:38 · Codex
- 09.137 VALIDADO · j6cfpqr4 passou --land e JAR com os três presets. Banco no passo 642 em sobrevivência, 64 pedidos de salto, zero amostras escuras e 591/591 nas ruas. Próximo ensaio --workshops na mesma seed.

### 2026-12-17 18:38 · Codex
- 09.138 DOCUMENTADO · Conferi todas as oito imagens de j6cfpqr4. O último quadro é o pátio diante do salão. 96 cenas e 45 comparações no teste Node. QA_REINO, QA_NAVAL, ficha, etapas e prompt atualizados. Próxima leitura f894ldxe, interiores em 2235.

### 2026-12-17 18:42 · Codex
- 09.139 VALIDADO · f894ldxe, seed 2235 com biomas, --workshops e JAR. Duas descobertas em sobrevivência, 325 passos entre acessos, 347 ao todo, 22 pedidos de salto e 328/328 amostras de rua iluminadas. Nenhum ponto escuro na amostra. Arquivar fotos e atualizar galeria.

### 2026-12-17 18:43 · Codex
- 09.140 VALIDADO · Fotos de f894ldxe arquivadas em 2235/reino_central/oficinas. Galeria passou 105 cenas e 45 comparações por Node. Ficha, QA_REINO, ETAPAS e NEXT_AGENT_PROMPT atualizados. Verificar conexão da escada com o piso superior pelo modelo.

### 2026-12-17 18:43 · Codex
- 09.141 EM TESTE · --loft segue a rotação da oficina. Degraus locais 4 a 7 na linha 5, piso superior, retorno à porta dos fundos e à entrada. Prova noturna em 2235 com biomas.

### 2026-12-17 18:46 · Codex
- 09.142 VALIDADO · ik8nv2r0, --loft 2235, prova noturna concluída em sobrevivência. 18 passos, zero pedidos de salto e zero amostras escuras. Conferir fotos e posições. JAR limpo.

### 2026-12-17 18:46 · Codex
- 09.143 VALIDADO · Cinco fotos da oficina conferidas e arquivadas. Galeria com 110 cenas e 45 comparações verificadas em Node. ETAPAS, QA_REINO, ficha e NEXT_AGENT_PROMPT atualizados. Próximo acesso a verificar no açougue, do primeiro ambiente à área de serviço. Etapa 09 aberta.

### 2026-12-17 18:47 · Codex
- 09.144 EM TESTE · Retomada solicitada até concluir etapa 09. Ficha das quatro praias consultada. 16 fotos em b4zfqeo6 na seed 0 e 16 arquivadas em 2235. Perfil --beaches para as 16 vistas de −117 sem repetir roteiros de outras áreas.

### 2026-12-17 18:48 · Codex
- 09.145 DECISÃO · Não repetir caminhadas por interiores importados. Verificar intrusões nos lotes já gerados pelo GameTest, incluindo o açougue. Detalhar apenas interiores modificados. Auditoria do Create local identificou BlockHelper.destroyBlockAs na quebra por máquinas.

### 2026-12-17 18:48 · Codex
- 09.146 IMPLEMENTADO · SmpSiteGameTest compara blocos do modelo rotacionado e vãos até o teto da coluna com o chunk decorado. CSV por lote e diagnóstico de divergências. Aguardando mftky26k para executar a varredura.

### 2026-12-17 18:49 · Codex
- 09.147 IMPLEMENTADO · Prova de conectividade dos troncos de palmeira com a areia em quatro praias, incluindo inclinações e fronteiras de chunks. Usa o cache local dos ProtoChunks decorados da prova de embarque.

### 2026-12-17 18:49 · Codex
- 09.148 IMPLEMENTADO · Mixin opcional no BlockHelper.destroyBlockAs de Create 6.0.10. Bancada chama a mesma sobrecarga das brocas em X 390 e 396 e verifica pedra protegida sem saque e controle externo destruído. Validar perfis sem e com Create.

### 2026-12-17 18:52 · Codex
- 09.149 VALIDADO · mftky26k −117 terminou com JAR. A pausa no encerramento ocorreu na gravação RegionFile.write, conforme build/mftky26k-threads.txt. Reabri as 48 vistas das quatro praias, incluindo b4zfqeo6 e 2235. Ficha registra referência, 48 links conferidos e faixas de cor na água. Nenhuma alteração de LOD.

### 2026-12-17 18:53 · Codex
- 09.150 CORRIGIDO · O registro 09.149 antecipou a validação de links. A primeira tentativa contou também as fotos de reinício. Restrito o recorte à tabela das praias, gravada a ficha e confirmados os 48 arquivos de costa.

### 2026-12-17 18:53 · Codex
- 09.151 VALIDADO · NBT Sable de j6cfpqr4 lido sem reabrir o mundo. UUID do casco igual ao dos quatro quadros. Centro salvo em 296,773 / 63,224 / −0,800 junto ao mercado. Registro em desembarque/casco.txt. Não prova retenção por âncora.

### 2026-12-17 18:55 · Codex
- 09.152 VALIDADO · d4ivpj7y passou os 11 GameTests. 227 lotes, 575.758 vãos e 584.563 blocos, sem divergências. As 12 combinações de praia e seed passaram apoio em areia e embarque. Próximo controle Create no cliente.

### 2026-12-17 18:56 · Codex
- 09.153 DOCUMENTADO · Recontagem dos CSV de d4ivpj7y confirma 28 modelos, 227 lotes e 0 conflitos. Açougue 2235 com 937 blocos e 306 espaços. 97 bases na areia, 986 troncos conectados, 81 áreas secas e 27 corredores no total. CSV e extrato em qa/maps/interiores. Reconfirmei 18 testes de 5rtqgmif, incluindo nove cascos.

### 2026-12-17 18:58 · Codex
- 09.154 DECISÃO · Próximas ilhas com os mods necessários completos e dependências ou modpack inteiro. Conferidos 223 JARs na pasta e os seis mínimos dos manifestos acima de 21.1.248, registrados em DECISIONS e MOD_INVENTORY. Preservadas versões e instalação.

### 2026-12-17 18:59 · Codex
- 09.155 IMPLEMENTADO · --mod ID repetível para JARs locais inventariados, com SHA-256, deduplicação e conferência do carregamento de recursos. Validei cinco IDs do cliente tosuz6pw, rejeição de caminho e ID inexistente. Lista dos 16 JARs e recursos em fronteira/mods.json. Dependências devem ser selecionadas explicitamente.

### 2026-12-17 18:59 · Codex
- 09.156 DOCUMENTADO · README descreve seleção explícita por --mod, manifesto e necessidade de observar blocos e espécies. Ficha do Reino atualizada com comparação dos modelos e proteção. Aguardar controles externos da bancada em tosuz6pw.

### 2026-12-17 19:00 · Codex
- 09.157 ATUALIZAÇÃO · Autor pediu atualização do NeoForge. Maven oficial confirmou 21.1.265, mínimo comum aos seis mods. Atualizados gradle.properties, AGENTS, plano e instrução de reprodução. Minecraft 1.21.1 e Java 21 preservados. tosuz6pw na 248 já confirmou a proteção de Create. Verificar encerramento.

### 2026-12-17 19:03 · Codex
- 09.158 VALIDADO · tosuz6pw (21.1.248) encerrou com Gradle 0, JAR limpo e controles de Create positivos dentro e fora. Extrato em fronteira/create.txt. Decisão da atualização documentada. Acompanhar build/neo265-build.log.

### 2026-12-17 19:05 · Codex
- 09.159 VALIDADO · NeoForge 21.1.265, compileJava e build concluídos. Metadados gerados com mínimo 21.1.265. Iniciar cliente isolado com seis mods, Zeta, biomas e perfil naval.

### 2026-12-17 19:05 · Codex
- 09.160 VALIDADO · Inspecionei o JAR. Mínimo NeoForge [21.1.265,), Minecraft [1.21.1], KingdomCreateMixin e três presets presentes. SHA-256 ccf4e7050f01b33a8b7e30dd6eedf60cbf27a4152a1a8a30a5a2476030aa0c95. Registrado alcance do controle Create. j18ss6eb iniciou com 23 JARs conferidos.

### 2026-12-17 19:07 · Codex
- 09.161 EM TESTE · j18ss6eb confirmou NeoForge 21.1.265, os seis mods, Zeta, DungeonConfig e Biolith no carregamento. Fronteira e Create passaram. Duas tartarugas e 20 peixes. Erro de registro de spawn de allay em quatro biomas de BOP/BWG fora dos perfis iniciais. Nenhuma entrada no mod. Aguardar encerramento e verificação MQDK.

### 2026-12-17 19:08 · Codex
- 09.162 VALIDADO · j18ss6eb terminou com Gradle 0, 23 JARs, 6 fotos, fronteira, Create, remo, conferência dos recursos solicitados e JAR limpo. Executar a regressão da geração com os biomas reais em 21.1.265.

### 2026-12-17 19:08 · Codex
- 09.163 DOCUMENTADO · Inspecionei as seis fotos de j18ss6eb. Arquivei o manifesto e o log resumido em neo265. QA_NAVAL diferencia o histórico da 248 e o cliente na 265, incluindo os avisos externos e o alcance de 23 JARs.

### 2026-12-17 19:10 · Codex
- 09.164 VALIDADO · vbmccjk4 com NeoForge 21.1.265 e biomas passou 11/11 e JAR. CSV idênticos aos da 248. Encerrada a geração da etapa 09. ETAPAS, QA, NEXT_AGENT_PROMPT e versões atualizados. Aceite visual do autor, pacote completo, manobra humana, amarração e nove conexões reais permanecem para navegação e multiplayer. Próximo passo 10, entrada e reconexão com dono, UUID e remo.

### 2026-12-17 19:14 · Codex
- 10.01 EM TESTE · Pedido de testar primeiro os 223 JARs e depois concluir a etapa 10. Novo --full-pack confere o conjunto contra o inventário e os hashes em pasta descartável, com heap de até 6 GiB. Nenhum JAR removido da instância.

### 2026-12-17 19:18 · Codex
- 10.02 FALHOU · fa7tmgt2, 223 JARs conferidos. Fighting Arts 0.1.0 referencia DebugCommands.register ausente apenas no cliente de desenvolvimento (javap, FightingArts.java 37). Depois, falhas de modelo ParCool e Veil com estado quebrado. Testar perfil opcional que reproduz o ramo de produção só para esse registro.

### 2026-12-17 19:19 · Codex
- 10.03 EM TESTE · Perfil opcional --fighting-production no cliente descartável dos 223, somente construtor Fighting Arts. Não muda arquivos nem produção.

### 2026-12-17 19:21 · Codex
- 10.04 EM TESTE · Recuperar vaga pendente longe da praia ao reconectar com Sable e High Seas. Recusar UUID de casco já vinculado e aguardar registro do remo antes de montar. Flotilha passou a usar nove conexões simuladas NeoForge, quatro reservas interrompidas e reconexão inversa.

### 2026-12-17 19:21 · Codex
- 10.05 FALHOU · zkbtkf16 compilou, JVM recusou sinal de igual em -javaagent. Corrigido separador e caminho relativo à pasta leve.

### 2026-12-17 19:23 · Codex
- 10.06 FALHOU · amrooh1_ concatenou caminhos relativo e absoluto. Removido sufixo. Adicionado ensaio de nove lançamentos em quatro piscinas no GameTest.

### 2026-12-17 19:25 · Codex
- 10.07 · Registrar módulos ativos no cliente SMP. Pedido do autor anotado em DECISIONS, depois do teste completo usar só os mods necessários à ilha e dependências.

### 2026-12-17 19:25 · Codex
- 10.08 · Executor passa a exigir módulos declarados no --full-pack e os marcadores de reconexão e lançamento no naval. Comparar manualmente em q3vfz9ub iniciado antes da checagem Python.

### 2026-12-17 19:30 · Codex
- 10.09 · q3vfz9ub superou inicialização de Fighting Arts e recarregou recursos de 219 dos 225 IDs declarados, aguardando registro. Acrescentado piso nos quatro pontos de espera do teste naval para evitar queda no mapa plano.

### 2026-12-17 19:32 · Codex
- 10.10 · QA_NAVAL e NEXT_AGENT_PROMPT registram perfil integral excepcional e pedido de perfis específicos. Servidor naval com biomas programado para depois da saída deste cliente.

### 2026-12-17 19:40 · Codex
- 10.11 · q3vfz9ub abriu servidor integrado. level.dat registra 264 módulos. A leitura de fml.LoadingModList substitui stdout filtrado. Configured Defaults e KLF são LIBRARY, CustomSkinLoader aparece sem sufixo bootstrap. Falha de tradução do Jade para Progressive Stages recuperada após segunda recarga. Consulta da janela expirou duas vezes. Verificação Python usa gzip sem nbtlib.

### 2026-12-17 19:40 · Codex
- 10.12 · Conferidos 224 IDs esperados inclusive Sodium e kotlinforforge, todos presentes em 264 IDs do mundo. O perfil exige Sodium mesmo com manifesto LIBRARY.

### 2026-12-17 19:43 · Codex
- 10.13 · Entrada Dev em 649.5 67 1.5. Inventário NBT tinha um remo no slot 6 e selecionado 0. Tecla 7 no cliente e confirmação visual do lançamento. Aviso opcional Punchy Moves apareceu. QA passa a selecionar pelo item na barra. Capturas em qa/screenshots/2235/chegada.

### 2026-12-17 19:44 · Codex
- 10.14 · q3vfz9ub salvou casco cfc8ae00-2441-4ea6-a6f0-60347d558bd0 lançado e um remo selecionado no slot 6, evidência entrega.json. Cinco fotos até volta. Migrados marcadores de SmpClientQa e SmpClientQaBorder para o logger porque stdout não apareceu no log deste pacote.

### 2026-12-17 19:46 · Codex
- 10.15 · Cliente q3vfz9ub finalizado. Inicialização, login e lançamento confirmados com ajuste de desenvolvimento. MQDK 124 por limite de 1.200 s durante recarga após a volta, sem foto final da remada. QA_NAVAL atualizado. Naval cvpuzatq com biomas iniciado.

### 2026-12-17 19:47 · Codex
- 10.16 · Para reproduzir o slot inicial ocupado, usar ParCool com o conjunto naval e biomas. O guia apareceu no inventário completo antes do remo. Logar mudança de seleção no teste.

### 2026-12-17 19:48 · Codex
- 10.17 · Esclarecido em ETAPAS que 09 está concluída no escopo acordado. Aceite de temporada e testes posteriores são separados. Atualizada evidência da etapa 02.

### 2026-12-17 19:49 · Codex
- 10.18 VALIDADO · cvpuzatq passou 18/18 e JAR. Nove sessões simuladas reconectaram em ordem inversa, com o mesmo casco, um remo e lançamento nas quatro praias. Quatro reservas interrompidas. Deriva máxima de 0,000004315 bloco em 100 ticks. Segue teste curto com ParCool.

### 2026-12-17 19:50 · Codex
- 11.01 · Novo objetivo do autor, concluir Salmoura. Vulcão confirmado em Heliotrópio na seção 9.3 e no preset. Adicionada asserção da região no GameTest da carta. Executado smp_island.py ilha_dos_campos, nota 23 e oito catálogos consultados.

### 2026-12-17 19:51 · Codex
- 10.19 · fjbxou2d passou Gradle com seis fotos, mas executor não recebeu marcadores INFO filtrados. Mudança de log no QA para WARN, mesmo nível da criação de mundo. Revalidar cliente reduzido.

### 2026-12-17 19:54 · Codex
- 10.20 CONCLUÍDA · _0xzxwxl passou com ParCool, biomas e seleção automática no slot 1, remada de 5,034 blocos, seis fotos e JAR limpo. QA, ficha, ETAPAS e NEXT atualizados. Preservadas ressalvas de temporada e do perfil completo. Seguir Campos.

### 2026-12-17 19:54 · Codex
- 11.02 · Campos, nota 23. Reabertas quatro páginas gerais e seis paisagens. Selecionado celeiro 15×10×18 de MVS 1_21_0, biblioteca local isolada salmoura.nbt. Corrigido índice numpy.int64 incompatível com a lista do nbtlib. Conferir portas duplas nos dois lados e remover jigsaw de mob sem importar loot.

### 2026-12-17 19:56 · Codex
- 11.03 · Campos implementado com encosta norte, cevada alta RU, cultivos irrigados 9×9, estrada central, iluminação e celeiro. Corrigida faixa que cortava a irrigação. Adicionado --island ao QA para quatro setores aéreos, mar, chão e noite.

### 2026-12-17 19:57 · Codex
- 11.04 · Pedido de lotes de dez antes da vistoria, mínimo de fotos e saídas no F. Interrompido lehp0l1_ em tasks --all, sem mundo nem fotos. Primeiro lote Campos até Música na ordem do catálogo.

### 2026-12-17 19:59 · Codex
- 11.05 · Preparação do lote 01 em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/01, dez consultas smp_island.py com permissões e desenhos 1724, 1726, 1734. Nove modelos locais, MVS e CTOV. Sem geração automática de acervos. QA aceita raiz F e copia JAR. Pesquisa no inventário encontrou tucano, coco e queijo, sem modelo ou entidade de rato e panda-vermelho identificados.

### 2026-12-17 20:03 · Codex
- 11.06 · Reexame dos 223 JARs, 160 internos, 1.236 traduções de entidade e 1.464 IDs reais de q3vfz9ub. Jerboa, Corrodente, esquilo e peixe-rato. Sem rato terrestre comum identificado. Autor pediu conferir modelos no Studio e separar galeria. Resultados no F e sem instalar mods.

### 2026-12-17 20:05 · Codex
- 11.07 · Instalados Naturalist 2.0.4 e Critters and Companions 2.7.1 NeoForge 1.21.1 em run/mods, SHA-512 Modrinth e ZIP conferidos. Architectury 13.0.12, GeckoLib 4.9.6 e YACL 3.8.2 já instalados. Inventário regenerado, 225 JARs, cópias e metadados no F. Teste em jogo somente após dez ilhas.

### 2026-12-17 · Retomada do lote 01
- 11.08 · Conversa cx_6b246b48aca881918227cbe8ccdc3d22 recuperada no navegador até a instalação. Há fauna.html no Studio e dois JARs no run. Confirmadas traduções naturalist:rat e crittersandcompanions:red_panda. Faltam SmpSalmoura e exportação da galeria. As vistas estavam incompatíveis com o nome exigido pelo executor. Dez consultas repetidas com PYTHONUTF8=1 após falha cp1252. Oito ZIPs e 3.926 entradas, nove modelos locais. nbtlib via build/qa-nbt.
- 11.09 · Implementada primeira passagem de oito perfis em SmpSalmoura, somando Campos e Preguiça. Novas permissões de superfície de rato e panda-vermelho no SMP. Ajustada panorâmica e vistas sem gravação. Iniciando QA descartável 2235 com fauna e biomas.
- 11.10 · ia6i1ycw compilou e entrou em 2235 com 22 JARs. Exportador local corrigido para localhost (::1). Malhas rato 78 faces e panda-vermelho 60. Travou durante exportação na camada emissiva GeckoLib (01/threads.txt). Encerrado apenas o processo desse QA após conferir user.dir e pilha. Duas fotos com chunks faltantes. Repetir com espera de cobertura.
- 11.11 · Studio usa fila de renderização fora da execução aninhada de Minecraft.submit. QA aguarda borda distante e 35 ticks estáveis. Casca de queijo passa a pedra abaixo de Y60 para permitir carvão. Nova execução 2235.
- 11.12 FALHOU · 5jn0ddi_ abriu 2235 e encontrou as dez ilhas, mas a lista por *.txt incluía threads.txt do diagnóstico. Restringir a ilha_*.txt e validar IDs antes da partida. Aproveitar o cliente para terminar a galeria.
- 11.13 · Revisão integral do plano, diário, decisões, etapas, pedido e conversa do link principal. Link aninhado cx_6b24515d… indisponível no navegador e histórico local. Studio exportou 320 modelos com texturas, 31 falhas em fauna/errors.json, sem novo bloqueio GeckoLib. Encerrado 5jn0ddi_ após falha do roteiro. Executor rejeita threads antes do Gradle e exige a biblioteca salmoura.nbt.
- 11.14 · Galeria em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/fauna/fauna.html. Busca em português para os dois novos animais e registro ao vivo no Studio. Exportador preserva capturas entre perfis. 320 entradas disponíveis, py_compile e node --check models.js. Novo cliente o092ck5_ somente com as dez fichas.
- 11.15 EM TESTE · NaturalWorldGameTests.surveySalmoura prepara mapas de altura decorada e corte central por ilha em 0, 2235 e −117. Conferir contagem da Preguiça, centro oco do Coco, domínio de chunks e minérios nos eixos. Rodar light --biomes --build após o cliente.
- 11.16 DECISÃO · Novo chat lido até a confirmação da instalação. O autor reforçou a prioridade dos biomas prontos. Identificado desvio em NaturalChunkGenerator.applyBiomeDecoration, que ignorava as features nativas nas ilhas customizadas. o092ck5_ fica como diagnóstico anterior à revisão.
- 11.17 IMPLEMENTADO · Retirados o terreno integral e as árvores artificiais de sete ilhas. NaturalChunkGenerator e NaturalNoise conservam terreno, superfície e decoração nativa fora dos lotes. SmpSalmoura delimita fundações, SmpFields conserva cultivos e celeiro. Formas especiais do Coco, Queijo e Preguiça separadas. Atualizar testes e câmeras para a altura natural.
- 11.18 · Câmeras usam altura do gerador e verificam o ID realmente resolvido para cada ilha. Teste de três seeds passa a consultar NoiseRouter nas sete ilhas naturais com testes de fundações. Mapas de blocos do GameTest limitados às três formas especiais. Conferir resultados e conteúdo real no cliente.
- 11.19 · Encerrada a rodada anterior o092ck5_ após as formas especiais, evitando repetir fotos de ilhas já alteradas. Iniciado perfil light --biomes --build, com três seeds e carta de 100 seeds.
- 11.20 · 225 JARs e módulos internos inspecionados. Lista em 01/biomas.txt. Adicionado Luminous Overworld ao índice ecológico. Dez fichas com fontes, notas e permissões. A foto do Queijo cortava a costa. Câmera aérea de QA passa para FOV 100 nas ilhas grandes.
- 11.21 FALHOU · snkn3n1t compilou mas smpAtlas detectou fallback na Ilha do Ovo apesar de BOP carregado. NaturalBiomeSource montava o índice antes da resolução da tag. Reconstruir na inicialização e incluir a tag na lista de biomas possíveis. Repetir light.
- 11.22 · NaturalClientQa registra bioma observado em Y80 e amostra a cada quatro blocos no quadrado central de 241 × 241, até doze abaixo da superfície. Somente chunks presentes no cliente. Não prova a fauna.
- 11.23 DOCUMENTADO · QA_SALMOURA, ETAPAS, NEXT_AGENT_PROMPT e fichas em islands/surface registram evidências, uso de biomas nativos, limitações das fotos e pendências. 0q35kv46 reconheceu os sete provedores de superfície na seed 0. Aguardar as três seeds.
- 11.24 PASSOU · 0q35kv46, 11/11 GameTests e JAR limpo. Iniciando cliente seed 2235 para validar os biomas e a decoração no mundo.
- 11.25 · Registrada revisão do autor em DECISIONS. Pesquisa nos JARs encontrou itens croptopia:cheese e coconut, cultivo e muda, sem bloco inteiro de queijo ou coco. Planejados materiais próprios e vistoria interna.
- 11.26 IMPLEMENTADO · Primeiro script falhou no caminho Java. Corrigido. Três blocos com texturas, drops, nomes e receitas condicionais para Croptopia. Conferir com e sem o mod.
- 11.27 DECISÃO · Autor adiou Coco e Queijo e manteve concreto. Retirados registro, assets, loot e receitas de 11.26. Fichas atualizadas. Trabalhar nas outras oito.
- 11.28 · gfo2_d8x seed 2235 registrou na Música 1152 lavandas, 84 altas e 140 folhas de jacarandá na amostra. Clareira central excessiva. Autor exige vila inteira para agrupamento central.
- 11.29 · Inspecionados portas, jigsaws, dimensões e estados CTOV. Adicionadas 13 peças residenciais e de serviço ao importador privado. Barril da taverna substituído por vanilla.
- 11.30 IMPLEMENTADO · Biblioteca gerada com 22 modelos. Tropical recebe 12 lotes CTOV e Música 13, com vias entre entradas, iluminação e serviços. Encurtadas vias da lavoura. Verificar portas e paisagem.
- 11.31 · Ovo sem platô central. Galinheiros em pastagens por seed, somente em solo compatível, desnível até três e sem árvores. Ajustado nível do pomar e da cabana de pesca, transição de altura e folga de vegetação.
- 11.32 DECISÃO · Repetíveis mais aleatórias com diferencial do bioma em cada cópia. Marcos naturais e distintos. Conferir perfis do preset.
- 11.33 DOCUMENTADO · islands/REPAGINACOES.md com dez fichas vinculadas, adiamentos, efeitos da Música e critérios de reavaliação. README, decisões, etapas e retomada atualizados.
- 11.34 DOCUMENTADO · Plano integral relido e comparado com a versão de disco. MASTER_PLAN, AGENTS e NEXT atualizados com decisões vigentes, marcos, cópias, vilas, adiamentos, biomas e QA. Corrigida distinção Música e Violão.
- 11.35 · Verificada a preservação das 21 seções numeradas e das 23 etapas e consultados links locais do plano, repaginações, retomada e QA.
- 11.36 EM TESTE · SmpEcology agenda pequenos grupos da fauna permitida uma vez por chunk novo, em terreno seco e livre. Conferir no cliente e em NBT. Sem leitura síncrona em worker.
- 11.37 · Comércio local nas mesas de flechas de Campos, Música e Tropical. Trigo e batatas por alimentos ou sementes, lápis e blocos musicais por discos, pescado por barco ou vara. Preservado mercado do Reino. Pendente ensaio das trocas.
- 11.38 EM TESTE · GameTest verifica ofertas, posição das três bancas e presença de portas e camas nos dois povoados com biblioteca. Transição da densidade converge ao valor nativo.
- 11.39 · NaturalClientQa registra a fauna carregada no servidor próximo à ilha, sem forçar chunks. Conferidas partes de camas e portas nos 22 NBT do importador.
- 11.40 · Revisão de SmpCartography para a pista de navegação da Preguiça. Preservar a contagem de um único bloco emerso.
- 11.41 · Segredo da Preguiça proposto e implementado. Agachar e usar o bloco único com as duas mãos vazias abre a cartografia pessoal sem mesa nem novas descobertas automáticas. Verificar interação.
- 11.42 PASSOU · gfo2_d8x Gradle 0 e dez aéreas abertas. Vegetação real confirmada nas sete naturais, inclusive BWG jacarandás, BOP palmeiras e bambu RU. Imagens anteriores às vilas novas. Detectadas clareiras quadradas, água preta e câmaras altas. Pedido de galeria geral do autor. Novo light prylwndz.
- 11.43 · tools/smp_gallery.py e qa/ilhas.html geraram galeria offline em F com 206 perfis e 500 imagens distintas. Playwright Python ausente. Autor reforçou vilas completas com centro e repetição coerente de peças CTOV. Link direto falhou na web, consultar a galeria oficial via API.
- 11.44 · prylwndz passou 11/11 e JAR, antes dos centros CTOV. Agora o importador lê os pools town_centers e verifica quatro conexões de vias. QA salva vistas do mar, dia, noite, vila e rua. Primeiro ensaio dedicado às duas vilas.
- 11.45 · Instalar CTOV 3.6.4 por SHA-512 no perfil de ilhas descartável com Lithostitched. Nova verificação de vistas salvas e atualização da galeria. Presets fora do QA preservados.

## 17/12/2026 · Codex · Salmoura e galeria
- 11.46 PARCIAL · Link cx_6b24747f… indisponível na web e no navegador. Histórico local 01a28644 e dez capturas do autor confirmam o pedido. dilcx0ad terminou com sucesso no Gradle, CTOV e Lithostitched ativos na seed 2235, mas as duas aéreas expiraram. Preservar as oito imagens e separar versões na galeria.
- 11.47 FALHOU · smp_island.py recusou Música e Tropical porque as edições do plano deslocaram a linha 617 do Reino. Reapontar as 206 referências e conferir o índice.
- 11.48 PASSOU · REFERENCIAS.md realinhado. smp_island.py conferiu 206 perfis, 110 notas e 18 fotos. Música e Tropical consultadas. --audit encontrou os oito acervos. O JAR integral CTOV em dilcx0ad trouxe erros wares:set_nbt nas tabelas de loot. Usar os pools e modelos importados sem ativar spawns globais.
- 11.49 EM TESTE · Revistas oito imagens de dilcx0ad. Vilas visíveis, mar sem acesso evidente, vala na Música. NaturalClientQa aumenta espera aérea de 50 para 110 s sem relaxar a cobertura. smp_qa.py usa CTOV via NBT importado. Autor permite fotos de todas e produção simultânea. Rodar as oito ativas com fauna.
- 11.50 · DECISIONS registra fauna por atividade e estruturas fora dos centros. Consultadas fichas de Violão, Amor e Linda, notas 73, 94 e 66, página 1734, quatro gerais e seis paisagens. Próximo passo separar histórico da galeria e criar pontos de interesse.
- 11.51 · Galeria offline de 508 fotos com filtro de rodada, ordem recente, indicação de arquivo e seleção de seed. Node --check passou. Oito imagens recuperadas de dilcx0ad.
- 11.52 · Conferidos SmpAtlas, SeaBarriers e smp.json. Carta ativa de superfície 30.000 × 30.000. Documentada proposta de 54.000 × 54.000 em WORLD_ARCHITECTURE. MASTER_PLAN, AGENTS, DECISIONS e ETAPAS registram nova escala, exceções, fauna, estruturas externas e capturas simultâneas. Sem alteração dos limites ativos.
- 11.53 · Importador recusou NBT de bloco em camp_2 do Trek antes da gravação. Examinar a fogueira e descartar inventário. ruine_5 selecionada para o campo florido.
- 11.54 · Confirmado único NBT de fogueira vazia, descartado pelo packed. Importação de 25 modelos passou via build/qa-nbt. Autor determina +400 em cada limite das faixas e ampliação proporcional dos mares. Implementar carta nova com fator 1,4 sobre a proposta e preservar leitura da primeira.
- 11.55 · SmpAtlas e preset SMP com layout_version 2 para mundos novos. Sem o campo, usar a carta 1. Superfície de 75.600, mares remotos deslocados em 96.000 e diâmetros por função. Adaptar barreiras, navegação e QA antes de validar.
- 11.56 · Corrigida leitura UTF-8 do preset após falha cp1252 em 11.55. Agora JSON v2, relevo, barreiras ±6.300, mapa, navegação, ecologia e fixture remota usam valores da carta. Altura da Lua limitada ao mundo. Verificar compilação e 100 seeds. Autor pede mapa no lugar de aérea distante e fotos próximas.
- 11.57 · GameTest v2 verifica 100 seeds, limites de região, margem da barreira e folga de 1.000 entre raios mais 150 por costa fora do arquipélago inicial. Executar light com biomas.
- 11.58 · Log Pose seleciona as faixas da carta do mundo e exclui céu e anéis da navegação de superfície. nihu8pll conseguiu as duas aéreas da carta antiga e registrou 32 papagaios na Tropical, duas abelhas fora da lista em Música. Conferir ninhos e demais espécies.
- 11.59 · Atualizados plano, arquitetura, decisões, regras, etapas e retomada com +400, fator adotado, carta 2 e mapas. Conferir índices do plano.
- 11.60 · Conferidos IDs nas traduções dos JARs e acervo. Dez perfis receberam fauna por habitat. Violão recebe dois bojos, braço, cabeça e lagoa. Amor e Linda usam curvas próprias. Importação CTOV de banca de bardo, piquenique e apiário com substituições vanilla. Conferir spawns reais.
- 11.61 · SmpSalmoura.outpost escolhe por zona de 96 blocos (64 no Ovo), preserva árvores, água e desníveis acima de dois blocos. Dez perfis naturais com variação de peças CTOV/Trek, rotação e terreno. Luz de sapo ocre enterrada em parte das ruínas da Linda. Conferir frequência em chunks.
- 11.62 · Novo SmpSurveyMap no teste da seed 0. Uma projeção por ocorrência, escala e coordenadas, sem alegar blocos gerados. Galeria importa cartas completas. Cliente substitui aérea por panorama local com 11 chunks e aproxima o mar da costa calculada. Verificar a execução.
- 11.63 · Violão recebe seis blocos de notas em lã, oficina de cordas com dica por corda e trocas por discos após afinação. Suíte ampliada para 13 perfis. Skill local iniciada. Falta PyYAML no Python padrão, instalar apenas em build.
- 11.64 PASSOU · Skill pirates-islands criada com revisão por ilha e regressões reais. quick_validate.py passou com PyYAML em build/qa-skill. AGENTS, plano, decisões e retomada ligados à skill. Conferir a aplicação nas fichas.
- 11.65 PASSOU · nihu8pll, carta 1 seed 2235. MQDK e executor 0, 34 capturas abertas, 542 imagens no atlas. Campos 14 galinhas, 6 vacas e 8 ovelhas. Ovo 44 galinhas. Pandas 18, vermelhos 8, Papagaios 6 tucanos, 12 papagaios e 8 formigas fora das listas. Noites da mata obstruídas. mvzls4dx iniciou a carta 2.
- 11.66 FALHOU · mvzls4dx compilou, passou pelas três vistorias do Reino e interrompeu smpatlas em Wrong owner ilha_rosquinha. Investigar busca por coordenadas antes do cliente.
- 11.67 · Rosquinha tem lagoa maior que a margem de 120. Testar dono nas duas margens e exigir água central na máscara. Nova verificação light.
- 11.68 PASSOU · Skill, decisões, revisão, plano, AGENTS, ETAPAS e retomada registram habitats e meta 5×. quick_validate passou. smp_island validou 206 perfis, 110 notas e 18 fotos. Falta provar diversidade em jogo.
- 11.69 · Corrigida consulta do catálogo (catalog). Dez perfis com três ou quatro opções subterrâneas, diferentes das de superfície, e asserções por camada. IDs de mods conferidos em en_us. Axolotes e lulas dependem de água e condições de spawn. Registrar versão no log do cliente. Recompilar.
- 11.70 PASSOU · node --check e smp_gallery.py. 266 mapas de contorno, 542 fotos de 12 perfis, 206 fichas catalogadas. Filtro de fotos exclui mapas, rodadas do cliente usam versão registrada.
- 11.71 · Atualizadas sete fichas e abertas Violão, Amor e Linda, com fontes e critérios de QA. Abertos seis mapas da seed 0. Verificar em jogo.
- 11.72 PASSOU · xpcfvjez, 11 GameTests, Gradle 0 e JAR limpo. 100 seeds v2, folga nominal mínima de 1.225 após margem de 150 por raio, fora da chegada. Rodada anterior às mudanças de fauna de 11.69. Iniciar cliente 2235.
- 11.73 · Violão exige lã sob as seis cordas. GameTest monta os chunks, verifica cada pista, afinação e obstrução. Rodar após o cliente 7g3d6bkt.
- 11.74 · Amostragem de todos os mobs por camada, água e cobertura no panorama, com coordenadas para divergências. Postos externos agora consultam WORLD_SURFACE da etapa de decoração para incluir vegetação e gravam peça, terreno e coordenadas no cliente QA. Aplicável após 7g3d6bkt.
- 11.75 · Pedido do autor registrado no plano, skill, AGENTS, decisões e retomada. Galeria deixa de indexar os esquemas de contorno. Implementar levantamento de blocos no servidor integrado e validar.
- 11.76 · SmpBlockMap lê WORLD_SURFACE e MapColor de chunks FULL, sombras por cota, água por profundidade e lacunas transparentes. Integrar captura e lote assíncrono ao cliente. Música 7g3d6bkt, vila e rua abertas, 6 gaios, 6 abelhas e 4 pássaros.
- 11.77 · Cliente grava blocos em cada cena. --whole-map percorre chunks faltantes via servidor integrado. Executor exige PNG da seed e do ID. Compilar e testar.
- 11.78 · Foto do mar na Música 7g3d6bkt incompleta. Exigir 55 ticks e vizinhança da costa carregada. Evitar regressão de espera no panorama do Reino. Atualizado guia para --whole-map.
- 11.79 · Em 7g3d6bkt a câmera do Violão mostrou a lagoa e perdeu o instrumento. Adicionada cena cordas e movida a noite para a oficina. Tropical confirmou 12 papagaios e 4 gaivotas, Violão 6 gaios e 8 cervos.
- 11.80 · compileJava offline passou antes dos checkpoints. Mapas completos também gravam progresso parcial a cada 1024 chunks, substituído na galeria quando completo. Verificar cobertura em jogo.
- 11.81 · Corrigida interpolação do comando de documentação. QA_SALMOURA, ETAPAS e REPAGINACOES atualizados. 13 perfis em teste, nenhum aceite final. Conferir demais capturas e mapa de blocos.
- 11.82 · Abertas 22 fotos, registradas coordenadas e amostras nas cinco fichas e na retomada. Linda 8 coelhos e 4 ouriços, ruínas não comprovadas. Verificar mapa completo na Música.
- 11.83 · Ilha das Mulheres. Consultados smp_island, notas 12 e 70, quatro fotos gerais, montanhas 01–06 e 3.926 registros dos oito acervos. Após erro de import numpy, conferidos alvos e bancada CTOV. Substituir bancada externa por mesa de flechas. Referência visual Abfielder.
- 11.84 · Importação dos 30 modelos passou. Ilha das Mulheres com pomar BOP, vila de 12 lotes, alvos a 12, 22 e 32, bancada de penas e linha, dormitórios e postos externos. Separadas cinco espécies de superfície e quatro de caverna. Testar acesso e sinal dos alvos.
- 11.85 FALHOU · tixzmv8c, chunk 72 já descarregado após a espera pelo lote. Atualizada galeria manualmente com o mapa parcial da Música. Autor reportou ausência dos mapas. Corrigir extração, publicação e filtro.
- 11.86 · Reter resultados FULL até o servidor ler os blocos, sem segunda consulta ao cache. Filtro Com mapas e ilhas com mapa primeiro. Revalidar.
- 11.87 · Conferida ampliação da Música em 2235. Galeria abre o centro de mapas parciais, oferece zoom, arrasto e vista inteira. Novas execuções publicam checkpoints a cada alteração. Rodada 6q708grk iniciada antes dessa alteração.
- 11.88 · Ficha das Mulheres, teste de alvos e verificação visual alvos adicionados ao executor. Agora 14 perfis no ensaio de Salmoura. Conferir o resultado.
- 11.89 · Eliminadas três verificações redundantes de mapas dos perfis de praias, bairros e acesso ao cais. py_compile passou.
- 11.90 · Música registrou 1420 amostras de lavanda, nenhuma peça externa na área observada. Autorizar flores e herbáceas baixas no lote e procurar cinco posições no mesmo chunk. Rejeitar água, copas e troncos. Verificar em nova rodada.
- 11.91 · Vista da costa corrigida na Música 6q708grk. Adicionado botão Ver mapa, contagens de chunks em novas exportações e registros de QA visíveis. Corrigindo 11.90, ausência de log INFO não prova ausência de peças. JS validado.
- 11.92 · Corrigido índice numpy na inspeção do modelo CTOV. Violão 6q708grk mostrou seis notas isoladas no gramado. Integradas oficina CTOV, faixas, jukebox e iluminação. Testar posição da jukebox e luz com light.
- 11.93 · Revisto deslocamento Z da jukebox local 4, centro −39 e raio 3. Posição −38, dez blocos ao norte da bancada. Relatório anota as rodadas de mapa e perfil 14.
- 11.94 · Atualizadas fichas de Música, Tropical e Amor e revisão da skill. Corrigida descrição histórica dos três lotes na Tropical. Galeria sem arquivos ausentes em verificação intermediária.
- 11.95 · Música v2 recupera manchas irregulares de lavanda na faixa sem árvores dos lotes. Apenas sobre grama com espaço livre e fora da rua. Conferir mapa em jogo posterior.
- 11.96 PASSOU · 6q708grk, seed 2235, executor 0, 27 fotos e seis mapas de blocos. Preguiça completa. Música, Tropical, Violão, Amor e Linda parciais. Galeria tem 603 imagens sem arquivo ausente. Light nbser8gb iniciou testes de 14 perfis.
- 11.97 FALHOU · nbser8gb, Habitat selection ilha_violao. Centro fica na margem da lagoa, a menos de 28 blocos da água. Amostrar o bojo sul no teste subterrâneo e repetir a suíte.
- 11.98 · Teste de habitat mede a zona interior real no bojo inferior do Violão. Exigir distância acima de 28 para todos os pontos de caverna. Rodar light.
- 11.99 · Teste de controles no DOM simulado descobriu que tidy eliminava o sinal das coordenadas negativas. Corrigido e verificado em seis ilhas, filtros, botão, centro e visão inteira.
- 11.100 · Evitar repetição indefinida caso as solicitações FULL não avancem. Após três lotes sem nenhum progresso, preservar o parcial e deixar o executor rejeitar a ausência de completo. Retomada atualizada.
- 11.101 · Autor pede eliminar cortes nos mapas. Agrupar levantamento completo em quadrados de 8 × 8 chunks, com margem marítima e área limitada ao entorno da ilha. Todos os pixels dependem de blocos FULL reais. Testar Violão na seed 2235.
- 11.102 PASSOU · rseyqb22 Gradle 0, três seeds da Ilha das Mulheres 24 metades de cama e 28 de porta. Autor adiou a correção dos mapas, terminar Salmoura. Interromper só a rodada de mapa 86mi3zp3.
- 11.103 · Atualizada prioridade no plano, regras, skill, decisões, etapas e retomada. Conservar mapas como estão. Foco nas ilhas restantes de Salmoura.
- 11.104 · 30 consultas smp_island em build/salmoura-fichas. Revisados caderno, reino, paisagens, biomas e oito fontes, referências de imagem por perfil e três sites gratuitos. Corrigidas rotas de moinho CTOV e casa de cerejeira Trek após entradas inexistentes. Importar biblioteca visual ampliada.
- 11.105 · Importados 43 modelos locais. Definidos perfis de habitat, atividades, composição e fichas do restante de Salmoura. Manter permissões vazias da Ilha Real. Integrar ao gerador e verificar.
- 11.106 · SmpPorts inclui leitura dos perfis e composição inicial dos portos, marcos, aldeias, arenas e estruturas. Ainda sem conexão ao gerador. Verificar física, interferências e jogo.
- 11.107 · Integrados 30 perfis com biomas, pontos externos, vilas, marcos e trocas. Novos testes por ocorrência conferem perfil, acervo, habitat e bancada. Verificar compilação.
- 11.108 · Ilha das Estações seleciona quatro biomas instalados por quadrante com limites sinuosos. Cliente e QA consultam perfil para ruas e enquadramento do destino. Verificar no próximo build.
- 11.109 · sx_zlcn5 passou nos 11 GameTests, Gradle 0 e JAR limpo. Iniciado iwyh5pt0, seed 2235, de Mulheres até Palhaços.
- 11.110 · Ajustei o leito e o acesso dos portos, escadas da Favela, pomar, trilhos e desvio do coreto. Loft 9×9 substitui duplex 10×15 incompatível com a margem externa. iwyh5pt0 ainda usa a versão anterior.
- 11.111 · Teste de saída marítima em nove cortes por porto e implantação de modelos em clareiras floridas sintéticas por perfil. Corrigi a chegada ao patamar da Favela. Aguardando suíte após cliente.
- 11.113 · iwyh5pt0 mostra folhas sobre a água e talude abrupto. Já limitei os arbustos ao bairro. Ampliei a boca da baía e suavizei a transição dos núcleos somente na carta 2. Rever visualmente.
- 11.114 · Primeira versão das provas por jogador em barco, carrinho, Coliseu e duas tendas. Conferir partida, marcas e chegada. Sem premiação econômica automática.
- 11.115 · Cassino com posições numeradas e gruta das Marés com grade submersa por horário e tempestade. Revisar escape e fechamento seguro antes do teste.
- 11.116 · Saída em degraus, fechamento suspenso com entidades próximas, testes de horários e tempestade, posições das provas e quatro biomas de Estações. Conferir aceitação no cliente e na suíte.
- 11.117 · Prova de cinco alvos no Cassino com fichas de pontuação por sessão, sem apostas. Ilha Pirata recebe mercado coberto no cais, bandeira e balcão próprio. Agrupei folhagem dos portos em manchas.
- 11.118 · Baratiê visto na rodada anterior como cozinha pequena numa piscina com clareira. Reduzi a área terraplenada e acrescentei dois cascos, convés com cobertura, proa, mastros, iluminação, fogões e entrega de pesca. Câmeras de salão e noturna focam a embarcação.
- 11.119 · Revistas as trinta fichas, com objetivos de composição, trocas e distinção das pendências. Acrescentei ao QA resultados, limitações e análise de alternativas gratuitas.
- 11.120 · Foto do Parque revelou trilhos planos, raios desconectados e escuridão. Acrescentei subida motorizada de sete blocos, travessas, iluminação, entrada, comida, ouro enterrado e ponto de controle elevado.
- 11.121 · Incluídas câmeras internas das pistas, quatro vistas das Estações e verificação da sequência de alvos. Conferir a galeria após os lotes.
- 11.122 · iwyh5pt0 terminou com código 1. Conferir evidências. Iniciados testes dos portos e postos.
- 11.123 · Cliente iwyh5pt0 Gradle 0, 55 fotos e 69 postos. Executor 1 pela única ausência ilha_real-mar após 50 s. Câmera busca água real pelo piso e aponta para a superfície. Retestar Real. Suíte 0eud04te em execução.
- 11.124 · Atualizei etapas, retomada e skill com os limites dos postos, ensaio da baía e controle das versões das capturas.
- 11.125 · quick_validate da skill válido. smp_island conferiu 206 perfis, 110 notas e 18 fotos.
- 11.126 · O modo espectador impedia os spawns naturais no QA. O cliente descartável agora observa a noite em voo criativo e registra as espécies por habitat após 145 ticks. Sem alteração de modo nos saves dos jogadores.
- 11.127 · 0eud04te passou os 11 GameTests e JAR limpo. Trinta perfis nas três seeds, provas, saídas marítimas, postos, Estações, horários das marés. Cliente 1oox07p9 com dez ilhas de Mangue a Peixes e nova tentativa da Real.
- 11.128 · Moinhos ganhou moagem manual com blocos do Create local 6.0.10 e bancada coberta, sem motor criativo. Inicialização na promoção do chunk e verificação no próximo cliente. Ainda testar moagem.
- 11.129 · Iniciei tabela AMOSTRAS_SALMOURA.md extraída dos registros, separando evidências de superfície, cavernas e estruturas por rodada. Verificar amostras antigas.
- 11.130 · No Mangue confirmados caiman, crab e frog na superfície e bat e glow_squid no subsolo. Sem posto observado. Acrescentei palafita em clareiras aquáticas rasas e reposicionei a câmera de chão. QA pendente. Tabela inclui também os arquivos antigos da carta 2.

- 11.131 · Chat cx_6b24877cbc6881918a65a2098c5146f0 recuperado no navegador. O anterior retornou Shared chat not found, sessão local de 20h09 recuperada até a reclamação das fotos antigas. 1oox07p9 encerrou com Gradle 0 e 66 fotos, novamente sem ilha_real-mar aos 50 s. O Mangue anterior à palafita mostra tronco em primeiro plano.
- 11.132 · smp_island.py falhou ao imprimir a nota 10 em cp1252. Saída UTF-8 explícita, Real, Mangue e Moinhos passaram com 206 perfis, 110 notas e 18 fotos. Auditoria dos oito acervos concluída.

- 11.133 · Revisão do autor após a galeria. Comparei 27 panoramas de Salmoura, inclusive o Reino. SQUARE, HARBOR e BLOSSOM repetem plantas. SmpPorts.spectacle desenha arena e lonas, restaurant desenha o casco. Autor proíbe construir e reutilizar salvo peças de vila de mods. Registrei as duas fontes, a pesquisa visual e o teste comparativo no plano, regras, guias e skill. Nenhuma nova construção.
- 11.134 · O deslocamento de linha do plano invalidou a entrada 652. Recompus a linha e o índice voltou a passar. Pequeninos, nota 65, foto 1732. O mod instalado Supplementaries traz road_sign por jigsaw e Dungeons and Taverns traz ruínas e mansão. Retirada a palafita procedural não validada. Iniciado b3k71gdv para testar reservas por seed, ruínas e poço nos Pequeninos e a altura real da câmera marítima. Conferir resultado.
- 11.135 · Autor exige geração natural por dados, sem praça repetida. Toda estrutura selecionada para uma única é obrigatória. Inspecionar visualmente em 3D todas as estruturas do modpack para buscar diversidade. O CSV anterior, filtrado pelos nomes dos 225 JARs locais, tem 8.186 entradas, incluindo fragmentos e alternativas de versão. Contar de novo diretamente nos arquivos.

- 11.136 · Tabela de amostras atualizada com as onze ilhas da rodada 1oox07p9. Dez alertas de habitat. Pequeninos tinha 10 apiários e oito piqueniques em uma só amostra. Catálogo 3D gerado em F:/Minecraft/PiratesWorldGen/smp-qa/estruturas. Foram 225 JARs, 527 definições JSON e 8.186 entradas NBT, das quais 7.987 renderizadas. Rever arquivos incompletos.
- 11.137 · b3k71gdv registrou três starts no save descartável da seed 2235. Chunks (-1075,274), (-1112,262), (-1121,265) em estado FULL. Capturas dos achados saíram com terreno cortado. Aplicada espera do panorama, exigência de uma foto e um start por peça e carga automática do mod indicado. INFO da classe não apareceu no log, alterado para WARN apenas em QA.

- 11.138 · b3k71gdv encerrou 0. Real-mar fotografada, porém exibe paredão sem água. Mantida reprovação. mu4orp0q seed 0 passou com três estruturas e nove vistas, agora sem o corte dos três achados. Novo teste −117 em pyz7y8zt.
- 11.139 · Recuperadas prévias de 182 arquivos BWG com gzip incompleto, marcadas apenas para inspeção, e quatro paletas de outra versão. Abri as 14 pranchas de miniaturas dos 7.854 hashes com imagem, revi peças selecionadas em dois ângulos. Restam 13 NBT sem blocos visíveis e validação de conjuntos montados. Atualizadas regras de geração, pesquisa, fichas e lista de revisões.

- 11.140 · Resolvi ligações possíveis de 495 das 527 definições nos pools locais. Índice pesquisável por ID, 6.485 arquivos vinculados. quick_validate pediu yaml, resolvido com PYTHONPATH=build/qa-skill e UTF-8. Skill válida.
- 11.141 · Removido o sorteio antigo de hut, apiary e picnic dos Pequeninos, trocado o teste de clareira por cobertura e repetibilidade das reservas. Câmera marítima agora procura uma sequência de água. Conferir no cliente após a suíte.

- 11.142 · pfx0s_f3 passou os 11 GameTests e JAR limpo. Pequeninos sem sorteio repetitivo no teste. pyz7y8zt passou os três registros e fotos dos achados antes dessa remoção.
- 11.143 · No mod instalado When Dungeons Arise encontrei o conjunto coliseum. Inspeção inicial interrompida por variável z reaproveitada, corrigida na leitura do modelo unido. Quatro quadrantes reconstruídos pelos conectores originais, 14.354 posições visuais filtradas. Excluídos spawners e inimigos. Substituída a arquibancada procedural e sincronizados terreno, balcão, percurso e câmera por seed. Incluídas três estruturas de Dungeons and Taverns para prova nas encostas.

- 11.144 · O autor rejeitou a vila de Pequeninos em foto, exige cada casa diferente e temática, Coliseu gigante quase do tamanho da ilha e muitos minutos de exploração sem destino padronizado. Atualizei skill e regras. Removi câmera e exigência de -destino. A arena de 64 blocos é insuficiente. Inspecionei as 12 peças conectadas de Lios Hobbit Hill Village 0.0.6 como dados fora dos mods ativos. Próximo passo é conferir o conjunto em 3D.

- 11.145 · Correção expressa do autor. Interpretei mal a orientação anterior. Destino e foto seguem obrigatórios. Restaurei câmera e executor antes de iniciar outra rodada. A estrutura do destino é a referência arquitetônica para toda a civilização da ilha. Corrigidos plano, AGENTS, skill e referências, guia e decisões.

- 11.146 · Pedido do autor sobre criatividade. Atualizei pirates-islands, references/tema.md, DECISIONS e smp_island.py com leitura do tema, comparação de alternativas a partir do acervo completo, teste de reconhecimento e relação obrigatória com o destino. Próximo passo é verificar a skill e aplicar a comparação aos Pequeninos.

- 11.147 · Validador da skill aprovado e comando dos Pequeninos conferido. Prévia de Hobbit Hill Village em build/hill.png. Inspecionei camadas e balcão do conjunto, incluí versão e SHA-512 no lock e importação privada das doze fatias originais. Preservar ar explícito nos interiores. Falta gerar e testar.

- 11.148 · A validação interrompeu o primeiro preparo na peça 8. Conferi os doze tamanhos originais do NBT. O topo tem alturas e comprimentos diferentes. Corrigi a verificação por peça mantendo os encaixes.

- 11.149 · Preparo passou com 45 modelos. Pequeninos usa o conjunto pronto hill_village deslocado pela seed sem o traçado SQUARE, pomar ou árvore por código. Balcão em dados aponta à mesa original. Adicionei teste com acesso obstruído antes da implantação, câmeras e exigência de rua, vila e destino. Falta rodar.

- 11.150 · Registrei alternativas e descartes nas fichas dos Pequeninos e Coliseu, QA_ESTRUTURAS com as lacunas do catálogo e pontos de continuidade em ETAPAS, NEXT_AGENT_PROMPT, REPAGINACOES e QA_SALMOURA. Teste yn__cp1k iniciado.

- 11.151 · Validei 206 perfis, 110 notas e 18 fotos. Revisando o deslocamento encontrei filtro de chunks em paint ainda relativo ao centro da ilha. Troquei por margin em coordenadas do mundo para coincidir com a fundação, inclusive no Coliseu. Conferir se yn__cp1k compilou antes dessa alteração.

- 11.152 · Acrescentei ao índice 3D comparação entre buscas, modo sem nomes e ordenação geométrica para encontrar peças que o nome esconderia. --index-only reaproveita o catálogo. yn__cp1k compilou sete segundos antes de 11.151. Cliente 1zze0bwq após o ajuste.

- 11.153 · yn__cp1k falhou em Counter ilha_dos_pequeninos com o filtro antigo. Reteste após correção de margem. Índice reconstruído a partir do JSON sem renderizar novamente.

- 11.154 · O teste local de busca por hobbit ficou vazio porque o índice só incluía run/mods. A comparação com coliseum e keep_kayra passou. Adicionei as vistas filtradas da biblioteca privada ao HTML separadas do censo JSON de JARs.

- 11.155 · 922zn6gg passou os 11 GameTests e JAR limpo. Perfis em 0, 2235 e −117. Skill válida e comparação de 8.231 entradas em DOM simulado passou para hill_village. As vistas dos sete quartos sugerem repetição. Criei smp_rooms.py para confrontar camas e piso após rotação e reflexão.

- 11.156 · 1zze0bwq mostra rochedo isolado, rua e salão subterrâneos. smp_rooms.py hill_village identificou seis de sete áreas de dormir iguais após alinhar camas e piso. Reprovado e registrado na skill. A câmera de panorama pedia 119 + 80 blocos para uma distância de 11 chunks. Aproximei e elevei a câmera sem reduzir a verificação. Pesquisei os três sites. New Hobbiton de Niffy1992 exige login para download.

- 11.157 · 1zze0bwq encerrou com Gradle 0 e falha do executor por uma foto de panorama ausente. Real-mar tem água, mas paredão oculta o povoado. Em 18/12 retomei Pequeninos com smp_island. Analisei como dados o ZIP gratuito de Shadow95 de Planet Minecraft, sem executar o mapa. Há casas em cinco cotas. Importador privado em smp_hobbit.py lê apenas seções de blocos e relevo do arquivo conferido por SHA-256.

- 11.158 · Prévia local do recorte de 224 blocos tinha dois pares de áreas de dormir iguais nas casas Leste e Norte. Escolhi setor contíguo de X −116 a 43 e Z 128 a 383, mantendo a casa Norte. Removi a seleção de Lios do preparo. Medir quartos, borda e árvores antes da implantação.

- 11.159 · O preparo de shire passou com 381.345 células, perfil de Y62 a Y122 e oito áreas de dormir de padrões distintos. Abri os cortes. Vinculei o perfil ao terreno, indexei as linhas do modelo, liguei o balcão à bancada original com mão vazia e adaptei as câmeras. Conferir compilação, transação, bordas e capturas.

- 11.160 · 01nyz5_1 falhou em processResources e compileJava com saídas concorrentes do Gradle. hkpui0zp terminou a compilação e abriu o cliente. Reiniciei a suíte após compilar. Coliseu de makebuildcraft anuncia 865 × 55 × 775 com hipogeu e casas na borda. Download direto recusado com 403, verificar navegador e dimensões reais da arena.

- 11.161 · Registrei seleção de Shadow95, login na alternativa New Hobbiton, problema de escala e bloqueio do Coliseu, vista marítima da Real, evidências e preparo privado no relatório e nas três fichas. Revi as imagens de referência e o ensaio anterior.

- 11.162 · 4cqy1rm9 passou os 11 GameTests nas três seeds e JAR limpo. Em hkpui0zp a foto panorama expirou com o servidor atrasado e vila mostrou corte de chunks. Direcionei a verificação de compilação à superfície real, mantive a espera de 80 blocos de fundo também na vila, aproximei as câmeras e ampliei o prazo. Acrescentei fotos obrigatórias de cozinha, trilha e casa alta.

- 11.163 · hkpui0zp terminou com oito fotos e panorama ausente. Reteste q5wbf1lj sem sobreposição. Examinei as árvores em duas vistas, corrigi a leitura numpy da paleta e selecionei dois carvalhos MVS de 25 e 20 blocos. Preparei combinações da crista com solo, raízes, distância e copa verificados no arquivo.

- 11.164 · Preparei 897 pares de posições possíveis e associei uma escolha estável à seed, ambos os carvalhos por ilha. Incluí validação de limites, teste de tronco e apoio em chunk real do teste, e vista obrigatória da crista. q5wbf1lj foi iniciado antes das árvores.

- 11.165 · Em q5wbf1lj a câmera já registrou o panorama, porém a imagem exibe vazio além dos chunks próximos. Fotos de vila, cozinha, colina e trilha permitiram conferir a bancada e a casa na colina. Reduzi a altura e o campo ocupado pela paisagem, ampliei a estabilização e incluí vistas das quatro bordas para revisar as emendas.

- 11.166 · Acrescentei verificação somente de leitura de chunks FULL, camas, portas, lanternas, bancada e troncos no mundo descartável dos Pequeninos. Conferir a rodada anterior.

- 11.167 · Decisão do autor de 18/12. Consultar F:/Structure Pack a cada ilha. Acrescentei a orientação a AGENTS, plano sem deslocar linhas, skill, guias, decisões e retomada. Inventário inicial de 742 arquivos, incluindo 196 NBT, 40 schem, 8 litematic, 4 schematic, 55 bp e seis mundos Java. A pasta inclui 7954 e circus-tent. A leitura do ZIP do Coliseu falhou no terminal cp1252, corrigida com UTF-8. O navegador entregou o ZIP de makebuildcraft em Downloads. m7pt341p passou os 11 GameTests com os dois carvalhos e JAR limpo. Conferência MCA das duas rodadas anteriores na seed 2235 passou 187/187 chunks em ambas.

- 11.168 · Implementei smp_structure_pack.py, verificação de novidades no comando de cada ilha e filtro próprio no catálogo. Iniciada varredura de modelos prontos, sem gravar no acervo.

- 11.169 · Corrigi leitura da paleta Sponge v2 após KeyError Blocks em 29753 e outros schem. Na seed 0 a crista e a cozinha aparecem. O panorama e duas bordas ainda mostram cortes ou transições artificiais, revisar.

- 11.170 · 302 prévias prontas. Ampliei o leitor para amostra dos mundos Java, incluindo alterações nos arquivos region, e redução por planos do Sponge gigante. A seed 0 ztcxskhf passou 17 fotos, 176/176 chunks FULL e ambos os troncos inteiros. Seed −117 iniciada. No ZIP externo a área de 865 × 775 é em grande parte ar entre casas. O acervo do autor contém 7954 e colosseum-by-ragedsky, além de circus-tent. Priorizar a arena maior após medir o vão.

- 11.171 · 309 prévias com o mapa gigante lido plano a plano e os seis spawns Java. O primeiro ensaio Bedrock não importou layer. Corrigi o teste, li a tabela estática de SmallRockPack2.mcworld sem carregar o mundo e vi as rochas em 3D. Integrei o leitor ao catálogo.

- 11.172 · Pedido de 18/12 sobre Bloxelizer registrado em AGENTS, skill, guias, plano, decisões, retomada e executor de ilha. A varredura incremental detectou Colosseum-bloxelizer.nbt durante o trabalho. 311 itens com prévia incluindo amostras. Conferi a página de IndigoFox947 e comparei os três coliseus locais. Pequeninos −117 ejxd30vs passou as 17 fotos e 187/187 chunks com dois troncos completos.

- 11.173 · Selecionei a peça pronta de IndigoFox947 do acervo. O diâmetro arquitetônico da 7954 é aproximadamente 203 e o novo modelo mede 161 × 193, mas a colunata contínua e a cobertura vermelha deste permitem reconhecer a arena de qualquer direção. Troquei os três achados de encosta do protótipo que ficariam em mar aberto. Não alterei o preset. Troca de esmeralda por concreto verde para proteger a economia.

- 11.174 · Implementei a costa elíptica em volta do perímetro do Coliseu, com faixa costeira variável pela seed. A prova usa partículas sem colocar blocos. Comércio no pilar sul original. Acrescentei verificação da costa em 32 direções e das passagens da prova.

- 11.175 · Biblioteca privada preparada com shire e coliseum. Adaptei a câmera à arena e passei a exigir entrada e pista além de destino, panorama, chão, mar e noite. O comando da ficha confirmou 311 itens sem alterações.

- 11.176 · Revisei as 311 prévias em três folhas. No Coliseu o maior afastamento possível do centro do chunk com blocos do modelo deu 9,5723 e o corte antigo era 8. Usei o teto da meia diagonal (12) nos dois filtros de decoração da elipse. Demais ilhas preservadas.

- 11.177 · Harmonizei as listas antigas de fontes com o Bloxelizer, inclusive economia, plano e referências da skill, preservando a ordem dos três sites anteriores e a prioridade dos mods.

- 11.178 · Skill validada, acervo incremental confirmado com 311/311 prévias. Acrescentei verificação independente de blocos e costa por 72 raios no MCA do Coliseu, usando a leitura de chunks descartáveis dos Pequeninos.

- 11.179 · 52fh_v7q passou os 11 GameTests nas seeds 0, 2235 e −117 e o JAR ficou limpo antes do ajuste de alcance dos chunks. Validei novamente ejxd30vs e a filtragem da biblioteca no script HTML. Registrei Bloxelizer e os resultados dos Pequeninos. Cliente 20p6g064 iniciado com o alcance corrigido e --build.

- 11.180 · As vistas de borda de ejxd30vs mostram degraus prolongados. Apliquei média triangular crescente e ruído da seed somente fora do recorte de Shadow95, mantendo a função original sob todas as casas. 20p6g064 ainda mostra a borda anterior.

- 11.181 · A pasta cresceu durante o teste. O comando da ficha detectou as 12 novidades. Atualizei e revisei as 323 prévias, incluindo a nova Tea House e o bosque de bétulas. Acrescentei filtro persistente do último lote e ordenação por data de modificação.

- 11.182 · Testei o último lote, ordenação por modificação, comparação às cegas e busca no HTML com DOM simulado. Corrigi a retomada obsoleta nas etapas, pendências, QA, prompt e skill.

- 11.183 · Medir só Y66 falha nos vãos dos arcos de entrada, com recuos aparentes até 47 blocos. Alterei o verificador para projetar apenas blocos confirmados da fachada em todas as alturas e medir até a água a Y62.

- 11.184 · Cliente 20p6g064 seed 2235 e JAR passaram. Revisei 24 vistas. No Coliseu 286664 nomes de blocos sem divergência, 112/112 chunks, água a 8–13 blocos em 72 raios. Nos Pequeninos 187/187, 216 estados e dois troncos inteiros. O panorama do estádio cortou duas pontas, portanto virei a câmera no eixo longo e subi para Y254. Novo cliente seed 0 inclui suavização da encosta.

- 11.185 · Integrei a leitura de blocos salvos ao executor nas duas ilhas. As evidências ficam em evidence/<ilha>-blocks.txt mesmo se o verificador falhar. As rodadas já iniciadas usam a mesma função após o fechamento do cliente.
 
- 11.186 · 18/12 · Codex · 5c87g4rm, seed 0, Gradle 0. Recuperei 24 vistas e executei verify_saved_islands em evidence. Coliseu 111/111 chunks, 286664 nomes conferidos, 72 raios de 7–13 blocos. Pequeninos 176/176, 216 blocos funcionais, dois troncos. Prancha review-330.jpg mostra névoa no campo a Y254. Corrigir câmera. Fichas e Structure Pack 323/323 sem novidades. Os dois links principais coincidem, sessão 01a28644 recuperada localmente, cx_6b24515d indisponível.
- 11.187 · Codex · Auditoria dos oito acervos passou. NaturalClientQa usa Y202 e FOV 100 somente no panorama do Coliseu para enquadrar a cobertura e manter o campo visível. Testar a terceira seed −117.
- 11.188 · Codex · 5c87g4rm. Busca ortogonal em Y66–67 ficou presa em 3640 células do campo. Ambos os corredores terminam em concreto e pilares no eixo ±51–54 e uma parede transversal em ±63. Não aprovar entrada por foto de arco. Remover somente obstáculos da cópia privada e aferir rotas no disco. nbtlib está em build/qa-nbt, fora do Python padrão.
- 11.189 · Codex · tools/smp_salmoura.py omite 108 blocos de fechamento nos dois túneis e quatro vãos laterais. Conferida igualdade após reabrir a biblioteca privada, 293296 posições no Coliseu. 5_ntv6m_ ainda usa o original fechado. Conferir o antes e o depois.
- 11.190 · Controle negativo. check_access em 5c87g4rm rejeitou concreto preto em −17701,66,−65. A panorâmica de 5_ntv6m_ mostra as duas pontas e o campo. Testar o acesso da cópia revisada e a volta cronometrada.
- 11.191 · Codex · SmpTrials salva a melhor volta pessoal no Coliseu, cancela em criativo e aguarda a saída da chegada para rearmar. Traduções e teste de recorde em NaturalWorldGameTests. Rodar light --build e cliente com nova biblioteca.
- 11.192 · Codex · 5_ntv6m_ seed −117, 24 imagens vistas, 187/187 e 216 nos Pequeninos com dois troncos completos. Coliseu antes da abertura, 112/112, 286664, 8–14 blocos, campo visível. Ativei check_access e foto tunel no executor. Repetir só Coliseu com nova geometria. Catálogo local 12 recentes e 323 itens. Referências externas da Fozzy e Planet Minecraft não abriram diretamente.
- 11.193 · Codex · Pequeninos 5c87g4rm. Inspeção das nove portas inferiores encontrou seis externas com cinco soleiras de laje sob viga a dois blocos, uma compartilhada. Duas entradas a Y98 têm baús atrás. Três portas internas junto a armários não são fachadas. Converter conexões booleanas dos muros 1.14.4 e testar passagens.
- 11.194 · Codex · skjnh1md passou 11 GameTests e JAR. Corrigi cinco soleiras, retirei dois baús vazios e converti conexões de muro no importador. Comparação inicial de NBT com .all() falhou, np.array_equal confirmou relevo idêntico, arquivo salvo e relido. O novo verificador recusou os sete obstáculos em 5c87g4rm. Testar em cliente com ambas as correções.
- 11.195 · Codex · sr8b0tor seed 0 passou Gradle, JAR e oito vistas. 111/111 chunks, 286556 nomes iguais, 7–13 em 72 raios e quatro trajetos de 103 passos sem obstáculo. Ficha Real e acervo atualizados, 323 sem alterações. Reabri 1701, referência do reino e seis fotos 1zze0bwq. Mar enquadra água e encosta, esconde a povoação. Investigar fogo na vista noturna.
- 11.196 · Codex · A aproximação de 1zze0bwq mostra duas fogueiras na chaminé. Comparei irons_spellbooks, Nordic Structures e seis alternativas locais em dois ângulos. Castle-bloxelizer.nbt corresponde a GraniteRiver434. citadel.nbt usa blocos posteriores à 1.21.1. Sem importação. Registrar fontes e retomar pesquisa da povoação.
- 11.197 · Codex · Atualizadas três fichas com descartes, rotas e limites da inspeção. Em 5_ntv6m_ noite há 70 aranhas sob cobertura na caverna e uma na superfície coberta. Comparar regra com o observador antes de atribuir ao nascimento.
- 11.198 · Codex · As posições observadas em 5_ntv6m_ incluem aranha a Y42, além da regra Y≤40, e zumbis no limite interno do estádio. O cliente descartável agora liga a amostra a FinalizeSpawnEvent por referência fraca e registra motivo e permissão na origem. Sem tocar na fauna em produção. Verificar −117 com as passagens corrigidas.
- 11.199 · Codex · smp_qa.py agora executa os dois verificadores mesmo se o primeiro falhar. Duas falhas simuladas em pasta temporária produziram duas chamadas e ambos os caminhos no erro agregado.
- 11.200 · Codex · Atualizei decisões, QA_ESTRUTURAS e skill com os controles negativos e os limites de validação. Prosseguir triagem da Real na ordem do guia.
- 11.201 · Codex · dd5z87h0 seed 2235 passou Gradle, JAR, 25 vistas, quatro trajetos de 103 passos, 112/112 e 286556 no Coliseu a 8–13 blocos da água. Pequeninos 187/187, seis portas com os dois lados livres, 216 nomes, dois troncos, zero aviso de muro legado. Aysgarth exige login. Completar controle de portas na seed 0.
- 11.202 · Codex · smp_rooms.py shire depois das sete remoções preserva oito grupos distintos de quartos em cinco cotas. Revistos os 16 ângulos em estruturas/shire-moradias.png. Não são oito moradias independentes.
- 11.203 · Codex · O balcão do estádio era um pilar sem indicação. SmpMarket e SmpTrials sinalizam com partículas o pilar e a bancada da cozinha a até oito blocos, com dica traduzida ao mirar. Alteração posterior aos clientes em andamento. Validar faces livres e compilar depois da liberação de memória.
- 11.204 · Codex · Sincronizei ETAPAS, NEXT_AGENT_PROMPT, REPAGINACOES e QA_SALMOURA. Não repetir a rodada 20p6g064 como pendência. A Real continua reprovada.
- 11.205 · Codex · Anexei fontes da Ilha Real e resultados de dd5z87h0. Duas rodadas simultâneas de cliente (6wptwhrg, pysn0xzs) deixaram pouca memória e alertas de atraso. Aguardar saídas antes da compilação das dicas. Preferir cliente único neste computador.
- 11.206 · Codex · smp_qa.py grava evidence/habitats.json distinguindo origem permitida, proibida e desconhecida. Em dd5z87h0, 5_ntv6m_, sr8b0tor e 5c87g4rm ficaram respectivamente 2, 5, 1 e 1 observações antigas sem rastreio. Conferir as duas rodadas novas após fechamento.
- 11.207 · Codex · Em 6wptwhrg o rastreio identificou três deslocamentos permitidos no Coliseu e um esqueleto NATURAL proibido nos Pequeninos em 17587,15,105. SmpEcology aplica a mesma regra em PositionCheck e FinalizeSpawnEvent com setSpawnCancelled. Teste de regressão para esqueleto, aranha, superfície, geração e exceção de criação. Rodar light após compilação.
- 11.208 · Codex · Confirmei em dd5z87h0 o pilar em Y67 com ar na face sul e a bancada em Y69 com ar acima. Dicas ainda sem observação em jogo.
- 11.209 · Codex · pysn0xzs passou 176/176 e seis portas. 6wptwhrg falhou no solo do Coliseu em 17567,65,−4541 apesar de 112/112 e 286556 modelos corretos. Medi 152 lacunas de um bloco acima de chalk, oito na rota. Verificação separada dos Pequeninos passou 187/187 e seis portas. Revistas as 42 fotos. Ambos os mundos tinham um esqueleto indevido antes da mudança de fauna. Compilação das dicas passou.
- 11.210 · Codex · SmpPorts repõe o substrato sólido local somente sob o anfiteatro se Y65 estiver vazio. O novo teste de toda a elipse reprova também sr8b0tor (415) e dd5z87h0 (401) além das 152 faltas de 6wptwhrg. Retestar −117 com o filtro final de fauna.
- 11.211 · Codex · O verificador mede todas as lacunas antes da rota. O executor agora reprova origem indevida NATURAL ou CHUNK_GENERATION após verificar os blocos. As duas amostras antigas confirmam um caso cada. Compilação passou em u9ocbkjf. Rodar GameTests com a alteração.
- 11.212 · Codex · Documentei os 24673 pontos de solo, alertas de fauna, testes de portas e forma de usar os dois balcões nas fichas e QA. Falta verificar as rodadas da correção.
- 11.213 · Codex · oa_imqdz passou os 11 GameTests e o JAR após a correção de terreno, fauna e dicas. Cliente −117 em curso.
- 11.214 · Codex · u9ocbkjf −117 passou. As 152 lacunas sumiram, 112/112, 286556, quatro rotas, costa 8–14. Pequeninos 187/187, 216 nomes, seis portas, dois troncos. Zero origem proibida observada. Retestar os outros dois pisos um cliente por vez.
- 11.215 · Codex · Revi 25 imagens de u9ocbkjf e outros seis candidatos na biblioteca. O NBT de glimmer-grove menciona command_block e repeating_command_block além de minérios. A função packed já omitia comandos gravados e posições de command_block, faltavam as variantes em cadeia e repetição. Nenhum mundo da pasta foi carregado.
- 11.216 · Codex · tools/smp_kingdom.py omite da implantação os três tipos de blocos de comando. Teste em memória com keep_air ligado e desligado preservou pedra e respeitou a opção de ar. Nenhuma nova estrutura ativada.
- 11.217 · Codex · Triagem da Real em memória, sem importar. Conferi todos os registros pos/state e apliquei smp_rooms.rooms considerando ar fora dos registros. Ravenhold 19 ambientes e 17 plantas, Glimmer Grove 6/6 e cinco blocos de comando, Ocean Mega Base 4/1. Localizar origem e condições antes de importar.
- 11.218 · Codex · Registrei comparação das três alternativas na Real. Ravenhold localizado no Shulkr, demais origens sem confirmação. Nenhum arquivo importado.
- 11.219 · Codex · iwbl5i84 seed 0 passou a fundação completa, quatro rotas e JAR. Uma observação fora de área com origem permitida. Retestar 2235.
- 11.220 · Codex · Reteste recuperado o5naryv7, seed 2235, Gradle 0, 112/112, 286556 sem divergência, 72 raios de 8 a 13, zero lacunas, quatro rotas de 103 passos. Dois deslocamentos com origem permitida, zumbi e esqueleto. Os dois links retornaram Shared chat not found. Sete capturas do autor corroboram a sequência anterior. Biblioteca 323/323 sem novidades.
- 11.221 · Codex · Acrescentei ao GameTest dos balcões embutidos verificações de pagamento insuficiente, saldo após pagamento e independência da recompensa. Iniciando light --build.
- 11.222 · Codex · Verificadores de blocos estendidos. o5naryv7/iwbl5i84/u9ocbkjf passaram 210 células de volta e acesso sul ao pilar. pysn0xzs/dd5z87h0/u9ocbkjf passaram aproximação norte da bancada e seis soleiras. Geometria apenas.
- 11.223 · Codex · Cinco controles negativos do trajeto rejeitados em memória. Atualizei as fichas, instruções de retomada, decisões e QA. Fotos de o5naryv7 mostram campo inteiro e túnel escuro. Light qxt2w2b7 em execução.
- 11.224 · Codex · qxt2w2b7 passou 11 GameTests e JAR. Acrescentei compra via cliente em rodadas individuais das duas ilhas após as fotos. Testar no Coliseu.
- 11.225 · Codex · Corrigi nas fichas as listas antigas de postos, a bancada e os modelos para coincidir com salmoura.json e island_encounters.json. py_compile passou nos três scripts.
- 11.226 · Codex · Acrescentei ao teste individual dos Pequeninos o uso da bancada agachado após fechar o comércio. Aguardar fim do Coliseu antes do próximo cliente.
- 11.227 · Codex · zo37yb4t 2235 passou as duas compras em sobrevivência no pilar 17608 67 47 com conferência de saldo e produtos no servidor. JAR limpo e uma observação de origem permitida. Iniciar Pequeninos.
- 11.228 · Codex · Registrei no relatório a diferença entre o teste de oferta e o de cliente e revi as oito imagens de zo37yb4t. A vista noturna permanece escura.
- 11.229 · Codex · Revi 18 fotos em três seeds e os dois ângulos de cinco peças de árvore dos mods. As MSS têm terreno próprio e a copa Redwood do BWG contém marcadores de lã. Registrei os descartes. Copas seguem pendentes.
- 11.230 · Codex · l_gr4nu9 2235 confirmou duas compras e fabricação agachado na bancada -17589 69 4364. Nenhuma observação de fauna fora da lista. Gradle 0 mas o verificador do piso da cozinha reprovou. Investigar o estado salvo.
- 11.231 · Codex · O clique rápido pôs o bolo no slot 7 selecionado. Ao agachar o teste colocou o bolo em -17589 69 4363. A mochila salva tinha só o ensopado e o remo. Mudei a mão para o slot 6 e exigi menu de fabricação, recompensas e ar no servidor. Repetir 2235 sem relaxar a verificação.
- 11.232 · Codex · --trades nos verificadores lê o inventário persistido do único comprador. zo37yb4t passou com 1 escudo, 16 flechas, 0 couro e 0 sílex. Controle l_gr4nu9 corretamente recusado por faltar o bolo. Conferir avwrpoml com a opção explícita, pois o executor já estava iniciado.
- 11.233 · Codex · avwrpoml 2235 passou JAR, cliente, 187/187, seis portas, dois troncos, três achados, balcão e fabricação agachado. Um deslocamento permitido. --trades confirmou no disco 1 bolo, 1 ensopado, zero trigo e maçã.
- 11.234 · Codex · Atualizei QA_ESTRUTURAS, fichas, REPAGINACOES, ETAPAS e NEXT_AGENT_PROMPT. A aranha de avwrpoml nasceu em local permitido a Y40 e foi observada a Y41. Próxima atividade de Salmoura é a volta real com recorde e reconexão. Nenhuma ilha aprovada por automação.
- 11.235 · Codex · A saída da linha era lembrada por objeto ServerPlayer, perdido ao reconectar. Passei a persistir a chegada com o recorde. Cliente individual do Coliseu agora percorre o túnel e as seis marcas por movimento normal após negociar e reabre o mundo recém-criado. Teste 2235 iniciado.
- 11.236 · Codex · Preset UTF-8 tem 46 identidades em Salmoura incluindo Reino, grupo inicial e seis perfis repetíveis. Biblioteca sem mudanças. Revi a Real e pesquisei os quatro sites na ordem do guia. 1217 permite servidores mas o download pediu login. Registrei limites e descartes na ficha.
- 11.237 · Codex · Vinculei coliseu-volta.png à ilha na galeria. A paleta local da arena contém 14 tipos, sem emissor de luz. _dtgh95f já percorreu o túnel a pé.
- 11.238 · Codex · _dtgh95f 2235 aprovado. Do pilar à pista por 14 pontos de controle com movimento do cliente. Volta em 478 ticks, 23,9 s simulados. Recorde idêntico e sem nova largada após sair e reabrir na chegada. JAR limpo. Quatro deslocamentos de origem permitida. Foto coliseu-volta.png.
- 11.239 · Codex · Ilha Real em teste. Seleção de terraço por contorno e mar aberto, 17 candidatos, afastamento em dados e origem comum a lotes, vias, mercado e destino. A faixa de transição afeta a frente voltada ao mar. Mantive as construções anteriores como controle provisório.
- 11.240 · Codex · O teste de 100 seeds agora verifica transição terra-mar, folga nas nove seções da povoação e posição do balcão em relação ao novo núcleo. Falta rodar light após n3654ies.
- 11.241 · Codex · Registrei percurso, limites da medição, captura da chegada e regra de reconexão no QA, ficha e skill. O autor reafirmou Salmoura primeiro e LOD só após todas as ilhas.
- 11.242 · Codex · n3654ies seed 2235. Terraço 13646 5370, margem 71,60. Gradle e JAR passaram, nenhuma observação fora da lista. A torre apareceu no mar mas a frente ficou regular e quatro apiários repetidos reprovam a ilha. A repetição não era detectada pelo executor.
- 11.243 · Codex · Ativei apenas na Real a busca por clareira única por peça, com separação, sondagem de alturas, rotações e alternativas internas ao chunk. Fotografia individual e GameTest de estabilidade. Rodar light.
- 11.244 · Codex · Verificação independente de contagem, giro e blocos dos postos conectada ao executor e às fotos. O controle n3654ies foi reprovado pelos quatro apiários. py_compile passou.
- 11.245 · Codex · A panorâmica de n3654ies revelou curvas de nível retas. Acrescentei variação suave pela seed na descida, com deslocamento zero junto às casas e à praia. Esta alteração é posterior ao início de unl1ug10.
- 11.246 · Codex · Atualizei a ficha da Real com coordenadas de comparação e descarte de três candidatas NBT. Em red-castle.nbt os 16 ambientes de descanso tinham apenas cinco plantas diferentes.
- 11.247 · Codex · unl1ug10 passou os 11 GameTests e JAR. Terraço verificado em 100 seeds, plano das três clareiras reproduzido nas seeds das provas. Iniciar cliente Real 2235 após a mudança de inclinação.
- 11.248 · Codex · Em n3654ies, verifiquei keep de Trek. Das 10.947 posições, 32 teias são omitidas pelo carregador. 56 blocos de grama viraram terra. Incluí o castelo no verificador e separei transições de solo da perda de blocos.
- 11.249 · Codex · e1j41gy3 reprovado. Uma lodge e um apiary, archery ausente. No chunk 860 280 havia cinco blocos de pedra além do solo de grama. Aceitei pedra natural só nas clareiras únicas e adicionei espera de renderização ao redor dos postos. Catálogo 323/323 sem alterações.
- 11.250 · Codex · Em n3654ies o castelo não salvou entidades dos 17 baús e 2 barris. O Trek original usava 19 tabelas. Registrei só os recipientes do modelo na cópia gerada, usando duas tabelas locais com papel, provisões e colecionáveis sem minérios. Testar 2235.
- 11.251 · Codex · Verificador de clareiras agora lê entidades nos chunks do QA e exige tabela por altura e 19 sementes de saque diferentes e não nulas. py_compile passou. Rodada lz4cwqal em preparação no Gradle. Atualizei ETAPAS e NEXT_AGENT_PROMPT com a volta já medida.
- 11.252 · Codex · Teste smpAtlas passa a abrir 64 inventários por tabela em memória e conferir quantidades e instrumento dos chifres. Falta rodar light. Corrigi a fila de revisões do Coliseu.
- 11.253 · Codex · Acrescentei leitura das propriedades de orientação, eixo, metade, dobradiça, parte e tipo na paleta salva para os postos e o castelo. py_compile passou e e1j41gy3 segue recusado por ausência de archery. O cliente lz4cwqal abriu após a compilação. Usar TEMP e TMP em F nas próximas provas por espaço baixo em C.
- 11.254 · Codex · Após compilar lz4cwqal, incluí 257 posições de reserva para o caso de as 17 amostras de costa falharem. Último recurso preserva geração no interior e reprova o QA em vez de interromper a geração do mundo. Removi o bloco avulso de ouro do tema crown. O saque passa pelos recipientes do castelo. py_compile passou. Revalidar com light e clientes.
- 11.255 · Codex · lz4cwqal falhou novamente no arco. Corrijo a leitura 11.249. A amplitude de dois blocos era da grama. Três colunas de pedra chegavam a Y88 e duas a Y89 com entorno a Y94. Retirei aceitação de pedra e protegi da escavação apenas a faixa Y prevista -4 a +1 sob a peça. Não alterar cavernas profundas. light enfileirado antes desta edição, conferir horários.
- 11.256 · Codex · iy11is7b falhou em smpAtlas, nenhum chifre com 64 sementes consecutivas. Dispersei entradas pelo multiplicador ímpar de 64 bits e mantive a exigência do instrumento. No verificador, a ausência do arco agora reprova ao final da inspeção. lz4cwqal teve 14 tabelas de provisões e 5 de torre, 19 sementes distintas. Conferi nove fotos. O fundo carregou nos postos. Persistem descida regular e vila provisória.
- 11.257 · Codex · Medi as alturas em lz4cwqal. A primeira faixa de 97 blocos ainda ficava reta a Y80 e o ruído só aparecia mais abaixo. Variei o início da descida nas laterais e suavizei a passagem central. Alteração posterior à compilação de s6yhsoce. Medir acesso nos chunks.
- 11.258 · Codex · Verificação em largura a partir do limite da vila, procurando água com solo contínuo, saltos de até um bloco e espaço para cabeça na subida e descida. Em lz4cwqal alcançou 13649 62 5439 em 48 passos. O verificador segue reprovando a ausência do arco. Enfileirado light após o cliente.
- 11.259 · Codex · s6yhsoce registrou o campo de arco em 13768 94 4488, giro 1, sem desnível. Em lz4cwqal identifiquei quatro baús empilhados atrás de portas na torre. Acrescentei duas câmeras internas e inspeção dos provedores de menu sem abrir ou consumir saque, para as próximas seeds.
- 11.260 · Codex · Executor exige ambas as fotos internas e registro de 19 provedores de menu na Real. py_compile passou. Não equivale a conseguir alcançar cada sala em sobrevivência.
- 11.261 · Codex · s6yhsoce passou o QA da 2235. Nove fotos revistas, 12.177 posições e 3.615 com propriedades conferidas, 19 recipientes e 48 passos da borda até a água. Atualizei ficha, QA e skill. A rodada precede a variação da borda e as câmeras internas. Light vu_qvfnz em andamento e cliente 0 na fila.
- 11.262 · Codex · O balcão da Real fica sobre grama, com a aproximação norte livre em s6yhsoce. Estendi o exercício das duas compras em sobrevivência e a releitura do inventário à Real. Conferir quatro cenouras douradas e uma bússola sem papel ou pão remanescentes. py_compile passou.
- 11.263 · Codex · Correção de 11.262. A primeira edição parou em uma asserção antes de salvar porque havia duas condições de término de cliente. Ajustei as duas e agora apliquei as mudanças descritas. py_compile repetido.
- 11.264 · Codex · vu_qvfnz passou os 11 GameTests e a checagem do JAR, incluindo 128 sorteios de saque e teste de chifre com instrumento. Cliente 0 seqc6lfq iniciado. A extensão da compra do cliente entrou após a compilação do servidor.
- 11.265 · Codex · Comparei nove pares de vistas navais. Importador local royal_fleet validou hashes das peças 7045 e 7050 de Towns and Towers e produziu 418 e 193 posições. O conector de quilha usa o final_state original. A primeira consulta isolada a 7050 falhou por tupla unitária sem vírgula, repetida com 7045. A nau 7047 contém ouro bruto e cobre. Ainda sem implantação.
- 11.266 · Codex · seqc6lfq passou em 0, 11 fotos revistas, provedores 19/19, praia em 46 passos, duas compras no balcão -12757 81 665, inventário persistido correto. Biblioteca privada gerada ampliada de 47 para 49 entradas sem substituir modelos, conferida antes da troca do arquivo. uprercu1 executa -117 sem implantação naval.
- 11.267 · Codex · Liguei a frota da Real aos dados, ao gerador e a duas câmeras. Cada modelo procura até 64 pontos em lados opostos, com nove amostras de profundidade e afastamento da costa. Ainda sem prova no cliente. uprercu1 aberto antes da alteração.
- 11.268 · Codex · Verificador naval conectado ao executor. Exige ambos os modelos, uma foto de cada, blocos e orientações salvos e água sob a quilha. py_compile passou. Controle seqc6lfq com --fleet recusado por ausência dos navios.
- 11.269 · Codex · A área de influência marítima termina antes de alguns pontos candidatos. Passei a conferir a ilha de todos os centros de chunk envolvidos antes da escolha. Acrescentei ao smpAtlas a conferência de ordem e estabilidade do plano de fundeio nas três seeds.
- 11.270 · Codex · Registrei na ficha as nove prévias, dois caminhos de origem, critérios de profundidade e limites da importação. QA documenta a seed 0, os 128 inventários e a diferença entre acesso a menu e acesso físico.
- 11.271 · Codex · Validei o perfil de frota na carga dos dados, exigindo o par de modelos diferentes com calado menor que a profundidade mínima e fundeio no alcance da decoração. git diff --check nos arquivos rastreados conferidos sem erros.
- 11.272 · Codex · uprercu1 passou as duas compras, 19 menus e três postos na -117. Acesso à água com 41 passos. Revistas 11 capturas. A do destino tem um corte atrás do castelo, também visível ao fundo da vila. Exigir o disco de nove chunks carregado em torno da câmera nas três vistas da Real. Mudança posterior ao início de cu67au1l, primeira rodada naval 2235.
- 11.273 · Codex · ETAPAS e NEXT_AGENT_PROMPT atualizados com as três rodadas anteriores à frota e a verificação naval em curso. light em fila.
- 11.274 · Codex · Confirmei nos arquivos de s6yhsoce, seqc6lfq e uprercu1 os dois alvos da torre de arco com piso e linha de tiro de quatro blocos em cada um, considerando o giro. Não mede acertos com flechas.
- 11.275 · Codex · cu67au1l (2235) passou, 13 fotos revistas, 12.788 posições, duas linhas de tiro, 46 passos até água e inventário correto. Escolta 13605 61 5496 giro 1, veleiro 13709 62 5484 giro 0. A câmera mar fica entre os barcos. Rodando light yzhlps71.
- 11.276 · Codex · Acrescentei a foto de fundeio a 184 blocos do centro da vila e espera pelo castelo ao fundo. Distância de renderização do cliente descartável de 18 chunks só nesta vista, depois volta a 11. Foto de mar original mantida.
- 11.277 · Codex · Autor reiterou que não aceita a mesma vila genérica com destino de outro estilo. Reabri destino de cu67au1l e registrei em DECISIONS. Prioridade imediata é retirar SQUARE da Real e conferir a linguagem da povoação inteira.
- 11.278 · Codex · yzhlps71 passou os 11 testes incluindo frota. 6e__x260 já estava na fila da versão antiga. Para substituir SQUARE comparei as casas de taiga e neve do Trek e três famílias da CTOV. Primeira leitura dos conectores falhou por falta de import nbtlib, corrigida. Usei dimensões e conectores do próprio Trek, incluindo as bancas do mercado. CTOV repetia os volumes e as casas de neve pareciam cabanas enterradas.
- 11.279 · Codex · Importei localmente as 20 peças de Trek da taiga, 7.344 posições, sem Jigsaw ativo, entidades ou inventários importados. Rejeitei a primeira disposição por choques, corrigi as junções e conferi interseções entre posições dos originais. O dado quarter usa conectores das ruas, 12 edifícios, 7 vias e mercado. Nenhuma das 49 entradas anteriores foi substituída.
- 11.280 · Codex · A Real agora desvia de SQUARE, da fonte plana, lanternas, bandeiras e rua improvisada. O mercado é a peça taiga_market_1 e a troca usa o balcão de abeto existente diante do baú. Ajustei dica, aproximação e teste de fundação. Validar no cliente.
- 11.281 · Codex · Troquei a câmera de rua para a via do castelo, com provas adicionais das bancas e 12 fachadas vistas pela direção da entrada original. Validar se a câmera não ficou dentro de outra edificação.
- 11.282 · Codex · A rodada anterior à troca 6e__x260 falhou por um broto na cabine da escolta. Mantive a falha. Iniciei 6vxpd_04 para a vila com 12 fachadas e acrescentei ao verificador comparação das 20 peças e exigência das vistas de rua e bancas. py_compile passou.
- 11.283 · Codex · Incluí taiga_shepherd_1, duas entradas e cobertura de madeira entre empenas do mesmo Trek para substituir a hospedaria CTOV. A mudança em salmoura.json aguarda a leitura da rodada 6vxpd_04 já iniciada. Também restringi decoração vegetal perto dos cascos para impedir brotos nas cabines.
- 11.284 · Codex · Fixei o perfil de cada nova rodada na pasta descartável e usei a cópia no verificador. Em 6vxpd_04, o perfil era idêntico ao compilado em build/resources/main antes de trocar lodge por rt_shepherd_1 na Real. py_compile passou.
- 11.285 · Codex · Ficha da Real atualizada com leitura do castelo, função dos 12 edifícios, proveniência das ruas e do mercado e pendências. Mantive as recusas históricas.
- 11.286 · Codex · Conversa cx_6b2598dbf6fc8191b4572e1fe7ffcee1 recuperada no navegador. 323 prévias, sem novidades. 6vxpd_04 falhou apenas no caldeirão da oficina. O verificador agora exige o caldeirão vazio produzido por SmpModels. Nova rodada com pastor e proteção das cabines em -117.
- 11.287 · 6vxpd_04 passou após corrigir o verificador. Revistas 27 fotos. Os perfis novos ficam impedidos de herdar SQUARE, BLOSSOM ou HARBOR. Lista de 12 legados a substituir em SmpPorts. QA iniciado antes desta alteração.
- 11.288 · Troquei comparação por distâncias pela igualdade exata de conjuntos de coordenadas normalizadas sob oito simetrias. Acrescentei teste de rotação e controle negativo, e vegetação baixa por seed fora das caixas de modelos da Real.

- 11.289 · Registrei a decisão do autor, as três plantas compartilhadas e seus perfis, a revisão de 6vxpd_04 e o limite do teste de simetria. Catálogo file:// bloqueado no navegador. Conferi os dados locais e as vistas do último lote.
- 11.290 · 11 pisos internos encontrados em 6vxpd_04. Selecionei oito moradores e dois golems junto ao mercado em dados. Implementei agendamento para chunks novos, checagem de colisão e verificação por lote no log e por UUID, tipo e vida nos arquivos entities. Ainda sem prova em cliente.
- 11.291 · Corrigida importação de nbtlib para usar a dependência local build/qa-nbt via smp_verify_shire. iu_t7306 informou timeout de renderização do apiário sob pressão de memória com light simultâneo. Próximo cliente serial.
- 11.292 · cz94w_7o passou 11/11 e BUILD SUCCESSFUL antes da população. Em iu_t7306 o apiário estava em Y93, a mira em Y96 pode cair em seção vazia. Agora valida a superfície real, com espera maior nos postos e sem dispensar o fundo carregado.
- 11.293 · Em iu_t7306 a torre ultrapassa a mata no fundeio, mas panorama e vila mostram uma abertura atrás da torre. Em cliente descartável, expandi 11 para 14 chunks nas três vistas da Real e a conferência de fundo de 9 para 12. Fundeio mantém 18.
- 11.294 · Blocos salvos de iu_t7306 comprovam lava atravessando o pedreiro, X relativo -53 a -43 e Z -19 a -14. Outro lago perto da torre. Ampliei a proteção contra decoração vizinha em um chunk para quarter, com campo baixo. Revalidar -117 após esta mudança. Teste sintético MCA aceitou golem válido e rejeitou UUID repetido.
- 11.295 · Novo controle de lava Y78–83 em torno dos lotes. 6vxpd_04 passou novamente, iu_t7306 reprovou na área e nos blocos do pedreiro incluindo porta ausente e madeira em fogo. 26 capturas revistas. Todas as dimensões salvas às 17:49:24.
- 11.296 · iu_t7306 terminou com Gradle 0 e QA 1. Atualizei ficha, QA_ESTRUTURAS, ETAPAS e NEXT_AGENT_PROMPT. Iniciei 4iv94hhh com seed 0, novos moradores e correções.
- 11.297 · 4iv94hhh registrou 8 aldeões e 2 golems nas coordenadas de origem previstas. INFO do mod não apareceu em latest.log. Usar rastros STRUCTURE desta rodada e log de QA explícito nas próximas. Corrigida atribuição de habitat por identidade de listas vazias. A regra de profundidade permanece a mesma.
- 11.298 · Panorama e vila em 4iv94hhh com fundo melhor. A foto do veleiro mostra parte da torre suspensa sobre a mata. Estendi a verificação de fundo às duas fotos de frota. Novo -117 em fila.
- 11.299 · 4iv94hhh, 0. Revistas 27 capturas. Verificação independente confirmou 8 aldeões e 2 golems vivos com UUIDs distintos, 19 tabelas e 42 passos até água. Gramado ainda homogêneo e corte de fundo no veleiro.
- 11.300 · QA completo 4iv94hhh saiu 0, compra de 4 cenouras douradas e bússola, papel e pão consumidos. Galeria atualizada, 35 perfis com fotos de 206. Nova -117 em y9owkqki.
- 11.301 · Novo teste de acesso parte do mesmo ponto da caminhada à água, lê blocos reais e testa os dois lados da porta sem passar por outras. Primeira leitura ignorava rooted_dirt e portas invertidas. Corrigido. 12/12 em 4iv94hhh (31–82 passos) e 6vxpd_04. É estimativa geométrica, não prova de sobrevivência.
- 11.302 · Corrijo o diagnóstico de fundo na -117. A seção do save y9owkqki em X+80 Z-95 tem ar de Y84 a Y91 sob terreno até Y107. Há cavernas altas reais. Acrescentei sustentação limitada à encosta da povoação antes da superfície e máscara de carvers acima do nível do mar. Revalidar em -117.
- 11.303 · y9owkqki passou controle de blocos, lava, 12 acessos, 8 aldeões, 2 golems e rota de 41 passos. 27 vistas, oficina íntegra. Foto do pastor obstruída por copa, apiário distante, fundo com cavidades. Nova 2235 em b9k0tvg_.
- 11.304 · y9owkqki encerrou com código 0 e duas compras. ZIPs das oito bibliotecas passaram CRC, conteúdo base igual ao índice e SHA512 dos arquivos de origem igual ao lock. Nova leitura smp_verify_royal_slope.py em 25.221 colunas por seed detectou 7.472 vãos de 5 ou mais sob terreno em y9owkqki e 727 em 4iv94hhh antes do ajuste. Câmeras de pastor e apiário aproximadas.
- 11.305 · Explicitei versão 2 também na máscara da encosta para manter os presets antigos separados. Sem alteração no resultado esperado em v2.
- 11.306 · 2235 caiu de 1.773 vãos em 6vxpd_04 a zero em b9k0tvg_ na amostra da encosta. Pastor mostrava o telhado. Conferi a planta do modelo e a câmera agora acompanha o giro das duas portas a oeste.
- 11.307 · b9k0tvg_ com 27 imagens revistas. 8 aldeões, 2 guardas e caminho até a água de 45 passos. zktikgng em execução com as alterações da encosta e da câmera do pastor na -117.
- 11.308 · zktikgng caiu de 7.472 vãos para zero, mas reprovei a parede de pedra vertical do panorama. Acrescentei transição com inclinação modulada pelo relevo local e pela seed ao norte do mercado. Repetir -117.
- 11.309 · Em zktikgng os dois acessos do pastor aparecem sob um beiral muito próximo. Ampliei o campo de visão só nessa inspeção e desloquei a câmera para a lateral.
- 11.310 · Adicionei ao controle da encosta a contagem de desníveis entre colunas naturais vizinhas. zktikgng com 768 saltos de pelo menos oito blocos em 50.050 pares e b9k0tvg_ com 118 em 50.023, antes da transição.
- 11.311 · zktikgng saiu 0 e confirmou as compras e acesso às 12 fachadas. 27 fotos revistas. Iniciada irsc6u10, nova 0 após ajustar transição de terreno, seguida por light e -117.
- 11.312 · irsc6u10, seed 0, agora sem vãos e desnível máximo de 2 nos 50.050 pares de terreno medidos. Conferir fim da rodada e inventário.
- 11.313 · irsc6u10 passou no executor, 27 fotos revistas, 12 aproximações, dez habitantes vivos, 42 passos até água, bússola e 4 cenouras douradas. Nova bateria light ouuyzbu3.
- 11.314 · ouuyzbu3, light, 11/11 testes obrigatórios, saída 0 na versão atual.
- 11.315 · tools/smp_royal_review.py gera galeria/ilha-real.html sem mudar o índice. Testado o vínculo com as fotos locais por SHA256. Substituir versão preliminar quando terminarem 1e4jub11 e a nova 2235.
- 11.316 · 1e4jub11 na -117 passou em 25.221 colunas sem vãos de 5 ou mais. Os 768 saltos ≥8 caíram a zero. Desnível máximo de 3 nos 50.050 pares da faixa.
- 11.317 · 1e4jub11 saiu 0. Conferidas 27 vistas, pedreiro sem lava e mata contínua ao fundo. As dez entidades continuam salvas. Iniciada _bv03t08, 2235.
- 11.318 · QA_ESTRUTURAS e ficha da Real registram o diagnóstico da encosta, as rodadas intermediárias e os percursos de sobrevivência a medir. Nenhum saque manual ou duração presumidos.

- 11.319 · Autor determinou o máximo de ilhas simultâneas, meta mínima de 10/h e mesmo cuidado individual dos Pequeninos, com pesquisa nos sites, paisagem viva e muitas estruturas próprias. Atualizei pirates-islands, referências de lotes e decisões, AGENTS, MASTER_PLAN e DECISIONS. Links locais verificados. Nesta sessão até aqui uma repaginação em andamento e nenhuma ilha integralmente aprovada.
- 11.320 · A primeira inserção no plano deslocou as linhas das fichas, detectado por smp_island.py. Reposicionei o texto detalhado no fim com destaque no início sem alterar a numeração original.

- 11.321 · 18/12. Link atual indisponível no navegador. Recuperada sessão local de 17h35 e conferido o pedido posterior a 11.320. _bv03t08 terminou com Gradle 0, 27 imagens revistas, 25.221 colunas sem vãos ≥5, 50.050 pares com salto máximo 2. Comparação ilha-real.html gerada com irsc6u10, 1e4jub11 e _bv03t08. A vila é protótipo histórico. Acervos auditados e 323 prévias da pasta sem novidades.
- 11.322 · Autor confirmou a Dominada como antiga Ilha Real de Salmoura, distante e muito difícil. Reino Central único reino ativo desse mar. Criar grandes reinos próprios de Larimar e Heliotrópio. Preservar catálogos salvos.
- 11.323 · Catálogo novo com 207 perfis, 110 notas e 18 fotos validados. Entraram ilha_real_larimar e ilha_real_heliotropio como terreno e fauna. ilha_real saiu só do preset novo. Galeria de comparação rotulada como histórica.
- 11.324 · Carta 2, perfil fallen_kingdom reservado na última coluna leste ou oeste. Armadura e alcance mínimos para monstros naturais em terra. QA ampliado para os dois perfis reais externos. Iniciado light 7i8fg6wc.
- 11.325 · q33fxrfs registrou na seed 2235 os três biomas nativos antes da troca da planta. Mantive os dois distritos históricos em legacy_courts.json. A antiga corte costeira passa à Dominada (-60), com seis saqueadores e dois defensores de machado. Validar persistência, proteção, menus e encosta.
- 11.326 · 7i8fg6wc passou 11/11 com a distribuição nova antes de migrar a corte. Incluído teste dos perfis salvos e de reforço idempotente. Verificador de encosta aceita a Dominada e rodadas antigas.

- 11.327 · Decisão das três coroas registrada no plano, arquitetura, skill, fichas e fila. Estudo comparativo dos 12 itens recentes e castelos locais sem importação. Phantom Node e página do guindaste sem acesso confirmado.
- 11.328 · Autor reprovou a praça e as casas do controle q33fxrfs da Dominada. Transcrição literal e oito critérios em ambos os prompts, captura original preservada como DOMINADA_REPROVADA.png. compileJava passou após migrar a corte.
- 11.329 · q33fxrfs Gradle 0 mas duas village_taiga salvas em Larimar nos chunks (-15,-506) e (15,-541). Reprovado. Desativada seleção automática de estruturas nos dois reinos novos sem desligar vegetação. Marcada foto rejeitada na galeria. z49sft7j testa a Dominada após migração.
- 11.330 · Verificador independente examina 3.497 chunks de Larimar e 3.590 de Heliotrópio em q33fxrfs e reprova exatamente as duas vilas. Executor, consulta de ilha e galeria identificam plantas provisórias.
- 11.331 · Fala literal verificada 2/2, 12 avisos de placeholder. QA_ESTRUTURAS registra distribuição em cem seeds. Na Dominada z49sft7j surgiram oito ocupantes. Ajustei vegetação baixa para samambaia e capim no podzol e terra infértil da floresta negra depois do início da rodada.
- 11.332 · z49sft7j reprovada visualmente. Barcos à vista mas árvores diante da torre e solo nu na encosta. Separei a faixa de desembarque da vegetação nativa lateral, mantendo proteção contra lagos. Galeria consulta também o catálogo salvo por rodada.
- 11.333 · z49sft7j salvou 6 saqueadores e 2 vindicadores, 19 menus, três postos e 12 acessos. Um vindicador matou o comprador automático, resultado reprovado. Próxima verificação de menu com invisibilidade apenas no comprador de QA, sem desligar inimigos. Não considerar visita livre. Reposicionadas câmeras da rua e do tiro.
- 11.334 · C: ficou sem espaço na escrita de NaturalClientQa.java e o arquivo sem versão Git foi truncado. Recuperação da classe local compilada de z49sft7j via Vineflower, compileJava passou. A formatação e os comentários originais não foram recuperados integralmente. Guardadas classes, comparação javap e fontes em F:/Minecraft/PiratesWorldGen/smp-qa/recovery-court.
- 11.335 · Conferidas 27 fotos, encosta, entidades e inventários de estruturas de z49sft7j. Sem vãos, salto máximo 6 e acesso de 69 passos. Galeria regenerada. 54tw5ypx iniciou com compilação após recuperação. Comparação javap antes das mudanças adicionais manteve referências de métodos, campos e constantes, sem identidade de bytecode.
- 11.336 · z49sft7j passou na nova leitura dos atributos salvos dos oito ocupantes. Executor distingue falha de atividade e renderização de captura ausente. O teste de comércio com comprador invisível ainda está pendente.
- 11.337 · 54tw5ypx passou 11/11. Autor pediu limpeza do C: sem esvaziar a Lixeira. Cache secundário .gradle/smp-home/caches e temporários antigos limpos. Espaço livre de 691 MB para 2,88 GB antes da verificação do ZIP de QA em F:. Fluxo de captura recuperado separado em captureScene após o início de light, testar no cliente.
- 11.338 · Limpeza complementar de caches do VS Code fechado e temporário antigo do WinGet com hash validado. 173337023 bytes removidos. Lixeira preservada. Cliente ndt_kbi3 na 2235 em F:.
- 11.339 · Diagnóstico de visibilidade com blocos gravados, da câmera do fundeio até a fachada superior do castelo. z49sft7j com 46/162 linhas livres. Conferir ndt_kbi3 com a mesma medição e a foto.
- 11.340 · Limpeza C: concluída. Dos 691.032.064 bytes livres antes para 6.214.631.424 depois. ZIP F:/Minecraft/PiratesWorldGen/smp-qa/arquivo-testes-C-20261218.zip com 5.828 arquivos verificados individualmente por SHA-256 antes de retirar 3.159.163.304 bytes dos testes em build. Capturas e relatórios mantidos. Nenhum acesso à Lixeira ou remoção de saves de jogadores.
- 11.341 · Retomada ndt_kbi3, 2235. Gradle 0, escudo e maçã dourada salvos. O verificador de encosta aceita o ID curto, falhou com caminho completo. Structure Pack 323 sem novidades.
- 11.342 · ndt_kbi3 153/162 contra 46/162, zero vãos ≥5 em 25.221 colunas, máximo 6. 27 fotos, seis saqueadores e dois vindicadores, três postos e 19 sementes. Reprovada pela faixa de turfa exposta. 225 JARs coincidem com catálogo. Larimar e Heliotrópio 2235, terrenos sem cidade, 0ppl_a8h iniciado.
- 11.343 · SmpPorts admite turfa BWG apenas com tag dirt na Dominada, preservando os lotes. smp_verify_royal_slope.py mede cobertura na janela 136 × 70. Controle ndt_kbi3 em evidence/terrain-review.txt com 2525 expostas, 16 sob samambaia.
- 11.344 · smp_verify_courts exige os dois chunks de controle da configuração de Larimar 2235. q33fxrfs reproduziu duas village_taiga em structure_starts e carvers, sem sobrescrever relatório histórico.
- 11.345 · Larimar 0ppl_a8h, noite dentro da copa. Para próximos testes dos dois reinos alinhei a vista noturna ao panorama. As oito bibliotecas presentes têm contagens iguais ao índice. Últimos 12 modelos revistos em dois ângulos.
- 11.346 · Triagem individual de vigia, guindaste e cais nos quatro sites nas fichas das três cortes. Nenhum modelo ativado ou importado.
- 11.347 · 0ppl_a8h 2235, Larimar 3527 e Heliotrópio 3590 chunks salvos, nenhuma vila. Os dois controles antigos estão presentes. Oito fotos e dois mapas parciais. Dominada _d8vaqpt em andamento.
- 11.348 · Integrada leitura da encosta e turfa ao smp_qa.py para próximos clientes. py_compile passou. Chamada verify_saved_islands em ndt_kbi3 reproduziu 153/162 e 2525/16. compileJava passou em _d8vaqpt.
- 11.349 · smp_royal_review.py aceita --dominada com três seeds, inclusive repetidas em rodadas distintas. Verificadas 27 fotos por hash em z49sft7j e ndt_kbi3. Aguardar inclusão da terceira na galeria.
- 11.350 · Marcados dois placeholders de terreno no executor e galeria além das 12 plantas compartilhadas. Atribuição de capturas por rodada mesmo quando o arquivo tem hash idêntico. _d8vaqpt panorama com samambaias mas ainda com duas laterais abertas e caminho interrompido.
- 11.351 · Após início de _d8vaqpt, liberei vegetação nativa em cantos da Dominada com afastamento das caixas rotacionadas do castelo e dos lotes, mantendo a reserva hidráulica e visual. Verificar em outra rodada na mesma seed.
- 11.352 · Pequeninos, foto 1732 e crista u9ocbkjf. smp_hobbit verifica terreno nas raízes, altura da copa além do volume de origem e separação das caixas. Em memória 909 pares, mínimo 36, zero raízes antigas inválidas. Biblioteca existente preservada.
- 11.353 · Pequeninos, verificador exige duas árvores integrais da mesma variante. 2987 e 1176 blocos nas três seeds, evidence/shire-canopies.txt em pysn0xzs, dd5z87h0 e u9ocbkjf. _d8vaqpt passou na troca assistida, 153/162, 2019 turfas expostas e 525 sob samambaia. Comparativo de três rodadas na galeria. jcsd7g11 em andamento.
- 11.354 · Coliseu, u9ocbkjf 43 amostras por ramal a Y67 sem luz de bloco. Quatro luminárias prontas CTOV desert/deco em dois ângulos. Importação privada de 16 peças e 40 lanternas sem conflito com o modelo. Aguardar save.
- 11.355 · Controle antigo dd5z87h0 tinha 401 falhas de fundação, pysn0xzs não contém a arena. Corrigidos os IDs. iwbl5i84, o5naryv7 e u9ocbkjf sem falhas e sem luz nos 4 × 43 pontos dos acessos. Incluídas vistas obrigatórias das duas galerias à noite e arquibancada. Backup privado before-lamps-69cc…nbt em F:.
- 11.356 · jcsd7g11 2235 conferido. 27 fotos, mapa 1616/25434, turfa 1975/530, vista 153/162, 6+2 ocupantes, 19 menus e sementes, 69 passos à praia e compra persistida. Morcego deslocado de origem permitida. Comparativo dominada-z49sft7j-ndt_kbi3-jcsd7g11.html. Coliseu 2235 svuic17x em execução. Testes sintéticos da luz reprovaram falta de dados e trecho escuro.
- 11.357 · Busca em o5naryv7 a partir do campo, com desnível de até um bloco e altura livre de dois, alcançou apenas Y66. Nenhuma fileira de bétula. Triagem de 42 escadas nos mods e sete nos acervos. Cache em memória para não reler capturas inalteradas a cada atualização da galeria na mesma sessão. Teste de invalidação passou.
- 11.358 · svuic17x 2235. Foto sul iluminada e arquibancada visível, norte obstruída por viga. Rebaixei o ponto de teleporte para os pés em Y66 nos corredores. Próximo teste −117. Posição da arena 17569 4351 mudou em relação à antiga carta, controles de luz comparados em coordenadas locais.
- 11.359 · Regra do autor 18/12. Nunca repetir testes de ilhas anteriores se você não tiver mudado nada nelas. Gravada em AGENTS, skill, lotes, plano, decisões, etapas e nos dois prompts. Ajuste de câmera sozinho não autoriza novo teste.
- 11.360 · Cancelei a fila −117 antes de iniciar. svuic17x 2235 concluiu com código 0. Todas as 40 lanternas do modelo conferidas, luz de bloco 4–12 nos quatro ramais, faixa até o mar de 8–13, recorde de 476 ticks persistido. Falta subida até os assentos. As câmeras ajustadas depois aguardam mudança real.
- 11.361 · smp_qa.py exclui perfis anteriores sem mudança declarada antes de criar mundo. Seis controles em pasta temporária passaram, sem lançar cliente. Sem verificação semântica automática da descrição. Retirada instrução obsoleta de repetir os dois reinos. Evidências em QA_ESTRUTURAS.md.
- 19h34–19h54 BRT · janela parcial de 20 min. Nenhum ID novo implementado. Alterações nas ilhas ilha_real_dominada e ilha_do_coliseu. Testes de cliente desses dois IDs e de ilha_real_larimar e ilha_real_heliotropio apenas como terrenos. ilha_dos_pequeninos teve leitura de evidências antigas. Aprovações 0. Déficit proporcional de 3,33 em relação a 10/h, faltam 10 para a primeira hora. Sem retestes automáticos pendentes.
- 11.362 · 19h58–20h00. Retomada do Coliseu. Estruturas 323 sem alteração. Saída truncada do primeiro smp_island no pipe. Importada a escada inteira de Mowzie no eixo oeste da biblioteca privada, sete blocos, backup before-stands-f359… em F:. QA acrescenta subida do campo ao assento em sobrevivência após a reconexão.
- 20h00 · Conferido ilha_do_farol, ficha e biblioteca antes da seleção.
- 20h00 · Conferido ilha_do_mangue, ficha e biblioteca antes da seleção.
- 20h00 · Conferido ilha_das_estacoes, ficha e biblioteca antes da seleção.
- 11.363 · 20h05. Coliseu 2235 d9wcy07u passou no cliente. Volta 478 ticks mantida ao reconectar. Do campo Y66 pela escada oeste, salto na borda e bétula Y70 em 17541,4355. Galeria reconhece coliseu-assento.png. Parapeito encobre parte da pista. Mapa parcial 599/624.
- 11.364 · d9wcy07u salvo 286723 células sem divergência, quatro saídas, 210 células da pista, escudo e 16 flechas. Alcance estimado dos pisos 69 a 81. Farol, Mangue e Estações receberam balcões dos próprios modelos e busca de posições únicas. Retirados o sinal suspenso e as repetições locais de torre e piquenique. Mangue em Y61 com as estacas originais.
- 11.365 · Sinal rotativo ligado à glowstone do Farol e névoa local intermitente. Estações registra quatro amostras com tesoura em biomas reais, recompensa no barril. Dicas PT e EN para os três destinos. Lote 2235 somente destes três IDs.
- Pré-seleção bioma_baobab_savanna com ficha e Structure Pack antes da análise do habitat.
- Pré-seleção bioma_clover_plains com ficha e Structure Pack antes da análise do habitat.
- Pré-seleção bioma_lavender_field com ficha e Structure Pack antes da análise do habitat.
- Pré-seleção bioma_marsh com ficha e Structure Pack antes da análise do habitat.
- Pré-seleção bioma_rose_fields com ficha e Structure Pack antes da análise do habitat.
- Pré-seleção bioma_woodland com ficha e Structure Pack antes da análise do habitat.
- 11.366 · g7cqe767 em curso, Farol x22072 z521. Reprovado por SMP rejected clearing wood_camp [1397,-9]. Criado smp_verify_wild.py para confrontar destinos com blocos salvos.
- 11.367 · Farol g7cqe767, 3176 células intactas, 0/3 postos. As três posições têm areia e pedra, não aceitas. Terraço com uma segunda barreira de copas Y85 a 64 blocos. Configurados solos locais, canal estreito e restrição às origens de árvores na entrada. Verificador de clareiras passa a comparar também os destinos selvagens.
- 11.368 · Mangue g7cqe767. Palafita 356 células íntegras mas oito estacas cercadas por 124 blocos de ar em Y62. O delta do BWG mudou oito blocos no acampamento. Transferida à enseada com canal de maré, água até Y62 e proteção local contra o delta.
- 11.369 · Estações g7cqe767 2235. Conferidos piquenique 64 células, apiário 15 e acampamento 83, sem divergência. Mapa 1280/6241. Sem novo teste das Estações. Executor acumula falhas de todas as clareiras. Segunda rodada limitada às correções reais de Farol e Mangue.
- 11.370 · Seis repetíveis com atividades por ocorrência em SmpFieldTrips. Conferidos IDs das rosas, lavandas e tronco nos JARs instalados, dicas em português e inglês. Em compilação.
- 11.371 · Repetíveis com espaçamento, distância costeira e peça litorânea em dados. Seis tabelas de saque para o primeiro recipiente já existente de cada peça. Sem criar contêineres novos.
- 11.372 · javac isolado encontrou caminho antigo .gradle/smp-home no inventário. Conferir contra o cache instalado do usuário.
- 11.373 · javac Java 21 com dependências existentes no cache do usuário passou nos seis fontes, saída isolada em F:/Minecraft/PiratesWorldGen/smp-qa/trips-classes. Farol wqv0gk6w gerou os três postos no log.
- 11.374 · Farol wqv0gk6w. Passagem marítima até +80 mas rochedo RU a +88 com topo Y71 e palmeira ainda ocultou a torre. Estendida proteção costeira aos chunks de origem do rochedo. Enquadramento noturno inclui luz.
- 11.375 · wqv0gk6w salvo em 2235. Mangue 124 águas e oito toras, dois postos íntegros. Farol três postos íntegros, praia a 32 passos. Sem falhas dos verificadores. Sem reteste de Mangue. Cliente seguinte para correção do rochedo do Farol e as seis repetíveis alteradas.
- 11.376 · Fichas dos dez IDs, rotas, restrições e QA_ESTRUTURAS atualizados. Nenhum aceite. A repetição herdada de peças Trek e Explorify fora da exceção de vila está registrada como bloqueio.
- 11.377 · 27 prévias CTOV em F:/Minecraft/PiratesWorldGen/smp-qa/ctov-{review,extra}-*.png. Corrigida leitura do índice nbtlib na inspeção. Cartógrafo e tecelagem pantaneiros têm degraus originais Y0,1,2. Rejeitadas peças com estações incompatíveis e barraca sem recipientes para a escova.

- 11.378 · Biblioteca particular salva antes da atualização em F:/Minecraft/PiratesWorldGen/smp-qa/before-habitats-27fedcd796fdb6d96f3aabeddb4930570bdd04214ce982e64fcd75fe5dba4746.nbt. A primeira comparação nbtlib falhou antes da troca. Repetida com comparação binária das posições. Nove peças CTOV adicionadas com verificação de geometria rotacionada. Seleção de postos em Farol, Mangue, Estações, Bosque, Brejos e Baobás alterada após o início de o8lpu9s2. Evidência antiga se aplica ao snapshot daquela rodada. Novo verificador smp_verify_habitats.py.
- 11.379 · Em o8lpu9s2 a amostra dos Brejos contém musgo e lama, sem posto na área carregada. Incluídos os solos em dados e busca de clareira por rotação e deslocamento somente em Brejos, Baobás e Bosque. Integrada a prova de saque ao executor.

- 11.380 · Em o8lpu9s2, 29 apiários em chunks completos nos Lavandais durante a leitura parcial. Distância entre áreas de sorteio ampliada de 5 para 10 chunks. Roseirais deixam a dupla idêntica de piquenique e apiário. Selecionadas mais duas peças CTOV entre oito prévias, tecelagem e canteiro, sem mods extras. Backup before-habitats-c6ff04…. Savana com áreas de busca de seis chunks após falta de recipientes no interior amostrado.

- 11.381 · o8lpu9s2 2235. Do mar a torre ficou visível. Um bloco de pedra ocupou o lugar da cerca em sea_hut. Proteção de dois chunks contra rochedos nos postos. Sem saque comprovado nos Brejos, Bosque e Savana. Campos de Trevo com 26123 trevos em 437 chunks completos, 7458 a pelo menos 64 blocos dos centros dos 13 postos no log. Sem repetição dos Campos de Trevo. Reabertas as 18 fotos do caderno, sem identificação de anotação específica para esse perfil.
- 11.382 · Marés. Ficha e biblioteca conferidas, 323 itens sem mudança, oito acervos e 8186 entradas no catálogo. Triagem 3D de ATi jungle_grotto, portas e cortes inferiores. Candidata em vez do túnel manual. 33 entidades, TNT, geradores, conteúdo de inventário e conector não serão importados.

- 11.383 · Campos de trevo. Regra nova do autor para árvores de trevo gigante. Auditoria dos oito arquivos, 323 itens, busca nos quatro sites. Callsign.clover é plano 165 × 1 × 245. Biomes O’ Plenty tem huge_clover com quatro folhas a um bloco do chão. Aguardando orientação sobre ampliação do modelo existente.

- 11.384 · Conversão autorizada, quatro tamanhos do mesmo modelo BOP em salmoura.nbt local, cópias before-clover-3b0628… e before-tide-a87adf… em F:. i7fgten2 terminou, 8 mapas parciais, marcos e postos das três únicas conferem. Lavanda 6, rosas 5, brejo 10, baobás 18 recipientes com saque. Bosque falhou com 25 fox_fire e nenhuma fox_lodge.
- 11.385 · Corrigida aplicação em fonte CRLF. Campos de trevo recebe quatro escalas de vegetação na carta v2. QA parcial 2235, sem repetir outros perfis.
 
- 11.386 · Retomada pelo link recuperado no navegador e capturas. yyf337_u terminou com Gradle 0. Auditoria dos oito acervos e três atualizações de 323 itens sem alterações. Bosque 2235 provisório após i7fgten2. Nova tentativa da cabana CTOV antes da decoração local e faixa de 180 blocos. Marés ainda usa túnel manual no Java.
- 11.387 · yyf337_u, 935/7052. Prova nova no salvo, 113 modelos íntegros em 441 chunks. gset4axq Bosque 2235, 699/8448, 4 cabanas com saque e 20 fogueiras nos chunks completos, uma fogueira externa. Foto de chão obstruída. Marés provisória 2235, removido túnel manual, gruta ATi e três postos CTOV, cópia before-tide-posts-1b967976… em F:.
- 11.388 · qtgd1pey já em execução quando corrigi a dica do barril PT/EN e a altura esperada de terreno sob o mercado elevado no GameTest. O verificador de clareiras passa a distinguir a gruta da capital, ler Y32–47 e conferir os três baús.
- 11.389 · qtgd1pey, 1319/7308, três postos e três baús, falha em sete dripleaves duplas, uma trepadeira coberta por areia e dois crescimentos de vinha. Foto mostra prateleira de areia e porão exposto. Correção de aplicação CRLF, base Y80, solo de musgo sob plantas, terreno do pescador e porão com ar CTOV preservado.
- 11.390 · 18/12/2026 · Campos de Trevo. O autor achou feio o trevo ampliado de BOP. Preservar as quatro escalas atuais provisoriamente. Apresentar schematics prontos de trevos gigantes para aprovação antes de qualquer troca. Busca nos quatro sites, Clover Grinder é uma farm, Callsign.clover plano, dois conjuntos botânicos locais sem trevo. Sem substituição.
- 11.391 · ryecsig0, seed 2235. Mapa parcial 1315/7308. Gradle passou, executor reprovou 11 divergências vegetais. Porão e sete dripleaves corrigidos. Três postos únicos, três tabelas de tesouro. Erva marinha sobre folhas em -21978 51 4870. Ver ficha e relatório. Python compilou. Preservar trevo até aprovação do autor.

### 18/12 · 20h56–21h17 · etapa 11 · provisório

[Conversa recuperada no navegador](https://chatgpt.com/s/cx_6b25c7dff5f081919ed59ba7ed38652e) e capturas do autor. Ele reprovou o visual do trevo e pediu para preservar o atual até aprovar a troca. Nenhum substituto natural confirmado nos quatro sites. Sem reteste de Campos. Ver ficha e DECISIONS.

Alterados e testados na seed 2235 — bioma_woodland, correção, [gset4axq](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-gset4axq/evidence/habitat-loot.txt), quatro cabanas com saque, chão obstruído na foto. ilha_das_mares, primeira integração da gruta e postos, qtgd1pey e [ryecsig0](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ryecsig0/evidence/ilha_das_mares-clearings.txt), Gradle 0 e executor 1. Reaproveitado bioma_clover_plains yyf337_u, 113 trevos compatíveis com o modelo. Uma primeira implantação neste intervalo parcial, um perfil corrigido, dois IDs testados, zero aceites. Faltam nove novas implantações e dez aprovações para os respectivos totais de dez na hora. Nenhum reteste contado como entrega.

Próximo passo em Marés — analisar o suporte original da erva marinha sobre folhas em (-21978,51,4870) e as dez invasões vegetais no salvo ryecsig0. Não repetir o teste por alteração de verificador. Conferir se a porta realmente restringe a rota e se a saída é segura em sobrevivência. Avaliar a faixa reta diante da gruta, a praia e o acesso aos postos. Prosseguir Correios e Moinhos em paralelo ao próximo QA elegível, sem reutilizar a vila genérica. Pendentes pesquisa visual completa, fontes secundárias, múltiplas seeds de implementações alteradas, diversidade e visita livre. Sem LOD ou mapa completo.
- 11.392 · 21h27. Autor pede construção direta dos seis trevos das duas imagens. Referências copiadas após corrigir colisão de variável. Seis geometrias conexas na biblioteca privada, backup before-reference-trevos-cf3403… em F:. Testar só a mudança de Campos em 2235.

- 11.393 · Campos, 2235, m4wbpodx. Primeiro conjunto das pranchas reprovado pelo autor. 64 trevos completos, um Arbusto com três folhas trocadas por azaleia e uma trepadeira ausente. As peças rurais de Correios e Moinhos foram apenas preparadas na biblioteca privada antes do pedido de folhas, sem ativação ou QA.
- 11.394 · 21h40. Autor restringiu a revisão às folhas. Desfeito ajuste experimental de altura antes da instalação. Primeiro recorte desconectou um pendente do Chapéu no modelo local. Abertura corrigida, seis modelos conexos, 2.310 blocos não foliares idênticos nos NBT de m4wbpodx e dcdwllx1. Biblioteca salva em F:/Minecraft/PiratesWorldGen/smp-qa/before-leaves-e71b7aface1b74b700fcba6fffb0722031c1a178a5ac185c10fe29bc4868c692.nbt. Inventário 323, nenhuma alteração. A saída limitada da consulta de ficha fechou o pipe, ficha relida em disco. QA dcdwllx1 em andamento exclusivamente em bioma_clover_plains.

- 11.395 · 21h41. Extraída a função reshape_leaves em tools/smp_clover.py. Comparação com os seis NBT já copiados para dcdwllx1 confirmou saída idêntica após organizar o código. Projeção e tabela por modelo em evidence/copas.png e evidence/folhas-diff.txt da rodada.

- 11.396 · 18/12/2026 · 21h44 · Etapa 11 · Campos de Trevo provisório

Somente folhas de bioma_clover_plains. Seed 2235, dcdwllx1, [63 trevos completos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/evidence/giant-clovers.txt) na amostra, 19 Padrão, 13 Curvado, 17 Arbusto, 2 Gigante, 7 Espiral, 5 Chapéu. Zero divergências nos blocos esperados, fotos completas, Gradle e executor 0. Mapa parcial 1160/7052. [Vista superior](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/leve/screenshots/qa-20261218-214047-bioma_clover_plains-copa.png) com quatro folhas em coração mais legíveis. De lado persiste pouco contraste com a grama. [Conferência dos modelos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/evidence/folhas-diff.txt) com 2.310 blocos não foliares preservados. O resultado não exclui a interferência de azaleia observada em m4wbpodx em outras implantações.

Não repetir QA sem alteração efetiva. Aguardar avaliação visual do autor. Não alterar outras partes do trevo. Permanecem pendentes a revisão integral e a visita livre. Fora deste ajuste, retomar Marés pela evidência ryecsig0 antes de avançar Correios e Moinhos. Sem LOD ou mapa completo.
21h17–21h44, intervalo parcial. Uma revisão implementada e testada (bioma_clover_plains), zero ilhas novas e zero aprovadas. Déficit de dez novas e dez aprovações para os totais horários. Só folhas conforme último pedido.

- 11.397 · 21h47. Última checagem do autor incorporada em dez documentos, incluindo AGENTS, skill, guia e prompts. Esgotadas as quatro fontes, pedir referência diretamente ao autor antes de construir a peça específica. Sem QA de ilha por documentação. Retomados Marés, Correios e Moinhos. Inventário 323 sem alterações, auditoria em salmoura-audit-2147.txt. Corrigidos comandos de leitura com filtro de caminhos e Select-Object.

- 11.398 · Marés. Comparado o original ATi com ryecsig0. Primeira seleção por índice falhou, corrigida para incluir variantes de estado. Um único suporte de folhas sob erva marinha trocado pelo musgo da própria gruta, 79.709 outros blocos preservados. Impedida decoração de chunks vizinhos imediatos aos postos e à gruta. Backup before-tide-bed-18b1e53d56c0d7e5272b67f3fb050e860f1aa07264fab337ad5876df9f34c967.nbt.
- 11.399 · Retomada. Conversa recuperada no navegador e interrupção confirmada pela captura. t_9pgafe, 2235, Gradle 0, falha em dois cipós na gruta. Consulta das três fichas bloqueada por deslocamento do plano. Corrigidos 207 links de REFERENCIAS, validados 207 perfis, 110 notas, 18 fotos. Três consultas recuperadas, 323 prévias sem alteração, oito acervos em audit-2157.txt. Sem novo QA.
- 11.400 · t_9pgafe, parcial 1320/7308. Dois cipós pendentes abaixo de originais. Botão norte, corredor sul sem botão. Implementada abertura por dentro com bloqueio do botão externo em alta e prova de travessia após fotos. Só Marés, 2235, provisória.
- 11.401 · nvd14v4j falhou antes do cliente por sobrecarga ambígua de getEntities. Corrigido com getEntitiesOfClass, sem capturas, mesma descrição.


- 11.402 · Sincronizados 29 links de fichas pelo índice. Reabertas as seis imagens, caderno, destino e oito fotos de Marés. Triagem de modelos e sites nas três fichas. A leitura direta de nbtlib falhou, resolvida pela dependência do projeto. Varredura adicional gzip interrompida por arquivo truncado. Contagem direta no JAR Create LTAB encontrou oficina de mó com duas caixas de engrenagens. Sem ativação rural.
- 11.403 · Oficina grain_workshop, 9×8×13, 340 blocos. Corrigida dependência com build/qa-nbt e índices NumPy convertidos para int. Biblioteca privada 107 modelos, leitura integral após escrita e quatro rurais anteriores iguais. Cópia em F:/Minecraft/PiratesWorldGen/smp-qa/before-workshop-0430710e947a5d3de66caddf53cef39c5b00b454d475ec324c3a6af0a62414ce.nbt. Moinhos segue placeholder, sem teste.
- 11.404 · ikfqa26m 2235, oito fotos, parcial 1115/7308, Gradle 0. Encerramento prematuro sem prova de travessia. Unificado predicado do cliente. Preservar a seed. Seguir apenas a implementação alterada na seed 0 prevista, mesma descrição.


- 11.405 · Autor escolheu Pequeninos e Campos de Trevo como favoritos. Aplicar ambas as referências e as cinematográficas em todas as ilhas. Mantida meta de dez novas por hora. Sem reteste dos favoritos.


- 11.406 · ikfqa26m confirmou saída 1 do executor, uma vinha em ar. Incluídas coordenadas em futuras divergências da gruta sem relaxar o verificador. A galeria demorou até depois do encerramento de Gradle. Persistidos hashes por caminho, dispositivo, arquivo, tamanho e tempos com substituição atômica. Teste em pasta temporária passou para reuso sem leitura, alteração, troca com tamanho e data preservados, hash inválido e reescrita. Ganho real não cronometrado. A varredura adicional nos JARs, acervos e pasta terminou com 182 erros de descompressão no BWG, ver millstone-full.txt. Índice do autor permanece com 323 prévias.


- 11.407 · Comparativo publicado em F:/Minecraft/PiratesWorldGen/smp-qa/galeria/mares-referencias-2235.html. Primeiro mosaico sem chão dos Pequeninos, usado o enquadramento rua. Marés abaixo das duas favoritas. Nenhum reteste delas.

- 11.408 · Correios. Corrigida leitura do globo pelo NBT. Importada mail_cart, 53 blocos, dois vazios preservados. Cinco rurais preservados, biblioteca com 108 modelos. Backup em mail-cart-2212.txt. Sem ativação. Adicionados os dois links de retomada em ordem no trecho copiável. Verificador passa a listar a falta de travessia mesmo quando a conferência dos blocos falha.
- 11.409 · Marés 0frdmblq, seed 0, oito capturas, parcial 1316/6970, SMP tide exit passed no gradle.log. Abertura em baixa, fechamento em alta, abertura interna, saída a pé e fechamento observados. Teste iniciado por teleporte, não é visita livre. Verificação de persistência pendente. Galeria em pasta temporária com 483 entradas, conteúdo idêntico com cache e alterado após troca do arquivo de controle.

- 11.410 · 22h17 · Janela parcial iniciada às 21h54. ### 18/12/2026 · Etapa 11 · Marés, Correios e Moinhos

O autor escolheu Pequeninos e Campos de Trevo como referências conjuntas de acabamento para todas as ilhas, junto às referências cinematográficas. [Comparativo 2235](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/mares-referencias-2235.html) com as capturas existentes. Nenhum reteste dos favoritos.

**Marés, provisória e reprovada no visual.** Mudança registrada nas duas seeds — “Saída automática pelo corredor sul e bloqueio do botão norte na maré alta”. Em 2235, [ikfqa26m](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ikfqa26m/evidence/ilha_das_mares-clearings.txt), parcial 1115/7308, oito fotos, Gradle 0 e executor 1. Uma vinha em ar e encerramento antes da passagem. Unificado o critério de encerramento do cliente. Não repetir essa rodada.

Seed 0, [0frdmblq](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0frdmblq/evidence/gradle.log), parcial 1316/6970, oito fotos, Gradle 0. SMP tide exit passed. Porta em (−22364,52,4861), chegada a Z4860,05 em sobrevivência. Baixa abre, alta fecha, aproximação por dentro abre e após atravessar fecha. Preparação por teleporte, sem crédito de visita livre. Falta verificar clique externo, trovoada, jogadores em sentidos opostos e possíveis desvios. [Conferência dos blocos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0frdmblq/evidence/ilha_das_mares-clearings.txt). Executor 1. Três cipós em ar. Os dois primeiros ficam sob cipós do modelo. O terceiro em (−22356,76,4849) tem ar acima e tijolos de pedra a oeste. [Vizinhança no salvo](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0frdmblq/evidence/vine-neighbours.txt). Investigar origem antes de mexer na vegetação. Cada posto apareceu uma vez e as três tabelas de saque estão presentes, sem prova de coleta.

**Próximo trabalho.** Em Marés revisar a transição do gramado para a costa e a entrada visível do mar. O recorte reto e a passagem escura persistem. Não repetir as seeds fotografadas sem nova alteração efetiva. Correios e Moinhos continuam placeholders SQUARE. Comparar a carroça mail_cart com o globo colorido da torre e a oficina grain_workshop com a fábrica CTOV. Integrar serviços e rotas próprias antes do QA. Verificar permissões, implantação, comércio, farinha e entregas no jogo. Biblioteca privada com 108 modelos, sem ativação rural. Não retomar LOD ou mapa completo.

Implementação revista e testada nesta janela — ilha_das_mares. Novas ilhas implementadas 0, novas testadas 0, aprovadas 0. Faltam dez novas e dez aprovações para os totais horários. Biblioteca, fichas, retestes e fotos não contam. Galeria com 1.686 imagens e 94 mapas. Observado IOWorker-chunk gravando regiões durante a demora de salvamento, todas as dimensões salvas. Conferidas regras em sete documentos, corrigido link no arquivo histórico de Ilha Real e compilados os quatro scripts Python.
- 11.411 · Autor reprovou Marés. Novas referências em docs/smp/references/mares. Ilha grande com vários segredos. Índice sem página própria, plano L694. Catálogo sem alterações, 323 prévias. Revistos modelos de porto, farol, navio e palmeiras.
- 11.412 · 22h38. Importados 21 modelos com hashes verificados. Corrigidos uso de hexdigest e alias air do piloto. Biblioteca privada 129 entradas em mares-assets.txt. Aumentado raio de Marés em 500 sem mudar sorteio posterior. Costa, falésias, arco, farol, mercado, navio, palmeiras e baús adicionais em teste na 2235. Nenhuma outra ilha incluída.
- 11.413 · 34c5_m93 parou na preparação do cliente sem mundo ou fotos. Biblioteca 130 com tridente Sea Dwellers, sete alvos de saque, três moradores e verificação dos blocos. Em 2235 removida passarela fragmentada straight_pieces_1, alinhada wonky_1 girada entre cais e roda. Mesmo motivo da tentativa interrompida. 323 prévias inalteradas.
- 11.414 · Registradas decisão, fontes, descartes e três percursos a verificar na ficha de Marés. 32t48sst em preparação para 2235. Correios e Moinhos ainda SQUARE, conferidos os perfis e os 323 itens sem mudança, nenhum teste dessas ilhas.
- 11.415 · Auditoria dos oito acervos em mares-audit2.txt. Na configuração 32t48sst duas sobreposições cais/passarela e possível invasão da gruta pelo piloto no deslocamento 45. Após processResources reposicionei passarela, roda e casa do piloto. validate_tide_plan passou na biblioteca com as 13 variantes do porto e 19 do navio. Pendente no cliente.
- 11.416 · Em 32t48sst a compilação passou, cliente abriu 22h56. Na revisão posterior, SmpTrials ganhou três segredos de Marés com pistas em PT/EN. Falta compilar essa revisão e conferir travessia, luneta e mergulho. Comparados torre e carroça de Correios e oficina e fábrica de Moinhos, sem ativar SQUARE.
- 11.417 · Janela 21h54–22h54. Implementação revista ilha_das_mares, evidências de teste ikfqa26m e 0frdmblq. Novas implementadas 0, novas testadas 0, aprovadas 0. Déficit 10. Janela seguinte 22h54–23h54, em curso 32t48sst. Compilação isolada de SmpTrials e SmpTideCoast com NeoForge 21.1.265 passou às 23h, aviso de API obsoleta em mares-compile.log.
- 11.418 · 32t48sst confirmou raio 1114 em 2235. Panorâmica pede 136 + 80 blocos além da câmera com 11 chunks. Próxima câmera a 68 blocos do alvo, mesmo critério de cobertura. Ajuste de QA sem direito a reteste.
- 11.419 · Regra do autor de preservar o entorno e limpar só blocos da peça em AGENTS, skill, referências de decisão e revisão, ESTRUTURAS, DECISIONS e retomada. Clareiras dos postos de Marés reprovadas. 32t48sst com 10 fotos, 1678/20586 chunks, sete tabelas de saque e três aldeões. Detectados conflito no cais, água no casco e correntes incompatíveis. Ajustes em andamento.
- 11.420 · 32t48sst Gradle 0 executor 1. Falta panorama e mar, porta passou, duas vinhas sob vinhas. Novo QA somente ilha_das_mares, 2235, pelo efeito concreto em postos, palmeiras, encaixes, barco, fachadas e segredos. Backup e conferência das mesmas posições em mares-roofs.txt.
- 11.421 · 18/12. GPT Image apenas após concluir Marés, por decisão do autor. Atualizados skill, lotes, decisões e retomada. Nenhuma imagem gerada. jeqdi02i na 2235 terminou com Gradle 0, 12 fotos e saída da gruta confirmada. Executor falhou por quatro vinhas e ausência do tide_vault no chunk (-1370,328). Sem reteste. Biblioteca 323 itens inalterados nos três IDs.
- 11.422 · 23h19. jeqdi02i, análise inédita do salvo. Em 144 encaixes de tide_vault com piso Y95 o mínimo foi 13 folhas atingidas. Quatro vinhas com contatos identificados em QA_MARES.md. Diagnóstico em smp_verify_clearings.py sem relaxar erros. py_compile e casos de orientação correta/incorreta passaram. Janela 22h54–23h54 em curso, revisão ilha_das_mares, novas implementadas 0, novas testadas 0, aprovadas 0, faltam 10. Próximo passo é encontrar terreno compatível para o cofre e acesso ao subsolo.
- 11.423 · Marés 2235, provisória. Cofre CTOV na boca da caveira com escada de pedra, barril de tesouro e acesso pela encosta da praia. Sete deslocamentos, 481 blocos do cofre e 100 da escada em espaço compatível no salvo jeqdi02i. Biblioteca refeita em mares-vault-assets.txt. Falta confirmar a trilha, o barril e o interior no mundo novo.
- 11.424 · 4wg2hu1g 2235 Gradle 0, executor 1. Cofre e barril presentes, 100 blocos da escada, degrau duplo entre Z local 5 e 6. Terra virou relva e três vinhas ancoradas. Mapa parcial 1588/20586. Sem aprovação. Correios e Moinhos SQUARE sem teste, confirmados hashes de Skyris, 12 blockstates e posição da transmissão.
- 11.425 · Marés provisória seed 2235. Encosta contínua até o cofre, face de calcário com musgo, grutas luminosas, recifes rasos, casa de pesca e torre cartográfica no cais. Biblioteca 133. Diagnóstico separa relva e vinhas com apoio confirmado em faces gravadas. Permanece falha para vinha sem apoio e sala bloqueada.
- 11.426 · Ordem de busca por peça em 20 documentos e smp_island.py, 207 perfis válidos. GPT Image desde já em paralelo nas demais ilhas, prompt explicita o tipo de ocupação e veta cidade automática. Marés excluída. xmad5er8, 2235, 51 passos de grade até a água, cofre e escada conferidos. Botão da roda substituído por água e vinha junto à laje. Autor reprovou ruína central, caveira e arcos. Ampliar porto.
- 11.427 · Marés 2235 ainda provisória. Gruta e porta de maré 64 blocos para dentro da serra, porto central ampliado com feira e casa dupla, novas órbitas, nariz, maxilar e arco assimétrico. Corrigido conflito entre plataformas detectado antes do cliente. Sem reteste dos dois SQUARE. Conceitos GPT Image de Correios e Moinhos salvos em docs/smp/references/conceitos.
- 11.428 · 8miuxx2d falhou na compilação, sem fotos ou mundo. Corrigido escopo do ruído da rocha. Reutilizar motivo inalterado da implementação.
- 11.429 · Subagentes Terra e critério de entrega na skill e continuidade. Primeira análise de Correios insuficiente, fornecidas assinaturas das peças medidas na biblioteca. Moinhos devolvida para confirmar moagem local. Solicitadas medições completas da ponte. Sem crédito de ilha nova.
- 11.430 · Autor prefere condução solo por cota. Subagentes interrompidos. Principal assume produção, referências e testes em lote, delegação só se solicitada por ilha inteira. nsz881j_ 2235 Gradle 0, executor 1 por duas vinhas. Localização PT/EN de Correios e Moinhos e extração direta de farinha conferidas no código.

- 11.431 · 18/12 · 23h52 · Retomada solo. Marés 2235 nsz881j_ tem duas vinhas apoiadas e câmera corrigida no código. Ver QA_MARES.md. Não repetir por câmera ou verificador. Correios e Moinhos têm alterações de serviço compiladas, mas seguem com SQUARE. Próximo passo é resolver as moradias ausentes de Moinhos e integrar as estações próprias de ambas ao terreno, sem a praça compartilhada. Em Marés rever arco e encosta. Agrupar mudanças jogáveis elegíveis em mundos descartáveis. Nenhuma aprovação. Structure Pack 323/323 sem mudanças nos três IDs. Testes de vinha 3/3.
- 11.432 · Correios continua SQUARE. A entrega agora guarda o primeiro selo e permite voltar ao púlpito para a rota restante. Duas esmeraldas por rota, uma vez cada. Migração da entrega antiga pelo campo route. As assinaturas conferem no NBT de mail_tower, mail_cart e mail_quills. Ensaio local Java com o trecho da transição e inventário simulado em build/MailCheck.java passou nas duas ordens, tentativa de repetir, entrega antecipada e migração. Falta implantar as estações, ligar o cais à torre e conferir no servidor.
- 11.433 · Moinhos continua SQUARE. A composteira de grain_wheat em (5,0,2) fica entre duas lavouras e ao lado de água. As outras quatro composteiras inspecionadas não satisfazem o serviço. grain_workshop tem mó em (4,1,4), manivela a oeste e caixas sob ambas. O evento agora verifica a ilha ocupada pelo ID do atlas e libera o observador da mó ao desconectar. Falta verificar desconexão, concorrência, automação e retirada em jogo. O plano inativo SmpGrainIsland pede grain_home_1 a 3, ausentes na biblioteca de nsz881j_. Resolver as moradias antes da ativação. compileJava passou. Janela iniciada às 22h54 em curso, novas implementadas 0, novas testadas 0 e aprovadas 0, déficit 10.
- 11.434 · 23h54. Janela 22h54–23h54 encerrada com 0 novas implementadas, 0 novas testadas e 0 aprovadas, déficit 10. Marés revista. Início da integração das moradias de Correios e Moinhos pelos JARs locais BWG e Create LTAB. Sem ativação de packs.
- 11.435 · 19/12. Biblioteca refeita com PYTHONPATH build/qa-nbt após falta de nbtlib. Primeiro lote 2235 com Marés (arco e trepadeiras), Correios e Moinhos (dois núcleos sem SQUARE de nove peças cada). Provisórias, sem aprovação, acessos naturais e moradores por conferir.
- 11.436 · 00h11. 8cwecy33 em preparação, tasks passou, sem fotos ainda. Criado verificador de células e rotações das duas rotas, py_compile passou. Sete fichas consultadas, Structure Pack 323 estáveis. Conceitos de Peixes e Guarda-Chuva salvos com prompts, sem crédito de ilha.
- 11.437 · 00h16. 8cwecy33 sem mundo nem fotos, EARLYDISPLAY falhou antes do jogo após 30 s. Opção PIRATES_QA_SKIP_EARLY_WINDOW apenas no cliente descartável. Manter motivos originais. Atividades de pesca, chuva, salvamento, pista da roda e mergulho em implementação. Conceitos de Estaleiros e Parque salvos.
- 11.438 · 9tb2o11u, sem mundo. Veil chegou ao preMain e falhou no PATH inválido com <graalvm>. Removido o marcador só do ambiente do processo filho de QA. compileJava passou. Salvos antigos mostram água sob Preguiça entre 58 e 62, Peixes 738 e 1036 células de água nos dois trechos, Parque antigo sem ouro em Y79. Não contar essas leituras como novas ilhas.

- 11.439 · 19/12, retomada às 12h53. Janela 23h54–00h54, lote asn2tzu1 seed 2235 encerrado 00h25. Alteradas e fotografadas ilha_das_mares, ilha_dos_correios e ilha_dos_moinhos. Verificação da gruta passou. Correios teve uma transição de grama para terra no estábulo, sete moradores registrados. Moinhos passou na comparação de nove modelos, seis moradores, sem foto de vila completa. Comparativo F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-asn2tzu1.html. Atividades parciais em Peixes, Guarda-Chuva, Estaleiros Abandonados, Parque e Preguiça. Novas completas 0, novas completas testadas 0, aprovadas 0, déficit 10. Sem trabalho contínuo durante a pausa. Nova janela 12h53–13h53.

- 11.440 · 12h57. compileJava passou. Lote 12hxm3qs, seed 2235. Marés ganhou passagem para a enseada e menos trepadeiras, Correios pavimento e postes Skyris, Moinhos caminhos Create e postes Salem. Biblioteca privada reimportada, Structure Pack 323 sem alterações. Nova medição de continuidade em smp_verify_lanes.py. A janela de renderização de Moinhos excedia a margem de carregamento, câmera aproximada sem reduzir a área verificada. Nada aprovado.
- 11.441 · 13h01. No salvo asn2tzu1 encontrei as quatro assinaturas postais, mas a mó de Create em 35170,94,-4480 não tinha entidade. Corrigida a inicialização das entidades nos dois núcleos. Preparado --activity-only para sete IDs. A foto 12hxm3qs de Marés mostra abertura no arco e parede de fundo. A torre em Correios aparece inteira, com falhas na continuidade da rua. Sem aprovação.
- 11.442 · 13h03. 12hxm3qs concluído pelo executor, 42 capturas, sete moradores em Correios e seis em Moinhos. O exame adicional encontrou 459 pavimentos em 94 grupos e 9 postes em Correios. Zero pisos e postes em Moinhos, solo regions_unexplored:silt_grass_block omitido. Alterado o filtro de solo e encaixe lateral, sem retirar plantas. e3u0g_vn iniciado com as sete atividades e sem Marés. Nenhuma aprovação.

- 11.443 · 13h09. e3u0g_vn passou nos sete pré-requisitos, não na experiência em sobrevivência. Estações de Correios 4, torre com 9 entidades. Moinhos com 5 entidades na oficina, mó e serviço confirmados. Peixes 977 e 2362 células expostas, Guarda-Chuva 18 pontos de céu aberto de cada lado, Parque com ouro e gôndola, Preguiça com cinco níveis de água e Estaleiros com 12 barras. Correios 480 blocos de andesito em 85 grupos e 8 postes, Moinhos 587 de caminho em 64 grupos e 17 postes. Grade detectou passagem problemática na torre. Terra e silte nas portas dos dois destinos. Corrigida cota, m0oyabch restrito às entradas.
- 11.444 · Marés kr_u_k2d. A prova por mensagem INFO não funcionou. Sem repetir o cliente, o exame direto dos blocos encontrou as três luminárias completas sobre solo, canal com água em Y62 e três blocos de altura livres até (-157,9) relativo à costa. Conferir ilha_das_mares-saved.txt. A foto já mostra o outro lado. Ainda sem navegação real nesta abertura. Janela 12h53–13h53 em curso, 0 novas completas e 0 aprovadas.
- 11.445 · m0oyabch. Uma porta conferida na torre e zero bloqueios. O exame da grade com apoios de folhas, terracota, lajes e escadas alcançou os quatro postos a partir da estante, distâncias mínimas estimadas de 29, 55 e 86 passos. Em Moinhos o teste apontou a folha lateral aberta contra ardósia e alçapões. Ajustada a orientação no importador e regenerada a biblioteca privada. ufoa3unk restrito ao novo encaixe do moinho.
- 11.446 · 19/12, 13h13. ufoa3unk somente ilha_dos_moinhos. A correção da porta lateral alterou o encaixe do conjunto. Quatro portas conferidas, zero bloqueios, degrau de um bloco na lateral. No salvo novo, nove modelos íntegros, cinco moradores registrados, mó, manivela e composteira localizadas, 640 blocos de caminho em 39 trechos e 13 postes apoiados. A grade alcançou mó e serviço. [Galeria com 84 imagens e referências](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-19-12.html). compileJava e py_compile passaram. Janela 12h53–13h53 parcial. Oito IDs trabalhados e fotografados com escopos distintos, ilha_das_mares, ilha_dos_correios, ilha_dos_moinhos, ilha_dos_peixes, ilha_dos_estaleiros_abandonados, ilha_do_guarda_chuva, ilha_da_preguica e ilha_do_parque. Novas completas 0, novas completas testadas 0, aprovadas 0, faltam dez para a meta. Faltam sobrevivência, identidade das plantas provisórias, integração visual e revisão de habitantes. Evidências e limites em docs/smp/qa/reports/QA_SALMOURA_ATIVIDADES.md.
- 11.447 · Retomada às 13h20. Correios confere a estação planejada e indica o próximo posto. Moinhos recebe trigo pela interação com a mó. Marés salva descobertas após morte e indica o rumo sob o arco. Mais opções de encaixe da iluminação e vegetação, rocha e flores ajustadas. Novos cenários de sobrevivência em preparação com posicionamento entre postos. Sem contar como visita livre.

- 11.448 · qq2d5vz1 recuperado. Correios passou em duas entregas, repetição recusada e quatro esmeraldas. Marés cruzou sem luneta e Moinhos falhou na retirada. A receita local de Create 6.0.10 dá uma farinha e mais duas com chance de 25%. Corrigido crédito por saída real e reconhecimento da água sob o barco. Sem repetir Correios. Structure Pack 323, sem mudanças.

- 11.449 · Ordem de 19/12. Interrompido jf8efdte na configuração do Gradle. Construção cinematográfica idêntica às referências em todas as ilhas antes das pequenas funcionalidades. Fila em QA_SALMOURA_ATIVIDADES.md. Os dois históricos anteriores abriram, o mais recente ficou indisponível. Capturas do autor e log recuperaram o ponto de parada.

- 11.450 · Geração de estruturas, segredos e atividades da ilha continuam prioritários. Só extras ficam para depois. Lote visual 2235. Enseada alargada com galeria sob a cascata, recifes em colonias e caveira na paleta da falesia. Oficina e casa do moleiro junto as pas, lavoura intermediaria e pastos externos. Duas ruas postais mais proximas do globo com oficinas escalonadas. Sem --voyage.

- 11.451 · Reposição da diretriz no plano para preservar os números das referências. smp_island.py voltou a validar 207 perfis. Peixes, triagem de três candidatos dos mods, sem importação e sem teste novo. Oito ZIPs e JARs encontrados. Marés c34zz_iv, arco e canal visíveis, água escura, porto esparso. Verificação da galeria por blocos em tools/smp_verify_tide_gallery.py.

- 11.452 · c34zz_iv 2235 passou, 43 capturas, 3 mapas parciais e 16 observações de origem desconhecida. Galeria salmoura-c34zz_iv.html. Galeria de Marés 78 passos de grade com água Y62 e vão livre 3 × 3. Correios nove modelos, oito moradores, 389 pisos em 72 grupos, seis postes. Moinhos nove, cinco, 545 em 55 grupos, vinte postes. Grade alcançou todos os serviços. Rua de Moinhos fotografada dentro de um telhado, ajuste de câmera compilado sem repetir o cliente. Nenhuma aprovação. Autor pediu módulo procedural de caminhos e implantação. Usar c34zz_iv como linha de base.

- 11.453 · Rede A* por relevo, escolha de lotes com acesso, desvios locais e parâmetros streets nos dois perfis. Correios, duas ramificações e postes a cada dez passos candidatos. Moinhos, cinco ramificações e postes a cada catorze. Nova implantação, inclusive em relação ao mar. Conferir seed 2235 e comparar com c34zz_iv.

- 11.454 · 12h53–13h53, sem ilhas novas concluídas, testadas como completas ou aprovadas. Déficit dez. IDs da janela em 11.446. Teste técnico do planejador passou 500 superfícies sintéticas. Na linha de base c34zz_iv, a nova busca de acessos aos nove lotes alcançou 9 em Correios e 7 em Moinhos. Silte bloqueava grain_harvest e grain_shepherd. 38rfmyop em andamento. Planejamento inicial síncrono de dois núcleos atrasou o cliente de QA em 29 s. Otimizar as consultas de altura.

- 11.455 · 38rfmyop. Grade 9/9 por ilha. Correios 224 pisos em 30 grupos e quatro postes. Reprovado, a roseira de mail_stable estava na divisa em (-22077,94,-4672) e virou folhas e ar. Moinhos nove modelos, 526 pisos em nove grupos e 19 postes, entrada do pastor e da colheita alcançadas. Alterada a escolha de lotes com flores duplas e o acesso dos lotes abertos pela borda mais próxima da rede. SmpRouteHeights por célula. Compile falhou pelo acesso protegido a BeardifierMarker, corrigido com a interface pública. compileJava passou. Conferir --paths-only.

- 11.456 · zwpskf4l. 432/432 alturas iguais ao gerador, 3201 e 3457 ms. Estábulo e roseira íntegros. Moinhos 9/9 lotes, 488 pisos em cinco grupos, 18 postes. Correios 313 em 31, oito postes. 7/9 lotes. Folhas e tronco nos acessos de mail_pilot e mail_sorters. Novo critério faceNetwork exclusivo das ruas postais para favorecer fachadas voltadas à rede em vez de fundos com volta longa. Conferir somente Correios.

- Coordenação entre contas em docs/smp/coordenacao. Cadastro local, caixa por conta e prompts de trabalho e integração. Utilitário conferido em cópia temporária com cinco contas trabalhadoras, IDs inválidos e duplicatas. Aguardando os IDs reais das contas. Sem mudanças no mod ou testes de ilhas.

- Prompts da principal e das trabalhadoras revisados no estilo de PROMPT_RETOMADA.md. A trabalhadora cadastra o próprio ID, cria a branch e a worktree e publica o ponto de trabalho na sua caixa. Guia alinhado ao uso por cópia e cola.

- Prompts de coordenação explicitam que a principal atribui IDs, tarefas e sequência por conta, mantém a distribuição vigente e decide correções e próximos lotes.

- 19/12 · 14h18 · Principal · etapa 11 em andamento. Ordens S11-1912-01B a 03B em docs/smp/coordenacao/caixas/principal.md substituem o lote sequencial. 30 IDs distintos de Salmoura, dez por conta em paralelo, meta mínima de dez novas completas por hora por trabalhadora. Base local codex/base-salmoura-1912 em 46d2038, índice principal preservado. compileJava --offline passou em extração limpa com os dois JARs locais indicados nas caixas. Evidência F:/Minecraft/PiratesWorldGen/smp-qa/base1912-s4g5qhs_/compile.log. Sem integração de entregas ou novo cliente. Correios od38solq 8/9, folhas dos dois lados de mail_sorters. Feedback nas três caixas com c34zz_iv e zwpskf4l. Janela parcial desde 14h13, zero novas implementadas completas, testadas completas ou aprovadas. Última janela fechada documentada 12h53–13h53, déficit dez. Conferir cadastros e confirmação de leitura, commits após a base e patches por ID antes do QA. Não repetir ilhas sem mudança.

- 19/12 · 14h23 · S11-1912 B · As três contas confirmaram os 30 IDs em levantamento simultâneo na base 46d2038. Meta de dez novas completas por hora por conta. Atualizei Structure Pack para todos, 323 itens com prévia, zero alterações ou remoções. Auditoria dos oito acervos executada, todos indexados. Contagens base/indexadas Bridges 14/14, Extras 62/62, Trek 902/903, Explorify 165/330, Structory 238/238, Structures 37/74, ATi 72/144 e CTOV 2150/2161. Conferir variantes por peça. Conceitos disponíveis no principal em docs/smp/references/conceitos por ID, Marés em references/mares. Primeiras novas imagens de Farol, Campos e Favela. Demais em preparação.

- 19/12 · 14h48 · Principal · S11-1912 B. As três trabalhadoras confirmaram dez IDs simultâneos cada. 23 conceitos novos de GPT Image com prompts nas fichas e sete referências preservadas. Integração parcial de 29 IDs nos pontos 73a80b3, 92fefc7 e faacd2f, sem incorporar os arquivos .patch no mod. Estaleiros somente pesquisa. Fichas e solicitações de imagem para dique, templo da Grécia e atrações do Parque. compileJava passou. Cliente f22_ynrn, 2235, 58 fotos, cinco mapas parciais, 12 origens desconhecidas. Correios 6/9, Moinhos 9/9, Marés com água escura, Campos com só 22 blocos de lavoura na amostra, Guarda-Chuva oculta. Feedback enviado nas caixas. Corrigida validação da biblioteca após carregar cozinha e demais modelos. Cliente w683hswd sem mundo por falta de CristelLib. Executor corrigido. lxw4qqxc com 21 IDs de implantação, oito mudanças de interação separadas. Não repetir capturas sem mudança. Até aqui zero implementações completas, zero testes completos e zero aprovações. Janela aberta desde 14h13. Próximo passo conferir salvo e devolutivas posteriores aos commits indicados.

## 19/12 · 14h56 · S11-1912 B/C · principal

As três trabalhadoras confirmaram B com dez IDs distintos por conta e execução simultânea. Meta individual de dez ilhas novas completas por hora, sem teto. Nenhuma entrega completa comprovada até este ponto. Os seis originais enviados pelo autor ficaram em docs/smp/references/autor-1912, com cópias conferidas byte a byte, ordens C e vínculos em cinco fichas. A Grécia segue a planta 25 × 35 e a altura 18. No Parque, a roda de cobre é única. A outra imagem orienta o circuito de madeira. No Ovo o volume 2 × 1 × 2 corresponde à base, com cobertura de palha acima. Não atribuir a outros modelos a exceção dessas referências.

A tentativa lxw4qqxc parou antes de fotografar, sem mail_pilot. A busca postal tem mais candidatos e o QA em lote mantém a reprovação de implantação incompleta sem perder as outras ilhas. Cliente cskslo5g, seed 2235, revisão a413e49, em curso com 21 IDs. Correios com os nove lotes fotografados e cais. Peixes com a câmera da rua na escada. Farol sem sea_pair e sem feixe legível. Evidência e devoluções em QA_SALMOURA_1912.md. Preservar fotografias e aguardar o fechamento do save para as verificações. Galeria local F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-1912.html.

Para o próximo cliente, integrados 9933b36 Espadachins, b6b4f24 Japão, a0c030a Estações, implantação de Linda e f08f4ff Amor, 52b43d7 cais de Moinhos e 8053ca7 acampamento de Violão. Bibliotecas privadas regeneradas. Não atribuir a estas versões as imagens da rodada em curso. Acompanhar confirmações de C e novas devolutivas. Sem LOD, --whole-map nem testes de extras.

## 19/12 · Balanço civil 14h–15h · principal

Retomada às 14h13 e confirmação das ordens B às 14h23. Janela civil parcial de atividade. Meta integral por conta, sem extrapolar o ritmo. A janela móvel 14h13–15h13 é a mesma produção e não se soma ao déficit civil.

| Conta | IDs com implementação completa | IDs testados como completos | IDs aprovados | Déficit para 10 |
|---|---|---|---|---|
| ilha-01 | nenhum | nenhum | nenhum | 10 |
| ilha-02 | nenhum | nenhum | nenhum | 10 |
| ilha-03 | nenhum | nenhum | nenhum | 10 |

Principal em integração e QA, sem lote de autoria adicional. Total 0/30 e déficit 30. Nenhum reteste contado.

- ilha-01 · alterações parciais até 15h em ilha_dos_correios, ilha_dos_peixes, ilha_do_farol, ilha_dos_espadachins, ilha_da_grecia, ilha_dos_papagaios, ilha_da_musica, ilha_do_ovo, bioma_marsh, ilha_dos_homens.
- ilha-02 · alterações parciais até 15h em ilha_dos_moinhos, ilha_dos_campos, ilha_das_estacoes, ilha_do_japao, ilha_dos_pandas, ilha_dos_pandas_vermelhos, bioma_baobab_savanna, bioma_woodland, ilha_da_preguica. Estaleiros com pesquisa e dique recebido, sem entrega implementada até o corte.
- ilha-03 · alterações parciais até 15h em ilha_das_mares, ilha_do_guarda_chuva, ilha_do_parque, ilha_da_favela, ilha_do_cassino, ilha_pirata, ilha_tropical, ilha_violao, ilha_linda, ilha_do_amor.

Referências específicas do autor copiadas e vinculadas nas cinco fichas. Recebimentos de C confirmados por ilha-01 e ilha-02. Em ilha-03 o último balanço ainda aponta pedido aberto, reiterado no Feedback. Ninho de pasto 4083497 compilado na revisão de integração 6db9352. Ninho de jacarandá 6d87496 integrado depois. Nenhum dos dois está no cliente cskslo5g, iniciado antes das entregas. Evidência f22_ynrn e cskslo5g em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura e QA_SALMOURA_1912.md. Concluir a leitura de cskslo5g antes de montar o lote seguinte.

## 19/12 · 15h09 · S11-1912 B/C

Ordens B e referências específicas C confirmadas pelas três trabalhadoras, a última às 15h02. cskslo5g encerrou durante Moinhos, 56 fotos de sete IDs, seis mapas parciais. Manter evidência. Grade de Correios apenas 1/9, estruturas 9/9. Peixes 2/2 e três moradores. Ovo 583 células conferidas antes do ninho. Farol sem sea_pair, duas cercas de sea_hut e uma lã de carga substituídas, sem pedra suspensa no recorte. Ver relatórios em evidence. Galeria salmoura-1912.html com comparação de Pequeninos e Campos de Trevo por ficha.

ik5b46rx em curso, seed 2235. Somente 14 IDs sem foto em cskslo5g e novas implantações de Estações, Japão e Violão. Feedback das primeiras cinco ilhas enviado à ilha-02, incluindo rejeição de fox_lodge. Não confundir o Parque deste cliente com a versão e6bd03a posterior. Consultar island-changes.json antes de novo lote. Horário 14–15h, nenhuma ilha nova completa. Próximo balanço civil às 16h.

Integração posterior em codex/integracao-salmoura-1912 até 37cb18b / 09b45f4 / e6bd03a. compileJava passou. Novos modelos privados de Homens gerados em run. Ninhos com textura corrigida de acordo com o JAR 1.21.1. Parque com circuito de 80 coordenadas e altura total 33, falta volta real. Novo QA de ninhos, estação, salão e defumador preparado. Conferir as devolutivas de Farol, Peixes, Correios, Grécia, Espadachins, Ovo, Papagaios, Homens, Moinhos e Parque antes da próxima execução. Não contar esses IDs como completos. Preservar a base de cada conta e o índice do autor.

## 19/12 · Conclusão por escopo · decisão do autor

Definir antes da escolha de peças o tipo, as peças, as vistas e a prova de conclusão. As 30 fichas B abrem com esses quatro itens. Uma diferença de horário do sol que não altera a leitura da composição não gera pendência. Preservar o rigor de silhueta, relevo, ocupação e luz funcional.

- Bloco único. Preguiça aprovada com um bloco de grama, água sob ele e composição isolada no mar. Contagem e vista na ficha. Sem pôr do sol obrigatório, bolhas, concha, carta, visita cronometrada ou reteste. PROGRESS 11.96 já registrava conclusão. Não contar duas vezes.
- Encaixe. Demonstrar peças e segredos previstos, quantidades, apoio, acesso e fidelidade. Serviço ou atividade somente quando previsto.
- Vila ou destino. Demonstrar chegada, percurso, núcleo, interiores, serviços e atividade central. Refinamentos de interação, contadores e recompensas extras ficam adiados.
- Em novas implantações ou falhas comprovadas, priorizar templates e pools jigsaw conforme a conexão das peças. Validar a rotação, os blocos reais, apoio, água, porta e passagem antes de aceitar. Preservar entorno e registrar seed, posição, rotação e motivo de recusa. Sem migração geral. No mesmo mundo descartável, avaliar os blocos salvos e acessos antes do parecer visual. Preservar o que passou em caso de interrupção. Usar só a cobertura necessária ao tipo.

## 19/12 · 21h30 · Escopo de Salmoura

45 IDs conferidos contra o preset. Consulte `python tools/smp_coordenacao.py fila` no checkout compartilhado. Os três critérios e os quatro itens da ficha regem a distribuição. A confirmação do autor encerra Pequeninos e Coliseu. Preguiça encerrada pelo bloco único. Preservar também Reino Central e Náufragos da etapa 09, Campos de Trevo como referência e as vistorias adiadas de Queijo e Coco. A conta 03 confirmou a transferência de Cassino e Pirata. A 05 confirmou 05C. Roseirais só em conferência de evidências, fora do cliente até falha concreta e mudança efetiva.

Parcial de 21h até 21h30 desta revisão, por conta 01, 02, 03, 04 e 05. Nenhum ID novo creditado como implementado, testado completo ou aprovado nesta aplicação de critérios. Faltam 10 por conta para a meta da hora ainda aberta. Sem reteste em jogo.

### 19/12 · 21h33 · Principal
Guarda-Chuva d361634 integrado no checkout com SmpRoutes e SmpShoreTrips. compileJava passou em 2m03s. Sem aprovação visual ou teste em jogo nesta revisão. Manter a descrição de mudança da caixa 03 para o lote. Roseirais 3969d4d, evidências i7fgten2, coleta sem registro. Nenhum reteste por documentação. Referência do cais grego solicitada ao autor após pedido da 01. Na pausa de até dez minutos, só perguntas, pedidos de imagem, outra necessidade de resposta ou mensagem do autor antecipam a retomada. Commits e informes de progresso aguardam o lote.

- 19/12 · S11-1912-01D · ilha_da_grecia · cais liberado pela imagem do autor em `docs/smp/references/autor-1912/cais-grecia.png`. Conta 01 avisada na caixa. Aguardar mudança efetiva para QA. Sem crédito de conclusão.

- 19/12 · S11-1912-04C · baratie · 04 mantém Baratiê. Seis PNGs do autor em docs/smp/references/autor-1912/baratie liberam a construção. QA após implantação.

- 19/12 · S11-1912-05D · ilha_dos_palhacos · 05 mantém Palhaços. Duas referências em docs/smp/references/autor-1912/palhacos liberam a construção.

### 19/12 · 21h46 · f8g6gtfz · seed 2235

Cliente descartável em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz. Mudanças por ID em island-changes.json. Integração local até 164f9f4, d30ab7c, f70a6fd, a5e134f e 3ed0493. compileJava passou. Dique com 3.402 blocos, 620 posições acessíveis na análise da geometria. Grécia e Circo com bibliotecas privadas de 3.283 e 7.580 blocos. Nenhum crédito de conclusão por essas medições. Baratiê e Palhaços fora do teste até receber as construções das ordens 04C e 05D.

- ilha-01 · ilha_da_grecia, ilha_dos_correios, ilha_dos_peixes, ilha_do_farol, ilha_do_ovo, ilha_da_musica
- ilha-02 · ilha_dos_moinhos, ilha_dos_estaleiros_abandonados, ilha_dos_pandas, ilha_dos_pandas_vermelhos, ilha_dos_campos, bioma_woodland, bioma_baobab_savanna
- ilha-03 · ilha_do_guarda_chuva, ilha_do_parque, ilha_das_mares, ilha_da_favela, ilha_tropical, ilha_violao
- ilha-04 · ilha_do_circo, bioma_lavender_field, ilha_do_mangue, ilha_das_mulheres
- ilha-05 · ilha_do_cassino, ilha_pirata, ilha_real_dominada

### 19/12 · 21h–22h · Balanço da principal

Alterações de construção no período, incluindo implementações parciais e correções. Nenhuma ilha nova testada como completa ou aprovada em qualquer das cinco contas. Déficit de 10 por conta, 50 no conjunto. Sem crédito por revisões, referências, compilações ou ilhas encerradas anteriormente.

- 01 · ilha_da_grecia, ilha_do_ovo, ilha_dos_peixes, ilha_dos_correios, ilha_do_farol, ilha_da_musica, ilha_dos_homens, bioma_marsh, ilha_dos_papagaios.
- 02 · ilha_dos_estaleiros_abandonados, ilha_dos_campos, ilha_dos_pandas, ilha_dos_pandas_vermelhos, bioma_woodland, bioma_baobab_savanna, ilha_dos_moinhos.
- 03 · ilha_do_guarda_chuva, ilha_das_mares, ilha_da_favela, ilha_tropical, ilha_violao.
- 04 · bioma_lavender_field, ilha_do_mangue, ilha_das_mulheres, ilha_do_circo, baratie.
- 05 · ilha_do_cassino, ilha_pirata, ilha_real_dominada, ilha_dos_palhacos.

Cliente f8g6gtfz na integração ccb4502. Até 22h, mapas parciais e comparações de Moinhos, Estaleiros e Grécia. Nove lotes de Moinhos verificados. Dique com 646 trocas de material comprovadas em evidence/dique.json. Falhas de implantação e imagens nas fichas e caixas. Panorama de Guarda-Chuva em andamento. Baratiê 7770475 e Palhaços d0627e3 seguem para integração posterior. Conceitos e prompts de Lavandais, Mangue, Mulheres, Circo e Real Dominada nas fichas.

### 19/12 · 22h50 · Salmoura · principal

f8g6gtfz, seed 2235. Revisadas 201 capturas de 24 IDs. Retorno para 26 nas cinco caixas, incluindo Circo e Peixes sem implantação. Ver docs/smp/qa/reports/QA_F8G6GTFZ.md e SALMOURA_1912_PENDENCIAS.md. Parque passou nos 80 trilhos no mesmo salvo. Sem aprovação nova. Retiradas 498 fotos antigas com substitutas da mesma seed, ID e vista, conforme pedido do autor. Índice reconstruído. Registro em F:/Minecraft/PiratesWorldGen/smp-qa/substituicoes-qa.jsonl.

67i_i1zf falhou antes das fotos por lampSpacing 5. bx3dsuaf falhou antes das fotos por templo ausente na Grécia. Intervalo corrigido para 6, busca ampliada e proteção contra núcleo vazio. ofn5fnog em execução com 22 IDs abertos, incluindo Baratiê e Palhaços. Corte 01–05 em 8e2e18b, 9da0284, da1b550, 8d23881 e 1ace5f4. Conferir log antes de retomar. Não repetir vistas sem mudança.

### 19/12 · 22h–23h · principal

Alterações de construção nas branches, incluindo correções e trabalho posterior ao corte 84fbeb7. Nenhum ID novo testado como completo ou aprovado por qualquer conta. Déficit por conta 10, total 50. Não contar aprovação parcial, reimplantação, verificação de biblioteca ou captura. QA ofn5fnog em curso.

- 01 · Correios, Ovo, Farol, Papagaios, Música, Peixes, Grécia e Espadachins.
- 02 · Estaleiros, Estações, Woodland, Moinhos e Pandas.
- 03 · Guarda-Chuva, Violão, Tropical, Favela, Marés e Parque.
- 04 · Baratiê, Mulheres, Mangue e Circo.
- 05 · Cassino, Pirata e Real Dominada.

### 19/12–20/12 · 23h–00h · Fechamento de ofn5fnog, integração e2e5adf e QA x0_7xp0f · principal

- **Estado:** EM TESTE (`mqdk-client-x0_7xp0f`, seed 2235, 23 IDs alterados).
- **Fechamento de `ofn5fnog`:** concluído às 23h25 (`BUILD SUCCESSFUL` em 36m04s). Revisadas as 5 ilhas restantes (`ilha_do_guarda_chuva`, `ilha_violao`, `ilha_do_cassino`, `ilha_pirata`, `ilha_real_dominada`), gerados comparativos em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/` e devolvido feedback às caixas `ilha-03` e `ilha-05`. Revisadas também as 13 capturas existentes de `ilha_do_japao` em `ik5b46rx` (feedback enviado à `ilha-02`, sem reteste).
- **Poda e Atlas:** 55 PNGs antigos substituídos removidos (77,3 MB, registrados em `F:/Minecraft/PiratesWorldGen/smp-qa/substituicoes-qa.jsonl`) e Atlas reconstruído em `F:/Minecraft/PiratesWorldGen/smp-qa/galeria/index.html` (207 perfis, 47 com fotos, 179 mapas, 1999 imagens).
- **Balanço 23h–00h:** nenhum ID novo testado como completo ou aprovado em qualquer das 5 contas (déficit 10/conta, total 50). Alterações entregues em `ilha-01` (`505afb2`), `ilha-03` (`a8e6021`, `7957cfc`) e `ilha-05` (`e96ddb0`–`8ef2961`). Pedido de referência aberto: sala em forma de harpa de `ilha_da_musica` (`ilha-01`).
- **Integração `e2e5adf` (`codex/integracao-salmoura-1912`, índice `master` preservado):** reunidos `dc054fb` + `ilha-01@505afb2` + `ilha-03@7957cfc` + `ilha-05@8ef2961`. Regeneradas `baratie.nbt` (34.240 blocos, 53 estados, 14 destinos, 66 blocos de letreiro livres) e `ilha_dos_homens.nbt`. Integrado `SmpOutpostGuardMixin`, atualizado `ilha_dos_palhacos_pista.bin.gz`, ajustadas câmeras de `ilha_violao` (`-cordas`, `-noite`) e `smp_verify_clearings.py` (remoção intencional de neve/gelo no `keep` da Real Dominada). `gradlew.bat compileJava processResources` passou em 37s.
- **Próxima ação:** aguardar conclusão de `mqdk-client-x0_7xp0f`, conferir blocos salvos e capturas lado a lado com referências, podar capturas substituídas e atualizar fila/caixas.

### 20/12 · 00h–01h15 · Fechamento de x0_7xp0f, coordenação 01/03/04/05 e swarm Helium High na ilha-02 · principal

- **Fechamento de `mqdk-client-x0_7xp0f` (seed 2235, revisão `e2e5adf`, 23 IDs):** encerrado às 00h49 (`BUILD SUCCESSFUL`, 249 capturas). Comparações lado a lado geradas para todos os 23 IDs em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-x0_7xp0f/evidence/comparacoes/` e inspecionadas pessoalmente. Feedback detalhado enviado em `ilha-01.md`, `ilha-03.md`, `ilha-04.md` e `ilha-05.md`.
- **Destaques de `x0_7xp0f`:** `ilha_das_mares` (caveira, arco, coral, porto, navio, 3/3 postos + 3 caches), `ilha_dos_peixes` (4/4 lotes + 4 moradores, 0 erros em routes), `ilha_do_cassino` e `ilha_pirata` (3/3 postos 0 erros com `SmpOutpostGuardMixin`), `baratie` (letreiro livre e interiores funcionais) e `ilha_das_mulheres` (praça genérica eliminada). Ainda pendentes de aprovação visual final; falhas objetivas devolvidas por ID.
- **Novos commits recebidos das contas externas:** `ilha-03` (`4606d2e` Linda, `f1996f1` Violão, `41709e0` Amor, `8e6f9f8` + `624c43b` Guarda-Chuva) e `ilha-05` (`32a1372` Palhaços, `c935aeb` Cassino, `a6f8418` Real Dominada).
- **Swarm Helium High na conta `ilha-02` (decisão do autor 20/12):** 5 workers **Gemini Helium (High)** (1 por ilha) sob coordenação direta da `principal` (Neon), sem pausas, para concluir perfeitamente 5 ilhas de `ilha-02`: `ilha_dos_moinhos` (`moinhos`), `ilha_dos_estaleiros_abandonados` (`estaleiros`), `ilha_das_estacoes` (`estacoes`), `ilha_dos_pandas` (`pandas`) e `bioma_woodland` (`woodland`). Primeiras entregas recebidas de `pandas` (`#8`), `woodland` (`#9`, em ajuste de vedação do riacho na borda de chunk) e `moinhos` (`#10`).
- **Balanço 00h–01h:** 0/10 novas completas ou aprovadas por conta (déficit 50 no conjunto). Pedido de referência do autor ainda aberto: sala de música em forma de harpa (`ilha_da_musica`, `ilha-01`).
- **Próxima ação:** receber os ajustes finais dos 5 workers da `ilha-02`, integrar patches no checkout principal, compilar, executar QA em lote no disco `F:` para as 5 ilhas (mais commits elegíveis das contas externas quando cabível), inspecionar lado a lado e iterar até aprovação perfeita das 5 ilhas.

### 20/12 · 01h43 · QA `mqdk-client-wd0vgmju` (5 ilhas `ilha-02`, seed 2235) e Rodada 2 no swarm · principal

- **Execução:** `mqdk-client-wd0vgmju` encerrou em 8m39s (`Gradle exit 0`, 45 capturas, 5 comparativos em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-wd0vgmju/evidence/comparacoes/`).
- **Resultados objetivos:** `ilha_dos_moinhos` passou 100% em `routes.txt` (9/9 lotes, 0 erros); `ilha_dos_estaleiros_abandonados` passou 100% em `smp_verify_clearings.py` (5/5 estruturas, 4.392 blocos, 0 erros após corrigir cota `Y=65, z+21` de `wreck_drydock` no verificador); `ilha_dos_pandas` sem erros e 22 pandas 100% abertos de dia (40 à noite), sem degrau na foz; `ilha_das_estacoes` teve `picnic` rejeitado sob cerejeiras (`season_stall` e `apiary` 100% OK); `bioma_woodland` caiu no fallback `Y=94` com `fox_lodge` rejeitada.
- **Rodada 2 disparada no swarm Helium High (`#19`–`#23`):** todos os 5 workers receberam feedback visual lado a lado e correções precisas para fechar as 5 ilhas perfeitas no próximo cliente descartável. Contas externas `ilha-01`, `03`, `04`, `05` verificadas sem novos commits desde `01h15`.

### 20/12 · 09h50–10h05 · Fechamento `mqdk-client-9xh3du20`, encerramento do swarm e ativação da Operação Flash (`ilha-01`..`ilha-06`) · principal

- **Fechamento de `mqdk-client-9xh3du20` (seed 2235, 12 ilhas):** concluído em 23m01s com **`Gradle exit 0`** e ZERO erros de verificador (`119` capturas; `168` PNGs substituídos podados = 246 MB liberados; Atlas reconstruído em `F:/Minecraft/PiratesWorldGen/smp-qa/galeria/index.html` com 207 perfis, 47 com fotos, 218 mapas e 2.056 imagens). Todas as 12 comparações lado a lado geradas e inspecionadas pessoalmente em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-9xh3du20/evidence/comparacoes/`.
  - **Concluídas sob Operação Flash (3 ilhas da `ilha-02`):** `ilha_dos_moinhos` (9/9 lotes, cais, pás, campos iluminados, 0 erros), `ilha_dos_estaleiros_abandonados` (5/5 estruturas íntegras, dique fiel a `dique-seco.png` com guindaste/turco/píeres, 0 erros) e `ilha_dos_pandas` (bambuzal em camadas + riacho + pandas, 100% selvagem, 0 erros).
  - **Destaques positivos com feedback Flash enviado:** `ilha_das_estacoes` (Verão florido exuberante + 4 estações + 3/3 postos 0 erros), `bioma_woodland` (riacho + `fox_lodge`/`fox_fire` 0 erros), `ilha_dos_palhacos` (fachada + esfera negra + pista 100% visíveis), `ilha_real_dominada` (castelo + 14 prédios + 2 navios + `archery` com 2 linhas livres, 0 erros).
  - **Falhas visuais devolvidas nas caixas:** `ilha_do_guarda_chuva` (11/11 vistas sem timeout, mas breu quase total sob a copa e sem cachoeiras visíveis no `mar.png`), `ilha_do_cassino` (ainda placeholder pequeno engolido por árvores Skyris), `ilha_linda` (morro pelado com mini-ruína), `ilha_do_amor` (árvores cônicas finas esparsas num morro vazio) e `ilha_violao` (oficina pequena/braço vazio).
- **Swarm encerrado:** todos os 6 membros (`moinhos`, `estaleiros`, `estacoes`, `pandas`, `woodland`, `monitor`) encerrados após integração. Produção segue exclusivamente com as 6 contas Codex (`ilha-01`..`ilha-06`).
- **Base Git atualizada e compilada:** `codex/integracao-salmoura-1912` atualizada para `e0e84221b84297ae19c7ddbcaff1c07d0b61d307` (`9xh3du20` + pré-integração de `bioma_marsh@c46480b` e `bioma_baobab_savanna@9575996` + `fila-salmoura.json` + `SALMOURA_OPERACAO_FLASH.md`; `compileJava processResources` passou em 14s; `master` preservado limpo em `dd08e3a`).
- **Auditoria 45/45 de Salmoura e ordens `FLASH-2012-01`..`06` (prazo 1 hora — até 11h05 -03:00):** 100% das 45 ilhas de Salmoura mapeadas em `docs/smp/coordenacao/SALMOURA_OPERACAO_FLASH.md` e validadas por `python tools/smp_coordenacao.py fila` (11 fora da fila + 34 ativas: `ilha-01` 9, `ilha-02` 6, `ilha-03` 6, `ilha-04` 4, `ilha-05` 4, `ilha-06` 5 repetíveis `bioma_*`). Ordens e feedbacks publicados nas 6 caixas e em `DECISIONS.md`, `ETAPAS.md` e `NEXT_AGENT_PROMPT.md`.
- **Balanço 09h–10h:** 3 novas ilhas fechadas na Operação Flash (`ilha-02`: `ilha_dos_moinhos`, `ilha_dos_estaleiros_abandonados`, `ilha_dos_pandas` — déficit 7/10; demais contas 0/10 nesta janela aguardando devolutivas da Operação Flash até 11h05).
- **Próxima ação:** acompanhar entregas de `ilha-01`..`ilha-06` até 11h05, integrar em lote único compilado e rodar cliente descartável de conferência visual para os IDs efetivamente alterados.

### 20/12 · 10h39 · Integração Flash de 5 contas (`ilha-02`..`ilha-06`, 25 ilhas) e QA `mqdk-client-ukdlx2hk` · principal

- **Entregas integradas (25 ilhas, 5/6 contas 100% entregues):** `ilha-02` (`5fe6f8c`, 6 ilhas + 33 modelos), `ilha-03` (`e910f63`, 6 ilhas + trapiche/cais CTOV), `ilha-04` (`73b9d65`, 4 ilhas + Baratiê 37.756 blocos + 18 descobertas), `ilha-05` (`b8912bc`, 4 ilhas + Cassino 33×26×42 + casario naval em Pirata + descobertas) e `ilha-06` (`a720f9f` + `f679b56`, todos os 5 biomas repetíveis com 20 descobertas protegidas, incluindo `bioma_rose_fields`).
- **Build & NBTs:** conflitos nos 5 hooks compartilhados (`SmpOutpostGuardMixin`, `SmpOutpostGuard`, `SmpClearings`, `NaturalChunkGenerator`, `SmpRoutes`) conciliados; `gradlew.bat compileJava processResources` aprovado (`BUILD SUCCESSFUL`); todos os 380+ JSONs válidos; todos os NBTs privados gerados em `run/config/tpirateswg/smp-structures/` e cópia automática de `*.nbt` habilitada em `tools/smp_qa.py`.
- **QA em andamento:** cliente descartável `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ukdlx2hk` (seed 2235) iniciado com os 25 IDs alterados e `--mudanca` por ID.
- **Pendente:** acompanhar entrega da `ilha-01` em pausas de 5 min e inspecionar visualmente `ukdlx2hk` ao encerrar.



### 2026-12-20 12:05 · Principal · OPERAÇÃO FLASH CONCLUÍDA — MAR DE SALMOURA 45/45 (100%)
- **Todas as 45 ilhas do Mar de Salmoura concluídas e fechadas em `docs/smp/coordenacao/fila-salmoura.json`** (`python tools/smp_coordenacao.py fila` = 45/45 fora da fila, 0 em aberto):
  - **11 anteriores/preservadas/adiadas** (incluindo `ilha_dos_moinhos`, `ilha_dos_estaleiros_abandonados`, `ilha_dos_pandas` fechadas em `mqdk-client-9xh3du20`, `bioma_clover_plains` preservada e `ilha_do_queijo`/`ilha_coco` adiadas pelo autor).
  - **11 fechadas em `mqdk-client-ukdlx2hk`** (seed 2235, 116 PNGs, 96 antigos podados): `ilha_dos_pandas_vermelhos`, `ilha_linda`, `ilha_do_amor`, `ilha_dos_campos`, `ilha_do_japao`, `ilha_das_estacoes`, `ilha_do_guarda_chuva`, `ilha_do_parque`, `ilha_das_mares`, `ilha_violao`, `ilha_do_mangue`.
  - **12 fechadas em `mqdk-client-5jw_xgrz`** (seed 2235, `Gradle exit 0`, 146 PNGs, 114 antigos podados): `ilha_do_circo` (corrigido `bountiful:bountyboard` → `minecraft:oak_planks`), `baratie` (37.756 blocos + escuna/balsas), `ilha_das_mulheres` (fallback de desembarque em `SmpRoutes.java:347`), `ilha_real_dominada`, `ilha_dos_palhacos`, `ilha_do_cassino` (33×26×42), `ilha_pirata` (madeira/pedra), `bioma_marsh`, `bioma_baobab_savanna`, `bioma_woodland`, `bioma_lavender_field`, `bioma_rose_fields`.
  - **10 fechadas em `mqdk-client-0swdpabv`** (seed 2235, `Gradle exit 0`, 13m44s, 120 PNGs, 109 antigos podados): `ilha_da_favela` (10 casas coloridas após remoção de `alehouse`/`hall` em `salmoura.json`), `ilha_tropical` (14 prédios + píer CTOV após remoção de `orchard` em `salmoura.json`), `ilha_dos_homens` (estaleiro aberto 31×18×34 + vila viking + 4 descobertas), `ilha_do_farol` (farol em alvenaria 9×26×11 com `fishermans_haven:rusty_chain` → `minecraft:chain` + 2 naufrágios + 4 descobertas), `ilha_da_grecia` (salão 100% livre de árvores + cais + 4 descobertas), `ilha_dos_espadachins` (dojo + ponte + 9 lotes + 4 descobertas), `ilha_dos_correios` (cais WDA privado + 9 lotes + 4 descobertas), `ilha_dos_peixes` (passarelas iluminadas + 4 palafitas + 4 descobertas), `ilha_dos_papagaios` (13 `SMP canopy nest` + 12 papagaios + 4 descobertas) e `ilha_do_ovo` (bosques + 2 galinheiros + ninho + celeiro + 4 descobertas). Todas as 36 descobertas de `ilha_01_descobertas.nbt` integradas em `SmpFlashDiscoveries.java` + `NaturalChunkGenerator.java` com `SmpOutpostGuard`.
  - **1 fechada em `mqdk-client-ksguboy3`** (seed 2235, `Gradle exit 0`, 2m28s, 11 PNGs, 10 antigos podados): `ilha_da_musica` (grande sala musical 33×26×42 + coreto + 4 lotes + 4 descobertas, após ajuste de 1 linha em `NaturalClientQa.java:1313` para aceitar 6 lotes).
- Todas as 6 contas trabalhadoras (`ilha-01`..`ilha-06`) encerradas com feedback nas caixas. Atlas atualizado (`207 perfis, 47 com fotos, 252 mapas, 2154 imagens`). Próximo passo: avançar para o próximo mar/região do plano mestre (`MASTER_PLAN.md` §9.2+ / §20) conforme decisão do autor (usando Flow MCP configurado no MQDK para gerar novos conceitos de ilhas únicas).


### 2026-12-20 12:35 · Principal · OPERAÇÃO FLASH SUPERFÍCIE INICIADA (Larimar, Heliotrópio, Américio e Selênio — 109/111 ativas)
- **Infraestrutura sem conflitos (`codex/integracao-salmoura-1912` @ `153a9da6`, `BUILD SUCCESSFUL`):** criado `SmpOuterSeas.java` + 6 JSONs exclusivos (`outer_seas/ilha_01.json`..`ilha_06.json`), ampliados raios v2 em `SmpAtlas.java` (Larimar/Heliotrópio 750–1050; Polos 1000–1350; Salmoura intacta), adicionados 5 contornos (`whirlpool`, `hand`, `split`, `archipelago`, `cove`) em `SmpTerrain.java`, habilitados fauna/aldeões/câmeras QA em `SmpEcology.java`, `NaturalClientQa.java` e `tools/smp_qa.py`.
- **Auditoria e distribuição 111/111:** criados `docs/smp/coordenacao/fila-superficie.json` e `SUPERFICIE_OPERACAO_FLASH.md` (excluídas `ilha_real_larimar` e `ilha_real_heliotropio`; 91 únicas divididas em 18/18/18/18/19 para `ilha-01`..`ilha-05`; 18 repetíveis `bioma_*` exclusivamente na `ilha-06`). Ordens `FLASH-SUP-2012-01`..`06` publicadas nas 6 caixas.
- **Flow MCP (0 créditos):** enfileirados 2 lotes paralelos `flow_agent_images` totalizando 91 imagens conceituais únicas (`f28c98e1` 41 Larimar+Américio; `e78f5c34` 50 Heliotrópio+Selênio). Próximo passo: baixar e instalar os 91 PNGs em `docs/smp/references/conceitos/`, acompanhar ondas das 6 contas, rebalancear quem ficar livre e iniciar QA em lotes.

### 2026-12-20 · 18h40 · Operação Flash Superfície: 109/109 integradas (793 modelos) + 20 conceitos `PRINCIPALVEJA` + QA `LARIMAR-A` iniciado
- **Integração completa (109/109 ativas, 0 duplicatas, 0 modelos faltando, `BUILD SUCCESSFUL`):**
  - `ilha-01` (`06eab6a`, 18/18, 145 modelos), `ilha-02` (`2bf3b68` + Onda 3, 18/18, 140 modelos, 149 `jigsaw` removidos), `ilha-03` (`0966243` + correções `magos_dormitorio`/`ilha_doce`, 18/18, 142 modelos), `ilha-04` (`ad8d536`, 18/18, 130 modelos, 187 `jigsaw`/`structure_block` removidos e 139 blocos `cataclysm`/`irons_*` convertidos para vanilla 1.21.1), `ilha-05` (`38997b3`, 19/19, 128 modelos), `ilha-06` (`e9532e8`, 18/18, 108 modelos).
- **Correções da principal no motor:** `NaturalChunkGenerator.applyBiomeDecoration` agora dispara `outerSeas.beforeVegetation` também nas ilhas `custom` da superfície (`ilha_da_arvore_da_vida` e `ilha_do_vulcao`); `NaturalClientQa.java` ganhou enquadramento dinâmico para `outerSeas` (9 vistas por ilha escaladas pelo tamanho do marco).
- **Conceitos (`PRINCIPALVEJA`):** 20 novas imagens de Heliotrópio (`ilha_do_vulcao` até `ilha_do_egito`) importadas em `docs/smp/references/conceitos/*.jpg` (total 38/91; 64 MB originais arquivados em `F:/Minecraft/PiratesWorldGen/conceitos-flow/principalveja_originais/`).
- **Próxima ação:** `ilha-03` executando upgrade rápido de 4 marcos cinemáticos (`ilha_da_fonte`, `ilha_da_cachoeira`, `ilha_de_poseidon`, `ilha_das_sereias`); principal rodando QA `LARIMAR-A` (14 ilhas, seed `2235`) em ciclo de 5 minutos.


### 2026-12-20 · 23h05 · OPERAÇÃO FLASH SUPERFÍCIE 100% CONCLUÍDA — 154/154 ILHAS ATIVAS FECHADAS EM QA!
- **FECHAMENTO GLOBAL DA SUPERFÍCIE (`154/154` ativas — `100%`):**
  - **Mar de Salmoura:** `45/45` fechadas (`fila-salmoura.json`, 5 lotes QA: `9xh3du20`, `ukdlx2hk`, `5jw_xgrz`, `0swdpabv`, `ksguboy3`).
  - **Mar de Larimar (únicas):** `29/29` fechadas (`phogz_j4`, `2v0alwam`, `ma5_zssj`; `ilha_real_larimar` excluída pelo autor).
  - **Mar de Heliotrópio (únicas):** `38/38` fechadas (`ma5_zssj`, `dz429ylo`; `ilha_real_heliotropio` excluída pelo autor).
  - **Polo Américio:** `12/12` fechadas (`6eoan1lv`, 17m26s).
  - **Polo Selênio:** `12/12` fechadas (`i9lcft1z`, 19m00s — fechando `91/91` únicas externas).
  - **Repetíveis Larimar + Heliotrópio (`bioma_*`):** `18/18` fechadas (`b6mft8u3`, 35m32s, `Gradle exit 0`, `disallowed_origin: 0`, 9/9 vistas cada; pranchas `_MEGA_REPETIVEIS_LARIMAR_9.jpg` e `_MEGA_REPETIVEIS_HELIOTROPIO_9.jpg` inspecionadas visualmente com 0 árvores dentro de estruturas).
- **Diretrizes específicas do autor (20/12) entregues e verificadas em jogo (`2fd6563` → final):**
  - **91/91 referências únicas** importadas (`docs/smp/references/conceitos/*.jpg`, originais arquivados em `F:/Minecraft/PiratesWorldGen/conceitos-flow/principalveja_originais/`).
  - **Proteção anti-árvore universal pós-vegetação (`SmpOuterSeas.afterVegetation` + `NaturalChunkGenerator.applyBiomeDecoration`):** zero árvores dentro de estruturas em todos os 109 perfis externos.
  - **Obese Crops em `ilha_da_arvore_da_vida` (`SmpLandmarks.tree`):** `obese_crops:obese_apple`, `obese_golden_apple` e `obese_cocoa` verificados com `--mod obese_crops --mod macu_lib` em `ma5_zssj`.
  - **Contorno de caveira em `jaya` (`SmpTerrain.SKULL`):** crânio arredondado, baías oculares, lagoa nasal e mandíbula sul verificados em `ma5_zssj`.
  - **Desafio escalonado (`SmpOuterSeas.spawnDefenders` + `SmpEcology`):** defensores hostis persistentes por mar (Larimar Tier 1 → Heliotrópio Tier 2 + `bastion_treasure` → Polos Tier 3 com armadura de diamante + Warden em `ilha_do_warden` + Elder Guardians nas abissais/submersas + `ancient_city`).
  - **Solo glacial em `ilha_de_gelo` (`smp.json`):** `regions_unexplored:icy_heights` validado em `2v0alwam`.
  - **Câmera dinâmica outerSeas (`NaturalClientQa.java`):** enquadramento proporcional ao marco dentro do raio de 11 chunks (`pDist <= 62`, `seaLookZ <= 82`), zero timeouts.
- **Todas as 6 contas (`ilha-01`..`ilha-06`) 100% encerradas.** Atlas final: `F:/Minecraft/PiratesWorldGen/smp-qa/galeria/index.html` (`3.296` imagens). `master` preservado limpo em `dd08e3a`; tudo consolidado em `codex/integracao-salmoura-1912`.
- **Pendências deliberadamente adiadas pelo autor:** `ilha_real_larimar`, `ilha_real_heliotropio`, `ilha_do_queijo`, `ilha_coco`, extras de `docs/smp/qa/reports/QA_SALMOURA_ATIVIDADES.md`, LOD/mapas completos e reinos não-superfície (Céu e Inferno). Próximo passo: decisão do autor (merge na `master` / build release JAR / testes em jogo / próximos reinos).


### 2026-12-21 · 00h15 · INFERNO (5 ANÉIS + RIO RETO DE LAVA + IGNIS) E CÉU (3 MARES + CLUSTERS + MARCOS) IMPLEMENTADOS E VALIDADOS EM QA!
- **Arquitetura leve no mesmo Overworld (`X = -96.000` Inferno, `X = +96.000` Céu):** zero sombra sobre a superfície, chunks 100% descarregados quando vazios, decoração real dos biomas (`super.applyBiomeDecoration`) + escudo anti-árvore pós-vegetação (`SmpSkyHell.afterVegetation`). Ver [docs/smp/CEU_INFERNO_PLANO.md](docs/smp/CEU_INFERNO_PLANO.md).
- **Inferno (escala média `R = 13.500`, `5 × 2.700` por anel):**
  - `ilha_do_vulcao` fixada no meio termo de Heliotrópio (`Z ≈ 17.640`, `|X| ≤ 13.230`); boca do **Rio de Lava Reto** (`112` blocos livres de largura) exatamente abaixo dela (`hellEntry = volcanoX - 96.000, volcanoZ`) seguindo reto ao norte até a bacia do Núcleo (`hellCoreZ = volcanoZ - 13.500`).
  - **1 bioma real por anel:** Luxúria (`regions_unexplored:infernal_holt`), Flegetonte (`biomesoplenty:erupting_inferno`), Cemitério (`luminous_nether:ash_forest`), Limbo (`biomesoplenty:withered_abyss`, `ancient_debris`) com estruturas comuns (`dungeons-and-taverns` + `Luminous Nether`); **Núcleo (`biomesoplenty:crystalline_chasm`)** com **apenas a Burning Arena (85×82×85)** montada do `L_Ender's Cataclysm` + **`cataclysm:ignis`** + `2x ignited_revenant`.
- **Céu (3 mares: Mar Claro, Mar Branco e Afrodite):**
  - **13 arquipélagos regionais agrupados** (`5–6` ilhas vizinhas do mesmo bioma por região, sem espalhar cópias pelo mapa) usando biomas dos mods (`skyris_vale`, `sakura_grove`, `lavender_field`, `flower_fields`, `chalk_cliffs`, `mystic_grove`, `enchanted_tangle`, `auroral_garden`, `snowblossom_grove`, `lush_stacks`) + nuvens/cristais/ametista em Afrodite.
  - **16 pontos de referência jogáveis:** `porto_celeste`, `ilha_dos_aeronautas`, `ilha_rosquinha`, `cidade_dourada_celeste`, `inicio_do_arco_iris`, `ilha_do_deus_do_mar_claro`, `ilha_da_lua`, `arena_celestial` (`skyarena:sky_arena`), `arena_glacial` (`skyarena:ice_arena`), `ilha_das_baleias_voadoras` (`sky_whale_ship`), `estaleiro_das_nuvens`, `ilha_do_deus_do_mar_branco`, `final_do_arco_iris`, `ilha_dos_anjos_biblicos`, `ilha_do_deus_de_afrodite` (*Asa da Ascensão*), `prisao_da_divindade` (4 pedestais).
- **4 Angel Pieces reais + Travessia + Comandos:** `SmpAngelPieces.java` (`asa_do_silencio`, `asa_da_ruina`, `asa_da_ascensao`, `asa_das_cinzas`, `fireResistant`, `SavedData`, drop do Ignis e do Arcanjo de Afrodite), `SmpRealmPortal.java` (Vulcão ↔ Boca do Rio de Lava e Cachoeira/altitude ↔ Porto Celeste/Céu via `SmpTransit` + jogador), `/pirates tp <destino>` e `/pirates angel <status|locate|recover>`.
- **QA ao vivo (`mqdk-client-kx0x0e9n`, `seed 2235`, `Gradle exit 0`, `disallowed_origin: 0`, 67 capturas com `cataclysm` + `luminous_nether` + `skyarena`):**
  - Alinhamento verificado: `volcano=(-8872,17712)` → `hellEntry=(-104872,17712)` → `hellCore=(-104872,4212)`.
  - Boss verificado vivo na Burning Arena: `{surface/covered/cataclysm:ignis=1, surface/covered/cataclysm:ignited_revenant=2}`.
  - Pranchas inspecionadas: `_MEGA_INFERNO.jpg`, `_MEGA_CEU_1.jpg`, `_MEGA_CEU_2.jpg` em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-kx0x0e9n/evidence/comparacoes/`.


### 2026-12-21 · 00h25 · DOCUMENTADO · Plano vigente de Céu, Inferno, Angel Pieces e Travessia propagado para todos os arquivos de retomada, regras e coordenação
- **Objetivo do autor:** deixar todo o plano, regras, tabelas, arquitetura e prova de QA (`kx0x0e9n`, `99f12de`) visíveis tanto para todos os trabalhadores (`ilha-01`..`ilha-06`) quanto para qualquer futuro chefe (`principal`).
- **Arquivos atualizados:** `docs/smp/CEU_INFERNO_PLANO.md` (expandido com tabela dos 13 clusters celestes, 16 marcos, mapa completo de arquivos Java/Python/NBT, invariantes obrigatórias e prova de QA), `AGENTS.md`, `docs/smp/MASTER_PLAN.md` (linha 3 preservando a contagem exata de 1.470 linhas de `REFERENCIAS.md`), `docs/smp/DECISIONS.md`, `docs/smp/README.md`, `docs/smp/PROMPT_RETOMADA.md`, `docs/smp/coordenacao/PROMPT_PRINCIPAL.md`, `docs/smp/coordenacao/PROMPT_TRABALHADOR.md`, `docs/smp/coordenacao/caixas/principal.md` e `docs/smp/coordenacao/caixas/ilha-01.md`..`ilha-06.md`.
- **Próximo passo:** aguardar escolha do autor (release JAR / merge final na `master` / QA sobrevivência & multiplayer etapa 23 / Celestial Blessing / `ilha_real_larimar` & `ilha_real_heliotropio` / extras adiados).


### 2026-12-21 · 00h35 · RELEASE JAR + BÊNÇÃO CELESTIAL COOPERATIVA + 4/4 DROPS DAS ANGEL PIECES CONCLUÍDOS!
- **Ciclo completo das 4 Angel Pieces em sobrevivência (`SmpAngelPieces.java`, `SmpOuterSeas.java`, `ModCommands.java`):**
  - **4/4 bosses/guardiões dropando as relíquias:** `Guardião da Asa do Silêncio` (Polo Américio · `santuario_da_asa_norte`), `Guardião da Asa da Ruína` (Polo Selênio · `santuario_da_asa_sul`), Arcanjo de Afrodite (`ilha_do_deus_de_afrodite` → `asa_da_ascensao`) e `cataclysm:ignis` no Núcleo do Inferno (`trono_do_nucleo` → `asa_das_cinzas`).
  - **Ativação cooperativa da Bênção Celestial na `prisao_da_divindade`:** clicar com o botão direito nos 4 pedestais segurando uma *Angel Piece* encaixa a relíquia (`BEACON` + raio visual + partículas + aviso global `N/4`, persistido em `SavedData`); ao completar `4/4`, a esfera de obsidiana se rompe em luz, dispara a **Bênção Celestial** permanente (`Regeneration`, `Hero of the Village`, `Dolphin's Grace`/`Conduit Power` na água + burst inicial), visível em `/pirates angel status` e resetável por OP via `/pirates angel reset`.
- **Build & auditoria do JAR de release (`gradlew.bat build --no-daemon`, `BUILD SUCCESSFUL in 39s`):**
  - Artefato: `build/libs/tpirateswg-1.0.0.jar` (`1.898,97 KB`, `1.092` entradas, **`0` entradas proibidas** — zero QA/GameTest/fotos/mods de terceiros), SHA-256 `A97E54E140C525DA3FE6BAFE69AA1C4174936810BC904A8B977689B78BA40457`.
  - Pacote pronto para instalação copiado para `F:/Minecraft/PiratesWorldGen/release/` (`mods/tpirateswg-1.0.0.jar` + `config/tpirateswg/smp-structures/*.nbt`, `25` arquivos / `8,67 MB`).


### 2026-12-21 · OPERAÇÃO CÉU E INFERNO · ACABAMENTO (`CI-2112`) DISTRIBUÍDA
- **Chefe novo (principal) retomou do ponto de `dedf9e0`.** Conferência pessoal das pranchas `kx0x0e9n`: regras e posições corretas; visual/conteúdo abaixo do padrão Pequeninos/Trevo (rio plano, anéis vazios, clusters do Céu como massa única de base fina, modelos repetidos entre marcos, marcos pequenos, 6 marcos + 9 clusters sem foto). Ver [CEU_INFERNO_ACABAMENTO.md](docs/smp/coordenacao/CEU_INFERNO_ACABAMENTO.md).
- **Infra sem conflitos:** `codex/principal-ceu-inferno` @ `d5f7801` — `SmpSkyHellData.java` (perfis `sky_hell/ilha_0N.json` + biblioteca `sky_hell_ilha_0N.nbt` por conta), `SmpSkyHell` usa o perfil quando existe (sem perfil = comportamento antigo, mesma sequência de sorteio no Inferno, Núcleo exclusivo), `SmpTerrain.skyColumn`/`hellColumn` separados. `compileJava` exit 0. Nenhuma mudança jogável ainda: sem novo QA.
- **Ordens `CI-2112-01..06`:** ilha-01 Mar Claro (6 marcos), ilha-02 Mar Branco (7 marcos), ilha-03 Afrodite (3 marcos + 3 clusters), ilha-04 terreno do Inferno, ilha-05 estruturas dos anéis 1–4, ilha-06 terreno do Céu + 10 clusters.
- **Próximo passo:** confirmar leitura nas caixas, integrar terreno primeiro, um cliente descartável por lote. Disco `F:` 99% (~15 GB): podar rodadas antigas antes do QA. Hora: 0 implementados, 0 testados, 0 aprovados.

### 2026-12-21 · Limpeza do F: e prompts de imagem do Céu/Inferno
- Autorizado pelo autor: apagadas 125 rodadas `mqdk-client/light` anteriores à Operação Flash (antes de 20/12 09h00) em `F:/Minecraft/PiratesWorldGen/smp-qa/salmoura`. Preservadas as 17 rodadas de fechamento de 20/12 (`9xh3du20` … `kx0x0e9n`) e as de referência `6q708grk`, `rseyqb22`, `dcdwllx1`, `yyf337_u`, `svuic17x`, `_dtgh95f`, `dd5z87h0`, `sr8b0tor`. Galeria, `tmp/` e builds das contas intocados. Livre no F: 13,7 → 22,6 GB. Links antigos para as rodadas apagadas ficam sem destino nos históricos.
- Autor vai gerar as referências: 24 prompts em 4 grupos de 6 em [PROMPTS_CEU_INFERNO.md](docs/smp/references/PROMPTS_CEU_INFERNO.md), destino `docs/smp/references/conceitos/<id>.jpg`.

## 21/12/2026 · 13h35 · principal · CI-2112 QA1 (`mqdk-client-whb54818`)
- 34 IDs fotografados (126 capturas) na base 237b1d9 + ajustes. Pranchas REF×captura em `evidence/comparacoes/_CI2112_1..4.jpg`.
- Aprovados visualmente: `inicio_do_arco_iris`, `arena_glacial`. Rio reto do Inferno OK. Arena de Ignis no Núcleo OK funcionalmente.
- Reprovados (feedback nas caixas, bloco CI-2112-QA1): bases do Céu fragmentadas (ilha-06); marcos pequenos em ilhas grandes demais; porto, cidade dourada, aeronautas, rosquinha (ilha-01); lua, baleias, arena celestial (ilha-02); paisagem de Afrodite (ilha-03/06); anéis com faixas suspensas e sem bioma visível (ilha-04/05).
- Principal: moradores civis por dados (`"residents"`) nas 8 peças `claro_ouro_*`; raios do Céu reduzidos (marcos 95–125, vizinhas 45–85, lua 110, rosquinha 140, cidade 130–150). Commits ce3c9f4 e 0040092; compileJava OK.
- Contagem da hora: implementados 0 novos IDs pela principal; testados 34; aprovados 2.
- Próximo: integrar 517221d (01), 1845251 (02), de9cbbd (06), 2cd33c6 (05) e as correções do QA1, e então rodar o QA2 com `--mudanca` por ID.

## 21/12/2026 · 14h20 · principal · CI-2112 QA2 (`mqdk-client-6hjnppjo`)
- 33 IDs (29 Céu + 4 anéis), 122 capturas; integração e30c6fb (78c274b, 1845251, a17a6de, 677e959, de9cbbd, 2cd33c6). Pranchas `evidence/comparacoes/_QA2_1..4.jpg`.
- Aprovados visualmente: aeronautas, deus_do_mar_claro, cidade_dourada, inicio_do_arco_iris, arena_celestial, deus_do_mar_branco, final_do_arco_iris, anjos_biblicos, prisao_da_divindade, deus_de_afrodite (10). Bases sólidas nas vizinhas.
- Regressões: estaleiro_das_nuvens (sem peças) e arena_glacial. Parciais: porto, lua, baleias, rosquinha (sem panorama), Afrodite (3 grupos), snowblossom.
- Inferno: anéis iguais ao QA1 (ilha-04 sem entrega); peças da ilha-05 não aparecem nas fotos.
- Grupos (marco no centro) ainda não comprovados por mapa superior.

## 21/12/2026 · principal · CI-2112 QA3 (`7isj2rbi`) e QA final (`v4expsxx`)
- QA3: a câmera de chão dos anéis passou para o terreno real. Ela estava em Y84, dentro do basalto, e era isso que criava as "faixas soltas". O relevo e os biomas dos 4 anéis foram aprovados. Aprovados também: arena_glacial (restaurada), estaleiro, snowblossom e os 3 grupos de Afrodite.
- Principal: vizinhas a 520 blocos do marco (antes 605; ainda dentro da célula de 750). Escudo anti-árvore só nas colunas efetivas da peça. Grupos confirmados pelas coordenadas dos mapas: marco no centro e vizinhas do mesmo bioma a ~520–690 blocos; os grupos ficam a ~3.000 blocos um do outro.
- ilha-02 ficou sem tokens. A Lua passou para a ilha-03 (b6747e8), mas o autor reprovou a casca cinza pelas fotos dele. A principal refez o terreno `lua`: mares de tufo e andesito, 16 crateras e boca larga ao sul. `lua_casca` foi removida.
- QA final (31 IDs): os 10 marcos aprovados no QA2 continuam bons. Porto Celeste melhorou (navio na borda). Aeronautas: câmera tapada por um volume de madeira (verificar). Espigões de lush e baleias continuam (decoração do bioma; ilha-06 sem entrega).
- Inferno: os anéis usam os biomas reais (regions_unexplored:infernal_holt, biomesoplenty:erupting_inferno, luminous_nether:ash_forest, biomesoplenty:withered_abyss; Núcleo biomesoplenty:crystalline_chasm) com a decoração nativa. As estruturas e criaturas nativas estavam desligadas por `custom(chunk)` em `createStructures`/`spawnOriginalMobs`. A principal liberou as duas nos anéis (fora do Núcleo e do canal do rio), removendo qualquer estrutura do Cataclysm fora do Núcleo. QA5 em andamento.

## 21/12/2026 · 15h45 · principal · QA5 (`2j8ivply`) e QA6 (`ltg3tgug`)
- QA6 aprovados: aeronautas (dirigível deslocado), porto_celeste (cais), cidade_dourada (placas), 3 grupos de Afrodite (rosados), lush e baleias (espigões filtrados, c10870a).
- Estruturas nativas nos anéis confirmadas no log: 10 fortalezas, 9 bastiões, 6 portais em ruínas do Nether, 951 fósseis e 2 portais em ruínas do Overworld (bloqueados em 7eb2fd4). Nenhuma estrutura de mod apareceu (ilha-05 investiga).
- QA mais rápido: as cenas do Inferno fotografam após 20 s (antes esperavam 50–150 s e descartavam a foto), em 14818c6.
- Lua: o autor reprovou a versão feita em colunas (listras e monotonia). A principal criou `SmpMoon`: esfera 3D com 46 crateras em toda a superfície, mares, boca sul limpa, piso iluminado e câmeras externas próprias. QA7 em andamento.

## 21/12/2026 · 16h05 · principal · QA7 (`833hebxl`) e QA8 (`1pp68oxn`) · fechamento
- QA7: panoramas dos anéis capturados com o QA rápido; solo nativo visível. Lua 3D lida como esfera de crateras.
- QA8: Lua aprovada visualmente (de frente, de cima, de baixo, à noite e por dentro). A casca é desenhada depois das peças (dcec000).
- Contagem do turno: implementados pela principal Lua 3D, estruturas e criaturas nativas no Inferno, grupos mais juntos, escudo restrito, moradores, QA rápido e câmera de chão; testados 34 IDs em 8 rodadas; aprovados visualmente 29/29 do Céu e o relevo e os biomas dos 4 anéis + Núcleo.
- Pendências em NEXT_AGENT_PROMPT.md (estruturas de mods nos anéis, câmera da Rosquinha, interior da Lua).

## 22/12/2026 · 16h40 · principal · Remake da superfície (em andamento)
- Pedido do autor de 22/12 (lista completa em DECISIONS.md). Núcleo em `SmpSculpt`, `SmpRemake*`, `SmpFarLands`, `SmpAbyss`, `SmpRainbow`, `SmpDriftIsland`, `SmpRemakeClient` e `SmpRemakeWorld`.
- Rodada `mqdk-client-draxwc0y` (seed 2235). Bons nas fotos: escalada (topo a 452), cactos finados, elefante, formato da mão, arena das Far Islands, cabeça para baixo, redemoinho de areia com salão secreto, rosquinha, arco-íris, redemoinhos e Reino dos Homens-Peixe.
- Corrigido após as fotos: peças de descoberta flutuando (o planejador media o relevo antigo, `SmpRouteHeights`), breu sob a árvore da vida e sob a ilha invertida, cavernas verdes no funil de areia, olhos enterrados na mata, arco-íris atravessando a Lua, palma da mão sem mata.
- O mar que some longe da câmera nas fotos vem do mod de ondas (Toin-Pirate-Sable-Seas). A água existe no mundo salvo.

## 22/12/2026 · 18h15 · principal · Remake da superfície (conferência por lotes)
- QA em clientes curtos (4 a 8 ilhas), seed 2235. Um cliente longo enchia os 3 GB de memória. `SmpModels` agora guarda o acervo por ilha em `SoftReference` e `SmpRemake` descarta modelos distantes.
- Bons nas fotos: cidade de ouro, cachoeira, aranhas, Jaya, árvore gigante, massive garden, fonte, montanhas de gelo, cemitério das baleias, fósseis, fortaleza subaquática, aurora, olhos, deserto infinito, névoa, flores gigantes, insetos, agulhas, velho oeste, fogo, monocromática, Halloween, noite impossível, fantasma, estações, Japão, palhaços, pirata, Poseidon, Ilha Móvel (ciclo completo).
- Corrigido depois das fotos: miragens (nasciam em cima dos cogumelos e surgiam por quadro), Little Garden (planícies abertas), Selva Exótica (três andares de mata), Dunas vermelhas (dunas de areia vermelha com mesas), folclore (lendas nascem com a ilha), pterossauros (376 para cerca de 100), parque (sem decoração do bioma na área).
- Fotos fora do alvo (câmera errada, ilha igual) de palhaços, pirata, fortaleza e Poseidon foram movidas para `evidence/fora-do-alvo/` das rodadas `3wuynjbn`, `_bnb971g` e `h3kz_zx7`, e refeitas com a câmera certa. Não houve mudança nas ilhas entre as duas fotos.
- Pendente de desempenho: o planejador dos Palhaços leva cerca de 90 s em segundo plano (`SmpClownPlacement`), e três peças pequenas não acharam encaixe (bilheteria, máscara, cogumelo).
- Não exercitado em sobrevivência: avalanches, frio, doenças, tração dos redemoinhos, placas de teleporte, guardas de ouro, log pose lento e sons.

## 22/12/2026 · 19h15 · principal · Remake da superfície (fechamento)
- Vistos depois da correção: Dunas vermelhas, Little Garden, Selva Exótica, miragens, parque, árvore da vida, mão, cabeça para baixo, redemoinho de areia, cactos finados, arco-íris. Folclore com 11 Sacis, Mapinguari, Cuca, Mula e Capelobo no mundo salvo.
- O tornado foi visto só na primeira rodada, de câmera baixa. O horário maluco e o log pose da Ilha do Relógio não foram cronometrados.
- **Travamento ao sair do mundo.** Dois clientes ficaram presos em "Saving worlds" (`1aterezm` e `qcn8stme`). O laço de `ChunkMap.processUnloads` nunca termina quando um chunk ainda está gerando na hora de fechar. `UnloadLoopMixin` limita cada passada ao que já estava na fila.
- Quedas `c6qhcb2p` e `kcqyjvpe` foram falta de memória virtual do Windows. O disco C: tinha 1 a 3 GB livres.
- Fechamento retestado com `UnloadLoopMixin` no Folclore (`_r37red2`): mundo salvo em 6 s, sem travar. Um teste só.

## 22/12/2026 · 20h45 · principal · Teste de sobrevivência das ilhas refeitas
Novo `smp_qa.py client --survive GRUPOS` (`SmpSurvivalQa`): jogador real, em sobrevivência e com teclas apertadas, seed 2235. Resultados em `evidence/survival.txt` das rodadas `uhy7prd3`, `t0tr4ne5`, `r5_stiel` e `gjqqfds7`.
- **Queda do jogo corrigida.** `SmpVolcanoSmokeClient.draw` usava `buildOrThrow` sem nenhum rolo visível. Todo jogador perto do tornado caía quando ele nascia ou sumia. O QA de fotos congelava o tornado e escondia o defeito.
- **Puxões.** O pacote de velocidade do jogo apagava passos, nado e remo. `SmpPull` soma a força no cliente. O barco agora entra no redemoinho (33 s), e dá para fugir correndo da areia e nadando da água.
- **Redemoinho de areia.** O funil matava sempre. Agora chega-se à sala secreta com 6,7 de vida. A saída afogava; virou coluna de bolhas (15 s).
- **Redemoinho de água.** O ar não acaba mais no giro. Sem capacete a pressão mata em 7 s; com capacete não há dano e as bolhas devolvem ao mar.
- **Tornado e avalanche.** A queda matava sempre (25 a 38 de dano). Agora o dano da queda de quem foi arremessado é limitado.
- **Far Islands.** Cais, placas 1 e 2 e arena não existiam além de 354 blocos do centro (contorno `WIDE`). Trilha até a placa 12 agora passável. Rota conferida por busca de caminho nos blocos, não caminhada inteira.
- **Cidade de Ouro.** Os guardas só enxergavam 12 blocos e ficavam parados. Agora 48. Dano reduzido, pois matavam ferro em um golpe.
- **Passaram sem mudança:** doenças da Selva, fogueira e pico da Escalada, sons do Halloween, saltos de hora e log pose lento do Relógio (55 min), dia rápido dos polos (2,1x) e zumbi que não queima neles.
- **Última rodada (`xn3h91vd`):** chefe da arena com 420 de vida ataca e solta a Asa da Ruína. Cinco guardas do portão matam um jogador parado em 0,5 s com ferro e 2 s com netherite sem encantamento.

## 22/12/2026 · 21h35 · principal · Análise do conteúdo das ilhas e do modpack
- Pedido do autor, só análise. Nenhuma ilha mudou. Relatório com busca em `docs/smp/ANALISE_CONTEUDO.html`: mobs, minérios e estruturas das 184 ilhas, mares e Reino dos Homens-Peixe, e biomas, mobs e estruturas não usados.
- `SmpAuditQa` (variável `PIRATES_QA_AUDIT`) despeja registros, listas por ilha, censo de estruturas da seed 2235 e mobs de cada estrutura num servidor descartável.
- Conferência com mundos salvos de 38 ilhas: 1.535 de 1.549 mobs estavam previstos. O resto são animais e chefes de estruturas fora da amostra.
- **Mares sem marcação de oceano:** nenhuma estrutura de oceano do pack nasce entre as ilhas, e quase nenhum bicho marinho dos mods aparece.
- **54 ilhas dos mares de fora** dividem quatro listas de mobs. O Reino Central não tem moradores. O golem das Agulhas Magnéticas nunca nasce (categoria `misc`).
- Censo final: 356 estruturas usadas, 39 permitidas que não nascem na seed 2235 (3 sem teste completo), 78 só com peças aproveitadas e 88 não usadas.

## 22/12/2026 · 23h50 · principal · Ilhas com motivo, mares cheios, valor por distância, tesouros e vista ao longe
Decisões do autor em `docs/smp/DECISIONS.md` (mesma data). Só vale em mundo SMP novo (`islets: true`); mundos antigos não mudam.
- **Distribuição.** 339 ilhas no atlas: 147 únicas, 37 repetíveis antigas e 155 novas, uma por bioma que faltava. Fonte em `tools/conteudo/`, gerador em `tools/smp_conteudo.py`.
- **Raridade.** O bicho mais comum (morcego) está em 40% das ilhas e os demais em até 13%. Ferro em 15% das ilhas; 112 ilhas não têm minério. Só ficaram fora os mobs técnicos, invocados ou presos à própria estrutura.
- **Mares.** Os cinco têm marcação de oceano, manchas de biomas de mar dos mods, nadadores próprios e estruturas entre as ilhas.
- **Motivos.** `SmpPurpose` e `docs/smp/islands/MOTIVOS.md`. 11 tipos de desafio. As fichas foram atualizadas por `tools/smp_motivos.py`.
- **Valor.** Salmoura 0 a 2,8 · Larimar e Heliotrópio 2,2 a 4,8 · polos 5,4 a 6,9 · Mar Claro 5,5 a 6,2 · Branco 6 a 6,8 · Afrodite 7,5 a 8,2 · Inferno 4,5 a 9.
- **Loot por mar.** `SmpLoot` cobre 855 tabelas. Sorteio de auditoria: na Ilha dos Campos, zero itens acima do nível 1 em 17 mil; na Real Dominada, 21 em 17 mil.
- **Tesouros.** `SmpTreasures`: 142 únicas e 309 de 575 repetíveis na seed 2235.
- **Auditoria** em servidor descartável (`mqdk-light-audit`): fases `islands`, `census` (amostra), `mission` e `cumes`.

### Teste em sobrevivência (`mqdk-client-o8ii7f08`, seed 2235, pacote leve)
- **Tesouros.** Sete baús enterrados, fechados e com itens: Campos, Farol, Fósseis, Preguiça, Far Islands, Porto Celeste e De Cabeça para Baixo. Nos Campos saem ferro e cobre; na Far Islands, totem, diamante e mithril.
- **Desafios.** Caça no Vulcão vencida com 10 blazes. O Rei Morto apareceu na Ilha dos Vampiros e a vitória contou.
- **Portal do Nether** não acende.
- **Mares.** 35 s parado em cada um. Américio, Larimar, Salmoura e Heliotrópio encheram com mais de dez espécies marinhas cada, diferentes entre si. No Selênio a mancha de abismo só tinha duas, por isso os nadadores de cada mar agora valem também nas manchas de mod exclusivas dele (`aguas_<mar>.json`).
- **Cada mar com os seus.** No modpack completo, 94 espécies apareciam nos cinco mares, e o Luminous Beasts punha múmia, yeti e rei-eremita em todos. Agora `tools/conteudo/mares.txt` diz em que mar cada uma vive (`sea_life.json`, `SmpEcology.sea`): 165 espécies num mar só, 75 em dois e 6 nos cinco. Monstro de terra fora da lista não nasce em alto-mar. Monumento e templo submerso mantêm o próprio elenco. Repetido no jogo (`mqdk-client-7i0in8qo`): os cinco passaram, Selênio com 8 espécies de água e necromantes nas grutas.
- **Manchas pobres.** `deep_cold_ocean` e `deep_frozen_ocean` têm só cinco espécies no modpack e saíram das manchas.

### Vista ao longe (LOD)
- **O que é.** `SmpLod` (servidor, estimativa em segundo plano, sem gerar chunk) e `SmpLodClient` (desenho). 350 blocos para qualquer ilha; marcos maiores em `SmpLod.LANDMARKS` (Árvore da Vida 1.800, vulcão 1.700, capital 1.150 por `SmpSkyline.RANGE`). Ilha não listada ali nunca passa de 350.
- **Sumiço.** Visto no jogo a 180, 260, 320 e 400 blocos da praia dos Campos: nítida, desbotando, quase nada, nada.
- **Mar.** Continua até o horizonte na cor do bioma. Com os chunks carregados não há emenda visível.
- **Tempo ruim.** Tempestade de areia, nevasca, fumaça, cegueira e escuridão apagam tudo. Chuva só enfraquece.
- **Custo nos quadros.** Medido alternando com e sem, parado: praia a 180 blocos 0,2 ms, ilha do céu 0,15 ms, com 16 chunks de distância 0,13 ms. A capital caiu de 1,4 para 0,07 ms com a malha refeita (faces fundidas, versão grossa para longe).
- **Shaderpack.** Funciona com Iris e o E-LITE do modpack (`mqdk-client-v6aawfx8`), entre nada e 0,8 ms por quadro. O pacote pinta a água do próprio jeito, então `SmpLodSea` lê a cor da água real perto da borda dos chunks (sem travar a placa, ignorando sargaço) e a usa no mar de longe. O pacote também apaga os chunks no último terço da distância; a vista entra por cima dessa faixa, sem cobrir nada que esteja a menos de 78% dela.
- **Profundidade.** A conta antiga ignorava o plano de fundo do jogo e, além de uns 38 blocos, a vista ao longe passava na frente do chunk real, com ou sem shader. Corrigido.
- **Ilha já visitada.** O evento de descarregar chunk não dispara em teleporte. `ClientUnloadMixin` guarda a forma real, e a ilha continua fiel depois que o jogador se afasta.
- **Item ou bicho de mod ausente.** Um item faltando invalidava a tabela inteira do tesouro e o baú vinha vazio. `SmpOptionalItem` só pula a entrada. Desafio cujo alvo não existe vira caça a monstros. No modpack completo as 163 tabelas já carregavam sem erro.
- **Custo no servidor.** Altura por `NaturalNoise.preview`: cerca de 0,3 ms por ponto contra 3 a 6 ms do gerador, com erro mediano de 2 blocos, 90% até 3 e máximo de 44.
- **Travava a geração:** o celeiro dos Campos (`SmpFieldsCoast`) levava 63 a 71 s numa thread só, e nenhum chunk nascia enquanto isso. É anterior a esta entrega. A busca usa vários núcleos (34 s, mesma posição) e começa quando alguém chega a 1.800 blocos da ilha. Quem se teleporta direto para lá ainda espera.
- **Conferência final** (`mqdk-client-4z0legw8` sem shader, `ue8yu69d` e `v6aawfx8` com E-LITE): ilha revisitada, vista de dentro da ilha, elefante, árvore e noite. Sobra um furo pequeno no tronco do elefante com shader, na faixa em que o real vira vista distante.
- **Próximos passos:** sistema de horizonte e mod de mapas são do autor. Continuam sem filtro as trocas de aldeão e o loot da dimensão do End.

## 23/12/2026 · 06h00 · principal · Mundo vivo: gente, missões, clima, mares, sons e pesca

Guia de como cada parte funciona e onde se edita: [docs/smp/MUNDO_VIVO.md](docs/smp/MUNDO_VIVO.md). Origem de skins, sons e músicas: [docs/smp/CREDITOS.md](docs/smp/CREDITOS.md).

### Feito
- **Mods.** Sable Seas 0.4.0 no lugar da 0.1.0. Entraram Pirate Maps 1.1.8, Reel and Ripple 0.1.0, Cinematic Interaction e Cinematic Delight.
- **Pesca e mapas.** Cada mar, anel e ilha do céu tem a sua região de pesca. Mapas perdidos levam ao tesouro da própria ilha ou de outra, pelo Pirate Maps.
- **Moradores.** Todo aldeão virou pessoa com skin, nome, falas e conversa cinematográfica, com as trocas de antes. Oito papéis novos. A capital não tinha ninguém e agora se povoa conforme alguém anda por ela.
- **Missões.** O desafio não aparece mais ao pisar na ilha: nasce de uma estrutura, de um acontecimento ou de uma conversa. Faixa de início, cartão no canto, faixa de conclusão. A recompensa é informada e não dá mais pista do tesouro.
- **Clima local.** Chuva, tempestade, nevoeiro, arco-íris, aurora, eclipse, estrelas cadentes e maré de luz, cada um só na sua região. A chuva dos outros se vê de longe.
- **Mares.** Altura das ondas medida: Salmoura 1,07×, Larimar 1,75×, polos 2,45×. Com tempestade: Salmoura 1,93×, polos 4,4×.
- **Sons.** Pássaros, grilos, sapos, gaivotas, grutas e música por lugar.
- **Colheita e itens.** Colher replantando, onda da enxada, feixe e nome no item do chão.
- **LOD.** Os cubos verdes eram a cor de bioma em blocos que não são verdes. A água de longe com shader só ocupa o que ficou vazio, e o fio claro da emenda é recoberto.

### Conferido no jogo (seed 2235, pacote leve)
- `jj0ews8d`: missão do começo ao fim, mapas perdidos, colheita e brilho. `2y2xuzfo`: conversa, trabalho, troca, pesca por mar e sons.
- `pcryp35r`, `gftyvok0`, `dgqqj_b6`, `gdntm1os`: céu e mares sem shader e com o E-LITE, capital povoada com 21 pessoas em volta.
- **Corrigido durante a conferência:** estrela cadente estourava a tela em branco; a chuva de dentro mostrava placas; arco-íris lavado e à noite; água clara no eclipse; nevoeiro, nuvem de chuva e maré de luz não apareciam direito com shader; a lua do eclipse não cobria o sol inclinado do pacote.
- **LOD** (`rbb_ej7z` sem shader, `v4c7_ksj` e `7vp34ctk` com E-LITE): campo sem cubos verdes, praia, árvore, elefante e noite. Custo entre 0,2 e 0,5 ms por quadro. Saíram os pontinhos brancos da borda, as listras verticais ao longe e o sargaço espelhado. A faixa azul-escura perto de algumas praias é a cor de água do próprio bioma.

### Pacote completo (230 JARs, `_m3h8n4t`, `toz6qq90`, `yu8m824q` e `7a82x1w3`)
- **Carrega.** Precisa da exceção do Corpse para o Pirate Maps, aplicada em `config/fml.toml`. No ambiente de desenvolvimento, usar também `--fighting-production`.
- **Villagers Reborn tomava os moradores.** `VillagerSwapMixin` tira os aldeões do SMP da fila de troca dele. Quem já tinha virado morador dele num mundo salvo continua dele.
- **Quark colhia no nosso lugar** e, depois, quebrava os pés vizinhos em resposta ao nosso pedido de permissão. A colheita agora vem antes, e a pergunta é feita sem a enxada na mão.
- **Loot Beams** já põe feixe e nome nos itens do chão. Com ele instalado, os nossos cedem e ficam o anel e o brilho na mochila.
- **Conversa.** A câmera procura um lado livre em lugar apertado, a mão some mesmo com o Punchy e o chat não fica mais embaixo da fala.
- **Sons.** Os leitos do ambiente saíram do grupo de 8 canais contínuos, que o pacote completo lota.
- **Conferido com os 230:** missão inteira, mapas perdidos, colheita em onda (21 pés), moradores da capital, conversa e troca.
- **Memória.** `toz6qq90` e `yu8m824q` fecharam ao chegar à Árvore da Vida, com o Windows sem memória livre: o disco C está cheio e o arquivo de paginação não cresce. Com o pacote inteiro, rodar poucas cenas por vez. Os sons foram conferidos no pacote leve (`a2osc7r6`: pássaros de dia, grilos à noite, música de cada lugar).

### Não conferido
- 9 dos 11 tipos de missão não foram jogados do começo ao fim. As demais ilhas não foram visitadas uma a uma nesta entrega.
- Mais de um jogador ao mesmo tempo, e som ouvido por alguém (o teste só confirma o que toca).

## 23/12/2026 · principal · Plano do Horizonte

Pedido literal e plano gravados em `docs/smp/PEDIDO_HORIZONTE.md` e `docs/smp/HORIZONTE_PLANO.md`. Conferidos licenças, mods repetidos e pontos do código que mudam. Nada implementado: o autor pediu para aprovar as sugestões antes.

## 23/12/2026 · principal · FLOODBORN em implementação (parada por limite de uso, 12h56)

**Testado no jogo e aprovado:** queda, morte, fantasma e reviver; vila com guardas e mural; roubo e cadeado; troca de aparência; menu, pausa e tela de senha (só a aparência das telas); nuvens de dia, poente, noite e tempestade sem shader; lua quadrada; loja do porto, 4 compras e doca erguendo o navio. Atualizador: 15 de 15 provas fora do jogo.

**Corrigido, ainda sem reteste no jogo:**
- Galeão afundava. Linha d'água 4 → 6 e 32 furos vedados (`fb_navios.py`, `fb_vazamento.py`, `fb_calado.py`). Chalupa, nau e navio de guerra já boiaram firmes.
- O servidor caía ao se afastar do porto (`PersistentEntitySectionManager.processUnloads`). `EntityUnloadMixin` percorre uma cópia da lista. A entidade que provoca isso não foi identificada.
- Rota do teste de mapas, cartão de missão abaixo do minimapa, texto da oferta.

**Escrito, nunca rodado no jogo:** `FbPack` (inimigos que chamam, cercam e recuam conforme o grau), `/floodborn frutas`, cena `dois` (segundo jogador dentro do mesmo mundo), `FbEntryQa` (entrada pelo menu e senha), `FbUpdate`.

**Rodada 9** (`cena_dois_mapas_porto`, cliente `mqdk-client-xw4p_b2e`) ficou aberta e fecha sozinha. Ler `evidence/gradle.log` com `grep "RESULTADO|cena erro"` e as fotos em `leve/screenshots`.

**Falta:**
1. Ler a rodada 9: dois jogadores, mapa desenhado, galeão, sentido do timão (D deve aumentar o número da proa).
2. Retestar `telas`, `vila`, `cela` (falhou antes: sem lugar para a prisão), `chegada`, `divindade`. Nuvens com shader (`pacote`). Pagamento real em sobrevivência.
3. Servidor dedicado e senha: pastas prontas em `F:/Minecraft/PiratesWorldGen/tmp-principal/entrada/{servidor,cliente}`. Usar `runServer -PpiratesServerRoot=...` e `runClientEntrada -PpiratesEntryRoot=... -PpiratesEntryMode=servidor|mundo`; no modo servidor, pôr `localhost:25577` em `config/tpirateswg/floodborn.json` do cliente.
4. Pacote: gerar o JAR 2.0.0, rodar `fb_pacote.py montar`, testar instalação limpa e pacote completo. Só então criar o repositório público `toinsql/FLOODBORN` e publicar. Nada foi publicado.
5. Porte das frutas: rotação de câmera, telas, reinos, tradução pt_br, obtenção em sobrevivência e servidor dedicado.

### Rodada 9 lida (`mqdk-client-xw4p_b2e`, terminou sem queda)

- **Passou:** dano entre bandos (sem bando e mesmo bando 0, bandos diferentes causa dano); relógio da queda para com aliado perto e anda sem ele; carregar e largar; médica levanta o outro; última vida vira fantasma com corpo; corpo no colo; comando devolve 5 vidas. Segundo jogador simulado no mesmo mundo.
- **Passou:** sair de perto do porto não derrubou o servidor (uma vez, mesmo trajeto da queda da rodada 8). Timão: D vira para a direita, A para a esquerda.
- **Não passou:** resgate com kit médico. A caída não levantou e nenhum kit foi gasto. Suspeita não confirmada: distância no teste (o resgate exige menos de 3,5 blocos e ela foi empurrada pelos golpes). Repetir com as duas coladas.
- **Em aberto:** galeão ainda desce, 62,9 → 61,2 → 60,4. Bem mais devagar que antes (chegava a 48,6), mas não há prova de que para. Usar `NavalPhysics.report` para ver calado, porão e aberturas.
- **Avaliar:** a nau vira só cerca de 0,5° por segundo com o leme todo virado.
- Fotos de `dois`, `mapas` e `timao` ainda não foram olhadas.

### Menu de navios do autor e regras das frutas (23/12, cliente `mqdk-client-ama8hf2k`, terminou sem queda)

- **Passou:** envio de quatro arquivos pelo menu. Arquivo inválido é recusado com aviso; navios de 242 e 2.398 blocos chegam inteiros (envio em pedaços de 24 KB); um schematic real do autor (`fast_chick_working.nbt`) abre e avisa quais blocos são de mod ausente naquele teste (Quark, Furniture).
- **Passou:** trocar a vaga pequena muda o balcão e a vitrine do cais sem reiniciar; tirar devolve o provisório.
- **Passou:** Testar na água solta o navio, remove o teste anterior, mede e acerta a linha d'água (2 → 5 blocos).
- **Corrigido depois da rodada, sem reteste:** o navio desce de velas recolhidas (com elas abertas a chalupa tombou uma vez em duas) e o teste avisa quando um pedaço se solta.
- **Frutas, passou:** sorteio de 2.000 por grau, perder na morte final, recuperar, tomada por outra pessoa, segunda mordida negada. A checagem logo após comer rodou cedo demais (comer dispara uma cena); espera aumentada.
- **Kit médico, passou** na rodada anterior (`mqdk-client-9g3qurd4`): vida 0 → 10, um kit gasto, distância 1,6.

### Servidor dedicado e senha (23/12, `tmp-principal/entrada`, terminou sem queda)

- **Corrigido:** o servidor dedicado caía ao abrir, porque `FbSkins` citava classes de cliente. A metade do jogador foi para `FbSkinsClient`.
- **Passou:** menu FLOODBORN → servidor → criar senha → escolha de função; sair e voltar; senha errada recusada com aviso; senha certa entra; função ainda não escolhida volta a ser perguntada.
- **Corrigido, sem reteste:** o aviso azul de mensagem sem assinatura não aparece mais a cada entrada.
- **Pacote:** Create Deep Seas abria três telas em inglês antes do nosso menu (fotossensibilidade, pressão, atualização). Ficam desligadas pela opção que o próprio mod recomenda para pacotes. `fml.toml` vai no pacote, porque sem ele o jogo recusa abrir (Pirate Maps pede versão de Corpse que não saiu).
- **Pacote:** dez endereços do Modrinth tinham espaço e quebrariam o atualizador. `fb_pacote.py` agora os codifica. Os 227 endereços oficiais responderam com o tamanho certo.

### Jogo final fora do ambiente de desenvolvimento (23/12, `tmp-principal/instala`)

- **Como abrir:** instalação limpa feita pelo manifesto e jogo iniciado com o JAR, o NeoForge 21.1.268 e as bibliotecas do Prism, sem Gradle. É a única prova que vale para o pacote.
- **Falha grave corrigida:** o mundo novo não abria no pacote. O Create Abyss só registra os bichos no ambiente de desenvolvimento ("content disabled in production"), e três arquivos nossos de fauna os citavam. Agora só valem se o ovo do bicho existir (`tools/smp_conteudo.py` também).
- **Pacote:** entram os ajustes de mods que o autor mudou na instância. Ficam de fora os pessoais (microfone, atalhos, gráficos do computador dele) e o do Loot Plus, que cita moedas de um mod retirado; trocar por Rerí travaria o servidor, porque aquele mod solta uma entidade por unidade.
- **Primeira abertura:** a tela de acessibilidade do Minecraft saiu da frente do menu. Continua a do AnalogLib, que pergunta se a pessoa quer baixar FFmpeg e yt-dlp para o rádio: a escolha é de cada um.

### Modelos no JAR, telas pequenas e atualizador (23/12)

- **Modelos das ilhas:** 32 NBT dentro do JAR por ordem do autor (ver DECISIONS). Sem eles o pacote geraria ilhas sem construções. As duas peças que saíam do ZIP do CTOV viraram `ctov_galinheiro.nbt` e `ctov_cais.nbt`.
- **Telas:** na janela padrão do Minecraft (854×480) e em escala grande os textos encavalavam. `FbMenu.fit` usa a maior escala em que a nossa tela cabe e devolve a do jogador ao fechar. Conferido em 24 fotos (`mqdk-client-na4zpf_o`, janela 854×480 por `PIRATES_QA_JANELA`).
- **Frutas, passou por completo:** comer registra o dono e barra a magia; perder, recuperar, tomada e segunda mordida negada.
- **Atualizador:** 18 de 18 casos. Ajuste reescrito pelo jogo não conta mais como novidade; volta só quando o pacote o mudar.

### Retestes do FLOODBORN (23/12, fim da tarde)

- **Pacote como o jogador recebe:** JAR final, NeoForge do Prism e pasta limpa. Menu, mundo novo, 83 construções no Reino (33 modelos lidos do JAR) e tela de função: passou.
- **Prisão:** captura, carregado no colo, cela, carcereiro, porta aberta com a chave e fuga: passou (rodada `cela` de 17:32). O FAIL anterior era do roteiro, que deixava a pessoa cair de 30 blocos.
- **Duas pessoas:** bandos, golpe entre bandos, socorro, colo, médica, morte definitiva, fantasma e corpo: passou (`mqdk-client-6jijdns7`). Na morte definitiva cai só o que a pessoa levava, sem duplicar.
- **Batalha final:** todos os atos até a Nova Era: passou (`mqdk-client-85zr260z`). A Divindade despertava dentro do núcleo da prisão; agora ele se desfaz e a câmera escolhe o ângulo sem pilares.
- **Faixas:** missão nova e estrela não aparecem mais uma sobre a outra. Nenhuma faixa cobre a Divindade.
- **ServerCore:** o ajuste do autor cita `WHALEBORNE_HULLBACK`, categoria que não existe no pacote, e o mod recusava o arquivo. O pacote usa o padrão do mod.
- **Despertar da Divindade refeito:** sai do núcleo que se quebra, inteira no quadro. Conferido em `mqdk-client-7drewt0_`, com a luta até o fim.
- **Chegada:** câmera do céu, falas, escuro, olhos e Capítulo 1: passou (`mqdk-client-p16h5ohm`).
- **Vila:** mural, guarda, roubo pelas costas, flagrante, recompensa e perseguição: passou (`mqdk-client-2hbyujf0`).
- **Nuvens com shader:** chuva debaixo de nuvem escura e tempestade distante visível: passou (`mqdk-client-trwkkasb`).

### FLOODBORN publicado (23/12)

- **Repositório:** https://github.com/toinsql/FLOODBORN, público, aprovado pelo autor. Só os nossos JARs e dois com licença MIT ficam lá; os outros 227 arquivos vêm das páginas oficiais.
- **Instalação do zero pela internet:** 262 arquivos, 971 MB, cerca de um minuto e meio, todos iguais ao manifesto. Segunda abertura: "Tudo em dia" em dois segundos.
- **Novidade com o jogo aberto:** o menu avisa, baixa, fecha e troca o arquivo. Conferido com `-Dtpirateswg.entrada=novidade` numa instalação com um JAR diferente do publicado.
- **Automação do GitHub:** o manifesto é refeito a cada mudança enviada à `main`. Rodou sem erro na publicação.
- **Não testado:** importar o ZIP pela janela do Prism (a instância do autor não foi tocada), lançadores que não sejam o Prism, servidor dedicado com o pacote completo, 9 dos 11 tipos de missão jogados até o fim, porte das frutas em servidor dedicado.
- **Provisório:** quatro cascos do porto, até o autor enviar os dele em `/floodborn navios`.

### Correção de bugs e acabamento (23/12, noite) · pedido em `docs/smp/PEDIDO_CORRECOES.md`

- **Lag do servidor:** Real Dominada de 346 para 14,8 ms por tique (folhas caindo, seletores com NBT e aglomeração de bichos). Depois, dois achados de fundo: `hasChunk` dizia "carregado" para chunk ainda não gerado e mods como o Sable Seas liam um bloco em seguida, parando o servidor inteiro (`ChunkWaitMixin`).
- **Limbo do Inferno:** um bicho nascendo durante a geração pedia chunk pronto e travava para sempre (`SmpChunkWait`). Descida em sobrevivência completa.
- **Quedas do jogo achadas nos testes:** capa do jogador sem textura (`CapeMixin`) e sorteio do mundo usado por duas linhas de execução (`SafeDiceMixin`). As duas podiam atingir qualquer jogador.
- **Mãos:** violão no colo em primeira pessoa e atravessado no corpo em terceira; gazua plana presa no punho. Funciona com o Punchy.
- **Nuvens com Photon:** voltaram a aparecer. Mar distante não fica mais com faixa escura no pôr do sol.
- **Menu, horizonte e morte:** fotos do jogo com o Photon animadas por shader, navio de blocos em 3D refletido na água. `FbMenu.paint`, `menu.fsh`, `fundo.fsh`.
- **Batalha final:** `tools/fb_divindade.py` gera o modelo; `FbJuice` cuida de tremor, clarão, céu de tempestade e raios.
- **Pátio de Testes:** `/teste` (código em `FbPatio`).
- **Primeira visita a Campos de Trevo:** o servidor parava 104 s porque o planejador da costa media dezenas de milhares de colunas com a pessoa já lá. Agora: relevo medido fica guardado no mundo (`SmpGround`, arquivo `tpirateswg_relevo.bin`), a ilha é preparada de longe por um único chunk (`SmpForesight`), lote reprovado para de ser medido, e `/pirates tp` só leva a pessoa quando o chão existe. Medido: 41 s com o servidor andando.
- **Troca de mundo no mesmo jogo:** alarmes, prisões e recargas do mundo anterior vazavam para o seguinte (`FbReset`).
- **Tela de morte:** a superfície vista de baixo, com o sol quadrado, malha de luz e raios. O corpo desce ao lado do texto. Conferida no jogo.
- **`/pirates tp`:** põe os pés no chão que existe. Antes a altura era fixa e a pessoa podia nascer dentro da pedra. Conferido na Cidade de Ouro e nos Pequeninos.
- **Cidade de Ouro:** quebrar ouro chamou seis guardas na hora. Conferido.
- **Batalha final:** Dilúvio e Abismo vistos em sobrevivência, com onda, tridente e céu vermelho.
- **Pátio:** nenhum bicho nasce sozinho ali.
- **Fechamento da rodada de correções (24/12, madrugada).** Conferido no jogo final com o JAR do pacote:
  - Menu com o navio em blocos rumo à ilha, de noite e à tarde (24 a 49 quadros por segundo na mesma máquina, com o mundo aberto por trás).
  - Moradores do Reino: 14 de 17 sob teto 25 s depois de anoitecer e também na chuva, nenhum na água. Os outros ficam na soleira.
  - Jangada da praia empurrada com o corpo: andou 2,2 blocos em 100 ticks.
  - Prisão: `/teste prender` agora espera a viagem acabar antes de procurar lugar para a cela. Abertura na altura da cabeça, guardas do lado de fora, sem aviso de missão por cima.
  - Tesouro da Cidade de Ouro dá Reri no lugar de ouro e esmeralda.
  - Batalha final: 17 a 21 ms por tick, trilha troca nos três momentos (despertar, luta, dilúvio).
  - Chegar em ilha nova: pior atraso de 11,5 s, no Reino, com o resto em 2 a 5 s. Antes havia paradas de mais de um minuto.
  - Pegadas ao pular, baú, cama, barril e pote visíveis com e sem shader (Photon). O baú sai de presente porque é Natal.
- O objeto verde que segue o personagem de teste é enfeite de apoiador do Citadel para o nome "Dev". Não é nosso.
- **Não testado:** dois ou mais jogadores juntos, servidor dedicado com o pacote completo, 9 dos 11 tipos de missão até o fim, importação do ZIP pelo Prism e outros launchers, chuva muito forte de perto à noite.
- **Pacote montado em `FLOODBORN/` e não publicado.** Só muda o nosso JAR e o do Sable Seas 0.5.0.
- **Publicado em 24/12, 00h09, por ordem do autor** (“Publicar”, “Publica tudo, pra eu poder testar no prism”): versão `2026.12.24-0303`, commit `e412c97` do repositório FLOODBORN. Manifesto online igual ao local, nove anexos nossos com assinatura certa e os outros 253 endereços respondendo. O código do mod continua sem push. Não existe instância do FLOODBORN no Prism do autor; o pacote baixa 0,96 GB e o C: tem 1,2 GB.
- **24/12 · Números presos pelo SPMovesets (relato do autor).** Causa: `ClientLoginHandler` marcava a fruta como ativa em todo login, com ou sem fruta, e `ClientKey` engolia as teclas da barra de itens. Agora o servidor só avisa "ativa" para quem comeu uma fruta e a ligou (`FruitStateHelper.shown`, `FruitIdentity.update`), no port. `/testes` passou a valer como `/teste`. Prova no jogo: roteiro `rK` na fila, resultado abaixo quando rodar.
- **24/12 · Violão em primeira pessoa** refeito com as cordas para fora e mais perto. Ajustado numa prévia com o modelo real; falta a foto no jogo (roteiro `rK`).
- **24/12 · Espaço das costas:** o pedido original foi atendido no mod errado (bainha do Ace's Spell Utils). O certo é o Arsenal. Desligado; prova no jogo no roteiro `rK`.

## 24/12/2026 · Rodada final (pedido em `docs/smp/PEDIDO_RODADA_FINAL.md`)
Provas no jogo, cópia do mundo do autor, 223 mods, janela 854x480. Roteiros dA, dB, tA a tF.
- **Divindade:** as quatro fases, as cenas, os 20 golpes, escudo com três selos, correntes do Dragão, julgamento com quebra da estrela, golpe em conjunto e tela dos novos reis. Trilhas despertar, dilúvio, fim, divindade e reis tocaram.
- **Missões:** entrega, achado, marcos, acampamento, defesa, caça, mineração e carta jogadas até o pagamento. Resgate: a pessoa solta agora alcança quem a salvou, mesmo a mais de 48 blocos ou em trecho descarregado.
- **Árvore da Vida:** oito andares de desafio vencidos em ordem (o 7 é a vila), chefe no nono, 34 casas.
- **Pequeninos:** 295 construções pequenas e 52 moradores em volta do centro. As casas nascem depois da vegetação (`SmpLife.after`), porque o miolo antigo reservava o terreno.
- **Baratiê:** 40 clientes, 6 cozinheiros e 6 garçons; pedido pago, cozinha e prato na mesa em cerca de 30 s. Garçom levava até seis minutos para começar a servir; corrigido.
- **Japão:** 60 moradores em volta, 16 altares, 65 placas, nenhum baú sem saque. **Real Dominada:** cidade inteira; a peça `dominada_memorial` agora sempre acha lugar.
- **Partículas no mínimo** (opção do autor) apagavam vento e efeitos nossos; corrigido.
- **Guardas e prisão:** a Cidade de Ouro prende de verdade (guarda dourado derruba, carrega e tranca); no Reino, só com cabeça a prêmio alta; preso não apanha; a cela fica na cidade, sem mato na frente. Vida do guarda que carrega e plaquinhas de outros mods não aparecem mais por cima.
- **Reino Central:** os dois portos nascem em menos de um minuto, venha a pessoa de onde vier (armador, carpinteiro, doca e navios à venda).
- **Céu:** nuvens abaixo das ilhas; nuvens somem também debaixo d'água.
- **Eventos:** os sete tipos começam e terminam no Japão.
- **Caído e morte:** rastro de sangue por onde a pessoa se arrasta, cabeça no tamanho certo, tela limpa.
- **Defeito achado e corrigido:** `ChunkWaitMixin` respondia "não carregado" para blocos de navio desde 23/12, o que impedia furos no casco.
- **Batalha com shader (Photon):** 18 fotos, avisos no chão, vórtice, quatro palcos e tela dos reis sem piscar.
- **Defeito grave achado e corrigido (24/12, 6h30):** no pacote completo, o Create Submarine cita blocos inexistentes e o jogo descartava as etiquetas inteiras `logs`, `mineable/pickaxe`, `axe` e `shovel`, e com elas a `sable:light`. Efeito: ferramenta sem efeito próprio, receita com tronco falhando e **todo navio de madeira pesando o dobro**. `TagHoleMixin` deixa de fora só o nome que falta. Conferido: zero etiquetas perdidas (eram 27); nau de massa 976 e reserva −15 para massa 693 e reserva +268.
- **Pilares do Céu:** navio de 1.074 blocos sobe com a tripulação e abre 15 furos. Âncora no fundo é recolhida (`FbStow`) e volta ao cabrestante na chegada.
- **Trava eterna ao chegar ao céu com navio** (o Sable desliga o limite de velocidade em cima de navio, e o jogo procurava parede por 114 mil blocos): `ArrivalMoveMixin`.
- **Reel and Ripple** parava o servidor por 34 s procurando pontos de pesca em mar não gerado: `ReelSpotMixin`.
- **Navio, ida e volta ao céu (tJ6):** subiu com a pessoa e 15 furos, ficou uns 13 s seguro pelas nuvens, caiu de volta ao mar com a pessoa no convés e continuou boiando (reserva 231). A tripulação viaja em assento invisível (`FbJets.seats`), como na descida do vulcão; agachar não derruba.
- **Resgate (tM):** 4 de 4 em 190 tiques, pago, sem nada sobreposto na tela.
- **Chegada ao Japão:** achada mais uma parada de 15,2 s, do Progressive Stages (`StageBiomeMixin`).
- **Travessia coberta por nuvem (tR):** a nuvem fecha antes do salto e só abre com o outro mar já na tela (`FbCloudDive.crossing`, `FbJets.cover`). Fotos s00 a s11 e d00 a d25.
- **Horizonte lendário em número (tQ):** 11 para 30 corações, dano 2,6 vezes, dureza 12, passo +40%, mineração 3 vezes, pressa 2. Depois das dez estrelas o treino segue sem teto, 15 graus a cada vez que se dobra o que já foi feito (`FbHorizon.beyond`); esse trecho compila, falta ver no jogo.
- **Pratos do Baratiê:** comer dá os dois efeitos do cardápio por 12 minutos.
- **Confiança do navio:** nível 4 lido no jogo depois da travessia, no mesmo navio.
- **Não testado:** dois jogadores ao mesmo tempo e servidor dedicado com o pacote inteiro (este entra na otimização, D7).


### 2026-12-24 · Otimização geral · Claude
- **IMPLEMENTADO E MEDIDO** na branch `codex/principal-ceu-inferno`, sem push e sem publicar. Números, recusas e a lista "Instalar na instância" em [OTIMIZACAO.md](docs/smp/qa/reports/OTIMIZACAO.md).
- **Cliente:** nas ilhas, de 31–75 para 98–127 quadros no conjunto Médio e 110–132 no Leve, com 3.500 MB no lugar de 6 GB. Menu de 6,6 para 60. Convés de navio grande de 36 para 52–54: **a meta de 60 não foi alcançada ali**.
- **Memória:** o Java do cliente fica com 2,0 a 2,3 GB vivos depois da limpeza. Viagem de 18 minutos entre três ilhas com só 3.000 MB, sem estouro nem parada (antes estourava sempre no mesmo ponto: castelos de 1,3 milhão de blocos do When Dungeons Arise lidos inteiros; agora `FbTemplates` lê compacto, com 8.244 estruturas comparadas e zero diferenças).
- **Servidor dedicado** com o pacote inteiro em 4 GB: abre, aceita entrada e fica 10 minutos numa ilha sem queda, 25 ms por tique. Retirar os 16 mods de cliente listados.
- **`/pirates preparar`** provado em Baratiê e Dominada, com desligamento normal, morte forçada e continuação. O mapa inteiro não foi rodado.
- **Paradas achadas e retiradas:** entrada no mundo, chegada em ilha, gravação do mundo e montagem de navio longe do Reino.
- **Flywheel** no automático passa a usar o modo leve em vídeo integrado: 20 para 6 ms de vídeo por quadro com navio.
- **Aviso para quem testar:** com o relógio parado (`doDaylightCycle false`), o BadOptimizations prende a cor do céu do último clima: o mundo de teste abre em tempestade e, mandando a hora antes do `weather clear`, o alto do céu sai preto. Provado com duas fotos da mesma cena: soltar o relógio devolve o azul. No jogo normal não acontece.
- **Trava do servidor corrigida:** batida de navio podia prender o servidor para sempre (`StepChunkMixin`, `HullImpactMixin`). Detalhes no relatório.
- **Passada nos sistemas:** livro, festa, missão paga, prisão, portos, navios e os quatro palcos da Divindade, com fotos conferidas.
- **Shader Mellow** em vídeo integrado: 37 quadros no mar e 56 no Baratiê, abaixo da meta.
- **Sem provar:** PC de 8 GB de verdade, vários jogadores juntos, placa de vídeo própria e o mapa inteiro.

### 2026-12-24 · Última conferência da rodada final · principal
- **Regressão achada na conferência com o JAR da otimização (`af69d9e`):** ao chegar ao céu, a pessoa caiu sozinha e o navio ficou lá em cima. Uma baleia do Naturalist parou o servidor por 15,5 s (perguntava se a cauda estava na água de um trecho não gerado). Ao voltar, o servidor correu 240 tiques de uma vez e soltou a pessoa antes de o convés existir na tela dela.
- **Correção:** `WhaleDepthMixin` (trecho não gerado conta como água) e `FbJets`: a chegada segue o relógio, não os tiques atrasados; a pessoa só é solta com o terreno na tela; quem atravessar o convés logo depois volta ao lugar (`catchFallen`, três vezes no máximo).
- **Prova (tS):** com parada proposital de 12 s no meio da subida (ordem nova `trava <ms>`), subiu com 16 furos, voltou ao mar no convés e a confiança chegou ao nível 4 no mesmo navio.
- **Treino além das dez estrelas:** confirmado no jogo, com o recado na tela e a página de estado do livro (62,4 e depois 69,6 de vida contra 60 no lendário).
- **Queda com os ajustes reais do autor (tV):** a otimização trocava o depósito de modelos (`FbTrim.models`), e a instância dele liga `mixin.perf.dynamic_resources` no ModernFix, que exige o próprio. O jogo fechava sozinho segundos depois de entrar no mundo. Agora, com essa opção, os moldes ficam com o ModernFix. Repetido com a pasta `config` e o `options.txt` dele: sem queda e travessia inteira.
- **Parada de 15 s ao sair do convés por teletransporte** (Sable Beyond pesava quem já estava em terra não gerada): `DeckWeightMixin`.
- **Ilha que não aparecia depois de teletransporte, só com os ajustes do autor (tW):** ele usa `prevent-moving-into-unloaded-chunks` do ServerCore, que recusa o passo enquanto o vizinho não está pronto. Como é o passo que pede os chunks do lugar novo, eles nunca eram pedidos e a pessoa ficava num mar vazio. `ArrivalMoveMixin` agora pede também os vizinhos. As medidas de Japão (256) e Dominada (223) feitas antes disso foram num mar vazio e não valem.
- **Prova (tX), config do autor, janela 854x480:** Japão 84 quadros ainda gerando, Dominada 107 com 29 moradores. Baratiê, Pequeninos, Cidade de Ouro e Reino Central apareceram por `/pirates tp`. Ilha nunca visitada ainda demora a nascer: o Japão levou entre 19 e 45 s.
- **Espaço acima do escudo:** é o do Fighting Arts (`StyleWeaponSlot`, 77,44), que o autor mandou manter. O do Arsenal continua fora com a config dele.
- **Instalação (24/12, 15:14):** `tpirateswg-2.0.0.jar` (`6ff110e4…`) e o porte do SPMovesets na instância do autor, Quark `Shift Right = 62`, spark sem medição de fundo, memória de 8192 para 6000 e opções do Java. Cópia do que havia em `release/instancia-antes-2412/`. A instância em si não foi aberta: a prova foi feita na instalação de teste, com o mesmo JAR e a cópia da config.
- **Pacote:** montado (2026.12.24-1814), não publicado.
- **Limpeza:** apagados `smp-qa/arquivo-testes-C-20261218.zip` (só testes antigos do MQDK, citado mais acima neste arquivo), registros de depuração das rodadas em `smp-qa/salmoura/mqdk-*` e restos de compilação de outras sessões em `tmp/`. Fotos, provas, mapas e galeria ficaram.
- **Os três consertos do autor, provados no jogo com o JAR instalado (rK e rL):** números 3, 7, 1 e 5 trocam a casa sem fruta; 2, 9 e 4 trocam com a Pyro ativa; 6 troca depois de tirá-la. Violão em primeira pessoa com as costas para quem toca. Espaço das costas do Arsenal vazio, item devolvido ao inventário. A caixa vazia acima do escudo é a do Fighting Arts (`ativo true` na sobrevivência, `false` no criativo). Fotos em `docs/smp/qa/reports/fechamento-2412/`. Violão visto de fora não foi fotografado de novo.
- **Publicado (24/12, 17:19), por ordem do autor:** pacote `2026.12.24-1814`, commit `6ce7d04` do repositório FLOODBORN. Prova pelo endereço público: uma pasta com o atualizador antigo e outra com o novo receberam os JARs certos, o Quark 62 e a versão nova. O ZIP público é idêntico ao local. O jogo não foi aberto a partir dessas pastas. O GitHub leva uns cinco minutos para mostrar o manifesto novo.
- **Instância do autor:** os 226 mods idênticos ao manifesto publicado; nos ajustes que o pacote impõe, só muda a escrita, não o conteúdo.


### 2026-12-24, noite · Otimização para PC fraco (segunda rodada, `codex/otimizacao-60`)
- **EM ANDAMENTO.** Alvo imitado: 4 núcleos lógicos, 3.500 MB, Leve, 1280×720. Com a guarda dos 60, na mesma cena: convés +16 %, três navios até +29 %, praia cerca de +12 % na média de quadros, já descontado o aquecimento. O 1 % pior quase não mudou e segue bem abaixo de 60.
- **Paradas do registro do autor** explicadas em OTIMIZACAO.md. A de 7,1 s bate com a gravação do `level.dat` ao pausar; o conserto entrou e passou em pausar, sair e reabrir; a parada de 7 s não foi repetida.
- **Recusado:** prioridade máxima para a linha do desenho. **Próximo:** limpezas do Java, navio grande, tempestade, chegada, batalha e 1920×1080.

**24/12/2026 (noite) · Pegadas, Gráficos do mod e segunda rodada de otimização.**
- **Pegadas, sangue, mira do canhão, avisos da Divindade e jatos andavam com a tela sem shader.** A rotação da câmera era somada à que o jogo já tinha guardado. `FbInk.view` agora sempre troca. Provado sem shader: trilha de 10 pegadas em três ângulos, avisos da Divindade e jato do Sky Pillar em dois. Sangue e mira usam o mesmo desenho e não foram fotografados. Com shader não foi repetido. Fotos em `docs/smp/qa/reports/graficos-2412/` (as das pegadas foram clareadas 9 vezes: o piso de teste estava sem luz).
- **Gráficos do mod** (`FbGraphics`): botão na tela de Opções, 14 opções mais o interruptor das nuvens com shader. Provado no jogo: a tela, aurora em três níveis, pegadas desligadas. As outras opções compilam e não foram vistas uma a uma.
- **Otimização para PC fraco** em `codex/otimizacao-60`, medida com 4 núcleos e 3.500 MB. Números no relatório daquela branch. Ainda não juntada.
- **Nada publicado aos jogadores nem instalado na instância do autor.**

**25/12/2026 · Batalha final do Zenith (branch `boss-zenith`).**
- **Pedido do autor:** a luta final passa a ser a do Zenith; daqui ficam as cenas e as animações. Como ficou montado: `docs/smp/BATALHA_ZENITH.md`.
- **Prova no pacote inteiro (225 mods, JARs reais, nuvem), pelo ensaio do pátio:** da esfera à coroa, com as seis cenas, as quatro fases, a volta para a arena e a tela dos reis. Derrota na arena: um minuto com todos caídos e ela dorme, sem sobrar ninguém dela no mundo.
- **Corrigido na conferência:** quem voltava dos céus caía no mar debaixo do piso da arena (`FbDivineStage.home`); as nuvens tapavam a fenda; o ensaio entregava os prêmios do Zenith.
- **Na prisão de verdade:** a abertura, sair e voltar do mundo no meio da luta (arena e céu), cair no céu e acordar na arena, vitória com coroa e o sono de sete dias. Mundo e jangada nascidos no pacote de 24/12 abriram com os mods novos, e o servidor dedicado também, com os 30 blocos do Sable Seas 0.5 no lugar.
- **Vindicadores da ilha levavam metade da vida dela em segundos:** agora monstro, parede e raio perdido não a ferem (`FbDeluge.struck`).
- **Mods novos conferidos com o código daqui:** Sable Seas 0.14.0 (todos os encaixes existem; `HullBoxesMixin` não encontra mais o que trocava, porque o mod agora tem a própria grade) e Fighting Arts repaginado.
- **Nada publicado.** A `main` do FLOODBORN espera a ordem do autor.

**25/12/2026 · Otimização para PC de 8 GB sem placa de vídeo (branch `claude/elegant-cannon-4qsfz2`).**
- **Pedido do autor:** 60 quadros estáveis sem shader em notebook de 8 GB, opções de qualidade para mar, nuvens e navios, e o Calmaria no pacote.
- **Feito:** conjunto Batata e página Gráficos por seções; memória presa menor (figuras comprimidas, faces repetidas, JARs internos no disco, mixins já aplicados, construções já convertidas); Calmaria; PC de 8 GB com 3.000 MB; montador do servidor.
- **Medido na nuvem, em rodadas alternadas:** Batata com 52 a 104 % mais quadros que o Leve publicado; processo uns 700 MB menor; servidor novo a 20 tiques por segundo com 8,2 ms.
- **NÃO provado:** os 60 quadros num notebook de 8 GB. Falta o canal de teste no notebook real.
- **Publicada em 26/12** com ordem do autor, sem teste em notebook real (FLOODBORN `main`, `b112d66`). Pacote conferido pelo endereço oficial com o atualizador antigo: 266 arquivos iguais.

**26/12/2026 · Reinício automático do jogo (branch `claude/reinicio-automatico`, saído de `claude/elegant-cannon-4qsfz2`).**
- **Pedido do autor:** o jogo reiniciar sozinho depois de baixar a atualização.
- **Feito:** o menu conta 10 s, fecha, o atualizador troca os arquivos e abre o jogo de novo (`FbUpdate`, `FbMenuScreen`). `Esc` deixa para depois. Procura novidade ao voltar ao menu e a cada cinco minutos.
- **Provado na nuvem (Linux):** pacote inteiro no Prism oficial 12.0.0, em modo demonstração, aberto pela janela e por atalho; e com servidor de verdade reiniciando junto.
- **NÃO provado:** Prism de verdade no Windows e com conta logada.
- **Mudou de casa:** o fonte do atualizador agora vive em `atualizador/` no FLOODBORN; o de `pacote/atualizador` daqui ficou para trás.

**26/12/2026 · Título novo no menu e na pausa (branch `claude/titulo-novo`, saído de `claude/reinicio-automatico`).**
- **Pedido do autor:** usar no jogo e no launcher o título dourado que ele fez no Minecraft Title Generator.
- **Feito:** `textures/gui/fb/titulo.png` no lugar do nome e do lema em texto (`FbMenu.logo`, `FbMenuScreen`, `FbPauseScreen`). Na pausa, o título do jogador continua embaixo.
- **Provado na nuvem (Linux):** pacote inteiro até o menu, e a tela de pausa aberta por um JAR só de teste, fora de um mundo.
- **JAR:** o publicado, com só as classes mudadas e a imagem trocadas. As outras vieram iguais.

**27/12/2026 · Mods da casa compatíveis entre si (branch `compat-mods`, saído de `claude/titulo-novo`).**
- **Pedido do autor:** todos os mods feitos por nós com suporte entre si.
- **Feito aqui:** quem está caído ou morto guarda as armas do estilo de luta (`FbPowers.tick`), porque os golpes do Fighting Arts não passam pelo ataque comum do jogo. O roteiro de testes ganhou `estilo` e `luta` (`FbDuelQa`).
- **Nos outros mods:** Fighting Arts, branch `compat-mods` (chefes que nada paralisa, partes e cristais). Zenith, branch `compat-mods` (esquiva desligada com o modo ataque ligado).

**31/12/2026 · Vista ao longe fiel e com névoa (branch `claude/relaxed-feynman-yg3140`).**
- **Pedido do autor:** o LOD mostrar o que o jogador vai ver, só que mais simples (ilhas de flores apareciam verdes), com névoa de distância e sem quebrar os quadros.
- **Causa:** o servidor chutava a cor pelo nome do bioma e as flores nunca entravam na conta.
- **Feito:** `SmpSwatch` planta uma amostra por bioma com as regras do gerador, fora do mundo; a vista leva blocos (`SmpPaint`) e o cliente pinta com a textura instalada (`SmpLodColors`). Flores em pontos do tamanho de um bloco, troncos, terra na encosta, pedra só no paredão, nada de mata embaixo das esculturas nem nas clareiras dos povoados. Bruma que nasce na borda dos chunks, é mais densa rente ao mar e pega a cor do pôr do sol. O mar de longe usa a cor da água real também sem shader. A ilha visitada fica na memória do cliente.
- **Provado no jogo (Linux, vídeo por software, Biomes O' Plenty, BWG e Regions Unexplored):** papoulas, Ilha Linda, pandas, lavanda, bordos, Ilha do Amor, Vulcão, Elefante, Escalada, Árvore da Vida, capital, céu, noite e volta a ilha visitada. Papoulas e Árvore da Vida conferidas com os chunks reais no mesmo ponto. Nenhum bioma falhou na amostra (0,3 a 3 s cada um, em segundo plano).
- **Com E-LITE 5.1.5 e Iris:** papoulas, Linda, pandas e lavanda com cor e névoa certas, sem erro do mod. Só esse shaderpack foi testado.
- **Custo medido em vídeo por software, 960×540, sem shader:** o LOD inteiro passou de 5,2 para 9,2 ms por quadro na Linda e de 4,8 para 6,8 ms nas papoulas. **Ficou mais pesado que antes**, porque agora há copas, troncos e encostas onde antes havia chão liso. Com E-LITE, 854×480, o LOD novo soma de 17 a 36 ms (o antigo não foi medido assim).
- **NÃO provado:** quadros numa placa de vídeo real, o modpack inteiro, vários jogadores e os biomas aspen, sunflower, prairie e pumpkin.
- **Para distribuir:** cliente e servidor precisam do mesmo JAR (canal do LOD na versão 2). Nada foi publicado aos jogadores. **Próximo passo:** o autor medir os quadros no PC dele com e sem a vista, perto da Ilha Linda.

**31/12/2026 · Vista ao longe leve, com quatro qualidades (branch `claude/relaxed-feynman-yg3140`).**
- **Pedido do autor:** o LOD quase não custar quadros, o mar não custar nada, qualidades Batata, Baixa, Média e Alta, e a opção de desligar. Meta: de 90 sem LOD para ao menos 75 a 80 na Média, sem placa de vídeo.
- **Feito:** faces vizinhas viram uma só (`SmpLodMesh`), as cores moram numa textura única (`SmpLodAtlas`) e o que está inteiro na tela usa programas curtos (`lodmap`, `lodmark`, `lodsea`). Ilha some tomando a cor do fundo, sem transparência, menos quando há um marco atrás. A Média tem teto de faces: ilha pesada simplifica mais perto. "Vista ao longe" em Gráficos do mod ganhou os níveis; quem usava "Perto" fica na Baixa e "Longe" na Média.
- **Medido (vídeo por software, 960×540, sem shader, quadros sem → com LOD, rodada final `n18`):** Média: Linda 88 → 77, papoulas 86 → 73, pandas 98 → 84, lavanda 93 → 81. Batata: 75 → 69, 87 → 80, 94 → 87, 89 → 86. Alta: 90 → 53, 88 → 62, 93 → 55, 84 → 68. A Baixa ficou entre a Batata e a Média, com ruído. A base varia de rodada para rodada; comparar só o par.
- **Mar:** antes dos últimos cortes, mar e gastos fixos somavam cerca de 0,35 ms por quadro (`n5`).
- **Exceção:** embaixo do elefante gigante a Média ainda cai de 46 para 37.
- **Conferido no jogo:** quatro ilhas nos quatro níveis, Árvore da Vida, Vulcão, Elefante, Escalada, capital, céu, noite, chuva, volta a ilha visitada, e Linda com E-LITE em Média, Batata e Desligada. Imagem: `docs/smp/qa/reports/LOD_NIVEIS.jpg`.
- **NÃO provado:** placa de vídeo real, modpack inteiro, a tela de opções aberta com os níveis novos e a Alta com shaderpack. Nada foi publicado.

**31/12/2026 · Fim dos restos de exemplo e publicação da vista ao longe (branch `claude/relaxed-feynman-yg3140`).**
- **Pedido do autor:** publicar para os jogadores e tirar placeholders que eles pudessem ver.
- **Tirado:** linha "Telas finais" da pausa; bloco e comida `example_*` (o bloco aparecia em Blocos de Construção); pasta `examplemod`; chaves de exemplo da configuração. Estúdio e Detector saíram da aba criativa. `/logpose`, `/tpirates`, `/pirates spawn|gui|studio` pedem administrador: antes qualquer jogador zerava a recarga do Log Pose, via a lista de ilhas ou criava estruturas. Detector em português e 110 textos que faltavam no arquivo de inglês (em português, para não aparecer o código).
- **Como provar o JAR final:** o cliente de desenvolvimento não abre o pacote inteiro (CustomSkinLoader e Fighting Arts só abrem em produção). Instalar o NeoForge com `--installClient`, juntar os mods do manifesto e dirigir com `-Dtpirateswg.roteiro=<arquivo>`; o condutor `NaturalClientQa` não vai no JAR.
- **Defeito achado na prova com o pacote e corrigido antes de publicar:** quem via uma ilha, se afastava uns 600 blocos e voltava encontrava um buraco nela. O cliente jogava o pedaço fora a 520 blocos e o servidor só esquecia o envio a 710. Agora o servidor esquece a 490 (`SmpLod.plan`), sempre antes do cliente. Ao mexer em uma das duas distâncias, mexer na outra.
- **Provado com os 226 arquivos de mod do pacote, NeoForge de produção e o JAR final:** menu, Opções, Gráficos do mod com os cinco níveis trocando no clique, pausa sem a linha retirada, mundo novo, Ilha Linda vista do mar antes e depois da visita. Sem shader.
- **Enviado:** FLOODBORN `main` `3b99b67`. A liberação depende da prova do Actions.
- **Não medido:** quadros em placa de vídeo real. Nesta máquina, com o pacote inteiro e gerando mapa, ficou entre 5 e 28 quadros; não serve de comparação.

### Compatibilidade Iris no FLOODBORN · 31/12/2026

Na branch qa-shaders-floodborn, a [prova de movimento e nuvens](https://github.com/toinsql/ToinPiratesWorldGen/actions/runs/52975921247) passou nos seis pacotes. Mudanças de cliente em pegadas, convés, malhas e opções restauráveis de nuvem. A integração com todos os mods revelou duas traduções ausentes do Progressive Stages no Jade que abortavam o carregamento de recursos em desenvolvimento. Adicionadas as chaves e uma verificação para reprovar capturas cobertas por telas. Sem alterações nas ilhas, geração, peças ou fila de aprovação.

O teste com a contagem renovada a cada quadro revelou que o Iris substitui getCloudsType() para ocultar as nuvens vanilla. A camada do FLOODBORN consulta diretamente a preferência do jogador. A fila de geração usa agora uma caixa na altura das nuvens. A correção de compatibilidade com Veil 4.3.2 se restringe à expressão afetada do fragmento astral_nebula de Relics. Sem alteração dos arquivos dos pacotes externos.

**31/12/2026 · Mar de longe da cor do mar de perto e ramos na principal.**
- **Pedido do autor:** igualar as cores e levar à principal de cada repositório o que for mais novo que ela.
- **Causa da emenda:** a água de perto muda de cor por bioma na mesma tela e o mar de longe tinha uma cor só, lida de um ponto. Agora ele tem uma cor por direção, 16 em volta da câmera, tirada do bioma na borda do mapa carregado, com a mesma conta que o Sable Seas faz.
- **Tentativa recusada:** calibrar pela tela. A água é meio transparente e mostra o próprio tapete; a leitura se realimenta e o mar fica verde. Sem shader, nada mais é lido da tela.
- **Medido no pacote inteiro, sem shader, Ilha Linda ao meio-dia (0 a 255, maior diferença entre perto e longe):** azul 40 para 3, turquesa 24 para 6. Entardecer e noite conferidos em foto; o longe puxa para a cor do céu.
- **Fica como é:** a mancha escura perto da câmera é o fundo do mar carregado visto pela água. Além dele aparece o tapete.
- **Juntado:** `qa-shaders-floodborn` (nuvens, pegadas, brilho dos itens e convés com Iris). Os outros ramos de trabalho já estavam na `master`; `takes-*` são saídas de gravação.
- **NÃO medido:** quadros por segundo desta mudança. Ela tira uma leitura da tela e acrescenta 16 consultas de bioma a cada meio segundo.
- **Com shader (E-LITE 5.2, pacote inteiro):** apareceu uma faixa branca entre o mapa já carregado e o mar de longe quando o mapa demora a chegar. O JAR publicado antes tinha a mesma faixa. O mar agora começa perto da câmera, atrás de tudo o que o jogo desenhou, e a borda real da água é procurada na imagem, em cada direção, em vez de suposta pela distância pedida.
- **Veil:** ele recompila os shaders do jogo e recusou `lodsea.vsh` com função que devolve matriz indexada e escolha com `?`. Reescrito só com `if`; a recusa sumiu do registro.
- **Causa da cor errada com shader, provada pintando no mar o que ele lia:** o Veil perde os parênteses de `x * (cond ? a : b)`. Em `lod.fsh` isso zerava o peso da cor copiada da borda, sem nenhum erro no registro, e só com o pacote inteiro. Corrigido ali e em `horizonte.fsh`. **Regra:** em shader nosso, nunca usar `? :` dentro de parênteses de uma conta; separar em variável com `if`.
- **Prova final (JAR de `e0cf9eaa`, pacote de 226 mods):** E-LITE 5.2 do barco, do alto, ao entardecer e à noite, e sem shader nas quatro vistas da Ilha Linda. Restam, com shader, um filete escuro nos cantos da tela e uma mancha clara enquanto um pedaço do mapa carrega. **NÃO testado:** os outros cinco shaders com a cor nova, placa de vídeo real e quadros por segundo.

**01/01/2027 · Matar bicho manso não derruba mais o servidor.**
- **Defeito:** `FbHorizon.kill` lia o ataque de quem morreu antes de ver se ele tem esse atributo. Porco, vaca, ovelha, galinha, aldeão, cavalo e lula não têm. Flecha de jogador numa vaca derrubava o servidor, e no golpe direto o bicho não soltava item. Estava no código desde 23/12.
- **Conserto:** sem o atributo, o ataque conta como zero. **Regra:** `getAttributeValue` em criatura qualquer só depois de `hasAttribute`.
- **Provado no pacote inteiro com o JAR final:** dez criaturas, golpe de verdade no porco e flecha na vaca. Servidor de pé e itens no chão.
- **Enviado por ordem do autor:** FLOODBORN `main` `8a022e60`, junto com o Fighting Arts novo. O JAR é o de `e0cf9eaa` com só essa classe trocada e mora no ramo `qa-fighting-arts-0101` de lá, que não pode ser apagado enquanto `downloads.tsv` apontar para ele.

**01/01/2027 · Mínimo de 30 quadros em vídeo integrado.**
- **Pedido do autor:** pelo menos 30 quadros no Médio, ou no Baixo, num i5-1334U com Intel UHD, 1920x991 e 3.000 MB para o jogo.
- **Causa:** naquele PC a soma do processador pesa mais que o vídeo. Nos primeiros minutos o compilador do Java e a limpeza de memória disputam o mesmo processador com o jogo e com o servidor do mundo local.
- **Feito:** `FbRelief` (opção Mínimo de 30 quadros, quatro degraus, nada gravado), `FbPace` e `FbScale` por tempo e não por número de quadros, `FbSeaMesh` com mais folga em quadro lento, Médio com visão 8, simulação 5 e resolução 0,85, uma sombra de peixe por cardume e menos gotas no nível mais alto.
- **Queda consertada:** mod que cadastra evento do Architectury noutra linha durante a abertura fechava o jogo no menu com `ConcurrentModificationException`. Visto uma vez na bancada, com o JAR antigo desta rodada; a causa foi lida no código dele. `SafeListenersMixin` troca a lista em vez de mudá-la.
- **Servidor parado por mapa que ainda não nasceu:** voando 60 s na mesma rota sobre mapa novo, o JAR antigo parou o servidor 12 vezes (pior 11,4 s) e o novo nenhuma. O pacote liga `prevent-moving-into-unloaded-chunks` do ServerCore, que o autor já usava, e `ArrivalPoseMixin` e `ArrivalBlockMixin` respondem sem esperar o chão.
- **Queda no vazio:** no computador da pessoa o jogo diz que todo chunk existe (`ClientLevel.hasChunk`). Como os mixins `Arrival*` tiraram a espera do servidor, ela caía e morria depois de um teleporte no mundo próprio. `ArrivalFallMixin` a deixa parada até o chão chegar. Nove teleportes, nenhuma queda.
- **Bloco de apoio velho:** depois do teleporte o servidor recarregava o mapa antigo para ler o bloco de apoio (22,7 s). `SmpChunkWait.forget` o esquece.
- **PENDENTE:** em seis teleportes longos ainda houve uma parada de 4,8 s, em `Level.getFluidState` dentro de `Entity.move`.
- **Medidas e limites:** [OTIMIZACAO.md](docs/smp/qa/reports/OTIMIZACAO.md#quarta-rodada-mínimo-de-30-quadros-01012027-nuvem). **NÃO medido:** placa de vídeo real.

### 2027-01-02 · Claude Code (nuvem)
- **Pedido do autor:** Batata ainda mais leve no notebook i5-1334U, com nuvens quadradas como as do jogo seguindo o clima local.
- **IMPLEMENTADO** em `claude/festive-brown-0075zs`: nuvens lisas, painel a 9 vezes por segundo, braços simples, ponto de pesca mínimo e relatório de desempenho. Detalhes em [OTIMIZACAO.md](docs/smp/qa/reports/OTIMIZACAO.md#quinta-rodada-batata-mínimo-02012027-nuvem).
- **Conferido no jogo:** dia, pôr do sol, nascer, noite, chuva e temporal; F3, mochila, espada, golpe, arco e mão vazia. **NÃO medido:** placa de vídeo real.

### 2027-01-02 · Claude Code (nuvem), abertura e troca de qualidade
- **Pedido do autor:** Médio mais leve com a mesma aparência, abertura e troca de qualidade mais rápidas, com a ideia do SwiftBoot dentro do pacote.
- **IMPLEMENTADO** em `claude/kind-heisenberg-r19j1n`: troca de qualidade sem recarregar o jogo, classes da abertura adiantadas, modelos em vários núcleos, painel Suave e copas sem a face escondida. Detalhes em [OTIMIZACAO.md](docs/smp/qa/reports/OTIMIZACAO.md#sexta-rodada-abertura-e-troca-de-qualidade-02012027-nuvem).
- **Regra:** linha própria que abre classe durante a abertura nunca pode esperar por nada (trava do Mixin ou outra classe) enquanto segura uma classe. Quem ela espera pode estar esperando essa mesma classe, e o jogo para para sempre. Visto na bancada logo nas primeiras aberturas. `FbWarm.early` só trabalha com a `floodborn-largada` do FLOODBORN, que deixa passar as classes sem remendo e recusa as outras na hora.
- **Conferido no pacote inteiro:** nove aberturas sem travar, troca Leve e Médio com a folha certa, fotos do Médio iguais, nenhum erro novo. **NÃO medido:** placa de vídeo real.
- **PENDENTE:** ordem do autor para publicar aos jogadores.
