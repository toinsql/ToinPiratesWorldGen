# Plano da otimização suprema · FLOODBORN · 24/12/2026

Pedido literal em [PEDIDO_RODADA_FINAL.md](PEDIDO_RODADA_FINAL.md), bloco "otimização suprema". Este plano é executado em **outro chat**, sozinho, depois da rodada de conteúdo.

## 1. Meta e como se mede

| O quê | Meta | Onde se mede |
|---|---|---|
| Quadros, 1920×1080, sem shader | 100 por segundo, ou 60 sem engasgo (1% piores acima de 45) | Este computador |
| Memória do Java | cabe em 4 GB; aceitável em 3,5 GB | teste com `-Xmx4g` e com `-Xmx3500m` |
| Servidor | média abaixo de 20 ms por tique com gente em ilha pronta; sem parada acima de 1 s | `spark` e `perfil` |
| Entrar no mundo | sem congelar depois do primeiro quadro | tempo no log |

**O computador do autor já é o caso difícil:** Ryzen 5 5600G com vídeo integrado (Radeon Vega, 512 MB reservados) e 16 GB. Número medido aqui vale para quem tem vídeo integrado. O que falta simular é a memória, por isso os testes com `-Xmx` menor.

**Regra:** toda mudança tem número antes e depois, na mesma cena, na mesma resolução, com o mesmo JAR de base. Sem ganho medido, a mudança sai. Mudou o visual, foto lado a lado antes de aceitar.

### Cenas fixas (roteiro único, sempre na mesma ordem)

1. Alto-mar de dia, olhando o horizonte com três ilhas ao longe.
2. Reino Central, na praça, com moradores.
3. Ilha Real Dominada (90 moradores, a que travava).
4. Japão, rua principal.
5. Árvore da Vida, base olhando para cima.
6. Baratiê, salão cheio.
7. Porto Celeste, no céu, com nuvens abaixo.
8. Inferno, primeiro anel, sobre o rio de lava.
9. Tempestade no mar, à noite.
10. Divindade, fase do Dilúvio e fase do espaço.
11. Navio grande navegando (sub-nível do Sable).
12. Menu inicial.

Cada cena: 20 s parada para carregar, 10 s de medição. Guardar em `docs/smp/qa/reports/OTIMIZACAO.md`.

## 2. O que já se sabe

- Pacote com 223 mods. Já tem Sodium, Lithium, FerriteCore, ModernFix, EntityCulling, BadOptimizations, FTB Quests Optimizer e spark. Não tem ImmediatelyFast, C2ME, Noisium, ScalableLux, Krypton nem Chunky.
- A instância do FLOODBORN pede `MaxMemAlloc=8192`. **Num PC de 8 GB isso não abre ou troca memória com o disco o tempo todo.** É o primeiro conserto.
- Menu: 24 a 49 quadros por segundo nesta máquina quando havia um mundo aberto por trás; hoje usa fotos animadas por shader e navio de blocos em 3D.
- Servidor: Real Dominada foi de 346 para 14,8 ms por tique (folhas caindo, seletores com NBT, aglomeração). Luta final 17 a 21 ms.
- Primeira visita a uma ilha: pior atraso de 11,5 s (Reino), as outras 2 a 5 s. O preparo antecipado (`SmpForesight`, `SmpGround`) já existe.
- **Medido em 24/12, 5h (roteiro tC, distância 12):** chegar por teleporte aos Pequeninos parou o servidor por 26,9 s, ao Japão por 22,8 s e à Real Dominada por 14,2 s. Prioridade 1 do servidor: um servidor pago derruba o jogo por muito menos. Suspeitos: planos de vilas e vilarejos (`SmpLife.settle`, `hamlets`), clareiras (`SmpClearings`, `SmpRouteHeights`) e leitura de altura feita na linha principal.
- **Já resolvido em 24/12 de manhã, com o vigia de paradas** (ordem do teste remoto; escreve `parada de N s` com a pilha do servidor): teleporte para terreno novo parava tudo por até 26 s (`ArrivalChunkMixin`, `ArrivalMoveMixin`, `ArrivalWaitMixin`); vitrine de navios 13 s (`FbPort.ready`); Tide 2 s (`TideScanMixin`); chegada do jogador novo 6 s (`SmpArrival.LATE`); volta da Divindade 5 s. Chegar ao Japão caiu de 22,8 para 4 s.
- **Progressive Stages** pedia o bioma da pessoa em chunk ainda não nascido, a cada animal acompanhado: 15,2 s ao chegar no Japão. `StageBiomeMixin` pergunta ao gerador quando o chunk falta. Medir de novo.
- `FbPort.visit → stamp` ainda para 3,2 s na primeira entrada (coloca blocos em chunk vizinho não pronto): esperar o chunk, como em `FbPort.ready`.
- **Ainda visto pelo vigia:** `SmpLife.settle` na linha principal (4 s, com `NoiseBasedChunkGenerator.getBaseHeight`); `WildexProgressService` 2 s na primeira entrada; `SmpAtlas$Chart.town` pelo `SmpSkyline.send` 1,4 s; abrir navio de 1.074 blocos; entrada no mundo com `TeamStageSync`/`FTBTeamsIntegration.onServerTick` lendo bioma de chunk ainda não pronto (3,8 s). **Regra geral:** qualquer mod que leia bloco, fluido ou bioma perto da pessoa em chunk não pronto para o servidor inteiro. Vale procurar o padrão nos 223 mods com o vigia, viajando entre ilhas nunca visitadas, e só então decidir entre conserto por mod e um conserto geral.
- O jogo de teste ocupa 8,7 GB de memória real com `-Xmx6g`, distância 8 a 12.
- O jogo do autor usa partículas no mínimo e gráficos rápidos. Nossos efeitos que informam ignoram o mínimo (`FbShow`), então o corte por distância e quantidade tem que ser nosso.
- Causas de parada do servidor já achadas uma vez e que podem existir em outros pontos: leitura de bloco em chunk não gerado (`hasChunk` mente), geração pedindo chunk pronto, planejador medindo milhares de colunas.
- Nossos desenhos que rodam em todo quadro: nuvens próprias (`nuvem.fsh`), céu e horizonte (`celeste`, `horizonte`), terra distante (`SmpLod*`), silhuetas (`SmpSkyline`), fumaça do vulcão, `FbInk` (pegadas, sinais, sangue), HUD, minimapa, trilhas de som.
- Nossos laços de servidor: moradores (`SmpNpcs`, `SmpHomes`, `SmpLife`), guardas, clima (`SmpClimate`), eventos, recados, navios (`FbShips`, `FbTrust`, `FbJets`), encontros, estoque dos baús.

## 3. Ordem do trabalho

### A. Medir a base (sem mexer em nada)
1. Ampliar a ordem `perfil` do teste remoto para dar média, 1% piores, tempo de vídeo e de processador por nosso trecho (nuvem, terra distante, céu, HUD, tinta).
2. Rodar as 12 cenas em 1920×1080 com o JAR atual. Guardar.
3. `spark profiler` no cliente e no servidor em quatro cenas: mar, Reino, Real Dominada e Inferno. Listar os 20 maiores custos, com o mod dono de cada um.
4. Mapa de memória com `-Xmx4g`: o que ocupa mais (texturas, modelos, sons, dados de mundo, nossas tabelas).

### B. Memória, para o PC de 8 GB
1. O atualizador escolhe a memória pelo PC: 8 GB → 3.500 MB; 12 GB → 4.500; 16 GB ou mais → 6.000. Nunca mais que metade do total. Não mexer se a pessoa já mudou à mão.
2. Coletor de lixo: comparar G1 ajustado com ZGC geracional do Java 21 na mesma cena. Ficar com o de menos engasgo em 3,5 GB.
3. ModernFix: ligar os recursos dinâmicos se nenhum mod quebrar (medir memória e conferir modelos).
4. Nossos dados: `vida.json`, relevo, biblioteca de estruturas e imagens de tela só carregam no lado que usa; texturas grandes de tela saem da memória ao fechar a tela.
5. Texturas de mobs e itens de mods acima do razoável: medir quanto o conjunto ocupa no vídeo; só reduzir em pacote de recursos nosso se o ganho for real e a foto continuar igual.

### C. Quadros por segundo
1. **Mods de desempenho que faltam**, um de cada vez, com teste de quebra: ImmediatelyFast (telas, textos, entidades), ScalableLux ou equivalente (luz), Krypton FNP (rede). C2ME e Noisium só no servidor e só se a geração própria não quebrar. Licença e autoria nos créditos.
2. **Nosso céu, nuvem e terra distante** (prováveis maiores custos de vídeo):
   - nuvem em meia resolução com ampliação suave, passos conforme a distância, saída cedo quando o céu está limpo, desligada debaixo d'água, em cegueira e em lugar fechado;
   - terra distante: menos triângulos com a distância, reconstruir só quando a pessoa anda mais de um chunk, um único envio por nível, nada atrás da câmera;
   - silhuetas e céu desenhados uma vez a cada N quadros quando nada mudou.
3. **HUD:** textos e medidas calculados quando o valor muda, não a cada quadro; minimapa redesenhado a cada poucos tiques.
4. **Entidades:** moradores longe deixam de animar todo quadro; distância de desenho menor para enfeites, vaga-lumes e bichos pequenos; EntityCulling configurado para as nossas.
5. **Partículas:** limite por efeito nosso, com corte por distância; folhas caindo já corrigidas, conferir as de outros mods.
6. **Menu:** alvo 60 quadros no vídeo integrado; cair para 30 quadros internos no fundo quando a pessoa não mexe.
7. **Opções de fábrica do pacote** em três perfis, escolhidos na primeira abertura pelo vídeo e pela memória: *Leve* (8 GB, vídeo integrado), *Médio* e *Bonito* (com shader). Distância de visão 8, simulação 5, mistura de bioma baixa, sombras de entidade e mipmap conforme o perfil. A pessoa troca no menu.
8. Itens e telas de mods que desenham sempre (por exemplo, animação de primeira pessoa, sobreposições) medidos pelo spark e ajustados por configuração.

### D. Servidor
1. Cada laço nosso com orçamento: revisar os que varrem entidades ou blocos todo tique; espalhar por tique e por jogador; guardar resultado.
2. Moradores: quem está a mais de 48 blocos de qualquer jogador pensa uma vez por segundo; mais de 96, para.
3. Bichos: teto por ilha respeitando os habitats, sem aglomeração; conferir spawn de mods de mobs contra o mapa inteiro.
4. Chunks mantidos por nós (tíquetes) sempre com prazo; conferir vazamento depois de viagem ao céu, inferno e fase do Fim.
5. Gravação do mundo: autosave sem parada; arquivos nossos salvos só quando mudam.
6. `config` de servidor dos mods pesados (Alex's Caves, Cataclysm, Create, Supplementaries, Luminous) com limites sensatos e o mesmo jogo.
7. Servidor dedicado de verdade: subir o pacote sem cliente, com 4 GB, e conferir que inicia, aceita entrada e roda 10 minutos em ilha.

### E. Comando que prepara o mapa inteiro
- `/pirates preparar tudo | ilha <id> | mar <nome> | parar | estado` (só operador).
- Gera em ordem útil: ilhas primeiro (raio da ilha + 160 blocos), depois as rotas, depois o mar entre elas se pedido.
- Fila gravada no mundo: continua de onde parou depois de reiniciar.
- Freio automático: só pede chunk novo enquanto o tique estiver abaixo de 35 ms e houver memória livre; com jogador dentro, metade do ritmo.
- Mostra porcentagem, chunks por segundo, tempo que falta e tamanho estimado em disco **antes** de começar o mapa inteiro.
- Também prepara o relevo e os planos das ilhas (`SmpGround`, `SmpForesight`), que são a parte cara da primeira visita.
- **Teste só com uma ou duas ilhas**, nunca com o mapa todo, por ordem do autor. Provar: chunks gerados, continuação depois de reiniciar, primeira visita sem atraso.

### F. Prova final
1. As 12 cenas de novo, tabela antes e depois.
2. `-Xmx3500m`, 15 minutos navegando entre três ilhas: sem estouro de memória nem queda.
3. Com shader leve (Mellow) nas cenas 1, 2 e 7, só para conferir que nada quebrou.
4. Passada geral: menu, livro, prisão, missão, Divindade (uma fase por palco), portos e navios. Nada pode ter mudado de comportamento.

## 4. O que não pode acontecer
- Mudar regra de jogo, dano, saque, tempo de evento, tamanho de ilha ou aparência reconhecível.
- Quebrar mundo existente. Nada de trocar formato salvo sem ler o antigo.
- Desligar mod que o autor usa para jogar.
- Abrir mundo do autor: só cópia.
- Encher o disco: C: tem 5 GB e F: 23 GB livres. Apagar cada mundo de teste ao terminar.

## 5. Como testar (ferramentas prontas em `tools/teste/`)
- `comp.sh compileJava` compila; `comp.sh compileJava processResources jar` monta o JAR. `go.sh roteiro.txt` copia o mundo do autor para a instalação de teste, espera a fila (15 s sem nenhum Minecraft aberto), copia o JAR, abre o jogo, segue o roteiro e fecha. Ordens em `FbRemoteQa`. O vigia de paradas já está ligado. Linhas `ROTEIRO |` em `tmp-principal/real/logs/latest.log`.
- Os scripts apontam para a pasta de rascunho da sessão de 24/12. Copiar para a pasta de rascunho da sessão atual e trocar `S=`.
- Nunca montar o JAR enquanto `go.sh` o copia.
- Abrir o jogo só com coisa pronta para medir; o cliente fecha sozinho. Nunca dois clientes. Outra IA pode ter um Minecraft aberto: esperar, sem parar o resto do trabalho, e nunca mexer nos processos dela.

