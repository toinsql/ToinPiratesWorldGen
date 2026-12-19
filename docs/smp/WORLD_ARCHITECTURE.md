# WORLD_ARCHITECTURE

**Geração natural obrigatória.** A direção visual é um mundo cinematográfico de piratas inspirado em One Piece, com silhuetas reconhecíveis do convés, paisagens em camadas e surpresas pelo caminho. Nunca repetir praças, mesmo que pertençam a mod. A exceção para peças de vila de mod não autoriza copiar o conjunto. Escolher entre TODAS as estruturas do modpack após inspeção 3D. Ruínas, placas apontando para vilas reais e mansões são exemplos, não um catálogo fechado. Respeitar a proibição de abandono na capital. Definir em dados a seleção e os critérios de terreno de cada ilha. Variar por seed, costa, vegetação, relevo, distâncias e acesso, sem coordenadas fixas. Em cada única deve aparecer uma ocorrência de cada estrutura escolhida. Procurar alternativas de posição até obter implantação válida. Reprovar qualquer ausência ou duplicata. Verificar no mundo, pois uma reserva ou um registro isolado não prova que a estrutura ficou inteira.

## 4. Fase 1 — Arquitetura geográfica do mundo

Primeiro será construída a infraestrutura completa das regiões. A produção em massa das ilhas começará depois que essa infraestrutura estiver validada.

### 4.1. Superfície

A organização seguirá o desenho do caderno.

```text
                  NORTE
        ╭──────────────────────╮
        │    POLO AMÉRICIO     │
        │   Azul muito escuro  │
        ├──────────────────────┤
        │                      │
        │       LARIMAR        │
        │     North Tear       │
        │                      │
        ├──────────────────────┤
        │       SALMOURA       │
        │      Brine Tear      │
        │          ◇           │
        │        ◇ ♜ ◇         │
        │          ◇           │
        ├──────────────────────┤
        │                      │
        │     HELIOTRÓPIO      │
        │      South Tear      │
        │                      │
        ├──────────────────────┤
        │    POLO SELÊNIO      │
        │    Verde profundo    │
        ╰──────────────────────╯
                   SUL
```

| Região | Identidade | Principal dificuldade |
|---|---|---|
| Salmoura | Tropical, comercial, acolhedora | Aprender a sobreviver e navegar |
| Larimar | Gelada, azul, instável, marítima | Frio, tempestades, gelo e montanhas |
| Heliotrópio | Verde, exuberante, perigosa e estranha | Veneno, anomalias, calor e criaturas |
| Américio | Polar, escura, silenciosa e ancestral | Sobrevivência extrema e escuridão |
| Selênio | Verde profundo, sobrenatural e corrompida | Mutação, ruínas e ameaças sobrenaturais |

Larimar e Heliotrópio serão caminhos intermediários paralelos. Cada um oferecerá tecnologias, recursos e desafios que incentivam a exploração do outro.

### 4.2. Escala ajustável

Criar um `WorldLayout` versionado contendo:

- Limites de cada mar.
- Espaçamento e resolução das células.
- Diâmetros mínimos e máximos.
- Margens de navegação.
- Densidade de ocupação.
- Posições reservadas.
- Escala das regiões celestes e infernais.
- Distâncias de segurança entre estruturas.

A primeira versão manterá os valores naturais atuais.

| Categoria | Diâmetro inicial sugerido |
|---|---:|
| Ilhas dos náufragos | 35–55 |
| Microilhas especiais | 20–120 |
| Salmoura natural | 250–500 |
| Mares externos naturais | 400–800 |
| Reino Central | 600–750 |
| Ilhas monumentais | 800–1.200, com reserva de espaço |
| Arquipélagos | Conjunto de ilhas dentro de uma área reservada |

Aumentos futuros deverão ser possíveis por configuração e geração de uma nova versão do mapa. Mundos existentes manterão sua versão geográfica para evitar cortes no terreno e destruição de construções.

---

## 5. Fase 2 — Céu, Inferno e travessia com Sable

Essa é a etapa de maior risco técnico do projeto. Será prototipada antes de produzir dezenas de ilhas.

### 5.1. Arquitetura de travessia

A preferência confirmada é evitar telas de carregamento e preservar a continuidade dos navios.

A solução principal será utilizar **regiões geográficas isoladas no mesmo `ServerLevel`**, com coordenadas locais e altitude virtual.

```text
                  CÉU
           Altitude virtual
             Y=2.048+
                 ↑
          Camada de nuvens
                 ↑
            SUPERFÍCIE
               Y=63
                 ↓
          Ilha do Vulcão
                 ↓
              INFERNO
           Mar de lava
```

Internamente, cada região possuirá um espaço reservado em X/Z, suficientemente distante das demais. A superfície continuará utilizando as coordenadas normais.

O céu e o inferno terão seus próprios cálculos de terreno, clima, iluminação, biomas, mapas e navegação.

A passagem deverá:

1. Detectar a entrada do navio na região de transição.
2. Preparar os chunks de destino de maneira assíncrona.
3. Utilizar nuvens, fumaça ou neblina como transição visual.
4. Transferir o corpo físico completo do Sable.
5. Preservar rotação, velocidade, passageiros, inventários e máquinas.
6. Reposicionar os jogadores relativamente ao convés.
7. Sincronizar os clientes.
8. Liberar os chunks temporariamente carregados.

A API instalada do Sable possui operações de teleporte do corpo físico e leitura das velocidades linear e angular. Isso oferece uma base para o protótipo.

Serão tratados explicitamente os navios compostos, máquinas conectadas, âncoras, passageiros em movimento e desconexões durante a passagem.

Caso o destino ainda não esteja disponível, o navio permanecerá em uma zona segura de transição. Falhas deverão produzir retorno seguro à origem, sem duplicar ou apagar o navio.

A alternativa com dimensões reais será mantida como contingência técnica. O [Create AeroPortals](https://www.curseforge.com/minecraft/mc-mods/create-aeroportals) oferece recursos relacionados à transferência de sublevels, mas não está instalado atualmente.

**Limitação importante:** a continuidade perfeita ainda precisa ser demonstrada em jogo. O plano não considera esse problema resolvido apenas pela existência da API.

### 5.2. Céu

O céu terá geração própria de ilhas flutuantes, com bases rochosas suspensas, nuvens sólidas, cascatas, cavernas internas, correntes de vento e espaços de navegação aérea.

| Mar | Característica |
|---|---|
| Mar Claro | Civilizações celestes, engenharia, mineração e aprendizado do voo |
| Mar Branco | Tempestades, energia, grandes reservas tecnológicas e travessias difíceis |
| Afrodite | Nuvens, líquidos celestes, resistência extrema, chefes e tesouros |

A distribuição seguirá o caderno, com Afrodite ao norte, Mar Branco no centro e Mar Claro ao sul.

Cada mar terá uma divindade rival e sua própria ilha com portão.

### 5.3. Primeira subida

Para impedir que o jogador precise de um barco voador antes de conseguir desbloqueá-lo, haverá uma rota inicial natural.

A Ilha da Cachoeira e o sistema de correntes ascendentes permitirão alcançar o Mar Claro utilizando uma embarcação preparada para a subida.

A primeira viagem será perigosa e parcialmente guiada. Depois de obter a tecnologia celeste, o jogador terá liberdade de voo.

### 5.4. Inferno

O Inferno será acessado pela Ilha do Vulcão, localizada em Heliotrópio.

Terá cinco regiões concêntricas horizontais.

```text
╭──────────────────────────────────────╮
│               LUXÚRIA                │
│   ╭──────────────────────────────╮   │
│   │          FLEGETONTE          │   │
│   │   ╭──────────────────────╮   │   │
│   │   │      CEMITÉRIO       │   │   │
│   │   │   ╭──────────────╮   │   │   │
│   │   │   │    LIMBO     │   │   │   │
│   │   │   │   ╭──────╮   │   │   │   │
│   │   │   │   │NÚCLEO│   │   │   │   │
│   │   │   │   ╰──────╯   │   │   │   │
│   │   │   ╰──────────────╯   │   │   │
│   │   ╰──────────────────────╯   │   │
│   ╰──────────────────────────────╯   │
╰──────────────────────────────────────╯
```

O mar de lava será contínuo. Existirão rotas navegáveis entre a extremidade e o núcleo.

| Anel | Biomas e ambientação | Conteúdo |
|---|---|---|
| Luxúria | Florestas carmesins, `infernal_holt`, `undergrowth` | Civilizações piglins, mercados, madeira e ouro infernal |
| Flegetonte | `erupting_inferno`, `blackstone_basin`, deltas de basalto | Gêiseres, rios de magma, blazes, striders e criaturas vulcânicas |
| Cemitério | Soul Sand Valley, `ash_forest`, ruínas | Fortalezas, túmulos, espíritos, esqueletos e rios de almas |
| Limbo | `withered_abyss`, `mycotoxic_undergrowth`, abismos | Escuridão, pontes, árvores mortas, crânios gigantes e netherite |
| Núcleo | `crystalline_chasm`, `redstone_abyss`, magma luminoso | Calor extremo, império infernal, chefe e Angel Piece |

Os biomas serão adaptados de Biomes O' Plenty, Regions Unexplored, Luminous Nether e Minecraft.

Os mobs de Alex's Mobs, Luminous Nether e Cataclysm serão distribuídos conforme o ambiente.

A travessia exigirá revestimento térmico e propulsão apropriada. A flutuação em lava deverá ser implementada e validada conjuntamente com a física naval, pois a implementação atual possui verificações específicas para água.

O portal vanilla do Nether e outras formas de contornar a progressão deverão ser controlados exclusivamente no preset SMP.

---

## 6. Fase 3 — Sistema universal de ilhas

Cada ilha terá uma definição própria. O sistema deixará de depender apenas da identidade do bioma para determinar seu conteúdo.

### Ocorrência e distância entre ilhas

- Cada marco com identidade própria ocupa uma posição exclusiva no mapa inteiro por seed. A Rosquinha e a Árvore da Vida são exemplos. O Reino Central é fixo. O grupo dos Náufragos reserva exatamente quatro praias.
- Ilhas definidas apenas por biomas dos mods são repetíveis. Cada perfil deve aparecer pelo menos duas vezes no mar permitido, com suas próprias listas explícitas de minérios, criaturas de superfície e criaturas de caverna. Lista vazia proíbe a origem local. Continuam livres o transporte, o processamento e o comércio.
- Reservar os marcos antes de preencher as vagas. Distribuir cópias por frequência e distância, evitando vizinhas iguais e considerando também o bioma usado por marcos próximos. Se faltar espaço para as ocorrências obrigatórias, apontar o mar e a capacidade.
- Validar em 100 seeds a contagem de cada identidade, as exceções fixas, a distância mínima observada entre cópias, a estabilidade da carta e as permissões locais. Conferir a geração real com o modpack em etapa separada.

### Componentes principais

| Componente | Responsabilidade |
|---|---|
| `WorldLayout` | Organização global das regiões |
| `IslandDefinition` | Identidade e regras individuais |
| `IslandPlacementPlanner` | Distribuição e reservas geográficas |
| `IslandTerrainProfile` | Relevo, litoral e formato |
| `IslandResourceProfile` | Minérios e materiais |
| `IslandPopulationProfile` | Fauna, inimigos e população |
| `IslandCaveProfile` | Cavernas independentes |
| `IslandStructureProfile` | Vilas, construções e dungeons |
| `IslandDifficulty` | Perigo e recompensa |
| `OceanRegionDefinition` | Biomas e fenômenos marítimos |
| `WorldProgressionData` | Estado persistente da temporada |

As definições serão carregadas por datapacks com validação por codecs e registros, seguindo a arquitetura de [registros do NeoForge](https://docs.neoforged.net/docs/1.21.1/concepts/registries/).

### Ficha individual de cada ilha

Cada uma deverá definir:

- Nome, identificação, inspiração e história ambiental.
- Mar permitido e raridade.
- Tamanho e formato.
- Biomas-base.
- Clima e vegetação.
- Blocos de superfície e de profundidade.
- Recursos permitidos.
- Recursos exclusivos.
- Mobs diurnos, noturnos, aquáticos e subterrâneos.
- Estruturas e civilização.
- Perigo ambiental.
- Tesouros e recompensas.
- Chefe ou desafio, quando existir.
- Motivo para retornar.
- Critérios de validação visual.

### Exemplo de definição

Uma Ilha dos Macacos poderá ter carvão, redstone e cobre, com árvores enormes, casas suspensas, bananas e macacos.

Ela não poderá gerar diamante, ouro, esmeralda, platina, mithril ou urânio.

A Ilha Real não terá minérios. Seu valor estará no comércio, nos serviços, nos segredos e nos tesouros.

A Ilha Radioativa oferecerá recursos industriais específicos, mas exigirá preparação ambiental para exploração.

---

## 10. Fase 7 — Formatos especiais e geração natural

A geração natural continuará sendo o padrão para todas as ilhas que não precisarem de uma silhueta específica.

### Formatos suportados

| Formato | Aplicação |
|---|---|
| Natural irregular | Maioria das ilhas |
| Arquipélago | Piratas, comércio e pequenas civilizações |
| Meia-lua | Portos protegidos |
| Anel | Rosquinha, lagoas e ilhas vulcânicas |
| Oval | Ilha do Ovo |
| Estrela | Magos e monumentos |
| Espiral | Redemoinhos |
| Caveira | Jaya |
| Violão | Ilha da Música |
| Mão | Ilha da Mão |
| Coco oco | Ilha Coco |
| Esfera oca | Lua |
| Invertida | Ilha de Cabeça para Baixo |
| Vertical | Torres e Escalada |
| Raízes gigantes | Árvore da Vida |
| Flutuante | Céu |
| Parcialmente submersa | Ruínas e fósseis |
| Móvel | Pequenas formações físicas |

Serão utilizadas funções matemáticas de distância, ruídos, máscaras e modelos construídos manualmente.

O Studio será utilizado como ferramenta auxiliar para retoques. O gerador deverá funcionar integralmente sem depender do navegador.

A Ilha Móvel será inicialmente uma pequena formação física, com limite de massa e quantidade de blocos. Ilhas continentais inteiras em movimento ficariam incompatíveis com a meta de desempenho.

---

## 11. Fase 8 — Biomas e cavernas independentes

A inspeção dos JARs encontrou 69 definições de bioma no Biomes O' Plenty, 78 no Regions Unexplored e 56 no Oh The Biomes We've Gone.

Essas definições serão a biblioteca inicial para a criação das ilhas.

### Exemplos de reaproveitamento

| Ilha | Base sugerida |
|---|---|
| Vulcão | BOP `volcano` e `volcanic_plains` |
| Macacos | BWG `tropical_rainforest` |
| Cobras | BOP `fungal_jungle` |
| Mangue | BWG `white_mangrove_marshes` |
| Campos | RU `barley_fields` |
| Japão | BWG `sakura_grove` |
| Halloween | BOP `pumpkin_patch` |
| Natal | BOP `snowy_coniferous_forest` |
| Iceberg | BWG `shattered_glacier` |
| Cactos | RU `saguaro_desert` |
| Velho Oeste | BWG `red_rock_valley` |
| Magos | BOP `mystic_grove` |
| Monocromática | BWG `pale_bog`, com ajustes |
| Tropical | BOP `tropics` |
| Venenosa | RU `fungal_fen` |
| Árvore Gigante | RU `redwoods` |
| Estações | BOP `seasonal_forest` combinado a outras bases |

### Sistema subterrâneo

As cavernas possuirão identidade própria, independentemente do bioma da superfície.

| Caverna | Origem | Aplicação |
|---|---|---|
| Magnética | Alex's Caves | Larimar e ilhas elétricas |
| Primordial | Alex's Caves | Jurássica e Little Garden |
| Tóxica | Alex's Caves | Radioativa |
| Doce | Alex's Caves | Ilha Doce |
| Abissal | Alex's Caves | Oceanos profundos |
| Sombria | Alex's Caves | Selênio e Castelo Negro |
| Bioshroom Caves | Regions Unexplored | Miragens e jardins gigantes |
| Prismachasm | Regions Unexplored | Opalina |
| Redstone Caves | Regions Unexplored | Elétrica |
| Scorching Caves | Regions Unexplored | Vulcão |
| Glowing Grotto | Biomes O' Plenty | Magos e florestas mágicas |
| Deep Dark | Minecraft | Warden |

Cada perfil controlará frequência, profundidade, largura, abertura para o oceano, aquíferos, recursos e população.

Mercadores na superfície não deverão provocar surgimento de comerciantes em cavernas. Monstros de cavernas tóxicas não deverão aparecer aleatoriamente na praça de uma cidade.

As populações serão selecionadas pela região, ilha, profundidade, luminosidade e condição ambiental.

---

## 12. Fase 9 — Biomas marítimos e exploração em alto-mar

Navegar precisa continuar interessante mesmo quando nenhuma ilha estiver visível.

O oceano será dividido em sub-regiões independentes dos cinco grandes mares, respeitando seu clima.

| Bioma marítimo | Efeito |
|---|---|
| Águas tranquilas | Navegação segura |
| Mar de Lama | Arrasto elevado e redução de velocidade |
| Mar Radioativo | Contaminação e corrosão progressiva do casco |
| Mar dos Fósseis | Esqueletos gigantes e arqueologia |
| Mar de Coral | Pesca, biodiversidade e águas rasas |
| Floresta de Algas | Vegetação submarina densa |
| Mar de Gelo | Icebergs e rotas estreitas |
| Mar da Névoa | Visibilidade limitada |
| Mar das Almas | Aparições e embarcações abandonadas |
| Mar do Trovão | Descargas e tempestades |
| Mar dos Redemoinhos | Correntes rotacionais |
| Mar de Petróleo | Extração e poluição |
| Mar das Cinzas | Baixa visibilidade e calor |
| Mar Cristalino | Alta visibilidade submarina |
| Mar Abissal | Trincheiras, pressão e criaturas profundas |
| Mar dos Gigantes | Baleias e criaturas colossais |
| Mar dos Naufrágios | Destroços, tesouros e armadilhas ambientais |
| Mar das Bolhas | Gêiseres e correntes verticais |
| Mar das Larvas | Superfície contaminada e criaturas do Castelo Negro |
| Mar Luminescente | Organismos bioluminescentes noturnos |
| Mar Morto | Silêncio, ausência de fauna e anomalias |
| Mar das Ilusões | Falsos horizontes e aparições |

Integrar Hybrid Aquatic, Aquaculture, Tide, Upgrade Aquatic, FTB Ocean Mobs, SeaLife, Alex's Mobs, Aquamirae, Sea Dwellers e Create Submarine.

Eventos como furacões, ondas anormais, tempestades e encontros especiais funcionarão próximos de jogadores ativos.

A chuva localizada, a neve permanente e as alterações de iluminação utilizarão efeitos regionais próprios. Evitar modificar o clima global para simular uma única ilha.

Os efeitos físicos serão enviados ao Sable Seas por uma interface ambiental compartilhada, com consultas locais e atualização limitada.

---

## 18. Fase 15 — Desempenho e segurança da geração

O mundo precisa suportar exploração simultânea por até nove jogadores viajando em direções completamente diferentes.

### Regras técnicas

- Resolver a definição da ilha uma vez por célula ou chunk.
- Utilizar caches limitados e invalidação controlada.
- Utilizar aleatoriedade local determinística.
- Nunca carregar chunks sincronamente em workers de geração.
- Nunca criar entidades diretamente em workers.
- Registrar estruturas e referências no chunk ativo.
- Preservar compatibilidade com `/locate` e advancements.
- Evitar varreduras globais de blocos ou entidades por tick.
- Gerar estruturas gigantes em partes distribuídas entre chunks.
- Calcular fenômenos marítimos apenas nas áreas relevantes.
- Manter regiões distantes descarregadas.
- Evitar manter todo o céu ou Inferno carregado.
- Garantir que o Studio não seja requisito para o servidor dedicado.

### Metas iniciais de desempenho

| Métrica | Meta |
|---|---|
| Jogadores simultâneos | 9 |
| TPS em exploração normal | Próximo de 20 |
| MSPT médio em navegação normal | Abaixo de 40 ms |
| MSPT em navegação estabilizada, percentil 95 | Abaixo de 50 ms |
| Deadlocks | Zero |
| Duplicações de navios | Zero |
| Perda de inventários em travessias | Zero |
| Crescimento contínuo de chunks carregados | Zero |
| Travessias consecutivas de validação | 100 por destino |

As metas serão medidas em servidor dedicado, registrando hardware, memória, distância de renderização e configurações. São critérios de aceitação propostos, ainda sem benchmark.

---


## Escala das ilhas e dos mares

O autor pediu somar **400 blocos a cada limite de diâmetro**. A carta 2 usa 1.000–1.400 nas comuns, 1.400–2.000 nas regionais e 2.000–2.900 nos grandes marcos. São diâmetros de referência. O relevo e a linha de praia variam. A escolha de engenharia foi aplicar 1.400 / 1.000 = 1,4 a cada dimensão da proposta de 54.000, conservando a proporção entre as faixas. O incremento absoluto das ilhas não dá uma razão única.

| Mar | Carta 1 em X × Z | Carta 2 em X × Z | Limites Z da carta 2 |
|---|---|---|---|
| Américio | 30.000 × 2.000 | 75.600 × 10.500 | −37.800 a −27.300 |
| Larimar | 30.000 × 11.000 | 75.600 × 21.000 | −27.300 a −6.300 |
| Salmoura | 30.000 × 4.000 | 75.600 × 12.600 | −6.300 a 6.300 |
| Heliotrópio | 30.000 × 11.000 | 75.600 × 21.000 | 6.300 a 27.300 |
| Selênio | 30.000 × 2.000 | 75.600 × 10.500 | 27.300 a 37.800 |

Medidas entre limites, sem somar um bloco pelos extremos. A carta delimita a distribuição, sem impor fronteiras físicas. A versão 1 usa passos de 1.500 e 2.250 e diâmetros de 250–500 em Salmoura (até 440 nas linhas laterais), 400–800 nos demais mares da superfície, 240–480 no céu e 380–760 nos anéis. Sem layout_version no codec, conservar essa distribuição.

Na versão 2, as células de 750 continuam servindo de índice. Passo de 4.410, deslocamento de até 95 por eixo. Salmoura reserva 17 × 3 posições menos o centro, totalizando as 50 vagas necessárias. Mares intermediários têm 68 vagas cada e polos 34. Duas vizinhas máximas alinhadas ficam com pelo menos 4.410 − 190 − 2.900 − 300 = 1.020 blocos entre os limites de busca. Conferir navegação real à parte. Exceções de implementação a revisar com o autor incluem o conjunto de partida já testado (Reino de referência 680, praias 48), Preguiça de um bloco, Móvel de 90 e Coco e Queijo adiados. Reavaliar o Reino junto da distância de 650 às jangadas antes de ampliar seu terreno.

Céu e Inferno passam de X ±60.000 para ±96.000. No céu a distância entre centros extremos de cada mar passa de 13.500 × 4.500 para 26.460 × 8.820, com a mesma malha de sete por três centros e divisores em Z ±8.820. Cada faixa radial infernal passa de 3.000 a 7.560. Do centro para fora, Núcleo, Limbo, Cemitério, Flegetonte e Luxúria. As regiões externas continuam além da carta. Validar as passagens navais novamente antes de liberar rotas.

Manter os modelos no tamanho original e distribuir destinos no interior e nas bordas. Combinar habitats e atividades com as estruturas. Usar mapa para visão geral e capturas próximas para vistoria. Distinguir projeção, mundo gerado e teste de jogabilidade.

## Cartas novas de 18/12 · antiga corte

O catálogo salvo diferencia a Dominada pelo campo shape igual a fallen_kingdom. Na carta 2 o sorteio reserva uma das seis vagas extremas de Salmoura antes de distribuir as demais ilhas. Com o deslocamento de até 95 blocos, |x| fica entre 35.185 e 35.375. Os perfis naturais antigos continuam nos tipos −31 e −32 de legacy_courts.json. Não migre o catálogo de um save existente. Os dois reinos regionais são únicos e têm raios nominais de 1.000 a 1.450 blocos.
