# Telas finais (Nova Era)

Desde 25/12/2026 as telas finais são cenas gravadas dentro do jogo, com o Photon, no galeão do Sable Seas. O PC de quem joga só toca o clipe: o mundo por trás nem é desenhado enquanto a cena cobre a tela.

| Peça | O que faz |
|---|---|
| `assets/tpirateswg/cenas/*.m1v` | As sete cenas: `aurora` (abertura), `proa`, `leme`, `canhao`, `mastro` (uma por pessoa, pela função) e o fundo da foto, em laço: `reis` (até 11) ou `frota` (12 ou mais). MPEG-1, 1280x720, 24 quadros por segundo |
| `assets/tpirateswg/cenas/<cena>.txt` | A câmera de cada quadro, em blocos do navio: olho, frente, cima, abertura e direção do sol |
| `assets/tpirateswg/cenas/elenco.txt` | Onde cada pessoa fica, para onde olha, a pose e a luz da cena. `foto1` a `foto15` são os arranjos da foto por quantidade de gente; `fotao` cobre mais de quinze |
| `FbCast` | Desenha as pessoas com a mesma câmera da gravação, com sombra no convés e escondidas pelo que está na frente |
| `tools/filme/elenco.py` | Refaz os arranjos de 8 a 15 |
| `FbReelCodec` | Abre os quadros em Java puro, sem biblioteca de fora |
| `FbReel` | Outra linha de execução abre 4 quadros à frente; a placa guarda só dois. Entre um quadro e outro a imagem é misturada, então anda liso a 60 |
| `FbKingsClient` | A ordem das cenas, os textos e as pessoas (únicas coisas desenhadas na hora, por causa da skin de quem venceu) |
| `mixin/FinaleWorldMixin` | Deixa de desenhar o mundo enquanto a cena cobre tudo |
| `tools/filme/monta.py` | Transforma uma gravação no par `.m1v` + `.txt` |

Se um clipe não abrir, entra a foto do menu no lugar e o resto continua.

## Dentro do jogo ou gravadas

Quem administra escolhe, para todos do servidor: no menu de pausa ("Telas finais: no jogo" ou "gravadas") ou com `/floodborn telas jogo` e `/floodborn telas gravadas`. A escolha fica salva no mundo (`tpirateswg_telas_finais`) e começa em "no jogo".

| Peça | O que faz |
|---|---|
| `FbStage` | Durante a abertura, monta o galeão (`cenas/galeao.nbt`) num pedaço de mar perto, só no jogo de quem assiste, põe as pessoas nele e acerta a hora do dia. No fim devolve cada bloco. As câmeras são as dos `.txt` das cenas gravadas |
| `FbCastHull` | Na versão gravada, a forma do mesmo navio, sem cor, para o timão, o mastro e as grades taparem as pessoas |

A abertura é sempre o clipe. Enquanto ela toca, a câmera passa por trás por cada cena que vai aparecer, até o navio estar montado; se o computador não der conta a tempo, seguem as gravadas só naquele jogo. Se não houver mar carregado por perto, ou se algo falhar, seguem as cenas gravadas. Na troca de cena, a que sai continua inteira na tela, com as pessoas, enquanto a próxima entra por cima.

Com "no jogo" escolhido, cada computador ainda decide por si, sem ninguém mexer em nada:

1. Perfil FRACO do Sable Seas (8 GB de memória com vídeo integrado, por exemplo): vão direto as gravadas.
2. Navio que não monta durante a abertura, ou menos de 25 quadros por segundo com ele na tela: gravadas.
3. Menos de 18 quadros por segundo numa cena: a próxima já vai gravada.

Nas gravadas o mundo por trás não é desenhado.
