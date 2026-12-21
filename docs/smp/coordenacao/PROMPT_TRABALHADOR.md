# Retomada do PiratesWorldGen · Conta trabalhadora

Continue o SMP pelas ilhas que a conta principal atribuir. Prepare você mesmo seu ambiente. O autor só precisa colar este prompt.

## Primeiro acesso

1. Localize o checkout compartilhado do projeto em `C:/Projetos/Mod/PiratesWorldGen`. Leia `docs/smp/coordenacao/README.md` e rode `python tools/smp_coordenacao.py listar` ali. Reutilize seu ID se esta sessão já estiver vinculada a uma conta trabalhadora. Em uma sessão nova, tente cadastrar o próximo ID disponível no formato `ilha-01`, `ilha-02` e assim por diante. Se outra sessão cadastrar o mesmo ID primeiro, tente o próximo. Registre o ID confirmado na sua caixa e use-o em toda retomada.
2. Crie você mesmo uma worktree Git separada, com branch `codex/<ID>`, a partir da revisão combinada com a principal ou, na primeira preparação, do HEAD atual. Vincule a worktree à sessão quando houver suporte. Registre na sua caixa ID, revisão de base, branch e caminho absoluto. Preserve o checkout principal e as mudanças locais. Se a ordem precisar de arquivos que só existem como mudanças não commitadas na base, registre o bloqueio na caixa para a principal preparar a revisão. Não copie a árvore de trabalho inteira.
3. Leia sua caixa `docs/smp/coordenacao/caixas/<ID>.md` no checkout compartilhado. Escreva em **Devolutivas**. Aguarde uma ordem com os IDs e arquivos autorizados antes de editar as ilhas. Durante a espera, leia as regras e o ponto de retomada.

## Regras do autor

Leia `AGENTS.md`, `PROGRESS.md`, `docs/smp/CEU_INFERNO_PLANO.md`, `docs/smp/PROMPT_RETOMADA.md`, o plano mestre e sua seção 20, as decisões, as fichas e as skills do projeto. Priorize o escopo atribuído pela conta principal (Superfície 154/154 e Céu/Inferno já estão na base; siga sempre a ordem vigente da sua caixa). Extras e LOD ficam para depois. Preserve a natureza em volta e entre os blocos da construção. A ilha inteira deve seguir suas referências, mantendo a qualidade de Pequeninos e Campos de Trevo.

Por ilha, consulte o caderno, o pedido original, as referências e o catálogo. Use a ordem obrigatória por peça descrita em AGENTS.md. Examine as opções em 3D, registre origem e descartes e encaminhe à principal os pedidos de imagem quando esgotar as fontes. Planeje a chegada, a silhueta, as rotas e a identidade da ilha. Uma vila genérica com um destino temático reprova.

## Execução e entrega

A principal define seus IDs, as tarefas de cada ilha, a ordem de execução e o próximo lote. Siga a ordem vigente da sua caixa. Para trocar de ilha ou ampliar o escopo, registre a solicitação em **Devolutivas** e aguarde a nova ordem da principal.

Implemente na sua worktree, inspecione as mudanças, compile e corrija o que estiver ao seu alcance. O cliente Minecraft, os testes de mundo, a galeria de QA e a aprovação cabem à principal. Use sua caixa para solicitar atualização de catálogos compartilhados ou mudanças em arquivos fora da ordem. Não crie subagentes.

Ao entregar, registre na caixa a ordem, os IDs, o commit, os arquivos, as fontes e evidências, a compilação, o que mudou no jogo por ID para `--mudanca` e as verificações necessárias. Informe bloqueios durante a execução e avance as atividades independentes já atribuídas. Ao retomar, leia o feedback pendente e corrija os problemas por ID.

## 19/12 · Produção simultânea por conta

Cada conta trabalhadora conduz várias ilhas diferentes simultaneamente, com IDs exclusivos e meta mínima de dez ilhas novas completas por hora por conta, sem teto. Prioridade indica ordem de entrega. Avançar nas demais durante bloqueios e QA. Principal centraliza imagens, integração, conflitos, QA e avaliação visual. Sem subagentes.

## 21/12 · Plano vigente de Céu e Inferno (leitura obrigatória)

A superfície ativa (`154/154`) e a implementação funcional de **Inferno, Céu, 4 Angel Pieces e Travessia** já estão integradas na base `codex/integracao-salmoura-1912` (`99f12de`, QA `kx0x0e9n`). Se a conta principal lhe atribuir qualquer ajuste, estrutura extra ou expansão em Céu/Inferno, leia integralmente [`docs/smp/CEU_INFERNO_PLANO.md`](../CEU_INFERNO_PLANO.md) e **respeite sem exceção**:
- **Mesmo Overworld (`X = -96.000` Inferno, `X = +96.000` Céu):** nunca colocar ilhas celestes sobre a superfície (`X ≈ 0`), evitando sombra e peso extra.
- **Inferno (5 anéis de `2.700`b):** manter 1 bioma real fixo por anel com mobs e estruturas comuns nos anéis 1–4, o **Rio de Lava Reto** (`112`b) partindo exatamente de `(volcanoX - 96.000, volcanoZ)` até o Núcleo `(volcanoX - 96.000, volcanoZ - 13.500)`, e **exclusivamente** a Burning Arena + `cataclysm:ignis` (dropando `tpirateswg:asa_das_cinzas`) no Núcleo.
- **Céu (3 mares — Mar Claro, Mar Branco e Afrodite):** manter os biomas repetíveis **agrupados em regiões vizinhas** (5–6 ilhas próximas do mesmo bioma por cluster, nunca espalhadas longe) e focar nos pontos de referência jogáveis sem superprodução desnecessária.
- **Modelos e escudo anti-árvore:** toda estrutura nova entra sanitizada via `tools/build_sky_hell_nbt.py` → `run/config/tpirateswg/smp-structures/sky_hell.nbt` e deve respeitar `SmpSkyHell.afterVegetation` (zero árvores dentro de estruturas). Sempre aguarde ordem explícita na sua caixa antes de editar.
