# Ilha dos Homens

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_dos_homens` · [L670](../../MASTER_PLAN.md#L670) · [Índice das referências](../REFERENCIAS.md) · Anotação 71

## Composição e atividade

Correr de barco entre as boias da enseada e regressar à oficina naval. [Pesquisa de composição](https://www.planetminecraft.com/project/townlet-ale-smp-1-world-save/). A largada verde fica a sul do casco. Cruzar os quatro pares de boias seguintes em zigue-zague e voltar de barco. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `longship`. Fora do núcleo, procurar saw, fishing, sea_hut em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma regions_unexplored:grassland, alternativa minecraft:plains. Minérios — minecraft:iron_ore.
- Superfície — alexsmobs:seagull, naturalist:crab, minecraft:turtle, minecraft:dolphin.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:drowned, minecraft:glow_squid.
- Mesa de flechas com mão vazia — 12 `oak_log` → 1 `oak_boat` e 6 `string` → 1 `fishing_rod`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.
