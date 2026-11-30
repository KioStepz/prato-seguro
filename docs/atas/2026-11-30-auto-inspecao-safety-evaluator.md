# Ata de revisão — Auto-inspeção do `SafetyEvaluator`

| Campo | Valor |
|---|---|
| Tipo | Auto-inspeção guiada por checklist |
| Data | 30/11/2026 |
| Horário | 00:08 às 00:33 (25 min) |
| Artefato revisado | `src/main/java/br/com/pratoseguro/domain/SafetyEvaluator.java` (commit `5eda85b`, tag `v1.1.0`) |
| Autor | Caio Passos Duarte Vicente |
| Revisor | Caio Passos Duarte Vicente, com perguntas do checklist conduzidas por um assistente de IA (Claude) |

## Checklist

| # | Pergunta | Resultado |
|---|---|---|
| 1 | Algum caminho pode devolver SEGURO sem a informação necessária? | **Não aprovado**: data de verificação no futuro resultava em SEGURO (achado 1) |
| 2 | Todos os alérgenos do perfil são considerados, não só o primeiro? | Aprovado: o laço de traços percorre todos e guarda o pior veredito |
| 3 | Valores limite têm teste? | Aprovado com ressalva: 0/179/180/181 dias e sem data têm teste; data futura não tinha (achado 1) |
| 4 | Mensagens de motivo são compreensíveis para o usuário final? | Ajustar: nomes internos dos alérgenos sem acento (achado 2) |
| 5 | Nomes e responsabilidades estão claros? | Ajustar: `checkFreshness`/`isOutdated` foram lidos pelo revisor como validade dos ingredientes (achado 4); idioma misto aceito (achado 3) |
| 6 | Relatórios do CI foram verificados? | Aprovado: JaCoCo 99,1% linhas / 94,4% ramos; PIT 92,8%; SpotBugs com 2 alertas corrigidos, agora 0 |

## Achados

| # | Descrição | Severidade | Decisão | Status |
|---|---|---|---|---|
| 1 | Data de verificação no futuro (ex.: erro de digitação 2027) é tratada como recente: `DAYS.between` dá negativo e o prato pode aparecer como SEGURO | Alta (falso "Seguro") | Corrigir: data futura é inválida e resulta em ATENÇÃO | Corrigido — `925e250` (red), `84d879e` (green); testes VL-07 e VL-08 |
| 2 | Mensagens mostravam nomes internos (`GLUTEN`, `CRUSTACEOS`) sem acento e com termo técnico | Baixa (usabilidade) | Corrigir só o texto exibido | Corrigido — `Allergen.nomeExibicao()` |
| 3 | Código mistura inglês e português nos nomes | Baixa | Manter: não afeta o usuário e o time está habituado com inglês | Aceito |
| 4 | `checkFreshness` e `isOutdated` sugerem validade dos ingredientes, mas tratam da idade da informação de alérgenos | Baixa (manutenibilidade) | Documentar com comentário; não renomear perto da entrega | Corrigido — Javadoc nos dois métodos |

## Verificação após as correções

- 35 testes do domínio verdes (2 novos: VL-07 e VL-08).
- Mutador local: 96,1% (49/51); os 2 sobreviventes são os mesmos equivalentes já conhecidos.
- `mvnw.cmd verify -Pmutacao` completo: a executar pelo autor antes do push.

## Decisão

(x) Aprovado com ajustes — os ajustes 1, 2 e 4 foram feitos na mesma sessão.
