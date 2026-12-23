# Porto Celeste

## CI-2112-01 · Acabamento do Mar Claro

- **Ilha.** Vila de chegada da Cachoeira; quatro moradores; função portuária.
- **Peças.** Convés principal com praça de desembarque, dois braços de cais, guindaste, depósito, cabine de rota e dirigível atracado.
- **Vistas.** Travessia pela Cachoeira, perfil lateral do cais contra o vazio, passagem de uma pessoa entre porto, armazém e dirigível.
- **Prova de conclusão.** Chegar pela travessia, ler os destinos junto ao guindaste, escolher o cais, atravessar a passarela e abrir o depósito. Voltar para escolher outro rumo.
- **Referências.** [Airship Dock](https://chunkwright.com/airship-dock) para a leitura de carga por guindaste e acesso distinto da praça; [Sterculus Isle](https://www.planetminecraft.com/project/sterculus-isle-schematic/) para a relação cais, água e vazio.

A referência de acabamento do autor será `docs/smp/references/conceitos/porto_celeste.jpg`. O primeiro recorte é baseado no plano e no caderno enquanto ela não estiver disponível.

## Procedência das peças no protótipo

- `sky_porto_celeste` · Cais e guindaste de carpintaria própria no terreno + Heavenly Conqueror WDA, unido pelos quatro conectores originais. Caminho do convés provado em geometria.
- `claro_porto_deposito` · ct-overhaul-village.zip · `village/beach/jobsite/warehouse.nbt`.
- `claro_porto_tenda` · DungeonsArise · `merchant_campsite/merchant_campsite_tent_1.nbt`.

As quatro peças WDA se encaixaram sem corte do casco. O porto de Steampunk Sky City já traz a ilha e a vila inteira, e não permite manter a chegada central. O Airship 397 × 1 × 190 de Bloxelizer é achatado. O cais separado de madeira foi descartado porque deixava um vão entre porto e navio.

## CI-2112-01B · Revisão pelos conceitos do autor

[Conceito do autor](../../references/conceitos/porto_celeste.jpg)

O Heavenly Conqueror manteve o casco e a rampa, com envelope listrado branco e vermelho, amarras, terminal coberto e píer frontal de madeira e quartzo. O dirigível de Shulkr exige componentes Eureka e não substitui o casco WDA. [Dirigível examinado](https://www.shulkr.com/fr/schematics/1uhBAQdgZ68E/airship)

A verificação dos blocos confirmou as quatro posições de moradores e o caminho da praça ao convés. Conferir a chegada pela Cachoeira, a borda natural, o armazém e o navio na mesma vista das sakuras. Sinalização textual adiada pela principal.

## CI-2112-QA1 · Retorno da principal

Cais compacto de 126 × 70 × 126, terminal e navio listrado deslocados em direção à borda, com quatro posições de aldeões no patamar e acesso da praça até a ponta do cais e o convés. A aproximação passa por só um acesso estreito no lado de terra. Conferir a visão a partir da Cachoeira, o patamar em relação à borda e a silhueta a partir do lado do dirigível.

## CI-2112-QA2 · Berço lateral do Porto

Nas capturas da seed 2235, o envelope do Heavenly Conqueror sobrepunha a praça e o cais. O mesmo navio foi deslocado 39 blocos a leste e 39 ao norte no modelo, com envelope mais estreito e passarela ligada ao cais de tábuas ampliado. O cais principal para desembarque continua de frente para a borda e a praça mantém quatro pousos livres para moradores.

A conferência do NBT percorreu 8.024 posições ligadas da praça à ponta do cais e ao convés. Fonte WDA, guindaste, posição dos outros lotes e perfis do restante do lote foram preservados. A principal deve conferir no reteste do Porto a leitura simultânea da fachada, das tábuas e do navio a partir do lado do cais, a aproximação pela Cachoeira e os apoios visíveis no salvo.

## CI-2112-01D · Retorno do QA final

O navio permanece na posição aprovada junto à borda. Modelei um cais de tábuas mais largo, elevado de 0 a 12 blocos, com braços desde o armazém até a passarela do convés, lanterna e apoios na parte construída. Peça sky_porto_celeste, dx 43, dz 25. A malha confirmou 9.896 posições conectadas do armazém até a praça, o extremo elevado do cais e o convés. Conferir no salvo a visão por cima, a ligação dos degraus com o relevo e os quatro moradores.

<!-- motivo -->
## Motivo de existir · 22/12/2026

O primeiro porto do céu. Todo navio que voa aprende a pousar aqui.

- Desafio: Percorrer cantos da ilha 5. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `artifacts:cloud_in_a_bottle`.
- Minérios: createpropulsion:platinum_ore.
- Moradores na superfície: minecraft:chicken, minecraft:sheep, minecraft:allay.
<!-- /motivo -->
