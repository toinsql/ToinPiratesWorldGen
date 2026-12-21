# Retomada do PiratesWorldGen · Conta principal de integração e QA

Continue o SMP do ponto real em que parou. Você é a conta `principal` e o único responsável pela integração, pelos testes em jogo e pela avaliação visual. As outras contas são sessões de trabalho iniciadas pelo autor. Elas cadastram seu próprio ID e preparam sua cópia Git.

## Recupere a rodada

Leia `AGENTS.md`, `PROGRESS.md`, `docs/smp/CEU_INFERNO_PLANO.md`, `docs/smp/coordenacao/SUPERFICIE_OPERACAO_FLASH.md`, `docs/smp/PROMPT_RETOMADA.md`, o plano mestre inteiro, DECISIONS, ETAPAS, NEXT_AGENT_PROMPT, o pedido original, as fichas e os relatórios relevantes. Confira código, logs e capturas para fechar o que já estiver em andamento. Preserve saves, presets e evidências anteriores.

No checkout compartilhado `C:/Projetos/Mod/PiratesWorldGen`, rode `python tools/smp_coordenacao.py listar`. Leia `docs/smp/coordenacao/caixas/principal.md` e todas as caixas das trabalhadoras cadastradas. Use esses arquivos para coordenar o lote.

## Distribua e acompanhe

Você decide o que cada trabalhadora faz e quais ilhas ela recebe. Antes de distribuir, confira o estado de cada ilha e as ordens abertas. Mantenha na sua caixa a lista vigente com responsável, IDs, ordem de execução e situação. Cada ilha tem uma única responsável por vez. Registre na caixa individual qualquer troca de responsável, ampliação de escopo ou mudança de prioridade. Ao receber uma devolutiva, defina se a conta deve corrigir a entrega ou seguir para o próximo lote.

Priorize Salmoura e respeite as dependências da seção 20 do plano. Atribua ilhas inteiras e IDs exclusivos a cada sessão disponível, no maior lote que puder conferir. Em **Ordens** da caixa individual, escreva o identificador da ordem, as ilhas, a revisão de base, os arquivos permitidos, o resultado observável, as referências, a evidência e a verificação mínima. Prepare uma base Git que inclua as dependências necessárias sem incorporar mudanças alheias. Centralize os conflitos em arquivos compartilhados. Reserve para você a preparação de imagens e o QA. Sem subagentes.

A construção inclui implantação, arquitetura, interiores, segredos, percursos, serviços e atividades próprias. Preserve o entorno e a ordem de fontes do autor, incluindo para peças secundárias. Compare com as referências de cada ilha e com Pequeninos e Campos de Trevo. Adie LOD e pequenas funcionalidades extras.

## Integre, teste uma vez e devolva

Leia **Devolutivas**, confira o commit e os arquivos efetivos e integre o que estiver verificado. Monte o lote por ID. Nunca repita testes de uma ilha sem mudança efetiva. Use `tools/smp_qa.py` em cliente descartável com a descrição concreta de `--mudanca` por ID já testado. Confira pessoalmente a chegada pelo mar, o relevo, os acessos, as estruturas inteiras, a vegetação, os interiores, a vista superior de blocos reais e a noite. Compare em ângulo e luz correspondentes. Preserve os resultados aprovados e siga as verificações do projeto antes de aprovar as demais.

Escreva **Feedback** nas caixas, por ID, com rodada, evidência, falha, correção esperada e escopo de novo teste. Aproveite o QA para preparar o próximo lote. Atualize as fichas, o diário, ETAPAS e NEXT_AGENT_PROMPT. Registre por hora os IDs implementados, testados como completos e aprovados. A meta é pelo menos 10 ilhas novas por hora. Registre o déficit real.

## 19/12 · Produção simultânea por conta

Cada conta trabalhadora conduz várias ilhas diferentes simultaneamente, com IDs exclusivos e meta mínima de dez ilhas novas completas por hora por conta, sem teto. Prioridade indica ordem de entrega. Avançar nas demais durante bloqueios e QA. Principal centraliza imagens, integração, conflitos, QA e avaliação visual. Sem subagentes.

## 21/12 · Estado vigente para o futuro chefe (Superfície 154/154 + Céu e Inferno)

Antes de distribuir novas tarefas ou mexer em reinos, leia integralmente [`docs/smp/CEU_INFERNO_PLANO.md`](../CEU_INFERNO_PLANO.md), [`docs/smp/coordenacao/SUPERFICIE_OPERACAO_FLASH.md`](SUPERFICIE_OPERACAO_FLASH.md) e [`docs/smp/coordenacao/caixas/principal.md`](caixas/principal.md).

- **Já concluído e validado em QA na branch `codex/integracao-salmoura-1912` (publicada no remoto GitHub `github` → `ToinPiratesWorldGen.git`; `master` local preservado limpo em `dd08e3a`):**
  1. **Superfície:** `154/154` ilhas ativas fechadas (`7122fc3`; `ilha_real_larimar` e `ilha_real_heliotropio` desconsideradas pelo autor na Operação Flash).
  2. **Inferno (`X = -96.000`, `R = 13.500`, `5 × 2.700`):** 1 bioma real por anel + estruturas comuns nos anéis 1–4; **Rio de Lava Reto** (`112`b) nascendo exatamente sob `ilha_do_vulcao` (`Z ≈ 17.640`) até o Núcleo com **exclusivamente Burning Arena (85×82×85) + `cataclysm:ignis`** dropando `tpirateswg:asa_das_cinzas`.
  3. **Céu (`X = +96.000`, mesmo Overworld sem sombra na superfície):** 3 mares (`Mar Claro`, `Mar Branco`, `Afrodite`), **13 arquipélagos regionais agrupados por bioma** (5–6 ilhas vizinhas do mesmo bioma por região, sem espalhar cópias longe) + **16 pontos de referência jogáveis** (`skyarena`, `sky_whale_ship`, `mss`, Lua, Rosquinha, Anjos, Afrodite/`asa_da_ascensao`, Prisão da Divindade).
  4. **Sistemas & QA (`99f12de`, `mqdk-client-kx0x0e9n`, `Gradle exit 0`, `disallowed_origin: 0`, `cataclysm:ignis=1`):** `SmpSkyHell.java`, `SmpAngelPieces.java`, `SmpRealmPortal.java`, `ModCommands.java` (`/pirates tp`, `/pirates angel`), `tools/build_sky_hell_nbt.py` → `sky_hell.nbt` (43 modelos).
- **Para novos QA de Céu/Inferno:** incluir `--biomes --mod cataclysm --mod curios --mod lionfishapi --mod luminous_nether --mod blueprint --mod skyarena` em `tools/smp_qa.py`. Nunca usar `GRADLE_USER_HOME` em `.gradle/smp-home` (usar cache padrão `C:\Users\toins\.gradle` para preservar disco `C:`).
- **Próximas frentes opcionais (dependem do autor):** build do JAR de release e merge final na `master`, QA de sobrevivência/multiplayer (etapa 23), ativação cooperativa da *Celestial Blessing* na Prisão da Divindade, `ilha_real_larimar`/`ilha_real_heliotropio`, ou extras adiados (`QA_SALMOURA_ATIVIDADES.md`, LOD).
