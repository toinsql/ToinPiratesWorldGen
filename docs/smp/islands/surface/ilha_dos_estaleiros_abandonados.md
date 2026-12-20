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
