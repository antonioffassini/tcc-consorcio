---
secao: A
titulo: Registro de decisões da pesquisa
status: rascunho
responsavel:
insumos:
  - ESTADO.md 4 e 5
fontes:
excecoes:
  - 285
paginas_alvo: 3
---

# Apêndice A — Registro de decisões da pesquisa {-}

Este apêndice resume o log de decisões mantido no repositório ao longo do trabalho. Cada decisão de modelagem, de método ou de escopo foi registrada com motivo e autor no momento em que foi tomada. A primeira coluna indica a fase da pesquisa em que a decisão foi tomada, na numeração da Figura 4.2. A última coluna indica se a decisão foi tomada antes de o resultado que ela governa ser conhecido, que é o caso normal, ou depois, caso em que a decisão é declarada no texto ao lado do resultado. O log completo, com as alternativas descartadas e os motivos, está no arquivo de estado do repositório. O Quadro A.1 lista as decisões.

**Quadro A.1 — Decisões da pesquisa e sua posição em relação ao resultado que governam**

| Fase | Decisão | Em relação ao resultado |
|---|---|---|
| 1 | Troca de tema: o trabalho anterior, sobre estufa inteligente, é abandonado, e o tema passa a ser o mecanismo de contemplação do consórcio | antes de qualquer resultado |
| 1 | Agentes paramétricos na calibração e aprendizado por reforço fora dela, porque treinar agentes a cada avaliação da função objetivo seria inviável | antes |
| 1 | Recorte em imóveis e no regime posterior à Resolução BCB n. 285/2023 | antes |
| 2 | Partição dos momentos em calibração e teste | antes de qualquer ajuste |
| 3 | Heterogeneidade em três camadas: estrutura dos grupos copiada do painel, cláusula contratual por administradora e tipos dos participantes | antes da calibração |
| 3 | Exclusão, inadimplência e recolocação estimadas no painel, fora da calibração; lance embutido usado depois dos recursos próprios | antes da calibração |
| 3 | Definição de $M_1$ e $M_2$; política de lance mantida entre as regras na comparação principal | antes da comparação |
| 3 | Regra de rejeição de H1 | antes de calcular os momentos de teste |
| 4 | Revisão do modelo pelos regulamentos: sorteio de excluídas separado e com teto, uma cota sorteada por assembleia, sobra conforme o contrato | **depois** do primeiro teste de H1; declarada nas seções 4.2.4 e 4.3.5 |
| 4 | Critério de admissibilidade, critérios de avaliação e regra de dominância de H2 | antes da comparação |
| 4 | Leitura da regra de H2 pela precedência do intervalo de confiança | **depois** do resultado de uma versão anterior do modelo; sem efeito na versão atual |
| 5 | Hipóteses reorganizadas, com a da persistência com lance adaptado (H3) nova | depois de H2, antes dos agentes |
| 5 | Reabertura dos experimentos depois da data de congelamento prevista, para um bloco único com as cláusulas dos regulamentos | **depois**; declarada na seção 6.3 |
| 5 | Cláusula da sobra lida nos regulamentos, e não calibrada; peso da urgência incluído na calibração; nova escala da urgência | antes da nova calibração |
| 5 | Família $M_3$ e regra de escolha em duas rodadas, com conjuntos A e B | antes de rodar |
| 5 | Protocolo dos agentes: algoritmo, estado, ações, recompensa e critério de convergência | antes do treino |
| 5 | Segunda tentativa de treino, depois da não convergência da primeira; critério de convergência endurecido depois de convergência prematura | durante o treino, antes da comparação com a teoria estática e de H3 |
| 5 | Decomposição do ganho de $M_3$ | antes de rodar |
| 5 | Forma da urgência testada em versão simplificada da calibração | antes de rodar as formas |
| 6 | Escolha da forma da urgência pela aderência aos dados | **depois** de conhecida a comparação sob as formas alternativas; declarada na seção 4.4.3 |
| 6 | Família de H4: lance fixo; emenda com peso da espera depois de um teste de fumaça do código | antes do treino; H4 formulada **depois** de H3 |
| 6 | Segunda semente dos agentes e varredura dos parâmetros para $M_4$ | **depois** do teste no conjunto B; relatadas na seção 5.2.2 |
| 6 | Leitura da ação aprendida corrigida (células da tabela nunca atualizadas excluídas) e convergência remedida numa repetição do treino | **depois** da comparação com a teoria estática, de H3 e de H4; muda os números da comparação com a teoria estática, não as decisões; declarada na seção 5.1.2 |
| 6 | Docking com a implementação em Java refeito e registrado em resultados, com critério de equivalência distributiva | critério fixado antes da rodada relatada, mas depois de uma conferência preliminar; rodada feita depois da data de congelamento; declarado na seção 4.3.6 |
| 6 | Texto reorganizado em três capítulos de resultados (modelo e validação, comportamento calibrado, agentes que aprendem) e, a pedido do orientador, em dois experimentos (estático e com agentes), cada um com modelagem e resultados | depois de todos os resultados; sem efeito sobre eles |
| 6 | Retirada da hipótese de insuficiência da teoria estática; a comparação com a teoria estática permanece como análise na seção 5.1.2, e as demais hipóteses são renumeradas | depois de todos os resultados; sem efeito sobre eles |

Fonte: elaborado pelos autores, a partir do log de decisões do repositório.
