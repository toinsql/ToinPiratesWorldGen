# Ilha dos Pandas Vermelhos

## Escopo vigente · 19/12

- **Ilha** — Serra de outono (encaixe de estruturas e segredos).
- **Peças** — bordos, cabana única e dormitório.
- **Vistas** — serra, encosta, entrada e leito.
- **Prova de conclusão** — subir à cabana e alcançar o dormitório.

Salmoura · Lote 01 · Em teste, sem aceite visual. Marco único por seed.

[Plano 9.1](../../MASTER_PLAN.md#91-mar-de-salmoura) · [Notas e fotos](../REFERENCIAS.md) 20 · [Referência de composição](https://www.curseforge.com/minecraft/modpacks/path-of-the-ascended) · [Paisagens](../../qa/reports/QA_MONTANHAS.md)

O bosque outonal de RU cobre a serra ao fundo. Cabana de montanha CTOV em clareira. Conferir o acesso por terra, a leitura do telhado entre copas e a presença de pandas-vermelhos.

## Permissões do preset

- Bioma preferido `regions_unexplored:autumnal_maple_forest` e base de contingência `minecraft:plains`.
- Minérios permitidos — minecraft:iron_ore.
- Superfície — crittersandcompanions:red_panda, crittersandcompanions:shima_enaga, naturalist:deer.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:spider, alexsmobs:rocky_roller.

As listas indicam permissão. Confirmar os blocos, a fauna e os acessos em mundo descartável. [Seleção das peças](../ESTRUTURAS.md) e [resultados do lote](../../qa/reports/QA_SALMOURA.md).

[Revisão futura](../REPAGINACOES.md) · Rever visibilidade do abrigo entre as árvores e acesso à encosta.

## Carta 2 · Exploração

Localizar o abrigo e os acampamentos na floresta sem derrubar as árvores. Peças dos [acervos CTOV e Trek](../ESTRUTURAS.md), conforme o terreno. Verificar variação, acesso e iluminação.

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md) · Ainda sem aprovação. Conferir em 0, 2235 e −117 os encontros efetivos na superfície e em grutas, os pontos externos e a atividade. A lista de espécies permite o nascimento e não garante presença. Falta comparar descobertas com uma repetível do mesmo porte e demonstrar a meta de 5×.

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_dos_pandas_vermelhos.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas serra íngreme de bordos outonais laranja e vermelhos com afloramentos de granito, uma única cabana de montanha em clareira na encosta, pandas vermelhos pequenos de cauda listrada sobre troncos. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Abaixo mostrar caminho de acesso em pedra natural, panda vermelho em um galho baixo, telhado da cabana visto entre bordos. Sem pandas preto e branco.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

O lodge privado CTOV de 11 × 13 × 11 tem porta de bétula, duas fogueiras e duas camas altas. Sob a rotação de duas voltas de 90°, a célula de cama (3,5,6) fica em (+2,5,−1) relativo ao abrigo. Observar agachado um panda-vermelho na mata a partir de Y76. Marcas âmbar indicam a direção do abrigo sem remover a copa. A cama existente no andar de cima confirma a chegada. Seis bagas para comer na descida ou plantar para a volta. Mantidas as peças e pendente a revisão do encaixe da cabana.

### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

Conceito da principal consultado. A geração natural volta ao centro e os acampamentos repetidos saem. Procurar uma clareira na serra com até um bloco de diferença nas sondagens. Selecionar uma cabana CTOV e tentar rotações dentro do chunk após a mata. A pista do animal segue a posição do plano, a entrega procura cama cinza no andar efetivo em vez de uma cota fixa. A rejeição do único encaixe é registrada e reprova a seed.

- 19/12 · S11-1912-02B/C · ilha_dos_pandas_vermelhos · ik5b46rx · 2235 · Paleta de outono identificável do mar, mas solo em patamares sem pista, copa escura à noite e panorama sem fauna registrada. Falta a passagem elevada de madeira sobre água da referência. Procurar o modelo na ordem de fontes e comprovar habitats. Evidência em F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ik5b46rx (leve/screenshots, leve/island-maps, evidence). Pendente. Retestar apenas o que mudar.


### Histórico da entrega até d30ab7c · preservar o escopo vigente

### 19/12 · S11-1912-02D

A rodada ik5b46rx registrou Rejected maple lodge no chunk [278,258], Y95, giro 1. A amostra tinha 7.461 silt_dirt, 2.819 silt_grass_block e 354 silt_podzol. O teste do encaixe passa a aceitar expressamente os três blocos. A busca prioriza o flanco voltado ao mar, entre 45 e 160 blocos da borda e cota próxima de 90, sem substituir a vegetação. Confirmar cabana única, saída e dormitório na próxima geração.

- 19/12 · f8g6gtfz · seed 2235 · ilha_dos_pandas_vermelhos · [4 capturas](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/comparacoes/ilha_dos_pandas_vermelhos.jpg) · Cores de outono e encosta legíveis, cabana e dormitório sem comprovação visual. Localizar nos blocos salvos antes de mudar. Só corrigir ausência ou obstrução comprovada e conferir a entrada.

- Principal · 19/12 · f8g6gtfz · seed 2235 · ilha_dos_pandas_vermelhos · [900 chunks completos](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/maples.json) sem cama ou porta entre Y48 e 175. O alcance de 0,86 do raio excede a cobertura. Preservar cabana até localizar o ponto planejado. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-f8g6gtfz/evidence/gradle.log).

### 20/12 · FLASH-2012-02

Refúgio CTOV original de 11 × 13 × 11 e dormitório com duas camas preservados. A busca agora examina até 1000 candidatos de chunk na encosta sul e testa as colunas efetivas de apoio. A implantação é anterior à vegetação e protege os blocos e vãos internos. Cinco descobertas dos mods instalados: maple_camp (MVS acampamento 19 × 8 × 13), maple_well (poço de abeto), maple_shrine (Towns and Towers santuário de taiga), maple_cabin (cabana de taiga) e maple_watch (ruína de pedra 17 × 14 × 14). Fauna aceita os solos nativos silt_grass_block, silt_dirt e silt_podzol no nascimento dos pandas vermelhos. Conferir ponto FLASH02 maple lodge, as duas camas, caminho, cinco peças e fauna na encosta.

Fonte das novas peças: mods instalados primeiro (Moogs Voyager Structures 1.21.1, Towns and Towers 1.13.11 e Create LTAB 4.1.1, conforme tools/ilha02_flash_assets.py). Hash de cada NBT conferido com o catálogo local e 33 modelos inspecionados nos dois ângulos; prévias e medidas em F:/Minecraft/PiratesWorldGen/ilha-02-flash-build/build/flash-views-*.jpg e flash-assets-final.log, além de amor-alternativas.jpg. Extração privada apenas de estados de blocos, sem NBT de inventários ou entidade, sem ativar pools. A biblioteca do autor (755 arquivos) foi conferida recursivamente. Verificações Java e recursos no F: concluídas. Implantação no mundo, integridade e aprovação visual cabem à principal.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Bordos vermelhos e pandas ladrões. Eles escondem o que roubam dos navios.

- Desafio: Percorrer cantos da ilha 5. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `artifacts:scarf_of_invisibility`.
- Minérios: minecraft:iron_ore.
- Moradores na superfície: crittersandcompanions:red_panda, crittersandcompanions:shima_enaga, naturalist:deer, luminousworld:squirrel.
<!-- /motivo -->
