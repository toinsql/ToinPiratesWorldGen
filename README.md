
Installation information
=======

This template repository can be directly cloned to get you started with a new
mod. Simply create a new repository cloned from this one, by following the
instructions provided by [GitHub](https://docs.github.com/en/repositories/creating-and-managing-repositories/creating-a-repository-from-a-template).

Once you have your clone, simply open the repository in the IDE of your choice. The usual recommendation for an IDE is either IntelliJ IDEA or Eclipse.

If at any point you are missing libraries in your IDE, or you've run into problems you can
run `gradlew --refresh-dependencies` to refresh the local cache. `gradlew clean` to reset everything 
{this does not affect your code} and then start the process again.

Mapping Names:
============
By default, the MDK is configured to use the official mapping names from Mojang for methods and fields 
in the Minecraft codebase. These names are covered by a specific license. All modders should be aware of this
license. For the latest license text, refer to the mapping file itself, or the reference copy here:
https://github.com/NeoForged/NeoForm/blob/main/Mojang.md

Additional Resources: 
==========
Community Documentation: https://docs.neoforged.net/  
NeoForged Discord: https://discord.neoforged.net/

## Ilhas naturais

Para começar um mundo, escolha **Piratas — Ilhas naturais** em **Tipo de mundo**. O preset usa a escala vertical, o nível do mar, as cavernas e os biomas do Overworld vanilla. A máscara costeira delimita as ilhas e cada ilha recebe seu próprio bioma. **Piratas — Ilhas clássicas** mantém disponível a geração anterior.

O preset **Piratas — Ilhas naturais** combina o terreno e as cavernas do Minecraft 1.21.1 com as curvas de relevo do [Tectonic 3.0.25](https://modrinth.com/datapack/tectonic/version/CmzMQNDL) no interior das ilhas. A faixa submersa junto da praia pertence ao bioma da ilha. A distribuição e os diâmetros-base seguem a carta clássica: grade de 1.500 blocos e ilhas de 250 a 500 no Mar de Salmoura, grade de 2.250 blocos e ilhas de 400 a 800 nos mares externos. O Log Pose usa essa mesma carta. O grafo completo do Tectonic ainda está disponível para carregar mundos que já o usavam.

Com o Minecraft aberto, acesse [Escultura de ilhas](http://localhost:25599/terrain.html). Escolha a seed e uma célula. No seletor **Editar**, escolha a ilha atual ou todas as ilhas de um bioma. Os presets ajustam relevo, rugosidade e elevação média. Pinte montanhas e depressões sobre a vista superior e confira o resultado na prévia 3D. As pinceladas influenciam o relevo que a seed produz. O Studio guarda os rascunhos em `studio/drafts` no perfil.

Para jogar com as edições, adicione o ZIP exportado na tela **Pacotes de dados** ao criar um mundo novo. Selecione **Piratas — Ilhas naturais** e use a seed do rascunho.

Com o **Regions Unexplored** instalado, os modelos **Regions Unexplored · Tectonic** aparecem nos seletores de biomas do Studio. Eles trazem os efeitos, a decoração e as criaturas do modelo escolhido. Na tela **Esculpir ilha**, você pode atribuir o bioma à ilha ou editar o relevo desse bioma sobre a base procedural da seed. As instâncias que jogarem com o bioma exportado também precisam do Regions Unexplored.

Com **Oh The Biomes We’ve Gone** instalado, o preset natural dá preferência a 52 biomas terrestres do mod em mundos novos. Nas zonas climáticas em que há candidatos desse mod, três de cada quatro escolhas são reservadas a ele. Os modelos de **Regions Unexplored · Tectonic** continuam disponíveis para atribuição no Studio. A aba **In-Game Biomes** mostra quantos biomas estão na geração de ilhas e distingue os mares, as cavernas atribuídas e os modelos sem ilha.

Em **Esculpir ilha**, use a seção **Cavernas de Alex’s Caves** para definir um bioma subterrâneo por ilha ou como regra herdada de um bioma de superfície. Ajuste o Y mínimo, o Y máximo e o afastamento da costa. Exporte o projeto para jogar com a regra. O servidor e os clientes precisam ter os mods que fornecem os biomas usados pelo projeto.

As prévias de blocos e criaturas usam as malhas do renderizador do cliente, com as texturas do pacote de recursos ativo. Em um mundo local, o Studio também pode gerar uma amostra de uma árvore registrada e montar estruturas a partir dos templates NBT. A prévia de ilha usa a amostragem do relevo da seed e da célula escolhidas.

### Studio em multiplayer

Cada jogador com o mod instalado pode abrir seu próprio Studio web com `/pirates studio` ou a GUI do jogo com `/pirates studio gui`. **Gerar livro** guarda o rascunho no save, separado pelo UUID do jogador, e entrega um livro com **Copiar código do bioma**. Para recuperar o livro, use `/pirates studio livro <id_do_bioma>`.

No Studio web, cole o código em **Importar código**. O bioma fica no datapack do perfil ou no datapack do servidor se um operador marcar **Publicar no servidor conectado**. Reabra o mundo ou reinicie o servidor para carregar a definição no registro de biomas do Minecraft.

## Testes locais

- `gradlew.bat runClientLite` abre o perfil em `F:/Minecraft/PiratesWorldGen/leve` com apenas o mod principal e o NeoForge.
- `gradlew.bat runClientLite -PpiratesClientQaWorld=qa-costa-nova -PpiratesClientFreshQaSeed=1` cria um mundo novo pelo preset atual. Use um nome `qa-*` livre. As capturas ficam em `F:/Minecraft/PiratesWorldGen/leve/screenshots` e as medidas ficam em `F:/Minecraft/PiratesWorldGen/leve/qa/qa-costa-nova`.
- `gradlew.bat runClientModpack` abre o perfil em `F:/Minecraft/PiratesWorldGen/modpack` com os mods e configurações copiados do perfil existente.
- `gradlew.bat runGameTestServer` amostra três seeds e gera mapas por bioma e cortes verticais em `F:/Minecraft/PiratesWorldGen/gametest/reports/biomas/index.html`.

Os perfis usam pastas de saves próprias. Para mudar a raiz em outra máquina, passe `-PpiratesTestRoot=CAMINHO` nas tarefas Gradle.
