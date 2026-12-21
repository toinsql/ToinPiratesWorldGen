
**Operação Flash · 20/12/2026 · SUPERFÍCIE 100% CONCLUÍDA (154/154 ilhas ativas fechadas em QA: Salmoura 45/45 + Larimar 29/29 + Heliotrópio 38/38 + Polo Américio 12/12 + Polo Selênio 12/12 + Repetíveis 18/18!).** Excluídas `ilha_real_larimar` e `ilha_real_heliotropio` por ordem do autor. Todas as 6 contas (`ilha-01`..`ilha-06`) encerradas, 91/91 conceitos importados, 7 lotes QA externos (`phogz_j4`, `2v0alwam`, `ma5_zssj`, `dz429ylo`, `6eoan1lv`, `i9lcft1z`, `b6mft8u3` — `seed 2235`, `Gradle exit 0`, `disallowed_origin: 0`) + 5 lotes Salmoura concluídos, proteção anti-árvore pós-vegetação, `obese_crops` na Árvore da Vida, contorno `SKULL` em `jaya` e defensores escalonados verificados em jogo. Tudo integrado em `codex/integracao-salmoura-1912` (`master` preservado limpo em `dd08e3a`; Atlas com `3.296` imagens). Ver [SUPERFICIE_OPERACAO_FLASH.md](coordenacao/SUPERFICIE_OPERACAO_FLASH.md) e [fila-superficie.json](coordenacao/fila-superficie.json).

**Operação Flash · 20/12/2026 · MAR DE SALMOURA 45/45 CONCLUÍDO (100%).** Todas as 45 ilhas do Mar de Salmoura (39 únicas + 6 repetíveis `bioma_*`) foram integradas, testadas em clientes descartáveis (`9xh3du20`, `ukdlx2hk`, `5jw_xgrz`, `0swdpabv`, `ksguboy3` — seed 2235, zero retestes de ilhas inalteradas), inspecionadas visualmente em pranchas lado a lado e fechadas em [fila-salmoura.json](coordenacao/fila-salmoura.json) e [SALMOURA_OPERACAO_FLASH.md](coordenacao/SALMOURA_OPERACAO_FLASH.md). Todas as 6 contas (`ilha-01`..`ilha-06`) encerraram seus lotes; `bioma_clover_plains` preservada como referência e `ilha_do_queijo`/`ilha_coco` mantidas adiadas conforme decisão do autor. Próxima etapa: abrir o próximo mar/região do plano mestre (`MASTER_PLAN.md` §9.2+) sob orientação do autor.

**Prioridade do autor · 19/12/2026 · Todas as ilhas primeiro.** Concluir a construção e o acabamento cinematográfico e agradável de TODAS as ilhas antes de retomar pequenas funcionalidades e seus testes de sobrevivência. A construção completa inclui geração de estruturas, interiores, acessos, segredos, descobertas, atividades próprias e motivos para explorar e voltar. Tudo isso é prioridade agora. Adiar só extras como a recompensa da luneta e os detalhes da moagem. O autor exige que as ilhas fiquem EXATAMENTE iguais às referências. Conferir lado a lado no jogo, com ângulo e luz correspondentes, a composição, a silhueta, as proporções, o relevo, a arquitetura, a vegetação e a água. Registrar divergências e manter a aprovação visual pendente enquanto houver diferenças. Preservar o entorno natural. Implementar a identidade de jogo definida na ficha. Consultar a fila adiada em docs/smp/qa/reports/QA_SALMOURA_ATIVIDADES.md.

**Lote conduzido pelo agente principal · 18/12/2026.** Por padrão trabalhar sozinho para preservar a cota Plus, sem convocar subagentes automaticamente. Preparar referências e implementar várias ilhas por rodada, avançando nas próximas enquanto o cliente descartável executa o QA. O principal reúne todas as ilhas com mudanças elegíveis no mesmo lote, faz pessoalmente a conferência no jogo, compara cada captura com as referências e corrige as diferenças. Só usar subagentes se o autor voltar a solicitá-los. Nesse caso, preferir Terra quando disponível, atribuir uma ilha inteira por responsável, da pesquisa à implementação e às correções, e reservar imagens, integração, QA em lote e avaliação visual ao principal. Devolver os achados a todos os responsáveis de uma vez, separados por ID. Nenhum subagente deve iniciar testes no jogo. Não estimar consumo de cota sem dados. **Critério de entrega dos subagentes.** Definir antes do início o resultado observável, arquivos permitidos, evidência exigida e verificação mínima. Cada subagente deve executar, inspecionar a própria mudança, verificar, corrigir falhas e prosseguir até completar a tarefa. Não encerrar apenas com plano, diagnóstico preliminar, decisão técnica pendente ou sugestão de pesquisa que possa executar. Em bloqueio concreto, avisar o principal durante a execução, indicar tentativas e evidência e avançar a parte independente. O principal confere o resultado nos arquivos e nos testes, devolve pendências com critérios precisos e assume a correção se necessário. Uma resposta de encerramento do agente não comprova entrega.

**Identidade obrigatória.** Antes de selecionar peças, definir para cada ilha uma experiência que dependa do lugar, com pista, escolha, ação, consequência e motivo para voltar. Se trocar o nome ou o monumento e a experiência continuar servindo para outra ilha, refazer. Preservar as ilhas selvagens.

**GPT Image e ocupação · 18/12/2026.** Gerar agora referências em paralelo para as demais ilhas, inclusive enquanto Marés está em andamento. Em Marés usar as imagens do autor `porto.png` e `caveira.png`. Antes de cada geração, consultar ficha, caderno, habitantes e história. Incluir literalmente no prompt enviado ao GPT Image, preenchendo os colchetes com a decisão específica da ilha, “Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é [selvagem, de ocupação pontual ou povoada]. Mostre apenas [elementos previstos na ficha].” Para ilha selvagem, excluir cidade, vila, ruas, praça, casas e porto urbano. Destacar relevo, vegetação, fauna, grutas, água e descobertas naturais. Se houver ocupação pontual, listar somente as peças autorizadas, sem povoação ao redor. Nas povoadas indicar escala e funções próprias. Rejeitar e refazer qualquer imagem que invente urbanização. Registrar o prompt preenchido e a decisão na ficha.
Última rodada de Marés em 2235 · [jeqdi02i](qa/reports/QA_MARES.md) reprovada. Resolver o encaixe do cofre sem cortar copas e garantir sala e acesso utilizáveis. Quatro contatos de vinhas identificados. Não repetir por alteração do verificador.

# Estado das entregas do SMP

### 18/12/2026 · Etapa 11 · Marés, Correios e Moinhos

O autor escolheu Pequeninos e Campos de Trevo como referências conjuntas de acabamento para todas as ilhas, junto às referências cinematográficas. [Comparativo 2235](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/mares-referencias-2235.html) com as capturas existentes. Nenhum reteste dos favoritos.

**Marés, provisória e reprovada no visual.** Mudança registrada nas duas seeds — “Saída automática pelo corredor sul e bloqueio do botão norte na maré alta”. Em 2235, [ikfqa26m](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ikfqa26m/evidence/ilha_das_mares-clearings.txt), parcial 1115/7308, oito fotos, Gradle 0 e executor 1. Uma vinha em ar e encerramento antes da passagem. Unificado o critério de encerramento do cliente. Não repetir essa rodada.

Seed 0, [0frdmblq](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0frdmblq/evidence/gradle.log), parcial 1316/6970, oito fotos, Gradle 0. SMP tide exit passed. Porta em (−22364,52,4861), chegada a Z4860,05 em sobrevivência. Baixa abre, alta fecha, aproximação por dentro abre e após atravessar fecha. Preparação por teleporte, sem crédito de visita livre. Falta verificar clique externo, trovoada, jogadores em sentidos opostos e possíveis desvios. [Conferência dos blocos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0frdmblq/evidence/ilha_das_mares-clearings.txt). Executor 1. Três cipós em ar. Os dois primeiros ficam sob cipós do modelo. O terceiro em (−22356,76,4849) tem ar acima e tijolos de pedra a oeste. [Vizinhança no salvo](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0frdmblq/evidence/vine-neighbours.txt). Investigar origem antes de mexer na vegetação. Cada posto apareceu uma vez e as três tabelas de saque estão presentes, sem prova de coleta.

**Próximo trabalho.** Em Marés revisar a transição do gramado para a costa e a entrada visível do mar. O recorte reto e a passagem escura persistem. Não repetir as seeds fotografadas sem nova alteração efetiva. Correios e Moinhos continuam placeholders SQUARE. Comparar a carroça mail_cart com o globo colorido da torre e a oficina grain_workshop com a fábrica CTOV. Integrar serviços e rotas próprias antes do QA. Verificar permissões, implantação, comércio, farinha e entregas no jogo. Biblioteca privada com 108 modelos, sem ativação rural. Não retomar LOD ou mapa completo.

**Ordem obrigatória por peça · autor, 18/12/2026 · prevalece sobre orientações anteriores.** 1) Mods instalados no modpack → 2) biblioteca dos oito acervos de estruturas de mods → 3) biblioteca de schematics baixados pelo autor em `F:/Structure Pack` → 4) somente schematics gratuitos, nesta ordem, Phantom Node → Minecraft Schematics → Shulkr → Bloxelizer → 5) pedir ao autor uma imagem de referência específica da peça. A cada etapa comparar em 3D com a referência, função, escala, acabamento, interior e terreno. Se nada for suficientemente parecido e bom, avançar à próxima fonte, sem aceitar uma peça inferior só porque existe. Registrar buscas e descartes na ficha. Esgotados os quatro sites, informar ao autor a ilha, a peça, a função, as dimensões e o que faltou. Aguardar a imagem e então replicar exatamente a peça mostrada, apenas para esse pedido. Avançar nas demais enquanto aguarda. GPT Image não substitui a imagem enviada pelo autor. Sem compra, improviso ou dispensa de QA.

**Regra prioritária do autor · 18/12/2026** — “Nunca repetir testes de ilhas anteriores se você não tiver mudado nada nelas.”

Antes de iniciar um teste, consultar PROGRESS.md, a ficha e as evidências por ID. Reaproveitar os resultados existentes e retirar do lote toda ilha sem mudança efetiva. Trocar de IA, de seed ou de rodada, editar documentação, galeria, câmera ou verificador não é uma alteração da ilha. Se uma mudança compartilhada afetar o jogo naquela ilha, registrar o efeito concreto por ID. Testar apenas o que mudou e as verificações inéditas necessárias para essa mudança, sem repetir as já cobertas. Registrar a mudança e o resultado. Usar o tempo poupado nas próximas ilhas, com meta mínima de 10 por hora, sem contar retestes como entregas.

No executor, a IA informa `--mudanca "ID=alteração concreta na ilha"` para cada ID já testado que realmente mudou. O executor exclui do lote os IDs anteriores sem alteração declarada e ignora a mesma alteração já fotografada naquela seed. A descrição é responsabilidade da IA. Usar a mesma descrição nas seeds previstas da mesma implementação. Nunca inventar ou reformular a justificativa para contornar a regra.

## Etapa 11 · Salmoura · 18/12

Acessos e piso conferidos em três seeds. Trocas e inventários na 2235 em zo37yb4t e avwrpoml. Em _dtgh95f a volta do Coliseu passou pelos seis portões em 478 ticks e o recorde sobreviveu à reconexão. Ver [QA](qa/reports/QA_ESTRUTURAS.md). Faltam iluminação, arquibancadas, copas dos Pequeninos e visitas livres em sobrevivência.

A Real de Salmoura saiu das cartas novas. [Controle reprovado da Dominada](qa/reports/DOMINADA_REPROVADA.png) em q33fxrfs. Em jcsd7g11, 2235, a torre aparece do fundeio e a compra passou. Ainda falta a ligação da praia à rua. Os dois terrenos sem cidade passaram no controle de vilas em 0ppl_a8h. Pequeninos com copas inteiras mas pequenas. Coliseu svuic17x, 2235, iluminado nos quatro ramais. Próxima tarefa da etapa 11 é achar escada pronta compatível para a arquibancada e conferir encaixe no modelo. Só iniciar novo QA se houver implantação ou outra mudança real na ilha. Aproveitar essa futura rodada para a câmera norte corrigida. Restam onze plantas compartilhadas de SmpPorts e Música. Sem aprovação. Manter LOD e mapas completos adiados.

**Biblioteca do autor · 18/12/2026.** Antes de cada ilha, inclusive ao retomá-la, conferir recursivamente `F:\Structure Pack`. O autor acrescenta arquivos continuamente. Atualizar com `python tools/smp_structure_pack.py`, abrir o filtro Structure Pack no [catálogo local](file:///F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/index.html) e comparar as novidades em 3D com a ficha e o destino. Procurar primeiro nos mods instalados, depois nos oito acervos, nas construções prontas da pasta e nos sites gratuitos conforme ESTRUTURAS.md. Incluir [Bloxelizer](https://bloxelizer.com/schematics) na pesquisa de schematics gratuitos após Phantom Node, Minecraft Schematics e Shulkr. Conferir também a página original dos arquivos do Bloxelizer que já estiverem na pasta. Registrar na ficha os caminhos relativos, origem e permissões conhecidas, adequação e descartes. Preservar os arquivos do autor. Não ativar pacotes, carregar mundos da pasta, construir substitutos ou presumir licença de redistribuição. Havendo lacunas, registrá-las e prosseguir a pesquisa.

## Revisão temática de Salmoura · 18/12

Ver [evidências e lacunas](qa/reports/QA_ESTRUTURAS.md) e o fim de PROGRESS.md antes das instruções históricas. Destino obrigatório, com estilo compartilhado por toda civilização presente. Comparar alternativas conforme references/tema.md da skill pirates-islands. Descartados hill_village e a arena de 64 blocos. Pequeninos usa shire de Shadow95 com dois carvalhos de mod. Conferir bordas e foto 1732. O Coliseu usa Colosseum-bloxelizer.nbt da biblioteca do autor, 161 × 58 × 193. Em 18/12, 20p6g064, 5c87g4rm e 5_ntv6m_ ficaram como controles anteriores às correções de entrada. O servidor skjnh1md passou 11 GameTests. Aberturas do Coliseu conferidas em sr8b0tor e dd5z87h0, soleiras dos Pequeninos em dd5z87h0. Ler o fim do diário e QA_ESTRUTURAS antes de repetir. Conferir trocas, volta, iluminação, copas e sobrevivência. Em 1zze0bwq a encosta da Real esconde o conjunto. Comparar os próximos candidatos da ficha com a foto 1701 e confirmar o porto desde o convés. LOD e mapas completos permanecem adiados.

LOD adiado pelo autor para depois de todas as ilhas. O protótipo e as fotos são evidências de desenvolvimento. O acabamento distante não bloqueia a sequência.

Numeração da [seção 20](MASTER_PLAN.md#20-ordem-definitiva-de-implementação). Os identificadores do [diário](../../PROGRESS.md) seguem outra sequência. Os testes citados cobrem apenas o que consta na coluna de evidência. A conclusão técnica da geração não substitui o aceite visual do autor e a validação multiplayer.

| Etapa | Estado | Evidência disponível | Falta para aceitar |
|---|---|---|---|
| 01 · Referências | EM ANDAMENTO | [206 perfis e links ao plano](islands/REFERENCIAS.md), 110 notas, 18 fotos com verificação de integridade | Transcrição de trechos duvidosos e fichas individuais |
| 02 · Inventário | EM ANDAMENTO | 225 JARs indexados, seis mínimos atendidos com NeoForge 21.1.265, [login com pacote completo](qa/reports/QA_NAVAL.md#resultado-do-cliente-com-223-jars) e [oito pacotes de estruturas](islands/ESTRUTURAS.md) com 3.640 NBT base | Rever exclusões e cada peça selecionada, configurações, dependências e pacote completo |
| 03 · Preset e distribuição | EM TESTE | 02.10, três cartas e 100 seeds, mínimo 3.142 | Nova carta para diâmetros de 1.000–2.900 e mares maiores, com exceções pequenas. Validar costas, rotas e compatibilidade |
| 04 · Travessia Sable | EM TESTE | [QA naval](qa/reports/QA_NAVAL.md), 18/18, nove cascos, dois tripulantes simulados, carga, falha, moinho, vínculos e tráfego. Cliente com ida e volta local | Desconexão real, travessia remota com clientes, vínculos adicionais e rotas |
| 05 · Céu | CONCLUÍDA · Funcional | [CEU_INFERNO_PLANO.md](CEU_INFERNO_PLANO.md), 3 mares (`Mar Claro`, `Mar Branco`, `Afrodite`), 13 regiões agrupadas por bioma, 16 pontos de referência (`skyarena`, `sky_whale_ship`, `mss`, Lua, Rosquinha, Anjos, Prisão), travessia `SmpRealmPortal` e QA `kx0x0e9n` (`Gradle exit 0`, 56 fotos) | Ajustes de sobrevivência/voo multiplayer (etapa 23) |
| 06 · Inferno | CONCLUÍDA · Funcional | [CEU_INFERNO_PLANO.md](CEU_INFERNO_PLANO.md), 5 anéis (`R=13.500`, 1 bioma real por anel) + Rio Reto de Lava alinhado sob `ilha_do_vulcao` + Burning Arena (85×82×85) + `cataclysm:ignis` real (`kx0x0e9n`, `ignis=1`, `ignited_revenant=2`) | Validação naval térmica em lava na etapa 23 |
| 07 · Ilhas e cavernas | EM ANDAMENTO | Definições do atlas, seleção por profundidade e [direção cinematográfica](qa/reports/QA_MONTANHAS.md) | Perfis subterrâneos, composição, silhueta e inspeção por ilha |
| 08 · Recursos e população | EM TESTE | [203 biomas](references/mod-research/biome-ecology.json), amostras sintéticas e pesos nativos para espécies permitidas | Origens indiretas, estruturas, drops e pacote |
| 09 · Reino e praias | CONCLUÍDA | [Reino em 3D](qa/reino.html), [48 vistas das quatro praias](islands/surface/quatro_ilhas_dos_naufragos.md), [227 lotes em três seeds](qa/reports/QA_REINO.md#conferência-dos-modelos-da-etapa-09), rotas, escambo, iluminação, [proteção e Create](qa/reports/QA_REINO.md#proteção-contra-a-quebra-mecânica-do-create) e [11/11 na 21.1.265](qa/reports/QA_REINO.md#fechamento-técnico-da-etapa-09) | Sem pendências da 09. Navegação na 10 e validação multiplayer na 23. Aceite visual de temporada separado. Banco, estaleiro e novos NPCs com funcionalidades adiadas pelo autor |
| 10 · Chegada | CONCLUÍDA · primeiro acesso | [18/18, nove sessões simuladas, distribuição 3/2/2/2, reconexão e lançamento](qa/reports/QA_NAVAL.md#primeiro-acesso-da-etapa-10), um remo, reinício e [rota leste](qa/reports/QA_REINO.md#da-praia-ao-pátio-do-banco) | Teste de temporada com nove pessoas na 23, manobra humana, amarração e outras rotas ainda não avaliadas |
| 11 · Salmoura | CONCLUÍDA · Flash (45/45) | [fila-salmoura.json](coordenacao/fila-salmoura.json), 5 lotes QA (`9xh3du20`, `ukdlx2hk`, `5jw_xgrz`, `0swdpabv`, `ksguboy3`, seed 2235) e pranchas lado a lado | `ilha_do_queijo`/`ilha_coco`, extras de `QA_SALMOURA_ATIVIDADES.md`, mapas completos e LOD adiados pelo autor |
| 12 · Vulcão | CONCLUÍDA · Flash (ilha) | `ilha_do_vulcao` validada em `ma5_zssj` (seed 2235, 9/9 vistas) com `outerSeas` + `VOLCANO` | Casco térmico e lava navegável rumo ao Inferno |
| 13 · Oceanos | PENDENTE | 22 conceitos | Física e clima locais, fauna e exploração |
| 14 · Mares intermediários | CONCLUÍDA · Flash (85/85 ativas) | Larimar `29/29` + Heliotrópio `38/38` + `18/18` repetíveis (`phogz_j4`, `2v0alwam`, `ma5_zssj`, `dz429ylo`, `b6mft8u3`, seed 2235, 9/9 vistas, Obese Crops, Jaya SKULL, defensores) | `ilha_real_larimar` e `ilha_real_heliotropio` desconsideradas na Operação Flash pelo autor |
| 15 · Polos | CONCLUÍDA · Flash (24/24) | Polo Américio `12/12` (`6eoan1lv`) + Polo Selênio `12/12` (`i9lcft1z`), seed 2235, 9/9 vistas, defensores diamante + Warden + Elder Guardians | Validação multiplayer / sobrevivência livre (etapa 23) |
| 16 · Ilhas celestes | CONCLUÍDA · Funcional | 16 marcos + 13 arquipélagos agrupados por bioma + Arcanjo de Afrodite (`asa_da_ascensao`) validados em `kx0x0e9n` | Testes em sobrevivência/multiplayer (etapa 23) |
| 17 · Ilhas infernais | CONCLUÍDA · Funcional | 5 anéis (`infernal_holt`, `erupting_inferno`, `ash_forest`, `withered_abyss`, `crystalline_chasm`) + Rio Reto de Lava + Burning Arena + Ignis (`asa_das_cinzas`) em `kx0x0e9n` | Testes em sobrevivência/multiplayer (etapa 23) |
| 18 · Economia | EM ANDAMENTO | [Cinco ofertas de escambo no cais leste](ECONOMY.md) | Rotas, receitas, economia entre jogadores, balanceamento e fontes independentes |
| 19 · Angel Pieces | EM TESTE | 4 itens reais (`asa_do_silencio`, `asa_da_ruina`, `asa_da_ascensao`, `asa_das_cinzas`), `SavedData`, drop do Ignis e Afrodite, `/pirates angel` | Ativação cooperativa nos 4 pedestais + Celestial Blessing |
| 20 · Integrações | EM TESTE | [Guia em jogo nas três seeds](qa/reports/QA_REINO.md), índice de 13 regiões, visitas por jogador e eventos de ilha, região e lote do Reino | Validar os marcadores na tela, eventos fora da capital, espécies, integração com Horizonte e profissões |
| 21 · Ilhas complexas | EM ANDAMENTO | Algumas máscaras e árvore preliminar | Geometria, desafios e testes individuais |
| 22 · Eventos | PENDENTE | Lista do caderno | Sistemas sociais, sobrenaturais e recuperação |
| 23 · Multiplayer | PENDENTE | Critérios de QA | Nove jogadores, desempenho, estabilidade, balanceamento e regressões |

Antes de replicar as soluções pelo catálogo, testar o primeiro conjunto jogável completo da seção 20. Guardar evidências por seed e ilha.

Por solicitação do autor, atualizar [a lista de ilhas a revisitar](islands/REPAGINACOES.md) após cada lote. Coco e Queijo adiados. Na Música, reservar efeitos especiais para uma fase futura.


### Diversidade por habitat · 17/12/2026

Em todas as ilhas, distribuir várias estruturas, flora, espécies compatíveis e atividades que sustentem a visita. Separar de fato os mobs da superfície e das cavernas. Nas únicas, o autor pede 5× mais conteúdo. Como critério de trabalho, comparar a diversidade de descobertas jogáveis com uma repetível de escala semelhante. Registrar a referência, a contagem e a diferença na ficha. Não multiplicar automaticamente a população simultânea. Consulte a skill pirates-islands e suas referências de decisões e revisão.

O mapa superior deve vir dos blocos reais do mundo em jogo. Mostrar copas, vegetação, telhados, caminhos, água e relevo. Identificar seed, rodada e cobertura. Deixar lacunas transparentes e marcar mapas parciais. Contornos matemáticos servem apenas ao diagnóstico e ficam fora da galeria.

O autor adiou o acabamento dos mapas completos e dos cortes na galeria. Priorizar agora todas as ilhas de Salmoura, sem retomar --whole-map nem LOD. Preservar mapas reais e capturas existentes.

### 18/12 · 20h56–21h17 · etapa 11 · provisório

[Conversa recuperada no navegador](https://chatgpt.com/s/cx_6b25c7dff5f081919ed59ba7ed38652e) e capturas do autor. Ele reprovou o visual do trevo e pediu para preservar o atual até aprovar a troca. Nenhum substituto natural confirmado nos quatro sites. Sem reteste de Campos. Ver ficha e DECISIONS.

Alterados e testados na seed 2235 — bioma_woodland, correção, [gset4axq](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-gset4axq/evidence/habitat-loot.txt), quatro cabanas com saque, chão obstruído na foto. ilha_das_mares, primeira integração da gruta e postos, qtgd1pey e [ryecsig0](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ryecsig0/evidence/ilha_das_mares-clearings.txt), Gradle 0 e executor 1. Reaproveitado bioma_clover_plains yyf337_u, 113 trevos compatíveis com o modelo. Uma primeira implantação neste intervalo parcial, um perfil corrigido, dois IDs testados, zero aceites. Faltam nove novas implantações e dez aprovações para os respectivos totais de dez na hora. Nenhum reteste contado como entrega.

Próximo passo em Marés — analisar o suporte original da erva marinha sobre folhas em (-21978,51,4870) e as dez invasões vegetais no salvo ryecsig0. Não repetir o teste por alteração de verificador. Conferir se a porta realmente restringe a rota e se a saída é segura em sobrevivência. Avaliar a faixa reta diante da gruta, a praia e o acesso aos postos. Prosseguir Correios e Moinhos em paralelo ao próximo QA elegível, sem reutilizar a vila genérica. Pendentes pesquisa visual completa, fontes secundárias, múltiplas seeds de implementações alteradas, diversidade e visita livre. Sem LOD ou mapa completo.

### 18/12/2026 · 21h44 · Etapa 11 · Campos de Trevo provisório

Somente folhas de bioma_clover_plains. Seed 2235, dcdwllx1, [63 trevos completos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/evidence/giant-clovers.txt) na amostra, 19 Padrão, 13 Curvado, 17 Arbusto, 2 Gigante, 7 Espiral, 5 Chapéu. Zero divergências nos blocos esperados, fotos completas, Gradle e executor 0. Mapa parcial 1160/7052. [Vista superior](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/leve/screenshots/qa-20261218-214047-bioma_clover_plains-copa.png) com quatro folhas em coração mais legíveis. De lado persiste pouco contraste com a grama. [Conferência dos modelos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/evidence/folhas-diff.txt) com 2.310 blocos não foliares preservados. O resultado não exclui a interferência de azaleia observada em m4wbpodx em outras implantações.

Não repetir QA sem alteração efetiva. Aguardar avaliação visual do autor. Não alterar outras partes do trevo. Permanecem pendentes a revisão integral e a visita livre. Fora deste ajuste, retomar Marés pela evidência ryecsig0 antes de avançar Correios e Moinhos. Sem LOD ou mapa completo.

18/12 · 23h52 · Retomada solo. Marés 2235 nsz881j_ tem duas vinhas apoiadas e câmera corrigida no código. Ver QA_MARES.md. Não repetir por câmera ou verificador. Correios e Moinhos têm alterações de serviço compiladas, mas seguem com SQUARE. Próximo passo é resolver as moradias ausentes de Moinhos e integrar as estações próprias de ambas ao terreno, sem a praça compartilhada. Em Marés rever arco e encosta. Agrupar mudanças jogáveis elegíveis em mundos descartáveis. Nenhuma aprovação.


### 19/12 · 13h01 · Salmoura em andamento

Primeira comparação [asn2tzu1](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-asn2tzu1.html). Em 12hxm3qs o arco de Marés continua fechado visualmente pela encosta do fundo. O porto exige adensamento e luz. Em Correios a torre apareceu inteira, caminhos descontínuos em meio às flores e silhueta distante do mar. Em Moinhos a entidade da mó faltava no salvo asn2tzu1. Preparada inicialização no ProtoChunk para os equipamentos e as estações. Conferir com --activity-only, sem contar como visita em sobrevivência. As cinco atividades adicionais são Peixes, Estaleiros Abandonados, Guarda-Chuva, Parque e Preguiça. Manter todas em revisão.


### 19/12 · 13h13 · Último estado das três prioridades

[Galeria comparativa com referências e rodadas identificadas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-19-12.html). Seed 2235 em todos os recortes. Não repetir os levantamentos de ilhas intactas. A vista geral 12hxm3qs antecede os ajustes localizados. A janela das 12h53 às 13h53 segue aberta. Oito IDs trabalhados e testados em escopos distintos. Nenhuma nova ilha concluída ou aprovada.

- Marés, kr_u_k2d. O salvo comprova três luminárias apoiadas e espaço para atravessar a abertura até a saída oeste. O log de informação não registrava a colocação. O exame por bloco na mesma rodada substitui essa evidência ausente. Faltam navegação em barco, integração das encostas e aproximação à densidade e à iluminação de porto.png e caveira.png.
- Correios, m0oyabch. Entrada da torre livre. A análise dos blocos indica rotas da estante até a mesa superior, a carroça e a oficina. O globo ainda não aparece na chegada pelo mar e as ruas têm interrupções. Verificar entregas nas duas ordens, pagamentos e persistência em sobrevivência.
- Moinhos, ufoa3unk. A porta de serviço foi orientada para a saída, alterando a procura de encaixe. Moinho em (35265,95,-4435), mó em (35239,95,-4466), composteira em (35297,95,-4456). Conferidas quatro portas sem bloqueios, nove modelos e cinco moradores presentes no recorte. A grade encontrou acesso à mó e à composteira. Desnível de um bloco visível na lateral. Contagem atual de 640 blocos de caminho, 39 trechos de pavimento e 13 postes. A medição anterior de 587 e 17 é de outro encaixe. Conferir a colheita, transmissão, retirada, entrega, desconexão e concorrência.
- Peixes, Estaleiros Abandonados, Guarda-Chuva, Preguiça e Parque, e3u0g_vn. Pré-requisitos conferidos por ID. Recompensas ainda não validadas em sobrevivência. Peixes e Guarda-Chuva mantêm plantas provisórias. Nenhuma aprovação por fotos ou grade. Não contar as rodadas como entregas.

- 19/12 · 14h18 · Principal · etapa 11 em andamento. Ordens S11-1912-01B a 03B em docs/smp/coordenacao/caixas/principal.md substituem o lote sequencial. 30 IDs distintos de Salmoura, dez por conta em paralelo, meta mínima de dez novas completas por hora por trabalhadora. Base local codex/base-salmoura-1912 em 46d2038, índice principal preservado. compileJava --offline passou em extração limpa com os dois JARs locais indicados nas caixas. Evidência F:/Minecraft/PiratesWorldGen/smp-qa/base1912-s4g5qhs_/compile.log. Sem integração de entregas ou novo cliente. Correios od38solq 8/9, folhas dos dois lados de mail_sorters. Feedback nas três caixas com c34zz_iv e zwpskf4l. Janela parcial desde 14h13, zero novas implementadas completas, testadas completas ou aprovadas. Última janela fechada documentada 12h53–13h53, déficit dez. Conferir cadastros e confirmação de leitura, commits após a base e patches por ID antes do QA. Não repetir ilhas sem mudança.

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

### 20/12 · 00h10 · Fechamento ofn5fnog e QA x0_7xp0f · principal

`ofn5fnog` encerrado (`BUILD SUCCESSFUL` 36m04s); todas as 22 ilhas revisadas, 55 capturas antigas podadas e Atlas reconstruído (1999 imagens). Revisado `ilha_do_japao` em `ik5b46rx` sem reteste. Integração `e2e5adf` (`codex/integracao-salmoura-1912`) compilada em 37s com `baratie.nbt` (34.240 blocos), `ilha_dos_homens.nbt` e `SmpOutpostGuardMixin`. Cliente descartável `mqdk-client-x0_7xp0f` (seed 2235) em andamento com 23 IDs efetivamente alterados. Janela 23h–00h: 0 novas completas/aprovadas por conta (déficit 10/conta).
