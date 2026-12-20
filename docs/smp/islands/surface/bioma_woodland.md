# Bosque costeiro

## Escopo vigente · 19/12

- **Ilha** — Bosque costeiro (encaixe de estruturas e segredos).
- **Peças** — riacho, cabana de observação e fogueira.
- **Vistas** — margem, trilha e abrigo entre as copas.
- **Prova de conclusão** — caminhar da água até a cabana e a fogueira.

Salmoura · Carta 2 · Repetível · Em desenvolvimento, sem aceite.

Perfil `bioma_woodland` · [L379](../../MASTER_PLAN.md#L379) · [Índice das referências](../REFERENCIAS.md)

## Composição e atividade

Procurar acampamentos sob a floresta. [Pesquisa de composição](https://www.planetminecraft.com/project/lands-of-elysia/). Procurar o acampamento nas clareiras entre troncos intactos. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `fox_lodge`. Procurar fox_lodge e fox_fire em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:woodland, alternativa minecraft:plains. Minérios — minecraft:iron_ore.
- Superfície — minecraft:fox, minecraft:chicken, minecraft:pig.
- Subsolo — minecraft:dripstone_caves com minecraft:spider, minecraft:zombie.
- Sem balcão central. Verificar o recurso do bioma em cada ocorrência.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Comparar todas as cópias.


### 18/12 · Salmoura · seed 2235 · avaliação aberta

Identificar a fumaça do acampamento entre os troncos, obter bagas doces na cabana e seguir agachado à noite até avistar uma raposa. Receber cinco bagas luminosas para cultivar.

Na carta 2, buscar fox_lodge perto da costa, com transição em torno de 180 blocos e uma tentativa por região de 5 × 5 chunks. Saque tpirateswg:chests/woodland no primeiro recipiente existente. A recompensa de exploração é individual por ocorrência. Ainda falta comprovar a atividade em sobrevivência.

Modelos retirados da versão anterior, em ordem de função — wood_camp, hut. Ver [procedências e restrições](../../qa/reports/QA_ESTRUTURAS.md#salmoura--18-de-dezembro--acesso-e-habitats). A reutilização de peças fora de vila de mod continua bloqueando o aceite.

Triagem das alternativas externas em ordem de consulta — [market.phantom-node.com](https://market.phantom-node.com/post/rustic-forest-c-jsfmr8ji) · [minecraft-schematics.com](https://www.minecraft-schematics.com/schematic/17585/) · [shulkr.com](https://www.shulkr.com/en/schematics/VnQVzvjlsmnu/medieval-fantasy-log-house) · [bloxelizer.com](https://bloxelizer.com/schematics/barbarian-fortified-camp). Nenhum arquivo externo novo foi incorporado. Autoria, gratuidade, versão e licença não confirmadas para adoção. Manter a pesquisa de descobertas secundárias. A comparação de diversidade e a visita livre continuam abertas.

[Referência de composição para comparação](https://www.planetminecraft.com/project/abandoned-camp-6908578/).

### 18/12 · gset4axq · 2235 · provisório

Clareira para a cabana antes de nascer a vegetação local. Recusar água, toras, folhas e variação acima de dois blocos. Conservar a mata onde a implantação falhar. CTOV, data/ctov/structure/village/taiga/house/small_1.nbt e taiga/deco/campfire_2.nbt. Telhado íngreme escuro, madeira de coníferas, luz sob o beiral e abrigo de 9 × 11 × 9. A fogueira de 4 × 2 × 3 deve dar a pista sem substituir o abrigo.

[Comparação de composição](https://www.planetminecraft.com/project/lands-of-elysia/) e referência 06 para intercalar aberturas e massas de copa. Alternativas de abrigo pesquisadas, sem importação ou licença presumida — [Matixs555](https://market.phantom-node.com/pt/post/taiga-medieval-62ca3n2c), [Klutzyfingers](https://www.minecraft-schematics.com/schematic/991/), [zoppix](https://www.shulkr.com/en/schematics/UdDCYSmazbEh/a-frame-mountain-chalet), [Base Inicial](https://bloxelizer.com/pt-BR/schematics/starterbase-taiga). Já há abrigo funcional de mod. O chalé alpino mudaria a silhueta.

[Prova no salvo](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-gset4axq/evidence/habitat-loot.txt) com quatro cabanas e quatro recipientes associados à tabela do Bosque. Vinte fogueiras salvas e uma fora da cobertura. Mapa parcial 699/8448. A foto de chão encontra uma encosta e folhas. Conferir passagem pela porta, distribuição das fogueiras e raposas ao anoitecer. O conteúdo sorteado e a recompensa permanecem sem prova.

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/bioma_woodland.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas floresta costeira temperada de carvalhos, riacho na ravina, samambaias, uma única pequena cabana de observação semioculta, acampamento com fogueira e raposas. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Abaixo, ver a fumaça da fogueira por um intervalo entre raízes e uma raposa passando.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

O modelo CTOV fox_lodge de 9 × 11 × 9 tem porta de abeto local (4,1,2) voltada para dentro. Sair pela normal oposta já rotacionada. Conferir duas colunas sob o beiral e duas além da planta no chunk ativo. Água, solo inadequado, obstáculo rígido na passagem ou desnível acima de um bloco fazem a busca tentar outro encaixe. Sem remover raízes ou cortar folhas. Manter o roteiro da fumaça às bagas da cabana e da raposa noturna às bagas luminosas cultiváveis.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

A nova referência mostra uma única cabana entre árvores e uma fogueira. As quatro cabanas e vinte fogueiras de gset4axq excedem esse limite. A geração agora usa um plano por seed e ocorrência com fox_lodge e fox_fire separados por no máximo dois chunks em cada eixo. O plano não protege retângulos contra cavernas. A mata nasce antes do encaixe. Se a posição falhar, permanece o registro de ausência e a ilha reprova.

- 19/12 · S11-1912-02B/C · bioma_woodland · ik5b46rx · 2235 · Gerador rejeitou fox_lodge no chunk [-1915,310], Y93 giro 3. fox_fire em -30665,93,4951 fica escondido entre árvores, chão enquadra terra e noite sem trilha clara. Preservar as 14 raposas observadas e procurar local com acesso e contraste de luz na mata, sem remover a copa. Conferir abrigo inteiro e acesso à fogueira. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.


### Histórico da entrega até d30ab7c · preservar o escopo vigente

### 19/12 · S11-1912-02D

Correção D após ik5b46rx. O modelo tem passagem na borda mais próxima do eixo da porta. Usar a face externa pela geometria rotacionada e permitir piso sólido natural na saída, mantendo o limite de um bloco de desnível. Conferir se o novo critério evita a rejeição de fox_lodge no chunk [-1915,310] sem cortar vegetação. A cabana e fogueira continuam únicas.
