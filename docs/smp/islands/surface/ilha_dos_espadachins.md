# Ilha dos Espadachins

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_dos_espadachins` · [L686](../../MASTER_PLAN.md#L686) · [Índice das referências](../REFERENCIAS.md)

[1714](../../references/notebook/20261216_181714.jpg) Telhado largo de dojo, mestres espadachins, katanas como recompensa, sakura e ferro.

## Composição e atividade

Treinar nos alvos do dojo e levar ferro à oficina de espadas. [Pesquisa de composição](https://minecraftmods.es/es/mods/cherry-samurai-temple). Conferir a base do dojo, as beiradas e o caminho. Mestres e katanas seguem pendentes. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `dojo`. Fora do núcleo, procurar sakura, archery, wood_camp em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomeswevegone:sakura_grove, alternativa minecraft:plains. Minérios — minecraft:iron_ore.
- Superfície — minecraft:fox, minecraft:rabbit, crittersandcompanions:shima_enaga.
- Subsolo — minecraft:lush_caves com minecraft:skeleton, minecraft:spider, minecraft:bat.
- Mesa de flechas com mão vazia — 3 `iron_ingot` → 1 `iron_sword` e 12 `bamboo` → 1 `target`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 19/12 · S11-1912-01B · implantação em revisão

Vincular a forja do dojo ao treino dos dois alvos na clareira.

Caderno 1714, conceito da principal, dojo ATi 35 × 40 × 29 e archery 11 × 20 × 12 da biblioteca privada. A oficina fica na bancada de ferraria do modelo em (-9,3,0) relativa ao centro horizontal. A fundação entra dois blocos no chão. O par de alvos em (3,2,-6) e (3,2,-4) envolve uma cerca de abeto. Só vale o par do chunk de treino escolhido por seed. A busca de clareiras agora planeja uma ocorrência por posto. Não importar modelos novos.

Usar espada de ferro ou lingote na bancada para localizar o treino. Tocar com botão direito e espada de ferro nos dois alvos em qualquer ordem em até cinco segundos e voltar à bancada com três lingotes. Recompensa única simplyswords:iron_katana, confirmada no modelo e receita do JAR 1.70.2. Agachar preserva a bancada. Testar os dois sentidos, expiração, persistência, clareira realmente implantada, acesso à forja e pagamento. Compilação com patch passou. A planta BLOSSOM e a ausência dos mestres impedem aceite.

### 19/12 · S11-1912-01B · implantação em revisão

Substituir BLOSSOM pelo distrito de treinamento em torno do dojo.

O patch cumulativo substitui a clareira isolada. Posição costeira por seed com recuo preferencial 70. O modelo dojo da ATi preserva as duas camadas de fundação e o piso da forja. Quatro ramos de 25 a 54 blocos. Treino no par real de alvos do archery, com rotação acompanhada pelo desafio. A residência dos mestres fornece a pista da forja quando o jogador fala com a mão vazia. Comércio no flecheiro. Escola com estante e púlpito, armeiro com rebolo e jardim de treino fora dos quartos.

Inspeção em dois ângulos da família flower_forest_japanese em t_and_t-fabric-neoforge-1.13.11.jar. As coberturas pretas curvas e a iluminação âmbar acompanham o dojo. Descartadas as duas versões iguais da casa rosa de Create LTAB e a torre priest_house vertical. Em data/kaisyn/structure/village/flower_forest_japanese, as casas fletcher, weaponsmith, library, medium_house, large_house, small_house_2 e park usam plantas distintas. Postes de flower_forest_lamp_1 e trecho contínuo de 33 blocos de straight_03. Nove modelos privados, sete camas, uma mesa de flechas na loja. Conferido arquivo gerado sem ar, jigsaw ou spawner. Nenhum JAR ou NBT em Git.

Gerar com python tools/ilha_dos_espadachins.py run. Levar ilha_dos_espadachins.nbt para config/tpirateswg/smp-structures no cliente descartável. compileJava em conjunto passou. Verificar nove lotes, mestres nas camas da residência, balcão, interior do dojo, desafio, telhados e chegada. A distribuição de sakuras precisa de comprovação visual.

### 19/12 · S11-1912-01D · Ligar a margem ao dojo e favorecer a vista dos beirais

No conceito, a escada de chegada se eleva entre as árvores e revela os beirais acima da água. O planejador penaliza terreno obstruindo a visada e entradas voltadas para longe da margem. Quando a projeção encontra uma borda seca compatível, a via de pedra existente segue até a entrada do dojo pelo terreno. Mantém casas, forja, alvos e atividade. compileJava conjunto passou. Verificar aproximação real, declive do caminho, casas, alvos e a bancada pela principal.

### 19/12 · S11-1912-01D · Validar o delta na base integrada

O delta para ccb4502 foi aplicado junto aos demais em cópia temporária e compileJava passou. O patch instrui a integração dos arquivos comuns, com as classes da entrega anterior. A verificação é de código e não acrescenta mudança de jogo.

### 19/12 · S11-1912-01D · Usar os acessos externos do dojo na implantação

A rodada ofn5fnog seed 2235 recusou o dojo. Conferi a geometria ATi de 35 × 40 × 29 no salmoura.nbt do cliente. A implantação usa os dois pavimentos de acesso a norte e sul e a escada leste dois blocos abaixo, rotacionados pela seed. Amplia a busca de terreno, admite até cinco blocos de diferença sob a base e coloca apoios somente nos vazios abaixo da fundação de pedra. A bancada de ferraria e os alvos permanecem nas peças originais. compileJava passou no lote da worktree. Verificar cada implantação, rota do barco à entrada, bancada e treino no campo.

O delta em tools/ilha_dos_espadachins_dc054fb.patch inclui apenas a correção pendente na revisão integrada dc054fb. Aplicação e compileJava verificados no conjunto com Homens, Brejos e Ovo.

### 20/12 · Aproximar o dojo e os ofícios da enseada

No QA x0_7xp0f só o teto do dojo emerge do mar. A seleção procura uma faixa mais baixa e costeira, testa mais posições válidas, reduz o recuo mínimo conforme a implantação do dojo e penaliza obstruções ao longo da vista. Os ofícios passam a procurar lados diferentes da entrada, o campo tem faixa própria e as copas continuam nos vãos. Este delta complementa a reserva dos quatro blocos sobrescritos entregue em 00a82e9. compileJava passou em e2e5adf. Conferir vista desde a enseada, campo de alvos, acessos das casas e trajeto do mar ao dojo. Ponte separada ainda em triagem.

### 20/12 · Ligar a enseada ao dojo com passagem de madeira

Inspeção em dois ângulos das variantes completas 13_0, 15_0 e 17_0 do acervo YUNG’s Bridges. A 15_0 de 3 × 4 × 15 tem subida escalonada e detalhes carmesim. Substituídos apenas marcadores de apoio e paleta base em abeto. A passarela é reservada se a via achar margem seca, apoio coerente e água de manobra no outro extremo. Mantém as obras e o terreno ao lado. Regenerar ilha_dos_espadachins.nbt com tools/ilha_dos_espadachins.py e a biblioteca privada dos oito acervos. compileJava passou em e2e5adf. Conferir passo do barco, passagem, percurso e ligação ao campo.

### 20/12 · Distinguir areia seca de água na chegada da ponte

A leitura geométrica de x0_7xp0f mostrou candidatos de ponte que começam em Y63 fora da faixa anterior. A rampa usa a cota da areia seca, limitada a Y64 para o passo vindo da água. A busca segue primeiro perto das entradas e pode alcançar lados mais largos da enseada, dentro do mesmo setor, sem ajustar solo nem vegetação. compileJava passou sobre e2e5adf incluindo os deltas anteriores. Usar a nova biblioteca privada e verificar ligação real ao dojo e aos alvos.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Um dojo que só ensina quem volta ferido. Os rivais do mestre atacam de noite.

- Desafio: Caçar skeleton, spider, zombie 12. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `simplyswords:iron_sai`.
- Minérios: minecraft:iron_ore.
- Moradores na superfície: minecraft:fox, minecraft:rabbit, crittersandcompanions:shima_enaga.
<!-- /motivo -->
