# Estruturas de Salmoura · revisão de 17/12

**Ordem obrigatória por peça · autor, 18/12/2026 · prevalece sobre orientações anteriores.** 1) Mods instalados no modpack → 2) biblioteca dos oito acervos de estruturas de mods → 3) biblioteca de schematics baixados pelo autor em `F:/Structure Pack` → 4) somente schematics gratuitos, nesta ordem, Phantom Node → Minecraft Schematics → Shulkr → Bloxelizer → 5) pedir ao autor uma imagem de referência específica da peça. A cada etapa comparar em 3D com a referência, função, escala, acabamento, interior e terreno. Se nada for suficientemente parecido e bom, avançar à próxima fonte, sem aceitar uma peça inferior só porque existe. Registrar buscas e descartes na ficha. Esgotados os quatro sites, informar ao autor a ilha, a peça, a função, as dimensões e o que faltou. Aguardar a imagem e então replicar exatamente a peça mostrada, apenas para esse pedido. Avançar nas demais enquanto aguarda. GPT Image não substitui a imagem enviada pelo autor. Sem compra, improviso ou dispensa de QA.


## Volta em sobrevivência · 18/12

[Cliente _dtgh95f](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-_dtgh95f/evidence/gradle.log), 2235. Reproduzir com python tools/smp_qa.py client --island ilha_do_coliseu --seed 2235 --build. [Foto da chegada](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-_dtgh95f/leve/screenshots/coliseu-volta.png). O comprador começou diante do pilar em 17608,5 66 49,5. Seguiu por teclas de movimento, desviou das colunas, passou pelas seis marcas na ordem e voltou à largada. Sem teleporte entre a compra e a chegada. O cronômetro mede apenas a volta, 478 ticks ou 23,9 s de jogo. O cliente desconectou, reabriu o mesmo mundo descartável e confirmou o mesmo recorde, em repouso na chegada, sem corrida ativa. A condição de saída da linha agora persiste junto do recorde.

Os 112 chunks da arena, 286.556 posições do modelo, 210 células da volta, quatro rotas e os dois produtos persistidos passaram. Quatro observações de fauna com origem permitida. A paleta inspecionada em zo37yb4t não possui fontes de luz. O teste dirigido não substitui a visita livre de muitos minutos, a inspeção das arquibancadas ou a experiência de chegada à noite.

## Compras no cliente descartável · 18/12

Servidor qxt2w2b7 com 11 GameTests e JAR aprovado. O teste das ofertas embutidas cobre recusa de saldo insuficiente, consumo correto e independência dos resultados. Rodar python tools/smp_qa.py client --island ID --seed 2235 --build com **um ID por execução** para o teste da interface. A rotina se limita ao mundo novo do executor. Depois das fotos ela fornece o custo exato, posiciona o jogador diante do balcão em sobrevivência e mira o bloco pelo cliente. Seleciona ambas as ofertas, usa clique rápido e confere no servidor saldo, produtos, usos e cursor. O log da compra é evidence/gradle.log. Não mede obtenção dos ingredientes, descoberta das partículas ou duração de visita.

- [zo37yb4t](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-zo37yb4t/evidence/gradle.log), 2235, pilar 17608 67 47. Oito couros por escudo, seis sílex por 16 flechas. Oito fotos, quatro rotas e 210 células livres. Um deslocamento de origem permitida. JAR aprovado.

- [avwrpoml](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-avwrpoml/evidence/gradle.log), 2235, bancada −17589 69 4364. Doze trigos por ensopado e seis maçãs por bolo. Menu de fabricação confirmado no servidor ao agachar de mão vazia. 187/187 chunks, seis portas, dois troncos, três achados registrados, um deslocamento de origem permitida. JAR aprovado.
- Controle l_gr4nu9 reprovado. A segunda compra preencheu a mão do teste e o bolo acabou colocado diante da bancada. Corrigido o slot ativo e verificados o menu e a posse dos produtos no servidor. O piso segue exigindo ar livre.
- Releitura independente com python tools/smp_verify_shire.py avwrpoml --trades e python tools/smp_verify_coliseum.py zo37yb4t --trades. O inventário salvo continha exatamente as recompensas esperadas e nenhum insumo das trocas. O executor passa essa opção em testes individuais novos. Omitir em arquivos históricos sem sessão de compras.

## Fechamento do piso e acessos aos balcões · 18/12

Releitura dos mundos descartáveis pelos verificadores do executor, sem regeneração. Nas três amostras do Coliseu, 286.556 posições comparadas sem divergência, zero lacunas em 24.673 pontos de terreno, quatro trajetos de 103 passos e 210 células livres na linha da volta, incluindo os cantos diagonais entre os seis pontos de SmpTrials. Acesso pela face sul do pilar de quartzo a Y67. Nos Pequeninos, dois espaços livres ao norte da bancada a Y69 sobre carvalho, seis portas com passagem dos dois lados.

| Seed | Coliseu | Chunks | Costa em 72 raios | Pequeninos | Chunks |
|---|---|---|---|---|---|
| 2235 | o5naryv7 | 112/112 | 8–13 | dd5z87h0 | 187/187 |
| 0 | iwbl5i84 | 111/111 | 7–13 | pysn0xzs | 176/176 |
| −117 | u9ocbkjf | 112/112 | 8–14 | u9ocbkjf | 187/187 |

Reproduzir com python tools/smp_verify_coliseum.py ID ou python tools/smp_verify_shire.py ID. As saídas arquivadas anteriores à extensão não incluem todas as linhas. Cinco controles em memória rejeitaram obstruções na largada, nas duas laterais, no pilar e em frente a ele. Em o5naryv7, habitats.json registrou deslocamento de um zumbi e um esqueleto, ambos de origem permitida. As oito vistas mostram o campo inteiro na panorâmica e pouca visibilidade à noite. A geometria não mede uma volta em sobrevivência nem confirma a interface de trocas.

## Acessos em 18/12 · etapa 11

As rodadas ficam em [salmoura](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/), sob mqdk-client-ID. Consultar evidence/*-blocks.txt, leve/logs/latest.log e leve/screenshots. O servidor skjnh1md passou os 11 GameTests, inclusive recorde pessoal e carta com 100 seeds. O teste do tempo pessoal usa dados em memória. Não prova uma corrida nem reconexão.

| Cliente | Seed | Coliseu | Pequeninos |
|---|---:|---|---|
| 20p6g064 | 2235 | 112/112, 8–13 blocos de costa | 187/187 antes da suavização |
| 5c87g4rm | 0 | 111/111, 7–13, névoa no campo | 176/176, cinco soleiras e dois baús impedem passagem |
| 5_ntv6m_ | −117 | 112/112, 8–14, campo visível a Y202 | 187/187, 216 blocos e dois troncos antes da correção |
| sr8b0tor | 0 | 111/111, 7–13, 286.556 nomes iguais após abertura | Fora desta rodada |
| dd5z87h0 | 2235 | 112/112, 8–13, quatro rotas livres | 187/187, 216 nomes, seis portas, dois troncos, sem aviso de conexão de muro |
| 6wptwhrg | −117 | 112/112, 8–14, falhou no trajeto norte | 187/187 e seis portas livres, verificador executado separadamente |
| pysn0xzs | 0 | Fora desta rodada | 176/176 e seis portas livres |

O exame de todas as 24.673 posições do solo reprovou sr8b0tor, dd5z87h0 e 6wptwhrg com 415, 401 e 152 lacunas em Y65. A leitura de 6wptwhrg mostra oito delas sobre as rotas, inclusive em 17567,65,−4541. A camada inferior era giz sólido. Em terreno novo a correção aproveita o substrato do próprio chunk, limitado à elipse. As medições antigas continuam como controle negativo.

Em 6wptwhrg, três observações do Coliseu registraram origem permitida e depois deslocamento. Já os esqueletos dos Pequeninos em 17587,15,105 e −17424,−24,−4503 (pysn0xzs) vieram de nascimento natural em posição proibida. Acompanhar evidence/habitats.json. Os grupos contam observações, não indivíduos. O campo unknown_origin preserva a incerteza de clientes antigos e entidades recarregadas. O filtro extra em FinalizeSpawnEvent preserva reprodução e transporte.

Os três primeiros clientes tinham 286.664 nomes corretos no Coliseu. O modelo bloqueava os próprios jogadores. Em 5c87g4rm o verificador novo encontra concreto preto em −17701,66,−65. Em sr8b0tor as quatro rotas de 103 passos têm chão e três blocos livres de altura. A imagem tunel mostra a saída para o gramado. Teste limitado às rotas e aos nomes dos blocos. Não cobre todas as colisões, iluminação, atracação ou visita real.

Nos Pequeninos verificar seis portas externas em ambas as faces, excluindo três junto a armários. As amostras de fauna em 5_ntv6m_ registraram uma aranha a Y42 e zumbis perto do limite do campo subterrâneo do Coliseu. A regra de origem exige Y até 40 e interior acima de 28. O registro de posição atual sozinho não informa a origem. O cliente agora consulta FinalizeSpawnEvent quando a mesma entidade continua carregada.

## Atualização incremental em uso · 18/12

Na retomada da ficha, a varredura identificou 12 novidades na pasta, totalizando 323 itens com prévia. O filtro **Structure Pack · último lote** permaneceu com 12 itens após nova execução sem alterações. A ordenação por modificação, a comparação e a busca pelo Coliseu passaram no teste do script. A nova Botanical Village Square introduziria a praça que o autor rejeitou nos Pequeninos. A Tea House tem três pavimentos destacados, em contraste com as moradias de encosta. Decorative Birch Grove merece comparação posterior com o habitat, mas as árvores do destino já vêm dos mods. Não acrescentei nenhuma das três à vila.

## Biblioteca viva e Coliseu · 18/12

`python tools/smp_structure_pack.py` indexou 311/311 arquivos de `F:\Structure Pack` em modo de leitura. Conferi as prévias em três pranchas. Repetir a varredura antes de cada ilha. No [catálogo](file:///F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/index.html) o teste do script HTML com DOM simulado encontrou 311 itens em sete páginas, comparou duas peças às cegas e isolou Colosseum-bloxelizer.nbt. Os mundos têm amostras e o schematic maior tem redução de resolução. Uma imagem do catálogo não comprova passagens, cores exatas ou mecânicas. Conferir o [Bloxelizer](https://bloxelizer.com/schematics) na sequência do guia. A [página de IndigoFox947](https://bloxelizer.com/schematics/colosseum-4) coincide com a arena local.

Executar `python tools/smp_verify_shire.py ID` e `python tools/smp_verify_coliseum.py ID` sobre os clientes descartáveis correspondentes. O primeiro verifica blocos de uso e troncos. O segundo compara nomes de blocos do modelo e mede a distância ao mar. Não validam estados orientados ou uma partida de sobrevivência.

## Novo ensaio de 18/12

No índice HTML, filtrar mods instalados ou biblioteca privada, ordenar por porte e comparar peças com nomes ocultos. O catálogo JSON mantém o censo dos mods separado. Gerar só o HTML com python tools/smp_structure_views.py --index-only. Para reconhecer quartos repetidos, usar python tools/smp_rooms.py shire e abrir a prancha de cortes. A análise agrupa posições de camas e área livre no mesmo andar sob rotações e espelhamentos. Verificar cada planta no cliente.

O teste 922zn6gg da versão Lios passou os onze GameTests após corrigir o centro dos chunks. No cliente 1zze0bwq, Gradle 0 com panorama ausente nos Pequeninos, oito imagens restantes e seis da Real, mapa parcial 1506/8554. A foto externa e seis quartos equivalentes reprovaram Lios. Em 18/12 substituí o protótipo por um recorte pronto de Shadow95. A [ficha](../../islands/surface/ilha_dos_pequeninos.md) indica autor e URL do ZIP. Manter o arquivo em build/smp-candidates/Hobbits_Village.zip. Conferência automática de SHA-256, leitura exclusiva das seções NBT 1.14.4 e conversão de estados antigos. Recriar a biblioteca com python tools/smp_salmoura.py. A nova prévia contém oito padrões distintos. A compilação concorrente 01nyz5_1 falhou por saídas Gradle em uso. Evitar iniciar duas compilações simultâneas.

## Acervo

Rodar python tools/smp_structure_views.py com numpy, Pillow e nbtlib após mudanças nos mods. Abrir F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/index.html e catalogo.json. Para preparar a biblioteca privada usar python tools/smp_salmoura.py. Neste ambiente nbtlib está em build/qa-nbt. Manter JARs e NBT fora da distribuição. O arquivo de versões é tools/smp_structures.lock.json.

Amostra de 225 JARs, 527 definições e 8.186 arquivos de estrutura. 8.173 linhas têm imagem. Examinei 14 pranchas de 7.854 hashes com imagem. A identificação binária não elimina rotações ou variantes visuais. Treze entradas não exibem blocos. Os 182 arquivos BWG com gzip incompleto serviram só à inspeção. O rastreio de pools encontrou caminhos para 495 definições e imagens para 494. Há referências parciais em 75 listas e 6.485 arquivos ligados. Restam 32 definições sem caminho identificado, além de conjuntos que precisam ser montados no cliente. Miniaturas e conexões possíveis não comprovam a geração de um conjunto.

A revisão das 27 vistas apontou a mesma praça na Real e nos Pequeninos, portos semelhantes e a repetição entre Japão e Espadachins. Rejeitar a troca isolada do bioma ou do monumento. Conferir o destino ao lado de cada rua, serviço e residência e reconhecer o lugar mesmo ocultando o destino na imagem. Consultar a análise de tema em .agents/skills/pirates-islands/references/tema.md.

## Triagem para investigar em jogo

- supplementaries:road_sign exige um povoado real ao qual apontar. Confirmar localização e destino ao seguir a placa.
- nova_structures:illager_manor e nova_structures:tavern_mangrove têm muitas possibilidades de conexão. Validar variantes e ameaças antes de escolher. A capital habitada exclui abandono.
- create_ltab:big_windmill e mvs:windmill oferecem escalas distintas de velas e edificação. Comparar a leitura no horizonte e os interiores.
- A silhueta de sky_whale_ship:whalearena e a embarcação aquamirae:pirate_ship não atendem à exigência do restaurante flutuante em forma de peixe. Prosseguir a pesquisa do Baratiê.
- Pequeninos e Coliseu têm decisões e descartes nas fichas. A arena continua pequena.

## Evidências anteriores à troca da vila

A rodada 1oox07p9 deixou a vista Real-mar ausente e dez alertas de habitat. Em b3k71gdv a costa da Real ainda enquadrou um paredão. A nova busca por água precisa de revisão. Nos Pequeninos os três achados de Dungeons and Taverns tiveram registros e capturas nas seeds 2235 (b3k71gdv), 0 (mu4orp0q) e −117 (pyz7y8zt). A primeira tinha cortes no fundo. Conferir os modelos inteiros após a troca. pfx0s_f3 passou 11 testes após retirar o sorteio repetitivo e antes da troca das estruturas principais. Nenhuma dessas rodadas aprova o conjunto atual.

## Ilha Real · clareiras e saque · 18/12

Rodadas em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-<rodada>. Usar evidence/ilha_real-clearings.txt e leve/screenshots. Releitura com python tools/smp_verify_clearings.py s6yhsoce ilha_real.

- n3654ies tinha quatro apiários. e1j41gy3 e lz4cwqal omitiram o campo de arco. No chunk 860 280 a grama alta no terreno a Y94 ocultava a diferença para as cinco colunas de pedra a Y88–89. Aceitar pedra não resolveu. A proteção superficial durante a escavação conserva a cobertura sob a implantação prevista. O solo continua sujeito ao limite de dois blocos e à recusa de água, troncos e copas.
- Na seed 2235, s6yhsoce completou nove fotos e uma ocorrência por posto. Hospedaria em 12808 94 4152, arco em 13768 94 4488, apiário em 13288 99 5192. Comparados 691, 556 e 15 blocos respectivamente. Castelo em 13646 80 5321 com 10.915 posições após excluir as 32 teias omitidas pelo importador. Foram conferidas propriedades em 3.615 posições dos quatro modelos. Houve 64 transições de grama para terra sob o castelo.
- O teste encontrou 14 tabelas de mantimentos, cinco da torre e 19 sementes distintas. O percurso calculado da borda da vila até a água teve 48 passos. Resta testar a nova inclinação, as duas câmeras internas e a disponibilidade dos menus. O GameTest iy11is7b falhou por ausência de chifre nas sementes consecutivas.
- A torre é visível do mar. O conjunto provisório ainda repete a praça e a encosta mostra uma borda reta. A captura de noite mostra fogo concentrado na chaminé. Falta visita livre, revisão das três seeds, diversidade e povoação completa.

Na versão da costa com variação lateral, seqc6lfq na seed 0 passou com 46 passos até -12767 62 725. O menu estava disponível em 19 posições. Revistas 11 fotos. A despensa está iluminada e o armário da torre, escuro e fechado por portas. As duas compras em sobrevivência, com materiais de teste fornecidos, consumiram pão e papel. O inventário salvo continha quatro cenouras douradas e uma bússola. Este teste inicia perto do balcão. Em vu_qvfnz os 11 GameTests passaram incluindo 64 inventários por tabela com sementes dispersas. Ambos precedem o fundeio.

## Real · retomada da vila de taiga · 18/12

- 6vxpd_04, 2235, versão com lodge. Conferência de frota, 20 peças do bairro, 19 tabelas, duas linhas de tiro e 46 passos até a água passou depois de exigir cauldron no lugar de lava_cauldron conforme SmpModels. Revistas 27 imagens.
- cz94w_7o, light, 11 testes passaram. Inclui controle de simetria e vegetação, antes da população e do novo limite para lagos.
- iu_t7306, -117, com rt_shepherd_1. Reprovada. 26 fotos, faltou posto-apiary. Fachada rt_mason_1 destruída por lava, fogo e remoção de porta. Verificar com python tools/smp_verify_clearings.py iu_t7306 ilha_real --fleet. A versão posterior protege mais um chunk da decoração, verifica lava entre Y78 e Y83 e espera pela seção da superfície no apiário. A vista da torre ainda expõe vazios ao fundo. Verificar o novo raio em outro cliente.
- A confirmação da população exige cada lote no log, contagem dos moradores e guardas vivos em entities/*.mca, tags e UUIDs distintos. Um MCA sintético confirmou leitura e rejeição de duplicata. Ainda é necessário conferir atuação, caminhos e riscos em jogo.

### Encosta e população da Real · 18/12

O diagnóstico inicial de renderização estava incompleto. Na própria região salva de y9owkqki, X+80 Z−95 em relação ao terraço, Y84–91 continham ar sob pedra a partir de Y92. Aumentar o raio de câmera não corrigia esse buraco. zktikgng sustentou a encosta mas expôs paredões quase verticais. A versão seguinte modula a subida por seed e faz a transição para a serra existente. Proteção limitada ao layout v2 com quarter e ao trecho acima do mar. O lago de lava vinha de decoração próxima. A proteção adicional de um chunk e a verificação dos blocos salvaram a oficina na repetição de -117.

Executar em mundos descartáveis com `python tools/smp_qa.py client --island ilha_real --seed <seed>`. Os relatórios abaixo de F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-<id>/evidence incluem gradle.log e ilha_real-clearings.txt. Para os cortes numéricos locais usar `python tools/smp_verify_royal_slope.py <id>`. Cada amostra tem 25.221 colunas atrás da povoação. O teste mede sequências de cinco ou mais blocos de ar sob terreno natural em Y64–159. Os desníveis comparam topos de terreno vizinhos nessa faixa. Não mede a ilha inteira.

| Rodada | Seed | Vãos | Observação |
|---|---:|---:|---|
| 6vxpd_04 | 2235 | 1.773 | Antes do pastor e da população |
| 4iv94hhh | 0 | 727 | Primeiros oito aldeões e dois golems salvos |
| y9owkqki | −117 | 7.472 | Pedreiro recuperado, encosta vazada |
| zktikgng | −117 | 0 | Reprovada por 768 desníveis de oito blocos ou mais, máximo 31 |
| b9k0tvg_ | 2235 | 0 | Antes da suavização, 118 desníveis de oito ou mais |

A bateria light ouuyzbu3 passou os 11 GameTests. Os dois tipos de moradores entram por STRUCTURE em chunks novos. O relatório de fauna observa também entidades recarregadas sem o rastreamento de origem em memória. Não contar observações como novos spawns. A prova de persistência lê tipo, tag, vida e UUID no arquivo MCA. Não mede a defesa dos golems, a atribuição de profissão nem o retorno à cama.

## 18/12 · Cartas novas e controle visual rejeitado

[Captura reprovada pelo autor](DOMINADA_REPROVADA.png) · q33fxrfs, seed 2235. A praça com fonte, as casas padronizadas e a torre destoante eram a planta de controle da Dominada. O cliente terminou com Gradle 0, mas o resultado visual foi reprovado. O terreno de Larimar registrou duas vilas de taiga nos chunks (−15, −506) e (15, −541). O novo verificador leu 3.497 chunks de Larimar e 3.590 de Heliotrópio e detectou as duas. Não interpretar cobertura parcial como vistoria integral.

A [comparação da antiga corte](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/ilha-real.html) encerra a etapa histórica. _bv03t08, 2235, terminou com 27 capturas, oito aldeões e dois golems salvos. Zero vãos de cinco blocos em 25.221 colunas, desnível máximo dois em 50.050 pares. Não transferir essas provas para a ocupação hostil.

7i8fg6wc · 11/11 GameTests antes da migração da corte. Na distribuição de 0 a 99 houve uma Dominada por seed, 52 no oeste e 48 no leste, |x| entre 35.186 e 35.374. Uma Real por mar intermediário, raios 1.002–1.450 em Larimar e 1.001–1.445 em Heliotrópio. Nenhum reino regional aprovado. Não há cidade própria em nenhum dos dois ainda.

### z49sft7j · 2235 · reprovada

27 capturas. A encosta passou em 25.221 colunas sem vãos de cinco blocos. Desnível máximo seis em 50.050 pares. A torre ficou escondida no fundeio, as laterais com terra descoberta e a rua obstruída na foto. O teste de blocos gravados confirmou duas embarcações, três postos únicos, duas linhas de tiro, doze aproximações, acesso de 69 passos à água e 19 sementes de saque distintas. Seis saqueadores e dois vindicadores salvos. Um vindicador matou o comprador de QA. A troca não passou. Na próxima rodada o comprador de QA usará invisibilidade para isolar o teste de menus. Nenhum efeito no jogador normal. Esta medição não vale como percurso de sobrevivência.

## 18/12 · Retomada das cortes, Pequeninos e Coliseu

[Terrenos 2235](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-0ppl_a8h/evidence/royal-villages.txt) · PLACEHOLDERS sem cidades. Larimar 3527 chunks e Heliotrópio 3590, nenhuma vila nos chunks examinados. Controles de q33fxrfs presentes. Mapas parciais de 891/21170 e 916/35532. Noite de Larimar obstruída. Corrigido enquadramento posteriormente, pendente repetir.

[Dominada 2235](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/dominada-z49sft7j-ndt_kbi3-jcsd7g11.html) · mesma seed. Mapas parciais ndt_kbi3 1604/25434, _d8vaqpt 1639/25434 e jcsd7g11 1616/25434. Visibilidade 153/162 nos três contra 46/162 em z49sft7j. Turfa exposta na janela local passou de 2525 para 2019 e 1975. Samambaias sobre turfa de 16 para 525 e 530. [Encosta](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-jcsd7g11/evidence/ilha_real_dominada-blocks.txt) sem vãos de cinco blocos, salto máximo seis. [Estruturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-jcsd7g11/evidence/ilha_real_dominada-clearings.txt) com seis saqueadores, dois vindicadores, três postos, 12 acessos e 19 sementes. Um morcego saiu do habitat de origem permitido. Comprador invisível de QA recebeu escudo e maçã dourada. Sem visita livre.

Pequeninos, controles pysn0xzs, dd5z87h0 e u9ocbkjf. Dois carvalhos completos por variante, 4163 blocos, 6 entradas. Ver evidence/shire-canopies.txt. Sem árvore nova. Coliseu, controles iwbl5i84, o5naryv7 e u9ocbkjf, 72 raios por seed até a água com 7–13, 8–13 e 8–14 blocos. Sem luz artificial nas 43 posições de cada ramal em Y67. Ver evidence/arena-light.txt. 

### 18/12 · Coliseu iluminado · 2235 · svuic17x

[Blocos e iluminação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-svuic17x/evidence/ilha_do_coliseu-blocks.txt). Arena em 17569,4351 na carta nova. 286716 blocos conferidos, 107/107 chunks do modelo, 72 raios com faixa de 8 a 13 blocos até a água. Mapa parcial 620/624. As 40 lanternas elevaram a luz de bloco para 4–12 em Y67 nas quatro linhas de passagem, com 43 amostras por ramal. Volta assistida em 476 ticks, recorde persistido, escudo e 16 flechas. Sem aceite. Arquibancada com boa vista, sem subida encontrada pelo teste simplificado. Foto norte obstruída. Câmeras corrigidas depois, sem nova rodada por essa razão. Avaliar somente junto à próxima mudança efetiva.

## Salmoura · 18 de dezembro · acesso e habitats

Seed 2235 em clientes descartáveis. [Galeria](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/index.html). Mapas parciais. Nenhum aceite.

| Rodada | Evidência | Limite |
|---|---|---|
| [d9wcy07u](file:///F:/Minecraft/PiratesWorldGen/smp-qa/stand-saved.txt) | Coliseu 599/624. Acesso oeste e bétula Y70 em sobrevivência depois da reconexão | Parapeito e visita livre |
| g7cqe767 | Farol 1280/7392 sem os três postos. Mangue 1109/7047 com ar sob o piso e oito células de solo divergentes no acampamento | Lote reprovado |
| [g7cqe767](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-g7cqe767/evidence/gradle.log) | Estações 1280/6241. Verificação independente do salvo com smp_verify_clearings.py, piquenique 64, apiário 15, acampamento 83, sem divergência | Falta experimentar a coleta. Não repetir |
| [wqv0gk6w](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-wqv0gk6w/evidence/ilha_do_mangue-clearings.txt) | Mangue 1060/7047, 356 células da torre, oito estacas e 124 águas em Y62. Pesca 158 e acampamento 83 | Copas tampam os postos. Avisos de escrita distante do delta BWG no entorno |
| [wqv0gk6w](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-wqv0gk6w/evidence/ilha_do_farol-clearings.txt) | Farol 1279/7392, torre 3176, acampamento 83, pesca 158, cabana 146. Praia a 32 passos | Rocha em +88 na chegada |

Peças da biblioteca privada em tools/smp_salmoura.py, sem alteração das permissões. ATi Structures Vanilla Edition fornece ati_structures/lighthouse. Trek fornece overworld/medium/mangrove_watchtower_1 e overworld/medium/camp_2. Explorify fornece campsite/tent/01. CTOV fornece village/plains/deco/beekeeper, plains/deco/picnic_mat, plains/jobsite/chicken_coop, plains/house/small_3, beach/jobsite/fishing_hut e beach/house/small_1. Os nove modelos foram comparados em duas vistas locais. O acampamento Trek ainda aparece em vários perfis, assim como a torre e a tenda. Substituir as cópias externas à exceção de vila antes de aprovar. Os 323 itens do autor não mudaram na conferência. Nenhum pacote ativado e nenhuma redistribuição autorizada por inferência.
