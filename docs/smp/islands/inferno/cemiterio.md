# Cemitério · `cemiterio`

## Entrega vigente · CI-2112-05B

A [referência climática do autor](../../references/conceitos/hell_cemiterio.jpg) orientou a seleção abaixo. O perfil usa exclusivamente estruturas prontas na distribuição comum do anel. A decisão de 12h20 retirou da ordem os conjuntos sob medida e as paradas dedicadas de margem. Os nomes das peças identificam sua função pretendida no terreno.

| Modelo | Origem e membro do arquivo | Dimensões | Motivo |
|---|---|---|---|
| `cemiterio_lapides` | Luminous Nether · `luminous_nether/graveyard` | 11×5×11 | Campo baixo de lápides |
| `cemiterio_santuario` | Luminous Nether · `luminous_nether/shrine1` | 11×8×11 | Santuário pequeno no chão de almas |
| `cemiterio_arco_de_almas` | Luminous Nether · `luminous_nether/ghostportal` | 8×7×9 | Arco inativo como marco |
| `cemiterio_mausoleu` | dungeons-and-taverns · `nova_structures/creeping_crypt/crypt_entry/creeping_crypit_entry_house` | 11×7×11 | Mausoléu de superfície com pórtico; entrada isolada do conjunto original |
| `cemiterio_costelas` | minecraft · `minecraft/nether_fossils/fossil_14` | 7×7×6 | Ossos expostos na cinza |
| `cemiterio_ruina_ossuario` | minecraft · `minecraft/ruined_portal/portal_9` | 10×8×9 | Ruína de obsidiana com o único recipiente do conjunto |

Conferência offline em dois ângulos em `build/ilha-05-entrega-cemiterio.jpg`. O NBT preserva a geometria dos modelos de origem e usa a sanitização compartilhada, com portais ativos removidos. Verificar no jogo integridade, contato dos apoios, entradas e recipientes previstos. Aprovação visual pendente da principal.

## Pesquisa inicial · CI-2112-05

- **Ilha:** ocupação funerária pontual em `luminous_nether:ash_forest`. A rota sai do embarcadouro através de luzes de alma, atravessa um campo de túmulos e permite escolher entre a cripta baixa e o santuário. As cinzas entre sepulturas e o bosque continuam visíveis. O saque deve ficar no interior da cripta para distinguir a visita da simples passagem pela margem.
- **Peças:** Luminous Nether 1.3.4 fornece `graveyard.nbt` (11×5×11), pátio de túmulos, e `shrine1.nbt` (11×8×11), santuário secundário. `ghostportal.nbt` (8×7×9) serve como arco-ruína de percurso se confirmado que não fica ativo. Dungeons and Taverns, `creeping_crypt/crypt_entry/creeping_crypit_entry_house.nbt` (11×7×11), é só a cobertura da entrada. Após combinar com uma câmara e escadaria compatíveis, precisa de dois níveis acessíveis. Descartes: `creeping_crypit_entry_house_2.nbt` e `trek:overworld/medium/graveyard`, com cobertura verde e linguagem de superfície. `graveyard2/22/23/24` e `shrine2/3/4` têm volumes muito próximos dos candidatos. Repeti-los não preenche a cota dos modelos.
- **Vistas:** inspeção em `build/ilha-05-inferno-{1,2}.jpg`, `build/ilha-05-inferno-ampliada-0.jpg` e `build/ilha-05-inferno-acervos.jpg`. Em jogo, enquadrar margem baixa e conjunto de lápides, olhar a escadaria de chegada e demonstrar o acesso à câmara. [Referência de ossos como marco de percurso](https://www.youtube.com/watch?v=x6_VdUKKUmM).

### Acervos consultados

Auditoria local dos oito acervos concluída. A pasta do autor tem 323 itens catalogados. `netherite-castl-apkx4jm4.nbt` tem 92×134×92 de blocos efetivos, torres azuis e papel de castelo monumental. Descartado por escala e função; permissão de redistribuição não verificada. A faixa de grade já exclui a margem do rio, por isso foi solicitada à principal uma implantação própria para as paradas. Sem escopo para modificar Java compartilhado. `tools/smp_island.py` rejeita a contagem do catálogo nesta base; o plano do reino, o caderno e a ordem foram usados diretamente.

### Pesquisa de fontes gratuitas para as lacunas

1. [Phantom Node · Bastion Style Tunnel](https://market.phantom-node.com/post/tunel-estilo-ba-70zhyhpk). Litematic 11×11×15, 1.21.10, segmento de túnel. Sem interior nem escala para cumprir as funções faltantes.
2. [Minecraft Schematics · Hades Vault](https://www.minecraft-schematics.com/schematic/16331/). Prisão gigante baseada em redstone, dependente da lógica que o empacotador não transporta. A [Blackstone Medieval Fortress](https://www.minecraft-schematics.com/schematic/32419/) é paga.
3. [Shulkr · Templo Del Mal](https://www.shulkr.com/en/schematics/HZaHa9rQkd8G/templo-del-mal?file=fWeWRMZsn4W3&view=3d). Prévia revela portal pagode com mandíbulas, função diferente de cripta ou prisão.
4. [Bloxelizer · Floating Nether Islands](https://bloxelizer.com/schematics/floating-nether-islands). Peça de terreno e masmorra flutuante de 210×125×184, escala fora da grade e restrição de redistribuição de modificações.

Nenhum schematic externo importado. Modelo de mod candidato continua vinculado ao JAR instalado.
