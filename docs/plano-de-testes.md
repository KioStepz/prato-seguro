# Plano de testes (IEEE 829, versão enxuta)

| Campo | Conteúdo |
|---|---|
| Identificador | PT-PRATOSEGURO-01 |
| Itens de teste | `domain` (SafetyEvaluator, RestaurantFinder, UserProfile, Dish, GeoPoint, DietDeclaration), leitor do OpenStreetMap (`osm`), API REST (`/api/restaurantes`, `/api/restricoes`), tela `index.html` |
| Funcionalidades testadas | Veredito do prato (5 regras), busca e ranking, validação do perfil, contrato da API |
| Fora do escopo | Chamadas reais ao OpenStreetMap (verificadas manualmente; nos testes, dublê), cadastro de restaurantes, desempenho sob carga, navegadores antigos |
| Abordagem | Pirâmide: unitários + propriedades (base) → API com MockMvc (meio) → BDD em Gherkin (topo). Mutação como critério de adequação da suíte do domínio |
| Critério de aprovação | Todos os testes passam; gates do pipeline atingidos (cobertura 90/85, mutação ≥ 85%, 0 bugs SpotBugs médios/altos) |
| Critério de suspensão | Build quebrado na `main` → ninguém integra até corrigir |
| Entregáveis | Relatórios JaCoCo, PIT, Cucumber, Surefire (artefatos do CI) |
| Ambiente | Java 21, Maven 3.9, GitHub Actions `ubuntu-latest` |
| Riscos | Falso SEGURO (crítico); dados desatualizados do restaurante; mutantes equivalentes inflando sobreviventes |

## Pirâmide de testes

| Nível | Quantidade | Onde |
|---|---|---|
| Unitários de exemplo (TDD + limites) | 63 | `src/test/java/.../domain/*Test.java` |
| Propriedades (2.000 casos cada) | 5 | `SafetyEvaluatorPropertiesTest` |
| API (Spring + MockMvc, OSM substituído por dublê) | 11 | `api/RestaurantControllerTest` |
| Segurança (login Google simulado) | 6 | `api/SegurancaTest` |
| Integração OpenStreetMap (leitor JSON e servidor espelho, sem internet) | 9 | `osm/OsmJsonTest`, `osm/OsmHttpGatewayTest` |
| BDD (cenários Gherkin) | 8 execuções (6 cenários, um deles esquema com 3 exemplos) | `src/test/resources/features` |

## Caixa preta — partições de equivalência

| Entrada | Classes válidas | Classes inválidas |
|---|---|---|
| Perfil | 1 restrição; várias; com severidade alterada | vazio; nulo (→ erro 400 na API) |
| Declaração do restaurante | declarado | não declarado (→ DESCONHECIDO) |
| `contém` × perfil | sem interseção; com interseção (→ INSEGURO) | — |
| `pode conter` × perfil | sem interseção; interseção leve (→ ATENÇÃO); interseção severa (→ INSEGURO); leve + severa (→ INSEGURO) | — |
| Data de verificação | ≤ 180 dias | > 180 dias; nula; no futuro (→ ATENÇÃO) |

## Caixa preta — valores limite (prazo de 180 dias)

| ID | Dias desde a verificação | Esperado | Teste |
|---|---|---|---|
| VL-01 | 0 | SEGURO | `zeroDias` |
| VL-02 | 179 | SEGURO | `cento79Dias` |
| VL-03 | 180 | SEGURO | `cento80Dias` |
| VL-04 | 181 | ATENÇÃO + motivo | `cento81Dias` |
| VL-05 | sem data | ATENÇÃO | `semData` |
| VL-07 | amanhã (futuro) | ATENÇÃO + motivo | `dataNoFuturoUmDia` |
| VL-08 | 1 ano no futuro | ATENÇÃO | `dataNoFuturoUmAno` |

## Caixa branca

Critério: **cobertura de decisão (ramos)** ≥ 85% no pacote `domain`, medida pelo JaCoCo e aplicada como gate. Como cobertura não garante asserções fortes, a adequação é confirmada por **mutação ≥ 85%** (PIT). Caminhos de `SafetyEvaluator.evaluate`:

1. não declarado → DESCONHECIDO
2. contém alérgeno → INSEGURO
3. traço severo → INSEGURO
4. só traços leves → ATENÇÃO
5. sem alérgenos + informação antiga/sem data → ATENÇÃO
6. sem alérgenos + informação atual → SEGURO

Todos os 6 caminhos são exercitados por testes de exemplo e pelas propriedades.

## Roteiro de execução

1. `mvn verify` localmente antes de abrir o PR.
2. Abrir PR para `main` → CI roda os jobs de build/testes e de mutação.
3. Revisor confere relatórios (artefatos do CI) e o checklist de revisão (`docs/atas/`).
4. Merge só com os dois jobs verdes.
