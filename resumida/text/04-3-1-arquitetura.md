---
secao: 6.1
titulo: Arquitetura da simulação
status: rascunho
responsavel:
insumos:
  - src/sim (grupo.py, regras.py, painel.py, docking.py)
  - src/analysis (calibracao.py, comparacao.py)
  - ESTADO.md 4, 2026-11-15 (simulação no grão do painel; mistura) e 2026-11-16 (desenho numérico)
fontes:
  - results/sim_heterogeneidade.csv
  - results/h2_config_sobra.csv
  - results/calibracao_config.csv
excecoes:
  - 7919
  - 285
paginas_alvo: 4
---

# Arquitetura da simulação

A seção 4.3 percorre as etapas na ordem em que o trabalho foi feito: o simulador (esta seção), a calibração aos dados do Bacen (seção 4.3.2), a verificação contra casos de solução conhecida (seção 4.3.3), o ajuste obtido (seção 4.3.4), o teste com estatísticas reservadas (H1, seção 4.3.5) e a comparação com uma segunda implementação (seção 4.3.6). O simulador foi construído primeiro como protótipo e revisto três vezes, até a quarta versão, usada nos resultados; a Figura 4.2 resume a trajetória em seis fases. Só com o modelo validado os desenhos são comparados, primeiro com o comportamento calibrado (seção 4.4) e depois com agentes que aprendem (Capítulo 5).

**Figura 4.2 — Trajetória da pesquisa, por fase e versão do modelo.**

![](results/figuras/fig_linha_tempo.png){width=100%}

Fonte: elaborado pelos autores.

O simulador foi escrito em Python, com pandas para os dados, NumPy para as contas vetorizadas e os sorteios (gerador PCG64), SciPy para a minimização, `multiprocessing` para simular grupos em paralelo, pytest para os testes e Matplotlib para as figuras; texto, código, dados brutos e resultados estão versionados em Git, e a monografia é gerada por pandoc. O agente de aprendizado por reforço não usa biblioteca de aprendizado de máquina: a tabela e a regra de atualização têm poucas dezenas de linhas sobre NumPy, o que torna o algoritmo inteiramente inspecionável.

## Camadas

**Grupo (`src/sim/grupo.py`).** A função `simula` recebe os parâmetros de um grupo e uma semente e executa a sequência de assembleias da seção 4.1.1, do início do grupo até o encerramento ou até um horizonte dado. Guarda as saídas por assembleia e por cota.

**Mecanismo (`src/sim/regras.py`).** O mecanismo de contemplação é um objeto com duas partes intercambiáveis, a regra de sorteio das ativas e a regra de lance. $M_0$, $M_1$, $M_2$ e a família $M_3$ são instâncias desse objeto (seção 4.1.3), assim como os desenhos explorados na seção 5.2.2; os que sorteiam vencedores dentro do próprio lance usam um gerador aleatório separado, para não alterar a sequência comum aos desenhos comparados. A sequência da assembleia, a restrição de recursos e o sorteio de excluídas ficam fora do mecanismo e não podem ser alterados por ele. Essa separação é o que garante, no código, a condição da seção 4.1.3 de que os desenhos diferem apenas no que se quer avaliar.

## O laço da assembleia

O Algoritmo 1 descreve o que o simulador faz em cada assembleia de um grupo. Ele implementa a sequência da seção 4.1.1, que a Figura 4.1 apresenta em forma de diagrama. As linhas marcadas com o mecanismo são as únicas que mudam de um desenho para outro.

**Algoritmo 1 — Uma assembleia do grupo de consórcio (`src/sim/grupo.py`, função `simula`)**

```
entrada: cotas do grupo (situação, saldo devedor, urgência θ, liquidez λ),
         saldo R do fundo, assembleia t, mecanismo M, parâmetros Θ
1  R ← R + soma das parcelas das cotas que pagam           # arrecadação
2  repita κ vezes:                                         # sorteio das ativas
3      i ← M.sorteio(cotas ativas)                         # [mecanismo] uniforme ou pela espera
4      se R ≥ 1: contempla i;  R ← R − 1
5  enquanto houver excluída e restituído ≤ r̄:             # sorteio das excluídas
6      j ← sorteio uniforme entre as excluídas
7      se R ≥ pago_j: restitui j;  R ← R − pago_j
8  para cada cota ativa i: b_i ← política(θ_i, λ_i, prazo restante, lance de corte)
9  vencedores, preços ← M.lance(R, b)                      # [mecanismo] pay-as-bid, uniforme, fixo
10 para cada vencedor i: contempla i;  R ← R − (1 − preço_i)
11 se o contrato sorteia a sobra:                          # sorteio da sobra
12     enquanto R ≥ 1: contempla M.sorteio(cotas ativas);  R ← R − 1
13 atrasos: inadimplentes há 3 assembleias viram excluídas; vagas recolocadas
14 novos atrasos sorteados com a taxa de risco do grupo
saída: contemplações por canal, restituições, saldo, espera de cada cota
```

A política da linha 8 é a política paramétrica da seção 4.1.1 na calibração e na comparação com comportamento fixo, e é a tabela aprendida pelos agentes da seção 5.1.1 nas comparações com lance adaptado. O resto do laço é o mesmo nos dois casos.

## O desenho de grupos

O simulador não gera grupos fictícios. Para cada administradora do painel A no regime posterior à Resolução BCB n. 285/2023, sorteiam-se, com semente fixa, até doze grupos, e cada grupo simulado recebe o prazo, o tamanho e as idades observadas do grupo real correspondente. O grupo é simulado desde a primeira assembleia até a última idade em que aparece no painel, e as saídas são lidas apenas nas assembleias correspondentes aos meses observados. Cada grupo é ponderado para que as estatísticas reproduzam a composição do painel. Uma réplica do desenho tem 543 grupos (`results/sim_heterogeneidade.csv`).

## Números aleatórios

Cada grupo do desenho recebe uma semente própria, sorteada uma vez a partir da semente do desenho e guardada com ele. A mesma réplica usa os mesmos números aleatórios em qualquer ponto do espaço de parâmetros e sob qualquer mecanismo: na calibração, a superfície de resposta fica suave; na comparação, cada grupo enfrenta os mesmos choques e os mesmos participantes sob todos os desenhos, e a diferença é medida grupo a grupo, com variância muito menor que a de amostras independentes.

A calibração e a comparação usam três réplicas do desenho, num total de 1.629 grupos simulados (`results/calibracao_config.csv`).
