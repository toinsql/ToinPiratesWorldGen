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
