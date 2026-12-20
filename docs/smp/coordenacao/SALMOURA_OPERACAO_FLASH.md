# Operação Flash · Mar de Salmoura (45/45 ilhas)

> **ORDEM ABSOLUTA DO AUTOR · 20/12/2026 · PRAZO MÁXIMO: 1 HORA (encerramento até 11h05 -03:00)**
>
> 1. **ZERO ajustes finos.** Não perder tempo ajustando pequenos detalhes (enquadramento de câmera, micro-degraus, acabamentos sutis). Se um detalhe pequeno ficou errado, **fica assim**.
> 2. **ÚNICA correção técnica obrigatória de colisão:** **árvores e vegetação NUNCA podem nascer dentro de estruturas.** Toda estrutura nova ou afetada precisa passar por `beforeVegetation` + `SmpOutpostGuard` (ou proteção equivalente dos blocos/vãos efetivos).
> 3. **Fidelidade integral à foto de referência e à ficha (sem mini-versões):** toda ilha precisa entregar em **escala real** o formato da ilha, a arquitetura principal e a natureza/bioma da referência e da ficha. Nunca entregar uma cabana ou mini-versão no lugar de uma construção monumental, floresta densa ou vila cheia.
> 4. **MUITAS coisas para fazer:** encher as ilhas com **muitas estruturas aleatórias interessantes** (acampamentos, ruínas, cabanas, mirantes, docas, tendas, oficinas, altares, barcos, tesouros) escolhidas nos mods instalados, nos 8 acervos e em `F:/Structure Pack`, coerentes com o tema e o bioma, protegidas contra árvores.
> 5. **Somente trabalhadores Codex (`ilha-01`..`ilha-06`):** swarm encerrado. A conta **`ilha-06`** assume **100% das ilhas não-únicas (repetíveis de bioma) ativas de Salmoura**.
> 6. **Entrega obrigatória em até 1 hora:** todas as seis contas devem commitar, compilar (`compileJava processResources`) e devolver suas entregas completas antes de **11h05 -03:00**.

---

## Cobertura 100% de Salmoura (Auditoria `smp.json` + `MASTER_PLAN.md` §9.1)

**Sim — TODAS as 45 ilhas do Mar de Salmoura estão contabilizadas e atribuídas sem lacunas nem duplicidades** (conferido contra `src/main/resources/data/tpirateswg/worldgen/world_preset/smp.json`, `docs/smp/MASTER_PLAN.md` §9.1 e `docs/smp/coordenacao/fila-salmoura.json`, validado por `python tools/smp_coordenacao.py fila`).

No `SmpAtlas` v2 (`layout_version: 2`), Salmoura possui **50 slots livres** além de `reino_central` (fixo no centro) e `quatro_ilhas_dos_naufragos` (4 praias iniciais):
- **37 ilhas únicas de slot livre** (`39 únicas - 2 fixas`) + **6 ilhas repetíveis `bioma_*` × 2+ ocorrências** = **49/50 slots preenchidos**.

| Grupo / Conta | Tipo | Qtd | IDs atribuídos | Situação |
|---|---|---:|---|---|
| **Fora da fila (Concluídas)** | Únicas | 8 | `reino_central`, `quatro_ilhas_dos_naufragos`, `ilha_dos_pequeninos`, `ilha_do_coliseu`, `ilha_da_preguica`, `ilha_dos_moinhos`, `ilha_dos_estaleiros_abandonados`, `ilha_dos_pandas` | **Fechadas** (3 últimas encerradas pela Operação Flash após `9xh3du20`) |
| **Fora da fila (Referência)** | Repetível | 1 | `bioma_clover_plains` | **Preservada** como referência de qualidade do autor (não editar) |
| **Fora da fila (Adiadas)** | Únicas | 2 | `ilha_do_queijo`, `ilha_coco` | **Vistoria adiada** por decisão do autor |
| **`ilha-01`** | Únicas | 9 | `ilha_dos_correios`, `ilha_dos_peixes`, `ilha_do_farol`, `ilha_dos_espadachins`, `ilha_da_grecia`, `ilha_dos_papagaios`, `ilha_da_musica`, `ilha_do_ovo`, `ilha_dos_homens` | **Em obra Flash** (`bioma_marsh` transferida para `ilha-06`) |
| **`ilha-02`** | Únicas | 6 | `ilha_dos_campos`, `ilha_do_japao`, `ilha_dos_pandas_vermelhos`, `ilha_linda`, `ilha_do_amor`, `ilha_das_estacoes` | **Em obra Flash** (`moinhos`/`estaleiros`/`pandas` fechadas; `woodland`/`baobab` → `ilha-06`; recebeu `linda`/`amor` da `ilha-03`) |
| **`ilha-03`** | Únicas | 6 | `ilha_do_guarda_chuva`, `ilha_da_favela`, `ilha_do_parque`, `ilha_violao`, `ilha_tropical`, `ilha_das_mares` | **Em obra Flash** (`linda`/`amor` transferidas para `ilha-02`) |
| **`ilha-04`** | Únicas | 4 | `baratie`, `ilha_do_mangue`, `ilha_das_mulheres`, `ilha_do_circo` | **Em obra Flash** (`bioma_lavender_field` transferida para `ilha-06`) |
| **`ilha-05`** | Únicas | 4 | `ilha_do_cassino`, `ilha_pirata`, `ilha_real_dominada`, `ilha_dos_palhacos` | **Em obra Flash** (`bioma_rose_fields` transferida para `ilha-06`) |
| **`ilha-06`** | Repetíveis (`bioma_*`) | 5 | `bioma_marsh`, `bioma_baobab_savanna`, `bioma_woodland`, `bioma_lavender_field`, `bioma_rose_fields` | **Em obra Flash** (100% das ilhas não-únicas ativas de Salmoura) |
| **TOTAL SALMOURA** | **39 únicas + 6 repetíveis** | **45** | **100% cobertas** | **11 fora da fila + 34 ativas** |

---

## 1. Ilhas Fora da Fila (11/45 — NÃO EDITAR)

| ID | Tipo | Evidência / Motivo |
|---|---|---|
| `reino_central` | Única | Concluída na etapa 09. |
| `quatro_ilhas_dos_naufragos` | Única | Concluída na etapa 09. |
| `ilha_dos_pequeninos` | Única | Concluída por confirmação do autor (referência de qualidade). |
| `ilha_do_coliseu` | Única | Concluída por confirmação do autor. |
| `ilha_da_preguica` | Única | Concluída pelo critério de bloco único. |
| `bioma_clover_plains` | Repetível | Preservada como referência de qualidade do autor (`dcdwllx1`). |
| `ilha_do_queijo` | Única | Vistoria adiada pelo autor (`MASTER_PLAN.md` §9.1). |
| `ilha_coco` | Única | Vistoria adiada pelo autor (`MASTER_PLAN.md` §9.1). |
| `ilha_dos_moinhos` | Única | **CONCLUÍDA FLASH (`mqdk-client-9xh3du20`, exit 0):** 9/9 lotes descendo ambos os flancos até o cais, pás visíveis do mar, campos iluminados, carvalhos no flanco esquerdo, 0 erros e 0 árvores dentro de estruturas. |
| `ilha_dos_estaleiros_abandonados` | Única | **CONCLUÍDA FLASH (`mqdk-client-9xh3du20`, exit 0):** 5/5 estruturas íntegras (`wreck_drydock` fiel a `dique-seco.png` com guindaste, turco, píeres, 7 nervuras + `wreck_mast` + `saw` + `garden_ruin` + `wood_camp`), 0 erros e 0 árvores dentro de estruturas. |
| `ilha_dos_pandas` | Única | **CONCLUÍDA FLASH (`mqdk-client-9xh3du20`, exit 0):** ilha selvagem 100% fiel à referência — bambuzal alto em camadas, córrego contínuo sinuoso e 22–40 pandas na margem, 0 erros. |

---

## 2. `ilha-01` · O que falta em cada ilha (9 únicas)

> **Transferência:** `bioma_marsh` passou para **`ilha-06`** (seu commit `c46480b` já foi integrado pela principal). **Não editar mais `bioma_marsh`.**
> Os commits recentes da `ilha-01` (`c6c5c8f`..`8cd69ce`, 09h29–09h55) já endereçaram grande parte das correções de `x0_7xp0f`. Sob a **Operação Flash**, fechar o que ainda impede **escala cheia da referência**, **muitas estruturas aleatórias interessantes** e **zero árvores dentro de estruturas** — sem micro-ajustes!

1. **`ilha_da_musica`** *(prioridade 1 — estava bloqueada aguardando imagem do autor)*
   - **DECISÃO FLASH:** **NÃO aguardar mais imagem da harpa do autor.** Escolher imediatamente uma grande sala/pavilhão/auditório musical ou mansão cálida pronta (mods instalados / 8 acervos / `F:/Structure Pack`) em escala plena para ser o marco principal da ilha (sem mini-coreto isolado!).
   - Garantir os **moradores/bardos** (`9b81ebe`), paleta cálida na lavanda (sem telhado musgoso destoante), **4–6 estruturas aleatórias musicais/acampamentos/tendas/mirantes** espalhadas fora do núcleo e proteção anti-árvore (`beforeVegetation` + `SmpOutpostGuard`).
2. **`ilha_dos_homens`** *(prioridade 2)*
   - Além de `e801e25` (balizas + bosques na encosta): garantir que a margem tenha **estaleiro/pavilhão aberto em escala real com píeres de madeira** (não só casas no alto do morro) fiel a `conceitos/ilha_dos_homens.png`.
   - Adicionar **3–5 estruturas navais/costeiras/acampamentos extras** distribuídos pelo interior/costa da ilha + proteção anti-árvore em todas.
3. **`ilha_do_farol`** *(prioridade 3)*
   - Confirmar que a torre de alvenaria com lanternim (`68ba5f5`) tem **porte monumental de farol costeiro** visível do mar (não guarita pequena), conforme `conceitos/ilha_do_farol.png`.
   - Adicionar **4–6 estruturas aleatórias interessantes** (cabanas de vigia, destroços/naufrágios costeiros, ruínas, acampamentos de salvamento) pela ilha toda + proteção anti-árvore.
4. **`ilha_da_grecia`**
   - Já recebeu proteção anti-árvore no templo (`00a82e9`) e melhoria do cais (`fdaf18d`).
   - **O que falta Flash:** garantir proteção `SmpOutpostGuard` em TODAS as peças (templo + casas + postos) e adicionar **4–6 estruturas mediterrâneas/ruínas/colunatas/mirantes/fazendas aleatórias** fora do núcleo para dar exploração rica pela ilha inteira.
5. **`ilha_dos_espadachins`**
   - Já recebeu proteção anti-sakura (`00a82e9`) e aproximação da enseada + ponte (`69aa964`, `39c35f8`, `8cd69ce`).
   - **O que falta Flash:** confirmar **0 troncos de sakura dentro do dojo/casas/archery** e adicionar **3–5 estruturas aleatórias espalhadas** (santuários de treino, cabanas de ronin, acampamentos, pontes/mirantes) com proteção anti-árvore.
6. **`ilha_dos_correios`**
   - Já recebeu cais WDA (`c6c5c8f`) e triagem desde o desembarque (`32e0630`) sobre os 9/9 lotes.
   - **O que falta Flash:** adicionar **3–5 postos/estruturas aleatórias extras** espalhadas pela ilha (torres de pombos/corvos, cabanas de mensageiros, acampamentos de rota, ruínas) + garantir `SmpOutpostGuard` (0 árvores dentro).
7. **`ilha_dos_peixes`**
   - Já tem 4/4 palafitas íntegras e passarelas (`7aa4422`).
   - **O que falta Flash:** garantir luz noturna legível nas passarelas, **0 árvores/folhas de bayou nascendo dentro das palafitas** e adicionar **4–6 estruturas aquáticas/pesqueiras aleatórias extras** (trapiches, barcos ancorados, cabanas de pesca, defumadores/acampamentos) espalhadas nos canais/margens.
8. **`ilha_dos_papagaios`**
   - Já tratou cogumelos aquáticos (`5b77bd8`).
   - **O que falta Flash:** garantir que o **ninho na copa (`SMP canopy nest`) gere de forma confiável** na seed 2235 (havia faltado em `x0_7xp0f`) e adicionar **4–6 descobertas/estruturas selvagens aleatórias** (pomares, torres de observação de madeira, cabanas na mata, ruínas floridas, acampamentos) protegidas contra árvores.
9. **`ilha_do_ovo`**
   - Já tem 18–24 galinhas, 2 galinheiros, ninho com lanterna e melhoria da chegada (`e3c8bef`).
   - **O que falta Flash:** garantir bosquetes/árvores na pastagem e luz noturna perto dos galinheiros conforme `conceitos/ilha_do_ovo.png`, mais **4–5 estruturas rurais/ninhos/celeiros/acampamentos aleatórios** espalhados pela pastagem oval, sem árvores dentro das peças.

---

## 3. `ilha-02` · O que falta em cada ilha (6 únicas)

> **Concluídas em `9xh3du20` (NÃO EDITAR):** `ilha_dos_moinhos`, `ilha_dos_estaleiros_abandonados`, `ilha_dos_pandas`.
> **Transferidas para `ilha-06` (NÃO EDITAR):** `bioma_woodland` (já integrada com `9xh3du20`) e `bioma_baobab_savanna` (seu commit `9575996` já foi integrado).
> **Recebidas da `ilha-03` (já na base `9xh3du20`):** `ilha_linda` e `ilha_do_amor` (equilibra a carga para todos terminarem em 1 hora!).

1. **`ilha_dos_pandas_vermelhos`** *(prioridade 1 — única da 02 sem entrega hoje)*
   - `f8g6gtfz` mostrou floresta de outono sem cabana/dormitório localizado nos 900 chunks!
   - **O que falta Flash:** garantir que o **refúgio/cabana de observação + dormitório** implantem de verdade em cota acessível perto da costa/encosta com `beforeVegetation` + `SmpOutpostGuard` (0 árvores dentro), mais **4–6 estruturas de bosque montanhoso aleatórias** (pontes, acampamentos, cabanas, mirantes, santuários de outono) e pandas vermelhos visíveis, fiel a `conceitos/ilha_dos_pandas_vermelhos.png`.
2. **`ilha_linda`** *(prioridade 2 — recebida da `ilha-03`, inspecionada em `9xh3du20`)*
   - Em `9xh3du20`, o baú de âmbar + `garden_ruin` + `picnic` passaram `0` erros, **mas a ilha é um morro pelado de flores com uma mini-ruína!** A referência `conceitos/ilha_linda.png` mostra **grandes árvores exuberantes/floridas + arcos e ruínas monumentais de pedra com vinhas e flores** dominando a enseada!
   - **O que falta Flash:** enriquecer a natureza com **árvores floridas/exuberantes grandes** (sem deixar a ilha careca), escalar/adicionar **ruínas de pedra maiores e 5–7 estruturas aleatórias interessantes** (arcos, jardins, gazebos, cabanas floridas, fontes, acampamentos) protegidas contra árvores (`beforeVegetation` + `SmpOutpostGuard`).
3. **`ilha_do_amor`** *(prioridade 3 — recebida da `ilha-03`, inspecionada em `9xh3du20`)*
   - Em `9xh3du20`, `bandstand`, `apiary` e `picnic` passaram `0` erros, **mas a ilha tem apenas árvores cônicas finas/escuras e esparsas num morro vazio**, totalmente diferente de `conceitos/ilha_do_amor.png` (bosque romântico exuberante/florido rosa e vermelho, cascatas/lagoa, jardins de rosas densos, coreto/pavilhão bem iluminado à noite)!
   - **O que falta Flash:** corrigir a natureza (substituir/complementar por **árvores floridas rosa/cerejeira/exuberantes + flores densas + quedas d'água/lagoa** conforme conceito), iluminação noturna acolhedora e **5–7 estruturas românticas/jardins/gazebos/pontes/cabanas aleatórias** protegidas contra árvores.
4. **`ilha_dos_campos`**
   - Já entregou `203182c` buscando celeiro perto da margem real.
   - **O que falta Flash:** garantir **plantações extensas visíveis** + celeiro em escala cheia fiel a `conceitos/ilha_dos_campos.png` + **5–7 estruturas agrícolas aleatórias interessantes** (silos, estábulos, moinhos menores, casas de fazenda, carroças, espantalhos, mercados rurais) distribuídas pela ilha toda com proteção anti-árvore.
5. **`ilha_do_japao`**
   - Já entregou `3cff755` deslocando a vila para o terraço da enseada + protegendo os 8 modelos contra troncos de sakura.
   - **O que falta Flash:** confirmar **0 troncos de sakura dentro dos telhados/santuário/torii**, visada clara da enseada (cais + torii + santuário) e adicionar **4–6 estruturas japonesas/orientais aleatórias extras** espalhadas fora da vila (pagodes menores, pontes, casas de chá, santuários de montanha, acampamentos) protegidas contra árvores.
6. **`ilha_das_estacoes`** *(passada rápida — 4 quadrantes + Verão florido + 3/3 postos já aprovados em `9xh3du20`!)*
   - **NÃO mexer nos 4 biomas/quadrantes nem no Verão** (já ficaram ótimos em `9xh3du20`!).
   - **O que falta Flash:** apenas adicionar **4–6 estruturas aleatórias interessantes** distribuídas entre os 4 quadrantes (ex.: cabana de inverno na neve, celeiro/chalé de outono, estufa/pavilhão de primavera, barraca/torre de verão) todas em `beforeVegetation` + `SmpOutpostGuard` (0 árvores dentro).

---

## 4. `ilha-03` · O que falta em cada ilha (6 únicas)

> **Transferidas para `ilha-02` (NÃO EDITAR):** `ilha_linda` e `ilha_do_amor` (seus commits `4606d2e` e `41709e0` já foram integrados e testados em `9xh3du20`).

1. **`ilha_do_guarda_chuva`** *(prioridade 1 — inspecionada em `9xh3du20`, 11/11 vistas capturadas sem timeout!)*
   - **Falha crítica vista em `9xh3du20`:** sob a copa de basalto costa a costa, **`mar`, `destino`, `panorama`, `vila`, `noite`, `posto-apiary` e `posto-bungalow` ficaram em breu quase total** (sombra sólida da copa + iluminação tímida), e **`mar.png` não mostra as cachoeiras caindo da borda da copa** como em `conceitos/ilha_do_guarda_chuva.png`! Além disso, a vila sob a copa tem poucos prédios pequenos.
   - **O que falta Flash:**
     - **Iluminação dramática e abundante** sob a copa (muitas lanternas suspensas/postes/braseiros iluminando vila, trilhas, encostas e chegada!).
     - **Cachoeiras visíveis caindo da borda do guarda-chuva** para o mar/encosta (fiel ao conceito!).
     - **Adensar a vila + adicionar 5–7 estruturas aleatórias interessantes** sob a copa (casas, oficinas, mercados, pontes, abrigos) com proteção anti-árvore (`beforeVegetation` + `SmpOutpostGuard`).
2. **`ilha_da_favela`** *(prioridade 2 — `2ec1156` entregue hoje)*
   - `x0_7xp0f` mostrou morro frio de pinheiros cinzas com casas raras — muito longe de `conceitos/ilha_da_favela.png` (casario colorido, denso e escalonado descendo até o porto/enseada!).
   - **O que falta Flash:** multiplicar drasticamente o número de **fachadas coloridas/casas escalonadas voltadas ao mar** (não só 7 casinhas perdidas!), iluminação vibrante nos becos/escadarias, cais/porto na base e **4–6 estruturas aleatórias extras** (lojas, mirantes, bares, oficinas, caixas d'água/antenas) com proteção anti-árvore e vegetação tropical/calorosa coerente com a referência (sem cara de taiga fria!).
3. **`ilha_do_parque`** *(prioridade 3 — `3c81c82` entregue hoje)*
   - Além de `3c81c82` (relevo nativo + separação da roda e montanha-russa): garantir **roda-gigante monumental e circuito de montanha-russa bem legíveis** (sem cara de bloco fechado) e adicionar **5–7 atrações/estruturas aleatórias de parque** (barracas de jogos, bilheteria, carrossel/tendas, ruínas temáticas, quiosques, postes iluminados) espalhadas pela ilha toda, todas protegidas contra árvores.
4. **`ilha_violao`** *(inspecionada em `9xh3du20` + `c3c8461` entregue hoje)*
   - `9xh3du20` confirmou formato de violão + lagoa + 6 cordas + `wood_camp` (0 erros), mas a oficina era pequena e a costa/braço estavam vazios.
   - **O que falta Flash:** além da varanda iluminada de `c3c8461`, dar porte real de **pavilhão/oficina de luthier à beira da lagoa** conforme `conceitos/ilha_violao.png` e adicionar **5–7 estruturas aleatórias musicais/acampamentos/mirantes/cabanas** pelo corpo e pelo braço do violão com proteção anti-árvore (`beforeVegetation` + `SmpOutpostGuard`).
5. **`ilha_tropical`** *(`b687ded` entregue hoje)*
   - Já tem 10/10 lotes e 13 moradores + `b687ded` levando pesca para a enseada.
   - **O que falta Flash:** garantir **pousada/resort + píer/trapiche com barcos visíveis do mar** (`mar.png` estava só praia vazia!) fiel a `conceitos/ilha_tropical.png`, além de **4–6 estruturas tropicais aleatórias extras** (quiosques de praia, bangalôs sobre a água, mirantes, acampamentos, ruínas de selva) com proteção anti-árvore (0 palmeiras dentro das construções!).
6. **`ilha_das_mares`** *(quase pronta! Melhor resultado de `x0_7xp0f` + `1d23305` entregue hoje)*
   - Caveira monumental, cachoeira, arco, porto em palafitas, navio e gruta já estão excelentes!
   - **O que falta Flash:** apenas adicionar **4–6 estruturas costeiras/piratas/ruínas aleatórias extras** espalhadas fora do núcleo portuário (garantindo proteção anti-árvore em todas) para enriquecer a exploração da ilha inteira — **sem mexer na caveira, gruta ou porto que já estão ótimos!**

---

## 5. `ilha-04` · O que falta em cada ilha (4 únicas)

> **Transferência:** `bioma_lavender_field` passou para **`ilha-06`**. **Não editar mais `bioma_lavender_field`.**
> `ilha-04` tem apenas **4 ilhas** e já entregou commits às `09h25–09h30` em todas as 4 — dá para fechar 100% com sobra dentro da 1 hora!

1. **`ilha_do_mangue`** *(prioridade 1 — `cf62e17` entregue hoje)*
   - Em `x0_7xp0f`, os dois postos falharam em gerar e a torre sofreu 356 invasões de vinhas/folhas/árvores do mangue!
   - **O que falta Flash:** garantir que `cf62e17` proteja **100% dos blocos/vãos contra árvores e vinhas do mangue** (`beforeVegetation` + `SmpOutpostGuard`), posicionar o conjunto de palafitas numa **boca de canal visível da água** fiel a `conceitos/ilha_do_mangue.png` e adicionar **5–7 estruturas aleatórias de mangue/pântano** (palafitas de pesca, passarelas iluminadas, barcos encalhados, cabanas de coletores, torres/ruínas sobre raízes) todas protegidas contra árvores!
2. **`ilha_do_circo`** *(prioridade 2 — `073a395` entregue hoje)*
   - Pavilhão monumental de 75×32×78 + chegada orientada (`073a395`).
   - **O que falta Flash:** garantir **0 árvores/folhas dentro da lona do circo e dos anexos** (`beforeVegetation` + `SmpOutpostGuard`), garantir fauna prevista e adicionar **5–7 estruturas aleatórias circenses/de feira** espalhadas pelo entorno (tendas secundárias, carroções, palcos abertos, barracas de jogos, acampamentos de artistas, postes iluminados) para a ilha ficar viva e fiel a `conceitos/ilha_do_circo.png`.
3. **`baratie`** *(`1028b3a` entregue hoje)*
   - Já está muito bonito em mar aberto (`x0_7xp0f`) + galerias largas e interiores equipados (`1028b3a`).
   - **O que falta Flash:** confirmar fidelidade de escala/silhueta às 6 imagens em `docs/smp/references/autor-1912/baratie/` (sem mini-versão — casco imponente, chapéu de chef legível, cozinha + salão equipados) e adicionar **2–4 elementos/embarcações/plataformas flutuantes interessantes ancoradas ao redor** (barcos de clientes, jangada de suprimentos, balsa de pesca) mantendo mar aberto (sem ilha de terra!).
4. **`ilha_das_mulheres`** *(`65a1e24` entregue hoje)*
   - Já está muito boa em `x0_7xp0f` + pomar florido rosa e cais com escada e lampiões (`65a1e24`).
   - **O que falta Flash:** garantir **0 árvores/troncos dentro das casas, torre e pistas de alvos** (`SmpOutpostGuard`) e adicionar **4–6 estruturas aleatórias interessantes** fora do núcleo (torres de vigia de arqueiras, pavilhões de treino, jardins/altares floridos, cabanas, pontes) para encher a ilha de exploração.

---

## 6. `ilha-05` · O que falta em cada ilha (4 únicas)

> **Transferência:** `bioma_rose_fields` passou para **`ilha-06`**. **Não editar mais `bioma_rose_fields`.**
> `ilha-05` tem apenas **4 ilhas**, sendo 2 já muito avançadas (`ilha_real_dominada` e `ilha_dos_palhacos`) — dá para arrasar em `ilha_do_cassino` e `ilha_pirata` e fechar tudo dentro de 1 hora!

1. **`ilha_do_cassino`** *(prioridade 1 — inspecionada em `9xh3du20` + `6872f26` entregue hoje)*
   - **Falha crítica vista em `9xh3du20`:** ainda estava usando o **placeholder minúsculo de telhado verde (`SQUARE`)** completamente **engolido pelas árvores rosa Skyris** (`mar.png` sem cassino/píer; `noite.png` toda copa rosa)!
   - **O que falta Flash:**
     - **ELIMINAR o placeholder pequeno!** Implantar um **edifício de cassino grande e imponente em escala cheia** (mods / 8 acervos / `F:/Structure Pack`), com **píer/varanda iluminada de frente para a enseada** visível do mar (`conceitos/ilha_do_cassino.png`), alvos e salão de jogos.
     - **Proteção total anti-árvore (`beforeVegetation` + `SmpOutpostGuard`)** para NENHUMA árvore Skyris nascer dentro ou tapando a fachada do cassino.
     - Adicionar **5–7 estruturas aleatórias interessantes** pela ilha (pousadas, tavernas, barracas de apostas, mirantes, fontes, clubes, acampamentos) todas protegidas contra árvores.
2. **`ilha_pirata`** *(prioridade 2 — ainda sem commit novo pós-`x0_7xp0f`)*
   - **Falha visual vista em `x0_7xp0f`:** o navio + píer estão legais, **mas o povoado atrás do porto ainda usa cabanas baixas de barro/adobe repetitivas numa praia plana** — zero cara de vila pirata escalonada de madeira, tavernas, toldos vermelhos, barris e bandeiras como em `conceitos/ilha_pirata.png`! Além disso, `posto-tent` estava escondido no meio de árvores.
   - **O que falta Flash:**
     - **Trocar o casario de adobe por construções piratas em madeira/tavernas/oficinas/casas escalonadas** na encosta voltada ao porto (mods / 8 acervos / `F:/Structure Pack`), com iluminação quente, bandeiras e cais vivo.
     - Adicionar **5–7 estruturas piratas aleatórias** espalhadas pela ilha (fortes/torres de vigia, cavernas/depósitos de contrabando, naufrágios, acampamentos de corsários, forjas) com **proteção anti-árvore (`beforeVegetation` + `SmpOutpostGuard`)** em todas!
3. **`ilha_dos_palhacos`** *(quase pronta! Inspecionada em `9xh3du20` + `72af167` entregue hoje)*
   - Em `9xh3du20`, a fachada costeira + esfera negra + pista ficaram ótimas; `72af167` já adicionou a máscara monumental iluminada na saída + grade da pista + correntes/estandartes!
   - **O que falta Flash:** garantir **0 árvores invadindo a fachada/arena** (`SmpOutpostGuard`) e adicionar **4–6 estruturas aleatórias temáticas bizarras/circenses** espalhadas pelas encostas ao redor (tendas menores, carruagens, torres de vigia, cabanas de palhaços, ruínas coloridas) para a ilha inteira ter o que explorar!
4. **`ilha_real_dominada`** *(quase pronta! Inspecionada em `9xh3du20` + `d3e22ee` entregue hoje)*
   - Em `9xh3du20`, castelo + 14 prédios da vila + 2 navios + `archery` (2 linhas livres!) + 19 baús + guarnição passaram **0 erros**; `d3e22ee` já trouxe ramais curvos + cais com pendões + velas piratas escuras com faixa vermelha!
   - **O que falta Flash:** apenas adicionar **4–6 estruturas aleatórias fora da vila** na floresta negra (postos avançados piratas, torres de vigia tomadas, acampamentos de saqueadores, ruínas da antiga corte, naufrágios na costa) todas com proteção anti-árvore (`beforeVegetation` + `SmpOutpostGuard`) — **sem mexer no castelo nem na vila que já estão ótimos!**

---

## 7. `ilha-06` · O que falta em TODAS as ilhas não-únicas/repetíveis de Salmoura (5 biomas ativos)

> **Escopo exclusivo da `ilha-06`:** **100% das ilhas não-únicas (repetíveis de bioma) ativas de Salmoura** (exceto `bioma_clover_plains`, que é preservada intocada como referência do autor).
> **Base Git pronta para `ilha-06`:** `codex/integracao-salmoura-1912` (atualizada pela principal com `9xh3du20` + `bioma_marsh@c46480b` + `bioma_baobab_savanna@9575996`).
>
> **Regra de arquitetura para `ilha-06` (`MASTER_PLAN.md` §6, §7, §11 + Operação Flash):**
> - Cada ilha repetível usa **seu bioma real de mod já instalado** (`preferred` em `smp.json`) e aparece **2+ vezes em Salmoura** (`repeatable: true` no `SmpAtlas` v2).
> - **Manter rigorosamente as particularidades de cada perfil** já definidas em `smp.json` (`ores`, `surface_mobs`, `cave_mobs`, `cave`) e aplicadas por `SmpEcology` + `NaturalChunkGenerator` — conferir no código/testes que nenhum animal ou minério proibido vaze e que os animais/recursos específicos do perfil realmente apareçam.
> - **NÃO impor uma vila urbana** onde o bioma é natural/selvagem, **MAS encher cada ocorrência com variedade rica de estruturas aleatórias interessantes compatíveis com o bioma** (5–8 peças distintas por bioma sorteadas/distribuídas por seed e por ocorrência, para que cada cópia do mesmo bioma no mapa seja surpreendente e diferente, em vez de sempre os mesmos 2 barraquinhos!).
> - **Proteção obrigatória contra árvores em estruturas:** TODA estrutura adicionada nos 5 biomas DEVE rodar em `beforeVegetation` + `SmpOutpostGuard` (ou proteção equivalente) para **ZERO árvores/folhas dentro das construções**!
> - **Sem ajustes finos!** Entregar os 5 biomas compilando e prontos dentro da janela de **1 hora (até 11h05)**.

| ID | Bioma de Mod (`preferred`) | Fauna / Minérios / Caverna (`smp.json`) | Estado Atual + O que falta na Operação Flash |
|---|---|---|---|
| **`bioma_marsh`** | `regions_unexplored:marsh` | **Superfície:** `frog`, `slime`, `tropical_fish` · **Caverna:** `bat`, `glow_squid` · **Minérios:** `copper_ore`, `coal_ore` · **Caverna:** `lush_caves` | Em `x0_7xp0f`, nenhum posto gerou e a ilha parecia morro pelado sem árvores de pântano/palafitas (`c46480b` já trouxe `SmpMarshFishing.java` na base). **Falta:** garantir assinatura arbórea/vegetal de brejo/pântano coerente com `conceitos/bioma_marsh.png` + **pool variado de 5–7 estruturas aleatórias de brejo** (palafitas de pesca, pontões, cabanas de junco, ruínas alagadas, torres de observação, barcos encalhados, posto de cartografia) com `beforeVegetation` + `SmpOutpostGuard` variando por ocorrência! |
| **`bioma_baobab_savanna`** | `biomeswevegone:baobab_savanna` | **Superfície:** `horse`, `alexsmobs:gazelle`, `armadillo` · **Caverna:** `skeleton`, `spider` · **Minérios:** `iron_ore`, `copper_ore` · **Caverna:** `dripstone_caves` | `9575996` já trouxe `SmpSavannaCamp.java` (`beforeVegetation` + `SmpOutpostGuard`) na base para `savanna_shelter` + `savanna_fold`. **Falta:** confirmar que baobás gigantes e fauna (`gazelle`, `armadillo`, `horse`) + minérios estão coerentes com `conceitos/bioma_baobab_savanna.png` e ampliar de apenas 2 peças para um **pool variado de 5–7 estruturas aleatórias de savana** (acampamentos nômades, torres de vigia de acácia, ruínas de pedra quente, poços/oásis, cercados, tendas comerciais) variando por ocorrência e protegidas contra árvores! |
| **`bioma_woodland`** | `biomesoplenty:woodland` | **Superfície:** `fox`, `chicken`, `pig` · **Caverna:** `spider`, `zombie` · **Minérios:** `iron_ore` · **Caverna:** `dripstone_caves` | **Já passou `0` erros em `9xh3du20`** (`fox_lodge` + `fox_fire` + riacho até a praia + `beforeVegetation` + `SmpOutpostGuard` já integrados na base!). **Falta:** manter o que passou e apenas adicionar **4–6 estruturas aleatórias de bosque** espalhadas pelo interior/encostas (cabanas de caçador/lenhador, torres de observação, ruínas cobertas de musgo, pontes de madeira, acampamentos, estábulos/celeiros pequenos) variando por ocorrência e protegidas contra árvores! |
| **`bioma_lavender_field`** | `biomesoplenty:lavender_field` | **Superfície:** `bee`, `rabbit`, `sheep` · **Caverna:** `bat`, `spider` · **Minérios:** `copper_ore` · **Caverna:** `dripstone_caves` | Hoje só gera `apiary` e `picnic`. **Falta:** preservar o campo vasto de lavanda + abelhas/coelhos/ovelhas fiel a `conceitos/bioma_lavender_field.png` e expandir para um **pool variado de 5–7 estruturas aleatórias campestres/florais** (apiários distintos, gazebos, moinhos pequenos, cabanas de apicultor/perfumista, ruínas floridas, celeiros pequenos, mirantes) variando por ocorrência e protegidas contra árvores (`beforeVegetation` + `SmpOutpostGuard`)! |
| **`bioma_rose_fields`** | `biomeswevegone:rose_fields` | **Superfície:** `bee`, `sheep`, `fox` · **Caverna:** `skeleton` · **Minérios:** `coal_ore` · **Caverna:** `lush_caves` | Hoje só tem `rose_bed` e `rose_dyer` (evidência antiga `i7fgten2`). **Falta:** preservar os roseirais exuberantes e abelhas/ovelhas/raposas e expandir para um **pool variado de 5–7 estruturas aleatórias temáticas de roseiral/jardim** (tendas de tintureiro, estufas/arcos de rosas, gazebos, cabanas de campo, ruínas de pedra, fontes, acampamentos) variando por ocorrência e protegidas contra árvores (`beforeVegetation` + `SmpOutpostGuard`)! |
