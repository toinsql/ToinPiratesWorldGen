# Baratiê

## Escopo vigente · 19/12 · S11-1912-04A

- **Ilha** — Destino flutuante em mar aberto.
- **Peças** — casco em forma de peixe, desembarque, pontão de pesca, salão e cozinha.
- **Vistas** — proa e perfil no horizonte, água ao redor, percurso completo a partir do barco e interiores.
- **Prova** — atracar, pescar e levar a captura à cozinha pelo salão. Voltar com outra captura para o prato correspondente.

Busca inicial na pasta do autor, 323 arquivos indexados, sem peça identificada pelo nome de Baratiê ou restaurante. A cozinha existente tem 9 × 8 × 9 e não constitui o destino. A triagem anterior de embarcações do modpack e a reprovação do salão vazio seguem como descarte. A seleção do casco com cozinha e salão continua pendente antes da integração.

## Revisão do protótipo anterior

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

## Busca do casco · S11-1912-04B

A segunda busca nas quatro fontes gratuitas encontrou [Baratie de Madsphinx no Bloxelizer](https://bloxelizer.com/schematics/baratie), 72 × 59 × 96, 21.309 blocos e 43 materiais vanilla. A lista de materiais inclui duas fogueiras. A busca por forno, defumador e bancada não confirmou cozinha funcional. A peça permanece em triagem visual, sem importação. [O projeto de ReyAlpaca](https://www.planetminecraft.com/project/baratie-one-piece-5986189/) declara interiores vazios. [A versão da comunidade Create](https://createmod.com/schematics/one-piece-floating-restaurant-baratie), 90 × 44 × 80, fica fora das quatro fontes autorizadas e depende de vários mods. A solicitação de uma referência específica ou modelo completo foi entregue à principal pela caixa da conta.

## Reserva no mar · retorno da principal

A principal confirmou que falta um casco liberado com os interiores e pediu a referência ao autor. O patch de retirada desativa o casco, a plataforma, a cozinha antiga, os postos e o balcão no ponto de Baratiê. A Carta 2 conserva a posição do destino no atlas com geração de mar aberto. A mudança atua na geração de novos chunks. A restauração do restaurante fica pendente da peça, de sua linha d’água e da ligação real entre desembarque, pontão, salão e cozinha.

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

## Correção de ofn5fnog · seed 2235

A rodada comprovou mar aberto e a boca na linha d’água. A proa original estreitava a passagem, escondia a fachada e alinhava os dois mastros na frente do letreiro. O casco foi alargado, a boca ficou mais larga e curta com contorno dourado fino, e o letreiro foi elevado à frente das alas envidraçadas. Os mastros passaram da linha central aos lados opostos do convés, com travessas, panos e bandeiras próprios. A galeria de popa ganhou passagem, guarda-corpo, nervuras e lanternas.

O salão recebeu um lustre central em dois níveis, seis mesas adicionais e um balcão com apoio para a prateleira. A cozinha mantém os seis defumadores e ganha duas coifas largas, grelhas suspensas, vasos, bancada e louça. Pesca, trocas, corredor e aposentos mantêm o percurso. A comparação anterior mostrou um corte de câmera nos interiores, sem evidência de teto faltante.

A geometria corrigida mede 75 × 58 × 135 com 34.240 blocos, 53 estados vanilla e 14 destinos comunicantes no percurso estático. A projeção em blocos deixa os 66 blocos das letras livres de obstrução desde a câmera frontal e a de três quartos. Regenerar o NBT privado com o mesmo comando. O delta de câmeras `tools/baratie.ofn5fnog.patch` reposiciona `-mar` e inclui `-proa34`. Conferir as duas vistas, popa, salão, coifas, atracação, alimentação e alojamentos. A aprovação visual e o uso em jogo ainda aguardam a principal.

## Ajuste de acabamento · x0_7xp0f · seed 2235

A principal confirmou o letreiro livre, a boca na linha d’água, o pontão, o salão e a cozinha. A nova passagem compara a largura da silhueta da proa e das galerias, o chapéu e a densidade dos interiores. O casco cresce para 83 × 58 × 135, com 37.756 blocos. A proa e as galerias ganham largura e escotilhas com aros dourados. O chapéu tem copa alargada. Na cozinha, coifas claras com dutos maiores, fogões, bancos de suprimentos e prateleiras ficam junto aos defumadores existentes. O salão recebe cadeiras com assentos vermelhos, mais luz interna e painéis. A passagem de serviço recebe marcenaria, bandeiras e luz junto às portas.

Verificados os 14 destinos, 61 estados vanilla e os 66 blocos do letreiro livres nas duas vistas. Regenerar a biblioteca privada e aplicar o delta de cobertura da câmera para que a popa e o mastro distante permaneçam carregados junto com a proa. A comparação visual, os interiores e o uso a partir do barco ficam para a próxima rodada elegível.

### 20/12 · Operação Flash

O restaurante em escala cheia conserva 83 × 58 × 135 blocos de extensão, 37.756 células, os dois mastros, o chapéu do chef, a boca à linha de água, a pesca, o salão, a cozinha e os alojamentos. O exportador comprovou 14 destinos acessíveis desde a boca e 66 células do letreiro livres das duas proas calculadas. O casco recebe proteção no fim da escavação, antes da decoração marinha.

As três embarcações menores usam uma escuna do MVS de 15 × 10 × 9 e duas balsas do Unnamed Sea de 9 × 7 × 7 e 11 × 8 × 12. As duas vistas de catálogo foram comparadas. Uma segunda balsa de lona branca muito próxima da primeira ficou fora. Os três modelos e seus hashes estão em `tools/baratie_flash.json`. A implantação verifica profundidade, mantém distância do casco e ancora as embarcações com correntes até o fundo. Um baú ou barril de cada peça recebe provisões quando o modelo inclui recipiente.

A principal deve conferir o restaurante e as três embarcações em mar aberto e comparar proa, perfil, salão, cozinha e interiores com as seis fotos do autor.

<!-- motivo -->
## Motivo de existir · 22/12/2026

O restaurante no meio do mar. Cozinheiros pagam bem por peixe que não conhecem.

- Desafio: Pescar 6. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `relics:chef_hat`.
- Minérios: nenhum.
- Moradores na superfície: alexsmobs:seagull, minecraft:dolphin, minecraft:cod, minecraft:salmon.
<!-- /motivo -->
