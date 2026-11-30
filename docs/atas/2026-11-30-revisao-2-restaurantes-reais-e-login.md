# Ata de revisão — 2ª revisão: restaurantes reais, OpenStreetMap e login

| Campo | Valor |
|---|---|
| Tipo | Revisão das mudanças (delta) guiada por checklist |
| Data | 30/11/2026 |
| Horário | 03:31 às 03:50 (19 min) |
| Revisão anterior | [Auto-inspeção do `SafetyEvaluator`](2026-11-30-auto-inspecao-safety-evaluator.md) — continua válida para as regras de pratos, que não mudaram |
| Artefatos revisados | `domain/DietDeclaration`, `domain/DietSupport`, `SafetyEvaluator.evaluatePlace`, `osm/OsmJson`, `osm/OsmHttpGateway`, `config/SecurityConfig` (versão publicada no CI #5, commit `e59017c`) |
| Motivo | Mudanças SM-07, SM-08 e SM-09 entraram depois da 1ª revisão e não tinham sido revisadas |
| Autor | Caio Passos Duarte Vicente |
| Revisor | Caio Passos Duarte Vicente, com perguntas do checklist conduzidas por um assistente de IA (Claude) |

## Checklist

| # | Pergunta | Resultado |
|---|---|---|
| 1 | Algum caminho devolve SEGURO para restaurante sem a informação necessária? | **Ajustar**: a marcação "only" do OpenStreetMap não tem data (achado 1) |
| 2 | A gravidade da restrição é levada em conta? | Aprovado com justificativa: não é, por decisão de projeto (achado 2) |
| 3 | As deduções vegano/vegetariano estão corretas? | **Ajustar**: vegetariano dava SEGURO para peixe só por dedução (achado 3). Vegano → lactose e "vegano não diz nada sobre glúten" aprovados |
| 4 | As mensagens são compreensíveis para o usuário? | Aprovado; nova mensagem para o caso vegetariano (achado 4) |
| 5 | O app diferencia "não achei nada" de "não consegui buscar"? | Corrigido antes da revisão (achado 5, defeito encontrado em teste manual) |
| 6 | Login e segredos | Aprovado: `segredos.properties` conferido fora do repositório pelo autor; 2 defeitos pegos pelos testes automáticos (achado 6) |
| 7 | O CI passou? | Aprovado: CI #5 verde, jobs "Build, testes, cobertura e análise estática" (51 s) e "Quality gate de mutação (PIT)" (37 s); 4 avisos de versão das actions (achado 7) |

## Achados

| # | Descrição | Severidade | Decisão do autor | Status |
|---|---|---|---|---|
| 1 | Restaurante marcado "only" aparece SEGURO, mas o app não sabe quando a marcação foi feita (nos pratos, informação com mais de 180 dias não dá SEGURO) | Média | Manter o veredito e avisar que a informação não tem data e vale confirmar no local | Corrigido — todo SEGURO de restaurante traz o motivo "Informação do OpenStreetMap sem data de verificação: confirme no local antes de pedir" (testes `totalmenteSemGluten`, `avisoSemDataSoNoSeguro`) |
| 2 | Em restaurantes, "tem opções" é ATENÇÃO mesmo para restrição severa (nos pratos, traço + severa = INSEGURO) | Baixa | Aceito: "o propósito do atenção é avisar que tem, mas sem garantir segurança sobre contaminação cruzada" | Aceito — justificativa registrada no Javadoc de `evaluatePlace` |
| 3 | Restaurante 100% vegetariano saía SEGURO para peixe e frutos do mar só por dedução; ingredientes prontos podem ter derivados (ex.: molho inglês com anchova) | Média | Dedução de vegetariano vale no máximo ATENÇÃO; vegano continua podendo dar SEGURO | Corrigido — novo `DietSupport.VEGETARIAN_ONLY` (testes `vegetariano`, `combinacoesDerivadas`, `vegetarianoParaPeixe`) |
| 4 | A mensagem padrão de ATENÇÃO ("Tem opções sem…") não descreve o restaurante vegetariano | Baixa (usabilidade) | Mensagem própria | Corrigido — "Restaurante vegetariano: não serve peixe, mas ingredientes prontos podem conter derivados" |
| 5 | Falha do OpenStreetMap (tempo esgotado) aparecia como "nenhum restaurante" e ficava no cache | **Alta** | Corrigir | Corrigido antes da revisão — falha vira erro 503 com mensagem clara e não é guardada (teste de regressão em `OsmJsonTest`) |
| 6 | Tela principal sem login não redirecionava; "Sair" não funcionava | Média | Corrigir | Corrigido antes da revisão — encontrado por `SegurancaTest` |
| 7 | CI avisa que `setup-java@v4` e as actions em Node.js 20 estão obsoletas | Baixa (manutenção) | Atualizar para as versões novas (decidido às 04:01) | Corrigido — `checkout@v6`, `setup-java@v5`, `upload-artifact@v6` (Node.js 24) nos dois workflows; confirmar no próximo CI que os avisos sumiram |

### Impacto do achado 5, nas palavras do autor

O usuário pode se sentir enganado ao descobrir depois um restaurante com restrições claras, e o comércio local é prejudicado. Complemento do condutor: quem tem restrição pode desistir de sair ou escolher um lugar sem informação.

### Por que o achado 5 escapou dos testes

Autor: "o aplicativo vem se desenvolvendo e estamos testando tudo; a requisição deu erro ao fazer o teste manual, às vezes as coisas passam batido."
Observação técnica do condutor: os testes simulavam um servidor que sempre respondia certo; nenhum simulava a resposta real de tempo esgotado (lista vazia + aviso de erro).

### Lição registrada (achados 5 e 6)

Autor: "os dois testes são necessários; às vezes simulações limpam tudo, mas é para esses pequenos erros que aparecem em ambiente real que testamos tudo e verificamos o máximo possível." O achado 6 foi pego pelos testes automáticos; o achado 5, pelo teste manual exploratório, e virou teste automático.

## Verificação após as correções

- Testes do domínio: 70 verdes (2 novos; 3 ajustados). Escritos antes da correção e vistos falhando (5 falhas), depois a correção.
- Mutador local: 97,9% (93/95); os 2 sobreviventes são os mesmos já conhecidos.
- `mvnw.cmd verify -Pmutacao` completo no PC do autor: BUILD SUCCESS; PIT 93,9% (139 de 148 mutantes mortos, força dos testes 95,9%, 98% de cobertura de linhas nas classes mutadas).

## Decisão

(x) Aprovado com ajustes — achados 1, 3 e 4 corrigidos na mesma sessão; 2 aceito; 5 e 6 já corrigidos; 7 corrigido após a revisão, por decisão do autor.
