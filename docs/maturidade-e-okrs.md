# Mini-diagnóstico MPS.BR e roadmap de melhoria

Referência: MPS.BR (MR-MPS-SW), nível **G — Parcialmente Gerenciado** (processos Gerência de Projetos e Engenharia de Requisitos) e práticas de nível **F** (Garantia da Qualidade, Gerência de Configuração, Medição).

| Processo | Situação | Evidência | Lacuna |
|---|---|---|---|
| Gerência de Projetos (G) | Parcial | `docs/estimativa.md`, histórico de commits | Acompanhamento semanal de esforço não registrado |
| Engenharia de Requisitos (G) | Parcial | Cenários BDD, regras no README | Sem rastreabilidade formal requisito → teste |
| Gerência de Configuração (F) | Atendido | Trunk-based, tags, releases, CI | — |
| Garantia da Qualidade (F) | Parcial | Gates no CI, ata de revisão | Auditoria de processo feita uma vez |
| Medição (F) | Parcial | `docs/metricas.md`, métrica Micrometer | Métricas DORA ainda manuais |

**Conclusão:** o grupo atende boa parte do nível G e parte do F; o próximo passo natural é fechar G com acompanhamento de projeto e rastreabilidade.

## OKRs de qualidade (próximo semestre)

**O1 — Nenhum usuário recebe um falso "Seguro".**
- KR1: 0 falsos SEGURO em produção (canal de reporte no app).
- KR2: mutation score do `domain` ≥ 90% no PIT em todo PR.
- KR3: SM-02 (APLV) entregue com propriedades próprias.

**O2 — Entregar com fluxo previsível.**
- KR1: lead time mediano ≤ 1 dia.
- KR2: pipeline ≤ 8 min com PIT incremental.
- KR3: 1 release por semana.
