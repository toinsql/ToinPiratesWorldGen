# Otimização do FLOODBORN · 24/12/2026

Máquina das medições: Ryzen 5 5600G com vídeo integrado Vega, 16 GB, 1920×1080, distância de visão 10, simulação 12, sem shader, mundo local (cliente e servidor no mesmo PC). Base medida com 6 GB para o Java. Depois das mudanças, tudo com **3.500 MB**.

## O que pesava e o que mudou

| Peso achado | O que foi feito | Antes | Depois |
|---|---|---|---|
| Navio do menu desenhado sem parar | redesenha a 30 por segundo com o mouse parado | 6,6 quadros/s | 59,7 (o jogo trava o menu em 60) |
| Folha de figuras dos blocos com a pele de todos os bichos (pedido errado do Grappling Hook Mod) | `EntityAtlasMixin` + `FbAtlas`: ficam só as que algum modelo usa | 16384×8192 (683 MB de vídeo) | 8192×4096 (171 MB); processo −950 MB |
| JARs internos lidos três vezes | `FbTrim`: as cópias apontam para a mesma | 176 MB repetidos | 0 |
| Moldes de modelos guardados depois de prontos | `FbTrim`: soltos após a carga | 145 MB | 0 |
| Animações dos golpes de frutas, chefes e NPCs lidas todas ao abrir (e duas vezes, por AzureLib e GeckoLib) | `FbTune.libraries` e `FbAnimations`: arquivo grande entra quando o dono aparece, em segundo plano | ~900 MB | ~30 MB |
| Lista de classes dos mods, perfilador do spark sempre ligado | `FbTrim` e `spark/config.json` | ~100 MB | ~30 MB |
| Desenhistas dos golpes chamados em seis momentos do quadro | `FbFruitStage`: cada momento chama só quem o usa (73 → 5, 8, 1, 2, 65 e 1) | 7,1 % do quadro | 5,6 % |
| Luz da água recalculada em todo quadro | `SeaLightMixin` | 14,8 ms no Baratiê | 13,6 ms |
| Bichos e itens longe de todos pensando em todo tique | `FarRestMixin`: passo lento depois de 48 e 96 blocos | 41,2 ms por tique na Dominada | 28,5 ms |
| Etiquetas de depuração do Veil no vídeo | `VeilQuietMixin` | 1,2 % do quadro | 0 |
| Entrada no mundo parada | contagem do Wildex e planta da capital feitas ao abrir o mundo | 10,9 s | 3,8 a 4,8 s |
| Regras de chão testadas uma a uma em cada bloco | `FbSurface`: a lista é filtrada uma vez por bioma, na mesma ordem | 20 % da geração | 9 % |
| Dono de cada coluna e porto procurados de novo a cada bloco | `NaturalIslands.ColumnOwner` e `SmpPorts.get` | 28 % da geração | 14 % |
| Ímãs do Alex's Caves lidos bloco a bloco em volta de toda criatura com ferro | `MagnetScanMixin`: pula seções sem ímã | 2,8 % do tique | 0 |
| Trocas de aldeão montadas só para gravar o mundo (o mapa do Alex's Caves procurava uma cabana) | `OffersOnDemandMixin`: nascem na primeira conversa | paradas de 2 s | 0 |
| Receitas liberadas uma a uma pelo Quark na primeira entrada, cada uma percorrendo todas as conquistas | `UnlockIndexMixin` + `RecipeUnlockedMixin`: índice por receita, mesmos prêmios | 3,5 s de servidor parado | some da lista de paradas |
| Conquistas filtradas pelo ProgressiveStages comparando todas com todas | `HiddenAdvancementsMixin`: conjunto no lugar da lista | 2 s parado na entrada | some da lista; entrada inteira 4,5 → 2,3 s |
| Água marcada na geração recalculada toda de uma vez quando a ilha entra em jogo | `StillWaterMixin`: fonte cercada fica quieta; o resto corre nos 3 s seguintes, com a mesma conta | 60 % do servidor na chegada; 17,3 s de atraso | some da lista; 2,0 s de atraso |
| Osso de animação procurado por nome no modelo inteiro, todo quadro | `ModelPartNameMixin`: a primeira busca vale para sempre | 2,5 % do quadro no mar | 0 |

## Mapa pronto: `/pirates preparar`

`/pirates preparar tudo | ilha <id> | mar <nome> | parar | estado`, só para operador. Provado em servidor dedicado de 4 GB com duas ilhas. **O mapa inteiro nunca foi rodado**, por ordem do autor.

| Prova | Resultado |
|---|---|
| Baratiê (6.509 chunks) | pronto em 168 s |
| Ilha Real Dominada (25.745 chunks) | pronta, em várias aberturas do servidor |
| Desligar no meio | parou em 33–38 %, reabriu e continuou sozinho 30 s depois |
| Processo morto à força | parou em 13,7 %, reabriu e continuou |
| Ritmo neste PC | 30 a 48 chunks por segundo |
| Terreno velho contra novo | iguais; 0,07–0,10 % dos blocos diferem (musgo, argila, trepadeira, capim) e duas gerações iguais já diferem 0,05 % |

Para o mapa todo a conta dá cerca de **6 milhões de chunks, 100 GB de disco e 38 horas** neste ritmo. `estado` mostra a previsão antes. O caminho sensato é preparar as ilhas mais visitadas e deixar o resto nascer com o jogo.

Com 4 GB o preparo chegava a parar para sempre esperando memória. Agora ele mede a memória depois da limpeza do Java e, no aperto, só reduz o ritmo.

## Servidor pago

- Retirar os 16 mods só de cliente: Controlling, AppleSkin, bettercombat-punchy-fix, chat_heads, cinematic-delight, emiffect, iris, nowheel, punchy, punchy-moves, sodium-extra, sodium, sounds, visualhealth, **ModpackUtils** e **mcqoy**. Os dois últimos derrubam a abertura do servidor.
- `server.properties`: `level-type=tpirateswg:smp`, `view-distance=10`, `simulation-distance=6`, `sync-chunk-writes=false`, `allow-flight=true`.
- Java 21 com `-Xms2g -Xmx4g -XX:+UseG1GC -XX:G1HeapRegionSize=8M -XX:G1ReservePercent=15 -XX:MaxGCPauseMillis=100 -XX:+ParallelRefProcEnabled -XX:+PerfDisableSharedMem`. Sem os ajustes houve três limpezas completas de 0,7 s em um minuto de preparo; com eles, uma em quase três minutos.
- O processo ocupa 4,6 a 5,2 GB com `-Xmx4g`. Plano de host de **6 GB** para cima.
