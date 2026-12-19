# QA naval do SMP

Para a revisão da ilha central com estruturas importadas, consulte [QA do Reino](QA_REINO.md). As vistas antigas com o protótipo manual ficam como histórico.

## Escopo

Minecraft 1.21.1, NeoForge 21.1.248, Java 21. Testes em mundos descartáveis. O teste de cartas utiliza o preset SMP do registro. A piscina física fica em Y=63 no mundo plano do GameTestServer. Os deslocamentos são relativos ao ponto aleatório do teste. Não representam as ilhas finais da Cachoeira e do Vulcão.

## Repetição com MQDK

Na raiz do projeto, em PowerShell, execute um perfil por vez.

```powershell
$env:GRADLE_USER_HOME = "$PWD/.gradle/smp-home"
python tools/smp_qa.py naval --biomes --build
python tools/smp_qa.py client --biomes --restart --coast --seed 2235
python tools/smp_qa.py light --build
```

Cada chamada cria uma pasta nova em build/mqdk-*. O script confere o SHA-256 dos JARs copiados e usa qa.py do MQDK. A opção --biomes acrescenta BOP, BWG, RU e dependências. --restart salva em terra, encerra e reabre só o mundo criado nessa chamada. --coast inspeciona as quatro praias e o Reino depois da volta. Os arquivos originais de mods e os mundos de jogadores ficam fora dos ensaios.

## Rodada de 17 de dezembro

**18/18 GameTests em 54,62 s**, build e inspeção do JAR passaram em `build/mqdk-naval-5rtqgmif`. Onze testes leves e sete navais. O gerador usa o preset SMP no teste de atlas. Os corpos da bancada são reais, sobre areia apoiada em arenito no mundo plano, com jogadores simulados.

| Verificação | Evidência |
|---|---|
| Apoio e saída | 100 seeds com nove vagas e três alternativas, 40.500 colunas de areia e outras 40.500 na água. Nas seeds 0, 2235 e −117, conferência após a decoração das 27 vagas e ao menos uma saída desimpedida para cada jogador |
| smpFlotilla | Nove jangadas em quatro praias nas coordenadas de entrega. Um remo por jogador simulado. Deriva máxima de 0,000004315 bloco em 100 ticks |
| Precisão | Na bancada distante X=−14.623.716 e Z=−12.636.635, ajuste inicial de 0,707107 bloco consistente com a representação float. Deriva posterior zero. As coordenadas reais não recebem essa tolerância |
| Travessias | 100 viagens de ida e volta por sentido em ±60.000 com e sem tripulação. Descarga, disputa pelo mesmo destino, regressão na borda do chunk, cancelamento, recuperação de carga e passageiros, moinho e recusa de cabo de aço |
| Cliente integrado | Em `build/mqdk-client-ni6enw1g`, seed 2235, o mesmo UUID e um único remo sobreviveram ao reinício. O dono foi posicionado no convés para o teste, agachou com remo e lançou ao mar. Ida e volta por deslocamento de 11 blocos, sem propulsão manual |

O perfil não inclui Wakes. Sable Seas tenta acessar ModParticles no cliente e emite avisos durante a navegação. Não foi alterado o JAR externo. O pacote completo ainda tem conflitos de dependência descritos abaixo. A suíte integrada não simula nove conexões gráficas nem latência de rede real. O ensaio em terreno plano não libera as rotas para Céu e Inferno.

## Validação de chegada, costa e Reino

Na seed 2235, a [sequência de imagens](../../islands/surface/quatro_ilhas_dos_naufragos.md) registra chegada, reinício, lançamento com o mesmo casco e as 16 vistas costeiras. Duas tartarugas e 21 peixes tropicais na verificação do cliente uvtg8f0x. A inspeção completa da seed 0 em x1s4b1bv registrou duas tartarugas e 22 peixes, imagens de jardins, rua e mercado e os eventos de proteção do [Reino](../../islands/surface/reino_central.md).

Na rodada leve t8wgq9oe, uma folha bloqueava a vaga alternativa em (8,69,−643) na seed 2235. Depois de centralizar o cálculo da área reservada e manter quatro blocos de altura livres, o perfil pubvh3gl passou 11/11 nas seeds de decoração 0, 2235 e −117. A amostra de ruas na mesma ordem registrou 282, 322 e 249 flores e 11, 11 e 9 bases de tronco. O último perfil ainda não incluía o mobiliário atualizado.

## Histórico de 16 de dezembro

## Etapa 04 · Tripulação e carga

**14/14 passaram em 24,51 s de GameTest** em `build/mqdk-naval-5z2qwmxm/evidence/gradle.log`. A preparação passou a aguardar os nove chunks com terreno e entidades carregados e ativos antes de mover a tripulação.

| Ensaio | Observado |
|---|---|
| Casco 114d8b08-db75-43fa-a4ca-8f7b84798644, dois jogadores e baú | Ida e volta local, 100 ciclos a +60.000 X e 100 a −60.000 X, ambos a +32 Y |
| Passo informado entre o pedido e o salto | Posição no convés dos dois conferida dois ticks depois, tolerância de 0,25 bloco |
| Falha após o segundo teleporte local | Ambos de volta com o casco, posições, velocidades do corpo e contagens conferidas |
| Desconexão durante novo preparo | Saída cancelada na origem |
| Moinho em outra jangada sem tripulação | Motor a 16 RPM, tempo restante de 112 a 108, uma farinha produzida após o retorno |
| Jangada vazia 52526a37-e39a-4290-8aec-9666add91d96 | 100 ciclos locais e 100 por lado, preparo simultâneo em 136 ticks e descarga em 5 |
| Terceira área do ensaio vazio | 2.605 ticks acelerados em 2.516 ms |

Os ciclos com passageiros mantiveram uma reserva adicional por lado enquanto repetiam as viagens. A medição de descarga em 5 ticks é do ensaio vazio. A verificação de falha exercitou o retorno dentro do mesmo tick, sem encerrar o processo do servidor.

### Diagnóstico das rodadas anteriores

Em `build/mqdk-naval-c0ew9hqr/evidence/gradle.log` passaram os 13 GameTests da versão local. Dois ServerPlayer em canais embutidos do NeoForge entraram pelo PlayerList. O primeiro informou um passo de 0,15 bloco durante o preparo usando coordenadas do plot, conforme o Sable 2.0.6. O segundo permaneceu parado. Os dois reconheceram os pacotes de posição. O desvio máximo do centro dos jogadores em relação ao convés foi inferior a 0,000001 bloco após dois ticks nas duas direções de 11 blocos.

O teste confere 13 pães e 17 maçãs nos inventários, 23 lingotes de cobre e 7 esmeraldas em um baú no plot, o próprio baú, o UUID do casco e o número de corpos carregados. A exceção deliberada `Expected GameTest failure after second teleport` ocorre após mover os dois jogadores. Só aceitar quando o log também registrar a recuperação dos passageiros e da carga e a suíte passar. A desconexão simulada durante a preparação cancelou a partida.

O teste separado smpMill em `build/mqdk-naval-54ki3atq/evidence/gradle.log` manteve o moinho Create a 16 RPM. O tempo restante passou de 112 a 108 em quatro ticks. O mesmo motor e moinho retornaram e a receita produziu uma farinha. A suíte completa falhou nessa rodada durante o retorno remoto da tripulação e na verificação posterior de descarga das áreas.

Os canais embutidos não executam o cliente gráfico. O comportamento da câmera, a colisão dos pés calculada no cliente, a latência, uma queda real de conexão e a persistência após reinício ainda exigem testes específicos.

## Resultados da etapa 03.09 do diário

O perfil naval passou em 12/12 GameTests e o leve em 11/11. A compilação e o empacotamento passaram. O JAR contém os presets legacy_islands, natural_islands e smp. Não contém as fotos do caderno, os templates de teste, as classes de GameTest nem os JARs dos mods.

| Medida da rodada 03.09 | Resultado |
|---|---|
| UUID do corpo | ba042e12-824b-4d69-9d1e-906ab6f824f0 |
| Centro físico em relação à água após 40 ticks | −0,217 bloco |
| Deslocamento de 11 blocos | 100 idas e voltas |
| Destinos a +60.000 e −60.000 X, ambos a +32 Y | 100 idas e voltas para cada lado |
| Preparo dos dois destinos em paralelo | 252 ticks do teste |
| Descarregamento das duas áreas após liberação | 5 ticks do teste |
| Preparo de uma terceira área logo após a liberação | 14.850 ticks acelerados em 8.375 ms |
| Terceira área descarregada na verificação após 100 ticks | Sim |

As tentativas sequenciais com 300 e 2.000 ticks expiraram. No teste acelerado a terceira solicitação renova a reserva enquanto aguarda por até 15 segundos ou 18.000 ticks. Nessa área a medição cobre apenas carregamento e descarregamento. O teste não teleporta a jangada para o terceiro destino.

A primeira piscina estava 118 blocos abaixo do mar, fora do alcance da verificação de água do Sable Seas. A montagem afundou com Sable isolado. A medição válida de flutuação usa a pilha naval em Y=63. Faltam ensaios com ondas em oceano aberto, jogadores no convés e uso do remo pelo cliente.

Os logs locais estão em `build/smp-sequential.log`, `build/smp-final.log` e `build/smp-server219.log`. O artefato de teste `build/libs/tpirateswg-1.0.0.jar` tem SHA-256 `964A06B26907B0BE1984755402F63FB3E03F30D9220852875951E6FBE7E8A6ED`.

## Próximo teste

Continuar a etapa 04 da seção 20 do plano. SmpTransit é um protótipo de corpo único acionado somente pelo teste. Conferir os ciclos remotos carregados, a liberação das áreas, embarcações compostas, âncoras, contraptions, proteção térmica, continuidade visual e multiplayer em SMP antes de abrir Cachoeira e Vulcão.

## Como repetir

Usar uma pasta de QA nova, separada de qualquer mundo de jogador. O teste naval exige os seis arquivos locais abaixo. A integração de Create High Seas está no JAR do Submarine.

```powershell
$root = Join-Path $PWD ("build/naval-" + [guid]::NewGuid())
$mods = New-Item -ItemType Directory -Path (Join-Path $root "gametest/mods") -Force
$files = @(
  "Alpha-create_submarine-3.4.0.jar",
  "create-1.21.1-6.0.10.jar",
  "create-aeronautics-bundled-1.21.1-1.3.3.jar",
  "player-animation-lib-forge-2.0.4+1.21.1.jar",
  "sable-neoforge-1.21.1-2.0.6.jar",
  "Toin-Pirate-Sable-Seas-0.1.0.jar"
)
foreach ($file in $files) {
  Copy-Item -LiteralPath (Join-Path "run/mods" $file) -Destination $mods.FullName -ErrorAction Stop
}
.\gradlew.bat "-PpiratesTestRoot=$root" -PpiratesGameTestHeap=3G -PpiratesNavalQa=true runGameTestServer
```

No ambiente restrito desta rodada, foi necessário usar `GRADLE_USER_HOME` em `.gradle/smp-home` e as opções `--offline --no-configuration-cache -x createMinecraftArtifacts -x downloadAssets`. Essas opções dependem da existência dos artefatos 21.1.248 e do índice de assets em build/moddev. Não usar após limpar o build. Não rodar dois perfis simultaneamente, pois compartilham os arquivos de argumentos.

## Critérios

- O teste smpArrivals salva e relê nove UUIDs duas vezes pelo DimensionDataStorage. Confere a distribuição 3/2/2/2, a preservação dos pedidos pendentes e os UUIDs das jangadas já entregues. O teste reapresenta os UUIDs em ordem inversa. Não houve nove clientes simultâneos.
- O teste smpAtlas verifica o ponto de entrada sobre areia e as três posições possíveis por jogador. Em 100 seeds são 40.500 verificações de blocos de convés, incluindo água e ausência de sobreposição. As posições alternativas ficam a 42 e 51 blocos do centro da praia. A primeira fica a 33 blocos.
- O teste smpRaft usa um jogador simulado, uma vaga ocupada, uma vaga alternativa, um remo registrado e uma jangada sem vela de 3 × 5 troncos. Mede a flutuação em 40 ticks. Verifica o corpo Sable, a recusa de obstáculos e destinos indisponíveis e a repetição de viagens sem tripulantes. Cada viagem local mede posição e orientação após três ticks e velocidades no instante do salto.
- O preparo remoto usa um ticket por destino. O teste observa os nove chunks centrais com getChunkNow antes e depois de fechar o ticket. Os tempos são do GameTest acelerado. Não servem de benchmark de um servidor a 20 TPS.

## Histórico do pacote na 21.1.248

A tentativa com os 223 JARs do cliente parou no serviço gráfico de Sodium por falta de org.lwjgl.Version. Sem Sodium, Sodium Extra e Iris, a tentativa foi interrompida durante a inicialização do agente Byte Buddy. Sem Preloading Tricks, o carregador reportou os seguintes requisitos nos 219 JARs restantes.

| Mods instalados | NeoForge mínimo declarado |
|---|---|
| better_lib, quark | 21.1.252 |
| musicregions | 21.1.255 |
| letmedespawn, almanac | 21.1.262 |
| curios | 21.1.265 |

O scan estático do MQDK em build/mqdk-04-server.json também sinaliza DungeonsArise e puffish_attributes. Os dois declaram Minecraft [1.21,1.21.1). A classe VersionSupportMatrix do FML 4.0.43 permite testar também a versão 1.21 para essa dependência em 1.21.1. Esses dois alertas por si só não demonstram uma falha de carga.

Naquele ensaio foram preservados NeoForge 21.1.248 e os arquivos de run/mods. A compatibilidade do pacote completo exige versões compatíveis desses mods e validação com o cliente. Nenhuma ilha foi aprovada visualmente nesta rodada.

## Primeira viagem ao mercado

[Travessia de j6cfpqr4](QA_REINO.md#da-praia-ao-pátio-do-banco) em 2235 após a queda em wfj_hehc. O perfil --row encerra a prova com o jogador a bordo. O perfil --land continua até o pátio do banco. Ambos exigem quatro capturas com o mesmo casco, deslocamento de pelo menos 250 blocos, proximidade do cais gerado e ausência de saltos de teste. Permanecem as ressalvas sobre jogadores reais, Wakes e o pacote completo.

## Atualização para NeoForge 21.1.265

Por solicitação do autor, o projeto usa [21.1.265](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.265/) com Minecraft 1.21.1 e Java 21. A mudança atende aos seis mínimos do quadro acima. O JAR também declara esse mínimo. Instaladores externos e os JARs originais de run/mods permanecem intactos.

```powershell
python tools/smp_qa.py client --biomes --mod quark --mod zeta --mod better_lib --mod curios --mod musicregions --mod letmedespawn --mod almanac --seed 2235 --build
```

[Cliente j18ss6eb](../screenshots/2235/reino_central/neo265/resultado.txt) com [23 JARs e recursos recarregados](../screenshots/2235/reino_central/neo265/mods.json). Os seis mods e Zeta carregaram juntos. Biolith e DungeonConfig vieram embutidos. Foram confirmados dois controles da divisa, a rotina de quebra do Create dentro e fora, duas tartarugas e 20 peixes, [jangada em terra](../screenshots/2235/reino_central/neo265/smp-0-praia.png), lançamento, ida e volta local e [5,02 blocos remando](../screenshots/2235/reino_central/neo265/smp-5-remo.png). Gradle e a verificação dos três presets passaram.

O NeoForge sinalizou ausência de registro de posição de spawn para minecraft:allay. Há entradas em biomesoplenty:mystic_grove e nos biomas eroded_borealis, forgotten_forest e weeping_witch_forest do BWG. O Reino e as praias não autorizam a espécie. Reavaliar nas ilhas que a usarem. Também apareceram avisos do Sable Seas pela ausência do Wakes, idioma inglês do Better Lib e modelos de itens de desenvolvimento. Não se testaram os 223 JARs juntos nesta atualização.

## Ensaio do pacote completo na etapa 10

Cliente de desenvolvimento isolado, seed 2235. O perfil confere nomes e SHA-256 antes de iniciar. A pasta do teste guarda pack.json e evidence/gradle.log. O inventário contém 223 JARs, incluindo Kotlin for Forge sem ID próprio no inventário. A lista de recursos gráficos e a lista de módulos ativos são diferentes.

- fa7tmgt2 falhou no construtor FightingArts.java linha 37. O JAR fighting-arts-0.1.0.jar referencia DebugCommands.register apenas em cliente de desenvolvimento e não contém essa classe. A falha de modelo do ParCool ocorreu depois que o carregador já tinha recusado eventos.
- zkbtkf16 e amrooh1_ falharam na passagem do agente à JVM antes da abertura do cliente. Corrigidos separador e caminho.
- q3vfz9ub usou o perfil opcional abaixo. O agente local tools/PackClientQa.java faz somente o construtor de Fighting Arts ler a condição de produção como verdadeira em memória. Nenhum JAR instalado foi alterado. O ensaio não comprova funcionamento em desenvolvimento sem esse ajuste.

```powershell
python tools/smp_qa.py client --full-pack --fighting-production --seed 2235 --build
```

Para as ilhas seguintes selecionar somente os provedores necessários e suas dependências. Não repetir os 223 JARs em cada ciclo.

### Resultado do cliente com 223 JARs

O jogador Dev [entrou no mundo](../screenshots/2235/chegada/cliente.txt) na praia leste. O perfil confirmou os [223 hashes](../screenshots/2235/chegada/pack.json). A lista fml.LoadingModList do level.dat contém [264 IDs ativos e os 224 esperados](../screenshots/2235/chegada/modules.json). Dos 225 declarados, Configured Defaults e KotlinLangForge usam FMLModType LIBRARY, CustomSkinLoader troca o ID de bootstrap por customskinloader e Kotlin for Forge fornece kotlinforforge internamente. Sodium foi exigido mesmo com manifesto de biblioteca.

[Praia](../screenshots/2235/chegada/smp-0-praia.png) · [Convés](../screenshots/2235/chegada/smp-1-conves.png) · [Lançamento](../screenshots/2235/chegada/smp-2-lancamento.png) · [Ida](../screenshots/2235/chegada/smp-3-ida.png) · [Volta](../screenshots/2235/chegada/smp-4-volta.png)

O remo foi para o slot 6 por causa dos itens iniciais. Foi selecionado com a tecla 7 durante o ensaio. O [NBT do dono e do casco](../screenshots/2235/chegada/entrega.json) confirma um remo e o estado lançado. O cliente de QA agora procura o item nas nove posições. A entrada e o lançamento foram observados. O executor retornou 124 ao atingir 1.200 s durante nova recarga de recursos, antes da foto da remada. Não contar como aprovação integral. A remada já tem evidência em j18ss6eb e j6cfpqr4. O pacote emitiu erros de tradução Jade/Progressive Stages, referências de física do Sable a dois blocos Copycats ausentes, modelos, receitas, comando db_drinks e avisos de Wakes. A primeira falha do Jade disparou recarga automática. Não alterar o pacote instalado.

### Primeiro acesso da etapa 10

[Servidor cvpuzatq](../screenshots/2235/chegada/naval.txt) com NeoForge 21.1.265 e biomas passou 18/18. O teste usa perfis ServerPlayer e canais NeoForge simulados num mundo plano descartável, areia e bacias nas coordenadas das quatro praias. Nove sessões entraram, quatro retomaram reservas interrompidas, saíram e voltaram na ordem inversa após serialização dos vínculos e gravação dos inventários. Cada dono manteve um remo e o UUID da própria jangada. Após 100 ticks a deriva máxima foi 0,000004315 bloco. Nove lançamentos após reconexão, com rejeição da vaga incorreta. Não houve nove pessoas na rede.

[Cliente _0xzxwxl](../screenshots/2235/chegada/parcool.txt) em 2235 com biomas e ParCool. O guia ocupou a primeira posição. A seleção automática encontrou o remo na segunda e o jogador [remou 5,034 blocos](../screenshots/2235/chegada/parcool-remo.png) depois de lançar e voltar com o mesmo casco. Gradle, executor e verificação do JAR passaram. fjbxou2d já tinha seis imagens mas perdeu os marcadores INFO. No perfil isolado os marcadores agora usam WARN.

A seção 8.2 está coberta junto com os testes anteriores de reinício em terra e a viagem do leste. Amarração, manobra humana e rotas longas das demais praias ainda precisam de avaliação durante a progressão naval e a temporada multiplayer.
