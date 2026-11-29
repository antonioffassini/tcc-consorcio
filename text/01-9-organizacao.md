---
secao: 1.9
titulo: Organização do trabalho
status: rascunho
responsavel:
insumos:
fontes:
excecoes:
paginas_alvo: 1
---

# Organização do trabalho

O Capítulo 2 descreve o funcionamento do grupo de consórcio e as regras de contemplação vigentes, com o arcabouço normativo que delimita os desenhos admissíveis. O Capítulo 3 revisa a literatura sobre ROSCAs, teoria e econometria de leilões e aprendizado por reforço em mercados, e posiciona o trabalho em relação a ela. O Capítulo 4 formaliza o grupo de consórcio como jogo dinâmico de alocação e define os desenhos alternativos e os critérios de avaliação. O Capítulo 5 apresenta os dados, o processo de consolidação e os fatos estilizados que orientam a calibração. O Capítulo 6 descreve o simulador e as ferramentas usadas, a calibração, a verificação, a validação contra estatísticas reservadas e contra uma segunda implementação, os agentes que aprendem e o protocolo das comparações, na ordem em que foram construídos. Os resultados ocupam dois capítulos, separados pela forma como o comportamento de lance é tratado. O Capítulo 7 apresenta os resultados com o comportamento calibrado aos dados e mantido fixo entre os desenhos: o ajuste do modelo, a validação (H2) e a comparação entre desenhos (H3). O Capítulo 8 apresenta os resultados com agentes que aprendem a ofertar sob cada regra: o que eles aprendem, a comparação com a teoria estática (H1), a comparação entre desenhos com o lance adaptado (H4) e a busca de um desenho robusto a essa adaptação. O Capítulo 9 discute as implicações e as limitações do trabalho, e o Capítulo 10 apresenta as conclusões. O Apêndice B registra as decisões da pesquisa, com a fase em que foram tomadas e o motivo.

O Quadro 3 sintetiza a estrutura lógica da pesquisa apresentada neste capítulo.

**Quadro 3 — Estrutura lógica da pesquisa**

| Elemento | Pergunta a que responde | Neste trabalho |
|---|---|---|
| Motivação (1.2) | Por que estudar isso? | A regra de contemplação é uma escolha regulatória, com efeitos distributivos, que nunca foi comparada com alternativas |
| Problema (1.3) | O que não se sabe, e por que é difícil saber? | Não há avaliação do mecanismo; o dado público é só agregado e o jogo não tem solução analítica |
| Pergunta (1.3) | O que exatamente se quer responder? | Se o mecanismo vigente é eficiente em comparação com alternativas admissíveis |
| Proposição central (1.4) | Qual é a resposta que se pretende sustentar? | Há alternativa superior, e isso é verificável por simulação ajustada a dados agregados |
| Hipóteses (1.5) | Que afirmações testáveis sustentam essa resposta? | H1 (insuficiência da teoria estática), H2 (validade do modelo), H3 (superioridade de alternativa), H4 (persistência com lance adaptado) |
| Objetivos (1.6) | O que o trabalho vai produzir? | Painel de dados, modelo formal, simulador verificado, calibração validada, comparação de mecanismos |
| Metodologia (1.7) | Como será feito? | Dados → formalização → simulação → verificação e calibração → comparação → aprendizado por reforço → comparação com lance adaptado |

Fonte: elaborado pelos autores.
