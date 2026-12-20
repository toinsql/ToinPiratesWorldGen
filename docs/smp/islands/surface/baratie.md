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
