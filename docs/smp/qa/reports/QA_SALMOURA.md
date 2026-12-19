# Salmoura · lote 01

**Ordem obrigatória por peça · autor, 18/12/2026 · prevalece sobre orientações anteriores.** 1) Mods instalados no modpack → 2) biblioteca dos oito acervos de estruturas de mods → 3) biblioteca de schematics baixados pelo autor em `F:/Structure Pack` → 4) somente schematics gratuitos, nesta ordem, Phantom Node → Minecraft Schematics → Shulkr → Bloxelizer → 5) pedir ao autor uma imagem de referência específica da peça. A cada etapa comparar em 3D com a referência, função, escala, acabamento, interior e terreno. Se nada for suficientemente parecido e bom, avançar à próxima fonte, sem aceitar uma peça inferior só porque existe. Registrar buscas e descartes na ficha. Esgotados os quatro sites, informar ao autor a ilha, a peça, a função, as dimensões e o que faltou. Aguardar a imagem e então replicar exatamente a peça mostrada, apenas para esse pedido. Avançar nas demais enquanto aguarda. GPT Image não substitui a imagem enviada pelo autor. Sem compra, improviso ou dispensa de QA.


## Revisão temática de Salmoura · 18/12

Ver [evidências e lacunas](../../qa/reports/QA_ESTRUTURAS.md) e o fim de PROGRESS.md antes das instruções históricas. Destino obrigatório, com estilo compartilhado por toda civilização presente. Comparar alternativas conforme references/tema.md da skill pirates-islands. Descartados hill_village e a arena de 64 blocos. Pequeninos usa shire de Shadow95 com dois carvalhos de mod. Conferir bordas e foto 1732. O Coliseu usa Colosseum-bloxelizer.nbt da biblioteca do autor, 161 × 58 × 193. Em 18/12, 20p6g064, 5c87g4rm e 5_ntv6m_ ficaram como controles anteriores às correções de entrada. O servidor skjnh1md passou 11 GameTests. Aberturas do Coliseu conferidas em sr8b0tor e dd5z87h0, soleiras dos Pequeninos em dd5z87h0. Ler o fim do diário e QA_ESTRUTURAS antes de repetir. Conferir trocas, volta, iluminação, copas e sobrevivência. Em 1zze0bwq a encosta da Real esconde o conjunto. Comparar os próximos candidatos da ficha com a foto 1701 e confirmar o porto desde o convés. LOD e mapas completos permanecem adiados.

O lote está em teste. Toda evidência nova fica em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura. Os nomes curtos abaixo correspondem ao sufixo de mqdk-client- ou mqdk-light-. Usar somente diretórios novos com tools/smp_qa.py.

## Carta 2 · 17/12 · etapa 11 aberta

Galeria em F:/Minecraft/PiratesWorldGen/smp-qa/galeria/index.html. Usar mapas dos blocos do jogo e fotos próximas. Os 266 contornos da seed 0 servem apenas ao diagnóstico.

| Rodada | Evidência | Pendência |
|---|---|---|
| dilcx0ad e nihu8pll | Carta 1. Oito capturas recuperadas na primeira, 34 na segunda. Na segunda, 44 galinhas no Ovo, 18 pandas, oito pandas-vermelhos, seis tucanos e 12 papagaios na ilha das aves. | Noites obstruídas e formigas fora da lista. |
| mvzls4dx | A lagoa da Rosquinha ultrapassou a margem de busca. | Corrigido o teste nas duas bordas. |
| xpcfvjez | 11 GameTests e JAR passaram. Seeds de 0 a 99 com folga mínima de 1.225 após reserva de 150 por raio fora da chegada. Nas três seeds Tropical teve 36 metades de cama e 26 de porta. Música teve 34 e 36. | Não mede acessibilidade. Anterior às novas listas subterrâneas e teste de afinação. |
| 7g3d6bkt | Carta 2, 2235. Música com seis gaios, seis abelhas e quatro pássaros. Tropical com quatro gaivotas e 12 papagaios. Violão com seis gaios e oito cervos. Amor só mostrou seis abelhas na amostra. Linda teve oito coelhos e quatro ouriços. Abertas as 22 imagens. | Mar na Música incompleto. Violão precisa focar as cordas. Rodada anterior ao exportador em jogo. |

As duas vilas usam praças CTOV e lotes predefinidos. Confirmar conexão das portas, chegada por água, dispersão das peças CTOV e Trek, iluminação e avanços. Em cada perfil comparar as listas com encontros efetivos, inclusive ninhos. A meta de 5× segue sem comprovação.

### Rodadas de mapas em jogo

- tixzmv8c · Música 2235. O servidor gravou a região da vila e a praia. A execução caiu ao procurar novamente o chunk de índice 72 no cache. A correção mantém a referência até a leitura no servidor. Testar em modo --whole-map.
- 6q708grk · Gradle e executor 0. Seed 2235, 27 fotos e seis levantamentos de blocos abertos. Cobertura completa apenas na Preguiça. Música, Tropical, Violão, Amor e Linda têm o centro e faixa de costa. Com o primeiro parcial da Música, a galeria tem sete mapas e 596 fotos. A costa da Música apareceu. A oficina do Violão estava escura, sem a casa do bardo. A correção posterior ainda precisa de verificação.
- [Mulheres](../../islands/surface/ilha_das_mulheres.md) é o perfil 14 em preparação. Conferir três distâncias, iluminação e bancada.

## Escopo

| Ficha | Base prevista | Complemento |
|---|---|---|
| [Campos](../../islands/surface/ilha_dos_campos.md) | RU barley_fields | Celeiro MVS, plantio e irrigação |
| [Tropical](../../islands/surface/ilha_tropical.md) | BOP tropics | Enseada, centro e vila de praia CTOV |
| [Papagaios](../../islands/surface/ilha_dos_papagaios.md) | BWG jacaranda_jungle | Pomar CTOV e aves |
| [Pandas](../../islands/surface/ilha_dos_pandas.md) | RU bamboo_forest | Fauna restrita |
| [Pandas Vermelhos](../../islands/surface/ilha_dos_pandas_vermelhos.md) | RU autumnal_maple_forest | Cabana CTOV e panda-vermelho |
| [Ovo](../../islands/surface/ilha_do_ovo.md) | BOP pasture | Forma oval, galinheiros e piqueniques em pastagens |
| [Queijo](../../islands/surface/ilha_do_queijo.md) | BOP grassland | Roda, galerias, alimentos e rato |
| [Preguiça](../../islands/surface/ilha_da_preguica.md) | BOP gravel_beach | Um bloco |
| [Coco](../../islands/surface/ilha_coco.md) | RU tropics | Casca oca e polpa |
| [Música](../../islands/surface/ilha_da_musica.md) | BOP lavender_field | Coreto, salão e casa CTOV, blocos musicais |
| [Violão](../../islands/surface/ilha_violao.md) | BOP woodland | Seis cordas, boca alagada, discos |
| [Amor](../../islands/surface/ilha_do_amor.md) | BWG rose_fields | Piquenique, apiário e coreto |
| [Linda](../../islands/surface/ilha_linda.md) | RU flower_fields | Ruínas e luz enterrada |

As três formas especiais não usam a decoração terrestre comum. Para as outras dez ilhas, o perfil natural mantém os carvers, a superfície e a decoração do bioma fora dos lotes. A biblioteca privada salmoura.nbt foi criada por tools/smp_salmoura.py e fica em run/config/tpirateswg/smp-structures. Modelos importados como blocos visuais, sem tabelas de saque, jigsaws ativos ou entidades. Acesso, /locate e avanços não estão comprovados.

## Histórico de testes

- ia6i1ycw, seed 2235, 22 JARs. Duas panorâmicas parciais. O renderizador travou ao buscar uma camada emissiva do GeckoLib. Diagnóstico em 01/threads.txt.
- 5jn0ddi_, mesma seed. A seleção de arquivos incluiu o diagnóstico. A validação do executor agora recusa IDs desconhecidos. Após a correção de StudioClientModels, o Studio exportou 320 malhas no perfil reduzido, incluindo os dois animais pedidos. Há 31 tipos sem malha em fauna/errors.json. A galeria fauna/fauna.html requer Three.js via CDN. A disponibilidade do modelo não comprova nascimento em jogo.
- o092ck5_, 2235. Conferidas cinco panorâmicas antes da revisão dos biomas. A água ficou preta em altitude e o enquadramento cortou o Queijo. Preguiça tem um bloco visível. Música e Ovo tinham pouca vegetação. Execução interrompida para aplicar a orientação do autor. Nenhum ajuste de LOD.
- snkn3n1t, light com biomas. O GameTest detectou que Ovo ainda usava o bioma reserva com o BOP instalado. O índice passa a incorporar as entradas da tag quando o mapa é inicializado.

## Próxima conferência

Rever as evidências de 0, 2235 e −117. Medir a decoração no mundo. Verificar os acessos, cavernas, junções de chunks, raízes, iluminação e as espécies permitidas. Conferir os vãos dos modelos originais sem repetir percursos longos. Verificar o segredo da Preguiça e os recursos de cada ficha. Nenhuma das treze ilhas tem aprovação final.

## Carta 2 · perfis adicionais

A suíte sx_zlcn5 passou em 11 GameTests com build e JAR limpo. Nas seeds 0, 2235 e −117 conferiu 30 perfis adicionais, modelos, listas disjuntas, balcões das únicas e trocas. Não mede a presença de espécies ou de postos no terreno natural. A biblioteca local contém 43 modelos. Para a arena foram consultados [Phantom Node](https://market.phantom-node.com/post/coliseo-romano-mogah79f), [harvey_dad](https://www.minecraft-schematics.com/schematic/7954/) e [RagedSky](https://www.shulkr.com/en/schematics/9Z2Qqgm28SnV/colosseum-by-ragedsky). Sem importação ou compra. A escala local e a ausência de licença de redistribuição confirmada motivaram a arquibancada procedural.

iwyh5pt0, seed 2235, anterior às correções de relevo e navegação. Conferidos galinheiros das Mulheres, serraria dos Homens, apiários da Real e cozinha e pesca do Baratiê nos registros. As fotos mostram arbustos cobrindo o canal dos Homens e Pirata, corte rochoso nas Mulheres e uma cozinha isolada do mar em Baratiê. Repetir após corrigir. Real sem fauna por permissão explícita. Na Dominada, nenhuma guarnição observada no panorama diurno. Não atribuir presença por lista de spawn.

### 18/12 · 20h56–21h17 · etapa 11 · provisório

[Conversa recuperada no navegador](https://chatgpt.com/s/cx_6b25c7dff5f081919ed59ba7ed38652e) e capturas do autor. Ele reprovou o visual do trevo e pediu para preservar o atual até aprovar a troca. Nenhum substituto natural confirmado nos quatro sites. Sem reteste de Campos. Ver ficha e DECISIONS.

Alterados e testados na seed 2235 — bioma_woodland, correção, [gset4axq](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-gset4axq/evidence/habitat-loot.txt), quatro cabanas com saque, chão obstruído na foto. ilha_das_mares, primeira integração da gruta e postos, qtgd1pey e [ryecsig0](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ryecsig0/evidence/ilha_das_mares-clearings.txt), Gradle 0 e executor 1. Reaproveitado bioma_clover_plains yyf337_u, 113 trevos compatíveis com o modelo. Uma primeira implantação neste intervalo parcial, um perfil corrigido, dois IDs testados, zero aceites. Faltam nove novas implantações e dez aprovações para os respectivos totais de dez na hora. Nenhum reteste contado como entrega.

Próximo passo em Marés — analisar o suporte original da erva marinha sobre folhas em (-21978,51,4870) e as dez invasões vegetais no salvo ryecsig0. Não repetir o teste por alteração de verificador. Conferir se a porta realmente restringe a rota e se a saída é segura em sobrevivência. Avaliar a faixa reta diante da gruta, a praia e o acesso aos postos. Prosseguir Correios e Moinhos em paralelo ao próximo QA elegível, sem reutilizar a vila genérica. Pendentes pesquisa visual completa, fontes secundárias, múltiplas seeds de implementações alteradas, diversidade e visita livre. Sem LOD ou mapa completo.

### 18/12/2026 · 21h44 · Etapa 11 · Campos de Trevo provisório

Somente folhas de bioma_clover_plains. Seed 2235, dcdwllx1, [63 trevos completos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/evidence/giant-clovers.txt) na amostra, 19 Padrão, 13 Curvado, 17 Arbusto, 2 Gigante, 7 Espiral, 5 Chapéu. Zero divergências nos blocos esperados, fotos completas, Gradle e executor 0. Mapa parcial 1160/7052. [Vista superior](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/leve/screenshots/qa-20261218-214047-bioma_clover_plains-copa.png) com quatro folhas em coração mais legíveis. De lado persiste pouco contraste com a grama. [Conferência dos modelos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-dcdwllx1/evidence/folhas-diff.txt) com 2.310 blocos não foliares preservados. O resultado não exclui a interferência de azaleia observada em m4wbpodx em outras implantações.

Não repetir QA sem alteração efetiva. Aguardar avaliação visual do autor. Não alterar outras partes do trevo. Permanecem pendentes a revisão integral e a visita livre. Fora deste ajuste, retomar Marés pela evidência ryecsig0 antes de avançar Correios e Moinhos. Sem LOD ou mapa completo.


### 18/12/2026 · Etapa 11 · Marés, Correios e Moinhos

O autor escolheu Pequeninos e Campos de Trevo como referências conjuntas de acabamento para todas as ilhas, junto às referências cinematográficas. [Comparativo 2235](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/mares-referencias-2235.html) com as capturas existentes. Nenhum reteste dos favoritos.

**Marés, provisória e reprovada no visual.** Mudança registrada nas duas seeds — “Saída automática pelo corredor sul e bloqueio do botão norte na maré alta”. Em 2235, [ikfqa26m](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ikfqa26m/evidence/ilha_das_mares-clearings.txt), parcial 1115/7308, oito fotos, Gradle 0 e executor 1. Uma vinha em ar e encerramento antes da passagem. Unificado o critério de encerramento do cliente. Não repetir essa rodada.

Seed 0, [0frdmblq](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0frdmblq/evidence/gradle.log), parcial 1316/6970, oito fotos, Gradle 0. SMP tide exit passed. Porta em (−22364,52,4861), chegada a Z4860,05 em sobrevivência. Baixa abre, alta fecha, aproximação por dentro abre e após atravessar fecha. Preparação por teleporte, sem crédito de visita livre. Falta verificar clique externo, trovoada, jogadores em sentidos opostos e possíveis desvios. [Conferência dos blocos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0frdmblq/evidence/ilha_das_mares-clearings.txt). Executor 1. Três cipós em ar. Os dois primeiros ficam sob cipós do modelo. O terceiro em (−22356,76,4849) tem ar acima e tijolos de pedra a oeste. [Vizinhança no salvo](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0frdmblq/evidence/vine-neighbours.txt). Investigar origem antes de mexer na vegetação. Cada posto apareceu uma vez e as três tabelas de saque estão presentes, sem prova de coleta.

**Próximo trabalho.** Em Marés revisar a transição do gramado para a costa e a entrada visível do mar. O recorte reto e a passagem escura persistem. Não repetir as seeds fotografadas sem nova alteração efetiva. Correios e Moinhos continuam placeholders SQUARE. Comparar a carroça mail_cart com o globo colorido da torre e a oficina grain_workshop com a fábrica CTOV. Integrar serviços e rotas próprias antes do QA. Verificar permissões, implantação, comércio, farinha e entregas no jogo. Biblioteca privada com 108 modelos, sem ativação rural. Não retomar LOD ou mapa completo.

18/12 · 23h52 · Retomada solo. Marés 2235 nsz881j_ tem duas vinhas apoiadas e câmera corrigida no código. Ver QA_MARES.md. Não repetir por câmera ou verificador. Correios e Moinhos têm alterações de serviço compiladas, mas seguem com SQUARE. Próximo passo é resolver as moradias ausentes de Moinhos e integrar as estações próprias de ambas ao terreno, sem a praça compartilhada. Em Marés rever arco e encosta. Agrupar mudanças jogáveis elegíveis em mundos descartáveis. Nenhuma aprovação.
