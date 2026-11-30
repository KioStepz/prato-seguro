# Métricas e indicadores

| Métrica | Tipo | Meta | Valor atual | Fonte | Decisão que apoia |
|---|---|---|---|---|---|
| Mutation score do `domain` | Produto (adequação funcional) | ≥ 85% | 93,9% PIT após a 2ª revisão (139/148; força 95,9%); 92,8% na v1.0.0; 97,9% no mutador local | `experimento/resultados`, job PIT | Bloquear merge com testes fracos |
| Cobertura de ramos do `domain` | Produto | ≥ 85% | 94,4% (51/54) | job build | Bloquear merge |
| Falsos SEGURO conhecidos | Produto (segurança/confiabilidade) | 0 | 0 | propriedades P2–P5 | Release só com zero |
| Restaurantes sem informação / total da busca | Produto (completude dos dados) | ≤ 70% | medir por bairro (dados da comunidade OSM) | API | Incentivar marcações diet:* no OpenStreetMap e cadastro direto pelos restaurantes |
| Buscas sem resultado | Produto (uso) | ≤ 15% | `/actuator/metrics/pratoseguro.buscas` | Micrometer | Priorizar cadastro de restaurantes por restrição |
| Lead time (commit → main) | Processo (DORA) | ≤ 2 dias | ver PRs | GitHub | Quebrar histórias grandes |
| Frequência de deploy (releases) | Processo (DORA) | ≥ 1/semana | tags `v*` | GitHub Releases | Ajustar tamanho do lote |
| Taxa de falha de mudança | Processo (DORA) | ≤ 15% | commits `fix` / merges | Git | Reforçar revisão |
| Tempo da consulta ao OpenStreetMap | Produto (eficiência) | 1ª busca da região ≤ 15 s; seguintes ≤ 1 s | 13 s na 1ª (medido, `docs/desempenho-osm.md`); cache nas seguintes | Micrometer | Ajustar cache, raio e servidor espelho |
| Tempo do pipeline | Processo | ≤ 10 min | 1 min 33 s (CI #5, 30/11) | GitHub Actions | PIT incremental se passar |

Cobertura (preencher após rodar `mvn verify` em cada tag):

| Tag | Linhas `domain` | Ramos `domain` | Mutação local | Mutação PIT |
|---|---|---|---|---|
| v0.1.0 | __% | __% | 70,0% | __% |
| v1.0.0 | 99,1% (113/114) | 94,4% (51/54) | 95,7% | 92,8% (64/69) |

Medido em 29/11/2026 com `mvnw.cmd verify` e `pitest:mutationCoverage` (Windows, JDK 21). Para preencher a v0.1.0: `git checkout v0.1.0`, rodar os mesmos comandos e voltar com `git checkout main`.
