# Retrospectiva

**Data:** 30/11/2026, das 00:40 às 00:47 · **Participante:** Caio Passos Duarte Vicente (projeto individual), com perguntas conduzidas por um assistente de IA (Claude)

## Dados levados para a reunião

- Mutation score 70,0% → 95,7% (mutador local) e 92,8% no PIT oficial.
- 1 defeito de segurança encontrado por propriedades depois de a suíte TDD estar verde, e 1 de severidade alta encontrado na auto-inspeção.
- Estimado × realizado: 34 pontos (~2,6 semanas previstas) contra ~2 h de sessão do autor (`docs/estimativa.md`).

## O que funcionou / o que não funcionou / o que vamos mudar

| Funcionou | Não funcionou | Vamos mudar |
|---|---|---|
| Tema vindo de uma ideia própria, antiga, com amigos: motivação e clareza sobre o problema real | Configuração do ambiente: Maven ausente, autenticação no GitHub, plugin do VS Code chamando o PIT pelo nome errado | Montar e testar o ambiente antes de escrever código |
| Erros encontrados (SpotBugs, data futura) foram corrigidos no mesmo dia | Entender partes geradas com IA levou tempo, por exemplo o `checkFreshness` interpretado como validade dos ingredientes | Ler e explicar cada parte gerada por IA antes de seguir |
| O projeto fluiu do começo ao fim, mesmo sendo feito sozinho | Estruturação demorada: a conclusão ficou muito perto da entrega e da apresentação | Checkpoints semanais com meta definida; trabalhar em grupo |

## Ações

| # | Ação | Quando | Como saber se foi feita |
|---|---|---|---|
| 1 | Formar ou entrar em um grupo e definir quem faz o quê na formação | 1ª semana do próximo semestre | Grupo registrado com papéis definidos |
| 2 | Montar e testar o ambiente (Java, Maven, Git, GitHub, CI) antes de escrever código; ler e explicar cada parte gerada por IA antes de seguir | 1ª semana do projeto | Primeiro `verify` verde no GitHub Actions até o fim da 1ª semana |
| 3 | Dividir o projeto em checkpoints semanais com meta definida | Desde o início do projeto | Pipeline completo verde até a metade do prazo |

## Lição principal

> "Organização é o melhor método para um trabalho saudável e funcional!"
