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
