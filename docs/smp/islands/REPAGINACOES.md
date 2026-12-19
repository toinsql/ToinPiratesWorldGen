# Ilhas a revisitar

**Ordem obrigatória por peça · autor, 18/12/2026 · prevalece sobre orientações anteriores.** 1) Mods instalados no modpack → 2) biblioteca dos oito acervos de estruturas de mods → 3) biblioteca de schematics baixados pelo autor em `F:/Structure Pack` → 4) somente schematics gratuitos, nesta ordem, Phantom Node → Minecraft Schematics → Shulkr → Bloxelizer → 5) pedir ao autor uma imagem de referência específica da peça. A cada etapa comparar em 3D com a referência, função, escala, acabamento, interior e terreno. Se nada for suficientemente parecido e bom, avançar à próxima fonte, sem aceitar uma peça inferior só porque existe. Registrar buscas e descartes na ficha. Esgotados os quatro sites, informar ao autor a ilha, a peça, a função, as dimensões e o que faltou. Aguardar a imagem e então replicar exatamente a peça mostrada, apenas para esse pedido. Avançar nas demais enquanto aguarda. GPT Image não substitui a imagem enviada pelo autor. Sem compra, improviso ou dispensa de QA.


**Biblioteca do autor · 18/12/2026.** Antes de cada ilha, inclusive ao retomá-la, conferir recursivamente `F:\Structure Pack`. O autor acrescenta arquivos continuamente. Atualizar com `python tools/smp_structure_pack.py`, abrir o filtro Structure Pack no [catálogo local](file:///F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/index.html) e comparar as novidades em 3D com a ficha e o destino. Procurar primeiro nos mods instalados, depois nos oito acervos, nas construções prontas da pasta e nos sites gratuitos conforme ESTRUTURAS.md. Incluir [Bloxelizer](https://bloxelizer.com/schematics) na pesquisa de schematics gratuitos após Phantom Node, Minecraft Schematics e Shulkr. Conferir também a página original dos arquivos do Bloxelizer que já estiverem na pasta. Registrar na ficha os caminhos relativos, origem e permissões conhecidas, adequação e descartes. Preservar os arquivos do autor. Não ativar pacotes, carregar mundos da pasta, construir substitutos ou presumir licença de redistribuição. Havendo lacunas, registrá-las e prosseguir a pesquisa.

## Acessos de Salmoura · 18/12

Coliseu e Pequeninos com quatro trocas verificadas em zo37yb4t e avwrpoml. Volta do Coliseu em _dtgh95f passou em 478 ticks, incluindo persistência do recorde. Rever iluminação e arquibancadas no primeiro, escala das copas no segundo. Permanecem pendentes as visitas livres e a avaliação de diversidade.

## Revisão temática de Salmoura · 18/12

Ver [evidências e lacunas](../qa/reports/QA_ESTRUTURAS.md) e o fim de PROGRESS.md antes das instruções históricas. Destino obrigatório, com estilo compartilhado por toda civilização presente. Comparar alternativas conforme references/tema.md da skill pirates-islands. Descartados hill_village e a arena de 64 blocos. Pequeninos usa shire de Shadow95 com dois carvalhos de mod. Conferir bordas e foto 1732. O Coliseu usa Colosseum-bloxelizer.nbt da biblioteca do autor, 161 × 58 × 193. Em 18/12, 20p6g064, 5c87g4rm e 5_ntv6m_ ficaram como controles anteriores às correções de entrada. O servidor skjnh1md passou 11 GameTests. Aberturas do Coliseu conferidas em sr8b0tor e dd5z87h0, soleiras dos Pequeninos em dd5z87h0. Ler o fim do diário e QA_ESTRUTURAS antes de repetir. Conferir trocas, volta, iluminação, copas e sobrevivência. Em 1zze0bwq a encosta da Real esconde o conjunto. Comparar os próximos candidatos da ficha com a foto 1701 e confirmar o porto desde o convés. LOD e mapas completos permanecem adiados.

## Revisão bloqueante após comparar a galeria de 17/12

- Retirar plantas SQUARE, HARBOR e BLOSSOM repetidas. Comparar Real, Dominada, Cassino, Pequeninos, Favela, Grécia, Japão, Espadachins, Homens, Pirata e Peixes. Conferir Música, Tropical e Mulheres contra as mesmas fileiras. Não repetir praça nem monumento.
- Substituir os protótipos por peças prontas. Revisar todos os métodos que escrevem blocos em SmpPorts e SmpSalmoura, incluindo arena, ambas as lonas, restaurante, Parque, bandeiras, Guarda-Chuva, templo, passarelas, oficinas, instrumentos e alvos. Auditar também os geradores anteriores e o Reino antes de liberar novas ilhas. Manter a versão dos saves históricos.
- Baratiê precisa de mar aberto e restaurante em formato de peixe. Nada de baía escavada em ilha de terra. No Mangue, a palafita feita por código foi retirada. Procurar peça pronta compatível.
- Conferir as ocorrências de tent, reeds, longship, garden_ruin e wood_camp. Recusar duplicatas fora das peças de vila de mod. Revisar surgimentos repetidos mesmo dentro da mesma ilha. [Evidências e seleção](../qa/reports/QA_ESTRUTURAS.md).

Iniciado em 17/12/2026. Atualizar a cada lote, incluindo ilhas repetíveis quando o mesmo problema surgir em mais de uma ocorrência. Guardar a evidência na ficha e no relatório de QA. Registrar aqui a data e a evidência de encerramento quando uma revisão for resolvida.

Falhas de geração, segurança, acesso e falta de motivo para visitar permanecem no [QA atual](../qa/reports/QA_SALMOURA.md). Uma proposta de melhoria futura não aprova uma ilha nem adia uma correção necessária.

| Ilha | Situação | O que observar ou experimentar |
|---|---|---|
| [Ilha Coco](surface/ilha_coco.md) | Adiada pelo autor | Manter os materiais atuais. Rever o acesso à cavidade, a iluminação e a colheita de polpa antes de repensar a casca. |
| [Ilha do Queijo](surface/ilha_do_queijo.md) | Adiada pelo autor | Preservar o concreto. Revisitar galerias, bocas de túnel, distribuição dos furos, ratos e recompensa alimentar. |
| [Ilha da Música](surface/ilha_da_musica.md) | Evolução futura solicitada | Depois da vila jogável, estudar luzes e partículas no ritmo do coreto e respostas sonoras aos instrumentos. Limitar o efeito ao local e evitar sobreposição entre músicos. |
| [Ilha do Ovo](surface/ilha_do_ovo.md) | Reavaliar após QA | Se os galinheiros ficarem concentrados ou raros, rever a distribuição por encosta e os ninhos em pastagens abertas. |
| [Ilha dos Campos](surface/ilha_dos_campos.md) | Reavaliar após QA | Conferir se os terraços ainda parecem uma grade com bordas retas e se a fazenda oferece uma colheita que compensa a viagem. |
| [Ilha Tropical](surface/ilha_tropical.md) | Reavaliar após QA | Conferir da água se o povoado se integra à enseada. Rever o acesso à praia e o perfil dos telhados. |
| [Ilha dos Papagaios](surface/ilha_dos_papagaios.md) | Reavaliar após QA | Checar se a mata deixa ver clareiras e se o pomar se integra às copas. |
| [Ilha dos Pandas](surface/ilha_dos_pandas.md) | Reavaliar após QA | Verificar se há clareiras acessíveis para observar pandas sem derrubar o bambuzal. |
| [Ilha dos Pandas Vermelhos](surface/ilha_dos_pandas_vermelhos.md) | Reavaliar após QA | Rever visibilidade do abrigo entre as árvores e acesso à encosta. |
| [Ilha da Preguiça](surface/ilha_da_preguica.md) | Preservar escala | Qualquer segredo futuro precisa manter um único bloco emerso. |
| [Violão](surface/ilha_violao.md) | Em teste | A câmera da seed 2235 perdeu a oficina. Conferir as seis notas e o desbloqueio de discos. |
| [Amor](surface/ilha_do_amor.md) | Em teste | Checar borboletas, beija-flores e vaga-lumes além das abelhas vistas em 2235. |
| [Linda](surface/ilha_linda.md) | Em teste | Conferir se a pista nas ruínas permite descobrir e extrair a luz. |

## Plantas compartilhadas ainda em SmpPorts · 18/12

- Nas cartas novas, SQUARE ainda serve Cassino, Favela, Grécia, Guarda-Chuva, Correios e Moinhos. Música também usa esse conjunto fora de SmpPorts.
- HARBOR ainda serve Homens, Pirata e Peixes. BLOSSOM ainda serve Japão e Espadachins.
- Nenhuma dessas implantações conta como final. Ao migrar uma ilha, retirar seu ID de LEGACY_TOWNS. Portos precisam também de integração própria do cais, pois o fluxo port ainda passa por harbor(). Um quarter atualmente só é desenhado em town.
- A Real saiu da praça compartilhada, mas a primeira vista aérea de 6vxpd_04 expõe gramado vazio e o fundeio não apresenta a torre acima da mata.

18/12 · A Dominada saiu do conjunto genérico nas cartas novas. Restam onze perfis de SmpPorts a repaginar. Larimar e Heliotrópio aguardam conjuntos reais de grande escala. A Dominada ainda exige revisão do combate e da diversidade.

### 18/12 · 19h54 · sem aceite

Coliseu svuic17x precisa de acesso à arquibancada. Dominada jcsd7g11 precisa de caminho pronto até a praia. Nos Pequeninos faltam copas mais altas. Larimar e Heliotrópio em 0ppl_a8h continuam sem cidades. Reutilizar evidências e não repetir testes de ilhas sem alteração.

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


### 19/12 · 13h01 · Salmoura em andamento

Primeira comparação [asn2tzu1](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-asn2tzu1.html). Em 12hxm3qs o arco de Marés continua fechado visualmente pela encosta do fundo. O porto exige adensamento e luz. Em Correios a torre apareceu inteira, caminhos descontínuos em meio às flores e silhueta distante do mar. Em Moinhos a entidade da mó faltava no salvo asn2tzu1. Preparada inicialização no ProtoChunk para os equipamentos e as estações. Conferir com --activity-only, sem contar como visita em sobrevivência. As cinco atividades adicionais são Peixes, Estaleiros Abandonados, Guarda-Chuva, Parque e Preguiça. Manter todas em revisão.


### 19/12 · 13h13 · Último estado das três prioridades

[Galeria comparativa com referências e rodadas identificadas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-19-12.html). Seed 2235 em todos os recortes. Não repetir os levantamentos de ilhas intactas. A vista geral 12hxm3qs antecede os ajustes localizados. A janela das 12h53 às 13h53 segue aberta. Oito IDs trabalhados e testados em escopos distintos. Nenhuma nova ilha concluída ou aprovada.

- Marés, kr_u_k2d. O salvo comprova três luminárias apoiadas e espaço para atravessar a abertura até a saída oeste. O log de informação não registrava a colocação. O exame por bloco na mesma rodada substitui essa evidência ausente. Faltam navegação em barco, integração das encostas e aproximação à densidade e à iluminação de porto.png e caveira.png.
- Correios, m0oyabch. Entrada da torre livre. A análise dos blocos indica rotas da estante até a mesa superior, a carroça e a oficina. O globo ainda não aparece na chegada pelo mar e as ruas têm interrupções. Verificar entregas nas duas ordens, pagamentos e persistência em sobrevivência.
- Moinhos, ufoa3unk. A porta de serviço foi orientada para a saída, alterando a procura de encaixe. Moinho em (35265,95,-4435), mó em (35239,95,-4466), composteira em (35297,95,-4456). Conferidas quatro portas sem bloqueios, nove modelos e cinco moradores presentes no recorte. A grade encontrou acesso à mó e à composteira. Desnível de um bloco visível na lateral. Contagem atual de 640 blocos de caminho, 39 trechos de pavimento e 13 postes. A medição anterior de 587 e 17 é de outro encaixe. Conferir a colheita, transmissão, retirada, entrega, desconexão e concorrência.
- Peixes, Estaleiros Abandonados, Guarda-Chuva, Preguiça e Parque, e3u0g_vn. Pré-requisitos conferidos por ID. Recompensas ainda não validadas em sobrevivência. Peixes e Guarda-Chuva mantêm plantas provisórias. Nenhuma aprovação por fotos ou grade. Não contar as rodadas como entregas.
