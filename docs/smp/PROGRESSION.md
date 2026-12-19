# PROGRESSION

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

## 14. Fase 11 — Progressão naval

O desenvolvimento das embarcações será um dos principais motivos para explorar os mares.

| Etapa | Local | Tecnologia |
|---|---|---|
| 0 | Ilhas iniciais | Jangada quebrada e remo |
| 1 | Salmoura | Motor básico de barco, reparos, âncoras e hélices |
| 2A | Larimar | Motores eficientes, estabilização e resistência ao frio |
| 2B | Heliotrópio | Diesel, combustível e resistência ambiental |
| 3A | Américio | Engenharia criogênica e controle avançado |
| 3B | Selênio | Materiais resistentes e energia especial |
| 4 | Mar Claro | Voo, sustentação e propulsão aérea |
| 5 | Mar Branco | Motores de força extremamente elevada |
| 6 | Afrodite | Omni Velocity Controller e tecnologia Omni |
| Infernal | Inferno | Flutuação em lava, isolamento e propulsão térmica |
| Final | Celestial Blessing | Melhorias lendárias do navio |

Os caminhos 2A e 2B serão acessíveis em qualquer ordem, assim como os caminhos polares.

O motor de força infinita do Mar Branco deverá remover o limite mecânico de esforço pretendido, mantendo limites físicos seguros de velocidade, aceleração e carga computacional.

A progressão utilizará componentes das receitas existentes, materiais regionais e projetos disponíveis em estaleiros.

Também serão verificadas receitas alternativas capazes de desbloquear voo, motores superiores ou recursos exclusivos precocemente.

---

## 16. Fase 13 — Horizonte, profissões e integração com o SMP

O sistema Horizonte terá integração com a geração desde o início, mesmo que o mod responsável pela progressão seja implementado separadamente.

| Caminho | Formas de progressão |
|---|---|
| Explorador | Descobrir ilhas, cavernas e regiões |
| Navegador | Realizar travessias e sobreviver a fenômenos marítimos |
| Combatente | Superar inimigos e desafios inéditos |
| Pescador | Descobrir espécies e ambientes |
| Artífice | Construir máquinas, navios e tecnologias |
| Caçador de tesouros | Encontrar relíquias, mapas e segredos |
| Comerciante | Concluir contratos e estabelecer rotas comerciais |

A geração emitirá eventos de descoberta identificados por jogador, ilha, estrutura, espécie e região.

As recompensas favorecerão experiências inéditas. Repetições do mesmo evento terão rendimento reduzido ou nulo.

Também serão preservadas as regras da conversa original:

- Uma fruta impede o uso de magia e estilo de luta.
- Sem estilo, o jogador poderá dominar até três escolas de magia.
- Com estilo, poderá dominar até duas.
- Apenas um estilo de luta equipado.
- Retorno ao estilo abandonado após 24 horas reais.
- Manutenção da maestria conquistada.
- Frutas únicas por tipo, conforme o conceito do caderno.

As ilhas oferecerão mestres, bibliotecas, desafios e recompensas apropriadas aos diferentes caminhos.

Essas integrações serão implementadas por interfaces compartilhadas, evitando concentrar toda a lógica de combate e economia dentro do gerador.

---

