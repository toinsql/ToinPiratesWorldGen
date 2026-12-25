# Telas finais (Nova Era)

Desde 25/12/2026 as telas finais são cenas gravadas dentro do jogo, com o Photon, no galeão do Sable Seas. O PC de quem joga só toca o clipe: o mundo por trás nem é desenhado enquanto a cena cobre a tela.

| Peça | O que faz |
|---|---|
| `assets/tpirateswg/cenas/*.m1v` | As seis cenas: `aurora` (abertura), `proa`, `leme`, `mastro`, `conves` (uma por pessoa, em rodízio) e `reis` (o grupo, em laço). MPEG-1, 1280x720, 24 quadros por segundo |
| `assets/tpirateswg/cenas/*.txt` | Onde cada pessoa pisa no convés, quadro a quadro: x, y e tamanho de um bloco na tela |
| `FbReelCodec` | Abre os quadros em Java puro, sem biblioteca de fora |
| `FbReel` | Outra linha de execução abre 4 quadros à frente; a placa guarda só dois. Entre um quadro e outro a imagem é misturada, então anda liso a 60 |
| `FbKingsClient` | A ordem das cenas, os textos e as pessoas (únicas coisas desenhadas na hora, por causa da skin de quem venceu) |
| `mixin/FinaleWorldMixin` | Deixa de desenhar o mundo enquanto a cena cobre tudo |
| `tools/filme/monta.py` | Transforma uma gravação no par `.m1v` + `.txt` |

Se um clipe não abrir, entra a foto do menu no lugar e o resto continua.
