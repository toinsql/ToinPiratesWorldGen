# Ilha Pirata

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_pirata` · [L673](../../MASTER_PLAN.md#L673) · [Índice das referências](../REFERENCIAS.md) · Anotação 33

## Composição e atividade

Atracar sob as bandeiras do porto e negociar pescado por uma luneta. [Pesquisa de composição](https://piratemc.com/topic/competition-build-a-pirate-creative-spawn/). Buscar a bandeira preta e o toldo listrado no cais oeste. A bancada de troca fica debaixo do toldo. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `longship`. Fora do núcleo, procurar tent, fishing, saw em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:tropics, alternativa minecraft:plains. Minérios — minecraft:coal_ore.
- Superfície — minecraft:pillager, alexsmobs:seagull, minecraft:parrot, naturalist:crab.
- Subsolo — minecraft:lush_caves com minecraft:drowned, minecraft:skeleton, minecraft:bat.
- Mesa de flechas com mão vazia — 16 `string` → 1 `crossbow` e 8 `cod` → 1 `spyglass`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.
