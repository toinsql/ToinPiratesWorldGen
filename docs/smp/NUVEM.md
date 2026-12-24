# Continuar na nuvem

Para quem abre este repositório em uma máquina limpa, sem o computador do autor.

## Onde está cada coisa
- Repositório: `toinsql/ToinPiratesWorldGen`. **Não** é o `master`: o trabalho vigente está em `codex/principal-ceu-inferno`, e a segunda rodada de otimização em `codex/otimizacao-60`.
- Pacote dos jogadores (público, com a lista de mods): `toinsql/FLOODBORN`. Publicar nele só com ordem do autor.
- Ler antes: `AGENTS.md`, o topo de `docs/smp/NEXT_AGENT_PROMPT.md`, `docs/smp/qa/reports/OTIMIZACAO.md` e `docs/smp/PLANO_OTIMIZACAO.md`.

## Compilar
```
bash tools/nuvem/preparar.sh
./gradlew compileJava
```
Precisa de Java 21. Caminhos `F:/...` no `build.gradle` são só pastas de teste do computador do autor; troque com `-PpiratesTestRoot=<pasta>`.

`bash tools/nuvem/preparar.sh tudo <pasta>` baixa o pacote inteiro para abrir servidor ou cliente.

## Otimizar sem placa de vídeo
A máquina da nuvem é mais fraca que a do autor e não tem vídeo de verdade. Por isso:
- **Não medir em 1080p.** Usar 640×360 ou menos, com vídeo por programa (`xvfb-run` e Mesa llvmpipe), distância 6, conjunto Leve e 3.500 MB. Ali o número de quadros mede o renderizador por programa: serve para comparar antes e depois na mesma cena, nunca como promessa para jogador.
- **O que rende na nuvem:** tempo de processador por quadro do nosso código, engasgos (pior quadro e 1% piores), tempo do servidor por tique, paradas do servidor, memória e coleta de lixo.
- **O que espera pelo computador do autor:** custo de preenchimento de tela, shaders e a prova final em 60 quadros.
- Cada mudança com número antes e depois na mesma cena. Sem ganho, não entra.
- Mundo do autor não vai para o repositório: criar um mundo novo com o gerador `tpirateswg` e registrar a semente.

## Regras do autor
- Tudo vai para o GitHub, em commits pequenos, sem deixar nada só na máquina.
- Nada quebra: regra do jogo, dano, saque, eventos e aparência reconhecível continuam iguais.
- Não publicar aos jogadores nem fazer merge no `master` sem ordem.
