# Limbo · `limbo`

## Entrega vigente · CI-2112-05B

A [referência climática do autor](../../references/conceitos/hell_limbo.jpg) orientou a seleção abaixo. O perfil usa exclusivamente estruturas prontas na distribuição comum do anel. A decisão de 12h20 retirou da ordem os conjuntos sob medida e as paradas dedicadas de margem. Os nomes das peças identificam sua função pretendida no terreno.

| Modelo | Origem e membro do arquivo | Dimensões | Motivo |
|---|---|---|---|
| `limbo_carceres` | Luminous Nether · `luminous_nether/jail1` | 11×6×11 | Celas pequenas com barras |
| `limbo_torre_abismo` | Explorify · `explorify/bastion_spiral/tower/whole` | 13×48×13 | Torre vertical de pedra escura |
| `limbo_ponte_vultos` | Explorify · `explorify/bastion_spiral/bridge/long` | 7×13×33 | Passagem estreita de bastião, em terreno compatível |
| `limbo_galeria` | dungeons-and-taverns · `minecraft/nether_fortress/bridge/nether_fortress_bridge_roofed` | 13×13×43 | Galeria longa com acesso central |
| `limbo_cofre` | minecraft · `minecraft/bastion/treasure/bases/centers/center_0` | 7×6×8 | Cache raro de bastião com baú e chance de detritos ancestrais |
| `limbo_camara` | minecraft · `minecraft/bastion/treasure/extensions/fire_room` | 10×10×10 | Câmara de pedra escura com volume próprio |

Conferência offline em dois ângulos em `build/ilha-05-entrega-limbo.jpg`. O NBT preserva a geometria dos modelos de origem e usa a sanitização compartilhada, com portais ativos removidos. Verificar no jogo integridade, contato dos apoios, entradas e recipientes previstos. Aprovação visual pendente da principal.

## Pesquisa inicial · CI-2112-05

- **Ilha:** ocupação em ruínas de `biomesoplenty:withered_abyss`. Da margem, um crânio e um vão atravessável dão a direção. A vigia conduz à prisão ou ao acesso mais arriscado ao cofre ancestral. O jogador deve conseguir sair retornando pelo mesmo caminho e recolher `ancient_debris` após a descoberta. Relacionar crânio, abismo e ponte com [foto 1656](../../references/notebook/20261216_181656.jpg) e a imagem oficial.
- **Peças:** `jail1.nbt` do Luminous Nether (11×6×11) tem leitura de posto prisional baixo. As variantes 2–4 repetem a composição. Em Explorify, `bastion_spiral/tower/whole.nbt` (13×48×13) desenha um marco estreito e alto; falta conferir a entrada e os pontos de conexão. `bastion_spiral/bridge/long.nbt` (7×13×33), passarela coberta, é candidata para um vão lateral, fora do canal livre do Rio Reto. Dungeons and Taverns, `nether_fortress_bridge_arena_roofed.nbt` (17×13×17), mostra volume fechado; falta acesso funcional para ser um cofre. A tetraplicação das torres A–D foi descartada pelas vistas quase idênticas. `frosted_prison_top_6.nbt` do Cataclysm é recorte de gelo, sem base ou prisão utilizável.
- **Vistas:** prévias em `build/ilha-05-inferno-{0,2}.jpg`, `build/ilha-05-inferno-ampliada-{0,1}.jpg` e `build/ilha-05-inferno-acervos.jpg`. Em jogo, conferir fundações sob o vão, acesso às celas e ao cofre, origem dos saques e presença de detritos ancestrais. [Referência de contraste da fortificação escura](https://minecrafttools.wiki/guides/nether-base-build).

### Acervos consultados

Auditoria local dos oito acervos concluída. A pasta do autor tem 323 itens catalogados. `netherite-castl-apkx4jm4.nbt` tem 92×134×92 de blocos efetivos, torres azuis e papel de castelo monumental. Descartado por escala e função; permissão de redistribuição não verificada. A faixa de grade já exclui a margem do rio, por isso foi solicitada à principal uma implantação própria para as paradas. Sem escopo para modificar Java compartilhado. `tools/smp_island.py` rejeita a contagem do catálogo nesta base; o plano do reino, o caderno e a ordem foram usados diretamente.

### Pesquisa de fontes gratuitas para as lacunas

1. [Phantom Node · Bastion Style Tunnel](https://market.phantom-node.com/post/tunel-estilo-ba-70zhyhpk). Litematic 11×11×15, 1.21.10, segmento de túnel. Sem interior nem escala para cumprir as funções faltantes.
2. [Minecraft Schematics · Hades Vault](https://www.minecraft-schematics.com/schematic/16331/). Prisão gigante baseada em redstone, dependente da lógica que o empacotador não transporta. A [Blackstone Medieval Fortress](https://www.minecraft-schematics.com/schematic/32419/) é paga.
3. [Shulkr · Templo Del Mal](https://www.shulkr.com/en/schematics/HZaHa9rQkd8G/templo-del-mal?file=fWeWRMZsn4W3&view=3d). Prévia revela portal pagode com mandíbulas, função diferente de cripta ou prisão.
4. [Bloxelizer · Floating Nether Islands](https://bloxelizer.com/schematics/floating-nether-islands). Peça de terreno e masmorra flutuante de 210×125×184, escala fora da grade e restrição de redistribuição de modificações.

Nenhum schematic externo importado. Modelo de mod candidato continua vinculado ao JAR instalado.
