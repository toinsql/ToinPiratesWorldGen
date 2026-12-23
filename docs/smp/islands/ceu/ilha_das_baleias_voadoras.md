# Ilha das Baleias Voadoras · CI-2112-02

§9.7 e referência do autor pendente. Ocupação pontual de observação e ninho, sem cidade. Baía aérea com baleia adulta colossal e duas formas menores diferentes.

- **Peças:** `mb_whale_north` reconstruída com oito segmentos genuínos do mod Sky Whale Ship (body1/2, back1/2, front1/2, top1/2); `mb_whale_south` de whalelight + whalelightfront; `mb_whale_young` de whaleship + whaleshipfront. Conectores opostos do NBT determinam deslocamentos de 48 blocos, braços superiores deslocados x=22/y=48. Não são clones de uma aeronave. `mb_whale_sanctuary` contém ninho duplo, pavilhão, mirante com passarela aberta para observação e suprimentos.
- **Fontes:** mod `sky_whale_ship-neoforge-1.21.1.jar` (prévia da variante antiga 9d7499e0…; faltava a criatura inteira). Hybrid Aquatic `whale_fall_1` é ossada de fundo marinho, descartada. Nos oito acervos e Structure Pack não localizei santuário de baleia aérea. As consultas [Phantom](https://market.phantom-node.com/), [Minecraft Schematics](https://www.minecraft-schematics.com/), [Shulkr](https://www.shulkr.com/en/schematics), [Bloxelizer Airship](https://bloxelizer.com/schematics/category/vehicles/page/2) retornaram sobretudo veículos e plataformas comuns; não importados. Santuário próprio provisório em madeira clara, toldo e vegetação.
- **Percurso:** chegar no pavilhão e escolher mirante ou ninho; identificar e visitar diferentes baleias com transporte do céu. Voltar para coleta de suprimentos.
- **Prova:** confirmar no jogo a continuidade de cada montagem, altura, separação das três estruturas, ausência de pináculos genéricos cortando a silhueta e vista desobstruída do mirante. A principal/ilha-06 deve tratar o relevo em Java.

Ferramenta de ficha `tools/smp_island.py` executada para este ID e interrompida pela asserção global de 207 IDs do preset; usei REFERENCIAS.md, MASTER_PLAN §9.7/9.8 e preset diretamente. Prévia offline em F:/Minecraft/PiratesWorldGen/ilha-02-ceu-build/build/ci-previews. A aprovação visual no mundo permanece com a principal.

## 21/12 · CI-2112-02B · Referência definitiva

[Imagem do autor](../../references/conceitos/ilha_das_baleias_voadoras.jpg). Baleias vivas azul-marinho e ventres brancos, caudas abertas, nadadeiras largas; nenhuma embarcação ou moradia sobre elas. Descartei a montagem de oito partes de Sky Whale Ship **para esta composição** porque exibe construções sobre o corpo, e as pequenas variantes do mod são rochosas. Três esculturas próprias a partir da referência, de comprimentos distintos, formas, curvaturas de cauda e proporções de nadadeiras variadas, olhos e faixa ventral clara. O ninho de ovos grandes fica agora em árvore viva com copa e raízes, o pequeno mirante de madeira elevado fica separado. Peças nenhuma recria pináculos. O lago e as cachoeiras da ilha natural dependem da principal/ilha-06, pedido registrado. Prova: vista externa comparando as silhuetas, visitar mirante e ninho, verificar que não há estruturas nas costas das baleias.

## CI-2112-QA1 · correção em raio 95–125

Rodada whb54818 mostrou espigões do bioma lush e nenhuma baleia na câmera. Reposicionei a baleia adulta sobre a ilha (dx=-50 dz=-8 Y211, sem sobrepor a árvore), juvenil dx57/dz-65 Y201 e outra azul em dx123/dz60 Y210. A árvore com ninhos fica dx39/dz32 e o mirante fica dx-17/dz79, compatível com o menor raio nominal. Os corpos azuis independentes já estão na revisão, sem o antigo dirigível ou qualquer pináculo. Verificar vista aérea com altitude suficiente para incluir a baleia adulta inteira. Espigões lush e lago/água do terreno permanecem pedido para ilha-06.

## QA2 · parcial

_QA2_2 mostra o ninho e parte de uma baleia, mas a paisagem ainda tem espigões do bioma. 4d5e5bd já aproxima a adulta do centro; QA2 ainda usou dx125/dz-65/Y195. O worker não controla os espigões de lush, a principal e ilha-06 receberam a correção. A próxima vista deve incluir a baleia adulta em dx-50/dz-8/Y211 e o ninho.

<!-- motivo -->
## Motivo de existir · 22/12/2026

As baleias sobem para morrer mais perto da luz. Nenhuma arma funciona perto delas por acaso.

- Desafio: Passar a noite. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `alexsmobs:cachalot_whale_tooth`.
- Minérios: create:zinc_ore.
- Moradores na superfície: minecraft:allay, alexsmobs:cosmaw.
<!-- /motivo -->
