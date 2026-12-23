# Ilha dos Estaleiros Abandonados

## Escopo vigente · 19/12

- **Ilha** — Resgate naval (vila ou destino com atividade central).
- **Peças** — dique seco, casco aberto, seis pares de ferragens, serraria, navio e ruína.
- **Vistas** — dique vazio, nervuras e corredor de resgate.
- **Prova de conclusão** — percorrer a quilha e alcançar os seis pares.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_dos_estaleiros_abandonados` · [L693](../../MASTER_PLAN.md#L693) · [Índice das referências](../REFERENCIAS.md)

## Composição e atividade

Vasculhar o casco e recuperar ferragens do estaleiro abandonado. [Pesquisa de composição](https://www.planetminecraft.com/project/abandoned-fishing-village---a-minecraft-project/). Comparar as costelas do casco com o navio na água e conferir os espaços de salvamento. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `longship`. Fora do núcleo, procurar saw, garden_ruin, wood_camp em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma regions_unexplored:rocky_meadow, alternativa minecraft:plains. Minérios — minecraft:iron_ore, minecraft:copper_ore.
- Superfície — alexsmobs:seagull, naturalist:crab, minecraft:turtle.
- Subsolo — minecraft:lush_caves com minecraft:drowned, minecraft:cave_spider, minecraft:bat.
- Mesa de flechas com mão vazia — 12 `iron_nugget` → 1 `shears` e 8 `oak_log` → 2 `barrel`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 19/12 · Ocupação pontual abandonada

[Referência de duas vistas](../../references/conceitos/ilha_dos_estaleiros_abandonados.png). Sem moradores.

> Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas estaleiro abandonado, esqueletos de embarcações, navio comprido de madeira, ferramentas e peças navais, serraria, jardim em ruínas e acampamento de lenhadores abandonado, prado rochoso e costa de caranguejos, gaivotas e tartarugas. A silhueta de enormes costelas curvas de casco inacabado em madeira envelhecida com barras de ferro emergindo da névoa entre falésias e prados desgastados pelo sal. Embaixo ver de perto o casco aberto, ferramentas e ferragens parcialmente submersas. Sem vila, cidade, casas ou população. Referência visual para mod Minecraft Java original, feita de blocos, sem texto. Díptico cinematográfico paisagem, acima chegada pelo mar vista do convés e abaixo vista de exploração a pé no mesmo lugar. Luz de fim de tarde e vegetação nativa preservada, escala de jogador. Sem HUD.

### 19/12 · Implementação em revisão

O visitante reconhece as ferragens das seis costelas e usa tesoura em cada bordo. Cada uma das doze barras libera um rebite uma única vez por jogador e desgasta a tesoura. Com as duas laterais completas recupera uma corrente. Voltar à serraria com as pepitas. Conferir distância de interação, repetição e persistência. A forma atual do casco ainda precisa de comparação com a referência.

### 19/12 · [Atividade e3u0g_vn · 2235](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-e3u0g_vn/evidence/ilha_dos_estaleiros_abandonados-activity.txt)

Doze barras de ferro nas duas bordas do casco. Falta verificar o desgaste da tesoura e a persistência individual. Apenas pré-requisitos verificados, sem aprovação. [Comparação das sete capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-e3u0g_vn/evidence/atividades-review.jpg).

## 19/12 · Estrutura do casco

A captura e3u0g_vn mostra travessas baixas numa clareira. O conceito exige cavernas de madeira abertas sobre o canal e mata nas encostas. Dois ângulos do catálogo. Dungeons and Taverns end_castle_galleon_dock_1 e 2 têm torres e fachadas de alvenaria vermelha. As variantes rightsideup_full_degraded e sideways_full_degraded de shipwreck (9 × 9 × 28) são cascos quebrados sem as costelas altas da referência. Nenhuma escolhida. A busca nominal nos oito acervos e nos 323 itens do Structure Pack não identificou dique seco compatível. Na web, o navio completo e a plataforma petrolífera do Shulkr não reproduzem o estaleiro. Preservar a ocupação pontual. Não aprovar as travessas como substituto.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

O conceito da principal mostra uma sequência alta de cavernas abertas, dique na boca do canal e mata no fundo. Não aceitar as travessas atuais. O resgate precisa de acesso a seis pares de ferragens separados por dois blocos, vão de 14 e extensão mínima de 11 blocos úteis. A tesoura retira fragmentos por jogador, a marca indica a próxima ferragem, o último par completa a corrente e o progresso permite regressar.

Conferidos em dois ângulos no catálogo os módulos end_castle de Dungeons and Taverns e o casco rightsideup_full_degraded. A alvenaria com pontes vermelhas e o casco baixo não reproduzem as nervuras do conceito. A triagem compartilhada dos oito acervos e dos 323 itens do Structure Pack não apontou dique compatível. Consulta adicional por dique seco, estaleiro e navio em construção, em ordem de fonte. [El Vasa](https://market.phantom-node.com/post/el-vasa-rjkbyp9b), [HMS Victory](https://www.minecraft-schematics.com/schematic/7162/), [Ship](https://www.shulkr.com/en/schematics/Uw8t1FMCoUHn/ship) e [Ship frigate](https://bloxelizer.com/schematics/ship-frigate) não demonstram um esqueleto aberto no dique. Nenhuma importação, licença ou inspeção 3D externa presumida. Solicitada à principal a imagem específica da peça. Sem mudança de jogo ou pedido de reteste.

### Referência específica do autor · 19/12 · dique-seco

[Original recebido](../../references/autor-1912/dique-seco.png). Dique seco de alvenaria com esqueleto de madeira aberto, nervuras altas, vão interno 14 e comprimento útil mínimo 11 para seis pares de ferragens do resgate. Restrita a esta peça. Pendente de implementação e comparação no cliente.


### Histórico da entrega até d30ab7c · preservar o escopo vigente

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

Complemento C. A imagem específica [dique-seco.png](../../references/autor-1912/dique-seco.png) recebida do autor substitui o bloqueio anterior apenas para esta peça. O modelo local em tools/ilha_dos_estaleiros_abandonados.py mede 29 × 14 × 37, com 3.402 células. O piso mescla alvenaria gasta e musgosa. Há quatro escadas de dois blocos, dois corredores laterais, bancos, lanternas e mesa de ferraria em (−11,1,21). Sete armações abertas ladeiam a quilha dupla e sobem até 13 blocos acima do chão. Entre X−8 e X7 há 14 células livres nas alturas de conferência. Seis pares de barras nos suportes X±7, Y3 e Z16,18,20,22,24,26 ocupam 11 blocos inclusivos. Chegar pela margem e escolher uma fileira. Recuperar as ferragens com a tesoura, retomar as que faltarem, completar a corrente e trocar os fragmentos por outra tesoura.

Verificação em memória do modelo, sem mundo. A busca ortogonal visitou 620 posições com dois blocos livres, incluindo entradas nas duas extremidades e a face externa das doze barras. Todas as células da estrutura são conexas por faces. O antigo gerador de travessas e dragagem retangular deixa de executar nesta ilha. A posição acompanha a busca costeira por seed. Serraria, jardim em ruína e acampamento dependem de três clareiras próprias. Não importar edificações de fundo da referência específica. Conferir em jogo o vão, contorno das nervuras, degraus, luz rasante, visada no canal, contato da alvenaria, possíveis invasões de vegetação, mesa e o resgate. Sem aceite visual.

- 19/12 · ilha_dos_estaleiros_abandonados · f8g6gtfz · seed 2235 · Recusa de saw [1380,-284] Y91 giro 1 e wood_camp [1398,-260] Y94 giro 1. Corrigir seleção dos dois postos, buscar apoios naturais alternativos. Preservar o dique. Conferir presença e acesso dos dois postos. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log e leve/screenshots/*-ilha_dos_estaleiros_abandonados-*.png. Retestar só o que mudar.

- 19/12 · ilha_dos_estaleiros_abandonados · f8g6gtfz · seed 2235 · evidence/dique.json. Origem 22090,65,-4410. Todas as 3.402 posições ocupadas, mas o carregador substituiu 350 tijolos musgosos e 296 rachados por comuns. Corrigi em SmpModels apenas para wreck_drydock após a abertura do cliente. Rever as 646 posições na próxima implantação. A chegada por mar oculta as nervuras sob copas e a vista de chão está cortada. Ligar o resgate à enseada visível, preservando árvores. Não deslocar só a câmera. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log e leve/screenshots/*-ilha_dos_estaleiros_abandonados-*.png. Retestar só o que mudar.

### 19/12 · Ordem D · Navio do estaleiro

A ficha inclui navio ao lado do dique. Comparei os dois ângulos de with_mast_degraded, Lithostitched 1.8.1, overlay.breaks_seed_parity/data/minecraft/structure/shipwreck/with_mast_degraded.nbt, frente ao barco incrustado de Seadwellers e ao navio intacto de Towns and Towers. O primeiro tem casco e mastro quebrados. Escolhido para a ocupação abandonada. Hash do JAR confere com inventário. Modelo privado, 9 × 13 × 28, 649 blocos, três baús sem NBT de saque importado e zero entidades. O solver de ancoragem usa rascunho de quatro blocos, leito mínimo de seis e distância da margem de 12, com posição por seed. Deck próximo da linha da água. Conferir acesso pelo mar e integração no conjunto, sem retestar geometria do dique que não mudou.

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_estaleiros_abandonados · [8 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_dos_estaleiros_abandonados.jpg) · Dique com 3.402 posições ocupadas, 646 tijolos substituídos pelo carregador, já corrigido pela principal para o próximo lote. Nervuras ocultas pela mata, saw e wood_camp recusados. Conferir enseada, materiais, ambos os postos e trajeto do resgate.

### 19/12 · Ordem D · ajuste de implantação

f8g6gtfz registrou os 3.402 blocos do dique, com copas atravessando seu interior e duas recusas de postes. Instalar os blocos efetivos de alvenaria antes das feições de vegetação, preservando a geração em toda célula restante. Serraria e acampamento procuram cota mais baixa nos flancos próximos do dique e espaçamento compatível. Manter a mesma geometria e os seis pares. A principal corrigiu substituição de 646 blocos musgosos e rachados no carregador. Conferir os apoios, acesso, navio, chegada e aparência da alvenaria.

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_estaleiros_abandonados · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_estaleiros_abandonados.jpg) · Nervuras visíveis de cima. A parede frontal oculta o casco na chegada. O jogo recusou wood_camp [1378,-280] e saw [1375,-278]. Corrigir os dois apoios e o acesso do resgate. Verificar o piso pelas ferragens e os postos após mudança. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

### 20/12 · Swarm (`estaleiros`) · Correção integral de `ofn5fnog` · aguardando integração e QA

Leituras e referências reabertas nesta rodada: `AGENTS.md`, `.agents/skills/pirates-islands/SKILL.md` e `references/{lotes,decisoes,tema,revisao}.md`, `docs/smp/PROMPT_RETOMADA.md`, `docs/smp/coordenacao/PROMPT_TRABALHADOR.md`, `docs/smp/README.md`, `docs/smp/MASTER_PLAN.md` (L693 / §6, §9.1, §11, §19, §20), `docs/smp/DECISIONS.md`, `docs/smp/ETAPAS.md`, `docs/smp/NEXT_AGENT_PROMPT.md`, `docs/smp/MOD_INVENTORY.md`, `docs/smp/references/original-request/PEDIDO.md`, `docs/smp/islands/{REFERENCIAS,ESTRUTURAS,REPAGINACOES}.md`, `docs/smp/qa/reports/QA_MONTANHAS.md` e suas 6 paisagens (`01..06.png`), `docs/smp/qa/reports/DOMINADA_REPROVADA.png`, `PROGRESS.md` (estado atual até `x0_7xp0f`), `docs/smp/coordenacao/caixas/ilha-02.md`, `docs/smp/references/conceitos/ilha_dos_estaleiros_abandonados.png`, `docs/smp/references/autor-1912/dique-seco.png` e todas as 9 capturas de `ofn5fnog` (seed 2235) mais a comparação com Pequeninos e Campos de Trevo.

**Nota sobre `smp_island.py` e acervos:** `python tools/smp_island.py ilha_dos_estaleiros_abandonados` falhou em uma verificação anterior de `Reino Central` (linha 654 de `MASTER_PLAN.md`, arquivo compartilhado não editado). `REFERENCIAS.md` confirma ausência de fotos de caderno próprias para este ID. Na conferência recursiva de `F:/Structure Pack` e `structure-pack.json` (323 entradas), inspecionei em dois ângulos `lumberjack.nbt` (SHA `2fcc41a6...`, `22 × 31 × 29`, 3.488 blocos): trata-se de mansão/taverna ornamentada de telhado roxo escuro e piso vermelho, incompatível com a ocupação pontual abandonada da ficha — descartado. Mantidos `saw` (CTOV `village/beach/jobsite/sawmill`, `9 × 10 × 9`, 81 colunas não aéreas, `lantern`, `stonecutter`, zero blocos `jigsaw` posicionados), `wood_camp` (Trek `overworld/medium/camp_2`, `8 × 5 × 9`, 48 colunas, `campfire`, `torch`), `garden_ruin` (Trek `overworld/common/ruine_5`, `4 × 4 × 6`, 24 colunas) e `wreck_mast` (Lithostitched `with_mast_degraded.nbt`, `9 × 13 × 28`, 649 blocos, 3 baús sem NBT importado).

**Diagnóstico comprovado em `ofn5fnog` (seed 2235):**
1. **Parede frontal bloqueando o casco (`mar.png`, `destino.png`):** em `tools/ilha_dos_estaleiros_abandonados.py`, `z = MAX_Z = 39` (boca voltada ao mar) fechava `x = -12..12` com parede sólida de tijolos de 7 blocos de altura e cerca no topo, escondendo as nervuras e o casco na chegada pelo mar.
2. **Contato com a água (`destino.png`, `mar.png`):** o perímetro do dique parava em `y = 65`, expondo faixa de terra marrom acima da água da enseada.
3. **Recusa de `saw` `[1375,-278]` e `wood_camp` `[1378,-280]` (`gradle.log`, `posto-saw.png`, `posto-wood_camp.png`):** o planejador amostrava apenas 9 pontos sem considerar todas as colunas ocupadas; em seguida `super.applyBiomeDecoration` plantava glicínias (`regions_unexplored:rocky_meadow`) sobre os dois postos antes de `placeClearing`, e `posto-saw.png` mostra a câmera literalmente dentro de folhas roxas.
4. **Câmera `chao.png` dentro da quilha:** `NaturalClientQa.java` posicionava `chao` em `(x+0.5, ground+1, z+26)` = Y=66, exatamente dentro do tronco da quilha (`y=1..2` relativo a `floor=65`), revelando cavernas por culling interno.
5. **Comparação com Pequeninos e Campos de Trevo:** a mata de glicínias e as encostas naturais preservam a silhueta em camadas (sem vila genérica como em `DOMINADA_REPROVADA.png`), mas a parede fechada, a faixa de terra sob o dique e os dois postos ausentes deixavam a chegada e a exploração abaixo das referências.

**Correções entregues (preservando 100% do entorno natural):**
- `tools/ilha_dos_estaleiros_abandonados.py`: boca sul voltada ao mar (`z = MAX_Z = 39`, `x = -12..12`) **totalmente aberta** no nível do piso (`y = 0`) revelando as sete nervuras, a quilha dupla e os seis pares de ferragens desde o convés e `destino`. Parede norte (`z = MIN_Z = 3`) mantida como arrimo da encosta com duas passagens (`x = ±9, ±10`) e três lanternas no topo. Silhueta das nervuras refinada com curva de bojo mais fluida, alargamento superior em `column(8)` a partir de `y = 9` (oito blocos livres sobre o corredor de resgate `x = ±8`), proa e popa escalonadas dentro de `[MIN_Z, MAX_Z]` e `y <= 13`, longarinas longitudinais de abeto em `x = -4, 3`, 27 lanternas com apoio verificado (incluindo luz direta junto à mesa de ferraria em `(-12,2,21)` e balizas na boca sul `(±13,8,39)`), e cercas de borda com conexões limpas. Validação local: `3.338` blocos, `3.338/3.338` conexos por faces em 3D, `533` posições acessíveis, vão interno `14` (`y = 5..11`), 6 pares em `x = ±7, y = 3, z = 16..26`, mesa de ferraria em `(-11,1,21)`, 4 escadas duplas e boca sul livre. **Exige regenerar `salmoura.nbt` via `python tools/smp_salmoura.py`.**
- `src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpShipyardSite.java`: classe dedicada com (a) planejamento `planClearings` verificando **todas** as colunas não aéreas do modelo girado e offsets internos (`rim = 1`), evitando a linha de visão direta ao sul da boca do dique, priorizando flancos baixos (`Y=74..82`, `dist ~62`) com fallback determinístico em toda a enseada; (b) `beforeVegetation` e `appliesGuard` para `saw`, `wood_camp` e `garden_ruin`; (c) `isMeadowSoil` aceitando `DIRT` e `BASE_STONE_OVERWORLD` no prado rochoso; (d) `extendFoundation` estendendo alvenaria gasta/musgosa **exclusivamente** sob o perímetro da própria estrutura (`abs(dx) >= 13 || dz == 3 || dz == 39`) até o leito sólido, sem tocar no entorno.
- `tools/swarm_ilha_dos_estaleiros_abandonados.patch` (validado em dry-run Python): integra `SmpShipyardSite` em `SmpClearings.java`, `SmpOutpostGuard.java`, `SmpSalmoura.java`, `NaturalChunkGenerator.java` (coloca os três postos em `applyCarvers` antes da vegetação, protege apenas seus blocos efetivos + ar de passagem sob teto, estende a fundação sob o dique e evita reavaliação pós-vegetação) e corrige apenas o enquadramento de `chao` em `NaturalClientQa.java` para o corredor leste (`x+9.5, floor+2.6, z+38` olhando para `x+2.5, floor+4.2, z+18`).

**Verificações pendentes no QA pela principal (`--mudanca "ilha_dos_estaleiros_abandonados=boca sul aberta do dique com nervuras curvas, proa/popa e fundação submersa; planejamento completo de saw, wood_camp e garden_ruin antes da vegetação"`):**
1. Chegada pelo mar (`mar.png`) e `destino.png` mostrando claramente as sete nervuras, quilha dupla, ferragens e alvenaria apoiada no leito (sem faixa de terra nem parede bloqueadora), junto ao navio `wreck_mast`.
2. Presença integral de `saw`, `wood_camp` e `garden_ruin` sem erros `Rejected shipyard post` no `gradle.log`, com copas naturais preservadas ao redor e fora dos interiores.
3. Vista `chao.png` no corredor de resgate (sem clipping na quilha), `noite.png` com as 27 lanternas acesas e prova de atividade dos 12 `iron_bars` + acesso à mesa de ferraria e às quatro escadas.

### 20/12 · Rodada 2 (`estaleiros`) · Resultado `wd0vgmju` e acabamento final

**Resultado `wd0vgmju` (seed 2235):** [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-wd0vgmju/evidence/comparacoes/ilha_dos_estaleiros_abandonados.jpg). Todos os cinco modelos passaram **100%** (0 erros em **4.392 blocos**): `wreck_drydock` (3.338), `wreck_mast` (649), `saw` (275), `wood_camp` (83) e `garden_ruin` (47). `chao.png` ficou fiel a `dique-seco.png` ao longo do corredor leste. Divergências residuais corrigidas nesta rodada 2:
1. **Silhueta e escala da boca sul (`mar.png`, `destino.png`, `noite.png`):** em `tools/ilha_dos_estaleiros_abandonados.py` (`MAX_Y=20`, tamanho `29 × 21 × 37`), adicionados **guindaste assimétrico leste** (mastro em `x=14, z=37` até `y=19`, lança até `x=10` com correntes, lanternas pendentes e barril contrapeso em `z=35`), **turco de atracação oeste** mais baixo (até `y=16`, lança até `x=-11` com lanterna pendente), e **lanternas de topo nas nervuras** `z = 9, 21, 33` (`y=14`). Validação local: `3.388` blocos, `3.388/3.388` conexos 3D, `533` acessíveis, `38` lanternas apoiadas, boca sul `x=-12..12` livre e vão interno `14` + 6 pares de ferragens preservados. **Exige regenerar `salmoura.nbt` via `python tools/smp_salmoura.py`.**
2. **Faixa de terra sob o perímetro e trapiches de atracação:** em `SmpShipyardSite.java`, `extendFoundation` agora substitui até 2 blocos de `DIRT`/`SAND` diretamente sob o perímetro do próprio dique para eliminar a faixa marrom na água; `drawMooringPiers` projeta dois **trapiches curtos de madeira** (`x = ±13..±14, z = 40..44`) com estacas de carvalho escuro até o leito, barris e balizas iluminadas (`y = floor+2`), mantendo `x = -12..12` totalmente aberto.
3. **Visada limpa de `saw` e `wood_camp` (`posto-saw.png`, `posto-wood_camp.png`):** em `SmpShipyardSite.protectOutpostApproach` (acionado via `SmpOutpostGuard.java`), protegida apenas uma pequena bolsa de **ar** (`y = +1..+5`, nunca alterando solo ou copas ao redor) na face frontal sul/leste de `saw` e `wood_camp` e acima da fogueira de `wood_camp`, evitando troncos de glicínia diretamente na frente da entrada e da fumaça.
4. **Patch mínimo rodada 2:** `tools/swarm_ilha_dos_estaleiros_abandonados.patch` (2 hunks, 1.239 bytes, dry-run Python OK contra o estado pós-rodada-1 em disco).

**Verificações no próximo QA (`--mudanca "ilha_dos_estaleiros_abandonados=guindaste e turco assimétricos na boca sul, trapiches de madeira e lanternas no topo das nervuras; fundação ancorada na costa e proteção aérea na entrada de saw e wood_camp"`):** silhueta do guindaste/trapiches/alvenaria sem faixa de terra em `mar.png`, `destino.png` e `noite.png`, e visibilidade limpa das fachadas de `saw` e `wood_camp` em `posto-saw.png` e `posto-wood_camp.png`.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Cascos pela metade e ferramentas largadas. Dali saem as primeiras peças de um navio de verdade.

- Desafio: Coletar minecraft:copper_ingot 16. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `create:wrench`.
- Minérios: minecraft:iron_ore, minecraft:copper_ore.
- Moradores na superfície: alexsmobs:seagull, naturalist:crab, minecraft:turtle.
<!-- /motivo -->
