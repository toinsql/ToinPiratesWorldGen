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
