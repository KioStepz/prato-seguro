# Solicitações de mudança

| ID | Solicitação | Tipo (ISO/IEC 14764) | Impacto | Módulos afetados | Decisão |
|---|---|---|---|---|---|
| SM-01 | Prato com traço leve + traço severo aparecia como ATENÇÃO | **Corretiva** | **Alto** — falso negativo de risco para alérgicos | `SafetyEvaluator` | Feita (`fix(green)` no branch do experimento) |
| SM-02 | Separar **alergia à proteína do leite (APLV)** de intolerância à lactose: produto "zero lactose" ainda pode ter proteína do leite | **Adaptativa/evolutiva** | **Alto** — muda o modelo (`Allergen.LEITE`, nova `Restriction`) e os dados dos restaurantes | `Allergen`, `Restriction`, repositório, tela | Próxima release (v1.1) |
| SM-03 | Avaliações de usuários com a mesma restrição ("comi aqui e passei bem") | **Perfectiva** | Médio — novo agregado e moderação | nova entidade `Review`, API, tela | Backlog |
| SM-04 | Trocar dados em memória por PostgreSQL com migrações (Flyway) | **Preventiva** | Médio — sem mudança de regra; exige testes de integração (Testcontainers) | `repository`, configuração, CI | Backlog |
| SM-05 | Data de verificação no futuro fazia o prato aparecer como SEGURO (achado 1 da auto-inspeção de 30/11) | **Corretiva** | **Alto** — falso "Seguro" por erro de digitação do restaurante | `SafetyEvaluator` | Feita (`925e250` red, `84d879e` green) |
