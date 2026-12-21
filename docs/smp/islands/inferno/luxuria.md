# Luxúria · `luxuria`

## Entrega vigente · CI-2112-05B

A [referência climática do autor](../../references/conceitos/hell_luxuria.jpg) orientou a seleção abaixo. O perfil usa exclusivamente estruturas prontas na distribuição comum do anel. A decisão de 12h20 retirou da ordem os conjuntos sob medida e as paradas dedicadas de margem. Os nomes das peças identificam sua função pretendida no terreno.

| Modelo | Origem e membro do arquivo | Dimensões | Motivo |
|---|---|---|---|
| `luxuria_mercado` | dungeons-and-taverns · `nova_structures/nether_port/nether_port_main` | 48×32×39 | Mercado escalonado, raro para limitar o estoque de saque |
| `luxuria_entreposto` | dungeons-and-taverns · `nova_structures/nether_port/nether_port_bridge_house_3` | 19×23×19 | Entreposto carmesim com recipientes |
| `luxuria_bastiao` | dungeons-and-taverns · `nova_structures/piglin_outstation/piglin_outpost_tower_1` | 26×24×26 | Silhueta de bastião e pátio de patrulha |
| `luxuria_banco` | Luminous Nether · `luminous_nether/piglinbank` | 11×7×11 | Banco compacto junto aos fungos |
| `luxuria_torre_carmesim` | Luminous Nether · `luminous_nether/fungaltower1` | 13×13×16 | Ruína carmesim vertical |
| `luxuria_morada_fungo` | DungeonsArise · `dungeons_arise/mushroom_village_old/mushroom_village_house_0` | 9×18×9 | Morada com copa de fungo acima do caminho |

Conferência offline em dois ângulos em `build/ilha-05-entrega-luxuria.jpg`. O NBT preserva a geometria dos modelos de origem e usa a sanitização compartilhada, com portais ativos removidos. Verificar no jogo integridade, contato dos apoios, entradas e recipientes previstos. Aprovação visual pendente da principal.

## Pesquisa inicial · CI-2112-05

- **Ilha:** ocupação piglin em `regions_unexplored:infernal_holt`. O porto deve aparecer entre os fungos carmesins. Do desembarque, o jogador pode seguir as luzes para a feira, levar ouro para uma troca ou explorar os postos para procurar saque. Conferir troca no salvo com piglins reais e acesso aos recipientes sem quebrar paredes.
- **Peças:** em Dungeons and Taverns 4.4.4, `nether_port/nether_port_main.nbt` (48×32×39, 67 recipientes no modelo) tem silhueta escalonada legível para o núcleo. `nether_port_bridge_house_3.nbt` (19×23×19) pode servir de entreposto menor. `piglin_outpost/piglin_outpost_tower_1.nbt` (26×24×26) aparece como recinto com muralhas, mas o fundo escuro e a altura da entrada exigem verificação de acesso. `piglin_outpost_outer_layer_1.nbt` (22×13×48) é uma faixa aberta de circulação, candidata à composição de margem, não um bastião completo. Em Luminous Nether 1.3.4, `piglinbank.nbt` (11×7×11) e `fungaltower1.nbt` (13×13×16) são candidatos secundários. A casa `mushroom_village_house_0.nbt` do Dungeons Arise (9×18×9) tem silhueta carmesim própria. Descartes: casas 1 e 2 do porto se usadas ao lado da 3 como repetição de linguagem e função, casa 11 do Dungeons Arise pela base de superfície verde.
- **Vistas:** prévias 3D em dois ângulos em `build/ilha-05-inferno-{0,1,2}.jpg` e `build/ilha-05-inferno-ampliada-1.jpg`. No QA visto do rio, enquadrar a chegada, entrada da feira e recinto de guarda e abrir um recipiente da rota. Referência de material e escala [Bastion Remnant](https://www.minecraft.net/en-us/article/bastion-remnant).

### Acervos consultados

Auditoria local dos oito acervos concluída. A pasta do autor tem 323 itens catalogados. `netherite-castl-apkx4jm4.nbt` tem 92×134×92 de blocos efetivos, torres azuis e papel de castelo monumental. Descartado por escala e função; permissão de redistribuição não verificada. A faixa de grade já exclui a margem do rio, por isso foi solicitada à principal uma implantação própria para as paradas. Sem escopo para modificar Java compartilhado. `tools/smp_island.py` rejeita a contagem do catálogo nesta base; o plano do reino, o caderno e a ordem foram usados diretamente.
