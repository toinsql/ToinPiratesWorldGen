# Ilha do Circo

## Revisão do autor · bloqueia o aceite

Reprovada a lona isolada de iwyh5pt0. O horizonte deve mostrar o pavilhão dominante com atrações menores e circulação por várias entradas. [Grand Traveling Circus](https://www.planetminecraft.com/project/grand-traveling-circus/) como referência de composição. [Tenda de ggia](https://www.shulkr.com/es/schematics/4N58SCrsGRD1/circus-tent) com dois picos, 75 × 78 no chão e 32 de altura, candidata para inspeção no Java 1.21.1. [p1nkwafflez](https://www.minecraft-schematics.com/schematic/879/) é uma alternativa média antiga. Sem importação, conferir permissões antes de usar.

As propostas antigas abaixo servem como registro do protótipo.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_do_circo` · [L677](../../MASTER_PLAN.md#L677) · [Índice das referências](../REFERENCIAS.md) · Anotação 54

[1726](../../references/notebook/20261216_181726.jpg) —

## Composição e atividade

Saltar entre plataformas coloridas da pista e colher fogos para o espetáculo. [Pesquisa de composição](https://www.planetminecraft.com/project/grand-traveling-circus/). Sob as listras vermelhas, saltar da marca verde por quinze luzes e regressar. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `bard`. Fora do núcleo, procurar tent, picnic, bandstand em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomeswevegone:prairie, alternativa minecraft:plains. Minérios — minecraft:lapis_ore, minecraft:redstone_ore.
- Superfície — minecraft:parrot, minecraft:horse, minecraft:rabbit, naturalist:butterfly.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:spider, minecraft:glow_squid.
- Mesa de flechas com mão vazia — 9 `wheat` → 1 `lead` e 4 `feather` → 6 `firework_rocket`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

## Triagem · S11-1912-04A

A tenda da pasta do autor circus-tent.nbt foi conferida em duas vistas e mede 75 × 32 × 78. As duas cumeeiras e as listras rendem a silhueta esperada. O NBT inclui 3.104 blocos de grama, além de solo e caminhos de apresentação. Para avaliar implantação, distinguir a arquitetura e os acessos da base de demonstração e conferir passagens e pista no interior. O [envio de ggia no Shulkr](https://www.shulkr.com/es/schematics/4N58SCrsGRD1/circus-tent) credita [MineServContent no Planet Minecraft](https://www.planetminecraft.com/project/circus-tent-6848587/). Os totais de lã e grama coincidem com o arquivo local. A permissão de integração ainda precisa ser confirmada.

## Implantação para QA · S11-1912-04B

O arquivo local `F:/Structure Pack/circus-tent.nbt` fornece o pavilhão de 75 × 32 × 78. A preparação remove a placa de terreno e enfeites baixos de exposição, mantém a arquitetura e normaliza o nome de corrente da versão de origem. Foram exportados 7.580 blocos de arquitetura, quatro acessos externos ligados ao centro na planta e espaço para as 16 plataformas da pista. O arquivo exportado fica na biblioteca privada, fora do Git. A ficha registra MineServContent como origem do arquivo republicado por ggia.

O planejador compartilhado procura terreno seco com apoio sob a base do pavilhão. A tenda da oficina, o posto de descanso e o coreto já disponíveis na biblioteca de Salmoura são atrações ligadas por percursos do terreno. A tenda de oficina recebe a troca de fogos. A pista segue o centro e a altura reais do pavilhão e mantém a volta de saltos. O perfil de Palhaços conserva seu conjunto e circuito. O lote registra a falta de uma peça e recusa implantações incompletas.

Preparar a biblioteca privada no checkout que rodará o QA:

```powershell
python tools/ilha_do_circo.py 'F:/Structure Pack/circus-tent.nbt' 'run/config/tpirateswg/smp-structures/ilha_do_circo.nbt'
```

Conferir em jogo a silhueta na aproximação, as ancoragens do toldo, as entradas, as atrações ligadas, a iluminação e a volta desde a marca verde pelas quinze luzes até o ponto de partida. Registrar seed, posição, apoio e eventuais conflitos com blocos do terreno. A confirmação do mecanismo em jogo e a aprovação visual cabem à principal.

## Correção após f8g6gtfz · seed 2235

Na rodada f8g6gtfz, o log confirmou a biblioteca carregada e registrou zero peças depois de recusar o pavilhão. O filtro genérico só aceitava um bloco de desnível, mesmo nas amostras dos cantos, antes de conferir as posições efetivas do modelo de 75 × 32 × 78. O encaixe agora pesquisa uma área maior com as quatro rotações. Um plano calcula a cota pelas primeiras células de cada coluna da tenda, verifica o espaço da pista e exige pelo menos dois acessos conectados. Apoios de até cinco blocos só entram sob colunas efetivamente ocupadas, nas passagens estreitas e sob os marcadores necessários. Entre essas posições, o relevo e a vegetação permanecem.

O preparador acrescenta uma fileira vazia ao envelope do NBT para preservar o pivô ao girar. A reconstrução manteve 7.580 blocos, quatro lados acessíveis e espaço livre na altura máxima das 16 plataformas. Nova prova no mundo precisa mostrar as três atrações ligadas, pelo menos duas entradas transitáveis, a tenda inteira com apoios visíveis, a chegada ao primeiro marcador e a volta do circuito. Registrar posição, giro e a cota do encaixe no log da seed 2235.

### 20/12 · Retorno ofn5fnog

O pavilhão de dois picos conserva o NBT local. A seleção procura uma encosta voltada ao mar, mede a visada de barco para a faixa central da lona e exige rota desde a margem até uma entrada voltada à água. A implantação leva a oficina, o posto de descanso e o coreto para perto dessa entrada. As peças continuam ligadas por trilhas e os lampiões marcam o acesso. A câmera de chegada usa o ponto de visada avaliado pelo planejador.

A ficha prevê papagaios, cavalos, coelhos e borboletas na superfície e a troca de fogos na oficina. Usar esses pontos para verificar participantes e atividade. Na seed 2235, confirmar a lona visível desde a água, chegada e passagem pelos quatro lotes, apoios, entradas, troca e percurso completo até a volta à marca verde. A fonte da lona e a pendência de permissão de redistribuição seguem registradas acima.

### 20/12 · Operação Flash

O pavilhão de 75 × 32 × 78, seus anexos e o circuito são montados antes da vegetação. O guardião reserva os blocos da lona e o ar sob a cobertura, além dos vãos das entradas e das plataformas. O pavilhão preparado conserva 7.580 células, quatro lados acessíveis nos dados e 16 marcadores. A rota de chegada e a oficina de fogos continuam no nível da encosta e da pista.

As cinco descobertas vêm dos mods instalados MVS e Bountiful. Foram comparadas as duas vistas do catálogo. Entraram o carro de lona de 9 × 8 × 10, o carro de carga de 4 × 3 × 6, o acampamento de 19 × 8 × 12, a parada com feno de 8 × 3 × 6 e a barraca com quadro de 5 × 6 × 5. A tenda lateral incompleta de Towns and Towers ficou fora. Origens e hashes em `tools/ilha_do_circo_flash.json`. A distribuição procura pontos fora do núcleo com chegada transitável.

O perfil mantém papagaios, cavalos, coelhos e borboletas na superfície. Em jogo, confirmar a fauna, o pavilhão e anexos sem árvores na lona ou na pista, as cinco descobertas, entrada iluminada, troca e volta de saltos. A permissão de redistribuição do NBT original do pavilhão segue pendente.

<!-- motivo -->
## Motivo de existir · 22/12/2026

O domador sumiu na última função. Os animais ficaram e sabem o truque.

- Desafio: Criar horse, rabbit 3. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `relics:springy_boot`.
- Minérios: nenhum.
- Moradores na superfície: minecraft:parrot, minecraft:horse, minecraft:rabbit, naturalist:butterfly.
<!-- /motivo -->
