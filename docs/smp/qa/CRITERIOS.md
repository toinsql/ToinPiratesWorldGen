# qa/CRITERIOS

## 19. Fase 16 — Testes visuais e funcionais de cada ilha

A validação será uma etapa obrigatória da produção.

O projeto já possui ferramentas de GameTests, geração de mapas de bioma, cortes verticais e captura automática de cenas. Elas serão ampliadas para o novo catálogo.

### Inspeção individual

Cada ilha terá as seguintes evidências:

1. Vista aérea completa.
2. Aproximação pelo mar.
3. Vista da praia.
4. Interior da ilha.
5. Estruturas principais.
6. Cavernas e cortes subterrâneos.
7. Visão noturna.
8. Eventos climáticos, quando aplicável.

### Critérios de aprovação

- Toda ilha deve ter [composição cinematográfica](reports/QA_MONTANHAS.md) coerente com a escala, mesmo quando plana. Registrar como a vista muda do convés até o interior, com elementos próximos, intermediários e distantes. Conferir a composição sem depender de shaders.
- Conferir que o repertório dos biomas dos mods enriqueça as transições de solo, as manchas de flora e os contornos sem introduzir recursos ou fauna proibidos.
- Na capital habitada, rejeitar ruínas, destroços, casas abandonadas e interiores degradados.

- A ilha é reconhecível de longe.
- A silhueta corresponde à referência.
- O litoral combina com o terreno.
- Não existem cortes artificiais indesejados.
- Árvores e estruturas estão apoiadas corretamente.
- Vilas possuem caminhos utilizáveis.
- Portos permitem atracação.
- Os recursos autorizados realmente aparecem.
- Recursos proibidos não aparecem.
- A fauna pertence ao ambiente.
- Os monstros subterrâneos respeitam a profundidade.
- Existe um motivo concreto para visitar a ilha.
- A recompensa compensa o risco.
- Existe uma forma de entrar e sair.
- A geração funciona em diferentes seeds.

### Testes automatizados

- Validar pelo menos 100 seeds matematicamente.
- Gerar mapas e cortes de três seeds completas do layout.
- Verificar todas as ilhas obrigatórias, rotas e estruturas únicas.
- Testar a distribuição dos minérios por amostras de chunks.
- Testar persistência e reinicialização.
- Verificar ausência de ciclos entre features.
- Testar desconexões, morte, recuperação e roubo de Angel Pieces.
- Simular exploração simultânea.
- Testar travessias com tripulação, carga e máquinas ativas.
- Verificar os presets antigos contra regressões.

### Comandos de validação

```powershell
.\gradlew.bat compileJava
.\gradlew.bat runGameTestServer
.\gradlew.bat runClientLite
.\gradlew.bat runClientModpack
.\gradlew.bat runServer
.\gradlew.bat build
```

Criar também comandos administrativos de desenvolvimento para localizar, visitar, inspecionar e exportar relatórios de cada ilha.

Os testes deverão ocorrer em mundos descartáveis e perfis próprios, preservando o mundo pessoal e a instância principal do usuário.

---

### Ocorrência e distância entre ilhas

- Cada marco com identidade própria ocupa uma posição exclusiva no mapa inteiro por seed. A Rosquinha e a Árvore da Vida são exemplos. O Reino Central é fixo. O grupo dos Náufragos reserva exatamente quatro praias.
- Ilhas definidas apenas por biomas dos mods são repetíveis. Cada perfil deve aparecer pelo menos duas vezes no mar permitido, com suas próprias listas explícitas de minérios, criaturas de superfície e criaturas de caverna. Lista vazia proíbe a origem local. Continuam livres o transporte, o processamento e o comércio.
- Reservar os marcos antes de preencher as vagas. Distribuir cópias por frequência e distância, evitando vizinhas iguais e considerando também o bioma usado por marcos próximos. Se faltar espaço para as ocorrências obrigatórias, apontar o mar e a capacidade.
- Validar em 100 seeds a contagem de cada identidade, as exceções fixas, a distância mínima observada entre cópias, a estabilidade da carta e as permissões locais. Conferir a geração real com o modpack em etapa separada.

