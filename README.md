# Prato Seguro

Encontre **restaurantes reais** perto de você (dados do OpenStreetMap), do mais próximo ao mais distante, com o veredito para a sua restrição alimentar: doença celíaca, intolerância à lactose, alergia a frutos do mar, peixe, amendoim, castanhas, ovo ou soja.

Projeto A3 de **Gestão e Qualidade de Software (2026/2)**, caminho **Solução nova**, Carta de Inovação **Teste além da cobertura**.

> Se este software falhar, um celíaco pode comer glúten achando que o prato era seguro. Por isso a regra central do sistema é: **na dúvida, nunca "Seguro"**.

## Como rodar

### 1. Credencial do login com Google (uma vez só)

1. Acesse [console.cloud.google.com](https://console.cloud.google.com), crie um projeto (ex.: `prato-seguro`).
2. Em **APIs e serviços → Tela de consentimento OAuth** (ou **Google Auth Platform → Branding**): tipo **Externo**, nome do app e seu e-mail. Em **Público/Usuários de teste**, adicione o seu Gmail.
3. Em **Credenciais → Criar credenciais → ID do cliente OAuth** (ou **Google Auth Platform → Clientes → Criar cliente**): tipo **Aplicativo da Web**.
4. Em **URIs de redirecionamento autorizados**, adicione exatamente: `http://localhost:8080/login/oauth2/code/google`
5. Copie o **ID do cliente** e a **chave secreta**. Na raiz do projeto, copie `segredos.exemplo.properties` para `segredos.properties` e cole os dois valores. Esse arquivo está no `.gitignore` e nunca vai para o GitHub.

### 2. Rodar

Requisitos: Java 21. Maven 3.9+ é opcional: no Windows, `mvnw.cmd` baixa o Maven na primeira execução.

```bash
mvn spring-boot:run          # sobe em http://localhost:8080   (Windows sem Maven: mvnw.cmd spring-boot:run)
mvn verify                   # testes (JUnit + Cucumber), cobertura, análise estática e gates
mvn verify -Pmutacao         # tudo acima + teste de mutação (PIT) com gate de 85%
```

Relatórios gerados:

| Relatório | Caminho |
|---|---|
| Cobertura (JaCoCo) | `target/site/jacoco/index.html` |
| Cenários BDD (Cucumber) | `target/cucumber-report.html` |
| Mutação (PIT) | `target/pit-reports/index.html` |
| Análise estática (SpotBugs) | `target/spotbugsXml.xml` |

### API

| Método | Rota | Exemplo |
|---|---|---|
| GET | `/api/restricoes` | lista as restrições aceitas |
| GET | `/api/restaurantes` | `/api/restaurantes?restricoes=CELIACO&lat=-23.5614&lon=-46.6559&raioKm=5` — restaurantes reais do OpenStreetMap, do mais perto ao mais longe, com `veredito`, `motivos`, `distanciaKm`, `mapsUrl` e `osmUrl` |
| GET | `/api/preparar` | `/api/preparar?lat=-23.5614&lon=-46.6559` — começa a consulta ao OpenStreetMap em segundo plano (responde 202) |
| GET | `/api/eu` | nome, e-mail e foto do usuário logado |
| GET | `/api/local` | `/api/local?q=Avenida Paulista` — converte endereço digitado em coordenadas (Nominatim) |
| GET | `/actuator/health`, `/actuator/metrics/pratoseguro.buscas` | saúde e métrica de buscas com/sem resultado |

Todas as rotas exigem login com conta Google (Spring Security OAuth2), menos `/login.html` e `/actuator/health`; sem login, a API responde 401.

Os dados de restaurantes vêm do [OpenStreetMap](https://www.openstreetmap.org/copyright) (© colaboradores, licença ODbL), consultado pela API Overpass; endereços digitados são convertidos pelo Nominatim. Os testes automatizados não acessam a internet: a integração é substituída por um dublê.

## Regras do módulo crítico (`SafetyEvaluator`)

### Restaurantes reais (declaração do restaurante no OpenStreetMap)

| Marcação para o alérgeno do perfil | Veredito |
|---|---|
| `only` (cardápio 100% livre), por exemplo `diet:gluten_free=only` | **SEGURO** para esse alérgeno |
| `yes` / `limited` (tem opções) | **ATENÇÃO**: contaminação cruzada não informada |
| `no` (declara não ter opções) | **INSEGURO** |
| sem marcação | **DESCONHECIDO** (nunca Seguro) |

Com várias restrições, vence o pior: INSEGURO > DESCONHECIDO > ATENÇÃO > SEGURO. `diet:vegan` também informa lactose, ovo, peixe e frutos do mar; restaurante 100% vegetariano vale no máximo ATENÇÃO para peixe e frutos do mar (dedução, ingredientes prontos podem ter derivados). Nada é deduzido sobre glúten. Todo SEGURO de restaurante vem com o aviso de que a informação do OpenStreetMap não tem data: confirme no local.

### Pratos (modelo por prato, usado quando o restaurante declara o cardápio)

| Situação do prato | Veredito |
|---|---|
| Restaurante não declarou alérgenos | **DESCONHECIDO** (nunca Seguro) |
| Contém um alérgeno do perfil | **INSEGURO** |
| Pode conter traços e a restrição é severa (celíaco, alergias) | **INSEGURO** |
| Pode conter traços e a restrição é leve (lactose, por padrão) | **ATENÇÃO** |
| Informação verificada há mais de 180 dias (ou sem data) | **ATENÇÃO** |
| Nenhum dos casos acima | **SEGURO** |

## Estrutura

```
src/main/java/br/com/pratoseguro/
  domain/        regras de negócio em Java puro (módulo crítico, alvo dos gates)
  api/           controller REST e DTOs
  osm/           integração com o OpenStreetMap (Overpass e Nominatim)
  config/        ligação do domínio com o Spring
src/main/resources/static/index.html   tela de busca
src/test/java/.../domain/              testes unitários (TDD) e baseados em propriedades
src/test/resources/features/           cenários BDD em português (Gherkin)
experimento/                           Carta de Inovação: mutador local e resultados
docs/                                  plano de testes, atas, mudanças, retrospectiva
.github/workflows/                     CI com quality gates e release
```

## Quality gates (bloqueiam o merge)

| Gate | Meta | Ferramenta |
|---|---|---|
| Testes unitários, de API e BDD | 100% passando | JUnit 5, Cucumber |
| Cobertura de linhas do pacote `domain` | ≥ 90% | JaCoCo |
| Cobertura de ramos do pacote `domain` | ≥ 85% | JaCoCo |
| Mutation score do pacote `domain` | ≥ 85% | PIT |
| Bugs de prioridade média/alta | 0 | SpotBugs |

Para o gate bloquear de fato, ative em **Settings → Branches → Branch protection rules** da `main`: *Require a pull request before merging* e *Require status checks to pass* com os jobs `Build, testes, cobertura e análise estática` e `Quality gate de mutação (PIT)`.

## Fluxo de trabalho (trunk-based)

- `main` sempre verde e implantável.
- Branches curtas `feature/<assunto>`, `fix/<assunto>`, `experimento/<assunto>`, com vida de no máximo 2 dias, integradas por pull request.
- Commits no padrão Conventional Commits (`feat`, `fix`, `test`, `refactor`, `ci`, `docs`). No TDD, `test(red)` e `feat(green)` marcam o ciclo.
- Tags semânticas: `v0.1.0` = linha de base do experimento; `v1.0.0` = versão após o experimento. Cada tag `v*` gera uma release com o jar.

Justificativa: time pequeno, prazo de semanas e um único produto implantável. Git Flow traria branches de longa duração (`develop`, `release/*`) sem ganho para esse contexto.

## Autor

Caio Passos Duarte Vicente · RA 825145068
