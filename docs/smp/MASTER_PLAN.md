# PiratesWorldGen — Plano mestre de geração e progressão do SMP

**20–21/12 · Plano vigente de Céu, Inferno, Angel Pieces e Travessia (prevalece sobre rascunhos anteriores das §§5.2, 5.4 e 9.6–9.8).** Toda a superfície ativa (`154/154` ilhas, excluídas `ilha_real_larimar` e `ilha_real_heliotropio`) e os reinos de **Inferno** e **Céu** estão implementados (`99f12de`, `ToinPiratesWorldGen`) e validados em QA (`mqdk-client-kx0x0e9n`). Consultar integralmente [**CEU_INFERNO_PLANO.md**](CEU_INFERNO_PLANO.md) antes de qualquer intervenção: **mesmo Overworld** (`X = -96.000` Inferno, `X = +96.000` Céu, sem sombra na superfície e sem peso extra); **Inferno** em 5 anéis (`R = 13.500`, `5 × 2.700`, 1 bioma real por anel + estruturas comuns nos anéis 1–4, **Rio de Lava Reto** de `112`b nascendo exatamente sob `ilha_do_vulcao` em `Z ≈ 17.640` até o Núcleo com **exclusivamente Burning Arena + `cataclysm:ignis`** dropando `tpirateswg:asa_das_cinzas`); **Céu** em 3 mares (`Mar Claro`, `Mar Branco`, `Afrodite`) com **13 arquipélagos regionais agrupados por bioma** (5–6 ilhas vizinhas do mesmo bioma por região, nunca espalhadas longe) + **16 pontos de referência jogáveis** (`skyarena`, `sky_whale_ship`, `mss`, Lua, Rosquinha, Anjos, Afrodite/`asa_da_ascensao`, Prisão da Divindade); **4 Angel Pieces reais** (`SmpAngelPieces.java`) e **travessia funcional** (`SmpRealmPortal.java`, `/pirates tp`, `/pirates angel`). **19/12 · Critério vigente antes de distribuir ou selecionar peças.** Consultar `python tools/smp_coordenacao.py fila` e os quatro itens da ficha (ilha, peças, vistas, prova de conclusão). Esta decisão prevalece sobre orientações gerais e históricos abaixo. Só reabrir uma conclusão por decisão do autor ou defeito efetivo documentado. Ausência de aceite antigo, horário do sol e duração da visita não reabrem uma ilha.

1. **Bloco único**. Conferir no salvo o bloco isolado e a posição, depois a composição da referência. Preguiça encerrada.
2. **Encaixe de estruturas e segredos**. Verificar peças inteiras, apoios e acessos. Percorrer a chegada, entradas e segredos previstos e comparar com a referência. Exigir apenas serviços e atividades da ficha.
3. **Vila ou destino com atividade central**. Conferir silhueta, chegada, núcleo, interiores, serviços previstos e descobertas. Percorrer a rota e demonstrar a atividade central. Adiar extras de recompensa e contagem.

Pequeninos e Coliseu estão concluídas por confirmação do autor. Em Roseirais, conferir as provas existentes antes de liberar qualquer intervenção. Meta de 10 novas completas por hora por conta, sem crédito por revisão ou reteste.

**Prioridade do autor · 19/12/2026 · Todas as ilhas primeiro.** Concluir a construção e o acabamento cinematográfico e agradável de TODAS as ilhas antes de retomar pequenas funcionalidades e seus testes de sobrevivência. A construção completa inclui geração de estruturas, interiores, acessos, segredos, descobertas, atividades próprias e motivos para explorar e voltar. Tudo isso é prioridade agora. Adiar só extras como a recompensa da luneta e os detalhes da moagem. O autor exige que as ilhas fiquem EXATAMENTE iguais às referências. Conferir lado a lado no jogo, com ângulo e luz correspondentes, a composição, a silhueta, as proporções, o relevo, a arquitetura, a vegetação e a água. Registrar divergências e manter a aprovação visual pendente enquanto houver diferenças. Preservar o entorno natural. Implementar a identidade de jogo definida na ficha. Consultar a fila adiada em docs/smp/qa/reports/QA_SALMOURA_ATIVIDADES.md. **Referências de qualidade do autor · 18/12/2026.** Ilha dos Pequeninos e Campos de Trevo são os dois favoritos do autor. TODAS as ilhas devem alcançar o nível de beleza e acabamento de ambas e das referências cinematográficas. Comparar escala dos habitantes, acessos e integração ao relevo com Pequeninos, silhueta, variedade e ritmo da vegetação com Campos de Trevo e profundidade, luz e chegada pelo mar com as imagens do tema. Registrar na ficha, com capturas lado a lado, o que ainda fica abaixo dessas referências. Preservar a identidade de cada ilha. A preferência não equivale a aprovação de QA. Meta mínima de 10 ilhas novas por hora, sem teto e sem contar retestes.
**Ordem obrigatória por peça · autor, 18/12/2026 · prevalece sobre orientações anteriores.** 1) Mods instalados no modpack → 2) biblioteca dos oito acervos de estruturas de mods → 3) biblioteca de schematics baixados pelo autor em `F:/Structure Pack` → 4) somente schematics gratuitos, nesta ordem, Phantom Node → Minecraft Schematics → Shulkr → Bloxelizer → 5) pedir ao autor uma imagem de referência específica da peça. A cada etapa comparar em 3D com a referência, função, escala, acabamento, interior e terreno. Se nada for suficientemente parecido e bom, avançar à próxima fonte, sem aceitar uma peça inferior só porque existe. Registrar buscas e descartes na ficha. Esgotados os quatro sites, informar ao autor a ilha, a peça, a função, as dimensões e o que faltou. Aguardar a imagem e então replicar exatamente a peça mostrada, apenas para esse pedido. Avançar nas demais enquanto aguarda. GPT Image não substitui a imagem enviada pelo autor. Sem compra, improviso ou dispensa de QA. **Lote conduzido pelo agente principal · 18/12/2026.** Por padrão trabalhar sozinho para preservar a cota Plus, sem convocar subagentes automaticamente. Preparar referências e implementar várias ilhas por rodada, avançando nas próximas enquanto o cliente descartável executa o QA. O principal reúne todas as ilhas com mudanças elegíveis no mesmo lote, faz pessoalmente a conferência no jogo, compara cada captura com as referências e corrige as diferenças. Só usar subagentes se o autor voltar a solicitá-los. Nesse caso, preferir Terra quando disponível, atribuir uma ilha inteira por responsável, da pesquisa à implementação e às correções, e reservar imagens, integração, QA em lote e avaliação visual ao principal. Devolver os achados a todos os responsáveis de uma vez, separados por ID. Nenhum subagente deve iniciar testes no jogo. Não estimar consumo de cota sem dados. **Critério de entrega dos subagentes.** Definir antes do início o resultado observável, arquivos permitidos, evidência exigida e verificação mínima. Cada subagente deve executar, inspecionar a própria mudança, verificar, corrigir falhas e prosseguir até completar a tarefa. Não encerrar apenas com plano, diagnóstico preliminar, decisão técnica pendente ou sugestão de pesquisa que possa executar. Em bloqueio concreto, avisar o principal durante a execução, indicar tentativas e evidência e avançar a parte independente. O principal confere o resultado nos arquivos e nos testes, devolve pendências com critérios precisos e assume a correção se necessário. Uma resposta de encerramento do agente não comprova entrega. **Identidade obrigatória.** Antes de selecionar peças para uma vila ou destino central, definir uma experiência que dependa do lugar, com pista, escolha, ação, consequência e motivo para voltar. Se trocar o nome ou o monumento e a experiência continuar servindo para outra ilha, refazer. Preservar as ilhas selvagens. **GPT Image e ocupação · 18/12/2026.** Gerar agora referências em paralelo para as demais ilhas, inclusive enquanto Marés está em andamento. Em Marés usar as imagens do autor `porto.png` e `caveira.png`. Antes de cada geração, consultar ficha, caderno, habitantes e história. Incluir literalmente no prompt enviado ao GPT Image, preenchendo os colchetes com a decisão específica da ilha, “Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é [selvagem, de ocupação pontual ou povoada]. Mostre apenas [elementos previstos na ficha].” Para ilha selvagem, excluir cidade, vila, ruas, praça, casas e porto urbano. Destacar relevo, vegetação, fauna, grutas, água e descobertas naturais. Se houver ocupação pontual, listar somente as peças autorizadas, sem povoação ao redor. Nas povoadas indicar escala e funções próprias. Rejeitar e refazer qualquer imagem que invente urbanização. Registrar o prompt preenchido e a decisão na ficha.

## Diretrizes vigentes do autor · 18/12/2026
**Lote máximo · mínimo de 10 ilhas por hora, com o cuidado dos Pequeninos em cada ilha.** [Procedimento](../../.agents/skills/pirates-islands/references/lotes.md). **Biblioteca do autor · 18/12/2026.** Antes de cada ilha, inclusive ao retomá-la, conferir recursivamente `F:\Structure Pack`. O autor acrescenta arquivos continuamente. Atualizar com `python tools/smp_structure_pack.py`, abrir o filtro Structure Pack no [catálogo local](file:///F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/index.html) e comparar as novidades em 3D com a ficha e o destino. Procurar primeiro nos mods instalados, depois nos oito acervos, nas construções prontas da pasta e nos sites gratuitos conforme ESTRUTURAS.md. Incluir [Bloxelizer](https://bloxelizer.com/schematics) na pesquisa de schematics gratuitos após Phantom Node, Minecraft Schematics e Shulkr. Conferir também a página original dos arquivos do Bloxelizer que já estiverem na pasta. Registrar na ficha os caminhos relativos, origem e permissões conhecidas, adequação e descartes. Preservar os arquivos do autor. Não ativar pacotes, carregar mundos da pasta, construir substitutos ou presumir licença de redistribuição. Havendo lacunas, registrá-las e prosseguir a pesquisa.
Estas decisões prevalecem sobre as propostas históricas abaixo. O projeto já está em implementação. A seção 20 define dependências, [ETAPAS](ETAPAS.md) registra o estado de cada entrega e o [diário](../../PROGRESS.md) registra os ensaios. Preservar os presets, as alterações locais, os mundos dos jogadores e as evidências existentes.

**Identidade da ilha inteira.** Destino e foto obrigatórios. A estrutura de destino dita a linguagem arquitetônica de toda a civilização onde houver uma. Reprovar vila genérica com anexo temático. Cada casa precisa ter escala, fachada e uso distintos e coerentes. A visita deve sustentar muitos minutos de atividade e escolhas reais. Cronometrar em sobrevivência. Ver [critérios do autor](DECISIONS.md). **Prioridade atual.** O autor adiou o acabamento dos mapas completos e dos cortes na galeria. Priorizar agora todas as ilhas de Salmoura, sem retomar --whole-map nem LOD. Preservar mapas reais e capturas existentes. Adiar todos os ajustes de LOD até terminar as ilhas. A geração do Reino e das quatro praias e o primeiro acesso têm evidências próprias nas etapas 09 e 10. Consultar os resultados antes de repetir qualquer teste. O Vulcão pertence a Heliotrópio. Para mapas novos, planejar diâmetros de 1.000 a 2.900 blocos conforme a ilha e ampliar os mares em conjunto. Excluir microilhas intencionais. O preset SMP novo usa carta v2. Preservar a versão gravada nos mundos existentes. Consultar a seção 4.2 e [as medidas e a proposta](WORLD_ARCHITECTURE.md#escala-das-ilhas-e-dos-mares).

**Geração natural obrigatória.** A direção visual é um mundo cinematográfico de piratas inspirado em One Piece, com silhuetas reconhecíveis do convés, paisagens em camadas e surpresas pelo caminho. Nunca repetir praças, mesmo que pertençam a mod. A exceção para peças de vila de mod não autoriza copiar o conjunto. Escolher entre TODAS as estruturas do modpack após inspeção 3D. Ruínas, placas apontando para vilas reais e mansões são exemplos, não um catálogo fechado. Respeitar a proibição de abandono na capital. Definir em dados a seleção e os critérios de terreno de cada ilha. Variar por seed, costa, vegetação, relevo, distâncias e acesso, sem coordenadas fixas. Em cada única deve aparecer uma ocorrência de cada estrutura escolhida. Procurar alternativas de posição até obter implantação válida. Reprovar qualquer ausência ou duplicata. Verificar no mundo, pois uma reserva ou um registro isolado não prova que a estrutura ficou inteira. **Reutilização e identidade.** Seguir a ordem obrigatória por peça acima. A única exceção à proibição de reutilizar estruturas é uma peça de vila já existente em mod. Não repetir a planta da vila, nem disfarçar cópias por rotação, cor ou troca de bioma. Pesquisar e abrir referências cinematográficas de Minecraft específicas antes de cada ilha. Registrar fonte e decisões na ficha. Comparar a chegada pelo mar, a silhueta, a paisagem a pé e à noite com as referências e com outras ilhas da galeria. Variar por seed a posição dos núcleos conforme encostas, água e acessos, inclusive fora do centro. Distribuir muitas estruturas, flora, espécies e atividades próprias por habitat. Uma vila repetida com um monumento diferente reprova. Baratiê exige o restaurante flutuante em forma de peixe, cercado de mar aberto, sem ilha de terra. Circo, Palhaços e Coliseu exigem conjuntos prontos distintos. **Direção de arte e de jogo.** Toda ilha deve parecer natural, viva e coerente com o caderno. Usar e manter a [skill de criação de ilhas](../../.agents/skills/pirates-islands/SKILL.md). Em marcos únicos, combinar vários ambientes, flora característica, diferentes espécies e várias estruturas reconhecíveis distribuídas pelo terreno. Usar o bioma instalado como base, conservar seu cenário e acrescentar só o que dá identidade e função à ilha. Cada desembarque precisa oferecer algo que justifique navegar até lá. Quando a ficha prever esses elementos, distribuir várias estruturas, flora, espécies compatíveis e atividades que sustentem a visita. Separar de fato os mobs da superfície e das cavernas. Nas únicas, o autor pede 5× mais conteúdo. Como critério de trabalho, comparar a diversidade de descobertas jogáveis com uma repetível de escala semelhante. Registrar a referência, a contagem e a diferença na ficha. Não multiplicar automaticamente a população simultânea. Aplicar as seções 6, 9.1, 11 e 19 em conjunto.

**Continuidade.** Ao iniciar e depois de cada compactação, reler este plano inteiro, AGENTS.md, o diário e os documentos da tarefa. Ler as conversas compartilhadas do início ao fim. Se um link vier vazio, tentar o navegador e o histórico disponível e registrar o que faltar. Conferir o último pedido e o fim do diário com código, capturas e logs. Concluir a análise de ensaios já iniciados antes de repetir trabalho.

Antes de cada tarefa, consultar o diário. Depois de cada tarefa, inclusive tentativa malsucedida ou ajuste pequeno, registrar resultado, evidência e próximo passo exato. Manter alinhados [decisões](DECISIONS.md), ficha, relatório, etapas e [instruções de retomada](NEXT_AGENT_PROMPT.md). Acrescentar à [lista de repaginações](islands/REPAGINACOES.md) toda ilha que mereça outra revisão, com o motivo e o que conferir. Separar pendências de aprovação de melhorias futuras.

## 1. Visão do projeto

Li a [conversa compartilhada completa](https://chatgpt.com/share/6b231cfe-90d0-83ea-bf1b-9e04ed9ddbff), incluindo sua mensagem e a resposta do ChatGPT, recuperei seu prompt original inteiro após a compactação, conferi as 18 fotos do caderno, as 110 entradas da lista do Telegram e os 223 arquivos de mods instalados.

A proposta é transformar o mundo em um **RPG de exploração naval sandbox**, com economia entre jogadores, descobertas, perigos ambientais, civilizações, tecnologias e uma corrida pelas quatro Angel Pieces.

O objetivo é que um jogador consiga reconhecer uma ilha pelo horizonte, tenha um motivo para desembarcar, encontre algo que dificilmente conseguiria em outro lugar e saia com uma nova razão para navegar.

### Decisões consolidadas

| Característica | Definição |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.265 |
| Java | 21 |
| Nível do mar | Y=63, conforme sua confirmação |
| Geração terrestre | Natural atual com Tectonic |
| Espaçamento em Salmoura | 1.500 blocos |
| Espaçamento nos mares externos | 2.250 blocos |
| Superfície | Cinco mares |
| Céu | Três mares |
| Inferno | Cinco anéis horizontais |
| Angel Pieces | Quatro únicas no servidor |
| Jogadores simultâneos | Até nove inicialmente |
| Duração pretendida | Várias semanas de exploração |
| Progressão | Livre, sem bloqueios por calendário |
| Recursos exclusivos | Origem restrita, comércio e processamento livres |
| Navios | Continuidade física do Sable como prioridade |
| Ice and Fire | Excluído integralmente |

As versões anteriores da lore que mencionavam cinco fragmentos, dois mares celestes e sete camadas infernais ficam registradas como versões antigas.

---

## 2. Diagnóstico do projeto atual

A inspeção do código revelou uma base mais avançada do que a descrição original do `AGENTS.md`.

O mod já possui geração natural, controle costeiro, integração com Tectonic, edição de terreno, distribuição de biomas, estruturas personalizadas, cavernas configuráveis, Log Pose, registro de dungeons e ferramentas de testes.

Todo esse trabalho será preservado.

### Problemas que precisam ser resolvidos primeiro

| Problema encontrado | Solução planejada |
|---|---|
| `AGENTS.md` descreve configurações antigas | Atualizar as instruções para refletir o preset natural escolhido |
| Salmoura atualmente vai de Z=-2.000 a Z=2.000 | Manter inicialmente e parametrizar suas dimensões |
| A distribuição atual pode deixar o Américio sem ilhas | Corrigir a ocupação das faixas polares no novo preset |
| Log Pose possui apenas três mares | Estender a navegação para todas as regiões |
| Minérios de outros mods podem surgir indiscriminadamente | Centralizar permissões de geração |
| Sable de compilação está na versão 2.0.5 e o instalado na 2.0.6 | Alinhar e validar a integração |
| AeroPortals está disponível para compilação, mas ausente do modpack atual | Implementar a travessia sem depender dele |
| O céu e o Nether atuais não possuem a geografia desejada | Criar geradores especializados |
| Studio possui funcionalidades voltadas a versões anteriores da geração | Adaptar progressivamente ao novo sistema |

Reproduzindo matematicamente a distribuição atual de `IslandMath`, encontrei a seguinte estimativa de posições válidas antes das alterações.

| Mar | Posições |
|---|---:|
| Polo Américio | 0 |
| Larimar | 52 |
| Salmoura | 40 |
| Heliotrópio | 55 |
| Polo Selênio | 12 |
| **Total** | **159** |

Isso ainda precisa ser confirmado dentro do Minecraft. A distribuição polar será corrigida antes da produção das ilhas.

Será criado um preset adicional chamado **Piratas — Mundo SMP**, mantendo os presets atuais disponíveis e preservando as alterações locais já existentes no projeto.

---

## 3. Fase zero — Documentação permanente e continuidade entre IAs

Essa será obrigatoriamente a primeira tarefa da implementação.

Criar a seguinte organização no projeto.

```text
PiratesWorldGen/
├── PROGRESS.md
├── AGENTS.md
└── docs/
    └── smp/
        ├── README.md
        ├── MASTER_PLAN.md
        ├── DECISIONS.md
        ├── NEXT_AGENT_PROMPT.md
        ├── WORLD_ARCHITECTURE.md
        ├── MOD_INVENTORY.md
        ├── PROGRESSION.md
        ├── ECONOMY.md
        ├── LORE.md
        ├── ANGEL_PIECES.md
        ├── REFERENCES.md
        ├── references/
        │   ├── notebook/
        │   ├── original-request/
        │   ├── conversation/
        │   ├── structures/
        │   └── mod-research/
        ├── regions/
        ├── islands/
        │   ├── surface/
        │   ├── sky/
        │   └── hell/
        ├── resources/
        ├── creatures/
        ├── structures/
        ├── events/
        ├── issues/
        └── qa/
            ├── screenshots/
            ├── maps/
            ├── performance/
            └── reports/
```

Guardar as 18 imagens originais, uma transcrição individual de cada página, o prompt integral, a lista do Telegram e as decisões extraídas da conversa.

Cada ideia receberá um identificador, uma referência de origem e uma situação de implementação.

### Regra obrigatória de progresso

**Toda tarefa, inclusive a menor alteração possível, deverá atualizar o `PROGRESS.md`.**

Isso inclui adicionar um minério, corrigir uma coordenada, trocar uma árvore, investigar um erro, testar uma estrutura ou ajustar uma configuração.

Cada registro conterá:

- Data, identificador e responsável.
- Objetivo da tarefa.
- Arquivos envolvidos.
- O que foi alterado e por qual motivo.
- Testes realizados e resultados reais.
- Evidências disponíveis.
- Problemas pendentes.
- Próxima ação exata.

Utilizar os estados `PENDENTE`, `EM ANDAMENTO`, `IMPLEMENTADO`, `EM TESTE`, `VALIDADO` e `BLOQUEADO`.

Uma ilha só poderá ser marcada como validada após inspeção visual e funcional.

### Prompt permanente para a próxima IA

O arquivo `NEXT_AGENT_PROMPT.md` terá como base:

> Você está continuando o desenvolvimento do PiratesWorldGen para o SMP de piratas. Leia integralmente AGENTS.md, PROGRESS.md, docs/smp/README.md, MASTER_PLAN.md, DECISIONS.md e a documentação da tarefa atual.
>
> Consulte as referências originais relacionadas à tarefa antes de implementar. Preserve a geração natural, o trabalho existente, a física naval e as decisões já aprovadas.
>
> O preset SMP utiliza Y=63 e o espaçamento natural atual. Existem cinco mares de superfície, três mares celestes, cinco anéis infernais e quatro Angel Pieces únicas.
>
> Descubra o estado real do código antes de retomar. Não presuma que uma tarefa está terminada apenas porque existe código para ela.
>
> Continue a primeira tarefa pendente cuja dependência esteja concluída. Verifique os IDs reais dos mods instalados. Nunca invente IDs de recursos existentes.
>
> Atualize PROGRESS.md após cada tarefa, inclusive correções mínimas. Registre decisões, testes, capturas, limitações e o próximo passo. Preserve os arquivos modificados anteriormente por outras pessoas.
>
> Cada ilha deve ter identidade, motivo de visita, recursos exclusivos, população coerente, cavernas apropriadas e validação dentro do Minecraft.
>
> Antes de encerrar, deixe o projeto em um estado compreensível para outra IA continuar imediatamente.

---

## 4. Fase 1 — Arquitetura geográfica do mundo

Primeiro será construída a infraestrutura completa das regiões. A produção em massa das ilhas começará depois que essa infraestrutura estiver validada.

### 4.1. Superfície

A organização seguirá o desenho do caderno.

```text
                  NORTE
        ╭──────────────────────╮
        │    POLO AMÉRICIO     │
        │   Azul muito escuro  │
        ├──────────────────────┤
        │                      │
        │       LARIMAR        │
        │     North Tear       │
        │                      │
        ├──────────────────────┤
        │       SALMOURA       │
        │      Brine Tear      │
        │          ◇           │
        │        ◇ ♜ ◇         │
        │          ◇           │
        ├──────────────────────┤
        │                      │
        │     HELIOTRÓPIO      │
        │      South Tear      │
        │                      │
        ├──────────────────────┤
        │    POLO SELÊNIO      │
        │    Verde profundo    │
        ╰──────────────────────╯
                   SUL
```

| Região | Identidade | Principal dificuldade |
|---|---|---|
| Salmoura | Tropical, comercial, acolhedora | Aprender a sobreviver e navegar |
| Larimar | Gelada, azul, instável, marítima | Frio, tempestades, gelo e montanhas |
| Heliotrópio | Verde, exuberante, perigosa e estranha | Veneno, anomalias, calor e criaturas |
| Américio | Polar, escura, silenciosa e ancestral | Sobrevivência extrema e escuridão |
| Selênio | Verde profundo, sobrenatural e corrompida | Mutação, ruínas e ameaças sobrenaturais |

Larimar e Heliotrópio serão caminhos intermediários paralelos. Cada um oferecerá tecnologias, recursos e desafios que incentivam a exploração do outro.

### 4.2. Escala ajustável

Criar um `WorldLayout` versionado contendo:

- Limites de cada mar.
- Espaçamento e resolução das células.
- Diâmetros mínimos e máximos.
- Margens de navegação.
- Densidade de ocupação.
- Posições reservadas.
- Escala das regiões celestes e infernais.
- Distâncias de segurança entre estruturas.

A tabela registra os diâmetros históricos. A nova meta do autor é 1.000 a 2.900 blocos por ilha, preservando exceções pequenas. Reservar extensões maiores para casos justificados depois de medir rotas e desempenho.

| Categoria | Diâmetro inicial sugerido |
|---|---:|
| Ilhas dos náufragos | 35–55 |
| Microilhas especiais | 20–120 |
| Salmoura natural | 250–500 |
| Mares externos naturais | 400–800 |
| Reino Central | 600–750 |
| Ilhas monumentais | 800–1.200, com reserva de espaço |
| Arquipélagos | Conjunto de ilhas dentro de uma área reservada |

Versionar a carta e ajustar as faixas, barreiras, distâncias e cobertura de chunks em conjunto. Validar diâmetro emerso, capacidade, variação por seed e corredores navegáveis. O parâmetro size_percent sozinho não atende à meta. Mundos existentes manterão sua versão geográfica para evitar cortes no terreno e destruição de construções.

---

## 5. Fase 2 — Céu, Inferno e travessia com Sable

Essa é a etapa de maior risco técnico do projeto. Será prototipada antes de produzir dezenas de ilhas.

### 5.1. Arquitetura de travessia

A preferência confirmada é evitar telas de carregamento e preservar a continuidade dos navios.

A solução principal será utilizar **regiões geográficas isoladas no mesmo `ServerLevel`**, com coordenadas locais e altitude virtual.

```text
                  CÉU
           Altitude virtual
             Y=2.048+
                 ↑
          Camada de nuvens
                 ↑
            SUPERFÍCIE
               Y=63
                 ↓
          Ilha do Vulcão
                 ↓
              INFERNO
           Mar de lava
```

Internamente, cada região possuirá um espaço reservado em X/Z, suficientemente distante das demais. A superfície continuará utilizando as coordenadas normais.

O céu e o inferno terão seus próprios cálculos de terreno, clima, iluminação, biomas, mapas e navegação.

A passagem deverá:

1. Detectar a entrada do navio na região de transição.
2. Preparar os chunks de destino de maneira assíncrona.
3. Utilizar nuvens, fumaça ou neblina como transição visual.
4. Transferir o corpo físico completo do Sable.
5. Preservar rotação, velocidade, passageiros, inventários e máquinas.
6. Reposicionar os jogadores relativamente ao convés.
7. Sincronizar os clientes.
8. Liberar os chunks temporariamente carregados.

A API instalada do Sable possui operações de teleporte do corpo físico e leitura das velocidades linear e angular. Isso oferece uma base para o protótipo.

Serão tratados explicitamente os navios compostos, máquinas conectadas, âncoras, passageiros em movimento e desconexões durante a passagem.

Caso o destino ainda não esteja disponível, o navio permanecerá em uma zona segura de transição. Falhas deverão produzir retorno seguro à origem, sem duplicar ou apagar o navio.

A alternativa com dimensões reais será mantida como contingência técnica. O [Create AeroPortals](https://www.curseforge.com/minecraft/mc-mods/create-aeroportals) oferece recursos relacionados à transferência de sublevels, mas não está instalado atualmente.

**Limitação importante:** a continuidade perfeita ainda precisa ser demonstrada em jogo. O plano não considera esse problema resolvido apenas pela existência da API.

### 5.2. Céu

O céu terá geração própria de ilhas flutuantes, com bases rochosas suspensas, nuvens sólidas, cascatas, cavernas internas, correntes de vento e espaços de navegação aérea.

| Mar | Característica |
|---|---|
| Mar Claro | Civilizações celestes, engenharia, mineração e aprendizado do voo |
| Mar Branco | Tempestades, energia, grandes reservas tecnológicas e travessias difíceis |
| Afrodite | Nuvens, líquidos celestes, resistência extrema, chefes e tesouros |

A distribuição seguirá o caderno, com Afrodite ao norte, Mar Branco no centro e Mar Claro ao sul.

Cada mar terá uma divindade rival e sua própria ilha com portão.

### 5.3. Primeira subida

Para impedir que o jogador precise de um barco voador antes de conseguir desbloqueá-lo, haverá uma rota inicial natural.

A Ilha da Cachoeira e o sistema de correntes ascendentes permitirão alcançar o Mar Claro utilizando uma embarcação preparada para a subida.

A primeira viagem será perigosa e parcialmente guiada. Depois de obter a tecnologia celeste, o jogador terá liberdade de voo.

### 5.4. Inferno

O Inferno será acessado pela Ilha do Vulcão, localizada em Heliotrópio.

Terá cinco regiões concêntricas horizontais.

```text
╭──────────────────────────────────────╮
│               LUXÚRIA                │
│   ╭──────────────────────────────╮   │
│   │          FLEGETONTE          │   │
│   │   ╭──────────────────────╮   │   │
│   │   │      CEMITÉRIO       │   │   │
│   │   │   ╭──────────────╮   │   │   │
│   │   │   │    LIMBO     │   │   │   │
│   │   │   │   ╭──────╮   │   │   │   │
│   │   │   │   │NÚCLEO│   │   │   │   │
│   │   │   │   ╰──────╯   │   │   │   │
│   │   │   ╰──────────────╯   │   │   │
│   │   ╰──────────────────────╯   │   │
│   ╰──────────────────────────────╯   │
╰──────────────────────────────────────╯
```

O mar de lava será contínuo. Existirão rotas navegáveis entre a extremidade e o núcleo.

| Anel | Biomas e ambientação | Conteúdo |
|---|---|---|
| Luxúria | Florestas carmesins, `infernal_holt`, `undergrowth` | Civilizações piglins, mercados, madeira e ouro infernal |
| Flegetonte | `erupting_inferno`, `blackstone_basin`, deltas de basalto | Gêiseres, rios de magma, blazes, striders e criaturas vulcânicas |
| Cemitério | Soul Sand Valley, `ash_forest`, ruínas | Fortalezas, túmulos, espíritos, esqueletos e rios de almas |
| Limbo | `withered_abyss`, `mycotoxic_undergrowth`, abismos | Escuridão, pontes, árvores mortas, crânios gigantes e netherite |
| Núcleo | `crystalline_chasm`, `redstone_abyss`, magma luminoso | Calor extremo, império infernal, chefe e Angel Piece |

Os biomas serão adaptados de Biomes O' Plenty, Regions Unexplored, Luminous Nether e Minecraft.

Os mobs de Alex's Mobs, Luminous Nether e Cataclysm serão distribuídos conforme o ambiente.

A travessia exigirá revestimento térmico e propulsão apropriada. A flutuação em lava deverá ser implementada e validada conjuntamente com a física naval, pois a implementação atual possui verificações específicas para água.

O portal vanilla do Nether e outras formas de contornar a progressão deverão ser controlados exclusivamente no preset SMP.

---

## 6. Fase 3 — Sistema universal de ilhas

Cada ilha terá uma definição própria. O sistema deixará de depender apenas da identidade do bioma para determinar seu conteúdo.

### Ocorrência e distância entre ilhas

- Cada marco com identidade própria ocupa uma posição exclusiva no mapa inteiro por seed. A Rosquinha e a Árvore da Vida são exemplos. O Reino Central é fixo. O grupo dos Náufragos reserva exatamente quatro praias.
- Ilhas definidas apenas por biomas dos mods são repetíveis. Cada perfil deve aparecer pelo menos duas vezes no mar permitido, com suas próprias listas explícitas de minérios, criaturas de superfície e criaturas de caverna. Lista vazia proíbe a origem local. Continuam livres o transporte, o processamento e o comércio.
- Reservar os marcos antes de preencher as vagas. Distribuir cópias por frequência e distância, evitando vizinhas iguais e considerando também o bioma usado por marcos próximos. Se faltar espaço para as ocorrências obrigatórias, apontar o mar e a capacidade.
- Validar em 100 seeds a contagem de cada identidade, as exceções fixas, a distância mínima observada entre cópias, a estabilidade da carta e as permissões locais. Conferir a geração real com o modpack em etapa separada.

### Por que desembarcar e por que voltar

Para cada ficha, descrever o que se reconhece do mar, o que o jogador faz em terra e o que pode levar, descobrir, aprender ou negociar. Ligar a atividade à progressão de exploração e comércio. Confirmar a obtenção real em jogo. Uma lista de permissões, uma fachada ou um nome temático, por si só, não demonstram essa atividade.

| Tipo | Elementos que precisam aparecer | Variação esperada |
|---|---|---|
| Marco único | Uma paisagem identificável e uma atividade ou recompensa própria, coerente com o conceito original | Costa, relevo, vegetação e implantação acompanham a seed sem perder a identidade |
| Ilha repetível de bioma | Cada cópia oferece o diferencial daquele bioma, como uma espécie, flora colhível, produção ou recurso característico | Maior liberdade de relevo, densidade, microambientes e peças adequadas. Variar entre ocorrências da mesma seed e entre seeds |

Se o diferencial depender apenas de um sorteio raro, conferir que cada ocorrência oferece condições reais de acesso a ele. Não transformar exclusividade local em proibição de transportar ou comercializar.

### Ocupação e paisagem

- Proibido reutilizar praças. Exigir uma ocorrência de cada estrutura selecionada para uma ilha única, em local escolhido por seed e terreno. Evitar praças vazias, recortes retangulares, grandes terrenos nivelados e caminhos sem destino. Adaptar as fundações ao relevo e aproveitar clareiras naturais. Variar pontos de interesse e vistas entre costa, interior e encostas.
- Onde houver ocupação central, criar uma vila inteira, com moradias, atividades, serviços e caminhos que chegam a portas, pontos de trabalho e desembarques. O autor rejeitou a repetição de três construções pequenas isoladas no centro. Respeitar a escala e a vida do lugar.
- Em toda ilha, prever estruturas fora do núcleo, inclusive nas que já têm vila. Escolher as peças pela atividade e pelo bioma, variar posição e orientação conforme a seed e verificar suporte, acessos e interiores. Respeitar exceções explícitas, como a Preguiça. Nas ilhas de natureza, preservar o ambiente. Podem surgir diversas estruturas compatíveis, distribuídas segundo o terreno e a função. Uma cabana, um ninho ou um pomar precisam fazer sentido onde aparecem. Evitar impor uma vila a todo bioma.
- Antes de cada ilha, executar `python tools/smp_island.py <id>`, consultar [referências](islands/REFERENCIAS.md), [estruturas](islands/ESTRUTURAS.md), o [pedido original](references/original-request/PEDIDO.md), fotos indicadas, [QA de montanhas](qa/reports/QA_MONTANHAS.md) e as seis paisagens. Pesquisar referências cinematográficas próprias da ilha e registrar fontes e decisões na ficha. Para reinos, reabrir [a imagem do Reino Central](references/reino-central.png).
- Seguir a ordem obrigatória do [guia](islands/ESTRUTURAS.md). Verificar integridade, procedência e exclusividade. Preservar a capital habitada sem ruínas ou variantes abandonadas.

### Componentes principais

| Componente | Responsabilidade |
|---|---|
| `WorldLayout` | Organização global das regiões |
| `IslandDefinition` | Identidade e regras individuais |
| `IslandPlacementPlanner` | Distribuição e reservas geográficas |
| `IslandTerrainProfile` | Relevo, litoral e formato |
| `IslandResourceProfile` | Minérios e materiais |
| `IslandPopulationProfile` | Fauna, inimigos e população |
| `IslandCaveProfile` | Cavernas independentes |
| `IslandStructureProfile` | Vilas, construções e dungeons |
| `IslandDifficulty` | Perigo e recompensa |
| `OceanRegionDefinition` | Biomas e fenômenos marítimos |
| `WorldProgressionData` | Estado persistente da temporada |

As definições serão carregadas por datapacks com validação por codecs e registros, seguindo a arquitetura de [registros do NeoForge](https://docs.neoforged.net/docs/1.21.1/concepts/registries/).

### Ficha individual de cada ilha

Cada uma deverá definir:

- Nome, identificação, inspiração e história ambiental.
- Mar permitido e raridade.
- Tamanho e formato.
- Biomas-base.
- Clima e vegetação.
- Blocos de superfície e de profundidade.
- Recursos permitidos.
- Recursos exclusivos.
- Mobs diurnos, noturnos, aquáticos e subterrâneos.
- Estruturas e civilização.
- Perigo ambiental.
- Tesouros e recompensas.
- Chefe ou desafio, quando existir.
- Motivo para retornar.
- Critérios de validação visual.

### Exemplo de definição

Uma Ilha dos Macacos poderá ter carvão, redstone e cobre, com árvores enormes, casas suspensas, bananas e macacos.

Ela não poderá gerar diamante, ouro, esmeralda, platina, mithril ou urânio.

A Ilha Real não terá minérios. Seu valor estará no comércio, nos serviços, nos segredos e nos tesouros.

A Ilha Radioativa oferecerá recursos industriais específicos, mas exigirá preparação ambiental para exploração.

---

## 7. Fase 4 — Distribuição de recursos e progressão

### 7.1. Exclusividade real

As permissões serão aplicadas a todas as fontes relevantes.

- Geração vanilla e modificada de minérios.
- Veios grandes e depósitos especiais.
- Minérios adicionados por modificadores de bioma.
- Blocos substitutos de minérios de outros mods.
- Baús, pesca, recompensas e drops.
- Comércio de NPCs.
- Processamento industrial e receitas alternativas.
- Estruturas que usam materiais valiosos como decoração.

A inspeção já confirmou que Create Propulsion possui geração de platina associada a biomas do Overworld e Iron's Spells possui geração global de mithril.

Essas regras precisarão ser compatibilizadas utilizando os mecanismos de [modificadores de biomas do NeoForge](https://docs.neoforged.net/docs/1.21.1/worldgen/biomemodifier/), filtros locais e geração controlada pelo preset.

Evitar a solução pesada de gerar todos os minérios e posteriormente percorrer o mundo inteiro para apagá-los.

### 7.2. Matriz inicial de recursos

| Região | Recursos característicos | Exclusividade proposta |
|---|---|---|
| Salmoura | Ferro, carvão, cobre, agricultura, sal | Sal marinho especial e fibras navais iniciais |
| Larimar | Zinco, gelo, ferro, magnetismo | Cristal criogênico |
| Heliotrópio | Petróleo, vegetação rara, ouro localizado | Urânio natural e resina tropical |
| Américio | Diamantes, gelo profundo, relíquias | Núcleo de geada |
| Selênio | Magia, corrupção e minerais raros | Mithril natural |
| Mar Claro | Minérios leves e tecnologia aérea | Platina natural |
| Mar Branco | Energia, cristais de pressão | Condensado de tempestade |
| Afrodite | Líquidos, materiais resistentes | Essência Omni |
| Luxúria | Ouro infernal, quartzo, madeira | Liga piglin |
| Flegetonte | Magma, blaze e combustível | Catalisador vulcânico |
| Cemitério | Ossos, almas e cinzas | Essência espectral |
| Limbo | Detritos ancestrais | Netherite natural |
| Núcleo | Materiais térmicos superiores | Coração infernal |

Os nomes de recursos originais são propostas de design e precisarão ser registrados caso ainda não existam.

As pessoas poderão transportar, vender, comprar e processar todos esses recursos depois que forem obtidos legitimamente.

### 7.3. Dificuldade por distância

A distância será calculada a partir do centro lógico de cada região.

Na superfície, o perigo crescerá com a distância radial, independentemente do mar.

```text
Perigo final =
    dificuldade regional
    + dificuldade por distância
    + perigo específico da ilha
    + modificadores ambientais
```

A distância será normalizada conforme o tamanho configurado do mapa, permitindo futuras expansões.

| Distância inicial | Experiência pretendida |
|---|---|
| 0–2.000 | Aprendizado e abastecimento |
| 2.000–5.000 | Primeiras expedições |
| 5.000–9.000 | Exploração intermediária |
| 9.000–13.000 | Expedições exigentes |
| 13.000–17.000 | Regiões extremas |
| Acima de 17.000 | Descobertas lendárias |

Nos anéis infernais, a progressão será invertida e aumentará em direção ao núcleo.

A dificuldade alterará composição de encontros, perigos ambientais, raridade das estruturas, qualidade de recompensas e comportamento dos inimigos. Evitar multiplicadores excessivos de vida.

Uma ilha distante de Salmoura poderá superar em dificuldade uma ilha inicial de Larimar.

### 7.4. Economia para nove jogadores

Para evitar que uma única tripulação esgote o servidor:

- Recursos essenciais terão pelo menos três fontes geograficamente independentes.
- Recursos regionais importantes terão pelo menos duas ilhas produtoras, quando a geografia permitir.
- Chefes poderão oferecer recompensas repetíveis com limites.
- Exploração inédita continuará oferecendo os melhores tesouros.
- Contratos, pesca e comércio garantirão alternativas econômicas.
- Regeneração futura de recursos preservará construções e áreas reivindicadas.

As Angel Pieces continuarão sendo exceções únicas.

---

## 8. Fase 5 — Ilha Central e início do jogador

### 8.1. Reino Central

A Ilha Central será o coração econômico e social do SMP.

Nome provisório sugerido: **Reino de Porto Real**.

```text
                    Ilha Norte
                        🌴
                         │
                Porto da Coroa
                         │
              ╭───────────────╮
              │    Castelo    │
              │               │
 Ilha Oeste ──│ Banco   Praça │── Ilha Leste
      🌴      │               │      🌴
              │ Mercado Docas │
              ╰───────────────╯
                         │
                    Estaleiro
                         │
                        🌴
                     Ilha Sul
```

O centro lógico estará em X=0 e Z=0, com as quatro ilhas iniciais em posições cardeais, aproximadamente 650 blocos do centro.

A implantação respeitará a distância da costa do reino e os corredores dos navios.

### Distritos

| Distrito | Função |
|---|---|
| Castelo | Governo, tesouro, eventos e lore |
| Praça Central | Lobby, encontros e anúncios |
| Banco | Depósitos, saques e proteção de dinheiro |
| Mercado | Comércio de recursos e produtos |
| Porto | Atracação e chegada de jogadores |
| Estaleiro | Reparos e aquisição de projetos |
| Doca seca | Construção naval |
| Taverna | Contratos, rumores e recrutamento |
| Cartografia | Mapas e informações de ilhas |
| Quartel | Marinha, recompensas e prisões futuras |
| Biblioteca | Registros históricos |
| Bairro residencial | Casas e futuros cidadãos |
| Mercado de jogadores | Lojas e leilões futuros |
| Farol | Orientação visual a grande distância |

A ilha terá ruas conectadas, caminhos internos, muralhas, jardins, telhados variados, construções com interiores e uma silhueta reconhecível a partir do mar.

O centro terá proteção contra PvP, destruição e geração natural de monstros. Não haverá mineração lucrativa.

Os cidadãos personalizados serão adicionados posteriormente, conforme solicitado.

### Construção do reino

Investigar construções compatíveis em:

- [Phantom Node Marketplace](https://market.phantom-node.com/explore?q=lobby)
- [Minecraft Schematics](https://www.minecraft-schematics.com)
- [Shulkr](https://www.shulkr.com/en) e [Bloxelizer](https://bloxelizer.com/schematics)

Selecionar somente construções com licença compatível, registrar autoria e verificar todos os blocos utilizados.

Caso nenhuma corresponda ao estilo desejado, construir um reino modular original utilizando estruturas NBT, peças arquitetônicas e geração de ruas.

### 8.2. As quatro ilhas iniciais

Todas terão:

- Areia.
- Palmeiras.
- Pequenas variações naturais na costa.
- Uma jangada quebrada previamente montada.
- Física ativa do Sable.
- Ausência de velas.
- Ausência de minérios e monstros.
- Visibilidade do Reino Central.

Uma pequena cabana poderá ser acrescentada posteriormente para o prólogo.

O jogador será distribuído entre as quatro ilhas por um sistema persistente que equilibre a população.

A jangada utilizará a montagem real do `SubLevelAssemblyHelper` do Sable, depois da geração do chunk e na thread do servidor.

Ela deverá possuir flutuação e movimentação inicial por remo. O pacote instalado contém `create_high_seas:oar_of_boat`, que será o primeiro candidato de integração.

Cada novo jogador terá acesso garantido a uma jangada, mesmo quando os nove participantes entrarem em sequência. A reposição será controlada para evitar duplicações e exploração econômica.

---

## 9. Fase 6 — Catálogo mestre de ilhas

O catálogo inicial será composto por mais de 120 conceitos e variantes, incluindo suas referências e novas propostas.

Os nomes e associações regionais abaixo são a distribuição inicial. Cada conceito receberá sua própria ficha antes da implementação.

### 9.1. Mar de Salmoura

**Lote 01.** [QA e fichas das dez ilhas](qa/reports/QA_SALMOURA.md). São objetivos de jogo a verificar. Campos precisa sustentar colheita e abastecimento. Ovo precisa oferecer criação de galinhas, ovos e descoberta de ninhos na pastagem oval. Papagaios deve premiar a exploração do pomar e das copas. Pandas e Pandas Vermelhos precisam de habitats distintos com as espécies certas. Tropical deve ter uma enseada e uma vila costeira com atividades. Preservar a piada de um único bloco emerso na Preguiça.

**Revisões reservadas.** Por decisão do autor, manter os materiais provisórios, inclusive o concreto, e deixar Coco e Queijo para vistoria posterior, incluindo interiores. O conceito comestível permanece como referência futura. Música deve ter função musical e vila jogável. Guardar os efeitos especiais para uma revisão futura. Música e Violão são ilhas distintas.

Região de sobrevivência, civilizações, profissões, primeiros mistérios e desenvolvimento naval.

| Ilha | Identidade e motivo de visita |
|---|---|
| Reino Central | Banco, mercado, castelo e porto |
| Quatro Ilhas dos Náufragos | Início do jogador |
| Ilha dos Campos | Agricultura, celeiros e plantações gigantes |
| Ilha Tropical | Água cristalina, palmeiras e resorts |
| Ilha dos Papagaios | Aves, frutas e ninhos raros |
| Ilha dos Pandas | Floresta de bambu |
| Ilha dos Pandas Vermelhos | Bosque montanhoso e fauna especial |
| Ilha do Ovo | Formação oval, galinhas e ninhos |
| Ilha do Queijo | Cavernas amarelas, ratos e alimentos |
| Ilha da Preguiça | Um único bloco com segredo |
| Ilha Coco | Coco gigante oco e comestível |
| Ilha da Música | Bardos, instrumentos e comércio musical |
| Ilha Violão | Formato reconhecível e desafio sonoro |
| Ilha do Amor | Jardins, flores e encontros sociais |
| Ilha Linda | Campos floridos e tesouros escondidos |
| Ilha das Mulheres | Civilização especializada em arco e flecha |
| Ilha dos Homens | Civilização naval e competições |
| Ilha do Guarda-Chuva | Formação peculiar que protege uma vila da chuva |
| Ilha Real Dominada | Antiga corte de Salmoura tomada por piratas, muito difícil, no extremo do mar. O único reino ativo de Salmoura é o Central. |
| Ilha Pirata | Mercado clandestino e porto hostil |
| Baratiê | Restaurante flutuante em forma de peixe, em mar aberto, com salão e cozinha acessíveis |
| Ilha do Cassino | Minijogos com moeda interna |
| Ilha do Parque | Parque abandonado, roda-gigante e dinheiro escondido |
| Ilha do Circo | Tendas, espetáculos e desafios |
| Ilha dos Palhaços | Circo hostil próprio, esfera negra e ilusões, sem reutilizar a lona da Ilha do Circo |
| Ilha do Mangue | Pesca, crustáceos e raízes |
| Ilha dos Pequeninos | Casas dentro de colinas e árvores altas |
| Ilha da Favela | Construções verticais coloridas e rotas estreitas |
| Ilha da Grécia | Templos, colunas e comércio |
| Ilha do Coliseu | O Coliseu gigante forma quase toda a ilha. Competições e desafios terrestres próprios |
| Ilha das Estações | Quatro quadrantes climáticos |
| Ilha do Japão | Vila tradicional e sakuras |
| Ilha dos Espadachins | Dojo, mestres e desafios |
| Ilha do Farol | Neblina, sinalização e naufrágios |
| Ilha dos Peixes | Vila de pescadores e espécies regionais |


Novas propostas:

- **Ilha dos Estaleiros Abandonados**, com esqueletos de embarcações, ferramentas e peças navais.
- **Ilha das Marés**, cuja entrada de uma gruta depende da condição do mar.
- **Ilha dos Correios**, com mapas, mensagens, encomendas e futuras rotas de corvos.
- **Ilha dos Moinhos**, com agricultura e máquinas Create integradas à paisagem.

### 9.2. Mar Larimar

Região de gelo, tempestades, exploração vertical, conhecimento e engenharia.

| Ilha | Identidade e motivo de visita |
|---|---|
| Ilha de Gelo | Lagos congelados e gelo compacto |
| Ilha Iceberg | Grande formação de gelo com interior explorável |
| Montanhas de Gelo | Picos, minério de ferro e esmeraldas |
| Ilha Nevada | Avalanches, animais e tempestades |
| Ilha de Neve | Florestas, yetis e monstros gelados |
| Ilha de Natal | Presentes, pinheiros e civilização festiva |
| Ilha da Névoa | Assassinos escondidos e equipamento de visão |
| Ilha da Escalada | Montanha monumental com recompensa no topo |
| Ilha da Tempestade | Chuva permanente, vento e relâmpagos |
| Ilha Elétrica | Descargas mesmo sem chuva e máquinas antigas |
| Ilha do Relógio | Tempo local irregular e crescimento acelerado |
| Ilha Opalina | Cristais iridescentes e cavernas luminosas |
| Ilha dos Magos | Torres, livros, professores e comércio mágico |
| Ilha da Estrela | Magos hostis e monumento estelar |
| Ilha da Fonte | Águas especiais e cavernas minerais |
| Ilha da Cachoeira | Corrente ascendente para o céu |
| Ilha de Poseidon | Templo marítimo e ruínas profundas |
| Ilha das Sereias | Recifes, cantos e habitantes aquáticos |
| Ilha Submersa | Civilização submarina abandonada, água-viva e tesouros |
| Ilha dos Fósseis Subaquáticos | Ossadas monumentais e arqueologia |
| Fortaleza Subaquática | Exploração avançada com submarinos |
| Ilha dos Redemoinhos | Correntes circulares e passagem secreta |
| Ilha do Tornado | Formação de tempestades locais |
| Ilha das Torres Gigantes | Pontes entre torres e disputas elevadas |
| Ilha Real de Larimar | Grande reino de fiorde, estaleiros de gelo e bairros nas encostas de coníferas. Sem minérios. |
Novas propostas:

- **Cemitério das Baleias**, com esqueletos em escala monumental e cavernas ósseas.
- **Ilha das Agulhas Magnéticas**, onde a navegação sofre interferência.
- **Observatório Boreal**, com instrumentos meteorológicos e mapas celestes.
- **Ilha da Geleira Partida**, com um navio antigo preservado dentro do gelo.
- **Porto dos Quebra-Gelos**, especializado em revestimentos e tecnologia criogênica.

### 9.3. Mar Heliotrópio

Região verde, tropical, exuberante, imprevisível e biologicamente estranha.

| Ilha | Identidade e motivo de visita |
|---|---|
| Ilha do Vulcão | Entrada para o Inferno, piglins e chefe de fogo |
| Ilha das Cobras | Vegetação fechada, veneno e cavernas |
| Ilha dos Macacos | Casas nas árvores, bananas e macacos |
| Selva Exótica | Vegetação fechada até o mar, sem praia |
| Little Garden | Gigantes, dinossauros e plantas primitivas |
| Ilha Jurássica | Fósseis, arqueologia e espécies antigas |
| Ilha dos Insetos | Colônias, formigueiros e criaturas enormes |
| Ilha das Aranhas | Labirintos de teias e ninhos |
| Ilha das Flores Gigantes | Flores gigantes e animais fantasiosos |
| Massive Garden | Vegetação colossal, criaturas pequenas e grandes veios |
| Ilha da Árvore da Vida | Árvore colossal, frutos pendurados e dungeon interior |
| Ilha da Árvore Gigante | Civilização vertical construída na copa |
| Ilha Elefante | Formação monumental e fauna exótica |
| Jaya | Silhueta de caveira, três eras de vegetação e civilização |
| Ilha Indígena | Comunidade original, cabanas e fauna tropical |
| Ilha do Folclore | Lendas brasileiras e fenômenos regionais |
| Ilha das Miragens | Cores variáveis, cogumelos e ilusões |
| Ilha de Cabeça para Baixo | Mina invertida e mecanismo de restauração |
| Ilha Doce | Doces, habitantes de biscoito e castelo |
| Ilha do Egito | Templos, tumbas e civilização desértica |
| Deserto Infinito | Pirâmides, calor, petróleo e escassez de água |
| Cactos Finados | Duas metades separadas por rio e cactos monumentais |
| Ilha do Redemoinho de Areia | Vórtice central e baixa visibilidade |
| Ilha do Oeste | Cânions e postos comerciais |
| Ilha do Velho Oeste | Cidade, minas e trilhas abandonadas |
| Ilha Queimada | Sol intenso, vegetação carbonizada e calor |
| Ilha de Fogo | Blazes, carvão e vegetação resistente |
| Ilha do Lixão | Sucata, máquinas quebradas e materiais industriais |
| Ilha do Laboratório | Laboratório secreto subterrâneo |
| Ilha do Ouro | Mineração especializada e contrabandistas |
| Cidade de Ouro | Civilização rica, mercado raro e guardas poderosos |
| Ilha da Mão | Formação gigantesca emergindo do oceano |
| Ilha Móvel | Microilha física itinerante |
| Ilha das Fontes Termais | Gêiseres e minerais hidrotermais |
| Ilha Real de Heliotrópio | Grande reino tropical, cais fluviais, jardins e bairros entre a mata e a água. Sem minérios. |
Novas propostas:

- **Ilha das Raízes Afogadas**, com floresta sobre pilares naturais e canais navegáveis.
- **Ilha dos Camaleões**, com fauna camuflada e vegetação que muda de aparência.
- **Refinaria Perdida**, com extração de petróleo, instalações industriais e depósitos subterrâneos.
- **Ilha dos Frutos Proibidos**, com pistas falsas, jardins raros e conexão futura com o sistema de frutas.

### 9.4. Polo Américio

Região extrema de neve, silêncio, escuridão e conhecimento proibido.

| Ilha | Identidade |
|---|---|
| Ilha do Warden | Deep Dark exposto e ruínas silenciosas |
| Ilha Fantasma | Aparições noturnas, phantoms e dificuldade para dormir |
| Ilha da Noite Impossível | Sobrevivência noturna com criaturas misteriosas |
| Ilha dos Vampiros | Castelo, noite local e civilização hostil |
| Ilha Monocromática | Grama branca, árvores pálidas e criaturas escuras |
| Ilha do Inverno Eterno | Nevascas e cavernas congeladas |
| Ilha do Último Farol | Único sinal luminoso em um mar escuro |
| Ilha dos Navios Congelados | Frota desaparecida e mapas antigos |
| Ilha do Eclipse | Escuridão sobrenatural e observatórios |
| Biblioteca Sob o Gelo | Registros sobre a origem dos humanos |
| Ilha da Aurora Morta | Anomalias celestes e criaturas espectrais |
| Santuário da Asa Norte | Primeiro desafio polar da Angel Piece |

O desafio principal combinará expedição térmica, navegação na neblina, exploração silenciosa e um guardião de gelo.

### 9.5. Polo Selênio

Região de corrupção, mutações, morte, radiação e anomalias.

| Ilha | Identidade |
|---|---|
| Ilha Radioativa | Fábrica destruída, máscara, urânio e criaturas mutantes |
| Ilha Zumbificada | Vila abandonada, navios encalhados e chefe mutante |
| Ilha Morta | Cruz gigantesca, lápides e mortos-vivos |
| Castelo Negro | Oceano de larvas, mariposas e chefe das sombras |
| Ilha Halloween | Abóboras, aranhas e criaturas noturnas |
| Ilha do Mar Infinito | Entrada para o labirinto de casas repetidas |
| Ilha das Profundezas | Civilização subterrânea e escuridão |
| Ilha das Cinzas Verdes | Florestas petrificadas e chuvas corrosivas |
| Ilha dos Olhos | Vegetação que reage à presença do jogador |
| Ilha do Hospital Abandonado | Registros antigos e criaturas infectadas |
| Far Islands | Geometria anômala e recompensas raríssimas |
| Santuário da Asa Sul | Segundo desafio polar da Angel Piece |

A Ilha do Mar Infinito terá uma região procedural própria, com casas semelhantes, rotas de saída, tesouros exclusivos e um pequeno barco fornecido ao entrar.

A regeneração ocorrerá somente quando a instância estiver vazia, preservando o mundo principal.

### 9.6. Mar Claro

Quase todas as ilhas terão civilização.

| Ilha | Identidade |
|---|---|
| Porto Celeste | Primeira chegada ao céu |
| Ilha dos Aeronautas | Desbloqueio da navegação aérea |
| Ilha dos Pégasos | Pastagens suspensas |
| Ilha dos Unicórnios | Clareiras luminosas |
| Início do Arco-Íris | Início da travessia celestial |
| Ilha das Nuvens | Construções e materiais de nuvem |
| Ilha Rosquinha | Anel flutuante navegável |
| Ilha das Cachoeiras Suspensas | Águas que desaparecem nas nuvens |
| Cidade Dourada Celeste | Comércio, guardas e tecnologia |
| Ilha dos Engenheiros | Hélices, estabilização e máquinas |
| Ilha das Minas Celestes | Platina e materiais leves |
| Ilha Vazia do Céu | Pequenos segredos e recursos |
| Cidade dos Habitantes do Céu | Civilização descendente dos anjos |
| Ilha do Deus do Mar Claro | Primeiro portão divino |

### 9.7. Mar Branco

Região de engenharia avançada, tempestades e fenômenos atmosféricos.

| Ilha | Identidade |
|---|---|
| Ilha da Lua | Corpo esférico oco com tecnologia e criaturas espaciais |
| Ilha do Sol | Calor, energia e materiais luminosos |
| Ilha das Ruínas Celestes | Civilização caída |
| Ilha das Baleias Voadoras | Estruturas do Sky Whale Ship |
| Ilha das Torres de Vento | Pontes e correntes ascendentes |
| Ilha do Trovão Branco | Energia atmosférica |
| Ilha dos Motores Eternos | Tecnologia mecânica de força extrema |
| Arena Celestial | Desafios do Sky Arena |
| Arena Glacial | Variante de gelo do Sky Arena |
| Estaleiro das Nuvens | Construção de grandes aeronaves |
| Ilha da Tempestade Perpétua | Desafio de pilotagem |
| Ilha do Deus do Mar Branco | Segundo portão divino |

Foram confirmadas as estruturas `skyarena:sky_arena` e `skyarena:ice_arena`.

As duas terão sua geração natural limitada ao céu, juntamente com a revisão de outras arenas flutuantes do pacote. As ondas e recompensas utilizarão a [documentação do Demi's Sky Arena](https://github.com/JrDemiurg/DemisSkyArenaMod/wiki).

### 9.8. Afrodite

Afrodite será a região mais avançada do céu.

Não haverá terreno convencional de pedra, terra ou grama. As formações serão compostas por nuvens sólidas, cristais, materiais celestes e líquidos especiais.

Todas as ilhas terão um chefe ou guardião. Pouquíssimas possuirão civilização.

| Ilha | Identidade |
|---|---|
| Final do Arco-Íris | Tesouro, guardiões e criaturas mágicas |
| Ilha dos Anjos Bíblicos | Formas celestiais originais e monumentais |
| Ilha dos Deuses | Conflito entre divindades |
| Ilha das Lágrimas | Lagos de líquido celestial |
| Ilha dos Espelhos | Cavernas cristalinas e reflexos |
| Ilha da Coroa | Ruínas de um antigo império |
| Ilha do Silêncio | Navegação guiada por sinais visuais |
| Ilha dos Mil Olhos | Guardião celestial |
| Ilha Omni | Desbloqueio das tecnologias Omni |
| Ilha do Tesouro | Tesouro lendário de Afrodite |
| Ilha do Deus de Afrodite | Terceiro portão e Angel Piece |
| Prisão da Divindade | Destino final da temporada |

O arco-íris será uma travessia visualmente contínua entre regiões, com proteção contra construções que destruam seu desafio.

---

## 10. Fase 7 — Formatos especiais e geração natural

A geração natural continuará sendo o padrão para todas as ilhas que não precisarem de uma silhueta específica.

### Formatos suportados

| Formato | Aplicação |
|---|---|
| Natural irregular | Maioria das ilhas |
| Arquipélago | Piratas, comércio e pequenas civilizações |
| Meia-lua | Portos protegidos |
| Anel | Rosquinha, lagoas e ilhas vulcânicas |
| Oval | Ilha do Ovo |
| Estrela | Magos e monumentos |
| Espiral | Redemoinhos |
| Caveira | Jaya |
| Violão | Ilha Violão |
| Mão | Ilha da Mão |
| Coco oco | Ilha Coco |
| Esfera oca | Lua |
| Invertida | Ilha de Cabeça para Baixo |
| Vertical | Torres e Escalada |
| Raízes gigantes | Árvore da Vida |
| Flutuante | Céu |
| Parcialmente submersa | Ruínas e fósseis |
| Móvel | Pequenas formações físicas |

Serão utilizadas funções matemáticas de distância, ruídos, máscaras e modelos construídos manualmente.

O Studio será utilizado como ferramenta auxiliar para retoques. O gerador deverá funcionar integralmente sem depender do navegador.

A Ilha Móvel será inicialmente uma pequena formação física, com limite de massa e quantidade de blocos. Ilhas continentais inteiras em movimento ficariam incompatíveis com a meta de desempenho.

---

## 11. Fase 8 — Biomas e cavernas independentes

A inspeção dos JARs encontrou 69 definições de bioma no Biomes O' Plenty, 78 no Regions Unexplored e 56 no Oh The Biomes We've Gone.

Essas definições serão a biblioteca inicial para a criação das ilhas.

### Seleção de biomas e fauna

Priorizar os biomas reais do Oh The Biomes We've Gone, Regions Unexplored e Biomes O' Plenty. Conferir os demais provedores já instalados. O autor dispensou procurar ou instalar outro mod se o quarto nome não for identificado. Luminous Overworld oferece `luminousworld:auburn_forest` e é uma opção quando combinar com a ficha. Não há confirmação de que seja o quarto mod lembrado.

Preservar terreno natural, regras de superfície e decoração nativa, incluindo vegetação, árvores e microambientes. Ajustar localmente estruturas, fauna e recursos conforme a ficha. Evitar recriar um bioma inteiro à mão. Reservar intervenções maiores para formas que realmente as exigem. Verificar o ID resolvido, os blocos e as espécies no mundo. Um bioma de reserva não comprova a integração pretendida.

O inventário inicial tinha 223 JARs. A atualização para 225 inclui Naturalist e Critters and Companions para a fauna. Confirmar os IDs no [inventário vigente](MOD_INVENTORY.md) e conferir os modelos na galeria separada do Studio. A presença de um modelo não comprova que o animal aparece na ilha.

### Exemplos de reaproveitamento

| Ilha | Base sugerida |
|---|---|
| Vulcão | BOP `volcano` e `volcanic_plains` |
| Macacos | BWG `tropical_rainforest` |
| Cobras | BOP `fungal_jungle` |
| Mangue | BWG `white_mangrove_marshes` |
| Campos | RU `barley_fields` |
| Japão | BWG `sakura_grove` |
| Halloween | BOP `pumpkin_patch` |
| Natal | BOP `snowy_coniferous_forest` |
| Iceberg | BWG `shattered_glacier` |
| Cactos | RU `saguaro_desert` |
| Velho Oeste | BWG `red_rock_valley` |
| Magos | BOP `mystic_grove` |
| Monocromática | BWG `pale_bog`, com ajustes |
| Tropical | BOP `tropics` |
| Venenosa | RU `fungal_fen` |
| Árvore Gigante | RU `redwoods` |
| Estações | BOP `seasonal_forest` combinado a outras bases |

### Sistema subterrâneo

As cavernas possuirão identidade própria, independentemente do bioma da superfície.

| Caverna | Origem | Aplicação |
|---|---|---|
| Magnética | Alex's Caves | Larimar e ilhas elétricas |
| Primordial | Alex's Caves | Jurássica e Little Garden |
| Tóxica | Alex's Caves | Radioativa |
| Doce | Alex's Caves | Ilha Doce |
| Abissal | Alex's Caves | Oceanos profundos |
| Sombria | Alex's Caves | Selênio e Castelo Negro |
| Bioshroom Caves | Regions Unexplored | Miragens e jardins gigantes |
| Prismachasm | Regions Unexplored | Opalina |
| Redstone Caves | Regions Unexplored | Elétrica |
| Scorching Caves | Regions Unexplored | Vulcão |
| Glowing Grotto | Biomes O' Plenty | Magos e florestas mágicas |
| Deep Dark | Minecraft | Warden |

Cada perfil controlará frequência, profundidade, largura, abertura para o oceano, aquíferos, recursos e população.

Mercadores na superfície não deverão provocar surgimento de comerciantes em cavernas. Monstros de cavernas tóxicas não deverão aparecer aleatoriamente na praça de uma cidade.

Selecionar espécies por ilha, região, profundidade, luz e habitat. Registrar na ficha o que incentiva o jogador a permanecer, como criação, observação, coleta, pesca ou desafio. Verificar modelos, nascimento real e condições de retorno. Evitar listas genéricas iguais em todas as ilhas.

---

## 12. Fase 9 — Biomas marítimos e exploração em alto-mar

Navegar precisa continuar interessante mesmo quando nenhuma ilha estiver visível.

O oceano será dividido em sub-regiões independentes dos cinco grandes mares, respeitando seu clima.

| Bioma marítimo | Efeito |
|---|---|
| Águas tranquilas | Navegação segura |
| Mar de Lama | Arrasto elevado e redução de velocidade |
| Mar Radioativo | Contaminação e corrosão progressiva do casco |
| Mar dos Fósseis | Esqueletos gigantes e arqueologia |
| Mar de Coral | Pesca, biodiversidade e águas rasas |
| Floresta de Algas | Vegetação submarina densa |
| Mar de Gelo | Icebergs e rotas estreitas |
| Mar da Névoa | Visibilidade limitada |
| Mar das Almas | Aparições e embarcações abandonadas |
| Mar do Trovão | Descargas e tempestades |
| Mar dos Redemoinhos | Correntes rotacionais |
| Mar de Petróleo | Extração e poluição |
| Mar das Cinzas | Baixa visibilidade e calor |
| Mar Cristalino | Alta visibilidade submarina |
| Mar Abissal | Trincheiras, pressão e criaturas profundas |
| Mar dos Gigantes | Baleias e criaturas colossais |
| Mar dos Naufrágios | Destroços, tesouros e armadilhas ambientais |
| Mar das Bolhas | Gêiseres e correntes verticais |
| Mar das Larvas | Superfície contaminada e criaturas do Castelo Negro |
| Mar Luminescente | Organismos bioluminescentes noturnos |
| Mar Morto | Silêncio, ausência de fauna e anomalias |
| Mar das Ilusões | Falsos horizontes e aparições |

Integrar Hybrid Aquatic, Aquaculture, Tide, Upgrade Aquatic, FTB Ocean Mobs, SeaLife, Alex's Mobs, Aquamirae, Sea Dwellers e Create Submarine.

Eventos como furacões, ondas anormais, tempestades e encontros especiais funcionarão próximos de jogadores ativos.

A chuva localizada, a neve permanente e as alterações de iluminação utilizarão efeitos regionais próprios. Evitar modificar o clima global para simular uma única ilha.

Os efeitos físicos serão enviados ao Sable Seas por uma interface ambiental compartilhada, com consultas locais e atualização limitada.

---

## 13. Fase 10 — Integração dos mods instalados

O inventário permanente registra cada JAR instalado, incluindo seus módulos internos.

Cada entrada registrará versão, função, conteúdo, IDs encontrados, integração pretendida, regiões permitidas, conflitos, dependências, configurações e resultado dos testes.

A inspeção estática inicial já permite organizar os principais grupos.

| Grupo | Mods e utilização |
|---|---|
| Biomas | Biomes O' Plenty, Regions Unexplored, BWG e Oh The Trees You'll Grow para paisagens e vegetação |
| Terreno e cavernas | Alex's Caves, Quark e recursos naturais do projeto |
| Fauna terrestre | Alex's Mobs, Mowzie's Mobs, Luminous Overworld e Luminous Beasts |
| Monstros | Cataclysm, Undead Unleashed, Luminous Monsters, Illager Invasion, Takes a Pillage |
| Inferno | Luminous Nether, BOP, RU, Cataclysm e Alex's Mobs |
| Pesca | Aquaculture, Tide, Fishing Crates, Fisherman's Haven e complementos |
| Oceanos | Hybrid Aquatic, FTB Ocean Mobs, Aquamirae, SeaLife, Upgrade Aquatic |
| Estruturas marítimas | Sunken Spires, Hopo Better Underwater Ruins, Better Ocean Monuments, U Sea e Sea Dwellers |
| Civilizações | Towns and Towers, Nordic Structures, Dungeons and Taverns, Moog's Voyager Structures |
| Dungeons | Dungeons Arise, Cataclysm, Iron's Spells, Treasures of the Dead |
| Céu | Sky Arena, Moog's Soaring Structures e Sky Whale Ship |
| Agricultura | Farmer's Delight, Croptopia, Obese Crops e complementos |
| Gastronomia | Chef's Delight, Aquaculture Delight, rum e produtos regionais |
| Engenharia | Create, Create Connected, Create Diesel Generators e Create Propulsion |
| Aviação | Create Aeronautics, Simulated, Stabilized e complementos |
| Física naval | Sable, Sable Seas, Sable Beyond, AeroClaims e compatibilidades |
| Navegação | Create High Seas, Boat Propeller Bearing, Create Submarine |
| Magia | Iron's Spells, Cataclysm Spellbooks e integrações |
| Combate | Fighting Arts, Better Combat, Simply Swords, Simply More e complementos |
| Tesouros | Artifacts, Relics, Loot Plus e acessórios |
| Economia | Bountiful, ExtraBounties, BountyMod e futuros serviços do reino |
| Missões | FTB Quests, FTB Teams e Progressive Stages |
| Descobertas | Wildex, mapas, Log Pose e Patchouli |
| Mobilidade | ParCool, Grapplemod e Climbable Ropes |
| Administração | Open Parties and Claims, AeroClaims, In Control e configurações de mobs |
| Ambientação | Music Regions, Sounds, Sound Physics, Voice Chat e cosméticos |
| Desempenho | Lithium, ModernFix, FerriteCore, ServerCore, Spark, Sodium e demais otimizações |
| Bibliotecas | Dependências técnicas catalogadas sem distribuição artificial em ilhas |

Não encontrei MineColonies, Ice and Fire ou um recurso registrado com o nome Omni Velocity Controller entre os JARs analisados.

As vilas abandonadas poderão ser construídas com templates próprios e estruturas disponíveis. O controlador Omni deverá ser implementado como conteúdo original caso a pesquisa aprofundada confirme sua ausência.

A estrutura que informa a quantidade de blocos de uma ilha também não foi identificada com segurança. Será criado um painel de cartografia próprio para todas as vilas, exibindo dimensões aproximadas, população, autoridade local e informações descobertas. O painel não revelará automaticamente todos os recursos secretos.

A análise estática dos arquivos foi realizada. O comportamento individual de todos os mods ainda precisará ser confirmado na execução do pacote.

---

## 14. Fase 11 — Progressão naval

O desenvolvimento das embarcações será um dos principais motivos para explorar os mares.

| Etapa | Local | Tecnologia |
|---|---|---|
| 0 | Ilhas iniciais | Jangada quebrada e remo |
| 1 | Salmoura | Motor básico de barco, reparos, âncoras e hélices |
| 2A | Larimar | Motores eficientes, estabilização e resistência ao frio |
| 2B | Heliotrópio | Diesel, combustível e resistência ambiental |
| 3A | Américio | Engenharia criogênica e controle avançado |
| 3B | Selênio | Materiais resistentes e energia especial |
| 4 | Mar Claro | Voo, sustentação e propulsão aérea |
| 5 | Mar Branco | Motores de força extremamente elevada |
| 6 | Afrodite | Omni Velocity Controller e tecnologia Omni |
| Infernal | Inferno | Flutuação em lava, isolamento e propulsão térmica |
| Final | Celestial Blessing | Melhorias lendárias do navio |

Os caminhos 2A e 2B serão acessíveis em qualquer ordem, assim como os caminhos polares.

O motor de força infinita do Mar Branco deverá remover o limite mecânico de esforço pretendido, mantendo limites físicos seguros de velocidade, aceleração e carga computacional.

A progressão utilizará componentes das receitas existentes, materiais regionais e projetos disponíveis em estaleiros.

Também serão verificadas receitas alternativas capazes de desbloquear voo, motores superiores ou recursos exclusivos precocemente.

---

## 15. Fase 12 — Angel Pieces e Celestial Blessing

A lore manterá a origem do mundo inundado, os anjos que perderam suas asas, a humanidade descendente deles e o pirata do **The Great Pretender**, que conseguiu aprisionar a divindade ao custo da própria vida.

### As quatro peças

| Peça | Local | Desafio |
|---|---|---|
| Asa do Silêncio | Polo Américio | Frio extremo, ruína ancestral, silêncio e guardião |
| Asa da Ruína | Polo Selênio | Ambiente contaminado, laboratório e chefe mutante |
| Asa da Ascensão | Afrodite | Travessia aérea, desafios celestes e divindade rival |
| Asa das Cinzas | Núcleo Infernal | Cinco anéis, calor extremo e soberano infernal |

Os nomes das peças são provisórios.

Cada desafio deverá poder ser concluído individualmente por um jogador excepcionalmente preparado ou por uma tripulação cooperando.

Nenhuma peça poderá exigir a própria Celestial Blessing para ser obtida.

### Regras de existência

- Existirão exatamente quatro peças válidas no servidor.
- Jogadores diferentes poderão possuir peças diferentes.
- As peças poderão ser reunidas por cooperação.
- A morte permitirá que outro jogador as recolha.
- Destruição, despawn ou perda definitiva devolverão a peça ao santuário correspondente.
- Peças mantidas por jogadores desconectados por períodos prolongados retornarão ao santuário após 72 horas reais, com aviso prévio.
- Armazenamento em inventários inacessíveis e containers móveis será controlado pelo servidor.
- Comandos administrativos permitirão localizar e recuperar peças com registro de auditoria.
- Cada peça terá identidade persistente e proteção contra duplicação.

A reunião ocorrerá em um santuário indicado pelo corvo mensageiro.

Jogadores diferentes poderão apresentar suas peças simultaneamente em quatro pedestais. A ativação será atômica, permitindo que os participantes cooperem sem entregar previamente seus itens a uma única pessoa.

### Recompensa

A Celestial Blessing concederá os benefícios narrativos planejados:

- Acesso à tecnologia naval lendária.
- Uso de materiais pesados especiais.
- Propulsão celestial.
- Magia única.
- Abertura do portão para a prisão da divindade.

O desbloqueio será alcançável pelo próprio progresso dos jogadores, sem intervenção obrigatória do administrador ou espera por determinada data.

### Chefe final

O conceito do caderno em que o chefe ameaça ilhas periodicamente será preservado para uma fase posterior.

A destruição deverá ocorrer por alterações temporárias recuperáveis, respeitando construções dos jogadores, backups e áreas protegidas.

---

## 16. Fase 13 — Horizonte, profissões e integração com o SMP

O sistema Horizonte terá integração com a geração desde o início, mesmo que o mod responsável pela progressão seja implementado separadamente.

| Caminho | Formas de progressão |
|---|---|
| Explorador | Descobrir ilhas, cavernas e regiões |
| Navegador | Realizar travessias e sobreviver a fenômenos marítimos |
| Combatente | Superar inimigos e desafios inéditos |
| Pescador | Descobrir espécies e ambientes |
| Artífice | Construir máquinas, navios e tecnologias |
| Caçador de tesouros | Encontrar relíquias, mapas e segredos |
| Comerciante | Concluir contratos e estabelecer rotas comerciais |

A geração emitirá eventos de descoberta identificados por jogador, ilha, estrutura, espécie e região.

As recompensas favorecerão experiências inéditas. Repetições do mesmo evento terão rendimento reduzido ou nulo.

Também serão preservadas as regras da conversa original:

- Uma fruta impede o uso de magia e estilo de luta.
- Sem estilo, o jogador poderá dominar até três escolas de magia.
- Com estilo, poderá dominar até duas.
- Apenas um estilo de luta equipado.
- Retorno ao estilo abandonado após 24 horas reais.
- Manutenção da maestria conquistada.
- Frutas únicas por tipo, conforme o conceito do caderno.

As ilhas oferecerão mestres, bibliotecas, desafios e recompensas apropriadas aos diferentes caminhos.

Essas integrações serão implementadas por interfaces compartilhadas, evitando concentrar toda a lógica de combate e economia dentro do gerador.

---

## 17. Fase 14 — Eventos e sistemas futuros preservados

Todas as ideias encontradas no caderno serão mantidas no planejamento, inclusive aquelas que não precisam bloquear a geração inicial.

### Eventos sociais

- Banquete de capitães.
- Julgamentos da Marinha.
- Disputas entre tripulações.
- Leilão mundial.
- Mercado clandestino.
- Prisão de jogadores procurados.
- Contratos de recompensa.
- Davy Back Fight.
- Corridas de barcos.
- Escolhas coletivas sobre tesouros compartilhados.

### Eventos sobrenaturais

- Maldição de Nêmesis envolvendo dois jogadores.
- Praga regional com necessidade de cura.
- Escassez temporária de recursos.
- Seca.
- Aparições fantasmagóricas.
- Ilhas temporárias.
- Escuridão extrema.
- Despertar periódico da divindade.

### Sistemas ambientais e de sobrevivência

- Temperatura.
- Sede opcional.
- Conservação e deterioração de alimentos.
- Clima regional.
- Furacões.
- Ventos fortes.
- Gêiseres.
- Redemoinhos.
- Avalanches.
- Regeneração controlada de regiões.
- Cosméticos de habitantes.
- Projetos de embarcações vendidos em lojas.
- Mapas de ilhas encontrados em outras ilhas.
- Recursos visuais próprios e compatibilidade futura com renderização distante.

Cada sistema terá documentação e dependências próprias. Nenhum conceito será descartado simplesmente por estar previsto para depois.

---

## 18. Fase 15 — Desempenho e segurança da geração

O mundo precisa suportar exploração simultânea por até nove jogadores viajando em direções completamente diferentes.

### Regras técnicas

- Resolver a definição da ilha uma vez por célula ou chunk.
- Utilizar caches limitados e invalidação controlada.
- Utilizar aleatoriedade local determinística.
- Nunca carregar chunks sincronamente em workers de geração.
- Nunca criar entidades diretamente em workers.
- Registrar estruturas e referências no chunk ativo.
- Preservar compatibilidade com `/locate` e advancements.
- Evitar varreduras globais de blocos ou entidades por tick.
- Gerar estruturas gigantes em partes distribuídas entre chunks.
- Calcular fenômenos marítimos apenas nas áreas relevantes.
- Manter regiões distantes descarregadas.
- Evitar manter todo o céu ou Inferno carregado.
- Garantir que o Studio não seja requisito para o servidor dedicado.

### Metas iniciais de desempenho

| Métrica | Meta |
|---|---|
| Jogadores simultâneos | 9 |
| TPS em exploração normal | Próximo de 20 |
| MSPT médio em navegação normal | Abaixo de 40 ms |
| MSPT em navegação estabilizada, percentil 95 | Abaixo de 50 ms |
| Deadlocks | Zero |
| Duplicações de navios | Zero |
| Perda de inventários em travessias | Zero |
| Crescimento contínuo de chunks carregados | Zero |
| Travessias consecutivas de validação | 100 por destino |

As metas serão medidas em servidor dedicado, registrando hardware, memória, distância de renderização e configurações. São critérios de aceitação propostos, ainda sem benchmark.

---

## 19. Fase 16 — Testes visuais e funcionais de cada ilha

A validação será uma etapa obrigatória da produção.

O projeto já possui ferramentas de GameTests, geração de mapas de bioma, cortes verticais e captura automática de cenas. Elas serão ampliadas para o novo catálogo.

### Procedimento atual

Trabalhar em lotes de dez antes da vistoria, respeitando adiamentos expressos. Usar as skills do MQDK e `python tools/smp_qa.py` em mundos descartáveis. Preferir perfis com os mods necessários e suas dependências depois do ensaio integral. Guardar as saídas de QA em `F:/Minecraft/PiratesWorldGen/smp-qa/`. Guardar fotos de todas as ilhas na galeria em F, incluindo mar, chão, noite e detalhes das vilas. Usar mapa para a vista superior e fotos próximas para as cenas em jogo. Mostrar versão, seed e rodada e preservar o histórico. Enquanto o cliente captura, produzir as próximas ilhas. Separar o código efetivamente testado das alterações posteriores.

Conferir a ilha inteira em 3D em várias seeds. Percorrer encostas, raízes, emendas entre chunks, interiores, caminhos e atracação. Verificar o motivo de visita e retorno, incluindo em cada cópia dos perfis repetíveis. Documentar o que foi observado diretamente e o que foi apenas simulado. Se uma visita ficar incompleta, registrar a vista ou interação que falta.

### Inspeção individual

Cada ilha terá as seguintes evidências:

1. O mapa superior deve vir dos blocos reais do mundo em jogo. Mostrar copas, vegetação, telhados, caminhos, água e relevo. Identificar seed, rodada e cobertura. Deixar lacunas transparentes e marcar mapas parciais. Contornos matemáticos servem apenas ao diagnóstico e ficam fora da galeria.
2. Aproximação pelo mar.
3. Vista da praia.
4. Interior da ilha.
5. Estruturas principais.
6. Cavernas e cortes subterrâneos.
7. Visão noturna.
8. Eventos climáticos, quando aplicável.

### Critérios de aprovação

- A ilha é reconhecível de longe.
- A silhueta corresponde à referência.
- O litoral combina com o terreno.
- Não existem cortes artificiais indesejados.
- Árvores e estruturas estão apoiadas corretamente.
- Vilas possuem caminhos utilizáveis.
- Portos permitem atracação.
- Os recursos autorizados realmente aparecem.
- Recursos proibidos não aparecem.
- A fauna pertence ao ambiente.
- Os monstros subterrâneos respeitam a profundidade.
- Existe um motivo concreto para visitar a ilha.
- A recompensa compensa o risco.
- Existe uma forma de entrar e sair.
- A geração funciona em diferentes seeds.

### Testes automatizados

- Validar pelo menos 100 seeds matematicamente.
- Gerar mapas e cortes de três seeds completas do layout.
- Verificar todas as ilhas obrigatórias, rotas e estruturas únicas.
- Testar a distribuição dos minérios por amostras de chunks.
- Testar persistência e reinicialização.
- Verificar ausência de ciclos entre features.
- Testar desconexões, morte, recuperação e roubo de Angel Pieces.
- Simular exploração simultânea.
- Testar travessias com tripulação, carga e máquinas ativas.
- Verificar os presets antigos contra regressões.

### Comandos de validação

```powershell
.\gradlew.bat compileJava
.\gradlew.bat runGameTestServer
.\gradlew.bat runClientLite
.\gradlew.bat runClientModpack
.\gradlew.bat runServer
.\gradlew.bat build
```

Criar também comandos administrativos de desenvolvimento para localizar, visitar, inspecionar e exportar relatórios de cada ilha.

Os testes deverão ocorrer em mundos descartáveis e perfis próprios, preservando o mundo pessoal e a instância principal do usuário.

---

## 20. Ordem definitiva de implementação

A ordem será organizada para detectar problemas estruturais antes de investir tempo na produção artística de centenas de construções.

| Etapa | Entrega | Prioridade |
|---|---|---|
| 01 | Documentação, referências e `PROGRESS.md` | P0 |
| 02 | Inventário individual dos mods e configurações | P0 |
| 03 | Preset SMP, escala configurável e distribuição polar | P0 |
| 04 | Protótipo de travessia física do Sable | P0 |
| 05 | Geração-base dos três mares celestes | P0 |
| 06 | Geração dos cinco anéis infernais | P0 |
| 07 | Sistema universal de ilhas e cavernas | P0 |
| 08 | Controle de minérios, criaturas e estruturas | P0 |
| 09 | Reino Central e quatro ilhas iniciais | P0 |
| 10 | Jangadas físicas e primeiro acesso | P0 |
| 11 | Primeiras ilhas completas de Salmoura | P0 |
| 12 | Ilha do Vulcão e navegação sobre lava | P0 |
| 13 | Biomas oceânicos e navegação ambiental | P0 |
| 14 | Produção das ilhas de Larimar e Heliotrópio | P1 |
| 15 | Produção dos polos | P1 |
| 16 | Produção das ilhas celestes | P1 |
| 17 | Produção das ilhas infernais | P1 |
| 18 | Progressão naval e economia regional | P1 |
| 19 | Angel Pieces e base narrativa | P1 |
| 20 | Integrações com Horizonte, mapas e profissões | P1 |
| 21 | Ilhas especiais de maior complexidade | P2 |
| 22 | Eventos sociais e sobrenaturais | P2 |
| 23 | Validação completa e balanceamento multiplayer | P0 |

### Primeiro conjunto jogável

Antes da produção em massa, implementar uma amostra que exercite os principais sistemas.

- Reino Central.
- Quatro ilhas iniciais.
- Ilha dos Campos.
- Ilha dos Macacos.
- Ilha dos Espadachins.
- Ilha Doce.
- Ilha Iceberg.
- Ilha da Tempestade.
- Ilha Radioativa.
- Ilha do Vulcão.
- Ilha da Cachoeira.
- Porto Celeste.
- Uma arena celeste.
- Uma ilha representativa de cada anel infernal.
- Um santuário de cada polo.

Esse conjunto permitirá testar navegação, mineração, agricultura, exploração, cavernas, estruturas, chefes, progressão tecnológica e travessias antes de replicar a arquitetura para todo o catálogo.

---

## 21. Resultado esperado para a temporada

A experiência planejada para o jogador será aproximadamente esta.

**Primeiras horas**

O jogador acorda em uma pequena ilha, encontra uma jangada quebrada e vê o reino ao longe. Aprende a navegar, conhece o comércio e começa a descobrir Salmoura.

**Primeiras expedições**

Surge a necessidade de buscar ferro, cobre, carvão, alimentos, projetos navais e informações. Os jogadores começam a formar tripulações e encontrar especializações.

**Expedições intermediárias**

Alguns seguem para o norte gelado. Outros procuram petróleo e materiais raros no sul verde. As diferenças de recursos tornam comércio, alianças e disputas interessantes.

**Grandes descobertas**

As tripulações enfrentam os polos, descobrem o acesso ao Inferno e alcançam o céu. A construção naval começa a mudar completamente.

**Corrida pelas Angel Pieces**

Os jogadores descobrem que quatro relíquias únicas estão espalhadas pelo mundo. Podem cooperar, competir, negociar, esconder informações e organizar expedições conjuntas.

**Final da temporada**

Os portadores conseguem reunir as quatro peças, conquistar a Celestial Blessing e abrir o caminho para a prisão da divindade que inundou o mundo.

A prioridade de produção será garantir que a geografia permanente, a navegação e as regras de recursos estejam corretas desde o começo. O catálogo completo é um projeto de grande porte e não deve ser considerado uma entrega garantida em quinze dias. A evolução durante a temporada poderá acrescentar eventos, habitantes, desafios e novas histórias sem comprometer o terreno já explorado.

A implementação está em andamento. Este plano consolida as referências, as decisões confirmadas e a arquitetura proposta para que o desenvolvimento possa prosseguir de forma verificável e continuar entre diferentes sessões e IAs sem perder a visão original.

## Lote máximo e padrão dos Pequeninos · 18/12/2026

O autor exige sempre o maior número possível de ilhas por vez, com meta mínima de 10 ilhas por hora, sem limitar o lote a dez. Cada ilha deve receber a mesma qualidade e o mesmo esforço criativo dos Pequeninos. Cenário bonito, vivo e cheio de estruturas prontas personalizadas para o tema. Pesquisar construções individualmente nos sites gratuitos, inclusive para funções secundárias e descobertas fora da vila. Manter a prioridade dos mods e a ordem dos acervos. Comparar no jogo a silhueta, paisagem, habitantes, serviços, interiores, iluminação e percursos. Proibido repetir a mesma vila ou trocar apenas o monumento. Avançar as demais ilhas durante o QA. Registrar por hora os IDs implementados, testados e aprovados separadamente, com evidências e déficit real. Nunca sacrificar a qualidade ou contar fichas, revisões e rodadas como novas ilhas. Ver [fluxo de lotes](../../.agents/skills/pirates-islands/references/lotes.md).

## 18/12/2026 · As três coroas e a antiga corte

Salmoura tem um único reino ativo, o Reino Central. O autor esclareceu que a Ilha Real Dominada é a antiga Ilha Real de Salmoura, muito distante do centro e muito difícil. Larimar e Heliotrópio recebem uma Ilha Real cada. Ambas exigem civilizações gigantes, completas e distintas, de acordo com clima, povo e navegação de cada mar. O antigo bairro de doze prédios não atende à escala desses reinos. Não mexer em LOD antes de terminar as ilhas.

**Regra prioritária do autor · 18/12/2026** — “Nunca repetir testes de ilhas anteriores se você não tiver mudado nada nelas.”

Antes de iniciar um teste, consultar PROGRESS.md, a ficha e as evidências por ID. Reaproveitar os resultados existentes e retirar do lote toda ilha sem mudança efetiva. Trocar de IA, de seed ou de rodada, editar documentação, galeria, câmera ou verificador não é uma alteração da ilha. Se uma mudança compartilhada afetar o jogo naquela ilha, registrar o efeito concreto por ID. Testar apenas o que mudou e as verificações inéditas necessárias para essa mudança, sem repetir as já cobertas. Registrar a mudança e o resultado. Usar o tempo poupado nas próximas ilhas, com meta mínima de 10 por hora, sem contar retestes como entregas.
