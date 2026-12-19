# Caminhos procedurais de Salmoura

O layout `routes` do mapa 2 liga as construções importadas de Correios e Moinhos. O ponto de partida é o destino. A partir dele, a seed orienta a procura dos demais lotes. A ordem em `outposts` define quais peças procuram encaixe primeiro. Os raios são preferências de busca em blocos, sem posição absoluta por edifício. O módulo é destinado a conjuntos terrestres. Não ativar em ilhas selvagens nem usar para traçar uma rua sobre o mar.

## Perfil em salmoura.json

| Campo de streets | Uso |
| --- | --- |
| road | Modelo de pavimento de uma camada, com as rotações importadas |
| lamp | Modelo de luminária com apoio em solo firme |
| lampSpacing | Intervalo de candidatos em passos da rota. Só implantar onde couber |
| innerRadius e outerRadius | Distâncias de referência para a primeira e a última peça secundária |
| branches | Quantidade de direções preferidas de expansão. O relevo pode desviar os caminhos |
| counterSite | Peça de outposts que contém o bloco de serviço |
| aboveGround | Lista opcional de peças sem fundação enterrada, como a carroça |

Cada ilha mantém suas próprias peças, origem e critérios de qualidade. A inclusão de um novo perfil exige conferir a seleção dos moradores, o balcão de serviço, os materiais de solo permitidos e as verificações específicas daquela ilha.

## Como a geração decide

1. SmpRoutes estima o desnível do lote e verifica as duas faces das portas térreas. Rejeita sobreposição com outras peças e com rotas já aceitas. Procura outro lote quando a entrada não alcança a rede.
2. SmpLanes usa a direção da porta térrea e a borda mais próxima no seu eixo. Para locais abertos, tenta os quatro lados em ordem de proximidade à rede.
3. SmpPathfinder faz uma busca A* até qualquer ponto conectado. Evita lotes, água abaixo da cota seca e degraus superiores a um bloco. Subir ou descer custa mais que andar no plano. O orçamento limita buscas sem saída.
4. SmpRouteHeights calcula as colunas de uma célula de ruído em conjunto. O cache dura só durante o planejamento. O gerador continua responsável pelo terreno.
5. A decoração natural vem primeiro. Apenas o chunk ativo fornece os blocos para assentar piso e postes. O caminho tenta contornar obstáculos sobre solo livre dentro do chunk. Uma borda obstruída ainda pode interromper o pavimento. A rede planejada não garante acesso após a decoração.

## Evidência

O teste isolado usa Java 21 a partir da raiz do projeto.

```powershell
javac -d build/qa-ruas src/main/java/com/com/toin/tpirateswg/tpirateswg/SmpPathfinder.java tools/SmpPathfinderTest.java
java -cp build/qa-ruas com.com.toin.tpirateswg.tpirateswg.SmpPathfinderTest
```

Para uma mudança real de implantação, registrar a mudança por ID em PROGRESS.md e usar `tools/smp_qa.py client --paths-only` com os argumentos `--island` e `--mudanca` correspondentes. O recorte verifica as alturas do traçado com o gerador original e produz as vistas tracado e acesso. A inspeção do mundo salvo compara os blocos e as orientações das peças, mede o piso e os apoios e procura uma rota até a porta ou o limite de cada lote aberto. O diagnóstico de grade não comprova uma partida em sobrevivência. Não repetir rodadas por alterações de documentação ou câmera.
