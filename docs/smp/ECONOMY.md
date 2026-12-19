# ECONOMY

## Mercado do cais leste · etapa 09

Por decisão do autor, adiar os serviços bancários e do estaleiro. A proposta de longo prazo abaixo preserva a função dos distritos. O balcão atual usa escambo individual e a tela de trocas do jogo. Não exige NPC, saldo ou moeda. Os preços iniciais são de teste e a lista de ofertas fica em SmpMarket.provisions(). A fase 18 ainda deve medir abundância, custos e receitas alternativas.

| Entrega | Recebe |
|---|---|
| 4 bacalhaus crus | 3 pães |
| 3 salmões crus | 5 batatas assadas |
| 9 trigos | 4 bacalhaus assados |
| 8 canas-de-açúcar | 4 tochas |
| 4 troncos de carvalho | 3 linhas |

As ofertas são contínuas. Nenhum produto da lista é aceito diretamente como pagamento. Conferir [teste e limitações](qa/reports/QA_REINO.md).

## 7. Fase 4 — Distribuição de recursos e progressão

### 7.1. Exclusividade real

As permissões serão aplicadas a todas as fontes relevantes.

- Geração vanilla e modificada de minérios.
- Veios grandes e depósitos especiais.
- Minérios adicionados por modificadores de bioma.
- Blocos substitutos de minérios de outros mods.
- Baús, pesca, recompensas e drops.
- Comércio de NPCs.
- Processamento industrial e receitas alternativas.
- Estruturas que usam materiais valiosos como decoração.

A inspeção já confirmou que Create Propulsion possui geração de platina associada a biomas do Overworld e Iron's Spells possui geração global de mithril.

Essas regras precisarão ser compatibilizadas utilizando os mecanismos de [modificadores de biomas do NeoForge](https://docs.neoforged.net/docs/1.21.1/worldgen/biomemodifier/), filtros locais e geração controlada pelo preset.

Evitar a solução pesada de gerar todos os minérios e posteriormente percorrer o mundo inteiro para apagá-los.

### 7.2. Matriz inicial de recursos

| Região | Recursos característicos | Exclusividade proposta |
|---|---|---|
| Salmoura | Ferro, carvão, cobre, agricultura, sal | Sal marinho especial e fibras navais iniciais |
| Larimar | Zinco, gelo, ferro, magnetismo | Cristal criogênico |
| Heliotrópio | Petróleo, vegetação rara, ouro localizado | Urânio natural e resina tropical |
| Américio | Diamantes, gelo profundo, relíquias | Núcleo de geada |
| Selênio | Magia, corrupção e minerais raros | Mithril natural |
| Mar Claro | Minérios leves e tecnologia aérea | Platina natural |
| Mar Branco | Energia, cristais de pressão | Condensado de tempestade |
| Afrodite | Líquidos, materiais resistentes | Essência Omni |
| Luxúria | Ouro infernal, quartzo, madeira | Liga piglin |
| Flegetonte | Magma, blaze e combustível | Catalisador vulcânico |
| Cemitério | Ossos, almas e cinzas | Essência espectral |
| Limbo | Detritos ancestrais | Netherite natural |
| Núcleo | Materiais térmicos superiores | Coração infernal |

Os nomes de recursos originais são propostas de design e precisarão ser registrados caso ainda não existam.

As pessoas poderão transportar, vender, comprar e processar todos esses recursos depois que forem obtidos legitimamente.

### 7.3. Dificuldade por distância

A distância será calculada a partir do centro lógico de cada região.

Na superfície, o perigo crescerá com a distância radial, independentemente do mar.

```text
Perigo final =
    dificuldade regional
    + dificuldade por distância
    + perigo específico da ilha
    + modificadores ambientais
```

A distância será normalizada conforme o tamanho configurado do mapa, permitindo futuras expansões.

| Distância inicial | Experiência pretendida |
|---|---|
| 0–2.000 | Aprendizado e abastecimento |
| 2.000–5.000 | Primeiras expedições |
| 5.000–9.000 | Exploração intermediária |
| 9.000–13.000 | Expedições exigentes |
| 13.000–17.000 | Regiões extremas |
| Acima de 17.000 | Descobertas lendárias |

Nos anéis infernais, a progressão será invertida e aumentará em direção ao núcleo.

A dificuldade alterará composição de encontros, perigos ambientais, raridade das estruturas, qualidade de recompensas e comportamento dos inimigos. Evitar multiplicadores excessivos de vida.

Uma ilha distante de Salmoura poderá superar em dificuldade uma ilha inicial de Larimar.

### 7.4. Economia para nove jogadores

Para evitar que uma única tripulação esgote o servidor:

- Recursos essenciais terão pelo menos três fontes geograficamente independentes.
- Recursos regionais importantes terão pelo menos duas ilhas produtoras, quando a geografia permitir.
- Chefes poderão oferecer recompensas repetíveis com limites.
- Exploração inédita continuará oferecendo os melhores tesouros.
- Contratos, pesca e comércio garantirão alternativas econômicas.
- Regeneração futura de recursos preservará construções e áreas reivindicadas.

As Angel Pieces continuarão sendo exceções únicas.

---

## 8. Fase 5 — Ilha Central e início do jogador

### 8.1. Reino Central

A Ilha Central será o coração econômico e social do SMP.

Nome provisório sugerido: **Reino de Porto Real**.

```text
                    Ilha Norte
                        🌴
                         │
                Porto da Coroa
                         │
              ╭───────────────╮
              │    Castelo    │
              │               │
 Ilha Oeste ──│ Banco   Praça │── Ilha Leste
      🌴      │               │      🌴
              │ Mercado Docas │
              ╰───────────────╯
                         │
                    Estaleiro
                         │
                        🌴
                     Ilha Sul
```

O centro lógico estará em X=0 e Z=0, com as quatro ilhas iniciais em posições cardeais, aproximadamente 650 blocos do centro.

A implantação respeitará a distância da costa do reino e os corredores dos navios.

### Distritos

| Distrito | Função |
|---|---|
| Castelo | Governo, tesouro, eventos e lore |
| Praça Central | Lobby, encontros e anúncios |
| Banco | Depósitos, saques e proteção de dinheiro |
| Mercado | Comércio de recursos e produtos |
| Porto | Atracação e chegada de jogadores |
| Estaleiro | Reparos e aquisição de projetos |
| Doca seca | Construção naval |
| Taverna | Contratos, rumores e recrutamento |
| Cartografia | Mapas e informações de ilhas |
| Quartel | Marinha, recompensas e prisões futuras |
| Biblioteca | Registros históricos |
| Bairro residencial | Casas e futuros cidadãos |
| Mercado de jogadores | Lojas e leilões futuros |
| Farol | Orientação visual a grande distância |

A ilha terá ruas conectadas, caminhos internos, muralhas, jardins, telhados variados, construções com interiores e uma silhueta reconhecível a partir do mar.

O centro terá proteção contra PvP, destruição e geração natural de monstros. Não haverá mineração lucrativa.

Os cidadãos personalizados serão adicionados posteriormente, conforme solicitado.

### Construção do reino

Investigar construções compatíveis em:

- [Phantom Node Marketplace](https://market.phantom-node.com/explore?q=lobby)
- [Minecraft Schematics](https://www.minecraft-schematics.com)
- [Shulkr](https://www.shulkr.com/en) e [Bloxelizer](https://bloxelizer.com/schematics)

Selecionar somente construções com licença compatível, registrar autoria e verificar todos os blocos utilizados.

Caso nenhuma corresponda ao estilo desejado, construir um reino modular original utilizando estruturas NBT, peças arquitetônicas e geração de ruas.

### 8.2. As quatro ilhas iniciais

Todas terão:

- Areia.
- Palmeiras.
- Pequenas variações naturais na costa.
- Uma jangada quebrada previamente montada.
- Física ativa do Sable.
- Ausência de velas.
- Ausência de minérios e monstros.
- Visibilidade do Reino Central.

Uma pequena cabana poderá ser acrescentada posteriormente para o prólogo.

O jogador será distribuído entre as quatro ilhas por um sistema persistente que equilibre a população.

A jangada utilizará a montagem real do `SubLevelAssemblyHelper` do Sable, depois da geração do chunk e na thread do servidor.

Ela deverá possuir flutuação e movimentação inicial por remo. O pacote instalado contém `create_high_seas:oar_of_boat`, que será o primeiro candidato de integração.

Cada novo jogador terá acesso garantido a uma jangada, mesmo quando os nove participantes entrarem em sequência. A reposição será controlada para evitar duplicações e exploração econômica.

---
