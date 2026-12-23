# Ilha do Ovo

Salmoura · Lote 01 · Em teste, sem aceite visual. Marco único por seed.

[Plano 9.1](../../MASTER_PLAN.md#91-mar-de-salmoura) · [Notas e fotos](../REFERENCIAS.md) 72 · 1734 · [Referência de composição](https://www.pinterest.com/ideas/chicken-coop-in-minecraft/929897321882/) · [Paisagens](../../qa/reports/QA_MONTANHAS.md)

Manter a costa oval e a pastagem BOP. Dois galinheiros CTOV entre campos abertos. Observar galinhas, ovos, ninhos e ferro, além da inclinação do contorno no desenho.

## Permissões do preset

- Bioma preferido `biomesoplenty:pasture` e base de contingência `minecraft:plains`.
- Minérios permitidos — minecraft:iron_ore.
- Superfície — minecraft:chicken, naturalist:duck, naturalist:turkey.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:glow_squid, minecraft:spider.

As listas indicam permissão. Confirmar os blocos, a fauna e os acessos em mundo descartável. [Seleção das peças](../ESTRUTURAS.md) e [resultados do lote](../../qa/reports/QA_SALMOURA.md).

[Revisão futura](../REPAGINACOES.md) · Se os galinheiros ficarem concentrados ou raros, rever a distribuição por encosta e os ninhos em pastagens abertas.

## Carta 2 · Exploração

Buscar galinheiros e piqueniques nas pastagens. Conferir acesso aos ninhos e possibilidade de criação. Peças dos [acervos CTOV e Trek](../ESTRUTURAS.md), conforme o terreno. Verificar variação, acesso e iluminação.

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md) · Ainda sem aprovação. Conferir em 0, 2235 e −117 os encontros efetivos na superfície e em grutas, os pontos externos e a atividade. A lista de espécies permite o nascimento e não garante presença. Falta comparar descobertas com uma repetível do mesmo porte e demonstrar a meta de 5×.

### 19/12 · S11-1912-01B · implantação em revisão

Trocar ovos entre galinheiros da pastagem oval.

O conceito mostra os dois galinheiros separados. Na peça CTOV coop 8 × 9 × 10, o feno em (5,3,2) fica sobre tijolos de pedra entre duas cercas de carvalho. Usar sementes de trigo junto a uma galinha adulta ali. Levar um ovo até o feno de outro galinheiro a pelo menos 32 blocos rende um bolo uma vez. Falta restringir a implantação às duas ocorrências previstas e confirmar os ninhos na relva.

compileJava em lote passou. Pendente em mundo descartável pela principal — dois galinheiros, acesso ao feno, galinhas e consumo unitário. Sem aceite.

### 19/12 · S11-1912-01B · implantação em revisão

Limitar a pastagem a dois galinheiros distintos e um piquenique.

O conceito mostra cercados afastados com telhas escuras baixas. Os modelos de galinha nos mods são conectores, sem construção. Comparação local em dois ângulos dos galinheiros CTOV plains, savanna, mountain_alpine, taiga, swamp e mountain. Descartados acácia clara, telha escura com base vermelha, área alagada e base mineral escura. Manter plains com feno sobre pedra e escolher mountain_alpine com feno sobre tábuas de abeto, cerca escura e 10 × 8 × 10. Origem privada config/tpirateswg/smp-structures/ilhas/ct-overhaul-village.zip, data/ctov/structure/village/mountain_alpine/jobsite/chicken_coop.nbt. Sem redistribuição ou ativação. Aproveita somente 244 células visuais, usa feno como no importador original e os dois estados finais dos conectores.

No mapa 2 a direção dos pastos depende da seed. Procurar duas clareiras opostas e piquenique mais interno, sondar nove alturas e tentar encaixes e rotações no chunk após decoração. Removida a seleção repetitiva por grade neste perfil. A pista de entrega agora indica o deslocamento do segundo galinheiro. Compilação conjunta e aplicação cumulativa com Correios passaram. A principal precisa disponibilizar o ZIP local na configuração descartável e verificar as duas implantações, presença das aves, feno alcançável, piquenique e vegetação. Ninhos naturais pendentes.

### 19/12 · S11-1912-01B/C · Cobrir o ovo na pastagem dos galinheiros

Fonte do autor em autor-1912/ninho-pasto.png. Base natural 2 × 1 × 2. Três camadas acima, cesto com ovo, postes e telhado de palha. Altura total de quatro blocos incluindo capim. Cada galinheiro indica uma área vizinha de busca, com até 225 encaixes apenas em ar. Sem encaixe, preservar a vegetação e reportar ausência em QA. A troca só começa após localizar o outro galinheiro. Conferidos 12 estados e limites das caixas, compileJava conjunto passou. Principal deve verificar os dois campos, ovo visível, colisão, textura e acesso ao feno. Comparação com foto pendente.

### 19/12 · S11-1912-01B/C · Alternar campos verdes e cevada e iluminar os currais

O salvo cskslo5g mostra 0 bases 2 × 2 livres nos dois chunks vizinhos previstos. Procurar primeiro ar. Somente se faltar encaixe aceitar cevada BOP e capim nas células efetivas de cesto e poste, sem tocar no solo e em torno. Ensaio de suporte sobre o salvo anterior encontrou 213 e 146 opções. Alternar pasture com a planície autorizada, bosques de carvalho e bétula por ruído, lanternas nas quinas das cercas CTOV e grupos extras reduzidos de 4/18 para 2/54 por chunk elegível na carta 2. Textura do ovo sincronizada com a correção da principal. compileJava conjunto passou. Preservar provas dos dois galinheiros e do piquenique. Conferir a nova vegetação, apoios, noite, fauna e acesso com sementes.

### 19/12 · S11-1912-01D · Exigir aproximação pela relva ao ninho coberto

Além do quadrado 2 × 2 nivelado, o encaixe agora exige uma borda acessível sobre capim, com variação de um bloco e duas células de passagem. A procura continua no mesmo chunk. O gerador informa a posição encontrada no diagnóstico da principal e sinaliza ausência. compileJava conjunto passou. Peças do escopo implementadas com dois galinheiros e piquenique conferidos pela principal na versão anterior. A construção segue parcial até provar os dois apoios e o acesso aos ninhos no terreno verde atualizado.

### 19/12 · S11-1912-01D · Unir as quatro águas da cobertura do ninho

O autor mostra uma cobertura piramidal contínua de palha. Cada quadrante do telhado agora recua a partir das duas bordas externas até formar quatro águas que se encontram acima do ovo. A colisão acompanha os degraus da cobertura. Validação do JSON e das rotações confirmou 1.024 colunas do modelo, quatro alturas simétricas e 12 estados. compileJava dos dez patches passou. Conferir dois ninhos, aproximação e beirais no cliente da principal.

### 19/12 · S11-1912-01D · Iluminar a chegada sob os beirais dos galinheiros

O salvo f8g6gtfz tem três lanternas de cerca no galinheiro central e duas no alpino, com as entradas ainda escuras nas vistas. Conservo as posições dos dois galinheiros, os ninhos e o feno. Cada galinheiro pode receber até duas lanternas penduradas em madeira de um beiral existente, com suporte no centro e duas células de vão livre embaixo. A regra usa somente o chunk ativo. compileJava conjunto passou. Conferir a leitura das duas entradas e a cobertura em jogo.

### 19/12 · S11-1912-01D · Preferir relva livre na chegada aos ninhos

A comparação de ofn5fnog encontrou os dois ninhos e as coberturas corrigidas, mas o cereal encobre a aproximação e não há leitura noturna. O ninho procura primeiro relva descoberta que aponta para seu galinheiro. Quando há apoio seco e ar ao lado, um lampião baixo marca a entrada acima da vegetação. A cobertura de quatro águas e o recinto original são os mesmos. A escolha só grava a peça e o poste de luz, sem aparar o cereal da rota. compileJava passou no conjunto sobre 84fbeb7. Confirmar os dois apoios, a passagem da relva e a silhueta noturna em QA.

### 20/12 · Procurar uma chegada suave aos galinheiros

A vista do mar de x0_7xp0f entrou num trecho com falésia e fragmentos suspensos. A busca atual compara 72 perfis de costa e leva o galinheiro principal ao flanco de subida mais suave. A curvatura natural da ilha e suas falésias permanecem. Bosques de carvalho e bétula crescem em pequenos grupos de relva com pouco desnível. Lampiões usam também pontas das cercas já existentes. Mantidas cobertura de quatro águas, peças, ninho e piquenique. compileJava passou em e2e5adf. Conferir a nova chegada pelo mar, o acesso às duas granjas, bosques e leitura à noite.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Dizem que o galo de ouro ainda bota aqui. O maior criadouro de aves de Salmoura.

- Desafio: Criar chicken 6. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `minecraft:golden_carrot`.
- Minérios: nenhum.
- Moradores na superfície: minecraft:chicken, naturalist:duck, naturalist:turkey.
<!-- /motivo -->
