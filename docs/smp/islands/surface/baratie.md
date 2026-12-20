# Baratiê

## Escopo vigente · 19/12

- **Ilha** — Restaurante flutuante em forma de peixe.
- **Peças** — proa, pontões de pesca, salão e cozinha.
- **Vistas** — silhueta no mar aberto, água por todos os lados e interiores.
- **Prova de conclusão** — atracar, pescar e levar a captura à cozinha.

## Revisão do autor · bloqueia o aceite

Reprovada a plataforma junto à praia em iwyh5pt0. O restaurante flutuante em forma de peixe deve ter água de todos os lados, proa reconhecível a distância, acesso de barco, salão e cozinha operantes. Conferir o perfil de proa e os conveses de [AnimeBase](https://www.planetminecraft.com/project/baratie/). A [schematic de ReyAlpaca](https://www.planetminecraft.com/project/baratie-one-piece-5986189/) tem interior vazio segundo o autor. Descartada como solução completa. Não adaptar fabricando o interior. Falta modelo adequado.

As propostas antigas abaixo servem como registro do protótipo.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `baratie` · [L674](../../MASTER_PLAN.md#L674) · [Índice das referências](../REFERENCIAS.md) · Anotação 22

## Composição e atividade

Pescar nos pontões e levar a captura à cozinha sobre a água. [Pesquisa de composição](https://www.pinterest.com/pin/640355640814025755/). Ver se a cobertura listrada e os mastros se destacam na aproximação. Entrar pelas mesas e examinar a proa. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `kitchen`. Fora do núcleo, procurar fishing, sea_hut, kitchen em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:gravel_beach, alternativa minecraft:plains. Minérios — nenhum.
- Superfície — alexsmobs:seagull, minecraft:dolphin, minecraft:cod, minecraft:salmon.
- Subsolo — minecraft:lush_caves com minecraft:glow_squid, minecraft:drowned, minecraft:bat.
- Mesa de flechas com mão vazia — 3 `cod` → 2 `pumpkin_pie` e 2 `salmon` → 1 `rabbit_stew`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

- 19/12 · S11-1912-04C · baratie · Seis imagens originais do autor liberam a construção integral. Conta 04, base a5e134f, manter arquivos de 04B, SmpBaratie*.java e tools/baratie.*. Compartilhados por patch. Abrir C:/Projetos/Mod/PiratesWorldGen/docs/smp/references/autor-1912/baratie/ . Usar aerea.png para proporção da cabeça à cauda, dois mastros e pontão lateral, proa.png para entrada na boca ao nível da água, popa.png para galerias e acabamento do casco. Priorizar salao.png e cozinha.png nos respectivos ambientes. interiores.png orienta mezanino, aposentos, beliches, hóspedes, despensa, lavanderia, corredores e serviço. Um único restaurante flutuante em mar aberto. Ligar desembarque, pesca, salão e cozinha utilizável. Conferir vãos, apoios e circulação, entregar commit, dimensões, percurso e compileJava. QA pela principal com a construção, sem rodada intermediária do mar vazio.
[cozinha](../../references/autor-1912/baratie/cozinha.png) · [salao](../../references/autor-1912/baratie/salao.png) · [aerea](../../references/autor-1912/baratie/aerea.png) · [proa](../../references/autor-1912/baratie/proa.png) · [popa](../../references/autor-1912/baratie/popa.png) · [interiores](../../references/autor-1912/baratie/interiores.png)


### Histórico da entrega até a5e134f · preservar o escopo vigente

Busca inicial na pasta do autor, 323 arquivos indexados, sem peça identificada pelo nome de Baratiê ou restaurante. A cozinha existente tem 9 × 8 × 9 e não constitui o destino. A triagem anterior de embarcações do modpack e a reprovação do salão vazio seguem como descarte. A seleção do casco com cozinha e salão continua pendente antes da integração.

## Busca do casco · S11-1912-04B

A segunda busca nas quatro fontes gratuitas encontrou [Baratie de Madsphinx no Bloxelizer](https://bloxelizer.com/schematics/baratie), 72 × 59 × 96, 21.309 blocos e 43 materiais vanilla. A lista de materiais inclui duas fogueiras. A busca por forno, defumador e bancada não confirmou cozinha funcional. A peça permanece em triagem visual, sem importação. [O projeto de ReyAlpaca](https://www.planetminecraft.com/project/baratie-one-piece-5986189/) declara interiores vazios. [A versão da comunidade Create](https://createmod.com/schematics/one-piece-floating-restaurant-baratie), 90 × 44 × 80, fica fora das quatro fontes autorizadas e depende de vários mods. A solicitação de uma referência específica ou modelo completo foi entregue à principal pela caixa da conta.

## Reserva no mar · retorno da principal

A principal confirmou que falta um casco liberado com os interiores e pediu a referência ao autor. O patch de retirada desativa o casco, a plataforma, a cozinha antiga, os postos e o balcão no ponto de Baratiê. A Carta 2 conserva a posição do destino no atlas com geração de mar aberto. A mudança atua na geração de novos chunks. A restauração do restaurante fica pendente da peça, de sua linha d’água e da ligação real entre desembarque, pontão, salão e cozinha.

A espera pela imagem acima terminou com a ordem 04C.

## Construção integral · S11-1912-04C

A principal liberou as seis [referências originais](../../references/autor-1912/baratie/) do autor. O casco foi modelado para esta ordem. A referência aérea rege a sequência da cabeça à cauda, os dois mastros com panos brancos e vermelhos e o pontão lateral. A vista de proa rege a boca aberta no nível d’água, o acabamento claro com lábio dourado, os olhos e a entrada. A vista de popa rege as costelas do casco carmim, a cauda clara e as galerias. O salão recebe corredor central vermelho, mesas claras, luminárias, dois acessos ao mezanino e balcão. A cozinha tem bancada, seis defumadores, coifas, armários e despensa. O nível de serviço reúne aposentos do proprietário, beliches da tripulação, quartos de hóspedes, estoque, lavanderia e oficina, ligados por um corredor iluminado.

O modelo contém 31.512 blocos efetivos em 68 × 58 × 141 blocos e recebe uma única implantação na coordenada reservada na Carta 2. A quilha começa em Y55 e as entradas de barco ficam junto à lâmina d’água, em Y63. A seed determina giro e deslocamento. O executor valida o leito antes da escrita e coloca apenas blocos do restaurante no chunk ativo. O modelo substitui a plataforma anterior e a configuração provisória de mar vazio.

### Percurso e prova

Atracar pela boca ou pelo pontão lateral. Pescar no pontão, subir ao salão pelo corredor vermelho, chegar à mesa de serviço e cozinhar a captura nos defumadores. Voltar com bacalhau ou salmão para as trocas previstas. O salão conecta o mezanino e a galeria alta, e a escada da proa leva aos alojamentos e ao serviço. A despensa tem uma reserva própria de suprimentos. Dois moradores são colocados na recepção e na cozinha quando os seus pisos e vãos estão livres.

O verificador geométrico percorreu a boca, o pontão, o salão, a cozinha, o mezanino, a galeria alta, o mirante, o corredor e todos os ambientes de serviço e alojamento. Os 31.512 blocos ocupam coordenadas distintas e formam uma única construção conectada. A compatibilidade no mundo, a operação do desembarque por barco, as trocas e a fidelidade lado a lado seguem para a principal. Na prévia em blocos, as armações dos mastros, os ornamentos e a curva da cauda usam uma discretização própria. A equivalência visual ainda precisa ser avaliada com as câmeras e iluminação das seis referências.

### Preparação da rodada

No checkout do cliente descartável, a principal aplica a versão corrente de `tools/baratie.patch` sobre a base integrada e gera o modelo privado com o comando abaixo. A versão anterior do patch de mar vazio dá lugar a esta versão completa. O código oferece câmeras de chegada, perfil aéreo, popa, salão, cozinha, corredor e noite.

```powershell
python tools/baratie.py run/config/tpirateswg/smp-structures/baratie.nbt
```

- Principal · 19/12 · ofn5fnog · seed 2235 · baratie · [Chegada](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/leve/screenshots/qa-20261219-225017-baratie-mar.png). Mar aberto e boca na linha de água, mas arco amarelo estreito, mastro central corta o letreiro, dois mastros sobrepostos e fachada quase toda escondida. Corrigir proporções e posição dos mastros para emoldurar o salão como proa.png. Conferir de frente e em três quartos após mudança. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · baratie · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/baratie.jpg) · Sete vistas e mapa parcial. Perfil de peixe legível, mas proa estreita, letreiro cortado pelo mastro e popa pouco trabalhada. Salão sem lustre central e com mesas esparsas. Faltam coifas largas e utensílios na cozinha. Corrigir conforme as seis referências. Conferir desembarque, refeições e alojamentos após mudança. O corte no teto é da câmera. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · baratie · [Integridade](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/baratie-integridade.json). Os 31.512 tipos de bloco por posição correspondem ao modelo. Preservar o carregador. Continuam as correções visuais já descritas. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).
