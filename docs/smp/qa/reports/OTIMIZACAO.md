# Otimização do FLOODBORN · 24/12/2026

Máquina das medições: Ryzen 5 5600G com vídeo integrado Vega, 16 GB, 1920×1080, distância de visão 10, simulação 12, sem shader, mundo local (cliente e servidor no mesmo PC). Base medida com 6 GB para o Java. Depois das mudanças, tudo com **3.500 MB**.

## Antes e depois, nas mesmas cenas

Base: JAR de 23/12, 6 GB para o Java, visão 10. Leve: conjunto novo do pacote para PC fraco, 3.500 MB, visão 8. Médio: a mesma visão 10 da base, com a cara de sempre, 3.500 MB.

| Cena | Quadros na base | Quadros no Leve | Quadros no Médio | 1 % piores: base → Leve | Tique do servidor: base → Leve |
|---|---|---|---|---|---|
| Menu | 6,6 | **59,6** (travado em 60 pelo jogo) | 59,6 | 0,5 → 45 | – |
| Mar, logo ao abrir o jogo | 18,2 | **50,2** | 38,3 | 0,2 → 17 | 22,6 → 25,2 ms |
| Mar, jogo aquecido | – | **88,8** | **88,1** | – → 31 | – → 17,3 ms |
| Reino Central | 51,4 | **119,2** | **108,7** | 17 → 47 | 35,5 → 10,1 ms |
| Ilha Real Dominada | 33,4 | **110,7** | **105,7** | 12 → 39 | 108,8 → 16,6 ms |
| Ilha do Japão | 38,5 | **110,1** | **98,1** | 11 → 49 | 51,9 → 15,1 ms |
| Árvore da Vida (câmera dentro do tronco, nas três) | 75,4 | **132,1** | **115,2** | 17 → 41 | 25,0 → 18,2 ms |
| Baratiê | 30,7 | **111,6** | **109,6** | 12 → 34 | 41,9 → 26,2 ms |
| Porto Celeste | 65,6 | **124,7** | **126,7** | 23 → 43 | 25,5 → 15,9 ms |
| Inferno | 111,3 | **233,6** | **190,6** | 39 → 78 | 27,1 → 12,0 ms |
| Tempestade à noite | 36,1 | **87,1** | **82,8** | 12 → 32 | 39,6 → 17,1 ms |

Num servidor dedicado, com 2.500 MB no jogo e os dois programas no mesmo PC, a rua da Dominada ficou em 97 a 101 quadros e o servidor em 25 ms por tique.

No Médio, os 1 % piores ficaram entre 31 e 59 quadros nas cenas aquecidas, e o tique do servidor entre 13,7 e 25,7 ms.

**Ao abrir o jogo**, os dois primeiros minutos rendem metade: o Java ainda está compilando o pacote. Isso não some, só encurta.

## Segunda rodada: PC fraco e 60 quadros estáveis (24/12, noite)

**Estado: em andamento, meta NÃO alcançada.** Branch `codex/otimizacao-60`. Não juntar nem publicar antes de fechar a lista "Falta" abaixo.

**Alvo imitado:** processo do jogo preso a 4 núcleos lógicos (2 físicos) do 5600G, `-XX:ActiveProcessorCount=4`, 3.500 MB, conjunto Leve, 1280×720, visão 8, shader desligado. O vídeo continua sendo a Vega daqui, então um PC com vídeo mais fraco não foi imitado.

### As quatro paradas do jogo do autor (19h16 a 20h06)

| Hora | Parada | Causa | Grau de certeza |
|---|---|---|---|
| 19:18:46 | 2,0 s | entrada no mundo: mods sincronizando e EMI recarregando juntos | visto no registro |
| 19:19:33 | 2,0 s | terreno novo e conquistas 40 s depois de entrar | provável |
| 19:41:54 | 3,2 s | volta da Divindade ao Overworld: gravação e recarga do mundo | visto no registro |
| 20:05:44 | 7,1 s | pausa: os pedaços do mapa saíram em 0,2 s e o servidor ficou parado logo depois, na hora de gravar o `level.dat` | provável; a espera do disco foi vista no teste (até 1,9 s), a de 7 s não foi repetida |

### O que se achou

- **O gargalo é o processador.** O vídeo gasta de 1 a 6 ms por quadro; o processador, de 12 a 37. Baixar a resolução para 70 % não rendeu nada mensurável no convés (`escala 3`).
- **PC de até 4 núcleos:** o Minecraft só põe a linha do desenho na frente quando o Java vê mais de 4 núcleos. Nos outros, o compilador e a limpeza do Java passam por cima dela. Na primeira rodada isto não aparecia porque o jogo via 12.
- **Entrada no mundo:** cerca de 8.500 classes dos mods só eram abertas depois de entrar.
- **Quadro com tique:** o tique do cliente cai inteiro em um quadro e é ele que forma o 1 % pior.

### O que entrou no código

| Peça | O que faz |
|---|---|
| `FbPace` | guarda dos 60: olha os últimos 90 quadros e sobe ou desce o nível de alívio sozinho (0 a 3), com espera para não oscilar |
| `FbSeaMesh` | sem folga, a malha do mar serve a mais de um quadro, deslocada pela câmera |
| `SailRestMixin`, `LaterDripMixin` | velas e efeitos de bloco saem do quadro que já tem tique |
| `DryHoldMixin`, `GlassRestMixin`, `HotspotReachMixin` | porão seco, vidros do casco e cardumes distantes deixam de custar todo quadro |
| `FbWarm` | abre as classes dos mods na tela de título (15 a 21 s em segundo plano) |
| `FbDisk` | `level.dat` e arquivo do jogador gravados sem parar o servidor, com a mesma confirmação do disco |
| `FbScale` | escala do mundo com interface nítida, só quando o vídeo passa de 13,5 ms; desligada com shader |
| `FbJetsClient` | coluna d'água: cada ponto calculado uma vez, não quatro |

Ordens de teste novas em `FbRemoteQa`: `folga 0|auto|1|2|3`, `escala 0..4|auto`, `prio 5|10`. Ferramentas em `tools/teste/pc_fraco/` (trocar o `S=` do topo).

### Medido

Uma abertura do jogo por coluna de rodada. "Desligado" e "ligado" são a guarda dos 60 na MESMA abertura e na mesma posição de câmera.

| Cena (rodada) | Desligado: quadros / 1 % piores | Ligado: quadros / 1 % piores | Ganho na média |
|---|---|---|---|
| Convés junto dos Pilares (b2) | 28,5 (duas medidas) / 9,7 e 17,0 | 33,1 / 9,8 | +16 % |
| Três navios junto dos Pilares (b2) | 19,4 / 11,3 | 25,1 / 12,0 | +29 % |
| Convés junto dos Pilares, versão final (e1, só ligado, duas medidas) | – | 21,2 e 30,7 / 3,7 e 9,1 | não comparável |
| Três navios, versão final (e1, só ligado, duas medidas) | – | 30,6 e 29,5 / 13,3 e 9,6 | não comparável |
| Praia com mar à vista (b3, quatro medidas de cada) | 65,9 / 14 a 26 | 78,1 / 14 a 21 | +18 % |
| Praia com mar à vista (c1, quatro medidas de cada) | 57,2 / 13 a 19 | 69,3 / 11 a 21 | +21 % |

| Entrada no mundo, primeiros 10 s | Quadros | 1 % piores | Pior quadro |
|---|---|---|---|
| Sem abrir as classes antes (b1) | 11,1 | 1,2 | 817 ms |
| Com as classes abertas no menu (b2) | 39,5 | 4,5 | 416 ms |
| Com as classes abertas no menu (b3) | 27,1 | 3,0 | 436 ms |
| Com as classes abertas no menu, sem mexer em prioridade (c1) | 28,6 | 1,9 | 551 ms |
| O mesmo, com os argumentos atuais do pacote (e1) | 16,0 | 2,0 | 510 ms |

- **Entrada:** melhor em todas as quatro aberturas (16 a 40 quadros contra 11; pior quadro 416 a 551 ms contra 817), mas a única comparação sem ajustes extras é e1 contra b1, de 11 para 16. b2 e b3 tinham a linha do desenho em prioridade máxima e c1 tinha limpezas menores do Java. Só há uma abertura de base.
- **O 1 % pior quase não se mexeu.** Em 7 s há 2 a 8 limpezas do Java, de 20 a 50 ms cada. Elas explicam parte dos piores quadros, mas não todos: com limpezas mais curtas (c1) o número não melhorou.
- **Desconto do aquecimento:** a média sobe sozinha de uma medida para a outra, porque o Java ainda está compilando, e o "ligado" veio sempre depois do "desligado". Comparando cada medida com a média das duas vizinhas, o ganho na praia cai de cerca de 20 % para **cerca de 12 %**. O convés já está descontado (desligado antes e depois). Os três navios não têm a medida de controle depois, então os 29 % são teto.
- **Cenas que não valem:** "chegada" e "japao" de todas as rodadas (a ordem de viagem falhou ou só havia mar à distância). Em b3 e c1 as medidas chamadas `navio` e `navios` foram feitas na praia do nascimento, não no convés; entram acima só como praia.

### Gravação adiada: conferida (s1, com controle s2)

- **Pausar:** o `level.dat` levou 1,9 s e o arquivo do jogador 0,7 s para o disco confirmar, com o servidor livre.
- **Pausar, sair, reabrir e sair de novo:** os quatro arquivos (`level.dat`, `level.dat_old` e os dois do jogador) abriram inteiros, com a posição, o modo e a hora certos.
- **Queda do jogo no meio da gravação (e1):** o arquivo antigo ficou inteiro e o novo se perdeu. Por isso o fechamento agora espera a gravação terminar. Esse conserto não foi testado com outra queda.
- **Jogador na praia ao reabrir:** é regra de `SmpArrival` para quem ainda não recebeu a jangada. Aconteceu igual no controle com a gravação antiga.
- **Ordem de teste `sai`:** fecha a janela com o servidor ligado e pode cortar a gravação do mundo. Usar `volta_ao_menu` antes.

### Testado e recusado nesta rodada

- **Pôr a linha do desenho em prioridade máxima:** o Minecraft não faz isso em PC de até 4 núcleos, e parecia um achado. Alternado na praia, uma vez piorou (87 → 78 quadros, tique do servidor 16 → 53 ms) e outra melhorou (79 → 95). E pôr o navio no mundo, que gera terreno, levou 64 e 71 s com a prioridade e 24 e 27 s sem ela. Ficou fora.
- **Limpezas menores do Java** (`-XX:G1NewSizePercent=8 -XX:MaxGCPauseMillis=12`, c1): a pausa média caiu de 31 a 35 ms para 20 ms, mas o 1 % pior não melhorou. Não entrou nos argumentos do pacote.
- **Compilador do Java em prioridade normal** (`-XX:CompilerThreadPriority=0`): só foi medido junto do item acima, sem ganho separado. Ficou fora.

### Falta

1. Achar quem cria tanto lixo de memória no convés (as limpezas vêm várias vezes em 7 s) e o que forma o resto dos piores quadros.
2. Medir com navio grande, tempestade, chegada em ilha nova e batalha, e repetir em 1920×1080.
3. Repetir a parada de 7 s com o disco realmente ocupado, com e sem `-Dtpirateswg.gravaNaHora=true`.
4. Conferir em foto: borda do mar ao girar a câmera com a malha repetida, porão com água entrando (`DryHoldMixin`), vidro quebrado no casco.
5. `FbScale` nunca entrou sozinho aqui, porque o vídeo tem folga: falta testar em vídeo fraco de verdade.

## Terceira rodada: PC de 8 GB sem placa de vídeo (25/12, nuvem)

**Estado: pronto no ramo `claude/elegant-cannon-4qsfz2` dos dois repositórios, NÃO publicado.** Junta `codex/otimizacao-60`, `boss-zenith` e `telas-finais`.

**Máquina das medições:** nuvem com 4 núcleos a 2,8 GHz, sem placa de vídeo. O vídeo é feito pelo processador (llvmpipe), 640×360, com 2 linhas. **Os quadros daqui não são os de um notebook**; servem só para comparar uma versão com a outra. Os 60 quadros em notebook de 8 GB **não foram provados**.

### Como medir sem se enganar

- A nuvem oscila: a mesma versão, no mesmo lugar, deu de 23 a 90 quadros na primeira medida de duas rodadas seguidas. Uma rodada só não prova nada. Valem as rodadas alternadas (publicada, nova, publicada, nova), com a máquina sem mais nada.
- `GALLIUM_NOOP=1` desliga o desenho e mostra só o custo do processador por quadro. O jogo sempre cai ao fechar nesse modo, também na versão publicada: o driver falso não guarda o que o Flywheel escreve. Não usar para prova de estabilidade.
- A primeira amostra de memória de cada linha no gravador do Java carrega tudo desde a abertura. Sem tirá-la, um mod qualquer parece criar metade do lixo.
- Esperar o terreno terminar de montar (55 s depois de entrar) antes da primeira medida.

### Antes e depois

Publicada: JAR `caeab7d4` do pacote de 24/12, conjunto Leve (o mais fraco que existia), 3.500 MB. Batata: 3.000 MB, ainda com reserva de 10 %. Média de duas rodadas alternadas de cada, duas medidas de 8 s por cena, terreno já montado, mundo com a Nau e três barcos.

**Vídeo e processador juntos** (o que mais parece um PC sem placa de vídeo):

| Cena | Publicada, Leve: quadros / 1 % piores | Leve novo | Batata novo | Batata sobre a publicada |
|---|---|---|---|---|
| Praia | 11,2 / 8,5 | 11,2 / 7,2 | **19,8 / 12,3** | +77 % |
| Convés | 10,4 / 6,6 | 12,9 / 9,5 | **21,2 / 13,7** | +104 % |
| Mar aberto | 8,4 / 3,9 | 10,0 / 5,1 | **12,8 / 6,8** | +52 % |
| Volta à praia, jogo quente | 11,5 / 8,4 | 12,4 / 8,1 | **22,8 / 16,2** | +98 % |

**Só o processador** (`GALLIUM_NOOP=1`):

| Cena | Publicada, Leve | Leve novo | Batata novo |
|---|---|---|---|
| Praia | 110 / 27 | 119 / 41 | 118 / 42 |
| Convés | 126 / 36 | 133 / 47 | 137 / 31 |
| Mar aberto | 248 / 33 | 221 / 34 | 269 / 43 |
| Volta à praia | 164 / 41 | 158 / 49 | 188 / 57 |

- **No processador, o Leve novo empata com o publicado.** Tirando o vídeo da conta, só o Batata ganha, de 7 a 15 %.
- **Processo inteiro, no pico:** 7,0 a 7,2 GB na publicada; 6,8 GB no Leve novo; 6,3 a 6,4 GB no Batata. Aqui o vídeo mora dentro do processo, então num PC de verdade a divisão é outra.
- **Os dois primeiros minutos** continuam rendendo perto da metade, em todas as versões: o Java ainda compila e o terreno ainda monta.

**Viagem longa com 3.000 MB:** 84 saltos por terreno novo em 11 minutos, com vídeo. Sem falta de memória, sem limpeza completa, memória viva entre 2,15 e 2,4 GB do começo ao fim, saída limpa. Com reserva de 15 % não houve falha de cópia; com 10 % houve duas (107 e 151 ms) e as outras pausas ficaram iguais, então ficaram os 15 %.


### O que entrou

| Peça | O que faz | Medido |
|---|---|---|
| Conjunto **Batata** e tela Gráficos por seções | abaixo do Leve: visão 6, mar, nuvens, cordas, velas, borrifo e vidros do navio com nível próprio; "Escolher tudo pelo meu PC" | tabela acima |
| Calmaria 1.0.0 (projeto do autor, ramo `duet` do Sable Seas) | navio parado dorme na física | 10 navios parados: 34,3 → 17,1 ms por tique (medido no projeto dele); a trava `PhysicsStepMixin` continua ativa: 17 a 18 mil passos guardados por rodada |
| `FbConverted` | 6.476 construções antigas chegam convertidas em `floodborn/estruturas.bin` (5,6 MB); a chave é o conteúdo, então arquivo mudado converte como antes | conversor 162 → 10 MB; some a parada de cerca de 6 s do servidor. 3.037 comparadas com o conversor do jogo: 0 diferentes |
| `FbPixels` | figuras já enviadas ao vídeo ficam comprimidas na memória; voltam se alguém pedir | 338 → 40 MB fora do Java |
| `FbShare` | faces de modelo iguais viram uma só depois da carga | 2.628.854 → 1.462.373 faces, 1,6 s em segundo plano |
| `FbTrim`: JARs internos no disco | arquivo de trabalho `floodborn/jars-*.tmp`, apagado ao fechar ou na abertura seguinte | 92 MB (89 no servidor) |
| `FbTrim.mixins` | receita de mixin já aplicada em todos os alvos fica só com o cabeçalho | 3.967 soltas (2.164 no servidor) |
| `HandDepthMixin`, `OutlineRestMixin` | duas passadas de tela cheia do Veil e do contorno só rodam quando alguém as usa | cerca de 8 a 10 % dos quadros aqui |
| `FbClouds` | faces iguais vizinhas viram uma; lado de costas para a câmera não é desenhado | 23,9 mil → 11,1 mil faces (Simples) |
| `EmiQuietMixin` | recarga do EMI em prioridade baixa | sem ganho medido no Linux, que ignora a prioridade |
| Memória do PC de 8 GB: 3.500 → 3.000 MB, `SoftRefLRUPolicyMSPerMB=50` | só cabe porque a memória presa caiu | processo cerca de 600 MB menor, pausas parecidas |

Memória viva do Java no convés: cerca de 2.450 → 1.970 a 2.350 MB.

### Testado e recusado

- **`-XX:+UseStringDeduplication`:** limpezas mais caras (34 → 55 s de processador) sem memória que compensasse.
- **Reserva do Java em 10 % com 3.000 MB:** falhas de cópia na viagem longa.
- **Juntar itens repetidos das receitas:** 10 MB; o ModernFix já cuida do resto.
- **`mixin.perf.clear_mixin_classinfo` do ModernFix:** relê todas as classes para auditar antes de soltar. `FbTrim.mixins` solta só o que já terminou.
- **Um culpado pelo lixo de memória:** não existe. São cerca de 230 MB por segundo espalhados por dezenas de mods; o maior, as buscas do Relics em cada bloco de água, fica perto de 10 %.

### Servidor

`FLOODBORN/servidor/montar_servidor.py` monta a pasta a partir do manifesto (210 mods; saem os que só servem na tela). Prova com 3.072 MB e o mundo dos navios: abriu, 20 tiques por segundo, 8,2 ms no meio, 3,3 GB de processo, jangada dormindo, terreno novo gerado, gravou e fechou limpo.

### Conferido

- Nuvens de baixo, de lado, por dentro e por cima, publicada e nova lado a lado: iguais. Texturas inteiras depois da compressão, na praia, no convés e no mar.
- Com `mixin.perf.dynamic_resources=true` do ModernFix (a opção da instância do autor): abre, joga e fecha sem queda.
- Erros do registro iguais aos da versão publicada.
- `FbPace`: sair do mundo com trabalho guardado dava erro (`gameMode` nulo). Corrigido.
- Atualizador: 14 de 14 regras de memória e argumentos, entre elas não mexer em quem escreveu ou apagou os próprios.

### Servidor dedicado com um jogador entrando (26/12)

Servidor de 3.072 MB montado do canal de teste, vazio por mais de um minuto, jogador novo entrando com senha. Três entradas de cada versão, alternadas, e mais quatro só da nova. Atraso acumulado do servidor logo depois da senha:

| Versão | Atraso |
|---|---|
| Publicada | 13,1 s, 14,4 s, 10,7 s |
| Nova | no máximo 2,2 s, em sete entradas |

- **Causa na publicada:** a linha principal espera em `ServerChunkCache.getChunk` um pedaço de terreno que depende da conversão de construções antigas. `estruturas.bin` tira essa conta.
- **Servidor recém-ligado:** com o jogador entrando 8 s depois de abrir, a nova também atrasou, 5,8 s e 3,8 s somados em vários tiques lentos. A publicada não foi medida assim.
- **Sem explicação:** na primeira de todas as entradas na versão nova, um tique de 12,5 s dentro da física do Sable, fora do passo nativo. Não voltou em onze entradas seguintes, e não havia retrato da pilha na hora.
- Depois de entrar: 20 tiques por segundo, 16 ms de média, com o jogo e o servidor na mesma máquina de quatro núcleos.
- **Windows:** `teste/prova_windows.py` do FLOODBORN roda no GitHub e passa inteiro: pacote publicado do zero, versão nova, segunda abertura e volta, numa pasta com espaço e acento.

### Falta

1. **Notebook de 8 GB de verdade.** `FLOODBORN/teste.py` prepara o canal de teste: quem puser o endereço em `floodborn/manifesto_url.txt` recebe a versão nova, e mais ninguém.
2. Primeiros dois minutos e as limpezas do Java de 20 a 50 ms, que formam boa parte do 1 % pior.
3. Vários jogadores juntos com o Calmaria.

## Quarta rodada: mínimo de 30 quadros (01/01/2027, nuvem)

Pacote inteiro, mundo novo, 3.000 MB, 1920x991, jogo antigo e novo ao mesmo tempo, cada um preso a 2 núcleos. **Os comandos de vídeo são descartados**, então os números são só do processador e só servem para comparar antes com depois. Cada linha é uma rodada única.

| Cena | Antes | Depois |
|---|---|---|
| Batata, praia, 2º trecho de 15 s após entrar | 22,8 | 36,3 |
| Batata, praia, 3º trecho | 48,8 | 76,7 |
| Batata, praia, 4º trecho | 75,6 | 113,9 |
| Médio, praia, 2º trecho | 4,6 | 4,9 |
| Médio, praia, 3º trecho | 12,6 | 30,5 |
| Médio, praia, 4º trecho | 10,1 | 49,4 |
| Médio, limite em 60 | 26,8 | 48,3 |

- O primeiro minuto depois de entrar quase não muda (2 a 5 quadros com 2 núcleos): é o Java compilando o pacote.
- Pausa de limpeza de memória: a mais longa, no Remark, foi de 185 a 265 ms para 7 a 21 ms. Varredura em segundo plano de 31% para 16% do tempo.
- Argumentos recusados: início da varredura em 72% sem teto para a parte nova deu uma limpeza completa de 2 s; sem `MetaspaceSize`, sete limpezas completas na abertura. Os finais não deram nenhuma nas duas rodadas.
- Com desenho feito pelo processador, no Médio: as imagens de antes e de cada redução foram comparadas em foto e a praia ficou igual, com menos nuvem no degrau mais alto.
- **Sem prova:** quadros por segundo no PC do pedido. Não há placa Intel na bancada.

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
| Sable perguntando a forma de cada peça na posição (0,0,0) do mundo; a verga do navio olha os vizinhos e obrigava a gerar o centro do Reino na hora | `LoneShapeMixin`: pergunta a um mundo vazio | parada de 8 s ao construir navio longe do Reino | some da lista |
| Mundo e jogador gravados em pedaços de 8 KB, cada um esperando o disco | `OneWriteMixin`: um pedaço só, com a mesma confirmação do disco | parada de 2,2 s ao salvar | some da lista |
| Mar recortado em volta do casco: cada pedaço de água olhava todas as caixas do navio, em cada camada de espuma | `HullBoxesMixin` + `FbHullBoxes`: caixas separadas por quadrados de 2 blocos; `HullPlaneMixin`: dispensa seis raízes por corte. Recorte comparado em 200 mil pedaços: zero diferenças | 35 quadros no convés | 40 a 45 |
| Flywheel (rodas e eixos do Create) no modo `indirect`, pesado para o vídeo integrado assim que há peça mecânica no navio | `LightFlywheelMixin`: no automático, vídeo integrado usa `flywheel:instancing`; placa própria e escolha manual ficam como estão. Fotos comparadas: mesma imagem | 19 a 21 ms de vídeo por quadro | 5,7 ms |
| Primeira conta da rota até o balcão da ilha, feita no tique do jogador | `SmpMarket.warm`: nasce em segundo plano | parada de 2,6 s | some da lista |
| Osso de animação procurado por nome no modelo inteiro, todo quadro | `ModelPartNameMixin`: a primeira busca vale para sempre | 2,5 % do quadro no mar | 0 |

## Navio e Divindade

Convés da Nau (1.074 blocos), mar aberto, conjunto Médio, 3.500 MB, jogo aquecido.

| | Antes | Depois |
|---|---|---|
| Quadros por segundo | 35,9 | **52 a 54** |
| 1 % piores | 23 | 26 a 29 |
| Processador por quadro | 21,3 ms | 14,3 a 14,8 ms |
| Vídeo por quadro | 20,9 ms | 5,7 ms |

**A meta de 60 não foi alcançada no convés de navio grande.** O que sobra é cálculo do próprio Sable Seas: mar em volta do casco (6 ms), pano das velas simulado 60 vezes por segundo (2 ms) e o tique do cliente (4 ms), em pedaços de menos de 5 % cada. Baixar mais exige ondas ou velas mais pobres, e o autor pediu para não deixar feio. O conjunto Leve quase não muda essa cena, porque o peso está perto do barco.

Com o jogo ainda frio (dois minutos depois de entrar), a mesma Nau dá 37 a 43 quadros, e três navios juntos, 26 a 28.

Divindade, Médio, 3.500 MB, uma medida por palco. As duas rodadas novas têm a câmera e as fotos dos quatro palcos conferidas:

| Palco | Antes do casco e do Flywheel | Depois (duas rodadas) |
|---|---|---|
| Luta | 50,7 | 60,7 e 58,7 |
| Dilúvio | 61,3 | 58,0 e 79,5 |
| Fim do mundo | 83,6 | 86,2 e 86,1 |
| Espaço | 97,0 | 104,4 e 105,2 |

## Trava do servidor achada no caminho

Um navio batendo podia **travar o servidor para sempre**, para todo mundo. O aviso de batida do Sable Seas pergunta que bloco há do outro lado; quando não há bloco, a física manda a posição (0, 0, 0), no centro do Reino. Com esse pedaço fora da memória, o jogo parava para carregá-lo no meio da conta da física, o carregamento mudava um bloco e a física ficava esperando por ela mesma. Aconteceu numa rodada de teste: um tique de mais de quatro minutos, sem volta.

`PhysicsStepMixin` e `StepChunkMixin`: durante a conta da física, pedaço ausente responde na hora, sem carregar. `HullImpactMixin`: a resposta para a batida é pedra, que é o bloco que existe em (0, 0, 0), então o dano no casco fica igual. Depois disso o mesmo roteiro rodou duas vezes até o fim, e numa delas o registro mostra o mesmo pedido pelo pedaço 0, 0 sendo atendido sem travar.

## Shader leve (Mellow)

Médio, 3.500 MB, jogo frio: menu 59,7; mar aberto 37,4; Baratiê 56,1. Fotos conferidas: água, luz e nuvens corretas. **Com shader a meta não é alcançada em vídeo integrado**; o pacote vem com ele desligado.

## Passada nos sistemas

Uma rodada em sobrevivência, com fotos: menu, livro, festa da ilha, missão aceita, cumprida e paga, prisão com guarda e carcereiro, soltura, portos do Reino e da doca, moradores, tela de Opções com o botão Desempenho, três navios e os quatro palcos da Divindade. Tudo funcionou. Ali apareceu uma parada de 2,6 s ao pisar pela primeira vez numa ilha com rotas: era a conta do caminho até o balcão da feira, feita só para acender o brilho dele. Agora ela nasce em segundo plano (`SmpMarket.warm`) e a parada não voltou.

Controle com os argumentos padrão do Java no lugar dos escolhidos (`f5`): o mar dá 30 quadros logo na entrada e 52 depois, e a Dominada 98 a 103.

## Memória em viagem longa

Navegação de uns 20 minutos entre Dominada, Japão, Baratiê e mar aberto, sempre por trechos novos. Com 3.000 MB o jogo **estourava** no mesmo ponto, duas vezes seguidas: a memória saltava centenas de MB em cinco segundos e tudo parava. O retrato da memória mostrou três causas, todas corrigidas no mod:

| Causa | Antes | Depois |
|---|---|---|
| Castelos do When Dungeons Arise com 1,2 e 1,35 milhão de blocos num arquivo só, lidos e convertidos inteiros quando o jogador chega perto (`FbTemplates`) | mais de 500 MB para abrir um | menos de 300 MB contando o próprio Java; lista pronta com uns 24 MB |
| Conversor de estruturas antigas, que guardava as contas para sempre (`FbOldPieces`, só com até 4,5 GB para o Java) | uns 200 MB presos | uns 45 MB depois de um a dois minutos parado |
| Contas de relevo guardadas em pedaços de mapa já escavados (`CarvedChunkMixin`) | presas até o pedaço ficar pronto | soltas ao fim das cavernas |

Prova de que nada mudou: as **8.244 estruturas** de todos os mods foram lidas pelos dois caminhos e comparadas bloco a bloco. Zero diferenças, e a leitura caiu de 37,7 para 24,7 s. Isso também alivia o servidor pago.

Depois, com os mesmos **3.000 MB** (500 a menos que o pacote dá ao PC de 8 GB), 18 minutos de mundo sem estouro, sem queda e sem parada fora da entrada no mundo e das ordens do próprio teste:

| Volta | Dominada | Japão | Baratiê | Memória viva | Processo |
|---|---|---|---|---|---|
| 1 | 67,8 | 90,8 | 94,5 | 2002 MB | 5855 MB |
| 2 | 97,5 | 110,2 | 115,4 | 2013 MB | 5829 MB |
| 3 | 111,0 | 119,5 | 110,1 | 2124 MB | 5797 MB |
| 4 | 103,7 | 116,2 | 102,1 | 2289 MB | 5786 MB |
| 5 | 127,9 | 110,7 | 114,6 | 2379 MB | 5833 MB |

Pior quadro das 15 medidas: 68 ms. A memória viva oscila com os castelos gigantes por perto e volta a cair; não é vazamento.

## Mapa pronto: `/pirates preparar`

`/pirates preparar tudo | ilha <id> | mar <nome> | parar | estado`, só para operador. Provado em servidor dedicado de 4 GB com duas ilhas. **O mapa inteiro nunca foi rodado**, por ordem do autor.

| Prova | Resultado |
|---|---|
| Baratiê (6.509 chunks) | pronto em 168 s; com o JAR final, 153 s e nenhuma linha de atraso |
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

## Testado e recusado

| O quê | Por quê |
|---|---|
| ImmediatelyFast 1.6.15 | mesmos quadros e +320 MB |
| Noisium 2.3.0 | mesmo ritmo de geração (31 a 48 chunks por segundo) |
| Descanso de bichos escondidos no cliente | 3,85 → 3,73 ms por quadro, dentro do ruído |
| Ondas no nível LOW | 57 contra 46 quadros no mar, mas achata as ondas perto do barco |
| ScalableLux 0.3.0-alpha | não instalado: luz é 5 % da geração e a versão é alfa |
| ZGC geracional | com 3.500 MB não acompanha: 2,5 quadros no mar, memória cheia o tempo todo |
| Krypton FNP, Clumps, Particle Core | não instalados: rede, orbes e partículas não aparecem entre os custos medidos |

Nenhum mod novo entra no pacote.

## O que ficou sem provar

- **PC de 8 GB de verdade.** Só foi imitado o limite de memória do Java. Com 3.000 a 3.500 MB para o Java, o processo inteiro ocupa 5,8 a 6,5 GB: num PC de 8 GB cabe, mas com navegador aberto ele vai usar o disco como memória.
- **Convés de navio grande a 60 quadros** e **shader em vídeo integrado**: medidos, abaixo da meta.
- **Mapa inteiro** com `/pirates preparar`: nunca rodado, por ordem do autor.
- **Vários jogadores ao mesmo tempo** no servidor: só houve um.
- **Placa de vídeo própria** e conjunto Bonito: sem máquina para medir.

## Instalar na instância

Pasta da instância do autor: a do Prism chamada `pirata aiai novo`. Fechar o Prism antes de mexer no `instance.cfg`, porque ele regrava o arquivo ao sair.

| Onde | O quê | Valor |
|---|---|---|
| `minecraft/mods/tpirateswg-2.0.0.jar` | trocar pelo novo | `build/libs/tpirateswg-2.0.0.jar` da branch `codex/principal-ceu-inferno` |
| `minecraft/floodborn/atualizador.jar` | trocar pelo novo | `FLOODBORN/atualizador.jar` |
| `minecraft/config/spark/config.json` | criar ou editar | `"backgroundProfiler": false` |
| `instance.cfg`, chave `OverrideMemory` | conferir | `true` |
| `instance.cfg`, chave `MaxMemAlloc` | trocar | `6000` neste PC de 16 GB (4500 em 12 GB, 3500 em 8 GB) |
| `instance.cfg`, chave `OverrideJavaArgs` | trocar | `true` |
| `instance.cfg`, chave `JvmArgs` | trocar | `"-XX:+UnlockExperimentalVMOptions -XX:+UseG1GC -XX:ReservedCodeCacheSize=512m -XX:G1HeapRegionSize=4M -XX:G1NewSizePercent=20 -XX:G1ReservePercent=15 -XX:MaxGCPauseMillis=40 -XX:G1MixedGCCountTarget=4 -XX:InitiatingHeapOccupancyPercent=20 -XX:+ParallelRefProcEnabled -XX:+PerfDisableSharedMem"` |

- **Mods novos:** nenhum. **Mods retirados:** nenhum.
- As opções de vídeo do autor ficam como estão. Quem quiser outro conjunto usa o botão "Desempenho" na tela de Opções.
- Nos arquivos do pacote (`F:/Minecraft/PiratesWorldGen/FLOODBORN`) isso já está aplicado, junto de `arquivos/options.txt` com `mipmapLevels:2`. **Não foi publicado.**

## Quinta rodada: Batata mínimo (02/01/2027, nuvem)

Pedido: o i5-1334U com UHD e 8 GB seguiu entre 12 e 23 quadros no Batata em 1280×649; nuvens do Batata como as do jogo, no lugar e na cor do clima.

- `FbFlatClouds`: uma folha de 128×128 quadrados de 12 blocos, malha feita em thread própria a cada 400 tiques ou 3 quadrados andados, um desenho. Clima amostrado a cada 4 quadrados.
- `FbHud` + `HudSheetMixin` + `HudBlendMixin`: painel numa folha transparente refeita a cada 110 ms. Não usar `RenderTarget.blitToScreen` para colar: o Sodium o troca por uma cópia sem mistura e o mundo sai preto.
- `PunchyArmsMixin`: com a opção BRACOS em 0, o Punchy responde como desligado. A configuração gravada dele não muda.
- `HotspotFishMixin`, `HotspotRingMixin`: ponto de pesca mínimo.
- `FbReport`: grava `floodborn/desempenho.txt` quando fica abaixo de 30 quadros.
- `FbProfile` edição 4 entrega isso a quem já estava no Batata.

Praia à noite, `GL` sem desenhar, 1,5 núcleo, uma rodada: desenho 4,94 → 2,85 ms por quadro; servidor 18,5 → 19,0 ms. Sobra no quadro: mar 12%, frutas 6%, braço 8%, tique do cliente 39%.

**NÃO medido:** vídeo Intel real, batalha e navio grande com esta versão. O freio com 75% de ocupação em todos os núcleos não serve: o jogo não aquece (0,6 quadro).

## Sexta rodada: abertura e troca de qualidade (02/01/2027, nuvem)

- `FbProfile`: todas as qualidades usam `mipmapLevels` 4, então trocar não recarrega o jogo. O Sable Seas 0.16.1 relê só as figuras dele. Mudou o tipo de folha: `allChanged()`.
- `FbWarm.early` + `HeadStartMixin` + `tpirateswg_abertura.txt`: adianta as classes na ordem em que a abertura pede. Um núcleo até 7, dois a partir de 8, nenhum abaixo de 4. Só trabalha com a `floodborn-largada`, que deixa passar só classe sem remendo nem coremod e com a mãe já aberta: assim a linha nunca espera segurando uma classe. A primeira versão esperava a trava do Mixin e parou o jogo numa abertura. Lista refeita com `tools/teste/pc_fraco/abertura.py`. Desliga com `-Dtpirateswg.semAquecer=true`.
- `FbBake` + `ManyHandsMixin`: modelos montados em vários núcleos.
- `LaterFacesMixin` e `PlainAttributeMixin`: FerriteCore e ModernFix não repetem na abertura o que `FbShare` faz depois.
- `FbHud`: nível Suave do painel (Leve e Médio), só quando o quadro passa de 9 ms. Mira e efeitos de tela ficam fora da folha.
- `FbCanopy` + `CanopyMixin`: pula a face entre duas folhas cercadas. Poupa perto de 8% das faces internas. `-Dtpirateswg.copaInteira=true` desliga.
- **Medido e deixado de fora:** desligar a conferência de classes do Java (2 s, risco), memória inicial maior (2 a 4 s, ruído), menos nuvens, vela, cordas ou distância no Médio (não mudam o bastante ou mudam a aparência).
- **Médio x Leve:** num computador sem placa de vídeo, quase toda a diferença é o terreno entre 6 e 8 mapas de distância. Não dá para tirar isso sem encurtar a vista.

Abertura: 88 e 94 s → 70 a 76 s (nove aberturas). Troca: mais de 27 s → 0,03 a 0,13 s. Médio no navio, processador por quadro, sem desenhar: 12,4 a 12,8 → 10,0 a 11,7 ms. Modelos: 547.374 conferidos, nenhum diferente.

**NÃO medido:** vídeo Intel real.
