# Coordenação entre contas do SMP

O cadastro local fica em [contas.json](contas.json). Ele conta contas **cadastradas nesta equipe**. Use apelidos e mantenha senhas e dados de login fora do projeto. A configuração inicial tem uma conta principal e zero trabalhadoras.

```powershell
python tools/smp_coordenacao.py listar
python tools/smp_coordenacao.py cadastrar ilha-01
python tools/smp_coordenacao.py cadastrar ilha-02
python tools/smp_coordenacao.py listar
```

Cada cadastro cria uma caixa Markdown em `caixas/`. A principal escreve nas seções **Ordens** e **Feedback**. A trabalhadora escreve em **Devolutivas**. Use uma entrada nova por atualização, com data, ID da ordem e IDs das ilhas. Cada ordem passa por atribuição, entrega, integração, QA e feedback. A caixa guarda esse histórico.

1. Na conta principal, use [PROMPT_PRINCIPAL.md](PROMPT_PRINCIPAL.md) e siga a [ordem de integração e QA](caixas/principal.md).
2. Cole o mesmo [PROMPT_TRABALHADOR.md](PROMPT_TRABALHADOR.md) em cada nova sessão trabalhadora. Ela cadastra o ID, cria a worktree e registra tudo na caixa. Os comandos de cadastro acima também estão disponíveis para administração manual.
3. Os prompts assumem o checkout compartilhado em `C:/Projetos/Mod/PiratesWorldGen` no mesmo PC. Todas as sessões leem e escrevem suas caixas ali. Combine as edições para preservar mensagens escritas em paralelo. Em PCs diferentes, publique as branches e as mensagens por Git privado e sincronize a caixa antes de editar. As sessões consultam as caixas quando são acionadas.

O cadastro e os arquivos de coordenação ficam separados do mod. O utilitário cria a caixa e registra o ID localmente.
