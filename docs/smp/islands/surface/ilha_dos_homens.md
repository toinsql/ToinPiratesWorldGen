# Ilha dos Homens

## Escopo vigente · 19/12

- **Ilha** — Enseada de regata (vila ou destino com atividade central).
- **Peças** — navio, sete lotes, oficina naval e boias.
- **Vistas** — ancoragem, margem, serraria e pista.
- **Prova de conclusão** — entrar na oficina e percorrer a regata.

Salmoura · Carta 2 · Marco único · Em desenvolvimento, sem aceite.

Perfil `ilha_dos_homens` · [L670](../../MASTER_PLAN.md#L670) · [Índice das referências](../REFERENCIAS.md) · Anotação 71

## Composição e atividade

Correr de barco entre as boias da enseada e regressar à oficina naval. [Pesquisa de composição](https://www.planetminecraft.com/project/townlet-ale-smp-1-world-save/). A largada verde fica a sul do casco. Cruzar os quatro pares de boias seguintes em zigue-zague e voltar de barco. Comparar a linha do horizonte, profundidade e agrupamento da vegetação com as [seis imagens](../../qa/reports/QA_MONTANHAS.md).

Modelo de referência local `longship`. Fora do núcleo, procurar saw, fishing, sea_hut em terreno compatível. Modelos filtrados pela biblioteca privada [dos acervos](../ESTRUTURAS.md). Origem por peça em tools/smp_salmoura.py. Conferir apoios, portas, interiores, rotação e iluminação.

## Permissões

- Bioma regions_unexplored:grassland, alternativa minecraft:plains. Minérios — minecraft:iron_ore.
- Superfície — alexsmobs:seagull, naturalist:crab, minecraft:turtle, minecraft:dolphin.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:drowned, minecraft:glow_squid.
- Mesa de flechas com mão vazia — 12 `oak_log` → 1 `oak_boat` e 6 `string` → 1 `fishing_rod`.

## Verificação

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md). Verificar em 0, 2235 e −117. Pendente observar a costa, acesso ao destino, atividades e fauna em cada habitat, vegetação e todos os setores da ilha em 3D. Medir variedade real contra uma repetível semelhante para verificar a meta 5×.

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_dos_homens.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é povoada. Mostre apenas uma comunidade de carpinteiros navais e competidores de regata, oficina de barcos com serraria aberta, moradias com coberturas inspiradas em cascos, cabana de pesca, um navio longo de madeira e pequenas embarcações disputando corrida entre boias na enseada de encostas gramadas. Arquitetura própria em todas as fachadas, volumes e entradas variados, caminhos locais acompanhando o terreno, nada de vila genérica.Abaixo, enquadramento pela oficina de reparos aberta para o mar com as boias ao fundo.

### 19/12 · S11-1912-01B · implantação em revisão

Registrar a volta da enseada na oficina do cais.

A prova de SmpTrials já exige barco e passagem nos pares de boias. Guardar o melhor tempo da ilha por jogador e retornar com tábua de carvalho ao cortador da serraria saw do HARBOR, em (-38,2,12) relativamente à implantação atual. Primeiro registro rende um barco de carga por uma tábua. Os próximos atualizam a marca se houver melhora. A planta do porto continua provisória.

compileJava em lote passou. Pendente em mundo descartável pela principal — volta de barco, retorno ao cortador, entrega única e nova marca. Sem aceite.



### 19/12 · S11-1912-01B/C · Ligar a oficina da regata a sete lotes da costa

Substitui HARBOR. Navio privado longship 21 × 22 × 13 com 539 células, escadas, carvalho escuro e abeto. Oficina, cordoaria, pesca, cartografia, ferreiro e moradias do piloto e remadores no mod instalado T&T 1.13.11, old_growth_taiga_polish. Via de cascalho do conjunto e poste meadow_swiss. Inspeção em dois ângulos. Telhados altos de abeto, descartados salão e tendas nórdicas de porte e solo incompatíveis. Extrair apenas para uso local com tools/ilha_dos_homens.py sobre run, sem redistribuir os modelos. Confirmadas nove peças, bancada, cortador e camas no arquivo privado. A regata usa as boias e o cortador do lote real, com caminho de retorno buscado na margem. compileJava em lote passou. Conferir as oito implantações, calado, aproximação à margem, largada verde, zigue-zague, volta e registro, fachadas, interiores e acessos. Sem aprovação visual.

### 19/12 · S11-1912-01D · Sondar a água entre as boias da regata e na volta

A sequência da regata original continua com largada e quatro passagens. Em layout de rotas, testar deslocamentos costeiros e exigir água acima do fundo nas aberturas, nas ligações e no retorno. Boias e contador usam as mesmas cinco coordenadas registradas por ilha. Somente as posições efetivas das boias são desenhadas na água do chunk ativo. compileJava conjunto passou. Pendente confirmar o percurso, número de boias completas, retorno ao verde e oficina no mundo descartável.

### 19/12 · S11-1912-01D · Medir o fundo de cada trecho da regata

A sondagem de ruas usada antes devolve Y63 para todo leito abaixo de Y64. A regata agora consulta diretamente OCEAN_FLOOR_WG, mede aberturas e passagens e reutiliza leituras durante a escolha. O circuito permanece com cinco pares de boias. compileJava conjunto passou. Conferir traçado, embarque, retorno e oficina no cliente da principal.

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_homens · [Comparação](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/comparacoes/ilha_dos_homens.jpg) · Treze fotos. O barco está isolado da oficina. As casas no alto repetem a mesma silhueta de telhado e o desembarque não apresenta a regata. Diferenciar as fachadas por ofício e ligar o núcleo à enseada. Demonstrar as cinco passagens e retorno. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).

- Principal · 19/12 · ofn5fnog · seed 2235 · ilha_dos_homens · No salvo routes-ilha_dos_homens.log, água no lugar de três tapetes e dois vasos do longship. Conferir a cota no casco e o apoio dessas cinco posições antes de retestar. [Registro](file:///F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/mqdk-client-ofn5fnog/evidence/gradle.log).
