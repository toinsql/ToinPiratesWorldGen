# Horizonte, progressão e vida pirata · plano

Pedido literal: [PEDIDO_HORIZONTE.md](PEDIDO_HORIZONTE.md). Situação: **aguardando a resposta do autor às dúvidas do fim deste arquivo**. Nada foi implementado.

## Decisões já tomadas pelo autor
- Evoluir em todos os caminhos. Morrer não tira horizonte. Outros veem o título. Regras de magia, estilo e fruta entram agora.
- Sem bloqueio físico de lugares. Só itens específicos podem ser liberados aos poucos; a seleção é do agente.
- Cadeados e reviver são feitos **do zero dentro do tpirateswg**. Não instalar o Locks nem usar o Até o Resgate.
- Villagers Reborn e Loot Beams saíram do pacote: os nossos moradores, feixe e nome de item valem.
- Cliente de teste só com nenhum outro Minecraft aberto.

## Achados
- **SPMovesets 1.0.0-beta.3** (Forge 1.20.1, cerca de 2.800 classes): a LICENSE do JAR proíbe copiar ou reutilizar código, modelos, animações, texturas e sons em qualquer outro projeto, modificados ou não. Um port depende de autorização de PolArtiee.
- **Bard RPG Series Plus**: todos os direitos reservados. O violão será modelo próprio, ligado às magias do Tunes 'n Tomes instalado.
- **Simple Clouds**: PolyForm Perimeter, proíbe produto concorrente derivado dele. Nuvens escritas do zero, sem abrir o código dele.
- **Locks**: CC BY-NC. Código e texturas próprios.
- **NameMC** bloqueia acesso automatizado (403). **laby.net** abre. Skins do laby.net sem licença declarada: registrar origem.
- **CustomSkinLoader** já está no pacote. **Carry On** está com `pickupPlayers = true` e disputa o Shift + botão direito no jogador: desligar.
- **Repetidos com o pedido:** Bountiful, ExtraBounties e Bounty-Mod (recompensas), FTB Quests/Teams e Nore Teams (missões e bandos), ProgressiveStages (bloqueio de itens), Starter Kit.
- **Log poses:** as receitas de Larimar e Heliotrópio hoje usam só bússola, cobre, vidro e corante. A gravação leva de 12.000 a 48.000 ticks em qualquer ilha.
- **Batalha final:** pedestais e Bênção Celestial existem. A divindade em si não existe como chefe.
- O repositório `ToinPiratesWorldGen` é público. A branch atual não foi enviada.

## Regras técnicas
- Tudo no servidor, por UUID, em mundo SMP novo. Mundos antigos continuam abrindo.
- Rerí: um item por slot com o valor guardado nele, porque o jogo limita pilhas a 99.
- Sable Seas é somente leitura: velocidade, curvas, conserto e levantar navio entram por API pública ou mixin nosso.
- Pegadas, stealth, nomes e jogador carregado precisam funcionar em cima de navio em movimento.

## Etapas
1. **Base.** Dados do jogador, Rerí e bolsas, preços dos moradores em Rerí, tela de funções.
2. **Horizonte.** Sete caminhos, seis títulos, livro no estilo do mapa com a skin, missões e recompensas, perigo por distância, receitas de log pose por mar, itens liberados aos poucos, gravação por tamanho da ilha, regras de magia, estilo e fruta.
3. **Funções.** As dez, com passivas e habilidade ativa; bala de canhão na mão; violão do bardo.
4. **Queda e resgate.** Caído, medkit, carregar, captura, prisão com guarda e chave, vidas limitadas, tela de morte.
5. **Furtividade.** Visão de moradores e monstros, ataque pelas costas, barulho, pegadas, nome escondido atrás de parede.
6. **Crime.** Roubo com minijogo, cadeados e lockpick, denúncia, máscaras, guardas, recompensa e mural com cartaz.
7. **Bandos.** Bando principal e bandos próprios, regra de ataque, missões que dividem o grupo.
8. **Navios.** Porto da capital com três cascos e a oferta especial, estaleiro que ergue o navio, venda de peças, pasta para os NBT do autor.
9. **Mapas.** Nome das ilhas, estruturas do modpack e tesouros. O Pirate Maps é somente leitura: integração pelo nosso lado.
10. **Visual.** Nuvens próprias e leves, nuvens de chuva também com shader, lua quadrada no eclipse, skins novas num estilo só.
11. **Entrada.** Menu pirata, skin para quem usa conta offline, abertura cinematográfica, nascimento sem sobreposição.
12. **Distribuição.** Pacote no GitHub por lista de links oficiais, com só os nossos JARs hospedados, e atualizador antes de o jogo abrir.
13. **Testes.** Cada sistema no pacote leve, depois dois clientes juntos, depois os 230 mods. Documentar e salvar por etapa.

## Propostas do agente para aprovação
Ver a lista na conversa de 23/12/2026; registrar aqui o que o autor aprovar.
