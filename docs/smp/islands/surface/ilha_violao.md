# Ilha Violão

## Escopo vigente · 19/12

- **Ilha** — Lagoa musical (vila ou destino com atividade central).
- **Peças** — dois bojos, braço, acampamento, oficina e jukebox.
- **Vistas** — costa de violão, braço e lagoa.
- **Prova de conclusão** — buscar as linhas no braço e chegar à oficina para tocar o disco.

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

### 19/12 · Referência visual da principal · GPT Image

[Chegada e descoberta](../../references/conceitos/ilha_violao.png). Decisão de ocupação e prompt integral abaixo. Referência de composição, sem aprovação em jogo.

> Referência cinematográfica de construção para o mod PiratesWorldGen em Minecraft Java com shaders de alta qualidade, no mar tropical de Salmoura, mundo de aventuras de piratas após a inundação. Render panorâmico horizontal 3:2, duas vistas horizontais empilhadas da mesma ilha em escala de jogador, sem texto, sem interface, sem molduras. Acima chegada a partir de um convés a 5 m da água, silhueta distinta e legível, plano médio, luz lateral dourada. Abaixo imersão a pé a 1,6 m de altura na descoberta principal à mesma luz. Manter geografia consistente. Geometria fiel de blocos de 1 m, texturas pixeladas, luz entre copas, profundidade atmosférica, escala realizável no jogo, terreno irregular em camadas, vegetação nativa contínua, sem cortes retos, sem nivelamento artificial. Nem toda ilha tem civilização. Não gere automaticamente uma cidade ou vila. Esta ilha é de ocupação pontual. Mostre apenas uma ilha arborizada cuja costa natural tem silhueta de violão deitado, dois bojos, cintura e braço estreito, lagoa circular como boca na caixa, uma única oficina de bardo de madeira com jukebox e seis faixas de bétula sobre abeto iluminadas por lanternas. Sem cidade, vila, ruas, praça, casas adicionais ou porto urbano. Na imagem superior, substituir convés por vista aérea alta que mostre o contorno inteiro no oceano, sem violão objeto. Na inferior mostrar seis faixas e blocos de notas na oficina diante da lagoa.

## 19/12 · S11-1912-03B · Afinação espacial das seis cordas na oficina

O conceito ilha_violao.png mostra uma lagoa circular e as seis notas em frente à mata. O modelo CTOV bard 7×6×7 da biblioteca local tem sino, lanterna e toca-discos em (4,1,4), sem bloco imediatamente acima. O coreto maior não substitui o balcão. Conferi as duas faces e as células da oficina. Sem nova importação.

A mesa indica a primeira corda desafinada por som no local e partícula na cor da nota. Ao concluir, tocar as seis cordas juntas e escolher disco por linha ou lápis-lazúli. Retornar ao toca-discos do bardo para reproduzi-lo. O som evita ler uma corda em chunk ausente. Verificados os alvos 10,15,20,1,5,10, valores iniciais inferiores e alcance do tom em cada nota. Aplicar tools/ilha_violao.patch. compileJava e compilação conjunta passaram. Conferir resposta sonora e interação no jogo. Faltam a comparação da frente iluminada e a vista da lagoa a partir da oficina. Sem aprovação.



## 19/12 · S11-1912-03B · Seis linhas na fogueira do braço

A carta 2 passa a procurar um único wood_camp no braço ou na cabeça do violão. Em vez de repetir o estande bard, a fumaça leva ao suprimento da oficina da lagoa. O jogador escolhe procurar a fogueira ou minerar lápis-lazúli, volta às cordas e troca pelo disco correspondente. Modelo privado já previsto na ficha, 8×5×9, uma fogueira e 14 toras. Só a tora (6,1,3) tem topo livre na camada 1. O barril toma essa posição e contém seis linhas, preço de Mall. Mantidos o musgo e a fogueira. Nenhuma peça nova importada.

Busca por seed até 160 centros, nove alturas por candidato, desnível máximo de um bloco e rotação após decoração local. O encaixe final pode ser recusado por vegetação. Conferir ausência, duplicações, visibilidade da fumaça e saque real. Aplicar tools/ilha_violao_braco.patch após os complementos de Linda e Amor. compileJava e os 15 patches juntos passaram. Pendente conferir no mundo.


### Histórico da entrega até f70a6fd · preservar o escopo vigente

## 19/12 · Clareira mais alta no braço

O log de ik5b46rx registra rejeição de wood_camp em [549,−301], Y69, rotação 2. A vista mostra uma abertura de caverna no fundo. A procura compara até 192 amostras, evita repetir chunks e prefere um chão um pouco mais alto, plano e afastado da beira. No encaixe final, usar o piso sob copas altas e recusar blocos do acampamento que interceptem troncos, folhas, água ou saliências. Mantidos a fogueira, o barril de seis linhas e a volta à oficina. Conferir aceitação do encaixe real e funcionamento da troca.
