# Flegetonte · `flegetonte`

## Entrega vigente · CI-2112-05B

A [referência climática do autor](../../references/conceitos/hell_flegetonte.jpg) orientou a seleção abaixo. O perfil usa exclusivamente estruturas prontas na distribuição comum do anel. A decisão de 12h20 retirou da ordem os conjuntos sob medida e as paradas dedicadas de margem. Os nomes das peças identificam sua função pretendida no terreno.

| Modelo | Origem e membro do arquivo | Dimensões | Motivo |
|---|---|---|---|
| `flegetonte_forja` | L_Ender's Cataclysm · `cataclysm/soulblacksmith` | 38×44×34 | Fachada industrial escura com acesso sob torre |
| `flegetonte_guindaste` | L_Ender's Cataclysm · `cataclysm/soulblacksmith2` | 42×37×28 | Guindaste e piso aberto sobre a lava |
| `flegetonte_torre_fundicao` | L_Ender's Cataclysm · `cataclysm/soul_black_smith_4` | 27×33×27 | Marco vertical de fundição |
| `flegetonte_arcos` | DungeonsArise · `dungeons_arise/foundry/foundry_passage_0_stairway_exterior` | 13×16×13 | Entrada por arcos com degraus |
| `flegetonte_casa_de_forno` | DungeonsArise · `dungeons_arise/foundry/foundry_corridor_lava_pit_0` | 31×31×31 | Câmara industrial rara com dois recipientes. Conferir o acesso da plataforma e o contato com a encosta no QA |
| `flegetonte_fortim` | dungeons-and-taverns · `minecraft/nether_fortress/bridge/nether_fortress_bridge_arena_roofed` | 17×13×17 | Fortim coberto de tijolos do Nether |

Conferência offline em dois ângulos em `build/ilha-05-entrega-flegetonte.jpg`. O NBT preserva a geometria dos modelos de origem e usa a sanitização compartilhada, com portais ativos removidos. Verificar no jogo integridade, contato dos apoios, entradas e recipientes previstos. Aprovação visual pendente da principal.

## Pesquisa inicial · CI-2112-05

- **Ilha:** ocupação pontual em `biomesoplenty:erupting_inferno`. A chegada cruza colunas de basalto e revela chaminés ou guindastes contra a lava. Do posto, a escolha é subir ao mirante ou seguir a forja e recuar para a margem após explorar. Conferir blazes locais, degraus e acesso seguro aos postos.
- **Peças:** no Cataclysm 3.33, `soulblacksmith.nbt` (38×44×34) traz forja escura com entrada alta e `soulblacksmith2.nbt` (42×37×28) oferece silhueta aberta de guindaste. `soul_black_smith_4.nbt` (27×33×27) é candidata a torre industrial, com exame de fechamento na emenda. No Dungeons Arise, `foundry_passage_0_stairway_exterior.nbt` (13×16×13) serve de início de percurso e `foundry_crossing_start_0.nbt` (31×48×31) expõe níveis internos, exigindo acabamento nas conexões. Em Trek, `nether/common/nether_pillar.nbt` (17×18×14 de blocos efetivos) serve de sinal isolado, sem contar como instalação jogável. Descartes: `foundry_corridor_gear_0.nbt` é um componente 23×13×2. Os corredores de lava, escadaria e passagens têm laterais cegas para montagem interna. `arena_1..4` e `small_arena_1..3` de Dungeons and Taverns mantêm a mesma caixa aparente. Não usar partes da Burning Arena.
- **Vistas:** prévias em `build/ilha-05-inferno-ampliada-{0,1}.jpg` e `build/ilha-05-inferno-acervos.jpg`. Em jogo a principal precisa ver a escada desde a margem, entrar na forja e distinguir sua silhueta das fortificações. [Referência de pilares de basalto](https://www.youtube.com/watch?v=EpEXdaiqY7o).

### Acervos consultados

Auditoria local dos oito acervos concluída. A pasta do autor tem 323 itens catalogados. `netherite-castl-apkx4jm4.nbt` tem 92×134×92 de blocos efetivos, torres azuis e papel de castelo monumental. Descartado por escala e função; permissão de redistribuição não verificada. A faixa de grade já exclui a margem do rio, por isso foi solicitada à principal uma implantação própria para as paradas. Sem escopo para modificar Java compartilhado. `tools/smp_island.py` rejeita a contagem do catálogo nesta base; o plano do reino, o caderno e a ordem foram usados diretamente.
