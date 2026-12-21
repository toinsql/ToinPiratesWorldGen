# Guia de continuidade

> **21/12/2026 · Ponto vigente do SMP (leitura obrigatória para trabalhadores e futuro chefe):**
> - **Superfície:** `154/154` ilhas ativas concluídas em QA ([`SUPERFICIE_OPERACAO_FLASH.md`](coordenacao/SUPERFICIE_OPERACAO_FLASH.md)).
> - **Céu, Inferno, Angel Pieces e Travessia:** plano completo, arquitetura, tabelas dos 5 anéis + 13 clusters celestes + 16 marcos, regras do autor e prova de QA (`mqdk-client-kx0x0e9n`, `99f12de`) em [**`CEU_INFERNO_PLANO.md`**](CEU_INFERNO_PLANO.md).
> - **Branch de integração e GitHub:** `codex/integracao-salmoura-1912` publicada no remoto **`github`** (`ToinPiratesWorldGen.git`; `master` local preservado em `dd08e3a`).

**Ordem obrigatória por peça · autor, 18/12/2026 · prevalece sobre orientações anteriores.** 1) Mods instalados no modpack → 2) biblioteca dos oito acervos de estruturas de mods → 3) biblioteca de schematics baixados pelo autor em `F:/Structure Pack` → 4) somente schematics gratuitos, nesta ordem, Phantom Node → Minecraft Schematics → Shulkr → Bloxelizer → 5) pedir ao autor uma imagem de referência específica da peça. A cada etapa comparar em 3D com a referência, função, escala, acabamento, interior e terreno. Se nada for suficientemente parecido e bom, avançar à próxima fonte, sem aceitar uma peça inferior só porque existe. Registrar buscas e descartes na ficha. Esgotados os quatro sites, informar ao autor a ilha, a peça, a função, as dimensões e o que faltou. Aguardar a imagem e então replicar exatamente a peça mostrada, apenas para esse pedido. Avançar nas demais enquanto aguarda. GPT Image não substitui a imagem enviada pelo autor. Sem compra, improviso ou dispensa de QA.

**GPT Image e ocupação · 18/12/2026.** Gerar agora referências em paralelo para as demais ilhas, inclusive enquanto Marés está em andamento. Em Marés usar as imagens do autor `porto.png` e `caveira.png`. Antes de cada geração, consultar ficha, caderno, habitantes e história. Incluir literalmente no prompt enviado ao GPT Image, preenchendo os colchetes com a decisão específica da ilha, “Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é [selvagem, de ocupação pontual ou povoada]. Mostre apenas [elementos previstos na ficha].” Para ilha selvagem, excluir cidade, vila, ruas, praça, casas e porto urbano. Destacar relevo, vegetação, fauna, grutas, água e descobertas naturais. Se houver ocupação pontual, listar somente as peças autorizadas, sem povoação ao redor. Nas povoadas indicar escala e funções próprias. Rejeitar e refazer qualquer imagem que invente urbanização. Registrar o prompt preenchido e a decisão na ficha.


**Biblioteca do autor · 18/12/2026.** Antes de cada ilha, inclusive ao retomá-la, conferir recursivamente `F:\Structure Pack`. O autor acrescenta arquivos continuamente. Atualizar com `python tools/smp_structure_pack.py`, abrir o filtro Structure Pack no [catálogo local](file:///F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/index.html) e comparar as novidades em 3D com a ficha e o destino. Procurar primeiro nos mods instalados, depois nos oito acervos, nas construções prontas da pasta e nos sites gratuitos conforme ESTRUTURAS.md. Incluir [Bloxelizer](https://bloxelizer.com/schematics) na pesquisa de schematics gratuitos após Phantom Node, Minecraft Schematics e Shulkr. Conferir também a página original dos arquivos do Bloxelizer que já estiverem na pasta. Registrar na ficha os caminhos relativos, origem e permissões conhecidas, adequação e descartes. Preservar os arquivos do autor. Não ativar pacotes, carregar mundos da pasta, construir substitutos ou presumir licença de redistribuição. Havendo lacunas, registrá-las e prosseguir a pesquisa.

**Reutilização e identidade.** Seguir a ordem obrigatória por peça acima. A única exceção à proibição de reutilizar estruturas é uma peça de vila já existente em mod. Não repetir a planta da vila, nem disfarçar cópias por rotação, cor ou troca de bioma. Ver [pesquisa e critérios de escolha](islands/ESTRUTURAS.md).

## Antes de trabalhar em uma ilha

Consulte o [mapa das 206 entradas](islands/REFERENCIAS.md) e rode `python tools/smp_island.py <id>`. O comando sem ID verifica nomes, regiões, vínculos com o plano, 110 notas e os originais das 18 fotos. Reabra as imagens apontadas e as páginas gerais relevantes. Compare o traço, as anotações, o planejamento do SMP e as decisões mais recentes antes de escrever a ficha e alterar o gerador. Registre ambiguidades na ficha. Uma referência cruzada não significa que a ilha já está pronta.

Use estruturas prontas e adapte os locais de implantação ao relevo natural. Veja [as alternativas do Reino](islands/surface/REINO_CONSTRUCOES.md) e as decisões de 17/12.

O [levantamento da flora e fauna](references/mod-research/biome-ecology.json) vem dos JARs locais. Para atualizar, rode `python tools/smp_biomes.py`. Confira blocos, vegetação por manchas, tamanhos de grupo e condições de spawn no jogo, separando a superfície da caverna. Mesmo em perfis restritos, escolha elementos que identifiquem o ambiente. Preserve as proibições de recursos e a ecologia de cada desenho.

[Acompanhamento das 23 etapas](ETAPAS.md)

[Biblioteca de estruturas para todas as ilhas e reinos](islands/ESTRUTURAS.md)

[Direção cinematográfica, seis referências visuais e teste de relevo](qa/reports/QA_MONTANHAS.md)

Leia [o diário](../../PROGRESS.md) de baixo para cima, [as decisões](DECISIONS.md), [a especificação aprovada](MASTER_PLAN.md), [o inventário](MOD_INVENTORY.md) e [as referências](REFERENCES.md). O plano descreve a meta. Consulte o diário para saber o que foi executado.

Cada alteração deve incluir uma entrada em PROGRESS.md com data, responsável, identificador, estado, motivo, arquivos, evidência, pendências e próxima ação. Registrar falhas também. Compilação não comprova gameplay. Guardar mapas, medições e capturas por seed e ilha em qa/. Não publicar fotos pessoais nem mods de terceiros no JAR.

[Prompt curto para copiar e inserir links](PROMPT_RETOMADA.md) · [Estado técnico para continuar](NEXT_AGENT_PROMPT.md)

[QA de chegada, jangadas e travessia física](qa/reports/QA_NAVAL.md)

[QA do Reino Central, encostas, acessos, mapas e capturas](qa/reports/QA_REINO.md)

[Galeria local do Reino Central com mercado, bairros em três seeds, aproximações e caminhada antes e depois dos atalhos](qa/reino.html)

[Escambo no cais leste e economia planejada](ECONOMY.md)

## Perfis de conteúdo das ilhas

Antes de gerar a próxima ilha, conferir a [decisão sobre os mods de cada ilha](DECISIONS.md#mods-por-ilha--17122026) e o [inventário](MOD_INVENTORY.md). Para acrescentar provedores locais ao cliente isolado, repetir `--mod ID` em `tools/smp_qa.py client` para cada mod e dependência necessária. `--biomes` inclui o conjunto BOP, RU e BWG. O executor verifica os hashes dos arquivos copiados e, para os IDs extras, a presença dos pacotes de recursos na recarga do cliente. Registrar também o aparecimento efetivo dos blocos e das espécies em jogo. A lista em `evidence/mods.json` por si só não prova a geração. Não ativar os acervos inteiros de construções.

Por solicitação do autor, atualizar [a lista de ilhas a revisitar](islands/REPAGINACOES.md) após cada lote. Coco e Queijo adiados. Na Música, reservar efeitos especiais para uma fase futura.
