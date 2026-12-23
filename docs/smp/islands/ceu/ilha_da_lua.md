# Ilha da Lua · CI-2112-02

Caderno [1732](../../references/notebook/20261216_181732.jpg), nota 60, §9.7 do plano. Ocupação pontual científica dentro e fora da Lua, com espaço livre na câmara. O autor ainda deve fornecer a imagem de composição final.

- **Peças:** `mb_lunar_lab`, quatro alas abobadadas de laboratório com galerias, mesas, amostras minerais em vitrines, recipientes e iluminação. `mb_lunar_observatory`, sala de controle e radiotelescópio de 39 blocos de diâmetro na superfície. `mb_lunar_corridor` sinaliza o trajeto natural até a boca sul com balizas esparsas.
- **Implantação:** piso da cavidade Y=150 no commit 2701e3f de ilha-06, entrada sul com rotação 2 do laboratório, model Y=151; observatório dx=100/dz=-20, encaixe em solo. Caminhar pelo túnel sul até os expositores, escolher alas, extrair uma amostra ou coletar suprimentos e voltar ao observatório.
- **Fontes:** catálogo instalado: Create LTAB `the_bunker.nbt` (23×17×24, prévia em dois ângulos f6cc1a05…; caixa compacta de tijolo, inadequada para complexo lunar claro). Cataclysm ancient_factory é conjunto de setores de combate, não laboratório. Oito acervos: CTOV `observatory` desértico 7×20×10 e oasis 13×15×13, escalas e linguagem terrena inadequadas. Structure Pack: nenhuma base lunar nominal. Pesquisas [Phantom Lunar Home](https://market.phantom-node.com/post/hogar-lunar-k55qn0qj) (Bedrock 1.21.11, moradia suspensa), [Minecraft Schematics Space Ship Base](https://www.minecraft-schematics.com/schematic/4773/) (embarcação e não complexo interno), [Shulkr](https://www.shulkr.com/en/schematics), [Bloxelizer](https://bloxelizer.com/schematics/category/vehicles/page/2) (Death Star/veículos, tema preexistente inadequado). Nenhuma importação desses sites. Direção provisória a partir do caderno e laboratório panorâmico de ficção científica; o modelo próprio é ajustável ao conceito quando fornecido.
- **Prova de conclusão:** principal percorre acesso sul, todas as alas, minério e saques e captura a Lua vista do céu e de dentro. Solicitar que guardas internos não sejam todos gerados sobre a casca. Os altos do observatório podem exigir rota adicional após QA.

Ferramenta de ficha `tools/smp_island.py` executada para este ID e interrompida pela asserção global de 207 IDs do preset; usei REFERENCIAS.md, MASTER_PLAN §9.7/9.8 e preset diretamente. Prévia offline em F:/Minecraft/PiratesWorldGen/ilha-02-ceu-build/build/ci-previews. A aprovação visual no mundo permanece com a principal.

## 21/12 · CI-2112-02B · Referência definitiva

[Imagem do autor](../../references/conceitos/ilha_da_lua.jpg). A composição é uma esfera craterada com abertura frontal ampla revelando uma instalação industrial luminosa, um reator central em ciano, tanques, antena lateral e plataformas com escada. A fachada anterior de pequenas salas era insuficiente. Acrescentei a passarela de metal de 131 blocos, tanque à esquerda, reator envidraçado ciano com aros e condutos de cobre, escada frontal e movi o radiotelescópio para dentro da Lua (Y=151, x=106/dz=-15), sem retirar as quatro alas laboratoriais e balizas. A abertura da casca é responsabilidade do terreno, solicitação registrada à principal/ilha-06. A prova exige vista de fora com instalação visível e percurso de dentro. A fonte de referência específica é agora a imagem do autor.

## CI-2112-QA1 · correção em raio 110

Rodada whb54818 reprovou o exterior lunar na base 237b1d9 (a abertura não aparece e a câmera mostra o laboratório escuro). O radiotelescópio foi incorporado à passarela do complexo interior; o tanque mudou de lado, o conjunto fica centralizado e as balizas foram encurtadas a 49 blocos, centradas em dz=72. A câmera deve ver toda a esfera pelo exterior do recorte frontal, e visitar a cavidade iluminada. O novo raio não comporta o observatório separado em dx=106, retirado. O pedido de abertura larga permanece a cargo da principal/ilha-06.

## QA2 · interior parcial

_QA2_2 confirma laboratório iluminado parcial e mostra câmera de baixo/interior sem casca visível. O ajuste de raio e encaixe interno de 4d5e5bd não entrou nessa base. A esfera e crateras são do terreno; requer abertura larga para o sul e vista exterior acima/à frente da esfera, decisão pendente da principal/ilha-06. Não criar esfera duplicada no NBT.

## CI-2112-03C · Casca interna da Lua

O perfil passou para `ilha_03.json`. `mb_lunar_lab` (131 × 32 × 67) e `mb_lunar_corridor` (9 × 3 × 49) mantêm os modelos da ilha-02, as posições, a rotação e o piso do laboratório. A casca `lua_casca` (59 × 59 × 52) enquadra o reator e a escada no miolo. As quatro alas, o tanque e a antena ocupam a câmara da Lua de raio 110. A abertura do modelo está voltada para sul, com calcita nas bordas, depressões crateradas de andesito e pedra clara e pontos ciano no interior. O gerador ajusta a casca aos blocos existentes da biblioteca da ilha-02, incluindo a folga para circulação e para o reator.

A releitura do NBT confirmou a transferência de um único perfil, os modelos das duas bibliotecas e zero blocos da casca nas posições protegidas do laboratório. `SmpSkyHell.placeData` ainda bloqueia a sobreposição horizontal entre as duas peças. A parede sul da Lua exterior ainda precisa expor a câmara de frente. Os dois ajustes estão solicitados na caixa ilha-03.

**Prova em jogo após integração.** Fotografar primeiro a Lua de fora a sul, com a silhueta completa e a abertura iluminada, e depois em três quartos para ler a casca e as crateras. Seguir as balizas pelo piso Y=150 até a escada, passar sob a borda da casca sem salto no vazio e visitar as quatro alas, os suprimentos, o reator e a antena.

[Referência do autor](../../references/conceitos/ilha_da_lua.jpg) · [Prévia combinada da casca e do laboratório](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/lua-03c-comparacao.jpg>).

## CI-2112-03D · Conferência do QA5

- `mqdk-client-2j8ivply` mostra as alas e o reator iluminado no interior. A leitura do salvo de QA confirma uma faixa contínua de calcita em Y150 sob a chegada e a plataforma em Y151.
- O panorama da rodada expirou. A leitura dos blocos confirma linha de visão externa para o reator a partir do eixo sul em `dz=+115, Y160`.
- Manter `mb_lunar_lab` em `y=151/dz=0` e `mb_lunar_corridor` em `y=151/dz=72`. O terreno refeito pela principal está vigente e o perfil segue com as duas peças originais. [Capturas e mapa parcial do QA5](<F:/Minecraft/PiratesWorldGen/tmp/ilha-03-ceu-inferno-build/lua-qa5-recorte.jpg>).

<!-- motivo -->
## Motivo de existir · 22/12/2026

Um pedaço de lua com crateras ocas. A gravidade cansou de insistir.

- Desafio: Descer até a altura 151. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `alexsmobs:straddlite`.
- Minérios: minecraft:diamond_ore, minecraft:redstone_ore.
- Moradores na superfície: minecraft:enderman, alexsmobs:cosmaw.
<!-- /motivo -->
