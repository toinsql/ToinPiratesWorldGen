# Estaleiro das Nuvens · CI-2112-02

§9.7, fabricação de aeronaves e engenharia. Ocupação pontual técnica. Doca seca de 77×37×115, casco em construção, dois pórticos com correntes e ganchos, oficinas de madeira/cobre com bancadas, fornalha, bigornas e recipientes. A área central aberta permite caminhar ao redor da quilha pelos corredores laterais e trabalhar nas oficinas.

- **Fontes:** mod Sky Whale Ship possui veículos prontos, sem doca; Dungeons Arise Heavenly Challenger/Conqueror são setores jigsaw de aeronaves completas, sem estaleiro. Oito acervos: CTOV `jungle_tree/roads/airship.nbt` é veículo de 17×10×7, insuficiente. Structure Pack `happy-ghast-station.nbt` 12×13×30 (prévia b2474fbc…), estreito abrigo de madeira. [Phantom](https://market.phantom-node.com/), [Minecraft Schematics Airship Shipyard](https://www.minecraft-schematics.com/user/msummers/schematics/), [Shulkr](https://www.shulkr.com/en/schematics), [Bloxelizer Vehicles](https://bloxelizer.com/schematics/category/vehicles/page/2) consultados, sem importar; o modelo de Minecraft Schematics está ligado a aeronaves de guerra, sem confirmação de compatibilidade/liberdade de acesso. Referência visual de configuração do dique [Airship Drydock](https://www.planetminecraft.com/project/airship-drydock/).
- **Implantação:** peça própria `mb_cloud_dock` central, sapatas limitadas sob posições efetivas, 24 de profundidade. Chegada pelos corredores exteriores, escolher carpintaria ou ferragens, retirar materiais e fabricar na oficina, voltar para acoplar aeronave. A integração de aeronave móvel do Create é responsabilidade do motor e não está demonstrada.
- **Prova:** confirmar doca inteira, guindastes e acesso aos dois interiores, casco, pisos e bancadas em jogo, sem árvores dentro. Referência definitiva do autor pendente.

Ferramenta de ficha `tools/smp_island.py` executada para este ID e interrompida pela asserção global de 207 IDs do preset; usei REFERENCIAS.md, MASTER_PLAN §9.7/9.8 e preset diretamente. Prévia offline em F:/Minecraft/PiratesWorldGen/ilha-02-ceu-build/build/ci-previews. A aprovação visual no mundo permanece com a principal.

## 21/12 · CI-2112-02B · Referência definitiva

[Imagem do autor](../../references/conceitos/estaleiro_das_nuvens.jpg). Doca projetada para fora da encosta em madeira escura escorada, casco aberto de ripas, proa curva com voluta branca, guindastes de braço de madeira com caixas suspensas, telhado vermelho e oficina aberta à chegada. Substituí a doca central de cobre por cais cantilever com escoras, rampas, dois guindastes de madeira, casco em construção, carpintaria de teto vermelho e pilhas de madeira cortada. Modelo pousado em dz=108, com entrada para o interior da ilha por rampa; a borda se projeta em direção a z positivo. Principal deve comparar a posição na encosta e o casco com a imagem, verificar rampas, sapatas e bancadas. Nenhum mundo de usuário foi carregado.

## CI-2112-QA1 · correção em raio 95–125

Rodada whb54818 confirmou casco e guindaste da revisão 02A, faltavam oficina e posição à borda. A revisão 02B já acrescentou oficina de telhado vermelho de tijolos, guindastes de madeira e doca de tábuas escoradas. Após o raio reduzido, movi a âncora do cais a dz=55, com extensão aproximadamente até dz115, de modo que a parte externa fique suspensa e o centro ainda sobre terreno. Verificar rampas, bancadas e apoio.

## QA2 · correção de implantação já preparada

Base e30c6fb ainda contém dz=108 (excede o raio mínimo95); imagem _QA2_1 sem a doca. A versão posterior 4d5e5bd a move a dz=55. Nessa posição, mesmo no raio95 com o máximo ruído negativo do contorno (23+9), a margem interna é pelo menos 8 blocos. O limite radial de skyColumn é pelo menos 95×0,98 − 55 − 9 − 3 = 26,1 blocos. O topo continua maior que 100, satisfazendo a condição de chão em placeData. O modelo e a âncora devem sobreviver à redução de raio; a parte externa ainda projeta além da borda (z115). Reaproveitar a correção existente para o QA3.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Cascos de nuvem prensada. Os projetos do motor sem limite estão espalhados.

- Desafio: Coletar createpropulsion:platinum_ingot 6. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `create:precision_mechanism`.
- Minérios: minecraft:iron_ore, createpropulsion:platinum_ore.
- Moradores na superfície: minecraft:sheep, alexsmobs:potoo.
<!-- /motivo -->
