---
secao: 6.4
titulo: Ajuste aos momentos observados
status: rascunho
responsavel:
insumos:
  - results/
  - ESTADO.md 4, 2026-11-15 a 2026-11-22; 5 itens 19 a 28, 31 e 34
fontes:
  - results/calibracao_momentos.csv
  - results/calibracao_theta.csv
  - results/calibracao_config.csv
  - results/versoes_modelo.csv
  - results/sim_heterogeneidade.csv
  - results/sim_forma_heterogeneidade.csv
  - results/arquivo_2026-11-16/calibracao_theta.csv
excecoes:
  - 0,2
  - 14.6
  - 2,5
  - 97,5
  - 35.1
  - 0,5
  - 172
paginas_alvo: 4
---

# Ajuste aos momentos observados

Esta seção apresenta o resultado da calibração do modelo e o caminho que levou até ele. O caminho importa: o modelo calibrado aqui é a quarta versão do simulador, e as anteriores foram abandonadas ou revistas por motivos que os próprios dados, os contratos ou a plausibilidade econômica indicaram.

## O modelo calibrado

A Tabela 4.1 compara os quatro momentos de calibração nos dados e no modelo calibrado. A distância é medida em erros-padrão do dado.

**Tabela 4.1 — Momentos de calibração no ponto calibrado**

| Momento | Dado | Erro-padrão | Superfície | Simulação direta | Distância (ep) |
|---|---|---|---|---|---|
| Média da fração de lance | 0,7344 | 0,0163 | 0,7327 | 0,7419 | 0,46 |
| Desvio-padrão da fração de lance | 0,1163 | 0,0097 | 0,1254 | 0,1215 | 0,53 |
| Mediana da taxa mensal de contemplação | 0,00506 | 0,00047 | 0,00553 | 0,00556 | 1,06 |
| Fração dos sorteios a excluídos | 0,7342 | 0,0275 | 0,7324 | 0,7404 | 0,22 |

Fonte: elaborado pelos autores (`results/calibracao_momentos.csv`).

Três momentos ficam a menos de um erro-padrão do dado, e a mediana da taxa mensal de contemplação, a pouco mais de um. A função objetivo vale 1,902 na superfície e 1,670 na simulação direta (`results/calibracao_config.csv`); com quatro momentos e três parâmetros, um valor dessa ordem corresponde a um ajuste compatível com o erro amostral dos dados. O desvio que resta tem direção: o modelo contempla um pouco mais por mês do que os dados. Os parâmetros calibrados estão na Tabela 4.2.

**Tabela 4.2 — Parâmetros calibrados**

| Parâmetro | Estimativa | Erro-padrão total | Percentil 2,5 | Percentil 97,5 |
|---|---|---|---|---|
| $\phi_0$ (intercepto da política) | −0,0508 | 0,0429 | −0,0725 | 0,0807 |
| $\phi_1$ (peso da urgência) | 0,5733 | 0,1427 | 0,2522 | 0,8598 |
| $\bar r$ (teto de restituição, em créditos) | 0,1584 | 0,0312 | 0,0999 | 0,2085 |

Fonte: elaborado pelos autores (`results/calibracao_theta.csv`). Percentis do bootstrap de cem reamostragens de administradoras; erro-padrão total combina bootstrap e variação entre réplicas.

$\hat\phi_0$ é negativo e próximo de zero: só os participantes com urgência suficiente, ou perto do fim do grupo, ofertam lance.

$\hat\phi_1$ está identificado, com intervalo afastado de zero. O valor fica perto de 0,5, peso que reproduziria, na escala atual da urgência, o comportamento da versão anterior do modelo.

$\hat{\bar r}$ indica que, além da restituição garantida, cada assembleia restitui excluídos até cerca de 0,158 crédito. O valor é da mesma ordem do limite que um dos regulamentos fixa, de 20% do menor crédito do grupo por assembleia [@portoseguro2025regulamento, art. 35.1], sem que esse limite tenha sido imposto à calibração. A Figura 4.4 compara graficamente os momentos de calibração no dado e no modelo.

**Figura 4.4 — Momentos de calibração no Bacen (com dois erros-padrão) e no modelo calibrado.**

![](results/figuras/fig_ajuste.png){width=90%}

Fonte: elaborado pelos autores (`results/calibracao_momentos.csv`).

## Do protótipo ao modelo revisado

O modelo da Tabela 4.1 é o quarto; as três primeiras versões são as da Tabela 4.3. As duas últimas linhas são momentos de teste (seção 4.3.5).

**Tabela 4.3 — Momentos nas três versões do modelo**

| Momento | Dado | Protótipo (v1) | Calibrado (v2) | Revisado (v3) |
|---|---|---|---|---|
| Média da fração de lance | 0,7344 | 0,7672 | 0,7384 | 0,7420 |
| Dispersão da fração de lance | 0,1163 | 0,0125 | 0,1173 | 0,1247 |
| Mediana da taxa de contemplação | 0,0051 | 0,0049 | 0,00512 | 0,00551 |
| Fração dos sorteios a excluídos | 0,7342 | 0,3567 | não calibrada | 0,7397 |
| Spearman lance × tamanho (teste) | 0,3161 | não calculado | 0,0212 | 0,5320 |
| Meses sem contemplação (teste) | 0,0663 | 0,1795 | 0,0398 | 0,0531 |

Fonte: `results/versoes_modelo.csv`. No protótipo, a dispersão é entre grupos, e não entre administradoras, e a fração dos sorteios a excluídos foi calculada numa rodada posterior, com as regras do protótipo (`results/sim_heterogeneidade.csv`).

Entre as versões caíram várias suposições; as principais foram as seguintes. O grupo fechado, simulado da formação ao encerramento, gerava 0,1795 de meses sem contemplação, contra 0,0663, e deu lugar a um grupo aberto, com recolocação de cotas. A dispersão vinda só dos tipos dos participantes era de 0,0125, contra 0,1163, e levou à camada de heterogeneidade contratual da seção 4.1.2. Ativas e excluídas no mesmo sorteio mandavam só 0,3567 dos sorteios a excluídos, contra 0,7342, e o sorteio de excluídas passou a ser separado, como em três dos quatro regulamentos. Na quarta versão, a escala da urgência foi corrigida (a mediana anterior equivalia a descontar a espera a cerca de 172% ao ano) e a cláusula da sobra passou a vir dos regulamentos, porque o bootstrap mostrou que os momentos não a identificavam.

A revisão mais importante veio de outro lugar. O modelo da segunda versão ajustava os momentos de calibração quase exatamente, e foi o teste fora da amostra que mostrou o problema: o Spearman simulado perto de zero indicava que a regra de sorteios proporcionais à capacidade do grupo anulava, por construção, a relação entre tamanho e lance: se o número de sorteios cresce com o grupo, o saldo que sobra para o lance não cresce. A leitura dos regulamentos mostrou que nenhum fixa o número de sorteios por assembleia, e com o modelo revisado o Spearman simulado passa a 0,5320: excede o dado, mas tem o sinal e a ordem de grandeza certos.

O episódio tem uma consequência metodológica que a seção 4.3.5 trata com cuidado: a revisão que deu origem à terceira versão foi motivada pelos regulamentos, mas feita depois de conhecido o resultado do teste da segunda. O teste do modelo revisado não é cego. A segunda versão é mantida como análise de sensibilidade (seção 4.4.3).
