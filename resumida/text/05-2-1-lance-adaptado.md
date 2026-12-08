---
secao: 8.3
titulo: Comparação com lance adaptado (H3)
status: rascunho
responsavel:
insumos:
  - results/agentes/
  - ESTADO.md 4, 2026-11-22 (critério de H3, protocolo dos agentes), escrito antes de rodar
  - src/analysis/agentes_rl.py
fontes:
  - results/agentes/tabela_q_resumo.csv
  - results/agentes/h3_metricas.csv
  - results/agentes/h3_relativas.csv
  - results/agentes/treino_M2_s0_t2.csv
  - results/agentes/treino_M3rs_p0.05_s0_t2.csv
  - results/m3_relativas_B.csv
  - results/texto_2211_apresentacao.csv
excecoes:
  - 0,3
  - 0,2
  - 1
  - 0,25
  - 0,05
  - 7.500
paginas_alvo: 3
---

# Comparação com lance adaptado (H3)

A seção 4.4 comparou os desenhos mantendo a mesma política de lance em todos (seções 4.4.2 e 4.4.3). A hipótese H3 pergunta se a ordenação obtida assim sobrevive quando os participantes adaptam o lance a cada regra. É a resposta deste trabalho à objeção de que avaliar uma regra nova com o comportamento estimado sob a antiga confunde o efeito da regra com a falta de reação a ela [@lucas1976econometric].

## Desenho do experimento

Os agentes da seção 5.1.1, já convergidos sob $M_0$, foram treinados de novo sob $M_2$ e sob $M_3^{rs}(0{,}05)$, partindo da tabela aprendida sob a regra vigente. O treino durou 7.500 episódios em cada desenho, e nos dois o critério de convergência foi atingido, pela leitura da tabela usada na época, que a seção 5.1.2 corrige para $M_0$ (`results/agentes/treino_M2_s0_t2.csv`, `results/agentes/treino_M3rs_p0.05_s0_t2.csv`). Com a tabela de cada desenho, sem exploração, os três desenhos foram simulados no conjunto B da seção 4.4.2, com os mesmos grupos e sementes, e comparados pelos mesmos critérios e pela mesma regra do intervalo de confiança.

## Níveis sob o mecanismo vigente

Com o lance aprendido, o nível do bem-estar sob $M_0$ é 0,3489 crédito por cota, a espera média é de 36,95 meses e 0,7754 das contemplações ocorrem por lance (`results/agentes/h3_metricas.csv`). Os agentes ofertam mais do que a política calibrada: são contemplados mais cedo, pagam mais por isso e terminam com bem-estar menor. A fração de lance que produzem fica perto da observada nos dados, embora eles não tenham sido calibrados a ela.

## Resultado

A Tabela 5.4 compara $M_2$ e $M_3^{rs}(0{,}05)$ com o desenho vigente, cada um com o lance aprendido sob o próprio desenho.

**Tabela 5.4 — Comparação com lance aprendido sob cada desenho, conjunto B, em % do nível de $M_0$ (IC de 95%)**

| Desenho | $\mathcal{W}$ | $\mathcal{E}$ | $\mathcal{S}$ | $\mathcal{R}$ | Domina? |
|---|---|---|---|---|---|
| $M_2$ | 2,03 (1,88; 2,18) | 0,70 (0,54; 0,93) | −0,65 (−1,80; −0,15) | −0,07 (−0,11; −0,02) | não |
| $M_3^{rs}(0{,}05)$ | 2,49 (2,28; 2,69) | 1,51 (1,39; 1,67) | −0,60 (−2,20; 0,49) | −0,06 (−0,14; 0,00) | não |

Fonte: elaborado pelos autores (`results/agentes/h3_relativas.csv`).

Com o lance adaptado, nenhum dos dois desenhos domina o vigente. Os dois aumentam o bem-estar, com o intervalo inteiro do lado favorável, e os dois aumentam a dispersão da espera, também com o intervalo inteiro do lado desfavorável. Pela regra registrada, **H3 é rejeitada**: o desenho que domina $M_0$ com comportamento fixo deixa de dominá-lo quando o lance se adapta.

## O que muda e o que se mantém

O ganho de bem-estar do preço uniforme se mantém e aumenta. Com a política fixa, $M_3^{rs}(0{,}05)$ melhorava o bem-estar em 1,28% (`results/m3_relativas_B.csv`); com o lance aprendido, em 2,49%. A objeção de Lucas sugeria o contrário: que, sob preço uniforme, os participantes ofertariam mais e o ganho de pagar menos desapareceria. Não é o que acontece no ambiente simulado. O lance médio aprendido quase não muda com a regra — 0,3846 do crédito sob $M_2$ e 0,3766 sob $M_3^{rs}(0{,}05)$, contra 0,3762 sob $M_0$ (Tabela 5.2) —, e o ganho de bem-estar cresce.

O que não se mantém é a neutralidade sobre a dispersão. Com a política fixa, o lance mínimo excluía do leilão os ofertantes de lance baixo, e o sorteio obrigatório da sobra devolvia o saldo na mesma assembleia; era isso que anulava o aumento da dispersão causado pelo preço uniforme. Os agentes aprendem a ofertar acima do mínimo: a fração de contemplações por lance cai só 1,04% sob $M_3^{rs}(0{,}05)$, contra a queda grande observada com a política fixa, o sorteio da sobra quase não é acionado e o desenho passa a se comportar como $M_2$, com dispersão ainda maior.

## Leitura

O resultado separa duas afirmações. A primeira se sustenta nas duas formas de comportamento, nas amostras de escolha e de avaliação e, com comportamento fixo, na varredura de robustez: **o preço uniforme aumenta o bem-estar dos participantes sem aumentar a instabilidade do fundo**, que ele reduz na maior parte dos casos. A segunda não se sustenta: **que um desenho admissível possa fazer isso sem custo para a igualdade da espera**. Com comportamento adaptado, o ganho de bem-estar vem acompanhado de mais dispersão, e a escolha entre o desenho vigente e o preço uniforme passa a depender do peso que se dá a cada critério.

Duas limitações qualificam o resultado. O treino sob $M_2$ e $M_3^{rs}(0{,}05)$ usou uma semente, enquanto sob $M_0$ foram duas; e os agentes não são calibrados aos dados (seção 5.1.1), de modo que o nível de bem-estar que produzem não é comparável ao da política calibrada, apenas as diferenças entre desenhos sob o mesmo comportamento.

A rejeição de H3 deixa uma pergunta, tratada na seção seguinte: se existe um desenho admissível que domine o vigente mesmo quando o lance se adapta.
