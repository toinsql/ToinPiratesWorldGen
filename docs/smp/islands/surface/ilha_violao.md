# Ilha Violão

Salmoura · Marco único em teste. [Plano](../../MASTER_PLAN.md#91-mar-de-salmoura) · [Caderno](../REFERENCIAS.md) 73 · [1734](../../references/notebook/20261216_181734.jpg) · [Paisagens](../../qa/reports/QA_MONTANHAS.md)

[LeonisBuilds](https://minecraftschem.com/content/970/guitar-small) inspira caixa arredondada, braço estreito e boca representada por uma lagoa. Referência apenas visual.

## Permissões do preset

- Bioma preferido `biomesoplenty:woodland` e base de contingência `minecraft:plains`.
- Minérios permitidos — minecraft:lapis_ore.
- Superfície — alexsmobs:blue_jay, naturalist:deer, crittersandcompanions:stag_beetle.
- Subsolo — minecraft:lush_caves com minecraft:bat, minecraft:skeleton, minecraft:spider.

## Carta 2 · Exploração

Afinar seis cordas na oficina para liberar a troca de discos. Seguir as dicas e testar cada erro. Buscar bardos e acampamentos entre os dois bojos e o braço. Peças dos [acervos CTOV e Trek](../ESTRUTURAS.md), conforme o terreno. Verificar variação, acesso e iluminação.

[QA de Salmoura](../../qa/reports/QA_SALMOURA.md) · Ainda sem aprovação. Conferir em 0, 2235 e −117 os encontros efetivos na superfície e em grutas, os pontos externos e a atividade. A lista de espécies permite o nascimento e não garante presença. Falta comparar descobertas com uma repetível do mesmo porte e demonstrar a meta de 5×.

### Cliente 7g3d6bkt · seed 2235

X 8802 Z −4380, diâmetro nominal 1.184. 6 gaios e 8 cervos. A câmera pegou a lagoa. Conferir as cordas e repetir a noite. Amostra de animais em torno do panorama, sem censo subterrâneo.

### Cliente 6q708grk · seed 2235

Seis blocos de notas e a bancada visíveis em cordas, mas isolados na grama e sem luz à noite. Integrada a casa do bardo CTOV orientada para sul. A oficina agora prevê uma jukebox, seis faixas em bétula sobre abeto e luzes laterais. Repetir as cenas após o GameTest e tocar os discos no local.

## 19/12 · S11-1912-03B · Afinação espacial das seis cordas na oficina

O conceito ilha_violao.png mostra uma lagoa circular e as seis notas em frente à mata. O modelo CTOV bard 7×6×7 da biblioteca local tem sino, lanterna e toca-discos em (4,1,4), sem bloco imediatamente acima. O coreto maior não substitui o balcão. Conferi as duas faces e as células da oficina. Sem nova importação.

A mesa indica a primeira corda desafinada por som no local e partícula na cor da nota. Ao concluir, tocar as seis cordas juntas e escolher disco por linha ou lápis-lazúli. Retornar ao toca-discos do bardo para reproduzi-lo. O som evita ler uma corda em chunk ausente. Verificados os alvos 10,15,20,1,5,10, valores iniciais inferiores e alcance do tom em cada nota. Aplicar tools/ilha_violao.patch. compileJava e compilação conjunta passaram. Conferir resposta sonora e interação no jogo. Faltam a comparação da frente iluminada e a vista da lagoa a partir da oficina. Sem aprovação.

## 19/12 · S11-1912-03B · Seis linhas na fogueira do braço

A carta 2 passa a procurar um único wood_camp no braço ou na cabeça do violão. Em vez de repetir o estande bard, a fumaça leva ao suprimento da oficina da lagoa. O jogador escolhe procurar a fogueira ou minerar lápis-lazúli, volta às cordas e troca pelo disco correspondente. Modelo privado já previsto na ficha, 8×5×9, uma fogueira e 14 toras. Só a tora (6,1,3) tem topo livre na camada 1. O barril toma essa posição e contém seis linhas, preço de Mall. Mantidos o musgo e a fogueira. Nenhuma peça nova importada.

Busca por seed até 160 centros, nove alturas por candidato, desnível máximo de um bloco e rotação após decoração local. O encaixe final pode ser recusado por vegetação. Conferir ausência, duplicações, visibilidade da fumaça e saque real. Aplicar tools/ilha_violao_braco.patch após os complementos de Linda e Amor. compileJava e os 15 patches juntos passaram. Pendente conferir no mundo.

## 19/12 · Clareira mais alta no braço

O log de ik5b46rx registra rejeição de wood_camp em [549,−301], Y69, rotação 2. A vista mostra uma abertura de caverna no fundo. A procura compara até 192 amostras, evita repetir chunks e prefere um chão um pouco mais alto, plano e afastado da beira. No encaixe final, usar o piso sob copas altas e recusar blocos do acampamento que interceptem troncos, folhas, água ou saliências. Mantidos a fogueira, o barril de seis linhas e a volta à oficina. Conferir aceitação do encaixe real e funcionamento da troca.

## 19/12 · Verificação do encaixe sob árvores no braço

Revisão de f8g6gtfz, seed 2235. O acampamento voltou a ser recusado em [548,−292], Y79, rotação 1. A captura mostra copas densas. O encaixe agora mede chão sob folhas e troncos, podendo procurar até o bordo do chunk. A verificação de interseção permanece nos blocos sólidos efetivos do modelo, preservando copas, raízes e água. O acampamento e o barril continuam únicos no plano por seed. compileJava e compilação dos arquivos integrados passaram. A aceitação ainda depende do solo e da geometria real na seed. Conferir a fogueira e o barril de seis linhas, o retorno à oficina, a afinação, a troca do disco e sua reprodução.

## 19/12 · Oficina na lagoa e caminho para o acampamento

A principal confirmou em ofn5fnog, seed 2235, wood_camp em (8776,79,−4664), fogueira e barril de seis linhas. Mantive a seleção do acampamento. O conjunto da oficina e das seis cordas procura a margem norte da lagoa seguindo o contorno por seed. Geração, base e balcão usam o mesmo deslocamento. A interação da mesa antiga continua disponível em mundos já gerados.

A trilha procura chão seco em degraus de até um bloco do lado da oficina até o acampamento e a margem da lagoa. Usa terra grossa somente nas células livres e com suporte. Preserva árvores, vegetação, costa e água. O planejador registra aviso se não achar caminho seco até o posto. A continuidade real após a vegetação e a leitura da entrada do posto ainda dependem do QA. Cobrir a ida da margem à fogueira, coleta das linhas, afinação, troca e audição do disco. Pedir à principal ancorar a câmera de cordas em SmpMarket.localCounter para acompanhar a geração. compileJava e compilação dos patches integrados passaram.

## 20/12 · Alternativas de acesso entre cordas e acampamento

No reteste x0_7xp0f, seed 2235, o acampamento voltou a gerar em (8776,79,−4664), mas o log às 00h33 registrou no dry camp trail. A oficina e as seis cordas aparecem na nova vista. A busca antiga começava em uma coordenada com duas chegadas possíveis. A nova procura testa os quatro lados do acampamento, até três bordas da oficina e um corredor de até 108 blocos de cada lado do eixo, sempre a seco e com até um bloco de desnível por passo. O aviso inclui o número de entradas válidas e, quando encontra uma rota, o log registra as duas pontas e o comprimento. Preservados o modelo, a vegetação e o barril. compileJava e compilação do patch passaram. Confirmar no próximo mundo a trilha contínua após a vegetação, o acesso ao barril e o percurso de volta para afinar e tocar o disco.

## 20/12 · Varanda iluminada à beira da lagoa

A inspeção de x0_7xp0f mostra as seis cordas e a oficina intactas, mas a chegada se parece com uma praça vazia. A frente do mesmo conjunto ganha varanda baixa de madeira, bancos laterais e luz junto à lagoa. Mantidos o toca-discos do bardo, os seis blocos de nota, o balcão e o ponto do acampamento. Não altera a busca da trilha de f1996f1, que ainda não foi retestada. compileJava e compilação conjunta passaram. Provar a visada e a caminhada desde a margem até o barril, afinação, troca e reprodução do disco.

## 20/12 · FLASH-2012-03 · Oficina maior e descobertas pelo violão

Mantidas as seis cordas, bancada, varanda e troca. A vila costeira villa é o anexo fechado de madeira da oficina e procura encaixe seco perto da lagoa. A ilha recebe também coreto bandstand, loft, apiary, coop e lodge em pontos diferentes do corpo e do braço. Examinei as duas vistas dos seis modelos CTOV locais. A fogueira com barril conserva sua busca original e ainda é o único destino da trilha. As novas peças e o acampamento são colocados antes da vegetação, com proteção de piso, telhado e células efetivas. Provar desenho da oficina, seis linhas, caminhada, afinação, troca e música em jogo. Compilação conjunta passou.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Um luthier enterrou as cordas do seu melhor violão para que ninguém o vendesse.

- Desafio: Percorrer cantos da ilha 6. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `minecraft:music_disc_strad`.
- Minérios: nenhum.
- Moradores na superfície: alexsmobs:blue_jay, naturalist:deer, crittersandcompanions:stag_beetle.
<!-- /motivo -->
