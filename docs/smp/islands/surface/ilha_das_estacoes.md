# Ilha das Estações

## Escopo vigente · 19/12

- **Ilha** — Quatro estações (encaixe de estruturas e segredos).
- **Peças** — quatro setores de vegetação, apiário, banca e piquenique.
- **Vistas** — transições de copa e clareira.
- **Prova de conclusão** — atravessar os quatro setores e acessar colmeia e barril.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_das_estacoes` · [L684](../../MASTER_PLAN.md#L684) · [Índice das referências](../REFERENCIAS.md) · Anotação 61

[1732](../../references/notebook/20261216_181732.jpg) Quatro estações na mesma ilha. Carvão, ferro e cobre anotados.

## Composição e atividade

Percorrer quatro setores sazonais e reunir culturas de climas distintos. [Pesquisa de composição](https://x.com/CoastlineCrew). Cruzar o centro e comparar as copas em quatro direções e a transição entre elas. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `picnic`. Fora do núcleo, procurar apiary, wood_camp, picnic em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma biomesoplenty:seasonal_forest, alternativa minecraft:plains. Minérios — minecraft:coal_ore, minecraft:iron_ore, minecraft:copper_ore.
- Superfície — minecraft:fox, minecraft:rabbit, naturalist:deer, naturalist:butterfly.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:glow_squid, minecraft:spider.
- Mesa de flechas com mão vazia — 12 `sweet_berries` → 12 `snowball` e 2 `pumpkin` → 8 `melon_slice`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.


### 18/12 · Salmoura · seed 2235 · avaliação aberta

Distinguir coníferas brancas, sakuras, campina e mata outonal. O barril do piquenique CTOV orienta a coleta com tesoura nas folhas, samambaias ou gramíneas dos quatro biomas. Escolher a ordem e voltar ao barril com a mão vazia por seis cenouras douradas. Preferir as transições naturais a uma praça dividida em quadrantes. Em g7cqe767 o gramado central e o espaço ao redor dos postos ainda parecem vazios. Falta jogar o ciclo da coleta.



Destinos e postos herdados nesta revisão, em ordem de função — picnic, apiary, wood_camp. Ver [procedências e restrições](../../qa/reports/QA_ESTRUTURAS.md#salmoura--18-de-dezembro--acesso-e-habitats). A reutilização de peças fora de vila de mod continua bloqueando o aceite.

Triagem das alternativas externas em ordem de consulta — [market.phantom-node.com](https://market.phantom-node.com/post/flower-farm-l29wtt20) · [minecraft-schematics.com](https://www.minecraft-schematics.com/schematic/16079/) · [shulkr.com](https://www.shulkr.com/es/schematics/YfkPMKy4Fdj7/pumpkin-melon-farms) · [bloxelizer.com](https://bloxelizer.com/schematics/macherberry-4x4-v1-1). Nenhum arquivo externo novo foi incorporado. Autoria, gratuidade, versão e licença não confirmadas para adoção. Manter a pesquisa de descobertas secundárias. A comparação de diversidade e a visita livre continuam abertas.

[Referência de composição para comparação](https://www.planetminecraft.com/project/four-seasons-2729088/).

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_das_estacoes.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas quatro setores climáticos contíguos no relevo de UMA ilha, primavera de flores claras, verão verde, outono de bordos alaranjados e inverno nevado, um apiário e uma pequena banca de colheitas sazonais em clareira de piquenique. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Acima elevar a câmera para deixar visíveis os quatro setores unidos por um vale sem divisórias. Abaixo, da banca, avistar a transição das árvores até o sopé nevado.




### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

Manter o percurso livre da página 1732 e o piquenique CTOV. A tesoura registra uma amostra por bioma real. Pétalas, verde, mel e neve identificam respectivamente sakuras, campina, floresta outonal e coníferas nevadas. A lista de regiões restantes permite escolher o próximo desvio. Repetir o bioma não emite nova marca. Ao fechar as quatro amostras, regressar ao barril e usar a mão vazia para retirar seis cenouras douradas e reiniciar. Sem mudança de peças. O gramado vazio de g7cqe767 continua em revisão.




### 19/12 · S11-1912-02B · ilha-02 · aguardando integração e QA

Conceito da principal consultado. A banca CTOV jungle/deco/stall_1 e o apiário plains/deco/beekeeper medem 3 × 4 × 3 e 3 × 3 × 3. Aproximar do piquenique 5 × 7 × 5 e de seu barril. Procurar duas clareiras em chunks distintos com centros de 14 a 39 blocos, preferindo o lado das sakuras para a colmeia. O bioma volta a decorar inclusive o centro. A transição ondulada dos quatro setores começa mais perto da toalha, com o apoio central limitado à largura de cinco blocos. Sem máscara de escavação nos postos sazonais.
