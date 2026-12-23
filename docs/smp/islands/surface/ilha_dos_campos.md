# Ilha dos Campos

## Escopo vigente · 19/12

- **Ilha** — Fazenda de abastecimento (vila ou destino com atividade central).
- **Peças** — celeiro, cevada, trigo, batata e irrigação.
- **Vistas** — talhões do mar, margens, celeiro e acesso.
- **Prova de conclusão** — chegar ao celeiro e demonstrar a colheita.

Salmoura · Lote 01 · Em teste, sem aceite visual. Marco único por seed.

[Plano 9.1](../../MASTER_PLAN.md#91-mar-de-salmoura) · [Notas e fotos](../REFERENCIAS.md) 23 · [Referência de composição](https://x.com/St0035) · [Paisagens](../../qa/reports/QA_MONTANHAS.md)

A cevada natural de RU enquadra a entrada do celeiro MVS. Do sul, os talhões irrigados levam às portas duplas. Colher trigo, batatas e cenouras. Verificar se o terreiro não enterra a entrada e se a transição com as encostas é caminhável.

## Permissões do preset

- Bioma preferido `regions_unexplored:barley_fields` e base de contingência `minecraft:plains`.
- Minérios permitidos — minecraft:iron_ore, minecraft:coal_ore.
- Superfície — minecraft:cow, minecraft:sheep, minecraft:chicken, naturalist:turkey, crittersandcompanions:ladybug.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:glow_squid, alexsmobs:cockroach.

As listas indicam permissão. Confirmar os blocos, a fauna e os acessos em mundo descartável. [Seleção das peças](../ESTRUTURAS.md) e [resultados do lote](../../qa/reports/QA_SALMOURA.md).

[Revisão futura](../REPAGINACOES.md) · Conferir se os terraços ainda parecem uma grade com bordas retas e se a fazenda oferece uma colheita que compensa a viagem.

## Carta 2 · Exploração

Galinheiros, apiários e cabanas prolongam a rota do celeiro pelas pastagens. Peças dos [acervos CTOV e Trek](../ESTRUTURAS.md), conforme o terreno. Verificar variação, acesso e iluminação.

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md) · Ainda sem aprovação. Conferir em 0, 2235 e −117 os encontros efetivos na superfície e em grutas, os pontos externos e a atividade. A lista de espécies permite o nascimento e não garante presença. Falta comparar descobertas com uma repetível do mesmo porte e demonstrar a meta de 5×.

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_dos_campos.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas campos gigantes de cevada ondulando em colinas, talhões de trigo e batata irrigados por canais estreitos com margens naturais, um celeiro agrícola de madeira com grandes portas duplas, feno e agricultores. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Chegada do sul. Abaixo, caminho por entre espigas à altura dos olhos rumo às portas abertas e vigas iluminadas do celeiro. Sem moinho.




### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

Conceito ilha_dos_campos.png. A lavoura abraça o celeiro em faixas, com uma borda irregular junto à cevada. Mantido o celeiro MVS privado de 15 × 10 × 18, portas duplas em X6–7, Z2 e 13. As faixas têm nove blocos entre centros de irrigação, deslocamento de até um por lado e patamar, e trigo predominante. Só plantar em terra ou grama livre na cota da fonte. Decidir entre vender trigo por tortas ou batatas por sementes de beterraba no balcão, guardar cenouras e replantar. Verificar lacunas onde vegetação ocupa a coluna da fonte. A implantação antiga do celeiro ainda precisa acompanhar a seed e o relevo.

Correção de f22_ynrn na seed 2235. Panorama, chão e mar mostram o terraço exposto. A amostra da principal encontrou 9.241 blocos de silt_grass_block e 21.998 de silt_dirt para apenas 22 de farmland. O filtro agora aceita os dois IDs do bioma e mantém a condição de ar sobre o solo antes de plantar, pavimentar ou iluminar. Conferir novamente a superfície útil e o abastecimento dos talhões.

### Principal · 19/12 · f22_ynrn · seed 2235

Talhões nus em grade. X −67 a 31, Z 4345 a 4439 e Y 69 a 82. Apenas 22 farmland contra 9.241 silt_grass_block e 21.998 silt_dirt. O filtro excluía o solo nativo. Falta destacar celeiro e cevada do convés. [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/galeria/salmoura-1912.html#ilha_dos_campos). Mapa parcial. Ângulo e luz não coincidem com a referência. Sem aprovação. Correção posterior em lxw4qqxc.

- 19/12 · S11-1912-02B/C · ilha_dos_campos · ik5b46rx · 2235 · Quatro fotos e mapa parcial 943/14720. Culturas voltaram, mas grade retangular se estende repetida até a encosta. Chegada sem celeiro nem horizonte de cevada. Faltam as bordas vivas e curvas de nível vistas em Campos de Trevo e Pequeninos. Variar talhões com a inclinação, escolher encosta voltada ao mar e preservar manchas naturais. Conferir a luz de acesso e a cevada. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.


### Histórico da entrega até d30ab7c · preservar o escopo vigente

### 19/12 · S11-1912-02D

Correção D após ik5b46rx. Redesenhar o contorno com duas escalas de ondulação e bolsões de vegetação mantidos por seed. O caminho central serpenteia com maior amplitude e a travessa tem comprimento reduzido. Fontes centrais de água permanecem nas cotas dos canteiros. Conferir talhões, transições e celeiro, cuja posição ainda deve ser revista.


### 19/12 · Ordem D · Fazenda costeira

A rodada ik5b46rx ainda mostrava a grade e escondia o celeiro na aproximação. Na carta 2 a implantação passa a usar o terreno do gerador sem a fundação retangular. O celeiro MVS preservado (15 × 10 × 18) procura uma faixa da encosta sul, testa o apoio e uma ligação de até 120 blocos ao leito com água. O balcão acompanha o celeiro. Talhões com fonte coberta e até três blocos de distância surgem somente nas células do mesmo nível, com ar e solo compatível, deixando toda a cevada e flora existentes. A carta anterior mantém o gerador antigo. Compilação no F: passou. A câmera e a leitura de balcão do QA da principal devem usar SmpFieldsCoast.plan(...), inclusive no diagnóstico de ausência. Aferir implantação, caminho, colheita e divergências.

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_campos · [4 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_dos_campos.jpg) · No coastal Campos barn. Panorama e costa sem núcleo agrícola. Rever busca de encosta com apoio e acesso. Conferir celeiro, cultivos e balcão.

### 20/12 · FLASH-2012-02

Preservar busca costeira 203182c e celeiro MVS 15 × 10 × 18, apoiado só sob suas células e protegido antes da flora. Estender as faixas de talhões em solo local por até 105 blocos no sentido da chegada e 72 blocos na largura, segundo ondulação e seed, mantendo vegetação e fontes cobertas. Seis descobertas rurais distintas fora da faixa agrícola: lavoura de trigo MVS 17 × 5 × 17, acampamento de cavalo, casa de fazenda Create LTAB, cercado de pastor, pequena lavoura Towns and Towers e poço de cobre. Conferir celeiro e balcão, plantio, seis peças e chegada.

Fonte das novas peças: mods instalados primeiro (Moogs Voyager Structures 1.21.1, Towns and Towers 1.13.11 e Create LTAB 4.1.1, conforme tools/ilha02_flash_assets.py). Hash de cada NBT conferido com o catálogo local e 33 modelos inspecionados nos dois ângulos; prévias e medidas em F:/Minecraft/PiratesWorldGen/ilha-02-flash-build/build/flash-views-*.jpg e flash-assets-final.log, além de amor-alternativas.jpg. Extração privada apenas de estados de blocos, sem NBT de inventários ou entidade, sem ativar pools. A biblioteca do autor (755 arquivos) foi conferida recursivamente. Verificações Java e recursos no F: concluídas. Implantação no mundo, integridade e aprovação visual cabem à principal.

<!-- motivo -->
## Motivo de existir · 22/12/2026

O celeiro do mar. Quem quer provisões para uma viagem longa planta e cria aqui.

- Desafio: Criar cow, sheep, chicken 4. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `artifacts:eternal_steak`.
- Minérios: minecraft:coal_ore, minecraft:iron_ore.
- Moradores na superfície: minecraft:cow, minecraft:sheep, minecraft:chicken, naturalist:turkey, crittersandcompanions:ladybug.
<!-- /motivo -->
