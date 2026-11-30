# Desempenho da consulta ao OpenStreetMap

Medido em 30/11/2026, a partir do computador do autor em São Paulo, origem na Avenida Paulista (-23.5614, -46.6559), consulta POST à API Overpass.

| Versão da consulta | overpass-api.de | maps.mail.ru | Resultado |
|---|---|---|---|
| Círculo (`around`) 10 km + 800 m, `timeout:20` | 56,8 s | 23,6 s | 297 lugares (132 com marcação de dieta) |
| Retângulo (`bbox`) 10 km + 800 m, `timeout:60` | 36,1 s | **13,0 s** | 371 lugares (133 com marcação de dieta) |
| Retângulo, só lugares a 800 m | — | 12,4 s | 252 lugares |

## Diagnóstico

1. **Defeito encontrado:** com `timeout:20`, o servidor interrompe a consulta e devolve `elements: []` com um aviso `remark: runtime error`. O app tratava isso como "nenhum restaurante" e ainda guardava o vazio no cache. Correção: `timeout:60` e o aviso de erro passa a ser tratado como falha (não entra no cache). Teste: `OsmJsonTest.tempoEsgotadoNoServidorViraFalhaENaoListaVazia`.
2. **Retângulo em vez de círculo:** cerca de 2x mais rápido no mesmo servidor.
3. **Gargalo real é a fila do servidor público:** até a menor consulta leva cerca de 12 s. Por isso a estratégia principal é consultar menos:
   - cache de 6 horas por local arredondado a ~1 km (o retângulo tem folga para cobrir o arredondamento);
   - pré-carregamento (`/api/preparar`) assim que o local é escolhido;
   - servidor mais rápido primeiro (maps.mail.ru) e o outro entra na disputa após 4 s.

Resultado esperado: a primeira busca de uma região leva cerca de 13 s (muitas vezes já resolvida pelo pré-carregamento enquanto o usuário marca as restrições); buscas seguintes na mesma região e trocas de distância são instantâneas. Tempo real em produção: `/actuator/metrics/pratoseguro.osm.consulta`.
