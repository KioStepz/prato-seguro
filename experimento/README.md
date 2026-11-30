# Experimento — Carta de Inovação "Teste além da cobertura"

## Hipótese

> Acreditamos que **testes de mutação guiando testes baseados em propriedades e de valor limite** vão **elevar o mutation score do pacote `domain` de ~70% para pelo menos 85%** e **detectar defeitos de segurança que a suíte TDD com cobertura alta não detecta**, e saberemos pelo **relatório de mutação (mutador local e PIT no CI) e pela reinserção de um defeito real**.

## Método

1. **Linha de base** (tag `v0.1.0`): suíte construída com TDD (8 testes, 1 exemplo por regra). Mutação medida sobre `SafetyEvaluator`, `UserProfile`, `RestaurantFinder` e `Dish`.
2. **Intervenção 1**: 5 propriedades de segurança (P1–P5) verificadas em 2.000 casos aleatórios com semente fixa (`SafetyEvaluatorPropertiesTest`).
3. **Intervenção 2**: casos de valor limite e partição de equivalência escritos a partir de cada mutante sobrevivente (`SafetyEvaluatorBoundaryTest`, `UserProfileTest`, `DishTest`, novos casos em `RestaurantFinderTest`).
4. **Controle**: suíte da linha de base rodada contra o código final, para separar o efeito da suíte do efeito da mudança de código.
5. **Defeito real**: o `SafetyEvaluator` da `v0.1.0` (com o defeito dos traços) foi recolocado no código final e as duas suítes foram executadas.

Ferramenta: `experimento/mutacao_local.py` (operadores equivalentes ao grupo STRONGER do PIT: fronteira condicional, negação, operador lógico, remoção de condicional, valor de retorno, constante, remoção de chamada). Número oficial no CI: job `Quality gate de mutação (PIT)`.

## Resultados (mutador local)

| Medição | Testes de domínio | Mutantes válidos | Mortos | Sobreviventes | Score | Arquivo |
|---|---|---|---|---|---|---|
| Linha de base (`v0.1.0`) | 8 | 40 | 28 | 12 | **70,0%** | `resultados/01-linha-de-base.*` |
| + propriedades P1–P5 | 13 | 46 | 35 | 11 | **76,1%** | `resultados/03-com-propriedades.*` |
| + valor limite e partição | 33 | 46 | 44 | 2 | **95,7%** | `resultados/04-final.*` |
| Controle: suíte de base no código final | 8 | 46 | 32 | 14 | **69,6%** | `resultados/05-controle-*` |

Os 2 sobreviventes finais são **equivalentes** (trocar `>` por `>=` ao comparar severidades/vereditos iguais não altera o resultado). Desconsiderando-os, a suíte mata 100% dos mutantes não equivalentes.

### Defeito real encontrado

As propriedades **P4** e **P5** falharam na primeira execução (`resultados/02-propriedades-red.txt`): com dois alérgenos do perfil em "pode conter", o avaliador retornava no primeiro. Se ele era de restrição leve, o prato saía **ATENÇÃO** mesmo com traço de alérgeno **severo** (ex.: crustáceos para alérgico a frutos do mar). Commits `test(red)` e `fix(green)` no branch `experimento/mutacao-e-propriedades`.

| Suíte | Falhas ao reinserir o defeito |
|---|---|
| TDD da linha de base (8 testes) | **0** — defeito passa despercebido |
| Final (33 testes) | **4** — `tracoLeveESevero`, `motivosCompletos`, P4, P5 |

### Resultado oficial do PIT (v1.0.0)

| Medida | Valor |
|---|---|
| Mutantes gerados (STRONGER) | 69 |
| Mortos | 64 |
| Sobreviventes | 2 |
| Sem cobertura | 3 |
| **Mutation score** | **92,8%** (gate: 85%) |

Os 5 não mortos: 1 em `SafetyEvaluator:60` (equivalente, o mesmo apontado pelo mutador local) e 4 em `UserProfile:45`, na comparação de severidade entre restrições que cobrem o mesmo alérgeno. Hoje nenhum alérgeno pertence a duas restrições, então o ramo é inalcançável com os dados atuais; ele passa a importar com a SM-02 (APLV), que deve vir com testes para esse caso.

## Conclusão

Hipótese confirmada nas duas partes. O controle mostra que o ganho vem da suíte, não da mudança no código (69,6% vs 95,7% sobre o mesmo código). O defeito real não era um mutante: nenhum operador clássico o gera. Foi a propriedade de monotonicidade (P5) que o achou, e os mutantes sobreviventes guiaram os casos de valor limite. As duas técnicas se complementam.

**Limitações**: o mutador local tem menos operadores que o PIT (46 contra 69 mutantes); o número oficial é o do PIT, 92,8%. A cobertura da `v0.1.0` ainda precisa ser medida (`docs/metricas.md`).

## Próximo passo

- Migrar o gerador próprio para **jqwik** (shrinking automático do contraexemplo).
- Rodar PIT de forma incremental só nos arquivos alterados do PR (`withHistory`) para manter o pipeline rápido.
- Reaproveitamento por outra equipe: copiar `mutacao_local.py`, ajustar `ALVOS`/`PACOTE` e o comando de teste; a lista de sobreviventes vira backlog de casos de teste.
