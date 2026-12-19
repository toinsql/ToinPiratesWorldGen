# Ilha do Japão

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_do_japao` · [L685](../../MASTER_PLAN.md#L685) · [Índice das referências](../REFERENCIAS.md) · Anotação 92

## Composição e atividade

Subir ao santuário entre cerejeiras e encontrar pétalas. [Pesquisa de composição](https://www.planetminecraft.com/project/cherry-japanese-village-full-interior/). Conservar o santuário acima da linha dos telhados e enquadrar a entrada entre as cerejeiras. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `shrine`. Fora do núcleo, procurar sakura, picnic, apiary em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomeswevegone:sakura_grove, alternativa minecraft:plains. Minérios — minecraft:lapis_ore.
- Superfície — crittersandcompanions:shima_enaga, minecraft:bee, minecraft:fox.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:spider, minecraft:glow_squid.
- Mesa de flechas com mão vazia — 8 `cherry_log` → 12 `pink_petals` e 4 `salmon` → 6 `cooked_salmon`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_do_japao.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é povoada. Mostre apenas uma pequena vila tradicional japonesa com casas de madeira e painéis de papel, telhados de cerâmica escura, santuário vermelho encosta acima, torii, escadas de pedra e cerejeiras sakura com pétalas sobre o caminho, moradores e apiário. Arquitetura própria em todas as fachadas, volumes e entradas variados, caminhos locais acompanhando o terreno, nada de vila genérica.Vista inferior desde uma curva da escada pela vegetação, santuário acima das casas sobre o mar.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

O conceito da principal mostra santuário vermelho sobre telhados escuros, entre sakuras, com escada e torii. O shrine privado atual tem 15 × 18 × 15, escada de mão, baús a Y1 e Y11 e sino central em (7,11,7). A pequena casa rosa Create LTAB cherry_house e seu alias smallcherryhouse têm fachada e cobertura distantes da referência nos dois ângulos. Não incorporadas. A rua genérica continua pendente. O balcão troca madeira por pétalas. Guardar para plantar ou levar uma ao sino, agachar com ela e receber uma muda por dia do mundo. O sino precisa estar íntegro e tocar. Sem alteração de arquitetura.
