# Ilha dos Espadachins

## Escopo vigente · 19/12

- **Ilha** — Escola de espadas (vila ou destino com atividade central).
- **Peças** — dojo, casas, oficinas, loja e alvos.
- **Vistas** — beirais do mar, entrada, pátio e forja.
- **Prova de conclusão** — chegar ao mestre, alcançar os alvos e a bancada do dojo.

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

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_dos_espadachins.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas um dojo de telhado largo de telhas grafite com beirais curvos, pátio para mestres espadachins treinando com katanas, alvos de palha, uma oficina de espadas discreta e cerejeiras rosa entre pinheiros na encosta. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Vista inferior do pátio pelos pilares do dojo, lâminas e alvos, mar ao fundo.

### 19/12 · S11-1912-01B · implantação em revisão

Vincular a forja do dojo ao treino dos dois alvos na clareira.

Caderno 1714, conceito da principal, dojo ATi 35 × 40 × 29 e archery 11 × 20 × 12 da biblioteca privada. A oficina fica na bancada de ferraria do modelo em (-9,3,0) relativa ao centro horizontal. A fundação entra dois blocos no chão. O par de alvos em (3,2,-6) e (3,2,-4) envolve uma cerca de abeto. Só vale o par do chunk de treino escolhido por seed. A busca de clareiras agora planeja uma ocorrência por posto. Não importar modelos novos.

Usar espada de ferro ou lingote na bancada para localizar o treino. Tocar com botão direito e espada de ferro nos dois alvos em qualquer ordem em até cinco segundos e voltar à bancada com três lingotes. Recompensa única simplyswords:iron_katana, confirmada no modelo e receita do JAR 1.70.2. Agachar preserva a bancada. Testar os dois sentidos, expiração, persistência, clareira realmente implantada, acesso à forja e pagamento. Compilação com patch passou. A planta BLOSSOM e a ausência dos mestres impedem aceite.



### 19/12 · S11-1912-01B · implantação em revisão

Substituir BLOSSOM pelo distrito de treinamento em torno do dojo.

O patch cumulativo substitui a clareira isolada. Posição costeira por seed com recuo preferencial 70. O modelo dojo da ATi preserva as duas camadas de fundação e o piso da forja. Quatro ramos de 25 a 54 blocos. Treino no par real de alvos do archery, com rotação acompanhada pelo desafio. A residência dos mestres fornece a pista da forja quando o jogador fala com a mão vazia. Comércio no flecheiro. Escola com estante e púlpito, armeiro com rebolo e jardim de treino fora dos quartos.

Inspeção em dois ângulos da família flower_forest_japanese em t_and_t-fabric-neoforge-1.13.11.jar. As coberturas pretas curvas e a iluminação âmbar acompanham o dojo. Descartadas as duas versões iguais da casa rosa de Create LTAB e a torre priest_house vertical. Em data/kaisyn/structure/village/flower_forest_japanese, as casas fletcher, weaponsmith, library, medium_house, large_house, small_house_2 e park usam plantas distintas. Postes de flower_forest_lamp_1 e trecho contínuo de 33 blocos de straight_03. Nove modelos privados, sete camas, uma mesa de flechas na loja. Conferido arquivo gerado sem ar, jigsaw ou spawner. Nenhum JAR ou NBT em Git.

Gerar com python tools/ilha_dos_espadachins.py run. Levar ilha_dos_espadachins.nbt para config/tpirateswg/smp-structures no cliente descartável. compileJava em conjunto passou. Verificar nove lotes, mestres nas camas da residência, balcão, interior do dojo, desafio, telhados e chegada. A distribuição de sakuras precisa de comprovação visual.

- 19/12 · S11-1912-01B/C · ilha_dos_espadachins · cskslo5g · 2235 · Versão BLOSSOM anterior a 9933b36. Falharam sakura, archery e wood_camp. A rua é uma vila genérica de madeira separada do dojo vermelho. Reprovada. Conferir na próxima implantação por rotas os nove modelos, ligação com alvos e unidade das fachadas com o dojo. Não recuperar a planta antiga. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-cskslo5g (leve/screenshots, leve/island-maps e evidence/gradle.log). Pendente. Retestar apenas o que mudar.

### 19/12 · S11-1912-01D · Ligar a margem ao dojo e favorecer a vista dos beirais

No conceito, a escada de chegada se eleva entre as árvores e revela os beirais acima da água. O planejador penaliza terreno obstruindo a visada e entradas voltadas para longe da margem. Quando a projeção encontra uma borda seca compatível, a via de pedra existente segue até a entrada do dojo pelo terreno. Mantém casas, forja, alvos e atividade. compileJava conjunto passou. Verificar aproximação real, declive do caminho, casas, alvos e a bancada pela principal.

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_espadachins · 22h51m45, ilha_dos_espadachins_dojo sem lote, Incomplete route 0. Rever escala, orientação e apoio do dojo antes das casas. Revalidar implantação e ligação aos alvos com a correção. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).
