---
secao: 1.5
titulo: Hipóteses
status: rascunho
responsavel:
insumos:
fontes:
excecoes:
  - 2022
  - 1976
paginas_alvo: 2
---

# Hipóteses

As hipóteses são afirmações verificáveis que, em conjunto, sustentam a proposição central. Cada uma responde a uma das questões da seção 1.3 e corresponde a um procedimento específico de verificação. O Quadro 1.2 resume as hipóteses, a questão a que cada uma responde e o procedimento de verificação.

**Quadro 1.2 — Hipóteses, questões e verificação**

| Hipótese | Papel | Responde a | Verificação |
|---|---|---|---|
| H1 — Adequação empírica do modelo | validação | Q1 | Ajuste por momentos simulados e teste em momentos reservados (seções 4.3.4 e 4.3.5) |
| H2 — Dominância de desenho alternativo | comparação | Q2 | Comparação entre mecanismos com comportamento fixo e varredura de robustez (seções 4.4.2 e 4.4.3) |
| H3 — Persistência da ordenação com lance adaptado | central | Q3 | Comparação entre mecanismos com agentes treinados sob cada desenho (seção 5.2.1) |

Fonte: elaborado pelos autores.

**H1 — Adequação empírica do modelo.** O modelo de comportamento, ajustado por método de momentos simulados com uso exclusivo dos agregados publicados pelo regulador, reproduz estatísticas dos dados que não foram empregadas no ajuste. O conjunto de estatísticas usadas para ajustar e o conjunto reservado para testar são definidos antes de qualquer ajuste, nos níveis de agregação em que o dado público os disponibiliza. H1 é rejeitada se o modelo ajustado não reproduzir as estatísticas reservadas dentro da margem de erro estabelecida.

**H2 — Dominância de desenho alternativo.** Existe ao menos um desenho alternativo de contemplação, admissível sob a regulação vigente, que melhora o desempenho do grupo em pelo menos um dos critérios de avaliação sem piorar os demais; e essa ordenação se mantém diante da incerteza que resta sobre os parâmetros calibrados. Nesta hipótese, o comportamento de lance é o mesmo em todos os desenhos. O trabalho afirma a ordenação entre desenhos, e não a magnitude do ganho. H2 é rejeitada se nenhum desenho alternativo superar o vigente pela regra de decisão fixada antes da comparação.

**H3 — Persistência da ordenação com lance adaptado.** A ordenação obtida em H2 se mantém quando os participantes adaptam o lance a cada desenho. Comparar regras mantendo fixo o comportamento estimado sob a regra vigente expõe a conclusão à objeção de que o comportamento muda quando a regra muda [@lucas1976econometric]. H3 responde a essa objeção treinando os agentes de aprendizado sob cada desenho e repetindo a comparação. É a hipótese central do trabalho: uma recomendação de desenho só se sustenta se sobreviver à reação dos participantes. H3 é rejeitada se o desenho que domina o vigente em H2 deixar de dominá-lo quando o lance é aprendido sob cada regra.

As hipóteses não são independentes entre si. H2 e H3 são conclusões obtidas no ambiente simulado, e H1 valida a estrutura desse ambiente; a rejeição de H1 retira, portanto, sustentação às duas, e por essa razão a validação do modelo antecede a comparação entre desenhos. Para H3, a validação é parcial: H1 confronta com os dados o ambiente sob a política paramétrica, e o comportamento aprendido pelos agentes não é confrontado com eles. H3 depende dos agentes: se o aprendizado não convergir sob o desenho vigente, ela deixa de ser verificável, enquanto H1 e H2 permanecem.
