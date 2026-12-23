# Mundo vivo

Como funcionam e onde se editam os sistemas de 23/12/2026. Todos exigem mundo SMP novo (`islets: true`).

## Clima local
- `SmpClimate` (servidor) decide chuva, trovoada, nevoeiro, aurora, eclipse, estrelas cadentes, maré de luz e arco-íris por posição e hora. O tempo global do jogo fica desligado.
- `SmpClimateClient` leva isso para a câmera de cada pessoa: chuva, luz, névoa, relâmpago.
- `SmpSkyClient` e `shaders/core/celeste.fsh` desenham o céu. **Não use operador ternário entre parênteses nesse shader**: o Veil perde os parênteses ao remontar o código.
- Para ver: `/pirates clima` mostra os valores daqui e `/pirates clima aurora 5` força por 5 minutos. Nomes: `limpo`, `chuva`, `tempestade`, `nevoeiro`, `aurora`, `eclipse`, `estrelas`, `mare_de_luz`, `arco_iris`.
- `fragmento_estelar` cai onde uma estrela cadente bate no chão.

## Mares
- `SmpSeaBands` entrega ao Sable Seas a altura das ondas, o vento e a direção de cada trecho do mar. `SmpClimate.swell` e `wind` têm os números por mar.
- `SeaGlowMixin` acende a espuma na maré de luz (sem pacote de shader).
- As pontes ficam em `mixin/Sea*Mixin` e não fazem nada sem o Sable Seas.

## Moradores e conversa
- Aldeões seguem aldeões por dentro (ofício, trocas, cama, sino). `NpcRenderMixin` desenha a pessoa e `SmpTalk` abre a conversa. Agachar e clicar abre a troca comum.
- `SmpNpcEntity` são os papéis próprios: capitão, cartógrafa, taverneira, bardo, vigia, mercador, arqueóloga e náufrago. Chegam em ilhas com três aldeões ou mais.
- Capital: as construções prontas não trazem aldeões. `SmpNpcs.populate` procura porta, cama ou móvel de trabalho perto de quem passa e dá um morador por quarteirão, no máximo 14 por perto e 70 na cidade.
- Falas: `data/tpirateswg/npc_falas.json`. Skins, nomes e ofícios: `data/tpirateswg/npc_skins.json`, com PNG 64×64 em `textures/entity/npc/`.

## Missões
- `SmpPurpose` guarda o estado, `SmpQuests` manda para a tela e `SmpQuestHud` desenha. Textos e metas continuam em `tools/conteudo/unicas_*.txt`.
- Para a HUD futura: `SmpPurpose.quest(player)` devolve nome, pedido, progresso, estado e recompensa; `SmpQuestEvent` avisa início e fim.
- `SmpLostMaps` cria os mapas perdidos. Aparecem em baús (`SmpLoot`) e com a cartógrafa.

## Pesca
- `SmpFishing.region` liga cada mar, anel e ilha do céu a uma região do Reel and Ripple. `roll` deixa os cardumes raros mais comuns longe do começo e com tempo incomum.
- A tenda do peixeiro só nasce em praia plana e vazia de ilha habitada, sem remover nada. No SMP a geração automática dela em qualquer costa fica desligada.

## Sons
- `SmpAmbience` olha copas, capim, água, teto e gente em volta. Lista de faixas em `assets/tpirateswg/sounds.json`, origem em [CREDITOS.md](CREDITOS.md).

## Colheita e itens
- `SmpHarvest`: clicar com a mão ou a enxada em planta madura colhe e replanta; quanto melhor a enxada, maior a onda. Cana, cacto e bambu são cortados do segundo gomo para cima.
- `SmpItemGlow`: feixe e anel na cor da raridade no chão, nome ao olhar, estrela no que acabou de chegar à mochila.

## Pack
- O Pirate Maps 1.1.8 pede Corpse 1.1.23 ou mais novo, e a versão publicada é a 1.1.22. Sem exceção o jogo não abre. Em `config/fml.toml`: `dependencyOverrides = {pirate_maps = ["-corpse"]}`. Tire a linha quando o Corpse sair ou quando o Pirate Maps aceitar 1.1.22.

## Testes
`smp_qa.py client --survive cena_<grupos>` com `ceu`, `mar`, `gente`, `missao`, `colheita`, `pesca` e `som`, separados por `_`. Fotos em `leve/screenshots/cena_*.png` e resultados nas linhas `SMP cena RESULTADO` do `gradle.log`.

## Convivência com o resto do modpack

- **Villagers Reborn.** `SlimPatchMixin` (andarilho) e `VillagerSwapMixin` (aldeões) impedem que ele troque os moradores do SMP. Fora do SMP ele funciona como sempre. A tela "Selecione Skins de Aldeão" continua aparecendo ao criar um mundo; para tirá-la, `newWorldSkinType = "MODERN"` em `config/villagersreborn.toml`.
- **Quark.** A nossa colheita vem antes da dele.
- **Loot Beams.** Quando está instalado, feixe e nome do item no chão são dele. O anel e o brilho na mochila são nossos.
- **Punchy.** Durante a conversa, `TalkHandMixin` desliga o desenho da mão.
- **Sons.** Os leitos do ambiente não usam `stream`, porque o jogo só tem 8 canais desse tipo e o pacote os ocupa.
- **Testar com tudo:** `smp_qa.py client --survive cena_gente --full-pack --fighting-production`, com poucas cenas por vez por causa da memória.
