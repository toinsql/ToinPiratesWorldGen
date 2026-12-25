# Batalha final com o Zenith

Desde 25/12/2026, com o mod Zenith 2.1 instalado, a luta final é a da Ismaré, Mãe do Dilúvio. As cenas, a câmera, os títulos, a faixa das falas, a trilha, a queda de quem luta, a coroa e os sete dias de sono continuam sendo daqui. Sem o Zenith, vale a luta antiga, inteira.

| Peça | O que faz |
|---|---|
| `FbZenith` | Porta de entrada. Nunca cita uma classe do Zenith, por isso carrega com e sem ele |
| `FbDivinity` | Com o Zenith, só o palco da abertura: a esfera racha e, no tique 60 do despertar, a Ismaré nasce dentro dela |
| `FbDeluge` | Direção no servidor: ouve `BossEvent`, manda as cenas (`queda`, `rasgo`, `fenda`, `subida`, `noite`, `fim`), poupa o grupo durante elas, devolve à arena quem cai nos céus, encerra quando todos caem e coroa quem venceu. Guarda a luta em `tpirateswg_batalha` |
| `FbDelugeClient` | Câmera das cenas em volta dela, falas na faixa do filme, trilha nossa no lugar da dele, nuvens que somem do dilúvio em diante |
| `src/zenithApi` | Só as assinaturas que usamos do Zenith, para compilar. Não entram no JAR |

- Palcos: fases 1 e 2 na arena; 3 em `zenith:veil`; 4 em `zenith:cosmos`. A travessia, a fenda de volta e o recomeço de um céu são do Zenith (`Trial`).
- Mudou a duração de um gesto no Zenith? Ajustar `WAKE`, `RISE`, `LEAVE`, `NIGHT` e `DEATH` em `FbDeluge`.
- Prêmios: além da coroa, quem vence recebe os itens do Zenith (cetro, netherita, diamante, maçãs). No ensaio do pátio, não.
- Os outros dez chefes do Zenith não nascem sozinhos no mundo dos piratas: `/zenith scatter 3000` espalha os lugares deles.
- Ensaio: `/teste divindade` e `/teste ato <corpo|asas|diluvio|abismo|fim_do_mundo|correntes|livre|espaco|estrela|juntos|vence|parar>`.
- Roteiro de teste (`FbRemoteQa`): `z` conta o estado, `zfere <n> <dano>`, `zgesto <golpe>`, `zvida <0..1>`, `zcai`, `zquebra`, `zolha`, `prisao`, `acorda`, `cria <semente>`, `fora`, `vivo`.
