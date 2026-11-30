# Estimativa e planejamento

Técnica: **story points** (Fibonacci), estimados individualmente por comparação com a história de referência H2 (3 pontos). Velocidade usada para o plano: 13 pontos/semana, ou seja, cerca de 2,6 semanas para os 34 pontos.

## Estimado × realizado

Horas reais = tempo do autor, medido pelos horários da sessão de trabalho de 29 a 30/11/2026. A base do código, dos testes e dos documentos foi gerada com um assistente de IA (Claude); o tempo do autor foi gasto em decidir, revisar, executar, corrigir e publicar.

| História | Estimado (pts) | Entregue? | Horas reais do autor | O que o autor fez |
|---|---|---|---|---|
| Concepção prévia (tema e estrutura) | — | — | várias sessões ao longo de algumas semanas, sem registro de horas | Ideia do tema (antiga, com amigos) e estudo de como estruturá-lo segundo a proposta |
| H1 — Avaliar segurança de um prato (TDD) | 5 | Sim | ~0,5 h | Auto-inspeção do `SafetyEvaluator` e decisão das correções (achados 1, 2 e 4) |
| H2 — Buscar e ranquear restaurantes | 3 | Sim | ~0 h | Gerado por IA; validado pelos testes |
| H3 — API REST e tela de busca | 5 | Sim | ~0 h | Gerado por IA; validado pelos testes de API |
| H4 — Cenários BDD | 3 | Sim | ~0 h | Gerado por IA; validado pelo Cucumber |
| H5 — Pipeline com quality gates | 5 | Sim | ~0,7 h | Executar Maven/PIT no VS Code, publicar no GitHub, autenticação, proteção da `main` |
| H6 — Experimento de mutação e propriedades | 8 | Sim | ~0 h direto | Executado com IA; números confirmados pelo PIT na H5 |
| H7 — Relatório, slides e pitch | 5 | Sim | ~0,9 h | Leitura da proposta, decisões (stack, carta), revisão de relatório e slides, retrospectiva |
| **Total** | **34** | **34 entregues** | **~2 h na sessão + concepção prévia** | |

## Análise

O desvio é grande e na direção oposta à usual: o plano previa cerca de 2,6 semanas e o desenvolvimento levou cerca de 2 horas de trabalho do autor. A causa é o uso de IA generativa, que produziu a base do código, dos testes e dos documentos em minutos. Story points calibrados para desenvolvimento manual deixaram de prever o esforço.

O esforço real se deslocou de escrever código para **validar e corrigir**. Foi nessa etapa que apareceram os problemas que a geração não previu: dependências e Maven ausentes no ambiente, 2 alertas do SpotBugs, um defeito de severidade alta encontrado na auto-inspeção (data futura resultando em "Seguro") e um nome de método que o próprio autor interpretou errado.

**Lição para a próxima estimativa:** com IA, estimar separadamente (1) a geração, que é rápida, e (2) a validação, que inclui ambiente, revisão e correção, e reservar folga para a segunda. Ela concentrou o trabalho e os defeitos reais.
